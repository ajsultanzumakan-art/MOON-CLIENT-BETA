package dev.phantom.client.mixin;

import dev.phantom.client.Modules;
import dev.phantom.client.CpsCounter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void phantom$renderHud(GuiGraphics g, DeltaTracker tickCounter, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        int x = 7, y = 7;
        if (Modules.enabled("HUD")) {
            int accent = Modules.enabled("Hit Color") && mc.player.hurtTime > 0 ? 0xFFFF5555 : 0xFFD7A7FF;
            g.drawString(mc.font, "PHANTOM", x, y, accent, true);
            y += 12;
        }
        if (Modules.enabled("FPS Counter")) {
            g.drawString(mc.font, "FPS: " + mc.getFps(), x, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (Modules.enabled("Coordinates")) {
            g.drawString(mc.font, String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), x, y, 0xFFFFFFFF, true);
        }
        if (Modules.enabled("Custom Crosshair")) {
            int cx = g.guiWidth()/2, cy = g.guiHeight()/2;
            g.fill(cx-5,cy,cx+6,cy+1,0xFFE5B8FF);
            g.fill(cx,cy-5,cx+1,cy+6,0xFFE5B8FF);
        }
        if (Modules.enabled("Keystrokes")) {
            int bx = 8, by = g.guiHeight()-62;
            key(g, mc.options.keyUp.isDown(), bx+20, by, "W");
            key(g, mc.options.keyLeft.isDown(), bx, by+20, "A");
            key(g, mc.options.keyDown.isDown(), bx+20, by+20, "S");
            key(g, mc.options.keyRight.isDown(), bx+40, by+20, "D");
            key(g, mc.options.keyJump.isDown(), bx, by+40, "SPACE");
        }
        if (Modules.enabled("CPS Counter")) {
            g.drawString(mc.font, "CPS: " + CpsCounter.getCps(), 8, g.guiHeight()-14, 0xFFFFFFFF, true);
        }
        if (Modules.enabled("Armor HUD")) {
            int ax = g.guiWidth()/2 - 40;
            for (int i=0;i<mc.player.getInventory().armor.size();i++) {
                ItemStack stack = mc.player.getInventory().armor.get(i);
                g.renderItem(stack, ax + i*20, g.guiHeight()-58);
            }
        }
        if (Modules.enabled("Target HUD")) {
            Entity target = mc.crosshairPickEntity;
            if (target instanceof LivingEntity living && target != mc.player) {
                int tx = g.guiWidth()-125, ty = 10;
                g.fill(tx-5,ty-5,tx+120,ty+30,0xB820142D);
                g.drawString(mc.font, living.getName().getString(), tx, ty, 0xFFE5CFFF, true);
                g.drawString(mc.font, String.format("HP: %.1f", living.getHealth()), tx, ty+12, 0xFFFFFFFF, true);
            }
        }
    }
    private static void key(GuiGraphics g, boolean down, int x, int y, String label) {
        int color = down ? 0xFF9B62D6 : 0xCC17131F;
        g.fill(x,y,x+18,y+18,color);
        g.drawString(Minecraft.getInstance().font,label,x+3,y+5,0xFFFFFFFF,true);
    }
}
