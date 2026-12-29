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

/** A drive through 台7乙線 5.3K to 8.1K, limit 40, in a straight line past both of its positions; and what becomes of its rows. */
public class ZoneWatchTest {
    /** Beyond the start, at the start, at the end and beyond that: the line is 2520 m, the zone 2800. */
    private static final double[] NORTH = {24.870596, 121.375180}, SOUTH = {24.854821, 121.357201};

    private final ZoneWatch watch = new ZoneWatch();
    private long time = 1000;

    private static int[] point(double lat, double lng) {
        return new int[] {(int) Math.round(RouteCameras.x(lng)), (int) Math.round(RouteCameras.y(lat))};
    }

    /** From [before] metres in front of the zone's start to [beyond] the straight line's end, with a bend that makes up the length. */
    static RouteCameras southbound(double before, double beyond) {
        int[] a = point(NORTH[0], NORTH[1]), b = point(SOUTH[0], SOUTH[1]);
        double dx = b[0] - a[0], dy = b[1] - a[1], unit = RouteCameras.unit(a[1]), line = Math.hypot(dx, dy) * unit;
        double aside = Math.sqrt(1400 * 1400 - line * line / 4) / line;
        double[][] p = {{-before / line, 0}, {0, 0}, {0.5, aside}, {1, 0}, {1 + beyond / line, 0}};
        int[] points = new int[10];
        for (int i = 0; i < 5; i++) {
            points[2 * i] = (int) Math.round(a[0] + p[i][0] * dx - p[i][1] * dy);
            points[2 * i + 1] = (int) Math.round(a[1] + p[i][0] * dy + p[i][1] * dx);
        }
        return new RouteCameras(points, 0, 0, 0);
    }

    static RouteZones zones(RouteCameras path) throws Exception {
        return new RouteZones(path, SpeedZonesTest.bundled(), Collections.emptyList());
    }

    private int entered;

    /** One second further. */
    private RouteZones.Match at(RouteZones on, double metres) {
        time += 1000;
        RouteZones.Match left = watch.follow(on, metres, time);
        if (watch.entered) entered++;
        return left;
    }

