package dev.tonyd365.stagedesk.mixin;

import dev.tonyd365.stagedesk.client.DeskHud;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Middle click on a desk monitor zooms rather than picking the block. */
@Mixin(Minecraft.class)
public class MinecraftPickMixin {

    @Inject(method = "pickBlock", at = @At("HEAD"), cancellable = true)
    private void stagedesk$noPick(CallbackInfo ci) {
        if (DeskHud.zooming()) {
            ci.cancel();
        }
    }
}
