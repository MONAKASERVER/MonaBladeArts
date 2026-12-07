package net.monacraft.bladearts.item;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.monacraft.bladearts.BladeKeys;
import net.monacraft.bladearts.MonaBladeArtsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Slimefun-style interactive MonaBladeArts Guidebook GUI & physical Guidebook item.
 * Lets players browse all 32 blades, 78 custom materials, 6 ProudSoul tiers,
 * inspect complete evolution recipes & conditions, and jump directly to the Evolution Forge.
 */
public final class BladeGuideBookService implements Listener {
    public static final String GUIDE_BOOK_ID = "blade_guide_book";
    private static final String TITLE_HOME = "§5✦ §bMonaBladeArts ガイドブック §5✦";
    private static final String TITLE_CAT_PREFIX = "§5✦ §6ガイド: ";
    private static final String TITLE_BLADE_PREFIX = "§5✦ §bレシピ: ";
    private static final String TITLE_MACHINE_PREFIX = "§5✦ §e加工レシピ: ";

    private enum PageKind {
        CORE_BLADES("通常刀・妖刀 (18振り)"),
        MECH_BLADES("機械刀・SFアドオン (6振り)"),
        PE_BLADES("錬金刀・MonaProjectE (4振り)"),
        INF_BLADES("無限刀・Infinity (4振り)"),
        MAT_METALS("鍛造金属・合金 (17種)"),
        MAT_CORES("属性結晶・心核 (25種)"),
        MAT_MECH("機械刀パーツ (14種)"),
        MAT_COSMIC("法則核・宇宙素材 (22種)"),
        SOULS("耀魂素材 (6種)"),
        MACHINES("抜刀鍛造機械・加工レシピ (4機種)");

        final String title;
        PageKind(String title) { this.title = title; }
    }

    private final MonaBladeArtsPlugin plugin;
    private final BladeItemFactory items;
    private final BladeKeys keys;
    private final BladeEvolutionService evolution;
    private final Map<UUID, PageKind> lastCategory = new HashMap<>();

    public BladeGuideBookService(
            MonaBladeArtsPlugin plugin,
            BladeItemFactory items,
            BladeKeys keys,
            BladeEvolutionService evolution
    ) {
        this.plugin = plugin;
        this.items = items;
        this.keys = keys;
        this.evolution = evolution;
    }

    public ItemStack createGuideBook() {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();
        meta.displayName(Component.text("MonaBladeArts 抜刀剣ガイドブック", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                line("右クリックで全32振りの抜刀剣と", NamedTextColor.GRAY),
                line("78種の鍛造素材・進化レシピを閲覧できます", NamedTextColor.GRAY),
                line("コマンド: /bladearts guide / /ba book", NamedTextColor.YELLOW)));
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(keys.id(), PersistentDataType.STRING, GUIDE_BOOK_ID);
        book.setItemMeta(meta);
        return book;
    }

    public boolean isGuideBook(ItemStack stack) {
        return GUIDE_BOOK_ID.equals(items.id(stack));
    }

    public void openHome(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text(TITLE_HOME));
        fillBorder(inv);

        inv.setItem(10, menuIcon(items.blade(BladeType.NAMELESS), "通常刀・妖刀 (18振り)", NamedTextColor.AQUA,
                "木刀《素振り》〜蒼穹刀《天叢雲》までの進化ツリー"));
        inv.setItem(12, menuIcon(items.blade(BladeType.MECH_OVERDRIVE), "機械刀・SFアドオン (6振り)", NamedTextColor.GOLD,
                "Slimefun 電力(J)・熱量・Overdrive 対応の機械抜刀剣"));
        inv.setItem(14, menuIcon(items.blade(BladeType.PE_KLEIN_OMEGA), "錬金刀・MonaProjectE (4振り)", NamedTextColor.RED,
                "EMC 消費＆可変出力対応の ProjectE 錬金抜刀剣"));
        inv.setItem(16, menuIcon(items.blade(BladeType.INF_ETERNITY), "無限刀・Infinity (4振り)", NamedTextColor.LIGHT_PURPLE,
                "攻撃力40〜53・八大法則＆固有機構搭載の最上位兵装"));

