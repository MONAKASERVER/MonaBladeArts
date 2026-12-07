package net.monacraft.bladearts.item;

import org.bukkit.Color;
import org.bukkit.Material;

public enum BladeType {
    // --- 18 Core Blades ---
    WOOD("wood", "木刀《素振り》", Material.WOODEN_SWORD, 4.5, 160, 0,
            "monabladearts:blade_wood", "素振り一閃", 0xD2A670, 0xF2DEC0, ArtStyle.CLASSIC, Category.CORE),
    BAMBOO("bamboo", "竹光《青嵐》", Material.WOODEN_SWORD, 5.5, 220, 0,
            "monabladearts:blade_bamboo", "青嵐一閃", 0x9AE068, 0xE6F7B0, ArtStyle.CLASSIC, Category.CORE),
    SILVER_BAMBOO("silver_bamboo", "銀竹《白露》", Material.IRON_SWORD, 6.5, 340, 5,
            "monabladearts:blade_silver_bamboo", "白露払い", 0xB8ECD8, 0xF0FFF8, ArtStyle.GALE, Category.CORE),
    NAMELESS("nameless", "無銘刀《黎明》", Material.IRON_SWORD, 7.0, 480, 0,
            "monabladearts:blade_nameless", "黎明抜刀", 0xE8EEF8, 0xE09C58, ArtStyle.CLASSIC, Category.CORE),
    RUSTED("rusted", "錆刀《古鉄》", Material.IRON_SWORD, 7.5, 520, 10,
            "monabladearts:blade_rusted", "古鉄怨斬", 0xB87A56, 0xE8C4A0, ArtStyle.CLASSIC, Category.CORE),
    SAKURA("sakura", "桜花刀《薄紅》", Material.IRON_SWORD, 8.5, 820, 15,
            "monabladearts:blade_sakura", "桜花乱舞", 0xFF9AC4, 0xFFE6F2, ArtStyle.SAKURA, Category.CORE),
    RUBY("ruby", "紅玉刀《柘榴》", Material.IRON_SWORD, 8.8, 880, 20,
            "monabladearts:blade_ruby", "紅玉閃光", 0xF44C72, 0xFFD0DC, ArtStyle.FLAME, Category.CORE),
    WHITE("white", "白耀刀《月白》", Material.DIAMOND_SWORD, 9.0, 960, 25,
            "monabladearts:blade_white", "月白居合", 0xD8F2FF, 0xFFFFFF, ArtStyle.LUNAR, Category.CORE),
    KITSUNE_WHITE("kitsune_white", "白狐刀《稲荷》", Material.DIAMOND_SWORD, 9.8, 1180, 35,
            "monabladearts:blade_kitsune_white", "稲荷狐火", 0xFF7A52, 0xFFF2D6, ArtStyle.FLAME, Category.CORE),
    KITSUNE_BLACK("kitsune_black", "黒狐刀《夜叉》", Material.DIAMOND_SWORD, 10.2, 1220, 40,
            "monabladearts:blade_kitsune_black", "夜叉蒼炎", 0x5C8CFF, 0xD4E6FF, ArtStyle.VOID, Category.CORE),
    FROST("frost", "氷華刀《銀雪》", Material.DIAMOND_SWORD, 10.5, 1280, 45,
            "monabladearts:blade_frost", "銀雪氷結陣", 0x7CE0FF, 0xE8FCFF, ArtStyle.FROST, Category.CORE),
    GALE("gale", "翠嵐刀《風哭》", Material.DIAMOND_SWORD, 10.0, 1320, 55,
            "monabladearts:blade_gale", "翠嵐竜巻", 0x4CE8B8, 0xD4FFF2, ArtStyle.GALE, Category.CORE),
    THUNDER("thunder", "雷切《紫電》", Material.DIAMOND_SWORD, 11.5, 1420, 65,
            "monabladearts:blade_thunder", "紫電一閃", 0xF8E048, 0x8E98FF, ArtStyle.THUNDER, Category.CORE),
    CRIMSON("crimson", "緋焔刀《赫灼》", Material.NETHERITE_SWORD, 11.0, 1550, 75,
            "monabladearts:blade_crimson", "紅蓮業火", 0xF04422, 0xFFC848, ArtStyle.FLAME, Category.CORE),
    UMBRA("umbra", "妖刀《村雨》", Material.NETHERITE_SWORD, 12.0, 1680, 95,
            "monabladearts:blade_umbra", "村雨血月", 0xD81E40, 0x48224A, ArtStyle.BLOOD, Category.CORE),
    SOLAR("solar", "天照刀《日輪》", Material.NETHERITE_SWORD, 12.5, 1850, 120,
            "monabladearts:blade_solar", "日輪天照", 0xFFD24A, 0xFFF8D6, ArtStyle.SOLAR, Category.CORE),
    VOID("void", "虚天刀《星蝕》", Material.NETHERITE_SWORD, 13.0, 2100, 150,
            "monabladearts:blade_void", "星蝕次元斬", 0xA84EFF, 0xF0C8FF, ArtStyle.VOID, Category.CORE),
    AETHER("aether", "蒼穹刀《天叢雲》", Material.NETHERITE_SWORD, 14.0, 2400, 200,
            "monabladearts:blade_aether", "天叢雲・蒼穹裁き", 0x62E6FF, 0xFFF2AA, ArtStyle.AETHER, Category.CORE),

