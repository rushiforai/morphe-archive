package app.frostedglass.extension;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.VideoView;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import app.frostedglass.extension.hub.UniversalHub;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * High-performance universal real-time frosted glass engine:
 * - Configures Window flags/translucency ONLY once per Activity (or when settings change),
 *   preventing SurfaceFlinger window re-allocation lag.
 * - Uses debounced ViewTreeObserver.OnGlobalLayoutListener ONLY to frost newly inflated
 *   Fragment/tab views and keep the compositor BackgroundBlurDrawable attached.
 * - Handles AppBarLayout statusBarForeground, backgroundTintList, CoordinatorLayout scrims,
 *   and system statusBarBackground so frosted glass extends to the top bar.
 */
public final class FrostedGlassManager {

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final AtomicBoolean HIDDEN_API_READY = new AtomicBoolean(false);
    private static final long LAYOUT_DEBOUNCE_MS = 250L;
    private static final int MAX_TRAVERSAL_DEPTH = 20;

    private static final WeakHashMap<View, Integer> ORIGINAL_COLORS = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> ORIGINAL_ALPHAS = new WeakHashMap<>();
    private static final WeakHashMap<View, ColorStateList> ORIGINAL_TINTS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, ActivityGlassState> STATES = new WeakHashMap<>();

    private FrostedGlassManager() {
    }

