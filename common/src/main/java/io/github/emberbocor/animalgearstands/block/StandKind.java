package io.github.emberbocor.animalgearstands.block;

import com.mojang.serialization.Codec;

import io.github.emberbocor.animalgearstands.AnimalGearStands;
import io.github.emberbocor.animalgearstands.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum StandKind implements StringRepresentable {
    WOLF_ARMOR("wolf_armor_stand"),
    HORSE_ARMOR("horse_armor_stand"),
    SADDLE("saddle_stand");

    public static final Codec<StandKind> CODEC = StringRepresentable.fromEnum(StandKind::values);
    public static final TagKey<Item> WOLF_GEAR_ARMOR = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(AnimalGearStands.WOLF_GEAR_EXPANDED, "wolf_armor"));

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
                    || (stack.getItem() instanceof AnimalArmorItem armor
                        && armor.getBodyType() == AnimalArmorItem.BodyType.CANINE
                        && stack.is(WOLF_GEAR_ARMOR)
                        && Services.PLATFORM.isModLoaded(AnimalGearStands.WOLF_GEAR_EXPANDED));
            case HORSE_ARMOR -> stack.getItem() instanceof AnimalArmorItem armor
                    && armor.getBodyType() == AnimalArmorItem.BodyType.EQUESTRIAN;
            case SADDLE -> stack.is(Items.SADDLE);
        };
    }
}
