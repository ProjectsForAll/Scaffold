package gg.drak.scaffold.item;

import host.plas.bou.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds display items without depending on BOU ItemUtils (not present in 1.19.1).
 */
public final class ItemFactory {
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private ItemFactory() {
    }

    public static ItemStack make(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material == null ? Material.STONE : material);
        stack.editMeta(meta -> apply(meta, name, lore));
        return stack;
    }

    public static Component component(String text) {
        if (text == null || text.isBlank()) {
            return Component.empty();
        }
        return LEGACY.deserialize(ColorUtils.colorizeHard(text));
    }

    public static ItemStack withExtraLore(ItemStack stack, String... extraLines) {
        ItemStack clone = stack.clone();
        clone.editMeta(meta -> {
            List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
            if (!lore.isEmpty()) {
                lore.add(Component.empty());
            }
            for (String line : extraLines) {
                lore.add(component(line));
            }
            meta.lore(lore);
        });
        return clone;
    }

    private static void apply(ItemMeta meta, String name, List<String> lore) {
        meta.displayName(component(name));
        if (lore == null || lore.isEmpty()) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(component(line));
        }
        meta.lore(lines);
    }
}
