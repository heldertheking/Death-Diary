package com.heldertheking.deathdiary;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(value = DeathDiary.MODID, dist = Dist.CLIENT)
public class DeathDiary {
    public static final String MODID = Constants.MOD_ID;
    public static final Logger LOGGER = LogUtils.getLogger();

    public DeathDiary(IEventBus modEventBus, ModContainer modContainer) {
    }
}
