package gg.drak.scaffold.machine;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ItemGroup;
import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.item.ItemFactory;
import gg.drak.scaffold.storage.BlockRecord;
import host.plas.bou.gui.AbstractInventoryGui;
import host.plas.bou.gui.GuiConfig;
import host.plas.bou.gui.GuiItems;
import host.plas.bou.gui.GuiLayout;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Per-block machine menu opened by right-clicking a placed Scaffold machine.
 */
public final class MachineGui extends AbstractInventoryGui {
    private final Location location;
    private final MachineDefinition definition;
    private final ScaffoldItem item;
    private final Set<Integer> storageSlots = new HashSet<>();

    public MachineGui(Player player, Location location, MachineDefinition definition, ScaffoldItem item) {
        super(GuiConfig.builder(player).cornerColorFromTitle(item.getDisplayName()).build());
        this.location = location.clone();
        this.definition = definition;
        this.item = item;
        this.populate();
    }

    public void open() {
        this.populate();
        this.player.openInventory(this.inventory);
    }

    public Location location() {
        return this.location.clone();
    }

    public MachineDefinition definition() {
        return this.definition;
    }

    public Set<Integer> storageSlots() {
        return Set.copyOf(this.storageSlots);
    }

    public boolean isStorageSlot(int slot) {
        return this.storageSlots.contains(slot);
    }

    public boolean isAt(String world, int x, int y, int z) {
        return this.location.getWorld() != null
                && this.location.getWorld().getName().equals(world)
                && this.location.getBlockX() == x
                && this.location.getBlockY() == y
                && this.location.getBlockZ() == z;
    }

    public void saveFromInventory() {
        BlockRecord record = Scaffold.getBlockStore().get(this.location).orElse(null);
        if (record == null) {
            return;
        }
        Map<Integer, ItemStack> slots = new HashMap<>();
        for (int slot : this.storageSlots) {
            ItemStack stack = this.inventory.getItem(slot);
            if (stack != null && !stack.getType().isAir()) {
                slots.put(slot, stack.clone());
            }
        }
        MachineInventories.write(record, slots, MachineInventories.progress(record));
        Scaffold.getBlockStore().save(record);
    }

    public void click(String bound) {
        if (bound.equals("craft")) {
            this.saveFromInventory();
            BlockRecord record = Scaffold.getBlockStore().get(this.location).orElse(null);
            if (record != null) {
                MachineProcessor.craftOnce(record, this.definition);
                Scaffold.getBlockStore().save(record);
            }
            this.open();
            return;
        }
        if (!bound.startsWith("channel:")) {
            return;
        }
        int channel;
        try {
            channel = Integer.parseInt(bound.substring("channel:".length()));
        } catch (NumberFormatException exception) {
            return;
        }
        Scaffold.getBlockStore().get(this.location).ifPresent(record -> {
            record.setCargoChannel(channel);
            Scaffold.getBlockStore().save(record);
        });
        this.open();
    }

    private void populate() {
        this.storageSlots.clear();
        BlockRecord record = Scaffold.getBlockStore().get(this.location).orElse(null);
        String title = this.item.getDisplayName();
        ItemStack[] contents = this.beginShell(GuiLayout.SIZE_LARGE, title);
        MachineKind kind = this.definition.kind();

        contents[4] = this.statusItem(record);
        this.bindSlot(4, "info");

        if (kind == MachineKind.CARGO_INPUT || kind == MachineKind.CARGO_OUTPUT || kind == MachineKind.CARGO_MANAGER
                || kind == MachineKind.CARGO_CONNECTOR) {
            this.populateCargo(contents, record);
        } else if (kind == MachineKind.FLUID_TANK || kind == MachineKind.FLUID_PIPE || kind == MachineKind.FLUID_PUMP) {
            this.populateFluid(contents, record);
        } else {
            this.populateProcessing(contents, record);
        }

        this.inventory.setContents(contents);
    }

    public void refreshEnergy() {
        if (this.definition.kind() == MachineKind.MANUAL_MULTIBLOCK
                || this.definition.kind() == MachineKind.CARGO_INPUT
                || this.definition.kind() == MachineKind.CARGO_OUTPUT
                || this.definition.kind() == MachineKind.CARGO_MANAGER
                || this.definition.kind() == MachineKind.CARGO_CONNECTOR
                || this.definition.kind() == MachineKind.FLUID_TANK
                || this.definition.kind() == MachineKind.FLUID_PIPE
                || this.definition.kind() == MachineKind.FLUID_PUMP) {
            return;
        }
        BlockRecord record = Scaffold.getBlockStore().get(this.location).orElse(null);
        this.inventory.setItem(4, this.statusItem(record));
        this.inventory.setItem(22, this.energyItem(record));
    }

