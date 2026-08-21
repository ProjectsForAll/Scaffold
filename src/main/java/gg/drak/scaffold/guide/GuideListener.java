package gg.drak.scaffold.guide;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.listener.AbstractConglomerate;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

/**
 * Handles clicks for Scaffold's guide only. Other BOU GUIs must be left alone
 * so their pagination and slot actions still fire.
 */
public final class GuideListener extends AbstractConglomerate {
    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getView().getTopInventory().getHolder();
        if (!(holder instanceof GuideGui gui)) {
            return;
        }

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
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
        Scaffold.getInstance().sync(() -> {
            if (player.isOnline()) {
                gui.click(bound);
            }
        }, 1L);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getView().getTopInventory().getHolder();
        if (holder instanceof GuideGui gui && event.getPlayer() instanceof Player player) {
            GuideBookmark.saveIfLeaving(player, gui);
        }
    }
}
