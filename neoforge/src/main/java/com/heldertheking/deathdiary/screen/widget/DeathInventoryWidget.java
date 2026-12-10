package com.heldertheking.deathdiary.screen.widget;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public class DeathInventoryWidget extends AbstractWidget {

    public static final int SLOT_SIZE = 18;
    public static final int SECTION_GAP = 6;
    public static final int WIDTH = 9 * SLOT_SIZE;                 // 162px
    public static final int HEIGHT = (5 * SLOT_SIZE) + (2 * SECTION_GAP); // 102px

    private final Map<Integer, ItemStack> items = new HashMap<>();
    private final List<SlotEntry> slots = new ArrayList<>(41);

    private record SlotEntry(int index, int relX, int relY) {}

    public DeathInventoryWidget(int x, int y) {
        this(x, y, Map.of());
    }

    public DeathInventoryWidget(int x, int y, Map<Integer, ItemStack> initialItems) {
        super(x, y, WIDTH, HEIGHT, Component.empty());
        this.active = false; // Prevents click sounds and focus stealing
        if (initialItems != null) {
            this.items.putAll(initialItems);
        }
        this.buildLayout();
    }

    private void buildLayout() {
        this.slots.clear();
        int currentY = 0;

        // Top Row: [B][L][C][H]        [O]
        // Vanilla PlayerInventory indices: 36=Boots, 37=Leggings, 38=Chestplate, 39=Helmet, 40=Offhand
        this.slots.add(new SlotEntry(36, 0, currentY)); // Boots
        this.slots.add(new SlotEntry(37, SLOT_SIZE, currentY)); // Leggings
        this.slots.add(new SlotEntry(38, 2 * SLOT_SIZE, currentY)); // Chestplate
        this.slots.add(new SlotEntry(39, 3 * SLOT_SIZE, currentY)); // Helmet
        this.slots.add(new SlotEntry(40, 8 * SLOT_SIZE, currentY)); // Offhand

        currentY += SLOT_SIZE + SECTION_GAP;

        // Main Inventory: 3x9 grid (Indices 9..35)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = 9 + (row * 9) + col;
                this.slots.add(new SlotEntry(index, col * SLOT_SIZE, currentY + (row * SLOT_SIZE)));
            }
        }

        currentY += (3 * SLOT_SIZE) + SECTION_GAP;

        // Hotbar: 1x9 grid (Indices 0..8)
        for (int col = 0; col < 9; col++) {
            this.slots.add(new SlotEntry(col, col * SLOT_SIZE, currentY));
        }
    }

    public void setStack(int index, ItemStack stack) {
        this.items.put(index, stack == null ? ItemStack.EMPTY : stack);
    }

    public void setStacks(Map<Integer, ItemStack> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.putAll(newItems);
        }
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        ItemStack hoveredStack = ItemStack.EMPTY;

        for (SlotEntry slot : this.slots) {
            int slotX = this.getX() + slot.relX();
            int slotY = this.getY() + slot.relY();
            ItemStack stack = this.items.getOrDefault(slot.index(), ItemStack.EMPTY);

            this.extractSlotBackground(graphics, slotX, slotY);

            if (!stack.isEmpty()) {
                graphics.item(stack, slotX + 1, slotY + 1);
                graphics.itemDecorations(font, stack, slotX + 1, slotY + 1);
            }

            if (isMouseOverSlot(mouseX, mouseY, slotX, slotY)) {
                graphics.fill(slotX + 1, slotY + 1, slotX + 17, slotY + 17, 0x80FFFFFF);
                if (!stack.isEmpty()) {
                    hoveredStack = stack;
                }
            }
        }

        if (!hoveredStack.isEmpty()) {
            graphics.setTooltipForNextFrame(font, hoveredStack, mouseX, mouseY);
        }
    }

    private void extractSlotBackground(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + 17, y + 1, 0xFF373737);       // Top border
        graphics.fill(x, y, x + 1, y + 17, 0xFF373737);       // Left border
        graphics.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF); // Bottom highlight
        graphics.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF); // Right highlight
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);  // Inner fill
    }

    private static boolean isMouseOverSlot(int mouseX, int mouseY, int slotX, int slotY) {
        return mouseX >= slotX && mouseX < slotX + SLOT_SIZE
                && mouseY >= slotY && mouseY < slotY + SLOT_SIZE;
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        // Purely decorative widget; no narration needed
    }
}