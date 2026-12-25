package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.settings.CarMapZoom;
import io.github.forsigh.waze.extension.audioapps.settings.ForsighSettings;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

/**
 * Average speed zone bar - Forsigh Patches row "Average speed zone bar".
 *
 * <p>Panel switch: {@code avg_zone_bar_on} in {@code forsigh_settings} (off by default, live).
 * Independent of Driving assistant and Speed cameras switches. Uses our own {@link Hud} for the
 * phone and our own bitmap inside Waze's own Android Auto bottom pill on the car.
 *
 * <p>Native feeds used (re-anchored and verified on Waze 5.29.5.0 and 5.30.0.0):
 * <ul>
 *   <li>{@code AverageSpeedCameraNativeManager} update callback ({@code getLeftDistance}: metres to
 *       the zone's end) and its 0-argument clear callback. The
 *       update's recommended speed is not the limit (it is the speed to hold until the end) and is
 *       not used.</li>
 *   <li>{@code InsightsInfraNativeManager} segment insight update callback: entries whose
 *       {@code id.segmentTypeValue == 7} (AVERAGE_SPEED_CAMERA) and
 *       {@code positionRelativeToSegmentValue == 1} (WITHIN) give remaining distance; an update
 *       without such an entry ends the zone.</li>
 *   <li>{@code LocationSensorNativeManagerBase.updateSpeedometerJNI} for the road limit, and for the
 *       zone average when Waze's own average-speed speedometer is on. Waze sends no average
 *       otherwise: it is then the distance done in the zone over the time since it was entered.</li>
 * </ul>
 *
 * PROVENANCE (idea/seams only, GPLv3): the native average-speed update/insight hook choices, the
 * 6% / 6 km/h default tolerance and replacing Waze's car pill bitmap through the holder's public
 * {@code (Bitmap)} constructor were inspired by bearinmindcat/morphe-patches v2.10.6 (GPLv3),
 * WazeZoneBarPatch / ZoneBar. No code, layout, screen or logic is copied from it; its legacy class
 * {@code NavigationInfoNativeManager} does not exist on 5.29/5.30 and is not used here.
 * See CREDITS.md.
 */
public final class ZoneBarLive {
    private static final String TAG = "ForsighZoneBar";
    public static final String PREF_KEY = "avg_zone_bar_on";
    private static final String HUD_ID = "avg-zone-bar";

    private static final long LEGACY_STALE_MS = 90_000L;
    private static final long INSIGHT_STALE_MS = 30_000L;
    private static final long SPEEDO_STALE_MS = 8_000L;

    private static final int SEGMENT_TYPE_AVG_CAMERA = 7;
    private static final int POSITION_WITHIN = 1;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object LOCK = new Object();

    private static volatile boolean started;
    private static volatile Context app;
    private static volatile Snapshot snapshot;
    private static volatile Context carContext;
    private static volatile boolean carNight = true;
    private static volatile int carAreaW; // the car map's stable area, 0 until Android Auto says
    private static volatile int carPillWraps;
    // The car's widget renderer with the widgets Waze last gave it, to draw them again as our data changes
    private static WeakReference<Object> carRenderer = new WeakReference<>(null);
    private static Object carWidgets;
    private static Class<?> pillClass;
    private static String carDrawn = "";
    private static volatile boolean hudShowing;

    // Legacy zone update inputs
    private static boolean legacyActive;
    private static long legacyAt;
    private static int legacyLeftM = -1;
    private static long leftAt; // when that distance last changed

    // Insights zone inputs
    private static long insightAt;
    private static int insightLeftM = -1;
    private static long insightSegKey = Long.MIN_VALUE;

    // Our own average: distance left and time when the zone was entered, then at the last update
    private static int entryLeftM = -1;
    private static long entryAt;
    private static int lastLeftM = -1;
    private static long lastLeftAt;

    // Speedometer inputs
    private static long speedoAt;
    private static boolean speedoHasAvg;
    private static int speedoAvgParam = -1;
    private static int speedoLimitShown = -1;
    private static volatile boolean metric = true;

