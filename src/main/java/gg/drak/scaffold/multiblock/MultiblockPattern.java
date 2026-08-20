package gg.drak.scaffold.multiblock;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.Map;

/**
 * Relative vanilla-block pattern used for manual machines.
 */
public final class MultiblockPattern {
    private final Map<BlockFace, Material> relatives;
    private final Material core;

    public MultiblockPattern(Material core, Map<BlockFace, Material> relatives) {
        this.core = core;
        this.relatives = relatives;
    }

    public boolean matches(Block clicked) {
        if (clicked.getType() != this.core) {
            return false;
        }
        for (Map.Entry<BlockFace, Material> entry : this.relatives.entrySet()) {
            if (clicked.getRelative(entry.getKey()).getType() != entry.getValue()) {
                return false;
            }
        }
        return true;
    }
}
