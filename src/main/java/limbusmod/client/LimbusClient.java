package limbusmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import limbusmod.LimbusMod;
import limbusmod.net.CastPayload;
import limbusmod.net.IdStatePayload;
import limbusmod.net.TogglePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class LimbusClient implements ClientModInitializer {
    private static KeyMapping toggleKey;
    private static final KeyMapping[] SKILL_KEYS = new KeyMapping[3];

    public static KeyMapping skillKey(int index) { return SKILL_KEYS[index]; }

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, "controls"));
        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.limbusmod.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, category));
        int[] codes = { GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_G, GLFW.GLFW_KEY_V };
        for (int i = 0; i < SKILL_KEYS.length; i++) {
            SKILL_KEYS[i] = KeyBindingHelper.registerKeyBinding(
                    new KeyMapping("key.limbusmod.skill" + (i + 1), InputConstants.Type.KEYSYM, codes[i], category));
        }

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (toggleKey.consumeClick()) {
                ClientPlayNetworking.send(new TogglePayload());
            }
            for (int i = 0; i < SKILL_KEYS.length; i++) {
                while (SKILL_KEYS[i].consumeClick()) {
                    if (ClientIdState.active()) ClientPlayNetworking.send(new CastPayload(i + 1));
                }
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(IdStatePayload.TYPE, (payload, context) -> ClientIdState.set(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientIdState.clear());

        // Con la ID activa se ocultan corazones, comida y armadura; el hotbar y la mira se quedan.
        HudElementRegistry.replaceElement(VanillaHudElements.HEALTH_BAR,
                previous -> (graphics, tickCounter) -> { if (!ClientIdState.active()) previous.render(graphics, tickCounter); });
        HudElementRegistry.replaceElement(VanillaHudElements.FOOD_BAR,
                previous -> (graphics, tickCounter) -> { if (!ClientIdState.active()) previous.render(graphics, tickCounter); });
        HudElementRegistry.replaceElement(VanillaHudElements.ARMOR_BAR,
                previous -> (graphics, tickCounter) -> { if (!ClientIdState.active()) previous.render(graphics, tickCounter); });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(LimbusMod.MOD_ID, "id_hud"), LimbusHud::render);
    }
}
