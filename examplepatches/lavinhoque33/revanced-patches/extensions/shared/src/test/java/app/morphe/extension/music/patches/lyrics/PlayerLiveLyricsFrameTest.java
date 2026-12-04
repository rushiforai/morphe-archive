/*
 * Copyright (C) 2026 lavinhoque33
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Written by lavinhoque33, 2026-12-02.
 */

package app.morphe.extension.music.patches.lyrics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import app.morphe.extension.music.patches.lyrics.LyricsPresentation.StripFrame;
import app.morphe.extension.music.settings.Settings;

/** Which frame the full-player strip shows at a playback position, and what its rows hold per panel mode. */
public class PlayerLiveLyricsFrameTest {

    private static final long DURATION_MS = 60_000;

    @Before
    public void setUp() {
        LyricsTestEnv.bootstrap();
        LyricsPresentation.setMainLineOnlyState(false, false, null, null);
        Settings.LYRICS_FORCE_CAPITALIZE.save(false);
        Settings.LYRICS_STRIP_TRAILING_PUNCTUATION.save(false);
        Settings.LYRICS_HAN_FORM.save(false);
        Settings.LYRICS_SWAP_TRANS_ROMA.save(false);
        Settings.LYRICS_MINI_NEXT_OFFSET_MS.save(-800);
    }

    private static StripFrame frameAt(Lyrics lyrics, long positionMs) {
        return LyricsPresentation.stripFrame(lyrics, DURATION_MS, positionMs);
    }

    private static LyricsLine line(long startMs, long endMs, String text) {
        return new LyricsLine(startMs, endMs, text, List.of());
    }

    @Test
    public void showsTheWholeLineOfThePlaybackPositionWithoutMiniplayerLookAhead() {
        Lyrics lyrics = LyricsFixtures.synced(line(0, 2000, "first line"), line(2000, 4000, "second line"));

        // The miniplayer would already show the next line here, as its next-line offset is -800 ms.
        StripFrame frame = frameAt(lyrics, 1900);

        assertEquals("first line", frame.main());
        assertNull(frame.secondary());
        assertFalse(frame.instrumental());
        assertEquals("second line", frameAt(lyrics, 2000).main());
    }

    @Test
    public void keepsTheLineSungBeforeAShortPause() {
        Lyrics lyrics = LyricsFixtures.synced(line(0, 2000, "first"), line(3500, 5000, "second"));

        StripFrame frame = frameAt(lyrics, 2500);

        assertEquals("first", frame.main());
        assertFalse(frame.instrumental());
    }

    @Test
    public void showsTheNoteThroughALongInstrumentalBreak() {
        Lyrics lyrics = LyricsFixtures.synced(line(0, 2000, "first"), line(8000, 10000, "second"));

        StripFrame frame = frameAt(lyrics, 5000);

        assertTrue(frame.instrumental());
        assertEquals("\u266A", frame.main());
        assertEquals("second", frameAt(lyrics, 8000).main());
    }

    @Test
    public void showsTheNoteBeforeTheFirstLineOfALongIntroOnly() {
        Lyrics longIntro = LyricsFixtures.synced(line(5000, 7000, "hello"));
        Lyrics shortIntro = LyricsFixtures.synced(line(1000, 3000, "hello"));

        assertTrue(frameAt(longIntro, 1000).instrumental());
        // Nothing is sung or kept yet, so the strip stays on screen but empty.
        assertSame(StripFrame.BLANK, frameAt(shortIntro, 200));
    }

    @Test
    public void foldsLineBreaksAndRunsOfSpaces() {
        Lyrics lyrics = LyricsFixtures.synced(line(0, 5000, "hello\n  world  again"));

        assertEquals("hello world again", frameAt(lyrics, 1000).main());
    }

    @Test
    public void backgroundVocalLosesItsBrackets() {
        LyricsLine background = new LyricsLine(0, 5000, "(oh yeah)", List.of(), null, false, true, null);

        assertEquals("oh yeah", frameAt(LyricsFixtures.synced(background), 1000).main());
    }

    @Test
    public void appliesTheFormattingSettingsOfThePanel() {
        Settings.LYRICS_FORCE_CAPITALIZE.save(true);
        Settings.LYRICS_STRIP_TRAILING_PUNCTUATION.save(true);
        Lyrics lyrics = LyricsFixtures.synced(line(0, 5000, "hello world."));

        assertEquals("Hello world", frameAt(lyrics, 1000).main());
    }

    @Test
    public void translationOnlyShowsTheTranslationAndFallsBackToTheOriginal() {
        Lyrics lyrics = LyricsFixtures.synced(line(0, 2000, "hola"), line(2000, 4000, "adios"));
        LyricsPresentation.setMainLineOnlyState(true, false, List.of("hello"), null);

        StripFrame translated = frameAt(lyrics, 1000);
        StripFrame untranslated = frameAt(lyrics, 3000);

        assertEquals("hello", translated.main());
        assertNull(translated.secondary());
        // The list has nothing for the second line, so its original stays.
        assertEquals("adios", untranslated.main());
    }

    @Test
    public void dualModeShowsBothReadingsMainSlotFirstAndKeepsTheSecondRow() {
        Lyrics lyrics = LyricsFixtures.synced(line(0, 2000, "привет"), line(2000, 4000, "пока"));
        List<String> translated = List.of("hello");
        List<LyricsLine> romanized = List.of(line(0, 2000, "privet"), line(2000, 4000, "poka"));
        LyricsPresentation.setMainLineOnlyState(true, true, translated, romanized);

        StripFrame both = frameAt(lyrics, 1000);
        StripFrame romanizedOnly = frameAt(lyrics, 3000);
        StripFrame instrumental = frameAt(LyricsFixtures.synced(line(8000, 9000, "привет")), 1000);

        assertEquals("privet", both.main());
        assertEquals("hello", both.secondary());
        // No translation for this line: the row stays, empty, so the strip does not resize.
        assertEquals("poka", romanizedOnly.main());
        assertEquals("", romanizedOnly.secondary());
        assertTrue(instrumental.instrumental());
        assertEquals("", instrumental.secondary());
    }

    @Test
    public void swapPutsTheTranslationInTheMainSlot() {
        Settings.LYRICS_SWAP_TRANS_ROMA.save(true);
        Lyrics lyrics = LyricsFixtures.synced(line(0, 2000, "привет"));
        LyricsPresentation.setMainLineOnlyState(true, true, List.of("hello"),
                List.of(line(0, 2000, "privet")));

        StripFrame frame = frameAt(lyrics, 1000);

        assertEquals("hello", frame.main());
        assertEquals("privet", frame.secondary());
    }
}
