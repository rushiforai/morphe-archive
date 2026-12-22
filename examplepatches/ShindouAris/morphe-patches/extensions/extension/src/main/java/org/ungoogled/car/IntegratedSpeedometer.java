package org.ungoogled.car;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;

import java.util.List;

/** A single V3 face. All animation state belongs to the thread drawing this particular surface. */
final class IntegratedSpeedometer {
    private static final float WIDTH = 208, HEADER = 90, TAIL = 144, ROW = 44;
    // The first icon sits left of the limit sign, so it can tuck under the curved rim.
    private static final float COMPACT_ROWS_TOP = 79;
    private static final int SLIDE_MS = 1000, FADE_MS = 500;
    private final SpeedLimitSign sign = new SpeedLimitSign();
    private final Typeface digits = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private final WazeOverlayIcons icons;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path outline = new Path();
    private final RectF iconBounds = new RectF();
    private final WazeData.Alert[] rows = new WazeData.Alert[2];
    private final String[] labels = new String[2];
    private int target;
    private float startRows, visibleRows;
    private long changedAt;

    final boolean showSpeed;

    IntegratedSpeedometer(WazeOverlayIcons icons, boolean showSpeed) {
        this.showSpeed = showSpeed;
        this.icons = icons;
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFontFeatureSettings("tnum");
    }

    float width(float height) {
        return height * (showSpeed ? WIDTH : TAIL) / HEADER;
    }

    /** Fit using the fully open size so that distance and count changes never move the header. */
    private float rowsTop() {
        return showSpeed ? HEADER : COMPACT_ROWS_TOP;
    }

    float height(float header, float count) {
        return header * Math.max(HEADER, rowsTop() + ROW * count) / HEADER;
    }

    boolean hasVisibleRows() {
        return visibleRows > 0;
    }

    float visibleHeight(float header) {
        return height(header, visibleRows);
    }

    boolean hit(float x, float y, float header) {
        if (!showSpeed && y < header) {
            if (hasVisibleRows() && y >= rowsTop() * header / HEADER && y < visibleHeight(header)) return true;
            float dx = x * HEADER / header - 47;
            float dy = y * HEADER / header - 45;
            return dx * dx + dy * dy <= 38 * 38;
        }
        return y < header || (x < header * TAIL / HEADER && y < visibleHeight(header));
    }

    private void update(List<WazeData.Alert> alerts, int capacity, long now) {
        int count = Math.min(capacity, alerts.size());
        if (count != target || visibleRows > capacity) {
            startRows = Math.min(visibleRows, capacity);
            target = count;
            changedAt = now;
        }
        float t = Math.min(1f, (now - changedAt) / (float) SLIDE_MS);
        visibleRows = target + (startRows - target) * (1 - t) * (1 - t) * (1 - t);
        for (int i = 0; i < rows.length; i++) {
            if (i < count) {
                WazeData.Alert next = alerts.get(i);
                if (rows[i] == null || rows[i].distance != next.distance) {
                    labels[i] = WazeAlertRail.distance(next.distance);
                }
                rows[i] = next;
            } else if (visibleRows <= i || (count > 0 && rows[i] != null
                    && rows[i].type == rows[0].type && rows[i].value == rows[0].value)) {
                // Don't repeat a promoted alert while its previous row collapses.
                rows[i] = null;
            }
        }
    }

