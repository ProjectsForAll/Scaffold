package gg.drak.scaffold.content;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.ScaffoldApiImpl;
import gg.drak.scaffold.api.EnergyComponentType;
import gg.drak.scaffold.api.ItemGroup;
import gg.drak.scaffold.api.MachineKind;
import gg.drak.scaffold.api.ScaffoldAPI;
import gg.drak.scaffold.api.ScaffoldKeys;
import gg.drak.scaffold.config.ContentConfig;
import gg.drak.scaffold.item.SimpleItemGroup;
import gg.drak.scaffold.item.SimpleScaffoldItem;
import gg.drak.scaffold.machine.MachineDefinition;
import gg.drak.scaffold.recipe.ScaffoldRecipe;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;

import java.util.List;

/**
 * Registers built-in groups, items, machines, and recipes. YAML files can disable or rename entries.
 */
public final class ContentCatalog {
    private static ScaffoldAPI api;
    private static ScaffoldApiImpl impl;
    private static ContentConfig itemsYaml;
    private static ContentConfig machinesYaml;

    private static ItemGroup weapons;
    private static ItemGroup tools;
    private static ItemGroup useful;
    private static ItemGroup basicMachines;
    private static ItemGroup resources;
    private static ItemGroup food;
    private static ItemGroup magitech;
    private static ItemGroup talismans;
    private static ItemGroup tech;
    private static ItemGroup armor;
    private static ItemGroup energy;
    private static ItemGroup cargo;
    private static ItemGroup gps;
    private static ItemGroup androids;
    private static ItemGroup geo;
    private static ItemGroup hydraulics;
    private static ItemGroup diesel;
    private static ItemGroup fluids;
    private static ItemGroup petro;

    private ContentCatalog() {
    }

    public static void register(ScaffoldAPI scaffoldApi) {
        api = scaffoldApi;
        impl = Scaffold.apiImpl();
        itemsYaml = Scaffold.getItemsConfig();
        machinesYaml = Scaffold.getMachinesConfig();

        weapons = group("weapons", "#FF5555Weapons", Material.DIAMOND_SWORD, 1);
        tools = group("tools", "#38C1FCTools", Material.DIAMOND_PICKAXE, 2);
        useful = group("useful_items", "#00FC88Useful Items", Material.CHEST, 3);
        basicMachines = group("basic_machines", "#FFAA00Basic Machines", Material.CRAFTING_TABLE, 4);
        resources = group("resources", "#AAAAAAResources", Material.IRON_INGOT, 5);
        food = group("food", "#FC38C1Food", Material.COOKED_BEEF, 6);
        magitech = group("magitech", "#AA55FFMagitech", Material.ENDER_EYE, 7);
        talismans = group("talismans", "#FFFF55Talismans", Material.TOTEM_OF_UNDYING, 8);
        tech = group("tech_components", "#55FFFFTechnical Components", Material.REDSTONE, 9);
        armor = group("armor", "#5555FFArmor", Material.IRON_CHESTPLATE, 10);
        energy = group("energy", "#FFAA00Energy", Material.REDSTONE_BLOCK, 11);
        cargo = group("cargo", "#55FF55Cargo", Material.HOPPER, 12);
        gps = group("gps", "#55AAFFGPS", Material.COMPASS, 13);
        androids = group("androids", "#AAAAFFAndroids", Material.ARMOR_STAND, 14);
        geo = group("geo", "#8B4513Geo Resources", Material.COAL, 15);
        hydraulics = group("hydraulics", "#38C1FCHydraulics", Material.WATER_BUCKET, 16);
        diesel = group("diesel", "#555555Diesel", Material.FURNACE, 17);
        fluids = group("fluids", "#5555FFFluids", Material.BUCKET, 18);
        petro = group("petrochemicals", "#111111Petrochemicals", Material.BLACK_CONCRETE, 19);

        item("scaffold_guide", useful, Material.BOOK, "#38C1FCScaffold Guide", "Open with /scaffold guide", false);

        resources();
        techComponents();
        toolsAndWeapons();
        usefulItems();
        foodItems();
        magitechItems();
        armorItems();
        basicMachineBlocks();
        energyMachines();
        cargoMachines();
        gpsAndGeo();
        pylonStyle();
        remainingRecipes();
        RecipeYamlLoader.load(api);
        RecipeProgression.warnUnreachable(api);
    }

