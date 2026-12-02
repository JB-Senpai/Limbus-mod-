package limbusmod.net;

import limbusmod.LimbusMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Estado de la ID que el servidor manda al cliente para dibujar el HUD.
 * skills = "nombre|monedas|pecado~nombre|monedas|pecado~..." (pecado: 0 ira, 1 lujuria, 2 pereza, 3 gula, 4 melancolía, 5 orgullo, 6 envidia).
 * cooldowns = "listoEn1|listoEn2|listoEn3" (tick de juego en que cada ranura vuelve a estar lista).
 * turnEndsAt = tick de juego en que termina el turno virtual actual.
 */
public record IdStatePayload(boolean equipped, String idName, int eye, int eyeMax, boolean overheat, int ammo,
                             int ammoMax, int poisePotency, int poiseCount, boolean shin, boolean disposalQueued,
                             int sp, String skills, String cooldowns, long turnEndsAt,
                             int eyeGain) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<IdStatePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, "id_state"));

    public static final IdStatePayload NONE = new IdStatePayload(false, "", 0, 0, false, 0, 0, 0, 0, false, false, 0, "", "0|0|0", 0L, 10);

    public static final StreamCodec<RegistryFriendlyByteBuf, IdStatePayload> CODEC =
            StreamCodec.of(IdStatePayload::write, IdStatePayload::read);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void write(RegistryFriendlyByteBuf b, IdStatePayload p) {
        b.writeBoolean(p.equipped);
        b.writeUtf(p.idName);
        b.writeInt(p.eye);
        b.writeInt(p.eyeMax);
        b.writeBoolean(p.overheat);
        b.writeInt(p.ammo);
        b.writeInt(p.ammoMax);
        b.writeInt(p.poisePotency);
        b.writeInt(p.poiseCount);
        b.writeBoolean(p.shin);
        b.writeBoolean(p.disposalQueued);
        b.writeInt(p.sp);
        b.writeUtf(p.skills);
        b.writeUtf(p.cooldowns);
        b.writeLong(p.turnEndsAt);
        b.writeInt(p.eyeGain);
    }

    private static IdStatePayload read(RegistryFriendlyByteBuf b) {
        boolean equipped = b.readBoolean();
        String idName = b.readUtf();
        int eye = b.readInt();
        int eyeMax = b.readInt();
        boolean overheat = b.readBoolean();
        int ammo = b.readInt();
        int ammoMax = b.readInt();
        int poisePotency = b.readInt();
        int poiseCount = b.readInt();
        boolean shin = b.readBoolean();
        boolean disposalQueued = b.readBoolean();
        int sp = b.readInt();
        String skills = b.readUtf();
        String cooldowns = b.readUtf();
        long turnEndsAt = b.readLong();
        int eyeGain = b.readInt();
        return new IdStatePayload(equipped, idName, eye, eyeMax, overheat, ammo, ammoMax, poisePotency, poiseCount,
                shin, disposalQueued, sp, skills, cooldowns, turnEndsAt, eyeGain);
    }
}
