package dev.tonyd365.stagedesk.mixin;

import dev.tonyd365.stagedesk.client.DeskHud;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Narrows the field of view while the middle mouse button is held on the desk. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void stagedesk$zoom(Camera camera, float partial, boolean useFovSetting, CallbackInfoReturnable<Double> cir) {
        if (useFovSetting && dev.tonyd365.stagedesk.client.MonitorView.active()) {
            // the screen view is framed for the plain FOV setting: no sprint, speed or zoom change
            cir.setReturnValue((double) net.minecraft.client.Minecraft.getInstance().options.fov().get());
            return;
        }
        float z = DeskHud.zoomFactor(partial);
        if (z < 0.999F) {
            cir.setReturnValue(cir.getReturnValue() * z);
        }
    }

    /** No hand in the picture while the camera stands in front of the monitors. */
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void stagedesk$noHand(com.mojang.blaze3d.vertex.PoseStack pose, Camera camera, float partial, CallbackInfo ci) {
        if (dev.tonyd365.stagedesk.client.MonitorView.active()) {
            ci.cancel();
        }
    }
}
