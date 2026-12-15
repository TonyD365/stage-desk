package dev.tonyd365.stagedesk.mixin;

import dev.tonyd365.stagedesk.client.DeskHud;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Left click on a desk monitor clicks the screen (any item in hand) instead of breaking the block; the deck breaks only
 * after a second left click within a second (the first one shows a warning). */
@Mixin(Minecraft.class)
public class MinecraftAttackMixin {

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void stagedesk$attack(CallbackInfoReturnable<Boolean> cir) {
        if (DeskHud.attack() || !DeskHud.mayBreak()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void stagedesk$hold(boolean leftClick, CallbackInfo ci) {
        if (leftClick && DeskHud.onMonitorNow() || !DeskHud.holdMayBreak(leftClick)) {
            ci.cancel();
        }
    }
}