    private void populateProcessing(ItemStack[] contents, BlockRecord record) {
        Map<Integer, ItemStack> stored = record == null ? Map.of() : MachineInventories.read(record);
        for (int slot : MachineInventories.inputSlots(this.definition.kind())) {
            this.storageSlots.add(slot);
            contents[slot] = stored.get(slot);
        }
        for (int slot : MachineInventories.outputSlots(this.definition.kind())) {
            this.storageSlots.add(slot);
            contents[slot] = stored.get(slot);
        }
        if (this.definition.kind() == MachineKind.MANUAL_MULTIBLOCK) {
            contents[22] = GuiItems.button(
                    Material.LIME_DYE,
                    "#00FC88Craft",
                    "#AAAAAAClick to craft one item.",
                    "#7f8c8dEach click crafts once."
            );
            this.bindSlot(22, "craft");
        } else {
            contents[22] = this.energyItem(record);
            this.bindSlot(22, "energy");
        }
        if (this.definition.kind() == MachineKind.FUEL_GENERATOR || this.definition.kind() == MachineKind.DIESEL_GENERATOR) {
            contents[12] = GuiItems.button(Material.COAL, "#FFAA00Fuel", "#AAAAAAPlace fuel in the slot to the right.");
            this.bindSlot(12, "fuel-label");
        } else if (MachineInventories.inputSlots(this.definition.kind()).length > 0) {
            contents[18] = GuiItems.button(Material.HOPPER, "#00FC88Input", "#AAAAAAPlace ingredients in the slots to the right.");
            this.bindSlot(18, "input-label");
            contents[23] = GuiItems.button(Material.DROPPER, "#FFAA00Output", "#AAAAAAProducts appear in the slots to the right.");
            this.bindSlot(23, "output-label");
        }
    }

    private void populateCargo(ItemStack[] contents, BlockRecord record) {
        int current = record == null ? 0 : record.cargoChannel();
        Material[] wools = {
                Material.WHITE_WOOL, Material.ORANGE_WOOL, Material.MAGENTA_WOOL, Material.LIGHT_BLUE_WOOL,
                Material.YELLOW_WOOL, Material.LIME_WOOL, Material.PINK_WOOL, Material.GRAY_WOOL,
                Material.LIGHT_GRAY_WOOL, Material.CYAN_WOOL, Material.PURPLE_WOOL, Material.BLUE_WOOL,
                Material.BROWN_WOOL, Material.GREEN_WOOL, Material.RED_WOOL, Material.BLACK_WOOL
        };
        int[] slots = GuiLayout.listContentSlots(GuiLayout.SIZE_LARGE);
        for (int channel = 0; channel < 16 && channel < slots.length; channel++) {
            boolean selected = channel == current;
            contents[slots[channel]] = GuiItems.button(
                    wools[channel],
                    (selected ? "#00FC88" : "#AAAAAA") + "Channel " + channel,
                    selected ? "#00FC88Currently selected" : "#38C1FCClick to select"
            );
            this.bindSlot(slots[channel], "channel:" + channel);
        }
    }

    private void populateFluid(ItemStack[] contents, BlockRecord record) {
        String fluid = record == null || record.fluidId() == null ? "empty" : record.fluidId();
        int amount = record == null ? 0 : record.fluidAmount();
        contents[22] = GuiItems.button(
                Material.BUCKET,
                "#55FFFFFluid",
                "#AAAAAAType: &f" + fluid,
                "#AAAAAAAmount: &f" + amount
        );
        this.bindSlot(22, "fluid");
    }

    private ItemStack statusItem(BlockRecord record) {
        ItemGroup group = Scaffold.getApi().groups().get(this.item.getGroup()).orElse(null);
        return ItemFactory.withExtraLore(
                this.item.createItem(),
                "#AAAAAAId: &f" + this.item.getKey().getKey(),
                group == null ? "#AAAAAA" : "#AAAAAAGroup: " + group.getTitle(),
                "#AAAAAAKind: &f" + this.definition.kind().name(),
                record == null ? "#FF5555Not stored" : "#AAAAAAEnergy: &f" + record.energy() + "&7/&f" + this.definition.capacity() + " J"
        );
    }

    private ItemStack energyItem(BlockRecord record) {
        int energy = record == null ? 0 : record.energy();
        int cap = Math.max(0, this.definition.capacity());
        Material material = energy <= 0 ? Material.RED_STAINED_GLASS_PANE
                : energy >= cap ? Material.LIME_STAINED_GLASS_PANE : Material.YELLOW_STAINED_GLASS_PANE;
        return GuiItems.button(
                material,
                "#FFAA00Energy",
                "#AAAAAA" + energy + " / " + cap + " J",
                "#AAAAAAUse: &f" + this.definition.energyPerTick() + " J/t",
                "#AAAAAAProgress: &f" + (record == null ? 0 : MachineInventories.progress(record))
        );
    }
}
