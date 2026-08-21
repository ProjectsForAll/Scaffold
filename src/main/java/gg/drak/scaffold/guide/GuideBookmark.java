package gg.drak.scaffold.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ItemGroup;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.api.ScaffoldKeys;
import gg.drak.scaffold.storage.UserRecord;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * Remembers the last guide page a player had open.
 */
public final class GuideBookmark {
    private GuideBookmark() {
    }

    public static void save(Player player, GuideGui gui) {
        UserRecord user = Scaffold.getBlockStore().user(player.getUniqueId());
        JsonObject root = parse(user.statsJson());
        JsonObject guide = new JsonObject();
        if (gui.group() != null) {
            guide.addProperty("group", gui.group().getKey().getKey());
        }
        guide.addProperty("page", gui.page());
        if (gui.recipeItem() != null) {
            guide.addProperty("item", gui.recipeItem().getKey().getKey());
            guide.addProperty("recipe", gui.recipeIndex());
        } else if (gui.vanillaMaterial() != null) {
            guide.addProperty("item", "vanilla:" + gui.vanillaMaterial().name());
            guide.addProperty("recipe", gui.recipeIndex());
        }
        JsonArray trail = new JsonArray();
        for (GuideGui.RecipeCursor cursor : gui.trail()) {
            trail.add(cursor.itemId() + ":" + cursor.recipeIndex());
        }
        if (!trail.isEmpty()) {
            guide.add("trail", trail);
        }
        root.add("guide", guide);
        user.setStatsJson(root.toString());
        Scaffold.getBlockStore().saveUser(user);
    }

    public static void saveIfLeaving(Player player, GuideGui gui) {
        Scaffold.getInstance().sync(() -> {
            if (!player.isOnline()) {
                save(player, gui);
                return;
            }
            InventoryHolder holder = player.getOpenInventory().getTopInventory().getHolder();
            if (holder instanceof GuideGui) {
                return;
            }
            save(player, gui);
        }, 1L);
    }

    public static void open(Player player) {
        restore(player).open();
    }

    public static GuideGui restore(Player player) {
        UserRecord user = Scaffold.getBlockStore().user(player.getUniqueId());
        JsonObject root = parse(user.statsJson());
        JsonElement raw = root.get("guide");
        if (raw == null || !raw.isJsonObject()) {
            return new GuideGui(player);
        }
        JsonObject guide = raw.getAsJsonObject();
        ItemGroup group = null;
        if (guide.has("group")) {
            group = Scaffold.getApi().groups().get(ScaffoldKeys.of(guide.get("group").getAsString())).orElse(null);
        }
        int page = guide.has("page") ? Math.max(0, guide.get("page").getAsInt()) : 0;
        ScaffoldItem item = null;
        Material vanilla = null;
        int recipe = 0;
        if (guide.has("item")) {
            String itemId = guide.get("item").getAsString();
            recipe = guide.has("recipe") ? Math.max(0, guide.get("recipe").getAsInt()) : 0;
            if (itemId.startsWith("vanilla:")) {
                vanilla = Material.matchMaterial(itemId.substring("vanilla:".length()));
            } else {
                item = Scaffold.getApi().items().get(itemId).orElse(null);
            }
        }
        List<GuideGui.RecipeCursor> trail = new ArrayList<>();
        if (guide.has("trail") && guide.get("trail").isJsonArray()) {
            for (JsonElement entry : guide.getAsJsonArray("trail")) {
                String token = entry.getAsString();
                int colon = token.lastIndexOf(':');
                if (colon <= 0) {
                    continue;
                }
                String id = token.substring(0, colon);
                int index = 0;
                try {
                    index = Integer.parseInt(token.substring(colon + 1));
                } catch (NumberFormatException ignored) {
                    continue;
                }
                if (knownView(id)) {
                    trail.add(new GuideGui.RecipeCursor(id, Math.max(0, index)));
                }
            }
        }
        if (item == null && vanilla == null && group == null) {
            return new GuideGui(player);
        }
        return new GuideGui(player, group, page, item, vanilla, recipe, trail);
    }

    private static boolean knownView(String id) {
        String token = id.startsWith("vanilla:") ? id.substring("vanilla:".length()) : id;
        if (Scaffold.getApi().items().get(token).isPresent()) {
            return true;
        }
        Material material = Material.matchMaterial(token);
        return material != null && !material.isAir();
    }

    private static JsonObject parse(String stats) {
        try {
            JsonElement element = JsonParser.parseString(stats == null || stats.isBlank() ? "{}" : stats);
            if (element.isJsonObject()) {
                return element.getAsJsonObject();
            }
        } catch (RuntimeException ignored) {
            // Replace corrupt stats with a fresh object.
        }
        return new JsonObject();
    }
}
