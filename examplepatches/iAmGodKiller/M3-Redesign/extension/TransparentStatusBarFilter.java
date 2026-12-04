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
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Standalone runtime hook for YouTube Music's "Transparent status bar" patch.
 *
 * Native Android edge-to-edge architecture:
 * - Preserves REAL WindowInsets throughout the app (never lies with top = 0 at android.R.id.content),
 *   so Now Playing, Lyrics, Up Next, Search, Settings, and pinned Playlist/Podcast Toolbars ALWAYS
 *   keep their exact native top safe area below the status bar clock and camera cutout.
 * - Sets the window edge-to-edge (TRANSPARENT status bar, contrast scrim disabled, DecorView fits
 *   system windows false, cutout always) and silences android.R.id.statusBarBackground on its own
 *   layout pass for zero single-frame black flashes.
 * - Transfers any blocking status-bar-height paddingTop/topMargin on browse containers (never touching
 *   WatchWhileLayout or player_page) directly into the child Toolbar/AppBar's paddingTop so Playlist/
 *   Album/Home hero gradients start seamlessly at y = 0 with zero black status-bar gap.
 * - Distinguishes scrolling browse AppBarLayouts (Home/Explore/Library -> transparent & 100% scroll-away)
 *   from pinned detail Toolbars (Playlist/Podcast/Album/Settings -> stays at y = 0 with paddingTop =
 *   statusBarH and keeps its own native scroll-fade background so scrolled text never bleeds through).
 */
@SuppressWarnings({"unused", "deprecation"})
public final class TransparentStatusBarFilter {

    private static final int MAX_TREE_DEPTH = 24;
    private static final long CALM_RESCAN_INTERVAL_MS = 450L;

    private static volatile boolean idsResolved = false;
    private static int playerPageId = 0;
    private static int pivotBarId = 0;

    private static volatile boolean lifecycleRegistered = false;

    private static final Set<View> hookedDecorViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> hookedSysStatusBgViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Activity> pausedActivities =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static final Map<Window, Long> lastInsetsApplyMs = new WeakHashMap<>();
    private static final Map<View, Integer> lastKnownStatusBarHeight = new WeakHashMap<>();
    private static final Map<View, Long> lastFullScanByDecor = new WeakHashMap<>();
    private static final Map<View, Boolean> dirtyDecorViews = new WeakHashMap<>();

    // Enforced O(k) per frame in OnPreDrawListener so YT Music scroll/theme animations cannot re-darken them
    private static final Set<View> suppressedTopScrims =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> clearedScrollingTopBarBgViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> clearedBrowseTopInsetViews =
            Collections.newSetFromMap(new WeakHashMap<>());

    // Orientation-aware safe top padding tracker: remembers exact px added to paddingTop (+ lp.height if fixed)
    private static final Map<View, Integer> appliedSafePadPx = new WeakHashMap<>();
    private static final Map<View, Boolean> appliedSafePadAdjustedHeight = new WeakHashMap<>();

    // Reflection caches for zero per-frame reflection overhead
    private static final Map<Class<?>, Map<String, Boolean>> classHierarchyCache = new WeakHashMap<>();
    private static final Map<Class<?>, ScrimMethodCache> scrimMethodCache = new WeakHashMap<>();
    private static final ScrimMethodCache NO_SCRIM_METHODS =
            new ScrimMethodCache(null, null, null, null, null, null, null, null, null, null);

    private static final int[] tmpLoc = new int[2];
    private static final int[] tmpLoc2 = new int[2];

    private TransparentStatusBarFilter() {}

    /**
     * Entry point injected by TransparentStatusBarPatch when YouTube Music builds its UI.
     */
    public static void onAttach(@Nullable View anchorView) {
        if (anchorView == null) return;
        try {
            ensureIdsResolved(anchorView.getContext());
            Activity activity = resolveActivity(anchorView.getContext());
            if (activity == null) return;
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
                        attachToActivity(act);
                    } catch (Throwable ignored) {}
                }

                @Override public void onActivityStarted(@NonNull Activity act) {}

