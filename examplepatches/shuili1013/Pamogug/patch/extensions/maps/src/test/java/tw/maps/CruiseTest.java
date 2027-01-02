package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.Random;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class CruiseTest {
    /** A real row, heading for Taipei. */
    private static final String ROW = "國道五號,,國道五號北向34.9公里,國道公路警察局,第九公路警察大隊,121.78095,24.791565,往北,90\r\n";
    private static final double LAT = 24.791565, LNG = 121.78095;

    private final Cruise cruise = new Cruise();
    private final CameraAhead ahead = new CameraAhead();
    private final SpeedCameraData data = SpeedCameraDataTest.parse(ROW);
    private long now = 1_000_000;
    private int passed, shown, first = -1, last = Integer.MAX_VALUE;

    /** One second further: [y] m north and [x] m east of the camera. */
    private List<CameraAhead.Item> at(double x, double y, double kmh, double heading) {
        List<CameraAhead.Item> items = cruise.update(data, null, null, LAT + y / 110750, LNG + x / (111320 * Math.cos(Math.toRadians(LAT))), kmh / 3.6, heading, now);
        ahead.update(items, cruise.driven, kmh / 3.6);
        now += 1000;
        if (ahead.passed) passed++;
        if (ahead.next != null) {
            shown++;
            if (first < 0) first = ahead.distance;
            last = ahead.distance;
        }
        return items;
    }

    private void north(double from, double to, double aside, double kmh, Random noise) {
        for (double y = -from; y <= to; y += kmh / 3.6) {
            at(aside + (noise == null ? 0 : noise.nextGaussian() * 4), y + (noise == null ? 0 : noise.nextGaussian() * 4), kmh, noise == null ? 0 : (noise.nextGaussian() * 3 + 360) % 360);
        }
    }

    @Test public void countsDownAndPassesOnce() {
        north(1500, 400, 12, 90, null);
        assertEquals(1, passed);
        assertEquals(500, first, 60);
        assertTrue("last " + last, last < 30);
        assertNull(ahead.next);
        assertEquals(-1, ahead.limit);
    }

    @Test public void withTheErrorsOfGpsAsWell() {
        for (int seed = 0; seed < 40; seed++) {
            cruise.clear();
            ahead.clear();
            passed = 0;
            now += 60_000;
            north(1500, 400, 12, 70, new Random(seed));
            assertEquals("seed " + seed, 1, passed);
        }
    }

    @Test public void theLimitIsThatOfTheCamera() {
        north(200, -100, 0, 60, null);
        assertEquals(90, ahead.limit);
        assertTrue(ahead.announced);
    }

    @Test public void notForTheOtherDirectionNorAnotherRoad() {
        for (double y = 1000; y > -300; y -= 20) at(0, y, 72, 180);
        cruise.clear();
        north(1000, 300, 90, 72, null);
        cruise.clear();
        // Crossing the road it stands on, some way before it.
        for (double x = -600; x < 600; x += 15) at(x, -150, 54, 90);
        assertEquals(0, shown);
    }

    @Test public void turningOffBeforeItIsNoPassing() {
        north(400, -45, 0, 50, null);
        assertTrue(shown > 0);
        for (double x = 10; x < 400; x += 14) at(x, -45, 50, 90);
        assertEquals(0, passed);
        assertNull(ahead.next);
    }

    @Test public void standingStillItStays() {
        north(400, -150, 0, 50, null);
        int before = ahead.distance;
        for (int i = 0; i < 90; i++) at(0, -150, 0, Double.NaN);
        assertEquals(before, ahead.distance, 15);
        assertTrue(ahead.next != null);
    }

    @Test public void aGapBeginsAnew() {
        north(400, -200, 0, 50, null);
        now += 60_000;
        assertTrue(at(0, -200, 50, 0).isEmpty());
        assertFalse(at(0, -186, 50, 0).isEmpty());
    }

    @Test public void nothingWithoutListsOrDirection() {
        assertTrue(cruise.update(null, null, null, LAT, LNG, 10, 0, now).isEmpty());
        cruise.clear();
        assertTrue(cruise.update(data, null, null, LAT - 0.001, LNG, 10, Double.NaN, now + 1000).isEmpty());
    }

    // ---- average speed zones ----

    private final ZoneWatch watch = new ZoneWatch();
    private int entered, left;
    private ZoneWatch.Inside most;

    /** Along this road from [from] metres on, a position a second; stops after [to]. */
    private void drive(Points all, List<double[]> road, double from, double to, double kmh) {
        double before = 0, next = from;
        for (int i = 1; i < road.size(); i++) {
            double[] a = road.get(i - 1), b = road.get(i);
            double long_ = SpeedCameraAlerter.metres(a[0], a[1], b[0], b[1]);
            double heading = (Math.toDegrees(Math.atan2((b[1] - a[1]) * Math.cos(Math.toRadians(a[0])), b[0] - a[0])) + 360) % 360;
            for (; next < before + long_ && next < to; next += kmh / 3.6) {
                double t = (next - before) / long_;
                place(all, a[0] + t * (b[0] - a[0]), a[1] + t * (b[1] - a[1]), kmh, heading);
                now += 1000;
            }
            before += long_;
        }
    }

    private void place(Points all, double lat, double lng, double kmh, double heading) {
        ahead.update(cruise.update(all.cameras, all.tech, all.zones, lat, lng, kmh / 3.6, heading, now), cruise.driven, kmh / 3.6);
        if (watch.cruise(cruise.zone, cruise.driven, now) != null) left++;
        if (watch.entered) entered++;
        if (watch.inside != null) most = watch.inside;
    }

    private static Points real() throws Exception { return Points.read(PointsTest.bundled(), "test"); }

    @Test public void aZoneIsFollowedToItsEnd() throws Exception {
        drive(real(), RouteZonesTest.t7().points, 0, 1e9, 36);
        assertEquals(1, entered);
        assertEquals(1, left);
        assertEquals(36, most.average, 1);
        assertTrue("remaining " + most.remaining, most.remaining < 60);
        assertEquals(40, most.match.zone.limit);
        assertNull(watch.inside);
    }

    @Test public void turningOffInAZoneEndsItWithoutAWord() throws Exception {
        RouteZonesTest.Drive road = RouteZonesTest.t7();
        List<double[]> part = new java.util.ArrayList<>(road.points.subList(0, road.points.size() / 2));
        RouteZonesTest.Drive off = new RouteZonesTest.Drive(part.get(0));
        for (double[] p : part) off.points.add(p);
        off.go(3000, -3000);
        drive(real(), off.points, 0, 1e9, 40);
        assertEquals(1, entered);
        assertEquals(0, left);
        assertNull(watch.inside);
    }

    @Test public void aTunnelInAZoneIsPartOfIt() throws Exception {
        List<double[]> road = RouteZonesTest.t7().points;
        drive(real(), road, 0, 1900, 36);
        assertTrue(watch.inside != null);
        now += 45_000;
        drive(real(), road, 2350, 1e9, 36);
        assertEquals(1, entered);
        assertEquals(1, left);
        assertEquals(36, most.average, 3);
    }

    @Test public void everyZoneWithACameraAtItsStart() throws Exception {
        Points all = real();
        int known = 0;
        StringBuilder wrong = new StringBuilder();
        for (SpeedZone z : all.zones.zones) {
            boolean here = Math.abs(z.at) <= 60;
            if (Double.isNaN(z.length) || Double.isNaN(z.farAt) || !here && Math.abs(z.farAt) > 60) continue;
            double[] start = here ? new double[] {z.lat, z.lng} : new double[] {z.farLat, z.farLng}, end = here ? new double[] {z.farLat, z.farLng} : new double[] {z.lat, z.lng};
            double road = Math.abs(z.farAt - z.at), line = SpeedCameraAlerter.metres(start[0], start[1], end[0], end[1]);
            boolean camera = false;
            for (SpeedCameraData data : new SpeedCameraData[] {all.cameras, all.tech}) for (SpeedCameraData.Camera c : data.cameras) {
                camera |= c.type == SpeedCameraData.Type.ZONE && c.watches(z.heading) && SpeedCameraAlerter.metres(start[0], start[1], c.lat, c.lng) < 60;
            }
            if (!camera) continue;
            known++;
            cruise.clear(); watch.clear(); ahead.clear(); entered = left = 0; now += 3_600_000;
            double way = Math.toRadians(z.heading);
            // On a little the way it is driven before it bends.
            RouteZonesTest.Drive drive = new RouteZonesTest.Drive(start).go(-600 * Math.cos(way), -600 * Math.sin(way)).back().go(150 * Math.cos(way), 150 * Math.sin(way)).to(end, road - 150 > line + 150 ? road - 150 : 0);
            double[] a = drive.points.get(drive.points.size() - 2);
            double north = (end[0] - a[0]) * 111_000, east = (end[1] - a[1]) * 101_000, d = Math.hypot(north, east);
            double on = 800 + Math.max(0, z.length - road);
            drive(all, drive.go(on * north / d, on * east / d).points, 0, 1e9, 60);
            if (entered < 1 || left < 1) wrong.append(z.id).append(' ').append(z.road).append(" way ").append(z.heading).append(" length ").append((int) z.length).append(" line ").append((int) line).append(" far ").append((int) z.farAt).append(' ').append(entered).append('/').append(left).append("; ");
        }
        assertTrue(known + " " + wrong, known > 30 && wrong.length() == 0);
    }
}
