package limbusmod.core;

/** Tiny RNG abstraction so the core is testable with deterministic values. */
public interface Rng {
    /** @return a value in [0,1). */
    double nextDouble();

    static Rng of(java.util.Random r) { return r::nextDouble; }
}
