package dev.betteronenote.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Multi-layered iOS-style Liquid Glass capsule/card surface:
 * translucent glass body + vertical specular sheen + top-lit refractive rim.
 */
public final class LiquidGlassDrawable extends Drawable {
    public enum Variant {
        CAPSULE,     // Outer top-bar segmented capsule
        TOOL_BAR,    // Docked tool ribbon pill
        ACTIVE_PILL, // Selected tab / active toggle pill
        TABLE_PILL,  // Contextual Table tab idle glow pill
        POPUP        // Frosted popover card (Table Picker, Shading, Settings)
    }

    private final boolean dark;
    private final boolean glass;
    private final Variant variant;
    private final float radiusPx;
    private final float strokePx;

    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF boundsF = new RectF();
    private final RectF rimF = new RectF();

    private int lastW = -1;
    private int lastH = -1;

    public LiquidGlassDrawable(Context ctx, boolean dark, Variant variant, float radiusDp) {
        this.dark = dark;
        this.glass = BetterTheme.isLiquidGlass();
        this.variant = variant;
        float density = ctx.getResources().getDisplayMetrics().density;
        this.radiusPx = radiusDp * density;
        this.strokePx = Math.max(1f, 1.0f * density);

        basePaint.setStyle(Paint.Style.FILL);
        sheenPaint.setStyle(Paint.Style.FILL);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(strokePx);

        if (glass) {
            switch (variant) {
                case CAPSULE:
                    basePaint.setColor(dark ? 0xD9212127 : 0xE2E9E9EF);
                    break;
                case TOOL_BAR:
                    basePaint.setColor(dark ? 0xE0212127 : 0xF0FFFFFF);
                    break;
                case ACTIVE_PILL:
                    basePaint.setColor(BetterTheme.accentPillFill(dark));
                    break;
                case TABLE_PILL:
                    basePaint.setColor(BetterTheme.accentSoftFill(dark));
                    break;
                case POPUP:
                    basePaint.setColor(dark ? 0xF21E1E25 : 0xF5FFFFFF);
                    break;
            }
        } else {
            switch (variant) {
                case CAPSULE:
                    basePaint.setColor(dark ? 0xFF23232A : 0xFFE9E9F0);
                    break;
                case TOOL_BAR:
                    basePaint.setColor(dark ? 0xFF222229 : 0xFFFFFFFF);
                    break;
                case ACTIVE_PILL:
                    basePaint.setColor(BetterTheme.accent(dark));
                    break;
                case TABLE_PILL:
                    basePaint.setColor(BetterTheme.accentSoftFill(dark));
                    break;
                case POPUP:
                    basePaint.setColor(dark ? 0xFF1F1F26 : 0xFFFFFFFF);
                    break;
            }
            rimPaint.setColor(variant == Variant.ACTIVE_PILL
                ? 0x00000000
                : (dark ? 0x26FFFFFF : 0x1E000000));
        }
    }

    private void updateShaders(int w, int h) {
        if (w <= 0 || h <= 0 || (w == lastW && h == lastH)) return;
        lastW = w;
        lastH = h;

        int sheenTop, sheenMid, sheenBot;
        int rimTop, rimMid, rimBot;

        if (variant == Variant.ACTIVE_PILL) {
            sheenTop = 0x38FFFFFF;
            sheenMid = 0x08FFFFFF;
            sheenBot = 0x12FFFFFF;
            rimTop = 0x58FFFFFF;
            rimMid = 0x1EFFFFFF;
            rimBot = 0x12FFFFFF;
        } else if (dark) {
            sheenTop = variant == Variant.POPUP ? 0x1AFFFFFF : 0x20FFFFFF;
            sheenMid = 0x04FFFFFF;
            sheenBot = 0x0CFFFFFF;
            rimTop = 0x3CFFFFFF;
            rimMid = 0x18FFFFFF;
            rimBot = 0x12FFFFFF;
        } else {
            sheenTop = 0xB8FFFFFF;
            sheenMid = 0x24FFFFFF;
            sheenBot = 0x55FFFFFF;
            rimTop = 0xEEFFFFFF;
            rimMid = 0x22000000;
            rimBot = 0x2A000000;
        }

        sheenPaint.setShader(new LinearGradient(
            0f, 0f, 0f, h,
            new int[]{sheenTop, sheenMid, sheenBot},
            new float[]{0f, 0.48f, 1f},
            Shader.TileMode.CLAMP
        ));
        rimPaint.setShader(new LinearGradient(
            0f, 0f, 0f, h,
            new int[]{rimTop, rimMid, rimBot},
            new float[]{0f, 0.45f, 1f},
            Shader.TileMode.CLAMP
        ));
    }

    @Override
    public void getOutline(Outline outline) {
        Rect b = getBounds();
        if (!b.isEmpty()) {
            outline.setRoundRect(b, radiusPx);
        }
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        boundsF.set(bounds);
        float half = strokePx * 0.5f;
        rimF.set(bounds.left + half, bounds.top + half, bounds.right - half, bounds.bottom - half);
        updateShaders(bounds.width(), bounds.height());
    }

    @Override
    public void draw(Canvas canvas) {
        int w = getBounds().width();
        int h = getBounds().height();
        if (w <= 0 || h <= 0) return;

        float r = Math.min(radiusPx, Math.min(w, h) * 0.5f);
        canvas.drawRoundRect(boundsF, r, r, basePaint);
        if (glass) {
            updateShaders(w, h);
            canvas.drawRoundRect(boundsF, r, r, sheenPaint);
            canvas.drawRoundRect(rimF, r, r, rimPaint);
        } else if (variant != Variant.ACTIVE_PILL) {
            canvas.drawRoundRect(rimF, r, r, rimPaint);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        basePaint.setAlpha(alpha);
        sheenPaint.setAlpha(alpha);
        rimPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        basePaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
