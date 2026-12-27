package tw.maps;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ZoneRouteLineTest {
    private static final int TEAL = 0xFF007982;

    /** One part of usual traffic from 0 on. */
    private static final int[] PLAIN = {0};

    private static String cut(int[] starts, boolean[] normal, double[]... zones) {
        List<ZoneRouteLine.Change> out = ZoneRouteLine.cut(starts, normal, zones);
        for (int i = 1; i < out.size(); i++) assertTrue(out.toString(), out.get(i).at > out.get(i - 1).at);
        return out.toString();
    }

    private static String plain(double[]... zones) { return cut(PLAIN, new boolean[] {true}, zones); }

    private static double[] zone(double from, double to) { return new double[] {from, to}; }

    @Test public void zoneInside() {
        assertEquals("[0:0, 1000:0z, 3801:0]", plain(zone(999.6, 3800.7)));
    }

    @Test public void slowTrafficKeepsItsColour() {
        // Usual, jam from 2000, usual from 2500, slow from 6000, usual from 6100.
        int[] starts = {0, 2000, 2500, 6000, 6100};
        boolean[] normal = {true, false, true, false, true};
        assertEquals("[0:0, 1000:0z, 2000:1, 2500:2z, 5000:2, 6000:3, 6100:4]", cut(starts, normal, zone(1000, 5000)));
        // Begins and ends in the jam: nothing of it shows there.
        assertEquals("[0:0, 2000:1, 2500:2, 6000:3, 6100:4]", cut(starts, normal, zone(2100, 2400)));
        assertEquals("[0:0, 2000:1, 2500:2z, 3000:2, 6000:3, 6100:4]", cut(starts, normal, zone(2100, 3000)));
        // At the very places where the traffic changes.
        assertEquals("[0:0, 2000:1, 2500:2z, 6000:3, 6100:4]", cut(starts, normal, zone(2000, 6000)));
    }

    @Test public void slowTrafficFromTheStart() {
        assertEquals("[0:0, 300:1z, 900:1]", cut(new int[] {0, 300}, new boolean[] {false, true}, zone(0, 900)));
    }

    @Test public void routeBeginsInTheZone() {
        assertEquals("[0:0z, 700:0]", plain(zone(0, 700)));
        assertEquals("[0:0z, 700:0]", plain(zone(-2500, 700)));
    }

    @Test public void zoneGoesOnAfterTheRoute() {
        // Maps drops what begins beyond the last point.
        assertEquals("[0:0, 700:0z, 99000:0]", plain(zone(700, 99000)));
        assertEquals("[0:0z, 99000:0]", plain(zone(-5, 99000)));
    }

    @Test public void twoZones() {
        assertEquals("[0:0, 1000:0z, 2000:0, 3000:0z, 4000:0]", plain(zone(1000, 2000), zone(3000, 4000)));
        // One right after the other is one stretch.
        assertEquals("[0:0, 1000:0z, 4000:0]", plain(zone(1000, 2000), zone(2000, 4000)));
    }

    @Test public void zoneElsewhere() {
        assertEquals("[0:0]", plain(zone(-900, -100)));
        assertEquals("[0:0]", plain(zone(-900, 0.3)));
        assertEquals("[0:0]", plain(zone(500.1, 500.3)));
        assertEquals("[0:0]", plain());
    }

    @Test public void partOfTheRouteIsFound() {
        int[] whole = {1, 1, 2, 2, 3, 3, 4, 4, 5, 5};
        assertEquals(0, ZoneRouteLine.stretch(whole, whole.clone()));
        assertEquals(2, ZoneRouteLine.stretch(whole, new int[] {3, 3, 4, 4, 5, 5}));
        assertEquals(-1, ZoneRouteLine.stretch(whole, new int[] {3, 3, 4, 5}));
        assertEquals(-1, ZoneRouteLine.stretch(whole, new int[] {4, 4, 5, 5, 6, 6}));
        assertEquals(-1, ZoneRouteLine.stretch(whole, new int[] {3, 3}));
        // Not from the middle of a point.
        assertEquals(-1, ZoneRouteLine.stretch(new int[] {1, 2, 3, 4, 5, 6}, new int[] {2, 3, 4, 5}));
    }

    @Test public void strokesInOurColour() {
        // A rim, the line, and an end colour for each.
        int rim = 0xFF174EA6, line = 0xFF4285F4;
        int[] ours = ZoneRouteLine.colours(new int[] {rim, rim, line, line}, new float[] {14, 10}, TEAL);
        assertEquals(TEAL, ours[2]);
        assertEquals(TEAL, ours[3]);
        double before = ZoneRouteLine.light(rim) / ZoneRouteLine.light(line), after = ZoneRouteLine.light(ours[0]) / ZoneRouteLine.light(TEAL);
        assertEquals(before, after, 0.02);
        assertEquals(0xFF, ours[0] >>> 24);
    }

    @Test public void greysAndWhatShowsThroughStay() {
        int white = 0xFFFFFFFF, shadow = 0x33000000, line = 0x804285F4;
        int[] ours = ZoneRouteLine.colours(new int[] {shadow, shadow, white, white, line, line, 0x00FF0000, 0}, new float[] {20, 14, 10, 0}, TEAL);
        assertArrayEquals(new int[] {shadow, shadow, white, white, 0x80007982, 0x80007982, 0x00FF0000, 0}, ours);
        assertNull(ZoneRouteLine.colours(new int[] {white, shadow}, new float[] {5}, TEAL));
        assertNull(ZoneRouteLine.colours(new int[0], new float[0], TEAL));
    }

    @Test public void lighterRimStaysAColour() {
        int[] ours = ZoneRouteLine.colours(new int[] {0xFFD2E3FC, 0xFFD2E3FC, 0xFF1967D2, 0xFF1967D2}, new float[] {14, 10}, TEAL);
        assertTrue(ZoneRouteLine.light(ours[0]) > ZoneRouteLine.light(TEAL));
        assertEquals(TEAL, ours[2]);
    }

    // Maps' classes have no package, so they can only be reached by name from here.
    private static Class<?> maps(String name) throws Exception { return Class.forName(name); }

    private static Object stroke(int colour, float width) throws Exception {
        return maps("blgv").getConstructor(int.class, float.class, int[].class).newInstance(colour, width, new int[] {3});
    }

    private static Object zoom(int order, Object... strokes) throws Exception {
        Object from = maps("blfq").getConstructor().newInstance(), array = Array.newInstance(maps("blgv"), strokes.length);
        for (int i = 0; i < strokes.length; i++) Array.set(array, i, strokes[i]);
        from.getClass().getField("k").set(from, array);
        from.getClass().getField("v").set(from, order);
        return maps("blfr").getConstructor(maps("blfq")).newInstance(from);
    }

    private static Object table(String kind, Object... zooms) throws Exception {
        Object table = maps("blfv").getConstructor().newInstance(), array = Array.newInstance(maps("blfr"), zooms.length);
        for (int i = 0; i < zooms.length; i++) Array.set(array, i, zooms[i]);
        Object style = maps("blgw").getConstructors()[0].newInstance(42L, array, new byte[] {5, 15}, null, true);
        table.getClass().getField("only").set(table, style);
        ZoneRouteLine.table(maps("blfw").getField(kind).get(null), table);
        return table;
    }

    private static Object look(Object table, int number) throws Exception {
        return maps("blfv").getMethod("e", int.class, CharSequence.class, Runnable.class).invoke(table, number, "", null);
    }

    private static Object of(Object object, String field) throws Exception { return object.getClass().getField(field).get(object); }

    @Test public void tableGivesMapsStyleInOurColour() throws Exception {
        int day = NativeCameraIcons.colour(CameraPlace.Kind.ZONE, false), night = NativeCameraIcons.colour(CameraPlace.Kind.ZONE, true);
        for (String kind : new String[] {"DAY", "NIGHT", "SATELLITE"}) {
            Object table = table(kind, zoom(3, stroke(0xFF174EA6, 6), stroke(0xFF4285F4, 4)), zoom(3, stroke(0xFF174EA6, 14), stroke(0xFF4285F4, 10)));
            Object own = look(table, 7), ours = look(table, ZoneRouteLine.OURS + 7);
            assertNotSame(own, ours);
            assertSame(ours, look(table, ZoneRouteLine.OURS + 7));
            assertSame(ours, maps("blfv").getMethod("b", int.class).invoke(table, ZoneRouteLine.OURS + 7));
            assertEquals(42L, of(ours, "b"));
            assertEquals((byte) 15, ours.getClass().getMethod("zoom", int.class).invoke(ours, 1));
            Object wide = Array.get(of(ours, "c"), 1), line = Array.get(of(wide, "o"), 1);
            assertEquals(3, of(wide, "E"));
            assertEquals(kind.equals("DAY") ? day : night, of(line, "b"));
            assertEquals(10f, of(line, "d"));
            assertArrayEquals(new int[] {3}, (int[]) of(line, "e"));
            // Maps' own is as it was.
            assertEquals(0xFF4285F4, of(Array.get(of(Array.get(of(own, "c"), 1), "o"), 1), "b"));
        }
    }

    @Test public void styleWithoutAColourStaysMaps() throws Exception {
        Object table = table("DAY", zoom(3, stroke(0xFF888888, 6)));
        assertSame(look(table, 7), look(table, ZoneRouteLine.OURS + 7));
        assertSame(look(table, 7), look(table, ZoneRouteLine.OURS + 7));
        assertNull(look(table, ZoneRouteLine.OURS + 8));
    }

    private static int[] points(RouteCameras path, int from) {
        int[] out = new int[2 * (path.points() - from)];
        for (int i = from; i < path.points(); i++) {
            out[2 * (i - from)] = path.x[i];
            out[2 * (i - from) + 1] = path.y[i];
        }
        return out;
    }

    private static Object line(int[] points) throws Exception { return maps("bkbe").getConstructor(int[].class).newInstance((Object) points); }

    private static Object number(int number) throws Exception { return maps("blor").getMethod("c", int.class).invoke(null, number); }

    private static int numberOf(Object style) throws Exception { return (int) of(of(style, "a"), "c"); }

    /** Usual from 0, slow from [slow] for 500 m; the driven part is number 5. As "metres number" of what comes out. */
    private static List<String> drawn(Object line, boolean current, boolean chosen, int slow) throws Exception {
        return drawn(maker(), line, current, chosen, slow);
    }

    /** On a map drawn in Java, with a table that has our hooks. */
    private static Object maker() throws Exception {
        Object maker = maps("ahwb").getConstructor().newInstance(), tables = of(maker, "tables");
        tables.getClass().getField("d").set(tables, table("DAY", zoom(3, stroke(0xFF174EA6, 6), stroke(0xFF4285F4, 4))));
        return maker;
    }

    private static List<String> drawn(Object maker, Object line, boolean current, boolean chosen, int slow) throws Exception {
        java.lang.reflect.Constructor<?> change = maps("ahvl").getConstructor(Object.class, Object.class, int.class, int.class);
        List<Object> changes = Arrays.asList(change.newInstance(number(11), number(5), 0, 0), change.newInstance(number(12), number(5), slow, 0),
                change.newInstance(number(11), number(5), slow + 500, 0));
        Object part = maps("ahvt").getConstructors()[0].newInstance(line, current);
        List<String> out = new ArrayList<>();
        for (Object c : (List<?>) maker.getClass().getMethod("changed", maps("ahvt"), boolean.class, List.class).invoke(maker, part, chosen, changes)) {
            assertEquals(5, numberOf(of(c, "b")));
            if (of(c, "a").getClass().getName().equals("blos")) {
                out.add(of(c, "c") + " in full");
                continue;
            }
            int number = numberOf(of(c, "a"));
            out.add(of(c, "c") + " " + (number >= ZoneRouteLine.OURS ? "ours " + (number - ZoneRouteLine.OURS) : number));
        }
        return out;
    }

    /** Routes of the test before stay known until they are collected as garbage. */
    @org.junit.Before public void forgetRoutes() throws Exception {
        java.lang.reflect.Field known = ZoneRouteLine.class.getDeclaredField("known");
        known.setAccessible(true);
        ((List<?>) known.get(null)).clear();
    }

    @Test public void onlyTheChosenRouteIsColoured() throws Exception {
        RouteZonesTest.Drive drive = new RouteZonesTest.Drive(RouteZonesTest.T7_5).to(RouteZonesTest.T7_8, 2800).go(-600, -600);
        RouteZones zones = drive.zones();
        assertEquals(1, zones.matches.size());
        int end = (int) Math.round(zones.matches.get(0).to);
        Object route = line(points(zones.path, 0));
        List<String> maps = Arrays.asList("0 11", "1000 12", "1500 11");
        try {
            ManagerSettings.values = Collections.singletonMap(ManagerSettings.SPEED_CAMERAS, "true");
            assertEquals(maps, drawn(line(points(zones.path, 0)), true, true, 1000));
            ZoneRouteLine.route(route, zones);
            List<String> coloured = Arrays.asList("0 ours 11", "1000 12", "1500 ours 11", end + " 11");
            // Maps draws a copy of the route's line.
            assertEquals(coloured, drawn(line(points(zones.path, 0)), true, true, 1000));
            assertEquals(maps, drawn(line(points(zones.path, 0)), true, false, 1000));
            assertEquals(maps, drawn(line(points(zones.path, 0)), false, true, 1000));
            // After a stop, the line begins further on.
            int past = (int) Math.round(zones.matches.get(0).to - zones.path.metres[3]);
            assertEquals(Arrays.asList("0 ours 11", "1000 12", "1500 ours 11", past + " 11"), drawn(line(points(zones.path, 3)), true, true, 1000));
            // Another line altogether.
            int[] other = points(zones.path, 0);
            other[4]++;
            assertEquals(maps, drawn(line(other), true, true, 1000));

            ManagerSettings.values = Collections.singletonMap(ManagerSettings.SPEED_CAMERAS, "false");
            assertEquals(maps, drawn(line(points(zones.path, 0)), true, true, 1000));
        } finally {
            ManagerSettings.values = null;
        }
    }

    @Test public void otherRendererGetsMapsNumbers() throws Exception {
        java.lang.reflect.Method general = maps("ahwb").getMethod("general", maps("blor"));
        assertEquals(11, numberOf(general.invoke(null, number(ZoneRouteLine.OURS + 11))));
        Object own = number(11);
        assertSame(own, general.invoke(null, own));
    }

    private interface Change { void to(Object maker, Object map, Object tables) throws Exception; }

    /** Our numbers nowhere but on a map whose table is shown to answer to them, for any other would leave a gap. */
    @Test public void noNumbersWhereTheyMayNotBeFound() throws Exception {
        RouteZones zones = new RouteZonesTest.Drive(RouteZonesTest.T7_5).to(RouteZonesTest.T7_8, 2800).go(-600, -600).zones();
        Object route = line(points(zones.path, 0));
        List<String> maps = Arrays.asList("0 11", "1000 12", "1500 11");
        java.util.Map<String, Change> cases = new java.util.LinkedHashMap<>();
        cases.put("native renderer at hand", (maker, map, tables) -> of(map, "f").getClass().getField("yes").set(of(map, "f"), true));
        cases.put("styles of another map", (maker, map, tables) -> map.getClass().getField("c").set(map, tables.getClass().getConstructor().newInstance()));
        cases.put("no table yet", (maker, map, tables) -> tables.getClass().getField("d").set(tables, null));
        cases.put("table does not answer", (maker, map, tables) -> tables.getClass().getField("d").set(tables, new Unhooked()));
        cases.put("unknown renderer", (maker, map, tables) -> map.getClass().getField("b").set(map, new Object()));
        try {
            ManagerSettings.values = Collections.singletonMap(ManagerSettings.SPEED_CAMERAS, "true");
            ZoneRouteLine.route(route, zones);
            for (java.util.Map.Entry<String, Change> c : cases.entrySet()) {
                Object maker = maker();
                assertNull(ZoneRouteLine.reasonAgainst(maker, 11));
                assertEquals("0 ours 11", drawn(maker, route, true, true, 1000).get(0));
                c.getValue().to(maker, of(maker, "map"), of(maker, "tables"));
                assertEquals(c.getKey(), ZoneRouteLine.reasonAgainst(maker, 11));
                assertEquals(c.getKey(), maps, drawn(maker, route, true, true, 1000));
            }
            // The phone has the native renderer, the car has not: each goes by its own.
            Object phone = maker(), car = maker();
            goNative(phone, "NAVIGATION");
            assertEquals("native renderer", ZoneRouteLine.reasonAgainst(phone, 11));
            assertEquals("0 in full", drawn(phone, route, true, true, 1000).get(0));
            assertEquals("0 ours 11", drawn(car, route, true, true, 1000).get(0));
            // Made for something passed in: that line only.
            ZoneRouteLine.elsewhere();
            assertEquals(maps, drawn(car, route, true, true, 1000));
            assertEquals("0 ours 11", drawn(car, route, true, true, 1000).get(0));
        } finally {
            ManagerSettings.values = null;
        }
    }

    private static void goNative(Object maker, String kind) throws Exception {
        Object map = of(maker, "map");
        of(map, "b").getClass().getField("yes").set(of(map, "b"), true);
        Object screen = of(of(map, "f"), "screen");
        Class<?> kinds = maps("cipg");
        screen.getClass().getMethod("v", kinds).invoke(screen, kinds.getField(kind).get(null));
    }

    /** The native renderer gets all there is to draw, never a number of ours, and Maps' number for the part driven. */
    @Test public void nativeRendererGetsTheStyleInFull() throws Exception {
        RouteZones zones = new RouteZonesTest.Drive(RouteZonesTest.T7_5).to(RouteZonesTest.T7_8, 2800).go(-600, -600).zones();
        int end = (int) Math.round(zones.matches.get(0).to);
        Object route = line(points(zones.path, 0));
        try {
            ManagerSettings.values = Collections.singletonMap(ManagerSettings.SPEED_CAMERAS, "true");
            ZoneRouteLine.route(route, zones);
            for (boolean night : new boolean[] {false, true}) {
                Object maker = maker();
                goNative(maker, night ? "NAVIGATION_LOW_LIGHT" : "NAVIGATION");
                // Slow traffic stays Maps' own.
                assertEquals(Arrays.asList("0 in full", "1000 12", "1500 in full", end + " 11"), drawn(maker, route, true, true, 1000));

                Object change = maps("ahvl").getConstructor(Object.class, Object.class, int.class, int.class).newInstance(number(11), number(5), 0, 0);
                Object part = maps("ahvt").getConstructors()[0].newInstance(route, true);
                List<?> out = (List<?>) maker.getClass().getMethod("changed", maps("ahvt"), boolean.class, List.class)
                        .invoke(maker, part, true, Collections.singletonList(change));
                Object style = of(of(out.get(0), "a"), "a");
                List<?> zooms = (List<?>) of(style, "c");
                assertEquals(1, zooms.size());
                assertEquals(0, of(zooms.get(0), "c"));
                assertEquals(1 | 8, of(zooms.get(0), "b"));
                Object drawn = of(zooms.get(0), "f");
                assertEquals(180002, of(drawn, "g"));
                List<?> strokes = (List<?>) of(drawn, "c");
                assertEquals(2, strokes.size());
                assertEquals(18 * 8, of(strokes.get(0), "e"));
                assertEquals(14 * 8, of(strokes.get(1), "e"));
                assertEquals(1 | 8, of(strokes.get(1), "b"));
                assertEquals(NativeCameraIcons.colour(CameraPlace.Kind.ZONE, night), of(strokes.get(1), "c"));
                assertTrue(ZoneRouteLine.light((int) of(strokes.get(0), "c")) < ZoneRouteLine.light((int) of(strokes.get(1), "c")));

                assertEquals(Collections.singletonList(5), behind(style));
                // Another's dotted line, also together with ours: left as it is.
                Object other = maps("cilp").getConstructor().newInstance();
                assertEquals(Collections.emptyList(), behind(other));
                assertEquals(Collections.emptyList(), behind(style, other));
            }
            // What cannot be read of the map leaves Maps' line.
            Object maker = maker();
            goNative(maker, "NAVIGATION");
            of(maker, "map").getClass().getField("f").set(of(maker, "map"), new Object());
            assertEquals(Arrays.asList("0 11", "1000 12", "1500 11"), drawn(maker, route, true, true, 1000));
        } finally {
            ManagerSettings.values = null;
        }
        assertTrue(ZoneRouteLine.darkKind("NAVIGATION_EMBEDDED_AUTO_LOW_LIGHT"));
        assertTrue(ZoneRouteLine.darkKind("NAVIGATION_SATELLITE"));
        assertTrue(!ZoneRouteLine.darkKind("NAVIGATION_EMBEDDED_AUTO"));
    }

    /** The numbers of the styles of the part driven that come into a stretch of a line with these styles. */
    private static List<Integer> behind(Object... styles) throws Exception {
        Object into = maps("cnrb").getConstructor().newInstance();
        ZoneRouteLine.writes(maps("bkip").getConstructor(List.class).newInstance(Arrays.asList(styles)));
        ZoneRouteLine.written(into);
        List<Integer> out = new ArrayList<>();
        for (Object id : (List<?>) of(into, "behind")) out.add((int) of(id, "c"));
        return out;
    }

    /** A line keeps its number when the map gets another table: that must have something for it, coloured or not. */
    @Test public void anotherTableLaterLeavesNoGap() throws Exception {
        Object night = table("NIGHT", zoom(3, stroke(0xFF065A80, 18), stroke(0xFF01E8FF, 14)));
        assertNotSame(look(night, 11), look(night, ZoneRouteLine.OURS + 11));
        Object grey = table("DAY", zoom(3, stroke(0xFF888888, 6)));
        assertSame(look(grey, 11), look(grey, ZoneRouteLine.OURS + 11));
        // One we were never told the kind of, and one with a style we cannot read.
        Object untold = maps("blfv").getConstructor().newInstance();
        untold.getClass().getField("only").set(untold, look(night, 11));
        assertNotNull(look(untold, ZoneRouteLine.OURS + 11));
        Object broken = maps("blgw").getConstructors()[0].newInstance(42L, null, null, null, true);
        untold.getClass().getField("only").set(untold, broken);
        assertSame(broken, look(untold, ZoneRouteLine.OURS + 11));
    }

    /** As the native renderer, or a table we have no hook in: it knows Maps' numbers and gives the same nothing for all others. */
    public static final class Unhooked {
        public Object b(int number) { return number == 11 ? "Maps' style" : "nothing"; }
    }
}
