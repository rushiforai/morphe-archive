package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class ProfileRecoveryTest {
    private static JSONObject row(int index) throws Exception {
        return new JSONObject().put("id", "c" + index).put("author", "author").put("link_id", "t3_123")
                .put("body", "body").put("subreddit", "community").put("created_utc", 500 - index);
    }

    @Test public void scopeAndCommentShape() throws Exception {
        assertNull(ProfileRecovery.username(new JSONObject().put("name", "u/bad/path")));
        assertEquals("Author", ProfileRecovery.username(new JSONObject().put("name", "u/Author")));
        JSONObject node = ProfileRecovery.node(row(1), "Source");
        assertTrue(node.getJSONObject("content").getString("preview").startsWith("Source"));
        assertEquals("t3_123", node.getJSONObject("postInfo").getString("id"));
        assertNull(ProfileRecovery.node(row(1).put("body", "[removed]"), "Source"));
        JSONObject profile = ProfileRecovery.node(row(2).put("subreddit", "u_author")
                .put("body", "**Hello** [world](https://example.org)"), null);
        assertEquals("Hello world", profile.getJSONObject("content").getString("preview"));
        assertEquals("ProfilePost", profile.getJSONObject("postInfo").getString("__typename"));
        assertFalse(profile.getJSONObject("postInfo").has("subreddit"));
    }

    @Test public void unrelatedOrRestrictedRecordsAndStaleSessions() throws Exception {
        for (JSONObject record : Arrays.asList(row(1).put("author", "other"), row(2).put("removed_by_category", "reddit"),
                row(3).put("quarantine", true), row(4).put("author_fullname", "t2_other"))) {
            assertFalse(ActivityRows.eligible(record, "author", false, "t2_user"));
        }
        // NSFW posts stay, behind Reddit's own NSFW blur.
        assertTrue(ActivityRows.eligible(row(5).put("over_18", true), "author", false, "t2_user"));
        ActivityIndex first = Archive.session().activity.index("Author");
        assertSame(first, Archive.session().activity.index("author"));
        Archive.clear();
        assertNotSame(first, Archive.session().activity.index("author"));
    }

    @Test public void diagnosticsOmitContent() throws Exception {
        String shape = ReplyShape.of(row(1));
        assertFalse(shape.contains("community"));
        assertFalse(shape.contains("t3_123"));
        assertFalse(shape.contains("499"));
    }
}
