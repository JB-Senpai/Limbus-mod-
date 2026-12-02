package limbusmod.net;

import limbusmod.LimbusMod;
import limbusmod.PlayerIds;
import limbusmod.SkillCaster;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class ModNetworking {
    private ModNetworking() {}

    /** Registra los paquetes (cliente y servidor) y los receptores del servidor. */
    public static void registerCommon() {
        PayloadTypeRegistry.playS2C().register(IdStatePayload.TYPE, IdStatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(TogglePayload.TYPE, TogglePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CastPayload.TYPE, CastPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TogglePayload.TYPE, (payload, context) -> {
            try {
                ServerPlayer p = context.player();
                PlayerIds.toggle(p);
                StateSync.sync(p);
            } catch (RuntimeException e) {
                LimbusMod.LOGGER.error("Error al activar/desactivar la ID", e);
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(CastPayload.TYPE, (payload, context) -> {
            try {
                int slot = payload.slot();
                if (slot < 1 || slot > 3) return;
                ServerPlayer p = context.player();
                SkillCaster.cast(p, slot);
                StateSync.sync(p);
            } catch (RuntimeException e) {
                LimbusMod.LOGGER.error("Error al lanzar un skill", e);
            }
        });
    }
}
