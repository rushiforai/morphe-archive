package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class HighRefreshRateTest {
    @Test
    public void normalizesSupportedModesAndRejectsUnknown() {
        assertEquals(HighRefreshRate.MODE_DEFAULT, HighRefreshRate.normalizeMode(0));
        assertEquals(HighRefreshRate.MODE_MAX, HighRefreshRate.normalizeMode(1));
        assertEquals(HighRefreshRate.MODE_90, HighRefreshRate.normalizeMode(90));
        assertEquals(HighRefreshRate.MODE_60, HighRefreshRate.normalizeMode(60));
        assertEquals(HighRefreshRate.MODE_DEFAULT, HighRefreshRate.normalizeMode(144));
        assertEquals(HighRefreshRate.MODE_DEFAULT, HighRefreshRate.normalizeMode(-1));
        assertEquals(HighRefreshRate.MODE_DEFAULT, HighRefreshRate.currentMode(null));
    }

    @Test
    public void picksBestMatchingRefreshRateWhilePreservingPhysicalResolution() {
        int[] widths = { 1220, 1220, 1220, 1080 };
        int[] heights = { 2712, 2712, 2712, 2400 };
        float[] rates = { 60.0f, 90.0f, 120.0f, 144.0f };

        // System default -> -1 (no override)
        assertEquals(-1, HighRefreshRate.pickBestModeIndex(widths, heights, rates, 1220, 2712, HighRefreshRate.MODE_DEFAULT));
        // Max rate -> 120Hz at 1220x2712 (must NOT jump to 144Hz at 1080x2400!)
        assertEquals(2, HighRefreshRate.pickBestModeIndex(widths, heights, rates, 1220, 2712, HighRefreshRate.MODE_MAX));
        // Exact 90Hz & 60Hz targets
        assertEquals(1, HighRefreshRate.pickBestModeIndex(widths, heights, rates, 1220, 2712, HighRefreshRate.MODE_90));
        assertEquals(0, HighRefreshRate.pickBestModeIndex(widths, heights, rates, 1220, 2712, HighRefreshRate.MODE_60));
        // Missing target rate (no 90Hz available) -> -1
        assertEquals(-1, HighRefreshRate.pickBestModeIndex(
            new int[] { 1220, 1220 }, new int[] { 2712, 2712 }, new float[] { 60f, 120f },
            1220, 2712, HighRefreshRate.MODE_90));
    }
}
