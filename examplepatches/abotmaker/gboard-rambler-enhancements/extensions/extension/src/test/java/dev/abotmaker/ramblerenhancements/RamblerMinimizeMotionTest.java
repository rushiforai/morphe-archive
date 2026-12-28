package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.LinearInterpolator;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public final class RamblerMinimizeMotionTest {
    private final View view = new View(RuntimeEnvironment.getApplication());

    private Animator enterLike() {
        return RamblerMinimizeMotion.animate(view, 0f, 1f, 0.94f, 1f, 28f, 0f,
                RamblerMinimizeMotion.ENTER_MS, new LinearInterpolator());
    }

    @Test
    public void otherViewsAndSideBarsKeepGboardsAnimation() {
        assertNull(RamblerMinimizeMotion.enter(view, false));
        assertNull(RamblerMinimizeMotion.exit(view, false));
        assertNull(RamblerMinimizeMotion.enter(view, true));
        assertNull(RamblerMinimizeMotion.enter(null, false));
    }

    @Test
    public void theBarIsNeverLeftFadedOrMoved() {
        Animator fade = RamblerMinimizeMotion.animate(view, 1f, 0f, 1f, 0.97f, 0f, 10f,
                RamblerMinimizeMotion.EXIT_MS, new LinearInterpolator());
        view.setAlpha(0.3f);
        view.setScaleX(0.97f);
        view.setTranslationY(10f);
        for (Animator.AnimatorListener listener : fade.getListeners()) {
            listener.onAnimationEnd(fade);
        }
        assertEquals(1f, view.getAlpha(), 0f);
        assertEquals(1f, view.getScaleX(), 0f);
        assertEquals(0f, view.getTranslationY(), 0f);
    }

    @Test
    public void theBarComesInWhileTheKeyboardIsStillLeaving() {
        Animator keyboard = ValueAnimator.ofInt(0, 100).setDuration(250L);
        Animator bar = enterLike();
        AnimatorSet set = new AnimatorSet();
        RamblerMinimizeMotion.playMinimize(set, new Animator[] {keyboard, bar});
        assertEquals(125L, bar.getStartDelay());
        assertEquals(425L, set.getTotalDuration());
    }

    @Test
    public void gboardsOwnAnimationsStillPlayOneAfterTheOther() {
        Animator keyboard = ValueAnimator.ofInt(0, 100).setDuration(250L);
        Animator bar = ValueAnimator.ofInt(0, 100).setDuration(300L);
        AnimatorSet set = new AnimatorSet();
        RamblerMinimizeMotion.playMinimize(set, new Animator[] {keyboard, bar});
        assertEquals(0L, bar.getStartDelay());
        assertEquals(550L, set.getTotalDuration());
    }
}
