package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * App-wide scrolling toolbar helper ("Scroll away home toolbar" patch) and shared
 * AppBarLayout / PivotBar lookup utilities.
 */
final class YouTubeScrollToolbarHelper {

    private static final int SCROLL_FLAG_SCROLL = 0x1;
    private static final long APPBAR_UPDATE_DEBOUNCE_MS = 60L;

    private static final HashMap<Class<?>, ScrollFlagsAccessor> SCROLL_FLAGS_CACHE = new HashMap<>();
    private static final ScrollFlagsAccessor NO_ACCESSOR = new ScrollFlagsAccessor(null, null, null);

    private YouTubeScrollToolbarHelper() {
    }

    static final class AppBarHook {
        final View.OnLayoutChangeListener layoutListener;
        final Runnable primarySync;
        final Runnable secondarySync;

        AppBarHook(View.OnLayoutChangeListener layoutListener, Runnable primarySync, Runnable secondarySync) {
            this.layoutListener = layoutListener;
            this.primarySync = primarySync;
            this.secondarySync = secondarySync;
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
                        bar.removeCallbacks(hook.primarySync);
                        bar.removeCallbacks(hook.secondarySync);
                    } catch (Throwable ignored) {
                    }
                }
            }
            state.hookedAppBars.clear();
        } catch (Throwable ignored) {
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
        } catch (Throwable ignored) {
        }
    }

    static void ensurePaneContainerHooked(
            Activity activity,
            View searchRoot,
            final YouTubeFullscreenFilter.ActivityState state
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

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.panePrimarySync = new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    if (YouTubeFullscreenFilter.transparentStatusBarEnabled) {
                        Window w = act.getWindow();
                        View decor = w != null ? w.getDecorView() : null;
                        if (decor != null) {
                            YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(act, decor, state);
                        }
                    }
                    if (YouTubeFullscreenFilter.homeScrollToolbarEnabled) {
                        attachAndSyncAllAppBars(act, state);
                    }
                }
            }
        };
        state.paneSecondarySync = new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    if (YouTubeFullscreenFilter.transparentStatusBarEnabled) {
                        Window w = act.getWindow();
                        View decor = w != null ? w.getDecorView() : null;
                        if (decor != null) {
                            YouTubeTransparentStatusBarHelper.applyTransparentStatusBar(act, decor, state);
                        }
                    }
                    if (YouTubeFullscreenFilter.homeScrollToolbarEnabled) {
                        attachAndSyncAllAppBars(act, state);
                    }
                }
            }
        };
        state.paneLayoutChangeListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v,
                    int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom
            ) {
                if (state.panePrimarySync != null) {
                    v.removeCallbacks(state.panePrimarySync);
                    v.postDelayed(state.panePrimarySync, 80L);
                }
                if (state.paneSecondarySync != null) {
                    v.removeCallbacks(state.paneSecondarySync);
                    v.postDelayed(state.paneSecondarySync, 320L);
                }
            }
        };
        pane.addOnLayoutChangeListener(state.paneLayoutChangeListener);
        state.cachedPaneContainerRef = new WeakReference<>(pane);
    }

    static boolean attachAndSyncAllAppBars(
            Activity activity,
            final YouTubeFullscreenFilter.ActivityState state
    ) {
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

        // Prune any detached AppBarLayouts from previous screens/fragments.
        try {
            ArrayList<ViewGroup> known = new ArrayList<>(state.hookedAppBars.keySet());
            for (int i = 0; i < known.size(); i++) {
                ViewGroup prev = known.get(i);
                if (prev == null || !prev.isAttachedToWindow()) {
                    AppBarHook hook = state.hookedAppBars.remove(prev);
                    if (prev != null && hook != null) {
                        prev.removeOnLayoutChangeListener(hook.layoutListener);
                        prev.removeCallbacks(hook.primarySync);
                        prev.removeCallbacks(hook.secondarySync);
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        for (int i = 0; i < appBars.size(); i++) {
            final ViewGroup appBar = appBars.get(i);
            if (appBar == null || !appBar.isAttachedToWindow()) {
                continue;
            }
            if (!state.hookedAppBars.containsKey(appBar)) {
                final WeakReference<ViewGroup> barRef = new WeakReference<>(appBar);
                final Runnable primarySync = new Runnable() {
                    @Override
                    public void run() {
                        Activity act = actRef.get();
                        ViewGroup bar = barRef.get();
                        if (act == null || act.isFinishing() || act.isDestroyed()) {
                            return;
                        }
                        if (bar != null && bar.isAttachedToWindow() && bar.isShown() && bar.getTop() >= 0) {
                            updateAppBarScrollFlags(bar, state);
                        }
                        // Also discover any newly shown pane-local AppBarLayout.
                        attachAndSyncAllAppBars(act, state);
                    }
                };
                final Runnable secondarySync = new Runnable() {
                    @Override
                    public void run() {
                        Activity act = actRef.get();
                        ViewGroup bar = barRef.get();
                        if (act == null || act.isFinishing() || act.isDestroyed()) {
                            return;
                        }
                        if (bar != null && bar.isAttachedToWindow() && bar.isShown() && bar.getTop() >= 0) {
                            updateAppBarScrollFlags(bar, state);
                        }
                    }
                };
                View.OnLayoutChangeListener listener = new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(
                            View v,
                            int left, int top, int right, int bottom,
                            int oldLeft, int oldTop, int oldRight, int oldBottom
                    ) {
                        if (top < 0) {
                            return;
                        }
                        v.removeCallbacks(primarySync);
                        v.postDelayed(primarySync, APPBAR_UPDATE_DEBOUNCE_MS);
                        v.removeCallbacks(secondarySync);
                        v.postDelayed(secondarySync, 260L);
                    }
                };
                appBar.addOnLayoutChangeListener(listener);
                state.hookedAppBars.put(appBar, new AppBarHook(listener, primarySync, secondarySync));
            }

            if (appBar.isShown() && appBar.getTop() >= 0) {
                updateAppBarScrollFlags(appBar, state);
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

    private static void updateAppBarScrollFlags(
            ViewGroup appBar,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (appBar == null || !appBar.isAttachedToWindow() || appBar.getTop() < 0) {
            return;
        }
        // Apply across the entire app (Home, Subscriptions, Library, Channels, Playlists, etc.),
        // pausing only while the user is actively typing inside a focused search EditText.
        boolean shouldScrollAway = !containsFocusedEditText(appBar, 0);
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
            ScrollFlagsAccessor accessor = getScrollFlagsAccessor(lp.getClass());
            if (accessor == null || !accessor.isValid()) {
                continue;
            }
            try {
                int current = accessor.get(lp);
                if (shouldScrollAway) {
                    if (!state.originalScrollFlags.containsKey(child)) {
                        state.originalScrollFlags.put(child, current);
                    }
                    if (current != SCROLL_FLAG_SCROLL) {
                        accessor.set(lp, SCROLL_FLAG_SCROLL);
                        child.setLayoutParams(lp);
                        modified = true;
                    }
                } else {
                    Integer orig = state.originalScrollFlags.get(child);
                    if (orig != null && current != orig) {
                        accessor.set(lp, orig);
                        child.setLayoutParams(lp);
                        modified = true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (modified) {
            appBar.requestLayout();
        }
    }

    private static boolean containsFocusedEditText(View node, int depth) {
        if (node == null || depth > 6 || !node.isShown()) {
            return false;
        }
        if (node instanceof EditText && node.hasFocus()) {
            return true;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                if (containsFocusedEditText(vg.getChildAt(i), depth + 1)) {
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

    private static ScrollFlagsAccessor getScrollFlagsAccessor(Class<?> lpClass) {
        synchronized (SCROLL_FLAGS_CACHE) {
            ScrollFlagsAccessor cached = SCROLL_FLAGS_CACHE.get(lpClass);
            if (cached != null) {
                return cached == NO_ACCESSOR ? null : cached;
            }
        }

        ScrollFlagsAccessor resolved = resolveScrollFlagsAccessor(lpClass);
        synchronized (SCROLL_FLAGS_CACHE) {
            SCROLL_FLAGS_CACHE.put(lpClass, resolved != null ? resolved : NO_ACCESSOR);
        }
        return resolved;
    }

    private static ScrollFlagsAccessor resolveScrollFlagsAccessor(Class<?> lpClass) {
        try {
            Method getter = lpClass.getMethod("getScrollFlags");
            Method setter = lpClass.getMethod("setScrollFlags", int.class);
            if (getter.getReturnType() == int.class) {
                return new ScrollFlagsAccessor(getter, setter, null);
            }
        } catch (Throwable ignored) {
        }

        Class<?> c = lpClass;
        Field uniqueIntField = null;
        int intFieldCount = 0;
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
                        f.setAccessible(true);
                        return new ScrollFlagsAccessor(null, null, f);
                    }
                    uniqueIntField = f;
                    intFieldCount++;
                }
            }
            c = c.getSuperclass();
        }

        if (intFieldCount == 1 && uniqueIntField != null) {
            try {
                uniqueIntField.setAccessible(true);
                return new ScrollFlagsAccessor(null, null, uniqueIntField);
            } catch (Throwable ignored) {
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
