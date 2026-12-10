package com.heldertheking.deathdiary.gui.screen;

import net.minecraft.resources.Identifier;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DiaryDetailsViewScreen {
    // TODO: Rename variables for more fitting name
    private static final int VIEW_TOP_MARGIN = 33;
    private static final int FOOTER_HEIGHT = 33;
    private static final int WIDGET_GAP = 12;

    // Constant for the PlayerSnapshotWidget
    private static final int PLAYER_SNAPSHOT_HEIGHT = 102;
    private static final int PLAYER_SNAPSHOT_WIDTH = PLAYER_SNAPSHOT_HEIGHT * 7 / 10; // Keeps 7/10 Aspect-ration like in inventory
    private static final int PLAYER_SNAPSHOT_SCALE = Math.round(PLAYER_SNAPSHOT_HEIGHT * 0.43F);

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM HH:mm")
            .withZone(ZoneId.systemDefault());
    private static final Identifier GUI_LIST_BACKGROUND_TEXTURE = Identifier
            .withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    // Screen Parameters

}
