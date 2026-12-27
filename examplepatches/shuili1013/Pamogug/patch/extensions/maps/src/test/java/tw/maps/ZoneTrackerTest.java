package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tw.maps.RouteZonesTest.Drive;
import tw.maps.ZoneTracker.Event;
import tw.maps.ZoneTracker.State;

/** Drives on routes over real zones. What is expected comes from the speed driven, not from the tracker's formula. */
public class ZoneTrackerTest {
    private final ZoneTracker tracker = new ZoneTracker();
    private final List<Event> events = new ArrayList<>();
    private double at;
    private long now = 1_000_000;

    /** One position a second at this speed, for so many seconds. */
    private void drive(double kmh, int seconds) {
        for (int i = 0; i < seconds; i++) {
            at += kmh / 3.6;
            now += 1000;
            fix(at);
        }
    }

    private Event fix(double metres) {
        Event e = tracker.at(metres, now);
        if (e != Event.NONE) events.add(e);
        assertTrue("average " + tracker.average, Double.isNaN(tracker.average) || tracker.average >= 0 && tracker.average <= 250);
        assertTrue("remaining " + tracker.remaining, tracker.remaining >= 0 && tracker.distance >= 0);
        return e;
    }

    private static List<Event> list(Event... e) { return java.util.Arrays.asList(e); }

    /** 台7乙線: the zone runs from 1000 m to 3800 m, at 40 km/h. */
    @Test public void steadySpeed() throws Exception {
        assertFalse(tracker.route(RouteZonesTest.t7().zones(), Double.NaN));
        drive(36, 60);
        assertEquals(State.BEFORE, tracker.state);
        assertEquals(400, tracker.distance, 15);
        assertTrue(Double.isNaN(tracker.average));
        drive(36, 50);
        assertEquals(State.INSIDE, tracker.state);
        assertEquals(list(Event.ENTERED), events);
        assertEquals(36, tracker.average, 0.01);
        assertEquals("10 m/s for 110 s, of 3800 m", 2700, tracker.remaining, 15);
        assertEquals(40, tracker.match.zone.limit);
        assertFalse(tracker.over);
        assertTrue(tracker.reliable);
        drive(36, 300);
        assertEquals(list(Event.ENTERED, Event.LEFT), events);
        assertEquals(State.NONE, tracker.state);
        assertNull(tracker.match);
        assertEquals(36, tracker.leftAverage, 0.01);
        assertTrue(tracker.leftReliable);
    }

