package org.ungoogled.car;

import android.content.res.AssetManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

/** The speed-limit sign and speedometer styles shared by the phone and Android Auto. */
final class WazeSpeedometer {
    private final SpeedLimitSign sign;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Typeface digitFont;

    WazeSpeedometer(AssetManager assets) {
        sign = new SpeedLimitSign(assets);
        Typeface face = null;
        try {
            face = Typeface.createFromAsset(assets, "ungoogled/waze/fonts/JetBrainsMono-Bold.ttf");
        } catch (RuntimeException ignored) { }
        digitFont = face;
    }

    static float width(int style, float diameter) {
        if (style == OverlaySettings.STYLE_SIGNS) return diameter;
        if (style == OverlaySettings.STYLE_GAUGE) return gaugeSize(diameter) + cornerSign(diameter) * 0.28f;
        if (style == OverlaySettings.STYLE_BIG_SIGN) return bigSign(diameter) + cornerGauge(diameter) * 0.28f;
        return Math.max(diameter, currentOffset(style, diameter) + currentDiameter(style, diameter));
    }

    static float height(int style, float diameter) {
        if (style == OverlaySettings.STYLE_GAUGE) return gaugeSize(diameter) + cornerSign(diameter) * 0.22f;
        if (style == OverlaySettings.STYLE_BIG_SIGN) return bigSign(diameter) + cornerGauge(diameter) * 0.22f;
        return style == OverlaySettings.STYLE_BADGE ? Math.max(diameter, currentDiameter(style, diameter)) : diameter;
    }

    private static float currentOffset(int style, float diameter) {
        return diameter * (style == OverlaySettings.STYLE_BADGE ? 0.76f : 1.08f);
    }

    private static float currentDiameter(int style, float diameter) {
        return style == OverlaySettings.STYLE_BADGE ? Math.max(30, diameter * 0.60f) : diameter;
    }

    private static float gaugeSize(float diameter) {
        return diameter * 1.5f;
    }

    private static float cornerSign(float diameter) {
        return diameter * 0.62f;
    }

    private static float bigSign(float diameter) {
        return diameter * 1.25f;
    }

    /** The speed gauge at the large sign's bottom right: the gauge style's corner sign, the other way round. */
    private static float cornerGauge(float diameter) {
        return bigSign(diameter) * 0.58f;
    }

    void draw(Canvas canvas, float left, float top, float diameter, int style, int limit, int speed, boolean overspeed) {
        boolean over = limit >= 10 && speed > limit || overspeed;
        if (style == OverlaySettings.STYLE_GAUGE) {
            drawGauge(canvas, left, top, diameter, speed, limit, over);
            return;
        }
        if (style == OverlaySettings.STYLE_BIG_SIGN) {
            drawBigSign(canvas, left, top, diameter, speed, limit, over);
            return;
        }
        sign.draw(canvas, left, top, diameter, limit);
        if (style == OverlaySettings.STYLE_BADGE) {
            drawBadge(canvas, left + currentOffset(style, diameter), top, currentDiameter(style, diameter), speed, over);
        } else if (style == OverlaySettings.STYLE_DIAL) {
            drawDial(canvas, left + currentOffset(style, diameter), top, diameter, speed, limit, over);
        }
    }

