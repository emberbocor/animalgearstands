package io.github.emberbocor.animalgearstands;

import io.github.emberbocor.animalgearstands.block.Stands;
import io.github.emberbocor.animalgearstands.client.StandRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public final class AnimalGearStandsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(Stands.blockEntityType(), StandRenderer::new);
    }
}
