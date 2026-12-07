package net.monacraft.bladearts.slimefun;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.abstractItems.AContainer;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * Reusable Slimefun Electric Processing Machine (AContainer) for MonaBladeArts.
 * Connects natively to Slimefun Energy Networks and processes custom blade alloys,
 * ProudSouls, mechanical blade parts, and cosmic singularity matter.
 */
public final class BladeMachineBlock extends AContainer {
    public record MachineRecipe(int seconds, ItemStack[] inputs, ItemStack[] outputs) {}

    private final String machineId;
    private final ItemStack progressBar;
    private final List<MachineRecipe> machineRecipes;

    public BladeMachineBlock(
            ItemGroup itemGroup,
            SlimefunItemStack item,
            RecipeType recipeType,
            ItemStack[] recipe,
            String machineId,
            ItemStack progressBar,
            List<MachineRecipe> machineRecipes
    ) {
        super(itemGroup, item, recipeType, recipe);
        this.machineId = machineId;
        this.progressBar = progressBar;
        this.machineRecipes = machineRecipes;
    }

    @Override
    protected void registerDefaultRecipes() {
        for (MachineRecipe r : machineRecipes) {
            registerRecipe(r.seconds(), r.inputs(), r.outputs());
        }
    }

    @Nonnull
    @Override
    public ItemStack getProgressBar() {
        return progressBar.clone();
    }

    @Nonnull
    @Override
    public String getMachineIdentifier() {
        return machineId;
    }
}
