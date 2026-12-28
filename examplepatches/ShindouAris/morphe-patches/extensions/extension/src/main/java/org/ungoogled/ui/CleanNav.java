package org.ungoogled.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;

/**
 * Runtime controller for "Clean navigation map": adds a one-tap toggle button in
 * turn-by-turn navigation that hides place pins and surrounding street names while
 * keeping the current street pill, upcoming turn street name, route, traffic and
 * default saved places. Automatically restores all map labels when navigation ends.
 */
public final class CleanNav {
    public static final String KEY_ENABLED = "clean_nav_enabled";
    public static final String KEY_ACTIVE = "clean_nav_active";
    public static final String KEY_POSITION = "clean_nav_position";

    public static final int POS_BOTTOM_RIGHT = 0;
    public static final int POS_BOTTOM_LEFT = 1;
    public static final int POS_TOP_LEFT = 2;
    public static final int POS_TOP_RIGHT = 3;
    public static final String[] POSITION_LABELS = {"Bottom right", "Bottom left", "Top left", "Top right"};

    static final int MAX_RETRIES = 3;
    static final long INITIAL_RETRY_BACKOFF_MS = 1000L;

    static boolean TRACE = false;
    private static final String TAG = "UA";

    interface Bridge {
        Object buildPoiRestriction(Class<?> mapClass) throws Throwable;
        void setPoi(Object mapController, boolean on, Object restriction) throws Throwable;
        Executor roadExecutor(Object roadController) throws Throwable;
        List<?> createCleanDeboosts(Object roadController) throws Throwable;
        void deactivateAnnotations(Object roadController, List<?> annotations) throws Throwable;
        void replayRoadBoost(Object roadController, boolean enable) throws Throwable;
        long nowMs();
        void runOnMain(Runnable task);
        void log(String message);
        void logError(String message);
    }

    static final class MapState {
        boolean applied;
        int failCount;
        long nextRetryAtMs;
    }

    static final class RoadState {
        boolean applied;
        boolean inFlight;
        boolean resyncNeeded;
        int teardownGen;
        List<?> deboosts;
        int failCount;
        long nextRetryAtMs;
    }

    static long backoffDelayMs(int failCount) {
        return INITIAL_RETRY_BACKOFF_MS << Math.min(Math.max(0, failCount - 1), 2);
    }

    static final class Engine {
        private final Bridge bridge;
        final Object lock = new Object();
        final WeakHashMap<Object, MapState> mapControllers = new WeakHashMap<>();
        final WeakHashMap<Object, RoadState> roadControllers = new WeakHashMap<>();

        volatile boolean patched;
        volatile boolean featureEnabled;
        volatile boolean active;
        volatile boolean navLive;
        volatile Object poiRestriction;
        volatile Object noCrossStreetsDensity;

        Engine(Bridge bridge) {
            this.bridge = bridge;
        }

        boolean navButton() {
            return patched && featureEnabled;
        }

        boolean shouldFilter() {
            return patched && featureEnabled && active && navLive;
        }

        boolean shouldEnableRoadController(boolean orig) {
            return orig || (patched && featureEnabled);
        }

        boolean allowRoadDeclutter(boolean orig) {
            return shouldFilter() || orig;
        }

        void setNoCrossStreetsDensity(Object density) {
            if (density != null) noCrossStreetsDensity = density;
        }

        Object cleanDensity(Object orig) {
            Object clean = noCrossStreetsDensity;
            return (shouldFilter() && clean != null) ? clean : orig;
        }

        boolean cleanOnRouteRemoval(boolean orig) {
            return !shouldFilter() && orig;
        }

        void setPatched(boolean on) {
            patched = on;
        }

        void setFeatureEnabled(boolean on) {
            boolean effective = patched && on;
            boolean changed = featureEnabled != effective;
            featureEnabled = effective;
            if (changed) {
                resetAllBackoffLocked();
                sync();
            }
        }

        void setActive(boolean on) {
            boolean changed = active != on;
            active = on;
            if (changed) {
                resetAllBackoffLocked();
                sync();
            }
        }

