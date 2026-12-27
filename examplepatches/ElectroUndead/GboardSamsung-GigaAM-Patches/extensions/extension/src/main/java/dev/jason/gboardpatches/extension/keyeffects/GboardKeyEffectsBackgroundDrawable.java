package dev.jason.gboardpatches.extension.keyeffects;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassRuntime;
import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Custom animated Drawable attached as the background of Gboard's SoftKeyboardView / keyboard body
 * so all 8 Keys Cafe Keyboard effects render UNDERNEATH the keycap grid — peeking vividly through
 * gaps between keys without ever fogging or washing out keycaps or key labels.
 *
 * Delegates first to the original background Drawable so Gboard themes, Frosted Glass, and AMOLED
 * Black remain 100% intact.
 */
public final class GboardKeyEffectsBackgroundDrawable extends DrawableWrapper {
    private static final int MAX_ACTIVE = 24;

    private final WeakReference<View> hostViewRef;
    private final Context appContext;
    private final List<ActiveEffect> activeEffects = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF tempRect = new RectF();
    private final Path keyCutoutPath = new Path();
    private boolean keyCutoutHasPath = false;
    private long keyCutoutUpdatedAtMs = 0L;
    private int keyCutoutWidth = -1;
    private int keyCutoutHeight = -1;
    private int colorStep = 0;

    public GboardKeyEffectsBackgroundDrawable(Drawable delegate, View hostView) {
        super(delegate);
        this.hostViewRef = new WeakReference<>(hostView);
        this.appContext = hostView != null ? hostView.getContext().getApplicationContext() : null;
    }

    public Drawable getDelegate() {
        return getDrawable();
    }

    public void spawn(float localX, float localY, int mode, int palette, int intensity) {
        if (mode == GboardKeyEffectsSettings.EFFECT_OFF) {
            return;
        }
        int step = colorStep++;
        int c1 = pickColor(appContext, palette, step);
        int c2 = pickColor(appContext, palette, step + 1);
        int c3 = pickColor(appContext, palette, step + 2);
        long now = SystemClock.uptimeMillis();
        long durationMs;
        switch (mode) {
            case GboardKeyEffectsSettings.EFFECT_WATERCOLOR:
            case GboardKeyEffectsSettings.EFFECT_WATERCOLOR_WAVE:
                durationMs = 760L;
                break;
            case GboardKeyEffectsSettings.EFFECT_COLOR_WAVE:
            case GboardKeyEffectsSettings.EFFECT_COLOR_SWEEP:
                durationMs = 680L;
                break;
            case GboardKeyEffectsSettings.EFFECT_BLOSSOM:
            case GboardKeyEffectsSettings.EFFECT_BUBBLES:
                durationMs = 720L;
                break;
            default:
                durationMs = 640L;
                break;
        }
        if (activeEffects.size() >= MAX_ACTIVE) {
            activeEffects.remove(0);
        }
        activeEffects.add(new ActiveEffect(
                localX, localY, mode, c1, c2, c3,
                Math.max(0.2f, Math.min(1.0f, intensity / 100f)),
                now, durationMs, now ^ (step * 0x9E3779B9L)));
        requestNextFrame();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        super.draw(canvas);
        if (activeEffects.isEmpty()) {
            return;
        }
        View host = hostViewRef.get();
        if (host == null || !host.isAttachedToWindow() || !host.isShown()
                || host.getWindowVisibility() != View.VISIBLE) {
            activeEffects.clear();
            return;
        }
        long now = SystemClock.uptimeMillis();
        float density = host.getResources().getDisplayMetrics().density;
        float baseRadius = 78f * density;

        int save = canvas.save();
        canvas.clipRect(b);
        if (Build.VERSION.SDK_INT >= 26
                && appContext != null
                && GboardLiquidGlassSettings.isEnabled(appContext)) {
            int w = b.width();
            int h = b.height();
            if (keyCutoutWidth != w || keyCutoutHeight != h
                    || (now - keyCutoutUpdatedAtMs) >= 200L) {
                keyCutoutPath.reset();
                keyCutoutHasPath = GboardLiquidGlassRuntime.appendVisibleKeyCapsToPath(host, keyCutoutPath);
                keyCutoutWidth = w;
                keyCutoutHeight = h;
                keyCutoutUpdatedAtMs = now;
            }
            if (keyCutoutHasPath) {
                canvas.clipOutPath(keyCutoutPath);
            }
        }
        Iterator<ActiveEffect> it = activeEffects.iterator();
        while (it.hasNext()) {
            ActiveEffect e = it.next();
            float p = (now - e.startMs) / (float) e.durationMs;
            if (p >= 1f) {
                it.remove();
                continue;
            }
            if (p < 0f) p = 0f;
            drawEffect(canvas, paint, tempRect, e.x, e.y, baseRadius,
                    b.width(), b.height(), e.mode, e.c1, e.c2, e.c3,
                    p, e.alphaScale, e.seed, density);
        }
        canvas.restoreToCount(save);

        if (!activeEffects.isEmpty()) {
            requestNextFrame();
        }
    }

