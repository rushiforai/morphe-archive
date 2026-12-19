package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class ArchiveModelTest {
    @Test
    public void postFlairCarriesTheKindRedditsPostQueryRequires() throws Exception {
        JSONObject text = (JSONObject) ArchiveModel.flair(new JSONObject()
                .put("link_flair_text", "HIGH ENERGY").put("link_flair_type", "text"), "link_flair", false);
        assertEquals("PostFlair", text.getString("__typename"));
        assertEquals("text", text.getString("type"));
        assertEquals("HIGH ENERGY", text.getString("text"));

        JSONObject rich = (JSONObject) ArchiveModel.flair(new JSONObject()
                .put("link_flair_text", "News").put("link_flair_type", "richtext"), "link_flair", false);
        assertEquals("richtext", rich.getString("type"));

        JSONObject unknown = (JSONObject) ArchiveModel.flair(new JSONObject()
                .put("link_flair_text", "News"), "link_flair", false);
        assertEquals("text", unknown.getString("type"));
    }

    @Test
    public void authorFlairKeepsItsOwnShape() throws Exception {
        JSONObject author = (JSONObject) ArchiveModel.flair(new JSONObject()
                .put("author_flair_text", "MAGA").put("author_flair_type", "text"), "author_flair", true);
        assertEquals("AuthorFlair", author.getString("__typename"));
        assertFalse(author.has("type"));
        assertSame(JSONObject.NULL, ArchiveModel.flair(new JSONObject(), "author_flair", true));
    }

    @Test
    public void profileCommunityIsNamedAsTheProfile() throws Exception {
        assertEquals("u/alex", ArchiveModel.prefixed("u_alex"));
        assertEquals("r/news", ArchiveModel.prefixed("news"));
        assertEquals("r/u_", ArchiveModel.prefixed("u_"));
        JSONObject card = ArchiveModel.card(new JSONObject().put("id", "abc").put("title", "Hello")
                .put("author", "alex").put("subreddit", "u_alex").put("created_utc", 1594905519L)
                .put("is_self", true), null, false, name -> null);
        JSONObject meta = card.getJSONArray("cells").getJSONObject(0);
        assertEquals("u/alex", meta.getString("detailsString"));
        assertFalse(meta.getString("iconPath").isEmpty());
        JSONObject sub = ArchiveModel.post(new JSONObject().put("id", "abc").put("title", "Hello")
                .put("author", "alex").put("subreddit", "u_alex").put("created_utc", 1594905519L)
                .put("is_self", true), null, name -> "https://example.com/alex.png").getJSONObject("subreddit");
        assertEquals("u/alex", sub.getString("prefixedName"));
        assertEquals("https://example.com/alex.png", sub.getJSONObject("styles").getString("icon"));
    }

    @Test
    public void repostWithoutItsOriginalKeepsItsOwnRedditImage() throws Exception {
        JSONObject image = new JSONObject().put("url", "https://preview.redd.it/x.jpg?width=640").put("width", 640)
                .put("height", 480);
        JSONObject post = new JSONObject().put("id", "abc").put("title", "Hello").put("author", "alex")
                .put("subreddit", "u_alex").put("created_utc", 1594905519L).put("crosspost_parent", "t3_gone")
                .put("crosspost_parent_list", new org.json.JSONArray()).put("url", "https://i.redd.it/x.jpg")
                .put("post_hint", "image").put("is_reddit_media_domain", true).put("domain", "i.redd.it")
                .put("preview", new JSONObject().put("images", new org.json.JSONArray().put(new JSONObject()
                        .put("source", image).put("resolutions", new org.json.JSONArray().put(image)))));
        org.json.JSONArray cells = ArchiveModel.card(post, null, false, name -> null).getJSONArray("cells");
        boolean previewText = false;
        for (int i = 0; i < cells.length(); i++) {
            previewText |= "PreviewTextCell".equals(cells.getJSONObject(i).getString("__typename"));
        }
        assertFalse(previewText);
        assertTrue(cells.toString().contains("preview.redd.it"));
    }
}
