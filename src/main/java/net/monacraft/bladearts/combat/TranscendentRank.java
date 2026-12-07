package net.monacraft.bladearts.combat;

/**
 * Exclusive transcendence ranks beyond SSS for 終焉神刀《インフィニティ》 (SE: 無限超越 Lv.150).
 */
public enum TranscendentRank {
    NONE("", 0, 1.0),
    EX("EX", 720, 1.48),
    EX_PLUS("EX+", 820, 1.56),
    OMEGA("Ω", 910, 1.66),
    INFINITY("∞", 990, 1.80);

    private final String label;
    private final int threshold;
    private final double multiplier;

    TranscendentRank(String label, int threshold, double multiplier) {
        this.label = label;
        this.threshold = threshold;
        this.multiplier = multiplier;
    }

    public String label() { return label; }
    public double multiplier() { return multiplier; }

    public static TranscendentRank fromScore(int score) {
        TranscendentRank best = NONE;
        for (TranscendentRank rank : values()) {
            if (score >= rank.threshold) best = rank;
        }
        return best;
    }
}
