package limbusmod;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import limbusmod.core.Rng;
import limbusmod.core.RodionUnit;
import limbusmod.core.SkillDef;
import limbusmod.core.SkillExecutor;
import limbusmod.core.StatusId;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Lanza un skill: revisa enfriamientos, busca objetivo, ejecuta el núcleo y aplica el daño real. */
public final class SkillCaster {
    private static final Rng RNG = Rng.of(new Random());
    private static final Map<UUID, Long> LAST_CAST = new HashMap<>();

    private SkillCaster() {}

    public static void clear() { LAST_CAST.clear(); }

    public static int cast(ServerPlayer p, int slot) {
        RodionUnit u = PlayerIds.get(p);
        if (u == null) {
            p.sendSystemMessage(Component.literal("No tienes una ID equipada. Pulsa Z (con el ítem de la ID en el inventario)."));
            return 0;
        }
        long now = p.level().getGameTime();
        Long last = LAST_CAST.get(p.getUUID());
        if (last != null && now - last < LimbusConfig.CAST_COOLDOWN_TICKS) return 0;
        if (!u.cooldowns.isReady(slot, now)) {
            double secs = u.cooldowns.remaining(slot, now) / 20.0;
            p.displayClientMessage(Component.literal("Skill " + slot + " en enfriamiento: " + String.format(Locale.ROOT, "%.1f", secs) + " s"), true);
            return 0;
        }

        SkillDef sk = u.resolveSlot(slot);
        boolean added = false;
        if (slot == 3 && u.disposalQueued) {
            SkillDef d = u.def.skill("disposal");
            if (d != null) { sk = d; added = true; }
        }
        if (sk == null) {
            p.sendSystemMessage(Component.literal("Esa ranura no tiene skill."));
            return 0;
        }
        LivingEntity target = findTarget(p, LimbusConfig.CAST_RANGE);
        if (target == null) {
            p.displayClientMessage(Component.literal("No hay ningún objetivo frente a ti."), true);
            return 0;
        }

        Targets.Tracked tt = Targets.of(target);
        boolean wasStaggered = tt.c.stagger.isStaggered();
        int before = tt.c.hp;
        if (added) u.disposalQueued = false;
        SkillExecutor.Result r;
        try {
            r = SkillExecutor.execute(sk, u, tt.c, RNG, added);
        } catch (RuntimeException e) {
            LimbusMod.LOGGER.error("Fallo al ejecutar el skill " + sk.id, e);
            p.sendSystemMessage(Component.literal("Error al ejecutar el skill (revisa el log)."));
            return 0;
        }
        LAST_CAST.put(p.getUUID(), now);
        u.cooldowns.start(slot, now, sk.cooldownTicks);
        Targets.hurtByPlayer(target, p, before - tt.c.hp);

        StringBuilder sb = new StringBuilder(sk.name).append(": ");
        for (int i = 0; i < r.rolls.length; i++) {
            if (i > 0) sb.append(" + ");
            sb.append(r.rolls[i]).append(r.heads[i] ? "(cara)" : "(cruz)");
            if (r.crits[i]) sb.append("*");
        }
        sb.append(" = ").append(r.totalDamage);
        sb.append(" | Burn ").append(tt.c.status.potency(StatusId.BURN)).append("/").append(tt.c.status.count(StatusId.BURN));
        sb.append(" Tremor ").append(tt.c.status.potency(StatusId.TREMOR)).append("/").append(tt.c.status.count(StatusId.TREMOR));
        if (!wasStaggered && tt.c.stagger.isStaggered()) sb.append(" | ¡STAGGER!");
        if (r.killed) sb.append(" | Derrotado");
        p.sendSystemMessage(Component.literal(sb.toString()));
        return 1;
    }

    /** Entidad viva más cercana al frente del jugador (dentro de ~60 grados). */
    private static LivingEntity findTarget(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle().normalize();
        LivingEntity best = null;
        double bestScore = -1.0;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), x -> x != p && x.isAlive())) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double dist = to.length();
            if (dist < 0.001 || dist > range) continue;
            double dot = to.normalize().dot(look);
            if (dot < 0.5) continue;
            double score = dot - dist * 0.02;
            if (score > bestScore) { bestScore = score; best = e; }
        }
        return best;
    }
}
