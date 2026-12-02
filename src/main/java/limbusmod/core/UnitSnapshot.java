package limbusmod.core;

/** Lo que se guarda de una ID equipada entre sesiones. */
public record UnitSnapshot(String idId, int eyeStacks, boolean overheat, int ammo, int poisePotency, int poiseCount,
                           boolean disposalQueued, int sp) {
}