                @Override
                public void onActivityResumed(@NonNull Activity act) {
                    try {
                        pausedActivities.remove(act);
                        attachToActivity(act);
                        Window w = act.getWindow();
                        View decor = (w != null) ? w.getDecorView() : null;
                        if (w != null && decor != null && !isSkippedWindow(w)) {
                            applyWindowEdgeToEdge(w, decor, true);
                            dirtyDecorViews.put(decor, Boolean.TRUE);
                            decor.post(() -> {
                                try {
                                    syncTransparentStatusBar(act, w, decor, true);
                                } catch (Throwable ignored) {}
                            });
                        }
                    } catch (Throwable ignored) {}
                }

                @Override
                public void onActivityPaused(@NonNull Activity act) {
                    pausedActivities.add(act);
                }

                @Override public void onActivityStopped(@NonNull Activity act) {}
                @Override public void onActivitySaveInstanceState(@NonNull Activity act, @NonNull Bundle outState) {}

                @Override
                public void onActivityDestroyed(@NonNull Activity act) {
                    pausedActivities.remove(act);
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
                || name.contains("license")
                || name.contains("legal")
                || name.contains("account")
                || name.contains("signin")
                || name.contains("auth");
    }

    private static void attachToActivity(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (isSkippedWindow(window)) return;
        final View decorView = window.getDecorView();
        if (decorView == null) return;

        ensureIdsResolved(activity);
        applyWindowEdgeToEdge(window, decorView, true);

        if (!hookedDecorViews.add(decorView)) {
            return;
        }

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final WeakReference<Window> winRef = new WeakReference<>(window);

        decorView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || pausedActivities.contains(act)) return;
            try {
                dirtyDecorViews.put(decorView, Boolean.TRUE);
                syncTransparentStatusBar(act, win, decorView, true);
            } catch (Throwable ignored) {}
        });

        decorView.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
            if (!hasFocus) return;
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null) return;
            try {
                applyWindowEdgeToEdge(win, decorView, true);
                dirtyDecorViews.put(decorView, Boolean.TRUE);
                syncTransparentStatusBar(act, win, decorView, true);
            } catch (Throwable ignored) {}
        });

        decorView.getViewTreeObserver().addOnPreDrawListener(() -> {
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null || pausedActivities.contains(act)) return true;
            try {
                syncTransparentStatusBar(act, win, decorView, false);
            } catch (Throwable ignored) {}
            return true;
        });

        decorView.post(() -> {
            Activity act = actRef.get();
            Window win = winRef.get();
            if (act == null || win == null) return;
            try {
                applyWindowEdgeToEdge(win, decorView, true);
                syncTransparentStatusBar(act, win, decorView, true);
            } catch (Throwable ignored) {}
        });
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
                dirtyDecorViews.put(decorView, Boolean.TRUE);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && window.isStatusBarContrastEnforced()) {
                window.setStatusBarContrastEnforced(false);
            }

            boolean decorStillPushesTop = forceInsets;
            View contentView = decorView.findViewById(android.R.id.content);
            if (!decorStillPushesTop && contentView != null && decorView.isAttachedToWindow()) {
                decorView.getLocationOnScreen(tmpLoc);
                contentView.getLocationOnScreen(tmpLoc2);
                if (tmpLoc2[1] - tmpLoc[1] > 2) {
                    decorStillPushesTop = true;
                }
            }
            if (!decorStillPushesTop && decorView instanceof ViewGroup dvg && dvg.getChildCount() > 0) {
                View first = dvg.getChildAt(0);
                if (first != null && first.getId() != android.R.id.statusBarBackground
                        && first.getId() != android.R.id.navigationBarBackground) {
                    if (first.getTop() > 2 || first.getPaddingTop() > 2) {
                        decorStillPushesTop = true;
                    } else if (first.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                            && mlp.topMargin > 2) {
                        decorStillPushesTop = true;
                    }
                }
            }

            if (decorStillPushesTop) {
                long now = SystemClock.uptimeMillis();
                Long lastMs = lastInsetsApplyMs.get(window);
                if (lastMs == null || (now - lastMs) >= 300L) {
                    lastInsetsApplyMs.put(window, now);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        window.setDecorFitsSystemWindows(false);
                    }
                    int flags = decorView.getSystemUiVisibility();
                    int want = flags
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                    if (want != flags) {
                        decorView.setSystemUiVisibility(want);
                    }
                    if (decorView.isAttachedToWindow()) {
                        decorView.requestApplyInsets();
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void syncTransparentStatusBar(
            Activity activity, Window window, View decorView, boolean forceScan
    ) {
        if (activity.isFinishing() || activity.isDestroyed() || !decorView.isAttachedToWindow()) {
            return;
        }

        // Fast O(1)/O(k) per-frame enforcement (zero allocations, smooth at 120Hz)
        applyWindowEdgeToEdge(window, decorView, false);
        suppressDecorStatusBarOverlays(window, decorView);
        enforceTrackedViewsPerFrame();

        boolean isDirty = Boolean.TRUE.equals(dirtyDecorViews.get(decorView));
        long now = SystemClock.uptimeMillis();
        Long lastScan = lastFullScanByDecor.get(decorView);
        if (!forceScan && !isDirty && lastScan != null && (now - lastScan) < CALM_RESCAN_INTERVAL_MS) {
            return;
        }
        dirtyDecorViews.put(decorView, Boolean.FALSE);
        lastFullScanByDecor.put(decorView, now);

        int screenW = decorView.getWidth() > 0
                ? decorView.getWidth()
                : Resources.getSystem().getDisplayMetrics().widthPixels;
        int screenH = decorView.getHeight() > 0
                ? decorView.getHeight()
                : Resources.getSystem().getDisplayMetrics().heightPixels;
        if (screenW <= 0 || screenH <= 0) return;

        int statusBarH = resolveLiveStatusBarHeight(decorView);
        if (statusBarH <= 0) return;

        Integer prevSbH = lastKnownStatusBarHeight.put(decorView, statusBarH);
        if (prevSbH != null && prevSbH != statusBarH) {
            reconcileAppliedSafePaddingOnRotation(statusBarH);
        }

        decorView.getLocationOnScreen(tmpLoc);
        int decorTop = tmpLoc[1];

        View playerPage = (playerPageId != 0) ? decorView.findViewById(playerPageId) : null;
        View pivotBar = (pivotBarId != 0) ? decorView.findViewById(pivotBarId) : null;
        boolean settingsLike = isSettingsLikeActivity(activity);

        // 1. Clear system top-inset padding/margin ONLY on mContentRoot -> android.R.id.content -> DecorView
        //    (never blindly clears WatchWhileLayout or player_page, so Now Playing & Lyrics stay 100% native!)
        clearSystemContentFrameTopInsets(decorView, statusBarH);

        // 2. Walk the browse UI tree (skipping player_page & pivot_bar):
        //    - Clear canvas status bar scrims (CoordinatorLayout, AppBarLayout, CollapsingToolbarLayout, etc.)
        //    - Transfer blocking status-bar paddingTop/topMargin on browse containers into Toolbar/AppBar paddingTop
        //    - Make scrolling browse AppBars (Home/Library/Explore) transparent & 100% scrollable past y = 0
        //    - Keep pinned detail Toolbars (Playlist/Podcast/Album/Settings) at y = 0 with paddingTop = statusBarH
        //      and preserve their native scroll-fade background so scrolled text never bleeds through the title.
        processBrowseTreeRecursive(
                decorView, decorView, playerPage, pivotBar,
                screenW, screenH, decorTop, statusBarH,
                settingsLike, false, false, 0
        );
    }

    private static void reconcileAppliedSafePaddingOnRotation(int newStatusBarH) {
        if (appliedSafePadPx.isEmpty()) return;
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

    private static void suppressDecorStatusBarOverlays(final Window window, final View decorView) {
        View sysStatusBg = decorView.findViewById(android.R.id.statusBarBackground);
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
        if (!(decorView instanceof ViewGroup dvg)) return;
        int statusBarH = resolveLiveStatusBarHeight(decorView);
        int maxGuardH = statusBarH + Math.round(dpToPx(28f));
        View contentView = decorView.findViewById(android.R.id.content);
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

    private static void enforceTrackedViewsPerFrame() {
        if (!suppressedTopScrims.isEmpty()) {
            for (View v : suppressedTopScrims) {
                if (v == null) continue;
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
                if (v.getId() == android.R.id.statusBarBackground && v.getVisibility() != View.INVISIBLE) {
                    v.setVisibility(View.INVISIBLE);
                }
            }
        }
        if (!clearedScrollingTopBarBgViews.isEmpty()) {
            for (View v : clearedScrollingTopBarBgViews) {
                if (v == null) continue;
                Drawable bg = v.getBackground();
                if (bg != null && (!(bg instanceof ColorDrawable cd) || cd.getColor() != Color.TRANSPARENT)) {
                    v.setBackgroundColor(Color.TRANSPARENT);
                }
                if (v.getForeground() != null) {
                    v.setForeground(null);
                }
                if (v.getElevation() > 0f) {
                    v.setElevation(0f);
                }
            }
        }
        if (!clearedBrowseTopInsetViews.isEmpty()) {
            for (View v : clearedBrowseTopInsetViews) {
                if (v == null) continue;
                if (v.getPaddingTop() != 0) {
                    v.setPadding(v.getPaddingLeft(), 0, v.getPaddingRight(), v.getPaddingBottom());
                }
                if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp && mlp.topMargin > 0) {
                    mlp.topMargin = 0;
                    v.setLayoutParams(mlp);
                }
            }
        }
    }

    private static void clearSystemContentFrameTopInsets(View decorView, int statusBarH) {
        int maxTol = statusBarH + Math.round(dpToPx(20f));
        View contentView = decorView.findViewById(android.R.id.content);
        if (contentView != null) {
            View cur = contentView;
            int hops = 0;
            while (cur != null && cur != decorView && hops < 6) {
                clearTopInsetOnContainer(cur, maxTol);
                unclipContainer(cur, false);
                ViewParent p = cur.getParent();
                cur = (p instanceof View pv) ? pv : null;
                hops++;
            }
        }
        clearTopInsetOnContainer(decorView, maxTol);
    }

    private static boolean clearTopInsetOnContainer(View view, int maxTol) {
        boolean changed = false;
        int padTop = view.getPaddingTop();
        if (padTop > 0 && padTop <= maxTol) {
            view.setFitsSystemWindows(false);
            view.setPadding(view.getPaddingLeft(), 0, view.getPaddingRight(), view.getPaddingBottom());
            clearedBrowseTopInsetViews.add(view);
            changed = true;
        }
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                && mlp.topMargin > 0 && mlp.topMargin <= maxTol) {
            mlp.topMargin = 0;
            view.setLayoutParams(mlp);
            clearedBrowseTopInsetViews.add(view);
            changed = true;
        }
        return changed;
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
     */
    private static void ensureSafeTopPaddingOnce(View target, int paddingToAdd, int statusBarH) {
        if (target == null || paddingToAdd <= 0) return;

        // If target is an AppBarLayout, pad its first visible child (Toolbar) so totalScrollRange stays 100%
        View padTarget = target;
        if (target instanceof ViewGroup vg && isSubclassOf(vg.getClass(), "AppBarLayout")) {
            View first = findFirstVisibleChild(vg);
            if (first != null && !isCollapsingToolbar(first)) {
                padTarget = first;
            }
        }

        if (appliedSafePadPx.containsKey(padTarget)) return;

        int existingTop = padTarget.getPaddingTop();
        int existingMargin = (padTarget.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp)
                ? mlp.topMargin : 0;
        if (existingTop >= statusBarH / 2 || existingMargin >= statusBarH / 2) {
            appliedSafePadPx.put(padTarget, 0);
            return;
        }

        boolean adjustedHeight = false;
        ViewGroup.LayoutParams lp = padTarget.getLayoutParams();
        if (lp != null && lp.height > 0) {
            lp.height += paddingToAdd;
            padTarget.setLayoutParams(lp);
            adjustedHeight = true;
        }
        padTarget.setPadding(
                padTarget.getPaddingLeft(),
                padTarget.getPaddingTop() + paddingToAdd,
                padTarget.getPaddingRight(),
                padTarget.getPaddingBottom()
        );
        if (padTarget instanceof ViewGroup vg) {
            vg.setClipToPadding(false);
        }
        appliedSafePadPx.put(padTarget, paddingToAdd);
        appliedSafePadAdjustedHeight.put(padTarget, adjustedHeight);
    }

    /**
     * Converts a status-bar-sized topMargin on a pinned Toolbar/AppBar into paddingTop so its
     * background covers y = 0..statusBarH seamlessly while its icons remain in the exact same spot.
     */
    private static void convertTopMarginToPadding(View topBar, int statusBarH) {
        if (!(topBar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp)) return;
        int minSb = Math.max(8, statusBarH - Math.round(dpToPx(10f)));
        int maxSb = statusBarH + Math.round(dpToPx(20f));
        if (mlp.topMargin >= minSb && mlp.topMargin <= maxSb) {
            int shifted = mlp.topMargin;
            mlp.topMargin = 0;
            boolean adjustedHeight = false;
            if (mlp.height > 0) {
                mlp.height += shifted;
                adjustedHeight = true;
            }
            topBar.setLayoutParams(mlp);
            topBar.setPadding(
                    topBar.getPaddingLeft(),
                    topBar.getPaddingTop() + shifted,
                    topBar.getPaddingRight(),
                    topBar.getPaddingBottom()
            );
            if (topBar instanceof ViewGroup vg) {
                vg.setClipToPadding(false);
            }
            appliedSafePadPx.put(topBar, shifted);
            appliedSafePadAdjustedHeight.put(topBar, adjustedHeight);
        }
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
            int depth
    ) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() == View.GONE) return;
        if (view == playerPage || view == pivotBar) return;

        Class<?> cls = view.getClass();
        String clsName = cls.getName();
        if (clsName.contains("M3NavigationFilter$")) return;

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
                    handleStatusBarSpacerOrScrim(view, statusBarH);
                    return;
                }
            }
        }

        if (!(view instanceof ViewGroup vg)) return;

        boolean isWatchWhile = isSubclassOf(cls, "WatchWhileLayout");
        boolean isCoordinator = isSubclassOf(cls, "CoordinatorLayout");
        boolean isAppBar = isSubclassOf(cls, "AppBarLayout");
        boolean isCollapsing = isCollapsingToolbar(vg);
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

        // 3. Handle AppBarLayout & Toolbar
        if (isAppBar && vg.isShown() && w >= screenW * 0.80f && h > 0) {
            vg.getLocationOnScreen(tmpLoc2);
            int vTop = tmpLoc2[1] - decorTop;
            if (vTop <= statusBarH + Math.round(dpToPx(64f))) {
                handleAppBarLayout(vg, statusBarH, settingsLike);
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
                convertTopMarginToPadding(vg, statusBarH);
                unclipContainer(vg, false);
            }
        }

        // 4. Transfer blocking status-bar paddingTop/topMargin on full-screen browse containers
        //    (NEVER touches WatchWhileLayout itself or player_page so Now Playing & Lyrics stay 100% native!)
        if (!isWatchWhile && vg != decorView && vg.getId() != android.R.id.content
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
                        if (!nextFullBleed && !settingsLike) {
                            ensureSafeTopPaddingOnce(vg, shifted, statusBarH);
                        }
                    }
                    if (nextFullBleed && vg.getPaddingTop() >= minSb && vg.getPaddingTop() <= maxSb) {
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
                            ensureSafeTopPaddingOnce(topBarChild, blockingInset, statusBarH);
                            clearTopInsetOnContainer(vg, maxSb);
                            unclipContainer(vg, true);
                        } else if (nextFullBleed) {
                            clearTopInsetOnContainer(vg, maxSb);
                            unclipContainer(vg, true);
                        } else if (!settingsLike) {
                            ViewGroup scrollerChild = findDirectFullHeightScroller(vg, screenH);
                            if (scrollerChild != null) {
                                ensureSafeTopPaddingOnce(scrollerChild, blockingInset, statusBarH);
                                unclipContainer(scrollerChild, false);
                                clearTopInsetOnContainer(vg, maxSb);
                                unclipContainer(vg, true);
                            } else if (isCoordinator) {
                                clearTopInsetOnContainer(vg, maxSb);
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

        for (int i = 0; i < vg.getChildCount(); i++) {
            processBrowseTreeRecursive(
                    vg.getChildAt(i), decorView, playerPage, pivotBar,
                    screenW, screenH, decorTop, statusBarH,
                    settingsLike, nextFullBleed, isScrollable, depth + 1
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
    private static void handleStatusBarSpacerOrScrim(View spacer, int statusBarH) {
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
                if (topBar != null) {
                    ensureSafeTopPaddingOnce(topBar, spacerH, statusBarH);
                } else if (isVerticalLinear) {
                    int idx = parentVg.indexOfChild(spacer);
                    for (int i = idx + 1; i < parentVg.getChildCount(); i++) {
                        View c = parentVg.getChildAt(i);
                        if (c != null && c.getVisibility() == View.VISIBLE) {
                            ensureSafeTopPaddingOnce(c, spacerH, statusBarH);
                            break;
                        }
                    }
                }
                spacer.setVisibility(View.GONE);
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
    private static void handleAppBarLayout(ViewGroup appBar, int statusBarH, boolean settingsLike) {
        unclipContainer(appBar, false);
        convertTopMarginToPadding(appBar, statusBarH);

        boolean hasCollapsingChild = hasDirectCollapsingToolbarChild(appBar);
        boolean isScrollingBrowseBar = !settingsLike
                && !hasCollapsingChild
                && appBar.getHeight() <= statusBarH + Math.round(dpToPx(150f))
                && hasCoordinatorScrollingSibling(appBar)
                && hasAnyScrollableAppBarChild(appBar);

        // Move AppBarLayout's own paddingTop into its first visible non-Collapsing child's paddingTop
        // (NEVER topMargin!) so hero/toolbar backgrounds stay anchored at y = 0 while icons stay below statusBarH.
        int abPadTop = appBar.getPaddingTop();
        if (abPadTop > 0) {
            View firstVisible = findFirstVisibleChild(appBar);
            appBar.setFitsSystemWindows(false);
            appBar.setPadding(appBar.getPaddingLeft(), 0, appBar.getPaddingRight(), appBar.getPaddingBottom());
            if (firstVisible != null && !isCollapsingToolbar(firstVisible)) {
                ensureSafeTopPaddingOnce(firstVisible, abPadTop, statusBarH);
            }
        }

        if (!isScrollingBrowseBar) {
            // Pinned detail / collapsing hero AppBarLayout (Playlist / Podcast / Album / Settings):
            // Only clear status-bar-specific scrims (already done above) and ensure its Toolbar child
            // has safe top padding when at y = 0, preserving its native scroll-fade background.
            for (int i = 0; i < appBar.getChildCount(); i++) {
                View child = appBar.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                String resName = getEntryNameLower(child);
                if (resName.contains("status_bar") || resName.contains("statusbar")) {
                    suppressScrimView(child, false);
                } else if (isSubclassOf(child.getClass(), "Toolbar")) {
                    convertTopMarginToPadding(child, statusBarH);
                }
            }
            return;
        }

        // Scrolling browse AppBarLayout (Home / Explore / Library):
        clearScrollingTopBarBackground(appBar);

        for (int i = 0; i < appBar.getChildCount(); i++) {
            View child = appBar.getChildAt(i);
            if (child == null) continue;
            String resName = getEntryNameLower(child);
            boolean isPureSpacer = resName.contains("status_bar")
                    || (!(child instanceof ViewGroup) && !(child instanceof TextView) && !(child instanceof ImageView)
                    && child.getHeight() > 0 && child.getHeight() <= statusBarH + Math.round(dpToPx(16f)));
            if (isPureSpacer) {
                suppressScrimView(child, false);
            } else if (!isProtectedTopSurface(child, resName, appBar.getWidth())) {
                clearScrollingTopBarBackground(child);
            }
            if (child.getMinimumHeight() > 0) {
                child.setMinimumHeight(0);
            }
            ensureAppBarChildFullyScrollable(child);
        }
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
    private static View findFirstVisibleChild(ViewGroup vg) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE) return c;
        }
        return null;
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
            if (methods.setStatusBarBackground != null) methods.setStatusBarBackground.invoke(view, new Object[]{null});
            if (methods.setStatusBarBackgroundColor != null) methods.setStatusBarBackgroundColor.invoke(view, Color.TRANSPARENT);
            if (methods.setStatusBarForeground != null) methods.setStatusBarForeground.invoke(view, new Object[]{null});
            if (methods.setStatusBarForegroundColor != null) methods.setStatusBarForegroundColor.invoke(view, Color.TRANSPARENT);
            if (methods.setStatusBarScrim != null) methods.setStatusBarScrim.invoke(view, new Object[]{null});
            if (methods.setStatusBarScrimColor != null) methods.setStatusBarScrimColor.invoke(view, Color.TRANSPARENT);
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
                    for (Field f : c.getDeclaredFields()) {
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
        try {
            return view.getResources().getResourceEntryName(id).toLowerCase(Locale.US);
        } catch (Throwable ignored) {
            return "";
        }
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
