/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;

import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Backdrop;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Params;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Surface;

/**
 * The liquid glass of the navigation bar in the preview of the settings.
 */
public final class LiquidGlassPreview {

    private final Surface surface = new Surface();
    private final Params params = new Params();
    private final Rect area = new Rect();

    /**
     * @param indicator The bubble of the selected button.
     * @param density   The density of the screen, with the scale of the preview.
     * @param page      Draws what is behind the glass.
     * @return If the glass was drawn, which needs Android 13.
     */
    public boolean draw(Canvas canvas, RectF capsule, float radius, RectF indicator, float indicatorRadius,
                        boolean isDark, float rimScale, float density, Backdrop page) {
        LiquidGlassCapsule.setPreviewLook(params, capsule.height(), isDark, rimScale, density);
        params.setRadius(radius);
        params.indicator = indicator;
        params.indRadius = indicatorRadius;
        params.getArea(capsule, density, area);
        return surface.render(canvas, capsule, area, density, params, page);
    }
}
