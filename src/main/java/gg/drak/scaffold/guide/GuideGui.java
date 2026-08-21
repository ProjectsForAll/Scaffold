package gg.drak.scaffold.guide;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ItemGroup;
import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.api.ScaffoldKeys;
import gg.drak.scaffold.config.MessagesConfig;
import gg.drak.scaffold.machine.MachineDefinition;
import gg.drak.scaffold.recipe.ScaffoldRecipe;
import host.plas.bou.gui.AbstractInventoryGui;
import host.plas.bou.gui.GuiConfig;
import host.plas.bou.gui.GuiItems;
import host.plas.bou.gui.GuiLayout;
import host.plas.bou.gui.MenuUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Slimefun / Pylon style guide: categories, items, then a recipe page
 * (3x3 inputs, workstation, result). Ingredients and the workstation are clickable.
 */
public final class GuideGui extends AbstractInventoryGui {
    private static final int[] RECIPE_GRID = {10, 11, 12, 19, 20, 21, 28, 29, 30};
    private static final int RECIPE_TYPE_SLOT = 23;
    private static final int RECIPE_RESULT_SLOT = 25;

    private final ItemGroup group;
    private final int page;
    private final ScaffoldItem recipeItem;
    private final int recipeIndex;
    private final List<RecipeCursor> trail;
    private int maxPage = 1;

    public GuideGui(Player player) {
        this(player, null, 0, null, 0, List.of());
    }

    public GuideGui(Player player, ItemGroup group) {
        this(player, group, 0, null, 0, List.of());
    }

    public GuideGui(Player player, ItemGroup group, int page) {
        this(player, group, page, null, 0, List.of());
    }

    public GuideGui(Player player, ItemGroup group, int page, ScaffoldItem recipeItem, int recipeIndex, List<RecipeCursor> trail) {
        super(GuiConfig.builder(player).cornerColorFromTitle(Scaffold.getMessagesConfig().guideTitle()).build());
        this.group = group;
        this.page = Math.max(0, page);
        this.recipeItem = recipeItem;
        this.recipeIndex = Math.max(0, recipeIndex);
        this.trail = List.copyOf(trail);
        this.populate();
    }

    public ItemGroup group() {
        return this.group;
    }

    public int page() {
        return this.page;
    }

    public ScaffoldItem recipeItem() {
        return this.recipeItem;
    }

    public int recipeIndex() {
        return this.recipeIndex;
    }

    public List<RecipeCursor> trail() {
        return this.trail;
    }

    public void open() {
        this.populate();
        this.player.openInventory(this.inventory);
    }

    public void click(String bound) {
        if (bound.equals("back")) {
            this.goBack();
            return;
        }
        if (bound.equals("prev")) {
            new GuideGui(this.player, this.group, this.page - 1, null, 0, List.of()).open();
            return;
        }
        if (bound.equals("next")) {
            new GuideGui(this.player, this.group, this.page + 1, null, 0, List.of()).open();
            return;
        }
        if (bound.startsWith("group:")) {
            Scaffold.getApi().groups().get(ScaffoldKeys.of(bound.substring("group:".length())))
                    .ifPresent(next -> new GuideGui(this.player, next).open());
            return;
        }
        if (bound.startsWith("item:")) {
            this.openRecipe(bound.substring("item:".length()), 0, false);
            return;
        }
        if (bound.startsWith("recipe:")) {
            this.openRecipe(bound.substring("recipe:".length()), 0, true);
            return;
        }
        if (bound.startsWith("rec:")) {
            int index = parseInt(bound.substring("rec:".length()), this.recipeIndex);
            new GuideGui(this.player, this.group, this.page, this.recipeItem, index, this.trail).open();
        }
    }

    private void goBack() {
        if (this.recipeItem != null && !this.trail.isEmpty()) {
            RecipeCursor previous = this.trail.get(this.trail.size() - 1);
            List<RecipeCursor> nextTrail = new ArrayList<>(this.trail.subList(0, this.trail.size() - 1));
            Scaffold.getApi().items().get(previous.itemId()).ifPresentOrElse(
                    item -> new GuideGui(this.player, this.group, this.page, item, previous.recipeIndex(), nextTrail).open(),
                    () -> new GuideGui(this.player, this.group, this.page).open()
            );
            return;
        }
        if (this.recipeItem != null && this.group != null) {
            new GuideGui(this.player, this.group, this.page).open();
            return;
        }
        new GuideGui(this.player).open();
    }

