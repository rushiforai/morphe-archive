package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Icons and candidates are told from keys whatever rows Gboard puts over them (its emoji row). */
public class GlassRowsTest {
    private static final float DP = 3, W = 1080, BOTTOM = 2400;
    private static final int PLAIN = 1411, EMOJI = 1276, KEYS = 1567;  // px, as measured on a phone

    private final List<GlassRows.Box> all = new ArrayList<>();
    private final GlassRows rows = new GlassRows();

    private void key(float x, float y, float w, float h) {
        all.add(new GlassRows.Box(x, y, w, h, false, true));
    }

    /** [n] keys side by side over the whole width [w]. */
    private void line(int n, float y, float h, float w) {
        for (int i = 0; i < n; i++) key(w / n * i, y, w / n, h);
    }

    /** The squares at the left end and the microphone. */
    private void icons(float y) {
        all.add(new GlassRows.Box(0, y, 130, 135, false, false));
        all.add(new GlassRows.Box(950, y, 130, 135, false, false));
    }

    private void candidates(int n, float y, float w) {
        for (int i = 0; i < n; i++) all.add(new GlassRows.Box(w / n * i, y, w / n, 135, true, false));
    }

    private void qwerty(float y) {
        int[] n = {10, 9, 9, 9};
        for (int i = 0; i < 4; i++) line(n[i], y + i * 165, 160, W);
    }

    private void look(float top) {
        rows.look(all, 0, top, W, BOTTOM, DP);
    }

    private int keys() {
        int n = 0;
        for (GlassRows.Box b : all) if (!b.candidate && b.top >= rows.edge) n++;
        return n;
    }

    private void is(int keys, int listed, float row) {
        assertEquals("keys", keys, keys());
        assertEquals("listed", listed, rows.listed);
        assertEquals("row", row, rows.row, 1.5f);
    }

    private void plain() {
        all.clear();
        icons(PLAIN);
        qwerty(KEYS);
        look(PLAIN);
    }

    @Test
    public void withoutTheEmojiRow() {
        plain();
        is(37, 0, KEYS);
        candidates(7, PLAIN, 950);
        look(PLAIN);
        is(37, 0, KEYS);
    }

    @Test
    public void iconsUnderTheEmojiRowAreNoKeys() {
        icons(EMOJI + 135);
        qwerty(KEYS);
        look(EMOJI);
        is(37, 0, KEYS);
        assertTrue(rows.edge > EMOJI + 270);  // the ground is blurred down to the keys
    }

    @Test
    public void candidatesUnderTheEmojiRowAreNoList() {
        icons(EMOJI + 135);
        qwerty(KEYS);
        look(EMOJI);
        candidates(7, EMOJI + 135, 950);
        look(EMOJI);
        is(37, 0, KEYS);
    }

    @Test
    public void candidatesInTheVeryFirstLook() {
        icons(EMOJI + 135);
        qwerty(KEYS);
        candidates(7, EMOJI + 135, 950);
        look(EMOJI);
        is(37, 0, KEYS);
    }

    /** The emoji row comes and goes (another app's field) while candidates are shown. */
    @Test
    public void theEmojiRowComesAndGoes() {
        plain();
        for (int top : new int[] {EMOJI, PLAIN, EMOJI}) {
            all.clear();
            icons(KEYS - 156);
            candidates(7, KEYS - 156, 950);
            qwerty(KEYS);
            look(top);
            is(37, 0, KEYS);
        }
    }

    @Test
    public void theOpenedListIsAList() {
        for (int top : new int[] {PLAIN, EMOJI}) for (int left = 0; left < 3; left++) {
            all.clear();
            icons(KEYS - 156);
            qwerty(KEYS);
            look(top);
            // It opens: the keys slide down under it, then only the lowest row is left, or nothing.
            for (int slide = 30; slide <= 600; slide += 30) {
                all.clear();
                icons(KEYS - 156);
                for (int y = 0; y * 135 < slide + 135; y++) candidates(5, KEYS - 156 + y * 135, W);
                qwerty(KEYS + slide);
                look(top);
                assertEquals("slide " + slide, KEYS, rows.row, 1.5f);
                assertTrue("slide " + slide, slide < 60 || rows.listed > 0);
            }
            all.clear();
            icons(KEYS - 156);
            for (int y = 0; y < 5; y++) candidates(5, KEYS - 156 + y * 135, W);
            if (left == 1) line(4, 2240, 135, W);
            if (left == 2) line(9, 2240, 135, W);
            look(top);
            is(left == 0 ? 0 : left == 1 ? 4 : 9, 20, KEYS);
            // And closes.
            all.clear();
            icons(KEYS - 156);
            qwerty(KEYS);
            look(top);
            is(37, 0, KEYS);
        }
    }

