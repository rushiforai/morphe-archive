package org.ungoogled.ui;

import android.os.SystemClock;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests real BlitzerApiClient JSON parsing, cluster drill-down, dedupe/eviction, spatial cache,
 * warm disk cache persistence, and HTTP 429 rate-limit backoff against a loopback HTTP server.
 */
final class BlitzerApiClientTest {
    private BlitzerApiClientTest() {}

    static void runAll() throws Exception {
        testParseAtudoTypesAndClusters();
        testMergeAndDedupePriorityAndCleanEviction();
        testSpatialGridDedupeBoundaryAndCategories();
        testSpatialCoverageAndWarmDiskCache();
        testLoopbackClusterDrilldownAndRateLimitBackoff();
        testScanPulseAndNewTrapRevealNativePins();
    }

    private static void testParseAtudoTypesAndClusters() throws Exception {
        String json = "{"
                + "\"pois\":["
                + "{\"id\":\"101\",\"lat\":52.5200,\"lng\":13.4050,\"type\":\"1\",\"vmax\":\"50\",\"counter\":\"4\","
                + "\"create_date\":\"2026-05-01 08:15:00\",\"confirm_date\":\"2026-05-01 08:40:00\","
                + "\"address\":{\"street\":\"Alexanderplatz\"}},"
                + "{\"id\":\"102\",\"lat\":52.5220,\"lng\":13.4100,\"type\":\"0\",\"vmax\":\"70\",\"counter\":\"2\","
                + "\"info\":{\"partly_fixed\":\"1\"},\"address\":{\"street\":\"Karl-Marx-Allee\"}},"
                + "{\"id\":\"103\",\"lat\":52.5240,\"lng\":13.4120,\"type\":\"1\",\"vmax\":\"rot\",\"counter\":\"1\","
                + "\"address\":{\"street\":\"Torstr.\"}},"
                + "{\"id\":\"104\",\"lat\":52.5260,\"lng\":13.4150,\"type\":\"107\",\"vmax\":\"50\",\"counter\":\"8\"},"
                + "{\"id\":\"105\",\"lat\":52.5280,\"lng\":13.4180,\"type\":\"110\",\"vmax\":\"80\",\"counter\":\"12\"},"
                + "{\"id\":\"106\",\"lat\":52.5300,\"lng\":13.4200,\"type\":\"vwd\",\"vmax\":\"100\",\"counter\":\"3\","
                + "\"info\":{\"desc\":\"<b>Laser</b><br>Kontrolle\"}},"
                + "{\"lat\":52.5400,\"lng\":13.4300,\"type\":\"1000\",\"counter\":\"9\"}"
                + "]}";

        // includeFixed = false: must drop fixed type=107 and type=110, keep mobile/trailer/partly_fixed/redlight/police + cluster
        BlitzerApiClient.AtudoParseResult mobOnly = BlitzerApiClient.parseAtudoResponse(json, false);
        TestHarness.assertFalse(mobOnly.poisNull, "poisNull should be false");
        TestHarness.assertEquals(1, mobOnly.clusters.size(), "expected 1 type=1000 cluster");
        TestHarness.assertEquals(9, mobOnly.clusters.get(0).count, "cluster count mismatch");
        TestHarness.assertEquals(4, mobOnly.cameras.size(), "expected 4 mobile/trailer/redlight/police cameras");

        MobileSpeedCameras.MobileCamera mobile = findById(mobOnly.cameras, "blz:101");
        MobileSpeedCameras.MobileCamera trailer = findById(mobOnly.cameras, "blz:102");
        MobileSpeedCameras.MobileCamera redlight = findById(mobOnly.cameras, "blz:103");
        MobileSpeedCameras.MobileCamera police = findById(mobOnly.cameras, "blz:106");
        TestHarness.assertNotNull(mobile, "blz:101 mobile missing");
        TestHarness.assertNotNull(trailer, "blz:102 partly_fixed trailer missing");
        TestHarness.assertNotNull(redlight, "blz:103 redlight missing");
        TestHarness.assertNotNull(police, "blz:106 police missing");
        TestHarness.assertEquals(MobileSpeedCameras.KIND_MOBILE_SPEED, mobile.kind, "101 kind");
        TestHarness.assertEquals(50, mobile.speedLimitKmh, "101 speedLimitKmh");
        TestHarness.assertEquals(MobileSpeedCameras.KIND_TRAILER, trailer.kind, "partly_fixed -> trailer");
        TestHarness.assertEquals(MobileSpeedCameras.KIND_MOBILE_REDLIGHT, redlight.kind, "vmax=rot -> redlight");
        TestHarness.assertEquals("", redlight.vmax, "redlight suppresses numeric vmax");
        TestHarness.assertEquals(MobileSpeedCameras.KIND_POLICE, police.kind, "vwd -> police");
        TestHarness.assertEquals("", police.vmax, "police suppresses numeric vmax");
        TestHarness.assertContains(police.infoNote, "Laser", "police infoNote keeps text without HTML tags");
        TestHarness.assertFalse(police.infoNote.contains("<b>"), "HTML tags stripped from infoNote");

        // includeFixed = true: keeps fixed cameras too
        BlitzerApiClient.AtudoParseResult withFixed = BlitzerApiClient.parseAtudoResponse(json, true);
        TestHarness.assertEquals(6, withFixed.cameras.size(), "expected 6 cameras when includeFixed=true");
        TestHarness.assertEquals(MobileSpeedCameras.KIND_FIXED_SPEED, findById(withFixed.cameras, "blz:110".replace("110", "105")).kind, "type 110 fixed");
    }

