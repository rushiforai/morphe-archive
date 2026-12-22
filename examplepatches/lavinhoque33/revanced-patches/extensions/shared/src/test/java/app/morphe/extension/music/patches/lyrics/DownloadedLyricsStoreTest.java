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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DownloadedLyricsStoreTest {

    @BeforeClass
    public static void setUpClass() {
        LyricsTestEnv.bootstrap();
    }

    @Before
    public void emptyStores() {
        DownloadedLyricsStore.clear();
        LyricsCache.clear();
    }

    private static Lyrics lyrics(String provider, String... texts) {
        LyricsLine[] lines = new LyricsLine[texts.length];
        for (int i = 0; i < texts.length; i++) {
            lines[i] = new LyricsLine((i + 1) * 1000L, texts[i]);
        }
        return new Lyrics(List.of(lines), provider, true, null, null, null, null, null, null, "lrc", null,
                null, null);
    }

    @Test
    public void savedLyricsComeBackWithTheirRomanizationAndTranslations() {
        List<LyricsLine> lines = List.of(new LyricsLine(1000L, "こんにちは"), new LyricsLine(2000L, "世界"));
        List<LyricsLine> romaji = List.of(new LyricsLine(LyricsLine.NO_TIME, "konnichiwa"),
                new LyricsLine(LyricsLine.NO_TIME, "sekai"));
        Map<String, List<LyricsLine>> translations = Map.of("en", List.of(
                new LyricsLine(LyricsLine.NO_TIME, "hello"), new LyricsLine(LyricsLine.NO_TIME, "world")));

        DownloadedLyricsStore.save("abc12345678", new Lyrics(lines, "LRCLIB", true, romaji, translations,
                null, null, null, "raw-body", "lrc", null, null, null));

        Lyrics loaded = DownloadedLyricsStore.load("abc12345678");
        assertNotNull(loaded);
        assertEquals("LRCLIB", loaded.providerName());
        assertEquals("世界", loaded.lines().get(1).text());
        assertEquals(2000L, loaded.lines().get(1).startTimeMs());
        assertEquals("konnichiwa", loaded.romanization().get(0).text());
        assertEquals("world", loaded.translations().get("en").get(1).text());
        assertEquals(1, DownloadedLyricsStore.stats().songs());
        assertTrue(DownloadedLyricsStore.stats().bytes() > 0);
    }

    @Test
    public void deletingACopyRemovesItsLyricsAndEverythingSavedBesideThem() {
        DownloadedLyricsStore.save("extraVid001", lyrics("LRCLIB", "Hello world", "Second line"));
        DownloadedLyricsStore.saveTranslation("extraVid001", "id", List.of("Halo dunia", "Baris kedua"));
        DownloadedLyricsStore.saveSections("extraVid001", List.of("Verse 1", "Verse 1"));
        DownloadedLyricsStore.save("otherVid001", lyrics("LRCLIB", "Stays"));

        assertTrue(DownloadedLyricsStore.delete("extraVid001"));

        assertFalse(DownloadedLyricsStore.contains("extraVid001"));
        assertNull(DownloadedLyricsStore.loadSections("extraVid001", 2));
        assertTrue(DownloadedLyricsStore.contains("otherVid001"));
        File directory = LyricsDirectories.directory(LyricsDirectories.DOWNLOADED);
        assertEquals(1, directory.listFiles().length);
    }

    @Test
    public void clearingStoredLyricsLeavesDownloadedLyricsAndTheOtherWayRound() {
        DownloadedLyricsStore.save("dlTrack0001", lyrics("LRCLIB", "Offline line"));
        DownloadedLyricsStore.saveTranslation("dlTrack0001", "id", List.of("Baris luring"));
        TrackInfo streamed = new TrackInfo("Streamed", "Artist", "", 180);
        LyricsCache.put(streamed, "LRCLIB", lyrics("LRCLIB", "Streamed line"), "stTrack0001");

        LyricsCache.clear();

        Lyrics loaded = DownloadedLyricsStore.load("dlTrack0001");
        assertNotNull(loaded);
        assertEquals("Baris luring", loaded.translations().get("id").get(0).text());
        assertNull(LyricsCache.get(streamed, "LRCLIB", "stTrack0001"));

        LyricsCache.put(streamed, "LRCLIB", lyrics("LRCLIB", "Streamed line"), "stTrack0001");
        assertTrue(DownloadedLyricsStore.clear() > 0);

        assertFalse(DownloadedLyricsStore.contains("dlTrack0001"));
        assertNotNull(LyricsCache.get(streamed, "LRCLIB", "stTrack0001"));
    }

    @Test
    public void aCachedLyricBringsItsRomanizationAndTranslationWhenItBecomesADownloadedOne() {
        TrackInfo track = new TrackInfo("Song", "Artist", "", 180);
        List<LyricsLine> lines = List.of(new LyricsLine(1000L, "line one"));
        LyricsCache.put(track, "LRCLIB", new Lyrics(lines, "LRCLIB", true,
                List.of(new LyricsLine(LyricsLine.NO_TIME, "rom one")),
                Map.of("id", List.of(new LyricsLine(LyricsLine.NO_TIME, "baris satu"))),
                null, null, null, null, "lrc", null, null, null), "vidProm0001");

        LyricsCache.CachedEntry entry = LyricsCache.findBestCached(track, "vidProm0001", List.of("Other", "LRCLIB"),
                false);
        assertNotNull(entry);
        assertEquals("LRCLIB", entry.providerName());

        DownloadedLyricsStore.save("vidProm0001", lyrics("LRCLIB", "line one"));
        DownloadedLyricsStore.promoteSidecars("vidProm0001", LyricsCache.sidecarsOf(entry.cacheKey()));
        LyricsCache.clear();

        Lyrics loaded = DownloadedLyricsStore.load("vidProm0001");
        assertNotNull(loaded);
        assertEquals("rom one", loaded.romanization().get(0).text());
        assertEquals("baris satu", loaded.translations().get("id").get(0).text());
    }

    @Test
    public void sectionsAreReadOnlyForTheLineCountTheyWereSavedFor() {
        DownloadedLyricsStore.save("secVid00001", lyrics("LRCLIB", "One", "Two"));
        DownloadedLyricsStore.saveSections("secVid00001", List.of("Verse 1", "Chorus"));

        assertEquals(List.of("Verse 1", "Chorus"), DownloadedLyricsStore.loadSections("secVid00001", 2));
        assertNull(DownloadedLyricsStore.loadSections("secVid00001", 3));
    }

    @Test
    public void replacedLyricsDropWhatWasSavedForTheEarlierLines() {
        Lyrics original = lyrics("LRCLIB", "Old one", "Old two");
        DownloadedLyricsStore.save("wbVid00001", original);
        DownloadedLyricsStore.saveTranslation("wbVid00001", "id", List.of("Lama 1", "Lama 2"));
        DownloadedLyricsStore.saveSections("wbVid00001", List.of("Verse 1", "Verse 1"));

        assertTrue(DownloadedLyricsStore.matchesLines("wbVid00001", List.of("Old one", "Old two")));
        assertFalse(DownloadedLyricsStore.matchesLines("wbVid00001", List.of("Old one", "Changed")));
        assertFalse(DownloadedLyricsStore.matchesLines("wbVid00001", List.of("Old one")));
        assertFalse(DownloadedLyricsStore.matchesLines("missingVid", List.of("Old one", "Old two")));

        Lyrics replacement = lyrics("Musixmatch", "New one", "New two");
        DownloadedLyricsStore.replace("wbVid00001", replacement);

        Lyrics loaded = DownloadedLyricsStore.load("wbVid00001");
        assertNotNull(loaded);
        assertEquals("Musixmatch", loaded.providerName());
        assertNull(loaded.translations());
        assertNull(DownloadedLyricsStore.loadSections("wbVid00001", 2));
        assertTrue(DownloadedLyricsStore.matchesContent("wbVid00001", replacement));
        assertFalse(DownloadedLyricsStore.matchesContent("wbVid00001", original));
        assertFalse(DownloadedLyricsStore.matchesContent("wbVid00001", lyrics("LRCLIB", "New one", "New two")));
    }

    @Test
    public void cleanupRemovesTheLyricsOfMissingCopiesButNotTheOnesSavedAfterTheIdsWereRead() {
        DownloadedLyricsStore.save("keptVid0001", lyrics("LRCLIB", "Kept"));
        DownloadedLyricsStore.save("goneVid0001", lyrics("LRCLIB", "Gone"));
        DownloadedLyricsStore.saveTranslation("goneVid0001", "id", List.of("Hilang"));
        DownloadedLyricsStore.save("newVid00001", lyrics("LRCLIB", "New"));

        File directory = LyricsDirectories.directory(LyricsDirectories.DOWNLOADED);
        long readAt = System.currentTimeMillis();
        for (File file : directory.listFiles()) {
            boolean savedLater = file.getName().startsWith("newVid00001");
            assertTrue(file.setLastModified(savedLater ? readAt + 60_000L : readAt - 60_000L));
        }

        DownloadedLyricsStore.retainOnly(Set.of("keptVid0001"), readAt);

        assertTrue(DownloadedLyricsStore.contains("keptVid0001"));
        assertTrue(DownloadedLyricsStore.contains("newVid00001"));
        assertFalse(DownloadedLyricsStore.contains("goneVid0001"));
        assertEquals(2, directory.listFiles().length);
    }

    @Test
    public void aCachedAnswerThatRepeatsTheSourceIsNotATranslation() {
        TrackInfo track = new TrackInfo("Test", "Artist", "", 120);
        List<String> sourceLines = List.of("Hello", "World");

        LyricsCache.putTranslation(track, "LRCLIB", "id", sourceLines, sourceLines);
        assertNull(LyricsCache.findCachedTranslation(track, "LRCLIB", "id", sourceLines));

        List<String> translated = List.of("Halo", "Dunia");
        LyricsCache.putTranslation(track, "LRCLIB", "id", sourceLines, translated);
        assertEquals(translated, LyricsCache.findCachedTranslation(track, "LRCLIB", "id", sourceLines));
    }
}
