package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SpeedZonesTest {
    static SpeedZones bundled() throws Exception {
        return SpeedZones.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.bundledTech());
    }

    /** The zone at this position whose traffic heads this way, give or take 90 degrees; or null. */
    static SpeedZone find(SpeedZones zones, double lat, double lng, int heading) {
        SpeedZone found = null;
        for (SpeedZone z : zones.zones) {
            if (metres(z.lat, z.lng, lat, lng) > 60 || Math.abs(((z.heading - heading) % 360 + 540) % 360 - 180) >= 90) continue;
            assertTrue("two of them: " + z.id, found == null);
            found = z;
        }
        return found;
    }

    /** On the sphere, to have a second opinion on the flat formula of the code. */
    static double metres(double lat, double lng, double toLat, double toLng) {
        double a = Math.toRadians(lat), b = Math.toRadians(toLat), l = Math.toRadians(toLng - lng);
        double h = Math.pow(Math.sin((b - a) / 2), 2) + Math.cos(a) * Math.cos(b) * Math.pow(Math.sin(l / 2), 2);
        return 2 * 6_371_000 * Math.asin(Math.sqrt(h));
    }

    private static SpeedZones rows(String... rows) {
        return SpeedZones.parse((SpeedCameraDataTest.HEADER + String.join("\r\n", rows)).getBytes(StandardCharsets.UTF_8), null);
    }

    /** Position, way driven, then metres, limit and metres from the start to the position, all worked out by hand from the rows. */
    @Test public void readsEveryFormat() throws Exception {
        Object[][] expected = {
                {"5K至0.5K(西向)", 24.452068, 118.303474, 270, 4500, 60, 0}, {"0.4K至5.1K(東向)", 24.44675, 118.26236, 90, 4700, 60, 0},
                {"68k+600m至56k+600m", 24.849024, 121.79389, 0, 12000, 40, 0}, {"the other way", 24.849024, 121.79389, 180, 12000, 40, 12000},
                {"129k+404m至136k+883m", 24.433311, 121.77481, 180, 7479, 70, 0}, {"the other way", 24.433311, 121.77481, 0, 7479, 70, 7479},
                {"137K+295m至141K+458m", 24.365217, 121.77798, 180, 4163, 70, 0},
                {"110k+960m至蘇澳鎮台9線108k+224m", 24.536793, 121.836655, 0, 2736, 70, 0},
                {"the other way", 24.536793, 121.836655, 180, 2736, 70, 2736},
                {"82.2公里至84.3公里", 24.70351, 121.04712, 270, 2100, 60, 0},
                {"北向122.6公里至115.6公里及…", 24.494154, 120.67632, 0, 7000, 90, 0},
                {"…122.2公里至130.2公里", 24.494154, 120.67632, 180, 8000, 90, 400},
                {"8.3公里至9.5公里及…", 24.632866, 120.85721, 180, 1200, 60, 0}, {"…9.8公里至11公里", 24.624196, 120.848761, 180, 1200, 60, 0},
                {"the other way", 24.624196, 120.848761, 0, 1200, 60, 1200},
                {"103.2公里至108公里", 24.61412, 120.952415, 150, 4800, 60, 0},
                {"177至168.1公里", 24.081823, 120.42038, 0, 8900, 90, 0},
                {"429.5-433K", 22.442274, 120.56305, 180, 3500, 70, 0}, {"8.5-13.7K", 22.140097, 120.70218, 180, 5200, 70, 0},
                {"434.4-437.2K, at its end", 22.241491, 120.805786, 180, 2800, 70, 2800}, {"and at its start", 22.241491, 120.805786, 0, 2800, 70, 0},
                {"129.61至126.13K, official metres", 22.980171, 121.30966, 0, 3434, 60, 0}, {"126.13K至129.61", 23.007769, 121.323524, 180, 3423, 60, 0},
                {"3.94~9.92K, official metres", 22.254910, 120.841083, 45, 5854, 0, 0}, {"3.94~9.92K", 22.277949, 120.864564, 225, 5799, 0, 0},
                {"11.3K至6.2K(東往西)", 25.10219, 121.7531, 270, 5100, 80, 0},
                {"28.9K至31.8K( 往東-內門市區方向)", 22.924803, 120.421616, 90, 2900, 50, 0}, {"往西", 22.920963, 120.438930, 270, 2900, 50, 0},
                {"389.5K至392.5K, 往南 begins in the north", 23.000528, 120.468194, 180, 3000, 60, 0}, {"往北", 22.975607, 120.46869, 0, 3000, 60, 0},
                {"東向21.4K主線至23.2K", 25.018978, 121.47077, 135, 1800, 70, 0}, {"25.2k至28.2k（雙向）", 24.994034, 121.49126, 90, 3000, 70, 0},
                {"（北118線0K至1.2K）（往新莊方向）", 25.043957, 121.39826, 120, 1200, 40, 0},
                {"北向7.9K主線至4.5K", 24.999134, 121.451256, 0, 3400, 80, 0}, {"5.3K至8.1K（雙向）", 24.870596, 121.37518, 225, 2800, 40, 0},
                {"73.7K至79.6K", 25.120869, 121.82302, 90, 5900, 60, 0}, {"79.7K至84K", 25.123339, 121.8755, 90, 4300, 60, 0},
                {"19K至23.1K", 24.95693, 121.623634, 270, 4100, 40, 0}, {"26.2K至32.2K", 24.943071, 121.6709, 290, 6000, 40, 0},
                {"33.3K至37.2K", 24.936045, 121.70352, 270, 3900, 40, 0},
                {"西向1.6K至5.4K, written against the traffic", 25.111614, 121.422195, 320, 3800, 80, 0},
                {"85.8K至87.5K", 25.112902, 121.912, 120, 1700, 50, 0}, {"105.8K至113.2K", 25.0158, 121.98824, 210, 7400, 60, 0},
                {"157.8K至151.6K(南向北)/…", 24.21861, 120.52289, 0, 6200, 90, 0}, {"…148.1K至156.4K(北向南)", 24.301273, 120.554559, 180, 8300, 90, 0},
        };
        SpeedZones zones = bundled();
        for (Object[] e : expected) {
            SpeedZone z = find(zones, (double) e[1], (double) e[2], (int) e[3]);
            assertNotNull((String) e[0], z);
            assertEquals((String) e[0], (int) e[4], z.length, 0.6);
            assertEquals((String) e[0], (int) e[5], z.limit);
            assertEquals((String) e[0], (int) e[6], z.at, 0.6);
        }
    }

    @Test public void leavesOneWayStretchesOneWay() throws Exception {
        SpeedZones zones = bundled();
        double[][] none = {{24.21861, 120.52289, 180}, {24.301273, 120.554559, 0}, {24.081823, 120.42038, 180}, {25.10219, 121.7531, 90},
                {25.018978, 121.47077, 315}, {24.999134, 121.451256, 180}, {25.111614, 121.422195, 140}, {25.043957, 121.39826, 300}};
        for (double[] n : none) assertEquals(n[0] + " " + n[2], null, find(zones, n[0], n[1], (int) n[2]));
    }

    @Test public void leavesPointsWhereTheDataDoesNotSay() throws Exception {
        double[][] points = {
                {24.87992, 120.95467}, {24.227335, 121.69864}, {24.266958, 121.7247}, {25.090601, 121.549255}, {25.011496, 121.5559},  // tunnels
                {25.124674, 121.77938}, {25.112467, 121.777938},  // one zone, two places a mile apart
                {24.18763, 120.57346}, {24.202772, 120.568183}, {25.01177, 121.37562},  // no kilometres
                {24.345043, 120.744514}, {24.534316, 120.918262},  // the lists give different ends
                {23.94172, 120.92913}, {24.323885, 120.802547}, {23.778915, 121.56065}, {24.245474, 121.72361}, {25.128988, 121.697014},
                {24.893774, 121.32434}, {24.85213, 121.204475},  // which end is not known
                {22.950447, 120.38326},  // four kilometres from where the other posts have it
        };
        SpeedZones zones = bundled();
        for (double[] p : points) {
            for (SpeedZone z : zones.zones) assertTrue(z.id, metres(z.lat, z.lng, p[0], p[1]) > 60);
        }
    }

    /** The posts say how long the road is, the coordinates how long the straight line; neither was made from the other. */
    @Test public void lengthsAgreeWithThePositionsOfBothEnds() throws Exception {
        int checked = 0, byRoute = 0;
        double sum = 0;
        for (SpeedZone z : bundled().zones) {
            double line = metres(z.lat, z.lng, z.farLat, z.farLng);
            if (Double.isNaN(z.length)) {
                byRoute++;
                assertTrue(z.id, line > 1100 && line < 1300);
            }
            if (!z.checked) continue;
            checked++;
            sum += line / z.length;
            assertTrue(z.id + " " + line, line < z.length + 165);
            assertTrue("a mountain road at most: " + z.id + " " + line, line > z.length * 0.4);
        }
        System.out.printf("%d checked by both ends, the straight line being %.2f of the road on average; %d by the route%n", checked, sum / checked, byRoute);
        assertEquals("14 stretches both ways", 28, checked);
        assertEquals("2 streets both ways", 4, byRoute);
    }

    /** The end a single position was put at, against rows that name one post only. */
    @Test public void positionsAgreeWithFixedCamerasNearby() {
        double[][] near = {
                // lat, lng and post of the zone, then of the camera; the wrong end would be off by kilometres.
                {24.849024, 121.79389, 68.6, 24.849024, 121.79389, 68.6}, {24.433311, 121.77481, 129.404, 24.426088, 121.780174, 130.347},
                {24.365217, 121.77798, 137.295, 24.355694, 121.771545, 138.677}, {24.536793, 121.836655, 110.96, 24.551931, 121.84039, 109.24},
                {24.61412, 120.952415, 103.2, 24.61411, 120.95443, 103.5}, {22.442274, 120.56305, 429.5, 22.445898, 120.55943, 428.9},
                {22.241491, 120.805786, 437.2, 22.234276, 120.801994, 438.2}, {25.10219, 121.7531, 11.3, 25.10187, 121.75308, 11.28},
                {25.018978, 121.47077, 21.4, 25.02822, 121.46512, 20.24}, {24.999134, 121.451256, 7.9, 25.020021, 121.446014, 5.4},
        };
        for (double[] n : near) {
            double road = Math.abs(n[2] - n[5]) * 1000, line = metres(n[0], n[1], n[3], n[4]);
            assertEquals(n[2] + " to " + n[5], road, line, 80 + road * 0.12);
        }
    }

    @Test public void countsAreKnown() throws Exception {
        List<String> table = new ArrayList<>();
        SpeedZones zones = SpeedZones.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.bundledTech(), table);
        Set<String> all = new HashSet<>(), zoned = new HashSet<>(), pointed = new HashSet<>(), ids = new HashSet<>();
        for (String line : table) {
            String[] cells = line.split("\t");
            all.add(cells[0]);
            (cells[4].startsWith("ZONE") ? zoned : pointed).add(cells[0]);
        }
        for (SpeedZone z : zones.zones) assertTrue("twice: " + z.id, ids.add(z.id));
        Set<String> both = new HashSet<>(zoned);
        both.retainAll(pointed);
        System.out.printf("%d rows, %d in zones, %d points only (and %d with a stretch of each); %d zones, one for each way%n",
                all.size(), zoned.size(), all.size() - zoned.size(), both.size(), zones.zones.size());
        assertEquals("51 and 65", 116, all.size());
        assertEquals("counted by hand: 14 with both ends, 2 streets and 11 with one position, each both ways, and 10 one-way", 64, zones.zones.size());
        assertEquals(30, all.size() - zoned.size());
    }

    @Test public void readsRowsOfTheNextRefresh() {
        String fixed = "新北市,三峽區,台7乙線２.3K+0m處,,,121.40,24.900,南向,40";
        SpeedZones z = rows(fixed, "新北市,三峽區,臺七乙線5K＋300M～8K＋100M,,,121.40,24.873,南北雙向(區間測速),40",
                "新北市,三峽區,龍埔路12-5號,,,121.37,24.93,南北雙向(區間測速),50", "新北市,三峽區,台7乙線9K至9.05K,,,121.40,24.84,南北雙向(區間測速),40");
        assertEquals("both ways of the first; no kilometres in the second; no zone is 50 m", 2, z.zones.size());
        assertEquals(2800, z.zones.get(0).length, 0.1);
        assertEquals(180, z.zones.get(0).heading);
        assertEquals(0, z.zones.get(0).at, 0.1);
        assertEquals(2800, z.zones.get(1).at, 0.1);
        assertEquals("the post alone: it might be either end", 0, rows("新北市,三峽區,台7乙線5.3K至8.1K,,,121.40,24.873,南北雙向(區間測速),40").zones.size());
        assertEquals(0, SpeedZones.parse(SpeedCameraDataTest.HEADER.getBytes(StandardCharsets.UTF_8), null).zones.size());
    }

    @Test public void coversItsOwnRowsAndNotTheCameraOnThePole() throws Exception {
        SpeedCameraData cameras = SpeedCameraData.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.directions());
        SpeedCameraData tech = SpeedCameraData.parse(SpeedCameraDataTest.bundledTech(), null);
        SpeedZones zones = bundled();
        int covered = 0;
        for (SpeedCameraData list : new SpeedCameraData[] {cameras, tech}) {
            for (SpeedCameraData.Camera c : list.cameras) {
                boolean in = false;
                for (SpeedZone z : zones.zones) in |= z.covers(c);
                if (in) covered++;
                if (in && c.type != SpeedCameraData.Type.ZONE) fail(c.id);
            }
        }
        // The camera at 68.6K is not the zone that starts at the same pole.
        for (SpeedCameraData.Camera c : cameras.near(24.849024, 121.79389)) {
            if (c.type == SpeedCameraData.Type.FIXED_SPEED) for (SpeedZone z : zones.zones) assertFalse(z.covers(c));
        }
        System.out.println(covered + " cameras belong to zones");
        assertTrue(covered > 70);
    }
}