    @Test
    public void aListBeforeAnyKeysWereSeen() {
        icons(PLAIN);
        for (int y = 0; y < 5; y++) candidates(5, PLAIN + y * 135, W);
        line(4, 2240, 135, W);
        look(PLAIN);
        assertEquals(20, rows.listed);
        assertEquals(-1, rows.row, 0);
        plain();
        is(37, 0, KEYS);
    }

    /** Many icons, as wide as the keyboard: the row with the shapes of keys is the first. */
    @Test
    public void aFullRowOfIcons() {
        for (int i = 0; i < 6; i++) all.add(new GlassRows.Box(180 * i, EMOJI + 135, 180, 135, false, false));
        qwerty(KEYS);
        look(EMOJI);
        is(37, 0, KEYS);
    }

    @Test
    public void otherKeyboards() {
        icons(PLAIN);  // 12 keys: 4 rows of 5
        for (int i = 0; i < 4; i++) line(5, KEYS + i * 190, 185, W);
        look(PLAIN);
        is(20, 0, KEYS);

        candidates(7, PLAIN, 950);  // a row of digits appears while candidates are shown
        line(10, KEYS, 100, W);
        all.removeIf(b -> b.keytop && b.height == 185);
        qwerty(KEYS + 105);
        look(PLAIN);
        is(47, 0, KEYS);

        all.clear();  // digits only, without a row of icons
        for (int i = 0; i < 4; i++) line(4, PLAIN + i * 200, 195, W);
        look(PLAIN);
        is(16, 0, PLAIN);
    }

    /** Floating: moved, with a list open over it. */
    @Test
    public void floating() {
        float h = 720;
        for (int[] at : new int[][] {{100, 900, 0}, {100, 1300, 1}, {200, 600, 1}, {200, 600, 0}}) {
            all.clear();
            float top = at[1];
            for (int i = 0; i < 2; i++) all.add(new GlassRows.Box(at[0] + 600 * i, top, 100, 120, false, false));
            if (at[2] == 0) {
                for (int y = 0; y < 4; y++) for (int i = 0; i < 9; i++) key(at[0] + 80 * i, top + 130 + y * 140, 80, 135);
            } else {
                for (int y = 0; y < 5; y++) candidates(4, top + y * 130, 720);
            }
            rows.look(all, at[0], top, at[0] + 720, top + h, DP);
            assertEquals(top + 130, rows.row, 1.5f);
            assertEquals(at[2] == 0 ? 0 : 16, rows.listed);
        }
    }

    /** Turned while candidates are shown: what was measured upright is forgotten. */
    @Test
    public void turned() {
        plain();
        all.clear();
        candidates(7, 520, 2000);
        for (int i = 0; i < 4; i++) line(10, 650 + i * 100, 96, 2400);
        rows.look(all, 0, 520, 2400, 1080, DP);
        is(40, 0, 650);
    }

    @Test
    public void otherDensitiesAndHeights() {
        for (float dp : new float[] {2, 2.625f, 3.5f, 4}) for (float tall : new float[] {34, 48, 70}) for (int emoji = 0; emoji < 2; emoji++) {
            GlassRows g = new GlassRows();
            List<GlassRows.Box> in = new ArrayList<>();
            float w = 400 * dp, bottom = 800 * dp, first = bottom - 4 * tall * dp - 20 * dp, icons = first - 50 * dp;
            for (int i = 0; i < 2; i++) in.add(new GlassRows.Box(i * 350 * dp, icons, 45 * dp, 45 * dp, false, false));
            for (int y = 0; y < 4; y++) for (int i = 0; i < 10; i++) in.add(new GlassRows.Box(i * 40 * dp, first + y * tall * dp, 40 * dp, (tall - 3) * dp, false, true));
            g.look(in, 0, icons - emoji * 45 * dp, w, bottom, dp);
            assertEquals(first, g.row, 1);
            assertTrue(g.edge > icons && g.edge < first);
        }
    }

    /** The finger pulls a key of the first row a little: the row stays where it is. */
    @Test
    public void aPulledKey() {
        plain();
        all.remove(5);
        key(324, KEYS - 16, 108, 160);
        look(PLAIN);
        is(37, 0, KEYS);
    }
}
