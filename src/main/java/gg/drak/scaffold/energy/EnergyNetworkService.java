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

import java.util.HashMap;
import java.util.Map;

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
        int hops = Math.max(1, Scaffold.getMainConfig().getEnergyRange());
        for (int i = 0; i < hops; i++) {
            this.distribute();
        }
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
        for (BlockRecord record : this.store.loadedBlocks()) {
            if (conducts(definition(record))) {
                nodes.put(record.locationKey(), record);
            }
        }
        for (BlockRecord source : nodes.values()) {
            MachineDefinition sourceDef = definition(source);
            if (sourceDef == null || !outputsEnergy(sourceDef) || source.energy() <= 0) {
                continue;
            }
            for (int[] face : FACES) {
                if (source.energy() <= 0) {
                    break;
                }
                BlockRecord neighbor = nodes.get(source.world() + ":"
                        + (source.x() + face[0]) + ":"
                        + (source.y() + face[1]) + ":"
                        + (source.z() + face[2]));
                if (neighbor == null || neighbor == source) {
                    continue;
                }
                MachineDefinition sinkDef = definition(neighbor);
                if (sinkDef == null || !acceptsEnergy(sinkDef)) {
                    continue;
                }
                int space = sinkDef.capacity() - neighbor.energy();
                if (space <= 0) {
                    continue;
                }
                if (sinkDef.energyType() != EnergyComponentType.CONSUMER && source.energy() <= neighbor.energy()) {
                    continue;
                }
                int rate = Math.max(1, Math.max(sourceDef.energyPerTick(), sinkDef.energyPerTick()));
                int move = Math.min(space, Math.min(source.energy(), rate));
                if (move <= 0) {
                    continue;
                }
                source.setEnergy(source.energy() - move);
                neighbor.setEnergy(neighbor.energy() + move);
            }
        }
    }

    private static boolean outputsEnergy(MachineDefinition definition) {
        return switch (definition.energyType()) {
            case GENERATOR, CAPACITOR, CONNECTOR, REGULATOR -> true;
            default -> false;
        };
    }

    private static boolean acceptsEnergy(MachineDefinition definition) {
        return switch (definition.energyType()) {
            case CONSUMER, CAPACITOR, CONNECTOR, REGULATOR -> true;
            default -> false;
        };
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
