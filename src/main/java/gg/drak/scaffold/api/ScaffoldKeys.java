package gg.drak.scaffold.api;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

/**
 * Persistent data keys used on items and (where needed) blocks.
 */
public final class ScaffoldKeys {
    public static final String NAMESPACE = "scaffold";
    public static final NamespacedKey ITEM_ID = new NamespacedKey(NAMESPACE, "id");

    private ScaffoldKeys() {
    }

    /**
     * @param id path only, such as {@code steel_ingot}
     * @return {@code scaffold:<id>}
     */
    public static NamespacedKey of(String id) {
        if (id == null) {
            return null;
        }
        if (id.contains(":")) {
            String[] parts = id.split(":", 2);
            return new NamespacedKey(parts[0], parts[1]);
        }
        return new NamespacedKey(NAMESPACE, id);
    }

    /**
     * @param stack item stack
     * @return stored item id path, or {@code null}
     */
    public static String readId(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) {
            return null;
        }
        return stack.getItemMeta().getPersistentDataContainer().get(ITEM_ID, PersistentDataType.STRING);
    }

    /**
     * Writes the Scaffold id onto a stack.
     *
     * @param stack stack to tag
     * @param id path id
     */
    public static void writeId(ItemStack stack, String id) {
        if (stack == null || id == null) {
            return;
        }
        stack.editMeta(meta -> meta.getPersistentDataContainer().set(ITEM_ID, PersistentDataType.STRING, id));
    }
}
