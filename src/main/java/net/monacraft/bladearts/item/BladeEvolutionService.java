package net.monacraft.bladearts.item;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.monacraft.bladearts.BladeKeys;
import net.monacraft.bladearts.MonaBladeArtsPlugin;
import net.monacraft.bladearts.combat.ProjectEEmcService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Full 32-blade Evolution Tree, Interactive Evolution & God-Forge GUI (/bladearts evolve),
 * 100% Data Inheritance, and Elemental/Boss Material Drop system.
 */
public final class BladeEvolutionService implements Listener {
    private static final String GUI_TITLE = "抜刀進化・神造鍛冶台";

    public record Ingredient(String key, String label, int amount, Material vanilla, BladeMaterialItem custom, SoulItem soul, BladeType extraBlade, String sfId) {
        static Ingredient vanilla(Material m, String label, int amt) { return new Ingredient("V:" + m.name(), label, amt, m, null, null, null, null); }
        static Ingredient mat(BladeMaterialItem m, int amt) { return new Ingredient("M:" + m.id(), m.displayName(), amt, null, m, null, null, null); }
        static Ingredient soul(SoulItem s, int amt) { return new Ingredient("S:" + s.id(), s.displayName(), amt, null, null, s, null, null); }
        static Ingredient blade(BladeType b) { return new Ingredient("B:" + b.id(), b.displayName(), 1, null, null, null, b, null); }
        static Ingredient sf(String sfId, String label, int amt) { return new Ingredient("SF:" + sfId, label, amt, null, null, null, null, sfId); }
    }

    public record EvolutionRecipe(
            BladeType target,
            BladeType source,
            int requiredKills,
            int requiredSouls,
            int requiredRefine,
            int requiredLevel,
            long requiredEmc,
            String specialNote,
            List<Ingredient> ingredients
    ) {}

    private final MonaBladeArtsPlugin plugin;
    private final BladeItemFactory items;
    private final BladeKeys keys;
    private final ProjectEEmcService emc = new ProjectEEmcService();
    private final Map<BladeType, EvolutionRecipe> recipes = new EnumMap<>(BladeType.class);

    public BladeEvolutionService(MonaBladeArtsPlugin plugin, BladeItemFactory items, BladeKeys keys) {
        this.plugin = plugin;
        this.items = items;
        this.keys = keys;
        registerEvolutionTree();
    }

    private void reg(EvolutionRecipe r) { recipes.put(r.target, r); }

