package gg.drak.scaffold.config;

import gg.drak.scaffold.Scaffold;
import gg.drak.thebase.storage.resources.flat.simple.SimpleConfiguration;

/**
 * Permission nodes from {@code permissions.yml}.
 */
public final class PermissionsConfig extends SimpleConfiguration {
    public PermissionsConfig() {
        super("permissions.yml", Scaffold.getInstance(), true);
    }

    @Override
    public void init() {
        command();
        reload();
        give();
        guide();
        placeWildcard();
        breakWildcard();
        useWildcard();
        placeNode("example");
        breakNode("example");
        useNode("example");
    }

    public String command() {
        return get("permissions.command", "scaffold.command");
    }

    public String reload() {
        return get("permissions.reload", "scaffold.command.reload");
    }

    public String give() {
        return get("permissions.give", "scaffold.command.give");
    }

    public String guide() {
        return get("permissions.guide", "scaffold.command.guide");
    }

    public String placeWildcard() {
        return get("permissions.place-wildcard", "scaffold.place.*");
    }

    public String breakWildcard() {
        return get("permissions.break-wildcard", "scaffold.break.*");
    }

    public String useWildcard() {
        return get("permissions.use-wildcard", "scaffold.use.*");
    }

    public String placeNode(String id) {
        return node("permissions.place-node", "scaffold.place.%id%", id);
    }

    public String breakNode(String id) {
        return node("permissions.break-node", "scaffold.break.%id%", id);
    }

    public String useNode(String id) {
        return node("permissions.use-node", "scaffold.use.%id%", id);
    }

    private String node(String path, String def, String id) {
        return get(path, def).replace("%id%", id);
    }

    private String get(String path, String def) {
        reloadResource();
        return getOrSetDefault(path, def);
    }
}
