package net.monacraft.bladearts.item;

import org.bukkit.Material;

/**
 * Custom forging metals, elemental cores, mechanical parts, cosmic materials,
 * and the 9 Boss-exclusive Law Cores registered as a built-in Slimefun addon.
 */
public enum BladeMaterialItem {
    // --- Metals & Alloys (鍛造金属・合金) ---
    RUSTED_STEEL("rusted_steel", "錆びた鋼鉄", Material.IRON_INGOT, Group.METAL),
    SAKURA_STEEL("sakura_steel", "桜晶鋼", Material.PINK_DYE, Group.METAL),
    MOONLIGHT_SILVER("moonlight_silver", "月光銀", Material.IRON_INGOT, Group.METAL),
    SHINKO_STEEL("shinko_steel", "神狐鋼", Material.GOLD_INGOT, Group.METAL),
    OBSIDIAN_STEEL("obsidian_steel", "黒曜鋼", Material.NETHERITE_INGOT, Group.METAL),
    ICE_STEEL("ice_steel", "氷晶鋼", Material.PRISMARINE_SHARD, Group.METAL),
    GALE_STEEL("gale_steel", "翠嵐鋼", Material.EMERALD, Group.METAL),
    THUNDER_STEEL("thunder_steel", "雷鳴鋼", Material.GOLD_INGOT, Group.METAL),
    INFERNO_STEEL("inferno_steel", "煉獄鋼", Material.COPPER_INGOT, Group.METAL),
    BLOOD_STEEL("blood_steel", "呪血鋼", Material.NETHERITE_INGOT, Group.METAL),
    HIHIIROKANE("hihiirokane", "ヒヒイロカネ", Material.GOLD_INGOT, Group.METAL),
    VOID_STEEL("void_steel", "虚空鋼", Material.NETHERITE_INGOT, Group.METAL),
    CELESTIAL_STEEL("celestial_steel", "天界神鋼", Material.DIAMOND, Group.METAL),
    ABYSS_GOD_STEEL("abyss_god_steel", "虚無神鋼", Material.NETHERITE_INGOT, Group.METAL),
    SINGULARITY_MATTER("singularity_matter", "特異点物質", Material.ECHO_SHARD, Group.METAL),
    ASTRAL_MATTER("astral_matter", "星辰物質", Material.NETHER_STAR, Group.METAL),
    INFINIUM_MATTER("infinium_matter", "無限物質《インフィニウム》", Material.NETHER_STAR, Group.METAL),

