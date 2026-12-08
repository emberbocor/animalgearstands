package io.github.emberbocor.animalgearstands.block;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import io.github.emberbocor.animalgearstands.AnimalGearStands;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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
                .strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.IMMOVEABLE)
                .setId(ResourceKey.create(Registries.BLOCK, AnimalGearStands.id(kind.getSerializedName()))));
    }

    public static void registerBlocks(BiConsumer<Identifier, Block> register) {
        BLOCKS.forEach(block -> register.accept(id(block), block));
    }

    public static void registerItems(BiConsumer<Identifier, Item> register) {
        BLOCKS.forEach(block -> {
            Identifier id = id(block);
            register.accept(id, new BlockItem(block,
                    new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
        });
    }

    public static void registerBlockEntities(BiConsumer<Identifier, BlockEntityType<?>> register,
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

    private static Identifier id(StandBlock block) {
        return AnimalGearStands.id(block.kind().getSerializedName());
    }
}
