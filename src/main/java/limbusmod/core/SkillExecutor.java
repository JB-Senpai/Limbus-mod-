package limbusmod.core;

/** Resolves one attack skill (one-sided: no clash yet) from a Rodion wearer onto a target. */
public final class SkillExecutor {
    private SkillExecutor() {}

    public static final class Result {
        public final int totalDamage;
        public final int[] rolls;
        public final boolean[] heads;
        public final boolean[] crits;
        public final int ammoSpent;
        public final boolean killed;

        Result(int totalDamage, int[] rolls, boolean[] heads, boolean[] crits, int ammoSpent, boolean killed) {
            this.totalDamage = totalDamage;
            this.rolls = rolls;
            this.heads = heads;
            this.crits = crits;
            this.ammoSpent = ammoSpent;
            this.killed = killed;
        }
    }

    private static int scaled(SkillDef sk, String perKey, String maxKey, int value) {
        int per = sk.mod(perKey), max = sk.mod(maxKey);
        if (per <= 0 || max <= 0) return 0;
        return Math.min(max, value / per);
    }

    public static Result execute(SkillDef sk, RodionUnit self, Combatant t, Rng rng, boolean addedDisposal) {
        if (sk == null || self == null || t == null || rng == null) throw new IllegalArgumentException("null argument");
        IdDef def = self.def;
        boolean wasAlive = !t.isDead();
        int bt = t.status.potency(StatusId.BURN) + t.status.potency(StatusId.TREMOR);

        // ---- On Use ----
        int base = sk.basePower;
        int coinPower = sk.coinPower;
        int fin = 0;
        int poiseAt = sk.mod("poiseFinalPowerAt");
        if (poiseAt > 0 && self.status.potency(StatusId.POISE) >= poiseAt) fin += 1;
        base += scaled(sk, "basePowerPerBT", "basePowerPerBTMax", bt);
        coinPower += scaled(sk, "coinPowerPerBT", "coinPowerPerBTMax", bt);
        fin += scaled(sk, "finalPowerPerBT", "finalPowerPerBTMax", bt);
        if (self.eye.isOverheat()) fin += sk.mod("overheatFinalPower");
        int gpc = sk.mod("gainPoiseCount");
        if (gpc > 0) self.status.inflict(StatusId.POISE, 0, gpc);
        int eyeLoss = sk.mod("eyeLossBeforeAttack");
        if (eyeLoss > 0) self.loseEyeBeforeAttack(eyeLoss);
        if (t.gameTarget) coinPower += sk.mod("gameTargetCoinPower");
        if (self.ammo.value() >= 1) coinPower += sk.mod("ammoCoinPower");

        double dyn = 0.0;
        int lowHp = sk.mod("lowHpDamagePct");
        if (lowHp > 0 && t.hpFraction() <= 0.5) dyn += lowHp / 100.0;
        if (self.palermoOwned) {
            if (sk.slot == 3 && self.ammo.value() >= 1) {
                coinPower += def.param("palermoSkill3CoinPower", 1);
                dyn += def.param("palermoSkill3DmgPct", 25) / 100.0;
            }
            if (sk.baseSkill) {
                int per = Math.max(1, def.param("palermoBurnPer", 2));
                int pct = Math.min(def.param("palermoBurnMax", 15), (t.status.potency(StatusId.BURN) / per) * def.param("palermoBurnPct", 1));
                dyn += pct / 100.0;
            }
        }
        boolean shin = self.shin.isActive();
        if (shin) {
            int per = Math.max(1, def.param("shinPoisePer", 3));
            int pct = Math.min(def.param("shinPoiseMax", 15), (self.status.potency(StatusId.POISE) / per) * def.param("shinPoisePct", 3));
            dyn += pct / 100.0;
        }
        boolean shinExtras = shin && sk.baseSkill;
        int extraPotency = def.param("shinExtraPotency", 1);
        int extraCount = def.param("shinExtraCount", 1);

        // ---- Coins ----
        int n = sk.coins.size();
        int[] rolls = new int[n];
        boolean[] heads = new boolean[n];
        boolean[] crits = new boolean[n];
        double headsChance = DamageCalc.headsChance(self.sp);
        int headsSoFar = 0;
        int ammoSpentTotal = 0;
        int total = 0;
        for (int i = 0; i < n; i++) {
            CoinDef c = sk.coins.get(i);
            boolean h = rng.nextDouble() < headsChance;
            heads[i] = h;
            if (h) headsSoFar++;
            double roll = base + (double) coinPower * headsSoFar + fin;

            int spent = 0;
            if (c.spendAmmo > 0) spent += self.ammo.spend(c.spendAmmo);
            if (c.spendAmmoUpTo > 0) spent += self.ammo.spend(c.spendAmmoUpTo);
            ammoSpentTotal += spent;
            if (spent > 0) self.status.inflict(StatusId.POISE, 2 * spent, 2 * spent);

            double critChance = Math.min(1.0, self.status.potency(StatusId.POISE) * 0.05);
            boolean crit = critChance > 0 && rng.nextDouble() < critChance;
            crits[i] = crit;
            if (crit) self.status.reduceCount(StatusId.POISE, 1);

            double staticSum = DamageCalc.resistanceMod(t.res(sk.type))
                    + DamageCalc.levelAdvantage(sk.offenseLevel, t.defLevel) + (crit ? 0.2 : 0.0);
            double coinDyn = dyn;
            if (c.ammoDmgPctPerSpent > 0) coinDyn += Math.min(c.ammoDmgPctMax, c.ammoDmgPctPerSpent * spent) / 100.0;

            int dmg = DamageCalc.finalDamage(roll, staticSum, coinDyn);
            rolls[i] = dmg;
            total += dmg;
            t.damage(dmg);

            // On Hit effects
            for (Gain g : c.onHit) {
                int p = g.potency;
                int ct = g.count;
                if (shinExtras && (g.status == StatusId.BURN || g.status == StatusId.TREMOR)) {
                    if (p > 0) p += extraPotency;
                    ct += extraCount;
                }
                t.status.inflict(g.status, p, ct);
            }
            if (c.selfPoisePotency > 0 || c.selfPoiseCount > 0) self.status.inflict(StatusId.POISE, c.selfPoisePotency, c.selfPoiseCount);
            if (c.scorch) t.scorch = true;
            if (c.burst > 0) {
                int times = 1 + Math.min(c.burstExtraPerAmmoMax, ammoSpentTotal);
                for (int k = 0; k < times; k++) tremorBurst(t);
            }
            if (c.burstIfTremorAtLeast > 0 && t.status.potency(StatusId.TREMOR) >= c.burstIfTremorAtLeast) tremorBurst(t);
        }

        boolean killed = wasAlive && t.isDead();
        if (killed) self.onKill(sk, t, addedDisposal);
        return new Result(total, rolls, heads, crits, ammoSpentTotal, killed);
    }

    /** Tremor Burst: raises the target's stagger threshold by its Tremor potency; Scorch adds Wrath damage; then Tremor Count -1. */
    static void tremorBurst(Combatant t) {
        int tp = t.status.potency(StatusId.TREMOR);
        if (tp <= 0) return;
        t.staggerBonusHp += tp;
        if (t.scorch) {
            int bp = t.status.potency(StatusId.BURN);
            t.damage((tp + bp) / 2);
            t.status.reduceCount(StatusId.BURN, 1);
        }
        t.status.reduceCount(StatusId.TREMOR, 1);
        t.recheckStagger();
    }
}
