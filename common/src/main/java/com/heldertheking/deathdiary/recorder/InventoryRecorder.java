package com.heldertheking.deathdiary.recorder;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.StackCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import org.jspecify.annotations.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class InventoryRecorder {
    private static List<ItemStack> lastStacks = List.of();
    private static HolderLookup.@Nullable Provider lastRegistries;

    public static void tick() {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive()) return;

        lastRegistries = player.registryAccess();
        Inventory inventory = player.getInventory();
        // Replace lastStacks with current Inventory
        lastStacks = IntStream.range(0, inventory.getContainerSize())
                .mapToObj(i -> inventory.getItem(i).copy()) // copy: live is mutable
                .toList();
    }

    public static Optional<DiaryEntry.InventorySnapshot> snapshot() {
        if (lastStacks.isEmpty() || lastRegistries == null) return Optional.empty();

        var snapshot = new DiaryEntry.InventorySnapshot(
                IntStream.range(0, lastStacks.size())
                        .filter(index -> !lastStacks.get(index).isEmpty())
                        .mapToObj(index -> mapToSlot(lastStacks.get(index), index, lastRegistries))
                        .toList()
        );
        return Optional.of(snapshot);
    }

    public static void reset() {
        lastStacks = List.of();
    }

    private static DiaryEntry.InventorySnapshot.Slot mapToSlot(ItemStack stack, int index, @NotNull HolderLookup.Provider provider) {
        return new DiaryEntry.InventorySnapshot.Slot(
                index,
                StackCodec.encode(stack, provider)
        );
    }
}
