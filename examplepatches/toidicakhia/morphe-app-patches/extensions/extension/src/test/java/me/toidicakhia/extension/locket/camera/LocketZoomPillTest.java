package me.toidicakhia.extension.locket.camera;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class LocketZoomPillTest {
    @Test void acceptsExactlyThreeOrderedFiniteRatios() {
        assertArrayEquals(new float[] {.5f, 1f, 2f}, LocketZoomPill.parseStops("0.5,1,2"));
        for (String invalid : new String[] {"1,2", "1,2,3,4", "1,1,2", "2,1,3",
                "NaN,1,2", "0,1,2", "1,2,Infinity", "1,2,101"}) {
            assertThrows(IllegalArgumentException.class, () -> LocketZoomPill.parseStops(invalid));
        }
    }
}
