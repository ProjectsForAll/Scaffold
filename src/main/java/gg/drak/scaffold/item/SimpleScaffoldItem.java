package gg.drak.scaffold.item;

import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.api.ScaffoldKeys;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Mutable item definition used by the built-in catalog and addons.
 */
public final class SimpleScaffoldItem implements ScaffoldItem {
    private final NamespacedKey key;
    private NamespacedKey group;
    private Material material;
    private String displayName;
    private List<String> lore;
    private boolean enabled;
    private boolean block;
    private NamespacedKey research;

    public SimpleScaffoldItem(NamespacedKey key, NamespacedKey group, Material material, String displayName, List<String> lore, boolean block) {
        this.key = key;
        this.group = group;
        this.material = material;
        this.displayName = displayName;
        this.lore = lore == null ? new ArrayList<>() : new ArrayList<>(lore);
        this.enabled = true;
        this.block = block;
    }

    @Override
    public NamespacedKey getKey() {
        return this.key;
    }

    @Override
    public NamespacedKey getGroup() {
        return this.group;
    }

    public void setGroup(NamespacedKey group) {
        this.group = group;
    }

    @Override
    public Material getMaterial() {
        return this.material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    @Override
    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public List<String> getLore() {
        return this.lore;
    }

    public void setLore(List<String> lore) {
        this.lore = lore == null ? new ArrayList<>() : new ArrayList<>(lore);
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean isBlock() {
        return this.block;
    }

    public void setBlock(boolean block) {
        this.block = block;
    }

    @Override
    public NamespacedKey getResearch() {
        return this.research;
    }

    public void setResearch(NamespacedKey research) {
        this.research = research;
    }

    @Override
    public ItemStack createItem() {
        ItemStack stack = ItemFactory.make(this.material, this.displayName, this.lore);
        ScaffoldKeys.writeId(stack, this.key.getKey());
        if (this.key.getKey().equals("scaffold_guide")) {
            ItemFactory.markClickable(stack);
        }
        return stack;
    }
}