    private static void resources() {
        item("dust_iron", resources, Material.GUNPOWDER, "#AAAAAAIron Dust", "Crushed iron.", false);
        item("dust_gold", resources, Material.GLOWSTONE_DUST, "#FFAA00Gold Dust", "Crushed gold.", false);
        item("dust_copper", resources, Material.REDSTONE, "#FC8C38Copper Dust", "Crushed copper.", false);
        item("dust_coal", resources, Material.GUNPOWDER, "#555555Coal Dust", "Pulverized coal.", false);
        item("ingot_steel", resources, Material.IRON_INGOT, "#777777Steel Ingot", "Carbon-infused iron.", false);
        item("ingot_aluminum", resources, Material.IRON_INGOT, "#DDDDDDAluminum Ingot", "Lightweight metal.", false);
        item("ingot_bronze", resources, Material.GOLD_INGOT, "#CD7F32Bronze Ingot", "Copper and tin alloy.", false);
        item("ingot_brass", resources, Material.GOLD_INGOT, "#B5A642Brass Ingot", "Copper and zinc alloy.", false);
        item("ingot_silicon", resources, Material.QUARTZ, "#EEEEEESilicon", "Refined quartz.", false);
        item("ingot_magnesium", resources, Material.IRON_INGOT, "#CCCCCCMagnesium Ingot", "Reactive metal.", false);
        item("ingot_lead", resources, Material.NETHERITE_INGOT, "#444444Lead Ingot", "Dense and dull.", false);
        item("ingot_silver", resources, Material.IRON_INGOT, "#C0C0C0Silver Ingot", "Precious metal.", false);
        item("ingot_tin", resources, Material.IRON_INGOT, "#D3D3D3Tin Ingot", "Soft white metal.", false);
        item("ingot_zinc", resources, Material.IRON_INGOT, "#B0B0B0Zinc Ingot", "Used in brass.", false);
        item("ingot_nickel", resources, Material.IRON_INGOT, "#A8A8A8Nickel Ingot", "Corrosion resistant.", false);
        item("alloy_damascus", resources, Material.IRON_INGOT, "#555555Damascus Steel", "Folded steel.", false);
        item("alloy_hardened_metal", resources, Material.IRON_INGOT, "#333333Hardened Metal", "Reinforced plates.", false);
        item("alloy_reinforced_alloy", resources, Material.NETHERITE_INGOT, "#222222Reinforced Alloy", "Machine-grade metal.", false);
        item("gem_synthetic_sapphire", resources, Material.LAPIS_LAZULI, "#2244FFSynthetic Sapphire", "Lab-grown gem.", false);
        item("gem_synthetic_emerald", resources, Material.EMERALD, "#00FC88Synthetic Emerald", "Lab-grown gem.", false);
        recipe("steel", "smeltery", "ingot_steel", "dust_iron", "dust_coal");
        recipe("steel_ingot", "smeltery", "ingot_steel", "IRON_INGOT", "COAL");
        recipe("bronze", "smeltery", "ingot_bronze", "dust_copper", "ingot_tin");
        recipe("brass", "smeltery", "ingot_brass", "dust_copper", "ingot_zinc");
        recipe("iron_dust", "grindstone", "dust_iron", "IRON_INGOT");
        recipe("gold_dust", "grindstone", "dust_gold", "GOLD_INGOT");
        recipe("coal_dust", "grindstone", "dust_coal", "COAL");
    }

    private static void techComponents() {
        item("part_battery", tech, Material.REDSTONE, "#FF5555Battery", "Stores a small charge.", false);
        item("part_steel_plate", tech, Material.IRON_INGOT, "#777777Steel Plate", "Pressed steel.", false);
        item("part_copper_wire", tech, Material.STRING, "#FC8C38Copper Wire", "Conductive wire.", false);
        item("part_circuit", tech, Material.REPEATER, "#00FC88Basic Circuit", "Logic board.", false);
        item("part_advanced_circuit", tech, Material.COMPARATOR, "#55FF55Advanced Circuit", "High-density logic.", false);
        item("part_motor", tech, Material.FURNACE_MINECART, "#AAAAAAElectric Motor", "Converts energy to motion.", false);
        item("part_heating_coil", tech, Material.BLAZE_ROD, "#FF5500Heating Coil", "Resistive heater.", false);
        item("part_cooling_unit", tech, Material.ICE, "#55FFFFCooling Unit", "Heat pump.", false);
        item("part_magnet", tech, Material.IRON_INGOT, "#FF2222Electromagnet", "Powered magnet.", false);
        item("part_solar_cell", tech, Material.DAYLIGHT_DETECTOR, "#FFFF55Solar Cell", "Photovoltaic wafer.", false);
        recipe("circuit", "shaped", "part_circuit", "REDSTONE", "ingot_silicon", "part_copper_wire");
        recipe("motor", "shaped", "part_motor", "part_circuit", "ingot_steel", "part_copper_wire");
        recipe("battery", "shaped", "part_battery", "REDSTONE", "ingot_lead", "part_copper_wire");
    }

    private static void toolsAndWeapons() {
        item("tool_gold_pan", tools, Material.BOWL, "#FFAA00Gold Pan", "Sift gravel for ore.", false);
        item("tool_grappling_hook", tools, Material.LEAD, "#AAAAAAGrappling Hook", "Pull yourself forward.", false);
        item("tool_explosive_pick", tools, Material.GOLDEN_PICKAXE, "#FF5555Explosive Pickaxe", "Breaks a 3x3 area.", false);
        item("tool_lumber_axe", tools, Material.IRON_AXE, "#8B4513Lumber Axe", "Fells connected logs.", false);
        item("tool_multimeter", tools, Material.CLOCK, "#38C1FCMultimeter", "Read energy in a block.", false);
        item("weapon_grand_sword", weapons, Material.DIAMOND_SWORD, "#55FFFFGrand Sword", "Heavy blade.", false);
        item("weapon_seismic_axe", weapons, Material.DIAMOND_AXE, "#FFAA00Seismic Axe", "Shockwave attacks.", false);
        item("weapon_soulbound_sword", weapons, Material.NETHERITE_SWORD, "#AA00AASoulbound Sword", "Kept on death.", false);
        item("weapon_explosive_bow", weapons, Material.BOW, "#FF5555Explosive Bow", "Arrows detonate.", false);
        recipe("gold_pan", "shaped", "tool_gold_pan", "BOWL", "STICK");
        recipe("multimeter", "shaped", "tool_multimeter", "part_circuit", "CLOCK", "part_copper_wire");
    }

