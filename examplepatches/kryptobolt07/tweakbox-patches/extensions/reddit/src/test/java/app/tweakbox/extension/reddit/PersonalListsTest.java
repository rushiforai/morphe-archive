package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class PersonalListsTest {
    @Test public void nativeRowsRetainPostAndCommentTargets() throws Exception {
        JSONObject telemetry = new JSONObject().put("trackingContext", new JSONObject());
        ListRecord post = new ListRecord("t3_abc","t3_abc","Weekend","sam","Trips","TEXT","trail",123456,false);
        JSONObject hit = PersonalSearch.child(post,telemetry,true);
        assertEquals("SearchPost",hit.getString("__typename"));
        assertTrue(hit.getJSONObject("post").getBoolean("isSaved"));
        ListRecord comment = new ListRecord("t1_xyz","t3_abc","Weekend","","Trips","COMMENT","trail",123456,false);
        JSONObject reply = PersonalSearch.child(comment,telemetry,true);
        assertEquals("SearchComment",reply.getString("__typename"));
        assertEquals(comment.route(), reply.getJSONObject("behaviors").getJSONObject("default").getString("url"));
    }

    @Test public void capturedSavedCommentStaysInNativeSearch() throws Exception {
        JSONObject node = new JSONObject().put("__typename", "Comment").put("id", "t1_reply")
                .put("createdAt", "2026-01-01T12:00:00Z").put("score", 6)
                .put("content", new JSONObject().put("preview", "Excellent route"))
                .put("postInfo", new JSONObject().put("id", "t3_walk").put("title", "Trail map")
                        .put("subreddit", new JSONObject().put("prefixedName", "r/Trips")));
        ListRecord row = ListRecord.saved(node, true);
        assertNotNull(row);
        assertEquals("t1_reply", row.id);
        JSONObject hit = PersonalSearch.child(row, new JSONObject().put("trackingContext", new JSONObject()), true);
        assertNotNull(hit);
        assertEquals("SearchComment", hit.getString("__typename"));
        JSONObject comment = hit.getJSONObject("comment");
        assertEquals("t1_reply", comment.getString("id"));
        JSONObject author = comment.getJSONObject("authorInfo");
        assertEquals("Redditor", author.getString("__typename"));
        assertTrue(author.getJSONObject("profile").has("createdAt"));
        assertTrue(author.getJSONObject("profile").has("styles"));
        assertNotNull(comment.getJSONObject("postInfo"));
        assertNotNull(comment.getJSONObject("parent"));
    }

    @Test public void ribbonAppendsMatchingActionsOnlyOnce() throws Exception {
        JSONObject nativeTab = new JSONObject().put("id","posts").put("isSelected",true);
        JSONObject action = new JSONObject().put("__typename","SearchFilterBehavior").put("id","posts")
                .put("pane","posts").put("options",new JSONArray().put(new JSONObject().put("key","pane").put("value","posts")));
        JSONArray items = new JSONArray().put(nativeTab), actions = new JSONArray().put(action);
        JSONObject nav = new JSONObject().put("listPresentation",new JSONObject().put("items",items)).put("behaviors",actions);
        PersonalSearch.append(nav,"tbx_saved","Saved");
        PersonalSearch.append(nav,"tbx_saved","Saved");
        PersonalSearch.append(nav,"tbx_history","History");
        PersonalSearch.append(nav,"tbx_hidden","Hidden");
        PersonalSearch.append(nav,"tbx_upvoted","Upvoted");
        PersonalSearch.append(nav,"tbx_downvoted","Downvoted");
        assertEquals(6, items.length());
        assertEquals("tbx_saved", actions.getJSONObject(1).getJSONArray("options").getJSONObject(0).getString("value"));
        assertEquals("tbx_history", actions.getJSONObject(2).getString("pane"));
        assertEquals("tbx_hidden", items.getJSONObject(3).getString("id"));
        assertEquals("tbx_upvoted", items.getJSONObject(4).getString("id"));
        assertEquals("tbx_downvoted", items.getJSONObject(5).getString("id"));
        assertEquals("posts", action.getString("pane"));
        assertTrue(nativeTab.getBoolean("isSelected"));
    }

    @Test public void savedPagesAndHistoryIdsHaveExplicitBoundaries() throws Exception {
        JSONObject info = new JSONObject().put("endCursor","page2");
        JSONObject connection = new JSONObject().put("pageInfo", info);
        assertEquals("page2", SavedPages.cursor(connection, ""));
        assertNull(SavedPages.cursor(connection,"page2"));
        info.put("hasNextPage",false);
        assertNull(SavedPages.cursor(connection,""));
        assertEquals("t3_abc", PersonalLists.recentId("PostId(value=t3_abc)"));
        assertNull(PersonalLists.recentId("PostId(value=t1_abc)"));
        assertEquals("t3_abc", PersonalLists.normalizePostId("t3_abc"));
        assertEquals("t3_abc", PersonalLists.normalizePostId("abc"));
        assertEquals("t3_abc", PersonalLists.normalizePostId("PostId(value=t3_abc)"));
        assertNull(PersonalLists.normalizePostId("t1_abc"));
        assertNull(PersonalLists.normalizePostId(""));
        assertTrue(PersonalListCapture.isPrefetch(new JSONObject().put("pdpUseCase", "PREFETCH")));
        assertFalse(PersonalListCapture.isPrefetch(new JSONObject().put("pdpUseCase", "FULL")));
        assertFalse(PersonalListCapture.isPrefetch(new JSONObject()));
    }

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
        assertFalse(ExtraFeatures.startsOn(PersonalLists.HIDDEN));
        assertFalse(ExtraFeatures.startsOn(PersonalLists.UPVOTED));
        assertFalse(ExtraFeatures.startsOn(PersonalLists.DOWNVOTED));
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
        assertEquals(1000, PersonalListOptions.validLimit(PersonalLists.HIDDEN, -1));
        assertEquals(1000, PersonalListOptions.validLimit(PersonalLists.UPVOTED, -1));
        assertEquals(1000, PersonalListOptions.validLimit(PersonalLists.DOWNVOTED, -1));
        assertEquals(100, PersonalListOptions.validLimit(PersonalLists.HISTORY, -1));
        assertEquals(100, PersonalListOptions.validLimit(PersonalLists.HISTORY, 123));
        for (int limit : new int[]{20, 100, 500, 1000, 5000, 0}) {
            assertEquals(limit, PersonalListOptions.validLimit(PersonalLists.SAVED, limit));
            assertEquals(limit, PersonalListOptions.validLimit(PersonalLists.HIDDEN, limit));
            assertEquals(limit, PersonalListOptions.validLimit(PersonalLists.UPVOTED, limit));
            assertEquals(limit, PersonalListOptions.validLimit(PersonalLists.DOWNVOTED, limit));
            assertEquals(limit, PersonalListOptions.validLimit(PersonalLists.HISTORY, limit));
        }
    }

    @Test public void onlyConfirmedVotesAndHidesAreAccepted() throws Exception {
        for (String state : new String[]{"UP", "DOWN", "NONE"}) {
            JSONObject input = new JSONObject().put("postId", "t3_abc").put("voteState", state);
            JSONObject vars = new JSONObject().put("input", input);
            JSONObject result = new JSONObject().put("ok", true).put("errors", new JSONArray());
            JSONObject data = new JSONObject().put("updatePostVoteState", result);
            assertArrayEquals(new String[]{"t3_abc", state},
                    PersonalListCapture.confirmedVote("UpdatePostVoteState", vars, data));
            result.put("ok", false);
            assertNull(PersonalListCapture.confirmedVote("UpdatePostVoteState", vars, data));
            result.put("ok", true).put("errors", new JSONArray().put("denied"));
            assertNull(PersonalListCapture.confirmedVote("UpdatePostVoteState", vars, data));
            result.remove("errors");
            input.put("postId", "t1_bad");
            assertNull(PersonalListCapture.confirmedVote("UpdatePostVoteState", vars, data));
        }
        JSONObject badVoteVars = new JSONObject().put("input", new JSONObject().put("postId", "t3_abc").put("voteState", "MAYBE"));
        JSONObject okVoteData = new JSONObject().put("updatePostVoteState", new JSONObject().put("ok", true));
        assertNull(PersonalListCapture.confirmedVote("UpdatePostVoteState", badVoteVars, okVoteData));

        for (String state : new String[]{"HIDDEN", "NONE"}) {
            JSONObject input = new JSONObject().put("postId", "t3_def").put("hideState", state);
            JSONObject vars = new JSONObject().put("input", input);
            JSONObject result = new JSONObject().put("ok", true).put("errors", new JSONArray());
            JSONObject data = new JSONObject().put("updatePostHideState", result);
            assertArrayEquals(new String[]{"t3_def", state},
                    PersonalListCapture.confirmedHide("UpdatePostHideState", vars, data));
            result.put("ok", false);
            assertNull(PersonalListCapture.confirmedHide("UpdatePostHideState", vars, data));
            result.put("ok", true).put("errors", new JSONArray().put("denied"));
            assertNull(PersonalListCapture.confirmedHide("UpdatePostHideState", vars, data));
            result.remove("errors");
            input.put("postId", "bad");
            assertNull(PersonalListCapture.confirmedHide("UpdatePostHideState", vars, data));
        }
        JSONObject badHideVars = new JSONObject().put("input", new JSONObject().put("postId", "t3_def").put("hideState", "OTHER"));
        JSONObject okHideData = new JSONObject().put("updatePostHideState", new JSONObject().put("ok", true));
        assertNull(PersonalListCapture.confirmedHide("UpdatePostHideState", badHideVars, okHideData));
    }

    @Test public void privatePaneCacheBypassMatchesOnlyPrivateOptions() throws Exception {
        assertTrue(PersonalSearch.isPrivateCacheKey(searchCacheKey("posts", "tbx_history", "tbx_history")));
        assertTrue(PersonalSearch.isPrivateCacheKey(searchCacheKey("", "tbx_saved", null)));
        assertTrue(PersonalSearch.isPrivateCacheKey(searchCacheKey("", "tbx_hidden", null)));
        assertTrue(PersonalSearch.isPrivateCacheKey(searchCacheKey("", "tbx_upvoted", null)));
        assertTrue(PersonalSearch.isPrivateCacheKey(searchCacheKey("", "tbx_downvoted", null)));
        assertTrue(PersonalSearch.isPrivateCacheKey(searchCacheKey("", "", "tbx_list:tbx_history:25")));
        assertTrue(PersonalSearch.isPrivateCacheKey(searchCacheKey("", "", "tbx_list:tbx_upvoted:25")));
        assertFalse(PersonalSearch.isPrivateCacheKey(searchCacheKey("tbx_history", "posts", null)));
        assertFalse(PersonalSearch.isPrivateCacheKey(searchCacheKey("tbx_saved", "comments", null)));
        assertFalse(PersonalSearch.isPrivateCacheKey(searchCacheKey("tbx_upvoted", "posts", null)));
        assertFalse(PersonalSearch.isPrivateCacheKey("{\"variables\":{\"options\":\"tbx_history\""));
        assertFalse(PersonalSearch.isPrivateCacheKey(null));
    }

    @Test public void listOrderMapsEveryPersonalSearchPaneAndLabel() {
        java.util.List<String> reordered = PersonalListOptions.parseOrder("upvoted_index,saved_index,downvoted_index");
        assertEquals(5, reordered.size());
        assertEquals(PersonalSearch.UPVOTED, PersonalSearch.paneForList(reordered.get(0)));
        assertEquals(PersonalSearch.SAVED, PersonalSearch.paneForList(reordered.get(1)));
        assertEquals(PersonalSearch.DOWNVOTED, PersonalSearch.paneForList(reordered.get(2)));
        assertEquals(PersonalSearch.HISTORY, PersonalSearch.paneForList(reordered.get(3)));
        assertEquals(PersonalSearch.HIDDEN, PersonalSearch.paneForList(reordered.get(4)));
        for (String key : PersonalListOptions.DEFAULT_ORDER) {
            assertNotNull(PersonalSearch.paneForList(key));
            assertNotNull(PersonalSearch.labelForList(key));
        }
        assertNull(PersonalSearch.paneForList("unknown"));
        assertNull(PersonalSearch.labelForList("unknown"));
    }

    @Test public void listModesParseWithLegacyMigrationAndStayNonDestructive() {
        assertTrue(PersonalListOptions.isListKey(PersonalLists.SAVED));
        assertTrue(PersonalListOptions.isListKey(PersonalLists.HISTORY));
        assertTrue(PersonalListOptions.isListKey(PersonalLists.HIDDEN));
        assertTrue(PersonalListOptions.isListKey(PersonalLists.UPVOTED));
        assertTrue(PersonalListOptions.isListKey(PersonalLists.DOWNVOTED));
        assertFalse(PersonalListOptions.isListKey(PersonalLists.ADULT));
        assertFalse(PersonalListOptions.isListKey(PersonalLists.ARCHIVED));
        assertFalse(PersonalListOptions.isListKey(PersonalLists.AUTO_SAVE));

        assertEquals(PersonalListOptions.Mode.INDEX, PersonalListOptions.parseMode("index", false));
        assertEquals(PersonalListOptions.Mode.LIVE, PersonalListOptions.parseMode("live", true));
        assertEquals(PersonalListOptions.Mode.OFF, PersonalListOptions.parseMode("off", true));
        assertEquals(PersonalListOptions.Mode.INDEX, PersonalListOptions.parseMode(null, true));
        assertEquals(PersonalListOptions.Mode.OFF, PersonalListOptions.parseMode(null, false));
        assertEquals(PersonalListOptions.Mode.INDEX, PersonalListOptions.parseMode("bogus", true));
        assertEquals(PersonalListOptions.Mode.OFF, PersonalListOptions.parseMode("", false));

        // Both new search opt-in toggles default off.
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.KEEP_SEARCH_TAB));
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.EMPTY_SEARCH));
    }

    @Test public void canHideProtectsLastProfileAndLastSearchTab() {
        java.util.Set<String> none = java.util.Collections.emptySet();
        // Other profile: Profile={posts,comments,about}, Search={posts,media,comments}
        java.util.Set<String> hidden = new java.util.LinkedHashSet<>();
        assertTrue(PersonalListOptions.canHide(false, hidden, none, "posts"));
        hidden.add("posts");
        assertTrue(PersonalListOptions.canHide(false, hidden, none, "comments"));
        hidden.add("comments");
        // Now only "about" remains on Profile and only "media" remains on Search.
        assertFalse(PersonalListOptions.canHide(false, hidden, none, "about"));
        assertFalse(PersonalListOptions.canHide(false, hidden, none, "media"));
        // Already-hidden keys are allowed idempotently.
        assertTrue(PersonalListOptions.canHide(false, hidden, none, "posts"));

        // Own profile with active feed list: Hidden satisfies both Profile and Search.
        java.util.Set<String> active = new java.util.LinkedHashSet<>();
        active.add(PersonalLists.HIDDEN);
        java.util.Set<String> ownHidden = new java.util.LinkedHashSet<>(
                java.util.Arrays.asList("posts", "comments", "media", "about",
                        PersonalLists.SAVED, PersonalLists.HISTORY));
        assertFalse(PersonalListOptions.canHide(true, ownHidden, active, PersonalLists.HIDDEN));
        assertTrue(PersonalListOptions.canHide(true, ownHidden, none, "media"));

        // If Saved is active, Saved satisfies Search only; Hidden still protects Profile.
        active.add(PersonalLists.SAVED);
        assertFalse(PersonalListOptions.canHide(true, ownHidden, active, PersonalLists.HIDDEN));

        // Hidden tab parsing ignores invalid keys for each profile type.
        java.util.Set<String> parsedOther = PersonalListOptions.parseHidden("media, history_index, bogus, about", false);
        assertEquals(new java.util.LinkedHashSet<>(java.util.Arrays.asList("media", "about")), parsedOther);
        java.util.Set<String> parsedOwn = PersonalListOptions.parseHidden("media, history_index, bogus, about", true);
        assertEquals(new java.util.LinkedHashSet<>(
                java.util.Arrays.asList("media", PersonalLists.HISTORY, "about")), parsedOwn);
    }

    @Test public void sessionStoreHandlesOrderingDedupRemoveAdultAndAccountBind() {
        PersonalSessionStore.bind("alice");
        ListRecord r1 = new ListRecord("t3_a", "t3_a", "Alpha trail", "sam", "Trips", "TEXT", "", 100, false);
        ListRecord r2 = new ListRecord("t3_b", "t3_b", "Beta trail", "sam", "Trips", "TEXT", "", 200, true);
        ListRecord r3 = new ListRecord("t3_c", "t3_c", "Gamma hike", "alex", "Outdoor", "TEXT", "", 300, false);
        ListRecord r1Updated = new ListRecord("t3_a", "t3_a", "Alpha updated", "sam", "Trips", "TEXT", "", 400, false);

        // Initial page 1 (newest first).
        PersonalSessionStore.store("alice", PersonalLists.SAVED, java.util.Arrays.asList(r1, r2), false);
        // Page 2 (older append with duplicate t3_a ignored).
        PersonalSessionStore.store("alice", PersonalLists.SAVED, java.util.Arrays.asList(r1Updated, r3), true);
        java.util.List<ListRecord> all = PersonalSessionStore.matches(
                "alice", PersonalLists.SAVED, new String[0], 0, 10, true);
        assertEquals(3, all.size());
        assertEquals("t3_a", all.get(0).id);
        assertEquals("Alpha trail", all.get(0).title);
        assertEquals("t3_b", all.get(1).id);
        assertEquals("t3_c", all.get(2).id);

        // Adult filter hides r2 and adjusts offset properly.
        java.util.List<ListRecord> safe = PersonalSessionStore.matches(
                "alice", PersonalLists.SAVED, new String[0], 0, 10, false);
        assertEquals(2, safe.size());
        assertEquals("t3_a", safe.get(0).id);
        assertEquals("t3_c", safe.get(1).id);

        // Query + offset matching.
        java.util.List<ListRecord> offsetHits = PersonalSessionStore.matches(
                "alice", PersonalLists.SAVED, new String[]{"trail"}, 1, 10, true);
        assertEquals(1, offsetHits.size());
        assertEquals("t3_b", offsetHits.get(0).id);

        // Newer prepend moves updated duplicate to front.
        PersonalSessionStore.store("alice", PersonalLists.SAVED, java.util.Collections.singletonList(r1Updated), false);
        java.util.List<ListRecord> updated = PersonalSessionStore.matches(
                "alice", PersonalLists.SAVED, new String[]{"updated"}, 0, 10, true);
        assertEquals(1, updated.size());
        assertEquals("t3_a", updated.get(0).id);

        // Remove drops only matching id.
        PersonalSessionStore.remove("alice", PersonalLists.SAVED, "t3_b");
        assertEquals(2, PersonalSessionStore.matches("alice", PersonalLists.SAVED, new String[0], 0, 10, true).size());

        // Switching account clears previous owner's session rows.
        PersonalSessionStore.bind("bob");
        assertTrue(PersonalSessionStore.matches("alice", PersonalLists.SAVED, new String[0], 0, 10, true).isEmpty());
        assertTrue(PersonalSessionStore.matches("bob", PersonalLists.SAVED, new String[0], 0, 10, true).isEmpty());

        // Wrong owner cannot write.
        PersonalSessionStore.store("alice", PersonalLists.SAVED, java.util.Collections.singletonList(r3), false);
        assertTrue(PersonalSessionStore.matches("bob", PersonalLists.SAVED, new String[0], 0, 10, true).isEmpty());
    }

    private static String searchCacheKey(String query, String pane, String after) throws Exception {
        JSONArray options = new JSONArray();
        if (pane != null) options.put(new JSONObject().put("key", "pane").put("value", pane));
        if (after != null) options.put(new JSONObject().put("key", "after").put("value", after));
        return new JSONObject()
                .put("operationId", "op")
                .put("variables", new JSONObject().put("query", query).put("options", options))
                .toString();
    }
}
