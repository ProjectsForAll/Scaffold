package gg.drak.scaffold.api.registry;

import org.bukkit.Location;

/**
 * Item logistics nodes.
 */
public interface CargoAPI {
    /**
     * @param location node location
     * @return channel 0-15
     */
    int getChannel(Location location);

    /**
     * @param location node location
     * @param channel 0-15
     */
    void setChannel(Location location, int channel);
}
