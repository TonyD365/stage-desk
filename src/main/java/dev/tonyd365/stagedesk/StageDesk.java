package dev.tonyd365.stagedesk;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** StageDesk: a touch-panel DMX lighting console for Theatrical. */
public final class StageDesk implements ModInitializer {

    public static final String MOD_ID = "stagedesk";
    public static final Logger LOGGER = LoggerFactory.getLogger("StageDesk");

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("StageDesk loaded");
    }
}
