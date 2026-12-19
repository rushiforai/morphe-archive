package app.template.extension.truecaller.glass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Tab colours on Light or Dark glass (runtime findings 2026-12-18 on FotMob 245.18750). */
public class GlassInkTest {

    // FotMob light theme, as seen on the emulator: grey (159) other tabs, black selected tab.
    private static final int LIGHT_THEME_GREY = 0xFF9F9F9F;

    private static final int BLACK = 0xFF000000;

    private static final int WHITE = 0xFFFFFFFF;

    private static final int GREEN = 0xFF00985F;

    /** The default bar opacity (TINT_ALPHA 150). */
    private static final int ALPHA = GlassConfig.TINT_ALPHA;

    private static final int DARK_INDICATOR_INK = 0x17FFFFFF;

    @Test
    public void contrastFollowsWcag() {
        assertEquals(21.0, GlassInk.contrast(BLACK, WHITE), 0.01);
        assertEquals(1.0, GlassInk.contrast(GREEN, GREEN), 0.0001);
        assertEquals(GlassInk.contrast(BLACK, WHITE), GlassInk.contrast(WHITE, BLACK), 0.0001);
        assertEquals(0.0, GlassInk.luminance(BLACK), 0.0001);
        assertEquals(1.0, GlassInk.luminance(WHITE), 0.0001);
    }

    @Test
    public void translucentColoursAreJudgedOverTheGlass() {
        assertEquals(0xFF808080, GlassInk.over(0x80FFFFFF, BLACK));
        assertEquals(BLACK, GlassInk.over(0x00FFFFFF, BLACK));
        assertEquals(WHITE, GlassInk.over(WHITE, BLACK));
    }

    @Test
    public void glassBehindTheTabsIsTheGlassAtItsOpacityOverTheWindow() {
        // Dark glass at the default opacity over FotMob's white light-theme window: the measured (121,121,123).
        final int behind = GlassInk.glassOver(true, ALPHA, WHITE);
        assertEquals(121, (behind >> 16) & 0xFF);
        assertEquals(0xFF000000, behind & 0xFF000000);
        assertEquals(GlassInk.DARK_GLASS, GlassInk.glassOver(true, ALPHA, 0)); // window colour unknown
        assertEquals(GlassInk.DARK_GLASS, GlassInk.glassOver(true, 255, WHITE)); // Solid
    }

    @Test
    public void fallbacksAreReadableOnOpaqueGlass() {
        for (boolean dark : new boolean[] { true, false }) {
            final int glass = GlassInk.glassColor(dark);
            final int selected = GlassInk.tabInk(0, true, true, dark, glass);
            final int other = GlassInk.tabInk(0, false, true, dark, glass);
            assertEquals(dark ? GlassInk.SELECTED_ON_DARK : GlassInk.SELECTED_ON_LIGHT, selected);
            assertEquals(dark ? GlassInk.OTHER_ON_DARK : GlassInk.OTHER_ON_LIGHT, other);
            assertTrue(GlassInk.contrast(other, glass) >= GlassInk.LABEL_CONTRAST);
            assertTrue(GlassInk.contrast(selected, glass) > GlassInk.contrast(other, glass));
        }
    }

    @Test
    public void autoKeepsTheAppColoursAsTheyAre() {
        final int behind = GlassInk.glassOver(true, ALPHA, WHITE);
        assertEquals(BLACK, GlassInk.tabInk(BLACK, true, false, true, behind));
        assertEquals(LIGHT_THEME_GREY, GlassInk.tabInk(LIGHT_THEME_GREY, false, false, true, behind));
        assertEquals(0, GlassInk.tabInk(0, true, false, false, behind));
    }

    @Test
    public void darkTintInALightThemeIsReadableOnTheRealGlass() {
        // The emulator case: grey 159 on (121,121,123) was 1.64:1, white on 133 was 3.68:1.
        final int behind = GlassInk.glassOver(true, ALPHA, WHITE);
        final int selectedBehind = GlassInk.over(DARK_INDICATOR_INK, behind);
        final int other = GlassInk.tabInk(LIGHT_THEME_GREY, false, true, true, behind);
        final int selected = GlassInk.tabInk(BLACK, true, true, true, selectedBehind);
        assertTrue(GlassInk.contrast(other, behind) >= GlassInk.LABEL_CONTRAST);
        assertTrue(GlassInk.contrast(selected, selectedBehind) >= GlassInk.LABEL_CONTRAST);
        // White does not reach 4.5:1 on that mid-grey glass, so it is not used.
        assertTrue(GlassInk.contrast(WHITE, selectedBehind) < GlassInk.LABEL_CONTRAST);
        assertTrue(other != WHITE && selected != WHITE);
    }

