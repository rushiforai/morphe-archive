package app.morphe.extension.instagram.patches.navigation.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class DirectThreadGlassTest {

    @Test
    public void computeCircleDiameterPreventsNeighborOverlap() {
        float density = 3f;
        // 3 right-side buttons spaced 48dp apart inside a 56dp header:
        // diameter must stay <= 48dp - 8dp = 40dp so circles never touch.
        float[] centers = new float[]{
                36f * density,
                250f * density,
                298f * density,
                346f * density
        };
        float d = DirectThreadGlass.computeCircleDiameter(density, Math.round(56f * density), centers);
        assertEquals(40f * density, d, 0.01f);
        assertTrue(d < 48f * density);
    }

    @Test
    public void computeCircleDiameterCapsToTarget42dpWhenButtonsHaveWideSpacing() {
        float density = 3f;
        float[] centers = new float[]{36f * density, 320f * density};
        float d = DirectThreadGlass.computeCircleDiameter(density, Math.round(56f * density), centers);
        assertEquals(42f * density, d, 0.01f);
    }
}
