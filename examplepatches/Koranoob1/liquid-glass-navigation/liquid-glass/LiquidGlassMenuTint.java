/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE. 2026-12-27.
 *
 * How the tint of a menu is drawn is from GlassMenusPatch:
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches
 */
package app.morphe.extension.shared.patches.glassmenus;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.ColorMix;
import app.morphe.extension.shared.ui.Dim;

/** V12.54: the color and the rim of the glass menus, on every Android version and also without the lens. */
final class LiquidGlassMenuTint {
    private static final Map<Drawable, LiquidGlassMenuTint> tints = new WeakHashMap<>();

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect rimBounds = new Rect();
    private final boolean dark = Utils.isDarkModeEnabled();

    private LiquidGlassMenuTint() {
        fill.setColor(ColorMix.mix(ThemeUtils.getAppBackgroundColor(), Color.WHITE, dark ? 0.045f : 0.48f));
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(0.75f, Dim.dp(0.8f)));
    }

    /** Connection: the corner radius of a menu. */
    static float radius(float radius) {
        return LiquidGlassMenuStyle.isPatchIncluded() && radius > 0f ? Math.max(radius, Dim.dp(18)) : radius;
    }

    /**
     * Connection: the official tint is drawn.
     *
     * @return If it was drawn here.
     */
    static boolean draw(Canvas canvas, Drawable official, Path shape, Path rimShape, int alpha) {
        if (!LiquidGlassMenuStyle.isPatchIncluded()) return false;
        Rect bounds = official.getBounds();
        if (bounds.isEmpty()) return true;
        LiquidGlassMenuTint tint = tints.get(official);
        if (tint == null) tints.put(official, tint = new LiquidGlassMenuTint());
        tint.fill.setAlpha(alpha);
        canvas.drawPath(shape, tint.fill);
        if (!tint.rimBounds.equals(bounds)) {
            tint.rimBounds.set(bounds);
            // One directional rim, not a white outline stacked on a second rim.
            tint.rim.setShader(new LinearGradient(bounds.left, bounds.top, bounds.right, bounds.bottom,
                    tint.dark ? new int[]{0xA8FFFFFF, 0x42FFFFFF, 0x12FFFFFF, 0x28FFFFFF, 0x78FFFFFF}
                            : new int[]{0xC0FFFFFF, 0x70FFFFFF, 0x20000000, 0x28FFFFFF, 0xA0FFFFFF},
                    new float[]{0f, 0.18f, 0.49f, 0.77f, 1f}, Shader.TileMode.CLAMP));
        }
        canvas.drawPath(rimShape, tint.rim);
        return true;
    }
}
