package gg.drak.scaffold.nms;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/**
 * Version-specific internals. Implementations live in {@code nms_*} source sets and are packed into the same jar.
 */
public interface NmsBridge {
    /**
     * @return adapter id such as {@code v26_2}
     */
    String id();

    /**
     * @param minecraftVersion server version string
     * @return whether this adapter should be used
     */
    boolean supports(String minecraftVersion);

    /**
     * Optional custom block display. No-op on versions that do not support it.
     *
     * @param location block location
     * @param material display material
     * @param player viewer
     */
    default void showBlockDisplay(Location location, Material material, Player player) {
        // Bukkit fallback: nothing extra.
    }
}
