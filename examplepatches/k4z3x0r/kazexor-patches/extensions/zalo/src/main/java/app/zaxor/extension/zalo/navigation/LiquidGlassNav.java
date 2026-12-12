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
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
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
import app.zaxor.extension.zalo.settings.ZaxorSettingsPage;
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
    /** Wider floating dock width fraction for opt-in Full-Bleed iOS 26 Floating Glass mode. */
    static final float DOCK_WIDTH_FRACTION_FULL_BLEED = 0.84f;
    /** Below maintab_tip_container's 8dp, so tips and showcases still draw over the pill. */
    private static final int LIGHT_ELEVATION_DP = 5;
    /** Z-lift for floating full-bleed top ActionBar & bottom dock (still below 8dp tip container). */
    private static final float FULL_BLEED_Z_DP = 5f;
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
    static final String TAG_HEADER_AVATAR = "zaxor_header_avatar";
    static final String TAG_DOCK_X0R_BTN = "zaxor_dock_x0r_btn";
    static final int LIGHT_GLASS_BASE_COLOR = 0xFFF2F7FF;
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
        return computeDockWidth(availableWidthPx, sideMarginPx, false);
    }

    /** Pure dock width calculation supporting both compact (75%) and Full-Bleed iOS 26 (84%) modes. */
    public static int computeDockWidth(int availableWidthPx, int sideMarginPx, boolean fullBleed) {
        if (availableWidthPx > sideMarginPx * 2) {
            float fraction = fullBleed ? DOCK_WIDTH_FRACTION_FULL_BLEED : DOCK_WIDTH_FRACTION;
            return Math.min(Math.round(availableWidthPx * fraction), availableWidthPx - sideMarginPx * 2);
        }
        return ViewGroup.LayoutParams.MATCH_PARENT;
    }

    /** Opt-in Full-Bleed Floating Liquid Glass mode: content scrolls live behind top, filter, and bottom glass bars. */
    public static boolean isFullBleedEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true)
            && ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_FULL_BLEED, false);
    }

    /** Opt-in circular self-avatar / monogram badge mounted inside the left edge of the floating search pill. */
    public static boolean isHeaderAvatarEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true)
            && ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_HEADER_AVATAR, false);
    }

    /** Opt-in circular PrismGlass X0R quick-hub jump pill anchored beside the floating bottom dock. */
    public static boolean isDockX0rShortcutEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true)
            && ZaxorPrefs.bool(context, ZaxorPrefs.DOCK_X0R_SHORTCUT, false);
    }

    /** Pure-JVM monogram resolver for the header self-avatar badge. */
    public static String resolveMonogram(String accountOrName) {
        if (accountOrName != null) {
            String trimmed = accountOrName.trim();
            for (int i = 0; i < trimmed.length(); i++) {
                char c = trimmed.charAt(i);
                if (Character.isLetterOrDigit(c)) {
                    return String.valueOf(c).toUpperCase(java.util.Locale.ROOT);
                }
            }
        }
        return "Z";
    }

    /**
     * Returns the measured height (px) of the floating top {@code zalo_action_bar} when {@code anchor}
     * lives inside an active Full-Bleed Floating Liquid Glass screen, or {@code 0} in standard mode.
     */
    public static int topOverlapFor(View anchor) {
        if (anchor == null) return 0;
        for (ViewParent p = anchor.getParent(); p instanceof View; p = p.getParent()) {
            Screen screen = SCREENS.get((View) p);
            if (screen != null) {
                return screen.fullBleed ? screen.actionBarHeight() : 0;
            }
        }
        return 0;
    }

    /** Pure luminous silver-white rim stroke colour for Full-Bleed floating capsules (exposed for unit tests). */
    public static int resolveFullBleedRimStroke(boolean dark) {
        return dark ? 0x96FFFFFF : 0xCCFFFFFF;
    }

    /**
     * Pure crystal-clear blur radius (dp) for the floating bottom navigation dock so scrolling
     * avatars and messages stay recognizably crisp and refractive beneath the glass like real crystal.
     */
    public static float resolveDockBlurDp(int configuredBlurDp) {
        if (configuredBlurDp <= 0) return 0f;
        return Math.min(1.8f, configuredBlurDp * 0.20f);
    }

    /**
     * Pure sculpted edge-refraction depth (dp) for the floating bottom dock: bends light smoothly
     * along the outer sapphire bevel while keeping the central 65% crystal-clear and distortion-free.
     */
    public static float resolveDockRefractDp(int configuredRefractDp) {
        if (configuredRefractDp <= 0) return 0f;
        return Math.min(13.5f, configuredRefractDp * 0.50f);
    }

    /**
     * Pure diamond-prism chromatic dispersion for the floating bottom dock: keeps iridescent edge
     * glints refined and jewel-like without neon yellow/magenta color smearing over text or icons.
     */
    public static float resolveDockDispersion(float configuredDispersion) {
        if (configuredDispersion <= 0f) return 0f;
        return Math.min(0.14f, configuredDispersion * 0.26f);
    }

    /**
     * Pure crystal-clear tint ARGB for the floating bottom navigation dock: ultra-transparent smoked
     * obsidian crystal on dark/AMOLED (~8% alpha) and crystal-clear see-through glass on light (~10–16% alpha).
     */
    public static int resolveDockTintArgb(boolean dark, int configuredAlpha) {
        int clamped = Math.max(0, Math.min(255, configuredAlpha));
        if (dark) {
            int alpha = Math.max(0x0C, Math.min(0x20, Math.round(clamped * 0.30f)));
            return (alpha << 24) | 0x00090D14;
        }
        int alpha = Math.max(0x14, Math.min(0x2A, Math.round(clamped * 0.26f)));
        return (alpha << 24) | 0x00FFFFFF;
    }

    /**
     * Pure crystal blur radius (dp) for auxiliary text-bearing glass capsules (top search bar,
     * inbox filter dock, chat header/composer): silky optical mist (<= 3.4dp) instead of muddy 8dp soup.
     */
    public static float resolveSurfaceCrystalBlurDp(int configuredBlurDp) {
        if (configuredBlurDp <= 0) return 0f;
        return Math.min(3.4f, configuredBlurDp * 0.42f);
    }

    /**
     * Pure sculpted sapphire refraction depth (dp) for auxiliary glass capsules: crisp rim bending
     * while preserving undistorted text legibility across the central reading lane.
     */
    public static float resolveSurfaceCrystalRefractDp(int configuredRefractDp) {
        if (configuredRefractDp <= 0) return 0f;
        return Math.min(14.5f, configuredRefractDp * 0.54f);
    }

    /**
     * Pure diamond-prism dispersion for auxiliary glass capsules (<= 0.16f): refined specular edge
     * iridescence without neon color fringing behind search or chat text.
     */
    public static float resolveSurfaceCrystalDispersion(float configuredDispersion) {
        if (configuredDispersion <= 0f) return 0f;
        return Math.min(0.16f, configuredDispersion * 0.30f);
    }

    /**
     * Pure unified crystal tint ARGB for auxiliary glass capsules (top search bar, filter dock,
     * chat header/composer): clear smoked sapphire obsidian on dark (~11%–21%) and crisp crystal
     * ice glass on light (~20%–33%) so text stays laser-sharp while scrolling content shines through.
     */
    public static int resolveSurfaceCrystalTintArgb(boolean dark, int configuredAlpha, boolean overlay) {
        int clamped = Math.max(0, Math.min(255, configuredAlpha));
        if (overlay) {
            if (dark) {
                int alpha = Math.max(0x38, Math.min(0x58, Math.round(clamped * 0.85f)));
                return (alpha << 24) | 0x000C111A;
            }
            int alpha = Math.max(0x56, Math.min(0x78, Math.round(clamped * 0.92f)));
            return (alpha << 24) | 0x00F8FBFF;
        }
        if (dark) {
            int alpha = Math.max(0x1C, Math.min(0x36, Math.round(clamped * 0.56f)));
            return (alpha << 24) | 0x000B1018;
        }
        int alpha = Math.max(0x32, Math.min(0x54, Math.round(clamped * 0.62f)));
        return (alpha << 24) | 0x00F8FBFF;
    }

    /** Creates the multi-layer diagonal diamond-bevel specular rim drawable for a capsule or circular lens. */
    public static Drawable createCrystalRimDrawable(boolean dark, boolean droplet) {
        return new CrystalGlassRimDrawable(dark, droplet, -1f);
    }

    /** Creates the multi-layer diamond-bevel specular rim drawable with an explicit rounded-rect radius. */
    public static Drawable createCrystalRimDrawable(boolean dark, boolean droplet, float cornerRadiusPx) {
        return new CrystalGlassRimDrawable(dark, droplet, cornerRadiusPx);
    }

    /**
     * Zero-allocation-per-frame sculpted crystal bevel foreground:
     * <ul>
     *   <li>Light-mode razor-thin cool-slate outer perimeter so crystal glass stays defined over white.</li>
     *   <li>Diagonal top-left -> bottom-right multi-stop diamond specular bevel rim.</li>
     *   <li>Feather-light top internal dome gloss crescent + subtle bottom optical bounce.</li>
     *   <li>Precision inner micro-hairline giving thick beveled sapphire glass depth.</li>
     * </ul>
     */
    private static final class CrystalGlassRimDrawable extends Drawable {
        private final boolean dark;
        private final boolean droplet;
        private final float explicitCornerPx;
        private final Paint dropletFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint domePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bouncePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint lightEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outerStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF lightEdgeRect = new RectF();
        private final RectF outerRect = new RectF();
        private final RectF innerRect = new RectF();
        private final RectF clipRect = new RectF();
        private final Path clipPath = new Path();
        private float strokePx = 3f;
        private float innerStrokePx = 1.5f;
        private float lightEdgePx = 1.5f;

        CrystalGlassRimDrawable(boolean dark, boolean droplet, float explicitCornerPx) {
            this.dark = dark;
            this.droplet = droplet;
            this.explicitCornerPx = explicitCornerPx;
            lightEdgePaint.setStyle(Paint.Style.STROKE);
            outerStrokePaint.setStyle(Paint.Style.STROKE);
            innerStrokePaint.setStyle(Paint.Style.STROKE);
        }

        private float resolveRadius(RectF r, float insetReduction) {
            float maxR = Math.max(0f, Math.min(r.width(), r.height()) * 0.5f);
            if (explicitCornerPx > 0f) {
                return Math.max(0f, Math.min(maxR, explicitCornerPx - insetReduction));
            }
            return maxR;
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            float w = bounds.width();
            float h = bounds.height();
            if (w <= 0f || h <= 0f) return;
            // Derive pixel stroke proportionally from capsule height (capped for taller popups).
            float refH = explicitCornerPx > 0f ? Math.min(h, explicitCornerPx * 2.4f) : h;
            float unit = Math.max(1f, Math.min(3.8f, refH / (droplet ? 38f : 52f)));
            lightEdgePx = Math.max(1f, unit * (droplet ? 0.75f : 0.85f));
            strokePx = Math.max(1.5f, unit * (droplet ? 1.20f : 1.45f));
            innerStrokePx = Math.max(0.8f, unit * 0.60f);
            lightEdgePaint.setStrokeWidth(lightEdgePx);
            outerStrokePaint.setStrokeWidth(strokePx);
            innerStrokePaint.setStrokeWidth(innerStrokePx);

            float halfLight = lightEdgePx * 0.5f;
            lightEdgeRect.set(bounds.left + halfLight, bounds.top + halfLight,
                bounds.right - halfLight, bounds.bottom - halfLight);
            float outerInset = dark ? (strokePx * 0.5f) : (lightEdgePx + strokePx * 0.45f);
            outerRect.set(bounds.left + outerInset, bounds.top + outerInset,
                bounds.right - outerInset, bounds.bottom - outerInset);
            float innerInset = outerInset + strokePx * 0.65f + innerStrokePx * 0.65f;
            innerRect.set(bounds.left + innerInset, bounds.top + innerInset,
                bounds.right - innerInset, bounds.bottom - innerInset);
            clipRect.set(bounds.left + outerInset, bounds.top + outerInset,
                bounds.right - outerInset, bounds.bottom - outerInset);
            float clipR = resolveRadius(clipRect, outerInset);
            clipPath.reset();
            clipPath.addRoundRect(clipRect, clipR, clipR, Path.Direction.CW);

            if (!dark) {
                lightEdgePaint.setShader(new LinearGradient(
                    bounds.left, bounds.top, bounds.right, bounds.bottom,
                    droplet
                        ? new int[] { 0x8C3B8BFF, 0x5664A8FF, 0x922979FF }
                        : new int[] { 0x20184688, 0x10184688, 0x24184688 },
                    new float[] { 0f, 0.50f, 1f },
                    Shader.TileMode.CLAMP));
            } else {
                lightEdgePaint.setShader(null);
            }

            int[] rimColors = dark
                ? (droplet
                    ? new int[] { 0xE8FFFFFF, 0x6AD4ECFF, 0x24FFFFFF, 0x58B8DCFF, 0xB2FFFFFF }
                    : new int[] { 0xF2FFFFFF, 0x6AD4ECFF, 0x22FFFFFF, 0x52CBE4FF, 0xB8FFFFFF })
                : (droplet
                    ? new int[] { 0xFAFFFFFF, 0x9AD8ECFF, 0x5674B4FF, 0x8CE0F2FF, 0xF0FFFFFF }
                    : new int[] { 0xFCFFFFFF, 0x90DCEEFF, 0x2E8EB8E6, 0x80E0F0FF, 0xEEFFFFFF });
            outerStrokePaint.setShader(new LinearGradient(
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                rimColors,
                new float[] { 0f, 0.22f, 0.50f, 0.78f, 1f },
                Shader.TileMode.CLAMP));

            innerStrokePaint.setShader(new LinearGradient(
                bounds.left, bounds.top, bounds.left, bounds.bottom,
                dark ? new int[] { 0x30FFFFFF, 0x05FFFFFF, 0x1CFFFFFF }
                     : new int[] { 0x66FFFFFF, 0x10FFFFFF, 0x2EFFFFFF },
                new float[] { 0f, 0.50f, 1f },
                Shader.TileMode.CLAMP));

            if (!dark && droplet) {
                dropletFillPaint.setShader(new LinearGradient(
                    bounds.left, bounds.top, bounds.right, bounds.bottom,
                    new int[] { 0x180070FF, 0x0A3898FF, 0x160068FF },
                    new float[] { 0f, 0.50f, 1f },
                    Shader.TileMode.CLAMP));
            } else {
                dropletFillPaint.setShader(null);
            }

            domePaint.setShader(new LinearGradient(
                bounds.left, bounds.top, bounds.left, bounds.top + h * 0.26f,
                dark ? new int[] { droplet ? 0x1EFFFFFF : 0x1AFFFFFF, 0x06FFFFFF, 0x00FFFFFF }
                     : (droplet
                         ? new int[] { 0x28FFFFFF, 0x10007AFF, 0x00FFFFFF }
                         : new int[] { 0x26FFFFFF, 0x0AFFFFFF, 0x00FFFFFF }),
                new float[] { 0f, 0.45f, 1f },
                Shader.TileMode.CLAMP));

            bouncePaint.setShader(new LinearGradient(
                bounds.left, bounds.bottom - h * 0.20f, bounds.left, bounds.bottom,
                dark ? new int[] { 0x00FFFFFF, droplet ? 0x10D0E8FF : 0x14D0E8FF }
                     : new int[] { 0x00FFFFFF, 0x169CC0EA },
                null,
                Shader.TileMode.CLAMP));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            int save = canvas.save();
            canvas.clipPath(clipPath);
            if (!dark && droplet && dropletFillPaint.getShader() != null) {
                canvas.drawRect(clipRect, dropletFillPaint);
            }
            canvas.drawRect(clipRect.left, clipRect.top, clipRect.right, clipRect.top + clipRect.height() * 0.26f, domePaint);
            canvas.drawRect(clipRect.left, clipRect.bottom - clipRect.height() * 0.20f, clipRect.right, clipRect.bottom, bouncePaint);
            canvas.restoreToCount(save);

            if (!dark) {
                float lightR = resolveRadius(lightEdgeRect, lightEdgePx * 0.5f);
                canvas.drawRoundRect(lightEdgeRect, lightR, lightR, lightEdgePaint);
            }
            float outerR = resolveRadius(outerRect, dark ? (strokePx * 0.5f) : (lightEdgePx + strokePx * 0.45f));
            canvas.drawRoundRect(outerRect, outerR, outerR, outerStrokePaint);
            if (innerRect.width() > 2f && innerRect.height() > 2f) {
                float innerR = resolveRadius(innerRect, strokePx + innerStrokePx);
                canvas.drawRoundRect(innerRect, innerR, innerR, innerStrokePaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            domePaint.setAlpha(alpha);
            bouncePaint.setAlpha(alpha);
            lightEdgePaint.setAlpha(alpha);
            outerStrokePaint.setAlpha(alpha);
            innerStrokePaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            outerStrokePaint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Registers a floating header/button/strip glass view so live config changes update it in place. */
    public static void registerHeader(LiquidGlassView view) {
        if (view == null) return;
        HEADERS.put(view, Boolean.TRUE);
        applyHeaderLook(view, GlassConfig.fromPrefs(view.getContext()));
    }

    /** Applies unified Crystal Prism optics + diamond-bevel rim to an auxiliary header/search/button glass view. */
    private static void applyHeaderLook(LiquidGlassView view, GlassConfig config) {
        Context context = view.getContext();
        boolean dark = ZaloUi.isDarkMode(context, view);
        boolean fullBleed = isFullBleedEnabled(context);
        boolean softBlur = ChatScreenGlass.isSoftBlurEnabled(context);
        applyCrystalSurfaceLook(view, context, config, dark, softBlur, false);
        view.setBackdropBaseColor(dark
            ? (fullBleed ? 0xFF0E1218 : DARK_GLASS_BASE_COLOR)
            : LIGHT_GLASS_BASE_COLOR);
        // Critical Z-order invariant: header/search/button underlays sit at child index 0 behind
        // sibling text & icons (elevation = 0dp). Never raise underlay elevation > 0 or Android
        // will draw the glass lens ON TOP OF the search text, QR, and '+' icons.
        view.setElevation(0f);
        if (softBlur) return;

        boolean droplet = !TAG_SEARCH_GLASS.equals(view.getTag());
        view.setLensHairline(false);
        view.setForeground(createCrystalRimDrawable(dark, droplet));
    }

    /**
     * Applies the user's current Liquid Glass look and unified Crystal Prism optics to an auxiliary
     * overlay (such as the conversation long-press menu) when Liquid Glass is enabled.
     */
    public static void styleOverlay(LiquidGlassView view) {
        if (view == null) return;
        try {
            Context context = view.getContext();
            boolean dark = ZaloUi.isDarkMode(context, view);
            boolean softBlur = ChatScreenGlass.isSoftBlurEnabled(context);
            GlassConfig config = GlassConfig.fromPrefs(context);
            applyCrystalSurfaceLook(view, context, config, dark, softBlur, true);
            view.setElevation(dp(view, 6));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                view.setOutlineAmbientShadowColor(dark ? 0x60000000 : 0x20102038);
                view.setOutlineSpotShadowColor(dark ? 0x84000000 : 0x38102038);
            }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CONVERSATION_GLASS_MENU, TAG, "overlay glass styling failed", failure);
        }
    }

    /**
     * Applies unified Crystal Prism Glass configuration to an auxiliary bar surface
     * (Chat header/composer, Global Search bar, or Inbox Filter bar), honoring Soft Blur mode.
     */
    public static void styleSurface(LiquidGlassView view, Context context, boolean dark, boolean softBlur) {
        if (view == null || context == null) return;
        try {
            GlassConfig config = GlassConfig.fromPrefs(context);
            applyCrystalSurfaceLook(view, context, config, dark, softBlur, false);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "surface glass styling failed", failure);
        }
    }

    /** Shared Crystal Prism Glass optics unifying search bar, filter dock, chat bars & menus with the bottom dock. */
    private static void applyCrystalSurfaceLook(
            LiquidGlassView view, Context themed, GlassConfig config, boolean dark, boolean softBlur, boolean overlay) {
        if (softBlur) {
            applySoftBlurLook(view, themed, config, dark);
            float mist = Math.max(3.0f, resolveSurfaceCrystalBlurDp(config.blurDp) * 1.35f);
            view.setBlurRadius(dpf(view, mist));
            int softTint = resolveSurfaceCrystalTintArgb(dark, config.tintAlpha(dark), overlay);
            int flatFallback = (FLAT_TINT_ALPHA << 24) | (dark ? 0x00101520 : 0x00F8FBFF);
            view.setTints(softTint, flatFallback, dark ? 0x58FFFFFF : 0x2E12243D);
            view.setLensHairline(false);
            return;
        }
        applyPrismLook(view, themed, config, dark);
        float blurDp = overlay
            ? Math.max(3.8f, resolveSurfaceCrystalBlurDp(config.blurDp) * 1.25f)
            : resolveSurfaceCrystalBlurDp(config.blurDp);
        view.setBlurRadius(dpf(view, blurDp));
        view.setLens(
            dpf(view, 14f),
            dpf(view, resolveSurfaceCrystalRefractDp(config.refractDp)),
            1.85f,
            resolveSurfaceCrystalDispersion(config.dispersionValue())
        );
        view.setSaturation(142f);
        view.setSpecular(1.14f);
        int crystalTint = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            ? resolveSurfaceCrystalTintArgb(dark, config.tintAlpha(dark), overlay)
            : ((FLAT_TINT_ALPHA << 24) | (dark ? 0x00101520 : 0x00F8FBFF));
        int flatFallback = (FLAT_TINT_ALPHA << 24) | (dark ? 0x00101520 : 0x00F8FBFF);
        view.setTints(crystalTint, flatFallback, dark ? 0x72FFFFFF : 0x3312243D);
        view.setLensHairline(false);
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

        /** Look presets: Clear, Balanced, Frosted, iOS 27.3 RC, iOS 26 Float; {blur, refract, tintLight, tintDark, dispersion}. */
        public static final int PRESET_CLEAR = 0;
        public static final int PRESET_BALANCED = 1;
        public static final int PRESET_FROSTED = 2;
        public static final int PRESET_IOS27_RC = 3;
        public static final int PRESET_IOS26_FLOATING = 4;
        private static final int[][] PRESETS = {
            { 0, 18, 24, 18, 60 },
            { 2, 14, 38, 28, 44 },
            { 6, 6, 65, 55, 15 },
            { DEFAULT_BLUR_DP, DEFAULT_REFRACT_DP, DEFAULT_TINT_LIGHT, DEFAULT_TINT_DARK, DEFAULT_DISPERSION },
            { 3, 20, 44, 24, 85 },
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

    /** Applies dock-specific Crystal Prism Glass styling: ultra-clear translucency, refined sapphire lens & diamond bevel rim. */
    static void applyDockLook(LiquidGlassView view, Context themed, GlassConfig config, boolean dark) {
        boolean softBlur = ChatScreenGlass.isSoftBlurEnabled(themed);
        if (softBlur) {
            applySoftBlurLook(view, themed, config, dark);
            view.setBlurRadius(dpf(view, Math.max(2.2f, resolveDockBlurDp(config.blurDp) * 1.35f)));
            int softGlass = resolveDockTintArgb(dark, config.tintAlpha(dark));
            int softRgb = softGlass & 0x00FFFFFF;
            view.setTints(softGlass, (FLAT_TINT_ALPHA << 24) | softRgb, dark ? 0x66FFFFFF : 0x3312243D);
            view.setLensHairline(false);
            view.setForeground(createCrystalRimDrawable(dark, false));
            view.setElevation(dp(view, LIGHT_ELEVATION_DP));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                view.setOutlineAmbientShadowColor(dark ? 0x52000000 : 0x18102038);
                view.setOutlineSpotShadowColor(dark ? 0x76000000 : 0x30102038);
            }
            return;
        }
        applyDockPrismLook(view, themed, config, dark);
    }

    /** Applies full Crystal Prism Glass dock look (also used by Customize dialog live preview). */
    static void applyDockPrismLook(LiquidGlassView view, Context themed, GlassConfig config, boolean dark) {
        applyPrismLook(view, themed, config, dark);
        // Crystal-clear optical mist + refined sapphire edge bend (no neon smear, zero milky wash).
        view.setBlurRadius(dpf(view, resolveDockBlurDp(config.blurDp)));
        view.setLens(
            dpf(view, 15.5f),
            dpf(view, resolveDockRefractDp(config.refractDp)),
            1.65f,
            resolveDockDispersion(config.dispersionValue())
        );
        view.setSaturation(152f);
        view.setSpecular(1.22f);
        int crystalGlass = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            ? resolveDockTintArgb(dark, config.tintAlpha(dark))
            : ((FLAT_TINT_ALPHA << 24) | (dark ? 0x0010141C : 0x00FFFFFF));
        int flatFallback = (FLAT_TINT_ALPHA << 24) | (dark ? 0x0010141C : 0x00FFFFFF);
        view.setTints(crystalGlass, flatFallback, dark ? 0x7AFFFFFF : 0x24184688);
        view.setLensHairline(false);
        view.setForeground(createCrystalRimDrawable(dark, false));
        view.setElevation(dp(view, LIGHT_ELEVATION_DP));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.setOutlineAmbientShadowColor(dark ? 0x55000000 : 0x160C2854);
            view.setOutlineSpotShadowColor(dark ? 0x78000000 : 0x2C0C2854);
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
            boolean fullBleed = isFullBleedEnabled(context);
            if (fullBleed) {
                actionBar.setElevation(0f);
                actionBar.setTranslationZ(dpf(actionBar, FULL_BLEED_Z_DP));
            }
            View cur = search;
            while (cur != null && cur != actionBar) {
                cur.setBackground(null);
                if (cur instanceof ViewGroup) cur.setForeground(null);
                cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            }

            boolean dark = ZaloUi.isDarkMode(context, actionBar);
            int iconColor = (fullBleed && dark) ? 0xFFF4F7FC : resolveAccentColor(dark);
            tintSearchControls(actionBar, iconColor,
                dark ? 0xFFF4F7FC : LIGHT_HEADER_INK,
                dark ? 0xFFC5D0E0 : LIGHT_HEADER_HINT);
            registerHeader(glass);
            installHeaderAvatarIfEnabled(actionBar, search, glass, dark);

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
                        View avatarBadge = hostBar.findViewWithTag(TAG_HEADER_AVATAR);
                        if (avatarBadge != null && avatarBadge.getHeight() > 0) {
                            float avDy = targetCenterY - (avatarBadge.getTop() + avatarBadge.getHeight() / 2f);
                            if (Math.abs(avatarBadge.getTranslationY() - avDy) >= 0.5f) {
                                avatarBadge.setTranslationY(avDy);
                            }
                        }
                    }
                }
                if (hostBar.hasWindowFocus()) {
                    applySearchStatusBar(hostBar);
                }
                boolean isDark = ZaloUi.isDarkMode(search.getContext(), search);
                if (isFullBleedEnabled(search.getContext()) && isDark) {
                    ensureWhiteSearchIcons(hostBar);
                } else {
                    ensureAccentSearchIcons(hostBar, isDark);
                }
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

    private static final ColorFilter WHITE_ICON_FILTER =
        new PorterDuffColorFilter(0xFFF4F7FC, PorterDuff.Mode.SRC_IN);

    static void ensureWhiteSearchIcons(View view) {
        if (view == null || view instanceof LiquidGlassView) return;
        if (view instanceof ImageView && !isProtectedBadgeOrAvatar(view)) {
            ImageView iv = (ImageView) view;
            if (iv.getColorFilter() != WHITE_ICON_FILTER) {
                iv.setColorFilter(WHITE_ICON_FILTER);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ensureWhiteSearchIcons(vg.getChildAt(i));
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

    private static void installHeaderAvatarIfEnabled(ViewGroup actionBar, View search, LiquidGlassView glass, boolean dark) {
        if (actionBar == null || search == null) return;
        Context context = search.getContext();
        if (!isHeaderAvatarEnabled(context)) return;
        if (actionBar.findViewWithTag(TAG_HEADER_AVATAR) != null) return;
        try {
            int size = dp(search, 28);
            TextView badge = new TextView(context);
            badge.setTag(TAG_HEADER_AVATAR);
            badge.setText(resolveMonogram(ZaloEnv.currentAccount(Patch.LIQUID_GLASS_NAVIGATION_BAR)));
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setGravity(Gravity.CENTER);
            badge.setTextColor(0xFFFFFFFF);
            int accent = resolveAccentColor(dark);
            GradientDrawable circle = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { 0xFF000000 | (accent & 0x00FFFFFF), dark ? 0xFF2858B8 : 0xFF3A8BFF });
            circle.setShape(GradientDrawable.OVAL);
            circle.setStroke(Math.max(1, dp(search, 1)), dark ? 0xAAFFFFFF : 0xDDFFFFFF);
            badge.setBackground(circle);
            badge.setElevation(dpf(search, 2f));
            badge.setClickable(true);
            badge.setFocusable(true);
            badge.setContentDescription("Zalo X0R Hub");
            badge.setOnClickListener(v -> ZaxorSettingsPage.openQuickHub(v.getContext()));

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                size, size, Gravity.CENTER_VERTICAL | Gravity.START);
            lp.leftMargin = dp(search, 14);
            actionBar.addView(badge, lp);
            int extraLeft = dp(search, 34);
            if (search.getPaddingLeft() < extraLeft) {
                search.setPadding(extraLeft, search.getPaddingTop(), search.getPaddingRight(), search.getPaddingBottom());
            }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "header avatar mount failed", failure);
        }
    }

    private static boolean isProtectedBadgeOrAvatar(View view) {
        Object tag = view.getTag();
        if (TAG_HEADER_AVATAR.equals(tag) || TAG_DOCK_X0R_BTN.equals(tag)) {
            return true;
        }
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
                    // The circular LiquidGlassView behind the button renders the unified diamond-bevel
                    // CrystalGlassRimDrawable; keep a subtle accent glow only on emphasized '+' slots.
                    if (accentEmphasis && !isFullBleedEnabled(button.getContext())) {
                        boolean dark = ZaloUi.isDarkMode(button.getContext(), button);
                        int accent = resolveAccentColor(dark);
                        GradientDrawable glow = new GradientDrawable(
                            GradientDrawable.Orientation.TOP_BOTTOM,
                            dark
                                ? new int[] { withAlpha(accent, 0x26), withAlpha(accent, 0x0E) }
                                : new int[] { withAlpha(accent, 0x1A), withAlpha(accent, 0x0A) });
                        glow.setShape(GradientDrawable.OVAL);
                        LayerDrawable layer = new LayerDrawable(new Drawable[] { glow });
                        layer.setLayerSize(0, diameter, diameter);
                        layer.setLayerGravity(0, Gravity.CENTER);
                        button.setForeground(layer);
                    } else {
                        button.setForeground(null);
                    }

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
            if (ChatScreenGlass.isChatScreenGlassEnabled(root.getContext()) || screen.fullBleed) {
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
     * MainTabFrameLayout.onLayout, where {@code pager} would normally be shifted down by
     * {@code actionBarHeight}. In opt-in Full-Bleed Floating Glass mode, keep {@code pager} at
     * {@code top} (y = 0) so conversations scroll live behind all three floating glass capsules.
     */
    public static int pagerTop(View frame, int top, int actionBarHeight) {
        Screen screen = SCREENS.get(frame);
        if (screen == null) return top + actionBarHeight;
        if (actionBarHeight > 0) screen.lastActionBarHeight = actionBarHeight;
        return screen.fullBleed ? top : top + actionBarHeight;
    }

    /**
     * MainTabFrameLayout.onMeasure, before the pager's height spec is made. {@code height} is the
     * original "frame - action bar - bar height - bottom spacing"; a wrapped screen gets the bar
     * height and bottom spacing back, and in Full-Bleed mode also reclaims the top action bar
     * height so the pager fills the entire frame top-to-bottom.
     */
    public static int pagerHeight(View frame, int height) {
        Screen screen = SCREENS.get(frame);
        if (screen == null) return height;
        if (screen.fullBleed) {
            int fullHeight = frame.getMeasuredHeight();
            if (fullHeight > 0) return fullHeight;
            return height + screen.nativeBarHeight + bottomSpacing(frame, screen.inset) + screen.actionBarHeight();
        }
        return height + screen.nativeBarHeight + bottomSpacing(frame, screen.inset);
    }

    // ==================== screen state ====================

    private static final class Screen implements ViewTreeObserver.OnGlobalLayoutListener {
        private final ViewGroup frame;
        private final View tab;
        private final View pager;
        private final View actionBar;
        private final boolean fullBleed;
        private final int nativeBarHeight;
        private final int barHeight;
        private final int sideMargin;
        private final int bottomGap;
        private final int actionDeleteId;
        private final int actionMarkReadId;
        private final int[] overlayIds;
        private LiquidGlassView glass;
        private LiquidGlassView dockX0rPill;
        private GlassTabIndicator indicator;
        private int inset;
        private int lastActionBarHeight;
        private boolean walkPending;
        private ViewTreeObserver observer;

        private final Map<View, int[]> paddedViews = new WeakHashMap<>();
        private final Map<View, int[]> topPaddedViews = new WeakHashMap<>();
        private final Map<View, int[]> liftedViews = new WeakHashMap<>();
        private final int[] location = new int[2];
        private final Runnable walk = this::walkPages;

        Screen(ViewGroup frame, View tab, View pager) {
            this.frame = frame;
            this.tab = tab;
            this.pager = pager;
            this.actionBar = directChild(frame, id(frame, "zalo_action_bar"));
            this.fullBleed = isFullBleedEnabled(frame.getContext());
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

        int actionBarHeight() {
            if (actionBar != null && actionBar.getVisibility() != View.GONE) {
                int h = actionBar.getHeight();
                if (h > 0) return h;
                int mh = actionBar.getMeasuredHeight();
                if (mh > 0) return mh;
            }
            return Math.max(0, lastActionBarHeight);
        }

        private int dockWidth() {
            int avail = frame.getWidth() - frame.getPaddingLeft() - frame.getPaddingRight();
            return computeDockWidth(avail, sideMargin, fullBleed);
        }

        void install() {
            Context context = frame.getContext();
            LiquidGlassView view = new LiquidGlassView(context);
            view.setTag(TAG_BLUE_DOCK);
            view.setElevation(0f);
            if (fullBleed) {
                view.setTranslationZ(dpf(frame, FULL_BLEED_Z_DP));
                if (actionBar != null) {
                    actionBar.setElevation(0f);
                    actionBar.setTranslationZ(dpf(frame, FULL_BLEED_Z_DP));
                }
                frame.setClipChildren(false);
                frame.setClipToPadding(false);
            }
            view.setCornerRadius(barHeight / 2f);
            view.setBackdropSource(pager);
            int base = baseColor(frame, tab.getContext());
            view.setBackdropBaseColor(base);
            view.setDynamicBackground(true);
            boolean dark = ZaloUi.isDarkMode(tab.getContext());
            GlassConfig config = GlassConfig.fromPrefs(context);
            applyDockLook(view, tab.getContext(), config, dark);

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
            installDockX0rShortcutIfEnabled(context, dark);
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

        private void installDockX0rShortcutIfEnabled(Context context, boolean dark) {
            if (!isDockX0rShortcutEnabled(context)) return;
            if (frame.findViewWithTag(TAG_DOCK_X0R_BTN) != null) return;
            try {
                int size = dp(frame, 42);
                LiquidGlassView pill = new LiquidGlassView(context);
                pill.setTag(TAG_DOCK_X0R_BTN);
                pill.setCornerRadius(size / 2f);
                pill.setBackdropSource(pager);
                pill.setBackdropBaseColor(baseColor(frame, tab.getContext()));
                pill.setDynamicBackground(true);
                pill.setElevation(0f);
                if (fullBleed) pill.setTranslationZ(dpf(frame, FULL_BLEED_Z_DP));
                pill.setClickable(true);
                pill.setFocusable(true);
                pill.setContentDescription("Zalo X0R");

                TextView label = new TextView(context);
                label.setTag(TAG_DOCK_X0R_BTN);
                label.setText("X0R");
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                label.setTypeface(Typeface.DEFAULT_BOLD);
                label.setGravity(Gravity.CENTER);
                label.setTextColor(dark ? 0xFFF2F6FF : resolveAccentColor(false));
                pill.addView(label, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                pill.setOnClickListener(v -> ZaxorSettingsPage.openQuickHub(v.getContext()));

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    size, size, Gravity.BOTTOM | Gravity.END);
                lp.rightMargin = dp(frame, 12);
                lp.bottomMargin = bottomGap + dp(frame, 5);
                frame.addView(pill, lp);
                registerHeader(pill);
                dockX0rPill = pill;
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "dock X0R shortcut failed", failure);
            }
        }

        /** Live update from the customize dialog. */
        void applyConfig(GlassConfig config) {
            if (glass == null) return;
            boolean dark = ZaloUi.isDarkMode(tab.getContext());
            applyDockLook(glass, tab.getContext(), config, dark);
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
            if (dockX0rPill != null && dockX0rPill.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams dm = (ViewGroup.MarginLayoutParams) dockX0rPill.getLayoutParams();
                int dockBottom = Math.max(0, bottomInset) + bottomGap + dp(frame, 5);
                if (dm.bottomMargin != dockBottom) {
                    dm.bottomMargin = dockBottom;
                    dockX0rPill.setLayoutParams(dm);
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
            if (dockX0rPill != null && dockX0rPill.getVisibility() != visibility) {
                dockX0rPill.setVisibility(visibility);
            }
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
                int pagerTop = location[1];
                int pagerBottom = pagerTop + pager.getHeight();
                int topOverlap = fullBleed ? actionBarHeight() : 0;
                visit(pager, pagerTop, pagerBottom, overlap(), topOverlap, 0);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "content padding failed", failure);
            }
        }

        private void visit(View view, int pagerTop, int pagerBottom, int overlap, int topOverlap, int depth) {
            int viewId = view.getId();
            if (viewId != View.NO_ID && isOverlay(viewId)) {
                lift(view, overlap);
                return;
            }
            if (view instanceof ViewStub || view.getVisibility() == View.GONE) return;
            if (view != pager && isScroller(view)) {
                ScrollView scroll = view instanceof ScrollView ? (ScrollView) view : null;
                View target = (scroll != null && scroll.getChildCount() == 1) ? scroll.getChildAt(0) : view;
                if (reachesBottom(view, pagerBottom)) {
                    pad(target, overlap);
                }
                if (topOverlap > 0 && reachesTop(view, pagerTop) && !hasVisibleInboxDock(view)) {
                    padTop(target, topOverlap);
                }
                return;
            }
            if (!(view instanceof ViewGroup) || depth > 24) return;
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                visit(group.getChildAt(index), pagerTop, pagerBottom, overlap, topOverlap, depth + 1);
            }
        }

        private boolean reachesTop(View view, int pagerTop) {
            if (view.getHeight() < pager.getHeight() / 3) return false;
            view.getLocationOnScreen(location);
            return Math.abs(location[1] - pagerTop) <= dp(view, 4);
        }

        private boolean hasVisibleInboxDock(View scroller) {
            ViewParent p = scroller.getParent();
            for (int up = 0; up < 3 && p instanceof ViewGroup; up++, p = p.getParent()) {
                View dock = ((ViewGroup) p).findViewWithTag("zaxor-inbox-filter-bar");
                if (dock != null && dock.getVisibility() == View.VISIBLE) {
                    return true;
                }
            }
            return false;
        }

        private void padTop(View view, int topOverlap) {
            int current = view.getPaddingTop();
            int[] state = topPaddedViews.get(view);
            int original = state != null && current == state[1] ? state[0] : current;
            int wanted = original + topOverlap;
            if (state != null && current == wanted) return;
            topPaddedViews.put(view, new int[] { original, wanted });
            view.setPadding(view.getPaddingLeft(), wanted, view.getPaddingRight(), view.getPaddingBottom());
            if (view instanceof ViewGroup) ((ViewGroup) view).setClipToPadding(false);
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
        boolean fullBleed = isFullBleedEnabled(context);
        int rgb;
        if (fullBleed && dark) {
            // Smoked charcoal glass matching iOS 26 dark translucent floating capsules.
            rgb = 0x12161E;
        } else if (!dark && TAG_BLUE_DOCK.equals(view.getTag())) {
            rgb = fullBleed ? 0x00FFFFFF : 0x0068FF;
        } else {
            rgb = dark ? (color & 0x00FFFFFF) : 0x00FFFFFF;
        }
        int lensAlpha = config.tintAlpha(dark);
        int glassAlpha = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? lensAlpha : FLAT_TINT_ALPHA;
        int accent = resolveAccentColor(dark);
        int hairline = fullBleed
            ? (dark ? 0x8CFFFFFF : 0xA8FFFFFF)
            : (TAG_BLUE_DOCK.equals(view.getTag())
                ? withAlpha(accent, dark ? 0x4C : 0x36)
                : withAlpha(accent, dark ? 0x38 : 0x28));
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
