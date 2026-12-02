package limbusmod.core;

/** Generic enemy / training dummy. */
public final class Combatant {
    public final int maxHp;
    public int hp;
    public int defLevel = 65;
    public double slashRes = 1.0, pierceRes = 1.0, bluntRes = 1.0;
    public final StatusBag status = new StatusBag();
    public final StaggerTracker stagger;
    public boolean gameTarget;
    public boolean scorch;
    public int staggerBonusHp;

    public Combatant(int maxHp, int staggerPct) {
        if (maxHp < 1) throw new IllegalArgumentException("maxHp must be >= 1");
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.stagger = new StaggerTracker(staggerPct);
    }

    public double res(String type) {
        switch (type) {
            case "slash": return slashRes;
            case "pierce": return pierceRes;
            case "blunt": return bluntRes;
            default: return 1.0;
        }
    }

    public double hpFraction() { return (double) hp / maxHp; }
    public boolean isDead() { return hp <= 0; }

    public void damage(int d) {
        if (d <= 0) return;
        hp = Math.max(0, hp - d);
        stagger.onHpChanged(hp, maxHp, staggerBonusHp);
    }

    public void recheckStagger() { stagger.onHpChanged(hp, maxHp, staggerBonusHp); }

    public void onTurnEnd() {
        damage(status.turnEnd());
        staggerBonusHp = 0;
        scorch = false;
        stagger.onTurnEnd(false);
    }
}