    // --- Elemental Crystals & Cores (属性結晶・心核) ---
    GRUDGE_FRAGMENT("grudge_fragment", "怨念の欠片", Material.FLINT, Group.CORE),
    GREAT_GRUDGE_CRYSTAL("great_grudge_crystal", "大怨念の結晶", Material.ECHO_SHARD, Group.CORE),
    SAKURA_CORE("sakura_core", "桜花の心核", Material.PINK_PETALS, Group.CORE),
    RUBY_GEM("ruby_gem", "紅玉", Material.REDSTONE, Group.CORE),
    RUBY_CORE("ruby_core", "紅晶の心核", Material.RED_DYE, Group.CORE),
    MOON_CORE("moon_core", "月光の心核", Material.QUARTZ, Group.CORE),
    WHITE_FOX_TAIL("white_fox_tail", "白狐の尻尾", Material.FEATHER, Group.CORE),
    INARI_ORB("inari_orb", "稲荷の宝珠", Material.MAGMA_CREAM, Group.CORE),
    BLACK_FOX_TAIL("black_fox_tail", "黒狐の尻尾", Material.FEATHER, Group.CORE),
    YASHA_ORB("yasha_orb", "夜叉の宝珠", Material.ENDER_EYE, Group.CORE),
    PERMAFROST_CORE("permafrost_core", "永久氷核", Material.HEART_OF_THE_SEA, Group.CORE),
    WIND_FEATHER("wind_feather", "風精霊の羽", Material.FEATHER, Group.CORE),
    TEMPEST_CORE("tempest_core", "暴風の心核", Material.WIND_CHARGE, Group.CORE),
    THUNDER_CORE("thunder_core", "雷神の心核", Material.LIGHTNING_ROD, Group.CORE),
    INFERNO_CORE("inferno_core", "業火の心核", Material.BLAZE_POWDER, Group.CORE),
    CRIMSON_CRYSTAL("crimson_crystal", "血月結晶", Material.AMETHYST_SHARD, Group.CORE),
    BLOOD_MOON_HEART("blood_moon_heart", "血月の心臓", Material.NETHER_WART, Group.CORE),
    SOLAR_CRYSTAL("solar_crystal", "太陽の結晶", Material.GLOWSTONE_DUST, Group.CORE),
    AMATERASU_CORE("amaterasu_core", "天照の神核", Material.SUNFLOWER, Group.CORE),
    VOID_CRYSTAL("void_crystal", "虚空結晶", Material.AMETHYST_SHARD, Group.CORE),
    ECLIPSE_CRYSTAL("eclipse_crystal", "星蝕結晶", Material.ECHO_SHARD, Group.CORE),
    DIMENSIONAL_CORE("dimensional_core", "次元の心核", Material.ENDER_EYE, Group.CORE),
    CELESTIAL_CRYSTAL("celestial_crystal", "天界結晶", Material.PRISMARINE_CRYSTALS, Group.CORE),
    DRAGON_SCALE("dragon_scale", "龍神の逆鱗", Material.DRAGON_BREATH, Group.CORE),
    YAMATA_CORE("yamata_core", "八岐大蛇の神核", Material.NETHER_STAR, Group.CORE),

    // --- Mechanical Blade Parts (機械刀パーツ) ---
    TITANIUM_ALLOY("titanium_alloy", "チタン合金", Material.IRON_INGOT, Group.MECH),
    CARBIDE_ALLOY("carbide_alloy", "超硬合金", Material.NETHERITE_INGOT, Group.MECH),
    VIBRO_OSCILLATOR("vibro_oscillator", "高周波発振器", Material.REPEATER, Group.MECH),
    THERMAL_EMITTER("thermal_emitter", "熱線発生器", Material.BLAZE_ROD, Group.MECH),
    PARTICLE_ACCELERATOR_UNIT("particle_accelerator_unit", "粒子加速器", Material.END_ROD, Group.MECH),
    CHARGED_PARTICLE_CRYSTAL("charged_particle_crystal", "荷電粒子結晶", Material.PRISMARINE_CRYSTALS, Group.MECH),
    SUPERCONDUCTOR_COIL("superconductor_coil", "超伝導コイル", Material.COPPER_INGOT, Group.MECH),
    QUANTUM_BOARD("quantum_board", "量子演算基板", Material.COMPARATOR, Group.MECH),
    SPACETIME_CRYSTAL("spacetime_crystal", "時空結晶", Material.AMETHYST_CLUSTER, Group.MECH),
    HIGH_DENSITY_BATTERY("high_density_battery", "高密度蓄電池", Material.REDSTONE_BLOCK, Group.MECH),
    ZERO_CORE("zero_core", "零式演算コア", Material.BEACON, Group.MECH),
    INFINITE_COMPUTE_BOARD("infinite_compute_board", "無限演算基板", Material.RECOVERY_COMPASS, Group.MECH),
    ULTRA_CAPACITOR("ultra_capacitor", "超高密度蓄電装置", Material.RESPAWN_ANCHOR, Group.MECH),
    MATRIX_INTELLIGENCE_CORE("matrix_intelligence_core", "無限知性核《MATRIX》", Material.HEART_OF_THE_SEA, Group.MECH),

