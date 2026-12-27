package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Letters read on the glass whatever the picture, and the depths of a key of any shape are right. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GlassTest {
    private static final int W = 40, H = 30;

    private static int[] picture(java.util.function.IntBinaryOperator at) {
        int[] px = new int[W * H];
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) px[y * W + x] = at.applyAsInt(x, y);
        return px;
    }

    @Test
    public void lettersReadOnAnyPicture() {
        int[][] pictures = {
            picture((x, y) -> 0xFF000000), picture((x, y) -> 0xFFFFFFFF), picture((x, y) -> 0xFF808080),
            picture((x, y) -> x < W / 2 ? 0xFF000000 : 0xFFFFFFFF), picture((x, y) -> 0xFFFF0000),
            picture((x, y) -> (x + y) % 6 < 3 ? 0xFFFFE000 : 0xFF0030FF),
        };
        for (int[] px : pictures) for (int ink : Glass.LETTER_INKS) {
            boolean light = Glass.light(ink);
            float a = Glass.milkFor(px, W, H, 4, 4, W - 5, H - 5, ink, .06f);
            for (int p : px) {
                double c = Glass.contrast(ink, SegmentStrip.mixColor(p, Glass.milk(light), a));
                assertTrue(Integer.toHexString(ink) + " on " + Integer.toHexString(p) + " a=" + a + ": " + c, c >= 4.5);
            }
        }
    }

    @Test
    public void iconsReadOnTheBlurredGround() {
        int[][] pictures = {
            picture((x, y) -> 0xFFFFFFFF), picture((x, y) -> 0xFF000000), picture((x, y) -> 0xFF808080),
            picture((x, y) -> x < W / 2 ? 0xFFF6F1E8 : 0xFF1C1410), picture((x, y) -> 0xFFFF0000),
        };
        for (int[] px : pictures) for (int ink : Glass.LETTER_INKS) {
            int[] t = Glass.tint(px, W, H, ink);
            for (int i = 0; i < px.length; i++) {
                int seen = SegmentStrip.mixColor(px[i], t[i] | 0xFF000000, (t[i] >>> 24) / 255f);
                double c = Glass.contrast(ink, seen);
                assertTrue(Integer.toHexString(ink) + " on " + Integer.toHexString(px[i]) + ": " + c, c >= 4.5);
            }
        }
        // Nothing is added where the letters read already.
        assertEquals(0, Glass.tint(pictures[0], W, H, 0xFF14130F)[0] >>> 24);
        assertEquals(0, Glass.tint(pictures[1], W, H, 0xFFFFFFFF)[0] >>> 24);
    }

    @Test
    public void noMoreMilkThanNeeded() {
        assertEquals(.06f, Glass.milkFor(picture((x, y) -> 0xFFFFFFFF), W, H, 4, 4, 30, 20, 0xFF14130F, .06f), 0);
        assertEquals(.06f, Glass.milkFor(picture((x, y) -> 0xFF000000), W, H, 4, 4, 30, 20, 0xFFFFFFFF, .06f), 0);
    }

    @Test
    public void lettersReadOnTheAccent() {
        for (int ink : Glass.LETTER_INKS) for (int a : accents()) {
            int fit = Glass.fitted(a, ink);
            double c = Glass.contrast(ink, fit);
            assertTrue(Integer.toHexString(ink) + " on " + Integer.toHexString(fit) + ": " + c, c >= 5);
        }
        assertEquals("as chosen where that reads", 0xFFFF7A1F, Glass.fitted(0xFFFF7A1F, 0xFF14130F));
    }

    /** Those to choose from, and any hue a picture may propose. */
    private static int[] accents() {
        int[] all = java.util.Arrays.copyOf(Glass.ACCENT_COLOURS, Glass.ACCENT_COLOURS.length + 36);
        for (int i = 0; i < 36; i++) all[Glass.ACCENT_COLOURS.length + i] = SegmentStrip.fromHsl(i * 10, .8f, .55f);
        return all;
    }

    private static float hue(int c) {
        float[] hsl = new float[3];
        SegmentStrip.toHsl(c, hsl);
        return hsl[0];
    }

    @Test
    public void aPictureProposesColoursOfItsOwn() {
        // Blue with a little red: both, and a third unlike them.
        int[] p = Glass.propose(picture((x, y) -> x < 3 ? 0xFFE04030 : y % 4 == 0 ? 0xFFFFFFFF : 0xFF3060C0));
        assertEquals(3, p.length);
        assertTrue("blue first: " + hue(p[0]), hue(p[0]) > 205 && hue(p[0]) < 235);
        assertTrue("then red: " + hue(p[1]), hue(p[1]) < 20 || hue(p[1]) > 350);
        assertTrue(p[2] != p[0] && p[2] != p[1]);
        // Without colours, those there always are.
        assertEquals(Glass.ACCENT_COLOURS[0], Glass.propose(picture((x, y) -> x % 2 == 0 ? 0xFF202020 : 0xFFD0D0D0))[0]);
        // Yellow means unsure: it becomes orange.
        float yellow = hue(Glass.propose(picture((x, y) -> 0xFFF0C020))[0]);
        assertTrue("" + yellow, yellow > 20 && yellow < 34);
    }

    @Test
    public void themesAreToldByTheirNames() {
        for (int i = 0; i < Glass.LETTERS.length; i++) for (int a = 0; a < Glass.ACCENTS.length; a++) {
            assertEquals(i, Glass.lettersOf(Glass.theme(i, a)));
            assertEquals(a, Glass.nearestAccent(Glass.ACCENT_COLOURS[a]));
        }
        assertEquals(-1, Glass.lettersOf("assets:theme_package_metadata_color_blue.binarypb"));
        assertEquals(-1, Glass.lettersOf(null));
    }

    @Test
    public void theAccentOnGlassKeepsItsHueAndReads() {
        for (int ink : Glass.LETTER_INKS) for (int a : accents()) for (int g = 0; g < 256; g += 5) {
            int behind = 0xFF000000 | g * 0x010101;
            if (Glass.contrast(ink, behind) < 4.8) continue;  // glass there has milk in it
            int c = Glass.accentInk(behind, ink, a);
            assertTrue(Integer.toHexString(c) + " on " + Integer.toHexString(behind), Glass.contrast(c, behind) >= 3.4);
            float turned = Math.abs(hue(c) - hue(a)) % 360;
            assertTrue("same hue " + turned, Math.min(turned, 360 - turned) < 6);
        }
        assertEquals("the accent itself where that reads", 0xFFFF7A1F, Glass.accentInk(0xFF000000, 0xFFFFFFFF, 0xFFFF7A1F));
    }

    @Test
    public void thePictureGoesOnMirrored() {
        int[] want = {2, 1, 0, 0, 1, 2, 3, 3, 2, 1, 0, 0};
        for (int i = 0; i < want.length; i++) assertEquals("at " + (i - 3), want[i], Glass.mirror(i - 3, 4));
    }

    @Test
    public void theLensComesToRestOnItsPlace() {
        for (float move : new float[] {0, 1, 2}) {
            GlassLens l = new GlassLens(3);
            l.put(100, 50, 130, 0);
            long t = 0;
            while (l.step(t += 16, 700, 50, 160, true, move) && t < 5000) {
                l.form(144, 30, 30, 66, 1.16f, move);
                assertTrue("on its way " + l.x, l.x > 90 && l.x < 800);
            }
            assertTrue("at rest after " + t, t < 1500);
            l.form(144, 30, 30, 66, 1.16f, move);
            assertEquals(700, l.g.box.centerX(), .01f);
            assertEquals(160 + 30 * move, l.g.box.width(), .01f);
            assertEquals(1 + .16f * move, l.zoom, .001f);
        }
        assertEquals("held at the middle", 100, GlassLens.drawn(104, 100, 60, 1), .2f);
        assertEquals("no motion wanted", 100, GlassLens.drawn(150, 100, 60, 0), 0);
    }

    @Test
    public void everyPictureKeepsItsOwnLook() throws Exception {
        android.content.Context c = org.robolectric.RuntimeEnvironment.getApplication();
        android.content.SharedPreferences p = Settings.prefs(c);
        p.edit().putString(Glass.PICTURE, "citrus").putInt(Glass.MIST.key, 5).putInt(Glass.ZOOM.key, 150)
            .putString(Glass.INK, "own").putString(Glass.LETTER, "navy").putInt(Glass.TONE.key, -40).commit();

        Glass.change(c, "waves");  // seen for the first time: the look goes on, the place does not
        assertEquals(5, Glass.value(c, Glass.MIST));
        assertEquals(100, Glass.value(c, Glass.ZOOM));
        p.edit().putInt(Glass.MIST.key, 20).putInt(Glass.LOW_FADE.key, 7).putString(Glass.INK, "dark").commit();

        Glass.change(c, "citrus");
        assertEquals(5, Glass.value(c, Glass.MIST));
        assertEquals(150, Glass.value(c, Glass.ZOOM));
        assertEquals(-40, Glass.value(c, Glass.TONE));
        assertEquals("nothing of the other's", 34, Glass.value(c, Glass.LOW_FADE));
        assertEquals("own", p.getString(Glass.INK, ""));
        assertEquals("navy", p.getString(Glass.LETTER, ""));

        Glass.change(c, "waves");
        assertEquals(20, Glass.value(c, Glass.MIST));
        assertEquals(7, Glass.value(c, Glass.LOW_FADE));
        assertEquals("dark", p.getString(Glass.INK, ""));
    }

    @Test
    public void severalOwnPictures() throws Exception {
        android.content.Context c = org.robolectric.RuntimeEnvironment.getApplication();
        assertEquals(0, Glass.owns(c).size());
        assertTrue(Glass.ownFile(c, "own").createNewFile());  // from before there could be several
        assertEquals(java.util.Arrays.asList("own"), Glass.owns(c));
        assertTrue(Glass.ownFile(c, "own1").createNewFile());
        Glass.setOwns(c, java.util.Arrays.asList("own", "own1", "ownlost"));
        assertEquals("without a file: gone", java.util.Arrays.asList("own", "own1"), Glass.owns(c));
        assertEquals("自分の画像 2", GlassThemes.name(c, "own1"));
        Glass.forget(c, "own");
        assertEquals(java.util.Arrays.asList("own1"), Glass.owns(c));
        assertEquals(false, Glass.ownFile(c, "own").exists());
        Glass.forget(c, "own1");
        assertEquals(0, Glass.owns(c).size());
    }

    @Test
    public void theGlassGoesByTheLettersShown() {
        Glass.forget();
        Glass.seen(0xFFFFFFFF);
        assertEquals(0xFFFFFFFF, Glass.ink());
        assertTrue(Glass.lightInk());
        Glass.seen(0xFF13141A);  // near black
        assertEquals(0xFF14130F, Glass.ink());
        Glass.seen(0xFF00FF00);  // none of ours: some other label
        assertEquals(0xFF14130F, Glass.ink());
        Glass.seen(0xFF12264F);
        assertEquals(0xFF12264F, Glass.ink());
        assertEquals(false, Glass.lightInk());
    }

    @Test
    public void depthsOfAKey() {
        // 100 x 60 units at (20, 12), 2 px a unit, 1 px a dp: a grid step is 2 units.
        float[] k = {20, 12, 120, 12, 120, 72, 20, 72};
        int gw = 80, gh = 50;
        int[] px = GlassField.pixels(new float[][] {k}, 2, gw, gh, 1);
        assertEquals("the middle is deeper than the range", 255, px[21 * gw + 35] >> 16 & 255);
        int left = px[21 * gw + 12];  // 4 units = 8 px inside the left border
        assertEquals(8 / GlassField.RANGE * 255, left >> 16 & 255, 2);
        assertTrue("the way out is left", (left >> 8 & 255) < 20);
        assertEquals(128, left & 255, 3);
        assertEquals("nothing outside", 0, px[2 * gw + 2] >> 16 & 255);
    }

    @Test
    public void onlyPanelsOfPopupsAreGlass() {
        assertTrue(GlassPane.panel(".popup"));
        assertTrue(GlassPane.panel(".popup.for-emoji-kitchen-popup-v2"));
        for (String t : new String[] {".popup.modal-backdrop.keyboard-outline", ".popup-highlight",
                ".popup-item.for-keytop-popup", ".label.for-popup-item", ".keytop.with-popup", ""}) {
            assertEquals(t, false, GlassPane.panel(t));
        }
        assertEquals(false, GlassPane.panel(null));
    }

    @Test
    public void aPopupsOwnPanelIsKeptUnderneath() {
        android.content.Context c = org.robolectric.RuntimeEnvironment.getApplication();
        android.widget.FrameLayout root = new android.widget.FrameLayout(c);
        SilkPopupView popup = new SilkPopupView(c);
        android.widget.FrameLayout panel = new android.widget.FrameLayout(c);
        android.graphics.drawable.GradientDrawable own = new android.graphics.drawable.GradientDrawable();
        own.setCornerRadius(12);
        panel.setTag(".popup");
        panel.setBackground(own);
        panel.setPadding(3, 4, 5, 6);
        android.view.View mark = new android.view.View(c);
        mark.setTag(".popup-highlight");
        android.graphics.drawable.Drawable colour = new android.graphics.drawable.ColorDrawable(0xFF00FF00);
        mark.setBackground(colour);
        panel.addView(mark);
        popup.addView(panel);
        root.addView(popup);

        GlassPane.look(root, null, 0);
        android.graphics.drawable.Drawable first = panel.getBackground();
        GlassPane.look(root, null, 0);

        assertTrue(first instanceof GlassPane);
        assertTrue("once only", first == panel.getBackground());
        assertTrue("the picked one keeps its colour", colour == mark.getBackground());
        assertEquals(3, panel.getPaddingLeft());
        assertEquals(6, panel.getPaddingBottom());
    }

    /** Named as Gboard's. */
    private static final class SilkPopupView extends android.widget.FrameLayout {
        SilkPopupView(android.content.Context c) {
            super(c);
        }
    }
}
