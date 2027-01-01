package app.voidhack.extension.applemusic.smartplaylist;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.CoverStyle;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.DisplaySort;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.SortField;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Field;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Limit;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Order;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Unit;

import static org.junit.Assert.*;

public class SmartPlaylistSortTest {
    private static final List<String> COLORS = List.of("#F5F5F5", "#FF33BF", "#FA233B", "#990006");
    private static final DisplaySort DEFAULT = new DisplaySort(SortField.ORDER, true);

    @Test public void togglesDirectionAndResetsToEachFieldsDefault() {
        assertTrue(DEFAULT.isDefault());
        assertNull(SortField.ORDER.requiredMetadataField());
        for (SortField field : SortField.values()) {
            boolean ascending = List.of(SortField.ORDER, SortField.TITLE, SortField.ARTIST, SortField.ALBUM)
                    .contains(field);
            assertEquals(ascending, field.defaultAscending());
            DisplaySort sort = new DisplaySort(field, ascending);
            assertEquals(new DisplaySort(field, !ascending), sort.toggle(field));
            assertEquals(sort, sort.toggle(field).toggle(field));
            if (field != SortField.ORDER) assertEquals(sort, DEFAULT.toggle(field));
        }
        assertThrows(IllegalArgumentException.class, () -> new DisplaySort(null, true));
    }

    @Test public void playlistOrderAlwaysReturnsAnIndependentCopy() {
        List<String> base = List.of("2", "1", "3");
        List<String> copy = SmartPlaylist.sortTracks(base, null, null);
        assertNotSame(base, copy);
        assertEquals(base, copy);
        assertEquals(base, SmartPlaylist.sortTracks(base, DEFAULT, null));
        assertEquals(List.of("3", "1", "2"), SmartPlaylist.sortTracks(base, DEFAULT.toggle(SortField.ORDER), null));
    }

    private static void checkSort(SortField field, Field metadataField, Object low, Object high,
                                  Object tie, Object unknown) {
        Map<String, Object> values = Map.of("low", low, "high", high, "tie", tie, "unknown", unknown);
        List<String> base = List.of("high", "missing", "low", "unknown", "tie");
        List<String> reads = new ArrayList<>();
        SmartRules.Metadata metadata = new SmartRules.Metadata() {
            @Override public Object value(String key, Field requested) {
                assertEquals(metadataField, requested);
                reads.add(key);
                return values.get(key);
            }
            @Override public long bytes(String key) { throw new AssertionError(); }
        };
        assertEquals(List.of("low", "tie", "high", "missing", "unknown"),
                SmartPlaylist.sortTracks(base, new DisplaySort(field, true), metadata));
        assertEquals(base, reads);
        reads.clear();
        assertEquals(List.of("high", "low", "tie", "missing", "unknown"),
                SmartPlaylist.sortTracks(base, new DisplaySort(field, false), metadata));
        assertEquals(base, reads);
    }

    @Test public void textIsStableCaseInsensitiveAndMissingLastInEitherDirection() {
        checkSort(SortField.TITLE, Field.TITLE, "Ａ", "b", "a", "");
        checkSort(SortField.ARTIST, Field.ARTIST, " Alice ", "Bob", "ALICE", " ");
        checkSort(SortField.ALBUM, Field.ALBUM, "first", "second", "FIRST", "");
    }

    @Test public void numericSortUsesFullPrecisionAndKeepsZeroPlays() {
        checkSort(SortField.RELEASE_DATE, Field.YEAR, 2000, 2020, 2000L, 0);
        checkSort(SortField.DATE_ADDED, Field.ADDED, Long.MAX_VALUE - 1, Long.MAX_VALUE, Long.MAX_VALUE - 1, -1);
        checkSort(SortField.PLAY_COUNT, Field.PLAYS, 0L, 1, 0, -1);
    }

    @Test public void editingAndFreezingALegacyMixPreservesDisplayOptionsAndExclusions() throws Exception {
        SmartPlaylist old = new SmartPlaylist("mix", "Mix", false, List.of(1L, 2L), List.of(-3L));
        DisplaySort sort = DEFAULT.toggle(SortField.RELEASE_DATE);
        CoverStyle cover = new CoverStyle(9, COLORS);
        SmartPlaylist list = old.withPinned(true).withSort(sort).withCover(cover);
        SmartPlaylistDraft draft = new SmartPlaylistDraft(list);
        draft.name = "Renamed";
        SmartPlaylist frozen = draft.build(Set.of(1L, 2L, -3L)).withSnapshot(List.of("2", "1"));
        assertEquals(SmartPlaylist.encode(List.of(frozen)),
                SmartPlaylist.encode(List.of(draft.build(Set.of(1L, 2L, -3L), frozen.snapshot))));
        String json = SmartPlaylist.encode(List.of(frozen));
        SmartPlaylist saved = SmartPlaylist.decode(json).get(0);
        assertEquals(2, new JSONArray(json).getJSONObject(0).getInt("version"));
        assertEquals("Renamed", saved.name);
        assertEquals(cover, saved.cover);
        assertEquals(sort, saved.sort);
        assertTrue(saved.pinned);
        assertEquals(List.of("2", "1"), saved.snapshot);
        assertEquals(Set.of(1L, 2L, -3L), saved.referencedPlaylistPids());
        assertTrue(saved.root.all);
        assertFalse(saved.root.children.get(0).all);
        assertEquals(SmartRules.Op.IS_NOT, saved.root.children.get(1).op);
        assertEquals(Set.of(Field.YEAR), SmartPlaylistLibrary.requiredFields(saved));
        SmartPlaylist cleared = saved.withSort(DEFAULT).withCover(null).withPinned(false);
        assertNull(cleared.sort);
        JSONObject row = SmartPlaylist.encodeRows(List.of(cleared)).getJSONObject(0);
        for (String key : List.of("sort", "cover", "pinned")) assertFalse(row.has(key));
    }

