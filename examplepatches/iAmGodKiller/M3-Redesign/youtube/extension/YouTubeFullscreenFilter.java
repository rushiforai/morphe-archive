package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import app.morphe.extension.shared.Logger;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

/**
 * Independent YouTube add-on coordinator engineered for zero scroll overhead:
 * 1. Remove top black bar (event-driven edge-to-edge + inset stripping + status-bar collapse).
 * 2. Scroll away toolbar (delegated to {@link YouTubeScrollToolbarHelper}).
 * 3. Swap profile photo with Library icon (delegated to {@link YouTubeLibraryIconHelper}).
 * 4. Glass navigation bar blur (delegated to {@link YouTubeGlassBlurHelper}).
 * 5. Transparent status bar (delegated to {@link YouTubeTransparentStatusBarHelper}).
 */
@SuppressWarnings("unused")
public final class YouTubeFullscreenFilter {

    static final String PREFS_NAME = "morphe_yt_addon_prefs";
    static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final int MAX_COLD_START_RETRIES = 4;

    private static final String[] WATCH_CONTAINER_NAMES = {
            "next_gen_watch_container",
            "next_gen_watch_layout",
            "watch_while_layout",
            "watch_while_root",
            "pane_fragment_container"
    };

    private static final String[] STATUS_BAR_SPACER_NAMES = {
            "status_bar_background",
            "status_bar_scrim",
            "status_bar_view",
            "status_bar_placeholder",
            "status_bar_spacer",
            "status_bar_tint",
            "status_bar_overlay",
            "toolbar_status_bar_background",
            "header_status_bar_background",
            "top_status_bar_scrim",
            "system_bar_background"
    };

    private static final String[] APP_BAR_NAMES = {
            "appbar_layout",
            "app_bar_layout",
            "action_bar_app_bar_layout",
            "toolbar_app_bar",
            "toolbar_appbar"
    };

    private static final String[] NAV_BAR_NAMES = {
            "pivot_bar",
            "navigation_rail",
            "bottom_bar_container"
    };

    private static final String[] YOU_TAB_AVATAR_CONTAINER_NAMES = {
            "thumbnail_layout",
            "avatar_layout",
            "account_avatar_container"
    };

    private static final WeakHashMap<Activity, ActivityState> STATES = new WeakHashMap<>();
    static final Field NO_FIELD;

    static {
        Field fSentinel = null;
        try {
            fSentinel = YouTubeFullscreenFilter.class.getDeclaredField("PREFS_NAME");
        } catch (NoSuchFieldException e) {
            Logger.printDebug(() -> "NO_FIELD sentinel lookup failed: " + e.getMessage());
        }
        NO_FIELD = fSentinel;
    }

    static volatile boolean removeTopBlackBarEnabled = false;
    static volatile boolean homeScrollToolbarEnabled = false;
    static volatile boolean swapProfileWithLibraryEnabled = false;
    static volatile boolean glassBlurEnabled = false;
    static volatile boolean transparentStatusBarEnabled = false;
    private static volatile boolean lifecycleRegistered = false;
    static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    static volatile float appDensity = 2.0f;

    // Process-wide cached resource IDs (resolved once, never during scroll).
    private static volatile boolean idsResolved = false;
    private static int[] watchContainerIds = new int[0];
    static int[] statusBarSpacerIds = new int[0];
    static int[] appBarIds = new int[0];
    static int[] navBarIds = new int[0];
    static int[] youTabAvatarContainerIds = new int[0];
    static int paneFragmentContainerId = 0;
    static int tabLabelTextId = 0;
    static int cachedStatusBarHeightPx = -1;

    static final class ActivityState {
        boolean decorListenersInstalled = false;
        boolean sysStatusBgSearched = false;
        boolean activityResumed = false;
        boolean tsbLayoutDirty = true;
        boolean trackedAppBarHeroMode = false;
        boolean trackedAppBarColoredMode = false;
        boolean shortsActive = false;
        int tsbConsecutivePreDrawSkips = 0;
        int coldStartRetries = 0;

        WeakReference<View> cachedSysStatusBgRef = new WeakReference<>(null);
        WeakReference<View> cachedWatchContainerRef = new WeakReference<>(null);
        WeakReference<ViewGroup> cachedNavBarRef = new WeakReference<>(null);
        WeakReference<View> cachedPaneContainerRef = new WeakReference<>(null);
        WeakReference<View> watchedSysStatusBgRef = new WeakReference<>(null);
        WeakReference<View> lastWatchedPaneTopChildRef = new WeakReference<>(null);
        WeakReference<ViewGroup> trackedAppBarRef = new WeakReference<>(null);
        WeakReference<View> trackedAppBarFirstChildRef = new WeakReference<>(null);
        int lastWatchedPaneChildCount = -1;
        int lastWatchedPaneTopVis = -1;

