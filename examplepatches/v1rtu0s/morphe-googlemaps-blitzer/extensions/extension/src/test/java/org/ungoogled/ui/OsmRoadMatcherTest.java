package org.ungoogled.ui;

import android.os.SystemClock;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests real OsmRoadMatcher Overpass RoadTile fetch/parsing, divided highway oneway directional
 * locks, off-ramp suppression, perpendicular cross-street/street-token rejection, and >5 km gap resets.
 */
final class OsmRoadMatcherTest {
    private OsmRoadMatcherTest() {}

    static void runAll() throws Exception {
        testOverpassRoadTileFetchAndDividedHighwayLock();
        testCrossStreetAndStreetTokenMismatchRejection();
        testLargeBreadcrumbGapResetsHistory();
    }

    private static void testOverpassRoadTileFetchAndDividedHighwayLock() throws Exception {
        TestHarness.resetAllState();
        // Synthetic Overpass road tile around 52.5000, 13.4000:
        // Way 10: A100 Northbound motorway (oneway=yes), heading ~0 deg along lng=13.4000
        // Way 11: A100 Southbound motorway (oneway=yes), heading ~180 deg along lng=13.39965 (~24m West!)
        // Way 12: A100 Exit 12 Ramp (motorway_link), branching NE at 52.5020 from NB carriageway
        // Way 13: Cross Street (primary), running W->E at lat=52.5030
        String osmJson = "{\"elements\":["
                + "{\"type\":\"way\",\"id\":10,\"tags\":{\"highway\":\"motorway\",\"name\":\"A 100 Nord\",\"ref\":\"A 100\",\"oneway\":\"yes\"},"
                + "\"geometry\":[{\"lat\":52.4950,\"lon\":13.4000},{\"lat\":52.5000,\"lon\":13.4000},{\"lat\":52.5050,\"lon\":13.4000}]},"
                + "{\"type\":\"way\",\"id\":11,\"tags\":{\"highway\":\"motorway\",\"name\":\"A 100 Sued\",\"ref\":\"A 100\",\"oneway\":\"yes\"},"
                + "\"geometry\":[{\"lat\":52.5050,\"lon\":13.39965},{\"lat\":52.5000,\"lon\":13.39965},{\"lat\":52.4950,\"lon\":13.39965}]},"
                + "{\"type\":\"way\",\"id\":12,\"tags\":{\"highway\":\"motorway_link\",\"name\":\"Ausfahrt Kurfürstendamm\",\"oneway\":\"yes\"},"
                + "\"geometry\":[{\"lat\":52.5020,\"lon\":13.4000},{\"lat\":52.5035,\"lon\":13.4020}]},"
                + "{\"type\":\"way\",\"id\":13,\"tags\":{\"highway\":\"primary\",\"name\":\"Bundesallee\",\"ref\":\"B 1\"},"
                + "\"geometry\":[{\"lat\":52.5030,\"lon\":13.3960},{\"lat\":52.5030,\"lon\":13.4040}]}"
                + "]}";

        OverpassMockHandler handler = new OverpassMockHandler(osmJson);
        HttpServer server = TestHarness.startLoopbackServer(handler);
        try {
            int port = server.getAddress().getPort();
            BlitzerApiClient.OVERPASS_SERVERS = new String[]{"http://127.0.0.1:" + port + "/api/interpreter"};

            OsmRoadMatcher.RoadTile tile = OsmRoadMatcher.fetchOverpassRoadTile(52.5000, 13.4000);
            TestHarness.assertNotNull(tile, "Overpass RoadTile parsed from loopback HTTP");
            TestHarness.assertEquals(4, tile.ways.size(), "expected 4 ways in RoadTile");
            OsmRoadMatcher.cachedRoadTile = tile;

            // Record northbound driving breadcrumbs on Way 10 (heading ~0 deg)
            long t0 = SystemClock.elapsedRealtime();
            OsmRoadMatcher.recordDriveBreadcrumb(52.4970, 13.4000, 27.0f, 0f, t0);
            SystemClock.advanceTestMs(2_000L);
            OsmRoadMatcher.recordDriveBreadcrumb(52.4976, 13.4000, 27.0f, 0f, SystemClock.elapsedRealtime());
            SystemClock.advanceTestMs(2_000L);
            OsmRoadMatcher.recordDriveBreadcrumb(52.4982, 13.4000, 27.0f, 0f, SystemClock.elapsedRealtime());

            List<OsmRoadMatcher.TrackFix> track = OsmRoadMatcher.snapshotRecentDriveTrack(SystemClock.elapsedRealtime());
            double hdg = OsmRoadMatcher.computeSmoothedDrivenHeading(52.4982, 13.4000, 27.0f, 0f, track);
            TestHarness.assertTrue(Math.abs(hdg) < 10.0 || hdg > 350.0, "expected northbound driven heading");

            OsmRoadMatcher.DriverWayLock lock = OsmRoadMatcher.lockDriverOntoRoadWay(tile, 52.4982, 13.4000, hdg, track);
            TestHarness.assertNotNull(lock, "expected lock onto northbound A100");
            TestHarness.assertEquals(10L, lock.way.id, "must lock onto NB carriageway Way 10, not SB Way 11");
            TestHarness.assertContains(OsmRoadMatcher.formatMatchedRoadReason(lock.way), "A 100", "reason includes ref");

            // Trap ahead on NB carriageway (Way 10) vs opposite SB carriageway (Way 11) vs off-ramp (Way 12)
            MobileSpeedCameras.MobileCamera nbTrap = TestHarness.makeCam(
                    "blz:nb", 52.5025, 13.4000, MobileSpeedCameras.KIND_MOBILE_SPEED, "80 km/h", 80, "A 100", 5);
            MobileSpeedCameras.MobileCamera sbTrap = TestHarness.makeCam(
                    "blz:sb", 52.5025, 13.39965, MobileSpeedCameras.KIND_MOBILE_SPEED, "80 km/h", 80, "A 100", 5);
            MobileSpeedCameras.MobileCamera rampTrap = TestHarness.makeCam(
                    "blz:ramp", 52.5035, 13.4020, MobileSpeedCameras.KIND_MOBILE_SPEED, "40 km/h", 40, "Ausfahrt", 2);

            OsmRoadMatcher.RoadMatchedCandidate best = OsmRoadMatcher.findClosestTrapAlongRoadGraph(
                    tile, lock, 900.0, Arrays.asList(sbTrap, rampTrap, nbTrap));
            TestHarness.assertNotNull(best, "NB trap ahead should match via road graph");
            TestHarness.assertEquals("blz:nb", best.cam.id,
                    "only NB carriageway trap selected; SB opposite carriageway & diverging off-ramp excluded");

            // Also verify direct directional conflict test rejects opposite carriageway oneway=yes SB trap
            boolean sbConflict = OsmRoadMatcher.isTrapConflictingWithRouteDirection(
                    52.5025, 13.39965, 52.5025, 13.4000, 0.0, 23.8, false, "A 100");
            TestHarness.assertTrue(sbConflict, "SB oneway=yes carriageway must conflict with NB heading");

            boolean nbConflict = OsmRoadMatcher.isTrapConflictingWithRouteDirection(
                    52.5025, 13.4000, 52.5025, 13.4000, 0.0, 0.0, false, "A 100");
            TestHarness.assertFalse(nbConflict, "same-carriageway NB trap must NOT conflict");
        } finally {
            server.stop(0);
        }
    }

