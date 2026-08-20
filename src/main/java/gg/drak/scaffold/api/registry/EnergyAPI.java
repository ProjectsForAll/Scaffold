package gg.drak.scaffold.api.registry;

import org.bukkit.Location;

/**
 * Energy stored on custom blocks, in Joules.
 */
public interface EnergyAPI {
    /**
     * @param location block location
     * @return stored energy
     */
    int getCharge(Location location);

    /**
     * @param location block location
     * @param charge new charge, clamped to capacity
     */
    void setCharge(Location location, int charge);

    /**
     * @param location block location
     * @param amount joules to add
     * @return joules actually added
     */
    int addCharge(Location location, int amount);

    /**
     * @param location block location
     * @param amount joules to remove
     * @return {@code true} if enough energy was present
     */
    boolean removeCharge(Location location, int amount);
}
