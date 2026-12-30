package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BarSizesTest {
    @Test
    public void saysTheSizes() {
        assertEquals("bar 186, page ends 39 above the bottom, navigation 63, window 1440 x 3120",
                BarSizes.words(186, 39, 63, 1440, 3120));
    }

    @Test
    public void whatIsUnknownSaysSo() {
        assertEquals("bar 186, page ends ? above the bottom, navigation ?, window 1440 x 3120",
                BarSizes.words(186, -1, -1, 1440, 3120));
    }

    @Test
    public void fitsTheServersLimit() {
        // The reports server turns away a value over 120 characters.
        assertTrue(BarSizes.words(99999, 99999, 99999, 99999, 99999).length() <= 120);
    }
}
