package dev.tonyd365.stagedesk.client;

import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.ReloadListenerRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.tonyd365.stagedesk.StageDesk;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

/** Client start-up, called by each loader's client entry point. */
public final class StageDeskClient {

    private StageDeskClient() {
    }

    public static void init() {
        //? if >=1.20 {
        ClientGuiEvent.RENDER_HUD.register(DeskHud::render);
        //?} else
        /*ClientGuiEvent.RENDER_HUD.register((pose, partial) -> DeskHud.render(new dev.tonyd365.stagedesk.compat.GuiGraphics(pose), partial));*/
        ClientTickEvent.CLIENT_POST.register(DeskHud::tick);
        // Culling.frame and Baked.frame run from LevelRendererMixin, after the frame's view is set up
        ReloadListenerRegistry.register(PackType.CLIENT_RESOURCES, (ResourceManagerReloadListener) (ResourceManager m) -> Baked.reload(),
                StageDesk.id("panels"));
        WebMirror.start();
        ClientTickEvent.CLIENT_POST.register(WebMirror::tick);
        SelfTest.register();
    }

    /** Once the block entity type is registered (at once on Fabric, at client setup on Forge). */
    public static void renderers() {
        BlockEntityRendererRegistry.register(StageDesk.DESK_BE, ctx -> new DeskRenderer());
    }
}