    // --- EMC & Cosmic Materials (錬金心核・宇宙素材) ---
    ALCHEMY_CORE("alchemy_core", "錬金術の心核", Material.MAGMA_CREAM, Group.COSMIC),
    DARK_MATTER_CORE("dark_matter_core", "暗黒物質の心核", Material.ECHO_SHARD, Group.COSMIC),
    RED_MATTER_CORE("red_matter_core", "紅蓮物質の心核", Material.FIRE_CHARGE, Group.COSMIC),
    EQUIVALENCE_LAW_CORE("equivalence_law_core", "等価交換の法則核", Material.NETHER_STAR, Group.COSMIC),
    ABYSS_CRYSTAL("abyss_crystal", "深淵結晶", Material.AMETHYST_SHARD, Group.COSMIC),
    COMPRESSED_VOID("compressed_void", "圧縮虚空物質", Material.CRYING_OBSIDIAN, Group.COSMIC),
    LOST_WORLD_SHARD("lost_world_shard", "消失した世界の欠片", Material.DISC_FRAGMENT_5, Group.COSMIC),
    ABYSS_KING_HEART("abyss_king_heart", "深淵の王の心臓", Material.NETHER_STAR, Group.COSMIC),
    GRAVITY_CRYSTAL("gravity_crystal", "超圧縮重力結晶", Material.ENDER_PEARL, Group.COSMIC),
    COLLAPSED_STAR_SHARD("collapsed_star_shard", "崩壊した恒星の欠片", Material.GLOWSTONE_DUST, Group.COSMIC),
    ARTIFICIAL_BLACK_HOLE("artificial_black_hole", "人工ブラックホール", Material.ENDER_EYE, Group.COSMIC),
    EVENT_HORIZON_CORE("event_horizon_core", "事象地平核", Material.NETHER_STAR, Group.COSMIC),
    STAR_CRYSTAL("star_crystal", "星辰結晶", Material.PRISMARINE_CRYSTALS, Group.COSMIC),

    // --- 9 Boss-Exclusive Law Cores (八大法則核＋世界創造の原初核) ---
    LAW_CORE_SPACE("law_core_space", "空間法則核", Material.ENDER_EYE, Group.LAW_CORE),
    LAW_CORE_TIME("law_core_time", "時間法則核", Material.CLOCK, Group.LAW_CORE),
    LAW_CORE_GRAVITY("law_core_gravity", "重力法則核", Material.HEAVY_CORE, Group.LAW_CORE),
    LAW_CORE_ENERGY("law_core_energy", "エネルギー法則核", Material.BLAZE_POWDER, Group.LAW_CORE),
    LAW_CORE_LIFE("law_core_life", "生命法則核", Material.TOTEM_OF_UNDYING, Group.LAW_CORE),
    LAW_CORE_VOID("law_core_void", "虚無法則核", Material.ECHO_SHARD, Group.LAW_CORE),
    LAW_CORE_CAUSALITY("law_core_causality", "因果法則核", Material.RECOVERY_COMPASS, Group.LAW_CORE),
    LAW_CORE_INFINITY("law_core_infinity", "無限法則核", Material.NETHER_STAR, Group.LAW_CORE),
    GENESIS_CORE("genesis_core", "世界創造の原初核", Material.BEACON, Group.LAW_CORE);

    public enum Group { METAL, CORE, MECH, COSMIC, LAW_CORE }

    private final String id;
    private final String displayName;
    private final Material material;
    private final Group group;

    BladeMaterialItem(String id, String displayName, Material material, Group group) {
        this.id = id;
        this.displayName = displayName;
        this.material = material;
        this.group = group;
    }

    public String id() { return id; }
    public String sfId() { return "MONABLADEARTS_MAT_" + name(); }
    public String model() { return "monabladearts:mat_" + id; }
    public String displayName() { return displayName; }
    public Material material() { return material; }
    public Group group() { return group; }

    public static BladeMaterialItem byId(String id) {
        for (BladeMaterialItem m : values()) if (m.id.equalsIgnoreCase(id)) return m;
        return null;
    }
}
