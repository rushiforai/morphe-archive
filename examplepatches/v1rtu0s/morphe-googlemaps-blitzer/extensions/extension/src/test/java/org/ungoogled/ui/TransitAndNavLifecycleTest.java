package org.ungoogled.ui;

import android.location.Location;
import android.media.AudioTrack;
import android.os.Looper;
import android.os.SystemClock;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * End-to-end lifecycle tests verifying the public-transport (Transit) non-latching suppression
 * contract and SavedOnMap browse pin persistence across Transit -> Browse -> Driving transitions.
 */
final class TransitAndNavLifecycleTest {
    private TransitAndNavLifecycleTest() {}

    static void runAll() throws Exception {
        testTransitSessionSuppressesAlertsWithoutKillingBrowsePins();
        testLiveDrivingHeartbeatOverridesStaleNonDrivingSignal();
        testDirectionsRecordNullOutsideNavResetsRouteState();
        testTransitLookupAndClosePreservesPinsAcrossAllRecoveryPaths();
        testActiveDrivingNavAlwaysUsesOverlayPinsWithoutDoubleNativePins();
        testTickerWatchdogPreservesNavWithDefaultSettings();
        testNavSheetClipAndDrawableGuardsPreventPinCollapse();
        testNavPreNavDrivingModeAndColdStartViewportFallback();
    }

    private static void testTransitSessionSuppressesAlertsWithoutKillingBrowsePins() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.NAV = true;

        // Register a mock PersonalPlaceLabelGenerator and turn it ON
        Object generator = new Object();
        SavedOnMap.registerGenerator(generator);
        SavedOnMap.shown(generator, true);

        // Seed Blitzer cache with a trap 400m ahead along heading 0 deg
        MobileSpeedCameras.MobileCamera camAhead = TestHarness.makeCam(
                "blz:transit_check", 52.5236, 13.4050,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "Torstr.", 4);
        BlitzerApiClient.cached = Collections.singletonList(camAhead);
        MapsCameraBridge.lastLiveCamLat = 52.5200;
        MapsCameraBridge.lastLiveCamLng = 13.4050;

        // 1. Pre-navigation browse mode: pins present via SavedOnMap.withLocal()
        List<?> browseItems = (List<?>) SavedOnMap.withLocal(generator, Arrays.asList("maps:saved_home"));
        TestHarness.assertTrue(browseItems.size() >= 2,
                "browse mode should include Maps personal place + mobile camera pin (got " + browseItems.size() + ")");

        // 2. Enter Public Transport (Transit) navigation
        Location loc = TestHarness.makeLocation(52.5200, 13.4050, 12.0f, 0f);
        MobileSpeedCameras.lastLocation = loc;
        MobileSpeedCameras.currentHeading = 0f;
        MobileSpeedCameras.currentSpeedMs = 12.0f;
        MobileSpeedCameras.applyNavigatingState(true);
        Looper.drainMainLooper();

        // Maps asks to hide personal places on route -> SavedOnMap.visible(gen, false) MUST return true
        // (keeps generator alive) and NOT get killed by Transit mode!
        boolean keepGen = SavedOnMap.visible(generator, false);
        TestHarness.assertTrue(keepGen,
                "SavedOnMap.visible(gen, false) must ALWAYS return true while trap layer is active");
        TestHarness.assertTrue(SavedOnMap.isRouteDrawn(), "routeOnly should record active route");

        // Trigger Transit/non-driving signal (no live driving heartbeat received)
        Steer.onLiveDrivingStyle(false);
        Looper.drainMainLooper();
        TestHarness.assertTrue(Steer.isNonDrivingNavSuppressed(),
                "Transit navigation without live driving heartbeat must suppress active alerts");

        // Even while suppressed in Transit nav, warning evaluation must NOT alert or chime
        MobileSpeedCameras.evaluateNavigationWarning(loc, 12.0f, 0f);
        TestHarness.assertNull(MobileSpeedCameras.activeWarnCam, "Transit must suppress activeWarnCam");
        TestHarness.assertEquals(0, AudioTrack.getTestPlayCount(), "Transit must suppress chimes");
        TestHarness.assertEquals(0, MobileSpeedCameras.navVisibleRoadMarkers(10).size(),
                "Transit must suppress nav road markers");

