package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.res.Resources;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

import app.morphe.extension.shared.Logger;

/**
 * App-wide scrolling toolbar helper ("Scroll away home toolbar" patch) and shared
 * AppBarLayout / PivotBar lookup utilities.
 *
 * Engineered to eliminate stuck toolbars on YouTube v21.49+:
 * - Resolves R8-obfuscated AppBarLayout$LayoutParams scrollFlags reliably even when multiple
 *   int fields exist.
 * - Mutates scrollFlags in-place without forcing mid-scroll CoordinatorLayout requestLayout()
 *   thrashing.
 * - Expands collapsed AppBarLayouts when entering Search, switching tabs, or disabling the toggle
 *   so the toolbar never gets stuck off-screen.
 */
final class YouTubeScrollToolbarHelper {

    private static final int SCROLL_FLAG_SCROLL = 0x1;
    private static final int SCROLL_FLAG_ENTER_ALWAYS = 0x4;
    private static final int SCROLL_FLAG_SNAP = 0x10;
    private static final int VALID_SCROLL_FLAGS_MASK = 0x3F;
    private static final long APPBAR_UPDATE_DEBOUNCE_MS = 120L;
    private static final long REQUEST_LAYOUT_COOLDOWN_MS = 250L;
    private static final long PINNED_ZERO_CHECK_INTERVAL_MS = 450L;
    private static final int MAX_REQUEST_LAYOUTS_PER_TAB = 6;

    private static final HashMap<Class<?>, ScrollFlagsAccessor> SCROLL_FLAGS_CACHE = new HashMap<>();
    private static final ScrollFlagsAccessor NO_ACCESSOR = new ScrollFlagsAccessor(null, null, null);
    private static final HashMap<Class<?>, Method> SET_EXPANDED_CACHE = new HashMap<>();
    private static final HashMap<Class<?>, Method> TOTAL_SCROLL_RANGE_CACHE = new HashMap<>();
    private static final Method NO_METHOD;
    private static volatile String lastDebugSignature = "";

    private static void logDebugOnce(String sig, String msg) {
        if (!sig.equals(lastDebugSignature)) {
            lastDebugSignature = sig;
            Logger.printDebug(() -> "[ScrollToolbar] " + msg);
        }
    }

    static {
        Method sentinel = null;
        try {
            sentinel = Object.class.getMethod("toString");
        } catch (NoSuchMethodException ex) {
            Logger.printDebug(() -> "NoSuchMethod sentinel init: " + ex.getMessage());
        }
        NO_METHOD = sentinel;
    }

    private YouTubeScrollToolbarHelper() {
    }

    private static boolean isActive() {
        return YouTubeFullscreenFilter.homeScrollToolbarEnabled
                && YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get();
    }

    static final class AppBarHook {
        final View.OnLayoutChangeListener layoutListener;
        final Runnable syncTask;
        boolean pendingLayoutRefresh = false;
        boolean lastShouldScrollAway = true;
        int lastChildCount = -1;
        int lastRangeFixHeight = -1;
        int lastRangeFixChildCount = -1;
        long lastRequestLayoutMs = 0L;
        long lastPinnedCheckMs = 0L;
        int requestLayoutCount = 0;

        AppBarHook(View.OnLayoutChangeListener layoutListener, Runnable syncTask) {
            this.layoutListener = layoutListener;
            this.syncTask = syncTask;
        }
    }

    static void refreshFromSettings() {
        YouTubeFullscreenFilter.MAIN_HANDLER.post(() -> {
            try {
                Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                YouTubeFullscreenFilter.ActivityState state = YouTubeFullscreenFilter.getState(act);
                if (!isActive()) {
                    restoreAllAppBars(state);
                    detachAllAppBarListeners(state);
                    return;
                }
                attachAndSyncAllAppBars(act, state);
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeScrollToolbarHelper.refreshFromSettings failure", ex);
            }
        });
    }

    static void onTabSwitched(Activity activity, YouTubeFullscreenFilter.ActivityState state) {
        if (!isActive() || activity == null || state == null) {
            return;
        }
        try {
            ArrayList<ViewGroup> bars = new ArrayList<>(state.hookedAppBars.keySet());
            for (int i = 0; i < bars.size(); i++) {
                ViewGroup bar = bars.get(i);
                AppBarHook hook = state.hookedAppBars.get(bar);
                if (hook != null) {
                    hook.requestLayoutCount = 0;
                    hook.lastRequestLayoutMs = 0L;
                }
                if (bar != null && bar.isAttachedToWindow() && bar.isShown() && bar.getTop() < 0) {
                    expandAppBar(bar);
                }
            }
            attachAndSyncAllAppBars(activity, state);
        } catch (Exception ex) {
            Logger.printDebug(() -> "onTabSwitched failed: " + ex.getMessage());
        }
    }

