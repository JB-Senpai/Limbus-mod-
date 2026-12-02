package limbusmod.core;

import java.util.EnumMap;

/** Potency/Count statuses (Burn, Tremor, Poise). A status vanishes when its Count reaches 0. Max 99 each. */
public final class StatusBag {
    public static final int MAX = 99;
    /** UNVERIFIED: Count a status gets when it is created by "Inflict X" (later inflicts add Potency only). */
    public static final int INITIAL_COUNT = 1;

    private final EnumMap<StatusId, int[]> map = new EnumMap<>(StatusId.class);

    public int potency(StatusId id) { int[] e = map.get(id); return e == null ? 0 : e[0]; }
    public int count(StatusId id) { int[] e = map.get(id); return e == null ? 0 : e[1]; }
    public boolean has(StatusId id) { return map.containsKey(id); }

    /** "Inflict potency X and +extraCount Count". A count-only inflict does nothing if the status is absent. */
    public void inflict(StatusId id, int potency, int extraCount) {
        if (id == null) throw new IllegalArgumentException("status id is null");
        if (potency < 0 || extraCount < 0) throw new IllegalArgumentException("negative status amount");
        int[] e = map.get(id);
        if (e == null) {
            if (potency == 0) return;
            e = new int[] {0, INITIAL_COUNT};
            map.put(id, e);
        }
        e[0] = Math.min(MAX, e[0] + potency);
        e[1] = Math.min(MAX, e[1] + extraCount);
    }

    /** Fija un estado exacto (para restaurar partidas guardadas). Valores fuera de rango se recortan; 0 lo elimina. */
    public void set(StatusId id, int potency, int count) {
        if (id == null) throw new IllegalArgumentException("status id is null");
        if (potency <= 0 || count <= 0) { map.remove(id); return; }
        map.put(id, new int[] {Math.min(MAX, potency), Math.min(MAX, count)});
    }

    public void reduceCount(StatusId id, int n) {
        int[] e = map.get(id);
        if (e == null) return;
        e[1] -= n;
        if (e[1] <= 0) map.remove(id);
    }

    /** Turn end: Burn deals fixed damage = potency (returned), then Burn and Tremor lose 1 Count. Poise does not decay by time (UNVERIFIED). */
    public int turnEnd() {
        int dmg = potency(StatusId.BURN);
        reduceCount(StatusId.BURN, 1);
        reduceCount(StatusId.TREMOR, 1);
        return dmg;
    }

    public void clear() { map.clear(); }
}
