package app.voidhack.extension.applemusic.smartplaylist;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Test;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistDraft.Row;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Field;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Limit;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Node;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Op;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Order;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Unit;

import static org.junit.Assert.*;

public class SmartPlaylistRulesTest {
    public static final class Song {
        private final long id;

        Song(long id) { this.id = id; }
        public long getPersistentId() { return id; }
        public String getSubscriptionStoreId() { return Long.toString(id); }
        public boolean isAvailable() { return true; }
        public boolean isPlayableContent() { return true; }
        public Date getDateAdded() { return new Date(1700000000000L + id * 1000); }
        public String getTitle() { return "Track " + id; }
        public String getArtistName() { return id % 2 == 0 ? "Luna" : "May"; }
        public String getReleaseYear() { return "2021"; }
        public long getPlayCount() { return id; }
        public long getPlaybackDuration() { return 120L; }
        public int getLikeState() { return id % 3 == 0 ? 2 : 0; }
    }

    private final SmartPlaylistLibrary index = new SmartPlaylistLibrary();

    public static final class Item {
        public int get32BitNumericProperty(int property) {
            assertEquals(209, property);
            return 2024;
        }
    }

    @Test public void readsOnlyRequestedNativeFieldsAndPrefersTrackYear() throws Exception {
        assertNull(index.metadataReader(Set.of(Field.TITLE, Field.PLAYS)));
        Song song = new Song(1);
        index.metadataReader(Set.of(Field.YEAR)).accept(song, new Item());
        index.keys(List.of(song, new Song(2)), false, new AtomicBoolean());
        assertEquals(2024L, index.value("1", Field.YEAR));
        assertEquals(2021L, index.value("2", Field.YEAR));
    }

    @Test public void changingDateOperatorsResetsIncompatibleValuesAndRetainsTheRange() {
        Row added = new Row(Field.ADDED);
        assertEquals(Op.IN_LAST, added.op);
        assertEquals("DAYS", added.upper);
        added.setOp(Op.BETWEEN);
        assertEquals(added.value, added.upper);
        added.value = "2025-12-28";
        added.upper = "2026-01-04";
        Row restored = new Row(added.build(Set.of()));
        assertEquals(added.value, restored.value);
        assertEquals(added.upper, restored.upper);
        restored.setOp(Op.NOT_IN_LAST);
        assertEquals("30", restored.value);
        assertEquals("DAYS", restored.upper);
        restored.setField(Field.PLAYED);
        restored.setOp(Op.EMPTY);
        assertFalse(restored.needsValue());
        assertEquals(Op.EMPTY, restored.build(Set.of()).op);
    }

    @Test public void playlistHelpDistinguishesUnionsFromExclusionsAtEachGroupLevel() {
        Row root = new Row(true);
        Row group = new Row(false);
        group.children.add(new Row(SmartPlaylist.playlist(1, false)));
        group.children.add(new Row(SmartPlaylist.playlist(2, false)));
        root.children.add(group);
        assertTrue(root.hasPlaylist());
        assertEquals("union_hint", group.playlistHint());
        group.all = true;
        assertEquals("intersection_hint", group.playlistHint());
        root.children.add(new Row(SmartPlaylist.playlist(3, true)));
        assertEquals("exclude_hint", root.playlistHint());
        root.all = false;
        assertEquals("any_exclusion_hint", root.playlistHint());
    }

    private List<String> keys(int first, int last) throws Exception {
        List<Object> songs = new ArrayList<>();
        for (int i = first; i <= last; i++) songs.add(new Song(i));
        return index.keys(songs, false, new AtomicBoolean());
    }

    private static SmartPlaylist stored(SmartPlaylist list) {
        return SmartPlaylist.decode(SmartPlaylist.encode(List.of(list))).get(0);
    }

    @Test public void fourMixesChooseNewest25OnceInDisplayAndQueueOrder() throws Exception {
        SmartPlaylistDraft draft = new SmartPlaylistDraft(null);
        draft.name = "Made For Me";
        for (long id = 1; id <= 4; id++) draft.root.children.add(new Row(SmartPlaylist.playlist(id, false)));
        draft.limited = true;
        SmartPlaylist rule = stored(draft.build(Set.of(1L, 2L, 3L, 4L)));
        assertNull(rule.snapshot);
        assertFalse(SmartPlaylist.needsLibrary(rule.filter()));
        var tracks = index.resolve(rule, List.of(), Map.of(1L, keys(1, 9), 2L, keys(8, 18),
                3L, keys(17, 27), 4L, keys(26, 36)));
        var queue = new SmartPlaylistQueue(tracks, null, "33");
        assertEquals(3, queue.start);
        assertEquals(25, tracks.size());
        assertEquals(25, queue.songs.size());
        for (int i = 0; i < 25; i++) assertEquals(36 - i, ((Song) queue.songs.get(i)).id);
    }

