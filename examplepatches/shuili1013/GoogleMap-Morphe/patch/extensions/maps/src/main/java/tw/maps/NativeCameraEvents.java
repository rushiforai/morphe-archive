package tw.maps;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import tw.maps.SpeedCameraData.Camera;

/**
 * Taiwan's cameras in the feature Maps has for them: its icons on the map, its card and its sound. Google's
 * servers send no cameras for Taiwan with a route, so ours (SpeedCameraData, from the police) are added where
 * Maps builds a route from the answer. Only when switched on in Pamogug. What
 * is seen of them is in NativeCameraUi.
 *
 * Whatever goes wrong, the route stays exactly as received. The names of 26.49 used here are checked by the
 * patch, NativeSpeedCameras.kt.
 */
public final class NativeCameraEvents {
    static final String TAG = "PamogugCameras";
    /**
     * Seconds before a camera that Maps announces it. Sooner than our own sounds, which then keep quiet: those come
     * at 20 seconds or 250 m, and at red lights at 10 seconds or 100 m.
     */
    static final int SECONDS_BEFORE = 30, SECONDS_BEFORE_RED_LIGHT = 20;
    /** And from this many metres on in any case, however slow. */
    static final int METRES_BEFORE = 300, METRES_BEFORE_RED_LIGHT = 150;
    /**
     * How long a card stays. Maps' own 30 seconds hide the next camera's in town, and are only shown at all when no
     * turn is spoken in that time.
     */
    static final int CARD_SECONDS = 10;
    /** Longer than from the announcement until the camera is passed, shorter than until the next time round. */
    private static final long QUIET_MS = 120_000;
    private static final int REMEMBERED = 5000;

    /** What each event of ours is for, by its id. Those added longest ago go first. */
    private static final Map<Long, CameraPlace> places = new LinkedHashMap<Long, CameraPlace>() {
        @Override protected boolean removeEldestEntry(Map.Entry<Long, CameraPlace> eldest) { return size() > REMEMBERED; }
    };

    /** The zones of each route by its line (bkbe), as long as Maps has that. */
    private static final List<Zones> zones = new ArrayList<>();

    private static final class Zones {
        final WeakReference<Object> line;
        final RouteZones on;

        Zones(Object line, RouteZones on) {
            this.line = new WeakReference<>(line); this.on = on;
        }
    }

    /** The cameras above or beneath each route, by its line, as long as Maps has that. */
    private static final List<Level> levels = new ArrayList<>();

    private static final class Level {
        final WeakReference<Object> line;
        final Set<String> elsewhere;

        Level(Object line, Set<String> elsewhere) {
            this.line = new WeakReference<>(line); this.elsewhere = elsewhere;
        }
    }

    /** Those of a route (yij). */
    static Set<String> elsewhere(Object route) throws ReflectiveOperationException {
        Object line = get(route, "k");
        synchronized (levels) {
            for (Level l : levels) if (l.line.get() == line) return l.elsewhere;
        }
        return Collections.emptySet();
    }

    /** What our own sounds keep quiet about: cameras Maps has announced, and the rows of the zone driven through. */
    private static final Set<String> told = new HashSet<>(), driven = new HashSet<>();

    /** The events last asked for, the seconds before each of ours by its metres, and ours in order. */
    private static Object lastEvents;
    private static Map<Integer, Integer> lastSeconds = new HashMap<>();
    private static List<CameraAhead.Item> lastItems = new ArrayList<>();

    private NativeCameraEvents() {}

    // ---- called by Maps ------------------------------------------------------------------

    /**
     * Where a route (yie) is given the events on it (cjsk): the events to give it instead. Every route comes by
     * here: each alternative of a search, reroutes, updates on the way, and routes kept from before.
     */
    public static Object add(Object events, Object route) {
        try {
            Object changed = changed(events, route);
            return changed == null ? events : changed;
        } catch (Throwable t) {
            Log.w(TAG, "route left as it is", t);
            return events;
        }
    }

    /**
     * How many seconds before the event (cjqg) to announce it, for ours, or null for Maps' own answer. That one
     * comes from a table the server sends, which may lack cameras where Google has none.
     */
    public static Integer secondsBefore(Object event) {
        try {
            return CameraEvents.ours(id(event)) && !silent(event) ? seconds(event) : null;
        } catch (Throwable t) {
            Log.w(TAG, "event not read", t);
            return null;
        }
    }

