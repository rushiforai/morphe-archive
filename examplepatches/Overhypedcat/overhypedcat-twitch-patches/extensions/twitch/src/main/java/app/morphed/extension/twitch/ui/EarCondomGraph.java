package app.morphed.extension.twitch.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

import app.morphed.extension.twitch.musicfilter.EarCondomLevels;
import app.morphed.extension.twitch.settings.PatchSettings;

/**
 * The Ear condom's graph (as Mor's): how loud the stream was over the last seconds, newest at the right; the limit as
 * a line across it, and what went over it (what the limiter turned down) in the accent colour. As wide as it's given;
 * redrawn 20 times a second while it's on screen.
 */
public final class EarCondomGraph extends View {
    static final long SPAN_MS = 8_000;
    static final double TOP_DB = 0;
    static final double BOTTOM_DB = -60;
    private static final long FRAME_MS = 50;
    /** Levels further apart than this: the sound stopped between them (paused), drawn as silence. */
    public static final long GAP_MS = 250;
    private static final int ACCENT = 0xFF9146FF; // Twitch's purple

    private final Paint level = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint over = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint panel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path panelShape = new Path();
    private final android.graphics.RectF bounds = new android.graphics.RectF();
    private final Paint mask = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path outside = new Path(); // (everything but the panel: what the mask clears)
    private final Path area = new Path();
    private final long[] times = new long[512];
    private final double[] levels = new double[512];
    private final Runnable frame = this::invalidate;

    public EarCondomGraph(Context context, Theme theme) {
        super(context);
        level.setColor(theme.dark ? 0xFF5C5C66 : 0xFFB8B8C2);
        level.setStyle(Paint.Style.FILL);
        over.setColor(ACCENT);
        over.setStyle(Paint.Style.FILL);
        line.setColor(theme.text);
        line.setStyle(Paint.Style.FILL);
        panel.setColor(theme.dark ? 0xFF26262C : 0xFFEFEFF1);
        panel.setStyle(Paint.Style.FILL);
        mask.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_OUT));
        setContentDescription("Ear condom: the stream's loudness and the limit");
    }

    /** As tall as its width says (as Mor's: 18% of it), between 56 and 96 dp. */
    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        float density = getResources().getDisplayMetrics().density;
        int height = Math.round(Math.max(56 * density, Math.min(96 * density, width * 0.18f)));
        setMeasuredDimension(width, resolveSize(height, heightSpec));
    }

    /** Its panel's shape, made once per size. */
    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        bounds.set(0, 0, w, h);
        Squircle.path(bounds, Math.min(h / 4f, 12 * getResources().getDisplayMetrics().density), panelShape);
        outside.set(panelShape);
        outside.setFillType(Path.FillType.INVERSE_WINDING);
    }

    /** Where a level sits, from the top (0) to the bottom (height). */
    static float yOf(double db, float height) {
        double clamped = Math.min(TOP_DB, Math.max(BOTTOM_DB, db));
        return (float) ((TOP_DB - clamped) / (TOP_DB - BOTTOM_DB) * height);
    }

    /** Where a level told at t sits, from the left (0) to the right edge (width: now). */
    static float xOf(long t, long now, float width) {
        return width - (float) (now - t) / SPAN_MS * width;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth(), height = getHeight();
        if (width <= 0 || height <= 0) return;
        long now = SystemClock.uptimeMillis();
        int n = EarCondomLevels.since(now - SPAN_MS - FRAME_MS * 2, times, levels);
        float limitY = yOf(PatchSettings.earCondomDb(), height);
        // Panel, area and line drawn square on a layer, then cut to the squircle once: one antialiased edge
        // (a clip under an antialiased panel leaves a hairline of the panel's colour at the corners).
        int layer = canvas.saveLayer(bounds, null);
        canvas.drawRect(bounds, panel);
        if (n > 1) {
            area.rewind();
            area.moveTo(xOf(times[0], now, width), height);
            for (int i = 0; i < n; i++) {
                float x = xOf(times[i], now, width);
                if (i > 0 && times[i] - times[i - 1] > GAP_MS) { // (paused between: silence, not a ramp)
                    area.lineTo(xOf(times[i - 1], now, width), height);
                    area.lineTo(x, height);
                }
                area.lineTo(x, yOf(levels[i], height));
            }
            area.lineTo(xOf(times[n - 1], now, width), height);
            area.close();
            // under the limit: as heard; over it: what the limiter took off
            canvas.save();
            canvas.clipRect(0, limitY, width, height);
            canvas.drawPath(area, level);
            canvas.restore();
            canvas.save();
            canvas.clipRect(0, 0, width, limitY);
            canvas.drawPath(area, over);
            canvas.restore();
        }
        // (the line wholly inside the graph, at its top and bottom too)
        // (whole pixels: a crisp line)
        float thick = Math.max(1, Math.round(1.5f * getResources().getDisplayMetrics().density));
        float top = Math.round(Math.min(height - thick, Math.max(0, limitY - thick / 2)));
        canvas.drawRect(0, top, width, top + thick, line);
        canvas.drawPath(outside, mask); // (a mode acts only where its shape covers: so the corners are cut, not the panel kept)
        canvas.restoreToCount(layer);
        removeCallbacks(frame); // (one frame waiting at a time, however often it's drawn)
        if (isShown()) postDelayed(frame, FRAME_MS);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(frame);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(View changed, int visibility) {
        super.onVisibilityChanged(changed, visibility);
        removeCallbacks(frame);
        if (isShown()) invalidate();
    }
}
