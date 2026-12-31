package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LocketStickerDateTest {
    @Test
    void countdownUsesCalendarDaysAndStopsAtZero() {
        LocalDate today = LocalDate.of(2026, 12, 30);
        assertEquals(2, LocketStickerDate.days(today, LocalDate.of(2027, 1, 1), false));
        assertEquals(0, LocketStickerDate.days(today, today, false));
        assertEquals(0, LocketStickerDate.days(today, today.minusDays(1), false));
    }

    @Test
    void milestoneCountsElapsedDaysAndStopsAtZero() {
        LocalDate today = LocalDate.of(2026, 3, 1);
        assertEquals(2, LocketStickerDate.days(today, LocalDate.of(2026, 2, 27), true));
        assertEquals(0, LocketStickerDate.days(today, today, true));
        assertEquals(0, LocketStickerDate.days(today, today.plusDays(1), true));
    }

    @Test
    void dragCoordinatesStayOnImage() {
        assertEquals(0f, LocketStickerDate.clamp(-0.2f));
        assertEquals(0.4f, LocketStickerDate.clamp(0.4f));
        assertEquals(1f, LocketStickerDate.clamp(1.2f));
    }
}
