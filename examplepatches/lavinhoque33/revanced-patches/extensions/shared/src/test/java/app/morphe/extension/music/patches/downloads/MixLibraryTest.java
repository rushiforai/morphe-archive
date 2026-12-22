/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.music.patches.downloads.MixEngine.Play;
import app.morphe.extension.music.patches.downloads.MixEngine.Song;

public class MixLibraryTest {
    private static OfflineWatchNext.Item item(String id, String album) {
        return new OfflineWatchNext.Item(id, "Title " + id, "Artist", album, 200_000, null);
    }

    private static final List<OfflineWatchNext.Item> ITEMS = List.of(item("a", ""), item("b", "Own album"),
            item("c", ""), item("d", ""));

    private static MixLibrary.Snapshot snapshot() {
        Map<String, List<String>> tracks = Map.of("PLroad", List.of("a", "b", "missing", "a"),
                "OLAK5uy_album", List.of("c", "d", "missing"), "MPREb_album", List.of("c", "d"),
                "OLAK5uy_single", List.of("a"), "PLgone", List.of("missing"));
        Map<String, String> titles = new LinkedHashMap<>();
        titles.put("PLroad", "Road");
        titles.put("OLAK5uy_album", "Album");
        titles.put("MPREb_album", "Album");
        titles.put("OLAK5uy_single", "Single");
        titles.put("PLgone", "Gone");
        titles.put("PLuntitled", "");
        return MixLibrary.snapshot(ITEMS, tracks, Map.of("a", 5L, "c", 7L), titles,
                Set.of("OLAK5uy_album", "MPREb_album", "OLAK5uy_single"), Map.of("a", new Play(2, 9)), 1);
    }

    @Test public void everySongKnowsItsListsItsAlbumAndItsDownloadDate() {
        MixLibrary.Snapshot library = snapshot();

        assertEquals(List.of("a", "b", "c", "d"), MixEngine.ids(library.songs()));
        assertEquals(new Song("a", "Title a", "Artist", "Single", 200_000, 5, Set.of("PLroad", "OLAK5uy_single")),
                library.song("a"));
        // What the copy recorded wins over the downloaded album that holds the song.
        assertEquals(new Song("b", "Title b", "Artist", "Own album", 200_000, 0, Set.of("PLroad")),
                library.song("b"));
        assertEquals(new Song("c", "Title c", "Artist", "Album", 200_000, 7,
                Set.of("OLAK5uy_album", "MPREb_album")), library.song("c"));
        assertNull(library.song("missing"));
        assertEquals(Map.of("a", new Play(2, 9)), library.plays());
        assertEquals(1, library.storedPlays());
    }

    @Test public void anAlbumIsListedOnceAndOnlyWithTheTracksThatCanPlay() {
        MixLibrary.Snapshot library = snapshot();

        assertEquals(List.of(List.of("c", "d")), library.albums());
        assertEquals(List.of("PLroad", "OLAK5uy_album", "OLAK5uy_single"), new ArrayList<>(library.lists().keySet()));
        assertEquals("Road", library.lists().get("PLroad"));
    }

    @Test public void noDownloadsAreAnEmptyLibrary() {
        MixLibrary.Snapshot library = MixLibrary.snapshot(List.of(), Map.of(), Map.of(), Map.of(), Set.of(),
                Map.of(), 0);

        assertEquals(List.of(), library.songs());
        assertEquals(List.of(), library.albums());
        assertEquals(Map.of(), library.lists());
    }

    @Test public void aStoredPlayIsACountAndATime() {
        assertEquals(new Play(3, 1_700_000_000_000L), MixHistory.parse("3,1700000000000"));
        for (String damaged : new String[]{null, "", "3", ",5", "0,5", "-1,5", "x,5", "3,y", "3,-5"}) {
            assertEquals(String.valueOf(damaged), Play.NONE, MixHistory.parse(damaged));
        }
    }
}
