package org.ungoogled.mockgps;

import java.util.List;

/**
 * JVM unit tests verifying RouteMock GPS geometry, trap alignment,
 * presets, route reversal, JSON persistence, GPX import, OSRM/Nominatim parsing,
 * and URL/coordinate extraction.
 */
public final class MockRouteEngineTest {
    public static void main(String[] args) throws Exception {
        testDefaultRouteGeometryAndTraps();
        testVelocityStepKinematics();
        testPresetsReversalAndJsonRoundTrip();
        testCoordsAndUrlExtraction();
        testOsrmAndNominatimParsing();
        testGpxParsing();
        System.out.println("MockRouteEngineTest: ALL PASSED");
    }

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError("MockRouteEngineTest FAIL: " + msg);
    }

    private static void checkApprox(double exp, double act, double tol, String msg) {
        if (Double.isNaN(act) || Math.abs(exp - act) > tol) {
            throw new AssertionError("MockRouteEngineTest FAIL: " + msg + " expected=" + exp + " got=" + act);
        }
    }

    private static void testDefaultRouteGeometryAndTraps() {
        MockRouteEngine.RouteGeometry g = MockRouteEngine.defaultRoute();
        check(g != null && g.pointCount() == 79, "built-in route has 79 OSRM road vertices");
        checkApprox(1092.6, g.totalLengthM, 15.0, "total route length ~ 1.09 km");

        for (MockRouteEngine.FixedTrap trap : MockRouteEngine.FIXED_TRAPS) {
            double[] posAtTrap = g.sampleAtDistance(trap.distAlongRouteM);
            double distM = MockRouteEngine.haversineM(posAtTrap[0], posAtTrap[1], trap.lat, trap.lng);
            check(distM <= 12.0, "Trap " + trap.id + " must lie within 12m of road polyline (got " + distM + "m)");
        }

        double[] mid = g.sampleAtDistance(550.0);
        check(mid[2] > 280.0 && mid[2] < 340.0, "WNW heading along Reichpietschufer (got " + mid[2] + ")");

        MockRouteEngine.FixedTrap t1 = MockRouteEngine.nextTrapAhead(100.0);
        check(t1 != null && "759".equals(t1.id), "first trap is 759 at 365m");
        MockRouteEngine.FixedTrap t2 = MockRouteEngine.nextTrapAhead(450.0);
        check(t2 != null && "105033".equals(t2.id), "second trap is 105033 at 866m");
        MockRouteEngine.FixedTrap done = MockRouteEngine.nextTrapAhead(950.0);
        check(done == null, "after 950m all traps passed");
    }

    private static void testVelocityStepKinematics() {
        float acc = MockRouteEngine.stepVelocityMs(0f, 16.67f, 1.0);
        checkApprox(MockRouteEngine.ACCEL_MS2, acc, 0.01, "1s acceleration clamped to ACCEL_MS2");
        float dec = MockRouteEngine.stepVelocityMs(20f, 0f, 1.0);
        checkApprox(20.0 - MockRouteEngine.BRAKE_DECEL_MS2, dec, 0.01, "1s braking clamped to BRAKE_DECEL_MS2");
        float steady = MockRouteEngine.stepVelocityMs(13.89f, 13.89f, 0.5);
        checkApprox(13.89f, steady, 0.001, "steady cruise speed holds exact");
    }

    private static void testPresetsReversalAndJsonRoundTrip() throws Exception {
        List<MockRouteEngine.MockRoute> presets = MockRouteEngine.presetRoutes();
        check(presets.size() >= 2, "at least 2 built-in presets");
        MockRouteEngine.MockRoute loop = MockRouteEngine.findPreset(MockRouteEngine.ROUTE_ID_LOOP);
        check(loop != null, "loop preset exists");
        checkApprox(MockRouteEngine.defaultRoute().totalLengthM * 2.0, loop.geometry.totalLengthM, 20.0,
                "out-and-back loop ~ 2x length");

        MockRouteEngine.MockRoute def = MockRouteEngine.defaultMockRoute();
        MockRouteEngine.MockRoute rev = def.reversed("rev_test");
        checkApprox(def.geometry.endLat(), rev.geometry.startLat(), 1e-6, "reversed start == original end");
        checkApprox(def.geometry.startLng(), rev.geometry.endLng(), 1e-6, "reversed end == original start");
        check(rev.traps.length == 0, "reversed route clears one-way directional traps");
        check(rev.title.contains("Reichpietschufer") && rev.title.contains("Hallesches Ufer"),
                "reversed title swaps endpoints");

        String json = def.toJson().toString();
        MockRouteEngine.MockRoute parsed = MockRouteEngine.MockRoute.fromJsonString(json);
        check(parsed != null, "JSON round-trip succeeds");
        check(def.id.equals(parsed.id), "id survives JSON round-trip");
        check(parsed.geometry.pointCount() == def.geometry.pointCount(), "points survive JSON round-trip");
        check(parsed.traps.length == def.traps.length, "traps survive JSON round-trip");
    }

    private static void testCoordsAndUrlExtraction() {
        double[] c1 = MockRouteEngine.parseCoordsFromText("52.520008, 13.404954");
        check(c1 != null, "direct decimal coords parse");
        checkApprox(52.520008, c1[0], 1e-6, "lat parsed");
        checkApprox(13.404954, c1[1], 1e-6, "lng parsed");

        double[] c2 = MockRouteEngine.parseCoordsFromText(
                "https://www.google.com/maps/place/Brandenburg+Gate/@52.5162746,13.3777041,17z");
        check(c2 != null, "Maps @lat,lng URL parses");
        checkApprox(52.5162746, c2[0], 1e-6, "URL lat parsed");
        checkApprox(13.3777041, c2[1], 1e-6, "URL lng parsed");

        double[] c3 = MockRouteEngine.parseCoordsFromText("geo:48.1351,11.5820?q=Munich");
        check(c3 != null, "geo URI parses");
        checkApprox(48.1351, c3[0], 1e-4, "geo lat");

        check(MockRouteEngine.parseCoordsFromText("Alexanderplatz Berlin") == null,
                "plain address query should not be misparsed as coords");
    }

    private static void testOsrmAndNominatimParsing() throws Exception {
        String osrmSample = "{\"code\":\"Ok\",\"routes\":[{\"duration\":185.4,\"geometry\":{\"type\":\"LineString\","
                + "\"coordinates\":[[13.379749,52.499369],[13.376792,52.502056],[13.368862,52.506203]]}}]}";
        MockRouteEngine.MockRoute r = MockRouteEngine.parseOsrmRouteJson("c1", "Test A \u2192 B", osrmSample);
        check(r != null && r.geometry.pointCount() == 3, "OSRM route parsed 3 points");
        checkApprox(52.499369, r.geometry.startLat(), 1e-6, "GeoJSON [lng,lat] mapped to lat");
        checkApprox(13.368862, r.geometry.endLng(), 1e-6, "GeoJSON [lng,lat] mapped to lng");
        check(r.custom, "OSRM route marked custom");

        String nomSample = "[{\"lat\":\"52.5219184\",\"lon\":\"13.4132147\",\"display_name\":\"Alexanderplatz, Mitte, Berlin, Germany\"}]";
        MockRouteEngine.PlaceCandidate cand = MockRouteEngine.parseNominatimJson(nomSample);
        check(cand != null, "Nominatim candidate parsed");
        checkApprox(52.5219184, cand.lat, 1e-6, "Nominatim lat");
        check(cand.label.contains("Alexanderplatz"), "Nominatim short label kept");
    }

    private static void testGpxParsing() throws Exception {
        String gpx = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<gpx version=\"1.1\"><trk><name>City Cruise</name><trkseg>"
                + "<trkpt lat=\"52.500\" lon=\"13.370\"></trkpt>"
                + "<trkpt lat=\"52.505\" lon=\"13.375\"></trkpt>"
                + "<trkpt lat=\"52.510\" lon=\"13.380\"></trkpt>"
                + "</trkseg></trk></gpx>";
        MockRouteEngine.MockRoute r = MockRouteEngine.parseGpx("gpx1", "Fallback", gpx);
        check("City Cruise".equals(r.title), "GPX track name preserved");
        check(r.geometry.pointCount() == 3, "GPX track points loaded");
        checkApprox(13.380, r.geometry.endLng(), 1e-6, "GPX end lon preserved");
    }
}
