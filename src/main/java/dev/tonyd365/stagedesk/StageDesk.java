package dev.tonyd365.stagedesk;

import dev.tonyd365.stagedesk.desk.DeskBlock;
import dev.tonyd365.stagedesk.desk.DeskBlockEntity;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** StageDesk: a touch-panel DMX lighting console for Theatrical. */
public final class StageDesk {

    public static final String MOD_ID = "stagedesk";
    public static final Logger LOGGER = LoggerFactory.getLogger("StageDesk");

    // Made when they are registered: at once on Fabric, at Forge's registry event on Forge (Forge refuses blocks made earlier)
    public static DeskBlock DESK;
    public static DeskBlock SDX;
    public static BlockEntityType<DeskBlockEntity> DESK_BE;
    public static Item DESK_ITEM;
    public static Item SDX_ITEM;

    /** Client to server: one mouse-wheel notch on the desk at a position (the server finds the control). */
    public static final ResourceLocation SCROLL = id("scroll");
    /** Client to server: a right-click on the desk beyond block reach (the server finds the control). */
    public static final ResourceLocation CLICK = id("click");
    /** Click (dir 0) or wheel (dir ±1) from the screen view: the camera position and the ray through the mouse pointer. */
    public static final ResourceLocation CLICK_AT = id("click_at");
    /** A word typed on the command line with the keyboard (and whether Enter ended it, or Backspace on an empty word; flag 4:
     * the label text typed after [Label], which Enter stores). */
    public static final ResourceLocation TYPE = id("type");

    /** Server to client: the desk this player's web page is now bound to (after a click on it in game). */
    public static final ResourceLocation WEB_BIND = id("web_bind");
    /** Client to server: a click or wheel notch of the web page on a part of the bound desk (part, coordinates, action). */
    public static final ResourceLocation WEB_HIT = id("web_hit");

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    /** Common start-up, called by each loader's entry point (Fabric's main entrypoint, Forge's mod constructor). */
    /** Fills the fixture library from config/stagedesk (fixtures and packs) and the assets and data folders of every mod. Never throws. */
    private static void loadFixtureProfiles() {
        try {
            var assets = new java.util.ArrayList<java.nio.file.Path>();
            var data = new java.util.ArrayList<java.nio.file.Path>();
            for (var mod : dev.architectury.platform.Platform.getMods()) {
                try {
                    mod.findResource("assets").ifPresent(assets::add);
                    mod.findResource("data").ifPresent(data::add);
                } catch (RuntimeException ex) {
                    LOGGER.warn("Could not look in mod {} for fixture profiles: {}", mod.getModId(), ex.toString());
                }
            }
            dev.tonyd365.stagedesk.desk.FixtureProfiles.start(dev.architectury.platform.Platform.getConfigFolder(), assets, data);
        } catch (RuntimeException | LinkageError ex) {
            LOGGER.error("Fixture profiles could not be loaded, the built-in library is used", ex);
        }
    }

