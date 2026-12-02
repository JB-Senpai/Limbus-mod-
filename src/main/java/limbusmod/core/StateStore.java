package limbusmod.core;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Convierte las IDs equipadas (por jugador) a/desde JSON. Un jugador con datos inválidos se omite; no se cae nada. */
public final class StateStore {
    private StateStore() {}

    public static String toJson(Map<String, UnitSnapshot> players) {
        StringBuilder sb = new StringBuilder("{\n  \"schema\": 1,\n  \"players\": {");
        boolean first = true;
        for (Map.Entry<String, UnitSnapshot> e : players.entrySet()) {
            UnitSnapshot u = e.getValue();
            sb.append(first ? "\n" : ",\n");
            first = false;
            sb.append("    \"").append(esc(e.getKey())).append("\": {")
              .append("\"id\": \"").append(esc(u.idId())).append("\", ")
              .append("\"eye\": ").append(u.eyeStacks()).append(", ")
              .append("\"overheat\": ").append(u.overheat()).append(", ")
              .append("\"ammo\": ").append(u.ammo()).append(", ")
              .append("\"poisePotency\": ").append(u.poisePotency()).append(", ")
              .append("\"poiseCount\": ").append(u.poiseCount()).append(", ")
              .append("\"disposalQueued\": ").append(u.disposalQueued()).append(", ")
              .append("\"sp\": ").append(u.sp()).append("}");
        }
        sb.append(first ? "}\n}\n" : "\n  }\n}\n");
        return sb.toString();
    }

    /** @throws IdDataException si el archivo entero es ilegible. Entradas sueltas inválidas se omiten y se anotan en warnings. */
    public static Map<String, UnitSnapshot> fromJson(String text, List<String> warnings) {
        Object root = Json.parse(text);
        if (!(root instanceof Map<?, ?> r)) throw new IdDataException("players.json: la raíz debe ser un objeto");
        Object ps = r.get("players");
        if (!(ps instanceof Map<?, ?> players)) throw new IdDataException("players.json: falta \"players\"");
        Map<String, UnitSnapshot> out = new LinkedHashMap<>();
        for (Map.Entry<?, ?> e : players.entrySet()) {
            String key = String.valueOf(e.getKey());
            try {
                if (!(e.getValue() instanceof Map<?, ?> m)) throw new IdDataException("no es un objeto");
                out.put(key, new UnitSnapshot(
                        str(m, "id"), integer(m, "eye"), bool(m, "overheat"), integer(m, "ammo"),
                        integer(m, "poisePotency"), integer(m, "poiseCount"), bool(m, "disposalQueued"), integer(m, "sp")));
            } catch (IdDataException ex) {
                if (warnings != null) warnings.add("jugador " + key + " omitido: " + ex.getMessage());
            }
        }
        return out;
    }

    private static String str(Map<?, ?> m, String k) {
        Object v = m.get(k);
        if (!(v instanceof String s) || s.isEmpty()) throw new IdDataException(k + " inválido");
        return s;
    }

    private static int integer(Map<?, ?> m, String k) {
        Object v = m.get(k);
        if (!(v instanceof Long l)) throw new IdDataException(k + " inválido");
        return (int) Math.max(-100000L, Math.min(100000L, l));
    }

    private static boolean bool(Map<?, ?> m, String k) {
        Object v = m.get(k);
        if (!(v instanceof Boolean b)) throw new IdDataException(k + " inválido");
        return b;
    }

    private static String esc(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') sb.append('\\').append(c);
            else if (c < 0x20) sb.append(' ');
            else sb.append(c);
        }
        return sb.toString();
    }
}
