package dev.notemplate.netherite;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Lets players upgrade diamond gear to netherite with just the ingot (no upgrade template).
 *
 * It works by cloning every vanilla "netherite upgrade" smithing recipe (diamond item + netherite ingot
 * + netherite upgrade template) into a second recipe whose template slot must be EMPTY.
 *
 * - The vanilla recipes are never touched, so using the template still works exactly as normal.
 * - Armor trims are a different recipe type (SmithingTrimRecipe) and are never touched.
 * - A trim template in the slot can never match our recipes, because they only match an empty template slot.
 */
public final class NoTemplateNetherite extends JavaPlugin {

    private final List<NamespacedKey> registered = new ArrayList<>();

    @Override
    public void onEnable() {
        ItemStack ingot = new ItemStack(Material.NETHERITE_INGOT);
        ItemStack upgradeTemplate = new ItemStack(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE);

        // Collect first, register after, so we never modify recipes while iterating them.
        List<SmithingTransformRecipe> vanilla = new ArrayList<>();
        Iterator<Recipe> it = Bukkit.recipeIterator();
        while (it.hasNext()) {
            Recipe recipe = it.next();
            if (!(recipe instanceof SmithingTransformRecipe smithing)) {
                continue;
            }
            // Only the netherite upgrade recipes: template = netherite upgrade template, addition = netherite ingot.
            if (smithing.getTemplate().test(upgradeTemplate) && smithing.getAddition().test(ingot)) {
                vanilla.add(smithing);
            }
        }

        for (SmithingTransformRecipe base : vanilla) {
            NamespacedKey key = new NamespacedKey(this, "no_template_" + base.getKey().getKey());
            Bukkit.removeRecipe(key);

            SmithingTransformRecipe copy = new SmithingTransformRecipe(
                    key,
                    base.getResult(),
                    RecipeChoice.empty(),
                    base.getBase(),
                    base.getAddition(),
                    true // keep enchantments, durability, name, trim, etc. from the diamond item
            );

            if (Bukkit.addRecipe(copy)) {
                registered.add(key);
            } else {
                getLogger().warning("Could not register recipe " + key);
            }
        }

        getLogger().info("Registered " + registered.size() + " template-free netherite upgrade recipes.");
    }

    @Override
    public void onDisable() {
        for (NamespacedKey key : registered) {
            Bukkit.removeRecipe(key);
        }
        registered.clear();
    }
}
