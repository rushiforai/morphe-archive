package org.ungoogled.ui;

/**
 * Verifies MediaPanel button-column lift math across Google Maps navigation layouts
 * so the media toggle button always clears the media UI and can close it again.
 */
public final class MediaPanelTest {
    private MediaPanelTest() {}

    public static void runAll() {
        testRestingClosedReturnsZero();
        testHeaderAboveCardBottomSheetLift();
        testMediaCardAboveStaticHeaderLift();
        testTallMediaUiClampedToSafeTop();
        testFallbackBottomPanelWhenIdsMissing();
        testLandscapeSideBySideDoesNotLift();
    }

    private static void testRestingClosedReturnsZero() {
        float lift = MediaPanel.computeLiftPx(
                900, 1040, 1920,
                1780, 1920,
                false, false,
                false, 0, 0, 0, 0,
                true, 0, 1960, 1080, 240,
                false, 0, 0, 0, 0,
                100, 36);
        TestHarness.assertApprox(0.0, lift, 0.01, "closed sheet below button must keep 0 lift");
    }

    private static void testHeaderAboveCardBottomSheetLift() {
        // Header rose from 1960 -> 1580 when 380px card expanded below it
        float lift = MediaPanel.computeLiftPx(
                900, 1040, 1920,
                1780, 1920,
                true, false,
                true, 0, 1820, 1080, 2200,
                true, 0, 1580, 1080, 240,
                false, 0, 0, 0, 0,
                100, 36);
        // targetBottom = 1580 - 36 = 1544 -> lift = 1544 - 1920 = -376
        TestHarness.assertApprox(-376.0, lift, 0.01, "header above card lifts button stack clear of header");
        TestHarness.assertTrue(1920 + lift <= 1580 - 36 + 0.5, "button bottom must sit above header");
    }

    private static void testMediaCardAboveStaticHeaderLift() {
        // Media card pops in ABOVE a static bottom ETA header (header stayed at 1960!)
        float lift = MediaPanel.computeLiftPx(
                900, 1040, 1920,
                1780, 1920,
                true, false,
                true, 0, 1540, 1080, 1960,
                true, 0, 1960, 1080, 240,
                false, 0, 0, 0, 0,
                100, 36);
        // targetBottom = 1540 - 36 = 1504 -> lift = 1504 - 1920 = -416
        TestHarness.assertApprox(-416.0, lift, 0.01, "media card above static header must lift by card top");
        TestHarness.assertTrue(1920 + lift <= 1540 - 36 + 0.5, "button must clear card top even if header stays down");
    }

    private static void testTallMediaUiClampedToSafeTop() {
        // Extremely tall panel that would otherwise push button above status bar safeTopY=100
        float lift = MediaPanel.computeLiftPx(
                900, 1040, 1920,
                1780, 1920,
                true, true,
                true, 0, 180, 1080, 2200,
                false, 0, 0, 0, 0,
                false, 0, 0, 0, 0,
                100, 36);
        // minLift = 100 - 1780 = -1680 (keeps button top at 100 on screen)
        TestHarness.assertApprox(-1680.0, lift, 0.01, "safeTopY clamp preserves button visibility");
    }

    private static void testFallbackBottomPanelWhenIdsMissing() {
        float lift = MediaPanel.computeLiftPx(
                900, 1040, 1920,
                1780, 1920,
                true, false,
                false, 0, 0, 0, 0,
                false, 0, 0, 0, 0,
                true, 0, 1600, 1080, 2200,
                100, 36);
        TestHarness.assertApprox(-356.0, lift, 0.01, "fallback bottom panel bounds lift button cleanly");
    }

    private static void testLandscapeSideBySideDoesNotLift() {
        // Bottom sheet on left half [0..820], right button column at [900..1040]
        float lift = MediaPanel.computeLiftPx(
                900, 1040, 950,
                810, 950,
                true, false,
                true, 0, 620, 820, 1000,
                true, 0, 500, 820, 120,
                false, 0, 0, 0, 0,
                40, 24);
        TestHarness.assertApprox(0.0, lift, 0.01, "non-overlapping side-by-side layout keeps 0 lift");
    }
}
