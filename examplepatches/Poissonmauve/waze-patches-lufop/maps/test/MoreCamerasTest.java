package org.ungoogled.ui;

import android.location.Location;
import android.os.SystemClock;

import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Radarbot, Lufop and the beeps, through the project's real code. Runs first, and leaves our sources off for its tests. */
final class MoreCamerasTest {
    private static final int F = 0, S = 1, ME = 4;

    private MoreCamerasTest() {
    }

    static void runAll() throws Exception {
        try {
            formats();
            download();
            merge();
            sound();
            drive("a Radarbot camera, over the limit", cam(52.5090, F, 50, -1), 20, true, true);
            drive("a Radarbot camera, within the limit", cam(52.5090, F, 80, -1), 20, true, false);
            drive("a slow zone, more than 24 seconds", cam(52.5090, F, 30, -1), 11, true, true);
            drive("one for the driver's direction", cam(52.5090, F, 50, 0), 20, true, true);
            drive("one for the other direction", cam(52.5090, F, 50, 180), 20, false, false);
            drive("one for both directions", cam(52.5090, F, 50, 360 + 180), 20, true, true);
            drive("one across the road", cam(52.5090, F, 50, 90), 20, false, false);
            drive("a red light", cam(52.5090, S, 50, -1), 20, true, true);
            drive("a mobile zone", cam(52.5090, ME, 50, -1), 20, true, true);
            OverLimit.road(50, true);
            drive("no limit of its own: the road's", cam(52.5090, F, 0, -1), 20, true, true);
            OverLimit.road(31, false);
            drive("the road's limit in miles", cam(52.5090, F, 0, -1), 20, true, true);
            OverLimit.road(0, true);
            drive("no limit known", cam(52.5090, F, 0, -1), 20, true, false);
        } finally {
            rows(Collections.<int[]>emptyList(), Collections.<int[]>emptyList());
            MoreCameras.radarbotOn = false;
        }
        System.out.println("  PASS: MoreCamerasTest");
    }

    private static int[] cam(double lat, int type, int limit, int way) {
        return new int[] {(int) Math.round(lat * 1e6), 13_400_000, limit, type, way};
    }

    private static void rows(List<int[]> radarbot, List<int[]> lufop) {
        MoreCameras.loaded = true;
        MoreCameras.radarbotOn = true;
        MoreCameras.RADARBOT_ROWS.clear();
        if (!radarbot.isEmpty()) MoreCameras.RADARBOT_ROWS.put("de", radarbot);
        MoreCameras.lufopRows = lufop;
        MoreCameras.generation++;
    }

    private static final String LIST = "DE;1;24/12/2026;6;x\n"
            + "1;52.5;13.4;F;50;A1;0;1;90;\n" // east to... 90 from the east is north
            + "2;52.6;13.4;S;;A1;0;0;0;\n"
            + "3;52.7;13.4;SC;120;A1;0;2;0;\n"
            + "4;52.8;13.4;TT;;A1;0;1;0;\n"
            + "5;52.9;13.4;ME;70;A1;0;1;180;\n"
            + "6;53.0;13.4;XX;70;A1;0;1;270;\nbroken\n";

