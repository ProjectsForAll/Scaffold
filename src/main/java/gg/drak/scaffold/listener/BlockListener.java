package gg.drak.scaffold.listener;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.config.PermissionsConfig;
import gg.drak.scaffold.item.ItemFactory;
import gg.drak.scaffold.machine.MachineDefinition;
import gg.drak.scaffold.machine.MachineGui;
import gg.drak.scaffold.machine.MachineInventories;
import gg.drak.scaffold.storage.BlockRecord;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;

/**
 * Places and breaks tracked custom blocks, and gates use with permissions.
 */
public final class BlockListener extends AbstractConglomerate {
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack stack = event.getItemInHand();
        ScaffoldItem item = Scaffold.getApi().items().fromItem(stack).orElse(null);
        if (item == null || !item.isBlock()) {
            return;
        }
        Player player = event.getPlayer();
        if (!this.may(player, Scaffold.getPermissionsConfig().placeWildcard(), Scaffold.getPermissionsConfig().placeNode(item.getKey().getKey()))) {
            event.setCancelled(true);
            player.sendMessage(Scaffold.color(Scaffold.getMessagesConfig().cannotPlace()));
            return;
        }
        if (item.getResearch() != null && !Scaffold.getApi().research().has(player.getUniqueId(), item.getResearch())) {
            event.setCancelled(true);
            player.sendMessage(Scaffold.color(Scaffold.getMessagesConfig().format(
                    Scaffold.getMessagesConfig().researchLocked(), "id", item.getKey().getKey())));
            return;
        }
        Scaffold.getBlockStore().put(event.getBlockPlaced().getLocation(), item.getKey().getKey());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        BlockRecord record = Scaffold.getBlockStore().get(event.getBlock().getLocation()).orElse(null);
        if (record == null) {
            return;
        }
        Player player = event.getPlayer();
        if (!this.may(player, Scaffold.getPermissionsConfig().breakWildcard(), Scaffold.getPermissionsConfig().breakNode(record.itemId()))) {
            event.setCancelled(true);
            player.sendMessage(Scaffold.color(Scaffold.getMessagesConfig().cannotBreak()));
            return;
        }
        Scaffold.getApi().items().get(record.itemId()).ifPresent(item -> {
            if (player.getGameMode() != GameMode.CREATIVE) {
                event.setDropItems(false);
                event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), item.createItem());
            }
        });
        for (var stack : MachineInventories.read(record).values()) {
            event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), stack);
        }
        Scaffold.getBlockStore().remove(event.getBlock().getLocation());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExplode(BlockExplodeEvent event) {
        this.stripCustom(event.blockList().iterator());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        this.stripCustom(event.blockList().iterator());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent event) {
        EquipmentSlot hand = event.getHand();
        if (hand != EquipmentSlot.HAND && hand != EquipmentSlot.OFF_HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.RIGHT_CLICK_AIR) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack stack = event.getItem();
        if (stack == null || stack.getType().isAir()) {
            stack = hand == EquipmentSlot.OFF_HAND
                    ? player.getInventory().getItemInOffHand()
                    : player.getInventory().getItemInMainHand();
        }
        ScaffoldItem item = Scaffold.getApi().items().fromItem(stack).orElse(null);
        if (this.isGuide(item)) {
            if (hand == EquipmentSlot.OFF_HAND && this.isGuide(Scaffold.getApi().items().fromItem(player.getInventory().getItemInMainHand()).orElse(null))) {
                return;
            }
            if (ItemFactory.ensureClickable(stack)) {
                if (hand == EquipmentSlot.OFF_HAND) {
                    player.getInventory().setItemInOffHand(stack);
                } else {
                    player.getInventory().setItemInMainHand(stack);
                }
            }
            this.denyInteract(event);
            if (!this.mayUseGuide(player)) {
                player.sendMessage(Scaffold.color(Scaffold.getMessagesConfig().noPermission()));
                return;
            }
            Scaffold.getInstance().sync(() -> {
                if (player.isOnline()) {
                    new gg.drak.scaffold.guide.GuideGui(player).open();
                }
            }, 1L);
            return;
        }
        if (action == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null && !player.isSneaking()) {
            if (this.openMachine(player, event.getClickedBlock())) {
                this.denyInteract(event);
                return;
            }
        }
        if (item == null) {
            return;
        }
        PermissionsConfig permissions = Scaffold.getPermissionsConfig();
        if (!this.may(player, permissions.useWildcard(), permissions.useNode(item.getKey().getKey()))) {
            event.setCancelled(true);
            player.sendMessage(Scaffold.color(Scaffold.getMessagesConfig().noPermission()));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        if (this.isGuide(Scaffold.getApi().items().fromItem(event.getItem()).orElse(null))) {
            event.setCancelled(true);
        }
    }

    private boolean openMachine(Player player, Block block) {
        BlockRecord record = Scaffold.getBlockStore().get(block.getLocation()).orElse(null);
        if (record == null) {
            return false;
        }
        MachineDefinition definition = Scaffold.getApi().machines()
                .get(gg.drak.scaffold.api.ScaffoldKeys.of(record.itemId())).orElse(null);
        if (definition == null) {
            return false;
        }
        ScaffoldItem item = Scaffold.getApi().items().get(record.itemId()).orElse(null);
        if (item == null) {
            return false;
        }
        PermissionsConfig permissions = Scaffold.getPermissionsConfig();
        if (!this.may(player, permissions.useWildcard(), permissions.useNode(item.getKey().getKey()))) {
            player.sendMessage(Scaffold.color(Scaffold.getMessagesConfig().noPermission()));
            return true;
        }
        Location location = block.getLocation();
        Scaffold.getInstance().sync(() -> {
            if (!player.isOnline()) {
                return;
            }
            if (Scaffold.getBlockStore().get(location).isEmpty()) {
                return;
            }
            new MachineGui(player, location, definition, item).open();
        }, 1L);
        return true;
    }

    private void denyInteract(PlayerInteractEvent event) {
        event.setCancelled(true);
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);
    }

    private boolean isGuide(ScaffoldItem item) {
        return item != null && item.getKey().getKey().equals("scaffold_guide");
    }

    private boolean mayUseGuide(Player player) {
        PermissionsConfig permissions = Scaffold.getPermissionsConfig();
        return this.may(player, permissions.useWildcard(), permissions.useNode("scaffold_guide"))
                || player.hasPermission(permissions.guide());
    }

    private void stripCustom(Iterator<Block> iterator) {
        while (iterator.hasNext()) {
            Block block = iterator.next();
            if (Scaffold.getBlockStore().get(block.getLocation()).isPresent()) {
                iterator.remove();
            }
        }
    }

    private boolean may(Player player, String wildcard, String node) {
        return player.hasPermission(wildcard) || player.hasPermission(node);
    }
}
