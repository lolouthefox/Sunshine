package lolous.studio.sunshine_rewrite.client.mixin;

import net.minecraft.client.ClientClockManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static lolous.studio.sunshine_rewrite.client.Sunshine_rewriteClient.getConfig;

@Mixin(ClientClockManager.ClientClockInstance.class)
public class Sun {
    @Inject(method = "totalTicks", at = @At("HEAD"), cancellable = true)
    private void sunshine$overrideTotalTicks(CallbackInfoReturnable<Long> cir) {
        if (getConfig().freezeTime) {
            cir.setReturnValue((long) getConfig().timeTick);
        }
    }

    @Inject(method = "partialTick", at = @At("HEAD"), cancellable = true)
    private void sunshine$overridePartialTick(CallbackInfoReturnable<Float> cir) {
        if (getConfig().freezeTime) {
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "rate", at = @At("HEAD"), cancellable = true)
    private void sunshine$overrideRate(CallbackInfoReturnable<Float> cir) {
        if (getConfig().freezeTime) {
            cir.setReturnValue(getConfig().customTimeCycle ? (float) getConfig().customTimeCycleSpeed : 0.0F);
        }
    }

    @Inject(method = "isPaused", at = @At("HEAD"), cancellable = true)
    private void sunshine$overrideIsPaused(CallbackInfoReturnable<Boolean> cir) {
        if (getConfig().freezeTime) {
            cir.setReturnValue(!getConfig().customTimeCycle);
        }
    }
}
