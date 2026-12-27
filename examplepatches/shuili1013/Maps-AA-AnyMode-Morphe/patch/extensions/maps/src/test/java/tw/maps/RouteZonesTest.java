package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import tw.maps.RouteZones.Match;

public class RouteZonesTest {
    /** Both ends of real zones, in the order of rising kilometres: 台7乙線 5.3K-8.1K, 台2線 73.7K-79.6K and 79.7K-84K. */
    static final double[] T7_5 = {24.870596, 121.37518}, T7_8 = {24.854821, 121.357201};
    static final double[] T2_73 = {25.120869, 121.82302}, T2_79 = {25.123813, 121.874765}, T2_79B = {25.123339, 121.8755}, T2_84 = {25.12391, 121.912852};
    /** 台9線 129.404K-136.883K, known in the north only, and the camera at 135.910K inside. */
    static final double[] T9_129 = {24.433311, 121.77481}, T9_135 = {24.377888, 121.78324}, T9_137 = {24.365217, 121.77798};

    private static SpeedZones all;

    static SpeedZones all() throws Exception {
        if (all == null) all = SpeedZonesTest.bundled();
        return all;
    }

    /** A road built from pieces, in metres on the sphere. */
    static final class Drive {
        final List<double[]> points = new ArrayList<>();

        Drive(double[] at) { points.add(at); }

        double[] last() { return points.get(points.size() - 1); }

        double length() {
            double sum = 0;
            for (int i = 1; i < points.size(); i++) sum += SpeedZonesTest.metres(points.get(i - 1)[0], points.get(i - 1)[1], points.get(i)[0], points.get(i)[1]);
            return sum;
        }

        /** Straight on this far north and east. */
        Drive go(double north, double east) {
            double[] p = last();
            points.add(new double[] {p[0] + Math.toDegrees(north / 6_371_000), p[1] + Math.toDegrees(east / 6_371_000 / Math.cos(Math.toRadians(p[0])))});
            return this;
        }

        /** To a place by a road of this length, winding evenly from side to side; or straight for 0. */
        Drive to(double[] place, double length) {
            double[] p = last();
            double line = SpeedZonesTest.metres(p[0], p[1], place[0], place[1]), narrow = Math.cos(Math.toRadians(p[0]));
            int bends = length > line ? (int) Math.ceil(line / 300) : 0;
            double wide = length > line ? Math.sqrt(length * length - line * line) / (2 * bends) / line : 0;
            double north = place[0] - p[0], east = (place[1] - p[1]) * narrow;
            for (int i = 0; i < bends; i++) {
                double t = (i + 0.5) / bends, side = (i % 2 == 0 ? 1 : -1) * wide;
                points.add(new double[] {p[0] + t * north - side * east, p[1] + (t * east + side * north) / narrow});
                if (i + 1 < bends) points.add(new double[] {p[0] + (i + 1.0) / bends * north, p[1] + (i + 1.0) / bends * east / narrow});
            }
            points.add(place);
            return this;
        }

        Drive back() {
            Collections.reverse(points);
            return this;
        }

        RouteCameras path() {
            int[] p = new int[2 * points.size()];
            for (int i = 0; i < points.size(); i++) {
                p[2 * i] = (int) Math.round(RouteCameras.x(points.get(i)[1]));
                p[2 * i + 1] = (int) Math.round(RouteCameras.y(points.get(i)[0]));
            }
            return new RouteCameras(p, 0, 0, 0);
        }

        RouteZones zones(RouteCameras.Road... roads) throws Exception { return new RouteZones(path(), all(), Arrays.asList(roads)); }
    }

    /** 1 km before 5.3K, through the zone, 1 km on. */
    static Drive t7() { return new Drive(T7_5).go(700, 714).back().to(T7_8, 2800).go(-700, -714); }

    static void assertMatch(double from, double to, double within, Match m) {
        assertEquals("from", from, m.from, within);
        assertEquals("to", to, m.to, within);
    }

