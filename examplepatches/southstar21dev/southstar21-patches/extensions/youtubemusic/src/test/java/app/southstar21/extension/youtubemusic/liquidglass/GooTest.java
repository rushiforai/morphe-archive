package app.southstar21.extension.youtubemusic.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import app.southstar21.extension.shared.liquidglass.Goo;
import app.southstar21.extension.shared.liquidglass.Melt;
import org.junit.Test;

/** The outline around melted shapes: exact when alone, one piece when joined, smooth throughout. */
public class GooTest {
    private static final float CELL = 12f;

    @Test
    public void aCircleAloneIsThatCircle() {
        Goo goo = new Goo();
        goo.add(300, 200, 84, 84, 0, 0);
        Loops out = Loops.of(goo, 0f, CELL);
        assertEquals(1, out.loops.size());
        for (float[] p : out.loops.get(0)) assertEquals(84, Math.hypot(p[0] - 300, p[1] - 200), 0.5);
        assertEquals(Math.PI * 84 * 84, out.area(), 150);
    }

    @Test
    public void aCapsuleAloneIsThatCapsule() {
        Goo goo = new Goo();
        goo.add(500, 200, 450, 96, 0, 0);
        Loops out = Loops.of(goo, 0f, CELL);
        assertEquals(1, out.loops.size());
        for (float[] p : out.loops.get(0)) assertEquals(0, goo.distance(p[0], p[1]), 0.5);
    }

    @Test
    public void apartIsTwoLoopsAndOverlappingIsOne() {
        Goo goo = new Goo();
        goo.add(100, 100, 80, 80, 0, 0);
        goo.add(300, 100, 80, 80, 30, 0);
        assertEquals(2, Loops.of(goo, 0f, CELL).loops.size());
        goo.clear();
        goo.add(100, 100, 80, 80, 0, 0);
        goo.add(230, 100, 80, 80, 30, 0);
        assertEquals(1, Loops.of(goo, 0f, CELL).loops.size());
    }

    @Test
    public void growingAShapeIsItsShadow() {
        Goo goo = new Goo();
        goo.add(300, 200, 84, 84, 0, 0);
        for (float[] p : Loops.of(goo, 9f, CELL).loops.get(0)) {
            assertEquals(93, Math.hypot(p[0] - 300, p[1] - 200), 0.6);
        }
    }

    @Test
    public void nonsenseDrawsNothing() {
        Goo goo = new Goo();
        assertEquals(0, goo.trace(new Loops(), 0f, CELL));
        goo.add(0, 0, Float.NaN, 10, 0, 0);
        goo.add(0, 0, 10, -5, 0, 0);
        assertEquals(0, goo.count);
        goo.add(0, 0, 1e7f, 1e7f, 0, 0);
        assertEquals(0, goo.trace(new Loops(), 0f, CELL));
    }

    @Test
    public void aNeckThinsPartsAndLeavesNoSpikes() {
        int before = 1, changes = 0;
        for (float p = 0f; p <= 1f; p += 0.01f) {
            Goo goo = new Goo();
            goo.add(200, 200, 100, 100, 0, 0);
            goo.add(480, 200, 80, 80, 48 * Melt.clamp(Melt.thin(p, 0.3f) / 0.25f, 0, 1), 0);
            Melt.neck(goo, 300, 400, 200, Melt.thin(p, 0.3f), 160, 45, 42, 60, 0.56f, false, 0);
            Loops out = Loops.of(goo, 0f, CELL);
            assertTrue("sharp at " + p + ": " + out.sharpest(), out.sharpest() < 60f);
            if (out.loops.size() != before) changes++;
            before = out.loops.size();
        }
        assertEquals("parts once", 1, changes);
        assertEquals(2, before);
    }
}
