package com.heldertheking.deathdiary;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class DeathDiaryKeyMappings {
    public static final KeyMapping.Category DEATH_DIARY_CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(DeathDiary.MODID, "category")
    );

    public static final KeyMapping OPEN_LIST_MAPPING = new KeyMapping(
            "key.deathdiary.open_list",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_F7,
            DEATH_DIARY_CATEGORY
    );

    public static final KeyMapping OPEN_LAST_DEATH_DETAILS_MAPPING = new KeyMapping(
            "key.deathdiary.open_last_death",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_F8,
            DEATH_DIARY_CATEGORY
    );
}