    @Test public void editingOldUnionAndExclusionPreservesLogicAndIdentity() throws Exception {
        SmartPlaylist old = new SmartPlaylist("identity", "Old", false, List.of(1L, -2L), List.of(3L));
        var sources = Map.of(1L, keys(1, 3), -2L, keys(3, 6), 3L, keys(2, 4));
        var draft = new SmartPlaylistDraft(stored(old));
        assertTrue(draft.root.all);
        assertFalse(draft.root.children.get(0).all);
        SmartPlaylist migrated = stored(draft.build(sources.keySet()));
        assertEquals(old.itemId(), migrated.itemId());
        assertEquals(index.resolve(old, List.of(), sources), index.resolve(migrated, List.of(), sources));
        assertEquals(3, index.resolve(migrated, List.of(), sources).size());
        assertFalse(SmartPlaylist.needsLibrary(migrated.filter()));
        assertThrows(IllegalArgumentException.class, () -> draft.build(Set.of(1L, 3L)));
    }

    @Test public void mixedOrScansLibraryWhileNestedAndFiltersPositiveSources() throws Exception {
        Node artist = new Node(Field.ARTIST, Op.IS, "luna", "");
        Node group = new Node(false, List.of(SmartPlaylist.playlist(1, false), artist));
        assertTrue(SmartPlaylist.needsLibrary(group));
        Node all = new Node(true, List.of(group, new Node(Field.FAVORITE, Op.IS, "true", ""),
                new Node(Field.YEAR, Op.BETWEEN, "2019", "2023")));
        var rule = stored(new SmartPlaylist("id", "Mix", all, true, new Limit(4, Unit.MINUTES, Order.MOST_PLAYED), null));
        var tracks = index.resolve(rule, keys(4, 11), Map.of(1L, keys(1, 3)));
        assertEquals(List.of("6", "3"), List.of(tracks.get(0).key, tracks.get(1).key));
    }

    @Test public void snapshotIgnoresChangedRulesAndDoesNotAppendNewSongs() throws Exception {
        keys(1, 4);
        for (var snapshot : List.of(List.of("3", "99", "2"), Collections.<String>emptyList())) {
            SmartPlaylist fixed = stored(new SmartPlaylist("fixed", "Fixed",
                    new Node(true, List.of(SmartPlaylist.playlist(7L, false))), true, null, snapshot));
            assertEquals(snapshot, fixed.snapshot);
            var tracks = index.resolve(fixed, keys(1, 5), Map.of());
            assertEquals(snapshot.isEmpty() ? 0 : 2, tracks.size());
            if (!tracks.isEmpty()) assertEquals("3", tracks.get(0).key);
        }
    }

    @Test public void matchingCanBeTurnedOffWithoutErasingSavedRules() throws Exception {
        var draft = new SmartPlaylistDraft(new SmartPlaylist("id", "Mix", false, List.of(1L), List.of()));
        draft.enabled = false;
        SmartPlaylist rule = stored(draft.build(Set.of()));
        assertNull(rule.filter());
        assertTrue(SmartPlaylist.needsLibrary(rule.filter()));
        assertEquals(4, index.resolve(rule, keys(1, 4), Map.of()).size());
        assertEquals("1", new SmartPlaylistDraft(rule).root.children.get(0).value);
    }

    @Test public void rejectsInvalidLimitsAndUnrecognizedRulesRatherThanPlayingEverything() {
        var draft = new SmartPlaylistDraft(new SmartPlaylist("id", "Mix", true, List.of(-8L), List.of()));
        draft.limited = true;
        draft.amount = "0";
        assertThrows(IllegalArgumentException.class, () -> draft.build(Set.of(-8L)));
        draft.amount = "12";
        String json = SmartPlaylist.encode(List.of(draft.build(Set.of(-8L))));
        for (String invalid : List.of(json.replace("PLAYLIST", "MISSING"), json.replace("NEWEST", "INVALID"),
                json.replace("\"amount\":12", "\"amount\":0.5"), json.replace("\"version\":2", "\"version\":3"))) {
            assertNotEquals(json, invalid);
            assertThrows(IllegalArgumentException.class, () -> SmartPlaylist.decode(invalid));
        }
    }
}
