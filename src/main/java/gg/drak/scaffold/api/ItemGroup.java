package gg.drak.scaffold.api;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;

/**
 * A page in the in-game guide.
 */
public interface ItemGroup {
    /**
     * @return group key
     */
    NamespacedKey getKey();

    /**
     * @return title shown in the guide
     */
    String getTitle();

    /**
     * @return icon material
     */
    Material getIcon();

    /**
     * @return sort order, lower first
     */
    int getTier();
}
