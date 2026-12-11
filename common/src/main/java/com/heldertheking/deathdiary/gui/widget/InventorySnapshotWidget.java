package com.heldertheking.deathdiary.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventorySnapshotWidget extends AbstractWidget {
    private static final int INVENTORY_SLOT_SIZE = 18;
    private static final int INVENTORY_SECTION_GAP = 6;

    public static final int INVENTORY_WIDTH = 9 * INVENTORY_SLOT_SIZE;
    public static final int INVENTORY_HEIGHT = (5 * INVENTORY_SLOT_SIZE) + (2 * INVENTORY_SECTION_GAP);

    // Armor and offhand slots
    private static final Identifier INVENTORY_SLOT_EMPTY_HELMET = Identifier.withDefaultNamespace("container/slot/helmet");
    private static final Identifier INVENTORY_SLOT_EMPTY_CHESTPLATE = Identifier.withDefaultNamespace("container/slot/chestplate");
    private static final Identifier INVENTORY_SLOT_EMPTY_LEGGINGS = Identifier.withDefaultNamespace("container/slot/leggings");
    private static final Identifier INVENTORY_SLOT_EMPTY_BOOTS = Identifier.withDefaultNamespace("container/slot/boots");
    private static final Identifier INVENTORY_SLOT_EMPTY_SHIELD = Identifier.withDefaultNamespace("container/slot/shield");

    private final Map<Integer, ItemStack> inventory = new HashMap<>();
    private final List<SlotEntry> slots = new ArrayList<>();

    private record SlotEntry(int index, int relX, int relY, @Nullable Identifier background) {
        public SlotEntry(int index, int relX, int relY) {
            this(index, relX, relY, null);
        }
    }

    public InventorySnapshotWidget(int x, int y, @NotNull Map<Integer, ItemStack> initial) {
        super(x, y, INVENTORY_WIDTH, INVENTORY_HEIGHT, Component.empty());
        this.active = false; // Precents click sounds and focus stealing

        if (!initial.isEmpty()) this.inventory.putAll(initial);

        this.buildLayout();
    }

    private void buildLayout() {
        this.slots.clear();
        int currentY = 0;

        // Equipment and Offhand
        this.slots.add(new SlotEntry(36, 0, currentY, INVENTORY_SLOT_EMPTY_BOOTS));
        this.slots.add(new SlotEntry(37, INVENTORY_SLOT_SIZE, currentY, INVENTORY_SLOT_EMPTY_LEGGINGS));
        this.slots.add(new SlotEntry(38, 2 * INVENTORY_SLOT_SIZE, currentY, INVENTORY_SLOT_EMPTY_CHESTPLATE));
        this.slots.add(new SlotEntry(39, 3 * INVENTORY_SLOT_SIZE, currentY, INVENTORY_SLOT_EMPTY_HELMET));
        this.slots.add(new SlotEntry(40, 8 * INVENTORY_SLOT_SIZE, currentY, INVENTORY_SLOT_EMPTY_SHIELD));

        currentY += INVENTORY_SLOT_SIZE + INVENTORY_SECTION_GAP;

        // Main Inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = 9 + (row * 9) + col;
                this.slots.add(new SlotEntry(index, col * INVENTORY_SLOT_SIZE, currentY  + (row * INVENTORY_SLOT_SIZE)));
            }
        }

        currentY += (3 * INVENTORY_SLOT_SIZE) + INVENTORY_SECTION_GAP;

        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.slots.add(new SlotEntry(col, col * INVENTORY_SLOT_SIZE, currentY));
        }
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        ItemStack hoveredStack = ItemStack.EMPTY;

        for (SlotEntry slot : this.slots) {
            int slotX = this.getX() + slot.relX();
            int slotY = this.getY() + slot.relY();
            ItemStack stack = this.inventory.getOrDefault(slot.index(), ItemStack.EMPTY);

            this.extractSlotBackground(graphics, slotX, slotY);

            if (!stack.isEmpty()) {
                graphics.item(stack, slotX + 1, slotY + 1);
                graphics.itemDecorations(font, stack, slotX + 1, slotY + 1);
            } else if (slot.background() != null) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, slot.background(), slotX + 1, slotY + 1, 16, 16);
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
        return mouseX >= slotX && mouseX < slotX + INVENTORY_SLOT_SIZE
                && mouseY >= slotY && mouseY < slotY + INVENTORY_SLOT_SIZE;
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        // Purely decorative widget; no narration needed
    }
}
