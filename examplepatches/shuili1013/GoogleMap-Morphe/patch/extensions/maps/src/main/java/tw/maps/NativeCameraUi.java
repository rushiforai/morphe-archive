package tw.maps;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.RelativeSizeSpan;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Choreographer;
import android.view.View;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

/**
 * How Taiwan's cameras look in Maps: round icons on the route, the next one with its distance, the card, and that
 * distance and the limit at the speedometer (CameraAheadView). All of it are Maps' own parts, given other contents, and only for events of ours
 * (NativeCameraEvents); whatever goes wrong, Maps shows what it would have shown.
 *
 * The names are those of 26.49 and checked by the patch, NativeSpeedCameras.kt.
 */
public final class NativeCameraUi {
    private static final String TAG = NativeCameraEvents.TAG;

    /** The title of a card, and the icon and button beside it with what is between. */
    private static final int TITLE_SP = 24, BESIDE_TITLE_DP = 152;
    private static final float SMALLEST_TITLE = 0.75f, TWO_LINE_TITLE = 0.85f, TWO_LINES = 1.8f;

    /** These only while holding the first. */
    private static final CameraAhead ahead = new CameraAhead();
    private static final ZoneWatch zones = new ZoneWatch();
    private static final Cruise cruise = new Cruise();
    private static WeakReference<Object> cruisedAt = new WeakReference<>(null);
    private static RouteZones.Match driven;
    private static final Set<String> warned = Collections.synchronizedSet(new HashSet<>());
    /** The limit of ours that each speedometer (aipv) last asked for. */
    private static final Map<Object, Integer> asked = Collections.synchronizedMap(new WeakHashMap<>());
    /** The limit of the road as Maps shows it on the phone, in km/h, or -1. */
    private static volatile int road = -1;
    /** The same for the car, where Maps may know another one or none while the phone's screen is off. */
    private static volatile int roadInCar = -1;
    /** Maps' own sizes of what it puts on a route, in dp on the car's screen and on the phone's (aiof). */
    static final float CAR_SIZE = 28 / 22f;
    /** So close, the badge at the speed says it on the car's screen, and the marker is beside that. */
    private static final int BADGE_METRES = 200;
    /** The cards of ours (bngb) and the camera each is for: the phone and the car have one each at the same time. */
    private static final Map<Object, Long> cards = Collections.synchronizedMap(new WeakHashMap<>());
    /** The cameras on the route, and how many metres of it have been driven. */
    private static volatile List<CameraAhead.Item> onRoute = Collections.emptyList();
    private static volatile double reached;
    /** The same also without a destination, where the metres are those driven so far. */
    private static volatile Near near = new Near(Collections.emptyList(), 0, 0, 0);

    private NativeCameraUi() {}

    // ---- the next camera, where the speed is ---------------------------------------------

    /**
     * The state of navigation (blzj) as the speedometer gets it, about once a second and with the position that the
     * distance to the turn is reckoned from; before it asks for the limit. [listener] (aipu) is what gets it.
     */
    public static void at(Object listener, Object state) {
        follow(state);
        try {
            int now;
            synchronized (ahead) { now = shown().limit; }
            // The car's is to ask as well when its sign goes into the capsule or comes back.
            if (roadInCar < 0 && CameraAheadView.signsInCar(now)) now += 1000;
            Object source = NativeCameraEvents.declared(listener, "a").get(listener);
            Integer before = asked.put(source, now);
            // Maps tells the speedometer only when the road's limit changes. Where it has none, telling that again
            // makes it ask for ours.
            if (now != (before == null ? -1 : before)) method(source, "a", Class.forName("cjnr")).invoke(source, (Object) null);
        } catch (Throwable t) {
            warn("limit not renewed", t);
        }
    }

    private static void follow(Object state) {
        try {
            Object guidance = NativeCameraEvents.get(NativeCameraEvents.get(state, "b"), "a");
            Object progress = guidance == null ? null : NativeCameraEvents.call(guidance, "e");
            Context app = NativeCameraEvents.application();
            if (progress == null || app == null) {
                Object free = app == null || guidance != null ? null : NativeCameraEvents.get(state, "d");
                // Without a route Maps calls the viaduct like the street beneath, or nothing: both are announced, with the level.
                SpeedCameraAlerts.alerter.elsewhere = id -> false;
                if (free == null || !cruise(NativeCameraEvents.get(free, "a"), app)) {
                    cruise.clear();
                    SpeedCameraAlerts.cruising(false);
                    clear();
                }
                return;
            }
            RoadReports.driving(optional(NativeCameraEvents.get(guidance, "a"), "h"));
            RoadQuestions.navigating(true);
            SpeedCameraAlerts.cruising(false);
            Set<String> elsewhere = NativeCameraEvents.elsewhere(NativeCameraEvents.get(progress, "b"));
            SpeedCameraAlerts.alerter.elsewhere = elsewhere::contains;
            boolean cameras = ManagerSettings.speedCameras(app), enforcement = ManagerSettings.techEnforcement(app);
            RouteZones through = cameras ? NativeCameraEvents.zones(NativeCameraEvents.get(progress, "b")) : null;
            if (!(boolean) NativeCameraEvents.get(progress, "q")) {
                // Off the route. A zone goes on until there is another.
                synchronized (ahead) {
                    ahead.clear();
                    zone(through, Double.NaN, app);
                    speeding(speed(NativeCameraEvents.get(guidance, "a")));
                }
                onRoute = Collections.emptyList();
                show();
                return;
            }
            List<CameraAhead.Item> items = NativeCameraEvents.items(NativeCameraEvents.get(progress, "b"));
            if (!cameras || !enforcement) {
                // Switched off on the way, while the route still has them.
                items = new ArrayList<>(items);
                items.removeIf(i -> !i.place.wanted(cameras, enforcement));
            }
            double at = ((Number) NativeCameraEvents.call(progress, "b")).doubleValue();
            double speed = speed(NativeCameraEvents.get(guidance, "a"));
            near = new Near(items, at, speed, since(NativeCameraEvents.get(guidance, "a")));
            synchronized (ahead) {
                ahead.update(items, at, speed);
                if (ahead.passed) {
                    Log.i(TAG, "camera passed");
                    SpeedCameraAlerts.passed();
                    RoadQuestions.passed(ahead.behind(), items, at);
                }
                zone(through, at, app);
                speeding(speed);
            }
            reached = at;
            onRoute = items;
            show();
        } catch (Throwable t) {
            clear();
            warn("progress not read", t);
        }
    }

    /** Without a destination, being [at] (ajua). Whether there is to be anything then. */
    private static boolean cruise(Object at, Context app) throws ReflectiveOperationException {
        if (at != null) RoadReports.driving(optional(at, "h"));
        if (at == null || !ManagerSettings.cruiseInCar(app) || !CarConnection.projecting(app, SystemClock.elapsedRealtime())) return false;
        if (!ManagerSettings.speedCameras(app) && !ManagerSettings.techEnforcement(app)) return false;
        SpeedCameraAlerts.cruising(true);
        synchronized (ahead) {
            // Both screens tell it the same.
            if (at == cruisedAt.get()) return true;
            cruisedAt = new WeakReference<>(at);
        }
        cruise(((Number) NativeCameraEvents.get(at, "c")).doubleValue(), ((Number) NativeCameraEvents.get(at, "d")).doubleValue(), speed(at), optional(at, "h"), since(at), app);
        tellInCar(app);
        return true;
    }

