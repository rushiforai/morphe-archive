package app.voidhack.extension.applemusic.appearance;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.animation.DecelerateInterpolator;
import android.widget.CompoundButton;

/**
 * Công tắc kiểu Apple Music, tự vẽ (không dùng Switch của Android nên không phụ thuộc chủ đề của app):
 * nền viên thuốc 51x31dp, nút tròn trắng, màu nhấn Material You khi bật. Có thể kèm chữ ở bên trái.
 */
public final class AppleToggle extends CompoundButton {
    private final int accent, offColor;
    private final float density;
    private final int trackW, trackH, gap, rightPad;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float progress;
    private ValueAnimator animator;

    public AppleToggle(Context context, int accent, int gray) {
        super(context);
        this.accent = accent;
        this.offColor = (gray & 0x00FFFFFF) | 0x45000000;
        density = context.getResources().getDisplayMetrics().density;
        trackW = Math.round(51 * density);
        trackH = Math.round(31 * density);
        gap = Math.round(12 * density);
        rightPad = trackW + gap;
        setButtonDrawable(null);
        setBackground(null);
        setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        setMinHeight(trackH);
        setClickable(true);
        setFocusable(true);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        if (getText().length() == 0) {
            setMeasuredDimension(trackW, trackH);
            return;
        }
        // Chừa chỗ bên phải cho công tắc, chữ nằm bên trái.
        super.setPadding(getPaddingLeft(), getPaddingTop(), rightPad, getPaddingBottom());
        super.onMeasure(widthSpec, heightSpec);
    }

    @Override public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding(left, top, right, bottom);
    }

    @Override public void setChecked(boolean checked) {
        boolean changed = checked != isChecked();
        super.setChecked(checked);
        float target = checked ? 1f : 0f;
        if (animator != null) animator.cancel();
        if (!changed || !isAttachedToWindow() || !isShown()) {
            progress = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(200);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        progress = isChecked() ? 1f : 0f;
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        boolean hasText = getText().length() > 0;
        float left = hasText ? getWidth() - trackW : 0f;
        float top = (getHeight() - trackH) / 2f;
        // Nền: trộn màu tắt sang màu nhấn theo tiến độ.
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(blend(offColor, accent, progress));
        rect.set(left, top, left + trackW, top + trackH);
        canvas.drawRoundRect(rect, trackH / 2f, trackH / 2f, paint);
        // Nút tròn trắng, có bóng mờ và viền mảnh cho rõ trên nền sáng.
        float inset = 2 * density, size = trackH - 2 * inset;
        float x = left + inset + (trackW - 2 * inset - size) * progress, y = top + inset;
        paint.setColor(0x14000000);
        canvas.drawCircle(x + size / 2f, y + size / 2f + density, size / 2f + density * 0.5f, paint);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(x + size / 2f, y + size / 2f, size / 2f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, 0.5f * density));
        paint.setColor(0x1F000000);
        canvas.drawCircle(x + size / 2f, y + size / 2f, size / 2f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private static int blend(int from, int to, float t) {
        int a = Math.round(((from >>> 24) & 0xFF) * (1 - t) + ((to >>> 24) & 0xFF) * t);
        int r = Math.round(((from >> 16) & 0xFF) * (1 - t) + ((to >> 16) & 0xFF) * t);
        int g = Math.round(((from >> 8) & 0xFF) * (1 - t) + ((to >> 8) & 0xFF) * t);
        int b = Math.round((from & 0xFF) * (1 - t) + (to & 0xFF) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