    private static void usefulItems() {
        item("item_portable_crafter", useful, Material.CRAFTING_TABLE, "#FFAA00Portable Crafter", "Craft on the go.", false);
        item("item_portable_dustbin", useful, Material.CAULDRON, "#555555Portable Dustbin", "Void unwanted items.", false);
        item("item_tape_measure", useful, Material.STRING, "#FFFF55Tape Measure", "Measure distances.", false);
        item("item_small_backpack", useful, Material.CHEST, "#8B4513Small Backpack", "Extra storage.", false);
        item("item_large_backpack", useful, Material.ENDER_CHEST, "#553300Large Backpack", "Lots of storage.", false);
        item("item_ender_backpack", useful, Material.ENDER_CHEST, "#AA00AAEnder Backpack", "Linked storage.", false);
        item("item_wind_staff", useful, Material.STICK, "#AAAAFFWind Staff", "Launch yourself.", false);
        item("item_storm_staff", useful, Material.BLAZE_ROD, "#FFFF55Storm Staff", "Call lightning.", false);
        recipe("portable_crafter", "shaped", "item_portable_crafter", "CRAFTING_TABLE", "part_circuit");
        recipe("small_backpack", "shaped", "item_small_backpack", "CHEST", "LEATHER");
    }

    private static void foodItems() {
        item("food_fortified_steak", food, Material.COOKED_BEEF, "#FF5555Fortified Steak", "Extra saturation.", false);
        item("food_magic_sugar", food, Material.SUGAR, "#FF55FFMagic Sugar", "Speed boost.", false);
        item("food_apple_juice", food, Material.POTION, "#FC8C38Apple Juice", "Refreshing.", false);
        item("food_monster_jerky", food, Material.ROTTEN_FLESH, "#8B4513Monster Jerky", "Safe to eat.", false);
        item("food_energy_drink", food, Material.POTION, "#FFFF55Energy Drink", "Haste and speed.", false);
        recipe("jerky", "shaped", "food_monster_jerky", "ROTTEN_FLESH", "SUGAR");
    }

    private static void magitechItems() {
        item("magic_ancient_rune", magitech, Material.FIRE_CHARGE, "#AA00AAAncient Rune", "Infusion catalyst.", false);
        item("magic_ender_rune", magitech, Material.ENDER_PEARL, "#AA55FFEnder Rune", "Teleport catalyst.", false);
        item("magic_inferno_rune", magitech, Material.BLAZE_POWDER, "#FF5500Inferno Rune", "Fire catalyst.", false);
        item("talisman_anvil", talismans, Material.ANVIL, "#AAAAAAAnvil Talisman", "Chance to save items.", false);
        item("talisman_hunter", talismans, Material.BOW, "#8B4513Hunter Talisman", "Extra drops.", false);
        item("talisman_caveman", talismans, Material.STONE_PICKAXE, "#777777Caveman Talisman", "Mining fortune.", false);
        item("talisman_angel", talismans, Material.FEATHER, "#FFFFFFAngel Talisman", "No fall damage.", false);
        item("talisman_fire", talismans, Material.BLAZE_POWDER, "#FF5500Fire Talisman", "Fire resistance.", false);
        recipe("ancient_rune", "altar", "magic_ancient_rune", "DIAMOND", "REDSTONE", "LAPIS_LAZULI");
    }

    private static void armorItems() {
        item("armor_glowing_helmet", armor, Material.GOLDEN_HELMET, "#FFFF55Glowing Helmet", "Night vision.", false);
        item("armor_hazmat_chest", armor, Material.LEATHER_CHESTPLATE, "#FFFF00Hazmat Chestplate", "Radiation shield.", false);
        item("armor_hazmat_leggings", armor, Material.LEATHER_LEGGINGS, "#FFFF00Hazmat Leggings", "Radiation shield.", false);
        item("armor_hazmat_boots", armor, Material.LEATHER_BOOTS, "#FFFF00Hazmat Boots", "Radiation shield.", false);
        item("armor_elytra_cap", armor, Material.ELYTRA, "#AAFFFFReinforced Elytra", "Tougher wings.", false);
        recipe("glowing_helmet", "shaped", "armor_glowing_helmet", "GOLDEN_HELMET", "GLOWSTONE_DUST", "part_circuit");
    }

