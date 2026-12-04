package app.smartlife.extension;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.animation.DecelerateInterpolator;
import android.widget.CompoundButton;
import android.widget.Switch;

/**
 * A Material 3 style switch drawn in code, so it looks the same on every Android version the app
 * supports (the framework {@link Switch} on Android 7 looks dated). Off: an outlined track with a
 * small grey thumb. On: a track filled with the accent and a large thumb with a check mark.
 */
@SuppressLint("ViewConstructor") // Built in code only, never inflated.
final class ModernSwitch extends CompoundButton {

    private static final float TRACK_WIDTH_DP = 52f;
    private static final float TRACK_HEIGHT_DP = 32f;
    private static final float THUMB_OFF_DP = 8f;
    private static final float THUMB_ON_DP = 12f;
    private static final float OUTLINE_DP = 2f;

    private final SettingsPalette palette;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private final Path check = new Path();
    /** 0 = off, 1 = on; animated between the two. */
    private float position;
    private ValueAnimator animator;

    ModernSwitch(Context context, SettingsPalette palette) {
        super(context, null, 0);
        this.palette = palette;
        setButtonDrawable(null);
        setBackground(null);
        position = isChecked() ? 1f : 0f;
    }

    @Override
    public void setChecked(boolean checked) {
        super.setChecked(checked);
        // The superclass constructor calls this before the fields exist.
        if (palette == null) return;
        // Aim at the state after super, not at the argument: a listener may have reverted the
        // switch from inside super (a nested setChecked), and that state must win.
        float target = isChecked() ? 1f : 0f;
        boolean running = animator != null && animator.isRunning();
        if (position == target && !running) return;
        if (animator != null) animator.cancel();
        if (!isAttachedToWindow() || !isLaidOut()) {
            position = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(position, target);
        animator.setDuration(180);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            position = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(palette.dp(TRACK_WIDTH_DP), palette.dp(TRACK_HEIGHT_DP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float density = palette.density;
        float width = getWidth();
        float height = getHeight();
        float outline = OUTLINE_DP * density;
        float p = position;

        // Track: an outline that fades out while the accent fill fades in.
        track.set(0f, 0f, width, height);
        float radius = height / 2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(SettingsPalette.blend(palette.trackOff, palette.accent, p));
        canvas.drawRoundRect(track, radius, radius, paint);
        if (p < 1f) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(outline);
            paint.setColor(SettingsPalette.withAlpha(palette.outline, 1f - p));
            track.inset(outline / 2f, outline / 2f);
            canvas.drawRoundRect(track, radius - outline / 2f, radius - outline / 2f, paint);
        }

        // Thumb: grows and slides from left to right.
        float thumbRadius = (THUMB_OFF_DP + (THUMB_ON_DP - THUMB_OFF_DP) * p) * density;
        float startX = radius;
        float endX = width - radius;
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        float cx = rtl ? endX - (endX - startX) * p : startX + (endX - startX) * p;
        float cy = height / 2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(SettingsPalette.blend(palette.outline, palette.onAccent, p));
        canvas.drawCircle(cx, cy, thumbRadius, paint);

        // Check mark inside the "on" thumb.
        if (p > 0.5f) {
            float s = 7f * density * (p - 0.5f) * 2f;
            check.reset();
            check.moveTo(cx - s * 0.75f, cy + s * 0.05f);
            check.lineTo(cx - s * 0.2f, cy + s * 0.55f);
            check.lineTo(cx + s * 0.8f, cy - s * 0.5f);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(palette.accent);
            canvas.drawPath(check, paint);
        }
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return Switch.class.getName();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.end();
        super.onDetachedFromWindow();
    }
}