        void setNavLive(boolean live) {
            boolean changed = navLive != live;
            navLive = live;
            if (changed) {
                resetAllBackoffLocked();
                bridge.log("CLEANNAV nav live=" + live + " filter=" + shouldFilter());
                sync();
            } else if (hasPendingSync(bridge.nowMs())) {
                sync();
            }
        }

        private void resetAllBackoffLocked() {
            synchronized (lock) {
                for (MapState st : mapControllers.values()) {
                    if (st != null) {
                        st.failCount = 0;
                        st.nextRetryAtMs = 0L;
                    }
                }
                for (RoadState st : roadControllers.values()) {
                    if (st != null) {
                        st.failCount = 0;
                        st.nextRetryAtMs = 0L;
                    }
                }
            }
        }

        private boolean hasPendingSync(long nowMs) {
            boolean want = shouldFilter();
            synchronized (lock) {
                for (MapState st : mapControllers.values()) {
                    if (st != null && st.applied != want
                            && st.failCount < MAX_RETRIES && nowMs >= st.nextRetryAtMs) {
                        return true;
                    }
                }
                for (RoadState st : roadControllers.values()) {
                    if (st != null && !st.inFlight && st.applied != want
                            && st.failCount < MAX_RETRIES && nowMs >= st.nextRetryAtMs) {
                        return true;
                    }
                }
                return false;
            }
        }

        void registerMapController(Object controller) {
            if (controller == null) return;
            boolean added = false;
            int count;
            synchronized (lock) {
                MapState st = mapControllers.get(controller);
                if (st == null) {
                    st = new MapState();
                    mapControllers.put(controller, st);
                    added = true;
                }
                st.failCount = 0;
                st.nextRetryAtMs = 0L;
                count = mapControllers.size();
            }
            if (added) bridge.log("CLEANNAV regMap count=" + count);
            if (shouldFilter()) sync();
        }

        void registerRoadController(Object controller) {
            if (controller == null) return;
            boolean added = false;
            int count;
            synchronized (lock) {
                RoadState st = roadControllers.get(controller);
                if (st == null) {
                    st = new RoadState();
                    roadControllers.put(controller, st);
                    added = true;
                }
                st.failCount = 0;
                st.nextRetryAtMs = 0L;
                count = roadControllers.size();
            }
            if (added) bridge.log("CLEANNAV regRoad count=" + count);
            if (shouldFilter()) sync();
        }

        void onRoadControllerTeardown(Object controller) {
            if (controller == null) return;
            List<?> old;
            synchronized (lock) {
                RoadState st = roadControllers.get(controller);
                if (st == null) return;
                st.teardownGen++;
                old = st.deboosts;
                st.deboosts = null;
                st.applied = false;
                st.failCount = 0;
                st.nextRetryAtMs = 0L;
            }
            if (old != null && !old.isEmpty()) {
                try {
                    bridge.deactivateAnnotations(controller, old);
                    bridge.log("CLEANNAV roadTeardown cleared=" + old.size());
                } catch (Throwable t) {
                    bridge.logError("CLEANNAV roadTeardown err=" + t);
                }
            }
        }

        void sync() {
            boolean want = shouldFilter();
            long nowMs = bridge.nowMs();
            boolean needMapSync = false;
            List<Object> roads = null;
            synchronized (lock) {
                for (MapState st : mapControllers.values()) {
                    if (st != null && st.applied != want
                            && st.failCount < MAX_RETRIES && nowMs >= st.nextRetryAtMs) {
                        needMapSync = true;
                        break;
                    }
                }
                for (java.util.Map.Entry<Object, RoadState> e : roadControllers.entrySet()) {
                    Object ctrl = e.getKey();
                    RoadState st = e.getValue();
                    if (ctrl == null || st == null) continue;
                    if (st.inFlight) {
                        if (st.applied != want) st.resyncNeeded = true;
                        continue;
                    }
                    if (st.applied != want && st.failCount < MAX_RETRIES && nowMs >= st.nextRetryAtMs) {
                        if (roads == null) roads = new ArrayList<>();
                        roads.add(ctrl);
                    }
                }
            }
            if (needMapSync) {
                bridge.runOnMain(new MainPoiSync(this));
            }
            if (roads != null) {
                for (int i = 0; i < roads.size(); i++) {
                    Object ctrl = roads.get(i);
                    try {
                        Executor exec = bridge.roadExecutor(ctrl);
                        Runnable task = new RoadSyncTask(this, ctrl);
                        if (exec != null) exec.execute(task);
                        else task.run();
                    } catch (Throwable t) {
                        bridge.logError("CLEANNAV roadExec err=" + t);
                    }
                }
            }
        }