    @Test public void isEnteredOnce() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        for (double m = 500; m < 600; m += 10) at(on, m);
        assertEquals("not before", 0, entered);
        at(on, 610);
        assertTrue(watch.entered);
        for (double m : new double[] {610, 595, 605, 590, 620}) at(on, m);
        assertEquals("set back around the start", 1, entered);
        for (double m = 630; m < 1000; m += 10) at(on, m);
        for (int i = 0; i < 20; i++) at(on, Double.NaN);
        assertNull(watch.inside);
        at(on, 1160);
        assertNotNull(watch.inside);
        assertEquals("off the route for a while", 1, entered);
        RouteZones same = zones(southbound(300, 700));
        for (double m = 870; m < 3000; m += 10) at(same, m);
        watch.clear();
        for (double m = 3000; m < 3500; m += 10) at(zones(southbound(300, 700)), m);
        assertEquals("other routes, and none in between", 1, entered);
        time += ZoneWatch.LEFT_MS;
        at(null, Double.NaN);
        for (double m = 0; m < 3800; m += 10) at(on, m);
        assertEquals("another lap", 2, entered);
    }

    @Test public void isEnteredWhereGuidanceBegins() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        for (double m = 2000; m < 2500; m += 10) at(on, m);
        assertEquals(1, entered);
        assertFalse(watch.entered);
        assertNull("switched off", at(null, 2510));
        assertFalse(watch.entered);
    }

    @Test public void oneZoneAfterAnotherIsLeftAndEntered() throws Exception {
        SpeedZones data = SpeedZonesTest.bundled();
        RouteCameras path = southbound(600, 800);
        SpeedZone z = new RouteZones(path, data, Collections.emptyList()).matches.get(0).zone;
        // Another begins where that ends.
        List<SpeedZone> two = new ArrayList<>(data.zones);
        two.add(new SpeedZone("next", z.road, 300, z.limit, z.heading, SOUTH, 0, null, 0, false, Collections.emptyList()));
        RouteZones on = new RouteZones(path, new SpeedZones(two), Collections.emptyList());
        assertEquals(2, on.matches.size());
        RouteZones.Match first = on.matches.get(0), second = on.matches.get(1);
        assertEquals("next", second.zone.id);
        for (double m = 500; m < 3380; m += 10) at(on, m);
        entered = 0;
        RouteZones.Match left = null;
        for (double m = 3395; m < 3440 && left == null; m += 15) left = at(on, m);
        assertTrue(left == first);
        assertTrue("at the same time", watch.entered);
        assertTrue(watch.inside.match == second);
        assertEquals(1, entered);
    }

    @Test public void showsTheAverageUntilTheEnd() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        assertEquals(1, on.matches.size());
        RouteZones.Match m = on.matches.get(0);
        assertEquals(600, m.from, 5);
        assertEquals(3400, m.to, 5);
        int ends = 0, over = 0;
        double metres = 0;
        // 36 km/h, then 54 for the second half, and a stop of 20 s near the end.
        while (metres < on.path.length() - 20) {
            boolean stopped = metres > 3000 && over++ < 20;
            metres += stopped ? 0 : metres < 2000 ? 10 : 15;
            RouteZones.Match left = at(on, metres);
            if (left != null) ends++;
            if (metres < m.from || metres >= m.to) {
                assertNull("" + metres, watch.inside);
                continue;
            }
            assertNotNull("" + metres, watch.inside);
            assertEquals(m.to - metres, watch.inside.remaining, 1.5);
            if (metres > 700 && metres < 2000) {
                assertEquals(36, watch.inside.average);
                assertTrue(watch.inside.sure);
                assertFalse(watch.inside.over);
            }
            if (metres > 2900 && metres < 3000) assertTrue("over 40 by now: " + watch.inside.average, watch.inside.over);
        }
        assertEquals(1, ends);
    }

    @Test public void offTheRouteItIsAGuessAndThenGone() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        for (double m = 500; m < 1000; m += 10) at(on, m);
        assertTrue(watch.inside.sure);
        for (int i = 0; i < 15; i++) {
            assertNull(at(on, Double.NaN));
            assertNotNull(watch.inside);
            assertFalse(watch.inside.sure);
        }
        assertNull(at(on, Double.NaN));
        assertNull(watch.inside);
        assertNull(at(on, 1160));
        assertNotNull("back again", watch.inside);
    }

    @Test public void goesOnAfterARerouteAndNotOnAnotherRoad() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        for (double m = 500; m < 1000; m += 10) at(on, m);
        RouteZones same = zones(southbound(300, 700));
        assertNull(at(same, 710));
        assertEquals("the average was kept", 36, watch.inside.average, 1);
        RouteZones other = zones(RouteCamerasTest.route(0, 0, 0, 5000));
        assertNull("no tone", at(other, 100));
        assertNull(watch.inside);
    }

    @Test public void withoutAStartThereIsNoAverage() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        at(on, 1500);
        for (double m = 1510; m < 2000; m += 10) at(on, m);
        assertEquals(-1, watch.inside.average);
        assertEquals(1400, watch.inside.remaining, 20);
        watch.clear();
        assertNull(watch.inside);
        assertNull("not known, or switched off", at(null, 2010));
        assertNull(watch.inside);
    }

    @Test public void itsRowsAreOnePlaceAtTheStart() throws Exception {
        RouteCameras path = southbound(600, 800);
        RouteZones on = zones(path);
        SpeedCameraData cameras = SpeedCameraData.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.directions()),
                tech = SpeedCameraData.parse(SpeedCameraDataTest.bundledTech(), null);
        List<RouteCameras.Pass> speed = path.passes(cameras), other = path.passes(tech);
        assertFalse("both lists have it", speed.isEmpty() && other.isEmpty());
        List<SpeedCameraData.Camera> rows = new ArrayList<>();
        for (SpeedCameraData data : Arrays.asList(cameras, tech)) for (SpeedCameraData.Camera c : data.cameras) if (on.matches.get(0).zone.covers(c)) rows.add(c);
        assertTrue("" + rows.size(), rows.size() >= 3);
        speed.removeIf(p -> on.replaces(p.camera));
        other.removeIf(p -> on.replaces(p.camera));
        CameraPlace start = CameraPlace.start(on.matches.get(0), rows);
        List<CameraPlace> places = CameraPlace.of(Collections.singletonList(start), speed, other);
        assertEquals("its start, with the fixed camera there, and another one after its end", 2, places.size());
        assertEquals(CameraPlace.Kind.SPEED, places.get(1).kind);
        assertEquals(3552, places.get(1).metres, 5);
        CameraPlace p = places.get(0);
        assertEquals(600, p.metres, 5);
        assertEquals(CameraPlace.Kind.ZONE, p.kind);
        assertEquals("區間測速 速限 40 km/h", CameraPlaceTest.plain(p.title(true)));
        assertEquals("全長 2.8 公里 · 來源：警政署、縣市警察局", p.about(true));
        assertTrue(p.wanted(true, false));
        assertFalse("goes with the speed cameras", p.wanted(false, true));
        assertEquals(38, CameraEvents.type(p)[0]);
        assertTrue(p.ids().toString(), p.ids().size() == 4 && p.ids().get(3).startsWith("speed:"));
    }

    @Test public void aCameraAtTheStartIsTheSamePlace() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        List<SpeedCameraData.Camera> two = RouteCamerasTest.data(RouteCamerasTest.row(0, 0, -1, 180, "red", "甲路"),
                RouteCamerasTest.row(0, 500, -1, 180, "speed", "甲路")).cameras;
        List<RouteCameras.Pass> tech = Arrays.asList(new RouteCameras.Pass(two.get(0), 650, 0, 0), new RouteCameras.Pass(two.get(1), 1500, 0, 0));
        List<CameraPlace> places = CameraPlace.of(Collections.singletonList(CameraPlace.start(on.matches.get(0), two.subList(0, 0))), new ArrayList<>(), tech);
        assertEquals(2, places.size());
        assertEquals(CameraPlace.Kind.ZONE, places.get(0).kind);
        assertEquals("red light", two.get(0).id, places.get(0).ids().get(0));
        assertEquals("one inside stays one of its own", CameraPlace.Kind.SPEED, places.get(1).kind);
        assertNull(places.get(1).zone);
    }

    /** Turned round inside, on a route that comes back the same way later: now the rest of the other direction. */
    @Test public void showsTheRestAfterTurningRound() throws Exception {
        RouteZonesTest.Drive south = new RouteZonesTest.Drive(NORTH).to(SOUTH, 2800), north = new RouteZonesTest.Drive(south.points.get(9));
        for (int i = 8; i >= 0; i--) north.points.add(south.points.get(i));
        double rest = north.length();
        north.go(3000, 3000).to(NORTH, 0).points.addAll(south.points.subList(1, south.points.size()));
        RouteZones before = zones(south.path());
        RouteZones after = north.zones(new RouteCameras.Road(0, "台7乙線"));
        for (double m = 0; m < 2800 - rest + 60; m += 10) at(before, m);
        assertNotNull(watch.inside);
        assertNull(at(before, Double.NaN));
        assertNull(at(after, Double.NaN));
        for (double m = 80; m < 150; m += 10) at(after, m);
        assertNotNull(watch.inside);
        assertEquals(-1, watch.inside.average);
        assertEquals(rest - 140, watch.inside.remaining, 15);
    }

    /** A position that jumps past the start says nothing about the time that took. */
    @Test public void makesUpNoAverage() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        for (double m = 0; m < 100; m += 10) at(on, m);
        for (double m = 1500; m < 1600; m += 10) at(on, m);
        assertNotNull(watch.inside);
        assertEquals(-1, watch.inside.average);
        assertEquals(3400 - 1590, watch.inside.remaining, 5);
    }

    @Test public void tellsTheNextRouteOfTheZoneDrivenThrough() throws Exception {
        RouteZones on = zones(southbound(600, 800));
        at(on, 500);
        assertNull(ZoneWatch.driving);
        for (double m = 510; m < 700; m += 10) at(on, m);
        assertNotNull(ZoneWatch.driving);
        assertEquals(on.matches.get(0), ZoneWatch.driving.match);
        assertEquals(690, ZoneWatch.driving.at, 1);
        at(on, Double.NaN);
        assertNotNull("off the route for a moment, just when it is made anew", ZoneWatch.driving);
        watch.clear();
        assertNull(ZoneWatch.driving);
    }
}