    private void openRecipe(String id, int index, boolean pushTrail) {
        Optional<ScaffoldItem> found = Scaffold.getApi().items().get(id);
        if (found.isEmpty()) {
            return;
        }
        List<RecipeCursor> nextTrail = new ArrayList<>(this.trail);
        if (pushTrail && this.recipeItem != null) {
            nextTrail.add(new RecipeCursor(this.recipeItem.getKey().getKey(), this.recipeIndex));
        }
        ItemGroup nextGroup = this.group;
        if (nextGroup == null) {
            nextGroup = Scaffold.getApi().groups().get(found.get().getGroup()).orElse(null);
        }
        new GuideGui(this.player, nextGroup, this.page, found.get(), index, nextTrail).open();
    }

    private void populate() {
        MessagesConfig messages = Scaffold.getMessagesConfig();
        if (this.recipeItem != null) {
            this.populateRecipe(messages);
        } else if (this.group != null) {
            this.populateGroup(messages);
        } else {
            this.populateHome(messages);
        }
    }

    private void populateHome(MessagesConfig messages) {
        ItemStack[] contents = this.beginShell(GuiLayout.SIZE_LARGE, messages.guideTitle());
        int[] slots = GuiLayout.listContentSlots(GuiLayout.SIZE_LARGE);
        List<ItemGroup> groups = new ArrayList<>(Scaffold.getApi().groups().all());
        for (int i = 0; i < slots.length && i < groups.size(); i++) {
            ItemGroup entry = groups.get(i);
            this.putBound(contents, slots[i], GuiItems.button(entry.getIcon(), entry.getTitle(), "#AAAAAAOpen this category"),
                    "group:" + entry.getKey().getKey());
        }
        this.inventory.setContents(contents);
    }

    private void populateGroup(MessagesConfig messages) {
        String title = this.group.getTitle();
        ItemStack[] contents = this.beginShell(GuiLayout.SIZE_LARGE, title);
        int[] slots = GuiLayout.listContentSlots(GuiLayout.SIZE_LARGE);
        List<ScaffoldItem> items = new ArrayList<>();
        for (ScaffoldItem item : Scaffold.getApi().items().all()) {
            if (this.group.getKey().equals(item.getGroup())) {
                items.add(item);
            }
        }
        int perPage = slots.length;
        this.maxPage = Math.max(1, (int) Math.ceil(items.size() / (double) perPage));
        int safePage = Math.min(this.page, this.maxPage - 1);
        int start = safePage * perPage;
        for (int i = 0; i < perPage && start + i < items.size(); i++) {
            ScaffoldItem item = items.get(start + i);
            List<String> lore = new ArrayList<>(item.getLore());
            lore.add("");
            lore.add(messages.guideClickRecipe());
            this.putBound(
                    contents,
                    slots[i],
                    GuiItems.button(item.getMaterial(), item.getDisplayName(), lore),
                    "item:" + item.getKey().getKey()
            );
        }

        int backSlot = this.resolveBackSlot(GuiLayout.SIZE_LARGE);
        this.putBound(contents, backSlot, GuiItems.button(Material.ARROW, "#38C1FCBack", "#AAAAAAReturn to categories"), "back");
        this.bindPaging(contents, backSlot, safePage);

        this.inventory.setContents(contents);
    }

    private void populateRecipe(MessagesConfig messages) {
        String title = this.recipeItem.getDisplayName();
        ItemStack[] contents = this.beginShell(GuiLayout.SIZE_LARGE, title);
        List<ScaffoldRecipe> recipes = Scaffold.getApi().recipes().byResult(this.recipeItem.getKey());
        int safeIndex = recipes.isEmpty() ? 0 : Math.min(this.recipeIndex, recipes.size() - 1);
        ScaffoldRecipe recipe = recipes.isEmpty() ? null : recipes.get(safeIndex);

        if (recipe == null) {
            this.placeType(contents, GuideRecipeTypes.none(), null, messages);
            this.putBound(
                    contents,
                    RECIPE_RESULT_SLOT,
                    GuiItems.button(this.recipeItem.getMaterial(), this.recipeItem.getDisplayName(), messages.guideNoRecipe()),
                    null
            );
            this.putBound(
                    contents,
                    RECIPE_GRID[4],
                    GuiItems.button(Material.BARRIER, "#FF5555No recipe", messages.guideNoRecipe()),
                    null
            );
        } else {
            List<String> ingredients = recipe.ingredients();
            for (int i = 0; i < RECIPE_GRID.length; i++) {
                if (i >= ingredients.size()) {
                    continue;
                }
                String token = ingredients.get(i);
                Optional<ScaffoldItem> custom = Scaffold.getApi().items().get(token);
                String bound = custom.map(item -> "recipe:" + item.getKey().getKey()).orElse(null);
                this.putBound(contents, RECIPE_GRID[i], stackFor(token, messages), bound);
            }
            GuideRecipeTypes.TypeInfo type = GuideRecipeTypes.of(recipe.type());
            this.placeType(contents, type, recipe, messages);
            ItemStack result = GuiItems.button(
                    this.recipeItem.getMaterial(),
                    this.recipeItem.getDisplayName(),
                    messages.format(
                            messages.guideRecipePage(),
                            "page", Integer.toString(safeIndex + 1),
                            "max", Integer.toString(Math.max(1, recipes.size()))
                    )
            );
            result.setAmount(Math.max(1, recipe.resultAmount()));
            this.putBound(contents, RECIPE_RESULT_SLOT, result, null);
        }

        int backSlot = this.resolveBackSlot(GuiLayout.SIZE_LARGE);
        this.putBound(contents, backSlot, GuiItems.button(Material.ARROW, "#38C1FCBack", "#AAAAAAReturn to the previous page"), "back");

        if (recipes.size() > 1) {
            int prevSlot = GuiLayout.pagePrevSlot(backSlot);
            int nextSlot = GuiLayout.pageNextSlot(backSlot);
            if (safeIndex > 0) {
                this.putBound(contents, prevSlot, GuiItems.pagePreviousButton(safeIndex), "rec:" + (safeIndex - 1));
            }
            if (safeIndex + 1 < recipes.size()) {
                this.putBound(contents, nextSlot, GuiItems.pageNextButton(safeIndex + 2), "rec:" + (safeIndex + 1));
            }
        }

        this.inventory.setContents(contents);
    }

