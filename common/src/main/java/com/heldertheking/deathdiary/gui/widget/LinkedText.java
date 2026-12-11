package com.heldertheking.deathdiary.gui.widget;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class LinkedText extends AbstractButton {
    private final Component label;
    private final Runnable action;

    public LinkedText(int x, int y, Font font, Component label, Runnable action) {
        super(x, y, font.width(label), font.lineHeight, label);
        this.label = label;
        this.action = action;
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Component text = label.copy().withStyle(
                isHoveredOrFocused() ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY,
                ChatFormatting.UNDERLINE);
        graphics.text(Minecraft.getInstance().font, text, getX(), getY(), 0xFFFFFFFF);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}