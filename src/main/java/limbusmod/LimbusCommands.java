package limbusmod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import limbusmod.core.RodionUnit;
import limbusmod.core.StatusId;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class LimbusCommands {
    private LimbusCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("limbus")
                        .then(Commands.literal("skill")
                                .then(Commands.argument("slot", IntegerArgumentType.integer(1, 3))
                                        .executes(ctx -> SkillCaster.cast(ctx.getSource().getPlayerOrException(),
                                                IntegerArgumentType.getInteger(ctx, "slot")))))
                        .then(Commands.literal("unequip")
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    boolean removed = PlayerIds.unequip(p);
                                    p.sendSystemMessage(Component.literal(removed ? "ID desequipada." : "No tenías ninguna ID equipada."));
                                    return removed ? 1 : 0;
                                }))
                        .then(Commands.literal("info")
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    RodionUnit u = PlayerIds.get(p);
                                    String s = u == null ? "Sin ID equipada."
                                            : "Ojo de Precognición: " + u.eye.stacks() + (u.eye.isOverheat() ? " (Overheat)" : "")
                                            + " | Munición: " + u.ammo.value() + "/" + u.ammo.max()
                                            + " | Poise: " + u.status.potency(StatusId.POISE) + "/" + u.status.count(StatusId.POISE)
                                            + " | Shin: " + (u.shin.isActive() ? "activo" : "no")
                                            + " | Disposal en cola: " + (u.disposalQueued ? "sí" : "no");
                                    ctx.getSource().sendSuccess(() -> Component.literal(s), false);
                                    return 1;
                                }))));
    }
}
