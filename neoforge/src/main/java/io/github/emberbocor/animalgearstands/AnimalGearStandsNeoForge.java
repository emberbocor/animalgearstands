package io.github.emberbocor.animalgearstands;

import io.github.emberbocor.animalgearstands.block.StandBlockEntity;
import io.github.emberbocor.animalgearstands.block.Stands;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(AnimalGearStands.MODID)
public final class AnimalGearStandsNeoForge {
    public AnimalGearStandsNeoForge(IEventBus modBus) {
        modBus.addListener(AnimalGearStandsNeoForge::register);
        modBus.addListener(AnimalGearStandsNeoForge::addCreativeItems);
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> Stands.registerBlocks(helper::register));
        event.register(Registries.ITEM, helper -> Stands.registerItems(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> Stands.registerBlockEntities(helper::register,
                blocks -> BlockEntityType.Builder.of(StandBlockEntity::new, blocks).build(null)));
    }

    private static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            Stands.addCreativeItems(event::accept);
        }
    }
}
