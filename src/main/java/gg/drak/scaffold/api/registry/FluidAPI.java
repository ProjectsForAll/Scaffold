package gg.drak.scaffold.api.registry;

import org.bukkit.Location;

/**
 * Fluid stored in tanks and pipes.
 */
public interface FluidAPI {
    /**
     * @param location tank or pipe
     * @return fluid id or empty
     */
    String getFluid(Location location);

    /**
     * @param location tank or pipe
     * @return millibuckets stored
     */
    int getAmount(Location location);

    /**
     * @param location tank or pipe
     * @param fluidId fluid id
     * @param amount millibuckets
     */
    void set(Location location, String fluidId, int amount);
}
