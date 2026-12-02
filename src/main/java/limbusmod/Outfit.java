package limbusmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Ropa y arma "ligadas" a la ID: aparecen al activarla y se retiran al desactivarla.
 * Como se vuelven a crear cada vez, no se pierde nada. Las piezas de armadura solo se ponen en ranuras vacías
 * (nunca reemplazan otra armadura).
 */
public final class Outfit {
    private Outfit() {}

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static Item[] pieces() {
        return new Item[] { ModItems.RODION_HELMET, ModItems.RODION_CHESTPLATE, ModItems.RODION_LEGGINGS, ModItems.RODION_BOOTS };
    }

    private static boolean isBound(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (Item i : pieces()) if (stack.is(i)) return true;
        return stack.is(ModItems.RODION_WEAPON);
    }

    private static boolean has(ServerPlayer p, Item item) {
        for (EquipmentSlot s : SLOTS) if (p.getItemBySlot(s).is(item)) return true;
        if (p.getOffhandItem().is(item)) return true;
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(item)) return true;
        return false;
    }

    /** Pone el outfit y entrega el arma (sin duplicar lo que ya tengas). */
    public static void grant(ServerPlayer p) {
        Item[] items = pieces();
        Inventory inv = p.getInventory();
        for (int s = 0; s < SLOTS.length; s++) {
            if (!p.getItemBySlot(SLOTS[s]).isEmpty()) continue;
            boolean moved = false;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack stack = inv.getItem(i);
                if (stack.is(items[s])) {
                    p.setItemSlot(SLOTS[s], stack.copy());
                    inv.setItem(i, ItemStack.EMPTY);
                    moved = true;
                    break;
                }
            }
            if (!moved && !has(p, items[s])) p.setItemSlot(SLOTS[s], new ItemStack(items[s]));
        }
        if (!has(p, ModItems.RODION_WEAPON)) {
            ItemStack weapon = new ItemStack(ModItems.RODION_WEAPON);
            if (!inv.add(weapon)) p.drop(weapon, false);
        }
    }

    /** Retira del jugador toda la ropa y el arma ligadas a la ID. */
    public static void revoke(ServerPlayer p) {
        for (EquipmentSlot s : SLOTS) {
            if (isBound(p.getItemBySlot(s))) p.setItemSlot(s, ItemStack.EMPTY);
        }
        if (isBound(p.getOffhandItem())) p.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (isBound(inv.getItem(i))) inv.setItem(i, ItemStack.EMPTY);
        }
    }
}
