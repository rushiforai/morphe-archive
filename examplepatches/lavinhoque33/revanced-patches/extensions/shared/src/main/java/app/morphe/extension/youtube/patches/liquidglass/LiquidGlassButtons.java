/*
 * Copyright 2026 Morphe.
 * Modified by lavin33, 2026-12-04
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

import androidx.annotation.ColorInt;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Backdrop;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Params;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Style;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassEngine.Surface;

/** Draws the player and miniplayer control lenses over the video. */
public final class LiquidGlassButtons {

    private static final int TINT = 0xFF0B0E14;
    private static final float BUTTON_BLUR_DP = 0.8f;
    /**
     * The tint of a button, in parts of the setting. The background of the app already darkens it.
     */
    private static final float BUTTON_TINT_SHARE = 0.42f;

    /**
     * The glass of each button.
     */
    private static final Map<Object, Surface> SURFACES = new WeakHashMap<>();
    private static final Params PARAMS = new Params();
    private static final Rect AREA = new Rect();
    private static final Paint TINT_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);

    private LiquidGlassButtons() {
    }

    private static Surface getSurface(Object key) {
        Surface surface = SURFACES.get(key);
        if (surface == null) {
            surface = new Surface();
            SURFACES.put(key, surface);
        }
        return surface;
    }

    /**
     * Draws the glass of a button over the video.
     *
     * @param key    The button, which keeps its own glass.
     * @param bounds The button, relative to the canvas.
     * @param radii  The corner radii of the button, as of {@link android.graphics.Path#addRoundRect}.
     * @param tint   The color the glass is tinted with, or transparent.
     * @param video  Draws the video on a canvas that starts where the canvas starts, with the background of the button.
     * @return If the glass was drawn.
     */
    public static boolean drawButton(Object key, Canvas canvas, RectF bounds, float[] radii, @ColorInt int tint,
                                     int alpha, float density, Backdrop video) {
        // The left and the right corners of the glass are the same.
        if (radii[0] != radii[2] || radii[4] != radii[6]) return false;

        PARAMS.setLook(Style.BUTTON, bounds.height(), density);
        PARAMS.frostPx = BUTTON_BLUR_DP * density;
        PARAMS.getArea(bounds, density, AREA);
        PARAMS.topRadius = radii[0];
        PARAMS.bottomRadius = radii[4];
        PARAMS.isDark = true;
        final boolean tinted = Color.alpha(tint) > 0;
        PARAMS.tintColor = tinted ? tint : TINT;
        PARAMS.tintAlpha = tinted ? Color.alpha(tint) / 255f
                : LiquidGlassSettings.TINT * BUTTON_TINT_SHARE;
        PARAMS.alphaMul = alpha / 255f;
        return getSurface(key).render(canvas, bounds, AREA, density, PARAMS, video);
    }

    /**
     * Draws the highlight at the top and the rim over a button whose glass the shader does not draw.
     */
    public static void drawButtonFinish(Canvas canvas, RectF bounds, float radius, @ColorInt int tint, int alpha,
                                        float density) {
        final float opacity = alpha / 255f;
        if (Color.alpha(tint) > 0) {
            TINT_PAINT.setColor(LiquidGlassEngine.withAlpha(tint, Color.alpha(tint) / 255f * opacity));
            canvas.drawRoundRect(bounds, radius, radius, TINT_PAINT);
        }
        LiquidGlassEngine.drawFinish(canvas, bounds, radius, true, false,
                LiquidGlassSettings.GLOSS_PERCENT / 100f * Style.BUTTON.gloss(), 1, opacity, density);
    }
}
