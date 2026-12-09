package com.heldertheking.deathdiary.player;

import com.google.common.collect.ImmutableMultimap;
import com.google.gson.JsonObject;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public final class DummyPlayerFactory {
    private DummyPlayerFactory() {}

    public static Optional<DiaryDummyPlayer> create(DiaryEntry.@Nullable PlayerSnapshot snap) {
        ClientLevel level = Minecraft.getInstance().level;
        if (snap == null || level == null) return Optional.empty();

        DiaryDummyPlayer dummy = new DiaryDummyPlayer(level, profile(snap));
        dummy.setModelParts(snap.modelParts());

        Pose pose = "CROUCHING".equals(snap.pose()) ? Pose.CROUCHING : Pose.STANDING;
        dummy.setPose(pose);
        dummy.setShiftKeyDown(pose == Pose.CROUCHING);

        snap.equipment().forEach((slotName, data) ->
                dummy.setItemSlot(EquipmentSlot.byName(slotName), decode(data, level.registryAccess())));

        return Optional.of(dummy);
    }

    private static GameProfile profile(DiaryEntry.PlayerSnapshot snap) {
        PropertyMap props = new PropertyMap(snap.skinValue() == null
                ? ImmutableMultimap.of()
                : ImmutableMultimap.of("textures", new Property("textures", snap.skinValue(), snap.skinSignature())));
        return new GameProfile(snap.uuid(), snap.name(), props);
    }

    private static ItemStack decode(DiaryEntry.ItemData data, HolderLookup.Provider registries) {
        JsonObject json = new JsonObject();
        json.addProperty("id", data.itemId());
        json.addProperty("count", data.count());
        if (data.components() != null) json.add("components", data.components());

        return ItemStack.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), json)
                .result()
                .orElse(ItemStack.EMPTY); // item from a removed mod -> just draw nothing
    }
}
