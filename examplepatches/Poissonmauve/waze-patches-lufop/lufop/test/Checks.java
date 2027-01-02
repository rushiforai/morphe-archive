package io.github.forsigh.waze.extension.audioapps.radars;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.location.Location;
import android.os.SystemClock;

import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import io.github.forsigh.waze.extension.audioapps.drive.Sound;
import io.github.forsigh.waze.extension.audioapps.drive.Speedo;

/**
 * Drives Forsigh's real code, with our changes in it, past every kind of camera, and listens to the beeps;
 * then asks a pretend Blitzer.de server from every country. Run by run.sh before each release.
 */
public class Checks {
    static int failures;
    static final Map<String, Object> PREFS = new HashMap<>();

    static void check(String what, boolean ok) {
        if (!ok) failures++;
        System.out.println((ok ? "ok      " : "FAILED  ") + what);
    }

    static Field field(Class<?> c, String name) throws Exception {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    static void set(Class<?> c, String name, Object value) throws Exception {
        field(c, name).set(null, value);
    }

    static Object get(Class<?> c, String name) throws Exception {
        return field(c, name).get(null);
    }

    static int type(String letters) {
        return Arrays.asList(Radars.TYPES).indexOf(letters);
    }

    static final double LAT = 45.4, LON = 9.2, M = 1 / 111_320d;

    /** A camera this many metres north of the start. */
    static int[] cam(int north, int limit, String type, int source) {
        return new int[]{(int) Math.round((LAT + north * M) * 1e6), (int) Math.round(LON * 1e6), limit, type(type), source, -1};
    }

    @SuppressWarnings("unchecked")
    static void cameras(int[]... rows) throws Exception {
        List<int[]> radarbot = new ArrayList<>(), lufop = new ArrayList<>(), blitzer = new ArrayList<>();
        for (int[] r : rows) (r[4] == RadarExtras.BLITZER ? blitzer : r[4] == RadarExtras.LUFOP ? lufop : radarbot).add(r);
        ((Map<String, List<int[]>>) get(Radars.class, "rbRows")).put("it", radarbot);
        set(LufopImportActivity.class, "rows", lufop);
        set(BlitzerLive.class, "points", blitzer);
        Radars.rebuild();
    }

    static int[][] merged() throws Exception {
        return (int[][]) get(Radars.class, "cams");
    }

    interface Speed {
        int at(int metre);
    }

    static long clock;

    /** A new drive: nothing announced yet, an hour later. */
    static void fresh(int road) throws Exception {
        for (String n : new String[]{"announced", "last", "rawBest"}) set(Radars.class, n, null);
        Method hide = Radars.class.getDeclaredMethod("hide");
        hide.setAccessible(true);
        hide.invoke(null);
        Arrays.fill((Object[]) get(Radars.class, "TRAIL"), null);
        set(Radars.class, "background", true); // no screen here: beeps only, as with the phone in a pocket
        set(Radars.class, "countryCheckAt", Long.MAX_VALUE / 2);
        set(Speedo.class, "capLimitKmh", road);
        clock = System.currentTimeMillis();
        SystemClock.now += 3_600_000;
    }

    /** A second later, here. */
    static void move(double lat, double lon, float heading, float speed) throws Exception {
        Location l = new Location("gps");
        l.setLatitude(lat);
        l.setLongitude(lon);
        l.setAccuracy(5);
        l.setBearing(heading);
        l.setSpeed(speed);
        l.setTime(clock += 1000);
        l.setElapsedRealtimeNanos((SystemClock.now += 1000) * 1_000_000);
        Method onFix = Radars.class.getDeclaredMethod("onFix", Location.class);
        onFix.setAccessible(true);
        onFix.invoke(null, l);
    }

    /** Drives 3 km north, a fix a second; the metre of each beep. */
    static List<Integer> drive(boolean onRoute, int road, Speed speed) throws Exception {
        fresh(road);
        double[] la = new double[61], lo = new double[61];
        for (int i = 0; i < la.length; i++) {
            la[i] = LAT + i * 50 * M;
            lo[i] = LON;
        }
        set(RouteTracker.class, "route", onRoute ? new RouteTracker.Route(la, lo) : null);
        List<Integer> beeps = new ArrayList<>();
        for (double m = 0; m < 3000; m += speed.at((int) m) / 3.6) {
            int before = Sound.beeps;
            move(LAT + m * M, LON, 0, speed.at((int) m) / 3.6f);
            if (Sound.beeps > before) beeps.add((int) m);
        }
        return beeps;
    }

    static List<Integer> drive(boolean onRoute, int road, final int kmh) throws Exception {
        return drive(onRoute, road, m -> kmh);
    }

    /** One beep in time, then one every 3, 2 and 1 seconds until the camera at 2000 m, none after it. */
    static boolean insists(List<Integer> beeps, int kmh) {
        if (beeps.size() < 20 || beeps.get(0) < 950 || beeps.get(0) > 1100) return false;
        for (int i = 1; i < beeps.size(); i++) {
            long seconds = Math.round((beeps.get(i) - beeps.get(i - 1)) / (kmh / 3.6));
            int left = 2000 - beeps.get(i), justBefore = left + kmh / 3;
            if (seconds > every(justBefore) || seconds < every(left)) return false;
        }
        return beeps.get(beeps.size() - 1) <= 2000;
    }

    static int every(int left) {
        return left > 500 ? 3 : left > 200 ? 2 : 1;
    }

    static void alerts() throws Exception {
        String[] names = {"Radarbot", "Radarbot (precise)", "Lufop", "Blitzer.de"};
        for (boolean route : new boolean[]{true, false}) {
            for (int source = 0; source < names.length; source++) {
                List<String> bad = new ArrayList<>();
                for (String type : Radars.TYPES) {
                    if (type.equals("TT")) continue; // truck tolls: Forsigh leaves them out
                    for (int own : new int[]{50, 0}) {
                        cameras(cam(2000, own, type, source));
                        if (!insists(drive(route, own > 0 ? 0 : 50, 72), 72)) bad.add(type + own + " too fast");
                        if (drive(route, own > 0 ? 0 : 50, 48).size() != 2) bad.add(type + own + " within the limit");
                    }
                    if (drive(route, 0, 72).size() != 2) bad.add(type + " no limit known");
                }
                check("beeps, " + names[source] + ", every type, " + (route ? "on a route" : "free driving")
                        + (bad.isEmpty() ? "" : " " + bad), bad.isEmpty());
            }
        }
        cameras(cam(2000, 0, "ME", RadarExtras.LUFOP));
        List<Integer> beeps = drive(true, 50, m -> m < 1700 ? 72 : 45);
        check("slowing down stops the beeps", beeps.size() > 3 && beeps.get(beeps.size() - 1) <= 1700);
        beeps = drive(true, 50, m -> m < 1500 ? 45 : 72);
        check("speeding up near the camera starts them", beeps.size() > 5 && beeps.get(1) >= 1500 && beeps.get(1) < 1560);
        cameras(cam(1500, 0, "ME", RadarExtras.LUFOP), cam(1900, 50, "F", 1), cam(2300, 50, "FT", RadarExtras.BLITZER));
        check("three cameras, three alerts, and no reminder when the first beeps were close", drive(true, 50, 45).size() == 4
                && drive(false, 50, 45).size() == 4);
        cameras(cam(2000, 0, "S", RadarExtras.LUFOP));
        drive(true, 50, m -> m < 1900 ? 72 : 3000);
        int[] red = RadarExtras.withLimit(cam(2000, 0, "S", RadarExtras.LUFOP));
        check("a red-light camera keeps its name with the road's limit",
                red[2] == 50 && Radars.title(red).equals(Texts.cameraTitle("S", 0)));
        cameras(cam(2000, 50, "F", 1));
        int before = Sound.beeps;
        beeps = drive(true, 0, 45);
        check("within the limit: three beeps, and three again close to the camera", Sound.beeps - before == 6
                && beeps.size() == 2 && beeps.get(1) >= 1500 && beeps.get(1) < 1530);
        beeps = drive(true, 0, m -> m < 1300 ? 72 : 45);
        check("the second three also after slowing down far away", beeps.get(beeps.size() - 1) >= 1500);
        PREFS.put("drv_cam_always", false);
        check("the second three switched off in Forsigh's settings", drive(true, 0, 45).size() == 1);
        PREFS.remove("drv_cam_always");
        SystemClock.now += 60_000;
        short[] beep = new short[100];
        check("a headset at rest is woken before a beep, not between two", AlertSound.wake(beep).length > 9000
                && AlertSound.wake(beep) == beep);
        long noon = 1_782_043_200_000L, half = 43_200_000L, winter = 1_797_854_400_000L; // 21 June, 21 December 2026, 12:00 UTC
        check("the card is dark when the sun is down, and only then", !RadarExtras.night(45.4, 9.2, noon)
                && RadarExtras.night(45.4, 9.2, noon + half) && !RadarExtras.night(45.4, 9.2, noon + half * 7 / 12)
                && RadarExtras.night(45.4, 9.2, winter + half * 7 / 12) && RadarExtras.night(37.8, -122.4, noon)
                && !RadarExtras.night(37.8, -122.4, noon + half));
        PREFS.put("drv_cam_beep", false);
        check("beeps switched off in Forsigh's settings", drive(true, 50, 72).isEmpty());
        PREFS.remove("drv_cam_beep");
    }

    // --- a whole drive: circuit.gpx, made by circuit.py on real roads ---

    static void circuit(String folder, boolean onRoute) throws Exception {
        String gpx = new String(Files.readAllBytes(Paths.get(folder, "circuit.gpx")), "UTF-8");
        List<int[]> rows = new ArrayList<>(), radarbot = new ArrayList<>();
        List<Integer> at = new ArrayList<>();
        Matcher m = Pattern.compile("<!-- camera (\\S+) (\\S+) (\\d+) (\\S+) (\\d) (\\S+) (\\d+) -->").matcher(gpx);
        while (m.find()) {
            int source = Integer.parseInt(m.group(5));
            int[] c = {(int) Math.round(Double.parseDouble(m.group(1)) * 1e6), (int) Math.round(Double.parseDouble(m.group(2)) * 1e6),
                    Integer.parseInt(m.group(3)), type(m.group(4)), source, Integer.parseInt(m.group(6))};
            rows.add(c);
            at.add(Integer.parseInt(m.group(7)));
            if (source != RadarExtras.LUFOP) radarbot.add(c);
        }
        cameras(radarbot.toArray(new int[0][])); // Blitzer's too: cameras() sorts them by source
        try (InputStream zip = Files.newInputStream(Paths.get(folder, "circuit-lufop.zip"))) {
            LufopImportActivity.importZip(Contexts.app(), zip, new TreeMap<>());
        }
        set(LufopImportActivity.class, "rows", null);
        Radars.rebuild();
        check("circuit: every camera of the three sources is there", merged().length == rows.size());

        List<double[]> line = new ArrayList<>(); // lat, lon, heading, speed, metre
        m = Pattern.compile("lat=\"(.+?)\" lon=\"(.+?)\">.*?<course>(.+?)</course><speed>(.+?)<").matcher(gpx);
        double metre = 0;
        while (m.find()) {
            double v = Double.parseDouble(m.group(4));
            line.add(new double[]{Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2)), Double.parseDouble(m.group(3)), v, metre += v});
        }
        fresh(0);
        double[] la = new double[line.size()], lo = new double[line.size()];
        for (int i = 0; i < la.length; i++) {
            la[i] = line.get(i)[0];
            lo[i] = line.get(i)[1];
        }
        set(RouteTracker.class, "route", onRoute ? new RouteTracker.Route(la, lo) : null);
        List<List<Integer>> beeps = new ArrayList<>(); // for each camera, how far it still was at each beep
        for (int[] ignored : rows) beeps.add(new ArrayList<>());
        for (double[] p : line) {
            int before = Sound.beeps;
            move(p[0], p[1], (float) p[2], (float) p[3]);
            if (Sound.beeps == before) continue;
            int next = 0;
            while (next < rows.size() - 1 && at.get(next) < p[4] - 5) next++;
            beeps.get(next).add((int) (at.get(next) - p[4]));
        }
        // without a route, Forsigh only looks straight ahead: on a winding road it speaks later
        StringBuilder all = new StringBuilder();
        boolean good = true;
        for (int i = 0; i < rows.size(); i++) {
            List<Integer> b = beeps.get(i);
            int source = rows.get(i)[4], last = b.isEmpty() ? -1 : b.get(b.size() - 1);
            all.append("\n          ").append(RadarExtras.name(rows.get(i))).append(' ').append(Radars.typeOf(rows.get(i))).append(rows.get(i)[2]).append(": beeps at ").append(b);
            good &= source == RadarExtras.LUFOP ? b.size() > 2 && last > 150 : source == RadarExtras.BLITZER ? b.size() > 10 && last < 60 : b.size() == (b.get(0) < 650 ? 1 : 2);
        }
        check("circuit, " + (onRoute ? "on a route" : "free driving") + ": two alerts within the limit, until slower, until the camera" + all, good);
        LufopImportActivity.file(Contexts.app()).delete();
    }

    @SuppressWarnings("unchecked")
    static void merge() throws Exception {
        int[] fixed = cam(100, 60, "F", 1);
        cameras(fixed, cam(120, 90, "F", RadarExtras.LUFOP), cam(130, 80, "FT", RadarExtras.BLITZER),
                cam(1000, 0, "ME", RadarExtras.LUFOP), cam(1020, 50, "FT", RadarExtras.BLITZER), cam(3000, 0, "ME", RadarExtras.LUFOP));
        String all = Arrays.deepToString(merged());
        check("one camera per place, Radarbot's untouched, live before a Lufop zone", merged().length == 3
                && all.contains(Arrays.toString(fixed)) && all.contains(Arrays.toString(cam(1020, 50, "FT", RadarExtras.BLITZER)))
                && all.contains(Arrays.toString(cam(3000, 0, "ME", RadarExtras.LUFOP))));

        // one list is being merged while a country arrives: the country must stay
        java.util.concurrent.CountDownLatch started = new java.util.concurrent.CountDownLatch(1), go = new java.util.concurrent.CountDownLatch(1);
        Map<String, List<int[]>> countries = (Map<String, List<int[]>>) get(Radars.class, "rbRows");
        Object lock = get(Radars.class, "LOCK");
        countries.put("it", new ArrayList<int[]>(Collections.singletonList(cam(0, 50, "F", 1))) {
            @Override
            public java.util.Iterator<int[]> iterator() {
                if (started.getCount() > 0 && !Thread.holdsLock(lock)) { // the first merge only, once it has its copy
                    started.countDown();
                    try {
                        go.await();
                    } catch (InterruptedException ignored) {
                    }
                }
                return super.iterator();
            }
        });
        Thread older = new Thread(Radars::rebuild), newer = new Thread(Radars::rebuild);
        older.start();
        started.await();
        synchronized (lock) {
            countries.put("ch", Collections.singletonList(cam(5000, 80, "F", 1)));
        }
        newer.start();
        newer.join(300);
        go.countDown();
        older.join();
        newer.join();
        check("a country that arrives during a merge stays", Arrays.deepToString(merged()).contains(Arrays.toString(cam(5000, 80, "F", 1))));
        countries.remove("ch");

        Method learn = WazeCameras.class.getDeclaredMethod("learn", int[].class, boolean.class);
        learn.setAccessible(true);
        for (int i = 0; i < 8; i++) learn.invoke(null, new int[]{41900000 + i * 9000, 12500000, 50, 0, 1, -1}, true);
        int[] rome = {41950000, 12600000, 50, 0, 1, -1}, live = {41950000, 12600000, 50, 2, RadarExtras.BLITZER, -1};
        check("map: a live camera shows where Waze has the fixed ones", !RadarExtras.onMap(rome) && RadarExtras.onMap(live));
        check("map: live ones first, none on top of another", RadarExtras.liveFirst(Arrays.asList(rome, live)).get(0) == live
                && RadarExtras.crowded(rome, Collections.singletonList(live), 100)
                && !RadarExtras.crowded(cam(0, 0, "F", 1), Collections.singletonList(live), 100));
        check("map: a red-light camera has its own sign, limit kept, whatever the source",
                RadarExtras.sign(cam(0, 50, "S", 1)) == 1050 && RadarExtras.sign(cam(0, 0, "S", RadarExtras.LUFOP)) == 1000
                && RadarExtras.sign(cam(0, 50, "S", RadarExtras.BLITZER)) == 1050 && RadarExtras.sign(cam(0, 50, "F", 1)) == 50);
        check("the four sources are named", RadarExtras.name(rome).equals("Radarbot") && RadarExtras.name(live).equals("Blitzer.de")
                && RadarExtras.name(cam(0, 0, "F", RadarExtras.LUFOP)).equals("Lufop"));
    }

    // --- Lufop ---

    static byte[] zip(String... namesAndLines) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream z = new ZipOutputStream(out)) {
            for (int i = 0; i < namesAndLines.length; i += 2) {
                z.putNextEntry(new ZipEntry("Zones/" + namesAndLines[i]));
                z.write(namesAndLines[i + 1].getBytes("ISO-8859-1"));
            }
        }
        return out.toByteArray();
    }

    static int load(byte[] file) throws Exception {
        return LufopImportActivity.importZip(Contexts.app(), new ByteArrayInputStream(file), new TreeMap<>());
    }

    static void lufop() throws Exception {
        check("Lufop row: says what to do when empty", SourceRows.lufop().startsWith("Nothing imported"));
        int n = load(zip("FRFixeFR50.asc", "2.1, 48.1, \"a\"\n2.2, 48.2, \"b, c\"\r\nrubbish\n0,0,\"zero\"\n999,999,\"far\"\n",
                "CHMobile.asc", "6.6, 46.5, \"\u00e9\"\n", "FRFeuRouge.asc", "2.3, 48.3, \"r\"\n", "FRFixePoidsLourd80.asc", "2.4, 48.4, \"truck\"\n",
                "readme.txt", "1,1,1\n"));
        set(LufopImportActivity.class, "rows", null);
        ((Map<?, ?>) get(Radars.class, "rbRows")).clear();
        set(BlitzerLive.class, "points", Collections.emptyList());
        Radars.rebuild();
        String all = Arrays.deepToString(merged());
        check("Lufop zip: limits, kinds, no trucks, no rubbish", n == 4 && merged().length == 4
                && all.contains("[48100000, 2100000, 50, " + type("F") + ", 2, -1]")
                && all.contains("[46500000, 6600000, 0, " + type("ME") + ", 2, -1]") && all.contains(", 0, " + type("S") + ", 2"));
        check("Lufop row: counts and dates", SourceRows.lufop().startsWith("4 zones of "));
        byte[] good = zip("FRFixeFR50.asc", "2.1, 48.1, \"a\"\n");
        int none = load("not a zip".getBytes()), empty = load(zip("readme.txt", "hello"));
        boolean refused = false;
        try {
            load(Arrays.copyOf(zip("FRFixeFR50.asc", new String(new char[9000]).replace("\0", "2.1, 48.1, \"a\"\n")), 200));
        } catch (java.io.IOException cut) {
            refused = true;
        }
        set(LufopImportActivity.class, "rows", null);
        Radars.rebuild();
        check("Lufop: a wrong or cut file changes nothing", none == 0 && empty == 0 && refused && merged().length == 4);
        check("Lufop: a new file replaces the old one", load(good) == 1);
        LufopImportActivity.file(Contexts.app()).setLastModified(System.currentTimeMillis() - 200L * 24 * 3600_000);
        check("Lufop row: an old file is pointed out", SourceRows.lufop().startsWith("\u26a0"));

        File dropped = new File(Contexts.app().getExternalFilesDir(null), "lufop.zip");
        Files.write(dropped.toPath(), zip("FRFixeFR50.asc", "2.1, 48.1, \"a\"\n2.2, 48.2, \"b\"\n"));
        set(LufopImportActivity.class, "rows", null);
        Radars.rebuild();
        check("Lufop: a zip left by the computer is imported, then deleted", merged().length == 2 && !dropped.exists());
        check("Lufop page: only a zip is taken", "UEsDBA==".equals(LufopPage.zipOf("\"data:application/zip;base64,UEsDBA==\""))
                && LufopPage.zipOf("\"data:text/html;base64,PGh0bWw+\"") == null && LufopPage.zipOf("\"!\"") == null);
        check("Lufop page: an address cannot end the script", LufopPage.quote("a\"'\\<").equals("\"a\\u0022\\u0027\\u005c\\u003c\""));
        check("Update row: newer or not", Updates.newer("1.0.80-dev", "1.0.79") && Updates.newer("1.0.10", "1.0.9") && !Updates.newer("1.0.78", "1.0.78"));
        Updates.latest = "9.0.0";
        Updates.originals = Updates.originalsIn("{\"app\": \"5.30.0.0 5.31.0.0\"}");
        check("Update row: says when another original is needed", Updates.status("5.30.0.0").contains("Tap to update")
                && Updates.status("5.29.0.0").contains("5.30.0.0, 5.31.0.0") && Updates.status("").contains("Tap to update"));
        Updates.latest = null;
        check("Update row: this build and its channel are filled in", Updates.VERSION.matches("\\d+\\.\\d+\\.\\d+(-dev)?")
                && Updates.POINTER.contains(Updates.VERSION.endsWith("-dev") ? "/dev/" : "/main/"));
        LufopImportActivity.file(Contexts.app()).delete();

        PREFS.put("rb_ts_fr", System.currentTimeMillis());
        cameras(cam(0, 50, "F", 1), cam(500, 50, "F", 0));
        boolean fresh = SourceRows.radarbot().startsWith("2 cameras") && SourceRows.radarbot().endsWith("(FR)");
        PREFS.put("rb_ts_fr", System.currentTimeMillis() - 20L * 24 * 3600_000);
        check("Radarbot row: counts, and warns after two weeks without news", fresh && SourceRows.radarbot().startsWith("\u26a0"));
    }

    // --- Blitzer.de ---

    static final Object[][] CITIES = {
            {"CH", 46.52, 6.63}, {"LI", 47.10, 9.60}, {"DE", 52.52, 13.40}, {"FR", 47.32, 5.04}, {"IE", 53.35, -6.26},
            {"CY", 34.70, 33.02}, {"SK", 48.74, 19.15}, {"MK", 41.75, 21.40}, {"IT", 45.40, 9.20}, {"AT", 47.80, 14.50},
            {"ES", 40.40, -3.70}, {"BE", 50.60, 4.60}, {"GB", 52.50, -1.90}, {"PT", 39.60, -8.00}, {"PL", 52.20, 21.00},
            {"NL", 52.20, 5.50}, {"SE", 59.30, 15.00}, {"", 34.02, -6.84},
    };
    static int asked, answer = 200;
    static String odd;
    static String agent, referer;

    static void fix(double lat, double lon) throws Exception {
        fix(lat, lon, 20);
    }

    static void fix(double lat, double lon, float speed) throws Exception {
        Location l = new Location("gps");
        l.setLatitude(lat);
        l.setLongitude(lon);
        l.setAccuracy(5);
        l.setSpeed(speed);
        BlitzerLive.onFix(l);
        AtomicBoolean busy = (AtomicBoolean) get(BlitzerLive.class, "BUSY");
        for (int i = 0; i < 300 && busy.get(); i++) Thread.sleep(10);
        for (Thread t : Thread.getAllStackTraces().keySet()) if (t.getName().startsWith("forsigh-blitzer")) t.join(3000);
    }

    /** Drives to a town far away; true when the live cameras there show up. */
    static boolean live(Object[] city) throws Exception {
        SystemClock.now += 20 * 60_000;
        int before = asked;
        fix((double) city[1], (double) city[2]);
        int n = 0;
        for (int[] c : merged()) if (c[4] == RadarExtras.BLITZER && Math.abs(c[0] / 1e6 - (double) city[1]) < 0.2) n++;
        if (n > 0 != asked > before) check(city[0] + ": asked " + (asked - before) + " times for " + n + " cameras", false);
        return n == 2;
    }

    static void blitzer() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 18080), 0);
        server.createContext("/", x -> {
            asked++;
            agent = x.getRequestHeaders().getFirst("User-Agent");
            referer = x.getRequestHeaders().getFirst("Referer");
            String[] q = x.getRequestURI().getQuery().split("&"), b = q[2].substring(4).split(",");
            double lat = (Double.parseDouble(b[0]) + Double.parseDouble(b[2])) / 2, lon = (Double.parseDouble(b[1]) + Double.parseDouble(b[3])) / 2;
            String at = "\"lat\":\"" + lat + "\",\"lng\":" + lon;
            byte[] r = (q[1].equals("z=15") ? "{\"pois\":[{\"lat\":" + (lat + 0.01) + ",\"lng\":" + lon + ",\"type\":\"0\",\"vmax\":\"?\"}]}"
                    : "{\"pois\":[{" + at + ",\"type\":\"1\",\"vmax\":\"50\"},{" + at + ",\"type\":1000,\"vmax\":\"0\"},{" + at + ",\"type\":\"vwd\"},{}]}").getBytes();
            if (odd != null) r = odd.getBytes();
            x.sendResponseHeaders(answer, r.length);
            x.getResponseBody().write(r);
            x.close();
        });
        server.start();
        try {
            cameras();
            List<String> listed = BlitzerSettings.split(NoWarnZones.COUNTRIES);
            Object[] free = null;
            for (Object[] city : CITIES) {
                boolean paused = listed.contains(city[0]);
                if (!paused && free == null) free = city;
                check("Blitzer.de " + (paused ? "paused in " : "live in ") + (city[0].equals("") ? "Morocco" : city[0]), live(city) != paused);
            }
            if (free == null) return;
            check("same headers as the project it follows", agent.startsWith("Mozilla/5.0 (Linux; Android") && referer.startsWith("https://www.blitzer.de/"));
            live(free);
            check("status: cameras around", BlitzerLive.status().startsWith("2 "));
            int standing = asked;
            SystemClock.now += 10 * 60_000;
            fix((double) free[1], (double) free[2], 0);
            check("standing still: the server is left alone", asked == standing);
            SystemClock.now += 6 * 60_000;
            fix((double) free[1], (double) free[2], 0);
            check("standing still for long: refreshed all the same", asked > standing);
            for (String s : new String[]{"{\"cameras\":[]}", "<html>", "{\"pois\":[{\"lat\":1,\"lng\":1,\"type\":\"new\"}]}", ""}) {
                odd = s;
                SystemClock.now += 5 * 60_000;
                fix((double) free[1], (double) free[2]);
                check("an answer it cannot read (" + s + ") is said, not shown as 0 cameras",
                        merged().length == 2 && BlitzerLive.status().startsWith("No answer"));
            }
            odd = "{\"grid\":[],\"message\":\"\",\"pois\":null}";
            SystemClock.now += 5 * 60_000;
            fix((double) free[1], (double) free[2]);
            check("nothing around is not a breakdown", merged().length == 0 && BlitzerLive.status().startsWith("0 "));
            odd = null;
            SystemClock.now += 5 * 60_000;
            fix((double) free[1], (double) free[2]);
            answer = 500;
            SystemClock.now += 5 * 60_000;
            fix((double) free[1], (double) free[2]);
            check("server down: the cameras stay, and it says so", merged().length == 2 && !BlitzerLive.status().startsWith("2 "));
            SystemClock.now += 40 * 60_000;
            fix((double) free[1], (double) free[2]);
            check("server down for long: old cameras go", merged().length == 0);
            answer = 403;
            SystemClock.now += 5 * 60_000;
            fix((double) free[1], (double) free[2]);
            int before = asked;
            SystemClock.now += 30 * 60_000;
            fix((double) free[1], (double) free[2]);
            check("server says no: left alone for an hour", asked == before);
            answer = 200;
            SystemClock.now += 40 * 60_000;
            fix((double) free[1], (double) free[2]);
            check("server back: cameras back", merged().length == 2 && BlitzerLive.status().startsWith("2 "));
            if (!free[0].equals("")) {
                BlitzerLive.choose(new TreeSet<>(Collections.singletonList((String) free[0])));
                check("country added in Waze: paused", !live(free) && merged().length == 0);
                BlitzerLive.choose(new TreeSet<String>());
                check("country taken out in Waze: live again", live(free));
            }
            BlitzerLive.choose(new TreeSet<>(Collections.singletonList("ALL")));
            check("ALL: off everywhere", !live(free) && merged().length == 0);
        } finally {
            server.stop(0);
        }
    }

    public static void main(String[] args) throws Exception {
        final SharedPreferences prefs = (SharedPreferences) Proxy.newProxyInstance(Checks.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.class}, (p, m, a) -> m.getName().equals("getAll") ? PREFS : PREFS.getOrDefault(a[0], a.length > 1 ? a[1] : null));
        final File files = Files.createTempDirectory("checks").toFile();
        PREFS.put("radars_on", true);
        android.app.AppGlobals.app = new ContextWrapper(null) {
            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                return prefs;
            }

            @Override
            public File getDir(String name, int mode) {
                return files;
            }

            @Override
            public File getExternalFilesDir(String type) {
                return files;
            }

            @Override
            public Context getApplicationContext() {
                return this;
            }
        };
        Locale.setDefault(Locale.ENGLISH);
        lufop();
        merge();
        alerts();
        circuit(args[0], true);
        circuit(args[0], false);
        blitzer();
        System.out.println(failures == 0 ? "ALL GOOD" : failures + " FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}
