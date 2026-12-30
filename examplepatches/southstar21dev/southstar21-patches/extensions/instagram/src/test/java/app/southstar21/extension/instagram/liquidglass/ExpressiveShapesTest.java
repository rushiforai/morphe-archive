package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import app.southstar21.extension.shared.settings.ExpressiveShapes;

public class ExpressiveShapesTest {
    private static final int[] ALL = {ExpressiveShapes.CIRCLE, ExpressiveShapes.COOKIE_4, ExpressiveShapes.COOKIE_7,
            ExpressiveShapes.COOKIE_9, ExpressiveShapes.COOKIE_12, ExpressiveShapes.SUNNY, ExpressiveShapes.CLOVER};

    @Test
    public void everyShapeFillsItsBoxAndIsClosed() {
        for (int shape : ALL) {
            float[] r = ExpressiveShapes.shape(shape);
            double reach = 0;
            for (int i = 0; i < r.length; i++) {
                assertTrue(shape + " at " + i + ": " + r[i], r[i] > 0.5f && r[i] < 1.45f);
                double a = 2 * Math.PI * i / r.length;
                reach = Math.max(reach, r[i] * Math.max(Math.abs(Math.cos(a)), Math.abs(Math.sin(a))));
            }
            assertEquals("" + shape, 1.0, reach, 0.01);
        }
    }

    @Test
    public void shapesRepeatAroundTheCenter() {
        repeats(ExpressiveShapes.COOKIE_4, 4);
        repeats(ExpressiveShapes.COOKIE_9, 9);
        repeats(ExpressiveShapes.COOKIE_12, 12);
        repeats(ExpressiveShapes.CLOVER, 4);
    }

    @Test
    public void turnedShapesReachFurtherAndAreMeasuredSo() {
        float[] square = ExpressiveShapes.shape(ExpressiveShapes.COOKIE_4);
        assertEquals(1f, ExpressiveShapes.reach(square, square, 0f, 0), 0.01f);
        assertEquals(1f, ExpressiveShapes.reach(square, square, 0f, Math.PI / 2), 0.01f);
        assertTrue(ExpressiveShapes.reach(square, square, 0f, Math.PI / 4) > 1.15f);
        float[] circle = ExpressiveShapes.shape(ExpressiveShapes.CIRCLE);
        assertEquals(1f, ExpressiveShapes.reach(circle, square, 0f, Math.PI / 4), 0.01f);
    }

    private static void repeats(int shape, int times) {
        float[] r = ExpressiveShapes.shape(shape);
        int step = r.length / times;
        for (int i = 0; i < r.length; i++) assertEquals(shape + " at " + i, r[i], r[(i + step) % r.length], 1e-3f);
    }

    @Test
    public void bumpsAreWhereTheyShouldBe() {
        float[] cookie = ExpressiveShapes.shape(ExpressiveShapes.COOKIE_9);
        // A bump at the top, a dent half a turn of one bump on.
        assertTrue(cookie[0] > cookie[10] + 0.05f);
        float[] clover = ExpressiveShapes.shape(ExpressiveShapes.CLOVER);
        // Four leaves on the diagonals, notched straight up.
        assertTrue(clover[22] > clover[0] + 0.2f);
    }
}
