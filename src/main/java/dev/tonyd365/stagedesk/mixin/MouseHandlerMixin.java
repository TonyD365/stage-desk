package dev.tonyd365.stagedesk.mixin;

import dev.tonyd365.stagedesk.client.DeskHud;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The mouse wheel turns the desk control under the crosshair instead of changing the hotbar slot. */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void stagedesk$scroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (yOffset != 0 && DeskHud.scroll(window, yOffset > 0 ? 1 : -1)) {
            ci.cancel();
        }
    }
}
