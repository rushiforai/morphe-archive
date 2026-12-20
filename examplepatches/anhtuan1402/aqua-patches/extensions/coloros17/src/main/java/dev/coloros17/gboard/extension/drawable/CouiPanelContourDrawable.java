package dev.coloros17.gboard.extension.drawable;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import dev.coloros17.gboard.extension.shader.CouiContourShaderEngine;

/**
 * ViewOverlay drawable that renders the top rounded contour rim and subtle inward glow
 * along the upper edge of the keyboard panel.
 */
public final class CouiPanelContourDrawable extends Drawable {
    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private float topRadiusPx;
    private float lineAlpha;
    private float innerGlowAlpha;
    private boolean dark;
    private boolean enabled;

    public CouiPanelContourDrawable(float density) {
        this.density = density;
    }

    public void updateStyle(
            float topRadiusPx,
            float lineAlpha,
            float innerGlowAlpha,
            boolean dark,
            boolean enabled) {
        if (Math.abs(this.topRadiusPx - topRadiusPx) < 0.25f
                && Math.abs(this.lineAlpha - lineAlpha) < 0.005f
                && Math.abs(this.innerGlowAlpha - innerGlowAlpha) < 0.005f
                && this.dark == dark
                && this.enabled == enabled) {
            return;
        }
        this.topRadiusPx = topRadiusPx;
        this.lineAlpha = lineAlpha;
        this.innerGlowAlpha = innerGlowAlpha;
        this.dark = dark;
        this.enabled = enabled;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        if (!enabled || (lineAlpha <= 0.005f && innerGlowAlpha <= 0.005f)) {
            return;
        }
        Rect b = getBounds();
        int w = b.width();
        int totalH = b.height();
        if (w <= 4 || totalH <= 4) return;

        // Only rasterize the top strip where top rounded corners and inward top glow live.
        // Generous strip height ensures the top glow fades cleanly to 0.000 well before the bottom!
        int stripH = Math.min(totalH, Math.max(Math.round(topRadiusPx * 2.2f), Math.round(density * 60f)));

        int saved = canvas.save();
        canvas.translate(b.left, b.top);
        try {
            CouiContourShaderEngine.drawHardwareOrCached(
                    canvas, paint, w, stripH, topRadiusPx, 0f, density,
                    CouiContourShaderEngine.STYLE_PANEL_TOP,
                    Color.TRANSPARENT, lineAlpha, innerGlowAlpha, dark, 0);
        } catch (Throwable ignored) {
            // Never escape overlay draw
        } finally {
            canvas.restoreToCount(saved);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
