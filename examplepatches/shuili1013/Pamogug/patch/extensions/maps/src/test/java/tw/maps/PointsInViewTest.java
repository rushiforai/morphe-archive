package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import tw.maps.SpeedCameraData.Camera;

public class PointsInViewTest {
    private static final double LAT = 25.048, LNG = 121.52;

    private static Camera camera(String id, boolean local, double north, double east) {
        return new Camera(id, local, LAT + north / 111320, LNG + east / (111320 * Math.cos(Math.toRadians(LAT))), -1, 180, 50, "", CameraRoad.UNKNOWN, Collections.singletonList(local ? "red" : "speed"));
    }
    private static Points points(List<Points.Point> all) { return new Points(all, Collections.emptyList(), Collections.emptySet(), "", "", 0, "test"); }
    private static Points.Point point(Camera... cameras) { return new Points.Point(Arrays.asList(cameras), null, Collections.emptyList()); }
    private static PointsInView at(double north, float zoom) { return PointsInView.of(LAT + north / 111320, LNG, zoom, 400, 850); }

    @Test public void asMuchAsIsOnTheScreen() {
        // Zoom 15 is 4.3 m for each dp in Taipei.
        assertEquals(425 * 4.33, at(0, 15).half * 111320, 10);
        Points all = points(Arrays.asList(point(camera("a", false, 500, 0)), point(camera("b", false, 2800, 0)), point(camera("c", false, 3200, 0))));
        assertEquals(2, at(0, 15).find(all, true, true).size());
        assertTrue("too far out", at(0, 12.9f).find(all, true, true).isEmpty());
    }

    @Test public void onlyWhatIsSwitchedOn() {
        Points all = points(Arrays.asList(point(camera("a", false, 0, 0)), point(camera("b", true, 100, 0)), point(camera("c", false, 200, 0), camera("c", true, 200, 0))));
        assertEquals(3, at(0, 16).find(all, true, true).size());
        assertEquals(2, at(0, 16).find(all, true, false).size());
        List<PointsInView.Mark> tech = at(0, 16).find(all, false, true);
        assertEquals(2, tech.size());
        assertEquals(CameraPlace.Kind.ENFORCEMENT, tech.get(0).kind);
        assertTrue(at(0, 16).find(all, false, false).isEmpty());
    }

    @Test public void theNearestIfThereAreTooMany() {
        List<Points.Point> all = new ArrayList<>();
        for (int i = 300; i > 0; i--) all.add(point(camera("n" + i, false, i * 5, 0)));
        List<PointsInView.Mark> found = at(0, 15).find(points(all), true, true);
        assertEquals(PointsInView.MOST, found.size());
        for (PointsInView.Mark m : found) assertTrue((m.lat - LAT) * 111320 <= PointsInView.MOST * 5 + 1);
    }

    @Test public void smallMovesChangeNothing() {
        PointsInView was = at(0, 15);
        assertTrue(was.covers(at(0, 15))); assertTrue(was.covers(at(900, 15))); assertTrue(was.covers(at(0, 15.5f)));
        assertFalse(was.covers(at(1300, 15))); assertFalse("further out", was.covers(at(0, 14))); assertFalse("closer there is room for all", was.covers(at(0, 16.5f)));
        assertFalse(was.covers(at(0, 12))); assertTrue(at(0, 12).covers(at(50_000, 11)));
    }
}
