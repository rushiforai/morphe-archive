package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GlassSheetTest {
    private static long color(int argb) {
        return (long) argb << 32;
    }

    @Test
    public void onlyPlainSheetsTurnIntoGlass() {
        assertTrue(GlassSheet.isPlain(color(0xFF000000)));
        assertTrue(GlassSheet.isPlain(color(0xFFFFFFFF)));
        assertTrue(GlassSheet.isPlain(color(0xFF16181C)));
        assertTrue(GlassSheet.isPlain(color(0xFF15202B)));
        assertFalse(GlassSheet.isPlain(color(0xFF1D9BF0)));
        assertFalse(GlassSheet.isPlain(0));
        assertFalse(GlassSheet.isPlain(color(0xFFF4212E)));
    }
}