    private void requestNextFrame() {
        View host = hostViewRef.get();
        if (host != null && host.isAttachedToWindow() && host.isShown()
                && host.getWindowVisibility() == View.VISIBLE) {
            host.postInvalidateOnAnimation();
        } else {
            activeEffects.clear();
        }
    }



    /**
     * Shared deterministic renderer for all 8 Keys Cafe Keyboard underlay effects.
     * Used by BOTH the real Gboard keyboard background AND the Settings Studio preview/tiles.
     */
    public static void drawEffect(
            Canvas canvas,
            Paint paint,
            RectF tempRect,
            float cx,
            float cy,
            float baseRadius,
            float surfaceWidth,
            float surfaceHeight,
            int mode,
            int c1,
            int c2,
            int c3,
            float progress,
            float alphaScale,
            long seed,
            float density) {
        float fade = (float) Math.pow(1f - progress, 1.35);
        float easeOut = 1f - (1f - progress) * (1f - progress);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);

        switch (mode) {
            case GboardKeyEffectsSettings.EFFECT_SPLASH: {
                // 1. Paint Splatter: vibrant organic droplets & paint splashes bursting behind keys
                int coreAlpha = clampAlpha(210 * fade * alphaScale);
                float coreR = baseRadius * (0.28f + 0.55f * easeOut);
                paint.setShader(new RadialGradient(
                        cx, cy, Math.max(1f, coreR),
                        new int[] {withAlpha(c1, coreAlpha), withAlpha(c2, coreAlpha / 2), 0},
                        new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(cx, cy, coreR, paint);
                paint.setShader(null);

                int count = 11;
                for (int i = 0; i < count; i++) {
                    float h = hash01(seed, i * 17 + 3);
                    float angle = (float) (i * (Math.PI * 2.0 / count) + (h - 0.5f) * 0.45f);
                    float dist = baseRadius * (0.25f + (0.65f + 0.55f * h) * easeOut);
                    float dx = cx + (float) Math.cos(angle) * dist;
                    float dy = cy + (float) Math.sin(angle) * dist;
                    float dropR = baseRadius * (0.12f + 0.14f * hash01(seed, i * 29 + 7)) * (1f - 0.35f * progress);
                    int col = (i % 3 == 0) ? c1 : ((i % 3 == 1) ? c2 : c3);
                    paint.setColor(withAlpha(col, clampAlpha(235 * fade * alphaScale)));
                    canvas.drawCircle(dx, dy, dropR, paint);
                }
                break;
            }
            case GboardKeyEffectsSettings.EFFECT_BUBBLES: {
                // 2. Bubbles / Floating colored dots radiating outward under the keys
                int count = 9;
                for (int i = 0; i < count; i++) {
                    float h = hash01(seed, i * 31 + 5);
                    float angle = (float) (i * (Math.PI * 2.0 / count) + h * 0.5f);
                    float dist = baseRadius * (0.22f + (0.75f + 0.45f * h) * easeOut);
                    float bx = cx + (float) Math.cos(angle) * dist;
                    float by = cy + (float) Math.sin(angle) * dist - baseRadius * 0.18f * progress;
                    float br = baseRadius * (0.14f + 0.13f * hash01(seed, i * 13 + 11))
                            * (0.65f + 0.45f * (float) Math.sin(progress * Math.PI));
                    int col = (i % 3 == 0) ? c1 : ((i % 3 == 1) ? c2 : c3);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(withAlpha(col, clampAlpha(165 * fade * alphaScale)));
                    canvas.drawCircle(bx, by, br, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(Math.max(1.2f, 1.5f * density));
                    paint.setColor(withAlpha(col, clampAlpha(230 * fade * alphaScale)));
                    canvas.drawCircle(bx, by, br, paint);
                }
                paint.setStyle(Paint.Style.FILL);
                break;
            }
            case GboardKeyEffectsSettings.EFFECT_WATERCOLOR: {
                // 3. Soft Watercolor Bloom (exact lush multi-lobe pastel cloud from Samsung Keys Cafe)
                float cloudR = baseRadius * (0.50f + 0.95f * easeOut);
                int[] lobeColors = {c1, c2, c3, c1, c2};
                float[][] offsets = {
                        {0f, 0f, 1.0f},
                        {-0.36f, -0.26f, 0.78f},
                        {0.38f, -0.20f, 0.74f},
                        {-0.26f, 0.34f, 0.72f},
                        {0.30f, 0.30f, 0.76f}
                };
                for (int i = 0; i < offsets.length; i++) {
                    float jitter = (hash01(seed, i * 23 + 1) - 0.5f) * 0.18f;
                    float lx = cx + (offsets[i][0] + jitter) * cloudR * 0.75f;
                    float ly = cy + (offsets[i][1] - jitter) * cloudR * 0.75f;
                    float lr = Math.max(1f, cloudR * offsets[i][2]);
                    int a = clampAlpha((i == 0 ? 225 : 185) * fade * alphaScale);
                    paint.setShader(new RadialGradient(
                            lx, ly, lr,
                            new int[] {withAlpha(lobeColors[i], a),
                                    withAlpha(lobeColors[i], (int) (a * 0.58f)), 0},
                            new float[] {0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
                    canvas.drawCircle(lx, ly, lr, paint);
                }
                paint.setShader(null);
                break;
            }
            case GboardKeyEffectsSettings.EFFECT_SOFT_HALO: {
                // 4. Soft Radial Halo expanding smoothly behind the pressed key and neighbors
                float r = Math.max(1f, baseRadius * (0.45f + 1.05f * easeOut));
                int a1 = clampAlpha(235 * fade * alphaScale);
                int a2 = clampAlpha(140 * fade * alphaScale);
                paint.setShader(new RadialGradient(
                        cx, cy, r,
                        new int[] {withAlpha(c1, a1), withAlpha(c2, a2), 0},
                        new float[] {0f, 0.50f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(cx, cy, r, paint);
                paint.setShader(null);
                break;
            }
            case GboardKeyEffectsSettings.EFFECT_WATERCOLOR_WAVE: {
                // 5. Watercolor Splash Wave: soft expanding painterly ring + trailing wash
                float outerR = Math.max(2f, baseRadius * (0.42f + 1.15f * easeOut));
                float innerStop = Math.max(0.15f, Math.min(0.85f, 0.35f + 0.42f * progress));
                int aPeak = clampAlpha(230 * fade * alphaScale);
                paint.setShader(new RadialGradient(
                        cx, cy, outerR,
                        new int[] {withAlpha(c2, aPeak / 4), withAlpha(c1, aPeak),
                                withAlpha(c3, aPeak / 2), 0},
                        new float[] {0f, innerStop, Math.min(0.95f, innerStop + 0.22f), 1f},
                        Shader.TileMode.CLAMP));
                canvas.drawCircle(cx, cy, outerR, paint);
                paint.setShader(null);
                break;
            }
            case GboardKeyEffectsSettings.EFFECT_COLOR_WAVE: {
                // 6. Concentric Color Ripple Wave expanding across the keyboard grid
                paint.setStyle(Paint.Style.STROKE);
                float r1 = baseRadius * (0.30f + 1.55f * easeOut);
                float r2 = baseRadius * (0.14f + 1.15f * easeOut);
                float stroke1 = Math.max(2f, baseRadius * 0.16f * (1f - 0.45f * progress));
                float stroke2 = Math.max(1.5f, baseRadius * 0.10f * (1f - 0.45f * progress));
                paint.setStrokeWidth(stroke1);
                paint.setColor(withAlpha(c1, clampAlpha(225 * fade * alphaScale)));
                canvas.drawCircle(cx, cy, r1, paint);
                if (progress > 0.08f) {
                    paint.setStrokeWidth(stroke2);
                    paint.setColor(withAlpha(c2, clampAlpha(195 * fade * alphaScale)));
                    canvas.drawCircle(cx, cy, r2, paint);
                }
                paint.setStyle(Paint.Style.FILL);
                break;
            }
            case GboardKeyEffectsSettings.EFFECT_COLOR_SWEEP: {
                // 7. Horizontal / Row Color Sweep expanding left and right across the row
                float halfW = Math.max(baseRadius * 0.45f,
                        Math.max(surfaceWidth * 0.55f, baseRadius * 1.8f) * easeOut);
                float halfH = baseRadius * (0.36f + 0.25f * easeOut);
                int a = clampAlpha(220 * fade * alphaScale);
                paint.setShader(new RadialGradient(
                        cx, cy, Math.max(1f, halfW),
                        new int[] {withAlpha(c1, a), withAlpha(c2, (int) (a * 0.65f)), 0},
                        new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                tempRect.set(cx - halfW, cy - halfH, cx + halfW, cy + halfH);
                canvas.drawOval(tempRect, paint);
                paint.setShader(null);
                break;
            }
            case GboardKeyEffectsSettings.EFFECT_BLOSSOM: {
                // 8. Petals & Sparkles: soft 5-petal blossom + floating glowing sparks behind keys
                int petals = 6;
                float dist = baseRadius * (0.28f + 0.85f * easeOut);
                for (int i = 0; i < petals; i++) {
                    float angle = (float) (i * (Math.PI * 2.0 / petals) + progress * 0.85f
                            + hash01(seed, 9) * 3.14f);
                    float px = cx + (float) Math.cos(angle) * dist;
                    float py = cy + (float) Math.sin(angle) * dist;
                    float pr = baseRadius * (0.24f + 0.12f * easeOut) * (1f - 0.25f * progress);
                    int col = (i % 3 == 0) ? c1 : ((i % 3 == 1) ? c2 : c3);
                    int a = clampAlpha(210 * fade * alphaScale);
                    paint.setShader(new RadialGradient(
                            px, py, Math.max(1f, pr),
                            new int[] {withAlpha(col, a), withAlpha(col, a / 3), 0},
                            new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                    canvas.drawCircle(px, py, pr, paint);
                }
                paint.setShader(null);
                break;
            }
            default:
                break;
        }
    }

    public static int pickColor(Context context, int palette, int step) {
        return pickColor(context, palette, step, false);
    }

    public static int pickColor(Context context, int palette, int step, boolean forKeyColor) {
        if (palette == GboardKeyEffectsSettings.PALETTE_RAINBOW) {
            float hue = (step * 43f) % 360f;
            return Color.HSVToColor(new float[] {hue, 0.62f, 1.0f});
        }
        int[] stops = forKeyColor
                ? GboardKeyEffectsSettings.resolveKeyColorPaletteColors(context, palette)
                : GboardKeyEffectsSettings.resolvePaletteColors(context, palette);
        return stops[Math.abs(step) % stops.length];
    }

    private static float hash01(long seed, int salt) {
        long x = seed ^ (salt * 0xBF58476D1CE4E5B9L);
        x ^= (x >>> 30);
        x *= 0x94D049BB133111EBL;
        x ^= (x >>> 31);
        return (x & 0xFFFFL) / 65535f;
    }

    private static int clampAlpha(float a) {
        return Math.max(0, Math.min(255, Math.round(a)));
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }

    private static final class ActiveEffect {
        final float x;
        final float y;
        final int mode;
        final int c1;
        final int c2;
        final int c3;
        final float alphaScale;
        final long startMs;
        final long durationMs;
        final long seed;

        ActiveEffect(float x, float y, int mode, int c1, int c2, int c3,
                     float alphaScale, long startMs, long durationMs, long seed) {
            this.x = x;
            this.y = y;
            this.mode = mode;
            this.c1 = c1;
            this.c2 = c2;
            this.c3 = c3;
            this.alphaScale = alphaScale;
            this.startMs = startMs;
            this.durationMs = durationMs;
            this.seed = seed;
        }
    }
}