    private static void testMergeAndDedupePriorityAndCleanEviction() {
        TestHarness.resetAllState();
        long now = System.currentTimeMillis();
        // Two cameras within 35m: Blitzer mobile vs OSM fixed; Blitzer must win over OSM
        MobileSpeedCameras.MobileCamera osmCam = new MobileSpeedCameras.MobileCamera(
                "osm:1", 52.52000, 13.40500, MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50,
                "OsmStr", 1, now, now, "", MobileSpeedCameras.ORIGIN_OSM, now);
        MobileSpeedCameras.MobileCamera blzCam = new MobileSpeedCameras.MobileCamera(
                "blz:1", 52.52010, 13.40510, MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50,
                "BlzStr", 3, now, now, "", MobileSpeedCameras.ORIGIN_BLITZER, now);

        // Stale Blitzer trap inside clean box (must be evicted when fresh scan succeeds with clean box)
        MobileSpeedCameras.MobileCamera goneBlz = new MobileSpeedCameras.MobileCamera(
                "blz:gone", 52.53000, 13.41000, MobileSpeedCameras.KIND_MOBILE_SPEED, "30 km/h", 30,
                "OldStr", 1, now - 600_000L, now - 600_000L, "", MobileSpeedCameras.ORIGIN_BLITZER, now - 60_000L);
        // Active trap outside clean box (must be retained)
        MobileSpeedCameras.MobileCamera outsideBlz = new MobileSpeedCameras.MobileCamera(
                "blz:outside", 52.70000, 13.60000, MobileSpeedCameras.KIND_TRAILER, "80 km/h", 80,
                "Ring", 4, now - 60_000L, now - 30_000L, "", MobileSpeedCameras.ORIGIN_BLITZER, now - 30_000L);

        List<double[]> cleanBoxes = Collections.singletonList(new double[]{52.45, 13.30, 52.60, 13.50});
        List<MobileSpeedCameras.MobileCamera> merged = BlitzerApiClient.mergeAndDedupe(
                Arrays.asList(osmCam, blzCam),
                Arrays.asList(goneBlz, outsideBlz),
                cleanBoxes, 52.52, 13.405);

        TestHarness.assertNotNull(findById(merged, "blz:1"), "Blitzer priority wins dedupe over OSM");
        TestHarness.assertNull(findById(merged, "osm:1"), "OSM duplicate within DEDUPE_METERS dropped");
        TestHarness.assertNull(findById(merged, "blz:gone"), "Gone Blitzer inside clean box evicted");
        TestHarness.assertNotNull(findById(merged, "blz:outside"), "Outside Blitzer retained");
    }

    private static void testSpatialGridDedupeBoundaryAndCategories() {
        TestHarness.resetAllState();
        long now = System.currentTimeMillis();
        // Straddle 0.0012 lat / 0.0050 lng spatial grid boundary (52.5600 / 13.4500) within ~25m (< DEDUPE_METERS)
        MobileSpeedCameras.MobileCamera camA = new MobileSpeedCameras.MobileCamera(
                "blz:a", 52.55992, 13.44990, MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50,
                "Nord", 5, now, now, "", MobileSpeedCameras.ORIGIN_BLITZER, now);
        MobileSpeedCameras.MobileCamera camB = new MobileSpeedCameras.MobileCamera(
                "blz:b", 52.56008, 13.45010, MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50,
                "Nord", 1, now, now, "", MobileSpeedCameras.ORIGIN_BLITZER, now);
        // Police at the exact same spot as camA must NOT be deduplicated away
        MobileSpeedCameras.MobileCamera police = new MobileSpeedCameras.MobileCamera(
                "blz:pol", 52.55995, 13.44992, MobileSpeedCameras.KIND_POLICE, "", 0,
                "Nord", 2, now, now, "", MobileSpeedCameras.ORIGIN_BLITZER, now);
        // Farther trap (~140m away) in adjacent cell must be preserved
        MobileSpeedCameras.MobileCamera camFar = new MobileSpeedCameras.MobileCamera(
                "blz:far", 52.56120, 13.44990, MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50,
                "Sued", 2, now, now, "", MobileSpeedCameras.ORIGIN_BLITZER, now);

        List<MobileSpeedCameras.MobileCamera> merged = BlitzerApiClient.mergeAndDedupe(
                Arrays.asList(camB, camA, police, camFar),
                Collections.<MobileSpeedCameras.MobileCamera>emptyList(),
                Collections.<double[]>emptyList(), 52.56, 13.45);
        TestHarness.assertNotNull(findById(merged, "blz:a"), "Higher-confirmation trap across grid cell boundary wins");
        TestHarness.assertNull(findById(merged, "blz:b"), "Lower-confirmation duplicate across grid boundary dropped");
        TestHarness.assertNotNull(findById(merged, "blz:pol"), "Police marker at same spot preserved");
        TestHarness.assertNotNull(findById(merged, "blz:far"), "Distinct trap beyond DEDUPE_METERS preserved");
    }

