package gg.drak.scaffold.machine;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.ScaffoldApiImpl;
import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.storage.BlockRecord;
import host.plas.bou.scheduling.TaskManager;

/**
 * Folia-safe repeating tick that runs energy, fluid, cargo, and processors.
 */
public final class MachineTicker {
    public void start() {
        long period = Math.max(1L, Scaffold.getMainConfig().getTickRate());
        TaskManager.runTaskTimer(this::tick, period, period);
    }

    private void tick() {
        ScaffoldApiImpl api = Scaffold.apiImpl();
        api.energyService().tick();
        api.fluidService().tick();
        api.cargoService().tick();
        int cap = Scaffold.getMainConfig().getMaxMachinesPerChunk();
        int processed = 0;
        for (BlockRecord record : Scaffold.getBlockStore().loadedBlocks()) {
            if (processed >= cap * 64) {
                break;
            }
            MachineDefinition definition = api.machines().get(gg.drak.scaffold.api.ScaffoldKeys.of(record.itemId())).orElse(null);
            if (definition == null) {
                continue;
            }
            if (definition.kind() == MachineKind.ELECTRIC_PROCESSOR || definition.kind() == MachineKind.HYDRAULIC_PROCESSOR) {
                int cost = Math.max(1, definition.energyPerTick());
                if (record.energy() >= cost) {
                    record.setEnergy(record.energy() - cost);
                }
            }
            processed++;
        }
    }
}
