package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class CommunityRouteTest {
    @Test public void onlyAnOptedInMatchingPublicCommunitySkipsFirstVisitNotice() {
        CommunityRoute route = new CommunityRoute("example", 4);
        assertFalse(route.skipVisitNotice("example", true));
        route.publicId = "t5_abc";
        assertTrue(route.skipVisitNotice("Example", true));
        assertFalse(route.skipVisitNotice("example", false));
        assertFalse(route.skipVisitNotice("example2", true));
        assertFalse(route.skipVisitNotice(null, true));
    }

    @Test public void exactScopeOnly() {
        CommunityRoute route = new CommunityRoute("example", 4);
        assertEquals("community:4", route.classify("SubredditInfoByNameQuery(subredditName=Example, other=true)"));
        String feed = "SubredditFeedSduiQuery(option=false, subredditName=example)";
        assertNull(route.classify(feed));
        assertNull(route.classify("VoteMutation(id=t3_x)"));
        route.publicId = "t5_abc";
        assertEquals("communityRead:4", route.classify(feed));
        assertNull(route.classify("SubredditFeedSduiQuery(subredditName=example2)"));
        assertNull(route.classify("HomeQuery(subredditName=example)"));
        assertEquals("write:", route.classify("VoteMutation(id=t3_x)"));
        assertNull(route.classify("SetUserPreferenceMutation(value=true)"));
        assertEquals("track:", route.classify("SyncSearchHistoryMutation(id=t5_abc)"));
        assertNull(route.classify("SyncSearchHistoryMutation(id=other)"));
        assertEquals("write:", route.classify("UpdateSubredditSubscriptionsMutation(ids=[])"));
    }

    @Test public void denyUnknownAndRequireMatchingPublicCommunity() throws Exception {
        JSONObject h = new JSONObject().put("__typename", "UnavailableSubreddit");
        for (String reason : new String[]{"PRIVATE","UNDERAGE","UNDER_VERIFIED_AGE","QUARANTINED",
                "BANNED","LEGAL_BLOCK","GATED","GOLD_ONLY","UNKNOWN",""})
            assertFalse(CommunityRoute.eligible(h.put("forbiddenReason", reason)));
        assertTrue(CommunityRoute.eligible(h.put("forbiddenReason","UNVERIFIED_AGE")));
        CommunityRoute route = new CommunityRoute("example", 2);
        assertFalse(route.readable(h));
        h = new JSONObject().put("__typename", "Subreddit").put("id","t5_abc").put("name","example");
        assertTrue(route.readable(h));
        assertFalse(route.readable(h.put("name","unrelated")));
        assertFalse(route.readable(h.put("name","example").put("isQuarantined",true)));
        assertNull(CommunityRoute.header("{bad"));
    }
}
