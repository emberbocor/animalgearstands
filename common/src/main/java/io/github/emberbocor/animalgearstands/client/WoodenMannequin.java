package io.github.emberbocor.animalgearstands.client;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

final class WoodenMannequin {
    static final float INSET = 0.125F;
    private static final Identifier WOOD =
            Identifier.withDefaultNamespace("textures/block/stripped_oak_log.png");

    private final List<WoodenCube> cubes;

    WoodenMannequin(ModelPart armor) {
        List<WoodenCube> parts = new ArrayList<>();
        // Visit the same posed model the armor uses, keeping each part's local pivot and rotation.
        armor.visit(new PoseStack(), (pose, path, index, cube) -> {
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

    void submit(PoseStack poses, SubmitNodeCollector nodes, int light) {
        nodes.submitCustomGeometry(poses, RenderTypes.entityCutout(WOOD), (pose, consumer) -> {
            PoseStack cubePoses = new PoseStack();
            cubePoses.last().set(pose);
            for (WoodenCube part : this.cubes) {
                cubePoses.pushPose();
                cubePoses.mulPose(part.transform());
                part.cube().compile(cubePoses.last(), consumer, light, OverlayTexture.NO_OVERLAY, -1);
                cubePoses.popPose();
            }
        });
    }

    private record WoodenCube(Matrix4f transform, ModelPart.Cube cube) {
    }
}
