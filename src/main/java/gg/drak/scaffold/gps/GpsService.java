package gg.drak.scaffold.gps;

import org.bukkit.Location;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple GPS transmitter registry used by teleport machines.
 */
public final class GpsService {
    private final Map<UUID, Location> transmitters = new ConcurrentHashMap<>();

    public void set(UUID player, Location location) {
        this.transmitters.put(player, location.clone());
    }

    public Location get(UUID player) {
        Location location = this.transmitters.get(player);
        return location == null ? null : location.clone();
    }
}
