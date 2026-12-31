package lolous.studio.sunshine_rewrite.client.mixin;

import lolous.studio.sunshine_rewrite.client.Sunshine_rewriteClient;
import lolous.studio.sunshine_rewrite.client.config.SunshineConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void sunshine$onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (window != this.client.getWindow().getHandle()) {
            return;
        }
        if (this.client.currentScreen != null || this.client.world == null || this.client.player == null) {
            return;
        }
        if (vertical == 0.0 || !Sunshine_rewriteClient.isScrollTimeModifierPressed(this.client)) {
            return;
        }

        SunshineConfig config = Sunshine_rewriteClient.getConfig();
        int direction = vertical > 0.0 ? 1 : -1;
        config.freezeTime = true;
        config.customTimeCycle = false;
        config.timeTick = Math.floorMod(config.timeTick + (direction * config.scrollTimeStep), 24_000);
        this.client.world.setTimeOfDay(config.timeTick);
        config.save();

        ci.cancel();
    }
}
