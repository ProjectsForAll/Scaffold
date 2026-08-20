package gg.drak.scaffold.api;

import gg.drak.scaffold.api.registry.BlockTypeRegistry;
import gg.drak.scaffold.api.registry.CargoAPI;
import gg.drak.scaffold.api.registry.EnergyAPI;
import gg.drak.scaffold.api.registry.FluidAPI;
import gg.drak.scaffold.api.registry.ItemGroupRegistry;
import gg.drak.scaffold.api.registry.ItemRegistry;
import gg.drak.scaffold.api.registry.MachineTypeRegistry;
import gg.drak.scaffold.api.registry.RecipeRegistry;
import gg.drak.scaffold.api.registry.ResearchAPI;
import org.bukkit.plugin.Plugin;

import java.util.Collection;

/**
 * Public facade for Scaffold. Addons should depend on this type only.
 */
public interface ScaffoldAPI {
    /**
     * @return the Scaffold plugin instance
     */
    Plugin getPlugin();

    /**
     * Registers an addon and immediately invokes {@link ScaffoldAddon#registerContent(ScaffoldAPI)}.
     *
     * @param addon the addon to register
     */
    void registerAddon(ScaffoldAddon addon);

    /**
     * @return addons that have registered content
     */
    Collection<ScaffoldAddon> addons();

    /**
     * @return custom item types
     */
    ItemRegistry items();

    /**
     * @return custom placeable block types
     */
    BlockTypeRegistry blocks();

    /**
     * @return ticking machine types
     */
    MachineTypeRegistry machines();

    /**
     * @return recipe types and recipe lists
     */
    RecipeRegistry recipes();

    /**
     * @return guide groups
     */
    ItemGroupRegistry groups();

    /**
     * @return energy networks
     */
    EnergyAPI energy();

    /**
     * @return fluid networks
     */
    FluidAPI fluids();

    /**
     * @return cargo networks
     */
    CargoAPI cargo();

    /**
     * @return research unlocks
     */
    ResearchAPI research();
}
