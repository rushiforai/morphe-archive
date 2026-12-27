package tw.maps;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CameraEventsTest {
    private static final RouteCameras ROUTE = RouteCamerasTest.route(0, 0, 0, 5000);

    private static List<CameraPlace> passes(String... rows) {
        return CameraPlace.of(new ArrayList<>(), ROUTE.passes(RouteCamerasTest.data(rows)));
    }

    private static String camera(double north, String kinds) {
        return RouteCamerasTest.row(0, north, -1, 180, kinds, "甲路");
    }

    private static CameraEvents.Result add(byte[] message, String... rows) {
        return CameraEvents.add(message, passes(rows), ROUTE.length(), true);
    }

    // The same few field numbers, written here on their own.
    private static byte[] field(int number, byte[] body) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        varint(out, number << 3 | 2);
        varint(out, body.length);
        out.write(body, 0, body.length);
        return out.toByteArray();
    }

    private static byte[] field(int number, long value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        varint(out, (long) number << 3);
        varint(out, value);
        return out.toByteArray();
    }

    private static void varint(ByteArrayOutputStream out, long v) {
        for (; (v & ~0x7fL) != 0; v >>>= 7) out.write((int) (v & 0x7f | 0x80));
        out.write((int) v);
    }

    private static byte[] join(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] p : parts) out.write(p, 0, p.length);
        return out.toByteArray();
    }

    private static byte[] server(String id, int type, int metres, int length) {
        return field(4, join(field(9, 13), field(13, type), field(22, join(field(4, id.getBytes(StandardCharsets.UTF_8)),
                field(6, field(4, join(field(1, metres), field(2, length))))))));
    }

    /** The bytes of each event, in order. */
    private static List<byte[]> events(byte[] message) {
        List<byte[]> out = new ArrayList<>();
        for (int i = 0; i < message.length; ) {
            int start = i, wire = message[i++] & 7, size = 0;
            if (wire == 0) { while (message[i++] < 0); continue; }
            for (int shift = 0; ; shift += 7) { byte b = message[i++]; size |= (b & 0x7f) << shift; if (b >= 0) break; }
            i += size;
            if (message[start] >> 3 == 4) out.add(Arrays.copyOfRange(message, start, i));
        }
        return out;
    }

    private static boolean contains(byte[] whole, String text) {
        return new String(whole, StandardCharsets.ISO_8859_1).contains(new String(text.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1));
    }

    @Test public void addsInOrderAndKeepsTheServersBytes() {
        byte[] jam = server("4665464552010697314", 4, 1000, 800), other = field(7, 3), work = server("9", 11, 4000, 50);
        CameraEvents.Result r = add(join(other, jam, work), camera(500, "red"), camera(3000, "speed"), camera(4500, "average"));
        List<byte[]> events = events(r.bytes);
        assertEquals(5, events.size());
        assertEquals(5, r.events);
        assertEquals(3, r.added.size());
        assertArrayEquals(jam, events.get(1));
        assertArrayEquals(work, events.get(3));
        assertArrayEquals(other, Arrays.copyOf(r.bytes, other.length));
        assertTrue(contains(events.get(0), "科技執法 闖紅燈照相"));
        assertTrue(contains(events.get(2), "測速照相 速限 50 km/h"));
        assertTrue(contains(events.get(4), "區間測速 速限 50 km/h"));
        assertTrue("whose data it is", contains(events.get(4), "資料來源：縣市警察局"));
    }

    @Test public void namesTheSourceOfSpeedCameras() {
        String row = "臺北市,中正區,甲路,警察局,分局," + RouteCamerasTest.at(0, 500) + ",南北雙向,60\r\n";
        CameraEvents.Result r = CameraEvents.add(new byte[0],
                CameraPlace.of(ROUTE.passes(SpeedCameraDataTest.parse(row)), new ArrayList<>()), ROUTE.length(), false);
        assertTrue(contains(r.bytes, "Source: 警政署"));
        assertTrue(contains(r.bytes, "Speed camera 60 km/h"));
    }

    @Test public void leavesTheServersCamerasAlone() {
        for (int type : new int[] {6, 14, 38, 39, 40, 41}) {
            CameraEvents.Result r = add(server("1", type, 1000, 100), camera(1200, "speed"), camera(1400, "speed"));
            assertEquals("150 m past its end", 1, r.known);
            assertEquals(1, r.added.size());
        }
        CameraEvents.Result all = add(server("1", 6, 1000, 100), camera(900, "red"));
        assertNull("nothing to change", all.bytes);
        assertEquals("a jam is no camera", 1, add(server("1", 4, 1000, 100), camera(1000, "red")).added.size());
    }

    @Test public void replacesItsOwnFromBefore() {
        byte[] jam = server("7", 4, 1000, 800);
        byte[] once = add(jam, camera(500, "red"), camera(3000, "speed")).bytes;
        CameraEvents.Result again = add(once, camera(500, "red"), camera(3000, "speed"));
        assertArrayEquals(once, again.bytes);
        assertEquals(3, again.events);
        assertArrayEquals("none is left when there are none any more", jam, add(once).bytes);
        assertEquals(1, add(once).events);
    }

    @Test public void nothingIsAddedWithoutCameras() {
        CameraEvents.Result r = add(new byte[0]);
        assertNull(r.bytes);
        assertTrue(r.added.isEmpty());
    }

    @Test public void knowsItsOwn() {
        byte[] jam = server("7", 4, 1000, 800);
        assertFalse(CameraEvents.any(jam));
        assertFalse(CameraEvents.any(new byte[0]));
        assertTrue(CameraEvents.any(add(jam, camera(500, "belt")).bytes));
    }

    @Test public void placesEventsWithinTheRoute() {
        for (double north : new double[] {0, 4999, 5005}) {
            CameraEvents.Result r = add(new byte[0], camera(north, "red"));
            assertEquals(1, r.events);
        }
    }

    @Test public void idsAreOursAndDiffer() {
        Map<Long, String> ids = new HashMap<>();
        for (int i = 0; i < 5000; i++) {
            long id = CameraEvents.id("speed:" + i + ",12150749,180", 1);
            assertTrue(CameraEvents.ours(id));
            assertTrue(id > 0);
            assertNull(ids.put(id, ""));
        }
        assertNotEquals(CameraEvents.id("a", 1), CameraEvents.id("a", 2));
        for (long id : new long[] {0, -1, 4665464552010697314L, Long.parseUnsignedLong("15561224107391500432")}) assertFalse(CameraEvents.ours(id));
    }

    @Test public void refusesWhatItCannotRead() {
        byte[] good = join(server("1", 4, 1000, 800), field(7, 3));
        for (int cut = 1; cut < good.length; cut++) {
            byte[] bad = Arrays.copyOf(good, cut);
            if (cut == good.length - 2) continue;  // just the event, complete
            assertThrows(IllegalArgumentException.class, () -> add(bad, camera(500, "red")));
        }
        assertThrows(IllegalArgumentException.class, () -> add(new byte[] {0x0b}, camera(500, "red")));
    }
}
