package app.voidhack.extension.applemusic.unavailable;

import app.voidhack.extension.applemusic.shared.LibraryEdits;
import app.voidhack.extension.applemusic.unavailable.UnavailableModels.*;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class UnavailablePlaylistRepairTest {
    public static final class Song {
        final long pid;
        Song(long pid) { this.pid = pid; }
        public long getPersistentId() { return pid; }
        public String getSubscriptionStoreId() { return String.valueOf(pid); }
        public boolean isAvailable() { return true; }
        public boolean isPlayableContent() { return true; }
    }

    private static final Song ORIGINAL = new Song(1), A = new Song(101), B = new Song(102);
    private final UnavailableRepairService service = new UnavailableRepairService(new AtomicBoolean());
    private final Map<Long, List<Object>> playlists = new LinkedHashMap<>();
    private final List<Long> writes = new ArrayList<>(), deletions = new ArrayList<>();
    private boolean failSecond, failSecondRead, ignoreWrites;
    private final LibraryEdits library = new LibraryEdits() {
        public List<Object> songs() { return List.of(A, B); }
        public List<Object> playlistSongs(long id) throws ReflectiveOperationException {
            if (id == 20 && failSecondRead) throw new ReflectiveOperationException("Unreadable playlist");
            return playlists.get(id);
        }
        public void addLibraryTracks(List<?> tracks) { fail("Already in library"); }
        public void setTrackLikeState(long pid, Object item, int state) { fail("No favorites"); }
        public void replacePlaylistTracks(long id, List<Object> tracks) throws IOException {
            if (id == 20 && failSecond) throw new IOException("Second playlist failed");
            writes.add(id);
            if (!ignoreWrites) playlists.put(id, tracks);
        }
        public void deleteTrack(long pid) { deletions.add(pid); }
    };

    private static UnavailableTrack track(long pid, long... playlistIds) {
        List<PlaylistRef> refs = new ArrayList<>();
        for (long id : playlistIds) refs.add(new PlaylistRef(id, "Playlist", 1));
        return new UnavailableTrack(pid, pid, String.valueOf(pid), "Song", "Artist", "Album",
                180, 1, 1, 0, false, true, 0, "", "", refs, null);
    }

    private static ReplacementOption option(Song song) {
        return new ReplacementOption(song.getSubscriptionStoreId(), "Song", "Artist", "Album",
                "", 180000, "", 1, 1, "", "", false, MatchSource.SEARCH, true, 100);
    }

    private RepairSummary repair(Selection... selections) throws Exception {
        return service.repair(library, List.of(selections), true, (stage, done, total) -> {});
    }

    @Test public void partialRepairRejectsChangedReplacementAndRetriesOnlyUnfinishedPlaylist() throws Exception {
        UnavailableTrack track = track(1, 10, 20);
        ScanCheckpoint checkpoint = new ScanCheckpoint(2, 2, "jp", "ja",
                List.of(track, track(2)), Set.of());
        checkpoint.searchByPid.put(1L, List.of(option(A), option(B)));
        playlists.put(10L, List.of(ORIGINAL, B));
        playlists.put(20L, List.of(ORIGINAL));
        failSecond = true;
        RepairSummary first = repair(new Selection(track, option(A)));
        checkpoint.reconcile(first);
        assertEquals(1, first.failed);
        assertEquals(0, first.repaired);
        assertEquals(List.of(A, B), playlists.get(10L));
        assertEquals(List.of(ORIGINAL), playlists.get(20L));
        assertTrue(deletions.isEmpty());
        assertEquals(Set.of("101"), checkpoint.availableCatalogIds);
        assertEquals(2, checkpoint.unavailableTracks.size());

        failSecond = false;
        RepairSummary changed = repair(new Selection(checkpoint.unavailableTracks.get(0), option(B)));
        checkpoint.reconcile(changed);
        assertEquals(1, changed.failed);
        assertEquals(0, changed.repaired);
        assertEquals(0, changed.originalsRemoved);
        assertEquals(List.of(10L), writes);
        assertEquals(List.of(ORIGINAL), playlists.get(20L));
        assertTrue(deletions.isEmpty());
        assertTrue(checkpoint.searchByPid.containsKey(1L));

        RepairSummary retry = repair(new Selection(track, option(A)));
        checkpoint.reconcile(retry);
        assertEquals(0, retry.failed);
        assertEquals(1, retry.repaired);
        assertEquals(1, retry.playlistsUpdated);
        assertEquals(1, retry.originalsRemoved);
        assertEquals(List.of(10L, 20L), writes);
        assertEquals(List.of(A, B), playlists.get(10L));
        assertEquals(List.of(A), playlists.get(20L));
        assertEquals(List.of(1L), deletions);
        assertEquals(1, checkpoint.unavailableTracks.size());
        assertFalse(checkpoint.searchByPid.containsKey(1L));
    }

    @Test public void freshScanRechecksEarlierWriteEvenWhenOriginalNoLongerListedThere() throws Exception {
        playlists.put(10L, List.of(ORIGINAL));
        playlists.put(20L, List.of(ORIGINAL));
        failSecond = true;
        assertEquals(1, repair(new Selection(track(1, 10, 20), option(A))).failed);
        failSecond = false;
        playlists.put(10L, List.of(B));
        RepairSummary result = repair(new Selection(track(1, 20), option(A)));
        assertEquals(1, result.failed);
        assertEquals(0, result.repaired);
        assertTrue(deletions.isEmpty());
    }

    @Test public void retryRetainsFailedPlaylistMissingFromRescanUntilVerified() throws Exception {
        playlists.put(10L, List.of(ORIGINAL));
        playlists.put(20L, List.of(ORIGINAL));
        failSecond = true;
        RepairSummary first = repair(new Selection(track(1, 10, 20), option(A)));
        assertEquals(1, first.failed);
        assertEquals(List.of(10L), writes);
        assertEquals(List.of(A), playlists.get(10L));
        assertEquals(List.of(ORIGINAL), playlists.get(20L));

        // The original is gone from 10 and the rescan could not read 20.
        failSecond = false;
        failSecondRead = true;
        Selection rescanned = new Selection(track(1), option(A));
        RepairSummary blocked = repair(rescanned);
        assertEquals(1, blocked.failed);
        assertEquals(0, blocked.repaired);
        assertEquals(0, blocked.originalsRemoved);
        assertTrue(deletions.isEmpty());

        failSecondRead = false;
        RepairSummary retry = repair(rescanned);
        assertEquals(0, retry.failed);
        assertEquals(1, retry.repaired);
        assertEquals(1, retry.playlistsUpdated);
        assertEquals(List.of(10L, 20L), writes);
        assertEquals(List.of(A), playlists.get(20L));
        assertEquals(List.of(1L), deletions);

        // A completed repair must leave neither the old targets nor a locked replacement.
        playlists.clear();
        assertEquals(1, repair(new Selection(track(1), option(B))).repaired);
    }

    @Test public void missingOriginalInSharedPlaylistDoesNotBorrowOtherTracksSuccess() throws Exception {
        playlists.put(10L, List.of(ORIGINAL, B));
        RepairSummary result = repair(new Selection(track(1, 10), option(A)), new Selection(track(2, 10), option(B)));
        assertEquals(1, result.failed);
        assertEquals(Set.of(1L), result.repairedPids);
        assertEquals(List.of(1L), deletions);
    }

    @Test public void successfulSaveWithoutVerifiedChangeKeepsOriginal() throws Exception {
        playlists.put(10L, List.of(ORIGINAL, A));
        ignoreWrites = true;
        RepairSummary result = repair(new Selection(track(1, 10), option(A)));
        assertEquals(1, result.failed);
        assertEquals(0, result.repaired);
        assertTrue(deletions.isEmpty());
    }

    @Test public void ignoredPlaylistWriteDoesNotCountAsUpdated() throws Exception {
        playlists.put(10L, List.of(ORIGINAL));
        ignoreWrites = true;
        RepairSummary result = repair(new Selection(track(1, 10), option(A)));
        assertEquals(List.of(10L), writes);
        assertEquals(0, result.playlistsUpdated);
        assertEquals(0, result.repaired);
        assertEquals(0, result.originalsRemoved);
        assertEquals(1, result.failed);
        assertTrue(deletions.isEmpty());
    }
}