        void syncPoiOnMain() {
            List<Object> snapshot;
            synchronized (lock) {
                snapshot = new ArrayList<>(mapControllers.keySet());
            }
            for (int i = 0; i < snapshot.size(); i++) {
                Object ctrl = snapshot.get(i);
                if (ctrl == null) continue;
                boolean want = shouldFilter();
                long nowMs = bridge.nowMs();
                synchronized (lock) {
                    MapState st = mapControllers.get(ctrl);
                    if (st == null || st.applied == want) continue;
                    if (st.failCount >= MAX_RETRIES || nowMs < st.nextRetryAtMs) continue;
                }
                Object restriction = poiRestriction;
                if (want && restriction == null) {
                    try {
                        restriction = bridge.buildPoiRestriction(ctrl.getClass());
                        if (restriction != null) poiRestriction = restriction;
                    } catch (Throwable t) {
                        recordMapFailure(ctrl, bridge.nowMs());
                        bridge.logError("CLEANNAV buildPoi err=" + t);
                        continue;
                    }
                }
                if (restriction == null) continue;
                try {
                    bridge.setPoi(ctrl, want, restriction);
                    synchronized (lock) {
                        MapState st = mapControllers.get(ctrl);
                        if (st != null) {
                            st.applied = want;
                            st.failCount = 0;
                            st.nextRetryAtMs = 0L;
                        }
                    }
                    bridge.log("CLEANNAV poi on=" + want + " ok=true");
                } catch (Throwable t) {
                    recordMapFailure(ctrl, bridge.nowMs());
                    bridge.logError("CLEANNAV poi on=" + want + " ok=false err=" + t);
                }
            }
        }

        private void recordMapFailure(Object ctrl, long nowMs) {
            synchronized (lock) {
                MapState st = mapControllers.get(ctrl);
                if (st != null) {
                    st.failCount++;
                    st.nextRetryAtMs = nowMs + backoffDelayMs(st.failCount);
                }
            }
        }

        private void recordRoadFailure(Object ctrl, RoadState st, long nowMs) {
            synchronized (lock) {
                if (roadControllers.get(ctrl) == st) {
                    st.failCount++;
                    st.nextRetryAtMs = nowMs + backoffDelayMs(st.failCount);
                }
            }
        }

        private void safeDeactivate(Object ctrl, List<?> annotations) {
            if (annotations == null || annotations.isEmpty()) return;
            try {
                bridge.deactivateAnnotations(ctrl, annotations);
            } catch (Throwable t) {
                bridge.logError("CLEANNAV roadDeact err=" + t);
            }
        }