    private static void restoreAllAppBars(YouTubeFullscreenFilter.ActivityState state) {
        if (state == null) {
            return;
        }
        try {
            ArrayList<ViewGroup> bars = new ArrayList<>(state.hookedAppBars.keySet());
            for (int i = 0; i < bars.size(); i++) {
                ViewGroup bar = bars.get(i);
                if (bar == null || !bar.isAttachedToWindow()) {
                    continue;
                }
                boolean modified = false;
                for (int c = 0; c < bar.getChildCount(); c++) {
                    View child = bar.getChildAt(c);
                    if (child == null) continue;
                    Integer orig = state.originalScrollFlags.get(child);
                    if (orig == null) continue;
                    ViewGroup.LayoutParams lp = child.getLayoutParams();
                    if (lp == null) continue;
                    ScrollFlagsAccessor accessor = getScrollFlagsAccessor(bar, lp);
                    if (accessor != null && accessor.isValid()) {
                        try {
                            if (accessor.get(lp) != orig) {
                                accessor.set(lp, orig);
                                modified = true;
                            }
                        } catch (Exception ex) {
                            Logger.printDebug(() -> "restore scrollFlags failed: " + ex.getMessage());
                        }
                    }
                }
                if (bar.getTop() < 0) {
                    expandAppBar(bar);
                }
                if (modified) {
                    bar.requestLayout();
                }
            }
            state.originalScrollFlags.clear();
        } catch (Exception ex) {
            Logger.printDebug(() -> "restoreAllAppBars failed: " + ex.getMessage());
        }
    }

    static void detachAllAppBarListeners(YouTubeFullscreenFilter.ActivityState state) {
        if (state == null) {
            return;
        }
        try {
            ArrayList<ViewGroup> bars = new ArrayList<>(state.hookedAppBars.keySet());
            for (int i = 0; i < bars.size(); i++) {
                ViewGroup bar = bars.get(i);
                AppBarHook hook = state.hookedAppBars.get(bar);
                if (bar != null && hook != null) {
                    try {
                        bar.removeOnLayoutChangeListener(hook.layoutListener);
                        bar.removeCallbacks(hook.syncTask);
                    } catch (Exception ex) {
                        Logger.printDebug(() -> "detach AppBar listener failed: " + ex.getMessage());
                    }
                }
            }
            state.hookedAppBars.clear();
        } catch (Exception ex) {
            Logger.printDebug(() -> "detachAllAppBarListeners failed: " + ex.getMessage());
        }
    }

    static void detachPaneListener(YouTubeFullscreenFilter.ActivityState state) {
        if (state == null) {
            return;
        }
        try {
            View pane = state.cachedPaneContainerRef.get();
            if (pane != null) {
                if (state.paneLayoutChangeListener != null) {
                    pane.removeOnLayoutChangeListener(state.paneLayoutChangeListener);
                }
                if (state.panePrimarySync != null) {
                    pane.removeCallbacks(state.panePrimarySync);
                }
                if (state.paneSecondarySync != null) {
                    pane.removeCallbacks(state.paneSecondarySync);
                }
            }
            state.cachedPaneContainerRef = new WeakReference<>(null);
            state.lastScrollPaneTopChildRef = new WeakReference<>(null);
            state.lastScrollPaneChildCount = -1;
            state.lastScrollPaneVisMask = 0;
            state.pendingPaneTabSwitch = false;
        } catch (Exception ex) {
            Logger.printDebug(() -> "detachPaneListener failed: " + ex.getMessage());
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

    private static int computeChildVisibilityMask(ViewGroup vg) {
        int mask = 0;
        int limit = Math.min(vg.getChildCount(), 31);
        for (int i = 0; i < limit; i++) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE) {
                mask |= (1 << i);
            }
        }
        return mask;
    }

