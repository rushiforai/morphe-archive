package app.voidhack.extension.applemusic.smartplaylist;

import org.junit.Test;

import java.util.List;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistCollage.Song;

import static app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistCollage.slotIndices;
import static org.junit.Assert.*;

public class SmartPlaylistCollageTest {
    private static Song song(String name, String album) {
        return new Song(name, name, "Artist", album, album, "", "", "");
    }

    @Test public void fullSquareCheckerboardAndFourCorners() {
        assertArrayEquals(new int[]{0}, slotIndices(1));
        assertArrayEquals(new int[]{0, 1, 1, 0}, slotIndices(2));
        assertArrayEquals(new int[]{0, 1, 2, 0}, slotIndices(3));
        assertArrayEquals(new int[]{0, 1, 2, 3}, slotIndices(4));
        assertThrows(IllegalArgumentException.class, () -> slotIndices(0));
        assertThrows(IllegalArgumentException.class, () -> slotIndices(5));
    }

    @Test public void replacementPreservesOtherCornersAndMatchesAcrossSources() {
        var choice = new SmartPlaylistCollage();
        Song a = song("Dawn", "A"), b = song("Noon", "B"), c = song("Night", "C");
        Song d = song("Ocean", "D"), e = song("Waves", "E");
        choice.autoPick(List.of(a, b, c, d));
        choice.toggle(e);
        assertEquals(List.of(a, b, c, d), choice.selected());
        choice.tapSlot(1);
        assertNull(choice.at(1));
        assertEquals(2, choice.indexOf(c));
        choice.toggle(e);
        assertEquals(List.of(a, e, c, d), choice.selected());
        choice.toggle(song("Dawn", "A"));
        assertEquals(List.of(e, c, d), choice.selected());
    }

    @Test public void autoPickPrefersDistinctAlbumsThenBackfillsInSourceOrder() {
        var choice = new SmartPlaylistCollage();
        Song a = song("Dawn", "A"), b = song("Noon", "A"), c = song("Night", "B");
        Song d = song("Ocean", "C"), e = song("Waves", "D");
        choice.autoPick(List.of(a, a, b, c, d, e));
        assertEquals(List.of(a, c, d, e), choice.selected());
        choice.autoPick(List.of(a, a, b, c));
        assertEquals(List.of(a, c, b), choice.selected());
        choice.autoPick(List.of());
        assertTrue(choice.selected().isEmpty());
        choice.tapSlot(3);
        choice.toggle(e);
        assertSame(e, choice.at(3));
    }

}
