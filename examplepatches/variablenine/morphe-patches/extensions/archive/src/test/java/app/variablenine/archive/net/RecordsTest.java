package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.Records;
import app.variablenine.archive.shift.ShiftTesting;
import app.variablenine.archive.shift.Thing;

/** The questions to the archive about single things by their ids. */
public class RecordsTest {

    private static final long THEN = 1_800_000_000L;

    private FakeArchive archive;

    @Before
    public void setUp() throws Exception {
        archive = new FakeArchive();
        ShiftTesting.pointAt(archive.base());
        archive.comment("c1", THEN, "Somebody", "what was said")
                .put("author_fullname", "t2_abc").put("parent_id", "t1_c0").put("author_flair_text", "regular");
        archive.comment("c2", THEN + 60, "Another", "more of it").put("parent_id", "t3_post1");
    }

    @After
    public void tearDown() {
        ShiftTesting.restore();
        archive.close();
    }

    private static Records.Found ask(String... ids) {
        return Records.comments(new ArcticShift.Call(), Arrays.asList(ids));
    }

    @Test
    public void commentsAreAskedAboutByIdAndAllInOneQuestion() throws Exception {
        Records.Found found = ask("c1", "c2", "c3");
        assertNull(found.trouble);
        assertEquals(0, found.left);
        assertEquals(2, found.things.size());
        Thing first = found.things.get("c1");
        assertEquals("what was said", first.body);
        assertEquals("Somebody", first.author);
        assertEquals("t2_abc", first.authorId);
        assertEquals("t1_c0", first.parentId);
        assertEquals("regular", first.authorFlair);
        assertEquals("post1", first.linkId);
        assertEquals("t3_post1", found.things.get("c2").parentId);
        assertFalse(found.things.containsKey("c3"));

        assertEquals(1, archive.asked.size());
        assertEquals("/api/comments/ids", archive.asked.get(0).encodedPath());
        assertEquals("c1,c2,c3", archive.asked.get(0).queryParameter("ids"));
        // No more of a record than is used: a whole one is seven times the size.
        assertEquals("id,author,author_fullname,author_flair_text,created_utc,distinguished,retrieved_on,score,"
                + "body,link_id,parent_id", archive.asked.get(0).queryParameter("fields"));
    }

    @Test
    public void onlyWhatWasAskedAboutIsTakenFromAnAnswer() throws Exception {
        // An archive that answers with something else as well, whatever its reason.
        archive.anyId = true;
        Records.Found found = ask("c1");
        assertEquals(Collections.singleton("c1"), found.things.keySet());
    }

    @Test
    public void whatTheArchiveSaidIsRememberedAndNotAskedAgain() throws Exception {
        ask("c1", "c3");
        assertEquals(1, archive.asked.size());
        // What it has is known from now on, and so is that it lacks the other, for a while.
        Records.Found again = ask("c1", "c3");
        assertEquals(1, archive.asked.size());
        assertEquals("what was said", again.things.get("c1").body);
        assertFalse(again.things.containsKey("c3"));
        assertNull(again.trouble);

        // Only what is new is asked about.
        ask("c1", "c2", "c3");
        assertEquals(2, archive.asked.size());
        assertEquals("c2", archive.asked.get(1).queryParameter("ids"));
    }

    @Test
    public void thatTheArchiveLacksAThingIsNotRememberedForGood() throws Exception {
        ShiftTesting.rememberMissingFor(0);
        ask("c3");
        // It takes a new thing in a little after Reddit shows it.
        archive.comment("c3", THEN + 120, "Late", "just in");
        assertEquals("just in", ask("c3").things.get("c3").body);
        assertEquals(2, archive.asked.size());
    }

    @Test
    public void anIdTheArchiveWouldNotTakeIsLeftOutOfTheQuestion() throws Exception {
        // One such id and it turns the whole question down.
        Records.Found found = ask("c1", "3w5e11264sgsg", "zzzzzzzzzzzzz", "abcdefghijklmn", "C1", "t1_c2", "", "0c1",
                "c-1", null);
        assertNull(found.trouble);
        assertEquals(Collections.singleton("c1"), found.things.keySet());
        assertEquals("c1", archive.asked.get(0).queryParameter("ids"));

        // The largest number it takes, and the smallest.
        assertTrue(Thing.isNumber("3w5e11264sgsf"));
        assertFalse(Thing.isNumber("3w5e11264sgsg"));
        assertTrue(Thing.isNumber("zzzzzzzzzzzz"));
        assertTrue(Thing.isNumber("0"));
        assertFalse(Thing.isNumber("00"));
        assertFalse(Thing.isNumber("4000000000000"));
    }

    @Test
    public void nothingIsAskedWhenThereIsNothingToAskAbout() throws Exception {
        assertTrue(ask().things.isEmpty());
        assertTrue(ask("not an id").things.isEmpty());
        assertEquals(0, archive.asked.size());
    }

