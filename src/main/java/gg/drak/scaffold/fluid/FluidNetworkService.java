package gg.drak.scaffold.fluid;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.api.registry.FluidAPI;
import gg.drak.scaffold.machine.MachineDefinition;
import gg.drak.scaffold.storage.BlockRecord;
import gg.drak.scaffold.storage.BlockStore;
import org.bukkit.Location;

/**
 * Fluids stored on block records, pushed through pipes each tick.
 */
public final class FluidNetworkService implements FluidAPI {
    private final BlockStore store;

    public FluidNetworkService(BlockStore store) {
        this.store = store;
    }

    @Override
    public String getFluid(Location location) {
        return this.store.get(location).map(BlockRecord::fluidId).orElse(null);
    }

    @Override
    public int getAmount(Location location) {
        return this.store.get(location).map(BlockRecord::fluidAmount).orElse(0);
    }

    @Override
    public void set(Location location, String fluidId, int amount) {
        this.store.get(location).ifPresent(record -> {
            record.setFluidId(fluidId);
            record.setFluidAmount(amount);
        });
    }

    public void tick() {
        int range = Scaffold.getMainConfig().getFluidRange();
        for (BlockRecord pipe : this.store.loadedBlocks()) {
            MachineDefinition definition = Scaffold.getApi().machines()
                    .get(gg.drak.scaffold.api.ScaffoldKeys.of(pipe.itemId())).orElse(null);
            if (definition == null || definition.kind() != MachineKind.FLUID_PIPE) {
                continue;
            }
            if (pipe.fluidAmount() <= 0 || pipe.fluidId() == null) {
                continue;
            }
            for (BlockRecord other : this.store.loadedBlocks()) {
                if (other == pipe || !other.world().equals(pipe.world())) {
                    continue;
                }
                MachineDefinition otherDef = Scaffold.getApi().machines()
                        .get(gg.drak.scaffold.api.ScaffoldKeys.of(other.itemId())).orElse(null);
                if (otherDef == null) {
                    continue;
                }
                if (otherDef.kind() != MachineKind.FLUID_PIPE && otherDef.kind() != MachineKind.FLUID_TANK) {
                    continue;
                }
                int dx = Math.abs(pipe.x() - other.x());
                int dy = Math.abs(pipe.y() - other.y());
                int dz = Math.abs(pipe.z() - other.z());
                if (dx + dy + dz > range || dx + dy + dz == 0) {
                    continue;
                }
                if (other.fluidId() != null && !other.fluidId().equals(pipe.fluidId()) && other.fluidAmount() > 0) {
                    continue;
                }
                int move = Math.min(64, pipe.fluidAmount());
                if (move <= 0) {
                    continue;
                }
                pipe.setFluidAmount(pipe.fluidAmount() - move);
                other.setFluidId(pipe.fluidId());
                other.setFluidAmount(other.fluidAmount() + move);
                if (pipe.fluidAmount() <= 0) {
                    pipe.setFluidId(null);
                }
                break;
            }
        }
    }
}
