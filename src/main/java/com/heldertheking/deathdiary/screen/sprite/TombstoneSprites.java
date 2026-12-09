package com.heldertheking.deathdiary.screen.sprite;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.heldertheking.deathdiary.DeathDiary;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class TombstoneSprites implements ResourceManagerReloadListener {
    public static final TombstoneSprites INSTANCE = new TombstoneSprites();
    private static final Logger log = LoggerFactory.getLogger(TombstoneSprites.class);
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<>() {}.getType();

    private static final Identifier MAPPINGS_ID = Identifier.fromNamespaceAndPath(DeathDiary.MODID, "tombstone/mappings.json");
    private static final Identifier DEFAULT_SPRITE = Identifier.fromNamespaceAndPath(DeathDiary.MODID, "tombstone/default");

    // Mapping now uses the cause as the JSON key (e.g. "death.attack.lava": "deathdiary:tombstone/lava")
    private final Map<String, Identifier> sprites = new HashMap<>();

    @Override
    public void onResourceManagerReload(@NonNull ResourceManager manager) {
        sprites.clear();

        // Iterates over all mappings
        for (Resource resource : manager.getResourceStack(MAPPINGS_ID)) {
            try (Reader reader = resource.openAsReader()) {
                Map<String, String> entries = GSON.fromJson(reader, MAP_TYPE);
                if (entries == null || entries.isEmpty()) continue; // Skip if nothing present

                entries.forEach((key, value) -> sprites.put(key, Identifier.tryParse(value)));
            } catch (IOException | RuntimeException e) {
                log.warn("Failed to load Tombstone Sprites for {}", resource);
            }
        }
    }

    /// Returns Sprite using the cause of death.
    ///
    /// @param cause The cause of death as per translation string
    /// @return {@link DEFAULT_SPRITE} or sprite matching cause of death in mapping
    public Identifier get(@Nullable String cause) {
        if (cause == null || cause.isEmpty()) return DEFAULT_SPRITE;

        // Loops through the key and goes up a level if no sprite found. e.g. death.attack.lava.player -> death.attack.lava
        for (int end = cause.length(); end > 0; end = cause.lastIndexOf('.', end - 1)) {
            Identifier sprite = sprites.get(cause.substring(0, end));
            if (sprite != null) return sprite;
        }
        return DEFAULT_SPRITE;
    }
}
