package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CameraAheadTest {
    private final CameraAhead ahead = new CameraAhead();

    private static CameraAhead.Item item(int metres, String kinds) {
        return new CameraAhead.Item(metres, metres, new CameraPlace(metres,
                SpeedCameraDataTest.parseTech(RouteCamerasTest.row(0, metres, -1, 180, kinds, "甲路")).cameras));
    }

    private static final List<CameraAhead.Item> ROUTE = Arrays.asList(item(2000, "speed"), item(2300, "red"), item(2380, "red speed"));

    private int at(double metres, double kmh) {
        ahead.update(ROUTE, metres, kmh / 3.6);
        return ahead.next == null ? -1 : ahead.distance;
    }

    @Test public void appearsInTimeAndGoesAfterPassing() {
        assertEquals(-1, at(1400, 40));
        assertNull(ahead.next);
        assertEquals("in town", 500, at(1500, 40));
        assertEquals("stays when slowing down or set back", 520, at(1480, 0));
        assertEquals(1, at(1999, 40));
        assertEquals("the next one at once", 300, at(2000, 40));
        assertEquals(2300, ahead.next.metres);
        assertEquals("two close together, one after the other", 80, at(2300, 40));
        assertEquals(-1, at(2380, 40));
        assertEquals(-1, at(3000, 40));
    }

    @Test public void appearsSoonerOnFastRoads() {
        assertEquals(-1, at(990, 90));
        assertEquals(1000, at(1000, 90));
        ahead.clear();
        assertEquals("1080 m are 30 s", 1050, at(950, 130));
        ahead.clear();
        assertEquals("speed unknown", -1, at(1499, Double.NaN));
        assertEquals(500, at(1500, Double.NaN));
    }

    @Test public void theLimitComesWithTheAnnouncement() {
        at(1400, 40);
        assertEquals(-1, ahead.limit);
        at(1500, 40);
        assertEquals("with the distance", 50, ahead.limit);
        at(1700, 0);
        assertEquals("stays", 50, ahead.limit);
        at(1650, 0);
        assertEquals("stays", 50, ahead.limit);
        at(2000, 40);
        assertEquals("a red light camera has none, but the one 80 m behind it is too far still", -1, ahead.limit);
        at(2085, 40);
        assertEquals("nor does it hide it", 50, ahead.limit);
        at(2380, 40);
        assertEquals(-1, ahead.limit);
    }

    @Test public void tooFastByTheNumberShown() {
        assertFalse(CameraAheadView.tooFast("50", 50));
        assertTrue(CameraAheadView.tooFast("51", 50));
        assertTrue(CameraAheadView.tooFast("112", 110));
        assertFalse(CameraAheadView.tooFast("--", 50));
        assertFalse(CameraAheadView.tooFast("", 50));
        assertFalse("no limit", CameraAheadView.tooFast("90", 0));
    }

    @Test public void knowsWhenItHasBeenAnnounced() {
        at(1500, 40);
        assertFalse(ahead.announced);
        at(1700, 40);
        assertTrue(ahead.announced);
        at(1690, 0);
        assertTrue("stays", ahead.announced);
        at(2000, 40);
        assertFalse("red lights later", ahead.announced);
        at(2150, 20);
        assertTrue(ahead.announced);
        ahead.clear();
        assertFalse(ahead.announced);
    }

    @Test public void survivesAnotherRoute() {
        at(1900, 40);
        ahead.update(new ArrayList<>(), 10, 10);
        assertNull(ahead.next);
        assertEquals(-1, ahead.limit);
        ahead.update(ROUTE.subList(1, 3), 2250, 10);
        assertEquals(50, ahead.distance);
        ahead.clear();
        assertNull(ahead.next);
        assertEquals(-1, ahead.limit);
    }

    /** The metres at which it tells of passing one, driving [from] [to] in steps of [step]. */
    private List<Integer> passing(List<CameraAhead.Item> items, int from, int to, int step) {
        List<Integer> passed = new ArrayList<>();
        for (int at = from; at <= to; at += step) {
            ahead.update(items, at, step);
            if (ahead.passed) passed.add(at);
        }
        return passed;
    }

    @Test public void tellsOnceOfEachCameraPassed() {
        assertEquals("speed, red light, and both", Arrays.asList(2005, 2305, 2380), passing(ROUTE, 1000, 3000, 15));
        ahead.clear();
        assertEquals("began behind it", new ArrayList<>(), passing(ROUTE.subList(0, 1), 2001, 2500, 15));
    }

    @Test public void theStartOfAZoneIsNotPassed() {
        CameraAhead.Item zone = item(2000, "average");
        assertEquals(CameraPlace.Kind.ZONE, zone.place.kind);
        assertEquals(new ArrayList<>(), passing(Arrays.asList(zone), 1000, 3000, 15));
    }

    @Test public void standingOrBeingSetBackIsNotPassing() {
        for (int metres : new int[] {1990, 1999, 1999, 1995}) {
            at(metres, 0);
            assertFalse(ahead.passed);
        }
        at(2000, 40);
        assertTrue("at it", ahead.passed);
        for (int metres : new int[] {2000, 1980, 2010, 1950, 2020}) {
            at(metres, 40);
            assertFalse("the same again", ahead.passed);
        }
        at(1500, 40);
        assertFalse(ahead.passed);
        assertEquals("another lap", Arrays.asList(2005), passing(ROUTE, 1600, 2200, 15));
    }

    @Test public void aJumpIsNotPassing() {
        at(1790, 40);
        assertTrue(ahead.announced);
        at(2001, 40);
        assertFalse(ahead.passed);
        ahead.clear();
        at(1900, 40);
        at(2050, 40);
        assertTrue("some seconds without news are none", ahead.passed);
    }

    @Test public void anotherRouteIsNotPassing() {
        at(1950, 40);
        assertTrue(ahead.announced);
        ahead.clear();
        at(2010, 40);
        assertFalse("off the route meanwhile", ahead.passed);
        at(1950, 40);
        ahead.update(new ArrayList<>(), 2010, 11);
        assertFalse("not on the new one, or switched off", ahead.passed);
        at(1950, 40);
        CameraAhead.Item same = new CameraAhead.Item(2000, 60, ROUTE.get(0).place);
        ahead.update(Arrays.asList(same), 15, 11);
        assertFalse(ahead.passed);
        assertEquals("the same camera, reckoned from a new start", 45, ahead.distance);
        ahead.update(Arrays.asList(same), 62, 11);
        assertTrue(ahead.passed);
    }

    @Test public void roundsLikeMaps() {
        int[] metres = {4, 5, 14, 95, 112, 299, 300, 324, 325, 974, 975, 1000, 1040, 1050, 1249, 9949, 12400};
        String[] text = {"0 公尺", "10 公尺", "10 公尺", "100 公尺", "110 公尺", "300 公尺", "300 公尺", "300 公尺", "350 公尺", "950 公尺",
                "1.0 公里", "1.0 公里", "1.0 公里", "1.1 公里", "1.2 公里", "9.9 公里", "12 公里"};
        for (int i = 0; i < metres.length; i++) assertEquals(text[i], CameraAhead.text(metres[i], true));
        assertEquals("150 m", CameraAhead.text(151, false));
        assertEquals("1.2 km", CameraAhead.text(1200, false));
    }

    /** In diameters of the speed's circle; the limit and the average take about one each, the badge one and the gap. */
    @Test public void onTheCarItIsAsLargeAsThereIsRoomFor() {
        fit("room for all", 2, false, 1.5f, fit(9, 9, true, true));
        fit("room for one badge on top", 2, false, 1.5f, fit(6.25f, 9, true, true));
        fit("the badge goes beside the speed first", 2, true, 1.5f, fit(5, 9, true, true));
        fit("then all is smaller", 2, true, 1.07f, fit(3.2f, 9, true, true));
        fit("and only then the average goes, two badges beside", 1, true, 1.35f, fit(2.9f, 9, true, true));
        fit("clear of the arrow", 2, true, 1.4f, fit(5, 3, true, true));
        fit("never smaller than Maps has it", 2, false, 1, fit(5, 1, true, true));
        fit("no room for a capsule", 0, true, 1.5f, fit(1.9f, 9, true, true));
    }

    @Test public void onTheCarTheSpeedIsAsLargeWhateverIsThere() {
        for (float high = 1; high < 9; high += 0.05f) {
            for (float wide : new float[] {1, 2.5f, 3, 9}) {
                CameraAheadView.Fit all = fit(high, wide, true, true);
                for (int what = 0; what < 3; what++) {
                    CameraAheadView.Fit some = fit(high, wide, what > 0, what > 1);
                    assertEquals("room " + high + " x " + wide, all.larger, some.larger, 0);
                    assertTrue(some.larger >= 1);
                }
            }
        }
        CameraAheadView.Fit wide = CameraAheadView.Fit.of(2.84f, 3, 8 / 55f, 1.5f, 90 / 55f, 1, false, false, false);
        fit("beside Maps' own sign the badge stays on top", 2, false, 1.32f, wide);
    }

    private static CameraAheadView.Fit fit(float high, float wide, boolean sign, boolean part) {
        return CameraAheadView.Fit.of(high, wide, 8 / 55f, 1.5f, 1, 1, sign, part, false);
    }

    @Test public void onTheCarACamerasBadgeGoesBeforeTheZones() {
        for (float high = 1; high < 9; high += 0.05f) {
            for (float wide : new float[] {1, 2.5f, 3, 9}) {
                CameraAheadView.Fit one = fit(high, wide, true, true), zone = CameraAheadView.Fit.of(high, wide, 8 / 55f, 1.5f, 1, 1, true, true, true);
                assertEquals("as large, room " + high + " x " + wide, one.larger, zone.larger, 0);
                assertEquals("the average stays", one.parts, zone.parts);
                if (!zone.both) assertTrue("only without room for two circles above each other", (2 + 8 / 55f) * zone.larger > high);
            }
        }
    }

    private static void fit(String what, int parts, boolean aside, float larger, CameraAheadView.Fit is) {
        assertEquals(what, parts, is.parts);
        assertEquals(what, aside, is.aside);
        assertEquals(what, larger, is.larger, 0.02f);
    }
}
