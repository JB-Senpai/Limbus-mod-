package limbusmod;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import limbusmod.core.IdDef;
import limbusmod.core.RodionUnit;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** ID equipada por jugador (solo en memoria en esta fase; se pierde al cerrar el servidor, los ítems no). */
public final class PlayerIds {
    private static final Map<UUID, RodionUnit> UNITS = new HashMap<>();

    private PlayerIds() {}

    public static RodionUnit get(ServerPlayer p) { return UNITS.get(p.getUUID()); }
    public static Collection<RodionUnit> all() { return UNITS.values(); }
    public static void clear() { UNITS.clear(); }
    public static Map<UUID, RodionUnit> entries() { return Collections.unmodifiableMap(UNITS); }
    public static void restore(UUID id, RodionUnit unit) { UNITS.put(id, unit); }

    public static boolean equipRodion(ServerPlayer p) {
        IdDef def = LimbusMod.rodionDef();
        if (def == null) {
            p.sendSystemMessage(Component.literal("Los datos de la ID no se cargaron. Revisa el log del juego."));
            return false;
        }
        if (UNITS.containsKey(p.getUUID())) {
            p.sendSystemMessage(Component.literal("Ya tienes una ID equipada. Pulsa Z o usa /limbus unequip para quitarla."));
            return false;
        }
        UNITS.put(p.getUUID(), new RodionUnit(def));
        Outfit.grant(p);
        p.sendSystemMessage(Component.literal("ID equipada: " + def.name + ". Skills: R, G, V (o /limbus skill 1-3). Z para quitarla."));
        return true;
    }

    public static boolean unequip(ServerPlayer p) {
        boolean removed = UNITS.remove(p.getUUID()) != null;
        if (removed) Outfit.revoke(p);
        return removed;
    }

    /** Tecla Z: si hay una ID equipada la quita; si no, la equipa (hace falta tener el ítem de la ID en el inventario). */
    public static void toggle(ServerPlayer p) {
        if (UNITS.containsKey(p.getUUID())) {
            unequip(p);
            p.sendSystemMessage(Component.literal("ID desequipada."));
            return;
        }
        if (!hasIdItem(p)) {
            p.sendSystemMessage(Component.literal("Necesitas el ítem de la ID en tu inventario para activarla."));
            return;
        }
        equipRodion(p);
    }

    private static boolean hasIdItem(ServerPlayer p) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(ModItems.RODION_ID)) return true;
        }
        return false;
    }
}
