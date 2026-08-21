package gg.drak.scaffold.guide;

import org.bukkit.Material;

/**
 * How a recipe type appears in the guide (workstation in the middle, like Slimefun / Pylon).
 */
public final class GuideRecipeTypes {
    public record TypeInfo(String title, Material icon, String machineId, String description) {
    }

    private GuideRecipeTypes() {
    }

    public static TypeInfo of(String type) {
        if (type == null) {
            return minecraft();
        }
        return switch (type) {
            case "minecraft", "vanilla" -> minecraft();
            case "shaped" -> new TypeInfo("#FFAA00Enhanced Crafting Table", Material.CRAFTING_TABLE, "machine_enhanced_table", "Crafted in an Enhanced Crafting Table.");
            case "grindstone" -> new TypeInfo("#AAAAAAGrindstone", Material.GRINDSTONE, "machine_grindstone", "Crushed or ground.");
            case "smeltery" -> new TypeInfo("#FF5500Smeltery", Material.FURNACE, "machine_smeltery", "Alloyed in a smeltery.");
            case "altar" -> new TypeInfo("#AA00AAMagic Altar", Material.ENCHANTING_TABLE, "machine_magic_altar", "Infused on a magic altar.");
            case "mix" -> new TypeInfo("#8B4513Mixing Pot", Material.CAULDRON, "machine_mixing_pot", "Mixed in a pot.");
            case "compress" -> new TypeInfo("#555555Compressor", Material.PISTON, "machine_compressor", "Pressed under force.");
            case "smelt" -> new TypeInfo("#AAAAAAElectric Furnace", Material.FURNACE, "electric_furnace", "Smelted with energy.");
            case "pan" -> new TypeInfo("#FFAA00Electric Gold Pan", Material.CAULDRON, "electric_gold_pan", "Sifted automatically.");
            case "enchant" -> new TypeInfo("#AA55FFAuto Enchanter", Material.ENCHANTING_TABLE, "auto_enchanter", "Enchanted by a machine.");
            case "repair" -> new TypeInfo("#AAAAAAAuto Anvil", Material.ANVIL, "auto_anvil", "Repaired by a machine.");
            case "freeze" -> new TypeInfo("#55FFFFFreezer", Material.BLUE_ICE, "freezers", "Frozen with energy.");
            case "food" -> new TypeInfo("#FC8C38Food Fabricator", Material.SMOKER, "food_fabricator", "Fabricated food.");
            case "refine" -> new TypeInfo("#222222Oil Refinery", Material.BREWING_STAND, "refinery", "Refined petrochemicals.");
            case "polymer" -> new TypeInfo("#AAAAAAPolymerizer", Material.CAULDRON, "polymerizer", "Polymerized feedstock.");
            case "fuel" -> new TypeInfo("#555555Fuel Generator", Material.FURNACE, "generator_coal", "Burned as generator fuel.");
            case "furnace" -> new TypeInfo("#AAAAAAFurnace", Material.FURNACE, null, "Smelted in a vanilla furnace.");
            case "blasting" -> new TypeInfo("#FF5500Blast Furnace", Material.BLAST_FURNACE, null, "Smelted in a blast furnace.");
            case "smoking" -> new TypeInfo("#FC8C38Smoker", Material.SMOKER, null, "Cooked in a smoker.");
            case "campfire" -> new TypeInfo("#FFAA00Campfire", Material.CAMPFIRE, null, "Cooked on a campfire.");
            case "stonecutting" -> new TypeInfo("#AAAAAAStonecutter", Material.STONECUTTER, null, "Cut at a stonecutter.");
            default -> new TypeInfo("#AAAAAA" + titleCase(type), Material.KNOWLEDGE_BOOK, null, "Special recipe.");
        };
    }

    public static TypeInfo minecraft() {
        return new TypeInfo("#55FF55Crafting Table", Material.CRAFTING_TABLE, null, "Craft this in a vanilla Minecraft crafting table.");
    }

    public static TypeInfo none() {
        return new TypeInfo("#FF5555No Recipe", Material.BARRIER, null, "This item has no crafting recipe.");
    }

    private static String titleCase(String type) {
        if (type.isBlank()) {
            return "Unknown";
        }
        return Character.toUpperCase(type.charAt(0)) + type.substring(1).replace('_', ' ');
    }
}
