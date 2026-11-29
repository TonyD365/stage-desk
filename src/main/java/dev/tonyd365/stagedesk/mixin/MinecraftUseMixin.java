package dev.tonyd365.stagedesk.mixin;

import dev.tonyd365.stagedesk.client.DeskHud;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Right-click on a desk control works at the desk's own reach, whatever the crosshair's block pick says. */
@Mixin(Minecraft.class)
public class MinecraftUseMixin {

    @Shadow
    private int rightClickDelay;

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void stagedesk$use(CallbackInfo ci) {
        if (DeskHud.use()) {
            rightClickDelay = 4;
            ci.cancel();
        }
    }
}
