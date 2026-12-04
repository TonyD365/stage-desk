package dev.tonyd365.stagedesk.mixin;

import dev.tonyd365.stagedesk.client.Baked;
import dev.tonyd365.stagedesk.client.Culling;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** After the frame's view is set up (where Fabric API's WorldRenderEvents.AFTER_SETUP fires), on both loaders. */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Inject(method = "setupRender", at = @At("RETURN"))
    private void stagedesk$afterSetup(Camera camera, Frustum frustum, boolean captured, boolean spectator, CallbackInfo ci) {
        Culling.frame(frustum);
        Baked.frame();
    }
}
