package me.toidicakhia.extension.locket.camera;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Calendar-day math for the countdown and milestone sticker. */
final class LocketStickerDate {
    private LocketStickerDate() {}

    static long days(LocalDate today, LocalDate date, boolean milestone) {
        long difference = ChronoUnit.DAYS.between(today, date);
        return Math.max(0, milestone ? -difference : difference);
    }

    static float clamp(float position) {
        return Math.max(0f, Math.min(1f, position));
    }
}
