package gg.drak.scaffold.nms.v26_2;

import gg.drak.scaffold.nms.NmsBridge;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

/**
 * Paper 26.x adapter. Uses display entities when a client is nearby.
 */
public final class NmsV26_2 implements NmsBridge {
    @Override
    public String id() {
        return "v26_2";
    }

    @Override
    public boolean supports(String minecraftVersion) {
        if (minecraftVersion == null) {
            return false;
        }
        return minecraftVersion.startsWith("26.");
    }

    @Override
    public void showBlockDisplay(Location location, Material material, Player player) {
        if (location.getWorld() == null || player == null) {
            return;
        }
        location.getWorld().spawn(location, BlockDisplay.class, display -> {
            display.setBlock(material.createBlockData());
            display.setBillboard(Display.Billboard.FIXED);
            display.setTransformation(new Transformation(
                    new Vector3f(),
                    new AxisAngle4f(),
                    new Vector3f(1f, 1f, 1f),
                    new AxisAngle4f()
            ));
            display.setPersistent(false);
        });
    }
}
