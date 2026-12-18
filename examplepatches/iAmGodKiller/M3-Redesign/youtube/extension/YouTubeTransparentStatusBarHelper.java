package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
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
import android.widget.FrameLayout;
import android.widget.ImageButton;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Transparent status bar & edge-to-edge controller for YouTube.
 *
 * Key architectural guarantees (modeled on YouTube Music's proven TransparentStatusBarFilter):
 * 1. Complete Shorts & WatchWhile isolation:
 *    - WatchWhile / next_gen_watch_container and android.R.id.content ALWAYS receive real,
 *      unstripped WindowInsets so YouTube's internal insets dispatcher and players stay intact.
 *    - Whenever the Shorts player is active (either via the Shorts PivotBar tab OR by opening
 *      a Short from any feed), all inset interception, clipping changes, scrim clearing, and
 *      layout passes suspend immediately and restore shared container clipping, so Shorts runs
 *      100% identically to native YouTube with zero glitches or misalignment.
 * 2. Real native backgrounds only (zero fake painted color strips):
 *    - Neutral/transparent toolbars (Home, Subscriptions, Search) are offset via idempotent
 *      lp.topMargin so fixed 56dp Toolbar height and typography are never squished.
 *    - Tall hero headers (You tab) clear only flat neutral wrapper surfaces so native ambient
 *      gradients flow seamlessly from y = 0 behind the status bar.
 *    - Colored/gradient headers & Playlist backdrops stretch their REAL native bounds to y = 0
 *      (using idempotent paddingTop + guarded fixed lp.height on colored bars and real backdrop
 *      pulling) while keeping the Playlist Toolbar (<-, search, :) strictly at y = statusBarH.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class YouTubeTransparentStatusBarHelper {

    private static final int MAX_ENTRY_NAME_CACHE = 512;
    private static final int MAX_CONSECUTIVE_PREDRAW_SKIPS = 3;
    private static final long DEFERRED_ANIM_SETTLE_MS = 220L;
    private static volatile String lastTsbDebugSignature = "";

    private static void logTsbDebugOnce(String sig, String msg) {
        if (!sig.equals(lastTsbDebugSignature)) {
            lastTsbDebugSignature = sig;
            Logger.printDebug(() -> "[TSB] " + msg);
        }
    }

    private static volatile boolean shortsModeActive = false;

    // Captured native Window state so entering Shorts or toggling TSB OFF restores Window 100% cleanly.
    private static boolean hasOrigCutoutMode = false;
    private static int origCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT;
    private static boolean hasLastAppStatusBarColor = false;
    private static int lastAppStatusBarColor = Color.TRANSPARENT;
    private static boolean hasLastAppDecorFits = false;
    private static boolean lastAppDecorFits = true;
    private static boolean hasLastAppStatusBarContrast = false;
    private static boolean lastAppStatusBarContrast = false;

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

    // Idempotent topMargin tracking for neutral/transparent top bars & Search bars.
    private static final Map<View, MarginRecord> marginRecords = new WeakHashMap<>();
    // Maps each AppBarLayout to whichever child currently owns its status-bar topMargin.
    private static final Map<ViewGroup, WeakReference<View>> appBarManagedChild = new WeakHashMap<>();
    // Idempotent safe top padding (and guarded fixed height) for hero/colored headers & scroll containers.
    private static final Map<View, PadRecord> padRecords = new WeakHashMap<>();
    // Original heights of collapsed pure status-bar spacer views so toggle-OFF restores them.
    private static final Map<View, Integer> collapsedSpacerHeights = new WeakHashMap<>();
    // Original margins/heights/padding of REAL decorative gradient backdrop views pulled up to y = 0.
    private static final Map<View, PulledBackdropRecord> pulledBackdropRecords = new WeakHashMap<>();
    // Original clipChildren/clipToPadding of shared ViewGroups so entering Shorts or toggle-OFF restores them.
    private static final Map<ViewGroup, ClipRecord> clipRecords = new WeakHashMap<>();
    // Original fitsSystemWindows of containers whose top padding we zeroed so entering Shorts or toggle-OFF restores them.
    private static final Map<View, Boolean> modifiedFitsSystemWindows = new WeakHashMap<>();
    // Original pivotY/scaleY of REAL full-bleed backdrop views inside collapsing_header_container stretched up to y = 0.
    private static final Map<View, StretchedBackdropRecord> stretchedHeroBackdrops = new WeakHashMap<>();
    // All known AppBarLayouts (YouTube has BOTH global activity-level and per-fragment AppBarLayouts).
    private static final Set<ViewGroup> trackedAppBars =
            Collections.newSetFromMap(new WeakHashMap<>());
    // Active collapsing_header_container hero headers (e.g. Playlist) guarded in O(1) during onPreDraw.
    private static final Set<ViewGroup> trackedCollapsingHeaders =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static final HashMap<Class<?>, StatusBarScrimMethods> STATUS_BAR_SCRIM_CACHE = new HashMap<>();
    private static final StatusBarScrimMethods NO_SCRIM_METHODS =
            new StatusBarScrimMethods(null, null, null, null, null, null, null);
    private static final HashMap<Class<?>, Method> SHAPE_FILL_COLOR_CACHE = new HashMap<>();
    private static final HashMap<Class<?>, Method> LITHO_DRAWABLES_METHOD_CACHE = new HashMap<>();
    private static final HashMap<Class<?>, Field[]> VIEW_DRAWABLE_FIELDS_CACHE = new HashMap<>();
    private static final Field[] NO_DRAWABLE_FIELDS = new Field[0];
    private static final Method NO_FILL_METHOD;
    private static final Map<Integer, String> entryNameCache = new HashMap<>(128);
    private static final int[] tmpLoc = new int[2];

    static {
        Method sentinel = null;
        try {
            sentinel = Object.class.getMethod("toString");
        } catch (NoSuchMethodException ex) {
            Logger.printDebug(() -> "NO_FILL_METHOD sentinel init failed: " + ex.getMessage());
        }
        NO_FILL_METHOD = sentinel;
    }

    private static final class MarginRecord {
        final int baseTopMargin;
        int appliedPx;

        MarginRecord(int baseTopMargin) {
            this.baseTopMargin = baseTopMargin;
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

    private static final class PulledBackdropRecord {
        final int origTopMargin;
        final int origLpHeight;
        final int origPadTop;
        final boolean hadFixedHeight;
        final boolean addedPadding;

        PulledBackdropRecord(
                int origTopMargin,
                int origLpHeight,
                int origPadTop,
                boolean hadFixedHeight,
                boolean addedPadding
        ) {
            this.origTopMargin = origTopMargin;
            this.origLpHeight = origLpHeight;
            this.origPadTop = origPadTop;
            this.hadFixedHeight = hadFixedHeight;
            this.addedPadding = addedPadding;
        }
    }

    private static final class ClipRecord {
        final boolean origClipChildren;
        final boolean origClipToPadding;
        final boolean origClipToOutline;
        boolean modifiedClipBounds;

        ClipRecord(boolean origClipChildren, boolean origClipToPadding, boolean origClipToOutline) {
            this.origClipChildren = origClipChildren;
            this.origClipToPadding = origClipToPadding;
            this.origClipToOutline = origClipToOutline;
        }
    }

    private static final class StretchedBackdropRecord {
        final float origPivotY;
        final float origScaleY;

        StretchedBackdropRecord(float origPivotY, float origScaleY) {
            this.origPivotY = origPivotY;
            this.origScaleY = origScaleY;
        }
    }

    private YouTubeTransparentStatusBarHelper() {
    }

    private static boolean isActive() {
        return YouTubeFullscreenFilter.transparentStatusBarEnabled
                && YouTubeAddonSettings.TSB_ENABLED.get();
    }

    static boolean isShortsModeActive() {
        return shortsModeActive || YouTubeLibraryIconHelper.isShortsTabSelected();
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

    /**
     * Notified immediately from PivotBar tab selection so Shorts enters native pass-through mode
     * BEFORE its fragment inflates and dispatches WindowInsets.
     */
    static void onShortsTabStateChanged(boolean shortsSelected) {
        if (!isActive()) {
            shortsModeActive = false;
            return;
        }
        if (shortsSelected) {
            enterShortsPassThroughMode();
        } else if (shortsModeActive) {
            shortsModeActive = false;
            Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                YouTubeFullscreenFilter.ActivityState state = YouTubeFullscreenFilter.getState(act);
                state.shortsActive = false;
                state.tsbLayoutDirty = true;
            }
        }
    }

    private static void enterShortsPassThroughMode() {
        boolean wasActive = shortsModeActive;
        shortsModeActive = true;
        Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        YouTubeFullscreenFilter.ActivityState state = YouTubeFullscreenFilter.getState(act);
        state.shortsActive = true;
        if (!wasActive) {
            Window w = act.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            restoreWindowStateForNative(act, w);
            restoreSharedContainersForShorts(decor, state);
            if (decor != null && decor.isAttachedToWindow()) {
                final WeakReference<View> decRef = new WeakReference<>(decor);
                decor.post(() -> {
                    View d = decRef.get();
                    if (d != null && d.isAttachedToWindow() && shortsModeActive) {
                        d.requestApplyInsets();
                    }
                });
            }
        }
    }

    private static void restoreWindowStateForNative(@Nullable Activity act, @Nullable Window window) {
        if (window == null) {
            return;
        }
        try {
            boolean fullscreenPatchForcingCutout = YouTubeFullscreenFilter.removeTopBlackBarEnabled
                    && YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get();
            if (hasOrigCutoutMode && !fullscreenPatchForcingCutout && Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams attrs = window.getAttributes();
                if (attrs != null && attrs.layoutInDisplayCutoutMode != origCutoutMode) {
                    attrs.layoutInDisplayCutoutMode = origCutoutMode;
                    window.setAttributes(attrs);
                }
            }
            if (hasLastAppStatusBarColor && window.getStatusBarColor() != lastAppStatusBarColor) {
                window.setStatusBarColor(lastAppStatusBarColor);
            }
            if (hasLastAppStatusBarContrast && Build.VERSION.SDK_INT >= 29
                    && window.isStatusBarContrastEnforced() != lastAppStatusBarContrast) {
                window.setStatusBarContrastEnforced(lastAppStatusBarContrast);
            }
            if (hasLastAppDecorFits && Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(lastAppDecorFits);
            }
            if (act != null) {
                YouTubeFullscreenFilter.getState(act).tsbDecorFitsDisabled = false;
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "restoreWindowStateForNative failed: " + ex.getMessage());
        }
    }

    private static void restoreSharedContainersForShorts(
            @Nullable View decor,
            @Nullable YouTubeFullscreenFilter.ActivityState state
    ) {
        try {
            // Perform a complete, reversible restore of ALL shared view mutations (margins, padding,
            // spacers, scrims, backdrops, clipping, clipBounds, fitsSystemWindows) so the Shorts player
            // and its shared AppBar/toolbar containers render 100% identically to TSB = OFF!
            restoreAllViewMutations(decor, state, true);
        } catch (Exception ex) {
            Logger.printDebug(() -> "restoreSharedContainersForShorts failed: " + ex.getMessage());
        }
    }

    private static void restoreStretchedHeroBackdrops() {
        if (stretchedHeroBackdrops.isEmpty()) {
            return;
        }
        ArrayList<View> views = new ArrayList<>(stretchedHeroBackdrops.keySet());
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            StretchedBackdropRecord rec = stretchedHeroBackdrops.remove(v);
            if (v == null || rec == null) {
                continue;
            }
            if (Math.abs(v.getScaleY() - rec.origScaleY) > 0.0005f) {
                v.setScaleY(rec.origScaleY);
            }
            if (Math.abs(v.getPivotY() - rec.origPivotY) > 0.5f) {
                v.setPivotY(rec.origPivotY);
            }
        }
    }

    // =========================================================================
    // Bytecode Call-Site Interception Entry Points (invoked by YouTubeFullscreenPatch.kt)
    // =========================================================================

    public static void setStatusBarColor(@Nullable Window window, int color) {
        if (window == null) {
            return;
        }
        try {
            if (YouTubeFullscreenFilter.isFullscreenBlackBarActiveForWindow(window)) {
                if (window.getStatusBarColor() != Color.TRANSPARENT) {
                    window.setStatusBarColor(Color.TRANSPARENT);
                }
                return;
            }
            boolean tracked = isTrackedYouTubeWindow(window);
            if (tracked) {
                hasLastAppStatusBarColor = true;
                lastAppStatusBarColor = color;
            }
            if (isActive() && !isShortsModeActive() && tracked) {
                if (window.getStatusBarColor() != Color.TRANSPARENT) {
                    window.setStatusBarColor(Color.TRANSPARENT);
                }
            } else if (window.getStatusBarColor() != color) {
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
                if (YouTubeFullscreenFilter.isFullscreenBlackBarActiveForWindow(window)) {
                    Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
                    YouTubeFullscreenFilter.ActivityState st = act != null
                            ? YouTubeFullscreenFilter.getState(act) : null;
                    if (st == null || !st.fullscreenDecorFitsDisabled) {
                        window.setDecorFitsSystemWindows(false);
                        if (st != null) {
                            st.fullscreenDecorFitsDisabled = true;
                        }
                    }
                    return;
                }
                boolean tracked = isTrackedYouTubeWindow(window);
                if (tracked) {
                    hasLastAppDecorFits = true;
                    lastAppDecorFits = decorFitsSystemWindows;
                }
                if (isActive() && !isShortsModeActive() && tracked) {
                    Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
                    YouTubeFullscreenFilter.ActivityState st = act != null
                            ? YouTubeFullscreenFilter.getState(act) : null;
                    if (st == null || !st.tsbDecorFitsDisabled) {
                        window.setDecorFitsSystemWindows(false);
                        if (st != null) {
                            st.tsbDecorFitsDisabled = true;
                        }
                    }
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
                if (YouTubeFullscreenFilter.isFullscreenBlackBarActiveForWindow(window)) {
                    if (window.isStatusBarContrastEnforced()) {
                        window.setStatusBarContrastEnforced(false);
                    }
                    return;
                }
                boolean tracked = isTrackedYouTubeWindow(window);
                if (tracked) {
                    hasLastAppStatusBarContrast = true;
                    lastAppStatusBarContrast = ensureContrast;
                }
                if (isActive() && !isShortsModeActive() && tracked) {
                    if (window.isStatusBarContrastEnforced()) {
                        window.setStatusBarContrastEnforced(false);
                    }
                } else if (window.isStatusBarContrastEnforced() != ensureContrast) {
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
            if (YouTubeFullscreenFilter.isFullscreenBlackBarActiveForView(view)
                    && !(listener instanceof WrappedInsetsListener)
                    && !(listener instanceof ZeroTopPassThroughListener)) {
                View.OnApplyWindowInsetsListener wrapped =
                        YouTubeFullscreenFilter.wrapFullscreenInsetsListener(view, listener);
                view.setOnApplyWindowInsetsListener(wrapped);
                return;
            }
            if (!isActive() || !isViewInTrackedWindow(view)
                    || listener instanceof WrappedInsetsListener
                    || listener instanceof ZeroTopPassThroughListener) {
                view.setOnApplyWindowInsetsListener(listener);
                return;
            }
            if (isProtectedPlayerOrNavSubtree(view)) {
                view.setOnApplyWindowInsetsListener(listener);
                return;
            }
            if (listener == null) {
                if (!shortsModeActive && forceStripTopInsetViews.contains(view)) {
                    view.setOnApplyWindowInsetsListener(ZeroTopPassThroughListener.INSTANCE);
                    wrappedInsetViews.add(view);
                } else {
                    wrappedInsetViews.remove(view);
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
        static final ZeroTopPassThroughListener INSTANCE = new ZeroTopPassThroughListener();

        @Override
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            if (insets == null || !isActive()
                    || YouTubeFullscreenFilter.isFullscreenBlackBarActiveForView(v)
                    || isProtectedPlayerOrNavSubtree(v)) {
                return v.onApplyWindowInsets(insets);
            }
            if (YouTubeLibraryIconHelper.isShortsTabSelected()) {
                if (!shortsModeActive) {
                    enterShortsPassThroughMode();
                }
                return v.onApplyWindowInsets(insets);
            }
            if (shortsModeActive) {
                return v.onApplyWindowInsets(insets);
            }
            if (!activePassThroughViews.add(v)) {
                return insets;
            }
            try {
                int topInset = extractStatusBarTop(insets, v);
                if (topInset <= 0 || !forceStripTopInsetViews.contains(v)) {
                    return v.onApplyWindowInsets(insets);
                }
                WindowInsets res = v.onApplyWindowInsets(stripStatusBarTopFromInsets(insets));
                clearTopPaddingOrMarginIfStatusBarSized(v, getMaxStatusBarTolerance(v, topInset));
                return restoreTopInset(res, insets);
            } catch (Exception ex) {
                Logger.printDebug(() -> "ZeroTopPassThroughListener failure: " + ex.getMessage());
                return insets;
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
            if (insets == null || !isActive()
                    || YouTubeFullscreenFilter.isFullscreenBlackBarActiveForView(v)
                    || isProtectedPlayerOrNavSubtree(v)) {
                return delegate.onApplyWindowInsets(v, insets);
            }
            if (YouTubeLibraryIconHelper.isShortsTabSelected()) {
                if (!shortsModeActive) {
                    enterShortsPassThroughMode();
                }
                return delegate.onApplyWindowInsets(v, insets);
            }
            if (shortsModeActive) {
                return delegate.onApplyWindowInsets(v, insets);
            }

            try {
                markTrackedStateDirty();

                int topInset = extractStatusBarTop(insets, v);
                if (topInset <= 0) {
                    return delegate.onApplyWindowInsets(v, insets);
                }

                String resName = getViewEntryNameLower(v);
                Class<?> cls = v.getClass();
                int maxTol = getMaxStatusBarTolerance(v, topInset);
                int extraPx = getExtraTopPaddingPx(v);
                int desiredTop = topInset + extraPx;

                // 1a. System chrome, android.R.id.content, AccessibilityLayer, and WatchWhile:
                //     ALWAYS pass REAL, UNSTRIPPED WindowInsets to delegate so YouTube's internal
                //     root insets dispatcher (used by Shorts & Watch players) stays 100% accurate!
                boolean isRootOrWrapper = isSystemChromeAboveContent(v)
                        || isAboveWatchWhile(v)
                        || isWatchWhileContainer(v);
                if (isRootOrWrapper) {
                    WindowInsets result = delegate.onApplyWindowInsets(v, insets);
                    clearTopPaddingOrMarginIfStatusBarSized(v, maxTol);
                    return restoreTopInset(result, insets);
                }

                // 1b. Browse containers: keep container at y = 0 and forward real statusBars.top down.
                //     NEVER disable clipChildren on pane_fragment_container / CoordinatorLayout so
                //     fragment exit transitions stay cleanly clipped!
                boolean isBrowseContainer = forceStripTopInsetViews.contains(v)
                        || v.getId() == YouTubeFullscreenFilter.paneFragmentContainerId
                        || isSubclassNamed(cls, "CoordinatorLayout")
                        || isSubclassNamed(cls, "DrawerLayout")
                        || isSubclassNamed(cls, "FragmentContainerView")
                        || isSubclassNamed(cls, "ScrimInsetsFrameLayout");

                if (isBrowseContainer) {
                    WindowInsets result = delegate.onApplyWindowInsets(v, stripStatusBarTopFromInsets(insets));
                    clearTopPaddingOrMarginIfStatusBarSized(v, maxTol);
                    return restoreTopInset(result, insets);
                }

                // 2. AppBarLayout:
                //    - Playlist collapsing-hero headers (containing visible collapsing_header_container
                //      with full-bleed blurred backdrop ImageViews): preserve native insets and apply
                //      strict (0, 0, w, h) clipBounds so backdrop bleeds ONLY upward behind status bar.
                //    - You tab collapsing headers (no full-bleed backdrop ImageViews): preserve native
                //      Toolbar positioning and keep AppBarLayout clipChildren = true so the diagonal
                //      gradient behind AppBarLayout shines cleanly through cleared neutral surfaces.
                //    - Standard neutral/transparent toolbars (Home, Subscriptions): keep AppBarLayout
                //      at y = 0 and ALWAYS offset first visible child via lp.topMargin = desiredTop.
                if (YouTubeScrollToolbarHelper.isAppBarLayoutClass(v)) {
                    // CRITICAL: NEVER strip insets or set topMargin on a GONE/unshown AppBarLayout
                    // (e.g. watch_while_layout_coordinator_layout's GONE global #appbar_layout).
                    // Mutating a child's topMargin inside a GONE AppBarLayout caches a non-zero
                    // totalScrollRange (= statusBarH) while measuredHeight == 0, causing Material's
                    // ScrollingViewBehavior to measure pane_fragment_container +statusBarH too tall
                    // and overflow/letterbox the Shorts player!
                    if (v.getVisibility() == View.GONE || !v.isShown()) {
                        return delegate.onApplyWindowInsets(v, insets);
                    }
                    ViewGroup appBar = (ViewGroup) v;
                    trackedAppBars.add(appBar);
                    ViewGroup collapsingHdr = findVisibleCollapsingHeaderContainer(appBar, topInset);
                    boolean hasCollapsingHero = collapsingHdr != null;
                    boolean hasPlaylistBackdrop = hasCollapsingHero
                            && hasFullBleedBackdropImageInHeader(collapsingHdr, appBar.getWidth(), topInset);
                    boolean isTallHero = hasCollapsingHero || isTallHeroHeader(appBar, topInset);
                    boolean isColored = !hasCollapsingHero && hasColoredOrGradientHeaderInAppBar(appBar, topInset);
                    if (YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
                        clearScrimsOnViewGroup(appBar, false, true, false, false, false, isTallHero, topInset);
                    }
                    if (hasCollapsingHero) {
                        if (hasPlaylistBackdrop) {
                            unclipWithTopOnlyClipBounds(appBar, 0);
                        } else {
                            unclipPaddingOnly(appBar);
                        }
                        return delegate.onApplyWindowInsets(v, insets);
                    }
                    unclipPaddingOnly(appBar);
                    WindowInsets result = delegate.onApplyWindowInsets(v, stripStatusBarTopFromInsets(insets));
                    clearTopPaddingOrMarginIfStatusBarSized(v, maxTol);
                    if (!isTallHero && !isColored && YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.get()) {
                        clearTopBarOpaqueBackground(v, topInset);
                        clearedTopBarViews.add(v);
                    }
                    if (!isTallHero && !isColored) {
                        applyAppBarFirstChildTopMargin(appBar, desiredTop, topInset);
                    }
                    return stripStatusBarTopFromInsets(result != null ? result : insets);
                }

                // 3. CollapsingToolbarLayout (e.g. MainCollapsingToolbarLayout):
                //    - Playlist collapsing-hero headers: preserve native delegate insets so Toolbar stays at y = statusBarH,
                //      and apply strict top-only clipBounds so blurred hero backdrops bleed ONLY upward behind status bar.
                //    - You tab collapsing headers: preserve native insets so Toolbar stays cleanly at y = statusBarH.
                //    - Standard neutral headers: strip statusBars.top, zero paddingTop (preventing squished Toolbar),
                //      and ensure topMargin = desiredTop when inside an AppBarLayout so Toolbar NEVER drops to y = 0.
                //    - Standard colored headers: zero topMargin and IMMEDIATELY apply idempotent paddingTop = desiredTop.
                if (isSubclassNamed(cls, "CollapsingToolbarLayout")) {
                    // CRITICAL: Skip GONE/unshown CollapsingToolbarLayout (or child of a GONE AppBarLayout)
                    // so we NEVER poison a GONE AppBarLayout's cached totalScrollRange!
                    ViewParent ctlParent = v.getParent();
                    if (v.getVisibility() == View.GONE || !v.isShown()
                            || (ctlParent instanceof View
                            && (((View) ctlParent).getVisibility() == View.GONE || !((View) ctlParent).isShown()))) {
                        return delegate.onApplyWindowInsets(v, insets);
                    }
                    ViewGroup collapsingHdr = (v instanceof ViewGroup)
                            ? findVisibleCollapsingHeaderContainer((ViewGroup) v, topInset)
                            : null;
                    boolean hasCollapsingHero = collapsingHdr != null;
                    boolean hasPlaylistBackdrop = hasCollapsingHero
                            && hasFullBleedBackdropImageInHeader(collapsingHdr, v.getWidth(), topInset);
                    boolean isTallHero = hasCollapsingHero || isTallHeroHeader(v, topInset);
                    boolean isColored = !hasCollapsingHero && (hasColoredOrGradientBackground(v, topInset)
                            || (v instanceof ViewGroup && hasColoredInnerToolbar((ViewGroup) v, topInset)));
                    if (YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
                        clearScrimsOnViewGroup((ViewGroup) v, false, false, true, false, false, isTallHero, topInset);
                    }
                    if (hasCollapsingHero) {
                        if (hasPlaylistBackdrop) {
                            unclipWithTopOnlyClipBounds(v, desiredTop);
                        } else {
                            unclipPaddingOnly(v);
                        }
                        return delegate.onApplyWindowInsets(v, insets);
                    }
                    unclipPaddingOnly(v);
                    WindowInsets result = delegate.onApplyWindowInsets(v, stripStatusBarTopFromInsets(insets));
                    if (isColored && !isTallHero) {
                        zeroTopMargin(v);
                        View innerTb = v instanceof ViewGroup ? findToolbarInsideCollapsing((ViewGroup) v, 0) : null;
                        View colorOwner = hasColoredOrGradientBackground(v, topInset)
                                ? v : (innerTb != null ? innerTb : v);
                        setIdempotentTopPadding(colorOwner, desiredTop);
                    } else if (!isTallHero) {
                        if (v.getPaddingTop() > 0 && v.getPaddingTop() <= maxTol) {
                            zeroTopPadding(v);
                        }
                        if (ctlParent instanceof ViewGroup
                                && YouTubeScrollToolbarHelper.isAppBarLayoutClass((ViewGroup) ctlParent)) {
                            ViewGroup parentAppBar = (ViewGroup) ctlParent;
                            trackedAppBars.add(parentAppBar);
                            if (findFirstVisibleNonSpacerChild(parentAppBar, topInset) == v
                                    && parentAppBar.getPaddingTop() < getMinStatusBarPx(v, topInset)
                                    && !isInnerToolbarAlreadyOffsetAtRest(parentAppBar, v, topInset)) {
                                setIdempotentTopMargin(v, desiredTop);
                            }
                        }
                    }
                    return stripStatusBarTopFromInsets(result != null ? result : insets);
                }

                // 4. Standalone Search header / Toolbar container (NOT inside AppBarLayout):
                if (isStandaloneTopBarOrSearchContainer(v, resName)) {
                    if (hasColoredOrGradientBackground(v, topInset)) {
                        WindowInsets result = delegate.onApplyWindowInsets(v, stripStatusBarTopFromInsets(insets));
                        zeroTopMargin(v);
                        setIdempotentTopPadding(v, desiredTop);
                        return stripStatusBarTopFromInsets(result != null ? result : insets);
                    }
                    WindowInsets result = delegate.onApplyWindowInsets(v, stripStatusBarTopFromInsets(insets));
                    if (!hasAppBarAncestor(v, trackedDecorViewRef.get())
                            && !hasAncestorTopInset(v, topInset)) {
                        if (YouTubeAddonSettings.TSB_SEARCH_SAFE_PADDING.get() || !resName.contains("search")) {
                            applyTopBarOffset(v, desiredTop);
                        }
                    }
                    if (YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.get()
                            && !resName.contains("search_box")) {
                        clearTopBarOpaqueBackground(v, topInset);
                        clearedTopBarViews.add(v);
                    }
                    return stripStatusBarTopFromInsets(result != null ? result : insets);
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "WrappedInsetsListener guard fallback: " + ex.getMessage());
            }

            return delegate.onApplyWindowInsets(v, insets);
        }
    }

    private static void markTrackedStateDirty() {
        Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            YouTubeFullscreenFilter.ActivityState state = YouTubeFullscreenFilter.getState(act);
            if (state != null) {
                state.tsbLayoutDirty = true;
            }
        }
    }

    private static WindowInsets stripStatusBarTopFromInsets(WindowInsets insets) {
        if (insets == null) {
            return null;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets sb = insets.getInsets(WindowInsets.Type.statusBars());
                Insets sbIgn = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars());
                Insets dc = insets.getInsets(WindowInsets.Type.displayCutout());
                Insets dcIgn = insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout());
                if (sb.top == 0 && sbIgn.top == 0 && dc.top == 0 && dcIgn.top == 0) {
                    return insets;
                }
                // On API 30+, ONLY update statusBars and displayCutout types. Never call the
                // deprecated setSystemWindowInsets()/setStableInsets() here: in AOSP they invoke
                // assignCompatInsets() which copies compat bottom (= max(navBar, IME)) directly
                // into Type.navigationBars(), causing Search suggestions to double-apply keyboard height!
                WindowInsets.Builder builder = new WindowInsets.Builder(insets);
                if (sb.top != 0) {
                    builder.setInsets(WindowInsets.Type.statusBars(), Insets.of(sb.left, 0, sb.right, sb.bottom));
                }
                if (sbIgn.top != 0) {
                    builder.setInsetsIgnoringVisibility(
                            WindowInsets.Type.statusBars(),
                            Insets.of(sbIgn.left, 0, sbIgn.right, sbIgn.bottom)
                    );
                }
                if (dc.top != 0) {
                    builder.setInsets(WindowInsets.Type.displayCutout(), Insets.of(dc.left, 0, dc.right, dc.bottom));
                }
                if (dcIgn.top != 0) {
                    builder.setInsetsIgnoringVisibility(
                            WindowInsets.Type.displayCutout(),
                            Insets.of(dcIgn.left, 0, dcIgn.right, dcIgn.bottom)
                    );
                }
                return builder.build();
            }
            if (Build.VERSION.SDK_INT == 29) {
                Insets sys = insets.getSystemWindowInsets();
                Insets stable = insets.getStableInsets();
                if (sys.top == 0 && stable.top == 0) {
                    return insets;
                }
                WindowInsets.Builder builder = new WindowInsets.Builder(insets);
                if (sys.top != 0) {
                    builder.setSystemWindowInsets(Insets.of(sys.left, 0, sys.right, sys.bottom));
                }
                if (stable.top != 0) {
                    builder.setStableInsets(Insets.of(stable.left, 0, stable.right, stable.bottom));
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

    private static WindowInsets restoreTopInset(@Nullable WindowInsets result, WindowInsets original) {
        if (original == null) {
            return result;
        }
        if (result == null) {
            return original;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets origSb = original.getInsets(WindowInsets.Type.statusBars());
                Insets origSbIgn = original.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars());
                Insets origDc = original.getInsets(WindowInsets.Type.displayCutout());
                Insets origDcIgn = original.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout());
                Insets resSb = result.getInsets(WindowInsets.Type.statusBars());
                Insets resSbIgn = result.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars());
                Insets resDc = result.getInsets(WindowInsets.Type.displayCutout());
                Insets resDcIgn = result.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout());
                boolean needCutoutObj = original.getDisplayCutout() != null && result.getDisplayCutout() == null;
                boolean needSbVisible = original.isVisible(WindowInsets.Type.statusBars())
                        && !result.isVisible(WindowInsets.Type.statusBars());
                if (resSb.top >= origSb.top && resSbIgn.top >= origSbIgn.top
                        && resDc.top >= origDc.top && resDcIgn.top >= origDcIgn.top
                        && !needCutoutObj && !needSbVisible) {
                    return result;
                }
                // On API 30+, ONLY restore statusBars and displayCutout types so result's exact
                // navigationBars and IME insets (and whether they were consumed) remain 100% intact.
                WindowInsets.Builder builder = new WindowInsets.Builder(result);
                if (resSb.top < origSb.top) {
                    builder.setInsets(
                            WindowInsets.Type.statusBars(),
                            Insets.of(resSb.left, origSb.top, resSb.right, resSb.bottom)
                    );
                }
                if (resSbIgn.top < origSbIgn.top) {
                    builder.setInsetsIgnoringVisibility(
                            WindowInsets.Type.statusBars(),
                            Insets.of(resSbIgn.left, origSbIgn.top, resSbIgn.right, resSbIgn.bottom)
                    );
                }
                if (resDc.top < origDc.top) {
                    builder.setInsets(
                            WindowInsets.Type.displayCutout(),
                            Insets.of(resDc.left, origDc.top, resDc.right, resDc.bottom)
                    );
                }
                if (resDcIgn.top < origDcIgn.top) {
                    builder.setInsetsIgnoringVisibility(
                            WindowInsets.Type.displayCutout(),
                            Insets.of(resDcIgn.left, origDcIgn.top, resDcIgn.right, resDcIgn.bottom)
                    );
                }
                if (needSbVisible) {
                    builder.setVisible(WindowInsets.Type.statusBars(), true);
                }
                if (needCutoutObj) {
                    builder.setDisplayCutout(original.getDisplayCutout());
                }
                return builder.build();
            }
            if (Build.VERSION.SDK_INT == 29) {
                Insets origSys = original.getSystemWindowInsets();
                Insets resSys = result.getSystemWindowInsets();
                Insets origStable = original.getStableInsets();
                Insets resStable = result.getStableInsets();
                if (resSys.top >= origSys.top && resStable.top >= origStable.top) {
                    return result;
                }
                WindowInsets.Builder builder = new WindowInsets.Builder(result);
                if (resSys.top < origSys.top) {
                    builder.setSystemWindowInsets(Insets.of(resSys.left, origSys.top, resSys.right, resSys.bottom));
                }
                if (resStable.top < origStable.top) {
                    builder.setStableInsets(Insets.of(resStable.left, origStable.top, resStable.right, resStable.bottom));
                }
                return builder.build();
            }
            int origTop = original.getSystemWindowInsetTop();
            if (result.getSystemWindowInsetTop() < origTop) {
                return result.replaceSystemWindowInsets(
                        result.getSystemWindowInsetLeft(),
                        origTop,
                        result.getSystemWindowInsetRight(),
                        result.getSystemWindowInsetBottom()
                );
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "restoreTopInset failed: " + ex.getMessage());
        }
        return result;
    }

    private static int extractStatusBarTop(WindowInsets insets, View v) {
        if (insets != null) {
            try {
                if (Build.VERSION.SDK_INT >= 30) {
                    int sb = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top;
                    int dc = insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top;
                    int top = Math.max(sb, dc);
                    if (top > 0) {
                        YouTubeFullscreenFilter.cachedStatusBarHeightPx = top;
                        return top;
                    }
                } else {
                    int top = insets.getSystemWindowInsetTop();
                    if (top > 0) {
                        YouTubeFullscreenFilter.cachedStatusBarHeightPx = top;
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

    private static int getExtraTopPaddingPx(View v) {
        return YouTubeFullscreenFilter.dpToPx(
                v != null ? v.getResources() : null,
                Math.max(0, YouTubeAddonSettings.TSB_EXTRA_TOP_PADDING_DP.get())
        );
    }

    private static int getMinStatusBarPx(View v, int sbHeight) {
        return Math.max(8, sbHeight - YouTubeFullscreenFilter.dpToPx(v != null ? v.getResources() : null, 10));
    }

    private static int getMaxStatusBarTolerance(View v, int sbHeight) {
        int sb = sbHeight > 0
                ? sbHeight
                : (YouTubeFullscreenFilter.cachedStatusBarHeightPx > 0
                ? YouTubeFullscreenFilter.cachedStatusBarHeightPx
                : YouTubeFullscreenFilter.readStatusBarHeightPx(v != null ? v.getResources() : null));
        return Math.max(sb, YouTubeFullscreenFilter.dpToPx(v != null ? v.getResources() : null, 24))
                + YouTubeFullscreenFilter.dpToPx(v != null ? v.getResources() : null, 24);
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
                    shortsModeActive = false;
                    restoreWindowStateForNative(act, w);
                    restoreNativeState(decor, state);
                    return;
                }

                state.tsbLayoutDirty = true;
                state.tsbConsecutivePreDrawSkips = 0;
                applyTransparentStatusBarInternal(act, decor, state);
                decor.requestApplyInsets();
            } catch (Exception ex) {
                Logger.printException(() -> "YouTube TSB refreshFromSettings failure", ex);
            }
        });
    }

    private static void restoreNativeState(View decor, YouTubeFullscreenFilter.ActivityState state) {
        restoreAllViewMutations(decor, state, false);
    }

    private static void restoreAllViewMutations(
            @Nullable View decor,
            @Nullable YouTubeFullscreenFilter.ActivityState state,
            boolean keepShortsActive
    ) {
        try {
            if (state != null && state.tsbDeferredSyncRunnable != null && decor != null) {
                decor.removeCallbacks(state.tsbDeferredSyncRunnable);
                state.tsbDeferredSyncRunnable = null;
            }
            // Restore all idempotent topMargin records on top bars.
            ArrayList<View> margined = new ArrayList<>(marginRecords.keySet());
            for (int i = 0; i < margined.size(); i++) {
                View v = margined.get(i);
                MarginRecord rec = marginRecords.remove(v);
                if (v == null || rec == null) continue;
                ViewGroup.LayoutParams lp = v.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    if (mlp.topMargin != rec.baseTopMargin) {
                        mlp.topMargin = rec.baseTopMargin;
                        v.setLayoutParams(mlp);
                        ViewParent p = v.getParent();
                        if (p instanceof View) {
                            ((View) p).requestLayout();
                            ViewParent gp = p.getParent();
                            if (gp instanceof View) {
                                ((View) gp).requestLayout();
                            }
                        }
                    }
                }
            }
            appBarManagedChild.clear();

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

            // Restore collapsed status-bar spacer heights.
            ArrayList<View> spacers = new ArrayList<>(collapsedSpacerHeights.keySet());
            for (int i = 0; i < spacers.size(); i++) {
                View s = spacers.get(i);
                Integer origH = collapsedSpacerHeights.remove(s);
                if (s != null && origH != null) {
                    ViewGroup.LayoutParams lp = s.getLayoutParams();
                    if (lp != null && lp.height != origH) {
                        lp.height = origH;
                        s.setLayoutParams(lp);
                    }
                    if (s.getVisibility() == View.GONE) {
                        s.setVisibility(View.VISIBLE);
                    }
                }
            }

            // Restore suppressed scrim views.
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

            // Restore pulled REAL decorative gradient backdrops.
            ArrayList<View> backdrops = new ArrayList<>(pulledBackdropRecords.keySet());
            for (int i = 0; i < backdrops.size(); i++) {
                View b = backdrops.get(i);
                PulledBackdropRecord rec = pulledBackdropRecords.remove(b);
                if (b == null || rec == null) continue;
                if (rec.addedPadding && b.getPaddingTop() != rec.origPadTop) {
                    b.setPadding(b.getPaddingLeft(), rec.origPadTop, b.getPaddingRight(), b.getPaddingBottom());
                }
                ViewGroup.LayoutParams lp = b.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    boolean changed = false;
                    if (mlp.topMargin != rec.origTopMargin) {
                        mlp.topMargin = rec.origTopMargin;
                        changed = true;
                    }
                    if (rec.hadFixedHeight && mlp.height != rec.origLpHeight) {
                        mlp.height = rec.origLpHeight;
                        changed = true;
                    }
                    if (changed) {
                        b.setLayoutParams(mlp);
                    }
                }
            }

            // Restore clipChildren / clipToPadding / clipToOutline / clipBounds.
            ArrayList<ViewGroup> clipped = new ArrayList<>(clipRecords.keySet());
            for (int i = 0; i < clipped.size(); i++) {
                ViewGroup vg = clipped.get(i);
                ClipRecord rec = clipRecords.remove(vg);
                if (vg == null || rec == null) continue;
                if (vg.getClipChildren() != rec.origClipChildren) {
                    vg.setClipChildren(rec.origClipChildren);
                }
                if (vg.getClipToPadding() != rec.origClipToPadding) {
                    vg.setClipToPadding(rec.origClipToPadding);
                }
                if (vg.getClipToOutline() != rec.origClipToOutline) {
                    vg.setClipToOutline(rec.origClipToOutline);
                }
                if (rec.modifiedClipBounds) {
                    vg.setClipBounds(null);
                }
            }

            // Restore fitsSystemWindows.
            ArrayList<View> fswViews = new ArrayList<>(modifiedFitsSystemWindows.keySet());
            for (int i = 0; i < fswViews.size(); i++) {
                View v = fswViews.get(i);
                Boolean orig = modifiedFitsSystemWindows.remove(v);
                if (v != null && orig != null && v.getFitsSystemWindows() != orig) {
                    v.setFitsSystemWindows(orig);
                }
            }

            // Restore stretched collapsing-hero backdrops.
            restoreStretchedHeroBackdrops();

            clearedTopBarViews.clear();
            forceStripTopInsetViews.clear();
            trackedCollapsingHeaders.clear();
            if (!keepShortsActive) {
                trackedAppBars.clear();
            }
            if (state != null) {
                state.tsbConsecutivePreDrawSkips = 0;
                state.trackedAppBarHeroMode = false;
                state.trackedAppBarColoredMode = false;
                state.shortsActive = keepShortsActive;
                if (!keepShortsActive) {
                    state.trackedAppBarRef = new WeakReference<>(null);
                    state.trackedAppBarFirstChildRef = new WeakReference<>(null);
                }
            }
            if (decor != null && decor.isAttachedToWindow()) {
                decor.requestApplyInsets();
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "restoreAllViewMutations failed: " + ex.getMessage());
        }
    }

    // =========================================================================
    // O(1) PreDraw Guard, GlobalLayout Trigger & Post-Animation Deferred Sync
    // =========================================================================

    static void makeStatusBarBackgroundTransparent(View view) {
        if (!isActive() || shortsModeActive || !YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
            return;
        }
        try {
            Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
            if (act != null && YouTubeFullscreenFilter.isFullscreenBlackBarActive(act)) {
                return;
            }
            if (view != null && !isProtectedPlayerOrNavSubtree(view)) {
                silenceStatusBarScrimView(view);
                suppressedTopScrims.add(view);
            }
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                configureTransparentStatusBarWindow(act);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "makeStatusBarBackgroundTransparent failed: " + ex.getMessage());
        }
    }

    static void configureTransparentStatusBarWindow(Activity activity) {
        if (!isActive() || shortsModeActive || activity == null
                || YouTubeFullscreenFilter.isFullscreenBlackBarActive(activity)
                || YouTubeFullscreenFilter.isFloatingOrSplitMode(activity)) {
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
                if (Build.VERSION.SDK_INT >= 28 && !hasOrigCutoutMode) {
                    hasOrigCutoutMode = true;
                    origCutoutMode = attrs.layoutInDisplayCutoutMode;
                }
                if (Build.VERSION.SDK_INT >= 30) {
                    if (attrs.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS) {
                        attrs.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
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
                YouTubeFullscreenFilter.ActivityState st = YouTubeFullscreenFilter.getState(activity);
                if (!st.tsbDecorFitsDisabled) {
                    window.setDecorFitsSystemWindows(false);
                    st.tsbDecorFitsDisabled = true;
                }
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

        state.tsbGlobalLayoutListener = () -> {
            if (isActive() && state.activityResumed) {
                state.tsbLayoutDirty = true;
            }
        };

        state.tsbPreDrawListener = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (!isActive() || !state.activityResumed) {
                    state.tsbConsecutivePreDrawSkips = 0;
                    return true;
                }
                Activity act = actRef.get();
                View dec = decorRef.get();
                if (act == null || dec == null || act.isFinishing() || act.isDestroyed()) {
                    state.tsbConsecutivePreDrawSkips = 0;
                    return true;
                }
                if (YouTubeFullscreenFilter.isFloatingOrSplitMode(act)) {
                    state.tsbConsecutivePreDrawSkips = 0;
                    return true;
                }
                // When Remove top black bar is actively hiding the status bar, stand down cleanly
                // so TSB never fights hidden-status-bar layout or injects phantom top margins.
                if (YouTubeFullscreenFilter.isFullscreenBlackBarActive(act)) {
                    state.tsbConsecutivePreDrawSkips = 0;
                    if (!state.tsbSuspendedForFullscreen) {
                        state.tsbSuspendedForFullscreen = true;
                        restoreAllViewMutations(dec, state, false);
                    }
                    return true;
                }
                if (state.tsbSuspendedForFullscreen) {
                    state.tsbSuspendedForFullscreen = false;
                    state.tsbLayoutDirty = true;
                }

                try {
                    // While Shorts is active (or Shorts PivotBar tab is selected), NEVER touch Window,
                    // scrims, margins, padding, or backgrounds!
                    if (YouTubeLibraryIconHelper.isShortsTabSelected()) {
                        if (!shortsModeActive) {
                            enterShortsPassThroughMode();
                        }
                        state.tsbConsecutivePreDrawSkips = 0;
                        return true;
                    }
                    if (shortsModeActive) {
                        state.tsbConsecutivePreDrawSkips = 0;
                        if (state.tsbLayoutDirty) {
                            state.tsbLayoutDirty = false;
                            applyTransparentStatusBarInternal(act, dec, state);
                        }
                        return true;
                    }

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
                                        && !isProtectedPlayerOrNavSubtree(scrim)
                                        && (scrim.getVisibility() == View.VISIBLE || scrim.getAlpha() > 0f)) {
                                    silenceStatusBarScrimView(scrim);
                                }
                            }
                        }
                    }

                    boolean frameMutated = false;

                    int sbHForGuard = YouTubeFullscreenFilter.cachedStatusBarHeightPx;

                    if (YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.get() && !clearedTopBarViews.isEmpty()) {
                        for (View bar : clearedTopBarViews) {
                            if (bar != null && bar.isAttachedToWindow() && bar.isShown()
                                    && !isProtectedPlayerOrNavSubtree(bar)) {
                                Drawable bg = bar.getBackground();
                                if (isFlatNeutralSurfaceDrawable(bg, bar, sbHForGuard)) {
                                    bar.setBackgroundColor(Color.TRANSPARENT);
                                }
                            }
                        }
                    }

                    // O(1) guard on managed neutral top-bar MarginRecords.
                    if (!marginRecords.isEmpty()) {
                        for (Map.Entry<View, MarginRecord> entry : marginRecords.entrySet()) {
                            View bar = entry.getKey();
                            MarginRecord rec = entry.getValue();
                            if (bar == null || rec == null || rec.appliedPx <= 0
                                    || !bar.isAttachedToWindow() || !bar.isShown()
                                    || isProtectedPlayerOrNavSubtree(bar)) {
                                continue;
                            }
                            if (sbHForGuard > 0) {
                                // Collapsing hero headers (You tab, Playlist) are governed cleanly by the
                                // trackedAppBars screen-Y invariant below; never thrash or force-clear them here.
                                if (hasCollapsingHeroInSelfOrParent(bar, sbHForGuard)) {
                                    continue;
                                }
                                if (isTallHeroHeader(bar, sbHForGuard)
                                        || hasColoredOrGradientBackground(bar, sbHForGuard)
                                        || (bar instanceof ViewGroup && hasColoredInnerToolbar((ViewGroup) bar, sbHForGuard))) {
                                    state.tsbLayoutDirty = true;
                                    continue;
                                }
                            }
                            ViewParent parentView = bar.getParent();
                            if (parentView instanceof ViewGroup
                                    && YouTubeScrollToolbarHelper.isAppBarLayoutClass((View) parentView)
                                    && ((View) parentView).getTop() < -2) {
                                // Never call setLayoutParams() on an AppBarLayout child mid-scroll.
                                continue;
                            }
                            ViewGroup.LayoutParams lp = bar.getLayoutParams();
                            if (lp instanceof ViewGroup.MarginLayoutParams) {
                                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                                int wanted = rec.baseTopMargin + rec.appliedPx;
                                if (mlp.topMargin != wanted) {
                                    mlp.topMargin = wanted;
                                    bar.setLayoutParams(mlp);
                                    frameMutated = true;
                                }
                            }
                            if (sbHForGuard > 0
                                    && stripInternalToolbarStatusBarPadding(
                                            bar,
                                            getMinStatusBarPx(bar, sbHForGuard),
                                            getMaxStatusBarTolerance(bar, sbHForGuard))) {
                                frameMutated = true;
                            }
                        }
                    }

                    // O(1) guard on fixed-height colored Toolbars using PadRecord so YouTube can never
                    // reset lp.height back to 56dp and squish icons/title text while paddingTop is applied!
                    if (!padRecords.isEmpty()) {
                        for (Map.Entry<View, PadRecord> entry : padRecords.entrySet()) {
                            View v = entry.getKey();
                            PadRecord rec = entry.getValue();
                            if (v == null || rec == null || rec.appliedPx <= 0 || !rec.hadFixedHeight
                                    || !v.isAttachedToWindow() || !v.isShown()
                                    || isProtectedPlayerOrNavSubtree(v)) {
                                continue;
                            }
                            int wantedPad = rec.basePadTop + rec.appliedPx;
                            if (v.getPaddingTop() == wantedPad) {
                                ViewGroup.LayoutParams lp = v.getLayoutParams();
                                int wantedH = rec.baseLpHeight + rec.appliedPx;
                                if (lp != null && lp.height > 0 && lp.height != wantedH) {
                                    lp.height = wantedH;
                                    v.setLayoutParams(lp);
                                    frameMutated = true;
                                }
                            }
                        }
                    }

                    // O(1) guard on ALL tracked AppBarLayouts (YouTube has BOTH global activity-level
                    // and per-fragment AppBarLayouts). Uses exact at-rest screen coordinates so toolbars
                    // NEVER get stuck behind the status bar (y = 0) OR double-inset (y = 2 * statusBarH)
                    // and NEVER oscillate during scrolling!
                    if (sbHForGuard > 0) {
                        int desiredTopForGuard = sbHForGuard + getExtraTopPaddingPx(dec);
                        int minSbForGuard = getMinStatusBarPx(dec, sbHForGuard);
                        int maxSbForGuard = getMaxStatusBarTolerance(dec, sbHForGuard);
                        int tol2dpForGuard = YouTubeFullscreenFilter.dpToPx(dec.getResources(), 2);
                        int doubleInsetForGuard = desiredTopForGuard + Math.round(sbHForGuard * 0.65f);
                        int safeFloorForGuard = sbHForGuard - tol2dpForGuard;

                        if (!trackedAppBars.isEmpty()) {
                            dec.getLocationOnScreen(tmpLoc);
                            int decScreenTop = tmpLoc[1];
                            for (ViewGroup bar : trackedAppBars) {
                                if (bar == null || !bar.isAttachedToWindow() || !bar.isShown()
                                        || isProtectedPlayerOrNavSubtree(bar)) {
                                    continue;
                                }
                                View curFirst = findFirstVisibleNonSpacerChild(bar, sbHForGuard);
                                if (curFirst == null || !curFirst.isLaidOut() || curFirst.getHeight() <= 0) {
                                    continue;
                                }
                                ViewGroup collapsingHdr = findVisibleCollapsingHeaderContainer(bar, sbHForGuard);
                                boolean curHero = collapsingHdr != null
                                        || isTallHeroHeader(bar, sbHForGuard)
                                        || isTallHeroHeader(curFirst, sbHForGuard);
                                boolean curColored = collapsingHdr == null
                                        && hasColoredOrGradientHeaderInAppBar(bar, sbHForGuard);

                                if (bar == state.trackedAppBarRef.get()) {
                                    if (curFirst != state.trackedAppBarFirstChildRef.get()
                                            || curHero != state.trackedAppBarHeroMode
                                            || curColored != state.trackedAppBarColoredMode) {
                                        state.trackedAppBarFirstChildRef = new WeakReference<>(curFirst);
                                        state.trackedAppBarHeroMode = curHero;
                                        state.trackedAppBarColoredMode = curColored;
                                        state.tsbLayoutDirty = true;
                                    }
                                } else if (collapsingHdr != null
                                        && !trackedCollapsingHeaders.contains(collapsingHdr)
                                        && hasFullBleedBackdropImageInHeader(collapsingHdr, dec.getWidth(), sbHForGuard)) {
                                    state.tsbLayoutDirty = true;
                                }

                                // Only enforce at-rest vertical position when AppBarLayout is NOT scrolled/translating.
                                if (bar.getTop() >= -2
                                        && Math.abs(bar.getTranslationY()) <= 1.5f
                                        && Math.abs(curFirst.getTranslationY()) <= 1.5f) {
                                    bar.getLocationOnScreen(tmpLoc);
                                    int barScreenTop = tmpLoc[1] - decScreenTop;
                                    if (barScreenTop < -2) {
                                        continue;
                                    }
                                    View innerTbForGuard = (curFirst instanceof ViewGroup
                                            && isSubclassNamed(curFirst.getClass(), "CollapsingToolbarLayout"))
                                            ? findToolbarInsideCollapsing((ViewGroup) curFirst, 0)
                                            : null;
                                    View anchor = (innerTbForGuard != null
                                            && innerTbForGuard.isLaidOut()
                                            && innerTbForGuard.getHeight() > 0)
                                            ? innerTbForGuard
                                            : curFirst;
                                    anchor.getLocationOnScreen(tmpLoc);
                                    int anchorScreenTop = tmpLoc[1] - decScreenTop;
                                    int anchorContentTop = (anchor == curFirst)
                                            ? anchorScreenTop + curFirst.getPaddingTop()
                                            : anchorScreenTop;
                                    MarginRecord firstMarginRec = marginRecords.get(curFirst);
                                    boolean hasActiveFirstMargin = firstMarginRec != null && firstMarginRec.appliedPx > 0;

                                    if (anchorContentTop >= doubleInsetForGuard) {
                                        if (hasActiveFirstMargin
                                                && anchorContentTop - firstMarginRec.appliedPx >= safeFloorForGuard) {
                                            final int loggedTop = anchorContentTop;
                                            final int loggedApplied = firstMarginRec.appliedPx;
                                            if (setIdempotentTopMargin(curFirst, 0)) {
                                                frameMutated = true;
                                                Logger.printDebug(() -> "TSB preDraw reverted double-inset top="
                                                        + loggedTop + " margin=" + loggedApplied + " hero=" + curHero);
                                            }
                                        } else if (barScreenTop >= minSbForGuard
                                                || readTopMargin(curFirst) >= minSbForGuard
                                                || (innerTbForGuard != null && readTopMargin(innerTbForGuard) >= minSbForGuard)) {
                                            state.tsbLayoutDirty = true;
                                        }
                                    } else if (anchorContentTop < desiredTopForGuard - tol2dpForGuard) {
                                        if ((!curHero || collapsingHdr != null)
                                                && !curColored
                                                && bar.getPaddingTop() < minSbForGuard
                                                && curFirst.getPaddingTop() < minSbForGuard) {
                                            if (setIdempotentTopMargin(curFirst, desiredTopForGuard)) {
                                                frameMutated = true;
                                            }
                                        } else if (curHero) {
                                            state.tsbLayoutDirty = true;
                                        } else {
                                            logTsbDebugOnce("skip_collide_" + anchorContentTop + "_" + bar.getPaddingTop() + "_" + curFirst.getPaddingTop(),
                                                    "Toolbar behind status bar skipped: anchorTop=" + anchorContentTop
                                                            + " desired=" + desiredTopForGuard
                                                            + " barPad=" + bar.getPaddingTop()
                                                            + " firstPad=" + curFirst.getPaddingTop()
                                                            + " hero=" + curHero
                                                            + " colored=" + curColored
                                                            + " bar=" + getViewEntryNameLower(bar));
                                        }
                                    } else if (!curHero && !curColored) {
                                        if (stripInternalToolbarStatusBarPadding(curFirst, minSbForGuard, maxSbForGuard)) {
                                            frameMutated = true;
                                        }
                                    }
                                }
                            }
                        }

                        // O(1) guard on active Playlist collapsing_header_container hero backdrops:
                        // if Litho remounts ImageViews or resets clipChildren/clipToPadding after async cover load,
                        // re-apply top-only clipBounds + backdrop scaleY immediately before the frame draws!
                        if (!trackedCollapsingHeaders.isEmpty()) {
                            int screenWForGuard = dec.getWidth();
                            for (ViewGroup hdr : trackedCollapsingHeaders) {
                                if (hdr == null || !hdr.isAttachedToWindow() || !hdr.isShown()
                                        || !hdr.isLaidOut() || hdr.getHeight() <= sbHForGuard) {
                                    continue;
                                }
                                if (screenWForGuard > 0) {
                                    unclipCollapsingHeroChain(hdr, dec, desiredTopForGuard);
                                    stretchCollapsingHeroBackdrops(hdr, screenWForGuard, desiredTopForGuard);
                                }
                            }
                        }
                    }

                    if (state.tsbLayoutDirty) {
                        state.tsbLayoutDirty = false;
                        if (applyTransparentStatusBarInternal(act, dec, state)) {
                            frameMutated = true;
                        }
                    }

                    if (frameMutated && state.tsbConsecutivePreDrawSkips < MAX_CONSECUTIVE_PREDRAW_SKIPS) {
                        state.tsbConsecutivePreDrawSkips++;
                        return false;
                    }
                    state.tsbConsecutivePreDrawSkips = 0;
                } catch (Exception ex) {
                    state.tsbConsecutivePreDrawSkips = 0;
                    Logger.printDebug(() -> "YouTube TSB preDraw check error: " + ex.getMessage());
                }
                return true;
            }
        };

        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnGlobalLayoutListener(state.tsbGlobalLayoutListener);
            vto.addOnPreDrawListener(state.tsbPreDrawListener);
        }
    }

    static void detachPreDrawGuard(View decor, YouTubeFullscreenFilter.ActivityState state) {
        if (state == null) {
            return;
        }
        try {
            if (decor != null) {
                if (state.tsbDeferredSyncRunnable != null) {
                    decor.removeCallbacks(state.tsbDeferredSyncRunnable);
                }
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    if (state.tsbPreDrawListener != null) {
                        vto.removeOnPreDrawListener(state.tsbPreDrawListener);
                    }
                    if (state.tsbGlobalLayoutListener != null) {
                        vto.removeOnGlobalLayoutListener(state.tsbGlobalLayoutListener);
                    }
                }
                hookedDecorViews.remove(decor);
            }
            state.tsbPreDrawListener = null;
            state.tsbGlobalLayoutListener = null;
            state.tsbDeferredSyncRunnable = null;
            state.tsbConsecutivePreDrawSkips = 0;
            state.tsbDecorFitsDisabled = false;
            state.tsbSuspendedForFullscreen = false;
        } catch (Exception ex) {
            Logger.printDebug(() -> "detachPreDrawGuard failed: " + ex.getMessage());
        }
    }

    private static void scheduleDeferredTsbSync(
            Activity activity,
            View decor,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (decor == null || state == null || !isActive() || shortsModeActive
                || YouTubeFullscreenFilter.isFullscreenBlackBarActive(activity)) {
            return;
        }
        try {
            if (state.tsbDeferredSyncRunnable != null) {
                decor.removeCallbacks(state.tsbDeferredSyncRunnable);
            }
            WeakReference<Activity> actRef = new WeakReference<>(activity);
            WeakReference<View> decRef = new WeakReference<>(decor);
            state.tsbDeferredSyncRunnable = () -> {
                state.tsbDeferredSyncRunnable = null;
                Activity act = actRef.get();
                View dec = decRef.get();
                if (act == null || dec == null || act.isFinishing() || act.isDestroyed()
                        || !isActive() || shortsModeActive
                        || YouTubeFullscreenFilter.isFullscreenBlackBarActive(act)) {
                    return;
                }
                state.tsbLayoutDirty = true;
                dec.invalidate();
            };
            decor.postDelayed(state.tsbDeferredSyncRunnable, DEFERRED_ANIM_SETTLE_MS);
        } catch (Exception ex) {
            Logger.printDebug(() -> "scheduleDeferredTsbSync failed: " + ex.getMessage());
        }
    }

    static void applyTransparentStatusBar(
            Activity activity,
            View decor,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        applyTransparentStatusBarInternal(activity, decor, state);
    }

    private static boolean applyTransparentStatusBarInternal(
            Activity activity,
            View decor,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (!isActive() || activity == null || decor == null
                || YouTubeFullscreenFilter.isFloatingOrSplitMode(activity)) {
            return false;
        }
        if (YouTubeFullscreenFilter.isFullscreenBlackBarActive(activity)) {
            if (state != null && !state.tsbSuspendedForFullscreen) {
                state.tsbSuspendedForFullscreen = true;
                restoreAllViewMutations(decor, state, false);
            }
            return false;
        }
        if (state != null) {
            state.tsbSuspendedForFullscreen = false;
        }
        trackedDecorViewRef = new WeakReference<>(decor);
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

        // Check Shorts active state BEFORE mutating window or any views!
        boolean nowShorts = isShortsActiveInHierarchy(decor, content, state, screenW, screenH);
        if (nowShorts) {
            boolean entered = !shortsModeActive;
            shortsModeActive = true;
            if (state != null) {
                state.shortsActive = true;
            }
            if (entered) {
                restoreWindowStateForNative(activity, activity.getWindow());
                restoreSharedContainersForShorts(decor, state);
            }
            return false;
        }
        if (shortsModeActive) {
            shortsModeActive = false;
            if (state != null) {
                state.shortsActive = false;
            }
        }

        configureTransparentStatusBarWindow(activity);

        int sbHeight = resolveLiveStatusBarHeightPx(activity, decor);
        if (screenW <= 0 || screenH <= 0 || sbHeight <= 0) {
            return false;
        }

        boolean mutated = false;
        boolean needsDeferredRecheck = false;
        try {
            if (YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
                suppressDecorStatusBarOverlaysForTransparent(activity, decor, content, sbHeight, state);
            }
            if (clearRootContentTopInsetsForTransparent(decor, content, sbHeight)) {
                mutated = true;
            }
            int[] decorLoc = new int[2];
            decor.getLocationOnScreen(decorLoc);
            int decorTop = decorLoc[1];

            List<View> topBarCandidates = new ArrayList<>(6);
            List<EditText> searchEditTexts = new ArrayList<>(2);
            if (clearStatusBarScrimsInTree(
                    decor,
                    decor,
                    screenW,
                    screenH,
                    decorTop,
                    sbHeight,
                    state,
                    0,
                    new int[2],
                    topBarCandidates,
                    searchEditTexts
            )) {
                mutated = true;
            }

            int extraTopPx = getExtraTopPaddingPx(decor);
            int desiredTop = sbHeight + extraTopPx;

            boolean handledSearch = false;
            if (YouTubeAddonSettings.TSB_SEARCH_SAFE_PADDING.get() && !searchEditTexts.isEmpty()) {
                for (int i = 0; i < searchEditTexts.size(); i++) {
                    EditText edit = searchEditTexts.get(i);
                    if (edit != null && edit.isShown()) {
                        handledSearch = true;
                        int res = enforceSearchBarInvariant(edit, decor, screenW, decorTop, sbHeight, desiredTop);
                        if (res == INVARIANT_MUTATED) {
                            mutated = true;
                        } else if (res == INVARIANT_DEFER) {
                            needsDeferredRecheck = true;
                        }
                    }
                }
            }

            boolean detailPageWithBack = false;
            boolean hasActiveCollapsingHero = false;
            for (int i = 0; i < topBarCandidates.size(); i++) {
                View topBar = topBarCandidates.get(i);
                if (topBar == null || !topBar.isShown()) {
                    continue;
                }
                if (handledSearch && containsVisibleSearchEditTextShallow(topBar, 0)) {
                    continue;
                }
                if (!hasActiveCollapsingHero && topBar instanceof ViewGroup
                        && findVisibleCollapsingHeaderContainer((ViewGroup) topBar, sbHeight) != null) {
                    hasActiveCollapsingHero = true;
                }
                if (!detailPageWithBack && topBar instanceof ViewGroup
                        && hasBackNavigationButton((ViewGroup) topBar, 0)) {
                    detailPageWithBack = true;
                }
                int res = enforceTopBarInvariant(topBar, decor, screenW, decorTop, sbHeight, desiredTop, state);
                if (res == INVARIANT_MUTATED) {
                    mutated = true;
                } else if (res == INVARIANT_DEFER) {
                    needsDeferredRecheck = true;
                }
            }

            // On Playlist / Detail sub-pages (with <- back button) that do NOT use a CollapsingToolbarLayout
            // hero header, if the REAL hero header is Item 0 of a RecyclerView pushed down to y = statusBarH,
            // pull the REAL RecyclerView/Item 0 up to y = 0 and move statusBarH into Item 0's paddingTop.
            if (detailPageWithBack && !handledSearch && !hasActiveCollapsingHero) {
                if (pullDetailPageHeroRecyclerToZero(state, content, screenW, decorTop, sbHeight)) {
                    mutated = true;
                }
            }

            if (needsDeferredRecheck) {
                scheduleDeferredTsbSync(activity, decor, state);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "applyTransparentStatusBar pass failed: " + ex.getMessage());
        }
        return mutated;
    }

    // =========================================================================
    // Shorts Detection (PivotBar Tab + Active Pane / Fullscreen Surface Scan)
    // =========================================================================

    private static boolean isShortsActiveInHierarchy(
            View decor,
            @Nullable View content,
            @Nullable YouTubeFullscreenFilter.ActivityState state,
            int screenW,
            int screenH
    ) {
        if (YouTubeLibraryIconHelper.isShortsTabSelected()) {
            return true;
        }
        // Portrait-only full-screen Shorts player scan: matches ONLY when a dedicated full-screen
        // Shorts/Reel player container or full-height portrait video surface inside pane_fragment_container
        // / fullscreen_mode_container is actively shown. NEVER match Shorts shelves, thumbnails, History
        // cards, inline 16:9 Home previews, or PivotBar icons!
        if (screenW <= 0 || screenH <= 0 || screenH <= screenW) {
            return false;
        }
        int minPlayerW = (int) (screenW * 0.75f);
        int minPlayerH = (int) (screenH * 0.55f);

        View pane = state != null ? state.cachedPaneContainerRef.get() : null;
        if (pane == null && YouTubeFullscreenFilter.paneFragmentContainerId != 0) {
            View searchRoot = content != null ? content : decor;
            if (searchRoot != null) {
                pane = searchRoot.findViewById(YouTubeFullscreenFilter.paneFragmentContainerId);
            }
        }
        if (pane instanceof ViewGroup) {
            ViewGroup paneVg = (ViewGroup) pane;
            for (int i = paneVg.getChildCount() - 1; i >= 0; i--) {
                View child = paneVg.getChildAt(i);
                if (child != null && child.getVisibility() == View.VISIBLE) {
                    if (isFullScreenShortsPlayerPresent(child, minPlayerW, minPlayerH, true, 0)) {
                        return true;
                    }
                }
            }
        }
        View root = content != null ? content : decor;
        return root != null && findVisibleFullScreenShortsOverlay(root, minPlayerW, minPlayerH, 0);
    }

    private static boolean isFullScreenShortsPlayerPresent(
            View node,
            int minPlayerW,
            int minPlayerH,
            boolean insidePaneContainer,
            int depth
    ) {
        if (node == null || depth > 22 || node.getVisibility() != View.VISIBLE || !node.isShown()) {
            return false;
        }
        String name = getViewEntryNameLower(node);
        int w = node.getWidth();
        int h = node.getHeight();
        boolean laidOutBig = w >= minPlayerW && h >= minPlayerH;
        boolean preLayout = !node.isLaidOut() || w == 0 || h == 0;

        // Match dedicated full-screen Shorts/Reel player container IDs even on Frame 0 before layout!
        if (isFullScreenShortsPlayerContainer(node, name) && (laidOutBig || (insidePaneContainer && preLayout))) {
            return true;
        }
        // Inside pane_fragment_container, normal watch player lives in sibling NextGenWatchLayout and
        // inline Home autoplay previews are 16:9 landscape (< 35% height), so any tall portrait
        // SurfaceView/TextureView (>= 75% W x >= 55% H) inside pane_fragment_container is Shorts!
        if (insidePaneContainer && laidOutBig && (node instanceof SurfaceView || node instanceof TextureView)) {
            return true;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            boolean isList = isSubclassNamed(vg.getClass(), "RecyclerView")
                    || isSubclassNamed(vg.getClass(), "ViewPager");
            int count = Math.min(vg.getChildCount(), isList ? 6 : 20);
            for (int i = 0; i < count; i++) {
                if (isFullScreenShortsPlayerPresent(
                        vg.getChildAt(i), minPlayerW, minPlayerH, insidePaneContainer, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean findVisibleFullScreenShortsOverlay(
            View node,
            int minPlayerW,
            int minPlayerH,
            int depth
    ) {
        if (node == null || depth > 12 || node.getVisibility() != View.VISIBLE || !node.isShown()) {
            return false;
        }
        String name = getViewEntryNameLower(node);
        if (name.contains("watch_player") || name.contains("next_gen_watch_layout")) {
            return false;
        }
        int w = node.getWidth();
        int h = node.getHeight();
        if (w >= minPlayerW && h >= minPlayerH) {
            if (isFullScreenShortsPlayerContainer(node, name)) {
                return true;
            }
            if (name.equals("fullscreen_mode_container") && node instanceof ViewGroup) {
                if (isFullScreenShortsPlayerPresent(node, minPlayerW, minPlayerH, true, 0)) {
                    return true;
                }
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            boolean isList = isSubclassNamed(vg.getClass(), "RecyclerView");
            int count = Math.min(vg.getChildCount(), isList ? 4 : 18);
            for (int i = 0; i < count; i++) {
                if (findVisibleFullScreenShortsOverlay(vg.getChildAt(i), minPlayerW, minPlayerH, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    // =========================================================================
    // Pane & System Bar Watchers
    // =========================================================================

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

    @Nullable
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
                    if (!isActive() || shortsModeActive || !YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get()) {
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

    private static boolean clearRootContentTopInsetsForTransparent(View decor, View content, int sbHeight) {
        boolean changed = false;
        int maxTol = getMaxStatusBarTolerance(decor, sbHeight);
        if (content != null) {
            View cur = content;
            int hops = 0;
            while (cur != null && cur != decor && hops < 6) {
                // Only clear padding/margin; NEVER attach ZeroTopPassThroughListener to android.R.id.content
                // or decor so YouTube's root WindowInsets pipeline delivers real insets to WatchWhile & Shorts!
                if (clearTopPaddingOrMarginIfStatusBarSized(cur, maxTol)) {
                    changed = true;
                }
                ViewParent p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
                hops++;
            }
        }
        if (clearTopPaddingOrMarginIfStatusBarSized(decor, maxTol)) {
            changed = true;
        }
        return changed;
    }

    private static void ensureZeroTopInsetsGuard(View v) {
        if (v == null || isProtectedPlayerOrNavSubtree(v) || isSystemChromeAboveContent(v)) {
            return;
        }
        forceStripTopInsetViews.add(v);
        if (!wrappedInsetViews.contains(v)) {
            wrappedInsetViews.add(v);
            try {
                v.setOnApplyWindowInsetsListener(ZeroTopPassThroughListener.INSTANCE);
            } catch (Exception ex) {
                Logger.printDebug(() -> "ensureZeroTopInsetsGuard failed: " + ex.getMessage());
            }
        }
    }

    private static void disableFitsSystemWindowsReversibly(View v) {
        if (v == null) {
            return;
        }
        if (v.getFitsSystemWindows()) {
            if (!modifiedFitsSystemWindows.containsKey(v)) {
                modifiedFitsSystemWindows.put(v, Boolean.TRUE);
            }
            v.setFitsSystemWindows(false);
        }
    }

    private static boolean clearTopPaddingOrMarginIfStatusBarSized(View v, int maxTol) {
        if (v == null) {
            return false;
        }
        boolean changed = false;
        try {
            int padTop = v.getPaddingTop();
            if (padTop > 0 && padTop <= maxTol) {
                if (v.getPaddingBottom() == 0) {
                    disableFitsSystemWindowsReversibly(v);
                }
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

    private static boolean zeroTopPadding(View v) {
        if (v == null || v.getPaddingTop() == 0) {
            return false;
        }
        try {
            if (v.getPaddingBottom() == 0) {
                disableFitsSystemWindowsReversibly(v);
            }
            v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
            return true;
        } catch (Exception ex) {
            Logger.printDebug(() -> "zeroTopPadding failed: " + ex.getMessage());
            return false;
        }
    }

    private static boolean zeroTopMargin(View v) {
        if (v == null) {
            return false;
        }
        try {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                if (mlp.topMargin != 0) {
                    mlp.topMargin = 0;
                    v.setLayoutParams(mlp);
                    return true;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "zeroTopMargin failed: " + ex.getMessage());
        }
        return false;
    }

    private static int readTopMargin(View v) {
        if (v == null) {
            return 0;
        }
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        return (lp instanceof ViewGroup.MarginLayoutParams) ? ((ViewGroup.MarginLayoutParams) lp).topMargin : 0;
    }

    private static void unclipContainer(View v) {
        unclipContainerInternal(v, false);
    }

    /**
     * Disables ONLY clipToPadding while preserving native clipChildren = true so children can draw
     * inside the container's own padding (e.g. RecyclerView scrolling behind the status bar) without
     * ever leaking outside the container's bounds or corrupting fragment transitions.
     */
    private static void unclipPaddingOnly(View v) {
        if (v == null || !(v instanceof ViewGroup)
                || isProtectedPlayerOrNavSubtree(v) || isWatchWhileContainer(v)) {
            return;
        }
        try {
            ViewGroup vg = (ViewGroup) v;
            if (vg.getClipToPadding()) {
                if (!clipRecords.containsKey(vg)) {
                    clipRecords.put(vg, new ClipRecord(vg.getClipChildren(), true, vg.getClipToOutline()));
                }
                vg.setClipToPadding(false);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "unclipPaddingOnly failed: " + ex.getMessage());
        }
    }

    /**
     * Allows a collapsing-hero container to bleed upward by {@code bleedPx} into the status bar
     * while HARD-CLIPPING left (< 0), right (> width), and bottom (> height) via explicit clipBounds.
     * Pass {@code bleedPx = 0} on ElevatedAppBarLayout (which already starts at y = 0) so its
     * children can draw into y = 0..statusBarH while NEVER leaking below AppBarLayout onto the list!
     */
    private static void unclipWithTopOnlyClipBounds(View v, int bleedPx) {
        if (v == null || !(v instanceof ViewGroup)
                || isProtectedPlayerOrNavSubtree(v) || isWatchWhileContainer(v)) {
            return;
        }
        try {
            ViewGroup vg = (ViewGroup) v;
            boolean origChildren = vg.getClipChildren();
            boolean origPad = vg.getClipToPadding();
            boolean origOutline = vg.getClipToOutline();
            ClipRecord rec = clipRecords.get(vg);
            if (rec == null) {
                rec = new ClipRecord(origChildren, origPad, origOutline);
                clipRecords.put(vg, rec);
            }
            if (origPad) {
                vg.setClipToPadding(false);
            }
            if (!isSubclassNamed(vg.getClass(), "ViewPager") && origChildren) {
                vg.setClipChildren(false);
            }
            if (origOutline) {
                vg.setClipToOutline(false);
            }
            if (vg.isLaidOut() && vg.getWidth() > 0 && vg.getHeight() > 0) {
                int w = vg.getWidth();
                int h = vg.getHeight();
                int topEdge = bleedPx > 0 ? -(bleedPx + 4) : 0;
                Rect cur = vg.getClipBounds();
                if (cur == null || cur.left != 0 || cur.top != topEdge || cur.right != w || cur.bottom != h) {
                    vg.setClipBounds(new Rect(0, topEdge, w, h));
                    rec.modifiedClipBounds = true;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "unclipWithTopOnlyClipBounds failed: " + ex.getMessage());
        }
    }

    private static void unclipContainerInternal(View v, boolean alsoClearOutlineClip) {
        if (v == null || isProtectedPlayerOrNavSubtree(v) || isWatchWhileContainer(v)) {
            return;
        }
        try {
            Rect clip = v.getClipBounds();
            if (clip != null && clip.top > 0) {
                v.setClipBounds(null);
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                boolean origChildren = vg.getClipChildren();
                boolean origPad = vg.getClipToPadding();
                boolean origOutline = vg.getClipToOutline();
                boolean needPad = origPad;
                boolean needChildren = !isSubclassNamed(vg.getClass(), "ViewPager") && origChildren;
                boolean needOutline = alsoClearOutlineClip && origOutline;
                if (needPad || needChildren || needOutline) {
                    if (!clipRecords.containsKey(vg)) {
                        clipRecords.put(vg, new ClipRecord(origChildren, origPad, origOutline));
                    }
                    if (needPad) {
                        vg.setClipToPadding(false);
                    }
                    if (needChildren) {
                        vg.setClipChildren(false);
                    }
                    if (needOutline) {
                        vg.setClipToOutline(false);
                    }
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

    private static boolean isSystemChromeAboveContent(View v) {
        View decor = trackedDecorViewRef.get();
        if (decor == null || v == null) {
            return false;
        }
        if (v == decor) {
            return true;
        }
        if (v.getId() == android.R.id.content) {
            return false;
        }
        View content = decor.findViewById(android.R.id.content);
        return content != null && isDescendantOf(content, v);
    }

    private static boolean isWatchWhileContainer(@Nullable View v) {
        if (v == null) {
            return false;
        }
        if (isSubclassNamed(v.getClass(), "WatchWhileLayout")) {
            return true;
        }
        String name = getViewEntryNameLower(v);
        return name.contains("watch_while")
                || name.contains("next_gen_watch_container")
                || name.contains("next_gen_watch_layout");
    }

    private static boolean isAboveWatchWhile(@Nullable View v) {
        if (v == null || isWatchWhileContainer(v)) {
            return false;
        }
        if (v.getId() == android.R.id.content) {
            return true;
        }
        String name = getViewEntryNameLower(v);
        return name.contains("accessibility_layer")
                || name.contains("main_layout_wrapper")
                || name.contains("watch_while_layout_wrapper");
    }

    private static boolean hasAncestorTopInset(View v, int statusBarH) {
        int minSb = getMinStatusBarPx(v, statusBarH);
        View decor = trackedDecorViewRef.get();
        ViewParent p = v.getParent();
        int hops = 0;
        while (p instanceof View && hops < 20) {
            View anc = (View) p;
            if (anc == decor || anc.getId() == android.R.id.content) {
                break;
            }
            if (anc.getPaddingTop() >= minSb || readTopMargin(anc) >= minSb) {
                return true;
            }
            p = anc.getParent();
            hops++;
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

    // =========================================================================
    // Neutral Surface vs Real Colored/Gradient Backdrop Detection
    // =========================================================================

    private static boolean isNeutralSurfaceColor(int color) {
        if (Color.alpha(color) == 0) {
            return false;
        }
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return (max - min) <= 12 && (max <= 44 || min >= 230);
    }

    @Nullable
    private static Integer readMaterialShapeFillColor(Drawable bg) {
        Class<?> cls = bg.getClass();
        Method getter;
        synchronized (SHAPE_FILL_COLOR_CACHE) {
            getter = SHAPE_FILL_COLOR_CACHE.get(cls);
        }
        if (getter == null) {
            Method found = findPublicMethodNoArgs(cls, "getFillColor");
            synchronized (SHAPE_FILL_COLOR_CACHE) {
                SHAPE_FILL_COLOR_CACHE.put(cls, found != null ? found : NO_FILL_METHOD);
            }
            getter = found != null ? found : NO_FILL_METHOD;
        }
        if (getter == NO_FILL_METHOD) {
            return null;
        }
        try {
            Object res = getter.invoke(bg);
            if (res instanceof ColorStateList) {
                return ((ColorStateList) res).getDefaultColor();
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "readMaterialShapeFillColor failed: " + ex.getMessage());
        }
        return null;
    }

    @Nullable
    private static Method findPublicMethodNoArgs(Class<?> cls, String name) {
        try {
            Method m = cls.getMethod(name);
            m.setAccessible(true);
            return m;
        } catch (NoSuchMethodException ex) {
            return null;
        } catch (Exception ex) {
            Logger.printDebug(() -> "findPublicMethodNoArgs(" + name + ") failed: " + ex.getMessage());
            return null;
        }
    }

    private static boolean isFlatNeutralSurfaceDrawable(@Nullable Drawable bg, View view, int statusBarH) {
        if (bg == null) {
            return false;
        }
        if (bg instanceof DrawableWrapper) {
            Drawable wrapped = ((DrawableWrapper) bg).getDrawable();
            if (wrapped != null && wrapped != bg) {
                return isFlatNeutralSurfaceDrawable(wrapped, view, statusBarH);
            }
        }
        if (bg instanceof ColorDrawable) {
            return isNeutralSurfaceColor(((ColorDrawable) bg).getColor());
        }
        if (bg instanceof GradientDrawable) {
            if (Build.VERSION.SDK_INT >= 24) {
                GradientDrawable gd = (GradientDrawable) bg;
                if (gd.getColors() == null) {
                    ColorStateList csl = gd.getColor();
                    if (csl != null) {
                        return isNeutralSurfaceColor(csl.getDefaultColor());
                    }
                }
            }
            return false;
        }
        if (bg instanceof LayerDrawable) {
            return false;
        }
        String clsName = bg.getClass().getName();
        if (clsName.contains("MaterialShapeDrawable")) {
            Integer fillColor = readMaterialShapeFillColor(bg);
            if (fillColor != null) {
                return isNeutralSurfaceColor(fillColor);
            }
            int maxToolbarH = (statusBarH > 0 ? statusBarH : 0)
                    + YouTubeFullscreenFilter.dpToPx(view != null ? view.getResources() : null, 120);
            return view == null || !view.isLaidOut() || view.getHeight() <= maxToolbarH;
        }
        return false;
    }

    private static boolean hasColoredOrGradientBackground(@Nullable View v, int statusBarH) {
        if (v == null) {
            return false;
        }
        Drawable bg = v.getBackground();
        return bg != null && isColoredOrGradientDrawable(bg, v, statusBarH);
    }

    private static boolean isColoredOrGradientDrawable(@Nullable Drawable bg, @Nullable View view, int statusBarH) {
        if (bg == null) {
            return false;
        }
        if (bg instanceof DrawableWrapper) {
            Drawable wrapped = ((DrawableWrapper) bg).getDrawable();
            if (wrapped != null && wrapped != bg) {
                return isColoredOrGradientDrawable(wrapped, view, statusBarH);
            }
        }
        if (bg instanceof ColorDrawable) {
            int c = ((ColorDrawable) bg).getColor();
            return Color.alpha(c) >= 160 && !isNeutralSurfaceColor(c);
        }
        if (bg instanceof GradientDrawable) {
            if (Build.VERSION.SDK_INT >= 24) {
                int[] colors = ((GradientDrawable) bg).getColors();
                if (colors != null && colors.length > 0) {
                    for (int i = 0; i < colors.length; i++) {
                        if (Color.alpha(colors[i]) >= 120 && !isNeutralSurfaceColor(colors[i])) {
                            return true;
                        }
                    }
                    return false;
                }
                ColorStateList csl = ((GradientDrawable) bg).getColor();
                if (csl != null) {
                    int c = csl.getDefaultColor();
                    return Color.alpha(c) >= 160 && !isNeutralSurfaceColor(c);
                }
            }
            return false;
        }
        if (bg instanceof LayerDrawable) {
            LayerDrawable ld = (LayerDrawable) bg;
            for (int i = 0; i < ld.getNumberOfLayers(); i++) {
                if (isColoredOrGradientDrawable(ld.getDrawable(i), view, statusBarH)) {
                    return true;
                }
            }
            return false;
        }
        String clsName = bg.getClass().getName();
        if (clsName.contains("MaterialShapeDrawable")) {
            Integer fillColor = readMaterialShapeFillColor(bg);
            if (fillColor != null) {
                return Color.alpha(fillColor) >= 160 && !isNeutralSurfaceColor(fillColor);
            }
            return false;
        }
        // Unknown / obfuscated custom drawables must NEVER default to "colored" — doing so falsely
        // wipes topMargin on Home / Subscriptions / You toolbars and traps them behind the status bar!
        return false;
    }

    private static boolean hasColoredInnerToolbar(ViewGroup container, int statusBarH) {
        View innerTb = findToolbarInsideCollapsing(container, 0);
        return innerTb != null && hasColoredOrGradientBackground(innerTb, statusBarH);
    }

    private static boolean hasColoredOrGradientHeaderInAppBar(ViewGroup appBar, int statusBarH) {
        if (hasColoredOrGradientBackground(appBar, statusBarH)) {
            return true;
        }
        View first = findFirstVisibleNonSpacerChild(appBar, statusBarH);
        if (first == null) {
            return false;
        }
        if (hasColoredOrGradientBackground(first, statusBarH)) {
            return true;
        }
        return first instanceof ViewGroup && hasColoredInnerToolbar((ViewGroup) first, statusBarH);
    }

    private static boolean isTallHeroHeader(@Nullable View v, int statusBarH) {
        if (v == null) {
            return false;
        }
        int sb = statusBarH > 0 ? statusBarH : Math.max(0, YouTubeFullscreenFilter.cachedStatusBarHeightPx);
        int heroThreshold = sb + YouTubeFullscreenFilter.dpToPx(v.getResources(), 140);
        if (v.isLaidOut() && v.getHeight() > heroThreshold) {
            return true;
        }
        if (v instanceof ViewGroup && YouTubeScrollToolbarHelper.isAppBarLayoutClass(v)) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View ch = vg.getChildAt(i);
                if (ch != null && ch.getVisibility() == View.VISIBLE
                        && ch.isLaidOut() && ch.getHeight() > heroThreshold) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void clearTopBarOpaqueBackground(View view, int statusBarH) {
        if (view == null) {
            return;
        }
        try {
            Drawable bg = view.getBackground();
            if (isFlatNeutralSurfaceDrawable(bg, view, statusBarH)) {
                view.setBackgroundColor(Color.TRANSPARENT);
            }
            if (view.getForeground() != null
                    && isFlatNeutralSurfaceDrawable(view.getForeground(), view, statusBarH)) {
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

    /**
     * Clears ONLY flat neutral black/dark-gray/white surface backgrounds on full-width container
     * wrappers inside AppBarLayout/CollapsingToolbarLayout (keeps You tab's diagonal navy gradient
     * seamless behind the header while NEVER touching pill buttons, chips, avatars, or colored headers).
     */
    private static void clearNeutralSurfaceBackgroundsInSubtree(
            View node,
            int screenWidth,
            int statusBarH,
            int depth
    ) {
        if (node == null || depth > 6 || node.getVisibility() != View.VISIBLE) {
            return;
        }
        if (node instanceof TextView || node instanceof ImageView
                || node instanceof Button || node instanceof EditText) {
            return;
        }
        String name = getViewEntryNameLower(node);
        if (name.contains("chip") || name.contains("search_box") || name.contains("pill")
                || name.contains("button")) {
            return;
        }
        if (depth == 0 || node.getWidth() >= (int) (screenWidth * 0.80f)) {
            Drawable bg = node.getBackground();
            if (isFlatNeutralSurfaceDrawable(bg, node, statusBarH)) {
                node.setBackgroundColor(Color.TRANSPARENT);
                clearedTopBarViews.add(node);
            }
            if (node.getForeground() != null
                    && isFlatNeutralSurfaceDrawable(node.getForeground(), node, statusBarH)) {
                node.setForeground(null);
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                clearNeutralSurfaceBackgroundsInSubtree(vg.getChildAt(i), screenWidth, statusBarH, depth + 1);
            }
        }
    }

    // =========================================================================
    // Real Playlist / Detail Hero RecyclerView Pull (Zero Fake Color Strips)
    // =========================================================================

    private static boolean hasBackNavigationButton(ViewGroup root, int depth) {
        if (root == null || depth > 4) {
            return false;
        }
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = root.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (ch instanceof ImageButton || ch.getClass().getName().endsWith("ImageButton")) {
                CharSequence cd = ch.getContentDescription();
                if (cd != null) {
                    String s = cd.toString().toLowerCase(Locale.US);
                    if (s.contains("navigate up") || s.contains("back") || s.contains("close")) {
                        return true;
                    }
                }
                if (isSubclassNamed(root.getClass(), "Toolbar") && ch.getLeft() < root.getWidth() / 4) {
                    return true;
                }
            }
            String name = getViewEntryNameLower(ch);
            if (name.contains("back_navigation") || name.contains("nav_button")) {
                return true;
            }
            if (ch instanceof ViewGroup && !isEdgeToEdgeScrollContainer((ViewGroup) ch)) {
                if (hasBackNavigationButton((ViewGroup) ch, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * On Playlist / Detail pages (identified by a back button in Toolbar), if the REAL Playlist
     * hero gradient lives in Item 0 of a RecyclerView (or SwipeRefreshLayout -> RecyclerView) and
     * starts at y = statusBarH because the RecyclerView has paddingTop = statusBarH or
     * topMargin = statusBarH, pulls the REAL RecyclerView / Item 0 cleanly up to y = 0 and moves
     * statusBarH into Item 0's own paddingTop so the REAL gradient bleeds behind the status bar
     * while the Playlist Toolbar stays strictly at y = statusBarH and Item 0's artwork stays put.
     */
    private static boolean pullDetailPageHeroRecyclerToZero(
            @Nullable YouTubeFullscreenFilter.ActivityState state,
            @Nullable View content,
            int screenW,
            int decorTop,
            int statusBarH
    ) {
        View pane = state != null ? state.cachedPaneContainerRef.get() : null;
        View activePane = (pane instanceof ViewGroup) ? findTopVisibleChild((ViewGroup) pane) : null;
        View searchRoot = activePane != null ? activePane : content;
        if (!(searchRoot instanceof ViewGroup) || isProtectedPlayerOrNavView(searchRoot)) {
            return false;
        }
        int minSb = getMinStatusBarPx(searchRoot, statusBarH);
        int maxSb = getMaxStatusBarTolerance(searchRoot, statusBarH);
        return pullHeroRecyclerRecursive((ViewGroup) searchRoot, screenW, decorTop, statusBarH, minSb, maxSb, 0);
    }

    private static boolean pullHeroRecyclerRecursive(
            ViewGroup vg,
            int screenW,
            int decorTop,
            int statusBarH,
            int minSb,
            int maxSb,
            int depth
    ) {
        if (vg == null || depth > 7 || vg.getVisibility() != View.VISIBLE
                || isProtectedPlayerOrNavView(vg)) {
            return false;
        }
        if (isSubclassNamed(vg.getClass(), "RecyclerView")) {
            if (vg.getWidth() < (int) (screenW * 0.85f) || vg.getChildCount() == 0) {
                return false;
            }
            View item0 = vg.getChildAt(0);
            if (item0 == null || !item0.isLaidOut() || item0.getVisibility() != View.VISIBLE) {
                return false;
            }
            int item0H = item0.getHeight();
            if (item0.getWidth() < (int) (screenW * 0.88f)
                    || item0H < YouTubeFullscreenFilter.dpToPx(item0.getResources(), 120)) {
                return false;
            }
            item0.getLocationOnScreen(tmpLoc);
            int item0Top = tmpLoc[1] - decorTop;
            if (item0Top < minSb || item0Top > maxSb) {
                return false;
            }
            // Only pull Item 0 when it genuinely owns a REAL colored/gradient hero backdrop!
            if (!hasRealColoredBackdropInHero(item0, screenW, statusBarH, 0)) {
                return false;
            }
            int rvPadTop = vg.getPaddingTop();
            int rvMarginTop = readTopMargin(vg);
            boolean pulled = false;
            if (rvPadTop >= minSb && rvPadTop <= maxSb) {
                if (zeroTopPadding(vg)) {
                    ensureZeroTopInsetsGuard(vg);
                    unclipContainer(vg);
                    pulled = true;
                }
            } else if (rvMarginTop >= minSb && rvMarginTop <= maxSb) {
                if (zeroTopMargin(vg)) {
                    ensureZeroTopInsetsGuard(vg);
                    unclipContainer(vg);
                    pulled = true;
                }
            } else if (vg.getParent() instanceof ViewGroup) {
                ViewGroup parentVg = (ViewGroup) vg.getParent();
                if (!isProtectedPlayerOrNavView(parentVg) && !isWatchWhileContainer(parentVg)
                        && !isAboveWatchWhile(parentVg) && isEdgeToEdgeScrollContainer(parentVg)) {
                    int pPadTop = parentVg.getPaddingTop();
                    int pMarginTop = readTopMargin(parentVg);
                    if (pPadTop >= minSb && pPadTop <= maxSb && zeroTopPadding(parentVg)) {
                        ensureZeroTopInsetsGuard(parentVg);
                        unclipContainer(parentVg);
                        unclipContainer(vg);
                        pulled = true;
                    } else if (pMarginTop >= minSb && pMarginTop <= maxSb && zeroTopMargin(parentVg)) {
                        ensureZeroTopInsetsGuard(parentVg);
                        unclipContainer(parentVg);
                        unclipContainer(vg);
                        pulled = true;
                    }
                }
            }
            if (pulled) {
                setIdempotentTopPadding(item0, statusBarH);
                return true;
            }
            return false;
        }
        boolean mutated = false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View ch = vg.getChildAt(i);
            if (ch instanceof ViewGroup) {
                if (pullHeroRecyclerRecursive((ViewGroup) ch, screenW, decorTop, statusBarH, minSb, maxSb, depth + 1)) {
                    mutated = true;
                }
            }
        }
        return mutated;
    }

    private static boolean hasRealColoredBackdropInHero(View node, int screenW, int statusBarH, int depth) {
        if (node == null || depth > 4 || node.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (node instanceof TextView || node instanceof Button || node instanceof EditText) {
            return false;
        }
        if (node.getWidth() >= (int) (screenW * 0.85f)) {
            if (hasColoredOrGradientBackground(node, statusBarH)) {
                return true;
            }
            if (node instanceof ImageView && node.getHeight() >= YouTubeFullscreenFilter.dpToPx(node.getResources(), 96)) {
                Drawable img = ((ImageView) node).getDrawable();
                if (img != null && isColoredOrGradientDrawable(img, node, statusBarH)) {
                    return true;
                }
            }
            List<Drawable> lithoDrawables = readLithoComponentDrawables(node);
            if (lithoDrawables != null) {
                int minW = (int) (screenW * 0.80f);
                for (int i = 0; i < lithoDrawables.size(); i++) {
                    Drawable ld = lithoDrawables.get(i);
                    if (ld != null && isColoredOrGradientDrawable(ld, node, statusBarH)) {
                        Rect b = ld.getBounds();
                        if (b == null || b.width() == 0 || b.width() >= minW) {
                            return true;
                        }
                    }
                }
            }
            Field[] fields = getCachedCustomViewDrawableFields(node.getClass());
            for (int i = 0; i < fields.length; i++) {
                try {
                    Object val = fields[i].get(node);
                    if (val instanceof Drawable && isColoredOrGradientDrawable((Drawable) val, node, statusBarH)) {
                        return true;
                    }
                } catch (Exception ignored) {
                    // Ignore inaccessible field.
                }
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasRealColoredBackdropInHero(vg.getChildAt(i), screenW, statusBarH, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static List<Drawable> readLithoComponentDrawables(View view) {
        Class<?> cls = view.getClass();
        String clsName = cls.getName();
        if (clsName.startsWith("android.") || clsName.startsWith("androidx.")
                || clsName.startsWith("com.google.android.material.")) {
            return null;
        }
        Method m;
        synchronized (LITHO_DRAWABLES_METHOD_CACHE) {
            m = LITHO_DRAWABLES_METHOD_CACHE.get(cls);
        }
        if (m == null) {
            Method found = findPublicMethodNoArgs(cls, "getDrawables");
            if (found != null && !List.class.isAssignableFrom(found.getReturnType())) {
                found = null;
            }
            synchronized (LITHO_DRAWABLES_METHOD_CACHE) {
                LITHO_DRAWABLES_METHOD_CACHE.put(cls, found != null ? found : NO_FILL_METHOD);
            }
            m = found != null ? found : NO_FILL_METHOD;
        }
        if (m == NO_FILL_METHOD) {
            return null;
        }
        try {
            Object res = m.invoke(view);
            if (res instanceof List) {
                return (List<Drawable>) res;
            }
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }

    private static Field[] getCachedCustomViewDrawableFields(Class<?> cls) {
        String clsName = cls.getName();
        if (clsName.startsWith("android.") || clsName.startsWith("androidx.")
                || clsName.startsWith("com.google.android.material.")) {
            return NO_DRAWABLE_FIELDS;
        }
        synchronized (VIEW_DRAWABLE_FIELDS_CACHE) {
            Field[] cached = VIEW_DRAWABLE_FIELDS_CACHE.get(cls);
            if (cached != null) {
                return cached;
            }
        }
        ArrayList<Field> found = new ArrayList<>(2);
        try {
            Field[] declared = cls.getDeclaredFields();
            for (int i = 0; i < declared.length; i++) {
                Field f = declared[i];
                if (!Modifier.isStatic(f.getModifiers()) && Drawable.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    found.add(f);
                }
            }
        } catch (Exception ignored) {
            // Skip inaccessible class.
        }
        Field[] result = found.isEmpty() ? NO_DRAWABLE_FIELDS : found.toArray(new Field[0]);
        synchronized (VIEW_DRAWABLE_FIELDS_CACHE) {
            VIEW_DRAWABLE_FIELDS_CACHE.put(cls, result);
        }
        return result;
    }

    // =========================================================================
    // View Classification & Tree Query Helpers
    // =========================================================================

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
        if (isFullScreenShortsPlayerContainer(v, name)) {
            return true;
        }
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
        while (cur != null && hops < 16) {
            if (isProtectedPlayerOrNavView(cur)) {
                return true;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
            hops++;
        }
        return false;
    }

    private static boolean isStandaloneTopBarOrSearchContainer(View v, String resNameLower) {
        if (YouTubeScrollToolbarHelper.isAppBarLayoutClass(v)) {
            return false;
        }
        if (isSubclassNamed(v.getClass(), "Toolbar") || isSubclassNamed(v.getClass(), "ActionBarContainer")) {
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

    /**
     * Matches ONLY dedicated full-screen Shorts/Reel player containers & overlays — NEVER generic
     * Shorts shelves, feed thumbnails, History items, Playlist entries, or PivotBar nav tabs!
     */
    private static boolean isFullScreenShortsPlayerContainer(View v, String resNameLower) {
        if (resNameLower.contains("reel_watch")
                || resNameLower.contains("reel_player")
                || resNameLower.contains("reel_recycler")
                || resNameLower.contains("reel_viewer")
                || resNameLower.contains("reel_video_player")
                || resNameLower.contains("reel_vod")
                || resNameLower.contains("reel_fragment")
                || resNameLower.contains("reel_feed")
                || resNameLower.contains("shorts_player")
                || resNameLower.contains("shorts_watch")
                || resNameLower.contains("shorts_container")
                || resNameLower.contains("shorts_fragment")) {
            return true;
        }
        String clsName = v.getClass().getName().toLowerCase(Locale.US);
        return clsName.contains("reelwatch")
                || clsName.contains("reelplayer")
                || clsName.contains("reelrecycler")
                || clsName.contains("shortsplayer");
    }

    private static boolean isPortraitNormalPlayerContainer(View v, String resNameLower, int screenHeight) {
        if (YouTubeFullscreenFilter.removeTopBlackBarEnabled
                && YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get()) {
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

    private static boolean isPureStatusBarSpacer(View v, int statusBarH) {
        if (v == null || v.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (isSubclassNamed(v.getClass(), "Toolbar")
                || isSubclassNamed(v.getClass(), "CollapsingToolbarLayout")) {
            return false;
        }
        if (v instanceof TextView || v instanceof ImageView || v instanceof EditText
                || v instanceof Button || v instanceof ProgressBar) {
            return false;
        }
        if (!v.isLaidOut() || v.getHeight() <= 0) {
            return false;
        }
        if (v instanceof ViewGroup && hasVisibleContentChild((ViewGroup) v, 0)) {
            return false;
        }
        int h = v.getHeight();
        int minSb = getMinStatusBarPx(v, statusBarH);
        int maxSb = statusBarH + YouTubeFullscreenFilter.dpToPx(v.getResources(), 20);
        return h >= minSb && h <= maxSb;
    }

    private static boolean collapseSpacer(View spacer) {
        if (spacer == null) {
            return false;
        }
        try {
            ViewGroup.LayoutParams lp = spacer.getLayoutParams();
            if (lp != null && lp.height != 0) {
                if (!collapsedSpacerHeights.containsKey(spacer)) {
                    collapsedSpacerHeights.put(spacer, lp.height);
                }
                lp.height = 0;
                spacer.setLayoutParams(lp);
                return true;
            }
            if (spacer.getVisibility() == View.VISIBLE) {
                spacer.setVisibility(View.GONE);
                return true;
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "collapseSpacer failed: " + ex.getMessage());
        }
        return false;
    }

    @Nullable
    private static View findFirstVisibleNonSpacerChild(ViewGroup appBar, int statusBarH) {
        int count = appBar.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = appBar.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (isPureStatusBarSpacer(ch, statusBarH)) {
                continue;
            }
            if (ch.isLaidOut() && ch.getHeight() > 0
                    && ch.getHeight() <= YouTubeFullscreenFilter.dpToPx(ch.getResources(), 4)
                    && !isSubclassNamed(ch.getClass(), "Toolbar")
                    && !isSubclassNamed(ch.getClass(), "CollapsingToolbarLayout")) {
                continue;
            }
            return ch;
        }
        return null;
    }

    @Nullable
    private static View findToolbarInsideCollapsing(ViewGroup ctl, int depth) {
        if (ctl == null || depth > 3) {
            return null;
        }
        int count = ctl.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = ctl.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (isSubclassNamed(ch.getClass(), "Toolbar")) {
                return ch;
            }
            if (ch instanceof ViewGroup) {
                View inner = findToolbarInsideCollapsing((ViewGroup) ch, depth + 1);
                if (inner != null) {
                    return inner;
                }
            }
        }
        return null;
    }

    private static boolean stripInternalToolbarStatusBarPadding(View targetBar, int minSb, int maxSb) {
        if (targetBar == null) {
            return false;
        }
        boolean mutated = false;
        Class<?> cls = targetBar.getClass();
        boolean isToolbar = isSubclassNamed(cls, "Toolbar");
        boolean isCollapsing = isSubclassNamed(cls, "CollapsingToolbarLayout");
        if ((isToolbar || isCollapsing)
                && !hasColoredOrGradientBackground(targetBar, maxSb)
                && targetBar.getPaddingTop() >= minSb && targetBar.getPaddingTop() <= maxSb) {
            if (zeroTopPadding(targetBar)) {
                mutated = true;
            }
        }
        if (isCollapsing && targetBar instanceof ViewGroup) {
            View innerToolbar = findToolbarInsideCollapsing((ViewGroup) targetBar, 0);
            if (innerToolbar != null
                    && !hasColoredOrGradientBackground(innerToolbar, maxSb)
                    && innerToolbar.getPaddingTop() >= minSb
                    && innerToolbar.getPaddingTop() <= maxSb) {
                if (zeroTopPadding(innerToolbar)) {
                    mutated = true;
                }
            }
        }
        return mutated;
    }

    private static boolean hasCollapsingHeroInSelfOrParent(@Nullable View v, int statusBarH) {
        if (v == null) {
            return false;
        }
        if (v instanceof ViewGroup && findVisibleCollapsingHeaderContainer((ViewGroup) v, statusBarH) != null) {
            return true;
        }
        ViewParent p = v.getParent();
        if (p instanceof ViewGroup && YouTubeScrollToolbarHelper.isAppBarLayoutClass((View) p)) {
            return findVisibleCollapsingHeaderContainer((ViewGroup) p, statusBarH) != null;
        }
        return false;
    }

    private static int getRelativeTopInAncestor(@Nullable View child, @Nullable View ancestor) {
        int total = 0;
        View cur = child;
        int hops = 0;
        while (cur != null && cur != ancestor && hops < 6) {
            total += cur.getTop();
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
            hops++;
        }
        return total;
    }

    /**
     * Checks whether a CollapsingToolbarLayout's inner Toolbar is already natively offset by
     * statusBarH ONLY when its parent AppBarLayout is at rest (never during scroll pinning!).
     */
    private static boolean isInnerToolbarAlreadyOffsetAtRest(
            @Nullable ViewGroup parentAppBar,
            @Nullable View container,
            int statusBarH
    ) {
        if (parentAppBar == null || parentAppBar.getTop() < -2
                || !(container instanceof ViewGroup) || statusBarH <= 0
                || !isSubclassNamed(container.getClass(), "CollapsingToolbarLayout")) {
            return false;
        }
        View innerTb = findToolbarInsideCollapsing((ViewGroup) container, 0);
        if (innerTb == null || !innerTb.isLaidOut() || innerTb.getHeight() <= 0) {
            return false;
        }
        return getRelativeTopInAncestor(innerTb, container) >= getMinStatusBarPx(container, statusBarH);
    }

    private static boolean applyAppBarFirstChildTopMargin(ViewGroup appBar, int desiredTopPx, int statusBarH) {
        if (appBar == null || appBar.getVisibility() == View.GONE || !appBar.isShown()) {
            return false;
        }
        View target = findFirstVisibleNonSpacerChild(appBar, statusBarH);
        if (target == null || isTallHeroHeader(appBar, statusBarH) || isTallHeroHeader(target, statusBarH)
                || hasColoredOrGradientHeaderInAppBar(appBar, statusBarH)
                || appBar.getPaddingTop() >= getMinStatusBarPx(appBar, statusBarH)
                || isInnerToolbarAlreadyOffsetAtRest(appBar, target, statusBarH)) {
            return false;
        }
        boolean mutated = false;
        WeakReference<View> prevRef = appBarManagedChild.get(appBar);
        View prev = prevRef != null ? prevRef.get() : null;
        if (prev != null && prev != target) {
            if (setIdempotentTopMargin(prev, 0)) {
                mutated = true;
            }
        }
        appBarManagedChild.put(appBar, new WeakReference<>(target));
        if (applyTopBarOffset(target, desiredTopPx)) {
            mutated = true;
        }
        return mutated;
    }

    private static boolean applyTopBarOffset(View target, int desiredTopPx) {
        if (target == null || desiredTopPx < 0) {
            return false;
        }
        ViewGroup.LayoutParams lp = target.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            return setIdempotentTopMargin(target, desiredTopPx);
        }
        return setIdempotentTopPadding(target, desiredTopPx);
    }

    private static boolean setIdempotentTopMargin(View target, int neededPx) {
        if (target == null || neededPx < 0) {
            return false;
        }
        if (neededPx > 0) {
            ViewParent tp = target.getParent();
            if (tp instanceof View && YouTubeScrollToolbarHelper.isAppBarLayoutClass((View) tp)
                    && (((View) tp).getVisibility() == View.GONE || !((View) tp).isShown())) {
                return false;
            }
        }
        try {
            ViewGroup.LayoutParams lp = target.getLayoutParams();
            if (!(lp instanceof ViewGroup.MarginLayoutParams)) {
                return false;
            }
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            MarginRecord rec = marginRecords.get(target);
            if (rec == null) {
                if (neededPx == 0) {
                    return false;
                }
                int baseMargin = mlp.topMargin;
                int sbH = YouTubeFullscreenFilter.cachedStatusBarHeightPx;
                if (sbH > 0 && baseMargin >= (sbH * 3) / 4
                        && baseMargin <= sbH + YouTubeFullscreenFilter.dpToPx(target.getResources(), 16)) {
                    baseMargin = 0;
                }
                rec = new MarginRecord(baseMargin);
                marginRecords.put(target, rec);
            }
            int desiredMargin = rec.baseTopMargin + neededPx;
            boolean changed = false;
            if (mlp.topMargin != desiredMargin) {
                mlp.topMargin = desiredMargin;
                target.setLayoutParams(mlp);
                changed = true;
            }
            if (rec.appliedPx != neededPx) {
                rec.appliedPx = neededPx;
            }
            return changed;
        } catch (Exception ex) {
            Logger.printDebug(() -> "setIdempotentTopMargin failed: " + ex.getMessage());
            return false;
        }
    }

    private static boolean setIdempotentTopPadding(View target, int neededPx) {
        if (target == null || neededPx < 0) {
            return false;
        }
        try {
            PadRecord rec = padRecords.get(target);
            if (rec == null) {
                if (neededPx == 0) {
                    return false;
                }
                ViewGroup.LayoutParams lp = target.getLayoutParams();
                int baseH = lp != null ? lp.height : ViewGroup.LayoutParams.WRAP_CONTENT;
                boolean fixed = baseH > 0;
                int basePad = target.getPaddingTop();
                int sbH = YouTubeFullscreenFilter.cachedStatusBarHeightPx;
                if (sbH > 0 && basePad >= (sbH * 3) / 4
                        && basePad <= sbH + YouTubeFullscreenFilter.dpToPx(target.getResources(), 16)) {
                    basePad = 0;
                    if (fixed && baseH > sbH) {
                        baseH -= sbH;
                    }
                }
                rec = new PadRecord(basePad, baseH, fixed);
                padRecords.put(target, rec);
            }
            boolean changed = false;
            int desiredPad = rec.basePadTop + neededPx;
            if (target.getPaddingTop() != desiredPad) {
                target.setPadding(
                        target.getPaddingLeft(),
                        desiredPad,
                        target.getPaddingRight(),
                        target.getPaddingBottom()
                );
                changed = true;
            }
            if (rec.hadFixedHeight) {
                ViewGroup.LayoutParams lp = target.getLayoutParams();
                int desiredH = rec.baseLpHeight + neededPx;
                if (lp != null && lp.height != desiredH) {
                    lp.height = desiredH;
                    target.setLayoutParams(lp);
                    changed = true;
                }
            }
            if (rec.appliedPx != neededPx) {
                rec.appliedPx = neededPx;
            }
            return changed;
        } catch (Exception ex) {
            Logger.printDebug(() -> "setIdempotentTopPadding failed: " + ex.getMessage());
            return false;
        }
    }

    private static void nullDeclaredDrawableFields(
            View view,
            String classNeedle,
            int statusBarH,
            boolean neutralOnly
    ) {
        try {
            Class<?> c = view.getClass();
            for (int depth = 0; depth < 6 && c != null && c != ViewGroup.class && c != View.class && c != Object.class; depth++) {
                String clsName = c.getName();
                boolean isMaterialOrAndroidX = clsName.startsWith("com.google.android.material.")
                        || clsName.startsWith("androidx.");
                if (isMaterialOrAndroidX && clsName.contains(classNeedle)) {
                    Field[] fields = c.getDeclaredFields();
                    for (int i = 0; i < fields.length; i++) {
                        Field f = fields[i];
                        if (!Modifier.isStatic(f.getModifiers()) && f.getType() == Drawable.class) {
                            f.setAccessible(true);
                            Object raw = f.get(view);
                            if (raw instanceof Drawable) {
                                Drawable d = (Drawable) raw;
                                if (!neutralOnly || isFlatNeutralSurfaceDrawable(d, view, statusBarH)) {
                                    f.set(view, null);
                                    view.invalidate();
                                }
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

    private static void clearScrimsOnViewGroup(
            ViewGroup vg,
            boolean isCoordinator,
            boolean isAppBar,
            boolean isCollapsing,
            boolean isDrawer,
            boolean isScrimInsets,
            boolean isTallHero,
            int statusBarH
    ) {
        Class<?> cls = vg.getClass();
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
            nullDeclaredDrawableFields(vg, "CoordinatorLayout", statusBarH, true);
        }
        if (isDrawer) {
            nullDeclaredDrawableFields(vg, "DrawerLayout", statusBarH, true);
        }
        if (isCollapsing) {
            if (!isTallHero && !hasColoredOrGradientBackground(vg, statusBarH)) {
                invokeNoThrow(vg, "setContentScrimColor", int.class, Color.TRANSPARENT);
                invokeNoThrow(vg, "setContentScrim", Drawable.class, null);
            }
            nullDeclaredDrawableFields(vg, "CollapsingToolbarLayout", statusBarH, true);
        }
        if (isScrimInsets) {
            invokeNoThrow(vg, "setDrawTopInsetForeground", boolean.class, Boolean.FALSE);
            nullDeclaredDrawableFields(vg, "ScrimInsetsFrameLayout", statusBarH, true);
        }
        if (isAppBar) {
            invokeNoThrow(vg, "setLiftOnScroll", boolean.class, Boolean.FALSE);
            invokeNoThrow(vg, "setLifted", boolean.class, Boolean.FALSE);
            nullDeclaredDrawableFields(vg, "AppBarLayout", statusBarH, true);
        }
    }

    @Nullable
    private static View findTopBarDescendant(ViewGroup root, int depth) {
        if (root == null || depth > 5) {
            return null;
        }
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = root.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE || isProtectedPlayerOrNavView(ch)) {
                continue;
            }
            if (YouTubeScrollToolbarHelper.isAppBarLayoutClass(ch) || isSubclassNamed(ch.getClass(), "Toolbar")) {
                return ch;
            }
            String name = getViewEntryNameLower(ch);
            if (name.equals("toolbar") || name.equals("action_bar")) {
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

    @Nullable
    private static ViewGroup findDirectFullHeightScroller(ViewGroup parent, int screenHeight, int depth) {
        if (parent == null || depth > 2) {
            return null;
        }
        int count = parent.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = parent.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE || isProtectedPlayerOrNavView(ch)) {
                continue;
            }
            if (ch instanceof ViewGroup && ch.getHeight() >= (int) (screenHeight * 0.45f)) {
                ViewGroup chVg = (ViewGroup) ch;
                if (isEdgeToEdgeScrollContainer(chVg)) {
                    return chVg;
                }
                ViewGroup nested = findDirectFullHeightScroller(chVg, screenHeight, depth + 1);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static boolean hasVisibleContentChild(ViewGroup vg, int depth) {
        if (vg == null || depth > 5) {
            return false;
        }
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = vg.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (ch.getWidth() <= 0 || ch.getHeight() <= 0) {
                continue;
            }
            if (ch instanceof TextView || ch instanceof ImageView || ch instanceof EditText || ch instanceof Button) {
                return true;
            }
            if (ch instanceof ViewGroup && hasVisibleContentChild((ViewGroup) ch, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsVisibleSearchEditTextShallow(View view, int depth) {
        if (view == null || depth > 5 || view.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (view instanceof EditText && view.isShown()) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsVisibleSearchEditTextShallow(vg.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    private static View findToolbarContentLeaf(View root, int screenW, int statusBarH, int depth) {
        if (root == null || depth > 6 || root.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (root instanceof TextView || root instanceof ImageView || root instanceof EditText || root instanceof Button) {
            int w = root.getWidth();
            int h = root.getHeight();
            if (w > 0 && h > 0 && w < Math.round(screenW * 0.92f)
                    && h <= statusBarH + YouTubeFullscreenFilter.dpToPx(root.getResources(), 72)) {
                return root;
            }
            return null;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            View best = null;
            int bestTop = Integer.MAX_VALUE;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View ch = vg.getChildAt(i);
                if (ch == null || ch.getVisibility() != View.VISIBLE) {
                    continue;
                }
                View leaf = findToolbarContentLeaf(ch, screenW, statusBarH, depth + 1);
                if (leaf != null) {
                    leaf.getLocationOnScreen(tmpLoc);
                    if (tmpLoc[1] < bestTop) {
                        bestTop = tmpLoc[1];
                        best = leaf;
                    }
                }
            }
            return best;
        }
        return null;
    }

    private static boolean hasActiveVerticalTranslation(View v, View decorView) {
        View cur = v;
        int hops = 0;
        while (cur != null && cur != decorView && hops < 12) {
            if (Math.abs(cur.getTranslationY()) > 1.5f) {
                return true;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
            hops++;
        }
        return false;
    }

    // =========================================================================
    // Playlist Collapsing-Header Real Backdrop Bleed (Zero Fake Color Strips)
    // =========================================================================

    @Nullable
    private static ViewGroup findVisibleCollapsingHeaderContainer(ViewGroup root, int statusBarH) {
        return findVisibleCollapsingHeaderRecursive(root, statusBarH, 0);
    }

    @Nullable
    private static ViewGroup findVisibleCollapsingHeaderRecursive(ViewGroup root, int statusBarH, int depth) {
        if (root == null || depth > 3 || root.getVisibility() != View.VISIBLE) {
            return null;
        }
        int minHeroH = Math.max(statusBarH, 0) + YouTubeFullscreenFilter.dpToPx(root.getResources(), 64);
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = root.getChildAt(i);
            if (!(ch instanceof ViewGroup) || ch.getVisibility() != View.VISIBLE) {
                continue;
            }
            String name = getViewEntryNameLower(ch);
            if (name.equals("collapsing_header_container") || name.contains("collapsing_header")) {
                if (ch.isLaidOut() && ch.getHeight() > minHeroH && ((ViewGroup) ch).getChildCount() > 0) {
                    return (ViewGroup) ch;
                }
                return null;
            }
            if (isSubclassNamed(ch.getClass(), "CollapsingToolbarLayout")) {
                ViewGroup nested = findVisibleCollapsingHeaderRecursive((ViewGroup) ch, statusBarH, depth + 1);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static void unclipCollapsingHeroChain(ViewGroup collapsingHeader, View decorView, int bleedPx) {
        if (collapsingHeader == null || bleedPx <= 0) {
            return;
        }
        // Allow ONLY the top status-bar bleed (y = -bleedPx..0) on collapsing_header_container and
        // its Litho root(s) (e.g. hhf) while strictly clipping left (< 0), right (> w), and bottom (> h).
        unclipWithTopOnlyClipBounds(collapsingHeader, bleedPx);
        for (int i = 0; i < collapsingHeader.getChildCount(); i++) {
            View ch = collapsingHeader.getChildAt(i);
            if (ch instanceof ViewGroup && ch.getVisibility() == View.VISIBLE) {
                unclipWithTopOnlyClipBounds(ch, bleedPx);
            }
        }
        // Walk ancestors ONLY up through MainCollapsingToolbarLayout -> ElevatedAppBarLayout and STOP!
        // NEVER unclip browse_fragment_layout_coordinator_layout or pane_fragment_container so:
        //  1) Blurred video backdrops can NEVER leak downward over the black/gray playlist video list,
        //  2) Exiting the playlist fragment stays 100% clipped with zero screen flash/pop.
        ViewParent p = collapsingHeader.getParent();
        int hops = 0;
        while (p instanceof View && p != decorView && hops < 5) {
            View anc = (View) p;
            if (isWatchWhileContainer(anc) || isProtectedPlayerOrNavView(anc)
                    || anc.getId() == android.R.id.content
                    || anc.getId() == YouTubeFullscreenFilter.paneFragmentContainerId
                    || isSubclassNamed(anc.getClass(), "CoordinatorLayout")) {
                break;
            }
            if (YouTubeScrollToolbarHelper.isAppBarLayoutClass(anc)) {
                // ElevatedAppBarLayout already starts at y = 0; clip strictly to its own (0, 0, w, h)
                // so y = 0..statusBarH draws seamlessly while bottom > h is 100% hard-clipped!
                unclipWithTopOnlyClipBounds(anc, 0);
                break;
            }
            unclipWithTopOnlyClipBounds(anc, bleedPx);
            p = anc.getParent();
            hops++;
        }
    }

    /**
     * Returns true ONLY when {@code collapsingHeader} contains a full-bleed backdrop ImageView or
     * colored/gradient backdrop leaf (e.g. Playlist blurred artwork + gradient fade overlay).
     * Returns false for You tab's channel header whose diagonal navy gradient lives BEHIND AppBarLayout!
     */
    private static boolean hasFullBleedBackdropImageInHeader(
            @Nullable ViewGroup collapsingHeader,
            int screenW,
            int statusBarH
    ) {
        if (collapsingHeader == null || !collapsingHeader.isLaidOut()) {
            return false;
        }
        int effectiveW = screenW > 0 ? screenW : collapsingHeader.getWidth();
        int headerH = collapsingHeader.getHeight();
        if (effectiveW <= 0 || headerH <= Math.max(statusBarH, 0)) {
            return false;
        }
        int minBackdropW = (int) (effectiveW * 0.94f);
        int minBackdropH = (int) (headerH * 0.70f);
        int maxTopTol = YouTubeFullscreenFilter.dpToPx(collapsingHeader.getResources(), 8);
        return hasFullBleedBackdropRecursive(collapsingHeader, minBackdropW, minBackdropH, maxTopTol, statusBarH, 0);
    }

    private static boolean hasFullBleedBackdropRecursive(
            ViewGroup container,
            int minBackdropW,
            int minBackdropH,
            int maxTopTol,
            int statusBarH,
            int depth
    ) {
        if (container == null || depth > 3 || container.getVisibility() != View.VISIBLE) {
            return false;
        }
        int count = container.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = container.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE || !ch.isLaidOut()) {
                continue;
            }
            if (ch instanceof TextView || ch instanceof Button || ch instanceof EditText
                    || ch instanceof ProgressBar || ch instanceof SurfaceView || ch instanceof TextureView) {
                continue;
            }
            int w = ch.getWidth();
            int h = ch.getHeight();
            int top = ch.getTop();
            if (!(ch instanceof ViewGroup)
                    && w >= minBackdropW && h >= minBackdropH && top <= maxTopTol
                    && (ch instanceof ImageView || hasColoredOrGradientBackground(ch, statusBarH))) {
                return true;
            }
            if (ch instanceof ViewGroup && w >= minBackdropW && h >= minBackdropH && top <= maxTopTol) {
                if (hasFullBleedBackdropRecursive((ViewGroup) ch, minBackdropW, minBackdropH, maxTopTol, statusBarH, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean stretchCollapsingHeroBackdrops(ViewGroup collapsingHeader, int screenW, int bleedPx) {
        if (collapsingHeader == null || screenW <= 0 || bleedPx <= 0 || !collapsingHeader.isLaidOut()) {
            return false;
        }
        int headerH = collapsingHeader.getHeight();
        if (headerH <= bleedPx) {
            return false;
        }
        int minBackdropW = (int) (screenW * 0.94f);
        int minBackdropH = (int) (headerH * 0.70f);
        int maxTopTol = YouTubeFullscreenFilter.dpToPx(collapsingHeader.getResources(), 8);
        return stretchFullBleedBackdropRecursive(
                collapsingHeader, minBackdropW, minBackdropH, maxTopTol, bleedPx, 0);
    }

    private static boolean stretchFullBleedBackdropRecursive(
            ViewGroup container,
            int minBackdropW,
            int minBackdropH,
            int maxTopTol,
            int bleedPx,
            int depth
    ) {
        if (container == null || depth > 3 || container.getVisibility() != View.VISIBLE) {
            return false;
        }
        boolean mutated = false;
        int count = container.getChildCount();
        for (int i = 0; i < count; i++) {
            View ch = container.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE || !ch.isLaidOut()) {
                continue;
            }
            if (ch instanceof TextView || ch instanceof Button || ch instanceof EditText
                    || ch instanceof ProgressBar || ch instanceof SurfaceView || ch instanceof TextureView) {
                continue;
            }
            int w = ch.getWidth();
            int h = ch.getHeight();
            int top = ch.getTop();
            // Match ONLY full-bleed backdrop ImageViews (or non-container colored backdrop leaves) anchored
            // at top <= 8dp spanning >= 94% width and >= 70% hero height — NEVER cover art, titles, or buttons!
            boolean isFullBleedBackdropLeaf = !(ch instanceof ViewGroup)
                    && w >= minBackdropW
                    && h >= minBackdropH
                    && top <= maxTopTol
                    && (ch instanceof ImageView || hasColoredOrGradientBackground(ch, bleedPx));
            if (isFullBleedBackdropLeaf) {
                if (!stretchedHeroBackdrops.containsKey(ch)) {
                    stretchedHeroBackdrops.put(ch, new StretchedBackdropRecord(ch.getPivotY(), ch.getScaleY()));
                }
                float targetPivotY = (float) h;
                float targetScaleY = (h + bleedPx + 2f) / (float) h;
                if (Math.abs(ch.getPivotY() - targetPivotY) > 0.5f) {
                    ch.setPivotY(targetPivotY);
                    mutated = true;
                }
                if (Math.abs(ch.getScaleY() - targetScaleY) > 0.0005f) {
                    ch.setScaleY(targetScaleY);
                    mutated = true;
                }
            } else if (ch instanceof ViewGroup && w >= minBackdropW && h >= minBackdropH && top <= maxTopTol) {
                unclipWithTopOnlyClipBounds(ch, bleedPx);
                if (stretchFullBleedBackdropRecursive(
                        (ViewGroup) ch, minBackdropW, minBackdropH, maxTopTol, bleedPx, depth + 1)) {
                    mutated = true;
                }
            }
        }
        return mutated;
    }

    // =========================================================================
    // Geometric Single-Inset Visual Invariants
    // =========================================================================

    private static final int INVARIANT_CLEAN = 0;
    private static final int INVARIANT_MUTATED = 1;
    private static final int INVARIANT_DEFER = 2;

    private static int enforceTopBarInvariant(
            View topBar,
            View decorView,
            int screenW,
            int decorTop,
            int statusBarH,
            int desiredTop,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (!topBar.isLaidOut() || topBar.getWidth() <= 0 || topBar.getHeight() <= 0) {
            return INVARIANT_DEFER;
        }
        if (hasActiveVerticalTranslation(topBar, decorView)) {
            return INVARIANT_DEFER;
        }

        topBar.getLocationOnScreen(tmpLoc);
        int barTop = tmpLoc[1] - decorTop;

        boolean mutated = false;
        int minSb = getMinStatusBarPx(topBar, statusBarH);
        int maxSb = getMaxStatusBarTolerance(topBar, statusBarH);
        ViewGroup appBar = null;
        View targetBar = topBar;
        ViewGroup collapsingHeader = null;
        boolean isTallHero = isTallHeroHeader(topBar, statusBarH);

        if (topBar instanceof ViewGroup && YouTubeScrollToolbarHelper.isAppBarLayoutClass(topBar)) {
            appBar = (ViewGroup) topBar;
            trackedAppBars.add(appBar);
            if (state != null) {
                state.trackedAppBarRef = new WeakReference<>(appBar);
                if (YouTubeFullscreenFilter.homeScrollToolbarEnabled
                        && YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get()) {
                    Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
                    if (act != null && !state.hookedAppBars.containsKey(appBar)) {
                        YouTubeScrollToolbarHelper.syncDiscoveredAppBar(act, state, appBar);
                    }
                }
            }
            collapsingHeader = findVisibleCollapsingHeaderContainer(appBar, statusBarH);
            View resolved = findFirstVisibleNonSpacerChild(appBar, statusBarH);
            if (resolved != null) {
                targetBar = resolved;
                if (collapsingHeader != null || isTallHeroHeader(targetBar, statusBarH)) {
                    isTallHero = true;
                }
                if (state != null) {
                    state.trackedAppBarFirstChildRef = new WeakReference<>(targetBar);
                    state.trackedAppBarHeroMode = isTallHero;
                }
                WeakReference<View> prevRef = appBarManagedChild.get(appBar);
                View prev = prevRef != null ? prevRef.get() : null;
                if (prev != null && prev != targetBar && setIdempotentTopMargin(prev, 0)) {
                    mutated = true;
                }
                appBarManagedChild.put(appBar, new WeakReference<>(targetBar));
            }
            if (collapsingHeader != null) {
                if (readTopMargin(appBar) > 0 && readTopMargin(appBar) <= maxSb && zeroTopMargin(appBar)) {
                    mutated = true;
                }
            } else if (isTallHero) {
                if (readTopMargin(appBar) > 0 && readTopMargin(appBar) <= maxSb && zeroTopMargin(appBar)) {
                    mutated = true;
                }
            } else if (clearTopPaddingOrMarginIfStatusBarSized(appBar, maxSb)) {
                mutated = true;
            }
        } else if (topBar instanceof ViewGroup) {
            collapsingHeader = findVisibleCollapsingHeaderContainer((ViewGroup) topBar, statusBarH);
            if (collapsingHeader != null) {
                isTallHero = true;
            }
        }

        if (targetBar == null || !targetBar.isLaidOut() || targetBar.getWidth() <= 0 || targetBar.getHeight() <= 0) {
            return mutated ? INVARIANT_MUTATED : INVARIANT_DEFER;
        }

        View innerTb = (targetBar instanceof ViewGroup && !isSubclassNamed(targetBar.getClass(), "Toolbar"))
                ? findToolbarInsideCollapsing((ViewGroup) targetBar, 0)
                : null;
        boolean appBarColored = collapsingHeader == null && appBar != null && hasColoredOrGradientBackground(appBar, statusBarH);
        boolean targetColored = collapsingHeader == null && hasColoredOrGradientBackground(targetBar, statusBarH);
        boolean innerColored = collapsingHeader == null && innerTb != null && hasColoredOrGradientBackground(innerTb, statusBarH);
        boolean anyColored = appBarColored || targetColored || innerColored;

        if (state != null && appBar != null) {
            state.trackedAppBarColoredMode = anyColored;
        }

        // Path 0: Collapsing-Hero Header (MainCollapsingToolbarLayout containing visible collapsing_header_container):
        //  - Playlist (has full-bleed blurred backdrop + gradient ImageViews): apply strict top-only clipBounds
        //    and stretch ONLY the real full-bleed backdrop ImageViews upward from their bottom edge behind status bar!
        //  - You tab (no full-bleed backdrop ImageViews; real diagonal navy gradient is BEHIND AppBarLayout):
        //    clear flat neutral black surfaces inside the header so the gradient shines seamlessly while keeping
        //    Accounts v + gear Toolbar strictly at y = statusBarH!
        if (collapsingHeader != null) {
            boolean hasPlaylistBackdrop = hasFullBleedBackdropImageInHeader(collapsingHeader, screenW, statusBarH);
            if (hasPlaylistBackdrop) {
                trackedCollapsingHeaders.add(collapsingHeader);
                unclipCollapsingHeroChain(collapsingHeader, decorView, desiredTop);
                if (stretchCollapsingHeroBackdrops(collapsingHeader, screenW, desiredTop)) {
                    mutated = true;
                }
            } else if (YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.get()) {
                clearNeutralSurfaceBackgroundsInSubtree(
                        appBar != null ? appBar : targetBar, screenW, statusBarH, 0);
            }
            if (barTop >= -2) {
                int tol2dp = YouTubeFullscreenFilter.dpToPx(targetBar.getResources(), 2);
                int safeFloor = statusBarH - tol2dp;
                int doubleInsetTrigger = desiredTop + Math.round(statusBarH * 0.65f);
                View toolbarAnchor = innerTb != null ? innerTb : targetBar;
                toolbarAnchor.getLocationOnScreen(tmpLoc);
                int tbTop = tmpLoc[1] - decorTop;
                if (tbTop < desiredTop - tol2dp) {
                    // Only offset targetBar if it dropped behind the status bar (never double-offset!).
                    if (applyTopBarOffset(targetBar, desiredTop)) {
                        mutated = true;
                    }
                } else if (tbTop >= doubleInsetTrigger) {
                    if (stripDuplicateTopInsetsForToolbar(
                            appBar, targetBar, innerTb, decorView, decorTop, barTop,
                            tbTop, doubleInsetTrigger, safeFloor, statusBarH, minSb, maxSb, "Path0")) {
                        mutated = true;
                    }
                }
            }
            return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }

        // If AppBarLayout is currently scrolled partially off-screen (barTop < -2), still make sure a
        // standard neutral AppBarLayout child has its topMargin = desiredTop recorded so scrolling back
        // up NEVER lands the Toolbar behind the status bar!
        if (barTop < -2) {
            if (!isTallHero && !anyColored && appBar != null && appBar.getPaddingTop() == 0) {
                if (applyTopBarOffset(targetBar, desiredTop)) {
                    mutated = true;
                }
                if (stripInternalToolbarStatusBarPadding(targetBar, minSb, maxSb)) {
                    mutated = true;
                }
            }
            return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }

        // Path 1: Tall non-collapsing hero header:
        // Pull uncolored ancestors/spacers to y = 0 and keep targetBar topMargin = 0 so the REAL
        // ambient/hero gradient stretches from y = 0 behind the status bar. Keep toolbar & hero
        // content cleanly below the status bar via unified paddingTop on targetBar if needed.
        if (isTallHero) {
            int pulledUpPx = 0;
            MarginRecord existingRec = marginRecords.get(targetBar);
            if (existingRec != null && existingRec.appliedPx > 0) {
                pulledUpPx += existingRec.appliedPx;
                if (setIdempotentTopMargin(targetBar, 0)) {
                    mutated = true;
                }
            } else {
                int nativeMargin = readTopMargin(targetBar);
                if (nativeMargin >= minSb && nativeMargin <= maxSb && zeroTopMargin(targetBar)) {
                    pulledUpPx += nativeMargin;
                    mutated = true;
                }
            }
            if (innerTb != null) {
                MarginRecord innerRec = marginRecords.get(innerTb);
                if (innerRec != null && innerRec.appliedPx > 0 && setIdempotentTopMargin(innerTb, 0)) {
                    mutated = true;
                }
            }
            targetBar.getLocationOnScreen(tmpLoc);
            int curTargetTop = tmpLoc[1] - decorTop - pulledUpPx;
            if (curTargetTop >= minSb) {
                int ancPulled = pullUncoloredAncestorsToZero(targetBar, decorView, decorTop, statusBarH, minSb, maxSb);
                if (ancPulled > 0) {
                    pulledUpPx += ancPulled;
                    mutated = true;
                }
            }
            int targetBarTop = tmpLoc[1] - decorTop - pulledUpPx;
            int barContentTop = targetBarTop + targetBar.getPaddingTop();
            View contentAnchor = findToolbarContentLeaf(targetBar, screenW, statusBarH, 0);
            int leafTop = barContentTop;
            if (contentAnchor != null) {
                contentAnchor.getLocationOnScreen(tmpLoc);
                leafTop = tmpLoc[1] - decorTop - pulledUpPx;
            }
            int tol2dp = YouTubeFullscreenFilter.dpToPx(targetBar.getResources(), 2);
            int safeFloor = statusBarH - tol2dp;
            int leafDoubleTrigger = desiredTop + Math.max(
                    YouTubeFullscreenFilter.dpToPx(targetBar.getResources(), 28),
                    Math.round(statusBarH * 0.65f)
            );
            if (leafTop < desiredTop - tol2dp) {
                if (setIdempotentTopPadding(targetBar, desiredTop)) {
                    mutated = true;
                }
            } else if (leafTop >= leafDoubleTrigger) {
                if (stripDuplicateTopInsetsForToolbar(
                        appBar, targetBar, innerTb, decorView, decorTop, barTop,
                        leafTop, leafDoubleTrigger, safeFloor, statusBarH, minSb, maxSb, "Path1")) {
                    mutated = true;
                }
            }
            return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }

        // Path 2: Colored/gradient standard-height header (Playlist CollapsingToolbarLayout OR Toolbar):
        // Stretch the REAL colored/gradient view up to y = 0 (topMargin = 0) and apply idempotent
        // paddingTop = desiredTop (+ guarded fixed lp.height) so the REAL background fills y = 0..bottom
        // while <-, search, : stay strictly at y = statusBarH with zero squishing!
        if (targetColored || innerColored || appBarColored) {
            View colorOwner = targetColored ? targetBar : (innerColored ? innerTb : appBar);
            // Revert any topMargin on targetBar (and innerTb) so the REAL background starts at y = 0!
            MarginRecord existingRec = marginRecords.get(targetBar);
            if (existingRec != null && existingRec.appliedPx > 0 && setIdempotentTopMargin(targetBar, 0)) {
                mutated = true;
            } else {
                int nativeMargin = readTopMargin(targetBar);
                if (nativeMargin >= minSb && nativeMargin <= maxSb && zeroTopMargin(targetBar)) {
                    mutated = true;
                }
            }
            if (innerTb != null) {
                MarginRecord innerRec = marginRecords.get(innerTb);
                if (innerRec != null && innerRec.appliedPx > 0 && setIdempotentTopMargin(innerTb, 0)) {
                    mutated = true;
                } else {
                    int innerNativeM = readTopMargin(innerTb);
                    if (innerNativeM >= minSb && innerNativeM <= maxSb && zeroTopMargin(innerTb)) {
                        mutated = true;
                    }
                }
            }
            if (pullUncoloredAncestorsToZero(colorOwner, decorView, decorTop, statusBarH, minSb, maxSb) > 0) {
                mutated = true;
            }
            if (colorOwner == innerTb && targetBar != innerTb) {
                PadRecord tbPad = padRecords.get(targetBar);
                if (tbPad != null && tbPad.appliedPx > 0 && setIdempotentTopPadding(targetBar, 0)) {
                    mutated = true;
                } else if (targetBar.getPaddingTop() >= minSb && targetBar.getPaddingTop() <= maxSb
                        && zeroTopPadding(targetBar)) {
                    mutated = true;
                }
            } else if (colorOwner == targetBar && innerTb != null) {
                if (stripInternalToolbarStatusBarPadding(innerTb, minSb, maxSb)) {
                    mutated = true;
                }
            }
            if (setIdempotentTopPadding(colorOwner, desiredTop)) {
                mutated = true;
            }
            return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }

        // Path 3: Standard neutral/transparent toolbar (Home, Subscriptions, Search, or Playlist
        // with transparent Toolbar floating over a real gradient backdrop / RecyclerView):
        // Pull uncolored ancestors/spacers below WatchWhile to y = 0 so the REAL backdrop behind the
        // transparent Toolbar reaches y = 0, while offsetting targetBar cleanly via lp.topMargin!
        int pulledOuterPx = pullUncoloredAncestorsToZero(topBar, decorView, decorTop, statusBarH, minSb, maxSb);
        if (pulledOuterPx > 0) {
            mutated = true;
        }

        PadRecord prevPad = padRecords.get(targetBar);
        if (prevPad != null && prevPad.appliedPx > 0 && setIdempotentTopPadding(targetBar, 0)) {
            mutated = true;
        }
        if (innerTb != null) {
            PadRecord innerPad = padRecords.get(innerTb);
            if (innerPad != null && innerPad.appliedPx > 0 && setIdempotentTopPadding(innerTb, 0)) {
                mutated = true;
            }
        }
        if (stripInternalToolbarStatusBarPadding(targetBar, minSb, maxSb)) {
            mutated = true;
        }

        targetBar.getLocationOnScreen(tmpLoc);
        int targetBarTop = tmpLoc[1] - decorTop - pulledOuterPx;
        if (targetBarTop < -2) {
            return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }
        int barContentTop = targetBarTop + targetBar.getPaddingTop();

        View contentAnchor = findToolbarContentLeaf(targetBar, screenW, statusBarH, 0);
        int leafTop = barContentTop;
        if (contentAnchor != null) {
            contentAnchor.getLocationOnScreen(tmpLoc);
            leafTop = tmpLoc[1] - decorTop - pulledOuterPx;
        }

        int tol2dp = YouTubeFullscreenFilter.dpToPx(targetBar.getResources(), 2);
        int minCollide = desiredTop - tol2dp;
        int safeFloor = statusBarH - tol2dp;

        int effectiveBarTop = targetBarTop;
        if (innerTb != null && innerTb.isLaidOut() && innerTb.getHeight() > 0) {
            innerTb.getLocationOnScreen(tmpLoc);
            effectiveBarTop = tmpLoc[1] - decorTop - pulledOuterPx;
        }

        if (effectiveBarTop < minCollide || leafTop < minCollide) {
            if (applyTopBarOffset(targetBar, desiredTop)) {
                mutated = true;
            }
            return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }

        int barDeadSpaceTrigger = desiredTop + Math.min(
                YouTubeFullscreenFilter.dpToPx(targetBar.getResources(), 24),
                Math.round(statusBarH * 0.65f)
        );
        int leafDeadSpaceTrigger = desiredTop + Math.max(
                YouTubeFullscreenFilter.dpToPx(targetBar.getResources(), 28),
                Math.round(statusBarH * 0.65f)
        );

        boolean barHasGap = (Math.max(barContentTop, effectiveBarTop) >= barDeadSpaceTrigger);
        boolean leafHasGap = (contentAnchor != null && leafTop >= leafDeadSpaceTrigger);
        if (!barHasGap && !leafHasGap) {
            return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }

        int trackedTop = barHasGap ? Math.max(barContentTop, effectiveBarTop) : leafTop;
        int deadSpaceTrigger = barHasGap ? barDeadSpaceTrigger : leafDeadSpaceTrigger;

        // First revert any duplicate recorded offset on targetBar/innerTb (e.g. when CollapsingToolbarLayout
        // received native status-bar insets after we had already applied topMargin).
        if (stripDuplicateTopInsetsForToolbar(
                appBar, targetBar, innerTb, decorView, decorTop, barTop,
                trackedTop, deadSpaceTrigger, safeFloor, statusBarH, minSb, maxSb, "Path3")) {
            return INVARIANT_MUTATED;
        }

        List<View> chain = buildAncestorChain(targetBar, decorView);

        for (int i = chain.size() - 1; i > 0 && trackedTop >= deadSpaceTrigger; i--) {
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

        for (int i = 0; i < chain.size() && trackedTop >= deadSpaceTrigger; i++) {
            View anc = chain.get(i);
            if (!(anc.getParent() instanceof ViewGroup) || anc.getParent() instanceof FrameLayout) {
                continue;
            }
            ViewGroup parent = (ViewGroup) anc.getParent();
            anc.getLocationOnScreen(tmpLoc);
            int ancTop = tmpLoc[1] - decorTop;
            int tol6dp = YouTubeFullscreenFilter.dpToPx(parent.getResources(), 6);
            for (int s = 0; s < parent.getChildCount() && trackedTop >= deadSpaceTrigger; s++) {
                View sib = parent.getChildAt(s);
                if (sib == null || sib == anc || sib.getVisibility() != View.VISIBLE) {
                    continue;
                }
                int sibH = sib.getHeight();
                if (sibH < minSb || sibH > statusBarH + YouTubeFullscreenFilter.dpToPx(sib.getResources(), 64)) {
                    continue;
                }
                sib.getLocationOnScreen(tmpLoc);
                int sibTop = tmpLoc[1] - decorTop;
                if (sibTop + sibH > ancTop + tol6dp) {
                    continue;
                }
                if (isPureStatusBarSpacer(sib, statusBarH) && trackedTop - sibH >= safeFloor) {
                    if (collapseSpacer(sib)) {
                        mutated = true;
                        trackedTop -= sibH;
                    }
                }
            }
        }

        if (trackedTop >= deadSpaceTrigger) {
            int pTop = targetBar.getPaddingTop();
            if (pTop >= minSb && pTop <= maxSb && trackedTop - pTop >= safeFloor) {
                if (zeroTopPadding(targetBar)) {
                    mutated = true;
                }
            }
        }

        return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
    }

    /**
     * Safely strips duplicate top insets from a double-offset toolbar (e.g. You tab toolbar sitting at
     * ~2 * statusBarH) while strictly preserving safeFloor so the toolbar never slides behind the status bar.
     */
    private static boolean stripDuplicateTopInsetsForToolbar(
            @Nullable ViewGroup appBar,
            @Nullable View targetBar,
            @Nullable View innerTb,
            View decorView,
            int decorTop,
            int barTop,
            int initialTop,
            int triggerTop,
            int safeFloor,
            int statusBarH,
            int minSb,
            int maxSb,
            String pathTag
    ) {
        int curTop = initialTop;
        boolean mutated = false;

        if (targetBar != null && curTop >= triggerTop) {
            MarginRecord mRec = marginRecords.get(targetBar);
            if (mRec != null && mRec.appliedPx > 0 && curTop - mRec.appliedPx >= safeFloor) {
                int delta = mRec.appliedPx;
                if (setIdempotentTopMargin(targetBar, 0)) {
                    curTop -= delta;
                    mutated = true;
                }
            }
        }
        if (targetBar != null && curTop >= triggerTop) {
            PadRecord pRec = padRecords.get(targetBar);
            if (pRec != null && pRec.appliedPx > 0 && curTop - pRec.appliedPx >= safeFloor) {
                int delta = pRec.appliedPx;
                if (setIdempotentTopPadding(targetBar, 0)) {
                    curTop -= delta;
                    mutated = true;
                }
            }
        }
        if (innerTb != null && curTop >= triggerTop) {
            MarginRecord im = marginRecords.get(innerTb);
            if (im != null && im.appliedPx > 0 && curTop - im.appliedPx >= safeFloor) {
                int delta = im.appliedPx;
                if (setIdempotentTopMargin(innerTb, 0)) {
                    curTop -= delta;
                    mutated = true;
                }
            }
            PadRecord ip = padRecords.get(innerTb);
            if (ip != null && ip.appliedPx > 0 && curTop >= triggerTop && curTop - ip.appliedPx >= safeFloor) {
                int delta = ip.appliedPx;
                if (setIdempotentTopPadding(innerTb, 0)) {
                    curTop -= delta;
                    mutated = true;
                }
            }
        }
        if (curTop >= triggerTop && appBar != null && barTop >= minSb) {
            int pulled = pullUncoloredAncestorsToZero(appBar, decorView, decorTop, statusBarH, minSb, maxSb);
            if (pulled > 0) {
                curTop -= pulled;
                mutated = true;
            }
        }
        boolean allowZeroHeaderPadding = !"Path0".equals(pathTag);
        if (curTop >= triggerTop && targetBar != null) {
            int nativeMargin = readTopMargin(targetBar);
            if (nativeMargin >= minSb && nativeMargin <= maxSb && curTop - nativeMargin >= safeFloor
                    && zeroTopMargin(targetBar)) {
                curTop -= nativeMargin;
                mutated = true;
            }
            if (allowZeroHeaderPadding && curTop >= triggerTop) {
                int nativePad = targetBar.getPaddingTop();
                if (nativePad >= minSb && nativePad <= maxSb
                        && curTop - nativePad >= safeFloor && zeroTopPadding(targetBar)) {
                    curTop -= nativePad;
                    mutated = true;
                }
            }
        }
        if (curTop >= triggerTop && innerTb != null) {
            int innerMargin = readTopMargin(innerTb);
            if (innerMargin >= minSb && innerMargin <= maxSb && curTop - innerMargin >= safeFloor
                    && zeroTopMargin(innerTb)) {
                curTop -= innerMargin;
                mutated = true;
            }
            if (allowZeroHeaderPadding && curTop >= triggerTop) {
                int innerPad = innerTb.getPaddingTop();
                if (innerPad >= minSb && innerPad <= maxSb
                        && curTop - innerPad >= safeFloor && zeroTopPadding(innerTb)) {
                    curTop -= innerPad;
                    mutated = true;
                }
            }
        }
        if (allowZeroHeaderPadding && curTop >= triggerTop && appBar != null) {
            int appPad = appBar.getPaddingTop();
            if (appPad >= minSb && appPad <= maxSb && curTop - appPad >= safeFloor && zeroTopPadding(appBar)) {
                curTop -= appPad;
                mutated = true;
            }
        }
        if (mutated) {
            final int finalTop = curTop;
            Logger.printDebug(() -> "TSB " + pathTag + " stripped duplicate top inset: top "
                    + initialTop + " -> " + finalTop + " (sbH=" + statusBarH + ")");
        }
        return mutated;
    }

    private static int enforceSearchBarInvariant(
            EditText searchEdit,
            View decorView,
            int screenW,
            int decorTop,
            int statusBarH,
            int desiredTop
    ) {
        if (!searchEdit.isLaidOut() || searchEdit.getWidth() <= 0 || searchEdit.getHeight() <= 0) {
            return INVARIANT_DEFER;
        }
        if (hasActiveVerticalTranslation(searchEdit, decorView)) {
            return INVARIANT_DEFER;
        }
        searchEdit.getLocationOnScreen(tmpLoc);
        int editTop = tmpLoc[1] - decorTop;
        if (editTop < -2 || editTop > statusBarH * 3 + YouTubeFullscreenFilter.dpToPx(searchEdit.getResources(), 96)) {
            return INVARIANT_CLEAN;
        }

        View headerTarget = null;
        View cur = searchEdit;
        int hops = 0;
        int maxBarH = statusBarH + YouTubeFullscreenFilter.dpToPx(searchEdit.getResources(), 112);
        while (cur != null && cur != decorView && cur.getId() != android.R.id.content && hops < 8) {
            String name = getViewEntryNameLower(cur);
            if (isSubclassNamed(cur.getClass(), "CollapsingToolbarLayout")
                    || isSubclassNamed(cur.getClass(), "Toolbar")
                    || name.contains("search_bar")
                    || name.contains("search_header")
                    || name.contains("toolbar_container")
                    || name.equals("action_bar_container")) {
                headerTarget = cur;
                if (cur.getParent() instanceof View
                        && isSubclassNamed(cur.getParent().getClass(), "CollapsingToolbarLayout")) {
                    headerTarget = (View) cur.getParent();
                }
                break;
            }
            if (cur instanceof ViewGroup && cur.getWidth() >= Math.round(screenW * 0.85f)
                    && cur.getHeight() > 0 && cur.getHeight() <= maxBarH) {
                headerTarget = cur;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
            hops++;
        }
        if (headerTarget == null) {
            return INVARIANT_CLEAN;
        }

        int tol2dp = YouTubeFullscreenFilter.dpToPx(searchEdit.getResources(), 2);
        if (editTop < desiredTop - tol2dp) {
            return applyTopBarOffset(headerTarget, desiredTop) ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }

        int deadSpaceTrigger = desiredTop + Math.max(
                YouTubeFullscreenFilter.dpToPx(searchEdit.getResources(), 28),
                Math.round(statusBarH * 0.65f)
        );
        if (editTop >= deadSpaceTrigger) {
            boolean mutated = false;
            int minSb = getMinStatusBarPx(searchEdit, statusBarH);
            int maxSb = getMaxStatusBarTolerance(searchEdit, statusBarH);
            int safeFloor = statusBarH - tol2dp;
            int trackedTop = editTop;
            List<View> chain = buildAncestorChain(headerTarget, decorView);
            for (int i = chain.size() - 1; i > 0 && trackedTop >= deadSpaceTrigger; i--) {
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
            return mutated ? INVARIANT_MUTATED : INVARIANT_CLEAN;
        }
        return INVARIANT_CLEAN;
    }

    private static int pullUncoloredAncestorsToZero(
            View startNode,
            View decorView,
            int decorTop,
            int statusBarH,
            int minSb,
            int maxSb
    ) {
        int pulled = 0;
        List<View> chain = buildAncestorChain(startNode, decorView);
        for (int i = chain.size() - 1; i > 0; i--) {
            View anc = chain.get(i);
            if (isProtectedPlayerOrNavView(anc) || hasColoredOrGradientBackground(anc, statusBarH)) {
                continue;
            }
            int pTop = anc.getPaddingTop();
            if (pTop >= minSb && pTop <= maxSb && zeroTopPadding(anc)) {
                ensureZeroTopInsetsGuard(anc);
                unclipContainer(anc);
                pulled += pTop;
            }
            int mTop = readTopMargin(anc);
            if (mTop >= minSb && mTop <= maxSb && zeroTopMargin(anc)) {
                ensureZeroTopInsetsGuard(anc);
                unclipContainer(anc);
                pulled += mTop;
            }
            if (anc.getParent() instanceof ViewGroup && !(anc.getParent() instanceof FrameLayout)) {
                ViewGroup parent = (ViewGroup) anc.getParent();
                anc.getLocationOnScreen(tmpLoc);
                int ancTop = tmpLoc[1] - decorTop;
                int tol6dp = YouTubeFullscreenFilter.dpToPx(parent.getResources(), 6);
                for (int s = 0; s < parent.getChildCount(); s++) {
                    View sib = parent.getChildAt(s);
                    if (sib == null || sib == anc || sib.getVisibility() == View.GONE) {
                        continue;
                    }
                    int sibH = sib.getHeight();
                    if (sibH < minSb || sibH > maxSb) {
                        continue;
                    }
                    sib.getLocationOnScreen(tmpLoc);
                    int sibTop = tmpLoc[1] - decorTop;
                    if (sibTop + sibH > ancTop + tol6dp) {
                        continue;
                    }
                    String sibName = getViewEntryNameLower(sib);
                    if ((isPureStatusBarSpacer(sib, statusBarH) || isKnownStatusBarSpacerView(sib, sibName))
                            && collapseSpacer(sib)) {
                        pulled += sibH;
                    }
                }
            }
        }
        return pulled;
    }

    private static List<View> buildAncestorChain(View startNode, View decorView) {
        List<View> chain = new ArrayList<>(16);
        View cur = startNode;
        int hops = 0;
        while (cur != null && cur != decorView && cur.getId() != android.R.id.content && hops < 20) {
            chain.add(cur);
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
            hops++;
        }
        return chain;
    }

    // =========================================================================
    // View Tree Pass: Scrim Clearing, Edge-to-Edge Unclipping & Candidate Collection
    // =========================================================================

    private static boolean clearStatusBarScrimsInTree(
            View view,
            View decorRoot,
            int screenWidth,
            int screenHeight,
            int decorTop,
            int statusBarHeight,
            YouTubeFullscreenFilter.ActivityState state,
            int depth,
            int[] loc,
            List<View> topBarCandidates,
            List<EditText> searchEditTexts
    ) {
        if (view == null || depth > 24 || view.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (isProtectedPlayerOrNavView(view)) {
            return false;
        }

        String resNameLower = getViewEntryNameLower(view);
        if (isPortraitNormalPlayerContainer(view, resNameLower, screenHeight)) {
            return false;
        }

        boolean mutated = false;
        boolean suppressScrims = YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.get();
        boolean transparentTopBar = YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.get();
        int extraTopPx = getExtraTopPaddingPx(view);

        if (view instanceof EditText && view.isShown()) {
            view.getLocationOnScreen(loc);
            int eTop = loc[1] - decorTop;
            if (eTop >= -4 && eTop <= statusBarHeight * 3 + YouTubeFullscreenFilter.dpToPx(view.getResources(), 96)) {
                searchEditTexts.add((EditText) view);
            }
            return false;
        }

        boolean isNonMediaLeaf = !(view instanceof TextView)
                && !(view instanceof ImageView)
                && !(view instanceof Button)
                && !(view instanceof ProgressBar)
                && !(view instanceof SurfaceView)
                && !(view instanceof TextureView);
        if (suppressScrims && isKnownStatusBarSpacerView(view, resNameLower) && isNonMediaLeaf) {
            if (!(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() == 0) {
                silenceStatusBarScrimView(view);
                suppressedTopScrims.add(view);
                if (view.getParent() instanceof ViewGroup && !(view.getParent() instanceof FrameLayout)) {
                    if (collapseSpacer(view)) {
                        return true;
                    }
                }
                return false;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            Class<?> cls = vg.getClass();

            boolean isWatchWhile = isWatchWhileContainer(vg);
            boolean isCoordinator = isSubclassNamed(cls, "CoordinatorLayout");
            boolean isAppBar = YouTubeScrollToolbarHelper.isAppBarLayoutClass(vg);
            boolean isCollapsing = isSubclassNamed(cls, "CollapsingToolbarLayout");
            boolean isDrawer = isSubclassNamed(cls, "DrawerLayout");
            boolean isScrimInsets = isSubclassNamed(cls, "ScrimInsetsFrameLayout");
            boolean isToolbar = isSubclassNamed(cls, "Toolbar");

            boolean isTallHero = (isAppBar || isCollapsing) && isTallHeroHeader(vg, statusBarHeight);

            if (suppressScrims && !isWatchWhile) {
                clearScrimsOnViewGroup(
                        vg, isCoordinator, isAppBar, isCollapsing, isDrawer, isScrimInsets, isTallHero, statusBarHeight);
            }

            int w = vg.getWidth();
            int h = vg.getHeight();
            boolean isScrollable = isEdgeToEdgeScrollContainer(vg);
            Resources res = vg.getResources();

            boolean isTopBarNamed = isAppBar
                    || isToolbar
                    || isSubclassNamed(cls, "ActionBarContainer")
                    || resNameLower.contains("action_bar")
                    || resNameLower.contains("actionbar")
                    || resNameLower.contains("toolbar")
                    || resNameLower.contains("app_bar")
                    || resNameLower.contains("appbar")
                    || resNameLower.contains("top_bar")
                    || resNameLower.contains("topbar");

            if (isAppBar && vg.isShown()) {
                trackedAppBars.add(vg);
            }

            boolean isAppBarCandidate = isAppBar && !isScrollable && vg.isShown()
                    && (!vg.isLaidOut() || (w >= (int) (screenWidth * 0.70f) && h > 0));
            boolean isGenericTopBarCandidate = !isAppBar && isTopBarNamed && !isScrollable && vg.isShown()
                    && w >= (int) (screenWidth * 0.80f)
                    && h > 0 && h <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 180);

            if (isAppBarCandidate || isGenericTopBarCandidate) {
                boolean nearTop = !vg.isLaidOut() || isAppBarCandidate;
                if (!nearTop) {
                    vg.getLocationOnScreen(loc);
                    int vTop = loc[1] - decorTop;
                    nearTop = vTop >= -4 && vTop <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 80);
                }
                if (nearTop) {
                    if (!hasAppBarAncestor(vg, decorRoot)
                            && !hasTrackedTopBarAncestor(vg, topBarCandidates, decorRoot)) {
                        topBarCandidates.add(vg);
                    }
                    ViewGroup collapsingHdr = findVisibleCollapsingHeaderContainer(vg, statusBarHeight);
                    boolean hasPlaylistBackdrop = collapsingHdr != null
                            && hasFullBleedBackdropImageInHeader(collapsingHdr, screenWidth, statusBarHeight);
                    if (!hasPlaylistBackdrop && transparentTopBar && vg.isLaidOut() && h > 0) {
                        clearNeutralSurfaceBackgroundsInSubtree(vg, screenWidth, statusBarHeight, 0);
                        unclipPaddingOnly(vg);
                        if (!isTallHero && !hasColoredOrGradientBackground(vg, statusBarHeight)) {
                            clearTopBarOpaqueBackground(vg, statusBarHeight);
                            clearedTopBarViews.add(vg);
                        }
                    }
                }
            }

            // Stretch REAL colored/gradient ViewGroup backdrops starting at y = statusBarH up to y = 0.
            if (!isWatchWhile && !isAppBar && !isCollapsing && !isToolbar && !isScrollable
                    && maybeStretchDecorativeGradientBackdrop(
                            vg, decorRoot, screenWidth, decorTop, statusBarHeight, loc)) {
                mutated = true;
            }

            // Strip blocking status-bar top insets from full-screen browse containers (including
            // WatchWhile / wrappers during browse tabs; Shorts mode restores fitsSystemWindows & skips this).
            if (!isSystemChromeAboveContent(vg)
                    && !isAppBar && !isCollapsing && !isTallHero
                    && vg.isShown() && vg != decorRoot && vg.getId() != android.R.id.content
                    && w >= (int) (screenWidth * 0.85f) && h >= (int) (screenHeight * 0.45f)) {
                vg.getLocationOnScreen(loc);
                int vTop = loc[1] - decorTop;
                if (vTop >= -12 && vTop <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 18)) {
                    int minSb = getMinStatusBarPx(vg, statusBarHeight);
                    int maxSb = getMaxStatusBarTolerance(vg, statusBarHeight);

                    if (isScrollable) {
                        unclipPaddingOnly(vg);
                        ViewGroup.LayoutParams lp = vg.getLayoutParams();
                        if (lp instanceof ViewGroup.MarginLayoutParams) {
                            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                            if (mlp.topMargin >= minSb && mlp.topMargin <= maxSb) {
                                int shifted = mlp.topMargin;
                                mlp.topMargin = 0;
                                vg.setLayoutParams(mlp);
                                mutated = true;
                                if (setIdempotentTopPadding(vg, shifted + extraTopPx)) {
                                    mutated = true;
                                }
                            }
                        }
                    } else {
                        int pTop = vg.getPaddingTop();
                        int mTop = readTopMargin(vg);
                        int blockingInset = (pTop >= minSb && pTop <= maxSb)
                                ? pTop
                                : ((mTop >= minSb && mTop <= maxSb) ? mTop : 0);

                        if (blockingInset > 0) {
                            View topBarChild = findTopBarDescendant(vg, 0);
                            if (topBarChild != null) {
                                if (clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb)) {
                                    mutated = true;
                                }
                                ensureZeroTopInsetsGuard(vg);
                                unclipPaddingOnly(vg);
                            } else {
                                ViewGroup scrollerChild = findDirectFullHeightScroller(vg, screenHeight, 0);
                                if (scrollerChild != null) {
                                    if (setIdempotentTopPadding(scrollerChild, blockingInset + extraTopPx)) {
                                        mutated = true;
                                    }
                                    unclipPaddingOnly(scrollerChild);
                                    if (clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb)) {
                                        mutated = true;
                                    }
                                    ensureZeroTopInsetsGuard(vg);
                                    unclipPaddingOnly(vg);
                                } else if (isCoordinator
                                        || vg.getId() == YouTubeFullscreenFilter.paneFragmentContainerId) {
                                    if (clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb)) {
                                        mutated = true;
                                    }
                                    ensureZeroTopInsetsGuard(vg);
                                    unclipPaddingOnly(vg);
                                }
                            }
                        }
                    }
                }
            }

            int count = vg.getChildCount();
            if (count == 0) {
                if (suppressScrims && !isWatchWhile) {
                    maybeSilenceTopStatusBarLeafScrim(vg, screenWidth, decorTop, statusBarHeight, loc);
                }
                return mutated;
            }

            if (isSubclassNamed(cls, "RecyclerView")) {
                return mutated;
            }

            for (int i = 0; i < count; i++) {
                if (clearStatusBarScrimsInTree(
                        vg.getChildAt(i),
                        decorRoot,
                        screenWidth,
                        screenHeight,
                        decorTop,
                        statusBarHeight,
                        state,
                        depth + 1,
                        loc,
                        topBarCandidates,
                        searchEditTexts
                )) {
                    mutated = true;
                }
            }
            return mutated;
        }

        if (maybeStretchDecorativeGradientBackdrop(view, decorRoot, screenWidth, decorTop, statusBarHeight, loc)) {
            return true;
        }

        if (suppressScrims) {
            maybeSilenceTopStatusBarLeafScrim(view, screenWidth, decorTop, statusBarHeight, loc);
        }
        return false;
    }

    private static boolean maybeStretchDecorativeGradientBackdrop(
            View view,
            View decorRoot,
            int screenWidth,
            int decorTop,
            int statusBarHeight,
            int[] loc
    ) {
        if (view == null || isProtectedPlayerOrNavView(view) || isWatchWhileContainer(view)
                || view instanceof TextView || view instanceof Button
                || view instanceof EditText || view instanceof ProgressBar
                || view instanceof SurfaceView || view instanceof TextureView) {
            return false;
        }
        if (hasAppBarAncestor(view, decorRoot)) {
            return false;
        }
        int w = view.getWidth();
        int h = view.getHeight();
        if (w < (int) (screenWidth * 0.85f)
                || h < YouTubeFullscreenFilter.dpToPx(view.getResources(), 96)) {
            return false;
        }
        boolean hasVisualBackdrop = hasColoredOrGradientBackground(view, statusBarHeight)
                || (view instanceof ImageView && ((ImageView) view).getDrawable() != null
                && isColoredOrGradientDrawable(((ImageView) view).getDrawable(), view, statusBarHeight));
        if (!hasVisualBackdrop) {
            return false;
        }
        int minSb = getMinStatusBarPx(view, statusBarHeight);
        int maxSb = getMaxStatusBarTolerance(view, statusBarHeight);
        int mTop = readTopMargin(view);
        if (mTop < minSb || mTop > maxSb) {
            return false;
        }
        view.getLocationOnScreen(loc);
        int vTop = loc[1] - decorTop;
        if (vTop < minSb || vTop > maxSb) {
            return false;
        }
        try {
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                boolean hasChildren = (view instanceof ViewGroup) && ((ViewGroup) view).getChildCount() > 0;
                if (!pulledBackdropRecords.containsKey(view)) {
                    pulledBackdropRecords.put(
                            view,
                            new PulledBackdropRecord(
                                    mlp.topMargin,
                                    mlp.height,
                                    view.getPaddingTop(),
                                    mlp.height > 0,
                                    hasChildren
                            )
                    );
                }
                int shifted = mlp.topMargin;
                mlp.topMargin = 0;
                if (mlp.height > 0) {
                    mlp.height += shifted;
                }
                if (hasChildren) {
                    view.setPadding(
                            view.getPaddingLeft(),
                            view.getPaddingTop() + shifted,
                            view.getPaddingRight(),
                            view.getPaddingBottom()
                    );
                }
                view.setLayoutParams(mlp);
                return true;
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "maybeStretchDecorativeGradientBackdrop failed: " + ex.getMessage());
        }
        return false;
    }

    private static boolean hasAppBarAncestor(View view, View decorRoot) {
        ViewParent p = view.getParent();
        int hops = 0;
        while (p instanceof View && p != decorRoot && hops < 6) {
            if (YouTubeScrollToolbarHelper.isAppBarLayoutClass((View) p)) {
                return true;
            }
            p = p.getParent();
            hops++;
        }
        return false;
    }

    private static boolean hasTrackedTopBarAncestor(View view, List<View> tracked, View decorRoot) {
        if (tracked.isEmpty()) {
            return false;
        }
        ViewParent p = view.getParent();
        int hops = 0;
        while (p instanceof View && p != decorRoot && hops < 6) {
            for (int i = 0; i < tracked.size(); i++) {
                if (tracked.get(i) == p) {
                    return true;
                }
            }
            p = p.getParent();
            hops++;
        }
        return false;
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