    // --- 6 Slimefun Mechanical / Tech Addon Blades ---
    MECH_VIBRO("mech_vibro", "高周波刀《震電》", Material.IRON_SWORD, 10.2, 1400, 30,
            "monabladearts:blade_mech_vibro", "高周波破砕", 0x56D2FF, 0xE6F8FF, ArtStyle.MECH_VIBRO, Category.SLIMEFUN_MECH),
    MECH_THERMAL("mech_thermal", "熱線刀《溶断》", Material.DIAMOND_SWORD, 11.8, 1650, 60,
            "monabladearts:blade_mech_thermal", "プラズマ溶断波", 0xFF6A14, 0xFFF096, ArtStyle.MECH_THERMAL, Category.SLIMEFUN_MECH),
    MECH_PLASMA("mech_plasma", "荷電粒子刀《蒼電》", Material.DIAMOND_SWORD, 12.6, 1850, 85,
            "monabladearts:blade_mech_plasma", "アーク放電連斬", 0x22C8FF, 0xD8FAFF, ArtStyle.MECH_PLASMA, Category.SLIMEFUN_MECH),
    MECH_RAIL("mech_rail", "電磁加速刀《轟雷》", Material.NETHERITE_SWORD, 13.4, 2100, 115,
            "monabladearts:blade_mech_rail", "超電磁レール斬", 0x5E8EFF, 0xE0EEFF, ArtStyle.MECH_RAIL, Category.SLIMEFUN_MECH),
    MECH_CHRONO("mech_chrono", "量子演算刀《時空》", Material.NETHERITE_SWORD, 14.2, 2350, 160,
            "monabladearts:blade_mech_chrono", "量子時間凍結斬", 0x2AE8B0, 0xD8FFF4, ArtStyle.MECH_CHRONO, Category.SLIMEFUN_MECH),
    MECH_OVERDRIVE("mech_overdrive", "機関神刀《零式》", Material.NETHERITE_SWORD, 15.0, 2800, 220,
            "monabladearts:blade_mech_overdrive", "零式・超臨界オーバードライブ", 0xFF4CA8, 0x8EF8FF, ArtStyle.MECH_OVERDRIVE, Category.SLIMEFUN_MECH),