        inv.setItem(28, menuIcon(items.material(BladeMaterialItem.HIHIIROKANE, 1), "鍛造金属・合金 (17種)", NamedTextColor.GOLD,
                "Slimefun 強化作業台で鍛造する特殊金属・神鋼"));
        inv.setItem(30, menuIcon(items.material(BladeMaterialItem.SAKURA_CORE, 1), "属性結晶・心核 (25種)", NamedTextColor.AQUA,
                "属性Mob・ボス討伐で獲得する結晶・心核"));
        inv.setItem(32, menuIcon(items.material(BladeMaterialItem.QUANTUM_BOARD, 1), "機械刀パーツ (14種)", NamedTextColor.YELLOW,
                "発振器・コイル・量子基板・蓄電池などの機械部品"));
        inv.setItem(34, menuIcon(items.material(BladeMaterialItem.LAW_CORE_INFINITY, 1), "法則核・宇宙素材 (22種)", NamedTextColor.LIGHT_PURPLE,
                "八大法則核・原初核・人工ブラックホール等の神造素材"));

        inv.setItem(39, menuIcon(items.soul(SoulItem.CRYSTAL, 1), "耀魂素材 (6種)", NamedTextColor.LIGHT_PURPLE,
                "金床での鍛錬（最大+250）＆破損修復に使用"));
        inv.setItem(41, menuIcon(new ItemStack(Material.BLAST_FURNACE), "抜刀鍛造機械・加工レシピ (4機種)", NamedTextColor.GOLD,
                "合金精錬炉・耀魂濃縮機・精密組立機・特異点生成機の全40レシピ"));
        inv.setItem(48, menuIcon(new ItemStack(Material.ANVIL), "抜刀進化・神造鍛冶台を開く", NamedTextColor.GREEN,
                "手に持っている刀を進化させます (/ba evolve)"));
        inv.setItem(50, menuIcon(new ItemStack(Material.BOOK), "基本操作・コンボ一覧", NamedTextColor.YELLOW,
                "左:4段連撃 / 右:幻影剣 / Shift+右:SA / F:スパイラル / /ba mode:モード切替"));

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.8f, 1.15f);
    }

    private void openCategory(Player player, PageKind kind) {
        lastCategory.put(player.getUniqueId(), kind);
        Inventory inv = Bukkit.createInventory(null, 54, Component.text(TITLE_CAT_PREFIX + kind.title));
        fillTopBottom(inv);

        inv.setItem(4, menuIcon(new ItemStack(Material.ARROW), "↩ カテゴリ一覧へ戻る", NamedTextColor.YELLOW, "メインメニューへ戻ります"));

        int slot = 9;
        switch (kind) {
            case CORE_BLADES -> {
                for (BladeType b : BladeType.values()) {
                    if (b.category() == BladeType.Category.CORE && slot < 45) inv.setItem(slot++, bladeSummaryIcon(b));
                }
            }
            case MECH_BLADES -> {
                for (BladeType b : BladeType.values()) {
                    if (b.category() == BladeType.Category.SLIMEFUN_MECH && slot < 45) inv.setItem(slot++, bladeSummaryIcon(b));
                }
            }
            case PE_BLADES -> {
                for (BladeType b : BladeType.values()) {
                    if (b.category() == BladeType.Category.MONA_PROJECTE && slot < 45) inv.setItem(slot++, bladeSummaryIcon(b));
                }
            }
            case INF_BLADES -> {
                for (BladeType b : BladeType.values()) {
                    if (b.category() == BladeType.Category.INFINITY_EXPANSION && slot < 45) inv.setItem(slot++, bladeSummaryIcon(b));
                }
            }
            case MAT_METALS -> {
                for (BladeMaterialItem m : BladeMaterialItem.values()) {
                    if (m.group() == BladeMaterialItem.Group.METAL && slot < 45) inv.setItem(slot++, materialInfoIcon(m));
                }
            }
            case MAT_CORES -> {
                for (BladeMaterialItem m : BladeMaterialItem.values()) {
                    if (m.group() == BladeMaterialItem.Group.CORE && slot < 45) inv.setItem(slot++, materialInfoIcon(m));
                }
            }
            case MAT_MECH -> {
                for (BladeMaterialItem m : BladeMaterialItem.values()) {
                    if (m.group() == BladeMaterialItem.Group.MECH && slot < 45) inv.setItem(slot++, materialInfoIcon(m));
                }
            }
            case MAT_COSMIC -> {
                for (BladeMaterialItem m : BladeMaterialItem.values()) {
                    if ((m.group() == BladeMaterialItem.Group.COSMIC || m.group() == BladeMaterialItem.Group.LAW_CORE) && slot < 45) {
                        inv.setItem(slot++, materialInfoIcon(m));
                    }
                }
            }
            case SOULS -> {
                for (SoulItem s : SoulItem.values()) {
                    if (slot < 45) inv.setItem(slot++, soulInfoIcon(s));
                }
            }
            case MACHINES -> {
                inv.setItem(19, multiLineIcon(new ItemStack(Material.BLAST_FURNACE), "抜刀合金精錬炉 (64 J/t)", NamedTextColor.GOLD,
                        List.of("特殊鋼・チタン・超硬合金・ヒヒイロカネ等の電動精錬", "収録加工レシピ: 13件", "▶ クリックで加工レシピ一覧を表示")));
                inv.setItem(21, multiLineIcon(new ItemStack(Material.BREWING_STAND), "耀魂濃縮精製機 (96 J/t)", NamedTextColor.LIGHT_PURPLE,
                        List.of("耀魂を6→1の25%高効率で自動濃縮＋属性結晶精製", "収録加工レシピ: 11件", "▶ クリックで加工レシピ一覧を表示")));
                inv.setItem(23, multiLineIcon(new ItemStack(Material.SMITHING_TABLE), "精密機械刀組立機 (192 J/t)", NamedTextColor.AQUA,
                        List.of("発振器・コイル・量子基板・蓄電池などの機械パーツ組立", "収録加工レシピ: 8件", "▶ クリックで加工レシピ一覧を表示")));
                inv.setItem(25, multiLineIcon(new ItemStack(Material.RESPAWN_ANCHOR), "超圧縮特異点生成機 (512 J/t)", NamedTextColor.DARK_PURPLE,
                        List.of("虚無神鋼・特異点物質・人工ブラックホール・無限物質を生成", "収録加工レシピ: 8件", "▶ クリックで加工レシピ一覧を表示")));
            }
        }
        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.8f, 1.25f);
    }

    private void openMachineRecipes(Player player, int machineIdx) {
        String name = switch (machineIdx) {
            case 0 -> "抜刀合金精錬炉 (64 J/t)";
            case 1 -> "耀魂濃縮精製機 (96 J/t)";
            case 2 -> "精密機械刀組立機 (192 J/t)";
            default -> "超圧縮特異点生成機 (512 J/t)";
        };
        Inventory inv = Bukkit.createInventory(null, 54, Component.text(TITLE_MACHINE_PREFIX + name));
        fillTopBottom(inv);
        inv.setItem(4, menuIcon(new ItemStack(Material.ARROW), "↩ 機械一覧へ戻る", NamedTextColor.YELLOW, "抜刀鍛造機械一覧へ戻ります"));

        int slot = 9;
        switch (machineIdx) {
            case 0 -> {
                inv.setItem(slot++, procIcon(BladeMaterialItem.RUSTED_STEEL, 6, "鋼鉄インゴット×2 + 怨念の欠片×1"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.SAKURA_STEEL, 6, "鋼鉄インゴット×2 + 桜の苗木×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.MOONLIGHT_SILVER, 6, "銀インゴット×2 + ファントムの皮膜×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.OBSIDIAN_STEEL, 8, "鋼鉄インゴット×2 + 黒曜石×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.ICE_STEEL, 8, "鋼鉄インゴット×2 + 青氷×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.GALE_STEEL, 8, "鋼鉄インゴット×2 + ブリーズロッド×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.THUNDER_STEEL, 8, "鋼鉄インゴット×2 + 避雷針×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.INFERNO_STEEL, 8, "鋼鉄インゴット×2 + ブレイズロッド×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.TITANIUM_ALLOY, 10, "鋼鉄インゴット×2 + 強化合金インゴット×1"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.CARBIDE_ALLOY, 12, "チタン合金×2 + 硬化金属インゴット×1"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.HIHIIROKANE, 14, "金ブロック×1 + 太陽の結晶×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.VOID_STEEL, 14, "呪血鋼×2 + 虚空結晶×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.CELESTIAL_STEEL, 16, "ヒヒイロカネ×2 + 天界結晶×2"));
            }
            case 1 -> {
                inv.setItem(slot++, procSoulIcon(SoulItem.FRAGMENT, 6, "アメジストの欠片×4 + 石炭×4"));
                inv.setItem(slot++, procSoulIcon(SoulItem.SOUL, 8, "小さな耀魂×6 (25%高効率)"));
                inv.setItem(slot++, procSoulIcon(SoulItem.INGOT, 10, "耀魂×6 (25%高効率)"));
                inv.setItem(slot++, procSoulIcon(SoulItem.CRYSTAL, 12, "耀魂インゴット×6 (25%高効率)"));
                inv.setItem(slot++, procSoulIcon(SoulItem.SPHERE, 14, "耀魂結晶×6 (25%高効率)"));
                inv.setItem(slot++, procSoulIcon(SoulItem.TRAPEZOHEDRON, 18, "耀魂宝珠×6 (25%高効率)"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.RUBY_GEM, 6, "レッドストーンブロック×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.CHARGED_PARTICLE_CRYSTAL, 8, "プリズマリンクリスタル×4 + レッドストーン×4"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.SPACETIME_CRYSTAL, 10, "アメジストの塊×2 + エンダーパール×4"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.SOLAR_CRYSTAL, 8, "グロウストーン×4 + 金インゴット×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.VOID_CRYSTAL, 10, "アメジストの欠片×4 + 黒曜石×2"));
            }
            case 2 -> {
                inv.setItem(slot++, procIcon(BladeMaterialItem.VIBRO_OSCILLATOR, 8, "銅インゴット×4 + アメジストの欠片×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.THERMAL_EMITTER, 10, "超硬合金×2 + ヒーティングコイル×1"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.PARTICLE_ACCELERATOR_UNIT, 12, "電磁石×2 + 荷電粒子結晶×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.SUPERCONDUCTOR_COIL, 12, "銀インゴット×4 + 永久氷核×1"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.HIGH_DENSITY_BATTERY, 10, "銅インゴット×4 + バッテリー×2"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.QUANTUM_BOARD, 16, "アンドロイドメモリコア×1 + 次元の心核×1"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.INFINITE_COMPUTE_BOARD, 20, "量子演算基板×2 + パワークリスタル×1"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.ULTRA_CAPACITOR, 18, "高密度蓄電池×2 + カーボナード×1"));
            }
            default -> {
                inv.setItem(slot++, procIcon(BladeMaterialItem.ABYSS_GOD_STEEL, 16, "虚空鋼×4 + 深淵結晶×4"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.COMPRESSED_VOID, 14, "虚空結晶×8 + 黒曜石×8"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.GRAVITY_CRYSTAL, 14, "エンダーパール×8 + 黒曜石×8"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.SINGULARITY_MATTER, 20, "虚無神鋼×4 + 超圧縮重力結晶×4"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.ARTIFICIAL_BLACK_HOLE, 24, "圧縮虚空物質×4 + 超圧縮重力結晶×4"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.STAR_CRYSTAL, 16, "プリズマリンクリスタル×8 + ネザースター×1"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.ASTRAL_MATTER, 20, "ブリスタリングインゴットIII×4 + 星辰結晶×4"));
                inv.setItem(slot++, procIcon(BladeMaterialItem.INFINIUM_MATTER, 30, "特異点物質×4 + 星辰物質×4"));
            }
        }
        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.8f, 1.35f);
    }

    private ItemStack procIcon(BladeMaterialItem out, int sec, String inputText) {
        ItemStack icon = items.material(out, 1);
        ItemMeta meta = icon.getItemMeta();
        meta.lore(List.of(
                line("入力: " + inputText, NamedTextColor.YELLOW),
                line("加工時間: " + sec + "秒  /  出力: 1個", NamedTextColor.AQUA)));
        icon.setItemMeta(meta);
        return icon;
    }

    private ItemStack procSoulIcon(SoulItem out, int sec, String inputText) {
        ItemStack icon = items.soul(out, 1);
        ItemMeta meta = icon.getItemMeta();
        meta.lore(List.of(
                line("入力: " + inputText, NamedTextColor.YELLOW),
                line("加工時間: " + sec + "秒  /  出力: 1個", NamedTextColor.LIGHT_PURPLE)));
        icon.setItemMeta(meta);
        return icon;
    }

    private void openBladeDetail(Player player, BladeType blade) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text(TITLE_BLADE_PREFIX + blade.displayName()));
        fillTopBottom(inv);

        inv.setItem(4, items.blade(blade));
        inv.setItem(45, menuIcon(new ItemStack(Material.ARROW), "↩ 一覧へ戻る", NamedTextColor.YELLOW, "前のカテゴリへ戻ります"));
        inv.setItem(49, menuIcon(new ItemStack(Material.ANVIL), "⚔ 抜刀進化鍛冶台を開く", NamedTextColor.GREEN,
                "進化元の刀を手に持っていればそのまま進化できます"));

        BladeEvolutionService.EvolutionRecipe r = evolution.recipeOf(blade);
        if (r == null) {
            // Tier 0 starter blade (木刀《素振り》)
            inv.setItem(22, menuIcon(new ItemStack(Material.CRAFTING_TABLE), "通常の作業台で製作可能", NamedTextColor.GREEN,
                    "オークの木材 ×2 + 棒 ×1（進化条件なし・すべての起点）"));
        } else {
            // Source blade + Conditions
            ItemStack srcIcon = items.blade(r.source());
            ItemMeta sm = srcIcon.getItemMeta();
            List<Component> sl = new ArrayList<>();
            sl.add(line("【進化元の刀】メインハンドに所持", NamedTextColor.GOLD));
            sl.add(line("クリックでこの刀のレシピを見る", NamedTextColor.AQUA));
            sm.lore(sl);
            srcIcon.setItemMeta(sm);
            inv.setItem(10, srcIcon);

            List<String> conds = new ArrayList<>();
            conds.add("必要討伐数: " + r.requiredKills());
            conds.add("必要耀魂: " + r.requiredSouls());
            conds.add("必要鍛錬値: +" + r.requiredRefine());
            if (r.requiredLevel() > 0) conds.add("必要経験値Lv: " + r.requiredLevel());
            if (r.requiredEmc() > 0) conds.add("錬成消費EMC: " + r.requiredEmc() + " EMC");
            if ("LOW_DURABILITY".equals(r.specialNote())) conds.add("特殊条件: 残り耐久10%以下");
            if ("NIGHT".equals(r.specialNote())) conds.add("特殊条件: 夜間（満月の夜）に鍛造");
            if ("DAY".equals(r.specialNote())) conds.add("特殊条件: 昼間（正午）に鍛造");
            inv.setItem(19, multiLineIcon(new ItemStack(Material.WRITABLE_BOOK), "進化条件・ステータス要件", NamedTextColor.GOLD, conds));

            // All required ingredients (slots 12..16, 21..25, 30..34, 39..43 -> up to 20 ingredients!)
            int[] gridSlots = {12, 13, 14, 15, 16, 21, 22, 23, 24, 25, 30, 31, 32, 33, 34, 39, 40, 41, 42, 43};
            for (int i = 0; i < r.ingredients().size() && i < gridSlots.length; i++) {
                inv.setItem(gridSlots[i], ingredientIcon(r.ingredients().get(i)));
            }
        }

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.8f, 1.3f);
    }

    @EventHandler
    public void onRightClickBook(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !event.getAction().isRightClick()) return;
        if (!isGuideBook(event.getPlayer().getInventory().getItemInMainHand())) return;
        event.setCancelled(true);
        openHome(event.getPlayer());
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(event.getView().title());
        if (!title.startsWith("✦")) return;
        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir() || clicked.getType() == Material.GRAY_STAINED_GLASS_PANE) return;
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= 54) return;

        if (title.contains("ガイドブック")) {
            switch (slot) {
                case 10 -> openCategory(player, PageKind.CORE_BLADES);
                case 12 -> openCategory(player, PageKind.MECH_BLADES);
                case 14 -> openCategory(player, PageKind.PE_BLADES);
                case 16 -> openCategory(player, PageKind.INF_BLADES);
                case 28 -> openCategory(player, PageKind.MAT_METALS);
                case 30 -> openCategory(player, PageKind.MAT_CORES);
                case 32 -> openCategory(player, PageKind.MAT_MECH);
                case 34 -> openCategory(player, PageKind.MAT_COSMIC);
                case 39 -> openCategory(player, PageKind.SOULS);
                case 41 -> openCategory(player, PageKind.MACHINES);
                case 48 -> evolution.openEvolutionGui(player);
                case 50 -> {
                    player.closeInventory();
                    player.performCommand("bladearts guide");
                }
                default -> {}
            }
            return;
        }

        if (title.contains("ガイド:")) {
            if (slot == 4) { openHome(player); return; }
            if (title.contains("抜刀鍛造機械")) {
                switch (slot) {
                    case 19 -> openMachineRecipes(player, 0);
                    case 21 -> openMachineRecipes(player, 1);
                    case 23 -> openMachineRecipes(player, 2);
                    case 25 -> openMachineRecipes(player, 3);
                    default -> {}
                }
                return;
            }
            BladeType blade = items.type(clicked);
            if (blade != null) openBladeDetail(player, blade);
            return;
        }

        if (title.contains("加工レシピ:")) {
            if (slot == 4) openCategory(player, PageKind.MACHINES);
            return;
        }

        if (title.contains("レシピ:")) {
            if (slot == 45) {
                openCategory(player, lastCategory.getOrDefault(player.getUniqueId(), PageKind.CORE_BLADES));
                return;
            }
            if (slot == 49) {
                evolution.openEvolutionGui(player);
                return;
            }
            BladeType blade = items.type(clicked);
            if (blade != null && slot != 4) {
                openBladeDetail(player, blade);
            }
        }
    }

    private ItemStack bladeSummaryIcon(BladeType b) {
        ItemStack icon = items.blade(b);
        ItemMeta meta = icon.getItemMeta();
        List<Component> lore = new ArrayList<>(meta.lore() == null ? List.of() : meta.lore());
        lore.add(line("▶ クリックで進化レシピ・詳細を表示", NamedTextColor.YELLOW));
        meta.lore(lore);
        icon.setItemMeta(meta);
        return icon;
    }

    private ItemStack materialInfoIcon(BladeMaterialItem m) {
        ItemStack icon = items.material(m, 1);
        ItemMeta meta = icon.getItemMeta();
        List<Component> lore = new ArrayList<>();
        String how = switch (m.group()) {
            case METAL -> "入手: Slimefun 強化作業台（ガイド「鍛造金属・合金」参照）";
            case MECH -> "入手: Slimefun 強化作業台 / 上位ボスドロップ";
            case CORE -> "入手: 属性Mob・ウィザー・ドラゴン・ウォーデン等からドロップ";
            case COSMIC -> "入手: 高難度ボス・ウォーデン・エンドコンテンツからドロップ";
            case LAW_CORE -> "入手: 最高難度ボス限定ドロップ（クラフト・EMC変換不可）";
        };
        lore.add(line(how, NamedTextColor.AQUA));
        lore.add(line("ID: " + m.id(), NamedTextColor.DARK_GRAY));
        meta.lore(lore);
        icon.setItemMeta(meta);
        return icon;
    }

    private ItemStack soulInfoIcon(SoulItem s) {
        ItemStack icon = items.soul(s, 1);
        ItemMeta meta = icon.getItemMeta();
        String cap = switch (s) {
            case FRAGMENT -> "金床鍛錬上限: +10 (耐久25%修復) / Mob討伐ドロップ";
            case SOUL -> "金床鍛錬上限: +50 (耐久40%修復) / 小さな耀魂×8+アメジスト";
            case INGOT -> "金床鍛錬上限: +100 (耐久65%修復) / 耀魂×8+アメジスト";
            case CRYSTAL -> "金床鍛錬上限: +200 (耐久100%修復) / インゴット×8+アメジスト";
            case SPHERE -> "金床鍛錬上限: +150 (耐久85%修復) / 結晶×8+アメジスト";
            case TRAPEZOHEDRON -> "金床鍛錬上限: +250 (+2鍛錬・全修復) / 宝珠×8+アメジスト";
        };
        meta.lore(List.of(line(cap, NamedTextColor.LIGHT_PURPLE)));
        icon.setItemMeta(meta);
        return icon;
    }

    private ItemStack ingredientIcon(BladeEvolutionService.Ingredient ing) {
        ItemStack base;
        if (ing.custom() != null) base = items.material(ing.custom(), 1);
        else if (ing.soul() != null) base = items.soul(ing.soul(), 1);
        else if (ing.extraBlade() != null) base = items.blade(ing.extraBlade());
        else if (ing.sfId() != null) {
            SlimefunItem sf = SlimefunItem.getById(ing.sfId());
            base = sf != null ? sf.getItem().clone() : new ItemStack(Material.NETHER_STAR);
        } else {
            base = new ItemStack(ing.vanilla() != null ? ing.vanilla() : Material.BARRIER);
        }
        base.setAmount(Math.max(1, Math.min(64, ing.amount())));
        ItemMeta meta = base.getItemMeta();
        if (ing.extraBlade() == null) {
            meta.displayName(Component.text(ing.label() + " ×" + ing.amount(), NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false));
        }
        List<Component> lore = new ArrayList<>();
        lore.add(line("必要数: " + ing.amount() + " 個", NamedTextColor.YELLOW));
        if (ing.extraBlade() != null) lore.add(line("クリックでこの刀のレシピを見る", NamedTextColor.AQUA));
        meta.lore(lore);
        base.setItemMeta(meta);
        return base;
    }

    private void fillBorder(Inventory inv) {
        ItemStack pane = pane();
        for (int i = 0; i < 54; i++) {
            int r = i / 9, c = i % 9;
            if (r == 0 || r == 5 || c == 0 || c == 8) inv.setItem(i, pane);
        }
    }

    private void fillTopBottom(Inventory inv) {
        ItemStack pane = pane();
        for (int i = 0; i < 9; i++) { inv.setItem(i, pane); inv.setItem(45 + i, pane); }
    }

    private ItemStack pane() {
        ItemStack p = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta m = p.getItemMeta();
        m.displayName(Component.text(" "));
        p.setItemMeta(m);
        return p;
    }

    private ItemStack menuIcon(ItemStack base, String name, NamedTextColor color, String desc) {
        ItemMeta m = base.getItemMeta();
        m.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        m.lore(List.of(line(desc, NamedTextColor.GRAY)));
        base.setItemMeta(m);
        return base;
    }

    private ItemStack multiLineIcon(ItemStack base, String name, NamedTextColor color, List<String> lines) {
        ItemMeta m = base.getItemMeta();
        m.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        m.lore(lines.stream().map(s -> line(s, NamedTextColor.YELLOW)).toList());
        base.setItemMeta(m);
        return base;
    }

    private static Component line(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
