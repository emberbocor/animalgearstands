package io.github.emberbocor.animalgearstands.client;

import com.mojang.blaze3d.vertex.PoseStack;

import io.github.emberbocor.animalgearstands.AnimalGearStands;
import io.github.emberbocor.animalgearstands.block.StandKind;
import io.github.emberbocor.animalgearstands.platform.Services;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.client.resources.palette.Palette;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import org.jspecify.annotations.Nullable;

final class WolfArmorAppearance {
    private static final String WOLF_GEAR = AnimalGearStands.WOLF_GEAR_EXPANDED;
    private static final Identifier GENERIC_TRIM = Identifier.fromNamespaceAndPath(WOLF_GEAR, "generic");

    private WolfArmorAppearance() {
    }

    static @Nullable ArmorTrim renderTrim(ResourceManager resources, ArmorTrim trim, ResourceKey<EquipmentAsset> asset,
            ItemStack stack) {
        Identifier id = asset.identifier();
        if (!id.getNamespace().equals(WOLF_GEAR) || !stack.is(StandKind.WOLF_GEAR_ARMOR)
                || !Services.PLATFORM.isModLoaded(WOLF_GEAR)) {
            return trim;
        }
        if (resources.getResource(Palette.ID_CONVERTER.idToFile(trim.material().value().paletteId())).isEmpty()) {
            return null;
        }
        TrimPattern pattern = trim.pattern().value();
        Identifier original = pattern.assetId();
        Identifier wolfPattern = Identifier.fromNamespaceAndPath(WOLF_GEAR, original.getNamespace() + "/" + original.getPath());
        if (!hasTrimTexture(resources, wolfPattern)) {
            if (!hasTrimTexture(resources, GENERIC_TRIM)) {
                return null;
            }
            wolfPattern = GENERIC_TRIM;
        }
        // Match the live wolf's render asset without replacing the pattern on the stored item.
        return new ArmorTrim(trim.material(), Holder.direct(new TrimPattern(wolfPattern, pattern.description(), pattern.decal())));
    }

    private static boolean hasTrimTexture(ResourceManager resources, Identifier pattern) {
        Identifier texture = pattern.withPath(path -> LayerType.WOLF_BODY.trimAssetPrefix() + "/" + path);
        return resources.getResource(EquipmentAppearance.textureFile(texture)).isPresent();
    }

    static void submitCracks(SubmitNodeCollector nodes, int order, Model.Simple model, PoseStack poses, int light, ItemStack stack) {
        Identifier cracks = switch (Crackiness.WOLF_ARMOR.byDamage(stack)) {
            case NONE -> null;
            case LOW -> Identifier.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_low.png");
            case MEDIUM -> Identifier.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_medium.png");
            case HIGH -> Identifier.withDefaultNamespace("textures/entity/wolf/wolf_armor_crackiness_high.png");
        };
        if (cracks != null) {
            // Submit wear after the equipment layers, including trim and glint.
            EquipmentAppearance.submitLayer(nodes, order, model, poses, RenderTypes.wolfArmorCracks(cracks), light, -1, null);
        }
    }
}
