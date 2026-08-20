package gg.drak.scaffold.machine;

import gg.drak.scaffold.api.EnergyComponentType;
import gg.drak.scaffold.api.MachineKind;
import org.bukkit.NamespacedKey;

/**
 * Ticking behaviour and energy settings for a custom block.
 */
public final class MachineDefinition {
    private final NamespacedKey itemKey;
    private final MachineKind kind;
    private final EnergyComponentType energyType;
    private final int capacity;
    private final int energyPerTick;
    private final int processTime;
    private final String recipeType;

    public MachineDefinition(NamespacedKey itemKey, MachineKind kind, EnergyComponentType energyType, int capacity, int energyPerTick, int processTime, String recipeType) {
        this.itemKey = itemKey;
        this.kind = kind;
        this.energyType = energyType;
        this.capacity = capacity;
        this.energyPerTick = energyPerTick;
        this.processTime = processTime;
        this.recipeType = recipeType;
    }

    public NamespacedKey itemKey() {
        return this.itemKey;
    }

    public MachineKind kind() {
        return this.kind;
    }

    public EnergyComponentType energyType() {
        return this.energyType;
    }

    public int capacity() {
        return this.capacity;
    }

    public int energyPerTick() {
        return this.energyPerTick;
    }

    public int processTime() {
        return this.processTime;
    }

    public String recipeType() {
        return this.recipeType;
    }
}
