package dev.phantom.client.mixin;

import dev.phantom.client.CpsCounter;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void phantom$countClicks(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (action == 1 && button == 0) CpsCounter.click();
    }
}