    private static void basicMachineBlocks() {
        machine("machine_enhanced_table", basicMachines, Material.CRAFTING_TABLE, "#FFAA00Enhanced Crafting Table",
                MachineKind.MANUAL_MULTIBLOCK, EnergyComponentType.NONE, 0, 0, "shaped");
        machine("machine_grindstone", basicMachines, Material.GRINDSTONE, "#AAAAAAGrindstone",
                MachineKind.MANUAL_MULTIBLOCK, EnergyComponentType.NONE, 0, 0, "grindstone");
        machine("machine_smeltery", basicMachines, Material.FURNACE, "#FF5500Smeltery",
                MachineKind.MANUAL_MULTIBLOCK, EnergyComponentType.NONE, 0, 0, "smeltery");
        machine("machine_ore_crusher", basicMachines, Material.DISPENSER, "#777777Ore Crusher",
                MachineKind.MANUAL_MULTIBLOCK, EnergyComponentType.NONE, 0, 0, "grindstone");
        machine("machine_compressor", basicMachines, Material.PISTON, "#555555Compressor",
                MachineKind.MANUAL_MULTIBLOCK, EnergyComponentType.NONE, 0, 0, "compress");
        machine("machine_makeshift_smelter", basicMachines, Material.BLAST_FURNACE, "#AA5500Makeshift Smelter",
                MachineKind.MANUAL_MULTIBLOCK, EnergyComponentType.NONE, 0, 0, "smeltery");
        machine("machine_magic_altar", magitech, Material.ENCHANTING_TABLE, "#AA00AAMagic Altar",
                MachineKind.MANUAL_MULTIBLOCK, EnergyComponentType.NONE, 0, 0, "altar");
        machine("machine_mixing_pot", basicMachines, Material.CAULDRON, "#8B4513Mixing Pot",
                MachineKind.MANUAL_MULTIBLOCK, EnergyComponentType.NONE, 0, 0, "mix");
        recipe("enhanced_table", "minecraft", "machine_enhanced_table", "CRAFTING_TABLE", "DISPENSER");
        recipe("grindstone_block", "shaped", "machine_grindstone", "GRINDSTONE", "IRON_INGOT", "COBBLESTONE");
        recipe("smeltery_block", "shaped", "machine_smeltery", "FURNACE", "ingot_steel", "NETHER_BRICK");
    }

    private static void energyMachines() {
        machine("energy_regulator", energy, Material.DAYLIGHT_DETECTOR, "#FFFF55Energy Regulator",
                MachineKind.ENERGY_REGULATOR, EnergyComponentType.REGULATOR, 256, 64, null);
        machine("energy_connector", energy, Material.END_ROD, "#FFAA00Energy Connector",
                MachineKind.ENERGY_CONNECTOR, EnergyComponentType.CONNECTOR, 32, 32, null);
        machine("capacitor_small", energy, Material.REDSTONE_BLOCK, "#FF5555Small Capacitor",
                MachineKind.CAPACITOR, EnergyComponentType.CAPACITOR, 128, 0, null);
        machine("capacitor_medium", energy, Material.REDSTONE_BLOCK, "#FF2222Medium Capacitor",
                MachineKind.CAPACITOR, EnergyComponentType.CAPACITOR, 512, 0, null);
        machine("capacitor_large", energy, Material.REDSTONE_BLOCK, "#AA0000Large Capacitor",
                MachineKind.CAPACITOR, EnergyComponentType.CAPACITOR, 2048, 0, null);
        machine("generator_coal", energy, Material.FURNACE, "#555555Coal Generator",
                MachineKind.FUEL_GENERATOR, EnergyComponentType.GENERATOR, 128, 8, "fuel");
        machine("generator_lava", energy, Material.MAGMA_BLOCK, "#FF5500Lava Generator",
                MachineKind.FUEL_GENERATOR, EnergyComponentType.GENERATOR, 256, 16, "fuel");
        machine("generator_solar", energy, Material.DAYLIGHT_DETECTOR, "#FFFF55Solar Generator",
                MachineKind.SOLAR_GENERATOR, EnergyComponentType.GENERATOR, 64, 4, null);
        machine("generator_bio", energy, Material.COMPOSTER, "#00AA00Bio Generator",
                MachineKind.FUEL_GENERATOR, EnergyComponentType.GENERATOR, 96, 6, "fuel");
        machine("generator_nuclear", energy, Material.BEACON, "#00FF00Nuclear Reactor",
                MachineKind.FUEL_GENERATOR, EnergyComponentType.GENERATOR, 4096, 128, "fuel");
        machine("electric_furnace", energy, Material.FURNACE, "#AAAAAAElectric Furnace",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 128, 8, "smelt");
        machine("electric_gold_pan", energy, Material.CAULDRON, "#FFAA00Electric Gold Pan",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 128, 6, "pan");
        machine("electric_ingot_factory", energy, Material.BLAST_FURNACE, "#777777Electric Ingot Factory",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 12, "smeltery");
        machine("electric_ore_grinder", energy, Material.GRINDSTONE, "#AAAAAAElectric Ore Grinder",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 10, "grindstone");
        machine("auto_enchanter", energy, Material.ENCHANTING_TABLE, "#AA55FFAuto Enchanter",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 512, 24, "enchant");
        machine("auto_anvil", energy, Material.ANVIL, "#AAAAAAAuto Anvil",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 512, 20, "repair");
        machine("carbon_press", energy, Material.PISTON, "#222222Carbon Press",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 16, "compress");
        machine("freezers", energy, Material.BLUE_ICE, "#55FFFFFreezer",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 12, "freeze");
        machine("food_fabricator", energy, Material.SMOKER, "#FC8C38Food Fabricator",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 192, 8, "food");
        machine("produce_collector", energy, Material.HOPPER, "#00FC88Produce Collector",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 128, 4, null);
        recipe("regulator", "shaped", "energy_regulator", "part_circuit", "DAYLIGHT_DETECTOR", "ingot_steel");
        recipe("connector", "shaped", "energy_connector", "part_copper_wire", "REDSTONE");
        recipe("small_cap", "shaped", "capacitor_small", "part_battery", "REDSTONE_BLOCK");
        recipe("coal_gen", "shaped", "generator_coal", "FURNACE", "part_heating_coil", "part_battery");
        recipe("solar_gen", "shaped", "generator_solar", "part_solar_cell", "DAYLIGHT_DETECTOR", "part_circuit");
        recipe("elec_furnace", "shaped", "electric_furnace", "FURNACE", "part_heating_coil", "part_circuit");
    }