    private static void testSpatialCoverageAndWarmDiskCache() {
        TestHarness.resetAllState();
        TestHarness.TestAppContext ctx = TestHarness.ensureApp();
        long t0 = SystemClock.elapsedRealtime();
        long wall = System.currentTimeMillis();

        BlitzerApiClient.recordFetchedRegion(52.52, 13.40, 0.16, 0.25, t0, wall);
        TestHarness.assertTrue(
                BlitzerApiClient.isPointCoveredByFreshRegion(52.54, 13.42, 60_000L),
                "inner point should be covered by fresh region");
        TestHarness.assertTrue(
                BlitzerApiClient.isViewportCoveredByCache(52.52, 13.40, 0.08, 0.10, 60_000L),
                "sub-viewport should be covered by cached region");
        TestHarness.assertFalse(
                BlitzerApiClient.isPointCoveredByFreshRegion(53.55, 9.99, 60_000L),
                "distant city must NOT be covered by Berlin region");

        MobileSpeedCameras.SOURCE_MODE = MobileSpeedCameras.SOURCE_BLITZER_ALL;
        List<MobileSpeedCameras.MobileCamera> savedList = Collections.singletonList(
                TestHarness.makeCam("blz:warm1", 52.521, 13.406, MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "TestAllee", 3));
        BlitzerApiClient.saveWarmCache(52.52, 13.40, 0.16, 0.25, wall, savedList);

        // Wrong sourceMode must reject warm cache
        BlitzerApiClient.cached = Collections.emptyList();
        BlitzerApiClient.clearSpatialCoverageCache();
        MobileSpeedCameras.SOURCE_MODE = MobileSpeedCameras.SOURCE_BLITZER_MOBILE;
        BlitzerApiClient.loadWarmCache(ctx);
        TestHarness.assertEquals(0, BlitzerApiClient.cached.size(), "warm cache must reject mismatched sourceMode");

        // Matching sourceMode restores cached traps & regions
        MobileSpeedCameras.SOURCE_MODE = MobileSpeedCameras.SOURCE_BLITZER_ALL;
        BlitzerApiClient.loadWarmCache(ctx);
        TestHarness.assertEquals(1, BlitzerApiClient.cached.size(), "warm cache should restore camera");
        TestHarness.assertEquals("blz:warm1", BlitzerApiClient.cached.get(0).id, "restored camera id");
    }

    private static void testLoopbackClusterDrilldownAndRateLimitBackoff() throws Exception {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.SOURCE_MODE = MobileSpeedCameras.SOURCE_BLITZER_MOBILE;

        AtudoMockHandler handler = new AtudoMockHandler();
        HttpServer server = TestHarness.startLoopbackServer(handler);
        try {
            int port = server.getAddress().getPort();
            BlitzerApiClient.BLITZER_BASE = "http://127.0.0.1:" + port;

            // Overview scan returns a cluster (z=14) -> executeViewportScan must automatically drill down at z=16 (and resolve leaf camera!)
            BlitzerApiClient.executeViewportScan(52.52, 13.40, 0.10, 0.15);
            TestHarness.assertTrue(handler.overviewHits.get() >= 1, "expected overview z<=15 query");
            TestHarness.assertTrue(handler.drillHits.get() >= 1, "expected automatic cluster drill-down z>=16 query");
            TestHarness.assertNotNull(findById(BlitzerApiClient.cached, "blz:drill1"),
                    "drilled-down mobile camera must be cached");
            TestHarness.assertEquals(MobileSpeedCameras.RENDER_NATIVE, MobileSpeedCameras.RENDER_MODE,
                    "RENDER_NATIVE must be active by default");
            TestHarness.assertTrue(MobileCameraOverlay.hasPinRevealIdForTest("blz:drill1"),
                    "newly discovered trap must trigger native-pin reveal pulse");
            TestHarness.assertTrue(MobileCameraOverlay.shouldShowSpotlightForTest(),
                    "spotlight view must activate for newly found traps in RENDER_NATIVE mode");

            // Now simulate HTTP 429 rate limiting and ensure blitzerRestUntilMs backoff kicks in
            handler.force429 = true;
            BlitzerApiClient.blitzerRestUntilMs = 0L;
            BlitzerApiClient.fetchBlitzer(53.55, 9.99, Float.NaN, false);
            TestHarness.assertTrue(BlitzerApiClient.blitzerRestUntilMs > System.currentTimeMillis(),
                    "HTTP 429 must arm blitzerRestUntilMs cooldown");
            TestHarness.assertContains(BlitzerApiClient.lastError, "429", "lastError reports 429");
        } finally {
            server.stop(0);
        }
    }

