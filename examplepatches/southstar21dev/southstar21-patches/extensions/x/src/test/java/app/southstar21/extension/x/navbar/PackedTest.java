package app.southstar21.extension.x.navbar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PackedTest {
    private static long pack(float x, float y) {
        return (long) Float.floatToRawIntBits(x) << 32 | Float.floatToRawIntBits(y) & 0xFFFFFFFFL;
    }

    @Test
    public void unpacksColors() {
        assertEquals(0xFF1D9BF0, Packed.argb(0xFF1D9BF0L << 32));
    }

    @Test
    public void packsColorsAsComposeDoes() {
        assertEquals(0xFF1D9BF0L << 32, Packed.color(0xFF1D9BF0));
        assertEquals(0xFFFFFFFF, Packed.argb(Packed.color(0xFFFFFFFF)));
    }

    @Test
    public void unpacksOffsets() {
        long offset = pack(12.5f, -340f);
        assertEquals(12.5f, Packed.x(offset), 0f);
        assertEquals(-340f, Packed.y(offset), 0f);
        assertTrue(Packed.known(offset));
        assertFalse(Packed.known(pack(Float.NaN, Float.NaN)));
    }
}