        void syncRoadOnExecutor(Object ctrl) {
            RoadState st;
            boolean want;
            int gen;
            List<?> oldToDeactivate;
            synchronized (lock) {
                st = roadControllers.get(ctrl);
                if (st == null) return;
                if (st.inFlight) {
                    st.resyncNeeded = true;
                    return;
                }
                want = shouldFilter();
                long nowMs = bridge.nowMs();
                if (st.applied == want || st.failCount >= MAX_RETRIES || nowMs < st.nextRetryAtMs) {
                    return;
                }
                st.inFlight = true;
                st.resyncNeeded = false;
                gen = st.teardownGen;
                oldToDeactivate = want ? null : st.deboosts;
            }
            try {
                while (true) {
                    if (want) {
                        List<?> created = null;
                        try {
                            created = bridge.createCleanDeboosts(ctrl);
                            if (created == null) created = new ArrayList<>();
                            boolean abortApply;
                            synchronized (lock) {
                                abortApply = roadControllers.get(ctrl) != st
                                        || st.teardownGen != gen || !shouldFilter();
                            }
                            if (abortApply) {
                                safeDeactivate(ctrl, created);
                            } else {
                                bridge.replayRoadBoost(ctrl, true);
                                boolean tornDown;
                                synchronized (lock) {
                                    tornDown = roadControllers.get(ctrl) != st || st.teardownGen != gen;
                                    if (!tornDown) {
                                        st.deboosts = created;
                                        st.applied = true;
                                        st.failCount = 0;
                                        st.nextRetryAtMs = 0L;
                                    }
                                }
                                if (tornDown) {
                                    safeDeactivate(ctrl, created);
                                } else {
                                    bridge.log("CLEANNAV roads on=true deboosts=" + created.size());
                                }
                            }
                        } catch (Throwable t) {
                            safeDeactivate(ctrl, created);
                            recordRoadFailure(ctrl, st, bridge.nowMs());
                            bridge.logError("CLEANNAV roads on=true err=" + t);
                        }
                    } else {
                        try {
                            if (oldToDeactivate != null && !oldToDeactivate.isEmpty()) {
                                bridge.deactivateAnnotations(ctrl, oldToDeactivate);
                                synchronized (lock) {
                                    if (st.deboosts == oldToDeactivate) {
                                        st.deboosts = null;
                                    }
                                }
                            }
                            bridge.replayRoadBoost(ctrl, false);
                            synchronized (lock) {
                                if (roadControllers.get(ctrl) == st && st.teardownGen == gen) {
                                    st.applied = false;
                                    st.failCount = 0;
                                    st.nextRetryAtMs = 0L;
                                }
                            }
                            bridge.log("CLEANNAV roads on=false cleared="
                                    + (oldToDeactivate == null ? 0 : oldToDeactivate.size()));
                        } catch (Throwable t) {
                            recordRoadFailure(ctrl, st, bridge.nowMs());
                            bridge.logError("CLEANNAV roads on=false err=" + t);
                        }
                    }

                    synchronized (lock) {
                        boolean nextWant = shouldFilter();
                        long nextNow = bridge.nowMs();
                        if (roadControllers.get(ctrl) == st
                                && st.teardownGen == gen
                                && st.applied != nextWant
                                && st.failCount < MAX_RETRIES
                                && nextNow >= st.nextRetryAtMs) {
                            st.resyncNeeded = false;
                            want = nextWant;
                            oldToDeactivate = want ? null : st.deboosts;
                        } else {
                            st.inFlight = false;
                            st.resyncNeeded = false;
                            break;
                        }
                    }
                }
            } finally {
                synchronized (lock) {
                    if (st.inFlight) {
                        st.inFlight = false;
                        st.resyncNeeded = false;
                    }
                }
            }
        }
    }

    static final class MainPoiSync implements Runnable {
        private final Engine engine;
        MainPoiSync(Engine engine) { this.engine = engine; }
        @Override public void run() { engine.syncPoiOnMain(); }
    }

    static final class RoadSyncTask implements Runnable {
        private final Engine engine;
        private final Object controller;
        RoadSyncTask(Engine engine, Object controller) {
            this.engine = engine;
            this.controller = controller;
        }
        @Override public void run() { engine.syncRoadOnExecutor(controller); }
    }

    static final class ReflectBridge implements Bridge {
        private volatile Class<?> cachedMapClass;
        private volatile Method mBuildPoi, mSetPoi;
        private volatile Class<?> cachedRoadClass;
        private volatile Method mRoadExecutor, mCreateDeboosts, mDeactivate, mReplayBoost;

        private void ensureMapMethods(Class<?> c) throws NoSuchMethodException {
            if (cachedMapClass == c && mBuildPoi != null && mSetPoi != null) return;
            Method build = c.getMethod("uaBuildPoiRestriction");
            Method set = c.getMethod("uaSetCleanPoi", boolean.class, Object.class);
            build.setAccessible(true);
            set.setAccessible(true);
            mBuildPoi = build;
            mSetPoi = set;
            cachedMapClass = c;
        }

