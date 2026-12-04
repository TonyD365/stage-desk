package dev.tonyd365.stagedesk.forge;

import dev.architectury.platform.forge.EventBuses;
import dev.tonyd365.stagedesk.StageDesk;
import dev.tonyd365.stagedesk.client.StageDeskClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Forge's entry point. */
@Mod(StageDesk.MOD_ID)
public final class StageDeskForge {

    public StageDeskForge() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        // Architectury's registers and events need the mod's event bus on Forge
        EventBuses.registerModEventBus(StageDesk.MOD_ID, bus);
        StageDesk.init();
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> Client::init);
    }

    private static final class Client {
        static void init() {
            StageDeskClient.init();
            FMLJavaModLoadingContext.get().getModEventBus().addListener((FMLClientSetupEvent e) -> StageDeskClient.renderers());
        }
    }
}
