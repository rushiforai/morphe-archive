package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class PostCommunityTest {
    private static final String POST = "{\"__typename\":\"SubredditPost\",\"id\":\"t3_abc\","
            + "\"subreddit\":{\"id\":\"t5_x1\",\"name\":\"example\"}}";

    @Test public void onlyABareNullPostIsMissing() {
        assertEquals(SignedOutReply.MISSING, SignedOutReply.of("{\"data\":{\"postInfoById\":null},\"extensions\":{}}"));
        assertEquals(SignedOutReply.MISSING, SignedOutReply.of("{\"data\":{\"postsInfoByIds\":[null]},\"extensions\":{}}"));
        for (String open : new String[]{
                "{\"data\":{\"postInfoById\":" + POST + "}}",
                "{\"data\":{\"postsInfoByIds\":[]}}",
                "{\"data\":{\"postsInfoByIds\":[null,null]}}",
                "{\"data\":{\"other\":{\"postInfoById\":null}}}",
                "{\"data\":{\"postInfoById\":null},\"errors\":[{\"message\":\"timeout\"}]}",
                "{\"data\":null}", ""})
            assertEquals(open, SignedOutReply.OPEN, SignedOutReply.of(open));
        assertEquals(SignedOutReply.AGE, SignedOutReply.of("{\"data\":{\"postInfoById\":{\"__typename\":"
                + "\"UnavailablePost\",\"unavailableReason\":\"UNVERIFIED_AGE\"}}}"));
    }

    @Test public void publicReplyMustHoldTheRequestedPost() {
        assertNotNull(PostCommunity.post("{\"data\":{\"postInfoById\":" + POST + "}}", "abc"));
        assertNotNull(PostCommunity.post("{\"data\":{\"postsInfoByIds\":[" + POST + "]}}", "t3_ABC"));
        assertNull(PostCommunity.post("{\"data\":{\"postInfoById\":" + POST + "}}", "other"));
        assertNull(PostCommunity.post("{\"data\":{\"postInfoById\":null}}", "abc"));
        assertNull(PostCommunity.post("{\"data\":{\"postsInfoByIds\":[null]}}", "abc"));
        assertNull(PostCommunity.post("{\"data\":{\"postInfoById\":"
                + POST.replace("SubredditPost", "UnavailablePost") + "}}", "abc"));
        assertNull(PostCommunity.post("{\"data\":{\"postInfoById\":" + POST + "},\"errors\":[{}]}", "abc"));
        assertNull(PostCommunity.post("{bad", "abc"));
    }

    @Test public void onlyAnAgeReasonForTheSameCommunityIsEligible() throws Exception {
        PostCommunity community = community(POST);
        for (String reason : new String[]{"UNAVAILABLE_AGE", "UNVERIFIED_AGE", "UNAVAILABLE_UNVERIFIED_AGE"})
            assertTrue(reason, community.eligible(reason("t5_x1", reason)));
        for (String reason : new String[]{"UNDERAGE", "UNDER_VERIFIED_AGE", "PRIVATE", "BANNED", "QUARANTINED",
                "GATED", "LEGAL_BLOCK", ""})
            assertFalse(reason, community.eligible(reason("t5_x1", reason)));
        assertFalse(community.eligible(reason("t5_other", "UNVERIFIED_AGE")));
        // A deleted post in a community the account can open.
        assertFalse(community.eligible("{\"data\":{\"subredditInfoByName\":{\"__typename\":\"Subreddit\"}}}"));
        assertFalse(community.eligible("{\"data\":{\"subredditInfoByName\":null}}"));
    }

    @Test public void asksForTheNamedCommunityOnly() throws Exception {
        JSONObject request = new JSONObject(community(POST).request("f00d"));
        assertEquals(PostCommunity.OPERATION, request.getString("operationName"));
        assertEquals("example", request.getJSONObject("variables").getString("subredditName"));
        assertEquals("f00d", request.getJSONObject("extensions").getJSONObject("persistedQuery").getString("sha256Hash"));
        assertNull(community("{\"id\":\"t3_abc\"}"));
        assertNull(community("{\"id\":\"t3_abc\",\"subreddit\":{\"id\":\"t5_x1\"}}"));
    }

    @Test public void replyBarFindsThePostHoweverItIsPrinted() {
        String text = "CommentsParams(linkKindWithId=%s, parcelableContentPostId=null, uniqueId=t3_other)";
        assertEquals("abc", SignedOutScope.postIdIn(String.format(text, "abc"), "linkKindWithId"));
        assertEquals("abc", SignedOutScope.postIdIn(String.format(text, "t3_abc"), "linkKindWithId"));
        assertNull(SignedOutScope.postIdIn(String.format(text, "null"), "linkKindWithId"));
        assertNull(SignedOutScope.postIdIn(String.format(text, ""), "linkKindWithId"));
        assertEquals("abc", SignedOutScope.postIdIn("CommentComposerParams(subredditId=t5_x, postId=t3_abc)", "postId"));
        assertEquals("abc", SignedOutScope.postIdIn("CommentComposerParams(postId=PostId(value=t3_abc), x=1)", "postId"));
        assertEquals("abc", SignedOutScope.postIdIn("CommentComposerParams(postId=PostId(t3_abc), x=1)", "postId"));
    }

    private static PostCommunity community(String post) throws Exception {
        return PostCommunity.of(new JSONObject(post));
    }

    private static String reason(String id, String reason) {
        return "{\"data\":{\"subredditInfoByName\":{\"__typename\":\"UnavailableSubreddit\",\"id\":\"" + id
                + "\",\"forbiddenReason\":\"" + reason + "\"}}}";
    }
}