        private void ensureRoadMethods(Class<?> c) throws NoSuchMethodException {
            if (cachedRoadClass == c && mRoadExecutor != null && mCreateDeboosts != null
                    && mDeactivate != null && mReplayBoost != null) return;
            Method exec = c.getMethod("uaExecutor");
            Method create = c.getMethod("uaCreateCleanDeboosts");
            Method deact = c.getMethod("uaDeactivateAnnotations", List.class);
            Method replay = c.getMethod("uaReplayRoadBoost", boolean.class);
            exec.setAccessible(true);
            create.setAccessible(true);
            deact.setAccessible(true);
            replay.setAccessible(true);
            mRoadExecutor = exec;
            mCreateDeboosts = create;
            mDeactivate = deact;
            mReplayBoost = replay;
            cachedRoadClass = c;
        }

        @Override
        public Object buildPoiRestriction(Class<?> mapClass) throws Throwable {
            ensureMapMethods(mapClass);
            return mBuildPoi.invoke(null);
        }

        @Override
        public void setPoi(Object mapController, boolean on, Object restriction) throws Throwable {
            ensureMapMethods(mapController.getClass());
            mSetPoi.invoke(mapController, Boolean.valueOf(on), restriction);
        }

        @Override
        public Executor roadExecutor(Object roadController) throws Throwable {
            ensureRoadMethods(roadController.getClass());
            return (Executor) mRoadExecutor.invoke(roadController);
        }

        @Override
        public List<?> createCleanDeboosts(Object roadController) throws Throwable {
            ensureRoadMethods(roadController.getClass());
            return (List<?>) mCreateDeboosts.invoke(roadController);
        }

        @Override
        public void deactivateAnnotations(Object roadController, List<?> annotations) throws Throwable {
            ensureRoadMethods(roadController.getClass());
            mDeactivate.invoke(roadController, annotations);
        }

        @Override
        public void replayRoadBoost(Object roadController, boolean enable) throws Throwable {
            ensureRoadMethods(roadController.getClass());
            mReplayBoost.invoke(roadController, Boolean.valueOf(enable));
        }

        @Override
        public long nowMs() {
            return SystemClock.uptimeMillis();
        }

        @Override
        public void runOnMain(Runnable task) {
            try {
                if (Looper.myLooper() == Looper.getMainLooper()) task.run();
                else Shapes.MAIN.post(task);
            } catch (Throwable t) {
                logError("CLEANNAV mainPost err=" + t);
            }
        }

        @Override
        public void log(String message) {
            if (!TRACE) return;
            try {
                Log.w(TAG, message);
            } catch (Throwable ignored) {}
        }

        @Override
        public void logError(String message) {
            try {
                Log.w(TAG, message);
            } catch (Throwable ignored) {}
        }
    }

    private static final ReflectBridge BRIDGE = new ReflectBridge();
    static final Engine ENGINE = new Engine(BRIDGE);

    private static volatile int position = POS_BOTTOM_RIGHT;

