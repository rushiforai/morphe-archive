package app.frostedglass.extension;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.BitmapShader;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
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
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.SearchView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.VideoView;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import app.frostedglass.extension.hub.UniversalHub;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Universal iOS 26 Liquid Glass Engine:
 * - Covers ALL surfaces across any Android app:
 *   1. Window backdrop & edge-to-edge transparent status/navigation bars
 *   2. Top & bottom navigation chrome (AppBarLayout, Toolbar, BottomNavigationView, TabLayout, NavigationView)
 *   3. Cards, panels, sheets & list items (including live RecyclerView/AdapterView children via chained hierarchy hooks)
 *   4. Interactive controls (Buttons, FABs, Chips, SearchBars, EditTexts) with touch-reactive liquid bloom
 *   5. Sub-windows: AlertDialogs, MaterialAlertDialogs, BottomSheetDialogs, PopupWindows, and Menus via WindowManagerGlobal
 * - Uses hardware AGSL optical refraction + chromatic dispersion + tilt-reactive Fresnel rims on API 33+,
 *   with a multi-pass optical Canvas fallback on API 26-32.
 * - Cleanly preserves original padding, elevation outlines, and restores every view when toggled off.
 */
public final class FrostedGlassManager {

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final AtomicBoolean HIDDEN_API_READY = new AtomicBoolean(false);
    private static final AtomicInteger CONFIG_GENERATION = new AtomicInteger(1);

    private static final long LAYOUT_DEBOUNCE_MS = 180L;
    private static final int MAX_TRAVERSAL_DEPTH = 28;

    private static final WeakHashMap<View, SavedViewStyle> SAVED_STYLES = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, Boolean> HOOKED_CONTAINERS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, ActivityGlassState> STATES = new WeakHashMap<>();

