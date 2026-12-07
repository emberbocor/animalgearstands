package io.github.emberbocor.animalgearstands.client;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.EquipmentClientInfo.Layer;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.AtlasIds;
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
    private final Map<ResourceKey<EquipmentAsset>, EquipmentClientInfo> assets = new HashMap<>();

    EquipmentAppearance(ResourceManager resources) {
        this.resources = resources;
    }

    void submit(LayerType type, Model.Simple model, ItemStack stack, PoseStack poses, SubmitNodeCollector nodes, int light) {
        Equippable equipment = stack.get(DataComponents.EQUIPPABLE);
        if (equipment == null || equipment.assetId().isEmpty()) {
            return;
        }
        ResourceKey<EquipmentAsset> asset = equipment.assetId().orElseThrow();
        List<Layer> layers = this.assets.computeIfAbsent(asset, this::loadAsset).getLayers(type);
        if (layers.isEmpty()) {
            return;
        }
        int dye = DyedItemColor.getOrDefault(stack, 0);
        boolean glint = stack.hasFoil();
        int order = 1;
        for (Layer layer : layers) {
            int color = layer.dyeable().map(properties -> dye != 0 ? dye
                    : properties.colorWhenUndyed().map(ARGB::opaque).orElse(0)).orElse(-1);
            if (color == 0) {
                continue;
            }
            submitLayer(nodes, order++, model, poses, RenderTypes.armorCutoutNoCull(layer.getTextureLocation(type)), light, color, null);
            if (glint) {
                submitLayer(nodes, order++, model, poses, RenderTypes.armorEntityGlint(), light, color, null);
                glint = false;
            }
        }
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim != null && type != LayerType.HORSE_SADDLE) {
            TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.ARMOR_TRIMS);
            TextureAtlasSprite sprite = type == LayerType.WOLF_BODY
                    ? WolfArmorAppearance.trimSprite(atlas, trim, asset, stack)
                    : atlas.getSprite(trim.layerAssetId(type.trimAssetPrefix(), asset));
            if (sprite != atlas.missingSprite()) {
                submitLayer(nodes, order++, model, poses, Sheets.armorTrimsSheet(trim.pattern().value().decal()), light, -1, sprite);
            }
        }
        if (type == LayerType.WOLF_BODY) {
            WolfArmorAppearance.submitCracks(nodes, order, model, poses, light, stack);
        }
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
            int light, int color, @Nullable TextureAtlasSprite sprite) {
        nodes.order(order).submitModel(model, Unit.INSTANCE, poses, renderType, light, OverlayTexture.NO_OVERLAY,
                color, sprite, 0, null);
    }
}
