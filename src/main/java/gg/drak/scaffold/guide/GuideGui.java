package gg.drak.scaffold.guide;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ItemGroup;
import gg.drak.scaffold.api.ScaffoldItem;
import host.plas.bou.gui.AbstractInventoryGui;
import host.plas.bou.gui.GuiConfig;
import host.plas.bou.gui.GuiItems;
import host.plas.bou.gui.GuiLayout;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * In-game guide: groups on the first page, items when a group is opened.
 */
public final class GuideGui extends AbstractInventoryGui {
    private final ItemGroup group;

    public GuideGui(Player player) {
        this(player, null);
    }

    public GuideGui(Player player, ItemGroup group) {
        super(GuiConfig.builder(player).cornerColorFromTitle(Scaffold.getMessagesConfig().guideTitle()).build());
        this.group = group;
        this.populate();
    }

    public void open() {
        this.populate();
        this.player.openInventory(this.inventory);
    }

    private void populate() {
        String title = this.group == null ? Scaffold.getMessagesConfig().guideTitle() : this.group.getTitle();
        ItemStack[] contents = this.beginShell(GuiLayout.SIZE_LARGE, title);
        int[] slots = GuiLayout.listContentSlots(GuiLayout.SIZE_LARGE);
        if (this.group == null) {
            List<ItemGroup> groups = new ArrayList<>(Scaffold.getApi().groups().all());
            for (int i = 0; i < slots.length && i < groups.size(); i++) {
                ItemGroup entry = groups.get(i);
                contents[slots[i]] = GuiItems.button(entry.getIcon(), entry.getTitle(), "#AAAAAAOpen this category");
                this.bindSlot(slots[i], "group:" + entry.getKey().getKey());
            }
        } else {
            List<ScaffoldItem> items = new ArrayList<>();
            for (ScaffoldItem item : Scaffold.getApi().items().all()) {
                if (this.group.getKey().equals(item.getGroup())) {
                    items.add(item);
                }
            }
            for (int i = 0; i < slots.length && i < items.size(); i++) {
                ScaffoldItem item = items.get(i);
                contents[slots[i]] = item.createItem();
                this.bindSlot(slots[i], "item:" + item.getKey().getKey());
            }
            contents[GuiLayout.SIZE_LARGE - 5] = GuiItems.button(Material.ARROW, "#38C1FCBack");
            this.bindSlot(GuiLayout.SIZE_LARGE - 5, "back");
        }
        this.inventory.setContents(contents);
    }
}
