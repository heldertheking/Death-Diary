package com.heldertheking.deathdiary.recorder;

import com.google.gson.JsonElement;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.diary.DiaryStore;
import com.heldertheking.deathdiary.mixin.DeathScreenAccessor;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.time.Instant;
import java.util.Arrays;

public final class DeathRecorder {

    @SuppressWarnings("resource")
    public static void record(DeathScreen screen) {
        var player = Minecraft.getInstance().player;
        DiaryStore store = DiarySession.getStore();
        if (player == null || store == null) return;

        DiaryEntry.InventorySnapshot inventorySnapshot = InventoryRecorder.snapshot()
                .orElse(null);
        if (inventorySnapshot == null) return;

        DiaryEntry.PlayerSnapshot playerSnapshot = PlayerRecorder.snapshot()
                .orElse(null);

        Component component = ((DeathScreenAccessor) screen).causeOfDeath() != null
                ? ((DeathScreenAccessor) screen).causeOfDeath()
                : Component.literal("Unknown");

        JsonElement message = ComponentSerialization.CODEC
                .encodeStart(player.registryAccess().createSerializationContext(JsonOps.INSTANCE), strip(component))
                .getOrThrow();

        String cause = component.getContents() instanceof TranslatableContents contents
                ? contents.getKey()
                : "";

        String dimension = player.level().dimension().identifier().toString();
        BlockPos pos = player.blockPosition();

        var newEntry = new DiaryEntry(
                Instant.now(),
                DiaryEntry.Location.from(pos, dimension),
                message,
                cause,
                inventorySnapshot,
                playerSnapshot
        );
        store.add(newEntry);

        // Prevent recording same death twice
        InventoryRecorder.reset();
        PlayerRecorder.reset();
    }

    /// Keeps the text and translations, drops styling and click/hover data
    private static Component strip(Component source) {
        MutableComponent clean;

        if (source.getContents() instanceof TranslatableContents t) {
            Object[] args = Arrays.stream(t.getArgs())
                    .map(arg -> arg instanceof Component child ? strip(child) : arg)
                    .toArray();
            clean = Component.translatableWithFallback(t.getKey(), t.getFallback(), args);
        } else {
            clean = MutableComponent.create(source.getContents());
        }
        source.getSiblings().forEach(sibling -> clean.append(strip(sibling)));
        return clean;
    }
}
