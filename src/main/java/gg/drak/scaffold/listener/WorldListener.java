package gg.drak.scaffold.listener;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.storage.BlockStore;
import gg.drak.scaffold.storage.UserRecord;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldLoadEvent;

/**
 * Hydrates block cache and optionally gives the guide on join.
 */
public final class WorldListener extends AbstractConglomerate {
    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Scaffold.getBlockStore().loadChunk(event.getChunk());
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Scaffold.getBlockStore().unloadChunk(event.getChunk());
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent event) {
        Scaffold.getBlockStore().loadWorld(event.getWorld());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        BlockStore store = Scaffold.getBlockStore();
        UserRecord user = store.user(event.getPlayer().getUniqueId());
        Scaffold.getApi().items().get("scaffold_guide").ifPresent(item -> {
            var inventory = event.getPlayer().getInventory();
            boolean has = false;
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                var stack = inventory.getItem(slot);
                if (stack == null || !Scaffold.getApi().items().fromItem(stack).map(found -> found.getKey().getKey().equals("scaffold_guide")).orElse(false)) {
                    continue;
                }
                var replacement = item.createItem();
                replacement.setAmount(stack.getAmount());
                inventory.setItem(slot, replacement);
                has = true;
            }
            if (has) {
                if (!user.receivedGuide()) {
                    user.setReceivedGuide(true);
                    store.saveUser(user);
                }
                return;
            }
            if (user.receivedGuide() || !Scaffold.getMainConfig().isGiveGuideOnJoin()) {
                return;
            }
            inventory.addItem(item.createItem());
            user.setReceivedGuide(true);
            store.saveUser(user);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Scaffold.getBlockStore().saveUser(Scaffold.getBlockStore().user(event.getPlayer().getUniqueId()));
    }
}
