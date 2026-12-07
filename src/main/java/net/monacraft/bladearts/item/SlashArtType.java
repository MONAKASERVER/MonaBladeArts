package net.monacraft.bladearts.item;

public enum SlashArtType {
    // I. Core 18 Blades
    MUSHIN_SANREN("無心三連"),
    CHIKURIN_ZANKYO("竹林残響"),
    SHIRATSUYU_SHUNPO("白露瞬歩"),
    GYOKO_ICHIMONJI("暁光一文字"),
    ONTETSU_SHINSHOKU("怨鉄侵蝕"),
    SENZAKURA_SANGE("千桜散華"),
    KOSHIN_HARETSU("紅晶破裂"),
    GEKKYO_HENJIN("月鏡返刃"),
    KYUBI_KITSUNEBI("九尾狐火陣"),
    HYAKKI_YAKO("百鬼夜行"),
    ZETSUREI_HYOKA("絶零氷華"),
    TENSHO_FUGOKU("天翔風獄"),
    RAIJIN_NANARENSEN("雷神七連閃"),
    KAKUSHAKU_RENGOKU("赫灼煉獄"),
    KETSUGETSU_SOSO("血月葬送"),
    AMATERASU_OKAGURA("天照大神楽"),
    SEISHOKU_DANKAI("星蝕断界"),
    YAMATA_TENSEI("八岐天征"),

    // II. Slimefun Mechanical 6 Blades
    RESONANCE_BREAKER("高周波共振破壊"),
    THERMAL_MELTDOWN("超熱融解線"),
    PARTICLE_ACCELERATOR("粒子加速崩壊"),
    RAILBLADE_CANNON("超電磁軌道砲"),
    CHRONO_PARTITION("局所時間分断"),
    ZERO_SYSTEM("機関神域・零式殲滅機構"),

    // III. MonaProjectE EMC Alchemy 4 Blades
    UNIVERSAL_TRANSMUTATION("万象錬成"),
    DARK_MATTER_COLLAPSE("暗黒重力崩壊"),
    CRIMSON_CHAIN_REACTION("紅蓮物質連鎖反応"),
    OMEGA_TRANSMUTATION("絶対等価交換・万物再構成"),

    // IV. InfinityExpansion 4 Blades
    ABYSS_DOMAIN("深淵展開・虚無葬界"),
    EVENT_HORIZON("事象地平線・重力終焉"),
    INFINITE_MATRIX("無限演算・多次元並列殲滅"),
    INFINITY_END_OF_ALL_THINGS("無限終焉・世界裁断");

    private final String label;
    SlashArtType(String label) { this.label = label; }
    public String label() { return label; }
}
