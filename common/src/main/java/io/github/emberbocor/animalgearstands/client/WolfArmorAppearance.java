package io.github.emberbocor.animalgearstands.client;

import com.mojang.blaze3d.vertex.PoseStack;

import io.github.emberbocor.animalgearstands.AnimalGearStands;
import io.github.emberbocor.animalgearstands.block.StandKind;
import io.github.emberbocor.animalgearstands.platform.Services;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.trim.ArmorTrim;

final class WolfArmorAppearance {
    private static final String WOLF_GEAR = AnimalGearStands.WOLF_GEAR_EXPANDED;
    private static final Identifier GENERIC_TRIM = Identifier.fromNamespaceAndPath(WOLF_GEAR, "trims/wolf/generic");

    private WolfArmorAppearance() {
    }

    static TextureAtlasSprite trimSprite(TextureAtlas atlas, ArmorTrim trim, ResourceKey<EquipmentAsset> asset, ItemStack stack) {
        Identifier id = asset.identifier();
        if (id.getNamespace().equals(WOLF_GEAR) && stack.is(StandKind.WOLF_GEAR_ARMOR)
                && Services.PLATFORM.isModLoaded(WOLF_GEAR)) {
            ResourceKey<EquipmentAsset> equivalent = switch (id.getPath()) {
                case "copper" -> EquipmentAssets.COPPER;
                case "chainmail" -> EquipmentAssets.CHAINMAIL;
                case "iron" -> EquipmentAssets.IRON;
                case "gold" -> EquipmentAssets.GOLD;
                case "diamond" -> EquipmentAssets.DIAMOND;
                case "netherite" -> EquipmentAssets.NETHERITE;
                default -> null;
            };
            if (equivalent != null) {
                String palette = trim.material().value().assets().assetId(equivalent).suffix();
                Identifier pattern = trim.pattern().value().assetId();
                Identifier patternSprite = Identifier.fromNamespaceAndPath(WOLF_GEAR,
                        "trims/wolf/" + pattern.getNamespace() + "/" + pattern.getPath() + "_" + palette);
                TextureAtlasSprite sprite = atlas.getSprite(patternSprite);
                return sprite != atlas.missingSprite() ? sprite : atlas.getSprite(GENERIC_TRIM.withSuffix("_" + palette));
            }
        }
        return atlas.getSprite(trim.layerAssetId(LayerType.WOLF_BODY.trimAssetPrefix(), asset));
    }

    static void submitCracks(SubmitNodeCollector nodes, int order, Model.Simple model, PoseStack poses, int light, ItemStack stack) {
        Identifier cracks = switch (Crackiness.WOLF_ARMOR.byDamage(stack)) {
            case NONE -> null;
            case LOW -> Identifier.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_low.png");
            case MEDIUM -> Identifier.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_medium.png");
            case HIGH -> Identifier.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_high.png");
        };
        if (cracks != null) {
            // Submitting at order zero would let the armor obscure the cracks in 1.21.11.
            EquipmentAppearance.submitLayer(nodes, order, model, poses, RenderTypes.armorTranslucent(cracks), light, -1, null);
        }
    }
}
