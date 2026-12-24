package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.*;

public class ActivityRecoveryTest {
    private static JSONObject post(String id) throws Exception {
        return new JSONObject().put("id", id).put("author", "alex").put("created_utc", 500)
                .put("title", "Example").put("subreddit", "news");
    }

    @Test public void bannerAndMixedFeedPreserveLivePostAndCursor() throws Exception {
        JSONObject banner = new JSONObject().put("__typename", "ProfilesNoContentBannerUnit")
                .put("profileNoContentType", "POST_VISITOR_FILTERED");
        JSONObject live = new JSONObject().put("node", new JSONObject().put("groupId", "t3_1"));
        JSONObject feed = new JSONObject().put("edges", new JSONArray().put(new JSONObject().put("node", banner)).put(live))
                .put("pageInfo", ActivityRows.pageInfo("native"));
        assertTrue(ActivityRows.append(feed, Arrays.asList(post("1"), post("2")), false, "Archive", "local"));
        assertEquals("native", feed.getJSONObject("pageInfo").getString("endCursor"));
        assertEquals(2, feed.getJSONArray("edges").length());
        assertSame(live, feed.getJSONArray("edges").getJSONObject(0));
        JSONObject item = feed.getJSONArray("edges").getJSONObject(1).getJSONObject("node");
        assertEquals("CellGroup", item.getString("__typename"));
        assertEquals("t3_2", item.getString("groupId"));
        assertEquals("MetadataCell", item.getJSONArray("cells").getJSONObject(0).getString("__typename"));
        assertEquals("Example", item.getJSONArray("cells").getJSONObject(1).getString("title"));
    }

    @Test public void duplicateOnlyRecoveryPageKeepsPagingAfterNativeEnds() throws Exception {
        JSONObject live = new JSONObject().put("node", new JSONObject().put("groupId", "t3_1"));
        JSONObject lastNative = new JSONObject().put("edges", new JSONArray().put(live))
                .put("pageInfo", ActivityRows.pageInfo(null));
        assertTrue(ActivityRows.append(lastNative, Collections.singletonList(post("1")), false, "Archive", "local"));
        assertEquals(1, lastNative.getJSONArray("edges").length());
        assertTrue(lastNative.getJSONObject("pageInfo").getBoolean("hasNextPage"));
        assertEquals("local", lastNative.getJSONObject("pageInfo").getString("endCursor"));

        JSONObject moreNative = new JSONObject().put("edges", new JSONArray().put(live))
                .put("pageInfo", ActivityRows.pageInfo("native"));
        assertFalse(ActivityRows.append(moreNative, Collections.singletonList(post("1")), false, "Archive", "local"));
        assertEquals("native", moreNative.getJSONObject("pageInfo").getString("endCursor"));
        JSONObject ended = new JSONObject().put("edges", new JSONArray().put(live))
                .put("pageInfo", ActivityRows.pageInfo(null));
        assertFalse(ActivityRows.append(ended, Collections.singletonList(post("1")), false, "Archive", null));
        assertFalse(ended.getJSONObject("pageInfo").getBoolean("hasNextPage"));
    }

    @Test public void profileTheViewerBlockedSearchesSignedOutWithoutSwappingTheProfile() throws Exception {
        Archive archive = Archive.session();
        JSONObject vars = new JSONObject().put("username", "blockedalex");
        JSONObject node = new JSONObject().put("__typename", "Redditor").put("id", "t2_abc123")
                .put("name", "blockedalex").put("isBlocked", true).put("isProfileContentFiltered", false);
        archive.activity.apply(archive, ActivityRecovery.USER, vars, new JSONObject().put("redditorInfoByName", node));
        assertTrue(archive.activity.isBlockedByViewer("BlockedAlex"));
        assertTrue(archive.activity.searchesSignedOut("blockedalex"));
        assertFalse(archive.activity.isViewerBlocked("blockedalex"));

        node.put("isBlocked", false);
        archive.activity.apply(archive, ActivityRecovery.USER, vars, new JSONObject().put("redditorInfoByName", node));
        assertFalse(archive.activity.searchesSignedOut("blockedalex"));
    }

    @Test public void untouchedLiveRowsAndRecoveryPaging() throws Exception {
        JSONObject feed = new JSONObject().put("edges", new JSONArray());
        assertTrue(ActivityRows.append(feed, Collections.singletonList(post("1")), false, "Archive", "local"));
        assertEquals("local", feed.getJSONObject("pageInfo").getString("endCursor"));
        JSONObject data = ActivityRows.page(ActivityRecovery.POSTS, null, feed);
        assertSame(feed, ActivityRows.connection(ActivityRecovery.POSTS, data));
        Archive archive = Archive.session();
        assertFalse(archive.activity.apply(archive, ActivityRecovery.POSTS, new JSONObject().put("username", "alex"), data));
        assertFalse(archive.activity.apply(archive, ActivityRecovery.FEED, new JSONObject().put("subredditName", "news"),
                new JSONObject().put("subredditV3", JSONObject.NULL)));
    }

