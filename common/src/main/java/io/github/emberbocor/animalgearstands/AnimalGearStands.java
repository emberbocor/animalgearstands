package io.github.emberbocor.animalgearstands;

import net.minecraft.resources.Identifier;

public final class AnimalGearStands {
    public static final String MODID = "animalgearstands";
    public static final String WOLF_GEAR_EXPANDED = "wolfgearexpanded";

    private AnimalGearStands() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
