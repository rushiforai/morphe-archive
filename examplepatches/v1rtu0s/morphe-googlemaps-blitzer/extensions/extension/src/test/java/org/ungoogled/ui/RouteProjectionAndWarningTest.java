package org.ungoogled.ui;

import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioTrack;
import android.os.Looper;
import android.os.SystemClock;

import java.util.ArrayList;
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
        testGpsSpooferRoutingKinematicsHooksAndWarnings();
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

    private static final class CapturingLocationListener implements LocationListener {
        final List<Location> received = new ArrayList<>();

        @Override
        public void onLocationChanged(Location location) {
            received.add(location);
        }
    }

    private static void testGpsSpooferRoutingKinematicsHooksAndWarnings() {
        TestHarness.resetAllState();
        TestHarness.TestAppContext app = TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.NAV = true;

        // 1. Default state: spoofer off -> Shapes.playLocation() respects Play init flag
        TestHarness.assertFalse(GpsSpoofer.isSpoofEnabled(), "spoofer starts disabled");
        GpsSpoofer.noteProcessLocationInit(true);
        TestHarness.assertFalse(GpsSpoofer.needsRestartForLocationSource(),
                "restart banner suppressed while spoofer is off");

        // 2. Configure straight northbound P2P route (52.5200 -> 52.5300 along 13.4050)
        GpsSpoofer.setRouteMode(app, GpsSpoofer.ROUTE_CUSTOM_P2P);
        GpsSpoofer.setStartCoords(app, 52.5200, 13.4050);
        GpsSpoofer.setDestCoords(app, 52.5300, 13.4050);
        GpsSpoofer.setSpeedKmh(app, 72f); // 20 m/s
        GpsSpoofer.setTickIntervalMs(app, 1_000);
        GpsSpoofer.setEndBehavior(app, GpsSpoofer.END_STOP);
        GpsSpoofer.setSpeedJitter(app, false);
        GpsSpoofer.setCornerSlowdown(app, false);

        // Register a listener via LocationManager hook before enabling -> should capture it
        CapturingLocationListener listener = new CapturingLocationListener();
        GpsSpoofer.lmRequestUpdates(null, LocationManager.GPS_PROVIDER, 1000L, 0f, listener);
        TestHarness.assertEquals(1, GpsSpoofer.trackedListenerCount(), "listener captured via lmRequestUpdates");
        TestHarness.assertEquals(0, listener.received.size(), "no immediate spoof dispatch while disabled");

        // Enable spoofer -> overrides Play Location flag, starts telemetry, dispatches first fix
        GpsSpoofer.setEnabled(app, true);
        Looper.drainMainLooper();
        TestHarness.assertTrue(GpsSpoofer.isSpoofEnabled(), "spoofer enabled");
        TestHarness.assertTrue(GpsSpoofer.needsRestartForLocationSource(),
                "restart advisory active when Play Location was already live at boot");
        TestHarness.assertFalse(Shapes.playLocation(), "Shapes.playLocation() yields false while spoofing");
        TestHarness.assertTrue(listener.received.size() >= 1, "enabling spoofer emits initial spoof fix");

        Location firstFix = listener.received.get(0);
        TestHarness.assertTrue(firstFix.hasBearingAccuracy(), "API 26 bearing accuracy populated");
        TestHarness.assertTrue(firstFix.hasSpeedAccuracy(), "API 26 speed accuracy populated");
        TestHarness.assertApprox(52.5200, firstFix.getLatitude(), 0.001, "starts at configured start latitude");

        // 3. Filter hooks: real external GPS fixes are dropped while our dispatched fixes pass through
        Location externalRealGps = TestHarness.makeLocation(48.1370, 11.5750, 5f, 90f);
        TestHarness.assertNull(GpsSpoofer.filterLocation(listener, externalRealGps),
                "real GPS fix must be filtered out while spoofing");
        TestHarness.assertTrue(GpsSpoofer.filterLocation(listener, firstFix) == firstFix,
                "dispatched spoof fix must pass filterLocation");
        TestHarness.assertTrue(GpsSpoofer.shouldSuppressProviderDisabled(listener, LocationManager.GPS_PROVIDER),
                "provider disabled suppressed while spoofing");
        TestHarness.assertTrue(GpsSpoofer.lmIsProviderEnabled(null, LocationManager.GPS_PROVIDER),
                "GPS provider reports enabled while spoofing");

        // 4. Kinematics + real MobileSpeedCameras warning pipeline driven solely by spoofed ticks
        MobileSpeedCameras.applyNavigatingState(true);
        MobileSpeedCameras.onDirectionsRoutes(
                Collections.singletonList(new double[]{52.5200, 13.4050, 52.5300, 13.4050}), true);
        MobileSpeedCameras.MobileCamera trapOnRoute = TestHarness.makeCam(
                "blz:spoof_hit", 52.5235, 13.4050,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "Torstra\u00DFe", 6);
        BlitzerApiClient.cached = Collections.singletonList(trapOnRoute);

        // Advance clock so stepAndBuildLocation moves along route toward 52.5235 (~390m north of start)
        for (int i = 0; i < 6; i++) {
            SystemClock.advanceTestMs(1_000L);
            Location stepLoc = GpsSpoofer.stepAndBuildLocation(SystemClock.elapsedRealtime());
            TestHarness.assertNotNull(stepLoc, "step produces synthetic Location");
            MobileSpeedCameras.located(stepLoc);
        }
        TestHarness.assertApprox(72.0, GpsSpoofer.liveSpeedKmh(), 1.0, "target speed 72 km/h reached");
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam,
                "spoofed GPS fixes trigger real MobileSpeedCameras speed trap alert");
        TestHarness.assertEquals("blz:spoof_hit", MobileSpeedCameras.activeWarnCam.id,
                "alerted trap matches spoof route");

        // Advance past ~1111m total route with END_STOP -> should park & pause at destination (progress == 1.0)
        for (int i = 0; i < 65; i++) {
            SystemClock.advanceTestMs(1_000L);
            GpsSpoofer.stepAndBuildLocation(SystemClock.elapsedRealtime());
        }
        TestHarness.assertTrue(GpsSpoofer.isPaused(), "END_STOP pauses at destination");
        TestHarness.assertApprox(1.0, GpsSpoofer.progressFraction(), 0.001, "route reaches 100%");

        // 5. Test other route modes, steerDeg, BRouter GeoJSON parser, and listener removal
        GpsSpoofer.setLoopRadiusM(app, 600f);
        GpsSpoofer.setRouteMode(app, GpsSpoofer.ROUTE_LOOP_CIRCUIT);
        TestHarness.assertNotNull(GpsSpoofer.activeRouteForTests(), "loop circuit builds route geometry");
        TestHarness.assertTrue(GpsSpoofer.activeRouteForTests().totalLengthM > 2_000.0,
                "loop circuit has multi-km perimeter");

        GpsSpoofer.steerDeg(35f);
        TestHarness.assertEquals(GpsSpoofer.ROUTE_FREE_HEADING, GpsSpoofer.routeMode(app),
                "steerDeg switches into FREE_HEADING mode");
        float headingAfterSteer = GpsSpoofer.headingDeg();
        GpsSpoofer.steerDeg(15f);
        double steerDelta = Math.abs(((GpsSpoofer.headingDeg() - headingAfterSteer + 540f) % 360f) - 180f);
        TestHarness.assertApprox(15.0, steerDelta, 0.5, "steerDeg applies heading delta");

        GpsSpoofer.setRouteMode(app, GpsSpoofer.ROUTE_STATIC);
        SystemClock.advanceTestMs(1_000L);
        Location staticFix = GpsSpoofer.stepAndBuildLocation(SystemClock.elapsedRealtime());
        TestHarness.assertApprox(0.0, staticFix.getSpeed(), 0.01, "STATIC mode reports 0 m/s");

        String geoJson = "{\"type\":\"FeatureCollection\",\"features\":[{\"type\":\"Feature\","
                + "\"geometry\":{\"type\":\"LineString\",\"coordinates\":[[13.4000,52.5200],[13.4050,52.5220],[13.4100,52.5250]]}}]}";
        MobileSpeedCameras.RouteGeometry parsedRoad = GpsSpoofer.parseBRouterGeoJson(geoJson);
        TestHarness.assertNotNull(parsedRoad, "BRouter GeoJSON parsed cleanly");
        TestHarness.assertTrue(parsedRoad.totalLengthM > 500.0, "parsed BRouter route length populated");

        // 6. Stop spoofer & remove listener -> real GPS allowed back through immediately
        GpsSpoofer.stop(app);
        Looper.drainMainLooper();
        TestHarness.assertFalse(GpsSpoofer.isSpoofEnabled(), "spoofer stopped cleanly");
        TestHarness.assertTrue(GpsSpoofer.filterLocation(listener, externalRealGps) == externalRealGps,
                "real GPS fixes pass filter again once spoofer stopped");
        GpsSpoofer.lmRemoveUpdates(null, listener);
        TestHarness.assertEquals(0, GpsSpoofer.trackedListenerCount(), "listener untracked via lmRemoveUpdates");
    }
}
