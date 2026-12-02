package limbusmod.core;

import java.util.List;
import java.util.Map;

public final class SkillDef {
    public final String id;
    public final String name;
    /** 1..3 for Skill 1..3, 0 for extra skills. */
    public final int slot;
    /** Counts as a "Base Skill" (Skill 1-3). */
    public final boolean baseSkill;
    public final String sin;
    public final String type;
    public final int basePower;
    public final int coinPower;
    public final int offenseLevel;
    public final boolean unclashable;
    public final Map<String, Integer> mods;
    public final List<CoinDef> coins;
    /** Enfriamiento de la ranura tras usar este skill, en ticks (20 = 1 segundo). */
    public final int cooldownTicks;

    public SkillDef(String id, String name, int slot, boolean baseSkill, String sin, String type, int basePower,
                    int coinPower, int offenseLevel, boolean unclashable, Map<String, Integer> mods, List<CoinDef> coins, int cooldownTicks) {
        this.id = id;
        this.name = name;
        this.slot = slot;
        this.baseSkill = baseSkill;
        this.sin = sin;
        this.type = type;
        this.basePower = basePower;
        this.coinPower = coinPower;
        this.offenseLevel = offenseLevel;
        this.unclashable = unclashable;
        this.mods = Map.copyOf(mods);
        this.coins = List.copyOf(coins);
        this.cooldownTicks = cooldownTicks;
    }

    public int mod(String key) { return mods.getOrDefault(key, 0); }
}
