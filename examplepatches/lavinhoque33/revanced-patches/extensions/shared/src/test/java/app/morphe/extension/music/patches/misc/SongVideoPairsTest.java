/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SongVideoPairsTest {
    private static final String SONG = "lYBUbBu4W08";
    private static final String VIDEO = "dQw4w9WgXcQ";

    private static String id(int number) {
        return String.format("pair%07d", number);
    }

    @Test public void aPairIsFoundFromEitherVersion() {
        SongVideoPairs pairs = new SongVideoPairs();

        assertTrue(pairs.remember(SONG, VIDEO));

        assertEquals(VIDEO, pairs.partnerOf(SONG));
        assertEquals(SONG, pairs.partnerOf(VIDEO));
        assertNull(pairs.partnerOf("J7p4bzqLvCw"));
    }

    @Test public void aPairSurvivesBeingSavedAndLoaded() {
        SongVideoPairs pairs = new SongVideoPairs();
        pairs.remember(SONG, VIDEO);
        pairs.remember("J7p4bzqLvCw", "4NRXx6U8ABQ");

        SongVideoPairs loaded = SongVideoPairs.parse(pairs.serialize());

        assertEquals(VIDEO, loaded.partnerOf(SONG));
        assertEquals("J7p4bzqLvCw", loaded.partnerOf("4NRXx6U8ABQ"));
        assertEquals(pairs.serialize(), loaded.serialize());
    }

    @Test public void aVideoIsInOnePairAtMost() {
        SongVideoPairs pairs = new SongVideoPairs();
        pairs.remember(SONG, VIDEO);

        // The user chose another music video for the song.
        pairs.remember(SONG, "fHI8X4OXluQ");

        assertEquals("fHI8X4OXluQ", pairs.partnerOf(SONG));
        assertNull(pairs.partnerOf(VIDEO));
    }

    @Test public void theOldestPairsAreDroppedFirst() {
        SongVideoPairs pairs = new SongVideoPairs();
        for (int i = 0; i < SongVideoPairs.MAX_PAIRS + 1; i++) pairs.remember(id(2 * i), id(2 * i + 1));

        assertNull(pairs.partnerOf(id(0)));
        assertNull(pairs.partnerOf(id(1)));
        assertEquals(id(3), pairs.partnerOf(id(2)));
        assertEquals(SongVideoPairs.MAX_PAIRS, pairs.serialize().split("\n").length);
    }

    @Test public void aPairAlreadyRememberedIsNoChange() {
        SongVideoPairs pairs = new SongVideoPairs();
        pairs.remember(SONG, VIDEO);

        assertFalse(pairs.remember(SONG, VIDEO));
        assertFalse(pairs.remember(SONG, SONG));
        assertFalse(pairs.remember(SONG, "not an id"));
    }

    @Test public void savedTextThatIsNotAPairIsIgnored() {
        SongVideoPairs pairs = SongVideoPairs.parse(
                "\nbad line\n" + SONG + " " + VIDEO + "\n" + SONG + "\nshort " + VIDEO + "\n" + SONG + " " + VIDEO
                        + " " + SONG + "\n");

        assertEquals(VIDEO, pairs.partnerOf(SONG));
        assertEquals(SONG + " " + VIDEO + "\n", pairs.serialize());
        assertEquals("", SongVideoPairs.parse(null).serialize());
    }
}
