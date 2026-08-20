package gg.drak.scaffold.api.event;

import gg.drak.scaffold.api.ScaffoldAddon;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Fired after an addon has registered its content.
 */
public final class ScaffoldAddonRegisterEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final ScaffoldAddon addon;

    public ScaffoldAddonRegisterEvent(ScaffoldAddon addon) {
        this.addon = addon;
    }

    public ScaffoldAddon getAddon() {
        return this.addon;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
