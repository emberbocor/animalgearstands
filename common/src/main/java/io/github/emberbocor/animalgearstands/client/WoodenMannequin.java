package io.github.emberbocor.animalgearstands.client;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

final class WoodenMannequin {
    static final float INSET = 0.125F;
    private static final ResourceLocation WOOD =
            ResourceLocation.withDefaultNamespace("textures/block/stripped_oak_log.png");

    private final List<WoodenCube> cubes;

    WoodenMannequin(ModelPart armor) {
        List<WoodenCube> parts = new ArrayList<>();
        // Visit the same posed model the armor uses, keeping each part's local pivot and rotation.
        armor.visit(new PoseStack(), (pose, path, index, cube) -> {
            if (path.contains("saddle") || path.endsWith("_baby_leg")) {
                return;
            }
            float width = cube.maxX - cube.minX;
            float height = cube.maxY - cube.minY;
            float depth = cube.maxZ - cube.minZ;
            // Cube bounds exclude vanilla's deformation. Inset the wood even where the armor has no extra padding.
            ModelPart.Cube wood = new ModelPart.Cube(0, 0, cube.minX, cube.minY, cube.minZ, width, height, depth,
                    -INSET, -INSET, -INSET, false, 2.0F * (width + depth), height + depth,
                    EnumSet.allOf(Direction.class));
            parts.add(new WoodenCube(new Matrix4f(pose.pose()), wood));
        });
        this.cubes = List.copyOf(parts);
    }

    void render(PoseStack poses, MultiBufferSource buffers, int light) {
        VertexConsumer wood = buffers.getBuffer(RenderType.entityCutout(WOOD));
        for (WoodenCube part : this.cubes) {
            poses.pushPose();
            poses.mulPose(part.transform());
            part.cube().compile(poses.last(), wood, light, OverlayTexture.NO_OVERLAY, -1);
            poses.popPose();
        }
    }

    private record WoodenCube(Matrix4f transform, ModelPart.Cube cube) {
    }
}