    private static void cargoMachines() {
        machine("cargo_manager", cargo, Material.OBSERVER, "#55FF55Cargo Manager",
                MachineKind.CARGO_MANAGER, EnergyComponentType.CONSUMER, 64, 2, null);
        machine("cargo_connector", cargo, Material.END_ROD, "#AAAAAACargo Connector",
                MachineKind.CARGO_CONNECTOR, EnergyComponentType.NONE, 0, 0, null);
        machine("cargo_input", cargo, Material.HOPPER, "#00FC88Cargo Input Node",
                MachineKind.CARGO_INPUT, EnergyComponentType.NONE, 0, 0, null);
        machine("cargo_output", cargo, Material.DROPPER, "#FF5555Cargo Output Node",
                MachineKind.CARGO_OUTPUT, EnergyComponentType.NONE, 0, 0, null);
        machine("cargo_output_advanced", cargo, Material.DISPENSER, "#FF2222Advanced Cargo Output",
                MachineKind.CARGO_OUTPUT, EnergyComponentType.NONE, 0, 0, null);
        machine("trash_can", cargo, Material.CAULDRON, "#333333Trash Can",
                MachineKind.CARGO_OUTPUT, EnergyComponentType.NONE, 0, 0, null);
        recipe("cargo_motor", "shaped", "cargo_manager", "part_motor", "OBSERVER", "part_circuit");
        recipe("cargo_in", "shaped", "cargo_input", "HOPPER", "part_circuit");
        recipe("cargo_out", "shaped", "cargo_output", "DROPPER", "part_circuit");
    }

    private static void gpsAndGeo() {
        machine("gps_transmitter", gps, Material.END_ROD, "#55AAFFGPS Transmitter",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 64, 2, null);
        machine("gps_control", gps, Material.LECTERN, "#38C1FCGPS Control Panel",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 128, 4, null);
        machine("teleporter", gps, Material.END_PORTAL_FRAME, "#AA55FFTeleporter",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 512, 40, null);
        machine("android_normal", androids, Material.ARMOR_STAND, "#AAAAFFNormal Android",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 8, null);
        machine("android_miner", androids, Material.ARMOR_STAND, "#777777Miner Android",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 10, null);
        machine("android_farmer", androids, Material.ARMOR_STAND, "#00FC88Farmer Android",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 8, null);
        machine("geo_oil_pump", geo, Material.DISPENSER, "#111111Oil Pump",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 12, null);
        item("geo_oil_bucket", geo, Material.LAVA_BUCKET, "#111111Oil Bucket", "Crude oil.", false);
        item("geo_nether_ice", geo, Material.BLUE_ICE, "#55FFFFNether Ice", "Unnatural ice.", false);
        recipe("gps_tx", "shaped", "gps_transmitter", "END_ROD", "part_circuit", "ENDER_EYE");
        recipe("oil_pump", "shaped", "geo_oil_pump", "DISPENSER", "part_motor", "BUCKET");
    }

