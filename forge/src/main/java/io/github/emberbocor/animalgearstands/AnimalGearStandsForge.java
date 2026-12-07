package io.github.emberbocor.animalgearstands;

import io.github.emberbocor.animalgearstands.block.StandBlockEntity;
import io.github.emberbocor.animalgearstands.block.Stands;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

@Mod(AnimalGearStands.MODID)
public final class AnimalGearStandsForge {
    // The earliest supported Forge loader constructs mods with no arguments.
    @Mod.EventBusSubscriber(modid = AnimalGearStands.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {
        }

        @SubscribeEvent
        public static void register(RegisterEvent event) {
            event.register(Registries.BLOCK, helper -> Stands.registerBlocks(helper::register));
            event.register(Registries.ITEM, helper -> Stands.registerItems(helper::register));
            event.register(Registries.BLOCK_ENTITY_TYPE, helper -> Stands.registerBlockEntities(helper::register,
                    blocks -> BlockEntityType.Builder.of(StandBlockEntity::new, blocks).build(null)));
        }

        @SubscribeEvent
        public static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
            if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
                Stands.addCreativeItems(event::accept);
            }
        }
    }
}
