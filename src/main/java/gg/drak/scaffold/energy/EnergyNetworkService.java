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

/**
 * Energy stored on {@link BlockRecord}s plus a simple range-based distribute tick.
 */
public final class EnergyNetworkService implements EnergyAPI {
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

    /**
     * Pulls from generators/capacitors and fills nearby consumers.
     */
    public void tick() {
        int range = Scaffold.getMainConfig().getEnergyRange();
        for (BlockRecord generator : this.store.loadedBlocks()) {
            MachineDefinition definition = definition(generator);
            if (definition == null) {
                continue;
            }
            if (definition.kind() == MachineKind.FUEL_GENERATOR || definition.kind() == MachineKind.SOLAR_GENERATOR
                    || definition.kind() == MachineKind.DIESEL_GENERATOR) {
                if ((definition.kind() == MachineKind.FUEL_GENERATOR || definition.kind() == MachineKind.DIESEL_GENERATOR)
                        && !MachineInventories.hasFuel(generator)) {
                    continue;
                }
                if (definition.kind() == MachineKind.SOLAR_GENERATOR && !daylight(generator)) {
                    continue;
                }
                int cap = definition.capacity();
                generator.setEnergy(Math.min(cap, generator.energy() + definition.energyPerTick()));
            }
        }
        for (BlockRecord source : this.store.loadedBlocks()) {
            MachineDefinition definition = definition(source);
            if (definition == null) {
                continue;
            }
            if (definition.energyType() != EnergyComponentType.GENERATOR
                    && definition.energyType() != EnergyComponentType.CAPACITOR
                    && definition.energyType() != EnergyComponentType.REGULATOR) {
                continue;
            }
            if (source.energy() <= 0) {
                continue;
            }
            World world = world(source);
            if (world == null) {
                continue;
            }
            for (BlockRecord consumer : this.store.loadedBlocks()) {
                if (consumer == source || !consumer.world().equals(source.world())) {
                    continue;
                }
                MachineDefinition consumerDef = definition(consumer);
                if (consumerDef == null || consumerDef.energyType() != EnergyComponentType.CONSUMER) {
                    continue;
                }
                if (distance(source, consumer) > range) {
                    continue;
                }
                int space = consumerDef.capacity() - consumer.energy();
                if (space <= 0 || source.energy() <= 0) {
                    continue;
                }
                int move = Math.min(space, Math.min(source.energy(), Math.max(1, consumerDef.energyPerTick())));
                source.setEnergy(source.energy() - move);
                consumer.setEnergy(consumer.energy() + move);
            }
        }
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

    private static double distance(BlockRecord a, BlockRecord b) {
        int dx = a.x() - b.x();
        int dy = a.y() - b.y();
        int dz = a.z() - b.z();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
