package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class HighRefreshRateTest {
    @Test
    public void releasingOverrideRestoresHostRequestAndPreservesNewHostChanges() {
        HighRefreshRate.DisplayRequest original = new HighRefreshRate.DisplayRequest(3, 60f);
        HighRefreshRate.DisplayRequest applied = new HighRefreshRate.DisplayRequest(7, 120f);
        HighRefreshRate.RefreshOverride override = new HighRefreshRate.RefreshOverride(original, applied);
        HighRefreshRate.DisplayRequest restored = override.release(applied);
        assertEquals(3, restored.modeId);
        assertEquals(60f, restored.rate, 0f);

        HighRefreshRate.DisplayRequest hostChangedMode =
            override.release(new HighRefreshRate.DisplayRequest(4, 120f));
        assertEquals(4, hostChangedMode.modeId);
        assertEquals(60f, hostChangedMode.rate, 0f);
        HighRefreshRate.DisplayRequest hostChangedRate =
            override.release(new HighRefreshRate.DisplayRequest(7, 90f));
        assertEquals(3, hostChangedRate.modeId);
        assertEquals(90f, hostChangedRate.rate, 0f);
    }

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
