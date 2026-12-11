package org.ungoogled.car;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Upcoming Alert Rail, adapted from Waze Mod's Android Auto renderers. */
final class WazeAlertRail {
    static final float WIDTH = 82, HEIGHT = 320;
    private static final float TOP = 23, BOTTOM = 263, CENTER = WIDTH / 2;
    private static final int ACCENT = 0xFF19A9E8;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF shape = new RectF();
    private final Path car = new Path();
    private final LinearGradient route = new LinearGradient(CENTER, TOP, CENTER, BOTTOM,
            new int[]{0x1819A9E8, ACCENT, ACCENT, 0x1819A9E8},
            new float[]{0, 0.28f, 0.72f, 1}, Shader.TileMode.CLAMP);
    private final Function<WazeData.Alert, Bitmap> icon;
    private final float[] radius = new float[WazeData.RAIL_ALERT_LIMIT];
    private final float[] offsets = new float[WazeData.RAIL_ALERT_LIMIT];
    private final boolean[] zoomed = new boolean[WazeData.RAIL_ALERT_LIMIT];
    private List<WazeData.Alert> lastAlerts;

    WazeAlertRail(Function<WazeData.Alert, Bitmap> icon) {
        this.icon = icon;
    }

    static float listHeight(int count) {
        return 10 + 78 * count;
    }

    /** V1: the upcoming signs, nearest first, with each icon's own distance. */
    void drawList(Canvas canvas, List<WazeData.Alert> alerts, float left, float top, float unit) {
        int saved = canvas.save();
        canvas.translate(left, top);
        canvas.scale(unit, unit);
        drawPanel(canvas, listHeight(alerts.size()));
        for (int i = 0; i < alerts.size(); i++) {
            WazeData.Alert alert = alerts.get(i);
            float y = 32 + 78 * i;
            drawMarker(canvas, alert, y, 23, 0xFF9A9AA1);
            text(canvas, distance(alert.distance), y + 34, 14, 0xFFF3F3F5);
        }
        canvas.restoreToCount(saved);
    }

    void draw(Canvas canvas, List<WazeData.Alert> alerts, float left, float top, float unit) {
        if (alerts != lastAlerts) {
            layout(alerts, radius, offsets, zoomed);
            lastAlerts = alerts;
        }
        int saved = canvas.save();
        canvas.translate(left, top);
        canvas.scale(unit, unit);

        drawPanel(canvas, HEIGHT);

        stroke(ACCENT, 7);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setShader(route);
        canvas.drawLine(CENTER, TOP, CENTER, BOTTOM, paint);
        paint.setShader(null);
        paint.setStrokeCap(Paint.Cap.BUTT);

        for (int i = 1; i < alerts.size(); i++) {
            if (zoomed[i]) {
                float upper = BOTTOM - offsets[i] + radius[i];
                float lower = BOTTOM - offsets[i - 1] - radius[i - 1];
                drawGap(canvas, upper, lower, alerts.get(i).distance - alerts.get(i - 1).distance);
            }
        }
        for (int i = 0; i < alerts.size(); i++) {
            drawMarker(canvas, alerts.get(i), BOTTOM - offsets[i], radius[i], 0xFFE52329);
        }
        drawCar(canvas);
        text(canvas, distance(alerts.get(0).distance), BOTTOM + 35, 18, 0xFFF3F3F5);
        canvas.restoreToCount(saved);
    }

    private void drawPanel(Canvas canvas, float height) {
        fill(0xD619191F);
        shape.set(0, 0, WIDTH, height);
        canvas.drawRoundRect(shape, 14, 14, paint);
        stroke(0x663F3F48, 1);
        shape.inset(0.5f, 0.5f);
        canvas.drawRoundRect(shape, 14, 14, paint);
    }

