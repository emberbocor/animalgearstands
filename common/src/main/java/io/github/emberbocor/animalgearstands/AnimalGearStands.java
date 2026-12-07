package io.github.emberbocor.animalgearstands;

import net.minecraft.resources.ResourceLocation;

public final class AnimalGearStands {
    public static final String MODID = "animalgearstands";
    public static final String WOLF_GEAR_EXPANDED = "wolfgearexpanded";

    private AnimalGearStands() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