    private static void testCrossStreetAndStreetTokenMismatchRejection() {
        TestHarness.resetAllState();
        // Two perpendicular two-way roads meeting at 52.5100, 13.4100:
        // Way 20: Friedrichstrasse (N-S)
        // Way 21: Leipziger Strasse (W-E)
        OsmRoadMatcher.RoadWay nsRoad = new OsmRoadMatcher.RoadWay(
                20L, "Friedrichstrasse", "", 0, false, 4,
                new double[]{52.5080, 13.4100, 52.5120, 13.4100}, 2,
                52.5080, 52.5120, 13.4100, 13.4100);
        OsmRoadMatcher.RoadWay ewRoad = new OsmRoadMatcher.RoadWay(
                21L, "Leipziger Strasse", "B 1", 0, false, 4,
                new double[]{52.5100, 13.4070, 52.5100, 13.4130}, 2,
                52.5100, 52.5100, 13.4070, 13.4130);

        OsmRoadMatcher.cachedRoadTile = new OsmRoadMatcher.RoadTile(
                52.5100, 13.4100, Math.cos(Math.toRadians(52.5100)),
                System.currentTimeMillis(),
                Arrays.asList(nsRoad, ewRoad),
                Collections.emptyMap());

        // Trap sitting ~14m West of the N-S route, right on perpendicular E-W Leipziger Strasse
        boolean conflictPerp = OsmRoadMatcher.isTrapConflictingWithRouteDirection(
                52.5100, 13.40978, 52.5100, 13.4100, 0.0, 14.8, false, "Leipziger Strasse");
        TestHarness.assertTrue(conflictPerp,
                "trap perched on perpendicular cross-street with mismatched street name must be rejected");

        // Route point itself matches a trap named "Friedrichstrasse" on Friedrichstrasse -> accepted
        boolean conflictSame = OsmRoadMatcher.isTrapConflictingWithRouteDirection(
                52.5105, 13.41002, 52.5105, 13.4100, 0.0, 1.5, false, "Friedrichstrasse");
        TestHarness.assertFalse(conflictSame, "trap on matching street must NOT be rejected");
    }

    private static void testLargeBreadcrumbGapResetsHistory() {
        TestHarness.resetAllState();
        long t0 = SystemClock.elapsedRealtime();
        // Record points in Berlin
        OsmRoadMatcher.recordDriveBreadcrumb(52.5200, 13.4050, 15.0f, 90f, t0);
        SystemClock.advanceTestMs(2_000L);
        OsmRoadMatcher.recordDriveBreadcrumb(52.5200, 13.4060, 15.0f, 90f, SystemClock.elapsedRealtime());
        TestHarness.assertEquals(2, OsmRoadMatcher.snapshotRecentDriveTrack(SystemClock.elapsedRealtime()).size(),
                "expected 2 Berlin breadcrumbs");

        // Teleport >5km away -> recordDriveBreadcrumb must reset stale track rather than bridging across cities
        SystemClock.advanceTestMs(3_000L);
        OsmRoadMatcher.recordDriveBreadcrumb(52.6000, 13.5000, 20.0f, 180f, SystemClock.elapsedRealtime());
        List<OsmRoadMatcher.TrackFix> afterJump = OsmRoadMatcher.snapshotRecentDriveTrack(SystemClock.elapsedRealtime());
        TestHarness.assertEquals(1, afterJump.size(), ">5 km jump must reset breadcrumb ring buffer to 1 fix");
        TestHarness.assertApprox(52.6000, afterJump.get(0).lat, 1e-6, "retained latest post-jump fix");
    }

    static final class OverpassMockHandler implements HttpHandler {
        private final String responseBody;

        OverpassMockHandler(String responseBody) {
            this.responseBody = responseBody;
        }

        @Override
        public void handle(HttpExchange ex) throws IOException {
            TestHarness.sendResponse(ex, 200, responseBody);
        }
    }
}
