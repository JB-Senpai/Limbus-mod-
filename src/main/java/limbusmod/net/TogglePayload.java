package limbusmod.net;

import limbusmod.LimbusMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Cliente -> servidor: "activar / desactivar la ID" (tecla Z). Sin datos. */
public record TogglePayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TogglePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, "toggle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TogglePayload> CODEC =
            StreamCodec.of((buf, value) -> { }, buf -> new TogglePayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
