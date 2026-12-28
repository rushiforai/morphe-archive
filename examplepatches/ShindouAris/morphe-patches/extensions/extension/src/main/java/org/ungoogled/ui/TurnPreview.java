package org.ungoogled.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.View;
import android.widget.FrameLayout;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicLong;

/** Installs and manages the visual navigation turn-preview overlay inside Maps' phone window. */
public final class TurnPreview implements Application.ActivityLifecycleCallbacks {
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    static final String KEY_ENABLED = "turn_preview";
    static final String KEY_STYLE = "turn_preview_style";
    public static final int STYLE_V1 = 1;
    public static final int STYLE_V2 = 2;
    static final int[] STYLES = {STYLE_V1, STYLE_V2};
    static final String[] STYLE_LABELS = {"Junction diagram (V1)", "Map snapshot (V2, online tiles)"};
    static final String MAPS_PREFS = "settings_preference";
    static final String KEY_DISTANCE_UNITS = "distance_units";
    static final String KEY_DARK_MODE = "dark_mode";

    private static boolean installed;
    private Activity maps;
    private TurnPreviewOverlay session;
    volatile boolean temporaryStock;
    private volatile boolean activeSession;
    private volatile boolean inPiP;

    private final Handler main = new Handler(Looper.getMainLooper());
    /** Monotonic generation for settings that change how the retained route is parsed. */
    private final AtomicLong settingsGen = new AtomicLong(1L);
    /** Last (routeSeq, gen) applied on the main thread. */
    private long lastAppliedRouteSeq;
    private long lastAppliedGen;
    /** Generations below this are already invalidated (detach); stale work must drop. */
    private long minValidGen = 1L;
    private boolean listening;
    private volatile int unitMode;
    private volatile int nightOverride;
    private volatile int style = STYLE_V1;
    private String lastLocaleTag = "";
    private volatile Context appContext;
    private volatile float lastCardW;
    private volatile float lastDensity;
    private volatile boolean hasLayoutHint;
    private final Object prewarmLock = new Object();
    private long lastPrewarmKey;
    private boolean lastPrewarmNight;

    private final Object replayExecLock = new Object();
    private ExecutorService replayExec;

    private final GuidanceBus.SequencedListener guidanceListener = this::onGuidedRoute;

    private TurnPreview() { }

