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
import net.monacraft.bladearts.item.BladeType;
import net.monacraft.bladearts.item.SoulItem;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class BladeGuideIntegration {
    private final MonaBladeArtsPlugin plugin;
    public BladeGuideIntegration(MonaBladeArtsPlugin plugin) { this.plugin = plugin; }

    public void register() {
        if (!plugin.getConfig().getBoolean("slimefun-guide.enabled", true)) return;
        if (!plugin.getServer().getPluginManager().isPluginEnabled("Slimefun")) return;

        NestedItemGroup root = new NestedItemGroup(key("root"), icon(Material.NETHERITE_SWORD, "刀剣戦闘", NamedTextColor.AQUA));
        SubItemGroup blades = new SubItemGroup(key("blades"), root, icon(Material.DIAMOND_SWORD, "刀剣・鍛錬", NamedTextColor.RED), 1);
        SubItemGroup mechBlades = new SubItemGroup(key("mech_blades"), root, icon(Material.LIGHTNING_ROD, "機械刀・SFアドオン", NamedTextColor.GOLD), 2);
        SubItemGroup projecteBlades = new SubItemGroup(key("projecte_blades"), root, icon(Material.REDSTONE_BLOCK, "錬金刀・MonaProjectEアドオン", NamedTextColor.RED), 3);
        SubItemGroup infinityBlades = new SubItemGroup(key("infinity_blades"), root, icon(Material.NETHER_STAR, "無限刀・Infinityアドオン", NamedTextColor.LIGHT_PURPLE), 4);
        SubItemGroup souls = new SubItemGroup(key("souls"), root, icon(Material.ECHO_SHARD, "刀魂素材", NamedTextColor.LIGHT_PURPLE), 5);

        boolean mechEnabled = plugin.getConfig().getBoolean("slimefun-mech-addon.enabled", true);
        boolean projecteEnabled = plugin.getConfig().getBoolean("monaprojecte-addon.enabled", true) && isMonaProjectEPresent();
        boolean infinityEnabled = plugin.getConfig().getBoolean("infinity-expansion-addon.enabled", true) && isInfinityExpansionPresent();

        root.register(plugin);
        blades.register(plugin);
        if (mechEnabled) mechBlades.register(plugin);
        if (projecteEnabled) projecteBlades.register(plugin);
        if (infinityEnabled) infinityBlades.register(plugin);
        souls.register(plugin);

        RecipeType table = new RecipeType(key("crafting"), icon(Material.CRAFTING_TABLE, "通常の作業台", NamedTextColor.GREEN));
        for (BladeType type : BladeType.values()) {
            if (type.category() != BladeType.Category.CORE) continue;
            SlimefunItemStack display = new SlimefunItemStack("MONABLADEARTS_" + type.name(), plugin.items().blade(type));
            new SlimefunItem(blades, display, table, plugin.recipes().guideRecipe(type)).register(plugin);
        }

        SlimefunItemStack overdriveStack = null;
        if (mechEnabled) {
            overdriveStack = registerMechBlades(mechBlades);
        }
        if (projecteEnabled) {
            registerMonaProjectEBlades(projecteBlades);
        }
        if (infinityEnabled) {
            registerInfinityBlades(infinityBlades, overdriveStack);
        }

        for (SoulItem type : SoulItem.values()) {
            SlimefunItemStack display = new SlimefunItemStack("MONABLADEARTS_" + type.name(), plugin.items().soul(type, 1));
            ItemStack unit = type == SoulItem.FRAGMENT ? new ItemStack(Material.AMETHYST_SHARD) : plugin.items().soul(SoulItem.values()[type.ordinal() - 1], 1);
            ItemStack[] recipe = type == SoulItem.FRAGMENT ? new ItemStack[0] : new ItemStack[]{unit, unit, unit, unit, new ItemStack(Material.AMETHYST_BLOCK), unit, unit, unit, unit};
            new SlimefunItem(souls, display, type == SoulItem.FRAGMENT ? RecipeType.NULL : table, recipe).register(plugin);
        }
        BladeMaterialsAddon materialsAddon = new BladeMaterialsAddon(plugin);
        materialsAddon.register(root);
        new BladeMachinesAddon(plugin, materialsAddon).register(root);
        plugin.getLogger().info("Registered 18 core blades"
                + (mechEnabled ? " + 6 Slimefun mech blades" : "")
                + (projecteEnabled ? " + 4 MonaProjectE alchemy blades" : "")
                + (infinityEnabled ? " + 4 InfinityExpansion blades" : "")
                + " in the Slimefun guide");
    }

    private SlimefunItemStack registerMechBlades(SubItemGroup mechGroup) {
        ItemStack soulIngot = plugin.items().soul(SoulItem.INGOT, 1);
        ItemStack soulCrystal = plugin.items().soul(SoulItem.CRYSTAL, 1);
        ItemStack soulSphere = plugin.items().soul(SoulItem.SPHERE, 1);
        ItemStack soulTrap = plugin.items().soul(SoulItem.TRAPEZOHEDRON, 1);

        SlimefunItemStack vibro = sfBlade(BladeType.MECH_VIBRO);
        new RechargeableBladeItem(mechGroup, vibro, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.STEEL_INGOT), sf(SlimefunItems.ELECTRIC_MOTOR), sf(SlimefunItems.STEEL_INGOT),
                soulIngot, plugin.items().blade(BladeType.NAMELESS), soulIngot,
                sf(SlimefunItems.REDSTONE_ALLOY), sf(SlimefunItems.BATTERY), sf(SlimefunItems.REDSTONE_ALLOY)
        }, BladeType.MECH_VIBRO.maxEnergyCharge()).register(plugin);

        SlimefunItemStack thermal = sfBlade(BladeType.MECH_THERMAL);
        new RechargeableBladeItem(mechGroup, thermal, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.HEATING_COIL), sf(SlimefunItems.REDSTONE_ALLOY), sf(SlimefunItems.HEATING_COIL),
                soulCrystal, sf(vibro), soulCrystal,
                sf(SlimefunItems.REINFORCED_ALLOY_INGOT), sf(SlimefunItems.BATTERY), sf(SlimefunItems.REINFORCED_ALLOY_INGOT)
        }, BladeType.MECH_THERMAL.maxEnergyCharge()).register(plugin);

        SlimefunItemStack plasma = sfBlade(BladeType.MECH_PLASMA);
        new RechargeableBladeItem(mechGroup, plasma, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.ELECTRO_MAGNET), sf(SlimefunItems.POWER_CRYSTAL), sf(SlimefunItems.ELECTRO_MAGNET),
                soulCrystal, sf(vibro), soulCrystal,
                sf(SlimefunItems.REINFORCED_ALLOY_INGOT), sf(SlimefunItems.BATTERY), sf(SlimefunItems.REINFORCED_ALLOY_INGOT)
        }, BladeType.MECH_PLASMA.maxEnergyCharge()).register(plugin);

        SlimefunItemStack rail = sfBlade(BladeType.MECH_RAIL);
        new RechargeableBladeItem(mechGroup, rail, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.CARBONADO), sf(SlimefunItems.ELECTRO_MAGNET), sf(SlimefunItems.CARBONADO),
                soulSphere, sf(plasma), soulSphere,
                sf(SlimefunItems.REINFORCED_ALLOY_INGOT), sf(SlimefunItems.ELECTRIC_MOTOR), sf(SlimefunItems.REINFORCED_ALLOY_INGOT)
        }, BladeType.MECH_RAIL.maxEnergyCharge()).register(plugin);

        SlimefunItemStack chrono = sfBlade(BladeType.MECH_CHRONO);
        new RechargeableBladeItem(mechGroup, chrono, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.CARBONADO), sf(SlimefunItems.ANDROID_MEMORY_CORE), sf(SlimefunItems.CARBONADO),
                soulSphere, sf(plasma), soulSphere,
                sf(SlimefunItems.POWER_CRYSTAL), sf(SlimefunItems.REINFORCED_ALLOY_INGOT), sf(SlimefunItems.POWER_CRYSTAL)
        }, BladeType.MECH_CHRONO.maxEnergyCharge()).register(plugin);

        SlimefunItemStack overdrive = sfBlade(BladeType.MECH_OVERDRIVE);
        new RechargeableBladeItem(mechGroup, overdrive, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                sf(SlimefunItems.POWER_CRYSTAL), sf(SlimefunItems.ANDROID_MEMORY_CORE), sf(SlimefunItems.POWER_CRYSTAL),
                sf(rail), soulTrap, sf(thermal),
                sf(SlimefunItems.CARBONADO), sf(SlimefunItems.REINFORCED_ALLOY_INGOT), sf(SlimefunItems.CARBONADO)
        }, BladeType.MECH_OVERDRIVE.maxEnergyCharge()).register(plugin);

        return overdrive;
    }

    private void registerMonaProjectEBlades(SubItemGroup projecteGroup) {
        ItemStack philo = resolveAddonItem(new ItemStack(Material.NETHER_STAR), "MONAPROJECTE_PHILOSOPHERS_STONE");
        ItemStack aeternalis = resolveAddonItem(sf(SlimefunItems.BLISTERING_INGOT_3), "MONAPROJECTE_AETERNALIS_FUEL");
        ItemStack highDust = resolveAddonItem(new ItemStack(Material.REDSTONE_BLOCK), "MONAPROJECTE_HIGH_COVALENCE_DUST");
        ItemStack darkMatter = resolveAddonItem(sf(SlimefunItems.CARBONADO), "MONAPROJECTE_DARK_MATTER");
        ItemStack darkBlock = resolveAddonItem(sf(SlimefunItems.REINFORCED_ALLOY_INGOT), "MONAPROJECTE_DARK_MATTER_BLOCK");
        ItemStack dmSword = resolveAddonItem(new ItemStack(Material.NETHERITE_SWORD), "MONAPROJECTE_DM_SWORD");
        ItemStack redMatter = resolveAddonItem(sf(SlimefunItems.BLISTERING_INGOT_3), "MONAPROJECTE_RED_MATTER");
        ItemStack redBlock = resolveAddonItem(sf(SlimefunItems.REINFORCED_ALLOY_INGOT), "MONAPROJECTE_RED_MATTER_BLOCK");
        ItemStack rmKatar = resolveAddonItem(new ItemStack(Material.NETHERITE_SWORD), "MONAPROJECTE_RM_KATAR", "MONAPROJECTE_RM_SWORD");
        ItemStack kleinOmega = resolveAddonItem(sf(SlimefunItems.POWER_CRYSTAL), "MONAPROJECTE_KLEIN_STAR_OMEGA", "MONAPROJECTE_KLEIN_STAR_SPHERE");
        ItemStack arcanaRing = resolveAddonItem(sf(SlimefunItems.POWER_CRYSTAL), "MONAPROJECTE_ARCANA_RING", "MONAPROJECTE_VOID_RING");
        ItemStack soulSphere = plugin.items().soul(SoulItem.SPHERE, 1);
        ItemStack soulTrap = plugin.items().soul(SoulItem.TRAPEZOHEDRON, 1);

        // 1. 賢者刀《アルケミア》 (16.5 ATK)
        SlimefunItemStack alchemical = sfBlade(BladeType.PE_ALCHEMICAL);
        new SlimefunItem(projecteGroup, alchemical, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                aeternalis, philo, aeternalis,
                highDust, plugin.items().blade(BladeType.WHITE), highDust,
                aeternalis, soulSphere, aeternalis
        }).register(plugin);

        // 2. 暗黒物質刀《ダークマター》 (22.0 ATK)
        SlimefunItemStack darkBlade = sfBlade(BladeType.PE_DARK_MATTER);
        new SlimefunItem(projecteGroup, darkBlade, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                darkMatter, darkBlock, darkMatter,
                dmSword, sf(alchemical), soulSphere,
                darkMatter, darkBlock, darkMatter
        }).register(plugin);

        // 3. 紅蓮物質刀《レッドカタール》 (29.0 ATK)
        SlimefunItemStack redBlade = sfBlade(BladeType.PE_RED_MATTER);
        new SlimefunItem(projecteGroup, redBlade, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                redMatter, redBlock, redMatter,
                rmKatar, sf(darkBlade), soulTrap,
                redMatter, redBlock, redMatter
        }).register(plugin);

        // 4. 星辰錬金刀《クラインΩ》 (36.0 ATK)
        SlimefunItemStack kleinBlade = sfBlade(BladeType.PE_KLEIN_OMEGA);
        new SlimefunItem(projecteGroup, kleinBlade, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                redBlock, kleinOmega, redBlock,
                philo, sf(redBlade), arcanaRing,
                aeternalis, soulTrap, aeternalis
        }).register(plugin);
    }

    private boolean isMonaProjectEPresent() {
        return plugin.getServer().getPluginManager().isPluginEnabled("MonaProjectE")
                || SlimefunItem.getById("MONAPROJECTE_DARK_MATTER") != null
                || SlimefunItem.getById("MONAPROJECTE_PHILOSOPHERS_STONE") != null;
    }

    private void registerInfinityBlades(SubItemGroup infinityGroup, SlimefunItemStack overdriveStack) {
        ItemStack voidIngot = resolveAddonItem(sf(SlimefunItems.CARBONADO), "VOID_INGOT", "IE_VOID_INGOT");
        ItemStack infiniteIngot = resolveAddonItem(sf(SlimefunItems.REINFORCED_ALLOY_INGOT), "INFINITE_INGOT", "IE_INFINITE_INGOT", "INFINITY_INGOT");
        ItemStack infiniteCircuit = resolveAddonItem(sf(SlimefunItems.ANDROID_MEMORY_CORE), "INFINITE_CIRCUIT", "IE_INFINITE_CIRCUIT", "INFINITE_CORE");
        ItemStack infinityMatrix = resolveAddonItem(sf(SlimefunItems.POWER_CRYSTAL), "INFINITY_MATRIX", "IE_INFINITY_MATRIX", "INFINITE_CORE");
        ItemStack magsteel = resolveAddonItem(sf(SlimefunItems.STEEL_INGOT), "MAGSTEEL", "IE_MAGSTEEL");
        ItemStack soulTrap = plugin.items().soul(SoulItem.TRAPEZOHEDRON, 1);

        // 1. 虚無刀《深淵》 (40.0 ATK) — Void Ingot x4 + Magsteel x2 + Soul Trapezohedron x2 + Void Blade
        SlimefunItemStack voidEdge = sfBlade(BladeType.INF_VOID_EDGE);
        new SlimefunItem(infinityGroup, voidEdge, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                voidIngot, magsteel, voidIngot,
                soulTrap, plugin.items().blade(BladeType.VOID), soulTrap,
                voidIngot, magsteel, voidIngot
        }).register(plugin);

        // 2. 特異点刀《事象地平》 (44.0 ATK) — Void Ingot x2 + Infinite Ingot x2 + Infinite Circuit x2 + Void Edge
        SlimefunItemStack singularity = sfBlade(BladeType.INF_SINGULARITY);
        new SlimefunItem(infinityGroup, singularity, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                infiniteIngot, infiniteCircuit, infiniteIngot,
                voidIngot, sf(voidEdge), voidIngot,
                soulTrap, infiniteCircuit, soulTrap
        }).register(plugin);

        // 3. 無限機構刀《マトリクス》 (48.5 ATK, Rechargeable 25,000 J)
        ItemStack matrixCoreBlade = overdriveStack != null ? sf(overdriveStack) : plugin.items().blade(BladeType.AETHER);
        SlimefunItemStack matrix = sfBlade(BladeType.INF_MATRIX);
        new RechargeableBladeItem(infinityGroup, matrix, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                infiniteIngot, infinityMatrix, infiniteIngot,
                infiniteCircuit, matrixCoreBlade, infiniteCircuit,
                infiniteIngot, soulTrap, infiniteIngot
        }, BladeType.INF_MATRIX.maxEnergyCharge()).register(plugin);

        // 4. 終焉神刀《インフィニティ》 (53.0 ATK) — Infinite Ingot x4 + Void Ingot x2 + Infinity Matrix + Singularity + Matrix
        SlimefunItemStack eternity = sfBlade(BladeType.INF_ETERNITY);
        new SlimefunItem(infinityGroup, eternity, RecipeType.ENHANCED_CRAFTING_TABLE, new ItemStack[]{
                infiniteIngot, infinityMatrix, infiniteIngot,
                sf(singularity), voidIngot, sf(matrix),
                infiniteIngot, voidIngot, infiniteIngot
        }).register(plugin);
    }

    private static ItemStack sf(SlimefunItemStack stack) {
        return stack.item();
    }

    private boolean isInfinityExpansionPresent() {
        var pm = plugin.getServer().getPluginManager();
        return pm.isPluginEnabled("InfinityExpansion")
                || pm.isPluginEnabled("InfinityExpansion2")
                || SlimefunItem.getById("INFINITE_INGOT") != null
                || SlimefunItem.getById("IE_INFINITE_INGOT") != null
                || SlimefunItem.getById("VOID_INGOT") != null
                || SlimefunItem.getById("IE_VOID_INGOT") != null;
    }

    private ItemStack resolveAddonItem(ItemStack fallback, String... ids) {
        for (String id : ids) {
            SlimefunItem sf = SlimefunItem.getById(id);
            if (sf != null) return sf.getItem().clone();
        }
        return fallback;
    }

    private SlimefunItemStack sfBlade(BladeType type) {
        return new SlimefunItemStack("MONABLADEARTS_" + type.name(), plugin.items().blade(type));
    }

    private NamespacedKey key(String value) { return new NamespacedKey(plugin, "guide_" + value); }
    private ItemStack icon(Material material, String name, NamedTextColor color) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }
}
