package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ProfilePagesTest {
    static JSONObject row(String id, long time) throws Exception {
        return new JSONObject().put("id", id).put("title", "Post " + id).put("author", "alex")
                .put("created_utc", time).put("subreddit", "news").put("is_self", true);
    }

    @Test public void nativeAndArchiveTailsAreHeldUntilTheOtherSourceCatchesUp() throws Exception {
        ProfilePages pages = new ProfilePages(FeedOrder.DEFAULT, false);
        pages.publicLookup = true;
        pages.nativeId("t3_a");
        pages.accept(new ActivityIndex.Page(Arrays.asList(row("b", 900), row("d", 100)), null), false);
        pages.accept(new ActivityIndex.Page(Arrays.asList(row("b", 900), row("c", 700)), "700"), true);
        JSONObject nativeEdge = new JSONObject().put("node", ActivityRows.post(row("a", 50), ""));
        JSONObject connection = new JSONObject().put("edges", new JSONArray().put(nativeEdge));
        assertTrue(pages.alignNative(connection, 0));
        assertEquals(0, connection.getJSONArray("edges").length());
        List<JSONObject> first = pages.take(0);
        assertEquals(2, first.size());
        assertEquals("b", first.get(0).getString("id"));
        assertEquals(Collections.singleton("t3_c"), pages.archiveIds());
        ProfilePages next = new ProfilePages(pages);
        next.accept(new ActivityIndex.Page(Arrays.asList(row("e", 400), row("a", 50)), null), true);
        assertTrue(next.alignNative(connection, 0));
        List<JSONObject> last = next.take(0);
        assertEquals("e", last.get(0).getString("id"));
        assertEquals("d", last.get(1).getString("id"));
        assertSame(nativeEdge, connection.getJSONArray("edges").get(0));
        assertFalse(next.more());
        assertTrue(pages.more());
    }

    private static JSONObject comment(String id, long time, int score) throws Exception {
        return new JSONObject().put("node", new JSONObject().put("id", "t1_" + id).put("score", score)
                .put("createdAt", java.time.Instant.ofEpochSecond(time).toString()));
    }

    @Test public void archivedRowsTakeTheirPlaceByVotesOnTop() throws Exception {
        FeedOrder top = new FeedOrder(new JSONObject().put("sort", "TOP").put("range", "ALL"));
        JSONArray page = new JSONArray().put(comment("a", 10, 21)).put(comment("b", 30, 14));
        ProfilePages stream = new ProfilePages(top, true);
        stream.accept(new ActivityIndex.Page(Arrays.asList(row("x", 900).put("score", 17), row("y", 950).put("score", 3)),
                null), true);
        stream.rankAfter(page, true);
        List<JSONObject> first = stream.take(0);
        assertEquals("a newer comment with fewer votes waits for a later page", 1, first.size());
        assertEquals("x", first.get(0).getString("id"));
        assertTrue(stream.more());
        stream.rankAfter(page, false);
        assertEquals("y", stream.take(0).get(0).getString("id"));
        assertTrue(top.nativeRank(page.getJSONObject(0).getJSONObject("node"), true, Double.POSITIVE_INFINITY) > 17);
        assertTrue(top.nativeRank(page.getJSONObject(1).getJSONObject("node"), true, Double.POSITIVE_INFINITY) < 17);
        FeedOrder controversial = new FeedOrder(new JSONObject().put("sort", "CONTROVERSIAL"));
        assertEquals("what we cannot rank goes after Reddit's rows", Double.POSITIVE_INFINITY,
                controversial.lowest(page, true), 0);
    }

    @Test public void noEarlyRowsAcrossNativeBoundaryAndNoContradictoryWelcome() throws Exception {
        ProfilePages stream = new ProfilePages(FeedOrder.DEFAULT, true);
        stream.accept(new ActivityIndex.Page(Arrays.asList(row("x", 99), row("y", 800)), null), true);
        assertEquals(1, stream.take(700).size());
        assertEquals("x", stream.take(0).get(0).getString("id"));
        JSONObject welcome = new JSONObject().put("__typename", "ProfilesNoContentBannerUnit")
                .put("profileNoContentType", "POST_VISITOR_EMPTY");
        JSONObject connection = new JSONObject().put("edges", new JSONArray()
                .put(new JSONObject().put("node", welcome)));
        assertTrue(ActivityRows.append(connection, Collections.singletonList(row("a", 900)), false, "", null));
        assertEquals(1, connection.getJSONArray("edges").length());
        assertEquals("t3_a", connection.getJSONArray("edges").getJSONObject(0).getJSONObject("node").getString("groupId"));
    }

    @Test public void crosspostPreservesBothIdentitiesAndCompactHasRequiredChildren() throws Exception {
        JSONObject parent = row("p", 23).put("subreddit", "original");
        JSONObject row = row("q", 321).put("crosspost_parent", "t3_p").put("crosspost_parent_list", new JSONArray().put(parent));
        JSONObject card = ActivityRows.post(row, "");
        assertEquals(ActivityFilters.PostType.CROSSPOST, ActivityMatching.classifyNode(card));
        assertEquals("t3_q", card.getString("groupId"));
        JSONObject inner = card.getJSONArray("crosspostCells").getJSONObject(2).getJSONObject("innerPost");
        assertEquals("t3_p", inner.getString("groupId"));
        assertEquals(321, ActivityRows.edgeTime(card, false));
        parent.put("is_admin_takedown", true);
        assertNull(Crossposts.parent(row));
        JSONObject compact = CompactCard.convert(ActivityRows.post(row("k", 123), ""), row("k", 123));
        JSONObject cell = compact.getJSONArray("cells").getJSONObject(0);
        assertEquals("ClassicCell", cell.getString("__typename"));
        for (String child : Arrays.asList("titleCell", "thumbnailCell", "metadataCell")) {
            assertFalse(cell.getJSONObject(child).getString("id").isEmpty());
        }
        assertEquals(123, ActivityRows.edgeTime(compact, false));
    }
}
