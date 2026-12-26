package dev.phantom.client.mixin;

import dev.phantom.client.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class TrainingAimMixin {
    @Unique private static float phantom$yaw;
    @Unique private static float phantom$pitch;
    @Unique private static boolean phantom$changed;

    @Inject(method = "attack", at = @At("HEAD"))
    private void phantom$aimAtTrainingTarget(Player player, Entity target, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        phantom$changed = false;
        // Deliberately restricted to an integrated single-player world (including its LAN session).
        if (!Modules.enabled("Silent Aim") || mc.player == null || !mc.isSingleplayer() || !(target instanceof Player)) return;
        Vec3 d = target.getEyePosition().subtract(player.getEyePosition());
        phantom$yaw = player.getYRot();
        phantom$pitch = player.getXRot();
        float yaw = (float)(Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0);
        float pitch = (float)(-Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x*d.x + d.z*d.z))));
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
        phantom$changed = true;
    }

    @Inject(method = "attack", at = @At("TAIL"))
    private void phantom$restoreRotation(Player player, Entity target, CallbackInfo ci) {
        if (!phantom$changed) return;
        player.setYRot(phantom$yaw);
        player.setXRot(phantom$pitch);
        player.setYHeadRot(phantom$yaw);
        phantom$changed = false;
    }
}
