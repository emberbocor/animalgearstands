package io.github.emberbocor.animalgearstands.client;

import com.mojang.blaze3d.vertex.PoseStack;

import io.github.emberbocor.animalgearstands.AnimalGearStands;
import io.github.emberbocor.animalgearstands.block.StandKind;
import io.github.emberbocor.animalgearstands.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.component.DyedItemColor;

final class WolfArmorAppearance {
    private static final String WOLF_GEAR = AnimalGearStands.WOLF_GEAR_EXPANDED;
    private static final ResourceLocation GENERIC_TRIM = ResourceLocation.fromNamespaceAndPath(WOLF_GEAR, "trims/wolf/generic");

    private WolfArmorAppearance() {
    }

    static void render(ModelPart model, PoseStack poses, MultiBufferSource buffers, int light, ItemStack stack, AnimalArmorItem armor) {
        StandRenderer.renderTexture(model, poses, buffers, light, armor.getTexture(), -1);
        int dye = DyedItemColor.getOrDefault(stack, 0);
        ResourceLocation overlay = armor.getOverlayTexture();
        if (overlay != null && stack.is(ItemTags.DYEABLE) && FastColor.ARGB32.alpha(dye) != 0) {
            StandRenderer.renderTexture(model, poses, buffers, light, overlay, FastColor.ARGB32.opaque(dye));
        }

        boolean companionLoaded = Services.PLATFORM.isModLoaded(WOLF_GEAR);
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (companionLoaded && trim != null && itemId.getNamespace().equals(WOLF_GEAR) && stack.is(StandKind.WOLF_GEAR_ARMOR)) {
            renderTrim(model, poses, buffers, light, trim, itemId.getPath());
        }

        ResourceLocation cracks = switch (Crackiness.WOLF_ARMOR.byDamage(stack)) {
            case NONE -> null;
            case LOW -> ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_low.png");
            case MEDIUM -> ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_medium.png");
            case HIGH -> ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_high.png");
        };
        if (cracks != null) {
            model.render(poses, buffers.getBuffer(RenderType.entityTranslucent(cracks)), light, OverlayTexture.NO_OVERLAY);
        }
        // Match the companion's glint over the dye, trim and cracks at the depth of the base armor.
        if (companionLoaded && stack.hasFoil()) {
            model.render(poses, buffers.getBuffer(RenderType.entityGlintDirect()), light, OverlayTexture.NO_OVERLAY);
        }
    }

    private static void renderTrim(ModelPart model, PoseStack poses, MultiBufferSource buffers, int light, ArmorTrim trim, String itemPath) {
        Holder<ArmorMaterial> equivalent = switch (itemPath) {
            case "chainmail_wolf_armor" -> ArmorMaterials.CHAIN;
            case "iron_wolf_armor" -> ArmorMaterials.IRON;
            case "golden_wolf_armor" -> ArmorMaterials.GOLD;
            case "diamond_wolf_armor" -> ArmorMaterials.DIAMOND;
            case "netherite_wolf_armor" -> ArmorMaterials.NETHERITE;
            default -> null; // Vanilla 1.21.1 has no copper armor material.
        };
        TrimMaterial material = trim.material().value();
        String palette = material.assetName();
        if (equivalent != null) {
            palette = material.overrideArmorMaterials().getOrDefault(equivalent, palette);
        }

        ResourceLocation pattern = trim.pattern().value().assetId();
        ResourceLocation patternSprite = ResourceLocation.fromNamespaceAndPath(WOLF_GEAR,
                "trims/wolf/" + pattern.getNamespace() + "/" + pattern.getPath() + "_" + palette);
        TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET);
        TextureAtlasSprite sprite = atlas.getSprite(patternSprite);
        if (isMissing(sprite)) {
            sprite = atlas.getSprite(GENERIC_TRIM.withSuffix("_" + palette));
        }
        if (!isMissing(sprite)) {
            model.render(poses, sprite.wrap(buffers.getBuffer(RenderType.entityCutoutNoCull(Sheets.ARMOR_TRIMS_SHEET))),
                    light, OverlayTexture.NO_OVERLAY);
        }
    }

    private static boolean isMissing(TextureAtlasSprite sprite) {
        return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }
}
