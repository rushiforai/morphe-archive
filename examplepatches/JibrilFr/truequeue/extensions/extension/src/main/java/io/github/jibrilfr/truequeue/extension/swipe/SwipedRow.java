package io.github.jibrilfr.truequeue.extension.swipe;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;

/** Moves a row with the finger, and shows what the gesture does in the space it leaves. */
final class SwipedRow {

    private static final int RETURN_MILLISECONDS = 200;
    /** Past the useful distance, the row follows the finger less and less. */
    private static final float RESISTANCE_START_RATIO = 0.4f;
    private static final float RESISTANCE = 0.25f;

    private final View row;
    private final AddDrawable background;
    private float position;

    SwipedRow(View row) {
        this.row = row;
        background = new AddDrawable(row.getContext());
        if (row.getParent() instanceof ViewGroup parent) parent.getOverlay().add(background);
    }

    int width() {
        return row.getWidth();
    }

    void setReady(boolean ready) {
        background.setReady(ready);
    }

    void vibrate(int feedback) {
        row.performHapticFeedback(feedback);
    }

    void move(float distance) {
        final float limit = row.getWidth() * RESISTANCE_START_RATIO;
        place(Math.max(0, distance <= limit ? distance : limit + (distance - limit) * RESISTANCE));
    }

    private void place(float x) {
        position = x;
        row.setTranslationX(x);
        background.setBounds(row.getLeft(), row.getTop(), row.getLeft() + Math.round(x), row.getBottom());
        background.invalidateSelf();
    }

    /** Puts the row back in its place. */
    void release() {
        // The system makes this immediate when the user turned animations off.
        ValueAnimator animator = ValueAnimator.ofFloat(position, 0).setDuration(RETURN_MILLISECONDS);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> place((float) animation.getAnimatedValue()));
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                row.setTranslationX(0);
                if (row.getParent() instanceof ViewGroup parent) parent.getOverlay().remove(background);
            }
        });
        animator.start();
    }
}