    private void registerEvolutionTree() {
        // --- Tier 1: Basic Forging ---
        reg(new EvolutionRecipe(BladeType.BAMBOO, BladeType.WOOD, 20, 0, 0, 0, 0, null, List.of(
                Ingredient.vanilla(Material.STRING, "糸", 2), Ingredient.vanilla(Material.BAMBOO, "竹", 3), Ingredient.vanilla(Material.IRON_INGOT, "鉄インゴット", 1))));
        reg(new EvolutionRecipe(BladeType.SILVER_BAMBOO, BladeType.BAMBOO, 50, 100, 2, 0, 0, null, List.of(
                Ingredient.vanilla(Material.GOLD_INGOT, "金インゴット", 2), Ingredient.sf("SILVER_INGOT", "銀インゴット", 3), Ingredient.soul(SoulItem.FRAGMENT, 1))));
        reg(new EvolutionRecipe(BladeType.NAMELESS, BladeType.SILVER_BAMBOO, 100, 300, 5, 0, 0, null, List.of(
                Ingredient.vanilla(Material.LAPIS_LAZULI, "ラピスラズリ", 2), Ingredient.sf("STEEL_INGOT", "鋼鉄インゴット", 3), Ingredient.soul(SoulItem.SOUL, 1))));
        reg(new EvolutionRecipe(BladeType.RUSTED, BladeType.NAMELESS, 200, 500, 5, 0, 0, "LOW_DURABILITY", List.of(
                Ingredient.vanilla(Material.ROTTEN_FLESH, "腐った肉", 2), Ingredient.mat(BladeMaterialItem.RUSTED_STEEL, 3), Ingredient.mat(BladeMaterialItem.GRUDGE_FRAGMENT, 1))));

        // --- Tier 2: Elemental Blades ---
        reg(new EvolutionRecipe(BladeType.SAKURA, BladeType.NAMELESS, 250, 800, 10, 0, 0, null, List.of(
                Ingredient.vanilla(Material.CHERRY_SAPLING, "桜の苗木", 2), Ingredient.mat(BladeMaterialItem.SAKURA_STEEL, 3), Ingredient.mat(BladeMaterialItem.SAKURA_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.RUBY, BladeType.NAMELESS, 250, 800, 10, 0, 0, null, List.of(
                Ingredient.vanilla(Material.REDSTONE_BLOCK, "レッドストーンブロック", 2), Ingredient.mat(BladeMaterialItem.RUBY_GEM, 3), Ingredient.mat(BladeMaterialItem.RUBY_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.WHITE, BladeType.NAMELESS, 300, 1000, 10, 0, 0, "NIGHT", List.of(
                Ingredient.vanilla(Material.PHANTOM_MEMBRANE, "ファントムの皮膜", 2), Ingredient.mat(BladeMaterialItem.MOONLIGHT_SILVER, 3), Ingredient.mat(BladeMaterialItem.MOON_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.KITSUNE_WHITE, BladeType.SAKURA, 500, 2000, 15, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.WHITE_FOX_TAIL, 2), Ingredient.mat(BladeMaterialItem.SHINKO_STEEL, 3), Ingredient.mat(BladeMaterialItem.INARI_ORB, 1))));
        reg(new EvolutionRecipe(BladeType.KITSUNE_BLACK, BladeType.RUSTED, 600, 2500, 15, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.BLACK_FOX_TAIL, 2), Ingredient.mat(BladeMaterialItem.OBSIDIAN_STEEL, 3), Ingredient.mat(BladeMaterialItem.YASHA_ORB, 1))));
        reg(new EvolutionRecipe(BladeType.FROST, BladeType.WHITE, 600, 2500, 20, 0, 0, null, List.of(
                Ingredient.vanilla(Material.BLUE_ICE, "青氷", 2), Ingredient.mat(BladeMaterialItem.ICE_STEEL, 3), Ingredient.mat(BladeMaterialItem.PERMAFROST_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.GALE, BladeType.KITSUNE_WHITE, 650, 3000, 20, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.WIND_FEATHER, 2), Ingredient.mat(BladeMaterialItem.GALE_STEEL, 3), Ingredient.mat(BladeMaterialItem.TEMPEST_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.THUNDER, BladeType.FROST, 800, 3500, 25, 0, 0, null, List.of(
                Ingredient.vanilla(Material.LIGHTNING_ROD, "避雷針", 2), Ingredient.mat(BladeMaterialItem.THUNDER_STEEL, 3), Ingredient.mat(BladeMaterialItem.THUNDER_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.CRIMSON, BladeType.RUBY, 800, 3500, 25, 0, 0, null, List.of(
                Ingredient.vanilla(Material.BLAZE_ROD, "ブレイズロッド", 2), Ingredient.mat(BladeMaterialItem.INFERNO_STEEL, 3), Ingredient.mat(BladeMaterialItem.INFERNO_CORE, 1))));

        // --- Tier 3: Mythic & Cursed ---
        reg(new EvolutionRecipe(BladeType.UMBRA, BladeType.KITSUNE_BLACK, 1500, 8000, 35, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.BLOOD_STEEL, 3), Ingredient.mat(BladeMaterialItem.GREAT_GRUDGE_CRYSTAL, 2), Ingredient.mat(BladeMaterialItem.BLOOD_MOON_HEART, 1))));
        reg(new EvolutionRecipe(BladeType.SOLAR, BladeType.CRIMSON, 2000, 10000, 40, 0, 0, "DAY", List.of(
                Ingredient.mat(BladeMaterialItem.HIHIIROKANE, 3), Ingredient.mat(BladeMaterialItem.SOLAR_CRYSTAL, 2), Ingredient.mat(BladeMaterialItem.AMATERASU_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.VOID, BladeType.UMBRA, 2500, 15000, 50, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.VOID_STEEL, 3), Ingredient.mat(BladeMaterialItem.ECLIPSE_CRYSTAL, 2), Ingredient.mat(BladeMaterialItem.DIMENSIONAL_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.AETHER, BladeType.SOLAR, 3000, 20000, 60, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.CELESTIAL_STEEL, 3), Ingredient.mat(BladeMaterialItem.DRAGON_SCALE, 2), Ingredient.mat(BladeMaterialItem.YAMATA_CORE, 1))));

        // --- Mechanical Blades (6) ---
        reg(new EvolutionRecipe(BladeType.MECH_VIBRO, BladeType.AETHER, 3000, 20000, 60, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.TITANIUM_ALLOY, 8), Ingredient.mat(BladeMaterialItem.VIBRO_OSCILLATOR, 2),
                Ingredient.mat(BladeMaterialItem.HIGH_DENSITY_BATTERY, 1), Ingredient.vanilla(Material.REDSTONE_BLOCK, "レッドストーンブロック", 4))));
        reg(new EvolutionRecipe(BladeType.MECH_THERMAL, BladeType.MECH_VIBRO, 3500, 25000, 65, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.CARBIDE_ALLOY, 12), Ingredient.mat(BladeMaterialItem.THERMAL_EMITTER, 2),
                Ingredient.mat(BladeMaterialItem.HIGH_DENSITY_BATTERY, 2), Ingredient.mat(BladeMaterialItem.INFERNO_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.MECH_PLASMA, BladeType.MECH_THERMAL, 4000, 30000, 70, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.TITANIUM_ALLOY, 16), Ingredient.mat(BladeMaterialItem.PARTICLE_ACCELERATOR_UNIT, 2),
                Ingredient.mat(BladeMaterialItem.CHARGED_PARTICLE_CRYSTAL, 8), Ingredient.mat(BladeMaterialItem.HIGH_DENSITY_BATTERY, 4))));
        reg(new EvolutionRecipe(BladeType.MECH_RAIL, BladeType.MECH_PLASMA, 5000, 40000, 80, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.CARBIDE_ALLOY, 24), Ingredient.mat(BladeMaterialItem.SUPERCONDUCTOR_COIL, 8),
                Ingredient.mat(BladeMaterialItem.PARTICLE_ACCELERATOR_UNIT, 4), Ingredient.mat(BladeMaterialItem.THUNDER_CORE, 2),
                Ingredient.mat(BladeMaterialItem.HIGH_DENSITY_BATTERY, 6))));
        reg(new EvolutionRecipe(BladeType.MECH_CHRONO, BladeType.MECH_RAIL, 6500, 60000, 90, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.QUANTUM_BOARD, 8), Ingredient.mat(BladeMaterialItem.SPACETIME_CRYSTAL, 16),
                Ingredient.mat(BladeMaterialItem.SUPERCONDUCTOR_COIL, 16), Ingredient.mat(BladeMaterialItem.DIMENSIONAL_CORE, 2),
                Ingredient.vanilla(Material.NETHER_STAR, "ネザースター", 4))));
        reg(new EvolutionRecipe(BladeType.MECH_OVERDRIVE, BladeType.MECH_CHRONO, 10000, 100000, 100, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.QUANTUM_BOARD, 32), Ingredient.mat(BladeMaterialItem.CARBIDE_ALLOY, 64),
                Ingredient.mat(BladeMaterialItem.PARTICLE_ACCELERATOR_UNIT, 16), Ingredient.mat(BladeMaterialItem.SUPERCONDUCTOR_COIL, 32),
                Ingredient.mat(BladeMaterialItem.HIGH_DENSITY_BATTERY, 16), Ingredient.mat(BladeMaterialItem.ZERO_CORE, 1))));

        // --- EMC Alchemy Blades (4) ---
        reg(new EvolutionRecipe(BladeType.PE_ALCHEMICAL, BladeType.AETHER, 3000, 20000, 60, 0, 1_048_576L, null, List.of(
                Ingredient.sf("MONAPROJECTE_PHILOSOPHERS_STONE", "賢者の石", 1), Ingredient.vanilla(Material.DIAMOND_BLOCK, "ダイヤモンドブロック", 8),
                Ingredient.sf("MONAPROJECTE_MOBIUS_FUEL", "メビウス燃料", 16), Ingredient.mat(BladeMaterialItem.ALCHEMY_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.PE_DARK_MATTER, BladeType.PE_ALCHEMICAL, 5000, 50000, 80, 0, 8_388_608L, null, List.of(
                Ingredient.sf("MONAPROJECTE_DARK_MATTER", "ダークマター", 32), Ingredient.sf("MONAPROJECTE_AETERNALIS_FUEL", "エターナリス燃料", 64),
                Ingredient.mat(BladeMaterialItem.VOID_CRYSTAL, 16), Ingredient.mat(BladeMaterialItem.DARK_MATTER_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.PE_RED_MATTER, BladeType.PE_DARK_MATTER, 8000, 100000, 100, 0, 67_108_864L, null, List.of(
                Ingredient.sf("MONAPROJECTE_RED_MATTER", "レッドマター", 64), Ingredient.sf("MONAPROJECTE_DARK_MATTER", "ダークマター", 64),
                Ingredient.sf("MONAPROJECTE_AETERNALIS_FUEL", "エターナリス燃料", 128), Ingredient.mat(BladeMaterialItem.RED_MATTER_CORE, 1))));
        reg(new EvolutionRecipe(BladeType.PE_KLEIN_OMEGA, BladeType.PE_RED_MATTER, 15000, 250000, 150, 0, 1_073_741_824L, null, List.of(
                Ingredient.sf("MONAPROJECTE_RED_MATTER_BLOCK", "レッドマターブロック", 64), Ingredient.sf("MONAPROJECTE_DARK_MATTER_BLOCK", "ダークマターブロック", 64),
                Ingredient.mat(BladeMaterialItem.ASTRAL_MATTER, 32), Ingredient.sf("MONAPROJECTE_KLEIN_STAR_OMEGA", "オメガ・クラインスター", 1),
                Ingredient.mat(BladeMaterialItem.EQUIVALENCE_LAW_CORE, 1))));

        // --- Infinity Endgame Blades (4) ---
        reg(new EvolutionRecipe(BladeType.INF_VOID_EDGE, BladeType.VOID, 20000, 500000, 150, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.ABYSS_GOD_STEEL, 64), Ingredient.mat(BladeMaterialItem.ABYSS_CRYSTAL, 128),
                Ingredient.mat(BladeMaterialItem.COMPRESSED_VOID, 32), Ingredient.mat(BladeMaterialItem.LOST_WORLD_SHARD, 16),
                Ingredient.mat(BladeMaterialItem.DIMENSIONAL_CORE, 8), Ingredient.mat(BladeMaterialItem.ABYSS_KING_HEART, 1),
                Ingredient.soul(SoulItem.CRYSTAL, 64))));
        reg(new EvolutionRecipe(BladeType.INF_SINGULARITY, BladeType.INF_VOID_EDGE, 35000, 1_000_000, 170, 0, 0, null, List.of(
                Ingredient.mat(BladeMaterialItem.SINGULARITY_MATTER, 64), Ingredient.mat(BladeMaterialItem.GRAVITY_CRYSTAL, 128),
                Ingredient.mat(BladeMaterialItem.ABYSS_GOD_STEEL, 128), Ingredient.mat(BladeMaterialItem.COLLAPSED_STAR_SHARD, 32),
                Ingredient.mat(BladeMaterialItem.ARTIFICIAL_BLACK_HOLE, 8), Ingredient.mat(BladeMaterialItem.EVENT_HORIZON_CORE, 1),
                Ingredient.soul(SoulItem.CRYSTAL, 128))));
        reg(new EvolutionRecipe(BladeType.INF_MATRIX, BladeType.INF_SINGULARITY, 50000, 2_000_000, 185, 0, 0, null, List.of(
                Ingredient.blade(BladeType.MECH_OVERDRIVE),
                Ingredient.mat(BladeMaterialItem.INFINITE_COMPUTE_BOARD, 64), Ingredient.mat(BladeMaterialItem.QUANTUM_BOARD, 256),
                Ingredient.mat(BladeMaterialItem.SINGULARITY_MATTER, 128), Ingredient.mat(BladeMaterialItem.ULTRA_CAPACITOR, 32),
                Ingredient.mat(BladeMaterialItem.ARTIFICIAL_BLACK_HOLE, 16), Ingredient.mat(BladeMaterialItem.ZERO_CORE, 8),
                Ingredient.mat(BladeMaterialItem.MATRIX_INTELLIGENCE_CORE, 1), Ingredient.soul(SoulItem.CRYSTAL, 256))));
        reg(new EvolutionRecipe(BladeType.INF_ETERNITY, BladeType.INF_MATRIX, 100_000, 10_000_000, 200, 300, 68_719_476_736L, null, List.of(
                Ingredient.blade(BladeType.PE_KLEIN_OMEGA), Ingredient.blade(BladeType.AETHER),
                Ingredient.mat(BladeMaterialItem.INFINIUM_MATTER, 128), Ingredient.mat(BladeMaterialItem.ASTRAL_MATTER, 256),
                Ingredient.mat(BladeMaterialItem.SINGULARITY_MATTER, 256), Ingredient.mat(BladeMaterialItem.INFINITE_COMPUTE_BOARD, 128),
                Ingredient.mat(BladeMaterialItem.ARTIFICIAL_BLACK_HOLE, 64), Ingredient.mat(BladeMaterialItem.LOST_WORLD_SHARD, 64),
                Ingredient.mat(BladeMaterialItem.LAW_CORE_SPACE, 1), Ingredient.mat(BladeMaterialItem.LAW_CORE_TIME, 1),
                Ingredient.mat(BladeMaterialItem.LAW_CORE_GRAVITY, 1), Ingredient.mat(BladeMaterialItem.LAW_CORE_ENERGY, 1),
                Ingredient.mat(BladeMaterialItem.LAW_CORE_LIFE, 1), Ingredient.mat(BladeMaterialItem.LAW_CORE_VOID, 1),
                Ingredient.mat(BladeMaterialItem.LAW_CORE_CAUSALITY, 1), Ingredient.mat(BladeMaterialItem.LAW_CORE_INFINITY, 1),
                Ingredient.mat(BladeMaterialItem.GENESIS_CORE, 1), Ingredient.soul(SoulItem.CRYSTAL, 512))));
    }

    public EvolutionRecipe recipeOf(BladeType target) {
        return recipes.get(target);
    }

    public List<EvolutionRecipe> evolutionsFrom(BladeType source) {
        List<EvolutionRecipe> out = new ArrayList<>();
        for (EvolutionRecipe r : recipes.values()) {
            if (r.source == source) out.add(r);
        }
        return out;
    }

    public void openEvolutionGui(Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();
        BladeType current = items.type(held);
        if (current == null) {
            player.sendMessage(Component.text("進化させたい抜刀剣をメインハンドに持って実行してください", NamedTextColor.RED));
            return;
        }
        List<EvolutionRecipe> options = evolutionsFrom(current);
        if (options.isEmpty()) {
            player.sendMessage(Component.text(current.displayName() + " は最終段階の刀です！", NamedTextColor.GOLD));
            return;
        }
        Inventory inv = Bukkit.createInventory(null, 27, Component.text(GUI_TITLE, NamedTextColor.DARK_PURPLE));
        int slot = 11;
        for (EvolutionRecipe r : options) {
            ItemStack icon = items.blade(r.target);
            ItemMeta meta = icon.getItemMeta();
            List<Component> lore = new ArrayList<>();
            lore.add(line("進化元: " + r.source.displayName(), NamedTextColor.GRAY));
            int kills = items.get(held, keys.kills());
            int souls = items.get(held, keys.souls());
            int refine = items.get(held, keys.refine());
            lore.add(check("討伐数: " + kills + " / " + r.requiredKills, kills >= r.requiredKills));
            lore.add(check("耀魂: " + souls + " / " + r.requiredSouls, souls >= r.requiredSouls));
            lore.add(check("鍛錬値: +" + refine + " / +" + r.requiredRefine, refine >= r.requiredRefine));
            if (r.requiredLevel > 0) lore.add(check("経験値Lv: " + player.getLevel() + " / " + r.requiredLevel, player.getLevel() >= r.requiredLevel));
            if (r.requiredEmc > 0) lore.add(check("必要EMC: " + r.requiredEmc, emc.balance(player) >= r.requiredEmc));
            if ("LOW_DURABILITY".equals(r.specialNote)) lore.add(check("追加条件: 残り耐久10%以下", isLowDurability(held)));
            if ("NIGHT".equals(r.specialNote)) lore.add(check("追加条件: 夜間（満月の夜）", player.getWorld().getTime() >= 13000 && player.getWorld().getTime() <= 23000));
            if ("DAY".equals(r.specialNote)) lore.add(check("追加条件: 昼間（正午）", player.getWorld().getTime() < 12000));
            lore.add(line("─── 必要素材 ───", NamedTextColor.GOLD));
            for (Ingredient ing : r.ingredients) {
                int have = countIngredient(player, ing, held);
                lore.add(check(ing.label + " ×" + ing.amount + " (所持:" + have + ")", have >= ing.amount));
            }
            lore.add(line("クリックで進化実行（データ100%継承）", NamedTextColor.AQUA));
            meta.lore(lore);
            icon.setItemMeta(meta);
            inv.setItem(slot, icon);
            slot += 2;
        }
        player.openInventory(inv);
    }

    @EventHandler
    public void onGuiClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!Component.text(GUI_TITLE, NamedTextColor.DARK_PURPLE).equals(event.getView().title())) return;
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        BladeType target = items.type(clicked);
        if (target == null) return;
        EvolutionRecipe recipe = recipes.get(target);
        if (recipe == null) return;
        attemptEvolve(player, recipe);
    }

    private void attemptEvolve(Player player, EvolutionRecipe r) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (items.type(held) != r.source) {
            player.sendMessage(Component.text("進化元の刀をメインハンドに持ってください", NamedTextColor.RED));
            return;
        }
        if (items.get(held, keys.kills()) < r.requiredKills
                || items.get(held, keys.souls()) < r.requiredSouls
                || items.get(held, keys.refine()) < r.requiredRefine
                || player.getLevel() < r.requiredLevel) {
            player.sendMessage(Component.text("進化条件（討伐数・耀魂・鍛錬値・Lv）を満たしていません", NamedTextColor.RED));
            return;
        }
        if ("LOW_DURABILITY".equals(r.specialNote) && !isLowDurability(held)) {
            player.sendMessage(Component.text("古鉄への進化には残り耐久値が10%以下である必要があります", NamedTextColor.RED));
            return;
        }
        if ("NIGHT".equals(r.specialNote) && (player.getWorld().getTime() < 13000 || player.getWorld().getTime() > 23000)) {
            player.sendMessage(Component.text("白耀刀《月白》は夜間に鍛造する必要があります", NamedTextColor.RED));
            return;
        }
        if ("DAY".equals(r.specialNote) && player.getWorld().getTime() >= 12000) {
            player.sendMessage(Component.text("天照刀《日輪》は昼間に鍛造する必要があります", NamedTextColor.RED));
            return;
        }
        for (Ingredient ing : r.ingredients) {
            if (countIngredient(player, ing, held) < ing.amount) {
                player.sendMessage(Component.text("素材不足: " + ing.label + " ×" + ing.amount, NamedTextColor.RED));
                return;
            }
        }
        if (r.requiredEmc > 0 && !emc.consume(player, r.requiredEmc, "bladearts:evolve:" + r.target.id())) {
            player.sendMessage(Component.text("EMCが不足しています (必要: " + r.requiredEmc + " EMC)", NamedTextColor.RED));
            return;
        }
        for (Ingredient ing : r.ingredients) consumeIngredient(player, ing, held);

        ItemStack evolved = items.evolveBlade(held, r.target, player.getName());
        player.getInventory().setItemInMainHand(evolved);
        player.closeInventory();
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1.2, 0), 30, 0.7, 0.9, 0.7, 0.08);
        player.getWorld().playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.2f);
        player.sendMessage(Component.text("✦ 抜刀進化完了: " + r.target.displayName() + "（全記録を継承しました）", NamedTextColor.GOLD));

        if (r.target == BladeType.INF_MATRIX) {
            player.sendMessage(Component.text("[MATRIX OS] 全戦闘記録の統合を確認。無限演算機構を承認。個体識別名、マトリクス。起動します。", NamedTextColor.AQUA));
        } else if (r.target == BladeType.INF_ETERNITY) {
            Bukkit.broadcast(Component.text("世界を構成する八つの法則が、一つの刃へと収束した。", NamedTextColor.LIGHT_PURPLE));
            Bukkit.broadcast(Component.text("【神造兵装完成】" + player.getName() + " は、終焉神刀《インフィニティ》を創造した。", NamedTextColor.GOLD));
        }
    }

    /**
     * Elemental & Boss material drops so every custom material and Law Core is obtainable in survival.
     */
    @EventHandler(ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();
        if (killer == null) return;
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        EntityType type = entity.getType();

        // Elemental mob drops
        if (type == EntityType.ZOMBIE || type == EntityType.SKELETON) {
            if (rng.nextDouble() < 0.08) event.getDrops().add(items.material(BladeMaterialItem.GRUDGE_FRAGMENT, 1));
        } else if (type == EntityType.FOX) {
            if (rng.nextDouble() < 0.25) event.getDrops().add(items.material(rng.nextBoolean() ? BladeMaterialItem.WHITE_FOX_TAIL : BladeMaterialItem.BLACK_FOX_TAIL, 1));
        } else if (type == EntityType.BREEZE) {
            if (rng.nextDouble() < 0.30) event.getDrops().add(items.material(BladeMaterialItem.WIND_FEATHER, 1));
            if (rng.nextDouble() < 0.12) event.getDrops().add(items.material(BladeMaterialItem.TEMPEST_CORE, 1));
        } else if (type == EntityType.BLAZE) {
            if (rng.nextDouble() < 0.12) event.getDrops().add(items.material(BladeMaterialItem.INFERNO_CORE, 1));
        } else if (type == EntityType.STRAY) {
            if (rng.nextDouble() < 0.15) event.getDrops().add(items.material(BladeMaterialItem.PERMAFROST_CORE, 1));
        } else if (type == EntityType.ENDERMAN) {
            if (rng.nextDouble() < 0.10) event.getDrops().add(items.material(BladeMaterialItem.VOID_CRYSTAL, 1));
        } else if (type == EntityType.WITHER) {
            event.getDrops().add(items.material(BladeMaterialItem.GREAT_GRUDGE_CRYSTAL, 2));
            event.getDrops().add(items.material(BladeMaterialItem.DIMENSIONAL_CORE, 1));
            event.getDrops().add(items.material(BladeMaterialItem.BLOOD_MOON_HEART, 1));
        } else if (type == EntityType.ENDER_DRAGON) {
            event.getDrops().add(items.material(BladeMaterialItem.DRAGON_SCALE, 2));
            event.getDrops().add(items.material(BladeMaterialItem.YAMATA_CORE, 1));
            event.getDrops().add(items.material(BladeMaterialItem.AMATERASU_CORE, 1));
            event.getDrops().add(items.material(BladeMaterialItem.CELESTIAL_CRYSTAL, 4));
        } else if (type == EntityType.WARDEN) {
            event.getDrops().add(items.material(BladeMaterialItem.ABYSS_KING_HEART, 1));
            event.getDrops().add(items.material(BladeMaterialItem.ABYSS_CRYSTAL, 4));
            event.getDrops().add(items.material(BladeMaterialItem.ZERO_CORE, 1));
            event.getDrops().add(items.material(BladeMaterialItem.EVENT_HORIZON_CORE, 1));
        }

        // Boss-tagged / MythicMob drops for Law Cores & Mythic Cores
        if (isBossTagged(entity)) {
            BladeMaterialItem[] lawCores = {
                    BladeMaterialItem.LAW_CORE_SPACE, BladeMaterialItem.LAW_CORE_TIME,
                    BladeMaterialItem.LAW_CORE_GRAVITY, BladeMaterialItem.LAW_CORE_ENERGY,
                    BladeMaterialItem.LAW_CORE_LIFE, BladeMaterialItem.LAW_CORE_VOID,
                    BladeMaterialItem.LAW_CORE_CAUSALITY, BladeMaterialItem.LAW_CORE_INFINITY,
                    BladeMaterialItem.GENESIS_CORE
            };
            if (rng.nextDouble() < 0.35) {
                event.getDrops().add(items.material(lawCores[rng.nextInt(lawCores.length)], 1));
            }
            if (rng.nextDouble() < 0.45) {
                event.getDrops().add(items.material(BladeMaterialItem.MATRIX_INTELLIGENCE_CORE, 1));
            }
        }
    }

    private boolean isBossTagged(LivingEntity e) {
        for (String tag : e.getScoreboardTags()) {
            String l = tag.toLowerCase(Locale.ROOT);
            if (l.contains("boss") || l.contains("mythicmob")) return true;
        }
        return e.getType() == EntityType.WITHER || e.getType() == EntityType.ENDER_DRAGON || e.getType() == EntityType.WARDEN;
    }

    private boolean isLowDurability(ItemStack stack) {
        if (!(stack.getItemMeta() instanceof Damageable d) || d.getMaxDamage() <= 0) return false;
        double remaining = (double) (d.getMaxDamage() - d.getDamage()) / d.getMaxDamage();
        return remaining <= 0.10;
    }

    private boolean matches(ItemStack stack, Ingredient ing) {
        if (stack == null || stack.getType().isAir()) return false;
        if (ing.custom != null) {
            if (ing.custom.id().equals(items.id(stack))) return true;
            SlimefunItem sf = SlimefunItem.getByItem(stack);
            return sf != null && ing.custom.sfId().equals(sf.getId());
        }
        if (ing.soul != null) return ing.soul.id().equals(items.id(stack));
        if (ing.extraBlade != null) return items.type(stack) == ing.extraBlade;
        if (ing.sfId != null) {
            SlimefunItem sf = SlimefunItem.getByItem(stack);
            return sf != null && ing.sfId.equals(sf.getId());
        }
        return ing.vanilla != null && stack.getType() == ing.vanilla && items.id(stack) == null;
    }

    private int countIngredient(Player player, Ingredient ing, ItemStack held) {
        int total = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack == null || stack == held) continue;
            if (matches(stack, ing)) total += stack.getAmount();
        }
        return total;
    }

    private void consumeIngredient(Player player, Ingredient ing, ItemStack held) {
        int rem = ing.amount;
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int i = 0; i < contents.length && rem > 0; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack == held || !matches(stack, ing)) continue;
            int take = Math.min(rem, stack.getAmount());
            stack.setAmount(stack.getAmount() - take);
            if (stack.getAmount() <= 0) contents[i] = null;
            rem -= take;
        }
        player.getInventory().setStorageContents(contents);
    }

    private static Component line(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }

    private static Component check(String text, boolean ok) {
        return line((ok ? "✔ " : "✘ ") + text, ok ? NamedTextColor.GREEN : NamedTextColor.RED);
    }
}
