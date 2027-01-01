package app.voidhack.extension.applemusic.smartplaylist;

import org.junit.Test;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistExample.Mode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class SmartPlaylistTest {
    @Test public void nativeRowUsesAnUnambiguousIdAndEscapesHtmlOnlyForDisplay() {
        SmartPlaylist rule = new SmartPlaylist("a-b", "Rock & Roll <3 > \"A's\" &amp;", false, List.of(1L), List.of());
        assertEquals("voidhack_smart:a-b", rule.itemId());
        assertEquals(rule.id, SmartPlaylist.ruleId(rule.itemId()));
        assertEquals(null, SmartPlaylist.ruleId("1234"));
        assertEquals(null, SmartPlaylist.ruleId("voidhack_smart:"));
        assertEquals(null, SmartPlaylist.ruleId(null));
        assertEquals("Rock &amp; Roll &lt;3 &gt; &quot;A&#39;s&quot; &amp;amp;", rule.htmlTitle());
        assertEquals(rule.name, SmartPlaylist.decode(SmartPlaylist.encode(List.of(rule))).get(0).name);
    }

    @Test public void searchMatchesTheLiteralTitleIgnoringCase() {
        SmartPlaylist rule = new SmartPlaylist("id", "MIX <朝> & Rain", false, List.of(1L), List.of());
        assertTrue(rule.matches(null));
        assertTrue(rule.matches("  "));
        assertTrue(rule.matches("  mix <朝> "));
        assertTrue(rule.matches("& RAIn"));
        assertFalse(rule.matches("amp;"));
        assertFalse(rule.matches("id"));
    }

    @Test public void nativeSubtitleDescribesTheRuleWithoutReadingSongs() {
        Map<String, String> strings = Map.of("subtitle", "Smart Playlist · %1$s", "any_count", "Combine %1$d",
                "all_count", "Shared by %1$d", "excluded_count", "Exclude %1$d",
                "with_exclusions", "%1$s · Exclude %2$d");
        SmartPlaylistExample.Labels labels = (key, args) -> String.format(java.util.Locale.ROOT, strings.get(key), args);
        assertEquals("Smart Playlist · Combine 2",
                new SmartPlaylist("id", "A", false, List.of(1L, 2L), List.of()).subtitle(labels));
        assertEquals("Smart Playlist · Shared by 2 · Exclude 1",
                new SmartPlaylist("id", "A", true, List.of(1L, 2L), List.of(3L)).subtitle(labels));
        assertEquals("Smart Playlist · Exclude 2",
                new SmartPlaylist("id", "A", true, List.of(), List.of(1L, 2L)).subtitle(labels));
    }

    @Test public void exampleShowsWhichNamedSongsSurviveEachRule() {
        SmartPlaylistExample example = new SmartPlaylistExample(key -> "separator".equals(key) ? " · " : key);
        assertEquals(List.of("walk", "breeze", "home"), example.commute);
        assertEquals(List.of("breeze", "home", "stars"), example.weekend);
        assertEquals(List.of("walk", "breeze", "home", "stars"), example.result(Mode.COMBINE, false));
        assertEquals("breeze · home", example.titles(example.result(Mode.SHARED, false)));
        assertEquals(List.of("breeze"), example.result(Mode.SHARED, true));
        assertEquals(List.of("walk", "breeze", "stars"), example.result(Mode.COMBINE, true));
        assertEquals(List.of("home"), example.later);
        for (boolean toggle : List.of(false, true)) {
            assertEquals(List.of("walk", "breeze", "stars", "rain"), example.result(Mode.EXCLUDE_ONLY, toggle));
        }
    }

    @Test public void editorUsesWholeLibraryOnlyWhenThereAreOnlyExclusions() {
        for (boolean shared : List.of(false, true)) {
            Mode normal = shared ? Mode.SHARED : Mode.COMBINE;
            assertEquals(normal, Mode.selected(shared, false, false));
            assertEquals(normal, Mode.selected(shared, true, false));
            assertEquals(normal, Mode.selected(shared, true, true));
            assertEquals(Mode.EXCLUDE_ONLY, Mode.selected(shared, false, true));
        }
    }

    @Test public void summaryNamesSelectedSourcesAndHandlesMissingOrManyPlaylists() {
        Map<Long, String> names = Map.of(1L, "Commute", 2L, "Weekend", 3L, "Later");
        Map<String, String> strings = Map.of("library", "Library", "one_source", "[%s]",
                "pair", "[%s] and [%s]", "many", "%d playlists", "summary_shared", "Shared by %s",
                "summary_combine", "All in %s", "summary_minus", "%s minus %s", "deleted_source", "Missing");
        SmartPlaylistExample.Labels format = (key, args) -> String.format(java.util.Locale.ROOT, strings.get(key), args);
        assertEquals("", SmartPlaylistExample.summary(format, false, List.of(), List.of(), names));
        assertEquals("Library minus [Later]", SmartPlaylistExample.summary(format, true, List.of(), List.of(3L), names));
        assertEquals("[Commute] minus 2 playlists",
                SmartPlaylistExample.summary(format, false, List.of(1L), List.of(2L, 3L), names));
        assertEquals("All in [Weekend] and [Commute] minus [Later]",
                SmartPlaylistExample.summary(format, false, List.of(2L, 1L), List.of(3L), names));
        assertEquals("Shared by [Commute] and [Missing]",
                SmartPlaylistExample.summary(format, true, List.of(1L, 4L), List.of(), names));
        assertEquals("Shared by 3 playlists",
                SmartPlaylistExample.summary(format, true, List.of(1L, 2L, 3L), List.of(), names));
    }

    @Test public void mixesPlaylistsInOrderAndReevaluatesMembershipWithoutChangingSources() {
        SmartPlaylist mix = new SmartPlaylist("mix", "Mix", false, List.of(2L, 1L), List.of());
        List<String> first = new ArrayList<>(List.of("b1", "a1", "b2"));
        Map<Long, List<String>> sources = Map.of(1L, List.of("a2", "c1"), 2L, first);

        assertEquals(List.of("b1", "a1", "c1"), mix.resolve(List.of("other"), sources, s -> s.substring(0, 1)));
        assertEquals(List.of("b1", "a1", "b2"), first);
        first.remove(0);
        first.add("d1");
        assertEquals(List.of("a1", "b2", "d1", "c1"), mix.resolve(List.of(), sources, s -> s.substring(0, 1)));
        Collections.reverse(first);
        assertEquals(List.of("d1", "b2", "a1", "c1"), mix.resolve(List.of(), sources, s -> s.substring(0, 1)));
    }

    @Test public void exclusionOnlyStartsWithCurrentLibraryAndSubtractsEveryBucket() {
        List<String> library = List.of("a", "b", "a", "d", "c", "e");
        List<String> toCheckOut = new ArrayList<>(List.of("b", "f"));
        Map<Long, List<String>> sources = Map.of(1L, toCheckOut, 2L, List.of("c", "b"));
        for (boolean matchAll : List.of(false, true)) {
            SmartPlaylist rule = new SmartPlaylist("play", "Play", matchAll, List.of(), List.of(1L, 2L));
            assertEquals(List.of("a", "d", "e"), rule.resolve(library, sources, s -> s));
            toCheckOut.add("d");
            assertEquals(List.of("a", "e"), rule.resolve(library, sources, s -> s));
            toCheckOut.remove("d");
        }
    }

    @Test public void matchesByKeyAcrossAllSourcesAndExcludesInBothModes() {
        Map<Long, List<String>> sources = Map.of(
                1L, List.of("b1", "a1", "c1", "d1"),
                2L, List.of("a2", "b2", "d2", "e2", "e2"),
                3L, List.of("d3", "b3", "a3", "c3"),
                4L, List.of("a4", "e4"));
        List<Long> included = List.of(1L, 2L, 3L);
        SmartPlaylist all = new SmartPlaylist("all", "All", true, included, List.of(4L));
        SmartPlaylist any = new SmartPlaylist("any", "Any", false, included, List.of(4L));
        assertEquals(List.of("b1", "d1"), all.resolve(List.of(), sources, s -> s.substring(0, 1)));
        assertEquals(List.of("b1", "c1", "d1"), any.resolve(List.of(), sources, s -> s.substring(0, 1)));
    }

    @Test public void distinguishesEmptySourcesFromMissingOnesEvenAfterEmptyIntersection() {
        SmartPlaylist mix = new SmartPlaylist("id", "Mix", true, List.of(1L, 2L), List.of(3L));
        List<String> library = List.of("a");
        assertTrue(mix.resolve(library, Map.of(1L, List.of(), 2L, library, 3L, List.of()), s -> s).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> mix.resolve(library, Map.of(1L, List.of(), 3L, library), s -> s));
        assertThrows(IllegalArgumentException.class,
                () -> mix.resolve(library, Map.of(1L, List.of(), 2L, library), s -> s));
        SmartPlaylist minus = new SmartPlaylist("lib", "Library", false, List.of(), List.of(3L));
        assertThrows(IllegalArgumentException.class, () -> minus.resolve(library, Map.of(), s -> s));
        assertThrows(IllegalArgumentException.class, () -> minus.resolve(library, Map.of(3L, library), s -> ""));
    }

    @Test public void rulesOwnTheirSourceOrderAndRejectInvalidSelections() {
        List<Long> ids = new ArrayList<>(List.of(2L, 1L));
        SmartPlaylist mix = new SmartPlaylist("mix", "Mix", false, ids, List.of(-1L));
        ids.clear();
        assertEquals(List.of(2L, 1L), mix.included);
        assertThrows(UnsupportedOperationException.class, () -> mix.excluded.clear());
        assertThrows(IllegalArgumentException.class, () -> new SmartPlaylist("a", "  ", false, ids, List.of(1L)));
        assertThrows(IllegalArgumentException.class, () -> new SmartPlaylist("", "b", false, ids, List.of(1L)));
        assertThrows(IllegalArgumentException.class, () -> new SmartPlaylist("a", "b", true, ids, ids));
        assertThrows(IllegalArgumentException.class, () -> new SmartPlaylist("a", "b", true, List.of(0L), ids));
        assertThrows(IllegalArgumentException.class, () -> new SmartPlaylist("a", "b", true, List.of(1L, 1L), ids));
        assertThrows(IllegalArgumentException.class, () -> new SmartPlaylist("a", "b", true, ids, List.of(1L, 1L)));
        assertThrows(IllegalArgumentException.class, () -> new SmartPlaylist("a", "b", true, List.of(1L), List.of(1L)));
    }

    @Test public void roundTripsOrderedRulesAndSignedPersistentIdsExactly() {
        assertEquals("[]", SmartPlaylist.encode(List.of()));
        assertTrue(SmartPlaylist.decode("[]").isEmpty());
        SmartPlaylist mix = new SmartPlaylist("mix", "曲 \"A\"\nB", true,
                List.of(Long.MAX_VALUE, -9007199254740993L), List.of(Long.MIN_VALUE));
        SmartPlaylist minus = new SmartPlaylist("lib", "Library", false, List.of(), List.of(1L));
        List<SmartPlaylist> rules = SmartPlaylist.decode(SmartPlaylist.encode(List.of(mix, minus)));
        assertEquals(2, rules.size());
        assertEquals(mix.id, rules.get(0).id);
        assertEquals(mix.name, rules.get(0).name);
        assertTrue(rules.get(0).matchAll);
        assertEquals(mix.included, rules.get(0).included);
        assertEquals(mix.excluded, rules.get(0).excluded);
        assertEquals(minus.id, rules.get(1).id);
        assertFalse(rules.get(1).matchAll);
        assertTrue(rules.get(1).included.isEmpty());
        assertEquals(minus.excluded, rules.get(1).excluded);
        assertThrows(IllegalArgumentException.class, () -> SmartPlaylist.encode(List.of(mix, mix)));
    }

    @Test public void rejectsMalformedRulesWithoutSilentlyDroppingConditions() {
        String row = "{\"id\":\"mix\",\"name\":\"Mix\",\"matchAll\":true,\"included\":[1],\"excluded\":[2]}";
        String json = "[" + row + "]";
        for (String invalid : List.of("{", "{}", "[{}]", "[] trailing", "[" + row + "," + row + "]",
                json.replace("true", "\"false\""), json.replace("\"Mix\"", "123"),
                json.replace("\"excluded\"", "\"other\""), json.replace("[2]", "null"),
                json.replace("[2]", "[1]"), json.replace("[2]", "[0]"), json.replace("[2]", "[2.5]"),
                json.replace("[2]", "[9223372036854775808]"), json.replace("[2]", "[null]"))) {
            assertThrows(invalid, IllegalArgumentException.class, () -> SmartPlaylist.decode(invalid));
        }
    }
}