        final WeakHashMap<ViewGroup, YouTubeScrollToolbarHelper.AppBarHook> hookedAppBars = new WeakHashMap<>();
        final WeakHashMap<View, Integer> originalScrollFlags = new WeakHashMap<>();
        final WeakHashMap<View, Boolean> transferredStatusBarPaddingAppBars = new WeakHashMap<>();
        final WeakHashMap<View, View.OnAttachStateChangeListener> watchedPaneChildren = new WeakHashMap<>();

        View.OnLayoutChangeListener decorResizeListener;
        ViewTreeObserver.OnWindowFocusChangeListener focusChangeListener;
        ViewTreeObserver.OnPreDrawListener tsbPreDrawListener;
        ViewTreeObserver.OnGlobalLayoutListener tsbGlobalLayoutListener;
        View.OnLayoutChangeListener paneLayoutChangeListener;
        View.OnLayoutChangeListener statusBarBgLayoutListener;
        Runnable tsbDeferredSyncRunnable;
        Runnable panePrimarySync;
        Runnable paneSecondarySync;
        Runnable coldStartRetryRunnable;
        Runnable[] tabSyncRunnables;
    }

    private YouTubeFullscreenFilter() {
    }

    // -------------------------------------------------------------------------
    // Patch entry points
    // -------------------------------------------------------------------------

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Remove top black bar".
     * Never touches getWindow()/getDecorView() synchronously before super.onCreate().
     */
    public static void onMainActivityCreated(Activity activity) {
        removeTopBlackBarEnabled = true;
        initActivityHook(activity);
        Logger.printDebug(() -> "RemoveTopBlackBar enabled=" + YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get());
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Scroll away home toolbar".
     */
    public static void onHomeScrollToolbarEnabled(Activity activity) {
        homeScrollToolbarEnabled = true;
        initActivityHook(activity);
        Logger.printDebug(() -> "ScrollAwayHomeToolbar enabled=" + YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get());
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Swap profile photo with Library icon".
     */
    public static void onSwapProfileWithLibraryEnabled(Activity activity) {
        swapProfileWithLibraryEnabled = true;
        initActivityHook(activity);
        Logger.printDebug(() -> "SwapProfileWithLibrary enabled=" + YouTubeAddonSettings.LIBRARY_ICON_ENABLED.get());
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Glass navigation bar blur".
     */
    public static void onGlassBlurEnabled(Activity activity) {
        glassBlurEnabled = true;
        initActivityHook(activity);
        if (activity != null) {
            YouTubeGlassBlurHelper.ensureGlassBlurPrefLoaded(activity);
        }
        Logger.printDebug(() -> "GlassBlur enabled=" + YouTubeAddonSettings.GLASS_BLUR_ENABLED.get());
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Transparent status bar (YouTube)".
     * Keeps the status bar visible while stripping all gray/translucent scrims behind it.
     */
    public static void onTransparentStatusBarEnabled(Activity activity) {
        transparentStatusBarEnabled = true;
        initActivityHook(activity);
        Logger.printDebug(() -> "YouTubeTransparentStatusBar enabled=" + YouTubeAddonSettings.TSB_ENABLED.get());
    }

    /**
     * Overrides YouTube's scrolling status-bar color feature flag (45830993) so YouTube does not
     * paint a semi-transparent gray/dark tint behind the status bar while scrolling.
     */
    public static boolean disableStatusBarScrollColor(boolean original) {
        return (transparentStatusBarEnabled
                && YouTubeAddonSettings.TSB_ENABLED.get()
                && !YouTubeTransparentStatusBarHelper.isShortsModeActive())
                ? false
                : original;
    }

    /**
     * Hooked right after YouTube shows/colors its dedicated status bar background view.
     */
    public static void makeStatusBarBackgroundTransparent(View view) {
        YouTubeTransparentStatusBarHelper.makeStatusBarBackgroundTransparent(view);
    }

    private static boolean isFullscreenBlackBarActive(Activity activity) {
        if (!removeTopBlackBarEnabled || !YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
            return false;
        }
        if (activity != null) {
            if (isFloatingOrSplitMode(activity)) {
                return false;
            }
            if (YouTubeAddonSettings.FULLSCREEN_PORTRAIT_ONLY.get()) {
                Resources res = activity.getResources();
                if (res != null
                        && res.getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Applies or restores "Remove top black bar" immediately when changed in Morphe settings.
     */
    static void refreshFromSettings() {
        MAIN_HANDLER.post(() -> {
            Activity act = currentActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) {
                return;
            }
            ActivityState state = getState(act);
            if (isFullscreenBlackBarActive(act)) {
                configureWindow(act);
                installInsetStrippers(act, state);
                cleanRootTopInsets(act, state);
            } else {
                restoreFullscreenWindowState(act, state);
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static void restoreFullscreenWindowState(Activity activity, ActivityState state) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.show(WindowInsets.Type.statusBars());
                }
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    int cleared = flags
                            & ~View.SYSTEM_UI_FLAG_FULLSCREEN
                            & ~View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                    if (cleared != flags) {
                        decor.setSystemUiVisibility(cleared);
                    }
                }
            }
            View decor = window.getDecorView();
            View content = window.findViewById(android.R.id.content);
            if (decor != null) {
                decor.setOnApplyWindowInsetsListener(null);
            }
            if (content != null) {
                content.setOnApplyWindowInsetsListener(null);
            }
            View sysStatusBg = state.cachedSysStatusBgRef.get();
            if (sysStatusBg != null && !(transparentStatusBarEnabled && YouTubeAddonSettings.TSB_ENABLED.get())) {
                sysStatusBg.setVisibility(View.VISIBLE);
                sysStatusBg.setAlpha(1f);
            }
            if (decor != null) {
                decor.requestApplyInsets();
            }
            if (transparentStatusBarEnabled && YouTubeAddonSettings.TSB_ENABLED.get()) {
                YouTubeTransparentStatusBarHelper.refreshFromSettings();
            }
        } catch (RuntimeException e) {
            Logger.printException(() -> "Failed restoring native fullscreen status bar state", e);
        }
    }

    private static void initActivityHook(Activity activity) {
        if (activity == null) {
            return;
        }
        currentActivityRef = new WeakReference<>(activity);
        try {
            Resources res = activity.getResources();
            if (res != null) {
                appDensity = res.getDisplayMetrics().density;
                resolveResourceIdsOnce(res, activity.getPackageName());
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed initializing activity resources: " + e.getMessage());
        }
        registerLifecycleOnce(activity);
    }

    // -------------------------------------------------------------------------
    // Glass navigation bar blur public APIs (delegated to YouTubeGlassBlurHelper)
    // -------------------------------------------------------------------------

    public static int getGlassBlurDp(Context context) {
        return YouTubeGlassBlurHelper.getGlassBlurDp(context);
    }

    public static boolean isHideGlassShadow(Context context) {
        return YouTubeGlassBlurHelper.isHideGlassShadow(context);
    }

    public static int getDetectedDefaultBlurDp(Context context) {
        return YouTubeGlassBlurHelper.getDetectedDefaultBlurDp(context);
    }

    public static void setGlassBlurDp(Context context, int blurDp) {
        YouTubeGlassBlurHelper.setGlassBlurDp(context, blurDp);
    }

    public static void setGlassAppearance(Context context, int blurDp, boolean hideShadow) {
        YouTubeGlassBlurHelper.setGlassAppearance(context, blurDp, hideShadow);
    }

    public static RenderEffect createGlassBlurEffect(float origX, float origY, Shader.TileMode tileMode) {
        return YouTubeGlassBlurHelper.createGlassBlurEffect(origX, origY, tileMode);
    }

    public static void onFrostedGlassDraw(Object drawable) {
        YouTubeGlassBlurHelper.onFrostedGlassDraw(drawable);
    }

    // -------------------------------------------------------------------------
    // PivotBar hooks (delegated to YouTubeLibraryIconHelper)
    // -------------------------------------------------------------------------

    public static void onNavigationEnumLoaded(Enum<?> ytNavigationEnum) {
        YouTubeLibraryIconHelper.onNavigationEnumLoaded(ytNavigationEnum);
    }

    public static void onImageResourceTabLoaded(final View tabView) {
        YouTubeLibraryIconHelper.onImageResourceTabLoaded(tabView);
    }

    public static void onNavigationTabLoaded(final View tabView) {
        YouTubeLibraryIconHelper.onNavigationTabLoaded(tabView);
    }

    public static void onPivotTabSelected(View tabView, boolean isSelected) {
        YouTubeLibraryIconHelper.onPivotTabSelected(tabView, isSelected);
    }

    static void scheduleTabSync() {
        Activity act = currentActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        final ActivityState state = getState(act);
        cancelPendingTabSyncs(state);

        final WeakReference<Activity> actRef = new WeakReference<>(act);
        final long[] delaysMs = {0L, 120L, 340L, 700L, 1200L};
        Runnable[] tasks = new Runnable[delaysMs.length];
        for (int i = 0; i < delaysMs.length; i++) {
            final boolean isFirst = (i == 0);
            Runnable r = new Runnable() {
                @Override
                public void run() {
                    Activity a = actRef.get();
                    if (a == null || a.isFinishing() || a.isDestroyed()) {
                        return;
                    }
                    if (transparentStatusBarEnabled && YouTubeAddonSettings.TSB_ENABLED.get()) {
                        Window w = a.getWindow();
                        View decor = w != null ? w.getDecorView() : null;
                        if (decor != null) {
                            state.tsbLayoutDirty = true;
                            YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(a, decor, state);
                        }
                    }
                    if (homeScrollToolbarEnabled && YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get()) {
                        if (isFirst) {
                            YouTubeScrollToolbarHelper.onTabSwitched(a, state);
                        } else {
                            YouTubeScrollToolbarHelper.attachAndSyncAllAppBars(a, state);
                        }
                    }
                }
            };
            tasks[i] = r;
            if (delaysMs[i] == 0L) {
                MAIN_HANDLER.post(r);
            } else {
                MAIN_HANDLER.postDelayed(r, delaysMs[i]);
            }
        }
        state.tabSyncRunnables = tasks;
    }

    private static void cancelPendingTabSyncs(ActivityState state) {
        if (state == null || state.tabSyncRunnables == null) {
            return;
        }
        Runnable[] tasks = state.tabSyncRunnables;
        state.tabSyncRunnables = null;
        for (int i = 0; i < tasks.length; i++) {
            if (tasks[i] != null) {
                MAIN_HANDLER.removeCallbacks(tasks[i]);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Top black bar inset hooks
    // -------------------------------------------------------------------------

    /**
     * Hooked after YouTube reads stable insets for the player (and after official Morphe's
     * HideStatusBarPatch.getPlayerStableInsets if installed).
     */
    public static Rect stripPlayerTopInset(Rect insets) {
        if (insets == null || insets.top == 0 || !isFullscreenBlackBarActive(currentActivityRef.get())) {
            return insets;
        }
        return new Rect(insets.left, 0, insets.right, insets.bottom);
    }

    /**
     * Hooked after YouTube copies system window insets for top-anchored layouts (and after
     * official Morphe's HideStatusBarPatch.setSystemWindowInsetTop if installed).
     */
    public static void stripSystemWindowInsetTop(Rect insets, View view) {
        if (insets == null || insets.top == 0 || !isFullscreenBlackBarActive(currentActivityRef.get())) {
            return;
        }
        insets.top = 0;
    }

    /**
     * Hooked on YouTube's internal status-bar background view show/color method.
     * Collapses the view completely so it can never draw a solid black strip at the top.
     */
    public static void collapseStatusBarBackground(View view) {
        if (view == null
                || !isFullscreenBlackBarActive(currentActivityRef.get())
                || !YouTubeAddonSettings.FULLSCREEN_COLLAPSE_SCRIM.get()) {
            return;
        }
        try {
            if (view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
            }
            if (view.getAlpha() != 0f) {
                view.setAlpha(0f);
            }
            view.setBackgroundColor(Color.TRANSPARENT);
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null && lp.height > 0) {
                int maxBand = getTopBandPx(view.getResources());
                if (lp.height <= maxBand) {
                    lp.height = 0;
                    view.setLayoutParams(lp);
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed collapsing status bar background: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Activity lifecycle & zero-jitter event listeners
    // -------------------------------------------------------------------------

    private static void registerLifecycleOnce(Activity activity) {
        if (lifecycleRegistered) {
            return;
        }
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (YouTubeFullscreenFilter.class) {
            if (lifecycleRegistered) {
                return;
            }
            lifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity act, Bundle savedInstanceState) {
                    if (isTargetActivity(act)) {
                        currentActivityRef = new WeakReference<>(act);
                    }
                }

                @Override
                public void onActivityStarted(Activity act) {
                    if (!isTargetActivity(act)) {
                        return;
                    }
                    currentActivityRef = new WeakReference<>(act);
                    ActivityState st = getState(act);
                    st.activityResumed = true;
                    attachAndApply(act);
                }

                @Override
                public void onActivityResumed(Activity act) {
                    if (!isTargetActivity(act)) {
                        return;
                    }
                    currentActivityRef = new WeakReference<>(act);
                    ActivityState st = getState(act);
                    st.activityResumed = true;
                    attachAndApply(act);
                }

                @Override
                public void onActivityPaused(Activity act) {
                    if (isTargetActivity(act)) {
                        ActivityState st;
                        synchronized (STATES) {
                            st = STATES.get(act);
                        }
                        if (st != null) {
                            st.activityResumed = false;
                        }
                    }
                }

                @Override
                public void onActivityStopped(Activity act) {
                    if (isTargetActivity(act)) {
                        ActivityState st;
                        synchronized (STATES) {
                            st = STATES.get(act);
                        }
                        if (st != null) {
                            st.activityResumed = false;
                        }
                    }
                }

                @Override
                public void onActivitySaveInstanceState(Activity act, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity act) {
                    detachActivity(act);
                }
            });
        }
    }

    static boolean isTargetActivity(Activity activity) {
        if (activity == null) {
            return false;
        }
        String name = activity.getClass().getName();
        return name.endsWith(".MainActivity")
                || name.endsWith(".WatchWhileActivity")
                || name.contains("watchwhile");
    }

    static boolean isFloatingOrSplitMode(Activity activity) {
        if (activity == null) {
            return false;
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInMultiWindowMode()) {
                return true;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity.isInPictureInPictureMode()) {
                return true;
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed checking multi-window/PiP mode: " + e.getMessage());
        }
        return false;
    }

    static ActivityState getState(Activity activity) {
        synchronized (STATES) {
            ActivityState state = STATES.get(activity);
            if (state == null) {
                state = new ActivityState();
                STATES.put(activity, state);
            }
            return state;
        }
    }

    static void resolveResourceIdsOnce(Resources res, String pkg) {
        if (idsResolved || res == null || pkg == null) {
            return;
        }
        synchronized (YouTubeFullscreenFilter.class) {
            if (idsResolved) {
                return;
            }
            watchContainerIds = resolveIdArray(res, pkg, WATCH_CONTAINER_NAMES);
            statusBarSpacerIds = resolveIdArray(res, pkg, STATUS_BAR_SPACER_NAMES);
            appBarIds = resolveIdArray(res, pkg, APP_BAR_NAMES);
            navBarIds = resolveIdArray(res, pkg, NAV_BAR_NAMES);
            youTabAvatarContainerIds = resolveIdArray(res, pkg, YOU_TAB_AVATAR_CONTAINER_NAMES);
            paneFragmentContainerId = res.getIdentifier("pane_fragment_container", "id", pkg);
            tabLabelTextId = res.getIdentifier("text", "id", pkg);
            cachedStatusBarHeightPx = readStatusBarHeightPx(res);
            idsResolved = true;
        }
    }

    private static int[] resolveIdArray(Resources res, String pkg, String[] names) {
        int[] raw = new int[names.length];
        int count = 0;
        for (int i = 0; i < names.length; i++) {
            int id = res.getIdentifier(names[i], "id", pkg);
            if (id != 0) {
                raw[count++] = id;
            }
        }
        if (count == raw.length) {
            return raw;
        }
        int[] trimmed = new int[count];
        System.arraycopy(raw, 0, trimmed, 0, count);
        return trimmed;
    }

    private static void detachActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        ActivityState state;
        synchronized (STATES) {
            state = STATES.remove(activity);
        }
        if (state == null) {
            return;
        }
        state.activityResumed = false;
        YouTubeTransparentStatusBarHelper.detachWatchedPaneChildren(state);
        YouTubeTransparentStatusBarHelper.detachSysStatusBgListener(state);
        cancelPendingTabSyncs(state);
        YouTubeScrollToolbarHelper.detachAllAppBarListeners(state);
        YouTubeScrollToolbarHelper.detachPaneListener(state);
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            View decor = window.peekDecorView();
            YouTubeTransparentStatusBarHelper.detachPreDrawGuard(decor, state);
            if (decor == null) {
                return;
            }
            if (state.coldStartRetryRunnable != null) {
                decor.removeCallbacks(state.coldStartRetryRunnable);
            }
            if (state.decorResizeListener != null) {
                decor.removeOnLayoutChangeListener(state.decorResizeListener);
            }
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto != null && vto.isAlive() && state.focusChangeListener != null) {
                vto.removeOnWindowFocusChangeListener(state.focusChangeListener);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed detaching activity listeners: " + e.getMessage());
        }
    }

    private static void attachAndApply(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        resolveResourceIdsOnce(activity.getResources(), activity.getPackageName());
        if (glassBlurEnabled) {
            YouTubeGlassBlurHelper.ensureGlassBlurPrefLoaded(activity);
        }

        final ActivityState state = getState(activity);
        if (isFullscreenBlackBarActive(activity)) {
            configureWindow(activity);
        }

        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        final View decor = window.getDecorView();
        if (decor == null) {
            return;
        }

        installDecorEventListeners(activity, decor, state);

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        decor.post(new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                applyEventDrivenFixes(act, state);
            }
        });
    }

    private static void installDecorEventListeners(Activity activity, final View decor, final ActivityState state) {
        if (state.decorListenersInstalled) {
            return;
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);

        state.decorResizeListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v,
                    int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom
            ) {
                int newW = right - left;
                int newH = bottom - top;
                int oldW = oldRight - oldLeft;
                int oldH = oldBottom - oldTop;
                if (newW == oldW && newH == oldH) {
                    return;
                }
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                if (isFullscreenBlackBarActive(act)) {
                    configureWindow(act);
                    cleanRootTopInsets(act, state);
                }
                if (transparentStatusBarEnabled && YouTubeAddonSettings.TSB_ENABLED.get()) {
                    state.tsbLayoutDirty = true;
                    YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(act, decor, state);
                }
                if (homeScrollToolbarEnabled && YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get()) {
                    YouTubeScrollToolbarHelper.attachAndSyncAllAppBars(act, state);
                }
                if (swapProfileWithLibraryEnabled && YouTubeAddonSettings.LIBRARY_ICON_ENABLED.get()) {
                    YouTubeLibraryIconHelper.scanNavBarForYouTab(decor, state);
                }
            }
        };
        decor.addOnLayoutChangeListener(state.decorResizeListener);

        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            state.focusChangeListener = new ViewTreeObserver.OnWindowFocusChangeListener() {
                @Override
                public void onWindowFocusChanged(boolean hasFocus) {
                    if (!hasFocus) {
                        return;
                    }
                    Activity act = actRef.get();
                    if (act == null || act.isFinishing() || act.isDestroyed()) {
                        return;
                    }
                    state.tsbLayoutDirty = true;
                    applyEventDrivenFixes(act, state);
                }
            };
            vto.addOnWindowFocusChangeListener(state.focusChangeListener);
        }

        state.decorListenersInstalled = true;
    }

    private static void applyEventDrivenFixes(Activity activity, final ActivityState state) {
        Window window = activity.getWindow();
        final View decor = window != null ? window.getDecorView() : null;

        if (isFullscreenBlackBarActive(activity)) {
            configureWindow(activity);
            installInsetStrippers(activity, state);
            cleanRootTopInsets(activity, state);
        }

        boolean tsbActive = transparentStatusBarEnabled && YouTubeAddonSettings.TSB_ENABLED.get();
        if (tsbActive && decor != null) {
            state.tsbLayoutDirty = true;
            YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(activity, decor, state);
        }

        if (swapProfileWithLibraryEnabled && YouTubeAddonSettings.LIBRARY_ICON_ENABLED.get() && decor != null) {
            YouTubeLibraryIconHelper.scanNavBarForYouTab(decor, state);
        }

        if (glassBlurEnabled && YouTubeAddonSettings.GLASS_BLUR_ENABLED.get() && decor != null) {
            YouTubeGlassBlurHelper.syncGlassCapsuleFromDecor(decor, state);
        }

        boolean scrollActive = homeScrollToolbarEnabled && YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get();
        boolean needsColdStartRetry = false;
        if (scrollActive) {
            boolean attached = YouTubeScrollToolbarHelper.attachAndSyncAllAppBars(activity, state);
            if (!attached) {
                needsColdStartRetry = true;
            }
        }
        if (tsbActive && state.cachedPaneContainerRef.get() == null) {
            needsColdStartRetry = true;
        }

        if (needsColdStartRetry && decor != null && state.coldStartRetries < MAX_COLD_START_RETRIES) {
            state.coldStartRetries++;
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            if (state.coldStartRetryRunnable != null) {
                decor.removeCallbacks(state.coldStartRetryRunnable);
            }
            state.coldStartRetryRunnable = new Runnable() {
                @Override
                public void run() {
                    Activity act = actRef.get();
                    if (act == null || act.isFinishing() || act.isDestroyed()) {
                        return;
                    }
                    if (swapProfileWithLibraryEnabled && YouTubeAddonSettings.LIBRARY_ICON_ENABLED.get()) {
                        YouTubeLibraryIconHelper.scanNavBarForYouTab(decor, state);
                    }
                    boolean curTsbActive = transparentStatusBarEnabled && YouTubeAddonSettings.TSB_ENABLED.get();
                    if (curTsbActive) {
                        state.tsbLayoutDirty = true;
                        YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(act, decor, state);
                    }
                    boolean curScrollActive = homeScrollToolbarEnabled && YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get();
                    boolean barsReady = !curScrollActive
                            || YouTubeScrollToolbarHelper.attachAndSyncAllAppBars(act, state);
                    boolean paneReady = !curTsbActive
                            || state.cachedPaneContainerRef.get() != null;
                    if ((!barsReady || !paneReady) && state.coldStartRetries < MAX_COLD_START_RETRIES) {
                        state.coldStartRetries++;
                        decor.postDelayed(this, 450L);
                    }
                }
            };
            decor.postDelayed(state.coldStartRetryRunnable, 450L);
        }
    }

    @SuppressWarnings("deprecation")
    private static void configureWindow(Activity activity) {
        if (!isFullscreenBlackBarActive(activity)) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        try {
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp != null) {
                boolean attrsChanged = false;
                boolean preferShortEdges = "SHORT_EDGES".equals(
                        YouTubeAddonSettings.FULLSCREEN_CUTOUT_MODE.get());
                if (Build.VERSION.SDK_INT >= 30 && !preferShortEdges) {
                    if (lp.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS) {
                        lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
                        attrsChanged = true;
                    }
                } else if (Build.VERSION.SDK_INT >= 28) {
                    if (lp.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
                        lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                        attrsChanged = true;
                    }
                }
                if (attrsChanged) {
                    window.setAttributes(lp);
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed setting display cutout mode: " + e.getMessage());
        }

        try {
            if (window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed clearing status bar color: " + e.getMessage());
        }

        if (Build.VERSION.SDK_INT >= 29) {
            try {
                if (window.isStatusBarContrastEnforced()) {
                    window.setStatusBarContrastEnforced(false);
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed disabling status bar contrast enforcement: " + e.getMessage());
            }
        }

        if (Build.VERSION.SDK_INT >= 30) {
            try {
                window.setDecorFitsSystemWindows(false);
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed setting decorFitsSystemWindows: " + e.getMessage());
            }
            try {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    );
                    controller.hide(WindowInsets.Type.statusBars());
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed hiding status bar via WindowInsetsController: " + e.getMessage());
            }
        } else {
            try {
                View decor = window.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    int desired = flags
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                    if (desired != flags) {
                        decor.setSystemUiVisibility(desired);
                    }
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed setting legacy fullscreen flags: " + e.getMessage());
            }
        }
    }

    private static void installInsetStrippers(Activity activity, final ActivityState state) {
        if (!isFullscreenBlackBarActive(activity)) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        final View decor = window.getDecorView();
        final View content = window.findViewById(android.R.id.content);
        final WeakReference<Activity> actRef = new WeakReference<>(activity);

        if (decor != null) {
            decor.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    Activity act = actRef.get();
                    if (act == null || !isFullscreenBlackBarActive(act)) {
                        return v.onApplyWindowInsets(insets);
                    }
                    WindowInsets stripped = stripTopWindowInsets(insets);
                    if (v.getPaddingTop() != 0) {
                        v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                    }
                    hideSysStatusBgIfPresent(v, state);
                    return v.onApplyWindowInsets(stripped);
                }
            });
        }

        if (content != null) {
            content.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    Activity act = actRef.get();
                    if (act == null || !isFullscreenBlackBarActive(act)) {
                        return v.onApplyWindowInsets(insets);
                    }
                    WindowInsets stripped = stripTopWindowInsets(insets);
                    if (v.getPaddingTop() != 0) {
                        v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                    }
                    return v.onApplyWindowInsets(stripped);
                }
            });
            if (content.getPaddingTop() != 0) {
                content.setPadding(
                        content.getPaddingLeft(),
                        0,
                        content.getPaddingRight(),
                        content.getPaddingBottom()
                );
            }
        }

