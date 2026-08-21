package gg.drak.scaffold.machine;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.recipe.ScaffoldRecipe;
import gg.drak.scaffold.storage.BlockRecord;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.Map;

/**
 * Consumes stored inputs and writes outputs according to the machine's recipe type.
 */
public final class MachineProcessor {
    private MachineProcessor() {
    }

    public static void tick(BlockRecord record, MachineDefinition definition) {
        MachineKind kind = definition.kind();
        if (kind == MachineKind.FUEL_GENERATOR || kind == MachineKind.DIESEL_GENERATOR) {
            burnFuel(record, definition);
            return;
        }
        if (kind != MachineKind.ELECTRIC_PROCESSOR && kind != MachineKind.HYDRAULIC_PROCESSOR) {
            return;
        }
        process(record, definition);
    }

    /**
     * Crafts a single matching recipe immediately. Used by simple (manual) machines.
     */
    public static boolean craftOnce(BlockRecord record, MachineDefinition definition) {
        if (definition.kind() != MachineKind.MANUAL_MULTIBLOCK) {
            return false;
        }
        String type = definition.recipeType();
        if (type == null || type.isBlank()) {
            return false;
        }
        Map<Integer, ItemStack> slots = MachineInventories.read(record);
        ScaffoldRecipe recipe = match(type, slots, definition.kind());
        if (recipe == null) {
            return false;
        }
        ItemStack result = resultOf(recipe);
        if (result == null || !insert(slots, MachineInventories.outputSlots(definition.kind()), result)) {
            return false;
        }
        consumeIngredients(slots, definition.kind(), recipe);
        MachineInventories.write(record, slots, 0);
        return true;
    }

    private static void burnFuel(BlockRecord record, MachineDefinition definition) {
        Map<Integer, ItemStack> slots = MachineInventories.read(record);
        int progress = MachineInventories.progress(record);
        if (record.energy() >= definition.capacity() || !hasInput(slots, definition.kind())) {
            MachineInventories.write(record, slots, 0);
            return;
        }
        progress++;
        int needed = Math.max(1, definition.processTime());
        if (progress >= needed) {
            consumeOneInput(slots, definition.kind());
            progress = 0;
        }
        MachineInventories.write(record, slots, progress);
    }

    private static void process(BlockRecord record, MachineDefinition definition) {
        String type = definition.recipeType();
        if (type == null || type.isBlank()) {
            return;
        }
        Map<Integer, ItemStack> slots = MachineInventories.read(record);
        ScaffoldRecipe recipe = match(type, slots, definition.kind());
        if (recipe == null) {
            MachineInventories.write(record, slots, 0);
            return;
        }
        boolean powered = definition.kind() == MachineKind.ELECTRIC_PROCESSOR
                || definition.kind() == MachineKind.HYDRAULIC_PROCESSOR;
        int cost = Math.max(1, definition.energyPerTick());
        if (powered) {
            if (record.energy() < cost) {
                return;
            }
            record.setEnergy(record.energy() - cost);
        }
        int progress = MachineInventories.progress(record) + 1;
        int needed = recipe.time() > 0 ? recipe.time() : Math.max(1, definition.processTime());
        if (progress < needed) {
            MachineInventories.write(record, slots, progress);
            return;
        }
        ItemStack result = resultOf(recipe);
        if (result == null || !insert(slots, MachineInventories.outputSlots(definition.kind()), result)) {
            MachineInventories.write(record, slots, needed);
            if (powered) {
                record.setEnergy(record.energy() + cost);
            }
            return;
        }
        consumeIngredients(slots, definition.kind(), recipe);
        MachineInventories.write(record, slots, 0);
    }

    private static ScaffoldRecipe match(String type, Map<Integer, ItemStack> slots, MachineKind kind) {
        int[] inputs = MachineInventories.inputSlots(kind);
        for (ScaffoldRecipe recipe : Scaffold.getApi().recipes().byType(type)) {
            if (canConsume(slots, inputs, recipe)) {
                return recipe;
            }
        }
        return null;
    }

