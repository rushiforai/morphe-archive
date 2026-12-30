package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SongClockTest {
    private static final long SONG = 200_000;

    @Test
    public void movesOnWhilePlaying() {
        assertEquals(12_000, SongClock.position(5000, 3000, 10_000, true, 1f, SONG, 1000, true));
        assertEquals(14_000, SongClock.position(5000, 3000, 10_000, true, 2f, SONG, 1000, true));
        assertEquals(10_000, SongClock.position(5000, 3000, 10_000, false, 1f, SONG, 1000, true));
    }

    @Test
    public void aSongPastItsEndIsTheNextOne() {
        // 199 s in at 1000: the next one began at 2000.
        assertEquals(0, SongClock.position(2000, 1000, 199_000, true, 1f, SONG, 0, true));
        assertEquals(500, SongClock.position(2500, 1000, 199_000, true, 1f, SONG, 0, true));
        // Long past it, the word is just old.
        assertEquals(210_000, SongClock.position(12_000, 1000, 199_000, true, 1f, SONG, 0, true));
    }

    @Test
    public void aNewTrackAtASongsEndStartsTheNextOne() {
        assertEquals(300, SongClock.position(2300, 1000, 198_000, true, 1f, SONG, 2000, true));
    }

    @Test
    public void aNewTrackMidSongIsASeekWhenChangesAreSaidRightAway() {
        assertEquals(61_300, SongClock.position(2300, 1000, 60_000, true, 1f, SONG, 2000, true));
    }

    @Test
    public void aNewTrackStartsASongWhenTheWordComesLate() {
        assertEquals(300, SongClock.position(2300, 1000, 60_000, true, 1f, SONG, 2000, false));
        // Once something is said since, that counts.
        assertEquals(60_300, SongClock.position(2300, 2000, 60_000, true, 1f, SONG, 1900, false));
        // And without it, for a while only.
        long now = 2000 + SongClock.LATE_MS;
        assertEquals(60_000 + now - 1000, SongClock.position(now, 1000, 60_000, true, 1f, SONG, 2000, false));
    }
}
