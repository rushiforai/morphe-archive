package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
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
import android.view.WindowMetrics;

import app.morphe.extension.shared.Logger;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

/**
 * Independent YouTube add-on coordinator engineered for zero scroll overhead:
 * 1. Remove top black bar (event-driven edge-to-edge + inset stripping + status-bar collapse).
 * 2. Scroll away toolbar (delegated to {@link YouTubeScrollToolbarHelper}).
 * 3. Glass navigation bar blur (delegated to {@link YouTubeGlassBlurHelper}).
 * 4. Transparent status bar (delegated to {@link YouTubeTransparentStatusBarHelper}).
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
            "pane_fragment_container",
            "player_fragment_container",
            "watch_player",
            "player_view",
            "coordinator_layout",
            "action_bar_container",
            "fullscreen_engagement_panel",
            "navigation_rail_container",
            "drawer_layout"
    };

    private static final String[] STATUS_BAR_SPACER_NAMES = {
            "status_bar_background",
            "status_bar_scrim",
            "status_bar_view",
            "status_bar_placeholder",
            "status_bar_spacer",
            "status_bar_tint",
            "status_bar_overlay",
            "status_bar_bg",
            "status_bar_height_spacer",
            "status_bar_inset_view",
            "toolbar_status_bar_background",
            "header_status_bar_background",
            "player_status_bar_background",
            "watch_status_bar_background",
            "fullscreen_status_bar_background",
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
    static volatile boolean glassBlurEnabled = false;
    static volatile boolean transparentStatusBarEnabled = false;
    static volatile boolean navIconShadowEnabled = false;
    static volatile boolean glassNavLayoutEnabled = false;
    private static volatile String lastNavigationEnumName = null;
    private static volatile boolean homeTabSelected = true;
    private static volatile boolean shortsTabSelected = false;
    private static final WeakHashMap<View, String> TAB_ENUM_BY_VIEW = new WeakHashMap<>();
    private static volatile boolean lifecycleRegistered = false;
    static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    static volatile float appDensity = 2.0f;

    // Process-wide cached resource IDs (resolved once, never during scroll).
    private static volatile boolean idsResolved = false;
    private static int[] watchContainerIds = new int[0];
    static int[] statusBarSpacerIds = new int[0];
    static int[] appBarIds = new int[0];
    static int[] navBarIds = new int[0];
    static int paneFragmentContainerId = 0;
    static int tabLabelTextId = 0;
    static int cachedStatusBarHeightPx = -1;

    private static final class InsetsCacheEntry {
        final WindowInsets raw;
        final WindowInsets stripped;

        InsetsCacheEntry(WindowInsets raw, WindowInsets stripped) {
            this.raw = raw;
            this.stripped = stripped;
        }
    }

    private static volatile InsetsCacheEntry lastStrippedInsetsCache = null;

    static final class ActivityState {
        boolean decorListenersInstalled = false;
        boolean sysStatusBgSearched = false;
        boolean activityResumed = false;
        boolean tsbLayoutDirty = true;
        boolean trackedAppBarHeroMode = false;
        boolean trackedAppBarColoredMode = false;
        boolean shortsActive = false;
        boolean fullscreenDecorFitsDisabled = false;
        boolean fullscreenBehaviorSet = false;
        boolean fullscreenStatusBarHidden = false;
        boolean insetStrippersInstalled = false;
        boolean postLaunchSettleScheduled = false;
        boolean floatingOrSplitCached = false;
        boolean floatingOrSplitInitialized = false;
        boolean tsbDecorFitsDisabled = false;
        boolean tsbSuspendedForFullscreen = false;
        boolean pendingPaneTabSwitch = false;
        int tsbConsecutivePreDrawSkips = 0;
        int coldStartRetries = 0;

        WeakReference<View> cachedSysStatusBgRef = new WeakReference<>(null);
        WeakReference<View> cachedWatchContainerRef = new WeakReference<>(null);
        WeakReference<ViewGroup> cachedNavBarRef = new WeakReference<>(null);
        WeakReference<View> cachedPaneContainerRef = new WeakReference<>(null);
        WeakReference<View> watchedSysStatusBgRef = new WeakReference<>(null);
        WeakReference<View> lastWatchedPaneTopChildRef = new WeakReference<>(null);
        WeakReference<View> lastScrollPaneTopChildRef = new WeakReference<>(null);
        WeakReference<ViewGroup> trackedAppBarRef = new WeakReference<>(null);
        WeakReference<View> trackedAppBarFirstChildRef = new WeakReference<>(null);
        int lastWatchedPaneChildCount = -1;
        int lastWatchedPaneTopVis = -1;
        int lastScrollPaneChildCount = -1;
        int lastScrollPaneVisMask = 0;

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
        Runnable[] postLaunchSettleRunnables;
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
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Navigation bar icon outline shadow".
     */
    public static void onNavIconShadowEnabled(Activity activity) {
        navIconShadowEnabled = true;
        initActivityHook(activity);
        Logger.printDebug(() -> "YouTubeNavIconShadow enabled=" + YouTubeAddonSettings.NAV_ICON_SHADOW_ENABLED.get());
    }

    /**
     * Hooked at index 0 of Morphe's LiquidGlassCapsule.drawSearchIcon(...) by
     * "Navigation bar icon outline shadow" so the detached liquid glass search button
     * icon receives the same outline/drop shadow as PivotBar icons.
     */
    public static void drawLiquidGlassSearchIconShadow(
            android.graphics.Canvas canvas,
            android.graphics.Paint paint,
            float centerX,
            float centerY,
            float radius,
            float strokeWidth,
            boolean isDark
    ) {
        if (!navIconShadowEnabled) {
            return;
        }
        YouTubeNavIconShadowHelper.drawSearchIconShadow(canvas, paint, centerX, centerY, radius, strokeWidth, isDark);
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by
     * "Glass navigation bar spacing & margins".
     */
    public static void onGlassNavLayoutEnabled(Activity activity) {
        glassNavLayoutEnabled = true;
        initActivityHook(activity);
        Logger.printDebug(() -> "GlassNavLayout enabled=" + YouTubeAddonSettings.NAV_LAYOUT_ENABLED.get());
    }

    public static int[] overrideGlassButtonsLayout(
            int barWidth,
            int buttons,
            int selected,
            int kept,
            int contentWidth,
            int appMinWidth,
            int widthPercent,
            int spacing,
            int margin,
            boolean fullWidth
    ) {
        if (!glassNavLayoutEnabled) {
            return null;
        }
        return YouTubeGlassNavLayoutHelper.overrideButtonsLayout(
                barWidth, buttons, selected, kept, contentWidth,
                appMinWidth, widthPercent, spacing, margin, fullWidth
        );
    }

    public static void recordGlassCapsuleArgs(
            Object capsuleHost,
            android.graphics.Rect bounds,
            android.graphics.RectF capsule
    ) {
        if (!glassNavLayoutEnabled) {
            return;
        }
        YouTubeGlassNavLayoutHelper.recordGlassCapsuleArgs(capsuleHost, bounds, capsule);
    }

    public static void onGlassCapsuleComputed() {
        if (!glassNavLayoutEnabled) {
            return;
        }
        YouTubeGlassNavLayoutHelper.onGlassCapsuleComputed();
    }

    public static boolean overrideLiquidGlassPlaceSearch(
            Object liquidGlassCapsule,
            View bar,
            boolean shown,
            float density
    ) {
        if (!glassNavLayoutEnabled) {
            return false;
        }
        return YouTubeGlassNavLayoutHelper.overrideLiquidGlassPlaceSearch(
                liquidGlassCapsule, bar, shown, density
        );
    }

    public static boolean overrideGlassCapsuleSpanInWindow(int[] out) {
        if (!glassNavLayoutEnabled) {
            return false;
        }
        return YouTubeGlassNavLayoutHelper.overrideCapsuleSpanInWindow(out);
    }

    public static void recordMinimalMiniplayerBarBoundsAtTop(boolean atTop) {
        if (!glassNavLayoutEnabled) {
            return;
        }
        YouTubeGlassNavLayoutHelper.recordMinimalMiniplayerBarBoundsAtTop(atTop);
    }

    public static void onMinimalMiniplayerBarBounds() {
        if (!glassNavLayoutEnabled) {
            return;
        }
        YouTubeGlassNavLayoutHelper.onMinimalMiniplayerBarBounds();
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

    static boolean isFullscreenBlackBarActive(Activity activity) {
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

    static boolean isFullscreenBlackBarActiveForWindow(Window window) {
        if (window == null || !removeTopBlackBarEnabled
                || !YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
            return false;
        }
        Activity act = currentActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return false;
        }
        return act.getWindow() == window && isFullscreenBlackBarActive(act);
    }

    static boolean isFullscreenBlackBarActiveForView(View view) {
        if (view == null || !removeTopBlackBarEnabled
                || !YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
            return false;
        }
        Activity act = currentActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed() || !isFullscreenBlackBarActive(act)) {
            return false;
        }
        Window win = act.getWindow();
        if (win == null) {
            return false;
        }
        View decor = win.peekDecorView();
        if (decor != null && view.isAttachedToWindow()) {
            return view.getRootView() == decor;
        }
        Activity ctxAct = extractActivity(view.getContext());
        return ctxAct == act;
    }

    private static boolean isMainActivityFullscreenBlackBarActive() {
        if (!removeTopBlackBarEnabled || !YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
            return false;
        }
        Activity act = currentActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed() || !isFullscreenBlackBarActive(act)) {
            return false;
        }
        ActivityState state;
        synchronized (STATES) {
            state = STATES.get(act);
        }
        return state == null || state.activityResumed;
    }

    private static Activity extractActivity(Context context) {
        Context cur = context;
        int hops = 0;
        while (cur instanceof ContextWrapper && hops < 10) {
            if (cur instanceof Activity) {
                return (Activity) cur;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
            hops++;
        }
        return cur instanceof Activity ? (Activity) cur : null;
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
            refreshFloatingOrSplitMode(act, state);
            if (isFullscreenBlackBarActive(act)) {
                state.fullscreenDecorFitsDisabled = false;
                state.fullscreenBehaviorSet = false;
                state.fullscreenStatusBarHidden = false;
                state.insetStrippersInstalled = false;
                configureWindow(act, state);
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
            state.fullscreenDecorFitsDisabled = false;
            state.fullscreenBehaviorSet = false;
            state.fullscreenStatusBarHidden = false;
            state.insetStrippersInstalled = false;
            View decor = window.getDecorView();
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.show(WindowInsets.Type.statusBars());
                }
            } else if (decor != null) {
                int flags = decor.getSystemUiVisibility();
                int cleared = flags
                        & ~View.SYSTEM_UI_FLAG_FULLSCREEN
                        & ~View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                if (cleared != flags) {
                    decor.setSystemUiVisibility(cleared);
                }
            }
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
        YouTubeAddonSettings.ensureRegisteredAndListening();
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
    // PivotBar tab-tracking hooks
    // -------------------------------------------------------------------------

    static boolean isHomeTabSelected() {
        return homeTabSelected;
    }

    static boolean isShortsTabSelected() {
        return shortsTabSelected;
    }

    public static void onNavigationEnumLoaded(Enum<?> ytNavigationEnum) {
        if (!homeScrollToolbarEnabled && !transparentStatusBarEnabled && !navIconShadowEnabled) {
            return;
        }
        try {
            if (ytNavigationEnum != null) {
                lastNavigationEnumName = ytNavigationEnum.name();
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed reading navigation enum name: " + e.getMessage());
        }
    }

    public static void onImageResourceTabLoaded(final View tabView) {
        handleNavigationTabLoaded(tabView);
    }

    public static void onNavigationTabLoaded(final View tabView) {
        handleNavigationTabLoaded(tabView);
    }

    private static void handleNavigationTabLoaded(final View tabView) {
        String enumName = lastNavigationEnumName;
        lastNavigationEnumName = null;
        if (tabView == null) {
            return;
        }
        try {
            if (enumName != null) {
                TAB_ENUM_BY_VIEW.put(tabView, enumName);
                if (tabView.isSelected()) {
                    homeTabSelected = isHomeTabEnum(enumName);
                    shortsTabSelected = isShortsTabEnum(enumName, tabView);
                }
            }
            if (navIconShadowEnabled) {
                YouTubeNavIconShadowHelper.onNavigationTabLoaded(tabView);
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed handling navigation tab load: " + e.getMessage());
        }
    }

    public static void onPivotTabSelected(View tabView, boolean isSelected) {
        if ((!homeScrollToolbarEnabled && !transparentStatusBarEnabled && !navIconShadowEnabled)
                || tabView == null) {
            return;
        }
        if (isSelected) {
            String enumName = TAB_ENUM_BY_VIEW.get(tabView);
            if (enumName != null) {
                homeTabSelected = isHomeTabEnum(enumName);
                shortsTabSelected = isShortsTabEnum(enumName, tabView);
            } else {
                shortsTabSelected = isShortsTabEnum(null, tabView);
            }
            YouTubeTransparentStatusBarHelper.onShortsTabStateChanged(shortsTabSelected);
        } else if (shortsTabSelected) {
            String enumName = TAB_ENUM_BY_VIEW.get(tabView);
            if (isShortsTabEnum(enumName, tabView)) {
                shortsTabSelected = false;
                YouTubeTransparentStatusBarHelper.onShortsTabStateChanged(false);
            }
        }
        if (navIconShadowEnabled) {
            YouTubeNavIconShadowHelper.onPivotTabSelected(tabView);
        }
        if (isSelected && (homeScrollToolbarEnabled
                || (transparentStatusBarEnabled && !shortsTabSelected))) {
            try {
                scheduleTabSync();
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed scheduling tab sync: " + e.getMessage());
            }
        }
    }

    private static boolean isHomeTabEnum(String enumName) {
        if (enumName == null) {
            return false;
        }
        String upper = enumName.toUpperCase(java.util.Locale.US);
        return "HOME".equals(upper)
                || upper.contains("PIVOT_HOME")
                || upper.contains("TAB_HOME")
                || upper.contains("HOME_CAIRO")
                || upper.startsWith("HOME_")
                || upper.contains("WHAT_TO_WATCH");
    }

    private static boolean isShortsTabEnum(String enumName, View tabView) {
        if (enumName != null) {
            String upper = enumName.toUpperCase(java.util.Locale.US);
            if (upper.contains("SHORTS") || upper.contains("REEL")) {
                return true;
            }
        }
        if (tabView != null) {
            if (hasShortsTextOrDescription(tabView, 0)) {
                return true;
            }
            if (tabLabelTextId != 0) {
                View tv = tabView.findViewById(tabLabelTextId);
                if (tv instanceof android.widget.TextView) {
                    CharSequence t = ((android.widget.TextView) tv).getText();
                    if (t != null && t.toString().toLowerCase(java.util.Locale.US).contains("shorts")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean hasShortsTextOrDescription(View node, int depth) {
        if (node == null || depth > 3) {
            return false;
        }
        CharSequence cd = node.getContentDescription();
        if (cd != null && cd.toString().toLowerCase(java.util.Locale.US).contains("shorts")) {
            return true;
        }
        if (node instanceof android.widget.TextView) {
            CharSequence t = ((android.widget.TextView) node).getText();
            if (t != null && t.toString().toLowerCase(java.util.Locale.US).contains("shorts")) {
                return true;
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasShortsTextOrDescription(vg.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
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
            Drawable bg = view.getBackground();
            if (bg != null && (!(bg instanceof ColorDrawable) || ((ColorDrawable) bg).getColor() != Color.TRANSPARENT)) {
                view.setBackgroundColor(Color.TRANSPARENT);
            }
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
    // Version-independent framework call-site hooks (YouTube 20.x / 21.x / 21.49.127-SECONDARY)
    // -------------------------------------------------------------------------

    private static int desiredCutoutMode() {
        boolean preferShortEdges = "SHORT_EDGES".equals(
                YouTubeAddonSettings.FULLSCREEN_CUTOUT_MODE.get());
        if (Build.VERSION.SDK_INT >= 30 && !preferShortEdges) {
            return WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
        if (Build.VERSION.SDK_INT >= 28) {
            return WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        return 0;
    }

    /**
     * Redirects Window.setAttributes(LayoutParams) so YouTube cannot reset display cutout mode
     * back to DEFAULT/NEVER or re-enable FLAG_FORCE_NOT_FULLSCREEN on tablet watch transitions.
     */
    @SuppressWarnings("deprecation")
    public static void setWindowAttributes(Window window, WindowManager.LayoutParams lp) {
        if (window == null) {
            return;
        }
        try {
            if (lp != null && isFullscreenBlackBarActiveForWindow(window)) {
                if (Build.VERSION.SDK_INT >= 28) {
                    lp.layoutInDisplayCutoutMode = desiredCutoutMode();
                }
                lp.flags &= ~WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN;
            }
            window.setAttributes(lp);
        } catch (Exception ex) {
            Logger.printException(() -> "setWindowAttributes failure", ex);
            try {
                window.setAttributes(lp);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects WindowInsetsController.show(int) so YouTube cannot re-show the status bar
     * (and force a top black bar band) while Remove top black bar is active.
     */
    public static void showWindowInsets(WindowInsetsController controller, int types) {
        if (controller == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30
                    && (types & WindowInsets.Type.statusBars()) != 0
                    && isMainActivityFullscreenBlackBarActive()) {
                int remaining = types & ~WindowInsets.Type.statusBars();
                if (remaining != 0) {
                    controller.show(remaining);
                }
                return;
            }
            if (Build.VERSION.SDK_INT >= 30) {
                controller.show(types);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "showWindowInsets failure", ex);
            if (Build.VERSION.SDK_INT >= 30) {
                try {
                    controller.show(types);
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    /**
     * Redirects View.setSystemUiVisibility(int) so legacy YouTube fullscreen code cannot clear
     * fullscreen/edge-to-edge flags on tablet or phone watch transitions.
     */
    @SuppressWarnings("deprecation")
    public static void setSystemUiVisibility(View view, int visibility) {
        if (view == null) {
            return;
        }
        try {
            if (isFullscreenBlackBarActiveForView(view)) {
                int enforced = visibility
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                if (view.getSystemUiVisibility() != enforced) {
                    view.setSystemUiVisibility(enforced);
                }
                return;
            }
            if (view.getSystemUiVisibility() != visibility) {
                view.setSystemUiVisibility(visibility);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setSystemUiVisibility failure", ex);
            try {
                view.setSystemUiVisibility(visibility);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects View.getRootWindowInsets() so YouTube 21.x containers reading root insets
     * directly see zero top status-bar / cutout insets when Remove top black bar is active.
     */
    public static WindowInsets getRootWindowInsets(View view) {
        if (view == null) {
            return null;
        }
        if (!removeTopBlackBarEnabled || !YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
            return view.getRootWindowInsets();
        }
        try {
            WindowInsets insets = view.getRootWindowInsets();
            if (insets != null && isFullscreenBlackBarActiveForView(view)) {
                return stripTopWindowInsets(insets);
            }
            return insets;
        } catch (Exception ex) {
            Logger.printException(() -> "getRootWindowInsets failure", ex);
            return view.getRootWindowInsets();
        }
    }

    /**
     * Redirects WindowMetrics.getWindowInsets() (used by Jetpack WindowManager on tablets
     * and foldables in YouTube 21.x) to strip top status-bar / cutout insets.
     */
    public static WindowInsets getWindowMetricsInsets(WindowMetrics metrics) {
        if (metrics == null || Build.VERSION.SDK_INT < 30) {
            return null;
        }
        if (!removeTopBlackBarEnabled || !YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
            return metrics.getWindowInsets();
        }
        try {
            WindowInsets insets = metrics.getWindowInsets();
            if (insets != null && isMainActivityFullscreenBlackBarActive()) {
                return stripTopWindowInsets(insets);
            }
            return insets;
        } catch (Exception ex) {
            Logger.printException(() -> "getWindowMetricsInsets failure", ex);
            return metrics.getWindowInsets();
        }
    }

    private static boolean isTopRootOrWatchContainer(View v) {
        if (v == null) {
            return false;
        }
        int id = v.getId();
        if (id == android.R.id.content) {
            return true;
        }
        Activity act = currentActivityRef.get();
        if (act != null) {
            Window w = act.getWindow();
            View decor = w != null ? w.peekDecorView() : null;
            if (decor != null) {
                if (v == decor || v.getParent() == decor) {
                    return true;
                }
            }
        }
        if (v.getParent() instanceof View && ((View) v.getParent()).getId() == android.R.id.content) {
            return true;
        }
        if (id != View.NO_ID && id != 0) {
            int[] ids = watchContainerIds;
            for (int i = 0; i < ids.length; i++) {
                if (ids[i] == id) {
                    return true;
                }
            }
        }
        return false;
    }

    static View.OnApplyWindowInsetsListener wrapFullscreenInsetsListener(
            View view,
            View.OnApplyWindowInsetsListener delegate
    ) {
        if (delegate instanceof FullscreenInsetsWrapper) {
            return delegate;
        }
        return new FullscreenInsetsWrapper(delegate);
    }

    private static final class FullscreenInsetsWrapper implements View.OnApplyWindowInsetsListener {
        private final View.OnApplyWindowInsetsListener delegate;

        FullscreenInsetsWrapper(View.OnApplyWindowInsetsListener delegate) {
            this.delegate = delegate;
        }

        @Override
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            if (v == null) {
                return insets;
            }
            if (!isFullscreenBlackBarActiveForView(v)) {
                return delegate != null ? delegate.onApplyWindowInsets(v, insets) : v.onApplyWindowInsets(insets);
            }
            WindowInsets stripped = stripTopWindowInsets(insets);
            boolean rootContainer = isTopRootOrWatchContainer(v);
            if (rootContainer) {
                int padTop = v.getPaddingTop();
                if (padTop > 0 && padTop <= getTopBandPx(v.getResources())) {
                    v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                }
            }
            WindowInsets result = delegate != null
                    ? delegate.onApplyWindowInsets(v, stripped)
                    : v.onApplyWindowInsets(stripped);
            if (rootContainer) {
                int afterPadTop = v.getPaddingTop();
                if (afterPadTop > 0 && afterPadTop <= getTopBandPx(v.getResources())) {
                    v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                }
            }
            return result;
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
                    refreshFloatingOrSplitMode(act, st);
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
                    refreshFloatingOrSplitMode(act, st);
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
                            st.fullscreenDecorFitsDisabled = false;
                            st.fullscreenBehaviorSet = false;
                            st.fullscreenStatusBarHidden = false;
                            st.tsbDecorFitsDisabled = false;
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

    static void refreshFloatingOrSplitMode(Activity activity, ActivityState state) {
        if (activity == null || state == null) {
            return;
        }
        boolean floating = false;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInMultiWindowMode()) {
                floating = true;
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity.isInPictureInPictureMode()) {
                floating = true;
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed checking multi-window/PiP mode: " + e.getMessage());
        }
        state.floatingOrSplitCached = floating;
        state.floatingOrSplitInitialized = true;
    }

    static boolean isFloatingOrSplitMode(Activity activity) {
        if (activity == null) {
            return false;
        }
        ActivityState state;
        synchronized (STATES) {
            state = STATES.get(activity);
        }
        if (state != null) {
            if (!state.floatingOrSplitInitialized) {
                refreshFloatingOrSplitMode(activity, state);
            }
            return state.floatingOrSplitCached;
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
        cancelPostLaunchSettle(state);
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
        YouTubeAddonSettings.ensureRegisteredAndListening();
        if (glassBlurEnabled) {
            YouTubeGlassBlurHelper.ensureGlassBlurPrefLoaded(activity);
        }

        final ActivityState state = getState(activity);
        if (isFullscreenBlackBarActive(activity)) {
            configureWindow(activity, state);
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
                refreshFloatingOrSplitMode(act, state);
                if (isFullscreenBlackBarActive(act)) {
                    state.fullscreenStatusBarHidden = false;
                    configureWindow(act, state);
                    installInsetStrippers(act, state);
                    cleanRootTopInsets(act, state);
                } else if (removeTopBlackBarEnabled && YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
                    restoreFullscreenWindowState(act, state);
                }
                if (transparentStatusBarEnabled && YouTubeAddonSettings.TSB_ENABLED.get()) {
                    state.tsbLayoutDirty = true;
                    YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(act, decor, state);
                }
                if (homeScrollToolbarEnabled && YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get()) {
                    YouTubeScrollToolbarHelper.attachAndSyncAllAppBars(act, state);
                }
                if (navIconShadowEnabled && YouTubeAddonSettings.NAV_ICON_SHADOW_ENABLED.get()) {
                    YouTubeNavIconShadowHelper.syncNavBarFromDecor(decor, state);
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
                    refreshFloatingOrSplitMode(act, state);
                    state.tsbLayoutDirty = true;
                    applyEventDrivenFixes(act, state);
                }
            };
            vto.addOnWindowFocusChangeListener(state.focusChangeListener);
        }

        state.decorListenersInstalled = true;
    }

    private static void schedulePostLaunchSettle(Activity activity, final ActivityState state) {
        if (state.postLaunchSettleScheduled || activity == null) {
            return;
        }
        state.postLaunchSettleScheduled = true;
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final long[] delaysMs = {250L, 700L, 1400L, 2200L};
        Runnable[] tasks = new Runnable[delaysMs.length];
        for (int i = 0; i < delaysMs.length; i++) {
            Runnable r = new Runnable() {
                @Override
                public void run() {
                    Activity act = actRef.get();
                    if (act == null || act.isFinishing() || act.isDestroyed()) {
                        return;
                    }
                    if (isFullscreenBlackBarActive(act)) {
                        configureWindow(act, state);
                        cleanRootTopInsets(act, state);
                    }
                    if (homeScrollToolbarEnabled && YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get()) {
                        YouTubeScrollToolbarHelper.attachAndSyncAllAppBars(act, state);
                    }
                }
            };
            tasks[i] = r;
            MAIN_HANDLER.postDelayed(r, delaysMs[i]);
        }
        state.postLaunchSettleRunnables = tasks;
    }

    private static void cancelPostLaunchSettle(ActivityState state) {
        if (state == null || state.postLaunchSettleRunnables == null) {
            return;
        }
        Runnable[] tasks = state.postLaunchSettleRunnables;
        state.postLaunchSettleRunnables = null;
        for (int i = 0; i < tasks.length; i++) {
            if (tasks[i] != null) {
                MAIN_HANDLER.removeCallbacks(tasks[i]);
            }
        }
    }

    private static void applyEventDrivenFixes(Activity activity, final ActivityState state) {
        Window window = activity.getWindow();
        final View decor = window != null ? window.getDecorView() : null;

        boolean fullscreenActive = isFullscreenBlackBarActive(activity);
        if (fullscreenActive) {
            configureWindow(activity, state);
            installInsetStrippers(activity, state);
            cleanRootTopInsets(activity, state);
        }

        boolean tsbActive = transparentStatusBarEnabled && YouTubeAddonSettings.TSB_ENABLED.get();
        if (tsbActive && decor != null) {
            state.tsbLayoutDirty = true;
            YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(activity, decor, state);
        }

        if (navIconShadowEnabled && YouTubeAddonSettings.NAV_ICON_SHADOW_ENABLED.get() && decor != null) {
            YouTubeNavIconShadowHelper.syncNavBarFromDecor(decor, state);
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

        // Bounded post-launch settle passes catch lazily-bound tablet Home AppBar children
        // and deferred status-bar spacers without attaching a scroll-firing global layout listener.
        if (scrollActive || fullscreenActive) {
            schedulePostLaunchSettle(activity, state);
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
                    if (navIconShadowEnabled && YouTubeAddonSettings.NAV_ICON_SHADOW_ENABLED.get()) {
                        YouTubeNavIconShadowHelper.syncNavBarFromDecor(decor, state);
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

    private static boolean isStatusBarCurrentlyVisible(Window window) {
        if (Build.VERSION.SDK_INT < 30 || window == null) {
            return false;
        }
        try {
            View decor = window.peekDecorView();
            WindowInsets rootInsets = decor != null ? decor.getRootWindowInsets() : null;
            return rootInsets != null && rootInsets.isVisible(WindowInsets.Type.statusBars());
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "Failed checking status bar visibility: " + e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    private static void configureWindow(Activity activity, ActivityState state) {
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
                if (Build.VERSION.SDK_INT >= 28) {
                    int desiredCutout = desiredCutoutMode();
                    if (lp.layoutInDisplayCutoutMode != desiredCutout) {
                        lp.layoutInDisplayCutoutMode = desiredCutout;
                        attrsChanged = true;
                    }
                }
                if ((lp.flags & WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN) != 0) {
                    lp.flags &= ~WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN;
                    attrsChanged = true;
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
            if (!state.fullscreenDecorFitsDisabled) {
                try {
                    window.setDecorFitsSystemWindows(false);
                    state.fullscreenDecorFitsDisabled = true;
                } catch (RuntimeException e) {
                    Logger.printDebug(() -> "Failed setting decorFitsSystemWindows: " + e.getMessage());
                }
            }
            try {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    if (!state.fullscreenBehaviorSet) {
                        controller.setSystemBarsBehavior(
                                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        );
                        state.fullscreenBehaviorSet = true;
                    }
                    if (!state.fullscreenStatusBarHidden || isStatusBarCurrentlyVisible(window)) {
                        controller.hide(WindowInsets.Type.statusBars());
                        state.fullscreenStatusBarHidden = true;
                    }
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
        if (!isFullscreenBlackBarActive(activity) || state.insetStrippersInstalled) {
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
            state.insetStrippersInstalled = true;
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
        InsetsCacheEntry cached = lastStrippedInsetsCache;
        if (cached != null && (cached.raw == insets || cached.stripped == insets)) {
            return cached.stripped;
        }
        WindowInsets result = insets;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                DisplayCutout cutout = insets.getDisplayCutout();
                boolean hasTopOnlyCutout = cutout != null
                        && cutout.getSafeInsetTop() > 0
                        && cutout.getSafeInsetLeft() == 0
                        && cutout.getSafeInsetRight() == 0
                        && cutout.getSafeInsetBottom() == 0;
                boolean needsStrip = hasTopOnlyCutout
                        || insets.isVisible(WindowInsets.Type.statusBars())
                        || insets.getInsets(WindowInsets.Type.statusBars()).top != 0
                        || insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top != 0
                        || insets.getInsets(WindowInsets.Type.displayCutout()).top != 0
                        || insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top != 0
                        || insets.getInsets(WindowInsets.Type.tappableElement()).top != 0
                        || insets.getInsetsIgnoringVisibility(WindowInsets.Type.tappableElement()).top != 0
                        || insets.getInsets(WindowInsets.Type.captionBar()).top != 0
                        || insets.getInsetsIgnoringVisibility(WindowInsets.Type.captionBar()).top != 0
                        || insets.getInsets(WindowInsets.Type.systemGestures()).top != 0
                        || insets.getInsets(WindowInsets.Type.mandatorySystemGestures()).top != 0;
                if (!needsStrip) {
                    lastStrippedInsetsCache = new InsetsCacheEntry(insets, insets);
                    return insets;
                }

                WindowInsets.Builder builder = new WindowInsets.Builder(insets);

                zeroTypeTop(builder, insets, WindowInsets.Type.statusBars(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.displayCutout(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.tappableElement(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.captionBar(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.systemGestures(), false);
                zeroTypeTop(builder, insets, WindowInsets.Type.mandatorySystemGestures(), false);
                try {
                    builder.setVisible(WindowInsets.Type.statusBars(), false);
                } catch (RuntimeException e) {
                    Logger.printDebug(() -> "Failed marking statusBars invisible: " + e.getMessage());
                }

                if (hasTopOnlyCutout) {
                    try {
                        builder.setDisplayCutout(null);
                    } catch (RuntimeException e) {
                        Logger.printDebug(() -> "Failed clearing display cutout: " + e.getMessage());
                    }
                }

                result = builder.build();
                lastStrippedInsetsCache = new InsetsCacheEntry(insets, result);
                return result;
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Failed stripping API 30+ top insets: " + e.getMessage());
            }
        } else if (Build.VERSION.SDK_INT == 29) {
            try {
                Insets sys = insets.getSystemWindowInsets();
                Insets stable = insets.getStableInsets();
                Insets tappable = insets.getTappableElementInsets();
                Insets mandatory = insets.getMandatorySystemGestureInsets();
                DisplayCutout cutout = insets.getDisplayCutout();
                boolean hasTopOnlyCutout = cutout != null
                        && cutout.getSafeInsetTop() > 0
                        && cutout.getSafeInsetLeft() == 0
                        && cutout.getSafeInsetRight() == 0
                        && cutout.getSafeInsetBottom() == 0;
                if (sys.top == 0 && stable.top == 0 && tappable.top == 0
                        && mandatory.top == 0 && !hasTopOnlyCutout) {
                    lastStrippedInsetsCache = new InsetsCacheEntry(insets, insets);
                    return insets;
                }
                WindowInsets.Builder builder = new WindowInsets.Builder(insets);
                if (sys.top != 0) {
                    builder.setSystemWindowInsets(Insets.of(sys.left, 0, sys.right, sys.bottom));
                }
                if (stable.top != 0) {
                    builder.setStableInsets(Insets.of(stable.left, 0, stable.right, stable.bottom));
                }
                if (tappable.top != 0) {
                    builder.setTappableElementInsets(Insets.of(tappable.left, 0, tappable.right, tappable.bottom));
                }
                if (mandatory.top != 0) {
                    builder.setMandatorySystemGestureInsets(Insets.of(mandatory.left, 0, mandatory.right, mandatory.bottom));
                }
                if (hasTopOnlyCutout) {
                    builder.setDisplayCutout(null);
                }
                result = builder.build();
                lastStrippedInsetsCache = new InsetsCacheEntry(insets, result);
                return result;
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

        for (int i = 0; i < watchContainerIds.length; i++) {
            View v = decor.findViewById(watchContainerIds[i]);
            if (v != null) {
                clearSmallTopInsetOnView(v, topBandPx);
            }
        }

        if (YouTubeAddonSettings.FULLSCREEN_COLLAPSE_SCRIM.get()) {
            for (int i = 0; i < statusBarSpacerIds.length; i++) {
                View spacer = decor.findViewById(statusBarSpacerIds[i]);
                if (spacer != null) {
                    collapseSpacerView(spacer, topBandPx);
                }
            }
            int decorW = decor.getWidth();
            if (decorW > 0) {
                int[] loc = new int[2];
                decor.getLocationOnScreen(loc);
                int decorTop = loc[1];
                int sbH = cachedStatusBarHeightPx >= 0
                        ? cachedStatusBarHeightPx
                        : readStatusBarHeightPx(activity.getResources());
                int minSpacerH = Math.max(dpToPx(activity.getResources(), 16), sbH / 2);
                int topTolerance = dpToPx(activity.getResources(), 2);
                collapseUnnamedTopBlackSpacers(
                        decor, sysStatusBg, decorTop, decorW, minSpacerH, topBandPx, topTolerance, loc, 0);
            }
        }
    }

    private static void collapseUnnamedTopBlackSpacers(
            View view,
            View sysStatusBg,
            int decorTop,
            int decorW,
            int minSpacerH,
            int maxSpacerH,
            int topTolerance,
            int[] loc,
            int depth
    ) {
        if (view == null || depth > 5 || view.getVisibility() != View.VISIBLE) {
            return;
        }
        if (YouTubeScrollToolbarHelper.isAppBarLayoutClass(view)
                || view.getClass().getName().contains("Toolbar")) {
            return;
        }
        if (view != sysStatusBg && view.getClass() == View.class) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w >= (int) (decorW * 0.90f) && h >= minSpacerH && h <= maxSpacerH) {
                view.getLocationOnScreen(loc);
                if (loc[1] - decorTop <= topTolerance) {
                    Drawable bg = view.getBackground();
                    if (bg instanceof ColorDrawable) {
                        int color = ((ColorDrawable) bg).getColor();
                        if (Color.alpha(color) >= 200
                                && Color.red(color) <= 40
                                && Color.green(color) <= 40
                                && Color.blue(color) <= 40) {
                            collapseSpacerView(view, maxSpacerH);
                            return;
                        }
                    }
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                collapseUnnamedTopBlackSpacers(
                        vg.getChildAt(i), sysStatusBg, decorTop, decorW, minSpacerH, maxSpacerH, topTolerance, loc, depth + 1);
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
        if (sb > 0) {
            return sb + dpToPx(res, 6);
        }
        return dpToPx(res, 36);
    }

    static int dpToPx(Resources res, int dp) {
        if (res == null) {
            return dp * 2;
        }
        return Math.round(dp * res.getDisplayMetrics().density);
    }
}
