package gg.drak.scaffold.nms;

import gg.drak.scaffold.Scaffold;
import org.bukkit.Bukkit;

import java.lang.reflect.Constructor;
import java.util.List;

/**
 * Loads the first {@link NmsBridge} whose {@link NmsBridge#supports(String)} matches this server.
 */
public final class NmsLoader {
    private static final List<String> CANDIDATES = List.of(
            "gg.drak.scaffold.nms.v26_2.NmsV26_2",
            "gg.drak.scaffold.nms.v1_21.NmsV1_21",
            "gg.drak.scaffold.nms.v1_8_R3.NmsV1_8_R3"
    );

    private NmsLoader() {
    }

    public static NmsBridge load() {
        String version = minecraftVersion();
        for (String className : CANDIDATES) {
            NmsBridge bridge = tryLoad(className);
            if (bridge != null && bridge.supports(version)) {
                Scaffold.getInstance().logInfo("Using NMS adapter " + bridge.id() + " for " + version);
                return bridge;
            }
        }
        Scaffold.getInstance().logWarning("No version-specific NMS adapter matched " + version + "; using Bukkit fallback.");
        return new BukkitNmsBridge();
    }

    public static String minecraftVersion() {
        try {
            return Bukkit.getMinecraftVersion();
        } catch (NoSuchMethodError ignored) {
            return Bukkit.getBukkitVersion();
        }
    }

    private static NmsBridge tryLoad(String className) {
        try {
            Class<?> type = Class.forName(className);
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();
            if (instance instanceof NmsBridge bridge) {
                return bridge;
            }
        } catch (ClassNotFoundException ignored) {
            // Source set not on this jar.
        } catch (ReflectiveOperationException exception) {
            Scaffold.getInstance().logWarning("Failed to load " + className + ": " + exception.getMessage());
        }
        return null;
    }
}