    private static void pylonStyle() {
        machine("hydraulic_hammer", hydraulics, Material.ANVIL, "#38C1FCHydraulic Hammer",
                MachineKind.HYDRAULIC_PROCESSOR, EnergyComponentType.CONSUMER, 128, 4, "compress");
        machine("hydraulic_mixer", hydraulics, Material.CAULDRON, "#38C1FCHydraulic Mixer",
                MachineKind.HYDRAULIC_PROCESSOR, EnergyComponentType.CONSUMER, 128, 4, "mix");
        machine("hydraulic_sieve", hydraulics, Material.HOPPER, "#38C1FCHydraulic Sieve",
                MachineKind.HYDRAULIC_PROCESSOR, EnergyComponentType.CONSUMER, 128, 3, "pan");
        machine("diesel_generator", diesel, Material.BLAST_FURNACE, "#555555Diesel Generator",
                MachineKind.DIESEL_GENERATOR, EnergyComponentType.GENERATOR, 512, 24, "fuel");
        machine("diesel_engine", diesel, Material.FURNACE, "#333333Diesel Engine",
                MachineKind.DIESEL_GENERATOR, EnergyComponentType.GENERATOR, 256, 16, "fuel");
        machine("fluid_pipe", fluids, Material.GLASS, "#55FFFFFluid Pipe",
                MachineKind.FLUID_PIPE, EnergyComponentType.NONE, 0, 0, null);
        machine("fluid_tank", fluids, Material.GLASS, "#5555FFFluid Tank",
                MachineKind.FLUID_TANK, EnergyComponentType.NONE, 0, 0, null);
        machine("fluid_pump", fluids, Material.DISPENSER, "#2222FFFluid Pump",
                MachineKind.FLUID_PUMP, EnergyComponentType.CONSUMER, 64, 2, null);
        item("fluid_water", fluids, Material.WATER_BUCKET, "#5555FFWater", "Vanilla water.", false);
        item("fluid_lava", fluids, Material.LAVA_BUCKET, "#FF5500Lava", "Vanilla lava.", false);
        item("fluid_steam", fluids, Material.GHAST_TEAR, "#EEEEEESteam", "Pressurized steam.", false);
        item("fluid_oil", fluids, Material.LAVA_BUCKET, "#111111Crude Oil", "Unrefined oil.", false);
        item("fluid_diesel", diesel, Material.LAVA_BUCKET, "#444444Diesel", "Refined fuel.", false);
        item("petro_plastic", petro, Material.SLIME_BALL, "#FFFFFFPlastic", "Polymer pellet.", false);
        item("petro_rubber", petro, Material.BLACK_DYE, "#111111Rubber", "Flexible polymer.", false);
        item("petro_ethylene", petro, Material.GLASS_BOTTLE, "#DDDDDDEthylene", "Feedstock gas.", false);
        machine("refinery", petro, Material.BREWING_STAND, "#222222Oil Refinery",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 512, 20, "refine");
        machine("polymerizer", petro, Material.CAULDRON, "#AAAAAAPolymerizer",
                MachineKind.ELECTRIC_PROCESSOR, EnergyComponentType.CONSUMER, 256, 12, "polymer");
        recipe("fluid_pipe", "shaped", "fluid_pipe", "GLASS", "petro_rubber");
        recipe("fluid_tank", "shaped", "fluid_tank", "GLASS", "ingot_steel");
        recipe("diesel_gen", "shaped", "diesel_generator", "BLAST_FURNACE", "part_motor", "fluid_diesel");
        recipe("refinery", "shaped", "refinery", "BREWING_STAND", "part_advanced_circuit", "ingot_steel");
        recipe("hydraulic_hammer", "shaped", "hydraulic_hammer", "ANVIL", "PISTON", "part_motor");
    }

