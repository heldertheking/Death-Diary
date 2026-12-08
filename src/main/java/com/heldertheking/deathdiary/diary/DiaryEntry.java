package com.heldertheking.deathdiary.diary;

import com.google.gson.JsonElement;
import net.minecraft.core.BlockPos;

import java.time.Instant;
import java.util.List;

public record DiaryEntry(Instant timestamp, Location location, JsonElement message, String cause, InventorySnapshot inventory) {
    public record Location(int x, int y, int z, String dimension) {
        public static Location of(BlockPos pos, String dimension) {
            return new Location(pos.getX(), pos.getY(), pos.getZ(), dimension);
        }
    }

    public record InventorySnapshot(List<Slot> slots) {
        public InventorySnapshot {
            slots = List.copyOf(slots);
        }

        public record Slot(String itemId, int count, int slotNumber) {
        }
    }
}