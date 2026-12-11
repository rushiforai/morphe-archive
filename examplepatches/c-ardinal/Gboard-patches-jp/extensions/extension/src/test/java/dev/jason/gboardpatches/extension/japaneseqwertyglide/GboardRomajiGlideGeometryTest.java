package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class GboardRomajiGlideGeometryTest {
    /** Key centers and sizes reported by Gboard 18.0.3 on a 1080 x 641 kana keyboard. */
    static List<GboardJapaneseRomajiGlide.KeyRect> gboardKeys() {
        List<GboardJapaneseRomajiGlide.KeyRect> keys = new ArrayList<GboardJapaneseRomajiGlide.KeyRect>();
        String[] rows = {"qwertyuiop", "asdfghjkl-", "zxcvbnm"};
        float[] firstX = {58, 58, 218};
        float[] centerY = {98, 252, 407};
        float[] heights = {154, 155, 155};
        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < rows[row].length(); column++) {
                keys.add(new GboardJapaneseRomajiGlide.KeyRect(rows[row].charAt(column),
                        firstX[row] + column * 107, centerY[row], 107, heights[row]));
            }
        }
        return keys;
    }

    @Test
    public void letterBoundsAreTheUnionOfLetterKeyRectangles() {
        GboardRomajiGlideGeometry geometry = GboardRomajiGlideGeometry.of(gboardKeys());
        Assert.assertEquals(4.5f, geometry.left, 1e-4f);
        Assert.assertEquals(21f, geometry.top, 1e-4f);
        Assert.assertEquals(1070f, geometry.width, 1e-4f);
        Assert.assertEquals(463.5f, geometry.height, 1e-4f);
        Assert.assertEquals((58 - 4.5f) / 1070f, geometry.coords[('q' - 'a') * 2], 1e-6f);
        Assert.assertEquals((407 - 21f) / 463.5f, geometry.coords[('m' - 'a') * 2 + 1], 1e-6f);
        Assert.assertEquals((1021 - 4.5f) / 1070f, geometry.coords[26 * 2], 1e-6f);
        for (byte present : geometry.mask) {
            Assert.assertEquals(1, present);
        }
    }

    @Test
    public void packNormalizesPointsAndClampsTimeSteps() {
        GboardRomajiGlideGeometry geometry = GboardRomajiGlideGeometry.of(gboardKeys());
        float[] packed = geometry.pack(Arrays.asList(
                new GboardJapaneseRomajiGlide.Point(4.5f, 21f, 0),
                new GboardJapaneseRomajiGlide.Point(1074.5f, 484.5f, 14),
                new GboardJapaneseRomajiGlide.Point(539.5f, 252.75f, 2000)));
        Assert.assertArrayEquals(new float[] {0f, 0f, 0f, 1f, 1f, 14f, 0.5f, 0.5f, 500f}, packed, 1e-6f);
    }

    @Test
    public void unknownTimesUseAFixedStep() {
        GboardRomajiGlideGeometry geometry = GboardRomajiGlideGeometry.of(gboardKeys());
        float[] packed = geometry.pack(Arrays.asList(
                new GboardJapaneseRomajiGlide.Point(10, 30), new GboardJapaneseRomajiGlide.Point(20, 40)));
        Assert.assertEquals(0f, packed[2], 0f);
        Assert.assertEquals(12f, packed[5], 0f);
    }

    @Test
    public void emptyKeysHaveNoGeometry() {
        Assert.assertNull(GboardRomajiGlideGeometry.of(new ArrayList<GboardJapaneseRomajiGlide.KeyRect>()));
    }
}
