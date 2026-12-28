package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Dynamically themes SoundCloud natively across BOTH:
 * - Jetpack Compose (reactive MutableState / MutableLongState for surface, background, dialog,
 *   elevated header/menu tokens, and divider/border tokens while preserving lightness & alpha);
 * - Classic Android Views & BottomSheetDialogs (NavigationToolbar, CollapsingAppBar,
 *   context_view_divider, fullScreenTrackBottomMenu, window-space gradients on split-pane
 *   tablet containers and RailTabBar, plus menu dividers).
 *
 * Pure Android SDK (no androidx imports).
 */
@SuppressWarnings("unused")
public final class DynamicCoverThemeManager {

    private static final String TAG = "DynamicCoverTheme";

    private static final String STYLE_FULL = "full";
    private static final String STYLE_AMOLED = "amoled";
    private static final String STYLE_SUBTLE = "subtle";

    private static final String CLS_NAV_TOOLBAR = "com.soundcloud.android.ui.components.toolbars.NavigationToolbar";
    private static final String CLS_COLLAPSING_APPBAR = "com.soundcloud.android.ui.components.toolbars.CollapsingAppBar";
    private static final String CLS_SEARCH_BAR_VIEW = "com.soundcloud.android.ui.components.toolbars.SearchBarView";

    private static final int ROLE_NONE = 0;
    private static final int ROLE_FULL_GRADIENT = 1;
    private static final int ROLE_TOP_BAR = 2;
    private static final int ROLE_BOTTOM_BAR = 3;
    private static final int ROLE_CARD = 4;
    private static final int ROLE_DIVIDER = 5;

    private static final int RES_NONE = 0;
    private static final int RES_DARK_BG = 1;
    private static final int RES_DARK_SURFACE = 2;
    private static final int RES_DARK_DIALOG = 3;
    private static final int RES_DARK_ELEVATED = 4;
    private static final int RES_DARK_DIVIDER = 5;
    private static final int RES_LIGHT_SURFACE = 6;

    private static final long LAYOUT_SCAN_DEBOUNCE_MS = 220L;
    private static final long COMPOSE_FRAME_INTERVAL_MS = 24L;
    private static final int MAX_TREE_DEPTH = 48;

    private static final String[] BLACKLIST_TOKENS = {
            "artwork", "waveform", "scrim", "overlay", "badge", "avatar",
            "button", "btn", "play_control", "seek", "slider", "progress",
            "icon", "qr", "tooltip", "snackbar", "toast",
            "shimmer", "indicator", "thumb"
    };

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final WeakHashMap<Activity, ActivityThemeHolder> HOLDERS = new WeakHashMap<>();
    private static final WeakHashMap<View, DialogThemeHolder> DIALOG_HOLDERS = new WeakHashMap<>();
    private static final WeakHashMap<Object, MaterialColorsEntry> MATERIAL_COLORS = new WeakHashMap<>();
    private static final SparseArray<String> ENTRY_NAME_CACHE = new SparseArray<>();
    private static final PathInterpolator EASE_OUT_CUBIC = new PathInterpolator(0.22f, 1f, 0.36f, 1f);

    private static final Set<Integer> EXPECTED_DARK_BG_COLORS = new HashSet<>();
    private static final Set<Integer> EXPECTED_LIGHT_SURFACE_COLORS = new HashSet<>();

    private static int resDarkModeSurface;
    private static int resDarkSurface;
    private static int resDesignDarkBg;
    private static int resDesignDarkSurface;
    private static int resDialogDark;
    private static int resLightModeSurface;
    private static int resLightSurface;

    private static int resDarkGray;
    private static int resDarkOverlay;
    private static int resDarkModeOverlay;
    private static int resDarkModeHighlight;
    private static int resDarkModeImageBorders;
    private static int resGrey800;
    private static int resGrey900;
    private static int resGrey950;
    private static int resZinc800;
    private static int resZinc900;
    private static int resZinc950;

    private static int primaryDarkBgArgb = 0xFF121212;
    private static int primaryDarkDialogArgb = 0xFF121212;
    private static int primaryLightSurfaceArgb = 0xFFFFFFFF;

    // Reactive Jetpack Compose color states (created lazily on main thread).
    private static Object composeBgState;
    private static Object composeSurfaceState;
    private static Object composeDialogState;
    private static Object composeLightSurfaceState;
    // Packs animated blend strength byte in alpha (bits 24..31) + animated cover hue RGB (bits 0..23).
    private static Object composeTintState;
    private static boolean loggedComposeWriteError;

    // Current animated Compose state values.
    private static volatile boolean enabledCached;
    private static volatile boolean hasActiveTheme;
    private static volatile boolean activeIsDark = true;

    private static int fromComposeBg;
    private static int toComposeBg;
    private static int fromComposeSurface;
    private static int toComposeSurface;
    private static int fromComposeDialog;
    private static int toComposeDialog;
    private static int fromComposeLight;
    private static int toComposeLight;
    private static int fromComposeAccent = 0xFF808080;
    private static int toComposeAccent = 0xFF808080;
    private static float fromTintStrength;
    private static float toTintStrength;
    private static float composeProgress = 1f;
    private static long lastComposeWriteMs;

    private static long lastWrittenComposeBg = -1L;
    private static long lastWrittenComposeSurface = -1L;
    private static long lastWrittenComposeDialog = -1L;
    private static long lastWrittenComposeLight = -1L;
    private static long lastWrittenComposeTint = -1L;

    private static volatile WeakReference<Activity> resumedActivityRef;
    private static volatile WidgetPaletteExtractor.PaletteColors latestPalette;

    private static ValueAnimator activeAnimator;
    private static WeakReference<ActivityThemeHolder> returningHolder=new WeakReference<>(null);

    private DynamicCoverThemeManager() {
    }

    // ---- Patch-time configuration stubs (non-constant bodies prevent D8/R8 folding) ----

    public static boolean isEnabled() {
        return PatchMenu.hasCover() && MorphePrefs.getBoolean("cover",false);
    }

    public static String getGradientStyle() {
        return MorphePrefs.getString("cover_style", STYLE_FULL);
    }

    public static int getTransitionMs() {
        try {
            return Integer.parseInt(MorphePrefs.getString("cover_duration", "650"));
        } catch (Throwable ignored) {
            return 650;
        }
    }

    public static boolean shouldTintLightTheme() {
        return MorphePrefs.getBoolean("cover_light",true);
    }

    public static boolean shouldWaitForPlayback() {
        return MorphePrefs.getBoolean("cover_wait",true);
    }

    // ---- Patch-time Compose interop stubs (rebuilt in DynamicCoverThemePatch.kt) ----

    public static Object createComposeColorState(long initial) {
        return initial != 0L ? Long.valueOf(initial) : null;
    }

    public static long readComposeColorState(Object state) {
        return state instanceof Long ? (Long) state : -1L;
    }

    public static void writeComposeColorState(Object state, long value) {
        if (state == null && value == Long.MIN_VALUE) {
            Log.d(TAG, "stub writeComposeColorState");
        }
    }

    public static boolean isMutableState(Object obj) {
        return obj != null && obj.getClass().getName().endsWith("MutableState");
    }

    public static Object readMutableState(Object state) {
        return state != null ? state.toString() : null;
    }

    public static void writeMutableState(Object state, Object value) {
        if (state == null && value == null) {
            Log.d(TAG, "stub writeMutableState");
        }
    }

    public static Object boxComposeColor(long value) {
        return value != -1L ? Long.valueOf(value) : null;
    }

    public static long unboxComposeColor(Object obj) {
        return obj instanceof Long ? (Long) obj : -1L;
    }

    // ---- Compose Color conversion (exact androidx.compose.ui.graphics.Color sRGB layout) ----

    private static long argbToComposeColor(int argb) {
        return ((long) argb) << 32;
    }

    private static int composeColorToArgb(long composeColor) {
        return (int) (composeColor >>> 32);
    }

    private static boolean isValidSrgbComposeColor(long composeColor) {
        return composeColor != -1L && (composeColor & 0x3FL) == 0L;
    }

    // ---- Lifecycle & resource loading ----

    private static volatile int dynamicSurface;
    static int surfaceOverride() { return enabledCached ? dynamicSurface : 0; }

    private static void updateSurface(int color) {
        if (dynamicSurface == color) return;
        dynamicSurface = color;
        android.content.Context app = MorphePrefs.getAppContext();
        if (app != null && android.os.Build.VERSION.SDK_INT >= 30)
            SurfaceColors.install(app, PatchMenu.baseSurface(0));
    }

    static void refreshSettings(Application app) {
        init(app);
        latestPalette = null;
        if (enabledCached) {
            WidgetPaletteExtractor.PaletteColors palette = resolveActivePalette();
            if (palette != null) dispatchPaletteOnMain(palette);
            return;
        }
        if (activeAnimator != null) { activeAnimator.cancel(); activeAnimator = null; }
        hasActiveTheme = false;
        updateSurface(0);
        java.util.ArrayList<Activity> hosts = new java.util.ArrayList<>(HOLDERS.keySet());
        for (ActivityThemeHolder holder : HOLDERS.values()) holder.dispose();
        HOLDERS.clear();
        DIALOG_HOLDERS.clear();
        MATERIAL_COLORS.clear();
        HOOKED_TOOLBARS.clear();
        for (Activity host : hosts)
            if (host != null && !host.isDestroyed() && !host.isFinishing()) host.recreate();
    }

