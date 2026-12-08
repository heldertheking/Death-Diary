package com.heldertheking.deathdiary.recorder;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.diary.DiaryStore;
import com.heldertheking.deathdiary.diary.InventoryRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.time.Instant;

public final class DeathRecorder {

    @SuppressWarnings("resource")
    public static void record(DeathScreen screen) {
        LocalPlayer player = Minecraft.getInstance().player;
        DiaryStore store = DiarySession.getStore();
        if (player == null || store == null) return;

        InventoryRecorder.snapshot().ifPresent(inventory -> {
            Component cause = screen.causeOfDeath;
            String message = cause != null ? cause.getString() : "Unknown";
            String dimension = player.level().dimension().identifier().toString();

            store.add(new DiaryEntry(
                    Instant.now(),
                    DiaryEntry.Location.of(player.blockPosition(), dimension),
                    message,
                    inventory));

            InventoryRecorder.reset(); // prevents recording the same death twice
        });
    }
}