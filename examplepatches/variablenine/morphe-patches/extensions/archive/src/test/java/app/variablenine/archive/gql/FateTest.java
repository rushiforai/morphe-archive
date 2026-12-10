package app.variablenine.archive.gql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.variablenine.archive.shift.ShiftTesting;
import app.variablenine.archive.shift.Thing;

/**
 * The words in front of a row, for every pairing of what Reddit says today and what the
 * archive saw. The rule behind all of them: say what is known, and no more.
 */
public class FateTest {

    private static final long CREATED = 1_800_000_000L;

    @Before
    public void setTheTime() {
        ShiftTesting.setTheTime();
    }

    @After
    public void restoreTheClock() {
        ShiftTesting.restore();
    }

    /** A comment as the archive stores it when nothing happened to it. */
    private static JSONObject comment() throws Exception {
        return new JSONObject().put("id", "c1").put("created_utc", CREATED).put("author", "someone")
                .put("body", "what was written").put("link_id", "t3_p1").put("subreddit", "test")
                .put("retrieved_on", CREATED + 4000);
    }

    /** A post as the archive stores it when nothing happened to it. */
    private static JSONObject post() throws Exception {
        return new JSONObject().put("id", "p1").put("created_utc", CREATED).put("author", "someone")
                .put("title", "A title").put("selftext", "what was written").put("is_self", true)
                .put("subreddit", "test").put("removed_by_category", JSONObject.NULL)
                .put("retrieved_on", CREATED + 4000);
    }

    /** The archive looked again later and found the thing as before. */
    private static JSONObject again(JSONObject o) throws Exception {
        return o.put("_meta", new JSONObject().put("retrieved_2nd_on", CREATED + 130_000));
    }

    /** The archive looked again later and found the thing gone. */
    private static JSONObject goneLater(JSONObject o, String how) throws Exception {
        JSONObject meta = new JSONObject().put("retrieved_2nd_on", CREATED + 130_000).put("was_deleted_later", true);
        if (how != null) meta.put("removal_type", how);
        return o.put("_meta", meta);
    }

    /** The archive found the thing gone at first, and there again later. */
    private static JSONObject backLater(JSONObject o, String how) throws Exception {
        return o.put("_meta", new JSONObject().put("retrieved_2nd_on", CREATED + 130_000)
                .put("was_initially_deleted", true).put("removal_type", how));
    }

    /** Reddit was not asked, or did not answer. */
    private static Fate unasked(JSONObject archived) {
        return Fate.of(thing(archived), new Notes());
    }

    /** Reddit was asked and returned nothing for the thing. */
    private static Fate gone(JSONObject archived) {
        Thing thing = thing(archived);
        Notes notes = new Notes();
        notes.asked.add(thing.id);
        return Fate.of(thing, notes);
    }

    /** Reddit was asked and returned this. */
    private static Fate now(JSONObject archived, String says) throws Exception {
        Thing thing = thing(archived);
        Notes notes = new Notes();
        notes.asked.add(thing.id);
        notes.now.put(thing.id, new JSONObject(says));
        return Fate.of(thing, notes);
    }

    private static Thing thing(JSONObject archived) {
        return archived.has("title") ? Thing.post(archived) : Thing.comment(archived);
    }

    /**
     * What Reddit says about a comment that is up.
     *
     * @param changes names and values that differ from that, in turn. A null value is JSON's null.
     */
    private static String commentNow(Object... changes) throws Exception {
        JSONObject now = new JSONObject().put("__typename", "Comment").put("id", "t1_c1").put("isRemoved", false)
                .put("isAdminTakedown", false).put("removedByCategory", JSONObject.NULL)
                .put("content", new JSONObject().put("preview", "text"));
        for (int i = 0; i < changes.length; i += 2) {
            now.put((String) changes[i], changes[i + 1] == null ? JSONObject.NULL : changes[i + 1]);
        }
        return now.toString();
    }

    private static String postNow(String category) {
        return "{\"__typename\":\"SubredditPost\",\"id\":\"t3_p1\",\"removedByCategory\":" + category + "}";
    }

    private static void says(String words, Fate fate) {
        assertEquals("[" + words + "] ", fate.label);
    }

    @Test
    public void aCommentThatIsUpIsOnlyNotShown() throws Exception {
        Fate fate = now(comment(), commentNow());
        says("Not shown on profile", fate);
        assertTrue(fate.live);
        assertFalse(fate.removed);
        // Whatever the archive saw once: Reddit shows it today.
        says("Not shown on profile", now(goneLater(comment(), "removed"), commentNow()));
    }