    @Test public void reckonsTheEndAlongTheRoute() throws Exception {
        List<Match> there = t7().zones().matches;
        assertEquals(1, there.size());
        assertMatch(1000, 3800, 15, there.get(0));
        assertFalse(there.get(0).joins || there.get(0).leaves);
        assertEquals("5.3K to 8.1K heads south-west", 226, there.get(0).zone.heading, 5);
        List<Match> back = t7().back().zones().matches;
        assertEquals(1, back.size());
        assertMatch(1000, 3800, 15, back.get(0));
        assertEquals("and back north-east", 46, back.get(0).zone.heading, 5);
    }

    @Test public void reckonsTheStartFromAnEnd() throws Exception {
        // Southbound the position at 129.404K is the start, northbound the end.
        Drive road = new Drive(T9_129).go(1000, 0).back().to(T9_135, 6506).to(T9_137, 1385).go(-3000, -500);
        List<Match> south = road.zones().matches;
        assertMatch(1000, 1000 + 7479, 20, south.get(0));
        // By the posts 1385 m on, but these two positions are 1501 m apart.
        assertEquals("then the next tunnel, 137.295K to 141.458K", 1000 + 6506 + 1501, south.get(1).from, 20);
        double length = road.length();
        List<Match> north = road.back().zones().matches;
        assertMatch(length - 1000 - 7479, length - 1000, 20, north.get(north.size() - 1));
    }

    @Test public void findsZonesInARow() throws Exception {
        Drive east = new Drive(T2_73).go(0, -500).back().to(T2_79, 5900).to(T2_79B, 0).to(T2_84, 4300).go(0, 500);
        List<Match> m = east.zones().matches;
        assertEquals(2, m.size());
        assertMatch(500, 6400, 20, m.get(0));
        double second = 6400 + SpeedZonesTest.metres(T2_79[0], T2_79[1], T2_79B[0], T2_79B[1]);
        assertMatch(second, second + 4300, 20, m.get(1));
        assertTrue(m.get(0).to <= m.get(1).from);
        assertEquals("and back", 2, east.back().zones().matches.size());
    }

    @Test public void measuresTheRouteWhereNoLengthIsGiven() throws Exception {
        double[] south = {22.659094, 120.340722}, north = {22.669723, 120.343016};  // 松藝路
        assertMatch(300, 300 + 1230, 10, new Drive(south).go(-300, 0).back().to(north, 1230).go(300, 0).zones().matches.get(0));
        assertEquals("turning off: nothing says how long it is", 0, new Drive(south).go(-300, 0).back().go(500, 0).go(0, 900).zones().matches.size());
    }

    @Test public void joinsHalfway() throws Exception {
        // The route begins 1200 m after 5.3K.
        Drive whole = t7();
        double done = 0;
        while (done < 2200) {
            double[] a = whole.points.remove(0), b = whole.points.get(0);
            done += SpeedZonesTest.metres(a[0], a[1], b[0], b[1]);
        }
        assertEquals("nothing says that it is on the road", 0, whole.zones().matches.size());
        assertEquals("nor does a street that may carry its number", 0, whole.zones(named("三民路")).matches.size());
        Match m = whole.zones(named("台7乙線")).matches.get(0);
        assertMatch(1000 - done, 3800 - done, 20, m);
        assertTrue(m.from < 0);
        // From a side road: not in the zone before it.
        double[] middle = {(T7_5[0] + T7_8[0]) / 2, (T7_5[1] + T7_8[1]) / 2};
        Drive side = new Drive(middle).go(-1500, 1500).back().to(T7_8, 1400).go(-700, -714);
        double end = side.length() - Math.hypot(700, 714);
        assertEquals(0, side.zones().matches.size());
        m = side.zones(named("復興路"), new RouteCameras.Road(1, "台7乙線")).matches.get(0);
        assertTrue(m.joins);
        assertEquals(end, m.to, 20);
        assertEquals("where the road's name begins", end - 1400, m.from, 20);
    }