        if (decor != null) {
            try {
                decor.requestApplyInsets();
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed requesting applyInsets: " + e.getMessage());
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets stripTopWindowInsets(WindowInsets insets) {
        if (insets == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                WindowInsets.Builder builder = new WindowInsets.Builder(insets);

                zeroTypeTop(builder, insets, WindowInsets.Type.statusBars(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.displayCutout(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.tappableElement(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.captionBar(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.systemGestures(), false);
                zeroTypeTop(builder, insets, WindowInsets.Type.mandatorySystemGestures(), false);

                DisplayCutout cutout = insets.getDisplayCutout();
                if (cutout != null
                        && cutout.getSafeInsetTop() > 0
                        && cutout.getSafeInsetLeft() == 0
                        && cutout.getSafeInsetRight() == 0
                        && cutout.getSafeInsetBottom() == 0) {
                    try {
                        builder.setDisplayCutout(null);
                    } catch (RuntimeException e) {
                        Logger.printDebug(() -> "Failed clearing display cutout: " + e.getMessage());
                    }
                }

                return builder.build();
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed stripping API 30+ top insets: " + e.getMessage());
            }
        } else if (Build.VERSION.SDK_INT == 29) {
            try {
                WindowInsets.Builder builder = new WindowInsets.Builder(insets);
                Insets sys = insets.getSystemWindowInsets();
                if (sys.top != 0) {
                    builder.setSystemWindowInsets(Insets.of(sys.left, 0, sys.right, sys.bottom));
                }
                Insets stable = insets.getStableInsets();
                if (stable.top != 0) {
                    builder.setStableInsets(Insets.of(stable.left, 0, stable.right, stable.bottom));
                }
                Insets tappable = insets.getTappableElementInsets();
                if (tappable.top != 0) {
                    builder.setTappableElementInsets(Insets.of(tappable.left, 0, tappable.right, tappable.bottom));
                }
                Insets mandatory = insets.getMandatorySystemGestureInsets();
                if (mandatory.top != 0) {
                    builder.setMandatorySystemGestureInsets(Insets.of(mandatory.left, 0, mandatory.right, mandatory.bottom));
                }
                DisplayCutout cutout = insets.getDisplayCutout();
                if (cutout != null
                        && cutout.getSafeInsetTop() > 0
                        && cutout.getSafeInsetLeft() == 0
                        && cutout.getSafeInsetRight() == 0
                        && cutout.getSafeInsetBottom() == 0) {
                    builder.setDisplayCutout(null);
                }
                return builder.build();
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed stripping API 29 top insets: " + e.getMessage());
            }
        }

        try {
            if (insets.getSystemWindowInsetTop() != 0) {
                return insets.replaceSystemWindowInsets(
                        insets.getSystemWindowInsetLeft(),
                        0,
                        insets.getSystemWindowInsetRight(),
                        insets.getSystemWindowInsetBottom()
                );
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed stripping legacy top insets: " + e.getMessage());
        }
        return insets;
    }

    private static void zeroTypeTop(
            WindowInsets.Builder builder,
            WindowInsets source,
            int type,
            boolean alsoIgnoringVisibility
    ) {
        if (Build.VERSION.SDK_INT < 30) {
            return;
        }
        try {
            Insets cur = source.getInsets(type);
            if (cur.top != 0) {
                builder.setInsets(type, Insets.of(cur.left, 0, cur.right, cur.bottom));
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed zeroing inset type " + type + ": " + e.getMessage());
        }
        if (alsoIgnoringVisibility) {
            try {
                Insets curIgn = source.getInsetsIgnoringVisibility(type);
                if (curIgn.top != 0) {
                    builder.setInsetsIgnoringVisibility(
                            type,
                            Insets.of(curIgn.left, 0, curIgn.right, curIgn.bottom)
                    );
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed zeroing ignoring-visibility inset type " + type + ": " + e.getMessage());
            }
        }
    }

    private static void cleanRootTopInsets(Activity activity, ActivityState state) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        View decor = window.getDecorView();
        if (decor == null) {
            return;
        }

        int topBandPx = getTopBandPx(activity.getResources());
        View sysStatusBg = hideSysStatusBgIfPresent(decor, state);

        clearSmallTopInsetOnView(decor, topBandPx);
        if (decor instanceof ViewGroup) {
            ViewGroup decorGroup = (ViewGroup) decor;
            if (decorGroup.getChildCount() > 0) {
                View firstChild = decorGroup.getChildAt(0);
                if (firstChild != null && firstChild != sysStatusBg) {
                    clearSmallTopInsetOnView(firstChild, topBandPx);
                }
            }
        }

        View content = window.findViewById(android.R.id.content);
        if (content != null) {
            clearSmallTopInsetOnView(content, topBandPx);
            if (content instanceof ViewGroup) {
                ViewGroup contentGroup = (ViewGroup) content;
                if (contentGroup.getChildCount() > 0) {
                    clearSmallTopInsetOnView(contentGroup.getChildAt(0), topBandPx);
                }
            }
        }

        View watchContainer = state.cachedWatchContainerRef.get();
        if (watchContainer == null || !watchContainer.isAttachedToWindow()) {
            watchContainer = null;
            for (int i = 0; i < watchContainerIds.length; i++) {
                View v = decor.findViewById(watchContainerIds[i]);
                if (v != null) {
                    clearSmallTopInsetOnView(v, topBandPx);
                    if (watchContainer == null) {
                        watchContainer = v;
                    }
                }
            }
            state.cachedWatchContainerRef = new WeakReference<>(watchContainer);
        } else {
            clearSmallTopInsetOnView(watchContainer, topBandPx);
        }

        if (YouTubeAddonSettings.FULLSCREEN_COLLAPSE_SCRIM.get()) {
            for (int i = 0; i < statusBarSpacerIds.length; i++) {
                View spacer = decor.findViewById(statusBarSpacerIds[i]);
                if (spacer != null) {
                    collapseSpacerView(spacer, topBandPx);
                }
            }
        }
    }

    private static View hideSysStatusBgIfPresent(View decor, ActivityState state) {
        if (!YouTubeAddonSettings.FULLSCREEN_COLLAPSE_SCRIM.get()) {
            return state.cachedSysStatusBgRef.get();
        }
        View sysStatusBg = state.cachedSysStatusBgRef.get();
        if (sysStatusBg == null && !state.sysStatusBgSearched) {
            state.sysStatusBgSearched = true;
            sysStatusBg = decor.findViewById(android.R.id.statusBarBackground);
            state.cachedSysStatusBgRef = new WeakReference<>(sysStatusBg);
        }
        if (sysStatusBg != null) {
            if (sysStatusBg.getVisibility() != View.GONE) {
                sysStatusBg.setVisibility(View.GONE);
            }
            if (sysStatusBg.getAlpha() != 0f) {
                sysStatusBg.setAlpha(0f);
            }
        }
        return sysStatusBg;
    }

    // -------------------------------------------------------------------------
    // Shared view helpers
    // -------------------------------------------------------------------------

    private static void clearSmallTopInsetOnView(View v, int topBandPx) {
        if (v == null) {
            return;
        }
        try {
            int padTop = v.getPaddingTop();
            if (padTop > 0 && padTop <= topBandPx) {
                v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
            }
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                if (mlp.topMargin > 0 && mlp.topMargin <= topBandPx) {
                    mlp.topMargin = 0;
                    v.setLayoutParams(mlp);
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed clearing small top inset on view: " + e.getMessage());
        }
    }

    private static void collapseSpacerView(View spacer, int topBandPx) {
        if (spacer == null) {
            return;
        }
        try {
            int h = spacer.getHeight();
            ViewGroup.LayoutParams lp = spacer.getLayoutParams();
            int lpH = lp != null ? lp.height : 0;
            if ((h > 0 && h <= topBandPx) || (lpH > 0 && lpH <= topBandPx)) {
                if (spacer.getVisibility() != View.GONE) {
                    spacer.setVisibility(View.GONE);
                }
                if (spacer.getAlpha() != 0f) {
                    spacer.setAlpha(0f);
                }
                if (lp != null && lp.height != 0) {
                    lp.height = 0;
                    spacer.setLayoutParams(lp);
                }
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed collapsing spacer view: " + e.getMessage());
        }
    }

    static int readStatusBarHeightPx(Resources res) {
        if (res == null) {
            return 0;
        }
        try {
            int resId = res.getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                return res.getDimensionPixelSize(resId);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed reading status_bar_height dimen: " + e.getMessage());
        }
        return 0;
    }

    private static int getTopBandPx(Resources res) {
        int sb = cachedStatusBarHeightPx >= 0 ? cachedStatusBarHeightPx : readStatusBarHeightPx(res);
        int minBand = dpToPx(res, 56);
        int sbBand = sb + dpToPx(res, 16);
        return Math.max(minBand, sbBand);
    }

    static int dpToPx(Resources res, int dp) {
        if (res == null) {
            return dp * 2;
        }
        return Math.round(dp * res.getDisplayMetrics().density);
    }
}