    public static void init(Application app) {
        MorphePrefs.init(app);
        if (app!=null && PatchMenu.hasDismiss()) MiniDismiss.initialize(app);
        boolean enabled = isEnabled();
        enabledCached = enabled;
        Log.i(TAG, "init: app=" + (app != null ? app.getClass().getName() : "null")
                + " enabled=" + enabled
                + " style=" + getGradientStyle()
                + " ms=" + getTransitionMs()
                + " light=" + shouldTintLightTheme()
                + " wait=" + shouldWaitForPlayback());
        if (app == null || !PatchMenu.hasCover()) return;
        if (!INITIALIZED.compareAndSet(false, true)) return;

        loadColorTokens(app);

        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
            @Override public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (!enabledCached || !isEligibleActivity(activity)) return;
                activeIsDark = isDarkTheme(activity);
                resumedActivityRef = new WeakReference<>(activity);
                ActivityThemeHolder holder = getOrCreateHolder(activity);
                holder.attachObserver();
                WidgetPaletteExtractor.PaletteColors palette = resolveActivePalette();
                if (palette != null) {
                    holder.applyImmediately(palette);
                } else if (blocked() && holder.needsBase) {
                    fadeToBase();
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                ActivityThemeHolder holder = HOLDERS.get(activity);
                if (holder != null) holder.cancelPendingScan();
                Activity cur = resumedActivityRef != null ? resumedActivityRef.get() : null;
                if (cur == activity) resumedActivityRef = null;
            }

            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {
                ActivityThemeHolder holder = HOLDERS.remove(activity);
                if (holder != null) holder.dispose();
            }
        });
    }

    private static final WeakHashMap<View, Boolean> HOOKED_TOOLBARS = new WeakHashMap<>();

    /** Hooked on NavigationToolbar.<init> and CollapsingAppBar.<init> so headers never flash black. */
    public static void onToolbarCreated(View view) {
        if (view == null || !enabledCached) return;
        if (HOOKED_TOOLBARS.containsKey(view)) return;
        HOOKED_TOOLBARS.put(view, Boolean.TRUE);
        applyToolbarImmediate(view);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                applyToolbarImmediate(v);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
            }
        });
    }

    private static void applyToolbarImmediate(View view) {
        if (!enabledCached || !hasActiveTheme) return;
        boolean dark = activeIsDark;
        if (!dark && !shouldTintLightTheme()) return;
        WidgetPaletteExtractor.PaletteColors palette = resolveActivePalette();
        if (palette == null) return;

        ThemeColors colors = deriveThemeColors(palette, dark);
        long liveLong = dark ? lastWrittenComposeSurface : lastWrittenComposeLight;
        int liveColor = isValidSrgbComposeColor(liveLong) ? composeColorToArgb(liveLong) : colors.composeSurface;

        Activity activity = resumedActivityRef != null ? resumedActivityRef.get() : null;
        ActivityThemeHolder holder = activity != null ? HOLDERS.get(activity) : null;
        if (holder != null) {
            ManagedTarget existing = holder.targets.get(view);
            if (existing != null && view.getBackground() == existing.getOwnerBackground()) {
                existing.snapTo(colors);
                return;
            }
            ColorDrawable cd = new ColorDrawable(liveColor);
            view.setBackground(cd);
            SolidTarget st = new SolidTarget(cd, cd, ROLE_TOP_BAR, liveColor);
            st.toColor = colors.composeSurface;
            st.progress = composeProgress;
            holder.targets.put(view, st);
        } else {
            view.setBackground(new ColorDrawable(liveColor));
        }
    }

    /** Hooked globally on Dialog.show() to theme BottomSheetDialog track/playlist/profile menus & dividers. */
    public static void onDialogShow(Dialog dialog) {
        if (dialog == null) return;
        dialog.show();
        MenuBridge.onDialogShown(dialog);
        if (!enabledCached || !hasActiveTheme) return;
        if (!activeIsDark && !shouldTintLightTheme()) return;
        try {
            Context ctx = dialog.getContext();
            if (ctx == null || !"com.soundcloud.android".equals(ctx.getPackageName())) return;
            final Window w = dialog.getWindow();
            if (w == null) return;
            final View decor = w.getDecorView();
            if (decor == null) return;
            decor.post(() -> registerAndBindDialog(w, decor));
        } catch (Throwable ignored) {
        }
    }

    private static void registerAndBindDialog(Window window, View decor) {
        if (!decor.isAttachedToWindow() || !hasActiveTheme) return;
        if (containsExtensionView(decor, 0)) return;
        WidgetPaletteExtractor.PaletteColors palette = resolveActivePalette();
        if (palette == null) return;
        boolean dark = isDarkTheme(decor.getContext());
        if (!dark && !shouldTintLightTheme()) return;

        DialogThemeHolder holder = DIALOG_HOLDERS.get(decor);
        if (holder == null) {
            holder = new DialogThemeHolder(decor);
            DIALOG_HOLDERS.put(decor, holder);
            decor.addOnAttachStateChangeListener(holder);
            holder.attachObserver();
        }
        ThemeColors colors = deriveThemeColors(palette, dark);
        holder.scanAndSnap(colors);
    }

    private static boolean containsExtensionView(View v, int depth) {
        if (v == null || depth > 4) return false;
        if (v.getClass().getName().startsWith("cv.nguoiquanli.nqlpatches.extension.soundcloud.")) return true;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int n = Math.min(vg.getChildCount(), 12);
            for (int i = 0; i < n; i++) {
                if (containsExtensionView(vg.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }

    private static void loadColorTokens(Context ctx) {
        try {
            Resources res = ctx.getResources();
            String pkg = ctx.getPackageName();
            resDarkModeSurface = res.getIdentifier("dark_mode_surface", "color", pkg);
            resDarkSurface = res.getIdentifier("dark_surface", "color", pkg);
            resDesignDarkBg = res.getIdentifier("design_dark_default_color_background", "color", pkg);
            resDesignDarkSurface = res.getIdentifier("design_dark_default_color_surface", "color", pkg);
            resDialogDark = res.getIdentifier("dialog_dark", "color", pkg);
            resLightModeSurface = res.getIdentifier("light_mode_surface", "color", pkg);
            resLightSurface = res.getIdentifier("light_surface", "color", pkg);

            resDarkGray = res.getIdentifier("dark_gray", "color", pkg);
            resDarkOverlay = res.getIdentifier("dark_overlay", "color", pkg);
            resDarkModeOverlay = res.getIdentifier("dark_mode_overlay", "color", pkg);
            resDarkModeHighlight = res.getIdentifier("dark_mode_highlight", "color", pkg);
            resDarkModeImageBorders = res.getIdentifier("dark_mode_image_borders", "color", pkg);
            resGrey800 = res.getIdentifier("extended_palette_grey_800", "color", pkg);
            resGrey900 = res.getIdentifier("extended_palette_grey_900", "color", pkg);
            resGrey950 = res.getIdentifier("extended_palette_grey_950", "color", pkg);
            resZinc800 = res.getIdentifier("extended_palette_zinc_800", "color", pkg);
            resZinc900 = res.getIdentifier("extended_palette_zinc_900", "color", pkg);
            resZinc950 = res.getIdentifier("extended_palette_zinc_950", "color", pkg);

            int cDarkMode = recordKnownColor(ctx, resDarkModeSurface, EXPECTED_DARK_BG_COLORS);
            int cDarkSurface = recordKnownColor(ctx, resDarkSurface, EXPECTED_DARK_BG_COLORS);
            int cDesignBg = recordKnownColor(ctx, resDesignDarkBg, EXPECTED_DARK_BG_COLORS);
            int cDesignSurf = recordKnownColor(ctx, resDesignDarkSurface, EXPECTED_DARK_BG_COLORS);
            int cDialog = recordKnownColor(ctx, resDialogDark, EXPECTED_DARK_BG_COLORS);
            int cLightMode = recordKnownColor(ctx, resLightModeSurface, EXPECTED_LIGHT_SURFACE_COLORS);
            int cLightSurface = recordKnownColor(ctx, resLightSurface, EXPECTED_LIGHT_SURFACE_COLORS);

            if (cDarkSurface != 0) primaryDarkBgArgb = cDarkSurface;
            else if (cDarkMode != 0) primaryDarkBgArgb = cDarkMode;
            else if (cDesignBg != 0) primaryDarkBgArgb = cDesignBg;
            else if (cDesignSurf != 0) primaryDarkBgArgb = cDesignSurf;

            primaryDarkDialogArgb = cDialog != 0 ? cDialog : primaryDarkBgArgb;
            primaryLightSurfaceArgb = cLightSurface != 0 ? cLightSurface : (cLightMode != 0 ? cLightMode : 0xFFFFFFFF);
        } catch (Throwable t) {
            Log.w(TAG, "loadColorTokens failed", t);
        }
    }

    private static int recordKnownColor(Context ctx, int id, Set<Integer> out) {
        if (id == 0) return 0;
        try {
            int color = ctx.getColor(id);
            if (Color.alpha(color) >= 240) {
                out.add(color);
                return color;
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static void ensureComposeStates() {
        if (composeBgState != null) return;
        try {
            long seedDark = argbToComposeColor(primaryDarkBgArgb);
            long seedDialog = argbToComposeColor(primaryDarkDialogArgb);
            long seedLight = argbToComposeColor(primaryLightSurfaceArgb);
            long seedTint = argbToComposeColor(0x00808080);
            composeBgState = createComposeColorState(seedDark);
            composeSurfaceState = createComposeColorState(seedDark);
            composeDialogState = createComposeColorState(seedDialog);
            composeLightSurfaceState = createComposeColorState(seedLight);
            composeTintState = createComposeColorState(seedTint);
            fromComposeBg = primaryDarkBgArgb;
            toComposeBg = primaryDarkBgArgb;
            fromComposeSurface = primaryDarkBgArgb;
            toComposeSurface = primaryDarkBgArgb;
            fromComposeDialog = primaryDarkDialogArgb;
            toComposeDialog = primaryDarkDialogArgb;
            fromComposeLight = primaryLightSurfaceArgb;
            toComposeLight = primaryLightSurfaceArgb;
            lastWrittenComposeBg = seedDark;
            lastWrittenComposeSurface = seedDark;
            lastWrittenComposeDialog = seedDialog;
            lastWrittenComposeLight = seedLight;
            lastWrittenComposeTint = seedTint;
        } catch (Throwable t) {
            Log.e(TAG, "failed to create compose states", t);
        }
    }

    private static int classifyColorResId(int resId) {
        if (resId == 0) return RES_NONE;
        if (resId == resDesignDarkBg) return RES_DARK_BG;
        if (resId == resDarkSurface || resId == resDarkModeSurface || resId == resDesignDarkSurface) {
            return RES_DARK_SURFACE;
        }
        if (resId == resDialogDark) return RES_DARK_DIALOG;
        if (resId == resDarkGray || resId == resDarkOverlay || resId == resDarkModeOverlay
                || resId == resDarkModeHighlight || resId == resGrey900 || resId == resGrey950
                || resId == resZinc900 || resId == resZinc950) {
            return RES_DARK_ELEVATED;
        }
        if (resId == resDarkModeImageBorders || resId == resGrey800 || resId == resZinc800) {
            return RES_DARK_DIVIDER;
        }
        if (resId == resLightSurface || resId == resLightModeSurface) return RES_LIGHT_SURFACE;
        return RES_NONE;
    }

    // ---- Compose hooks (invoked from patched APK bytecode) ----

    /** Hooked via ColorResources_androidKt.morpheColorResource(int, Composer, int). */
    public static long filterComposeResourceColor(int resId, long origComposeColor) {
        if (!enabledCached) return origComposeColor;
        int kind = classifyColorResId(resId);
        if (kind == RES_NONE) return origComposeColor;

        ensureComposeStates();

        if (isValidSrgbComposeColor(origComposeColor)) {
            int origArgb = composeColorToArgb(origComposeColor);
            if (Color.alpha(origArgb) >= 240) {
                if (kind == RES_DARK_BG || kind == RES_DARK_SURFACE) {
                    EXPECTED_DARK_BG_COLORS.add(origArgb);
                } else if (kind == RES_LIGHT_SURFACE) {
                    EXPECTED_LIGHT_SURFACE_COLORS.add(origArgb);
                }
            }
        }

        if (kind == RES_LIGHT_SURFACE) {
            long reactive = composeLightSurfaceState != null ? readComposeColorState(composeLightSurfaceState) : -1L;
            return (hasActiveTheme && !activeIsDark && shouldTintLightTheme() && reactive != -1L)
                    ? reactive
                    : origComposeColor;
        }

        if (kind == RES_DARK_ELEVATED || kind == RES_DARK_DIVIDER) {
            long packed = composeTintState != null ? readComposeColorState(composeTintState) : -1L;
            if (!hasActiveTheme || !activeIsDark || packed == -1L || !isValidSrgbComposeColor(origComposeColor)) {
                return origComposeColor;
            }
            int packedArgb = composeColorToArgb(packed);
            float strength = ((packedArgb >>> 24) & 0xFF) / 255f;
            if (kind == RES_DARK_DIVIDER) strength *= 0.85f;
            if (strength <= 0.01f) return origComposeColor;
            int tinted = tintPreservingLuminance(composeColorToArgb(origComposeColor), packedArgb | 0xFF000000, strength);
            return argbToComposeColor(tinted);
        }

        Object state = (kind == RES_DARK_BG) ? composeBgState
                : (kind == RES_DARK_DIALOG) ? composeDialogState
                : composeSurfaceState;
        long reactive = state != null ? readComposeColorState(state) : -1L;
        if (!hasActiveTheme || !activeIsDark || reactive == -1L) {
            return origComposeColor;
        }
        return reactive;
    }

    /** Hooked right after Composer.endDefaults() in SoundCloud ThemeKt. */
    public static long resolveComposeSurfaceColor(long origComposeColor) {
        if (!enabledCached) return origComposeColor;
        ensureComposeStates();

        boolean dark = activeIsDark;
        long reactive = dark
                ? (composeSurfaceState != null ? readComposeColorState(composeSurfaceState) : -1L)
                : (composeLightSurfaceState != null ? readComposeColorState(composeLightSurfaceState) : -1L);

        if (!hasActiveTheme || reactive == -1L || !isValidSrgbComposeColor(origComposeColor)) {
            return origComposeColor;
        }
        if (!dark && !shouldTintLightTheme()) {
            return origComposeColor;
        }
        if (!isColorMatch(composeColorToArgb(origComposeColor), ROLE_FULL_GRADIENT, dark)) {
            return origComposeColor;
        }
        return reactive;
    }

    /** Hooked via MaterialTheme.morpheGetColors(Composer). Never mutates MutableState synchronously. */
    public static void onMaterialColors(Object colorsObj) {
        if (!enabledCached || colorsObj == null) return;
        if (MATERIAL_COLORS.containsKey(colorsObj)) return;

        MaterialColorsEntry entry = inspectMaterialColors(colorsObj);
        if (entry == null) return;
        MATERIAL_COLORS.put(colorsObj, entry);

        if (hasActiveTheme && (entry.isDark || shouldTintLightTheme())) {
            MAIN.post(() -> syncMaterialEntry(entry, lastWrittenComposeBg, lastWrittenComposeSurface, lastWrittenComposeLight));
        }
    }

    private static MaterialColorsEntry inspectMaterialColors(Object colorsObj) {
        try {
            ArrayList<Object> candidateStates = new ArrayList<>();
            boolean isLight = false;
            boolean foundIsLight = false;

            for (Field f : colorsObj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object fieldVal = f.get(colorsObj);
                if (!isMutableState(fieldVal)) continue;
                Object innerVal = readMutableState(fieldVal);
                if (innerVal instanceof Boolean) {
                    isLight = (Boolean) innerVal;
                    foundIsLight = true;
                } else if (innerVal != null) {
                    candidateStates.add(fieldVal);
                }
            }

            if (!foundIsLight || candidateStates.isEmpty()) return null;
            boolean isDark = !isLight;

            ArrayList<Object> matchedBgStates = new ArrayList<>();
            for (Object state : candidateStates) {
                long composeColor = unboxComposeColor(readMutableState(state));
                if (!isValidSrgbComposeColor(composeColor)) continue;
                int argb = composeColorToArgb(composeColor);
                if (Color.alpha(argb) < 240) continue;

                if (isDark) {
                    if (argb==PatchMenu.fixedSurface(0xff171717) || EXPECTED_DARK_BG_COLORS.contains(argb) || isDarkFallbackSurface(argb)) {
                        matchedBgStates.add(state);
                    }
                } else {
                    if (EXPECTED_LIGHT_SURFACE_COLORS.contains(argb) || isLightFallbackSurface(argb)) {
                        matchedBgStates.add(state);
                    }
                }
            }

            if (matchedBgStates.isEmpty()) return null;
            return new MaterialColorsEntry(isDark, matchedBgStates);
        } catch (Throwable t) {
            Log.w(TAG, "inspectMaterialColors failed", t);
            return null;
        }
    }

    private static final class MaterialColorsEntry {
        final boolean isDark;
        final ArrayList<Object> surfaceStates;

        MaterialColorsEntry(boolean isDark, ArrayList<Object> surfaceStates) {
            this.isDark = isDark;
            this.surfaceStates = surfaceStates;
        }
    }

    private static boolean isDarkFallbackSurface(int argb) {
        double lum = WidgetPaletteExtractor.relativeLuminance(argb);
        if (lum <= 0.004 || lum > 0.11) return false;
        float[] hsl = new float[3];
        rgbToHsl((argb >>> 16) & 0xFF, (argb >>> 8) & 0xFF, argb & 0xFF, hsl);
        return hsl[1] <= 0.16f;
    }

    private static boolean isLightFallbackSurface(int argb) {
        double lum = WidgetPaletteExtractor.relativeLuminance(argb);
        if (lum < 0.90) return false;
        float[] hsl = new float[3];
        rgbToHsl((argb >>> 16) & 0xFF, (argb >>> 8) & 0xFF, argb & 0xFF, hsl);
        return hsl[1] <= 0.08f;
    }

    // ---- Palette transitions ----

    public static void onPaletteChanged(final WidgetPaletteExtractor.PaletteColors next) {
        if (!enabledCached || !isEnabled() || blocked()) return;
        if (next == null) return;
        latestPalette = next;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            dispatchPaletteOnMain(next);
        } else {
            MAIN.post(() -> dispatchPaletteOnMain(next));
        }
    }

    private static WidgetPaletteExtractor.PaletteColors resolveActivePalette() {
        if (!enabledCached || blocked()) return null;
        if (shouldWaitForPlayback() && !CoverPaletteTracker.hasExtractedPalette()) {
            return null;
        }
        return latestPalette != null ? latestPalette : CoverPaletteTracker.getTargetPalette();
    }

    private static void dispatchPaletteOnMain(WidgetPaletteExtractor.PaletteColors next) {
        if (blocked()) return;
        if (!enabledCached) return;
        Activity activity = resumedActivityRef != null ? resumedActivityRef.get() : null;
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !isEligibleActivity(activity)) {
            boolean dark = activeIsDark;
            if (dark || shouldTintLightTheme()) {
                snapComposeColors(deriveThemeColors(next, dark));
            }
            return;
        }
        ActivityThemeHolder holder = getOrCreateHolder(activity);
        holder.attachObserver();
        holder.animateTo(next);
    }

    private static void snapComposeColors(ThemeColors colors) {
        if (!enabledCached) return;
        updateSurface(colors.isDark ? colors.composeBg : 0);
        ensureComposeStates();
        hasActiveTheme = true;
        activeIsDark = colors.isDark;
        if (colors.isDark) {
            fromComposeBg = colors.composeBg;
            toComposeBg = colors.composeBg;
            fromComposeSurface = colors.composeSurface;
            toComposeSurface = colors.composeSurface;
            fromComposeDialog = colors.composeDialog;
            toComposeDialog = colors.composeDialog;
            fromComposeAccent = colors.accent;
            toComposeAccent = colors.accent;
            fromTintStrength = colors.tintStrength;
            toTintStrength = colors.tintStrength;
        } else {
            fromComposeLight = colors.composeBg;
            toComposeLight = colors.composeBg;
        }
        composeProgress = 1f;
        writeComposeColors(1f, true);
    }

    private static void beginComposeTransition(ThemeColors next, boolean firstApply) {
        ensureComposeStates();
        activeIsDark = next.isDark;
        if (firstApply || !hasActiveTheme) {
            if (next.isDark) {
                fromComposeBg = PatchMenu.fixedSurface(primaryDarkBgArgb);
                fromComposeSurface = fromComposeBg;
                fromComposeDialog = primaryDarkDialogArgb;
                fromComposeAccent = next.accent;
                fromTintStrength = 0f;
            } else {
                fromComposeLight = primaryLightSurfaceArgb;
            }
        } else {
            float p = Math.max(0f, Math.min(1f, composeProgress));
            if (next.isDark) {
                fromComposeBg = WidgetPaletteExtractor.lerpArgb(fromComposeBg, toComposeBg, p);
                fromComposeSurface = WidgetPaletteExtractor.lerpArgb(fromComposeSurface, toComposeSurface, p);
                fromComposeDialog = WidgetPaletteExtractor.lerpArgb(fromComposeDialog, toComposeDialog, p);
                fromComposeAccent = WidgetPaletteExtractor.lerpArgb(fromComposeAccent, toComposeAccent, p);
                fromTintStrength = fromTintStrength + (toTintStrength - fromTintStrength) * p;
            } else {
                fromComposeLight = WidgetPaletteExtractor.lerpArgb(fromComposeLight, toComposeLight, p);
            }
        }
        if (!enabledCached) return;
        // A resource table swap can rebind the whole screen to the final color.
        // Keep the current table until the return animation has finished.
        if (!blocked()) updateSurface(next.isDark ? next.composeBg : 0);
        if (next.isDark) {
            toComposeBg = next.composeBg;
            toComposeSurface = next.composeSurface;
            toComposeDialog = next.composeDialog;
            toComposeAccent = next.accent;
            toTintStrength = next.tintStrength;
        } else {
            toComposeLight = next.composeBg;
        }
        hasActiveTheme = true;
        composeProgress = 0f;
        lastComposeWriteMs = 0L;
    }

    private static void writeComposeColors(float fraction, boolean force) {
        long now = SystemClock.uptimeMillis();
        if (!force && fraction > 0f && fraction < 1f && (now - lastComposeWriteMs) < COMPOSE_FRAME_INTERVAL_MS) {
            return;
        }
        lastComposeWriteMs = now;
        composeProgress = Math.max(0f, Math.min(1f, fraction));

        try {
            if (activeIsDark) {
                long bgLong = argbToComposeColor(WidgetPaletteExtractor.lerpArgb(fromComposeBg, toComposeBg, composeProgress));
                long surfLong = argbToComposeColor(WidgetPaletteExtractor.lerpArgb(fromComposeSurface, toComposeSurface, composeProgress));
                long dlgLong = argbToComposeColor(WidgetPaletteExtractor.lerpArgb(fromComposeDialog, toComposeDialog, composeProgress));

                int curAccent = WidgetPaletteExtractor.lerpArgb(fromComposeAccent, toComposeAccent, composeProgress);
                float curStrength = Math.max(0f, Math.min(1f, fromTintStrength + (toTintStrength - fromTintStrength) * composeProgress));
                int packedTintArgb = (Math.round(curStrength * 255f) << 24) | (curAccent & 0x00FFFFFF);
                long tintLong = argbToComposeColor(packedTintArgb);

                if (composeBgState != null && bgLong != lastWrittenComposeBg) {
                    writeComposeColorState(composeBgState, bgLong);
                    lastWrittenComposeBg = bgLong;
                }
                if (composeSurfaceState != null && surfLong != lastWrittenComposeSurface) {
                    writeComposeColorState(composeSurfaceState, surfLong);
                    lastWrittenComposeSurface = surfLong;
                }
                if (composeDialogState != null && dlgLong != lastWrittenComposeDialog) {
                    writeComposeColorState(composeDialogState, dlgLong);
                    lastWrittenComposeDialog = dlgLong;
                }
                if (composeTintState != null && tintLong != lastWrittenComposeTint) {
                    writeComposeColorState(composeTintState, tintLong);
                    lastWrittenComposeTint = tintLong;
                }
                for (MaterialColorsEntry entry : MATERIAL_COLORS.values()) {
                    if (entry != null && entry.isDark) {
                        syncMaterialEntry(entry, bgLong, surfLong, lastWrittenComposeLight);
                    }
                }
            } else if (shouldTintLightTheme()) {
                long lightLong = argbToComposeColor(WidgetPaletteExtractor.lerpArgb(fromComposeLight, toComposeLight, composeProgress));
                if (composeLightSurfaceState != null && lightLong != lastWrittenComposeLight) {
                    writeComposeColorState(composeLightSurfaceState, lightLong);
                    lastWrittenComposeLight = lightLong;
                }
                for (MaterialColorsEntry entry : MATERIAL_COLORS.values()) {
                    if (entry != null && !entry.isDark) {
                        syncMaterialEntry(entry, lastWrittenComposeBg, lastWrittenComposeSurface, lightLong);
                    }
                }
            }
        } catch (Throwable t) {
            if (!loggedComposeWriteError) {
                loggedComposeWriteError = true;
                Log.e(TAG, "writeComposeColors failed", t);
            }
        }
    }

    private static void syncMaterialEntry(MaterialColorsEntry entry, long bgLong, long surfLong, long lightLong) {
        if (entry == null) return;
        long targetLong = entry.isDark ? (surfLong != -1L ? surfLong : bgLong) : lightLong;
        if (targetLong == -1L) return;
        Object boxed = boxComposeColor(targetLong);
        if (boxed == null) return;
        for (Object state : entry.surfaceStates) {
            writeMutableState(state, boxed);
        }
    }

    private static ActivityThemeHolder getOrCreateHolder(Activity activity) {
        ActivityThemeHolder holder = HOLDERS.get(activity);
        if (holder == null) {
            holder = new ActivityThemeHolder(activity);
            HOLDERS.put(activity, holder);
        }
        return holder;
    }

    private static boolean isEligibleActivity(Activity activity) {
        if (activity == null) return false;
        String cls = activity.getClass().getName();
        if (!cls.startsWith("com.soundcloud.")) return false;
        return !isFloatingActivity(activity);
    }

    private static boolean isFloatingActivity(Activity activity) {
        TypedArray ta = null;
        try {
            ta = activity.getTheme().obtainStyledAttributes(new int[]{android.R.attr.windowIsFloating});
            return ta.getBoolean(0, false);
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (ta != null) ta.recycle();
        }
    }

    /** App theme polarity first (android.R.attr.colorBackground), then Configuration.uiMode. */
    private static boolean isDarkTheme(Context ctx) {
        if (ctx != null) {
            try {
                TypedValue tv = new TypedValue();
                if (ctx.getTheme() != null
                        && ctx.getTheme().resolveAttribute(android.R.attr.colorBackground, tv, true)) {
                    int bg = 0;
                    if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                        bg = tv.data;
                    } else if (tv.resourceId != 0) {
                        bg = ctx.getColor(tv.resourceId);
                    }
                    if (bg != 0) {
                        return WidgetPaletteExtractor.relativeLuminance(bg) < 0.35;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (ctx != null && ctx.getResources() != null && ctx.getResources().getConfiguration() != null) {
            int night = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return night == Configuration.UI_MODE_NIGHT_YES;
        }
        return true;
    }

    // ---- Theme color derivation ----

    private static final class ThemeColors {
        final boolean isDark;
        final boolean isAmoledBottom;
        final int top;
        final int mid;
        final int bottom;
        final int bottomBar;
        final int card;
        final int composeBg;
        final int composeSurface;
        final int composeDialog;
        final int accent;
        final float tintStrength;

        ThemeColors(
                boolean isDark,
                boolean isAmoledBottom,
                int top,
                int mid,
                int bottom,
                int bottomBar,
                int card,
                int composeBg,
                int composeSurface,
                int composeDialog,
                int accent,
                float tintStrength
        ) {
            this.isDark = isDark;
            this.isAmoledBottom = isAmoledBottom;
            this.top = top;
            this.mid = mid;
            this.bottom = bottom;
            this.bottomBar = bottomBar;
            this.card = card;
            this.composeBg = composeBg;
            this.composeSurface = composeSurface;
            this.composeDialog = composeDialog;
            this.accent = accent;
            this.tintStrength = tintStrength;
        }
    }

    private static ThemeColors deriveThemeColors(WidgetPaletteExtractor.PaletteColors palette, boolean isDark) {
        if (!isDark) {
            int top = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFFF4F5FA, palette.primaryAccent, 0.20f), 0.34f, 0.89f, 0.94f);
            int mid = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFFFAFAFC, palette.secondaryAccent, 0.12f), 0.26f, 0.93f, 0.97f);
            int bottom = 0xFFFFFFFF;
            int bar = WidgetPaletteExtractor.lerpArgb(0xFFFFFFFF, palette.primaryAccent, 0.06f) | 0xFF000000;
            int card = WidgetPaletteExtractor.lerpArgb(0xFFFFFFFF, palette.secondaryAccent, 0.04f) | 0xFF000000;
            return new ThemeColors(false, false, top, mid, bottom, bar, card, mid, mid, card, palette.primaryAccent, 0.16f);
        }

        String style = getGradientStyle();
        if (STYLE_AMOLED.equals(style)) {
            int top = clampHsl(WidgetPaletteExtractor.lerpArgb(palette.glassTint, palette.primaryAccent, 0.28f), 0.48f, 0.10f, 0.17f);
            int mid = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFF040406, palette.secondaryAccent, 0.12f), 0.36f, 0.035f, 0.075f);
            int card = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFF0C0C0F, palette.primaryAccent, 0.09f), 0.30f, 0.065f, 0.105f);
            return new ThemeColors(true, true, top, mid, 0xFF000000, 0xFF000000, card, mid, mid, card, palette.primaryAccent, 0.34f);
        }

        if (STYLE_SUBTLE.equals(style)) {
            int top = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFF0B0B0F, palette.primaryAccent, 0.14f), 0.36f, 0.07f, 0.11f);
            int mid = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFF08080B, palette.secondaryAccent, 0.09f), 0.28f, 0.04f, 0.07f);
            int bottom = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFF040406, palette.primaryAccent, 0.04f), 0.24f, 0.015f, 0.035f);
            int card = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFF121216, palette.primaryAccent, 0.06f), 0.26f, 0.07f, 0.105f);
            return new ThemeColors(true, false, top, mid, bottom, 0xFF050507, card, mid, mid, card, palette.primaryAccent, 0.24f);
        }

        // Default: STYLE_FULL
        int top = clampHsl(WidgetPaletteExtractor.lerpArgb(palette.glassTint, palette.primaryAccent, 0.30f), 0.50f, 0.12f, 0.19f);
        int mid = clampHsl(WidgetPaletteExtractor.lerpArgb(palette.glassTint, palette.secondaryAccent, 0.18f), 0.42f, 0.065f, 0.115f);
        int bottom = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFF060608, palette.secondaryAccent, 0.10f), 0.34f, 0.025f, 0.055f);
        int bottomBar = clampHsl(WidgetPaletteExtractor.lerpArgb(0xFF050507, palette.primaryAccent, 0.09f), 0.32f, 0.02f, 0.05f);
        int card = clampHsl(WidgetPaletteExtractor.lerpArgb(mid, 0xFFFFFFFF, 0.05f), 0.30f, 0.095f, 0.145f);
        return new ThemeColors(true, false, top, mid, bottom, bottomBar, card, mid, mid, card, palette.primaryAccent, 0.42f);
    }

    private static int tintPreservingLuminance(int origArgb, int coverAccentRgb, float blendStrength) {
        int origAlpha = Color.alpha(origArgb);
        if (origAlpha == 0) return origArgb;
        float[] origHsl = new float[3];
        float[] accHsl = new float[3];
        rgbToHsl((origArgb >>> 16) & 0xFF, (origArgb >>> 8) & 0xFF, origArgb & 0xFF, origHsl);
        rgbToHsl((coverAccentRgb >>> 16) & 0xFF, (coverAccentRgb >>> 8) & 0xFF, coverAccentRgb & 0xFF, accHsl);

        if (accHsl[1] < 0.08f) {
            origHsl[1] = Math.min(origHsl[1], 0.05f);
        } else {
            origHsl[0] = accHsl[0];
            origHsl[1] = Math.min(0.40f, Math.max(origHsl[1], accHsl[1] * blendStrength));
            if (origHsl[2] < 0.03f && origHsl[1] > 0.05f) {
                origHsl[2] = 0.045f * blendStrength;
            }
        }
        return (origAlpha << 24) | (hslToRgb(origHsl) & 0x00FFFFFF);
    }

    private static int sampleGradientStop(int top, int mid, int bottom, float t) {
        float c = Math.max(0f, Math.min(1f, t));
        if (c <= 0.5f) {
            return WidgetPaletteExtractor.lerpArgb(top, mid, c * 2f);
        }
        return WidgetPaletteExtractor.lerpArgb(mid, bottom, (c - 0.5f) * 2f);
    }

    private static int clampHsl(int argb, float maxSat, float minLight, float maxLight) {
        float[] hsl = new float[3];
        rgbToHsl((argb >>> 16) & 0xFF, (argb >>> 8) & 0xFF, argb & 0xFF, hsl);
        if (hsl[1] > maxSat) hsl[1] = maxSat;
        if (hsl[2] < minLight) hsl[2] = minLight;
        if (hsl[2] > maxLight) hsl[2] = maxLight;
        return hslToRgb(hsl);
    }

    private static void rgbToHsl(int r, int g, int b, float[] out) {
        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float d = max - min;
        float l = (max + min) * 0.5f;
        float s;
        float h;
        if (d == 0f) {
            h = 0f;
            s = 0f;
        } else {
            s = l > 0.5f ? d / (2f - max - min) : d / (max + min);
            if (max == rf) h = ((gf - bf) / d + (gf < bf ? 6f : 0f)) * 60f;
            else if (max == gf) h = ((bf - rf) / d + 2f) * 60f;
            else h = ((rf - gf) / d + 4f) * 60f;
        }
        out[0] = h;
        out[1] = s;
        out[2] = l;
    }

    private static int hslToRgb(float[] hsl) {
        float h = ((hsl[0] % 360f) + 360f) % 360f;
        float s = Math.max(0f, Math.min(1f, hsl[1]));
        float l = Math.max(0f, Math.min(1f, hsl[2]));
        float c = (1f - Math.abs(2f * l - 1f)) * s;
        float x = c * (1f - Math.abs((h / 60f) % 2f - 1f));
        float m = l - c * 0.5f;
        float rf, gf, bf;
        if (h < 60f) { rf = c; gf = x; bf = 0f; }
        else if (h < 120f) { rf = x; gf = c; bf = 0f; }
        else if (h < 180f) { rf = 0f; gf = c; bf = x; }
        else if (h < 240f) { rf = 0f; gf = x; bf = c; }
        else if (h < 300f) { rf = x; gf = 0f; bf = c; }
        else { rf = c; gf = 0f; bf = x; }
        int ri = Math.max(0, Math.min(255, Math.round((rf + m) * 255f)));
        int gi = Math.max(0, Math.min(255, Math.round((gf + m) * 255f)));
        int bi = Math.max(0, Math.min(255, Math.round((bf + m) * 255f)));
        return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
    }

    private static boolean isDividerColor(int color) {
        int a = Color.alpha(color);
        if (a < 12) return false;
        float[] hsl = new float[3];
        rgbToHsl((color >>> 16) & 0xFF, (color >>> 8) & 0xFF, color & 0xFF, hsl);
        if (a < 240) return hsl[1] <= 0.18f;
        double lum = WidgetPaletteExtractor.relativeLuminance(color);
        return lum <= 0.38 && hsl[1] <= 0.22f;
    }

    private static boolean isColorMatch(int color, int role, boolean isDark) {
        if (role == ROLE_DIVIDER) return isDividerColor(color);
        if (Color.alpha(color) < 240) return false;
        if (isDark && (color==PatchMenu.fixedSurface(0) || color==dynamicSurface || EXPECTED_DARK_BG_COLORS.contains(color))) return true;
        if (!isDark && EXPECTED_LIGHT_SURFACE_COLORS.contains(color)) return true;
        double lum = WidgetPaletteExtractor.relativeLuminance(color);
        if (isDark) {
            if (role == ROLE_FULL_GRADIENT && lum <= 0.16) return true;
            if (lum <= 0.04) return true;
            float[] hsl = new float[3];
            rgbToHsl((color >>> 16) & 0xFF, (color >>> 8) & 0xFF, color & 0xFF, hsl);
            if (lum <= 0.10) return hsl[1] <= 0.58f;
            return lum <= 0.25 && hsl[1] <= 0.18f;
        } else {
            if (role == ROLE_FULL_GRADIENT && lum >= 0.78) return true;
            float[] hsl = new float[3];
            rgbToHsl((color >>> 16) & 0xFF, (color >>> 8) & 0xFF, color & 0xFF, hsl);
            return lum >= 0.85 && hsl[1] <= 0.12f;
        }
    }

    private static boolean hasRoundedCorners(GradientDrawable gd) {
        try {
            if (gd.getCornerRadius() > 0.5f) return true;
            float[] radii = gd.getCornerRadii();
            if (radii != null) {
                for (float r : radii) {
                    if (r > 0.5f) return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static String getEntryNameCached(Resources res, int id) {
        if (res == null || id <= 0 || (id >>> 24) == 0x01) return "";
        String cached = ENTRY_NAME_CACHE.get(id);
        if (cached != null) return cached;
        String name = "";
        try {
            name = res.getResourceEntryName(id).toLowerCase();
        } catch (Throwable ignored) {
        }
        ENTRY_NAME_CACHE.put(id, name);
        return name;
    }

    private static boolean isBlacklistedName(String lowerName) {
        if (lowerName == null || lowerName.isEmpty()) return false;
        for (String token : BLACKLIST_TOKENS) {
            if (lowerName.contains(token)) return true;
        }
        return false;
    }

    private static boolean isExactScToolbar(View view) {
        String cls = view.getClass().getName();
        return CLS_NAV_TOOLBAR.equals(cls) || CLS_COLLAPSING_APPBAR.equals(cls);
    }

    private static boolean isExactSheetGap(String entryName) {
        return "context_view_divider".equals(entryName) || "fullscreentrackbottommenu".equals(entryName);
    }

    // ---- Wrapper unwrapping for classic Views ----

    private static final class BgSlot {
        final Drawable ownerBg;
        final Drawable inner;
        final Drawable parent;
        final int layerIndex;

        BgSlot(Drawable ownerBg, Drawable inner, Drawable parent, int layerIndex) {
            this.ownerBg = ownerBg;
            this.inner = inner;
            this.parent = parent;
            this.layerIndex = layerIndex;
        }
    }

    private static BgSlot resolveBgSlot(Drawable ownerBg) {
        if (ownerBg == null) return null;
        Drawable parent = null;
        int layerIdx = -1;
        Drawable cur = ownerBg;
        for (int depth = 0; depth < 4 && cur != null; depth++) {
            if (cur instanceof ColorDrawable || cur instanceof GradientDrawable) {
                return new BgSlot(ownerBg, cur, parent, layerIdx);
            }
            if (cur instanceof DrawableWrapper) {
                parent = cur;
                layerIdx = -1;
                cur = ((DrawableWrapper) cur).getDrawable();
            } else if (cur instanceof LayerDrawable) {
                LayerDrawable ld = (LayerDrawable) cur;
                int n = ld.getNumberOfLayers();
                Drawable found = null;
                int foundIdx = -1;
                for (int i = n - 1; i >= 0; i--) {
                    Drawable child = ld.getDrawable(i);
                    if (child instanceof ColorDrawable || child instanceof GradientDrawable) {
                        found = child;
                        foundIdx = i;
                        break;
                    }
                }
                if (found != null) {
                    return new BgSlot(ownerBg, found, ld, foundIdx);
                }
                if (n > 0) {
                    parent = ld;
                    layerIdx = 0;
                    cur = ld.getDrawable(0);
                } else {
                    break;
                }
            } else {
                break;
            }
        }
        return null;
    }

    private static void replaceSlotDrawable(View view, BgSlot slot, Drawable replacement) {
        if (view.getWidth() > 0 && view.getHeight() > 0) {
            Rect oldBounds = slot.inner.getBounds();
            if (oldBounds != null && !oldBounds.isEmpty()) {
                replacement.setBounds(oldBounds);
            } else {
                replacement.setBounds(0, 0, view.getWidth(), view.getHeight());
            }
        }
        if (slot.parent instanceof DrawableWrapper) {
            ((DrawableWrapper) slot.parent).setDrawable(replacement);
            view.invalidate();
        } else if (slot.parent instanceof LayerDrawable && slot.layerIndex >= 0) {
            ((LayerDrawable) slot.parent).setDrawable(slot.layerIndex, replacement);
            view.invalidate();
        } else {
            view.setBackground(replacement);
        }
    }

    // ---- Window-space synchronized crossfade gradient drawable (zero alloc per frame) ----

    private static final class WindowSpaceGradientDrawable extends Drawable {
        private final WeakReference<View> hostRef;
        private final boolean isWindowRoot;
        private final Paint fromPaint = new Paint(Paint.DITHER_FLAG);
        private final Paint toPaint = new Paint(Paint.DITHER_FLAG);
        private final int[] loc = new int[2];

        private int fromTop, fromMid, fromBottom;
        private int toTop, toMid, toBottom;
        private int masterAlpha = 255;
        private float progress = 1f;

        private int lastWinTop = Integer.MIN_VALUE;
        private int lastWinH = -1;
        private int builtFrom0, builtFrom1, builtFrom2;
        private int builtTo0, builtTo1, builtTo2;

        WindowSpaceGradientDrawable(View host, boolean isWindowRoot, int top, int mid, int bottom) {
            this.hostRef = host != null ? new WeakReference<>(host) : null;
            this.isWindowRoot = isWindowRoot;
            this.fromTop = top;
            this.fromMid = mid;
            this.fromBottom = bottom;
            this.toTop = top;
            this.toMid = mid;
            this.toBottom = bottom;
            fromPaint.setStyle(Paint.Style.FILL);
            toPaint.setStyle(Paint.Style.FILL);
        }

        void snapTo(int top, int mid, int bottom) {
            fromTop = top; fromMid = mid; fromBottom = bottom;
            toTop = top; toMid = mid; toBottom = bottom;
            progress = 1f;
            invalidateSelf();
        }

        void beginTransition(int newTop, int newMid, int newBottom) {
            if (toTop == newTop && toMid == newMid && toBottom == newBottom && progress >= 1f) {
                return;
            }
            float p = Math.max(0f, Math.min(1f, progress));
            fromTop = WidgetPaletteExtractor.lerpArgb(fromTop, toTop, p);
            fromMid = WidgetPaletteExtractor.lerpArgb(fromMid, toMid, p);
            fromBottom = WidgetPaletteExtractor.lerpArgb(fromBottom, toBottom, p);
            toTop = newTop;
            toMid = newMid;
            toBottom = newBottom;
            progress = 0f;
            invalidateSelf();
        }

        void setProgress(float fraction) {
            progress = Math.max(0f, Math.min(1f, fraction));
            invalidateSelf();
        }

        private void syncShaders(Rect b) {
            int winTop = 0;
            int winH = b.height();
            if (!isWindowRoot) {
                View host = hostRef != null ? hostRef.get() : null;
                if (host != null && host.isAttachedToWindow()) {
                    host.getLocationInWindow(loc);
                    winTop = loc[1];
                    View root = host.getRootView();
                    if (root != null && root.getHeight() > 0) {
                        winH = root.getHeight();
                    }
                }
            }
            if (winH <= 0) winH = Math.max(1, b.height());

            if (lastWinTop != winTop || lastWinH != winH
                    || builtFrom0 != fromTop || builtFrom1 != fromMid || builtFrom2 != fromBottom
                    || builtTo0 != toTop || builtTo1 != toMid || builtTo2 != toBottom) {
                lastWinTop = winTop;
                lastWinH = winH;
                builtFrom0 = fromTop; builtFrom1 = fromMid; builtFrom2 = fromBottom;
                builtTo0 = toTop; builtTo1 = toMid; builtTo2 = toBottom;

                float y0 = -winTop;
                float y1 = winH - winTop;
                fromPaint.setShader(new LinearGradient(
                        0f, y0, 0f, y1,
                        new int[]{fromTop, fromMid, fromBottom},
                        null,
                        Shader.TileMode.CLAMP));
                toPaint.setShader(new LinearGradient(
                        0f, y0, 0f, y1,
                        new int[]{toTop, toMid, toBottom},
                        null,
                        Shader.TileMode.CLAMP));
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            syncShaders(b);
            if (progress >= 1f) {
                toPaint.setAlpha(masterAlpha);
                canvas.drawRect(b, toPaint);
            } else if (progress <= 0f) {
                fromPaint.setAlpha(masterAlpha);
                canvas.drawRect(b, fromPaint);
            } else {
                fromPaint.setAlpha(masterAlpha);
                canvas.drawRect(b, fromPaint);
                toPaint.setAlpha(Math.round(progress * masterAlpha));
                canvas.drawRect(b, toPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            masterAlpha = Math.max(0, Math.min(255, alpha));
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fromPaint.setColorFilter(colorFilter);
            toPaint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }

    private interface ManagedTarget {
        Drawable getOwnerBackground();
        void beginTransition(ThemeColors target);
        void snapTo(ThemeColors target);
        void applyProgress(float fraction);
    }

    private static final class GradientTarget implements ManagedTarget {
        final Drawable ownerBg;
        final WindowSpaceGradientDrawable drawable;

        GradientTarget(Drawable ownerBg, WindowSpaceGradientDrawable drawable) {
            this.ownerBg = ownerBg;
            this.drawable = drawable;
        }

        @Override public Drawable getOwnerBackground() { return ownerBg; }
        @Override public void beginTransition(ThemeColors t) { drawable.beginTransition(t.top, t.mid, t.bottom); }
        @Override public void snapTo(ThemeColors t) { drawable.snapTo(t.top, t.mid, t.bottom); }
        @Override public void applyProgress(float f) { drawable.setProgress(f); }
    }

    private static final class SolidTarget implements ManagedTarget {
        final Drawable ownerBg;
        final Drawable innerDrawable;
        final int role;
        int fromColor;
        int toColor;
        float progress = 1f;

        SolidTarget(Drawable ownerBg, Drawable innerDrawable, int role, int initialColor) {
            this.ownerBg = ownerBg;
            this.innerDrawable = innerDrawable;
            this.role = role;
            this.fromColor = initialColor;
            this.toColor = initialColor;
        }

        @Override public Drawable getOwnerBackground() { return ownerBg; }

        private int pickColor(ThemeColors t) {
            // Top bars and bottom-sheet gaps match composeSurface seamlessly with zero horizontal step.
            if (role == ROLE_TOP_BAR) return t.composeSurface;
            if (role == ROLE_BOTTOM_BAR) return t.bottomBar;
            return t.card;
        }

        @Override
        public void beginTransition(ThemeColors target) {
            fromColor = WidgetPaletteExtractor.lerpArgb(fromColor, toColor, progress);
            toColor = pickColor(target);
            progress = 0f;
        }

        @Override
        public void snapTo(ThemeColors target) {
            int next = pickColor(target);
            fromColor = next;
            toColor = next;
            progress = 1f;
            writeColor(next);
        }

        @Override
        public void applyProgress(float fraction) {
            progress = Math.max(0f, Math.min(1f, fraction));
            writeColor(WidgetPaletteExtractor.lerpArgb(fromColor, toColor, progress));
        }

        private void writeColor(int color) {
            if (innerDrawable instanceof ColorDrawable) {
                ((ColorDrawable) innerDrawable).setColor(color);
            } else if (innerDrawable instanceof GradientDrawable) {
                ((GradientDrawable) innerDrawable).setColor(color);
            }
        }
    }

    private static final class DividerTarget implements ManagedTarget {
        final Drawable ownerBg;
        final Drawable innerDrawable;
        final int origColor;
        int fromColor;
        int toColor;
        float progress = 1f;

        DividerTarget(Drawable ownerBg, Drawable innerDrawable, int origColor) {
            this.ownerBg = ownerBg;
            this.innerDrawable = innerDrawable;
            this.origColor = origColor;
            this.fromColor = origColor;
            this.toColor = origColor;
        }

        @Override public Drawable getOwnerBackground() { return ownerBg; }

        private int computeDividerColor(ThemeColors target) {
            return tintPreservingLuminance(origColor, target.accent, target.tintStrength * 0.85f);
        }

        @Override
        public void beginTransition(ThemeColors target) {
            fromColor = WidgetPaletteExtractor.lerpArgb(fromColor, toColor, progress);
            toColor = computeDividerColor(target);
            progress = 0f;
        }

        @Override
        public void snapTo(ThemeColors target) {
            int next = computeDividerColor(target);
            fromColor = next;
            toColor = next;
            progress = 1f;
            writeColor(next);
        }

        @Override
        public void applyProgress(float fraction) {
            progress = Math.max(0f, Math.min(1f, fraction));
            writeColor(WidgetPaletteExtractor.lerpArgb(fromColor, toColor, progress));
        }

        private void writeColor(int color) {
            if (innerDrawable instanceof ColorDrawable) {
                ((ColorDrawable) innerDrawable).setColor(color);
            } else if (innerDrawable instanceof GradientDrawable) {
                ((GradientDrawable) innerDrawable).setColor(color);
            }
        }
    }

    private static final class RoundedGradientTarget implements ManagedTarget {
        final Drawable ownerBg;
        final GradientDrawable drawable;
        final WeakReference<View> hostRef;
        final int[] loc = new int[2];
        final int[] fromStops = new int[3];
        final int[] toStops = new int[3];
        final int[] curStops = new int[3];
        float progress = 1f;

        RoundedGradientTarget(View host, Drawable ownerBg, GradientDrawable drawable, int startColor) {
            this.hostRef = new WeakReference<>(host);
            this.ownerBg = ownerBg;
            this.drawable = drawable;
            this.drawable.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
            fromStops[0] = startColor; fromStops[1] = startColor; fromStops[2] = startColor;
            toStops[0] = startColor; toStops[1] = startColor; toStops[2] = startColor;
        }

        @Override public Drawable getOwnerBackground() { return ownerBg; }

        private void sampleWindowStops(ThemeColors t, int[] out) {
            View host = hostRef.get();
            if (host != null && host.isAttachedToWindow() && host.getHeight() > 0) {
                View root = host.getRootView();
                int winH = root != null && root.getHeight() > 0 ? root.getHeight() : host.getHeight();
                host.getLocationInWindow(loc);
                float t0 = loc[1] / (float) winH;
                float t1 = (loc[1] + host.getHeight() * 0.5f) / (float) winH;
                float t2 = (loc[1] + host.getHeight()) / (float) winH;
                out[0] = sampleGradientStop(t.top, t.mid, t.bottom, t0);
                out[1] = sampleGradientStop(t.top, t.mid, t.bottom, t1);
                out[2] = sampleGradientStop(t.top, t.mid, t.bottom, t2);
            } else {
                out[0] = t.top; out[1] = t.mid; out[2] = t.bottom;
            }
        }

        @Override
        public void beginTransition(ThemeColors target) {
            float p = Math.max(0f, Math.min(1f, progress));
            for (int i = 0; i < 3; i++) {
                fromStops[i] = WidgetPaletteExtractor.lerpArgb(fromStops[i], toStops[i], p);
            }
            sampleWindowStops(target, toStops);
            progress = 0f;
        }

        @Override
        public void snapTo(ThemeColors target) {
            sampleWindowStops(target, toStops);
            for (int i = 0; i < 3; i++) {
                fromStops[i] = toStops[i];
                curStops[i] = toStops[i];
            }
            progress = 1f;
            drawable.setColors(new int[]{toStops[0], toStops[1], toStops[2]});
        }

        @Override
        public void applyProgress(float fraction) {
            progress = Math.max(0f, Math.min(1f, fraction));
            for (int i = 0; i < 3; i++) {
                curStops[i] = WidgetPaletteExtractor.lerpArgb(fromStops[i], toStops[i], progress);
            }
            drawable.setColors(curStops);
        }
    }

    // ---- Shared View-tree binding helper ----

    private static void scanViewTree(
            View root,
            int containerW,
            int screenH,
            float density,
            ThemeColors target,
            boolean bindAtInitialColors,
            boolean isDialog,
            WeakHashMap<View, ManagedTarget> targets,
            int[] tmpLoc
    ) {
        if (root == null) return;
        Resources res = root.getResources();
        scanNode(root, res, containerW, screenH, density, target, bindAtInitialColors, isDialog, targets, tmpLoc, 0);
    }

    private static void scanNode(
            View view,
            Resources res,
            int containerW,
            int screenH,
            float density,
            ThemeColors target,
            boolean bindAtInitialColors,
            boolean isDialog,
            WeakHashMap<View, ManagedTarget> targets,
            int[] tmpLoc,
            int depth
    ) {
        if (view == null || depth > MAX_TREE_DEPTH) return;
        if (view.getClass().getName().startsWith("cv.nguoiquanli.nqlpatches.extension.soundcloud.")) return;

        String entryName = getEntryNameCached(res, view.getId());
        boolean forceBind = isExactScToolbar(view) || isExactSheetGap(entryName);

        ManagedTarget existing = targets.get(view);
        Drawable bg = view.getBackground();
        if (existing != null && bg == existing.getOwnerBackground()) {
            // Already managed; still descend into children.
        } else if (bg != null || forceBind) {
            tryBindView(view, bg, entryName, forceBind, containerW, screenH, density, target, bindAtInitialColors, isDialog, targets, tmpLoc);
        }

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                scanNode(vg.getChildAt(i), res, containerW, screenH, density, target, bindAtInitialColors, isDialog, targets, tmpLoc, depth + 1);
            }
        }
    }

    private static void bindForcedSurface(View view, ThemeColors target, boolean bindAtInitialColors, WeakHashMap<View, ManagedTarget> targets) {
        // Keep an existing binding: rebinding on every scan would cancel its crossfade.
        ManagedTarget existing = targets.get(view);
        if (existing != null && view.getBackground() == existing.getOwnerBackground()) return;
        int seed = target.isDark ? primaryDarkBgArgb : primaryLightSurfaceArgb;
        ColorDrawable cd = new ColorDrawable(bindAtInitialColors ? seed : target.composeSurface);
        view.setBackground(cd);
        SolidTarget st = new SolidTarget(cd, cd, ROLE_TOP_BAR, seed);
        if (!bindAtInitialColors) st.snapTo(target);
        targets.put(view, st);
    }

    private static void tryBindView(
            View view,
            Drawable bg,
            String entryName,
            boolean forceBind,
            int containerW,
            int screenH,
            float density,
            ThemeColors target,
            boolean bindAtInitialColors,
            boolean isDialog,
            WeakHashMap<View, ManagedTarget> targets,
            int[] tmpLoc
    ) {
        if (bg instanceof WindowSpaceGradientDrawable) {
            WindowSpaceGradientDrawable wgd = (WindowSpaceGradientDrawable) bg;
            if (!bindAtInitialColors && !targets.containsKey(view)) {
                wgd.snapTo(target.top, target.mid, target.bottom);
            }
            targets.put(view, new GradientTarget(bg, wgd));
            return;
        }

        // Exact SoundCloud headers & bottom-sheet gaps from verified APK layouts.
        if (isExactScToolbar(view) || "context_view_divider".equals(entryName)) {
            bindForcedSurface(view, target, bindAtInitialColors, targets);
            return;
        }
        if ("fullscreentrackbottommenu".equals(entryName)) {
            BgSlot rawMenuSlot = resolveBgSlot(bg);
            if (rawMenuSlot == null) {
                bindForcedSurface(view, target, bindAtInitialColors, targets);
                return;
            }
        }

        if (bg == null) return;
        if (view instanceof ImageView || view instanceof TextView || view instanceof ProgressBar) return;
        if (CLS_SEARCH_BAR_VIEW.equals(view.getClass().getName())) return;
        if (isBlacklistedName(entryName)) return;

        int role = classifyRole(view, entryName, containerW, screenH, density, isDialog, tmpLoc);
        if (role == ROLE_NONE) return;

        BgSlot rawSlot = resolveBgSlot(bg);
        if (rawSlot == null) return;

        int origColor;
        if (rawSlot.inner instanceof ColorDrawable) {
            origColor = ((ColorDrawable) rawSlot.inner).getColor();
            if (!isColorMatch(origColor, role, target.isDark)) return;
        } else {
            GradientDrawable gd = (GradientDrawable) rawSlot.inner;
            if (gd.getShape() != GradientDrawable.RECTANGLE) return;
            ColorStateList csl = gd.getColor();
            if (csl != null) {
                origColor = csl.getDefaultColor();
                if (!isColorMatch(origColor, role, target.isDark)) return;
            } else {
                int[] cols = gd.getColors();
                if (cols == null || cols.length == 0) return;
                for (int c : cols) {
                    if (!isColorMatch(c, role, target.isDark)) return;
                }
                origColor = cols[0];
            }
        }

        Drawable mutatedOwner = bg.mutate();
        if (mutatedOwner != bg) {
            view.setBackground(mutatedOwner);
        }
        BgSlot slot = resolveBgSlot(mutatedOwner);
        if (slot == null) return;

        if (role == ROLE_DIVIDER) {
            DividerTarget dt = new DividerTarget(mutatedOwner, slot.inner, origColor);
            if (!bindAtInitialColors) dt.snapTo(target);
            targets.put(view, dt);
            return;
        }

        // Top bars use solid composeSurface to blend seamlessly with Compose bodies underneath.
        boolean useWindowGradient = !isDialog
                && (role == ROLE_FULL_GRADIENT
                || (role == ROLE_BOTTOM_BAR && !target.isAmoledBottom));

        if (slot.inner instanceof ColorDrawable) {
            if (useWindowGradient) {
                WindowSpaceGradientDrawable wgd = bindAtInitialColors
                        ? new WindowSpaceGradientDrawable(view, false, origColor, origColor, origColor)
                        : new WindowSpaceGradientDrawable(view, false, target.top, target.mid, target.bottom);
                replaceSlotDrawable(view, slot, wgd);
                Drawable newOwner = (slot.parent == null) ? wgd : mutatedOwner;
                targets.put(view, new GradientTarget(newOwner, wgd));
            } else {
                SolidTarget st = new SolidTarget(mutatedOwner, slot.inner, role, origColor);
                if (!bindAtInitialColors) st.snapTo(target);
                targets.put(view, st);
            }
            return;
        }

        GradientDrawable gd = (GradientDrawable) slot.inner;
        if (useWindowGradient) {
            if (hasRoundedCorners(gd)) {
                RoundedGradientTarget rt = new RoundedGradientTarget(view, mutatedOwner, gd, origColor);
                if (!bindAtInitialColors) rt.snapTo(target);
                targets.put(view, rt);
            } else {
                WindowSpaceGradientDrawable wgd = bindAtInitialColors
                        ? new WindowSpaceGradientDrawable(view, false, origColor, origColor, origColor)
                        : new WindowSpaceGradientDrawable(view, false, target.top, target.mid, target.bottom);
                replaceSlotDrawable(view, slot, wgd);
                Drawable newOwner = (slot.parent == null) ? wgd : mutatedOwner;
                targets.put(view, new GradientTarget(newOwner, wgd));
            }
        } else {
            SolidTarget st = new SolidTarget(mutatedOwner, gd, role, origColor);
            if (!bindAtInitialColors) st.snapTo(target);
            targets.put(view, st);
        }
    }

    private static int classifyRole(
            View view,
            String entryName,
            int containerW,
            int screenH,
            float density,
            boolean isDialog,
            int[] tmpLoc
    ) {
        if (PatchMenu.settingsGroup(view)) return ROLE_FULL_GRADIENT;
        if ("track_page_background".equals(entryName) || "player_track_page".equals(entryName)) {
            return ROLE_FULL_GRADIENT;
        }
        if ("player_bottom_bar".equals(entryName) || "footer_controls".equals(entryName)) {
            return ROLE_BOTTOM_BAR;
        }

        int w = view.getWidth();
        int h = view.getHeight();
        if (w <= 0 || h <= 0) return ROLE_NONE;

        if (!(view instanceof ViewGroup)
                && w >= containerW * 0.50f
                && h >= 1
                && h <= Math.max(4, Math.round(2.5f * density))) {
            return ROLE_DIVIDER;
        }

        String viewCls = view.getClass().getName();
        if (!isDialog && (viewCls.endsWith(".RailTabBar") || viewCls.contains("NavigationRail")) && h >= screenH * 0.50f) {
            return ROLE_FULL_GRADIENT;
        }

        if (isDialog) {
            if ("fullscreentrackbottommenu".equals(entryName)) return ROLE_TOP_BAR;
            if (w >= containerW * 0.60f && h >= 28f * density) return ROLE_CARD;
            return ROLE_NONE;
        }

        if (w >= containerW * 0.80f && h >= screenH * 0.45f) {
            return ROLE_FULL_GRADIENT;
        }

        ViewParent parent = view.getParent();
        String parentCls = parent != null ? parent.getClass().getName() : "";
        boolean inScrollingList = parentCls.contains("RecyclerView")
                || parentCls.contains("ListView")
                || parentCls.contains("Lazy");

        boolean isHeaderName = entryName.contains("tabs") || entryName.contains("tab_bar")
                || entryName.contains("tab_layout") || entryName.contains("tab_strip") || entryName.contains("toolbar")
                || entryName.contains("app_bar")
                || entryName.contains("appbar")
                || entryName.contains("header")
                || entryName.contains("top_bar")
                || entryName.contains("topbar")
                || entryName.contains("action_bar")
                || entryName.contains("status_bar");
        boolean isHeaderClass = viewCls.endsWith("TabLayout") || viewCls.endsWith("TabBar") || viewCls.contains("Toolbar")
                || viewCls.contains("AppBar")
                || viewCls.contains("CollapsingToolbar")
                || viewCls.contains("ActionBar");

        if (!inScrollingList && (isHeaderName || isHeaderClass) && w >= containerW * 0.70f && h >= 1 && h < screenH * 0.48f) {
            return ROLE_TOP_BAR;
        }

        if (!inScrollingList && w >= containerW * 0.80f && h >= 1 && h <= Math.round(screenH * 0.42f)) {
            view.getLocationInWindow(tmpLoc);
            int topY = tmpLoc[1];
            if (topY <= screenH * 0.22f) return ROLE_TOP_BAR;
            if (h >= 40f * density && h <= 145f * density && topY + h >= screenH * 0.72f) return ROLE_BOTTOM_BAR;
        }

        if (w >= containerW * 0.60f && h >= 48f * density && h < screenH * 0.45f) {
            return ROLE_CARD;
        }

        return ROLE_NONE;
    }

    // ---- Dialog / BottomSheet holder ----

    private static final class DialogThemeHolder implements View.OnAttachStateChangeListener {
        final WeakReference<View> decorRef;
        final WeakHashMap<View, ManagedTarget> targets = new WeakHashMap<>();
        final int[] tmpLoc = new int[2];
        boolean observerAttached;
        boolean scanScheduled;
        boolean scanning;
        long lastScanMs;
        int lastLoggedCount = -1;

        final Runnable scanRunnable = new Runnable() {
            @Override
            public void run() {
                scanScheduled = false;
                if (scanning) return;
                View decor = decorRef.get();
                if (decor == null || !decor.isAttachedToWindow() || !hasActiveTheme) return;
                WidgetPaletteExtractor.PaletteColors palette = resolveActivePalette();
                if (palette == null) return;
                boolean dark = isDarkTheme(decor.getContext());
                if (!dark && !shouldTintLightTheme()) return;
                scanning = true;
                lastScanMs = SystemClock.uptimeMillis();
                try {
                    scanAndSnap(deriveThemeColors(palette, dark));
                } finally {
                    scanning = false;
                }
            }
        };

        final ViewTreeObserver.OnGlobalLayoutListener layoutListener = () -> {
            if (scanning || scanScheduled) return;
            long elapsed = SystemClock.uptimeMillis() - lastScanMs;
            if (elapsed >= LAYOUT_SCAN_DEBOUNCE_MS) {
                scanRunnable.run();
            } else {
                scanScheduled = true;
                MAIN.postDelayed(scanRunnable, LAYOUT_SCAN_DEBOUNCE_MS - elapsed);
            }
        };

        DialogThemeHolder(View decor) {
            this.decorRef = new WeakReference<>(decor);
        }

        void attachObserver() {
            if (observerAttached) return;
            View decor = decorRef.get();
            if (decor == null) return;
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnGlobalLayoutListener(layoutListener);
                observerAttached = true;
            }
        }

        void scanAndSnap(ThemeColors colors) {
            View decor = decorRef.get();
            if (decor == null || !decor.isAttachedToWindow()) return;
            DisplayMetrics dm = decor.getResources().getDisplayMetrics();
            if (dm == null) return;
            int cw = decor.getWidth() > 0 ? decor.getWidth() : dm.widthPixels;
            scanViewTree(decor, cw, dm.heightPixels, dm.density, colors, false, true, targets, tmpLoc);
            for (ManagedTarget t : targets.values()) {
                t.snapTo(colors);
            }
            int sz = targets.size();
            if (sz != lastLoggedCount) {
                lastLoggedCount = sz;
                Log.i(TAG, "dialog bound: " + sz + " w=" + cw + " h=" + decor.getHeight());
            }
        }

        void beginTransition(ThemeColors next) {
            Iterator<Map.Entry<View, ManagedTarget>> it = targets.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, ManagedTarget> e = it.next();
                View v = e.getKey();
                ManagedTarget t = e.getValue();
                if (v == null || v.getBackground() != t.getOwnerBackground()) {
                    it.remove();
                    continue;
                }
                t.beginTransition(next);
            }
        }

        void applyProgress(float fraction) {
            for (Map.Entry<View, ManagedTarget> e : targets.entrySet()) {
                View v = e.getKey();
                ManagedTarget t = e.getValue();
                if (v != null && v.getBackground() == t.getOwnerBackground()) {
                    t.applyProgress(fraction);
                }
            }
        }

        @Override public void onViewAttachedToWindow(View v) {}

        @Override
        public void onViewDetachedFromWindow(View v) {
            MAIN.removeCallbacks(scanRunnable);
            scanScheduled = false;
            if (observerAttached) {
                ViewTreeObserver vto = v.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnGlobalLayoutListener(layoutListener);
                }
                observerAttached = false;
            }
            v.removeOnAttachStateChangeListener(this);
            targets.clear();
            DIALOG_HOLDERS.remove(v);
        }
    }

    // ---- Per-Activity classic View controller ----

    private static final class ActivityThemeHolder {
        final WeakReference<Activity> activityRef;
        final WeakHashMap<View, ManagedTarget> targets = new WeakHashMap<>();
        final int[] tmpLoc = new int[2];

        WindowSpaceGradientDrawable windowBg;
        boolean observerAttached;
        boolean scanScheduled;
        boolean scanning;
        long lastScanMs;
        boolean currentIsDark = true;
        boolean ownsStatusBar;
        boolean ownsNavBar;
        int fromStatusColor;
        int toStatusColor;
        int fromNavColor;
        int toNavColor;
        float barProgress = 1f;
        int lastLoggedTargets = -1;

        ThemeColors activeColors;

        final Runnable scanRunnable = new Runnable() {
            @Override
            public void run() {
                scanScheduled = false;
                if (scanning || activeColors == null) return;
                Activity activity = activityRef.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                boolean isDark = isDarkTheme(activity);
                activeIsDark = isDark;
                if (!isDark && !shouldTintLightTheme()) return;
                scanning = true;
                lastScanMs = SystemClock.uptimeMillis();
                try {
                    if (isDark != currentIsDark) {
                        WidgetPaletteExtractor.PaletteColors p = resolveActivePalette();
                        if (p != null) applyImmediately(p);
                        return;
                    }
                    scanAndBindViews(activity, activeColors, false);
                } finally {
                    scanning = false;
                }
            }
        };

        final ViewTreeObserver.OnGlobalLayoutListener layoutListener = () -> {
            if (scanning || activeColors == null || scanScheduled) return;
            long elapsed = SystemClock.uptimeMillis() - lastScanMs;
            if (elapsed >= LAYOUT_SCAN_DEBOUNCE_MS) {
                scanRunnable.run();
            } else {
                scanScheduled = true;
                MAIN.postDelayed(scanRunnable, LAYOUT_SCAN_DEBOUNCE_MS - elapsed);
            }
        };

        ActivityThemeHolder(Activity activity) {
            this.activityRef = new WeakReference<>(activity);
            this.currentIsDark = isDarkTheme(activity);
        }

        void attachObserver() {
            if (observerAttached) return;
            Activity activity = activityRef.get();
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnGlobalLayoutListener(layoutListener);
                observerAttached = true;
            }
        }

        void cancelPendingScan() {
            MAIN.removeCallbacks(scanRunnable);
            scanScheduled = false;
        }

        void dispose() {
            cancelPendingScan();
            Activity activity = activityRef.get();
            if (activity != null && activity.getWindow() != null) {
                View decor = activity.getWindow().getDecorView();
                if (decor != null && observerAttached) {
                    ViewTreeObserver vto = decor.getViewTreeObserver();
                    if (vto != null && vto.isAlive()) {
                        vto.removeOnGlobalLayoutListener(layoutListener);
                    }
                }
            }
            observerAttached = false;
            targets.clear();
            windowBg = null;
        }

        boolean needsBase;
        void applyImmediately(WidgetPaletteExtractor.PaletteColors palette) {
            Activity activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            boolean isDark = isDarkTheme(activity);
            activeIsDark = isDark;
            if (!isDark && !shouldTintLightTheme()) return;

            if (isDark != currentIsDark) {
                targets.clear();
                currentIsDark = isDark;
            }

            ThemeColors colors = deriveThemeColors(palette, isDark);
            needsBase=true;
            activeColors = colors;
            snapComposeColors(colors);

            ensureWindowBackground(activity, colors, false);
            windowBg.snapTo(colors.top, colors.mid, colors.bottom);
            captureSystemBars(activity.getWindow(), colors, false);
            applySystemBarProgress(activity.getWindow(), 1f);

            scanAndBindViews(activity, colors, false);
            for (ManagedTarget t : targets.values()) {
                t.snapTo(colors);
            }
        }

        void animateTo(WidgetPaletteExtractor.PaletteColors palette) {
            Activity activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            boolean isDark = isDarkTheme(activity);
            activeIsDark = isDark;
            if (!isDark && !shouldTintLightTheme()) return;

            if (isDark != currentIsDark) {
                targets.clear();
                currentIsDark = isDark;
            }

            ThemeColors next = deriveThemeColors(palette, isDark);
            needsBase=true;
            transition(activity,next);
        }
        void transition(Activity activity, ThemeColors next) {
            boolean firstApply = (activeColors == null);
            activeColors = next;

            beginComposeTransition(next, firstApply);
            ensureWindowBackground(activity, next, firstApply);
            windowBg.beginTransition(next.top, next.mid, next.bottom);

            captureSystemBars(activity.getWindow(), next, firstApply);
            scanAndBindViews(activity, next, firstApply);

            Iterator<Map.Entry<View, ManagedTarget>> it = targets.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, ManagedTarget> entry = it.next();
                View v = entry.getKey();
                ManagedTarget t = entry.getValue();
                if (v == null || v.getBackground() != t.getOwnerBackground()) {
                    it.remove();
                    continue;
                }
                t.beginTransition(next);
            }

            for (DialogThemeHolder dh : DIALOG_HOLDERS.values()) {
                if (dh != null) dh.beginTransition(next);
            }

            startAnimator(this, getTransitionMs());
        }

        private void ensureWindowBackground(Activity activity, ThemeColors target, boolean bindFromExisting) {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (windowBg != null && decor != null && decor.getBackground() == windowBg) {
                return;
            }
            int seed = target.isDark ? primaryDarkBgArgb : primaryLightSurfaceArgb;
            if (bindFromExisting && decor != null && decor.getBackground() != null) {
                BgSlot slot = resolveBgSlot(decor.getBackground());
                if (slot != null && slot.inner instanceof ColorDrawable) {
                    seed = ((ColorDrawable) slot.inner).getColor();
                }
            }
            windowBg = bindFromExisting
                    ? new WindowSpaceGradientDrawable(decor, true, seed, seed, seed)
                    : new WindowSpaceGradientDrawable(decor, true, target.top, target.mid, target.bottom);
            if (decor != null && decor.getWidth() > 0 && decor.getHeight() > 0) {
                windowBg.setBounds(0, 0, decor.getWidth(), decor.getHeight());
            }
            window.setBackgroundDrawable(windowBg);
        }

        @SuppressWarnings("deprecation")
        private void captureSystemBars(Window window, ThemeColors target, boolean bindFromExisting) {
            if (window == null) return;
            if (Build.VERSION.SDK_INT >= 29) {
                window.setNavigationBarContrastEnforced(false);
            }
            if (Build.VERSION.SDK_INT >= 35) return;

            int curStatus = window.getStatusBarColor();
            if (!ownsStatusBar && Color.alpha(curStatus) >= 240) {
                ownsStatusBar = true;
            }
            if (ownsStatusBar) {
                fromStatusColor = bindFromExisting
                        ? curStatus
                        : WidgetPaletteExtractor.lerpArgb(fromStatusColor, toStatusColor, barProgress);
                toStatusColor = target.composeSurface;
            }

            int curNav = window.getNavigationBarColor();
            if (!ownsNavBar && Color.alpha(curNav) >= 240) {
                ownsNavBar = true;
            }
            if (ownsNavBar) {
                fromNavColor = bindFromExisting
                        ? curNav
                        : WidgetPaletteExtractor.lerpArgb(fromNavColor, toNavColor, barProgress);
                toNavColor = target.bottomBar;
            }
            barProgress = bindFromExisting ? 0f : 1f;
        }

        @SuppressWarnings("deprecation")
        private void applySystemBarProgress(Window window, float fraction) {
            if (window == null || Build.VERSION.SDK_INT >= 35) return;
            barProgress = Math.max(0f, Math.min(1f, fraction));
            if (ownsStatusBar) {
                window.setStatusBarColor(WidgetPaletteExtractor.lerpArgb(fromStatusColor, toStatusColor, barProgress));
            }
            if (ownsNavBar) {
                window.setNavigationBarColor(WidgetPaletteExtractor.lerpArgb(fromNavColor, toNavColor, barProgress));
            }
        }

        void applyProgress(float fraction) {
            Activity activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            float clamped = Math.max(0f, Math.min(1f, fraction));
            if (windowBg != null) {
                windowBg.setProgress(clamped);
            }
            applySystemBarProgress(activity.getWindow(), clamped);
            for (Map.Entry<View, ManagedTarget> entry : targets.entrySet()) {
                View v = entry.getKey();
                ManagedTarget t = entry.getValue();
                if (v != null && v.getBackground() == t.getOwnerBackground()) {
                    t.applyProgress(clamped);
                }
            }
            for (DialogThemeHolder dh : DIALOG_HOLDERS.values()) {
                if (dh != null) dh.applyProgress(clamped);
            }
            writeComposeColors(clamped, clamped >= 1f || clamped <= 0f);
        }

        private void scanAndBindViews(Activity activity, ThemeColors target, boolean bindAtInitialColors) {
            View content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            if (dm == null || dm.widthPixels <= 0 || dm.heightPixels <= 0) return;
            scanViewTree(content, dm.widthPixels, dm.heightPixels, dm.density, target, bindAtInitialColors, false, targets, tmpLoc);
            int sz = targets.size();
            if (sz != lastLoggedTargets) {
                lastLoggedTargets = sz;
                Log.i(TAG, "scan: " + activity.getClass().getSimpleName() + " targets=" + sz);
            }
        }
    }

    private static volatile boolean playing;
    private static WeakReference<android.media.session.MediaSession> playingSession=new WeakReference<>(null);
    private static boolean blocked() {
        return MiniDismiss.closed() || (shouldWaitForPlayback() && !playing);
    }
    static void observePlayback(android.media.session.MediaSession session) {
        if(session==null) return;
        MAIN.post(()->{
            try {
                android.media.session.PlaybackState state=session.getController().getPlaybackState();
                int code=state==null?0:state.getState();
                boolean active=code==android.media.session.PlaybackState.STATE_PLAYING;
                if (!active && playingSession.get()!=session) return;
                if (active) playingSession=new WeakReference<>(session);
                if (playing==active) return;
                playing=active;
                if (shouldWaitForPlayback()) syncPlayback();
            } catch (RuntimeException ignored) {}
        });
    }
    static void syncPlayback() {
        if (blocked()) fadeToBase(); else resumeCover();
    }
    static void resumeCover() {
        if (!enabledCached) return;
        WidgetPaletteExtractor.PaletteColors next=resolveActivePalette();
        if(next!=null) dispatchPaletteOnMain(next);
    }
    static void fadeToBase() {
        latestPalette=null;
        if (!enabledCached) return;
        int bg=activeIsDark?PatchMenu.fixedSurface(0xff171717):0xfff2f2f7;
        ThemeColors base=new ThemeColors(activeIsDark,false,bg,bg,bg,bg,bg,bg,bg,bg,toComposeAccent,0f);
        Activity host=resumedActivityRef==null?null:resumedActivityRef.get();
        ActivityThemeHolder holder=host==null?null:HOLDERS.get(host);
        if (holder==null) {
            // A transient pause can clear resumedActivityRef before the stop callback.
            for (Activity candidate : HOLDERS.keySet()) {
                if (candidate!=null && !candidate.isDestroyed() && !candidate.isFinishing()
                        && candidate.getWindow().getDecorView().isShown() && HOLDERS.get(candidate).needsBase) {
                    holder=HOLDERS.get(candidate);
                    host=candidate;
                    break;
                }
            }
        }
        if (holder!=null && returningHolder.get()==holder && activeAnimator!=null && activeAnimator.isRunning()) return;
        if (holder==null || !holder.needsBase) {
            if (activeAnimator!=null) activeAnimator.cancel();
            hasActiveTheme=false;
            updateSurface(0);
            return;
        }
        final ActivityThemeHolder returning=holder;
        holder.transition(host,base);
        returningHolder=new WeakReference<>(returning);
        activeAnimator.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator a){
                if(!blocked() || activeAnimator!=a || returningHolder.get()!=returning) return;
                returningHolder.clear();
                returning.needsBase=false;
                hasActiveTheme=false;
                updateSurface(0);
            }
        });
    }

    private static void startAnimator(final ActivityThemeHolder holder, int durationMs) {
        returningHolder.clear();
        if (activeAnimator != null) {
            activeAnimator.cancel();
            activeAnimator = null;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(Math.max(100, durationMs));
        animator.setInterpolator(EASE_OUT_CUBIC);
        animator.addUpdateListener(anim -> {
            Object val = anim.getAnimatedValue();
            float f = val instanceof Float ? (Float) val : 1f;
            holder.applyProgress(f);
        });
        activeAnimator = animator;
        animator.start();
    }
}