package dev.phantom.client.mixin;

import dev.phantom.client.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void phantom$renderHud(GuiGraphics graphics, DeltaTracker tickCounter, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        int x = 7, y = 7;
        if (Modules.enabled("HUD")) {
            graphics.drawString(mc.font, "PHANTOM", x, y, 0xFFD7A7FF, true);
            y += 12;
        }
        if (Modules.enabled("FPS Counter")) {
            graphics.drawString(mc.font, "FPS: " + mc.getFps(), x, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (Modules.enabled("Coordinates")) {
            graphics.drawString(mc.font, String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), x, y, 0xFFFFFFFF, true);
        }
        if (Modules.enabled("Custom Crosshair")) {
            int cx = graphics.guiWidth()/2, cy = graphics.guiHeight()/2;
            graphics.fill(cx-5,cy,cx+6,cy+1,0xFFE5B8FF);
            graphics.fill(cx,cy-5,cx+1,cy+6,0xFFE5B8FF);
        }
    }
}
