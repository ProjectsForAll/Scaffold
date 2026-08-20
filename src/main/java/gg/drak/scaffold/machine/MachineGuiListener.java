package gg.drak.scaffold.machine;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.listener.AbstractConglomerate;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/**
 * Handles Scaffold machine menus only. Other BOU GUIs are left untouched.
 */
public final class MachineGuiListener extends AbstractConglomerate {
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof MachineGui gui)) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player)) {
            event.setCancelled(true);
            return;
        }
        int topSize = event.getView().getTopInventory().getSize();
        int slot = event.getRawSlot();
        if (slot >= 0 && slot < topSize && gui.isStorageSlot(slot)) {
            Scaffold.getInstance().sync(gui::saveFromInventory, 1L);
            return;
        }
        if (slot >= topSize && event.isShiftClick()) {
            event.setCancelled(true);
            ItemStack moving = event.getCurrentItem();
            if (moving == null || moving.getType().isAir()) {
                return;
            }
            ItemStack remaining = moving.clone();
            for (int storage : gui.storageSlots()) {
                if (remaining.getAmount() <= 0) {
                    break;
                }
                ItemStack current = event.getView().getTopInventory().getItem(storage);
                if (current == null || current.getType().isAir()) {
                    int max = remaining.getMaxStackSize();
                    if (remaining.getAmount() <= max) {
                        event.getView().getTopInventory().setItem(storage, remaining);
                        remaining = new ItemStack(org.bukkit.Material.AIR);
                        break;
                    }
                    ItemStack placed = remaining.clone();
                    placed.setAmount(max);
                    remaining.setAmount(remaining.getAmount() - max);
                    event.getView().getTopInventory().setItem(storage, placed);
                    continue;
                }
                if (current.isSimilar(remaining) && current.getAmount() < current.getMaxStackSize()) {
                    int space = current.getMaxStackSize() - current.getAmount();
                    int move = Math.min(space, remaining.getAmount());
                    current.setAmount(current.getAmount() + move);
                    remaining.setAmount(remaining.getAmount() - move);
                    event.getView().getTopInventory().setItem(storage, current);
                }
            }
            event.setCurrentItem(remaining.getType().isAir() || remaining.getAmount() <= 0 ? null : remaining);
            Scaffold.getInstance().sync(gui::saveFromInventory, 1L);
            return;
        }
        if (slot >= topSize) {
            return;
        }
        event.setCancelled(true);
        String bound = gui.getKeyAtSlot(slot);
        if (bound != null) {
            gui.click(bound);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof MachineGui gui)) {
            return;
        }
        int topSize = event.getView().getTopInventory().getSize();
        for (int slot : event.getRawSlots()) {
            if (slot < topSize && !gui.isStorageSlot(slot)) {
                event.setCancelled(true);
                return;
            }
        }
        Scaffold.getInstance().sync(gui::saveFromInventory, 1L);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof MachineGui gui) {
            gui.saveFromInventory();
        }
    }
}
