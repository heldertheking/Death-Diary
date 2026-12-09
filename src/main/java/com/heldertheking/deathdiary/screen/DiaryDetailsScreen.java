package com.heldertheking.deathdiary.screen;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DiaryDetailsScreen extends Screen {
    private static final int VIEW_TOP = 33;
    private static final int FOOTER_HEIGHT = 33;
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd MMM HH:mm").withZone(ZoneId.systemDefault());
    private static final Identifier LIST_BACKGROUND =
            Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    private final Screen parent;
    private final DiaryEntry entry;

    public DiaryDetailsScreen(Screen parent, DiaryEntry entry) {
        super(Component.literal("Death Diary Details"));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        // Setup Heading
        StringWidget heading = new StringWidget(title, font);
        heading.setPosition((width - heading.getWidth()) / 2, 12);
        addRenderableWidget(heading);

        // TODO: Draw actually data regarding death.
        StringWidget date = new StringWidget(Component.literal(TIME.format(entry.timestamp())), font);
        date.setPosition((width - date.getWidth()) / 2, VIEW_TOP + 8);
        addRenderableWidget(date);

        // Create "Done" button
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
                .bounds(width / 2 - 100, height - 26, 200, 20)
                .build());
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
        if (parent != null) {
            parent.setFocused(null);
        }
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int bottom = height - FOOTER_HEIGHT;

        // darker middle area
        graphics.blit(RenderPipelines.GUI_TEXTURED, LIST_BACKGROUND,
                0, VIEW_TOP, 0, 0, width, bottom - VIEW_TOP, 32, 32);

        // separators
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_HEADER_SEPARATOR,
                0, VIEW_TOP - 2, 0, 0, width, 2, 32, 2);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_FOOTER_SEPARATOR,
                0, bottom, 0, 0, width, 2, 32, 2);
    }
}