package app.voidhack.extension.applemusic.smartplaylist;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class SmartPlaylistPlaybackTest {
    public static final class Song {
        private final long pid;
        private final String id;
        private final boolean playable;
        Song(long pid, String id, boolean playable) {
            this.pid = pid;
            this.id = id;
            this.playable = playable;
        }
        public long getPersistentId() { return pid; }
        public String getSubscriptionStoreId() { return id; }
        public boolean isAvailable() { return playable; }
        public boolean isPlayableContent() { return playable; }
    }

    @Test public void usesPlayableCopyInEitherOrderAndRetainsPidOnlyTracks() throws Exception {
        Song available = new Song(1, "100", true);
        Song unavailable = new Song(2, "100", false);
        Song upload = new Song(-3, null, true);
        for (boolean reverse : List.of(false, true)) {
            SmartPlaylistLibrary index = new SmartPlaylistLibrary();
            AtomicBoolean stop = new AtomicBoolean();
            Map<Long, List<String>> sources = Map.of(
                    1L, index.keys(List.of(reverse ? available : unavailable, upload), false, stop),
                    2L, index.keys(List.of(reverse ? unavailable : available), false, stop),
                    3L, index.keys(List.of(unavailable), true, stop));
            for (boolean all : List.of(false, true)) {
                SmartPlaylist rule = new SmartPlaylist("id", "Mix", all, List.of(1L, 2L), List.of());
                List<SmartPlaylistLibrary.Track> tracks = index.resolve(rule, List.of(), sources);
                assertEquals(all ? 1 : 2, tracks.size());
                assertSame(available, tracks.get(0).song);
            }
            SmartPlaylist exclude = new SmartPlaylist("id", "Mix", false, List.of(1L, 2L), List.of(3L));
            List<SmartPlaylistLibrary.Track> filtered = index.resolve(exclude, List.of(), sources);
            assertEquals(1, filtered.size());
            assertSame(upload, filtered.get(0).song);
        }
    }

    private List<SmartPlaylistLibrary.Track> mix() throws Exception {
        SmartPlaylistLibrary index = new SmartPlaylistLibrary();
        List<String> keys = index.keys(List.of(new Song(1, "11", true), new Song(2, "22", false),
                new Song(3, null, true), new Song(4, "44", true)), false, new AtomicBoolean());
        return index.resolve(new SmartPlaylist("id", "Mix", false, List.of(1L), List.of()),
                List.of(), Map.of(1L, keys));
    }

    @Test public void queuesOnlyDisplayedSearchMatchesInDisplayOrder() throws Exception {
        var tracks = mix();
        var queue = new SmartPlaylistQueue(tracks, List.of("44", "missing", "pid:3", "44"), null);
        assertEquals(List.of(tracks.get(3).song, tracks.get(2).song), queue.songs);
        assertEquals(0, queue.start);
    }

    @Test public void startsAtTappedSongAfterSkippingUnavailableSearchMatches() throws Exception {
        var tracks = mix();
        var search = List.of("22", "pid:3", "11");
        assertEquals(1, new SmartPlaylistQueue(tracks, search, "11").start);
        assertEquals(-1, new SmartPlaylistQueue(tracks, search, "44").start);
        assertEquals(-1, new SmartPlaylistQueue(tracks, search, "22").start);
    }

    @Test public void emptySearchNeverFallsBackToUnfilteredPlayback() throws Exception {
        var tracks = mix();
        var empty = new SmartPlaylistQueue(tracks, List.of(), null);
        assertTrue(empty.songs.isEmpty());
        assertEquals(-1, empty.start);
        var full = new SmartPlaylistQueue(tracks, null, "44");
        assertEquals(3, full.songs.size());
        assertEquals(2, full.start);
    }

    public interface Source {
        int getItemCount();
        boolean isGroupedCollectionItemDataSource();
        Object getItemAtIndex(int i);
    }

    public static final class Builder {
        final List<Object> items = new ArrayList<>();
        int shuffle = -1, global = -1, start = -2;
        boolean released;

        public void dataSource(Source source, Object selected) {
            assertFalse(source.isGroupedCollectionItemDataSource());
            for (int i = 0; i < source.getItemCount(); i++) {
                Object item = source.getItemAtIndex(i);
                if (item instanceof Song) items.add(item);
            }
        }
        public void globalShuffleMode(int mode) { global = mode; }
        public void shuffleMode(int mode) { shuffle = mode; }
        public void startItemIndex(int index) { start = index; }
        public Builder build() { return this; }
        public int getItemCount() { return items.size(); }
        public void release(boolean clear) { released = true; }
    }

    @Test public void passesTheWholeQueueAndUsesNativeShuffleWithoutPinningTheFirstSong() throws Exception {
        List<Object> songs = List.of(new Song(1, null, true), new Song(2, "12", true));
        for (boolean shuffle : List.of(false, true)) {
            Builder builder = new Builder();
            assertSame(builder, SmartPlaylistQueue.build(builder, songs, 1, shuffle));
            assertEquals(songs, builder.items);
            assertEquals(shuffle ? 1 : 0, builder.shuffle);
            assertEquals(builder.shuffle, builder.global);
            assertEquals(shuffle ? -1 : 1, builder.start);
        }
    }

    @Test public void rejectsAnInvalidStartOrTruncatedQueue() {
        Builder builder = new Builder();
        List<Object> songs = List.of(new Song(1, "12", true), "unsupported");
        assertThrows(IllegalArgumentException.class, () -> SmartPlaylistQueue.build(builder, songs, -1, false));
        assertThrows(IllegalStateException.class, () -> SmartPlaylistQueue.build(builder, songs, 1, false));
        assertTrue(builder.released);
    }
}
