package dev.tonyd365.stagedesk;

import dev.tonyd365.stagedesk.desk.DeskBlock;
import dev.tonyd365.stagedesk.desk.DeskBlockEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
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
public final class StageDesk implements ModInitializer {

    public static final String MOD_ID = "stagedesk";
    public static final Logger LOGGER = LoggerFactory.getLogger("StageDesk");

    public static final DeskBlock DESK = new DeskBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion());
    public static final DeskBlock SDX = new dev.tonyd365.stagedesk.desk.SdxBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.METAL).noOcclusion());
    public static final BlockEntityType<DeskBlockEntity> DESK_BE = FabricBlockEntityTypeBuilder.create(DeskBlockEntity::new, DESK, SDX).build();
    public static final Item DESK_ITEM = new BlockItem(DESK, new Item.Properties().stacksTo(1));
    public static final Item SDX_ITEM = new BlockItem(SDX, new Item.Properties().stacksTo(1));

    /** Client to server: one mouse-wheel notch on the desk at a position (the server finds the control). */
    public static final ResourceLocation SCROLL = id("scroll");
    /** Client to server: a right-click on the desk beyond block reach (the server finds the control). */
    public static final ResourceLocation CLICK = id("click");

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.BLOCK, id("sd1"), DESK);
        Registry.register(BuiltInRegistries.ITEM, id("sd1"), DESK_ITEM);
        Registry.register(BuiltInRegistries.BLOCK, id("sdx"), SDX);
        Registry.register(BuiltInRegistries.ITEM, id("sdx"), SDX_ITEM);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("sd1"), DESK_BE);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder()
                .icon(() -> new ItemStack(DESK_ITEM)).title(Component.translatable("itemGroup.stagedesk"))
                .displayItems((p, out) -> {
                    out.accept(DESK_ITEM);
                    out.accept(SDX_ITEM);
                }).build());
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(SCROLL, (server, player, handler, buf, sender) -> {
            var pos = buf.readBlockPos();
            int dir = buf.readByte() > 0 ? 1 : -1;
            server.execute(() -> {
                if (player.distanceToSqr(pos.getCenter()) < 144 && player.level().getBlockEntity(pos) instanceof DeskBlockEntity be
                        && DeskBlock.inSight(be, player.level(), player.getEyePosition(), player.getViewVector(1F), player)) {
                    var h = DeskBlock.hitFor(be, player);
                    if (h != null) {
                        DeskBlock.scroll(be, h, dir);
                    }
                }
            });
        });
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(CLICK, (server, player, handler, buf, sender) -> {
            var pos = buf.readBlockPos();
            float yaw = buf.readFloat(), pitch = buf.readFloat();
            server.execute(() -> {
                if (player.level().getBlockEntity(pos) instanceof DeskBlockEntity be) {
                    DeskBlock.click(be, player, net.minecraft.world.phys.Vec3.directionFromRotation(pitch, yaw));
                }
            });
        });
        LOGGER.info("StageDesk loaded");
    }
}
