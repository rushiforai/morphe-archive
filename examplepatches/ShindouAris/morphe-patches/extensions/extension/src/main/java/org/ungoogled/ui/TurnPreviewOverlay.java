package org.ungoogled.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Transparent window overlay synced to Maps' DecorView PreDraw pass. Conceals Maps' native turn card
 * (routing touches inside the compact card/pill/lane to the banner and letting the exposed map strip
 * pass through to Maps) and renders the compact visual turn preview + native lane strip.
 */
@SuppressLint("ViewConstructor")
final class TurnPreviewOverlay extends View implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final String TAG = "UA-TURN-OVL";
    private static final String PHONE_OVERLAY_CLASS = "org.ungoogled.car.PhoneOverlay";
    private static final WeakHashMap<Window, WeakReference<TouchCallback>> TOUCH_CALLBACKS = new WeakHashMap<>();
    private static final float MIN_OVERLAY_WIDTH_DP = 260f;
    private static final float MIN_OVERLAY_HEIGHT_DP = 240f;
    private static final long AUTO_SLIDE_GRACE_MS = 1200L;
    private static final long USER_SWIPE_COOLDOWN_MS = 1200L;
    private static final int TRANS_IDLE = 0;
    private static final int TRANS_EXITING = 1;
    private static final int TRANS_FADING = 2;
    private static final long MAX_TOTAL_EXIT_MS = 4500L;

    static boolean shouldCrossFadeToNext(boolean nextActiveUseV2, boolean nextHasMapPreview) {
        return nextActiveUseV2 && nextHasMapPreview;
    }

    private final TurnPreview host;
    private final Window window;
    private final FrameLayout decor;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private final SharedPreferences mapsPrefs;
    private final TurnPreviewRenderer renderer;
    private final TurnPreviewMapRenderer mapRenderer;
    private final TurnPreviewTileStore tileStore;
    private final int longPressTimeout;

    private float density;
    private float scaledDensity;
    private int touchSlop;
    private int nightOverride;
    private boolean enabled;
    private String lastLocaleTag = Locale.getDefault().toLanguageTag();

    private final Rect nextAnchorRect = new Rect();
    private final RectF customCardRect = new RectF();
    private final RectF customPillRect = new RectF();
    private final RectF customLaneRect = new RectF();
    private final int[] touchLoc = new int[2];

    private TouchCallback touchCallback;
    private boolean bannerAvailable;
    private boolean tracking;
    private boolean swallowGesture;
    private boolean remapToAnchor;
    private float remapOffsetX;
    private float remapOffsetY;
    private boolean bypassingTouch;
    private float downX;
    private float downY;
    private float lastX;
    private float lastY;
    private long downTime;

    // Resolved at patch time via Res so APKEditor-merged APKs (where getIdentifier returns 0) still work.
    private final int idCurrentStep = Res.id_current_step_container;
    private final int idTripViewPager = Res.id_trip_view_pager;
    private final int idStatusContainer = Res.id_status_container;
    private final int idStepCard = Res.id_step_instruction_container;
    private final int idNextCard = Res.id_next_step_instruction_container;
    private final int idLaneList = Res.id_lane_guidance_list;
    private final int idManeuverImage = Res.id_maneuver_image;
    private final int idPagerControls = Res.id_button_sheet_controls_container;
    private final int idCardButtons = Res.id_button_sheet_container;

    private final Rect pagerRect = new Rect();
    private final Rect stepRect = new Rect();
    private final Rect occRect = new Rect();
    private final int[] winLoc = new int[2];
    private final Rect anchorRect = new Rect();

    private WeakReference<View> cachedStatus = new WeakReference<>(null);
    private WeakReference<View> cachedPager = new WeakReference<>(null);
    private WeakReference<View> cachedCurrentStep = new WeakReference<>(null);
    private WeakReference<View> cachedBannerHost = new WeakReference<>(null);

    private View bestStepCard;
    private int bestStepDist;

    private TurnPreviewData data;
    private boolean active;
    private boolean closed;
    private boolean showNextPill;
    private boolean activeShowNextPill;
    private boolean activeRtl;
    private boolean activeNight;
    private int style;
    private boolean tileListening;
    private boolean activeUseV2;
    private boolean activeMapNight;
    private int tileGeneration;
    private int activeTileGeneration;
    private long lastPrefetchCurKey;
    private boolean lastPrefetchNight;
    private float lastPrefetchCardW;

    private static int prefetchPriorityFor(int index) {
        switch (index) {
            case 0: return TurnPreviewTileStore.PRIO_PREFETCH_STEP1;
            case 1: return TurnPreviewTileStore.PRIO_PREFETCH_STEP2;
            default: return TurnPreviewTileStore.PRIO_PREFETCH_STEP3;
        }
    }

    private void resetPrefetchState() {
        lastPrefetchCurKey = 0L;
        lastPrefetchNight = false;
        lastPrefetchCardW = 0f;
    }

    // Negative-cache: decor.findViewById is a full tree walk, and PreDraw asks every frame.
    private static final long VIEW_MISS_RETRY_MS = 250L;
    private long nextStatusLookupMs;
    private long nextPagerLookupMs;
    private long nextCurrentStepLookupMs;
    // TILES_READY evaluation cache (same generation/key/night/card width -> skip 16 cache gets).
    private int lastEvalTileGen = -1;
    private long lastEvalMapKey;
    private boolean lastEvalMapNight;
    private float lastEvalCardW;
    private int lastEvalTileState = TurnPreviewMapRenderer.TILES_LOADING;

    private Bitmap curIconBitmap;
    private Canvas curIconCanvas;
    private long curIconMapKey;
    private Object curIconDrawable;
    private boolean curIconValid;
    private Bitmap exitIconBitmap;
    private Canvas exitIconCanvas;
    private boolean exitIconValid;

    private boolean userTouchingBanner;
    private boolean userSwipingPager;
    private long lastUserSwipeEndMs;
    private long autoSlideSinceMs;

    private int transPhase = TRANS_IDLE;
    private TurnPreviewData exitData;
    private float exitStartDistM;
    private float exitSpeedMps = TurnPreviewMapRenderer.DEFAULT_SPEED_MPS;
    private long exitStartMs;
    private long exitClearedAtMs;
    private long fadeStartMs;
    private final RectF exitCardRect = new RectF();
    private float exitCardScale;
    private boolean exitMapNight;
    private boolean exitShowNextPill;
    private int nextTileState = TurnPreviewMapRenderer.TILES_LOADING;

    private long interpMapKey;
    private float interpFromDistM;
    private float interpToDistM;
    private long interpStartMs;
    private long interpDurationMs = 1L;
    private float lastSnapDistM;
    private long lastSnapTimeMs;
    private float smoothSpeedMps = TurnPreviewMapRenderer.DEFAULT_SPEED_MPS;
    private boolean interpPendingFinalDraw;
    private boolean animFrameScheduled;
    private final Runnable animFrameRunnable = () -> {
        animFrameScheduled = false;
        onAnimationFrame();
    };
    private final TurnPreviewTileStore.Listener tileListener = () -> {
        if (closed) return;
        tileGeneration++;
        syncWithMapsTree();
        invalidate();
    };

    private final Runnable longPressRunnable = this::triggerLongPress;

    private final ConcealedView concealedStep = new ConcealedView();
    private final ConcealedView concealedNext = new ConcealedView();
    private final ConcealedView concealedPager = new ConcealedView();

    private View activeManeuverView;
    private Object activeManeuverDrawable;
    private View activeLaneView;
    private Object activeLaneModel;
    private Object resolvedLaneModel;
    private int activeLaneW;
    private int activeLaneH;

    // Obfuscated fields verified against Google Maps 26.44.06.1006895251:
    // trip_view_pager parent.a -> pager adapter, adapter.n -> step index offset.
    private Method pagerCurrentItem;
    private Class<?> pagerParentClass;
    private Field pagerAdapterField;
    private Field adapterOffsetField;
    private boolean pagerReflectFailed;

    // TurnCardLaneGuidanceListView.a -> current lane model (Lbluc; in 26.44.06.1006895251).
    private Field laneModelField;
    private Class<?> laneViewClass;
    private boolean laneReflectFailed;

    private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
        syncWithMapsTree();
        return true;
    };

    TurnPreviewOverlay(TurnPreview host, Window window, FrameLayout decor, int nightOverride) {
        super(decor.getContext());
        this.host = host;
        this.window = window;
        this.decor = decor;
        this.nightOverride = nightOverride;
        Context ctx = decor.getContext();
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        this.density = dm.density > 0f ? dm.density : 1f;
        this.scaledDensity = dm.scaledDensity > 0f ? dm.scaledDensity : this.density;
        this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        this.longPressTimeout = Math.max(250, ViewConfiguration.getLongPressTimeout());
        this.renderer = new TurnPreviewRenderer(this.density, this.scaledDensity);
        this.mapRenderer = new TurnPreviewMapRenderer(this.renderer, this.density, this.scaledDensity);
        this.tileStore = TurnPreviewTileStore.getInstance(ctx);
        this.style = TurnPreview.style(ctx);
        this.prefs = ctx.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
        this.mapsPrefs = ctx.getSharedPreferences(TurnPreview.MAPS_PREFS, Context.MODE_PRIVATE);
        this.enabled = TurnPreview.enabled(ctx);

        setClickable(false);
        setFocusable(false);
        setWillNotDraw(false);
        setBackground(null);

        decor.addView(this, findOverlayInsertIndex(decor), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        decor.getViewTreeObserver().addOnPreDrawListener(preDrawListener);
        prefs.registerOnSharedPreferenceChangeListener(this);
        mapsPrefs.registerOnSharedPreferenceChangeListener(this);
        attachTouchCallback();
        syncTileListener();
    }

    private void syncTileListener() {
        boolean want = !closed && enabled && style == TurnPreview.STYLE_V2;
        if (want && !tileListening) {
            tileStore.setListener(tileListener);
            tileListening = true;
        } else if (!want && tileListening) {
            tileStore.clearListener(tileListener);
            tileListening = false;
        }
    }

    private void resetViewLookupCooldowns() {
        nextStatusLookupMs = 0L;
        nextPagerLookupMs = 0L;
        nextCurrentStepLookupMs = 0L;
    }

    private void resetTileEvalCache() {
        lastEvalTileGen = -1;
        lastEvalMapKey = 0L;
        lastEvalCardW = 0f;
        lastEvalTileState = TurnPreviewMapRenderer.TILES_LOADING;
    }

    private static int findOverlayInsertIndex(FrameLayout decor) {
        int count = decor.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = decor.getChildAt(i);
            if (child == Shapes.navTiles || PHONE_OVERLAY_CLASS.equals(child.getClass().getName())) {
                return i;
            }
        }
        return count;
    }

    private void refreshMetrics() {
        Context ctx = getContext();
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        float d = dm.density > 0f ? dm.density : 1f;
        float sd = dm.scaledDensity > 0f ? dm.scaledDensity : d;
        if (d != density || sd != scaledDensity) {
            density = d;
            scaledDensity = sd;
            touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
            renderer.updateMetrics(d, sd);
            mapRenderer.updateMetrics(d, sd);
        }
    }

    void onSnapshot(TurnPreviewData next) {
        if (closed) return;
        resetViewLookupCooldowns();
        TurnPreviewData prev = data;
        long now = SystemClock.uptimeMillis();
        if (next == null) {
            cancelTransition();
            cancelAnimFrame();
            interpMapKey = 0L;
            data = null;
            bannerAvailable = false;
            cancelPendingLongPress();
            deactivate();
            return;
        }
        boolean sameDisplay = prev != null && active && transPhase == TRANS_IDLE && prev.sameDisplay(next);
        boolean sameMapKey = prev != null && prev.mapPreview != null && next.mapPreview != null
                && prev.mapPreview.key == next.mapPreview.key;
        boolean sameRoundabout = prev != null && prev.mapPreview != null && next.mapPreview != null
                && prev.mapPreview.isRoundabout && next.mapPreview.isRoundabout
                && prev.mapPreview.entryVertex == next.mapPreview.entryVertex
                && prev.mapPreview.exitVertex == next.mapPreview.exitVertex;
        if (sameMapKey) {
            long dtMs = lastSnapTimeMs > 0L ? (now - lastSnapTimeMs) : 0L;
            smoothSpeedMps = TurnPreviewMapRenderer.updateSpeedEma(smoothSpeedMps,
                    lastSnapDistM, next.vehicleDistM, dtMs / 1000f);
            interpFromDistM = currentDisplayVehicleDistM(now, prev);
            interpToDistM = next.vehicleDistM;
            interpStartMs = now;
            interpDurationMs = Math.max(300L, Math.min(1100L, dtMs > 0L ? dtMs : 1000L));
            interpPendingFinalDraw = Math.abs(interpToDistM - interpFromDistM) >= 0.05f;
            lastSnapDistM = next.vehicleDistM;
            lastSnapTimeMs = now;
        } else if (prev != null && prev.mapPreview != null && active && activeUseV2
                && style == TurnPreview.STYLE_V2 && host != null && !host.temporaryStock
                && !userSwipingPager && !TurnPreviewData.isDestination(prev.mapPreview.maneuver)
                && next.rawStepNumber > prev.rawStepNumber && !sameRoundabout) {
            float curPrevDist = currentDisplayVehicleDistM(now, prev);
            if (transPhase == TRANS_IDLE
                    && curPrevDist <= Math.max(45f, prev.mapPreview.spanMeters * 0.45f)) {
                exitData = prev;
                exitStartDistM = curPrevDist;
                exitSpeedMps = clampF(smoothSpeedMps, TurnPreviewMapRenderer.MIN_SPEED_MPS,
                        TurnPreviewMapRenderer.MAX_SPEED_MPS);
                exitStartMs = now;
                exitClearedAtMs = 0L;
                exitCardRect.set(customCardRect);
                exitCardScale = density > 0f ? customCardRect.width() / (156f * density) : 1f;
                exitMapNight = activeMapNight;
                exitShowNextPill = showNextPill && prev.stepCount >= 2;
                freezeCurIconForExit(prev.mapPreview.key);
                mapRenderer.resetLastReachedEnd();
                transPhase = TRANS_EXITING;
                nextTileState = TurnPreviewMapRenderer.TILES_LOADING;
            } else {
                cancelTransition();
            }
            resetInterpolation(next, now);
        } else {
            if (transPhase != TRANS_IDLE
                    && (prev == null || next.rawStepNumber != prev.rawStepNumber)) {
                cancelTransition();
            }
            resetInterpolation(next, now);
        }
        data = next;
        syncWithMapsTree();
        if (host != null && !host.temporaryStock) {
            boolean anim = shouldAnimate(now);
            if (!sameDisplay || anim) {
                invalidate();
            }
            if (anim) {
                scheduleAnimFrame();
            }
        }
    }

    private void resetInterpolation(TurnPreviewData next, long now) {
        interpMapKey = next != null && next.mapPreview != null ? next.mapPreview.key : 0L;
        interpFromDistM = next != null ? next.vehicleDistM : 0f;
        interpToDistM = interpFromDistM;
        interpStartMs = now;
        interpDurationMs = 1L;
        lastSnapDistM = interpFromDistM;
        lastSnapTimeMs = now;
        interpPendingFinalDraw = false;
    }

    private float currentDisplayVehicleDistM(long now, TurnPreviewData target) {
        if (target == null || target.mapPreview == null || target.mapPreview.key != interpMapKey) {
            return target != null ? target.vehicleDistM : 0f;
        }
        return TurnPreviewMapRenderer.interpolateDistM(interpFromDistM, interpToDistM,
                now - interpStartMs, interpDurationMs);
    }

    private boolean shouldAnimate(long now) {
        if (closed || !active || data == null) return false;
        if (transPhase == TRANS_EXITING || transPhase == TRANS_FADING) return true;
        if (transPhase != TRANS_IDLE) return false;
        if (!activeUseV2 || data.mapPreview == null) return false;
        if (Math.min(interpFromDistM, interpToDistM) > data.mapPreview.spanMeters * 0.95f) return false;
        if (Math.abs(interpToDistM - interpFromDistM) < 0.05f) return false;
        long elapsed = now - interpStartMs;
        return elapsed >= 0L && elapsed < interpDurationMs;
    }

    private void scheduleAnimFrame() {
        if (closed || animFrameScheduled) return;
        animFrameScheduled = true;
        postOnAnimation(animFrameRunnable);
    }

    private void cancelAnimFrame() {
        removeCallbacks(animFrameRunnable);
        animFrameScheduled = false;
        interpPendingFinalDraw = false;
    }

    private void cancelTransition() {
        transPhase = TRANS_IDLE;
        exitData = null;
        exitIconValid = false;
        exitClearedAtMs = 0L;
        mapRenderer.resetLastReachedEnd();
    }

    private void onAnimationFrame() {
        if (closed || !active || data == null || (host != null && host.temporaryStock)) {
            cancelTransition();
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (transPhase == TRANS_EXITING && exitData != null && exitData.mapPreview != null) {
            float exitDistM = exitStartDistM - exitSpeedMps * ((now - exitStartMs) / 1000f);
            if (exitClearedAtMs == 0L && TurnPreviewMapRenderer.isExitCleared(exitData.mapPreview, exitDistM)) {
                exitClearedAtMs = now;
            }
            long armElapsed = exitClearedAtMs > 0L ? (now - exitClearedAtMs) : 0L;
            int nextDistM = data.stepCount > 0 && data.steps[0] != null ? data.steps[0].distMeters : 100;
            long armTargetMs = TurnPreviewMapRenderer.computeExitArmTargetMs(nextDistM, exitSpeedMps);
            boolean nextReady = data.mapPreview == null || nextTileState != TurnPreviewMapRenderer.TILES_LOADING;
            boolean totalCap = (now - exitStartMs) >= MAX_TOTAL_EXIT_MS;
            boolean armDone = exitClearedAtMs > 0L && (armElapsed >= armTargetMs || mapRenderer.lastReachedEnd());
            boolean waitDone = nextReady || armElapsed >= armTargetMs + TurnPreviewMapRenderer.computeExitExtraWaitMs(nextDistM);
            if (totalCap || (armDone && waitDone)) {
                transPhase = TRANS_FADING;
                fadeStartMs = now;
                syncWithMapsTree();
                if (!shouldCrossFadeToNext(activeUseV2, data != null && data.mapPreview != null)) {
                    cancelTransition();
                }
            }
            invalidate();
            scheduleAnimFrame();
            return;
        }
        if (transPhase == TRANS_FADING) {
            if (now - fadeStartMs >= TurnPreviewMapRenderer.FADE_MS) {
                cancelTransition();
                syncWithMapsTree();
                invalidate();
                if (shouldAnimate(now)) scheduleAnimFrame();
                return;
            }
            invalidate();
            scheduleAnimFrame();
            return;
        }
        if (shouldAnimate(now)) {
            invalidate();
            scheduleAnimFrame();
        } else if (interpPendingFinalDraw) {
            interpPendingFinalDraw = false;
            invalidate();
        }
    }

    private View resolveActiveManeuverView(View stepCard) {
        if (idManeuverImage == 0 || stepCard == null) return null;
        View v = stepCard.findViewById(idManeuverImage);
        if (v == null || v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) return null;
        View cur = v;
        while (cur != null) {
            if (cur.getVisibility() != View.VISIBLE) return null;
            if (cur == stepCard) break;
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        if (cur != stepCard) return null;
        if (v instanceof ImageView && ((ImageView) v).getDrawable() == null) return null;
        int cw = v.getWidth() - v.getPaddingLeft() - v.getPaddingRight();
        int ch = v.getHeight() - v.getPaddingTop() - v.getPaddingBottom();
        if (cw <= 0 || ch <= 0) return null;
        return v;
    }

    private void ensureIconBitmaps() {
        int size = Math.max(48, Math.round(32f * density));
        if (curIconBitmap == null || curIconBitmap.isRecycled() || curIconBitmap.getWidth() != size) {
            if (curIconBitmap != null && !curIconBitmap.isRecycled()) curIconBitmap.recycle();
            curIconBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            curIconCanvas = new Canvas(curIconBitmap);
            curIconValid = false;
        }
        if (exitIconBitmap == null || exitIconBitmap.isRecycled() || exitIconBitmap.getWidth() != size) {
            if (exitIconBitmap != null && !exitIconBitmap.isRecycled()) exitIconBitmap.recycle();
            exitIconBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            exitIconCanvas = new Canvas(exitIconBitmap);
        }
    }

    private void captureCurIconIfNeeded(View maneuverView, long mapKey) {
        if (transPhase != TRANS_IDLE || autoSlideSinceMs != 0L || mapKey == 0L || maneuverView == null) return;
        Object dr = maneuverView instanceof ImageView ? ((ImageView) maneuverView).getDrawable() : maneuverView;
        if (curIconValid && curIconMapKey == mapKey && curIconDrawable == dr && !maneuverView.isDirty()) return;
        try {
            ensureIconBitmaps();
            if (curIconBitmap == null || curIconCanvas == null) return;
            curIconCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
            if (TurnPreviewMapRenderer.drawViewContentScaled(curIconCanvas, maneuverView, 0f, 0f,
                    curIconBitmap.getWidth())) {
                curIconValid = true;
                curIconMapKey = mapKey;
                curIconDrawable = dr;
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Cannot capture native maneuver icon", e);
        }
    }

    private void freezeCurIconForExit(long expectedMapKey) {
        exitIconValid = false;
        if (!curIconValid || curIconMapKey != expectedMapKey || curIconBitmap == null
                || curIconBitmap.isRecycled()) {
            return;
        }
        try {
            ensureIconBitmaps();
            if (exitIconBitmap == null || exitIconCanvas == null) return;
            exitIconCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
            exitIconCanvas.drawBitmap(curIconBitmap, 0f, 0f, null);
            exitIconValid = true;
        } catch (RuntimeException e) {
            Log.w(TAG, "Cannot freeze maneuver icon for exit", e);
            exitIconValid = false;
        }
    }

    private static float clampF(float v, float min, float max) {
        return v < min ? min : (v > max ? max : v);
    }

    void onHostPiPChanged(boolean inPiP) {
        if (closed) return;
        if (inPiP) {
            hideAndDeactivate();
        } else {
            resetViewLookupCooldowns();
            syncWithMapsTree();
            invalidate();
        }
    }

    void onHostPiPExited(int nightOverride) {
        if (closed) return;
        this.nightOverride = nightOverride;
        resetViewLookupCooldowns();
        resetTileEvalCache();
        int nextStyle = TurnPreview.style(getContext());
        if (nextStyle != style) {
            style = nextStyle;
            cancelTransition();
            cancelAnimFrame();
            resetPrefetchState();
        }
        syncTileListener();
        refreshMetrics();
    }

    void onHostResumed(int nightOverride) {
        if (closed) return;
        onHostPiPExited(nightOverride);
        syncWithMapsTree();
        invalidate();
    }

    void onWindowFocusLost() {
        cancelPendingLongPress();
        swallowGesture = false;
        remapToAnchor = false;
        userTouchingBanner = false;
        userSwipingPager = false;
    }

    @Override protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (closed) return;
        resetViewLookupCooldowns();
        resetTileEvalCache();
        if (transPhase == TRANS_FADING) cancelTransition();
        if (host != null) host.syncPiPState();
        refreshMetrics();
        String tag = Locale.getDefault().toLanguageTag();
        if (!tag.equals(lastLocaleTag)) {
            lastLocaleTag = tag;
            if (host != null) host.refreshMapsSettings(getContext(), true);
        }
        syncWithMapsTree();
        invalidate();
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed) resetViewLookupCooldowns();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if (closed) return;
        if (sharedPreferences == prefs) {
            if (TurnPreview.KEY_STYLE.equals(key)) {
                main.post(() -> {
                    if (closed) return;
                    int nextStyle = TurnPreview.style(getContext());
                    if (nextStyle == style) return;
                    style = nextStyle;
                    cancelTransition();
                    cancelAnimFrame();
                    resetPrefetchState();
                    resetTileEvalCache();
                    syncTileListener();
                    if (host != null) host.onStyleChanged(nextStyle);
                    syncWithMapsTree();
                    invalidate();
                });
                return;
            }
            if (!TurnPreview.KEY_ENABLED.equals(key)) return;
            main.post(() -> {
                if (closed) return;
                boolean on = TurnPreview.enabled(getContext());
                enabled = on;
                style = TurnPreview.style(getContext());
                resetPrefetchState();
                resetTileEvalCache();
                syncTileListener();
                if (!on) {
                    if (host != null) host.onPreferenceDisabled();
                    data = null;
                    bannerAvailable = false;
                    cancelPendingLongPress();
                    deactivate();
                    detachTouchCallback();
                } else {
                    if (host != null) host.onPreferenceEnabled(getContext());
                    attachTouchCallback();
                    syncWithMapsTree();
                    invalidate();
                }
            });
        } else if (sharedPreferences == mapsPrefs) {
            if (!TurnPreview.KEY_DISTANCE_UNITS.equals(key) && !TurnPreview.KEY_DARK_MODE.equals(key) && !Shapes.KEY_NAV_SCHEME.equals(key)) return;
            main.post(() -> {
                if (closed) return;
                nightOverride = Shapes.mapsNightMode(getContext());
                if (host != null) host.refreshMapsSettings(getContext(), true);
                syncWithMapsTree();
                invalidate();
            });
        }
    }

    private void hideAndDeactivate() {
        bannerAvailable = false;
        cancelPendingLongPress();
        deactivate();
    }

    private void syncWithMapsTree() {
        if (bypassingTouch) return;
        if (host != null) host.syncPiPState();
        if (closed || data == null || host == null || !enabled || host.isMapsInPiP()) {
            hideAndDeactivate();
            return;
        }
        refreshMetrics();
        int ow = getWidth();
        int oh = getHeight();
        if (ow <= 0 || oh <= 0 || ow < MIN_OVERLAY_WIDTH_DP * density || oh < MIN_OVERLAY_HEIGHT_DP * density) {
            hideAndDeactivate();
            return;
        }
        if (idStatusContainer != 0) {
            View status = resolveCachedStatus();
            if (status != null && status.getHeight() > 0) {
                hideAndDeactivate();
                return;
            }
        }

        View stepCard = null;
        View nextCard = null;
        View bannerHost = null;

        View pager = idTripViewPager != 0 ? resolveCachedPager() : null;
        if (pager != null && pager.getWidth() > 0 && pager.getHeight() > 0) {
            if (hasPagerControlsVisible(pager)) {
                hideAndDeactivate();
                return;
            }
            boolean pagerOnStep = isPagerShowingActiveStep(pager);
            boolean pagerVisible = pager.getGlobalVisibleRect(pagerRect);
            if (!pagerVisible) {
                hideAndDeactivate();
                return;
            }
            stepCard = findBestCenteredStepCard(pager, pagerRect.centerX());
            boolean centered = false;
            if (stepCard != null && stepCard.getGlobalVisibleRect(stepRect)) {
                centered = Math.abs(stepRect.centerX() - pagerRect.centerX()) <= 6f * density;
            }
            if (!pagerOnStep || !centered) {
                long now = SystemClock.uptimeMillis();
                boolean allowAutoGrace = active && !host.temporaryStock && !userSwipingPager
                        && (now - lastUserSwipeEndMs > USER_SWIPE_COOLDOWN_MS) && !anchorRect.isEmpty();
                if (allowAutoGrace) {
                    if (autoSlideSinceMs == 0L) autoSlideSinceMs = now;
                    if (now - autoSlideSinceMs < AUTO_SLIDE_GRACE_MS) {
                        concealedPager.conceal(pager);
                        if (stepCard != null) {
                            concealedStep.restore();
                            nextCard = findSiblingOrStepChild(stepCard, idNextCard);
                            concealedNext.conceal(nextCard);
                        }
                        if (data.mapPreview != null && style == TurnPreview.STYLE_V2) {
                            float keepLayoutScale = density > 0f
                                    ? customCardRect.width() / (156f * density) : 1f;
                            if (keepLayoutScale > 0f) {
                                boolean graceNight = Shapes.turnPreviewMapNight(getContext(), resolveNight(getResources().getConfiguration()));
                                nextTileState = mapRenderer.evaluateTiles(data.mapPreview, customCardRect,
                                        keepLayoutScale, graceNight, tileStore);
                                if (transPhase == TRANS_IDLE
                                        && nextTileState == TurnPreviewMapRenderer.TILES_FAILED && activeUseV2) {
                                    activeUseV2 = false;
                                    invalidate();
                                }
                            }
                        }
                        return;
                    }
                }
                autoSlideSinceMs = 0L;
                hideAndDeactivate();
                return;
            }
            autoSlideSinceMs = 0L;
            userSwipingPager = false;
            nextCard = findSiblingOrStepChild(stepCard, idNextCard);
            bannerHost = pager;
            ViewParent p = pager.getParent();
            if (p instanceof View) {
                View pv = (View) p;
                int ph = pv.getHeight();
                if (ph > 0 && ph < decor.getHeight() / 2 && ph <= pager.getHeight() + Math.round(16f * density)) {
                    bannerHost = pv;
                }
            }
        } else if (idCurrentStep != 0) {
            View currentStep = resolveCachedCurrentStep();
            if (currentStep == null || idStepCard == 0) {
                hideAndDeactivate();
                return;
            }
            stepCard = findShownById(currentStep, idStepCard);
            if (stepCard == null || !stepCard.getGlobalVisibleRect(stepRect)) {
                hideAndDeactivate();
                return;
            }
            userSwipingPager = false;
            if (idNextCard != 0) {
                nextCard = findShownById(currentStep, idNextCard);
            }
            bannerHost = currentStep.getHeight() > 0 && currentStep.getHeight() < decor.getHeight() / 2
                    ? currentStep : stepCard;
        } else {
            hideAndDeactivate();
            return;
        }

        if (idCardButtons != 0) {
            View btnSheet = findShownById(stepCard, idCardButtons);
            if (btnSheet != null && hasShownNonEmptyChild(btnSheet)) {
                hideAndDeactivate();
                return;
            }
        }

        if (stepRect.width() < 100f * density || stepRect.height() < 24f * density
                || stepRect.top >= decor.getHeight() / 2) {
            hideAndDeactivate();
            return;
        }

        if (hasOpaqueCoveringSibling(decor, stepCard, stepRect)) {
            hideAndDeactivate();
            return;
        }

        getLocationInWindow(winLoc);
        stepRect.offset(-winLoc[0], -winLoc[1]);
        boolean anchorChanged = !anchorRect.equals(stepRect);
        anchorRect.set(stepRect);

        nextAnchorRect.setEmpty();
        if (nextCard != null && nextCard.getGlobalVisibleRect(occRect)) {
            occRect.offset(-winLoc[0], -winLoc[1]);
            nextAnchorRect.set(occRect);
        }

        showNextPill = nextCard != null
                && nextCard.isShown()
                && nextCard.getWidth() > 0
                && nextCard.getHeight() > 0
                && !nextAnchorRect.isEmpty()
                && hasShownNonEmptyChild(nextCard);
        if (cachedBannerHost.get() != bannerHost) cachedBannerHost = new WeakReference<>(bannerHost);
        bannerAvailable = true;

        if (host.temporaryStock) {
            cancelTransition();
            cancelAnimFrame();
            resetPrefetchState();
            activeUseV2 = false;
            customCardRect.setEmpty();
            customPillRect.setEmpty();
            customLaneRect.setEmpty();
            concealedStep.restore();
            concealedNext.restore();
            concealedPager.restore();
            activeManeuverView = null;
            activeManeuverDrawable = null;
            boolean wasActive = active || activeLaneView != null;
            activeLaneView = null;
            activeLaneModel = null;
            activeLaneW = 0;
            activeLaneH = 0;
            active = false;
            if (wasActive) invalidate();
            return;
        }

        Configuration config = getResources().getConfiguration();
        boolean rtl = config != null && config.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        boolean night = resolveNight(config);

        if (pager != null) {
            concealedPager.conceal(pager);
            concealedStep.restore();
            concealedNext.conceal(nextCard);
        } else {
            concealedPager.restore();
            concealedStep.conceal(stepCard);
            concealedNext.conceal(nextCard);
        }

        View maneuverView = resolveActiveManeuverView(stepCard);
        Object maneuverDrawable = maneuverView instanceof ImageView
                ? ((ImageView) maneuverView).getDrawable() : maneuverView;
        if (transPhase == TRANS_IDLE && data.mapPreview != null) {
            captureCurIconIfNeeded(maneuverView, data.mapPreview.key);
        }

        resolvedLaneModel = null;
        View laneView = resolveActiveLaneView(stepCard);
        Object laneModel = resolvedLaneModel;
        int laneW = laneView != null ? laneView.getWidth() : 0;
        int laneH = laneView != null ? laneView.getHeight() : 0;

        boolean mapNight = Shapes.turnPreviewMapNight(getContext(), night);
        boolean exitingPhase = transPhase == TRANS_EXITING && exitData != null && exitData.mapPreview != null;
        boolean wantV2 = style == TurnPreview.STYLE_V2 && data.mapPreview != null;
        boolean useV2 = false;
        if (exitingPhase) {
            float mapScale = mapRenderer.computeLayout(exitData, anchorRect, ow, oh, exitShowNextPill, null, rtl,
                    customCardRect, customPillRect, customLaneRect);
            if (mapScale > 0f) {
                exitCardRect.set(customCardRect);
                exitCardScale = mapScale;
                exitMapNight = mapNight;
                nextTileState = data.mapPreview != null
                        ? mapRenderer.evaluateTiles(data.mapPreview, customCardRect, mapScale, mapNight, tileStore)
                        : TurnPreviewMapRenderer.TILES_READY;
            }
            useV2 = true;
        } else if (wantV2) {
            float mapScale = mapRenderer.computeLayout(data, anchorRect, ow, oh, showNextPill, laneView, rtl,
                    customCardRect, customPillRect, customLaneRect);
            if (mapScale > 0f) {
                if (host != null) host.updateLayoutHint(customCardRect.width(), density);
                int tileState;
                if (transPhase == TRANS_IDLE
                        && lastEvalTileState == TurnPreviewMapRenderer.TILES_READY
                        && lastEvalTileGen == tileGeneration
                        && lastEvalMapKey == data.mapPreview.key
                        && lastEvalMapNight == mapNight
                        && Math.abs(lastEvalCardW - customCardRect.width()) < 0.5f) {
                    tileState = TurnPreviewMapRenderer.TILES_READY;
                } else {
                    tileState = mapRenderer.evaluateTiles(data.mapPreview, customCardRect, mapScale, mapNight, tileStore);
                    lastEvalTileState = tileState;
                    lastEvalTileGen = tileGeneration;
                    lastEvalMapKey = data.mapPreview.key;
                    lastEvalMapNight = mapNight;
                    lastEvalCardW = customCardRect.width();
                }
                if (tileState == TurnPreviewMapRenderer.TILES_READY
                        || tileState == TurnPreviewMapRenderer.TILES_PARTIAL_READY) {
                    useV2 = true;
                }
                if (data.upcomingMapPreviews != null && data.upcomingMapPreviews.length > 0
                        && (lastPrefetchCurKey != data.mapPreview.key
                        || lastPrefetchNight != mapNight
                        || Math.abs(lastPrefetchCardW - customCardRect.width()) >= 0.5f)) {
                    long gen = tileStore.currentPrefetchGeneration();
                    if (gen == 0L) gen = tileStore.advancePrefetchGeneration();
                    for (int i = 0; i < data.upcomingMapPreviews.length; i++) {
                        if (data.upcomingMapPreviews[i] == null) continue;
                        mapRenderer.prefetch(data.upcomingMapPreviews[i], customCardRect, mapScale,
                                mapNight, prefetchPriorityFor(i), gen, tileStore);
                    }
                    lastPrefetchCurKey = data.mapPreview.key;
                    lastPrefetchNight = mapNight;
                    lastPrefetchCardW = customCardRect.width();
                }
            }
        }
        if (!useV2) {
            renderer.computeLayout(data, anchorRect, ow, oh, showNextPill, laneView, rtl,
                    customCardRect, customPillRect, customLaneRect);
        }

        boolean changed = !active
                || anchorChanged
                || activeShowNextPill != showNextPill
                || activeRtl != rtl
                || activeNight != night
                || activeLaneView != laneView
                || activeLaneModel != laneModel
                || activeLaneW != laneW
                || activeLaneH != laneH
                || (laneView != null && laneView.isDirty())
                || activeUseV2 != useV2
                || (useV2 && activeMapNight != mapNight)
                || activeTileGeneration != tileGeneration
                || activeManeuverView != maneuverView
                || activeManeuverDrawable != maneuverDrawable
                || (maneuverView != null && maneuverView.isDirty());
        active = true;
        activeShowNextPill = showNextPill;
        activeRtl = rtl;
        activeNight = night;
        activeManeuverView = maneuverView;
        activeManeuverDrawable = maneuverDrawable;
        activeLaneView = laneView;
        activeLaneModel = laneModel;
        activeLaneW = laneW;
        activeLaneH = laneH;
        activeUseV2 = useV2;
        activeMapNight = mapNight;
        activeTileGeneration = tileGeneration;
        if (changed) {
            invalidate();
        }
    }

    private View validCachedView(WeakReference<View> ref, int id) {
        View v = ref.get();
        if (v != null && v.getId() == id && v.isAttachedToWindow() && v.getRootView() == decor) {
            return v;
        }
        return null;
    }

    private View resolveCachedStatus() {
        if (idStatusContainer == 0) return null;
        View cached = validCachedView(cachedStatus, idStatusContainer);
        if (cached != null) return cached.isShown() ? cached : null;
        long now = SystemClock.uptimeMillis();
        if (now < nextStatusLookupMs) return null;
        View v = decor.findViewById(idStatusContainer);
        if (v == null) {
            nextStatusLookupMs = now + VIEW_MISS_RETRY_MS;
            return null;
        }
        nextStatusLookupMs = 0L;
        cachedStatus = new WeakReference<>(v);
        return v.isShown() ? v : null;
    }

    private View resolveCachedPager() {
        if (idTripViewPager == 0) return null;
        View cached = validCachedView(cachedPager, idTripViewPager);
        if (cached != null) return cached.isShown() ? cached : null;
        long now = SystemClock.uptimeMillis();
        if (now < nextPagerLookupMs) return null;
        View v = decor.findViewById(idTripViewPager);
        if (v == null) {
            nextPagerLookupMs = now + VIEW_MISS_RETRY_MS;
            return null;
        }
        nextPagerLookupMs = 0L;
        cachedPager = new WeakReference<>(v);
        return v.isShown() ? v : null;
    }

    private View resolveCachedCurrentStep() {
        if (idCurrentStep == 0) return null;
        View cached = validCachedView(cachedCurrentStep, idCurrentStep);
        if (cached != null) return cached.isShown() ? cached : null;
        long now = SystemClock.uptimeMillis();
        if (now < nextCurrentStepLookupMs) return null;
        View v = decor.findViewById(idCurrentStep);
        if (v == null) {
            nextCurrentStepLookupMs = now + VIEW_MISS_RETRY_MS;
            return null;
        }
        nextCurrentStepLookupMs = 0L;
        cachedCurrentStep = new WeakReference<>(v);
        return v.isShown() ? v : null;
    }

    private boolean resolveNight(Configuration config) {
        if (nightOverride != 0) {
            return nightOverride == Configuration.UI_MODE_NIGHT_YES;
        }
        return config != null
                && (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private boolean hasPagerControlsVisible(View pager) {
        Object parent = pager != null ? pager.getParent() : null;
        if (!(parent instanceof ViewGroup) || idPagerControls == 0) return false;
        View controls = ((ViewGroup) parent).findViewById(idPagerControls);
        return controls != null && controls.isShown() && hasShownNonEmptyChild(controls);
    }

    private boolean isPagerShowingActiveStep(View pager) {
        if (pagerReflectFailed) return false;
        Object parent = pager.getParent();
        try {
            if (pagerCurrentItem == null) {
                pagerCurrentItem = pager.getClass().getMethod("getCurrentItem");
            }
            if (parent != null && parent.getClass() != pagerParentClass) {
                pagerParentClass = parent.getClass();
                pagerAdapterField = pagerParentClass.getDeclaredField("a");
                pagerAdapterField.setAccessible(true);
                adapterOffsetField = pagerAdapterField.getType().getDeclaredField("n");
                adapterOffsetField.setAccessible(true);
            }
            int currentItem = (Integer) pagerCurrentItem.invoke(pager);
            if (pagerAdapterField != null && parent != null) {
                Object adapter = pagerAdapterField.get(parent);
                if (adapter != null) {
                    int offset = adapterOffsetField.getInt(adapter);
                    int expectedRaw = data.rawStepNumber - offset;
                    int expectedDisplay = data.displayStepNumber - offset;
                    return currentItem == expectedRaw || currentItem == expectedDisplay;
                }
            }
            return currentItem == data.rawStepNumber || currentItem == data.displayStepNumber;
        } catch (ReflectiveOperationException | RuntimeException e) {
            pagerReflectFailed = true;
            Log.w(TAG, "Cannot inspect trip_view_pager state", e);
            return false;
        }
    }

    private View findBestCenteredStepCard(View pager, int targetCenterX) {
        if (idStepCard == 0) return null;
        bestStepCard = null;
        bestStepDist = Integer.MAX_VALUE;
        collectBestStepCard(pager, targetCenterX);
        View match = bestStepCard;
        bestStepCard = null;
        return match;
    }

    private void collectBestStepCard(View view, int targetCenterX) {
        if (!view.isShown()) return;
        if (view.getId() == idStepCard) {
            if (view.getGlobalVisibleRect(occRect)) {
                int dist = Math.abs(occRect.centerX() - targetCenterX);
                if (bestStepCard == null || dist < bestStepDist) {
                    bestStepCard = view;
                    bestStepDist = dist;
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                collectBestStepCard(g.getChildAt(i), targetCenterX);
            }
        }
    }

    private View findSiblingOrStepChild(View stepCard, int targetId) {
        if (targetId == 0) return null;
        Object p1 = stepCard.getParent();
        if (p1 instanceof ViewGroup) {
            View match = findShownById((ViewGroup) p1, targetId);
            if (match != null) return match;
            Object p2 = ((ViewGroup) p1).getParent();
            if (p2 instanceof ViewGroup && ((ViewGroup) p2).getId() == idCurrentStep) {
                return findShownById((ViewGroup) p2, targetId);
            }
        }
        return null;
    }

    private View resolveActiveLaneView(View stepCard) {
        if (idLaneList == 0) return null;
        View lane = stepCard.findViewById(idLaneList);
        if (lane == null || lane.getWidth() <= 0 || lane.getHeight() <= 0) return null;
        View cur = lane;
        while (cur != null) {
            if (cur.getVisibility() != VISIBLE) return null;
            if (cur == stepCard) break;
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        if (cur != stepCard) return null;
        if (!laneReflectFailed) {
            try {
                if (laneModelField == null || lane.getClass() != laneViewClass) {
                    laneViewClass = lane.getClass();
                    laneModelField = laneViewClass.getDeclaredField("a");
                    laneModelField.setAccessible(true);
                }
                Object model = laneModelField.get(lane);
                if (model == null) return null;
                resolvedLaneModel = model;
            } catch (ReflectiveOperationException | RuntimeException e) {
                laneReflectFailed = true;
                Log.w(TAG, "Cannot inspect TurnCardLaneGuidanceListView model", e);
            }
        }
        return lane;
    }

    private boolean hasOpaqueCoveringSibling(ViewGroup root, View stepCard, Rect targetRect) {
        long targetArea = (long) targetRect.width() * targetRect.height();
        if (targetArea <= 0) return false;

        View cur = stepCard;
        while (cur != null && cur != root) {
            if (!(cur.getParent() instanceof ViewGroup)) break;
            ViewGroup parent = (ViewGroup) cur.getParent();
            int idx = parent.indexOfChild(cur);
            for (int i = idx + 1; i < parent.getChildCount(); i++) {
                View sibling = parent.getChildAt(i);
                if (sibling == this || sibling == Shapes.navTiles
                        || !sibling.isShown() || sibling.getAlpha() <= 0.1f) continue;
                int id = sibling.getId();
                if (id == android.R.id.statusBarBackground || id == android.R.id.navigationBarBackground) continue;
                if (PHONE_OVERLAY_CLASS.equals(sibling.getClass().getName())) continue;
                if (containsPaintedCover(sibling, targetRect, targetArea)) {
                    return true;
                }
            }
            cur = parent;
        }
        return false;
    }

    private boolean containsPaintedCover(View view, Rect targetRect, long targetArea) {
        if (!view.isShown() || view.getAlpha() <= 0.1f) return false;
        if (!view.getGlobalVisibleRect(occRect)) return false;
        if (!occRect.intersect(targetRect)) return false;
        long covered = (long) occRect.width() * occRect.height();
        if (covered * 100L >= targetArea * 60L && isPaintedOpaque(view)) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (containsPaintedCover(g.getChildAt(i), targetRect, targetArea)) return true;
            }
        }
        return false;
    }

    private static boolean isPaintedOpaque(View view) {
        Drawable bg = view.getBackground();
        if (bg == null || !bg.isVisible()) return false;
        if (bg instanceof ColorDrawable) {
            return ((ColorDrawable) bg).getAlpha() > 0xA0;
        }
        return bg.getAlpha() > 0xA0;
    }

    private static boolean hasShownNonEmptyChild(View view) {
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup g = (ViewGroup) view;
        for (int i = 0; i < g.getChildCount(); i++) {
            View child = g.getChildAt(i);
            if (child.isShown() && child.getHeight() > 0 && child.getAlpha() > 0.05f) {
                return true;
            }
        }
        return false;
    }

    private static View findShownById(View view, int id) {
        if (!view.isShown()) return null;
        if (view.getId() == id) return view;
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                View match = findShownById(g.getChildAt(i), id);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static boolean isDescendantOf(View child, View ancestor) {
        if (child == null || ancestor == null) return false;
        ViewParent cur = child.getParent();
        while (cur != null) {
            if (cur == ancestor) return true;
            cur = cur.getParent();
        }
        return false;
    }

    private static final class ConcealedView {
        View view;
        private float appliedAlpha = -1f;

        void conceal(View card) {
            if (card != view) {
                restore();
                view = card;
                appliedAlpha = -1f;
            }
            if (view != null) {
                float cur = view.getAlpha();
                appliedAlpha = 0f;
                if (cur != 0f) view.setAlpha(0f);
            }
        }

        void restore() {
            if (view != null) {
                // Always restore to 1f so concealing mid-fade-in never leaves a translucent ghost banner.
                if (view.getAlpha() == appliedAlpha) {
                    view.setAlpha(1f);
                }
                view = null;
                appliedAlpha = -1f;
            }
        }
    }

    private void deactivate() {
        resetPrefetchState();
        resetTileEvalCache();
        cancelTransition();
        cancelAnimFrame();
        autoSlideSinceMs = 0L;
        activeUseV2 = false;
        concealedStep.restore();
        concealedNext.restore();
        concealedPager.restore();
        activeManeuverView = null;
        activeManeuverDrawable = null;
        activeLaneView = null;
        activeLaneModel = null;
        resolvedLaneModel = null;
        activeLaneW = 0;
        activeLaneH = 0;
        showNextPill = false;
        activeShowNextPill = false;
        customCardRect.setEmpty();
        customPillRect.setEmpty();
        customLaneRect.setEmpty();
        nextAnchorRect.setEmpty();
        cachedBannerHost = new WeakReference<>(null);
        if (active) {
            active = false;
            invalidate();
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (closed || !active || data == null) return;
        Configuration config = getResources().getConfiguration();
        boolean rtl = config != null && config.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        boolean night = resolveNight(config);
        long now = SystemClock.uptimeMillis();

        if (transPhase == TRANS_EXITING && exitData != null && exitData.mapPreview != null) {
            float exitDistM = exitStartDistM - exitSpeedMps * ((now - exitStartMs) / 1000f);
            String distOverride = exitDistM <= 0f
                    ? TurnPreviewData.formatDistance(0, exitData.unitMode)
                    : TurnPreviewData.formatDistance(Math.round(exitDistM), exitData.unitMode);
            mapRenderer.draw(canvas, exitData, exitDistM, distOverride, null,
                    exitIconValid ? exitIconBitmap : null, true,
                    anchorRect, getWidth(), getHeight(), exitShowNextPill, null,
                    night, exitMapNight, rtl, tileStore);
            return;
        }

        if (activeUseV2 && data.mapPreview != null) {
            if (now - interpStartMs >= interpDurationMs) interpPendingFinalDraw = false;
            float dispDistM = currentDisplayVehicleDistM(now, data);
            mapRenderer.draw(canvas, data, dispDistM, null, activeManeuverView, null, false,
                    anchorRect, getWidth(), getHeight(), showNextPill, activeLaneView,
                    night, activeMapNight, rtl, tileStore);
        } else {
            renderer.draw(canvas, data, anchorRect, getWidth(), getHeight(),
                    showNextPill, activeLaneView, night, rtl);
        }

        if (transPhase == TRANS_FADING && activeUseV2 && data.mapPreview != null && exitData != null && exitData.mapPreview != null) {
            float fp = Math.max(0f, Math.min(1f,
                    (float) (now - fadeStartMs) / (float) TurnPreviewMapRenderer.FADE_MS));
            int oldAlpha = Math.round((1f - fp) * 255f);
            if (oldAlpha > 0 && !exitCardRect.isEmpty()) {
                float fadeDistM = exitStartDistM - exitSpeedMps * ((now - exitStartMs) / 1000f);
                String fadeDistStr = fadeDistM <= 0f
                        ? TurnPreviewData.formatDistance(0, exitData.unitMode)
                        : TurnPreviewData.formatDistance(Math.round(fadeDistM), exitData.unitMode);
                float pad = 4f * density;
                int layer = canvas.saveLayerAlpha(
                        exitCardRect.left - pad, exitCardRect.top - pad,
                        exitCardRect.right + pad, exitCardRect.bottom + pad, oldAlpha);
                try {
                    mapRenderer.drawFadingCard(canvas, exitData, fadeDistM, fadeDistStr,
                            exitIconValid ? exitIconBitmap : null,
                            exitCardRect, exitCardScale > 0f ? exitCardScale : 1f,
                            night, exitMapNight, rtl, tileStore);
                } finally {
                    canvas.restoreToCount(layer);
                }
            }
        }
    }

    void close() {
        if (closed) return;
        closed = true;
        cancelPendingLongPress();
        swallowGesture = false;
        remapToAnchor = false;
        detachTouchCallback();
        prefs.unregisterOnSharedPreferenceChangeListener(this);
        mapsPrefs.unregisterOnSharedPreferenceChangeListener(this);
        if (tileListening) {
            tileStore.clearListener(tileListener);
            tileListening = false;
        }
        decor.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
        main.removeCallbacksAndMessages(null);
        cancelAnimFrame();
        if (curIconBitmap != null && !curIconBitmap.isRecycled()) curIconBitmap.recycle();
        curIconBitmap = null;
        curIconCanvas = null;
        if (exitIconBitmap != null && !exitIconBitmap.isRecycled()) exitIconBitmap.recycle();
        exitIconBitmap = null;
        exitIconCanvas = null;
        deactivate();
        cachedStatus = new WeakReference<>(null);
        cachedPager = new WeakReference<>(null);
        cachedCurrentStep = new WeakReference<>(null);
        decor.removeView(this);
    }

    private void attachTouchCallback() {
        if (closed || window == null || touchCallback != null) return;
        Window.Callback current = window.getCallback();
        if (current == null) return;
        if (current instanceof TouchCallback) {
            touchCallback = (TouchCallback) current;
            touchCallback.owner = this;
            TOUCH_CALLBACKS.put(window, new WeakReference<>(touchCallback));
            return;
        }
        WeakReference<TouchCallback> existingRef = TOUCH_CALLBACKS.get(window);
        TouchCallback existing = existingRef != null ? existingRef.get() : null;
        if (existing != null && current != existing.wrapped && isCallbackInChain(current, existing)) {
            touchCallback = existing;
            touchCallback.owner = this;
            return;
        }
        touchCallback = new TouchCallback(current);
        touchCallback.owner = this;
        TOUCH_CALLBACKS.put(window, new WeakReference<>(touchCallback));
        window.setCallback(touchCallback);
    }

    private static boolean isCallbackInChain(Window.Callback head, TouchCallback target) {
        Window.Callback cur = head;
        for (int depth = 0; depth < 8 && cur != null; depth++) {
            if (cur == target) return true;
            Window.Callback next = null;
            if (cur instanceof TouchCallback) {
                next = ((TouchCallback) cur).wrapped;
            } else {
                Class<?> cls = cur.getClass();
                while (cls != null && cls != Object.class && next == null) {
                    for (Field f : cls.getDeclaredFields()) {
                        if (!Window.Callback.class.isAssignableFrom(f.getType())) continue;
                        try {
                            f.setAccessible(true);
                            Object val = f.get(cur);
                            if (val instanceof Window.Callback && val != cur) {
                                next = (Window.Callback) val;
                                break;
                            }
                        } catch (ReflectiveOperationException | RuntimeException ignored) {
                            return false;
                        }
                    }
                    cls = cls.getSuperclass();
                }
            }
            if (next == null || next == cur) return false;
            cur = next;
        }
        return false;
    }

    private void detachTouchCallback() {
        if (touchCallback == null) return;
        touchCallback.owner = null;
        if (window != null && window.getCallback() == touchCallback) {
            window.setCallback(touchCallback.wrapped);
            TOUCH_CALLBACKS.remove(window);
        }
        touchCallback = null;
    }

    private void triggerLongPress() {
        if (closed || !tracking || !bannerAvailable || host == null || touchCallback == null) return;
        tracking = false;
        float cancelX = remapToAnchor ? (lastX + remapOffsetX) : lastX;
        float cancelY = remapToAnchor ? (lastY + remapOffsetY) : lastY;
        remapToAnchor = false;
        swallowGesture = true;
        MotionEvent cancel = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(),
                MotionEvent.ACTION_CANCEL, cancelX, cancelY, 0);
        try {
            touchCallback.wrapped.dispatchTouchEvent(cancel);
        } finally {
            cancel.recycle();
        }
        host.temporaryStock = !host.temporaryStock;
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        syncWithMapsTree();
        invalidate();
    }

    private void cancelPendingLongPress() {
        if (tracking) {
            main.removeCallbacks(longPressRunnable);
            tracking = false;
        }
    }

    private void startLongPress(MotionEvent ev, float wx, float wy) {
        downX = wx;
        downY = wy;
        lastX = wx;
        lastY = wy;
        downTime = ev.getDownTime();
        tracking = true;
        long at = downTime + Math.max(250L, (long) longPressTimeout - 40L);
        main.postAtTime(longPressRunnable, at);
    }

    private boolean isHitByView(View view, float wx, float wy) {
        if (view == null || !view.isShown() || view.getWidth() <= 0 || view.getHeight() <= 0
                || view.getAlpha() <= 0.05f) {
            return false;
        }
        view.getLocationInWindow(touchLoc);
        return wx >= touchLoc[0] && wx < touchLoc[0] + view.getWidth()
                && wy >= touchLoc[1] && wy < touchLoc[1] + view.getHeight();
    }

    private boolean isHitByNavTiles(float wx, float wy) {
        return isHitByView(Shapes.navTiles, wx, wy);
    }

    /** Whether a window-space point hits any visible PhoneOverlay child of decor. */
    private boolean isHitByPhoneOverlay(float wx, float wy) {
        for (int i = 0; i < decor.getChildCount(); i++) {
            View child = decor.getChildAt(i);
            if (!(child instanceof ViewGroup) || !PHONE_OVERLAY_CLASS.equals(child.getClass().getName())) continue;
            if (!child.isShown()) continue;
            ViewGroup phoneOverlay = (ViewGroup) child;
            for (int j = 0; j < phoneOverlay.getChildCount(); j++) {
                if (isHitByView(phoneOverlay.getChildAt(j), wx, wy)) return true;
            }
        }
        return false;
    }

    private boolean isInAnchorRect(float wx, float wy) {
        getLocationInWindow(touchLoc);
        int ox = (int) (wx - touchLoc[0]);
        int oy = (int) (wy - touchLoc[1]);
        return anchorRect.contains(ox, oy);
    }

    private boolean isInCustomCard(float wx, float wy) {
        getLocationInWindow(touchLoc);
        float ox = wx - touchLoc[0];
        float oy = wy - touchLoc[1];
        return customCardRect.contains(ox, oy);
    }

    private boolean isInStockHitArea(float wx, float wy) {
        getLocationInWindow(touchLoc);
        int ox = (int) (wx - touchLoc[0]);
        int oy = (int) (wy - touchLoc[1]);
        if (anchorRect.contains(ox, oy)) return true;
        return !nextAnchorRect.isEmpty() && nextAnchorRect.contains(ox, oy);
    }

    private boolean isInCustomSurface(float wx, float wy) {
        getLocationInWindow(touchLoc);
        float ox = wx - touchLoc[0];
        float oy = wy - touchLoc[1];
        if (customCardRect.contains(ox, oy)) return true;
        if (!customPillRect.isEmpty() && customPillRect.contains(ox, oy)) return true;
        return !customLaneRect.isEmpty() && customLaneRect.contains(ox, oy);
    }

    int visibleTopCardBottom(int bandLeft, int bandRight) {
        if (!isShown() || !bannerAvailable || customCardRect.isEmpty()) return 0;
        if (host != null && host.temporaryStock) return 0;
        int offX = getLeft();
        int offY = getTop();
        float bottom = 0f;
        if (customCardRect.right + offX > bandLeft && customCardRect.left + offX < bandRight) {
            bottom = Math.max(bottom, customCardRect.bottom + offY);
        }
        if (!customPillRect.isEmpty()
                && customPillRect.right + offX > bandLeft && customPillRect.left + offX < bandRight) {
            bottom = Math.max(bottom, customPillRect.bottom + offY);
        }
        if (!customLaneRect.isEmpty()
                && customLaneRect.right + offX > bandLeft && customLaneRect.left + offX < bandRight) {
            bottom = Math.max(bottom, customLaneRect.bottom + offY);
        }
        return Math.round(bottom);
    }

    private boolean dispatchRemapped(MotionEvent ev, Window.Callback wrapped) {
        MotionEvent copy = MotionEvent.obtain(ev);
        copy.offsetLocation(remapOffsetX, remapOffsetY);
        try {
            return wrapped.dispatchTouchEvent(copy);
        } finally {
            copy.recycle();
        }
    }

    private boolean dispatchBypassingBanner(MotionEvent ev, Window.Callback wrapped) {
        View v0 = cachedBannerHost.get();
        View v1 = concealedStep.view;
        View v2 = concealedNext.view;
        if (v1 == v0 || isDescendantOf(v1, v0)) v1 = null;
        if (v2 == v0 || v2 == v1 || isDescendantOf(v2, v0) || isDescendantOf(v2, v1)) v2 = null;
        if (v0 == null && v1 == null && v2 == null) {
            return wrapped.dispatchTouchEvent(ev);
        }
        float offscreen = -(decor.getHeight() + 10000f);
        float t0 = v0 != null ? v0.getTranslationY() : 0f;
        float t1 = v1 != null ? v1.getTranslationY() : 0f;
        float t2 = v2 != null ? v2.getTranslationY() : 0f;
        bypassingTouch = true;
        try {
            if (v0 != null) v0.setTranslationY(offscreen);
            if (v1 != null) v1.setTranslationY(offscreen);
            if (v2 != null) v2.setTranslationY(offscreen);
            return wrapped.dispatchTouchEvent(ev);
        } finally {
            if (v2 != null && v2.getTranslationY() == offscreen) v2.setTranslationY(t2);
            if (v1 != null && v1.getTranslationY() == offscreen) v1.setTranslationY(t1);
            if (v0 != null && v0.getTranslationY() == offscreen) v0.setTranslationY(t0);
            bypassingTouch = false;
        }
    }

    private boolean dispatchTouch(MotionEvent ev, Window.Callback wrapped) {
        if (closed || host == null || ev.getPointerCount() <= 0) {
            return wrapped.dispatchTouchEvent(ev);
        }
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            cancelPendingLongPress();
            swallowGesture = false;
            remapToAnchor = false;
            float wx = ev.getX(0);
            float wy = ev.getY(0);
            if (ev.getPointerCount() == 1 && bannerAvailable
                    && !isHitByPhoneOverlay(wx, wy) && !isHitByNavTiles(wx, wy)) {
                if (host.temporaryStock) {
                    if (isInStockHitArea(wx, wy)) {
                        startLongPress(ev, wx, wy);
                    }
                    return wrapped.dispatchTouchEvent(ev);
                }
                if (isInCustomSurface(wx, wy)) {
                    userTouchingBanner = true;
                    userSwipingPager = false;
                    startLongPress(ev, wx, wy);
                    boolean insideNativeHit = isInCustomCard(wx, wy)
                            ? isInAnchorRect(wx, wy) : isInStockHitArea(wx, wy);
                    if (!insideNativeHit && anchorRect.width() > 2 && anchorRect.height() > 2) {
                        getLocationInWindow(touchLoc);
                        float ox = wx - touchLoc[0];
                        float oy = wy - touchLoc[1];
                        float padX = Math.min(8f * density, anchorRect.width() * 0.25f);
                        float padY = Math.min(8f * density, anchorRect.height() * 0.25f);
                        float tx = Math.max(anchorRect.left + padX, Math.min(anchorRect.right - padX, ox));
                        float ty = Math.max(anchorRect.top + padY, Math.min(anchorRect.bottom - padY, oy));
                        remapOffsetX = tx - ox;
                        remapOffsetY = ty - oy;
                        remapToAnchor = true;
                        return dispatchRemapped(ev, wrapped);
                    }
                    return wrapped.dispatchTouchEvent(ev);
                }
                if (isInStockHitArea(wx, wy)) {
                    return dispatchBypassingBanner(ev, wrapped);
                }
            }
            return wrapped.dispatchTouchEvent(ev);
        }
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            lastX = ev.getX(0);
            lastY = ev.getY(0);
            if (swallowGesture) return true;
            cancelPendingLongPress();
            int idx = ev.getActionIndex();
            float px = ev.getX(idx);
            float py = ev.getY(idx);
            if (!remapToAnchor && !userTouchingBanner && bannerAvailable && !host.temporaryStock
                    && !isHitByPhoneOverlay(px, py) && !isHitByNavTiles(px, py)
                    && !isInCustomSurface(px, py) && isInStockHitArea(px, py)) {
                return dispatchBypassingBanner(ev, wrapped);
            }
            return remapToAnchor ? dispatchRemapped(ev, wrapped) : wrapped.dispatchTouchEvent(ev);
        }
        if (action == MotionEvent.ACTION_MOVE) {
            lastX = ev.getX(0);
            lastY = ev.getY(0);
            if (swallowGesture) return true;
            if (tracking && Math.hypot(lastX - downX, lastY - downY) > touchSlop) {
                cancelPendingLongPress();
            }
            if (userTouchingBanner && !userSwipingPager
                    && Math.abs(lastX - downX) > touchSlop
                    && Math.abs(lastX - downX) > Math.abs(lastY - downY)) {
                userSwipingPager = true;
                lastUserSwipeEndMs = SystemClock.uptimeMillis();
                hideAndDeactivate();
                return remapToAnchor ? dispatchRemapped(ev, wrapped) : wrapped.dispatchTouchEvent(ev);
            }
            return remapToAnchor ? dispatchRemapped(ev, wrapped) : wrapped.dispatchTouchEvent(ev);
        }
        if (action == MotionEvent.ACTION_POINTER_UP) {
            lastX = ev.getX(0);
            lastY = ev.getY(0);
            if (swallowGesture) return true;
            cancelPendingLongPress();
            return remapToAnchor ? dispatchRemapped(ev, wrapped) : wrapped.dispatchTouchEvent(ev);
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (userSwipingPager) lastUserSwipeEndMs = SystemClock.uptimeMillis();
            userTouchingBanner = false;
            boolean swallow = swallowGesture;
            boolean remap = remapToAnchor;
            swallowGesture = false;
            remapToAnchor = false;
            cancelPendingLongPress();
            if (swallow) return true;
            return remap ? dispatchRemapped(ev, wrapped) : wrapped.dispatchTouchEvent(ev);
        }
        return wrapped.dispatchTouchEvent(ev);
    }

    private static final class TouchCallback implements Window.Callback {
        final Window.Callback wrapped;
        TurnPreviewOverlay owner;

        TouchCallback(Window.Callback wrapped) {
            this.wrapped = wrapped;
        }

        @Override public boolean dispatchTouchEvent(MotionEvent ev) {
            TurnPreviewOverlay o = owner;
            return o != null ? o.dispatchTouch(ev, wrapped) : wrapped.dispatchTouchEvent(ev);
        }

        @Override public boolean dispatchTrackballEvent(MotionEvent ev) {
            return wrapped.dispatchTrackballEvent(ev);
        }

        @Override public boolean dispatchKeyEvent(KeyEvent ev) {
            return wrapped.dispatchKeyEvent(ev);
        }

        @Override public boolean dispatchKeyShortcutEvent(KeyEvent ev) {
            return wrapped.dispatchKeyShortcutEvent(ev);
        }

        @Override public boolean dispatchGenericMotionEvent(MotionEvent ev) {
            return wrapped.dispatchGenericMotionEvent(ev);
        }

        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent ev) {
            return wrapped.dispatchPopulateAccessibilityEvent(ev);
        }

        @Override public View onCreatePanelView(int featureId) {
            return wrapped.onCreatePanelView(featureId);
        }

        @Override public boolean onCreatePanelMenu(int featureId, android.view.Menu menu) {
            return wrapped.onCreatePanelMenu(featureId, menu);
        }

        @Override public boolean onPreparePanel(int featureId, View view, android.view.Menu menu) {
            return wrapped.onPreparePanel(featureId, view, menu);
        }

        @Override public boolean onMenuOpened(int featureId, android.view.Menu menu) {
            return wrapped.onMenuOpened(featureId, menu);
        }

        @Override public boolean onMenuItemSelected(int featureId, android.view.MenuItem item) {
            return wrapped.onMenuItemSelected(featureId, item);
        }

        @Override public void onWindowAttributesChanged(android.view.WindowManager.LayoutParams attrs) {
            wrapped.onWindowAttributesChanged(attrs);
        }

        @Override public void onContentChanged() {
            wrapped.onContentChanged();
        }

        @Override public void onWindowFocusChanged(boolean hasFocus) {
            wrapped.onWindowFocusChanged(hasFocus);
            TurnPreviewOverlay o = owner;
            if (!hasFocus && o != null) o.onWindowFocusLost();
        }

        @Override public void onAttachedToWindow() {
            wrapped.onAttachedToWindow();
        }

        @Override public void onDetachedFromWindow() {
            wrapped.onDetachedFromWindow();
        }

        @Override public void onPanelClosed(int featureId, android.view.Menu menu) {
            wrapped.onPanelClosed(featureId, menu);
        }

        @Override public boolean onSearchRequested() {
            return wrapped.onSearchRequested();
        }

        @Override public boolean onSearchRequested(android.view.SearchEvent searchEvent) {
            return wrapped.onSearchRequested(searchEvent);
        }

        @Override public void onProvideKeyboardShortcuts(java.util.List<android.view.KeyboardShortcutGroup> data, android.view.Menu menu, int deviceId) {
            wrapped.onProvideKeyboardShortcuts(data, menu, deviceId);
        }

        @Override public void onPointerCaptureChanged(boolean hasCapture) {
            wrapped.onPointerCaptureChanged(hasCapture);
        }

        @Override public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback callback) {
            return wrapped.onWindowStartingActionMode(callback);
        }

        @Override public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback callback, int type) {
            return wrapped.onWindowStartingActionMode(callback, type);
        }

        @Override public void onActionModeStarted(android.view.ActionMode mode) {
            wrapped.onActionModeStarted(mode);
        }

        @Override public void onActionModeFinished(android.view.ActionMode mode) {
            wrapped.onActionModeFinished(mode);
        }
    }
}
