package com.heldertheking.deathdiary.tombstone;

import com.google.gson.Gson;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;


public class TombstoneSprites implements ResourceManagerReloadListener {
    public static final TombstoneSprites INSTANCE = new TombstoneSprites();
    private static final Logger log = LoggerFactory.getLogger(TombstoneSprites.class);
    private final Map<String, String> sprites = new HashMap<>();

    private record Mapping(String death, String sprite) {}

    @Override
    public void onResourceManagerReload(@NonNull ResourceManager manager) {
        sprites.clear();
        manager.getResource(id("tombstones/mappings.json")).ifPresent(resource -> {
            try (Reader reader = resource.openAsReader()){
                for (Mapping m : new Gson().fromJson(reader, Mapping[].class)) {
                    sprites.put(m.death(), m.sprite());
                }
            } catch (IOException | RuntimeException e) {
                log.error("Failed to load death sprites", e);
            }
        });
    }

    public Identifier get(String cause) {
        String key = cause == null ? "" : cause;

        while (!key.isEmpty()) {
            String suffix = sprites.get(key);
            if (suffix != null) return id("death/tombstone_" + suffix);
            key = key.substring(0, Math.max(0, key.lastIndexOf('.')));
        }
        return id("death/tombstone");
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("deathdiary", path);
    }
}
