package io.github.emberbocor.animalgearstands.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import io.github.emberbocor.animalgearstands.block.StandBlock;
import io.github.emberbocor.animalgearstands.block.StandBlockEntity;
import io.github.emberbocor.animalgearstands.block.StandKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class StandRenderer implements BlockEntityRenderer<StandBlockEntity, StandRenderer.State> {
    private static final float HORSE_SCALE = 1.1F;
    private static final float BASE_HEIGHT = 2.0F;

    private final Model.Simple wolfArmor;
    private final Model.Simple horseArmor;
    private final Model.Simple saddle;
    private final WoodenMannequin wolf;
    private final WoodenMannequin horse;
    private final EquipmentAppearance equipment;

    public StandRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart wolfModel = context.bakeLayer(ModelLayers.WOLF_ARMOR);
        // The target's baked horse armor includes a root scale and translation. The stand already applies its own.
        ModelPart horseModel = LayerDefinition.create(AbstractEquineModel.createBodyMesh(new CubeDeformation(0.1F)),
                64, 64).bakeRoot();
        // Detach the back piece from the scaled saddle model. The bridle belongs to the horse's head.
        ModelPart saddleModel = context.bakeLayer(ModelLayers.HORSE_SADDLE).getChild("body").getChild("saddle");
        this.wolfArmor = new Model.Simple(wolfModel, RenderTypes::armorCutoutNoCull);
        this.horseArmor = new Model.Simple(horseModel, RenderTypes::armorCutoutNoCull);
        this.saddle = new Model.Simple(saddleModel, RenderTypes::armorCutoutNoCull);
        this.wolf = new WoodenMannequin(wolfModel);
        this.horse = new WoodenMannequin(horseModel);
        Minecraft client = Minecraft.getInstance();
        this.equipment = new EquipmentAppearance(client.getResourceManager(), client.getPalettedTextureManager());
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(StandBlockEntity stand, State state, float partialTick, Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(stand, state, partialTick, cameraPosition, breakProgress);
        state.standState = stand.getBlockState();
        state.displayItem = stand.displayItem().copy();
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector nodes, CameraRenderState camera) {
        ItemStack stack = state.displayItem;
        if (!(state.standState.getBlock() instanceof StandBlock block)
                || (block.kind() == StandKind.SADDLE && stack.isEmpty())) {
            return;
        }
        poses.pushPose();
        poses.translate(0.5, 0.0, 0.5);
        poses.rotateDegrees(Axis.YP, 180.0F - state.standState.getValue(StandBlock.FACING).toYRot());
        switch (block.kind()) {
            case WOLF_ARMOR -> {
                fit(poses, BASE_HEIGHT + 24.0F - WoodenMannequin.INSET, -StandBlock.WOLF_FORWARD_PIXELS, 1.0F);
                this.wolf.submit(poses, nodes, state.lightCoords);
                this.equipment.submit(LayerType.WOLF_BODY, this.wolfArmor, stack, poses, nodes, state.lightCoords);
            }
            case HORSE_ARMOR -> {
                fit(poses, BASE_HEIGHT + (24.99F - WoodenMannequin.INSET) * HORSE_SCALE, 10.5F, HORSE_SCALE);
                this.horse.submit(poses, nodes, state.lightCoords);
                this.equipment.submit(LayerType.HORSE_BODY, this.horseArmor, stack, poses, nodes, state.lightCoords);
            }
            case SADDLE -> {
                fit(poses, 5.1F, 4.5F * HORSE_SCALE, HORSE_SCALE);
                this.equipment.submit(LayerType.HORSE_SADDLE, this.saddle, stack, poses, nodes, state.lightCoords);
            }
        }
        poses.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        // This renderer is shared by the three stand blocks. Both mannequins extend past the anchor.
        return true;
    }

    private static void fit(PoseStack poses, float originY, float offsetZ, float scale) {
        poses.translate(0.0F, originY / 16.0F, offsetZ / 16.0F);
        poses.scale(-scale, -scale, scale);
    }

    public static final class State extends BlockEntityRenderState {
        private BlockState standState = Blocks.AIR.defaultBlockState();
        private ItemStack displayItem = ItemStack.EMPTY;
    }
}
