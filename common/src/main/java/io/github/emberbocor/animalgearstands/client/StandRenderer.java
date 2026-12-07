package io.github.emberbocor.animalgearstands.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import io.github.emberbocor.animalgearstands.block.StandBlock;
import io.github.emberbocor.animalgearstands.block.StandBlockEntity;
import io.github.emberbocor.animalgearstands.block.StandKind;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public final class StandRenderer implements BlockEntityRenderer<StandBlockEntity> {
    private static final ResourceLocation HORSE_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_white.png");
    private static final float HORSE_SCALE = 1.1F;
    private static final float BASE_HEIGHT = 2.0F;
    private static final int UNDYED_LEATHER_HORSE_ARMOR = -6265536;

    private final ModelPart wolfArmor;
    private final ModelPart horseArmor;
    private final ModelPart saddle;
    private final WoodenMannequin wolf;
    private final WoodenMannequin horse;

    public StandRenderer(BlockEntityRendererProvider.Context context) {
        this.wolfArmor = context.bakeLayer(ModelLayers.WOLF_ARMOR);
        this.horseArmor = context.bakeLayer(ModelLayers.HORSE_ARMOR);
        this.saddle = context.bakeLayer(ModelLayers.HORSE).getChild("body").getChild("saddle");
        hideParts(this.horseArmor, "left_hind_baby_leg", "right_hind_baby_leg", "left_front_baby_leg", "right_front_baby_leg");
        hideParts(this.horseArmor.getChild("body"), "saddle");
        hideParts(this.horseArmor.getChild("head_parts"), "left_saddle_mouth", "right_saddle_mouth",
                "left_saddle_line", "right_saddle_line", "head_saddle", "mouth_saddle_wrap");
        // The adult idle pose pulls the front legs back from the bake pose.
        this.horseArmor.getChild("left_front_leg").z = -10.0F;
        this.horseArmor.getChild("right_front_leg").z = -10.0F;
        this.wolf = new WoodenMannequin(this.wolfArmor);
        this.horse = new WoodenMannequin(this.horseArmor);
    }

    private static void hideParts(ModelPart model, String... names) {
        for (String name : names) {
            model.getChild(name).visible = false;
        }
    }

    @Override
    public void render(StandBlockEntity stand, float partialTick, PoseStack poses, MultiBufferSource buffers,
            int light, int overlay) {
        ItemStack stack = stand.displayItem();
        if (!(stand.getBlockState().getBlock() instanceof StandBlock block)
                || (block.kind() == StandKind.SADDLE && stack.isEmpty())) {
            return;
        }
        poses.pushPose();
        poses.translate(0.5, 0.0, 0.5);
        poses.mulPose(Axis.YP.rotationDegrees(180.0F - stand.getBlockState().getValue(StandBlock.FACING).toYRot()));
        switch (block.kind()) {
            case WOLF_ARMOR -> {
                fit(poses, BASE_HEIGHT + 24.0F - WoodenMannequin.INSET, -StandBlock.WOLF_FORWARD_PIXELS, 1.0F);
                this.wolf.render(poses, buffers, light);
                if (stack.getItem() instanceof AnimalArmorItem armor) {
                    WolfArmorAppearance.render(this.wolfArmor, poses, buffers, light, stack, armor);
                }
            }
            case HORSE_ARMOR -> {
                fit(poses, BASE_HEIGHT + (24.99F - WoodenMannequin.INSET) * HORSE_SCALE, 10.5F, HORSE_SCALE);
                this.horse.render(poses, buffers, light);
                if (stack.getItem() instanceof AnimalArmorItem armor) {
                    int color = stack.is(ItemTags.DYEABLE)
                            ? FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(stack, UNDYED_LEATHER_HORSE_ARMOR)) : -1;
                    renderTexture(this.horseArmor, poses, buffers, light, armor.getTexture(), color);
                }
            }
            case SADDLE -> {
                // Center the horse's saddle part on the rack. The bridle belongs to the horse's head.
                fit(poses, 5.1F, 4.5F * HORSE_SCALE, HORSE_SCALE);
                renderTexture(this.saddle, poses, buffers, light, HORSE_TEXTURE, -1);
            }
        }
        poses.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(StandBlockEntity stand) {
        return stand.getBlockState().getBlock() instanceof StandBlock block && block.kind() != StandKind.SADDLE;
    }

    // Apply the entity model's pixel coordinates to its wooden form, with the model's front pointing north.
    private static void fit(PoseStack poses, float originY, float offsetZ, float scale) {
        poses.translate(0.0F, originY / 16.0F, offsetZ / 16.0F);
        poses.scale(-scale, -scale, scale);
    }

    static void renderTexture(ModelPart model, PoseStack poses, MultiBufferSource buffers, int light,
            ResourceLocation texture, int color) {
        model.render(poses, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, color);
    }
}