    // --- 4 MonaProjectE Alchemy / EMC Addon Blades (16.5 - 36.0 ATK) ---
    PE_ALCHEMICAL("pe_alchemical", "賢者刀《アルケミア》", Material.NETHERITE_SWORD, 16.5, 2600, 100,
            "monabladearts:blade_pe_alchemical", "等価交換・賢者一閃", 0xFFC648, 0xE82636, ArtStyle.PE_ALCHEMICAL, Category.MONA_PROJECTE),
    PE_DARK_MATTER("pe_dark_matter", "暗黒物質刀《ダークマター》", Material.NETHERITE_SWORD, 22.0, 3400, 180,
            "monabladearts:blade_pe_dark_matter", "暗黒物質崩壊", 0x7A44BA, 0xD4B2FF, ArtStyle.PE_DARK_MATTER, Category.MONA_PROJECTE),
    PE_RED_MATTER("pe_red_matter", "紅蓮物質刀《レッドカタール》", Material.NETHERITE_SWORD, 29.0, 4600, 280,
            "monabladearts:blade_pe_red_matter", "紅蓮錬成・カタール乱舞", 0xFF3A44, 0xFFCECE, ArtStyle.PE_RED_MATTER, Category.MONA_PROJECTE),
    PE_KLEIN_OMEGA("pe_klein_omega", "星辰錬金刀《クラインΩ》", Material.NETHERITE_SWORD, 36.0, 6400, 450,
            "monabladearts:blade_pe_klein_omega", "EMC超臨界・等価終焉", 0x54DAFF, 0xFF5C80, ArtStyle.PE_KLEIN_OMEGA, Category.MONA_PROJECTE),

    // --- 4 InfinityExpansion Endgame Addon Blades (40.0 - 53.0 ATK) ---
    INF_VOID_EDGE("inf_void_edge", "虚無刀《深淵》", Material.NETHERITE_SWORD, 40.0, 4500, 300,
            "monabladearts:blade_inf_void_edge", "深淵虚無斬", 0xE026A8, 0xFFC6F6, ArtStyle.INF_VOID, Category.INFINITY_EXPANSION),
    INF_SINGULARITY("inf_singularity", "特異点刀《事象地平》", Material.NETHERITE_SWORD, 44.0, 5200, 400,
            "monabladearts:blade_inf_singularity", "事象地平崩壊", 0xFFCE58, 0xA24AFF, ArtStyle.INF_SINGULARITY, Category.INFINITY_EXPANSION),
    INF_MATRIX("inf_matrix", "無限機構刀《マトリクス》", Material.NETHERITE_SWORD, 48.5, 6000, 550,
            "monabladearts:blade_inf_matrix", "無限演算・次元殲滅", 0x76FCFF, 0xFFE886, ArtStyle.INF_MATRIX, Category.INFINITY_EXPANSION),
    INF_ETERNITY("inf_eternity", "終焉神刀《インフィニティ》", Material.NETHERITE_SWORD, 53.0, 8000, 800,
            "monabladearts:blade_inf_eternity", "インフィニティ・終焉裁断", 0xFFE892, 0x92EAFF, ArtStyle.INF_ETERNITY, Category.INFINITY_EXPANSION);

    public enum Category { CORE, SLIMEFUN_MECH, MONA_PROJECTE, INFINITY_EXPANSION }

    public enum ArtStyle {
        CLASSIC, SAKURA, LUNAR, FROST, GALE, THUNDER, FLAME, BLOOD, SOLAR, VOID, AETHER,
        MECH_VIBRO, MECH_THERMAL, MECH_PLASMA, MECH_RAIL, MECH_CHRONO, MECH_OVERDRIVE,
        PE_ALCHEMICAL, PE_DARK_MATTER, PE_RED_MATTER, PE_KLEIN_OMEGA,
        INF_VOID, INF_SINGULARITY, INF_MATRIX, INF_ETERNITY
    }

    private final String id;
    private final String displayName;
    private final Material material;
    private final double damage;
    private final int durability;
    private final int requiredKills;
    private final String model;
    private final String specialName;
    private final int primaryRgb;
    private final int secondaryRgb;
    private final ArtStyle artStyle;
    private final Category category;