    private CleanNav() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
    }

    public static void refresh(Context c) {
        if (c == null) return;
        try {
            boolean patched = Shapes.cleanNavPatched();
            ENGINE.setPatched(patched);
            SharedPreferences p = prefs(c);
            boolean en = patched && p.getBoolean(KEY_ENABLED, false);
            boolean act = p.getBoolean(KEY_ACTIVE, false);
            position = position(c);
            ENGINE.setActive(act);
            ENGINE.setFeatureEnabled(en);
        } catch (Throwable t) {
            BRIDGE.logError("CLEANNAV refresh err=" + t);
        }
    }

    public static boolean enabled(Context c) {
        return Shapes.cleanNavPatched() && prefs(c).getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context c, boolean on) {
        boolean patched = Shapes.cleanNavPatched();
        ENGINE.setPatched(patched);
        prefs(c).edit().putBoolean(KEY_ENABLED, on).commit();
        ENGINE.setFeatureEnabled(on && patched);
        BRIDGE.log("CLEANNAV setting enabled=" + (on && patched) + " active=" + ENGINE.active);
        postTickerRefresh();
    }

    static int normalizePosition(int pos) {
        return pos >= POS_BOTTOM_RIGHT && pos <= POS_TOP_RIGHT ? pos : POS_BOTTOM_RIGHT;
    }

    public static int position() {
        return position;
    }

    public static int position(Context c) {
        if (c == null) return position;
        try {
            return normalizePosition(prefs(c).getInt(KEY_POSITION, POS_BOTTOM_RIGHT));
        } catch (ClassCastException e) {
            return POS_BOTTOM_RIGHT;
        }
    }

    public static void setPosition(Context c, int pos) {
        int normalized = normalizePosition(pos);
        if (c != null) {
            try {
                prefs(c).edit().putInt(KEY_POSITION, normalized).commit();
            } catch (Throwable ignored) {}
        }
        position = normalized;
        BRIDGE.log("CLEANNAV setting position=" + normalized);
        postTickerRefresh();
    }

    /**
     * Pure layout calculation (decor coordinates) for floating CleanNav corners
     * (POS_BOTTOM_RIGHT, POS_TOP_LEFT, POS_TOP_RIGHT). Avoids Maps' right-hand FAB stack
     * and top maneuver card/banner while keeping the tile inside safe screen bounds.
     */
    static int[] computeFloatingOrigin(int pos, int decorW, int decorH,
            int inLeft, int inTop, int inRight, int inBottom,
            int side, int pad, float density,
            int navStackCenterX, int navStackCenterY, boolean hasNavStack,
            boolean hasOtherNavTiles, int topObstacleBottom) {
        int normalized = normalizePosition(pos);
        int gutterL = Math.round(16f * density);
        int gutterR = Math.round(20f * density);
        int topGap = Math.round(12f * density);
        int step = Math.round((Shapes.FACE_DP + 21f) * density);

        int minLeft = Math.max(0, inLeft + gutterL - pad);
        int maxLeft = Math.max(minLeft, decorW - inRight - gutterR + pad - side);
        int minTop = Math.max(0, inTop + topGap - pad);
        int maxTop = Math.max(minTop, decorH - inBottom - side - Math.round(80f * density));
        int blockedMinTop = topObstacleBottom > 0
                ? Math.max(minTop, topObstacleBottom + topGap - pad)
                : minTop;

        int x = maxLeft;
        int y = minTop;
        if (normalized == POS_BOTTOM_RIGHT) {
            if (hasNavStack) {
                x = navStackCenterX - side / 2;
                y = navStackCenterY - step - side / 2;
                if (y < blockedMinTop) {
                    // Sit beside Maps' topmost FAB when stacking above would hit the status bar
                    // or top maneuver card/banner (or one extra column inward if zoom/power tiles sit there).
                    x = navStackCenterX - (hasOtherNavTiles ? 2 * step : step) - side / 2;
                    y = Math.max(blockedMinTop, navStackCenterY - side / 2);
                }
            } else {
                x = maxLeft;
                y = Math.max(blockedMinTop,
                        decorH - inBottom - Math.round((150f + 3f * 77f) * density) - side / 2);
            }
        } else if (normalized == POS_TOP_LEFT) {
            x = minLeft;
            y = blockedMinTop;
        } else if (normalized == POS_TOP_RIGHT) {
            x = maxLeft;
            y = blockedMinTop;
        }

        if (x < minLeft) x = minLeft;
        int rightLimit = (normalized == POS_BOTTOM_RIGHT && hasNavStack)
                ? Math.max(minLeft, decorW - inRight - side + pad)
                : maxLeft;
        if (x > rightLimit) x = rightLimit;
        if (y < minTop) y = minTop;
        if (y > maxTop) y = maxTop;
        return new int[] {x, y};
    }

    public static boolean active() {
        return ENGINE.active;
    }

    public static boolean navButton() {
        return ENGINE.navButton();
    }

    public static boolean shouldFilter() {
        return ENGINE.shouldFilter();
    }

    public static boolean shouldEnableRoadController(boolean orig) {
        return ENGINE.shouldEnableRoadController(orig);
    }

    public static boolean allowRoadDeclutter(boolean orig) {
        return ENGINE.allowRoadDeclutter(orig);
    }

    public static Object cleanDensity(Object orig) {
        return ENGINE.cleanDensity(orig);
    }

    public static boolean cleanOnRouteRemoval(boolean orig) {
        return ENGINE.cleanOnRouteRemoval(orig);
    }

    public static void onNavLive(boolean live) {
        ENGINE.setNavLive(live);
    }

    public static void toggle(Context c) {
        boolean next = !ENGINE.active;
        if (c != null) {
            try {
                prefs(c).edit().putBoolean(KEY_ACTIVE, next).apply();
            } catch (Throwable ignored) {}
        }
        ENGINE.setActive(next);
        BRIDGE.log("CLEANNAV toggle active=" + next + " navLive=" + ENGINE.navLive
                + " filter=" + ENGINE.shouldFilter());
        postTickerRefresh();
    }

    public static void registerMapController(Object controller) {
        ENGINE.setPatched(Shapes.cleanNavPatched());
        ENGINE.registerMapController(controller);
    }

    public static void registerRoadController(Object controller) {
        ENGINE.setPatched(Shapes.cleanNavPatched());
        ENGINE.registerRoadController(controller);
    }

    public static void registerRoadController(Object controller, Object noCrossStreetsDensity) {
        ENGINE.setPatched(Shapes.cleanNavPatched());
        ENGINE.setNoCrossStreetsDensity(noCrossStreetsDensity);
        ENGINE.registerRoadController(controller);
    }

    public static void onRoadControllerTeardown(Object controller) {
        ENGINE.onRoadControllerTeardown(controller);
    }

    private static void postTickerRefresh() {
        try {
            Shapes.MAIN.removeCallbacks(Shapes.TICKER);
            Shapes.MAIN.post(Shapes.TICKER);
        } catch (Throwable ignored) {}
    }

    // ---- Navigation column tile --------------------------------------------

    static View tile(Context ctx) {
        boolean on = active();
        int fgColor = Shapes.navDarkScheme() ? 0xFFFFFFFF : 0xFF1F1F1F;
        View t = Shapes.tile(ctx, "", 0f);
        t.setOnClickListener(new CleanClick());
        t.setForeground(new CleanIcon(ctx.getResources().getDisplayMetrics().density, fgColor, on));
        t.setContentDescription(Vi.t("Clean navigation map") + ": " + Vi.t(on ? "On" : "Off"));
        return t;
    }

    static final class CleanClick implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            toggle(v.getContext());
        }
    }

    /**
     * Map-pin outline with inner ring; crossed with a diagonal slash while active.
     * Named class (never anonymous): d8 NPEs on anonymous classes in this build.
     */
    static final class CleanIcon extends Drawable {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path pin = new Path();
        private final float d;
        private final boolean active;

        CleanIcon(float density, int colour, boolean active) {
            this.d = density;
            this.active = active;
            stroke.setColor(colour);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(2.4f * density);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            fill.setColor(colour);
            fill.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            float cx = b.exactCenterX();
            float cy = b.exactCenterY() - 1.5f * d;
            float r = 7.4f * d;
            pin.reset();
            RectF head = new RectF(cx - r, cy - r, cx + r, cy + r);
            pin.arcTo(head, 150f, 240f, true);
            pin.quadTo(cx + r * 0.65f, cy + r * 1.05f, cx, cy + 12.0f * d);
            pin.quadTo(cx - r * 0.65f, cy + r * 1.05f,
                    cx + r * (float) Math.cos(Math.toRadians(150.0)),
                    cy + r * (float) Math.sin(Math.toRadians(150.0)));
            pin.close();
            c.drawPath(pin, stroke);
            c.drawCircle(cx, cy, 2.2f * d, fill);
            if (active) {
                float s = 10.5f * d;
                c.drawLine(cx - s, b.exactCenterY() - s, cx + s, b.exactCenterY() + s, stroke);
            }
        }

        @Override public void setAlpha(int a) { stroke.setAlpha(a); fill.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter cf) { stroke.setColorFilter(cf); fill.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
