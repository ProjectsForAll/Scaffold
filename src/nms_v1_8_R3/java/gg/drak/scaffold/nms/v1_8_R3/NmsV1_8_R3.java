package gg.drak.scaffold.nms.v1_8_R3;

import gg.drak.scaffold.nms.NmsBridge;

/**
 * Stub adapter for 1.8.8. Packed into the main jar. A Java 8 multi-release root can call this later.
 */
public final class NmsV1_8_R3 implements NmsBridge {
    @Override
    public String id() {
        return "v1_8_R3";
    }

    @Override
    public boolean supports(String minecraftVersion) {
        return minecraftVersion != null && (minecraftVersion.startsWith("1.8") || minecraftVersion.contains("1.8"));
    }
}
