package net.monacraft.bladearts.slimefun;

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
import net.monacraft.bladearts.item.SoulItem;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/**
 * Registers 4 Slimefun Electric Processing Machines (AContainer) for MonaBladeArts:
 *   1. 抜刀合金精錬炉 (Blade Alloy Foundry) — 64 J/t
 *   2. 耀魂濃縮精製機 (ProudSoul & Crystal Condenser) — 96 J/t
 *   3. 精密機械刀組立機 (Mechanical Blade Precision Assembler) — 192 J/t
 *   4. 超圧縮特異点生成機 (Singularity Matter Compressor) — 512 J/t
 */
public final class BladeMachinesAddon {
    private final MonaBladeArtsPlugin plugin;
    private final BladeMaterialsAddon materials;

    public BladeMachinesAddon(MonaBladeArtsPlugin plugin, BladeMaterialsAddon materials) {
        this.plugin = plugin;
        this.materials = materials;
    }

    public void register(NestedItemGroup root) {
        ItemStack icon = new ItemStack(Material.BLAST_FURNACE);
        ItemMeta im = icon.getItemMeta();
        im.displayName(Component.text("抜刀鍛造機械・加工設備", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
        icon.setItemMeta(im);
        SubItemGroup machines = new SubItemGroup(new NamespacedKey(plugin, "guide_machines"), root, icon, 10);
        machines.register(plugin);

        // 1. 抜刀合金精錬炉 (Blade Alloy Foundry)
        SlimefunItemStack foundryStack = new SlimefunItemStack(
                "MONABLADEARTS_ALLOY_FOUNDRY",
                Material.BLAST_FURNACE,
                "&6抜刀合金精錬炉 &7(Blade Alloy Foundry)",
                "&7鋼鉄・属性素材から抜刀剣用の特殊鋼・合金を電動精錬します",
                "&8⇨ &e⚡ &764 J/tick  (容量: 2,048 J)"
        );
        List<BladeMachineBlock.MachineRecipe> foundryRecipes = List.of(
                rec(6, new ItemStack[]{qty(SlimefunItems.STEEL_INGOT, 2), mat(BladeMaterialItem.GRUDGE_FRAGMENT, 1)}, mat(BladeMaterialItem.RUSTED_STEEL, 1)),
                rec(6, new ItemStack[]{qty(SlimefunItems.STEEL_INGOT, 2), new ItemStack(Material.CHERRY_SAPLING, 2)}, mat(BladeMaterialItem.SAKURA_STEEL, 1)),
                rec(6, new ItemStack[]{qty(SlimefunItems.SILVER_INGOT, 2), new ItemStack(Material.PHANTOM_MEMBRANE, 2)}, mat(BladeMaterialItem.MOONLIGHT_SILVER, 1)),
                rec(8, new ItemStack[]{qty(SlimefunItems.STEEL_INGOT, 2), new ItemStack(Material.OBSIDIAN, 2)}, mat(BladeMaterialItem.OBSIDIAN_STEEL, 1)),
                rec(8, new ItemStack[]{qty(SlimefunItems.STEEL_INGOT, 2), new ItemStack(Material.BLUE_ICE, 2)}, mat(BladeMaterialItem.ICE_STEEL, 1)),
                rec(8, new ItemStack[]{qty(SlimefunItems.STEEL_INGOT, 2), new ItemStack(Material.BREEZE_ROD, 2)}, mat(BladeMaterialItem.GALE_STEEL, 1)),
                rec(8, new ItemStack[]{qty(SlimefunItems.STEEL_INGOT, 2), new ItemStack(Material.LIGHTNING_ROD, 2)}, mat(BladeMaterialItem.THUNDER_STEEL, 1)),
                rec(8, new ItemStack[]{qty(SlimefunItems.STEEL_INGOT, 2), new ItemStack(Material.BLAZE_ROD, 2)}, mat(BladeMaterialItem.INFERNO_STEEL, 1)),
                rec(10, new ItemStack[]{qty(SlimefunItems.STEEL_INGOT, 2), qty(SlimefunItems.REINFORCED_ALLOY_INGOT, 1)}, mat(BladeMaterialItem.TITANIUM_ALLOY, 1)),
                rec(12, new ItemStack[]{mat(BladeMaterialItem.TITANIUM_ALLOY, 2), qty(SlimefunItems.HARDENED_METAL_INGOT, 1)}, mat(BladeMaterialItem.CARBIDE_ALLOY, 1)),
                rec(14, new ItemStack[]{new ItemStack(Material.GOLD_BLOCK, 1), mat(BladeMaterialItem.SOLAR_CRYSTAL, 2)}, mat(BladeMaterialItem.HIHIIROKANE, 1)),
                rec(14, new ItemStack[]{mat(BladeMaterialItem.BLOOD_STEEL, 2), mat(BladeMaterialItem.VOID_CRYSTAL, 2)}, mat(BladeMaterialItem.VOID_STEEL, 1)),
                rec(16, new ItemStack[]{mat(BladeMaterialItem.HIHIIROKANE, 2), mat(BladeMaterialItem.CELESTIAL_CRYSTAL, 2)}, mat(BladeMaterialItem.CELESTIAL_STEEL, 1))
        );
        new BladeMachineBlock(machines, foundryStack, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.STEEL_INGOT), sf(SlimefunItems.HEATING_COIL), sf(SlimefunItems.STEEL_INGOT),
                sf(SlimefunItems.ELECTRIC_MOTOR), new ItemStack(Material.BLAST_FURNACE), sf(SlimefunItems.ELECTRIC_MOTOR),
                sf(SlimefunItems.REDSTONE_ALLOY), sf(SlimefunItems.BATTERY), sf(SlimefunItems.REDSTONE_ALLOY)
        }, "MONABLADEARTS_ALLOY_FOUNDRY", new ItemStack(Material.FLINT_AND_STEEL), foundryRecipes)
                .setCapacity(2048).setEnergyConsumption(64).setProcessingSpeed(1).register(plugin);

        // 2. 耀魂濃縮精製機 (ProudSoul & Crystal Condenser)
        SlimefunItemStack condenserStack = new SlimefunItemStack(
                "MONABLADEARTS_SOUL_CONDENSER",
                Material.BREWING_STAND,
                "&d耀魂濃縮精製機 &7(ProudSoul Condenser)",
                "&7耀魂素材を25%高効率で自動濃縮し、各種属性結晶を精製します",
                "&8⇨ &e⚡ &796 J/tick  (容量: 4,096 J)"
        );
        List<BladeMachineBlock.MachineRecipe> condenserRecipes = List.of(
                rec(6, new ItemStack[]{new ItemStack(Material.AMETHYST_SHARD, 4), new ItemStack(Material.COAL, 4)}, soul(SoulItem.FRAGMENT, 1)),
                rec(8, new ItemStack[]{soul(SoulItem.FRAGMENT, 6)}, soul(SoulItem.SOUL, 1)),
                rec(10, new ItemStack[]{soul(SoulItem.SOUL, 6)}, soul(SoulItem.INGOT, 1)),
                rec(12, new ItemStack[]{soul(SoulItem.INGOT, 6)}, soul(SoulItem.CRYSTAL, 1)),
                rec(14, new ItemStack[]{soul(SoulItem.CRYSTAL, 6)}, soul(SoulItem.SPHERE, 1)),
                rec(18, new ItemStack[]{soul(SoulItem.SPHERE, 6)}, soul(SoulItem.TRAPEZOHEDRON, 1)),
                rec(6, new ItemStack[]{new ItemStack(Material.REDSTONE_BLOCK, 2)}, mat(BladeMaterialItem.RUBY_GEM, 1)),
                rec(8, new ItemStack[]{new ItemStack(Material.PRISMARINE_CRYSTALS, 4), new ItemStack(Material.REDSTONE, 4)}, mat(BladeMaterialItem.CHARGED_PARTICLE_CRYSTAL, 1)),
                rec(10, new ItemStack[]{new ItemStack(Material.AMETHYST_CLUSTER, 2), new ItemStack(Material.ENDER_PEARL, 4)}, mat(BladeMaterialItem.SPACETIME_CRYSTAL, 1)),
                rec(8, new ItemStack[]{new ItemStack(Material.GLOWSTONE, 4), new ItemStack(Material.GOLD_INGOT, 2)}, mat(BladeMaterialItem.SOLAR_CRYSTAL, 1)),
                rec(10, new ItemStack[]{new ItemStack(Material.AMETHYST_SHARD, 4), new ItemStack(Material.OBSIDIAN, 2)}, mat(BladeMaterialItem.VOID_CRYSTAL, 1))
        );
        new BladeMachineBlock(machines, condenserStack, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.REINFORCED_ALLOY_INGOT), sf(SlimefunItems.ELECTRO_MAGNET), sf(SlimefunItems.REINFORCED_ALLOY_INGOT),
                soul(SoulItem.INGOT, 1), new ItemStack(Material.AMETHYST_BLOCK), soul(SoulItem.INGOT, 1),
                sf(SlimefunItems.BATTERY), sf(SlimefunItems.ELECTRIC_MOTOR), sf(SlimefunItems.BATTERY)
        }, "MONABLADEARTS_SOUL_CONDENSER", new ItemStack(Material.AMETHYST_SHARD), condenserRecipes)
                .setCapacity(4096).setEnergyConsumption(96).setProcessingSpeed(1).register(plugin);

        // 3. 精密機械刀組立機 (Mechanical Blade Precision Assembler)
        SlimefunItemStack assemblerStack = new SlimefunItemStack(
                "MONABLADEARTS_MECH_ASSEMBLER",
                Material.SMITHING_TABLE,
                "&b精密機械刀組立機 &7(Mech Blade Assembler)",
                "&7発振器・コイル・量子演算基板・蓄電池などの機械刀パーツを自動組立します",
                "&8⇨ &e⚡ &7192 J/tick  (容量: 8,192 J)"
        );
        List<BladeMachineBlock.MachineRecipe> assemblerRecipes = List.of(
                rec(8, new ItemStack[]{new ItemStack(Material.COPPER_INGOT, 4), new ItemStack(Material.AMETHYST_SHARD, 2)}, mat(BladeMaterialItem.VIBRO_OSCILLATOR, 1)),
                rec(10, new ItemStack[]{mat(BladeMaterialItem.CARBIDE_ALLOY, 2), qty(SlimefunItems.HEATING_COIL, 1)}, mat(BladeMaterialItem.THERMAL_EMITTER, 1)),
                rec(12, new ItemStack[]{qty(SlimefunItems.ELECTRO_MAGNET, 2), mat(BladeMaterialItem.CHARGED_PARTICLE_CRYSTAL, 2)}, mat(BladeMaterialItem.PARTICLE_ACCELERATOR_UNIT, 1)),
                rec(12, new ItemStack[]{qty(SlimefunItems.SILVER_INGOT, 4), mat(BladeMaterialItem.PERMAFROST_CORE, 1)}, mat(BladeMaterialItem.SUPERCONDUCTOR_COIL, 1)),
                rec(10, new ItemStack[]{new ItemStack(Material.COPPER_INGOT, 4), qty(SlimefunItems.BATTERY, 2)}, mat(BladeMaterialItem.HIGH_DENSITY_BATTERY, 1)),
                rec(16, new ItemStack[]{qty(SlimefunItems.ANDROID_MEMORY_CORE, 1), mat(BladeMaterialItem.DIMENSIONAL_CORE, 1)}, mat(BladeMaterialItem.QUANTUM_BOARD, 1)),
                rec(20, new ItemStack[]{mat(BladeMaterialItem.QUANTUM_BOARD, 2), qty(SlimefunItems.POWER_CRYSTAL, 1)}, mat(BladeMaterialItem.INFINITE_COMPUTE_BOARD, 1)),
                rec(18, new ItemStack[]{mat(BladeMaterialItem.HIGH_DENSITY_BATTERY, 2), qty(SlimefunItems.CARBONADO, 1)}, mat(BladeMaterialItem.ULTRA_CAPACITOR, 1))
        );
        new BladeMachineBlock(machines, assemblerStack, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                mat(BladeMaterialItem.TITANIUM_ALLOY, 1), sf(SlimefunItems.ANDROID_MEMORY_CORE), mat(BladeMaterialItem.TITANIUM_ALLOY, 1),
                sf(SlimefunItems.ELECTRIC_MOTOR), new ItemStack(Material.SMITHING_TABLE), sf(SlimefunItems.ELECTRIC_MOTOR),
                sf(SlimefunItems.REINFORCED_ALLOY_INGOT), sf(SlimefunItems.POWER_CRYSTAL), sf(SlimefunItems.REINFORCED_ALLOY_INGOT)
        }, "MONABLADEARTS_MECH_ASSEMBLER", new ItemStack(Material.COMPARATOR), assemblerRecipes)
                .setCapacity(8192).setEnergyConsumption(192).setProcessingSpeed(1).register(plugin);

        // 4. 超圧縮特異点生成機 (Singularity Matter Compressor)
        SlimefunItemStack compressorStack = new SlimefunItemStack(
                "MONABLADEARTS_SINGULARITY_COMPRESSOR",
                Material.RESPAWN_ANCHOR,
                "&5超圧縮特異点生成機 &7(Singularity Compressor)",
                "&7虚無神鋼・特異点物質・人工ブラックホール・無限物質を超高圧生成します",
                "&8⇨ &e⚡ &7512 J/tick  (容量: 32,768 J)"
        );
        List<BladeMachineBlock.MachineRecipe> compressorRecipes = List.of(
                rec(16, new ItemStack[]{mat(BladeMaterialItem.VOID_STEEL, 4), mat(BladeMaterialItem.ABYSS_CRYSTAL, 4)}, mat(BladeMaterialItem.ABYSS_GOD_STEEL, 1)),
                rec(14, new ItemStack[]{mat(BladeMaterialItem.VOID_CRYSTAL, 8), new ItemStack(Material.OBSIDIAN, 8)}, mat(BladeMaterialItem.COMPRESSED_VOID, 1)),
                rec(14, new ItemStack[]{new ItemStack(Material.ENDER_PEARL, 8), new ItemStack(Material.OBSIDIAN, 8)}, mat(BladeMaterialItem.GRAVITY_CRYSTAL, 1)),
                rec(20, new ItemStack[]{mat(BladeMaterialItem.ABYSS_GOD_STEEL, 4), mat(BladeMaterialItem.GRAVITY_CRYSTAL, 4)}, mat(BladeMaterialItem.SINGULARITY_MATTER, 1)),
                rec(24, new ItemStack[]{mat(BladeMaterialItem.COMPRESSED_VOID, 4), mat(BladeMaterialItem.GRAVITY_CRYSTAL, 4)}, mat(BladeMaterialItem.ARTIFICIAL_BLACK_HOLE, 1)),
                rec(16, new ItemStack[]{new ItemStack(Material.PRISMARINE_CRYSTALS, 8), new ItemStack(Material.NETHER_STAR, 1)}, mat(BladeMaterialItem.STAR_CRYSTAL, 1)),
                rec(20, new ItemStack[]{qty(SlimefunItems.BLISTERING_INGOT_3, 4), mat(BladeMaterialItem.STAR_CRYSTAL, 4)}, mat(BladeMaterialItem.ASTRAL_MATTER, 1)),
                rec(30, new ItemStack[]{mat(BladeMaterialItem.SINGULARITY_MATTER, 4), mat(BladeMaterialItem.ASTRAL_MATTER, 4)}, mat(BladeMaterialItem.INFINIUM_MATTER, 1))
        );
        new BladeMachineBlock(machines, compressorStack, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.CARBONADO), mat(BladeMaterialItem.QUANTUM_BOARD, 1), sf(SlimefunItems.CARBONADO),
                mat(BladeMaterialItem.SUPERCONDUCTOR_COIL, 1), new ItemStack(Material.RESPAWN_ANCHOR), mat(BladeMaterialItem.SUPERCONDUCTOR_COIL, 1),
                sf(SlimefunItems.POWER_CRYSTAL), mat(BladeMaterialItem.HIGH_DENSITY_BATTERY, 1), sf(SlimefunItems.POWER_CRYSTAL)
        }, "MONABLADEARTS_SINGULARITY_COMPRESSOR", new ItemStack(Material.ENDER_EYE), compressorRecipes)
                .setCapacity(32768).setEnergyConsumption(512).setProcessingSpeed(1).register(plugin);

        plugin.getLogger().info("Registered 4 Slimefun electric processing machines for MonaBladeArts");
    }

    private BladeMachineBlock.MachineRecipe rec(int sec, ItemStack[] in, ItemStack out) {
        return new BladeMachineBlock.MachineRecipe(sec, in, new ItemStack[]{out});
    }

    private ItemStack mat(BladeMaterialItem item, int amt) {
        ItemStack s = materials.stack(item);
        s.setAmount(amt);
        return s;
    }

    private ItemStack soul(SoulItem item, int amt) {
        return plugin.items().soul(item, amt);
    }

    private ItemStack qty(SlimefunItemStack base, int amt) {
        return base.asQuantity(amt);
    }

    private static ItemStack sf(SlimefunItemStack stack) {
        return stack.item();
    }
}
