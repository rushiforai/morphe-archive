package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class DetourTest {
    private static final double[] TAICHUNG = {24.1372, 120.6860}, TAOYUAN = {24.9937, 121.3010}, NEAR = {24.04, 120.70};
    private static final LargeRoads.Stretch
        SECTION = new LargeRoads.Stretch("mr-74-1", "台74", false, new double[0][], new double[][] {{24.07, 120.69}, {24.08, 120.68}, {24.09, 120.67}, {24.10, 120.66}}),
        FREEWAY = new LargeRoads.Stretch("", "國道1", true, new double[0][], new double[0][]);
    private Detour detour;

    @Before public void begin() throws Exception { detour = new Detour(LargeRoadsTest.load(), true); }

    private static Detour.Trip trip(int minutes, int km, LargeRoads.Stretch... on) {
        Map<LargeRoads.Stretch, Double> barred = new LinkedHashMap<>();
        for (LargeRoads.Stretch s : on) barred.put(s, 3000.0);
        return new Detour.Trip(minutes * 60, km * 1000, barred);
    }

    private Detour.Question near(Detour.Question asked, Object answer, Detour.Trip... trips) {
        return detour.next(asked, answer, Arrays.asList(trips), TAICHUNG, NEAR);
    }

    private Detour.Question far(Detour.Question asked, Object answer, Detour.Trip... trips) {
        return detour.next(asked, answer, Arrays.asList(trips), TAICHUNG, TAOYUAN);
    }

    @Test public void whatIsAllowedIsTakenAsItIs() {
        assertNull(near(Detour.PLAIN, "a", trip(20, 10), trip(22, 11)));
        assertEquals("a", detour.end().answer);
        assertEquals(Arrays.asList(0, 1), detour.end().allowed);
        assertFalse(detour.changed());
    }

    @Test public void anotherOfTheFirstAnswerIsEnough() {
        assertNull(near(Detour.PLAIN, "a", trip(21, 15, SECTION), trip(26, 10), trip(24, 12)));
        assertEquals(Arrays.asList(1, 2), detour.end().allowed);
        assertEquals(24 * 60, detour.end().trip.seconds);
        assertTrue(detour.changed());
        assertEquals("other", DetourNotice.how(detour.end()));
    }

    @Test public void aSectionIsGoneRoundByAPlaceBesideIt() {
        Detour.Question q = near(Detour.PLAIN, "a", trip(21, 15, SECTION));
        assertFalse(q.avoid);
        assertEquals(1, q.through.size());
        assertSame(SECTION.past[0], q.through.get(0));
        q = near(q, "b", trip(22, 16, SECTION));
        assertSame(SECTION.past[1], q.through.get(0));
        assertNull(near(q, "c", trip(27, 12)));
        assertEquals("c", detour.end().answer);
        assertEquals("through", DetourNotice.how(detour.end()));
        assertEquals(Collections.singleton("台74"), detour.avoided);
    }

    @Test public void theFreewayASectionLeadsIntoIsGoneRoundWithIt() {
        LargeRoads.Stretch ten = new LargeRoads.Stretch("", "國道10", true, new double[0][], new double[0][]);
        LargeRoads.Stretch viaduct = new LargeRoads.Stretch("mr-dazhong-1", "高雄大中路高架", false, new double[0][], new double[][] {{22.68, 120.31}}, "國道10", Collections.singletonList("都會快速公路"));
        Map<LargeRoads.Stretch, Double> barred = new LinkedHashMap<>();
        barred.put(viaduct, 800.0);
        barred.put(ten, 1500.0);
        Detour.Question q = near(Detour.PLAIN, "a", new Detour.Trip(600, 4000, barred));
        assertFalse(q.avoid);
        assertEquals(1, q.through.size());
        assertSame(viaduct.past[0], q.through.get(0));
        // Far along the freeway no place beside the viaduct helps.
        barred.put(ten, 20_000.0);
        detour = new Detour(detour.roads, true);
        assertSame(Detour.AVOIDING, near(Detour.PLAIN, "a", new Detour.Trip(1200, 24_000, barred)));
    }

    @Test public void whenNoPlaceHelpsHighwaysAreAvoided() {
        Detour.Question q = near(Detour.PLAIN, "a", trip(21, 15, SECTION));
        for (int i = 0; i < 3; i++) q = near(q, "p" + i, trip(22, 16, SECTION));
        assertTrue(q.avoid);
        assertTrue(q.through.isEmpty());
        assertNull(near(q, "d", trip(30, 14)));
        assertEquals("d", detour.end().answer);
    }

    @Test public void aFreewayMeansAvoidingAndTheCoastIfItIsFar() {
        Detour.Question q = far(Detour.PLAIN, "a", trip(111, 144, FREEWAY));
        assertTrue(q.avoid && q.through.isEmpty());
        q = far(q, "b", trip(244, 151), trip(238, 148));
        assertTrue(q.avoid && q.coast && q.through.size() > 5);
        assertNull(far(q, "c", trip(203, 163)));
        assertEquals("c", detour.end().answer);
    }

    @Test public void theCoastHasToBeWorthIt() {
        Detour.Question q = far(Detour.PLAIN, "a", trip(111, 144, FREEWAY));
        q = far(q, "b", trip(238, 148));
        assertNull(far(q, "c", trip(236, 180)));
        assertEquals("b", detour.end().answer);
    }

    @Test public void theCoastWithAFreewayInItIsNotTaken() {
        Detour.Question q = far(Detour.PLAIN, "a", trip(111, 144, FREEWAY));
        q = far(q, "b", trip(238, 148));
        assertNull(far(q, "c", trip(200, 180, FREEWAY)));
        assertEquals("b", detour.end().answer);
    }

    @Test public void aShortWayIsNotSentToTheCoast() {
        Detour.Question q = near(Detour.PLAIN, "a", trip(20, 25, FREEWAY));
        assertNull(near(q, "b", trip(35, 22)));
        assertEquals("b", detour.end().answer);
    }

    @Test public void withoutAnyWayTheLeastBarredIsGivenAndSaid() {
        Detour.Question q = Detour.PLAIN;
        int asked = 0;
        do {
            Map<LargeRoads.Stretch, Double> barred = new LinkedHashMap<>();
            barred.put(SECTION, asked == 2 ? 900.0 : 3000.0);
            q = detour.next(q, asked, Collections.singletonList(new Detour.Trip(1200, 9000, barred)), TAICHUNG, NEAR);
        } while (q != null && ++asked < 50);
        assertTrue(asked < Detour.MOST);
        assertEquals(2, detour.end().answer);
        assertTrue(detour.end().allowed.isEmpty());
        assertEquals("none", DetourNotice.how(detour.end()));
    }

    @Test public void withStopsOnTheWayNoPlacesAreAdded() throws Exception {
        detour = new Detour(LargeRoadsTest.load(), false);
        Detour.Question q = far(Detour.PLAIN, "a", trip(111, 144, SECTION));
        assertTrue(q.avoid && q.through.isEmpty());
        assertNull(far(q, "b", trip(238, 148)));
        assertNotNull(detour.end());
    }

    @Test public void aNoticeIsNotRepeatedForAWhile() {
        assertTrue(DetourNotice.fresh("台74 test", 1000));
        assertFalse(DetourNotice.fresh("台74 test", 60_000));
        assertTrue(DetourNotice.fresh("台74 test", 40 * 60_000));
    }
}
