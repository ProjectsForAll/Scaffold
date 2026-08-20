package gg.drak.scaffold.api;

/**
 * Entry point for another plugin that adds items, blocks, machines, or recipes to Scaffold.
 * Register with {@link ScaffoldAPI#registerAddon(ScaffoldAddon)} during {@code onEnable}.
 */
public interface ScaffoldAddon {
    /**
     * Stable id for this addon, used in logs and namespaced content.
     *
     * @return a lowercase id such as {@code myaddon}
     */
    String getAddonId();

    /**
     * Called once after Scaffold is enabled (or immediately if Scaffold is already up).
     *
     * @param api the live Scaffold API
     */
    void registerContent(ScaffoldAPI api);
}
