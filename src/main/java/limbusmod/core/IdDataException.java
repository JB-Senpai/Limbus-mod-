package limbusmod.core;

/** Thrown when an ID data file is malformed. Callers must catch it, log it and skip the ID (never crash the game). */
public final class IdDataException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public IdDataException(String message) { super(message); }
}
