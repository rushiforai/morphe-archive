/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-08.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.*;

import org.junit.Test;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.WireFormat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class OfflineBrowsePagesLogicTest {
    private static final Set<String> SOURCES = Set.of("PLa", "MPREb_c");

    @Test public void thePageOfADownloadedListIsRecorded() {
        assertTrue(OfflineBrowsePagesLogic.recordable("VLPLa", SOURCES::contains, () -> false));
        assertTrue(OfflineBrowsePagesLogic.recordable("MPREb_c", SOURCES::contains, () -> false));
    }

    @Test public void anOtherPageIsNotRecorded() {
        assertFalse(OfflineBrowsePagesLogic.recordable("VLPLother", SOURCES::contains, () -> true));
        assertFalse(OfflineBrowsePagesLogic.recordable("FEmusic_home", SOURCES::contains, () -> true));
    }

    @Test public void anAlbumPageMayBelongToADownloadedAlbumPlaylist() {
        assertTrue(OfflineBrowsePagesLogic.recordable("MPREb_x", SOURCES::contains, () -> true));
        assertFalse(OfflineBrowsePagesLogic.recordable("MPREb_x", SOURCES::contains, () -> false));
    }

    @Test public void aPageOfTheListsOwnIdBelongsToIt() {
        assertEquals("PLa", OfflineBrowsePagesLogic.ownerOf("VLPLa", new byte[0], SOURCES));
        assertEquals("MPREb_c", OfflineBrowsePagesLogic.ownerOf("MPREb_c", new byte[0], SOURCES));
    }

    @Test public void anAlbumPageBelongsToTheOwnerOfItsPrimaryPlayAction() {
        String album = "OLAK5uy_one";
        String unrelated = "OLAK5uy_two";
        Set<String> sources = Set.of(album, unrelated);
        byte[] header = new ProtoWriter().string(1, album).toByteArray();
        int[] path = {13, 361_650_780, 2, 153_515_154, 172_660_663, 1, 168_777_401, 5,
                413_471_385, 1258, 4, 1, 4, 169_495_254, 52_666_186};
        for (int i = path.length - 1; i >= 0; i--) header = new ProtoWriter().message(path[i], header).toByteArray();
        byte[] page = new ProtoWriter().raw(header, 0, header.length).string(9, unrelated.repeat(10)).toByteArray();

        assertEquals(album, OfflineBrowsePagesLogic.ownerOf("MPREb_x", page, sources));
        assertNull(OfflineBrowsePagesLogic.ownerOf("MPREb_x", page, Set.of(unrelated)));
        assertNull(OfflineBrowsePagesLogic.ownerOf("MPREb_x", utf8(album + unrelated), sources));
    }

    @Test public void legacyAlbumMappingRequiresOneValidPageForThatSource() {
        String album = "OLAK5uy_saved";
        assertEquals("MPREb_release", OfflineBrowsePagesLogic.mappedAlbumPage(album,
                Map.of("MPREb_release", album, "MPREb_wrong", "OLAK5uy_other", "MPREb_../invalid", album)));
        assertNull(OfflineBrowsePagesLogic.mappedAlbumPage(album, Map.of("MPREb_", album)));
        assertNull(OfflineBrowsePagesLogic.mappedAlbumPage(album, Map.of("MPREb_release", album, "MPREb_alt", album)));
    }

    @Test public void aPlaylistPageOfAnOtherListHasNoOwner() {
        assertNull(OfflineBrowsePagesLogic.ownerOf("VLPLother", utf8("OLAK5uy_one"), Set.of("OLAK5uy_one")));
    }

    @Test public void theOccurrencesDoNotOverlap() {
        assertEquals(2, OfflineBrowsePagesLogic.occurrences(utf8("aaaa"), utf8("aa")));
        assertEquals(0, OfflineBrowsePagesLogic.occurrences(utf8("ab"), utf8("abc")));
        assertEquals(0, OfflineBrowsePagesLogic.occurrences(utf8("ab"), new byte[0]));
    }

    private static byte[] utf8(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Test public void theNextRowsOfAListAreNotItsPage() {
        byte[] page = new ProtoWriter().message(9, new byte[10]).message(13, new byte[5]).toByteArray();
        byte[] rows = new ProtoWriter().message(OfflineBrowsePagesLogic.CONTINUATION_FIELD, new byte[10]).toByteArray();

        assertFalse(OfflineBrowsePagesLogic.isContinuation(page));
        assertTrue(OfflineBrowsePagesLogic.isContinuation(rows));
    }

    @Test public void theFieldsOfAResponseAreListedWithTheirSizes() {
        byte[] page = new ProtoWriter().message(9, new byte[10]).message(13, new byte[5]).toByteArray();

        assertEquals("9:11,13:6", OfflineBrowsePagesLogic.fieldSizes(page));
    }

    @Test public void onlyPlainIdsAreFileNames() {
        assertTrue(OfflineBrowsePagesLogic.isFileSafe("PL16FEhKJOy-bj-NlgyArbVsr_Yg_8ZqLg"));
        assertTrue(OfflineBrowsePagesLogic.isFileSafe("MPREb_abc123"));
        assertFalse(OfflineBrowsePagesLogic.isFileSafe(""));
        assertFalse(OfflineBrowsePagesLogic.isFileSafe("../x"));
        assertFalse(OfflineBrowsePagesLogic.isFileSafe("a/b"));
        assertFalse(OfflineBrowsePagesLogic.isFileSafe("x".repeat(65)));
    }

    @Test public void localPlaylistScopeExcludesSyntheticAndAlbumDestinations() {
        assertTrue(OfflineBrowsePagesLogic.isPlaylistId("PLsaved"));
        assertFalse(OfflineBrowsePagesLogic.isPlaylistId("FEmusic_offline"));
        assertFalse(OfflineBrowsePagesLogic.isPlaylistId("songs"));
        assertFalse(OfflineBrowsePagesLogic.isPlaylistId("MPREb_album"));
        assertFalse(OfflineBrowsePagesLogic.isPlaylistId("OLAK5uy_album"));
    }

    @Test public void savedAlbumTracksKeepWatchMenuAndOrderAroundUnavailableSongs() throws Exception {
        String album = "OLAK5uy_album";
        byte[] first = albumTrack(album, "firstSongId", 0);
        byte[] second = albumTrack(album, "secondTrack", 1);
        byte[] third = albumTrack(album, "thirdSongId", 2);
        byte[] fourth = albumTrack(album, "fourthTrack", 3);
        byte[] other = albumTrack("OLAK5uy_other", "secondTrack", 0);
        byte[] section = new ProtoWriter().message(1, first).message(1, second).message(1, third)
                .message(1, fourth).message(1, other).toByteArray();
        byte[] contents = wrap(section, 58_173_949, 1, 58_174_010, 4, 49_399_797);
        byte[] page = new ProtoWriter().message(9, contents).string(13, "album header").toByteArray();

        assertSame(page, PlaylistSyncPage.enableSavedAlbumTracks(page, album, id -> false));
        var saved = Set.of("firstSongId", "secondTrack", "audioSongId");
        byte[] playable = PlaylistSyncPage.enableSavedAlbumTracks(page, album, saved::contains);
        assertEquals("album header", string(at(playable, 13)));
        List<byte[]> items = fields(at(playable, 9, 58_173_949, 1, 58_174_010, 4, 49_399_797), 1);
        assertEquals(4, items.size());
        assertArrayEquals(third, items.get(1));
        assertArrayEquals(other, items.get(3));
        byte[] shelf = at(items.get(0), 175_617_300);
        assertEquals(album, string(at(shelf, 1)));
        List<byte[]> rows = fields(shelf, 3);
        assertEquals(2, rows.size());
        byte[] row = at(rows.get(1), 161_429_595);
        assertEquals("2  Title", string(at(row, 3, 1, 1)));
        assertEquals("Hinweis • Artist", string(at(row, 4, 1, 1)));
        assertArrayEquals(OnlineWatchCommand.build("secondTrack", album, 1), at(row, 5));
        assertEquals("menu", string(at(row, 9)));
        assertArrayEquals(OnlineWatchCommand.build("audioSongId", album, 3),
                at(items.get(2), 175_617_300, 3, 161_429_595, 5));
        assertSame(playable, PlaylistSyncPage.enableSavedAlbumTracks(playable, album, saved::contains));
    }

    private static byte[] albumTrack(String album, String id, int position) {
        byte[] tap = OnlineWatchCommand.build(id, album, position);
        byte[] warning = new ProtoWriter().string(1, "yt_fill_experimental_explicit_vd_theme_24")
                .message(2, wrap(utf8("Hinweis"), 2)).toByteArray();
        byte[] row = new ProtoWriter().string(2, "Title").string(3, "Artist").message(19, warning)
                .message(4, wrap(tap, 169_495_254)).message(5, wrap(utf8("menu"), 169_495_254, 98_150_882, 1))
                .string(7, Integer.toString(position + 1)).toByteArray();
        ProtoWriter model = new ProtoWriter().message(1, row);
        if (position == 3) model.message(13, wrap(utf8("audioSongId"), 1, 3, 1, 3, 169_495_254, 163_162_354, 1, 1));
        return wrap(model.toByteArray(), 50_195_462, 1, 153_515_154, 172_660_663, 1, 168_777_401, 5, 410_090_561);
    }

    private static byte[] wrap(byte[] value, int... fields) {
        for (int i = fields.length - 1; i >= 0; i--) {
            value = new ProtoWriter().message(fields[i], value).toByteArray();
        }
        return value;
    }

    @Test public void metadataOnlyPlaylistUsesNativeRowsWithRealArtworkAndSavedPositions() throws Exception {
        String id = "PLsaved";
        String first = "firstSongId";
        String second = "secondTrack";
        String cover = "file:///app/files/firstSongId.thumb";
        byte[] page = OfflineBrowsePagesLogic.fallback(id, "My playlist", "By Artist", "",
                List.of(first, PlaylistPage.UNAVAILABLE, second, first),
                track -> track.equals(first)
                        ? new OfflineBrowsePagesLogic.TrackMetadata("First title", "Artist", 187_000, cover)
                        : null, "Unavailable offline");

        byte[] header = at(page, 13, 173_602_558);
        assertEquals("My playlist", string(at(header, 1, 1, 1)));
        assertEquals("By Artist", string(at(header, 13, 1, 1)));
        assertEquals(cover, string(at(header, 5, 164_480_666, 1, 1, 1)));
        byte[] shelf = at(page, 9, 58_173_949, 1, 58_174_010, 4, 49_399_797, 1, 175_617_300);
        assertEquals(id, string(at(shelf, 1)));

        List<byte[]> rows = fields(shelf, 3);
        assertEquals(4, rows.size());
        byte[] row = at(rows.get(0), 161_429_595);
        assertEquals("First title", string(at(row, 3, 1, 1)));
        assertEquals(OfflineLibraryLogic.songSubtitle("Artist", 187_000), string(at(row, 4, 1, 1)));
        assertEquals(cover, string(at(row, 1, 164_480_666, 1, 1, 1)));
        byte[] unavailable = at(rows.get(1), 161_429_595);
        assertEquals("Unavailable offline", string(at(unavailable, 3, 1, 1)));
        assertTrue(fields(unavailable, 5).isEmpty());
        assertTrue(fields(at(rows.get(2), 161_429_595), 5).isEmpty());
        assertArrayEquals(OnlineWatchCommand.build(first, id, 3), at(rows.get(3), 161_429_595, 5));
        assertFalse(OfflineBrowsePagesLogic.isContinuation(page));
    }

    private static String string(byte[] data) {
        return new String(data, StandardCharsets.UTF_8);
    }

    private static byte[] at(byte[] bytes, int... path) throws IOException {
        for (int field : path) bytes = fields(bytes, field).get(0);
        return bytes;
    }

    private static List<byte[]> fields(byte[] bytes, int field) throws IOException {
        var matches = new ArrayList<byte[]>();
        CodedInputStream input = CodedInputStream.newInstance(bytes);
        while (!input.isAtEnd()) {
            int tag = input.readTag();
            if (WireFormat.getTagFieldNumber(tag) == field
                    && WireFormat.getTagWireType(tag) == WireFormat.WIRETYPE_LENGTH_DELIMITED) {
                matches.add(input.readByteArray());
            } else {
                if (!input.skipField(tag)) throw new IOException("Unexpected end group");
            }
        }
        return matches;
    }

    @Test public void theFrameworkUpdatesAreMeasuredInTheResponse() {
        byte[] updates = new byte[300];
        byte[] response = new ProtoWriter()
                .string(1, "header")
                .message(OfflineBrowsePagesLogic.FRAMEWORK_UPDATES_FIELD, updates)
                .string(2, "rows")
                .toByteArray();

        assertEquals(300, OfflineBrowsePagesLogic.frameworkUpdatesSize(response));
        assertEquals(0, OfflineBrowsePagesLogic.frameworkUpdatesSize(new ProtoWriter().string(1, "x").toByteArray()));
        assertEquals(0, OfflineBrowsePagesLogic.frameworkUpdatesSize(new byte[]{(byte) 0xff}));
    }

    @Test public void aPageSurvivesCompression() throws IOException {
        byte[] page = "a page ".repeat(500).getBytes(StandardCharsets.UTF_8);

        byte[] packed = OfflineBrowsePagesLogic.gzip(page);

        assertTrue(packed.length < page.length);
        assertArrayEquals(page, OfflineBrowsePagesLogic.gunzip(packed));
    }
}
