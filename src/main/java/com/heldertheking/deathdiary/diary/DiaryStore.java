package com.heldertheking.deathdiary.diary;

import java.util.List;

public interface DiaryStore {
    List<DiaryEntry> load();
    void add(DiaryEntry entry);
    void clear();
}