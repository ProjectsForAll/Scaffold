package gg.drak.scaffold.content;

import gg.drak.scaffold.api.ScaffoldAPI;
import gg.drak.scaffold.api.ScaffoldAddon;

/**
 * Built-in content shipped with Scaffold, registered through the same addon API as third-party plugins.
 */
public final class BuiltInAddon implements ScaffoldAddon {
    @Override
    public String getAddonId() {
        return "scaffold";
    }

    @Override
    public void registerContent(ScaffoldAPI api) {
        ContentCatalog.register(api);
    }
}
