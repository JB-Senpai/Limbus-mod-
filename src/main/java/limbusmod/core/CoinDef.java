package limbusmod.core;

import java.util.List;

public final class CoinDef {
    public final boolean unbreakable;
    public final int spendAmmo;
    public final int spendAmmoUpTo;
    public final int burst;
    public final int burstExtraPerAmmoMax;
    public final int burstIfTremorAtLeast;
    public final boolean scorch;
    public final int ammoDmgPctPerSpent;
    public final int ammoDmgPctMax;
    public final int selfPoisePotency;
    public final int selfPoiseCount;
    public final List<Gain> onHit;

    public CoinDef(boolean unbreakable, int spendAmmo, int spendAmmoUpTo, int burst, int burstExtraPerAmmoMax,
                   int burstIfTremorAtLeast, boolean scorch, int ammoDmgPctPerSpent, int ammoDmgPctMax,
                   int selfPoisePotency, int selfPoiseCount, List<Gain> onHit) {
        this.unbreakable = unbreakable;
        this.spendAmmo = spendAmmo;
        this.spendAmmoUpTo = spendAmmoUpTo;
        this.burst = burst;
        this.burstExtraPerAmmoMax = burstExtraPerAmmoMax;
        this.burstIfTremorAtLeast = burstIfTremorAtLeast;
        this.scorch = scorch;
        this.ammoDmgPctPerSpent = ammoDmgPctPerSpent;
        this.ammoDmgPctMax = ammoDmgPctMax;
        this.selfPoisePotency = selfPoisePotency;
        this.selfPoiseCount = selfPoiseCount;
        this.onHit = List.copyOf(onHit);
    }
}
