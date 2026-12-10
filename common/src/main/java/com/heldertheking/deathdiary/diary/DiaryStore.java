package com.heldertheking.deathdiary.diary;

import java.util.Collection;
import java.util.Optional;

public interface DiaryStore {
    /// Loads all entries into a collection
    Collection<DiaryEntry> load();
    /// Loads the latest entry if it exists
    Optional<DiaryEntry> latest();
    void add(DiaryEntry entry);
    /// Clears the entries list
    void clear();
    /// Reloads all entries into the cache
    void reload();
}
