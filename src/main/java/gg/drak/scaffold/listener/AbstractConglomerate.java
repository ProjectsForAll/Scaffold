package gg.drak.scaffold.listener;

import gg.drak.scaffold.Scaffold;
import gg.drak.thebase.events.BaseEventHandler;
import host.plas.bou.events.ListenerConglomerate;
import org.bukkit.Bukkit;

/**
 * Registers Bukkit and BOU listeners.
 */
public abstract class AbstractConglomerate implements ListenerConglomerate {
    public AbstractConglomerate() {
        Bukkit.getPluginManager().registerEvents(this, Scaffold.getInstance());
        BaseEventHandler.bake(this, Scaffold.getInstance());
    }
}