    // Cached reflection methods, resolved once from the proto class's own loader
    private static volatile Method mLeft;
    private static volatile Method mInfoList, mInfoId, mIdType, mPosRel, mRemain;

    private static long lastLogAt;
    private static long lastWrapLogAt;
    private static boolean lastLoggedInZone;

    private ZoneBarLive() {
    }

    // ------------------------------------------------------------------ patch-baked defaults
    // Bodies of these three methods are rewritten from the patch's Morphe options.

    public static int defaultTolerancePercent() {
        return 6;
    }

    public static int defaultToleranceMin() {
        return 6;
    }

    public static boolean defaultCarBar() {
        return true;
    }

    /** Immutable snapshot read by both the phone renderer and the car-pill wrapper thread. */
    private static final class Snapshot {
        final boolean inZone;
        final int avgKmh;
        final int limitKmh;
        final int leftM;
        final float progress;
        final int band;
        final String source;

        Snapshot(boolean inZone, int avgKmh, int limitKmh, int leftM, float progress, int band, String source) {
            this.inZone = inZone;
            this.avgKmh = avgKmh;
            this.limitKmh = limitKmh;
            this.leftM = leftM;
            this.progress = progress;
            this.band = band;
            this.source = source;
        }
    }

    // ------------------------------------------------------------------ hooks (never throw)

    /** MainActivity.onCreate hook, and the car's first drawing: starts our 1s loop and makes sure Hud's host lifecycle is up. */
    public static void startNow(Context context) {
        try {
            if (context != null && app == null) app = context.getApplicationContext();
            if (started) return;
            synchronized (LOCK) {
                if (started) return;
                started = true;
            }
            // Hud attaches to MainActivity and ticks through Drive's lifecycle loop. All Drive
            // features read their own DriveConfig switches (all false by default), so calling
            // Drive.startNow() turns no Driving assistant feature on and asks for no GPS fixes.
            try {
                Drive.startNow();
            } catch (Throwable t) {
                Log.w(TAG, "Drive.startNow skipped: " + t);
            }
            MAIN.post(TICK);
            Log.i(TAG, "zone bar hooks up");
        } catch (Throwable t) {
            Log.w(TAG, "startNow failed", t);
        }
    }

    /** AverageSpeedCameraNativeManager zone update (already parsed proto). */
    public static void onLegacyUpdate(Object update) {
        try {
            if (update == null) return;
            Method ml = method(update.getClass(), "getLeftDistance", mLeft);
            if (ml != null) mLeft = ml;
            int left = ml != null ? asInt(ml.invoke(update), -1) : -1;
            boolean first;
            synchronized (LOCK) {
                first = !legacyActive;
                legacyActive = true;
                legacyAt = SystemClock.elapsedRealtime();
                if (left >= 0 && left != legacyLeftM) {
                    legacyLeftM = left;
                    leftAt = legacyAt;
                }
                track(left, first);
            }
            recompute();
            if (first) {
                Log.i(TAG, "native legacy zone update: leftM=" + left);
            }
            requestRender();
        } catch (Throwable t) {
            Log.w(TAG, "onLegacyUpdate: " + t);
        }
    }

    /** AverageSpeedCameraNativeManager 0-arg clear callback; Waze also sends it every second outside zones. */
    public static void onLegacyClear() {
        try {
            synchronized (LOCK) {
                if (!legacyActive) return;
                legacyActive = false;
                legacyAt = 0L;
                legacyLeftM = -1;
                clearInsight();
            }
            recompute();
            Log.i(TAG, "native legacy zone clear");
            requestRender();
        } catch (Throwable t) {
            Log.w(TAG, "onLegacyClear: " + t);
        }
    }

