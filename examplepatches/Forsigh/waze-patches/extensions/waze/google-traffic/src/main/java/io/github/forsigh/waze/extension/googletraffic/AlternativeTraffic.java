/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.ArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AlternativeTraffic {
    private static final String TAG = "WazeModTraffic";
    static final String PREF_ENABLED = "cfg_CONFIG_VALUE_MAP_SHOW_TRAFFIC_JAMS";
    private static final String SETTINGS_PREFS = "forsigh_settings";
    private static SharedPreferences.OnSharedPreferenceChangeListener trafficPreferenceListener;
    private static final int DETAIL_ZOOM = 17;
    private static final int TILE_LIMIT = 48;
    private static final String MAIN_CAR_SESSION = "com.waze.car_lib.u";
    private static final String CLUSTER_SESSION = "com.waze.car_lib.d.r";
    private static final long REFRESH_MS = 120_000;
    private static final long FETCH_COALESCE_MS = 120;
    private static final long REPLAY_INTERVAL_MS = 40;
    private static final long VIEWPORT_INTERVAL_MS = 100;
    private static final long CAMERA_SETTLE_MS = 220;
    private static final long MAX_REPLAY_DEFER_MS = 550;
    private static final int DENSE_REPLAY_BYTES = 16 * 1024;
    private static final byte[] EMPTY = new byte[0];
    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ScheduledExecutorService RENDER_WORKER = Executors.newScheduledThreadPool(2);
    private static final Map<Object, RendererState> RENDERERS = new WeakHashMap<>();
    private static volatile Method prepareMethod;
    private static volatile Method commitMethod;
    private static volatile boolean enabled;
    private static volatile Context appContext;
    private static int startedActivities;
    private static final Map<Object, Boolean> CAR_SESSIONS = new WeakHashMap<>();
    private static boolean initialized;
    private static final TrafficHeading VEHICLE = new TrafficHeading();
    private static boolean showGreen;
    private static TrafficTileCache tileCache = new TrafficTileCache(1024, REFRESH_MS);
    private static volatile boolean replacingStock;

    private static void updateStockTraffic() {
        boolean ready = false;
        if (enabled && isActive()) {
            for (RendererState state : states()) {
                if (!state.detached && state.renderedOverlay.length != 0 && state.overlay.length != 0) {
                    ready = true;
                    break;
                }
            }
        }
        if (ready != replacingStock) {
            replacingStock = ready;
            hideStockTraffic(ready);
        }
    }

    /** Waze's own traffic layer is a config value, owned by the settings of the other extension. */
    private static void hideStockTraffic(boolean hidden) {
        try {
            Class.forName("io.github.forsigh.waze.extension.audioapps.settings.ConfigGate")
                    .getMethod("hideStockTraffic", boolean.class).invoke(null, hidden);
        } catch (ReflectiveOperationException error) {
            Log.w(TAG, "Stock traffic switch unavailable", error);
        }
    }

    private static TrafficCoordinator createCoordinator(RendererState state) {
        String agent = PaintTrafficClient.mapsUserAgent(Build.VERSION.RELEASE, Locale.getDefault().toString(),
                Build.MODEL, Build.ID);
        boolean includeGreen = showGreen;
        return new TrafficCoordinator(
                tileCache,
                tiles -> PaintTrafficClient.fetch(tiles, agent, includeGreen,
                        (count, bytes, networkUs, decodeUs) -> Log.d(TAG, "Traffic tiles=" + count
                                + " bytes=" + bytes + " networkUs=" + networkUs + " decodeUs=" + decodeUs)),
                SystemClock::elapsedRealtime,
                new TrafficCoordinator.Listener() {
                    @Override public TrafficMapContent.Window flowWindow() { return state.flowWindow; }

                    @Override public void onOverlay(byte[] content) {
                        setOverlay(state, content);
                    }

                    @Override public void onNextRefresh(long delayMillis) {
                        state.retryMillis = 15_000;
                        scheduleRefresh(state, Math.max(1, delayMillis));
                    }

                    @Override public void onError(IOException error) {
                        Log.w(TAG, "Traffic fetch failed; retry in " + state.retryMillis + " ms", error);
                        setOverlay(state, EMPTY);
                        scheduleRefresh(state, state.retryMillis);
                        state.retryMillis = Math.min(REFRESH_MS, state.retryMillis * 2);
                    }
                }, FETCH_COALESCE_MS, MAIN::post);
    }

    private static void scheduleRefresh(RendererState state, long delayMillis) {
        MAIN.removeCallbacks(state.refresh);
        if (enabled && isActive() && !state.detached && !state.viewport.isEmpty()) {
            MAIN.postDelayed(state.refresh, delayMillis);
        }
    }

    private static final class RendererState {
        volatile WeakReference<Object> manager;
        final Object nativeLock = new Object();
        final AtomicBoolean replayQueued = new AtomicBoolean();
        final String mapId;
        byte[] pendingBase;
        byte[] pendingOverlay;
        byte[] committedBase;
        Thread commitThread;
        Executor commitExecutor;
        volatile byte[] renderedOverlay = EMPTY;
        volatile byte[] overlay = EMPTY;
        byte[] flow = EMPTY;
        volatile TrafficMapContent.Window flowWindow;
        List<ViewportTiles.Tile> viewport = Collections.emptyList();
        Set<ViewportTiles.Tile> viewportMembership = Collections.emptySet();
        List<ViewportTiles.Tile> baseViewport = Collections.emptyList();
        volatile TrafficCoordinator coordinator;
        volatile Object lastEvent;
        volatile boolean detached;
        volatile long lastViewportMs;
        boolean viewportQueued;
        final Runnable applyViewport = this::applyLatestViewport;

        private void applyLatestViewport() {
            Object event;
            synchronized (this) {
                viewportQueued = false;
                event = lastEvent;
            }
            if (manager.get() != null) acceptViewport(this, event);
        }
        final Runnable refresh = () -> request(this);
        long stockRevision;
        long retryMillis = 15_000;

        RendererState(Object manager, String mapId) {
            this.manager = new WeakReference<>(manager);
            this.mapId = mapId;
        }
    }

    private AlternativeTraffic() {}

    private static void initialize() {
        if (initialized) return;
        Context context = appContext;
        if (!(context instanceof Application)) return;
        Application app = (Application) context;
        SharedPreferences store = app.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE);
        enabled = store.getBoolean(PREF_ENABLED, true);
        showGreen = true;
        Log.i(TAG, "Google traffic overlay initialised enabled=" + enabled);
        if (trafficPreferenceListener == null) {
            trafficPreferenceListener = (preferences, key) -> {
                if (PREF_ENABLED.equals(key)) {
                    setEnabled(preferences.getBoolean(PREF_ENABLED, true));
                }
            };
            store.registerOnSharedPreferenceChangeListener(trafficPreferenceListener);
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityStarted(Activity activity) {
                if (!isMain(activity)) return;
                startedActivities++;
                requestAll();
            }

            @Override public void onActivityStopped(Activity activity) {
                if (!isMain(activity)) return;
                startedActivities = Math.max(0, startedActivities - 1);
                if (!isActive()) suspendTraffic();
            }

            @Override public void onActivityDestroyed(Activity activity) {}

            private boolean isMain(Activity activity) {
                return activity.getClass().getName().equals("com.waze.MainActivity");
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) {}
            @Override public void onActivityResumed(Activity activity) {}
            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        });
        initialized = true;
    }

    public static void onMainCreated(Context context) {
        if (context != null) appContext = context.getApplicationContext();
        Log.i(TAG, "main created");
        if (Looper.myLooper() == Looper.getMainLooper()) initialize();
        else MAIN.post(AlternativeTraffic::initialize);
    }

    private static void ensureCarContext(Object session) {
        if (appContext instanceof Application) return;
        try {
            Object carContext = session.getClass().getMethod("getCarContext").invoke(session);
            if (carContext instanceof Context) {
                Context context = ((Context) carContext).getApplicationContext();
                if (context != null) appContext = context;
            }
        } catch (Throwable error) {
            Log.w(TAG, "car context unavailable", error);
        }
    }

    public static void onCarSessionEvent(Object session, Object event) {
        String type = session.getClass().getName();
        if (!MAIN_CAR_SESSION.equals(type) && !CLUSTER_SESSION.equals(type)) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> onCarSessionEvent(session, event));
            return;
        }
        ensureCarContext(session);
        initialize();
        String name = ((Enum<?>) event).name();
        if (name.equals("ON_START") || name.equals("ON_RESUME")) {
            if (CAR_SESSIONS.put(session, Boolean.TRUE) == null) requestAll();
        } else if (name.equals("ON_STOP") || name.equals("ON_DESTROY")) {
            CAR_SESSIONS.remove(session);
            if (!isActive()) suspendTraffic();
        }
    }

    private static boolean isActive() {
        return startedActivities > 0 || !CAR_SESSIONS.isEmpty();
    }

    private static List<RendererState> states() {
        synchronized (LOCK) { return new ArrayList<>(new HashSet<>(RENDERERS.values())); }
    }

    private static RendererState findMap(String mapId) {
        if (mapId == null) return null;
        synchronized (LOCK) {
            for (RendererState state : RENDERERS.values()) {
                if (mapId.equals(state.mapId)) return state;
            }
        }
        return null;
    }

    public static void onSurfaceAvailable(String mapId) {
        if (mapId == null) return;
        MAIN.post(() -> {
            RendererState state = findMap(mapId);
            if (state == null || !state.detached) return;
            state.detached = false;
            if (state.lastEvent != null) acceptViewport(state, state.lastEvent);
        });
    }

    public static void onSurfaceRemoved(String mapId) {
        RendererState state = findMap(mapId);
        if (state == null) return;
        synchronized (state.nativeLock) {
            state.detached = true;
            state.stockRevision++;
            state.renderedOverlay = EMPTY;
        }
        MAIN.post(() -> {
            if (!state.detached) return;
            resetViewport(state);
            setOverlay(state, EMPTY);
        });
    }

    private static void requestAll() {
        for (RendererState state : states()) request(state);
    }

    static void setEnabled(boolean value) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> setEnabled(value));
            return;
        }
        initialize();
        if (enabled == value) return;
        enabled = value;
        if (value) {
            for (RendererState state : states()) {
                state.retryMillis = 15_000;
                resetViewport(state);
                if (state.lastEvent != null) acceptViewport(state, state.lastEvent);
            }
            requestAll();
        } else {
            suspendTraffic();
        }
        Log.i(TAG, "Alternative traffic enabled=" + value);
    }

    static void setShowGreen(boolean value) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> setShowGreen(value));
            return;
        }
        initialize();
        if (showGreen == value) return;
        showGreen = value;
        tileCache = new TrafficTileCache(1024, REFRESH_MS);
        for (RendererState state : states()) {
            resetViewport(state);
            if (!value) setOverlay(state, EMPTY);
            if (enabled && state.lastEvent != null) acceptViewport(state, state.lastEvent);
        }
        Log.i(TAG, "Green traffic enabled=" + value);
    }

    private static void suspendTraffic() {
        stopRequests();
        for (RendererState state : states()) setOverlay(state, EMPTY);
        updateStockTraffic();
    }

    private static void stopRequests() {
        for (RendererState state : states()) {
            MAIN.removeCallbacks(state.refresh);
            if (state.coordinator != null) state.coordinator.cancel();
        }
    }

    private static void request(RendererState state) {
        if (state.detached) return;
        if (state.manager.get() == null) {
            MAIN.removeCallbacks(state.refresh);
            if (state.coordinator != null) state.coordinator.close();
            return;
        }
        if (enabled && isActive() && state.coordinator != null && !state.viewport.isEmpty()) {
            state.coordinator.update(state.viewport);
        }
    }

    public static void onVehiclePosition(Object provider) {
        if (!enabled) return;
        try {
            Object matched = provider.getClass().getMethod("getMatcherInfo").invoke(provider);
            if (!(Boolean) matched.getClass().getMethod("hasPosition").invoke(matched)) return;
            Object point = matched.getClass().getMethod("getPosition").invoke(matched);
            double lat = coordinate(point, "getLatitude"), lon = coordinate(point, "getLongitude");
            if (Math.abs(lat) <= 90 && Math.abs(lon) <= 180 && (lat != 0 || lon != 0)) {
                VEHICLE.update(lat, lon, SystemClock.elapsedRealtime());
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    public static void onViewport(Object manager, Object event, String mapId) {
        RendererState state = stateFor(manager, mapId);
        if (enabled) state.lastViewportMs = SystemClock.elapsedRealtime();
        synchronized (state) {
            boolean first = state.lastEvent == null;
            state.lastEvent = event;
            if (first) Log.i(TAG, "first viewport event map=" + mapId + " type="
                    + (event == null ? "null" : event.getClass().getSimpleName()));
            if (!enabled || state.viewportQueued) return;
            state.viewportQueued = true;
            MAIN.postDelayed(state.applyViewport, first ? 0 : VIEWPORT_INTERVAL_MS);
        }
    }

    private static void resetViewport(RendererState state) {
        MAIN.removeCallbacks(state.refresh);
        if (state.coordinator != null) state.coordinator.close();
        state.coordinator = null;
        state.baseViewport = Collections.emptyList();
        state.viewport = Collections.emptyList();
        state.viewportMembership = Collections.emptySet();
    }

    private static void acceptViewport(RendererState state, Object event) {
        if (!enabled || state.detached) return;
        try {
            Object area = event.getClass().getMethod("getNewArea").invoke(event);
            Object polygon = area.getClass().getMethod("getViewportCornersPolygon").invoke(area);
            Object center = area.getClass().getMethod("getViewportCenter").invoke(area);
            double centerLat = coordinate(center, "getLatitude");
            double centerLon = coordinate(center, "getLongitude");
            String[] corners = {"getTopLeft", "getTopRight", "getBottomRight", "getBottomLeft"};
            double south = 90, north = -90, west = 360, east = -360;
            for (String corner : corners) {
                Object point = polygon.getClass().getMethod(corner).invoke(polygon);
                double lat = coordinate(point, "getLatitude");
                double lon = centerLon + ViewportTiles.wrapLongitude(coordinate(point, "getLongitude") - centerLon);
                south = Math.min(south, lat);
                north = Math.max(north, lat);
                west = Math.min(west, lon);
                east = Math.max(east, lon);
            }
            if (!(north - south > 1e-8 && east - west > 1e-8 && east - west < 180)) {
                resetViewport(state);
                setOverlay(state, EMPTY);
                return;
            }
            TrafficHeading.Position vehicle = VEHICLE.position(SystemClock.elapsedRealtime());
            double vehicleLon = centerLon + ViewportTiles.wrapLongitude(vehicle.lon - centerLon);
            boolean vehicleVisible = vehicle.lat >= south && vehicle.lat <= north && vehicleLon >= west && vehicleLon <= east;
            TrafficHeading.Position focus = vehicleVisible ? vehicle : new TrafficHeading.Position(centerLat, centerLon, 0, 0);
            List<ViewportTiles.Tile> base = ViewportTiles.withMargin(south, west, north, east,
                    state.baseViewport, DETAIL_ZOOM, TILE_LIMIT, focus);
            if (base.isEmpty()) {
                resetViewport(state);
                setOverlay(state, EMPTY);
                return;
            }
            if (NativeTraffic.AVAILABLE) state.flowWindow = new TrafficMapContent.Window(south, west, north, east);
            state.baseViewport = base;
            List<ViewportTiles.Tile> tiles = ViewportTiles.withDetail(base, focus, DETAIL_ZOOM, TILE_LIMIT);
            if (state.coordinator == null) state.coordinator = createCoordinator(state);
            if (tiles.size() == state.viewportMembership.size() && state.viewportMembership.containsAll(tiles)) return;
            state.viewport = tiles;
            state.viewportMembership = new HashSet<>(tiles);
            MAIN.removeCallbacks(state.refresh);
            Log.d(TAG, "Viewport tiles=" + tiles.size() + " z=" + base.get(0).zoom
                    + " detailTiles=" + (tiles.size() - base.size()));
            request(state);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Viewport unavailable", error);
        }
    }

    private static double coordinate(Object point, String getter) throws ReflectiveOperationException {
        return ((Number) point.getClass().getMethod(getter).invoke(point)).doubleValue() / 1e6;
    }

    public static void prepareNative(Object manager, String mapId, byte[] base) {
        RendererState state = stateFor(manager, mapId);
        synchronized (state.nativeLock) {
            state.stockRevision++;
            byte[] layer = enabled && !state.detached ? state.overlay : EMPTY;
            callPrepare(manager, mapId, TrafficMapContent.withOverlay(base, layer));
            state.pendingBase = base;
            state.pendingOverlay = layer;
        }
    }

    private static RendererState stateFor(Object manager, String mapId) {
        synchronized (LOCK) {
            RendererState state = RENDERERS.get(manager);
            if (state == null || !mapId.equals(state.mapId)) {
                // Guidance and alternate routes can have separate managers for the same native map.
                state = findMap(mapId);
                if (state == null) state = new RendererState(manager, mapId);
                RENDERERS.put(manager, state);
            }
            if (state.manager.get() != manager) state.manager = new WeakReference<>(manager);
            return state;
        }
    }

    public static void commitNative(Object manager, String mapId) {
        RendererState state = findMap(mapId);
        if (state == null) {
            callCommit(manager, mapId);
            return;
        }
        synchronized (state.nativeLock) {
            callCommit(manager, mapId);
            if (state.pendingBase != null) {
                Thread thread = Thread.currentThread();
                if (state.committedBase == null) {
                    Log.i(TAG, "native baseline ready map=" + mapId + " thread=" + thread.getName());
                }
                if (state.commitThread != thread) {
                    state.commitThread = thread;
                    state.commitExecutor = commitExecutor(thread);
                }
                state.committedBase = state.pendingBase;
                if (!Arrays.equals(state.renderedOverlay, state.pendingOverlay)) {
                    state.renderedOverlay = state.pendingOverlay;
                    MAIN.post(AlternativeTraffic::updateStockTraffic);
                }
                state.pendingBase = null;
                state.pendingOverlay = null;
            }
        }
        queueReplay(state);
    }

    private static void setOverlay(RendererState state, byte[] content) {
        if (NativeTraffic.AVAILABLE) {
            state.flow = enabled && isActive() && !state.detached ? content : EMPTY;
            List<byte[]> active = new ArrayList<>();
            if (enabled && isActive()) {
                for (RendererState current : states()) {
                    if (!current.detached && current.flow.length > 0 && current.manager.get() != null)
                        active.add(current.flow);
                }
            }
            NativeTraffic.update(active);
            return;
        }
        state.overlay = content;
        queueReplay(state);
        if (content.length == 0) updateStockTraffic();
    }

    private static Executor commitExecutor(Thread thread) {
        if (thread instanceof Executor) return (Executor) thread;
        Looper looper = Looper.myLooper();
        if (looper == null) return null;
        Handler handler = new Handler(looper);
        return action -> {
            if (!handler.post(action)) throw new RejectedExecutionException("Map commit looper closed");
        };
    }

    private static void queueReplay(RendererState state) {
        byte[] rendered = state.renderedOverlay;
        byte[] wanted = state.overlay;
        if (state.detached || Arrays.equals(rendered, wanted) || !state.replayQueued.compareAndSet(false, true)) {
            return;
        }
        long delay = rendered.length == 0 || wanted.length == 0 ? 0 : REPLAY_INTERVAL_MS;
        long deadline = SystemClock.elapsedRealtime() + MAX_REPLAY_DEFER_MS;
        RENDER_WORKER.schedule(() -> dispatchReplay(state, deadline), delay, TimeUnit.MILLISECONDS);
    }

    private static void dispatchReplay(RendererState state, long deadline) {
        if (state.overlay.length >= DENSE_REPLAY_BYTES && state.renderedOverlay.length != 0) {
            long delay = Math.min(state.lastViewportMs + CAMERA_SETTLE_MS, deadline) - SystemClock.elapsedRealtime();
            if (delay > 0) {
                // Rebuild the dense layer after the gesture settles, with a bound for continuous driving.
                RENDER_WORKER.schedule(() -> dispatchReplay(state, deadline), delay, TimeUnit.MILLISECONDS);
                return;
            }
        }
        Object manager;
        long revision;
        byte[] layer;
        byte[] base;
        Executor executor;
        synchronized (state.nativeLock) {
            manager = state.manager.get();
            if (manager == null || state.committedBase == null || state.pendingBase != null
                    || state.commitExecutor == null) {
                state.replayQueued.set(false);
                return;
            }
            if (Arrays.equals(state.renderedOverlay, state.overlay)) {
                state.replayQueued.set(false);
                queueReplay(state);
                return;
            }
            revision = state.stockRevision;
            executor = state.commitExecutor;
            layer = state.overlay;
            base = state.committedBase;
        }
        byte[] content = TrafficMapContent.withOverlay(base, layer);
        try {
            executor.execute(() -> {
                synchronized (state.nativeLock) {
                    state.replayQueued.set(false);
                    if (!state.detached && state.stockRevision == revision && state.pendingBase == null && state.overlay == layer
                            && (enabled || layer.length == 0)) {
                        long start = System.nanoTime();
                        try {
                            callPrepare(manager, state.mapId, content);
                            callCommit(manager, state.mapId);
                        } catch (RuntimeException error) {
                            Log.e(TAG, "Traffic render commit failed", error);
                            return;
                        }
                        state.renderedOverlay = layer;
                        MAIN.post(AlternativeTraffic::updateStockTraffic);
                        Log.i(TAG, "traffic committed bytes=" + layer.length
                                + " renderUs=" + (System.nanoTime() - start) / 1000
                                + " thread=" + Thread.currentThread().getName());
                    }
                }
                queueReplay(state);
            });
        } catch (RejectedExecutionException error) {
            state.replayQueued.set(false);
            Log.w(TAG, "Traffic commit thread unavailable", error);
        }
    }

    private static void callPrepare(Object manager, String mapId, byte[] content) {
        if (prepareMethod == null) {
            prepareMethod = nativeMethod(manager, "prepareMapContentNTV", String.class, byte[].class);
        }
        invoke(prepareMethod, manager, mapId, content);
    }

    private static void callCommit(Object manager, String mapId) {
        if (commitMethod == null) commitMethod = nativeMethod(manager, "updateMapContentNTV", String.class);
        invoke(commitMethod, manager, mapId);
    }

    private static Method nativeMethod(Object manager, String name, Class<?>... args) {
        try {
            Class<?> type = Class.forName("com.waze.map.WazeMapNativeManager", false, manager.getClass().getClassLoader());
            Method method = type.getDeclaredMethod(name, args);
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(name, error);
        }
    }

    private static void invoke(Method method, Object manager, Object... arguments) {
        try {
            method.invoke(manager, arguments);
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause();
            if (cause instanceof Error) throw (Error) cause;
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            throw new IllegalStateException(method.getName(), cause);
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(method.getName(), error);
        }
    }
}

