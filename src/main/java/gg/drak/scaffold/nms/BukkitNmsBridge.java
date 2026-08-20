package gg.drak.scaffold.nms;

/**
 * Used when no version adapter matches.
 */
public final class BukkitNmsBridge implements NmsBridge {
    @Override
    public String id() {
        return "bukkit";
    }

    @Override
    public boolean supports(String minecraftVersion) {
        return true;
    }
}
