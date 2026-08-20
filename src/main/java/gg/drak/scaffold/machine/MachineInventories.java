package gg.drak.scaffold.machine;

import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.api.ScaffoldKeys;
import gg.drak.scaffold.storage.BlockRecord;
import org.bukkit.inventory.ItemStack;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Persists machine GUI contents on {@link BlockRecord#extraJson()}.
 */
public final class MachineInventories {
    private MachineInventories() {
    }

    public static int[] inputSlots(MachineKind kind) {
        return switch (kind) {
            case ELECTRIC_PROCESSOR, HYDRAULIC_PROCESSOR, MANUAL_MULTIBLOCK -> new int[]{19, 20, 21};
            case FUEL_GENERATOR, DIESEL_GENERATOR -> new int[]{13};
            default -> new int[0];
        };
    }

    public static int[] outputSlots(MachineKind kind) {
        return switch (kind) {
            case ELECTRIC_PROCESSOR, HYDRAULIC_PROCESSOR, MANUAL_MULTIBLOCK -> new int[]{24, 25, 26};
            default -> new int[0];
        };
    }

    public static boolean isStorageSlot(MachineKind kind, int slot) {
        for (int value : inputSlots(kind)) {
            if (value == slot) {
                return true;
            }
        }
        for (int value : outputSlots(kind)) {
            if (value == slot) {
                return true;
            }
        }
        return false;
    }

    public static Map<Integer, ItemStack> read(BlockRecord record) {
        Map<Integer, ItemStack> slots = new HashMap<>();
        String extra = record.extraJson();
        if (extra == null || extra.isBlank() || extra.equals("{}")) {
            return slots;
        }
        for (String line : extra.split("\n")) {
            int colon = line.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            String key = line.substring(0, colon);
            if (key.equals("p")) {
                continue;
            }
            try {
                int slot = Integer.parseInt(key);
                ItemStack stack = ItemStack.deserializeBytes(Base64.getDecoder().decode(line.substring(colon + 1)));
                if (stack != null && !stack.getType().isAir()) {
                    slots.put(slot, stack);
                }
            } catch (RuntimeException ignored) {
                // Skip corrupt slot data.
            }
        }
        return slots;
    }

    public static int progress(BlockRecord record) {
        String extra = record.extraJson();
        if (extra == null) {
            return 0;
        }
        for (String line : extra.split("\n")) {
            if (line.startsWith("p:")) {
                try {
                    return Integer.parseInt(line.substring(2));
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    public static void write(BlockRecord record, Map<Integer, ItemStack> slots, int progress) {
        StringBuilder builder = new StringBuilder();
        builder.append("p:").append(Math.max(0, progress));
        for (Map.Entry<Integer, ItemStack> entry : slots.entrySet()) {
            ItemStack stack = entry.getValue();
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            builder.append('\n').append(entry.getKey()).append(':')
                    .append(Base64.getEncoder().encodeToString(stack.serializeAsBytes()));
        }
        record.setExtraJson(builder.toString());
    }

    public static boolean hasFuel(BlockRecord record) {
        Map<Integer, ItemStack> slots = read(record);
        for (ItemStack stack : slots.values()) {
            if (stack != null && !stack.getType().isAir()) {
                return true;
            }
        }
        return false;
    }

    public static String itemToken(ItemStack stack) {
        String id = ScaffoldKeys.readId(stack);
        if (id != null) {
            return id;
        }
        return stack.getType().name();
    }
}
