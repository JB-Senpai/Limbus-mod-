package limbusmod;

/** Valores ajustables (por ahora constantes; más adelante irán a un archivo de configuración). */
public final class LimbusConfig {
    private LimbusConfig() {}

    /** Duración del "turno virtual" en ticks del servidor (100 ticks = 5 segundos). */
    public static final int TICKS_PER_TURN = 100;
    /** Puntos de vida del núcleo por cada 1 punto de vida de Minecraft (un corazón = 2 puntos). */
    public static final int HP_SCALE = 10;
    /** Alcance del skill en bloques. */
    public static final double CAST_RANGE = 4.5;
    /** Tiempo mínimo entre dos skills cualquiera (anti-spam), en ticks. Los enfriamientos por skill están en el JSON de cada ID. */
    public static final int CAST_COOLDOWN_TICKS = 10;
}
