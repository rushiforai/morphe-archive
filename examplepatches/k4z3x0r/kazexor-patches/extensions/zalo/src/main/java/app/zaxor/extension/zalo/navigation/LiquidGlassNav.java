/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewStub;
import android.view.ViewTreeObserver;
import android.view.WindowInsetsController;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Turns the main-screen tab bar into a compact 75%-width floating iOS 26 liquid glass dock and
 * upgrades the main top search bar + QR / Plus action buttons into separate floating refractive
 * liquid glass pills & circles that sample live scrolling content beneath them.
 *
 * <p>Hooks, all on the main thread:
 * <ul>
 *   <li>{@link #wrap} at the end of MainTabView's onCreateView: moves CustomMainTab into a
 *   {@link LiquidGlassView} at the same child index of MainTabFrameLayout and installs the
 *   floating top search pill + circular action button lenses.</li>
 *   <li>{@link #onInsets} at the end of MainTabView's inset handler: restores the bar height to
 *   52dp and lifts the floating dock by inset + 12dp.</li>
 *   <li>{@link #pagerHeight} in MainTabFrameLayout.onMeasure: restores native bar height and
 *   bottom spacing so pages extend all the way behind the floating dock.</li>
 * </ul>
 */
public final class LiquidGlassNav {
    private LiquidGlassNav() { }

    private static final String TAG = "LiquidGlassNav";
    private static final int SIDE_MARGIN_DP = 16;
    private static final int BOTTOM_GAP_DP = 12;
    /** Compact floating dock width fraction (matches iOS 26 floating tab capsule). */
    static final float DOCK_WIDTH_FRACTION = 0.75f;
    /** Below maintab_tip_container's 8dp, so tips and showcases still draw over the pill. */
    private static final int LIGHT_ELEVATION_DP = 4;
    /**
     * Tint alpha over the refracted backdrop (API 31+) at the default coverage. Keeping it under
     * ~35% preserves real optical refraction instead of looking like opaque frosted plastic.
     */
    private static final int GLASS_TINT_ALPHA_DARK = 0x48;
    private static final int GLASS_TINT_ALPHA_LIGHT = 0x60;
    /** Fixed lens shape (not user settings): rim band, refraction profile and colour boost. */
    private static final float LENS_BEVEL_DP = 18f;
    private static final float LENS_FALLOFF = 1.5f;
    private static final float LENS_SATURATION = 160f;
    /** Tint alpha of the plain fill below API 31 (no blur, so it must carry readability alone). */
    private static final int FLAT_TINT_ALPHA = 0xEB;
    private static final int LIGHT_BOTTOM_NAV = 0xFFFAFBFC;
    private static final int DARK_BOTTOM_NAV = 0xFF333333;

    static final String TAG_SEARCH_GLASS = "zaxor_search_glass";
    static final String TAG_BLUE_DOCK = "zaxor_blue_dock";
    static final int LIGHT_GLASS_BASE_COLOR = 0xFFEEF5FF;
    static final int DARK_GLASS_BASE_COLOR = 0xFF172030;
    static final int LIGHT_HEADER_INK = 0xFF0E1B30;
    static final int LIGHT_HEADER_HINT = 0xFF4A607D;
    private static volatile int cachedAccentFilterColor = Integer.MIN_VALUE;
    private static volatile ColorFilter cachedAccentFilter;

    static int withAlpha(int argb, int alpha) {
        return ((alpha & 0xFF) << 24) | (argb & 0x00FFFFFF);
    }

    static int resolveAccentColor(boolean dark) {
        return ZaloUi.accentColor(dark);
    }

    static ColorFilter accentIconFilter(boolean dark) {
        int color = resolveAccentColor(dark);
        ColorFilter cur = cachedAccentFilter;
        if (cur != null && cachedAccentFilterColor == color) return cur;
        ColorFilter next = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
        cachedAccentFilterColor = color;
        cachedAccentFilter = next;
        return next;
    }

    /** Wrapped screens, keyed by their MainTabFrameLayout root. */
    private static final Map<View, Screen> SCREENS = new WeakHashMap<>();
    /** Auxiliary floating glass headers / buttons / search strips synced live with GlassConfig. */
    private static final Map<LiquidGlassView, Boolean> HEADERS = new WeakHashMap<>();
    private static Method bottomSpacingGetter;
    private static boolean bottomSpacingLookupFailed;

    /** Pure dock width calculation (exposed for unit tests). */
    public static int computeDockWidth(int availableWidthPx, int sideMarginPx) {
        if (availableWidthPx > sideMarginPx * 2) {
            return Math.min(Math.round(availableWidthPx * DOCK_WIDTH_FRACTION), availableWidthPx - sideMarginPx * 2);
        }
        return ViewGroup.LayoutParams.MATCH_PARENT;
    }

    /** Registers a floating header/button/strip glass view so live config changes update it in place. */
    public static void registerHeader(LiquidGlassView view) {
        if (view == null) return;
        HEADERS.put(view, Boolean.TRUE);
        applyHeaderLook(view, GlassConfig.fromPrefs(view.getContext()));
    }

    /** Applies the current look & specular rim to an auxiliary header/search/button glass view. */
    private static void applyHeaderLook(LiquidGlassView view, GlassConfig config) {
        Context context = view.getContext();
        boolean dark = ZaloUi.isDarkMode(context, view);
        int accent = resolveAccentColor(dark);
        applyLook(view, context, config, dark);
        view.setBackdropBaseColor(dark ? DARK_GLASS_BASE_COLOR : LIGHT_GLASS_BASE_COLOR);
        if (ChatScreenGlass.isSoftBlurEnabled(context)) return;

        view.setLensHairline(true);
        if (TAG_SEARCH_GLASS.equals(view.getTag())) {
            GradientDrawable rim = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[] { withAlpha(accent, 0x2A), withAlpha(accent, 0x0A), withAlpha(accent, 0x1A) }
                     : new int[] { 0x52FFFFFF, withAlpha(accent, 0x0C), withAlpha(accent, 0x1C) });
            rim.setCornerRadius((dp(view, 36) + 4) / 2f);
            rim.setStroke(Math.max(1, dp(view, 1)), withAlpha(accent, dark ? 0x7A : 0x56));
            view.setForeground(rim);
        }
    }

    /**
     * Applies the user's current Liquid Glass look and theme edge to an auxiliary overlay
     * (such as the conversation long-press menu) when Liquid Glass is enabled.
     */
    public static void styleOverlay(LiquidGlassView view) {
        if (view == null) return;
        try {
            Context context = view.getContext();
            boolean dark = ZaloUi.isDarkMode(context, view);
            GlassConfig config = GlassConfig.fromPrefs(context);
            applyLook(view, context, config, dark);
            applyThemeEdge(view, dark);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "overlay glass styling failed", failure);
        }
    }

    /**
     * Applies the user's current Liquid Glass configuration to an auxiliary bar surface
     * (Chat header/composer, Global Search bar, or Inbox Filter bar), honoring Soft Blur mode.
     */
    public static void styleSurface(LiquidGlassView view, Context context, boolean dark, boolean softBlur) {
        if (view == null || context == null) return;
        try {
            GlassConfig config = GlassConfig.fromPrefs(context);
            if (softBlur) {
                applySoftBlurLook(view, context, config, dark);
            } else {
                applyLook(view, context, config, dark);
                applyThemeEdge(view, dark);
            }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "surface glass styling failed", failure);
        }
    }

    /** Resolves the theme-aligned opaque base colour behind glass surfaces for backdrop capture. */
    public static int resolveBackdropBaseColor(View anchor, Context context) {
        return baseColor(anchor, context);
    }

    /** Recreates the Activity so the main screen is inflated again with the new setting. */
    public static void recreateAfterChange(Context context) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity != null && !activity.isFinishing() && !activity.isChangingConfigurations()) {
            activity.recreate();
        }
    }

    /**
     * Re-reads the look from preferences and applies it to every live dock, floating search pill,
     * circular action button, chat glass strip, and filter bar in place (no recreate).
     */
    public static void applyConfig(Context context) {
        try {
            GlassConfig config = GlassConfig.fromPrefs(context);
            for (LiquidGlassView header : new ArrayList<>(HEADERS.keySet())) {
                if (header == null) continue;
                try {
                    applyHeaderLook(header, config);
                } catch (RuntimeException | LinkageError failure) {
                    ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "header config update failed", failure);
                }
            }
            for (Screen screen : new ArrayList<>(SCREENS.values())) {
                try {
                    screen.applyConfig(config);
                } catch (RuntimeException | LinkageError failure) {
                    ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "live config update failed", failure);
                }
            }
            try {
                ChatScreenGlass.refreshAll(context);
            } catch (RuntimeException | LinkageError ignored) { }
            try {
                app.zaxor.extension.zalo.messages.InboxFilter.refreshGlassTheme(context);
            } catch (RuntimeException | LinkageError ignored) { }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.e(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "applyConfig failed", failure);
        }
    }

    // ==================== configuration ====================

    /**
     * User-adjustable Liquid Glass parameters backed by {@link ZaxorPrefs}.
     * Defaults match the tuned iOS 26 deep-refraction liquid glass look (8dp blur, 24dp refract,
     * 100% dispersion, crisp translucent tint).
     */
    public static final class GlassConfig {
        public static final int MAX_BLUR_DP = 8;
        public static final int MAX_REFRACT_DP = 24;
        public static final int MAX_TINT = 80;
        public static final int MAX_DISPERSION = 100;
        public static final int DEFAULT_BLUR_DP = 8;
        public static final int DEFAULT_REFRACT_DP = 24;
        /** Mapped to GLASS_TINT_ALPHA_LIGHT (0x60) & GLASS_TINT_ALPHA_DARK (0x48) at defaults. */
        public static final int DEFAULT_TINT_LIGHT = 80;
        public static final int DEFAULT_TINT_DARK = 28;
        /** Percent of {@link #FULL_DISPERSION}; 100% = 0.50. */
        public static final int DEFAULT_DISPERSION = 100;
        /** Shader dispersion at 100%. */
        public static final float FULL_DISPERSION = 0.5f;

        /** Look presets: Clear, Balanced, Frosted, iOS 27.3 RC; {blur, refract, tintLight, tintDark, dispersion}. */
        public static final int PRESET_CLEAR = 0;
        public static final int PRESET_BALANCED = 1;
        public static final int PRESET_FROSTED = 2;
        public static final int PRESET_IOS27_RC = 3;
        private static final int[][] PRESETS = {
            { 0, 18, 24, 18, 60 },
            { 2, 14, 38, 28, 44 },
            { 6, 6, 65, 55, 15 },
            { DEFAULT_BLUR_DP, DEFAULT_REFRACT_DP, DEFAULT_TINT_LIGHT, DEFAULT_TINT_DARK, DEFAULT_DISPERSION },
        };

        public int blurDp = DEFAULT_BLUR_DP;
        public int refractDp = DEFAULT_REFRACT_DP;
        public int tintLight = DEFAULT_TINT_LIGHT;
        public int tintDark = DEFAULT_TINT_DARK;
        public int dispersion = DEFAULT_DISPERSION;
        public boolean drop = true;
        public boolean drag = true;
        public boolean press = true;

        public static GlassConfig defaults() {
            return new GlassConfig();
        }

        public static GlassConfig fromPrefs(Context context) {
            GlassConfig config = new GlassConfig();
            config.blurDp = clamp(ZaxorPrefs.integer(context, ZaxorPrefs.LIQUID_GLASS_BLUR_DP, DEFAULT_BLUR_DP), MAX_BLUR_DP);
            config.refractDp = clamp(ZaxorPrefs.integer(context, ZaxorPrefs.LIQUID_GLASS_REFRACT_DP, DEFAULT_REFRACT_DP), MAX_REFRACT_DP);
            config.tintLight = clamp(ZaxorPrefs.integer(context, ZaxorPrefs.LIQUID_GLASS_TINT_LIGHT, DEFAULT_TINT_LIGHT), MAX_TINT);
            config.tintDark = clamp(ZaxorPrefs.integer(context, ZaxorPrefs.LIQUID_GLASS_TINT_DARK, DEFAULT_TINT_DARK), MAX_TINT);
            config.dispersion = clamp(ZaxorPrefs.integer(context, ZaxorPrefs.LIQUID_GLASS_DISPERSION, DEFAULT_DISPERSION), MAX_DISPERSION);
            config.drop = ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_DROP, true);
            config.drag = ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_DRAG, true);
            config.press = ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_PRESS, true);
            return config;
        }

        public void save(Context context) {
            ZaxorPrefs.of(context).edit()
                .putInt(ZaxorPrefs.LIQUID_GLASS_BLUR_DP, blurDp)
                .putInt(ZaxorPrefs.LIQUID_GLASS_REFRACT_DP, refractDp)
                .putInt(ZaxorPrefs.LIQUID_GLASS_TINT_LIGHT, tintLight)
                .putInt(ZaxorPrefs.LIQUID_GLASS_TINT_DARK, tintDark)
                .putInt(ZaxorPrefs.LIQUID_GLASS_DISPERSION, dispersion)
                .putBoolean(ZaxorPrefs.LIQUID_GLASS_DROP, drop)
                .putBoolean(ZaxorPrefs.LIQUID_GLASS_DRAG, drag)
                .putBoolean(ZaxorPrefs.LIQUID_GLASS_PRESS, press)
                .apply();
        }

        public GlassConfig copy() {
            GlassConfig copy = new GlassConfig();
            copy.blurDp = blurDp;
            copy.refractDp = refractDp;
            copy.tintLight = tintLight;
            copy.tintDark = tintDark;
            copy.dispersion = dispersion;
            copy.drop = drop;
            copy.drag = drag;
            copy.press = press;
            return copy;
        }

        /** Copies a preset's look values; the drop/drag/press switches are left alone. */
        public void applyPreset(int preset) {
            int[] values = PRESETS[preset];
            blurDp = values[0];
            refractDp = values[1];
            tintLight = values[2];
            tintDark = values[3];
            dispersion = values[4];
        }

        /** The preset whose look values all match, or -1 (custom). */
        public int preset() {
            for (int index = 0; index < PRESETS.length; index++) {
                int[] values = PRESETS[index];
                if (blurDp == values[0] && refractDp == values[1] && tintLight == values[2]
                        && tintDark == values[3] && dispersion == values[4]) {
                    return index;
                }
            }
            return -1;
        }

        /** Shader dispersion: percent of {@link #FULL_DISPERSION}. */
        public float dispersionValue() {
            return dispersion * FULL_DISPERSION / 100f;
        }

        /** Tint alpha over the lens for the theme; defaults map to the tuned optical alphas. */
        public int tintAlpha(boolean dark) {
            int percent = dark ? tintDark : tintLight;
            if (dark && percent == DEFAULT_TINT_DARK) return GLASS_TINT_ALPHA_DARK;
            if (!dark && percent == DEFAULT_TINT_LIGHT) return GLASS_TINT_ALPHA_LIGHT;
            return Math.round(percent * 255 / 100f);
        }

        private static int clamp(int value, int max) {
            return Math.max(0, Math.min(max, value));
        }
    }

    /** Blur, lens, saturation, press effect and tint from {@code config}; switches cleanly into Soft Blur. */
    static void applyLook(LiquidGlassView view, Context themed, GlassConfig config, boolean dark) {
        if (ChatScreenGlass.isSoftBlurEnabled(themed)) {
            applySoftBlurLook(view, themed, config, dark);
            return;
        }
        applyPrismLook(view, themed, config, dark);
    }

    /** Applies full prismatic refraction look regardless of Soft Blur (used by live Customize preview). */
    static void applyPrismLook(LiquidGlassView view, Context themed, GlassConfig config, boolean dark) {
        view.setBlurOnly(false);
        view.setPressEffect(config.press);
        view.setAdaptiveLens(false);
        view.setBlurRadius(dpf(view, config.blurDp));
        view.setLens(dpf(view, LENS_BEVEL_DP), dpf(view, config.refractDp), LENS_FALLOFF, config.dispersionValue());
        view.setSaturation(LENS_SATURATION);
        view.setSpecular(1f);
        applyTint(view, themed, config, dark);
    }

    /** Soft Blur look that preserves user-configured blur, tint translucency, and press feedback. */
    static void applySoftBlurLook(LiquidGlassView view, Context themed, GlassConfig config, boolean dark) {
        view.setBlurOnly(true);
        view.setPressEffect(config.press);
        view.setAdaptiveLens(false);
        view.setLensHairline(false);
        view.setForeground(null);
        float softBlurDp = Math.max(config.blurDp, 4f);
        view.setBlurRadius(dpf(view, softBlurDp));
        view.setLens(0f, 0f, LENS_FALLOFF, 0f);
        view.setSaturation(115f);
        view.setSpecular(0f);
        applyTint(view, themed, config, dark);
    }

    /** Applies dock-specific styling, including Soft Blur elevated pill polish when enabled. */
    private static void applyDockLook(LiquidGlassView view, Context themed, GlassConfig config, boolean dark) {
        applyLook(view, themed, config, dark);
        if (ChatScreenGlass.isSoftBlurEnabled(themed)) {
            view.setElevation(dark ? 0f : dp(view, LIGHT_ELEVATION_DP));
            if (!dark && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                view.setOutlineAmbientShadowColor(0x2D19283A);
                view.setOutlineSpotShadowColor(0x5019283A);
            }
        }
    }

    /** Pure hardware blur mode (no AGSL bevel refraction), matching frosted glass aesthetic. */
    static void applySoftBlur(LiquidGlassView view, boolean dark) {
        view.setBlurOnly(true);
        view.setPressEffect(false);
        view.setAdaptiveLens(false);
        view.setLensHairline(false);
        view.setForeground(null);
        view.setBlurRadius(dpf(view, 3f));
        view.setLens(0f, 0f, LENS_FALLOFF, 0f);
        view.setSaturation(100f);
        view.setSpecular(0f);
        view.setTints(
            dark ? 0x80202429 : 0x80FFFFFF,
            dark ? 0xF0202429 : 0xF0FFFFFF,
            0
        );
    }

    /**
     * Light theme: a white pill over white content needs an edge and a soft shadow to read as a
     * separate layer (the lens rim highlight is white too).
     */
    public static void applyThemeEdge(LiquidGlassView view, boolean dark) {
        if (ChatScreenGlass.isSoftBlurEnabled(view.getContext()) || dark) return;
        view.setLensHairline(true);
        view.setElevation(dp(view, LIGHT_ELEVATION_DP));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.setOutlineAmbientShadowColor(0x33000000);
            view.setOutlineSpotShadowColor(0x48000000);
        }
    }

    // ==================== main top search bar + circular glass action buttons ====================

    private static View findMainSearch(View node) {
        if (node == null) return null;
        if ("com.zing.zalo.ui.maintab.MainTabSearchBar".equals(node.getClass().getName())) {
            return node;
        }
        if (!(node instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) node;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View hit = findMainSearch(vg.getChildAt(i));
            if (hit != null) return hit;
        }
        return null;
    }

    private static void installSearchGlass(ViewGroup frame) {
        try {
            View search = findMainSearch(frame);
            if (search == null) return;
            ViewGroup actionBar = null;
            ViewParent p = search.getParent();
            while (p instanceof ViewGroup) {
                if ("com.zing.zalo.zview.actionbar.ActionBar".equals(p.getClass().getName())) {
                    actionBar = (ViewGroup) p;
                    break;
                }
                p = p.getParent();
            }
            if (actionBar == null) return;
            if (actionBar.findViewWithTag(TAG_SEARCH_GLASS) != null) {
                applySearchStatusBar(actionBar);
                return;
            }

            Context context = search.getContext();
            View pager = directChild(frame, id(frame, "pager"));
            if (pager != null) {
                pager.setOverScrollMode(View.OVER_SCROLL_NEVER);
            }

            int pillHeight = dp(search, 36) + 4;
            int marginH = dp(search, 8);
            LiquidGlassView glass = new LiquidGlassView(context);
            glass.setTag(TAG_SEARCH_GLASS);
            glass.setCornerRadius(pillHeight / 2f);
            glass.setBackdropSource(pager);
            glass.setSampleBelowSource(false);
            glass.setSampleNearestSourceEdge(false);
            glass.setDynamicBackground(true);
            glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, pillHeight, Gravity.CENTER_VERTICAL);
            lp.leftMargin = marginH;
            lp.rightMargin = marginH;
            actionBar.addView(glass, 0, lp);

            // Clear opaque ActionBar & search container fills so the floating glass pills breathe.
            actionBar.setBackground(null);
            actionBar.setForeground(null);
            View cur = search;
            while (cur != null && cur != actionBar) {
                cur.setBackground(null);
                if (cur instanceof ViewGroup) cur.setForeground(null);
                cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            }

            boolean dark = ZaloUi.isDarkMode(context, actionBar);
            tintSearchControls(actionBar, resolveAccentColor(dark),
                dark ? 0xFFEAF2FF : LIGHT_HEADER_INK,
                dark ? 0xFFB8CCE6 : LIGHT_HEADER_HINT);
            registerHeader(glass);

            final SearchButtonGlass groupGlass = new SearchButtonGlass(
                actionBar, pager, false, "action_bar_group_tab_btn", "action_bar_group_call_btn");
            final SearchButtonGlass qrGlass = new SearchButtonGlass(
                actionBar, pager, false, "action_bar_qrcode");
            final SearchButtonGlass addGlass = new SearchButtonGlass(
                actionBar, pager, true, "action_bar_plus_btn", "action_bar_add_friend_btn", "action_bar_new_chat_btn");
            final SearchButtonGlass settingsGlass = new SearchButtonGlass(
                actionBar, pager, false, "action_bar_setting_btn");
            final SearchButtonGlass discoveryPostGlass = new SearchButtonGlass(
                actionBar, pager, true, "action_bar_new_post_btn");
            final SearchButtonGlass discoveryNotificationGlass = new SearchButtonGlass(
                actionBar, pager, false, "imgButtonNewNotificationList");
            final SearchButtonGlass[] allButtons = new SearchButtonGlass[] {
                groupGlass, qrGlass, addGlass, settingsGlass, discoveryPostGlass, discoveryNotificationGlass
            };

            applySearchStatusBar(actionBar);

            final ViewGroup hostBar = actionBar;
            final int[] hostLoc = new int[2];
            final int[] searchLoc = new int[2];
            final int pillGap = dp(search, 8);
            final ViewTreeObserver.OnPreDrawListener preDraw = () -> {
                if (!glass.isShown()) return true;
                int minRightBtnLeft = Integer.MAX_VALUE;
                for (SearchButtonGlass btn : allButtons) {
                    int leftInHost = btn.update();
                    if (leftInHost > marginH && leftInHost < minRightBtnLeft) {
                        minRightBtnLeft = leftInHost;
                    }
                }
                // Size the floating search pill cleanly to stop before circular QR/+ buttons.
                int hostW = hostBar.getWidth();
                if (hostW > 0) {
                    int pillRight = minRightBtnLeft < Integer.MAX_VALUE
                        ? Math.max(marginH + dp(search, 80), minRightBtnLeft - pillGap)
                        : hostW - marginH;
                    int wantedWidth = Math.max(0, pillRight - marginH);
                    ViewGroup.LayoutParams glp = glass.getLayoutParams();
                    if (glp instanceof FrameLayout.LayoutParams) {
                        FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) glp;
                        int wantedRightMargin = Math.max(marginH, hostW - pillRight);
                        if (flp.width != wantedWidth || flp.rightMargin != wantedRightMargin) {
                            flp.width = wantedWidth;
                            flp.leftMargin = marginH;
                            flp.rightMargin = wantedRightMargin;
                            flp.gravity = Gravity.CENTER_VERTICAL | Gravity.START;
                            glass.setLayoutParams(flp);
                        }
                    }
                    // Align vertically to the search bar center when the ActionBar carries status-bar top padding.
                    if (search.isShown() && search.getHeight() > 0) {
                        hostBar.getLocationInWindow(hostLoc);
                        search.getLocationInWindow(searchLoc);
                        float targetCenterY = (searchLoc[1] - hostLoc[1]) + search.getHeight() / 2f;
                        float currentCenterY = glass.getTop() + glass.getHeight() / 2f;
                        float dy = targetCenterY - currentCenterY;
                        if (Math.abs(glass.getTranslationY() - dy) >= 0.5f) {
                            glass.setTranslationY(dy);
                        }
                    }
                }
                if (hostBar.hasWindowFocus()) {
                    applySearchStatusBar(hostBar);
                }
                boolean isDark = ZaloUi.isDarkMode(search.getContext(), search);
                ensureAccentSearchIcons(hostBar, isDark);
                if (!isDark) {
                    ensureDarkSearchText(search);
                }
                return true;
            };
            glass.getViewTreeObserver().addOnPreDrawListener(preDraw);
            glass.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    ViewTreeObserver vto = v.getViewTreeObserver();
                    if (vto != null && vto.isAlive()) {
                        vto.removeOnPreDrawListener(preDraw);
                        vto.addOnPreDrawListener(preDraw);
                    }
                }

                @Override public void onViewDetachedFromWindow(View v) {
                    ViewTreeObserver vto = v.getViewTreeObserver();
                    if (vto != null && vto.isAlive()) {
                        vto.removeOnPreDrawListener(preDraw);
                    }
                }
            });
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "search setup failed", failure);
        }
    }

    static void applySearchStatusBar(View anchor) {
        if (anchor == null) return;
        ChatScreenGlass.applyTransparentStatusBar(anchor);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = anchor.getWindowInsetsController();
            if (controller != null) {
                boolean dark = ZaloUi.isDarkMode(anchor.getContext(), anchor);
                int flag = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                int desired = dark ? 0 : flag;
                if ((controller.getSystemBarsAppearance() & flag) != desired) {
                    controller.setSystemBarsAppearance(desired, flag);
                }
            }
        }
    }

    static void ensureDarkSearchIcons(View view) {
        ensureAccentSearchIcons(view, false);
    }

    static void ensureAccentSearchIcons(View view, boolean dark) {
        if (view == null || view instanceof LiquidGlassView) return;
        ColorFilter filter = accentIconFilter(dark);
        if (view instanceof ImageView) {
            if (!isProtectedBadgeOrAvatar(view)) {
                ImageView iv = (ImageView) view;
                if (iv.getColorFilter() != filter) {
                    iv.setColorFilter(filter);
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ensureAccentSearchIcons(vg.getChildAt(i), dark);
            }
        }
    }

    private static boolean isProtectedBadgeOrAvatar(View view) {
        int id = view.getId();
        if (id != View.NO_ID) {
            try {
                String entry = view.getResources().getResourceEntryName(id);
                if (entry != null) {
                    String lower = entry.toLowerCase(java.util.Locale.ROOT);
                    if (lower.contains("badge") || lower.contains("dot")
                            || lower.contains("avatar") || lower.contains("unread")) {
                        return true;
                    }
                }
            } catch (RuntimeException ignored) { }
        }
        int w = view.getWidth();
        int h = view.getHeight();
        int maxDotPx = dp(view, 12);
        return w > 0 && h > 0 && w <= maxDotPx && h <= maxDotPx;
    }

    static void ensureDarkSearchText(View view) {
        if (view == null || view instanceof LiquidGlassView) return;
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            if (tv.getCurrentTextColor() != LIGHT_HEADER_INK) {
                tv.setTextColor(LIGHT_HEADER_INK);
            }
            if (tv.getCurrentHintTextColor() != LIGHT_HEADER_HINT) {
                tv.setHintTextColor(LIGHT_HEADER_HINT);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ensureDarkSearchText(vg.getChildAt(i));
            }
        }
    }

    private static void tintSearchControls(View view, int iconColor, int textColor, int hintColor) {
        if (view == null || view instanceof LiquidGlassView) return;
        if (view instanceof ImageView) {
            ((ImageView) view).setColorFilter(iconColor, PorterDuff.Mode.SRC_IN);
        }
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            tv.setTextColor(textColor);
            tv.setHintTextColor(hintColor);
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintSearchControls(vg.getChildAt(i), iconColor, textColor, hintColor);
            }
        }
    }

    /**
     * Tracks a single ActionBar button slot (e.g. QR scanner or '+' menu) and floats a circular
     * live-refractive {@link LiquidGlassView} + crisp 1dp specular oval ring behind it.
     */
    private static final class SearchButtonGlass {
        private final ViewGroup host;
        private final View pager;
        private final boolean accentEmphasis;
        private final int[] ids;
        private final int[] hostPosition = new int[2];
        private final int[] buttonPosition = new int[2];
        private LiquidGlassView circle;
        private View styledButton;
        private Drawable originalForeground;

        SearchButtonGlass(ViewGroup host, View pager, boolean accentEmphasis, String... idNames) {
            this.host = host;
            this.pager = pager;
            this.accentEmphasis = accentEmphasis;
            this.ids = new int[idNames.length];
            for (int i = 0; i < idNames.length; i++) {
                this.ids[i] = id(host, idNames[i]);
            }
        }

        /** Updates position & returns the circle's left X inside {@code host}, or {@link Integer#MAX_VALUE} if hidden. */
        int update() {
            View found = null;
            for (int resId : ids) {
                if (resId == 0) continue;
                View candidate = host.findViewById(resId);
                if (candidate != null && candidate.isShown() && candidate.getWidth() > 0) {
                    found = candidate;
                    break;
                }
            }
            return update(found);
        }

        int update(View button) {
            int diameter = dp(host, 36) + 4;
            if (styledButton != button) {
                if (styledButton != null) {
                    styledButton.setForeground(originalForeground);
                }
                styledButton = button;
                originalForeground = button != null ? button.getForeground() : null;
                if (button != null) {
                    boolean dark = ZaloUi.isDarkMode(button.getContext(), button);
                    int accent = resolveAccentColor(dark);
                    int[] colors;
                    if (accentEmphasis) {
                        colors = dark
                            ? new int[] { withAlpha(accent, 0x3C), withAlpha(accent, 0x1C), withAlpha(accent, 0x2C) }
                            : new int[] { withAlpha(accent, 0x24), withAlpha(accent, 0x10), withAlpha(accent, 0x1C) };
                    } else {
                        colors = dark
                            ? new int[] { withAlpha(accent, 0x26), withAlpha(accent, 0x08), withAlpha(accent, 0x16) }
                            : new int[] { 0x52FFFFFF, withAlpha(accent, 0x0C), withAlpha(accent, 0x18) };
                    }
                    GradientDrawable ring = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
                    ring.setShape(GradientDrawable.OVAL);
                    ring.setStroke(Math.max(1, dp(button, 1)),
                        withAlpha(accent, accentEmphasis ? (dark ? 0xA8 : 0x80) : (dark ? 0x84 : 0x5C)));
                    LayerDrawable layer = new LayerDrawable(new Drawable[] { ring });
                    layer.setLayerSize(0, diameter, diameter);
                    layer.setLayerGravity(0, Gravity.CENTER);
                    button.setForeground(layer);

                    ViewParent p = button.getParent();
                    while (p instanceof ViewGroup && p != host) {
                        if (p.getClass().getName().endsWith(".ActionBarMenu")) {
                            View menu = (View) p;
                            menu.setBackground(null);
                            menu.setForeground(null);
                        }
                        p = p.getParent();
                    }
                }
            }

            if (button == null) {
                if (circle != null && circle.getVisibility() != View.INVISIBLE) {
                    circle.setVisibility(View.INVISIBLE);
                }
                return Integer.MAX_VALUE;
            }

            if (circle == null) {
                circle = new LiquidGlassView(host.getContext());
                circle.setCornerRadius(diameter / 2f);
                circle.setBackdropSource(pager);
                circle.setSampleBelowSource(false);
                circle.setSampleNearestSourceEdge(false);
                circle.setDynamicBackground(true);
                circle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                host.addView(circle, 0, new FrameLayout.LayoutParams(
                    diameter, diameter, Gravity.TOP | Gravity.START));
                registerHeader(circle);
                circle.setLensHairline(false);
            }
            if (circle.getVisibility() != View.VISIBLE) {
                circle.setVisibility(View.VISIBLE);
            }

            host.getLocationInWindow(hostPosition);
            button.getLocationInWindow(buttonPosition);
            int circleW = circle.getLayoutParams() != null ? circle.getLayoutParams().width : diameter;
            int circleH = circle.getLayoutParams() != null ? circle.getLayoutParams().height : diameter;
            float targetX = (buttonPosition[0] - hostPosition[0]) + (button.getWidth() - circleW) / 2f;
            float targetY = (buttonPosition[1] - hostPosition[1]) + (button.getHeight() - circleH) / 2f;
            float tx = targetX - circle.getLeft();
            float ty = targetY - circle.getTop();
            if (circle.getTranslationX() != tx) circle.setTranslationX(tx);
            if (circle.getTranslationY() != ty) circle.setTranslationY(ty);
            return Math.round(targetX);
        }
    }

    // ==================== hooks ====================

    /** End of MainTabView.onCreateView; {@code root} is the inflated MainTabFrameLayout. */
    public static void wrap(View root) {
        try {
            if (!(root instanceof ViewGroup) || SCREENS.containsKey(root)) return;
            if (!ZaxorPrefs.bool(root.getContext(), ZaxorPrefs.LIQUID_GLASS_NAV, true)) return;
            ViewGroup frame = (ViewGroup) root;
            View tab = directChild(frame, id(root, "sliding_tabs"));
            View pager = directChild(frame, id(root, "pager"));
            if (tab == null || pager == null) {
                ZaxorLog.w(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "tab bar or pager not found, keeping the original bar");
                return;
            }
            Screen screen = new Screen(frame, tab, pager);
            screen.install();
            SCREENS.put(root, screen);
            if (ChatScreenGlass.isChatScreenGlassEnabled(root.getContext())) {
                frame.post(() -> installSearchGlass(frame));
            }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.e(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "wrap failed, keeping the original bar", failure);
        }
    }

    /** End of MainTabView's inset handler; {@code tab} is CustomMainTab, {@code inset} the bottom inset (px). */
    public static void onInsets(View tab, int inset) {
        try {
            Screen screen = tab != null && tab.getParent() instanceof LiquidGlassView
                ? SCREENS.get(((View) tab.getParent()).getParent()) : null;
            if (screen != null) screen.applyInset(inset);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "inset update failed", failure);
        }
    }

    /**
     * MainTabFrameLayout.onMeasure, before the pager's height spec is made. {@code height} is the
     * original "frame - action bar - bar height - bottom spacing"; a wrapped screen gets the bar
     * height and bottom spacing back, so the pager ends at the frame bottom.
     */
    public static int pagerHeight(View frame, int height) {
        Screen screen = SCREENS.get(frame);
        if (screen == null) return height;
        return height + screen.nativeBarHeight + bottomSpacing(frame, screen.inset);
    }

    // ==================== screen state ====================

    private static final class Screen implements ViewTreeObserver.OnGlobalLayoutListener {
        private final ViewGroup frame;
        private final View tab;
        private final View pager;
        private final int nativeBarHeight;
        private final int barHeight;
        private final int sideMargin;
        private final int bottomGap;
        private final int actionDeleteId;
        private final int actionMarkReadId;
        private final int[] overlayIds;
        private LiquidGlassView glass;
        private GlassTabIndicator indicator;
        private int inset;
        private boolean walkPending;
        private ViewTreeObserver observer;

        private final Map<View, int[]> paddedViews = new WeakHashMap<>();
        private final Map<View, int[]> liftedViews = new WeakHashMap<>();
        private final int[] location = new int[2];
        private final Runnable walk = this::walkPages;

        Screen(ViewGroup frame, View tab, View pager) {
            this.frame = frame;
            this.tab = tab;
            this.pager = pager;
            Resources res = frame.getResources();
            int dimen = resId(res, frame.getContext(), "height_tab_main", "dimen");
            ViewGroup.LayoutParams params = tab.getLayoutParams();
            // height_tab_main is exactly what onMeasure subtracts; the XML height is the same dimen.
            nativeBarHeight = dimen != 0 ? res.getDimensionPixelSize(dimen)
                : params != null && params.height > 0 ? params.height : dp(frame, 52);
            barHeight = dp(frame, 52);
            sideMargin = dp(frame, SIDE_MARGIN_DP);
            bottomGap = dp(frame, BOTTOM_GAP_DP);
            actionDeleteId = id(frame, "action_delete");
            actionMarkReadId = id(frame, "action_mark_as_read");
            overlayIds = new int[] {
                id(frame, "bottom_banner"), id(frame, "stub_undo_delete_conversation"), id(frame, "banner_bottom"),
            };
        }

        private int dockWidth() {
            int avail = frame.getWidth() - frame.getPaddingLeft() - frame.getPaddingRight();
            return computeDockWidth(avail, sideMargin);
        }

        void install() {
            Context context = frame.getContext();
            LiquidGlassView view = new LiquidGlassView(context);
            view.setTag(TAG_BLUE_DOCK);
            view.setElevation(0f);
            view.setCornerRadius(barHeight / 2f);
            view.setBackdropSource(pager);
            int base = baseColor(frame, tab.getContext());
            view.setBackdropBaseColor(base);
            view.setDynamicBackground(true);
            boolean dark = ZaloUi.isDarkMode(tab.getContext());
            GlassConfig config = GlassConfig.fromPrefs(context);
            applyDockLook(view, tab.getContext(), config, dark);
            applyThemeEdge(view, dark);

            FrameLayout.LayoutParams glassParams = new FrameLayout.LayoutParams(
                dockWidth(), barHeight, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            glassParams.leftMargin = sideMargin;
            glassParams.rightMargin = sideMargin;
            glassParams.bottomMargin = bottomGap;

            int index = frame.indexOfChild(tab);
            ViewGroup.LayoutParams originalTabParams = tab.getLayoutParams();
            frame.removeViewAt(index);
            try {
                // The bar's own background (white_top_line: ?BottomNav fill + top separator) and its
                // 6dp elevation come only from XML; the glass draws the fill now.
                tab.setBackground(null);
                tab.setElevation(0f);
                view.addView(tab, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barHeight));
                if (tab instanceof ViewGroup) {
                    try {
                        indicator = GlassTabIndicator.attach(view, (ViewGroup) tab, pager, base, dark);
                        if (indicator != null) indicator.applyConfig(config);
                    } catch (RuntimeException | LinkageError failure) {
                        // The drop is decoration; the glass bar works without it.
                        ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "tab indicator failed", failure);
                    }
                }
                try {
                    DockGlassStretch.install(view);
                } catch (RuntimeException | LinkageError failure) {
                    ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "dock stretch failed", failure);
                }
                frame.addView(view, index, glassParams);
            } catch (RuntimeException failure) {
                // Put the original bar back where it was before giving up.
                if (tab.getParent() instanceof ViewGroup) ((ViewGroup) tab.getParent()).removeView(tab);
                if (view.getParent() == frame) frame.removeView(view);
                frame.addView(tab, index, originalTabParams);
                throw failure;
            }
            glass = view;
            try {
                ChatScreenGlass.applyTransparentStatusBar(frame);
            } catch (RuntimeException | LinkageError ignored) { }
            if (view.isAttachedToWindow()) {
                observer = frame.getViewTreeObserver();
                if (observer != null && observer.isAlive()) {
                    observer.addOnGlobalLayoutListener(this);
                }
            }
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View attached) {
                    ViewTreeObserver current = frame.getViewTreeObserver();
                    if (observer != current && current.isAlive()) {
                        current.addOnGlobalLayoutListener(Screen.this);
                        observer = current;
                    }
                    scheduleWalk();
                }

                @Override
                public void onViewDetachedFromWindow(View detached) {
                    if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(Screen.this);
                    observer = null;
                }
            });
        }

        /** Live update from the customize dialog. */
        void applyConfig(GlassConfig config) {
            if (glass == null) return;
            boolean dark = ZaloUi.isDarkMode(tab.getContext());
            applyDockLook(glass, tab.getContext(), config, dark);
            applyThemeEdge(glass, dark);
            if (indicator != null) indicator.applyConfig(config);
            DockGlassStretch.refreshTheme(glass);
        }

        void applyInset(int bottomInset) {
            ViewGroup.LayoutParams tabParams = tab.getLayoutParams();
            if (tabParams != null && tabParams.height != barHeight) {
                tabParams.height = barHeight;
                tab.setLayoutParams(tabParams);
            }
            ViewGroup.LayoutParams params = glass.getLayoutParams();
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                int bottom = Math.max(0, bottomInset) + bottomGap;
                if (margins.bottomMargin != bottom) {
                    margins.bottomMargin = bottom;
                    glass.setLayoutParams(margins);
                }
            }
            if (inset != bottomInset) {
                inset = bottomInset;
                scheduleWalk();
            }
        }

        /** Bottom area covered by the pill, plus its gap and the navigation-bar inset. */
        private int overlap() {
            return barHeight + bottomGap + Math.max(0, inset);
        }

        @Override
        public void onGlobalLayout() {
            if (glass != null) {
                ViewGroup.LayoutParams lp = glass.getLayoutParams();
                int wantedWidth = dockWidth();
                if (lp != null && lp.width != wantedWidth) {
                    lp.width = wantedWidth;
                    glass.setLayoutParams(lp);
                }
            }
            updateMultiSelect();
            scheduleWalk();
        }

        /**
         * Messages multi-select: MessagesView builds the bottom action bar (layout
         * tab_msg_bottom_action_layout: a LinearLayout with action_delete, action_mark_as_read, ...) and
         * adds it straight to this frame; leaving the mode removes it again. The pill hides meanwhile.
         */
        private void updateMultiSelect() {
            if (glass == null || actionDeleteId == 0) return;
            boolean shown = false;
            for (int index = 0; index < frame.getChildCount() && !shown; index++) {
                View child = frame.getChildAt(index);
                if (child == glass || child == pager || !(child instanceof LinearLayout)) continue;
                if (child.getVisibility() == View.GONE) continue;
                shown = child.findViewById(actionDeleteId) != null
                    && (actionMarkReadId == 0 || child.findViewById(actionMarkReadId) != null);
            }
            int visibility = shown ? View.INVISIBLE : View.VISIBLE;
            if (glass.getVisibility() != visibility) glass.setVisibility(visibility);
        }

        private void scheduleWalk() {
            if (walkPending || glass == null) return;
            walkPending = true;
            glass.post(walk);
        }

        private void walkPages() {
            walkPending = false;
            try {
                if (pager.getHeight() <= 0) return;
                pager.getLocationOnScreen(location);
                int pagerBottom = location[1] + pager.getHeight();
                visit(pager, pagerBottom, overlap(), 0);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "content padding failed", failure);
            }
        }

        private void visit(View view, int pagerBottom, int overlap, int depth) {
            int viewId = view.getId();
            if (viewId != View.NO_ID && isOverlay(viewId)) {
                lift(view, overlap);
                return;
            }
            if (view instanceof ViewStub || view.getVisibility() == View.GONE) return;
            if (view != pager && isScroller(view)) {
                if (reachesBottom(view, pagerBottom)) {
                    ScrollView scroll = view instanceof ScrollView ? (ScrollView) view : null;
                    if (scroll != null && scroll.getChildCount() == 1) pad(scroll.getChildAt(0), overlap);
                    else pad(view, overlap);
                }
                return;
            }
            if (!(view instanceof ViewGroup) || depth > 24) return;
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                visit(group.getChildAt(index), pagerBottom, overlap, depth + 1);
            }
        }

        private boolean isOverlay(int viewId) {
            for (int overlay : overlayIds) {
                if (overlay != 0 && overlay == viewId) return true;
            }
            return false;
        }

        private boolean reachesBottom(View view, int pagerBottom) {
            if (view.getHeight() < pager.getHeight() / 3) return false;
            view.getLocationOnScreen(location);
            return Math.abs(location[1] + view.getHeight() - pagerBottom) <= dp(view, 2);
        }

        private void pad(View view, int overlap) {
            int current = view.getPaddingBottom();
            int[] state = paddedViews.get(view);
            int original = state != null && current == state[1] ? state[0] : current;
            int wanted = original + overlap;
            if (state != null && current == wanted) return;
            paddedViews.put(view, new int[] { original, wanted });
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), wanted);
            if (view instanceof ViewGroup) ((ViewGroup) view).setClipToPadding(false);
        }

        private void lift(View view, int overlap) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (!(params instanceof ViewGroup.MarginLayoutParams)) return;
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            int[] state = liftedViews.get(view);
            int original = state != null && margins.bottomMargin == state[1] ? state[0] : margins.bottomMargin;
            int wanted = original + overlap;
            if (state != null && margins.bottomMargin == wanted) return;
            liftedViews.put(view, new int[] { original, wanted });
            margins.bottomMargin = wanted;
            view.setLayoutParams(margins);
        }
    }

    // ==================== helpers ====================

    private static final Map<Class<?>, Boolean> SCROLLER_CLASSES = new HashMap<>();

    private static boolean isScroller(View view) {
        if (view instanceof AbsListView || view instanceof ScrollView) return true;
        Class<?> type = view.getClass();
        Boolean known = SCROLLER_CLASSES.get(type);
        if (known != null) return known;
        boolean scroller = false;
        for (Class<?> current = type; current != null && current != View.class; current = current.getSuperclass()) {
            String name = current.getName();
            if (name.equals("androidx.recyclerview.widget.RecyclerView")
                    || name.equals("androidx.core.widget.NestedScrollView")) {
                scroller = true;
                break;
            }
        }
        SCROLLER_CLASSES.put(type, scroller);
        return scroller;
    }

    /** The bar colour from the theme attribute ?BottomNav (light, dark and the AMOLED patch's colour). */
    private static void applyTint(LiquidGlassView view, Context context, GlassConfig config, boolean dark) {
        int color = 0;
        boolean resolved = false;
        int attr = resId(context.getResources(), context, "BottomNav", "attr");
        if (attr != 0) {
            TypedValue value = new TypedValue();
            if (context.getTheme().resolveAttribute(attr, value, true)) {
                if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                    color = value.data;
                    resolved = true;
                } else if (value.resourceId != 0) {
                    color = context.getColor(value.resourceId);
                    resolved = true;
                }
            }
        }
        if (!resolved) color = dark ? DARK_BOTTOM_NAV : LIGHT_BOTTOM_NAV;
        int rgb;
        if (!dark && TAG_BLUE_DOCK.equals(view.getTag())) {
            rgb = 0x0068FF;
        } else {
            rgb = dark ? (color & 0x00FFFFFF) : 0x00FFFFFF;
        }
        int lensAlpha = config.tintAlpha(dark);
        int glassAlpha = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? lensAlpha : FLAT_TINT_ALPHA;
        int accent = resolveAccentColor(dark);
        int hairline = TAG_BLUE_DOCK.equals(view.getTag())
            ? withAlpha(accent, dark ? 0x4C : 0x36)
            : withAlpha(accent, dark ? 0x38 : 0x28);
        view.setTints((glassAlpha << 24) | rgb, (FLAT_TINT_ALPHA << 24) | rgb, hairline);
        if (Color.alpha(color) == 0) {
            ZaxorLog.w(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "?BottomNav resolved to a transparent colour");
        }
    }

    private static int baseColor(View frame, Context context) {
        for (View view = frame; view != null; view = view.getParent() instanceof View ? (View) view.getParent() : null) {
            if (view.getBackground() instanceof ColorDrawable) {
                int color = ((ColorDrawable) view.getBackground()).getColor();
                if (Color.alpha(color) == 0xFF) return color;
            }
        }
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.windowBackground, value, true)) {
            if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT
                    && Color.alpha(value.data) == 0xFF) {
                return value.data;
            }
            if (value.resourceId != 0) {
                try {
                    Drawable drawable = context.getDrawable(value.resourceId);
                    if (drawable instanceof ColorDrawable && Color.alpha(((ColorDrawable) drawable).getColor()) == 0xFF) {
                        return ((ColorDrawable) drawable).getColor();
                    }
                } catch (RuntimeException ignored) { }
            }
        }
        return ZaloUi.isDarkMode(context) ? 0xFF1E1E1E : Color.WHITE;
    }

    private static int bottomSpacing(View frame, int fallback) {
        if (!bottomSpacingLookupFailed) {
            try {
                if (bottomSpacingGetter == null) bottomSpacingGetter = frame.getClass().getMethod("getBottomSpacing");
                return (Integer) bottomSpacingGetter.invoke(frame);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                bottomSpacingLookupFailed = true;
                ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG,
                    "MainTabFrameLayout.getBottomSpacing unavailable, using the last inset", failure);
            }
        }
        return Math.max(0, fallback);
    }

    private static View directChild(ViewGroup parent, int childId) {
        if (childId == 0) return null;
        for (int index = 0; index < parent.getChildCount(); index++) {
            View child = parent.getChildAt(index);
            if (child.getId() == childId) return child;
        }
        return null;
    }

    private static int id(View view, String name) {
        Context context = view.getContext();
        return resId(context.getResources(), context, name, "id");
    }

    private static int resId(Resources res, Context context, String name, String defType) {
        String pkg = context.getPackageName();
        int id = res.getIdentifier(name, defType, pkg);
        if (id == 0 && !"com.zing.zalo".equals(pkg)) {
            id = res.getIdentifier(name, defType, "com.zing.zalo");
        }
        return id;
    }

    static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    static float dpf(View view, float value) {
        return value * view.getResources().getDisplayMetrics().density;
    }
}
