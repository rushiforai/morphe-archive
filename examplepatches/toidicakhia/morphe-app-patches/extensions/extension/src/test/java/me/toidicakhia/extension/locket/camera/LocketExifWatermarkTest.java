package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import me.toidicakhia.extension.locket.LocketSettings;
import org.junit.jupiter.api.Test;

class LocketExifWatermarkTest {
    @Test
    void formatsOnlyPresentExifFields() {
        assertArrayEquals(new String[] {
                "Google Pixel 9",
                "f/1.7  ·  1/120s  ·  ISO 200  ·  5mm",
                "2026-12-30 14:05"
        }, LocketExifWatermark.badgeLines("Google", "Pixel 9", "17/10", "1/120", "200", "5/1",
                "2026:12:30 14:05:42"));
        assertArrayEquals(new String[] {"Apple iPhone"},
                LocketExifWatermark.badgeLines("Apple", "Apple iPhone", null, "bad", null, null, "invalid"));
    }

    @Test
    void noExifProducesNoBadgeAndNoStaleSource() {
        assertArrayEquals(new String[0],
                LocketExifWatermark.badgeLines(null, " ", "0", "1/0", "NaN", null, null));
        LocketExifWatermark.rememberSource(null);
        LocketExifWatermark.rememberSource(new java.io.File("/nonexistent/source.jpg"));
        assertSame(null, LocketExifWatermark.apply(null));
    }

    @Test
    void watermarkDefaultsOff() {
        assertSame(false, LocketSettings.CAMERA_EXIF_WATERMARK.defaultValue());
    }
}
