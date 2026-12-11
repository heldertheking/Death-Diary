package com.heldertheking.deathdiary.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class TombstoneCard extends AbstractButton {
    private static final int TOMBSTONE_CARD_WIDTH = 48;
    private static final int TOMBSTONE_CARD_HEIGHT = 72;

    private final Identifier sprite;
    private final Runnable action;

    private int clipTop = 0;
    private int clipBottom = Integer.MAX_VALUE;

    public TombstoneCard(int x, int y, int width, int height, Component label, Identifier sprite, Runnable action) {
        super(x, y, width, height, label);
        this.sprite = sprite;
        this.action = action;
    }

    public void setClip(int top, int bottom) {
        clipTop = top;
        clipBottom = bottom;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseY >= clipTop && mouseY < clipBottom && super.isMouseOver(mouseX, mouseY);
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = getX();
        int y = getY();
        boolean hovered = isHoveredOrFocused();

        // glassy background: slightly darker than backdrop at rest, slightly lighter on hover
        graphics.fill(x, y, x + width, y + height, hovered ? 0x20FFFFFF : 0x38000000);

        // dark outer and light inner bevel line
        graphics.outline(x, y, width, height, 0xBF000000);
        graphics.outline(x + 1, y + 1, width - 2, height - 2, hovered ? 0x55FFFFFF : 0x26FFFFFF);

        // sprite at its real size on top, date underneath
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite,
                x + (width - TOMBSTONE_CARD_WIDTH) / 2, y + 4, TOMBSTONE_CARD_WIDTH, TOMBSTONE_CARD_HEIGHT);
        graphics.centeredText(Minecraft.getInstance().font, getMessage(),
                x + width / 2, y + height - 11, 0xFFFFFFFF);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
