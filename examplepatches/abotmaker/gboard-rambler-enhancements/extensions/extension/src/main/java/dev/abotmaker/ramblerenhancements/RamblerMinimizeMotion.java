package dev.abotmaker.ramblerenhancements;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

/**
 * Smoother motion between the full keyboard and the small bar.
 *
 * <p>Gboard slides the keyboard away first, then pops the small bar in at half size and lets it
 * spring into place. The other way round it shrinks the bar for 0.3 s before the keyboard starts
 * to move. Here {@link RamblerRowMorph} turns the dictation row into the bar and back. If there is
 * no row to work with, the two simply overlap. Gboard still decides when to switch and does all of
 * its own work in its own listeners.</p>
 */
public final class RamblerMinimizeMotion {
    private static final String TAG = "RamblerMinimizeMotion";
    private static final String BAR_CLASS =
            "com.google.android.libraries.inputmethod.companionwidget.widget.WidgetSoftKeyboardView";

    static final long ENTER_MS = 300L;
    static final long EXIT_MS = 110L;
    /** How much of the keyboard's way out has passed when the bar starts to come in. */
    static final float OVERLAP_START = 0.5f;

    private static final float ENTER_SCALE = 0.94f;
    private static final float EXIT_SCALE = 0.97f;
    private static final float ENTER_SHIFT_DP = 28f;
    private static final float EXIT_SHIFT_DP = 10f;

    private RamblerMinimizeMotion() {
    }

    /** Hooked at the start of Gboard's "show the small bar" animation. Null keeps Gboard's own. */
    public static Animator enter(View bar, boolean sideways) {
        try {
            if (!isBottomBar(bar, sideways)) {
                return null;
            }
            Animator down = tryDown(bar);
            if (down != null) {
                return down;
            }
            float shift = ENTER_SHIFT_DP * bar.getResources().getDisplayMetrics().density;
            // Gboard springs the bar to zero afterwards, so ending there leaves nothing to bounce.
            return animate(bar, 0f, 1f, ENTER_SCALE, 1f, shift, 0f, ENTER_MS,
                    new PathInterpolator(0.05f, 0.7f, 0.1f, 1f));
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Keeping Gboard's own bar animation", t);
            return null;
        }
    }

    /** Hooked at the start of Gboard's "hide the small bar" animation. Null keeps Gboard's own. */
    public static Animator exit(View bar, boolean sideways) {
        try {
            if (!isBottomBar(bar, sideways)) {
                return null;
            }
            Animator up = tryUp(bar);
            if (up != null) {
                return up;
            }
            float from = bar.getTranslationY();
            float shift = EXIT_SHIFT_DP * bar.getResources().getDisplayMetrics().density;
            Animator exit = animate(bar, bar.getAlpha(), 0f, bar.getScaleX(), EXIT_SCALE,
                    from, from + shift, EXIT_MS, new PathInterpolator(0.3f, 0f, 1f, 1f));
            exit.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationStart(Animator animation) {
                    RamblerLivePreviewOverlay.onMinimizedBarLeaving(bar, EXIT_MS);
                }
            });
            return exit;
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Keeping Gboard's own bar animation", t);
            return null;
        }
    }

    private static Animator tryDown(View bar) {
        try {
            return RamblerRowMorph.down(bar);
        } catch (Throwable t) {
            RamblerLog.w(TAG, "The row can't turn into the bar", t);
            return null;
        }
    }

    private static Animator tryUp(View bar) {
        try {
            return RamblerRowMorph.up(bar, EXIT_MS);
        } catch (Throwable t) {
            RamblerLog.w(TAG, "The bar can't turn into the row", t);
            return null;
        }
    }

    /**
     * Replaces {@code AnimatorSet.playSequentially} where Gboard plays the keyboard's way out and
     * then the bar's way in.
     */
    public static void playMinimize(AnimatorSet set, Animator[] parts) {
        boolean pair = parts != null && parts.length == 2 && parts[0] != null && parts[1] != null;
        if (pair && RamblerRowMorph.playDown(set, parts[0], parts[1])) {
            return;
        }
        if (!pair || !isOurs(parts[1])) {
            set.playSequentially(parts);
            return;
        }
        parts[1].setStartDelay(Math.round(Math.max(0L, parts[0].getDuration()) * OVERLAP_START));
        set.playTogether(parts);
    }

    /** Replaces {@code playSequentially} where Gboard plays the bar's way out and the keyboard's way in. */
    public static void playExpand(AnimatorSet set, Animator[] parts) {
        if (parts != null && parts.length == 2) {
            RamblerRowMorph.softenRise(parts[0], parts[1]);
        }
        set.playSequentially(parts);
    }

    private static boolean isOurs(Animator animator) {
        return animator instanceof ObjectAnimator && animator.getDuration() == ENTER_MS;
    }

    /** Bars docked to a side, and Gboard's own one next to the cursor, already move differently. */
    private static boolean isBottomBar(View bar, boolean sideways) {
        return bar != null && !sideways && BAR_CLASS.equals(bar.getClass().getName());
    }

    static Animator animate(View bar, float alpha0, float alpha1, float scale0, float scale1,
            float y0, float y1, long duration, Interpolator interpolator) {
        ObjectAnimator move = ObjectAnimator.ofPropertyValuesHolder(bar,
                PropertyValuesHolder.ofFloat(View.ALPHA, alpha0, alpha1),
                PropertyValuesHolder.ofFloat(View.SCALE_X, scale0, scale1),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, scale0, scale1),
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, y0, y1));
        move.setDuration(duration);
        move.setInterpolator(interpolator);
        move.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                bar.setPivotX(bar.getWidth() / 2f);
                bar.setPivotY(bar.getHeight());
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                // Also runs after a cancel. The same view is reused, so never leave it faded.
                bar.setAlpha(1f);
                bar.setScaleX(1f);
                bar.setScaleY(1f);
                bar.setTranslationY(0f);
            }
        });
        return move;
    }
}