        // Still verify SavedOnMap.visible(gen, false) continues returning true (never disables generator!)
        TestHarness.assertTrue(SavedOnMap.visible(generator, false),
                "SavedOnMap.visible(gen, false) must stay true during Transit so browse pins recover");

        // 3. Exit Public Transport navigation back to main browse map
        MobileSpeedCameras.applyNavigatingState(false);
        SavedOnMap.visible(generator, true);
        SavedOnMap.visible(null, true);
        Looper.drainMainLooper();

        TestHarness.assertFalse(Steer.isNonDrivingNavSuppressed(),
                "Steer.isNonDrivingNavSuppressed() must fail open after exiting Transit nav");
        TestHarness.assertFalse(SavedOnMap.isRouteDrawn(),
                "SavedOnMap routeOnly must be cleared on exit from Transit nav");
        TestHarness.assertFalse(SavedOnMap.needsEnable(generator),
                "generator must remain enabled after Transit nav");

        // Main browse pins MUST still be rendered!
        MobileSpeedCameras.invalidateMemoizedLists();
        List<?> afterTransitItems = (List<?>) SavedOnMap.withLocal(generator, Arrays.asList("maps:saved_home"));
        TestHarness.assertTrue(afterTransitItems.size() >= 2,
                "after Transit nav ends, browse map speed trap pins must remain visible permanently");
    }

    private static void testLiveDrivingHeartbeatOverridesStaleNonDrivingSignal() throws Exception {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.NAV = true;

        MobileSpeedCameras.MobileCamera camAhead = TestHarness.makeCam(
                "blz:drive1", 52.5236, 13.4050,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "60 km/h", 60, "Karl-Liebknecht-Str.", 3);
        BlitzerApiClient.cached = Collections.singletonList(camAhead);

        Location loc = TestHarness.makeLocation(52.5200, 13.4050, 15.0f, 0f);
        MobileSpeedCameras.lastLocation = loc;
        MobileSpeedCameras.currentHeading = 0f;
        MobileSpeedCameras.currentSpeedMs = 15.0f;

        // First run a prior Transit nav session and exit
        MobileSpeedCameras.applyNavigatingState(true);
        Steer.onLiveDrivingStyle(false);
        TestHarness.assertTrue(Steer.isNonDrivingNavSuppressed(), "first Transit session suppressed");
        MobileSpeedCameras.applyNavigatingState(false);

        // Start a fresh Driving navigation session 2 seconds later
        SystemClock.advanceTestMs(2_000L);
        MobileSpeedCameras.applyNavigatingState(true);
        TestHarness.assertFalse(Steer.isNonDrivingNavSuppressed(),
                "fresh Driving session must NOT inherit suppression from previous Transit session");

        // Even if a transient non-driving UI style signal arrives, a live driving speedometer /
        // PowerSaving signal immediately overrides suppression cleanly!
        Steer.onLiveDrivingStyle(false);
        TestHarness.assertTrue(Steer.isNonDrivingNavSuppressed(), "transient non-driving signal suppresses");
        Steer.onLiveSpeedometer();
        TestHarness.assertFalse(Steer.isNonDrivingNavSuppressed(),
                "live speedometer signal must clear non-driving suppression immediately");

        // Driving alerts & chime now fire normally!
        double[] route = new double[]{52.5190, 13.4050, 52.5270, 13.4050};
        MobileSpeedCameras.onDirectionsRoutes(Collections.singletonList(route), true);
        MobileSpeedCameras.evaluateNavigationWarning(loc, 15.0f, 0f);
        TestHarness.assertNotNull(MobileSpeedCameras.activeWarnCam, "Driving nav must arm activeWarnCam");
        TestHarness.assertEquals("blz:drive1", MobileSpeedCameras.activeWarnCam.id, "expected camera ahead");
        TestHarness.assertTrue(TestHarness.waitUntilAudioCountAtLeast(1, 1_500L),
                "Driving nav after prior Transit must play chime normally");
    }

    private static void testDirectionsRecordNullOutsideNavResetsRouteState() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        Object gen = new Object();
        SavedOnMap.registerGenerator(gen);
        SavedOnMap.visible(gen, false);
        TestHarness.assertTrue(SavedOnMap.isRouteDrawn(), "route preview active");

        // Closing directions screen outside nav (record = null) clears route state and suppression hints
        Steer.navNonDrivingHint = true;
        Steer.directionsMode = 3;
        Steer.onDirectionsRecord(new Object(), null);
        Looper.drainMainLooper();

        TestHarness.assertEquals(-1, Steer.directionsMode, "directionsMode reset to -1");
        TestHarness.assertFalse(Steer.navNonDrivingHint, "navNonDrivingHint cleared");
        TestHarness.assertFalse(SavedOnMap.isRouteDrawn(), "routeOnly cleared on null record");
    }

    @SuppressWarnings("unchecked")
    private static void testTransitLookupAndClosePreservesPinsAcrossAllRecoveryPaths() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.NAV = true;

        MobileSpeedCameras.MobileCamera cam = TestHarness.makeCam(
                "blz:transit_preview", 52.5236, 13.4050,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "Torstr.", 4);
        BlitzerApiClient.cached = Collections.singletonList(cam);
        MapsCameraBridge.lastLiveCamLat = 52.5200;
        MapsCameraBridge.lastLiveCamLng = 13.4050;

        Object gen = new Object();
        SavedOnMap.registerGenerator(gen);
        SavedOnMap.shown(gen, true);
        List<Object> initial = (List<Object>) SavedOnMap.withLocal(gen, Collections.singletonList("maps:saved_home"));
        TestHarness.assertTrue(initial.contains("maps:saved_home"), "personal place present on browse map");
        TestHarness.assertTrue(initial.size() >= 2, "speed trap pin present on browse map");

        // Enter public transportation lookup (route drawn, no navigation started)
        TestHarness.assertTrue(SavedOnMap.visible(gen, false), "Transit lookup must keep generator enabled");
        List<Object> duringTransit = (List<Object>) SavedOnMap.withLocal(gen, Collections.emptyList());
        TestHarness.assertTrue(duringTransit.size() >= 1, "speed trap pin stays visible during Transit lookup");

        // Empty list during Transit must not overwrite previously saved Maps places
        List<Object> restoredPlaces = (List<Object>) SavedOnMap.placesFor(gen, Collections.emptyList());
        TestHarness.assertTrue(restoredPlaces.contains("maps:saved_home"),
                "saved Maps places must not be wiped by empty list during Transit");

        // Exit Transit directions -> null record clears routeOnly & marks routeClosedSinceSession
        Steer.onDirectionsRecord(new Object(), null);
        Looper.drainMainLooper();
        TestHarness.assertFalse(SavedOnMap.isRouteDrawn(), "routeOnly cleared after closing Transit");

        // Late direct switchMethod(false) from Transit teardown MUST be blocked without re-entering routeOnly
        TestHarness.assertTrue(SavedOnMap.overrideShown(gen, false),
                "late overrideShown(false) after closing Transit must return true while trap pins are enabled");
        TestHarness.assertFalse(SavedOnMap.isRouteDrawn(),
                "browse-mode overrideShown(false) must not strip personal saved places into routeOnly");

        // If an unhooked path still reports shown(false), recovery flags must trigger re-enable
        SavedOnMap.shown(gen, false);
        TestHarness.assertTrue(SavedOnMap.hasDisabledLiveGenerator(), "disabled generator detected for recovery");
        TestHarness.assertTrue(SavedOnMap.needsEnable(gen), "needsEnable returns true on disabled generator");

        // If Maps recreates a fresh generator after Transit, empty-generator recovery must detect it
        SavedOnMap.shown(gen, true);
        Object freshGen = new Object();
        SavedOnMap.registerGenerator(freshGen);
        TestHarness.assertTrue(SavedOnMap.hasEmptyLiveGenerator(),
                "fresh empty generator after Transit detected for refresh");
        List<Object> afterRecreate = (List<Object>) SavedOnMap.withLocal(freshGen, Collections.singletonList("maps:saved_home"));
        TestHarness.assertTrue(afterRecreate.contains("maps:saved_home"), "personal place restored on recreated generator");
        TestHarness.assertTrue(afterRecreate.size() >= 2, "speed trap pin present on recreated generator");

        // Auxiliary idle generators must not evict an active generator carrying pins
        for (int i = 0; i < 16; i++) {
            SavedOnMap.registerGenerator(new Object());
        }
        TestHarness.assertFalse(SavedOnMap.isNativePinsFailsafeActive(), "failsafe stays off while native pins healthy");

        // Simulate 3 consecutive watchdog misses on a disabled/empty generator -> failsafe engages automatically
        SavedOnMap.resetWatchdogForTest();
        Object stalledGen = new Object();
        SavedOnMap.registerGenerator(stalledGen);
        SavedOnMap.shown(stalledGen, false);
        for (int i = 0; i < 4; i++) {
            SystemClock.advanceTestMs(900L);
            SavedOnMap.runSafetyWatchdog();
            Looper.drainMainLooper();
        }
        TestHarness.assertTrue(SavedOnMap.isNativePinsFailsafeActive(),
                "watchdog must engage overlay failsafe after repeated native pin misses");

        // Once withLocal() injects a real trap pin again, failsafe disengages automatically
        SavedOnMap.withLocal(stalledGen, Collections.emptyList());
        TestHarness.assertFalse(SavedOnMap.isNativePinsFailsafeActive(),
                "failsafe must disengage automatically once native withLocal() recovers");
    }

    @SuppressWarnings("unchecked")
    private static void testActiveDrivingNavAlwaysUsesOverlayPinsWithoutDoubleNativePins() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.NAV = true;
        MobileSpeedCameras.RENDER_MODE = MobileSpeedCameras.RENDER_NATIVE;

        MobileSpeedCameras.MobileCamera camAhead = TestHarness.makeCam(
                "blz:active_nav_pin", 52.5236, 13.4050,
                MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "Torstr.", 4);
        BlitzerApiClient.cached = Collections.singletonList(camAhead);
        MapsCameraBridge.lastLiveCamLat = 52.5200;
        MapsCameraBridge.lastLiveCamLng = 13.4050;

        Object gen = new Object();
        SavedOnMap.registerGenerator(gen);
        SavedOnMap.shown(gen, true);

        Location loc = TestHarness.makeLocation(52.5200, 13.4050, 12.0f, 0f);
        MobileSpeedCameras.lastLocation = loc;
        MobileSpeedCameras.currentHeading = 0f;
        MobileSpeedCameras.currentSpeedMs = 12.0f;

        // 1. Entering active driving nav in default RENDER_NATIVE mode must engage overlay pins
        MobileSpeedCameras.applyNavigatingState(true);
        Looper.drainMainLooper();
        TestHarness.assertTrue(MobileSpeedCameras.isRealNavPinOverlayActive(),
                "active driving nav in RENDER_NATIVE mode must activate overlay pin rendering");
        TestHarness.assertTrue(!MobileSpeedCameras.navVisibleRoadMarkers(10).isEmpty(),
                "navVisibleRoadMarkers(10) must return the camera ahead during active driving nav");

        // 2. Native generator stays hot (visible/overrideShown true) while avoiding duplicate pins in withLocal()
        TestHarness.assertTrue(SavedOnMap.visible(gen, false),
                "SavedOnMap.visible(gen, false) must stay true during active nav for instant browse recovery");
        TestHarness.assertTrue(SavedOnMap.overrideShown(gen, false),
                "SavedOnMap.overrideShown(gen, false) must stay true during active nav for instant browse recovery");
        List<Object> navWithLocal = (List<Object>) SavedOnMap.withLocal(gen, Collections.emptyList());
        TestHarness.assertEquals(0, navWithLocal.size(),
                "SavedOnMap.withLocal() must not inject duplicate mobile pins while real nav overlay owns rendering");

        // 3. MAP-only (NAV = false) keeps active nav pins visible on the overlay
        MobileSpeedCameras.NAV = false;
        MobileSpeedCameras.invalidateMemoizedLists();
        TestHarness.assertTrue(MobileSpeedCameras.isRealNavPinOverlayActive(),
                "MAP-only mode during active driving nav must keep overlay pins active");
        TestHarness.assertTrue(!MobileSpeedCameras.navVisibleRoadMarkers(10).isEmpty(),
                "MAP-only mode during active driving nav must still return nav road markers");
        MobileSpeedCameras.NAV = true;

        // 4. Transit navigation suppresses overlay pins
        Steer.onLiveDrivingStyle(false);
        Looper.drainMainLooper();
        TestHarness.assertFalse(MobileSpeedCameras.isRealNavPinOverlayActive(),
                "Transit nav must deactivate driving nav overlay pins");
        TestHarness.assertEquals(0, MobileSpeedCameras.navVisibleRoadMarkers(10).size(),
                "Transit nav must return 0 nav road markers");

        // 5. Exiting navigation immediately restores native browse + personal pins
        MobileSpeedCameras.applyNavigatingState(false);
        MobileSpeedCameras.invalidateMemoizedLists();
        Looper.drainMainLooper();
        TestHarness.assertFalse(MobileSpeedCameras.isRealNavPinOverlayActive(),
                "exiting nav must deactivate real nav pin overlay");
        List<Object> browseAfterNav = (List<Object>) SavedOnMap.withLocal(gen, Collections.singletonList("maps:saved_home"));
        TestHarness.assertTrue(browseAfterNav.contains("maps:saved_home"),
                "personal saved place must be restored after exiting active nav");
        TestHarness.assertTrue(browseAfterNav.size() >= 2,
                "Blitzer pin must be restored in SavedOnMap.withLocal() immediately after exiting active nav");
    }

    private static void testTickerWatchdogPreservesNavWithDefaultSettings() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();

        // Default configuration: nav buttons OFF, RENDER_NATIVE ON, ON/MAP/NAV ON
        TestHarness.assertFalse(Shapes.NAV_ZOOM_BUTTONS, "NAV_ZOOM_BUTTONS should default to false");
        TestHarness.assertNull(Shapes.navTiles, "Shapes.navTiles is null when extra nav buttons are disabled");
        TestHarness.assertEquals(MobileSpeedCameras.RENDER_NATIVE, MobileSpeedCameras.RENDER_MODE,
                "RENDER_NATIVE should remain default");

        // 1. Startup window before first navCam tick must NOT end nav
        TestHarness.assertFalse(
                MobileCameraOverlay.shouldTickerForceEndNav(true, 0L, 50_000L, 48_500L, 50_000L, false, false),
                "startup grace period with navCamAt==0 must not kill navigation");

        // 2. Stationary / overview / paused navCam (> 3.5s, up to 20s) without nav_container/speedBadge/navTiles must NOT end nav
        TestHarness.assertFalse(
                MobileCameraOverlay.shouldTickerForceEndNav(true, 10_000L, 14_500L, 5_000L, 14_500L, false, false),
                "4.5s navCam pause with default off navTiles must not end navigation");
        TestHarness.assertFalse(
                MobileCameraOverlay.shouldTickerForceEndNav(true, 10_000L, 28_000L, 5_000L, 28_000L, false, false),
                "18s navCam pause must not end navigation");

        // 3. Even beyond 20s, an attached SharedCameraController keeps nav alive up to 45s
        TestHarness.assertFalse(
                MobileCameraOverlay.shouldTickerForceEndNav(true, 10_000L, 38_000L, 5_000L, 38_000L, false, true),
                "attached navShared controller must preserve navigation past 20s");

        // 4. Visible nav UI signals (e.g., navStack / speedBadge / nav_container) always preserve navigation
        TestHarness.assertFalse(
                MobileCameraOverlay.shouldTickerForceEndNav(true, 10_000L, 200_000L, 5_000L, 200_000L, true, false),
                "visible nav UI signals must keep navigation alive indefinitely");

        // 5. Truly orphaned foreground nav (> 20s no navCam, no navShared, no nav UI) cleans up properly
        TestHarness.assertTrue(
                MobileCameraOverlay.shouldTickerForceEndNav(true, 10_000L, 35_000L, 5_000L, 35_000L, false, false),
                "orphaned foreground nav without camera or nav UI for 25s must force cleanup");

        // 6. Background detached check
        TestHarness.assertFalse(
                MobileCameraOverlay.shouldTickerForceEndNav(false, 10_000L, 160_000L, 5_000L, 160_000L, false, true),
                "background nav with live navShared must stay alive");
        TestHarness.assertTrue(
                MobileCameraOverlay.shouldTickerForceEndNav(false, 10_000L, 160_000L, 5_000L, 160_000L, false, false),
                "background nav without camera or navShared for >120s must force cleanup");

        // 7. Real Maps exit (Lblyt;->f() -> Shapes.navEnded()) still ends navigation immediately
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.NAV = true;
        MobileSpeedCameras.applyNavigatingState(true);
        Looper.drainMainLooper();
        TestHarness.assertTrue(MobileSpeedCameras.isRealNavPinOverlayActive(), "pins active in nav before navEnded");
        Shapes.navEnded();
        Looper.drainMainLooper();
        TestHarness.assertFalse(MobileSpeedCameras.isNavigating(), "Shapes.navEnded() must stop navigation");
        TestHarness.assertFalse(MobileSpeedCameras.isRealNavPinOverlayActive(), "nav pin overlay stops on Shapes.navEnded()");
    }

    private static void testNavSheetClipAndDrawableGuardsPreventPinCollapse() {
        // 1. Drawable classification guards
        TestHarness.assertFalse(
                MobileCameraOverlay.isPaintedGradientProps(255, null, false, 0),
                "unfilled/stroke-only GradientDrawable must not count as a solid sheet cover");
        TestHarness.assertFalse(
                MobileCameraOverlay.isPaintedGradientProps(255, new int[]{0x40000000, 0xFF000000}, false, 0),
                "semi-transparent gradient must not count as an opaque sheet cover");
        TestHarness.assertTrue(
                MobileCameraOverlay.isPaintedGradientProps(255, new int[]{0xF0121212, 0xF0121212}, false, 0),
                "opaque gradient sheet background should be detected");
        TestHarness.assertTrue(
                MobileCameraOverlay.isPaintedGradientProps(255, null, true, 0xFF1E1F20),
                "opaque ColorStateList GradientDrawable should be detected");

        TestHarness.assertFalse(
                MobileCameraOverlay.isPaintedFallbackProps(200, android.graphics.PixelFormat.TRANSLUCENT),
                "translucent fallback drawable must not trigger full-screen sheet clip");
        TestHarness.assertTrue(
                MobileCameraOverlay.isPaintedFallbackProps(255, android.graphics.PixelFormat.OPAQUE),
                "opaque fallback drawable should be detected");

        // 2. Navigation sheet top calculation guards (1080x2200 phone @ 2.5x density)
        int winTop = 0;
        int winH = 2200;
        float d = 2.5f;
        int minBaseW = 540;

        // 2a. Stray full-screen HUD wrapper during navigation must be ignored (returns -1 -> no 0px clip)
        int[] fsTop = new int[]{0};
        int[] fsBot = new int[]{2200};
        int[] fsW = new int[]{1080};
        int[] fsH = new int[]{2200};
        TestHarness.assertEquals(-1,
                MobileCameraOverlay.computeSheetTopPx(winTop, winH, d, true, 1, fsTop, fsBot, fsW, fsH, minBaseW),
                "full-screen container during nav must never collapse clipH to 0");

        // 2b. Bottom ETA bar + tall HUD wrapper starting near top during nav must keep visible map open
        int[] navTop = new int[]{1880, 90};
        int[] navBot = new int[]{2200, 1890};
        int[] navW = new int[]{1080, 1080};
        int[] navH = new int[]{320, 1800};
        int navSheetY = MobileCameraOverlay.computeSheetTopPx(winTop, winH, d, true, 2, navTop, navBot, navW, navH, minBaseW);
        TestHarness.assertEquals(1880, navSheetY,
                "top-anchored HUD wrapper during nav must not drag bottom ETA clip to top");

        // 2c. Contiguous header climb during nav must stop below upper turn cards (< 34% winH)
        int[] climbTop = new int[]{1880, 1500, 1100, 700, 90};
        int[] climbBot = new int[]{2200, 1882, 1502, 1102, 702};
        int[] climbW = new int[]{1080, 1080, 1080, 1080, 1080};
        int[] climbH = new int[]{320, 382, 402, 402, 612};
        int climbRes = MobileCameraOverlay.computeSheetTopPx(winTop, winH, d, true, 5, climbTop, climbBot, climbW, climbH, minBaseW);
        TestHarness.assertTrue(climbRes >= Math.round(winH * 0.34f),
                "nav climb loop must never climb into top turn-card zone (got " + climbRes + ")");

        // 2d. Contiguous header in browse mode still climbs cleanly onto sheet drag handle
        int[] brTop = new int[]{700, 620};
        int[] brBot = new int[]{2200, 704};
        int[] brW = new int[]{1080, 1080};
        int[] brH = new int[]{1500, 84};
        TestHarness.assertEquals(620,
                MobileCameraOverlay.computeSheetTopPx(winTop, winH, d, false, 2, brTop, brBot, brW, brH, minBaseW),
                "browse mode pulled-up sheet must climb onto its contiguous handle bar");

        // 2e. Punch-hole/cutout portrait nav HUD wrapper (~6.5% top inset, 75% screen height) & landscape wrapper
        //     must be ignored during navigation so marker clipH never collapses
        int[] cutoutTop = new int[]{145};
        int[] cutoutBot = new int[]{1800};
        int[] cutoutW = new int[]{1080};
        int[] cutoutH = new int[]{1655};
        TestHarness.assertEquals(-1,
                MobileCameraOverlay.computeSheetTopPx(winTop, winH, d, true, 1, cutoutTop, cutoutBot, cutoutW, cutoutH, minBaseW),
                "cutout-below HUD wrapper (~6.5% top, 75% height) during nav must not collapse clipH");

        int landH = 1080;
        int landMinW = 960;
        int[] landTop = new int[]{110, 920};
        int[] landBot = new int[]{920, 1080};
        int[] landW = new int[]{1920, 1920};
        int[] landHArr = new int[]{810, 160};
        TestHarness.assertEquals(920,
                MobileCameraOverlay.computeSheetTopPx(winTop, landH, d, true, 2, landTop, landBot, landW, landHArr, landMinW),
                "landscape HUD wrapper (~10% top, 75% height) must not override bottom ETA bar");
    }

    private static void testNavPreNavDrivingModeAndColdStartViewportFallback() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.NAV = true;

        // 1. Pre-nav driving heartbeat right before navCam() flips navigating=true must survive nav transition
        //    and prevent a transient minModeStyle(false) from killing nav pins
        Steer.onLiveDrivingStyle(true);
        SystemClock.advanceTestMs(400L);
        MobileSpeedCameras.applyNavigatingState(true);
        Looper.drainMainLooper();
        Steer.onLiveDrivingStyle(false);
        Looper.drainMainLooper();
        TestHarness.assertFalse(Steer.isNonDrivingNavSuppressed(),
                "pre-nav driving heartbeat within 5s must block spurious onLiveDrivingStyle(false) in nav");
        TestHarness.assertTrue(MobileSpeedCameras.isRealNavPinOverlayActive(),
                "nav pin overlay must stay active when pre-nav driving signal fired");

        // 2. Directions preview in MODE_DRIVE (0) held for >15s (e.g., 45s) before tapping Start must still
        //    remember driving mode and resist spurious minModeStyle(false)
        TestHarness.resetAllState();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.NAV = true;
        Steer.directionsMode = 0; // MODE_DRIVE
        Steer.directionsModeElapsed = SystemClock.elapsedRealtime();
        Steer.routeClosedSinceSession = false;
        SystemClock.advanceTestMs(45_000L);
        MobileSpeedCameras.applyNavigatingState(true);
        Looper.drainMainLooper();
        Steer.onLiveDrivingStyle(false);
        Looper.drainMainLooper();
        TestHarness.assertFalse(Steer.isNonDrivingNavSuppressed(),
                "MODE_DRIVE held >15s before Start must remain unsuppressed on spurious minModeStyle(false)");
        TestHarness.assertTrue(MobileSpeedCameras.isRealNavPinOverlayActive(),
                "nav pin overlay must stay active after >15s MODE_DRIVE route preview");

        // 3. Cold-start nav without lastLocation and without BlitzerApiClient cache must fall back to map viewport
        MobileSpeedCameras.lastLocation = null;
        BlitzerApiClient.fetchedLat = Double.NaN;
        BlitzerApiClient.fetchedLng = Double.NaN;
        MapsCameraBridge.lastLiveCamLat = 48.137154;
        MapsCameraBridge.lastLiveCamLng = 11.576124;
        MapsCameraBridge.lastLiveCamZoom = 15.0f;
        double[] coords = MobileSpeedCameras.resolveQueryCoords(false);
        TestHarness.assertNotNull(coords, "cold-start nav without GPS fix must resolve map camera viewport coords");
        TestHarness.assertApprox(48.137154, coords[0], 1e-5, "resolved cold-start nav lat");
        TestHarness.assertApprox(11.576124, coords[1], 1e-5, "resolved cold-start nav lng");
    }
}
