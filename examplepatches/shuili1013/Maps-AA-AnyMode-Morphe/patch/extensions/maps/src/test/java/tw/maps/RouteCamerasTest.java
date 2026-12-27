package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RouteCamerasTest {
    static final double LAT = 25.04, LNG = 121.5;
    private static final double M_LAT = 1 / 111_194.9, M_LNG = M_LAT / Math.cos(Math.toRadians(LAT));

    /** A route through points given in metres east and north of LAT, LNG. */
    static RouteCameras route(double... eastNorth) { return new RouteCameras(points(eastNorth), 0, 0, 0); }

    static int[] points(double... eastNorth) {
        int[] p = new int[eastNorth.length];
        for (int i = 0; i < p.length; i += 2) {
            p[i] = (int) Math.round(RouteCameras.x(LNG + eastNorth[i] * M_LNG));
            p[i + 1] = (int) Math.round(RouteCameras.y(LAT + eastNorth[i + 1] * M_LAT));
        }
        return p;
    }

    static String at(double east, double north) { return (LNG + east * M_LNG) + "," + (LAT + north * M_LAT); }

    /** A row of the enforcement list, which gives the heading as a number. */
    static String row(double east, double north, int heading, int width, String kinds, String address) {
        return at(east, north) + "," + heading + "," + width + ",50," + kinds + ",臺北市,1," + address + "\n";
    }

    static SpeedCameraData data(String... rows) { return SpeedCameraDataTest.parseTech(String.join("", rows)); }

    private static List<Long> metres(List<RouteCameras.Pass> passes) {
        List<Long> out = new ArrayList<>();
        for (RouteCameras.Pass p : passes) out.add(Math.round(p.metres / 10) * 10);
        return out;
    }

    @Test public void measuresTheRouteInMetres() {
        assertEquals(5000, route(0, 0, 3000, 4000).length(), 10);
        assertEquals("not at the equator, where nothing is distorted", 1000, route(0, 0, 0, 1000).length(), 3);
    }

    @Test public void findsWhatIsOnTheRouteInOrder() {
        SpeedCameraData data = data(row(5, 2500, -1, 180, "red", "甲路"), row(-8, 300, -1, 180, "red", "甲路"),
                row(1500, 3010, -1, 180, "red", "甲路"));
        assertEquals(Arrays.asList(300L, 2500L, 4500L), metres(route(0, 0, 0, 3000, 2000, 3000).passes(data)));
    }

    @Test public void readsShiftedAndMovedPoints() {
        SpeedCameraData data = data(row(0, 500, -1, 180, "red", "甲路"));
        int[] p = points(0, 0, 0, 1000), moved = new int[4], small = new int[4];
        for (int i = 0; i < 4; i++) {
            moved[i] = p[i] - (i % 2 == 0 ? 1000 : -2000);
            small[i] = p[i] >> 3;
        }
        assertEquals(Arrays.asList(500L), metres(new RouteCameras(moved, 0, 1000, -2000).passes(data)));
        assertEquals(Arrays.asList(500L), metres(new RouteCameras(small, 3, 0, 0).passes(data)));
    }

    @Test public void leavesOutParallelRoads() {
        SpeedCameraData data = data(row(22, 500, -1, 180, "red", "甲路"), row(19, 1500, -1, 180, "red", "甲路"));
        assertEquals("only within 20 m", Arrays.asList(1500L), metres(route(0, 0, 0, 3000).passes(data)));
    }

    @Test public void leavesOutTheOtherDirection() {
        SpeedCameraData data = data(row(0, 500, 0, 90, "speed", "甲路"), row(0, 1500, 180, 90, "speed", "甲路"));
        assertEquals(Arrays.asList(500L), metres(route(0, 0, 0, 3000).passes(data)));
        assertEquals("and back", Arrays.asList(1500L), metres(route(0, 3000, 0, 0).passes(data)));
    }

    @Test public void usesTheRoadNameOnlyWhenTheLineIsNotEnough() {
        List<RouteCameras.Road> roads = Arrays.asList(new RouteCameras.Road(0, "三民路二段"), new RouteCameras.Road(1, "民權路"));
        RouteCameras route = route(0, 0, 0, 1000, 0, 2000, 0, 3000);
        assertEquals("12 m beside, of another road", 0,
                route.passes(data(row(12, 500, 0, 90, "speed", "文化一路")), roads).size());
        assertEquals("no name on the route", 1,
                route.passes(data(row(12, 500, 0, 90, "speed", "文化一路"))).size());
        assertEquals("written in another way", 1,
                route.passes(data(row(12, 500, 0, 90, "speed", "三民路2段")), roads).size());
        assertEquals("on the line and the right way: the name may be out of date", 1,
                route.passes(data(row(3, 500, 0, 90, "speed", "文化一路")), roads).size());
        assertEquals("on the line, but which way is not known", 0,
                route.passes(data(row(3, 500, -1, 180, "speed", "文化一路")), roads).size());
        assertEquals("just before the turn into its road", 1,
                route.passes(data(row(12, 900, -1, 180, "speed", "民權路")), roads).size());
        assertEquals("after the last named one", 1,
                route.passes(data(row(12, 2500, -1, 180, "speed", "民權路")), roads).size());
    }

    @Test public void passesTwiceOnALoopAndOnceAtACorner() {
        SpeedCameraData data = data(row(0, 500, -1, 180, "red", "甲路"));
        assertEquals(Arrays.asList(500L, 4500L),
                metres(route(0, 0, 0, 1000, 1000, 1000, 1000, 0, 0, 0, 0, 1000).passes(data)));
        assertEquals("turning at the camera", 1, route(0, 0, 0, 500, 1000, 500).passes(data).size());
    }

    @Test public void survivesOddLines() {
        SpeedCameraData data = data(row(0, 500, -1, 180, "red", "甲路"));
        assertEquals(0, new RouteCameras(new int[0], 0, 0, 0).passes(data).size());
        assertEquals(0, route(0, 0).passes(data).size());
        assertEquals("points on top of each other", 1, route(0, 0, 0, 0, 0, 500, 0, 500, 0, 1000).passes(data).size());
        assertEquals(0, route(0, 0, 0, 1000).passes(SpeedCameraData.EMPTY).size());
    }

    /** All of Taiwan's cameras against a line of 400 km with a point every 20 m, as along Freeway 1. */
    @Test public void isFastOnLongRoutes() throws Exception {
        SpeedCameraData speed = SpeedCameraData.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.directions());
        SpeedCameraData tech = SpeedCameraData.parse(SpeedCameraDataTest.bundledTech(), null);
        double[] line = new double[2 * 20_000];
        for (int i = 0; i < line.length / 2; i++) {
            line[2 * i] = -i * 6 + 300 * Math.sin(i / 50.0);
            line[2 * i + 1] = -i * 19;
        }
        int[] points = points(line);
        long best = Long.MAX_VALUE, first = 0;
        double km = 0;
        for (int run = 0; run < 5; run++) {
            long start = System.nanoTime();
            RouteCameras route = new RouteCameras(points, 0, 0, 0);
            route.passes(speed);
            route.passes(tech);
            long took = System.nanoTime() - start;
            if (run == 0) first = took;
            best = Math.min(best, took);
            km = route.length() / 1000;
        }
        System.out.printf("matching %.0f km, 20000 points: first %.1f ms, best %.1f ms%n", km, first / 1e6, best / 1e6);
        assertTrue("km " + km, km > 380);
        assertTrue("took " + best / 1_000_000 + " ms", best < 2_000_000_000L);
    }
}
