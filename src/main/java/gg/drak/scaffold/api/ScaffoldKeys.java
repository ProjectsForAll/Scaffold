package gg.drak.scaffold.api;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Locale;

/**
 * Persistent data keys used on items and (where needed) blocks.
 */
public final class ScaffoldKeys {
    public static final String NAMESPACE = "scaffold";
    public static final NamespacedKey ITEM_ID = new NamespacedKey(NAMESPACE, "id");

    private ScaffoldKeys() {
    }

    /**
     * @param id path only, such as {@code steel_ingot}, or a full {@code namespace:path}
     * @return {@code scaffold:<id>} (or the given namespace), or {@code null} if the id is not a valid key
     */
    public static NamespacedKey of(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String namespace = NAMESPACE;
        String path = id;
        int colon = id.indexOf(':');
        if (colon >= 0) {
            namespace = id.substring(0, colon);
            path = id.substring(colon + 1);
        }
        namespace = namespace.toLowerCase(Locale.ROOT);
        path = path.toLowerCase(Locale.ROOT);
        if (!isNamespace(namespace) || !isPath(path)) {
            return null;
        }
        return new NamespacedKey(namespace, path);
    }

    private static boolean isNamespace(String value) {
        if (value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (character >= 'a' && character <= 'z') {
                continue;
            }
            if (character >= '0' && character <= '9') {
                continue;
            }
            if (character == '_' || character == '-' || character == '.') {
                continue;
            }
            return false;
        }
        return true;
    }

    private static boolean isPath(String value) {
        if (value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (character >= 'a' && character <= 'z') {
                continue;
            }
            if (character >= '0' && character <= '9') {
                continue;
            }
            if (character == '_' || character == '-' || character == '.' || character == '/') {
                continue;
            }
            return false;
        }
        return true;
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
