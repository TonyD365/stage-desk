package dev.tonyd365.stagedesk.compat;

// 1.19.2 keeps its registry keys and registries on Registry (only built for 1.19.2)
//? if <1.20 {
/*import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

public final class Registries {
    public static final ResourceKey<Registry<Block>> BLOCK = Registry.BLOCK_REGISTRY;
    public static final ResourceKey<Registry<Item>> ITEM = Registry.ITEM_REGISTRY;
    public static final ResourceKey<Registry<BlockEntityType<?>>> BLOCK_ENTITY_TYPE = Registry.BLOCK_ENTITY_TYPE_REGISTRY;
    public static final ResourceKey<Registry<WorldPreset>> WORLD_PRESET = Registry.WORLD_PRESET_REGISTRY;
}
*///?}
