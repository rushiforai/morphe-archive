package app.southstar21.extension.instagram.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.southstar21.extension.shared.settings.MaterialControls;

public class MaterialControlsTest {
    @Test
    public void springStartsAtRestGoesALittlePastAndSettles() {
        assertEquals(0f, MaterialControls.SPRING.getInterpolation(0f), 0f);
        assertEquals(1f, MaterialControls.SPRING.getInterpolation(1f), 0f);
        float most = 0f;
        for (int i = 0; i <= 100; i++) most = Math.max(most, MaterialControls.SPRING.getInterpolation(i / 100f));
        // The switch's thumb has room for about a tenth of its way past either end.
        assertTrue(most > 1.02f && most < 1.1f);
        // Nothing jumps when the time is up.
        assertEquals(1f, MaterialControls.SPRING.getInterpolation(0.999f), 0.01f);
    }
}
