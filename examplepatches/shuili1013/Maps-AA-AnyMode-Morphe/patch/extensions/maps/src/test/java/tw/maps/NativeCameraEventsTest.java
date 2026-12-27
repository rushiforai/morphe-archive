package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class NativeCameraEventsTest {
    /** Named as in 26.49. */
    public static final class bmra { public long a; }
    public static final class Prompt { public String a = "something else"; public bmra f; }
    public static final class SoundOnlyPrompt { public bmra a; }
    public static final class Card { public Object s; }
    static final class Listener { final Card b = new Card(); }
    public static final class Event { public int c; public Object d; public int s; }
    public static final class Incident { public List<String> o; public Place p; }
    public static final class Place { public int c = 4; public Object d; }
    public static final class Stretch { public int c; }
    public static final class Events { public List<Event> g; }
    public static final class Route { public Events o; }

    @After public void tearDown() {
        ManagerSettings.values = null;
        SpeedCameraAlerts.alerter.shownNatively = Collections.emptySet();
    }

    private static SpeedCameraData.Camera camera(String kinds) {
        return SpeedCameraDataTest.parseTech(RouteCamerasTest.row(0, kinds.length() * 1000, -1, 180, kinds, "甲路")).cameras.get(0);
    }

    private static bmra announcement(long id) {
        bmra a = new bmra();
        a.a = id;
        return a;
    }

    @Test public void leavesARouteItCannotReadAlone() {
        ManagerSettings.values = Collections.singletonMap(ManagerSettings.SPEED_CAMERAS, "true");
        Object events = new Object();
        assertSame(events, NativeCameraEvents.add(events, new Object()));
        assertNull(NativeCameraEvents.add(null, new Object()));
        assertNull(NativeCameraEvents.secondsBefore(new Object()));
        assertNull(NativeCameraEvents.secondsBefore(null));
        assertTrue(NativeCameraEvents.rationed(new Object(), true));
        assertFalse(NativeCameraEvents.rationed(null, false));
        assertFalse(NativeCameraEvents.heard(new Object()));
        assertFalse(NativeCameraEvents.heard(null));
        NativeCameraEvents.sounding(new Object(), 1000);
        NativeCameraEvents.sounding(null, 1000);
        assertTrue(SpeedCameraAlerts.alerter.shownNatively.isEmpty());
    }

    static Event event(long id, int type, int metres) {
        Stretch stretch = new Stretch();
        stretch.c = metres;
        Incident incident = new Incident();
        incident.o = Collections.singletonList(Long.toString(id));
        incident.p = new Place();
        incident.p.d = stretch;
        Event event = new Event();
        event.c = 22;
        event.d = incident;
        event.s = type;
        return event;
    }

    @Test public void announcesInTimeAtAnySpeed() {
        Route route = new Route();
        route.o = new Events();
        route.o.g = Arrays.asList(event(CameraEvents.id("speed:1", 1), 6, 2000), event(CameraEvents.id("tech:1", 1), 40, 3000), event(77, 4, 4000));
        assertTrue(NativeCameraEvents.bySpeed(route, 2000, false));
        assertFalse("the server's as before", NativeCameraEvents.bySpeed(route, 4000, false));
        assertTrue(NativeCameraEvents.bySpeed(route, 4000, true));

        java.time.Duration day = java.time.Duration.ofHours(24), soon = java.time.Duration.ofSeconds(8);
        assertSame("still far", day, NativeCameraEvents.timeTo(route, 1690, 2000, day));
        assertEquals("standing 290 m before it", java.time.Duration.ofSeconds(30), NativeCameraEvents.timeTo(route, 1710, 2000, day));
        assertSame(soon, NativeCameraEvents.timeTo(route, 1710, 2000, soon));
        assertSame("red light", day, NativeCameraEvents.timeTo(route, 2800, 3000, day));
        assertEquals(java.time.Duration.ofSeconds(20), NativeCameraEvents.timeTo(route, 2860, 3000, day));
        assertSame("passed", day, NativeCameraEvents.timeTo(route, 3000, 3000, day));
        assertSame("the server's", day, NativeCameraEvents.timeTo(route, 3990, 4000, day));
        assertNull(NativeCameraEvents.timeTo(route, 1710, 2000, null));
        assertSame(day, NativeCameraEvents.timeTo(new Object(), 1710, 2000, day));

        route.o = null;
        assertFalse(NativeCameraEvents.bySpeed(route, 2000, false));
    }

    @Test public void answersForOwnEventsOnly() {
        long own = CameraEvents.id("tech:1", 1);
        Incident incident = new Incident();
        Event event = new Event();
        event.c = 22;
        event.d = incident;
        incident.o = Collections.singletonList(Long.toString(own));
        event.s = 6;
        assertEquals((Integer) NativeCameraEvents.SECONDS_BEFORE, NativeCameraEvents.secondsBefore(event));
        event.s = 40;
        assertEquals((Integer) NativeCameraEvents.SECONDS_BEFORE_RED_LIGHT, NativeCameraEvents.secondsBefore(event));
        for (List<String> ids : Arrays.asList(Collections.<String>emptyList(), Collections.singletonList("4665464552010697314"),
                Collections.singletonList("not a number"))) {
            incident.o = ids;
            assertNull(NativeCameraEvents.secondsBefore(event));
        }
        event.c = 5;
        assertNull(NativeCameraEvents.secondsBefore(event));

        java.time.Duration half = java.time.Duration.ofSeconds(30), short_ = java.time.Duration.ofSeconds(4);
        assertEquals(java.time.Duration.ofSeconds(10), NativeCameraEvents.cardTime(announcement(own), half));
        assertSame(short_, NativeCameraEvents.cardTime(announcement(own), short_));
        assertSame(half, NativeCameraEvents.cardTime(announcement(77), half));
        assertSame(half, NativeCameraEvents.cardTime(null, half));

        assertFalse(NativeCameraEvents.rationed(announcement(own), true));
        assertTrue("the server's stay rationed", NativeCameraEvents.rationed(announcement(77), true));
        assertFalse(NativeCameraEvents.rationed(announcement(77), false));
    }

    @Test public void ourOwnSoundIsQuietOnlyForWhatMapsAnnounces() {
        SpeedCameraData.Camera first = camera("speed"), second = camera("red");
        long id = CameraEvents.id(first.id, 1);
        NativeCameraEvents.remember(Collections.singletonMap(id, new CameraPlace(0, Arrays.asList(first, second))));
        assertTrue("an icon alone is no announcement", SpeedCameraAlerts.alerter.shownNatively.isEmpty());

        Listener listener = new Listener();
        Prompt prompt = new Prompt();
        prompt.f = announcement(id);
        listener.b.s = prompt;
        NativeCameraEvents.sounding(listener, -1);
        assertTrue("no sound after all", SpeedCameraAlerts.alerter.shownNatively.isEmpty());
        SoundOnlyPrompt other = new SoundOnlyPrompt();
        other.a = announcement(77);
        listener.b.s = other;
        NativeCameraEvents.sounding(listener, 1200);
        assertTrue("not ours", SpeedCameraAlerts.alerter.shownNatively.isEmpty());

        listener.b.s = prompt;
        NativeCameraEvents.sounding(listener, 1200);
        assertEquals("with the other camera at that place", new HashSet<>(Arrays.asList(first.id, second.id)),
                SpeedCameraAlerts.alerter.shownNatively);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
        assertTrue("the sound is back for the next time", SpeedCameraAlerts.alerter.shownNatively.isEmpty());
    }

    @Test public void aCardIsSilentWhenOurSoundCameFirst() {
        String row = RouteCamerasTest.row(0, 0, -1, 180, "red", "甲路");
        SpeedCameraData data = SpeedCameraDataTest.parseTech(row);
        String id = data.cameras.get(0).id;
        NativeCameraEvents.remember(Collections.singletonMap(CameraEvents.id(id, 1), new CameraPlace(0, data.cameras)));
        SoundOnlyPrompt prompt = new SoundOnlyPrompt();
        prompt.a = announcement(CameraEvents.id(id, 1));
        assertFalse(NativeCameraEvents.heard(prompt));
        double south = RouteCamerasTest.LAT - 80 / 111_000.0;
        long now = 10_000_000_000L;
        SpeedCameraAlerts.alerter.at(null, data, south, RouteCamerasTest.LNG, 10, 0, now);
        assertEquals(SpeedCameraAlerter.Sound.ENFORCEMENT,
                SpeedCameraAlerts.alerter.at(null, data, south, RouteCamerasTest.LNG, 10, 0, now + 1000));
        assertTrue(NativeCameraEvents.heard(prompt));
    }
}
