package com.heldertheking.deathdiary.recorder;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class InventoryRecorder {
    private static final List<ItemStack> lastStacks = new ArrayList<>();

    public static void tick() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive()) return;

        lastStacks.clear();
        player.getInventory().iterator()
                .forEachRemaining(lastStacks::add);
    }

    // Empty if nothing has been recorded since the last reset
    public static Optional<DiaryEntry.InventorySnapshot> snapshot() {
        if (lastStacks.isEmpty()) return Optional.empty();

        List<DiaryEntry.InventorySnapshot.Slot> slots = new ArrayList<>();
        for (int i = 0; i < lastStacks.size(); i++) {
            ItemStack stack = lastStacks.get(i);
            if (stack.isEmpty()) continue;

            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            slots.add(new DiaryEntry.InventorySnapshot.Slot(id, stack.getCount(), i));
        }
        return Optional.of(new DiaryEntry.InventorySnapshot(slots));
    }

    public static void reset() {
        lastStacks.clear();
    }
}