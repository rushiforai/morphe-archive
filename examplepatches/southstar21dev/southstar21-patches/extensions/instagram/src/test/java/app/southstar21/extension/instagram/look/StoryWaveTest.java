package app.southstar21.extension.instagram.look;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StoryWaveTest {
    @Test
    public void biggerRingsHaveMoreWavesAndSmallOnesKeepEnough() {
        assertEquals(8, AvatarShapes.waves(16));
        assertTrue(AvatarShapes.waves(40) > AvatarShapes.waves(28));
        // Whole waves only, about 15 dp each.
        assertEquals(17, AvatarShapes.waves(40));
    }
}
