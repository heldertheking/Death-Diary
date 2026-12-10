package com.heldertheking.deathdiary.diary;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;

import java.nio.file.Path;
import java.util.Locale;

public final class DiarySession {
    private static final String SINGLEPLAYER_FILE_LOCATION = "data/deathdiary/entries.json";
    private static final String MULTIPLAYER_DIR = "deathdiary";
    private static final int DEFAULT_PORT = 25565;

    private static @Nullable DiaryStore store;

    private DiarySession() {
    }

    public static void open() {
        store = new JsonDiaryStore(file());
    }

    public static void close() {
        store = null;
    }

    public static @Nullable DiaryStore getStore() {
        return store;
    }

    private static Path file() {
        Minecraft mc = Minecraft.getInstance();

        // Singleplayer: inside the world's data folder
        if (mc.getSingleplayerServer() != null) {
            return mc.getSingleplayerServer()
                    .getWorldPath(LevelResource.ROOT)
                    .resolve(SINGLEPLAYER_FILE_LOCATION)
                    .normalize();
        }

        // Multiplayer: one file per normalized server address
        ServerData server = mc.getCurrentServer();
        String key = normalizeAddress(server != null ? server.ip : "unknown");
        String sanitized = key.replaceAll("[^a-z0-9.-]", "_");
        String fileName = "%s-%08x.json".formatted(sanitized, key.hashCode());

        return mc.gameDirectory.toPath()
                .resolve(MULTIPLAYER_DIR)
                .resolve(fileName);
    }

    private static String normalizeAddress(String address) {
        String normalized = address.toLowerCase(Locale.ROOT).trim();
        String defaultSuffix = ":" + DEFAULT_PORT;
        if (normalized.endsWith(defaultSuffix)) {
            normalized = normalized.substring(0, normalized.length() - defaultSuffix.length());
        }
        return normalized.isEmpty() ? "unknown" : normalized;
    }
}