    private static void remainingRecipes() {
        recipe("copper_dust", "grindstone", "dust_copper", "COPPER_INGOT");
        recipe("silicon", "smeltery", "ingot_silicon", "QUARTZ", "dust_coal");
        recipe("aluminum", "smeltery", "ingot_aluminum", "dust_iron", "ingot_silicon");
        recipe("magnesium", "smeltery", "ingot_magnesium", "dust_iron", "GUNPOWDER");
        recipe("lead", "smeltery", "ingot_lead", "dust_iron", "COAL");
        recipe("silver", "smeltery", "ingot_silver", "dust_gold", "ingot_tin");
        recipe("tin", "smeltery", "ingot_tin", "IRON_INGOT", "ingot_zinc");
        recipe("zinc", "grindstone", "ingot_zinc", "IRON_INGOT");
        recipe("nickel", "smeltery", "ingot_nickel", "dust_iron", "ingot_tin");
        recipe("damascus_steel", "smeltery", "alloy_damascus", "ingot_steel", "IRON_INGOT");
        recipe("hardened", "smeltery", "alloy_hardened_metal", "ingot_steel", "OBSIDIAN");
        recipe("reinforced", "smeltery", "alloy_reinforced_alloy", "alloy_hardened_metal", "DIAMOND");
        recipe("sapphire", "smeltery", "gem_synthetic_sapphire", "LAPIS_LAZULI", "GLASS");
        recipe("emerald_syn", "smeltery", "gem_synthetic_emerald", "EMERALD", "GLASS");
        recipe("steel_plate", "compress", "part_steel_plate", "ingot_steel", "ingot_steel");
        recipe("copper_wire", "shaped", "part_copper_wire", "COPPER_INGOT");
        recipe("advanced_circuit", "shaped", "part_advanced_circuit", "part_circuit", "REDSTONE", "DIAMOND");
        recipe("heating_coil", "shaped", "part_heating_coil", "BLAZE_ROD", "part_copper_wire");
        recipe("cooling_unit", "shaped", "part_cooling_unit", "ICE", "part_motor", "WATER_BUCKET");
        recipe("magnet", "shaped", "part_magnet", "ingot_steel", "REDSTONE", "part_copper_wire");
        recipe("solar_cell", "shaped", "part_solar_cell", "GLASS", "LAPIS_LAZULI", "ingot_silicon");
        recipe("grappling_hook", "shaped", "tool_grappling_hook", "LEAD", "ingot_steel", "STRING");
        recipe("explosive_pick", "shaped", "tool_explosive_pick", "GOLDEN_PICKAXE", "TNT", "part_circuit");
        recipe("lumber_axe", "shaped", "tool_lumber_axe", "IRON_AXE", "ingot_steel", "part_circuit");
        recipe("grand_sword", "shaped", "weapon_grand_sword", "DIAMOND_SWORD", "ingot_steel", "part_circuit");
        recipe("seismic_axe", "shaped", "weapon_seismic_axe", "DIAMOND_AXE", "TNT", "part_circuit");
        recipe("soulbound_sword", "altar", "weapon_soulbound_sword", "NETHERITE_SWORD", "magic_ancient_rune", "ENDER_PEARL");
        recipe("explosive_bow", "shaped", "weapon_explosive_bow", "BOW", "TNT", "part_circuit");
        recipe("portable_dustbin", "shaped", "item_portable_dustbin", "CAULDRON", "LAVA_BUCKET");
        recipe("tape_measure", "shaped", "item_tape_measure", "STRING", "ingot_steel");
        recipe("large_backpack", "shaped", "item_large_backpack", "item_small_backpack", "CHEST", "SHULKER_BOX");
        recipe("ender_backpack", "altar", "item_ender_backpack", "item_large_backpack", "ENDER_CHEST", "ENDER_EYE");
        recipe("wind_staff", "altar", "item_wind_staff", "STICK", "FEATHER", "magic_ancient_rune");
        recipe("storm_staff", "altar", "item_storm_staff", "BLAZE_ROD", "GLOWSTONE_DUST", "magic_inferno_rune");
        recipe("fortified_steak", "food", "food_fortified_steak", "COOKED_BEEF", "ingot_steel");
        recipe("magic_sugar", "altar", "food_magic_sugar", "SUGAR", "REDSTONE", "GLOWSTONE_DUST");
        recipe("apple_juice", "mix", "food_apple_juice", "APPLE", "SUGAR", "GLASS_BOTTLE");
        recipe("energy_drink", "mix", "food_energy_drink", "SUGAR", "REDSTONE", "GLASS_BOTTLE");
        recipe("ender_rune", "altar", "magic_ender_rune", "ENDER_PEARL", "magic_ancient_rune");
        recipe("inferno_rune", "altar", "magic_inferno_rune", "BLAZE_POWDER", "magic_ancient_rune");
        recipe("talisman_anvil", "altar", "talisman_anvil", "ANVIL", "magic_ancient_rune", "IRON_INGOT");
        recipe("talisman_hunter", "altar", "talisman_hunter", "BOW", "magic_ancient_rune", "BONE");
        recipe("talisman_caveman", "altar", "talisman_caveman", "STONE_PICKAXE", "magic_ancient_rune");
        recipe("talisman_angel", "altar", "talisman_angel", "FEATHER", "magic_ancient_rune");
        recipe("talisman_fire", "altar", "talisman_fire", "BLAZE_POWDER", "magic_ancient_rune");
        recipe("hazmat_chest", "shaped", "armor_hazmat_chest", "LEATHER_CHESTPLATE", "YELLOW_WOOL", "GLASS");
        recipe("hazmat_leggings", "shaped", "armor_hazmat_leggings", "LEATHER_LEGGINGS", "YELLOW_WOOL", "GLASS");
        recipe("hazmat_boots", "shaped", "armor_hazmat_boots", "LEATHER_BOOTS", "YELLOW_WOOL", "GLASS");
        recipe("elytra_cap", "shaped", "armor_elytra_cap", "ELYTRA", "alloy_reinforced_alloy", "part_circuit");
        recipe("ore_crusher", "shaped", "machine_ore_crusher", "DISPENSER", "ingot_steel", "PISTON");
        recipe("compressor", "shaped", "machine_compressor", "PISTON", "ingot_steel", "OBSIDIAN");
        recipe("makeshift_smelter", "shaped", "machine_makeshift_smelter", "BLAST_FURNACE", "COBBLESTONE");
        recipe("magic_altar", "shaped", "machine_magic_altar", "ENCHANTING_TABLE", "OBSIDIAN", "ENDER_EYE");
        recipe("mixing_pot", "shaped", "machine_mixing_pot", "CAULDRON", "STICK");
        recipe("medium_cap", "shaped", "capacitor_medium", "capacitor_small", "part_battery", "REDSTONE_BLOCK");
        recipe("large_cap", "shaped", "capacitor_large", "capacitor_medium", "part_battery", "GOLD_BLOCK");
        recipe("lava_gen", "shaped", "generator_lava", "MAGMA_BLOCK", "part_heating_coil", "part_battery");
        recipe("bio_gen", "shaped", "generator_bio", "COMPOSTER", "part_heating_coil", "part_battery");
        recipe("nuclear", "shaped", "generator_nuclear", "BEACON", "alloy_reinforced_alloy", "part_advanced_circuit");
        recipe("elec_gold_pan", "shaped", "electric_gold_pan", "tool_gold_pan", "part_motor", "part_circuit");
        recipe("elec_ingot", "shaped", "electric_ingot_factory", "machine_smeltery", "part_heating_coil", "part_advanced_circuit");
        recipe("elec_grinder", "shaped", "electric_ore_grinder", "machine_grindstone", "part_motor", "part_circuit");
        recipe("auto_enchant", "shaped", "auto_enchanter", "ENCHANTING_TABLE", "part_advanced_circuit", "BOOK");
        recipe("auto_anvil", "shaped", "auto_anvil", "ANVIL", "part_motor", "part_circuit");
        recipe("carbon_press", "shaped", "carbon_press", "machine_compressor", "COAL_BLOCK", "part_circuit");
        recipe("freezer", "shaped", "freezers", "BLUE_ICE", "part_cooling_unit", "part_circuit");
        recipe("food_fab", "shaped", "food_fabricator", "SMOKER", "part_circuit", "BREAD");
        recipe("produce", "shaped", "produce_collector", "HOPPER", "part_motor", "part_circuit");
        recipe("cargo_connector", "shaped", "cargo_connector", "END_ROD", "part_circuit");
        recipe("cargo_out_adv", "shaped", "cargo_output_advanced", "cargo_output", "part_advanced_circuit");
        recipe("trash_can", "shaped", "trash_can", "CAULDRON", "LAVA_BUCKET", "part_circuit");
        recipe("gps_control", "shaped", "gps_control", "LECTERN", "gps_transmitter", "part_advanced_circuit");
        recipe("teleporter", "shaped", "teleporter", "END_PORTAL_FRAME", "gps_transmitter", "ENDER_EYE");
        recipe("android_normal", "shaped", "android_normal", "ARMOR_STAND", "part_motor", "part_advanced_circuit");
        recipe("android_miner", "shaped", "android_miner", "android_normal", "DIAMOND_PICKAXE");
        recipe("android_farmer", "shaped", "android_farmer", "android_normal", "IRON_HOE");
        recipe("nether_ice", "freeze", "geo_nether_ice", "ICE", "NETHERRACK");
        recipe("oil_bucket", "pan", "geo_oil_bucket", "BUCKET");
        recipe("hydraulic_mixer", "shaped", "hydraulic_mixer", "CAULDRON", "PISTON", "part_motor");
        recipe("hydraulic_sieve", "shaped", "hydraulic_sieve", "HOPPER", "IRON_BARS", "part_motor");
        recipe("diesel_engine", "shaped", "diesel_engine", "FURNACE", "part_motor", "fluid_diesel");
        recipe("fluid_pump", "shaped", "fluid_pump", "DISPENSER", "fluid_pipe", "part_motor");
        recipe("steam", "smelt", "fluid_steam", "WATER_BUCKET");
        recipe("fluid_oil_from_bucket", "pan", "fluid_oil", "geo_oil_bucket");
        recipe("diesel_fuel", "refine", "fluid_diesel", "fluid_oil");
        recipe("ethylene", "refine", "petro_ethylene", "fluid_oil");
        recipe("plastic", "polymer", "petro_plastic", "petro_ethylene");
        recipe("rubber", "polymer", "petro_rubber", "petro_ethylene", "COAL");
        recipe("polymerizer", "shaped", "polymerizer", "CAULDRON", "part_advanced_circuit", "GLASS");
        recipe("water_fluid", "shaped", "fluid_water", "WATER_BUCKET");
        recipe("lava_fluid", "shaped", "fluid_lava", "LAVA_BUCKET");
    }

