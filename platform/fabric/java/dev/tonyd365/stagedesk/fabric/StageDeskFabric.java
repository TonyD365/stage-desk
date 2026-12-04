package dev.tonyd365.stagedesk.fabric;

import dev.tonyd365.stagedesk.StageDesk;
import dev.tonyd365.stagedesk.client.StageDeskClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

/** Fabric's entry points. */
public final class StageDeskFabric implements ModInitializer, ClientModInitializer {

    @Override
    public void onInitialize() {
        StageDesk.init();
    }

    @Override
    public void onInitializeClient() {
        StageDeskClient.init();
        StageDeskClient.renderers();
    }
}
