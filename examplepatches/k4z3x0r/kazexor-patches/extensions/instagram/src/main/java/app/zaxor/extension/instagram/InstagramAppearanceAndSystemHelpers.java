package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.Notification;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Appearance, AMOLED Pure Black, Liquid Glass Tab Bar, High Refresh Rate, Night Dimmer,
 * Navigation Tab Filtering, Reels Pager Controls, Conscious Scroll Gate, Offline Usage Insights,
 * and Clean Notification Grouping for Instagram X0R.
 *
 * Hardened guarantees:
 * - Zero RenderEffect blur over Conscious Gate warning text (crisp readability).
 * - Persisted daily usage (yyyyMMdd) + 15-minute Conscious Gate snooze.
 * - Reversible SCREEN_REFRESH_RATE (resets preferredDisplayModeId = 0) and LIQUID_GLASS_TAB_BAR.
 * - Static void notification helpers (zero register type widening or check-cast VerifyErrors).
 * - Static void setKeepScreenOn(View, boolean) bridge (zero ConstZero register clobbering).
 */
public final class InstagramAppearanceAndSystemHelpers {
    private static final int NIGHT_DIMMER_TAG = 0x5A584E44;   // "ZXND"
    private static final int CONSCIOUS_GATE_TAG = 0x5A584347; // "ZXCG"
    private static final int TAB_BAR_ORIG_BG_TAG = 0x5A585442; // "ZXTB"
    private static final int TAB_BAR_ORIG_EL_TAG = 0x5A585445; // "ZXTE"
    private static final int TAB_BAR_ORIG_MARGINS_TAG = 0x5A58544D; // "ZXTM"
    private static final int TAB_SHADOW_ORIG_VIS_TAG = 0x5A585453; // "ZXTS"
    private static final int HEADER_ORIG_TXT_TAG = 0x5A584844; // "ZXHD"
    private static final int LOGO_WATCHED_TAG = 0x5A584C47; // "ZXLG"
    private static final int AMOLED_ORIG_BARS_TAG = 0x5A58414D; // "ZXAM"
    private static final long CONSCIOUS_SNOOZE_MS = 15L * 60_000L;
    private static final long TAP_TO_PLAY_WINDOW_MS = 1500L;
    private static final long TAP_MAX_DURATION_MS = 350L;
    private static final float TAP_MAX_DRAG_PX_SQ = 24f * 24f;
    private static final long DOUBLE_BACK_EXIT_WINDOW_MS = 2000L;
    private static final int HEADER_MAX_LENGTH = 30;
    private static final int FOLLOWED_BY_HASH = "followed_by".hashCode();
    private static final int FOLLOWING_HASH = "following".hashCode();

    private static volatile long foregroundSessionStartElapsedMs = 0L;
    private static volatile long consciousSnoozedUntilElapsedMs = 0L;
    private static volatile long lastUserTapElapsedMs = 0L;
    private static volatile float touchDownX = 0f;
    private static volatile float touchDownY = 0f;
    private static volatile long touchDownElapsedMs = 0L;
    private static volatile boolean touchDragged = true;
    private static volatile boolean touchFingerDown = false;
    private static volatile boolean touchObserved = false;
    private static volatile long lastBackPressElapsedMs = 0L;
    private static volatile int profileFullNameId = -1;
    private static volatile float cachedTapDragSlopSq = -1f;

    // Story zoom playback state (HushGram GPL-3.0 parity)
    private static final long STORY_ZOOM_PINCH_RESUME_TTL_MS = 250L;
    private static volatile boolean storyZoomHeld = false;
    private static volatile long storyZoomTappedAtMs = -1L;
    private static volatile long storyZoomPinchResumeUntilMs = 0L;
    private static volatile boolean storyZoomPinched = false;

    // Liquid Glass Settings-screen hide state (jellyfinsta 3.13.4 parity)
    private static final WeakHashMap<Object, SettingsScreenEntry> ACTIVE_SETTINGS_SCREENS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, WeakReference<Object>> ACTIVE_TAB_HOSTS = new WeakHashMap<>();
    private static final java.util.Map<Activity, Boolean> SETTINGS_HIDDEN_BY_DOCK =
            Collections.synchronizedMap(new WeakHashMap<Activity, Boolean>());

    private static final class SettingsScreenEntry {
        final WeakReference<Activity> activityRef;
        final WeakReference<Object> tabHostRef;

        SettingsScreenEntry(Activity activity, Object tabHost) {
            this.activityRef = new WeakReference<>(activity);
            this.tabHostRef = new WeakReference<>(tabHost);
        }
    }

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<ImageView, HeaderKeeper> HEADER_KEEPERS =
            Collections.synchronizedMap(new WeakHashMap<ImageView, HeaderKeeper>());

