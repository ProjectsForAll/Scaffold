package gg.drak.scaffold.energy;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.EnergyComponentType;
import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.api.registry.EnergyAPI;
import gg.drak.scaffold.machine.MachineDefinition;
import gg.drak.scaffold.machine.MachineInventories;
import gg.drak.scaffold.storage.BlockRecord;
import gg.drak.scaffold.storage.BlockStore;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Energy stored on {@link BlockRecord}s. Charge moves along adjacent energy
 * machines and energy connectors (not through air).
 */
public final class EnergyNetworkService implements EnergyAPI {
    private static final int[][] FACES = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    private final BlockStore store;

    public EnergyNetworkService(BlockStore store) {
        this.store = store;
    }

    @Override
    public int getCharge(Location location) {
        return this.store.get(location).map(BlockRecord::energy).orElse(0);
    }

    @Override
    public void setCharge(Location location, int charge) {
        this.store.get(location).ifPresent(record -> {
            int cap = capacity(record);
            record.setEnergy(Math.min(cap, Math.max(0, charge)));
        });
    }

    @Override
    public int addCharge(Location location, int amount) {
        return this.store.get(location).map(record -> {
            int cap = capacity(record);
            int before = record.energy();
            int added = Math.min(amount, Math.max(0, cap - before));
            record.setEnergy(before + added);
            return added;
        }).orElse(0);
    }

    @Override
    public boolean removeCharge(Location location, int amount) {
        return this.store.get(location).map(record -> {
            if (record.energy() < amount) {
                return false;
            }
            record.setEnergy(record.energy() - amount);
            return true;
        }).orElse(false);
    }

    public void tick() {
        this.generate();
        this.distribute();
    }

    private void generate() {
        for (BlockRecord generator : this.store.loadedBlocks()) {
            MachineDefinition definition = definition(generator);
            if (definition == null || !isGenerator(definition)) {
                continue;
            }
            if ((definition.kind() == MachineKind.FUEL_GENERATOR || definition.kind() == MachineKind.DIESEL_GENERATOR)
                    && !MachineInventories.hasFuel(generator)) {
                continue;
            }
            if (definition.kind() == MachineKind.SOLAR_GENERATOR && !daylight(generator)) {
                continue;
            }
            int cap = Math.max(0, definition.capacity());
            generator.setEnergy(Math.min(cap, generator.energy() + Math.max(0, definition.energyPerTick())));
        }
    }

    private void distribute() {
        Map<String, BlockRecord> nodes = new HashMap<>();
        List<BlockRecord> sources = new ArrayList<>();
        for (BlockRecord record : this.store.loadedBlocks()) {
            MachineDefinition definition = definition(record);
            if (!conducts(definition)) {
                continue;
            }
            nodes.put(record.locationKey(), record);
            if (isSource(definition) && record.energy() > 0) {
                sources.add(record);
            }
        }
        int maxHops = Math.max(1, Scaffold.getMainConfig().getEnergyRange());
        for (BlockRecord source : sources) {
            if (source.energy() <= 0) {
                continue;
            }
            MachineDefinition sourceDef = definition(source);
            if (sourceDef == null) {
                continue;
            }
            for (BlockRecord sink : reachableSinks(source, sourceDef, nodes, maxHops)) {
                if (source.energy() <= 0) {
                    break;
                }
                MachineDefinition sinkDef = definition(sink);
                if (sinkDef == null) {
                    continue;
                }
                int space = sinkDef.capacity() - sink.energy();
                if (space <= 0) {
                    continue;
                }
                int rate = Math.max(1, Math.max(sourceDef.energyPerTick(), sinkDef.energyPerTick()));
                int move = Math.min(space, Math.min(source.energy(), rate));
                if (move <= 0) {
                    continue;
                }
                source.setEnergy(source.energy() - move);
                sink.setEnergy(sink.energy() + move);
            }
        }
    }

    private List<BlockRecord> reachableSinks(BlockRecord source, MachineDefinition sourceDef, Map<String, BlockRecord> nodes, int maxHops) {
        List<BlockRecord> consumers = new ArrayList<>();
        List<BlockRecord> capacitors = new ArrayList<>();
        Queue<int[]> queue = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        queue.add(new int[]{source.x(), source.y(), source.z(), 0});
        seen.add(source.locationKey());
        while (!queue.isEmpty()) {
            int[] step = queue.poll();
            int hops = step[3];
            if (hops >= maxHops) {
                continue;
            }
            for (int[] face : FACES) {
                String key = source.world() + ":" + (step[0] + face[0]) + ":" + (step[1] + face[1]) + ":" + (step[2] + face[2]);
                if (!seen.add(key)) {
                    continue;
                }
                BlockRecord next = nodes.get(key);
                if (next == null) {
                    continue;
                }
                MachineDefinition nextDef = definition(next);
                if (!conducts(nextDef)) {
                    continue;
                }
                if (isSink(nextDef, sourceDef) && next != source && nextDef.capacity() > next.energy()) {
                    if (nextDef.energyType() == EnergyComponentType.CONSUMER) {
                        consumers.add(next);
                    } else {
                        capacitors.add(next);
                    }
                }
                queue.add(new int[]{next.x(), next.y(), next.z(), hops + 1});
            }
        }
        consumers.addAll(capacitors);
        return consumers;
    }

    private static boolean isSink(MachineDefinition definition, MachineDefinition sourceDef) {
        if (definition.energyType() == EnergyComponentType.CONSUMER) {
            return true;
        }
        return definition.energyType() == EnergyComponentType.CAPACITOR
                && sourceDef.energyType() != EnergyComponentType.CAPACITOR;
    }

    private static boolean isSource(MachineDefinition definition) {
        EnergyComponentType type = definition.energyType();
        return type == EnergyComponentType.GENERATOR || type == EnergyComponentType.CAPACITOR;
    }

    private static boolean isGenerator(MachineDefinition definition) {
        MachineKind kind = definition.kind();
        return kind == MachineKind.FUEL_GENERATOR
                || kind == MachineKind.SOLAR_GENERATOR
                || kind == MachineKind.DIESEL_GENERATOR;
    }

    private static boolean conducts(MachineDefinition definition) {
        if (definition == null) {
            return false;
        }
        return switch (definition.energyType()) {
            case GENERATOR, CONSUMER, CAPACITOR, REGULATOR -> true;
            case CONNECTOR -> definition.kind() == MachineKind.ENERGY_CONNECTOR;
            default -> false;
        };
    }

    private MachineDefinition definition(BlockRecord record) {
        return Scaffold.getApi().machines().get(gg.drak.scaffold.api.ScaffoldKeys.of(record.itemId())).orElse(null);
    }

    private int capacity(BlockRecord record) {
        MachineDefinition definition = definition(record);
        return definition == null ? 0 : definition.capacity();
    }

    private static boolean daylight(BlockRecord record) {
        World world = world(record);
        if (world == null || world.getEnvironment() != World.Environment.NORMAL) {
            return false;
        }
        long time = world.getTime();
        return time >= 0L && time < 12300L;
    }

    private static World world(BlockRecord record) {
        return org.bukkit.Bukkit.getWorld(record.world());
    }
}
