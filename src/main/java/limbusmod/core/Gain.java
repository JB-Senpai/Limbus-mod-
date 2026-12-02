package limbusmod.core;

/** "Inflict potency / +count of a status". Count-only gains have potency 0. */
public final class Gain {
    public final StatusId status;
    public final int potency;
    public final int count;

    public Gain(StatusId status, int potency, int count) {
        this.status = status;
        this.potency = potency;
        this.count = count;
    }
}
