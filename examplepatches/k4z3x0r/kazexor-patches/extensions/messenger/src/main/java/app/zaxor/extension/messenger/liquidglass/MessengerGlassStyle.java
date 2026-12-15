/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger.liquidglass;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;

/**
 * Pure optical configuration & iOS 27.3 RC Liquid Glass style engine for Messenger X0R.
 *
 * <p>Provides 5 tuned presets ({@link #STYLE_IOS27_RC} flagship default, {@link #STYLE_CLEAR},
 * {@link #STYLE_BALANCED}, {@link #STYLE_FROSTED}, {@link #STYLE_SOFT_BLUR}), pure geometry
 * helpers for unit testing, live {@link MessengerLiquidGlassView} styling, rich multi-layer
 * specular fallback drawables for API 26–30 / non-overlay containers, and transparent status bar
 * synchronization.
 */
public final class MessengerGlassStyle {
    private MessengerGlassStyle() { }

    public static final String STYLE_IOS27_RC = "ios27_rc";
    public static final String STYLE_CLEAR = "clear";
    public static final String STYLE_BALANCED = "balanced";
    public static final String STYLE_FROSTED = "frosted";
    public static final String STYLE_SOFT_BLUR = "soft_blur";

    public static final String[] ALL_STYLES = {
            STYLE_IOS27_RC,
            STYLE_CLEAR,
            STYLE_BALANCED,
            STYLE_FROSTED,
            STYLE_SOFT_BLUR,
    };

    public static final float DOCK_WIDTH_FRACTION = 0.82f;
    private static final float LENS_BEVEL_DP = 18f;
    private static final float LENS_FALLOFF = 1.5f;

    /** Immutable optical specification for one Messenger Liquid Glass preset. */
    public static final class PresetSpec {
        public final String id;
        public final int blurDp;
        public final int refractDp;
        public final int tintLightAlpha;
        public final int tintDarkAlpha;
        public final float dispersion;
        public final float saturation;
        public final boolean blurOnly;

        PresetSpec(String id, int blurDp, int refractDp, int tintLightAlpha, int tintDarkAlpha,
                   float dispersion, float saturation, boolean blurOnly) {
            this.id = id;
            this.blurDp = blurDp;
            this.refractDp = refractDp;
            this.tintLightAlpha = tintLightAlpha;
            this.tintDarkAlpha = tintDarkAlpha;
            this.dispersion = dispersion;
            this.saturation = saturation;
            this.blurOnly = blurOnly;
        }
    }

    private static final PresetSpec SPEC_IOS27_RC =
            new PresetSpec(STYLE_IOS27_RC, 3, 26, 0x26, 0x20, 0.55f, 170f, false);
    private static final PresetSpec SPEC_CLEAR =
            new PresetSpec(STYLE_CLEAR, 0, 22, 0x1A, 0x16, 0.35f, 170f, false);
    private static final PresetSpec SPEC_BALANCED =
            new PresetSpec(STYLE_BALANCED, 2, 14, 0x61, 0x48, 0.22f, 155f, false);
    private static final PresetSpec SPEC_FROSTED =
            new PresetSpec(STYLE_FROSTED, 6, 6, 0xA6, 0x8C, 0.075f, 135f, false);
    private static final PresetSpec SPEC_SOFT_BLUR =
            new PresetSpec(STYLE_SOFT_BLUR, 4, 0, 0x80, 0x80, 0f, 100f, true);

    /** Normalizes any persisted string into a supported preset ID, defaulting to iOS 27.3 RC. */
    public static String normalizeStyle(String raw) {
        if (STYLE_CLEAR.equals(raw)
                || STYLE_BALANCED.equals(raw)
                || STYLE_FROSTED.equals(raw)
                || STYLE_SOFT_BLUR.equals(raw)
                || STYLE_IOS27_RC.equals(raw)) {
            return raw;
        }
        return STYLE_IOS27_RC;
    }

    /** Returns the optical preset specification for {@code styleId}. */
    public static PresetSpec specFor(String styleId) {
        String id = normalizeStyle(styleId);
        if (STYLE_CLEAR.equals(id)) return SPEC_CLEAR;
        if (STYLE_BALANCED.equals(id)) return SPEC_BALANCED;
        if (STYLE_FROSTED.equals(id)) return SPEC_FROSTED;
        if (STYLE_SOFT_BLUR.equals(id)) return SPEC_SOFT_BLUR;
        return SPEC_IOS27_RC;
    }

    /** Localized human-readable preset name (pure Vietnamese or English). */
    public static String displayName(String styleId, boolean vietnamese) {
        String id = normalizeStyle(styleId);
        if (STYLE_IOS27_RC.equals(id)) return "iOS 27.3 RC";
        if (STYLE_CLEAR.equals(id)) return vietnamese ? "Trong suốt" : "Clear";
        if (STYLE_BALANCED.equals(id)) return vietnamese ? "Cân bằng" : "Balanced";
        if (STYLE_FROSTED.equals(id)) return vietnamese ? "Kính mờ" : "Frosted";
        return vietnamese ? "Mờ dịu" : "Soft Blur";
    }

    /** Pure floating dock width calculation (clamped to side margins, exposed for unit tests). */
    public static int computeDockWidth(int availableWidthPx, int sideMarginPx) {
        if (availableWidthPx > sideMarginPx * 2) {
            return Math.min(Math.round(availableWidthPx * DOCK_WIDTH_FRACTION), availableWidthPx - sideMarginPx * 2);
        }
        return ViewGroup.LayoutParams.MATCH_PARENT;
    }