    /** InsightsInfraNativeManager SegmentInsightUpdate callback. */
    public static void onInsightUpdate(Object update) {
        try {
            if (update == null) return;
            Class<?> uc = update.getClass();
            Method ml = method(uc, "getInfoList", mInfoList);
            if (ml == null) return;
            mInfoList = ml;
            Object listObj = ml.invoke(update);
            if (!(listObj instanceof List)) return;
            List<?> infos = (List<?>) listObj;
            for (int i = 0; i < infos.size(); i++) {
                Object info = infos.get(i);
                if (info == null) continue;
                Class<?> ic = info.getClass();
                Method mid = method(ic, "getId", mInfoId);
                Method mpos = method(ic, "getPositionRelativeToSegmentValue", mPosRel);
                Method mrem = method(ic, "getRemainingDistanceMeters", mRemain);
                if (mid != null) mInfoId = mid;
                if (mpos != null) mPosRel = mpos;
                if (mrem != null) mRemain = mrem;
                if (mid == null || mpos == null || mrem == null) continue;
                Object idObj = mid.invoke(info);
                if (idObj == null) continue;
                Method mtype = method(idObj.getClass(), "getSegmentTypeValue", mIdType);
                if (mtype == null) continue;
                mIdType = mtype;
                int type = asInt(mtype.invoke(idObj), -1);
                int pos = asInt(mpos.invoke(info), -1);
                if (type != SEGMENT_TYPE_AVG_CAMERA || pos != POSITION_WITHIN) continue;
                int remain = asInt(mrem.invoke(info), -1);
                if (remain < 0) continue;
                long segKey = idObj.toString().hashCode();
                synchronized (LOCK) {
                    boolean entered = segKey != insightSegKey || remain > insightLeftM + 150;
                    if (!legacyActive) track(remain, entered);
                    if (entered) {
                        insightSegKey = segKey;
                        Log.i(TAG, "insights entered average-speed segment, remainingM=" + remain);
                    }
                    insightLeftM = remain;
                    insightAt = SystemClock.elapsedRealtime();
                }
                recompute();
                requestRender();
                return;
            }
            // No zone around the car any more: the bar ends now, not when the last value goes stale.
            synchronized (LOCK) {
                if (insightLeftM < 0) return;
                clearInsight();
            }
            recompute();
            requestRender();
        } catch (Throwable t) {
            Log.w(TAG, "onInsightUpdate: " + t);
        }
    }

    /** Forgets the insights zone. Call with {@link #LOCK} held. */
    private static void clearInsight() {
        insightLeftM = -1;
        insightSegKey = Long.MIN_VALUE;
        insightAt = 0L;
    }

    /**
     * Follows the distance left for our own average, started at a zone's entry. Inside a zone the distance
     * done is kept when Waze starts measuring to another end. Call with {@link #LOCK} held.
     */
    private static void track(int leftM, boolean entered) {
        if (leftM < 0) return;
        long now = SystemClock.elapsedRealtime();
        long since = now - lastLeftAt;
        if (lastLeftM < 0 || entered && !ZoneBarLogic.sameZone(lastLeftM, since)) {
            entryLeftM = leftM;
            entryAt = now;
        } else if (entered || !ZoneBarLogic.continuous(lastLeftM, leftM, since)) {
            entryLeftM += leftM - lastLeftM;
        }
        lastLeftM = leftM;
        lastLeftAt = now;
    }

    /** LocationSensorNativeManagerBase.updateSpeedometerJNI(ILjava/lang/String;ZIDZIZ)V at index 0. */
    public static void observeSpeedo(int speed, String units, boolean isMetric, int maxSpeedRoad, double kph,
                                     boolean hasAvgZone, int avgZone, boolean positionUnavailable) {
        try {
            boolean edge;
            synchronized (LOCK) {
                edge = (hasAvgZone != speedoHasAvg) || ((SystemClock.elapsedRealtime() - speedoAt) >= SPEEDO_STALE_MS);
                metric = isMetric;
                speedoLimitShown = maxSpeedRoad;
                speedoHasAvg = hasAvgZone;
                speedoAvgParam = avgZone;
                speedoAt = SystemClock.elapsedRealtime();
            }
            recompute();
            if (edge && (hasAvgZone || snapshot == null || !snapshot.inZone)) {
                if (hasAvgZone) {
                    Log.i(TAG, "speedometer entered avg zone: avgParam=" + avgZone
                            + " limitShown=" + maxSpeedRoad + " metric=" + isMetric + " posUnavail=" + positionUnavailable);
                }
                requestRender();
            }
        } catch (Throwable t) {
            // Speedometer JNI is hot; never log-spam or escape into Waze.
        }
    }

