package limbusmod;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import limbusmod.core.IdDef;
import limbusmod.core.RodionUnit;
import limbusmod.core.StateStore;
import limbusmod.core.UnitSnapshot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

/** Guarda las IDs equipadas en <mundo>/limbusmod/players.json. Un archivo roto se respalda y nunca tumba el servidor. */
public final class Persistence {
    private Persistence() {}

    private static Path file(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("limbusmod").resolve("players.json");
    }

    public static void load(MinecraftServer server) {
        IdDef def = LimbusMod.rodionDef();
        Path f = file(server);
        if (def == null || !Files.exists(f)) return;
        try {
            String text = Files.readString(f, StandardCharsets.UTF_8);
            List<String> warnings = new ArrayList<>();
            Map<String, UnitSnapshot> saved = StateStore.fromJson(text, warnings);
            for (String w : warnings) LimbusMod.LOGGER.warn("Guardado de IDs: {}", w);
            for (Map.Entry<String, UnitSnapshot> e : saved.entrySet()) {
                try {
                    if (!def.id.equals(e.getValue().idId())) {
                        LimbusMod.LOGGER.warn("Guardado de IDs: ID desconocida '{}' para {}; se omite.", e.getValue().idId(), e.getKey());
                        continue;
                    }
                    RodionUnit u = new RodionUnit(def);
                    u.restore(e.getValue());
                    PlayerIds.restore(UUID.fromString(e.getKey()), u);
                } catch (RuntimeException ex) {
                    LimbusMod.LOGGER.warn("Guardado de IDs: entrada {} omitida ({})", e.getKey(), ex.toString());
                }
            }
            LimbusMod.LOGGER.info("IDs equipadas cargadas: {}", PlayerIds.entries().size());
        } catch (IOException | RuntimeException ex) {
            LimbusMod.LOGGER.error("No se pudo leer players.json: se respalda como .bak y se empieza vacío.", ex);
            try {
                Files.move(f, f.resolveSibling("players.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // si ni el respaldo se puede hacer, se sigue igual
            }
        }
    }

    public static void save(MinecraftServer server) {
        try {
            Path f = file(server);
            if (PlayerIds.entries().isEmpty() && !Files.exists(f)) return;
            Files.createDirectories(f.getParent());
            Map<String, UnitSnapshot> m = new LinkedHashMap<>();
            for (Map.Entry<UUID, RodionUnit> e : PlayerIds.entries().entrySet()) {
                m.put(e.getKey().toString(), e.getValue().snapshot());
            }
            Path tmp = f.resolveSibling("players.json.tmp");
            Files.writeString(tmp, StateStore.toJson(m), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException ex) {
            LimbusMod.LOGGER.error("No se pudieron guardar las IDs", ex);
        }
    }
}
