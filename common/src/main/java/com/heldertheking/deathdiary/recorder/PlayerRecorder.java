package com.heldertheking.deathdiary.recorder;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.StackCodec;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PlayerRecorder {
    private static final Set<EquipmentSlot> TRACKED_SLOTS = Set.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    );
    private static @Nullable Snapshot lastSnapshot;

    public static void tick() {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive()) return;

        lastSnapshot = new Snapshot(
                player.getGameProfile(),
                player.yBodyRot,
                player.yHeadRot,
                player.getXRot(),
                player.getPose(),
                player.getMainArm() == HumanoidArm.LEFT,
                collectTrackedSlots(player),
                player.registryAccess()
        );
    }

    private static Map<EquipmentSlot, ItemStack> collectTrackedSlots(LocalPlayer player) {
        return TRACKED_SLOTS.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        slot -> player.getItemBySlot(slot).copy(),
                        (a, b) -> a,
                        () -> new EnumMap<>(EquipmentSlot.class)));
    }

    public static Optional<DiaryEntry.PlayerSnapshot> snapshot() {
        if (lastSnapshot == null) return Optional.empty();
        Optional<Property> skin = lastSnapshot.profile()
                .properties()
                .get("textures")
                .stream().findFirst();

        var snapshot = new DiaryEntry.PlayerSnapshot(
                lastSnapshot.profile().id(),
                lastSnapshot.profile().name(),
                skin.map(Property::value).orElse(null),
                skin.map(Property::signature).orElse(null),
                lastSnapshot.bodyYaw(),
                lastSnapshot.headYaw(),
                lastSnapshot.pitch(),
                lastSnapshot.pose.name(),
                lastSnapshot.leftHanded(),
                0x7F, // TODO: Real Skin layer from client options
                mapToEquipment(lastSnapshot)
        );
        return Optional.of(snapshot);
    }

    private static Map<DiaryEntry.PlayerSnapshot.EquipmentSlot, DiaryEntry.ItemData> mapToEquipment(Snapshot snapshot) {
        return snapshot.equipment()
                .entrySet().stream()
                .filter(e -> !e.getValue().isEmpty())
                .collect(Collectors.toMap(
                        e -> equipmentSlotToSlotName(e.getKey()),
                        e -> StackCodec.encode(e.getValue(), snapshot.registries())));
    }

    private static DiaryEntry.PlayerSnapshot.EquipmentSlot equipmentSlotToSlotName(EquipmentSlot slot) {
        return switch (slot) {
            case EquipmentSlot.HEAD -> DiaryEntry.PlayerSnapshot.EquipmentSlot.EQUIPMENT_SLOT_HEAD;
            case EquipmentSlot.CHEST -> DiaryEntry.PlayerSnapshot.EquipmentSlot.EQUIPMENT_SLOT_CHEST;
            case EquipmentSlot.LEGS -> DiaryEntry.PlayerSnapshot.EquipmentSlot.EQUIPMENT_SLOT_LEGS;
            case EquipmentSlot.FEET -> DiaryEntry.PlayerSnapshot.EquipmentSlot.EQUIPMENT_SLOT_FEET;
            case EquipmentSlot.MAINHAND -> DiaryEntry.PlayerSnapshot.EquipmentSlot.EQUIPMENT_SLOT_MAINHAND;
            case EquipmentSlot.OFFHAND -> DiaryEntry.PlayerSnapshot.EquipmentSlot.EQUIPMENT_SLOT_OFFHAND;
            default ->
                    throw new IllegalArgumentException("Player recorder found non player equipment slot " + slot.name()); // Should never occur
        };
    }

    public static void reset() {
        lastSnapshot = null;
    }


    private record Snapshot(
            GameProfile profile,
            float bodyYaw,
            float headYaw,
            float pitch,
            Pose pose,
            boolean leftHanded,
            Map<EquipmentSlot, ItemStack> equipment,
            HolderLookup.Provider registries
    ) {
    }
}
