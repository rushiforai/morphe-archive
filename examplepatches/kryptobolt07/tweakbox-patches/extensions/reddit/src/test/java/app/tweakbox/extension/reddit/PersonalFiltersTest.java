package app.tweakbox.extension.reddit;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

public class PersonalFiltersTest {
    private static final String PANE = PersonalSearch.SAVED;
    private static final long NOW = System.currentTimeMillis() / 1000L;

    private static ListRecord row(String id, String kind, String sub, String author, long seconds, boolean adult) {
        return new ListRecord(id, "t3_x", "Travel", author, sub, kind, "test", seconds, adult);
    }

    private static PersonalFilters.Bar shown(JSONArray bar) throws Exception {
        return PersonalFilters.barOf(bar.getJSONObject(2).getJSONArray("behaviors").getJSONObject(0).getString("id"));
    }

    @Test public void dropdownActionsRoundTripAndDoNotSendListMembersAsOptions() throws Exception {
        PersonalFilters filters = new PersonalFilters();
        PersonalFilters.Choices choices = new PersonalFilters.Choices();
        choices.add("Trips", "Sam");
        JSONObject nav = new JSONObject().put("behaviors", new JSONArray().put(new JSONObject()
                .put("pane", PANE).put("telemetry", new JSONObject())));
        PersonalFilters.Selection all = filters.read(PANE, null);
        JSONArray bar = filters.bar(nav, all, choices);
        assertEquals(4, bar.length());
        JSONArray actions = bar.getJSONObject(2).getJSONArray("behaviors");
        JSONArray options = actions.getJSONObject(1).getJSONArray("filters");
        assertFalse(options.toString().contains("Trips"));
        PersonalFilters.Selection scoped = filters.read(PANE, options);
        assertEquals(Collections.singleton("Trips"), scoped.communities);
        assertTrue(filters.read(PersonalSearch.HIDDEN, options).communities.isEmpty());
        assertTrue(new PersonalFilters().read(PANE, options).communities.isEmpty());
        JSONArray updated = filters.bar(nav, scoped, choices);
        assertTrue(updated.getJSONObject(2).getJSONObject("presentation").getJSONArray("options")
                .getJSONObject(1).getBoolean("isSelected"));
        assertTrue(filters.read(PANE, updated.getJSONObject(2).getJSONArray("behaviors")
                .getJSONObject(0).getJSONArray("filters")).communities.isEmpty());
        assertEquals(Collections.singleton("Trips"), filters.read(PANE, updated.getJSONObject(3).getJSONArray("behaviors")
                .getJSONObject(1).getJSONArray("filters")).communities);
    }

    @Test public void severalNamesApplyThroughTheFirstChoiceAndKeepTheOtherFilters() throws Exception {
        PersonalFilters filters = new PersonalFilters();
        assertNull(PersonalFilters.barOf(PersonalFilters.OPTION + "2_none_0"));
        PersonalFilters.Choices choices = new PersonalFilters.Choices();
        choices.add("Trips", "Sam");
        choices.add("Cats", "Ana");
        choices.add("Dogs", "Ana");
        JSONObject nav = new JSONObject().put("behaviors", new JSONArray().put(new JSONObject()
                .put("pane", PANE).put("telemetry", new JSONObject())));
        JSONArray bar = filters.bar(nav, filters.read(PANE, null).change(1, "week"), choices);
        PersonalFilters.Bar shown = shown(bar);
        assertFalse(shown.open);
        assertTrue(shown.chosen(PersonalFilters.COMMUNITY_AXIS).isEmpty());
        assertTrue(shown.prepare(PersonalFilters.COMMUNITY_AXIS, Arrays.asList("cats", "Trips")));
        PersonalFilters.Selection two = filters.read(PANE, bar.getJSONObject(2).getJSONArray("behaviors")
                .getJSONObject(0).getJSONArray("filters"));
        assertEquals("week", two.range);
        assertEquals(2, two.communities.size());
        assertTrue(two.matches(row("t3_a", "IMAGE", "Cats", "Ana", NOW, false)));
        assertFalse(two.matches(row("t3_b", "IMAGE", "Dogs", "Ana", NOW, false)));

        bar = filters.bar(nav, two, choices);
        assertEquals("2 subreddits", bar.getJSONObject(2).getJSONObject("presentation").getString("buttonText"));
        // A row of dropdowns drawn earlier still stands for its own search.
        assertTrue(shown.chosen(PersonalFilters.COMMUNITY_AXIS).isEmpty());
        assertEquals(2, shown(bar).chosen(PersonalFilters.COMMUNITY_AXIS).size());
        assertTrue(shown(bar).prepare(PersonalFilters.AUTHOR_AXIS, Arrays.asList("Ana")));
        PersonalFilters.Selection both = filters.read(PANE, bar.getJSONObject(3).getJSONArray("behaviors")
                .getJSONObject(0).getJSONArray("filters"));
        assertFalse(both.matches(row("t3_c", "IMAGE", "Trips", "Sam", NOW, false)));
        assertEquals("u/Ana", filters.bar(nav, both, choices).getJSONObject(3).getJSONObject("presentation")
                .getString("buttonText"));
        assertTrue(shown(bar).prepare(PersonalFilters.COMMUNITY_AXIS, Collections.emptySet()));
    }

