package gg.drak.scaffold.guide;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldKeys;
import gg.drak.scaffold.listener.AbstractConglomerate;
import host.plas.bou.gui.AbstractInventoryGui;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.InventoryHolder;

/**
 * Handles guide clicks.
 */
public final class GuideListener extends AbstractConglomerate {
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof GuideGui gui)) {
            if (holder instanceof AbstractInventoryGui) {
                event.setCancelled(true);
            }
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
        if (bound.equals("back")) {
            new GuideGui(player).open();
            return;
        }
        if (bound.startsWith("group:")) {
            Scaffold.getApi().groups().get(ScaffoldKeys.of(bound.substring("group:".length())))
                    .ifPresent(group -> new GuideGui(player, group).open());
        }
    }
}
