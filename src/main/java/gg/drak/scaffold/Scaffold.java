package gg.drak.scaffold;

import gg.drak.scaffold.api.ScaffoldAPI;
import gg.drak.scaffold.cargo.CargoNetworkService;
import gg.drak.scaffold.command.ScaffoldCommand;
import gg.drak.scaffold.config.ContentConfig;
import gg.drak.scaffold.config.DatabaseConfig;
import gg.drak.scaffold.config.MainConfig;
import gg.drak.scaffold.config.MessagesConfig;
import gg.drak.scaffold.config.PermissionsConfig;
import gg.drak.scaffold.config.RecipesConfig;
import gg.drak.scaffold.content.BuiltInAddon;
import gg.drak.scaffold.energy.EnergyNetworkService;
import gg.drak.scaffold.fluid.FluidNetworkService;
import gg.drak.scaffold.guide.GuideListener;
import gg.drak.scaffold.listener.BlockListener;
import gg.drak.scaffold.listener.WorldListener;
import gg.drak.scaffold.machine.MachineGuiListener;
import gg.drak.scaffold.machine.MachineTicker;
import gg.drak.scaffold.nms.NmsBridge;
import gg.drak.scaffold.nms.NmsLoader;
import gg.drak.scaffold.recipe.VanillaRecipeService;
import gg.drak.scaffold.research.ResearchService;
import gg.drak.scaffold.storage.BlockStore;
import gg.drak.scaffold.storage.StorageBackend;
import gg.drak.scaffold.storage.StorageFactory;
import host.plas.bou.BetterPlugin;
import host.plas.bou.utils.ColorUtils;
import org.bukkit.command.CommandSender;

/**
 * Scaffold plugin entry point. Extends BOU {@link BetterPlugin}.
 */
public final class Scaffold extends BetterPlugin {
    private static Scaffold instance;
    private static MainConfig mainConfig;
    private static DatabaseConfig databaseConfig;
    private static MessagesConfig messagesConfig;
    private static PermissionsConfig permissionsConfig;
    private static ContentConfig itemsConfig;
    private static ContentConfig machinesConfig;
    private static RecipesConfig recipesConfig;
    private static StorageBackend storage;
    private static BlockStore blockStore;
    private static ScaffoldApiImpl api;
    private static NmsBridge nms;
    private static VanillaRecipeService vanillaRecipes;

    public static Scaffold getInstance() {
        return instance;
    }

    public static ScaffoldAPI getApi() {
        return api;
    }

    public static ScaffoldApiImpl apiImpl() {
        return api;
    }

    public static MainConfig getMainConfig() {
        return mainConfig;
    }

    public static DatabaseConfig getDatabaseConfig() {
        return databaseConfig;
    }

    public static MessagesConfig getMessagesConfig() {
        return messagesConfig;
    }

    public static PermissionsConfig getPermissionsConfig() {
        return permissionsConfig;
    }

    public static ContentConfig getItemsConfig() {
        return itemsConfig;
    }

    public static ContentConfig getMachinesConfig() {
        return machinesConfig;
    }

    public static RecipesConfig getRecipesConfig() {
        return recipesConfig;
    }

    public static BlockStore getBlockStore() {
        return blockStore;
    }

    public static NmsBridge getNms() {
        return nms;
    }

    public static String color(String message) {
        return ColorUtils.colorizeHard(message);
    }

    public static void message(CommandSender sender, String message) {
        sender.sendMessage(color(message));
    }

    @Override
    public void onBaseEnabled() {
        instance = this;
        mainConfig = new MainConfig();
        databaseConfig = new DatabaseConfig();
        messagesConfig = new MessagesConfig();
        permissionsConfig = new PermissionsConfig();
        itemsConfig = new ContentConfig("items.yml");
        machinesConfig = new ContentConfig("machines.yml");
        recipesConfig = new RecipesConfig();

        try {
            storage = StorageFactory.create();
            storage.open();
        } catch (Exception exception) {
            logSevere("Could not start storage: " + exception.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        blockStore = new BlockStore(storage);
        blockStore.loadOnlineWorlds();

        EnergyNetworkService energy = new EnergyNetworkService(blockStore);
        FluidNetworkService fluids = new FluidNetworkService(blockStore);
        CargoNetworkService cargo = new CargoNetworkService(blockStore);
        ResearchService research = new ResearchService(blockStore);
        api = new ScaffoldApiImpl(energy, fluids, cargo, research);
        api.exposeServices();
        api.registerAddon(new BuiltInAddon());
        vanillaRecipes = new VanillaRecipeService();
        vanillaRecipes.registerAll();

        nms = NmsLoader.load();

        new BlockListener();
        new WorldListener();
        new GuideListener();
        new MachineGuiListener();
        new ScaffoldCommand();
        new MachineTicker().start();

        logInfo("Scaffold enabled with " + api.items().all().size() + " items and " + api.machines().all().size() + " machines.");
    }

    @Override
    public void onBaseDisable() {
        if (vanillaRecipes != null) {
            vanillaRecipes.unregisterAll();
        }
        if (blockStore != null) {
            blockStore.flush();
        }
        if (storage != null) {
            storage.close();
        }
        logInfo("Scaffold disabled.");
    }
}
