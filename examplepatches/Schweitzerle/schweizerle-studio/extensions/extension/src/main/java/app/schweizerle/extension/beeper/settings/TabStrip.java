package app.schweizerle.extension.beeper.settings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.schweizerle.extension.beeper.Landscape;

/** The tabs at the bottom. One short line of light marks the chosen one and glides over. */
final class TabStrip extends LinearLayout {
    interface Listener {
        void onPick(int index);
    }

    private static final float MARK_DP = 3f, MARK_WIDTH_DP = 22f;
    private static final long GLIDE_MS = 260L;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp;
    private int selected = -1;
    private float position;
    private ValueAnimator glide;

    TabStrip(Context context, String[] titles, SectionIcon.Glyph[] glyphs, Listener listener) {
        super(context);
        dp = getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        for (int i = 0; i < titles.length; i++) {
            int index = i;
            LinearLayout tab = Ui.column(context);
            tab.setGravity(Gravity.CENTER);
            tab.setMinimumHeight(Ui.dp(context, 60));
            tab.addView(new SectionIcon(context, glyphs[i]), Ui.dp(context, 28), Ui.dp(context, 28));
            TextView title = Ui.label(context, titles[i], 12, Palette.MUTED);
            title.setTypeface(Ui.MEDIUM);
            title.setSingleLine();
            title.setGravity(Gravity.CENTER);
            tab.addView(title);
            tab.setFocusable(true);
            tab.setContentDescription(titles[i]);
            tab.setOnClickListener(v -> {
                if (index != selected) v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                listener.onPick(index);
            });
            addView(tab, Ui.weight());
        }
    }

    void select(int index, boolean animate) {
        if (index == selected) return;
        selected = index;
        for (int i = 0; i < getChildCount(); i++) {
            LinearLayout tab = (LinearLayout) getChildAt(i);
            tab.setSelected(i == index);
            ((TextView) tab.getChildAt(tab.getChildCount() - 1)).setTextColor(i == index ? Palette.INK : Palette.MUTED);
        }
        if (glide != null) glide.cancel();
        if (!animate || !Landscape.motion(true)) {
            position = index;
            invalidate();
            return;
        }
        glide = ValueAnimator.ofFloat(position, index);
        glide.setDuration(GLIDE_MS);
        glide.setInterpolator(new DecelerateInterpolator(1.8f));
        glide.addUpdateListener(a -> {
            position = (float) a.getAnimatedValue();
            invalidate();
        });
        glide.start();
    }

    private float centre(int index) {
        View tab = getChildAt(Math.max(0, Math.min(getChildCount() - 1, index)));
        return (tab.getLeft() + tab.getRight()) / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (selected < 0) return;
        int from = (int) Math.floor(position);
        float part = position - from;
        float x = centre(from) + (centre(from + 1) - centre(from)) * part;
        // The mark stretches while it travels.
        float half = MARK_WIDTH_DP * dp * (.5f + .55f * (float) Math.sin(Math.PI * part));
        float y = MARK_DP * dp / 2;
        paint.setColor(Palette.ACCENT);
        canvas.drawRoundRect(x - half, y - MARK_DP * dp / 2, x + half, y + MARK_DP * dp / 2, 2 * dp, 2 * dp, paint);
    }
}
