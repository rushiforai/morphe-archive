package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ProfileTabOrderTest {
    @Test public void legacyOrdersPreserveTheNativePrefixAndOtherProfilesHaveNoPrivateKeys() {
        List<String> own = ProfileTabOrder.parse("history_index,saved_index", true);
        assertEquals(Arrays.asList("posts","media","comments","history_index","saved_index"), own.subList(0,5));
        assertEquals(Arrays.asList("comments","posts","about","media"),
                ProfileTabOrder.parse("history_index,comments,posts,comments,about,unknown", false));
    }

    @Test public void profileSkipsMissingDestinationsAndPreservesUnknownSlots() {
        List<String> tabs = Arrays.asList("profile_post","profile_comment","profile_rich_entities",
                "profile_saved_posts","profile_history","profile_hidden","profile_about");
        ProfileTabOrder.arrange(tabs, ProfileTabOrder.parse("hidden_index,comments,media,history_index,about",true),
                ProfileTabOrder::profileKey);
        assertEquals(Arrays.asList("profile_hidden","profile_comment","profile_rich_entities","profile_history",
                "profile_about","profile_post","profile_saved_posts"), tabs);
    }

    @Test public void searchMovesTheSelectedItemWithItsActionAndRejectsIncompletePairs() throws Exception {
        JSONArray items = new JSONArray(), actions = new JSONArray();
        for (String id : Arrays.asList("posts","media","comments","tbx_saved")) {
            items.put(new JSONObject().put("id",id).put("isSelected","media".equals(id)));
            actions.put(new JSONObject().put("id",id).put("pane",id));
        }
        JSONObject nav = new JSONObject().put("listPresentation",new JSONObject().put("items",items))
                .put("behaviors",actions);
        List<String> order = ProfileTabOrder.parse("comments,saved_index,media,posts",true);
        assertTrue(ProfileTabOrder.search(nav, order));
        assertFalse(ProfileTabOrder.search(nav, order));
        items = nav.getJSONObject("listPresentation").getJSONArray("items");
        actions = nav.getJSONArray("behaviors");
        assertTrue(items.getJSONObject(2).getBoolean("isSelected"));
        int i = 0;
        for (String id : Arrays.asList("comments","tbx_saved","media","posts")) {
            assertEquals(id,items.getJSONObject(i).getString("id"));
            assertEquals(id,actions.getJSONObject(i++).getString("pane"));
        }
        actions.remove(0);
        assertFalse(ProfileTabOrder.search(nav, ProfileTabOrder.parse(null,true)));
        assertEquals("comments",items.getJSONObject(0).getString("id"));
    }

    @Test public void searchDropsHiddenUnselectedTabsAndPairedActionsWhileKeepingSelectedAndNonTabBehaviors()
            throws Exception {
        JSONArray items = new JSONArray(), actions = new JSONArray();
        actions.put(new JSONObject().put("id", "filter_sort").put("__typename", "OtherBehavior"));
        for (String id : Arrays.asList("posts", "media", "comments", "tbx_saved")) {
            items.put(new JSONObject().put("id", id).put("isSelected", "media".equals(id)));
            actions.put(new JSONObject().put("id", id).put("pane", id));
        }
        JSONObject nav = new JSONObject()
                .put("listPresentation", new JSONObject().put("items", items))
                .put("behaviors", actions);
        List<String> order = ProfileTabOrder.parse("saved_index,comments,media,posts", true);
        java.util.Set<String> hidden = new java.util.LinkedHashSet<>(
                Arrays.asList("posts", "media"));

        // "posts" is dropped with its action; "media" stays because it is selected.
        assertTrue(ProfileTabOrder.search(nav, order, hidden));
        items = nav.getJSONObject("listPresentation").getJSONArray("items");
        actions = nav.getJSONArray("behaviors");
        assertEquals(3, items.length());
        assertEquals(4, actions.length());
        assertEquals("filter_sort", actions.getJSONObject(0).getString("id"));
        assertEquals("tbx_saved", items.getJSONObject(0).getString("id"));
        assertEquals("comments", items.getJSONObject(1).getString("id"));
        assertEquals("media", items.getJSONObject(2).getString("id"));
        assertTrue(items.getJSONObject(2).getBoolean("isSelected"));
        assertEquals("tbx_saved", actions.getJSONObject(1).getString("pane"));
        assertEquals("comments", actions.getJSONObject(2).getString("pane"));
        assertEquals("media", actions.getJSONObject(3).getString("pane"));

        // Calling again is a no-op.
        assertFalse(ProfileTabOrder.search(nav, order, hidden));

        // Safety: hiding every tab never empties the strip.
        java.util.Set<String> all = new java.util.LinkedHashSet<>(
                Arrays.asList("posts", "media", "comments", PersonalLists.SAVED));
        JSONArray unselectedItems = new JSONArray(), unselectedActions = new JSONArray();
        for (String id : Arrays.asList("posts", "comments")) {
            unselectedItems.put(new JSONObject().put("id", id).put("isSelected", false));
            unselectedActions.put(new JSONObject().put("id", id).put("pane", id));
        }
        JSONObject guardNav = new JSONObject()
                .put("listPresentation", new JSONObject().put("items", unselectedItems))
                .put("behaviors", unselectedActions);
        assertFalse(ProfileTabOrder.search(guardNav, ProfileTabOrder.parse(null, true), all));
        assertEquals(2, guardNav.getJSONObject("listPresentation").getJSONArray("items").length());
    }
}
