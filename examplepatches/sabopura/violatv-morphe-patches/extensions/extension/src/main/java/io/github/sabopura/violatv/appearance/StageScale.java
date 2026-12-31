package io.github.sabopura.violatv.appearance;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.animation.Animation;
import android.view.animation.OvershootInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;
import java.util.function.IntConsumer;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.playback.Tools;

/** A tap or a horizontal sweep selects one stop. Each stop is also a button for keys and TalkBack. */
final class StageScale extends LinearLayout {
    // Indices into Speed.RATES. The two intervening quarter steps are available through − and +.
    private static final int[] PRESETS = {0, 2, 3, 4, 6};
    final TextView decrease, increase;
    private final StageColors colors;
    private final String[] labels;
    private final TextView[] stops;
    private final TextView readout;
    private final IntConsumer commit;
    private final InsetDrawable activeMarker;
    private final float deadband;
    private String selected;
    private int preview = -1;

    StageScale(Context context, StageColors colors, String title, String[] labels, TextView readout, IntConsumer commit) {
        super(context);
        this.colors = colors;
        this.labels = labels;
        this.readout = readout;
        this.commit = commit;
        stops = new TextView[PRESETS.length];
        float density = context.getResources().getDisplayMetrics().density;
        int inset = Math.round(3 * density);
        deadband = 3 * density;
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        int rim = StageColors.mix(colors.face, colors.text, .17f);
        setBackground(PlayerStyle.face(colors.base, rim, 24 * density, density));
        activeMarker = new InsetDrawable(round(colors.accent, 21 * density), inset);
        for (int i = 0; i < stops.length; i++) {
            int index = PRESETS[i];
            TextView stop = new TextView(context);
            stops[i] = stop;
            stop.setGravity(Gravity.CENTER);
            stop.setTypeface(CustomFonts.displayFace(colors.semibold));
            stop.setTextSize(TypedValue.COMPLEX_UNIT_PX, 13
                    * Math.max(density, Math.min(1.2f * density, context.getResources().getDisplayMetrics().scaledDensity)));
            stop.setMaxLines(1);
            stop.setTextColor(colors.text);
            stop.setText(labels[index].replace('x', '×'));
            stop.setContentDescription(title + ", " + labels[index]);
            stop.setFocusable(true);
            stop.setOnClickListener(v -> choose(index));
            addView(stop, new LayoutParams(0, LayoutParams.MATCH_PARENT, 1));
        }
        decrease = step(context, -1, colors.text("Slower by 0.25×", "0.25倍遅くする"), rim, density);
        increase = step(context, 1, colors.text("Faster by 0.25×", "0.25倍速くする"), rim, density);
    }

    private TextView step(Context context, int delta, String description, int rim, float density) {
        TextView button = new TextView(context);
        button.setText(delta == -1 ? "−" : "+");
        button.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 24);
        button.setTextColor(colors.text);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription(description);
        button.setFocusable(true);
        button.setBackground(new InsetDrawable(PlayerStyle.face(colors.face, rim, 24 * density, density),
                Math.round(2 * density)));
        button.setOnClickListener(v -> {
            int current = indexOf(Tools.state(Tools.SPEED));
            if (current >= 0) choose(current + delta);
        });
        return button;
    }

    void reset(View button) {
        choose(RateDial.NORMAL);
    }

    static GradientDrawable round(int color, float radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        return background;
    }

    private int indexOf(String value) {
        return Arrays.asList(labels).indexOf(value);
    }

    void show(String value) {
        boolean changed = !java.util.Objects.equals(selected, value);
        selected = value;
        if (preview < 0 && changed) mark(indexOf(value), value);
    }

    private static void enable(TextView button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : .38f);
    }

    private void mark(int index, String value) {
        readout.setText(value == null ? "" : value.replace('x', '×'));
        enable(decrease, index > 0);
        enable(increase, index >= 0 && index < labels.length - 1);
        TextView active = null;
        for (int i = 0; i < stops.length; i++) {
            TextView stop = stops[i];
            boolean picked = PRESETS[i] == index;
            stop.setSelected(picked);
            stop.setTextColor(picked ? colors.sheet : colors.text);
            if (picked) active = stop;
            else {
                stop.clearAnimation();
                stop.setBackground(null);
            }
        }
        // Move the drawable after clearing its previous owner, so the old tab cannot detach it.
        if (active == null || active.getBackground() == activeMarker) return;
        active.setBackground(activeMarker);
        if (isLaidOut() && android.animation.ValueAnimator.areAnimatorsEnabled()) {
            ScaleAnimation settle = new ScaleAnimation(.86f, 1f, .93f, 1f,
                    Animation.RELATIVE_TO_SELF, .5f, Animation.RELATIVE_TO_SELF, .5f);
            settle.setDuration(240);
            settle.setInterpolator(new OvershootInterpolator(1.6f));
            active.startAnimation(settle);
        }
    }

    private void choose(int index) {
        try {
            if (index < 0 || index >= labels.length) return;
            if (preview < 0) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            preview = -1;
            selected = null;
            commit.accept(index);
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_CLEAR_STAGE, error);
        }
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        return true;
    }

    @Override public boolean performClick() {
        return preview >= 0 ? stops[preview].performClick() : super.performClick();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        try {
            int action = event.getActionMasked();
            int height = getHeight();
            ViewParent parent = getParent();
            if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_DOWN
                    || event.getY() < -height || event.getY() > 2 * height) {
                if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                preview = -1;
                mark(indexOf(selected), selected);
                return true;
            }
            if (action == MotionEvent.ACTION_DOWN) {
                if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
            } else if (preview < 0) return true;
            float slot = (float) getWidth() / stops.length;
            int index = preview;
            if (index < 0 || event.getX() < index * slot - deadband || event.getX() > (index + 1) * slot + deadband) {
                index = Math.max(0, Math.min(stops.length - 1, (int) (event.getX() / slot)));
            }
            if (index != preview) {
                preview = index;
                mark(PRESETS[index], labels[PRESETS[index]]);
                performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }
            if (action == MotionEvent.ACTION_UP) performClick();
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_CLEAR_STAGE, error);
        }
        return true;
    }
}
