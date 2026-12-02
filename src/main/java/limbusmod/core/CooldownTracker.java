package limbusmod.core;

/** Enfriamiento por ranura de skill (1..3), medido en el reloj de ticks del juego. */
public final class CooldownTracker {
    private final long[] readyAt = new long[4];

    public boolean isReady(int slot, long now) {
        check(slot);
        return now >= readyAt[slot];
    }

    /** Ticks restantes (0 si ya está listo). */
    public long remaining(int slot, long now) {
        check(slot);
        return Math.max(0L, readyAt[slot] - now);
    }

    public long readyAt(int slot) {
        check(slot);
        return readyAt[slot];
    }

    public void start(int slot, long now, int ticks) {
        check(slot);
        readyAt[slot] = now + Math.max(0, ticks);
    }

    public void reset() { java.util.Arrays.fill(readyAt, 0L); }

    private static void check(int slot) {
        if (slot < 1 || slot > 3) throw new IllegalArgumentException("slot must be 1..3");
    }
}