    private static boolean canConsume(Map<Integer, ItemStack> slots, int[] inputs, ScaffoldRecipe recipe) {
        int[] remaining = amounts(slots, inputs);
        for (String ingredient : recipe.ingredients()) {
            boolean found = false;
            for (int i = 0; i < inputs.length; i++) {
                ItemStack stack = slots.get(inputs[i]);
                if (remaining[i] <= 0 || stack == null || !matches(stack, ingredient)) {
                    continue;
                }
                remaining[i]--;
                found = true;
                break;
            }
            if (!found) {
                return false;
            }
        }
        return !recipe.ingredients().isEmpty();
    }

    private static void consumeIngredients(Map<Integer, ItemStack> slots, MachineKind kind, ScaffoldRecipe recipe) {
        int[] inputs = MachineInventories.inputSlots(kind);
        for (String ingredient : recipe.ingredients()) {
            for (int slot : inputs) {
                ItemStack stack = slots.get(slot);
                if (stack == null || !matches(stack, ingredient)) {
                    continue;
                }
                if (stack.getAmount() <= 1) {
                    slots.remove(slot);
                } else {
                    stack.setAmount(stack.getAmount() - 1);
                }
                break;
            }
        }
    }

    private static boolean insert(Map<Integer, ItemStack> slots, int[] outputs, ItemStack result) {
        ItemStack leftover = result.clone();
        for (int slot : outputs) {
            if (leftover.getAmount() <= 0) {
                return true;
            }
            ItemStack current = slots.get(slot);
            if (current == null || current.getType().isAir()) {
                slots.put(slot, leftover);
                leftover = new ItemStack(Material.AIR);
                break;
            }
            if (current.isSimilar(leftover) && current.getAmount() < current.getMaxStackSize()) {
                int space = current.getMaxStackSize() - current.getAmount();
                int move = Math.min(space, leftover.getAmount());
                current.setAmount(current.getAmount() + move);
                leftover.setAmount(leftover.getAmount() - move);
            }
        }
        return leftover.getType().isAir() || leftover.getAmount() <= 0;
    }

    private static ItemStack resultOf(ScaffoldRecipe recipe) {
        ScaffoldItem item = Scaffold.getApi().items().get(recipe.result()).orElse(null);
        ItemStack stack;
        if (item != null) {
            stack = item.createItem();
        } else {
            try {
                stack = new ItemStack(Material.valueOf(recipe.result().getKey().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException exception) {
                return null;
            }
        }
        stack.setAmount(Math.max(1, recipe.resultAmount()));
        return stack;
    }

    private static boolean matches(ItemStack stack, String token) {
        return MachineInventories.itemToken(stack).equalsIgnoreCase(token)
                || stack.getType().name().equalsIgnoreCase(token);
    }

    private static int[] amounts(Map<Integer, ItemStack> slots, int[] inputs) {
        int[] amounts = new int[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            ItemStack stack = slots.get(inputs[i]);
            amounts[i] = stack == null || stack.getType().isAir() ? 0 : stack.getAmount();
        }
        return amounts;
    }

    private static boolean hasInput(Map<Integer, ItemStack> slots, MachineKind kind) {
        for (int slot : MachineInventories.inputSlots(kind)) {
            ItemStack stack = slots.get(slot);
            if (stack != null && !stack.getType().isAir()) {
                return true;
            }
        }
        return false;
    }

    private static void consumeOneInput(Map<Integer, ItemStack> slots, MachineKind kind) {
        for (int slot : MachineInventories.inputSlots(kind)) {
            ItemStack stack = slots.get(slot);
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            if (stack.getAmount() <= 1) {
                slots.remove(slot);
            } else {
                stack.setAmount(stack.getAmount() - 1);
            }
            return;
        }
    }
}
