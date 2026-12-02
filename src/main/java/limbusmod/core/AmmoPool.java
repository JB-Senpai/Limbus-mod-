package limbusmod.core;

/** Acceleration Round (ammo). */
public final class AmmoPool {
    private final int max;
    private int value;

    public AmmoPool(int max) {
        if (max < 1) throw new IllegalArgumentException("max must be >= 1");
        this.max = max;
    }

    public int value() { return value; }
    public int max() { return max; }
    public void set(int v) { value = Math.max(0, Math.min(max, v)); }

    /** Spends up to n; returns the amount actually spent. */
    public int spend(int n) {
        if (n <= 0) return 0;
        int s = Math.min(n, value);
        value -= s;
        return s;
    }

    /** Reload up to the given amount (never lowers the current value). */
    public void reloadTo(int n) { if (value < n) set(n); }
}