    private static volatile GlassConfig latestConfig;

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
                return "Liquid Glass";
            }

            @Override
            public int getOrder() {
                return 10;
            }

            @Override
            public View createContentView(Activity activity, Runnable refreshHub) {
                return FrostedGlassControls.buildGlassTabView(activity, () -> {
                    CONFIG_GENERATION.incrementAndGet();
                    refreshActivity(activity, true);
                });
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
                boolean tiltOn = FrostedGlassPrefs.isEnabled(activity)
                        && FrostedGlassPrefs.isTiltMotionEnabled(activity);
                LiquidGlassMotion.onActivityResumed(activity, tiltOn);
                refreshActivity(activity, false);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                LiquidGlassMotion.onActivityPaused();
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

    /**
     * Called by UniversalHub when window focus changes (e.g., Dialog/Popup/BottomSheet opens)
     * so secondary windows receive Liquid Glass immediately.
     */
    public static void onWindowFocusChanged(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            Window w = activity.getWindow();
            if (w == null || w.getDecorView() == null) {
                return;
            }
            w.getDecorView().postDelayed(() -> {
                try {
                    if (!activity.isFinishing() && !activity.isDestroyed()
                            && FrostedGlassPrefs.isEnabled(activity)) {
                        GlassConfig cfg = buildConfig(activity);
                        latestConfig = cfg;
                        glassifyAuxiliaryWindows(activity, w.getDecorView(), cfg);
                    }
                } catch (Throwable ignored) {
                }
            }, 60L);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Creates a LiquidGlassDrawable matching current user settings for UniversalHub UI elements.
     */
    public static Drawable createHubGlassDrawable(
            Activity activity,
            View hostView,
            LiquidGlassDrawable.SurfaceKind kind,
            float cornerRadiusDp,
            boolean autoPill,
            int customTintOverride
    ) {
        float density = activity.getResources().getDisplayMetrics().density;
        GlassConfig cfg = buildConfig(activity);
        LiquidGlassDrawable drawable = new LiquidGlassDrawable(
                hostView,
                kind,
                density,
                cornerRadiusDp * density,
                autoPill
        );
        int tint = customTintOverride != 0 ? customTintOverride : computeSurfaceTint(cfg, kind, 0, false);
        float opacity = computeGlassOpacity(cfg, kind);
        drawable.updateStyle(
                tint,
                cfg.refraction,
                cfg.dispersion,
                Math.max(0.65f, cfg.specular),
                opacity,
                cfg.isDarkScene,
                cfg.refractionShader
        );
        return drawable;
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
            if (forceSettingsReload) {
                UniversalHub.refreshFloatingButtonStyle(activity);
            }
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

    private static GlassConfig buildConfig(Activity activity) {
        boolean enabled = FrostedGlassPrefs.isEnabled(activity);
        int radiusPx = FrostedGlassPrefs.getBlurRadius(activity);
        int opacityPercent = FrostedGlassPrefs.getOpacityPercent(activity);
        int surfaceAlpha = Math.round(opacityPercent * 255f / 100f);
        int tintColor = FrostedGlassPrefs.getTintColor(activity);
        int dimmerPercent = FrostedGlassPrefs.getDimmerPercent(activity);
        boolean grainEnabled = FrostedGlassPrefs.isGrainEnabled(activity);
        boolean autoAccent = FrostedGlassPrefs.isAutoAccent(activity);
        boolean glassBorders = FrostedGlassPrefs.isGlassBorders(activity);
        float refraction = FrostedGlassPrefs.getRefractionPercent(activity) / 100f;
        float specular = glassBorders ? (FrostedGlassPrefs.getSpecularPercent(activity) / 100f) : 0f;
        float dispersion = FrostedGlassPrefs.isDispersionEnabled(activity) ? 0.72f : 0f;
        boolean tiltMotion = FrostedGlassPrefs.isTiltMotionEnabled(activity);
        boolean allSurfaces = FrostedGlassPrefs.isAllSurfacesEnabled(activity);
        boolean useLockscreen = FrostedGlassPrefs.isUseLockscreenWallpaper(activity);

        float density = activity.getResources().getDisplayMetrics().density;
        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        int screenH = activity.getResources().getDisplayMetrics().heightPixels;

        BitmapShader refractShader = null;
        if (enabled && useLockscreen) {
            refractShader = FrostedGlassWallpaper.getRefractionShader(
                    activity, screenW, screenH, radiusPx, tintColor, dimmerPercent, grainEnabled, autoAccent);
        }

        boolean isDarkScene;
        if (refractShader != null) {
            isDarkScene = FrostedGlassWallpaper.isSceneDark(tintColor);
        } else {
            int uiMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            isDarkScene = (uiMode == Configuration.UI_MODE_NIGHT_YES)
                    || (Color.alpha(tintColor) > 40 && computeLuma(tintColor) < 0.5f);
        }

        int resolvedTint = tintColor;
        if (autoAccent && FrostedGlassWallpaper.getCachedAccentColor() != 0) {
            int a = Math.max(0x1C, Color.alpha(tintColor));
            resolvedTint = (a << 24) | (FrostedGlassWallpaper.getCachedAccentColor() & 0x00FFFFFF);
        }

        return new GlassConfig(
                CONFIG_GENERATION.get(),
                enabled,
                radiusPx,
                surfaceAlpha,
                resolvedTint,
                tintColor,
                dimmerPercent,
                grainEnabled,
                autoAccent,
                glassBorders,
                refraction,
                dispersion,
                specular,
                tiltMotion,
                allSurfaces,
                isDarkScene,
                refractShader,
                density,
                screenW,
                screenH
        );
    }

    /**
     * Configures Window translucency, wallpaper flag, and edge-to-edge transparent system bars
     * ONLY once per Activity or when enabled/wallpaper mode changes.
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
     * Lightweight maintenance pass run after debounced layout changes (e.g., Fragment/tab switches).
     * Never touches Window flags/format to keep 60/120fps scrolling butter-smooth.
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

        try {
            if (window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
            }
            if (window.getNavigationBarColor() != Color.TRANSPARENT) {
                window.setNavigationBarColor(Color.TRANSPARENT);
            }
        } catch (Throwable ignored) {
        }

        GlassConfig cfg = buildConfig(activity);
        latestConfig = cfg;

        if (state.lockscreenDrawable != null) {
            if (decor.getBackground() != state.lockscreenDrawable) {
                decor.setBackground(state.lockscreenDrawable);
            }
        } else if (Build.VERSION.SDK_INT >= 31 && cfg.radiusPx > 0 && decor.isAttachedToWindow()) {
            if (!state.blurApplied || state.windowToken != decor.getWindowToken()) {
                applyCompositorBlur(window, decor, cfg.radiusPx, cfg.resolvedTint, state, false);
            } else if (state.localLayerDrawable != null && decor.getBackground() != state.localLayerDrawable) {
                decor.setBackground(state.localLayerDrawable);
            }
        }

        applyLiquidGlassHierarchy(decor, cfg, false);
        if (cfg.allSurfaces) {
            glassifyAuxiliaryWindows(activity, decor, cfg);
        }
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
        LiquidGlassMotion.setEnabled(activity, enabled && FrostedGlassPrefs.isTiltMotionEnabled(activity));
        configureWindowIfNeeded(activity, window, state, forceSettingsReload);

        if (!enabled) {
            clearBlur(window, decor, state);
            restoreViewHierarchy(decor);
            restoreAuxiliaryWindows(decor);
            return;
        }

        GlassConfig cfg = buildConfig(activity);
        latestConfig = cfg;

        Drawable lockscreenBackdrop = FrostedGlassPrefs.isUseLockscreenWallpaper(activity)
                ? FrostedGlassWallpaper.getBlurredBackdropDrawable(
                        activity, cfg.radiusPx, cfg.rawTint, cfg.dimmerPercent, cfg.grainEnabled, cfg.autoAccent)
                : null;

        if (lockscreenBackdrop != null) {
            if (state.blurApplied) {
                clearBlur(window, decor, state);
            }
            if (forceSettingsReload
                    || state.lockscreenDrawable == null
                    || state.appliedRadiusPx != cfg.radiusPx
                    || state.appliedTintColor != cfg.rawTint
                    || state.appliedDimmer != cfg.dimmerPercent
                    || state.appliedGrain != cfg.grainEnabled
                    || state.appliedAutoAccent != cfg.autoAccent
                    || decor.getBackground() != state.lockscreenDrawable) {
                decor.setBackground(lockscreenBackdrop);
                state.lockscreenDrawable = lockscreenBackdrop;
                state.appliedRadiusPx = cfg.radiusPx;
                state.appliedTintColor = cfg.rawTint;
                state.appliedDimmer = cfg.dimmerPercent;
                state.appliedGrain = cfg.grainEnabled;
                state.appliedAutoAccent = cfg.autoAccent;
            }
        } else {
            state.lockscreenDrawable = null;
            if (Build.VERSION.SDK_INT >= 31 && cfg.radiusPx > 0 && decor.isAttachedToWindow()) {
                applyCompositorBlur(window, decor, cfg.radiusPx, cfg.resolvedTint, state, forceSettingsReload);
            } else if (cfg.radiusPx == 0 || Build.VERSION.SDK_INT < 31) {
                if (state.blurApplied || forceSettingsReload || state.appliedTintColor != cfg.resolvedTint) {
                    clearBlur(window, decor, state);
                    decor.setBackground(new ColorDrawable(cfg.resolvedTint));
                    state.appliedTintColor = cfg.resolvedTint;
                }
            }
        }

        applyLiquidGlassHierarchy(decor, cfg, forceSettingsReload);
        if (cfg.allSurfaces) {
            glassifyAuxiliaryWindows(activity, decor, cfg);
        }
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
        Drawable blurDrawable = createBackgroundBlurDrawable(decor, radiusPx, 0f);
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

    static Drawable createBackgroundBlurDrawable(View target, int radiusPx, float cornerRadiusPx) {
        if (Build.VERSION.SDK_INT < 31 || target == null || !target.isAttachedToWindow()) {
            return null;
        }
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

            if (cornerRadiusPx > 0f) {
                try {
                    Method setCorner = drawable.getClass().getDeclaredMethod("setCornerRadius", float.class);
                    setCorner.setAccessible(true);
                    setCorner.invoke(drawable, cornerRadiusPx);
                } catch (Throwable ignored) {
                }
            }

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

    // -------------------------------------------------------------------------
    // Full-Hierarchy & Multi-Surface Liquid Glass Engine
    // -------------------------------------------------------------------------

    private static void applyLiquidGlassHierarchy(View root, GlassConfig cfg, boolean force) {
        if (!(root instanceof ViewGroup)) {
            return;
        }
        ViewGroup rootGroup = (ViewGroup) root;
        for (int i = 0; i < rootGroup.getChildCount(); i++) {
            View child = rootGroup.getChildAt(i);
            if (child == null || child.getTag() == UniversalHub.HUB_VIEW_TAG) {
                continue;
            }

            int id = child.getId();
            if (id == android.R.id.statusBarBackground || id == android.R.id.navigationBarBackground) {
                if (cfg.surfaceAlpha < 255) {
                    makeViewBackgroundTransparent(child, cfg.generation);
                } else {
                    restoreSingleView(child);
                }
                continue;
            }

            traverseAndGlassify(child, 1, cfg, force, false);
        }
    }

    private static void traverseAndGlassify(
            View view,
            int depth,
            GlassConfig cfg,
            boolean force,
            boolean insideListOrSheet
    ) {
        if (view == null
                || depth > MAX_TRAVERSAL_DEPTH
                || view.getVisibility() == View.GONE
                || view.getTag() == UniversalHub.HUB_VIEW_TAG) {
            return;
        }

        if (isProtectedMediaOrNativeControl(view)) {
            return;
        }

        String className = view.getClass().getName();
        int width = view.getWidth();
        int height = view.getHeight();
        int minThinPx = Math.max(4, Math.round(14f * cfg.density));

        // Plain View.class: only clear wide opaque backdrop scrims (never tiny dividers/dots).
        if (view.getClass() == View.class) {
            int wideMin = Math.round(cfg.screenWidth * 0.6f);
            if ((width == 0 && height == 0) || (width >= wideMin && height >= minThinPx)) {
                if (cfg.surfaceAlpha < 255) {
                    makeViewBackgroundTransparent(view, cfg.generation);
                }
            }
            return;
        }

        boolean isListContainer = (view instanceof AdapterView)
                || className.endsWith("RecyclerView");
        boolean isScrollOrPager = isListContainer
                || className.endsWith("ScrollView")
                || className.endsWith("NestedScrollView")
                || className.endsWith("HorizontalScrollView")
                || className.endsWith("ViewPager")
                || className.endsWith("ViewPager2")
                || className.endsWith("SwipeRefreshLayout")
                || className.endsWith("FragmentContainerView");

        if (view instanceof ViewGroup) {
            if (cfg.surfaceAlpha < 255) {
                clearOpaqueChromeScrims(view, className, cfg.surfaceAlpha);
            }

            boolean isTopOrBottomChrome = isTopOrBottomBar(className);
            boolean isNavDrawer = className.endsWith("NavigationView")
                    || className.contains("NavigationRailView");
            boolean isCard = isCardContainer(className);
            boolean isSheet = isSheetOrDialogContainer(className);
            boolean isInputContainer = className.endsWith("TextInputLayout")
                    || className.endsWith("SearchBar")
                    || (view instanceof SearchView)
                    || className.endsWith("SearchView");
            boolean isFullScreenScaffold = (view.getId() == android.R.id.content)
                    || isScrollOrPager
                    || className.endsWith("CoordinatorLayout")
                    || className.endsWith("DrawerLayout")
                    || (depth <= 3
                        && !isTopOrBottomChrome
                        && !isCard
                        && !isSheet
                        && !isNavDrawer
                        && !isInputContainer
                        && (width == 0 || width >= cfg.screenWidth * 0.88f)
                        && (height == 0 || height >= cfg.screenHeight * 0.65f));

            if (cfg.surfaceAlpha >= 255) {
                restoreSingleView(view);
            } else if (isTopOrBottomChrome || isNavDrawer) {
                applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.CHROME_BAR, cfg, force, false);
            } else if (isSheet) {
                applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.DIALOG_SHEET, cfg, force, false);
            } else if (isInputContainer) {
                applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.INPUT_FIELD, cfg, force, true);
            } else if (isCard) {
                applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.CARD, cfg, force, false);
            } else if (isFullScreenScaffold) {
                // Full-screen structural containers become crystal transparent so there is zero muddy stacking!
                makeViewBackgroundTransparent(view, cfg.generation);
            } else if (cfg.allSurfaces) {
                // Any other container (e.g. list item card, settings group, pill bar, floating panel)
                // that has a visible non-transparent background becomes an authentic Liquid Glass surface.
                boolean sizeOk = (width == 0 && height == 0)
                        || (width >= Math.round(32f * cfg.density) && height >= minThinPx);
                if (sizeOk && hasVisibleSurfaceBackground(view)) {
                    LiquidGlassDrawable.SurfaceKind kind = insideListOrSheet
                            ? LiquidGlassDrawable.SurfaceKind.LIST_ITEM
                            : LiquidGlassDrawable.SurfaceKind.CARD;
                    applyLiquidSurface(view, kind, cfg, force, false);
                }
            } else {
                // Legacy/minimal mode: gently fade containers
                makeViewBackgroundTransparent(view, cfg.generation);
            }

            // Hook RecyclerView / AdapterView dynamically so newly recycled items get Liquid Glass on attach.
            if (cfg.allSurfaces && isListContainer) {
                hookDynamicChildAttach((ViewGroup) view);
            }

            // Recurse into ALL children (including RecyclerView items when allSurfaces is enabled!).
            if (!isListContainer || cfg.allSurfaces) {
                ViewGroup group = (ViewGroup) view;
                int childCount = group.getChildCount();
                boolean childInList = insideListOrSheet || isListContainer || isSheet;
                for (int i = 0; i < childCount; i++) {
                    traverseAndGlassify(group.getChildAt(i), depth + 1, cfg, force, childInList);
                }
            }
            return;
        }

        // Leaf interactive surfaces (Buttons, FABs, Chips, Inputs, Pill badges)
        if (!cfg.allSurfaces || cfg.surfaceAlpha >= 255) {
            return;
        }

        boolean sizeOk = (width == 0 && height == 0)
                || (width >= Math.round(28f * cfg.density) && height >= Math.round(20f * cfg.density));
        if (!sizeOk) {
            return;
        }

        if (isFabClass(className)) {
            applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.FLOATING_PILL, cfg, force, true);
        } else if (isChipClass(className)) {
            applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.BUTTON, cfg, force, true);
        } else if (view instanceof EditText || view instanceof AutoCompleteTextView) {
            if (hasVisibleSurfaceBackground(view)) {
                applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.INPUT_FIELD, cfg, force, false);
            }
        } else if (view instanceof Button) {
            if (hasVisibleSurfaceBackground(view)) {
                applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.BUTTON, cfg, force, false);
            }
        } else if (view instanceof TextView) {
            // Only glassify TextViews that have an explicit rounded pill/card background (not plain labels!).
            if (hasExplicitRoundedPillBackground(view)) {
                applyLiquidSurface(view, LiquidGlassDrawable.SurfaceKind.BUTTON, cfg, force, false);
            }
        }
    }

    /**
     * Discovers all attached secondary windows in the current app process (AlertDialogs,
     * BottomSheetDialogs, PopupWindows, Dropdowns, Context & Overflow Menus) via WindowManagerGlobal
     * and applies authentic Liquid Glass styling to them.
     */
    @SuppressWarnings("unchecked")
    private static void glassifyAuxiliaryWindows(Activity activity, View activityDecor, GlassConfig cfg) {
        try {
            ensureHiddenApiAccess();
            Class<?> wmgClass = Class.forName("android.view.WindowManagerGlobal");
            Method getInstance = wmgClass.getDeclaredMethod("getInstance");
            getInstance.setAccessible(true);
            Object wmg = getInstance.invoke(null);
            if (wmg == null) {
                return;
            }
            Field viewsField = wmgClass.getDeclaredField("mViews");
            viewsField.setAccessible(true);
            Object viewsObj = viewsField.get(wmg);
            if (!(viewsObj instanceof List)) {
                return;
            }
            List<View> roots = (List<View>) viewsObj;
            int count = roots.size();
            for (int i = 0; i < count; i++) {
                View root = roots.get(i);
                if (root == null
                        || root == activityDecor
                        || root.getTag() == UniversalHub.HUB_VIEW_TAG
                        || !root.isAttachedToWindow()) {
                    continue;
                }
                if (isKnownActivityDecor(root)) {
                    continue;
                }
                styleAuxiliaryWindowRoot(root, cfg);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private static void restoreAuxiliaryWindows(View activityDecor) {
        try {
            ensureHiddenApiAccess();
            Class<?> wmgClass = Class.forName("android.view.WindowManagerGlobal");
            Method getInstance = wmgClass.getDeclaredMethod("getInstance");
            getInstance.setAccessible(true);
            Object wmg = getInstance.invoke(null);
            if (wmg == null) {
                return;
            }
            Field viewsField = wmgClass.getDeclaredField("mViews");
            viewsField.setAccessible(true);
            Object viewsObj = viewsField.get(wmg);
            if (!(viewsObj instanceof List)) {
                return;
            }
            List<View> roots = (List<View>) viewsObj;
            for (int i = 0; i < roots.size(); i++) {
                View root = roots.get(i);
                if (root != null && root != activityDecor && root.getTag() != UniversalHub.HUB_VIEW_TAG) {
                    restoreViewHierarchy(root);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isKnownActivityDecor(View root) {
        for (ActivityGlassState state : STATES.values()) {
            if (state != null && state.decor == root) {
                return true;
            }
        }
        return false;
    }

    private static void styleAuxiliaryWindowRoot(View root, GlassConfig cfg) {
        String name = root.getClass().getName();
        boolean isPopup = name.contains("PopupDecorView") || name.contains("Popup");
        LiquidGlassDrawable.SurfaceKind rootKind = isPopup
                ? LiquidGlassDrawable.SurfaceKind.POPUP_MENU
                : LiquidGlassDrawable.SurfaceKind.DIALOG_SHEET;

        // If the popup/dialog root itself carries a visible surface background, turn it into Liquid Glass
        // (and stack Android 12+ hardware BackgroundBlurDrawable behind it when available!).
        if (hasVisibleSurfaceBackground(root)) {
            applyLiquidSurfaceWithOptionalBlur(root, rootKind, cfg);
        } else if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            if (vg.getChildCount() == 1) {
                View onlyChild = vg.getChildAt(0);
                if (onlyChild != null && onlyChild.getTag() != UniversalHub.HUB_VIEW_TAG
                        && hasVisibleSurfaceBackground(onlyChild)) {
                    applyLiquidSurfaceWithOptionalBlur(onlyChild, rootKind, cfg);
                }
            }
        }

        // Recursively apply Liquid Glass to panels, cards, inputs, and buttons inside the dialog/popup.
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                traverseAndGlassify(vg.getChildAt(i), 1, cfg, false, true);
            }
        }
    }

    private static void applyLiquidSurfaceWithOptionalBlur(
            View view,
            LiquidGlassDrawable.SurfaceKind kind,
            GlassConfig cfg
    ) {
        SavedViewStyle saved = getOrSaveStyle(view);
        if (saved.appliedGeneration == cfg.generation
                && (view.getBackground() instanceof LiquidGlassDrawable
                    || view.getBackground() instanceof FrostedGlassLayerDrawable)) {
            return;
        }

        float radiusPx = extractCornerRadius(view, saved.originalBackground, kind, cfg.density);
        LiquidGlassDrawable glass = new LiquidGlassDrawable(view, kind, cfg.density, radiusPx, false);
        int tint = computeSurfaceTint(cfg, kind, saved.originalColor, false);
        float opacity = computeGlassOpacity(cfg, kind);
        glass.updateStyle(
                tint,
                cfg.refraction,
                cfg.dispersion,
                cfg.specular,
                opacity,
                cfg.isDarkScene,
                cfg.refractionShader
        );

        Drawable finalBg = glass;
        if (Build.VERSION.SDK_INT >= 31 && cfg.radiusPx > 0 && view.isAttachedToWindow()) {
            Drawable blur = createBackgroundBlurDrawable(view, Math.min(90, Math.max(24, cfg.radiusPx)), radiusPx);
            if (blur != null) {
                finalBg = new FrostedGlassLayerDrawable(new Drawable[]{blur, glass}, blur);
            }
        }

        clearBackgroundTintSafely(view, saved);
        setBackgroundPreservingPadding(view, finalBg, saved);
        saved.appliedGeneration = cfg.generation;
    }

    private static void applyLiquidSurface(
            View view,
            LiquidGlassDrawable.SurfaceKind requestedKind,
            GlassConfig cfg,
            boolean force,
            boolean preferPill
    ) {
        SavedViewStyle saved = getOrSaveStyle(view);
        Drawable currentBg = view.getBackground();

        // Fast O(1) skip if already up-to-date for current settings generation.
        if (!force && saved.appliedGeneration == cfg.generation && currentBg instanceof LiquidGlassDrawable) {
            return;
        }

        // For CardView / MaterialCardView, clear its internal opaque card background color so our
        // LiquidGlassDrawable shines through without an opaque slab behind it.
        if (saved.isCardView) {
            clearCardViewBackgroundColor(view);
        }

        int origColor = saved.originalColor;
        boolean vibrantAccent = isVibrantAccentColor(origColor);
        LiquidGlassDrawable.SurfaceKind effectiveKind = requestedKind;
        if (vibrantAccent && (requestedKind == LiquidGlassDrawable.SurfaceKind.BUTTON
                || requestedKind == LiquidGlassDrawable.SurfaceKind.FLOATING_PILL)) {
            effectiveKind = LiquidGlassDrawable.SurfaceKind.TINTED_BUTTON;
        }

        float radiusPx = extractCornerRadius(view, saved.originalBackground, effectiveKind, cfg.density);
        boolean autoPill = preferPill || isPillShaped(view, radiusPx, effectiveKind, cfg.density);

        LiquidGlassDrawable glass;
        if (currentBg instanceof LiquidGlassDrawable) {
            glass = (LiquidGlassDrawable) currentBg;
            glass.setCornerRadiusPx(radiusPx, autoPill);
        } else {
            glass = new LiquidGlassDrawable(view, effectiveKind, cfg.density, radiusPx, autoPill);
        }

        int surfaceTint = computeSurfaceTint(cfg, effectiveKind, origColor, vibrantAccent);
        float glassOpacity = computeGlassOpacity(cfg, effectiveKind);

        glass.updateStyle(
                surfaceTint,
                cfg.refraction,
                cfg.dispersion,
                cfg.specular,
                glassOpacity,
                cfg.isDarkScene,
                cfg.refractionShader
        );

        clearBackgroundTintSafely(view, saved);
        if (currentBg != glass) {
            setBackgroundPreservingPadding(view, glass, saved);
        }
        saved.appliedGeneration = cfg.generation;
    }

    private static void makeViewBackgroundTransparent(View view, int generation) {
        Drawable bg = view.getBackground();
        ColorStateList tint = view.getBackgroundTintList();
        if (bg == null && tint == null) {
            return;
        }
        if (bg instanceof FrostedGlassLayerDrawable) {
            return;
        }
        SavedViewStyle saved = getOrSaveStyle(view);
        if (saved.appliedGeneration == generation && bg instanceof ColorDrawable
                && ((ColorDrawable) bg).getColor() == Color.TRANSPARENT) {
            return;
        }
        clearBackgroundTintSafely(view, saved);
        if (bg != null) {
            if (bg instanceof ColorDrawable && ((ColorDrawable) bg).getColor() == Color.TRANSPARENT) {
                // Already transparent
            } else {
                setBackgroundPreservingPadding(view, new ColorDrawable(Color.TRANSPARENT), saved);
            }
        }
        saved.appliedGeneration = generation;
    }

    /**
     * Safely chains onto a ViewGroup's existing OnHierarchyChangeListener (via HiddenApiBypass)
     * so RecyclerView/ListView items get Liquid Glass immediately on bind without breaking app listeners.
     */
    private static void hookDynamicChildAttach(ViewGroup group) {
        if (group == null || HOOKED_CONTAINERS.containsKey(group)) {
            return;
        }
        HOOKED_CONTAINERS.put(group, Boolean.TRUE);
        try {
            ensureHiddenApiAccess();
            ViewGroup.OnHierarchyChangeListener existing = null;
            try {
                Field f = ViewGroup.class.getDeclaredField("mOnHierarchyChangeListener");
                f.setAccessible(true);
                Object obj = f.get(group);
                if (obj instanceof ViewGroup.OnHierarchyChangeListener) {
                    existing = (ViewGroup.OnHierarchyChangeListener) obj;
                }
            } catch (Throwable ignored) {
            }
            if (existing instanceof ChainedHierarchyListener) {
                return;
            }
            group.setOnHierarchyChangeListener(new ChainedHierarchyListener(existing));
        } catch (Throwable ignored) {
        }
    }

    private static final class ChainedHierarchyListener implements ViewGroup.OnHierarchyChangeListener {
        private final ViewGroup.OnHierarchyChangeListener delegate;

        ChainedHierarchyListener(ViewGroup.OnHierarchyChangeListener delegate) {
            this.delegate = delegate;
        }

        @Override
        public void onChildViewAdded(View parent, View child) {
            if (delegate != null) {
                delegate.onChildViewAdded(parent, child);
            }
            GlassConfig cfg = latestConfig;
            if (cfg != null && cfg.enabled && cfg.allSurfaces && child != null) {
                try {
                    traverseAndGlassify(child, 6, cfg, false, true);
                } catch (Throwable ignored) {
                }
            }
        }

        @Override
        public void onChildViewRemoved(View parent, View child) {
            if (delegate != null) {
                delegate.onChildViewRemoved(parent, child);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Surface Inspection, Color/Radius Extraction & Restoration Helpers
    // -------------------------------------------------------------------------

    private static int computeSurfaceTint(
            GlassConfig cfg,
            LiquidGlassDrawable.SurfaceKind kind,
            int originalColor,
            boolean vibrantAccent
    ) {
        // Preserve vibrant brand/CTA colors as authentic iOS 26 Tinted Liquid Glass!
        if (vibrantAccent && originalColor != 0) {
            int accentAlpha;
            switch (kind) {
                case TINTED_BUTTON:
                case FLOATING_PILL:
                    accentAlpha = Math.max(96, Math.min(168, cfg.surfaceAlpha + 76));
                    break;
                case CARD:
                case LIST_ITEM:
                    accentAlpha = Math.max(48, Math.min(115, cfg.surfaceAlpha + 24));
                    break;
                default:
                    accentAlpha = Math.max(64, Math.min(136, cfg.surfaceAlpha + 40));
                    break;
            }
            return (accentAlpha << 24) | (originalColor & 0x00FFFFFF);
        }

        int baseRgb = cfg.resolvedTint & 0x00FFFFFF;
        if (Color.alpha(cfg.resolvedTint) == 0) {
            baseRgb = cfg.isDarkScene ? 0x161B26 : 0xFFFFFF;
        }

        // Balance glass tint density by surface role so hierarchy & contrast stay crystal clear.
        float roleBoost;
        switch (kind) {
            case CHROME_BAR:
                roleBoost = 1.10f;
                break;
            case DIALOG_SHEET:
            case POPUP_MENU:
                roleBoost = 1.48f;
                break;
            case CARD:
                roleBoost = 0.92f;
                break;
            case LIST_ITEM:
                roleBoost = 0.80f;
                break;
            case INPUT_FIELD:
                roleBoost = 1.05f;
                break;
            case BUTTON:
            case FLOATING_PILL:
                roleBoost = 1.18f;
                break;
            default:
                roleBoost = 1.0f;
                break;
        }

        int alpha = Math.max(18, Math.min(185, Math.round(cfg.surfaceAlpha * roleBoost)));
        return (alpha << 24) | baseRgb;
    }

    private static float computeGlassOpacity(GlassConfig cfg, LiquidGlassDrawable.SurfaceKind kind) {
        boolean hasRefract = cfg.refractionShader != null;
        if (!hasRefract) {
            // Live compositor blur mode: rely on real SurfaceFlinger blur behind transparent glass.
            return Math.max(0.16f, Math.min(0.65f, cfg.surfaceAlpha / 255f));
        }
        // Wallpaper refraction mode: floating chrome/dialogs remain softly translucent over content,
        // while cards/buttons/pills show vivid optical refraction of the wallpaper.
        switch (kind) {
            case CHROME_BAR:
                return 0.78f;
            case DIALOG_SHEET:
                return 0.88f;
            case POPUP_MENU:
                return 0.86f;
            case FLOATING_PILL:
            case TINTED_BUTTON:
                return 0.84f;
            case INPUT_FIELD:
                return 0.74f;
            case CARD:
                return 0.82f;
            case LIST_ITEM:
                return 0.72f;
            case BUTTON:
            default:
                return 0.80f;
        }
    }

    private static boolean isProtectedMediaOrNativeControl(View view) {
        if (view instanceof ImageView
                || view instanceof SurfaceView
                || view instanceof TextureView
                || view instanceof WebView
                || view instanceof VideoView
                || view instanceof ProgressBar
                || view instanceof Switch
                || view instanceof RadioButton) {
            return true;
        }
        // CheckBox is skipped UNLESS it is a Material Chip (Chip extends AppCompatCheckBox!).
        if (view instanceof CheckBox && !isChipClass(view.getClass().getName())) {
            return true;
        }
        String cn = view.getClass().getName();
        return cn.contains("MapView")
                || cn.contains("GLSurfaceView")
                || cn.contains("PlayerView")
                || cn.contains("ExoPlayer");
    }

    private static boolean isTopOrBottomBar(String className) {
        return className.contains("AppBarLayout")
                || className.contains("Toolbar")
                || className.contains("ActionBarContainer")
                || className.contains("ActionBarOverlayLayout")
                || className.contains("BottomNavigationView")
                || className.contains("NavigationBarView")
                || className.contains("BottomAppBar")
                || className.contains("TabLayout");
    }

    private static boolean isCardContainer(String className) {
        return className.endsWith("CardView")
                || className.endsWith("MaterialCardView");
    }

    private static boolean isSheetOrDialogContainer(String className) {
        return className.contains("BottomSheet")
                || className.contains("AlertDialogLayout")
                || className.contains("DialogTitle");
    }

    private static boolean isFabClass(String className) {
        return className.endsWith("FloatingActionButton")
                || className.endsWith("ExtendedFloatingActionButton");
    }

    private static boolean isChipClass(String className) {
        return className.endsWith(".Chip") || className.endsWith("$Chip");
    }

    private static boolean hasVisibleSurfaceBackground(View view) {
        if (isCardContainer(view.getClass().getName())) {
            return true;
        }
        Drawable bg = view.getBackground();
        if (bg == null) {
            return false;
        }
        if (bg instanceof LiquidGlassDrawable) {
            return true;
        }
        if (bg instanceof FrostedGlassLayerDrawable) {
            return false;
        }
        int color = extractDrawableColor(view, bg);
        if (Color.alpha(color) >= 24) {
            return true;
        }
        Drawable inner = unwrapDrawable(bg);
        if (inner == null) {
            return false;
        }
        String name = inner.getClass().getName();
        if (inner instanceof GradientDrawable || name.endsWith("MaterialShapeDrawable")) {
            return inner.getAlpha() >= 24;
        }
        return false;
    }

    private static boolean hasExplicitRoundedPillBackground(View view) {
        Drawable bg = view.getBackground();
        if (bg == null || bg instanceof FrostedGlassLayerDrawable) {
            return false;
        }
        if (bg instanceof LiquidGlassDrawable) {
            return true;
        }
        Drawable inner = unwrapDrawable(bg);
        if (inner == null) {
            return false;
        }
        String name = inner.getClass().getName();
        if (inner instanceof GradientDrawable || name.endsWith("MaterialShapeDrawable")) {
            int color = extractDrawableColor(view, bg);
            return Color.alpha(color) >= 32;
        }
        return false;
    }

    private static Drawable unwrapDrawable(Drawable d) {
        Drawable cur = d;
        for (int i = 0; i < 4 && cur != null; i++) {
            if (cur instanceof StateListDrawable) {
                Drawable stateCur = cur.getCurrent();
                if (stateCur == null || stateCur == cur) {
                    break;
                }
                cur = stateCur;
            } else if (cur instanceof RippleDrawable) {
                RippleDrawable rd = (RippleDrawable) cur;
                Drawable content = null;
                for (int layer = 0; layer < rd.getNumberOfLayers(); layer++) {
                    if (rd.getId(layer) != android.R.id.mask) {
                        content = rd.getDrawable(layer);
                        break;
                    }
                }
                if (content == null) {
                    return null; // Borderless ripple (no filled content surface)
                }
                cur = content;
            } else if (cur instanceof DrawableWrapper) {
                cur = ((DrawableWrapper) cur).getDrawable();
            } else if (cur instanceof LayerDrawable && !(cur instanceof FrostedGlassLayerDrawable)) {
                LayerDrawable ld = (LayerDrawable) cur;
                if (ld.getNumberOfLayers() > 0) {
                    cur = ld.getDrawable(0);
                } else {
                    break;
                }
            } else {
                break;
            }
        }
        return cur;
    }

    private static int extractDrawableColor(View view, Drawable bg) {
        // 1. Check CardView.getCardBackgroundColor() first
        if (isCardContainer(view.getClass().getName())) {
            try {
                Method m = view.getClass().getMethod("getCardBackgroundColor");
                Object res = m.invoke(view);
                if (res instanceof ColorStateList) {
                    int c = ((ColorStateList) res).getDefaultColor();
                    if (Color.alpha(c) > 0) {
                        return c;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        // 2. Check explicit backgroundTintList
        ColorStateList tint = view.getBackgroundTintList();
        if (tint != null && Color.alpha(tint.getDefaultColor()) > 0) {
            return tint.getDefaultColor();
        }

        Drawable inner = unwrapDrawable(bg);
        if (inner == null) {
            return 0;
        }
        if (inner instanceof ColorDrawable) {
            return ((ColorDrawable) inner).getColor();
        }
        if (inner instanceof GradientDrawable && Build.VERSION.SDK_INT >= 24) {
            try {
                ColorStateList csl = ((GradientDrawable) inner).getColor();
                if (csl != null) {
                    return csl.getDefaultColor();
                }
            } catch (Throwable ignored) {
            }
        }
        String name = inner.getClass().getName();
        if (name.endsWith("MaterialShapeDrawable")) {
            try {
                Method m = inner.getClass().getMethod("getFillColor");
                Object res = m.invoke(inner);
                if (res instanceof ColorStateList) {
                    return ((ColorStateList) res).getDefaultColor();
                }
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private static float extractCornerRadius(
            View view,
            Drawable origBg,
            LiquidGlassDrawable.SurfaceKind kind,
            float density
    ) {
        // 1. CardView.getRadius()
        if (isCardContainer(view.getClass().getName())) {
            try {
                Method m = view.getClass().getMethod("getRadius");
                Object r = m.invoke(view);
                if (r instanceof Float && (Float) r > 0f) {
                    return (Float) r;
                }
            } catch (Throwable ignored) {
            }
        }

        // 2. Extract from GradientDrawable / MaterialShapeDrawable
        Drawable inner = unwrapDrawable(origBg);
        if (inner instanceof GradientDrawable && Build.VERSION.SDK_INT >= 24) {
            try {
                float r = ((GradientDrawable) inner).getCornerRadius();
                if (r > 0f) {
                    return r;
                }
                float[] radii = ((GradientDrawable) inner).getCornerRadii();
                if (radii != null && radii.length > 0 && radii[0] > 0f) {
                    return radii[0];
                }
            } catch (Throwable ignored) {
            }
        } else if (inner != null && inner.getClass().getName().endsWith("MaterialShapeDrawable")) {
            try {
                Method m = inner.getClass().getMethod("getTopLeftCornerResolvedSize");
                Object r = m.invoke(inner);
                if (r instanceof Float && (Float) r > 0f) {
                    return (Float) r;
                }
            } catch (Throwable ignored) {
            }
        }

        // 3. Authentic iOS 26 Liquid Glass default corner radii by surface role
        switch (kind) {
            case CHROME_BAR: {
                int w = view.getWidth();
                int screenW = view.getResources().getDisplayMetrics().widthPixels;
                // Floating narrow bar -> capsule radius; edge-to-edge bar -> subtle architectural curve
                if (w > 0 && w < screenW * 0.94f) {
                    return 24f * density;
                }
                return 0f;
            }
            case DIALOG_SHEET:
                return 26f * density;
            case POPUP_MENU:
                return 18f * density;
            case CARD:
                return 20f * density;
            case LIST_ITEM:
                return 16f * density;
            case INPUT_FIELD:
                return 18f * density;
            case BUTTON:
            case TINTED_BUTTON:
            case FLOATING_PILL:
                return 22f * density;
            default:
                return 16f * density;
        }
    }

    private static boolean isPillShaped(
            View view,
            float extractedRadius,
            LiquidGlassDrawable.SurfaceKind kind,
            float density
    ) {
        if (kind == LiquidGlassDrawable.SurfaceKind.FLOATING_PILL) {
            return true;
        }
        int h = view.getHeight();
        if (h > 0 && extractedRadius >= h * 0.45f) {
            return true;
        }
        if (kind == LiquidGlassDrawable.SurfaceKind.BUTTON
                || kind == LiquidGlassDrawable.SurfaceKind.TINTED_BUTTON) {
            return h > 0 && h <= Math.round(58f * density);
        }
        return false;
    }

    private static boolean isVibrantAccentColor(int argb) {
        if (Color.alpha(argb) < 120) {
            return false;
        }
        float[] hsv = new float[3];
        Color.colorToHSV(argb, hsv);
        return hsv[1] >= 0.30f && hsv[2] >= 0.22f;
    }

    private static float computeLuma(int argb) {
        return (0.299f * Color.red(argb) + 0.587f * Color.green(argb) + 0.114f * Color.blue(argb)) / 255f;
    }

    private static void clearOpaqueChromeScrims(View view, String className, int surfaceAlpha) {
        try {
            if (className.endsWith("AppBarLayout")) {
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
            } else if (className.endsWith("DrawerLayout")) {
                Method setStatusBarBg = view.getClass().getMethod("setStatusBarBackgroundColor", int.class);
                setStatusBarBg.invoke(view, Color.TRANSPARENT);
            } else if (className.endsWith("CollapsingToolbarLayout")) {
                Method setStatusScrim = view.getClass().getMethod("setStatusBarScrimColor", int.class);
                setStatusScrim.invoke(view, Color.TRANSPARENT);
                Method setContentScrim = view.getClass().getMethod("setContentScrimColor", int.class);
                setContentScrim.invoke(view, Color.TRANSPARENT);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void clearCardViewBackgroundColor(View view) {
        try {
            Method m = view.getClass().getMethod("setCardBackgroundColor", int.class);
            m.invoke(view, Color.TRANSPARENT);
        } catch (Throwable ignored) {
        }
    }

    private static void clearBackgroundTintSafely(View view, SavedViewStyle saved) {
        if (view.getBackgroundTintList() != null) {
            view.setBackgroundTintList(null);
        }
    }

    private static void setBackgroundPreservingPadding(View view, Drawable bg, SavedViewStyle saved) {
        int pl = view.getPaddingLeft();
        int pt = view.getPaddingTop();
        int pr = view.getPaddingRight();
        int pb = view.getPaddingBottom();
        view.setBackground(bg);
        if (view.getPaddingLeft() != pl || view.getPaddingTop() != pt
                || view.getPaddingRight() != pr || view.getPaddingBottom() != pb) {
            view.setPadding(pl, pt, pr, pb);
        }
    }

    private static SavedViewStyle getOrSaveStyle(View view) {
        SavedViewStyle saved = SAVED_STYLES.get(view);
        if (saved == null) {
            saved = new SavedViewStyle(view);
            SAVED_STYLES.put(view, saved);
        }
        return saved;
    }

    private static void restoreViewHierarchy(View root) {
        if (root == null) {
            return;
        }
        traverseAndRestore(root, 0);
    }

    private static void traverseAndRestore(View view, int depth) {
        if (view == null
                || depth > MAX_TRAVERSAL_DEPTH + 2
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
        SavedViewStyle saved = SAVED_STYLES.remove(view);
        if (saved == null) {
            return;
        }
        try {
            if (view.getBackground() instanceof LiquidGlassDrawable) {
                LiquidGlassMotion.unregisterDrawable((LiquidGlassDrawable) view.getBackground());
            }
            view.setBackground(saved.originalBackground);
            view.setPadding(saved.padLeft, saved.padTop, saved.padRight, saved.padBottom);
            view.setBackgroundTintList(saved.originalTintList);
            if (saved.isCardView && saved.originalCardBg != null) {
                try {
                    Method m = view.getClass().getMethod("setCardBackgroundColor", ColorStateList.class);
                    m.invoke(view, saved.originalCardBg);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static GradientDrawable createTransparentDrawable() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(Color.TRANSPARENT);
        return drawable;
    }

    private static final class SavedViewStyle {
        final Drawable originalBackground;
        final ColorStateList originalTintList;
        final int originalColor;
        final boolean isCardView;
        final ColorStateList originalCardBg;
        final int padLeft;
        final int padTop;
        final int padRight;
        final int padBottom;
        int appliedGeneration = -1;

        SavedViewStyle(View view) {
            this.originalBackground = view.getBackground();
            this.originalTintList = view.getBackgroundTintList();
            this.isCardView = isCardContainer(view.getClass().getName());
            this.originalColor = extractDrawableColor(view, this.originalBackground);
            ColorStateList cardCsl = null;
            if (this.isCardView) {
                try {
                    Method m = view.getClass().getMethod("getCardBackgroundColor");
                    Object res = m.invoke(view);
                    if (res instanceof ColorStateList) {
                        cardCsl = (ColorStateList) res;
                    }
                } catch (Throwable ignored) {
                }
            }
            this.originalCardBg = cardCsl;
            this.padLeft = view.getPaddingLeft();
            this.padTop = view.getPaddingTop();
            this.padRight = view.getPaddingRight();
            this.padBottom = view.getPaddingBottom();
        }
    }

    private static final class GlassConfig {
        final int generation;
        final boolean enabled;
        final int radiusPx;
        final int surfaceAlpha;
        final int resolvedTint;
        final int rawTint;
        final int dimmerPercent;
        final boolean grainEnabled;
        final boolean autoAccent;
        final boolean glassBorders;
        final float refraction;
        final float dispersion;
        final float specular;
        final boolean tiltMotion;
        final boolean allSurfaces;
        final boolean isDarkScene;
        final BitmapShader refractionShader;
        final float density;
        final int screenWidth;
        final int screenHeight;

        GlassConfig(
                int generation,
                boolean enabled,
                int radiusPx,
                int surfaceAlpha,
                int resolvedTint,
                int rawTint,
                int dimmerPercent,
                boolean grainEnabled,
                boolean autoAccent,
                boolean glassBorders,
                float refraction,
                float dispersion,
                float specular,
                boolean tiltMotion,
                boolean allSurfaces,
                boolean isDarkScene,
                BitmapShader refractionShader,
                float density,
                int screenWidth,
                int screenHeight
        ) {
            this.generation = generation;
            this.enabled = enabled;
            this.radiusPx = radiusPx;
            this.surfaceAlpha = surfaceAlpha;
            this.resolvedTint = resolvedTint;
            this.rawTint = rawTint;
            this.dimmerPercent = dimmerPercent;
            this.grainEnabled = grainEnabled;
            this.autoAccent = autoAccent;
            this.glassBorders = glassBorders;
            this.refraction = refraction;
            this.dispersion = dispersion;
            this.specular = specular;
            this.tiltMotion = tiltMotion;
            this.allSurfaces = allSurfaces;
            this.isDarkScene = isDarkScene;
            this.refractionShader = refractionShader;
            this.density = density;
            this.screenWidth = screenWidth;
            this.screenHeight = screenHeight;
        }
    }

    /**
     * Debounced layout + scroll observer:
     * - Layout changes run lightweight view glassification (never Window re-configuration).
     * - Scroll events invalidate visible screen-space refracting LiquidGlassDrawables so
     *   refraction bends live as cards and feeds scroll past!
     */
    private static final class ActivityGlassState
            implements ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnScrollChangedListener,
            View.OnAttachStateChangeListener {

        private final Activity activity;
        final View decor;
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
                observer.addOnScrollChangedListener(this);
            }
        }

        void detach() {
            decor.removeCallbacks(maintainRunnable);
            decor.removeOnAttachStateChangeListener(this);
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(this);
                observer.removeOnScrollChangedListener(this);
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

        @Override
        public void onScrollChanged() {
            LiquidGlassMotion.notifyScrollInvalidation(decor);
        }
    }
}
