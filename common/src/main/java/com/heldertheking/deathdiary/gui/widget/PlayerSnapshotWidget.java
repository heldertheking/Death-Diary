package com.heldertheking.deathdiary.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;

import java.util.function.Supplier;

public class PlayerSnapshotWidget extends AbstractWidget {
    private final Supplier<? extends LivingEntity> entitySupplier;
    private final float yOffset;
    private final int scale;

    public PlayerSnapshotWidget(int x, int y, int width, int height, int scale, float yOffset, Supplier<? extends LivingEntity> entitySupplier) {
        super(x, y, width, height, Component.empty());
        this.entitySupplier = entitySupplier;
        this.yOffset = yOffset;
        this.scale = scale;
        this.active = false;
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        LivingEntity entity = this.entitySupplier.get();
        if (entity == null) return;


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

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        // Purely decorative widget; no narration needed
    }

}
