package app.morphe.extension.swiftkey.mods.visual;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.Log;
import android.view.ViewGroup;

import app.morphe.extension.swiftkey.mods.settings.ModSettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * Liquid Glass press feedback drawn over the KeyboardFrame: a springy glass drop around the
 * pressed key (jelly) and a refracting lens highlight with a chromatic fringe (lens).
 * SwiftKey gives no key-up hook here, so the release is timed after a short hold.
 */
final class GlassPress {
    private static final String TAG = "GlassPress";
    private static final long DOWN_MS = 90;
    private static final long HOLD_MS = 70;
    private static final long RELEASE_MS = 460;
    private static final long TOTAL_MS = DOWN_MS + HOLD_MS + RELEASE_MS;
    private static final long FRAME_INTERVAL_MS = 16L;
    private static final int MAX_PRESSES = 6;
    private static final int LENS_SPRITE_SIZE = 64;
    private static float cachedDensity = -1f;
    private static Bitmap lensSprite;

    private static float density() {
        if (cachedDensity > 0f) return cachedDensity;
        Resources res = Resources.getSystem();
        float d = (res != null && res.getDisplayMetrics() != null) ? res.getDisplayMetrics().density : 1f;
        cachedDensity = d > 0f ? d : 1f;
        return cachedDensity;
    }

    private static Bitmap getLensSprite() {
        if (lensSprite != null && !lensSprite.isRecycled()) return lensSprite;
        Bitmap bmp = Bitmap.createBitmap(LENS_SPRITE_SIZE, LENS_SPRITE_SIZE, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float half = LENS_SPRITE_SIZE * 0.5f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(half, half, half,
                new int[] { 0x00FFFFFF, 0x40FFFFFF, 0xFFFFFFFF, 0x00FFFFFF },
                new float[] { 0f, 0.6f, 0.86f, 1f }, Shader.TileMode.CLAMP));
        c.drawCircle(half, half, half, p);
        lensSprite = bmp;
        return bmp;
    }

    private static WeakReference<Overlay> overlayRef = new WeakReference<>(null);
    private static WeakReference<ViewGroup> frameRef = new WeakReference<>(null);

    private GlassPress() {
    }

    static boolean wanted() {
        return KeyDrawHook.liquidGlassActive() && (ModSettings.glassJelly() || ModSettings.glassLens());
    }

    static void start(ViewGroup frame, RectF rect, float[] radii) {
        try {
            Overlay overlay = overlayRef.get();
            if (overlay == null || frameRef.get() != frame || overlay.getCallback() == null) {
                ViewGroup old = frameRef.get();
                if (overlay != null && old != null) old.getOverlay().remove(overlay);
                overlay = new Overlay(frame);
                frame.getOverlay().add(overlay);
                overlayRef = new WeakReference<>(overlay);
                frameRef = new WeakReference<>(frame);
            }
            overlay.setBounds(0, 0, frame.getWidth(), frame.getHeight());
            overlay.add(new Press(new RectF(rect), radii.clone(), SystemClock.uptimeMillis()));
        } catch (Throwable t) {
            Log.e(TAG, "Could not start the glass press", t);
        }
    }

    /** Press amount over time: eases in, holds, then springs back with an overshoot. */
    static float pressAt(long elapsed, boolean spring) {
        if (elapsed < DOWN_MS) {
            float t = elapsed / (float) DOWN_MS;
            return 1f - (1f - t) * (1f - t) * (1f - t);
        }
        if (elapsed < DOWN_MS + HOLD_MS) return 1f;
        float r = (elapsed - DOWN_MS - HOLD_MS) / (float) RELEASE_MS;
        if (r >= 1f) return 0f;
        if (spring) return (float) (Math.exp(-4.5 * r) * Math.cos(2.6 * Math.PI * r));
        return (1f - r) * (1f - r);
    }

    private static final class Press {
        final RectF rect;
        final float[] radii;
        final long start;

        Press(RectF rect, float[] radii, long start) {
            this.rect = rect;
            this.radii = radii;
            this.start = start;
        }
    }

    private static final class Overlay extends Drawable {
        private final WeakReference<ViewGroup> hostRef;
        private final ArrayList<Press> presses = new ArrayList<>(MAX_PRESSES);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint lensPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final RectF bubble = new RectF();
        private final RectF lensDst = new RectF();
        private boolean frameScheduled;
        private final Runnable frameTick = new Runnable() {
            @Override
            public void run() {
                frameScheduled = false;
                invalidateSelf();
            }
        };

