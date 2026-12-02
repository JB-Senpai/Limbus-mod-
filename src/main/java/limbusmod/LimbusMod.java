package limbusmod;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import limbusmod.core.IdDef;
import limbusmod.core.IdLoader;
import limbusmod.core.RodionUnit;
import limbusmod.core.TurnClock;
import limbusmod.net.ModNetworking;
import limbusmod.net.StateSync;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LimbusMod implements ModInitializer {
    public static final String MOD_ID = "limbusmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final String RODION_PATH = "/data/limbusmod/ids/house_of_spiders_thumb_nursefather_rodion.json";

    private static IdDef rodion;
    private static TurnClock clock;

    private static int saveCounter;

    public static IdDef rodionDef() { return rodion; }

    /** Ticks que faltan para que termine el turno virtual actual. */
    public static int ticksUntilTurnEnd() {
        return clock == null ? LimbusConfig.TICKS_PER_TURN : clock.ticksLeft();
    }

    @Override
    public void onInitialize() {
        ModItems.init();
        ModTabs.init();
        rodion = loadDef(RODION_PATH);
        LimbusCommands.register();
        ModNetworking.registerCommon();

        clock = new TurnClock(LimbusConfig.TICKS_PER_TURN, new TurnClock.Listener() {
            @Override
            public void onTurnEnd(int turn) {
                for (RodionUnit u : PlayerIds.all()) u.onTurnEnd();
                Targets.onTurnEnd();
            }

            @Override
            public void onTurnStart(int turn) {
                for (RodionUnit u : PlayerIds.all()) u.onTurnStart();
            }
        });
        clock.begin();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            try {
                clock.tick();
                for (ServerPlayer p : server.getPlayerList().getPlayers()) StateSync.sync(p);
                if (++saveCounter >= 200) {
                    saveCounter = 0;
                    Persistence.save(server);
                }
            } catch (RuntimeException e) {
                LOGGER.error("Error en el turno virtual", e);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            StateSync.forget(player.getUUID());
            if (PlayerIds.get(player) != null) Outfit.grant(player);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Persistence.save(server));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (PlayerIds.get(newPlayer) != null) Outfit.grant(newPlayer);
        });
        ServerLifecycleEvents.SERVER_STARTED.register(Persistence::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(Persistence::save);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PlayerIds.clear();
            Targets.clear();
            SkillCaster.clear();
            StateSync.clear();
        });
        LOGGER.info("Limbus Mod cargado. ID de Rodion: {}", rodion != null ? "OK" : "NO CARGADA");
    }

    private static IdDef loadDef(String path) {
        try (InputStream in = LimbusMod.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("recurso no encontrado: " + path);
            return IdLoader.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            LOGGER.error("No se pudo cargar la ID " + path + ". Se omite.", e);
            return null;
        }
    }
}
