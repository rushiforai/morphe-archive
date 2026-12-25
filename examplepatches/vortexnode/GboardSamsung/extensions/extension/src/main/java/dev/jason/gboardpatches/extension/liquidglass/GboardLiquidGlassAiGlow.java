package dev.jason.gboardpatches.extension.liquidglass;

import android.content.Context;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.SweepGradient;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import java.lang.ref.WeakReference;

/**
 * Animated iridescent rainbow border glow around the keyboard body and Translate input field
 * when Gboard's Translate panel is active (Android 13+ AGSL shader).
 */
final class GboardLiquidGlassAiGlow extends View {
    private static final String SHADER = ""
            + "uniform float2 size;\n"
            + "uniform float t;\n"
            + "uniform float dp;\n"
            + "uniform float radius;\n"
            + "uniform float rbot;\n"
            + "uniform float alpha;\n"
            + "half3 hue(float h) {\n"
            + "  return half3(0.5 + 0.5 * cos(6.28318 * (h + float3(0.0, 0.33, 0.67))));\n"
            + "}\n"
            + "half4 main(float2 p) {\n"
            + "  float2 c = size * 0.5;\n"
            + "  float r = p.y < c.y ? radius : rbot;\n"
            + "  float2 q = abs(p - c) - (c - r);\n"
            + "  float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n"
            + "  float inside = max(0.0, -d);\n"
            + "  float ang = atan(p.y - c.y, p.x - c.x);\n"
            + "  float breathe = 0.85 + 0.15 * sin(t * 2.2);\n"
            + "  float shimmer = 0.7 + 0.3 * sin(ang * 3.0 - t * 2.6) * sin(ang * 1.7 + t * 1.3);\n"
            + "  float rim = exp(-inside / (3.2 * dp));\n"
            + "  float bloom = exp(-inside / (22.0 * dp)) * 0.52;\n"
            + "  float top = 1.0 + 0.32 * (1.0 - smoothstep(0.0, c.y, p.y));\n"
            + "  float inShape = 1.0 - smoothstep(-0.75 * dp, 0.5 * dp, d);\n"
            + "  float g = (rim + bloom) * shimmer * breathe * top * alpha * inShape;\n"
            + "  half3 col = hue(fract(ang / 6.28318 + t * 0.11));\n"
            + "  col = mix(col, half3(1.0), half(0.18 * rim));\n"
            + "  return half4(col * g, g);\n"
            + "}\n";

    private static GboardLiquidGlassAiGlow instance;
    private static boolean failed;
    private static int failures;

    private final Object shaderObj;
    private final Paint paint = new Paint();
    private float t;
    private float alpha;
    private float target;
    private float prog;
    private long lastNs;
    private boolean ticking;
    private WeakReference<View> kbRoot;

    private GboardLiquidGlassAiGlow(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (Build.VERSION.SDK_INT >= 33) {
            RuntimeShader rs = new RuntimeShader(SHADER);
            shaderObj = rs;
            paint.setShader(rs);
            paint.setBlendMode(BlendMode.PLUS);
        } else {
            shaderObj = null;
        }
        setWillNotDraw(false);
    }

