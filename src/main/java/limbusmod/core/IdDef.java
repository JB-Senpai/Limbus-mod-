package limbusmod.core;

import java.util.Map;

public final class IdDef {
    public final String id;
    public final String name;
    public final int baseLevel;
    public final int hp;
    public final int defLevel;
    public final double slashRes, pierceRes, bluntRes;
    public final int staggerAtHpPct;
    public final Map<String, SkillDef> skills;
    public final Map<String, Integer> params;

    public IdDef(String id, String name, int baseLevel, int hp, int defLevel, double slashRes, double pierceRes,
                 double bluntRes, int staggerAtHpPct, Map<String, SkillDef> skills, Map<String, Integer> params) {
        this.id = id;
        this.name = name;
        this.baseLevel = baseLevel;
        this.hp = hp;
        this.defLevel = defLevel;
        this.slashRes = slashRes;
        this.pierceRes = pierceRes;
        this.bluntRes = bluntRes;
        this.staggerAtHpPct = staggerAtHpPct;
        this.skills = Map.copyOf(skills);
        this.params = Map.copyOf(params);
    }

    public int param(String key, int fallback) { return params.getOrDefault(key, fallback); }
    public SkillDef skill(String skillId) { return skills.get(skillId); }
}
