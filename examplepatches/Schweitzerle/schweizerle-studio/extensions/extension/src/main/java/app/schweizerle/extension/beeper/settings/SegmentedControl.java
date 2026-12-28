package app.schweizerle.extension.beeper.settings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Each option is individually focusable. Long labels can wrap on small screens. */
final class SegmentedControl extends LinearLayout {
    interface Listener {
        void onSelected(int index);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;
    private int selected = -1;
    private float position;
    private ValueAnimator slide;
    private Listener listener;

    SegmentedControl(Context context, String[] labels) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        setGravity(Gravity.CENTER_VERTICAL);
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        for (int i = 0; i < labels.length; i++) {
            int index = i;
            TextView label = new TextView(context);
            label.setText(labels[i]);
            label.setTextSize(13);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            label.setGravity(Gravity.CENTER);
            label.setMinimumHeight(Math.round(48 * density));
            label.setPadding(0, (int) (6 * density), 0, (int) (6 * density));
            label.setOnClickListener(v -> {
                if (selected == index) return;
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                setSelected(index, true);
                if (listener != null) listener.onSelected(index);
            });
            addView(label, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        }
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    /** @param index -1 if none of them fits */
    void setSelected(int index, boolean animate) {
        if (index == selected || index < -1 || index >= getChildCount()) return;
        boolean appears = selected < 0;
        selected = index;
        for (int i = 0; i < getChildCount(); i++) {
            TextView label = (TextView) getChildAt(i);
            label.setSelected(i == index);
            label.setTextColor(i == index ? Palette.ACCENT : Palette.MUTED);
        }
        if (slide != null) slide.cancel();
        if (!animate || appears || index < 0) {
            position = index;
            invalidate();
            return;
        }
        slide = ValueAnimator.ofFloat(position, index);
        slide.setDuration(230);
        slide.setInterpolator(new DecelerateInterpolator(1.6f));
        slide.addUpdateListener(animation -> {
            position = (float) animation.getAnimatedValue();
            invalidate();
        });
        slide.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float gap = 4 * density;
        float width = getWidth() / (float) getChildCount();
        paint.setColor(Palette.FIELD);
        rect.set(0, 0, getWidth(), getHeight());
        canvas.drawRoundRect(rect, 14 * density, 14 * density, paint);
        if (selected < 0) return;
        paint.setColor(Palette.RAISED);
        rect.set(position * width + gap, gap, (position + 1) * width - gap, getHeight() - gap);
        canvas.drawRoundRect(rect, 11 * density, 11 * density, paint);
    }
}
