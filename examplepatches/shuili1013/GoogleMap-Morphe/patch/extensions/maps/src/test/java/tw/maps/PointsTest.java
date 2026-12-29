package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import tw.maps.Points.Point;
import tw.maps.SpeedCameraData.Camera;

/** Robolectric only for its org.json. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class PointsTest {
    static byte[] bundled() throws IOException {
        return Files.readAllBytes(Paths.get("../../patches/src/main/resources/tw_points/official.points"));
    }

    static byte[] packed(String text) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(out)) { gz.write(text.getBytes(StandardCharsets.UTF_8)); }
        return out.toByteArray();
    }

    static JSONObject json() throws Exception {
        return new JSONObject(new String(Points.bytes(new GZIPInputStream(new ByteArrayInputStream(bundled())), 24_000_000), StandardCharsets.UTF_8));
    }

    private static Points read(JSONObject o) throws Exception { return Points.read(packed(o.toString()), "test"); }

    static byte[] reported() throws IOException {
        return Files.readAllBytes(Paths.get("../../patches/src/main/resources/tw_points/community.points"));
    }

    @Test public void theLayersAreTwoFiles() throws Exception {
        Points official = Points.read(bundled(), "test"), community = Points.read(reported(), "test", Points.COMMUNITY, 0);
        assertThrows(IOException.class, () -> Points.read(reported(), "test"));
        assertThrows(IOException.class, () -> Points.read(bundled(), "test", Points.COMMUNITY, 0));
        Camera first = find(community, "c-5ay2jesv").cameras.get(0);
        assertTrue(first.reported && !first.national && !first.county && !first.local);
        assertEquals(40, first.limit);
        assertTrue(first.watches(180) && !first.watches(0));

        Points both = official.with(community);
        assertEquals(official.points.size() + community.points.size(), both.points.size());
        assertEquals(official.hash + official.made, both.hash + both.made);
        assertTrue("goes with the speed cameras", both.cameras.cameras.contains(first));
        assertSame(official, official.with(null));

        // None is no error, nor is one that cannot be read beside one that can.
        String none = "{\"format\":\"tw-enforcement-points\",\"version\":1,\"layer\":\"community\",\"points\":[";
        assertEquals(0, Points.read(packed(none + "]}"), "test", Points.COMMUNITY, 0).points.size());
        assertThrows(IOException.class, () -> Points.read(packed(none + "{}]}"), "test", Points.COMMUNITY, 0));
    }

    @Test public void theLimitOfTheSlowLane() throws Exception {
        Points points = Points.read(bundled(), "test");
        for (Camera c : find(points, "tw-24s6r8zf").cameras) assertEquals("60 40", c.limit + " " + c.slow);
        for (Camera c : find(points, "tw-65jm7gp5").cameras) assertEquals("40 0 true", c.limit + " " + c.slow + " " + c.reported);
        for (Camera c : find(points, "tw-cwyrk2r3").cameras) assertEquals("50 0 true 135", c.limit + " " + c.slow + " " + c.reported + " " + c.heading);
        for (Camera c : find(points, "tw-0dgvrbax").cameras) assertEquals(270, c.heading);
        int slow = 0;
        for (Point p : points.points) slow += p.cameras.get(0).slow > 0 ? 1 : 0;
        assertEquals(22, slow);
        JSONObject o = json();
        JSONObject p = announced(o, "speed").put("limit", 50).put("limit_slow", 60);
        assertEquals("never above the other", 0, find(read(o), p.getString("id")).cameras.get(0).slow);
    }

    private static JSONObject announced(JSONObject o, String kind) throws Exception {
        JSONArray all = o.getJSONArray("points");
        for (int i = 0; i < all.length(); i++) {
            if (all.getJSONObject(i).getString("kind").equals(kind) && all.getJSONObject(i).getString("status").equals("official")
                    && (!kind.equals("zone") || all.getJSONObject(i).getJSONObject("zone").has("known") && all.getJSONObject(i).getJSONObject("dir").getString("way").equals("one"))) return all.getJSONObject(i);
        }
        throw new AssertionError(kind);
    }

    private static Point find(Points of, String id) {
        for (Point p : of.points) for (Camera c : p.cameras) if (c.id.equals(id) || c.id.startsWith(id + "/")) return p;
        return null;
    }

    /**
     * Every place the lists had is in the file: near, of the same list, and warning the same drivers. Except those that
     * by a newer announcement are elsewhere, or out of use, which must be there by their address.
     */
    @Test public void nothingInTheListsIsLost() throws Exception {
        Points points = Points.read(bundled(), "test");
        int missing = 0;
        for (Camera was : SpeedCameraData.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.directions()).cameras) missing += in(points.cameras, was) || changed(SpeedCameraDataTest.bundled(), was) ? 0 : 1;
        for (Camera was : SpeedCameraData.parse(SpeedCameraDataTest.bundledTech()).cameras) missing += in(points.tech, was) || changed(SpeedCameraDataTest.bundledTech(), was) ? 0 : 1;
        assertEquals(0, missing);
        assertTrue("" + points.zones.zones.size(), points.zones.zones.size() + points.later.size() >= SpeedZones.parse(SpeedCameraDataTest.bundled(), SpeedCameraDataTest.bundledTech()).zones.size());
        Set<String> ids = new HashSet<>();
        for (SpeedCameraData list : new SpeedCameraData[] {points.cameras, points.tech}) for (Camera c : list.cameras) assertTrue(c.id, ids.add(c.id));
        assertTrue(points.made.compareTo("2026-12-26") > 0);
        assertEquals(points.made, Points.made(bundled()));
        assertTrue(points.listAt > 0);
    }

    private JSONArray all;

    /** Whether the row [was] is from is of a point that says it was corrected or is not in use. */
    private boolean changed(byte[] csv, Camera was) throws Exception {
        if (all == null) all = json().getJSONArray("points");
        List<String[]> rows = SpeedCameraData.csv(SpeedCameraData.decode(csv));
        List<String> names = Arrays.asList(rows.get(0));
        int lng = names.indexOf("Longitude"), lat = names.indexOf("Latitude"), address = names.indexOf("Address");
        for (String[] row : rows.subList(1, rows.size())) {
            if (row.length <= address || !row[lat].matches("[\\d.]+") || Math.abs(Double.parseDouble(row[lat]) - was.lat) > 1e-9
                    || Math.abs(Double.parseDouble(row[lng]) - was.lng) > 1e-9) continue;
            for (int i = 0; i < all.length(); i++) {
                JSONObject p = all.getJSONObject(i);
                if ((p.has("corrected") || p.has("active")) && p.getString("address").endsWith(row[address].trim())) return true;
            }
        }
        System.out.println("missing " + was.id + " " + was.lat + "," + was.lng + " " + was.kinds + " " + was.limit);
        return false;
    }

    @Test public void onesNotInUseWaitForTheirDay() throws Exception {
        JSONObject o = json(), p = announced(o, "speed"), z = announced(o, "zone");
        String id = p.getString("id"), zone = z.getString("id");
        p.put("active", new JSONObject("{\"from\":\"2030-04-01\"}"));
        z.put("active", new JSONObject("{\"suspended\":true}"));
        byte[] file = packed(o.toString());
        long day = java.time.Instant.parse("2030-03-31T16:00:00Z").toEpochMilli();
        Points before = Points.read(file, "test", day - 1), on = Points.read(file, "test", day);
        assertEquals(null, find(before, id));
        assertNotNull(find(on, id));
        assertEquals(null, find(on, zone));
        assertSame(before, before.on(day - 1));
        assertNotNull(find(before.on(day), id));
        assertEquals(on.points.size(), before.on(day).points.size());
        for (SpeedZone each : on.zones.zones) assertFalse(each.id.equals(zone));
        // Its row in a newer national list does not bring it back.
        String more = SpeedCameraDataTest.PINGTUNG.replace("120.48206,22.61914", "121.0,24.0");
        Points list = NationalList.on(before, (new String(LIST, StandardCharsets.UTF_8).trim() + "\r\n" + more).getBytes(StandardCharsets.UTF_8));
        assertNotNull(at(list, 24.0, 121.0));
        assertEquals(null, at(list, p.getDouble("lat"), p.getDouble("lng")));
        assertNotNull(find(list.on(day), id));
        // What is not understood is announced: too early is better than not at all.
        p.put("active", new JSONObject("{\"from\":\"spring\"}"));
        assertNotNull(find(read(o), id));
    }

    /** Two points at one place are one alert, on the map and by the spare tones. */
    @Test public void twoPointsAtOnePlaceWarnOnce() throws Exception {
        Points points = Points.read(bundled(), "test");
        int pairs = 0;
        for (Point a : points.points) {
            if (a.zone != null) continue;
            Camera first = a.cameras.get(0);
            for (Point b : points.points) {
                Camera other = b.cameras.get(0);
                if (a == b || b.zone != null || first.id.compareTo(other.id) >= 0 || Math.abs(first.lat - other.lat) > 1e-3
                        || SpeedZones.metres(new double[] {first.lat, first.lng}, new double[] {other.lat, other.lng}) > 18) continue;
                int heading = first.heading >= 0 ? first.heading : Math.max(0, other.heading);
                if (!first.watches(heading) || !other.watches(heading)) continue;
                pairs++;
                List<Camera> speed = new ArrayList<>(), tech = new ArrayList<>();
                for (Point p : new Point[] {a, b}) for (Camera c : p.cameras) (c.local ? tech : speed).add(c);
                double north = Math.cos(Math.toRadians(heading)) / 110_750,
                        east = Math.sin(Math.toRadians(heading)) / (111_320 * Math.cos(Math.toRadians(first.lat)));
                int[] line = new int[4];
                for (int i = 0; i < 2; i++) {
                    int m = i == 0 ? -900 : 900;
                    line[2 * i] = (int) Math.round(RouteCameras.x(first.lng + m * east));
                    line[2 * i + 1] = (int) Math.round(RouteCameras.y(first.lat + m * north));
                }
                RouteCameras path = new RouteCameras(line, 0, 0, 0);
                SpeedCameraData one = new SpeedCameraData(speed, speed.size(), 0), two = new SpeedCameraData(tech, tech.size(), 0);
                List<CameraPlace> places = CameraPlace.of(path.passes(one), path.passes(two));
                int sounds = 0;
                SpeedCameraAlerter alerter = new SpeedCameraAlerter();
                for (int m = -900; m < 900; m += 10) {
                    SpeedCameraAlerter.Sound s = alerter.at(one, two, first.lat + m * north, first.lng + m * east, 10, heading, 1_000_000 + (m + 900) * 100);
                    if (s == SpeedCameraAlerter.Sound.AHEAD || s == SpeedCameraAlerter.Sound.ENFORCEMENT) sounds++;
                }
                String who = "pair " + first.id + " " + other.id + " " + sounds + " sound, " + places.size() + " place: " + places.get(0).title(true);
                System.out.println(who);
                assertEquals(who, 1, places.size());
                assertEquals(who, 1, sounds);
                Set<String> kinds = new HashSet<>(), shown = new HashSet<>();
                for (Point p : new Point[] {a, b}) for (Camera c : p.cameras) kinds.addAll(c.kinds);
                for (Camera c : places.get(0).cameras) shown.addAll(c.kinds);
                assertEquals(who, kinds, shown);
            }
        }
        assertTrue("" + pairs, pairs > 15);
    }

    /** In every direction, by whichever of those there. */
    private static boolean in(SpeedCameraData list, Camera was) {
        for (int heading = 0; heading < 360; heading += 5) if (was.watches(heading) && !in(list, was, heading)) return false;
        return true;
    }

    private static boolean in(SpeedCameraData list, Camera was, int heading) {
        for (Camera c : list.cameras) {
            if (SpeedZones.metres(new double[] {c.lat, c.lng}, new double[] {was.lat, was.lng}) > 30) continue;
            if (c.watches(heading) && c.type == was.type && c.kinds.containsAll(was.kinds) && (was.limit == 0 || was.limit == c.limit)) return true;
        }
        return false;
    }

    @Test public void unconfirmedOnesAreNotAnnounced() throws Exception {
        for (String status : new String[] {"pending", "rejected", "something new"}) {
            JSONObject o = json(), p = announced(o, "speed");
            assertNotNull(find(read(o), p.getString("id")));
            p.put("status", status);
            assertEquals(status, null, find(read(o), p.getString("id")));
        }
        for (String status : new String[] {"confirmed", "maybe_removed"}) {
            JSONObject o = json(), p = announced(o, "zone");
            p.put("status", status);
            assertNotNull(status, find(read(o), p.getString("id")).zone);
        }
        JSONArray all = json().getJSONArray("points");
        Points points = Points.read(bundled(), "test");
        int pending = 0, later = 0;
        for (int i = 0; i < all.length(); i++) {
            if (!all.getJSONObject(i).getString("status").equals("pending")) {
                if (all.getJSONObject(i).has("active")) later++;
                continue;
            }
            pending++;
            assertEquals(null, find(points, all.getJSONObject(i).getString("id")));
        }
        assertEquals(all.length() - pending, points.points.size() + points.later.size());
        assertTrue(later >= points.later.size());
    }

    @Test public void whatIsNotKnownIsPassedOver() throws Exception {
        JSONObject o = json();
        int all = read(o).points.size();
        o.put("minor", 9).put("added", new JSONObject("{\"a\":[1]}"));
        JSONObject p = announced(o, "enforcement");
        p.put("photos", new JSONArray("[1]")).getJSONArray("items").put("noise");
        o.getJSONArray("points").put(new JSONObject("{\"id\":\"tw-new\",\"kind\":\"hologram\",\"lat\":25,\"lng\":121.5}"));
        o.getJSONArray("points").put(new JSONObject("{\"id\":\"tw-half\",\"kind\":\"speed\"}")).put("not a point");
        Points read = read(o);
        assertEquals(all, read.points.size());
        assertFalse(find(read, p.getString("id")).cameras.get(0).kinds.contains("noise"));
    }

    @Test public void whatIsNotTheFileIsRefused() throws Exception {
        byte[] good = bundled();
        byte[] damaged = good.clone();
        damaged[good.length / 2] ^= 0x55;
        StringBuilder deep = new StringBuilder();
        for (int i = 0; i < 200_000; i++) deep.append('[');
        byte[][] bad = {
                new byte[0], "<html>".getBytes(StandardCharsets.UTF_8), Arrays.copyOf(good, good.length / 2), Arrays.copyOf(good, good.length - 1),
                damaged, new byte[5_000_000], packed("{}"), packed("null"), packed(deep.toString()), packed(new String(new char[30_000_000])),
                packed(json().put("version", 2).toString()), packed(json().put("format", "x").toString()),
                packed(json().put("points", new JSONArray()).toString()),
        };
        for (int i = 0; i < bad.length; i++) {
            byte[] file = bad[i];
            assertThrows("" + i, IOException.class, () -> Points.read(file, "test"));
        }
    }

    // ---- a national list that is newer ---------------------------------------------------

    private static final byte[] LIST;
    static {
        try { LIST = SpeedCameraDataTest.bundled(); } catch (Exception e) { throw new AssertionError(e); }
    }

    private static Points on(String was, String is) throws Exception {
        String list = new String(LIST, StandardCharsets.UTF_8);
        assertTrue(was, list.contains(was));
        return NationalList.on(Points.read(bundled(), "test"), list.replace(was, is).getBytes(StandardCharsets.UTF_8));
    }

    private static Camera at(Points of, double lat, double lng) {
        for (Camera c : of.cameras.cameras) if (Math.abs(c.lat - lat) < 1e-5 && Math.abs(c.lng - lng) < 1e-5) return c;
        return null;
    }

    @Test public void theSameListChangesNothing() throws Exception {
        Points base = Points.read(bundled(), "test");
        assertSame(base, NationalList.on(base, LIST));
    }

    @Test public void aRowThatDiffersChangesThatPointAlone() throws Exception {
        String kinmen = SpeedCameraDataTest.KINMEN.trim();
        Points base = Points.read(bundled(), "test"), slower = on(kinmen, kinmen.replaceAll("60$", "50")), gone = on(kinmen + "\r\n", ""),
                more = on(kinmen, kinmen + "\r\n" + kinmen.replace("118.43147,24.458809", "121.0,24.0"));
        Camera was = at(base, 24.458809, 118.43147), now = at(slower, 24.458809, 118.43147);
        assertEquals(60, was.limit);
        assertEquals(50, now.limit);
        assertEquals(was.id, now.id);
        assertEquals(base.cameras.cameras.size(), slower.cameras.cameras.size());
        assertEquals(null, at(gone, 24.458809, 118.43147));
        assertEquals(base.cameras.cameras.size() - 1, gone.cameras.cameras.size());
        assertEquals(base.tech.cameras.size(), gone.tech.cameras.size());
        assertNotNull(at(more, 24.0, 121.0));
        assertEquals(base.cameras.cameras.size() + 1, more.cameras.cameras.size());
        for (Points p : new Points[] {slower, gone, more}) assertEquals(base.zones.zones.size(), p.zones.zones.size());
    }
}
