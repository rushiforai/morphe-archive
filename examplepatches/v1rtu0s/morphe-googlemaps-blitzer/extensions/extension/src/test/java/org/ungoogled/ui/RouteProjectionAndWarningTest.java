package org.ungoogled.ui;

import android.location.Location;
import android.media.AudioTrack;
import android.os.SystemClock;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests real MobileSpeedCameras route geometry projection, 90-degree corner-vertex overshoot
 * rejection, multi-route fork hold-off (>350m), alert preemption hysteresis (>=120m x 3 ticks),
 * fixed-camera Passed state hold, off-route reset, and 4-minute audio cooldown deduplication.
 */
final class RouteProjectionAndWarningTest {
    private RouteProjectionAndWarningTest() {}

    static void runAll() throws Exception {
        testStrictRouteProjectionAndCornerOvershootRejection();
        testSharedTrunkMultiRouteForkHoldoff();
        testPreemptionHysteresisAndAudioCooldown();
        testFixedCameraPassAndOffRouteReset();
        testIconSetsDistinctAndNoRoadClosedGlyph();
        testBrowseKeepsAllLoadedPinsVisible();
        testPlaceSheetCoordinateResolution();
        testGermanLocalization();
        testRealPipelineDriveSequenceTriggersAlertsAndClear();
        testSpeedLimitScaledWarningAndImminentDistances();
        testSensibleFreshInstallDefaults();
        testCameraBridgeAndProjectorTrackScrollZoom();
        testMobileOnlyFilterAndQuickPulseToggle();
    }

    private static void testStrictRouteProjectionAndCornerOvershootRejection() {
        TestHarness.resetAllState();
        // L-shaped route going North from (52.4950, 13.4000) to corner (52.5000, 13.4000),
        // then turning 90 degrees East to (52.5000, 13.4100).
        double[] lRoute = new double[]{
                52.4950, 13.4000,
                52.5000, 13.4000,
                52.5000, 13.4100
        };
        MobileSpeedCameras.RouteGeometry rg = MobileSpeedCameras.RouteGeometry.fromPolyline(lRoute);
        TestHarness.assertNotNull(rg, "L-route built");

        double[] along = new double[1];
        // Camera on Eastbound leg after the turn (~200m East of corner) -> must project strictly
        boolean onEastLeg = MobileSpeedCameras.projectPointOnRouteStrict(
                rg, 100.0, -6.0, 1500.0,
                52.5000, 13.4030, false, "", along);
        TestHarness.assertTrue(onEastLeg, "camera on taken East leg must project on route");

        // Lateral trap 45m South of the Eastbound leg -> outside cross-track tolerance -> rejected
        boolean offLateral = MobileSpeedCameras.projectPointOnRouteStrict(
                rg, 100.0, -6.0, 1500.0,
                52.49959, 13.4030, false, "", along);
        TestHarness.assertFalse(offLateral, "45m lateral off-route trap must be rejected");

        // Corner-vertex overshoot trap: 13m straight North PAST the corner (on un-taken straight street)
        boolean cornerOvershoot = MobileSpeedCameras.projectPointOnRouteStrict(
                rg, 100.0, -6.0, 1500.0,
                52.50012, 13.4000, false, "", along);
        TestHarness.assertFalse(cornerOvershoot,
                "trap straight ahead past 90-deg turn vertex must be rejected by isCornerVertexOvershoot");
    }

    private static void testSharedTrunkMultiRouteForkHoldoff() throws Exception {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.NAV = true;

        // Two routes share a Northbound trunk for ~550m from 52.5000 -> 52.5050, then fork:
        // Route 0 continues North to 52.5150; Route 1 turns East to (52.5050, 13.4200)
        double[] routeA = new double[]{52.5000, 13.4000, 52.5050, 13.4000, 52.5150, 13.4000};
        double[] routeB = new double[]{52.5000, 13.4000, 52.5050, 13.4000, 52.5050, 13.4200};

        MobileSpeedCameras.applyNavigatingState(true);
        MobileSpeedCameras.onDirectionsRoutes(Arrays.asList(routeA, routeB), true);
        Location onTrunk = TestHarness.makeLocation(52.5002, 13.4000, 20.0f, 0f);
        MobileSpeedCameras.lastLocation = onTrunk;
        MobileSpeedCameras.currentHeading = 0f;
        MobileSpeedCameras.currentSpeedMs = 20.0f;

        // Trap at 52.5090, 13.4000 sits ~980m ahead on Route A ONLY (beyond the 550m fork and >350m ahead):
        // while driver is still on shared trunk before the fork, alert must hold off!
        MobileSpeedCameras.MobileCamera afterForkCam = TestHarness.makeCam(
                "blz:after_fork", 52.5090, 13.4000,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "80 km/h", 80, "A100", 4);
        BlitzerApiClient.cached = Collections.singletonList(afterForkCam);

        MobileSpeedCameras.evaluateNavigationWarning(onTrunk, 20.0f, 0f);
        TestHarness.assertNull(MobileSpeedCameras.activeWarnCam,
                "trap >350m ahead on only one branch of shared trunk must wait until committed past fork");

        // Now move driver past the fork onto Route A (52.5060, 13.4000 -> ~330m ahead of cam, committed!)
        SystemClock.advanceTestMs(2_000L);
        Location pastFork = TestHarness.makeLocation(52.5060, 13.4000, 20.0f, 0f);
        MobileSpeedCameras.lastLocation = pastFork;
        MobileSpeedCameras.evaluateNavigationWarning(pastFork, 20.0f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam,
                "once committed past the fork onto Route A, trap alert must fire immediately");
        TestHarness.assertEquals("blz:after_fork", MobileSpeedCameras.activeWarnCam.id, "matched fork camera");
    }

