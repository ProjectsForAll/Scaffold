package gg.drak.scaffold.machine;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.ScaffoldApiImpl;
import gg.drak.scaffold.storage.BlockRecord;
import host.plas.bou.scheduling.TaskManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;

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
        refreshOpenGuis();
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
            if (guiOpen(record)) {
                processed++;
                continue;
            }
            MachineProcessor.tick(record, definition);
            processed++;
        }
    }

    private static void refreshOpenGuis() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            InventoryHolder holder = player.getOpenInventory().getTopInventory().getHolder();
            if (holder instanceof MachineGui gui) {
                gui.refreshEnergy();
            }
        }
    }

    private static boolean guiOpen(BlockRecord record) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            InventoryHolder holder = player.getOpenInventory().getTopInventory().getHolder();
            if (holder instanceof MachineGui gui && gui.isAt(record.world(), record.x(), record.y(), record.z())) {
                return true;
            }
        }
        return false;
    }
}
