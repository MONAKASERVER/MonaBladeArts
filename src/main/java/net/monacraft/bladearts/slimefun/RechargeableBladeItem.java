package net.monacraft.bladearts.slimefun;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.Rechargeable;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;

/**
 * Slimefun Rechargeable mechanical/tech blade that can be charged in a Slimefun Charging Bench
 * and consumes Joules (J) on attacks, summoned swords, and special arts for Overdrive output.
 */
public final class RechargeableBladeItem extends SlimefunItem implements Rechargeable {
    private final float maxCharge;

    public RechargeableBladeItem(
            ItemGroup itemGroup,
            SlimefunItemStack item,
            RecipeType recipeType,
            ItemStack[] recipe,
            float maxCharge
    ) {
        super(itemGroup, item, recipeType, recipe);
        this.maxCharge = maxCharge;
    }

    @Override
    public float getMaxItemCharge(@Nonnull ItemStack item) {
        return maxCharge;
    }
}