    /** Style 2: a small pale badge with a dashed rim, blue, or red when too fast. */
    private void drawBadge(Canvas canvas, float left, float top, float diameter, int speed, boolean over) {
        float radius = diameter / 2, cx = left + radius, cy = top + radius;
        paint.setPathEffect(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFE1E5E9);
        canvas.drawCircle(cx, cy, radius, paint);
        float stroke = Math.max(2, diameter * 0.035f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setPathEffect(new DashPathEffect(new float[]{Math.max(3, diameter * 0.10f), Math.max(2, diameter * 0.06f)}, 0));
        paint.setColor(over ? 0xFFFF3B30 : 0xFF168DE2);
        canvas.drawCircle(cx, cy, radius - stroke / 2, paint);
        paint.setPathEffect(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeWidth(0);
        digits(diameter * 0.43f, speed);
        paint.setColor(over ? 0xFFFF3B30 : 0xFF17191D);
        centered(canvas, paint, speed >= 0 ? String.valueOf(speed) : "--", cx, cy);
    }

    /** Style 3: a dark dial, its arc filled up to the limit, cyan, or red when too fast. */
    private void drawDial(Canvas canvas, float left, float top, float diameter, int speed, int limit, boolean over) {
        float radius = diameter / 2, cx = left + radius, cy = top + radius;
        paint.setPathEffect(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF171A22);
        canvas.drawCircle(cx, cy, radius, paint);
        float stroke = Math.max(3, diameter * 0.075f);
        RectF arc = new RectF(left + stroke / 2, top + stroke / 2, left + diameter - stroke / 2, top + diameter - stroke / 2);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(0xFF303642);
        canvas.drawArc(arc, 135, 270, false, paint);
        float max = limit >= 10 ? limit : 160;
        float progress = Math.max(0, Math.min(1, speed / max));
        if (progress > 0) {
            paint.setColor(over ? 0xFFFF3B30 : 0xFF16D8E8);
            canvas.drawArc(arc, 135, 270 * progress, false, paint);
        }
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeWidth(0);
        String value = speed >= 0 ? String.valueOf(speed) : "--";
        digits(diameter * 0.38f, speed);
        paint.setColor(over ? 0xFFFF6259 : Color.WHITE);
        centered(canvas, paint, value, cx, cy - diameter * 0.08f);
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(diameter * 0.12f);
        paint.setColor(over ? 0xFFFF6259 : 0xFFD8DADF);
        centered(canvas, paint, "Km/h", cx, cy + diameter * 0.29f);
    }

    /** Style 5: a large dark gauge of lit bars up to the speed, the limit sign small at its bottom right. */
    private void drawGauge(Canvas canvas, float left, float top, float diameter, int speed, int limit, boolean over) {
        float size = gaugeSize(diameter);
        gauge(canvas, left, top, size, speed, limit, over);
        float small = cornerSign(diameter);
        sign.draw(canvas, left + size - small * 0.72f, top + size - small * 0.78f, small, limit);
    }

    /** Style 6: the same two the other way round, a large limit sign and the speed gauge small at its bottom right. */
    private void drawBigSign(Canvas canvas, float left, float top, float diameter, int speed, int limit, boolean over) {
        float size = bigSign(diameter);
        sign.draw(canvas, left, top, size, limit);
        float small = cornerGauge(diameter);
        gauge(canvas, left + size - small * 0.72f, top + size - small * 0.78f, small, speed, limit, over);
    }

    /** A dark gauge [size] across: lit bars up to the speed (to 1.25x the limit, 160 km/h with none), the speed in it. */
    private void gauge(Canvas canvas, float left, float top, float size, int speed, int limit, boolean over) {
        float radius = size / 2, cx = left + radius, cy = top + radius;
        paint.setPathEffect(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xEB141A28);
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1, size * 0.012f));
        paint.setColor(0x5978A0DC);
        canvas.drawCircle(cx, cy, radius - 1, paint);

        // the bars fill up to 1.25x the limit (160 km/h when there is none)
        int bars = 24;
        float max = limit >= 10 ? limit * 1.25f : 160;
        int lit = Math.round(Math.max(0, Math.min(1, speed / max)) * bars);
        paint.setStrokeWidth(size * 0.045f);
        paint.setStrokeCap(Paint.Cap.BUTT);
        float[] hsv = new float[3];
        for (int i = 0; i < bars; i++) {
            double a = Math.toRadians(135 + 270 * (i + 0.5) / bars);
            if (i >= lit) paint.setColor(0x1FFFFFFF);
            else if (over) paint.setColor(0xFFFF3B30);
            else {
                // blue brightening toward cyan as the speed rises
                hsv[0] = 205 - i * 1.2f; hsv[1] = 0.82f - i * 0.015f; hsv[2] = 0.96f;
                paint.setColor(Color.HSVToColor(hsv));
            }
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            canvas.drawLine(cx + cos * radius * 0.70f, cy + sin * radius * 0.70f,
                    cx + cos * radius * 0.86f, cy + sin * radius * 0.86f, paint);
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeWidth(0);
        digits(size * 0.27f * (speed >= 100 ? 0.8f : 1f));
        paint.setColor(over ? 0xFFFF6259 : Color.WHITE);
        centered(canvas, paint, speed >= 0 ? String.valueOf(speed) : "--", cx, cy - size * 0.04f);
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(size * 0.10f);
        paint.setColor(over ? 0xFFFF6259 : 0xFFD8DADF);
        centered(canvas, paint, "km/h", cx, cy + size * 0.17f);
    }

    /** The digits' face (JetBrains Mono Bold, as Waze Mod's), at [size]; three digits a little smaller. */
    private void digits(float size, int value) {
        digits(value >= 100 ? size * 0.78f : size);
    }

    private void digits(float size) {
        digits(paint, size);
    }

    void digits(Paint paint, float size) {
        paint.setTypeface(digitFont != null ? digitFont : Typeface.DEFAULT_BOLD);
        paint.setTextSize(size);
        paint.setTextScaleX(1f);
        paint.setTextAlign(Paint.Align.CENTER);
    }

    static void centered(Canvas canvas, Paint paint, String text, float cx, float cy) {
        Paint.FontMetrics metrics = paint.getFontMetrics();
        canvas.drawText(text, cx, cy - (metrics.ascent + metrics.descent) / 2, paint);
    }
}
