package limbusmod;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModItems {
    public static final Item RODION_ID = register("rodion_id", RodionIdItem::new);

    public static final Item RODION_HELMET = register("rodion_helmet",
            p -> new Item(p.humanoidArmor(ModArmor.MATERIAL, ArmorType.HELMET)));
    public static final Item RODION_CHESTPLATE = register("rodion_chestplate",
            p -> new Item(p.humanoidArmor(ModArmor.MATERIAL, ArmorType.CHESTPLATE)));
    public static final Item RODION_LEGGINGS = register("rodion_leggings",
            p -> new Item(p.humanoidArmor(ModArmor.MATERIAL, ArmorType.LEGGINGS)));
    public static final Item RODION_BOOTS = register("rodion_boots",
            p -> new Item(p.humanoidArmor(ModArmor.MATERIAL, ArmorType.BOOTS)));

    /** Arma de Rodion (ligada a la ID: aparece al activarla y desaparece al desactivarla). */
    public static final Item RODION_WEAPON = register("rodion_weapon", Item::new);

    private ModItems() {}

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, name));
        Item item = factory.apply(new Item.Properties().setId(key).stacksTo(1));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    /** Fuerza la carga de la clase (y con ello el registro de los ítems). */
    public static void init() {}
}