    @Test public void coverNormalizesAndDefensivelyCopiesItsPalette() {
        List<String> input = new ArrayList<>(COLORS);
        input.set(0, "#f5f5f5");
        CoverStyle cover = new CoverStyle(1, input);
        input.clear();
        assertEquals(COLORS, cover.colors);
        assertThrows(UnsupportedOperationException.class, () -> cover.colors.clear());
        for (int id : List.of(0, 10)) assertThrows(IllegalArgumentException.class, () -> new CoverStyle(id, COLORS));
        assertThrows(IllegalArgumentException.class, () -> new CoverStyle(1, null));
        assertThrows(IllegalArgumentException.class, () -> new CoverStyle(1, input));
        for (String value : List.of("#FFF", "FFFFFF", "#FF00GG", "#12345678")) {
            assertThrows(IllegalArgumentException.class, () -> new CoverStyle(1, List.of(value, value, value, value)));
        }
    }

    @Test public void invalidDisplaySettingsAreNeverSilentlyCoerced() throws Exception {
        JSONObject row = SmartPlaylist.encodeRows(List.of(
                new SmartPlaylist("id", "Mix", null, false, null, null))).getJSONObject(0);
        for (String key : List.of("sort", "pinned", "cover")) {
            for (Object bad : List.of(JSONObject.NULL, 1, "true", new JSONArray(), new JSONObject())) {
                row.put(key, bad);
                assertThrows(IllegalArgumentException.class, () -> SmartPlaylist.decode("[" + row + "]"));
            }
            row.remove(key);
        }
        for (Object field : List.of("UNKNOWN", 2, JSONObject.NULL)) {
            row.put("sort", new JSONObject().put("field", field).put("ascending", true));
            assertThrows(IllegalArgumentException.class, () -> SmartPlaylist.decode("[" + row + "]"));
        }
        row.put("sort", new JSONObject().put("field", "TITLE").put("ascending", "true"));
        assertThrows(IllegalArgumentException.class, () -> SmartPlaylist.decode("[" + row + "]"));
        row.remove("sort");
        for (Object expression : List.of(-1, 10, 1.5, "3", JSONObject.NULL)) {
            row.put("cover", new JSONObject().put("expression", expression).put("colors", new JSONArray(COLORS)));
            assertThrows(IllegalArgumentException.class, () -> SmartPlaylist.decode("[" + row + "]"));
        }
        for (Object bad : List.of(123, "#FFF", JSONObject.NULL)) {
            row.put("cover", new JSONObject().put("expression", 1).put("colors", new JSONArray(COLORS).put(2, bad)));
            assertThrows(IllegalArgumentException.class, () -> SmartPlaylist.decode("[" + row + "]"));
        }
    }

    @Test public void sortFollowsLimitAndSnapshotSkipsMissingSongsBeforeMetadataLookup() throws Exception {
        SmartPlaylistLibrary index = new SmartPlaylistLibrary();
        List<String> keys = index.keys(List.of(new SmartPlaylistRulesTest.Song(1), new SmartPlaylistRulesTest.Song(2),
                new SmartPlaylistRulesTest.Song(3)), false, new AtomicBoolean());
        SmartPlaylist rule = new SmartPlaylist("mix", "Mix", null, false,
                new Limit(2, Unit.ITEMS, Order.MOST_PLAYED), null).withSort(DEFAULT.toggle(SortField.TITLE));
        assertEquals(Set.of(Field.TITLE, Field.PLAYS), SmartPlaylistLibrary.requiredFields(rule));
        assertEquals(List.of("2", "3"), ids(index.resolve(rule, keys, Map.of())));
        List<String> order = ids(index.resolve(rule, keys, Map.of(), 0L, false));
        assertEquals(List.of("3", "2"), order);
        SmartPlaylist frozen = rule.withSnapshot(List.of("3", "missing", "2"));
        assertEquals(Set.of(Field.TITLE), SmartPlaylistLibrary.requiredFields(frozen));
        assertEquals(List.of("2", "3"), ids(index.resolve(frozen, keys, Map.of())));
        assertEquals(order, ids(index.resolve(frozen.withSort(null), keys, Map.of())));
    }

    private static List<String> ids(List<SmartPlaylistLibrary.Track> tracks) {
        return tracks.stream().map(track -> track.key).collect(Collectors.toList());
    }
}
