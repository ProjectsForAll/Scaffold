package gg.drak.scaffold.config;

import gg.drak.scaffold.Scaffold;
import gg.drak.thebase.storage.resources.flat.simple.SimpleConfiguration;

/**
 * Core plugin settings from {@code config.yml}.
 */
public final class MainConfig extends SimpleConfiguration {
    public MainConfig() {
        super("config.yml", Scaffold.getInstance(), true);
    }

    @Override
    public void init() {
        getTickRate();
        getEnergyRange();
        getCargoRange();
        getFluidRange();
        getMaxMachinesPerChunk();
        getLanguage();
        isGiveGuideOnJoin();
        isDebug();
    }

    public int getTickRate() {
        reloadResource();
        return getOrSetDefault("tick-rate", 10);
    }

    public int getEnergyRange() {
        reloadResource();
        return getOrSetDefault("energy-range", 6);
    }

    public int getCargoRange() {
        reloadResource();
        return getOrSetDefault("cargo-range", 8);
    }

    public int getFluidRange() {
        reloadResource();
        return getOrSetDefault("fluid-range", 8);
    }

    public int getMaxMachinesPerChunk() {
        reloadResource();
        return getOrSetDefault("max-machines-per-chunk", 64);
    }

    public String getLanguage() {
        reloadResource();
        return getOrSetDefault("language", "en");
    }

    public boolean isGiveGuideOnJoin() {
        reloadResource();
        return getOrSetDefault("give-guide-on-join", true);
    }

    public boolean isDebug() {
        reloadResource();
        return getOrSetDefault("debug", false);
    }
}
