package io.github.emberbocor.animalgearstands.client;

import io.github.emberbocor.animalgearstands.AnimalGearStands;
import io.github.emberbocor.animalgearstands.block.Stands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = AnimalGearStands.MODID, dist = Dist.CLIENT)
public final class NeoForgeClientEvents {
    public NeoForgeClientEvents(IEventBus modBus) {
        modBus.addListener(NeoForgeClientEvents::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Stands.blockEntityType(), StandRenderer::new);
    }
}
