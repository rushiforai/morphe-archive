package app.template.extension.runna;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Unit tests for the appearance screen's colour arithmetic. */
public class RunnaColourMathTest {

    @Test
    public void parseHex_acceptsBothSpellings() {
        assertEquals(0xFF35CCB6, RunnaColourMath.parseHex("#35CCB6"));
        assertEquals(0xFF35CCB6, RunnaColourMath.parseHex("35ccb6"));
        assertEquals(0xFF000000, RunnaColourMath.parseHex("#000000"));
    }

    @Test
    public void parseHex_rejectsMalformedValues() {
        assertEquals(RunnaColourMath.INVALID, RunnaColourMath.parseHex(null));
        assertEquals(RunnaColourMath.INVALID, RunnaColourMath.parseHex(""));
        assertEquals(RunnaColourMath.INVALID, RunnaColourMath.parseHex("35ccb"));
        assertEquals(RunnaColourMath.INVALID, RunnaColourMath.parseHex("#35ccbg"));
        assertEquals(RunnaColourMath.INVALID, RunnaColourMath.parseHex("teal"));
        assertEquals(-1, RunnaColourMath.parseHex("#ffffff"));
        assertTrue(!RunnaColourMath.isHex("#12345"));
    }

    @Test
    public void toHex_roundTrips() {
        assertEquals("#35CCB6", RunnaColourMath.toHex(RunnaColourMath.parseHex("#35ccb6")));
        assertEquals("#000000", RunnaColourMath.toHex(0xFF000000));
    }

    @Test
    public void hsv_matchesKnownValues() {
        float[] teal = RunnaColourMath.hsv(0xFF35CCB6);
        assertEquals(0.47f, teal[0], 0.02f);
        assertEquals(0.74f, teal[1], 0.02f);
        assertEquals(0.80f, teal[2], 0.02f);

        float[] white = RunnaColourMath.hsv(0xFFFFFFFF);
        assertEquals(0f, white[1], 0.0001f);
        assertEquals(1f, white[2], 0.0001f);
    }

    @Test
    public void argb_invertsHsv() {
        int[] colours = {0xFF35CCB6, 0xFF881111, 0xFF123456, 0xFF777777, 0xFF00FF00};
        for (int colour : colours) {
            float[] hsv = RunnaColourMath.hsv(colour);
            int back = RunnaColourMath.argb(hsv[0], hsv[1], hsv[2]);
            assertEquals(colour & 0x00FFFFFF, back & 0x00FFFFFF);
        }
    }

    @Test
    public void argb_clampsOutOfRangeInput() {
        assertEquals(0xFF000000, RunnaColourMath.argb(-1f, 0f, 0f));
        assertEquals(0xFFFFFFFF, RunnaColourMath.argb(2f, 0f, 1f));
    }

    @Test
    public void onColourFor_picksTheReadableTextColour() {
        assertEquals(0xFF10131A, RunnaColourMath.onColourFor(0xFF35CCB6));
        assertEquals(0xFFFFFFFF, RunnaColourMath.onColourFor(0xFF10131A));
        assertEquals(0xFF10131A, RunnaColourMath.onColourFor(0xFFFFFF00));
    }

    @Test
    public void contrast_isSymmetricAndBounded() {
        double light = RunnaColourMath.contrast(0xFFFFFFFF, 0xFF000000);
        assertEquals(21.0, light, 0.01);
        assertEquals(light, RunnaColourMath.contrast(0xFF000000, 0xFFFFFFFF), 0.0001);
        assertEquals(1.0, RunnaColourMath.contrast(0xFF35CCB6, 0xFF35CCB6), 0.0001);
    }
}