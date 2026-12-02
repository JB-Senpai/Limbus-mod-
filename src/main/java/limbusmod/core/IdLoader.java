package limbusmod.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Parses + validates an ID data file. Any problem throws IdDataException (caller logs and skips the ID). */
public final class IdLoader {
    private static final Set<String> SINS = Set.of("wrath", "lust", "sloth", "gluttony", "gloom", "pride", "envy");
    private static final Set<String> TYPES = Set.of("slash", "pierce", "blunt");

    private IdLoader() {}

    public static IdDef parse(String json) {
        Map<String, Object> root = obj(Json.parse(json), "$");
        intOf(root, "schema", "$", 1, 1);
        String id = str(root, "id", "$");
        String name = str(root, "name", "$");
        int baseLevel = intOf(root, "baseLevel", "$", 1, 1000);
        int hp = intOf(root, "hp", "$", 1, 1_000_000);
        int defLevel = intOf(root, "defLevel", "$", 0, 1000);
        Map<String, Object> res = obj(root.get("resist"), "$.resist");
        double slash = num(res, "slash", "$.resist", 0, 10);
        double pierce = num(res, "pierce", "$.resist", 0, 10);
        double blunt = num(res, "blunt", "$.resist", 0, 10);
        int stagger = intOf(root, "staggerAtHpPct", "$", 0, 100);
        Map<String, Integer> params = intMap(root.get("params"), "$.params");

        List<Object> sl = list(root.get("skills"), "$.skills");
        if (sl.isEmpty()) throw new IdDataException("$.skills must not be empty");
        Map<String, SkillDef> skills = new LinkedHashMap<>();
        for (int i = 0; i < sl.size(); i++) {
            String p = "$.skills[" + i + "]";
            Map<String, Object> s = obj(sl.get(i), p);
            String sid = str(s, "id", p);
            if (skills.containsKey(sid)) throw new IdDataException(p + ".id duplicated: " + sid);
            int slot = intOf(s, "slot", p, 0, 3);
            String sin = str(s, "sin", p);
            if (!SINS.contains(sin)) throw new IdDataException(p + ".sin unknown: " + sin);
            String type = str(s, "type", p);
            if (!TYPES.contains(type)) throw new IdDataException(p + ".type unknown: " + type);
            List<Object> cl = list(s.get("coins"), p + ".coins");
            if (cl.isEmpty() || cl.size() > 10) throw new IdDataException(p + ".coins must have 1..10 entries");
            List<CoinDef> coins = new ArrayList<>();
            for (int c = 0; c < cl.size(); c++) coins.add(coin(obj(cl.get(c), p + ".coins[" + c + "]"), p + ".coins[" + c + "]"));
            skills.put(sid, new SkillDef(sid, str(s, "name", p), slot, bool(s, "baseSkill", false), sin, type,
                    intOf(s, "basePower", p, 0, 1000), intOf(s, "coinPower", p, 0, 1000),
                    intOf(s, "offenseLevel", p, 0, 1000), bool(s, "unclashable", false),
                    s.containsKey("mods") ? intMap(s.get("mods"), p + ".mods") : Map.of(), coins,
                    cooldownTicks(s, p)));
        }
        return new IdDef(id, name, baseLevel, hp, defLevel, slash, pierce, blunt, stagger, skills, params);
    }

    /** "cooldownSeconds" opcional (0..600, admite decimales). Por defecto 5 segundos. */
    private static int cooldownTicks(Map<String, Object> s, String p) {
        if (!s.containsKey("cooldownSeconds")) return 100;
        return (int) Math.round(num(s, "cooldownSeconds", p, 0, 600) * 20.0);
    }

    private static CoinDef coin(Map<String, Object> c, String p) {
        List<Gain> gains = new ArrayList<>();
        if (c.containsKey("onHit")) {
            List<Object> gl = list(c.get("onHit"), p + ".onHit");
            for (int i = 0; i < gl.size(); i++) {
                String gp = p + ".onHit[" + i + "]";
                Map<String, Object> g = obj(gl.get(i), gp);
                StatusId sid;
                switch (str(g, "status", gp)) {
                    case "burn": sid = StatusId.BURN; break;
                    case "tremor": sid = StatusId.TREMOR; break;
                    case "poise": sid = StatusId.POISE; break;
                    default: throw new IdDataException(gp + ".status unknown");
                }
                int pot = intOpt(g, "potency", gp, 0, 99, 0);
                int cnt = intOpt(g, "count", gp, 0, 99, 0);
                if (pot == 0 && cnt == 0) throw new IdDataException(gp + " needs potency and/or count");
                gains.add(new Gain(sid, pot, cnt));
            }
        }
        return new CoinDef(bool(c, "unbreakable", false), intOpt(c, "spendAmmo", p, 0, 10, 0),
                intOpt(c, "spendAmmoUpTo", p, 0, 10, 0), intOpt(c, "burst", p, 0, 1, 0),
                intOpt(c, "burstExtraPerAmmoMax", p, 0, 10, 0), intOpt(c, "burstIfTremorAtLeast", p, 0, 99, 0),
                bool(c, "scorch", false), intOpt(c, "ammoDmgPctPerSpent", p, 0, 100, 0),
                intOpt(c, "ammoDmgPctMax", p, 0, 100, 0), intOpt(c, "selfPoisePotency", p, 0, 99, 0),
                intOpt(c, "selfPoiseCount", p, 0, 99, 0), gains);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> obj(Object o, String path) {
        if (!(o instanceof Map)) throw new IdDataException(path + " must be an object");
        return (Map<String, Object>) o;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> list(Object o, String path) {
        if (!(o instanceof List)) throw new IdDataException(path + " must be an array");
        return (List<Object>) o;
    }

    private static String str(Map<String, Object> m, String k, String path) {
        Object v = m.get(k);
        if (!(v instanceof String s) || s.isEmpty()) throw new IdDataException(path + "." + k + " must be a non-empty string");
        return s;
    }

    private static int intOf(Map<String, Object> m, String k, String path, int min, int max) {
        Object v = m.get(k);
        if (!(v instanceof Long l)) throw new IdDataException(path + "." + k + " must be an integer");
        if (l < min || l > max) throw new IdDataException(path + "." + k + " out of range " + min + ".." + max);
        return (int) (long) l;
    }

    private static int intOpt(Map<String, Object> m, String k, String path, int min, int max, int fallback) {
        return m.containsKey(k) ? intOf(m, k, path, min, max) : fallback;
    }

    private static double num(Map<String, Object> m, String k, String path, double min, double max) {
        Object v = m.get(k);
        double d;
        if (v instanceof Long l) d = l;
        else if (v instanceof Double x) d = x;
        else throw new IdDataException(path + "." + k + " must be a number");
        if (d < min || d > max) throw new IdDataException(path + "." + k + " out of range");
        return d;
    }

    private static boolean bool(Map<String, Object> m, String k, boolean fallback) {
        Object v = m.get(k);
        if (v == null) return fallback;
        if (!(v instanceof Boolean b)) throw new IdDataException(k + " must be true/false");
        return b;
    }

    private static Map<String, Integer> intMap(Object o, String path) {
        Map<String, Object> m = obj(o, path);
        Map<String, Integer> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : m.entrySet()) {
            if (!(e.getValue() instanceof Long l) || l < 0 || l > 100000)
                throw new IdDataException(path + "." + e.getKey() + " must be an integer 0..100000");
            out.put(e.getKey(), (int) (long) l);
        }
        return out;
    }
}