    /** Returns true only while a further animation frame is needed. */
    boolean draw(Canvas canvas, float left, float header, WazeData data, int capacity) {
        long now = SystemClock.uptimeMillis();
        update(data.nearest, capacity, now);
        int saved = canvas.save();
        canvas.translate(left, 0);
        canvas.scale(header / HEADER, header / HEADER);
        float top = rowsTop();
        float bottom = top + ROW * visibleRows;
        if (showSpeed) {
            background(canvas, bottom);
            drawSpeed(canvas, data);
        } else if (visibleRows > 0) {
            // The sign overlaps the top edge. Fade the panel with the first/last row.
            paint.setColor(0x99000000);
            paint.setAlpha(Math.round(153 * Math.min(1f, visibleRows)));
            canvas.drawRoundRect(0, HEADER - 26, TAIL, bottom, 15, 15, paint);
        }

        if (visibleRows > 0) {
            int clip = canvas.save();
            canvas.clipRect(0, top, TAIL, bottom);
            float fade = Math.min(1f, (now - changedAt) / (float) FADE_MS);
            for (int i = 0; i < rows.length; i++) {
                if (rows[i] == null) continue;
                float alpha = i >= target ? 1 - fade : i >= startRows ? fade : 1;
                if (alpha <= 0) continue;
                float y = bottom - ROW * (i + 0.5f);
                if (y + ROW / 2 <= top) continue;
                int layer = alpha < 1 ? canvas.saveLayerAlpha(0, y - ROW / 2, TAIL, y + ROW / 2,
                        Math.round(255 * alpha)) : -1;
                drawRow(canvas, rows[i], labels[i], y);
                if (layer >= 0) canvas.restoreToCount(layer);
            }
            canvas.restoreToCount(clip);
        }
        drawSign(canvas, 47, 45, 75, data.limit);
        canvas.restoreToCount(saved);
        return now - changedAt < SLIDE_MS && startRows != target;
    }

    private void drawSpeed(Canvas canvas, WazeData data) {
        boolean over = data.overspeed || (data.limit >= 10 && data.speed > data.limit);
        paint.setTypeface(digits);
        paint.setColor(over ? 0xFFFF5147 : Color.WHITE);
        paint.setTextSize(34);
        WazeSpeedometer.centered(canvas, paint, data.speed < 0 ? "--" : String.valueOf(data.speed), 145, 31);
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(22);
        paint.setColor(Color.WHITE);
        WazeSpeedometer.centered(canvas, paint, "km/h", 145, 65);
    }

    private void background(Canvas canvas, float bottom) {
        // One translucent path keeps the join between the header and the narrower tail seamless.
        float radius = Math.min(15, bottom - HEADER);
        outline.rewind();
        outline.moveTo(0, 16);
        outline.quadTo(0, 0, 16, 0);
        outline.lineTo(WIDTH - 16, 0);
        outline.quadTo(WIDTH, 0, WIDTH, 16);
        outline.lineTo(WIDTH, HEADER - 16);
        outline.quadTo(WIDTH, HEADER, WIDTH - 16, HEADER);
        outline.lineTo(TAIL, HEADER);
        outline.lineTo(TAIL, bottom - radius);
        outline.quadTo(TAIL, bottom, TAIL - radius, bottom);
        outline.lineTo(16, bottom);
        outline.quadTo(0, bottom, 0, bottom - 16);
        outline.close();
        paint.setColor(0x99000000); // 60% opacity
        canvas.drawPath(outline, paint);
    }

    private void drawSign(Canvas canvas, float x, float y, float diameter, int limit) {
        float radius = diameter / 2;
        paint.setColor(Color.WHITE);
        canvas.drawCircle(x, y, radius, paint);
        sign.draw(canvas, x - radius + 2, y - radius + 2, diameter - 4, limit);
    }

    private void drawRow(Canvas canvas, WazeData.Alert alert, String label, float y) {
        paint.setColor(Color.WHITE);
        if (alert.type == 8) {
            drawSign(canvas, 28, y, 38, alert.value);
        } else {
            Bitmap icon = icons.alert(alert);
            if (icon != null) {
                iconBounds.set(9, y - 19, 47, y + 19);
                canvas.drawBitmap(icon, null, iconBounds, paint);
            } else {
                paint.setTextSize(28);
                WazeSpeedometer.centered(canvas, paint, "!", 28, y);
            }
        }
        paint.setTypeface(digits);
        paint.setTextSize(23);
        float width = paint.measureText(label);
        if (width > 88) paint.setTextSize(23 * 88 / width);
        WazeSpeedometer.centered(canvas, paint, label, 93, y);
    }
}