    private static void testScanPulseAndNewTrapRevealNativePins() {
        TestHarness.resetAllState();
        TestHarness.ensureApp();
        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.BATTERY_SAVER = false;
        MobileSpeedCameras.RENDER_MODE = MobileSpeedCameras.RENDER_NATIVE;

        // 1) New-trap reveal arms in RENDER_NATIVE and expires after ~1.75s
        java.util.Set<String> found = new java.util.HashSet<>();
        found.add("blz:new_native_1");
        MobileCameraOverlay.notifyNewlyFoundTraps(found);
        TestHarness.assertTrue(MobileCameraOverlay.hasPinRevealIdForTest("blz:new_native_1"),
                "found trap id must be armed for pulse in RENDER_NATIVE mode");
        TestHarness.assertTrue(MobileCameraOverlay.shouldShowSpotlightForTest(),
                "spotlight pulse active on newly found trap");
        SystemClock.advanceTestMs(2_000L);
        TestHarness.assertFalse(MobileCameraOverlay.shouldShowSpotlightForTest(),
                "pin reveal pulse expires cleanly after duration");

        // 2) Manual Radar FAB scan arms spotlight in RENDER_NATIVE and clears immediately on entering navigation
        MobileCameraOverlay.notifyScanStarted();
        MobileCameraOverlay.notifyScanFinished();
        TestHarness.assertTrue(MobileCameraOverlay.shouldShowSpotlightForTest(),
                "manual radar scan spotlight stays active in RENDER_NATIVE mode");
        MobileCameraOverlay.onEnteredNavigation();
        TestHarness.assertFalse(MobileCameraOverlay.shouldShowSpotlightForTest(),
                "entering navigation clears spotlight pulse");

        // 3) Battery saver suppresses automatic new-trap pulse
        MobileSpeedCameras.BATTERY_SAVER = true;
        MobileCameraOverlay.notifyNewlyFoundTraps(found);
        TestHarness.assertFalse(MobileCameraOverlay.shouldShowSpotlightForTest(),
                "battery saver suppresses new-trap reveal pulse");
    }

    private static MobileSpeedCameras.MobileCamera findById(List<MobileSpeedCameras.MobileCamera> list, String id) {
        for (int i = 0; i < list.size(); i++) {
            if (id.equals(list.get(i).id)) return list.get(i);
        }
        return null;
    }

    static final class AtudoMockHandler implements HttpHandler {
        final AtomicInteger overviewHits = new AtomicInteger();
        final AtomicInteger drillHits = new AtomicInteger();
        volatile boolean force429 = false;

        @Override
        public void handle(HttpExchange ex) throws IOException {
            if (force429) {
                TestHarness.sendResponse(ex, 429, "{\"error\":\"rate_limited\"}");
                return;
            }
            String q = ex.getRequestURI().getQuery();
            if (q != null && (q.contains("z=17") || q.contains("z=16"))) {
                drillHits.incrementAndGet();
                String body = "{\"pois\":[{\"id\":\"drill1\",\"lat\":52.5215,\"lng\":13.4065,\"type\":\"1\",\"vmax\":\"60\",\"counter\":\"5\",\"address\":{\"street\":\"Friedrichstr.\"}}]}";
                TestHarness.sendResponse(ex, 200, body);
            } else if (q != null && q.contains("z=15")) {
                String body = "{\"pois\":[{\"lat\":52.5215,\"lng\":13.4065,\"type\":\"1000\",\"counter\":\"2\"}]}";
                TestHarness.sendResponse(ex, 200, body);
            } else {
                overviewHits.incrementAndGet();
                String body = "{\"pois\":[{\"lat\":52.5215,\"lng\":13.4065,\"type\":\"1000\",\"counter\":\"3\"}]}";
                TestHarness.sendResponse(ex, 200, body);
            }
        }
    }
}
