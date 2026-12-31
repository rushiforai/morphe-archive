package app.template.extension.zalo.modernui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SpringTest {
    @Test
    public void menuSpringOvershootsOnceAndSettlesWithinASecond() {
        Spring spring = new Spring();
        spring.target = 1f;
        float peak = 0f;
        int frames = 0;
        while (!spring.atRest() && frames < 120) {
            spring.step(1f / 60f, HeaderMenu.STIFFNESS, HeaderMenu.DAMPING_RATIO);
            peak = Math.max(peak, spring.value);
            frames++;
        }
        assertTrue("frames: " + frames, frames < 60);
        assertTrue("peak: " + peak, peak > 1.05f && peak < 1.2f);
        assertEquals(1f, spring.value, 0.001f);
    }
}
