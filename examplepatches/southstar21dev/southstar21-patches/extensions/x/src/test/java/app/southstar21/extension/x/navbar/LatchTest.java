package app.southstar21.extension.x.navbar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LatchTest {
    @Test
    public void stopsOnceAndKeepsTheFirstReason() {
        int[] told = {0};
        Latch latch = new Latch(() -> told[0]++);
        assertTrue(latch.holds());
        assertNull(latch.why());
        latch.stopped("Drawing", new IllegalStateException("first"));
        latch.stopped("Tapping", new IllegalStateException("second"));
        assertFalse(latch.holds());
        assertEquals(1, told[0]);
        assertTrue(latch.why().contains("Drawing") && latch.why().contains("first"));
    }
}
