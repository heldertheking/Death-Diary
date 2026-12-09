package com.heldertheking.deathdiary.recorder;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class PlayerRecorder {
    private static final List<EquipmentSlot> TRACKED = List.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);

    private record Look(
            GameProfile profile,
            float bodyYaw, float headYaw, float pitch,
            Pose pose, boolean leftHanded,
            Map<EquipmentSlot, ItemStack> equipment,
            HolderLookup.Provider registries) {}

    private static Look last;

    public static void tick() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive()) return;

        last = new Look(
                player.getGameProfile(),
                player.yBodyRot, player.yHeadRot, player.getXRot(),
                player.getPose(),
                player.getMainArm() == HumanoidArm.LEFT,
                TRACKED.stream().collect(Collectors.toMap(
                        Function.identity(),
                        slot -> player.getItemBySlot(slot).copy(),
                        (a, b) -> a,
                        () -> new EnumMap<>(EquipmentSlot.class))),
                player.registryAccess());
    }

    public static Optional<DiaryEntry.PlayerSnapshot> snapshot() {
        return Optional.ofNullable(last).map(look -> {
            Optional<Property> skin = look.profile().properties().get("textures").stream().findFirst();

            return new DiaryEntry.PlayerSnapshot(
                    look.profile().id(),
                    look.profile().name(),
                    skin.map(Property::value).orElse(null),
                    skin.map(Property::signature).orElse(null),
                    look.bodyYaw(), look.headYaw(), look.pitch(),
                    look.pose().name(),
                    look.leftHanded(),
                    0x7F, // TODO: real skin-layer mask from client options if you want it exact
                    look.equipment().entrySet().stream()
                            .filter(e -> !e.getValue().isEmpty())
                            .collect(Collectors.toMap(
                                    e -> e.getKey().getName(),
                                    e -> StackEncoder.encode(e.getValue(), look.registries()))));
        });
    }

    public static void reset() {
        last = null;
    }
}