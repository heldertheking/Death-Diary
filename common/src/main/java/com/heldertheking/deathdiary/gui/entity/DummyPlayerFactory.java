package com.heldertheking.deathdiary.gui.entity;

import com.google.common.collect.ImmutableMultimap;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.StackCodec;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;

import java.util.Optional;

public final class DummyPlayerFactory {
    public static Optional<DummyPlayer> create(DiaryEntry.PlayerSnapshot snapshot) {
        var level = Minecraft.getInstance().level;
        if (snapshot == null || level == null) return Optional.empty();

        DummyPlayer dummy = new DummyPlayer(level, profile(snapshot));
        dummy.setModelParts(snapshot.modelParts());

        Pose pose = "CROUCHING".equals(snapshot.pose()) ? Pose.CROUCHING : Pose.STANDING;
        dummy.setPose(pose);
        dummy.setShiftKeyDown(pose == Pose.CROUCHING);

        snapshot.equipment().forEach((slot, data) -> {
            dummy.setItemSlot(slotNameToEquipmentSlot(slot), StackCodec.decode(data, level.registryAccess()));
        });

        return Optional.of(dummy);
    }

    private static GameProfile profile(DiaryEntry.PlayerSnapshot snapshot) {
        PropertyMap props = new PropertyMap(snapshot.skinValue() == null
                ? ImmutableMultimap.of()
                : ImmutableMultimap.of("textures", new Property("textures", snapshot.skinValue(), snapshot.skinSignature())));
        return new GameProfile(snapshot.uuid(), snapshot.name(), props);
    }

    private static EquipmentSlot slotNameToEquipmentSlot(DiaryEntry.PlayerSnapshot.EquipmentSlot slot) {
        return switch (slot) {
            case EQUIPMENT_SLOT_HEAD -> EquipmentSlot.HEAD;
            case EQUIPMENT_SLOT_CHEST -> EquipmentSlot.CHEST;
            case EQUIPMENT_SLOT_LEGS -> EquipmentSlot.LEGS;
            case EQUIPMENT_SLOT_FEET -> EquipmentSlot.FEET;
            case EQUIPMENT_SLOT_OFFHAND -> EquipmentSlot.OFFHAND;
            case EQUIPMENT_SLOT_MAINHAND -> EquipmentSlot.MAINHAND;
        };
    }
}
