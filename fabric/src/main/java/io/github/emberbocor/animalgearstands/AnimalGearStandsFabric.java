package io.github.emberbocor.animalgearstands;

import io.github.emberbocor.animalgearstands.block.StandBlockEntity;
import io.github.emberbocor.animalgearstands.block.Stands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;

public final class AnimalGearStandsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Stands.registerBlocks((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
        Stands.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        Stands.registerBlockEntities((id, type) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type),
                blocks -> FabricBlockEntityTypeBuilder.create(StandBlockEntity::new, blocks).build());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(output -> Stands.addCreativeItems(output::accept));
    }
}