    private static void testPreemptionHysteresisAndAudioCooldown() throws Exception {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.NAV = true;

        double[] straightRoute = new double[]{52.5000, 13.4000, 52.5200, 13.4000};
        MobileSpeedCameras.applyNavigatingState(true);
        MobileSpeedCameras.onDirectionsRoutes(Collections.singletonList(straightRoute), true);

        // First active trap ~700m ahead
        MobileSpeedCameras.MobileCamera farCam = TestHarness.makeCam(
                "blz:far", 52.5063, 13.4000,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "100 km/h", 100, "B96", 3);
        BlitzerApiClient.cached = Collections.singletonList(farCam);

        Location loc = TestHarness.makeLocation(52.5000, 13.4000, 22.0f, 0f);
        MobileSpeedCameras.lastLocation = loc;
        MobileSpeedCameras.currentHeading = 0f;
        MobileSpeedCameras.currentSpeedMs = 22.0f;

        MobileSpeedCameras.evaluateNavigationWarning(loc, 22.0f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam, "initial far warning armed");
        TestHarness.assertEquals("blz:far", MobileSpeedCameras.activeWarnCam.id, "farCam active");
        TestHarness.assertTrue(TestHarness.waitUntilAudioCountAtLeast(1, 1_500L), "initial chime played once");

        // Introduce a newly reported camera much closer (~280m ahead -> >=120m closer than 700m)
        MobileSpeedCameras.MobileCamera closeCam = TestHarness.makeCam(
                "blz:close", 52.5025, 13.4000,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "60 km/h", 60, "B96", 2);
        BlitzerApiClient.cached = Arrays.asList(farCam, closeCam);

        // Tick 1: hysteresis prevents instant flip on single sample
        SystemClock.advanceTestMs(800L);
        MobileSpeedCameras.evaluateNavigationWarning(loc, 22.0f, 0f);
        TestHarness.assertEquals("blz:far", MobileSpeedCameras.activeWarnCam.id,
                "tick 1 must hold existing warning before 3-tick preemption hysteresis");

        // Tick 2: still holds
        SystemClock.advanceTestMs(800L);
        MobileSpeedCameras.evaluateNavigationWarning(loc, 22.0f, 0f);
        TestHarness.assertEquals("blz:far", MobileSpeedCameras.activeWarnCam.id,
                "tick 2 must hold existing warning before 3-tick preemption hysteresis");

        // Tick 3: 3rd consecutive closer reading preempts cleanly!
        SystemClock.advanceTestMs(800L);
        MobileSpeedCameras.evaluateNavigationWarning(loc, 22.0f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam, "closeCam active after 3 ticks");
        TestHarness.assertEquals("blz:close", MobileSpeedCameras.activeWarnCam.id,
                "3rd consecutive >=120m closer reading preempts to closeCam");
        TestHarness.assertTrue(TestHarness.waitUntilAudioCountAtLeast(2, 1_500L), "new closeCam plays audio");

        // Clear alert & immediately re-evaluate same closeCam within 4 minutes -> HUD returns, audio does NOT repeat
        MobileSpeedCameras.resetActiveNavAlert();
        SystemClock.advanceTestMs(10_000L);
        MobileSpeedCameras.evaluateNavigationWarning(loc, 22.0f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam, "HUD returns for closeCam");
        Thread.sleep(150L);
        TestHarness.assertEquals(2, AudioTrack.getTestPlayCount(),
                "4-min audio cooldown must suppress duplicate chime for same camera");

        // Advance >4 minutes + reset -> cooldown expired, audio fires again!
        MobileSpeedCameras.resetActiveNavAlert();
        SystemClock.advanceTestMs(250_000L);
        MobileSpeedCameras.evaluateNavigationWarning(loc, 22.0f, 0f);
        TestHarness.assertTrue(TestHarness.waitUntilAudioCountAtLeast(3, 1_500L),
                "after >4-min cooldown expires, audio alert fires again");
    }

    private static void testFixedCameraPassAndOffRouteReset() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.NAV = true;
        MobileSpeedCameras.SOURCE_MODE = MobileSpeedCameras.SOURCE_BLITZER_ALL;

        double[] straightRoute = new double[]{52.5000, 13.4000, 52.5100, 13.4000};
        MobileSpeedCameras.applyNavigatingState(true);
        MobileSpeedCameras.onDirectionsRoutes(Collections.singletonList(straightRoute), true);

        MobileSpeedCameras.MobileCamera fixedCam = TestHarness.makeCam(
                "blz:fixed1", 52.5030, 13.4000,
                MobileSpeedCameras.KIND_FIXED_SPEED, "50 km/h", 50, "B1", 10);
        BlitzerApiClient.cached = Collections.singletonList(fixedCam);

        // Approach fixed camera
        Location approach = TestHarness.makeLocation(52.5015, 13.4000, 14.0f, 0f);
        MobileSpeedCameras.lastLocation = approach;
        MobileSpeedCameras.currentHeading = 0f;
        MobileSpeedCameras.currentSpeedMs = 14.0f;
        MobileSpeedCameras.evaluateNavigationWarning(approach, 14.0f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam, "fixed camera alert armed");

        // Pass 15m beyond fixed camera -> enters "Passed" hold (activeWarnPassedAtElapsed > 0)
        SystemClock.advanceTestMs(1_500L);
        Location passed = TestHarness.makeLocation(52.50315, 13.4000, 14.0f, 0f);
        MobileSpeedCameras.lastLocation = passed;
        MobileSpeedCameras.evaluateNavigationWarning(passed, 14.0f, 0f);
        TestHarness.assertTrue(MobileSpeedCameras.activeWarnPassedAtElapsed > 0L,
                "fixed camera marks Passed state once >10m past camera");

        // Advance >=2.9s -> Passed state auto-clears activeWarnCam
        SystemClock.advanceTestMs(3_000L);
        MobileSpeedCameras.evaluateNavigationWarning(passed, 14.0f, 0f);
        TestHarness.assertNull(MobileSpeedCameras.activeWarnCam,
                "fixed camera Passed banner clears automatically after 2.8s");

        // Re-arm alert on a new trap then drive 120m off-route East for 2 ticks -> off-route reset
        MobileSpeedCameras.MobileCamera aheadCam = TestHarness.makeCam(
                "blz:offroute_test", 52.5060, 13.4000,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "B1", 2);
        BlitzerApiClient.cached = Collections.singletonList(aheadCam);
        SystemClock.advanceTestMs(1_000L);
        Location backOnRoute = TestHarness.makeLocation(52.5020, 13.4000, 14.0f, 0f);
        MobileSpeedCameras.lastLocation = backOnRoute;
        MobileSpeedCameras.evaluateNavigationWarning(backOnRoute, 14.0f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam, "re-armed trap ahead");