    BladeType(
            String id, String displayName, Material material, double damage, int durability, int requiredKills,
            String model, String specialName, int primaryRgb, int secondaryRgb, ArtStyle artStyle, Category category
    ) {
        this.id = id;
        this.displayName = displayName;
        this.material = material;
        this.damage = damage;
        this.durability = durability;
        this.requiredKills = requiredKills;
        this.model = model;
        this.specialName = specialName;
        this.primaryRgb = primaryRgb;
        this.secondaryRgb = secondaryRgb;
        this.artStyle = artStyle;
        this.category = category;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public Material material() { return material; }
    public double damage() { return damage; }
    public int durability() { return durability; }
    public int requiredKills() { return requiredKills; }
    public String model() { return model; }
    public String specialName() { return specialName; }
    public Color primaryColor() { return Color.fromRGB(primaryRgb); }
    public Color secondaryColor() { return Color.fromRGB(secondaryRgb); }
    public ArtStyle artStyle() { return artStyle; }
    public Category category() { return category; }
    public boolean isSlimefunMech() { return category == Category.SLIMEFUN_MECH; }
    public boolean isMonaProjectE() { return category == Category.MONA_PROJECTE; }
    public boolean isInfinityExpansion() { return category == Category.INFINITY_EXPANSION; }

    public boolean isRechargeable() {
        return isSlimefunMech() || this == INF_MATRIX;
    }

    public float maxEnergyCharge() {
        return switch (this) {
            case MECH_VIBRO -> 1500f;
            case MECH_THERMAL -> 2500f;
            case MECH_PLASMA -> 4000f;
            case MECH_RAIL -> 6000f;
            case MECH_CHRONO -> 8000f;
            case MECH_OVERDRIVE -> 12000f;
            case INF_MATRIX -> 25000f;
            default -> 0f;
        };
    }

    public float swingEnergyCost() {
        return switch (this) {
            case MECH_VIBRO -> 4f;
            case MECH_THERMAL -> 6f;
            case MECH_PLASMA -> 8f;
            case MECH_RAIL -> 10f;
            case MECH_CHRONO -> 12f;
            case MECH_OVERDRIVE -> 15f;
            case INF_MATRIX -> 20f;
            default -> 0f;
        };
    }

    public long swingEmcCost() {
        return switch (this) {
            case PE_ALCHEMICAL -> 64L;
            case PE_DARK_MATTER -> 256L;
            case PE_RED_MATTER -> 1024L;
            case PE_KLEIN_OMEGA -> 4096L;
            default -> 0L;
        };
    }

    public String sayaModel() {
        if (isSlimefunMech() || this == INF_MATRIX) return "monabladearts:saya_mech";
        return switch (this) {
            case WHITE, FROST, SAKURA, SILVER_BAMBOO, INF_ETERNITY -> "monabladearts:saya_white";
            case CRIMSON, RUBY, UMBRA, KITSUNE_WHITE, PE_ALCHEMICAL, PE_RED_MATTER -> "monabladearts:saya_crimson";
            case VOID, KITSUNE_BLACK, PE_DARK_MATTER, INF_VOID_EDGE, INF_SINGULARITY -> "monabladearts:saya_void";
            case AETHER, SOLAR, GALE, THUNDER, PE_KLEIN_OMEGA -> "monabladearts:saya_celestial";
            default -> "monabladearts:saya_classic";
        };
    }

    public SlashArtType slashArt() {
        return switch (this) {
            case WOOD -> SlashArtType.MUSHIN_SANREN;
            case BAMBOO -> SlashArtType.CHIKURIN_ZANKYO;
            case SILVER_BAMBOO -> SlashArtType.SHIRATSUYU_SHUNPO;
            case NAMELESS -> SlashArtType.GYOKO_ICHIMONJI;
            case RUSTED -> SlashArtType.ONTETSU_SHINSHOKU;
            case SAKURA -> SlashArtType.SENZAKURA_SANGE;
            case RUBY -> SlashArtType.KOSHIN_HARETSU;
            case WHITE -> SlashArtType.GEKKYO_HENJIN;
            case KITSUNE_WHITE -> SlashArtType.KYUBI_KITSUNEBI;
            case KITSUNE_BLACK -> SlashArtType.HYAKKI_YAKO;
            case FROST -> SlashArtType.ZETSUREI_HYOKA;
            case GALE -> SlashArtType.TENSHO_FUGOKU;
            case THUNDER -> SlashArtType.RAIJIN_NANARENSEN;
            case CRIMSON -> SlashArtType.KAKUSHAKU_RENGOKU;
            case UMBRA -> SlashArtType.KETSUGETSU_SOSO;
            case SOLAR -> SlashArtType.AMATERASU_OKAGURA;
            case VOID -> SlashArtType.SEISHOKU_DANKAI;
            case AETHER -> SlashArtType.YAMATA_TENSEI;
            case MECH_VIBRO -> SlashArtType.RESONANCE_BREAKER;
            case MECH_THERMAL -> SlashArtType.THERMAL_MELTDOWN;
            case MECH_PLASMA -> SlashArtType.PARTICLE_ACCELERATOR;
            case MECH_RAIL -> SlashArtType.RAILBLADE_CANNON;
            case MECH_CHRONO -> SlashArtType.CHRONO_PARTITION;
            case MECH_OVERDRIVE -> SlashArtType.ZERO_SYSTEM;
            case PE_ALCHEMICAL -> SlashArtType.UNIVERSAL_TRANSMUTATION;
            case PE_DARK_MATTER -> SlashArtType.DARK_MATTER_COLLAPSE;
            case PE_RED_MATTER -> SlashArtType.CRIMSON_CHAIN_REACTION;
            case PE_KLEIN_OMEGA -> SlashArtType.OMEGA_TRANSMUTATION;
            case INF_VOID_EDGE -> SlashArtType.ABYSS_DOMAIN;
            case INF_SINGULARITY -> SlashArtType.EVENT_HORIZON;
            case INF_MATRIX -> SlashArtType.INFINITE_MATRIX;
            case INF_ETERNITY -> SlashArtType.INFINITY_END_OF_ALL_THINGS;
        };
    }

    public SpecialEffectType specialEffect() {
        return switch (this) {
            case WOOD -> SpecialEffectType.SHUREN_NO_KOKOROE;
            case BAMBOO -> SpecialEffectType.JUGO_ITTAI;
            case SILVER_BAMBOO -> SpecialEffectType.RYUSUI_HOHO;
            case NAMELESS -> SpecialEffectType.KAIGAN;
            case RUSTED -> SpecialEffectType.KUCHINU_ONNEN;
            case SAKURA -> SpecialEffectType.OKA_KOKUIN;
            case RUBY -> SpecialEffectType.KESSHO_SEISEI;
            case WHITE -> SpecialEffectType.GEKKA_MUSHO;
            case KITSUNE_WHITE -> SpecialEffectType.INARI_NO_ONCHO;
            case KITSUNE_BLACK -> SpecialEffectType.YOEI_SENPUKU;
            case FROST -> SpecialEffectType.EIKYU_TODO;
            case GALE -> SpecialEffectType.FUJIN_NO_ASHI;
            case THUNDER -> SpecialEffectType.CHIKURAI_KIKO;
            case CRIMSON -> SpecialEffectType.FUMETSU_GOKA;
            case UMBRA -> SpecialEffectType.YOTO_NO_KATSUBO;
            case SOLAR -> SpecialEffectType.NICHIRIN_SHINIKI;
            case VOID -> SpecialEffectType.KYOMU_SHINSHOKU;
            case AETHER -> SpecialEffectType.TENJO_TENGE;
            case MECH_VIBRO -> SpecialEffectType.MOLECULAR_VIBRO_EDGE;
            case MECH_THERMAL -> SpecialEffectType.HEAT_RECOVERY;
            case MECH_PLASMA -> SpecialEffectType.ELECTROMAGNETIC_INDUCTION;
            case MECH_RAIL -> SpecialEffectType.INERTIA_ACCUMULATION;
            case MECH_CHRONO -> SpecialEffectType.FUTURE_PREDICTION;
            case MECH_OVERDRIVE -> SpecialEffectType.SUPERCRITICAL_ENGINE;
            case PE_ALCHEMICAL -> SpecialEffectType.EQUIVALENT_CYCLE;
            case PE_DARK_MATTER -> SpecialEffectType.DARK_MATTER_ARMOR;
            case PE_RED_MATTER -> SpecialEffectType.MATTER_PREDATION;
            case PE_KLEIN_OMEGA -> SpecialEffectType.ALCHEMY_APEX;
            case INF_VOID_EDGE -> SpecialEffectType.EXISTENCE_EROSION;
            case INF_SINGULARITY -> SpecialEffectType.GRAVITY_DOMINION;
            case INF_MATRIX -> SpecialEffectType.SELF_EVOLVING_COMPUTATION;
            case INF_ETERNITY -> SpecialEffectType.INFINITE_TRANSCENDENCE;
        };
    }

    public static BladeType byId(String id) {
        for (BladeType value : values()) if (value.id.equalsIgnoreCase(id)) return value;
        return null;
    }
}
