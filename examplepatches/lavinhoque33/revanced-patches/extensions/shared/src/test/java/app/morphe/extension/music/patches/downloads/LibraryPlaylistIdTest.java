/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.*;

import org.junit.Test;

public class LibraryPlaylistIdTest {
    private static final int OPEN_COMMAND = 5;
    private static final int SECONDARY_OPEN_COMMAND = 10;
    private static final int TITLE = 3;
    private static final int BROWSE_ENDPOINT = 48_687_626;
    private static final int WATCH_ENDPOINT = 51_000_000;

    private static byte[] browse(String browseId) {
        byte[] endpoint = new ProtoWriter().string(2, browseId).toByteArray();
        return new ProtoWriter().message(BROWSE_ENDPOINT, endpoint).toByteArray();
    }

    private static byte[] item(int commandField, byte[] command) {
        return new ProtoWriter().message(TITLE, new ProtoWriter().string(1, "Mix").toByteArray())
                .message(commandField, command).string(20, "tail").toByteArray();
    }

    @Test public void aListRowOpeningAPlaylistPageIsThatPlaylist() {
        assertEquals("PLabc123", LibraryPlaylistId.of(item(OPEN_COMMAND, browse("VLPLabc123"))));
    }

    @Test public void aGridCardIsReadFromItsSecondaryCommandWhenItsFirstIsNone() {
        byte[] card = new ProtoWriter().message(OPEN_COMMAND, new ProtoWriter()
                        .message(WATCH_ENDPOINT, new ProtoWriter().string(1, "dQw4w9WgXcQ").toByteArray())
                        .toByteArray())
                .message(SECONDARY_OPEN_COMMAND, browse("VLPLsecond")).toByteArray();
        assertEquals("PLsecond", LibraryPlaylistId.of(card));
    }

    @Test public void theFirstCommandWinsOverTheSecondary() {
        byte[] card = new ProtoWriter().message(SECONDARY_OPEN_COMMAND, browse("VLPLsecond"))
                .message(OPEN_COMMAND, browse("VLPLfirst")).toByteArray();
        assertEquals("PLfirst", LibraryPlaylistId.of(card));
    }

    @Test public void albumsArtistsAndPodcastsAreNotPlaylists() {
        assertNull(LibraryPlaylistId.of(item(OPEN_COMMAND, browse("MPREb_album"))));
        assertNull(LibraryPlaylistId.of(item(OPEN_COMMAND, browse("VLOLAK5uy_album"))));
        assertNull(LibraryPlaylistId.of(item(OPEN_COMMAND, browse("UCartistchannel"))));
        assertNull(LibraryPlaylistId.of(item(OPEN_COMMAND, browse("FEmusic_library_landing"))));
        assertNull(LibraryPlaylistId.of(item(OPEN_COMMAND, browse("VLsongs"))));
    }

    @Test public void aSongRowIsNotAPlaylist() {
        byte[] watch = new ProtoWriter().message(WATCH_ENDPOINT,
                new ProtoWriter().string(1, "dQw4w9WgXcQ").toByteArray()).toByteArray();
        assertNull(LibraryPlaylistId.of(item(OPEN_COMMAND, watch)));
    }

    @Test public void aPlaylistIdOutsideTheOpenCommandsIsIgnored() {
        byte[] row = new ProtoWriter().message(9, browse("VLPLmenu")).message(TITLE, browse("VLPLtitle"))
                .toByteArray();
        assertNull(LibraryPlaylistId.of(row));
    }

    @Test public void anItemWithoutACommandOrNotAMessageHasNone() {
        assertNull(LibraryPlaylistId.of(new byte[0]));
        assertNull(LibraryPlaylistId.of(new ProtoWriter().string(TITLE, "Mix").toByteArray()));
        assertNull(LibraryPlaylistId.of(new byte[]{(byte) 0xff, (byte) 0xff}));
    }

    @Test public void aRowOfOurDownloadsPageIsReadTheSameWay() {
        byte[] row = new ProtoWriter().message(OPEN_COMMAND, browse("VLPLmine")).bool(500_000_001, true)
                .toByteArray();
        assertEquals("PLmine", LibraryPlaylistId.of(row));
    }
}
