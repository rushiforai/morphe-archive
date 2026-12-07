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
import android.os.Handler;
import android.os.Looper;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Standalone runtime hook for YouTube Music's "Transparent status bar" patch.
 *
 * Native Android edge-to-edge architecture:
 * - Strictly attaches ONLY to YouTube Music's main Watch/Browse activity (never hooks Morphe
 *   Settings / GoogleApiActivity, YouTube Music Settings, dialogs, or secondary activities).
 * - Preserves REAL WindowInsets throughout the app so Now Playing, Lyrics, Up Next, Search, and
 *   pinned Playlist/Podcast Toolbars keep their exact native top safe area below the status bar.
 * - OnPreDrawListener is strictly visual-only (scrims & scrolling top-bar backgrounds) and ALWAYS
 *   returns true — never mutating layout or dropping render frames during scroll/transitions.
 * - Transfers blocking status-bar-height paddingTop/topMargin on browse containers (never touching
 *   WatchWhileLayout or player_page) only when layout & scrolling settle, with a per-view circuit
 *   breaker so Home/Explore/Library/Playlists draw seamlessly from y = 0 with zero scroll jitter.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class TransparentStatusBarFilter {

    private static final int MAX_TREE_DEPTH = 24;
    private static final long MIN_SCAN_INTERVAL_MS = 250L;
    private static final long MONITOR_INTERVAL_MS = 650L;
    private static final long INSETS_REAPPLY_COOLDOWN_MS = 1000L;
    private static final int MAX_COLD_START_MONITOR_SCANS = 8;
    private static final int MAX_ENTRY_NAME_CACHE = 512;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final String[] BROWSE_CONTAINER_NAMES = {
            "pane_fragment_container",
            "fragment_container",
            "browse_container",
            "main_container"
    };

    private static volatile boolean idsResolved = false;
    private static int playerPageId = 0;
    private static int pivotBarId = 0;
    private static int[] browseContainerIds = new int[0];

    private static volatile boolean lifecycleRegistered = false;

    private static final Set<View> hookedDecorViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> insetsAppliedDecorViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> hookedSysStatusBgViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> hookedClearedInsetViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> hookedSafePadViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> collapsedSpacers =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> hookedCollapsedSpacers =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Activity> pausedActivities =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static final Map<Window, Long> lastInsetsApplyMs = new WeakHashMap<>();
    private static final Map<View, Integer> lastKnownStatusBarHeight = new WeakHashMap<>();
    private static final Map<View, Long> lastFullScanByDecor = new WeakHashMap<>();
    private static final Map<View, MonitorState> monitorStateByDecor = new WeakHashMap<>();
    private static final Map<View, WeakReference<View>> cachedContentByDecor = new WeakHashMap<>();
    private static final Map<View, WeakReference<View>> cachedSysStatusBgByDecor = new WeakHashMap<>();

    // Enforced O(k) per frame in OnPreDrawListener so YT Music scroll/theme animations cannot re-darken them
    private static final Set<View> suppressedTopScrims =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> clearedScrollingTopBarBgViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> clearedBrowseTopInsetViews =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static final class MonitorState {
        Runnable monitorRunnable;
        Runnable pendingSettledDedupRunnable;
        WeakReference<ViewGroup> browseContainerRef = new WeakReference<>(null);
        WeakReference<View> topVisibleChildRef = new WeakReference<>(null);
        WeakReference<View> topNestedVisibleChildRef = new WeakReference<>(null);
        WeakReference<View> cachedTopBarRef = new WeakReference<>(null);
        WeakReference<View> lastFocusedViewRef = new WeakReference<>(null);
        int lastChildCount = -1;
        int lastTopVis = -1;
        int lastNestedCount = -1;
        int lastNestedVis = -1;
        boolean lastScanHadTopBar = false;
        int coldStartMonitorScans = 0;
        final Set<View> watchedChildren = Collections.newSetFromMap(new WeakHashMap<>());
        Runnable[] pendingTransitionSyncs;
    }

    // Orientation-aware safe top padding tracker: remembers exact px added to paddingTop (+ lp.height if fixed)
    private static final Map<View, Integer> appliedSafePadPx = new WeakHashMap<>();
    private static final Map<View, Boolean> appliedSafePadAdjustedHeight = new WeakHashMap<>();
    // Reversible reclaim map when a padded Toolbar temporarily empties (e.g. switching Home -> Search -> Home)
    private static final Map<View, Integer> reclaimedSafePadPx = new WeakHashMap<>();
    private static final Map<View, Boolean> reclaimedSafePadAdjustedHeight = new WeakHashMap<>();

    // Reflection & resource name caches for zero per-frame allocation overhead
    private static final Map<Class<?>, Map<String, Boolean>> classHierarchyCache = new WeakHashMap<>();
    private static final Map<Class<?>, ScrimMethodCache> scrimMethodCache = new WeakHashMap<>();
    private static final Map<Class<?>, Field[]> declaredDrawableFieldsCache = new WeakHashMap<>();
    private static final Map<Integer, String> entryNameByIdCache = new HashMap<>(128);
    private static final Field[] NO_FIELDS = new Field[0];
    private static final ScrimMethodCache NO_SCRIM_METHODS =
            new ScrimMethodCache(null, null, null, null, null, null, null, null, null, null);

    private static final int[] tmpLoc = new int[2];
    private static final int[] tmpLoc2 = new int[2];
    // UI-thread pass state
    private static boolean passLayoutMutated = false;
    @Nullable
    private static View currentPassTopBar = null;

    private TransparentStatusBarFilter() {}

    /**
     * Entry point injected by TransparentStatusBarPatch when YouTube Music builds its UI.
     */
    public static void onAttach(@Nullable View anchorView) {
        if (anchorView == null) return;
        try {
            ensureIdsResolved(anchorView.getContext());
            Activity activity = resolveActivity(anchorView.getContext());
            if (activity == null || isSkippedActivity(activity)) return;
            registerActivityLifecycle(activity);
            attachToActivity(activity);
        } catch (Throwable ignored) {}
    }

    private static void ensureIdsResolved(@Nullable Context context) {
        if (idsResolved || context == null) return;
        try {
            Resources res = context.getResources();
            String pkg = context.getPackageName();
            if (res != null && pkg != null) {
                playerPageId = res.getIdentifier("player_page", "id", pkg);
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
            }
        } catch (Throwable ignored) {}
    }

    private static void registerActivityLifecycle(Activity activity) {
        if (lifecycleRegistered) return;
        try {
            Application app = activity.getApplication();
            if (app == null) return;
            lifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(@NonNull Activity act, @Nullable Bundle savedInstanceState) {
                    try {
                        pausedActivities.remove(act);
                        if (isSkippedActivity(act)) return;
                        attachToActivity(act);
                    } catch (Throwable ignored) {}
                }

                @Override
                public void onActivityStarted(@NonNull Activity act) {
                    try {
                        pausedActivities.remove(act);
                        if (isSkippedActivity(act)) return;
                        attachToActivity(act);
                        Window w = act.getWindow();
                        View decor = (w != null) ? w.getDecorView() : null;
                        if (w != null && decor != null && !isSkippedWindow(w)) {
                            applyWindowEdgeToEdge(w, decor, true);
                            startForegroundMonitor(act, w, decor);
                        }
                    } catch (Throwable ignored) {}
                }

                @Override
                public void onActivityResumed(@NonNull Activity act) {
                    try {
                        pausedActivities.remove(act);
                        if (isSkippedActivity(act)) return;
                        attachToActivity(act);
                        Window w = act.getWindow();
                        View decor = (w != null) ? w.getDecorView() : null;
                        if (w != null && decor != null && !isSkippedWindow(w)) {
                            applyWindowEdgeToEdge(w, decor, true);
                            startForegroundMonitor(act, w, decor);
                            scheduleTransitionSync(act, w, decor, false);
                        }
                    } catch (Throwable ignored) {}
                }

                @Override
                public void onActivityPaused(@NonNull Activity act) {
                    pausedActivities.add(act);
                    stopForegroundMonitorForActivity(act);
                }

                @Override
                public void onActivityStopped(@NonNull Activity act) {
                    pausedActivities.add(act);
                    stopForegroundMonitorForActivity(act);
                }

                @Override public void onActivitySaveInstanceState(@NonNull Activity act, @NonNull Bundle outState) {}

                @Override
                public void onActivityDestroyed(@NonNull Activity act) {
                    pausedActivities.remove(act);
                    stopForegroundMonitorForActivity(act);
                }
            });
        } catch (Throwable ignored) {}
    }

    private static boolean isSkippedWindow(@Nullable Window window) {
        return window == null || window.isFloating();
    }

    private static boolean isSettingsLikeActivity(@Nullable Activity activity) {
        if (activity == null) return false;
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

    private static boolean isSkippedActivity(@Nullable Activity activity) {
        return activity == null || isSettingsLikeActivity(activity);
    }

    private static MonitorState getMonitorState(View decorView) {
        MonitorState state = monitorStateByDecor.get(decorView);
        if (state == null) {
            state = new MonitorState();
            monitorStateByDecor.put(decorView, state);
        }
        return state;
    }

    private static void attachToActivity(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (isSkippedActivity(activity)) return;
        Window window = activity.getWindow();
        if (isSkippedWindow(window)) return;
        final View decorView = window.getDecorView();
        if (decorView == null) return;

        ensureIdsResolved(activity);
        applyWindowEdgeToEdge(window, decorView, true);
        suppressDecorStatusBarOverlays(window, decorView, true);

        if (!hookedDecorViews.add(decorView)) {
            startForegroundMonitor(activity, window, decorView);
            return;
        }

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final WeakReference<Window> winRef = new WeakReference<>(window);

        // React ONLY to actual window size changes (rotation / split-screen), NEVER during scroll or animations
        decorView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or_, ob) -> {
            if ((r - l) == (or_ - ol) && (b - t) == (ob - ot)) return;
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || pausedActivities.contains(act)) return;
            try {
                applyWindowEdgeToEdge(win, decorView, true);
                syncTransparentStatusBar(act, win, decorView, true);
            } catch (Throwable ignored) {}
        });

        decorView.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
            if (!hasFocus) return;
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || pausedActivities.contains(act)) return;
            try {
                applyWindowEdgeToEdge(win, decorView, true);
                decorView.post(() -> {
                    Activity a = actRef.get();
                    Window w = winRef.get();
                    if (a == null || w == null || pausedActivities.contains(a)) return;
                    try {
                        syncTransparentStatusBar(a, w, decorView, true);
                    } catch (Throwable ignored) {}
                });
            } catch (Throwable ignored) {}
        });

        // Detect Search bar focus gain/loss immediately with zero overhead during scrolling or animations
        decorView.getViewTreeObserver().addOnGlobalFocusChangeListener((oldFocus, newFocus) -> {
            if (!(newFocus instanceof EditText) && !(oldFocus instanceof EditText)) return;
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || pausedActivities.contains(act)) return;
            try {
                scheduleTransitionSync(act, win, decorView, false);
            } catch (Throwable ignored) {}
        });

        // Strictly visual-only O(k) per-frame scrim guard: ZERO allocations, ZERO layout mutations,
        // ZERO tree walks, ZERO scan posting, and ALWAYS returns true (zero frame drops).
        decorView.getViewTreeObserver().addOnPreDrawListener(() -> {
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || pausedActivities.contains(act)) return true;
            try {
                enforceVisualScrimsPerFrame(win);
            } catch (Throwable ignored) {}
            return true;
        });

        startForegroundMonitor(activity, window, decorView);
        scheduleTransitionSync(activity, window, decorView, true);
    }

    private static void scheduleTransitionSync(
            Activity activity, Window window, final View decorView, boolean isColdStart
    ) {
        final MonitorState state = getMonitorState(decorView);
        cancelPendingTransitionSyncs(state);

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final WeakReference<Window> winRef = new WeakReference<>(window);
        final long[] delays = isColdStart
                ? new long[]{0L, 150L, 450L, 1000L, 2000L}
                : new long[]{0L, 220L, 650L};
        Runnable[] tasks = new Runnable[delays.length];
        for (int i = 0; i < delays.length; i++) {
            final boolean forceWinInsets = (i == 0 || (isColdStart && i == 2));
            Runnable r = () -> {
                Activity act = actRef.get();
                Window win = winRef.get();
                if (act == null || win == null || act.isFinishing() || act.isDestroyed()
                        || pausedActivities.contains(act)) {
                    return;
                }
                try {
                    applyWindowEdgeToEdge(win, decorView, forceWinInsets);
                    syncTransparentStatusBar(act, win, decorView, true);
                } catch (Throwable ignored) {}
            };
            tasks[i] = r;
            if (delays[i] == 0L) {
                decorView.post(r);
            } else {
                MAIN_HANDLER.postDelayed(r, delays[i]);
            }
        }
        state.pendingTransitionSyncs = tasks;
    }

    private static void cancelPendingTransitionSyncs(@Nullable MonitorState state) {
        if (state == null || state.pendingTransitionSyncs == null) return;
        Runnable[] tasks = state.pendingTransitionSyncs;
        state.pendingTransitionSyncs = null;
        for (Runnable r : tasks) {
            if (r != null) {
                MAIN_HANDLER.removeCallbacks(r);
            }
        }
    }

    /**
     * Ultra-lightweight O(1) foreground monitor (modeled on YouTubeTransparentStatusBarHelper):
     * paused whenever the activity is backgrounded, performs ZERO view-tree traversal during
     * scrolling or idle playback, and only triggers a sync when window flags, system overlays,
     * cleared top insets, or the active browse screen/AppBar actually change.
     */
    private static void startForegroundMonitor(Activity activity, Window window, final View decorView) {
        final MonitorState state = getMonitorState(decorView);
        if (state.monitorRunnable != null) return;

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final WeakReference<Window> winRef = new WeakReference<>(window);
        final WeakReference<View> decorRef = new WeakReference<>(decorView);

        state.monitorRunnable = new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                Window win = winRef.get();
                View decor = decorRef.get();
                if (act == null || win == null || decor == null
                        || act.isFinishing() || act.isDestroyed() || pausedActivities.contains(act)) {
                    state.monitorRunnable = null;
                    return;
                }
                try {
                    if (decor.isAttachedToWindow()) {
                        boolean dirty = false;
                        boolean contentPushedDown = false;

                        if (win.getStatusBarColor() != Color.TRANSPARENT) {
                            dirty = true;
                        }

                        View sysBg = getCachedSysStatusBgView(decor);
                        if (sysBg != null && (sysBg.getVisibility() == View.VISIBLE || sysBg.getAlpha() > 0f)) {
                            dirty = true;
                        }

                        View contentView = getCachedContentView(decor);
                        if (contentView != null) {
                            decor.getLocationOnScreen(tmpLoc);
                            contentView.getLocationOnScreen(tmpLoc2);
                            if (tmpLoc2[1] - tmpLoc[1] > 2 || contentView.getPaddingTop() > 2) {
                                contentPushedDown = true;
                                dirty = true;
                            }
                        }

                        if (!dirty && !clearedBrowseTopInsetViews.isEmpty()) {
                            for (View v : clearedBrowseTopInsetViews) {
                                if (v == null || !v.isAttachedToWindow() || !v.isShown()) continue;
                                if (v.getPaddingTop() > 2) {
                                    dirty = true;
                                    break;
                                }
                                if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                                        && mlp.topMargin > 2) {
                                    dirty = true;
                                    break;
                                }
                            }
                        }

                        ViewGroup container = state.browseContainerRef.get();
                        if (container != null && container.isAttachedToWindow()) {
                            int cnt = container.getChildCount();
                            View topChild = findTopVisibleChild(container);
                            int topVis = (topChild != null) ? topChild.getVisibility() : -1;
                            int nestedCnt = -1;
                            View nestedTop = null;
                            int nestedVis = -1;
                            if (topChild instanceof ViewGroup topVg) {
                                nestedCnt = topVg.getChildCount();
                                nestedTop = findTopVisibleChild(topVg);
                                nestedVis = (nestedTop != null) ? nestedTop.getVisibility() : -1;
                            }
                            if (cnt != state.lastChildCount
                                    || topChild != state.topVisibleChildRef.get()
                                    || topVis != state.lastTopVis
                                    || nestedCnt != state.lastNestedCount
                                    || nestedTop != state.topNestedVisibleChildRef.get()
                                    || nestedVis != state.lastNestedVis) {
                                state.lastChildCount = cnt;
                                state.topVisibleChildRef = new WeakReference<>(topChild);
                                state.lastTopVis = topVis;
                                state.lastNestedCount = nestedCnt;
                                state.topNestedVisibleChildRef = new WeakReference<>(nestedTop);
                                state.lastNestedVis = nestedVis;
                                dirty = true;
                            }
                        } else if (state.coldStartMonitorScans < MAX_COLD_START_MONITOR_SCANS) {
                            state.coldStartMonitorScans++;
                            dirty = true;
                        }

                        if (!dirty && state.lastScanHadTopBar) {
                            View topBar = state.cachedTopBarRef.get();
                            if (topBar == null || !topBar.isAttachedToWindow() || !topBar.isShown()) {
                                dirty = true;
                            }
                        }

                        if (!dirty && !collapsedSpacers.isEmpty()) {
                            for (View sp : collapsedSpacers) {
                                if (sp != null && sp.isAttachedToWindow() && sp.getVisibility() == View.VISIBLE) {
                                    dirty = true;
                                    break;
                                }
                            }
                        }

                        View focused = decor.findFocus();
                        if (focused != state.lastFocusedViewRef.get()) {
                            state.lastFocusedViewRef = new WeakReference<>(focused);
                            if (focused instanceof EditText) {
                                dirty = true;
                            }
                        }
                        if (!dirty && focused instanceof EditText et && et.isShown() && et.isLaidOut()) {
                            int sbH = resolveLiveStatusBarHeight(decor);
                            if (sbH > 0 && isSearchInputBar(et)) {
                                decor.getLocationOnScreen(tmpLoc);
                                et.getLocationOnScreen(tmpLoc2);
                                int etTop = tmpLoc2[1] - tmpLoc[1];
                                if (etTop >= sbH + Math.round(dpToPx(20f))) {
                                    dirty = true;
                                }
                            }
                        }

                        if (!dirty && (!appliedSafePadPx.isEmpty() || !reclaimedSafePadPx.isEmpty())) {
                            int sbH = resolveLiveStatusBarHeight(decor);
                            if (sbH > 0) {
                                for (Map.Entry<View, Integer> entry : appliedSafePadPx.entrySet()) {
                                    View v = entry.getKey();
                                    Integer applied = entry.getValue();
                                    if (v == null || applied == null || applied <= 0
                                            || !v.isAttachedToWindow() || v.getVisibility() != View.VISIBLE) {
                                        continue;
                                    }
                                    int curPadTop = v.getPaddingTop();
                                    if (curPadTop >= Math.round(sbH * 1.65f) && curPadTop >= applied + sbH / 2) {
                                        dirty = true;
                                        break;
                                    }
                                    if (v instanceof ViewGroup vg && vg.isLaidOut() && vg.getHeight() > 0
                                            && !hasVisibleContentChild(vg, 0)) {
                                        dirty = true;
                                        break;
                                    }
                                }
                                if (!dirty) {
                                    for (View v : reclaimedSafePadPx.keySet()) {
                                        if (v instanceof ViewGroup vg && v.isAttachedToWindow()
                                                && v.getVisibility() == View.VISIBLE
                                                && hasVisibleContentChild(vg, 0)) {
                                            dirty = true;
                                            break;
                                        }
                                    }
                                }
                            }
                        }

                        if (dirty) {
                            applyWindowEdgeToEdge(win, decor, contentPushedDown);
                            syncTransparentStatusBar(act, win, decor, true);
                        }
                    }
                } catch (Throwable ignored) {}

                if (state.monitorRunnable == this && !pausedActivities.contains(act)) {
                    MAIN_HANDLER.postDelayed(this, MONITOR_INTERVAL_MS);
                }
            }
        };
        MAIN_HANDLER.postDelayed(state.monitorRunnable, MONITOR_INTERVAL_MS);
    }

    private static void stopForegroundMonitorForActivity(@Nullable Activity activity) {
        if (activity == null) return;
        try {
            Window w = activity.getWindow();
            View decor = (w != null) ? w.peekDecorView() : null;
            if (decor == null) return;
            MonitorState state = monitorStateByDecor.get(decor);
            if (state == null) return;
            if (state.monitorRunnable != null) {
                MAIN_HANDLER.removeCallbacks(state.monitorRunnable);
                state.monitorRunnable = null;
            }
            if (state.pendingSettledDedupRunnable != null) {
                decor.removeCallbacks(state.pendingSettledDedupRunnable);
                state.pendingSettledDedupRunnable = null;
            }
            cancelPendingTransitionSyncs(state);
        } catch (Throwable ignored) {}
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

    private static void watchBrowseContainer(
            Activity activity,
            Window window,
            final View decorView,
            @Nullable View playerPage,
            @Nullable View pivotBar
    ) {
        MonitorState state = getMonitorState(decorView);
        ViewGroup container = state.browseContainerRef.get();
        if (container == null || !container.isAttachedToWindow()) {
            container = findBrowseContainer(decorView, playerPage, pivotBar);
            if (container == null) return;
            state.browseContainerRef = new WeakReference<>(container);
        }

        int cnt = container.getChildCount();
        View topChild = findTopVisibleChild(container);
        state.lastChildCount = cnt;
        state.topVisibleChildRef = new WeakReference<>(topChild);
        state.lastTopVis = (topChild != null) ? topChild.getVisibility() : -1;
        if (topChild instanceof ViewGroup topVg) {
            View nestedTop = findTopVisibleChild(topVg);
            state.lastNestedCount = topVg.getChildCount();
            state.topNestedVisibleChildRef = new WeakReference<>(nestedTop);
            state.lastNestedVis = (nestedTop != null) ? nestedTop.getVisibility() : -1;
        } else {
            state.lastNestedCount = -1;
            state.topNestedVisibleChildRef = new WeakReference<>(null);
            state.lastNestedVis = -1;
        }

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final WeakReference<Window> winRef = new WeakReference<>(window);
        for (int i = 0; i < cnt; i++) {
            View child = container.getChildAt(i);
            if (child == null || !state.watchedChildren.add(child)) continue;
            child.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    Activity act = actRef.get();
                    Window win = winRef.get();
                    if (act != null && win != null && !pausedActivities.contains(act)) {
                        scheduleTransitionSync(act, win, decorView, false);
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    state.watchedChildren.remove(v);
                    Activity act = actRef.get();
                    Window win = winRef.get();
                    if (act != null && win != null && !pausedActivities.contains(act)) {
                        scheduleTransitionSync(act, win, decorView, false);
                    }
                }
            });
        }
    }

    @Nullable
    private static ViewGroup findBrowseContainer(
            View decorView, @Nullable View playerPage, @Nullable View pivotBar
    ) {
        for (int id : browseContainerIds) {
            View found = decorView.findViewById(id);
            if (found instanceof ViewGroup vg) {
                return vg;
            }
        }
        // Fallback: find the primary browse child of WatchWhileLayout (sibling of player_page & pivot_bar)
        ViewGroup wwl = findWatchWhileLayout(decorView, playerPage, pivotBar);
        if (wwl != null) {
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
            if (best != null) return best;
        }
        return null;
    }

    @Nullable
    private static ViewGroup findWatchWhileLayout(
            View decorView, @Nullable View playerPage, @Nullable View pivotBar
    ) {
        View anchor = (playerPage != null) ? playerPage : pivotBar;
        if (anchor != null) {
            ViewParent p = anchor.getParent();
            int hops = 0;
            while (p instanceof ViewGroup vg && hops < 6) {
                if (isSubclassOf(vg.getClass(), "WatchWhileLayout")) return vg;
                p = vg.getParent();
                hops++;
            }
        }
        return null;
    }

    private static void applyWindowEdgeToEdge(Window window, View decorView, boolean forceInsets) {
        try {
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
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        int fitTypes = wlp.getFitInsetsTypes();
                        int nextFitTypes = fitTypes & ~WindowInsets.Type.statusBars();
                        if (nextFitTypes != fitTypes) {
                            wlp.setFitInsetsTypes(nextFitTypes);
                            attrsChanged = true;
                        }
                    }
                    if (attrsChanged) {
                        window.setAttributes(wlp);
                    }
                }
            }

            if (window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && window.isStatusBarContrastEnforced()) {
                window.setStatusBarContrastEnforced(false);
            }

            int flags = decorView.getSystemUiVisibility();
            int want = flags
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;

            boolean attached = decorView.isAttachedToWindow();
            boolean firstAttachedApply = attached && !insetsAppliedDecorViews.contains(decorView);
            boolean contentPushedDown = false;
            if (attached) {
                View contentView = getCachedContentView(decorView);
                if (contentView != null) {
                    decorView.getLocationOnScreen(tmpLoc);
                    contentView.getLocationOnScreen(tmpLoc2);
                    if (tmpLoc2[1] - tmpLoc[1] > 2) {
                        contentPushedDown = true;
                    }
                }
                if (!contentPushedDown && decorView instanceof ViewGroup dvg && dvg.getChildCount() > 0) {
                    View first = dvg.getChildAt(0);
                    if (first != null && first.getId() != android.R.id.statusBarBackground
                            && first.getId() != android.R.id.navigationBarBackground) {
                        if (first.getTop() > 2 || first.getPaddingTop() > 2) {
                            contentPushedDown = true;
                        } else if (first.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                                && mlp.topMargin > 2) {
                            contentPushedDown = true;
                        }
                    }
                }
            }

            // Assert edge-to-edge mode on startup/resume/focus/resize/transitions or whenever content
            // is pushed down, without triggering redundant One UI WindowInsets re-dispatches when already clean.
            if (forceInsets || !attached || firstAttachedApply || contentPushedDown || want != flags) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    window.setDecorFitsSystemWindows(false);
                }
                if (want != flags) {
                    decorView.setSystemUiVisibility(want);
                }
            }

            if (!attached) return;

            boolean needsInsetsApply = firstAttachedApply || (want != flags) || (forceInsets && contentPushedDown);
            if (needsInsetsApply) {
                long now = SystemClock.uptimeMillis();
                Long lastMs = lastInsetsApplyMs.get(window);
                if (firstAttachedApply || lastMs == null || (now - lastMs) >= INSETS_REAPPLY_COOLDOWN_MS) {
                    insetsAppliedDecorViews.add(decorView);
                    lastInsetsApplyMs.put(window, now);
                    decorView.requestApplyInsets();
                }
            }
        } catch (Throwable ignored) {}
    }

    private static boolean syncTransparentStatusBar(
            Activity activity, Window window, View decorView, boolean forceScan
    ) {
        if (activity.isFinishing() || activity.isDestroyed() || !decorView.isAttachedToWindow()) {
            return false;
        }

        long now = SystemClock.uptimeMillis();
        Long lastScan = lastFullScanByDecor.get(decorView);
        if (!forceScan && lastScan != null && (now - lastScan) < MIN_SCAN_INTERVAL_MS) {
            enforceVisualScrimsPerFrame(window);
            return false;
        }
        lastFullScanByDecor.put(decorView, now);

        passLayoutMutated = false;
        currentPassTopBar = null;
        try {
            applyWindowEdgeToEdge(window, decorView, false);
            suppressDecorStatusBarOverlays(window, decorView, true);
            enforceVisualScrimsPerFrame(window);
            if (enforceClearedTopInsetsSettled()) {
                passLayoutMutated = true;
            }

            int screenW = decorView.getWidth() > 0
                    ? decorView.getWidth()
                    : Resources.getSystem().getDisplayMetrics().widthPixels;
            int screenH = decorView.getHeight() > 0
                    ? decorView.getHeight()
                    : Resources.getSystem().getDisplayMetrics().heightPixels;
            if (screenW <= 0 || screenH <= 0) return passLayoutMutated;

            int statusBarH = resolveLiveStatusBarHeight(decorView);
            if (statusBarH <= 0) return passLayoutMutated;

            Integer prevSbH = lastKnownStatusBarHeight.put(decorView, statusBarH);
            if (prevSbH != null && prevSbH != statusBarH) {
                reconcileAppliedSafePaddingOnRotation(statusBarH);
            }

            decorView.getLocationOnScreen(tmpLoc);
            int decorTop = tmpLoc[1];

            View playerPage = (playerPageId != 0) ? decorView.findViewById(playerPageId) : null;
            View pivotBar = (pivotBarId != 0) ? decorView.findViewById(pivotBarId) : null;
            boolean settingsLike = isSettingsLikeActivity(activity);

            // 0. Reconcile any double-padded or temporarily empty shared Toolbars BEFORE clearing/transferring insets
            reconcileEmptyOrDoublePaddedViews(statusBarH);

            // 1. Clear system top-inset padding/margin ONLY on mContentRoot -> android.R.id.content -> DecorView
            int sysClearedPx = clearSystemContentFrameTopInsets(decorView, statusBarH);

            // 2. Walk the browse UI tree (skipping player_page & pivot_bar)
            processBrowseTreeRecursive(
                    decorView, decorView, playerPage, pivotBar,
                    screenW, screenH, decorTop, statusBarH,
                    settingsLike, false, false, sysClearedPx, 0
            );

            // 3. Deduplicate Search bar & top Toolbar stacked status-bar insets once coordinates are settled
            MonitorState state = getMonitorState(decorView);
            state.cachedTopBarRef = new WeakReference<>(currentPassTopBar);
            state.lastScanHadTopBar = (currentPassTopBar != null);
            if (!settingsLike) {
                if (!passLayoutMutated) {
                    deduplicateSearchBarTopInset(decorView, playerPage, screenW, decorTop, statusBarH);
                    deduplicateTopToolbarInset(currentPassTopBar, decorView, decorTop, statusBarH);
                } else {
                    scheduleOneShotSettledDedup(activity, decorView, state);
                }
            }

            // 4. Keep O(1) foreground monitor synced to the active browse container & top bar
            watchBrowseContainer(activity, window, decorView, playerPage, pivotBar);

            return passLayoutMutated;
        } finally {
            currentPassTopBar = null;
        }
    }

    private static void scheduleOneShotSettledDedup(
            Activity activity, final View decorView, final MonitorState state
    ) {
        if (state.pendingSettledDedupRunnable != null) {
            decorView.removeCallbacks(state.pendingSettledDedupRunnable);
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        Runnable r = () -> {
            state.pendingSettledDedupRunnable = null;
            Activity act = actRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()
                    || pausedActivities.contains(act) || !decorView.isAttachedToWindow()) {
                return;
            }
            try {
                int sbH = resolveLiveStatusBarHeight(decorView);
                int screenW = decorView.getWidth() > 0
                        ? decorView.getWidth()
                        : Resources.getSystem().getDisplayMetrics().widthPixels;
                if (sbH <= 0 || screenW <= 0) return;
                decorView.getLocationOnScreen(tmpLoc);
                int dTop = tmpLoc[1];
                View pPage = (playerPageId != 0) ? decorView.findViewById(playerPageId) : null;
                reconcileEmptyOrDoublePaddedViews(sbH);
                deduplicateSearchBarTopInset(decorView, pPage, screenW, dTop, sbH);
                deduplicateTopToolbarInset(state.cachedTopBarRef.get(), decorView, dTop, sbH);
            } catch (Throwable ignored) {}
        };
        state.pendingSettledDedupRunnable = r;
        decorView.post(r);
    }

    @Nullable
    private static View getCachedContentView(View decorView) {
        WeakReference<View> ref = cachedContentByDecor.get(decorView);
        View cached = (ref != null) ? ref.get() : null;
        if (cached != null && cached.isAttachedToWindow()) return cached;
        View found = decorView.findViewById(android.R.id.content);
        if (found != null) {
            cachedContentByDecor.put(decorView, new WeakReference<>(found));
        }
        return found;
    }

    @Nullable
    private static View getCachedSysStatusBgView(View decorView) {
        WeakReference<View> ref = cachedSysStatusBgByDecor.get(decorView);
        View cached = (ref != null) ? ref.get() : null;
        if (cached != null && cached.isAttachedToWindow()) return cached;
        View found = decorView.findViewById(android.R.id.statusBarBackground);
        if (found != null) {
            cachedSysStatusBgByDecor.put(decorView, new WeakReference<>(found));
        }
        return found;
    }

    private static void reconcileAppliedSafePaddingOnRotation(int newStatusBarH) {
        if (!appliedSafePadPx.isEmpty()) {
            for (Map.Entry<View, Integer> entry : appliedSafePadPx.entrySet()) {
                View v = entry.getKey();
                Integer prev = entry.getValue();
                if (v == null || prev == null || prev <= 0 || prev == newStatusBarH) continue;
                int delta = newStatusBarH - prev;
                if (Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(v))) {
                    ViewGroup.LayoutParams lp = v.getLayoutParams();
                    if (lp != null && lp.height > 0) {
                        lp.height = Math.max(1, lp.height + delta);
                        v.setLayoutParams(lp);
                    }
                }
                v.setPadding(
                        v.getPaddingLeft(),
                        Math.max(0, v.getPaddingTop() + delta),
                        v.getPaddingRight(),
                        v.getPaddingBottom()
                );
                entry.setValue(newStatusBarH);
            }
        }
        if (!reclaimedSafePadPx.isEmpty()) {
            for (Map.Entry<View, Integer> entry : reclaimedSafePadPx.entrySet()) {
                Integer prev = entry.getValue();
                if (prev != null && prev > 0) {
                    entry.setValue(newStatusBarH);
                }
            }
        }
    }

    /**
     * Prevents dead vertical space caused by either:
     * (1) A shared Toolbar we padded becoming completely empty (0 visible content children) when switching tabs/Search, or
     * (2) YouTube Music's own OnApplyWindowInsetsListener stacking a second statusBarH paddingTop on top of ours.
     * Also symmetrically restores padding if a temporarily emptied Toolbar regains visible content children.
     */
    private static void reconcileEmptyOrDoublePaddedViews(int statusBarH) {
        if (!appliedSafePadPx.isEmpty()) {
            Iterator<Map.Entry<View, Integer>> it = appliedSafePadPx.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, Integer> entry = it.next();
                View v = entry.getKey();
                Integer appliedObj = entry.getValue();
                if (v == null || appliedObj == null || appliedObj <= 0) continue;
                int applied = appliedObj;
                if (!v.isAttachedToWindow() || v.getVisibility() != View.VISIBLE) continue;

                // Case 1: YT Music's own inset listener stacked another statusBarH on top of our paddingTop
                int curPadTop = v.getPaddingTop();
                if (curPadTop >= Math.round(statusBarH * 1.65f) && curPadTop >= applied + statusBarH / 2) {
                    revertAppliedSafePaddingOnView(v, applied, Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(v)));
                    it.remove();
                    appliedSafePadAdjustedHeight.remove(v);
                    continue;
                }

                // Case 2: Shared Toolbar/ViewGroup is VISIBLE & laid out but has zero visible content children
                if (v instanceof ViewGroup vg && vg.isLaidOut() && vg.getHeight() > 0
                        && !hasVisibleContentChild(vg, 0)) {
                    boolean adjH = Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(v));
                    revertAppliedSafePaddingOnView(v, applied, adjH);
                    it.remove();
                    appliedSafePadAdjustedHeight.remove(v);
                    reclaimedSafePadPx.put(v, applied);
                    reclaimedSafePadAdjustedHeight.put(v, adjH);
                }
            }
        }

        if (!reclaimedSafePadPx.isEmpty()) {
            Iterator<Map.Entry<View, Integer>> it = reclaimedSafePadPx.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, Integer> entry = it.next();
                View v = entry.getKey();
                Integer savedObj = entry.getValue();
                if (v == null || savedObj == null || savedObj <= 0) {
                    it.remove();
                    continue;
                }
                if (!v.isAttachedToWindow() || v.getVisibility() != View.VISIBLE) continue;
                if (v instanceof ViewGroup vg && hasVisibleContentChild(vg, 0)) {
                    boolean adjH = Boolean.TRUE.equals(reclaimedSafePadAdjustedHeight.get(v));
                    it.remove();
                    reclaimedSafePadAdjustedHeight.remove(v);
                    if (v.getPaddingTop() < statusBarH / 2 && !appliedSafePadPx.containsKey(v)) {
                        int restorePx = Math.min(savedObj, statusBarH);
                        boolean didAdjH = false;
                        if (adjH) {
                            ViewGroup.LayoutParams lp = v.getLayoutParams();
                            if (lp != null && lp.height > 0) {
                                lp.height += restorePx;
                                v.setLayoutParams(lp);
                                didAdjH = true;
                            }
                        }
                        v.setPadding(
                                v.getPaddingLeft(),
                                v.getPaddingTop() + restorePx,
                                v.getPaddingRight(),
                                v.getPaddingBottom()
                        );
                        vg.setClipToPadding(false);
                        appliedSafePadPx.put(v, restorePx);
                        appliedSafePadAdjustedHeight.put(v, didAdjH);
                        passLayoutMutated = true;
                    }
                }
            }
        }
    }

    private static void revertAppliedSafePaddingOnView(View v, int applied, boolean adjustedHeight) {
        if (adjustedHeight) {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp != null && lp.height > applied) {
                lp.height = Math.max(1, lp.height - applied);
                v.setLayoutParams(lp);
            }
        }
        v.setPadding(
                v.getPaddingLeft(),
                Math.max(0, v.getPaddingTop() - applied),
                v.getPaddingRight(),
                v.getPaddingBottom()
        );
        passLayoutMutated = true;
    }

    private static void suppressDecorStatusBarOverlays(
            final Window window, final View decorView, boolean scanChildren
    ) {
        View sysStatusBg = getCachedSysStatusBgView(decorView);
        if (sysStatusBg != null) {
            suppressScrimView(sysStatusBg, true);
            if (hookedSysStatusBgViews.add(sysStatusBg)) {
                final WeakReference<Window> winRef = new WeakReference<>(window);
                final WeakReference<View> decorRef = new WeakReference<>(decorView);
                sysStatusBg.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or_, ob) -> {
                    try {
                        suppressScrimView(v, true);
                        Window w = winRef.get();
                        View d = decorRef.get();
                        if (w != null && d != null) {
                            applyWindowEdgeToEdge(w, d, false);
                        }
                    } catch (Throwable ignored) {}
                });
            }
        }
        if (!scanChildren || !(decorView instanceof ViewGroup dvg)) return;
        int statusBarH = resolveLiveStatusBarHeight(decorView);
        int maxGuardH = statusBarH + Math.round(dpToPx(28f));
        View contentView = getCachedContentView(decorView);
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

    private static void enforceVisualScrimsPerFrame(@Nullable Window window) {
        if (window != null && window.getStatusBarColor() != Color.TRANSPARENT) {
            window.setStatusBarColor(Color.TRANSPARENT);
        }
        if (!suppressedTopScrims.isEmpty()) {
            for (View v : suppressedTopScrims) {
                if (v == null || !v.isAttachedToWindow()) continue;
                if (v.getAlpha() != 0f) {
                    v.setAlpha(0f);
                }
                if (v.getScaleY() != 0f) {
                    v.setScaleY(0f);
                }
                Drawable bg = v.getBackground();
                if (bg != null) {
                    if (bg instanceof ColorDrawable cd) {
                        if (cd.getColor() != Color.TRANSPARENT) {
                            cd.setColor(Color.TRANSPARENT);
                        }
                    } else {
                        v.setBackground(null);
                    }
                }
                if (v.getId() == android.R.id.statusBarBackground && v.getVisibility() != View.INVISIBLE) {
                    v.setVisibility(View.INVISIBLE);
                }
            }
        }
        if (!clearedScrollingTopBarBgViews.isEmpty()) {
            for (View v : clearedScrollingTopBarBgViews) {
                if (v == null || !v.isAttachedToWindow()) continue;
                Drawable bg = v.getBackground();
                if (bg != null) {
                    if (bg instanceof ColorDrawable cd) {
                        if (cd.getColor() != Color.TRANSPARENT) {
                            cd.setColor(Color.TRANSPARENT);
                        }
                    } else {
                        v.setBackgroundColor(Color.TRANSPARENT);
                    }
                }
                if (v.getForeground() != null) {
                    v.setForeground(null);
                }
                if (v.getElevation() > 0f) {
                    v.setElevation(0f);
                }
            }
        }
    }

    private static boolean enforceClearedTopInsetsSettled() {
        boolean layoutChanged = false;
        if (clearedBrowseTopInsetViews.isEmpty()) return false;
        for (View v : clearedBrowseTopInsetViews) {
            if (v == null || !v.isAttachedToWindow()) continue;
            if (v.getPaddingTop() != 0) {
                v.setFitsSystemWindows(false);
                v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                layoutChanged = true;
            }
            if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp && mlp.topMargin > 0) {
                mlp.topMargin = 0;
                v.setLayoutParams(mlp);
                layoutChanged = true;
            }
        }
        return layoutChanged;
    }

    private static int clearSystemContentFrameTopInsets(View decorView, int statusBarH) {
        int maxTol = statusBarH + Math.round(dpToPx(20f));
        int totalCleared = 0;
        View contentView = getCachedContentView(decorView);
        if (contentView != null) {
            View cur = contentView;
            int hops = 0;
            while (cur != null && cur != decorView && hops < 6) {
                totalCleared += clearTopInsetOnContainer(cur, maxTol);
                attachClearedInsetGuard(cur, maxTol);
                unclipContainer(cur, false);
                ViewParent p = cur.getParent();
                cur = (p instanceof View pv) ? pv : null;
                hops++;
            }
        }
        totalCleared += clearTopInsetOnContainer(decorView, maxTol);
        attachClearedInsetGuard(decorView, maxTol);
        return totalCleared;
    }

    private static int clearTopInsetOnContainer(View view, int maxTol) {
        int cleared = 0;
        int padTop = view.getPaddingTop();
        if (padTop > 0 && padTop <= maxTol) {
            view.setFitsSystemWindows(false);
            view.setPadding(view.getPaddingLeft(), 0, view.getPaddingRight(), view.getPaddingBottom());
            clearedBrowseTopInsetViews.add(view);
            attachClearedInsetGuard(view, maxTol);
            cleared += padTop;
            passLayoutMutated = true;
        }
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                && mlp.topMargin > 0 && mlp.topMargin <= maxTol) {
            int mTop = mlp.topMargin;
            mlp.topMargin = 0;
            view.setLayoutParams(mlp);
            clearedBrowseTopInsetViews.add(view);
            attachClearedInsetGuard(view, maxTol);
            cleared += mTop;
            passLayoutMutated = true;
        }
        return cleared;
    }

    /**
     * Immediately zeroes re-applied status-bar top insets on a cleared browse container (including
     * across all ~36 frames of a 120Hz IME keyboard WindowInsetsAnimation) so a double-height gap
     * never pops in and pops out. Capped per 500ms window to prevent runaway layout loops.
     */
    private static void attachClearedInsetGuard(View view, final int maxTol) {
        if (!hookedClearedInsetViews.add(view)) return;
        final long[] windowStartMs = {0L};
        final int[] burstCount = {0};
        view.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or_, ob) -> {
            try {
                int pTop = v.getPaddingTop();
                boolean hasPad = pTop > 0 && pTop <= maxTol;
                boolean hasMargin = v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                        && mlp.topMargin > 0 && mlp.topMargin <= maxTol;
                if (!hasPad && !hasMargin) return;

                long now = SystemClock.uptimeMillis();
                if (now - windowStartMs[0] > 500L) {
                    windowStartMs[0] = now;
                    burstCount[0] = 0;
                }
                if (burstCount[0] >= 40) return;
                burstCount[0]++;

                if (hasPad) {
                    v.setFitsSystemWindows(false);
                    v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                }
                if (hasMargin && v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp2) {
                    mlp2.topMargin = 0;
                    v.setLayoutParams(mlp2);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static void collapseStatusBarSpacer(View spacer) {
        collapsedSpacers.add(spacer);
        if (spacer.getVisibility() != View.GONE) {
            spacer.setVisibility(View.GONE);
            passLayoutMutated = true;
        }
        if (!hookedCollapsedSpacers.add(spacer)) return;
        spacer.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or_, ob) -> {
            try {
                if (v.getVisibility() != View.GONE) {
                    v.setVisibility(View.GONE);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static void unclipContainer(View view, boolean preserveViewPagerChildrenClip) {
        Rect clip = view.getClipBounds();
        if (clip != null && clip.top > 0) {
            view.setClipBounds(null);
        }
        if (view instanceof ViewGroup vg) {
            if (vg.getClipToPadding()) vg.setClipToPadding(false);
            if ((!preserveViewPagerChildrenClip || !isSubclassOf(vg.getClass(), "ViewPager"))
                    && vg.getClipChildren()) {
                vg.setClipChildren(false);
            }
        }
    }

    private static void suppressScrimView(View v, boolean hideVisibility) {
        suppressedTopScrims.add(v);
        if (v.getAlpha() != 0f) {
            v.setAlpha(0f);
        }
        if (v.getScaleY() != 0f) {
            v.setScaleY(0f);
        }
        Drawable bg = v.getBackground();
        if (bg != null && (!(bg instanceof ColorDrawable cd) || cd.getColor() != Color.TRANSPARENT)) {
            v.setBackgroundColor(Color.TRANSPARENT);
            v.setBackground(null);
        }
        if (hideVisibility && v.getVisibility() != View.INVISIBLE) {
            v.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * Transfers a status-bar-height inset cleanly into {@code target}'s paddingTop (never topMargin!)
     * so backgrounds stay anchored at y = 0 while icons/titles sit safely below the status bar.
     * Geometry-aware: accounts for existing own/descendant top insets and {@code totalClearedAbovePx}
     * cleared on ancestors during this synchronous pass so a bar is NEVER double-padded.
     */
    private static void ensureSafeTopPaddingOnce(
            View target, int paddingToAdd, int statusBarH, int decorTop, int totalClearedAbovePx
    ) {
        if (target == null || paddingToAdd <= 0) return;

        // If target is an AppBarLayout, pad its first visible non-spacer child (Toolbar) so totalScrollRange stays 100%
        View padTarget = target;
        if (target instanceof ViewGroup vg && isSubclassOf(vg.getClass(), "AppBarLayout")) {
            View first = findFirstVisibleNonSpacerChild(vg, statusBarH);
            if (first != null && !isCollapsingToolbar(first)) {
                padTarget = first;
            }
        }

        Integer alreadyApplied = appliedSafePadPx.get(padTarget);
        if (alreadyApplied != null && alreadyApplied > 0) return;

        int existingInnerOffset = measureExistingTopInset(padTarget, statusBarH, 0);
        if (existingInnerOffset >= statusBarH / 2) {
            return;
        }

        int projectedTop = 0;
        if (padTarget.isLaidOut() && padTarget.getWidth() > 0 && padTarget.getHeight() > 0) {
            padTarget.getLocationOnScreen(tmpLoc2);
            int currentTop = tmpLoc2[1] - decorTop;
            projectedTop = Math.max(0, currentTop - Math.max(0, totalClearedAbovePx));
        }

        int needed = Math.max(0, statusBarH - (projectedTop + existingInnerOffset));
        needed = Math.min(needed, paddingToAdd);
        if (needed <= Math.round(dpToPx(2f))) {
            return;
        }

        boolean adjustedHeight = false;
        ViewGroup.LayoutParams lp = padTarget.getLayoutParams();
        if (lp != null && lp.height > 0) {
            lp.height += needed;
            padTarget.setLayoutParams(lp);
            adjustedHeight = true;
        }
        padTarget.setPadding(
                padTarget.getPaddingLeft(),
                padTarget.getPaddingTop() + needed,
                padTarget.getPaddingRight(),
                padTarget.getPaddingBottom()
        );
        if (padTarget instanceof ViewGroup vg) {
            vg.setClipToPadding(false);
        }
        reclaimedSafePadPx.remove(padTarget);
        reclaimedSafePadAdjustedHeight.remove(padTarget);
        appliedSafePadPx.put(padTarget, needed);
        appliedSafePadAdjustedHeight.put(padTarget, adjustedHeight);
        attachSafePadGuard(padTarget);
        passLayoutMutated = true;
    }

    /**
     * Immediately reverts our added top padding or clears duplicate topMargin if YouTube Music's
     * own WindowInsets listener stacks a second status-bar inset on top of ours.
     */
    private static void attachSafePadGuard(View padTarget) {
        if (!hookedSafePadViews.add(padTarget)) return;
        padTarget.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or_, ob) -> {
            try {
                Integer appliedObj = appliedSafePadPx.get(v);
                if (appliedObj == null || appliedObj <= 0 || v.getVisibility() != View.VISIBLE) return;
                int applied = appliedObj;
                View root = v.getRootView();
                int sbH = (root != null) ? resolveLiveStatusBarHeight(root) : applied;
                if (sbH <= 0) sbH = applied;
                int minSb = Math.max(8, sbH - Math.round(dpToPx(10f)));
                int maxSb = sbH + Math.round(dpToPx(24f));
                int curPadTop = v.getPaddingTop();
                if (curPadTop >= Math.round(sbH * 1.65f) && curPadTop >= applied + sbH / 2) {
                    boolean adjH = Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(v));
                    revertAppliedSafePaddingOnView(v, applied, adjH);
                    appliedSafePadPx.remove(v);
                    appliedSafePadAdjustedHeight.remove(v);
                    return;
                }
                if (curPadTop >= minSb && v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                        && mlp.topMargin >= minSb && mlp.topMargin <= maxSb) {
                    mlp.topMargin = 0;
                    v.setLayoutParams(mlp);
                }
            } catch (Throwable ignored) {}
        });
    }

    /**
     * Converts a status-bar-sized topMargin on a pinned Toolbar/AppBar into paddingTop idempotently
     * so its background covers y = 0..statusBarH seamlessly while never double-padding or double-inflating height.
     */
    private static int convertTopMarginToPadding(
            View topBar, int statusBarH, int decorTop, int clearedAbovePx
    ) {
        if (!(topBar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp)) return 0;
        int minSb = Math.max(8, statusBarH - Math.round(dpToPx(10f)));
        int maxSb = statusBarH + Math.round(dpToPx(20f));
        if (mlp.topMargin >= minSb && mlp.topMargin <= maxSb) {
            int shifted = mlp.topMargin;
            mlp.topMargin = 0;
            topBar.setLayoutParams(mlp);
            passLayoutMutated = true;
            ensureSafeTopPaddingOnce(topBar, shifted, statusBarH, decorTop, clearedAbovePx + shifted);
            return shifted;
        }
        return 0;
    }

    private static int measureExistingTopInset(View view, int statusBarH, int depth) {
        int own = view.getPaddingTop();
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp && mlp.topMargin > 0) {
            own += mlp.topMargin;
        }
        if (own >= statusBarH / 2 || depth >= 2 || !(view instanceof ViewGroup vg)) {
            return own;
        }
        View first = findFirstVisibleNonSpacerChild(vg, statusBarH);
        if (first != null && first.getTop() >= statusBarH / 2) {
            return Math.max(own, first.getTop());
        }
        if (first != null) {
            return Math.max(own, own + measureExistingTopInset(first, statusBarH, depth + 1));
        }
        return own;
    }

    private static void processBrowseTreeRecursive(
            View view,
            View decorView,
            @Nullable View playerPage,
            @Nullable View pivotBar,
            int screenW,
            int screenH,
            int decorTop,
            int statusBarH,
            boolean settingsLike,
            boolean insideFullBleedFeed,
            boolean insideScrollable,
            int clearedAbovePx,
            int depth
    ) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() == View.GONE) return;
        if (view == playerPage || view == pivotBar) return;

        Class<?> cls = view.getClass();
        String clsName = cls.getName();
        if (clsName.startsWith("app.morphe.extension.music.patches.miniplayer.")) return;

        // Never mutate views inside non-Samples scrolling item rows
        if (insideScrollable && !insideFullBleedFeed) return;

        String resName = getEntryNameLower(view);
        boolean nextFullBleed = insideFullBleedFeed || isSamplesOrFullBleedFeed(view, resName);
        boolean isStatusBarNamed = resName.contains("status_bar") || resName.contains("statusbar");

        // 1. Dedicated status-bar spacer or leaf scrim view (both named & unnamed at y = 0..statusBarH)
        boolean isLeafOrEmpty = !(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() == 0;
        boolean isNonContentLeaf = !(view instanceof TextView)
                && !(view instanceof ImageView)
                && !(view instanceof EditText)
                && !(view instanceof Button)
                && !(view instanceof ProgressBar)
                && !(view instanceof SurfaceView)
                && !(view instanceof TextureView);

        if (isLeafOrEmpty && isNonContentLeaf && view.getVisibility() == View.VISIBLE) {
            int w = view.getWidth();
            int h = view.getHeight();
            int minSb = Math.max(8, statusBarH - Math.round(dpToPx(12f)));
            int maxSb = statusBarH + Math.round(dpToPx(24f));
            boolean isStatusBarSizedStrip = (w >= screenW * 0.80f && h >= minSb && h <= maxSb);
            if ((isStatusBarNamed && h > 0 && h <= maxSb) || isStatusBarSizedStrip) {
                view.getLocationOnScreen(tmpLoc2);
                int vTop = tmpLoc2[1] - decorTop;
                int vBottom = vTop + h;
                if (vTop >= -Math.round(dpToPx(6f)) && vTop <= Math.round(dpToPx(8f)) && vBottom <= maxSb) {
                    handleStatusBarSpacerOrScrim(view, statusBarH, decorTop, clearedAbovePx);
                    return;
                }
            }
        }

        if (!(view instanceof ViewGroup vg)) return;

        boolean isWatchWhile = isSubclassOf(cls, "WatchWhileLayout");
        boolean isCoordinator = isSubclassOf(cls, "CoordinatorLayout");
        boolean isAppBar = isSubclassOf(cls, "AppBarLayout");
        boolean isDrawer = isSubclassOf(cls, "DrawerLayout");
        boolean isScrimInsets = isSubclassOf(cls, "ScrimInsetsFrameLayout");
        boolean isToolbar = isSubclassOf(cls, "Toolbar");
        boolean isScrollable = (vg != decorView) && isVerticalScrollableView(vg);

        // 2. Clear canvas-drawn status bar scrims (R8-safe; preserves CollapsingToolbarLayout contentScrim!)
        applyCachedStatusBarScrimMethods(vg, isAppBar, isScrimInsets);
        if (isCoordinator) {
            nullDeclaredDrawableFields(vg, "CoordinatorLayout");
        }
        if (isDrawer) {
            nullDeclaredDrawableFields(vg, "DrawerLayout");
        }
        if (isScrimInsets) {
            nullDeclaredDrawableFields(vg, "ScrimInsetsFrameLayout");
        }
        if (isAppBar) {
            nullDeclaredDrawableFields(vg, "AppBarLayout");
        }

        int w = vg.getWidth();
        int h = vg.getHeight();
        int localCleared = 0;

        // 3. Handle AppBarLayout & Toolbar
        if (isAppBar && vg.isShown() && w >= screenW * 0.80f && h > 0) {
            vg.getLocationOnScreen(tmpLoc2);
            int vTop = tmpLoc2[1] - decorTop;
            if (vTop <= statusBarH + Math.round(dpToPx(64f))) {
                if (currentPassTopBar == null) currentPassTopBar = vg;
                localCleared += handleAppBarLayout(vg, statusBarH, decorTop, clearedAbovePx, settingsLike);
            }
        } else if ((isToolbar || isSubclassOf(cls, "ActionBarContainer")
                || resName.equals("toolbar") || resName.equals("action_bar"))
                && !isInsideAppBar(vg) && vg.isShown() && w >= screenW * 0.80f && h > 0) {
            // Standalone pinned overlay Toolbar (e.g. Playlist/Podcast/Album detail page or Settings):
            // Keep its own scroll-fade background intact so scrolled content never bleeds through the title,
            // and convert any status-bar topMargin into paddingTop so its background starts seamlessly at y = 0.
            vg.getLocationOnScreen(tmpLoc2);
            int vTop = tmpLoc2[1] - decorTop;
            if (vTop <= statusBarH + Math.round(dpToPx(24f))) {
                if (currentPassTopBar == null) currentPassTopBar = vg;
                localCleared += convertTopMarginToPadding(vg, statusBarH, decorTop, clearedAbovePx);
                unclipContainer(vg, false);
            }
        }

        // 4. Transfer blocking status-bar paddingTop/topMargin on full-screen browse containers
        //    (NEVER touches WatchWhileLayout itself or player_page so Now Playing & Lyrics stay 100% native!)
        if (!isWatchWhile && !isAppBar && vg != decorView && vg.getId() != android.R.id.content
                && vg.isShown()
                && w >= screenW * 0.85f && h >= screenH * 0.45f) {
            vg.getLocationOnScreen(tmpLoc2);
            int vTop = tmpLoc2[1] - decorTop;
            int minSb = Math.max(8, statusBarH - Math.round(dpToPx(10f)));
            int maxSb = statusBarH + Math.round(dpToPx(20f));

            if (vTop >= -12 && vTop <= maxSb) {
                if (isScrollable) {
                    unclipContainer(vg, false);
                    // Clear status-bar-sized topMargin on full-height scrollers (moving it to paddingTop if needed)
                    if (vg.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                            && mlp.topMargin >= minSb && mlp.topMargin <= maxSb) {
                        int shifted = mlp.topMargin;
                        mlp.topMargin = 0;
                        vg.setLayoutParams(mlp);
                        localCleared += shifted;
                        if (!nextFullBleed && !settingsLike) {
                            ensureSafeTopPaddingOnce(vg, shifted, statusBarH, decorTop, clearedAbovePx + localCleared);
                        }
                    }
                    if (nextFullBleed && vg.getPaddingTop() >= minSb && vg.getPaddingTop() <= maxSb) {
                        localCleared += vg.getPaddingTop();
                        vg.setPadding(vg.getPaddingLeft(), 0, vg.getPaddingRight(), vg.getPaddingBottom());
                    }
                } else {
                    int pTop = vg.getPaddingTop();
                    int mTop = (vg.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) ? mlp.topMargin : 0;
                    int blockingInset = (pTop >= minSb && pTop <= maxSb)
                            ? pTop
                            : ((mTop >= minSb && mTop <= maxSb) ? mTop : 0);

                    if (blockingInset > 0) {
                        // Never strip paddingTop off a container that holds a pinned Toolbar without transferring first!
                        View topBarChild = findTopBarDescendant(vg, playerPage, 0);
                        if (topBarChild != null) {
                            int clearedNow = clearTopInsetOnContainer(vg, maxSb);
                            localCleared += clearedNow;
                            ensureSafeTopPaddingOnce(
                                    topBarChild, Math.min(blockingInset, statusBarH), statusBarH,
                                    decorTop, clearedAbovePx + localCleared
                            );
                            unclipContainer(vg, true);
                        } else if (nextFullBleed) {
                            localCleared += clearTopInsetOnContainer(vg, maxSb);
                            unclipContainer(vg, true);
                        } else if (!settingsLike) {
                            ViewGroup scrollerChild = findDirectFullHeightScroller(vg, screenH);
                            if (scrollerChild != null) {
                                int clearedNow = clearTopInsetOnContainer(vg, maxSb);
                                localCleared += clearedNow;
                                ensureSafeTopPaddingOnce(
                                        scrollerChild, Math.min(blockingInset, statusBarH), statusBarH,
                                        decorTop, clearedAbovePx + localCleared
                                );
                                unclipContainer(scrollerChild, false);
                                unclipContainer(vg, true);
                            } else if (isCoordinator) {
                                localCleared += clearTopInsetOnContainer(vg, maxSb);
                                unclipContainer(vg, true);
                            }
                        }
                    } else if (isCoordinator || nextFullBleed) {
                        unclipContainer(vg, true);
                    }
                }
            }
        }

        // Skip descending into non-Samples RecyclerView feed cards (zero scroll overhead & never touches cards)
        if (isSubclassOf(cls, "RecyclerView") && !nextFullBleed) {
            return;
        }

        int childClearedAbove = clearedAbovePx + localCleared;
        for (int i = 0; i < vg.getChildCount(); i++) {
            processBrowseTreeRecursive(
                    vg.getChildAt(i), decorView, playerPage, pivotBar,
                    screenW, screenH, decorTop, statusBarH,
                    settingsLike, nextFullBleed, isScrollable, childClearedAbove, depth + 1
            );
        }
    }

    /**
     * Handles a dedicated status-bar scrim or spacer View inside the browse hierarchy.
     * - If it's a layout-pushing spacer in a LinearLayout, RelativeLayout, or ConstraintLayout,
     *   safely transfers its height to the sibling Toolbar/AppBar paddingTop BEFORE collapsing it
     *   so hero gradients reach y = 0 with zero black bar and zero icon overlap.
     * - Otherwise silences it visually so overlays disappear with zero layout jump.
     */
    private static void handleStatusBarSpacerOrScrim(
            View spacer, int statusBarH, int decorTop, int clearedAbovePx
    ) {
        ViewParent parent = spacer.getParent();
        if (parent instanceof ViewGroup parentVg && !(parentVg instanceof android.widget.FrameLayout)) {
            int spacerH = spacer.getHeight();
            boolean isVerticalLinear = (parentVg instanceof LinearLayout ll
                    && ll.getOrientation() == LinearLayout.VERTICAL);
            int spacerId = spacer.getId();
            boolean pushesSibling = isVerticalLinear;
            if (!pushesSibling && spacerId != View.NO_ID) {
                // Check if any sibling in RelativeLayout / ConstraintLayout is positioned below this spacer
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
                View topBar = findTopBarDescendant(parentVg, null, 0);
                if (topBar != null && topBar != spacer) {
                    ensureSafeTopPaddingOnce(
                            topBar, Math.min(spacerH, statusBarH), statusBarH,
                            decorTop, clearedAbovePx + spacerH
                    );
                } else if (isVerticalLinear) {
                    int idx = parentVg.indexOfChild(spacer);
                    for (int i = idx + 1; i < parentVg.getChildCount(); i++) {
                        View c = parentVg.getChildAt(i);
                        if (c != null && c.getVisibility() == View.VISIBLE) {
                            ensureSafeTopPaddingOnce(
                                    c, Math.min(spacerH, statusBarH), statusBarH,
                                    decorTop, clearedAbovePx + spacerH
                            );
                            break;
                        }
                    }
                }
                collapseStatusBarSpacer(spacer);
                return;
            }
        }
        suppressScrimView(spacer, true);
    }

    /**
     * Handles an AppBarLayout cleanly according to whether it is:
     * (A) A scrolling browse AppBarLayout (Home / Explore / Library: has a CoordinatorLayout scrolling
     *     sibling, no CollapsingToolbarLayout, and at least one scrollable child) -> made completely
     *     transparent and 100% scrollable past y = 0 so feed content glides behind the status bar icons.
     * (B) A pinned or collapsing hero detail AppBarLayout (Playlist / Podcast / Album / Artist / Settings)
     *     -> keeps its pinned Toolbar's own scroll-fade background & safe paddingTop = statusBarH so
     *     there is neither a black bar at top (hero reaches y = 0) nor text bleeding through the title!
     */
    private static int handleAppBarLayout(
            ViewGroup appBar, int statusBarH, int decorTop, int clearedAbovePx, boolean settingsLike
    ) {
        unclipContainer(appBar, false);

        int maxSb = statusBarH + Math.round(dpToPx(20f));
        int appBarCleared = clearTopInsetOnContainer(appBar, maxSb);

        // Collapse any pure status-bar spacer child inside AppBarLayout (which is a vertical LinearLayout)
        // so it never reserves invisible vertical dead space above the Toolbar or Search bar.
        for (int i = 0; i < appBar.getChildCount(); i++) {
            View child = appBar.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (isPureStatusBarSpacerInAppBar(child, statusBarH)) {
                int spacerH = child.getHeight();
                if (spacerH > 0) {
                    appBarCleared += spacerH;
                    collapseStatusBarSpacer(child);
                } else {
                    suppressScrimView(child, false);
                }
            }
        }

        // Transfer any inset cleared off AppBarLayout (or its collapsed spacer) ONCE into its first visible
        // non-Collapsing content child (Toolbar) without ever inflating AppBarLayout's own height.
        if (appBarCleared > 0) {
            View firstVisible = findFirstVisibleNonSpacerChild(appBar, statusBarH);
            if (firstVisible != null && !isCollapsingToolbar(firstVisible)) {
                ensureSafeTopPaddingOnce(
                        firstVisible, Math.min(appBarCleared, statusBarH), statusBarH,
                        decorTop, clearedAbovePx + appBarCleared
                );
            }
        }

        boolean hasCollapsingChild = hasDirectCollapsingToolbarChild(appBar);
        boolean isScrollingBrowseBar = !settingsLike
                && !hasCollapsingChild
                && appBar.getHeight() <= statusBarH + Math.round(dpToPx(150f))
                && hasCoordinatorScrollingSibling(appBar)
                && hasAnyScrollableAppBarChild(appBar);

        if (!isScrollingBrowseBar) {
            // Pinned detail / collapsing hero AppBarLayout (Playlist / Podcast / Album / Settings):
            // Preserve the pinned Toolbar's native scroll-fade background and convert any status-bar
            // topMargin idempotently into paddingTop.
            for (int i = 0; i < appBar.getChildCount(); i++) {
                View child = appBar.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (isSubclassOf(child.getClass(), "Toolbar")) {
                    convertTopMarginToPadding(child, statusBarH, decorTop, clearedAbovePx + appBarCleared);
                }
            }
            return appBarCleared;
        }

        // Scrolling browse AppBarLayout (Home / Explore / Library):
        clearScrollingTopBarBackground(appBar);

        for (int i = 0; i < appBar.getChildCount(); i++) {
            View child = appBar.getChildAt(i);
            if (child == null || child.getVisibility() == View.GONE) continue;
            String resName = getEntryNameLower(child);
            if (!isProtectedTopSurface(child, resName, appBar.getWidth())) {
                clearScrollingTopBarBackground(child);
            }
            if (child.getMinimumHeight() > 0) {
                child.setMinimumHeight(0);
            }
            ensureAppBarChildFullyScrollable(child);
        }
        return appBarCleared;
    }

    private static boolean isPureStatusBarSpacerInAppBar(View child, int statusBarH) {
        String resName = getEntryNameLower(child);
        if (resName.contains("status_bar") || resName.contains("statusbar")) {
            return true;
        }
        return !(child instanceof ViewGroup)
                && !(child instanceof TextView)
                && !(child instanceof ImageView)
                && !(child instanceof EditText)
                && !(child instanceof Button)
                && child.getHeight() > 0
                && child.getHeight() <= statusBarH + Math.round(dpToPx(16f));
    }

    private static void clearScrollingTopBarBackground(View view) {
        clearedScrollingTopBarBgViews.add(view);
        Drawable bg = view.getBackground();
        if (bg != null) {
            if (!(bg instanceof ColorDrawable cd) || cd.getColor() != Color.TRANSPARENT) {
                view.setBackgroundColor(Color.TRANSPARENT);
            }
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

    private static boolean hasCoordinatorScrollingSibling(ViewGroup appBar) {
        if (!(appBar.getParent() instanceof ViewGroup coord)
                || !isSubclassOf(coord.getClass(), "CoordinatorLayout")) {
            return false;
        }
        for (int i = 0; i < coord.getChildCount(); i++) {
            View sibling = coord.getChildAt(i);
            if (sibling == null || sibling == appBar || sibling.getVisibility() != View.VISIBLE) continue;
            ViewGroup.LayoutParams lp = sibling.getLayoutParams();
            if (lp != null && isSubclassOf(lp.getClass(), "CoordinatorLayout$LayoutParams")) {
                Object behavior = extractCoordinatorBehavior(lp);
                if (behavior != null && (isSubclassOf(behavior.getClass(), "ScrollingViewBehavior")
                        || sibling.getHeight() >= Math.round(coord.getHeight() * 0.45f))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasAnyScrollableAppBarChild(ViewGroup appBar) {
        for (int i = 0; i < appBar.getChildCount(); i++) {
            View child = appBar.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            int flags = readAppBarChildScrollFlags(child);
            if ((flags & 1) != 0) {
                return true;
            }
        }
        return false;
    }

    private static int readAppBarChildScrollFlags(View child) {
        ViewGroup.LayoutParams lp = child.getLayoutParams();
        if (lp == null || !isSubclassOf(lp.getClass(), "AppBarLayout$LayoutParams")) return 0;
        try {
            Method getFlags = lp.getClass().getMethod("getScrollFlags");
            Object curObj = getFlags.invoke(lp);
            if (curObj instanceof Integer cur) return cur;
        } catch (Throwable ignored) {}
        try {
            for (Class<?> c = lp.getClass(); c != null && c != ViewGroup.MarginLayoutParams.class; c = c.getSuperclass()) {
                if (c.getName().contains("AppBarLayout$LayoutParams")) {
                    for (Field f : c.getDeclaredFields()) {
                        if (!Modifier.isStatic(f.getModifiers()) && f.getType() == int.class) {
                            f.setAccessible(true);
                            return f.getInt(lp);
                        }
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    private static void ensureAppBarChildFullyScrollable(View child) {
        ViewGroup.LayoutParams lp = child.getLayoutParams();
        if (lp == null || !isSubclassOf(lp.getClass(), "AppBarLayout$LayoutParams")) return;
        try {
            Method getFlags = lp.getClass().getMethod("getScrollFlags");
            Method setFlags = lp.getClass().getMethod("setScrollFlags", int.class);
            Object curObj = getFlags.invoke(lp);
            if (curObj instanceof Integer cur) {
                // SCROLL_FLAG_SCROLL = 1, EXIT_UNTIL_COLLAPSED = 2, ENTER_ALWAYS = 4
                int next = (cur == 0) ? (1 | 4) : ((cur | 1) & ~2);
                if (next != cur) {
                    setFlags.invoke(lp, next);
                    child.setLayoutParams(lp);
                }
                return;
            }
        } catch (Throwable ignored) {}

        try {
            for (Class<?> c = lp.getClass(); c != null && c != ViewGroup.MarginLayoutParams.class; c = c.getSuperclass()) {
                if (c.getName().contains("AppBarLayout$LayoutParams")) {
                    for (Field f : c.getDeclaredFields()) {
                        if (!Modifier.isStatic(f.getModifiers()) && f.getType() == int.class) {
                            f.setAccessible(true);
                            int cur = f.getInt(lp);
                            int next = (cur == 0) ? (1 | 4) : ((cur | 1) & ~2);
                            if (next != cur) {
                                f.setInt(lp, next);
                                child.setLayoutParams(lp);
                            }
                            return;
                        }
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {}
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

    private static boolean hasVisibleContentChild(ViewGroup vg, int depth) {
        if (depth > 4) return true;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            // Never check c.getAlpha() here: icons mid-crossfade (Home <-> Search) still occupy layout bounds!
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

    /**
     * Final safety pass for the Search screen: if a visible top Search EditText is pushed well below
     * the status bar (dead space >= statusBarH + 20dp), deduplicates stacked statusBarH insets,
     * same-view margin+padding, redundant outer insets, or preceding empty spacers/Toolbars while
     * guaranteeing the Search pill stays safely below the status bar clock (safeFloor = statusBarH + 4dp).
     */
    private static void deduplicateSearchBarTopInset(
            View decorView, @Nullable View playerPage, int screenW, int decorTop, int statusBarH
    ) {
        EditText searchEdit = findTopSearchEditText(decorView, playerPage, screenW, decorTop, statusBarH, 0);
        if (searchEdit == null) return;
        if (hasActiveVerticalTranslation(searchEdit, decorView)) return;

        searchEdit.getLocationOnScreen(tmpLoc2);
        int editTop = tmpLoc2[1] - decorTop;
        int deadSpaceTrigger = statusBarH + Math.round(dpToPx(20f));
        if (editTop < deadSpaceTrigger) return;

        int minSb = Math.max(8, statusBarH - Math.round(dpToPx(10f)));
        int maxSb = statusBarH + Math.round(dpToPx(28f));
        int safeFloor = statusBarH + Math.round(dpToPx(4f));

        List<View> chain = new ArrayList<>(12);
        ViewParent p = searchEdit.getParent();
        int hops = 0;
        while (p instanceof View pv && pv != decorView && pv.getId() != android.R.id.content
                && !isSubclassOf(pv.getClass(), "WatchWhileLayout") && hops < 16) {
            chain.add(pv);
            p = pv.getParent();
            hops++;
        }
        if (chain.isEmpty()) return;

        // Pass 1: Clamp any single ancestor with >= 1.65x statusBarH paddingTop OR both paddingTop & topMargin
        for (int i = 0; i < chain.size() && editTop >= deadSpaceTrigger; i++) {
            View anc = chain.get(i);
            int pTop = anc.getPaddingTop();
            if (pTop >= Math.round(statusBarH * 1.65f) && pTop <= statusBarH * 3 + Math.round(dpToPx(32f))) {
                int excess = pTop - statusBarH;
                if (editTop - excess >= safeFloor) {
                    boolean adjH = Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(anc));
                    if (adjH) {
                        ViewGroup.LayoutParams lp = anc.getLayoutParams();
                        if (lp != null && lp.height > excess) {
                            lp.height = Math.max(1, lp.height - excess);
                            anc.setLayoutParams(lp);
                        }
                    }
                    anc.setPadding(
                            anc.getPaddingLeft(),
                            statusBarH,
                            anc.getPaddingRight(),
                            anc.getPaddingBottom()
                    );
                    appliedSafePadPx.remove(anc);
                    appliedSafePadAdjustedHeight.remove(anc);
                    passLayoutMutated = true;
                    editTop -= excess;
                }
            }
            if (editTop >= deadSpaceTrigger && anc.getPaddingTop() >= minSb
                    && anc.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                    && mlp.topMargin >= minSb && mlp.topMargin <= maxSb
                    && editTop - mlp.topMargin >= safeFloor) {
                int mTop = mlp.topMargin;
                mlp.topMargin = 0;
                anc.setLayoutParams(mlp);
                passLayoutMutated = true;
                editTop -= mTop;
            }
        }

        // Pass 2: Walk from OUTERMOST ancestor inward and clear any status-bar-sized paddingTop/topMargin
        // that is mathematically redundant (removing it still keeps editTop >= safeFloor).
        if (editTop >= deadSpaceTrigger) {
            for (int i = chain.size() - 1; i >= 0 && editTop >= deadSpaceTrigger; i--) {
                View anc = chain.get(i);
                int pTop = anc.getPaddingTop();
                if (pTop >= minSb && pTop <= maxSb && editTop - pTop >= safeFloor) {
                    anc.setFitsSystemWindows(false);
                    anc.setPadding(anc.getPaddingLeft(), 0, anc.getPaddingRight(), anc.getPaddingBottom());
                    clearedBrowseTopInsetViews.add(anc);
                    attachClearedInsetGuard(anc, maxSb);
                    passLayoutMutated = true;
                    editTop -= pTop;
                }
                if (editTop >= deadSpaceTrigger
                        && anc.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                        && mlp.topMargin >= minSb && mlp.topMargin <= maxSb
                        && editTop - mlp.topMargin >= safeFloor) {
                    int mTop = mlp.topMargin;
                    mlp.topMargin = 0;
                    anc.setLayoutParams(mlp);
                    clearedBrowseTopInsetViews.add(anc);
                    attachClearedInsetGuard(anc, maxSb);
                    passLayoutMutated = true;
                    editTop -= mTop;
                }
            }
        }

        // Pass 3: If dead space still remains, revert any of our own appliedSafePadPx along the Search chain
        if (editTop >= deadSpaceTrigger) {
            for (int i = 0; i < chain.size() && editTop >= deadSpaceTrigger; i++) {
                View anc = chain.get(i);
                Integer appliedObj = appliedSafePadPx.get(anc);
                if (appliedObj != null && appliedObj > 0 && editTop - appliedObj >= safeFloor) {
                    boolean adjH = Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(anc));
                    revertAppliedSafePaddingOnView(anc, appliedObj, adjH);
                    appliedSafePadPx.remove(anc);
                    appliedSafePadAdjustedHeight.remove(anc);
                    editTop -= appliedObj;
                }
            }
        }

        // Pass 4: Clear/collapse any preceding sibling spacer or empty Toolbar directly above Search
        // (supports LinearLayout, CoordinatorLayout, ConstraintLayout, and RelativeLayout!)
        if (editTop >= deadSpaceTrigger) {
            for (int i = 0; i < chain.size() && editTop >= deadSpaceTrigger; i++) {
                View anc = chain.get(i);
                if (!(anc.getParent() instanceof ViewGroup parent)) continue;
                if (parent instanceof android.widget.FrameLayout) continue;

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
                        collapseStatusBarSpacer(sib);
                        editTop -= sibH;
                    } else if (sib instanceof ViewGroup sibVg && !hasVisibleContentChild(sibVg, 0)) {
                        Integer sibApplied = appliedSafePadPx.get(sibVg);
                        if (sibApplied != null && sibApplied > 0 && editTop - sibApplied >= safeFloor) {
                            boolean adjH = Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(sibVg));
                            revertAppliedSafePaddingOnView(sibVg, sibApplied, adjH);
                            appliedSafePadPx.remove(sibVg);
                            appliedSafePadAdjustedHeight.remove(sibVg);
                            reclaimedSafePadPx.put(sibVg, sibApplied);
                            reclaimedSafePadAdjustedHeight.put(sibVg, adjH);
                            editTop -= sibApplied;
                        } else {
                            int cleared = clearTopInsetOnContainer(sibVg, maxSb);
                            if (cleared > 0) {
                                editTop -= cleared;
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Safety pass for non-Search top Toolbars / AppBarLayouts (Home, Explore, Library, Playlists):
     * if the top bar's first visible content child sits well below the status bar (>= statusBarH + 32dp)
     * due to stacked status-bar insets, clears redundant outer insets or reverts our own double-padding
     * while guaranteeing content stays safely below statusBarH + 4dp.
     */
    private static void deduplicateTopToolbarInset(
            @Nullable View topBar, View decorView, int decorTop, int statusBarH
    ) {
        if (topBar == null || !topBar.isAttachedToWindow() || !topBar.isShown() || !topBar.isLaidOut()) return;
        if (hasActiveVerticalTranslation(topBar, decorView)) return;

        topBar.getLocationOnScreen(tmpLoc2);
        int barTop = tmpLoc2[1] - decorTop;
        if (barTop < -2) return; // Currently scrolled partially off-screen

        View targetBar = topBar;
        if (topBar instanceof ViewGroup vg && isSubclassOf(vg.getClass(), "AppBarLayout")) {
            View first = findFirstVisibleNonSpacerChild(vg, statusBarH);
            if (first != null && !isCollapsingToolbar(first)) {
                targetBar = first;
            }
        }

        View contentAnchor = findFirstVisibleContentLeaf(targetBar, 0);
        if (contentAnchor == null) return;

        contentAnchor.getLocationOnScreen(tmpLoc2);
        int contentTop = tmpLoc2[1] - decorTop;
        int deadSpaceTrigger = statusBarH + Math.round(dpToPx(32f));
        if (contentTop < deadSpaceTrigger) return;

        int minSb = Math.max(8, statusBarH - Math.round(dpToPx(10f)));
        int maxSb = statusBarH + Math.round(dpToPx(28f));
        int safeFloor = statusBarH + Math.round(dpToPx(4f));

        List<View> chain = new ArrayList<>(10);
        View cur = targetBar;
        int hops = 0;
        while (cur != null && cur != decorView && cur.getId() != android.R.id.content
                && !isSubclassOf(cur.getClass(), "WatchWhileLayout") && hops < 12) {
            chain.add(cur);
            ViewParent p = cur.getParent();
            cur = (p instanceof View pv) ? pv : null;
            hops++;
        }

        // 1. Clamp single-view double padding or same-view padding + margin
        for (int i = 0; i < chain.size() && contentTop >= deadSpaceTrigger; i++) {
            View anc = chain.get(i);
            int pTop = anc.getPaddingTop();
            if (pTop >= Math.round(statusBarH * 1.65f) && pTop <= statusBarH * 3 + Math.round(dpToPx(32f))) {
                int excess = pTop - statusBarH;
                if (contentTop - excess >= safeFloor) {
                    boolean adjH = Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(anc));
                    if (adjH) {
                        ViewGroup.LayoutParams lp = anc.getLayoutParams();
                        if (lp != null && lp.height > excess) {
                            lp.height = Math.max(1, lp.height - excess);
                            anc.setLayoutParams(lp);
                        }
                    }
                    anc.setPadding(anc.getPaddingLeft(), statusBarH, anc.getPaddingRight(), anc.getPaddingBottom());
                    appliedSafePadPx.remove(anc);
                    appliedSafePadAdjustedHeight.remove(anc);
                    passLayoutMutated = true;
                    contentTop -= excess;
                }
            }
            if (contentTop >= deadSpaceTrigger && anc.getPaddingTop() >= minSb
                    && anc.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                    && mlp.topMargin >= minSb && mlp.topMargin <= maxSb
                    && contentTop - mlp.topMargin >= safeFloor) {
                int mTop = mlp.topMargin;
                mlp.topMargin = 0;
                anc.setLayoutParams(mlp);
                passLayoutMutated = true;
                contentTop -= mTop;
            }
        }

        // 2. Clear redundant outer status-bar insets (strictly preserving safeFloor)
        if (contentTop >= deadSpaceTrigger) {
            for (int i = chain.size() - 1; i >= 1 && contentTop >= deadSpaceTrigger; i--) {
                View anc = chain.get(i);
                int pTop = anc.getPaddingTop();
                if (pTop >= minSb && pTop <= maxSb && contentTop - pTop >= safeFloor) {
                    anc.setFitsSystemWindows(false);
                    anc.setPadding(anc.getPaddingLeft(), 0, anc.getPaddingRight(), anc.getPaddingBottom());
                    clearedBrowseTopInsetViews.add(anc);
                    attachClearedInsetGuard(anc, maxSb);
                    passLayoutMutated = true;
                    contentTop -= pTop;
                }
                if (contentTop >= deadSpaceTrigger
                        && anc.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                        && mlp.topMargin >= minSb && mlp.topMargin <= maxSb
                        && contentTop - mlp.topMargin >= safeFloor) {
                    int mTop = mlp.topMargin;
                    mlp.topMargin = 0;
                    anc.setLayoutParams(mlp);
                    clearedBrowseTopInsetViews.add(anc);
                    attachClearedInsetGuard(anc, maxSb);
                    passLayoutMutated = true;
                    contentTop -= mTop;
                }
            }
        }

        // 3. If dead space still remains and targetBar itself was padded by us, revert our appliedSafePadPx
        if (contentTop >= deadSpaceTrigger) {
            Integer appliedObj = appliedSafePadPx.get(targetBar);
            if (appliedObj != null && appliedObj > 0 && contentTop - appliedObj >= safeFloor) {
                boolean adjH = Boolean.TRUE.equals(appliedSafePadAdjustedHeight.get(targetBar));
                revertAppliedSafePaddingOnView(targetBar, appliedObj, adjH);
                appliedSafePadPx.remove(targetBar);
                appliedSafePadAdjustedHeight.remove(targetBar);
            }
        }
    }

    @Nullable
    private static View findFirstVisibleContentLeaf(View view, int depth) {
        if (view == null || depth > 5 || view.getVisibility() != View.VISIBLE) return null;
        if (suppressedTopScrims.contains(view)) return null;
        if (view instanceof TextView || view instanceof ImageView || view instanceof EditText || view instanceof Button) {
            if (view.getWidth() > 0 && view.getHeight() > 0) return view;
            return null;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findFirstVisibleContentLeaf(vg.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean hasActiveVerticalTranslation(View view, View decorView) {
        View cur = view;
        int hops = 0;
        while (cur != null && cur != decorView && hops < 16) {
            if (Math.abs(cur.getTranslationY()) > 1f) {
                return true;
            }
            ViewParent p = cur.getParent();
            cur = (p instanceof View pv) ? pv : null;
            hops++;
        }
        return false;
    }

    private static int readTopInsetInRange(View v, int minSb, int maxSb) {
        int total = 0;
        int pTop = v.getPaddingTop();
        if (pTop >= minSb && pTop <= maxSb) {
            total += pTop;
        }
        if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                && mlp.topMargin >= minSb && mlp.topMargin <= maxSb) {
            total += mlp.topMargin;
        }
        return total;
    }

    @Nullable
    private static EditText findTopSearchEditText(
            View view, @Nullable View playerPage, int screenW, int decorTop, int statusBarH, int depth
    ) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() != View.VISIBLE) return null;
        if (view == playerPage) return null;
        Class<?> cls = view.getClass();
        if (cls.getName().contains("M3NavigationFilter$")) return null;
        if (isSubclassOf(cls, "RecyclerView")) return null;

        if (view instanceof EditText et) {
            if (et.isShown() && et.isLaidOut() && et.getHeight() > 0 && et.getWidth() >= screenW * 0.25f) {
                et.getLocationOnScreen(tmpLoc2);
                int top = tmpLoc2[1] - decorTop;
                if (top >= statusBarH + Math.round(dpToPx(24f))
                        && top <= statusBarH * 4 + Math.round(dpToPx(96f))
                        && isSearchInputBar(et)) {
                    return et;
                }
            }
            return null;
        }

        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                EditText found = findTopSearchEditText(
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
    private static View findTopBarDescendant(ViewGroup root, @Nullable View playerPage, int depth) {
        if (root == null || depth > 3) return null;
        for (int i = 0; i < root.getChildCount(); i++) {
            View ch = root.getChildAt(i);
            if (ch == null || ch == playerPage || ch.getVisibility() != View.VISIBLE) continue;
            Class<?> cls = ch.getClass();
            if (isSubclassOf(cls, "AppBarLayout") || isSubclassOf(cls, "Toolbar")
                    || isSubclassOf(cls, "ActionBarContainer")) {
                return ch;
            }
            String name = getEntryNameLower(ch);
            if (name.equals("toolbar") || name.equals("action_bar") || name.contains("header_bar")) {
                return ch;
            }
            if (ch instanceof ViewGroup vg && !isVerticalScrollableView(vg) && !isSubclassOf(cls, "ViewPager")) {
                View found = findTopBarDescendant(vg, playerPage, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Nullable
    private static ViewGroup findDirectFullHeightScroller(ViewGroup parent, int screenH) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View ch = parent.getChildAt(i);
            if (ch instanceof ViewGroup vg && ch.getVisibility() == View.VISIBLE
                    && ch.getHeight() >= Math.round(screenH * 0.45f)
                    && isVerticalScrollableView(vg)) {
                return vg;
            }
        }
        return null;
    }

    private static boolean isProtectedTopSurface(View view, String resName, int screenW) {
        if (view instanceof TextView || view instanceof EditText || view instanceof Button
                || view instanceof ImageView || view instanceof ProgressBar
                || view instanceof SurfaceView || view instanceof TextureView) {
            return true;
        }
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
                    || resName.contains("toast")) {
                return true;
            }
        }
        if (view instanceof ViewGroup vg && view.getWidth() < Math.round(screenW * 0.96f)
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
            if (c instanceof ViewGroup childVg && containsEditTextShallow(childVg, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSamplesOrFullBleedFeed(View view, String resName) {
        if (resName.contains("sample") || resName.contains("reel") || resName.contains("shorts")) {
            return true;
        }
        String clsName = view.getClass().getName().toLowerCase(Locale.US);
        return clsName.contains("sample") || clsName.contains("reel") || clsName.contains("shorts");
    }

    private static void applyCachedStatusBarScrimMethods(View view, boolean isAppBar, boolean isScrimInsets) {
        ScrimMethodCache methods = getScrimMethods(view.getClass());
        if (methods == null) return;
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
                if (methods.setDrawTopInsetForeground != null) methods.setDrawTopInsetForeground.invoke(view, Boolean.FALSE);
                if (methods.setInsetForeground != null) methods.setInsetForeground.invoke(view, new Object[]{null});
            }
            if (isAppBar) {
                if (methods.setLiftOnScroll != null) methods.setLiftOnScroll.invoke(view, Boolean.FALSE);
                if (methods.setLifted != null) methods.setLifted.invoke(view, Boolean.FALSE);
            }
        } catch (Throwable ignored) {}
    }

    private static void nullDeclaredDrawableFields(View view, String classNeedle) {
        try {
            for (Class<?> c = view.getClass(); c != null && c != ViewGroup.class && c != View.class; c = c.getSuperclass()) {
                if (c.getName().contains(classNeedle)) {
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
        } catch (Throwable ignored) {}
    }

    @Nullable
    private static Object extractCoordinatorBehavior(ViewGroup.LayoutParams lp) {
        try {
            Method getBehavior = lp.getClass().getMethod("getBehavior");
            return getBehavior.invoke(lp);
        } catch (Throwable ignored) {}
        try {
            for (Class<?> c = lp.getClass(); c != null && c != ViewGroup.MarginLayoutParams.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && isSubclassOf(f.getType(), "CoordinatorLayout$Behavior")) {
                        f.setAccessible(true);
                        Object val = f.get(lp);
                        if (val != null) return val;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean isVerticalScrollableView(View view) {
        if (view instanceof ScrollView || view instanceof ListView) return true;
        Class<?> cls = view.getClass();
        if (isSubclassOf(cls, "RecyclerView") || isSubclassOf(cls, "NestedScrollView")) {
            return true;
        }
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
    private static Method findPublicMethod(Class<?> cls, String name, Class<?> paramType) {
        try {
            return cls.getMethod(name, paramType);
        } catch (Throwable ignored) {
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
            int top;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                int sb = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top;
                int dc = insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout()).top;
                top = Math.max(sb, dc);
                if (top <= 0) {
                    top = insets.getInsets(WindowInsets.Type.statusBars()).top;
                }
            } else {
                top = insets.getSystemWindowInsetTop();
            }
            if (top > 0) return top;
        }
        try {
            Resources res = decorView.getResources();
            int resId = res.getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                return res.getDimensionPixelSize(resId);
            }
        } catch (Throwable ignored) {}
        return Math.round(dpToPx(24f));
    }

    private static String getEntryNameLower(View view) {
        int id = view.getId();
        if (id == View.NO_ID) return "";
        String cached = entryNameByIdCache.get(id);
        if (cached != null) return cached;
        String resolved = "";
        try {
            resolved = view.getResources().getResourceEntryName(id).toLowerCase(Locale.US);
        } catch (Throwable ignored) {}
        if (entryNameByIdCache.size() < MAX_ENTRY_NAME_CACHE) {
            entryNameByIdCache.put(id, resolved);
        }
        return resolved;
    }

    @Nullable
    private static Activity resolveActivity(Context context) {
        while (context instanceof ContextWrapper cw) {
            if (cw instanceof Activity act) return act;
            context = cw.getBaseContext();
        }
        return null;
    }

    private static float dpToPx(float dp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, Resources.getSystem().getDisplayMetrics());
    }
}