    /** Whether the event (cjqg) is the end of a zone, which is on the map and never announced, whatever Maps' table says. */
    public static boolean silent(Object event) {
        try {
            CameraPlace place = placeOf(id(event));
            return place != null && place.end;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Whether the time to the event at [metres] of a route (yij) is reckoned by the speed driven, for which Maps
     * asks its server's [rule], rather than by the time planned for the stretch. Always for ours: the planned time
     * has the waiting at traffic lights in it, and at 50 km/h made 20 seconds of it a few metres.
     */
    public static boolean bySpeed(Object route, int metres, boolean rule) {
        try {
            return rule || seconds(route, metres) != null;
        } catch (Throwable t) {
            Log.w(TAG, "events not read", t);
            return rule;
        }
    }

    /** The [time] (j$.time.Duration) from [at] to the event at [metres], for ours no more than announces it once near. */
    public static Object timeTo(Object route, double at, int metres, Object time) {
        try {
            Integer seconds = seconds(route, metres);
            if (seconds == null || time == null || metres <= at) return time;
            if (metres - at > (seconds == SECONDS_BEFORE_RED_LIGHT ? METRES_BEFORE_RED_LIGHT : METRES_BEFORE)) return time;
            return (long) call(time, "getSeconds") < seconds ? time : lasting(time, seconds);
        } catch (Throwable t) {
            Log.w(TAG, "events not read", t);
            return time;
        }
    }

    /**
     * Whether Maps is to keep to [rule], one of those that ration its announcements ("one a minute", "two of a
     * kind"), for this announcement (bmra). Not for ours: a camera left out could be the one that matters.
     */
    public static boolean rationed(Object announcement, boolean rule) {
        try {
            return rule && !CameraEvents.ours((long) get(announcement, "a"));
        } catch (Throwable t) {
            Log.w(TAG, "announcement not read", t);
            return rule;
        }
    }

    /** The [time] (j$.time.Duration) the card for an announcement (bmra) stays, for ours no more than CARD_SECONDS. */
    public static Object cardTime(Object announcement, Object time) {
        try {
            if (time == null || !CameraEvents.ours((long) get(announcement, "a")) || (long) call(time, "getSeconds") < CARD_SECONDS) return time;
            return lasting(time, CARD_SECONDS);
        } catch (Throwable t) {
            Log.w(TAG, "announcement not read", t);
            return time;
        }
    }

    /**
     * Whether the card for a prompt (bmfy) is to stay silent: when our own sound came first. Maps lets a prompt wait
     * for the directions it speaks, or drops it, so ours may well come first.
     */
    public static boolean heard(Object prompt) {
        try {
            CameraPlace place = place(prompt);
            if (place == null) return false;
            if (prompt.getClass().getSimpleName().equals("bmgd") && RoadQuestions.open(get(prompt, "f"))) return true;
            for (String id : place.ids()) if (SpeedCameraAlerts.alerter.sounded(id)) return true;
            if (SpeedCameraAlerts.says(place)) {
                announced(place.ids());
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "prompt not read", t);
        }
        return false;
    }

    /**
     * A sound of Maps' has begun, of [ms], or -1 if there is none after all; the listener (bnaw) belongs to a card
     * (bnax). If the card is for a camera of ours, our own sound for it is not needed: only now is that certain.
     */
    public static void sounding(Object listener, long ms) {
        try {
            if (ms < 0) return;
            CameraPlace place = place(get(field(listener, "b"), "s"));
            if (place == null) return;
            announced(place.ids());
            Log.i(TAG, "sounded by Maps: " + place.ids());
            SpeedCameraAlerts.sounded(place);
        } catch (Throwable t) {
            Log.w(TAG, "card not read", t);
        }
    }

    private static void announced(List<String> cameras) {
        quiet(cameras, true);
        new Handler(Looper.getMainLooper()).postDelayed(() -> quiet(cameras, false), QUIET_MS);
    }

    /** What a prompt of Maps' (bmgd or bmgp) announces, if of ours, or null. */
    static CameraPlace place(Object prompt) throws ReflectiveOperationException {
        for (String name : new String[] {"f", "a"}) {
            java.lang.reflect.Field announcement;
            try {
                announcement = prompt.getClass().getField(name);
            } catch (NoSuchFieldException e) {
                continue;
            }
            if (!announcement.getType().getSimpleName().equals("bmra")) continue;
            return placeOf((long) get(announcement.get(prompt), "a"));
        }
        return null;
    }

    static CameraPlace placeOf(long id) {
        CameraPlace asked = RoadQuestions.asked(id);
        if (asked != null) return asked;
        synchronized (places) {
            return places.get(id);
        }
    }

    private static synchronized void quiet(List<String> cameras, boolean on) {
        if (on) told.addAll(cameras); else told.removeAll(cameras);
        quiet();
    }

    private static void quiet() {
        Set<String> now = new HashSet<>(told);
        now.addAll(driven);
        SpeedCameraAlerts.alerter.shownNatively = now;
    }

    /** The zone driven through, or null: none of its rows is a camera to warn of there. */
    static synchronized void inside(RouteZones.Match zone, Context app) {
        driven.clear();
        if (zone != null) for (Camera c : rows(zone, PointsStore.get(app))) driven.add(c.id);
        quiet();
    }

    /** What a zone was made from. */
    private static List<Camera> rows(RouteZones.Match zone, Points points) {
        List<Camera> rows = new ArrayList<>();
        for (SpeedCameraData data : points == null ? new SpeedCameraData[0] : new SpeedCameraData[] {points.cameras, points.tech}) {
            for (Camera c : data.cameras) if (zone.zone.covers(c)) rows.add(c);
        }
        return rows;
    }

    /** The zones on a route (yij), or null when they are not known. */
    static RouteZones zones(Object route) throws ReflectiveOperationException {
        Object line = get(route, "k");
        synchronized (zones) {
            for (Zones z : zones) if (z.line.get() == line) return z.on;
        }
        return null;
    }

    // --------------------------------------------------------------------------------------

    /** That many as a Duration of the class of [like]: Maps has its own. */
    static Object lasting(Object like, long seconds) throws ReflectiveOperationException {
        return like.getClass().getMethod("ofSeconds", long.class).invoke(null, seconds);
    }

    private static int seconds(Object event) throws ReflectiveOperationException {
        return CameraEvents.slow((int) get(event, "s")) ? SECONDS_BEFORE_RED_LIGHT : SECONDS_BEFORE;
    }

    /** For the event of ours at [metres] of the route (yij), or null. Asked for every event, once a second. */
    private static synchronized Integer seconds(Object route, int metres) throws ReflectiveOperationException {
        look(route);
        return lastSeconds.get(metres);
    }

    /** What we added to the route (yij), in order. */
    static synchronized List<CameraAhead.Item> items(Object route) throws ReflectiveOperationException {
        look(route);
        return lastItems;
    }

    private static void look(Object route) throws ReflectiveOperationException {
        Object events = get(route, "o");
        if (events == lastEvents) return;
        Map<Integer, Integer> seconds = new HashMap<>();
        List<CameraAhead.Item> items = new ArrayList<>();
        if (events != null) {
            for (Object event : (List<?>) get(events, "g")) {
                long id = id(event);
                if (!CameraEvents.ours(id)) continue;
                // As in id(): the kind of place, 4 being cjpt, whose c is where it starts.
                Object stretch = get(get(event, "d"), "p");
                if (stretch == null || (int) get(stretch, "c") != 4) continue;
                CameraPlace place = placeOf(id);
                if (place != null && place.end) continue;
                int metres = (int) get(get(stretch, "d"), "c");
                seconds.put(metres, seconds(event));
                if (place != null) items.add(new CameraAhead.Item(id, metres, place));
            }
        }
        items.sort((a, b) -> Integer.compare(a.metres, b.metres));
        lastSeconds = seconds;
        lastItems = items;
        lastEvents = events;
    }

    private static Object changed(Object events, Object route) throws Exception {
        Context app = application();
        if (app == null || events == null) return null;
        boolean cameras = ManagerSettings.speedCameras(app), enforcement = ManagerSettings.techEnforcement(app);
        byte[] before = null;
        if (!cameras && !enforcement) {
            before = (byte[]) call(events, "toByteArray");
            // A route kept from when they were switched on.
            if (!CameraEvents.any(before)) return null;
        }
        Object mode = get(route, "f"), line = get(route, "k");
        String by = mode instanceof Enum ? ((Enum<?>) mode).name() : "";
        if (line == null || !by.equals("DRIVE") && !by.equals("TWO_WHEELER")) return null;

        long start = System.nanoTime();
        RouteCameras path = new RouteCameras((int[]) get(line, "d"), (int) get(line, "h"), (int) get(line, "f"),
                (int) get(line, "g"));
        if (path.points() < 2) return null;
        List<RouteCameras.Road> roads = roads((Object[]) get(route, "j"));
        // The same for all of the route, whatever comes meanwhile.
        Points points = cameras || enforcement ? PointsStore.get(app) : null;
        Set<String> elsewhere = new HashSet<>();
        List<RouteCameras.Pass> speed = passes(path, cameras ? SpeedCameraAlerts.listed(points, false) : null, roads, elsewhere),
                tech = passes(path, enforcement ? SpeedCameraAlerts.listed(points, true) : null, roads, elsewhere);
        // A road that goes round may pass it once on each level.
        for (List<RouteCameras.Pass> list : Arrays.asList(speed, tech)) for (RouteCameras.Pass p : list) elsewhere.remove(p.camera.id);
        synchronized (levels) {
            levels.removeIf(l -> l.line.get() == null || l.line.get() == line);
            levels.add(new Level(line, elsewhere));
        }
        List<CameraPlace> starts = new ArrayList<>(), ends = new ArrayList<>();
        RouteZones through = cameras && points != null ? through(path, roads, points) : null;
        if (through != null) {
            synchronized (zones) {
                zones.removeIf(z -> z.line.get() == null || z.line.get() == line);
                zones.add(new Zones(line, through));
            }
            ZoneRouteLine.route(line, through);
            speed.removeIf(p -> through.replaces(p.camera));
            tech.removeIf(p -> through.replaces(p.camera));
            for (RouteZones.Match m : through.matches) {
                List<Camera> rows = rows(m, points);
                if (m.from > 0 && !rows.isEmpty()) starts.add(CameraPlace.start(m, rows));
                CameraPlace end = CameraPlace.end(m, rows, path.length());
                if (end != null) ends.add(end);
            }
        }
        List<CameraPlace> places = CameraPlace.of(starts, speed, tech);
        places.addAll(ends);
        places.sort((a, b) -> Double.compare(a.metres, b.metres));
        if (before == null) before = (byte[]) call(events, "toByteArray");
        CameraEvents.Result result = CameraEvents.add(before, places, path.length(), chinese());
        Object changed = null;
        if (result.bytes != null) {
            changed = parse(events, result.bytes);
            if (((Collection<?>) get(changed, "g")).size() != result.events) {
                throw new IllegalStateException("Maps read other events than were written");
            }
            remember(result.added);
        }
        Log.i(TAG, "route of " + Math.round(path.length() / 1000) + " km, " + path.points() + " points: "
                + (result.added.size() - ends.size()) + " places added, " + starts.size() + " of them zones, " + result.known + " there already, "
                + (System.nanoTime() - start) / 1_000_000 + " ms"
                + (Looper.myLooper() == Looper.getMainLooper() ? " on the main thread" : ""));
        return changed;
    }

    static boolean chinese() { return Locale.getDefault().getLanguage().equals("zh"); }

    /** Or null: then their rows are single places, as those are of which the length is not known. */
    private static RouteZones through(RouteCameras path, List<RouteCameras.Road> roads, Points points) {
        try {
            return new RouteZones(path, points.zones, roads, ZoneWatch.driving);
        } catch (Throwable t) {
            Log.w(TAG, "zones left out", t);
            return null;
        }
    }

    private static List<RouteCameras.Pass> passes(RouteCameras path, SpeedCameraData data, List<RouteCameras.Road> roads, Set<String> elsewhere) {
        return data == null ? new ArrayList<>() : path.passes(data, roads, elsewhere);
    }

    /** What the road is called after each turn (yja), from its point (j) on. Without them the line has to do. */
    private static List<RouteCameras.Road> roads(Object[] steps) {
        List<RouteCameras.Road> roads = new ArrayList<>();
        // Some routes come without steps, which is no error.
        if (steps == null) return roads;
        try {
            for (Object step : steps) {
                if (step == null) continue;
                Object name = call(step, "b"), kind = get(step, "c");
                List<RouteStep.Cue> cues = new ArrayList<>();
                for (Object cue : (List<?>) get(step, "p")) {
                    cues.add(new RouteStep.Cue(((Enum<?>) call(cue, "b")).name(), (String) call(cue, "e"), (String) call(cue, "d")));
                }
                roads.add(RouteStep.road((int) get(step, "j"), name == null ? "" : (String) call(name, "e"),
                        kind instanceof Enum ? ((Enum<?>) kind).name() : "", (String) get(step, "i"), cues));
            }
        } catch (Throwable t) {
            Log.w(TAG, "no road names", t);
            roads.clear();
        }
        return roads;
    }

    static void remember(Map<Long, CameraPlace> added) {
        synchronized (places) {
            // To the end again, those in use.
            places.keySet().removeAll(added.keySet());
            places.putAll(added);
        }
    }

    /** The id of an event (cjqg), or 0. c says which of several messages d is, 22 being cjpz, whose o are its ids. */
    static long id(Object event) throws ReflectiveOperationException {
        if ((int) get(event, "c") != 22) return 0;
        List<?> ids = (List<?>) get(get(event, "d"), "o");
        try {
            return ids.isEmpty() ? 0 : Long.parseLong((String) ids.get(0));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static Object parse(Object like, byte[] bytes) throws ReflectiveOperationException {
        Class<?> message = like.getClass().getSuperclass();
        return message.getMethod("parseFrom", message, byte[].class).invoke(null, like, bytes);
    }

    static Object get(Object of, String name) throws ReflectiveOperationException {
        return of.getClass().getField(name).get(of);
    }

    /** One that is private. */
    private static Object field(Object of, String name) throws ReflectiveOperationException {
        return declared(of, name).get(of);
    }

    static java.lang.reflect.Field declared(Object of, String name) throws ReflectiveOperationException {
        java.lang.reflect.Field field = of.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    static Object call(Object of, String name) throws ReflectiveOperationException {
        Method method = of.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(of);
    }

    static Context application() throws ReflectiveOperationException {
        return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
    }
}
