/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28
 */

package app.morphe.extension.music.patches.player;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class MusicPlayerLightThemeScrimTest {
    private static final int PAGE_WIDTH = 1080;

    @Test
    public void titleBelowTheInsetArtworkKeepsTheLightChrome() {
        int[] artwork = { 40, 200, 1040, 1200 };
        int[] title = { 40, 1290, 900, 1420 };

        assertFalse(MusicPlayerLightTheme.isTitleOverCover(title, artwork, PAGE_WIDTH));
    }

    @Test
    public void titleOnTheRaisedSheetsFullBleedArtworkTurnsTheChromeWhite() {
        int[] artwork = { 0, 0, 1080, 1080 };
        int[] title = { 40, 900, 900, 1020 };

        assertTrue(MusicPlayerLightTheme.isTitleOverCover(title, artwork, PAGE_WIDTH));
    }

    @Test
    public void insetArtworkNeverCountsEvenWhileTheTitleCrossesIt() {
        // The player expanding from the miniplayer passes the title through the growing, still inset, artwork.
        int[] growing = { 40, 1144, 582, 1686 };
        int[] inset = { 40, 200, 1040, 1200 };
        int[] title = { 40, 1290, 900, 1420 };

        assertFalse(MusicPlayerLightTheme.isTitleOverCover(title, growing, PAGE_WIDTH));
        assertFalse(MusicPlayerLightTheme.isTitleOverCover(new int[] { 40, 940, 900, 1060 }, inset, PAGE_WIDTH));
    }

    @Test
    public void titleCenterDecidesOnceTheArtworkReachesTheEdges() {
        int[] artwork = { 5, 60, 1075, 1100 };

        assertFalse(MusicPlayerLightTheme.isTitleOverCover(new int[] { 40, 1100, 900, 1220 }, artwork, PAGE_WIDTH));
        assertFalse(MusicPlayerLightTheme.isTitleOverCover(new int[] { 40, 1040, 900, 1160 }, artwork, PAGE_WIDTH));
        assertTrue(MusicPlayerLightTheme.isTitleOverCover(new int[] { 40, 1000, 900, 1120 }, artwork, PAGE_WIDTH));
    }

    @Test
    public void miniplayerThumbnailAndLandscapeLayoutNeverCountAsRaisedSheet() {
        int[] thumbnail = { 40, 2015, 160, 2135 };
        int[] titleOnThumbnail = { 20, 2040, 700, 2100 };
        assertFalse(MusicPlayerLightTheme.isTitleOverCover(titleOnThumbnail, thumbnail, PAGE_WIDTH));

        int[] landscapeArtwork = { 0, 0, 1000, 1000 };
        int[] titleBeside = { 1100, 400, 1900, 520 };
        assertFalse(MusicPlayerLightTheme.isTitleOverCover(titleBeside, landscapeArtwork, 2400));
    }
}
