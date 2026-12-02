package limbusmod;

import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Material del outfit de Rodion (solo estético: casi sin defensa). */
public final class ModArmor {
    private ModArmor() {}

    public static final int BASE_DURABILITY = 15;

    public static final ResourceKey<EquipmentAsset> KEY =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, "rodion"));

    public static final TagKey<Item> REPAIRS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, "repairs_rodion_armor"));

    public static final ArmorMaterial MATERIAL = new ArmorMaterial(
            BASE_DURABILITY,
            Map.of(
                    ArmorType.HELMET, 1,
                    ArmorType.CHESTPLATE, 2,
                    ArmorType.LEGGINGS, 1,
                    ArmorType.BOOTS, 1
            ),
            10,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            REPAIRS,
            KEY
    );
}
