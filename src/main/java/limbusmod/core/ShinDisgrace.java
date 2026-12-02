package limbusmod.core;

/** Shin (心) - Disgrace: gained "next turn"; lasts one virtual turn (UNVERIFIED duration). */
public final class ShinDisgrace {
    private boolean active;
    private boolean pending;

    public boolean isActive() { return active; }
    public boolean isPending() { return pending; }
    public void grantNextTurn() { pending = true; }

    public void onTurnStart() {
        active = pending;
        pending = false;
    }
}
