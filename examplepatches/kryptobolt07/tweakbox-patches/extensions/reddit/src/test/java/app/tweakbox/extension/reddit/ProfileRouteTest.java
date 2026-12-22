package app.tweakbox.extension.reddit;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileRouteTest {
    private final ProfileRoute route = new ProfileRoute("sample", 7);

    @Test public void oneProfileOnly() {
        String posts = "SubmittedPostsFeedSduiQuery(include=false, username=Sample, after=null)";
        String comments = "SubmittedCommentsQuery(name=sample, sort=NEW)";
        assertEquals("profile:7", route.classify("UserProfileDetailsQuery(username=sample)"));
        assertNull(route.classify(posts));
        assertNull(route.classify(comments));
        assertNull(route.classify("VoteMutation(id=t3_test)"));
        route.publicId = "t2_abc";
        assertEquals("profileRead:7", route.classify(posts));
        assertEquals("profileRead:7", route.classify(comments));
        assertNull(route.classify("SubmittedCommentsQuery(name=sample2)"));
        assertNull(route.classify("UserProfileDetailsQuery(username=sample, username=other)"));
        assertNull(route.classify("DynamicSearchQuery(username=sample)"));
        assertNull(route.classify("HomeFeedQuery(name=sample)"));
        assertNull(route.classify("UpdatePreferencesMutation(setting=true)"));
        assertEquals("write:", route.classify("VoteMutation(id=t3_test)"));
        assertEquals("write:", route.classify("UpdateProfileFollowStateMutation(id=t2_abc)"));
        assertEquals("track:", route.classify("RecordVisitMutation(id=t2_abc)"));
    }

    @Test public void onlyAnExplicitReasonAndIdenticalPublicIdentity() throws Exception {
        JSONObject info = new JSONObject().put("__typename", "UnavailableProfile");
        JSONObject user = new JSONObject().put("__typename", "Redditor").put("id", "t2_abc")
                .put("name", "Sample").put("profileInfo", info);
        for (String reason : new String[]{"UNDERAGE", "UNDER_VERIFIED_AGE", "LEGAL_REQUEST", "VIEWER_BLOCKED", "UNKNOWN", ""}) {
            info.put("unavailableReason", reason);
            assertFalse(route.eligible(user));
        }
        info.put("unavailableReason", "UNVERIFIED_AGE");
        assertTrue(route.eligible(user));
        assertFalse(route.eligible(user.put("isBlocked", true)));
        user.put("isBlocked", false);
        assertFalse(route.readable(user, user));
        JSONObject open = new JSONObject(user.toString()).put("profileInfo", new JSONObject().put("__typename", "Profile"));
        assertTrue(route.readable(user, open));
        assertFalse(route.readable(user, open.put("id", "t2_def")));
        assertFalse(route.readable(user, open.put("id", "t2_abc").put("name", "other")));
        assertNull(SignedOutReply.header("{\"errors\":[{}],\"data\":{\"redditorInfoByName\":{}}}", "redditorInfoByName"));
    }

    @Test public void repeatedHeadersRequireIdenticalVariablesAndLiveGrant() {
        route.publicId = "t2_abc";
        route.remember(new byte[]{1}, "public", 10);
        assertEquals("public", route.reuse(new byte[]{1}, "t2_abc", 100));
        assertNull(route.reuse(new byte[]{2}, "t2_abc", 100));
        assertNull(route.reuse(new byte[]{1}, "t2_other", 100));
        assertNull(route.reuse(new byte[]{1}, "t2_abc", 5000));
        route.publicId = null;
        assertNull(route.reuse(new byte[]{1}, "t2_abc", 100));
    }

    @Test public void targetNameExtractsSingleProfileUsernameOnly() {
        assertEquals("kryptobolt200528", ProfileRoute.targetName("UserProfileDetailsQuery(username=kryptobolt200528, include=true)"));
        assertEquals("sample", ProfileRoute.targetName("SubmittedCommentsQuery(name=sample, sort=NEW)"));
        assertNull(ProfileRoute.targetName("UserProfileDetailsQuery(username=one, username=two)"));
        assertNull(ProfileRoute.targetName("HomeFeedQuery(limit=25)"));
        assertNull(ProfileRoute.targetName(null));
    }

    @Test public void liveProfileHeaderHandledInlineWhileMissingAccountDefersToRecovery() throws Exception {
        ActivityRecovery recovery = new ActivityRecovery();
        JSONObject vars = new JSONObject().put("username", "kryptobolt200528");
        JSONObject liveData = new JSONObject().put("redditorInfoByName", new JSONObject()
                .put("__typename", "Redditor")
                .put("id", "t2_abc123")
                .put("name", "kryptobolt200528")
                .put("isProfileContentFiltered", false)
                .put("isBlocked", false));
        assertTrue(recovery.handleLiveHeaderInline(ActivityRecovery.USER, vars, liveData));
        assertEquals("t2_abc123", recovery.index("kryptobolt200528").accountId);
        assertFalse(recovery.index("kryptobolt200528").unavailable);

        JSONObject deletedData = new JSONObject().put("redditorInfoByName", new JSONObject()
                .put("__typename", "DeletedRedditor")
                .put("id", "t2_gone1"));
        assertFalse(recovery.handleLiveHeaderInline(ActivityRecovery.USER, vars, deletedData));
    }
}
