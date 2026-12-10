package com.heldertheking.deathdiary.diary;


import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.*;

public class JsonDiaryStore implements DiaryStore {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Type LIST_TYPE = new TypeToken<List<DiaryEntry>>() {}.getType();
    // GSON Instant adapter
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(Instant.class, new TypeAdapter<Instant>() {
                @Override
                public void write(JsonWriter out, Instant value) throws IOException {
                    out.value(value.toString());
                }

                @Override
                public Instant read(JsonReader in) throws IOException {
                    return Instant.parse(in.nextString());
                }
            }.nullSafe())
            .create();

    private final Path file;
    private final Collection<DiaryEntry> entries = new ArrayList<>();
    private boolean writable = true;

    public JsonDiaryStore(Path file) {
        this.file = file;
        read();
    }

    @Override
    public List<DiaryEntry> load() {
        return entries.stream()
                .sorted(Comparator.comparing(DiaryEntry::timestamp).reversed())
                .toList();
    }

    @Override
    public Optional<DiaryEntry> latest() {
        return load().stream()
                .max(Comparator.comparing(DiaryEntry::timestamp));
    }

    @Override
    public void add(DiaryEntry entry) {
        entries.add(entry);
        write();
    }

    @Override
    public void clear() {
        entries.clear();
        write();
    }

    @Override
    public void reload() {
        read();
    }

    private void read() {
        if (Files.notExists(file)) return;

        try (Reader reader = Files.newBufferedReader(file)) {
            List<DiaryEntry> loaded = GSON.fromJson(reader, LIST_TYPE);
            if (loaded != null) entries.addAll(loaded);
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Could not read diary {}", file, e);
            backUp();
        }
    }

    // Keep an unreadable file instead of overwriting it
    private void backUp() {
        try {
            Files.copy(file, file.resolveSibling(file.getFileName() + "." + System.currentTimeMillis() + ".broken"));
        } catch (IOException e) {
            writable = false;
            LOGGER.error("Backup failed, diary will not be saved this session", e);
        }
    }

    private void write() {
        if (!writable) return;

        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(entries, LIST_TYPE));
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            LOGGER.error("Could not save diary {}", file, e);
        }
    }
}
