package com.heldertheking.deathdiary.gui.widget;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventorySnapshotWidget extends AbstractWidget {
    private static final int INVENTORY_SLOT_SIZE = 18;
    private static final int INVENTORY_SECTION_GAP = 6;

    private static final int INVENTORY_WIDTH = 9 * INVENTORY_SLOT_SIZE;
    private static final int INVENTORY_HEIGHT = (5 * INVENTORY_SLOT_SIZE) + (2 * INVENTORY_SECTION_GAP);

    // Armor and offhand slots
    public static final Identifier INVENTORY_SLOT_EMPTY_HELMET = Identifier.withDefaultNamespace("container/slot/helmet");
    public static final Identifier INVENTORY_SLOT_EMPTY_CHESTPLATE = Identifier.withDefaultNamespace("container/slot/chestplate");
    public static final Identifier INVENTORY_SLOT_EMPTY_LEGGINGS = Identifier.withDefaultNamespace("container/slot/leggings");
    public static final Identifier INVENTORY_SLOT_EMPTY_BOOTS = Identifier.withDefaultNamespace("container/slot/boots");
    public static final Identifier INVENTORY_SLOT_EMPTY_SHIELD = Identifier.withDefaultNamespace("container/slot/shield");

    private final Map<Integer, ItemStack> inventory = new HashMap<>();
    private final List<SlotEntry> slots = new ArrayList<>();

    private record SlotEntry(int index, int relX, int relY, @Nullable Identifier background) {}

    public InventorySnapshotWidget(int x, int y, @NotNull Map<Integer, ItemStack> initial) {
        super(x, y, INVENTORY_WIDTH, INVENTORY_HEIGHT, Component.empty());
        this.active = false; // Precents click sounds and focus stealing

        if (!initial.isEmpty()) this.inventory.putAll(initial);

        this.buildLayout();
    }

    private void buildLayout() {}
}