    @Test
    public void redditsOwnWordAboutACommentIsTaken() throws Exception {
        says("Deleted by author", now(comment(), commentNow("removedByCategory", "DELETED", "content", null)));
        Fate moderator = now(comment(), commentNow("removedByCategory", "MODERATOR", "isRemoved", true));
        says("Removed by moderators", moderator);
        assertTrue(moderator.removed);
        assertFalse(moderator.live);
        says("Removed by Reddit", now(comment(), commentNow("removedByCategory", "REDDIT")));
        says("Removed by Reddit", now(comment(), commentNow("isAdminTakedown", true, "isRemoved", true)));
        // Removed, and Reddit does not say by whom: it is never put down to a moderator.
        says("Removed by moderators or a filter", now(comment(), commentNow("isRemoved", true, "content", null)));
        says("Removed", now(comment(), commentNow("removedByCategory", "SOMETHING_NEW")));
    }

    @Test
    public void theArchiveFillsInWhatRedditLeavesOpenAboutAComment() throws Exception {
        says("Removed by Reddit", now(goneLater(comment(), "removed by reddit"), commentNow("isRemoved", true)));
        says("Removed by Reddit", now(comment().put("removal_reason", "legal"), commentNow("isRemoved", true)));
        // Removed first and deleted by its author after: known only because the archive looked in between.
        Fate both = now(goneLater(comment(), "removed"),
                commentNow("removedByCategory", "DELETED", "content", null));
        says("Removed by moderators or a filter, then deleted by author", both);
        assertTrue(both.removed);
        says("Deleted by author", now(goneLater(comment(), "deleted"),
                commentNow("removedByCategory", "DELETED", "content", null)));
    }

    @Test
    public void aCommentThatRedditNoLongerReturnsIsNotCalledDeleted() throws Exception {
        String shell = "{\"__typename\":\"DeletedComment\",\"id\":\"t1_c1\"}";
        // The shell Reddit leaves is the same for a deleted comment and a removed one.
        says("Removed or deleted", now(comment(), shell));
        says("Removed or deleted", gone(again(comment())));
        says("Removed or deleted", now(comment(), commentNow("content", null)));
        assertFalse(gone(comment()).removed);
        // Unless the archive saw what happened.
        says("Deleted by author", now(goneLater(comment(), "deleted"), shell));
        says("Removed by moderators or a filter", gone(goneLater(comment(), "removed")));
        says("Removed by Reddit", gone(goneLater(comment(), "removed by reddit")));
        says("Removed", gone(goneLater(comment(), "something new")));
        says("Removed or deleted", gone(goneLater(comment(), null)));
        says("Removed by Reddit", gone(comment().put("removal_reason", "legal")));
    }

    @Test
    public void withoutRedditsAnswerOnlyTheArchivesLastWordCounts() throws Exception {
        says("From the archive", unasked(comment()));
        says("From the archive", unasked(again(comment())));
        // Whatever the archive saw is said to be the archive's word.
        says("Deleted by author, per the archive", unasked(goneLater(comment(), "deleted")));
        Fate removed = unasked(goneLater(comment(), "removed"));
        says("Removed by moderators or a filter, per the archive", removed);
        assertTrue(removed.removed);
        says("Removed by Reddit, per the archive", unasked(goneLater(comment(), "removed by reddit")));
        says("Removed or deleted, per the archive", unasked(goneLater(comment(), null)));
        // Gone at first and back later: it is there, as far as the archive knows.
        says("From the archive", unasked(backLater(comment(), "removed")));
        says("Removed by Reddit, per the archive", unasked(comment().put("removal_reason", "legal")));
        // Seen once, minutes old, and removed by then: whether it stayed that way is not known.
        Fate early = unasked(comment().put("body", "[removed]"));
        says("Removed by moderators or a filter, per the archive's first look", early);
        assertFalse(early.removed);
        says("Removed by Reddit, per the archive's first look",
                unasked(comment().put("body", "[ Removed by Reddit ]")));
        // Deleted is deleted, whenever it was seen.
        says("Deleted by author, per the archive", unasked(comment().put("body", "[deleted]")));
        says("Deleted by author, per the archive", unasked(again(comment().put("body", "[deleted]"))));
        // An answer that is not understood counts as no answer.
        says("From the archive", now(comment(), "{\"__typename\":\"SomethingNew\",\"id\":\"t1_c1\"}"));
        says("From the archive", now(comment(), "{\"id\":\"t1_c1\"}"));
    }

    @Test
    public void aPostThatIsUpIsOnlyNotShown() throws Exception {
        Fate fate = now(post(), postNow("null"));
        says("Not shown on profile", fate);
        assertTrue(fate.live);
        says("Not shown on profile", now(post(), "{\"__typename\":\"ProfilePost\",\"id\":\"t3_p1\"}"));
        // Caught by a filter when it was new, and let through since.
        says("Not shown on profile", now(post().put("removed_by_category", "reddit"), postNow("null")));
    }

