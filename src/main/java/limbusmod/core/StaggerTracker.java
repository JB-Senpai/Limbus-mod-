package limbusmod.core;

/** Single stagger threshold (percent of max HP). The threshold is consumed once crossed. */
public final class StaggerTracker {
    private final int pct;
    private boolean staggered;
    private boolean consumed;
    private int turnsLeft;

    public StaggerTracker(int thresholdPct) {
        if (thresholdPct < 0 || thresholdPct > 100) throw new IllegalArgumentException("thresholdPct out of range");
        this.pct = thresholdPct;
    }

    public boolean isStaggered() { return staggered; }

    /** @return true if the unit became staggered by this change. */
    public boolean onHpChanged(int hp, int maxHp, int bonusHp) {
        if (consumed || staggered || maxHp <= 0 || hp <= 0) return false;
        double threshold = maxHp * pct / 100.0 + bonusHp;
        if (pct > 0 && hp <= threshold) {
            staggered = true;
            consumed = true;
            turnsLeft = 2;
            return true;
        }
        return false;
    }

    /** @return true if the unit recovered at this turn end. recoverEarly = Rodion's "first stagger by damage recovers". */
    public boolean onTurnEnd(boolean recoverEarly) {
        if (!staggered) return false;
        if (recoverEarly) { staggered = false; return true; }
        turnsLeft--;
        if (turnsLeft <= 0) { staggered = false; return true; }
        return false;
    }
}
