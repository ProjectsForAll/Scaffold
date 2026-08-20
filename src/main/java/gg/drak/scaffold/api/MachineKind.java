package gg.drak.scaffold.api;

/**
 * Built-in ticking behaviours. Addons can also register custom {@link gg.drak.scaffold.machine.MachineTicker}s.
 */
public enum MachineKind {
    NONE,
    ELECTRIC_PROCESSOR,
    FUEL_GENERATOR,
    SOLAR_GENERATOR,
    CAPACITOR,
    ENERGY_CONNECTOR,
    ENERGY_REGULATOR,
    CARGO_MANAGER,
    CARGO_CONNECTOR,
    CARGO_INPUT,
    CARGO_OUTPUT,
    FLUID_PIPE,
    FLUID_TANK,
    FLUID_PUMP,
    MANUAL_MULTIBLOCK,
    HYDRAULIC_PROCESSOR,
    DIESEL_GENERATOR
}
