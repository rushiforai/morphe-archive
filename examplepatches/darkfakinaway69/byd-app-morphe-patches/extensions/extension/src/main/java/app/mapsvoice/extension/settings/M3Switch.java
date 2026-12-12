package app.mapsvoice.extension.settings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.PathInterpolator;

/**
 * Material 3 Expressive's switch, drawn: a 52 × 32 dp track; off, an outlined track with a small 16 dp handle; on, a
 * filled track with a 24 dp handle holding a check mark; the handle grows to 28 dp while the row is pressed. Moves with
 * Material's expressive fast spatial curve. Colours follow the system's light or dark mode.
 */
final class M3Switch extends View {
    private final float density;
    private final boolean dark;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path check = new Path();
    /** 0 = off, 1 = on (animated). */
    private float onV;
    /** 0 = resting, 1 = pressed (animated). */
    private float pressV;
    private boolean checked;
    private ValueAnimator onAnim, pressAnim;

    M3Switch(Context context, boolean checked) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        dark = SettingsPage.systemDark(context);
        this.checked = checked;
        onV = checked ? 1f : 0f;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);   // the row speaks for it
    }

    boolean isChecked() {
        return checked;
    }

    void setChecked(boolean on) {
        if (on == checked) return;
        checked = on;
        if (onAnim != null) onAnim.cancel();
        onAnim = ValueAnimator.ofFloat(onV, on ? 1f : 0f);
        onAnim.setDuration(300);
        onAnim.setInterpolator(new PathInterpolator(0.42f, 1.67f, 0.21f, 0.9f));   // M3 expressive fast spatial
        onAnim.addUpdateListener(a -> {
            onV = (float) a.getAnimatedValue();
            invalidate();
        });
        onAnim.start();
    }

    /** The row is held down (or let go): the handle grows. */
    void setHeld(boolean held) {
        if (pressAnim != null) pressAnim.cancel();
        pressAnim = ValueAnimator.ofFloat(pressV, held ? 1f : 0f);
        pressAnim.setDuration(150);
        pressAnim.addUpdateListener(a -> {
            pressV = (float) a.getAnimatedValue();
            invalidate();
        });
        pressAnim.start();
    }

    private float dp(float v) {
        return v * density;
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(Math.round(dp(52)), Math.round(dp(32)));
    }

    private static int mix(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = a >>> 24, rr = (a >> 16) & 255, gr = (a >> 8) & 255, br = a & 255;
        int as = b >>> 24, rs = (b >> 16) & 255, gs = (b >> 8) & 255, bs = b & 255;
        return Math.round(ar + (as - ar) * t) << 24 | Math.round(rr + (rs - rr) * t) << 16
                | Math.round(gr + (gs - gr) * t) << 8 | Math.round(br + (bs - br) * t);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Google's Material 3 colours: primary, on-primary, outline, surface container highest.
        int primary = dark ? 0xFFA8C7FA : 0xFF0B57D0;
        int onPrimary = dark ? 0xFF062E6F : 0xFFFFFFFF;
        int outline = dark ? 0xFF8E918F : 0xFF747775;
        int track = dark ? 0xFF333537 : 0xFFE3E3E3;
        float t = Math.max(0f, Math.min(1f, onV));
        float w = getWidth(), h = getHeight();

        // Track: filled with primary when on, outlined when off.
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(mix(track, primary, t));
        rect.set(0, 0, w, h);
        canvas.drawRoundRect(rect, h / 2f, h / 2f, paint);
        if (t < 1f) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(mix(outline, primary, t));
            rect.inset(dp(1), dp(1));
            canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        // Handle: 16 dp off, 24 dp on, 28 dp held; its centre slides 16 dp from each end.
        float size = dp(16 + 8 * onV) + dp(28 - 16 - 8 * onV) * pressV;
        float cx = dp(16) + (w - dp(32)) * onV, cy = h / 2f;
        paint.setColor(mix(outline, onPrimary, t));
        canvas.drawCircle(cx, cy, size / 2f, paint);

        // The check mark on the handle, fading in as it turns on.
        if (t > 0.01f) {
            float s = dp(16) / 24f;   // a 24-unit check icon drawn 16 dp wide
            check.reset();
            check.moveTo(cx + (5f - 12f) * s, cy + (12.5f - 12f) * s);
            check.lineTo(cx + (9.5f - 12f) * s, cy + (17f - 12f) * s);
            check.lineTo(cx + (19f - 12f) * s, cy + (7.5f - 12f) * s);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(primary);
            paint.setAlpha(Math.round(255 * t));
            canvas.drawPath(check, paint);
            paint.setAlpha(255);
            paint.setStyle(Paint.Style.FILL);
        }
    }
}
