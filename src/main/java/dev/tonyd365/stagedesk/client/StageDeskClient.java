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
        // the library is read again with the resource packs (F3+T, or the pack list changing): same ids, so shows keep their types
        ReloadListenerRegistry.register(PackType.CLIENT_RESOURCES, (ResourceManagerReloadListener) (ResourceManager m) -> reloadFixtures(m),
                StageDesk.id("fixtures"));
        WebMirror.start();
        ClientTickEvent.CLIENT_POST.register(WebMirror::tick);
        SelfTest.register();
    }

    /** Reads fixture profiles and gobo pictures from the active resource packs, and rebuilds the library. Never throws. */
    private static void reloadFixtures(ResourceManager m) {
        try {
            var found = new dev.tonyd365.stagedesk.desk.FixtureProfiles.Found();
            for (var en : new java.util.TreeMap<>(m.listResources("stagedesk/fixtures", l -> l.getPath().endsWith(".json"))).entrySet()) {
                try (var in = en.getValue().open()) {
                    found.sources.add(new dev.tonyd365.stagedesk.desk.FixtureProfiles.Source(en.getKey().toString(), new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)));
                } catch (java.io.IOException | RuntimeException ex) {
                    StageDesk.LOGGER.warn("Fixture profile {} could not be read: {}", en.getKey(), ex.toString());
                    found.sources.add(new dev.tonyd365.stagedesk.desk.FixtureProfiles.Source(en.getKey().toString(), ""));
                }
            }
            String pre = "textures/stagedesk/gobos/";
            for (var en : new java.util.TreeMap<>(m.listResources("textures/stagedesk/gobos", l -> l.getPath().endsWith(".png"))).entrySet()) {
                try (var in = en.getValue().open()) {
                    String path = en.getKey().getPath();
                    found.pngs.putIfAbsent(en.getKey().getNamespace() + ":" + path.substring(pre.length(), path.length() - 4), in.readAllBytes());
                } catch (java.io.IOException | RuntimeException ex) {
                    StageDesk.LOGGER.warn("Gobo picture {} could not be read: {}", en.getKey(), ex.toString());
                }
            }
            dev.tonyd365.stagedesk.desk.FixtureProfiles.reload(found);
        } catch (RuntimeException | LinkageError ex) {
            StageDesk.LOGGER.error("Fixture profiles could not be reloaded, the library is unchanged", ex);
        }
    }

    /** Once the block entity type is registered (at once on Fabric, at client setup on Forge). */
    public static void renderers() {
        BlockEntityRendererRegistry.register(StageDesk.DESK_BE, ctx -> new DeskRenderer());
    }
}