    // Tracks viewers that were automatically unmuted so onPause restores mute cleanly
    private static final Set<Object> AUTO_UNMUTED_VIEWERS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<Object, Boolean>()));

    // Exact Instagram accent blues (RGB without alpha) replaced when Accent Color Studio is active
    private static final int[] IG_ACCENT_BLUE_RGBS = new int[]{
            0x0095F6, 0x4A5DF9, 0x3897F0, 0x85A1FF, 0x00376B, 0x5851DB, 0x1877F2, 0x0064E0, 0x3797EF
    };

    private InstagramAppearanceAndSystemHelpers() {
    }

    private static long nowElapsed() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    // ── 1. True AMOLED Pure Black (Compose + Reversible Activity Window) ───────

    public static long composeBlack(long original) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK)) {
            return original;
        }
        return 0xFF00000000000000L;
    }

    public static void applyAmoledThemeStyle(Activity activity) {
        if (activity == null || !InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK)) {
            return;
        }
        try {
            int styleId = activity.getResources().getIdentifier("X0rAmoledOverlay", "style", activity.getPackageName());
            if (styleId != 0) {
                activity.getTheme().applyStyle(styleId, true);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyAmoledOverlay(Context ctx) {
        if (!(ctx instanceof Activity)) {
            return;
        }
        Window win = ((Activity) ctx).getWindow();
        if (win == null) {
            return;
        }
        View decor = win.getDecorView();
        boolean active = InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK);
        if (active) {
            if (decor != null && decor.getTag(AMOLED_ORIG_BARS_TAG) == null) {
                decor.setTag(AMOLED_ORIG_BARS_TAG, new Object[]{
                        decor.getBackground(),
                        Integer.valueOf(win.getStatusBarColor()),
                        Integer.valueOf(win.getNavigationBarColor())
                });
            }
            win.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            win.setNavigationBarColor(Color.BLACK);
            win.setStatusBarColor(Color.BLACK);
        } else if (decor != null) {
            Object saved = decor.getTag(AMOLED_ORIG_BARS_TAG);
            if (saved instanceof Object[]) {
                Object[] arr = (Object[]) saved;
                if (arr.length == 3) {
                    win.setBackgroundDrawable(arr[0] instanceof Drawable ? (Drawable) arr[0] : null);
                    if (arr[1] instanceof Integer) {
                        win.setStatusBarColor((Integer) arr[1]);
                    }
                    if (arr[2] instanceof Integer) {
                        win.setNavigationBarColor((Integer) arr[2]);
                    }
                }
                decor.setTag(AMOLED_ORIG_BARS_TAG, null);
            }
        }
    }

    public static int filterAmoledColor(int color) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK)) {
            return color;
        }
        int rgb = color & 0x00FFFFFF;
        int alpha = color & 0xFF000000;
        if (rgb == 0x0C1014 || rgb == 0x121212 || rgb == 0x1C1E21 || rgb == 0x262626 || rgb == 0x212328) {
            return alpha; // pure black with original alpha
        }
        return color;
    }

    public static int tintAccentColor(int argb) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.ACCENT_COLOR_STUDIO)) {
            return argb;
        }
        int rgb = argb & 0x00FFFFFF;
        for (int target : IG_ACCENT_BLUE_RGBS) {
            if (rgb == target) {
                int customRgb = InstagramSettings.getAccentColorInt() & 0x00FFFFFF;
                return (argb & 0xFF000000) | customRgb;
            }
        }
        return argb;
    }

    // ── 2. Force SDR Display Mode (Full 5-API HDR Headroom & Brightness Clamp) ──

    private static volatile boolean hdrMethodsResolved;
    private static volatile Method mWinHdrHeadroom;
    private static volatile Method mSvHdrHeadroom;

    private static void ensureHdrMethods() {
        if (hdrMethodsResolved) return;
        synchronized (InstagramAppearanceAndSystemHelpers.class) {
            if (hdrMethodsResolved) return;
            try { mWinHdrHeadroom = Window.class.getMethod("setDesiredHdrHeadroom", float.class); } catch (Throwable ignored) {}
            try { mSvHdrHeadroom = android.view.SurfaceView.class.getMethod("setDesiredHdrHeadroom", float.class); } catch (Throwable ignored) {}
            hdrMethodsResolved = true;
        }
    }

    public static void setColorMode(Window window, int mode) {
        if (window == null) {
            return;
        }
        int safeMode = mode;
        if (InstagramSettings.isActive(InstagramPatchFeature.FORCE_SDR_DISPLAY)) {
            safeMode = 0; // ActivityInfo.COLOR_MODE_DEFAULT (SDR)
        }
        if (Build.VERSION.SDK_INT >= 26) {
            window.setColorMode(safeMode);
        }
    }

    public static void setWindowDesiredHdrHeadroom(Window window, float headroom) {
        if (window == null || Build.VERSION.SDK_INT < 34) return;
        float applied = InstagramSettings.isActive(InstagramPatchFeature.FORCE_SDR_DISPLAY) && (headroom == 0.0f || headroom > 1.0f)
                ? 1.0f : headroom;
        ensureHdrMethods();
        if (mWinHdrHeadroom != null) {
            try { mWinHdrHeadroom.invoke(window, applied); } catch (Throwable ignored) {}
        }
    }

    public static void setSurfaceDesiredHdrHeadroom(android.view.SurfaceView surfaceView, float headroom) {
        if (surfaceView == null || Build.VERSION.SDK_INT < 35) return;
        float applied = InstagramSettings.isActive(InstagramPatchFeature.FORCE_SDR_DISPLAY) && (headroom == 0.0f || headroom > 1.0f)
                ? 1.0f : headroom;
        ensureHdrMethods();
        if (mSvHdrHeadroom != null) {
            try { mSvHdrHeadroom.invoke(surfaceView, applied); } catch (Throwable ignored) {}
        }
    }

    // ── 3. Reversible High Refresh Rate Lock ───────────────────────────────────

    @SuppressWarnings("deprecation")
    public static void applyRefreshRate(Activity activity) {
        if (activity == null) {
            return;
        }
        Window win = activity.getWindow();
        if (win == null) {
            return;
        }
        try {
            WindowManager.LayoutParams lp = win.getAttributes();
            if (!InstagramSettings.isActive(InstagramPatchFeature.SCREEN_REFRESH_RATE)) {
                if (lp.preferredDisplayModeId != 0) {
                    lp.preferredDisplayModeId = 0;
                    win.setAttributes(lp);
                }
                return;
            }
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) {
                return;
            }
            Display.Mode best = null;
            Display.Mode current = display.getMode();
            int curW = current != null ? current.getPhysicalWidth() : 0;
            int curH = current != null ? current.getPhysicalHeight() : 0;
            for (Display.Mode m : display.getSupportedModes()) {
                if (curW > 0 && (m.getPhysicalWidth() != curW || m.getPhysicalHeight() != curH)) {
                    continue;
                }
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null && lp.preferredDisplayModeId != best.getModeId()) {
                lp.preferredDisplayModeId = best.getModeId();
                win.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 4. Reversible AMOLED Night Dimmer & Blue-Light Filter ──────────────────

    public static void applyNightDimmer(Activity activity) {
        if (activity == null) {
            return;
        }
        Window win = activity.getWindow();
        if (win == null) {
            return;
        }
        View decor = win.getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(NIGHT_DIMMER_TAG);
        boolean active = InstagramSettings.isActive(InstagramPatchFeature.AMOLED_NIGHT_DIMMER);
        int alpha = InstagramSettings.getNightDimmerAlpha();
        if (!active || alpha <= 0) {
            if (existing != null) {
                root.removeView(existing);
            }
            return;
        }
        int tint = Color.argb(alpha, 28, 12, 0);
        if (existing != null) {
            existing.setBackgroundColor(tint);
            return;
        }
        View overlay = new View(activity);
        overlay.setTag(NIGHT_DIMMER_TAG);
        overlay.setBackgroundColor(tint);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        root.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    // ── 5. Reversible Liquid Glass Bottom Tab Bar ──────────────────────────────

    public static boolean shouldForceTextureView(boolean original) {
        if (InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            return true;
        }
        return original;
    }

    public static void applyLiquidGlassToTabBar(Activity activity) {
        if (activity == null) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) {
            return;
        }
        String pkg = activity.getPackageName();
        int tabBarId = activity.getResources().getIdentifier("tab_bar", "id", pkg);
        if (tabBarId == 0) {
            return;
        }
        View tabBar = decor.findViewById(tabBarId);
        if (tabBar == null) {
            return;
        }
        int shadowId = activity.getResources().getIdentifier("tab_bar_shadow", "id", pkg);
        View shadow = shadowId != 0 ? decor.findViewById(shadowId) : null;

        if (!InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            if (Boolean.TRUE.equals(SETTINGS_HIDDEN_BY_DOCK.remove(activity))) {
                tabBar.setVisibility(View.VISIBLE);
            }
            if (tabBar.getTag(TAB_BAR_ORIG_EL_TAG) instanceof Float) {
                Object origBg = tabBar.getTag(TAB_BAR_ORIG_BG_TAG);
                tabBar.setBackground(origBg instanceof Drawable ? (Drawable) origBg : null);
                tabBar.setElevation((Float) tabBar.getTag(TAB_BAR_ORIG_EL_TAG));
                tabBar.setTag(TAB_BAR_ORIG_BG_TAG, null);
                tabBar.setTag(TAB_BAR_ORIG_EL_TAG, null);
            }
            Object addedMargins = tabBar.getTag(TAB_BAR_ORIG_MARGINS_TAG);
            if (addedMargins instanceof int[] && tabBar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                int[] delta = (int[]) addedMargins;
                if (delta.length == 2) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) tabBar.getLayoutParams();
                    mlp.setMargins(
                            Math.max(0, mlp.leftMargin - delta[0]),
                            mlp.topMargin,
                            Math.max(0, mlp.rightMargin - delta[0]),
                            Math.max(0, mlp.bottomMargin - delta[1])
                    );
                    tabBar.setLayoutParams(mlp);
                    tabBar.requestApplyInsets();
                }
                tabBar.setTag(TAB_BAR_ORIG_MARGINS_TAG, null);
            }
            if (shadow != null) {
                Object origVis = shadow.getTag(TAB_SHADOW_ORIG_VIS_TAG);
                if (origVis instanceof Integer) {
                    shadow.setVisibility((Integer) origVis);
                    shadow.setTag(TAB_SHADOW_ORIG_VIS_TAG, null);
                }
            }
            return;
        }
        if (isSettingsScreenHidingTabBar(activity)) {
            SETTINGS_HIDDEN_BY_DOCK.put(activity, Boolean.TRUE);
            if (tabBar.getVisibility() != View.GONE) {
                tabBar.setVisibility(View.GONE);
            }
            if (shadow != null) {
                shadow.setVisibility(View.GONE);
            }
            return;
        }
        if (Boolean.TRUE.equals(SETTINGS_HIDDEN_BY_DOCK.remove(activity)) && tabBar.getVisibility() != View.VISIBLE) {
            tabBar.setVisibility(View.VISIBLE);
        }
        if (!(tabBar.getTag(TAB_BAR_ORIG_EL_TAG) instanceof Float)) {
            tabBar.setTag(TAB_BAR_ORIG_BG_TAG, tabBar.getBackground());
            tabBar.setTag(TAB_BAR_ORIG_EL_TAG, tabBar.getElevation());
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        if (tabBar.getTag(TAB_BAR_ORIG_MARGINS_TAG) == null
                && tabBar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) tabBar.getLayoutParams();
            int side = Math.round(10f * dp);
            int bottom = Math.round(6f * dp);
            tabBar.setTag(TAB_BAR_ORIG_MARGINS_TAG, new int[]{side, bottom});
            mlp.setMargins(mlp.leftMargin + side, mlp.topMargin, mlp.rightMargin + side, mlp.bottomMargin + bottom);
            tabBar.setLayoutParams(mlp);
        }
        if (shadow != null) {
            if (shadow.getTag(TAB_SHADOW_ORIG_VIS_TAG) == null) {
                shadow.setTag(TAB_SHADOW_ORIG_VIS_TAG, Integer.valueOf(shadow.getVisibility()));
            }
            shadow.setVisibility(View.GONE);
        }
        int[] colors = resolveLiquidGlassColors(isDarkThemeForGlass(activity));
        GradientDrawable glass = new GradientDrawable();
        glass.setShape(GradientDrawable.RECTANGLE);
        glass.setCornerRadius(26f * dp);
        glass.setColor(colors[0]);
        glass.setStroke((int) Math.max(1f, dp), colors[1]);
        tabBar.setBackground(glass);
        tabBar.setElevation(10f * dp);
    }

    private static boolean isDarkThemeForGlass(Activity activity) {
        if (InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK)) {
            return true;
        }
        try {
            int uiMode = activity.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            return uiMode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Returns {fillColor, strokeColor} adapting Liquid Glass pill cleanly to Dark/AMOLED vs Light theme. */
    static int[] resolveLiquidGlassColors(boolean darkTheme) {
        return darkTheme
                ? new int[]{0xD60C1220, 0x3DFFFFFF}
                : new int[]{0xDCF5F7FC, 0x2E0F172A};
    }

    public static void onSettingsScreenOpened(Object fragmentObj) {
        if (fragmentObj == null || !InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            return;
        }
        Object parent = invokeNoArg(fragmentObj, "getParentFragment");
        Object actObj = invokeNoArg(fragmentObj, "getActivity");
        Activity activity = actObj instanceof Activity ? (Activity) actObj : InstagramRuntime.getCurrentResumedActivity();
        onSettingsScreenOpened(fragmentObj, parent, activity);
    }

    static void onSettingsScreenOpened(Object fragment, Object parentTabHost, Activity activity) {
        if (fragment == null || activity == null
                || !InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            return;
        }
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            if (parentTabHost != null) {
                ACTIVE_TAB_HOSTS.put(activity, new WeakReference<>(parentTabHost));
            }
            ACTIVE_SETTINGS_SCREENS.put(fragment, new SettingsScreenEntry(activity, parentTabHost));
        }
        syncSettingsTabBarVisibility(activity);
    }

    public static void onSettingsScreenDestroyed(Object fragment) {
        if (fragment == null) {
            return;
        }
        Activity activity;
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            SettingsScreenEntry removed = ACTIVE_SETTINGS_SCREENS.remove(fragment);
            if (removed == null) {
                return;
            }
            activity = removed.activityRef.get();
        }
        if (activity != null) {
            syncSettingsTabBarVisibility(activity);
        }
    }

    public static void onTabHostResumed(Object tabHostObj) {
        if (tabHostObj == null || !InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            return;
        }
        Object actObj = invokeNoArg(tabHostObj, "getActivity");
        Activity activity = actObj instanceof Activity ? (Activity) actObj : InstagramRuntime.getCurrentResumedActivity();
        onTabHostResumed(tabHostObj, activity);
    }

    static void onTabHostResumed(Object tabHost, Activity activity) {
        if (tabHost == null || activity == null
                || !InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            return;
        }
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            ACTIVE_TAB_HOSTS.put(activity, new WeakReference<>(tabHost));
        }
        syncSettingsTabBarVisibility(activity);
    }

    static boolean isSettingsScreenHidingTabBar(Activity activity) {
        if (activity == null || !InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            return false;
        }
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            if (ACTIVE_SETTINGS_SCREENS.isEmpty()) {
                return false;
            }
            WeakReference<Object> activeRef = ACTIVE_TAB_HOSTS.get(activity);
            Object activeTabHost = activeRef != null ? activeRef.get() : null;
            for (SettingsScreenEntry entry : ACTIVE_SETTINGS_SCREENS.values()) {
                if (entry == null || entry.activityRef.get() != activity) {
                    continue;
                }
                Object entryTabHost = entry.tabHostRef.get();
                if (entryTabHost == null || activeTabHost == null || entryTabHost == activeTabHost) {
                    return true;
                }
            }
        }
        return false;
    }

    static void clearSettingsTrackingForTests() {
        synchronized (ACTIVE_SETTINGS_SCREENS) {
            ACTIVE_SETTINGS_SCREENS.clear();
            ACTIVE_TAB_HOSTS.clear();
            SETTINGS_HIDDEN_BY_DOCK.clear();
        }
    }

    private static void syncSettingsTabBarVisibility(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            applyLiquidGlassToTabBar(activity);
        } catch (Throwable ignored) {
        }
    }

    private static Object invokeNoArg(Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── 6. Reversible Custom Home Header Wordmark + Home Logo Long-Press ───────

    private static Activity resolveActivityFromView(View view) {
        if (view != null) {
            Context ctx = view.getContext();
            int guard = 0;
            while (ctx instanceof ContextWrapper && guard++ < 16) {
                if (ctx instanceof Activity) {
                    return (Activity) ctx;
                }
                ctx = ((ContextWrapper) ctx).getBaseContext();
            }
        }
        return InstagramRuntime.getCurrentResumedActivity();
    }

    private static void openX0rHubFromLogo(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
            InstagramRuntime.enforceAppLockOverlay(activity, new Runnable() {
                @Override
                public void run() {
                    InstagramSettingsDialog.show(activity, null);
                }
            });
        } else {
            InstagramSettingsDialog.show(activity, null);
        }
    }

    /**
     * Stand-in for MainFeedActionBar's setOnLongClickListener on ActionBarTitleViewSwitcher:
     * opens Instagram X0R Hub on long-press and attaches the custom header TextMark keeper.
     */
    public static void setLogoLongClickListener(View view, final View.OnLongClickListener original) {
        if (view == null) {
            return;
        }
        dressHomeLogo(view);
        view.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Activity act = resolveActivityFromView(v);
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    openX0rHubFromLogo(act);
                    return true;
                }
                return original != null && original.onLongClick(v);
            }
        });
    }

    /**
     * Hooked right after MergedFeedsActionBar stores its IgSimpleImageView wordmark logo:
     * adds long-press to open Instagram X0R Hub and attaches the custom header TextMark keeper.
     */
    public static void watchLogo(View view) {
        if (view == null) {
            return;
        }
        dressHomeLogo(view);
        if (Boolean.TRUE.equals(view.getTag(LOGO_WATCHED_TAG))) {
            return;
        }
        view.setTag(LOGO_WATCHED_TAG, Boolean.TRUE);
        view.setLongClickable(true);
        view.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Activity act = resolveActivityFromView(v);
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    openX0rHubFromLogo(act);
                    return true;
                }
                return false;
            }
        });
    }

    public static String cleanHomeHeaderText(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        boolean pendingSpace = false;
        int count = 0;
        for (int i = 0; i < raw.length() && count < HEADER_MAX_LENGTH; ) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            int type = Character.getType(cp);
            if (Character.isWhitespace(cp) || Character.isSpaceChar(cp)) {
                pendingSpace = out.length() > 0;
                continue;
            }
            if (type == Character.CONTROL || type == Character.FORMAT || type == Character.UNASSIGNED
                    || type == Character.PRIVATE_USE || type == Character.SURROGATE) {
                continue;
            }
            if (pendingSpace) {
                if (count + 1 >= HEADER_MAX_LENGTH) {
                    break;
                }
                out.append(' ');
                count++;
                pendingSpace = false;
            }
            out.appendCodePoint(cp);
            count++;
        }
        return out.toString();
    }

    public static void dressHomeLogo(final View view) {
        if (view == null) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    dressHomeLogo(view);
                }
            });
            return;
        }
        try {
            final ImageView logo = findLogoImageView(view);
            if (logo == null) {
                return;
            }
            HeaderKeeper keeper;
            synchronized (HEADER_KEEPERS) {
                keeper = HEADER_KEEPERS.get(logo);
                if (keeper != null) {
                    keeper.refresh(logo);
                    return;
                }
                keeper = new HeaderKeeper(logo);
                HEADER_KEEPERS.put(logo, keeper);
            }
            keeper.attach(logo);
            keeper.refresh(logo);
        } catch (Throwable ignored) {
        }
    }

    private static ImageView findLogoImageView(View view) {
        if (view instanceof ImageView) {
            return (ImageView) view;
        }
        Context ctx = view.getContext();
        if (ctx == null) {
            return null;
        }
        String pkg = ctx.getPackageName();
        int id = ctx.getResources().getIdentifier("title_logo", "id", pkg);
        if (id != 0) {
            View found = view.findViewById(id);
            if (found instanceof ImageView) {
                return (ImageView) found;
            }
        }
        int wmId = ctx.getResources().getIdentifier("wordmark_logo", "id", pkg);
        if (wmId != 0) {
            View found = view.findViewById(wmId);
            if (found instanceof ImageView) {
                return (ImageView) found;
            }
        }
        return null;
    }

    private static int resolveThemePrimaryTextColor(Context context) {
        try {
            TypedValue value = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, value, true)) {
                if (value.resourceId != 0) {
                    ColorStateList colors = context.getColorStateList(value.resourceId);
                    if (colors != null) {
                        return colors.getDefaultColor() | 0xFF000000;
                    }
                }
                if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                    return value.data | 0xFF000000;
                }
            }
        } catch (Throwable ignored) {
        }
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES ? Color.WHITE : Color.BLACK;
    }

    private static final class HeaderKeeper implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final WeakReference<ImageView> imageRef;
        private WeakReference<ViewTreeObserver> observerRef;
        private Drawable originalDrawable;
        private ImageView.ScaleType originalScaleType;
        private Drawable currentMark;
        private String seenText;
        private boolean seenActive;
        private boolean skippedLastFrame;

        HeaderKeeper(ImageView image) {
            this.imageRef = new WeakReference<>(image);
        }

        void attach(ImageView image) {
            image.addOnAttachStateChangeListener(this);
            ViewTreeObserver vto = image.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnPreDrawListener(this);
                observerRef = new WeakReference<>(vto);
            }
        }

        private void detachListener() {
            ViewTreeObserver vto = observerRef != null ? observerRef.get() : null;
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(this);
            }
            ImageView img = imageRef.get();
            if (img != null) {
                ViewTreeObserver cur = img.getViewTreeObserver();
                if (cur != null && cur.isAlive()) {
                    cur.removeOnPreDrawListener(this);
                }
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            if (v instanceof ImageView) {
                ViewTreeObserver vto = v.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(this);
                    vto.addOnPreDrawListener(this);
                    observerRef = new WeakReference<>(vto);
                }
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            detachListener();
            originalDrawable = null;
            currentMark = null;
        }

        @Override
        public boolean onPreDraw() {
            ImageView image = imageRef.get();
            if (image == null || !image.isAttachedToWindow()) {
                detachListener();
                return true;
            }
            try {
                boolean changed = refresh(image);
                // Circuit breaker: never cancel two consecutive frames (prevents UI freeze/ANR)
                if (changed && !skippedLastFrame) {
                    skippedLastFrame = true;
                    return false;
                }
                skippedLastFrame = false;
                return true;
            } catch (Throwable ignored) {
                skippedLastFrame = false;
                return true;
            }
        }

        boolean refresh(ImageView image) {
            boolean active = InstagramSettings.isActive(InstagramPatchFeature.CUSTOM_HOME_HEADER);
            String desired = active ? cleanHomeHeaderText(InstagramSettings.getCustomHomeHeader()) : "";
            Drawable cur = image.getDrawable();
            boolean same = active == seenActive && desired.equals(seenText);
            if (same && cur == currentMark) {
                return false;
            }
            if (same && currentMark == null) {
                return false;
            }
            int prevHeight = currentMark == null ? -1 : currentMark.getIntrinsicHeight();
            if (cur != currentMark) {
                originalDrawable = cur;
                originalScaleType = image.getScaleType();
            }
            seenActive = active;
            seenText = desired;
            if (!active || desired.isEmpty()) {
                if (currentMark == null) {
                    return false;
                }
                currentMark = null;
                image.setImageDrawable(originalDrawable);
                if (originalScaleType != null) {
                    image.setScaleType(originalScaleType);
                }
                return true;
            }
            int h = originalDrawable != null ? originalDrawable.getIntrinsicHeight() : -1;
            if (h <= 0) {
                h = prevHeight;
            }
            if (h <= 0) {
                h = image.getMeasuredHeight() - image.getPaddingTop() - image.getPaddingBottom();
            }
            if (h <= 0) {
                h = Math.round(24f * image.getResources().getDisplayMetrics().density);
            }
            int maxW = Math.round(image.getResources().getDisplayMetrics().widthPixels * 0.55f);
            TextMark next = new TextMark(desired, h, maxW, resolveThemePrimaryTextColor(image.getContext()));
            currentMark = next;
            image.setImageDrawable(next);
            image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            return true;
        }
    }

    private static final class TextMark extends Drawable {
        private final String text;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final Rect ink = new Rect();
        private final int height;
        private final int width;
        private final float inkTop;
        private final float inkBottom;
        private final int themeColor;
        private ColorStateList tint;
        private int color;
        private int alpha = 255;

        TextMark(String text, int height, int maxWidth, int themeColor) {
            this.text = text;
            this.height = height;
            this.themeColor = themeColor;
            this.color = themeColor;
            paint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            paint.setColor(themeColor);
            paint.setTextSize(100f);
            Rect reach = computeReach();
            float size = reach.height() > 0 ? 100f * height / reach.height() : height;
            paint.setTextSize(size);
            paint.getTextBounds(text, 0, text.length(), ink);
            if (maxWidth > 0 && ink.width() > maxWidth) {
                paint.setTextSize(size * maxWidth / ink.width());
                paint.getTextBounds(text, 0, text.length(), ink);
            }
            Rect fitted = computeReach();
            inkTop = fitted.top;
            inkBottom = fitted.bottom;
            width = Math.max(1, ink.width());
        }

        private Rect computeReach() {
            Rect union = new Rect();
            paint.getTextBounds(text, 0, text.length(), union);
            Rect cap = new Rect();
            paint.getTextBounds("H", 0, 1, cap);
            union.union(cap);
            return union;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float x = bounds.left + (bounds.width() - width) / 2f - ink.left;
            float y = bounds.exactCenterY() - (inkTop + inkBottom) / 2f;
            canvas.drawText(text, x, y, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return width;
        }

        @Override
        public int getIntrinsicHeight() {
            return height;
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            applyPaint();
        }

        @Override
        public int getAlpha() {
            return alpha;
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public ColorFilter getColorFilter() {
            return paint.getColorFilter();
        }

        @Override
        public void setTintList(ColorStateList tint) {
            this.tint = tint;
            applyTint(getState());
        }

        @Override
        public boolean isStateful() {
            return tint != null && tint.isStateful();
        }

        @Override
        protected boolean onStateChange(int[] state) {
            return applyTint(state);
        }

        private boolean applyTint(int[] state) {
            int tinted = tint == null ? themeColor : tint.getColorForState(state, tint.getDefaultColor());
            if (tinted == color) {
                return false;
            }
            color = tinted;
            applyPaint();
            return true;
        }

        private void applyPaint() {
            paint.setColor(color);
            paint.setAlpha(Color.alpha(color) * alpha / 255);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    public static void maybeReplaceHomeHeader(Activity activity) {
        if (activity == null) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) {
            return;
        }
        String pkg = activity.getPackageName();
        int logoId = activity.getResources().getIdentifier("title_logo", "id", pkg);
        if (logoId != 0) {
            View logo = decor.findViewById(logoId);
            if (logo != null) {
                dressHomeLogo(logo);
            }
        }
        int wordmarkId = activity.getResources().getIdentifier("wordmark_logo", "id", pkg);
        if (wordmarkId != 0) {
            View wm = decor.findViewById(wordmarkId);
            if (wm != null) {
                dressHomeLogo(wm);
            }
        }
        int titleId = activity.getResources().getIdentifier("action_bar_title", "id", pkg);
        if (titleId == 0) {
            return;
        }
        View v = decor.findViewById(titleId);
        if (!(v instanceof TextView)) {
            return;
        }
        TextView tv = (TextView) v;
        if (!InstagramSettings.isActive(InstagramPatchFeature.CUSTOM_HOME_HEADER)) {
            Object orig = tv.getTag(HEADER_ORIG_TXT_TAG);
            if (orig instanceof CharSequence) {
                tv.setText((CharSequence) orig);
                tv.setTag(HEADER_ORIG_TXT_TAG, null);
            }
            return;
        }
        String custom = cleanHomeHeaderText(InstagramSettings.getCustomHomeHeader());
        if (!custom.isEmpty()) {
            if (tv.getTag(HEADER_ORIG_TXT_TAG) == null) {
                tv.setTag(HEADER_ORIG_TXT_TAG, tv.getText());
            }
            tv.setText(custom);
        }
    }

    // ── 7. Bottom Navigation Tabs & Startup Tab ────────────────────────────────

    private static volatile List<?> lastFilteredTabs = null;

    @SuppressWarnings("unchecked")
    public static List filterTabs(List original) {
        if (original == null || InstagramSettings.isMasterPaused()) {
            return original;
        }
        boolean chatOnly = InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE);
        boolean hideReels = InstagramSettings.isActive(InstagramPatchFeature.DISABLE_REELS_COMPLETELY);
        boolean customTabs = InstagramSettings.isActive(InstagramPatchFeature.CUSTOMIZE_NAV_TABS);
        if (!chatOnly && !hideReels && !customTabs) {
            return original;
        }
        Set<String> hidden = new HashSet<>();
        if (customTabs) {
            for (String token : InstagramSettings.getHiddenTabsCsv().split(",")) {
                String clean = token.trim().toLowerCase(Locale.US);
                if (!clean.isEmpty()) {
                    hidden.add(clean);
                }
            }
        }
        ArrayList<Object> out = new ArrayList<>();
        for (Object tab : original) {
            if (tab == null) {
                continue;
            }
            String name = tab.toString().toLowerCase(Locale.US);
            if (chatOnly && !name.contains("direct") && !name.contains("profile")) {
                continue;
            }
            if (hideReels && (name.contains("clips") || name.contains("reel"))) {
                continue;
            }
            if (customTabs && matchesAnyTabToken(name, hidden)) {
                continue;
            }
            out.add(tab);
        }
        List<?> result = out.isEmpty() ? original : out;
        lastFilteredTabs = result;
        return result;
    }

    private static boolean matchesAnyTabToken(String tabName, Set<String> hidden) {
        for (String h : hidden) {
            if (tabName.contains(h)) {
                return true;
            }
        }
        return false;
    }

    public static Object startTab(Object chosen) {
        if (InstagramSettings.isMasterPaused()) {
            return chosen;
        }
        String desired = null;
        if (InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE)) {
            desired = "direct";
        } else if (InstagramSettings.isActive(InstagramPatchFeature.CUSTOMIZE_NAV_TABS)) {
            String pref = InstagramSettings.getDefaultTab();
            if (pref != null && !pref.isEmpty() && !"feed".equals(pref)) {
                desired = pref;
            }
        }
        if (desired == null) {
            return chosen;
        }
        List<?> tabs = lastFilteredTabs;
        if (tabs != null) {
            for (Object tab : tabs) {
                if (tab != null && tab.toString().toLowerCase(Locale.US).contains(desired)) {
                    return tab;
                }
            }
        }
        return chosen;
    }

    // ── 8. Reels Pager, Story Swipe-Up & Safe Keep-Screen-On Bridge ────────────

    public static void onReelPager(Object viewPager2) {
        if (viewPager2 == null) {
            return;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.DISABLE_ENDLESS_REELS_SCROLL)
                || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_REELS_COMPLETELY)) {
            try {
                Method m = viewPager2.getClass().getMethod("setUserInputEnabled", boolean.class);
                m.invoke(viewPager2, false);
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean isEndlessScrollBlocked() {
        return InstagramSettings.isActive(InstagramPatchFeature.DISABLE_ENDLESS_REELS_SCROLL)
                || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_REELS_COMPLETELY);
    }

    public static boolean isStorySwipeUpBlocked() {
        return InstagramSettings.isActive(InstagramPatchFeature.DISABLE_STORY_SWIPE_UP);
    }

    /**
     * Static void replacement for View.setKeepScreenOn(boolean).
     * Master Pause / unapplied restores 100% stock behavior; explicit toggle OFF allows the screen to sleep;
     * explicit toggle ON preserves active playback wake requests without leaking wake on pause.
     */
    public static void setKeepScreenOnBridge(View view, boolean keepOn) {
        if (view == null) {
            return;
        }
        view.setKeepScreenOn(resolveKeepScreenOn(keepOn));
    }

    public static boolean resolveKeepScreenOn(boolean requestedKeepOn) {
        if (InstagramSettings.isMasterPaused()
                || !InstagramSettings.isApplied(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO)) {
            return requestedKeepOn;
        }
        if (!InstagramSettings.isFeatureEnabled(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO)) {
            return false;
        }
        return requestedKeepOn;
    }

    public static void onKeepScreenOnHelper(Window window, boolean keepAwake) {
        if (window == null || InstagramSettings.isMasterPaused()
                || !InstagramSettings.isApplied(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO)) {
            return;
        }
        if (!InstagramSettings.isFeatureEnabled(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO)) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else if (keepAwake) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    // ── 8b. Wave 2 & Wave 3 Playback, Gesture, Swipe, Profile & System Controls

    public static boolean shouldHoldStoryAdvance() {
        return InstagramSettings.isActive(InstagramPatchFeature.STOP_STORY_AUTO_ADVANCE);
    }

    private static long nowUptime() {
        try {
            long v = SystemClock.uptimeMillis();
            if (v > 0L) {
                return v;
            }
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    private static long getLongPressTimeoutMs() {
        try {
            int ms = ViewConfiguration.getLongPressTimeout();
            if (ms > 0) {
                return ms;
            }
        } catch (Throwable ignored) {
        }
        return 400L;
    }

    /** Injected at top of ReelViewerFragment pause(reason): tracks held vs plain tap pauses. */
    public static void onStoryViewerPaused(String reason) {
        try {
            storyZoomPinchResumeUntilMs = 0L;
            if ("tapped".equals(reason) || "long_pressed".equals(reason)) {
                storyZoomPinched = false;
            }
            if (!InstagramSettings.isActive(InstagramPatchFeature.KEEP_STORIES_PLAYING_ON_ZOOM)) {
                return;
            }
            if ("long_pressed".equals(reason)) {
                storyZoomHeld = true;
            } else if ("tapped".equals(reason)) {
                storyZoomTappedAtMs = nowUptime();
            }
        } catch (Throwable ignored) {
        }
    }

    /** Injected at top of ReelViewerFragment resume: clears hold state (pinch-resume deadline survives into filterStoryZoomDragging). */
    public static void onStoryViewerResumed() {
        storyZoomHeld = false;
        storyZoomTappedAtMs = -1L;
    }

    /** True skips pinch pause and plays on; false leaves already-held Stories paused. */
    public static boolean shouldKeepStoryPlayingOnZoom() {
        try {
            if (!InstagramSettings.isActive(InstagramPatchFeature.KEEP_STORIES_PLAYING_ON_ZOOM)) {
                storyZoomPinchResumeUntilMs = 0L;
                return false;
            }
            long tapped = storyZoomTappedAtMs;
            boolean heldStill = tapped >= 0L && (nowUptime() - tapped) >= getLongPressTimeoutMs();
            boolean keep = !storyZoomHeld && !heldStill;
            storyZoomPinchResumeUntilMs = keep ? nowUptime() + STORY_ZOOM_PINCH_RESUME_TTL_MS : 0L;
            if (keep) {
                storyZoomPinched = true;
            }
            return keep;
        } catch (Throwable ignored) {
            storyZoomPinchResumeUntilMs = 0L;
            return false;
        }
    }

    /** Injected immediately after the kept-pinch resume call returns. */
    public static void onStoryPinchResumed() {
        storyZoomPinchResumeUntilMs = 0L;
    }

    /** Answers 0 (not dragging) for a kept-pinch resume or after lifted pinch fingers. */
    public static int filterStoryZoomDragging(int dragging) {
        long resumeUntil = storyZoomPinchResumeUntilMs;
        if (resumeUntil > 0L) {
            storyZoomPinchResumeUntilMs = 0L;
        }
        if (dragging == 0) {
            return 0;
        }
        try {
            if (!InstagramSettings.isActive(InstagramPatchFeature.KEEP_STORIES_PLAYING_ON_ZOOM)) {
                storyZoomPinched = false;
                return dragging;
            }
        } catch (Throwable ignored) {
            return dragging;
        }
        if (resumeUntil > 0L && nowUptime() <= resumeUntil) {
            return 0;
        }
        if (storyZoomPinched && touchObserved && !touchFingerDown) {
            return 0;
        }
        return dragging;
    }

    static void resetStoryZoomForTests() {
        storyZoomHeld = false;
        storyZoomTappedAtMs = -1L;
        storyZoomPinchResumeUntilMs = 0L;
        storyZoomPinched = false;
    }

    static void setStoryZoomTappedAtForTests(long uptimeMs) {
        storyZoomTappedAtMs = uptimeMs;
    }

    public static boolean filterVideoLooping(boolean requestedLoop) {
        if (requestedLoop && InstagramSettings.isActive(InstagramPatchFeature.STOP_VIDEO_LOOPING)) {
            return false;
        }
        return requestedLoop;
    }

    public static boolean filterVideoAutoplay(boolean allowed) {
        if (allowed && InstagramSettings.isActive(InstagramPatchFeature.DISABLE_VIDEO_AUTOPLAY)) {
            return false;
        }
        return allowed;
    }

    public static void onTouchDispatch(MotionEvent event) {
        if (event == null) {
            return;
        }
        onTouchCoords(event.getActionMasked(), event.getRawX(), event.getRawY(), nowElapsed());
        InstagramWaveOFeedCommentsHelpers.onTouchEventResetAutoScroll();
        InstagramWaveOSystemInnovationsHelpers.onOledTouchActivity();
        Activity topAct = InstagramRuntime.getCurrentResumedActivity();
        InstagramWaveOSystemInnovationsHelpers.onReelsEdgeGestureTouch(topAct, event);
        InstagramWaveOSystemInnovationsHelpers.onReelsLongPressGuardTouch(topAct, event);
    }

    private static float getTapMaxDragPxSq() {
        float cached = cachedTapDragSlopSq;
        if (cached > 0f) {
            return cached;
        }
        float px = 24f;
        try {
            Context ctx = InstagramRuntime.getAppContext();
            if (ctx != null) {
                int slop = ViewConfiguration.get(ctx).getScaledTouchSlop();
                if (slop > 0) {
                    px = Math.max(24f, slop * 1.5f);
                }
            }
        } catch (Throwable ignored) {
        }
        float sq = px * px;
        cachedTapDragSlopSq = sq;
        return sq;
    }

    /**
     * Pure tap-vs-drag discriminator: only a short, stationary tap (<= scaled touch slop, <= 350ms duration)
     * arms the tap-to-play window on ACTION_UP. Scrolling and flinging NEVER arm autoplay!
     */
    static void onTouchCoords(int action, float x, float y, long elapsedMs) {
        float maxSq = getTapMaxDragPxSq();
        touchObserved = true;
        if (action == MotionEvent.ACTION_DOWN) {
            touchDownX = x;
            touchDownY = y;
            touchDownElapsedMs = elapsedMs;
            touchDragged = false;
            touchFingerDown = true;
        } else if (action == MotionEvent.ACTION_MOVE) {
            if (!touchDragged) {
                float dx = x - touchDownX;
                float dy = y - touchDownY;
                if ((dx * dx + dy * dy) > maxSq) {
                    touchDragged = true;
                }
            }
        } else if (action == MotionEvent.ACTION_POINTER_DOWN) {
            touchDragged = true;
            touchFingerDown = true;
        } else if (action == MotionEvent.ACTION_CANCEL) {
            touchDragged = true;
            touchFingerDown = false;
        } else if (action == MotionEvent.ACTION_UP) {
            float dx = x - touchDownX;
            float dy = y - touchDownY;
            long dur = elapsedMs - touchDownElapsedMs;
            if (!touchDragged && dur >= 0L && dur <= TAP_MAX_DURATION_MS
                    && (dx * dx + dy * dy) <= maxSq) {
                lastUserTapElapsedMs = elapsedMs;
            }
            touchDragged = true;
            touchFingerDown = false;
        }
    }

    static void resetTouchStateForTests() {
        lastUserTapElapsedMs = 0L;
        touchDownX = 0f;
        touchDownY = 0f;
        touchDownElapsedMs = 0L;
        touchDragged = true;
        touchFingerDown = false;
        touchObserved = false;
    }

    public static boolean shouldHoldAutoplayStart(String reason) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.DISABLE_VIDEO_AUTOPLAY)) {
            return false;
        }
        if (reason != null) {
            String low = reason.toLowerCase(Locale.US);
            if (low.contains("resume") || low.contains("seek") || low.contains("retry")
                    || low.contains("tapped") || low.contains("click") || low.contains("user")) {
                return false;
            }
        }
        return lastUserTapElapsedMs <= 0L || (nowElapsed() - lastUserTapElapsedMs) > TAP_TO_PLAY_WINDOW_MS;
    }

    // ── 8c. Stop Swipe to Create (SwipeNavigationContainer.setInternalPosition)

    public static int isSwipeToCreateBlocked() {
        return InstagramSettings.isActive(InstagramPatchFeature.STOP_SWIPE_TO_CREATE) ? 1 : 0;
    }

    public static int shouldHoldSwipeToCreate(float target, float current, String reason) {
        if (InstagramWaveTSupersetHelpers.shouldRestoreReelSwipeLeftProfile()
                && InstagramWaveOSystemInnovationsHelpers.isReelsScreenActive(InstagramRuntime.getCurrentResumedActivity())) {
            return 0;
        }
        if (!InstagramSettings.isActive(InstagramPatchFeature.STOP_SWIPE_TO_CREATE)) {
            return 0;
        }
        if (!"swipe".equals(reason)) {
            return 0;
        }
        // NaN fails both comparisons so corrupted positions fail open
        if (!(target < 0f) || !(current >= 0f)) {
            return 0;
        }
        return 1;
    }

    // ── 8d. Show If a Profile Follows You (Profile Header Pronouns Slot) ───────

    public static Object profileUser(Object header) {
        return null;
    }

    public static Boolean friendshipFollowedBy(Object user) {
        return null;
    }

    public static Boolean friendshipFollowing(Object user) {
        return null;
    }

    public static Boolean userFollowedBy(Object user) {
        return null;
    }

    public static String profileUserId(Object user) {
        return null;
    }

    public static String profileViewerId(Object header) {
        return null;
    }

    public static Object screenFriendship(Object header) {
        return null;
    }

    public static Boolean screenStatusFlag(Object status, int key) {
        return null;
    }

    public static View pronounsSlotView(Object slot) {
        return null;
    }

    public static boolean setPronounsSlotVisibility(Object slot, int visibility) {
        return false;
    }

    static String computeFriendshipLabel(Boolean followedBy, Boolean following) {
        if (followedBy == null) {
            return null;
        }
        if (!followedBy.booleanValue()) {
            return InstagramI18n.t("Không theo dõi bạn", "Doesn't follow you");
        }
        if (Boolean.TRUE.equals(following)) {
            return InstagramI18n.t("Theo dõi lẫn nhau", "Mutual");
        }
        return InstagramI18n.t("Theo dõi bạn", "Follows you");
    }

    private static String resolveProfileFriendshipLabel(Object header) {
        if (header == null || !InstagramSettings.isActive(InstagramPatchFeature.SHOW_FOLLOWS_YOU_BADGE)) {
            return null;
        }
        try {
            Object user = profileUser(header);
            if (user == null) {
                return null;
            }
            String uid = profileUserId(user);
            String viewer = profileViewerId(header);
            if (uid != null && uid.equals(viewer)) {
                return null;
            }
            Boolean followedBy = null;
            Boolean following = null;
            try {
                Object screen = screenFriendship(header);
                if (screen != null) {
                    followedBy = screenStatusFlag(screen, FOLLOWED_BY_HASH);
                    if (followedBy != null) {
                        following = screenStatusFlag(screen, FOLLOWING_HASH);
                    }
                }
            } catch (Throwable ignored) {
            }
            if (followedBy == null) {
                followedBy = friendshipFollowedBy(user);
            }
            if (followedBy == null) {
                followedBy = userFollowedBy(user);
            }
            if (followedBy == null) {
                int cached = InstagramWaveTSupersetHelpers.mergeFriendshipStatus(uid, 0);
                if (cached > 0) {
                    followedBy = cached >= 2;
                    following = cached == 3;
                } else {
                    return null;
                }
            } else {
                if (following == null) {
                    following = friendshipFollowing(user);
                }
                int encoded = !followedBy ? 1 : (Boolean.TRUE.equals(following) ? 3 : 2);
                InstagramWaveTSupersetHelpers.mergeFriendshipStatus(uid, encoded);
            }
            return computeFriendshipLabel(followedBy, following);
        } catch (Throwable t) {
            InstagramLogger.error("resolveProfileFriendshipLabel failed", t);
            return null;
        }
    }

    public static void besidePronouns(Object slot, Object header) {
        if (slot == null || header == null) {
            return;
        }
        try {
            String label = resolveProfileFriendshipLabel(header);
            if (label == null) {
                return;
            }
            View view = pronounsSlotView(slot);
            if (!(view instanceof TextView)) {
                return;
            }
            TextView tv = (TextView) view;
            CharSequence existing = tv.getText();
            if (existing != null && existing.length() > 0) {
                String cur = existing.toString();
                if (cur.contains(label)) {
                    return;
                }
                tv.setText(cur + " \u00B7 " + label);
            } else {
                tv.setText(label);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void inPlaceOfPronouns(Object slot, Object header) {
        if (slot == null || header == null) {
            return;
        }
        try {
            String label = resolveProfileFriendshipLabel(header);
            if (label == null) {
                return;
            }
            View view = pronounsSlotView(slot);
            if (!(view instanceof TextView)) {
                return;
            }
            TextView tv = (TextView) view;
            tv.setText(label);
            keepProfileNameLine(tv, label);
            setPronounsSlotVisibility(slot, View.VISIBLE);
        } catch (Throwable ignored) {
        }
    }

    private static void keepProfileNameLine(final TextView slotView, final String label) {
        try {
            Context ctx = slotView.getContext();
            if (ctx == null) {
                return;
            }
            if (profileFullNameId == -1) {
                profileFullNameId = ctx.getResources().getIdentifier(
                        "profile_header_full_name_above_vanity", "id", ctx.getPackageName());
            }
            if (profileFullNameId == 0) {
                return;
            }
            View at = slotView;
            View nameView = null;
            for (int depth = 0; depth < 8; depth++) {
                ViewParent p = at.getParent();
                if (!(p instanceof ViewGroup)) {
                    break;
                }
                ViewGroup g = (ViewGroup) p;
                View cand = g.findViewById(profileFullNameId);
                if (cand != null && cand != g) {
                    nameView = cand;
                    break;
                }
                at = g;
            }
            if (!(nameView instanceof TextView)) {
                return;
            }
            final TextView nameTv = (TextView) nameView;
            if (nameTv.getVisibility() != View.VISIBLE) {
                nameTv.setText("");
                nameTv.setVisibility(View.VISIBLE);
            }
            slotView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    try {
                        ViewTreeObserver vto = slotView.getViewTreeObserver();
                        if (vto.isAlive()) {
                            vto.removeOnPreDrawListener(this);
                        }
                        if (slotView.getVisibility() != View.VISIBLE || !label.contentEquals(slotView.getText())) {
                            return true;
                        }
                        if (nameTv.getVisibility() != View.VISIBLE) {
                            nameTv.setText("");
                            nameTv.setVisibility(View.VISIBLE);
                            return false;
                        }
                    } catch (Throwable ignored) {
                    }
                    return true;
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static boolean shouldBlockDoubleTapLike() {
        return InstagramSettings.isActive(InstagramPatchFeature.DISABLE_DOUBLE_TAP_LIKE);
    }

    public static Object filterDoubleTapAction(Object action) {
        if (action != null && InstagramSettings.isActive(InstagramPatchFeature.DISABLE_DOUBLE_TAP_LIKE)) {
            return null;
        }
        return action;
    }

    public static boolean shouldStartWithSound() {
        if (!InstagramSettings.isActive(InstagramPatchFeature.START_MEDIA_WITH_SOUND)) {
            return false;
        }
        try {
            Context ctx = InstagramRuntime.getAppContext();
            if (ctx == null) {
                return true;
            }
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) {
                return true;
            }
            return am.getRingerMode() == AudioManager.RINGER_MODE_NORMAL
                    && am.getStreamVolume(AudioManager.STREAM_MUSIC) > 0;
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean onMediaSoundOpened(Object viewer, boolean wasSoundOn) {
        if (!shouldStartWithSound()) {
            return wasSoundOn;
        }
        if (!wasSoundOn && viewer != null) {
            AUTO_UNMUTED_VIEWERS.add(viewer);
        }
        return true;
    }

    public static boolean onMediaSoundPaused(Object viewer, boolean isSoundOn) {
        if (viewer == null) {
            return false;
        }
        if (!isSoundOn) {
            // Respect user's manual mute so resuming does not forcibly unmute again
            AUTO_UNMUTED_VIEWERS.remove(viewer);
            return false;
        }
        return AUTO_UNMUTED_VIEWERS.contains(viewer);
    }

    public static boolean shouldRestoreSoundOnResume(Object viewer) {
        return viewer != null && AUTO_UNMUTED_VIEWERS.contains(viewer) && shouldStartWithSound();
    }

    // Patch-filled stub for ProfileActionBar button icon drawable resource ID
    public static int profileButtonIconId(Object button) {
        return 0;
    }

    @SuppressWarnings("unchecked")
    public static List filterProfileActionButtons(List buttons) {
        if (buttons == null || buttons.isEmpty()
                || !InstagramSettings.isActive(InstagramPatchFeature.HIDE_PROFILE_THREADS_BUTTON)) {
            return buttons;
        }
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) {
            return buttons;
        }
        try {
            ArrayList<Object> kept = new ArrayList<>(buttons.size());
            boolean removed = false;
            for (Object btn : buttons) {
                if (btn == null) {
                    continue;
                }
                int iconId = profileButtonIconId(btn);
                if (iconId != 0) {
                    try {
                        String entry = ctx.getResources().getResourceEntryName(iconId);
                        if (entry != null && entry.startsWith("instagram_app_threads")) {
                            removed = true;
                            continue;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                kept.add(btn);
            }
            return removed ? kept : buttons;
        } catch (Throwable ignored) {
            return buttons;
        }
    }

    public static boolean shouldHideThreadsButton() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_PROFILE_THREADS_BUTTON);
    }

    public static void setRequestedOrientationBridge(Activity activity, int orientation) {
        if (activity == null) {
            return;
        }
        int target = orientation;
        if (InstagramSettings.isActive(InstagramPatchFeature.ALLOW_LANDSCAPE_SPLIT_SCREEN)) {
            if (orientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    || orientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    || orientation == ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
                    || orientation == ActivityInfo.SCREEN_ORIENTATION_LOCKED) {
                target = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
            }
        }
        activity.setRequestedOrientation(target);
    }

    public static boolean performHapticBridge(View view, int feedbackConstant) {
        if (view == null) {
            return false;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HAPTICS)) {
            return false;
        }
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticBridgeFlags(View view, int feedbackConstant, int flags) {
        if (view == null) {
            return false;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HAPTICS)) {
            return false;
        }
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    @SuppressWarnings("deprecation")
    public static void vibrateMillisBridge(android.os.Vibrator vibrator, long millis) {
        if (vibrator == null || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HAPTICS)) {
            return;
        }
        vibrator.vibrate(millis);
    }

    public static void vibrateEffectBridge(android.os.Vibrator vibrator, android.os.VibrationEffect effect) {
        if (vibrator == null || effect == null || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HAPTICS)) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(effect);
        }
    }

    @SuppressWarnings("deprecation")
    public static void vibrateEffectAttrsBridge(
            android.os.Vibrator vibrator,
            android.os.VibrationEffect effect,
            android.media.AudioAttributes attrs
    ) {
        if (vibrator == null || effect == null || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HAPTICS)) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(effect, attrs);
        }
    }

    private static boolean hasActiveFragmentBackStack(Activity activity) {
        if (activity == null) {
            return false;
        }
        try {
            Method getFm = activity.getClass().getMethod("getSupportFragmentManager");
            Object fm = getFm.invoke(activity);
            if (fm != null) {
                Method getCount = fm.getClass().getMethod("getBackStackEntryCount");
                Object count = getCount.invoke(fm);
                if (count instanceof Integer && (Integer) count > 0) {
                    return true;
                }
                Method getFragments = fm.getClass().getMethod("getFragments");
                Object frags = getFragments.invoke(fm);
                if (frags instanceof List) {
                    for (Object f : (List<?>) frags) {
                        if (f == null) {
                            continue;
                        }
                        try {
                            Method isVis = f.getClass().getMethod("isVisible");
                            if (!Boolean.TRUE.equals(isVis.invoke(f))) {
                                continue;
                            }
                            Method getChildFm = f.getClass().getMethod("getChildFragmentManager");
                            Object cfm = getChildFm.invoke(f);
                            if (cfm != null) {
                                Object cCount = cfm.getClass().getMethod("getBackStackEntryCount").invoke(cfm);
                                if (cCount instanceof Integer && (Integer) cCount > 0) {
                                    return true;
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean shouldConsumeBackExit(Activity activity) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.DOUBLE_BACK_EXIT)) {
            return false;
        }
        if (InstagramRuntime.isAppLocked()) {
            return true;
        }
        // Let normal Fragment/AndroidX/Compose back-stack navigation pass straight through
        if (hasActiveNavigationOrSheet(activity)) {
            return false;
        }
        long now = nowElapsed();
        long prev = lastBackPressElapsedMs;
        if (prev > 0L && (now - prev) <= DOUBLE_BACK_EXIT_WINDOW_MS) {
            lastBackPressElapsedMs = 0L;
            return false;
        }
        lastBackPressElapsedMs = now;
        if (activity != null) {
            try {
                Toast.makeText(
                        activity,
                        InstagramI18n.t("Nhấn Quay lại lần nữa để thoát", "Press Back again to exit"),
                        Toast.LENGTH_SHORT
                ).show();
            } catch (Throwable ignored) {
            }
        }
        return true;
    }

    // ── 9. Clean Notification Grouping (Void Helpers — Zero Type Widening!) ────

    public static void applyNotificationBuilder(Notification.Builder builder) {
        if (builder == null || !InstagramSettings.isActive(InstagramPatchFeature.FORCE_NOTIFICATION_GROUPING)) {
            return;
        }
        try {
            String mode = InstagramSettings.getNotificationGroupMode();
            builder.setGroup("unified".equals(mode) ? "zaxor_instagram_unified" : "zaxor_instagram_account");
        } catch (Throwable ignored) {
        }
    }

    public static void applyCompatNotificationBuilder(Object compatBuilder) {
        if (compatBuilder == null || !InstagramSettings.isActive(InstagramPatchFeature.FORCE_NOTIFICATION_GROUPING)) {
            return;
        }
        try {
            Method setGroup = compatBuilder.getClass().getMethod("setGroup", String.class);
            String mode = InstagramSettings.getNotificationGroupMode();
            setGroup.invoke(compatBuilder, "unified".equals(mode) ? "zaxor_instagram_unified" : "zaxor_instagram_account");
        } catch (Throwable ignored) {
        }
    }

    public static void beforeNotify(Notification notification) {
        // Notification grouping is applied at builder stage; keep hook side-effect free and type-safe.
    }

    // ── 10. Offline Usage Insights & Crisp Non-Blurred Conscious Scroll Gate ───

    private static final Handler CONSCIOUS_TICK_HANDLER = new Handler(Looper.getMainLooper());
    private static final long CONSCIOUS_TICK_INTERVAL_MS = 15_000L;
    private static volatile WeakReference<Activity> consciousForegroundHost = new WeakReference<>(null);
    private static volatile boolean consciousTickScheduled = false;
    private static final Map<Activity, Object> DOUBLE_BACK_CALLBACKS =
            Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private static final Runnable CONSCIOUS_TICK = new Runnable() {
        @Override
        public void run() {
            consciousTickScheduled = false;
            Activity host = consciousForegroundHost.get();
            if (host == null || host.isFinishing() || host.isDestroyed()
                    || !InstagramSettings.isActive(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE)) {
                return;
            }
            checkConsciousGateOverlay(host);
            scheduleConsciousTick();
        }
    };

    private static void scheduleConsciousTick() {
        if (consciousTickScheduled) return;
        consciousTickScheduled = true;
        CONSCIOUS_TICK_HANDLER.postDelayed(CONSCIOUS_TICK, CONSCIOUS_TICK_INTERVAL_MS);
    }

    private static void cancelConsciousTick() {
        if (!consciousTickScheduled) return;
        consciousTickScheduled = false;
        CONSCIOUS_TICK_HANDLER.removeCallbacks(CONSCIOUS_TICK);
    }

    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Method> BACK_DISPATCHER_GETTER_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static boolean hasEnabledOnBackPressedCallback(Activity activity) {
        if (activity == null) return false;
        try {
            Class<?> cls = activity.getClass();
            Method getter = BACK_DISPATCHER_GETTER_CACHE.get(cls);
            if (getter == null && !BACK_DISPATCHER_GETTER_CACHE.containsKey(cls)) {
                try { getter = cls.getMethod("getOnBackPressedDispatcher"); } catch (NoSuchMethodException ignored) { getter = null; }
                if (getter != null) BACK_DISPATCHER_GETTER_CACHE.put(cls, getter);
            }
            if (getter != null) {
                Object dispatcher = getter.invoke(activity);
                if (dispatcher != null) {
                    Object has = dispatcher.getClass().getMethod("hasEnabledCallbacks").invoke(dispatcher);
                    if (Boolean.TRUE.equals(has)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean hasActiveNavigationOrSheet(Activity activity) {
        if (activity == null) return false;
        try {
            if (!activity.isTaskRoot()) return true;
        } catch (Throwable ignored) {}
        return hasActiveFragmentBackStack(activity) || hasEnabledOnBackPressedCallback(activity);
    }

    public static void syncPredictiveDoubleBack(final Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        String clsName = activity.getClass().getName();
        if (!clsName.endsWith("InstagramMainActivity")) return;
        boolean want = InstagramSettings.isActive(InstagramPatchFeature.DOUBLE_BACK_EXIT);
        synchronized (DOUBLE_BACK_CALLBACKS) {
            Object existing = DOUBLE_BACK_CALLBACKS.get(activity);
            if (want && existing == null) {
                try {
                    final WeakReference<Activity> actRef = new WeakReference<>(activity);
                    android.window.OnBackInvokedCallback cb = () -> {
                        Activity act = actRef.get();
                        if (act == null || act.isFinishing() || act.isDestroyed()) return;
                        if (InstagramRuntime.isAppLocked()) {
                            try { act.moveTaskToBack(true); } catch (Throwable ignored) {}
                            return;
                        }
                        if (hasActiveNavigationOrSheet(act)) {
                            unregisterPredictiveDoubleBack(act);
                            try { act.onBackPressed(); } catch (Throwable ignored) {} finally {
                                if (!act.isFinishing() && !act.isDestroyed()) {
                                    syncPredictiveDoubleBack(act);
                                }
                            }
                            return;
                        }
                        if (!shouldConsumeBackExit(act)) {
                            unregisterPredictiveDoubleBack(act);
                            try { act.finish(); } catch (Throwable ignored) {}
                        }
                    };
                    activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                    DOUBLE_BACK_CALLBACKS.put(activity, cb);
                } catch (Throwable ignored) {}
            } else if (!want && existing instanceof android.window.OnBackInvokedCallback) {
                DOUBLE_BACK_CALLBACKS.remove(activity);
                try {
                    activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                            (android.window.OnBackInvokedCallback) existing);
                } catch (Throwable ignored) {}
            }
        }
    }

    public static void unregisterPredictiveDoubleBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        Object cb;
        synchronized (DOUBLE_BACK_CALLBACKS) {
            cb = DOUBLE_BACK_CALLBACKS.remove(activity);
        }
        if (cb instanceof android.window.OnBackInvokedCallback) {
            try {
                activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (android.window.OnBackInvokedCallback) cb);
            } catch (Throwable ignored) {}
        }
    }

    public static void onActivityForegroundResumed(Activity activity) {
        syncPredictiveDoubleBack(activity);
        boolean trackUsage = InstagramSettings.isActive(InstagramPatchFeature.OFFLINE_USAGE_INSIGHTS)
                || InstagramSettings.isActive(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE);
        if (trackUsage && foregroundSessionStartElapsedMs == 0L) {
            foregroundSessionStartElapsedMs = nowElapsed();
            InstagramSettings.addPersistedForegroundMs(0L, true);
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE) && activity != null) {
            consciousForegroundHost = new WeakReference<>(activity);
            checkConsciousGateOverlay(activity);
            scheduleConsciousTick();
        } else {
            cancelConsciousTick();
            checkConsciousGateOverlay(activity);
        }
    }

    public static void onActivityForegroundPaused() {
        cancelConsciousTick();
        consciousForegroundHost = new WeakReference<>(null);
        long start = foregroundSessionStartElapsedMs;
        if (start > 0L) {
            long delta = Math.max(0L, nowElapsed() - start);
            if (InstagramSettings.isActive(InstagramPatchFeature.OFFLINE_USAGE_INSIGHTS)
                    || InstagramSettings.isActive(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE)) {
                InstagramSettings.addPersistedForegroundMs(delta, false);
            }
            foregroundSessionStartElapsedMs = 0L;
        }
    }

    public static long getTodayForegroundMinutes() {
        long total = InstagramSettings.getPersistedTodayMs();
        if (foregroundSessionStartElapsedMs > 0L) {
            total += Math.max(0L, nowElapsed() - foregroundSessionStartElapsedMs);
        }
        return total / 60_000L;
    }

    public static String getOfflineUsageSummary() {
        long mins = getTodayForegroundMinutes();
        int sessions = InstagramSettings.getPersistedTodaySessions();
        long lockMin = InstagramSettings.getFocusLockRemainingMinutes();
        String base = InstagramI18n.t(
                "Hôm nay: " + mins + " phút (" + sessions + " phiên) • Hạn mức tỉnh táo: "
                        + InstagramSettings.getConsciousLimitMinutes() + " phút\n"
                        + "Đã chặn phiên này: " + InstagramSettings.getAdsBlockedCount() + " quảng cáo • "
                        + InstagramSettings.getTrackersBlockedCount() + " theo dõi • "
                        + InstagramSettings.getGhostBlockedCount() + " ẩn danh • "
                        + InstagramSettings.getLinksCleanedCount() + " liên kết sạch • "
                        + InstagramSettings.getMediaSavedCount() + " tệp đã lưu",
                "Today: " + mins + " min (" + sessions + " sessions) • Conscious limit: "
                        + InstagramSettings.getConsciousLimitMinutes() + " min\n"
                        + "Blocked this session: " + InstagramSettings.getAdsBlockedCount() + " ads • "
                        + InstagramSettings.getTrackersBlockedCount() + " trackers • "
                        + InstagramSettings.getGhostBlockedCount() + " ghost • "
                        + InstagramSettings.getLinksCleanedCount() + " links cleaned • "
                        + InstagramSettings.getMediaSavedCount() + " media saved"
        );
        if (lockMin > 0L) {
            base += "\n" + InstagramI18n.t(
                    "Khóa tập trung đang bật (còn " + lockMin + " phút)",
                    "Focus Lock active (" + lockMin + " min remaining)"
            );
        }
        return base;
    }

    public static void checkConsciousGateOverlay(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(CONSCIOUS_GATE_TAG);
        boolean active = InstagramSettings.isActive(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE);
        boolean snoozed = nowElapsed() < consciousSnoozedUntilElapsedMs;
        if (!active || snoozed || getTodayForegroundMinutes() < InstagramSettings.getConsciousLimitMinutes()) {
            if (existing != null) {
                root.removeView(existing);
            }
            return;
        }
        if (existing != null) {
            return;
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        final LinearLayout gate = new LinearLayout(activity);
        gate.setTag(CONSCIOUS_GATE_TAG);
        gate.setOrientation(LinearLayout.VERTICAL);
        gate.setGravity(Gravity.CENTER);
        gate.setBackgroundColor(0xEB070B16);
        gate.setPadding((int) (28 * dp), (int) (32 * dp), (int) (28 * dp), (int) (32 * dp));
        gate.setClickable(true);
        gate.setFocusable(true);

        TextView tv = new TextView(activity);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(17f);
        tv.setGravity(Gravity.CENTER);
        tv.setText(InstagramI18n.t(
                "Đã đến hạn mức tỉnh táo hôm nay (" + getTodayForegroundMinutes()
                        + " phút).\nHít thở sâu một nhịp nhé!\n\nChạm vào đây để tạm nghỉ 15 phút.",
                "Daily Conscious Limit reached (" + getTodayForegroundMinutes()
                        + " min).\nTake a mindful breath!\n\nTap here to snooze for 15 minutes."
        ));
        gate.addView(tv);
        gate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                consciousSnoozedUntilElapsedMs = nowElapsed() + CONSCIOUS_SNOOZE_MS;
                root.removeView(gate);
            }
        });
        root.addView(gate, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    // ── Wave 4 Parity Superset: Translated Start (x86+arm), Video TextureView & Bottom Space ──

    /**
     * Returns 0 to skip RuntimeInternals.mprotectExecCode() when running ARM code translated on an x86 host,
     * or 1 to run it normally on native ARM phones and native x86 builds. Never throws.
     */
    public static int shouldProtectCode() {
        try {
            Context ctx = InstagramRuntime.getAppContext();
            String appAbi = null;
            if (ctx != null && ctx.getApplicationInfo() != null && ctx.getApplicationInfo().nativeLibraryDir != null) {
                appAbi = new java.io.File(ctx.getApplicationInfo().nativeLibraryDir).getName();
            }
            return isTranslatedArmOnX86(appAbi, Build.SUPPORTED_ABIS) ? 0 : 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }

    public static boolean isTranslatedArmOnX86(String appAbiFolder, String[] supportedAbis) {
        if (supportedAbis == null || supportedAbis.length == 0
                || supportedAbis[0] == null || !supportedAbis[0].startsWith("x86")) {
            return false;
        }
        // Fail closed when app ABI folder is unknown or native x86 so native x86 builds never skip mprotectExecCode
        if (appAbiFolder == null || appAbiFolder.isEmpty() || appAbiFolder.startsWith("x86")) {
            return false;
        }
        if (appAbiFolder.startsWith("arm")) {
            for (String abi : supportedAbis) {
                if (abi != null && abi.startsWith("arm")) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Returns true when VIDEO_TEXTURE_GLASS is active so video uses TextureView instead of SurfaceView. */
    public static boolean shouldForceVideoTextureView() {
        try {
            return InstagramSettings.isActive(InstagramPatchFeature.VIDEO_TEXTURE_GLASS);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Safe app-label resolver for {@code WaitingForStringsActivity.onCreate} (GitHub Issue #15):
     * prevents {@code Resources$NotFoundException} when {@code ApplicationInfo.labelRes == 0}
     * (e.g., when a literal launcher label is set in {@code AndroidManifest.xml}).
     */
    public static String safeGetAppLabel(Context ctx, int resId) {
        if (ctx != null && resId != 0) {
            try {
                String resolved = ctx.getString(resId);
                if (resolved != null && !resolved.isEmpty()) return resolved;
            } catch (Throwable ignored) { }
        }
        if (ctx != null) {
            try {
                android.content.pm.ApplicationInfo ai = ctx.getApplicationInfo();
                if (ai != null) {
                    if (ai.nonLocalizedLabel != null && ai.nonLocalizedLabel.length() > 0) {
                        return ai.nonLocalizedLabel.toString();
                    }
                    CharSequence loaded = ai.loadLabel(ctx.getPackageManager());
                    if (loaded != null && loaded.length() > 0) {
                        return loaded.toString();
                    }
                }
            } catch (Throwable ignored) { }
        }
        return "Instagram";
    }

    /** Drops Instagram's guessed navigation_bar_height padding when REMOVE_BOTTOM_SPACE is active. */
    public static int filterGuessedNavBarHeight(int height) {
        try {
            if (height <= 0 || !InstagramSettings.isActive(InstagramPatchFeature.REMOVE_BOTTOM_SPACE)) {
                return height;
            }
            return 0;
        } catch (Throwable ignored) {
            return height;
        }
    }
}
