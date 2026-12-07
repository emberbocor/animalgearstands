package io.github.emberbocor.animalgearstands.client;

import io.github.emberbocor.animalgearstands.block.Stands;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class ForgeClientEvents {
    private ForgeClientEvents() {
    }

    public static void register() {
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(event ->
                event.registerBlockEntityRenderer(Stands.blockEntityType(), StandRenderer::new));
    }
}