    public static void init() {
        loadFixtureProfiles();
        // Architectury registers at once on Fabric and at Forge's registry event on Forge; the same ids either way
        var blocks = DeferredRegister.create(MOD_ID, Registries.BLOCK);
        var items = DeferredRegister.create(MOD_ID, Registries.ITEM);
        var types = DeferredRegister.create(MOD_ID, Registries.BLOCK_ENTITY_TYPE);
        //? if >=1.20 {
        var tabs = DeferredRegister.create(MOD_ID, Registries.CREATIVE_MODE_TAB);
        //?} else {
        /*// 1.19.2 has no tab registry: the tab is made at once and the items name it
        var tab = CreativeTabRegistry.create(id("main"), () -> new ItemStack(DESK_ITEM));
        *///?}
        blocks.register(id("sd1"), () -> DESK = new DeskBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion()));
        blocks.register(id("sdx"), () -> SDX = new dev.tonyd365.stagedesk.desk.SdxBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion()));
        //? if >=1.20 {
        items.register(id("sd1"), () -> DESK_ITEM = new BlockItem(DESK, new Item.Properties().stacksTo(1)));
        items.register(id("sdx"), () -> SDX_ITEM = new BlockItem(SDX, new Item.Properties().stacksTo(1)));
        //?} else {
        /*items.register(id("sd1"), () -> DESK_ITEM = new BlockItem(DESK, new Item.Properties().stacksTo(1).tab(tab)));
        items.register(id("sdx"), () -> SDX_ITEM = new BlockItem(SDX, new Item.Properties().stacksTo(1).tab(tab)));
        *///?}
        types.register(id("sd1"), () -> DESK_BE = BlockEntityType.Builder.of(DeskBlockEntity::new, DESK, SDX).build(null));
        //? if >=1.20 {
        tabs.register(id("main"), () -> CreativeTabRegistry.create(b -> b
                .icon(() -> new ItemStack(DESK_ITEM)).title(Component.translatable("itemGroup.stagedesk"))
                .displayItems((p, out) -> {
                    out.accept(DESK_ITEM);
                    out.accept(SDX_ITEM);
                })));
        //?}
        blocks.register();
        items.register();
        types.register();
        //? if >=1.20
        tabs.register();
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, SCROLL, (buf, ctx) -> {
            var pos = buf.readBlockPos();
            int dir = buf.readByte() > 0 ? 1 : -1;
            var player = ctx.getPlayer();
            ctx.queue(() -> {
                if (player.distanceToSqr(pos.getCenter()) < 144 && player.level().getBlockEntity(pos) instanceof DeskBlockEntity be
                        && DeskBlock.inSight(be, player.level(), player.getEyePosition(), player.getViewVector(1F), player)) {
                    var h = DeskBlock.hitFor(be, player);
                    if (h != null) {
                        DeskBlock.scroll(be, h, dir);
                    }
                }
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, CLICK, (buf, ctx) -> {
            var pos = buf.readBlockPos();
            float yaw = buf.readFloat(), pitch = buf.readFloat();
            boolean right = buf.readableBytes() > 0 && buf.readByte() == 1;
            var player = ctx.getPlayer();
            ctx.queue(() -> {
                if (player.level().getBlockEntity(pos) instanceof DeskBlockEntity be) {
                    DeskBlock.click(be, player, player.getEyePosition(), net.minecraft.world.phys.Vec3.directionFromRotation(pitch, yaw), right);
                }
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, CLICK_AT, (buf, ctx) -> {
            var pos = buf.readBlockPos();
            var eye = new net.minecraft.world.phys.Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            var look = new net.minecraft.world.phys.Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
            int dir = buf.readByte();
            boolean right = buf.readableBytes() > 0 && buf.readByte() == 1;
            var player = ctx.getPlayer();
            ctx.queue(() -> {
                // the camera must be in front of this desk and the player near it
                if (player.level().getBlockEntity(pos) instanceof DeskBlockEntity be && eye.distanceTo(pos.getCenter()) < DeskBlock.REACH + 2
                        && player.distanceToSqr(pos.getCenter()) < (DeskBlock.REACH + 4) * (DeskBlock.REACH + 4)) {
                    if (dir == 0) {
                        DeskBlock.click(be, player, eye, look, right);
                    } else if (DeskBlock.inSight(be, player.level(), eye, look, player)) {
                        var h = DeskBlock.hitFor(be, eye, look);
                        if (h != null) {
                            DeskBlock.scroll(be, h, dir > 0 ? 1 : -1);
                        }
                    }
                }
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, TYPE, (buf, ctx) -> {
            var pos = buf.readBlockPos();
            String w = buf.readUtf(128);
            int flags = buf.readByte();
            var player = ctx.getPlayer();
            ctx.queue(() -> {
                if ((player.distanceToSqr(pos.getCenter()) < (DeskBlock.REACH + 4) * (DeskBlock.REACH + 4) || DeskBlock.webBound(player, pos))
                        && player.level().getBlockEntity(pos) instanceof DeskBlockEntity be) {
                    if ((flags & 4) != 0) {
                        be.engine.typedLabel(w); // the text typed after [Label], then Enter
                    } else if ((flags & 2) != 0) {
                        be.engine.key("CLR");
                    } else if (be.engine.typeWord(w) && (flags & 1) != 0) {
                        be.engine.key("ENTER");
                    }
                    be.engine.syncMode();
                    be.changed();
                    if (DeskBlock.webBound(player, pos)) {
                        DeskBlock.pushNow(be, player); // the page types with the game paused
                    }
                }
            });
        });
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, WEB_HIT, (buf, ctx) -> {
            var pos = buf.readBlockPos();
            int part = buf.readByte();
            double x = buf.readDouble(), y = buf.readDouble();
            int action = buf.readByte();
            var player = ctx.getPlayer();
            ctx.queue(() -> {
                // only the desk the player bound by clicking it in game; from then on from anywhere
                if (part >= 0 && part <= 2 && action >= 0 && action <= 3 && DeskBlock.webBound(player, pos)) {
                    if (player.level().getBlockEntity(pos) instanceof DeskBlockEntity be) {
                        DeskBlock.webClick(be, player, part, x, y, action);
                    } else {
                        DeskBlock.unbindWeb(player.getUUID()); // the desk is gone
                    }
                }
            });
        });
        dev.architectury.event.events.common.PlayerEvent.PLAYER_QUIT.register(p -> DeskBlock.unbindWeb(p.getUUID()));
        LOGGER.info("StageDesk loaded");
    }
}