        // Turn onto side road 120m East of route -> activeWarnCam resets once off-route detected
        SystemClock.advanceTestMs(2_000L);
        Location offRoute = TestHarness.makeLocation(52.5020, 13.4020, 12.0f, 90f);
        MobileSpeedCameras.lastLocation = offRoute;
        MobileSpeedCameras.currentHeading = 90f;
        MobileSpeedCameras.evaluateNavigationWarning(offRoute, 12.0f, 90f);
        SystemClock.advanceTestMs(2_000L);
        MobileSpeedCameras.evaluateNavigationWarning(offRoute, 12.0f, 90f);
        TestHarness.assertNull(MobileSpeedCameras.activeWarnCam,
                "driving off-route must clear active warning alert");
    }

    private static void testIconSetsDistinctAndNoRoadClosedGlyph() {
        int[] styles = {
            MobileSpeedCameras.ICON_STYLE_BOLD,
            MobileSpeedCameras.ICON_STYLE_ALERT,
            MobileSpeedCameras.ICON_STYLE_CLASSIC,
            MobileSpeedCameras.ICON_STYLE_MINIMAL
        };
        int[] slots = {
            MobileSpeedCameras.ICON_SLOT_MOBILE,
            MobileSpeedCameras.ICON_SLOT_TRAILER,
            MobileSpeedCameras.ICON_SLOT_REDLIGHT,
            MobileSpeedCameras.ICON_SLOT_DISTANCE,
            MobileSpeedCameras.ICON_SLOT_POLICE,
            MobileSpeedCameras.ICON_SLOT_FIXED,
            MobileSpeedCameras.ICON_SLOT_FLOCK,
            MobileSpeedCameras.ICON_SLOT_STOP
        };
        for (int style : styles) {
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (int slot : slots) {
                String glyph = MobileSpeedCameras.presetEmojiForSlot(style, slot);
                TestHarness.assertTrue(glyph != null && !glyph.isEmpty(),
                        "style " + style + " slot " + slot + " must be non-empty");
                TestHarness.assertTrue(seen.add(glyph),
                        "style " + style + " slot " + slot + " duplicates another slot icon: " + glyph);
                TestHarness.assertTrue(!"\u26D4".equals(glyph) && !"\uD83D\uDEAB".equals(glyph)
                                && !"\u274C".equals(glyph) && !"\uD83D\uDEA7".equals(glyph),
                        "style " + style + " slot " + slot + " must not use road-closed/work icon");
            }
            String red = MobileSpeedCameras.presetEmojiForSlot(style, MobileSpeedCameras.ICON_SLOT_REDLIGHT);
            String mob = MobileSpeedCameras.presetEmojiForSlot(style, MobileSpeedCameras.ICON_SLOT_MOBILE);
            String stp = MobileSpeedCameras.presetEmojiForSlot(style, MobileSpeedCameras.ICON_SLOT_STOP);
            TestHarness.assertTrue(!red.equals(mob), "style " + style + " red-light must differ from mobile");
            TestHarness.assertTrue(!red.equals(stp), "style " + style + " red-light must differ from stop");
        }
        TestHarness.assertTrue(
                MobileSpeedCameras.badgeRingColor(MobileSpeedCameras.KIND_MOBILE_REDLIGHT)
                        != MobileSpeedCameras.badgeRingColor(MobileSpeedCameras.KIND_MOBILE_SPEED),
                "red-light overlay ring color must differ from mobile speed trap");
        TestHarness.assertEquals("\uD83D\uDD34",
                MobileSpeedCameras.presetEmojiForSlot(MobileSpeedCameras.ICON_STYLE_ALERT, MobileSpeedCameras.ICON_SLOT_MOBILE),
                "Signal dots mobile slot uses vivid red disc");
        TestHarness.assertEquals("\u25C9",
                MobileSpeedCameras.presetEmojiForSlot(MobileSpeedCameras.ICON_STYLE_CLASSIC, MobileSpeedCameras.ICON_SLOT_MOBILE),
                "Monochrome HUD mobile slot uses clean radar target");
        TestHarness.assertEquals("RL",
                MobileSpeedCameras.normalizeCustomIconInput("  RL  "),
                "short ASCII badge tags preserve up to 3 chars");
        TestHarness.assertEquals("CAM",
                MobileSpeedCameras.normalizeCustomIconInput("CAMERA"),
                "longer ASCII tags trim cleanly to 3 chars");
        TestHarness.assertEquals("",
                MobileSpeedCameras.normalizeCustomIconInput("   "),
                "blank custom icon input normalizes to empty string");
    }

    private static void testBrowseKeepsAllLoadedPinsVisible() {
        TestHarness.resetAllState();
        List<MobileSpeedCameras.MobileCamera> many = new java.util.ArrayList<>(650);
        for (int i = 0; i < 650; i++) {
            double lat = 52.40 + (i * 0.001);
            double lng = 13.30 + ((i % 20) * 0.002);
            many.add(TestHarness.makeCam("blz:p" + i, lat, lng,
                    MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "Str " + i, 2));
        }
        List<MobileSpeedCameras.MobileCamera> north = MobileSpeedCameras.selectVisibleAt(
                many, 53.00, 13.30, 0f, false, 0, false, true, null, MobileSpeedCameras.MAX_NORMAL_PINS);
        List<MobileSpeedCameras.MobileCamera> south = MobileSpeedCameras.selectVisibleAt(
                many, 52.00, 13.30, 0f, false, 0, false, true, null, MobileSpeedCameras.MAX_NORMAL_PINS);
        TestHarness.assertEquals(650, north.size(), "all 650 loaded pins stay visible from north anchor");
        TestHarness.assertEquals(650, south.size(), "all 650 loaded pins stay visible from south anchor");
        for (int i = 0; i < north.size(); i++) {
            TestHarness.assertEquals(north.get(i).id, south.get(i).id,
                    "browse pin ordering must remain stable across pan/zoom");
        }
    }

    private static void testPlaceSheetCoordinateResolution() {
        TestHarness.resetAllState();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MobileCamera cam = TestHarness.makeCam(
                "blz:place1", 52.52000, 13.40500,
                MobileSpeedCameras.KIND_FIXED_SPEED, "50 km/h", 50, "Alexanderplatz", 4);
        BlitzerApiClient.cached = Collections.singletonList(cam);

        String resolvedDms = MobileSpeedCameras.resolvePlaceName("52\u00B031'12,0\"\u00A0N\u00A013\u00B024'18,0\"\u00A0O");
        TestHarness.assertTrue(resolvedDms.contains("Fixed speed camera") && resolvedDms.contains("50 km/h"),
                "German DMS coordinate with NBSP must resolve to full trap title, got: " + resolvedDms);

        String resolvedMultiline = MobileSpeedCameras.resolvePlaceName("Dropped pin\n52.52000, 13.40500 \u00B7 Berlin");
        TestHarness.assertTrue(resolvedMultiline.contains("Fixed speed camera"),
                "Multiline Dropped pin + coordinate suffix must resolve to trap title, got: " + resolvedMultiline);

        TestHarness.assertEquals("Brandenburg Gate",
                MobileSpeedCameras.resolvePlaceName("Brandenburg Gate"),
                "Real named POIs must never be altered");

        double[] unicodeMinus = MobileSpeedCameras.parseCoordinatesFromText("\u221233.86880,\u00A0151.20930");
        TestHarness.assertNotNull(unicodeMinus, "Unicode minus decimal coordinates must parse");
        TestHarness.assertTrue(unicodeMinus[0] < -33.86 && unicodeMinus[1] > 151.20,
                "Unicode minus must preserve negative sign");
    }

    private static void testGermanLocalization() {
        TestHarness.resetAllState();
        TestHarness.TestAppContext app = TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;

        I18n.setMode(app, I18n.LANG_DE);
        TestHarness.assertTrue(I18n.isGerman(), "LANG_DE must enable German");
        TestHarness.assertEquals("Abbrechen", I18n.cancel(), "cancel in German");
        TestHarness.assertEquals("Speichern", I18n.save(), "save in German");
        TestHarness.assertEquals("Schlie\u00DFen", I18n.close(), "close in German");

        MobileSpeedCameras.MobileCamera fixed = TestHarness.makeCam(
                "blz:de_fixed", 52.52000, 13.40500,
                MobileSpeedCameras.KIND_FIXED_SPEED, "50 km/h", 50, "Alexanderplatz", 4);
        MobileSpeedCameras.MobileCamera mobile = TestHarness.makeCam(
                "blz:de_mobile", 52.52500, 13.41000,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "30 km/h", 30, "Torstra\u00DFe", 3);
        BlitzerApiClient.cached = Arrays.asList(fixed, mobile);

        String labelDe = MobileSpeedCameras.label(fixed);
        TestHarness.assertContains(labelDe, "Fester Blitzer", "German fixed camera label");
        TestHarness.assertContains(labelDe, "best\u00E4tigt", "German confirm count label");
        String subtitleDe = MobileSpeedCameras.subtitle(fixed, System.currentTimeMillis());
        TestHarness.assertContains(subtitleDe, "Best\u00E4tigungen", "German confirm count subtitle");
        TestHarness.assertContains(subtitleDe, "vor ", "German relative age subtitle");
        BlitzerApiClient.fetchedAtElapsed = SystemClock.elapsedRealtime();
        String statusDe = MobileSpeedCameras.status();
        TestHarness.assertContains(statusDe, "1 aktiver Blitzer", "German active trap status");
        TestHarness.assertContains(statusDe, "Aktualisiert", "German updated status");
        String[] slotsDe = MobileSpeedCameras.iconSlotLabels();
        TestHarness.assertContains(slotsDe[MobileSpeedCameras.ICON_SLOT_FIXED], "Fester Blitzer",
                "German icon slot label");
        TestHarness.assertEquals("Klassischer Doppelton", Chime.mobileSoundLabels()[0],
                "German mobile sound label");

        SpeedCameras.Camera osmCam = new SpeedCameras.Camera(1L, 52.52, 13.40, SpeedCameras.SPEED, "50 km/h");
        TestHarness.assertContains(SpeedCameras.label(osmCam), "Blitzer",
                "German OSM speed camera label");

        WazeAlerts.ON = false;
        TestHarness.assertEquals("Aus", WazeAlerts.status(), "German WazeAlerts off status");
        TestHarness.assertEquals("gerade eben", WazeAlerts.ago(2_000L),
                "German WazeAlerts ago() just now");
        TestHarness.assertEquals("vor 2 Minuten", WazeAlerts.ago(120_000L),
                "German WazeAlerts ago() minutes");

        String resolvedDe = MobileSpeedCameras.resolvePlaceName("52\u00B031'12,0\"\u00A0N\u00A013\u00B024'18,0\"\u00A0O");
        TestHarness.assertContains(resolvedDe, "Fester Blitzer",
                "German DMS coordinate must resolve to German trap title");

        // Switching back to English must restore English labels without stale caches.
        I18n.setMode(app, I18n.LANG_EN);
        TestHarness.assertFalse(I18n.isGerman(), "LANG_EN must disable German");
        TestHarness.assertEquals("Cancel", I18n.cancel(), "cancel in English");
        TestHarness.assertContains(MobileSpeedCameras.label(fixed), "Fixed speed camera",
                "English fixed camera label after switch");
        TestHarness.assertContains(MobileSpeedCameras.status(), "1 active trap",
                "English active trap status after switch");
        TestHarness.assertContains(SpeedCameras.label(osmCam), "Speed camera",
                "English OSM speed camera label after switch");
        TestHarness.assertEquals("just now", WazeAlerts.ago(2_000L),
                "English WazeAlerts ago() after switch");
        TestHarness.assertEquals("2 minutes ago", WazeAlerts.ago(120_000L),
                "English WazeAlerts ago() minutes after switch");
    }

    private static void testRealPipelineDriveSequenceTriggersAlertsAndClear() throws Exception {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.NAV = true;

        // Northbound straight road route from 52.5200 -> 52.5300 along 13.4050
        MobileSpeedCameras.applyNavigatingState(true);
        MobileSpeedCameras.onDirectionsRoutes(
                Collections.singletonList(new double[]{52.5200, 13.4050, 52.5300, 13.4050}), true);
        MobileSpeedCameras.MobileCamera trapOnRoute = TestHarness.makeCam(
                "blz:drive_hit", 52.5235, 13.4050,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "Torstra\u00DFe", 6);
        BlitzerApiClient.cached = Collections.singletonList(trapOnRoute);

        // Simulate OS-level Mock GPS fixes arriving via LocationManager -> MobileSpeedCameras.located(fix)
        for (int i = 0; i < 12; i++) {
            SystemClock.advanceTestMs(1_000L);
            double lat = 52.5200 + (i * 0.00018); // ~20 m/s North (72 km/h)
            Location fix = TestHarness.makeLocation(lat, 13.4050, 20.0f, 0f);
            MobileSpeedCameras.located(fix);
        }
        TestHarness.assertApprox(20.0f, MobileSpeedCameras.currentSpeedMs, 0.5f, "speed follows live GPS fixes");
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam,
                "live GPS fixes along nav route trigger real MobileSpeedCameras trap warning");
        TestHarness.assertEquals("blz:drive_hit", MobileSpeedCameras.activeWarnCam.id,
                "alerted trap matches live driving route");
        TestHarness.assertTrue(TestHarness.waitUntilAudioCountAtLeast(1, 1_500L),
                "audio warning chime plays when approaching trap");

        // Exiting navigation clears active warning cleanly
        MobileSpeedCameras.applyNavigatingState(false);
        TestHarness.assertNull(MobileSpeedCameras.activeWarnCam,
                "exiting navigation clears active warning");
    }

    private static void testSpeedLimitScaledWarningAndImminentDistances() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.NAV = true;
        MobileSpeedCameras.SOURCE_MODE = MobileSpeedCameras.SOURCE_BLITZER_ALL;

        MobileSpeedCameras.MobileCamera urban30 = TestHarness.makeCam(
                "blz:urban30", 52.5045, 13.4000,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "30 km/h", 30, "Nebenstra\u00DFe", 3);
        MobileSpeedCameras.MobileCamera city50 = TestHarness.makeCam(
                "blz:city50", 52.5045, 13.4000,
                MobileSpeedCameras.KIND_FIXED_SPEED, "50 km/h", 50, "Hauptstra\u00DFe", 5);
        MobileSpeedCameras.MobileCamera autobahn130 = TestHarness.makeCam(
                "blz:a2_130", 52.5120, 13.4000,
                MobileSpeedCameras.KIND_FIXED_SPEED, "130 km/h", 130, "A2", 12);
        MobileSpeedCameras.MobileCamera distanceCheck = TestHarness.makeCam(
                "blz:dist_a9", 52.5110, 13.4000,
                MobileSpeedCameras.KIND_MOBILE_DISTANCE, "", 0, "A9", 4);

        double w30 = MobileSpeedCameras.navWarnDistanceMeters(urban30, 8.3f);
        double w50 = MobileSpeedCameras.navWarnDistanceMeters(city50, 13.9f);
        double w130 = MobileSpeedCameras.navWarnDistanceMeters(autobahn130, 36.1f);
        double wDist = MobileSpeedCameras.navWarnDistanceMeters(distanceCheck, 25.0f);
        TestHarness.assertTrue(w30 >= 340.0 && w30 <= 380.0, "30 km/h urban warning stays tight (~350m), got " + w30);
        TestHarness.assertTrue(w50 > w30 && w50 <= 600.0, "50 km/h city warning scales above 30 km/h, got " + w50);
        TestHarness.assertTrue(w130 >= 1300.0 && w130 <= 1500.0, "130 km/h Autobahn warning extends >=1300m, got " + w130);
        TestHarness.assertTrue(wDist >= 1200.0, "Abstandsblitzer without explicit vmax assumes Autobahn lead distance, got " + wDist);

        double imm30 = MobileSpeedCameras.navImminentDistanceMeters(urban30, 8.3f);
        double imm130 = MobileSpeedCameras.navImminentDistanceMeters(autobahn130, 36.1f);
        TestHarness.assertTrue(imm30 < 180.0, "30 km/h imminent red threshold stays tight, got " + imm30);
        TestHarness.assertTrue(imm130 >= 450.0, "130 km/h Autobahn imminent red threshold gives long runway, got " + imm130);
        TestHarness.assertApprox(500.0, MobileSpeedCameras.navRailScaleForDistance(350.0, urban30, 8.3f),
                0.01, "30 km/h rail scale snaps to 500m");
        TestHarness.assertApprox(1500.0, MobileSpeedCameras.navRailScaleForDistance(1320.0, autobahn130, 36.1f),
                0.01, "130 km/h Autobahn rail scale snaps to 1500m");

        // End-to-end navigation evaluation:
        // 1) A 30 km/h trap 500m ahead along route must NOT prematurely fire when driving 30 km/h
        double[] route = new double[]{52.5000, 13.4000, 52.5250, 13.4000};
        MobileSpeedCameras.applyNavigatingState(true);
        MobileSpeedCameras.onDirectionsRoutes(Collections.singletonList(route), true);
        BlitzerApiClient.cached = Collections.singletonList(urban30);
        Location startUrban = TestHarness.makeLocation(52.5000, 13.4000, 8.3f, 0f);
        MobileSpeedCameras.lastLocation = startUrban;
        MobileSpeedCameras.currentSpeedMs = 8.3f;
        MobileSpeedCameras.currentHeading = 0f;
        MobileSpeedCameras.evaluateNavigationWarning(startUrban, 8.3f, 0f);
        TestHarness.assertNull(MobileSpeedCameras.activeWarnCam,
                "30 km/h trap 500m away must wait until urban warning range (~350m)");

        // Move closer (52.5020 -> ~278m from 52.5045) -> fires!
        SystemClock.advanceTestMs(2_000L);
        Location nearUrban = TestHarness.makeLocation(52.5020, 13.4000, 8.3f, 0f);
        MobileSpeedCameras.lastLocation = nearUrban;
        MobileSpeedCameras.evaluateNavigationWarning(nearUrban, 8.3f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam, "30 km/h trap fires inside 350m");

        // 2) Autobahn 130 km/h trap 1350m ahead (52.5000 -> 52.51215 = ~1351m) must fire even when momentarily doing 100 km/h (27.8 m/s)
        MobileSpeedCameras.resetActiveNavAlert();
        BlitzerApiClient.cached = Collections.singletonList(autobahn130);
        SystemClock.advanceTestMs(2_000L);
        Location autobahnLoc = TestHarness.makeLocation(52.5000, 13.4000, 27.8f, 0f);
        MobileSpeedCameras.lastLocation = autobahnLoc;
        MobileSpeedCameras.currentSpeedMs = 27.8f;
        MobileSpeedCameras.evaluateNavigationWarning(autobahnLoc, 27.8f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam,
                "130 km/h Autobahn trap ~1350m ahead must fire early based on its 130 km/h limit");
        TestHarness.assertEquals("blz:a2_130", MobileSpeedCameras.activeWarnCam.id, "matched Autobahn camera");
        TestHarness.assertApprox(1500.0, MobileSpeedCameras.getActiveWarnRailScaleM(), 0.01,
                "Autobahn alert adopts 1500m rail scale");
    }

    private static void testSensibleFreshInstallDefaults() {
        TestHarness.resetAllState();
        TestHarness.TestAppContext app = TestHarness.ensureApp();
        app.clearAllPrefsAndCache();

        android.content.SharedPreferences sp = app.getSharedPreferences(Shapes.PREFS, android.content.Context.MODE_PRIVATE);
        TestHarness.assertTrue(sp.getBoolean(MobileSpeedCameras.KEY_ON, true),
                "MobileSpeedCameras KEY_ON must default true out of the box");
        TestHarness.assertTrue(MobileSpeedCameras.onMap(app), "onMap defaults true");
        TestHarness.assertTrue(MobileSpeedCameras.mapButton(app), "mapButton defaults true");
        TestHarness.assertTrue(MobileSpeedCameras.onNav(app), "onNav defaults true");
        TestHarness.assertTrue(MobileSpeedCameras.filterRedLight(app),
                "filterRedLight must default true so Blitzerampeln (red-light traps) are off by default");
        TestHarness.assertFalse(MobileSpeedCameras.mobileOnly(app),
                "mobileOnly must default false so fixed and mobile traps both appear out of the box");
        TestHarness.assertEquals(MobileSpeedCameras.SOURCE_BLITZER_ALL, MobileSpeedCameras.sourceMode(app),
                "sourceMode defaults to SOURCE_BLITZER_ALL (live + fixed Blitzer.de traps)");
        TestHarness.assertTrue(MobileSpeedCameras.includePolice(app),
                "includePolice must default true so police/hazard dispatches are included");
        TestHarness.assertFalse(MobileSpeedCameras.debugHud(app), "debugHud defaults false");
        TestHarness.assertFalse(MobileSpeedCameras.watcher(app),
                "watcher foreground service defaults opt-in (false)");
        TestHarness.assertTrue(MobileSpeedCameras.aaAlerts(app), "aaAlerts defaults true");
        TestHarness.assertFalse(MobileSpeedCameras.batterySaver(app), "batterySaver defaults false");
        TestHarness.assertEquals(MobileSpeedCameras.PROFILE_BALANCED, MobileSpeedCameras.profile(app),
                "profile defaults to PROFILE_BALANCED");
        TestHarness.assertEquals(Chime.SOUND_BLITZER_BEEP, MobileSpeedCameras.mobileSound(app),
                "mobileSound defaults to SOUND_BLITZER_BEEP");
        TestHarness.assertEquals(MobileSpeedCameras.RENDER_NATIVE, MobileSpeedCameras.renderMode(app),
                "renderMode defaults to RENDER_NATIVE");

        TestHarness.assertTrue(MobileSpeedCameras.enabled(app) == Shapes.mobileSpeedCamerasPatched(),
                "MobileSpeedCameras.enabled(app) defaults ON whenever mobileSpeedCamerasPatched() is true");
        TestHarness.assertTrue(
                SpeedCameras.enabled(app) == (Shapes.speedCamerasPatched() && !Shapes.mobileSpeedCamerasPatched()),
                "SpeedCameras defaults ON only in standalone OSM builds (OFF when Blitzer.de is patched)");
        TestHarness.assertFalse(SpeedCameras.flockEnabled(app),
                "Flock cameras default false");
        TestHarness.assertFalse(WazeAlerts.enabled(app),
                "Waze alerts bridge defaults false");
        TestHarness.assertEquals(SpeedAlerts.OFF, Shapes.speedingChime(app),
                "Speeding chime defaults OFF");
        TestHarness.assertEquals(SpeedAlerts.OFF,
                sp.getInt(Shapes.KEY_SPEEDING_CHIME, SpeedAlerts.OFF),
                "KEY_SPEEDING_CHIME defaults SpeedAlerts.OFF");
        TestHarness.assertFalse(Shapes.navZoomEnabled(app),
                "Navigation zoom buttons default false");
        TestHarness.assertFalse(sp.getBoolean(Shapes.KEY_NAV_ZOOM, false),
                "KEY_NAV_ZOOM defaults false");
        TestHarness.assertFalse(PowerSaving.SPEEDOMETER,
                "PowerSaving.SPEEDOMETER defaults false out of the box");
        TestHarness.assertFalse(sp.getBoolean(PowerSaving.KEY_SPEEDOMETER, false),
                "PowerSaving.KEY_SPEEDOMETER defaults false in SharedPreferences");
        TestHarness.assertFalse(PowerSaving.unlocked(app),
                "PowerSaving navigation unlock button defaults false");
    }

    private static final class FakeLatLng {
        final double a;
        final double b;

        FakeLatLng(double lat, double lng) {
            this.a = lat;
            this.b = lng;
        }
    }

    private static final class FakeCamPos {
        final float q;
        final FakeLatLng target;

        FakeCamPos(double lat, double lng, float zoom) {
            this.q = zoom;
            this.target = new FakeLatLng(lat, lng);
        }
    }

    private static final class FakeReader {
        java.util.Optional<FakeCamPos> d;
    }

    private static final class FakeMapCamera {
        FakeCamPos pos;

        FakeMapCamera(double lat, double lng, float zoom) {
            this.pos = new FakeCamPos(lat, lng, zoom);
        }

        FakeCamPos getPos() {
            MapsCameraBridge.onMapCamera(this);
            return pos;
        }
    }

    private static void testCameraBridgeAndProjectorTrackScrollZoom() throws Exception {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        SystemClock.advanceTestMs(2_000L);

        java.lang.reflect.Method getter = FakeMapCamera.class.getDeclaredMethod("getPos");
        MapsCameraBridge.registerCamPosMethodForTest(FakeMapCamera.class, getter);

        FakeReader reader = new FakeReader();
        reader.d = java.util.Optional.of(new FakeCamPos(52.5200, 13.4050, 13.0f));
        MapsCameraBridge.onCameraReader(reader);

        FakeMapCamera liveCam = new FakeMapCamera(52.5200, 13.4050, 13.0f);
        MapsCameraBridge.onAoqaCamera(liveCam);

        MobileSpeedCameras.MapViewport initialVp = MapsCameraBridge.readMapViewportOnly(null);
        TestHarness.assertNotNull(initialVp, "initial live viewport resolved");
        TestHarness.assertApprox(52.5200, initialVp.lat, 1e-5, "initial lat");
        TestHarness.assertApprox(13.0, initialVp.zoom, 0.01, "initial zoom");

        // 1. After an idle gap (> 250 ms, non-continuous poll), simulate browse pan+zoom on the GL MapCamera
        //    while SharedCameraController reader stays frozen at the pre-scroll/pre-zoom coordinates.
        SystemClock.advanceTestMs(3_000L);
        liveCam.pos = new FakeCamPos(52.5310, 13.4220, 16.5f);
        MobileSpeedCameras.MapViewport scrolledVp = MapsCameraBridge.readMapViewportOnly(null);
        TestHarness.assertNotNull(scrolledVp, "scrolled/zoomed viewport resolved after idle gap");
        TestHarness.assertApprox(52.5310, scrolledVp.lat, 1e-5, "non-continuous pan updates lat immediately");
        TestHarness.assertApprox(13.4220, scrolledVp.lng, 1e-5, "non-continuous pan updates lng immediately");
        TestHarness.assertApprox(16.5, scrolledVp.zoom, 0.01, "non-continuous zoom updates zoom immediately");

        // 2. Self-polling isolation: a frozen secondary MapCamera polled every frame must NOT refresh its own
        //    camSlotElapsed timestamp or hijack the active camera even after repeated reads.
        FakeMapCamera staleCam = new FakeMapCamera(52.4000, 13.2000, 11.0f);
        MapsCameraBridge.onMapCamera(staleCam);
        SystemClock.advanceTestMs(1_500L);
        MapsCameraBridge.onAoqaCamera(liveCam);
        reader.d = java.util.Optional.of(new FakeCamPos(52.5310, 13.4220, 16.5f));
        MapsCameraBridge.onCameraReader(reader);

        for (int f = 0; f < 4; f++) {
            SystemClock.advanceTestMs(16L);
            MobileSpeedCameras.MapViewport frameVp = MapsCameraBridge.readMapViewportOnly(null);
            TestHarness.assertNotNull(frameVp, "frame viewport stays valid under repeated polling");
            TestHarness.assertApprox(52.5310, frameVp.lat, 1e-5, "live camera lat must not yield to self-polled stale cam");
            TestHarness.assertApprox(16.5, frameVp.zoom, 0.01, "live camera zoom must not yield to self-polled stale cam");
        }

        // 3. Stale-zoom / stale-pan Pass 1 rejection: a MapCamera off by >0.38 zoom or >22% width must be rejected.
        FakeMapCamera wrongZoomCam = new FakeMapCamera(52.5310, 13.4220, 15.4f);
        MapsCameraBridge.onMapCamera(wrongZoomCam);
        TestHarness.assertFalse(MapsCameraBridge.camMatchesViewport(wrongZoomCam, scrolledVp, 1080),
                "wrong-zoom camera must fail Pass 0");
        TestHarness.assertFalse(MapsCameraBridge.camWithinPass1Sanity(wrongZoomCam, scrolledVp, 1080),
                "wrong-zoom camera (dz=1.1) must fail Pass 1 sanity");
        TestHarness.assertFalse(MapsCameraBridge.camWithinPass1Sanity(staleCam, scrolledVp, 1080),
                "far-off stale camera must fail Pass 1 sanity");
        TestHarness.assertTrue(MapsCameraBridge.camMatchesViewport(liveCam, scrolledVp, 1080),
                "live matching camera passes Pass 0");

        // 4. Spurious bjow.<init> allocation must NEVER hijack agreeing live reader + camSlot consensus.
        SystemClock.advanceTestMs(1_000L);
        MapsCameraBridge.onCameraPosition(new FakeCamPos(48.1371, 11.5761, 10.5f));
        MobileSpeedCameras.MapViewport consensusVp = MapsCameraBridge.readMapViewportOnly(null);
        TestHarness.assertNotNull(consensusVp, "consensus viewport valid after spurious bjow");
        TestHarness.assertApprox(52.5310, consensusVp.lat, 1e-5, "spurious bjow must not hijack agreeing lat");
        TestHarness.assertApprox(16.5, consensusVp.zoom, 0.01, "spurious bjow must not hijack agreeing zoom");

        // 5. ScreenProjector accuracy across zoom (+1.0 => exact 2x delta from center) and pan (center => exact pivot).
        android.graphics.Rect mapRect = new android.graphics.Rect(0, 0, 1080, 2200);
        CameraScreenProjector.ScreenProjector projector = new CameraScreenProjector.ScreenProjector();
        float[] xyp1 = new float[3];
        float[] xyp2 = new float[3];
        float[] xypCenter = new float[3];

        double pinLat = 52.5350;
        double pinLng = 13.4280;
        MobileSpeedCameras.MapViewport z15 = new MobileSpeedCameras.MapViewport(
                52.5310, 13.4220, 15.0f, 0f, 0f, 1080, 2200, 2.5f, true, "camSlot");
        projector.prepare(z15, mapRect, 2.5f, false, 0.75f, 1.20f);
        TestHarness.assertTrue(projector.project(pinLat, pinLng, xyp1), "pin projects at z15");

        MobileSpeedCameras.MapViewport z16 = new MobileSpeedCameras.MapViewport(
                52.5310, 13.4220, 16.0f, 0f, 0f, 1080, 2200, 2.5f, true, "camSlot");
        projector.prepare(z16, mapRect, 2.5f, false, 0.75f, 1.20f);
        TestHarness.assertTrue(projector.project(pinLat, pinLng, xyp2), "pin projects at z16");

        TestHarness.assertApprox((xyp1[0] - 540.0) * 2.0, xyp2[0] - 540.0, 0.5,
                "+1 zoom doubles horizontal offset from map center");
        TestHarness.assertApprox((xyp1[1] - 1100.0) * 2.0, xyp2[1] - 1100.0, 0.5,
                "+1 zoom doubles vertical offset from map center");

        MobileSpeedCameras.MapViewport pannedToPin = new MobileSpeedCameras.MapViewport(
                pinLat, pinLng, 16.0f, 0f, 0f, 1080, 2200, 2.5f, true, "camSlot");
        projector.prepare(pannedToPin, mapRect, 2.5f, false, 0.75f, 1.20f);
        TestHarness.assertTrue(projector.project(pinLat, pinLng, xypCenter), "pin projects when panned to center");
        TestHarness.assertApprox(540.0, xypCenter[0], 0.5, "panned pin centers horizontally");
        TestHarness.assertApprox(1100.0, xypCenter[1], 0.5, "panned pin centers vertically");
    }

    private static void testMobileOnlyFilterAndQuickPulseToggle() {
        TestHarness.resetAllState();
        TestHarness.TestAppContext app = TestHarness.ensureApp();
        MobileSpeedCameras.SOURCE_MODE = MobileSpeedCameras.SOURCE_BLITZER_ALL;
        MobileSpeedCameras.POLICE = true;
        MobileSpeedCameras.FILTER_REDLIGHT = false;

        MobileSpeedCameras.MobileCamera mobile = TestHarness.makeCam(
                "blz:mob1", 52.5020, 13.4000, MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "MobStr", 2);
        MobileSpeedCameras.MobileCamera trailer = TestHarness.makeCam(
                "blz:trl1", 52.5040, 13.4000, MobileSpeedCameras.KIND_TRAILER, "60 km/h", 60, "TrlStr", 3);
        MobileSpeedCameras.MobileCamera dist = TestHarness.makeCam(
                "blz:dst1", 52.5060, 13.4000, MobileSpeedCameras.KIND_MOBILE_DISTANCE, "", 0, "DstStr", 1);
        MobileSpeedCameras.MobileCamera police = TestHarness.makeCam(
                "blz:pol1", 52.5080, 13.4000, MobileSpeedCameras.KIND_POLICE, "", 0, "PolStr", 1);
        MobileSpeedCameras.MobileCamera fixed = TestHarness.makeCam(
                "blz:fix1", 52.5015, 13.4000, MobileSpeedCameras.KIND_FIXED_SPEED, "50 km/h", 50, "FixStr", 0);

        BlitzerApiClient.cached = Arrays.asList(mobile, trailer, dist, police, fixed);
        BlitzerApiClient.fetchedLat = 52.5000;
        BlitzerApiClient.fetchedLng = 13.4000;
        MobileSpeedCameras.invalidateMemoizedLists();

        // 1. Default (MOBILE_ONLY=false): all 5 traps appear in active map pins and spotlight
        List<MobileSpeedCameras.MobileCamera> allPins = MobileSpeedCameras.activeMapCameras();
        TestHarness.assertEquals(5, allPins.size(), "all 5 traps shown when mobileOnly=false");
        List<MobileSpeedCameras.MobileCamera> allSpot = MobileSpeedCameras.spotlightCameras(null);
        TestHarness.assertEquals(5, allSpot.size(), "spotlight sees all 5 traps initially");

        // 2. Active nav alert on fixed camera clears cleanly when switching to mobile-only
        double[] route = new double[]{52.4950, 13.4000, 52.5120, 13.4000};
        MobileSpeedCameras.onDirectionsRoutes(Collections.singletonList(route));
        MobileSpeedCameras.applyNavigatingState(true);
        Location drv = TestHarness.makeLocation(52.4990, 13.4000, 14.0f, 0.0f);
        MobileSpeedCameras.located(drv);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam, "fixed camera alerts before mobileOnly");
        TestHarness.assertEquals("blz:fix1", MobileSpeedCameras.activeWarnCam.id, "closest fixed cam warned first");

        MobileSpeedCameras.setMobileOnly(app, true);
        TestHarness.assertTrue(MobileSpeedCameras.mobileOnly(app), "mobileOnly persisted true");
        TestHarness.assertNull(MobileSpeedCameras.activeWarnCam, "fixed nav warning cleared immediately");
        TestHarness.assertFalse(MobileSpeedCameras.passesCurrentMapFilter(fixed), "fixed camera filtered out");
        TestHarness.assertTrue(MobileSpeedCameras.passesCurrentMapFilter(mobile), "mobile cam passes filter");
        TestHarness.assertTrue(MobileSpeedCameras.passesCurrentMapFilter(trailer), "trailer passes filter");
        TestHarness.assertTrue(MobileSpeedCameras.passesCurrentMapFilter(dist), "distance cam passes filter");
        TestHarness.assertTrue(MobileSpeedCameras.passesCurrentMapFilter(police), "police passes filter");

        MobileSpeedCameras.RouteMatch rm = MobileSpeedCameras.matchUserToRoutes(52.4990, 13.4000, 0.0f);
        List<MobileSpeedCameras.NavRoadMarker> navMarkers = MobileSpeedCameras.selectRelevantNavMarkers(
                BlitzerApiClient.cached, 52.4990, 13.4000, 0.0f, 0, false, true, rm, 1500.0, 16);
        TestHarness.assertEquals(4, navMarkers.size(), "nav markers exclude fixed cam when mobileOnly=true");
        for (int i = 0; i < navMarkers.size(); i++) {
            TestHarness.assertTrue(navMarkers.get(i).cam.kind != MobileSpeedCameras.KIND_FIXED_SPEED,
                    "no fixed camera in nav markers");
        }

        // 3. Back to browse map: quick toggle turns mobileOnly OFF -> restores cached fixed cam + pulses!
        MobileSpeedCameras.applyNavigatingState(false);
        MobileCameraOverlay.resetSpotlightStateForTest();
        TestHarness.assertEquals(4, MobileSpeedCameras.activeMapCameras().size(),
                "browse pins keep 4 non-fixed traps when mobileOnly=true");
        TestHarness.assertEquals(5, BlitzerApiClient.cached.size(),
                "raw cache retains fixed camera for instant toggle back");

        MobileCameraOverlay.toggleMobileOnlyWithPulse(app);
        TestHarness.assertFalse(MobileSpeedCameras.mobileOnly(app), "quick toggle flips mobileOnly OFF");
        TestHarness.assertEquals(5, MobileSpeedCameras.activeMapCameras().size(),
                "cached fixed camera immediately restored on map");
        TestHarness.assertTrue(MobileCameraOverlay.shouldShowSpotlightForTest(),
                "quick toggle triggers browse spotlight pulse");

        // 4. Quick toggle again turns mobileOnly ON -> spotlight highlights ONLY the 4 mobile traps!
        MobileCameraOverlay.toggleMobileOnlyWithPulse(app);
        TestHarness.assertTrue(MobileSpeedCameras.mobileOnly(app), "quick toggle flips mobileOnly ON");
        List<MobileSpeedCameras.MobileCamera> spotMob = MobileSpeedCameras.spotlightCameras(null);
        TestHarness.assertEquals(4, spotMob.size(), "spotlight highlights only 4 mobile/non-fixed traps");
        for (int i = 0; i < spotMob.size(); i++) {
            TestHarness.assertTrue(spotMob.get(i).kind != MobileSpeedCameras.KIND_FIXED_SPEED,
                    "spotlight must exclude fixed camera when mobileOnly=true");
        }
        TestHarness.assertTrue(MobileCameraOverlay.shouldShowSpotlightForTest(),
                "spotlight pulse active on remaining mobile traps");
    }
}
