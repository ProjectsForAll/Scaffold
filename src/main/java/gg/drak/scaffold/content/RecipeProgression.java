package gg.drak.scaffold.content;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldAPI;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.machine.MachineDefinition;
import gg.drak.scaffold.recipe.ScaffoldRecipe;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Warns when a recipe result cannot be reached from vanilla items (circular or missing workstation).
 */
public final class RecipeProgression {
    private RecipeProgression() {
    }

    public static void warnUnreachable(ScaffoldAPI api) {
        Set<String> available = new HashSet<>();
        Map<String, List<String>> machinesByType = new HashMap<>();
        for (MachineDefinition definition : api.machines().all()) {
            String type = definition.recipeType();
            if (type == null || type.isBlank()) {
                continue;
            }
            machinesByType.computeIfAbsent(type, key -> new ArrayList<>()).add(definition.itemKey().getKey());
        }

        boolean changed = true;
        int guard = 0;
        while (changed && guard++ < 256) {
            changed = false;
            for (ScaffoldRecipe recipe : api.recipes().all()) {
                String result = recipe.result().getKey();
                if (available.contains(result)) {
                    continue;
                }
                if (!workstationReady(recipe.type(), available, machinesByType)) {
                    continue;
                }
                if (!ingredientsReady(api, recipe, available)) {
                    continue;
                }
                available.add(result);
                changed = true;
            }
        }

        Set<String> reported = new HashSet<>();
        for (ScaffoldRecipe recipe : api.recipes().all()) {
            String result = recipe.result().getKey();
            if (available.contains(result) || !reported.add(result)) {
                continue;
            }
            if (api.items().get(result).isEmpty()) {
                continue;
            }
            Scaffold.getInstance().logWarning("Unreachable recipe result (circular or missing workstation): " + result
                    + " via " + recipe.id() + " [" + recipe.type() + "]");
        }
    }

    private static boolean workstationReady(String type, Set<String> available, Map<String, List<String>> machinesByType) {
        if (type == null || type.equals("minecraft") || type.equals("vanilla")) {
            return true;
        }
        List<String> machines = machinesByType.get(type);
        if (machines == null || machines.isEmpty()) {
            return false;
        }
        for (String machineId : machines) {
            if (available.contains(machineId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean ingredientsReady(ScaffoldAPI api, ScaffoldRecipe recipe, Set<String> available) {
        for (String token : recipe.ingredients()) {
            if (isVanilla(token)) {
                continue;
            }
            ScaffoldItem custom = api.items().get(token).orElse(null);
            if (custom == null) {
                return false;
            }
            if (!available.contains(custom.getKey().getKey())) {
                return false;
            }
        }
        return true;
    }

    private static boolean isVanilla(String token) {
        try {
            Material.valueOf(token.toUpperCase(Locale.ROOT));
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
