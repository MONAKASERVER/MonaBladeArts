package net.monacraft.bladearts.item;

public enum SpecialEffectType {
    // I. Core 18 Blades
    SHUREN_NO_KOKOROE("修練の心得", 0),
    JUGO_ITTAI("柔剛一体", 5),
    RYUSUI_HOHO("流水歩法", 20),
    KAIGAN("開眼", 15),
    KUCHINU_ONNEN("朽ちぬ怨念", 30),
    OKA_KOKUIN("桜花刻印", 20),
    KESSHO_SEISEI("血晶生成", 20),
    GEKKA_MUSHO("月下無傷", 25),
    INARI_NO_ONCHO("稲荷の恩寵", 30),
    YOEI_SENPUKU("妖影潜伏", 45),
    EIKYU_TODO("永久凍土", 20),
    FUJIN_NO_ASHI("風神の脚", 20),
    CHIKURAI_KIKO("蓄雷機構", 25),
    FUMETSU_GOKA("不滅業火", 30),
    YOTO_NO_KATSUBO("妖刀の渇望", 40),
    NICHIRIN_SHINIKI("日輪神域", 55),
    KYOMU_SHINSHOKU("虚無侵蝕", 45),
    TENJO_TENGE("天上天下", 55),

    // II. Slimefun Mechanical 6 Blades
    MOLECULAR_VIBRO_EDGE("分子振動刃", 25),
    HEAT_RECOVERY("熱回収機構", 30),
    ELECTROMAGNETIC_INDUCTION("電磁誘導", 35),
    INERTIA_ACCUMULATION("慣性蓄積", 40),
    FUTURE_PREDICTION("未来予測演算", 50),
    SUPERCRITICAL_ENGINE("超臨界機関", 60),

    // III. MonaProjectE EMC Alchemy 4 Blades
    EQUIVALENT_CYCLE("等価循環", 30),
    DARK_MATTER_ARMOR("暗黒物質装甲", 45),
    MATTER_PREDATION("物質捕食", 55),
    ALCHEMY_APEX("錬金術の到達点", 75),

    // IV. InfinityExpansion 4 Blades
    EXISTENCE_EROSION("存在侵蝕", 80),
    GRAVITY_DOMINION("重力支配", 90),
    SELF_EVOLVING_COMPUTATION("自己進化演算", 100),
    INFINITE_TRANSCENDENCE("無限超越", 150);

    private final String label;
    private final int requiredLevel;

    SpecialEffectType(String label, int requiredLevel) {
        this.label = label;
        this.requiredLevel = requiredLevel;
    }

    public String label() { return label; }
    public int requiredLevel() { return requiredLevel; }
}
