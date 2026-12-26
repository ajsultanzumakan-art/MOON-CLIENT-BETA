package dev.phantom.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public final class PhantomClient implements ClientModInitializer {
    public static KeyMapping openMenu;
    private static Double previousGamma;
    private static Integer previousFov;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.phantomclient.open_menu", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT, "category.phantomclient"
        ));
        KeyMapping zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.phantomclient.zoom", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C, "category.phantomclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen instanceof PhantomScreen) client.setScreen(null);
                else if (client.screen == null) client.setScreen(new PhantomScreen());
            }
            if (client.options == null) return;

            if (Modules.enabled("Fullbright")) {
                if (previousGamma == null) previousGamma = client.options.gamma().get();
                client.options.gamma().set(16.0);
            } else if (previousGamma != null) {
                client.options.gamma().set(previousGamma);
                previousGamma = null;
            }

            if (client.player != null && Modules.enabled("Toggle Sprint")
                    && client.player.input.forwardImpulse > 0.0F) {
                client.player.setSprinting(true);
            }

            boolean zooming = Modules.enabled("Zoom") && zoom.isDown();
            if (zooming) {
                if (previousFov == null) previousFov = client.options.fov().get();
                client.options.fov().set(30);
            } else if (previousFov != null) {
                client.options.fov().set(previousFov);
                previousFov = null;
            }

            if (client.level != null) {
                boolean esp = Modules.enabled("ESP");
                for (Player p : client.level.players()) {
                    if (p != client.player) p.setGlowingTag(esp);
                }
            }
        });
        System.out.println("[PHANTOM CLIENT] Loaded for Minecraft 1.21.4");
    }
}
