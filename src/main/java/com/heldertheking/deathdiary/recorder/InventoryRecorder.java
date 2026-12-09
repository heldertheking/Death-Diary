package com.heldertheking.deathdiary.recorder;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class InventoryRecorder {
    private static List<ItemStack> lastStacks = List.of();
    private static HolderLookup.Provider lastRegistries;

    public static void tick() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive()) return;

        lastRegistries = player.registryAccess();
        Inventory inv = player.getInventory();
        lastStacks = IntStream.range(0, inv.getContainerSize())
                .mapToObj(i -> inv.getItem(i).copy()) // copy: live stacks are mutable
                .toList();
    }

    public static Optional<DiaryEntry.InventorySnapshot> snapshot() {
        if (lastStacks.isEmpty() || lastRegistries == null) return Optional.empty();

        return Optional.of(new DiaryEntry.InventorySnapshot(
                IntStream.range(0, lastStacks.size())
                        .filter(i -> !lastStacks.get(i).isEmpty())
                        .mapToObj(i -> {
                            DiaryEntry.ItemData data = StackEncoder.encode(lastStacks.get(i), lastRegistries);
                            return new DiaryEntry.InventorySnapshot.Slot(data.itemId(), data.count(), i, data.components());
                        })
                        .toList()));
    }

    public static void reset() {
        lastStacks = List.of();
    }
}