    @Test public void changingSpeedAndAStop() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        at = 995;
        fix(at);
        // From the start on: 60 s at 60 km/h are 1000 m, 60 s standing, 60 s at 30 km/h are 500 m.
        drive(60, 60);
        assertEquals(60, tracker.average, 0.5);
        assertTrue(tracker.over);
        drive(0, 60);
        assertEquals("standing counts", 30, tracker.average, 0.5);
        assertFalse(tracker.over);
        drive(30, 60);
        assertEquals("1500 m in 180 s", 30, tracker.average, 0.5);
        drive(75, 60);
        assertEquals("2750 m in 240 s", 41.25, tracker.average, 0.6);
        assertTrue(tracker.over);
    }

    @Test public void overIsWhatIsShown() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        drive(40.4, 200);
        assertEquals(40.4, tracker.average, 0.01);
        assertFalse("40 is shown", tracker.over);
        ZoneTracker other = new ZoneTracker();
        other.route(RouteZonesTest.t7().zones(), Double.NaN);
        for (int i = 0; i < 200; i++) other.at(i * 40.6 / 3.6, i * 1000);
        assertEquals(40.6, other.average, 0.01);
        assertTrue("41 is shown", other.over);
    }

    /** What reports once a second do: nothing at a steady speed, and little when braking at the start. */
    @Test public void entryIsReckonedBetweenPositions() throws Exception {
        RouteZones route = RouteZonesTest.t7().zones();
        double from = route.matches.get(0).from;
        for (int offset = 0; offset < 1000; offset += 125) {
            ZoneTracker t = new ZoneTracker();
            t.route(route, Double.NaN);
            // 72 km/h, braking by 3 m/s2 to 36 km/h just around the start: the true place at every moment is known.
            double braking = from - 20 * 0.5;
            long entered = 0;
            for (int ms = offset - 5000; ms < 20_000; ms++) {
                double s = ms / 1000.0, brake = 10 / 3.0;
                double x = s < 0 ? braking + 20 * s : s < brake ? braking + 20 * s - 1.5 * s * s : braking + 20 * brake - 1.5 * brake * brake + 10 * (s - brake);
                if (entered == 0 && x >= from) entered = ms;
                if ((ms - offset) % 1000 != 0) continue;
                t.at(x, 100_000 + ms);
                if (!t.reliable || t.state != State.INSIDE) continue;
                double real = (x - from) / (ms - entered) * 3600;
                assertEquals("after " + (ms - entered) + " ms", real, t.average, 0.35);
            }
        }
    }

    @Test public void joinedHalfwayHasNoAverage() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        at = 2000;
        fix(at);
        assertEquals("navigation begins inside", State.INSIDE, tracker.state);
        assertEquals(1800, tracker.remaining, 15);
        drive(50, 100);
        assertTrue(Double.isNaN(tracker.average));
        assertFalse(tracker.over || tracker.reliable);
        assertEquals(1800 - 1389, tracker.remaining, 15);
        drive(50, 60);
        assertEquals(list(Event.ENTERED, Event.LEFT), events);
        assertTrue(Double.isNaN(tracker.leftAverage));
    }

    @Test public void leavingEarlyEndsItOnce() throws Exception {
        Drive drive = new Drive(RouteZonesTest.T2_73).go(0, -500).back().go(0, 1500);
        int turn = drive.points.size() - 1;
        tracker.route(drive.go(-4000, 0).zones(new RouteCameras.Road(0, "台2線"), new RouteCameras.Road(turn, "台62甲線")), Double.NaN);
        drive(72, 60);
        assertEquals("what is left of the route in it, not of the zone", 2000 - 1200, tracker.remaining, 60);
        drive(72, 200);
        assertEquals(list(Event.ENTERED, Event.LEFT), events);
        assertTrue(tracker.left.leaves);
        assertEquals(72, tracker.leftAverage, 0.01);
        assertEquals(State.NONE, tracker.state);
    }

    @Test public void reroutingKeepsTheEntry() throws Exception {
        Drive first = RouteZonesTest.t7();
        RouteZones route = first.zones();
        tracker.route(route, Double.NaN);
        drive(36, 200);
        double before = tracker.average, left = tracker.remaining;
        // From where the car is, the same way.
        RouteZones again = from(first, at).zones();
        assertTrue(tracker.route(again, Double.NaN));
        at = 0;
        drive(36, 1);
        assertEquals(before, tracker.average, 0.3);
        assertEquals(left - 10, tracker.remaining, 15);
        drive(72, 90);
        assertEquals("1010 m at 36 km/h, 1800 m at 72: 2800 m in 191 s less the last seconds", 2800 / 191.0 * 3.6, tracker.leftAverage, 1);
        assertEquals(list(Event.ENTERED, Event.LEFT), events);
        // Asked once more just after the end, it does not start again.
        assertFalse(tracker.route(from(first, 3790).zones(), Double.NaN));
        at = 0;
        drive(36, 60);
        assertEquals(list(Event.ENTERED, Event.LEFT), events);
    }

    /** The rest of a drive from so many metres on. */
    static Drive from(Drive whole, double metres) {
        double done = 0;
        for (int i = 1; i < whole.points.size(); i++) {
            double[] a = whole.points.get(i - 1), b = whole.points.get(i);
            double piece = SpeedZonesTest.metres(a[0], a[1], b[0], b[1]);
            if (done + piece > metres) {
                double t = (metres - done) / piece;
                Drive rest = new Drive(new double[] {a[0] + t * (b[0] - a[0]), a[1] + t * (b[1] - a[1])});
                rest.points.addAll(whole.points.subList(i, whole.points.size()));
                return rest;
            }
            done += piece;
        }
        throw new AssertionError();
    }

    /** A drive up to so many metres. */
    static Drive until(Drive whole, double metres) {
        double length = whole.length();
        whole.back();
        Drive part = from(whole, length - metres).back();
        whole.back();
        return part;
    }

    @Test public void reroutingElsewhereDropsIt() throws Exception {
        Drive first = RouteZonesTest.t7();
        tracker.route(first.zones(), Double.NaN);
        drive(36, 200);
        assertEquals(State.INSIDE, tracker.state);
        assertFalse(tracker.route(new Drive(from(first, at).points.get(0)).go(-3000, 3000).zones(), Double.NaN));
        assertEquals(State.NONE, tracker.state);
        assertTrue(Double.isNaN(tracker.average));
        assertNull(tracker.match);
        at = 0;
        drive(36, 100);
        assertEquals("nothing is announced", list(Event.ENTERED), events);
        tracker.route(null, Double.NaN);
        assertEquals(Event.NONE, tracker.at(5000, now + 1000));
    }

    @Test public void reroutingJustBeforeTheStartLosesNothing() throws Exception {
        Drive first = RouteZonesTest.t7();
        tracker.route(first.zones(), Double.NaN);
        drive(36, 99);
        tracker.route(from(first, 1005).zones(), Double.NaN);
        at = -15;
        drive(36, 60);
        assertEquals(State.INSIDE, tracker.state);
        assertEquals(36, tracker.average, 1);
    }

    @Test public void aGapInsideIsHeldAndThenMadeGood() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        drive(36, 150);
        double average = tracker.average, remaining = tracker.remaining;
        for (int i = 0; i < 60; i++) {
            now += 1000;
            fix(Double.NaN);
            assertFalse(tracker.reliable);
            assertEquals("held, not falling", average, tracker.average, 0);
            assertEquals(remaining, tracker.remaining, 0);
        }
        at += 60 * 5;  // 18 km/h meanwhile
        now += 1000;
        fix(at);
        assertTrue(tracker.reliable);
        assertEquals("500 m in 50 s and 300 m in 61", 800 / 111.0 * 3.6, tracker.average, 0.5);
        assertEquals(list(Event.ENTERED), events);
    }

    @Test public void aGapOverTheStartIsDoubtfulForAWhile() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        drive(36, 90);
        at += 200;
        now += 20_000;
        fix(at);
        assertEquals(State.INSIDE, tracker.state);
        assertEquals("by the speed over the gap", 36, tracker.average, 0.01);
        assertFalse(tracker.reliable);
        drive(30, 100);
        assertFalse(tracker.reliable);
        drive(30, 100);
        assertTrue("20 s are a tenth by now", tracker.reliable);
    }

    @Test public void aGapOverAllOfItEndsItOnce() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        drive(36, 90);
        at += 3500;
        now += 350_000;
        assertEquals(Event.LEFT, fix(at));
        assertEquals(36, tracker.leftAverage, 0.01);
        assertFalse(tracker.leftReliable);
        drive(36, 10);
        assertEquals(list(Event.LEFT), events);
    }

    @Test public void jumpsAreNotBelievedAtOnce() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        drive(36, 200);
        double average = tracker.average, remaining = tracker.remaining;
        for (double odd : new double[] {at + 1900, at - 900, 1e9}) {
            now += 1000;
            assertEquals(Event.NONE, fix(odd));
            assertFalse(tracker.reliable);
            assertEquals(average, tracker.average, 0);
            assertEquals(remaining, tracker.remaining, 0);
        }
        at += 30;
        drive(36, 1);
        assertTrue(tracker.reliable);
        assertEquals(36, tracker.average, 0.1);
        // Wandering back a little, and the same moment twice.
        now += 1000;
        fix(at - 30);
        assertTrue(tracker.average < 36 && tracker.average > 34);
        assertEquals(Event.NONE, tracker.at(at + 20, now));
        assertEquals(Event.NONE, tracker.at(at + 20, now - 5000));
        // One that stays is where the car is.
        at += 500;
        drive(36, 3);
        assertTrue(tracker.reliable);
        assertEquals(3800 - at, tracker.remaining, 15);
        assertEquals(list(Event.ENTERED), events);
    }

    /** Nobody drives 1500 m in a second: there is no average any more, also not once it would look believable again. */
    @Test public void aJumpAheadInsideHasNoAverage() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        at = 995;
        fix(at);
        drive(60, 10);
        assertEquals(60, tracker.average, 2);
        at += 1500;
        drive(60, 5);
        assertEquals(State.INSIDE, tracker.state);
        assertTrue(Double.isNaN(tracker.average));
        assertFalse(tracker.over);
        assertFalse(tracker.reliable);
        assertEquals("what is left is still known", 3800 - at, tracker.remaining, 15);
        drive(60, 50);
        assertEquals(State.INSIDE, tracker.state);
        assertTrue(Double.isNaN(tracker.average));
        drive(60, 60);
        assertEquals(list(Event.ENTERED, Event.LEFT), events);
        assertTrue(Double.isNaN(tracker.leftAverage));
    }

    /** Navigation starts with the position of the last drive, which was beyond the zone, until there is a new one. */
    @Test public void anOldPositionBeyondItDoesNotSkipIt() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), 4400);
        for (int i = 0; i < 5; i++) {
            now += 1000;
            fix(4400);
        }
        assertEquals(State.NONE, tracker.state);
        at = 0;
        drive(36, 60);
        assertEquals(State.BEFORE, tracker.state);
        assertEquals(400, tracker.distance, 15);
        drive(36, 50);
        assertEquals(State.INSIDE, tracker.state);
        assertEquals(36, tracker.average, 0.01);
        assertTrue(tracker.reliable);
        drive(36, 300);
        assertEquals(list(Event.ENTERED, Event.LEFT), events);
        assertEquals(36, tracker.leftAverage, 0.01);
        // Set back to the start once more: it is driven again, and measured again.
        at = 0;
        drive(36, 420);
        assertEquals(list(Event.ENTERED, Event.LEFT, Event.ENTERED, Event.LEFT), events);
    }

    /** The same with the old position inside it: that is no entry, and leaves nothing behind. */
    @Test public void anOldPositionInsideItIsForgotten() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), 2000);
        for (int i = 0; i < 5; i++) {
            now += 1000;
            fix(2000);
        }
        assertTrue(Double.isNaN(tracker.average));
        at = 0;
        drive(36, 60);
        assertEquals(State.BEFORE, tracker.state);
        drive(36, 50);
        assertEquals(State.INSIDE, tracker.state);
        assertEquals(36, tracker.average, 0.01);
    }

    @Test public void wanderingAroundTheEndEndsItOnce() throws Exception {
        tracker.route(RouteZonesTest.t7().zones(), Double.NaN);
        drive(36, 379);
        for (double d : new double[] {0, 15, -20, 25, -10, 12, 30}) {
            now += 1000;
            fix(3800 + d);
        }
        assertEquals(list(Event.ENTERED, Event.LEFT), events);
    }

    @Test public void twoZonesInARow() throws Exception {
        Drive east = new Drive(RouteZonesTest.T2_73).go(0, -500).back().to(RouteZonesTest.T2_79, 5900)
                .to(RouteZonesTest.T2_79B, 0).to(RouteZonesTest.T2_84, 4300).go(0, 500);
        RouteZones route = east.zones();
        tracker.route(route, Double.NaN);
        drive(54, 440);  // 6600 m
        assertEquals(list(Event.ENTERED, Event.LEFT, Event.ENTERED), events);
        assertEquals(54, tracker.leftAverage, 0.01);
        assertSame(route.matches.get(0), tracker.left);
        assertSame(route.matches.get(1), tracker.match);
        assertEquals("from its own start", 54, tracker.average, 0.01);
        drive(72, 100);
        assertTrue(tracker.average > 65 && tracker.average < 72);
        assertTrue(tracker.over);
        drive(72, 200);
        assertEquals(list(Event.ENTERED, Event.LEFT, Event.ENTERED, Event.LEFT), events);
    }

    /** With no metre between them, one position ends the first and begins the second. */
    @Test public void oneEndsWhereTheNextBegins() throws Exception {
        RouteZones route = new Drive(RouteZonesTest.T2_73).go(0, -500).back().to(RouteZonesTest.T2_79B, 5880).to(RouteZonesTest.T2_84, 4300).zones();
        assertEquals("the end is reckoned 20 m too far and gives way", route.matches.get(1).from, route.matches.get(0).to, 0);
        tracker.route(route, Double.NaN);
        int both = 0;
        for (int i = 0; i < 500; i++) {
            at += 15;
            now += 1000;
            if (fix(at) == Event.LEFT && tracker.state == State.INSIDE) both++;
        }
        assertEquals(1, both);
        assertNotNull(tracker.left);
        assertEquals("the same line for both", 54, tracker.average, 0.01);
        assertEquals(Collections.frequency(events, Event.LEFT), 1);
    }
}
