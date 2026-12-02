package limbusmod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import limbusmod.core.Combatant;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Enlaza entidades de Minecraft con su Combatant del núcleo (estados, stagger). */
public final class Targets {
    public static final class Tracked {
        public final LivingEntity entity;
        public final Combatant c;

        Tracked(LivingEntity entity, Combatant c) {
            this.entity = entity;
            this.c = c;
        }

        /** Copia la vida real de la entidad al núcleo. */
        public void sync() {
            c.hp = Math.max(0, Math.round(entity.getHealth() * LimbusConfig.HP_SCALE));
        }
    }

    private static final Map<UUID, Tracked> MAP = new HashMap<>();

    private Targets() {}

    public static void clear() { MAP.clear(); }

    public static Tracked of(LivingEntity e) {
        Tracked t = MAP.get(e.getUUID());
        if (t == null) {
            int max = Math.max(1, Math.round(e.getMaxHealth() * LimbusConfig.HP_SCALE));
            t = new Tracked(e, new Combatant(max, 50));
            MAP.put(e.getUUID(), t);
        }
        t.sync();
        return t;
    }

    public static void hurtByPlayer(LivingEntity e, ServerPlayer p, int coreDamage) {
        if (coreDamage <= 0) return;
        ServerLevel level = (ServerLevel) e.level();
        e.hurtServer(level, level.damageSources().playerAttack(p), coreDamage / (float) LimbusConfig.HP_SCALE);
    }

    /** Fin de turno virtual: Burn hace su daño fijo y los estados pierden Count. */
    public static void onTurnEnd() {
        Iterator<Tracked> it = MAP.values().iterator();
        while (it.hasNext()) {
            Tracked t = it.next();
            if (!t.entity.isAlive() || t.entity.isRemoved()) {
                it.remove();
                continue;
            }
            t.sync();
            int before = t.c.hp;
            t.c.onTurnEnd();
            int lost = before - t.c.hp;
            if (lost > 0) {
                ServerLevel level = (ServerLevel) t.entity.level();
                t.entity.hurtServer(level, level.damageSources().generic(), lost / (float) LimbusConfig.HP_SCALE);
            }
        }
    }
}