    private static ItemGroup group(String id, String title, Material icon, int tier) {
        SimpleItemGroup group = new SimpleItemGroup(ScaffoldKeys.of(id), title, icon, tier);
        api.groups().register(group);
        return group;
    }

    private static void item(String id, ItemGroup group, Material material, String name, String lore, boolean block) {
        boolean enabled = itemsYaml.isEnabled(id, true);
        String display = itemsYaml.getName(id, name);
        List<String> lines = itemsYaml.getLore(id, List.of("#7f8c8d" + lore));
        SimpleScaffoldItem item = new SimpleScaffoldItem(ScaffoldKeys.of(id), group.getKey(), material, display, lines, block);
        item.setEnabled(enabled);
        impl.registerItem(item);
    }

    private static void machine(String id, ItemGroup group, Material material, String name, MachineKind kind, EnergyComponentType energyType, int capacity, int energyPerTick, String recipeType) {
        boolean enabled = machinesYaml.isEnabled(id, itemsYaml.isEnabled(id, true));
        String display = machinesYaml.getName(id, itemsYaml.getName(id, name));
        List<String> lore = machinesYaml.getLore(id, itemsYaml.getLore(id, List.of("#7f8c8dA Scaffold machine.")));
        SimpleScaffoldItem item = new SimpleScaffoldItem(ScaffoldKeys.of(id), group.getKey(), material, display, lore, true);
        item.setEnabled(enabled);
        impl.registerItem(item);
        if (enabled) {
            api.machines().register(new MachineDefinition(
                    ScaffoldKeys.of(id), kind, energyType, capacity, energyPerTick, 20, recipeType
            ));
        }
    }

    private static void recipe(String id, String type, String result, String... ingredients) {
        NamespacedKey resultKey = ScaffoldKeys.of(result);
        api.recipes().register(new ScaffoldRecipe(id, type, resultKey, 1, List.of(ingredients), 0, 20));
    }
}
