package io.github.emberbocor.animalgearstands.block;

import com.mojang.serialization.Codec;

import io.github.emberbocor.animalgearstands.AnimalGearStands;
import io.github.emberbocor.animalgearstands.platform.Services;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;

public enum StandKind implements StringRepresentable {
    WOLF_ARMOR("wolf_armor_stand"),
    HORSE_ARMOR("horse_armor_stand"),
    SADDLE("saddle_stand");

    public static final Codec<StandKind> CODEC = StringRepresentable.fromEnum(StandKind::values);
    public static final TagKey<Item> WOLF_GEAR_ARMOR = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(AnimalGearStands.WOLF_GEAR_EXPANDED, "wolf_armor"));

    private final String id;

    StandKind(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }

    public boolean accepts(ItemStack stack) {
        return switch (this) {
            case WOLF_ARMOR -> stack.is(Items.WOLF_ARMOR)
                    || (Services.PLATFORM.isModLoaded(AnimalGearStands.WOLF_GEAR_EXPANDED)
                        && stack.is(WOLF_GEAR_ARMOR) && isBodyArmorFor(stack, EntityTypes.WOLF));
            case HORSE_ARMOR -> isBodyArmorFor(stack, EntityTypes.HORSE);
            case SADDLE -> stack.is(Items.SADDLE);
        };
    }

    private static boolean isBodyArmorFor(ItemStack stack, EntityType<?> target) {
        Equippable equipment = stack.get(DataComponents.EQUIPPABLE);
        return equipment != null && equipment.slot() == EquipmentSlot.BODY && equipment.assetId().isPresent()
                && equipment.allowedEntities().isPresent()
                && equipment.canBeEquippedBy(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(target));
    }
}