    @Test
    public void moreThanOneQuestionHoldsIsLeftForAnotherTime() throws Exception {
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < 320; i++) ids.add("x" + Integer.toString(i, 36));
        ids.add(3, "c1");
        Records.Found found = Records.comments(new ArcticShift.Call(), ids);
        assertEquals(21, found.left);
        assertNull(found.trouble);
        assertEquals(Collections.singleton("c1"), found.things.keySet());
        assertEquals(300, archive.asked.get(0).queryParameter("ids").split(",").length);
        // The first of them are the ones asked about: they are at the top of the page.
        assertTrue(archive.asked.get(0).queryParameter("ids").startsWith("x0,x1,x2,c1,x3,"));
    }

    @Test
    public void aBusyOrBrokenArchiveIsAskedThreeTimesAndThenTheAnswerSaysWhy() throws Exception {
        String[] modes = {"timeout", "down", "invalid", "junk"};
        int[] tries = {3, 3, 1, 1};
        ArcticShift.Trouble[] why = {ArcticShift.Trouble.BUSY, ArcticShift.Trouble.DOWN,
                ArcticShift.Trouble.REFUSED, ArcticShift.Trouble.UNREADABLE};
        for (int i = 0; i < modes.length; i++) {
            ShiftTesting.pointAt(archive.base());
            archive.asked.clear();
            archive.mode = modes[i];
            Records.Found found = ask("c1");
            assertEquals(modes[i], why[i], found.trouble);
            assertTrue(modes[i], found.things.isEmpty());
            assertEquals(modes[i], tries[i], archive.asked.size());
        }
    }

    @Test
    public void anArchiveThatIsBusyAtFirstAnswersTheSameQuestionAMomentLater() throws Exception {
        archive.first.addAll(Arrays.asList("timeout", "down"));
        Records.Found found = ask("c1");
        assertNull(found.trouble);
        assertEquals("what was said", found.things.get("c1").body);
        assertEquals(3, archive.asked.size());
    }

    @Test
    public void questionsWithoutAnAnswerCountAgainstTheArchiveAndOneWithAnAnswerClearsThat() throws Exception {
        archive.mode = "down";
        ask("c1");
        ask("c1");
        assertTrue(ArcticShift.available());
        archive.mode = "ok";
        assertNull(ask("c1").trouble);
        archive.mode = "down";
        ask("c2");
        ask("c2");
        assertTrue(ArcticShift.available());
        ask("c2");
        // Three in a row: it is left alone for a while, and what is known is handed out all the same.
        assertFalse(ArcticShift.available());
        int asked = archive.asked.size();
        Records.Found found = ask("c1", "c2");
        assertEquals(ArcticShift.Trouble.PAUSED, found.trouble);
        assertEquals("what was said", found.things.get("c1").body);
        assertFalse(found.things.containsKey("c2"));
        assertEquals(asked, archive.asked.size());
    }

    @Test
    public void aQuestionThatWasGivenUpIsNoFailureOfTheArchive() throws Exception {
        archive.mode = "down";
        for (int i = 0; i < 5; i++) {
            ArcticShift.Call call = new ArcticShift.Call();
            call.cancel();
            Records.Found found = Records.comments(call, Collections.singleton("c1"));
            assertEquals(ArcticShift.Trouble.GIVEN_UP, found.trouble);
        }
        assertTrue(ArcticShift.available());
        assertEquals(0, archive.asked.size());
    }

    @Test
    public void aBreakTheArchiveAsksForIsKeptAndIsNoFailureOfIts() throws Exception {
        archive.resetSeconds = 120;
        archive.mode = "busy";
        assertEquals(ArcticShift.Trouble.RESTING, ask("c1").trouble);
        assertEquals(1, archive.asked.size());
        archive.mode = "ok";
        // Not asked again before the break is over.
        assertEquals(ArcticShift.Trouble.RESTING, ask("c1").trouble);
        assertEquals(1, archive.asked.size());
        ShiftTesting.pauseOver();
        assertNull(ask("c1").trouble);
    }

    @Test
    public void theRecordOfAPostIsAskedForWhole() throws Exception {
        JSONObject post = archive.post("p1", THEN, "Somebody", "A title");
        post.put("selftext", "the text").put("removed_by_category", "moderator");
        post.put("_meta", new JSONObject().put("retrieved_2nd_on", THEN + 130_000).put("was_deleted_later", true)
                .put("removal_type", "moderator").put("is_edited", true));
        Records.Post found = Records.post(new ArcticShift.Call(), "p1");
        assertNull(found.trouble);
        assertEquals("the text", found.thing.selftext);
        // What became of it is in the part of a record that cannot be asked for by name.
        assertTrue(found.thing.deletedLater);
        assertEquals("moderator", found.thing.archiveRemovalType);
        assertTrue(found.thing.changed);
        assertEquals("/api/posts/ids", archive.asked.get(0).encodedPath());
        assertEquals("p1", archive.asked.get(0).queryParameter("ids"));
        assertNull(archive.asked.get(0).queryParameter("fields"));

        // And remembered.
        assertNotNull(Records.post(new ArcticShift.Call(), "p1").thing);
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void aPostTheArchiveLacksIsNoneAndThatIsRememberedForAWhile() throws Exception {
        Records.Post none = Records.post(new ArcticShift.Call(), "p2");
        assertNull(none.thing);
        assertNull(none.trouble);
        Records.post(new ArcticShift.Call(), "p2");
        assertEquals(1, archive.asked.size());
        // An id that is none is not asked about at all.
        assertNull(Records.post(new ArcticShift.Call(), "p-2").thing);
        assertEquals(1, archive.asked.size());

        archive.mode = "junk";
        Records.Post failed = Records.post(new ArcticShift.Call(), "p3");
        assertNull(failed.thing);
        assertEquals(ArcticShift.Trouble.UNREADABLE, failed.trouble);
    }

    @Test
    public void aRecordThatNamesAnotherPostThanWasAskedForIsNotTaken() throws Exception {
        archive.post("p9", THEN, "Somebody", "Another post");
        archive.anyId = true;
        assertNull(Records.post(new ArcticShift.Call(), "p1").thing);
    }
}
