package app.xfilter.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TopicFilterTest {

    private static String id(String name) {
        String id = TopicFilter.id(name);
        assertTrue("unknown topic " + name, id != null);
        return id;
    }

    private static Set<String> ids(String... names) {
        Set<String> out = new HashSet<>();
        for (String name : names) out.add(id(name));
        return out;
    }

    /** What the server makes of the sent ids: their expansions, joined. */
    private static Set<String> expanded(List<String> sent) {
        Set<String> out = new HashSet<>();
        for (String id : sent) out.addAll(TopicFilter.expand(id));
        return out;
    }

    @Test
    public void noSettingsKeepsThePickersIds() {
        assertNull(TopicFilter.idsFor(null, null));
        assertNull(TopicFilter.idsFor("", Collections.<String>emptySet()));
    }

    @Test
    public void onlyTopicSendsJustThatTopicAndWinsOverHidden() {
        assertEquals(Collections.singletonList(id("NBA")), TopicFilter.idsFor(id("NBA"), ids("Sports")));
    }

    @Test
    public void videoToggleIsKeptAsThePickerSetIt() {
        String v = TopicFilter.VIDEOS;
        // Picker unused (no ids in the bundle): videos on, as in the picker's default.
        assertEquals(Arrays.asList("1", v), TopicFilter.withVideoToggle(new ArrayList<>(Collections.singletonList("1")), null));
        assertEquals(Arrays.asList("1", v), TopicFilter.withVideoToggle(new ArrayList<>(Collections.singletonList("1")), Arrays.asList("2", v)));
        assertEquals(Collections.singletonList("1"), TopicFilter.withVideoToggle(new ArrayList<>(Collections.singletonList("1")), Collections.singletonList("2")));
    }

    @Test
    public void hiddenCategoryHidesItsSubtopics() {
        List<String> sent = TopicFilter.idsFor(null, ids("Sports"));
        Set<String> kept = expanded(sent);
        for (String sport : Arrays.asList("NBA", "Soccer", "Premier League", "Sports (general)", "Formula 1")) {
            assertFalse(sport, kept.contains(id(sport)));
        }
        assertTrue(kept.containsAll(ids("Politics", "AI", "Gaming", "Food", "Cats")));
        assertTrue("more than 6 ids, or the server serves only these topics", sent.size() > 6);
    }

    @Test
    public void hiddenSubtopicKeepsItsSiblings() {
        Set<String> kept = expanded(TopicFilter.idsFor(null, ids("NBA")));
        assertFalse(kept.contains(id("NBA")));
        assertTrue(kept.containsAll(ids("WNBA", "Soccer", "NFL", "Sports (general)", "Politics")));
        // Sending Basketball would bring NBA back, so Basketball-only posts are hidden too.
        assertFalse(kept.contains(id("Basketball")));
    }

    @Test
    public void hiddenTopicKeepsEverythingElseTheServerKnows() {
        Set<String> all = expanded(TopicFilter.idsFor(null, ids("Gaming")));
        all.add(id("Gaming"));
        Set<String> withPolitics = expanded(TopicFilter.idsFor(null, ids("Politics")));
        withPolitics.add(id("Politics"));
        assertEquals(all, withPolitics);
        assertFalse(expanded(TopicFilter.idsFor(null, ids("Politics"))).contains(id("Politics")));
    }
}
