package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** The icon strokes are well formed and stay on their grid. */
public class EditGlyphTest {
    @Test
    public void everyStrokeIsALineOnTheGrid() {
        List<String> glyphs = new ArrayList<>(List.of(EditGlyph.UP, EditGlyph.DOWN));
        for (EditButton button : EditButton.values()) glyphs.add(button.glyph);
        for (String glyph : glyphs) {
            for (String stroke : glyph.split(" ")) {
                float[][] points = EditGlyph.points(stroke);
                assertTrue(stroke, points.length >= 2);
                for (float[] point : points) {
                    assertTrue(stroke, point[0] >= 2 && point[0] <= EditGlyph.GRID - 2);
                    assertTrue(stroke, point[1] >= 2 && point[1] <= EditGlyph.GRID - 2);
                }
            }
        }
    }

    @Test
    public void aRoundCornerFitsBetweenItsNeighbours() {
        for (EditButton button : EditButton.values()) {
            for (String stroke : button.glyph.split(" ")) {
                float[][] points = EditGlyph.points(stroke);
                assertEquals(stroke, 0f, points[0][2], 0f);
                for (int i = 1; i < points.length; i++) {
                    float room = (float) Math.hypot(points[i][0] - points[i - 1][0], points[i][1] - points[i - 1][1]);
                    assertTrue(stroke, points[i][2] + points[i - 1][2] <= room);
                }
            }
        }
    }

    @Test
    public void aStrokeSaysItsCornersAndWhetherItIsADetail() {
        assertTrue(EditGlyph.isDetail("~8,11-14,11"));
        assertFalse(EditGlyph.isDetail("8,11-14,11"));
        assertArrayEquals(new float[] {8f, 10.5f, 0f}, EditGlyph.points("~8,10.5-14,11")[0], 0f);
        assertArrayEquals(new float[] {18f, 7.5f, 2f}, EditGlyph.points("13,7.5-18,7.5,2-18,18")[1], 0f);
        assertArrayEquals(new float[] {16f, 7.5f}, EditGlyph.towards(new float[] {18f, 7.5f, 2f}, new float[] {13f, 7.5f, 0f}), 0.001f);
    }
}
