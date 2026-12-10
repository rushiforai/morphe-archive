package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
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
    private static final long APPBAR_UPDATE_DEBOUNCE_MS = 80L;

    private static final HashMap<Class<?>, ScrollFlagsAccessor> SCROLL_FLAGS_CACHE = new HashMap<>();
    private static final ScrollFlagsAccessor NO_ACCESSOR = new ScrollFlagsAccessor(null, null, null);
    private static final HashMap<Class<?>, Method> SET_EXPANDED_CACHE = new HashMap<>();
    private static final Method NO_METHOD;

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
        } catch (Exception ex) {
            Logger.printDebug(() -> "detachPaneListener failed: " + ex.getMessage());
        }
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
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                if (YouTubeFullscreenFilter.transparentStatusBarEnabled
                        && YouTubeAddonSettings.TSB_ENABLED.get()) {
                    Window w = act.getWindow();
                    View decor = w != null ? w.getDecorView() : null;
                    if (decor != null) {
                        state.tsbLayoutDirty = true;
                        YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(act, decor, state);
                    }
                }
                if (isActive()) {
                    attachAndSyncAllAppBars(act, state);
                }
            }
        };
        state.paneSecondarySync = () -> {
            Activity act = actRef.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                if (YouTubeFullscreenFilter.transparentStatusBarEnabled
                        && YouTubeAddonSettings.TSB_ENABLED.get()) {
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
            if (state.panePrimarySync != null) {
                v.removeCallbacks(state.panePrimarySync);
                v.postDelayed(state.panePrimarySync, 80L);
            }
            if (state.paneSecondarySync != null) {
                v.removeCallbacks(state.paneSecondarySync);
                v.postDelayed(state.paneSecondarySync, 280L);
            }
        };
        pane.addOnLayoutChangeListener(state.paneLayoutChangeListener);
        state.cachedPaneContainerRef = new WeakReference<>(pane);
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
                        updateAppBarScrollFlags(bar, state, false);
                    }
                };
                View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or, ob) -> {
                    // Only trigger sync when dimensions or child layout changes, NOT on vertical
                    // scroll offset translations (which only change top/bottom identically).
                    int newW = r - l;
                    int newH = b - t;
                    int oldW = or - ol;
                    int oldH = ob - ot;
                    if (newW == oldW && newH == oldH && ol == l && t != ot) {
                        return;
                    }
                    v.removeCallbacks(syncTask);
                    v.postDelayed(syncTask, APPBAR_UPDATE_DEBOUNCE_MS);
                };
                appBar.addOnLayoutChangeListener(listener);
                state.hookedAppBars.put(appBar, new AppBarHook(listener, syncTask));
            }

            if (appBar.isShown()) {
                updateAppBarScrollFlags(appBar, state, appBar.getTop() == 0);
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

        boolean pauseInSearch = YouTubeAddonSettings.SCROLL_PAUSE_IN_SEARCH.get()
                && containsSearchEditText(appBar, 0);
        boolean subpageAllowed = YouTubeAddonSettings.SCROLL_SUBPAGES.get()
                || YouTubeLibraryIconHelper.isHomeTabSelected();
        boolean shouldScrollAway = isActive() && subpageAllowed && !pauseInSearch;
        boolean scrollChipBar = YouTubeAddonSettings.SCROLL_CHIP_BAR.get();
        int desiredFlags = resolveDesiredScrollFlags();

        boolean modified = false;
        int count = appBar.getChildCount();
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
        } else if (modified && allowRequestLayout && appBar.getTop() == 0) {
            appBar.requestLayout();
        }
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
        if (node == null || depth > 12) {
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
            // holding valid scrollFlags bitmask values (0..0x3F, non-zero across AppBar children).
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
                    int score = nonZeroHits * 10 + (fi == 0 ? 5 : 0);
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
