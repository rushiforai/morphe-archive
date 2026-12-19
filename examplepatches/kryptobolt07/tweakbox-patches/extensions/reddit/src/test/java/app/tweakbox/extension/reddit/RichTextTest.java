package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class RichTextTest {
    private static JSONArray doc(String markdown) throws Exception {
        return new JSONObject(RichText.document(markdown)).getJSONArray("document");
    }

    @Test
    public void boldItalicAndLinksBecomeFormatRanges() throws Exception {
        JSONArray d = doc("Please **read the rules** and *be* nice, see [the wiki](/r/x/wiki).");
        JSONArray c = d.getJSONObject(0).getJSONArray("c");
        JSONObject text = c.getJSONObject(0);
        assertEquals("Please read the rules and be nice, see ", text.getString("t"));
        assertEquals("[[1,7,14],[2,26,2]]", text.getJSONArray("f").toString());
        JSONObject link = c.getJSONObject(1);
        assertEquals("link", link.getString("e"));
        assertEquals("the wiki", link.getString("t"));
        assertEquals("https://www.reddit.com/r/x/wiki", link.getString("u"));
        assertEquals(".", c.getJSONObject(2).getString("t"));
    }

    @Test
    public void blocksMatchRedditsDocument() throws Exception {
        JSONArray d = doc("#Title\n\n------\n\n- one\n- **two**\n\n1. first\n2. second\n\n> quoted\n\n    code line");
        assertEquals("h", d.getJSONObject(0).getString("e"));
        assertEquals(1, d.getJSONObject(0).getInt("l"));
        assertEquals("hr", d.getJSONObject(1).getString("e"));
        JSONObject bullets = d.getJSONObject(2);
        assertEquals("list", bullets.getString("e"));
        assertFalse(bullets.getBoolean("o"));
        assertEquals(2, bullets.getJSONArray("c").length());
        assertEquals("li", bullets.getJSONArray("c").getJSONObject(1).getString("e"));
        assertEquals(true, d.getJSONObject(3).getBoolean("o"));
        assertEquals("blockquote", d.getJSONObject(4).getString("e"));
        assertEquals("code", d.getJSONObject(5).getString("e"));
        assertEquals("code line", d.getJSONObject(5).getJSONArray("c").getJSONObject(0).getString("t"));
    }

    @Test
    public void mentionsBareLinksEntitiesAndSpoilers() throws Exception {
        JSONArray c = doc("Ask r/AskHistorians or /u/someone at https://example.com/a &amp; >!secret!<")
                .getJSONObject(0).getJSONArray("c");
        assertEquals("r/", c.getJSONObject(1).getString("e"));
        assertEquals("AskHistorians", c.getJSONObject(1).getString("t"));
        assertEquals(false, c.getJSONObject(1).getBoolean("l"));
        assertEquals("u/", c.getJSONObject(3).getString("e"));
        assertEquals(true, c.getJSONObject(3).getBoolean("l"));
        assertEquals("https://example.com/a", c.getJSONObject(5).getString("u"));
        assertEquals(" & ", c.getJSONObject(6).getString("t"));
        assertEquals("spoilertext", c.getJSONObject(7).getString("e"));
    }

    @Test
    public void underscoresInsideWordsStayText() throws Exception {
        JSONArray c = doc("snake_case_name and __bold__").getJSONObject(0).getJSONArray("c");
        assertEquals("snake_case_name and bold", c.getJSONObject(0).getString("t"));
        assertEquals("[[1,20,4]]", c.getJSONObject(0).getJSONArray("f").toString());
    }

    @Test
    public void tableKeepsColumnsAndAlignment() throws Exception {
        JSONObject table = doc("a | b\n:-|-:\n1 | 2").getJSONObject(0);
        assertEquals("table", table.getString("e"));
        assertEquals("L", table.getJSONArray("h").getJSONObject(0).getString("a"));
        assertEquals("R", table.getJSONArray("h").getJSONObject(1).getString("a"));
        assertEquals("2", table.getJSONArray("c").getJSONArray(0).getJSONObject(1).getJSONArray("c")
                .getJSONObject(0).getString("t"));
    }

    @Test public void embeddedMediaBecomesMediaBlocks() throws Exception {
        JSONObject metadata = new JSONObject()
                .put("abc123", new JSONObject().put("status", "valid").put("e", "Image").put("m", "image/png")
                        .put("s", new JSONObject().put("u", "https://preview.redd.it/abc123.png?width=640&amp;s=x")
                                .put("x", 640).put("y", 480)))
                .put("giphy|xyz", new JSONObject().put("status", "valid").put("e", "AnimatedImage").put("m", "image/gif")
                        .put("s", new JSONObject().put("gif", "https://giphy.com/media/xyz/giphy.gif")
                                .put("x", 200).put("y", 200)));
        JSONArray blocks = new JSONObject(RichText.document("Look\n\n![img](abc123)\n\n![gif](giphy|xyz)", metadata))
                .getJSONArray("document");
        assertEquals("par", blocks.getJSONObject(0).getString("e"));
        assertEquals("img", blocks.getJSONObject(1).getString("e"));
        assertEquals("abc123", blocks.getJSONObject(1).getString("id"));
        assertEquals("gif", blocks.getJSONObject(2).getJSONArray("c").getJSONObject(0).getString("e"));
        // Without metadata the markdown stays as it was.
        assertEquals("par", new JSONObject(RichText.document("![img](abc123)")).getJSONArray("document")
                .getJSONObject(0).getString("e"));
    }
}
