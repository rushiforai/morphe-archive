/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-03.
 */
package app.morphe.extension.music.patches.androidauto;

import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.MUSIC;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.PLAYLIST;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.SECTION;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.command;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.initial;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.join;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.msg;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.next;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.relatedPlaylistsContinuation;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoPlaylistParserTest.row;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.io.IOException;
import java.util.List;

/**
 * An owned playlist's page holds its songs, then its Suggestions and its Related playlists as further sections of the
 * page, each behind a continuation of the section list. Only the songs are the playlist.
 */
public class AndroidAutoTrackPagesTest {
    private static List<String> videos(AndroidAutoTrackPages pages) {
        return pages.page().tracks().stream().map(AndroidAutoPlaylistChildren.Track::videoId).toList();
    }

    private static byte[] shelfRow(String video, int index) {
        return msg(3, row(video, command(video, "PLmine", index)));
    }

    @Test public void sectionContinuationAfterTheSongsIsNotFollowed() {
        byte[] shelf = msg(PLAYLIST, shelfRow("one", 0), shelfRow("two", 1));
        byte[] page = initial(join(msg(1, shelf), next(2, "suggestions-section")));
        var pages = new AndroidAutoTrackPages("PLmine");

        assertEquals("", pages.add(page, false));
        assertEquals(List.of("one", "two"), videos(pages));
        assertEquals("PLmine", pages.page().playlistId());
    }

    @Test public void longPlaylistKeepsPagingThroughItsOwnShelfContinuations() {
        byte[] firstShelf = msg(PLAYLIST, shelfRow("one", 0), next(10, "shelf-1"));
        byte[] first = initial(join(msg(1, firstShelf), next(2, "suggestions-section")));
        byte[] second = msg(10, msg(PLAYLIST, shelfRow("two", 1), next(10, "shelf-2")));
        byte[] third = msg(10, msg(PLAYLIST, shelfRow("three", 2)));
        var pages = new AndroidAutoTrackPages("");

        assertEquals("shelf-1", pages.add(first, false));
        assertEquals("shelf-2", pages.add(second, true));
        assertEquals("", pages.add(third, true));
        assertEquals(List.of("one", "two", "three"), videos(pages));
    }

    @Test public void continuationWithoutSongsEndsTheListAndKeepsTheSongsRead() throws IOException {
        byte[] firstShelf = msg(PLAYLIST, shelfRow("one", 0), next(10, "shelf-1"));
        var pages = new AndroidAutoTrackPages("PLmine");
        assertEquals("shelf-1", pages.add(initial(msg(1, firstShelf)), false));

        assertEquals("", pages.add(relatedPlaylistsContinuation(), true));

        assertEquals(List.of("one"), videos(pages));
    }

    @Test public void pageRequestWithoutSongsStillFails() throws IOException {
        var pages = new AndroidAutoTrackPages("PLmine");

        assertThrows(AndroidAutoBrowseResponseParser.UnrecognizedLayoutException.class,
                () -> pages.add(relatedPlaylistsContinuation(), false));
    }

    @Test public void albumReadsItsMusicShelfAndNotTheSectionsAfterIt() {
        byte[] album = msg(MUSIC, msg(2, row("Track", command("track", "OLAK5uy_album", 0))));
        byte[] suggestions = msg(10, msg(SECTION, msg(1, msg(MUSIC, msg(2,
                row("Suggested", command("suggested", "PLother", 0)))))));
        var pages = new AndroidAutoTrackPages("");

        assertEquals("", pages.add(initial(join(msg(1, album), next(2, "more-sections"))), false));
        assertEquals("", pages.add(suggestions, true));

        assertEquals(List.of("track"), videos(pages));
        assertEquals("OLAK5uy_album", pages.page().playlistId());
    }

    @Test public void repeatedShelfContinuationIsRejected() {
        byte[] shelf = msg(PLAYLIST, shelfRow("one", 0), next(10, "same"));
        var pages = new AndroidAutoTrackPages("");
        assertEquals("same", pages.add(initial(msg(1, shelf)), false));

        assertThrows(IllegalArgumentException.class, () -> pages.add(msg(10, shelf), true));
    }

    @Test public void songsOfAnotherPlaylistAreRejected() {
        var pages = new AndroidAutoTrackPages("PLmine");
        byte[] other = msg(PLAYLIST, msg(3, row("x", command("x", "PLother", 0))));

        assertThrows(IllegalArgumentException.class, () -> pages.add(initial(msg(1, other)), false));
    }
}
