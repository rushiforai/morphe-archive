package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AnimationSpeedTest {

    @Test
    public void springsGetTheFactorOnce() {
        // "Faster animations" on a phone at 1x: ValueAnimator already answers 0.5.
        assertEquals(0.5f, AnimationSpeed.springScale(0.5f, true, 0.5f), 0f);
        // Not scaled (Android refused the hidden setter, or nothing has run yet): the factor is still missing.
        assertEquals(0.5f, AnimationSpeed.springScale(1f, false, 0.5f), 0f);
        assertEquals(0f, AnimationSpeed.springScale(1f, false, 0f), 0f);
        // Both switches off: the system's own value.
        assertEquals(1.5f, AnimationSpeed.springScale(1.5f, false, 1f), 0f);
    }
}
