package limbusmod.net;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import limbusmod.LimbusMod;
import limbusmod.PlayerIds;
import limbusmod.core.RodionUnit;
import limbusmod.core.SkillDef;
import limbusmod.core.StatusId;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Manda al cliente el estado de la ID solo cuando cambia. */
public final class StateSync {
    private static final Map<UUID, IdStatePayload> LAST = new HashMap<>();

    private StateSync() {}

    public static void sync(ServerPlayer p) {
        IdStatePayload now = build(p, PlayerIds.get(p));
        if (!now.equals(LAST.get(p.getUUID()))) {
            ServerPlayNetworking.send(p, now);
            LAST.put(p.getUUID(), now);
        }
    }

    public static void forget(UUID id) { LAST.remove(id); }
    public static void clear() { LAST.clear(); }

    static int sinIndex(String sin) {
        switch (sin) {
            case "wrath": return 0;
            case "lust": return 1;
            case "sloth": return 2;
            case "gluttony": return 3;
            case "gloom": return 4;
            case "pride": return 5;
            case "envy": return 6;
            default: return 0;
        }
    }

    static IdStatePayload build(ServerPlayer p, RodionUnit u) {
        if (u == null) return IdStatePayload.NONE;
        long now = p.level().getGameTime();
        StringBuilder sk = new StringBuilder();
        for (int slot = 1; slot <= 3; slot++) {
            SkillDef s = u.resolveSlot(slot);
            if (slot == 3 && u.disposalQueued) {
                SkillDef d = u.def.skill("disposal");
                if (d != null) s = d;
            }
            if (s == null) continue;
            if (sk.length() > 0) sk.append('~');
            sk.append(s.name).append('|').append(s.coins.size()).append('|').append(sinIndex(s.sin));
        }
        return new IdStatePayload(true, u.def.name, u.eye.stacks(), u.def.param("eyeStart", 30), u.eye.isOverheat(),
                u.ammo.value(), u.ammo.max(), u.status.potency(StatusId.POISE), u.status.count(StatusId.POISE),
                u.shin.isActive(), u.disposalQueued, u.sp, sk.toString(),
                u.cooldowns.readyAt(1) + "|" + u.cooldowns.readyAt(2) + "|" + u.cooldowns.readyAt(3),
                now + LimbusMod.ticksUntilTurnEnd(), u.def.param("overheatGainPerTurn", 10));
    }
}
