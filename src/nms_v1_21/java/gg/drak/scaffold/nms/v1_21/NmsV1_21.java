package gg.drak.scaffold.nms.v1_21;

import gg.drak.scaffold.nms.NmsBridge;

/**
 * Stub adapter for 1.21 servers. Packed into the main jar; expanded when NMS is required.
 */
public final class NmsV1_21 implements NmsBridge {
    @Override
    public String id() {
        return "v1_21";
    }

    @Override
    public boolean supports(String minecraftVersion) {
        return minecraftVersion != null && minecraftVersion.startsWith("1.21");
    }
}