    /**
     * Car pill generator entry (Context, boolean night). The context is kept as it is: it carries the
     * car screen's density, the application's has the phone's.
     */
    public static void onCarPillRequest(Context context, boolean night) {
        if (context != null) carContext = context;
        carNight = night;
    }

    /**
     * Waze's car surface callback: the part of the map Android Auto leaves clear of its side cards. Waze
     * centres its bottom pill, so ours too, in it.
     */
    public static void onCarStableArea(Rect area) {
        try {
            carAreaW = area != null && area.right > area.left ? area.right - area.left : 0;
            Log.i(TAG, "car stable area " + area);
        } catch (Throwable t) {
            Log.w(TAG, "onCarStableArea: " + t);
        }
    }

    /**
     * Hook, first thing in the car's widget renderer: the widgets it draws (loader, speedometer, bottom
     * pill), with our bar as the pill inside a zone. Waze only calls it when its own pill changes, so
     * {@link #refreshCar} calls it again as our data moves. Returns the input object otherwise.
     */
    public static Object onCarWidgets(Object renderer, Object widgets) {
        try {
            if (Looper.myLooper() != Looper.getMainLooper()) return widgets;
            // Android Auto alone: Waze's phone screen, which starts the loop, may never open.
            if (!started && carContext != null) startNow(carContext);
            if (!redrawing) {
                carRenderer = new WeakReference<>(renderer);
                carWidgets = widgets;
            }
            Snapshot s = snapshot;
            carDrawn = carKey(s);
            if (carDrawn.isEmpty()) return withPill(widgets, null);
            boolean speedometer = (Boolean) widgets.getClass().getMethod("b").invoke(widgets);
            return withPill(widgets, drawCarBar(carContext, carNight, s, speedometer));
        } catch (Throwable t) {
            if (carPillWraps == 0) Log.w(TAG, "car pill skipped: " + t);
            return widgets;
        }
    }

    private static boolean redrawing;

    /** What the car bar shows, "" for Waze's own pill: a new drawing only when it changes. */
    private static String carKey(Snapshot s) {
        if (s == null || !s.inZone || carContext == null || !defaultCarBar()
                || !ForsighSettings.flag(PREF_KEY, false)) return "";
        return s.avgKmh + "|" + s.limitKmh + "|" + s.band + "|" + (s.leftM < 0 ? "" : RadarApi.distance(s.leftM))
                + "|" + Math.round(s.progress * 50) + "|" + carNight + "|" + carAreaW + "|" + T.lang() + RadarApi.speedUnit();
    }

    /** Has the car draw its widgets again when our bar appears, changes or ends. Main thread. */
    private static void refreshCar() {
        Object renderer = carRenderer.get(), widgets = carWidgets;
        if (renderer == null || widgets == null || carKey(snapshot).equals(carDrawn)) return;
        redrawing = true;
        try {
            for (Method m : renderer.getClass().getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == widgets.getClass() && m.getReturnType() == void.class) {
                    m.invoke(renderer, widgets);
                    return;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "car redraw: " + t);
        } finally {
            redrawing = false;
        }
    }

