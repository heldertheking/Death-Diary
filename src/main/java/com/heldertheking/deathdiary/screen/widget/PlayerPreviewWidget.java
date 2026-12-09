package com.heldertheking.deathdiary.screen.widget;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;

public class PlayerPreviewWidget extends AbstractWidget {

    private final Supplier<? extends LivingEntity> entitySupplier;
    private int scale;
    private float yOffset;

    /**
     * Renders the local client player inside the given bounds.
     */
    public PlayerPreviewWidget(int x, int y, int width, int height, int scale) {
        this(x, y, width, height, scale, 0.0625F, () -> Minecraft.getInstance().player);
    }

    /**
     * Renders any supplied LivingEntity (local player, fake player, or preview mob).
     */
    public PlayerPreviewWidget(
            int x,
            int y,
            int width,
            int height,
            int scale,
            float yOffset,
            Supplier<? extends LivingEntity> entitySupplier
    ) {
        super(x, y, width, height, Component.empty());
        this.scale = scale;
        this.yOffset = yOffset;
        this.entitySupplier = entitySupplier;
        this.active = false; // Prevents click sounds and focus stealing
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        LivingEntity entity = this.entitySupplier.get();
        if (entity == null) {
            return;
        }

        InventoryScreen.extractEntityInInventoryFollowsMouse(
                graphics,
                this.getX(),
                this.getY(),
                this.getRight(),
                this.getBottom(),
                this.scale,
                this.yOffset,
                (float) mouseX,
                (float) mouseY,
                entity
        );
    }

    public void setScale(int scale) {
        this.scale = scale;
    }

    public void setYOffset(float yOffset) {
        this.yOffset = yOffset;
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        // Purely decorative widget; no narration needed
    }
}