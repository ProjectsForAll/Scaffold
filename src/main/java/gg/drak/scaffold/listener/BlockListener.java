package gg.drak.scaffold.listener;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.config.PermissionsConfig;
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

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null && !event.getPlayer().isSneaking()) {
            if (this.openMachine(event.getPlayer(), event.getClickedBlock())) {
                event.setCancelled(true);
                event.setUseInteractedBlock(Event.Result.DENY);
                event.setUseItemInHand(Event.Result.DENY);
                return;
            }
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) {
            return;
        }
        ItemStack stack = event.getItem();
        ScaffoldItem item = Scaffold.getApi().items().fromItem(stack).orElse(null);
        if (item == null) {
            return;
        }
        Player player = event.getPlayer();
        PermissionsConfig permissions = Scaffold.getPermissionsConfig();
        if (!this.may(player, permissions.useWildcard(), permissions.useNode(item.getKey().getKey()))) {
            event.setCancelled(true);
            player.sendMessage(Scaffold.color(Scaffold.getMessagesConfig().noPermission()));
            return;
        }
        if (item.getKey().getKey().equals("scaffold_guide")) {
            event.setCancelled(true);
            new gg.drak.scaffold.guide.GuideGui(player).open();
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
