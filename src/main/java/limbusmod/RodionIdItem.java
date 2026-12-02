package limbusmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Ítem de la ID de Rodion. Clic derecho = equiparla (el ítem NO se consume en esta fase). */
public final class RodionIdItem extends Item {
    public RodionIdItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            PlayerIds.equipRodion(sp);
        }
        return InteractionResult.SUCCESS;
    }
}