        Overlay(ViewGroup host) {
            this.hostRef = new WeakReference<>(host);
            rim.setStyle(Paint.Style.STROKE);
        }

        void add(Press press) {
            if (presses.size() >= MAX_PRESSES) presses.remove(0);
            presses.add(press);
            scheduleFrame(true);
        }

        private void scheduleFrame(boolean immediate) {
            ViewGroup host = hostRef.get();
            if (host == null) {
                invalidateSelf();
                return;
            }
            if (!frameScheduled) {
                frameScheduled = true;
                if (immediate) {
                    host.postOnAnimation(frameTick);
                } else {
                    host.postDelayed(frameTick, FRAME_INTERVAL_MS);
                }
            }
        }

        @Override
        public void draw(Canvas canvas) {
            if (presses.isEmpty()) return;
            try {
                long now = SystemClock.uptimeMillis();
                for (int i = 0; i < presses.size(); ) {
                    Press press = presses.get(i);
                    long elapsed = now - press.start;
                    if (elapsed >= TOTAL_MS || !KeyDrawHook.liquidGlassActive()) {
                        presses.remove(i);
                        continue;
                    }
                    drawPress(canvas, press, Math.max(0, elapsed));
                    i++;
                }
            } catch (Throwable t) {
                Log.e(TAG, "Could not draw the glass press", t);
                presses.clear();
            }
            if (!presses.isEmpty()) scheduleFrame(false);
        }

        private void drawPress(Canvas canvas, Press press, long elapsed) {
            boolean jelly = ModSettings.glassJelly();
            boolean lens = ModSettings.glassLens();
            float squish = ModSettings.glassPressSquish();
            float edge = ModSettings.glassEdge();
            float tint = ModSettings.glassTint();
            float disp = ModSettings.glassDispersion();
            float refraction = ModSettings.glassRefraction();

            float p = pressAt(elapsed, jelly);
            float strength = Math.min(1f, Math.abs(p));
            RectF key = press.rect;
            float w = key.width();
            float h = key.height();

            // Squash and stretch: wider and flatter while pressed, the reverse on the rebound.
            float grow = jelly ? 0.14f * squish * p : 0.05f * squish * Math.max(p, 0f);
            float gx = w * grow;
            float gy = h * grow * 0.55f;
            bubble.set(key.left - gx, key.top - gy, key.right + gx, key.bottom + gy);
            float rx = press.radii[0] * (1f + grow);
            float ry = press.radii[1] * (1f + grow);

            int tintColor = (KeysCafeEffects.isPatchEnabled() && ModSettings.keysCafeEnabled())
                    ? KeysCafeEffects.lastTapColor() : 0xFFCFE9FF;
            fill.setColor(alpha(tintColor, 68 * tint * strength));
            canvas.drawRoundRect(bubble, rx, ry, fill);

            float dp = density();
            float stroke = Math.max(1f, dp * 1.25f);
            rim.setStrokeWidth(stroke);
            rim.setColor(alpha(0xFFFFFF, 210 * edge * strength));
            canvas.drawRoundRect(bubble, rx, ry, rim);

            if (lens) {
                float cx = key.centerX();
                float cy = key.centerY();
                float radius = Math.min(w, h) * (0.35f + 0.45f * refraction) * (0.85f + 0.15f * strength);
                lensPaint.setAlpha(Math.max(0, Math.min(255, Math.round(125 * edge * strength))));
                lensDst.set(cx - radius, cy - radius, cx + radius, cy + radius);
                canvas.drawBitmap(getLensSprite(), null, lensDst, lensPaint);
                if (disp > 0f) {
                    float shift = dp * (0.5f + 2.5f * disp) * strength;
                    rim.setStrokeWidth(Math.max(1f, dp * 1.4f));
                    rim.setColor(alpha(0x4ECBFF, 170 * disp * strength));
                    canvas.drawCircle(cx - shift, cy, radius * 0.86f, rim);
                    rim.setColor(alpha(0xFF78B5, 170 * disp * strength));
                    canvas.drawCircle(cx + shift, cy, radius * 0.86f, rim);
                }
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static int alpha(int rgb, float a) {
        int v = Math.max(0, Math.min(255, Math.round(a)));
        return (v << 24) | (rgb & 0xFFFFFF);
    }
}