    @Test public void leavesEarly() throws Exception {
        // 1500 m of the 5900, then south.
        Drive drive = new Drive(T2_73).go(0, -500).back().to(new double[] {T2_73[0], T2_73[1] + 0.0149}, 0);
        int turn = drive.points.size() - 1;
        double at = drive.length();
        drive.go(-4000, 0);
        Match m = drive.zones().matches.get(0);
        assertTrue(m.leaves);
        assertEquals("by the line alone it takes a while to be sure", at, m.to, 1100);
        assertTrue(m.to > at && m.to < 6400);
        m = drive.zones(new RouteCameras.Road(0, "台2線"), new RouteCameras.Road(turn, "台62甲線")).matches.get(0);
        assertEquals("by the name of the road at once", at, m.to, 60);
        m = drive.zones(new RouteCameras.Road(0, "台2線"), new RouteCameras.Road(turn, "民生路")).matches.get(0);
        assertTrue("a street may be the numbered road: not by that", m.to > at + 100);
    }

    @Test public void endsInside() throws Exception {
        Match m = new Drive(T7_5).go(700, 714).back().to(new double[] {24.862, 121.3654}, 0).zones().matches.get(0);
        assertMatch(1000, 3800, 15, m);
        assertFalse(m.leaves);
    }

    @Test public void leavesOutOtherRoads() throws Exception {
        assertEquals("across the start", 0, new Drive(T7_5).go(-1000, 1000).back().go(1000, -1000).zones().matches.size());
        assertEquals("100 m beside all of it", 0, new Drive(new double[] {T2_73[0] + 0.0009, T2_73[1] - 0.005}).go(0, 11000).zones().matches.size());
        assertEquals("a freeway on the same line", 0, new Drive(T2_73).go(0, -500).back().go(200, 3000).go(9000, 0)
                .zones(new RouteCameras.Road(0, "國道1號")).matches.size());
        // One-way zone: 台64線 eastbound from 21.4K.
        double[] start = {25.018978, 121.47077};
        Drive east = new Drive(start).go(800, -700).back().go(-1100, 1130).go(-700, 900);
        assertEquals(1, east.zones(named("台64線")).matches.size());
        assertEquals("the other carriageway", 0, east.back().zones(named("台64線")).matches.size());
        assertEquals(0, new RouteZones(new RouteCameras(new int[0], 0, 0, 0), all(), new ArrayList<>()).matches.size());
        assertEquals(0, new Drive(T7_5).zones().matches.size());
    }