    static void ensurePaneContainerHooked(
            Activity activity,
            View searchRoot,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (YouTubeFullscreenFilter.paneFragmentContainerId == 0 || searchRoot == null) {
            return;
        }
        View existing = state.cachedPaneContainerRef.get();
        if (existing != null && existing.isAttachedToWindow()) {
            return;
        }
        detachPaneListener(state);

        View pane = searchRoot.findViewById(YouTubeFullscreenFilter.paneFragmentContainerId);
        if (pane == null) {
            return;
        }

        WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.panePrimarySync = () -> {
            Activity act = actRef.get();
            boolean tabSwitch = state.pendingPaneTabSwitch;
            state.pendingPaneTabSwitch = false;
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                if (YouTubeFullscreenFilter.transparentStatusBarEnabled
                        && YouTubeAddonSettings.TSB_ENABLED.get()
                        && !YouTubeFullscreenFilter.isFullscreenBlackBarActive(act)) {
                    Window w = act.getWindow();
                    View decor = w != null ? w.getDecorView() : null;
                    if (decor != null) {
                        state.tsbLayoutDirty = true;
                        YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(act, decor, state);
                    }
                }
                if (isActive()) {
                    if (tabSwitch) {
                        onTabSwitched(act, state);
                    } else {
                        attachAndSyncAllAppBars(act, state);
                    }
                }
            }
        };
        state.paneSecondarySync = () -> {
            Activity act = actRef.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                if (YouTubeFullscreenFilter.transparentStatusBarEnabled
                        && YouTubeAddonSettings.TSB_ENABLED.get()
                        && !YouTubeFullscreenFilter.isFullscreenBlackBarActive(act)) {
                    Window w = act.getWindow();
                    View decor = w != null ? w.getDecorView() : null;
                    if (decor != null) {
                        YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(act, decor, state);
                    }
                }
                if (isActive()) {
                    attachAndSyncAllAppBars(act, state);
                }
            }
        };
        state.paneLayoutChangeListener = (v, l, t, r, b, ol, ot, or, ob) -> {
            // ONLY detect real tab/fragment switches (child count, top visible child, or visibility
            // mask changes on tablet NavigationRail). NEVER trigger on pane bounds/size changes here:
            // window/orientation resizes are handled by decorResizeListener, whereas AppBarLayout
            // scrolling shifts/resizes pane_fragment_container on every scroll frame!
            if (!(v instanceof ViewGroup)) {
                return;
            }
            ViewGroup vg = (ViewGroup) v;
            int cnt = vg.getChildCount();
            View topVisible = findTopVisibleChild(vg);
            int visMask = computeChildVisibilityMask(vg);
            if (cnt == state.lastScrollPaneChildCount
                    && topVisible == state.lastScrollPaneTopChildRef.get()
                    && visMask == state.lastScrollPaneVisMask) {
                return;
            }
            state.lastScrollPaneChildCount = cnt;
            state.lastScrollPaneTopChildRef = new WeakReference<>(topVisible);
            state.lastScrollPaneVisMask = visMask;
            state.pendingPaneTabSwitch = true;
            final int loggedCnt = cnt;
            final int loggedMask = visMask;
            Logger.printDebug(() -> "ScrollToolbar pane tab change cnt=" + loggedCnt + " mask=" + loggedMask);
            if (state.panePrimarySync != null) {
                v.removeCallbacks(state.panePrimarySync);
                v.postDelayed(state.panePrimarySync, 80L);
            }
            if (state.paneSecondarySync != null) {
                v.removeCallbacks(state.paneSecondarySync);
                v.postDelayed(state.paneSecondarySync, 320L);
            }
        };
        if (pane instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) pane;
            state.lastScrollPaneChildCount = vg.getChildCount();
            state.lastScrollPaneTopChildRef = new WeakReference<>(findTopVisibleChild(vg));
            state.lastScrollPaneVisMask = computeChildVisibilityMask(vg);
        }
        pane.addOnLayoutChangeListener(state.paneLayoutChangeListener);
        state.cachedPaneContainerRef = new WeakReference<>(pane);
    }

    static void syncDiscoveredAppBar(
            Activity activity,
            YouTubeFullscreenFilter.ActivityState state,
            ViewGroup appBar
    ) {
        if (!isActive() || activity == null || state == null || appBar == null) {
            return;
        }
        if (state.hookedAppBars.containsKey(appBar)) {
            return;
        }
        WeakReference<Activity> actRef = new WeakReference<>(activity);
        YouTubeFullscreenFilter.MAIN_HANDLER.post(() -> {
            Activity act = actRef.get();
            if (isActive() && act != null && !act.isFinishing() && !act.isDestroyed()) {
                attachAndSyncAllAppBars(act, state);
            }
        });
    }

    static boolean attachAndSyncAllAppBars(
            Activity activity,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (!isActive() || activity == null || state == null) {
            return false;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return false;
        }
        View content = window.findViewById(android.R.id.content);
        View decor = window.getDecorView();
        View searchRoot = content != null ? content : decor;
        if (searchRoot == null) {
            return false;
        }

        ensurePaneContainerHooked(activity, searchRoot, state);

        ArrayList<ViewGroup> appBars = new ArrayList<>(4);
        collectAppBarLayouts(searchRoot, appBars);
        if (appBars.isEmpty()) {
            logDebugOnce("no_appbars", "No AppBarLayouts found under searchRoot=" + searchRoot.getClass().getSimpleName());
            return false;
        }

        // Prune detached AppBarLayouts from previous screens/fragments.
        try {
            ArrayList<ViewGroup> known = new ArrayList<>(state.hookedAppBars.keySet());
            for (int i = 0; i < known.size(); i++) {
                ViewGroup prev = known.get(i);
                if (prev == null || !prev.isAttachedToWindow()) {
                    AppBarHook hook = state.hookedAppBars.remove(prev);
                    if (prev != null && hook != null) {
                        prev.removeOnLayoutChangeListener(hook.layoutListener);
                        prev.removeCallbacks(hook.syncTask);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "prune detached AppBars failed: " + ex.getMessage());
        }

        WeakReference<Activity> actRef = new WeakReference<>(activity);
        for (int i = 0; i < appBars.size(); i++) {
            ViewGroup appBar = appBars.get(i);
            if (appBar == null || !appBar.isAttachedToWindow()) {
                continue;
            }
            if (!state.hookedAppBars.containsKey(appBar)) {
                WeakReference<ViewGroup> barRef = new WeakReference<>(appBar);
                Runnable syncTask = () -> {
                    Activity act = actRef.get();
                    ViewGroup bar = barRef.get();
                    if (!isActive() || act == null || act.isFinishing() || act.isDestroyed()) {
                        return;
                    }
                    if (bar != null && bar.isAttachedToWindow() && bar.isShown()) {
                        updateAppBarScrollFlags(bar, state, bar.getTop() >= 0);
                    }
                };
                View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or, ob) -> {
                    // Strictly zero work while translating vertically (t != ot).
                    if (t != ot || !(v instanceof ViewGroup)) {
                        return;
                    }
                    ViewGroup vg = (ViewGroup) v;
                    AppBarHook h = state.hookedAppBars.get(vg);
                    if (h == null) {
                        return;
                    }
                    boolean childCountChanged = vg.getChildCount() != h.lastChildCount;
                    if (childCountChanged) {
                        h.requestLayoutCount = 0;
                        h.lastRequestLayoutMs = 0L;
                    }
                    if (t < 0 && !childCountChanged) {
                        return;
                    }
                    boolean needsOneShotAtRest = h.pendingLayoutRefresh && (b - t) > 0;
                    boolean rePinnedToZero = false;
                    if (!childCountChanged && !needsOneShotAtRest && (b - t) > 0
                            && h.requestLayoutCount < MAX_REQUEST_LAYOUTS_PER_TAB) {
                        long now = SystemClock.uptimeMillis();
                        if ((now - h.lastPinnedCheckMs) >= PINNED_ZERO_CHECK_INTERVAL_MS) {
                            h.lastPinnedCheckMs = now;
                            rePinnedToZero = isPrimaryChildPinnedToZero(vg, h);
                        }
                    }
                    if (!childCountChanged && !needsOneShotAtRest && !rePinnedToZero) {
                        return;
                    }
                    v.removeCallbacks(syncTask);
                    v.postDelayed(syncTask, APPBAR_UPDATE_DEBOUNCE_MS);
                };
                AppBarHook newHook = new AppBarHook(listener, syncTask);
                newHook.lastChildCount = appBar.getChildCount();
                if (!appBar.isShown()) {
                    newHook.pendingLayoutRefresh = true;
                }
                appBar.addOnLayoutChangeListener(listener);
                state.hookedAppBars.put(appBar, newHook);
            }

            if (appBar.isShown()) {
                updateAppBarScrollFlags(appBar, state, appBar.getTop() >= 0);
            }
        }
        return true;
    }

    static boolean isAppBarLayoutClass(View v) {
        if (!(v instanceof ViewGroup)) {
            return false;
        }
        Class<?> c = v.getClass();
        while (c != null && c != ViewGroup.class && c != View.class && c != Object.class) {
            if (c.getName().contains("AppBarLayout")) {
                return true;
            }
            c = c.getSuperclass();
        }
        return false;
    }

    static ViewGroup findNavBarFast(View decor, YouTubeFullscreenFilter.ActivityState state) {
        ViewGroup cached = state.cachedNavBarRef.get();
        if (cached != null && cached.isAttachedToWindow()) {
            return cached;
        }
        int[] ids = YouTubeFullscreenFilter.navBarIds;
        for (int i = 0; i < ids.length; i++) {
            View v = decor.findViewById(ids[i]);
            if (v instanceof ViewGroup) {
                ViewGroup nav = (ViewGroup) v;
                state.cachedNavBarRef = new WeakReference<>(nav);
                return nav;
            }
        }
        ViewGroup found = findNavBarRecursive(decor, 0);
        if (found != null) {
            state.cachedNavBarRef = new WeakReference<>(found);
        }
        return found;
    }

    private static int resolveDesiredScrollFlags() {
        String mode = YouTubeAddonSettings.SCROLL_TOOLBAR_MODE.get();
        if ("ENTER_ALWAYS".equals(mode)) {
            return SCROLL_FLAG_SCROLL | SCROLL_FLAG_ENTER_ALWAYS;
        }
        if ("ENTER_ALWAYS_SNAP".equals(mode)) {
            return SCROLL_FLAG_SCROLL | SCROLL_FLAG_ENTER_ALWAYS | SCROLL_FLAG_SNAP;
        }
        return SCROLL_FLAG_SCROLL;
    }

    private static void updateAppBarScrollFlags(
            ViewGroup appBar,
            YouTubeFullscreenFilter.ActivityState state,
            boolean allowRequestLayout
    ) {
        if (appBar == null || !appBar.isAttachedToWindow()) {
            return;
        }

        AppBarHook hook = state.hookedAppBars.get(appBar);
        boolean pauseInSearch = YouTubeAddonSettings.SCROLL_PAUSE_IN_SEARCH.get()
                && (appBar.getTop() >= 0
                        ? containsSearchEditText(appBar, 0)
                        : (hook != null && !hook.lastShouldScrollAway));
        boolean subpageAllowed = YouTubeAddonSettings.SCROLL_SUBPAGES.get()
                || YouTubeLibraryIconHelper.isHomeTabSelected();
        boolean shouldScrollAway = isActive() && subpageAllowed && !pauseInSearch;
        boolean scrollChipBar = YouTubeAddonSettings.SCROLL_CHIP_BAR.get();
        int desiredFlags = resolveDesiredScrollFlags();

        boolean modified = false;
        boolean hasScrollableChild = false;
        int count = appBar.getChildCount();
        if (hook != null) {
            hook.lastChildCount = count;
            hook.lastShouldScrollAway = shouldScrollAway;
        }
        for (int i = 0; i < count; i++) {
            View child = appBar.getChildAt(i);
            if (child == null) {
                continue;
            }
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            if (lp == null) {
                continue;
            }
            ScrollFlagsAccessor accessor = getScrollFlagsAccessor(appBar, lp);
            if (accessor == null || !accessor.isValid()) {
                logDebugOnce("no_accessor_" + lp.getClass().getName(),
                        "No scrollFlags accessor for lp=" + lp.getClass().getName()
                                + " appBar=" + appBar.getClass().getSimpleName());
                continue;
            }
            try {
                int current = accessor.get(lp);
                if (!state.originalScrollFlags.containsKey(child)) {
                    state.originalScrollFlags.put(child, current);
                }

                boolean isChip = isChipBarChild(child);
                int targetFlags;
                if (!shouldScrollAway) {
                    Integer orig = state.originalScrollFlags.get(child);
                    targetFlags = orig != null ? orig : current;
                } else if (isChip && !scrollChipBar) {
                    targetFlags = 0;
                } else {
                    targetFlags = desiredFlags;
                }

                if ((targetFlags & SCROLL_FLAG_SCROLL) != 0
                        && child.getVisibility() != View.GONE
                        && child.getHeight() > 0) {
                    hasScrollableChild = true;
                }

                if (current != targetFlags) {
                    // Mutate scrollFlags directly in-place without forcing child.setLayoutParams()
                    // mid-scroll, preventing CoordinatorLayout offset glitches/stuck headers.
                    accessor.set(lp, targetFlags);
                    modified = true;
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "updateAppBarScrollFlags child failed: " + ex.getMessage());
            }
        }

        // If pausing for Search or disabling on a subpage while scrolled off-screen, expand cleanly
        // so the toolbar is NEVER left stuck off-screen!
        if (!shouldScrollAway && appBar.getTop() < 0) {
            expandAppBar(appBar);
            return;
        }

        // Material AppBarLayout caches totalScrollRange (0 on tablets when YouTube initializes
        // scrollFlags = 0) and only invalidates it inside onMeasure/onLayout. Request a single
        // rate-limited layout pass while strictly at rest (top >= 0, translationY == 0) so the
        // toolbar scrolls immediately without ever causing a layout/scroll loop.
        boolean atRestAndLaidOut = allowRequestLayout
                && appBar.getTop() >= 0
                && Math.abs(appBar.getTranslationY()) <= 0.5f
                && appBar.isLaidOut()
                && appBar.getHeight() > 0;
        long nowMs = SystemClock.uptimeMillis();
        boolean canRequestLayout = atRestAndLaidOut
                && (hook == null
                        || (hook.requestLayoutCount < MAX_REQUEST_LAYOUTS_PER_TAB
                                && (nowMs - hook.lastRequestLayoutMs) >= REQUEST_LAYOUT_COOLDOWN_MS));
        if (modified) {
            final int loggedCount = count;
            final int loggedDesired = desiredFlags;
            final int loggedTop = appBar.getTop();
            final int loggedH = appBar.getHeight();
            Logger.printDebug(() -> "ScrollToolbar updated flags=" + loggedDesired
                    + " children=" + loggedCount + " top=" + loggedTop + " h=" + loggedH
                    + " reqLayout=" + canRequestLayout);
            if (canRequestLayout) {
                if (hook != null) {
                    hook.pendingLayoutRefresh = false;
                    hook.lastRequestLayoutMs = nowMs;
                    hook.requestLayoutCount++;
                }
                appBar.requestLayout();
            } else if (hook != null) {
                hook.pendingLayoutRefresh = true;
                if (atRestAndLaidOut && hook.requestLayoutCount < MAX_REQUEST_LAYOUTS_PER_TAB) {
                    appBar.removeCallbacks(hook.syncTask);
                    appBar.postDelayed(hook.syncTask, REQUEST_LAYOUT_COOLDOWN_MS + 20L);
                }
            }
        } else if (shouldScrollAway && canRequestLayout) {
            if (hook != null && hook.pendingLayoutRefresh) {
                hook.pendingLayoutRefresh = false;
                hook.lastRequestLayoutMs = nowMs;
                hook.requestLayoutCount++;
                final int loggedH = appBar.getHeight();
                Logger.printDebug(() -> "ScrollToolbar one-shot pending refresh h=" + loggedH);
                appBar.requestLayout();
            } else if (hasScrollableChild && isTotalScrollRangeZero(appBar)) {
                int barH = appBar.getHeight();
                if (hook == null || hook.lastRangeFixHeight != barH || hook.lastRangeFixChildCount != count) {
                    if (hook != null) {
                        hook.lastRangeFixHeight = barH;
                        hook.lastRangeFixChildCount = count;
                        hook.lastRequestLayoutMs = nowMs;
                        hook.requestLayoutCount++;
                    }
                    final int loggedH = barH;
                    final int loggedCount = count;
                    Logger.printDebug(() -> "Refreshing stale AppBarLayout totalScrollRange=0 h="
                            + loggedH + " children=" + loggedCount);
                    appBar.requestLayout();
                }
            }
        }
    }

    private static boolean isPrimaryChildPinnedToZero(ViewGroup appBar, AppBarHook hook) {
        if (!isActive() || appBar == null || (hook != null && !hook.lastShouldScrollAway)) {
            return false;
        }
        if (appBar.getChildCount() <= 0) {
            return false;
        }
        View child0 = appBar.getChildAt(0);
        if (child0 == null) {
            return false;
        }
        ViewGroup.LayoutParams lp = child0.getLayoutParams();
        if (lp == null) {
            return false;
        }
        ScrollFlagsAccessor accessor = getScrollFlagsAccessor(appBar, lp);
        if (accessor == null || !accessor.isValid()) {
            return false;
        }
        try {
            return (accessor.get(lp) & SCROLL_FLAG_SCROLL) == 0;
        } catch (Exception ex) {
            Logger.printDebug(() -> "isPrimaryChildPinnedToZero failed: " + ex.getMessage());
            return false;
        }
    }

    private static boolean isTotalScrollRangeZero(ViewGroup appBar) {
        if (appBar == null) {
            return false;
        }
        try {
            Method m = getTotalScrollRangeMethod(appBar.getClass());
            if (m != null) {
                Object val = m.invoke(appBar);
                if (val instanceof Integer) {
                    return ((Integer) val) == 0;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "isTotalScrollRangeZero check failed: " + ex.getMessage());
        }
        return false;
    }

    @Nullable
    private static Method getTotalScrollRangeMethod(Class<?> cls) {
        synchronized (TOTAL_SCROLL_RANGE_CACHE) {
            Method cached = TOTAL_SCROLL_RANGE_CACHE.get(cls);
            if (cached != null) {
                return cached == NO_METHOD ? null : cached;
            }
        }
        Method resolved = null;
        try {
            Method m = cls.getMethod("getTotalScrollRange");
            if (m.getReturnType() == int.class) {
                m.setAccessible(true);
                resolved = m;
            }
        } catch (NoSuchMethodException ex) {
            resolved = null;
        } catch (Exception ex) {
            Logger.printDebug(() -> "getTotalScrollRangeMethod failed: " + ex.getMessage());
        }
        synchronized (TOTAL_SCROLL_RANGE_CACHE) {
            TOTAL_SCROLL_RANGE_CACHE.put(cls, resolved != null ? resolved : NO_METHOD);
        }
        return resolved;
    }

    private static void expandAppBar(ViewGroup appBar) {
        if (appBar == null) {
            return;
        }
        try {
            Method m = getSetExpandedMethod(appBar.getClass());
            if (m != null) {
                m.invoke(appBar, Boolean.TRUE, Boolean.FALSE);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "expandAppBar failed: " + ex.getMessage());
        }
    }

    @Nullable
    private static Method getSetExpandedMethod(Class<?> cls) {
        synchronized (SET_EXPANDED_CACHE) {
            Method cached = SET_EXPANDED_CACHE.get(cls);
            if (cached != null) {
                return cached == NO_METHOD ? null : cached;
            }
        }
        Method resolved = null;
        try {
            resolved = cls.getMethod("setExpanded", boolean.class, boolean.class);
            resolved.setAccessible(true);
        } catch (NoSuchMethodException ex) {
            resolved = null;
        } catch (Exception ex) {
            Logger.printDebug(() -> "getSetExpandedMethod failed: " + ex.getMessage());
        }
        synchronized (SET_EXPANDED_CACHE) {
            SET_EXPANDED_CACHE.put(cls, resolved != null ? resolved : NO_METHOD);
        }
        return resolved;
    }

    private static boolean isChipBarChild(View child) {
        if (child == null) {
            return false;
        }
        int id = child.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                Resources res = child.getResources();
                if (res != null) {
                    String name = res.getResourceEntryName(id);
                    if (name != null) {
                        String lower = name.toLowerCase(Locale.US);
                        if (lower.contains("chip") || lower.contains("filter") || lower.contains("feed_filter")) {
                            return true;
                        }
                    }
                }
            } catch (Resources.NotFoundException ex) {
                Logger.printDebug(() -> "Dynamic view ID without resource entry name");
            } catch (Exception ex) {
                Logger.printDebug(() -> "isChipBarChild entry name check failed: " + ex.getMessage());
            }
        }
        String cls = child.getClass().getName().toLowerCase(Locale.US);
        return cls.contains("chip") || cls.contains("filterbar");
    }

    private static boolean containsSearchEditText(View node, int depth) {
        if (node == null || depth > 6 || !node.isShown()) {
            return false;
        }
        if (node instanceof EditText) {
            return true;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                if (containsSearchEditText(vg.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void collectAppBarLayouts(View root, ArrayList<ViewGroup> out) {
        if (root == null) {
            return;
        }
        int[] ids = YouTubeFullscreenFilter.appBarIds;
        for (int i = 0; i < ids.length; i++) {
            View v = root.findViewById(ids[i]);
            if (v instanceof ViewGroup && isAppBarLayoutClass(v)) {
                ViewGroup bar = (ViewGroup) v;
                if (!out.contains(bar)) {
                    out.add(bar);
                }
            }
        }
        collectAppBarLayoutsRecursive(root, 0, out);
    }

    private static void collectAppBarLayoutsRecursive(View node, int depth, ArrayList<ViewGroup> out) {
        if (node == null || depth > 18) {
            return;
        }
        if (node instanceof ViewGroup) {
            if (isReelOrShortsNode(node)) {
                return;
            }
            if (isAppBarLayoutClass(node)) {
                ViewGroup bar = (ViewGroup) node;
                if (!out.contains(bar)) {
                    out.add(bar);
                }
                return;
            }
            if (isScrollableFeedBody(node)) {
                return;
            }
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                collectAppBarLayoutsRecursive(vg.getChildAt(i), depth + 1, out);
            }
        }
    }

    private static boolean isReelOrShortsNode(View v) {
        String cls = v.getClass().getName().toLowerCase(Locale.US);
        if (cls.contains("reel") || cls.contains("shorts")) {
            return true;
        }
        int id = v.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                Resources res = v.getResources();
                if (res != null) {
                    String name = res.getResourceEntryName(id);
                    if (name != null) {
                        String lower = name.toLowerCase(Locale.US);
                        return lower.contains("reel") || lower.contains("shorts");
                    }
                }
            } catch (Exception ignored) {
                return false;
            }
        }
        return false;
    }

    private static ViewGroup findNavBarRecursive(View node, int depth) {
        if (node == null || depth > 8) {
            return null;
        }
        if (node instanceof ViewGroup) {
            String name = node.getClass().getName();
            if (name.contains("PivotBar") || name.contains("NavigationRail")) {
                return (ViewGroup) node;
            }
            if (isScrollableFeedBody(node)) {
                return null;
            }
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                ViewGroup found = findNavBarRecursive(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static ScrollFlagsAccessor getScrollFlagsAccessor(ViewGroup appBar, ViewGroup.LayoutParams sampleLp) {
        Class<?> lpClass = sampleLp.getClass();
        synchronized (SCROLL_FLAGS_CACHE) {
            ScrollFlagsAccessor cached = SCROLL_FLAGS_CACHE.get(lpClass);
            if (cached != null) {
                return cached == NO_ACCESSOR ? null : cached;
            }
        }

        ScrollFlagsAccessor resolved = resolveScrollFlagsAccessor(appBar, lpClass, sampleLp);
        synchronized (SCROLL_FLAGS_CACHE) {
            SCROLL_FLAGS_CACHE.put(lpClass, resolved != null ? resolved : NO_ACCESSOR);
        }
        return resolved;
    }

    private static ScrollFlagsAccessor resolveScrollFlagsAccessor(
            ViewGroup appBar,
            Class<?> lpClass,
            ViewGroup.LayoutParams sampleLp
    ) {
        try {
            Method getter = lpClass.getMethod("getScrollFlags");
            Method setter = lpClass.getMethod("setScrollFlags", int.class);
            if (getter.getReturnType() == int.class) {
                getter.setAccessible(true);
                setter.setAccessible(true);
                return new ScrollFlagsAccessor(getter, setter, null);
            }
        } catch (NoSuchMethodException ex) {
            Logger.printDebug(() -> "getScrollFlags minified on this build; falling back to field probe");
        } catch (Exception ex) {
            Logger.printDebug(() -> "getScrollFlags reflection check failed: " + ex.getMessage());
        }

        ArrayList<Field> intFields = new ArrayList<>(4);
        Class<?> c = lpClass;
        while (c != null
                && c != LinearLayout.LayoutParams.class
                && c != ViewGroup.MarginLayoutParams.class
                && c != ViewGroup.LayoutParams.class
                && c != Object.class) {
            Field[] fields = c.getDeclaredFields();
            for (int i = 0; i < fields.length; i++) {
                Field f = fields[i];
                int mod = f.getModifiers();
                if (f.getType() == int.class && !Modifier.isStatic(mod) && !Modifier.isFinal(mod)) {
                    if ("scrollFlags".equals(f.getName())) {
                        try {
                            f.setAccessible(true);
                            return new ScrollFlagsAccessor(null, null, f);
                        } catch (Exception ex) {
                            Logger.printDebug(() -> "scrollFlags field setAccessible failed: " + ex.getMessage());
                        }
                    }
                    intFields.add(f);
                }
            }
            c = c.getSuperclass();
        }

        if (intFields.size() == 1) {
            try {
                Field f = intFields.get(0);
                f.setAccessible(true);
                return new ScrollFlagsAccessor(null, null, f);
            } catch (Exception ex) {
                Logger.printDebug(() -> "unique int field setAccessible failed: " + ex.getMessage());
            }
        } else if (intFields.size() >= 2) {
            // R8 Material AppBarLayout$LayoutParams with multiple int fields: pick the field
            // holding valid scrollFlags bitmask values (0..0x3F), using a fresh LayoutParams
            // instance as a tie-breaker on tablets where all children start with scrollFlags = 0.
            Object probeLp = null;
            try {
                Constructor<?> ctor = lpClass.getDeclaredConstructor(int.class, int.class);
                ctor.setAccessible(true);
                probeLp = ctor.newInstance(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
            } catch (Exception ex) {
                Logger.printDebug(() -> "scrollFlags probe ctor unavailable: " + ex.getMessage());
            }

            Field bestField = null;
            int bestScore = -1;
            for (int fi = 0; fi < intFields.size(); fi++) {
                Field candidate = intFields.get(fi);
                try {
                    candidate.setAccessible(true);
                    boolean allValidMask = true;
                    int nonZeroHits = 0;
                    for (int ci = 0; ci < appBar.getChildCount(); ci++) {
                        View child = appBar.getChildAt(ci);
                        ViewGroup.LayoutParams clp = child != null ? child.getLayoutParams() : null;
                        if (clp != null && lpClass.isInstance(clp)) {
                            int v = candidate.getInt(clp);
                            if ((v & ~VALID_SCROLL_FLAGS_MASK) != 0) {
                                allValidMask = false;
                                break;
                            }
                            if ((v & SCROLL_FLAG_SCROLL) != 0) {
                                nonZeroHits += 2;
                            } else if (v > 0) {
                                nonZeroHits += 1;
                            }
                        }
                    }
                    if (!allValidMask) {
                        continue;
                    }
                    int probeBonus = 0;
                    if (probeLp != null) {
                        int defaultVal = candidate.getInt(probeLp);
                        if (defaultVal == SCROLL_FLAG_SCROLL) {
                            probeBonus = 20;
                        }
                    }
                    int score = nonZeroHits * 10 + probeBonus + (fi == 0 ? 5 : 0);
                    if (score > bestScore) {
                        bestScore = score;
                        bestField = candidate;
                    }
                } catch (Exception ex) {
                    Logger.printDebug(() -> "multi-int scrollFlags probe failed: " + ex.getMessage());
                }
            }
            if (bestField != null) {
                return new ScrollFlagsAccessor(null, null, bestField);
            }
        }
        return null;
    }

    private static boolean isScrollableFeedBody(View v) {
        String name = v.getClass().getName();
        return name.contains("RecyclerView")
                || name.contains("ScrollView")
                || name.contains("ListView")
                || name.contains("GridView")
                || name.contains("WebView");
    }

    private static final class ScrollFlagsAccessor {
        final Method getter;
        final Method setter;
        final Field field;

        ScrollFlagsAccessor(Method getter, Method setter, Field field) {
            this.getter = getter;
            this.setter = setter;
            this.field = field;
        }

        boolean isValid() {
            return (getter != null && setter != null) || field != null;
        }

        int get(ViewGroup.LayoutParams lp) throws Exception {
            if (getter != null) {
                Object val = getter.invoke(lp);
                if (val instanceof Integer) {
                    return (Integer) val;
                }
            }
            if (field != null) {
                return field.getInt(lp);
            }
            return -1;
        }

        void set(ViewGroup.LayoutParams lp, int flags) throws Exception {
            if (setter != null) {
                setter.invoke(lp, flags);
                return;
            }
            if (field != null) {
                field.setInt(lp, flags);
            }
        }
    }
}
