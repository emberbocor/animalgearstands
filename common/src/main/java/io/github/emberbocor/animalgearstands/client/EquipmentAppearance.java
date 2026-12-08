package io.github.emberbocor.animalgearstands.client;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.EquipmentClientInfo.Layer;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.client.resources.palette.PalettedTextureManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

final class EquipmentAppearance {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final FileToIdConverter EQUIPMENT_FILES = FileToIdConverter.json("equipment");

    private final ResourceManager resources;
    private final PalettedTextureManager palettedTextures;
    private final Map<ResourceKey<EquipmentAsset>, EquipmentClientInfo> assets = new HashMap<>();

    EquipmentAppearance(ResourceManager resources, PalettedTextureManager palettedTextures) {
        this.resources = resources;
        this.palettedTextures = palettedTextures;
    }

    void submit(LayerType type, Model.Simple model, ItemStack stack, PoseStack poses, SubmitNodeCollector nodes, int light) {
        Equippable equipment = stack.get(DataComponents.EQUIPPABLE);
        if (equipment == null || equipment.assetId().isEmpty()) {
            return;
        }
        ResourceKey<EquipmentAsset> asset = equipment.assetId().orElseThrow();
        EquipmentClientInfo info = this.assets.computeIfAbsent(asset, this::loadAsset);
        List<Layer> layers = info.getLayers(type);
        if (layers.isEmpty()) {
            return;
        }
        int dye = DyedItemColor.getOrDefault(stack, 0);
        RenderTrim trim = this.resolveTrim(type, asset, info, stack);
        boolean hasFoil = stack.hasFoil();
        boolean shaderGlint = hasFoil && trim == null;
        int order = 1;
        for (Layer layer : layers) {
            int color = layer.dyeable().map(properties -> dye != 0 ? dye
                    : properties.colorWhenUndyed().map(ARGB::opaque).orElse(0)).orElse(-1);
            if (color == 0) {
                continue;
            }
            Identifier texture = layer.getTextureLocation(type);
            RenderType renderType = shaderGlint ? RenderTypes.armorCutoutNoCullGlint(texture) : RenderTypes.armorCutoutNoCull(texture);
            submitLayer(nodes, order++, model, poses, renderType, light, color, null);
            shaderGlint = false;
        }
        if (trim != null) {
            submitLayer(nodes, order++, model, poses, RenderTypes.armorTrim(trim.texture(), trim.decal()), light, -1, trim.mapping());
            if (hasFoil) {
                submitLayer(nodes, order++, model, poses, RenderTypes.trimmedArmorGlint(), light, -1, null);
            }
        }
        if (type == LayerType.WOLF_BODY) {
            WolfArmorAppearance.submitCracks(nodes, order, model, poses, light, stack);
        }
    }

    private @Nullable RenderTrim resolveTrim(LayerType type, ResourceKey<EquipmentAsset> asset, EquipmentClientInfo info,
            ItemStack stack) {
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim == null || type == LayerType.HORSE_SADDLE) {
            return null;
        }
        if (type == LayerType.WOLF_BODY) {
            trim = WolfArmorAppearance.renderTrim(this.resources, trim, asset, stack);
            if (trim == null) {
                return null;
            }
        }

        Identifier pattern = trim.pattern().value().assetId();
        Identifier palette = trim.material().value().paletteId();
        for (EquipmentClientInfo.TrimOverride override : info.trimOverrides()) {
            if (override.predicate().matches(trim)) {
                pattern = override.textureId().orElse(pattern);
                palette = override.paletteId().orElse(null);
                break;
            }
        }
        Identifier mask = pattern.withPath(path -> type.trimAssetPrefix() + "/" + path);
        Identifier file = textureFile(mask);
        if (this.resources.getResource(file).isEmpty()) {
            return null;
        }
        PalettedTextureManager.Handle mapping = palette == null ? null : this.palettedTextures.getOrPrepare(mask, palette);
        return new RenderTrim(mapping == null ? file : mapping.textureLocation(), mapping, trim.pattern().value().decal());
    }

    static Identifier textureFile(Identifier texture) {
        return texture.withPath(path -> "textures/" + path + ".png");
    }

    // Block-entity renderer contexts do not expose the entity equipment manager. Use the same resource and codec.
    // The renderer and this cache are recreated at resource reload.
    private EquipmentClientInfo loadAsset(ResourceKey<EquipmentAsset> asset) {
        Identifier path = EQUIPMENT_FILES.idToFile(asset.identifier());
        var resource = this.resources.getResource(path);
        if (resource.isPresent()) {
            try (var reader = resource.orElseThrow().openAsReader()) {
                return EquipmentClientInfo.CODEC.parse(JsonOps.INSTANCE, GsonHelper.parse(reader)).resultOrPartial(
                        error -> LOGGER.warn("Could not read stand equipment asset {}: {}", path, error))
                        .orElse(EquipmentAssetManager.MISSING);
            } catch (IOException | JsonParseException exception) {
                LOGGER.warn("Could not read stand equipment asset {}", path, exception);
            }
        }
        return EquipmentAssetManager.MISSING;
    }

    static void submitLayer(SubmitNodeCollector nodes, int order, Model.Simple model, PoseStack poses, RenderType renderType,
            int light, int color, PalettedTextureManager.@Nullable Handle mapping) {
        nodes.order(order).submitModel(model, Unit.INSTANCE, poses, renderType, light, OverlayTexture.NO_OVERLAY,
                color, mapping, 0);
    }

    private record RenderTrim(Identifier texture, PalettedTextureManager.@Nullable Handle mapping, boolean decal) {
    }
}
