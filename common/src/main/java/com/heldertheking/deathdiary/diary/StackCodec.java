package com.heldertheking.deathdiary.diary;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public final class StackCodec {
    private static final String KEY_ID = "id";
    private static final String KEY_COUNT = "count";
    private static final String KEY_COMPONENTS = "components";

    public static DiaryEntry.ItemData encode(ItemStack stack, HolderLookup.Provider registries) {
        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return new DiaryEntry.ItemData(itemId, stack.getCount(), encodeComponents(stack, registries));
    }

    public static ItemStack decode(DiaryEntry.ItemData data, HolderLookup.Provider registries) {
        if (data.count() <= 0) {
            return ItemStack.EMPTY;
        }

        Identifier id = Identifier.tryParse(data.id());
        if (id == null) {
            return ItemStack.EMPTY;
        }

        Optional<Holder.Reference<Item>> itemHolder = BuiltInRegistries.ITEM.get(id);
        if (itemHolder.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack fallback = new ItemStack(itemHolder.get(), data.count());
        if (data.components() == null || data.components().isJsonNull()) {
            return fallback;
        }

        JsonObject stackJson = new JsonObject();
        stackJson.addProperty(KEY_ID, id.toString());
        stackJson.addProperty(KEY_COUNT, data.count());
        stackJson.add(KEY_COMPONENTS, data.components());

        RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
        return ItemStack.CODEC.parse(ops, stackJson)
                .result()
                .orElse(fallback);
    }

    /** Extracts only the "components" object from {@link ItemStack#CODEC}, or {@code null} if none exist. */
    private static @Nullable JsonElement encodeComponents(ItemStack stack, HolderLookup.Provider registries) {
        if (stack.isEmpty() || stack.getComponentsPatch().isEmpty()) {
            return null;
        }

        RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
        return ItemStack.CODEC.encodeStart(ops, stack)
                .result()
                .filter(JsonObject.class::isInstance)
                .map(json -> ((JsonObject) json).get(KEY_COMPONENTS))
                .orElse(null);
    }
}