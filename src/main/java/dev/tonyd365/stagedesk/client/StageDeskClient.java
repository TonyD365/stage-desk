package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.StageDesk;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public final class StageDeskClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(StageDesk.DESK_BE, ctx -> new DeskRenderer());
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register(DeskHud::render);
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(DeskHud::tick);
        SelfTest.register();
    }
}