    @Test
    public void redditsOwnWordAboutAPostIsTaken() throws Exception {
        says("Deleted by author", now(post(), "{\"__typename\":\"DeletedSubredditPost\",\"id\":\"t3_p1\"}"));
        says("Deleted by author", now(post(), postNow("\"AUTHOR\"")));
        says("Deleted by author", now(post(), postNow("\"DELETED\"")));
        says("Removed by moderators", now(post(), postNow("\"MODERATOR\"")));
        says("Filtered by AutoModerator", now(post(), postNow("\"AUTOMOD_FILTERED\"")));
        says("Removed by Reddit's filters", now(post(), postNow("\"REDDIT\"")));
        for (String staff : new String[]{"ANTI_EVIL_OPS", "COMMUNITY_OPS", "CONTENT_TAKEDOWN", "COPYRIGHT_TAKEDOWN",
                "TRADEMARK_TAKEDOWN", "LEGAL_OPERATIONS", "SOME_FUTURE_TAKEDOWN"}) {
            says("Removed by Reddit", now(post(), postNow("\"" + staff + "\"")));
        }
        Fate odd = now(post(), postNow("\"SOMETHING_NEW\""));
        says("Removed", odd);
        assertTrue(odd.removed);
    }

    @Test
    public void theArchiveFillsInWhatRedditLeavesOpenAboutAPost() throws Exception {
        says("Removed by moderators", now(again(post().put("removed_by_category", "moderator")),
                postNow("\"SOMETHING_NEW\"")));
        says("Removed by Reddit's filters, then deleted by author", now(post().put("removed_by_category", "reddit"),
                "{\"__typename\":\"DeletedSubredditPost\",\"id\":\"t3_p1\"}"));
        says("Removed by moderators, then deleted by author", now(goneLater(post(), "moderator"),
                postNow("\"DELETED\"")));
        says("Deleted by author", now(goneLater(post(), "deleted"), postNow("\"DELETED\"")));
        // Removed within a minute of being posted: no person is that quick.
        JSONObject quick = post().put("removed_by_category", "moderator").put("retrieved_on", CREATED + 20);
        says("Removed by moderators, probably automatically", now(quick, postNow("\"MODERATOR\"")));
        says("Removed by moderators, probably automatically", gone(quick));
        JSONObject slow = post().put("removed_by_category", "moderator").put("retrieved_on", CREATED + 900);
        says("Removed by moderators", now(slow, postNow("\"MODERATOR\"")));
    }

    @Test
    public void aPostThatRedditNoLongerReturns() throws Exception {
        says("Removed or deleted", gone(again(post())));
        says("Removed by Reddit's filters", gone(post().put("removed_by_category", "reddit")));
        says("Filtered by AutoModerator", gone(goneLater(post(), "automod_filtered")));
        says("Removed by Reddit", gone(goneLater(post(), "anti_evil_ops")));
        says("Deleted by author", gone(goneLater(post(), "deleted")));
        says("Removed by moderators or a filter", gone(post().put("selftext", "[removed]")));
        says("Removed by Reddit", gone(post().put("selftext", "[ Removed by Reddit on account of violating the [content policy](/help/contentpolicy). ]")));
        // Gone at first and back at the archive's second look, and gone again since: nobody recorded why.
        says("Removed or deleted", gone(backLater(post().put("removed_by_category", "reddit"), "reddit")));
    }

    @Test
    public void aPostWithoutRedditsAnswer() throws Exception {
        says("From the archive", unasked(post()));
        says("Removed by moderators, per the archive", unasked(goneLater(post(), "moderator")));
        says("Removed by moderators, per the archive", unasked(again(post().put("removed_by_category", "moderator")
                .put("retrieved_on", CREATED + 900))));
        says("Deleted by author, per the archive", unasked(goneLater(post(), "author")));
        // Removed in its first minutes and never looked at again: such removals are often undone.
        Fate early = unasked(post().put("removed_by_category", "reddit"));
        says("Removed by Reddit's filters, per the archive's first look", early);
        assertFalse(early.removed);
        says("Removed by moderators, per the archive's first look",
                unasked(post().put("removed_by_category", "moderator").put("retrieved_on", CREATED + 30)));
        says("Deleted by author, per the archive", unasked(post().put("removed_by_category", "deleted")));
        // Removed at first and seen up again later: nothing happened to it, as far as the archive knows.
        says("From the archive", unasked(backLater(post().put("removed_by_category", "reddit"), "reddit")));
        // Kept from this person, or a kind of answer that is not known: no answer about the post itself.
        says("From the archive", now(post(), "{\"__typename\":\"UnavailablePost\",\"id\":\"t3_p1\"}"));
        says("From the archive", now(post(), "{\"__typename\":\"SomethingNewPost\",\"id\":\"t3_p1\"}"));
    }
}
