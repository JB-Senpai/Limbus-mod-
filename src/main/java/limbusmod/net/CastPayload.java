package limbusmod.net;

import limbusmod.LimbusMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Cliente -> servidor: lanzar el skill de la ranura 1..3. */
public record CastPayload(int slot) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CastPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, "cast"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CastPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, CastPayload::slot, CastPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
