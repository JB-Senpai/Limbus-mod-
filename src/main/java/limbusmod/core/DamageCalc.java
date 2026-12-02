package limbusmod.core;

/** Damage maths (Limbus Company). Rounding verified against published damage ranges: per coin, nearest integer. */
public final class DamageCalc {
    private DamageCalc() {}

    /** Resistance multiplier -> additive modifier: >=1 -> x-1 ; [0,1) -> (x-1)/2 ; <0 -> -0.5 (never used by current data). */
    public static double resistanceMod(double res) {
        if (res >= 1) return res - 1;
        if (res >= 0) return (res - 1) / 2.0;
        return -0.5;
    }

    /** (Off - Def) / (|Off - Def| + 25). */
    public static double levelAdvantage(int offense, int defense) {
        int d = offense - defense;
        return d / (Math.abs(d) + 25.0);
    }

    /** Probability of Heads: 50% + SP (SP clamped to -45..45). */
    public static double headsChance(int sp) {
        int c = Math.max(-45, Math.min(45, sp));
        return 0.5 + c / 100.0;
    }

    /** roll * (1 + static) * (1 + dynamic), rounded to nearest, minimum 1. */
    public static int finalDamage(double roll, double staticSum, double dynamicSum) {
        double v = roll * (1.0 + staticSum) * (1.0 + dynamicSum);
        long d = Math.round(v);
        return (int) Math.max(1L, Math.min(d, Integer.MAX_VALUE));
    }
}
