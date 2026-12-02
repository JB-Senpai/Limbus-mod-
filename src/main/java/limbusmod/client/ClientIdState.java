package limbusmod.client;

import limbusmod.net.IdStatePayload;

/** Último estado de la ID recibido del servidor (solo cliente). */
public final class ClientIdState {
    private static IdStatePayload current;

    private ClientIdState() {}

    public static void set(IdStatePayload p) { current = p; }
    public static IdStatePayload get() { return current; }
    public static void clear() { current = null; }
    public static boolean active() { return current != null && current.equipped(); }
}
