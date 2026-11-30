package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LandscapeLayoutTest {

    private static final float EMU_DENSITY = 2.8125f;

    private static LandscapeLayout.Spec emulator(int insetL) {
        return LandscapeLayout.of(2340, 1080, EMU_DENSITY, insetL, 0, 0, 0,
                152, 60, 67, 158, 60);
    }

    private static LandscapeLayout.Spec tablet(int creditsH, int lyricH, int scrubberH,
                                               int transportH, int volumeH) {
        return LandscapeLayout.of(2560, 1600, 2.0f, 0, 0, 0, 0,
                creditsH, lyricH, scrubberH, transportH, volumeH);
    }

    /** The emulator on its side with YT's own heights, under its top bar and over the sheet's handle. */
    private static LandscapeLayout.Spec shortPhone(int insetB) {
        return LandscapeLayout.of(2340, 1080, EMU_DENSITY, 0, 135, 0, insetB,
                152, 90, 337, 0, 90);
    }

    @Test
    public void availableOnlyForWideEnoughLandscape() {
        // 832 x 384 dp
        assertTrue(LandscapeLayout.available(2340, 1080, EMU_DENSITY));
        assertFalse(LandscapeLayout.available(1080, 2340, EMU_DENSITY));
        assertFalse(LandscapeLayout.available(1080, 1080, EMU_DENSITY));
        // Wider than tall but only 400 dp wide.
        assertFalse(LandscapeLayout.available(1125, 600, EMU_DENSITY));
        // Exactly 560 dp counts.
        assertTrue(LandscapeLayout.available(1120, 600, 2.0f));
        assertFalse(LandscapeLayout.available(1118, 600, 2.0f));
    }

    @Test
    public void emulatorIsCompactAndFits() {
        LandscapeLayout.Spec s = emulator(0);
        assertTrue(s.compact);
        assertEquals(Math.round(20 * EMU_DENSITY), s.gutter);
        assertEquals(Math.round(10 * EMU_DENSITY), s.artCorner);

        // Two equal columns covering the window (832 dp is under 1100 dp).
        assertEquals(0, s.leftL);
        assertEquals(s.leftR, s.rightL);
        assertEquals(2340, s.rightR);
        assertEquals(s.leftR - s.leftL, s.rightR - s.rightL);

        // The art: a square inside the left column's content and the row's height.
        int rowT = Math.round(24 * EMU_DENSITY);
        int rowB = 1080 - Math.round(8 * EMU_DENSITY);
        assertTrue(s.artSize > 0);
        assertTrue(s.artL >= s.leftL + s.gutter);
        assertTrue(s.artL + s.artSize <= s.leftR - s.gutter);
        assertTrue(s.artT >= rowT);
        assertTrue(s.artT + s.artSize <= rowB);
        // Height runs out first here, and no actions row takes any of it: the art fills the row.
        assertEquals(rowB - rowT, s.artSize);
        assertEquals(rowT, s.artT);
        // Centred horizontally in the column content.
        int leftGap = s.artL - (s.leftL + s.gutter);
        int rightGap = (s.leftR - s.gutter) - (s.artL + s.artSize);
        assertTrue(Math.abs(leftGap - rightGap) <= 1);

        // Main pane narrower than 560 dp here, so it fills the column content.
        assertEquals(s.rightL + s.gutter, s.mainL);
        assertEquals(s.rightR - s.gutter, s.mainR);

        // The stack in order with the compact gaps (2 / 0 / 0 dp), nothing given up.
        int g = Math.round(2 * EMU_DENSITY);
        assertEquals(s.creditsY + 152 + g, s.lyricY);
        assertEquals(s.lyricY + 60, s.scrubberY);
        assertEquals(s.scrubberY + 67, s.transportY);
        assertEquals(s.transportY + 158, s.volumeY);
        assertEquals(s.volumeY + 60, s.paneBottom);
        assertEquals(60, s.lyricH);
        assertEquals(60, s.volumeH);
        assertTrue(s.creditsY >= rowT);
        assertTrue(s.paneBottom <= rowB);

        // Centred vertically in the row.
        int above = s.creditsY - rowT;
        int below = rowB - s.paneBottom;
        assertTrue(Math.abs(above - below) <= 1);
    }

    @Test
    public void tabletIsHeldTo1100dpAndCentred() {
        LandscapeLayout.Spec s = tablet(150, 60, 60, 160, 60);
        assertFalse(s.compact);
        assertEquals(60, s.gutter);
        // 1100 dp = 2200 px, centred in 2560 px.
        assertEquals(2200, s.rightR - s.leftL);
        assertEquals(s.leftL, 2560 - s.rightR);
        assertEquals(180, s.leftL);
        assertEquals(1280, s.leftR);
        assertEquals(s.leftR - s.leftL, s.rightR - s.rightL);

        // Right column content is 980 px, under 560 dp = 1120 px.
        assertEquals(1340, s.mainL);
        assertEquals(2320, s.mainR);

        // The non-compact gaps: 10, 8 and 12 dp.
        assertEquals(s.creditsY + 150 + 20, s.lyricY);
        assertEquals(s.lyricY + 60, s.scrubberY);
        assertEquals(s.scrubberY + 60 + 16, s.transportY);
        assertEquals(s.transportY + 160 + 24, s.volumeY);
        assertEquals(s.volumeY + 60, s.paneBottom);

        // Width runs out first: the art is the column's content wide, centred in the row's height.
        int rowT = 48, rowB = 1600 - 40;
        assertEquals(980, s.artSize);
        assertTrue(Math.abs((s.artT - rowT) - (rowB - s.artT - s.artSize)) <= 1);
    }

    @Test
    public void mainPaneNeverWiderThanItsColumnContent() {
        // The row is capped at 1100 dp, so a column's content is at most 490 dp
        // and PLAYER_MAX_WIDTH (560 dp) never bites in landscape: the pane fills
        // the content on a very wide window too.
        LandscapeLayout.Spec s = LandscapeLayout.of(4000, 1400, 1.0f, 0, 0, 0, 0,
                100, 40, 40, 100, 40);
        assertEquals(1100, s.rightR - s.leftL);
        assertEquals(1450, s.leftL);
        assertEquals(s.rightL + 30, s.mainL);
        assertEquals(s.rightR - 30, s.mainR);
        assertTrue(s.mainR - s.mainL <= 560);
    }

    @Test
    public void aShortPhoneDropsTheVolumeRowFirst() {
        // 675 px of stack in a 618 px row (203..821): 57 px over, and the 90 px volume row shrunk
        // by that would be under its 20 dp icons (56 px), so it goes; the rest fits and is centred
        LandscapeLayout.Spec s = shortPhone(236);
        int rowT = 135 + 68, rowB = 1080 - 236 - 23;
        assertEquals(0, s.volumeH);
        assertEquals(90, s.lyricH);
        assertEquals(152 + 6 + 90 + 337, s.paneBottom - s.creditsY);
        assertTrue(s.creditsY >= rowT);
        assertTrue(s.paneBottom <= rowB);
        assertEquals(rowT + 17, s.creditsY);
    }

    @Test
    public void aLittleOverShrinksTheVolumeRow() {
        // 654 px of row: 21 px over, so the volume row is 69 px and the stack fills the row exactly
        LandscapeLayout.Spec s = shortPhone(200);
        int rowT = 135 + 68, rowB = 1080 - 200 - 23;
        assertEquals(69, s.volumeH);
        assertEquals(90, s.lyricH);
        assertEquals(rowT, s.creditsY);
        assertEquals(rowB, s.paneBottom);
        assertEquals(s.paneBottom - 69, s.volumeY);
    }

    @Test
    public void stillOverDropsTheLyricLineToo() {
        // 524 px of row: without the volume row 585 px is still over, so the lyric line goes and the
        // credits gap moves in front of the seek bar
        LandscapeLayout.Spec s = shortPhone(330);
        int rowT = 135 + 68, rowB = 1080 - 330 - 23;
        assertEquals(0, s.volumeH);
        assertEquals(0, s.lyricH);
        assertEquals(s.creditsY + 152 + 6, s.scrubberY);
        assertTrue(s.creditsY >= rowT);
        assertTrue(s.paneBottom <= rowB);
    }

    @Test
    public void yTsOwnViewsTallerThanTheRowStartAtItsTop() {
        // nothing of ours left to give up: the stack starts under the top bar, not above it
        LandscapeLayout.Spec s = LandscapeLayout.of(2340, 1080, EMU_DENSITY, 0, 135, 0, 330,
                400, 90, 400, 0, 90);
        assertEquals(135 + 68, s.creditsY);
        assertEquals(0, s.volumeH);
        assertEquals(0, s.lyricH);
    }

    @Test
    public void theEmulatorKeepsItsVolumeRowDownToTheHandle() {
        // the emulator on its side as logged: sheet top at 844, the handle's bar 22 px under it.
        // 675 px of stack runs 57 px past the row's bottom (821) but only 12 px past the handle's
        // bar (866): the volume row stays, 12 px shorter, and the stack ends at the bar
        LandscapeLayout.Spec s = LandscapeLayout.of(2340, 1080, EMU_DENSITY, 0, 135, 0, 1080 - 844,
                152, 90, 337, 0, 90, 866);
        assertEquals(78, s.volumeH);
        assertEquals(90, s.lyricH);
        assertEquals(135 + 68, s.creditsY);
        assertEquals(866, s.paneBottom);
        // room to spare under the bar: nothing given up at all
        LandscapeLayout.Spec roomy = LandscapeLayout.of(2340, 1080, EMU_DENSITY, 0, 135, 0, 1080 - 844,
                152, 90, 337, 0, 90, 900);
        assertEquals(90, roomy.volumeH);
        assertEquals(878, roomy.paneBottom);
    }

    @Test
    public void lyricLineStartsWithTheTitleAndEndsWithTheSeekBar() {
        // the pane 1226-2284; YT's title starts 56 px in, its seek bar ends 40 px before the pane's end
        int[] span = LandscapeLayout.lyricSpan(1226, 2284, 1282, 2244);
        assertEquals(1282, span[0]);
        assertEquals(2244 - 1282, span[1]);
        // edges outside the pane are held to it
        int[] wide = LandscapeLayout.lyricSpan(1226, 2284, 1100, 2400);
        assertEquals(1226, wide[0]);
        assertEquals(2284 - 1226, wide[1]);
        // not known: the pane's own
        int[] none = LandscapeLayout.lyricSpan(1226, 2284, 0, 0);
        assertEquals(1226, none[0]);
        assertEquals(2284 - 1226, none[1]);
    }

    @Test
    public void hiddenElementTakesNoGap() {
        LandscapeLayout.Spec s = tablet(150, 0, 60, 160, 60);
        // No lyric: the credits gap moves in front of the scrubber, once.
        assertEquals(s.creditsY + 150 + 20, s.scrubberY);
        assertEquals(s.creditsY + 150, s.lyricY);
        assertEquals(0, s.lyricH);

        // No credits: nothing above, so no gap before the lyric.
        LandscapeLayout.Spec n = tablet(0, 60, 60, 160, 60);
        assertEquals(n.creditsY, n.lyricY);
        // No volume: the pane ends at the transport.
        LandscapeLayout.Spec v = tablet(150, 60, 60, 160, 0);
        assertEquals(v.transportY + 160, v.paneBottom);
    }

    @Test
    public void insetsPushContentIn() {
        LandscapeLayout.Spec plain = emulator(0);
        LandscapeLayout.Spec cut = emulator(100);
        assertEquals(100, cut.leftL);
        assertEquals(2340, cut.rightR);
        assertEquals(cut.leftR - cut.leftL, cut.rightR - cut.rightL);
        assertTrue(cut.artL >= 100 + cut.gutter);
        assertTrue(cut.mainL > plain.mainL);

        // Top and bottom insets move the rows down and up.
        LandscapeLayout.Spec tb = LandscapeLayout.of(2340, 1080, EMU_DENSITY, 0, 50, 0, 40,
                152, 60, 67, 158, 60);
        // The art is height-bound here, so it starts right under the handle strip.
        assertEquals(50 + Math.round(24 * EMU_DENSITY), tb.artT);
        assertTrue(tb.paneBottom <= 1080 - 40);
        assertTrue(tb.creditsY >= 50);
    }
}
