package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class FitShapeTest {
    private static float[] round() {
        float[] r = new float[FitShape.KEYS];
        java.util.Arrays.fill(r, 4.2f);
        r[15] = r[19] = 13;
        return r;
    }

    private static FitShape.Key[] sample(int i, float h) {
        return FitShape.stretch(FitShape.sample(i), FitShape.H, h);
    }

    /** Written to build/ to be looked at: one line per key, "x,y x,y ...". */
    @Test
    public void draws() throws Exception {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < FitShape.SAMPLES.length; i++) {
            FitShape.Key[] k = sample(i, 221);
            FitShape.Outline[] o = FitShape.outlines(k, 221, round(), 999);
            for (int j = 0; j < o.length; j++) {
                b.append(i).append(' ').append(j).append(' ').append(k[j].x).append(',').append(k[j].y).append(' ');
                for (int q = 0; q < o[j].p.length; q += 2) b.append(o[j].p[q]).append(',').append(o[j].p[q + 1]).append(' ');
                b.append('\n');
            }
        }
        File f = new File("build/fit-shapes.txt");
        f.getParentFile().mkdirs();
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write(b.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    /** The keys cover the keyboard with gaps between them, and none lies over another. */
    @Test
    public void keysShareTheKeyboard() {
        for (int i = 0; i < FitShape.SAMPLES.length; i++) {
            for (float h : new float[] {180, 221, 300}) {
                FitShape.Key[] k = sample(i, h);
                FitShape.Outline[] o = FitShape.outlines(k, h, round(), 999);
                int in = 0, all = 0, wrong = 0;
                for (float y = 1; y < h; y += 2) {
                    for (float x = 1; x < FitShape.W; x += 2) {
                        all++;
                        int n = 0;
                        for (int q = 0; q < o.length; q++) {
                            if (!o[q].contains(x, y)) continue;
                            n++;
                            if (FitShape.hit(k, x, y) != q) wrong++;
                        }
                        assertTrue(i + " two keys at " + x + "," + y, n < 2);
                        in += n;
                    }
                }
                assertEquals(i + ": a place drawn as another key's", 0, wrong);
                assertTrue(i + " " + h + " covered " + in * 100 / all + "%", in > all * .8);
                for (int q = 0; q < o.length; q++) {
                    assertTrue(o[q].left >= -.1f && o[q].right <= FitShape.W + .1f && o[q].top >= -.1f && o[q].bottom <= h + .1f);
                    assertTrue(i + " key " + q + " is small", o[q].right - o[q].left > 28 && o[q].bottom - o[q].top > 24);
                }
            }
        }
    }

    /** A flick as the finger makes it on a key gives that key's letter. */
    @Test
    public void picksTheFingersOwnDirections() {
        FitShape.Key k = new FitShape.Key();
        k.t = -30;
        FitShape.straight(k);
        assertEquals(FitShape.LEFT, FitShape.pick(k, 150));
        assertEquals(FitShape.UP, FitShape.pick(k, -120));
        assertEquals(FitShape.UP, FitShape.pick(k, -140));  // a plain keyboard hears "left" here
        assertEquals(FitShape.RIGHT, FitShape.pick(k, -30));
        assertEquals(FitShape.DOWN, FitShape.pick(k, 60));
        k.a[FitShape.DOWN] = 90;
        assertEquals(FitShape.DOWN, FitShape.pick(k, 35));  // halfway is 30
        assertEquals(FitShape.RIGHT, FitShape.pick(k, 20));
    }

    /** Measuring a known hand gives its layout back. */
    @Test
    public void measures() {
        for (boolean flicks : new boolean[] {true, false}) {
            List<FitShape.Step> steps = FitShape.steps(flicks);
            assertEquals(flicks ? 59 : 12, steps.size());
            FitShape.Key[] hand = sample(1, 221);
            List<FitShape.Touch> done = new ArrayList<>();
            for (FitShape.Step s : steps) {
                FitShape.Key k = hand[s.key];
                float dx = 0, dy = 0;
                if (s.dir >= 0) {
                    dx = (float) (40 * Math.cos(FitShape.rad(k.a[s.dir])));
                    dy = (float) (40 * Math.sin(FitShape.rad(k.a[s.dir])));
                }
                FitShape.Touch t = new FitShape.Touch(k.x, k.y, dx / 2, dy / 2, dx, dy);
                assertNull(FitShape.wrong(steps, done, t));
                done.add(t);
            }
            FitShape.Key[] got = FitShape.fromTouches(steps, done, 221);
            for (int i = 0; i < FitShape.KANA; i++) {
                assertEquals(hand[i].x, got[i].x, .1f);
                assertEquals(Math.min(hand[i].y, 201), got[i].y, .1f);  // kept off the edge
                assertEquals(hand[i].t, got[i].t, flicks ? .1f : 14);
                for (float a : got[i].a) assertFalse(Float.isNaN(a));
            }
        }
    }

    @Test
    public void refusesTouchesThatDoNotFit() {
        List<FitShape.Step> steps = FitShape.steps(true);
        List<FitShape.Touch> done = new ArrayList<>();
        assertNotNull(FitShape.wrong(steps, done, new FitShape.Touch(100, 50, 20, 0, 40, 0)));  // a tap that moved
        done.add(new FitShape.Touch(100, 50, 0, 0, 0, 0));
        assertNotNull(FitShape.wrong(steps, done, new FitShape.Touch(100, 50, 0, 0, -5, 0)));   // too short
        assertNotNull(FitShape.wrong(steps, done, new FitShape.Touch(100, 50, 20, 0, 40, 0)));  // the other way
        assertNotNull(FitShape.wrong(steps, done, new FitShape.Touch(200, 50, -20, 0, -40, 0)));  // on another key
        assertNull(FitShape.wrong(steps, done, new FitShape.Touch(104, 48, -20, -3, -40, -12)));
    }

    private static double area(FitShape.Outline o) {
        double a = 0;
        for (int i = 0, j = o.p.length - 2; i < o.p.length; j = i, i += 2) a += o.p[j] * o.p[i + 1] - o.p[i] * o.p[j + 1];
        return Math.abs(a / 2);
    }

    private static FitShape.Key moved(FitShape.Key k, float x, float y) {
        FitShape.Key to = k.copy();
        to.x = x;
        to.y = y;
        return to;
    }

    /** Wherever a key is dragged, on or over the others, none of them is squeezed to a sliver. */
    @Test
    public void keysGiveWayToADraggedOne() {
        java.util.Random r = new java.util.Random(5);
        float h = 251;
        for (int i = 0; i < FitShape.SAMPLES.length; i++) {
            FitShape.Key[] was = sample(i, h);
            for (int n = 0; n < 160; n++) {
                int sel = r.nextInt(FitShape.KEYS);
                float x = 16 + r.nextFloat() * (FitShape.W - 32), y = 12 + r.nextFloat() * (h - 24);
                FitShape.Key[] k = FitShape.settle(was, sel, moved(was[sel], x, y), h);
                FitShape.Outline[] o = FitShape.outlines(k, h, round(), 999);
                for (int q = 0; q < o.length; q++) {
                    String at = i + ": key " + q + " with " + sel + " at " + x + "," + y;
                    assertTrue(at + " area " + area(o[q]), area(o[q]) > 1500);
                    assertTrue(at + " size", o[q].right - o[q].left > 35 && o[q].bottom - o[q].top > 35);
                    assertTrue(at + " outside", k[q].x > 10 && k[q].x < FitShape.W - 10 && k[q].y > 8 && k[q].y < h - 8);
                }
            }
        }
    }

    /** A key put where it was moves nothing; a short way with room moves only that key. */
    @Test
    public void keysOutOfTheWayStay() {
        for (int i = 0; i < FitShape.SAMPLES.length; i++) {
            FitShape.Key[] was = sample(i, 251);
            for (int sel = 0; sel < FitShape.KEYS; sel++) {
                FitShape.Key[] k = FitShape.settle(was, sel, was[sel], 251);
                for (int q = 0; q < k.length; q++) {
                    assertEquals(was[q].x, k[q].x, .01f);
                    assertEquals(was[q].y, k[q].y, .01f);
                }
            }
        }
        FitShape.Key[] was = sample(0, 251), k = FitShape.settle(was, 4, moved(was[4], was[4].x + 8, was[4].y + 5), 251);
        assertEquals(was[4].x + 8, k[4].x, .01f);
        for (int q = 0; q < k.length; q++) if (q != 4) assertEquals(was[q].x, k[q].x, .01f);
    }

    /** Shapes already spoiled by an old version stay as they are until their keys are pulled apart. */
    @Test
    public void closeKeysMayStayClose() {
        FitShape.Key[] was = sample(1, 251);
        was[1].x = was[0].x + 12;
        was[1].y = was[0].y + 4;
        FitShape.Key[] k = FitShape.settle(was, 8, was[8], 251);
        assertEquals(was[1].x, k[1].x, .01f);
        FitShape.Key[] apart = FitShape.settle(was, 1, moved(was[1], was[0].x + 75, was[0].y - 20), 251);
        assertTrue(area(FitShape.outlines(apart, 251, round(), 999)[0]) > 1300);
    }

    /** The largest size a key can be given still leaves the others room. */
    @Test
    public void keysGiveWayToALargerOne() {
        for (int i = 0; i < FitShape.SAMPLES.length; i++) {
            FitShape.Key[] was = sample(i, 251);
            for (int sel = 0; sel < FitShape.KEYS; sel++) {
                FitShape.Key big = was[sel].copy();
                big.w *= 2.2f;
                big.h *= 2.2f;
                FitShape.Outline[] o = FitShape.outlines(FitShape.settle(was, sel, big, 251), 251, round(), 999);
                for (int q = 0; q < o.length; q++) assertTrue(i + " " + sel + ": key " + q + " area " + area(o[q]), area(o[q]) > 1100);
            }
        }
    }

    /** Gboard's grid; [cut]: without its three-state keyboard, ?123 and the emoji share a key. */
    private static float[][] grid(boolean cut) {
        List<float[]> r = new ArrayList<>();
        for (int c = 0; c < 5; c++) {
            for (int y = 0; y < 4; y++) {
                float x = c * 80, t = y * 60;
                if (cut && c == 0 && y == 2) {
                    r.add(new float[] {x + 39, t, x + 76, t + 54});
                    r.add(new float[] {x, t, x + 37, t + 54});
                } else {
                    r.add(new float[] {x, t, x + 76, t + 54});
                }
            }
        }
        return r.toArray(new float[0][]);
    }

    @Test
    public void findsTheKeyThatIsTwo() {
        int[] pair = FitShape.halves(grid(true));
        assertNotNull(pair);
        assertEquals("the left one first", 3, pair[0]);
        assertEquals(2, pair[1]);
        assertNull(FitShape.halves(grid(false)));
        float[][] apart = grid(true);
        apart[2][0] += 300;
        apart[2][2] += 300;
        assertNull(FitShape.halves(apart));
    }

    /** Cut in two, a key's halves fill its place; the others stay as they are. */
    @Test
    public void halvesFillTheKey() {
        for (int i = 0; i < FitShape.SAMPLES.length; i++) {
            for (float h : new float[] {180, 251}) {
                FitShape.Key[] k = sample(i, h), two = FitShape.split(k, 14, h);
                assertEquals(FitShape.KEYS + 1, two.length);
                float[] round = java.util.Arrays.copyOf(round(), 21);
                round[20] = 4.2f;
                FitShape.Outline[] was = FitShape.outlines(k, h, round(), 999), is = FitShape.outlines(two, h, round, 999);
                for (int q = 0; q < FitShape.KEYS; q++) {
                    if (q != 14) assertEquals(i + " key " + q, area(was[q]), area(is[q]), area(was[q]) * .04f + 1);
                }
                assertTrue(i + ": " + area(is[14]) + " " + area(is[20]) + " of " + area(was[14]),
                    area(is[14]) > area(was[14]) * .25f && area(is[20]) > area(was[14]) * .25f);
                for (float y = 1; y < h; y += 3) {
                    for (float x = 1; x < FitShape.W; x += 3) {
                        int a = FitShape.hit(k, x, y), b = FitShape.hit(two, x, y);
                        if (was[a].contains(x, y)) assertEquals(i + " at " + x + "," + y, a, b == 20 ? 14 : b);
                    }
                }
            }
        }
    }
}
