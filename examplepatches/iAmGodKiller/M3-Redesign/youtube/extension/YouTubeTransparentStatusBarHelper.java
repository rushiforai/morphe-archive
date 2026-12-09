package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Transparent status bar & edge-to-edge controller for YouTube, modeled on YouTube Music's
 * proven pre-layout Window and WindowInsets call-site interception architecture:
 * - Intercepts Window.setStatusBarColor, Window.setDecorFitsSystemWindows, and
 *   Window.setStatusBarContrastEnforced directly at call sites so YouTube cannot re-darken or
 *   leave the status bar stuck on Home/Shorts/Subscriptions/Library/Playlist/Search transitions.
 * - Intercepts View.setOnApplyWindowInsetsListener to normalize status-bar top insets
 *   synchronously BEFORE measure/layout (eliminating stale padding and 2x Search bar gaps).
 * - Uses an O(1) ViewTreeObserver.OnPreDrawListener guard instead of a 750ms polling timer.
 * - Uses idempotent PadRecord tracking so padding never drifts, doubles, or gets stuck, and
 *   toggling TSB_ENABLED OFF restores native behavior cleanly.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class YouTubeTransparentStatusBarHelper {

    private static final int MAX_ENTRY_NAME_CACHE = 512;

    private static WeakReference<Window> trackedYouTubeWindowRef = new WeakReference<>(null);
    private static WeakReference<View> trackedDecorViewRef = new WeakReference<>(null);

    private static final Set<View> hookedDecorViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> forceStripTopInsetViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> wrappedInsetViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> activePassThroughViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> suppressedTopScrims =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> clearedTopBarViews =
            Collections.newSetFromMap(new WeakHashMap<>());

    // Idempotent safe top padding state (records original basePadTop & baseLpHeight once).
    private static final Map<View, PadRecord> padRecords = new WeakHashMap<>();

    private static final HashMap<Class<?>, StatusBarScrimMethods> STATUS_BAR_SCRIM_CACHE = new HashMap<>();
    private static final StatusBarScrimMethods NO_SCRIM_METHODS =
            new StatusBarScrimMethods(null, null, null, null, null, null, null);
    private static final Map<Integer, String> entryNameCache = new HashMap<>(128);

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

    private YouTubeTransparentStatusBarHelper() {
    }

    private static boolean isActive() {
        return YouTubeFullscreenFilter.transparentStatusBarEnabled
                && YouTubeAddonSettings.TSB_ENABLED.get();
    }

    private static boolean isTrackedYouTubeWindow(@Nullable Window window) {
        if (window == null) {
            return false;
        }
        Window tracked = trackedYouTubeWindowRef.get();
        if (tracked != null && tracked == window) {
            return true;
        }
        Activity act = resolveActivity(window.getContext());
        if (act != null && YouTubeFullscreenFilter.isTargetActivity(act)) {
            trackedYouTubeWindowRef = new WeakReference<>(window);
            return true;
        }
        return false;
    }

    private static boolean isViewInTrackedWindow(@Nullable View view) {
        if (view == null) {
            return false;
        }
        Activity act = resolveActivity(view.getContext());
        if (act != null) {
            if (!YouTubeFullscreenFilter.isTargetActivity(act)) {
                return false;
            }
            if (YouTubeFullscreenFilter.isFloatingOrSplitMode(act)) {
                return false;
            }
            Window w = act.getWindow();
            if (w != null) {
                trackedYouTubeWindowRef = new WeakReference<>(w);
            }
            return true;
        }
        View decor = trackedDecorViewRef.get();
        return decor != null && view.getRootView() == decor;
    }

    @Nullable
    private static Activity resolveActivity(@Nullable Context ctx) {
        Context cur = ctx;
        int hops = 0;
        while (cur instanceof ContextWrapper && hops < 12) {
            if (cur instanceof Activity) {
                return (Activity) cur;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
            hops++;
        }
        return (cur instanceof Activity) ? (Activity) cur : null;
    }

    // =========================================================================
    // Bytecode Call-Site Interception Entry Points (invoked by YouTubeFullscreenPatch.kt)
    // =========================================================================

    public static void setStatusBarColor(@Nullable Window window, int color) {
        if (window == null) {
            return;
        }
        try {
            if (isActive() && isTrackedYouTubeWindow(window)) {
                window.setStatusBarColor(Color.TRANSPARENT);
            } else {
                window.setStatusBarColor(color);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "YouTube TSB setStatusBarColor failure", ex);
        }
    }

    public static void setDecorFitsSystemWindows(@Nullable Window window, boolean decorFitsSystemWindows) {
        if (window == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                if (isActive() && isTrackedYouTubeWindow(window)) {
                    window.setDecorFitsSystemWindows(false);
                } else {
                    window.setDecorFitsSystemWindows(decorFitsSystemWindows);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "YouTube TSB setDecorFitsSystemWindows failure", ex);
        }
    }

    public static void setStatusBarContrastEnforced(@Nullable Window window, boolean ensureContrast) {
        if (window == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                if (isActive() && isTrackedYouTubeWindow(window)) {
                    window.setStatusBarContrastEnforced(false);
                } else {
                    window.setStatusBarContrastEnforced(ensureContrast);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "YouTube TSB setStatusBarContrastEnforced failure", ex);
        }
    }

    public static void setOnApplyWindowInsetsListener(
            @Nullable View view,
            @Nullable View.OnApplyWindowInsetsListener listener
    ) {
        if (view == null) {
            return;
        }
        try {
            if (!isActive() || !isViewInTrackedWindow(view)
                    || listener instanceof WrappedInsetsListener
                    || listener instanceof ZeroTopPassThroughListener) {
                view.setOnApplyWindowInsetsListener(listener);
                return;
            }
            if (isProtectedPlayerOrNavView(view)) {
                view.setOnApplyWindowInsetsListener(listener);
                return;
            }
            if (listener == null) {
                if (forceStripTopInsetViews.contains(view)) {
                    view.setOnApplyWindowInsetsListener(new ZeroTopPassThroughListener());
                    wrappedInsetViews.add(view);
                } else {
                    view.setOnApplyWindowInsetsListener(null);
                }
                return;
            }
            view.setOnApplyWindowInsetsListener(new WrappedInsetsListener(listener));
            wrappedInsetViews.add(view);
        } catch (Exception ex) {
            Logger.printException(() -> "YouTube TSB setOnApplyWindowInsetsListener failure", ex);
            try {
                view.setOnApplyWindowInsetsListener(listener);
            } catch (Exception ignoredEx) {
                Logger.printDebug(() -> "Fallback setOnApplyWindowInsetsListener failed: " + ignoredEx.getMessage());
            }
        }
    }

    // =========================================================================
    // Pre-Layout WindowInsets Wrappers
    // =========================================================================

    private static final class ZeroTopPassThroughListener implements View.OnApplyWindowInsetsListener {
        @Override
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            if (insets == null || !isActive() || activePassThroughViews.contains(v)) {
                return v.onApplyWindowInsets(insets);
            }
            if (isProtectedPlayerOrNavSubtree(v)) {
                return v.onApplyWindowInsets(insets);
            }
            activePassThroughViews.add(v);
            try {
                if (forceStripTopInsetViews.contains(v)) {
                    WindowInsets stripped = stripStatusBarTopFromInsets(insets);
                    WindowInsets result = v.onApplyWindowInsets(stripped);
                    if (v.getPaddingTop() > 0 && v.getPaddingTop() <= getMaxStatusBarTolerance(v)) {
                        v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                    }
                    return result;
                }
                return v.onApplyWindowInsets(insets);
            } finally {
                activePassThroughViews.remove(v);
            }
        }
    }

    private static final class WrappedInsetsListener implements View.OnApplyWindowInsetsListener {
        private final View.OnApplyWindowInsetsListener delegate;

        WrappedInsetsListener(View.OnApplyWindowInsetsListener delegate) {
            this.delegate = delegate;
        }

        @Override
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            if (insets == null || !isActive() || isProtectedPlayerOrNavSubtree(v)) {
                return delegate.onApplyWindowInsets(v, insets);
            }

            try {
                String resName = getViewEntryNameLower(v);
                boolean isReel = isReelOrShortsView(v, resName);
                if (isReel && !YouTubeAddonSettings.TSB_TRANSPARENT_SHORTS.get()) {
                    return delegate.onApplyWindowInsets(v, insets);
                }

                // 1. Root / full-screen browse containers stay at y = 0 (paddingTop = 0) while
                //    preserving real statusBars.top for children so toolbars know the exact height.
                if (forceStripTopInsetViews.contains(v)
                        || v.getId() == android.R.id.content
                        || v.getId() == YouTubeFullscreenFilter.paneFragmentContainerId
                        || resName.contains("watch_while")
                        || resName.contains("next_gen_watch_container")) {
                    WindowInsets result = delegate.onApplyWindowInsets(v, insets);
                    int maxTol = getMaxStatusBarTolerance(v);
                    if (v.getPaddingTop() > 0 && v.getPaddingTop() <= maxTol) {
                        v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                    }
                    ViewGroup.LayoutParams lp = v.getLayoutParams();
                    if (lp instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                        if (mlp.topMargin > 0 && mlp.topMargin <= maxTol) {
                            mlp.topMargin = 0;
                            v.setLayoutParams(mlp);
                        }
                    }
                    return result;
                }

                // 2. Search header / AppBar / Toolbar: ensure exactly 1x statusBarH (+ extra dp)
                //    when TSB_SEARCH_SAFE_PADDING is enabled, and consume top inset for children
                //    so nested Search EditTexts never stack a 2x top gap.
                if (YouTubeAddonSettings.TSB_SEARCH_SAFE_PADDING.get() && isSearchOrTopBarContainer(v, resName)) {
                    int sbH = extractStatusBarTop(insets, v);
                    int extraPx = YouTubeFullscreenFilter.dpToPx(
                            v.getResources(),
                            Math.max(0, YouTubeAddonSettings.TSB_EXTRA_TOP_PADDING_DP.get())
                    );
                    WindowInsets result = delegate.onApplyWindowInsets(v, stripStatusBarTopFromInsets(insets));
                    if (sbH > 0) {
                        applyIdempotentTopPadding(v, sbH + extraPx);
                    }
                    if (YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.get()
                            && !resName.contains("search_box")) {
                        clearTopBarOpaqueBackground(v);
                        clearedTopBarViews.add(v);
                    }
                    return stripStatusBarTopFromInsets(result != null ? result : insets);
                }

                // 3. Shorts root containers: bleed video cleanly to y = 0 behind transparent status bar.
                if (isReel && !resName.contains("header") && !resName.contains("top_bar")
                        && !resName.contains("toolbar")) {
                    WindowInsets result = delegate.onApplyWindowInsets(v, stripStatusBarTopFromInsets(insets));
                    int maxTol = getMaxStatusBarTolerance(v);
                    if (v.getPaddingTop() > 0 && v.getPaddingTop() <= maxTol) {
                        v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                    }
                    return result;
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "WrappedInsetsListener guard fallback: " + ex.getMessage());
            }

            return delegate.onApplyWindowInsets(v, insets);
        }
    }

    private static WindowInsets stripStatusBarTopFromInsets(WindowInsets insets) {
        if (insets == null) {
            return null;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsets.Builder builder = new WindowInsets.Builder(insets);
                Insets sb = insets.getInsets(WindowInsets.Type.statusBars());
                if (sb.top != 0) {
                    builder.setInsets(WindowInsets.Type.statusBars(), Insets.of(sb.left, 0, sb.right, sb.bottom));
                }
                Insets sbIgn = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars());
                if (sbIgn.top != 0) {
                    builder.setInsetsIgnoringVisibility(
                            WindowInsets.Type.statusBars(),
                            Insets.of(sbIgn.left, 0, sbIgn.right, sbIgn.bottom)
                    );
                }
                Insets dc = insets.getInsets(WindowInsets.Type.displayCutout());
                if (dc.top != 0) {
                    builder.setInsets(WindowInsets.Type.displayCutout(), Insets.of(dc.left, 0, dc.right, dc.bottom));
                }
                return builder.build();
            }
            if (insets.getSystemWindowInsetTop() != 0) {
                return insets.replaceSystemWindowInsets(
                        insets.getSystemWindowInsetLeft(),
                        0,
                        insets.getSystemWindowInsetRight(),
                        insets.getSystemWindowInsetBottom()
                );
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "stripStatusBarTopFromInsets failed: " + ex.getMessage());
        }
        return insets;
    }

    private static int extractStatusBarTop(WindowInsets insets, View v) {
        if (insets != null) {
            try {
                if (Build.VERSION.SDK_INT >= 30) {
                    int sb = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top;
                    int dc = insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top;
                    int top = Math.max(sb, dc);
                    if (top > 0) {
                        return top;
                    }
                } else {
                    int top = insets.getSystemWindowInsetTop();
                    if (top > 0) {
                        return top;
                    }
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "extractStatusBarTop failed: " + ex.getMessage());
            }
        }
        return YouTubeFullscreenFilter.cachedStatusBarHeightPx > 0
                ? YouTubeFullscreenFilter.cachedStatusBarHeightPx
                : YouTubeFullscreenFilter.readStatusBarHeightPx(v.getResources());
    }

    private static int getMaxStatusBarTolerance(View v) {
        int sb = YouTubeFullscreenFilter.cachedStatusBarHeightPx > 0
                ? YouTubeFullscreenFilter.cachedStatusBarHeightPx
                : YouTubeFullscreenFilter.readStatusBarHeightPx(v.getResources());
        return Math.max(sb, YouTubeFullscreenFilter.dpToPx(v.getResources(), 24))
                + YouTubeFullscreenFilter.dpToPx(v.getResources(), 24);
    }

    // =========================================================================
    // Settings Live Refresh & Clean Restore
    // =========================================================================

    static void refreshFromSettings() {
        YouTubeFullscreenFilter.MAIN_HANDLER.post(() -> {
            try {
                Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                Window w = act.getWindow();
                View decor = (w != null) ? w.getDecorView() : null;
                if (decor == null) {
                    return;
                }
                YouTubeFullscreenFilter.ActivityState state = YouTubeFullscreenFilter.getState(act);

                if (!isActive()) {
                    restoreNativeState(decor, state);
                    return;
                }

                state.tsbLayoutDirty = true;
                applyTransparentStatusBar(act, decor, state);
                decor.requestApplyInsets();
            } catch (Exception ex) {
                Logger.printException(() -> "YouTube TSB refreshFromSettings failure", ex);
            }
        });
    }

    private static void restoreNativeState(View decor, YouTubeFullscreenFilter.ActivityState state) {
        try {
            // Restore all idempotent top padding records.
            ArrayList<View> padded = new ArrayList<>(padRecords.keySet());
            for (int i = 0; i < padded.size(); i++) {
                View v = padded.get(i);
                PadRecord rec = padRecords.remove(v);
                if (v == null || rec == null) continue;
                v.setPadding(v.getPaddingLeft(), rec.basePadTop, v.getPaddingRight(), v.getPaddingBottom());
                if (rec.hadFixedHeight) {
                    ViewGroup.LayoutParams lp = v.getLayoutParams();
                    if (lp != null && lp.height != rec.baseLpHeight) {
                        lp.height = rec.baseLpHeight;
                        v.setLayoutParams(lp);
                    }
                }
            }
            // Restore suppressed scrim views so turning OFF puts YouTube back to normal.
            ArrayList<View> scrims = new ArrayList<>(suppressedTopScrims);
            suppressedTopScrims.clear();
            for (int i = 0; i < scrims.size(); i++) {
                View s = scrims.get(i);
                if (s != null) {
                    s.setAlpha(1f);
                    s.setScaleY(1f);
                    if (s.getVisibility() == View.INVISIBLE) {
                        s.setVisibility(View.VISIBLE);
                    }
                }
            }
            clearedTopBarViews.clear();
            forceStripTopInsetViews.clear();
            decor.requestApplyInsets();
        } catch (Exception ex) {
            Logger.printDebug(() -> "restoreNativeState failed: " + ex.getMessage());
        }
    }

    // =========================================================================
    // O(1) PreDraw Guard & Event-Driven Application (ZERO 750ms Polling Timer)
    // =========================================================================

    static void makeStatusBarBackgroundTransparent(View view) {
        if (!isActive() || !YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
            return;
        }
        try {
            if (view != null) {
                silenceStatusBarScrimView(view);
                suppressedTopScrims.add(view);
            }
            Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                configureTransparentStatusBarWindow(act);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "makeStatusBarBackgroundTransparent failed: " + ex.getMessage());
        }
    }

    static void configureTransparentStatusBarWindow(Activity activity) {
        if (!isActive() || activity == null || YouTubeFullscreenFilter.isFloatingOrSplitMode(activity)) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        trackedYouTubeWindowRef = new WeakReference<>(window);
        try {
            WindowManager.LayoutParams attrs = window.getAttributes();
            if (attrs != null) {
                if ((attrs.flags & WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS) != 0) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                }
                if ((attrs.flags & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) == 0) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                }
                boolean attrsChanged = false;
                if (Build.VERSION.SDK_INT >= 30) {
                    if (attrs.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS) {
                        attrs.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
                        attrsChanged = true;
                    }
                    int fitTypes = attrs.getFitInsetsTypes();
                    int nextFitTypes = fitTypes & ~WindowInsets.Type.statusBars();
                    if (nextFitTypes != fitTypes) {
                        attrs.setFitInsetsTypes(nextFitTypes);
                        attrsChanged = true;
                    }
                } else if (Build.VERSION.SDK_INT >= 28) {
                    if (attrs.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
                        attrs.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                        attrsChanged = true;
                    }
                }
                if (attrsChanged) {
                    window.setAttributes(attrs);
                }
            }

            if (window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
            }

            if (Build.VERSION.SDK_INT >= 29 && window.isStatusBarContrastEnforced()) {
                window.setStatusBarContrastEnforced(false);
            }

            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    int wanted = flags
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
                    if (wanted != flags) {
                        decor.setSystemUiVisibility(wanted);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "configureTransparentStatusBarWindow failed: " + ex.getMessage());
        }
    }

    static void ensurePreDrawGuardInstalled(
            Activity activity,
            View decor,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (decor == null || state == null || hookedDecorViews.contains(decor)) {
            return;
        }
        hookedDecorViews.add(decor);
        trackedDecorViewRef = new WeakReference<>(decor);

        WeakReference<Activity> actRef = new WeakReference<>(activity);
        WeakReference<View> decorRef = new WeakReference<>(decor);
        state.tsbPreDrawListener = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (!isActive() || !state.activityResumed) {
                    return true;
                }
                Activity act = actRef.get();
                View dec = decorRef.get();
                if (act == null || dec == null || act.isFinishing() || act.isDestroyed()) {
                    return true;
                }
                if (YouTubeFullscreenFilter.isFloatingOrSplitMode(act)) {
                    return true;
                }

                // O(1) instant checks before every frame draws (no tree walks during scroll!).
                try {
                    Window w = act.getWindow();
                    if (w != null && w.getStatusBarColor() != Color.TRANSPARENT) {
                        w.setStatusBarColor(Color.TRANSPARENT);
                    }

                    if (YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
                        View sysBg = state.watchedSysStatusBgRef.get();
                        if (sysBg != null && (sysBg.getVisibility() == View.VISIBLE || sysBg.getAlpha() > 0f)) {
                            silenceStatusBarScrimView(sysBg);
                        }
                        if (!suppressedTopScrims.isEmpty()) {
                            for (View scrim : suppressedTopScrims) {
                                if (scrim != null && scrim.isAttachedToWindow()
                                        && (scrim.getVisibility() == View.VISIBLE || scrim.getAlpha() > 0f)) {
                                    silenceStatusBarScrimView(scrim);
                                }
                            }
                        }
                    }

                    if (YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.get() && !clearedTopBarViews.isEmpty()) {
                        for (View bar : clearedTopBarViews) {
                            if (bar != null && bar.isAttachedToWindow() && bar.isShown()) {
                                Drawable bg = bar.getBackground();
                                if (bg != null && (!(bg instanceof ColorDrawable)
                                        || ((ColorDrawable) bg).getColor() != Color.TRANSPARENT)) {
                                    bar.setBackgroundColor(Color.TRANSPARENT);
                                }
                            }
                        }
                    }

                    // O(1) detection of hide()+add() pane fragment swaps (Playlists, Channels, Search, You).
                    View pane = state.cachedPaneContainerRef.get();
                    if (pane instanceof ViewGroup) {
                        ViewGroup paneVg = (ViewGroup) pane;
                        int cnt = paneVg.getChildCount();
                        View topChild = findTopVisibleChild(paneVg);
                        int topVis = topChild != null ? topChild.getVisibility() : -1;
                        if (cnt != state.lastWatchedPaneChildCount
                                || topChild != state.lastWatchedPaneTopChildRef.get()
                                || topVis != state.lastWatchedPaneTopVis) {
                            state.lastWatchedPaneChildCount = cnt;
                            state.lastWatchedPaneTopChildRef = new WeakReference<>(topChild);
                            state.lastWatchedPaneTopVis = topVis;
                            state.tsbLayoutDirty = true;
                        }
                    }

                    if (state.tsbLayoutDirty) {
                        state.tsbLayoutDirty = false;
                        applyTransparentStatusBar(act, dec, state);
                    }
                } catch (Exception ex) {
                    Logger.printDebug(() -> "YouTube TSB preDraw check error: " + ex.getMessage());
                }
                return true;
            }
        };

        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(state.tsbPreDrawListener);
        }
    }

    static void detachPreDrawGuard(View decor, YouTubeFullscreenFilter.ActivityState state) {
        if (state == null) {
            return;
        }
        try {
            if (decor != null && state.tsbPreDrawListener != null) {
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(state.tsbPreDrawListener);
                }
                hookedDecorViews.remove(decor);
            }
            state.tsbPreDrawListener = null;
        } catch (Exception ex) {
            Logger.printDebug(() -> "detachPreDrawGuard failed: " + ex.getMessage());
        }
    }

    static void applyTransparentStatusBar(
            Activity activity,
            View decor,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (!isActive() || activity == null || decor == null
                || YouTubeFullscreenFilter.isFloatingOrSplitMode(activity)) {
            return;
        }
        trackedDecorViewRef = new WeakReference<>(decor);
        configureTransparentStatusBarWindow(activity);
        ensurePreDrawGuardInstalled(activity, decor, state);

        View content = null;
        try {
            Window window = activity.getWindow();
            content = window != null ? window.findViewById(android.R.id.content) : null;
            YouTubeScrollToolbarHelper.ensurePaneContainerHooked(activity, content != null ? content : decor, state);
            watchActivePaneChildren(activity, content != null ? content : decor, state);
        } catch (Exception ex) {
            Logger.printDebug(() -> "applyTransparentStatusBar hook pane failed: " + ex.getMessage());
        }

        int screenW = decor.getWidth();
        int screenH = decor.getHeight();
        if ((screenW <= 0 || screenH <= 0) && activity.getResources() != null) {
            screenW = activity.getResources().getDisplayMetrics().widthPixels;
            screenH = activity.getResources().getDisplayMetrics().heightPixels;
        }
        int sbHeight = resolveLiveStatusBarHeightPx(activity, decor);
        if (screenW <= 0 || screenH <= 0 || sbHeight <= 0) {
            return;
        }

        try {
            if (YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
                suppressDecorStatusBarOverlaysForTransparent(activity, decor, content, sbHeight, state);
            }
            clearRootContentTopInsetsForTransparent(decor, content, sbHeight);
            int[] decorLoc = new int[2];
            decor.getLocationOnScreen(decorLoc);
            clearStatusBarScrimsInTree(
                    decor,
                    decor,
                    screenW,
                    screenH,
                    decorLoc[1],
                    sbHeight,
                    state,
                    false,
                    0,
                    new int[2]
            );
        } catch (Exception ex) {
            Logger.printDebug(() -> "applyTransparentStatusBar pass failed: " + ex.getMessage());
        }
    }

    static void detachWatchedPaneChildren(YouTubeFullscreenFilter.ActivityState state) {
        if (state == null || state.watchedPaneChildren.isEmpty()) {
            return;
        }
        try {
            ArrayList<View> views = new ArrayList<>(state.watchedPaneChildren.keySet());
            for (int i = 0; i < views.size(); i++) {
                View v = views.get(i);
                View.OnAttachStateChangeListener l = state.watchedPaneChildren.get(v);
                if (v != null && l != null) {
                    v.removeOnAttachStateChangeListener(l);
                }
            }
            state.watchedPaneChildren.clear();
        } catch (Exception ex) {
            Logger.printDebug(() -> "detachWatchedPaneChildren failed: " + ex.getMessage());
        }
    }

    static void detachSysStatusBgListener(YouTubeFullscreenFilter.ActivityState state) {
        if (state == null) {
            return;
        }
        try {
            View sysBg = state.watchedSysStatusBgRef.get();
            if (sysBg != null && state.statusBarBgLayoutListener != null) {
                sysBg.removeOnLayoutChangeListener(state.statusBarBgLayoutListener);
            }
            state.watchedSysStatusBgRef = new WeakReference<>(null);
        } catch (Exception ex) {
            Logger.printDebug(() -> "detachSysStatusBgListener failed: " + ex.getMessage());
        }
    }

    private static View findTopVisibleChild(ViewGroup vg) {
        for (int i = vg.getChildCount() - 1; i >= 0; i--) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE) {
                return c;
            }
        }
        return null;
    }

    private static void watchActivePaneChildren(
            Activity activity,
            View searchRoot,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (state == null || searchRoot == null) {
            return;
        }
        View pane = state.cachedPaneContainerRef.get();
        if (pane == null && YouTubeFullscreenFilter.paneFragmentContainerId != 0) {
            pane = searchRoot.findViewById(YouTubeFullscreenFilter.paneFragmentContainerId);
        }
        if (!(pane instanceof ViewGroup)) {
            return;
        }
        ViewGroup paneVg = (ViewGroup) pane;
        int count = paneVg.getChildCount();
        state.lastWatchedPaneChildCount = count;
        View topChild = findTopVisibleChild(paneVg);
        state.lastWatchedPaneTopChildRef = new WeakReference<>(topChild);
        state.lastWatchedPaneTopVis = topChild != null ? topChild.getVisibility() : -1;

        for (int i = 0; i < count; i++) {
            View child = paneVg.getChildAt(i);
            if (child == null || state.watchedPaneChildren.containsKey(child)) {
                continue;
            }
            View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    if (isActive()) {
                        state.tsbLayoutDirty = true;
                        YouTubeFullscreenFilter.scheduleTabSync();
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    state.watchedPaneChildren.remove(v);
                    if (isActive()) {
                        state.tsbLayoutDirty = true;
                        YouTubeFullscreenFilter.scheduleTabSync();
                    }
                }
            };
            child.addOnAttachStateChangeListener(listener);
            state.watchedPaneChildren.put(child, listener);
        }
    }

    private static void suppressDecorStatusBarOverlaysForTransparent(
            Activity activity,
            View decor,
            View content,
            int sbHeight,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        View sysStatusBg = decor.findViewById(android.R.id.statusBarBackground);
        if (sysStatusBg != null) {
            silenceStatusBarScrimView(sysStatusBg);
            suppressedTopScrims.add(sysStatusBg);
            if (state != null && state.watchedSysStatusBgRef.get() != sysStatusBg) {
                detachSysStatusBgListener(state);
                WeakReference<Activity> actRef = new WeakReference<>(activity);
                state.statusBarBgLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> {
                    if (!isActive() || !YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
                        return;
                    }
                    silenceStatusBarScrimView(v);
                    Activity act = actRef.get();
                    if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                        configureTransparentStatusBarWindow(act);
                    }
                };
                sysStatusBg.addOnLayoutChangeListener(state.statusBarBgLayoutListener);
                state.watchedSysStatusBgRef = new WeakReference<>(sysStatusBg);
            }
        }

        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup dvg = (ViewGroup) decor;
        int maxGuardH = sbHeight + YouTubeFullscreenFilter.dpToPx(activity.getResources(), 28);
        int topTol = YouTubeFullscreenFilter.dpToPx(activity.getResources(), 8);
        for (int i = 0; i < dvg.getChildCount(); i++) {
            View child = dvg.getChildAt(i);
            if (child == null) {
                continue;
            }
            int id = child.getId();
            if (id == android.R.id.navigationBarBackground) {
                continue;
            }
            if (id == android.R.id.statusBarBackground) {
                silenceStatusBarScrimView(child);
                suppressedTopScrims.add(child);
                continue;
            }
            if (child == content || (content != null && isDescendantOf(content, child))) {
                continue;
            }
            int h = child.getHeight();
            if (h > 0 && h <= maxGuardH && child.getTop() <= topTol) {
                silenceStatusBarScrimView(child);
                suppressedTopScrims.add(child);
            }
        }
    }

    private static void clearRootContentTopInsetsForTransparent(View decor, View content, int sbHeight) {
        int maxTol = sbHeight + YouTubeFullscreenFilter.dpToPx(decor.getResources(), 20);
        if (content != null) {
            View cur = content;
            int hops = 0;
            while (cur != null && cur != decor && hops < 6) {
                forceStripTopInsetViews.add(cur);
                clearTopPaddingOrMarginIfStatusBarSized(cur, maxTol);
                unclipContainer(cur);
                ViewParent p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
                hops++;
            }
        }
        forceStripTopInsetViews.add(decor);
        clearTopPaddingOrMarginIfStatusBarSized(decor, maxTol);
    }

    private static boolean clearTopPaddingOrMarginIfStatusBarSized(View v, int maxTol) {
        if (v == null) {
            return false;
        }
        boolean changed = false;
        try {
            int padTop = v.getPaddingTop();
            if (padTop > 0 && padTop <= maxTol) {
                v.setFitsSystemWindows(false);
                v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                changed = true;
            }
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                if (mlp.topMargin > 0 && mlp.topMargin <= maxTol) {
                    mlp.topMargin = 0;
                    v.setLayoutParams(mlp);
                    changed = true;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "clearTopPaddingOrMarginIfStatusBarSized failed: " + ex.getMessage());
        }
        return changed;
    }

    private static void unclipContainer(View v) {
        if (v == null) {
            return;
        }
        try {
            Rect clip = v.getClipBounds();
            if (clip != null && clip.top > 0) {
                v.setClipBounds(null);
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                if (vg.getClipToPadding()) {
                    vg.setClipToPadding(false);
                }
                if (!isSubclassNamed(vg.getClass(), "ViewPager") && vg.getClipChildren()) {
                    vg.setClipChildren(false);
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "unclipContainer failed: " + ex.getMessage());
        }
    }

    private static boolean isDescendantOf(View child, View potentialAncestor) {
        if (child == null || potentialAncestor == null) {
            return false;
        }
        ViewParent p = child.getParent();
        while (p instanceof View) {
            if (p == potentialAncestor) {
                return true;
            }
            p = p.getParent();
        }
        return false;
    }

    private static int resolveLiveStatusBarHeightPx(Activity activity, View decor) {
        if (decor != null && Build.VERSION.SDK_INT >= 30) {
            try {
                WindowInsets insets = decor.getRootWindowInsets();
                if (insets != null) {
                    int sb = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top;
                    int dc = insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top;
                    int top = Math.max(sb, dc);
                    if (top > 0) {
                        YouTubeFullscreenFilter.cachedStatusBarHeightPx = top;
                        return top;
                    }
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "resolveLiveStatusBarHeightPx failed: " + ex.getMessage());
            }
        }
        int cached = YouTubeFullscreenFilter.cachedStatusBarHeightPx;
        if (cached > 0) {
            return cached;
        }
        return YouTubeFullscreenFilter.readStatusBarHeightPx(activity != null ? activity.getResources() : null);
    }

    private static void silenceStatusBarScrimView(View view) {
        if (view == null) {
            return;
        }
        try {
            Drawable bg = view.getBackground();
            if (bg != null && (!(bg instanceof ColorDrawable) || ((ColorDrawable) bg).getColor() != Color.TRANSPARENT)) {
                view.setBackgroundColor(Color.TRANSPARENT);
                view.setBackground(null);
            }
            if (view.getAlpha() != 0f) {
                view.setAlpha(0f);
            }
            if (view.getScaleY() != 0f) {
                view.setScaleY(0f);
            }
            if (view.getVisibility() != View.INVISIBLE) {
                view.setVisibility(View.INVISIBLE);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "silenceStatusBarScrimView failed: " + ex.getMessage());
        }
    }

    private static void clearTopBarOpaqueBackground(View view) {
        if (view == null) {
            return;
        }
        try {
            Drawable bg = view.getBackground();
            if (bg != null && (!(bg instanceof ColorDrawable) || ((ColorDrawable) bg).getColor() != Color.TRANSPARENT)) {
                view.setBackgroundColor(Color.TRANSPARENT);
            }
            if (view.getForeground() != null) {
                view.setForeground(null);
            }
            if (view.getElevation() > 0f) {
                view.setElevation(0f);
            }
            if (view.getStateListAnimator() != null) {
                view.setStateListAnimator(null);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "clearTopBarOpaqueBackground failed: " + ex.getMessage());
        }
    }

    private static String getViewEntryNameLower(View view) {
        if (view == null) {
            return "";
        }
        int id = view.getId();
        if (id == View.NO_ID || id == 0) {
            return "";
        }
        String cached = entryNameCache.get(id);
        if (cached != null) {
            return cached;
        }
        String result = "";
        try {
            Resources res = view.getResources();
            if (res != null) {
                String name = res.getResourceEntryName(id);
                if (name != null) {
                    result = name.toLowerCase(Locale.US);
                }
            }
        } catch (Resources.NotFoundException ex) {
            result = "";
        } catch (Exception ex) {
            Logger.printDebug(() -> "getViewEntryNameLower failed: " + ex.getMessage());
        }
        if (entryNameCache.size() < MAX_ENTRY_NAME_CACHE) {
            entryNameCache.put(id, result);
        }
        return result;
    }

    private static boolean isProtectedPlayerOrNavView(View v) {
        if (v == null) {
            return false;
        }
        String name = getViewEntryNameLower(v);
        if (name.contains("pivot_bar") || name.contains("navigation_rail")
                || name.contains("bottom_bar") || name.contains("player_overlays")
                || name.contains("player_fragment") || name.contains("watch_player")
                || name.contains("next_gen_watch_player")) {
            return true;
        }
        String cls = v.getClass().getName();
        return cls.contains("PivotBar") || cls.contains("NavigationRail");
    }

    private static boolean isProtectedPlayerOrNavSubtree(View v) {
        View cur = v;
        int hops = 0;
        while (cur != null && hops < 8) {
            if (isProtectedPlayerOrNavView(cur)) {
                return true;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
            hops++;
        }
        return false;
    }

    private static boolean isSearchOrTopBarContainer(View v, String resNameLower) {
        if (YouTubeScrollToolbarHelper.isAppBarLayoutClass(v)) {
            return true;
        }
        return resNameLower.contains("search_bar")
                || resNameLower.contains("search_box_container")
                || resNameLower.contains("search_header")
                || resNameLower.contains("toolbar_container")
                || resNameLower.equals("action_bar_container");
    }

    private static boolean isKnownStatusBarSpacerView(View view, String resNameLower) {
        int id = view.getId();
        if (id != View.NO_ID && id != 0) {
            int[] ids = YouTubeFullscreenFilter.statusBarSpacerIds;
            for (int i = 0; i < ids.length; i++) {
                if (ids[i] == id) {
                    return true;
                }
            }
        }
        return resNameLower.contains("status_bar")
                || resNameLower.contains("statusbar")
                || resNameLower.contains("reel_top_scrim")
                || resNameLower.contains("top_scrim");
    }

    private static boolean isSubclassNamed(Class<?> cls, String needle) {
        Class<?> c = cls;
        for (int depth = 0; depth < 6 && c != null && c != ViewGroup.class && c != View.class && c != Object.class; depth++) {
            if (c.getName().contains(needle)) {
                return true;
            }
            c = c.getSuperclass();
        }
        return false;
    }

    private static boolean isEdgeToEdgeScrollContainer(ViewGroup vg) {
        Class<?> cls = vg.getClass();
        for (int depth = 0; depth < 6 && cls != null && cls != ViewGroup.class && cls != Object.class; depth++) {
            String name = cls.getName();
            if (name.contains("RecyclerView")
                    || name.contains("NestedScrollView")
                    || name.contains("SwipeRefreshLayout")
                    || name.contains("ViewPager")) {
                return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    private static boolean isReelOrShortsView(View v, String resNameLower) {
        if (resNameLower.contains("reel") || resNameLower.contains("shorts")) {
            return true;
        }
        String clsName = v.getClass().getName().toLowerCase(Locale.US);
        return clsName.contains("reel") || clsName.contains("shorts");
    }

    private static boolean isPortraitNormalPlayerContainer(View v, String resNameLower, int screenHeight) {
        if (YouTubeFullscreenFilter.removeTopBlackBarEnabled
                && YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
            return false;
        }
        if (resNameLower.contains("reel") || resNameLower.contains("shorts")) {
            return false;
        }
        if (resNameLower.contains("player_fragment")
                || resNameLower.contains("watch_player")
                || resNameLower.contains("player_view")
                || resNameLower.contains("next_gen_watch_player")) {
            int h = v.getHeight();
            return h > 0 && h < (int) (screenHeight * 0.65f);
        }
        return false;
    }

    private static void nullDeclaredDrawableFields(View view, String classNeedle) {
        try {
            Class<?> c = view.getClass();
            for (int depth = 0; depth < 6 && c != null && c != ViewGroup.class && c != View.class && c != Object.class; depth++) {
                if (c.getName().contains(classNeedle)) {
                    Field[] fields = c.getDeclaredFields();
                    for (int i = 0; i < fields.length; i++) {
                        Field f = fields[i];
                        if (!Modifier.isStatic(f.getModifiers()) && f.getType() == Drawable.class) {
                            f.setAccessible(true);
                            if (f.get(view) != null) {
                                f.set(view, null);
                                view.invalidate();
                            }
                        }
                    }
                    break;
                }
                c = c.getSuperclass();
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "nullDeclaredDrawableFields failed: " + ex.getMessage());
        }
    }

    private static void invokeNoThrow(View target, String methodName, Class<?> paramType, Object arg) {
        try {
            Method m = findPublicMethod(target.getClass(), methodName, paramType);
            if (m != null) {
                m.invoke(target, arg);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "invokeNoThrow(" + methodName + ") failed: " + ex.getMessage());
        }
    }

    private static View findTopBarDescendant(ViewGroup root, int depth) {
        if (root == null || depth > 2) {
            return null;
        }
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = root.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (YouTubeScrollToolbarHelper.isAppBarLayoutClass(ch) || isSubclassNamed(ch.getClass(), "Toolbar")) {
                return ch;
            }
            String name = getViewEntryNameLower(ch);
            if (name.contains("reel_player_header") || name.contains("reel_top_bar")
                    || name.equals("toolbar") || name.equals("action_bar")) {
                return ch;
            }
            if (ch instanceof ViewGroup && !isEdgeToEdgeScrollContainer((ViewGroup) ch)) {
                View found = findTopBarDescendant((ViewGroup) ch, depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static ViewGroup findDirectFullHeightScroller(ViewGroup parent, int screenHeight) {
        int count = parent.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = parent.getChildAt(i);
            if (ch instanceof ViewGroup && ch.getVisibility() == View.VISIBLE
                    && ch.getHeight() >= (int) (screenHeight * 0.45f)
                    && isEdgeToEdgeScrollContainer((ViewGroup) ch)) {
                return (ViewGroup) ch;
            }
        }
        return null;
    }

    /**
     * Idempotent safe top padding: records the original base padding/height ONCE and always
     * computes target = basePadTop + neededPx, so repeated calls or fragment reuses NEVER
     * double-pad and NEVER stay stuck at 0 if YouTube resets padding.
     */
    private static void applyIdempotentTopPadding(View target, int neededPx) {
        if (target == null || neededPx <= 0) {
            return;
        }
        try {
            PadRecord rec = padRecords.get(target);
            if (rec == null) {
                ViewGroup.LayoutParams lp = target.getLayoutParams();
                int baseH = lp != null ? lp.height : ViewGroup.LayoutParams.WRAP_CONTENT;
                boolean fixed = baseH > 0;
                int basePad = target.getPaddingTop();
                // If YouTube already applied ~1x statusBarH, treat basePadTop as 0 so we don't double-pad.
                int sbH = YouTubeFullscreenFilter.cachedStatusBarHeightPx;
                if (sbH > 0 && basePad >= (sbH * 3) / 4 && basePad <= sbH + YouTubeFullscreenFilter.dpToPx(target.getResources(), 16)) {
                    basePad = 0;
                    if (fixed && baseH > sbH) {
                        baseH -= sbH;
                    }
                }
                rec = new PadRecord(basePad, baseH, fixed);
                padRecords.put(target, rec);
            }
            int desiredPad = rec.basePadTop + neededPx;
            if (target.getPaddingTop() != desiredPad) {
                target.setPadding(
                        target.getPaddingLeft(),
                        desiredPad,
                        target.getPaddingRight(),
                        target.getPaddingBottom()
                );
            }
            if (rec.hadFixedHeight) {
                ViewGroup.LayoutParams lp = target.getLayoutParams();
                int desiredH = rec.baseLpHeight + neededPx;
                if (lp != null && lp.height != desiredH) {
                    lp.height = desiredH;
                    target.setLayoutParams(lp);
                }
            }
            rec.appliedPx = neededPx;
        } catch (Exception ex) {
            Logger.printDebug(() -> "applyIdempotentTopPadding failed: " + ex.getMessage());
        }
    }

    private static void clearStatusBarScrimsInTree(
            View view,
            View decorRoot,
            int screenWidth,
            int screenHeight,
            int decorTop,
            int statusBarHeight,
            YouTubeFullscreenFilter.ActivityState state,
            boolean insideReel,
            int depth,
            int[] loc
    ) {
        if (view == null || depth > 24) {
            return;
        }
        if (view.getVisibility() == View.GONE) {
            return;
        }

        String resNameLower = getViewEntryNameLower(view);
        if (!insideReel && isPortraitNormalPlayerContainer(view, resNameLower, screenHeight)) {
            return;
        }

        boolean nextInsideReel = insideReel || isReelOrShortsView(view, resNameLower);
        if (nextInsideReel && !YouTubeAddonSettings.TSB_TRANSPARENT_SHORTS.get()) {
            return;
        }

        boolean suppressScrims = YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get();
        boolean transparentTopBar = YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.get();
        int extraTopPx = YouTubeFullscreenFilter.dpToPx(
                view.getResources(),
                Math.max(0, YouTubeAddonSettings.TSB_EXTRA_TOP_PADDING_DP.get())
        );

        // 1. Check known status-bar spacer / scrim IDs at ANY depth.
        boolean isNonMediaLeaf = !(view instanceof TextView)
                && !(view instanceof ImageView)
                && !(view instanceof EditText)
                && !(view instanceof Button)
                && !(view instanceof ProgressBar)
                && !(view instanceof SurfaceView)
                && !(view instanceof TextureView);
        if (suppressScrims && isKnownStatusBarSpacerView(view, resNameLower) && isNonMediaLeaf) {
            if (!(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() == 0) {
                silenceStatusBarScrimView(view);
                suppressedTopScrims.add(view);
                return;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            Class<?> cls = vg.getClass();

            // 2. Clear canvas-drawn status bar scrims via BOTH public setters AND R8-immune Drawable field scan.
            boolean isCoordinator = isSubclassNamed(cls, "CoordinatorLayout");
            boolean isAppBar = YouTubeScrollToolbarHelper.isAppBarLayoutClass(vg);
            boolean isCollapsing = isSubclassNamed(cls, "CollapsingToolbarLayout");
            boolean isDrawer = isSubclassNamed(cls, "DrawerLayout");
            boolean isScrimInsets = isSubclassNamed(cls, "ScrimInsetsFrameLayout");
            boolean isToolbar = isSubclassNamed(cls, "Toolbar");

            if (suppressScrims) {
                StatusBarScrimMethods methods = getCachedStatusBarScrimMethods(cls);
                if (methods != null) {
                    try {
                        if (methods.setStatusBarScrim != null) {
                            methods.setStatusBarScrim.invoke(vg, new Object[]{null});
                        }
                        if (methods.setStatusBarScrimColor != null) {
                            methods.setStatusBarScrimColor.invoke(vg, Color.TRANSPARENT);
                        }
                        if (methods.setStatusBarBackground != null) {
                            methods.setStatusBarBackground.invoke(vg, new Object[]{null});
                        }
                        if (methods.setStatusBarBackgroundColor != null) {
                            methods.setStatusBarBackgroundColor.invoke(vg, Color.TRANSPARENT);
                        }
                        if (methods.setStatusBarForeground != null) {
                            methods.setStatusBarForeground.invoke(vg, new Object[]{null});
                        }
                        if (methods.setStatusBarForegroundColor != null) {
                            methods.setStatusBarForegroundColor.invoke(vg, Color.TRANSPARENT);
                        }
                        if (methods.setInsetForeground != null) {
                            methods.setInsetForeground.invoke(vg, new Object[]{null});
                        }
                    } catch (Exception ex) {
                        Logger.printDebug(() -> "StatusBarScrimMethods invoke failed: " + ex.getMessage());
                    }
                }

                if (isCoordinator) {
                    nullDeclaredDrawableFields(vg, "CoordinatorLayout");
                }
                if (isDrawer) {
                    nullDeclaredDrawableFields(vg, "DrawerLayout");
                }
                if (isCollapsing) {
                    invokeNoThrow(vg, "setContentScrimColor", int.class, Color.TRANSPARENT);
                    invokeNoThrow(vg, "setContentScrim", Drawable.class, null);
                    nullDeclaredDrawableFields(vg, "CollapsingToolbarLayout");
                }
                if (isScrimInsets) {
                    invokeNoThrow(vg, "setDrawTopInsetForeground", boolean.class, Boolean.FALSE);
                    nullDeclaredDrawableFields(vg, "ScrimInsetsFrameLayout");
                }
                if (isAppBar) {
                    invokeNoThrow(vg, "setLiftOnScroll", boolean.class, Boolean.FALSE);
                    invokeNoThrow(vg, "setLifted", boolean.class, Boolean.FALSE);
                    nullDeclaredDrawableFields(vg, "AppBarLayout");
                }
            }

            int w = vg.getWidth();
            int h = vg.getHeight();
            boolean isScrollable = isEdgeToEdgeScrollContainer(vg);
            Resources res = vg.getResources();

            // 3. Make AppBarLayout, Toolbar, and top header bars transparent when enabled.
            boolean isTopBarNamed = isAppBar
                    || isToolbar
                    || isSubclassNamed(cls, "ActionBarContainer")
                    || resNameLower.contains("action_bar")
                    || resNameLower.contains("actionbar")
                    || resNameLower.contains("toolbar")
                    || resNameLower.contains("app_bar")
                    || resNameLower.contains("appbar")
                    || resNameLower.contains("top_bar")
                    || resNameLower.contains("topbar")
                    || resNameLower.contains("reel_player_header");

            if (transparentTopBar && isTopBarNamed && !isScrollable && vg.isShown()
                    && w >= (int) (screenWidth * 0.80f)
                    && h > 0 && h <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 128)) {
                vg.getLocationOnScreen(loc);
                int vTop = loc[1] - decorTop;
                if (vTop <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 64)) {
                    clearTopBarOpaqueBackground(vg);
                    clearedTopBarViews.add(vg);
                    unclipContainer(vg);
                    if (isAppBar) {
                        int abCount = vg.getChildCount();
                        for (int i = 0; i < abCount; i++) {
                            View abChild = vg.getChildAt(i);
                            if (abChild != null && abChild.getVisibility() == View.VISIBLE
                                    && !(abChild instanceof TextView) && !(abChild instanceof ImageView)
                                    && abChild.getWidth() >= (int) (screenWidth * 0.80f)
                                    && abChild.getHeight() > 0
                                    && abChild.getHeight() <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 96)) {
                                String chName = getViewEntryNameLower(abChild);
                                if (!chName.contains("chip") && !chName.contains("search_box")) {
                                    clearTopBarOpaqueBackground(abChild);
                                    clearedTopBarViews.add(abChild);
                                }
                            }
                        }
                    }
                }
            }

            // 4. Enable edge-to-edge scrolling & transfer blocking status-bar top insets idempotently.
            if (vg.isShown() && vg != decorRoot && vg.getId() != android.R.id.content
                    && w >= (int) (screenWidth * 0.85f) && h >= (int) (screenHeight * 0.45f)) {
                vg.getLocationOnScreen(loc);
                int vTop = loc[1] - decorTop;
                if (vTop >= -12 && vTop <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 18)) {
                    int minSb = Math.max(8, statusBarHeight - YouTubeFullscreenFilter.dpToPx(res, 10));
                    int maxSb = statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 20);

                    if (isScrollable) {
                        unclipContainer(vg);
                        ViewGroup.LayoutParams lp = vg.getLayoutParams();
                        if (lp instanceof ViewGroup.MarginLayoutParams) {
                            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                            if (mlp.topMargin >= minSb && mlp.topMargin <= maxSb) {
                                int shifted = mlp.topMargin;
                                mlp.topMargin = 0;
                                vg.setLayoutParams(mlp);
                                if (!nextInsideReel) {
                                    applyIdempotentTopPadding(vg, shifted + extraTopPx);
                                }
                            }
                        }
                        if (nextInsideReel && vg.getPaddingTop() >= minSb && vg.getPaddingTop() <= maxSb) {
                            vg.setPadding(vg.getPaddingLeft(), 0, vg.getPaddingRight(), vg.getPaddingBottom());
                        }
                    } else {
                        int pTop = vg.getPaddingTop();
                        int mTop = 0;
                        ViewGroup.LayoutParams lp = vg.getLayoutParams();
                        if (lp instanceof ViewGroup.MarginLayoutParams) {
                            mTop = ((ViewGroup.MarginLayoutParams) lp).topMargin;
                        }
                        int blockingInset = (pTop >= minSb && pTop <= maxSb)
                                ? pTop
                                : ((mTop >= minSb && mTop <= maxSb) ? mTop : 0);

                        if (blockingInset > 0) {
                            View topBarChild = findTopBarDescendant(vg, 0);
                            if (topBarChild != null) {
                                applyIdempotentTopPadding(topBarChild, blockingInset + extraTopPx);
                                clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb);
                                forceStripTopInsetViews.add(vg);
                                unclipContainer(vg);
                            } else if (nextInsideReel) {
                                clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb);
                                forceStripTopInsetViews.add(vg);
                                unclipContainer(vg);
                            } else {
                                ViewGroup scrollerChild = findDirectFullHeightScroller(vg, screenHeight);
                                if (scrollerChild != null) {
                                    applyIdempotentTopPadding(scrollerChild, blockingInset + extraTopPx);
                                    unclipContainer(scrollerChild);
                                    clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb);
                                    forceStripTopInsetViews.add(vg);
                                    unclipContainer(vg);
                                } else if (isCoordinator
                                        || vg.getId() == YouTubeFullscreenFilter.paneFragmentContainerId
                                        || resNameLower.contains("watch_while")
                                        || resNameLower.contains("next_gen_watch")) {
                                    clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb);
                                    forceStripTopInsetViews.add(vg);
                                    unclipContainer(vg);
                                }
                            }
                        } else if (isCoordinator
                                || vg.getId() == YouTubeFullscreenFilter.paneFragmentContainerId
                                || nextInsideReel) {
                            unclipContainer(vg);
                        }
                    }
                }
            }

            // 5. Empty ViewGroup scrim pinned at y == 0 with status-bar height.
            int count = vg.getChildCount();
            if (count == 0) {
                if (suppressScrims) {
                    maybeSilenceTopStatusBarLeafScrim(vg, screenWidth, decorTop, statusBarHeight, loc);
                }
                return;
            }

            // Skip descending into non-Shorts RecyclerView feed items (zero overhead & never touches cards).
            if (isSubclassNamed(cls, "RecyclerView") && !nextInsideReel) {
                return;
            }

            for (int i = 0; i < count; i++) {
                clearStatusBarScrimsInTree(
                        vg.getChildAt(i),
                        decorRoot,
                        screenWidth,
                        screenHeight,
                        decorTop,
                        statusBarHeight,
                        state,
                        nextInsideReel,
                        depth + 1,
                        loc
                );
            }
            return;
        }

        if (suppressScrims) {
            maybeSilenceTopStatusBarLeafScrim(view, screenWidth, decorTop, statusBarHeight, loc);
        }
    }

    private static void maybeSilenceTopStatusBarLeafScrim(
            View view,
            int screenWidth,
            int decorTop,
            int statusBarHeight,
            int[] loc
    ) {
        if (view instanceof TextView
                || view instanceof ImageView
                || view instanceof EditText
                || view instanceof Button
                || view instanceof ProgressBar
                || view instanceof SurfaceView
                || view instanceof TextureView) {
            return;
        }
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0f) {
            return;
        }
        int w = view.getWidth();
        int h = view.getHeight();
        Resources res = view.getResources();
        if (w < (int) (screenWidth * 0.80f)) {
            return;
        }
        int minH = Math.max(8, statusBarHeight - YouTubeFullscreenFilter.dpToPx(res, 12));
        int maxH = statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 20);
        if (h < minH || h > maxH) {
            return;
        }
        view.getLocationOnScreen(loc);
        int vTop = loc[1] - decorTop;
        int vBottom = vTop + h;
        if (vTop >= -YouTubeFullscreenFilter.dpToPx(res, 6)
                && vTop <= YouTubeFullscreenFilter.dpToPx(res, 8)
                && vBottom <= maxH) {
            silenceStatusBarScrimView(view);
            suppressedTopScrims.add(view);
        }
    }

    private static StatusBarScrimMethods getCachedStatusBarScrimMethods(Class<?> cls) {
        synchronized (STATUS_BAR_SCRIM_CACHE) {
            StatusBarScrimMethods cached = STATUS_BAR_SCRIM_CACHE.get(cls);
            if (cached != null) {
                return cached == NO_SCRIM_METHODS ? null : cached;
            }
        }
        Method setScrim = findPublicMethod(cls, "setStatusBarScrim", Drawable.class);
        Method setScrimColor = findPublicMethod(cls, "setStatusBarScrimColor", int.class);
        Method setBg = findPublicMethod(cls, "setStatusBarBackground", Drawable.class);
        Method setBgColor = findPublicMethod(cls, "setStatusBarBackgroundColor", int.class);
        Method setFg = findPublicMethod(cls, "setStatusBarForeground", Drawable.class);
        Method setFgColor = findPublicMethod(cls, "setStatusBarForegroundColor", int.class);
        Method setInsetFg = findPublicMethod(cls, "setInsetForeground", Drawable.class);

        StatusBarScrimMethods resolved = (setScrim != null || setScrimColor != null || setBg != null
                || setBgColor != null || setFg != null || setFgColor != null || setInsetFg != null)
                ? new StatusBarScrimMethods(setScrim, setScrimColor, setBg, setBgColor, setFg, setFgColor, setInsetFg)
                : NO_SCRIM_METHODS;
        synchronized (STATUS_BAR_SCRIM_CACHE) {
            STATUS_BAR_SCRIM_CACHE.put(cls, resolved);
        }
        return resolved == NO_SCRIM_METHODS ? null : resolved;
    }

    @Nullable
    private static Method findPublicMethod(Class<?> cls, String name, Class<?> paramType) {
        try {
            Method m = cls.getMethod(name, paramType);
            m.setAccessible(true);
            return m;
        } catch (NoSuchMethodException ex) {
            return null;
        } catch (Exception ex) {
            Logger.printDebug(() -> "findPublicMethod(" + name + ") failed: " + ex.getMessage());
            return null;
        }
    }

    private static final class StatusBarScrimMethods {
        final Method setStatusBarScrim;
        final Method setStatusBarScrimColor;
        final Method setStatusBarBackground;
        final Method setStatusBarBackgroundColor;
        final Method setStatusBarForeground;
        final Method setStatusBarForegroundColor;
        final Method setInsetForeground;

        StatusBarScrimMethods(
                Method setStatusBarScrim,
                Method setStatusBarScrimColor,
                Method setStatusBarBackground,
                Method setStatusBarBackgroundColor,
                Method setStatusBarForeground,
                Method setStatusBarForegroundColor,
                Method setInsetForeground
        ) {
            this.setStatusBarScrim = setStatusBarScrim;
            this.setStatusBarScrimColor = setStatusBarScrimColor;
            this.setStatusBarBackground = setStatusBarBackground;
            this.setStatusBarBackgroundColor = setStatusBarBackgroundColor;
            this.setStatusBarForeground = setStatusBarForeground;
            this.setStatusBarForegroundColor = setStatusBarForegroundColor;
            this.setInsetForeground = setInsetForeground;
        }
    }
}
