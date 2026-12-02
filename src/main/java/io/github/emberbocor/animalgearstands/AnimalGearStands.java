package io.github.emberbocor.animalgearstands;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(AnimalGearStands.MODID)
public class AnimalGearStands {
    public static final String MODID = "animalgearstands";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AnimalGearStands(IEventBus modEventBus, ModContainer modContainer) {
    }
}
