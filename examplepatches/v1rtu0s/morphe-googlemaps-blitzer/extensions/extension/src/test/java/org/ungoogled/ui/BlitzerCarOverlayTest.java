package org.ungoogled.ui;

import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Verifies Android Auto BlitzerCarOverlay formatting, severity color mapping, safe-area banner
 * placement, and live CarAlertSnapshot / GuidanceBus / car projection state coordination.
 */
public final class BlitzerCarOverlayTest {
    private BlitzerCarOverlayTest() {}

    public static void runAll() {
        testFormatDistance();
        testSeverityColor();
        testComputeBannerRectRespectsSafeArea();
        testCarProjectionAndAlertSnapshotLifecycle();
    }

    private static void testFormatDistance() {
        TestHarness.assertEquals("NOW!", BlitzerCarOverlay.formatDistance(12.0, false), "close distance English");
        TestHarness.assertEquals("JETZT!", BlitzerCarOverlay.formatDistance(0.0, true), "zero distance German");
        TestHarness.assertEquals("45 m", BlitzerCarOverlay.formatDistance(46.2, false), "sub-100m 5m rounding");
        TestHarness.assertEquals("250 m", BlitzerCarOverlay.formatDistance(254.0, true), "sub-1km 10m rounding");
        TestHarness.assertEquals("1.0 km", BlitzerCarOverlay.formatDistance(996.0, true), "996m promotes to 1.0 km");
        TestHarness.assertEquals("1.4 km", BlitzerCarOverlay.formatDistance(1420.0, false), "1.4 km formatting");
        TestHarness.assertEquals("12 km", BlitzerCarOverlay.formatDistance(12300.0, true), ">=10km whole km formatting");
        TestHarness.assertEquals("--", BlitzerCarOverlay.formatDistance(Double.NaN, false), "NaN safe fallback");
    }

    private static void testSeverityColor() {
        TestHarness.assertEquals(
                BlitzerCarOverlay.COLOR_URGENT,
                BlitzerCarOverlay.severityColor(MobileSpeedCameras.KIND_MOBILE_SPEED, 180.0, false),
                "close approach uses urgent red");
        TestHarness.assertEquals(
                BlitzerCarOverlay.COLOR_URGENT,
                BlitzerCarOverlay.severityColor(MobileSpeedCameras.KIND_FIXED_SPEED, 400.0, true),
                "passed trap uses urgent red");
        TestHarness.assertEquals(
                BlitzerCarOverlay.COLOR_REDLIGHT,
                BlitzerCarOverlay.severityColor(MobileSpeedCameras.KIND_MOBILE_REDLIGHT, 600.0, false),
                "distant redlight camera uses redlight tint");
        TestHarness.assertEquals(
                BlitzerCarOverlay.COLOR_POLICE,
                BlitzerCarOverlay.severityColor(MobileSpeedCameras.KIND_POLICE, 600.0, false),
                "distant police warning uses police tint");
        TestHarness.assertEquals(
                BlitzerCarOverlay.COLOR_APPROACH,
                BlitzerCarOverlay.severityColor(MobileSpeedCameras.KIND_TRAILER, 550.0, false),
                "distant speed trap uses amber approach tint");
    }

    private static void testComputeBannerRectRespectsSafeArea() {
        Rect area = new Rect(0, 0, 1280, 720);
        // Simulate AA navigation card occupying left 320px and bottom bar occupying bottom 96px
        Rect safe = new Rect(320, 24, 1260, 624);

        RectF card = BlitzerCarOverlay.computeBannerRect(area, safe, 1.5f);
        TestHarness.assertTrue(!card.isEmpty(), "banner rect must be non-empty");
        TestHarness.assertTrue(card.left >= safe.left, "card left must stay inside uncovered safe.left");
        TestHarness.assertTrue(card.right <= safe.right, "card right must stay inside uncovered safe.right");
        TestHarness.assertTrue(card.top >= safe.top, "card top must stay inside uncovered safe.top");
        TestHarness.assertTrue(card.bottom <= safe.bottom, "card bottom must stay inside uncovered safe.bottom");

        // Tiny / degenerate safe area should cleanly fall back to full area
        Rect tinySafe = new Rect(0, 0, 60, 40);
        RectF fallback = BlitzerCarOverlay.computeBannerRect(area, tinySafe, 1.5f);
        TestHarness.assertTrue(!fallback.isEmpty(), "fallback banner rect must be non-empty");
        TestHarness.assertTrue(fallback.left >= area.left && fallback.right <= area.right,
                "fallback centers cleanly inside area width");
    }

    private static void testCarProjectionAndAlertSnapshotLifecycle() {
        try {
            MobileSpeedCameras.ON = true;
            MobileSpeedCameras.AA_ALERTS = true;
            MobileSpeedCameras.onCarProjectionActive(false);
            MobileSpeedCameras.resetActiveNavAlert();
            MobileSpeedCameras.clearWatcherWake();

            TestHarness.assertNull(MobileSpeedCameras.getCarAlertSnapshot(), "no snapshot when no alert active");

            MobileSpeedCameras.onCarProjectionActive(true);
            TestHarness.assertTrue(MobileSpeedCameras.isCarProjectionLive(), "car projection live after attach");
            TestHarness.assertTrue(MobileSpeedCameras.isAppForeground(),
                    "Android Auto keeps app foreground active with phone screen off");

            MobileSpeedCameras.MobileCamera cam = new MobileSpeedCameras.MobileCamera(
                    "aa-test-1", 48.1371, 11.5754,
                    MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50,
                    "Leopoldstr.", 4, 0L, 0L, "",
                    MobileSpeedCameras.ORIGIN_BLITZER, 0L);
            MobileSpeedCameras.activeWarnCam = cam;
            MobileSpeedCameras.activeWarnLastDistM = 340.0;
            MobileSpeedCameras.activeWarnApproaching = true;

            MobileSpeedCameras.CarAlertSnapshot snap = MobileSpeedCameras.getCarAlertSnapshot();
            TestHarness.assertNotNull(snap, "active warning produces CarAlertSnapshot");
            TestHarness.assertEquals("50 km/h", snap.vmax, "vmax propagated to car alert");
            TestHarness.assertEquals("Leopoldstr.", snap.street, "street propagated to car alert");
            TestHarness.assertApprox(340.0, snap.distM, 1.0, "distance propagated to car alert");

            // Disabled AA_ALERTS suppresses car overlay card while phone alert remains untouched
            MobileSpeedCameras.AA_ALERTS = false;
            TestHarness.assertNull(MobileSpeedCameras.getCarAlertSnapshot(),
                    "disabling AA_ALERTS suppresses CarAlertSnapshot");

            // GuidanceBus publish sets AA projection live & navigates cleanly
            MobileSpeedCameras.AA_ALERTS = true;
            GuidanceBus.publish(new Object());
            TestHarness.assertTrue(MobileSpeedCameras.isCarProjectionLive(), "GuidanceBus keeps AA heartbeat fresh");
            GuidanceBus.publish(null);
        } finally {
            MobileSpeedCameras.resetActiveNavAlert();
            MobileSpeedCameras.clearWatcherWake();
            MobileSpeedCameras.onCarProjectionActive(false);
            MobileSpeedCameras.applyNavigatingState(false);
            MobileSpeedCameras.AA_ALERTS = true;
        }
    }
}