    public static boolean enabled(Context context) {
        return Shapes.turnPreviewPatched()
                && context.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE)
                        .getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean on) {
        context.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_ENABLED, on).apply();
        GuidanceBus.setRetainLastRoute(on && Shapes.turnPreviewPatched());
    }

    static int styleIndex(int style) {
        return style == STYLE_V2 ? 1 : 0;
    }

    public static int style(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
        try {
            return prefs.getInt(KEY_STYLE, STYLE_V1) == STYLE_V2 ? STYLE_V2 : STYLE_V1;
        } catch (ClassCastException e) {
            return STYLE_V1;
        }
    }

    public static void setStyle(Context context, int style) {
        int normalized = style == STYLE_V2 ? STYLE_V2 : STYLE_V1;
        context.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE).edit()
                .putInt(KEY_STYLE, normalized).apply();
    }

    static int readDistanceUnit(Context context) {
        String value = null;
        try {
            value = context.getSharedPreferences(MAPS_PREFS, Context.MODE_PRIVATE)
                    .getString(KEY_DISTANCE_UNITS, "REGIONAL");
        } catch (ClassCastException e) {
            value = null;
        }
        String country = Locale.getDefault().getCountry();
        if ("KILOMETERS".equals(value)) {
            return TurnPreviewData.UNIT_METRIC;
        }
        if ("MILES_YARDS".equals(value)) {
            return TurnPreviewData.UNIT_IMPERIAL_YARDS;
        }
        if ("MILES".equals(value)) {
            return "GB".equals(country) ? TurnPreviewData.UNIT_IMPERIAL_YARDS : TurnPreviewData.UNIT_IMPERIAL_FEET;
        }
        if ("GB".equals(country)) {
            return TurnPreviewData.UNIT_IMPERIAL_YARDS;
        }
        if ("US".equals(country) || "LR".equals(country) || "MM".equals(country)) {
            return TurnPreviewData.UNIT_IMPERIAL_FEET;
        }
        return TurnPreviewData.UNIT_METRIC;
    }

    boolean refreshMapsSettings(Context context, boolean replay) {
        int newUnit = readDistanceUnit(context);
        int newNight = Shapes.mapsNightMode(context);
        int newStyle = style(context);
        String localeTag = Locale.getDefault().toLanguageTag();
        boolean changed = newUnit != unitMode || newStyle != style || !localeTag.equals(lastLocaleTag);
        unitMode = newUnit;
        nightOverride = newNight;
        style = newStyle;
        lastLocaleTag = localeTag;
        if (changed) settingsGen.incrementAndGet();
        if (replay && changed && listening) {
            GuidanceBus.replayTurnPreview(guidanceListener);
        }
        return changed;
    }

    void onPreferenceDisabled() {
        temporaryStock = false;
        GuidanceBus.setRetainLastRoute(false);
        resetPrewarmState();
        detachGuidanceListener();
    }

    void onPreferenceEnabled(Context context) {
        GuidanceBus.setRetainLastRoute(true);
        refreshMapsSettings(context, false);
        attachGuidanceListener();
    }

    void onStyleChanged(int newStyle) {
        style = newStyle;
        settingsGen.incrementAndGet();
        resetPrewarmState();
        if (listening) GuidanceBus.replayTurnPreview(guidanceListener);
    }

    void updateLayoutHint(float cardW, float density) {
        if (cardW > 0f && density > 0f) {
            lastCardW = cardW;
            lastDensity = density;
            hasLayoutHint = true;
        }
    }

    private void resetPrewarmState() {
        synchronized (prewarmLock) {
            lastPrewarmKey = 0L;
            lastPrewarmNight = false;
        }
    }

    private boolean resolveUiNight(Context context) {
        if (nightOverride != 0) {
            return nightOverride == Configuration.UI_MODE_NIGHT_YES;
        }
        try {
            Configuration config = context.getResources().getConfiguration();
            return config != null
                    && (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static int prefetchPriorityFor(int index) {
        switch (index) {
            case 0: return TurnPreviewTileStore.PRIO_PREFETCH_STEP1;
            case 1: return TurnPreviewTileStore.PRIO_PREFETCH_STEP2;
            default: return TurnPreviewTileStore.PRIO_PREFETCH_STEP3;
        }
    }

    private void prewarmSnapshot(TurnPreviewData data) {
        Context ctx = appContext;
        if (ctx == null || data == null || data.mapPreview == null || temporaryStock) return;
        boolean mapNight = Shapes.turnPreviewMapNight(ctx, resolveUiNight(ctx));
        long curKey = data.mapPreview.key;
        synchronized (prewarmLock) {
            if (lastPrewarmKey == curKey && lastPrewarmNight == mapNight) return;
            lastPrewarmKey = curKey;
            lastPrewarmNight = mapNight;
        }
        float cardW;
        float density;
        if (hasLayoutHint) {
            cardW = lastCardW;
            density = lastDensity;
        } else {
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            density = dm.density > 0f ? dm.density : 1f;
            float heightDp = dm.heightPixels / density;
            float cardScale = Math.max(0.72f, Math.min(1.0f, Math.max(1f, heightDp - 48f) / 480f));
            cardW = 156f * density * cardScale;
        }
        if (cardW <= 0f || density <= 0f) return;
        TurnPreviewTileStore store = TurnPreviewTileStore.getInstance(ctx);
        long gen = store.advancePrefetchGeneration();
        TurnPreviewMapRenderer.prewarm(data.mapPreview, cardW, density, mapNight,
                true, TurnPreviewTileStore.PRIO_CURRENT_FOCUS, 0L, store);
        TurnPreviewData.MapPreview[] upcoming = data.upcomingMapPreviews;
        if (upcoming != null) {
            for (int i = 0; i < upcoming.length; i++) {
                if (upcoming[i] == null) continue;
                TurnPreviewMapRenderer.prewarm(upcoming[i], cardW, density, mapNight,
                        false, prefetchPriorityFor(i), gen, store);
            }
        }
    }

    boolean isMapsInPiP() {
        return inPiP || (maps != null && maps.isInPictureInPictureMode());
    }

    /**
     * Called from the overlay's PreDraw / configuration paths: leaving PiP on Android 10+
     * (multi-resume) may not fire {@code onActivityResumed} again, so the full-screen card
     * would never come back. Detect the exit here and replay the retained route.
     */
    void syncPiPState() {
        if (maps == null || Looper.myLooper() != Looper.getMainLooper()) return;
        boolean nowPiP = maps.isInPictureInPictureMode();
        if (!inPiP || nowPiP) {
            inPiP = nowPiP;
            return;
        }
        inPiP = false;
        if (!enabled(maps)) return;
        refreshMapsSettings(maps, false);
        if (session != null) session.onHostPiPExited(nightOverride);
        if (listening) {
            settingsGen.incrementAndGet();
            GuidanceBus.replayTurnPreview(guidanceListener);
        }
    }

    private void attachGuidanceListener() {
        listening = true;
        GuidanceBus.setTurnPreviewListener(guidanceListener);
    }

    private void detachGuidanceListener() {
        listening = false;
        GuidanceBus.clearTurnPreviewListener(guidanceListener);
        minValidGen = settingsGen.incrementAndGet();
        main.removeCallbacksAndMessages(null);
    }

    private void onGuidedRoute(Object guidedRoute, long routeSeq) {
        final long gen = settingsGen.get();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            // Replay path: parsing a full V2 snapshot on the UI thread would jank navigation.
            replayExecutor().execute(() -> processGuidedRoute(guidedRoute, routeSeq, gen));
        } else {
            processGuidedRoute(guidedRoute, routeSeq, gen);
        }
    }

    private ExecutorService replayExecutor() {
        synchronized (replayExecLock) {
            if (replayExec == null) {
                replayExec = Executors.newSingleThreadExecutor(new ThreadFactory() {
                    @Override public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "UA-turn-parse");
                        t.setDaemon(true);
                        return t;
                    }
                });
            }
            return replayExec;
        }
    }

    private void processGuidedRoute(final Object guidedRoute, final long routeSeq, final long gen) {
        if (!activeSession || inPiP) {
            if (!temporaryStock || !TurnPreviewData.isEnded(guidedRoute)) {
                return;
            }
            if (guidedRoute != null) GuidanceBus.clearLastRouteIfSame(guidedRoute);
            main.post(() -> {
                if (!listening || gen < minValidGen || isStale(routeSeq, gen)) return;
                lastAppliedRouteSeq = routeSeq;
                lastAppliedGen = gen;
                temporaryStock = false;
            });
            return;
        }
        final int unit = unitMode;
        final boolean includeMap = style == STYLE_V2;
        final TurnPreviewData.Snapshot snap = TurnPreviewData.read(guidedRoute, unit, includeMap);
        if (includeMap && !snap.ended && snap.data != null && snap.data.mapPreview != null
                && !temporaryStock && appContext != null) {
            prewarmSnapshot(snap.data);
        }
        if (snap.ended && guidedRoute != null) GuidanceBus.clearLastRouteIfSame(guidedRoute);
        main.post(() -> {
            if (!listening || gen < minValidGen || isStale(routeSeq, gen)) return;
            lastAppliedRouteSeq = routeSeq;
            lastAppliedGen = gen;
            if (snap.ended) temporaryStock = false;
            if (session != null) session.onSnapshot(snap.data);
        });
    }

    private boolean isStale(long routeSeq, long gen) {
        return routeSeq < lastAppliedRouteSeq
                || (routeSeq == lastAppliedRouteSeq && gen < lastAppliedGen);
    }

    public static void install(Context context) {
        if (installed) return;
        Context app = context.getApplicationContext();
        if (app instanceof Application) {
            GuidanceBus.setRetainLastRoute(enabled(app));
            ((Application) app).registerActivityLifecycleCallbacks(new TurnPreview());
            installed = true;
        }
    }

    private void closeSession() {
        activeSession = false;
        inPiP = false;
        resetPrewarmState();
        if (session != null) {
            session.close();
            session = null;
        }
        maps = null;
    }

    @Override public void onActivityResumed(Activity activity) {
        if (!MAPS_ACTIVITY.equals(activity.getClass().getName())
                || activity.getWindowManager().getDefaultDisplay().getDisplayId() != Display.DEFAULT_DISPLAY) {
            return;
        }
        boolean pip = activity.isInPictureInPictureMode();
        boolean wasPiP = inPiP;
        boolean settingsChanged = refreshMapsSettings(activity, false);
        if (appContext == null) {
            appContext = activity.getApplicationContext();
        }
        if (!enabled(activity)) {
            temporaryStock = false;
            GuidanceBus.setRetainLastRoute(false);
            detachGuidanceListener();
            closeSession();
            return;
        }
        GuidanceBus.setRetainLastRoute(true);
        inPiP = pip;
        if (style == STYLE_V2 && appContext != null) {
            TurnPreviewTileStore.getInstance(appContext);
        }
        if (maps == activity && session != null) {
            session.onHostResumed(nightOverride);
            if (!listening) attachGuidanceListener();
            else if (settingsChanged || (wasPiP && !pip)) {
                settingsGen.incrementAndGet();
                GuidanceBus.replayTurnPreview(guidanceListener);
            }
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        closeSession();
        maps = activity;
        inPiP = pip;
        session = new TurnPreviewOverlay(this, activity.getWindow(), (FrameLayout) decor, nightOverride);
        session.onHostPiPChanged(pip);
        activeSession = true;
        attachGuidanceListener();
    }

    @Override public void onActivityPaused(Activity activity) {
        if (activity != maps) return;
        if (session != null) session.onWindowFocusLost();
        if (activity.isInPictureInPictureMode()) {
            // Keep the session alive: Android 10+ may not re-resume it when PiP expands.
            inPiP = true;
            if (session != null) session.onHostPiPChanged(true);
        }
    }

    @Override public void onActivityStopped(Activity activity) {
        if (activity == maps) closeSession();
    }

    @Override public void onActivityDestroyed(Activity activity) {
        if (activity == maps) closeSession();
    }

    @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) { }
    @Override public void onActivityStarted(Activity activity) { }
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }
}
