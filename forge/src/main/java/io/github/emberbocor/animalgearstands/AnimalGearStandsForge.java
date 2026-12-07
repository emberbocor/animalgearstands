package io.github.emberbocor.animalgearstands;

import java.util.Set;

import io.github.emberbocor.animalgearstands.block.StandBlockEntity;
import io.github.emberbocor.animalgearstands.block.Stands;
import io.github.emberbocor.animalgearstands.client.ForgeClientEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

@Mod(AnimalGearStands.MODID)
public final class AnimalGearStandsForge {
    public AnimalGearStandsForge(FMLJavaModLoadingContext context) {
        RegisterEvent.getBus(context.getModBusGroup()).addListener(AnimalGearStandsForge::register);
        BuildCreativeModeTabContentsEvent.BUS.addListener(AnimalGearStandsForge::addCreativeItems);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeClientEvents.register();
        }
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> Stands.registerBlocks(helper::register));
        event.register(Registries.ITEM, helper -> Stands.registerItems(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> Stands.registerBlockEntities(helper::register,
                blocks -> new BlockEntityType<>(StandBlockEntity::new, Set.of(blocks))));
    }

    private static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            Stands.addCreativeItems(event::accept);
        }
    }
}
