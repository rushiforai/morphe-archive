package app.morphe.extension.brave.patches.hidestatusbar;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.WindowMetrics;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Hides the Android status bar across Brave Browser activities (phones and tablets, portrait and
 * landscape) while keeping the navigation bar and IME keyboard intact. Intercepts Window,
 * WindowInsetsController, and WindowInsets (including Chromium's InsetObserver and
 * EdgeToEdgeLayoutCoordinator) so Brave reclaims the full top area with zero black bar or gap.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class BraveHideStatusBarHelper {

    private static final String LOG_TAG = "BraveHideStatusBar";

    private static final String CUTOUT_ALWAYS = "always";
    private static final String CUTOUT_SHORT_EDGES = "short_edges";
    private static final String CUTOUT_DEFAULT = "default";

    private static final String EXTRA_WEBAPP_DISPLAY_MODE =
            "org.chromium.chrome.browser.webapp_display_mode";
    private static final String EXTRA_WEBAPP_URL =
            "org.chromium.chrome.browser.webapp_url";
    private static final String EXTRA_WEBAPP_ID =
            "org.chromium.chrome.browser.webapp_id";
    private static final String ACTION_START_WEBAPP =
            "com.google.android.apps.chrome.webapps.WebappManager.ACTION_START_WEBAPP";
    private static final String ACTION_START_SECURE_WEBAPP =
            "org.chromium.chrome.browser.webapps.WebappManager.ACTION_START_SECURE_WEBAPP";

    private static final int DISPLAY_MODE_UNDEFINED = 0;
    private static final int DISPLAY_MODE_BROWSER = 1;
    private static final int DISPLAY_MODE_MINIMAL_UI = 2;
    private static final int DISPLAY_MODE_STANDALONE = 3;
    private static final int DISPLAY_MODE_FULLSCREEN = 4;

    private static final long ENFORCE_DEBOUNCE_MS = 120L;
    private static final long[] SETTLE_DELAYS_MS = {150L, 450L, 1000L};
    private static final int TOP_BAND_EXTRA_DP = 8;
    private static final int FALLBACK_TOP_BAND_DP = 40;
    private static final int MAX_CONTEXT_HOPS = 10;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final WeakHashMap<Window, WindowGuard> GUARDS = new WeakHashMap<>();
    private static final WeakHashMap<Window, WeakReference<Activity>> WINDOW_TO_ACTIVITY =
            new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> WRAPPED_INSET_VIEWS = new WeakHashMap<>();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static volatile int cachedStatusBarHeightPx = -1;
    private static volatile InsetsCacheEntry lastStrippedInsetsCache;

    private static final class InsetsCacheEntry {
        final WindowInsets raw;
        final WindowInsets stripped;
        final boolean stripCutout;
        final boolean stripCaptionBar;

        InsetsCacheEntry(
                WindowInsets raw,
                WindowInsets stripped,
                boolean stripCutout,
                boolean stripCaptionBar) {
            this.raw = raw;
            this.stripped = stripped;
            this.stripCutout = stripCutout;
            this.stripCaptionBar = stripCaptionBar;
        }
    }

    private BraveHideStatusBarHelper() {
    }

    // Patched at build time by BraveHideStatusBarPatch via returnEarly(...).
    private static boolean defaultEnabled() {
        return true;
    }

    // Patched at build time by BraveHideStatusBarPatch via returnEarly(...).
    private static String cutoutMode() {
        return CUTOUT_ALWAYS;
    }

    // Patched at build time by BraveHideStatusBarPatch via returnEarly(...).
    private static boolean reclaimTopSpace() {
        return true;
    }

    // Patched at build time by BraveHideStatusBarPatch via returnEarly(...).
    private static boolean hideInCustomTabs() {
        return true;
    }

    // Patched at build time by BraveHideStatusBarPatch via returnEarly(...).
    private static boolean hideInSettings() {
        return true;
    }

    // Patched at build time by BraveHideStatusBarPatch via returnEarly(...).
    private static boolean hideShortcutTopBar() {
        return true;
    }

    // -------------------------------------------------------------------------
    // Lifecycle entry points
    // -------------------------------------------------------------------------

    /**
     * Injection point: called from Brave's Application.onCreate().
     */
    public static void install(@Nullable Context context) {
        if ((!defaultEnabled() && !hideShortcutTopBar()) || context == null) {
            return;
        }
        try {
            Context appContext = context.getApplicationContext();
            if (!(appContext instanceof Application)) {
                return;
            }
            if (!INSTALLED.compareAndSet(false, true)) {
                return;
            }
            Application application = (Application) appContext;
            application.registerActivityLifecycleCallbacks(new StatusBarLifecycleCallbacks());
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "install failure", ex);
        }
    }

    /**
     * Injection point: called at the start of Webapp / Activity onCreate(Bundle) (before
     * Chromium reads the shortcut Intent extras) to force standalone display mode on shortcuts.
     */
    public static void onActivityBeforeCreate(@Nullable Activity activity) {
        if (!hideShortcutTopBar() || activity == null) {
            return;
        }
        try {
            Intent intent = activity.getIntent();
            if (isWebappShortcutActivity(activity, intent)) {
                prepareShortcutIntent(intent);
            }
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "onActivityBeforeCreate failure", ex);
        }
    }

    /**
     * Injection point: called at the start of Webapp / Activity onNewIntent(Intent) to keep
     * relaunched shortcuts in standalone display mode.
     */
    public static void onActivityNewIntent(@Nullable Activity activity, @Nullable Intent intent) {
        if (!hideShortcutTopBar() || activity == null || intent == null) {
            return;
        }
        try {
            if (isWebappShortcutActivity(activity, intent)) {
                prepareShortcutIntent(intent);
            }
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "onActivityNewIntent failure", ex);
        }
    }

    /**
     * Injection point: called from WebappIntentDataProviderFactory.create(Intent),
     * onActivityNewIntent(Activity, Intent), and onActivityBeforeCreate(Activity).
     * Forces DisplayMode.STANDALONE (3) so Chromium hides the minimal-ui shortcut top bar natively
     * with zero blank space or touch offset.
     */
    public static void prepareShortcutIntent(@Nullable Intent intent) {
        if (!hideShortcutTopBar() || intent == null) {
            return;
        }
        try {
            final int currentMode = intent.getIntExtra(
                    EXTRA_WEBAPP_DISPLAY_MODE, DISPLAY_MODE_UNDEFINED);
            if (currentMode != DISPLAY_MODE_FULLSCREEN) {
                intent.putExtra(EXTRA_WEBAPP_DISPLAY_MODE, DISPLAY_MODE_STANDALONE);
            }
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "prepareShortcutIntent failure", ex);
        }
    }

    /**
     * Injection point: normalizes WebAPK manifest display modes (minimal-ui / browser -> standalone)
     * so installed shortcut WebAPKs also hide the top bar natively.
     */
    public static int normalizeWebappDisplayMode(int displayMode) {
        if (!hideShortcutTopBar()) {
            return displayMode;
        }
        if (displayMode == DISPLAY_MODE_BROWSER || displayMode == DISPLAY_MODE_MINIMAL_UI) {
            return DISPLAY_MODE_STANDALONE;
        }
        return displayMode;
    }

    private static boolean isWebappShortcutActivity(Activity activity, @Nullable Intent intent) {
        String className = activity.getClass().getName();
        if (className.contains("Webapp") || className.contains("WebApk")) {
            return true;
        }
        if (intent == null) {
            return false;
        }
        String action = intent.getAction();
        if (ACTION_START_WEBAPP.equals(action) || ACTION_START_SECURE_WEBAPP.equals(action)) {
            return true;
        }
        try {
            return intent.hasExtra(EXTRA_WEBAPP_DISPLAY_MODE)
                    || intent.hasExtra(EXTRA_WEBAPP_URL)
                    || intent.hasExtra(EXTRA_WEBAPP_ID);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /**
     * Injection point: called from Brave's ChromeTabbedActivity / BraveActivity / ChromeActivity
     * onCreate(Bundle) as a belt-and-suspenders entry point.
     */
    public static void onActivityReady(@Nullable Activity activity) {
        if ((!defaultEnabled() && !hideShortcutTopBar()) || activity == null) {
            return;
        }
        try {
            install(activity.getApplicationContext());
            if (defaultEnabled()) {
                recordActivity(activity);
                scheduleAttachAndApply(activity);
            }
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "onActivityReady failure", ex);
        }
    }

    // -------------------------------------------------------------------------
    // Framework call-site hooks (version-independent across all Brave builds)
    // -------------------------------------------------------------------------

    /**
     * Redirects Window.setDecorFitsSystemWindows(boolean) so Brave cannot re-enable system top
     * window fitting while top-space reclaiming is active.
     */
    public static void setDecorFitsSystemWindows(@Nullable Window window, boolean decorFits) {
        if (window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        try {
            if (reclaimTopSpace() && isActiveForWindow(window)) {
                window.setDecorFitsSystemWindows(false);
                return;
            }
            window.setDecorFitsSystemWindows(decorFits);
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "setDecorFitsSystemWindows failure", ex);
            try {
                window.setDecorFitsSystemWindows(decorFits);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects Window.setAttributes(LayoutParams) so Brave cannot reset display cutout mode
     * back to DEFAULT or re-enable FLAG_FORCE_NOT_FULLSCREEN.
     */
    public static void setWindowAttributes(
            @Nullable Window window, @Nullable WindowManager.LayoutParams lp) {
        if (window == null) {
            return;
        }
        try {
            if (lp != null && isActiveForWindow(window)) {
                if (!CUTOUT_DEFAULT.equals(cutoutMode())) {
                    lp.layoutInDisplayCutoutMode = resolveCutoutModeInt();
                }
                lp.flags &= ~WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN;
            }
            window.setAttributes(lp);
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "setWindowAttributes failure", ex);
            try {
                window.setAttributes(lp);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects Window.setStatusBarColor(int) so Brave cannot paint a solid status-bar strip.
     */
    public static void setStatusBarColor(@Nullable Window window, int color) {
        if (window == null) {
            return;
        }
        try {
            if (isActiveForWindow(window)) {
                window.setStatusBarColor(Color.TRANSPARENT);
                return;
            }
            window.setStatusBarColor(color);
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "setStatusBarColor failure", ex);
            try {
                window.setStatusBarColor(color);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects Window.setStatusBarContrastEnforced(boolean) so Android does not draw a scrim.
     */
    public static void setStatusBarContrastEnforced(@Nullable Window window, boolean enforced) {
        if (window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        try {
            if (isActiveForWindow(window)) {
                window.setStatusBarContrastEnforced(false);
                return;
            }
            window.setStatusBarContrastEnforced(enforced);
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "setStatusBarContrastEnforced failure", ex);
            try {
                window.setStatusBarContrastEnforced(enforced);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects WindowInsetsController.show(int) so Brave/Chromium cannot re-show the status bar
     * (e.g. when exiting HTML5 fullscreen video), while allowing navigationBars and IME normally.
     */
    public static void showWindowInsets(@Nullable WindowInsetsController controller, int types) {
        if (controller == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        try {
            if ((types & WindowInsets.Type.statusBars()) != 0 && isCurrentActivityActive()) {
                final int remaining = types & ~WindowInsets.Type.statusBars();
                if (remaining != 0) {
                    controller.show(remaining);
                }
                return;
            }
            controller.show(types);
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "showWindowInsets failure", ex);
            try {
                controller.show(types);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects View.setSystemUiVisibility(int) on legacy Android 9-10 so Brave cannot clear
     * fullscreen status-bar flags without disturbing navigation-bar flags.
     */
    public static void setSystemUiVisibility(@Nullable View view, int visibility) {
        if (view == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R && isActiveForView(view)) {
                final int enforced = visibility
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                if (view.getSystemUiVisibility() != enforced) {
                    view.setSystemUiVisibility(enforced);
                }
                return;
            }
            if (view.getSystemUiVisibility() != visibility) {
                view.setSystemUiVisibility(visibility);
            }
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "setSystemUiVisibility failure", ex);
            try {
                view.setSystemUiVisibility(visibility);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects View.setOnApplyWindowInsetsListener(...) so Chromium's InsetObserver and
     * EdgeToEdgeLayoutCoordinator receive stripped top status-bar / cutout / caption insets
     * synchronously before laying out or painting top padding.
     */
    public static void setOnApplyWindowInsetsListener(
            @Nullable View view, @Nullable View.OnApplyWindowInsetsListener listener) {
        if (view == null) {
            return;
        }
        try {
            if (!defaultEnabled() || !reclaimTopSpace()) {
                view.setOnApplyWindowInsetsListener(listener);
                return;
            }
            if (listener == null) {
                synchronized (WRAPPED_INSET_VIEWS) {
                    WRAPPED_INSET_VIEWS.remove(view);
                }
                view.setOnApplyWindowInsetsListener(null);
                return;
            }
            View.OnApplyWindowInsetsListener wrapped = listener instanceof StripTopInsetsListener
                    ? listener
                    : new StripTopInsetsListener(listener);
            synchronized (WRAPPED_INSET_VIEWS) {
                WRAPPED_INSET_VIEWS.put(view, Boolean.TRUE);
            }
            view.setOnApplyWindowInsetsListener(wrapped);
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "setOnApplyWindowInsetsListener failure", ex);
            try {
                view.setOnApplyWindowInsetsListener(listener);
            } catch (RuntimeException ignored) {
            }
        }
    }

    /**
     * Redirects View.getRootWindowInsets() so Chromium's InsetObserver constructor and root views
     * see zero top status-bar / cutout / caption insets immediately on cold start.
     */
    @Nullable
    public static WindowInsets getRootWindowInsets(@Nullable View view) {
        if (view == null) {
            return null;
        }
        try {
            WindowInsets insets = view.getRootWindowInsets();
            if (insets != null && reclaimTopSpace() && isActiveForView(view)) {
                return stripTopWindowInsets(insets, resolveActivityForView(view));
            }
            return insets;
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "getRootWindowInsets failure", ex);
            return view.getRootWindowInsets();
        }
    }

    /**
     * Redirects WindowMetrics.getWindowInsets() (used on Android 11+ tablets and desktop windowing)
     * to strip top status-bar / cutout / caption insets while preserving bottom nav and IME insets.
     */
    @Nullable
    public static WindowInsets getWindowMetricsInsets(@Nullable WindowMetrics metrics) {
        if (metrics == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return null;
        }
        try {
            WindowInsets insets = metrics.getWindowInsets();
            if (insets != null && reclaimTopSpace() && isCurrentActivityActive()) {
                return stripTopWindowInsets(insets, currentActivityRef.get());
            }
            return insets;
        } catch (Throwable ex) {
            Log.e(LOG_TAG, "getWindowMetricsInsets failure", ex);
            return metrics.getWindowInsets();
        }
    }

    // -------------------------------------------------------------------------
    // Activity / Window tracking and eligibility
    // -------------------------------------------------------------------------

    private static void recordActivity(Activity activity) {
        currentActivityRef = new WeakReference<>(activity);
        Window window = activity.getWindow();
        if (window != null) {
            synchronized (WINDOW_TO_ACTIVITY) {
                WINDOW_TO_ACTIVITY.put(window, new WeakReference<>(activity));
            }
        }
        if (cachedStatusBarHeightPx < 0) {
            cachedStatusBarHeightPx = readStatusBarHeightPx(activity.getResources());
        }
    }

    private static boolean shouldApplyToActivity(@Nullable Activity activity) {
        if (!defaultEnabled() || activity == null) {
            return false;
        }
        if (activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        if (activity.isInPictureInPictureMode()) {
            return false;
        }
        String className = activity.getClass().getName();
        if (!hideInCustomTabs() && className.contains("CustomTab")) {
            return false;
        }
        if (!hideInSettings()
                && (className.contains("SettingsActivity") || className.contains("Preferences"))) {
            return false;
        }
        return true;
    }

    private static boolean isCurrentActivityActive() {
        return shouldApplyToActivity(currentActivityRef.get());
    }

    private static boolean isActiveForWindow(@Nullable Window window) {
        if (!defaultEnabled() || window == null) {
            return false;
        }
        Activity activity = null;
        synchronized (WINDOW_TO_ACTIVITY) {
            WeakReference<Activity> ref = WINDOW_TO_ACTIVITY.get(window);
            if (ref != null) {
                activity = ref.get();
            }
        }
        if (activity != null) {
            return shouldApplyToActivity(activity);
        }
        Activity current = currentActivityRef.get();
        if (current != null && current.getWindow() == window) {
            return shouldApplyToActivity(current);
        }
        // Check context attached to the Window if lifecycle callback has not mapped it yet.
        Activity fromCtx = extractActivity(window.getContext());
        if (fromCtx != null) {
            synchronized (WINDOW_TO_ACTIVITY) {
                WINDOW_TO_ACTIVITY.put(window, new WeakReference<>(fromCtx));
            }
            return shouldApplyToActivity(fromCtx);
        }
        return false;
    }

    @Nullable
    private static Activity resolveActivityForView(@Nullable View view) {
        if (view == null) {
            return currentActivityRef.get();
        }
        Activity fromCtx = extractActivity(view.getContext());
        if (fromCtx != null) {
            return fromCtx;
        }
        Activity current = currentActivityRef.get();
        if (current != null) {
            Window w = current.getWindow();
            View decor = w != null ? w.peekDecorView() : null;
            if (decor != null && view.getRootView() == decor) {
                return current;
            }
        }
        return null;
    }

    private static boolean isActiveForView(@Nullable View view) {
        if (!defaultEnabled() || view == null) {
            return false;
        }
        Activity activity = resolveActivityForView(view);
        if (activity != null) {
            return shouldApplyToActivity(activity);
        }
        return false;
    }

    @Nullable
    private static Activity extractActivity(@Nullable Context context) {
        Context cur = context;
        int hops = 0;
        while (cur instanceof ContextWrapper && hops < MAX_CONTEXT_HOPS) {
            if (cur instanceof Activity) {
                return (Activity) cur;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
            hops++;
        }
        return cur instanceof Activity ? (Activity) cur : null;
    }

    // -------------------------------------------------------------------------
    // Window & top-inset enforcement
    // -------------------------------------------------------------------------

    private static void scheduleAttachAndApply(Activity activity) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            attachAndApply(activity);
        } else {
            WeakReference<Activity> ref = new WeakReference<>(activity);
            MAIN_HANDLER.post(() -> {
                Activity target = ref.get();
                if (target != null) {
                    attachAndApply(target);
                }
            });
        }
    }

    private static void attachAndApply(Activity activity) {
        recordActivity(activity);
        if (!shouldApplyToActivity(activity)) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        applyToWindow(activity, window, true);

        WindowGuard guard = GUARDS.get(window);
        if (guard == null) {
            guard = new WindowGuard(activity, window);
            GUARDS.put(window, guard);
            guard.attach();
        }

        // Run a pass right after Brave finishes inflating its root layout and EdgeToEdgeBaseLayout.
        View decorView = window.peekDecorView();
        if (decorView != null) {
            WeakReference<Activity> activityRef = new WeakReference<>(activity);
            decorView.post(() -> {
                Activity current = activityRef.get();
                if (current != null && shouldApplyToActivity(current)) {
                    Window w = current.getWindow();
                    if (w != null) {
                        applyToWindow(current, w, true);
                    }
                }
            });
        }
    }

    private static void detachWindow(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        synchronized (WINDOW_TO_ACTIVITY) {
            WINDOW_TO_ACTIVITY.remove(window);
        }
        WindowGuard guard = GUARDS.remove(window);
        if (guard != null) {
            guard.detach();
        }
    }

    private static void applyToWindow(Activity activity, Window window, boolean requestInsets) {
        if (!shouldApplyToActivity(activity)) {
            return;
        }
        View decorView = window.getDecorView();
        if (decorView == null) {
            return;
        }

        applyDisplayCutoutMode(window);
        applyTransparentStatusBarScrim(window);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            applyHideStatusBarApi30(window);
        } else {
            applyHideStatusBarLegacy(window, decorView);
        }

        if (reclaimTopSpace()) {
            ensureRootInsetStrippers(decorView);
            cleanRootTopInsets(activity, decorView);
            if (requestInsets) {
                try {
                    decorView.requestApplyInsets();
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private static int resolveCutoutModeInt() {
        String mode = cutoutMode();
        if (CUTOUT_SHORT_EDGES.equals(mode)) {
            return WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
        return WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
    }

    private static void applyDisplayCutoutMode(Window window) {
        if (CUTOUT_DEFAULT.equals(cutoutMode())) {
            return;
        }
        final int desiredCutoutMode = resolveCutoutModeInt();
        WindowManager.LayoutParams lp = window.getAttributes();
        if (lp != null && lp.layoutInDisplayCutoutMode != desiredCutoutMode) {
            lp.layoutInDisplayCutoutMode = desiredCutoutMode;
            window.setAttributes(lp);
        }
    }

    private static void applyTransparentStatusBarScrim(Window window) {
        if (window.getStatusBarColor() != Color.TRANSPARENT) {
            window.setStatusBarColor(Color.TRANSPARENT);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && window.isStatusBarContrastEnforced()) {
            window.setStatusBarContrastEnforced(false);
        }
    }

    private static void applyHideStatusBarApi30(Window window) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        WindowManager.LayoutParams lp = window.getAttributes();
        if (lp != null && (lp.flags & WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN) != 0) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
        }
        if (reclaimTopSpace()) {
            window.setDecorFitsSystemWindows(false);
        }
        WindowInsetsController controller = window.getInsetsController();
        if (controller != null) {
            controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            controller.hide(WindowInsets.Type.statusBars());
        }
    }

    private static void applyHideStatusBarLegacy(Window window, View decorView) {
        WindowManager.LayoutParams lp = window.getAttributes();
        if (lp != null) {
            if ((lp.flags & WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN) != 0) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
            }
            if ((lp.flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) == 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            }
        }
        final int currentVis = decorView.getSystemUiVisibility();
        final int desiredVis = currentVis
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        if (desiredVis != currentVis) {
            decorView.setSystemUiVisibility(desiredVis);
        }
    }

    private static void ensureRootInsetStrippers(View decorView) {
        attachFallbackStripperIfUnwrapped(decorView);
        View content = decorView.findViewById(android.R.id.content);
        if (content != null) {
            attachFallbackStripperIfUnwrapped(content);
        }
    }

    private static void attachFallbackStripperIfUnwrapped(View view) {
        synchronized (WRAPPED_INSET_VIEWS) {
            if (WRAPPED_INSET_VIEWS.containsKey(view)) {
                return;
            }
            WRAPPED_INSET_VIEWS.put(view, Boolean.TRUE);
        }
        view.setOnApplyWindowInsetsListener(new StripTopInsetsListener(null));
    }

    private static WindowInsets stripTopWindowInsets(
            WindowInsets insets, @Nullable Activity activity) {
        if (insets == null) {
            return null;
        }
        final boolean stripCutout = !CUTOUT_DEFAULT.equals(cutoutMode());
        // Preserve system caption bar only if the user put Brave into split-screen / freeform mode.
        final boolean stripCaptionBar = activity == null || !activity.isInMultiWindowMode();

        InsetsCacheEntry cached = lastStrippedInsetsCache;
        if (cached != null
                && cached.stripCutout == stripCutout
                && cached.stripCaptionBar == stripCaptionBar
                && (cached.raw == insets || cached.stripped == insets)) {
            return cached.stripped;
        }

        WindowInsets result = insets;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                DisplayCutout cutout = insets.getDisplayCutout();
                final boolean hasTopOnlyCutout = stripCutout
                        && cutout != null
                        && cutout.getSafeInsetTop() > 0
                        && cutout.getSafeInsetLeft() == 0
                        && cutout.getSafeInsetRight() == 0
                        && cutout.getSafeInsetBottom() == 0;

                final boolean needsStrip = hasTopOnlyCutout
                        || insets.isVisible(WindowInsets.Type.statusBars())
                        || insets.getInsets(WindowInsets.Type.statusBars()).top != 0
                        || insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top != 0
                        || insets.getInsets(WindowInsets.Type.tappableElement()).top != 0
                        || insets.getInsetsIgnoringVisibility(WindowInsets.Type.tappableElement()).top != 0
                        || insets.getInsets(WindowInsets.Type.systemGestures()).top != 0
                        || insets.getInsets(WindowInsets.Type.mandatorySystemGestures()).top != 0
                        || (stripCutout && (
                                insets.getInsets(WindowInsets.Type.displayCutout()).top != 0
                                || insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top != 0))
                        || (stripCaptionBar && (
                                insets.getInsets(WindowInsets.Type.captionBar()).top != 0
                                || insets.getInsetsIgnoringVisibility(WindowInsets.Type.captionBar()).top != 0));

                if (!needsStrip) {
                    lastStrippedInsetsCache = new InsetsCacheEntry(
                            insets, insets, stripCutout, stripCaptionBar);
                    return insets;
                }

                WindowInsets.Builder builder = new WindowInsets.Builder(insets);
                zeroTypeTop(builder, insets, WindowInsets.Type.statusBars(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.tappableElement(), true);
                zeroTypeTop(builder, insets, WindowInsets.Type.systemGestures(), false);
                zeroTypeTop(builder, insets, WindowInsets.Type.mandatorySystemGestures(), false);
                if (stripCutout) {
                    zeroTypeTop(builder, insets, WindowInsets.Type.displayCutout(), true);
                }
                if (stripCaptionBar) {
                    zeroTypeTop(builder, insets, WindowInsets.Type.captionBar(), true);
                }
                try {
                    builder.setVisible(WindowInsets.Type.statusBars(), false);
                } catch (RuntimeException ignored) {
                }
                if (hasTopOnlyCutout) {
                    try {
                        builder.setDisplayCutout(null);
                    } catch (RuntimeException ignored) {
                    }
                }
                result = builder.build();
                lastStrippedInsetsCache = new InsetsCacheEntry(
                        insets, result, stripCutout, stripCaptionBar);
                return result;
            } catch (RuntimeException ex) {
                Log.e(LOG_TAG, "stripTopWindowInsets API 30+ failure", ex);
            }
        } else if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            try {
                Insets sys = insets.getSystemWindowInsets();
                Insets stable = insets.getStableInsets();
                Insets tappable = insets.getTappableElementInsets();
                Insets mandatory = insets.getMandatorySystemGestureInsets();
                DisplayCutout cutout = insets.getDisplayCutout();
                final boolean hasTopOnlyCutout = stripCutout
                        && cutout != null
                        && cutout.getSafeInsetTop() > 0
                        && cutout.getSafeInsetLeft() == 0
                        && cutout.getSafeInsetRight() == 0
                        && cutout.getSafeInsetBottom() == 0;
                if (sys.top == 0 && stable.top == 0 && tappable.top == 0
                        && mandatory.top == 0 && !hasTopOnlyCutout) {
                    lastStrippedInsetsCache = new InsetsCacheEntry(
                            insets, insets, stripCutout, stripCaptionBar);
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
                    builder.setTappableElementInsets(
                            Insets.of(tappable.left, 0, tappable.right, tappable.bottom));
                }
                if (mandatory.top != 0) {
                    builder.setMandatorySystemGestureInsets(
                            Insets.of(mandatory.left, 0, mandatory.right, mandatory.bottom));
                }
                if (hasTopOnlyCutout) {
                    builder.setDisplayCutout(null);
                }
                result = builder.build();
                lastStrippedInsetsCache = new InsetsCacheEntry(
                        insets, result, stripCutout, stripCaptionBar);
                return result;
            } catch (RuntimeException ex) {
                Log.e(LOG_TAG, "stripTopWindowInsets API 29 failure", ex);
            }
        }

        if (insets.getSystemWindowInsetTop() != 0) {
            return insets.replaceSystemWindowInsets(
                    insets.getSystemWindowInsetLeft(),
                    0,
                    insets.getSystemWindowInsetRight(),
                    insets.getSystemWindowInsetBottom());
        }
        return insets;
    }

    private static void zeroTypeTop(
            WindowInsets.Builder builder,
            WindowInsets source,
            int type,
            boolean alsoIgnoringVisibility) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        try {
            Insets cur = source.getInsets(type);
            if (cur.top != 0) {
                builder.setInsets(type, Insets.of(cur.left, 0, cur.right, cur.bottom));
            }
        } catch (RuntimeException ignored) {
        }
        if (alsoIgnoringVisibility) {
            try {
                Insets curIgn = source.getInsetsIgnoringVisibility(type);
                if (curIgn.top != 0) {
                    builder.setInsetsIgnoringVisibility(
                            type, Insets.of(curIgn.left, 0, curIgn.right, curIgn.bottom));
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void cleanRootTopInsets(Activity activity, View decorView) {
        final int topBandPx = getTopBandPx(activity.getResources());

        View scrim = decorView.findViewById(android.R.id.statusBarBackground);
        if (scrim != null && scrim.getAlpha() != 0f) {
            scrim.setAlpha(0f);
        }

        clearSmallTopInset(decorView, topBandPx);
        if (decorView instanceof ViewGroup) {
            ViewGroup decorGroup = (ViewGroup) decorView;
            if (decorGroup.getChildCount() > 0) {
                View firstChild = decorGroup.getChildAt(0);
                if (firstChild != null && firstChild != scrim) {
                    clearSmallTopInset(firstChild, topBandPx);
                }
            }
        }

        View content = decorView.findViewById(android.R.id.content);
        if (content != null) {
            clearSmallTopInset(content, topBandPx);
            if (content instanceof ViewGroup) {
                ViewGroup contentGroup = (ViewGroup) content;
                for (int i = 0, c = contentGroup.getChildCount(); i < c; i++) {
                    View child = contentGroup.getChildAt(i);
                    if (child != null) {
                        clearSmallTopInset(child, topBandPx);
                    }
                }
            }
        }
    }

    private static void clearSmallTopInset(View view, int topBandPx) {
        final int padTop = view.getPaddingTop();
        if (padTop > 0 && padTop <= topBandPx) {
            view.setPadding(
                    view.getPaddingLeft(),
                    0,
                    view.getPaddingRight(),
                    view.getPaddingBottom());
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            if (mlp.topMargin > 0 && mlp.topMargin <= topBandPx) {
                mlp.topMargin = 0;
                view.setLayoutParams(mlp);
            }
        }
    }

    private static boolean isTopRootContainer(View view) {
        if (view.getId() == android.R.id.content) {
            return true;
        }
        if (view.getParent() instanceof View) {
            View parent = (View) view.getParent();
            if (parent.getId() == android.R.id.content) {
                return true;
            }
        }
        Activity activity = resolveActivityForView(view);
        if (activity != null) {
            Window window = activity.getWindow();
            View decor = window != null ? window.peekDecorView() : null;
            if (decor != null && (view == decor || view.getParent() == decor)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isStatusBarCurrentlyVisible(View decorView) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsets insets = decorView.getRootWindowInsets();
            return insets != null && insets.isVisible(WindowInsets.Type.statusBars());
        }
        return (decorView.getSystemUiVisibility() & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0;
    }

    private static boolean hasResidualTopGap(Activity activity, View decorView) {
        final int topBandPx = getTopBandPx(activity.getResources());
        if (hasSmallTopPaddingOrMargin(decorView, topBandPx)) {
            return true;
        }
        if (decorView instanceof ViewGroup) {
            ViewGroup dg = (ViewGroup) decorView;
            if (dg.getChildCount() > 0 && hasSmallTopPaddingOrMargin(dg.getChildAt(0), topBandPx)) {
                return true;
            }
        }
        View content = decorView.findViewById(android.R.id.content);
        if (content != null) {
            if (hasSmallTopPaddingOrMargin(content, topBandPx)) {
                return true;
            }
            if (content instanceof ViewGroup) {
                ViewGroup cg = (ViewGroup) content;
                for (int i = 0, c = cg.getChildCount(); i < c; i++) {
                    if (hasSmallTopPaddingOrMargin(cg.getChildAt(i), topBandPx)) {
                        return true;
                    }
                }
            }
        }
        View scrim = decorView.findViewById(android.R.id.statusBarBackground);
        return scrim != null && scrim.getVisibility() == View.VISIBLE && scrim.getAlpha() > 0f;
    }

    private static boolean hasSmallTopPaddingOrMargin(@Nullable View view, int topBandPx) {
        if (view == null || view.getId() == android.R.id.statusBarBackground) {
            return false;
        }
        final int padTop = view.getPaddingTop();
        if (padTop > 0 && padTop <= topBandPx) {
            return true;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            final int topMargin = ((ViewGroup.MarginLayoutParams) lp).topMargin;
            return topMargin > 0 && topMargin <= topBandPx;
        }
        return false;
    }

    private static int readStatusBarHeightPx(@Nullable Resources res) {
        if (res == null) {
            return 0;
        }
        try {
            final int resId = res.getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                return res.getDimensionPixelSize(resId);
            }
        } catch (RuntimeException ignored) {
        }
        return 0;
    }

    private static int getTopBandPx(@Nullable Resources res) {
        final int sb = cachedStatusBarHeightPx >= 0
                ? cachedStatusBarHeightPx
                : readStatusBarHeightPx(res);
        if (sb > 0) {
            return sb + dpToPx(res, TOP_BAND_EXTRA_DP);
        }
        return dpToPx(res, FALLBACK_TOP_BAND_DP);
    }

    private static int dpToPx(@Nullable Resources res, int dp) {
        if (res == null) {
            return dp * 2;
        }
        return Math.round(dp * res.getDisplayMetrics().density);
    }

    // -------------------------------------------------------------------------
    // Listeners and lifecycle callbacks
    // -------------------------------------------------------------------------

    private static final class StripTopInsetsListener implements View.OnApplyWindowInsetsListener {
        @Nullable
        private final View.OnApplyWindowInsetsListener delegate;

        StripTopInsetsListener(@Nullable View.OnApplyWindowInsetsListener delegate) {
            this.delegate = delegate;
        }

        @Override
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            if (v == null) {
                return insets;
            }
            if (!reclaimTopSpace() || !isActiveForView(v)) {
                return delegate != null
                        ? delegate.onApplyWindowInsets(v, insets)
                        : v.onApplyWindowInsets(insets);
            }
            Activity activity = resolveActivityForView(v);
            WindowInsets stripped = stripTopWindowInsets(insets, activity);
            final boolean rootContainer = isTopRootContainer(v);
            final int topBandPx = rootContainer ? getTopBandPx(v.getResources()) : 0;
            if (rootContainer) {
                clearSmallTopInset(v, topBandPx);
            }
            WindowInsets result = delegate != null
                    ? delegate.onApplyWindowInsets(v, stripped)
                    : v.onApplyWindowInsets(stripped);
            if (rootContainer) {
                clearSmallTopInset(v, topBandPx);
            }
            return result;
        }
    }

    private static final class StatusBarLifecycleCallbacks
            implements Application.ActivityLifecycleCallbacks {

        @Override
        public void onActivityPreCreated(Activity activity, @Nullable Bundle savedInstanceState) {
            try {
                onActivityBeforeCreate(activity);
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onActivityPreCreated failure", ex);
            }
        }

        @Override
        public void onActivityCreated(Activity activity, @Nullable Bundle savedInstanceState) {
            try {
                onActivityBeforeCreate(activity);
                if (defaultEnabled()) {
                    attachAndApply(activity);
                }
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onActivityCreated failure", ex);
            }
        }

        @Override
        public void onActivityStarted(Activity activity) {
            try {
                if (defaultEnabled()) {
                    attachAndApply(activity);
                }
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onActivityStarted failure", ex);
            }
        }

        @Override
        public void onActivityResumed(Activity activity) {
            try {
                if (!defaultEnabled()) {
                    return;
                }
                attachAndApply(activity);
                WeakReference<Activity> ref = new WeakReference<>(activity);
                for (int i = 0; i < SETTLE_DELAYS_MS.length; i++) {
                    final boolean requestInsets = (i == 0);
                    MAIN_HANDLER.postDelayed(() -> {
                        Activity current = ref.get();
                        if (current != null && shouldApplyToActivity(current)) {
                            Window window = current.getWindow();
                            if (window != null) {
                                applyToWindow(current, window, requestInsets);
                            }
                        }
                    }, SETTLE_DELAYS_MS[i]);
                }
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onActivityResumed failure", ex);
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            try {
                detachWindow(activity);
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onActivityDestroyed failure", ex);
            }
        }
    }

    private static final class WindowGuard
            implements View.OnAttachStateChangeListener,
            View.OnLayoutChangeListener,
            ViewTreeObserver.OnWindowFocusChangeListener,
            ViewTreeObserver.OnGlobalLayoutListener {

        private final WeakReference<Activity> activityRef;
        private final WeakReference<Window> windowRef;
        private boolean treeListenersAttached;
        private long lastEnforceUptimeMs;

        WindowGuard(Activity activity, Window window) {
            this.activityRef = new WeakReference<>(activity);
            this.windowRef = new WeakReference<>(window);
        }

        void attach() {
            Window window = windowRef.get();
            if (window == null) {
                return;
            }
            View decorView = window.getDecorView();
            if (decorView == null) {
                return;
            }
            decorView.addOnAttachStateChangeListener(this);
            decorView.addOnLayoutChangeListener(this);
            attachTreeListeners(decorView);
        }

        void detach() {
            Window window = windowRef.get();
            if (window == null) {
                return;
            }
            View decorView = window.peekDecorView();
            if (decorView == null) {
                return;
            }
            decorView.removeOnAttachStateChangeListener(this);
            decorView.removeOnLayoutChangeListener(this);
            detachTreeListeners(decorView);
        }

        private void attachTreeListeners(View decorView) {
            if (treeListenersAttached) {
                return;
            }
            ViewTreeObserver observer = decorView.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.addOnWindowFocusChangeListener(this);
                observer.addOnGlobalLayoutListener(this);
                treeListenersAttached = true;
            }
        }

        private void detachTreeListeners(View decorView) {
            if (!treeListenersAttached) {
                return;
            }
            ViewTreeObserver observer = decorView.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.removeOnWindowFocusChangeListener(this);
                observer.removeOnGlobalLayoutListener(this);
            }
            treeListenersAttached = false;
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            try {
                attachTreeListeners(v);
                Activity activity = activityRef.get();
                Window window = windowRef.get();
                if (activity != null && window != null) {
                    applyToWindow(activity, window, true);
                }
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onViewAttachedToWindow failure", ex);
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            try {
                detachTreeListeners(v);
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onViewDetachedFromWindow failure", ex);
            }
        }

        @Override
        public void onLayoutChange(
                View v,
                int left, int top, int right, int bottom,
                int oldLeft, int oldTop, int oldRight, int oldBottom) {
            final int newW = right - left;
            final int newH = bottom - top;
            final int oldW = oldRight - oldLeft;
            final int oldH = oldBottom - oldTop;
            if (newW == oldW && newH == oldH) {
                return;
            }
            try {
                Activity activity = activityRef.get();
                Window window = windowRef.get();
                if (activity != null && window != null) {
                    applyToWindow(activity, window, true);
                }
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onLayoutChange failure", ex);
            }
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            if (!hasFocus) {
                return;
            }
            try {
                Activity activity = activityRef.get();
                Window window = windowRef.get();
                if (activity != null && window != null) {
                    applyToWindow(activity, window, true);
                }
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onWindowFocusChanged failure", ex);
            }
        }

        @Override
        public void onGlobalLayout() {
            try {
                Activity activity = activityRef.get();
                Window window = windowRef.get();
                if (activity == null || window == null || !shouldApplyToActivity(activity)) {
                    return;
                }
                View decorView = window.peekDecorView();
                if (decorView == null) {
                    return;
                }
                final boolean needsHide = isStatusBarCurrentlyVisible(decorView);
                final boolean needsReclaim =
                        reclaimTopSpace() && hasResidualTopGap(activity, decorView);
                if (!needsHide && !needsReclaim) {
                    return;
                }
                final long now = SystemClock.uptimeMillis();
                if (now - lastEnforceUptimeMs < ENFORCE_DEBOUNCE_MS) {
                    return;
                }
                lastEnforceUptimeMs = now;
                applyToWindow(activity, window, false);
            } catch (Throwable ex) {
                Log.e(LOG_TAG, "onGlobalLayout failure", ex);
            }
        }
    }
}
