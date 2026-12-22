package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class PersonalSearchScopeTest {
    private static JSONObject option(String key, String value) throws Exception {
        return new JSONObject().put("key", key).put("value", value);
    }

    private static JSONObject payload(JSONObject... options) throws Exception {
        JSONArray list = new JSONArray();
        for (JSONObject option : options) list.put(option);
        return new JSONObject().put("variables", new JSONObject().put("options", list));
    }

    @Test public void aWiderSearchLosesOurTabAndCursorOnly() throws Exception {
        for (String pane : new String[]{PersonalSearch.SAVED, PersonalSearch.HISTORY, PersonalSearch.HIDDEN,
                PersonalSearch.UPVOTED, PersonalSearch.DOWNVOTED}) {
            JSONObject payload = payload(option("pane", pane), option("sort", "new"),
                    option("after", PersonalSearch.AFTER + pane + ":25"));
            assertTrue(PersonalSearch.leave(payload));
            assertEquals("[" + option("sort", "new") + "]",
                    payload.getJSONObject("variables").getJSONArray("options").toString());
        }
        JSONObject reddit = payload(option("pane", "comments"), option("after", "abc"));
        assertFalse(PersonalSearch.leave(reddit));
        assertEquals(2, reddit.getJSONObject("variables").getJSONArray("options").length());
        assertFalse(PersonalSearch.leave(null));
    }

    @Test public void redditsLinkFollowsTheWordsOnScreen() throws Exception {
        JSONObject link = new JSONObject().put("node", new JSONObject().put("__typename", "SearchScopeSwitcher")
                .put("behaviors", new JSONObject().put("suggestedScope", new JSONObject().put("query", "old"))));
        JSONObject layout = new JSONObject().put("main", new JSONObject().put("edges", new JSONArray()
                .put(new JSONObject().put("node", new JSONObject().put("__typename", "SearchListComponent"))).put(link)));
        String saved = PersonalSearch.scopeLink(layout);
        assertEquals("new words", PersonalSearch.scopeLink(saved, "new words").getJSONObject("node")
                .getJSONObject("behaviors").getJSONObject("suggestedScope").getString("query"));
        assertNull(PersonalSearch.scopeLink(saved, "  "));
        assertNull(PersonalSearch.scopeLink(null, "words"));
        assertNull(PersonalSearch.scopeLink(new JSONObject()));
    }
}