    @Test
    public void darkGlassThatIsReallyDarkGetsLightFallbacks() {
        // Opaque dark glass (Solid with Dark tint): grey 159 is readable and kept, black is replaced by white.
        assertEquals(LIGHT_THEME_GREY, GlassInk.tabInk(LIGHT_THEME_GREY, false, true, true, GlassInk.DARK_GLASS));
        assertEquals(GlassInk.SELECTED_ON_DARK, GlassInk.tabInk(BLACK, true, true, true, GlassInk.DARK_GLASS));
        assertEquals(GlassInk.OTHER_ON_DARK, GlassInk.tabInk(0xFF757575, false, true, true, GlassInk.DARK_GLASS));
    }

    @Test
    public void lightGlassInADarkThemeReplacesUnreadableColours() {
        final int behind = GlassInk.glassOver(false, ALPHA, BLACK);
        final int selected = GlassInk.tabInk(WHITE, true, true, false, behind);
        final int other = GlassInk.tabInk(0x99FFFFFF, false, true, false, behind);
        assertTrue(GlassInk.contrast(selected, behind) >= GlassInk.LABEL_CONTRAST);
        assertTrue(GlassInk.contrast(GlassInk.over(other, behind), behind) >= GlassInk.LABEL_CONTRAST);
        assertEquals(GlassInk.SELECTED_ON_LIGHT, GlassInk.tabInk(WHITE, true, true, false, GlassInk.LIGHT_GLASS));
        assertEquals(GlassInk.OTHER_ON_LIGHT, GlassInk.tabInk(0x99FFFFFF, false, true, false, GlassInk.LIGHT_GLASS));
    }

    @Test
    public void readableAppColoursAreKept() {
        final int accent = 0xFF4CD787;
        assertEquals(WHITE, GlassInk.tabInk(WHITE, true, true, true, GlassInk.DARK_GLASS));
        assertEquals(BLACK, GlassInk.tabInk(BLACK, true, true, false, GlassInk.LIGHT_GLASS));
        assertEquals(accent, GlassInk.tabInk(accent, true, true, true, GlassInk.DARK_GLASS));
        assertEquals(GlassInk.SELECTED_ON_LIGHT, GlassInk.tabInk(accent, true, true, false, GlassInk.LIGHT_GLASS));
    }

    @Test
    public void selectionPillShowsOnChosenTintsAndIsUnchangedOnAuto() {
        assertEquals(DARK_INDICATOR_INK, GlassInk.selectionInk(DARK_INDICATOR_INK, false, true, 0xFF797979));
        // The emulator case: the shipped pill was 133 on 121 (1.18:1).
        final int behind = GlassInk.glassOver(true, ALPHA, WHITE);
        assertTrue(GlassInk.contrast(GlassInk.over(DARK_INDICATOR_INK, behind), behind) < GlassInk.SELECTION_CONTRAST);
        for (int[] glass : new int[][] { { 1, behind }, { 1, GlassInk.DARK_GLASS }, { 0, GlassInk.LIGHT_GLASS },
                { 0, GlassInk.glassOver(false, ALPHA, BLACK) } }) {
            final boolean dark = glass[0] == 1;
            final int shipped = dark ? DARK_INDICATOR_INK : 0x17000000;
            final int pill = GlassInk.over(GlassInk.selectionInk(shipped, true, dark, glass[1]), glass[1]);
            assertTrue(GlassInk.contrast(pill, glass[1]) >= GlassInk.SELECTION_CONTRAST);
            // The selected tab stays readable on the stronger pill.
            final int selected = GlassInk.tabInk(dark ? BLACK : WHITE, true, true, dark, pill);
            assertTrue(GlassInk.contrast(selected, pill) >= GlassInk.LABEL_CONTRAST);
        }
    }

    @Test
    public void searchIconNeedsThreeToOneAndIsNeverUnknown() {
        assertEquals(GlassInk.OTHER_ON_DARK, GlassInk.iconInk(0, false, true, GlassInk.DARK_GLASS));
        assertEquals(GlassInk.OTHER_ON_LIGHT, GlassInk.iconInk(0, false, false, GlassInk.LIGHT_GLASS));
        assertEquals(LIGHT_THEME_GREY, GlassInk.iconInk(LIGHT_THEME_GREY, false, false, GlassInk.LIGHT_GLASS));
        // 0xFF757575 on dark glass: about 3.7:1, too little for a label but enough for an icon.
        final int grey = 0xFF757575;
        assertTrue(GlassInk.contrast(grey, GlassInk.DARK_GLASS) < GlassInk.LABEL_CONTRAST);
        assertTrue(GlassInk.contrast(grey, GlassInk.DARK_GLASS) >= GlassInk.ICON_CONTRAST);
        assertEquals(grey, GlassInk.iconInk(grey, true, true, GlassInk.DARK_GLASS));
        assertEquals(GlassInk.OTHER_ON_DARK, GlassInk.tabInk(grey, false, true, true, GlassInk.DARK_GLASS));
    }
}
