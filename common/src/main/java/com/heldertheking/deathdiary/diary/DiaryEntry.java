package com.heldertheking.deathdiary.diary;

import com.google.gson.JsonElement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public record DiaryEntry(
        Instant timestamp, Location location,
        JsonElement message, String cause,
        InventorySnapshot inventory,
        PlayerSnapshot player
) {
    public record Location(int x, int y, int z, String dimension) {
        public static Location of(int x, int y, int z, String dimension) {
            return new Location(x, y, z, dimension);
        }

        public static Location from(BlockPos pos, String dimension) {
            return new Location(pos.getX(), pos.getY(), pos.getZ(), dimension);
        }
    }

    // components may be null if item has none
    public record ItemData(String id, int count, @Nullable JsonElement components) {
    }

    public record InventorySnapshot(Collection<Slot> slots) {
        public record Slot(int slot, ItemData item) {
        }
    }

    public record PlayerSnapshot(
            UUID uuid, String name,
            @Nullable String skinValue, // base64 texture properties
            @Nullable String skinSignature,
            float bodyYaw,
            float headYaw,
            float pitch,
            String pose, // "STANDING", "CROUCHING"
            boolean leftHanded,
            int modelParts,
            Map<EquipmentSlot, ItemData> equipment
    ) {
        public enum EquipmentSlot {
            EQUIPMENT_SLOT_HEAD,
            EQUIPMENT_SLOT_CHEST,
            EQUIPMENT_SLOT_LEGS,
            EQUIPMENT_SLOT_FEET,
            EQUIPMENT_SLOT_MAINHAND,
            EQUIPMENT_SLOT_OFFHAND,
        }

        public PlayerSnapshot {
            equipment = Map.copyOf(equipment);
        }
    }
}
