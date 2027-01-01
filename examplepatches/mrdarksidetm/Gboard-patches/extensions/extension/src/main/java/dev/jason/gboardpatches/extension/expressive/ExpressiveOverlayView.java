package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Non-intercepting overlay view inside Gboard drawing touch trails and particle bursts. */
public final class ExpressiveOverlayView extends View {
    private static final int MAX_PARTICLES = 180;
    private static final int MAX_TRAIL_POINTS = 28;
    private static final long TRAIL_LIFETIME_MS = 450L;
    private static final long PARTICLE_LIFETIME_MS = 720L;

    private static final class TrailPoint {
        final float x;
        final float y;
        final long timeMs;

        TrailPoint(float x, float y, long timeMs) {
            this.x = x;
            this.y = y;
            this.timeMs = timeMs;
        }
    }

    private static final class Particle {
        float x;
        float y;
        float vx;
        float vy;
        float radius;
        int color;
        long bornMs;
    }

    private final List<TrailPoint> trail = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private ExpressiveConfig.Snapshot snapshot;
    private int trailColor = 0x992F6BFF;
    private long lastStepMs;
    private boolean animating;

    public ExpressiveOverlayView(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void updateSnapshot(ExpressiveConfig.Snapshot snapshot, int resolvedTrailColor) {
        this.snapshot = snapshot;
        this.trailColor = resolvedTrailColor != 0 ? resolvedTrailColor : 0x992F6BFF;
    }

    public void onTouchPoint(float x, float y, boolean emitBurst) {
        if (snapshot == null || !snapshot.enabled) return;
        long now = SystemClock.uptimeMillis();
        if (snapshot.touchTrailEnabled) {
            synchronized (trail) {
                trail.add(new TrailPoint(x, y, now));
                while (trail.size() > MAX_TRAIL_POINTS) {
                    trail.remove(0);
                }
            }
        }
        if (emitBurst && snapshot.particlesEnabled) {
            emitParticles(x, y, 14, snapshot.particleColor);
        }
        ensureAnimating();
    }

    public void emitParticles(float x, float y, int count, int baseColor) {
        long now = SystemClock.uptimeMillis();
        int color = baseColor != 0 ? baseColor : 0xFFFFB74D;
        synchronized (particles) {
            for (int i = 0; i < count; i++) {
                if (particles.size() >= MAX_PARTICLES) {
                    particles.remove(0);
                }
                double angle = random.nextDouble() * Math.PI * 2.0;
                float speed = 90f + random.nextFloat() * 240f;
                Particle p = new Particle();
                p.x = x;
                p.y = y;
                p.vx = (float) Math.cos(angle) * speed;
                p.vy = (float) Math.sin(angle) * speed - 90f;
                p.radius = 4f + random.nextFloat() * 6f;
                p.color = color;
                p.bornMs = now;
                particles.add(p);
            }
        }
        ensureAnimating();
    }

    private void ensureAnimating() {
        if (!animating) {
            animating = true;
            lastStepMs = SystemClock.uptimeMillis();
            postInvalidateOnAnimation();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (snapshot == null || !snapshot.enabled) {
            animating = false;
            return;
        }
        long now = SystemClock.uptimeMillis();
        float dt = Math.min(0.05f, Math.max(0.001f, (now - lastStepMs) / 1000f));
        lastStepMs = now;

        boolean hasActive = false;

        // Draw glow trail
        synchronized (trail) {
            Iterator<TrailPoint> it = trail.iterator();
            while (it.hasNext()) {
                TrailPoint tp = it.next();
                long age = now - tp.timeMs;
                if (age > TRAIL_LIFETIME_MS) {
                    it.remove();
                    continue;
                }
                hasActive = true;
                float frac = 1f - (age / (float) TRAIL_LIFETIME_MS);
                float r = 24f + 22f * frac;
                int c0 = ExpressiveConfig.Snapshot.withAlpha(trailColor, 0.55f * frac);
                paint.setShader(new RadialGradient(tp.x, tp.y, r,
                        new int[]{c0, Color.TRANSPARENT}, null, Shader.TileMode.CLAMP));
                canvas.drawCircle(tp.x, tp.y, r, paint);
            }
            paint.setShader(null);
        }

        // Step and draw particles
        synchronized (particles) {
            Iterator<Particle> it = particles.iterator();
            while (it.hasNext()) {
                Particle p = it.next();
                long age = now - p.bornMs;
                if (age > PARTICLE_LIFETIME_MS) {
                    it.remove();
                    continue;
                }
                hasActive = true;
                p.vy += 460f * dt;
                p.x += p.vx * dt;
                p.y += p.vy * dt;
                float frac = 1f - (age / (float) PARTICLE_LIFETIME_MS);
                paint.setColor(ExpressiveConfig.Snapshot.withAlpha(p.color, frac));
                canvas.drawCircle(p.x, p.y, p.radius * (0.4f + 0.6f * frac), paint);
            }
        }

        if (hasActive) {
            postInvalidateOnAnimation();
        } else {
            animating = false;
        }
    }
}
