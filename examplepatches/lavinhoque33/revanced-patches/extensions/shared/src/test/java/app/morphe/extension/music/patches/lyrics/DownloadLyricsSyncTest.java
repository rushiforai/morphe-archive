/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6700
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.lyrics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;
import java.util.Map;

public class DownloadLyricsSyncTest {

    @BeforeClass
    public static void setUpClass() {
        LyricsTestEnv.bootstrap();
    }

    @Before
    public void emptyStore() {
        DownloadedLyricsStore.clear();
    }

    private static Lyrics lyrics(Map<String, List<LyricsLine>> translations, String... texts) {
        LyricsLine[] lines = new LyricsLine[texts.length];
        for (int i = 0; i < texts.length; i++) {
            lines[i] = new LyricsLine((i + 1) * 1000L, texts[i]);
        }
        return new Lyrics(List.of(lines), "LRCLIB", true, null, translations, null, null, null, null, "lrc",
                null, null, null);
    }

    @Test
    public void theTrackOfACopyKeepsItsTitleAndArtistApart() {
        TrackInfo info = DownloadLyricsSync.buildTrackInfo("君の代わり - Kimino Kawari", "back number", 295);

        assertEquals("君の代わり - Kimino Kawari", info.title());
        assertEquals("back number", info.artist());
        assertEquals(295, info.durationSeconds());
    }

    @Test
    public void aRemovedCopyLosesItsLyricsEvenWhileSavingIsOff() throws Exception {
        assertFalse(DownloadLyricsSync.isEnabled());
        DownloadedLyricsStore.save("goneVid0001", lyrics(null, "Gone"));
        DownloadedLyricsStore.save("keptVid0001", lyrics(null, "Kept"));

        DownloadLyricsSync.onCopyRemoved("goneVid0001");

        long deadline = System.currentTimeMillis() + 5_000L;
        while (DownloadedLyricsStore.contains("goneVid0001") && System.currentTimeMillis() < deadline) {
            Thread.sleep(10L);
        }
        assertFalse(DownloadedLyricsStore.contains("goneVid0001"));
        assertTrue(DownloadedLyricsStore.contains("keptVid0001"));
    }

    @Test
    public void onlyACompleteTranslationIntoTheLanguageCountsAsOne() {
        List<LyricsLine> complete = List.of(new LyricsLine(LyricsLine.NO_TIME, "Halo"),
                new LyricsLine(LyricsLine.NO_TIME, "Dunia"));
        List<LyricsLine> partial = List.of(new LyricsLine(LyricsLine.NO_TIME, "Halo"));

        assertTrue(DownloadLyricsSync.hasTranslation(lyrics(Map.of("id", complete), "Hello", "World"), "id", 2));
        assertFalse(DownloadLyricsSync.hasTranslation(lyrics(Map.of("id", partial), "Hello", "World"), "id", 2));
        assertFalse(DownloadLyricsSync.hasTranslation(lyrics(Map.of("fr", complete), "Hello", "World"), "id", 2));
        assertFalse(DownloadLyricsSync.hasTranslation(lyrics(Map.of("bg:id", complete), "Hello", "World"), "id", 2));
        assertFalse(DownloadLyricsSync.hasTranslation(lyrics(null, "Hello", "World"), "id", 2));
    }
}
