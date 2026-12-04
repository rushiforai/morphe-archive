package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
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
import android.widget.ProgressBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

/**
 * Transparent status bar & edge-to-edge scrolling helper for YouTube across
 * Home, Shorts, Subscriptions, You/Library, Playlists, and sub-pages.
 */
final class YouTubeTransparentStatusBarHelper {

    private static final HashMap<Class<?>, StatusBarScrimMethods> STATUS_BAR_SCRIM_CACHE = new HashMap<>();
    private static final StatusBarScrimMethods NO_SCRIM_METHODS =
            new StatusBarScrimMethods(null, null, null, null, null, null, null);

    private YouTubeTransparentStatusBarHelper() {
    }

    static void makeStatusBarBackgroundTransparent(View view) {
        if (!YouTubeFullscreenFilter.transparentStatusBarEnabled) {
            return;
        }
        try {
            if (view != null) {
                silenceStatusBarScrimView(view);
            }
            Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                configureTransparentStatusBarWindow(act);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    static void configureTransparentStatusBarWindow(Activity activity) {
        if (activity == null) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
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
                // Keep status bar icons visible while allowing Home, Shorts, Subscriptions, You, and Playlists
                // to draw edge-to-edge behind the completely transparent status bar.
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
        } catch (Throwable ignored) {
        }
    }

    static void applyTransparentStatusBar(
            Activity activity,
            View decor,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (!YouTubeFullscreenFilter.transparentStatusBarEnabled || activity == null || decor == null) {
            return;
        }
        configureTransparentStatusBarWindow(activity);

        if (state != null && state.activityResumed) {
            startTransparentStatusBarMonitor(activity, state);
        }

        View content = null;
        try {
            Window window = activity.getWindow();
            content = window != null ? window.findViewById(android.R.id.content) : null;
            YouTubeScrollToolbarHelper.ensurePaneContainerHooked(activity, content != null ? content : decor, state);
            watchActivePaneChildren(activity, content != null ? content : decor, state);
        } catch (Throwable ignored) {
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
            suppressDecorStatusBarOverlaysForTransparent(activity, decor, content, sbHeight, state);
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
        } catch (Throwable ignored) {
        }
    }

    /**
     * Ultra-lightweight O(1) foreground watcher (paused whenever app is backgrounded):
     * detects fragment pushes that use hide()+add() (such as opening a Playlist from Home/You)
     * or async Shorts status-bar color resets with ZERO view-tree traversal during scrolling.
     */
    static void startTransparentStatusBarMonitor(
            Activity activity,
            final YouTubeFullscreenFilter.ActivityState state
    ) {
        if (state == null || state.statusBarMonitorRunnable != null
                || !YouTubeFullscreenFilter.transparentStatusBarEnabled || !state.activityResumed) {
            return;
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.statusBarMonitorRunnable = new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                if (!YouTubeFullscreenFilter.transparentStatusBarEnabled
                        || act == null || act.isFinishing() || act.isDestroyed() || !state.activityResumed) {
                    state.statusBarMonitorRunnable = null;
                    return;
                }
                try {
                    Window w = act.getWindow();
                    View decor = w != null ? w.getDecorView() : null;
                    if (w != null && decor != null) {
                        boolean dirty = w.getStatusBarColor() != Color.TRANSPARENT;

                        View sysBg = state.watchedSysStatusBgRef.get();
                        if (sysBg != null && (sysBg.getVisibility() == View.VISIBLE || sysBg.getAlpha() > 0f)) {
                            dirty = true;
                        }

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
                                dirty = true;
                            }
                        }

                        if (dirty) {
                            applyTransparentStatusBar(act, decor, state);
                            YouTubeFullscreenFilter.scheduleTabSync();
                        }
                    }
                } catch (Throwable ignored) {
                }
                if (state.statusBarMonitorRunnable == this && state.activityResumed) {
                    YouTubeFullscreenFilter.MAIN_HANDLER.postDelayed(this, 750L);
                }
            }
        };
        YouTubeFullscreenFilter.MAIN_HANDLER.postDelayed(state.statusBarMonitorRunnable, 750L);
    }

    static void stopTransparentStatusBarMonitor(YouTubeFullscreenFilter.ActivityState state) {
        if (state != null && state.statusBarMonitorRunnable != null) {
            YouTubeFullscreenFilter.MAIN_HANDLER.removeCallbacks(state.statusBarMonitorRunnable);
            state.statusBarMonitorRunnable = null;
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
        } catch (Throwable ignored) {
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
        } catch (Throwable ignored) {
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
            final YouTubeFullscreenFilter.ActivityState state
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
                    if (YouTubeFullscreenFilter.transparentStatusBarEnabled) {
                        YouTubeFullscreenFilter.scheduleTabSync();
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    state.watchedPaneChildren.remove(v);
                    if (YouTubeFullscreenFilter.transparentStatusBarEnabled) {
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
            final YouTubeFullscreenFilter.ActivityState state
    ) {
        View sysStatusBg = decor.findViewById(android.R.id.statusBarBackground);
        if (sysStatusBg != null) {
            silenceStatusBarScrimView(sysStatusBg);
            if (state != null && state.watchedSysStatusBgRef.get() != sysStatusBg) {
                detachSysStatusBgListener(state);
                final WeakReference<Activity> actRef = new WeakReference<>(activity);
                state.statusBarBgLayoutListener = new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(
                            View v,
                            int left, int top, int right, int bottom,
                            int oldLeft, int oldTop, int oldRight, int oldBottom
                    ) {
                        if (!YouTubeFullscreenFilter.transparentStatusBarEnabled) {
                            return;
                        }
                        silenceStatusBarScrimView(v);
                        Activity act = actRef.get();
                        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                            configureTransparentStatusBarWindow(act);
                        }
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
                continue;
            }
            if (child == content || (content != null && isDescendantOf(content, child))) {
                continue;
            }
            int h = child.getHeight();
            if (h > 0 && h <= maxGuardH && child.getTop() <= topTol) {
                silenceStatusBarScrimView(child);
            }
        }
    }

    private static void clearRootContentTopInsetsForTransparent(View decor, View content, int sbHeight) {
        int maxTol = sbHeight + YouTubeFullscreenFilter.dpToPx(decor.getResources(), 20);
        if (content != null) {
            View cur = content;
            int hops = 0;
            while (cur != null && cur != decor && hops < 6) {
                clearTopPaddingOrMarginIfStatusBarSized(cur, maxTol);
                unclipContainer(cur);
                ViewParent p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
                hops++;
            }
        }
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
        } catch (Throwable ignored) {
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
        } catch (Throwable ignored) {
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
                        return top;
                    }
                }
            } catch (Throwable ignored) {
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
        } catch (Throwable ignored) {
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
        } catch (Throwable ignored) {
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
        try {
            Resources res = view.getResources();
            if (res != null) {
                String name = res.getResourceEntryName(id);
                if (name != null) {
                    return name.toLowerCase(Locale.US);
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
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
        if (YouTubeFullscreenFilter.removeTopBlackBarEnabled) {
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

    /**
     * Nulls out non-static Drawable fields directly declared on CoordinatorLayout, AppBarLayout,
     * CollapsingToolbarLayout, DrawerLayout, or ScrimInsetsFrameLayout. Survives R8 obfuscation
     * because android.graphics.drawable.Drawable is an Android framework type.
     */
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
        } catch (Throwable ignored) {
        }
    }

    private static void invokeNoThrow(View target, String methodName, Class<?> paramType, Object arg) {
        try {
            Method m = findPublicMethod(target.getClass(), methodName, paramType);
            if (m != null) {
                m.invoke(target, arg);
            }
        } catch (Throwable ignored) {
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

    private static void ensureSafeTopPaddingOnce(
            View target,
            int paddingToAdd,
            int statusBarHeight,
            YouTubeFullscreenFilter.ActivityState state
    ) {
        if (target == null || paddingToAdd <= 0 || state == null) {
            return;
        }
        if (Boolean.TRUE.equals(state.transferredStatusBarPaddingAppBars.get(target))) {
            return;
        }
        try {
            if (target.getPaddingTop() < statusBarHeight / 2) {
                target.setPadding(
                        target.getPaddingLeft(),
                        target.getPaddingTop() + paddingToAdd,
                        target.getPaddingRight(),
                        target.getPaddingBottom()
                );
            }
            state.transferredStatusBarPaddingAppBars.put(target, Boolean.TRUE);
        } catch (Throwable ignored) {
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

        // 1. Check known status-bar spacer / scrim IDs at ANY depth (handles Home, Shorts, Subscriptions, You, Playlists).
        boolean isNonMediaLeaf = !(view instanceof TextView)
                && !(view instanceof ImageView)
                && !(view instanceof EditText)
                && !(view instanceof Button)
                && !(view instanceof ProgressBar)
                && !(view instanceof SurfaceView)
                && !(view instanceof TextureView);
        if (isKnownStatusBarSpacerView(view, resNameLower) && isNonMediaLeaf) {
            if (!(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() == 0) {
                silenceStatusBarScrimView(view);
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
                } catch (Throwable ignored) {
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

            int w = vg.getWidth();
            int h = vg.getHeight();
            boolean isScrollable = isEdgeToEdgeScrollContainer(vg);
            Resources res = vg.getResources();

            // 3. Make AppBarLayout, Toolbar, and top header bars transparent so You tab & Playlists never
            //    paint a solid bar behind the status bar icons (leaves tall Playlist hero gradients untouched).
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

            if (isTopBarNamed && !isScrollable && vg.isShown()
                    && w >= (int) (screenWidth * 0.80f)
                    && h > 0 && h <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 128)) {
                vg.getLocationOnScreen(loc);
                int vTop = loc[1] - decorTop;
                if (vTop <= statusBarHeight + YouTubeFullscreenFilter.dpToPx(res, 64)) {
                    clearTopBarOpaqueBackground(vg);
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
                                }
                            }
                        }
                    }
                }
            }

            // 4. Enable edge-to-edge scrolling & clear blocking status-bar top insets across ALL tabs:
            //    Home, Shorts, Subscriptions, You/Library, Playlists, Channels, and sub-pages.
            boolean nextInsideReel = insideReel || isReelOrShortsView(vg, resNameLower);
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
                                    ensureSafeTopPaddingOnce(vg, shifted, statusBarHeight, state);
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
                                ensureSafeTopPaddingOnce(topBarChild, blockingInset, statusBarHeight, state);
                                clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb);
                                unclipContainer(vg);
                            } else if (nextInsideReel) {
                                clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb);
                                unclipContainer(vg);
                            } else {
                                ViewGroup scrollerChild = findDirectFullHeightScroller(vg, screenHeight);
                                if (scrollerChild != null) {
                                    ensureSafeTopPaddingOnce(scrollerChild, blockingInset, statusBarHeight, state);
                                    unclipContainer(scrollerChild);
                                    clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb);
                                    unclipContainer(vg);
                                } else if (isCoordinator
                                        || vg.getId() == YouTubeFullscreenFilter.paneFragmentContainerId
                                        || resNameLower.contains("watch_while")
                                        || resNameLower.contains("next_gen_watch")) {
                                    clearTopPaddingOrMarginIfStatusBarSized(vg, maxSb);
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
                maybeSilenceTopStatusBarLeafScrim(vg, screenWidth, decorTop, statusBarHeight, loc);
                return;
            }

            // Skip descending into non-Shorts RecyclerView feed items (zero overhead & never touches cards),
            // while ALWAYS descending into SwipeRefreshLayout, ViewPager/ViewPager2, and Shorts containers.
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

        // Leaf View check: silence unnamed full-width status-bar-height scrims pinned at y == 0.
        maybeSilenceTopStatusBarLeafScrim(view, screenWidth, decorTop, statusBarHeight, loc);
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
            // Silence even if getBackground() == null (custom onDraw() status bar) or clickable (tap-to-top).
            silenceStatusBarScrimView(view);
        }
    }

    private static StatusBarScrimMethods getCachedStatusBarScrimMethods(Class<?> cls) {
        synchronized (STATUS_BAR_SCRIM_CACHE) {
            StatusBarScrimMethods cached = STATUS_BAR_SCRIM_CACHE.get(cls);
            if (cached != null) {
                return cached == NO_SCRIM_METHODS ? null : cached;
            }
        }
        Method setScrim = null;
        Method setScrimColor = null;
        Method setBg = null;
        Method setBgColor = null;
        Method setFg = null;
        Method setFgColor = null;
        Method setInsetFg = null;
        try {
            setScrim = findPublicMethod(cls, "setStatusBarScrim", Drawable.class);
            setScrimColor = findPublicMethod(cls, "setStatusBarScrimColor", int.class);
            setBg = findPublicMethod(cls, "setStatusBarBackground", Drawable.class);
            setBgColor = findPublicMethod(cls, "setStatusBarBackgroundColor", int.class);
            setFg = findPublicMethod(cls, "setStatusBarForeground", Drawable.class);
            setFgColor = findPublicMethod(cls, "setStatusBarForegroundColor", int.class);
            setInsetFg = findPublicMethod(cls, "setInsetForeground", Drawable.class);
        } catch (Throwable ignored) {
        }
        StatusBarScrimMethods resolved = (setScrim != null || setScrimColor != null || setBg != null
                || setBgColor != null || setFg != null || setFgColor != null || setInsetFg != null)
                ? new StatusBarScrimMethods(setScrim, setScrimColor, setBg, setBgColor, setFg, setFgColor, setInsetFg)
                : NO_SCRIM_METHODS;
        synchronized (STATUS_BAR_SCRIM_CACHE) {
            STATUS_BAR_SCRIM_CACHE.put(cls, resolved);
        }
        return resolved == NO_SCRIM_METHODS ? null : resolved;
    }

    private static Method findPublicMethod(Class<?> cls, String name, Class<?> paramType) {
        try {
            Method m = cls.getMethod(name, paramType);
            m.setAccessible(true);
            return m;
        } catch (Throwable ignored) {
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
