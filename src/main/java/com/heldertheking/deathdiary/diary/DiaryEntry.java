package com.heldertheking.deathdiary.diary;

import com.google.gson.JsonElement;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record DiaryEntry(
        Instant timestamp,
        Location location,
        JsonElement message,
        String cause,
        InventorySnapshot inventory,
        @Nullable PlayerSnapshot player // null for entries written before this field existed
) {

    public record Location(int x, int y, int z, String dimension) {
        public static Location of(int x, int y, int z, String dimension) {
            return new Location(x, y, z, dimension);
        }
    }

    public record InventorySnapshot(List<Slot> slots) {
        public InventorySnapshot {
            slots = List.copyOf(slots);
        }

        /** components are opaque JSON written by the recorder; null for old entries or items without components. */
        public record Slot(String itemId, int count, int slotNumber, @Nullable JsonElement components) {
            public Slot(String itemId, int count, int slotNumber) {
                this(itemId, count, slotNumber, null);
            }
        }
    }

    /** Same idea as Slot, but not tied to an inventory index. */
    public record ItemData(String itemId, int count, @Nullable JsonElement components) {
    }

    public record PlayerSnapshot(
            UUID uuid,
            String name,
            @Nullable String skinValue,      // base64 textures property, if available
            @Nullable String skinSignature,
            float bodyYaw,
            float headYaw,
            float pitch,
            String pose,                     // "STANDING", "CROUCHING", ...
            boolean leftHanded,
            int modelParts,
            Map<String, ItemData> equipment  // "head", "chest", "legs", "feet", "mainhand", "offhand"
    ) {
        public PlayerSnapshot {
            equipment = Map.copyOf(equipment);
        }
    }
}