package com.heldertheking.deathdiary.diary;

import java.util.List;

/// DiaryStore manages the JSON file present per World/Server.
///
/// This Interface is responsible for managing DiaryEntries inside the JSON file.
/// Methods:
/// - {@link #load()} - Returns list of DiaryEntries sorted from Latest to Earliest.
/// - {@link #add(DiaryEntry)} - Adds new DiaryEntry to the JSON file.
/// - {@link #clear()} - Clears entry collection and JSON file.
/// - {@link #reload()} - Reloads entries from JSON file.
public interface DiaryStore {
    List<DiaryEntry> load();
    DiaryEntry lastDeath();
    void add(DiaryEntry entry);
    void clear();
    void reload();
}