    /** Pure GPU-backdrop tint ARGB for API 31+ glass surfaces. */
    public static int resolveGlassTint(PresetSpec spec, boolean dark) {
        PresetSpec s = spec != null ? spec : SPEC_IOS27_RC;
        int alpha = dark ? s.tintDarkAlpha : s.tintLightAlpha;
        int rgb = dark ? (s.blurOnly ? 0x1D222B : 0x1A202C) : 0xFFFFFF;
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    /** Pure API 26–30 / fallback crystal-clear translucent fill ARGB with preserved contrast. */
    public static int resolveFlatTint(PresetSpec spec, boolean dark) {
        PresetSpec s = spec != null ? spec : SPEC_IOS27_RC;
        int baseAlpha = dark
                ? (s.blurOnly ? 0xCC : Math.min(0xA8, 0x58 + (s.tintDarkAlpha / 2)))
                : (s.blurOnly ? 0xD4 : Math.min(0xB8, 0x68 + (s.tintLightAlpha / 2)));
        int rgb = dark ? 0x121824 : 0xF8FBFF;
        return ((baseAlpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    /** Pure crisp 1dp specular hairline stroke ARGB. */
    public static int resolveHairline(PresetSpec spec, boolean dark) {
        PresetSpec s = spec != null ? spec : SPEC_IOS27_RC;
        if (s.blurOnly) {
            return dark ? 0x55FFFFFF : 0x4225374D;
        }
        return dark ? 0x78FFFFFF : 0x6625374D;
    }

    /** Theme-aligned opaque base fill behind backdrop captures to eliminate black edge seams. */
    public static int resolveBackdropBaseColor(boolean dark) {
        return dark ? 0xFF0E1117 : 0xFFFFFFFF;
    }

    /** Applies the selected iOS 27.3 RC optical preset directly to a live {@link MessengerLiquidGlassView}. */
    public static void applyStyle(
            MessengerLiquidGlassView view,
            Context context,
            String styleId,
            boolean dark,
            boolean floatingPill
    ) {
        if (view == null || context == null) return;
        float density = context.getResources().getDisplayMetrics().density;
        PresetSpec spec = specFor(styleId);
        view.setBlurOnly(spec.blurOnly);
        view.setAdaptiveLens(false);
        view.setPressEffect(!spec.blurOnly && floatingPill);
        view.setBlurRadius(spec.blurDp * density);
        if (spec.blurOnly) {
            view.setLens(0f, 0f, LENS_FALLOFF, 0f);
            view.setSaturation(100f);
            view.setSpecular(0f);
        } else {
            view.setLens(LENS_BEVEL_DP * density, spec.refractDp * density, LENS_FALLOFF, spec.dispersion);
            view.setSaturation(spec.saturation);
            view.setSpecular(1f);
        }
        view.setTints(resolveGlassTint(spec, dark), resolveFlatTint(spec, dark), resolveHairline(spec, dark));
        view.setBackdropBaseColor(resolveBackdropBaseColor(dark));
        view.setLensHairline(true);

        if (floatingPill) {
            view.setElevation((dark ? 4f : 6f) * density);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                view.setOutlineAmbientShadowColor(dark ? 0x55000000 : 0x2A18283C);
                view.setOutlineSpotShadowColor(dark ? 0x88000000 : 0x4618283C);
            }
        }
    }

    /**
     * Multi-layer iOS 27.3 RC specular frosted glass drawable used on API 26–30, non-overlay
     * containers, and top inbox search pills: translucent depth gradient + top caustic sheen +
     * crisp specular rim stroke.
     */
    public static Drawable createSpecularFallbackDrawable(
            Context context,
            String styleId,
            boolean dark,
            float cornerRadiusPx
    ) {
        float density = context != null && context.getResources() != null
                ? context.getResources().getDisplayMetrics().density : 2.5f;
        PresetSpec spec = specFor(styleId);
        int fill = resolveFlatTint(spec, dark);
        int topAlpha = Math.min(0xFF, Color.alpha(fill) + (dark ? 12 : 14));
        int topFill = (topAlpha << 24) | (fill & 0x00FFFFFF);

        GradientDrawable base = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] { topFill, fill });
        base.setCornerRadius(cornerRadiusPx);

        GradientDrawable sheen = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[] { 0x26FFFFFF, 0x05FFFFFF, 0x12FFFFFF }
                     : new int[] { 0x48FFFFFF, 0x08FFFFFF, 0x1EFFFFFF });
        sheen.setCornerRadius(cornerRadiusPx);
        sheen.setStroke(Math.max(1, Math.round(density)), resolveHairline(spec, dark));

        return new LayerDrawable(new Drawable[] { base, sheen });
    }

    /** Syncs edge-to-edge transparent status bar icons to Dark/Light mode safely across API 26–38. */
    public static void applyTransparentStatusBar(View anchor, boolean dark) {
        if (anchor == null) return;
        try {
            Activity activity = unwrapActivity(anchor.getContext());
            if (activity == null) return;
            Window window = activity.getWindow();
            if (window == null) return;
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int flag = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                    int desired = dark ? 0 : flag;
                    if ((controller.getSystemBarsAppearance() & flag) != desired) {
                        controller.setSystemBarsAppearance(desired, flag);
                    }
                }
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    @SuppressWarnings("deprecation")
                    int flags = decor.getSystemUiVisibility();
                    if (!dark) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    } else {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    }
                    decor.setSystemUiVisibility(flags);
                }
            }
        } catch (Throwable ignored) { }
    }

    public static Activity unwrapActivity(Context context) {
        Context c = context;
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return c instanceof Activity ? (Activity) c : null;
    }
}