    @Test public void replacesOnlyTheRowsOfItsZones() throws Exception {
        SpeedCameraData data = SpeedCameraData.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.directions());
        RouteCameras path = new Drive(T9_129).go(1000, 0).back().to(new double[] {24.42525, 121.78068}, 1088)
                .to(new double[] {24.401218, 121.78592}, 2797).to(T9_135, 2621).to(T9_137, 1385).go(-1000, -500).path();
        RouteZones zones = new RouteZones(path, all(), new ArrayList<>());
        List<Long> left = new ArrayList<>();
        int replaced = 0;
        for (RouteCameras.Pass p : path.passes(data)) if (zones.replaces(p.camera)) replaced++; else left.add(Math.round(p.metres));
        assertEquals("the southbound cameras in the tunnel stay: 130.492K, 133.289K, 135.910K " + left, 3, left.size());
        long[] at = {2088, 4885, 7506};
        for (int i = 0; i < 3; i++) assertEquals(at[i], left.get(i), 20);
        assertTrue("" + replaced, replaced >= 1);
    }

    /** Out at the northern end, round and in again: one start southbound, where it really begins. */
    @Test public void doesNotStartWhereTheRouteTurnsBack() throws Exception {
        double[] middle = {(T7_5[0] + T7_8[0]) / 2, (T7_5[1] + T7_8[1]) / 2};
        RouteZones on = new Drive(middle).to(T7_5, 1400).go(250, 250).to(T7_5, 0).to(T7_8, 2800).go(-500, -500).zones(named("台7乙線"));
        assertEquals(2, on.matches.size());
        assertMatch(-1400, 1400, 10, on.matches.get(0));
        double back = 1400 + 2 * Math.hypot(250, 250);
        assertMatch(back, back + 2800, 10, on.matches.get(1));
    }

    @Test public void carriesAZoneOverToANewRoute() throws Exception {
        // Known in the north only, so that the new route passes no end of it.
        Drive road = new Drive(T9_129).go(1000, 0).back().go(-7000, 700);
        RouteZones old = road.zones();
        Match m = old.matches.get(0);
        double[] p = old.path.point(4000);
        double[] here = {Math.toDegrees(2 * Math.atan(Math.exp(p[1] * Math.PI / (1 << 29))) - Math.PI / 2), Math.toDegrees(p[0] * Math.PI / (1 << 29))};
        RouteZones same = new Drive(here).to(road.last(), 0).zones();
        Match kept = same.carry(old, m, 3980, 0);
        assertNotNull(kept);
        assertEquals("begins 20 m on", -20, same.locate(old, 3980, 0), 2);
        assertMatch(1000 - 4000, 8479 - 4000, 10, kept);
        assertFalse(kept.leaves);
        RouteZones off = new Drive(here).go(-600, 60).go(0, 5000).zones();
        kept = off.carry(old, m, 3980, 0);
        assertTrue(kept.leaves);
        assertEquals(600, kept.to, 80);
        assertNull("turned round", new Drive(here).go(3000, -200).zones().carry(old, m, 3980, 0));
        assertNull("elsewhere", new Drive(here).go(-600, 3000).go(0, 5000).zones().carry(old, m, 3980, 0));
    }

    /**
     * Every zone of the data on a road as long as the posts say, winding between its two positions: found where it is,
     * and never the one of the other direction; also when only a part of it is driven.
     */
    @Test public void findsEveryZoneTheWayItIsDriven() throws Exception {
        int whole = 0, begun = 0, joined = 0, unnamed = 0;
        for (SpeedZone z : all().zones) {
            if (Double.isNaN(z.farAt)) continue;
            double[] here = {z.lat, z.lng}, far = {z.farLat, z.farLng};
            boolean ahead = z.farAt > z.at;
            double north = (ahead ? 1 : -1) * (far[0] - here[0]) * 111_195, east = (ahead ? 1 : -1) * (far[1] - here[1]) * 111_195 * Math.cos(Math.toRadians(here[0]));
            double line = Math.hypot(north, east), first = Math.min(z.at, z.farAt), last = Math.max(z.at, z.farAt);
            double before = Math.max(0, first) + 500, after = Math.max(0, z.length - last) + 500;
            Drive drive = new Drive(ahead ? here : far).go(-north / line * before, -east / line * before).back()
                    .to(ahead ? far : here, last - first).go(north / line * after, east / line * after);
            double at = (ahead ? before : drive.length() - after) - z.at;
            boolean limited = RoadNames.limited(RoadNames.read(z.road));
            assertOnly(z, drive.zones(named(z.road)).matches, at, at + z.length, 25);
            assertOnly(z, drive.zones().matches, at, at + z.length, 25);
            if (limited) assertNone(z, drive.zones(named("中正路")).matches);
            whole++;
            if (z.at < z.length / 2) {
                Drive part = ZoneTrackerTest.until(drive, at + 0.6 * z.length);
                assertOnly(z, part.zones(named(z.road)).matches, at, at + z.length, 25);
                if (limited) assertNone(z, part.zones().matches);
                begun++;
            }
            if (z.farAt > 0.6 * z.length) {
                double skipped = at + 0.4 * z.length;
                Drive rest = ZoneTrackerTest.from(drive, skipped);
                if (z.road.isEmpty()) {
                    unnamed++;
                } else {
                    assertOnly(z, rest.zones(named(z.road)).matches, at - skipped, at - skipped + z.length, 170);
                    joined++;
                }
                assertNone(z, rest.zones().matches);
                assertNone(z, rest.zones(named("中正路")).matches);
            }
        }
        System.out.println("driven: " + whole + " whole, " + begun + " only begun, " + joined + " joined halfway, " + unnamed + " not, being on a road without a name");
        assertTrue(whole >= 55);
    }

    private static RouteCameras.Road named(String road) { return new RouteCameras.Road(0, road); }

    /** Neither the zone nor the one of the other direction. */
    private static void assertNone(SpeedZone z, List<Match> matches) {
        String both = z.id.substring(0, z.id.lastIndexOf(':'));
        for (Match m : matches) assertFalse(z.id, m.zone.id.startsWith(both + ":"));
    }

    /** Expressway 64 eastbound: from 20.9K, past the start at 21.4K, to the exit after 23.2K. */
    static final double[][] T64 = {{25.02352, 121.46779}, {25.01835, 121.47136}, {25.01772, 121.47183}, {25.01433, 121.47444},
            {25.01219, 121.47669}, {25.01132, 121.47834}, {25.00984, 121.48115}, {25.00691, 121.4837}, {25.00235, 121.4849}, {24.99985, 121.48504}};

    private static Drive t64() {
        Drive drive = new Drive(T64[0]);
        for (int i = 1; i < T64.length; i++) drive.points.add(T64[i]);
        return drive;
    }

    private static RouteCameras.Road step(int from, String kind, String text, String... on) {
        List<RouteStep.Cue> cues = new ArrayList<>();
        for (String name : on) cues.add(new RouteStep.Cue(name.startsWith(">") ? "TYPE_TOWARD_ROAD_NAME" : "TYPE_TO_ROAD_NAME", name.replace(">", ""), null));
        return RouteStep.road(from, on.length == 0 ? "" : on[0], kind, text, cues);
    }

    /** Reported on 2026-12-26: the street runs beneath the expressway, past the pole of the zone and for all its length. */
    @Test public void knowsTheStreetBeneathAnExpressway() throws Exception {
        assertEquals(1, t64().zones(named("台64線")).matches.size());
        assertEquals(1, t64().zones(named("Provincial Highway 64")).matches.size());
        for (String name : new String[] {"民生陸橋(中山路)", "106甲縣道", "新北市特一號道路", "Section 2, Zhongshan Rd", "", "台65線", "國道1號"}) {
            assertEquals(name, 0, t64().zones(named(name)).matches.size());
        }
        // Nor is the pole of the zone announced there as a camera of its own, also where the street has no name.
        SpeedCameraData data = SpeedCameraData.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.directions());
        List<RouteCameras.Road> street = Collections.singletonList(named(""));
        int zone = 0;
        for (RouteCameras.Pass p : t64().path().passes(data, street)) {
            if (p.camera.type != SpeedCameraData.Type.ZONE) continue;
            zone++;
            assertTrue(p.camera.road, t64().zones(street.get(0)).replaces(p.camera));
        }
        assertEquals(1, zone);
        assertEquals("only towards it", 0, t64().zones(step(0, "TURN", "Keep left to continue toward 台64線", ">台64線")).matches.size());
        assertEquals("no steps at all: passing both of its positions has to do", 1, t64().zones().matches.size());
        assertEquals("but not one", 0, ZoneTrackerTest.until(t64(), 1500).zones().matches.size());
    }

    @Test public void joinsAnExpresswayWhereItGetsOn() throws Exception {
        RouteCameras path = t64().path();
        RouteCameras.Road street = step(0, "TURN", "", "106甲縣道", "民生陸橋(中山路)");
        // Right after the start, by a ramp and a step for merging.
        Match m = t64().zones(street, step(1, "ON_RAMP", "", "台64線"), step(3, "MERGE", "", "台64線")).matches.get(0);
        assertTrue(m.joins);
        assertEquals(path.metres[3], m.from, 1);
        assertEquals("the end stays where it is", t64().zones(named("台64線")).matches.get(0).to, m.to, 60);
        // Only the text of the ramp may tell the road.
        m = t64().zones(street, step(2, "ON_RAMP", "Slight left onto the 台64線 ramp to Zhonghe")).matches.get(0);
        assertEquals(path.metres[2], m.from, 1);
        // The exit ends it, whatever follows beneath.
        m = t64().zones(step(0, "MERGE", "", "台64線"), step(6, "OFF_RAMP", "Take exit 23"), step(7, "MERGE", "", "中正路")).matches.get(0);
        assertTrue(m.leaves && !m.joins);
        assertEquals(path.metres[6], m.to, 1);
        m = t64().zones(street, step(6, "ON_RAMP", "", "台64線")).matches.get(0);
        assertEquals("beneath it for a while, but straight along", path.metres[6], m.from, 1);
        assertEquals("too little left", 0, t64().zones(street, step(7, "ON_RAMP", "", "台64線")).matches.size());
        Drive round = new Drive(T64[0]);
        for (int i = 1; i < 4; i++) round.points.add(T64[i]);
        round.go(200, 300).go(-200, -300);
        for (int i = 4; i <= 6; i++) round.points.add(T64[i]);
        assertEquals("nobody knows where in the zone after a way round", 0, round.zones(street, step(6, "ON_RAMP", "", "台64線")).matches.size());
        for (int i = 7; i < T64.length; i++) round.points.add(T64[i]);
        m = round.zones(street, step(6, "ON_RAMP", "", "台64線")).matches.get(0);
        assertEquals("but at the second position", round.path().metres[6], m.from, 1);
        assertEquals("and so where it ends", t64().zones(named("台64線")).matches.get(0).to - path.length(), m.to - round.path().length(), 60);
    }

    /** 台62線 westbound from 11.3K: the list has the pole 35 m beside the expressway. */
    @Test public void findsAPoleBesideTheRoadByItsName() throws Exception {
        double[] pole = {25.10219, 121.7531}, far = {25.115122, 121.6935};
        Drive drive = new Drive(new double[] {pole[0] + 0.00032, pole[1]}).go(300, 1000).back().to(new double[] {far[0], far[1]}, 7700);
        assertEquals(1, drive.zones(named("台62線")).matches.size());
        assertEquals(0, ZoneTrackerTest.until(drive, 5000).zones().matches.size());
        assertEquals(0, ZoneTrackerTest.until(drive, 5000).zones(named("興隆街")).matches.size());
    }

    @Test public void staysOnAnExpresswayBetweenItsNames() throws Exception {
        RouteCameras.Road on = named("台64線");
        assertFalse("a fork without a name", t64().zones(on, step(4, "FORK", "Keep left", ">新店"), step(6, "NAME_CHANGE", "", "台64線")).matches.get(0).leaves);
        Match m = t64().zones(on, step(3, "FORK", "Keep left", ">新店"), step(6, "OFF_RAMP", "")).matches.get(0);
        assertEquals("an exit is only to be had from the expressway", t64().path().metres[6], m.to, 1);
        assertTrue("but off by a ramp and on again", t64().zones(on, step(4, "OFF_RAMP", ""), step(6, "ON_RAMP", "", "台64線")).matches.get(0).leaves);
    }

    @Test public void doesNotCarryAZoneDownToTheStreet() throws Exception {
        RouteZones old = t64().zones(named("台64線"));
        Match m = old.matches.get(0);
        Drive rest = ZoneTrackerTest.from(t64(), 1200);
        assertNotNull("the first step after a new route often has no name", rest.zones(step(0, "DEPART", "Head south"), step(1, "NAME_CHANGE", "", "台64線")).carry(old, m, 1200, 0));
        assertNull(rest.zones(named("中山路二段")).carry(old, m, 1200, 0));
    }

    /** Maps makes the route anew while in the zone: it begins at the car, and its first step has no name. */
    @Test public void keepsTheZoneDrivenThroughOnANewRoute() throws Exception {
        RouteZones old = t7().zones(named("台7乙線"));
        Match m = old.matches.get(0);
        for (double left : new double[] {1500, 264, 136, 60}) {
            double at = m.to - left;
            Drive rest = ZoneTrackerTest.from(t7(), at);
            for (RouteCameras.Road first : new RouteCameras.Road[] {step(0, "DEPART", "Head southwest"), named("台7乙線")}) {
                List<RouteCameras.Road> steps = Collections.singletonList(first);
                // The last position known is a little behind.
                List<Match> now = new RouteZones(rest.path(), all(), steps, new RouteZones.Driving(old, m, at - 15)).matches;
                assertEquals(left + " m left", 1, now.size());
                assertEquals(left, now.get(0).to, 5);
                assertFalse(now.get(0).leaves);
                assertTrue("before the end of the route, so with an end marker", now.get(0).to < rest.path().length());
            }
            if (left < 300) assertEquals("nobody known to be in it", 0, rest.zones(step(0, "DEPART", "Head southwest")).matches.size());
        }
        Drive away = new Drive(ZoneTrackerTest.from(t7(), m.to - 1500).points.get(0)).go(3000, -3000);
        assertEquals("away from it", 0, new RouteZones(away.path(), all(), Collections.singletonList(step(0, "DEPART", "Head north")),
                new RouteZones.Driving(old, m, m.to - 1500)).matches.size());
        RouteZones up = t64().zones(named("台64線"));
        Drive beneath = ZoneTrackerTest.from(t64(), 1200);
        assertEquals("down in the street beneath", 0, new RouteZones(beneath.path(), all(), Collections.singletonList(named("中正路")),
                new RouteZones.Driving(up, up.matches.get(0), 1200)).matches.size());
    }

    private static void assertOnly(SpeedZone z, List<Match> matches, double from, double to, double within) {
        int found = 0;
        for (Match m : matches) {
            if (m.zone == z) {
                found++;
                assertMatch(from, to, within, m);
                assertFalse(z.id, m.leaves);
            } else {
                boolean otherWay = m.zone.id.substring(0, m.zone.id.lastIndexOf(':')).equals(z.id.substring(0, z.id.lastIndexOf(':')));
                assertFalse("the other direction of " + z.id, otherWay);
            }
        }
        assertEquals(z.id, 1, found);
    }

    /** A line of 400 km with a point every 20 m, as in RouteCamerasTest. */
    @Test public void isFastOnLongRoutes() throws Exception {
        int[] points = new int[2 * 20_000];
        for (int i = 0; i < 20_000; i++) {
            points[2 * i] = (int) RouteCameras.x(121.5 - i * 6e-5 + 0.003 * Math.sin(i / 50.0));
            points[2 * i + 1] = (int) RouteCameras.y(25.04 - i * 1.7e-4);
        }
        RouteCameras path = new RouteCameras(points, 0, 0, 0);
        long best = Long.MAX_VALUE, first = 0;
        for (int run = 0; run < 5; run++) {
            long start = System.nanoTime();
            new RouteZones(path, all(), new ArrayList<>());
            long took = System.nanoTime() - start;
            if (run == 0) first = took;
            best = Math.min(best, took);
        }
        System.out.printf("zones on %.0f km, 20000 points: first %.1f ms, best %.1f ms%n", path.length() / 1000, first / 1e6, best / 1e6);
        assertTrue(best < 200_000_000L);
    }
}