    private static void formats() throws Exception {
        List<int[]> r = MoreCameras.readRadarbot(LIST, "de");
        TestHarness.assertEquals(5, r.size(), "all but the truck toll and the broken line");
        TestHarness.assertEquals("[52500000, 13400000, 50, 0, 0]", Arrays.toString(r.get(0)), "fixed, northwards");
        TestHarness.assertEquals(-1, r.get(1)[4], "all directions");
        TestHarness.assertEquals(360 + 90, r.get(2)[4], "both ways, east-west");
        TestHarness.assertEquals(270, r.get(3)[4], "westwards");
        TestHarness.assertEquals(180, r.get(4)[4], "southwards");
        TestHarness.assertNull(MoreCameras.readRadarbot(LIST, "fr"), "another country's list");
        TestHarness.assertNull(MoreCameras.readRadarbot("<html>", "de"), "not a list");
        TestHarness.assertEquals(80, MoreCameras.readRadarbot(LIST.replace("DE;", "GB;"), "gb").get(0)[2], "miles");
        TestHarness.assertTrue(MoreCameras.countriesAt(46.52, 6.63).contains("ch"), "Lausanne is in Switzerland");
        TestHarness.assertTrue(MoreCameras.countriesAt(48.85, 2.35).contains("fr"), "Paris is in France");

        ByteArrayOutputStream zip = new ByteArrayOutputStream();
        try (ZipOutputStream z = new ZipOutputStream(zip)) {
            for (String n : new String[] {"FRFixeFR50.asc", "FRFeuRouge.asc", "DETronconDE100.asc", "FRPoidLourd80.asc", "lisez.txt"}) {
                z.putNextEntry(new ZipEntry("x/" + n));
                z.write("2.35, 48.85, \"Radar été\"\n\nx,y\n".getBytes(StandardCharsets.ISO_8859_1));
                z.closeEntry();
            }
        }
        TreeMap<String, Integer> countries = new TreeMap<>();
        r = MoreCameras.readLufop(new ByteArrayInputStream(zip.toByteArray()), countries, new long[1]);
        TestHarness.assertEquals("{DE=1, FR=2}", countries.toString(), "Lufop's countries, no trucks");
        TestHarness.assertEquals("[48850000, 2350000, 50, 0, -1]", Arrays.toString(r.get(0)), "Lufop, fixed 50");
        TestHarness.assertEquals(0, r.get(1)[2], "Lufop, red light without a limit");
        TestHarness.assertEquals(100, r.get(2)[2], "Lufop, average speed 100");

        TestHarness.resetAllState();
        android.content.Context app = Shapes.appContext();
        java.io.File dropped = new java.io.File(app.getExternalFilesDirs(null)[0], "lufop.zip");
        java.nio.file.Files.write(dropped.toPath(), zip.toByteArray());
        MoreCameras.takeDropped(app);
        java.io.File kept = new java.io.File(app.getFilesDir(), "more_cameras/lufop.txt");
        TestHarness.assertEquals(3, java.nio.file.Files.readAllLines(kept.toPath()).size(), "Lufop, a zip left by the computer");
        TestHarness.assertTrue(!dropped.exists(), "Lufop, that zip is deleted");
        TestHarness.assertTrue(kept.delete(), "Lufop, cleaned up");

        TestHarness.assertTrue(Updates.newer("1.0.10", "1.0.9") && !Updates.newer("1.0.9", "1.0.9"), "Update, newer");
    }

