package gg.drak.scaffold.config;

import gg.drak.scaffold.Scaffold;
import gg.drak.thebase.storage.resources.flat.simple.SimpleConfiguration;

/**
 * Player-facing strings from {@code messages.yml}.
 */
public final class MessagesConfig extends SimpleConfiguration {
    public MessagesConfig() {
        super("messages.yml", Scaffold.getInstance(), true);
    }

    @Override
    public void init() {
        prefix();
        noPermission();
        playersOnly();
        unknownItem();
        given();
        reloaded();
        guideTitle();
        disabledItem();
        cannotPlace();
        cannotBreak();
        noEnergy();
        researchLocked();
        usage();
        storageFailed();
    }

    public String prefix() {
        return get("prefix", "#38C1FC[Scaffold] ");
    }

    public String noPermission() {
        return get("no-permission", "#FF5555You don't have permission to do that.");
    }

    public String playersOnly() {
        return get("players-only", "#FF5555Only players can use this command.");
    }

    public String unknownItem() {
        return get("unknown-item", "#FF5555Unknown Scaffold item: &f%id%");
    }

    public String given() {
        return get("given", "#00FC88Gave &f%x%x %id% #00FC88to &f%player%");
    }

    public String reloaded() {
        return get("reloaded", "#00FC88Scaffold configuration reloaded.");
    }

    public String guideTitle() {
        return get("guide-title", "#38C1FCScaffold Guide");
    }

    public String disabledItem() {
        return get("disabled-item", "#FF5555That item is disabled.");
    }

    public String cannotPlace() {
        return get("cannot-place", "#FF5555You cannot place that here.");
    }

    public String cannotBreak() {
        return get("cannot-break", "#FF5555You cannot break that.");
    }

    public String noEnergy() {
        return get("no-energy", "#FFAA00This machine needs more energy.");
    }

    public String researchLocked() {
        return get("research-locked", "#FFAA00You have not researched %id% yet.");
    }

    public String usage() {
        return get("usage", "#FF5555Usage: /scaffold [guide|give|reload]");
    }

    public String storageFailed() {
        return get("storage-failed", "#FF5555Failed to start the database. Check database-info.yml.");
    }

    public String format(String template, String... replacements) {
        String result = template;
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            result = result.replace("%" + replacements[i] + "%", replacements[i + 1]);
        }
        return result;
    }

    private String get(String path, String def) {
        reloadResource();
        return getOrSetDefault(path, def);
    }
}
