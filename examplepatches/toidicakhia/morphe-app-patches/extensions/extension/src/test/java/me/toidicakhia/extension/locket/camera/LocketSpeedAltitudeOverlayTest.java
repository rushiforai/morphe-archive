package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import org.junit.jupiter.api.Test;

class LocketSpeedAltitudeOverlayTest {
    @Test
    void convertsValidGpsReadingsAndPreservesNegativeElevation() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            assertEquals("36 km/h", LocketSpeedAltitudeOverlay.formatSpeed(10f, true));
            assertEquals("0 km/h", LocketSpeedAltitudeOverlay.formatSpeed(0f, true));
            assertEquals("-24 m", LocketSpeedAltitudeOverlay.formatAltitude(-24.2, true));
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    void hidesMissingInvalidAndStaleReadings() {
        assertEquals("-- km/h", LocketSpeedAltitudeOverlay.formatSpeed(2f, false));
        assertEquals("-- km/h", LocketSpeedAltitudeOverlay.formatSpeed(Float.NaN, true));
        assertEquals("-- km/h", LocketSpeedAltitudeOverlay.formatSpeed(-1f, true));
        assertEquals("-- m", LocketSpeedAltitudeOverlay.formatAltitude(Double.POSITIVE_INFINITY, true));
        assertEquals("-- m", LocketSpeedAltitudeOverlay.formatAltitude(100, false));
        assertTrue(LocketSpeedAltitudeOverlay.isFresh(1_000, 16_000));
        assertFalse(LocketSpeedAltitudeOverlay.isFresh(1_000, 16_001));
        assertFalse(LocketSpeedAltitudeOverlay.isFresh(2_000, 1_000));
    }

    @Test
    void onlyShowsWhileEnabledAndCapturingIsIdle() {
        assertTrue(LocketSpeedAltitudeOverlay.shouldShow(true, false));
        assertFalse(LocketSpeedAltitudeOverlay.shouldShow(false, false));
        assertFalse(LocketSpeedAltitudeOverlay.shouldShow(true, true));
    }
}
