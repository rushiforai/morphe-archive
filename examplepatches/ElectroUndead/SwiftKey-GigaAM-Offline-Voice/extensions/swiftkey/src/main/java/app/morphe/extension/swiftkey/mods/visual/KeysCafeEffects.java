package app.morphe.extension.swiftkey.mods.visual;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import app.morphe.extension.swiftkey.mods.settings.ModSettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Keys Cafe inspired pass-through touch & swipe effects overlay for SwiftKey.
 * Draws onto {@code android.R.id.inputArea}'s {@link android.view.ViewGroupOverlay}
 * so touches always pass cleanly into SwiftKey underneath.
 */
@SuppressWarnings("unused")
public final class KeysCafeEffects {
    public static final String EFFECT_SPARKS = "SPARKS";
    public static final String EFFECT_RIPPLE = "RIPPLE";
    public static final String EFFECT_BUBBLES = "BUBBLES";
    public static final String EFFECT_COMET = "COMET";
    public static final String EFFECT_NEON_GLOW = "NEON_GLOW";

    private static final float DENSITY = Resources.getSystem().getDisplayMetrics().density;
    private static final int MAX_BURSTS = 18;
    private static final int MAX_TRAIL_POINTS = 28;
    private static final long TRAIL_LIFE_MS = 320L;
    private static final int[] PALETTE = {
            0xFF2DD4BF, 0xFF38BDF8, 0xFF60A5FA, 0xFFA78BFA, 0xFFF472B6, 0xFF34D399
    };

    private static final Random RNG = new Random();
    private static WeakReference<ViewGroup> hostRef = new WeakReference<>(null);
    private static WeakReference<EffectsDrawable> drawableRef = new WeakReference<>(null);

    private KeysCafeEffects() {}

    /** Patched to return true by KeysCafeEffectsPatch when the Morphe patch is enabled. */
    public static boolean isPatchEnabled() {
        return false;
    }

