package com.heldertheking.deathdiary.diary;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;
import java.util.Locale;

public final class DiarySession {
    private static DiaryStore store;

    public static void open() {
        store = new JsonDiaryStore(diaryFile());
    }

    public static void close() {
        store = null;
    }

    private static Path diaryFile() {
        Minecraft mc = Minecraft.getInstance();

        // Singleplayer: inside the world's own folder
        if (mc.getSingleplayerServer() != null) {
            return mc.getSingleplayerServer()
                    .getWorldPath(LevelResource.ROOT)
                    .resolve("deathdiary.json")
                    .normalize();
        }

        // Multiplayer: one file per server address
        ServerData server = mc.getCurrentServer();
        String address = server != null ? server.ip : "unknown";
        String key = address.toLowerCase(Locale.ROOT).trim();
        String name = key.replaceAll("[^a-z0-9.-]", "_")
                + "-" + Integer.toHexString(key.hashCode()) + ".json";

        return mc.gameDirectory.toPath().resolve("deathdiary").resolve(name);
    }

    public static DiaryStore getStore() {
        return store;
    }
}

