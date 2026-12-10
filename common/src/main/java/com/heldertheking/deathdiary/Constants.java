package com.heldertheking.deathdiary;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class Constants {
    public static final String MOD_ID = "deathdiary";
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM HH:mm")
            .withZone(ZoneId.systemDefault());
}
