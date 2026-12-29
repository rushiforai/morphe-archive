package app.morphe.extension.music.patches.miniplayer;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.Setting;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Runtime controller for YouTube Music's "Transparent status bar" patch.
 *
 * Hooked directly at the Android Window & WindowInsets layer via TransparentStatusBarPatch:
 * - Hooks MusicActivity.onCreate (with MusicPlayerAttachFingerprint fallback) so only YouTube
 *   Music's main Watch/Browse window is ever modified (Settings, dialogs, and secondary activities
 *   remain 100% untouched).
 * - Intercepts Window.setStatusBarColor, Window.setDecorFitsSystemWindows, and
 *   Window.setStatusBarContrastEnforced directly at call sites so YT Music cannot re-darken or
 *   reset edge-to-edge on tab/Search/Now Playing transitions.
 * - Intercepts View.setOnApplyWindowInsetsListener (both framework and AndroidX ViewCompat) to
 *   normalize status-bar top insets synchronously BEFORE measure/layout:
 *   - System roots & full-screen browse containers stay at y = 0 (paddingTop = 0, bottom/IME
 *     insets preserved) and forward real statusBars.top to children.
 *   - Exactly ONE top bar (Toolbar / Search header / AppBar child) applies 1x statusBarH and
 *     consumes statusBars.top for its descendants -- making stacked 2x/3x Search gaps and IME
 *     animation pop-in/pop-out mathematically impossible.
 *   - WatchWhileLayout, player_page (Now Playing / Lyrics / Up Next), and pivot_bar are never
 *     stripped and keep their exact native WindowInsets.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class TransparentStatusBarFilter {

    // Exportable Morphe Settings (placed in Morphe -> General -> Transparent status bar)
    public static final BooleanSetting ENABLED =
            new BooleanSetting("morphe_music_transparent_status_bar_enabled", false, true);
    public static final BooleanSetting TRANSPARENT_TOP_BAR =
            new BooleanSetting("morphe_music_tsb_transparent_top_bar", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting DETAIL_PAGE_BLEED =
            new BooleanSetting("morphe_music_tsb_detail_page_bleed", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting SUPPRESS_SCRIMS =
            new BooleanSetting("morphe_music_tsb_suppress_scrims", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting SEARCH_SAFE_PADDING =
            new BooleanSetting("morphe_music_tsb_search_safe_padding", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting PROTECT_NOW_PLAYING =
            new BooleanSetting("morphe_music_tsb_protect_now_playing", true, false, Setting.parent(ENABLED));
    public static final IntegerSetting EXTRA_TOP_PADDING_DP =
            new IntegerSetting("morphe_music_tsb_extra_top_padding_dp", 0, false, Setting.parent(ENABLED));

    private static final int MAX_TREE_DEPTH = 24;
    private static final int MAX_ENTRY_NAME_CACHE = 512;
    private static final int MAX_CONSECUTIVE_PREDRAW_SKIPS = 1;
    private static final long FULL_SCAN_COOLDOWN_MS = 180L;

    private static final int SEARCH_NOT_PRESENT = 0;
    private static final int SEARCH_CLEAN = 1;
    private static final int SEARCH_MUTATED = 2;

    private static final String[] BROWSE_CONTAINER_NAMES = {
            "pane_fragment_container",
            "fragment_container",
            "browse_container",
            "main_container"
    };

    private static volatile boolean idsResolved = false;
    private static volatile float appDensity = 0f;
    private static int playerPageId = 0;
    private static int playerTopControlsId = 0;
    private static int pivotBarId = 0;
    private static int[] browseContainerIds = new int[0];
    private static volatile boolean lifecycleRegistered = false;

    private static WeakReference<Activity> trackedMusicActivityRef = new WeakReference<>(null);
    private static WeakReference<Window> trackedMusicWindowRef = new WeakReference<>(null);
    private static WeakReference<View> trackedDecorViewRef = new WeakReference<>(null);

    private static final Set<View> hookedDecorViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Activity> pausedActivities =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<View, DecorState> decorStates = new WeakHashMap<>();
    private static final Map<Window, WindowState> windowStates = new WeakHashMap<>();

    // Views whose top status-bar inset must always be stripped in pre-layout WindowInsets dispatch
    private static final Set<View> forceStripTopInsetViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    // Views that already have our WrappedInsetsListener or ZeroTopPassThroughListener attached
    private static final Set<View> wrappedInsetViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    // Re-entrancy guard for ZeroTopPassThroughListener calling view.onApplyWindowInsets()
    private static final Set<View> activePassThroughViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    // Scrims & scrolling browse top bars enforced visually in O(k) without per-frame iterator allocations
    private static final Set<View> suppressedTopScrims =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final ArrayList<WeakReference<View>> suppressedScrimList = new ArrayList<>(8);
    private static final Set<View> clearedScrollingTopBarBgViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final ArrayList<WeakReference<View>> clearedTopBarBgList = new ArrayList<>(12);
    private static final Set<View> collapsedSpacers =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final ArrayList<WeakReference<View>> collapsedSpacerList = new ArrayList<>(4);
    private static final Set<View> insetRefreshedAppBars =
            Collections.newSetFromMap(new WeakHashMap<>());
    // Avoid repeatedly invoking reflected Material scrim/lift setters on every layout pass
    private static final Set<View> clearedScrimMethodsViews =
            Collections.newSetFromMap(new WeakHashMap<>());

    // Idempotent safe top padding state (records original basePadTop & baseLpHeight once)
    private static final Map<View, PadRecord> padRecords = new WeakHashMap<>();
    // Idempotent backdrop pull state so zeroing topMargin preserves fixed-height bottom alignment
    private static final Map<View, BackdropRecord> backdropRecords = new WeakHashMap<>();

    // Reflection & resource entry caches
    private static final Map<Class<?>, Map<String, Boolean>> classHierarchyCache = new WeakHashMap<>();
    private static final Map<Class<?>, ScrimMethodCache> scrimMethodCache = new WeakHashMap<>();
    private static final Map<Class<?>, Field[]> declaredDrawableFieldsCache = new WeakHashMap<>();
    private static final Map<Class<?>, Method> toolbarNavIconMethodCache = new WeakHashMap<>();
    private static final Map<Integer, String> entryNameByIdCache = new HashMap<>(128);
    private static final Field[] NO_FIELDS = new Field[0];
    private static final ScrimMethodCache NO_SCRIM_METHODS =
            new ScrimMethodCache(null, null, null, null, null, null, null, null, null, null);
    private static final Method NO_METHOD;

    static {
        Method sentinel = null;
        try {
            sentinel = Object.class.getMethod("toString");
        } catch (NoSuchMethodException ignored) {
            // Unreachable
        }
        NO_METHOD = sentinel;
    }

    private static final int[] tmpLoc = new int[2];
    private static final int[] tmpLoc2 = new int[2];
    private static final View[] foundTopBarScratch = new View[1];

    private static final class WindowState {
        boolean decorFitsDisabled = false;
        boolean statusBarContrastCleared = false;
        boolean statusBarColorTransparent = false;
    }

    private static final class BackdropRecord {
        final int origTopMargin;
        final int origLpHeight;
        final boolean hadFixedHeight;

        BackdropRecord(int origTopMargin, int origLpHeight, boolean hadFixedHeight) {
            this.origTopMargin = origTopMargin;
            this.origLpHeight = origLpHeight;
            this.hadFixedHeight = hadFixedHeight;
        }
    }

    private static final class PadRecord {
        final int basePadTop;
        final int baseLpHeight;
        final boolean hadFixedHeight;
        int appliedPx;

        PadRecord(int basePadTop, int baseLpHeight, boolean hadFixedHeight) {
            this.basePadTop = basePadTop;
            this.baseLpHeight = baseLpHeight;
            this.hadFixedHeight = hadFixedHeight;
        }
    }

    private static final class DecorState {
        boolean layoutDirty = true;
        boolean forceFullScan = true;
        boolean initialInsetsRequested = false;
        int consecutivePreDrawSkips = 0;
        int lastStatusBarHeight = 0;
        int lastObservedTopInset = 0;
        int lastWidth = 0;
        int lastHeight = 0;
        long lastFullScanUptimeMs = 0L;
        WeakReference<View> cachedContentRef = new WeakReference<>(null);
        WeakReference<View> cachedSysStatusBgRef = new WeakReference<>(null);
        WeakReference<ViewGroup> cachedBrowseContainerRef = new WeakReference<>(null);
        WeakReference<View> lastTopBarRef = new WeakReference<>(null);
        WeakReference<View> lastTopVisibleChildRef = new WeakReference<>(null);
        int lastBrowseChildCount = -1;
        boolean playerInsetsRefreshed = false;
    }

    private TransparentStatusBarFilter() {}

    // =========================================================================
    // Bytecode Hook Entry Points (invoked by TransparentStatusBarPatch.kt)
    // =========================================================================

    /**
     * Injected at index 0 of MusicActivity.onCreate(Bundle).
     * Never touches getWindow()/getDecorView() synchronously before super.onCreate().
     */
    public static void onMusicActivityCreated(@Nullable Activity activity) {
        if (!ENABLED.get()) return;
        if (activity == null || isNonMainActivity(activity)) return;
        try {
            ensureIdsResolved(activity);
            trackedMusicActivityRef = new WeakReference<>(activity);
            registerActivityLifecycle(activity);
            Logger.printDebug(() -> "MusicTransparentStatusBar initialized activity=" + activity.getClass().getSimpleName());
        } catch (Exception ex) {
            Logger.printException(() -> "onMusicActivityCreated failure", ex);
        }
    }

    /**
     * Fallback / view-hierarchy-ready hook injected via MusicPlayerAttachFingerprint.
     */
    public static void onAttach(@Nullable View anchorView) {
        if (!ENABLED.get()) return;
        if (anchorView == null) return;
        try {
            ensureIdsResolved(anchorView.getContext());
            Activity activity = resolveActivity(anchorView.getContext());
            if (activity == null || isNonMainActivity(activity)) return;
            trackMusicActivity(activity);
            registerActivityLifecycle(activity);
            attachToActivity(activity);
            Logger.printDebug(() -> "MusicTransparentStatusBar attached anchor=" + anchorView.getClass().getSimpleName());
            Window window = activity.getWindow();
            View decor = (window != null) ? window.peekDecorView() : null;
            if (decor != null) {
                getDecorState(decor).layoutDirty = true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onAttach failure", ex);
        }
    }

    /**
     * Intercepts Window.setStatusBarColor(int) calls across YouTube Music.
     */
    public static void setStatusBarColor(@Nullable Window window, int color) {
        if (window == null) return;
        try {
            if (ENABLED.get() && isTrackedMusicWindow(window)) {
                WindowState ws = getWindowState(window);
                if (!ws.statusBarColorTransparent || window.getStatusBarColor() != Color.TRANSPARENT) {
                    window.setStatusBarColor(Color.TRANSPARENT);
                    ws.statusBarColorTransparent = true;
                }
            } else {
                getWindowState(window).statusBarColorTransparent = (color == Color.TRANSPARENT);
                if (window.getStatusBarColor() != color) {
                    window.setStatusBarColor(color);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setStatusBarColor failure", ex);
        }
    }

    /**
     * Intercepts Window.setDecorFitsSystemWindows(boolean) calls across YouTube Music.
     */
    public static void setDecorFitsSystemWindows(@Nullable Window window, boolean decorFitsSystemWindows) {
        if (window == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (ENABLED.get() && isTrackedMusicWindow(window)) {
                    WindowState ws = getWindowState(window);
                    if (!ws.decorFitsDisabled) {
                        Api30Helper.setDecorFitsSystemWindows(window, false);
                        ws.decorFitsDisabled = true;
                    }
                } else {
                    getWindowState(window).decorFitsDisabled = !decorFitsSystemWindows;
                    Api30Helper.setDecorFitsSystemWindows(window, decorFitsSystemWindows);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setDecorFitsSystemWindows failure", ex);
        }
    }

    /**
     * Intercepts Window.setStatusBarContrastEnforced(boolean) calls across YouTube Music.
     */
    public static void setStatusBarContrastEnforced(@Nullable Window window, boolean contrastEnforced) {
        if (window == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (ENABLED.get() && isTrackedMusicWindow(window)) {
                    WindowState ws = getWindowState(window);
                    if (!ws.statusBarContrastCleared || Api29Helper.isStatusBarContrastEnforced(window)) {
                        Api29Helper.setStatusBarContrastEnforced(window, false);
                        ws.statusBarContrastCleared = true;
                    }
                } else {
                    getWindowState(window).statusBarContrastCleared = !contrastEnforced;
                    if (Api29Helper.isStatusBarContrastEnforced(window) != contrastEnforced) {
                        Api29Helper.setStatusBarContrastEnforced(window, contrastEnforced);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setStatusBarContrastEnforced failure", ex);
        }
    }

    /**
     * Intercepts View.setOnApplyWindowInsetsListener (covering both framework and AndroidX
     * ViewCompat) so MusicActivity browse/Search/Toolbar insets are normalized synchronously
     * BEFORE measure/layout.
     */
    public static void setOnApplyWindowInsetsListener(
            @Nullable View view,
            @Nullable View.OnApplyWindowInsetsListener listener
    ) {
        if (view == null) return;
        if (!ENABLED.get()) {
            view.setOnApplyWindowInsetsListener(listener);
            return;
        }
        if (listener == null || listener instanceof WrappedInsetsListener
                || listener instanceof ZeroTopPassThroughListener) {
            if (listener == null) {
                if (forceStripTopInsetViews.contains(view)) {
                    wrappedInsetViews.add(view);
                    view.setOnApplyWindowInsetsListener(ZeroTopPassThroughListener.INSTANCE);
                    return;
                }
                wrappedInsetViews.remove(view);
            }
            view.setOnApplyWindowInsetsListener(listener);
            return;
        }
        try {
            if (!isPotentialMusicView(view)) {
                view.setOnApplyWindowInsetsListener(listener);
                return;
            }
            WrappedInsetsListener wrapped = new WrappedInsetsListener(listener);
            wrappedInsetViews.add(view);
            view.setOnApplyWindowInsetsListener(wrapped);
        } catch (Exception ex) {
            Logger.printException(() -> "setOnApplyWindowInsetsListener failure", ex);
            view.setOnApplyWindowInsetsListener(listener);
        }
    }

    public static void refreshFromSettings() {
        try {
            clearedScrimMethodsViews.clear();
            Window trackedWin = trackedMusicWindowRef.get();
            if (trackedWin != null) {
                WindowState ws = getWindowState(trackedWin);
                ws.decorFitsDisabled = false;
                ws.statusBarContrastCleared = false;
                ws.statusBarColorTransparent = false;
            }
            View decor = trackedDecorViewRef.get();
            if (decor != null && decor.isAttachedToWindow()) {
                DecorState state = getDecorState(decor);
                state.layoutDirty = true;
                state.forceFullScan = true;
                if (ENABLED.get()) {
                    int sbH = resolveLiveStatusBarHeight(decor);
                    if (sbH > 0) {
                        reconcilePadRecordsForNewStatusBarHeight(effectiveTopInsetPx(sbH));
                    }
                    decor.requestLayout();
                    decor.invalidate();
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "refreshFromSettings failure", ex);
        }
    }

    public static void resetSettings() {
        ENABLED.save(ENABLED.defaultValue);
        TRANSPARENT_TOP_BAR.save(TRANSPARENT_TOP_BAR.defaultValue);
        DETAIL_PAGE_BLEED.save(DETAIL_PAGE_BLEED.defaultValue);
        SUPPRESS_SCRIMS.save(SUPPRESS_SCRIMS.defaultValue);
        SEARCH_SAFE_PADDING.save(SEARCH_SAFE_PADDING.defaultValue);
        PROTECT_NOW_PLAYING.save(PROTECT_NOW_PLAYING.defaultValue);
        EXTRA_TOP_PADDING_DP.save(EXTRA_TOP_PADDING_DP.defaultValue);
        refreshFromSettings();
    }

    private static int effectiveTopInsetPx(int statusBarH) {
        int extraDp = Math.max(0, Math.min(24, EXTRA_TOP_PADDING_DP.get()));
        return statusBarH + (extraDp > 0 ? Math.round(dpToPx(extraDp)) : 0);
    }

    // =========================================================================
    // Activity / Window Tracking & Lifecycle
    // =========================================================================

    private static void trackMusicActivity(Activity activity) {
        trackedMusicActivityRef = new WeakReference<>(activity);
        Window w = activity.getWindow();
        if (w != null && !w.isFloating()) {
            trackedMusicWindowRef = new WeakReference<>(w);
            View decor = w.peekDecorView();
            if (decor != null) {
                trackedDecorViewRef = new WeakReference<>(decor);
            }
        }
    }

    private static boolean isNonMainActivity(@Nullable Activity activity) {
        if (activity == null) return true;
        String name = activity.getClass().getName().toLowerCase(Locale.US);
        return name.contains("settings")
                || name.contains("preference")
                || name.contains("googleapiactivity")
                || name.contains("license")
                || name.contains("legal")
                || name.contains("account")
                || name.contains("signin")
                || name.contains("auth");
    }

    private static boolean isMusicActivityClass(@Nullable Activity activity) {
        if (activity == null || isNonMainActivity(activity)) return false;
        if (activity == trackedMusicActivityRef.get()) return true;
        String name = activity.getClass().getName();
        return name.endsWith(".MusicActivity") || name.contains("MusicActivity");
    }

    private static boolean isTrackedMusicWindow(@Nullable Window window) {
        if (window == null || window.isFloating()) return false;
        if (window == trackedMusicWindowRef.get()) return true;
        Activity act = resolveActivity(window.getContext());
        if (act != null && isMusicActivityClass(act) && act.getWindow() == window) {
            ensureIdsResolved(act);
            trackMusicActivity(act);
            registerActivityLifecycle(act);
            return true;
        }
        return false;
    }

    private static boolean isPotentialMusicView(@Nullable View view) {
        if (view == null) return false;
        View decor = trackedDecorViewRef.get();
        if (decor != null) {
            View root = view.getRootView();
            if (root == decor) return true;
            if (view.isAttachedToWindow() && root != null && root != decor) {
                return false;
            }
        }
        Activity act = resolveActivity(view.getContext());
        if (act != null && isMusicActivityClass(act)) {
            if (!idsResolved) ensureIdsResolved(act);
            if (!lifecycleRegistered) registerActivityLifecycle(act);
            return true;
        }
        return false;
    }

    private static boolean isTrackedMusicView(@Nullable View view) {
        if (view == null) return false;
        View decor = trackedDecorViewRef.get();
        if (decor != null) {
            View root = view.getRootView();
            if (root == decor) return true;
            if (view.isAttachedToWindow()) return false;
        }
        Activity act = resolveActivity(view.getContext());
        if (act != null && isMusicActivityClass(act)) {
            trackMusicActivity(act);
            return true;
        }
        return false;
    }

    private static void ensureIdsResolved(@Nullable Context context) {
        if (idsResolved || context == null) return;
        try {
            Resources res = context.getResources();
            String pkg = context.getPackageName();
            if (res == null || pkg == null) return;
            appDensity = res.getDisplayMetrics().density;
            playerPageId = res.getIdentifier("player_page", "id", pkg);
            playerTopControlsId = res.getIdentifier("player_top_controls", "id", pkg);
            pivotBarId = res.getIdentifier("pivot_bar", "id", pkg);
            int[] raw = new int[BROWSE_CONTAINER_NAMES.length];
            int count = 0;
            for (String name : BROWSE_CONTAINER_NAMES) {
                int id = res.getIdentifier(name, "id", pkg);
                if (id != 0) raw[count++] = id;
            }
            if (count == raw.length) {
                browseContainerIds = raw;
            } else {
                int[] trimmed = new int[count];
                System.arraycopy(raw, 0, trimmed, 0, count);
                browseContainerIds = trimmed;
            }
            idsResolved = true;
        } catch (Exception ex) {
            Logger.printException(() -> "ensureIdsResolved failure", ex);
        }
    }

    private static void registerActivityLifecycle(Activity activity) {
        if (lifecycleRegistered) return;
        try {
            Application app = activity.getApplication();
            if (app == null) return;
            synchronized (TransparentStatusBarFilter.class) {
                if (lifecycleRegistered) return;
                lifecycleRegistered = true;
            }
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(@NonNull Activity act, @Nullable Bundle savedInstanceState) {
                    try {
                        pausedActivities.remove(act);
                        if (!isMusicActivityClass(act)) return;
                        // Never touch getDecorView() inside onActivityCreated (runs during super.onCreate)
                        trackedMusicActivityRef = new WeakReference<>(act);
                    } catch (Exception ex) {
                        Logger.printException(() -> "onActivityCreated failure", ex);
                    }
                }

                @Override
                public void onActivityStarted(@NonNull Activity act) {
                    try {
                        pausedActivities.remove(act);
                        if (!isMusicActivityClass(act)) return;
                        trackMusicActivity(act);
                        attachToActivity(act);
                    } catch (Exception ex) {
                        Logger.printException(() -> "onActivityStarted failure", ex);
                    }
                }

                @Override
                public void onActivityResumed(@NonNull Activity act) {
                    try {
                        pausedActivities.remove(act);
                        if (!isMusicActivityClass(act)) return;
                        trackMusicActivity(act);
                        attachToActivity(act);
                        clearedScrimMethodsViews.clear();
                        Window w = act.getWindow();
                        View decor = (w != null) ? w.getDecorView() : null;
                        if (w != null && decor != null && !w.isFloating()) {
                            configureEdgeToEdgeWindow(w, decor);
                            DecorState ds = getDecorState(decor);
                            ds.layoutDirty = true;
                            ds.forceFullScan = true;
                        }
                    } catch (Exception ex) {
                        Logger.printException(() -> "onActivityResumed failure", ex);
                    }
                }

                @Override
                public void onActivityPaused(@NonNull Activity act) {
                    pausedActivities.add(act);
                }

                @Override
                public void onActivityStopped(@NonNull Activity act) {
                    pausedActivities.add(act);
                }

                @Override public void onActivitySaveInstanceState(@NonNull Activity act, @NonNull Bundle outState) {}

                @Override
                public void onActivityDestroyed(@NonNull Activity act) {
                    pausedActivities.remove(act);
                    Window destroyedWin = act.getWindow();
                    if (destroyedWin != null) {
                        windowStates.remove(destroyedWin);
                    }
                    if (act == trackedMusicActivityRef.get()) {
                        trackedMusicActivityRef = new WeakReference<>(null);
                        trackedMusicWindowRef = new WeakReference<>(null);
                        trackedDecorViewRef = new WeakReference<>(null);
                    }
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "registerActivityLifecycle failure", ex);
        }
    }

    private static WindowState getWindowState(Window window) {
        WindowState state = windowStates.get(window);
        if (state == null) {
            state = new WindowState();
            windowStates.put(window, state);
        }
        return state;
    }

    private static DecorState getDecorState(View decorView) {
        DecorState state = decorStates.get(decorView);
        if (state == null) {
            state = new DecorState();
            decorStates.put(decorView, state);
        }
        return state;
    }

    private static void attachToActivity(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (isNonMainActivity(activity)) return;
        Window window = activity.getWindow();
        if (window == null || window.isFloating()) return;
        View decorView = window.getDecorView();
        if (decorView == null) return;

        ensureIdsResolved(activity);
        trackedMusicActivityRef = new WeakReference<>(activity);
        trackedMusicWindowRef = new WeakReference<>(window);
        trackedDecorViewRef = new WeakReference<>(decorView);

        configureEdgeToEdgeWindow(window, decorView);
        suppressDecorStatusBarOverlays(decorView);

        if (!hookedDecorViews.add(decorView)) {
            return;
        }

        WeakReference<Activity> actRef = new WeakReference<>(activity);
        WeakReference<Window> winRef = new WeakReference<>(window);
        DecorState state = getDecorState(decorView);

        // O(1) dirty flag whenever layout changes (fragment push/pop, Search open, rotation, IME)
        decorView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            if (!ENABLED.get()) return;
            Activity act = actRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed() || pausedActivities.contains(act)) return;
            state.layoutDirty = true;
        });

        decorView.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
            if (!hasFocus || !ENABLED.get()) return;
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || pausedActivities.contains(act)) return;
            try {
                clearedScrimMethodsViews.clear();
                configureEdgeToEdgeWindow(win, decorView);
                suppressDecorStatusBarOverlays(decorView);
                state.layoutDirty = true;
                state.forceFullScan = true;
            } catch (Exception ex) {
                Logger.printException(() -> "onWindowFocusChanged failure", ex);
            }
        });

        // Pre-draw invariant guard: runs BEFORE any frame is drawn to screen.
        // - When layoutDirty == false (steady state / smooth scrolling): O(k) visual scrim check,
        //   zero allocations, zero tree walks, always returns true.
        // - When layoutDirty == true (transition / Search open / rotation): synchronizes browse
        //   scrims & Search/Toolbar single-inset invariant BEFORE draw; throttles redundant full
        //   tree scans during scroll/animation layout churn and cancels stale frames at most once.
        decorView.getViewTreeObserver().addOnPreDrawListener(() -> {
            if (!ENABLED.get()) {
                state.consecutivePreDrawSkips = 0;
                return true;
            }
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || act.isFinishing() || act.isDestroyed()
                    || pausedActivities.contains(act)) {
                return true;
            }
            try {
                if (!state.layoutDirty) {
                    state.consecutivePreDrawSkips = 0;
                    enforceVisualScrimsO1(win);
                    return true;
                }
                state.layoutDirty = false;
                boolean mutated = syncBrowseAndEnforceInvariants(act, win, decorView, state);
                if (mutated && state.consecutivePreDrawSkips < MAX_CONSECUTIVE_PREDRAW_SKIPS) {
                    state.consecutivePreDrawSkips++;
                    return false;
                }
                state.consecutivePreDrawSkips = 0;
            } catch (Exception ex) {
                Logger.printException(() -> "onPreDraw failure", ex);
                state.consecutivePreDrawSkips = 0;
            }
            return true;
        });

        // One-shot initial inset request once attached if content is still pushed down
        decorView.post(() -> {
            if (!ENABLED.get()) return;
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || act.isFinishing() || act.isDestroyed()) return;
            try {
                configureEdgeToEdgeWindow(win, decorView);
                suppressDecorStatusBarOverlays(decorView);
                if (!state.initialInsetsRequested && decorView.isAttachedToWindow()) {
                    state.initialInsetsRequested = true;
                    decorView.requestApplyInsets();
                }
                state.layoutDirty = true;
                state.forceFullScan = true;
            } catch (Exception ex) {
                Logger.printException(() -> "attachToActivity post failure", ex);
            }
        });
    }

    private static void configureEdgeToEdgeWindow(Window window, View decorView) {
        try {
            WindowState ws = getWindowState(window);
            WindowManager.LayoutParams wlp = window.getAttributes();
            if (wlp != null) {
                if ((wlp.flags & WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS) != 0) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                }
                if ((wlp.flags & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) == 0) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    int desiredCutout = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                            ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                            : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                    boolean attrsChanged = false;
                    if (wlp.layoutInDisplayCutoutMode != desiredCutout) {
                        wlp.layoutInDisplayCutoutMode = desiredCutout;
                        attrsChanged = true;
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                            && Api30Helper.clearStatusBarFitInsetsType(wlp)) {
                        attrsChanged = true;
                    }
                    if (attrsChanged) {
                        window.setAttributes(wlp);
                    }
                }
            }

            if (!ws.statusBarColorTransparent || window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
                ws.statusBarColorTransparent = true;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    && (!ws.statusBarContrastCleared || Api29Helper.isStatusBarContrastEnforced(window))) {
                Api29Helper.setStatusBarContrastEnforced(window, false);
                ws.statusBarContrastCleared = true;
            }

            // Use ONLY modern setDecorFitsSystemWindows(false) on API 30+ (never mix with
            // deprecated setSystemUiVisibility, which causes One UI WindowInsets re-dispatch ping-pong),
            // and invoke it only once per window unless reset so it never churns layout/insets.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (!ws.decorFitsDisabled) {
                    Api30Helper.setDecorFitsSystemWindows(window, false);
                    ws.decorFitsDisabled = true;
                }
            } else {
                int flags = decorView.getSystemUiVisibility();
                int want = flags
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                if (want != flags) {
                    decorView.setSystemUiVisibility(want);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "configureEdgeToEdgeWindow failure", ex);
        }
    }

    // =========================================================================
    // Pre-Layout WindowInsets Interceptor (Core Zero-Glitch Engine)
    // =========================================================================

    private static final class WrappedInsetsListener implements View.OnApplyWindowInsetsListener {
        private final View.OnApplyWindowInsetsListener delegate;

        WrappedInsetsListener(View.OnApplyWindowInsetsListener delegate) {
            this.delegate = delegate;
        }

        @Override
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            if (insets == null) return null;
            try {
                if (!ENABLED.get() || !isTrackedMusicView(v) || isProtectedFromInsetTouch(v)) {
                    return delegate.onApplyWindowInsets(v, insets);
                }
                return handleWrappedInsets(v, insets, delegate);
            } catch (Exception ex) {
                Logger.printException(() -> "WrappedInsetsListener.onApplyWindowInsets failure", ex);
                return delegate.onApplyWindowInsets(v, insets);
            }
        }
    }

    /**
     * Installed on plain XML fitsSystemWindows="true" browse containers that did not register an
     * OnApplyWindowInsetsListener, preventing framework fitSystemWindows from ever re-applying
     * status-bar paddingTop during IME animations or rotations while preserving bottom/IME insets.
     */
    private static final class ZeroTopPassThroughListener implements View.OnApplyWindowInsetsListener {
        static final ZeroTopPassThroughListener INSTANCE = new ZeroTopPassThroughListener();

        @Override
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            if (insets == null) return null;
            if (!activePassThroughViews.add(v)) return insets;
            try {
                int topInset = extractTopSystemInset(insets);
                if (topInset <= 0) {
                    return v.onApplyWindowInsets(insets);
                }
                WindowInsets res = v.onApplyWindowInsets(stripTopInset(insets));
                zeroTopInsetOnView(v, topInset);
                return restoreTopInset(res, insets);
            } catch (Exception ex) {
                Logger.printException(() -> "ZeroTopPassThroughListener.onApplyWindowInsets failure", ex);
                return insets;
            } finally {
                activePassThroughViews.remove(v);
            }
        }
    }

    private static WindowInsets handleWrappedInsets(
            View v,
            WindowInsets insets,
            View.OnApplyWindowInsetsListener delegate
    ) {
        int topInset = extractTopSystemInset(insets);
        View decor = trackedDecorViewRef.get();
        DecorState decorState = (decor != null) ? getDecorState(decor) : null;
        if (decorState != null && topInset != decorState.lastObservedTopInset) {
            decorState.lastObservedTopInset = topInset;
            decorState.layoutDirty = true;
            decorState.forceFullScan = true;
        }
        if (topInset <= 0) {
            return delegate.onApplyWindowInsets(v, insets);
        }

        Class<?> cls = v.getClass();
        int minSb = minStatusBarPx(topInset);

        // 1. System window chrome strictly above android.R.id.content
        //    (DecorView -> mContentRoot -> FrameLayout -> action_bar_root):
        //    strip top from AppCompat/framework chrome so no black status-bar band is padded,
        //    and forward real top inset down to android.R.id.content and WatchWhileLayout.
        if (isSystemChromeAboveContent(v, decor)) {
            if (decorState != null) decorState.layoutDirty = true;
            WindowInsets res = delegate.onApplyWindowInsets(v, stripTopInset(insets));
            zeroTopInsetOnView(v, topInset);
            return restoreTopInset(res, insets);
        }

        // 1b. android.R.id.content and app-level wrappers between android.R.id.content and
        //     WatchWhileLayout (accessibility_layer_container, main_layout_wrapper,
        //     watch_while_layout_wrapper):
        //     MUST receive REAL unstripped insets in their delegate so YouTube Music's global
        //     WindowInsets dispatcher delivers real statusBars.top to Now Playing (player_page /
        //     player_top_controls), while keeping the wrapper itself at y = 0 and forwarding real
        //     topInset to WatchWhileLayout.
        if (isAboveWatchWhile(v, decor)) {
            if (decorState != null) decorState.layoutDirty = true;
            WindowInsets res = delegate.onApplyWindowInsets(v, insets);
            zeroTopInsetOnView(v, topInset);
            return restoreTopInset(res, insets);
        }

        // 2. CoordinatorLayout: pass top=0 to CoordinatorLayout itself so mLastInsets.top == 0
        //    (preventing mStatusBarBackground drawing AND preventing ScrollingViewBehavior from
        //    shrinking #app:id/browse_content by statusBarH), while restoring topInset for children.
        if (isSubclassOf(cls, "CoordinatorLayout")) {
            if (decorState != null) decorState.layoutDirty = true;
            if (SUPPRESS_SCRIMS.get()) clearCanvasStatusBarScrims(v, false, false);
            unclipContainer(v, true);
            WindowInsets res = delegate.onApplyWindowInsets(v, stripTopInset(insets));
            zeroTopInsetOnView(v, topInset);
            return restoreTopInset(res, insets);
        }

        // 3. Named browse containers, FragmentContainerView, DrawerLayout, ScrimInsetsFrameLayout,
        //    full-width header/playlist backdrops, outer fragment wrappers strictly inside the
        //    browse subtree holding a top bar or backdrop, or containers previously flagged as
        //    duplicating an inner top bar's inset:
        //    pass top=0 to delegate (preserving bottom/IME/left/right!), then restore top for children.
        boolean isScrimInsets = isSubclassOf(cls, "ScrimInsetsFrameLayout");
        String resName = getEntryNameLower(v);
        int decorW = (decor != null) ? decor.getWidth() : 0;
        int decorH = (decor != null) ? decor.getHeight() : 0;
        boolean isBackdrop = DETAIL_PAGE_BLEED.get()
                && isBackdropLikeView(v, resName, decorW, topInset, false);
        boolean isOuterFragmentWrapper = false;
        if (!isBackdrop && v instanceof ViewGroup vg && !isTopBarLikeView(v)
                && !isSubclassOf(cls, "AppBarLayout")
                && !isCollapsingToolbar(v)
                && !isVerticalScrollableView(v)
                && isInsideBrowseSubtree(v)
                && (isDirectChildOfNamedBrowseContainer(v)
                        || (decorW > 0 && decorH > 0
                                && v.getWidth() >= Math.round(decorW * 0.85f)
                                && v.getHeight() >= Math.round(decorH * 0.45f)))) {
            if (!containsVisibleSearchEditTextShallow(vg, 0)
                    && (findTopBarDescendant(vg, null, 0) != null || hasBackdropDescendant(vg, 0))) {
                isOuterFragmentWrapper = true;
                forceStripTopInsetViews.add(v);
            }
        }
        if (isNamedBrowseContainer(v)
                || forceStripTopInsetViews.contains(v)
                || isSubclassOf(cls, "FragmentContainerView")
                || isSubclassOf(cls, "DrawerLayout")
                || isScrimInsets
                || isBackdrop
                || isOuterFragmentWrapper) {
            if (isBackdrop) {
                forceStripTopInsetViews.add(v);
            }
            if (decorState != null && !isBackdrop) {
                decorState.layoutDirty = true;
            }
            if (SUPPRESS_SCRIMS.get()) clearCanvasStatusBarScrims(v, false, isScrimInsets);
            if (!isBackdrop) {
                unclipContainer(v, true);
            }
            WindowInsets res = delegate.onApplyWindowInsets(v, stripTopInset(insets));
            if (isBackdrop) {
                pullBackdropToTop(v, topInset);
            } else {
                zeroTopInsetOnView(v, topInset);
            }
            return restoreTopInset(res, insets);
        }

        // 4. AppBarLayout (#app:id/app_bar):
        //    - Non-CollapsingToolbarLayout AppBarLayout (Home, Explore, Library, Playlists, Albums):
        //      Strip top inset from AppBarLayout itself so AppBarLayout.mLastInsets.top == 0,
        //      mStatusBarForeground is never drawn, and totalScrollRange includes the full status bar
        //      height (allowing #app:id/browse_content to grow to full screenH and scroll to y = 0).
        //      Transfer exactly 1x statusBarH onto the first visible child (#app:id/toolbar) -- only if
        //      no ancestor already offsets AppBarLayout -- and consume top for descendants.
        //    - CollapsingToolbarLayout AppBarLayout (Liked Songs / Podcast / Detail collapsing headers):
        //      Keep AppBarLayout itself at y = 0 with mLastInsets.top == 0 (never convert topMargin into
        //      AppBarLayout paddingTop, which would push CollapsingToolbarLayout's backdrop down and
        //      leave a solid black status bar!), and forward real topInset ONCE to CollapsingToolbarLayout.
        if (isSubclassOf(cls, "AppBarLayout")) {
            if (decorState != null) {
                decorState.layoutDirty = true;
                decorState.forceFullScan = true;
            }
            if (SUPPRESS_SCRIMS.get()) clearCanvasStatusBarScrims(v, true, false);
            unclipContainer(v, false);
            if (v instanceof ViewGroup vg && !hasDirectCollapsingToolbarChild(vg)) {
                insetRefreshedAppBars.add(v);
                WindowInsets res = delegate.onApplyWindowInsets(v, stripTopInset(insets));
                zeroTopInsetOnView(v, topInset);
                if (TRANSPARENT_TOP_BAR.get()) {
                    clearScrollingTopBarBackground(v);
                }
                if (!hasAncestorTopInsetBelowWatchWhile(v, topInset)) {
                    applyAppBarFirstChildSafeInset(vg, topInset, minSb);
                }
                if (TRANSPARENT_TOP_BAR.get() && isMainBrowseAppBar(vg)) {
                    clearMainBrowseAppBarChildBackgrounds(vg);
                }
                return stripTopInset(res);
            }
            insetRefreshedAppBars.add(v);
            WindowInsets res = delegate.onApplyWindowInsets(v, stripTopInset(insets));
            zeroTopInsetOnView(v, topInset);
            if (TRANSPARENT_TOP_BAR.get()) {
                clearScrollingTopBarBackground(v);
            }
            if (hasAncestorTopInsetBelowWatchWhile(v, topInset)) {
                return stripTopInset(res);
            }
            return restoreTopInset(res, insets);
        }

        // 5. CollapsingToolbarLayout:
        //    Keep CollapsingToolbarLayout itself at y = 0 (paddingTop = 0, topMargin = 0) so its
        //    blurred header artwork bleeds cleanly behind the status bar, clear statusBarScrim, let
        //    it process topInset ONCE (offsetting its pinned Toolbar by 1x statusBarH), and consume
        //    topInset for descendants so the child Toolbar / InsetAdjustingToolbar never double-pads.
        if (isCollapsingToolbar(v)) {
            if (decorState != null) {
                decorState.layoutDirty = true;
                decorState.forceFullScan = true;
            }
            if (SUPPRESS_SCRIMS.get()) clearCanvasStatusBarScrims(v, false, false);
            unclipContainer(v, false);
            if (hasAncestorTopInsetBelowWatchWhile(v, topInset)) {
                WindowInsets res = delegate.onApplyWindowInsets(v, stripTopInset(insets));
                zeroTopInsetOnView(v, topInset);
                return stripTopInset(res);
            }
            WindowInsets res = delegate.onApplyWindowInsets(v, insets);
            zeroTopInsetOnView(v, topInset);
            return stripTopInset(res);
        }

        // 6. All other browse views (Toolbar, ActionBarContainer, Search header, Fragment roots):
        //    Enforce the single-inset invariant BEFORE measure/layout:
        //    - If an ancestor below WatchWhileLayout already applied >= minSb (or is a
        //      CollapsingToolbarLayout that offsets its children internally), pass top=0!
        //    - Otherwise let delegate apply ONCE, convert any status-bar topMargin on top bars
        //      to idempotent paddingTop, clamp double-padding, and consume top for descendants.
        if (hasAncestorTopInsetBelowWatchWhile(v, topInset)) {
            PadRecord rec = padRecords.get(v);
            if (rec != null && rec.appliedPx > 0) {
                setIdempotentSafePad(v, 0);
            }
            WindowInsets res = delegate.onApplyWindowInsets(v, stripTopInset(insets));
            return stripTopInset(res);
        }

        WindowInsets res = delegate.onApplyWindowInsets(v, insets);

        if (isTopBarLikeView(v)) {
            convertStatusBarTopMarginToIdempotentPad(v, topInset);
        }
        clampSingleViewDoublePad(v, topInset);

        if (v.getPaddingTop() >= minSb || readTopMargin(v) >= minSb) {
            return stripTopInset(res);
        }
        return res;
    }

    private static boolean isPlayerOrPivotView(@Nullable View v) {
        if (v == null) return false;
        int id = v.getId();
        if (id == View.NO_ID) return false;
        if (playerPageId != 0 && id == playerPageId) return true;
        if (pivotBarId != 0 && id == pivotBarId) return true;
        if (playerPageId == 0 || pivotBarId == 0) {
            String name = getEntryNameLower(v);
            if ("player_page".equals(name) || "pivot_bar".equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isProtectedFromInsetTouch(@Nullable View v) {
        if (v == null) return true;
        String clsName = v.getClass().getName();
        if (clsName.startsWith("app.morphe.extension.")) return true;
        if (isSubclassOf(v.getClass(), "WatchWhileLayout")) return true;
        if (PROTECT_NOW_PLAYING.get() && isPlayerOrPivotView(v)) return true;

        ViewParent p = v.getParent();
        int hops = 0;
        while (p instanceof View pv && hops < MAX_TREE_DEPTH) {
            if (PROTECT_NOW_PLAYING.get() && isPlayerOrPivotView(pv)) {
                return true;
            }
            if (pv.getClass().getName().startsWith("app.morphe.extension.")) {
                return true;
            }
            p = pv.getParent();
            hops++;
        }
        return false;
    }

    private static boolean isSystemChromeAboveContent(View v, @Nullable View decor) {
        if (v == decor) return true;
        if (v.getId() == android.R.id.content) return false;
        if (decor != null && v.getParent() == decor) {
            int id = v.getId();
            if (id != android.R.id.statusBarBackground && id != android.R.id.navigationBarBackground) {
                return true;
            }
        }
        if ("action_bar_root".equals(getEntryNameLower(v))) return true;
        if (v instanceof ViewGroup && decor != null) {
            View content = getCachedContentView(decor, getDecorState(decor));
            if (content != null) {
                ViewParent p = content.getParent();
                int hops = 0;
                while (p instanceof View pv && pv != decor && hops < 5) {
                    if (pv == v) return true;
                    p = pv.getParent();
                    hops++;
                }
            }
        }
        return false;
    }

    private static boolean isAboveWatchWhile(@Nullable View v, @Nullable View decor) {
        if (v == null || v == decor || isSystemChromeAboveContent(v, decor)) return false;
        if (v.getId() == android.R.id.content) return true;
        if (isSubclassOf(v.getClass(), "WatchWhileLayout") || isPlayerOrPivotView(v)) return false;
        String name = getEntryNameLower(v);
        if ("accessibility_layer_container".equals(name)
                || "main_layout_wrapper".equals(name)
                || "watch_while_layout_wrapper".equals(name)) {
            return true;
        }
        if (v instanceof ViewGroup vg && !isNamedBrowseContainer(v) && !isInsideBrowseSubtree(v)) {
            return containsWatchWhileDescendant(vg, 0);
        }
        return false;
    }

    private static boolean containsWatchWhileDescendant(ViewGroup root, int depth) {
        if (root == null || depth > 4) return false;
        for (int i = 0; i < root.getChildCount(); i++) {
            View ch = root.getChildAt(i);
            if (ch == null) continue;
            Class<?> cls = ch.getClass();
            if (isSubclassOf(cls, "WatchWhileLayout")) return true;
            if (ch instanceof ViewGroup vg && !isPlayerOrPivotView(ch)
                    && !isVerticalScrollableView(vg) && !isSubclassOf(cls, "ViewPager")) {
                if (containsWatchWhileDescendant(vg, depth + 1)) return true;
            }
        }
        return false;
    }

    private static boolean isInsideBrowseSubtree(@Nullable View v) {
        if (v == null) return false;
        ViewParent p = v.getParent();
        int hops = 0;
        while (p instanceof View pv && hops < MAX_TREE_DEPTH) {
            if (isPlayerOrPivotView(pv)) return false;
            if (isSubclassOf(pv.getClass(), "WatchWhileLayout")) return true;
            if (pv.getId() == android.R.id.content) return false;
            p = pv.getParent();
            hops++;
        }
        return false;
    }

    private static boolean isNamedBrowseContainer(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return false;
        for (int bcId : browseContainerIds) {
            if (id == bcId) return true;
        }
        return false;
    }

    private static boolean isDirectChildOfNamedBrowseContainer(View v) {
        ViewParent p = v.getParent();
        return (p instanceof View pv) && isNamedBrowseContainer(pv);
    }

    private static boolean hasAncestorTopInsetBelowWatchWhile(View v, int statusBarH) {
        int minSb = minStatusBarPx(statusBarH);
        ViewParent p = v.getParent();
        int hops = 0;
        while (p instanceof View pv && hops < 16) {
            if (pv.getId() == android.R.id.content || isSubclassOf(pv.getClass(), "WatchWhileLayout")) {
                break;
            }
            if (pv.getPaddingTop() >= minSb || readTopMargin(pv) >= minSb) {
                return true;
            }
            if (isCollapsingToolbar(pv) && pv.getFitsSystemWindows()) {
                return true;
            }
            p = pv.getParent();
            hops++;
        }
        return false;
    }

    private static int extractTopSystemInset(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Api30Helper.extractTopSystemInset(insets);
        }
        return insets.getSystemWindowInsetTop();
    }

    private static WindowInsets stripTopInset(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Api30Helper.stripTopInset(insets);
        }
        if (insets.getSystemWindowInsetTop() == 0) return insets;
        return insets.replaceSystemWindowInsets(
                insets.getSystemWindowInsetLeft(),
                0,
                insets.getSystemWindowInsetRight(),
                insets.getSystemWindowInsetBottom()
        );
    }

    private static WindowInsets restoreTopInset(@Nullable WindowInsets afterDelegate, WindowInsets original) {
        if (afterDelegate == null) return original;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Api30Helper.restoreTopInset(afterDelegate, original);
        }
        int origTop = original.getSystemWindowInsetTop();
        if (afterDelegate.getSystemWindowInsetTop() >= origTop) return afterDelegate;
        return afterDelegate.replaceSystemWindowInsets(
                afterDelegate.getSystemWindowInsetLeft(),
                origTop,
                afterDelegate.getSystemWindowInsetRight(),
                afterDelegate.getSystemWindowInsetBottom()
        );
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private static final class Api29Helper {
        static boolean isStatusBarContrastEnforced(Window window) {
            return window.isStatusBarContrastEnforced();
        }

        static void setStatusBarContrastEnforced(Window window, boolean enforced) {
            window.setStatusBarContrastEnforced(enforced);
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private static final class Api30Helper {
        static void setDecorFitsSystemWindows(Window window, boolean decorFitsSystemWindows) {
            window.setDecorFitsSystemWindows(decorFitsSystemWindows);
        }

        static boolean clearStatusBarFitInsetsType(WindowManager.LayoutParams wlp) {
            int fitTypes = wlp.getFitInsetsTypes();
            int nextFitTypes = fitTypes & ~WindowInsets.Type.statusBars();
            if (nextFitTypes != fitTypes) {
                wlp.setFitInsetsTypes(nextFitTypes);
                return true;
            }
            return false;
        }

        static int extractTopSystemInset(WindowInsets insets) {
            int sb = insets.getInsets(WindowInsets.Type.statusBars()).top;
            int sbIgn = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top;
            int dc = insets.getInsets(WindowInsets.Type.displayCutout()).top;
            int dcIgn = insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top;
            return Math.max(Math.max(sb, sbIgn), Math.max(dc, dcIgn));
        }

        static WindowInsets stripTopInset(WindowInsets insets) {
            android.graphics.Insets sb = insets.getInsets(WindowInsets.Type.statusBars());
            android.graphics.Insets sbIgn = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars());
            android.graphics.Insets dc = insets.getInsets(WindowInsets.Type.displayCutout());
            android.graphics.Insets dcIgn = insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout());
            android.graphics.Insets sys = insets.getSystemWindowInsets();
            android.graphics.Insets stable = insets.getStableInsets();
            if (sb.top == 0 && sbIgn.top == 0 && dc.top == 0 && dcIgn.top == 0
                    && sys.top == 0 && stable.top == 0) {
                return insets;
            }
            WindowInsets.Builder b = new WindowInsets.Builder(insets);
            b.setInsets(WindowInsets.Type.statusBars(),
                    android.graphics.Insets.of(sb.left, 0, sb.right, sb.bottom));
            b.setInsetsIgnoringVisibility(WindowInsets.Type.statusBars(),
                    android.graphics.Insets.of(sbIgn.left, 0, sbIgn.right, sbIgn.bottom));
            b.setInsets(WindowInsets.Type.displayCutout(),
                    android.graphics.Insets.of(dc.left, 0, dc.right, dc.bottom));
            b.setInsetsIgnoringVisibility(WindowInsets.Type.displayCutout(),
                    android.graphics.Insets.of(dcIgn.left, 0, dcIgn.right, dcIgn.bottom));
            if (dc.top > 0 && dc.left == 0 && dc.right == 0 && dc.bottom == 0) {
                b.setDisplayCutout(null);
            }
            if (sys.top != 0) {
                b.setSystemWindowInsets(android.graphics.Insets.of(sys.left, 0, sys.right, sys.bottom));
            }
            if (stable.top != 0) {
                b.setStableInsets(android.graphics.Insets.of(stable.left, 0, stable.right, stable.bottom));
            }
            return b.build();
        }

        static WindowInsets restoreTopInset(WindowInsets afterDelegate, WindowInsets original) {
            android.graphics.Insets origSb = original.getInsets(WindowInsets.Type.statusBars());
            android.graphics.Insets origSbIgn = original.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars());
            android.graphics.Insets origDc = original.getInsets(WindowInsets.Type.displayCutout());
            android.graphics.Insets origDcIgn = original.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout());
            android.graphics.Insets curSb = afterDelegate.getInsets(WindowInsets.Type.statusBars());
            android.graphics.Insets curDc = afterDelegate.getInsets(WindowInsets.Type.displayCutout());
            android.graphics.Insets origSys = original.getSystemWindowInsets();
            android.graphics.Insets curSys = afterDelegate.getSystemWindowInsets();
            android.graphics.Insets origStable = original.getStableInsets();
            android.graphics.Insets curStable = afterDelegate.getStableInsets();
            if (curSb.top >= origSb.top && curDc.top >= origDc.top
                    && curSys.top >= origSys.top && curStable.top >= origStable.top) {
                return afterDelegate;
            }
            android.graphics.Insets curSbIgn = afterDelegate.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars());
            android.graphics.Insets curDcIgn = afterDelegate.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout());
            WindowInsets.Builder b = new WindowInsets.Builder(afterDelegate);
            b.setInsets(WindowInsets.Type.statusBars(),
                    android.graphics.Insets.of(curSb.left, Math.max(curSb.top, origSb.top), curSb.right, curSb.bottom));
            b.setInsetsIgnoringVisibility(WindowInsets.Type.statusBars(),
                    android.graphics.Insets.of(curSbIgn.left, Math.max(curSbIgn.top, origSbIgn.top), curSbIgn.right, curSbIgn.bottom));
            b.setInsets(WindowInsets.Type.displayCutout(),
                    android.graphics.Insets.of(curDc.left, Math.max(curDc.top, origDc.top), curDc.right, curDc.bottom));
            b.setInsetsIgnoringVisibility(WindowInsets.Type.displayCutout(),
                    android.graphics.Insets.of(curDcIgn.left, Math.max(curDcIgn.top, origDcIgn.top), curDcIgn.right, curDcIgn.bottom));
            if (original.getDisplayCutout() != null && afterDelegate.getDisplayCutout() == null) {
                b.setDisplayCutout(original.getDisplayCutout());
            }
            if (curSys.top < origSys.top) {
                b.setSystemWindowInsets(android.graphics.Insets.of(curSys.left, origSys.top, curSys.right, curSys.bottom));
            }
            if (curStable.top < origStable.top) {
                b.setStableInsets(android.graphics.Insets.of(curStable.left, origStable.top, curStable.right, curStable.bottom));
            }
            return b.build();
        }
    }

    // =========================================================================
    // Pre-Draw Sync & Visual Invariant Enforcement
    // =========================================================================

    private static boolean syncBrowseAndEnforceInvariants(
            Activity activity, Window window, View decorView, DecorState state
    ) {
        if (!ENABLED.get() || !decorView.isAttachedToWindow()) return false;

        boolean mutated = false;
        configureEdgeToEdgeWindow(window, decorView);
        if (SUPPRESS_SCRIMS.get()) {
            suppressDecorStatusBarOverlays(decorView);
        }
        enforceVisualScrimsO1(window);

        int screenW = decorView.getWidth();
        int screenH = decorView.getHeight();
        if (screenW <= 0 || screenH <= 0) return false;

        int statusBarH = resolveLiveStatusBarHeight(decorView);
        if (statusBarH <= 0) return false;

        boolean dimsChanged = (state.lastWidth != screenW
                || state.lastHeight != screenH
                || state.lastStatusBarHeight != statusBarH);
        if (state.lastStatusBarHeight > 0 && state.lastStatusBarHeight != statusBarH) {
            reconcilePadRecordsForNewStatusBarHeight(effectiveTopInsetPx(statusBarH));
            mutated = true;
        }
        state.lastStatusBarHeight = statusBarH;
        state.lastWidth = screenW;
        state.lastHeight = screenH;

        decorView.getLocationOnScreen(tmpLoc);
        int decorTop = tmpLoc[1];

        // 1. Ensure system roots (DecorView -> mContentRoot -> android.R.id.content) start at y = 0
        if (clearSystemContentFrameTopInsets(decorView, state, statusBarH)) {
            mutated = true;
        }

        View playerPage = (playerPageId != 0) ? decorView.findViewById(playerPageId) : null;
        View pivotBar = (pivotBarId != 0) ? decorView.findViewById(pivotBarId) : null;

        // 1b. If expanded Now Playing top controls still collide with the status bar (e.g. startup
        //     inset race before setDecorFitsSystemWindows took effect), trigger a one-shot native
        //     requestApplyInsets on WatchWhileLayout / player_page so YT Music lays out natively.
        if (PROTECT_NOW_PLAYING.get()) {
            refreshExpandedPlayerInsetsIfNeeded(playerPage, decorTop, statusBarH, state);
        }

        // 2. Detect structural browse changes so scroll/animation global layouts don't trigger full walks.
        ViewGroup browseContainer = resolveBrowseContainer(decorView, playerPage, pivotBar, state);
        boolean browseChanged = false;
        if (browseContainer != null) {
            int childCount = browseContainer.getChildCount();
            View topChild = findTopVisibleChild(browseContainer);
            if (childCount != state.lastBrowseChildCount || topChild != state.lastTopVisibleChildRef.get()) {
                browseChanged = true;
                state.lastBrowseChildCount = childCount;
                state.lastTopVisibleChildRef = new WeakReference<>(topChild);
            }
        }

        long nowMs = SystemClock.uptimeMillis();
        boolean runFullScan = state.forceFullScan
                || dimsChanged
                || browseChanged
                || state.lastTopBarRef.get() == null
                || (nowMs - state.lastFullScanUptimeMs) >= FULL_SCAN_COOLDOWN_MS;

        View foundTopBar = null;
        if (runFullScan) {
            state.forceFullScan = false;
            state.lastFullScanUptimeMs = nowMs;

            // 3. Lightweight chrome structural pass.
            foundTopBarScratch[0] = null;
            if (processBrowseTree(
                    decorView, decorView, playerPage, pivotBar,
                    screenW, screenH, decorTop, statusBarH,
                    false, false, foundTopBarScratch, 0
            )) {
                mutated = true;
            }
            foundTopBar = foundTopBarScratch[0];
            foundTopBarScratch[0] = null;
            if (foundTopBar != null) {
                state.lastTopBarRef = new WeakReference<>(foundTopBar);
            }

            if (mutated) {
                state.layoutDirty = true;
                state.forceFullScan = true;
                return true;
            }

            // 4. Enforce the exact single-inset visual invariant on Search bar OR active Top Bar
            if (SEARCH_SAFE_PADDING.get()) {
                int searchResult = enforceSearchBarInvariant(decorView, playerPage, screenW, decorTop, statusBarH);
                if (searchResult == SEARCH_MUTATED) {
                    state.layoutDirty = true;
                    state.forceFullScan = true;
                    return true;
                }
                if (searchResult == SEARCH_CLEAN) {
                    return false;
                }
            }
        } else if (mutated) {
            state.layoutDirty = true;
            return true;
        }

        View activeTopBar = (foundTopBar != null) ? foundTopBar : state.lastTopBarRef.get();
        if (activeTopBar != null && activeTopBar.isAttachedToWindow() && activeTopBar.isShown()) {
            if (enforceTopBarInvariant(activeTopBar, decorView, screenW, decorTop, statusBarH)) {
                state.layoutDirty = true;
                return true;
            }
        }

        return false;
    }

    private static void refreshExpandedPlayerInsetsIfNeeded(
            @Nullable View playerPage, int decorTop, int statusBarH, DecorState state
    ) {
        if (playerPage == null || !playerPage.isAttachedToWindow() || !playerPage.isShown()) {
            state.playerInsetsRefreshed = false;
            return;
        }
        playerPage.getLocationOnScreen(tmpLoc2);
        int pageTop = tmpLoc2[1] - decorTop;
        if (pageTop > statusBarH) {
            state.playerInsetsRefreshed = false;
            return;
        }
        if (pageTop > Math.round(dpToPx(6f)) || state.playerInsetsRefreshed || playerTopControlsId == 0) {
            return;
        }
        View topControls = playerPage.findViewById(playerTopControlsId);
        if (topControls == null || !topControls.isShown()
                || topControls.getAlpha() <= 0.5f || topControls.getHeight() <= 0) {
            return;
        }
        topControls.getLocationOnScreen(tmpLoc2);
        int controlsTop = tmpLoc2[1] - decorTop + topControls.getPaddingTop();
        if (controlsTop < minStatusBarPx(statusBarH)) {
            state.playerInsetsRefreshed = true;
            ViewParent p = playerPage.getParent();
            if (p instanceof View pv && isSubclassOf(pv.getClass(), "WatchWhileLayout")) {
                pv.requestApplyInsets();
            }
            playerPage.requestApplyInsets();
        }
    }

    private static boolean clearSystemContentFrameTopInsets(
            View decorView, DecorState state, int statusBarH
    ) {
        boolean changed = false;
        View contentView = getCachedContentView(decorView, state);
        if (contentView != null) {
            View cur = contentView;
            int hops = 0;
            while (cur != null && cur != decorView && hops < 6) {
                if (zeroTopInsetOnView(cur, statusBarH)) {
                    changed = true;
                }
                if (cur != contentView) {
                    ensureZeroTopInsetsGuard(cur);
                } else {
                    if (cur.getFitsSystemWindows()) {
                        cur.setFitsSystemWindows(false);
                    }
                    if (!wrappedInsetViews.contains(cur)) {
                        wrappedInsetViews.add(cur);
                        cur.setOnApplyWindowInsetsListener(ZeroTopPassThroughListener.INSTANCE);
                    }
                }
                unclipContainer(cur, false);
                ViewParent p = cur.getParent();
                cur = (p instanceof View pv) ? pv : null;
                hops++;
            }
        }
        if (zeroTopInsetOnView(decorView, statusBarH)) {
            changed = true;
        }
        return changed;
    }

    private static boolean processBrowseTree(
            View view,
            View decorView,
            @Nullable View playerPage,
            @Nullable View pivotBar,
            int screenW,
            int screenH,
            int decorTop,
            int statusBarH,
            boolean insideFullBleed,
            boolean insideScrollable,
            View[] foundTopBarOut,
            int depth
    ) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() == View.GONE) return false;
        if (view == playerPage || view == pivotBar || isPlayerOrPivotView(view)) return false;

        Class<?> cls = view.getClass();
        if (cls.getName().startsWith("app.morphe.extension.")) return false;
        if (insideScrollable && !insideFullBleed) return false;

        boolean mutated = false;
        String resName = getEntryNameLower(view);
        boolean nextFullBleed = insideFullBleed || isFullBleedFeed(view, resName);

        // 1. Dedicated leaf status-bar scrim or spacer pinned at y = 0..statusBarH
        boolean isLeafOrEmpty = !(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() == 0;
        if (isLeafOrEmpty && isNonContentLeaf(view) && view.getVisibility() == View.VISIBLE) {
            int w = view.getWidth();
            int h = view.getHeight();
            int minSb = minStatusBarPx(statusBarH);
            int maxSb = maxStatusBarPx(statusBarH);
            boolean namedSb = resName.contains("status_bar") || resName.contains("statusbar");
            boolean sizedSb = (w >= screenW * 0.80f && h >= minSb && h <= maxSb);
            if ((namedSb && h > 0 && h <= maxSb) || sizedSb) {
                view.getLocationOnScreen(tmpLoc2);
                int vTop = tmpLoc2[1] - decorTop;
                int vBottom = vTop + h;
                if (vTop >= -Math.round(dpToPx(6f)) && vTop <= Math.round(dpToPx(8f)) && vBottom <= maxSb) {
                    if (handleStatusBarSpacerOrScrim(view, statusBarH)) {
                        mutated = true;
                    }
                    return mutated;
                }
            }
        }

        // 1b. Full-width header / playlist blurred backdrop ImageView or container starting at
        //     y ~ statusBarH: pull cleanly to y = 0 while preserving its native bottom edge and
        //     clipping so Home/detail gradients never bleed or shift behind feed rows.
        if (DETAIL_PAGE_BLEED.get() && view != decorView && view.isShown()
                && isBackdropLikeView(view, resName, screenW, statusBarH, true)) {
            int minSbBd = minStatusBarPx(statusBarH);
            int maxSbBd = maxStatusBarPx(statusBarH);
            int pTopBd = view.getPaddingTop();
            int mTopBd = readTopMargin(view);
            if ((pTopBd >= minSbBd && pTopBd <= maxSbBd) || (mTopBd >= minSbBd && mTopBd <= maxSbBd)) {
                view.getLocationOnScreen(tmpLoc2);
                int vTopBd = tmpLoc2[1] - decorTop;
                if (vTopBd >= -12 && vTopBd <= maxSbBd) {
                    if (pullBackdropToTop(view, statusBarH)) {
                        mutated = true;
                    }
                    ensureZeroTopInsetsGuard(view);
                    clampClipBoundsTopOnly(view);
                }
            }
        }

        if (!(view instanceof ViewGroup vg)) return mutated;

        boolean isWatchWhile = isSubclassOf(cls, "WatchWhileLayout");
        boolean isCoordinator = isSubclassOf(cls, "CoordinatorLayout");
        boolean isAppBar = isSubclassOf(cls, "AppBarLayout");
        boolean isCollapsing = isCollapsingToolbar(vg);
        boolean isDrawer = isSubclassOf(cls, "DrawerLayout");
        boolean isScrimInsets = isSubclassOf(cls, "ScrimInsetsFrameLayout");
        boolean isToolbar = isSubclassOf(cls, "Toolbar");
        boolean isScrollable = (vg != decorView) && isVerticalScrollableView(vg);

        // 2. Clear canvas-drawn status bar scrims (preserving CollapsingToolbarLayout contentScrim!)
        if (SUPPRESS_SCRIMS.get()) {
            clearCanvasStatusBarScrims(vg, isAppBar, isScrimInsets);
        }

        int w = vg.getWidth();
        int h = vg.getHeight();
        int minSb = minStatusBarPx(statusBarH);
        int maxSb = maxStatusBarPx(statusBarH);

        // 3. Handle AppBarLayout, CollapsingToolbarLayout, & standalone pinned Toolbars.
        if (isAppBar && vg.isShown() && w >= screenW * 0.80f && h > 0) {
            vg.getLocationOnScreen(tmpLoc2);
            int vTop = tmpLoc2[1] - decorTop;
            if (vTop <= statusBarH * 2 + Math.round(dpToPx(64f))) {
                foundTopBarOut[0] = vg;
                if (vTop >= -2 && !hasActiveVerticalTranslation(vg, decorView)
                        && handleAppBarLayout(vg, vTop, statusBarH)) {
                    mutated = true;
                }
            }
        } else if (DETAIL_PAGE_BLEED.get() && isCollapsing && vg.isShown() && w >= screenW * 0.80f && h > 0) {
            unclipContainer(vg, false);
            if (zeroTopInsetOnView(vg, statusBarH)) {
                mutated = true;
            }
        } else if ((isToolbar || isSubclassOf(cls, "ActionBarContainer") || isTopBarLikeView(vg))
                && !isInsideAppBar(vg) && vg.isShown() && w >= screenW * 0.80f && h > 0) {
            vg.getLocationOnScreen(tmpLoc2);
            int vTop = tmpLoc2[1] - decorTop;
            if (vTop <= statusBarH * 2 + Math.round(dpToPx(64f))) {
                foundTopBarOut[0] = vg;
                if (vTop >= -2 && vTop < minSb && !hasActiveVerticalTranslation(vg, decorView)
                        && convertStatusBarTopMarginToIdempotentPad(vg, statusBarH)) {
                    mutated = true;
                }
                unclipContainer(vg, false);
            }
        }

        // 4. Clear blocking status-bar top insets on full-screen browse containers
        boolean isSysChromeAbove = isSystemChromeAboveContent(vg, decorView);
        boolean isAboveWwl = isAboveWatchWhile(vg, decorView);
        if (!isWatchWhile && !isSysChromeAbove && !isAppBar && !isCollapsing && !isTopBarLikeView(vg)
                && vg != decorView && vg.getId() != android.R.id.content
                && vg.isShown() && w >= screenW * 0.85f && h >= screenH * 0.45f) {
            vg.getLocationOnScreen(tmpLoc2);
            int vTop = tmpLoc2[1] - decorTop;
            if (vTop >= -12 && vTop <= maxSb) {
                if (isAboveWwl) {
                    if (zeroTopInsetOnView(vg, statusBarH)) {
                        mutated = true;
                    }
                    unclipContainer(vg, true);
                } else if (isScrollable) {
                    unclipContainer(vg, false);
                    int mTop = readTopMargin(vg);
                    if (mTop >= minSb && mTop <= maxSb) {
                        if (zeroTopMargin(vg)) mutated = true;
                        if (!nextFullBleed && vg.getPaddingTop() < minSb) {
                            if (setIdempotentSafePad(vg, Math.min(mTop, effectiveTopInsetPx(statusBarH)))) mutated = true;
                        }
                    }
                    if (nextFullBleed && vg.getPaddingTop() >= minSb && vg.getPaddingTop() <= maxSb) {
                        if (zeroTopPadding(vg)) mutated = true;
                    }
                } else if (isCoordinator || isDrawer || isScrimInsets
                        || isNamedBrowseContainer(vg) || nextFullBleed) {
                    unclipContainer(vg, true);
                    if (zeroTopInsetOnView(vg, statusBarH)) {
                        mutated = true;
                    }
                    ensureZeroTopInsetsGuard(vg);
                } else {
                    int pTop = vg.getPaddingTop();
                    int mTop = readTopMargin(vg);
                    if ((pTop >= minSb && pTop <= maxSb) || (mTop >= minSb && mTop <= maxSb)) {
                        boolean containsSearch = containsVisibleSearchEditTextShallow(vg, 0);
                        View topBarChild = findTopBarDescendant(vg, playerPage, 0);
                        if (topBarChild != null) {
                            boolean childHasTopInset = (topBarChild.getPaddingTop() >= minSb
                                    || readTopMargin(topBarChild) >= minSb);
                            if (!containsSearch || childHasTopInset) {
                                if (zeroTopInsetOnView(vg, statusBarH)) mutated = true;
                                ensureZeroTopInsetsGuard(vg);
                                unclipContainer(vg, true);
                            }
                        } else if (!containsSearch
                                && (hasBackdropDescendant(vg, 0)
                                        || hasFullHeightScrollerDescendant(vg, playerPage, screenH, 0))) {
                            if (zeroTopInsetOnView(vg, statusBarH)) mutated = true;
                            ensureZeroTopInsetsGuard(vg);
                            unclipContainer(vg, true);
                        }
                    }
                }
            }
        }

        if (isSubclassOf(cls, "RecyclerView") && !nextFullBleed) {
            return mutated;
        }

        for (int i = 0; i < vg.getChildCount(); i++) {
            if (processBrowseTree(
                    vg.getChildAt(i), decorView, playerPage, pivotBar,
                    screenW, screenH, decorTop, statusBarH,
                    nextFullBleed, isScrollable, foundTopBarOut, depth + 1
            )) {
                mutated = true;
            }
        }
        return mutated;
    }

    private static boolean handleAppBarLayout(ViewGroup appBar, int appBarTop, int statusBarH) {
        boolean mutated = false;
        int minSb = minStatusBarPx(statusBarH);
        unclipContainer(appBar, false);
        if (SUPPRESS_SCRIMS.get()) {
            clearCanvasStatusBarScrims(appBar, true, false);
        }

        // Collapse any pure status-bar spacer child inside AppBarLayout
        for (int i = 0; i < appBar.getChildCount(); i++) {
            View child = appBar.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (isPureStatusBarSpacerInAppBar(child, statusBarH)) {
                if (collapseSpacer(child)) mutated = true;
            }
        }

        boolean hadBlockingAppBarInset = zeroTopInsetOnView(appBar, statusBarH);
        if (hadBlockingAppBarInset) {
            mutated = true;
        }
        if (TRANSPARENT_TOP_BAR.get()) {
            clearScrollingTopBarBackground(appBar);
        }

        if (!hasDirectCollapsingToolbarChild(appBar)) {
            boolean alreadyOffsetByAncestor = (appBarTop >= minSb)
                    || hasAncestorTopInsetBelowWatchWhile(appBar, statusBarH);
            if (!alreadyOffsetByAncestor) {
                if (applyAppBarFirstChildSafeInset(appBar, statusBarH, minSb)) {
                    mutated = true;
                }
            }
            if (TRANSPARENT_TOP_BAR.get() && isMainBrowseAppBar(appBar)) {
                clearMainBrowseAppBarChildBackgrounds(appBar);
            }
        } else if (DETAIL_PAGE_BLEED.get()) {
            for (int i = 0; i < appBar.getChildCount(); i++) {
                View child = appBar.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (isCollapsingToolbar(child)) {
                    if (SUPPRESS_SCRIMS.get()) {
                        clearCanvasStatusBarScrims(child, false, false);
                    }
                    unclipContainer(child, false);
                    if (zeroTopInsetOnView(child, statusBarH)) {
                        hadBlockingAppBarInset = true;
                        mutated = true;
                    }
                }
            }
        }

        if (hadBlockingAppBarInset && insetRefreshedAppBars.add(appBar) && appBar.isAttachedToWindow()) {
            ViewParent parent = appBar.getParent();
            if (parent instanceof View pv && isSubclassOf(pv.getClass(), "CoordinatorLayout")) {
                pv.requestApplyInsets();
            } else {
                appBar.requestApplyInsets();
            }
        }
        return mutated;
    }

    private static boolean applyAppBarFirstChildSafeInset(ViewGroup appBar, int statusBarH, int minSb) {
        View firstBar = findFirstVisibleNonSpacerChild(appBar, statusBarH);
        if (firstBar == null || isCollapsingToolbar(firstBar)) return false;
        boolean changed = zeroTopMargin(firstBar);
        if (firstBar.isLaidOut() && firstBar.getTop() >= minSb) {
            PadRecord existing = padRecords.get(firstBar);
            if (existing != null && existing.appliedPx > 0 && setIdempotentSafePad(firstBar, 0)) {
                changed = true;
            }
            unclipContainer(firstBar, false);
            return changed;
        }
        int desiredPad = effectiveTopInsetPx(statusBarH);
        PadRecord existingRec = padRecords.get(firstBar);
        if (existingRec != null || firstBar.getPaddingTop() < minSb) {
            if (setIdempotentSafePad(firstBar, desiredPad)) {
                changed = true;
            }
        }
        unclipContainer(firstBar, false);
        return changed;
    }

    private static boolean hasMainBrowseHeaderChild(ViewGroup appBar) {
        return hasMainBrowseHeaderChildShallow(appBar, 0);
    }

    private static boolean hasMainBrowseHeaderChildShallow(ViewGroup vg, int depth) {
        if (depth > 2) return false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            Class<?> cls = child.getClass();
            if (isSubclassOf(cls, "Toolbar") || isCollapsingToolbar(child)) continue;
            String name = getEntryNameLower(child);
            if (name.equals("header_container") || name.equals("tabs")
                    || name.contains("chip_cloud") || name.contains("chip_bar")) {
                return true;
            }
            if (child instanceof ViewGroup cvg && !isVerticalScrollableView(cvg)
                    && hasMainBrowseHeaderChildShallow(cvg, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true for main browse tabs (Home, Explore, Library) where the AppBarLayout's
     * Toolbar and chip header should be completely transparent over the backdrop and scrolling feed.
     * Returns false for detail sub-pages (Playlists, Albums, Podcasts, Artists) so their pinned
     * Toolbar keeps its native scroll-fade background when scrolled over track lists.
     * Uses zero R8-obfuscated reflection -- inspects only standard Android/XML view types, IDs,
     * and public Toolbar navigation icon state.
     */
    private static boolean isMainBrowseAppBar(ViewGroup appBar) {
        if (hasDirectCollapsingToolbarChild(appBar)) return false;
        if (hasMainBrowseHeaderChild(appBar)) return true;
        return !hasToolbarWithBackButtonShallow(appBar, 0);
    }

    private static boolean hasToolbarWithBackButtonShallow(ViewGroup vg, int depth) {
        if (depth > 2) return false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (isSubclassOf(child.getClass(), "Toolbar") && child instanceof ViewGroup toolbarVg) {
                if (toolbarHasBackNavigationButton(toolbarVg)) {
                    return true;
                }
            } else if (child instanceof ViewGroup cvg && !isCollapsingToolbar(child)
                    && hasToolbarWithBackButtonShallow(cvg, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean toolbarHasBackNavigationButton(ViewGroup toolbar) {
        if (hasToolbarNavigationIcon(toolbar)) {
            return true;
        }
        int toolbarW = toolbar.getWidth();
        boolean rtl = (toolbar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);
        int startEdgeTol = Math.round(dpToPx(24f));
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View c = toolbar.getChildAt(i);
            if (c == null || c.getVisibility() != View.VISIBLE) continue;
            String name = getEntryNameLower(c);
            if (name.contains("back_navigation") || name.contains("nav_button")
                    || name.contains("navigation_icon") || name.contains("up_button")) {
                return true;
            }
            CharSequence desc = c.getContentDescription();
            if (desc != null) {
                String d = desc.toString().toLowerCase(Locale.US);
                if (d.contains("navigate up") || d.equals("back") || d.startsWith("back ")) {
                    return true;
                }
            }
            if ((c instanceof ImageButton || c.getClass().getName().endsWith("ImageButton"))
                    && toolbarW > 0 && c.isLaidOut()) {
                boolean atStartEdge = rtl
                        ? (toolbarW - c.getRight() <= startEdgeTol)
                        : (c.getLeft() <= startEdgeTol);
                if (atStartEdge && !name.contains("search") && !name.contains("cast")
                        && !name.contains("notification") && !name.contains("activity")
                        && !name.contains("avatar") && !name.contains("account")
                        && !name.contains("menu") && !name.contains("logo")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasToolbarNavigationIcon(ViewGroup toolbar) {
        try {
            Class<?> cls = toolbar.getClass();
            Method getter = toolbarNavIconMethodCache.get(cls);
            if (getter == null) {
                getter = findPublicMethod(cls, "getNavigationIcon");
                toolbarNavIconMethodCache.put(cls, getter != null ? getter : NO_METHOD);
            }
            if (getter != null && getter != NO_METHOD) {
                return getter.invoke(toolbar) != null;
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "hasToolbarNavigationIcon failure: " + ex.getMessage());
        }
        return false;
    }

    private static void clearMainBrowseAppBarChildBackgrounds(ViewGroup appBar) {
        int appBarW = appBar.getWidth();
        for (int i = 0; i < appBar.getChildCount(); i++) {
            View child = appBar.getChildAt(i);
            if (child == null || child.getVisibility() == View.GONE) continue;
            String resName = getEntryNameLower(child);
            if (!isProtectedTopSurface(child, resName, appBarW)) {
                boolean fullWidth = (appBarW <= 0 || child.getWidth() == 0
                        || child.getWidth() >= Math.round(appBarW * 0.85f));
                if (fullWidth) {
                    clearScrollingTopBarBackground(child);
                }
                // Also clear nested full-width wrappers / Toolbars (e.g. header_container, music_item_chrome)
                if (child instanceof ViewGroup cvg && (resName.equals("header_container")
                        || (!isSubclassOf(child.getClass(), "Toolbar") && fullWidth))) {
                    clearShallowHeaderWrappers(cvg, appBarW, 0);
                }
            }
        }
    }

    private static void clearShallowHeaderWrappers(ViewGroup vg, int appBarW, int depth) {
        if (depth > 2) return;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c == null || c.getVisibility() == View.GONE) continue;
            if (isSubclassOf(c.getClass(), "RecyclerView")) {
                clearScrollingTopBarBackground(c);
                continue;
            }
            String name = getEntryNameLower(c);
            if (isProtectedTopSurface(c, name, appBarW)) continue;
            boolean fullWidth = (appBarW <= 0 || c.getWidth() == 0
                    || c.getWidth() >= Math.round(appBarW * 0.85f));
            boolean isBarOrHeader = isSubclassOf(c.getClass(), "Toolbar")
                    || name.equals("header_container")
                    || name.contains("chip_bar")
                    || name.contains("chip_cloud");
            if (fullWidth || isBarOrHeader) {
                clearScrollingTopBarBackground(c);
                if (c instanceof ViewGroup cvg && !isSubclassOf(c.getClass(), "Toolbar")) {
                    clearShallowHeaderWrappers(cvg, appBarW, depth + 1);
                }
            }
        }
    }

    /**
     * Golden single-inset invariant for the Search bar ("<- Type to search"):
     * - If the Search EditText sits well below the status bar (>= statusBarH + 20dp), removes
     *   exact duplicate insets / inflated PadRecords / empty preceding Toolbars & spacers while
     *   marking offending outer containers in forceStripTopInsetViews so IME animations never
     *   re-introduce the gap.
     * - If the Search EditText would collide with the status bar (< statusBarH - 2dp), adds
     *   idempotent 1x statusBarH top padding to the Search bar header container.
     */
    private static int enforceSearchBarInvariant(
            View decorView, @Nullable View playerPage, int screenW, int decorTop, int statusBarH
    ) {
        EditText searchEdit = findVisibleTopSearchEditText(decorView, playerPage, screenW, decorTop, statusBarH, 0);
        if (searchEdit == null) return SEARCH_NOT_PRESENT;
        if (hasActiveVerticalTranslation(searchEdit, decorView)) return SEARCH_CLEAN;

        searchEdit.getLocationOnScreen(tmpLoc2);
        int editTop = tmpLoc2[1] - decorTop;
        int minCollide = statusBarH - Math.round(dpToPx(2f));
        int safeFloor = minCollide;
        int deadSpaceTrigger = statusBarH + Math.round(dpToPx(20f));

        // Guard A: Search bar colliding with status bar clock
        if (editTop < minCollide) {
            View header = findSearchHeaderContainer(searchEdit, decorView, screenW, statusBarH);
            if (header != null && setIdempotentSafePad(header, effectiveTopInsetPx(statusBarH))) {
                return SEARCH_MUTATED;
            }
            return SEARCH_CLEAN;
        }

        if (editTop < deadSpaceTrigger) return SEARCH_CLEAN;

        // Guard B: Search bar pushed down by duplicate status-bar insets or empty preceding bar
        boolean mutated = false;
        int minSb = minStatusBarPx(statusBarH);
        int maxSb = maxStatusBarPx(statusBarH);

        List<View> chain = new ArrayList<>(16);
        View cur = searchEdit;
        int hops = 0;
        while (cur != null && cur != decorView && cur.getId() != android.R.id.content
                && !isSubclassOf(cur.getClass(), "WatchWhileLayout") && hops < 20) {
            chain.add(cur);
            ViewParent p = cur.getParent();
            cur = (p instanceof View pv) ? pv : null;
            hops++;
        }

        // Pass 1: Revert any PadRecord we applied along the chain if removing it stays >= safeFloor
        for (int i = 0; i < chain.size() && editTop >= deadSpaceTrigger; i++) {
            View anc = chain.get(i);
            PadRecord rec = padRecords.get(anc);
            if (rec != null && rec.appliedPx > 0 && editTop - rec.appliedPx >= safeFloor) {
                int removed = rec.appliedPx;
                if (setIdempotentSafePad(anc, 0)) {
                    mutated = true;
                    editTop -= removed;
                }
            }
        }

        // Pass 2: Clamp any single view with >= 1.55x statusBarH paddingTop or both padTop + topMargin
        for (int i = 0; i < chain.size() && editTop >= deadSpaceTrigger; i++) {
            View anc = chain.get(i);
            int pTop = anc.getPaddingTop();
            if (pTop >= Math.round(statusBarH * 1.55f) && pTop <= statusBarH * 3 + Math.round(dpToPx(32f))) {
                int excess = pTop - statusBarH;
                if (editTop - excess >= safeFloor) {
                    if (clampSingleViewDoublePad(anc, statusBarH)) {
                        mutated = true;
                        editTop -= excess;
                    }
                }
            }
            int mTop = readTopMargin(anc);
            if (editTop >= deadSpaceTrigger && anc.getPaddingTop() >= minSb
                    && mTop >= minSb && mTop <= maxSb && editTop - mTop >= safeFloor) {
                if (zeroTopMargin(anc)) {
                    mutated = true;
                    editTop -= mTop;
                }
            }
        }

        // Pass 3: Walk OUTERMOST -> INNERMOST; strip redundant status-bar paddingTop/topMargin on
        // outer ancestors (keeping the innermost inset intact!) and guard them against IME re-apply.
        for (int i = chain.size() - 1; i >= 1 && editTop >= deadSpaceTrigger; i--) {
            View anc = chain.get(i);
            int pTop = anc.getPaddingTop();
            if (pTop >= minSb && pTop <= maxSb && editTop - pTop >= safeFloor) {
                if (zeroTopPadding(anc)) {
                    ensureZeroTopInsetsGuard(anc);
                    mutated = true;
                    editTop -= pTop;
                }
            }
            int mTop = readTopMargin(anc);
            if (editTop >= deadSpaceTrigger && mTop >= minSb && mTop <= maxSb && editTop - mTop >= safeFloor) {
                if (zeroTopMargin(anc)) {
                    ensureZeroTopInsetsGuard(anc);
                    mutated = true;
                    editTop -= mTop;
                }
            }
        }

        // Pass 4: Check preceding siblings directly above any view in the Search chain
        // (e.g., status-bar spacer or emptied Home Toolbar sitting above Search inside LinearLayout/AppBarLayout)
        for (int i = 0; i < chain.size() && editTop >= deadSpaceTrigger; i++) {
            View anc = chain.get(i);
            if (!(anc.getParent() instanceof ViewGroup parent) || parent instanceof FrameLayout) continue;
            anc.getLocationOnScreen(tmpLoc2);
            int ancTop = tmpLoc2[1] - decorTop;
            for (int s = 0; s < parent.getChildCount() && editTop >= deadSpaceTrigger; s++) {
                View sib = parent.getChildAt(s);
                if (sib == null || sib == anc || sib.getVisibility() != View.VISIBLE) continue;
                int sibH = sib.getHeight();
                if (sibH < minSb || sibH > statusBarH + Math.round(dpToPx(72f))) continue;
                sib.getLocationOnScreen(tmpLoc2);
                int sibTop = tmpLoc2[1] - decorTop;
                if (sibTop + sibH > ancTop + Math.round(dpToPx(6f))) continue;

                if (isPureStatusBarSpacerInAppBar(sib, statusBarH) && editTop - sibH >= safeFloor) {
                    if (collapseSpacer(sib)) {
                        mutated = true;
                        editTop -= sibH;
                    }
                } else if (sib instanceof ViewGroup sibVg && !hasVisibleContentChild(sibVg, 0)) {
                    PadRecord sibRec = padRecords.get(sibVg);
                    if (sibRec != null && sibRec.appliedPx > 0 && editTop - sibRec.appliedPx >= safeFloor) {
                        int removed = sibRec.appliedPx;
                        if (setIdempotentSafePad(sibVg, 0)) {
                            mutated = true;
                            editTop -= removed;
                        }
                    } else if (sibVg.getPaddingTop() >= minSb && editTop - sibVg.getPaddingTop() >= safeFloor) {
                        int removed = sibVg.getPaddingTop();
                        if (zeroTopInsetOnView(sibVg, statusBarH)) {
                            mutated = true;
                            editTop -= removed;
                        }
                    }
                }
            }
        }

        return mutated ? SEARCH_MUTATED : SEARCH_CLEAN;
    }

    /**
     * Golden single-inset visual invariant for non-Search top Toolbars / AppBars
     * (Home, Explore, Library, Playlists, Liked Songs, Albums, Podcasts, Artists):
     * - Never collides with the status bar clock (top < statusBarH - 2dp -> apply 1x statusBarH).
     * - Never sits with a double status-bar gap (barContentTop >= statusBarH + deadSpace ->
     *   deduplicate outer ancestors first, then sibling spacers, then redundant PadRecord/padding).
     */
    private static boolean enforceTopBarInvariant(
            View topBar, View decorView, int screenW, int decorTop, int statusBarH
    ) {
        if (!topBar.isLaidOut() || topBar.getWidth() <= 0 || topBar.getHeight() <= 0) return false;
        if (hasActiveVerticalTranslation(topBar, decorView)) return false;

        topBar.getLocationOnScreen(tmpLoc2);
        int barTop = tmpLoc2[1] - decorTop;
        if (barTop < -2) return false; // Currently scrolled partially off-screen

        View targetBar = topBar;
        if (topBar instanceof ViewGroup vg && isSubclassOf(vg.getClass(), "AppBarLayout")) {
            View first = findFirstVisibleNonSpacerChild(vg, statusBarH);
            if (first != null) {
                if (isCollapsingToolbar(first) && first instanceof ViewGroup ctlVg) {
                    View innerToolbar = findToolbarInsideCollapsing(ctlVg, 0);
                    if (innerToolbar != null) {
                        targetBar = innerToolbar;
                    }
                } else {
                    targetBar = first;
                }
            }
        }

        if (!targetBar.isLaidOut() || targetBar.getWidth() <= 0 || targetBar.getHeight() <= 0) return false;

        // If targetBar is empty (e.g. shared Toolbar emptied during Search transition), revert our PadRecord
        if (targetBar instanceof ViewGroup tvg && !hasVisibleContentChild(tvg, 0)) {
            PadRecord rec = padRecords.get(targetBar);
            if (rec != null && rec.appliedPx > 0) {
                return setIdempotentSafePad(targetBar, 0);
            }
            return false;
        }

        View contentAnchor = findToolbarContentLeaf(targetBar, screenW, statusBarH, 0);
        if (contentAnchor == null) return false;

        targetBar.getLocationOnScreen(tmpLoc2);
        int targetBarTop = tmpLoc2[1] - decorTop;
        if (targetBarTop < -2) return false;
        int barContentTop = targetBarTop + targetBar.getPaddingTop();

        contentAnchor.getLocationOnScreen(tmpLoc2);
        int leafTop = tmpLoc2[1] - decorTop;

        int minCollide = statusBarH - Math.round(dpToPx(2f));
        int safeFloor = minCollide;
        int barDeadSpaceTrigger = statusBarH + Math.min(Math.round(dpToPx(24f)), Math.round(statusBarH * 0.65f));
        int leafDeadSpaceTrigger = statusBarH + Math.max(Math.round(dpToPx(28f)), Math.round(statusBarH * 0.65f));

        // Guard A: Content colliding with status bar clock (fixes 054632!)
        if (leafTop < minCollide) {
            return setIdempotentSafePad(targetBar, effectiveTopInsetPx(statusBarH));
        }

        // Guard B: Stacked double inset / extra dead space above Toolbar (fixes Liked Songs & Podcasts!)
        boolean barHasGap = (barContentTop >= barDeadSpaceTrigger);
        boolean leafHasGap = (leafTop >= leafDeadSpaceTrigger);
        if (!barHasGap && !leafHasGap) return false;

        int trackedTop = barHasGap ? barContentTop : leafTop;
        int deadSpaceTrigger = barHasGap ? barDeadSpaceTrigger : leafDeadSpaceTrigger;

        boolean mutated = false;
        int minSb = minStatusBarPx(statusBarH);
        int maxSb = maxStatusBarPx(statusBarH);

        // Build ancestor chain starting from contentAnchor's parent (or targetBar) up to WatchWhileLayout
        List<View> chain = new ArrayList<>(16);
        View startNode = (contentAnchor.getParent() instanceof View pv && pv != decorView) ? pv : targetBar;
        View cur = startNode;
        int targetBarIdx = -1;
        int hops = 0;
        while (cur != null && cur != decorView && cur.getId() != android.R.id.content
                && !isSubclassOf(cur.getClass(), "WatchWhileLayout") && hops < 20) {
            if (cur == targetBar) {
                targetBarIdx = chain.size();
            }
            chain.add(cur);
            ViewParent p = cur.getParent();
            cur = (p instanceof View pv) ? pv : null;
            hops++;
        }
        if (targetBarIdx < 0) {
            chain.clear();
            cur = targetBar;
            targetBarIdx = 0;
            hops = 0;
            while (cur != null && cur != decorView && cur.getId() != android.R.id.content
                    && !isSubclassOf(cur.getClass(), "WatchWhileLayout") && hops < 20) {
                chain.add(cur);
                ViewParent p = cur.getParent();
                cur = (p instanceof View pv) ? pv : null;
                hops++;
            }
        }

        // Pass 1: Clamp any single view with >= 1.55x statusBarH paddingTop OR both padTop + topMargin
        for (int i = 0; i < chain.size() && trackedTop >= deadSpaceTrigger; i++) {
            View anc = chain.get(i);
            int pTop = anc.getPaddingTop();
            if (pTop >= Math.round(statusBarH * 1.55f) && pTop <= statusBarH * 3 + Math.round(dpToPx(32f))) {
                int excess = pTop - statusBarH;
                if (trackedTop - excess >= safeFloor && clampSingleViewDoublePad(anc, statusBarH)) {
                    mutated = true;
                    trackedTop -= excess;
                }
            }
            int mTop = readTopMargin(anc);
            if (trackedTop >= deadSpaceTrigger && anc.getPaddingTop() >= minSb
                    && mTop >= minSb && mTop <= maxSb && trackedTop - mTop >= safeFloor) {
                if (zeroTopMargin(anc)) {
                    mutated = true;
                    trackedTop -= mTop;
                }
            }
        }

        // Pass 2: Walk OUTERMOST -> INNERMOST strictly ABOVE targetBar; strip outer status-bar
        // paddingTop/topMargin FIRST so full-bleed playlist/podcast backdrops pull up to y = 0
        // together with the Toolbar (fixing both the black status-bar strip and the gap above Toolbar).
        for (int i = chain.size() - 1; i > targetBarIdx && trackedTop >= deadSpaceTrigger; i--) {
            View anc = chain.get(i);
            int pTop = anc.getPaddingTop();
            if (pTop >= minSb && pTop <= maxSb && trackedTop - pTop >= safeFloor) {
                if (zeroTopPadding(anc)) {
                    ensureZeroTopInsetsGuard(anc);
                    mutated = true;
                    trackedTop -= pTop;
                }
            }
            int mTop = readTopMargin(anc);
            if (trackedTop >= deadSpaceTrigger && mTop >= minSb && mTop <= maxSb
                    && trackedTop - mTop >= safeFloor) {
                if (zeroTopMargin(anc)) {
                    ensureZeroTopInsetsGuard(anc);
                    mutated = true;
                    trackedTop -= mTop;
                }
            }
        }

        // Pass 3: Check preceding siblings directly above any view in the chain (e.g. status-bar
        // spacer View, empty FrameLayout/Space, or emptied preceding bar inside LinearLayout/AppBarLayout)
        for (int i = 0; i < chain.size() && trackedTop >= deadSpaceTrigger; i++) {
            View anc = chain.get(i);
            if (!(anc.getParent() instanceof ViewGroup parent) || parent instanceof FrameLayout) continue;
            anc.getLocationOnScreen(tmpLoc2);
            int ancTop = tmpLoc2[1] - decorTop;
            for (int s = 0; s < parent.getChildCount() && trackedTop >= deadSpaceTrigger; s++) {
                View sib = parent.getChildAt(s);
                if (sib == null || sib == anc || sib.getVisibility() != View.VISIBLE) continue;
                int sibH = sib.getHeight();
                if (sibH < minSb || sibH > statusBarH + Math.round(dpToPx(72f))) continue;
                sib.getLocationOnScreen(tmpLoc2);
                int sibTop = tmpLoc2[1] - decorTop;
                if (sibTop + sibH > ancTop + Math.round(dpToPx(6f))) continue;

                if (isPureStatusBarSpacerInAppBar(sib, statusBarH) && trackedTop - sibH >= safeFloor) {
                    if (collapseSpacer(sib)) {
                        mutated = true;
                        trackedTop -= sibH;
                    }
                } else if (sib instanceof ViewGroup sibVg && !hasVisibleContentChild(sibVg, 0)) {
                    PadRecord sibRec = padRecords.get(sibVg);
                    if (sibRec != null && sibRec.appliedPx > 0 && trackedTop - sibRec.appliedPx >= safeFloor) {
                        int removed = sibRec.appliedPx;
                        if (setIdempotentSafePad(sibVg, 0)) {
                            mutated = true;
                            trackedTop -= removed;
                        }
                    } else if (sibVg.getPaddingTop() >= minSb && trackedTop - sibVg.getPaddingTop() >= safeFloor) {
                        int removed = sibVg.getPaddingTop();
                        if (zeroTopInsetOnView(sibVg, statusBarH)) {
                            mutated = true;
                            trackedTop -= removed;
                        }
                    }
                }
            }
        }

        // Pass 4: Revert any PadRecord on targetBar or inner wrappers if removing it stays >= safeFloor
        // (e.g. CollapsingToolbarLayout already positioned targetBar at y = statusBarH internally).
        for (int i = targetBarIdx; i >= 0 && trackedTop >= deadSpaceTrigger; i--) {
            View anc = chain.get(i);
            PadRecord rec = padRecords.get(anc);
            if (rec != null && rec.appliedPx > 0 && trackedTop - rec.appliedPx >= safeFloor) {
                int removed = rec.appliedPx;
                if (setIdempotentSafePad(anc, 0)) {
                    mutated = true;
                    trackedTop -= removed;
                }
            }
        }

        // Pass 5: Strip redundant non-PadRecord paddingTop/topMargin on targetBar or inner wrappers
        // (e.g. InsetAdjustingToolbar applying its own paddingTop on top of an ancestor offset).
        for (int i = targetBarIdx; i >= 0 && trackedTop >= deadSpaceTrigger; i--) {
            View anc = chain.get(i);
            int mTop = readTopMargin(anc);
            if (mTop >= minSb && mTop <= maxSb && trackedTop - mTop >= safeFloor) {
                if (zeroTopMargin(anc)) {
                    ensureZeroTopInsetsGuard(anc);
                    mutated = true;
                    trackedTop -= mTop;
                }
            }
            int pTop = anc.getPaddingTop();
            if (trackedTop >= deadSpaceTrigger && pTop >= minSb && pTop <= maxSb
                    && trackedTop - pTop >= safeFloor) {
                if (zeroTopPadding(anc)) {
                    ensureZeroTopInsetsGuard(anc);
                    mutated = true;
                    trackedTop -= pTop;
                }
            }
        }

        return mutated;
    }

    // =========================================================================
    // Idempotent Padding, Margin, Scrim & Spacer Helpers
    // =========================================================================

    private static boolean setIdempotentSafePad(View target, int desiredPadPx) {
        if (target == null) return false;
        int clamped = Math.max(0, desiredPadPx);
        PadRecord rec = padRecords.get(target);
        if (rec == null) {
            if (clamped == 0) return false;
            ViewGroup.LayoutParams lp = target.getLayoutParams();
            boolean fixedH = (lp != null && lp.height > 0);
            rec = new PadRecord(target.getPaddingTop(), fixedH ? lp.height : 0, fixedH);
            padRecords.put(target, rec);
        }

        boolean changed = false;
        int targetPadTop = rec.basePadTop + clamped;
        if (target.getPaddingTop() != targetPadTop) {
            target.setPadding(
                    target.getPaddingLeft(),
                    targetPadTop,
                    target.getPaddingRight(),
                    target.getPaddingBottom()
            );
            changed = true;
        }
        if (rec.hadFixedHeight) {
            ViewGroup.LayoutParams lp = target.getLayoutParams();
            int targetH = Math.max(1, rec.baseLpHeight + clamped);
            if (lp != null && lp.height != targetH) {
                lp.height = targetH;
                target.setLayoutParams(lp);
                changed = true;
            }
        }
        if (clamped > 0 && target instanceof ViewGroup vg && vg.getClipToPadding()) {
            vg.setClipToPadding(false);
        }
        rec.appliedPx = clamped;
        return changed;
    }

    private static void reconcilePadRecordsForNewStatusBarHeight(int newStatusBarH) {
        for (Map.Entry<View, PadRecord> entry : padRecords.entrySet()) {
            View v = entry.getKey();
            PadRecord rec = entry.getValue();
            if (v != null && rec != null && rec.appliedPx > 0 && rec.appliedPx != newStatusBarH) {
                setIdempotentSafePad(v, newStatusBarH);
            }
        }
    }

    private static boolean convertStatusBarTopMarginToIdempotentPad(View view, int statusBarH) {
        int mTop = readTopMargin(view);
        int minSb = minStatusBarPx(statusBarH);
        int maxSb = maxStatusBarPx(statusBarH);
        if (mTop < minSb || mTop > maxSb) return false;

        boolean changed = zeroTopMargin(view);
        if (view.getPaddingTop() < minSb) {
            if (setIdempotentSafePad(view, Math.min(mTop, statusBarH))) {
                changed = true;
            }
        }
        return changed;
    }

    private static boolean clampSingleViewDoublePad(View view, int statusBarH) {
        int pTop = view.getPaddingTop();
        if (pTop < Math.round(statusBarH * 1.55f) || pTop > statusBarH * 3 + Math.round(dpToPx(32f))) {
            return false;
        }
        PadRecord rec = padRecords.get(view);
        if (rec != null && rec.appliedPx > 0) {
            // YT Music added its own statusBarH on top of our PadRecord -> revert our PadRecord cleanly!
            int targetPad = Math.max(0, pTop - rec.appliedPx);
            if (rec.hadFixedHeight) {
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (lp != null && lp.height > rec.appliedPx) {
                    lp.height = Math.max(1, lp.height - rec.appliedPx);
                    view.setLayoutParams(lp);
                }
            }
            view.setPadding(view.getPaddingLeft(), targetPad, view.getPaddingRight(), view.getPaddingBottom());
            rec.appliedPx = 0;
            return true;
        }
        view.setPadding(view.getPaddingLeft(), statusBarH, view.getPaddingRight(), view.getPaddingBottom());
        return true;
    }

    private static void ensureZeroTopInsetsGuard(View view) {
        if (view == null || isProtectedFromInsetTouch(view)
                || isAboveWatchWhile(view, trackedDecorViewRef.get())) {
            return;
        }
        forceStripTopInsetViews.add(view);
        if (view.getFitsSystemWindows()) {
            view.setFitsSystemWindows(false);
        }
        if (!wrappedInsetViews.contains(view)) {
            wrappedInsetViews.add(view);
            view.setOnApplyWindowInsetsListener(ZeroTopPassThroughListener.INSTANCE);
        }
    }

    private static boolean zeroTopInsetOnView(View view, int statusBarH) {
        int maxTol = maxStatusBarPx(statusBarH);
        boolean changed = false;
        PadRecord rec = padRecords.get(view);
        if (rec != null && rec.appliedPx > 0 && setIdempotentSafePad(view, 0)) {
            changed = true;
        }
        int padTop = view.getPaddingTop();
        if (padTop > 0 && padTop <= maxTol) {
            view.setFitsSystemWindows(false);
            view.setPadding(view.getPaddingLeft(), 0, view.getPaddingRight(), view.getPaddingBottom());
            changed = true;
        }
        int mTop = readTopMargin(view);
        if (mTop > 0 && mTop <= maxTol) {
            if (zeroTopMargin(view)) changed = true;
        }
        return changed;
    }

    /**
     * Pulls a full-width backdrop view up to y = 0 while keeping its bottom edge pinned
     * at its native Y coordinate (extending fixed lp.height by the removed topMargin).
     */
    private static boolean pullBackdropToTop(View view, int statusBarH) {
        int maxTol = maxStatusBarPx(statusBarH);
        boolean changed = false;
        PadRecord padRec = padRecords.get(view);
        if (padRec != null && padRec.appliedPx > 0 && setIdempotentSafePad(view, 0)) {
            changed = true;
        }
        int padTop = view.getPaddingTop();
        if (padTop > 0 && padTop <= maxTol) {
            view.setFitsSystemWindows(false);
            view.setPadding(view.getPaddingLeft(), 0, view.getPaddingRight(), view.getPaddingBottom());
            changed = true;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams mlp) {
            BackdropRecord rec = backdropRecords.get(view);
            if (rec == null && mlp.topMargin > 0 && mlp.topMargin <= maxTol) {
                boolean fixedH = (mlp.height > 0);
                rec = new BackdropRecord(mlp.topMargin, fixedH ? mlp.height : 0, fixedH);
                backdropRecords.put(view, rec);
            }
            if (rec != null) {
                boolean lpChanged = false;
                if (mlp.topMargin != 0) {
                    mlp.topMargin = 0;
                    lpChanged = true;
                }
                if (rec.hadFixedHeight) {
                    int wantedH = rec.origLpHeight + rec.origTopMargin;
                    if (mlp.height != wantedH) {
                        mlp.height = wantedH;
                        lpChanged = true;
                    }
                }
                if (lpChanged) {
                    view.setLayoutParams(mlp);
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static boolean zeroTopPadding(View view) {
        boolean changed = false;
        PadRecord rec = padRecords.get(view);
        if (rec != null && rec.appliedPx > 0 && setIdempotentSafePad(view, 0)) {
            changed = true;
        }
        if (view.getPaddingTop() == 0) return changed;
        view.setFitsSystemWindows(false);
        view.setPadding(view.getPaddingLeft(), 0, view.getPaddingRight(), view.getPaddingBottom());
        return true;
    }

    private static boolean zeroTopMargin(View view) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp && mlp.topMargin != 0) {
            mlp.topMargin = 0;
            view.setLayoutParams(mlp);
            return true;
        }
        return false;
    }

    private static int readTopMargin(View view) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
            return mlp.topMargin;
        }
        return 0;
    }

    private static boolean collapseSpacer(View spacer) {
        if (collapsedSpacers.add(spacer)) {
            collapsedSpacerList.add(new WeakReference<>(spacer));
        }
        if (spacer.getVisibility() != View.GONE) {
            spacer.setVisibility(View.GONE);
            return true;
        }
        return false;
    }

    private static boolean handleStatusBarSpacerOrScrim(View spacer, int statusBarH) {
        ViewParent parent = spacer.getParent();
        if (parent instanceof ViewGroup parentVg && !(parentVg instanceof FrameLayout)) {
            int spacerH = spacer.getHeight();
            boolean isVerticalLinear = (parentVg instanceof LinearLayout ll
                    && ll.getOrientation() == LinearLayout.VERTICAL);
            boolean pushesSibling = isVerticalLinear;
            if (!pushesSibling && spacer.getId() != View.NO_ID) {
                for (int i = 0; i < parentVg.getChildCount(); i++) {
                    View sib = parentVg.getChildAt(i);
                    if (sib == null || sib == spacer || sib.getVisibility() != View.VISIBLE) continue;
                    if (Math.abs(sib.getTop() - spacer.getBottom()) <= 4) {
                        pushesSibling = true;
                        break;
                    }
                }
            }
            if (pushesSibling && spacerH > 0) {
                return collapseSpacer(spacer);
            }
        }
        if (SUPPRESS_SCRIMS.get()) {
            suppressScrimView(spacer, true);
        }
        return false;
    }

    private static void suppressDecorStatusBarOverlays(View decorView) {
        DecorState state = getDecorState(decorView);
        View sysStatusBg = getCachedSysStatusBgView(decorView, state);
        if (sysStatusBg != null) {
            suppressScrimView(sysStatusBg, true);
        }
        if (!(decorView instanceof ViewGroup dvg)) return;
        int statusBarH = resolveLiveStatusBarHeight(decorView);
        int maxGuardH = statusBarH + Math.round(dpToPx(28f));
        View contentView = getCachedContentView(decorView, state);
        for (int i = 0; i < dvg.getChildCount(); i++) {
            View child = dvg.getChildAt(i);
            if (child == null) continue;
            int id = child.getId();
            if (id == android.R.id.navigationBarBackground) continue;
            if (id == android.R.id.statusBarBackground) {
                suppressScrimView(child, true);
                continue;
            }
            if (child == contentView || (contentView != null && isDescendantOf(contentView, child))) {
                continue;
            }
            int h = child.getHeight();
            if (h > 0 && h <= maxGuardH && child.getTop() <= Math.round(dpToPx(8f))) {
                suppressScrimView(child, true);
            }
        }
    }

    private static void suppressScrimView(View v, boolean hideVisibility) {
        if (suppressedTopScrims.add(v)) {
            suppressedScrimList.add(new WeakReference<>(v));
        }
        if (v.getAlpha() != 0f) v.setAlpha(0f);
        if (v.getScaleY() != 0f) v.setScaleY(0f);
        Drawable bg = v.getBackground();
        if (bg != null && (!(bg instanceof ColorDrawable cd) || cd.getColor() != Color.TRANSPARENT)) {
            v.setBackgroundColor(Color.TRANSPARENT);
            v.setBackground(null);
        }
        if (hideVisibility && v.getVisibility() != View.INVISIBLE) {
            v.setVisibility(View.INVISIBLE);
        }
    }

    private static void clearScrollingTopBarBackground(View view) {
        if (clearedScrollingTopBarBgViews.add(view)) {
            clearedTopBarBgList.add(new WeakReference<>(view));
        }
        Drawable bg = view.getBackground();
        if (bg != null && (!(bg instanceof ColorDrawable cd) || cd.getColor() != Color.TRANSPARENT)) {
            view.setBackgroundColor(Color.TRANSPARENT);
        }
        if (view.getForeground() != null) view.setForeground(null);
        if (view.getElevation() > 0f) view.setElevation(0f);
        if (view.getStateListAnimator() != null) view.setStateListAnimator(null);
    }

    private static void enforceVisualScrimsO1(@Nullable Window window) {
        if (window != null) {
            WindowState ws = getWindowState(window);
            if (!ws.statusBarColorTransparent || window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
                ws.statusBarColorTransparent = true;
            }
        }
        if (SUPPRESS_SCRIMS.get() && !suppressedScrimList.isEmpty()) {
            for (int i = suppressedScrimList.size() - 1; i >= 0; i--) {
                View v = suppressedScrimList.get(i).get();
                if (v == null) {
                    suppressedScrimList.remove(i);
                    continue;
                }
                if (!v.isAttachedToWindow()) continue;
                if (v.getAlpha() != 0f) v.setAlpha(0f);
                if (v.getScaleY() != 0f) v.setScaleY(0f);
                Drawable bg = v.getBackground();
                if (bg != null) {
                    if (bg instanceof ColorDrawable cd) {
                        if (cd.getColor() != Color.TRANSPARENT) cd.setColor(Color.TRANSPARENT);
                    } else {
                        v.setBackground(null);
                    }
                }
                if (v.getId() == android.R.id.statusBarBackground && v.getVisibility() != View.INVISIBLE) {
                    v.setVisibility(View.INVISIBLE);
                }
            }
        }
        if (TRANSPARENT_TOP_BAR.get() && !clearedTopBarBgList.isEmpty()) {
            for (int i = clearedTopBarBgList.size() - 1; i >= 0; i--) {
                View v = clearedTopBarBgList.get(i).get();
                if (v == null) {
                    clearedTopBarBgList.remove(i);
                    continue;
                }
                if (!v.isAttachedToWindow()) continue;
                Drawable bg = v.getBackground();
                if (bg != null) {
                    if (bg instanceof ColorDrawable cd) {
                        if (cd.getColor() != Color.TRANSPARENT) cd.setColor(Color.TRANSPARENT);
                    } else {
                        v.setBackgroundColor(Color.TRANSPARENT);
                    }
                }
                if (v.getForeground() != null) v.setForeground(null);
                if (v.getElevation() > 0f) v.setElevation(0f);
            }
        }
        if (!collapsedSpacerList.isEmpty()) {
            for (int i = collapsedSpacerList.size() - 1; i >= 0; i--) {
                View sp = collapsedSpacerList.get(i).get();
                if (sp == null) {
                    collapsedSpacerList.remove(i);
                    continue;
                }
                if (sp.isAttachedToWindow() && sp.getVisibility() != View.GONE) {
                    sp.setVisibility(View.GONE);
                }
            }
        }
    }

    private static void clampClipBoundsTopOnly(View view) {
        Rect clip = view.getClipBounds();
        if (clip != null && clip.top > 0) {
            clip.top = 0;
            view.setClipBounds(clip);
        }
    }

    private static void unclipContainer(View view, boolean preserveViewPagerChildrenClip) {
        clampClipBoundsTopOnly(view);
        if (view instanceof ViewGroup vg && vg.getClipToPadding() && vg.getPaddingTop() > 0) {
            vg.setClipToPadding(false);
        }
    }

    // =========================================================================
    // View Classification & Tree Query Helpers
    // =========================================================================

    @Nullable
    private static View getCachedContentView(View decorView, DecorState state) {
        View cached = state.cachedContentRef.get();
        if (cached != null && cached.isAttachedToWindow()) return cached;
        View found = decorView.findViewById(android.R.id.content);
        if (found != null) state.cachedContentRef = new WeakReference<>(found);
        return found;
    }

    @Nullable
    private static View getCachedSysStatusBgView(View decorView, DecorState state) {
        View cached = state.cachedSysStatusBgRef.get();
        if (cached != null && cached.isAttachedToWindow()) return cached;
        View found = decorView.findViewById(android.R.id.statusBarBackground);
        if (found != null) state.cachedSysStatusBgRef = new WeakReference<>(found);
        return found;
    }

    @Nullable
    private static ViewGroup resolveBrowseContainer(
            View decorView, @Nullable View playerPage, @Nullable View pivotBar, DecorState state
    ) {
        ViewGroup cached = state.cachedBrowseContainerRef.get();
        if (cached != null && cached.isAttachedToWindow()) return cached;
        for (int id : browseContainerIds) {
            View found = decorView.findViewById(id);
            if (found instanceof ViewGroup vg) {
                state.cachedBrowseContainerRef = new WeakReference<>(vg);
                return vg;
            }
        }
        View anchor = (playerPage != null) ? playerPage : pivotBar;
        if (anchor != null) {
            ViewParent p = anchor.getParent();
            int hops = 0;
            while (p instanceof ViewGroup wwl && hops < 6) {
                if (isSubclassOf(wwl.getClass(), "WatchWhileLayout")) {
                    ViewGroup best = null;
                    int bestArea = 0;
                    for (int i = 0; i < wwl.getChildCount(); i++) {
                        View c = wwl.getChildAt(i);
                        if (!(c instanceof ViewGroup vg) || c == playerPage || c == pivotBar) continue;
                        if (c.getClass().getName().startsWith("app.morphe.extension.")) continue;
                        int area = vg.getWidth() * vg.getHeight();
                        if (area > bestArea) {
                            bestArea = area;
                            best = vg;
                        }
                    }
                    if (best != null) {
                        state.cachedBrowseContainerRef = new WeakReference<>(best);
                        return best;
                    }
                    break;
                }
                p = wwl.getParent();
                hops++;
            }
        }
        return null;
    }

    @Nullable
    private static View findTopVisibleChild(ViewGroup vg) {
        for (int i = vg.getChildCount() - 1; i >= 0; i--) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE) return c;
        }
        return null;
    }

    @Nullable
    private static EditText findVisibleTopSearchEditText(
            View view, @Nullable View playerPage, int screenW, int decorTop, int statusBarH, int depth
    ) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() != View.VISIBLE) return null;
        if (view == playerPage) return null;
        Class<?> cls = view.getClass();
        if (cls.getName().startsWith("app.morphe.extension.")) return null;
        if (isSubclassOf(cls, "RecyclerView")) return null;

        if (view instanceof EditText et) {
            if (et.isShown() && et.isLaidOut() && et.getHeight() > 0 && et.getWidth() >= screenW * 0.25f) {
                et.getLocationOnScreen(tmpLoc2);
                int top = tmpLoc2[1] - decorTop;
                if (top >= -Math.round(dpToPx(8f))
                        && top <= statusBarH * 4 + Math.round(dpToPx(96f))
                        && isSearchInputBar(et)) {
                    return et;
                }
            }
            return null;
        }

        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                EditText found = findVisibleTopSearchEditText(
                        vg.getChildAt(i), playerPage, screenW, decorTop, statusBarH, depth + 1
                );
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean isSearchInputBar(EditText et) {
        String name = getEntryNameLower(et);
        if (name.contains("search") || name.contains("query")) return true;
        CharSequence hint = et.getHint();
        if (hint != null && hint.toString().toLowerCase(Locale.US).contains("search")) return true;
        ViewParent p = et.getParent();
        int hops = 0;
        while (p instanceof View pv && hops < 8) {
            String pName = getEntryNameLower(pv);
            if (pName.contains("search") || pName.contains("query")) return true;
            Class<?> cls = pv.getClass();
            if (isSubclassOf(cls, "Toolbar") || isSubclassOf(cls, "AppBarLayout")
                    || isSubclassOf(cls, "ActionBarContainer")) {
                return true;
            }
            p = pv.getParent();
            hops++;
        }
        return false;
    }

    @Nullable
    private static View findSearchHeaderContainer(EditText searchEdit, View decorView, int screenW, int statusBarH) {
        View best = null;
        ViewParent p = searchEdit.getParent();
        int hops = 0;
        while (p instanceof View pv && pv != decorView && pv.getId() != android.R.id.content
                && !isSubclassOf(pv.getClass(), "WatchWhileLayout") && hops < 10) {
            Class<?> cls = pv.getClass();
            if (isSubclassOf(cls, "Toolbar") || isSubclassOf(cls, "ActionBarContainer")) {
                return pv;
            }
            if (pv.getWidth() >= screenW * 0.80f
                    && pv.getHeight() > 0 && pv.getHeight() <= statusBarH + Math.round(dpToPx(110f))) {
                best = pv;
            }
            p = pv.getParent();
            hops++;
        }
        return best;
    }

    private static boolean isTopBarLikeView(View v) {
        if (!(v instanceof ViewGroup)) return false;
        Class<?> cls = v.getClass();
        if (isSubclassOf(cls, "Toolbar") || isSubclassOf(cls, "ActionBarContainer")) {
            return true;
        }
        String name = getEntryNameLower(v);
        if (name.isEmpty() || name.equals("action_bar_root") || name.endsWith("_root")
                || name.contains("divider") || name.contains("menu_item")
                || name.contains("button") || name.contains("icon") || name.contains("logo")
                || name.contains("back_navigation")) {
            return false;
        }
        return name.contains("toolbar")
                || name.contains("action_bar")
                || name.contains("actionbar")
                || name.contains("search_bar")
                || name.contains("search_header")
                || name.contains("header_bar")
                || name.contains("top_bar");
    }

    private static boolean isBackdropLikeView(
            View v, String resName, int screenW, int statusBarH, boolean requireLaidOutSize
    ) {
        if (v == null || v instanceof TextView || v instanceof EditText || v instanceof Button) return false;
        Class<?> cls = v.getClass();
        if (isSubclassOf(cls, "AppBarLayout") || isCollapsingToolbar(v)
                || isTopBarLikeView(v) || isVerticalScrollableView(v)) {
            return false;
        }
        boolean namedBackdrop = !resName.isEmpty() && (resName.contains("background_image")
                || resName.contains("background_elements")
                || resName.contains("background_overlay")
                || resName.contains("background_scrim")
                || resName.contains("header_background")
                || resName.contains("backdrop")
                || resName.contains("blurred_background")
                || resName.contains("header_gradient")
                || resName.contains("art_background"));
        if (requireLaidOutSize) {
            int w = v.getWidth();
            int h = v.getHeight();
            if (w <= 0 || h <= 0) return false;
            if (screenW > 0 && w < Math.round(screenW * 0.80f)) return false;
            if (namedBackdrop && h >= statusBarH) return true;
            return (v instanceof ImageView) && h >= statusBarH * 2;
        }
        return namedBackdrop;
    }

    private static boolean hasBackdropDescendant(ViewGroup root, int depth) {
        if (root == null || depth > 5) return false;
        for (int i = 0; i < root.getChildCount(); i++) {
            View ch = root.getChildAt(i);
            if (ch == null || ch.getVisibility() == View.GONE) continue;
            if (isSubclassOf(ch.getClass(), "WatchWhileLayout") || isPlayerOrPivotView(ch)) continue;
            String name = getEntryNameLower(ch);
            if (isBackdropLikeView(ch, name, 0, 0, false)) return true;
            if (ch instanceof ViewGroup vg && !isVerticalScrollableView(vg)
                    && hasBackdropDescendant(vg, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasDirectCollapsingToolbarChild(ViewGroup appBar) {
        for (int i = 0; i < appBar.getChildCount(); i++) {
            View c = appBar.getChildAt(i);
            if (c != null && isCollapsingToolbar(c)) return true;
        }
        return false;
    }

    private static boolean isCollapsingToolbar(View v) {
        return isSubclassOf(v.getClass(), "CollapsingToolbarLayout");
    }

    private static boolean isInsideAppBar(View v) {
        ViewParent p = v.getParent();
        int hops = 0;
        while (p instanceof ViewGroup vg && hops < 6) {
            if (isSubclassOf(vg.getClass(), "AppBarLayout")) return true;
            p = vg.getParent();
            hops++;
        }
        return false;
    }

    @Nullable
    private static View findToolbarInsideCollapsing(ViewGroup collapsing, int depth) {
        if (collapsing == null || depth > 4) return null;
        for (int i = collapsing.getChildCount() - 1; i >= 0; i--) {
            View c = collapsing.getChildAt(i);
            if (c == null || c.getVisibility() != View.VISIBLE) continue;
            if (isTopBarLikeView(c)) return c;
            if (c instanceof ViewGroup vg && !isVerticalScrollableView(vg)) {
                View found = findToolbarInsideCollapsing(vg, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Nullable
    private static View findFirstVisibleNonSpacerChild(ViewGroup vg, int statusBarH) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE && !isPureStatusBarSpacerInAppBar(c, statusBarH)) {
                return c;
            }
        }
        return null;
    }

    private static boolean isPureStatusBarSpacerInAppBar(View child, int statusBarH) {
        String resName = getEntryNameLower(child);
        if (resName.contains("status_bar") || resName.contains("statusbar")) return true;
        boolean leafOrEmpty = !(child instanceof ViewGroup) || ((ViewGroup) child).getChildCount() == 0;
        return leafOrEmpty
                && isNonContentLeaf(child)
                && child.getHeight() > 0
                && child.getHeight() <= statusBarH + Math.round(dpToPx(16f));
    }

    private static boolean isNonContentLeaf(View view) {
        return !(view instanceof TextView)
                && !(view instanceof ImageView)
                && !(view instanceof EditText)
                && !(view instanceof Button)
                && !(view instanceof ProgressBar)
                && !(view instanceof SurfaceView)
                && !(view instanceof TextureView);
    }

    private static boolean hasVisibleContentChild(ViewGroup vg, int depth) {
        if (depth > 4) return true;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c == null || c.getVisibility() != View.VISIBLE) continue;
            if (suppressedTopScrims.contains(c)) continue;
            String name = getEntryNameLower(c);
            if (name.contains("status_bar") || name.contains("statusbar")) continue;
            if (c instanceof ViewGroup childVg) {
                if (hasVisibleContentChild(childVg, depth + 1)) return true;
            } else if (c.getWidth() > 0 && c.getHeight() > 0) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static View findToolbarContentLeaf(View view, int screenW, int statusBarH, int depth) {
        if (view == null || depth > 5 || view.getVisibility() != View.VISIBLE) return null;
        if (suppressedTopScrims.contains(view) || view.getAlpha() <= 0.05f) return null;
        if (view instanceof ImageView) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w <= 0 || h <= 0) return null;
            // Skip full-bleed header/playlist backdrop ImageViews so they never spoof Toolbar contentTop
            if (screenW > 0 && w >= Math.round(screenW * 0.75f) && h >= statusBarH + Math.round(dpToPx(80f))) {
                return null;
            }
            return view;
        }
        if (view instanceof TextView tv) {
            if (view.getWidth() <= 0 || view.getHeight() <= 0) return null;
            CharSequence txt = tv.getText();
            if ((txt == null || txt.length() == 0) && !(view instanceof EditText) && !(view instanceof Button)) {
                return null;
            }
            return view;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findToolbarContentLeaf(vg.getChildAt(i), screenW, statusBarH, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Nullable
    private static View findTopBarDescendant(ViewGroup root, @Nullable View playerPage, int depth) {
        if (root == null || depth > 8) return null;
        for (int i = 0; i < root.getChildCount(); i++) {
            View ch = root.getChildAt(i);
            if (ch == null || ch == playerPage || isPlayerOrPivotView(ch)
                    || ch.getVisibility() != View.VISIBLE) continue;
            Class<?> cls = ch.getClass();
            if (isSubclassOf(cls, "WatchWhileLayout")) continue;
            if (isSubclassOf(cls, "AppBarLayout") || isCollapsingToolbar(ch) || isTopBarLikeView(ch)) {
                return ch;
            }
            if (ch instanceof ViewGroup vg && !isVerticalScrollableView(vg) && !isSubclassOf(cls, "ViewPager")) {
                View found = findTopBarDescendant(vg, playerPage, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean hasFullHeightScrollerDescendant(
            ViewGroup parent, @Nullable View playerPage, int screenH, int depth
    ) {
        if (parent == null || depth > 8) return false;
        int minH = Math.round(screenH * 0.45f);
        for (int i = 0; i < parent.getChildCount(); i++) {
            View ch = parent.getChildAt(i);
            if (!(ch instanceof ViewGroup vg) || ch == playerPage || isPlayerOrPivotView(ch)
                    || ch.getVisibility() != View.VISIBLE) continue;
            if (isSubclassOf(ch.getClass(), "WatchWhileLayout")) continue;
            if (ch.getHeight() >= minH && isVerticalScrollableView(vg)) {
                return true;
            }
            if (!isVerticalScrollableView(vg) && hasFullHeightScrollerDescendant(vg, playerPage, screenH, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isProtectedTopSurface(View view, String resName, int parentW) {
        if (!isNonContentLeaf(view)) return true;
        boolean isOuterChipBar = resName.contains("chip_bar") || resName.contains("chip_cloud");
        if (!isOuterChipBar) {
            if (resName.contains("search_box")
                    || resName.contains("search_plate")
                    || resName.contains("search_edit")
                    || resName.contains("search_bar_card")
                    || resName.contains("chip")
                    || resName.contains("pill")
                    || resName.contains("card")
                    || resName.contains("button")
                    || resName.contains("fab")
                    || resName.contains("badge")
                    || resName.contains("snackbar")
                    || resName.contains("toast")
                    || resName.contains("background_image")
                    || resName.contains("background_overlay")
                    || resName.contains("background_scrim")
                    || resName.contains("backdrop")
                    || resName.contains("header_background")
                    || resName.contains("header_gradient")
                    || resName.contains("art_background")) {
                return true;
            }
        }
        if (view instanceof ViewGroup vg && parentW > 0 && view.getWidth() < Math.round(parentW * 0.96f)
                && containsEditTextShallow(vg, 0)) {
            return true;
        }
        return false;
    }

    private static boolean containsEditTextShallow(ViewGroup vg, int depth) {
        if (depth > 2) return false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c instanceof EditText) return true;
            if (c instanceof ViewGroup childVg && containsEditTextShallow(childVg, depth + 1)) return true;
        }
        return false;
    }

    private static boolean containsVisibleSearchEditTextShallow(ViewGroup vg, int depth) {
        if (depth > 5) return false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c == null || c.getVisibility() != View.VISIBLE) continue;
            if (c instanceof EditText et && et.isShown() && isSearchInputBar(et)) return true;
            if (c instanceof ViewGroup childVg && !isVerticalScrollableView(childVg)
                    && containsVisibleSearchEditTextShallow(childVg, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFullBleedFeed(View view, String resName) {
        if (resName.contains("sample") || resName.contains("reel") || resName.contains("shorts")) {
            return true;
        }
        String clsName = view.getClass().getName().toLowerCase(Locale.US);
        return clsName.contains("sample") || clsName.contains("reel") || clsName.contains("shorts");
    }

    private static boolean hasActiveVerticalTranslation(View view, View decorView) {
        View cur = view;
        int hops = 0;
        while (cur != null && cur != decorView && hops < 16) {
            if (Math.abs(cur.getTranslationY()) > 1f) return true;
            ViewParent p = cur.getParent();
            cur = (p instanceof View pv) ? pv : null;
            hops++;
        }
        return false;
    }

    // =========================================================================
    // Canvas Scrim Clearing & Reflection Caches
    // =========================================================================

    private static void clearCanvasStatusBarScrims(View view, boolean isAppBar, boolean isScrimInsets) {
        Class<?> cls = view.getClass();
        if (clearedScrimMethodsViews.add(view)) {
            ScrimMethodCache methods = getScrimMethods(cls);
            if (methods != null) {
                try {
                    if (methods.setStatusBarBackground != null) {
                        methods.setStatusBarBackground.invoke(view, new Object[]{null});
                    } else if (methods.setStatusBarBackgroundColor != null) {
                        methods.setStatusBarBackgroundColor.invoke(view, Color.TRANSPARENT);
                    }
                    if (methods.setStatusBarForeground != null) {
                        methods.setStatusBarForeground.invoke(view, new Object[]{null});
                    } else if (methods.setStatusBarForegroundColor != null) {
                        methods.setStatusBarForegroundColor.invoke(view, Color.TRANSPARENT);
                    }
                    if (methods.setStatusBarScrim != null) {
                        methods.setStatusBarScrim.invoke(view, new Object[]{null});
                    } else if (methods.setStatusBarScrimColor != null) {
                        methods.setStatusBarScrimColor.invoke(view, Color.TRANSPARENT);
                    }
                    if (isScrimInsets) {
                        if (methods.setDrawTopInsetForeground != null) {
                            methods.setDrawTopInsetForeground.invoke(view, Boolean.FALSE);
                        }
                        if (methods.setInsetForeground != null) {
                            methods.setInsetForeground.invoke(view, new Object[]{null});
                        }
                    }
                    if (isAppBar) {
                        if (methods.setLiftOnScroll != null) methods.setLiftOnScroll.invoke(view, Boolean.FALSE);
                        if (methods.setLifted != null) methods.setLifted.invoke(view, Boolean.FALSE);
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "clearCanvasStatusBarScrims failure", ex);
                }
            }
        }

        if (isSubclassOf(cls, "CoordinatorLayout")) {
            nullDeclaredDrawableFields(view, "CoordinatorLayout");
        } else if (isSubclassOf(cls, "DrawerLayout")) {
            nullDeclaredDrawableFields(view, "DrawerLayout");
        } else if (isScrimInsets) {
            nullDeclaredDrawableFields(view, "ScrimInsetsFrameLayout");
        } else if (isAppBar) {
            nullDeclaredDrawableFields(view, "AppBarLayout");
        }
    }

    private static void nullDeclaredDrawableFields(View view, String classNeedle) {
        try {
            for (Class<?> c = view.getClass(); c != null && c != ViewGroup.class && c != View.class; c = c.getSuperclass()) {
                String clsName = c.getName();
                boolean isMaterialOrAndroidX = clsName.startsWith("com.google.android.material.")
                        || clsName.startsWith("androidx.");
                if (isMaterialOrAndroidX && clsName.contains(classNeedle)) {
                    Field[] fields = declaredDrawableFieldsCache.get(c);
                    if (fields == null) {
                        List<Field> list = new ArrayList<>(4);
                        for (Field f : c.getDeclaredFields()) {
                            if (!Modifier.isStatic(f.getModifiers()) && f.getType() == Drawable.class) {
                                f.setAccessible(true);
                                list.add(f);
                            }
                        }
                        fields = list.isEmpty() ? NO_FIELDS : list.toArray(new Field[0]);
                        declaredDrawableFieldsCache.put(c, fields);
                    }
                    for (Field f : fields) {
                        if (f.get(view) != null) {
                            f.set(view, null);
                            view.invalidate();
                        }
                    }
                    break;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "nullDeclaredDrawableFields failure", ex);
        }
    }

    private static boolean isVerticalScrollableView(View view) {
        if (view instanceof ScrollView || view instanceof ListView) return true;
        Class<?> cls = view.getClass();
        if (isSubclassOf(cls, "RecyclerView") || isSubclassOf(cls, "NestedScrollView")) return true;
        if (view instanceof ViewGroup && !isSubclassOf(cls, "ViewPager")) {
            return view.canScrollVertically(1) || view.canScrollVertically(-1);
        }
        return false;
    }

    private static boolean isSubclassOf(Class<?> cls, String needle) {
        Map<String, Boolean> map = classHierarchyCache.get(cls);
        if (map != null) {
            Boolean cached = map.get(needle);
            if (cached != null) return cached;
        }
        boolean found = false;
        for (Class<?> t = cls; t != null && t != Object.class; t = t.getSuperclass()) {
            if (t.getName().contains(needle)) {
                found = true;
                break;
            }
        }
        if (map == null) {
            map = new HashMap<>(8);
            classHierarchyCache.put(cls, map);
        }
        map.put(needle, found);
        return found;
    }

    @Nullable
    private static ScrimMethodCache getScrimMethods(Class<?> cls) {
        ScrimMethodCache cached = scrimMethodCache.get(cls);
        if (cached != null) {
            return (cached == NO_SCRIM_METHODS) ? null : cached;
        }
        Method m1 = findPublicMethod(cls, "setStatusBarBackground", Drawable.class);
        Method m2 = findPublicMethod(cls, "setStatusBarBackgroundColor", int.class);
        Method m3 = findPublicMethod(cls, "setStatusBarForeground", Drawable.class);
        Method m4 = findPublicMethod(cls, "setStatusBarForegroundColor", int.class);
        Method m5 = findPublicMethod(cls, "setStatusBarScrim", Drawable.class);
        Method m6 = findPublicMethod(cls, "setStatusBarScrimColor", int.class);
        Method m7 = findPublicMethod(cls, "setDrawTopInsetForeground", boolean.class);
        Method m8 = findPublicMethod(cls, "setInsetForeground", Drawable.class);
        Method m9 = findPublicMethod(cls, "setLiftOnScroll", boolean.class);
        Method m10 = findPublicMethod(cls, "setLifted", boolean.class);

        ScrimMethodCache resolved = (m1 != null || m2 != null || m3 != null || m4 != null
                || m5 != null || m6 != null || m7 != null || m8 != null || m9 != null || m10 != null)
                ? new ScrimMethodCache(m1, m2, m3, m4, m5, m6, m7, m8, m9, m10)
                : NO_SCRIM_METHODS;
        scrimMethodCache.put(cls, resolved);
        return (resolved == NO_SCRIM_METHODS) ? null : resolved;
    }

    @Nullable
    private static Method findPublicMethod(Class<?> cls, String name, Class<?>... paramTypes) {
        try {
            return cls.getMethod(name, paramTypes);
        } catch (NoSuchMethodException ex) {
            Logger.printDebug(() -> "Optional scrim method not present: " + cls.getName() + "#" + name);
            return null;
        } catch (Exception ex) {
            Logger.printException(() -> "findPublicMethod failure: " + cls.getName() + "#" + name, ex);
            return null;
        }
    }

    private static final class ScrimMethodCache {
        final Method setStatusBarBackground;
        final Method setStatusBarBackgroundColor;
        final Method setStatusBarForeground;
        final Method setStatusBarForegroundColor;
        final Method setStatusBarScrim;
        final Method setStatusBarScrimColor;
        final Method setDrawTopInsetForeground;
        final Method setInsetForeground;
        final Method setLiftOnScroll;
        final Method setLifted;

        ScrimMethodCache(
                Method setStatusBarBackground,
                Method setStatusBarBackgroundColor,
                Method setStatusBarForeground,
                Method setStatusBarForegroundColor,
                Method setStatusBarScrim,
                Method setStatusBarScrimColor,
                Method setDrawTopInsetForeground,
                Method setInsetForeground,
                Method setLiftOnScroll,
                Method setLifted
        ) {
            this.setStatusBarBackground = setStatusBarBackground;
            this.setStatusBarBackgroundColor = setStatusBarBackgroundColor;
            this.setStatusBarForeground = setStatusBarForeground;
            this.setStatusBarForegroundColor = setStatusBarForegroundColor;
            this.setStatusBarScrim = setStatusBarScrim;
            this.setStatusBarScrimColor = setStatusBarScrimColor;
            this.setDrawTopInsetForeground = setDrawTopInsetForeground;
            this.setInsetForeground = setInsetForeground;
            this.setLiftOnScroll = setLiftOnScroll;
            this.setLifted = setLifted;
        }
    }

    // =========================================================================
    // Utility Helpers
    // =========================================================================

    private static int minStatusBarPx(int statusBarH) {
        return Math.max(8, statusBarH - Math.round(dpToPx(10f)));
    }

    private static int maxStatusBarPx(int statusBarH) {
        return statusBarH + Math.round(dpToPx(24f));
    }

    private static boolean isDescendantOf(View child, View potentialAncestor) {
        ViewParent p = child.getParent();
        while (p instanceof View pv) {
            if (pv == potentialAncestor) return true;
            p = pv.getParent();
        }
        return false;
    }

    private static int resolveLiveStatusBarHeight(View decorView) {
        WindowInsets insets = decorView.getRootWindowInsets();
        if (insets != null) {
            int top = extractTopSystemInset(insets);
            if (top > 0) return top;
        }
        try {
            Resources res = decorView.getResources();
            int resId = res.getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) return res.getDimensionPixelSize(resId);
        } catch (Exception ex) {
            Logger.printException(() -> "resolveLiveStatusBarHeight failure", ex);
        }
        return Math.round(dpToPx(24f));
    }

    private static String getEntryNameLower(View view) {
        int id = view.getId();
        // Generated View.generateViewId() IDs (1..0x00ffffff) are never valid Android resource IDs
        if (id == View.NO_ID || (id & 0xff000000) == 0) return "";
        String cached = entryNameByIdCache.get(id);
        if (cached != null) return cached;
        String resolved = "";
        try {
            resolved = view.getResources().getResourceEntryName(id).toLowerCase(Locale.US);
        } catch (Resources.NotFoundException ex) {
            Logger.printDebug(() -> "No resource entry name for view id: " + id);
        } catch (Exception ex) {
            Logger.printException(() -> "getEntryNameLower failure", ex);
        }
        if (entryNameByIdCache.size() < MAX_ENTRY_NAME_CACHE) {
            entryNameByIdCache.put(id, resolved);
        }
        return resolved;
    }

    @Nullable
    private static Activity resolveActivity(@Nullable Context context) {
        while (context instanceof ContextWrapper cw) {
            if (cw instanceof Activity act) return act;
            context = cw.getBaseContext();
        }
        return null;
    }

    private static float dpToPx(float dp) {
        float d = appDensity;
        if (d > 0f) return dp * d;
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, Resources.getSystem().getDisplayMetrics());
    }
}
