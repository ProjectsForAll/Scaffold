package gg.drak.scaffold.guide;

import gg.drak.scaffold.listener.AbstractConglomerate;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.InventoryHolder;

/**
 * Handles clicks for Scaffold's guide only. Other BOU GUIs must be left alone
 * so their pagination and slot actions still fire.
 */
public final class GuideListener extends AbstractConglomerate {
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof GuideGui gui)) {
            return;
        }

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= event.getView().getTopInventory().getSize()) {
            return;
        }

        String bound = gui.getKeyAtSlot(slot);
        if (bound == null) {
            return;
        }
        gui.click(bound);
    }
}