    public static void install(Application application) {
        if (application == null || !INSTALLED.compareAndSet(false, true)) {
            return;
        }

        ensureHiddenApiAccess();

        UniversalHub.ensureInstalled(application);
        UniversalHub.registerTab(new UniversalHub.TabProvider() {
            @Override
            public String getTabTitle() {
                return "Glass";
            }

            @Override
            public int getOrder() {
                return 10;
            }

            @Override
            public View createContentView(Activity activity, Runnable refreshHub) {
                return FrostedGlassControls.buildGlassTabView(activity, () -> refreshActivity(activity, true));
            }
        });

        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                initActivity(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                refreshActivity(activity, false);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                refreshActivity(activity, false);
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
                    ActivityGlassState state = STATES.remove(activity);
                    if (state != null) {
                        state.detach();
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void ensureHiddenApiAccess() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return;
        }
        if (!HIDDEN_API_READY.compareAndSet(false, true)) {
            return;
        }
        try {
            HiddenApiBypass.addHiddenApiExemptions("L");
        } catch (Throwable ignored) {
        }
    }

    private static void initActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            View decor = window.getDecorView();
            if (decor == null) {
                return;
            }
            ActivityGlassState state = getOrCreateState(activity, decor);
            configureWindowIfNeeded(activity, window, state, true);
        } catch (Throwable ignored) {
        }
    }

    private static void refreshActivity(Activity activity, boolean forceSettingsReload) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            View decor = window.getDecorView();
            if (decor == null) {
                return;
            }

            ActivityGlassState state = getOrCreateState(activity, decor);
            applyGlass(activity, decor, state, forceSettingsReload);
        } catch (Throwable ignored) {
        }
    }

    private static ActivityGlassState getOrCreateState(Activity activity, View decor) {
        ActivityGlassState state = STATES.get(activity);
        if (state == null) {
            state = new ActivityGlassState(activity, decor);
            STATES.put(activity, state);
            state.attach();
        }
        return state;
    }

    /**
     * Configures Window translucency, wallpaper flag, and transparent system bars
     * ONLY once per Activity or when enabled/wallpaper settings actually change.
     */
    private static void configureWindowIfNeeded(
            Activity activity,
            Window window,
            ActivityGlassState state,
            boolean force
    ) {
        boolean enabled = FrostedGlassPrefs.isEnabled(activity);
        boolean useLockscreen = enabled && FrostedGlassPrefs.isUseLockscreenWallpaper(activity);
        boolean hasLockscreenBackdrop = useLockscreen
                && FrostedGlassWallpaper.getBlurredBackdropDrawable(
                        activity,
                        FrostedGlassPrefs.getBlurRadius(activity),
                        FrostedGlassPrefs.getTintColor(activity),
                        FrostedGlassPrefs.getDimmerPercent(activity),
                        FrostedGlassPrefs.isGrainEnabled(activity),
                        FrostedGlassPrefs.isAutoAccent(activity)) != null;
        // Only make the Window translucent + FLAG_SHOW_WALLPAPER when we're using live compositor blur.
        // When using the pre-blurred Lock Screen wallpaper bitmap, an OPAQUE window gives 0% GPU lag!
        boolean needTranslucentWindow = enabled && !hasLockscreenBackdrop;
        boolean showLiveWallpaper = needTranslucentWindow && FrostedGlassPrefs.isShowWallpaper(activity);

        if (!force
                && state.windowConfigured
                && state.configuredEnabled == enabled
                && state.configuredTranslucent == needTranslucentWindow
                && state.configuredWallpaper == showLiveWallpaper) {
            return;
        }

        if (Build.VERSION.SDK_INT >= 30) {
            try {
                activity.setTranslucent(needTranslucentWindow);
            } catch (Throwable ignored) {
            }
        }

        window.setFormat(needTranslucentWindow ? PixelFormat.TRANSLUCENT : PixelFormat.OPAQUE);
        window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);

        if (showLiveWallpaper) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        }

        if (enabled) {
            window.clearFlags(
                    WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                            | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION
            );
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

            try {
                window.setStatusBarColor(Color.TRANSPARENT);
                window.setNavigationBarColor(Color.TRANSPARENT);
                if (Build.VERSION.SDK_INT >= 29) {
                    window.setStatusBarContrastEnforced(false);
                    window.setNavigationBarContrastEnforced(false);
                }
            } catch (Throwable ignored) {
            }

            if (needTranslucentWindow && !state.blurApplied) {
                window.setBackgroundDrawable(createTransparentDrawable());
            }
        }

        state.windowConfigured = true;
        state.configuredEnabled = enabled;
        state.configuredTranslucent = needTranslucentWindow;
        state.configuredWallpaper = showLiveWallpaper;
    }

    /**
     * Lightweight check run after debounced layout changes (e.g. tab/fragment switches).
     * NEVER touches Window flags/translucency/format to keep 60/120fps smooth.
     */
    private static void lightMaintainGlass(Activity activity, View decor, ActivityGlassState state) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!FrostedGlassPrefs.isEnabled(activity)) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }

        // If the app overwrote status bar color on tab switch, silently clear it back to transparent.
        try {
            if (window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
            }
            if (window.getNavigationBarColor() != Color.TRANSPARENT) {
                window.setNavigationBarColor(Color.TRANSPARENT);
            }
        } catch (Throwable ignored) {
        }

        // Ensure our backdrop stays attached to DecorView if the app replaced it.
        int radiusPx = FrostedGlassPrefs.getBlurRadius(activity);
        int glassTint = FrostedGlassPrefs.getTintColor(activity);
        if (state.lockscreenDrawable != null) {
            if (decor.getBackground() != state.lockscreenDrawable) {
                decor.setBackground(state.lockscreenDrawable);
            }
        } else if (Build.VERSION.SDK_INT >= 31 && radiusPx > 0 && decor.isAttachedToWindow()) {
            if (!state.blurApplied || state.windowToken != decor.getWindowToken()) {
                applyCompositorBlur(window, decor, radiusPx, glassTint, state, false);
            } else if (state.localLayerDrawable != null && decor.getBackground() != state.localLayerDrawable) {
                decor.setBackground(state.localLayerDrawable);
            }
        }

        // Frost any newly inflated Fragment/tab containers or re-opaqued AppBars.
        int opacityPercent = FrostedGlassPrefs.getOpacityPercent(activity);
        int surfaceAlpha = Math.round(opacityPercent * 255f / 100f);
        float density = activity.getResources().getDisplayMetrics().density;
        int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
        frostViewHierarchy(decor, surfaceAlpha, density, screenWidth, FrostedGlassPrefs.isGlassBorders(activity));
    }

    private static void applyGlass(
            Activity activity,
            View decor,
            ActivityGlassState state,
            boolean forceSettingsReload
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }

        boolean enabled = FrostedGlassPrefs.isEnabled(activity);
        configureWindowIfNeeded(activity, window, state, forceSettingsReload);

        if (!enabled) {
            clearBlur(window, decor, state);
            restoreViewHierarchy(decor);
            return;
        }

        int radiusPx = FrostedGlassPrefs.getBlurRadius(activity);
        int glassTint = FrostedGlassPrefs.getTintColor(activity);
        int dimmerPercent = FrostedGlassPrefs.getDimmerPercent(activity);
        boolean grainEnabled = FrostedGlassPrefs.isGrainEnabled(activity);
        boolean autoAccent = FrostedGlassPrefs.isAutoAccent(activity);
        boolean glassBorders = FrostedGlassPrefs.isGlassBorders(activity);
        int opacityPercent = FrostedGlassPrefs.getOpacityPercent(activity);
        int surfaceAlpha = Math.round(opacityPercent * 255f / 100f);

        // Mode 1 (Default): Pre-blurred Lock Screen / custom wallpaper bitmap (zero GPU lag!).
        Drawable lockscreenBackdrop = FrostedGlassPrefs.isUseLockscreenWallpaper(activity)
                ? FrostedGlassWallpaper.getBlurredBackdropDrawable(
                        activity, radiusPx, glassTint, dimmerPercent, grainEnabled, autoAccent)
                : null;

        if (lockscreenBackdrop != null) {
            if (state.blurApplied) {
                clearBlur(window, decor, state);
            }
            if (forceSettingsReload
                    || state.lockscreenDrawable == null
                    || state.appliedRadiusPx != radiusPx
                    || state.appliedTintColor != glassTint
                    || state.appliedDimmer != dimmerPercent
                    || state.appliedGrain != grainEnabled
                    || state.appliedAutoAccent != autoAccent
                    || decor.getBackground() != state.lockscreenDrawable) {
                decor.setBackground(lockscreenBackdrop);
                state.lockscreenDrawable = lockscreenBackdrop;
                state.appliedRadiusPx = radiusPx;
                state.appliedTintColor = glassTint;
                state.appliedDimmer = dimmerPercent;
                state.appliedGrain = grainEnabled;
                state.appliedAutoAccent = autoAccent;
            }
        } else {
            state.lockscreenDrawable = null;
            // Mode 2: Live Android 12+ compositor blur (Home screen wallpaper).
            if (Build.VERSION.SDK_INT >= 31 && radiusPx > 0 && decor.isAttachedToWindow()) {
                applyCompositorBlur(window, decor, radiusPx, glassTint, state, forceSettingsReload);
            } else if (radiusPx == 0 || Build.VERSION.SDK_INT < 31) {
                if (state.blurApplied || forceSettingsReload || state.appliedTintColor != glassTint) {
                    clearBlur(window, decor, state);
                    decor.setBackground(new ColorDrawable(glassTint));
                    state.appliedTintColor = glassTint;
                }
            }
        }

        float density = activity.getResources().getDisplayMetrics().density;
        int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
        frostViewHierarchy(decor, surfaceAlpha, density, screenWidth, glassBorders);
    }

    private static void clearBlur(Window window, View decor, ActivityGlassState state) {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                window.setBackgroundBlurRadius(0);
            }
        } catch (Throwable ignored) {
        }
        if (state.localBlurDrawable != null) {
            try {
                Method setRadius = state.localBlurDrawable.getClass().getDeclaredMethod("setBlurRadius", int.class);
                setRadius.setAccessible(true);
                setRadius.invoke(state.localBlurDrawable, 0);
            } catch (Throwable ignored) {
            }
        }
        if (decor.getBackground() instanceof FrostedGlassLayerDrawable) {
            decor.setBackground(null);
        }
        state.blurApplied = false;
        state.localBlurDrawable = null;
        state.localTintDrawable = null;
        state.localLayerDrawable = null;
        state.lockscreenDrawable = null;
    }

    private static void applyCompositorBlur(
            Window window,
            View decor,
            int radiusPx,
            int glassTint,
            ActivityGlassState state,
            boolean forceRefresh
    ) {
        Object token = decor.getWindowToken();

        // Fast O(1) live update when BackgroundBlurDrawable is already attached.
        if (state.blurApplied
                && state.windowToken == token
                && state.localBlurDrawable != null
                && state.localLayerDrawable != null) {
            boolean changed = false;
            if (state.appliedRadiusPx != radiusPx) {
                try {
                    Method setRadius = state.localBlurDrawable.getClass().getDeclaredMethod("setBlurRadius", int.class);
                    setRadius.setAccessible(true);
                    setRadius.invoke(state.localBlurDrawable, radiusPx);
                    state.appliedRadiusPx = radiusPx;
                    changed = true;
                } catch (Throwable ignored) {
                }
            }
            if (state.localTintDrawable != null && state.appliedTintColor != glassTint) {
                state.localTintDrawable.setColor(glassTint);
                state.appliedTintColor = glassTint;
                changed = true;
            }
            if (decor.getBackground() != state.localLayerDrawable) {
                decor.setBackground(state.localLayerDrawable);
                changed = true;
            }
            if (changed || forceRefresh) {
                decor.invalidate();
            }
            return;
        }

        // Tier 1: Real Android 12+ BackgroundBlurDrawable via ViewRootImpl.
        Drawable blurDrawable = createBackgroundBlurDrawable(decor, radiusPx);
        if (blurDrawable != null) {
            try {
                window.setBackgroundBlurRadius(0);
            } catch (Throwable ignored) {
            }
            ColorDrawable tintOverlay = new ColorDrawable(glassTint);
            FrostedGlassLayerDrawable combined = new FrostedGlassLayerDrawable(
                    new Drawable[]{blurDrawable, tintOverlay},
                    blurDrawable
            );
            decor.setBackground(combined);
            decor.invalidate();

            state.blurApplied = true;
            state.appliedRadiusPx = radiusPx;
            state.appliedTintColor = glassTint;
            state.windowToken = token;
            state.localBlurDrawable = blurDrawable;
            state.localTintDrawable = tintOverlay;
            state.localLayerDrawable = combined;
            return;
        }

        // Tier 2: Xiaomi / HyperOS / MIUI RenderNode blur fallback.
        if (tryApplyMiuiRenderNodeBlur(window, decor, radiusPx, glassTint)) {
            state.blurApplied = true;
            state.appliedRadiusPx = radiusPx;
            state.appliedTintColor = glassTint;
            state.windowToken = token;
            return;
        }

        // Tier 3: Standard Android 12+ public Window.setBackgroundBlurRadius fallback.
        try {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            window.setBackgroundDrawable(createTransparentDrawable());
            window.setBackgroundBlurRadius(radiusPx);
            decor.setBackground(new ColorDrawable(glassTint));
            decor.invalidate();

            state.blurApplied = true;
            state.appliedRadiusPx = radiusPx;
            state.appliedTintColor = glassTint;
            state.windowToken = token;
        } catch (Throwable ignored) {
        }
    }

    private static Drawable createBackgroundBlurDrawable(View target, int radiusPx) {
        try {
            ensureHiddenApiAccess();
            Method getViewRoot = View.class.getDeclaredMethod("getViewRootImpl");
            getViewRoot.setAccessible(true);
            Object viewRoot = getViewRoot.invoke(target);
            if (viewRoot == null) {
                return null;
            }
            Method create = viewRoot.getClass().getDeclaredMethod("createBackgroundBlurDrawable");
            create.setAccessible(true);
            Object drawable = create.invoke(viewRoot);
            if (!(drawable instanceof Drawable)) {
                return null;
            }
            Method setRadius = drawable.getClass().getDeclaredMethod("setBlurRadius", int.class);
            setRadius.setAccessible(true);
            setRadius.invoke(drawable, radiusPx);

            Method setVisible = drawable.getClass().getDeclaredMethod(
                    "setVisible", boolean.class, boolean.class);
            setVisible.setAccessible(true);
            setVisible.invoke(drawable, true, false);
            return (Drawable) drawable;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean tryApplyMiuiRenderNodeBlur(
            Window window,
            View decor,
            int radiusPx,
            int glassTint
    ) {
        try {
            ensureHiddenApiAccess();
            Field renderNodeField = View.class.getDeclaredField("mRenderNode");
            renderNodeField.setAccessible(true);
            Object renderNode = renderNodeField.get(decor);
            if (renderNode == null) {
                return false;
            }
            Class<?> cls = renderNode.getClass();
            Method setMode = cls.getDeclaredMethod("setBackgroundBlurMode", int.class);
            Method setRadius = cls.getDeclaredMethod("setBackgroundBlurRadius", int.class);
            Method setScale = cls.getDeclaredMethod("setBackgroundBlurScaleRatio", float.class);
            setMode.setAccessible(true);
            setRadius.setAccessible(true);
            setScale.setAccessible(true);

            boolean modeApplied = Boolean.TRUE.equals(setMode.invoke(renderNode, 1));
            boolean radiusApplied = Boolean.TRUE.equals(setRadius.invoke(renderNode, radiusPx));
            setScale.invoke(renderNode, 0.5f);

            try {
                Method enhance = cls.getDeclaredMethod("setMiBackgroundBlurEnhanceFlag", int.class);
                enhance.setAccessible(true);
                enhance.invoke(renderNode, 1);
            } catch (Throwable ignored) {
            }

            if (modeApplied || radiusApplied) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                window.setBackgroundDrawable(createTransparentDrawable());
                window.setBackgroundBlurRadius(radiusPx);
                decor.setBackground(new ColorDrawable(glassTint));
                decor.invalidate();
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void frostViewHierarchy(
            View decor, int surfaceAlpha, float density, int screenWidth, boolean glassBorders
    ) {
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        int minWidthPx = (int) (48f * density);
        int minHeightPx = (int) (24f * density);
        int wideBackdropMinPx = Math.round(screenWidth * 0.6f);

        ViewGroup decorGroup = (ViewGroup) decor;
        for (int i = 0; i < decorGroup.getChildCount(); i++) {
            View child = decorGroup.getChildAt(i);
            if (child == null || child.getTag() == UniversalHub.HUB_VIEW_TAG) {
                continue;
            }

            int id = child.getId();
            if (id == android.R.id.statusBarBackground || id == android.R.id.navigationBarBackground) {
                if (surfaceAlpha < 255) {
                    applyColorTarget(child, 0);
                } else {
                    restoreSingleView(child);
                }
                continue;
            }

            traverseAndFrost(child, 1, surfaceAlpha, minWidthPx, minHeightPx, wideBackdropMinPx, density, glassBorders);
        }
    }

    private static void traverseAndFrost(
            View view,
            int depth,
            int surfaceAlpha,
            int minWidthPx,
            int minHeightPx,
            int wideBackdropMinPx,
            float density,
            boolean glassBorders
    ) {
        if (view == null
                || depth > MAX_TRAVERSAL_DEPTH
                || view.getVisibility() == View.GONE
                || view.getTag() == UniversalHub.HUB_VIEW_TAG) {
            return;
        }

        if (view instanceof ImageView
                || view instanceof SurfaceView
                || view instanceof TextureView
                || view instanceof WebView
                || view instanceof VideoView) {
            return;
        }

        if (view.getClass() == View.class) {
            int width = view.getWidth();
            int height = view.getHeight();
            if ((width == 0 && height == 0) || (width >= wideBackdropMinPx && height >= minHeightPx)) {
                frostContainerBackground(view, surfaceAlpha);
            }
            return;
        }

        if (view instanceof ViewGroup) {
            String className = view.getClass().getName();
            boolean isTopBarOrChrome = isTopOrBottomBar(className);

            if (surfaceAlpha < 255) {
                clearOpaqueChromeScrims(view, className, surfaceAlpha);
            }

            if (isTopBarOrChrome) {
                applyGlassEdgeHighlight(view, glassBorders && surfaceAlpha < 255, density);
            }

            int width = view.getWidth();
            int height = view.getHeight();
            boolean isLargeEnough = isTopBarOrChrome
                    || (width == 0 && height == 0)
                    || (width >= minWidthPx && height >= minHeightPx);

            if (isLargeEnough) {
                int targetAlpha;
                if (surfaceAlpha >= 255) {
                    targetAlpha = 255;
                } else if (view.getId() == android.R.id.content) {
                    targetAlpha = 0;
                } else if (depth <= 4 || isTopBarOrChrome) {
                    targetAlpha = surfaceAlpha;
                } else {
                    targetAlpha = Math.min(220, surfaceAlpha + 25);
                }
                frostContainerBackground(view, targetAlpha);
            }

            if (view instanceof AdapterView || className.endsWith("RecyclerView")) {
                return;
            }

            ViewGroup group = (ViewGroup) view;
            int childCount = group.getChildCount();
            for (int i = 0; i < childCount; i++) {
                traverseAndFrost(group.getChildAt(i), depth + 1, surfaceAlpha, minWidthPx, minHeightPx, wideBackdropMinPx, density, glassBorders);
            }
        }
    }

    private static void applyGlassEdgeHighlight(View view, boolean enable, float density) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return;
        }
        try {
            Drawable fg = view.getForeground();
            if (!enable) {
                if (fg instanceof GlassEdgeDrawable) {
                    view.setForeground(null);
                }
                return;
            }
            if (fg == null) {
                view.setForeground(new GlassEdgeDrawable(density));
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class GlassEdgeDrawable extends GradientDrawable {
        GlassEdgeDrawable(float density) {
            setShape(RECTANGLE);
            setColor(Color.TRANSPARENT);
            setStroke(Math.max(1, Math.round(1f * density)), 0x2EFFFFFF);
        }
    }

    private static boolean isTopOrBottomBar(String className) {
        return className.contains("AppBarLayout")
                || className.contains("Toolbar")
                || className.contains("ActionBarContainer")
                || className.contains("ActionBarOverlayLayout")
                || className.contains("BottomNavigationView")
                || className.contains("NavigationBarView")
                || className.contains("TabLayout");
    }

    private static void clearOpaqueChromeScrims(View view, String className, int surfaceAlpha) {
        try {
            if (className.endsWith("AppBarLayout")) {
                // Material Components AppBarLayout draws an opaque statusBarForeground over the status bar!
                try {
                    Method setStatusFg = view.getClass().getMethod("setStatusBarForeground", Drawable.class);
                    setStatusFg.invoke(view, (Object) null);
                } catch (Throwable ignored) {
                }
                try {
                    Method setStatusFgColor = view.getClass().getMethod("setStatusBarForegroundColor", int.class);
                    setStatusFgColor.invoke(view, Color.TRANSPARENT);
                } catch (Throwable ignored) {
                }
            } else if (className.endsWith("CoordinatorLayout")) {
                Method setStatusBarBg = view.getClass().getMethod("setStatusBarBackgroundColor", int.class);
                setStatusBarBg.invoke(view, Color.TRANSPARENT);
            } else if (className.endsWith("CollapsingToolbarLayout")) {
                Method setStatusScrim = view.getClass().getMethod("setStatusBarScrimColor", int.class);
                setStatusScrim.invoke(view, Color.TRANSPARENT);
                Method setContentScrim = view.getClass().getMethod("setContentScrimColor", int.class);
                setContentScrim.invoke(view, (surfaceAlpha << 24));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void frostContainerBackground(View view, int targetAlpha) {
        // Also modulate opaque backgroundTintList (used heavily on Material 3 Toolbars/AppBars).
        ColorStateList tintList = view.getBackgroundTintList();
        if (tintList != null) {
            if (!ORIGINAL_TINTS.containsKey(view)) {
                ORIGINAL_TINTS.put(view, tintList);
            }
            ColorStateList origTint = ORIGINAL_TINTS.get(view);
            int origColor = origTint.getDefaultColor();
            int desiredAlpha = Math.min(Color.alpha(origColor), targetAlpha);
            int desiredColor = (desiredAlpha << 24) | (origColor & 0x00FFFFFF);
            if (tintList.getDefaultColor() != desiredColor) {
                view.setBackgroundTintList(ColorStateList.valueOf(desiredColor));
            }
        }

        Drawable bg = view.getBackground();
        if (bg == null || bg instanceof FrostedGlassLayerDrawable) {
            return;
        }

        if (bg instanceof ColorDrawable) {
            applyColorTarget(view, targetAlpha);
            return;
        }

        frostDrawableAlpha(view, bg, targetAlpha);
    }

    private static void applyColorTarget(View view, int targetAlpha) {
        Drawable bg = view.getBackground();
        if (!(bg instanceof ColorDrawable)) {
            return;
        }
        int currentColor = ((ColorDrawable) bg).getColor();
        Integer stored = ORIGINAL_COLORS.get(view);
        if (stored == null) {
            stored = currentColor;
            ORIGINAL_COLORS.put(view, stored);
        }
        int origAlpha = Color.alpha(stored);
        int finalAlpha = Math.min(origAlpha, targetAlpha);
        int desiredColor = (finalAlpha << 24) | (stored & 0x00FFFFFF);
        if (currentColor != desiredColor) {
            view.setBackground(new ColorDrawable(desiredColor));
        }
    }

    private static void frostDrawableAlpha(View view, Drawable bg, int targetAlpha) {
        Drawable effective = bg;
        int unwrapDepth = 0;
        while (effective instanceof DrawableWrapper && unwrapDepth < 3) {
            Drawable inner = ((DrawableWrapper) effective).getDrawable();
            if (inner == null) {
                break;
            }
            effective = inner;
            unwrapDepth++;
        }

        String name = effective.getClass().getName();
        boolean supported = (effective instanceof GradientDrawable)
                || (effective instanceof ColorDrawable)
                || (effective instanceof LayerDrawable)
                || name.endsWith("MaterialShapeDrawable");

        if (!supported) {
            return;
        }

        Integer origAlpha = ORIGINAL_ALPHAS.get(view);
        if (origAlpha == null) {
            origAlpha = bg.getAlpha();
            ORIGINAL_ALPHAS.put(view, origAlpha);
        }
        int desiredAlpha = Math.min(origAlpha, targetAlpha);
        if (bg.getAlpha() != desiredAlpha) {
            bg.mutate().setAlpha(desiredAlpha);
        }
    }

    private static void restoreViewHierarchy(View decor) {
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        traverseAndRestore(decor, 0);
    }

    private static void traverseAndRestore(View view, int depth) {
        if (view == null
                || depth > MAX_TRAVERSAL_DEPTH + 1
                || view.getTag() == UniversalHub.HUB_VIEW_TAG) {
            return;
        }
        restoreSingleView(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                traverseAndRestore(group.getChildAt(i), depth + 1);
            }
        }
    }

    private static void restoreSingleView(View view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && view.getForeground() instanceof GlassEdgeDrawable) {
            view.setForeground(null);
        }
        ColorStateList origTint = ORIGINAL_TINTS.get(view);
        if (origTint != null) {
            view.setBackgroundTintList(origTint);
        }
        Integer origColor = ORIGINAL_COLORS.get(view);
        if (origColor != null && view.getBackground() instanceof ColorDrawable) {
            view.setBackground(new ColorDrawable(origColor));
        }
        Integer origAlpha = ORIGINAL_ALPHAS.get(view);
        if (origAlpha != null && view.getBackground() != null) {
            view.getBackground().mutate().setAlpha(origAlpha);
        }
    }

    private static GradientDrawable createTransparentDrawable() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(Color.TRANSPARENT);
        return drawable;
    }

    /**
     * Debounced layout observer that ONLY runs lightweight view frosting + blur attachment checks
     * (never Window re-configuration), keeping navigation/tab switches frosted without lag.
     */
    private static final class ActivityGlassState
            implements ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {

        private final Activity activity;
        private final View decor;
        private boolean scheduled;
        boolean windowConfigured;
        boolean configuredEnabled;
        boolean configuredTranslucent;
        boolean configuredWallpaper;
        boolean blurApplied;
        int appliedRadiusPx;
        int appliedTintColor;
        int appliedDimmer;
        boolean appliedGrain;
        boolean appliedAutoAccent;
        Object windowToken;
        Drawable localBlurDrawable;
        ColorDrawable localTintDrawable;
        FrostedGlassLayerDrawable localLayerDrawable;
        Drawable lockscreenDrawable;

        private final Runnable maintainRunnable = new Runnable() {
            @Override
            public void run() {
                scheduled = false;
                try {
                    lightMaintainGlass(activity, decor, ActivityGlassState.this);
                } catch (Throwable ignored) {
                }
            }
        };

        ActivityGlassState(Activity activity, View decor) {
            this.activity = activity;
            this.decor = decor;
        }

        void attach() {
            decor.addOnAttachStateChangeListener(this);
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.addOnGlobalLayoutListener(this);
            }
        }

        void detach() {
            decor.removeCallbacks(maintainRunnable);
            decor.removeOnAttachStateChangeListener(this);
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(this);
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            blurApplied = false;
            decor.post(maintainRunnable);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            blurApplied = false;
        }

        @Override
        public void onGlobalLayout() {
            if (!scheduled) {
                scheduled = true;
                decor.postDelayed(maintainRunnable, LAYOUT_DEBOUNCE_MS);
            }
        }
    }
}
