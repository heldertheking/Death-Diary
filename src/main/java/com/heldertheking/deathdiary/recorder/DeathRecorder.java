package com.heldertheking.deathdiary.recorder;

import com.google.gson.JsonElement;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.diary.DiaryStore;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.time.Instant;
import java.util.Arrays;

/// DeathRecorder is responsible for recording a Death with the {@link DiaryStore}.
///
/// Depends on {@link InventoryRecorder} for getting a player inventory snapshot.
/// Creates a DiaryEntry and adds it to the Store.
public final class DeathRecorder {

    /// Records the player inventory, coordinates and death reason for future reconstruction.
    @SuppressWarnings("resource")
    public static void record(DeathScreen screen) {
        LocalPlayer player = Minecraft.getInstance().player;
        DiaryStore store = DiarySession.getStore();
        if (player == null || store == null) return;

        var inventory = InventoryRecorder.snapshot().orElse(null);
        if (inventory == null) return;

        var playerSnapshot = PlayerRecorder.snapshot().orElse(null);

        Component component = screen.causeOfDeath != null
                ? screen.causeOfDeath
                : Component.literal("Unknown");

        JsonElement message = ComponentSerialization.CODEC
                .encodeStart(player.registryAccess().createSerializationContext(JsonOps.INSTANCE), strip(component))
                .getOrThrow();

        String cause = component.getContents() instanceof TranslatableContents contents
                ? contents.getKey()
                : "";

        String dimension = player.level().dimension().identifier().toString();
        BlockPos pos = player.blockPosition();

        store.add(new DiaryEntry(
                Instant.now(),
                DiaryEntry.Location.of(pos.getX(), pos.getY(), pos.getZ(), dimension),
                message,
                cause,
                inventory,
                playerSnapshot
        ));

        // prevents recording the same death twice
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