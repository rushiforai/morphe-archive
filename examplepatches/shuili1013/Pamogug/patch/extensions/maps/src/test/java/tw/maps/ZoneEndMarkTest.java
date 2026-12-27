package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** The markers at the start and the end of a zone, 台7乙線 5.3K to 8.1K. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ZoneEndMarkTest {
    @Test public void firstWhatItIsAndThenHowFar() {
        assertSame(ZoneEndMark.WORDS, ZoneEndMark.at(0));
        assertSame(ZoneEndMark.WORDS, ZoneEndMark.at(ZoneEndMark.WORDS_MS - 1));
        assertSame(ZoneEndMark.DISTANCE, ZoneEndMark.at(ZoneEndMark.WORDS_MS));
    }

    /** The flag's part of a picture, without the line around it. */
    private static Bitmap flag(Bitmap all) { return Bitmap.createBitmap(all, 22, 22, 28, 28); }

    @Test public void theFlagStaysWhereItIs() {
        for (boolean dark : new boolean[] {false, true}) {
            Bitmap closed = NativeCameraIcons.end("", "區間終點", 2, dark);
            assertEquals("round", closed.getHeight(), closed.getWidth());
            for (String text : new String[] {"區間終點", "Zone end", "1.1 公里", "50 m"}) {
                Bitmap now = NativeCameraIcons.end(text, "區間終點", 2, dark);
                assertEquals(closed.getHeight(), now.getHeight());
                assertEquals("nothing of the one before to be seen", Math.ceil(Math.max(NativeCameraIcons.wide(text, 2), NativeCameraIcons.wide("區間終點", 2))), now.getWidth(), 0);
                assertTrue(text, flag(closed).sameAs(flag(now)));
            }
            assertEquals("the start's is as high", closed.getHeight(), NativeCameraIcons.start("", 2, dark).getHeight());
        }
    }

    @Test public void openingAndClosing() {
        String words = "區間終點", far = "1.1 公里";
        for (boolean dark : new boolean[] {false, true}) {
            for (String[] way : new String[][] {{"", words}, {words, far}, {far, ""}, {far, "1.0 公里"}}) {
                List<Bitmap> all = NativeCameraIcons.ends(way[0], way[1], words, 24, 2, dark);
                Bitmap first = NativeCameraIcons.end(way[0], "", 2, dark), last = NativeCameraIcons.end(way[1], "", 2, dark);
                assertEquals(24, all.size());
                for (Bitmap one : all) {
                    assertEquals("all of one size", NativeCameraIcons.end(words, "", 2, dark).getWidth(), one.getWidth());
                    assertEquals(first.getHeight(), one.getHeight());
                    assertTrue("the flag stays", flag(first).sameAs(flag(one)));
                }
                assertTrue("begins as it was", part(all.get(0), first).sameAs(first));
                assertTrue("ends as it will be", part(all.get(23), last).sameAs(last));
                Bitmap before = NativeCameraIcons.ends(way[0], way[0], words, 1, 2, dark).get(0);
                assertTrue("the label before has the same picture", before.sameAs(all.get(0)));
                assertTrue("and the one after", NativeCameraIcons.ends(way[1], way[1], words, 1, 2, dark).get(0).sameAs(all.get(23)));
            }
        }
    }

    private static Bitmap part(Bitmap all, Bitmap like) { return Bitmap.createBitmap(all, 0, 0, like.getWidth(), like.getHeight()); }

    @Test public void movesOnceAndGetsThere() {
        assertEquals(0, ZoneEndMark.step(0, 24));
        int before = 0;
        for (int ms = 0; ms <= ZoneEndMark.MOVING_MS; ms += 8) {
            int step = ZoneEndMark.step(ms, 24);
            assertTrue(step >= before);
            before = step;
        }
        assertEquals(23, ZoneEndMark.step(ZoneEndMark.MOVING_MS, 24));
        assertEquals(23, ZoneEndMark.step(5000, 24));
    }

    private static List<SpeedCameraData.Camera> rows(RouteZones on) throws Exception {
        List<SpeedCameraData.Camera> rows = new ArrayList<>();
        for (SpeedCameraData.Camera c : SpeedCameraData.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.directions()).cameras) {
            if (on.matches.get(0).zone.covers(c)) rows.add(c);
        }
        return rows;
    }

    private static boolean contains(byte[] whole, byte[] part) {
        return new String(whole, StandardCharsets.ISO_8859_1).contains(new String(part, StandardCharsets.ISO_8859_1));
    }

    @Test public void theEndIsAnEventThatSaysNothing() throws Exception {
        RouteCameras path = ZoneWatchTest.southbound(600, 800);
        RouteZones on = ZoneWatchTest.zones(path);
        CameraPlace start = CameraPlace.start(on.matches.get(0), rows(on)), end = CameraPlace.end(on.matches.get(0), rows(on), path.length());
        assertNotNull(end);
        assertTrue(end.end);
        assertEquals(3400, end.metres, 5);
        assertTrue(end.wanted(true, false));
        assertFalse(end.wanted(false, true));
        CameraEvents.Result r = CameraEvents.add(new byte[0], Arrays.asList(start, end), path.length(), true);
        assertEquals("each with an id of its own", 2, r.added.size());
        byte[] told = {(byte) (23 << 3 | 2 & 0x7f | 0x80), 1, 4, 8, 2, 16, 2}, silent = {(byte) (23 << 3 | 2 & 0x7f | 0x80), 1, 4, 8, 1, 16, 1};
        byte[] only = CameraEvents.add(new byte[0], Collections.singletonList(end), path.length(), true).bytes;
        assertTrue("neither shown nor announced", contains(only, silent));
        assertFalse(contains(only, told));
        assertTrue("as the start is", contains(CameraEvents.add(new byte[0], Collections.singletonList(start), path.length(), true).bytes, told));
    }

    @Test public void noEndWhereTheRouteDoesNotGetThere() throws Exception {
        RouteCameras path = ZoneWatchTest.southbound(600, 800);
        RouteZones on = ZoneWatchTest.zones(path);
        RouteZones.Match m = on.matches.get(0);
        assertNull("the route is over before", CameraPlace.end(m, rows(on), 3000));
        assertNull("it turns off", CameraPlace.end(new RouteZones.Match(m.zone, m.from, m.to, false, true), rows(on), path.length()));
    }

    /** What the end adds is none of the cameras ahead, and Maps is given no time to announce it. */
    @Test public void theEndIsNoCamera() throws Exception {
        RouteCameras path = ZoneWatchTest.southbound(600, 800);
        RouteZones on = ZoneWatchTest.zones(path);
        CameraPlace end = CameraPlace.end(on.matches.get(0), rows(on), path.length());
        long id = CameraEvents.id("end:" + end.zone.zone.id, 1);
        NativeCameraEvents.remember(Collections.singletonMap(id, end));
        NativeCameraEventsTest.Event event = NativeCameraEventsTest.event(id, 40, 3400);
        assertTrue(NativeCameraEvents.silent(event));
        assertNull(NativeCameraEvents.secondsBefore(event));
        NativeCameraEventsTest.Route route = new NativeCameraEventsTest.Route();
        route.o = new NativeCameraEventsTest.Events();
        route.o.g = Collections.singletonList(event);
        assertTrue(NativeCameraEvents.items(route).isEmpty());
        assertFalse("by the time Maps has planned", NativeCameraEvents.bySpeed(route, 3400, false));
    }
}