    /** Strictly pass-through touch observer hooked via GigaAmVoiceHook's window callback. */
    public static void handleWindowTouch(InputMethodService ims, Window win, MotionEvent ev) {
        if (ims == null || win == null || ev == null) return;
        if (!isPatchEnabled() || !ModSettings.keysCafeEnabled()) return;

        int action = ev.getActionMasked();
        if (action != MotionEvent.ACTION_DOWN
                && action != MotionEvent.ACTION_POINTER_DOWN
                && action != MotionEvent.ACTION_MOVE) {
            return;
        }

        ViewGroup inputArea = win.getDecorView().findViewById(android.R.id.inputArea);
        if (inputArea == null || inputArea.getWidth() <= 0 || inputArea.getHeight() <= 0) return;

        int[] loc = new int[2];
        inputArea.getLocationOnScreen(loc);
        int idx = (action == MotionEvent.ACTION_POINTER_DOWN) ? ev.getActionIndex() : 0;
        float x = ev.getRawX(idx) - loc[0];
        float y = ev.getRawY(idx) - loc[1];
        if (x < 0 || y < 0 || x > inputArea.getWidth() || y > inputArea.getHeight()) return;

        EffectsDrawable d = ensureOverlay(inputArea);
        if (d == null) return;

        String effect = ModSettings.keysCafeEffect();
        long now = SystemClock.uptimeMillis();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            d.addBurst(x, y, now, effect);
        } else if (action == MotionEvent.ACTION_MOVE && EFFECT_COMET.equals(effect)) {
            d.addTrailPoint(x, y, now);
        }
    }

    private static EffectsDrawable ensureOverlay(ViewGroup inputArea) {
        ViewGroup prevHost = hostRef.get();
        EffectsDrawable prev = drawableRef.get();
        if (prevHost == inputArea && prev != null) {
            prev.setBounds(0, 0, inputArea.getWidth(), inputArea.getHeight());
            return prev;
        }
        if (prevHost != null && prev != null) {
            try {
                prevHost.getOverlay().remove(prev);
            } catch (Throwable ignored) {}
        }
        EffectsDrawable d = new EffectsDrawable(inputArea);
        d.setBounds(0, 0, inputArea.getWidth(), inputArea.getHeight());
        inputArea.getOverlay().add(d);
        hostRef = new WeakReference<>(inputArea);
        drawableRef = new WeakReference<>(d);
        return d;
    }

    private static final class Burst {
        final float x;
        final float y;
        final long startMs;
        final long durationMs;
        final int color;
        final String effect;
        final float[] angles;
        final float[] speeds;

        Burst(float x, float y, long startMs, String effect) {
            this.x = x;
            this.y = y;
            this.startMs = startMs;
            this.effect = effect != null ? effect : EFFECT_SPARKS;
            this.color = PALETTE[RNG.nextInt(PALETTE.length)];
            if (EFFECT_BUBBLES.equals(this.effect)) {
                this.durationMs = 560L;
                this.angles = new float[5];
                this.speeds = new float[5];
                for (int i = 0; i < 5; i++) {
                    angles[i] = (RNG.nextFloat() - 0.5f) * 32f * DENSITY;
                    speeds[i] = (34f + RNG.nextFloat() * 44f) * DENSITY;
                }
            } else if (EFFECT_SPARKS.equals(this.effect)) {
                this.durationMs = 380L;
                this.angles = new float[8];
                this.speeds = new float[8];
                for (int i = 0; i < 8; i++) {
                    angles[i] = (float) (i * (Math.PI * 2.0 / 8.0) + (RNG.nextFloat() - 0.5f) * 0.4f);
                    speeds[i] = (26f + RNG.nextFloat() * 34f) * DENSITY;
                }
            } else {
                this.durationMs = EFFECT_NEON_GLOW.equals(this.effect) ? 420L : 340L;
                this.angles = null;
                this.speeds = null;
            }
        }
    }

    private static final class TrailPoint {
        final float x;
        final float y;
        final long timeMs;
        final int color;

        TrailPoint(float x, float y, long timeMs, int color) {
            this.x = x;
            this.y = y;
            this.timeMs = timeMs;
            this.color = color;
        }
    }

    private static final class EffectsDrawable extends Drawable {
        private final WeakReference<ViewGroup> hostRef;
        private final List<Burst> bursts = new ArrayList<>();
        private final List<TrailPoint> trail = new ArrayList<>();
        private static final PorterDuffXfermode SCREEN_XFER = new PorterDuffXfermode(PorterDuff.Mode.SCREEN);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private int trailColorIdx = 0;

        EffectsDrawable(ViewGroup host) {
            this.hostRef = new WeakReference<>(host);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
        }

        void addBurst(float x, float y, long now, String effect) {
            if (EFFECT_COMET.equals(effect)) {
                addTrailPoint(x, y, now);
                return;
            }
            if (bursts.size() >= MAX_BURSTS) {
                bursts.remove(0);
            }
            bursts.add(new Burst(x, y, now, effect));
            scheduleFrame();
        }

        void addTrailPoint(float x, float y, long now) {
            if (trail.size() >= MAX_TRAIL_POINTS) {
                trail.remove(0);
            }
            int c = PALETTE[(trailColorIdx++) % PALETTE.length];
            trail.add(new TrailPoint(x, y, now, c));
            scheduleFrame();
        }

        private void scheduleFrame() {
            ViewGroup host = hostRef.get();
            if (host != null) {
                host.postInvalidateOnAnimation();
            } else {
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            boolean active = false;

            // 1. Draw bursts
            for (int i = bursts.size() - 1; i >= 0; i--) {
                Burst b = bursts.get(i);
                float t = (now - b.startMs) / (float) b.durationMs;
                if (t >= 1f) {
                    bursts.remove(i);
                    continue;
                }
                if (t < 0f) t = 0f;
                float ease = 1f - (1f - t) * (1f - t);
                int alpha = Math.max(0, Math.min(255, Math.round((1f - t) * 220f)));
                int rgb = b.color & 0x00FFFFFF;

                if (EFFECT_SPARKS.equals(b.effect) && b.angles != null) {
                    fillPaint.setShader(null);
                    fillPaint.setColor((alpha << 24) | rgb);
                    for (int p = 0; p < b.angles.length; p++) {
                        float dist = ease * b.speeds[p];
                        float px = b.x + (float) Math.cos(b.angles[p]) * dist;
                        float py = b.y + (float) Math.sin(b.angles[p]) * dist + t * t * 14f * DENSITY;
                        float r = (3.4f - 2.0f * t) * DENSITY;
                        canvas.drawCircle(px, py, Math.max(1f, r), fillPaint);
                    }
                } else if (EFFECT_BUBBLES.equals(b.effect) && b.angles != null) {
                    strokePaint.setColor((alpha << 24) | rgb);
                    strokePaint.setStrokeWidth(1.8f * DENSITY);
                    for (int p = 0; p < b.angles.length; p++) {
                        float px = b.x + b.angles[p] * ease;
                        float py = b.y - b.speeds[p] * ease;
                        float r = (3.5f + 5.5f * ease) * DENSITY;
                        canvas.drawCircle(px, py, r, strokePaint);
                    }
                } else if (EFFECT_NEON_GLOW.equals(b.effect)) {
                    // Backlit Keys Cafe nebula bloom: SCREEN blend directly against the keyboard
                    // canvas keeps white key legends crisp while illuminating the dark backdrop
                    // and gaps around the pressed key.
                    float outerR = (38f + 56f * ease) * DENSITY;
                    float innerR = (16f + 24f * ease) * DENSITY;
                    int outerCenter = (Math.round(alpha * 0.72f) << 24) | rgb;
                    int innerCenter = (Math.round(alpha * 0.92f) << 24) | rgb;
                    int edge = rgb;
                    fillPaint.setXfermode(SCREEN_XFER);
                    fillPaint.setShader(new RadialGradient(b.x, b.y, outerR, outerCenter, edge, Shader.TileMode.CLAMP));
                    canvas.drawCircle(b.x, b.y, outerR, fillPaint);
                    fillPaint.setShader(new RadialGradient(b.x, b.y, innerR, innerCenter, edge, Shader.TileMode.CLAMP));
                    canvas.drawCircle(b.x, b.y, innerR, fillPaint);
                    fillPaint.setShader(null);
                    fillPaint.setXfermode(null);
                } else {
                    // RIPPLE
                    float r = (8f + 36f * ease) * DENSITY;
                    strokePaint.setColor((alpha << 24) | rgb);
                    strokePaint.setStrokeWidth((3.2f - 2.2f * t) * DENSITY);
                    canvas.drawCircle(b.x, b.y, r, strokePaint);
                }
                active = true;
            }

            // 2. Draw comet trail
            for (int i = trail.size() - 1; i >= 0; i--) {
                if (now - trail.get(i).timeMs >= TRAIL_LIFE_MS) {
                    trail.remove(i);
                }
            }
            if (trail.size() >= 2) {
                active = true;
                for (int i = 1; i < trail.size(); i++) {
                    TrailPoint a = trail.get(i - 1);
                    TrailPoint b = trail.get(i);
                    float life = 1f - (now - b.timeMs) / (float) TRAIL_LIFE_MS;
                    if (life <= 0f) continue;
                    int alpha = Math.max(0, Math.min(255, Math.round(life * 220f)));
                    strokePaint.setColor((alpha << 24) | (b.color & 0x00FFFFFF));
                    strokePaint.setStrokeWidth((1.5f + 6.5f * life) * DENSITY);
                    canvas.drawLine(a.x, a.y, b.x, b.y, strokePaint);
                }
            }

            if (active) {
                scheduleFrame();
            }
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter cf) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
