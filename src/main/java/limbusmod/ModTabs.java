package limbusmod;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTabs {
    private ModTabs() {}

    public static void init() {
        CreativeModeTab tab = FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.limbusmod"))
                .icon(() -> new ItemStack(ModItems.RODION_ID))
                .displayItems((params, output) -> output.accept(ModItems.RODION_ID))
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, "ids"), tab);
    }
}
