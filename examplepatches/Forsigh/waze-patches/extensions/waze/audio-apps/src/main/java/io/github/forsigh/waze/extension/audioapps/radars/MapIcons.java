package io.github.forsigh.waze.extension.audioapps.radars;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Radarbot's fixed cameras as icons on Waze's own map, for the cameras Waze does not show itself
 * ({@link WazeCameras}). Each icon is the camera's limit sign; a tap shows its type and limit.
 *
 * Waze 5.29 sends everything it puts on a map (search pins, closures, routes...) as one content
 * request through {@code com.waze.map.b.eg.A(be)}, one {@code eg} per map: the phone's and the car's.
 * The patch hands each request to {@link #enhance}, which returns a copy whose marker list also holds
 * the camera icons; Waze then draws them itself, so they move, zoom and take taps like its own pins.
 * The icons cover what each map shows: the map engine reports every move and zoom through
 * {@code WazeMapNativeManager.l(MapVisibleAreaChanged)}, and once the screen leaves the area the icons
 * were built for, a refresher sends the last request again with icons for the new area (Waze only
 * sends content on its own events). Taps come back through the marker's click callback.
 *
 * Everything Waze-side is reflection on 5.29.0.0's shapes; any mismatch turns the icons off for the
 * process and leaves Waze's requests untouched.
 */
public final class MapIcons {
    private static final String TAG = "ForsighRadars";

    /** At most this many icons, nearest to the middle of the screen first. */
    private static final int CAP = 200;
    /**
     * A screen whose diagonal is longer than this is zoomed too far out for camera signs. 60 km
     * keeps city and metro overviews covered; the spacing below keeps wide views sparse.
     */
    private static final double MAX_DIAG_M = 60_000;
    /** The icons cover the visible area grown by this share of its size on every side. */
    private static final double MARGIN = 0.5;
    /**
     * Zoomed out, icons closer than the screen's diagonal divided by this share one spot: only the
     * one nearest the middle stays, so a wide view (a route overview) is not covered in signs.
     */
    private static final double SPACING_DIV = 10;
    /** Zooming in or out by more than this factor builds the icons again. */
    private static final double ZOOM_STEP = 2.5;
    /** Before Waze reports a visible area: icons within this distance of the car. */
    private static final int RADIUS_M = 6000;
    /** A fix older than this places no icons (only before Waze reports a visible area). */
    private static final long FIX_MAX_AGE_MS = 5 * 60_000L;
    /** Before Waze reports a visible area: the icons are sent again once the car moved this far. */
    private static final double REPUSH_MOVE_M = 400;
    private static final long TICK_MS = 500;
    private static final long POPUP_MS = 5_000;
    private static final float BADGE_DP = 34f;

    /** Tag prefix of our markers; the map hands the tag back on a tap. */
    private static final String PREFIX = "radarmod|";
    /** Tag prefix of OpenStreetMap stop-sign markers. */
    private static final String STOP_PREFIX = "stopsign|";
    /** Stop signs stay limited to the closer city view, even though camera signs go wider. */
    private static final double MAX_STOP_DIAG_M = 15_000;
    /** Room kept for stop signs even when camera icons fill the icon cap. */
    private static final int STOP_CAP = 60;

    private static final Object LOCK = new Object();
    private static volatile Handler mainHandler;

    private static Handler main() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    private static volatile boolean broken;
    private static volatile boolean capWarned;
    private static boolean refsReady;
    private static boolean started;
    /** Panel/stop-sign foreground tracking that does not depend on the Speed cameras feed. */
    private static volatile Activity foregroundActivity;
    private static volatile boolean lifecycleHooked;
    /** Set when what the icons show changed (learning, switch): the refresher sends them again. */
    private static volatile boolean dirty = true;

    /** Every map controller seen, with the last content request it was given (null: none yet). */
    private static final Map<Object, Object> requests = new WeakHashMap<>();

    // Reflection, filled once by ensureRefs().
    private static Class<?> cBe, cCb, cAc, cGl;
    private static Constructor<?> kBe, kCb, kAs, kHb, kAj, kEn, kAc, kAm, kBv, kDi, kEl, kLine;
    private static boolean modernMarker;
    private static Method mCbTag;
    /** Waze's polyline style for our lines (com.waze.map.b.em ordinal). */
    private static final int LINE_STYLE = 0; // PreviewPrimary
    private static Object lineStyle;
    /** Each group's lines {latE6, lonE6, ...}, and the map objects built from them (null: build again). */
    private static final HashMap<String, List<int[]>> LINES = new HashMap<>();
    private static volatile List<Object> lineObjects;
    /** Every line object we made, to tell ours from Waze's own in a request. */
    private static final Map<Object, Boolean> OWN_LINES = java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());
    private static Object bdFirst;
    private static Object clickProxy;
    private static Method mBeH, mBeD, mBeE, mBeG, mBeF, mBeB, mBeC, mBeA, mCbE, mAcC, mEgA;
    private static Object[] afValues, akValues, apValues;
    private static int cameraGlyph;

    /**
     * The visible area of each map engine ({@code WazeMapNativeManager}, one per map):
     * {minLat, minLon, maxLat, maxLon} in degrees.
     */
    private static final Map<Object, double[]> areas = new WeakHashMap<>();
    private static volatile Method mNewArea, mViewport, mFullscreen, mLat, mLon;
    private static volatile Method[] mCorners;

    /** Each map controller's engine, once {@link #linkEngines} found it. */
    private static final Map<Object, WeakReference<Object>> engines = new WeakHashMap<>();

    /** Each map controller's icons, as sent last. */
    private static final Map<Object, List<Object>> built = new WeakHashMap<>();
    /** Each engine's box the icons cover: {minLat, minLon, maxLat, maxLon, diagonal m of the screen}. */
    private static final Map<Object, double[]> boxes = new WeakHashMap<>();
    /** Set when every map needs its icons again (learning, switch, data, a new map). */
    private static volatile boolean all = true;

    private static View popup;

    private MapIcons() {
    }

    // region hooks

    /** Hook: Waze's map factory made a map controller (the phone's map, the car's, a search map). */
    public static void onController(Object controller) {
        if (controller == null) return;
        synchronized (requests) {
            if (!requests.containsKey(controller)) requests.put(controller, null);
        }
        all = true;
        dirty = true;
        start();
    }

    /**
     * Hook, first thing in {@code eg.A(be)}: the request with the camera icons added, or the request
     * itself when the icons are off, unavailable or broken. Never throws.
     */
    public static Object enhance(Object controller, Object request) {
        if (broken || request == null) return request;
        try {
            ensureRefs();
            start();
            // this map's icons as built last: building is the refresher's job, off Waze's thread
            List<Object> markers = null;
            if (showing()) {
                synchronized (LOCK) {
                    markers = built.get(controller);
                }
            }
            if (markers == null) markers = new ArrayList<>();
            Object out = markers.isEmpty() && !hasLines() ? request : merge(request, markers);
            synchronized (requests) {
                requests.put(controller, out);
            }
            return out;
        } catch (Throwable t) {
            broken = true;
            Log.w(TAG, "map icons: off for this run", t);
            return request;
        }
    }

    /**
     * Hook, first thing in {@code WazeMapNativeManager.l(MapVisibleAreaChanged)}: the map engine moved
     * or zoomed one map ({@code map} is that map's native manager). Keeps the visible corners; once
     * the screen leaves what the icons cover, or zooms well in or out, the refresher builds them again.
     * Runs on every frame of a move: cheap, and never throws.
     */
    public static void onVisibleArea(Object map, Object change) {
        if (broken || map == null || change == null) return;
        try {
            double[] area = area(change);
            DriverLayer.onView(map, change);
            if (area == null) return;
            synchronized (areas) {
                areas.put(map, area);
            }
            if (!covered(map, area)) dirty = true;
        } catch (Throwable t) {
            broken = true;
            Log.w(TAG, "map icons: visible area unreadable, off for this run", t);
        }
    }

    /** The box around the screen's corners, or null when the map has no area yet (all zeros). */
    private static double[] area(Object change) throws Exception {
        if (mCorners == null) {
            Class<?> c = change.getClass();
            mNewArea = c.getMethod("getNewArea");
            Class<?> area = mNewArea.getReturnType();
            mViewport = area.getMethod("getViewportCornersPolygon");
            mFullscreen = area.getMethod("getFullscreenCornersPolygon");
            Class<?> poly = mViewport.getReturnType();
            Method[] corners = {poly.getMethod("getTopLeft"), poly.getMethod("getTopRight"),
                    poly.getMethod("getBottomLeft"), poly.getMethod("getBottomRight")};
            Class<?> pos = corners[0].getReturnType();
            mLat = pos.getMethod("getLatitude");
            mLon = pos.getMethod("getLongitude");
            mCorners = corners;
        }
        Object newArea = mNewArea.invoke(change);
        double[] box = box(mViewport.invoke(newArea));
        return box != null ? box : box(mFullscreen.invoke(newArea));
    }

    /**
     * The places at the screen's four corners, as {@link DriverLayer.View#of} takes them: the whole surface,
     * also under panels and bars. Null when the map has none yet.
     */
    static double[] screenCorners(Object change) throws Exception {
        Object polygon = mFullscreen.invoke(mNewArea.invoke(change));
        if (box(polygon) == null) return null;
        double[] corners = new double[8];
        for (int i = 0; i < 4; i++) {
            Object p = mCorners[i].invoke(polygon);
            corners[2 * i] = (Integer) mLat.invoke(p) / 1e6;
            corners[2 * i + 1] = (Integer) mLon.invoke(p) / 1e6;
        }
        return corners;
    }

    private static double[] box(Object polygon) throws Exception {
        double minLat = 90, minLon = 180, maxLat = -90, maxLon = -180;
        boolean any = false;
        for (Method corner : mCorners) {
            Object p = corner.invoke(polygon);
            int la = (Integer) mLat.invoke(p), lo = (Integer) mLon.invoke(p);
            if (la != 0 || lo != 0) any = true;
            minLat = Math.min(minLat, la / 1e6);
            maxLat = Math.max(maxLat, la / 1e6);
            minLon = Math.min(minLon, lo / 1e6);
            maxLon = Math.max(maxLon, lo / 1e6);
        }
        if (!any || maxLat <= minLat || maxLon <= minLon) return null;
        return new double[] {minLat, minLon, maxLat, maxLon};
    }

    /** True when the icons this engine's map got last still fit its visible area, at about its zoom. */
    private static boolean covered(Object engine, double[] a) {
        double[] b;
        synchronized (LOCK) {
            b = boxes.get(engine);
        }
        return isAreaCovered(b, a, diagM(a), hasExtras());
    }

    /** Pure coverage check: zoomed-out pans still refresh when extra labels (stops/convoy) exist. */
    public static boolean isAreaCovered(double[] b, double[] a, double diag, boolean extrasPresent) {
        if (b == null) return false;
        boolean hidden = diag > MAX_DIAG_M, wasHidden = b[4] > MAX_DIAG_M;
        if (hidden || wasHidden) {
            if (!(hidden && wasHidden)) return false;
            if (!extrasPresent) return true;
            return a[0] >= b[0] && a[1] >= b[1] && a[2] <= b[2] && a[3] <= b[3];
        }
        return a[0] >= b[0] && a[1] >= b[1] && a[2] <= b[2] && a[3] <= b[3]
                && diag > b[4] / ZOOM_STEP && diag < b[4] * ZOOM_STEP
                // stop signs come and go at their own zoom, so crossing it always refreshes
                && (diag > MAX_STOP_DIAG_M) == (b[4] > MAX_STOP_DIAG_M);
    }

    private static double diagM(double[] a) {
        return movedM(a[0], a[1], a[2], a[3]);
    }

    private static double boxDiag(double[] a) {
        return diagM(a);
    }

    /** Short diagnostic summary for Forsigh Patches Logs report. */
    static String diagnosticState() {
        int a, m;
        synchronized (areas) {
            a = areas.size();
        }
        synchronized (requests) {
            m = requests.size();
        }
        return "mapIconsBroken=" + broken + ", areas=" + a + ", maps=" + m;
    }

    /** What the icons should show changed: every map's icons are rebuilt and sent on the next tick. */
    static void invalidate() {
        all = true;
        dirty = true;
    }

    // endregion

    // region refresh

    /** Starts the refresher once per process. */
    static void start() {
        synchronized (LOCK) {
            if (started) return;
            started = true;
        }
        trackForeground();
        Thread thread = new Thread(() -> {
            while (!broken) {
                try {
                    Thread.sleep(TICK_MS);
                } catch (InterruptedException e) {
                    return;
                }
                try {
                    tick();
                } catch (Throwable t) {
                    Log.w(TAG, "map icons: refresh failed", t);
                }
            }
        }, "RadarmodMap");
        thread.setDaemon(true);
        thread.start();
    }

    private static boolean ownActivity(Activity activity) {
        return activity != null && activity.getClass().getName().startsWith("io.github.forsigh.");
    }

    /** Tracks the resumed Waze activity without requiring Radars.start() (Speed cameras may be off). */
    private static void trackForeground() {
        if (lifecycleHooked) return;
        synchronized (LOCK) {
            if (lifecycleHooked) return;
            lifecycleHooked = true;
        }
        main().post(() -> {
            try {
                Context context = Contexts.app();
                if (!(context instanceof Application)) {
                    lifecycleHooked = false;
                    return;
                }
                Application app = (Application) context;
                Activity up = Radars.foreground();
                if (up != null && !ownActivity(up)) foregroundActivity = up;
                app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityResumed(Activity activity) {
                        foregroundActivity = ownActivity(activity) ? null : activity;
                        dirty = true;
                    }

                    @Override
                    public void onActivityPaused(Activity activity) {
                        if (activity.isInPictureInPictureMode()) return; // the map is still in sight
                        if (foregroundActivity == activity) foregroundActivity = null;
                    }

                    @Override
                    public void onActivityCreated(Activity activity, android.os.Bundle bundle) {
                    }

                    @Override
                    public void onActivityStarted(Activity activity) {
                    }

                    @Override
                    public void onActivityStopped(Activity activity) {
                        if (foregroundActivity == activity) foregroundActivity = null;
                    }

                    @Override
                    public void onActivitySaveInstanceState(Activity activity, android.os.Bundle bundle) {
                    }

                    @Override
                    public void onActivityDestroyed(Activity activity) {
                        if (foregroundActivity == activity) foregroundActivity = null;
                    }
                });
            } catch (Throwable t) {
                lifecycleHooked = false;
                Log.w(TAG, "map icons: foreground tracking failed", t);
            }
        });
    }

    private static double sentLat = Double.NaN, sentLon = Double.NaN;
    private static boolean sentAny, wasShowing;

    private static void tick() throws Exception {
        // without a visible area, a map's icons follow the car
        Location fix = Radars.lastFix();
        boolean carMoved = fix != null && (Double.isNaN(sentLat)
                || movedM(sentLat, sentLon, fix.getLatitude(), fix.getLongitude()) > REPUSH_MOVE_M);
        if (!dirty && !(carMoved && anyMapWithoutArea())) return;
        dirty = false; // before building: a move during the build marks it again
        boolean show = showing();
        if (show != wasShowing) all = true;
        wasShowing = show;
        if (!show && !sentAny) {
            all = false;
            return; // nothing of ours on the maps to take away
        }
        ensureRefs();
        linkEngines();
        boolean everyMap = all;
        all = false;
        boolean aroundCarDue = everyMap || carMoved;
        if (aroundCarDue && fix != null) {
            sentLat = fix.getLatitude();
            sentLon = fix.getLongitude();
        }
        final List<Map.Entry<Object, Object>> maps;
        synchronized (requests) {
            maps = new ArrayList<>(requests.entrySet());
        }
        final List<Object[]> sends = new ArrayList<>(); // {controller, base request, icons}
        List<Object> aroundCar = null;
        for (Map.Entry<Object, Object> map : maps) {
            Object controller = map.getKey();
            Object engine = engineOf(controller);
            double[] area = null;
            if (engine != null) {
                synchronized (areas) {
                    area = areas.get(engine);
                }
            }
            List<Object> icons;
            if (!show) {
                icons = new ArrayList<>();
            } else if (area != null) {
                if (camsShown && boxDiag(area) <= MAX_DIAG_M) {
                    Radars.ensureCountriesInBox(Contexts.app(), area[0], area[1], area[2], area[3]);
                }
                if (!everyMap && covered(engine, area)) continue; // this map did not leave its icons
                double[] box = grown(area);
                synchronized (LOCK) {
                    boxes.put(engine, box);
                }
                icons = markers(box, area);
            } else {
                if (!aroundCarDue) continue; // its icons around the car still stand
                if (aroundCar == null) aroundCar = aroundCar(fix);
                icons = aroundCar;
            }
            synchronized (LOCK) {
                built.put(controller, icons);
            }
            sends.add(new Object[] {controller, map.getValue(), icons});
        }
        if (sends.isEmpty()) return;
        boolean any = false;
        synchronized (LOCK) {
            for (List<Object> icons : built.values()) any |= !icons.isEmpty();
        }
        sentAny = any;
        main().post(() -> {
            StringBuilder counts = new StringBuilder();
            for (Object[] send : sends) {
                try {
                    Object latest;
                    synchronized (requests) {
                        latest = requests.get(send[0]);
                    }
                    Object base = latest != null ? latest : (send[1] != null ? send[1] : emptyRequest());
                    @SuppressWarnings("unchecked") List<Object> icons = (List<Object>) send[2];
                    mEgA.invoke(send[0], merge(base, icons)); // goes through enhance, which keeps it as the base
                    counts.append(counts.length() == 0 ? "" : ", ").append(icons.size());
                } catch (Throwable t) {
                    Log.w(TAG, "map icons: send failed", t);
                }
            }
            Log.i(TAG, "map icons: " + counts + " icons on " + sends.size() + " of " + maps.size() + " maps");
        });
    }

    /** True when a map has no engine or no visible area yet: its icons stand around the car. */
    private static boolean anyMapWithoutArea() {
        List<Object> controllers;
        synchronized (requests) {
            controllers = new ArrayList<>(requests.keySet());
        }
        for (Object controller : controllers) {
            Object engine = engineOf(controller);
            if (engine == null) return true;
            synchronized (areas) {
                if (!areas.containsKey(engine)) return true;
            }
        }
        return false;
    }

    /**
     * True while icons belong on a map: cameras and icons on, and a Waze screen (phone or car) up.
     * Before Waze reports a visible area, a recent fix is needed too: the icons are placed around it.
     */
    private static boolean showing() {
        Context context = Contexts.app();
        boolean extras = hasExtras();
        boolean foreground = foregroundActivity != null || Radars.hasForeground() || CarCard.active();
        camsShown = context != null && Radars.enabled(context) && Radars.mapIcons(context);
        signsShown = context != null && StopSigns.enabled(context) && foreground;
        if (!camsShown) return (extras || signsShown) && foreground;
        boolean hasArea;
        synchronized (areas) {
            hasArea = !areas.isEmpty();
        }
        if (!hasArea) {
            Location fix = Radars.lastFix();
            boolean stale = fix == null;
            if (!stale) {
                long wallAgeMs = Math.abs(System.currentTimeMillis() - fix.getTime());
                long ageMs = fix.getElapsedRealtimeNanos() > 0
                        ? (SystemClock.elapsedRealtimeNanos() - fix.getElapsedRealtimeNanos()) / 1_000_000L
                        : wallAgeMs;
                stale = ageMs > FIX_MAX_AGE_MS && wallAgeMs > FIX_MAX_AGE_MS;
            }
            if (stale) {
                camsShown = false;
                signsShown = false;
                if (!extras) return false;
            }
        }
        return foreground;
    }

    private static double movedM(double la1, double lo1, double la2, double lo2) {
        float[] d = new float[1];
        Location.distanceBetween(la1, lo1, la2, lo2, d);
        return d[0];
    }

    // endregion

    // region engines

    /** The engine ({@code WazeMapNativeManager}) behind a map controller, or null while none is known. */
    private static Object engineOf(Object controller) {
        synchronized (engines) {
            WeakReference<Object> ref = engines.get(controller);
            return ref == null ? null : ref.get();
        }
    }

    /**
     * Links each engine that reported a visible area to its map controller. Waze keeps no field from
     * the controller to its engine, but the engine's listeners lead back to the controller: the
     * engine's fields are walked (Waze's own objects and lists, breadth first, a few levels) until a
     * controller turns up, once per engine; an engine without one is walked again a while later.
     */
    private static void linkEngines() {
        List<Object> pending = new ArrayList<>();
        long now = SystemClock.elapsedRealtime();
        synchronized (areas) {
            pending.addAll(areas.keySet());
        }
        for (Object engine : pending) {
            synchronized (engines) {
                if (linked.containsKey(engine)) continue;
                Long missed = misses.get(engine);
                if (missed != null && now - missed < FIND_RETRY_MS) continue;
            }
            Object controller = find(engine, CONTROLLER);
            synchronized (engines) {
                if (controller == null) {
                    misses.put(engine, now);
                    continue;
                }
                linked.put(engine, true);
                engines.put(controller, new WeakReference<>(engine));
            }
            all = true; // this map now gets icons for its own area
            Log.i(TAG, "map icons: engine " + Integer.toHexString(System.identityHashCode(engine))
                    + " draws map " + Integer.toHexString(System.identityHashCode(controller)));
        }
    }

    private static final String CONTROLLER = "com.waze.map.b.eg";
    private static final Map<Object, Boolean> linked = new WeakHashMap<>();
    private static final Map<Object, Long> misses = new WeakHashMap<>();
    /** An engine whose controller was not found is walked again after this long, not on every tick. */
    private static final long FIND_RETRY_MS = 5_000;
    private static final int FIND_DEPTH = 7, FIND_NODES = 800, FIND_LIST = 32;

    /** The first object of class {@code target} reachable from {@code root}, or null. */
    private static Object find(Object root, String target) {
        java.util.IdentityHashMap<Object, Boolean> seen = new java.util.IdentityHashMap<>();
        java.util.ArrayDeque<Object> queue = new java.util.ArrayDeque<>();
        java.util.ArrayDeque<Integer> depth = new java.util.ArrayDeque<>();
        queue.add(root);
        depth.add(0);
        seen.put(root, true);
        while (!queue.isEmpty() && seen.size() < FIND_NODES) {
            Object o = queue.poll();
            int d = depth.poll();
            List<Object> next = new ArrayList<>();
            if (o instanceof java.util.Collection) {
                try {
                    for (Object v : (java.util.Collection<?>) o) {
                        if (next.size() >= FIND_LIST) break;
                        next.add(v);
                    }
                } catch (Throwable ignored) {
                    // live Waze collection mutated on another thread: skip it this tick
                }
            } else {
                for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                        if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                        try {
                            f.setAccessible(true);
                            next.add(f.get(o));
                        } catch (Throwable t) {
                            // a field we may not read: skip it
                        }
                    }
                }
            }
            for (Object v : next) {
                if (v == null || seen.containsKey(v)) continue;
                String name = v.getClass().getName();
                if (name.equals(target)) return v;
                if (d + 1 < FIND_DEPTH && (name.startsWith("com.waze.") || name.startsWith("java.util."))) {
                    seen.put(v, true);
                    queue.add(v);
                    depth.add(d + 1);
                }
            }
        }
        return null;
    }

    // endregion

    // region markers

    /** The visible area grown by {@link #MARGIN} on every side, with the screen's diagonal. */
    private static double[] grown(double[] a) {
        double gLat = (a[2] - a[0]) * MARGIN, gLon = (a[3] - a[1]) * MARGIN;
        return new double[] {a[0] - gLat, a[1] - gLon, a[2] + gLat, a[3] + gLon, diagM(a)};
    }

    /**
     * One map's icons: the cameras in its grown visible area, nearest to the middle of the screen
     * first, none on a screen zoomed out past {@link #MAX_DIAG_M}.
     */
    private static List<Object> markers(double[] box, double[] area) throws Exception {
        List<Object> out = new ArrayList<>();
        addExtras(out, box);
        boolean signsHere = signsShown && box[4] <= MAX_STOP_DIAG_M;
        int camCap = signsHere ? Math.max(0, CAP - STOP_CAP) : CAP;
        if (camsShown && box[4] <= MAX_DIAG_M) {
            java.util.HashSet<Long> taken = new java.util.HashSet<>();
            double cell = box[4] / SPACING_DIV;
            for (int[] cam : Radars.inBox(box[0], box[1], box[2], box[3],
                    (area[0] + area[2]) / 2, (area[1] + area[3]) / 2, CAP * 4)) {
                if (out.size() >= camCap) break;
                if (!Radars.forCars(cam) || !WazeCameras.missingInWaze(cam)) continue;
                if (!taken.add(spotOf(cam[0] / 1e6, cam[1] / 1e6, cell))) continue;
                out.add(marker(cam, PREFIX + cam[0] + "," + cam[1]));
            }
        }
        if (signsHere) {
            for (int[] sign : StopSigns.inBox(box[0], box[1], box[2], box[3], STOP_CAP)) {
                if (out.size() >= CAP) break;
                out.add(stopMarker(sign, STOP_PREFIX + sign[0] + "," + sign[1]));
            }
        }
        if (Log.isLoggable(TAG, Log.VERBOSE)) {
            Log.v(TAG, String.format(java.util.Locale.ROOT, "map icons: area %.4f,%.4f .. %.4f,%.4f diag=%.0fm -> %d",
                    area[0], area[1], area[2], area[3], box[4], out.size()));
        }
        return out;
    }

    /**
     * The grid cell, {@code cellM} metres a side, a point falls in; every point is its own cell when
     * {@code cellM} is not positive. Pure.
     */
    public static long spotOf(double lat, double lon, double cellM) {
        if (!(cellM > 0)) return Double.doubleToLongBits(lat) * 31 + Double.doubleToLongBits(lon);
        double dLat = cellM / 111_000.0;
        double dLon = dLat / Math.max(0.1, Math.cos(Math.toRadians(lat)));
        long row = (long) Math.floor(lat / dLat), col = (long) Math.floor(lon / dLon);
        return row * 4_000_003L + col;
    }

    /** Icons for a map that reported no visible area yet: the cameras around the car. */
    private static List<Object> aroundCar(Location fix) throws Exception {
        if (fix == null) {
            List<Object> out = new ArrayList<>();
            addExtras(out, null);
            return out;
        }
        double dLat = RADIUS_M / 111_000.0;
        double dLon = dLat / Math.max(0.1, Math.cos(Math.toRadians(fix.getLatitude())));
        double[] area = {fix.getLatitude() - dLat, fix.getLongitude() - dLon,
                fix.getLatitude() + dLat, fix.getLongitude() + dLon};
        return markers(new double[] {area[0], area[1], area[2], area[3], 0}, area);
    }

    /** Max markers we may append on top of Waze's existing markers without hitting Waze's 256 limit. Pure. */
    public static int appendCap(int existingCount) {
        return Math.max(0, 255 - Math.max(0, existingCount));
    }

    /** A copy of {@code request} whose markers are Waze's own plus {@code markers}. */
    private static Object merge(Object request, List<Object> markers) throws Exception {
        List<?> existing = (List<?>) mBeE.invoke(request);
        List<Object> merged = new ArrayList<>(existing.size() + markers.size());
        for (Object o : existing) {
            if (!isOurs(o)) merged.add(o);
        }
        int room = appendCap(merged.size());
        if (markers.size() <= room) {
            merged.addAll(markers);
        } else {
            if (!capWarned) {
                capWarned = true;
                Log.w(TAG, "map icons: marker cap reached, existing=" + merged.size()
                        + " dropped=" + (markers.size() - room));
            }
            if (room > 0) merged.addAll(markers.subList(0, room));
        }
        List<?> waze = (List<?>) mBeG.invoke(request);
        List<Object> lines = new ArrayList<>(waze.size() + 4);
        for (Object o : waze) {
            if (!OWN_LINES.containsKey(o)) lines.add(o);
        }
        lines.addAll(lines());
        return kBe.newInstance(mBeH.invoke(request), mBeD.invoke(request), merged, lines,
                mBeF.invoke(request), mBeB.invoke(request), mBeC.invoke(request), mBeA.invoke(request));
    }

    private static boolean isOurs(Object marker) {
        try {
            Object click = mCbE.invoke(marker);
            Object tag = click == null ? null : mAcC.invoke(click);
            return tag instanceof String && (((String) tag).startsWith(PREFIX)
                    || ((String) tag).startsWith(STOP_PREFIX));
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * A content request for a map that got none from Waze yet: empty lists and Waze's own "nothing"
     * values. Waze's first real request replaces it.
     */
    private static Object emptyRequest() throws Exception {
        Object bv = kBv.newInstance(false, null, false, false, false, false, null, null, false, false, false, 4095);
        Object di = kDi.newInstance((Object) null);
        return kBe.newInstance(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), bv, di, bdFirst);
    }

    /**
     * One map marker, built like Waze builds its own (com.waze.map.d.i): centered, alert priority,
     * every zoom level, unit scale, upright on screen. The image is a "custom bitmap" whose creator
     * draws the limit sign; the click callback carries the tag.
     */
    private static Object newMarker(Object spec, String tag) throws Exception {
        return kCb.newInstance(spec, kAc.newInstance(tag, clickProxy));
    }

    private static Object marker(int[] cam, String tag) throws Exception {
        Object position = kHb.newInstance(cam[0], cam[1]);
        Object image = kAm.newInstance(badge(cam[2]));
        Object align = afValues[4]; // CENTER
        Object priority = akValues[0]; // ALERTS
        Object zoom = kEn.newInstance(0f, 1f);
        Object rotation = kAj.newInstance(apValues[0], 0f); // RELATIVE_TO_SCREEN
        Object spec = kAs.newInstance(position, image, align, priority, zoom, 1.0f, null, null, null, rotation);
        return newMarker(spec, tag);
    }

    /** One OpenStreetMap stop-sign marker: red octagon, no camera popup. */
    private static Object stopMarker(int[] node, String tag) throws Exception {
        Object position = kHb.newInstance(node[0], node[1]);
        Object image = kAm.newInstance(stopImage());
        Object align = afValues[4]; // CENTER
        Object priority = akValues[0]; // ALERTS
        Object zoom = kEn.newInstance(0f, 1f);
        Object rotation = kAj.newInstance(apValues[0], 0f); // RELATIVE_TO_SCREEN
        Object spec = kAs.newInstance(position, image, align, priority, zoom, 1.0f, null, null, null, rotation);
        return newMarker(spec, tag);
    }

    /** The image creator for a stop-sign marker. */
    private static Object stopImage() {
        return Proxy.newProxyInstance(cGl.getClassLoader(), new Class<?>[] {cGl}, (proxy, method, args) -> {
            String name = method.getName();
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
            if ("toString".equals(name)) return "radarmod-stopsign";
            if (!"invoke".equals(name) || args == null || args.length != 1 || !(args[0] instanceof Context)) {
                return null;
            }
            Context context = (Context) args[0];
            float density = context.getResources().getDisplayMetrics().density;
            int key = Math.round(density * 100);
            synchronized (STOP_BITMAPS) {
                Bitmap cached = STOP_BITMAPS.get(key);
                if (cached != null && !cached.isRecycled()) return cached;
            }
            Bitmap b;
            try {
                b = drawStopSign(context);
            } catch (Throwable t) {
                Log.w(TAG, "map icons: stop sign draw failed", t);
                b = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
                b.eraseColor(Color.rgb(0xD3, 0x2F, 0x2F));
            }
            synchronized (STOP_BITMAPS) {
                STOP_BITMAPS.put(key, b);
            }
            return b;
        });
    }

    private static final HashMap<Integer, Bitmap> STOP_BITMAPS = new HashMap<>();

    /** Red octagon with a white border and STOP, sized like the camera badges. */
    private static Bitmap drawStopSign(Context context) {
        float dp = context.getResources().getDisplayMetrics().density;
        int size = Math.round(BADGE_DP * dp * pinScale());
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float cx = size / 2f, cy = size / 2f, radius = size * 0.47f;
        p.setColor(Color.WHITE);
        c.drawPath(octagon(cx, cy, radius), p);
        p.setColor(Color.rgb(0xC6, 0x28, 0x28));
        c.drawPath(octagon(cx, cy, radius * 0.86f), p);
        p.setColor(Color.WHITE);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(size * 0.27f);
        Paint.FontMetrics fm = p.getFontMetrics();
        c.drawText("STOP", cx, cy - (fm.ascent + fm.descent) / 2f, p);
        return b;
    }

    private static android.graphics.Path octagon(float cx, float cy, float r) {
        android.graphics.Path path = new android.graphics.Path();
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(22.5 + 45.0 * i);
            float x = cx + (float) (Math.cos(a) * r), y = cy + (float) (Math.sin(a) * r);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        return path;
    }

    private static final HashMap<Integer, Bitmap> BADGES = new HashMap<>();

    // region labels

    /** True when the camera icons themselves are wanted (the last {@link #showing} check). */
    private static volatile boolean camsShown;
    /** True when the OpenStreetMap stop signs are wanted (the last {@link #showing} check). */
    private static volatile boolean signsShown;
    /** Labels of the driving assistant by group (traffic speed, convoy): {latE6, lonE6, color, text}. */
    private static final HashMap<String, List<Object[]>> EXTRAS = new HashMap<>();
    private static final HashMap<String, Bitmap> PILLS = new HashMap<>();

    interface LabelTap {
        void onTap(String key);
    }

    private static volatile LabelTap labelTap;

    static void setLabelTap(LabelTap listener) {
        labelTap = listener;
    }

    /** Moves and zooms the phone map to frame {@code points} ({lat, lon} pairs). */
    static void fitArea(List<double[]> points) {
        if (broken || points == null || points.isEmpty()) return;
        try {
            ensureRefs();
            Class<?> cMapBounds = Class.forName("com.waze.jni.protos.map.MapBounds");
            Class<?> cFitArea = Class.forName("com.waze.jni.protos.map.MapBounds$MapFitArea");
            Class<?> cConv = Class.forName("com.waze.jni.protos.ConversionExtensionsKt");
            Method mToIntPos = cConv.getMethod("toIntPosition", kHb.getDeclaringClass());
            List<Object> coords = new ArrayList<>();
            for (double[] pt : points) {
                if (pt == null || pt.length < 2 || Double.isNaN(pt[0]) || Double.isNaN(pt[1])) continue;
                coords.add(mToIntPos.invoke(null, kHb.newInstance((int) Math.round(pt[0] * 1e6), (int) Math.round(pt[1] * 1e6))));
            }
            if (coords.isEmpty()) return;
            if (coords.size() == 1) {
                double[] p0 = points.get(0);
                coords.add(mToIntPos.invoke(null, kHb.newInstance((int) Math.round((p0[0] + 0.12) * 1e6), (int) Math.round((p0[1] + 0.12) * 1e6))));
                coords.add(mToIntPos.invoke(null, kHb.newInstance((int) Math.round((p0[0] - 0.12) * 1e6), (int) Math.round((p0[1] - 0.12) * 1e6))));
            }
            Object faB = cFitArea.getMethod("newBuilder").invoke(null);
            faB.getClass().getMethod("addAllCoordinates", Iterable.class).invoke(faB, coords);
            faB.getClass().getMethod("setBoundsFactor", float.class).invoke(faB, 1.4f);
            Object mbB = cMapBounds.getMethod("newBuilder").invoke(null);
            mbB.getClass().getMethod("setFitArea", faB.getClass()).invoke(mbB, faB);
            Object bounds = mbB.getClass().getMethod("build").invoke(mbB);

            List<Object> mgrs = new ArrayList<>();
            synchronized (areas) {
                mgrs.addAll(areas.keySet());
            }
            for (Object mgr : mgrs) {
                Method mBounds = null;
                for (Method m : mgr.getClass().getMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 1 && pt[0] == cMapBounds) {
                        mBounds = m;
                        break;
                    }
                }
                if (mBounds == null) continue;
                mBounds.invoke(mgr, bounds);
                framedMap = new WeakReference<>(mgr);
                framedBounds = mBounds;
                Log.i(TAG, "map icons: fitArea -> " + coords.size() + " pt(s)");
                break;
            }
        } catch (Throwable t) {
            Log.w(TAG, "map icons: fitArea failed", t);
        }
    }

    /** The map {@link #fitArea} framed and its bounds setter, until {@link #followCar} gives it back. */
    private static WeakReference<Object> framedMap;
    private static Method framedBounds;

    /**
     * Makes the map framed by {@link #fitArea} follow the car again. Waze still believes it does: it
     * neither recentres by itself nor offers its button.
     */
    static void followCar() {
        Object mgr = framedMap == null ? null : framedMap.get();
        framedMap = null;
        if (mgr == null) return;
        try {
            Class<?> cTrack = Class.forName("com.waze.jni.protos.map.MapBounds$ContinuouslyTrackUserLocation");
            Object track = cTrack.getMethod("newBuilder").invoke(null);
            track.getClass().getMethod("setDynamicZoom", boolean.class).invoke(track, true);
            Object b = Class.forName("com.waze.jni.protos.map.MapBounds").getMethod("newBuilder").invoke(null);
            b.getClass().getMethod("setAnimated", boolean.class).invoke(b, true);
            b.getClass().getMethod("setContinuouslyTrackUserLocation", track.getClass()).invoke(b, track);
            framedBounds.invoke(mgr, b.getClass().getMethod("build").invoke(b));
            Log.i(TAG, "map icons: map follows the car again");
        } catch (Throwable t) {
            Log.w(TAG, "map icons: followCar failed", t);
        }
    }

    /**
     * Puts a group of labels on Waze's maps (phone and car), replacing that group's previous ones; an
     * empty list takes them away. Shown even with the camera icons off.
     */
    static void setLines(String group, List<int[]> lines) {
        synchronized (LINES) {
            if (lines == null || lines.isEmpty()) {
                if (LINES.remove(group) == null) return;
            } else {
                LINES.put(group, new ArrayList<>(lines));
            }
            lineObjects = null;
        }
        start();
        invalidate();
    }

    private static boolean hasLines() {
        synchronized (LINES) {
            return !LINES.isEmpty();
        }
    }

    /** Our lines as Waze map objects (com.waze.map.e.a), built once per change. */
    private static List<Object> lines() throws Exception {
        List<Object> built = lineObjects;
        if (built != null) return built;
        List<int[]> all = new ArrayList<>();
        synchronized (LINES) {
            for (List<int[]> l : LINES.values()) all.addAll(l);
        }
        built = new ArrayList<>();
        if (lineStyle != null && kEl != null && kLine != null) {
            for (int[] pts : all) {
                List<Object> pos = new ArrayList<>(pts.length / 2);
                for (int i = 0; i + 1 < pts.length; i += 2) pos.add(kHb.newInstance(pts[i], pts[i + 1]));
                if (pos.size() < 2) continue;
                Object line = kLine.newInstance(kEl.newInstance(pos, lineStyle, kEn.newInstance(0f, 1f)), null);
                OWN_LINES.put(line, Boolean.TRUE);
                built.add(line);
            }
        }
        lineObjects = built;
        return built;
    }

    static void setLabels(String group, List<Object[]> labels) {
        synchronized (EXTRAS) {
            if (labels == null || labels.isEmpty()) {
                if (EXTRAS.remove(group) == null) return;
            } else {
                EXTRAS.put(group, new ArrayList<>(labels));
            }
        }
        start();
        invalidate();
    }

    private static boolean hasExtras() {
        synchronized (EXTRAS) {
            return !EXTRAS.isEmpty();
        }
    }

    private static void addExtras(List<Object> out, double[] box) throws Exception {
        List<Object[]> all = new ArrayList<>();
        synchronized (EXTRAS) {
            // the trip's stops first: the cap below must never hide one of them
            List<Object[]> stops = EXTRAS.get("stops");
            if (stops != null) all.addAll(stops);
            for (java.util.Map.Entry<String, List<Object[]>> e : EXTRAS.entrySet()) {
                if (!"stops".equals(e.getKey())) all.addAll(e.getValue());
            }
        }
        int n = 0;
        for (Object[] label : all) {
            int la = (Integer) label[0], lo = (Integer) label[1];
            if (box != null && (la / 1e6 < box[0] || la / 1e6 > box[2] || lo / 1e6 < box[1] || lo / 1e6 > box[3])) continue;
            if (++n > 60) break;
            Object position = kHb.newInstance(la, lo);
            Object image = kAm.newInstance(pill((String) label[3], (Integer) label[2]));
            Object spec = kAs.newInstance(position, image, afValues[4], akValues[0], kEn.newInstance(0f, 1f), 1.0f,
                    null, null, null, kAj.newInstance(apValues[0], 0f));
            // stable and unique: same place and text keep the same tag when the map moves
            String markerTag = label.length > 4 && label[4] instanceof String
                    ? PREFIX + "t|" + label[4]
                    : PREFIX + "x" + la + "," + lo + "," + label[3].hashCode();
            out.add(newMarker(spec, markerTag));
        }
    }

    /** The image creator for a label: a rounded pill in {@code color} with white bold text. */
    private static Object pill(final String text, final int color) {
        return Proxy.newProxyInstance(cGl.getClassLoader(), new Class<?>[] {cGl}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String name = method.getName();
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                if ("toString".equals(name)) return "radarmod-label";
                if (!"invoke".equals(name) || args == null || args.length != 1 || !(args[0] instanceof Context)) {
                    return null;
                }
                Context context = (Context) args[0];
                float dp = context.getResources().getDisplayMetrics().density;
                String key = text + "|" + color + "|" + Math.round(dp * 100) + "|" + Math.round(pinScale() * 100);
                synchronized (PILLS) {
                    Bitmap cached = PILLS.get(key);
                    if (cached != null && !cached.isRecycled()) return cached;
                }
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextSize(12 * dp * pinScale());
                int w = Math.round(p.measureText(text) + 14 * dp), h = Math.round(22 * dp * pinScale());
                Bitmap b = Bitmap.createBitmap(Math.max(w, h), h, Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(b);
                p.setColor(Color.WHITE);
                c.drawRoundRect(0, 0, b.getWidth(), h, h / 2f, h / 2f, p);
                p.setColor(color);
                c.drawRoundRect(1.5f * dp, 1.5f * dp, b.getWidth() - 1.5f * dp, h - 1.5f * dp, h / 2f, h / 2f, p);
                p.setColor(Color.WHITE);
                p.setTextAlign(Paint.Align.CENTER);
                Paint.FontMetrics fm = p.getFontMetrics();
                c.drawText(text, b.getWidth() / 2f, h / 2f - (fm.ascent + fm.descent) / 2, p);
                synchronized (PILLS) {
                    if (PILLS.size() > 200) PILLS.clear();
                    PILLS.put(key, b);
                }
                return b;
            }
        });
    }

    // endregion

    /** The image creator (a Kotlin function: Context in, Bitmap out) for a camera's limit sign. */
    private static Object badge(final int limitKmh) {
        return Proxy.newProxyInstance(cGl.getClassLoader(), new Class<?>[] {cGl}, (proxy, method, args) -> {
            String name = method.getName();
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
            if ("toString".equals(name)) return "radarmod-badge";
            if (!"invoke".equals(name) || args == null || args.length != 1 || !(args[0] instanceof Context)) {
                return null;
            }
            Context context = (Context) args[0];
            int label = limitKmh > 0 ? Texts.speed(limitKmh) : 0;
            // per screen density too: the car's map asks with the car's context, whose density is
            // not the phone's, and a phone-sized sign would tower over Waze's own car pins
            float density = context.getResources().getDisplayMetrics().density;
            int key = label * 1000 + Math.round(density * 100);
            synchronized (BADGES) {
                Bitmap cached = BADGES.get(key);
                if (cached != null && !cached.isRecycled()) return cached;
            }
            Log.i(TAG, "map icons: sign " + label + " for " + context.getClass().getName() + " density " + density);
            Bitmap b;
            try {
                b = drawBadge(context, label);
            } catch (Throwable t) {
                Log.w(TAG, "map icons: badge failed", t);
                b = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
                b.eraseColor(Color.RED);
            }
            synchronized (BADGES) {
                BADGES.put(key, b);
            }
            return b;
        });
    }

    private static float pinScale = -1;

    /**
     * The factor "Bigger alert pins" grows Waze's alert pins by (its option, written into the build
     * as {@code ConfigManager.uaPinScale()}), so the camera icons grow with them; 1 without it.
     */
    private static float pinScale() {
        if (pinScale > 0) return pinScale;
        float scale = 1f;
        try {
            Object raw = Class.forName("com.waze.ConfigManager").getMethod("uaPinScale").invoke(null);
            float parsed = Float.parseFloat(String.valueOf(raw));
            if (parsed >= 1f && parsed <= 4f) scale = parsed;
        } catch (Throwable ignored) {
            // no Bigger alert pins in this build: stock size
        }
        pinScale = scale;
        return scale;
    }

    /** The limit sign (red ring, white disc, black number), or Waze's camera glyph without a limit. */
    private static Bitmap drawBadge(Context context, int label) {
        float dp = context.getResources().getDisplayMetrics().density;
        int size = Math.round(BADGE_DP * dp * pinScale());
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float r = size / 2f;
        p.setColor(Color.WHITE);
        c.drawCircle(r, r, r, p); // white edge: readable on dark and light maps
        p.setColor(Color.rgb(0xE5, 0x39, 0x35));
        c.drawCircle(r, r, r * 0.9f, p);
        p.setColor(Color.WHITE);
        c.drawCircle(r, r, r * 0.68f, p);
        if (label > 0) {
            String text = String.valueOf(label);
            p.setColor(Color.BLACK);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(text.length() > 2 ? size * 0.34f : size * 0.44f);
            Paint.FontMetrics fm = p.getFontMetrics();
            c.drawText(text, r, r - (fm.ascent + fm.descent) / 2, p);
        } else if (cameraGlyph != 0) {
            android.graphics.drawable.Drawable raw = context.getResources().getDrawable(cameraGlyph, context.getTheme());
            if (raw != null) {
                android.graphics.drawable.Drawable glyph = raw.mutate();
                glyph.setTint(Color.BLACK);
                int inset = Math.round(size * 0.3f);
                glyph.setBounds(inset, inset, size - inset, size - inset);
                glyph.draw(c);
            }
        }
        return b;
    }

    /** The click callback (a Kotlin function): the map hands back the marker's tag. */
    private static final class Click implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("invoke".equals(name) && args != null && args.length == 1 && args[0] instanceof String) {
                String tag = (String) args[0];
                main().post(() -> popup(tag));
                return null;
            }
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
            if ("toString".equals(name)) return "radarmod-click";
            return null;
        }
    }

    // endregion

    // region tap

    /** The box shown when an icon is tapped: camera type, limit and reliability, source. */
    private static void popup(String tag) {
        try {
            if (tag.startsWith(STOP_PREFIX)) return; // stop signs are map labels, not cameras
            // the tag holds the camera's position: find it there (the icons may have been rebuilt since)
            if (tag.startsWith(PREFIX + "t|")) {
                LabelTap l = labelTap;
                if (l != null) l.onTap(tag.substring((PREFIX + "t|").length()));
                return;
            }
            if (tag.startsWith(PREFIX + "x")) return; // a label of the driving assistant: nothing to open
            String[] at = tag.substring(PREFIX.length()).split(",");
            List<int[]> found = Radars.near(Integer.parseInt(at[0]) / 1e6, Integer.parseInt(at[1]) / 1e6, 5, 1);
            if (found.isEmpty()) return;
            int[] cam = found.get(0);
            Activity activity = Radars.foreground();
            if (activity == null || activity.isFinishing() || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            dismissPopup();
            float dp = activity.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(14 * dp);
            bg.setColor(0xF02A2A2E);
            box.setBackground(bg);
            box.setElevation(16 * dp);
            int pad = (int) (14 * dp);
            box.setPadding(pad, pad, pad, pad);
            box.addView(line(activity, Radars.title(cam), 15, Color.WHITE, true, dp));
            String limit = cam[2] > 0 ? Texts.speed(cam[2]) + " " + Texts.speedUnit() + "  ·  " : "";
            box.addView(line(activity, limit + Texts.reliability(cam[4] == 1), 14, Color.WHITE, false, dp));
            box.addView(line(activity, Texts.mapIconSource(), 12, 0xFFBBBBBB, false, dp));
            box.setOnClickListener(v -> dismissPopup());
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            android.view.WindowInsets insets = decor.getRootWindowInsets();
            lp.bottomMargin = (insets == null ? 0 : insets.getSystemWindowInsetBottom()) + (int) (72 * dp);
            ((FrameLayout) decor).addView(box, lp);
            popup = box;
            main().postDelayed(() -> {
                if (popup == box) dismissPopup();
            }, POPUP_MS);
        } catch (Throwable t) {
            Log.w(TAG, "map icons: tap box failed", t);
        }
    }

    private static TextView line(Activity activity, String text, int sp, int color, boolean bold, float dp) {
        TextView t = new TextView(activity);
        t.setText(text);
        t.setTextColor(color);
        t.setTextSize(sp);
        t.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        if (bold) t.setPadding(0, 0, 0, (int) (4 * dp));
        return t;
    }

    private static void dismissPopup() {
        View v = popup;
        popup = null;
        if (v != null && v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
    }

    // endregion

    // region reflection

    private static void ensureRefs() throws Exception {
        synchronized (LOCK) {
            if (refsReady) return;
            cBe = Class.forName("com.waze.map.b.be");
            cGl = Class.forName("g.h.a.l");
            Class<?> cAs = Class.forName("com.waze.map.as");
            Class<?> cHb = Class.forName("com.waze.shared_infra.h.b");
            Class<?> cAf = Class.forName("com.waze.map.af");
            Class<?> cAk = Class.forName("com.waze.map.ak");
            Class<?> cAp = Class.forName("com.waze.map.ap");
            Class<?> cAj = Class.forName("com.waze.map.aj");
            Class<?> cEn = Class.forName("com.waze.map.b.en");
            Class<?> cBv = Class.forName("com.waze.map.b.bv");
            Class<?> cDi = Class.forName("com.waze.map.b.di");
            Class<?> cBd = Class.forName("com.waze.map.b.bd");
            modernMarker = false;
            try {
                Class<?> cMarker = Class.forName("com.waze.map.e.a");
                kCb = cMarker.getConstructor(cAs, cMarker);
                cCb = cMarker;
                cAc = cMarker;
                kAc = cMarker.getConstructor(String.class, cGl);
                mCbE = cMarker.getMethod("h"); // marker -> click holder
                mAcC = cMarker.getMethod("f"); // click holder -> tag
                modernMarker = true;
            } catch (Throwable ignored) {
                cCb = Class.forName("com.waze.coroutines.b");
                cAc = Class.forName("com.waze.google_assistant.ac");
                kCb = cCb.getConstructor(cAs, cAc);
            }
            kBe = cBe.getConstructor(List.class, List.class, List.class, List.class, List.class, cBv, cDi, cBd);
            Class<?> screenCb = null;
            try {
                screenCb = Class.forName("com.waze.main_screen.l.b.b");
            } catch (Throwable ignored) {
            }
            if (screenCb == null) screenCb = Class.forName("com.waze.main_screen.r.a.b");
            kAs = cAs.getConstructor(cHb, screenCb, cAf, cAk, cEn, float.class,
                    android.graphics.Point.class, Class.forName("com.waze.map.aq"), Class.forName("com.waze.map.ai"), cAj);
            kHb = cHb.getConstructor(int.class, int.class);
            kAj = cAj.getConstructor(cAp, float.class);
            kEn = cEn.getConstructor(float.class, float.class);
            if (!modernMarker) kAc = cAc.getConstructor(String.class, cGl);
            kAm = Class.forName("com.waze.map.am").getConstructor(cGl);
            Class<?> markerOptions = null;
            try {
                markerOptions = Class.forName("com.waze.map.main.cc");
            } catch (Throwable ignored) {
            }
            if (markerOptions == null) markerOptions = Class.forName("com.waze.design_components.d");
            kBv = cBv.getConstructor(boolean.class, markerOptions, boolean.class,
                    boolean.class, boolean.class, boolean.class, Class.forName("com.waze.map.b.dt"),
                    Class.forName("com.waze.map.b.dg"), boolean.class, boolean.class, boolean.class, int.class);
            kDi = cDi.getConstructor(byte[].class);
            try {
                Class<?> cEl = Class.forName("com.waze.map.b.el");
                Class<?> cEm = Class.forName("com.waze.map.b.em");
                kEl = cEl.getConstructor(List.class, cEm, cEn);
                kLine = modernMarker
                        ? Class.forName("com.waze.native_managers.a").getConstructor(cEl, cAc)
                        : Class.forName("com.waze.map.e.a").getConstructor(cEl, cAc);
                Object[] em = cEm.getEnumConstants();
                lineStyle = em != null && em.length > LINE_STYLE ? em[LINE_STYLE] : null;
            } catch (Throwable t) {
                kEl = null;
                kLine = null;
                lineStyle = null;
                Log.w(TAG, "map icons: polylines unavailable: " + t.getClass().getSimpleName());
            }
            mBeH = cBe.getMethod("h"); // routes
            mBeD = cBe.getMethod("d"); // events on route
            mBeE = cBe.getMethod("e"); // markers
            mBeG = cBe.getMethod("g"); // polylines
            mBeF = cBe.getMethod("f"); // polygons
            mBeB = cBe.getMethod("b"); // additional content
            mBeC = cBe.getMethod("c"); // navigation
            mBeA = cBe.getMethod("a"); // scheme
            if (!modernMarker) {
                mCbE = cCb.getMethod("e"); // click holder
                mAcC = cAc.getMethod("c"); // its tag
            }
            mEgA = Class.forName("com.waze.map.b.eg").getMethod("A", cBe);
            afValues = cAf.getEnumConstants();
            akValues = cAk.getEnumConstants();
            apValues = cAp.getEnumConstants();
            Object[] bd = cBd.getEnumConstants();
            if (afValues == null || afValues.length < 5 || akValues == null || akValues.length < 1
                    || apValues == null || apValues.length < 1 || bd == null || bd.length < 1) {
                throw new IllegalStateException("map enums changed");
            }
            bdFirst = bd[0];
            clickProxy = Proxy.newProxyInstance(cGl.getClassLoader(), new Class<?>[] {cGl}, new Click());
            Context context = Contexts.app();
            if (context != null) {
                cameraGlyph = context.getResources().getIdentifier("camera_fill_24px", "drawable", context.getPackageName());
            }
            refsReady = true;
            Log.i(TAG, "map icons: ready");
        }
    }

    // endregion
}
