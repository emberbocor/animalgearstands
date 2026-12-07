package io.github.emberbocor.animalgearstands.block;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import io.github.emberbocor.animalgearstands.AnimalGearStands;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class Stands {
    private static final List<StandBlock> BLOCKS = List.of(
            create(StandKind.WOLF_ARMOR), create(StandKind.HORSE_ARMOR), create(StandKind.SADDLE));
    private static BlockEntityType<StandBlockEntity> standType;

    private Stands() {
    }

    private static StandBlock create(StandKind kind) {
        return new StandBlock(kind, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                .strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.BLOCK));
    }

    public static void registerBlocks(BiConsumer<ResourceLocation, Block> register) {
        BLOCKS.forEach(block -> register.accept(id(block), block));
    }

    public static void registerItems(BiConsumer<ResourceLocation, Item> register) {
        BLOCKS.forEach(block -> register.accept(id(block), new BlockItem(block, new Item.Properties())));
    }

    public static void registerBlockEntities(BiConsumer<ResourceLocation, BlockEntityType<?>> register,
            Function<Block[], BlockEntityType<StandBlockEntity>> createType) {
        standType = createType.apply(BLOCKS.toArray(Block[]::new));
        register.accept(AnimalGearStands.id("gear_stand"), standType);
    }

    public static BlockEntityType<StandBlockEntity> blockEntityType() {
        return standType;
    }

    public static void addCreativeItems(Consumer<ItemLike> output) {
        BLOCKS.forEach(output);
    }

    private static ResourceLocation id(StandBlock block) {
        return AnimalGearStands.id(block.kind().getSerializedName());
    }
}
