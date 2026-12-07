package net.monacraft.bladearts.slimefun;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.items.groups.NestedItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.groups.SubItemGroup;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.implementation.SlimefunItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.monacraft.bladearts.MonaBladeArtsPlugin;
import net.monacraft.bladearts.item.BladeMaterialItem;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.EnumMap;
import java.util.Map;

/**
 * Built-in Slimefun addon registering all custom forging metals, elemental cores,
 * mechanical parts, cosmic materials, and the 9 Boss-exclusive Law Cores.
 */
public final class BladeMaterialsAddon {
    private final MonaBladeArtsPlugin plugin;
    private final Map<BladeMaterialItem, SlimefunItemStack> stacks = new EnumMap<>(BladeMaterialItem.class);

    public BladeMaterialsAddon(MonaBladeArtsPlugin plugin) {
        this.plugin = plugin;
    }

    public void register(NestedItemGroup root) {
        SubItemGroup metals = sub(root, "mat_metals", Material.NETHERITE_INGOT, "鍛造金属・合金", NamedTextColor.GOLD, 6);
        SubItemGroup cores = sub(root, "mat_cores", Material.HEART_OF_THE_SEA, "属性結晶・心核", NamedTextColor.AQUA, 7);
        SubItemGroup mech = sub(root, "mat_mech", Material.COMPARATOR, "機械刀パーツ", NamedTextColor.YELLOW, 8);
        SubItemGroup law = sub(root, "mat_laws", Material.BEACON, "法則核・神造素材", NamedTextColor.LIGHT_PURPLE, 9);
        metals.register(plugin);
        cores.register(plugin);
        mech.register(plugin);
        law.register(plugin);

        for (BladeMaterialItem item : BladeMaterialItem.values()) {
            stacks.put(item, new SlimefunItemStack(item.sfId(), plugin.items().material(item, 1)));
        }

        // --- Craftable Metals & Alloys ---
        reg(metals, BladeMaterialItem.RUSTED_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                new ItemStack[]{sf(SlimefunItems.STEEL_INGOT), stack(BladeMaterialItem.GRUDGE_FRAGMENT), null, null, null, null, null, null, null});
        reg(metals, BladeMaterialItem.SAKURA_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.STEEL_INGOT), new ItemStack(Material.CHERRY_SAPLING)));
        reg(metals, BladeMaterialItem.MOONLIGHT_SILVER, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.SILVER_INGOT), new ItemStack(Material.PHANTOM_MEMBRANE)));
        reg(metals, BladeMaterialItem.SHINKO_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                surround(stack(BladeMaterialItem.SAKURA_STEEL), stack(BladeMaterialItem.WHITE_FOX_TAIL)));
        reg(metals, BladeMaterialItem.OBSIDIAN_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.STEEL_INGOT), new ItemStack(Material.OBSIDIAN)));
        reg(metals, BladeMaterialItem.ICE_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.STEEL_INGOT), new ItemStack(Material.BLUE_ICE)));
        reg(metals, BladeMaterialItem.GALE_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.STEEL_INGOT), new ItemStack(Material.BREEZE_ROD)));
        reg(metals, BladeMaterialItem.THUNDER_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.STEEL_INGOT), new ItemStack(Material.LIGHTNING_ROD)));
        reg(metals, BladeMaterialItem.INFERNO_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.STEEL_INGOT), new ItemStack(Material.BLAZE_ROD)));
        reg(metals, BladeMaterialItem.BLOOD_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(stack(BladeMaterialItem.OBSIDIAN_STEEL), stack(BladeMaterialItem.CRIMSON_CRYSTAL)));
        reg(metals, BladeMaterialItem.HIHIIROKANE, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(new ItemStack(Material.GOLD_BLOCK), stack(BladeMaterialItem.SOLAR_CRYSTAL), new ItemStack(Material.NETHERITE_INGOT)));
        reg(metals, BladeMaterialItem.VOID_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(stack(BladeMaterialItem.BLOOD_STEEL), stack(BladeMaterialItem.VOID_CRYSTAL)));
        reg(metals, BladeMaterialItem.CELESTIAL_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(stack(BladeMaterialItem.HIHIIROKANE), stack(BladeMaterialItem.CELESTIAL_CRYSTAL)));
        reg(metals, BladeMaterialItem.ABYSS_GOD_STEEL, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(stack(BladeMaterialItem.VOID_STEEL), stack(BladeMaterialItem.ABYSS_CRYSTAL)));
        reg(metals, BladeMaterialItem.SINGULARITY_MATTER, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(stack(BladeMaterialItem.ABYSS_GOD_STEEL), stack(BladeMaterialItem.GRAVITY_CRYSTAL)));
        reg(metals, BladeMaterialItem.ASTRAL_MATTER, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.BLISTERING_INGOT_3), stack(BladeMaterialItem.STAR_CRYSTAL)));
        reg(metals, BladeMaterialItem.INFINIUM_MATTER, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(stack(BladeMaterialItem.SINGULARITY_MATTER), stack(BladeMaterialItem.ASTRAL_MATTER), new ItemStack(Material.NETHER_STAR)));

        // --- Mechanical Blade Parts ---
        reg(mech, BladeMaterialItem.TITANIUM_ALLOY, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(sf(SlimefunItems.STEEL_INGOT), sf(SlimefunItems.REINFORCED_ALLOY_INGOT)));
        reg(mech, BladeMaterialItem.CARBIDE_ALLOY, RecipeType.ENHANCED_CRAFTING_TABLE,
                cross(stack(BladeMaterialItem.TITANIUM_ALLOY), sf(SlimefunItems.HARDENED_METAL_INGOT)));
        reg(mech, BladeMaterialItem.VIBRO_OSCILLATOR, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(new ItemStack(Material.COPPER_INGOT), new ItemStack(Material.REDSTONE_BLOCK), new ItemStack(Material.AMETHYST_SHARD)));
        reg(mech, BladeMaterialItem.THERMAL_EMITTER, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(stack(BladeMaterialItem.CARBIDE_ALLOY), new ItemStack(Material.BLAZE_ROD), sf(SlimefunItems.HEATING_COIL)));
        reg(mech, BladeMaterialItem.PARTICLE_ACCELERATOR_UNIT, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(new ItemStack(Material.ENDER_PEARL), stack(BladeMaterialItem.CHARGED_PARTICLE_CRYSTAL), sf(SlimefunItems.ELECTRO_MAGNET)));
        reg(mech, BladeMaterialItem.SUPERCONDUCTOR_COIL, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(sf(SlimefunItems.SILVER_INGOT), new ItemStack(Material.COPPER_INGOT), stack(BladeMaterialItem.PERMAFROST_CORE)));
        reg(mech, BladeMaterialItem.QUANTUM_BOARD, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(new ItemStack(Material.NETHER_STAR), stack(BladeMaterialItem.DIMENSIONAL_CORE), sf(SlimefunItems.ANDROID_MEMORY_CORE)));
        reg(mech, BladeMaterialItem.HIGH_DENSITY_BATTERY, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(new ItemStack(Material.COPPER_INGOT), new ItemStack(Material.LAPIS_BLOCK), sf(SlimefunItems.BATTERY)));
        reg(mech, BladeMaterialItem.INFINITE_COMPUTE_BOARD, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(stack(BladeMaterialItem.QUANTUM_BOARD), stack(BladeMaterialItem.SINGULARITY_MATTER), sf(SlimefunItems.POWER_CRYSTAL)));
        reg(mech, BladeMaterialItem.ULTRA_CAPACITOR, RecipeType.ENHANCED_CRAFTING_TABLE,
                crossCenter(stack(BladeMaterialItem.HIGH_DENSITY_BATTERY), sf(SlimefunItems.CARBONADO), sf(SlimefunItems.POWER_CRYSTAL)));

        // --- Remaining Drop-only Cores, Cosmic Materials & 9 Boss Law Cores ---
        for (BladeMaterialItem item : BladeMaterialItem.values()) {
            if (SlimefunItem.getById(item.sfId()) != null) continue;
            SubItemGroup target = switch (item.group()) {
                case METAL -> metals;
                case CORE -> cores;
                case MECH -> mech;
                case COSMIC, LAW_CORE -> law;
            };
            reg(target, item, RecipeType.MOB_DROP, new ItemStack[9]);
        }

        plugin.getLogger().info("Registered " + BladeMaterialItem.values().length + " custom forging materials & law cores in Slimefun");
    }

    public ItemStack stack(BladeMaterialItem item) {
        SlimefunItemStack sf = stacks.get(item);
        return sf != null ? sf.item().clone() : plugin.items().material(item, 1);
    }

    private static ItemStack sf(SlimefunItemStack stack) {
        return stack.item();
    }

    private void reg(SubItemGroup group, BladeMaterialItem item, RecipeType type, ItemStack[] recipe) {
        new SlimefunItem(group, stacks.get(item), type, recipe).register(plugin);
    }

    private ItemStack[] cross(ItemStack a, ItemStack b) {
        return new ItemStack[]{a, b, a, b, null, b, a, b, a};
    }

    private ItemStack[] crossCenter(ItemStack a, ItemStack b, ItemStack c) {
        return new ItemStack[]{a, b, a, b, c, b, a, b, a};
    }

    private ItemStack[] surround(ItemStack a, ItemStack center) {
        return new ItemStack[]{null, a, null, a, center, a, null, a, null};
    }

    private SubItemGroup sub(NestedItemGroup root, String id, Material mat, String name, NamedTextColor color, int tier) {
        ItemStack icon = new ItemStack(mat);
        ItemMeta meta = icon.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        icon.setItemMeta(meta);
        return new SubItemGroup(new NamespacedKey(plugin, "guide_" + id), root, icon, tier);
    }
}