    @Test public void unavailableVariantsAreExplicitAndReadOnly() throws Exception {
        JSONObject user = new JSONObject().put("__typename", "DeletedRedditor").put("id", "t2_a");
        assertTrue(ActivityHeaders.missingAccount(user));
        assertFalse(ActivityHeaders.missingAccount(user.put("__typename", "Redditor")));
        JSONObject account = ActivityHeaders.account("alex", "t2_a", "Archive", 500, 1, 0);
        assertFalse(account.getBoolean("isAcceptingChats"));
        assertFalse(account.getBoolean("isAcceptingFollowers"));
        String profileId = account.getJSONObject("profileInfo").getString("id");
        assertFalse("Apollo caches by id: a shared id merges the profile into the account record",
                "t2_a".equals(profileId));
        assertFalse("Never a real community id", profileId.startsWith("t5_"));
        assertEquals("The username is the title; the state is one quiet line", "alex",
                account.getJSONObject("profileInfo").getString("title"));
        assertEquals("", account.getJSONObject("profileInfo").getString("publicDescriptionText"));
        assertEquals("Archive", account.getString("sublineText"));
        JSONObject sub = new JSONObject().put("__typename", "UnavailableSubreddit").put("id", "t5_b");
        for (String reason : new String[]{"BANNED", "PRIVATE"}) assertTrue(ActivityHeaders.closed(sub.put("forbiddenReason", reason)));
        for (String reason : new String[]{"QUARANTINED", "LEGAL_BLOCK", "AGE_RESTRICTED", "GATED", "UNKNOWN"}) {
            assertFalse(ActivityHeaders.closed(sub.put("forbiddenReason", reason)));
        }
        assertTrue(ActivityHeaders.community("news", "t5_b", "Archive", 500).getBoolean("isPostingRestricted"));
        assertEquals("Archive", ActivityHeaders.community("news", "t5_b", "Archive", 500).getString("publicDescriptionText"));
        assertEquals("Archive\nAbout news", ActivityHeaders.community("news", "t5_b", "Archive", 500,
                new JSONObject().put("public_description", "About news"), false).getString("publicDescriptionText"));
        assertTrue("Reddit's status row needs a hosted emoji",
                ActivityHeaders.community("news", "t5_b", "Archive", 500).isNull("communityStatus"));
    }

    @Test public void searchChecksAuthorAndPostType() throws Exception {
        JSONObject author = new JSONObject().put("name", "Alex");
        JSONObject item = new JSONObject().put("__typename", "SubredditPost").put("id", "t3_q")
                .put("authorInfo", author).put("postTitle", "Title").put("createdAt", "2025-01-02T01:02:03Z")
                .put("subreddit", new JSONObject().put("__typename", "Subreddit").put("name", "topic"));
        JSONObject posts = new JSONObject().put("edges", new JSONArray().put(new JSONObject().put("node", item)))
                .put("pageInfo", ActivityRows.pageInfo("older"));
        JSONObject reply = new JSONObject().put("data", new JSONObject().put("search", new JSONObject()
                .put("general", new JSONObject().put("posts", posts))));
        assertEquals("older", ProfileSearch.decode(reply, "alex", false).next);
        assertEquals("Title", ProfileSearch.decode(reply, "alex", false).records.get(0).getString("title"));
        assertTrue(ProfileSearch.decode(reply, "other", false).records.isEmpty());
        item.put("isNsfw", true);
        assertTrue(ProfileSearch.decode(reply, "alex", false).records.get(0).getBoolean("over_18"));
        item.getJSONObject("subreddit").put("isQuarantined", true);
        assertTrue(ProfileSearch.decode(reply, "alex", false).records.isEmpty());
    }

    @Test public void onlyAnUnansweredExtraEndsTheListQuietly() {
        assertTrue(ActivityRecovery.Unavailable.complete(
                new java.util.concurrent.ExecutionException(new ActivityRecovery.Unavailable(true))));
        assertFalse(ActivityRecovery.Unavailable.complete(
                new java.io.IOException(new ActivityRecovery.Unavailable(false))));
        assertFalse(ActivityRecovery.Unavailable.complete(new java.util.concurrent.TimeoutException()));
    }
}