    private static void download() throws Exception {
        TestHarness.resetAllState();
        byte[] body = LIST.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < body.length; i++) body[i] += 0x10;
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", x -> {
            boolean de = x.getRequestURI().getPath().endsWith("_de.db");
            x.sendResponseHeaders(de ? 200 : 404, de ? body.length : -1);
            if (de) x.getResponseBody().write(body);
            x.close();
        });
        server.start();
        MoreCameras.feed = "http://127.0.0.1:" + server.getAddress().getPort() + "/radars_%s.db";
        try {
            List<MobileSpeedCameras.MobileCamera> none = Collections.emptyList();
            for (int i = 0; i < 100 && !MoreCameras.RADARBOT_ROWS.containsKey("de"); i++) {
                MoreCameras.addTo(none, 52.5, 13.4);
                SystemClock.advanceTestMs(20_000);
                Thread.sleep(20);
            }
            TestHarness.assertEquals(5, MoreCameras.addTo(none, 52.75, 13.4).size(), "the country around is fetched and shown");
            TestHarness.assertEquals(0, MoreCameras.addTo(none, 48.0, 2.0).size(), "nothing far away");
        } finally {
            server.stop(0);
        }
    }

    private static void merge() {
        TestHarness.resetAllState();
        rows(Arrays.asList(cam(52.5000, F, 50, -1), cam(52.5100, F, 50, 0), cam(52.5101, F, 50, 180)),
                Arrays.asList(cam(52.5002, F, 70, -1), cam(52.5200, F, 70, -1)));
        List<MobileSpeedCameras.MobileCamera> live = Collections.singletonList(TestHarness.makeCam(
                "blz:1", 52.5201, 13.4, MobileSpeedCameras.KIND_MOBILE_SPEED, "50 km/h", 50, "A1", 1));
        List<MobileSpeedCameras.MobileCamera> all = MoreCameras.addTo(live, 52.5, 13.4);
        TestHarness.assertEquals(4, all.size(), "Lufop only where there is nothing else; one camera for each direction");
        TestHarness.assertEquals("blz:1", all.get(0).id, "the live one stays");
        TestHarness.assertTrue(all == MoreCameras.addTo(live, 52.5, 13.4), "the same answer while nothing changes");
        TestHarness.assertContains(MobileSpeedCameras.label(all.get(1)), "50 km/h · Radarbot", "the source is named");
        TestHarness.assertTrue(MobileSpeedCameras.passesTypeAndConfirmFilter(all.get(1), 3, true, false),
                "a fixed camera is shown with Blitzer.de's mobile ones alone");
        MobileSpeedCameras.MOBILE_ONLY = true;
        TestHarness.assertFalse(MobileSpeedCameras.passesTypeAndConfirmFilter(all.get(1), 3, true, false),
                "hidden when the driver asks for mobile ones only");
        MobileSpeedCameras.MOBILE_ONLY = false;
    }

    private static void sound() {
        TestHarness.resetAllState();
        MobileSpeedCameras.MobileCamera live = TestHarness.makeCam(
                "blz:1", 52.5, 13.4, MobileSpeedCameras.KIND_FIXED_SPEED, "50 km/h", 50, "A 1", 1);
        java.util.Locale before = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.FRANCE);
            TestHarness.assertEquals("Radar fixe dans 600 mètres. Limite 50.", Loud.words(live, 618), "spoken");
            TestHarness.assertEquals("Radar fixe dans 250 mètres. Limite 50.", Loud.words(live, 262), "spoken, near");
            TestHarness.assertEquals("620 m · Radar fixe · 50", AlertCard.title(live, 618), "the notification");
            TestHarness.assertEquals("1,0 km devant toi \u00B7 A 1", AlertCard.body(live, 1040, ""), "no four digits: Android hides them");
            MobileSpeedCameras.MobileCamera bare = TestHarness.makeCam(
                    "blz:2", 52.5, 13.4, MobileSpeedCameras.KIND_FIXED_SPEED, "50 km/h", 50, "", 1);
            TestHarness.assertEquals("360 m devant toi \u00B7 sur D 1 084", AlertCard.body(bare, 358, "ON D 1084"), "nor in a road");
            TestHarness.assertEquals("360 m devant toi", AlertCard.body(bare, 358, "ROAD AHEAD"), "no English");
            TestHarness.assertEquals("1,2 km", MoreCameras.distance(1190), "far");
        } finally {
            java.util.Locale.setDefault(before);
        }
        MobileSpeedCameras.MOBILE_SOUND = Chime.SOUND_SILENT;
        for (int first : new int[] {700, 600}) {
            int start = OverLimit.beeps;
            OverLimit.started(live, first, true);
            for (int left = first; left > 0; left -= 10) {
                SystemClock.advanceTestMs(1000);
                OverLimit.tick(live, left, 10, true);
            }
            TestHarness.assertEquals(first == 700 ? 2 : 1, OverLimit.beeps - start, "within the limit, first at " + first + " m");
        }
        short[] three = Loud.beeps(3);
        TestHarness.assertEquals(44100 * 1185 / 1000, three.length + 1, "three beeps, in samples");
        int peak = 0;
        for (short v : three) peak = Math.max(peak, Math.abs(v));
        TestHarness.assertTrue(peak > 29000 && peak < 32767, "loud, not clipped: " + peak);
        SystemClock.advanceTestMs(60_000);
        TestHarness.assertEquals(17640, Loud.lead(three).length - three.length, "a lead after a rest");
        SystemClock.advanceTestMs(1_000);
        TestHarness.assertTrue(three == Loud.lead(three), "none between two beeps");
    }

    /** One kilometre northwards, at {@code speed} m/s, past the camera, on a route and then without one. */
    private static void drive(String what, int[] camera, int speed, boolean alert, boolean beeps) throws Exception {
        for (boolean route : new boolean[] {true, false}) {
            TestHarness.resetAllState();
            clock();
            // they would still be playing, one after the other, during the next tests, which count sounds
            MobileSpeedCameras.MOBILE_SOUND = Chime.SOUND_SILENT;
            MobileSpeedCameras.clearWatcherWake();
            rows(Collections.singletonList(camera), Collections.<int[]>emptyList());
            MobileSpeedCameras.WATCHER = !route;
            if (route) {
                MobileSpeedCameras.applyNavigatingState(true);
                MobileSpeedCameras.onDirectionsRoutes(Collections.singletonList(
                        new double[] {52.5000, 13.4, 52.5100, 13.4, 52.5300, 13.4}), true);
            }
            int start = OverLimit.beeps;
            int before = 0, last = 0, passed = 0;
            double first = 0;
            for (double lat = 52.5000; lat < 52.5130; lat += speed / 111_195.0) {
                Location l = TestHarness.makeLocation(lat, 13.4, speed, 0f);
                MobileSpeedCameras.lastLocation = l;
                MobileSpeedCameras.currentHeading = 0f;
                MobileSpeedCameras.currentSpeedMs = speed;
                MoreCamerasTest.fix(route, l, speed);
                SystemClock.advanceTestMs(1000);
                if (!route) TestHarness.assertTrue(MobileSpeedCameras.hasFreshWatcherWake() == everySecond(),
                        what + ": a position every second during the alert only");
                double left = (camera[0] / 1e6 - lat) * 111_195;
                int n = OverLimit.beeps - start;
                if (n > 0 && first == 0) first = left;
                if (left > 200) before = n;
                else if (left > 0) last = n - before;
                else if (left < -60) passed = Math.max(passed, n);
            }
            int total = OverLimit.beeps - start;
            String how = what + (route ? ", on a route" : ", without a route") + ": " + before + " + " + last + " beeps";
            if (!alert) TestHarness.assertEquals(0, total, how);
            // v1rtu0s chooses how far ahead it warns, by the camera's limit; from far away, ours sound again at 500 m
            else if (!beeps) TestHarness.assertEquals(first > 650 ? 2 : 1, total, how + ", first at " + Math.round(first) + " m");
            else {
                TestHarness.assertTrue(before >= 3 && before <= 25, how);
                int seconds = 200 / speed;
                TestHarness.assertTrue(last >= seconds - 3 && last <= seconds + 1, how + ", one every second at the end");
                TestHarness.assertTrue(total - before - last <= 2, how + ", quiet once passed");
            }
        }
    }

    /** Whether Maps would now ask the phone for a position every second, as on a route. */
    private static boolean everySecond() throws Exception {
        java.lang.reflect.Method m = MobileSpeedCameras.class.getDeclaredMethod("computeDesiredListenMode", android.content.Context.class);
        m.setAccessible(true);
        java.lang.reflect.Field nav = MobileSpeedCameras.class.getDeclaredField("LISTEN_NAV");
        nav.setAccessible(true);
        return m.invoke(null, Shapes.appContext()).equals(nav.get(null));
    }

    private static void fix(boolean route, Location l, int speed) throws Exception {
        if (route) {
            MobileSpeedCameras.evaluateNavigationWarning(l, speed, 0f);
            return;
        }
        java.lang.reflect.Method m = MobileSpeedCameras.class.getDeclaredMethod(
                "evaluateWatcherProximity", Location.class, float.class, float.class);
        m.setAccessible(true);
        m.invoke(null, l, (float) speed, 0f);
    }

    /** resetAllState() sets the clock back: times kept from the drive before would lie in the future. */
    private static void clock() throws Exception {
        set(OverLimit.class, "beepAt", 0);
        set(OverLimit.class, "aheadAt", 0);
        set(OverLimit.class, "roadAt", SystemClock.elapsedRealtime());
        set(MobileSpeedCameras.class, "watcherLastTriggerElapsed", 0);
        set(MoreCameras.class, "wokenAt", 0);
    }

    /** Until no request to Blitzer.de is under way any more. */
    static void waitForBlitzer() {
        try {
            java.lang.reflect.Field net = MobileSpeedCameras.class.getDeclaredField("NET");
            net.setAccessible(true);
            // one thread: once this has run, so has all that was asked before, and what that asks of the main thread is queued
            ((java.util.concurrent.ExecutorService) net.get(null)).submit(new Runnable() {
                @Override public void run() {
                }
            }).get(60, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void set(Class<?> of, String name, long value) throws Exception {
        java.lang.reflect.Field field = of.getDeclaredField(name);
        field.setAccessible(true);
        field.setLong(null, value);
    }
}
