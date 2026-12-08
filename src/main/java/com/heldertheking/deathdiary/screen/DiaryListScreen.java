package com.heldertheking.deathdiary.screen;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class DiaryListScreen extends Screen {
    private final Screen parent;

    public DiaryListScreen(Screen parent) {
        super(Component.literal("Death Diary"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        StringWidget heading = new StringWidget(title, font);
        heading.setPosition((width - heading.getWidth()) / 2, 12);
        addRenderableWidget(heading);

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(width / 2 - 100, height - 26, 200, 20) // use your Y here
                .build());
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
        parent.setFocused(null);
    }
}