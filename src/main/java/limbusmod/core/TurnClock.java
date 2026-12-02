package limbusmod.core;

/** "Virtual turn": every ticksPerTurn server ticks a turn ends and the next one starts. */
public final class TurnClock {
    public interface Listener {
        void onTurnEnd(int turn);
        void onTurnStart(int turn);
    }

    private final int ticksPerTurn;
    private final Listener listener;
    private int tickInTurn;
    private int turn;

    public TurnClock(int ticksPerTurn, Listener listener) {
        if (ticksPerTurn < 1) throw new IllegalArgumentException("ticksPerTurn must be >= 1");
        if (listener == null) throw new IllegalArgumentException("listener is null");
        this.ticksPerTurn = ticksPerTurn;
        this.listener = listener;
    }

    public int turn() { return turn; }
    public int tickInTurn() { return tickInTurn; }
    /** Ticks que faltan para que termine el turno actual. */
    public int ticksLeft() { return ticksPerTurn - tickInTurn; }

    /** Fires onTurnStart for turn 0. Call once when the encounter begins. */
    public void begin() { tickInTurn = 0; turn = 0; listener.onTurnStart(turn); }

    /** Call once per server tick. */
    public void tick() {
        tickInTurn++;
        if (tickInTurn >= ticksPerTurn) {
            listener.onTurnEnd(turn);
            turn++;
            tickInTurn = 0;
            listener.onTurnStart(turn);
        }
    }
}
