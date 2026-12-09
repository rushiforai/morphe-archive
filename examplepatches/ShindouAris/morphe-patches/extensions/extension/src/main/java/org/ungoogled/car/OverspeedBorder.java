package org.ungoogled.car;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.animation.AccelerateDecelerateInterpolator;

/** Flashes around the visible car map while the active speed source reports speeding. */
public final class OverspeedBorder {
    private static final long HALF_PERIOD_MS = 680;
    private static final long FADE_OUT_MS = 500;
    private static final long FRAME_DELAY_MS = 33;
    private static final float MIN_ALPHA = 0.28f;
    private static final float DEPTH_FRACTION = 0.16f;
    private static final int EDGE_RGB = 0x00FF1A1A;
    private static final int EDGE_ALPHA = 0x78;
    private static final int MAX_TEXTURE_SIDE = 256;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable redraw;
    private final AccelerateDecelerateInterpolator ease = new AccelerateDecelerateInterpolator();
    private final Runnable frame = this::advance;
    private Object nativeSpeedometer;
    private boolean flashing;
    private long animationStart;
    private float fadeStart;
    private volatile float opacity;

    // Drawn on FrameRelay's output thread. Rebuild the texture only when the viewport changes.
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect viewport = new Rect();
    private Bitmap vignette;

    OverspeedBorder(Runnable redraw) {
        this.redraw = redraw;
    }

    void setFlashing(boolean flashing) {
        if (this.flashing == flashing) return;
        this.flashing = flashing;
        main.removeCallbacks(frame);
        animationStart = SystemClock.uptimeMillis();
        fadeStart = opacity;
        advance();
    }

    void clear() {
        if (!flashing && opacity == 0f) return;
        flashing = false;
        main.removeCallbacks(frame);
        opacity = 0f;
        redraw.run();
    }

    private void advance() {
        long elapsed = SystemClock.uptimeMillis() - animationStart;
        if (flashing) {
            float phase = (elapsed % (2 * HALF_PERIOD_MS)) / (float) HALF_PERIOD_MS;
            float progress = 1f - Math.abs(1f - phase);
            opacity = MIN_ALPHA + (1f - MIN_ALPHA) * ease.getInterpolation(progress);
        } else {
            float progress = Math.min(1f, elapsed / (float) FADE_OUT_MS);
            opacity = fadeStart * (1f - ease.getInterpolation(progress));
        }
        redraw.run();
        if (flashing || opacity > 0f) main.postDelayed(frame, FRAME_DELAY_MS);
    }

    void draw(Canvas canvas, Rect area) {
        int alpha = Math.round(255 * opacity);
        if (alpha == 0 || area.isEmpty()) return;
        if (!viewport.equals(area)) {
            vignette = createVignette(area.width(), area.height());
            viewport.set(area);
        }
        paint.setAlpha(alpha);
        canvas.drawBitmap(vignette, null, area, paint);
    }

    /** Use the nearest edge at each point so the gradient stays continuous through the corners. */
    private static Bitmap createVignette(int width, int height) {
        float scale = Math.min(1f, MAX_TEXTURE_SIDE / (float) Math.max(width, height));
        int textureWidth = Math.max(1, Math.round(width * scale));
        int textureHeight = Math.max(1, Math.round(height * scale));
        float stepX = width / (float) textureWidth;
        float stepY = height / (float) textureHeight;
        float depth = Math.min(width, height) * DEPTH_FRACTION;
        int[] colors = new int[textureWidth * textureHeight];
        for (int y = 0; y < textureHeight; y++) {
            float distanceY = (Math.min(y, textureHeight - 1 - y) + 0.5f) * stepY;
            for (int x = 0; x < textureWidth; x++) {
                float distanceX = (Math.min(x, textureWidth - 1 - x) + 0.5f) * stepX;
                float distance = Math.min(distanceX, distanceY);
                float remaining = Math.max(0f, 1f - distance / depth);
                int alpha = Math.round(EDGE_ALPHA * remaining * remaining);
                colors[y * textureWidth + x] = (alpha << 24) | EDGE_RGB;
            }
        }
        return Bitmap.createBitmap(colors, textureWidth, textureHeight, Bitmap.Config.ARGB_8888);
    }

    boolean isOverLimit(WazeData data) {
        if (data != null && data.speed >= 0 && data.limit > 0) return data.speed > data.limit;
        return nativeSpeedometer != null && nativeOverLimit(nativeSpeedometer);
    }

    /** Rewritten to compare the two values in Maps' native speedometer units. */
    private static boolean nativeOverLimit(Object speedometer) { return false; }

    /** Called when the projected Maps UI binds or unbinds its own speedometer. */
    public static void bindNativeSpeedometer(Object speedometer, boolean bound) {
        MapsCarScreen screen = CarVehicle.activeScreen();
        if (screen != null) screen.setNativeSpeedometer(speedometer, bound);
    }

    void setNativeSpeedometer(Object speedometer, boolean bound) {
        if (bound) nativeSpeedometer = speedometer;
        else if (nativeSpeedometer == speedometer) nativeSpeedometer = null;
    }
}