    @Test public void archiveIsLocalAndPublicRequestsDropOnlyThePrivateFilter() throws Exception {
        PersonalFilters.Selection all = new PersonalFilters().read(PANE, null);
        PersonalFilters.Selection archive = all.change(4, "archive");
        JSONObject archived = new JSONObject().put("tbx_archived", true);
        assertTrue(archive.archiveOnly());
        assertTrue(archive.matchesSource(archived));
        assertFalse(archive.matchesSource(new JSONObject()));
        assertFalse(all.change(4, "reddit").matchesSource(archived));
        assertFalse(archive.change(4, "").active());
        JSONArray filters = new JSONArray().put(new JSONObject().put("key", "author_names"))
                .put(new JSONObject().put("key", PersonalFilters.OPTION));
        JSONObject payload = new JSONObject().put("variables", new JSONObject().put("filters", filters));
        assertTrue(PersonalFilters.strip(payload));
        assertEquals(1, filters.length());
        assertEquals("author_names", filters.getJSONObject(0).getString("key"));
        assertFalse(PersonalFilters.strip(payload));
    }

    @Test public void privateFiltersPrecedeOffsetAndExcludeIneligibleRows() {
        String owner = "fixture", list = PersonalLists.SAVED;
        PersonalSessionStore.bind(owner);
        try {
            List<ListRecord> rows = Arrays.asList(
                    row("t1_a", "COMMENT", "Trips", "Sam", NOW, false),
                    row("t3_a", "IMAGE", "Trips", "Sam", NOW, false),
                    row("t3_b", "IMAGE", "Trips", "Other", NOW, false),
                    row("t3_c", "IMAGE", "Cats", "Sam", NOW, false),
                    row("t3_d", "IMAGE", "Trips", "Sam", 12, false),
                    row("t3_e", "IMAGE", "Trips", "Sam", NOW, true),
                    row("t3_f", "IMAGE", "Trips", "Sam", NOW, false));
            PersonalSessionStore.store(owner, list, rows, true);
            PersonalFilters.Selection images = new PersonalFilters.Selection(PANE, "IMAGE", "week",
                    Collections.singleton("trips"), Collections.singleton("sam"));
            assertTrue(images.wants(false));
            assertFalse(images.wants(true));
            PersonalFilters.Selection comments = images.change(0, "COMMENT");
            assertTrue(comments.wants(true));
            assertFalse(comments.wants(false));
            assertTrue(comments.matches(rows.get(0)));
            assertFalse(images.change(0, "POST").matches(rows.get(0)));
            assertTrue(images.change(0, "POST").matches(rows.get(1)));
            PersonalFilters.Choices names = new PersonalFilters.Choices();
            List<ListRecord> result = PersonalSessionStore.matches(owner, list, new String[]{"travel"}, 1, 10, false, images, names);
            assertEquals(1, result.size());
            assertEquals("t3_f", result.get(0).id);
            assertTrue(names.subs.contains("Cats"));
            assertTrue(PersonalSessionStore.matches(owner, list, new String[]{"miss"}, 0, 10, false, images, null).isEmpty());
            assertTrue(PersonalSessionStore.matches("other", list, null, 0, 10, false, images, null).isEmpty());
        } finally { PersonalSessionStore.bind(null); }
    }
}