    /** The first 200 m occupy half the track. Spread nearby markers and compress gaps to fit. */
    static void layout(List<WazeData.Alert> alerts, float[] radius, float[] offsets, boolean[] zoomed) {
        int count = alerts.size();
        float[] gaps = new float[count];
        float[] minimum = new float[count];
        float previous = 0, total = 0;
        for (int i = 0; i < count; i++) {
            WazeData.Alert alert = alerts.get(i);
            float beyondNear = Math.max(0, alert.distance - 200) / 800f;
            radius[i] = (alert.type == 8 ? 20 : 18) * (1.12f - 0.34f * beyondNear);
            float fraction = alert.distance <= 200 ? alert.distance / 400f : 0.5f + 0.5f * beyondNear;
            float ideal = fraction * (BOTTOM - TOP);
            if (i == 0) {
                minimum[i] = radius[i] + 16;
                zoomed[i] = false;
                gaps[i] = Math.max(ideal, minimum[i]);
            } else {
                float halves = radius[i - 1] + radius[i];
                minimum[i] = halves + 6;
                zoomed[i] = ideal - previous < halves + 30;
                gaps[i] = Math.max(ideal - previous, halves + 30);
            }
            total += gaps[i];
            previous = ideal;
        }
        float excess = Math.max(0, total + radius[count - 1] - (BOTTOM - 7));
        float shift = Math.min(excess, gaps[0] - minimum[0]);
        gaps[0] -= shift;
        excess -= shift;
        float flexible = 0;
        for (int i = 1; i < count; i++) flexible += gaps[i] - minimum[i];
        float keep = flexible > 0 ? Math.max(0, 1 - excess / flexible) : 1;
        offsets[0] = gaps[0];
        for (int i = 1; i < count; i++) {
            offsets[i] = offsets[i - 1] + minimum[i] + (gaps[i] - minimum[i]) * keep;
        }
    }

    private void drawGap(Canvas canvas, float upper, float lower, int meters) {
        if (lower - upper < 20) return;
        stroke(0x9619A9E8, 7);
        canvas.drawLine(CENTER, upper + 2, CENTER, lower - 2, paint);
        stroke(0xC8FFFFFF, 2);
        canvas.drawLine(CENTER - 11, upper + 2, CENTER + 11, upper + 2, paint);
        canvas.drawLine(CENTER - 11, lower - 2, CENTER + 11, lower - 2, paint);
        String value = distance(meters);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(11);
        float middle = (upper + lower) / 2;
        float halfWidth = paint.measureText(value) / 2 + 6;
        shape.set(CENTER - halfWidth, middle - 9, CENTER + halfWidth, middle + 9);
        fill(0xEB19191F);
        canvas.drawRoundRect(shape, 9, 9, paint);
        stroke(ACCENT, 1);
        canvas.drawRoundRect(shape, 9, 9, paint);
        text(canvas, value, middle, 11, 0xFFF3F3F5);
    }

    private void drawMarker(Canvas canvas, WazeData.Alert alert, float y, float radius, int ringColor) {
        if (alert.type == 8) {
            fill(ringColor);
            canvas.drawCircle(CENTER, y, radius, paint);
            fill(Color.WHITE);
            canvas.drawCircle(CENTER, y, radius * 0.8f, paint);
            text(canvas, String.valueOf(alert.value), y, radius * (alert.value >= 100 ? 0.65f : 0.8f), Color.BLACK);
            return;
        }
        Bitmap bitmap = icon.apply(alert);
        if (bitmap == null) return;
        float scale = 2 * radius / Math.max(bitmap.getWidth(), bitmap.getHeight());
        float halfWidth = bitmap.getWidth() * scale / 2;
        float halfHeight = bitmap.getHeight() * scale / 2;
        shape.set(CENTER - halfWidth, y - halfHeight, CENTER + halfWidth, y + halfHeight);
        fill(Color.WHITE);
        canvas.drawBitmap(bitmap, null, shape, paint);
    }

    private void drawCar(Canvas canvas) {
        float y = BOTTOM + 5;
        car.reset();
        car.moveTo(CENTER, y - 18);
        car.lineTo(CENTER + 14, y + 15);
        car.lineTo(CENTER, y + 8);
        car.lineTo(CENTER - 14, y + 15);
        car.close();
        fill(ACCENT);
        canvas.drawPath(car, paint);
        stroke(Color.WHITE, 2.5f);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(car, paint);
    }

    private void fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    private void stroke(int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
    }

    private void text(Canvas canvas, String value, float centerY, float size, int color) {
        fill(color);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(size);
        canvas.drawText(value, CENTER, centerY - (paint.ascent() + paint.descent()) / 2, paint);
    }

    private static String distance(int meters) {
        return meters < 1000 ? meters + " m" : String.format(Locale.ROOT, "%.1f km", meters / 1000f);
    }
}
