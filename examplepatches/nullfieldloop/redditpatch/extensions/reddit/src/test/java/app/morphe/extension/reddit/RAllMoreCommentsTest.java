/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class RAllMoreCommentsTest {
    private static final String PERMALINK = "/r/test/comments/p1/title/";

    private static String comment(String id, String parent, String body) {
        return "{\"kind\":\"t1\",\"data\":{\"name\":\"t1_" + id + "\",\"parent_id\":\"" + parent
            + "\",\"author\":\"a\",\"body\":\"" + body + "\",\"replies\":\"\"}}";
    }

    private static RAllComments.CommentItem parseOnly(String commentsJson) throws Exception {
        String json = "[{\"data\":{\"children\":[]}},{\"data\":{\"children\":[" + commentsJson + "]}}]";
        return RAllComments.parse(json, PERMALINK).comments.get(0);
    }

    @Test
    public void moreRowKeepsIdsAndParent() throws Exception {
        RAllComments.CommentItem more = parseOnly("{\"kind\":\"more\",\"data\":{\"name\":\"t1_m\",\"parent_id\":"
            + "\"t3_p1\",\"count\":3,\"children\":[\"a\",\"b\",\"c\"]}}");
        assertTrue(more.isMore);
        assertEquals("t3_p1", more.parentId);
        assertEquals(3, more.moreChildren.size());
        assertFalse(RAllComments.isContinueThread(more));
        assertEquals("View 3 more replies", RAllComments.moreLabel(more));
        assertEquals("https://oauth.reddit.com/api/morechildren?api_type=json&raw_json=1&limit_children=false"
                + "&sort=confidence&link_id=t3_p1&children=a,b,c",
            RAllComments.moreChildrenUrl("https://oauth.reddit.com", "t3_p1", more));
    }

    @Test
    public void continueThreadRow() throws Exception {
        RAllComments.CommentItem more = parseOnly("{\"kind\":\"more\",\"data\":{\"name\":\"t1__\",\"parent_id\":"
            + "\"t1_deep\",\"count\":0,\"children\":[]}}");
        assertTrue(RAllComments.isContinueThread(more));
        assertEquals("Continue this thread", RAllComments.moreLabel(more));
        assertTrue(RAllComments.continueThreadUrl("https://oauth.reddit.com", PERMALINK, more)
            .startsWith("https://oauth.reddit.com/r/test/comments/p1/title/deep.json?"));
    }

    @Test
    public void moreChildrenComeBackAsATree() throws Exception {
        RAllComments.CommentItem more = new RAllComments.CommentItem();
        more.isMore = true;
        more.depth = 2;
        more.parentId = "t1_top";
        more.moreChildren.add("x");
        more.moreChildren.add("y");
        // Reddit may list a reply before its parent.
        String json = "{\"json\":{\"errors\":[],\"data\":{\"things\":["
            + comment("x1", "t1_x", "reply to x") + ","
            + comment("x", "t1_top", "x") + ","
            + comment("y", "t1_top", "y") + "]}}}";
        List<RAllComments.CommentItem> out = RAllComments.parseMoreChildren(json, more, PERMALINK);
        assertEquals(3, out.size());
        assertEquals("t1_x", out.get(0).id);
        assertEquals(2, out.get(0).depth);
        assertEquals("t1_x1", out.get(1).id);
        assertEquals(3, out.get(1).depth);
        assertEquals("t1_y", out.get(2).id);
        assertEquals(2, out.get(2).depth);
    }

    @Test
    public void bigMoreRowLeavesTheRestForLater() throws Exception {
        RAllComments.CommentItem more = new RAllComments.CommentItem();
        more.isMore = true;
        more.parentId = "t3_p1";
        for (int i = 0; i < 150; i++) more.moreChildren.add("c" + i);
        more.moreCount = 150;
        String url = RAllComments.moreChildrenUrl("https://x", "p1", more);
        assertEquals(100, url.substring(url.lastIndexOf("&children=") + 10).split(",").length);
        List<RAllComments.CommentItem> out = RAllComments.parseMoreChildren(
            "{\"json\":{\"errors\":[],\"data\":{\"things\":[]}}}", more, PERMALINK);
        assertEquals(1, out.size());
        assertTrue(out.get(0).isMore);
        assertEquals(50, out.get(0).moreChildren.size());
        assertEquals("c100", out.get(0).moreChildren.get(0));
    }

    @Test
    public void continueThreadDropsTheParentAndIndents() throws Exception {
        String reply = "{\"kind\":\"t1\",\"data\":{\"name\":\"t1_r\",\"author\":\"b\",\"body\":\"r\",\"replies\":\"\"}}";
        String parent = "{\"kind\":\"t1\",\"data\":{\"name\":\"t1_deep\",\"author\":\"a\",\"body\":\"p\","
            + "\"replies\":{\"data\":{\"children\":[" + reply + "]}}}}";
        String json = "[{\"data\":{\"children\":[]}},{\"data\":{\"children\":[" + parent + "]}}]";
        RAllComments.CommentItem more = new RAllComments.CommentItem();
        more.depth = 9;
        more.parentId = "t1_deep";
        List<RAllComments.CommentItem> out = RAllComments.continueThread(RAllComments.parse(json, PERMALINK), more);
        assertEquals(1, out.size());
        assertEquals("t1_r", out.get(0).id);
        assertEquals(9, out.get(0).depth);
    }

    @Test
    public void withoutShownSkipsShownCommentsAndTheirReplies() {
        List<RAllComments.CommentItem> loaded = new java.util.ArrayList<>();
        String[][] rows = {{"t1_a", "2"}, {"t1_a1", "3"}, {"t1_b", "2"}, {"t1_b1", "3"}, {"t1_c", "2"}};
        for (String[] r : rows) {
            RAllComments.CommentItem c = new RAllComments.CommentItem();
            c.id = r[0];
            c.depth = Integer.parseInt(r[1]);
            loaded.add(c);
        }
        java.util.Set<String> shown = new java.util.HashSet<>(java.util.Arrays.asList("t1_a"));
        List<RAllComments.CommentItem> out = RAllComments.withoutShown(loaded, shown);
        assertEquals(3, out.size());
        assertEquals("t1_b", out.get(0).id);
        assertEquals("t1_b1", out.get(1).id);
        assertEquals("t1_c", out.get(2).id);
    }

    @Test
    public void morePermalinkPointsAtTheParentComment() {
        RAllComments.CommentItem more = new RAllComments.CommentItem();
        more.parentId = "t1_abc";
        assertEquals(PERMALINK + "abc/", RAllComments.morePermalink(PERMALINK, more));
        more.parentId = "t3_p1";
        assertEquals(PERMALINK, RAllComments.morePermalink(PERMALINK, more));
    }
}