    /** The same on the phone, which Maps tells nothing of where it is. [speed] in m/s and [heading] in degrees, or NaN. On the main thread. */
    static void cruiseOnPhone(double lat, double lng, double speed, double heading, long since, Context app) {
        try {
            // It may have ended meanwhile.
            if (!SpeedCameraAlerts.phoneOnly()) return;
            cruise(lat, lng, speed, heading, since, app);
            tellOnPhone(app);
            PhoneCruise.driving(speed * 3.6);
        } catch (Throwable t) {
            warn("no alerts on the phone", t);
        }
    }

    /** Nothing warns on the phone any more without a destination. On the main thread. */
    static void phoneOver() {
        try {
            Context app = NativeCameraEvents.application();
            if (app != null) CruiseNotice.hide(app);
            if (SpeedCameraAlerts.navigating() || SpeedCameraAlerts.cruisingInCar()) return;
            cruise.clear();
            clear();
        } catch (Throwable t) {
            warn("alerts on the phone not ended", t);
        }
    }

    /** The camera last announced without a destination, or "", and when. */
    private static String toldOf = "";
    private static long toldAt;
    /** So near, it would be read as 0. */
    private static final int HERE_M = 5;

    /**
     * The first sound for the [camera] is to be heard now, and there is no destination: the card comes with it. It may be
     * the next position that has it ahead.
     */
    static void announced(String camera, Context app) {
        synchronized (ahead) {
            toldOf = camera;
            toldAt = SystemClock.elapsedRealtime();
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (SpeedCameraAlerts.phoneOnly()) tellOnPhone(app); else if (SpeedCameraAlerts.cruisingInCar()) tellInCar(app);
            } catch (Throwable t) {
                warn("no card", t);
            }
        });
    }

    private static void tellOnPhone(Context app) {
        CruiseAlert.Text text = told(false, app);
        if (text == null) CruiseNotice.hide(app); else CruiseNotice.show(app, text, NativeCameraEvents.chinese());
    }

    /** What is to be read of that now, or null. [brief] if the card stays no longer than one of Maps' own. */
    private static CruiseAlert.Text told(boolean brief, Context app) {
        String of;
        synchronized (ahead) {
            if (toldOf.isEmpty() || brief && SystemClock.elapsedRealtime() - toldAt > NativeCameraEvents.CARD_SECONDS * 1000L) return null;
            of = toldOf;
        }
        CameraAhead.Item item = ahead(of);
        return item == null || item.metres < HERE_M ? null : CruiseAlert.text(item, item.metres, app, NativeCameraEvents.chinese());
    }

    private static void tellInCar(Context app) { CameraAheadView.tell(told(true, app)); }

    private static void cruise(double lat, double lng, double speed, double towards, long since, Context app) {
        boolean speedCameras = ManagerSettings.speedCameras(app), enforcement = ManagerSettings.techEnforcement(app);
        Points all = PointsStore.get(app);
        synchronized (ahead) {
            List<CameraAhead.Item> items = cruise.update(
                    speedCameras ? SpeedCameraAlerts.listed(all, false) : null, enforcement ? SpeedCameraAlerts.listed(all, true) : null,
                    speedCameras && all != null ? all.zones : null, lat, lng, speed, towards, SystemClock.elapsedRealtime());
            near = new Near(items, cruise.driven, speed, since);
            ahead.update(items, cruise.driven, speed);
            if (ahead.passed) {
                Log.i(TAG, "camera passed without a route");
                SpeedCameraAlerts.passed();
            }
            zone(() -> zones.cruise(cruise.zone, cruise.driven, SystemClock.elapsedRealtime()), app);
            speeding(speed);
        }
        onRoute = Collections.emptyList();
        show();
    }

    private static void clear() {
        RoadQuestions.navigating(false);
        CameraAheadView.tell(null);
        synchronized (ahead) {
            ahead.clear();
            zones.clear();
            entered(null, null);
            speeding(Double.NaN);
        }
        onRoute = Collections.emptyList();
        near = new Near(Collections.emptyList(), 0, 0, 0);
        show();
    }

    private static final class Near {
        final List<CameraAhead.Item> items;
        private final double at, speed;
        private final long since;

        /** [at] metres, going [speed] m/s or NaN, when it was [since] on the clock that goes on in sleep. */
        Near(List<CameraAhead.Item> items, double at, double speed, long since) {
            this.items = items; this.at = at; this.speed = speed; this.since = since;
        }

        /** Where one is by now: the positions come once a second. */
        double now() { return at + Sentences.driven(speed, SystemClock.elapsedRealtime() - since); }
    }

    /** The place ahead that this camera is part of, with the metres to it, or null. */
    static CameraAhead.Item ahead(String camera) {
        Near now = near;
        double at = now.now();
        for (CameraAhead.Item i : now.items) {
            if (i.metres <= at || i.place.end || !i.place.ids().contains(camera)) continue;
            return new CameraAhead.Item(i.id, (int) (i.metres - at), i.place);
        }
        return null;
    }

    /** The average speed zones of a route, [at] metres on it or NaN. */
    private static void zone(RouteZones through, double at, Context app) {
        zone(() -> zones.follow(through, at, SystemClock.elapsedRealtime()), app);
    }

    private static void zone(Supplier<RouteZones.Match> follow, Context app) {
        try {
            RouteZones.Match left = follow.get();
            entered(zones.inside == null ? null : zones.inside.match, app);
            if (left != null) {
                Log.i(TAG, "zone passed");
                SpeedCameraAlerts.zoneLeft(zones.ended != null && zones.ended.sure ? zones.ended.average : Sentences.UNKNOWN);
                main.removeCallbacks(expired);
                main.postDelayed(expired, ZoneWatch.ENDED_MS + 50);
            }
            if (zones.entered) {
                opened[0] = opened[1] = null;
                Log.i(TAG, "zone entered");
                SpeedCameraAlerts.zoneEntered(zones.inside.match.zone.limit);
            }
        } catch (Throwable t) {
            zones.clear();
            entered(null, null);
            warn("zone not followed", t);
        }
    }

    private static void entered(RouteZones.Match zone, Context app) {
        if (zone == driven) return;
        driven = zone;
        NativeCameraEvents.inside(zone, app);
    }

    /** What a zone came to goes on time, also when nothing comes from Maps. */
    private static final Runnable expired = () -> {
        synchronized (ahead) {
            if (!zones.expire(SystemClock.elapsedRealtime())) return;
        }
        show();
    };

    /** Only while holding [ahead]. */
    private static CameraBoard shown() { return new CameraBoard(ahead, zones, NativeCameraEvents.chinese()); }

    /** Tells how fast it is where a limit applies, for the tone. In a zone each camera that is announced counts as well. */
    private static void speeding(double speed) {
        ZoneWatch.Inside in = zones.inside;
        // The same all through the zone, also when Maps has a new route.
        long zone = in == null ? 0 : -1 - (in.match.zone.id.hashCode() & 0xFFFFFFFFL);
        long at = zone == 0 || ahead.announced && ahead.limitOf() != 0 ? ahead.limitOf() : zone;
        SpeedCameraAlerts.average(in != null && in.sure && in.over ? in.average : Sentences.UNKNOWN, in == null ? 0 : in.match.zone.limit);
        SpeedCameraAlerts.speeding(at, CameraBoard.sign(ahead, zones), speed);
    }

    /** Badge and card follow the marker on the map, which takes a moment, so that all say the same. */
    private static void show() {
        if (!remark()) badge();
    }

    private static void badge() {
        CameraBoard board;
        synchronized (ahead) { board = shown(); }
        int car = roadInCar, limit = Math.max(0, board.limit);
        CameraAheadView.show(board.zone, board.camera, board.average, new int[] {road < 0 ? limit : 0, car < 0 ? limit : 0},
                new int[] {road < 0 ? limit : road, car < 0 ? limit : car});
        try {
            refresh(onRoute, reached);
        } catch (Throwable t) {
            warn("distance on the card not renewed", t);
        }
    }

    /** In m/s, from Maps' location (ajua), or NaN. */
    private static double speed(Object location) throws ReflectiveOperationException {
        return optional(location, "j");
    }

    /** When one was at a [location] (ajua), which Maps tells only some time later. */
    private static long since(Object location) {
        long now = SystemClock.elapsedRealtime();
        try {
            long then = (long) NativeCameraEvents.call(NativeCameraEvents.get(location, "l"), "toMillis");
            return then > now || then < now - 10_000 ? now : then;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return now;
        }
    }

    static double optional(Object location, String field) throws ReflectiveOperationException {
        Object value = location == null ? null : NativeCameraEvents.get(location, field);
        if (value == null || !(boolean) NativeCameraEvents.call(value, "isPresent")) return Double.NaN;
        return (double) NativeCameraEvents.call(value, "getAsDouble");
    }

    /**
     * The speed limit a speedometer ([setter], ayex) is to show, in [unit] (cjnr): the road's if Maps knows it, [maps]
     * being -1 otherwise. In the car it is then that of the camera ahead, unless CameraAheadView shows that, as on the phone.
     */
    public static int limit(Object setter, int maps, Object unit) {
        try {
            Object speedometer = NativeCameraEvents.declared(setter, "a").get(setter);
            boolean phone = NativeCameraEvents.get(speedometer, "d") == Class.forName("cpws").getField("cF").get(null);
            boolean miles = unit instanceof Enum && ((Enum<?>) unit).name().equals("MILES");
            if (phone) road = miles ? -1 : maps;
            else roadInCar = miles ? -1 : maps;
            if (phone || maps >= 0 || miles) return maps;
            int ours;
            synchronized (ahead) { ours = shown().limit; }
            return CameraAheadView.signsInCar(ours) ? maps : ours;
        } catch (Throwable t) {
            return maps;
        }
    }

    /** The layout of limit and speed (biaq) with the next camera on top, on the phone's screen. */
    public static Object above(Object layout) { return above(layout, CameraAheadView.class); }

    /** And the one on the car's. */
    public static Object aboveInCar(Object layout) { return above(layout, CameraAheadView.InCar.class); }

    private static Object above(Object layout, Class<? extends View> view) {
        try {
            Class<?> part = Class.forName("biaw"), box = Class.forName("biao"), style = Class.forName("bfsd");
            Object wrap = style.getMethod("bu", Integer.class).invoke(null, -2), high = style.getMethod("bf", Integer.class).invoke(null, -2);
            Object clip = style.getMethod("ad", Boolean.class).invoke(null, false), pad = style.getMethod("af", Boolean.class).invoke(null, false);
            Object vertical = style.getMethod("bR", Integer.class).invoke(null, LinearLayout.VERTICAL);
            Object next = make(box, part, view, wrap, high);
            return make(box, part, LinearLayout.class, wrap, high, vertical, clip, pad, next, layout);
        } catch (Throwable t) {
            warn("no place for the next camera", t);
            return layout;
        }
    }

    private static Object make(Class<?> box, Class<?> part, Class<? extends View> view, Object... parts) throws ReflectiveOperationException {
        Object array = Array.newInstance(part, parts.length);
        for (int i = 0; i < parts.length; i++) Array.set(array, i, parts[i]);
        return box.getConstructor(Class.class, array.getClass()).newInstance(view, array);
    }

    // ---- on the map ------------------------------------------------------------------------

    /** An event of ours on the map. */
    private static final class Marker {
        final long id;
        /** The label's contents (bkhz), what makes empty ones (aiob), and what it looks like. */
        Object label;
        final Object maker;
        /** Whether it is on the car's screen, and there whether by night and how many pixels a dp has: all as [maker] has it. */
        final boolean car, dark;
        final float density;
        final CameraPlace place;
        Look look;
        /** Where it is on the screen, or null when that is not known. */
        Sight sight;
        /** Whether its text is left out, being under the speed or past the edge of the screen. */
        boolean covered;
        /** The next step of what is moving on it. */
        Runnable again = () -> {};
        /** Whether Maps has it on the screen, as of the last look. */
        boolean shown;
        /** Whether it goes by the rules of its own place alone, and takes none of those Maps has for its group. */
        boolean single;
        /** Whether it is on its way from one look to the next, and is left alone until it is there. */
        boolean moving;
        /** What its label shows, at the end of a zone. */
        Film film;

        Marker(long id, CameraPlace place, Object label, Object maker) throws ReflectiveOperationException {
            this.id = id; this.place = place; this.label = label; this.maker = maker;
            car = NativeCameraEvents.declared(maker, "g").getBoolean(maker);
            dark = NativeCameraEvents.declared(maker, "f").getBoolean(maker);
            Context screen = car ? (Context) NativeCameraEvents.declared(maker, "c").get(maker) : null;
            density = screen == null ? density() : screen.getResources().getDisplayMetrics().density * CAR_SIZE;
            look = look(this);
        }
    }

    /** What there is on a marker: a text, or none for the icon alone; at the end of a zone which of its states it is in. */
    private static final class Look {
        final String text;
        final ZoneEndMark mark;
        final boolean dark;

        Look(String text, ZoneEndMark mark, boolean dark) {
            this.text = text; this.mark = mark; this.dark = dark;
        }

        @Override public boolean equals(Object other) {
            return other instanceof Look && ((Look) other).text.equals(text) && ((Look) other).mark == mark && ((Look) other).dark == dark;
        }

        @Override public int hashCode() { return text.hashCode(); }
    }

    /**
     * Maps' own rule for whether enough of a label can be seen (bkde), which works out where on the screen the label is:
     * that is kept here. Called for each marker whenever the map moves.
     */
    private static final class Sight implements InvocationHandler {
        private final Object rule;
        private final Field label;
        private Field[] sides;
        private final Marker marker;
        /** Left, top, right and bottom in the window, or null. */
        volatile float[] at;
        /** How much of it is past the edge or under what Maps has on the map, like the next turn, of 1. */
        volatile float hidden = 1;

        Sight(Marker marker) throws ReflectiveOperationException {
            this.marker = marker;
            rule = Class.forName("bkde").getConstructor().newInstance();
            label = NativeCameraEvents.declared(rule, "b");
        }

        Object rule() throws ReflectiveOperationException {
            Class<?> type = Class.forName("bkdd");
            return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, this);
        }

        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                return method.getName().equals("equals") ? proxy == args[0] : method.getName().equals("hashCode") ? (Object) System.identityHashCode(proxy) : "Sight";
            }
            try {
                // Out of sight until it is on its own, so that it never takes the place of a camera in the group.
                if (marker.place.end && !marker.single) return 1f;
                Object hidden = method.invoke(rule, args);
                Object box = label.get(rule);
                if (sides == null) {
                    sides = new Field[] {box.getClass().getField("a"), box.getClass().getField("b"), box.getClass().getField("c"), box.getClass().getField("d")};
                }
                float[] now = new float[4];
                for (int i = 0; i < 4; i++) now[i] = sides[i].getFloat(box);
                at = now;
                this.hidden = (float) hidden;
                return hidden;
            } catch (Throwable t) {
                warn("place of a marker not known", t);
                return 0f;
            }
        }
    }

    /**
     * What moves the marker at the end of a zone. A label has all the pictures of a movement beside each other, and a
     * layout for each with that one alone, at the place of the first. Given another layout Maps draws the same label with
     * that: this is how it puts its own on the other side of a place. There is no second label then to be seen.
     */
    private static final class Film {
        final List<Bitmap> pictures;
        final int steps;
        /** By step, once Maps has measured the label. */
        final List<Object> layouts = new ArrayList<>();
        int now;
        /** How much of a picture's width is taken while it moves and by the last one; and that width as Maps measures. */
        private final float most, last;
        private float whole;

        Film(Marker marker, String from, Look to, int steps) {
            pictures = NativeCameraIcons.ends(from, to.text, NativeCameraIcons.words(true, NativeCameraEvents.chinese()), steps, marker.density, to.dark);
            this.steps = steps;
            float all = pictures.get(0).getWidth(), first = NativeCameraIcons.wide(from, marker.density) / all;
            last = Math.min(1, NativeCameraIcons.wide(to.text, marker.density) / all);
            most = Math.min(1, Math.max(first, last));
        }

        /** How much width Maps is to keep for it now. */
        float wide() { return whole * (now == steps - 1 ? last : most); }

        /** Takes the measured [layout] (ciup) apart, which is [high]. */
        void cut(Object layout, float high) throws ReflectiveOperationException {
            List<?> parts = (List<?>) NativeCameraEvents.get(layout, "f");
            if (parts.size() != steps) throw new IllegalStateException(parts.size() + " parts for " + steps + " pictures");
            float[] across = new float[steps];
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < steps; i++) {
                across[i] = across(parts.get(i));
                order.add(i);
            }
            // The first picture is the one furthest left; Maps has them the other way round in its list.
            Collections.sort(order, (a, b) -> Float.compare(across[a], across[b]));
            layouts.clear();
            for (int i : order) layouts.add(moved(layout, i, across[i] - across[order.get(0)]));
            Object size = NativeCameraEvents.get(NativeCameraEvents.get(parts.get(0), "e"), "d");
            whole = (float) NativeCameraEvents.get(size, "c") * high / (float) NativeCameraEvents.get(size, "d");
        }

        private static float across(Object part) throws ReflectiveOperationException {
            return (float) NativeCameraEvents.get(NativeCameraEvents.get(NativeCameraEvents.get(part, "e"), "c"), "c");
        }
    }

    /** By their labels (bkia): Maps may measure those again at any time. */
    private static final Map<Object, Film> films = Collections.synchronizedMap(new WeakHashMap<>());
    /** Whether the marker at the end of a zone moves. Once that has failed it goes from one look to the next in one step. */
    private static volatile boolean moves = true;
    /**
     * Pictures of a movement. And how long Maps may take to draw a label it says it shows, or to be done with one that
     * was taken away: its native renderer had neither the old nor the new one for a moment.
     */
    private static final int STEPS = 24, SETTLES_MS = 120;

    /** The end of which zone has opened on the phone's screen and on the car's, and when. */
    private static final String[] opened = new String[2];
    /** For how long it could be seen since, and when it was last looked at: out of sight, its time stands still. */
    private static final long[] openFor = new long[2], lookedAt = new long[2];
    /** So often it is looked whether its text still fits. */
    private static final int FIT_MS = 160;
    /** In dp: so far from the speed a text is left out, and comes back. */
    private static final int CLEAR_DP = 4, CLEAR_AGAIN_DP = 20;
    /** Less than this of a marker is its shadow and rounding. */
    private static final float HIDDEN = 0.05f;
    /** And if more than this is, not even the flag of an open one can be seen. */
    private static final float GONE = 0.85f;

    /** The one mark() was last asked for, until its label is made. */
    private static final ThreadLocal<Marker> marking = new ThreadLocal<>();
    /** By their labels (blid), as long as Maps has those. */
    private static final Map<Object, Marker> markers = new WeakHashMap<>();
    private static final Handler main = new Handler(Looper.getMainLooper());
    /** Their labels on the map (bkia), which have their icon on the place itself. */
    private static final Set<Object> callouts = Collections.newSetFromMap(new WeakHashMap<>());
    private static final int REPLACED_MS = 400, UNMOVED_MS = 1500, LOOK_MS = 40;

    /**
     * The [label] (bkhz) [maker] (aiob) has just filled in for an event (cjqg): for ours a round icon and nothing
     * around it, or for the next one that and how far it is.
     */
    public static void mark(Object maker, Object label, Object event) {
        try {
            marking.remove();
            long id = event == null ? 0 : NativeCameraEvents.id(event);
            CameraPlace place = id == 0 ? null : NativeCameraEvents.placeOf(id);
            if (place == null) return;
            Marker marker = new Marker(id, place, label, maker);
            fill(label, pictures(marker, marker.look));
            marking.set(marker);
        } catch (Throwable t) {
            warn("icon left as it is", t);
        }
    }

    /**
     * What is to be on this marker now: on that of the next camera how far it is, at the start of a zone what it is, at
     * its end how far that has opened.
     */
    private static Look look(Marker marker) {
        synchronized (ahead) {
            boolean dark = marker.car ? marker.dark : CameraAheadView.dark, chinese = NativeCameraEvents.chinese();
            if (marker.place.end) return end(marker, dark, chinese);
            String text;
            if (marker.place.zone != null) {
                text = NativeCameraIcons.words(false, chinese);
            } else {
                boolean plain = ahead.next == null || ahead.next.id != marker.id
                        || marker.car && ahead.distance < BADGE_METRES && CameraAheadView.badgeInCar(ahead.next.place.kind == CameraPlace.Kind.ZONE && zones.inside == null && zones.ended == null);
                text = plain ? "" : CameraAhead.text(ahead.distance, chinese);
            }
            // On the phone the markers of cameras stay as they have always been.
            if (!text.isEmpty() && (marker.car || marker.place.zone != null) && covered(marker, text)) text = "";
            return new Look(text, ZoneEndMark.CLOSED, dark);
        }
    }

    private static Look end(Marker marker, boolean dark, boolean chinese) {
        ZoneWatch.Inside in = zones.inside;
        String zone = marker.place.zone.zone.id;
        int screen = marker.car ? 1 : 0;
        Look closed = new Look("", ZoneEndMark.CLOSED, dark);
        if (in == null || !in.match.zone.id.equals(zone)) return closed;
        String words = NativeCameraIcons.words(true, chinese);
        boolean covered = covered(marker, words);
        long now = SystemClock.elapsedRealtime();
        if (!zone.equals(opened[screen])) {
            if (covered || !seen(marker)) return closed;
            opened[screen] = zone;
            openFor[screen] = moves ? -ZoneEndMark.BEGINS_MS - ZoneEndMark.MOVING_MS : 0;
            lookedAt[screen] = now;
            Log.i(TAG, "zone end opens" + (marker.car ? " in the car" : "") + " at " + Arrays.toString(marker.sight.at));
        } else if (!covered && marker.shown && marker.sight.hidden < 0.5f) {
            // Maps may have another label for the same place, which it does not show.
            openFor[screen] += Math.min(now - lookedAt[screen], 2 * FIT_MS);
            lookedAt[screen] = now;
        }
        // Out of sight it closes, as it may come back where there is no room for a text.
        if (covered || marker.sight == null || marker.sight.hidden > GONE) return closed;
        ZoneEndMark mark = ZoneEndMark.at(openFor[screen]);
        return new Look(mark == ZoneEndMark.DISTANCE ? CameraAhead.text(in.remaining, chinese) : words, mark, dark);
    }

    /** Whether its icon is on the screen with nothing over it, by where Maps has just placed it. */
    private static boolean seen(Marker marker) {
        float[] at = marker.sight == null ? null : marker.sight.at;
        if (at == null || !marker.shown || marker.sight.hidden > HIDDEN) return false;
        float half = (at[3] - at[1]) / 2, x = at[0] + half, y = at[1] + half;
        float[] speed = CameraAheadView.taken(marker.car);
        float wide = speed != null ? speed[4] : marker.car ? 0 : Resources.getSystem().getDisplayMetrics().widthPixels;
        return x > half && y > half && (wide == 0 || x < wide - half);
    }

    /** Whether [text] on it would be under the speed or past the edge of the screen. */
    private static boolean covered(Marker marker, String text) {
        float[] at = marker.sight == null ? null : marker.sight.at, speed = at == null ? null : CameraAheadView.taken(marker.car);
        if (speed == null) return marker.covered = false;
        float clear = (marker.covered ? CLEAR_AGAIN_DP : CLEAR_DP) * marker.density;
        float left = at[0], right = left + NativeCameraIcons.wide(text, marker.density);
        boolean under = right > speed[0] - clear && left < speed[2] + clear && at[3] > speed[1] - clear && at[1] < speed[3] + clear;
        return marker.covered = under || right > speed[4] - (marker.covered ? clear : 0);
    }

    private static Bitmap picture(Marker marker, Look look) {
        CameraPlace place = marker.place;
        boolean chinese = NativeCameraEvents.chinese();
        if (place.end) {
            return NativeCameraIcons.end(look.text, NativeCameraIcons.words(true, chinese), marker.density, look.dark);
        }
        if (place.zone != null) return NativeCameraIcons.start(look.text, marker.density, look.dark);
        return look.text.isEmpty() ? NativeCameraIcons.icon(place.kind, NativeCameraIcons.MARKER_DP, marker.density, true, look.dark)
                : NativeCameraIcons.capsule(place.kind, look.text, marker.density, look.dark);
    }

    /** What the marker is to show one after the other to get to this [look]: at the end of a zone all on the way there. */
    private static List<Bitmap> pictures(Marker marker, Look look) {
        marker.film = null;
        if (!marker.place.end || !moves) return Collections.singletonList(picture(marker, look));
        Look from = marker.look;
        boolean still = !marker.shown || from.dark != look.dark || from.text.equals(look.text) || marker.sight == null || marker.sight.hidden >= 0.5f;
        marker.film = new Film(marker, still ? look.text : from.text, look, still ? 1 : from.mark == look.mark ? 2 : STEPS);
        return marker.film.pictures;
    }

    private static void fill(Object label, List<Bitmap> pictures) throws ReflectiveOperationException {
        Class<?> style = Class.forName("bkhy");
        // With no style, which would be the callout.
        Object group = NativeCameraEvents.call(Class.forName("cikf").getField("a").get(null), "createBuilder");
        for (Bitmap picture : pictures) {
            Object image = Class.forName("bfsd").getMethod("dk", Bitmap.class).invoke(null, picture);
            Object part = method(label, "b", style).invoke(label, image);
            method(group, "ah", part.getClass()).invoke(group, part);
        }
        Object into = method(label, "d").invoke(label), first = NativeCameraEvents.call(group, "build");
        // Everything is made: only now is Maps' own replaced.
        NativeCameraEvents.call(into, "copyOnWrite");
        Object message = NativeCameraEvents.get(into, "instance");
        message.getClass().getField("e").set(message, first);
    }

    /** What makes labels (aiob) for the phone's map, as Maps makes one itself (aamw), or for the car's (tkh). */
    static Object maker(Context context, Object pictures, Object labels, boolean dark, boolean car, Object... rest) throws ReflectiveOperationException {
        for (java.lang.reflect.Constructor<?> c : Class.forName("aiob").getConstructors()) {
            if (c.getParameterTypes().length == 9) return c.newInstance(context, pictures, labels, dark, car, null, rest[0], rest[1], rest[2]);
        }
        throw new NoSuchMethodException("aiob");
    }

    /** Puts [picture] on the map with its middle at a place, whatever is there. Returns what takes it away again (blid), or null if there is no map yet. */
    static Object place(Object maker, Object holder, double lat, double lng, Bitmap picture) throws ReflectiveOperationException {
        Object label = method(maker, "a").invoke(maker);
        if (label == null) return null;
        Class<?> places = Class.forName("bkaz"), side = Class.forName("cigr"), sides = Class.forName("com.google.common.collect.ImmutableList");
        Object place = places.getMethod("F", double.class, double.class).invoke(null, lat, lng), middle = side.getMethod("a", int.class).invoke(null, 1);
        // First as Maps fills in one of its own, which also says where it is, then with our picture alone.
        Object part = method(label, "b", Class.forName("bkhy")).invoke(label, Class.forName("bfsd").getMethod("dk", Bitmap.class).invoke(null, picture));
        method(maker, "i", Class.forName("bkhz"), Class.forName("cnrb"), String.class, String.class, places, Class.forName("cjqg"), Boolean.class)
                .invoke(maker, label, part, null, null, place, null, Boolean.FALSE);
        fill(label, Collections.singletonList(picture));
        // With no rules it is there whatever is around.
        Object rules = Class.forName("bkdp").getConstructor().newInstance();
        Object rule = Class.forName("aiol").getConstructor(places, Float.class, Class.forName("bkdd"), boolean.class).newInstance(place, null, NativeCameraEvents.call(rules, "a"), false);
        Object all = Class.forName("blhy").getMethod("a").invoke(null);
        Object made = method(label, "a").invoke(label);
        // So that its middle is measured too, see [measured].
        synchronized (callouts) { callouts.add(made); }
        method(all, "c", Class.forName("bkia")).invoke(all, made);
        method(all, "f", Class.forName("blhv")).invoke(all, rule);
        all.getClass().getField("h").set(all, place);
        method(all, "i", Class.forName("blhw")).invoke(all, Class.forName("blhw").getField("q").get(null));
        method(all, "g", int.class).invoke(all, 0);
        method(all, "h", sides).invoke(all, sides.getMethod("of", Object.class).invoke(null, middle));
        method(all, "e", side).invoke(all, middle);
        marking.remove();
        Object shown = Class.forName("blid").getConstructor(holder.getClass(), Class.forName("blhy"), Class.forName("aiml"), Class.forName("aimn")).newInstance(holder, method(all, "a").invoke(all), null, null);
        method(shown, "e").invoke(shown);
        return shown;
    }

    /** A label (blid) has been made, [tapped] (aiod) being what a tap on it does, which knows the event. */
    public static void labelled(Object label, Object tapped) {
        Marker marker = marking.get();
        if (marker == null) return;
        try {
            marking.remove();
            Object of = tapped == null ? null : NativeCameraEvents.get(tapped, "a");
            if (of == null || !of.getClass().getName().equals("aioc")) return;
            if (NativeCameraEvents.id(NativeCameraEvents.declared(of, "a").get(of)) != marker.id) return;
            synchronized (markers) { markers.put(label, marker); }
            onTheRoad(marker, label, of);
            if (marker.place.end) follow(label, marker);
        } catch (Throwable t) {
            warn("marker not kept", t);
        }
    }

    /**
     * Maps puts its labels beside the road, not to cover the route. That is a distance on the screen, so seen from
     * further up a marker would seem to be in the next street: ours have their middle on the road where the event
     * (aioc) begins, whatever is there. A group (blic) Maps makes of its labels afterwards asks this rule all the same.
     */
    private static void onTheRoad(Marker marker, Object label, Object event) {
        try {
            Object line = NativeCameraEvents.get(event, "h");
            Object start = method(line, "n", int.class).invoke(line, 0);
            Class<?> side = Class.forName("cigr"), sides = Class.forName("com.google.common.collect.ImmutableList");
            Object middle = side.getMethod("a", int.class).invoke(null, 1);
            // All that counts is that a tenth of it can be seen (bkde): out of sight it would take the place of another
            // one, as Maps shows only so many.
            Object rules = Class.forName("bkdp").getConstructor().newInstance();
            method(rules, "b", int.class, Class.forName("bkdd"), float.class)
                    .invoke(rules, 0, (marker.sight = new Sight(marker)).rule(), 0.9f);
            Object inSight = NativeCameraEvents.call(rules, "a");
            Object rule = Class.forName("aiol").getConstructor(start.getClass(), Float.class, Class.forName("bkdd"), boolean.class)
                    .newInstance(start, null, inSight, false);
            Object change = Class.forName("blhx").getConstructor(Class.forName("blhy")).newInstance(NativeCameraEvents.get(label, "a"));
            method(change, "f", Class.forName("blhv")).invoke(change, rule);
            method(change, "h", sides).invoke(change, sides.getMethod("of", Object.class).invoke(null, middle));
            method(change, "e", side).invoke(change, middle);
            Object now = method(change, "a").invoke(change);
            if (marker.film != null) films.put(NativeCameraEvents.get(now, "a"), marker.film);
            synchronized (callouts) { callouts.add(NativeCameraEvents.get(now, "a")); }
            NativeCameraEvents.declared(label, "a").set(label, now);
        } catch (Throwable t) {
            warn("marker left beside the road", t);
        }
    }

    /**
     * Before the layouts of a label (blox or blpa) are read. Maps has measured one for each side of the place, but none
     * on it: for ours that is the one to the right (cigr 3), moved until its first square, the icon, has its middle there.
     */
    public static void measured(Object callout) {
        synchronized (callouts) {
            if (!callouts.contains(callout)) return;
        }
        try {
            // Maps holds the same lock for all it does with them.
            synchronized (callout) {
                Object all = layouts(callout);
                Class<?> side = Class.forName("cigr");
                Object middle = side.getMethod("a", int.class).invoke(null, 1), right = side.getMethod("a", int.class).invoke(null, 3);
                @SuppressWarnings("unchecked") Map<Object, Object> layouts = (Map<Object, Object>) NativeCameraEvents.declared(all, "a").get(all);
                Field sized = NativeCameraEvents.declared(all, "b");
                Object sizes = sized.get(all);
                if (sizes == null || layouts.get(right) == null || layouts.containsKey(middle)) return;

                Map<Object, Object> size = new HashMap<>((Map<?, ?>) NativeCameraEvents.get(sizes, "a"));
                Object of = size.get(right), layout = layouts.get(right);
                Film film = films.get(callout);
                float left = (float) NativeCameraEvents.get(of, "a"), top = (float) NativeCameraEvents.get(of, "b");
                float end = (float) NativeCameraEvents.get(of, "c"), bottom = (float) NativeCameraEvents.get(of, "d"), half = (bottom - top) / 2;
                if (film != null) {
                    film.cut(layout, bottom - top);
                    end = left + film.wide();
                }
                size.put(middle, of.getClass().getConstructor(float.class, float.class, float.class, float.class)
                        .newInstance(left - half, top, end - half, bottom));
                Object moved = film == null ? moved(layout, -1, 0) : film.layouts.get(film.now);
                Object id = NativeCameraEvents.call(callout, "a");
                sized.set(all, sizes.getClass().getMethod("a", id.getClass(), Map.class).invoke(null, id, size));
                layouts.put(middle, moved);
            }
        } catch (Throwable t) {
            synchronized (callouts) { callouts.remove(callout); }
            if (films.containsKey(callout)) moves = false;
            warn("marker has no place on the road", t);
        }
    }

    /**
     * A layout (ciup) with all its parts (cium), or the one that is [only] wanted, further left by half of what it is
     * high and [back].
     */
    private static Object moved(Object layout, int only, float back) throws ReflectiveOperationException {
        Object all = changing(layout), message = NativeCameraEvents.get(all, "instance");
        Class<?> many = Class.forName("cnry");
        Method copy = Class.forName("cnrh").getDeclaredMethod("mutableCopy", many);
        copy.setAccessible(true);
        @SuppressWarnings("unchecked") List<Object> parts = (List<Object>) copy.invoke(null, NativeCameraEvents.get(message, "f"));
        if (only >= 0) parts.subList(only + 1, parts.size()).clear();
        if (only > 0) parts.subList(0, only).clear();
        float top = Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
        for (Object part : parts) {
            Object box = NativeCameraEvents.get(part, "e");
            float y = (float) NativeCameraEvents.get(NativeCameraEvents.get(box, "c"), "d");
            top = Math.min(top, y);
            bottom = Math.max(bottom, y + (float) NativeCameraEvents.get(NativeCameraEvents.get(box, "d"), "d"));
        }
        for (int i = 0; i < parts.size(); i++) {
            Object part = changing(parts.get(i)), into = NativeCameraEvents.get(part, "instance");
            Object box = changing(NativeCameraEvents.get(into, "e")), boxed = NativeCameraEvents.get(box, "instance");
            Object corner = changing(NativeCameraEvents.get(boxed, "c")), at = NativeCameraEvents.get(corner, "instance");
            at.getClass().getField("c").setFloat(at, (float) NativeCameraEvents.get(at, "c") - (bottom - top) / 2 - back);
            at.getClass().getField("b").setInt(at, (int) NativeCameraEvents.get(at, "b") | 1);
            boxed.getClass().getField("c").set(boxed, NativeCameraEvents.call(corner, "build"));
            into.getClass().getField("e").set(into, NativeCameraEvents.call(box, "build"));
            parts.set(i, NativeCameraEvents.call(part, "build"));
        }
        message.getClass().getField("f").set(message, parts);
        return NativeCameraEvents.call(all, "build");
    }

    /** A builder with a copy of this message. */
    private static Object changing(Object message) throws ReflectiveOperationException {
        Object builder = NativeCameraEvents.call(message, "toBuilder");
        NativeCameraEvents.call(builder, "copyOnWrite");
        return builder;
    }

    /** Gives every marker the look it is to have by now; whether a new distance is on its way. */
    private static boolean remark() {
        boolean next = false;
        try {
            Map<Object, Marker> all;
            synchronized (markers) { all = new HashMap<>(markers); }
            for (Map.Entry<Object, Marker> m : all.entrySet()) {
                Marker marker = m.getValue();
                if (marker.place.end) {
                    next |= end(m.getKey(), marker);
                    continue;
                }
                Look look = look(marker);
                if (!look.equals(marker.look) && replace(m.getKey(), marker, look)) next |= !look.text.isEmpty() && marker.place.zone == null;
            }
        } catch (Throwable t) {
            // One failure would be followed by one a second.
            synchronized (markers) { markers.clear(); }
            warn("distance on the map given up", t);
            return false;
        }
        return next;
    }

    /** Whether Maps shows this marker, whose label is in [holder]. */
    private static boolean shows(Object holder) throws ReflectiveOperationException {
        return shows(NativeCameraEvents.declared(holder, "e").get(holder), NativeCameraEvents.call(holder, "a"));
    }

    /** The marker at the end of a zone. Whether a new distance is on its way. */
    private static boolean end(Object holder, Marker marker) throws ReflectiveOperationException {
        // Looked at each time: Maps may make its group only after the label has been seen here without one.
        if (NativeCameraEvents.get(NativeCameraEvents.get(holder, "a"), "b").getClass().getName().equals("blic")) {
            if (!marker.moving) marker.single = replace(holder, marker, marker.look);
            follow(holder, marker);
            return false;
        }
        if (!marker.single) {
            marker.single = true;
            follow(holder, marker);
            return false;
        }
        marker.shown = shows(holder);
        // That has failed since: it gets a label with a single picture.
        if (!moves && marker.film != null && !marker.moving) marker.look = new Look(marker.look.text, null, marker.look.dark);
        Look look = look(marker);
        boolean replaced = !marker.moving && !look.equals(marker.look) && replace(holder, marker, look) && marker.shown && look.mark == ZoneEndMark.DISTANCE;
        follow(holder, marker);
        return replaced;
    }

    /** In the zone its end is looked at again soon: also a new label for it, as Maps makes them for each new route. */
    private static void follow(Object holder, Marker marker) {
        synchronized (ahead) {
            ZoneWatch.Inside in = zones.inside;
            if (in == null || !in.match.zone.id.equals(marker.place.zone.zone.id)) return;
        }
        main.removeCallbacks(marker.again);
        main.postDelayed(marker.again = () -> {
            try {
                synchronized (markers) { if (markers.get(holder) != marker) return; }
                end(holder, marker);
            } catch (Throwable t) {
                warn("end of the zone left as it is", t);
            }
        }, FIT_MS);
    }

    /**
     * Maps cannot change a label, but its own do what this does: take it out, change it and put it in again
     * (blid.d). Here a new one takes its place, and the old one stays on the screen until that is there. One that is to
     * move has the same look as the old one at first.
     */
    private static boolean replace(Object holder, Marker marker, Look look) throws ReflectiveOperationException {
        synchronized (holder) {
            if (NativeCameraEvents.placeOf(marker.id) == null || (boolean) NativeCameraEvents.declared(holder, "c").get(holder)) {
                synchronized (markers) { markers.remove(holder); }
                return false;
            }
            Object fresh = method(marker.maker, "a").invoke(marker.maker);
            if (fresh == null) return false;
            Object before = NativeCameraEvents.call(method(marker.label, "d").invoke(marker.label), "build");
            Object into = method(fresh, "d").invoke(fresh);
            method(into, "mergeFrom", Class.forName("cnrh")).invoke(into, before);
            fill(fresh, pictures(marker, look));
            Object label = method(fresh, "a").invoke(fresh);
            Film film = marker.film;
            boolean moving = film != null && film.steps > 1;
            if (film != null) films.put(label, film);
            synchronized (callouts) { callouts.add(label); }

            Object was = NativeCameraEvents.get(holder, "a"), old = NativeCameraEvents.get(was, "a");
            Object change = Class.forName("blhx").getConstructor(Class.forName("blhy")).newInstance(was);
            method(change, "c", Class.forName("bkia")).invoke(change, label);
            // Maps lets only so many of its labels show and knows them by name (blic): the new one is not among them,
            // and so goes by the rules of its own place alone.
            Object anchor = NativeCameraEvents.get(was, "b");
            if (anchor.getClass().getName().equals("blic")) {
                anchor = ((Map<?, ?>) NativeCameraEvents.declared(anchor, "a").get(anchor)).get(method(old, "a").invoke(old));
                if (anchor == null) {
                    method(label, "d").invoke(label);
                    return false;
                }
                method(change, "f", Class.forName("blhv")).invoke(change, anchor);
            }
            Object now = method(change, "a").invoke(change);
            Object placed = NativeCameraEvents.declared(holder, "e").get(holder), taps = NativeCameraEvents.declared(holder, "d").get(holder);
            synchronized (NativeCameraEvents.declared(placed, "b").get(placed)) {
                ((Map<?, ?>) NativeCameraEvents.declared(placed, "e").get(placed)).remove(method(old, "a").invoke(old));
            }
            NativeCameraEvents.declared(holder, "a").set(holder, now);
            marker.label = fresh;
            marker.look = look;
            method(holder, "e").invoke(holder);
            marker.moving = moving;
            Object id = method(label, "a").invoke(label);
            drop(old, taps, placed, id, moving ? UNMOVED_MS : REPLACED_MS, !moving ? null : () -> play(film, label, placed, id, marker));
            return true;
        }
    }

    /** Moves a marker: its [label] goes through the pictures of its [film], one for each frame of the screen at most. */
    private static void play(Film film, Object label, Object placed, Object id, Marker marker) {
        Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
            private long began, last, longest;
            private int turned;

            @Override public void doFrame(long now) {
                try {
                    if (began == 0) began = last = now;
                    int step = film.steps == 2 ? 1 : ZoneEndMark.step((now - began) / 1000000, film.steps);
                    if (step != film.now) {
                        turn(film, step, label, placed, id);
                        if (turned++ == 0) badge();
                        longest = Math.max(longest, now - last);
                        last = now;
                    }
                    if (step < film.steps - 1) {
                        Choreographer.getInstance().postFrameCallback(this);
                        return;
                    }
                    if (film.steps > 2) {
                        Log.i(TAG, "zone end moved" + (marker.car ? " in the car: " : ": ") + turned + " steps in " + (now - began) / 1000000
                                + " ms, " + longest / 1000000 + " ms at most between two");
                    }
                } catch (Throwable t) {
                    moves = false;
                    badge();
                    warn("zone end does not move", t);
                }
                marker.moving = false;
            }
        });
    }

    /** Has Maps draw [label] with the picture of this [step]. */
    private static void turn(Film film, int step, Object label, Object placed, Object id) throws ReflectiveOperationException {
        synchronized (label) {
            film.now = step;
            // Not measured yet, which is done beside this: it begins with that picture then.
            if (film.layouts.isEmpty()) return;
            Object all = layouts(label), middle = Class.forName("cigr").getMethod("a", int.class).invoke(null, 1);
            @SuppressWarnings("unchecked") Map<Object, Object> layouts = (Map<Object, Object>) NativeCameraEvents.declared(all, "a").get(all);
            layouts.put(middle, film.layouts.get(step));
            if (step == film.steps - 1) {
                Field sized = NativeCameraEvents.declared(all, "b");
                Object sizes = sized.get(all);
                Map<Object, Object> size = new HashMap<>((Map<?, ?>) NativeCameraEvents.get(sizes, "a"));
                Object of = size.get(middle);
                float left = (float) NativeCameraEvents.get(of, "a");
                size.put(middle, of.getClass().getConstructor(float.class, float.class, float.class, float.class)
                        .newInstance(left, NativeCameraEvents.get(of, "b"), left + film.wide(), NativeCameraEvents.get(of, "d")));
                sized.set(all, sizes.getClass().getMethod("a", id.getClass(), Map.class).invoke(null, id, size));
            }
            NativeCameraEvents.declared(all, "c").setBoolean(all, true);
        }
        // Maps does the rest when it next places its labels: this is the same at once.
        Object at, up, side;
        synchronized (NativeCameraEvents.declared(placed, "b").get(placed)) {
            Object place = ((Map<?, ?>) NativeCameraEvents.declared(placed, "e").get(placed)).get(id);
            if (place == null || !(boolean) NativeCameraEvents.get(place, "f")) return;
            at = NativeCameraEvents.call(NativeCameraEvents.get(place, "b"), "v");
            up = NativeCameraEvents.get(place, "d");
            side = NativeCameraEvents.get(place, "e");
        }
        if (side == null) return;
        Class.forName("bkia").getMethod("f", at.getClass(), Float.class, side.getClass()).invoke(label, at, up, side);
    }

    /** What a label (blox or blpa) keeps its layouts in (bloz). */
    private static Object layouts(Object label) throws ReflectiveOperationException {
        for (Field f : label.getClass().getDeclaredFields()) {
            if (f.getType().getName().equals("bloz")) return NativeCameraEvents.declared(label, f.getName()).get(label);
        }
        throw new NoSuchFieldException("bloz in " + label.getClass().getName());
    }

    /**
     * Takes the [old] label away as soon as the [next] one shows, or after [wait] ms if that does not. [then] is what
     * goes on afterwards, if anything does: then both look the same, and there is time.
     */
    private static void drop(Object old, Object taps, Object placed, Object next, int wait, Runnable then) {
        main.postDelayed(() -> {
            try {
                if (wait > 0 && !shows(placed, next)) {
                    drop(old, taps, placed, next, wait - LOOK_MS, then);
                    return;
                }
            } catch (Throwable t) {
                warn("not known whether the marker shows", t);
            }
            if (then == null) {
                badge();
                away(old, taps);
            } else {
                main.postDelayed(() -> away(old, taps), SETTLES_MS);
                main.postDelayed(then, 2 * SETTLES_MS);
            }
        }, LOOK_MS);
    }

    private static void away(Object label, Object taps) {
        try {
            method(label, "d").invoke(label);
            if (taps != null) method(taps, "a", Class.forName("bkia")).invoke(taps, label);
        } catch (Throwable t) {
            warn("old marker left", t);
        }
    }

    private static boolean shows(Object placed, Object id) throws ReflectiveOperationException {
        synchronized (NativeCameraEvents.declared(placed, "b").get(placed)) {
            Object place = ((Map<?, ?>) NativeCameraEvents.declared(placed, "e").get(placed)).get(id);
            return place != null && (boolean) NativeCameraEvents.get(place, "f");
        }
    }

    // ---- the card --------------------------------------------------------------------------

    /** Whether the card for an announcement (bmra) is to be the newer, flat one Maps has: for ours always. */
    public static boolean flat(Object announcement, boolean maps) {
        try {
            return maps || CameraEvents.ours((long) NativeCameraEvents.get(announcement, "a"));
        } catch (Throwable t) {
            return maps;
        }
    }

    /** What such a card shows (bngb), just made for an announcement (bmra). */
    public static void card(Object contents, Object announcement) {
        try {
            long id = (long) NativeCameraEvents.get(announcement, "a");
            CameraPlace place = NativeCameraEvents.placeOf(id);
            if (place == null) return;
            // Every line but the title and one.
            for (String name : new String[] {"m", "n", "o", "r", "s", "t", "u"}) NativeCameraEvents.declared(contents, name).set(contents, null);
            NativeCameraEvents.declared(contents, "l").set(contents, fitted(titled(id, place)));
            cards.put(contents, id);
            int metres;
            synchronized (ahead) {
                metres = ahead.next != null && ahead.next.id == id ? ahead.distance : 0;
            }
            line(contents, id, place, metres);
            picture(contents);
        } catch (Throwable t) {
            warn("card left as it is", t);
        }
    }

    /** The title a card (bngb) is to get: Maps makes it "nearby" or "ahead" of what it was, and ours stays. */
    public static CharSequence title(Object contents, CharSequence maps) {
        try {
            Long id = cards.get(contents);
            CameraPlace place = id == null ? null : NativeCameraEvents.placeOf(id);
            return place == null ? maps : fitted(titled(id, place));
        } catch (Throwable t) {
            return maps;
        }
    }

    private static String titled(long id, CameraPlace place) {
        boolean chinese = NativeCameraEvents.chinese();
        return RoadQuestions.about(id) ? RoadQuestions.title(place, chinese) : place.title(chinese);
    }

    /** A title as large as Maps has it, or if that takes two lines, somewhat smaller. */
    static CharSequence fitted(String title) {
        DisplayMetrics screen = Resources.getSystem().getDisplayMetrics();
        TextPaint paint = new TextPaint();
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(TITLE_SP * screen.scaledDensity);
        // Where the card is as wide as the screen; otherwise, on its side, it is about half of it.
        float room = (screen.widthPixels > screen.heightPixels ? screen.widthPixels / 2f : screen.widthPixels) - BESIDE_TITLE_DP * screen.density;
        float size = room / paint.measureText(title);
        if (size >= 1) return title;
        SpannableString smaller = new SpannableString(title);
        smaller.setSpan(new RelativeSizeSpan(size < SMALLEST_TITLE ? Math.min(TWO_LINE_TITLE, size * TWO_LINES) : size), 0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return smaller;
    }

    /** The picture of a card (bngb) has been loaded: ours stays. */
    public static void picture(Object contents) {
        try {
            Long id = cards.get(contents);
            CameraPlace place = id == null ? null : NativeCameraEvents.placeOf(id);
            if (place == null) return;
            Bitmap icon = NativeCameraIcons.icon(place.kind, NativeCameraIcons.CARD_DP, density(), false, CameraAheadView.dark);
            Class<?> drawable = Class.forName("bifc");
            Object image = Class.forName("bfry").getMethod("be", Bitmap.class).invoke(null, icon);
            contents.getClass().getField("e").set(contents, Class.forName("pay").getConstructor(drawable, drawable).newInstance(image, image));
        } catch (Throwable t) {
            warn("card keeps its picture", t);
        }
    }

    /**
     * The picture (bifc) a card of the older kind (bnax) is given, on the way there: ours if it is for one of ours. The
     * car shows such a card for what cannot be voted on, whatever [flat] says. Unlike the phone's it has its own light
     * and dark, so it gets one for each.
     */
    public static Object olderPicture(Object card, Object maps) {
        try {
            CameraPlace place = NativeCameraEvents.place(NativeCameraEvents.get(card, "s"));
            if (place == null) return maps;
            Class<?> drawable = Class.forName("bifc");
            Method made = Class.forName("bfry").getMethod("be", Bitmap.class);
            return Class.forName("pay").getConstructor(drawable, drawable).newInstance(
                    made.invoke(null, NativeCameraIcons.icon(place.kind, NativeCameraIcons.CARD_DP, density(), false, false)),
                    made.invoke(null, NativeCameraIcons.icon(place.kind, NativeCameraIcons.CARD_DP, density(), false, true)));
        } catch (Throwable t) {
            warn("older card keeps its picture", t);
            return maps;
        }
    }

    private static boolean line(Object contents, long id, CameraPlace place, int metres) throws ReflectiveOperationException {
        boolean chinese = NativeCameraEvents.chinese();
        if (RoadQuestions.about(id)) {
            // The question is all there is to read.
            NativeCameraEvents.declared(contents, "q").set(contents, null);
            return false;
        }
        String away = metres <= 0 ? "" : chinese ? "前方 " + CameraAhead.text(metres, true) + " · " : "In " + CameraAhead.text(metres, false) + " · ";
        String now = away + place.about(chinese);
        if (now.equals(NativeCameraEvents.declared(contents, "q").get(contents))) return false;
        NativeCameraEvents.declared(contents, "q").set(contents, now);
        return true;
    }

    /** The distance on the cards that are up. Only their text changes, by the way Maps itself does that. */
    private static void refresh(List<CameraAhead.Item> items, double at) throws ReflectiveOperationException {
        Map<Object, Long> now;
        synchronized (cards) { now = new IdentityHashMap<>(cards); }
        for (Map.Entry<Object, Long> card : now.entrySet()) refresh(card.getKey(), card.getValue(), items, at);
    }

    private static void refresh(Object contents, long id, List<CameraAhead.Item> items, double at) throws ReflectiveOperationException {
        CameraPlace place = NativeCameraEvents.placeOf(id);
        if (place == null) return;
        int metres = 0;
        for (CameraAhead.Item i : items) if (i.id == id && i.metres > at) metres = (int) (i.metres - at);
        if (!line(contents, id, place, metres)) return;
        Object screen = contents.getClass().getField("a").get(contents);
        method(screen, "a", Class.forName("bhys")).invoke(screen, contents);
    }

    // --------------------------------------------------------------------------------------

    /** Each only once: some of this runs every second. */
    private static void warn(String what, Throwable t) {
        if (warned.add(what)) Log.w(TAG, what, t);
    }

    private static float density() { return Resources.getSystem().getDisplayMetrics().density; }

    private static Method method(Object of, String name, Class<?>... types) throws ReflectiveOperationException {
        Method method = of.getClass().getMethod(name, types);
        method.setAccessible(true);
        return method;
    }
}
