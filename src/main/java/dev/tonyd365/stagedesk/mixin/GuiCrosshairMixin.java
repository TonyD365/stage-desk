package dev.tonyd365.stagedesk.mixin;

import dev.tonyd365.stagedesk.client.MonitorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No crosshair while the screen view's free mouse pointer is up. */
@Mixin(Gui.class)
public class GuiCrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    //? if >=1.20 {
    private void stagedesk$noCrosshair(GuiGraphics g, CallbackInfo ci) {
    //?} else
    /*private void stagedesk$noCrosshair(com.mojang.blaze3d.vertex.PoseStack g, CallbackInfo ci) {*/
        if (Minecraft.getInstance().screen instanceof MonitorScreen) {
            ci.cancel();
        }
    }
}
