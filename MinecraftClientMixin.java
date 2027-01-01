package primal.basefinder.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import primal.basefinder.modules.Freecam;

/** No interacting with the world while the camera is detached. */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void primal$attack(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.active) cir.setReturnValue(false);
    }

    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void primal$use(CallbackInfo ci) {
        if (Freecam.active) ci.cancel();
    }

    @Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
    private void primal$break(boolean breaking, CallbackInfo ci) {
        if (Freecam.active) ci.cancel();
    }

    @Inject(method = "doItemPick", at = @At("HEAD"), cancellable = true)
    private void primal$pick(CallbackInfo ci) {
        if (Freecam.active) ci.cancel();
    }
}
