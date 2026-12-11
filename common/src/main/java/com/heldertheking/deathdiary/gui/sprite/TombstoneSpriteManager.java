package com.heldertheking.deathdiary.gui.sprite;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.heldertheking.deathdiary.Constants;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class TombstoneSpriteManager implements ResourceManagerReloadListener {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "death_sprites");
    public static final TombstoneSpriteManager INSTANCE = new TombstoneSpriteManager();

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    private static final Type MAP_TYPE = new TypeToken<>() {
    }.getType();

    // Tombstone sprites
    private static final Identifier MAPPINGS_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "tombstone/mappings.json");
    private static final Identifier DEFAULT_SPRITE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "tombstone/default");

    // Mapping now uses the cause as the JSON key (e.g. "death.attack.lava": "deathdiary:tombstone/lava")
    private final Map<String, Identifier> sprites = new HashMap<>();

    @Override
    public void onResourceManagerReload(@NonNull ResourceManager manager) {
        sprites.clear();
        for (Resource resource : manager.getResourceStack(MAPPINGS_ID)) {
            try (Reader reader = resource.openAsReader()) {
                Map<String, String> entries = GSON.fromJson(reader, MAP_TYPE);
                if (entries == null || entries.isEmpty()) continue;

                entries.forEach((key, value) -> sprites.put(key, Identifier.tryParse(value)));
            } catch (IOException | RuntimeException e) {
                LOGGER.warn("Failed to load Tombstone Sprites for {}", resource);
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
