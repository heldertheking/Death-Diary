package com.heldertheking.deathdiary.recorder;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

public final class StackEncoder {
    private StackEncoder() {}

    public static DiaryEntry.ItemData encode(ItemStack stack, HolderLookup.Provider registries) {
        return new DiaryEntry.ItemData(
                BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                stack.getCount(),
                components(stack, registries));
    }

    /** Only the "components" part of the stack's codec output; null if the stack has none. */
    private static JsonElement components(ItemStack stack, HolderLookup.Provider registries) {
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        return ItemStack.CODEC.encodeStart(ops, stack).result()
                .filter(JsonObject.class::isInstance)
                .map(json -> ((JsonObject) json).get("components"))
                .orElse(null);
    }
}