    private void placeType(ItemStack[] contents, GuideRecipeTypes.TypeInfo type, ScaffoldRecipe recipe, MessagesConfig messages) {
        List<String> lore = new ArrayList<>();
        lore.add(messages.guideRecipeType());
        lore.add("#AAAAAA" + type.description());
        if (recipe != null && recipe.energyCost() > 0) {
            lore.add(messages.format(messages.guideEnergy(), "amount", Integer.toString(recipe.energyCost())));
        }
        boolean manual = isManualWorkstation(type.machineId());
        if (manual) {
            lore.add(messages.guideManualCraft());
        } else if (recipe != null && recipe.time() > 0) {
            lore.add(messages.format(messages.guideTime(), "ticks", Integer.toString(recipe.time())));
        }
        if (type.machineId() != null && Scaffold.getApi().items().get(type.machineId()).isPresent()) {
            lore.add("");
            lore.add(messages.guideClickMachine());
        }
        String bound = type.machineId() != null && Scaffold.getApi().items().get(type.machineId()).isPresent()
                ? "recipe:" + type.machineId()
                : null;
        this.putBound(contents, RECIPE_TYPE_SLOT, GuiItems.button(type.icon(), type.title(), lore.toArray(String[]::new)), bound);
    }

    private void putBound(ItemStack[] contents, int slot, ItemStack stack, String bound) {
        MenuUtils.injectButton(stack);
        contents[slot] = stack;
        if (bound != null) {
            this.bindSlot(slot, bound);
        }
    }

    private void bindPaging(ItemStack[] contents, int backSlot, int safePage) {
        if (this.maxPage <= 1) {
            return;
        }
        int prevSlot = GuiLayout.pagePrevSlot(backSlot);
        int nextSlot = GuiLayout.pageNextSlot(backSlot);
        if (safePage > 0) {
            this.putBound(contents, prevSlot, GuiItems.pagePreviousButton(safePage), "prev");
        }
        if (safePage + 1 < this.maxPage) {
            this.putBound(contents, nextSlot, GuiItems.pageNextButton(safePage + 2), "next");
        }
    }

    private static ItemStack stackFor(String token, MessagesConfig messages) {
        Optional<ScaffoldItem> custom = Scaffold.getApi().items().get(token);
        if (custom.isPresent()) {
            ScaffoldItem item = custom.get();
            List<String> lore = new ArrayList<>(item.getLore());
            lore.add("");
            lore.add(messages.guideClickIngredient());
            return GuiItems.button(item.getMaterial(), item.getDisplayName(), lore);
        }
        Material material = materialOf(token);
        if (material != null) {
            return GuiItems.button(material, "#FFFFFF" + material.name(), messages.guideVanilla());
        }
        return GuiItems.button(Material.BARRIER, "#FF5555Unknown", "#AAAAAA" + token);
    }

    private static Material materialOf(String token) {
        try {
            return Material.valueOf(token.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static boolean isManualWorkstation(String machineId) {
        if (machineId == null || machineId.isBlank()) {
            return false;
        }
        MachineDefinition definition = Scaffold.getApi().machines().get(ScaffoldKeys.of(machineId)).orElse(null);
        return definition != null && definition.kind() == MachineKind.MANUAL_MULTIBLOCK;
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public record RecipeCursor(String itemId, int recipeIndex) {
    }
}
