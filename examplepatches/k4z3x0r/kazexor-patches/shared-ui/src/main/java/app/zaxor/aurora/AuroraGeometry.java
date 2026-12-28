/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraGeometry.java
// Java / Android API 26+ / Concentric corner math, Dual-Stop Specular Glass & Responsive Breakpoints (Aurora v6.0)

package app.zaxor.aurora;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

/**
 * Spatial geometry engine for Aurora X0R v6.0 ("Obsidian Spatial Glass").
 *
 * <p>Enforces the 4dp spatial grid, mathematically concentric inner-corner radii
 * ({@code R_inner = max(8dp, R_outer - padding)}), dual-stop specular glass rims,
 * responsive 2-to-1 column breakpoints, and edge-to-edge {@link WindowInsets} padding.
 */
public final class AuroraGeometry {

    public static final int MODAL_RADIUS_DP = 28;
    public static final int HERO_CARD_RADIUS_DP = 22;
    public static final int GROUP_CARD_RADIUS_DP = 20;
    public static final int INNER_TILE_RADIUS_DP = 14;
    public static final int PILL_RADIUS_DP = 999;

    public static final int MIN_TOUCH_TARGET_DP = 48;
    public static final int MIN_ROW_HEIGHT_DP = 60;
    public static final int COMPACT_WIDTH_BREAKPOINT_DP = 360;
    public static final float LARGE_FONT_SCALE_BREAKPOINT = 1.25f;

    private AuroraGeometry() {}

    /**
     * Computes a mathematically concentric inner corner radius so nested cards/pills
     * follow the exact curvature of their outer container without visual pinching.
     */
    public static int concentricRadiusDp(int outerRadiusDp, int paddingDp) {
        if (outerRadiusDp >= PILL_RADIUS_DP) return PILL_RADIUS_DP;
        return Math.max(8, outerRadiusDp - Math.max(0, paddingDp));
    }

    /**
     * Returns {@code true} when a 2-column Bento grid should automatically collapse to 1 column
     * to guarantee zero text overlap on compact screens or enlarged accessibility font scales.
     */
    public static boolean shouldUseSingleColumn(int screenWidthDp, float fontScale) {
        return screenWidthDp < COMPACT_WIDTH_BREAKPOINT_DP || fontScale >= LARGE_FONT_SCALE_BREAKPOINT;
    }

    /** Context-aware convenience wrapper for {@link #shouldUseSingleColumn(int, float)}. */
    public static boolean shouldUseSingleColumn(Context ctx) {
        if (ctx == null) return false;
        try {
            Configuration cfg = ctx.getResources().getConfiguration();
            int sw = cfg.screenWidthDp > 0 ? cfg.screenWidthDp : 400;
            float fs = cfg.fontScale > 0f ? cfg.fontScale : 1.0f;
            return shouldUseSingleColumn(sw, fs);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Builds a futuristic Spatial Glass card background with a subtle top-lit specular hairline rim
     * and crisp concentric corners (zero extra GPU shader cost).
     */
    public static LayerDrawable makeSpatialGlassCard(
            Context ctx,
            int fillColor,
            int borderColor,
            int specularTopColor,
            int radiusDp
    ) {
        float dp = ctx != null ? ctx.getResources().getDisplayMetrics().density : 1f;
        float radiusPx = radiusDp * dp;
        int strokePx = Math.max(1, Math.round(dp));

        GradientDrawable base = new GradientDrawable();
        base.setShape(GradientDrawable.RECTANGLE);
        base.setCornerRadius(radiusPx);
        base.setColor(fillColor);
        base.setStroke(strokePx, borderColor);

        GradientDrawable sheen = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{specularTopColor, Color.TRANSPARENT}
        );
        sheen.setShape(GradientDrawable.RECTANGLE);
        sheen.setCornerRadius(radiusPx);

        LayerDrawable layer = new LayerDrawable(new GradientDrawable[]{base, sheen});
        layer.setLayerInset(1, strokePx, strokePx, strokePx, strokePx);
        return layer;
    }

    /**
     * Applies edge-to-edge {@link WindowInsets} padding (status bars, navigation bars, display cutout)
     * on top of the view's base padding so headers never collide with punch-hole cameras or gesture bars.
     */
    public static void applySafeAreaInsets(
            final View target,
            final int baseLeftPx,
            final int baseTopPx,
            final int baseRightPx,
            final int baseBottomPx
    ) {
        if (target == null) return;
        target.setPadding(baseLeftPx, baseTopPx, baseRightPx, baseBottomPx);
        target.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = 0;
            int bottom = 0;
            int left = 0;
            int right = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets sys = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                left = sys.left;
                top = sys.top;
                right = sys.right;
                bottom = sys.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            v.setPadding(
                    baseLeftPx + left,
                    baseTopPx + top,
                    baseRightPx + right,
                    baseBottomPx + bottom
            );
            return insets;
        });
        // A view added to an already-visible window gets no insets until it asks once attached.
        target.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                v.requestApplyInsets();
            }
            @Override public void onViewDetachedFromWindow(View v) { }
        });
        target.requestApplyInsets();
    }
}
