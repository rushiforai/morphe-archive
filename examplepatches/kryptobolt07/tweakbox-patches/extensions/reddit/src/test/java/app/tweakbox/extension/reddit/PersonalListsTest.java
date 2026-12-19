package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class PersonalListsTest {
    @Test public void savedPostAndCommentHaveDifferentFiltersAndTargets() throws Exception {
        JSONObject post = new JSONObject().put("id", "abc").put("title", "Weekend hike")
                .put("subreddit", "Trips").put("author", "sam").put("created_utc", 123456).put("is_self", true)
                .put("selftext", "map and shoes");
        ListRecord item = ListRecord.saved(ArchiveModel.card(post, null, false, ArchiveModel.NO_ICONS), false);
        assertTrue(item.matches(new String[]{"hike","sam","shoes"}, "trips", "TEXT", null));
        assertFalse(item.matches(new String[]{"hike"}, null, "IMAGE", null));
        assertFalse(item.matches(new String[]{"hike"}, "elsewhere", null, null));
        JSONObject node = new JSONObject().put("id","t1_xyz").put("content", new JSONObject().put("preview","trail"))
                .put("postInfo", new JSONObject().put("title","Day one").put("id","t3_abc"));
        ListRecord comment = ListRecord.saved(node,true);
        assertTrue(comment.matches(new String[]{"trail"}, null, "COMMENT", null));
        assertTrue(comment.route().endsWith("/abc/_/xyz/"));
        assertNull(ListRecord.saved(node.put("id","t1_../x"),true));
    }

    @Test public void historyCannotAssumeUnknownRatingsAreSafe() throws Exception {
        JSONObject node = new JSONObject().put("id","t3_abc").put("postTitle","A");
        assertNull(ListRecord.history(node));
        assertTrue(ListRecord.history(node.put("isNsfw",true)).adult);
        assertFalse(ListRecord.history(node.put("isNsfw",false)).adult);
        assertNull(ListRecord.history(node.put("isAdminTakedown",true)));
        assertFalse(ExtraFeatures.startsOn(PersonalLists.HISTORY));
        assertFalse(ExtraFeatures.startsOn(PersonalLists.ADULT));
        assertFalse(ExtraFeatures.startsOn(PersonalLists.SAVED));
    }

    @Test public void archiveProjectionSupportsSearch() throws Exception {
        JSONObject raw = new JSONObject("{'id':'abc','title':'Lost','selftext':'trail','subreddit':'Trips','author':'Sam'}");
        assertTrue(ListRecord.archived(raw).matches(new String[]{"trail","sam"}, "Trips", null, null));
        assertNull(ListRecord.archived(raw.put("is_admin_takedown",true)));
        assertFalse(ExtraFeatures.startsOn(PersonalLists.ARCHIVED));
        assertFalse(ExtraFeatures.startsOn(PersonalLists.AUTO_SAVE));
    }

    @Test public void onlyConfirmedUnsavesRemoveTheMatchingKind() throws Exception {
        for (boolean comment : new boolean[]{true, false}) {
            String op = comment ? "UpdateCommentSaveState" : "UpdatePostSaveState";
            String id = comment ? "t1_xyz" : "t3_abc";
            JSONObject input = new JSONObject().put(comment ? "commentId" : "postId", id).put("saveState", "NONE");
            JSONObject vars = new JSONObject().put("input", input);
            JSONObject result = new JSONObject().put("ok", true).put("errors", new JSONArray());
            JSONObject data = new JSONObject().put(comment ? "updateCommentSaveState" : "updatePostSaveState", result);
            assertEquals(id, PersonalListCapture.unsavedId(op, vars, data));
            result.put("ok", false);
            assertNull(PersonalListCapture.unsavedId(op, vars, data));
            result.put("ok", true).put("errors", new JSONArray().put("denied"));
            assertNull(PersonalListCapture.unsavedId(op, vars, data));
            result.remove("errors");
            input.put("saveState", "SAVED");
            assertNull(PersonalListCapture.unsavedId(op, vars, data));
        }
    }

    @Test public void limitsAndSwitchesAreIsolatedAndStaleActionsCannotMoveBetweenAccounts() {
        String saved = PersonalLists.SAVED, history = PersonalLists.HISTORY;
        assertNotEquals(PersonalListOptions.scoped("a", saved), PersonalListOptions.scoped("b", saved));
        assertNotEquals(PersonalListOptions.scoped("a", saved), PersonalListOptions.scoped("a", history));
        assertFalse(PersonalListOptions.canChange(null, null, true));
        assertFalse(PersonalListOptions.canChange("a", "b", true));
        assertFalse(PersonalListOptions.canChange("a", "a", false));
        assertTrue(PersonalListOptions.canChange("a", "a", true));
    }

    @Test public void savedAndHistoryKeepSeparateDefaultsAndExplicitUnlimited() {
        assertEquals(1000, PersonalListOptions.validLimit(PersonalLists.SAVED, -1));
        assertEquals(100, PersonalListOptions.validLimit(PersonalLists.HISTORY, -1));
        assertEquals(100, PersonalListOptions.validLimit(PersonalLists.HISTORY, 123));
        for (int limit : new int[]{20, 100, 500, 1000, 5000, 0}) {
            assertEquals(limit, PersonalListOptions.validLimit(PersonalLists.SAVED, limit));
            assertEquals(limit, PersonalListOptions.validLimit(PersonalLists.HISTORY, limit));
        }
    }
}
