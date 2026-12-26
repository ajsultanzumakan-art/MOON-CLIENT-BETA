package dev.phantom.client.mixin;

import dev.phantom.client.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Minecraft.class)
public abstract class SilentAimRedirectMixin {
    @Redirect(
        method = "startAttack",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;attack(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;)V"
        )
    )
    private void phantom$selectTrainingTarget(MultiPlayerGameMode gameMode, Player player, Entity crosshairTarget) {
        Minecraft mc = Minecraft.getInstance();
        Entity selected = crosshairTarget;
        // Training aim is intentionally limited to an integrated single-player world / its LAN session.
        if (Modules.enabled("Silent Aim") && mc.isSingleplayer() && mc.level != null) {
            Vec3 look = player.getLookAngle().normalize();
            double bestDot = Math.cos(Math.toRadians(48.0));
            Player best = null;
            for (Player candidate : mc.level.players()) {
                if (candidate == player || !candidate.isAlive() || candidate.isSpectator()) continue;
                Vec3 delta = candidate.getBoundingBox().getCenter().subtract(player.getEyePosition());
                double distance = delta.length();
                if (distance > 6.0 || distance < 0.001) continue;
                double dot = look.dot(delta.scale(1.0 / distance));
                if (dot > bestDot) {
                    bestDot = dot;
                    best = candidate;
                }
            }
            if (best != null) selected = best;
        }
        gameMode.attack(player, selected);
    }
}
