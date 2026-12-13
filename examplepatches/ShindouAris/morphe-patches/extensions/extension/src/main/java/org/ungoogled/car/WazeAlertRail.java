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

import org.ungoogled.ui.Vi;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Upcoming Alert Rail, adapted from Waze Mod's Android Auto renderers. */
final class WazeAlertRail {
    private static final float WIDTH = 82, HEIGHT = 320;
    private static final int PAD = 5, ITEM_WIDTH = 66, ITEM_HEIGHT = 85, GAP = 7, HANDLE = 12;

    enum Layout {
        RAIL, COLUMN, ROW;

        float width(int count) {
            if (this == RAIL) return WIDTH;
            int columns = this == ROW ? count : 1;
            return PAD * 2 + columns * ITEM_WIDTH + (columns - 1) * GAP + (this == ROW ? HANDLE : 0);
        }

        float height(int count, boolean phone) {
            int rows = this == COLUMN ? count : 1;
            float height = this == RAIL ? HEIGHT : PAD * 2 + rows * ITEM_HEIGHT + (rows - 1) * GAP;
            return height + (phone && this != ROW ? HANDLE : 0);
        }
    }

    private static final float TOP = 23, BOTTOM = 263, CENTER = WIDTH / 2;
    private static final int[] JAM_COLORS = {0xFFF6C945, 0xFFF5842B, 0xFFE53935, 0xFF9E1B1B};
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
    private boolean lastTrack;
    private final String[] labels = new String[WazeData.RAIL_ALERT_LIMIT];

    WazeAlertRail(Function<WazeData.Alert, Bitmap> icon) {
        this.icon = icon;
    }

    void draw(Canvas canvas, List<WazeData.Alert> alerts, Layout layout, float unit, boolean phone, int jamLevel) {
        if (alerts.isEmpty()) return;
        boolean track = layout == Layout.RAIL;
        if (alerts != lastAlerts || track != lastTrack) {
            if (track) {
                layout(alerts, radius, offsets, zoomed);
                labels[0] = distance(alerts.get(0).distance);
            } else {
                for (int i = 0; i < alerts.size(); i++) {
                    WazeData.Alert alert = alerts.get(i);
                    labels[i] = alert.type == 6 && alert.delayMinutes > 0
                            ? "+" + alert.delayMinutes + Vi.t(" min") : distance(alert.distance);
                }
            }
            lastAlerts = alerts;
            lastTrack = track;
        }
        int saved = canvas.save();
        canvas.scale(unit, unit);
        float width = layout.width(alerts.size());
        float height = layout.height(alerts.size(), phone);
        drawPanel(canvas, width, height, !track || phone);
        if (phone) {
            boolean row = layout == Layout.ROW;
            fill(0xFFA6A6AD);
            for (int dot = -1; dot <= 1; dot++) {
                float x = row ? PAD + HANDLE / 2f : width / 2 + dot * 6;
                float y = row ? height / 2 + dot * 6 : PAD + HANDLE / 2f;
                canvas.drawCircle(x, y, 1.8f, paint);
            }
            canvas.translate(row ? HANDLE : 0, row ? 0 : HANDLE);
        }
        if (track) drawTrack(canvas, alerts, jamLevel);
        else drawList(canvas, alerts, layout == Layout.ROW);
        canvas.restoreToCount(saved);
    }

    /** V1 uses a grey ring for upcoming limits and a separate label beneath each icon. */
    private void drawList(Canvas canvas, List<WazeData.Alert> alerts, boolean row) {
        for (int i = 0; i < alerts.size(); i++) {
            WazeData.Alert alert = alerts.get(i);
            float x = PAD + ITEM_WIDTH / 2f + (row ? i * (ITEM_WIDTH + GAP) : 0);
            float top = PAD + (row ? 0 : i * (ITEM_HEIGHT + GAP));
            float y = top + 32;
            if (alert.type == 8) {
                fill(0xFF9A9AA1);
                canvas.drawCircle(x, y, 29, paint);
                fill(Color.WHITE);
                canvas.drawCircle(x, y, 23, paint);
                text(canvas, String.valueOf(alert.value), x, y, alert.value >= 100 ? 23 : 27, Color.BLACK);
            } else {
                drawIcon(canvas, alert, x, y, 26);
            }
            fill(0xFFF3F3F5);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(14);
            float measured = paint.measureText(labels[i]);
            if (measured > ITEM_WIDTH) paint.setTextSize(14 * ITEM_WIDTH / measured);
            canvas.drawText(labels[i], x, top + 78, paint);
        }
    }

    private void drawTrack(Canvas canvas, List<WazeData.Alert> alerts, int jamLevel) {
        stroke(jamLevel == 0 ? ACCENT : JAM_COLORS[jamLevel - 1], 7);
        paint.setStrokeCap(Paint.Cap.ROUND);
        if (jamLevel == 0) paint.setShader(route);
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
            drawMarker(canvas, alerts.get(i), BOTTOM - offsets[i], radius[i]);
        }
        drawCar(canvas);
        text(canvas, labels[0], CENTER, BOTTOM + 35, 18, 0xFFF3F3F5);
    }

    private void drawPanel(Canvas canvas, float width, float height, boolean translucent) {
        fill(translucent ? 0xA619191F : 0xD619191F);
        shape.set(0, 0, width, height);
        canvas.drawRoundRect(shape, 14, 14, paint);
        stroke(translucent ? 0x443F3F48 : 0x663F3F48, 1);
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
        text(canvas, value, CENTER, middle, 11, 0xFFF3F3F5);
    }

    private void drawMarker(Canvas canvas, WazeData.Alert alert, float y, float radius) {
        if (alert.type == 8) {
            fill(0xFFE52329);
            canvas.drawCircle(CENTER, y, radius, paint);
            fill(Color.WHITE);
            canvas.drawCircle(CENTER, y, radius * 0.8f, paint);
            text(canvas, String.valueOf(alert.value), CENTER, y, radius * (alert.value >= 100 ? 0.65f : 0.8f), Color.BLACK);
            return;
        }
        drawIcon(canvas, alert, CENTER, y, radius);
    }

    private void drawIcon(Canvas canvas, WazeData.Alert alert, float x, float y, float radius) {
        Bitmap bitmap = icon.apply(alert);
        if (bitmap == null) return;
        float scale = 2 * radius / Math.max(bitmap.getWidth(), bitmap.getHeight());
        float halfWidth = bitmap.getWidth() * scale / 2;
        float halfHeight = bitmap.getHeight() * scale / 2;
        shape.set(x - halfWidth, y - halfHeight, x + halfWidth, y + halfHeight);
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

    private void text(Canvas canvas, String value, float centerX, float centerY, float size, int color) {
        fill(color);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextSize(size);
        canvas.drawText(value, centerX, centerY - (paint.ascent() + paint.descent()) / 2, paint);
    }

    private static String distance(int meters) {
        return meters < 1000 ? meters + " m" : String.format(Locale.ROOT, "%.1f km", meters / 1000f);
    }
}
