package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** What is shown on a drive through 台7乙線 5.3K to 8.1K, from 600 m to 3400 m of the route, with a camera in it and one behind it. */
public class CameraBoardTest {
    private final CameraAhead ahead = new CameraAhead();
    private final ZoneWatch watch = new ZoneWatch();
    private final List<CameraAhead.Item> items = new ArrayList<>();
    private RouteZones on;
    private long time = 1000;

    @Before public void route() throws Exception {
        RouteCameras path = ZoneWatchTest.southbound(600, 3000);
        on = ZoneWatchTest.zones(path);
        List<SpeedCameraData.Camera> rows = new ArrayList<>(), single = null;
        SpeedCameraData cameras = SpeedCameraData.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.directions());
        for (SpeedCameraData.Camera c : cameras.cameras) if (on.matches.get(0).zone.covers(c)) rows.add(c);
        for (RouteCameras.Pass p : path.passes(cameras)) if (!on.replaces(p.camera)) single = Collections.singletonList(p.camera);
        items.add(new CameraAhead.Item(1, 600, CameraPlace.start(on.matches.get(0), rows)));
        items.add(new CameraAhead.Item(2, 2000, new CameraPlace(2000, single)));
        items.add(new CameraAhead.Item(3, 5000, new CameraPlace(5000, single)));
    }

    private CameraBoard at(double metres) {
        time += 1000;
        ahead.update(items, metres, 20);
        watch.follow(on, metres, time);
        return new CameraBoard(ahead, watch, true);
    }

    private static void badge(String what, CameraPlace.Kind kind, String number, CameraAheadView.Badge is) {
        assertNotNull(what, is);
        assertEquals(what, kind, is.kind);
        assertEquals(what, number, is.number);
    }

    @Test public void theZoneKeepsItsPlace() {
        CameraBoard b = at(100);
        badge("before the zone", CameraPlace.Kind.ZONE, "500", b.zone);
        assertNull(b.camera);
        assertNull(b.average);
        for (double m = 120; m < 3380; m += 20) {
            b = at(m);
            assertNotNull("at " + m, b.zone);
            assertEquals("at " + m, CameraPlace.Kind.ZONE, b.zone.kind);
            if (m >= 640) {
                assertEquals(40, b.limit);
                assertNotNull("at " + m, b.average);
            }
            if (m > 1800 && m < 2000) badge("the camera above it", CameraPlace.Kind.SPEED, String.valueOf((int) (2000 - m)), b.camera);
            if (m < 1000 || m >= 2000) assertNull("at " + m, b.camera);
        }
    }

    /** Drives at 72 km/h until the zone has just ended, and returns where that is. */
    private double through(double from) {
        double m = from;
        while (watch.ended == null) {
            assertTrue("it ends", m < 3600);
            at(m += 20);
        }
        return m;
    }

    @Test public void theEndStaysForFiveSeconds() {
        double metres = through(80);
        for (int i = 0; i < 5; i++) {
            CameraBoard b = new CameraBoard(ahead, watch, true);
            badge("second " + i, CameraPlace.Kind.ZONE, "區間", b.zone);
            assertEquals("結束", b.zone.unit);
            assertTrue(b.zone.words);
            assertEquals("the last one", 72, Integer.parseInt(b.average.number), 1);
            assertTrue(b.average.over);
            assertEquals("still shown", 40, b.limit);
            assertEquals("but not for the tone", -1, CameraBoard.sign(ahead, watch));
            at(metres += 20);
        }
        CameraBoard b = new CameraBoard(ahead, watch, true);
        assertNull(b.zone);
        assertNull(b.average);
        assertEquals(-1, b.limit);
    }

    @Test public void aCameraAfterTheEndIsAboveIt() {
        items.set(2, new CameraAhead.Item(3, 3600, items.get(2).place));
        double metres = through(80);
        CameraBoard b = new CameraBoard(ahead, watch, true);
        assertTrue(b.zone.words);
        assertEquals(CameraPlace.Kind.SPEED, b.camera.kind);
        for (int i = 0; i < 5; i++) b = at(metres += 20);
        assertNull(b.zone);
        assertEquals("alone", CameraPlace.Kind.SPEED, b.camera.kind);
    }

    @Test public void withoutAnAverageOnlyTheBadge() {
        through(1500);
        CameraBoard b = new CameraBoard(ahead, watch, true);
        assertTrue(b.zone.words);
        assertNull(b.average);
    }

    @Test public void anotherRouteEndsItAtOnce() throws Exception {
        through(80);
        on = ZoneWatchTest.zones(RouteCamerasTest.route(0, 0, 0, 5000));
        at(100);
        assertNull(watch.ended);
        through2();
    }

    /** And so does the end of navigation. */
    private void through2() throws Exception {
        on = ZoneWatchTest.zones(ZoneWatchTest.southbound(600, 3000));
        time += ZoneWatch.LEFT_MS;
        watch.clear();
        through(80);
        watch.clear();
        assertNull(watch.ended);
    }

    @Test public void theNextZoneTakesItsPlace() throws Exception {
        SpeedZones data = SpeedZonesTest.bundled();
        SpeedZone z = on.matches.get(0).zone;
        List<SpeedZone> two = new ArrayList<>(data.zones);
        two.add(new SpeedZone("next", z.road, 300, z.limit, z.heading, new double[] {24.854821, 121.357201}, 0, null, 0, false, Collections.emptyList()));
        on = new RouteZones(ZoneWatchTest.southbound(600, 800), new SpeedZones(two), Collections.emptyList());
        CameraBoard b = null;
        for (double m = 100; m < 3440; m += 20) b = at(m);
        assertNull(watch.ended);
        assertEquals("next", watch.inside.match.zone.id);
        assertTrue(!b.zone.words);
    }

    @Test public void theEndGoesAlsoWithoutAnotherPosition() {
        through(80);
        assertTrue(!watch.expire(time + ZoneWatch.ENDED_MS / 2));
        assertTrue(watch.expire(time + ZoneWatch.ENDED_MS));
        assertNull(watch.ended);
        assertTrue("once", !watch.expire(time + ZoneWatch.ENDED_MS + 1000));
    }
}
