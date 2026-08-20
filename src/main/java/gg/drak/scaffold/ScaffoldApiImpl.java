package gg.drak.scaffold;

import gg.drak.scaffold.api.ScaffoldAPI;
import gg.drak.scaffold.api.ScaffoldAddon;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.api.event.ScaffoldAddonRegisterEvent;
import gg.drak.scaffold.api.registry.BlockTypeRegistry;
import gg.drak.scaffold.api.registry.CargoAPI;
import gg.drak.scaffold.api.registry.EnergyAPI;
import gg.drak.scaffold.api.registry.FluidAPI;
import gg.drak.scaffold.api.registry.ItemGroupRegistry;
import gg.drak.scaffold.api.registry.ItemRegistry;
import gg.drak.scaffold.api.registry.MachineTypeRegistry;
import gg.drak.scaffold.api.registry.RecipeRegistry;
import gg.drak.scaffold.api.registry.ResearchAPI;
import gg.drak.scaffold.cargo.CargoNetworkService;
import gg.drak.scaffold.energy.EnergyNetworkService;
import gg.drak.scaffold.fluid.FluidNetworkService;
import gg.drak.scaffold.item.BlockTypeRegistryImpl;
import gg.drak.scaffold.item.ItemGroupRegistryImpl;
import gg.drak.scaffold.item.ItemRegistryImpl;
import gg.drak.scaffold.machine.MachineTypeRegistryImpl;
import gg.drak.scaffold.recipe.RecipeRegistryImpl;
import gg.drak.scaffold.research.ResearchService;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default {@link ScaffoldAPI} wired to in-memory registries and world services.
 */
public final class ScaffoldApiImpl implements ScaffoldAPI {
    private final ItemRegistryImpl items = new ItemRegistryImpl();
    private final BlockTypeRegistryImpl blocks = new BlockTypeRegistryImpl();
    private final ItemGroupRegistryImpl groups = new ItemGroupRegistryImpl();
    private final MachineTypeRegistryImpl machines = new MachineTypeRegistryImpl();
    private final RecipeRegistryImpl recipes = new RecipeRegistryImpl();
    private final EnergyNetworkService energy;
    private final FluidNetworkService fluids;
    private final CargoNetworkService cargo;
    private final ResearchService research;
    private final Map<String, ScaffoldAddon> addons = new ConcurrentHashMap<>();

    public ScaffoldApiImpl(EnergyNetworkService energy, FluidNetworkService fluids, CargoNetworkService cargo, ResearchService research) {
        this.energy = energy;
        this.fluids = fluids;
        this.cargo = cargo;
        this.research = research;
    }

    public void exposeServices() {
        Bukkit.getServicesManager().register(ScaffoldAPI.class, this, Scaffold.getInstance(), ServicePriority.Normal);
    }

    @Override
    public Plugin getPlugin() {
        return Scaffold.getInstance();
    }

    @Override
    public void registerAddon(ScaffoldAddon addon) {
        if (addon == null) {
            return;
        }
        this.addons.put(addon.getAddonId(), addon);
        addon.registerContent(this);
        Bukkit.getPluginManager().callEvent(new ScaffoldAddonRegisterEvent(addon));
        Scaffold.getInstance().logInfo("Registered addon: " + addon.getAddonId());
    }

    @Override
    public Collection<ScaffoldAddon> addons() {
        return this.addons.values();
    }

    @Override
    public ItemRegistry items() {
        return this.items;
    }

    @Override
    public BlockTypeRegistry blocks() {
        return this.blocks;
    }

    @Override
    public MachineTypeRegistry machines() {
        return this.machines;
    }

    @Override
    public RecipeRegistry recipes() {
        return this.recipes;
    }

    @Override
    public ItemGroupRegistry groups() {
        return this.groups;
    }

    @Override
    public EnergyAPI energy() {
        return this.energy;
    }

    @Override
    public FluidAPI fluids() {
        return this.fluids;
    }

    @Override
    public CargoAPI cargo() {
        return this.cargo;
    }

    @Override
    public ResearchAPI research() {
        return this.research;
    }

    public EnergyNetworkService energyService() {
        return this.energy;
    }

    public FluidNetworkService fluidService() {
        return this.fluids;
    }

    public CargoNetworkService cargoService() {
        return this.cargo;
    }

    /**
     * Registers an item and, if it is a block, the block type as well.
     */
    public void registerItem(ScaffoldItem item) {
        this.items.register(item);
        this.blocks.register(item);
    }
}