    static void update(View root, boolean active) {
        if (root == null || Build.VERSION.SDK_INT < 33 || failed) return;
        try {
            View rv = root.getRootView();
            if (!(rv instanceof FrameLayout host)) {
                return;
            }
            if (instance == null) {
                if (!active) return;
                instance = new GboardLiquidGlassAiGlow(root.getContext());
                host.addView(instance, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.TOP));
            }
            GboardLiquidGlassAiGlow g = instance;
            g.kbRoot = new WeakReference<>(root);
            if (g.getParent() != host) {
                if (g.getParent() instanceof ViewGroup oldParent) {
                    oldParent.removeView(g);
                }
                host.addView(g, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.TOP));
            }
            Rect bounds = resolveKeyboardAreaRect(root, host);
            if (bounds != null && !bounds.isEmpty()) {
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) g.getLayoutParams();
                if (lp.topMargin != bounds.top || lp.height != bounds.height()
                        || lp.leftMargin != bounds.left || lp.width != bounds.width()) {
                    lp.topMargin = bounds.top;
                    lp.height = bounds.height();
                    lp.leftMargin = bounds.left;
                    lp.width = bounds.width();
                    lp.gravity = Gravity.TOP | Gravity.LEFT;
                    g.setLayoutParams(lp);
                }
            }
            if (host.indexOfChild(g) != host.getChildCount() - 1) {
                g.bringToFront();
            }
            float want = active ? 1f : 0f;
            if (want != g.target) {
                g.target = want;
                g.start();
            }
            if (want > 0f && !g.ticking && g.isShown()) {
                g.start();
            }
            failures = 0;
        } catch (Throwable ignored) {
            failed = ++failures >= 3;
        }
    }

    static void attachFieldStroke(View editText) {
        if (editText == null || Build.VERSION.SDK_INT < 33) return;
        float dp = editText.getResources().getDisplayMetrics().density;
        if (editText.getParent() instanceof View pf
                && pf.isShown()
                && pf.getWidth() <= editText.getWidth() + Math.round(48f * dp)
                && pf.getHeight() <= editText.getHeight() + Math.round(48f * dp)) {
            if (pf.getBackground() != null && !(pf.getBackground() instanceof GboardLiquidGlassKeyDrawable)) {
                pf.setBackground(null);
            }
            if (pf.getForeground() != null && !(pf.getForeground() instanceof RainbowFieldStroke)) {
                pf.setForeground(null);
            }
        }
        killFieldOutline(editText);
        if (!(editText.getForeground() instanceof RainbowFieldStroke)) {
            editText.setForeground(new RainbowFieldStroke(editText, dp));
        }
    }

    static void clearFieldStroke(View editText) {
        if (editText == null) return;
        if (editText.getForeground() instanceof RainbowFieldStroke) {
            editText.setForeground(null);
        }
        if (editText.getParent() instanceof View parent
                && parent.getForeground() instanceof RainbowFieldStroke) {
            parent.setForeground(null);
        }
    }

    private static void killFieldOutline(View v) {
        if (v == null) return;
        try {
            for (Class<?> k = v.getClass();
                 k != null && k != android.widget.EditText.class && k != android.widget.TextView.class;
                 k = k.getSuperclass()) {
                for (java.lang.reflect.Field f : k.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> ft = f.getType();
                    if (ft != Paint.class && !Drawable.class.isAssignableFrom(ft)) continue;
                    f.setAccessible(true);
                    Object o = f.get(v);
                    if (o instanceof Paint p) {
                        p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST));
                    } else if (o instanceof Drawable d && !(d instanceof RainbowFieldStroke)) {
                        d.setAlpha(0);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static Rect resolveKeyboardAreaRect(View root, View host) {
        if (root == null || !root.isShown() || root.getWidth() <= 0 || root.getHeight() <= 0) {
            return null;
        }
        int[] a = new int[2];
        int[] b = new int[2];
        root.getLocationInWindow(a);
        host.getLocationInWindow(b);
        int left = Math.max(0, a[0] - b[0]);
        int top = Math.max(0, a[1] - b[1]);
        int right = Math.min(host.getWidth(), left + root.getWidth());
        int bottom = host.getHeight();
        if (right <= left || bottom <= top) return null;
        return new Rect(left, top, right, bottom);
    }

    static void stopImmediately() {
        GboardLiquidGlassAiGlow g = instance;
        if (g == null) return;
        try {
            Choreographer.getInstance().removeFrameCallback(g.frame);
        } catch (Throwable ignored) {
        }
        g.ticking = false;
        g.target = 0f;
        g.prog = 0f;
        g.alpha = 0f;
        g.lastNs = 0L;
    }

    private void start() {
        if (ticking || !isAttachedToWindow() || !isShown() || getWindowVisibility() != View.VISIBLE) return;
        ticking = true;
        lastNs = 0L;
        Choreographer.getInstance().postFrameCallback(frame);
    }

    private final Choreographer.FrameCallback frame = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long ns) {
            try {
                if (!isAttachedToWindow() || !isShown() || getWindowVisibility() != View.VISIBLE) {
                    ticking = false;
                    if (target == 0f) {
                        alpha = 0f;
                        prog = 0f;
                    }
                    return;
                }
                float dt = lastNs == 0L ? (1f / 120f) : Math.min(0.05f, (ns - lastNs) / 1e9f);
                lastNs = ns;
                t += dt;
                float rate = target > prog ? 3.2f : 2.2f;
                prog += Math.signum(target - prog) * Math.min(Math.abs(target - prog), rate * dt);
                alpha = prog * prog * (3f - 2f * prog);
                invalidate();
                if (prog <= 0.001f && target == 0f) {
                    alpha = 0f;
                    prog = 0f;
                    ticking = false;
                    invalidate();
                    return;
                }
                Choreographer.getInstance().postFrameCallback(this);
            } catch (Throwable ignored) {
                ticking = false;
            }
        }
    };

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (Build.VERSION.SDK_INT < 33 || !(shaderObj instanceof RuntimeShader shader)) return;
        if (alpha <= 0.001f || getWidth() <= 0 || getHeight() < 4) return;
        float dp = getResources().getDisplayMetrics().density;
        shader.setFloatUniform("size", getWidth(), getHeight());
        shader.setFloatUniform("t", t);
        shader.setFloatUniform("dp", dp);
        shader.setFloatUniform("radius", 26f * dp);
        shader.setFloatUniform("rbot", Math.min(28f * dp, Math.min(getWidth(), getHeight()) * 0.5f));
        shader.setFloatUniform("alpha", alpha);
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), paint);
    }

    private static final class RainbowFieldStroke extends Drawable {
        private final View host;
        private final float dp;
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cometPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Matrix matrix = new android.graphics.Matrix();
        private final android.graphics.Matrix cometMatrix = new android.graphics.Matrix();
        private final RectF rect = new RectF();
        private SweepGradient sweep;
        private SweepGradient sparkle;
        private float lastW;
        private float lastH;
        private final long t0 = SystemClock.uptimeMillis();

        RainbowFieldStroke(View host, float dp) {
            this.host = host;
            this.dp = dp;
            this.strokePaint.setStyle(Paint.Style.STROKE);
            this.strokePaint.setStrokeCap(Paint.Cap.ROUND);
            this.cometPaint.setStyle(Paint.Style.STROKE);
            this.cometPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        private static int hue(float h, int a) {
            float r = 0.5f + 0.5f * (float) Math.cos(6.28318 * h);
            float g = 0.5f + 0.5f * (float) Math.cos(6.28318 * (h + 0.33f));
            float b = 0.5f + 0.5f * (float) Math.cos(6.28318 * (h + 0.67f));
            return android.graphics.Color.argb(a, (int) (r * 255f), (int) (g * 255f), (int) (b * 255f));
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty() || b.width() <= 4 || b.height() <= 4) return;
            int saved = canvas.save();
            canvas.translate(host.getScrollX(), host.getScrollY());
            rect.set(b.left + 2f * dp, b.top + 3f * dp, b.right - 2f * dp, b.bottom - 3f * dp);
            rect.inset(1.2f * dp, 1.2f * dp);
            float cx = rect.centerX();
            float cy = rect.centerY();
            if (sweep == null || lastW != rect.width() || lastH != rect.height()) {
                int[] cols = new int[13];
                for (int i = 0; i < 13; i++) {
                    cols[i] = hue(i / 12f, 255);
                }
                sweep = new SweepGradient(cx, cy, cols, null);
                sparkle = new SweepGradient(cx, cy,
                        new int[]{0x00FFFFFF, 0x00FFFFFF, 0x55FFFFFF, 0xEEFFFFFF, 0x00FFFFFF},
                        new float[]{0f, 0.72f, 0.90f, 0.985f, 1f});
                lastW = rect.width();
                lastH = rect.height();
            }
            long t = SystemClock.uptimeMillis() - t0;
            float base = (t % 9000L) * (360f / 9000f);
            float pulse = 0.62f + 0.38f * (0.5f + 0.5f * (float) Math.sin(t * (6.28318 / 1600.0)));
            matrix.setRotate(base, cx, cy);
            sweep.setLocalMatrix(matrix);
            strokePaint.setShader(sweep);
            float r = rect.height() * 0.5f;
            float[] widths = {7f, 4f, 1.8f};
            float[] alphas = {0.16f, 0.32f, 0.95f};
            for (int i = 0; i < 3; i++) {
                strokePaint.setStrokeWidth(widths[i] * dp);
                strokePaint.setAlpha((int) (255f * alphas[i] * (i == 2 ? Math.max(0.75f, pulse) : pulse)));
                canvas.drawRoundRect(rect, r, r, strokePaint);
            }
            cometMatrix.setRotate((t % 2400L) * (360f / 2400f), cx, cy);
            sparkle.setLocalMatrix(cometMatrix);
            cometPaint.setShader(sparkle);
            cometPaint.setStrokeWidth(3.2f * dp);
            cometPaint.setAlpha((int) (255f * (0.55f + 0.45f * pulse)));
            canvas.drawRoundRect(rect, r, r, cometPaint);
            canvas.restoreToCount(saved);
            if (host.isAttachedToWindow() && host.isShown() && host.getWindowVisibility() == View.VISIBLE) {
                invalidateSelf();
            }
        }

        @Override public void setAlpha(int alpha) { strokePaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter colorFilter) { strokePaint.setColorFilter(colorFilter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
