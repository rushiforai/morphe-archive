package app.template.extension.samsungkeyboard.look;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** The colour a toolbar background had before Frosted glass made it see-through. */
public class LookTest {
    @Test
    public void anOpaqueColourComesBackOpaque() {
        assertEquals(Integer.valueOf(0xFF17171A), Look.ownColor(0x0017171A, 0xFF));
        assertEquals(Integer.valueOf(0xFFF6F6F8), Look.ownColor(0xFFF6F6F8, 0xFF));
        // Pure black.
        assertEquals(Integer.valueOf(0xFF000000), Look.ownColor(0x00000000, 0xFF));
    }

    /** A background that was see-through by itself says nothing about the keyboard's look. */
    @Test
    public void aSeeThroughColourIsNoAnswer() {
        assertNull(Look.ownColor(0x00000000, 0));
        assertNull(Look.ownColor(0x0017171A, 0x80));
    }
}
