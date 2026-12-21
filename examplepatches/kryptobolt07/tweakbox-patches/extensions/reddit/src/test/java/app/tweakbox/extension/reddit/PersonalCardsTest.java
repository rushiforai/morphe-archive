package app.tweakbox.extension.reddit;

import java.util.*;
import org.json.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class PersonalCardsTest {
    private final ListRecord post = new ListRecord("t3_a", "t3_a", "Trail", "sam", "Trips",
            "IMAGE", "hike", 100, false);
    private final ListRecord reply = new ListRecord("t1_b", "t3_a", "Trail", "pat", "Trips",
            "COMMENT", "great", 101, false);
    private final Map<String, JSONObject> live = new HashMap<>();

    private JSONObject child(ListRecord row) throws Exception {
        return PersonalCards.child(row, new JSONObject().put("trackingContext", new JSONObject()), true, live, false);
    }

    private JSONObject nativePost() throws JSONException {
        return new JSONObject().put("id", "t3_a").put("postTitle", "Trail")
                .put("score", 42).put("commentCount", 12).put("isScoreHidden", true)
                .put("media", new JSONObject().put("typeHint", "IMAGE"))
                .put("subreddit", new JSONObject().put("id","t5_test").put("styles", new JSONObject()
                        .put("icon", new JSONObject().put("url", "https://example.org/icon"))));
    }

    @Test public void outOfOrderResponsesKeepMetadataAndCommentParent() throws Exception {
        JSONObject comment = new JSONObject().put("id","t1_b").put("score", 7)
                .put("content",new JSONObject().put("markdown","great"))
                .put("authorInfo",new JSONObject().put("name","pat").put("id","t2_p"));
        JSONArray batch = new JSONArray().put(comment).put(new JSONObject().put("id","t3_other"))
                .put(JSONObject.NULL).put(nativePost());
        PersonalCards.index(batch, new HashSet<>(Arrays.asList("t3_a","t1_b")), live);
        assertEquals(2, live.size());
        JSONObject card = child(post).getJSONObject("post");
        assertEquals(42, card.getInt("score"));
        assertEquals(12, card.getInt("commentCount"));
        assertTrue(card.getBoolean("isScoreHidden"));
        assertEquals("IMAGE", card.getJSONObject("media").getString("typeHint"));
        assertTrue(card.getJSONObject("subreddit").getJSONObject("styles").has("icon"));
        JSONObject hit = child(reply).getJSONObject("comment");
        assertEquals(7, hit.getInt("score"));
        assertEquals("t3_a",hit.getJSONObject("postInfo").getString("id"));
        assertEquals("pat",hit.getJSONObject("authorInfo").getString("name"));
        assertFalse(card.has("title"));
        assertFalse(comment.has("postInfo"));
    }

    @Test public void missingCanFallBackButRestrictedCannot() throws Exception {
        assertNotNull(child(post));
        live.put("t3_a", nativePost().put("isNsfw", true));
        assertNull(child(post));
        assertNull(child(reply));
        live.put("t3_a", nativePost().put("isAdminTakedown", true));
        assertNull(child(post));
    }

    @Test public void privateTabsAppendAfterNativeTabs() throws Exception {
        JSONArray items = new JSONArray(), actions = new JSONArray();
        for (String id : Arrays.asList("posts", "media", "comments")) {
            items.put(new JSONObject().put("id", id).put("isSelected", "posts".equals(id)));
            actions.put(new JSONObject().put("__typename","SearchFilterBehavior").put("id", id).put("pane",id));
        }
        JSONObject nav = new JSONObject().put("listPresentation", new JSONObject().put("items",items))
                .put("behaviors",actions);
        PersonalSearch.append(nav, "tbx_saved","Saved");
        PersonalSearch.append(nav, "tbx_history","History");
        PersonalSearch.append(nav, "tbx_saved","Saved");
        assertEquals(5, items.length());
        assertEquals("posts", items.getJSONObject(0).getString("id"));
        assertEquals("media", items.getJSONObject(1).getString("id"));
        assertEquals("comments", items.getJSONObject(2).getString("id"));
        assertEquals("tbx_saved", items.getJSONObject(3).getString("id"));
        assertEquals("tbx_history", items.getJSONObject(4).getString("id"));
        int selected = 0;
        for (int i = 0; i < items.length(); i++) {
            assertEquals(items.getJSONObject(i).getString("id"), actions.getJSONObject(i).getString("pane"));
            if (items.getJSONObject(i).optBoolean("isSelected")) selected++;
        }
        assertEquals(1, selected);
    }
}
