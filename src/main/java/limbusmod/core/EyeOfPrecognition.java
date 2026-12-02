package limbusmod.core;

/** Eye of Precognition (30 stacks) and its Overheat state. */
public final class EyeOfPrecognition {
    public enum Mode { EYE, OVERHEAT }

    private final int start;
    private final int overheatGain;
    private int stacks;
    private Mode mode = Mode.EYE;
    private boolean droppedToZero;
    private boolean convertedFlag;
    private boolean precogUsed;
    private boolean eyeLossUsed;

    public EyeOfPrecognition(int start, int overheatGainPerTurn) {
        if (start < 1) throw new IllegalArgumentException("start must be >= 1");
        this.start = start;
        this.overheatGain = Math.max(1, overheatGainPerTurn);
        this.stacks = start;
    }

    public int stacks() { return stacks; }
    public Mode mode() { return mode; }
    public boolean isOverheat() { return mode == Mode.OVERHEAT; }

    /** Loses up to n stacks (only in EYE mode). At 0 it converts to OVERHEAT. @return stacks actually lost. */
    public int lose(int n) {
        if (mode != Mode.EYE || n <= 0) return 0;
        int lost = Math.min(stacks, n);
        stacks -= lost;
        if (stacks == 0) {
            mode = Mode.OVERHEAT;
            droppedToZero = true;
            convertedFlag = true;
        }
        return lost;
    }

    /** True once after the stacks dropped to 0 (used to grant Shin). */
    public boolean pollDroppedToZero() { boolean b = droppedToZero; droppedToZero = false; return b; }
    /** True once after the Eye converted to Overheat (used at turn end: reload + queue Disposal). */
    public boolean consumeConverted() { boolean b = convertedFlag; convertedFlag = false; return b; }

    /** Skill 3 "Before Attack: lose up to 10" (once per turn). */
    public int loseUpTo(int n) {
        if (eyeLossUsed) return 0;
        eyeLossUsed = true;
        return lose(n);
    }

    /** Attacked by an Unopposed/Unbreakable attack: Precognition triggers (once per turn) and costs 3. */
    public boolean onUnopposedHit() {
        if (mode != Mode.EYE || precogUsed) return false;
        precogUsed = true;
        lose(3);
        return true;
    }

    /** Lost a clash against an attack skill: Precognition triggers (once per turn) and costs 5. */
    public boolean onClashLostVsAttack() {
        if (mode != Mode.EYE || precogUsed) return false;
        precogUsed = true;
        lose(5);
        return true;
    }

    /** Every clash costs 1. */
    public void onClash() { lose(1); }

    /** Restaura un estado guardado. Los valores se recortan a rangos válidos. */
    public void restore(int savedStacks, boolean overheat) {
        int s = Math.max(0, Math.min(start, savedStacks));
        if (overheat && s < start) {
            mode = Mode.OVERHEAT;
        } else {
            mode = Mode.EYE;
            if (s == 0) s = start;
        }
        stacks = s;
        droppedToZero = false;
        convertedFlag = false;
        precogUsed = false;
        eyeLossUsed = false;
    }

    public void onTurnStart() {
        precogUsed = false;
        eyeLossUsed = false;
        if (mode == Mode.OVERHEAT) {
            stacks = Math.min(start, stacks + overheatGain);
            if (stacks >= start) mode = Mode.EYE;
        }
    }
}