    /** A copy of Waze's widgets with [bar] as the bottom pill; the same object for a null [bar]. */
    private static Object withPill(Object widgets, Bitmap bar) throws ReflectiveOperationException {
        Class<?> c = widgets.getClass();
        Object pill = c.getMethod("c").invoke(widgets);
        if (pill != null) pillClass = pill.getClass();
        if (bar == null || pillClass == null) return widgets;
        Object ours = pillClass.getConstructor(Bitmap.class).newInstance(bar);
        int n = ++carPillWraps;
        long now = SystemClock.elapsedRealtime();
        if (n == 1 || now - lastWrapLogAt > 15_000L) {
            lastWrapLogAt = now;
            Log.i(TAG, "car bar #" + n + " " + bar.getWidth() + "x" + bar.getHeight() + " " + carDrawn);
        }
        for (java.lang.reflect.Constructor<?> k : c.getConstructors()) {
            if (k.getParameterTypes().length == 3) {
                return k.newInstance(c.getMethod("a").invoke(widgets), c.getMethod("b").invoke(widgets), ours);
            }
        }
        return widgets;
    }

    // ------------------------------------------------------------------ state + phone HUD

    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            try {
                recompute();
                renderPhone();
                refreshCar();
            } catch (Throwable t) {
                Log.w(TAG, "tick: " + t);
            }
            MAIN.postDelayed(this, 1000L);
        }
    };

    private static final Runnable RENDER = new Runnable() {
        @Override
        public void run() {
            try {
                renderPhone();
            } catch (Throwable t) {
                Log.w(TAG, "render: " + t);
            }
        }
    };

    private static void requestRender() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            renderPhone();
        } else {
            MAIN.removeCallbacks(RENDER);
            MAIN.postDelayed(RENDER, 150L);
        }
    }

    private static void recompute() {
        long now = SystemClock.elapsedRealtime();
        int tolPct = safeTolPct();
        int tolMin = safeTolMin();
        synchronized (LOCK) {
            boolean legFresh = legacyActive && (now - legacyAt) < LEGACY_STALE_MS;
            boolean insFresh = insightLeftM >= 0 && (now - insightAt) < INSIGHT_STALE_MS;
            boolean spFresh = (now - speedoAt) < SPEEDO_STALE_MS;
            boolean spZone = spFresh && speedoHasAvg;

            boolean inZone = legFresh || insFresh || spZone;
            int avgKmh = -1;
            if (spFresh && speedoHasAvg && speedoAvgParam >= 0) {
                avgKmh = ZoneBarLogic.avgParamToKmh(speedoAvgParam, metric);
            }
            // Waze repeats the speedometer only when it changes: its last limit stays right on a stopped car.
            int limitKmh = ZoneBarLogic.shownLimitToKmh(speedoLimitShown, metric);

            int leftM = -1;
            String source;
            if (legFresh) {
                leftM = legacyLeftM;
                source = "legacy";
            } else if (insFresh) {
                leftM = insightLeftM;
                source = "insights";
            } else {
                source = "speedometer";
            }
            float progress = ZoneBarLogic.fromRemaining(entryLeftM, leftM);
            if (avgKmh < 0 && leftM >= 0) {
                long until = ZoneBarLogic.averageUntil(legFresh ? leftAt : insightAt, now);
                avgKmh = ZoneBarLogic.averageKmh(entryLeftM - leftM, until - entryAt);
            }
            int band = ZoneBarLogic.band(avgKmh, limitKmh, tolPct, tolMin);
            snapshot = new Snapshot(inZone, avgKmh, limitKmh, leftM, progress, band, source);
        }
    }

    private static void renderPhone() {
        Context c = app;
        Snapshot s = snapshot;
        if (c == null || s == null) return;
        boolean on = ForsighSettings.isEnabled(c, PREF_KEY, false);
        // The driving assistant's section card says more (the speed to keep): never both.
        if (!on || !s.inZone || Sections.active()) {
            if (hudShowing) {
                Hud.clear(HUD_ID);
                hudShowing = false;
                lastLoggedInZone = false;
            }
            return;
        }
        int color = s.band == ZoneBarLogic.RED_BAND ? Hud.RED : (s.band == ZoneBarLogic.AMBER_BAND ? Hud.AMBER : Hud.GREEN);
        Hud.setProgress(HUD_ID, phoneText(s), color, 85, 5000L, s.progress);
        hudShowing = true;

        long now = SystemClock.elapsedRealtime();
        if (lastLoggedInZone != s.inZone || now - lastLogAt > 15_000L) {
            lastLogAt = now;
            lastLoggedInZone = true;
            Log.i(TAG, String.format(Locale.US,
                    "phone bar showing source=%s avgKmh=%d limitKmh=%d leftM=%d progress=%.2f band=%d",
                    s.source, s.avgKmh, s.limitKmh, s.leftM, s.progress, s.band));
        }
    }

    /** The phone card's lines, in the words of the driving assistant's section card (34 languages). */
    private static String phoneText(Snapshot s) {
        String unit = RadarApi.speedUnit();
        String left = s.leftM >= 0 ? RadarApi.distance(s.leftM) : "";
        if (s.avgKmh >= 0 && s.limitKmh > 0) {
            String text = T.f("Avg %1$d / %2$d %3$s · %4$s", RadarApi.speed(s.avgKmh), RadarApi.speed(s.limitKmh),
                    unit, left);
            if (left.isEmpty()) text = text.replace(" · ", "");
            return s.band == ZoneBarLogic.GREEN_BAND ? text : text + "\n" + T.t("Average above the limit");
        }
        String text = s.avgKmh >= 0 ? T.f("Section: average %1$d %2$s", RadarApi.speed(s.avgKmh), unit)
                : s.limitKmh > 0 ? T.f("Section control: limit %1$d %2$s", RadarApi.speed(s.limitKmh), unit)
                : T.t("Section control");
        return left.isEmpty() ? text : text + "\n" + left;
    }

    private static int safeTolPct() {
        try {
            int v = defaultTolerancePercent();
            return v < 0 ? 0 : Math.min(50, v);
        } catch (Throwable t) {
            return 6;
        }
    }

    private static int safeTolMin() {
        try {
            int v = defaultToleranceMin();
            return v < 0 ? 0 : Math.min(50, v);
        } catch (Throwable t) {
            return 6;
        }
    }

    // ------------------------------------------------------------------ car pill bitmap (ours)

    // The car card in its own units (one is a dp of the car map), and Waze's speedometer with its margin
    private static final int CAR_W = 128, CAR_MIN_W = 104, CAR_H = 68, CAR_SHADOW = 12, SPEEDOMETER_DP = 88;

    /**
     * A compact card: Waze centres its bottom pill in the map's stable area without minding the
     * speedometer in the right corner, and with AA's guidance cards shown little room is left between
     * them. Car map zoom enlarges the card as it does the speedometer, as far as that room allows.
     */
    private static Bitmap drawCarBar(Context ctx, boolean night, Snapshot s, boolean speedometer) {
        DisplayMetrics m = ctx.getResources().getDisplayMetrics();
        float dp = m.density;
        float map = m.densityDpi > 0 ? dp * CarMapZoom.dpi(m.densityDpi) / m.densityDpi : dp;
        int areaW = carAreaW;
        int speedoW = speedometer ? Math.round(SPEEDOMETER_DP * map) : 0;
        int gap = Math.round(4 * dp);
        int w = ZoneBarLogic.carBarWidth(Math.round(CAR_W * map), Math.round(CAR_MIN_W * dp), areaW, speedoW, gap);
        float u = w / (float) CAR_W;
        float text = u * m.scaledDensity / m.density;
        int h = Math.round(CAR_H * u);

        // Waze's own pill has a 12 dp clear margin (its shadow) and is placed with it: without one, the card
        // goes past the bottom of the screen when the car map zoom is raised. More on the right shifts the
        // card left, off the speedometer.
        int margin = Math.round(CAR_SHADOW * map);
        int pad = ZoneBarLogic.carBarPad(w, areaW, speedoW, gap);
        Bitmap bm = Bitmap.createBitmap(w + 2 * margin + pad + 3 & ~3, h + 2 * margin + 3 & ~3, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bm);
        canvas.translate(margin, margin);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF box = new RectF(0, 0, w, h);

        int bg = night ? 0xF2181B20 : 0xF5FFFFFF;
        int fg = night ? Color.WHITE : 0xFF1B1F24;
        int sub = night ? 0xFFB0BEC5 : 0xFF546E7A;
        int track = night ? 0x33FFFFFF : 0x1A000000;
        int accent = s.band == ZoneBarLogic.RED_BAND ? Hud.RED : (s.band == ZoneBarLogic.AMBER_BAND ? Hud.AMBER : Hud.GREEN);

        p.setColor(bg);
        canvas.drawRoundRect(box, 12 * u, 12 * u, p);

        // Left accent stripe
        p.setColor(accent);
        canvas.drawRect(0, 10 * u, 4 * u, h - 10 * u, p);

        // First row: the average, big, with what it is and its unit beside it
        float left = 11 * u;
        p.setColor(fg);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(31 * text);
        String avgStr = s.avgKmh >= 0 ? String.valueOf(RadarApi.speed(s.avgKmh)) : "--";
        canvas.drawText(avgStr, left, 33 * u, p);
        float labelX = left + p.measureText(avgStr) + 5 * u;

        p.setTypeface(Typeface.DEFAULT);
        p.setColor(sub);
        drawFitted(canvas, p, T.t("AVG"), labelX, 20 * u, 12 * text, w - labelX - 6 * u);
        drawFitted(canvas, p, RadarApi.speedUnit(), labelX, 33 * u, 12 * text, w - labelX - 6 * u);

        // Second row: the limit, and the distance left on the right
        String limit = s.limitKmh > 0 ? "/ " + RadarApi.speed(s.limitKmh) : "";
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(fg);
        drawFitted(canvas, p, limit, left, 53 * u, 17 * text, w / 2f - left);
        float limitEnd = limit.isEmpty() ? left : left + p.measureText(limit) + 6 * u;
        p.setTypeface(Typeface.DEFAULT);
        p.setColor(sub);
        p.setTextAlign(Paint.Align.RIGHT);
        String distance = s.leftM >= 0 ? RadarApi.distance(s.leftM) : "";
        drawFitted(canvas, p, distance, w - 9 * u, 53 * u, 15 * text, w - 9 * u - limitEnd);
        p.setTextAlign(Paint.Align.LEFT);

        // Progress bar across the bottom of the card
        float barLeft = 11 * u;
        float barRight = w - 9 * u;
        RectF trackRect = new RectF(barLeft, h - 9 * u, barRight, h - 4 * u);
        p.setColor(track);
        canvas.drawRoundRect(trackRect, 2.5f * u, 2.5f * u, p);
        if (s.progress >= 0f) {
            float end = barLeft + (barRight - barLeft) * ZoneBarLogic.clamp01(s.progress);
            if (end - barLeft >= 4 * u) {
                RectF fillRect = new RectF(barLeft, h - 9 * u, end, h - 4 * u);
                p.setColor(accent);
                canvas.drawRoundRect(fillRect, 2.5f * u, 2.5f * u, p);
            }
        }
        return bm;
    }

    /** Draws [s] at [size], smaller if it would be wider than [maxW]: translations and units differ. */
    private static void drawFitted(Canvas canvas, Paint p, String s, float x, float y, float size, float maxW) {
        p.setTextSize(size);
        float width = p.measureText(s);
        if (width > maxW && maxW > 0) p.setTextSize(size * maxW / width);
        canvas.drawText(s, x, y, p);
    }

    private static Method method(Class<?> cls, String name, Method cached) {
        if (cached != null && cached.getDeclaringClass().isAssignableFrom(cls)) return cached;
        try {
            return cls.getMethod(name);
        } catch (Throwable t) {
            return null;
        }
    }

    private static int asInt(Object value, int fallback) {
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }
}
