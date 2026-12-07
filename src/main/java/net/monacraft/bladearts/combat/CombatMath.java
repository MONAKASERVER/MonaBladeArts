package net.monacraft.bladearts.combat;

public final class CombatMath {
    private CombatMath() {}

    public static int nextCombo(int current, long elapsedTicks, long resetTicks, int max) {
        return elapsedTicks > resetTicks ? 1 : current % max + 1;
    }

    public static double refineMultiplier(int refine) {
        return 1.0 + Math.min(30, Math.max(0, refine)) * 0.025;
    }

    public static int refineDurabilityBonus(int refine) {
        return Math.min(250, Math.max(0, refine)) * 12;
    }

    public static int clampedRankScore(int score) {
        return Math.max(0, Math.min(999, score));
    }

    public static double rankMultiplier(CombatRank rank) {
        return switch (rank) {
            case NONE, D -> 1.00;
            case C -> 1.05;
            case B -> 1.10;
            case A -> 1.15;
            case S -> 1.22;
            case SS -> 1.30;
            case SSS -> 1.40;
        };
    }

    public static int summonedSwordCount(CombatRank rank) {
        return rank.ordinal() >= CombatRank.S.ordinal() ? 8 : 6;
    }
}
