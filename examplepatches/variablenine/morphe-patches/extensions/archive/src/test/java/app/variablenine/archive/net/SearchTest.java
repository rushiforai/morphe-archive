package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import app.variablenine.archive.merge.Cursor;
import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.ShiftTesting;

/**
 * A search of the archive by itself, without a page around it: when it asks again, when
 * it stops, what becomes of an answer that nobody waited for.
 */
public class SearchTest {

    private static final String USER = "Some_User-1";

    private FakeArchive archive;
    private final List<Thread> threads = new ArrayList<>();

    @Before
    public void setUp() throws Exception {
        archive = new FakeArchive();
        ShiftTesting.pointAt(archive.base());
        for (int i = 0; i < 5; i++) archive.comment("c" + i, 1_800_000_000L - 60L * i, USER, "archived " + i);
    }

    @After
    public void tearDown() throws Exception {
        ShiftTesting.restore();
        for (Thread thread : threads) thread.join(10_000);
        archive.close();
    }

    /** The search for the comments of somebody, which whoever calls this waits for from then on. */
    private static ArcticShift.Search comments(String user) {
        return ArcticShift.search(false, user, Cursor.NEWEST);
    }

    /** Runs a search the way a page does: on a thread of its own, if it is this caller's to run. */
    private ArcticShift.Search begin(final ArcticShift.Search search) {
        if (search.claim()) {
            Thread thread = new Thread(search::run);
            threads.add(thread);
            thread.start();
        }
        return search;
    }

    private static void over(ArcticShift.Search search) throws Exception {
        search.await(TimeUnit.SECONDS.toNanos(20));
        assertTrue("the search is not over", search.isDone());
    }

    /**
     * A search whose page could not wait for it: it is run, the page leaves with the
     * promise of word while the archive has not answered, and then the archive does.
     */
    private ArcticShift.Search late(ArcticShift.Search search) throws Exception {
        archive.hold();
        begin(search);
        assertTrue(search.leaveLate(new Told()));
        archive.release();
        over(search);
        return search;
    }

    private static void eventually(String what, Callable<Boolean> done) throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!done.call()) {
            if (System.nanoTime() - until > 0) fail("never happened: " + what);
            Thread.sleep(10);
        }
    }

    /** Somebody who was promised word, and remembers what they were told. */
    private static final class Told implements ArcticShift.Late {
        final List<ArcticShift.Search> about = Collections.synchronizedList(new ArrayList<ArcticShift.Search>());

        @Override
        public void over(ArcticShift.Search search) {
            about.add(search);
        }
    }

    @Test
    public void anAnswerIsHandedToWhoeverWaitsAndNotKept() throws Exception {
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        assertEquals(5, search.page().things.size());
        assertFalse(search.page().more);
        assertNull(search.trouble());
        assertEquals(1, search.tries());
        search.leave();
        // The next one who asks is given a search of their own.
        ArcticShift.Search next = comments(USER);
        assertNotSame(search, next);
        assertFalse(next.isDone());
        next.leave();
    }

    @Test
    public void anAnswerNobodyWaitedForIsKeptAndTakenOnce() throws Exception {
        archive.hold();
        ArcticShift.Search search = begin(comments(USER));
        Told told = new Told();
        assertTrue(search.leaveLate(told));
        archive.release();
        over(search);
        eventually("word is given", () -> told.about.size() == 1);
        assertSame(search, told.about.get(0));
        // Whoever asks next is handed that answer. Large and small letters in a name are the same.
        ArcticShift.Search taken = comments(USER.toUpperCase(java.util.Locale.ROOT));
        assertSame(search, taken);
        assertTrue(taken.isDone());
        assertFalse(taken.claim());
        assertEquals(5, taken.page().things.size());
        taken.leave();
        // Once.
        ArcticShift.Search anew = comments(USER);
        assertNotSame(search, anew);
        anew.leave();
        assertEquals(1, archive.asked.size());
        assertEquals(1, told.about.size());
    }

    @Test
    public void whatIsKeptIsKeptForOneKindOfThingOfOnePersonFromOnePlace() throws Exception {
        ArcticShift.Search search = late(comments(USER));
        for (ArcticShift.Search other : new ArcticShift.Search[]{
                ArcticShift.search(true, USER, Cursor.NEWEST),
                ArcticShift.search(false, "Somebody_Else", Cursor.NEWEST),
                ArcticShift.search(false, USER, 1_700_000_000L)}) {
            assertNotSame(search, other);
            assertFalse(other.isDone());
            other.leave();
        }
        assertSame(search, comments(USER));
    }

    @Test
    public void aSearchThatEndedWithoutAnAnswerIsNotKept() throws Exception {
        archive.mode = "invalid";
        archive.hold();
        ArcticShift.Search search = begin(comments(USER));
        Told told = new Told();
        assertTrue(search.leaveLate(told));
        archive.release();
        over(search);
        eventually("word is given", () -> told.about.size() == 1);
        assertEquals(ArcticShift.Trouble.REFUSED, search.trouble());
        // Whoever asks next is not handed the failure: the archive is asked anew.
        archive.mode = "ok";
        ArcticShift.Search next = begin(comments(USER));
        assertNotSame(search, next);
        over(next);
        assertEquals(5, next.page().things.size());
        next.leave();
        assertEquals(2, archive.asked.size());
    }

    @Test
    public void aKeptAnswerIsNotKeptForever() throws Exception {
        ShiftTesting.keepFor(150);
        ArcticShift.Search search = late(comments(USER));
        Thread.sleep(400);
        ArcticShift.Search next = comments(USER);
        assertNotSame(search, next);
        next.leave();
    }

    @Test
    public void onlyAFewAnswersAreKept() throws Exception {
        List<ArcticShift.Search> kept = new ArrayList<>();
        for (int i = 0; i < 6; i++) kept.add(late(comments("user" + i)));
        // The four newest are there, the two oldest have made room.
        for (int i = 5; i >= 2; i--) assertSame("user" + i, kept.get(i), comments("user" + i));
        for (int i = 0; i < 2; i++) {
            ArcticShift.Search anew = comments("user" + i);
            assertNotSame("user" + i, kept.get(i), anew);
            anew.leave();
        }
    }

    @Test
    public void aSearchThatNobodyWaitsForIsGivenUp() throws Exception {
        archive.mode = "timeout";
        archive.hold();
        ArcticShift.Search search = begin(comments(USER));
        eventually("the archive is asked", () -> archive.asked.size() == 1);
        search.leave();
        over(search);
        assertEquals(ArcticShift.Trouble.GIVEN_UP, search.trouble());
        assertNull(search.page());
        assertEquals(1, search.tries());
        // A search that went on would ask again a moment after it is turned away.
        archive.release();
        Thread.sleep(500);
        assertEquals(1, archive.asked.size());
        // Giving up is not a failure of the archive's.
        assertTrue(ArcticShift.available());
    }

    @Test
    public void whoeverAsksAfterASearchWasGivenUpStartsAnew() throws Exception {
        // The page left before its search got to ask the archive at all.
        ArcticShift.Search search = comments(USER);
        search.leave();
        // Nobody has run it, so it is not over. The page that asks next is not handed it
        // all the same: it would wait for an answer that is never asked for.
        assertFalse(search.isDone());
        ArcticShift.Search next = comments(USER);
        assertNotSame(search, next);
        // The one that was given up ends without asking, and takes nothing of the new
        // one's with it: a third page still finds the new search to wait for.
        begin(search);
        over(search);
        assertEquals(ArcticShift.Trouble.GIVEN_UP, search.trouble());
        assertEquals(0, search.tries());
        assertEquals(0, archive.asked.size());
        assertSame(next, comments(USER));
        begin(next);
        over(next);
        assertNotNull(next.page());
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void aSearchAnotherPageStillWaitsForGoesOnWhenOneLeaves() throws Exception {
        archive.first.add("timeout");
        archive.hold();
        ArcticShift.Search search = begin(comments(USER));
        ArcticShift.Search same = comments(USER);
        assertSame(search, same);
        eventually("the archive is asked", () -> archive.asked.size() == 1);
        same.leave();
        archive.release();
        over(search);
        assertNotNull(search.page());
        assertEquals(2, search.tries());
        search.leave();
        // And when the last one leaves a search that is on its way, that is the end of it.
        archive.first.add("timeout");
        archive.hold();
        ArcticShift.Search second = begin(ArcticShift.search(true, USER, Cursor.NEWEST));
        ArcticShift.Search secondToo = ArcticShift.search(true, USER, Cursor.NEWEST);
        assertSame(second, secondToo);
        eventually("the archive is asked", () -> archive.asked.size() == 3);
        second.leave();
        secondToo.leave();
        over(second);
        assertEquals(ArcticShift.Trouble.GIVEN_UP, second.trouble());
        assertEquals(1, second.tries());
        archive.release();
        Thread.sleep(500);
        assertEquals(3, archive.asked.size());
    }

    @Test
    public void searchesThatWereGivenUpAreNoFailuresOfTheArchive() throws Exception {
        archive.mode = "timeout";
        archive.hold();
        for (int i = 0; i < 4; i++) {
            ArcticShift.Search search = begin(comments("user" + i));
            final int asked = i + 1;
            eventually("the archive is asked", () -> archive.asked.size() == asked);
            search.leave();
            over(search);
            assertEquals(ArcticShift.Trouble.GIVEN_UP, search.trouble());
            assertTrue(ArcticShift.available());
        }
        // A search that began would have been one that is over before it began, otherwise.
        ArcticShift.Search next = comments(USER);
        assertFalse(next.isDone());
        next.leave();
    }

    @Test
    public void aSearchSomebodyWasPromisedWordAboutGoesOnWhenTheOthersLeave() throws Exception {
        archive.first.add("timeout");
        archive.hold();
        ArcticShift.Search search = begin(comments(USER));
        ArcticShift.Search same = begin(comments(USER));
        assertSame(search, same);
        Told told = new Told();
        assertTrue(search.leaveLate(told));
        same.leave();
        archive.release();
        over(search);
        assertNotNull(search.page());
        assertEquals(2, search.tries());
        eventually("word is given", () -> told.about.size() == 1);
    }

    @Test
    public void wordIsNotGivenWhileAnotherPageWaitsForTheSameAnswer() throws Exception {
        archive.hold();
        ArcticShift.Search search = begin(comments(USER));
        Told told = new Told();
        assertTrue(search.leaveLate(told));
        // The person looks again while the search is on its way. That page waits for the same search.
        ArcticShift.Search same = comments(USER);
        assertSame(search, same);
        assertFalse(same.claim());
        archive.release();
        over(same);
        assertEquals(5, same.page().things.size());
        same.leave();
        // It has the answer in front of it: nobody is told to refresh, and nothing is kept.
        Thread.sleep(200);
        assertTrue(told.about.isEmpty());
        ArcticShift.Search next = comments(USER);
        assertNotSame(search, next);
        next.leave();
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void wordIsNotGivenEitherWhenThatPageIsToldWhyThereIsNoAnswer() throws Exception {
        archive.mode = "invalid";
        archive.hold();
        ArcticShift.Search search = begin(comments(USER));
        Told told = new Told();
        assertTrue(search.leaveLate(told));
        ArcticShift.Search same = comments(USER);
        assertSame(search, same);
        archive.release();
        over(same);
        assertEquals(ArcticShift.Trouble.REFUSED, same.trouble());
        same.leave();
        Thread.sleep(200);
        assertTrue(told.about.isEmpty());
    }

    @Test
    public void whoeverLeavesLateWhenTheSearchIsOverIsPromisedNothing() throws Exception {
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        Told told = new Told();
        assertFalse(search.leaveLate(told));
        assertNotNull(search.page());
        Thread.sleep(100);
        assertTrue(told.about.isEmpty());
        // Nobody was left waiting and nobody was promised anything, and still nothing is kept:
        // the answer was there for the one who waited.
        ArcticShift.Search next = comments(USER);
        assertNotSame(search, next);
        next.leave();
    }

    @Test
    public void aSearchBeginsNoFurtherTryAfterItsTime() throws Exception {
        archive.mode = "timeout";
        ShiftTesting.waits(1_000, 1_000, 1_000, 1_000, 1_000, 1_000, 1_000);
        ShiftTesting.longestSearch(2_900);
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        assertEquals(ArcticShift.Trouble.BUSY, search.trouble());
        // At 0, 1 and 2 seconds, give or take most of a second, and not at 3.
        assertEquals(3, search.tries());
        assertEquals(3, archive.asked.size());
    }

    @Test
    public void anArchiveThatSaysNoTheWayABusyOneDoesIsAskedAgainEvenIfItsWordsDoNotArrive() throws Exception {
        archive.first.add("cut422");
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        assertEquals(5, search.page().things.size());
        assertEquals(2, search.tries());
        // With words of another kind it is a question the archive does not take.
        archive.first.add("odd422");
        ArcticShift.Search other = begin(comments("Somebody_Else"));
        over(other);
        assertEquals(ArcticShift.Trouble.REFUSED, other.trouble());
        assertEquals(1, other.tries());
    }

    @Test
    public void aBusyArchiveIsKnownByAnyOfItsWordsHoweverTheyAreWritten() throws Exception {
        // The first is what the real archive said, word for word.
        String[] said = {"Timeout. Maybe slow down a bit", "The request timed out", "Please slow down", "TIMEOUT"};
        for (int i = 0; i < said.length; i++) {
            archive.words = said[i];
            archive.first.add("words422");
            ArcticShift.Search search = begin(comments("user" + i));
            over(search);
            assertNotNull(said[i], search.page());
            assertEquals(said[i], 2, search.tries());
            search.leave();
        }
        // Nothing at all is not one of them.
        archive.words = "";
        archive.first.add("words422");
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        assertEquals(ArcticShift.Trouble.REFUSED, search.trouble());
        assertEquals(1, search.tries());
    }

    @Test
    public void theStatusThatMeansARequestTookTooLongCountsAsTooBusyWhateverComesWithIt() throws Exception {
        archive.first.add("408");
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        assertEquals(5, search.page().things.size());
        assertEquals(2, search.tries());
        archive.mode = "408";
        ArcticShift.Search other = begin(comments("Somebody_Else"));
        over(other);
        assertEquals(ArcticShift.Trouble.BUSY, other.trouble());
        assertEquals(8, other.tries());
    }

    @Test
    public void aSearchThatCannotBeRunIsOverAtOnce() throws Exception {
        ArcticShift.Search search = comments(USER);
        assertTrue(search.claim());
        search.abandon();
        assertTrue(search.isDone());
        assertEquals(ArcticShift.Trouble.GIVEN_UP, search.trouble());
        assertEquals(0, search.tries());
        search.leave();
        assertNotSame(search, comments(USER));
        assertEquals(0, archive.asked.size());
        assertTrue(ArcticShift.available());
    }

    @Test
    public void aNameThatIsNoneIsNotSearchedFor() throws Exception {
        for (String name : new String[]{null, "", "a b", "a/b", "x&limit=1"}) {
            ArcticShift.Search search = ArcticShift.search(false, name, Cursor.NEWEST);
            assertTrue(search.isDone());
            assertFalse(search.claim());
            assertEquals(ArcticShift.Trouble.GIVEN_UP, search.trouble());
            search.leave();
        }
        assertEquals(0, archive.asked.size());
    }

    @Test
    public void whileTheArchiveIsLeftAloneNoSearchBeginsAndOneThatIsOnItsWayStops() throws Exception {
        // One search is turned away as by an archive that is too busy, and that takes a while.
        archive.first.add("timeout");
        archive.holdNext();
        ArcticShift.Search slow = begin(ArcticShift.search(true, USER, Cursor.NEWEST));
        eventually("the archive is asked", () -> archive.asked.size() == 1);
        // Meanwhile three other searches end without an answer, at once.
        archive.mode = "invalid";
        for (int i = 0; i < 3; i++) {
            assertTrue(ArcticShift.available());
            ArcticShift.Search search = comments("user" + i);
            assertTrue(search.claim());
            search.run();
            assertEquals(ArcticShift.Trouble.REFUSED, search.trouble());
            assertEquals(1, search.tries());
            search.leave();
        }
        assertFalse(ArcticShift.available());
        // The one that would have asked a second time does not.
        archive.release();
        over(slow);
        assertEquals(ArcticShift.Trouble.PAUSED, slow.trouble());
        assertEquals(1, slow.tries());
        // Being stopped like that is not one more search the archive left without an
        // answer: it is left alone for half a minute, and not for twice as long.
        assertTrue(ArcticShift.pauseLeft() > 25_000 && ArcticShift.pauseLeft() <= 30_000);
        // And none begins.
        ArcticShift.Search search = comments(USER);
        assertTrue(search.isDone());
        assertFalse(search.claim());
        assertEquals(ArcticShift.Trouble.PAUSED, search.trouble());
        search.leave();
        assertEquals(4, archive.asked.size());
    }

    /** A search of somebody's comments that the archive turns down, from beginning to end. */
    private static void turnedDown(String user) {
        ArcticShift.Search search = comments(user);
        assertTrue(search.claim());
        search.run();
        assertEquals(ArcticShift.Trouble.REFUSED, search.trouble());
        search.leave();
    }

    @Test
    public void theArchiveIsLeftAloneTwiceAsLongEachTimeAndFiveMinutesAtTheMost() throws Exception {
        archive.mode = "invalid";
        turnedDown("user0");
        turnedDown("user1");
        assertTrue(ArcticShift.available());
        int n = 2;
        for (long seconds : new long[]{30, 60, 120, 240, 300, 300}) {
            turnedDown("user" + n++);
            long left = ArcticShift.pauseLeft();
            assertTrue(seconds + " seconds: " + left, left > (seconds - 5) * 1_000 && left <= seconds * 1_000);
            // The time is over. How often the archive failed is not forgotten with it.
            ShiftTesting.pauseOver();
        }
        assertEquals(8, archive.asked.size());
    }

    @Test
    public void anAnswerThatComesWhileTheArchiveIsLeftAloneEndsThat() throws Exception {
        archive.holdNext();
        ArcticShift.Search slow = begin(ArcticShift.search(true, USER, Cursor.NEWEST));
        eventually("the archive is asked", () -> archive.asked.size() == 1);
        // While that answer is on its way, three other searches end without one.
        archive.mode = "invalid";
        for (int i = 0; i < 3; i++) {
            ArcticShift.Search search = comments("user" + i);
            assertTrue(search.claim());
            search.run();
            search.leave();
        }
        assertFalse(ArcticShift.available());
        assertFalse(slow.isDone());
        // An archive that answers is not one to be left alone.
        archive.release();
        over(slow);
        assertNotNull(slow.page());
        assertTrue(ArcticShift.available());
        assertEquals(0, ArcticShift.pauseLeft());
        // And the count begins anew: two more searches without an answer are not three.
        for (int i = 0; i < 2; i++) {
            ArcticShift.Search search = comments("other" + i);
            assertTrue(search.claim());
            search.run();
            assertEquals(ArcticShift.Trouble.REFUSED, search.trouble());
            search.leave();
        }
        assertTrue(ArcticShift.available());
    }

    @Test
    public void whatIsTooLargeInSmallerPiecesTooIsNotAskedForAThirdTime() throws Exception {
        archive.mode = "vast";
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        assertNull(search.page());
        assertEquals(ArcticShift.Trouble.UNREADABLE, search.trouble());
        assertEquals(2, search.tries());
        assertEquals(2, archive.asked.size());
        assertEquals("100", archive.asked.get(0).queryParameter("limit"));
        assertEquals("25", archive.asked.get(1).queryParameter("limit"));
    }

    @Test
    public void anAnswerAboutPostsShowsThatTheArchiveIsThereToo() throws Exception {
        archive.post("post1", 1_700_000_000L, "Somebody_Else", "A post");
        archive.first.addAll(Arrays.asList("invalid", "invalid"));
        turnedDown("user0");
        turnedDown("user1");
        Map<String, ArcticShift.About> about =
                ArcticShift.posts(new ArcticShift.Call(), Collections.singleton("post1"));
        assertEquals("A post", about.get("post1").title);
        // Two more searches without an answer are the first two again, and not the third and fourth.
        archive.first.addAll(Arrays.asList("invalid", "invalid"));
        turnedDown("user2");
        turnedDown("user3");
        assertTrue(ArcticShift.available());
    }

    @Test
    public void theQuestionAboutPostsIsAskedAgainOnlyWhenTheArchiveIsBusyOrBroken() throws Exception {
        archive.post("post1", 1_700_000_000L, "Somebody_Else", "A post");
        String[] modes = {"timeout", "down", "invalid", "junk"};
        int[] tries = {3, 3, 1, 1};
        for (int i = 0; i < modes.length; i++) {
            archive.asked.clear();
            archive.mode = modes[i];
            try {
                ArcticShift.posts(new ArcticShift.Call(), Collections.singleton("post1"));
                fail(modes[i] + ": an answer that is none was taken for one");
            } catch (IOException expected) {
                // No answer, as far as whoever asked is concerned.
            }
            assertEquals(modes[i], tries[i], archive.asked.size());
        }
        // None of that is a search that ended without an answer.
        assertTrue(ArcticShift.available());
        archive.mode = "ok";
        assertEquals("A post",
                ArcticShift.posts(new ArcticShift.Call(), Collections.singleton("post1")).get("post1").title);
    }

    @Test
    public void whileTheArchiveIsLeftAloneItIsNotAskedAboutPostsEither() throws Exception {
        archive.post("post1", 1_700_000_000L, "Somebody_Else", "A post");
        archive.mode = "invalid";
        for (int i = 0; i < 3; i++) turnedDown("user" + i);
        assertFalse(ArcticShift.available());
        archive.mode = "ok";
        try {
            ArcticShift.posts(new ArcticShift.Call(), Collections.singleton("post1"));
            fail("the archive was asked while it was being left alone");
        } catch (IOException expected) {
            // No answer, as far as whoever asked is concerned.
        }
        assertEquals(3, archive.asked.size());
        // What it said about a post before is known all the same, and is handed out.
        ShiftTesting.pauseOver();
        assertEquals("A post",
                ArcticShift.posts(new ArcticShift.Call(), Collections.singleton("post1")).get("post1").title);
        assertEquals(4, archive.asked.size());
        archive.mode = "invalid";
        for (int i = 3; i < 6; i++) turnedDown("user" + i);
        assertFalse(ArcticShift.available());
        assertEquals("A post",
                ArcticShift.posts(new ArcticShift.Call(), Collections.singleton("post1")).get("post1").title);
        assertEquals(7, archive.asked.size());
    }

    @Test
    public void anAnswerThatWasKeptIsHandedOutEvenWhileTheArchiveIsLeftAlone() throws Exception {
        ArcticShift.Search kept = late(comments(USER));
        archive.mode = "invalid";
        for (int i = 0; i < 3; i++) {
            ArcticShift.Search search = comments("user" + i);
            assertTrue(search.claim());
            search.run();
            search.leave();
        }
        assertFalse(ArcticShift.available());
        assertSame(kept, comments(USER));
    }

    @Test
    public void aShortBreakTheArchiveAsksForIsWaitedOutByTheSearch() throws Exception {
        archive.busyFirst = 1;
        archive.resetSeconds = 1;
        long started = System.nanoTime();
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        assertNotNull(search.page());
        assertEquals(2, search.tries());
        assertTrue("took " + tookMs, tookMs >= 1_000 && tookMs < 6_000);
        // A break is no failure, and it is over.
        assertTrue(ArcticShift.available());
    }

    @Test
    public void whileTheArchiveHasAShortBreakASecondSearchBeginsAndWaitsItOutToo() throws Exception {
        archive.busyFirst = 1;
        archive.resetSeconds = 2;
        ArcticShift.Search first = begin(comments(USER));
        eventually("the archive asks for a break", () -> ArcticShift.pauseLeft() > 0);
        ArcticShift.Search second = begin(ArcticShift.search(true, USER, Cursor.NEWEST));
        assertFalse(second.isDone());
        over(first);
        over(second);
        assertNotNull(first.page());
        assertNotNull(second.page());
        // The second did not ask while the break lasted: its first try was answered.
        assertEquals(2, first.tries());
        assertEquals(1, second.tries());
        assertEquals(3, archive.asked.size());
    }

    @Test
    public void aBreakOfMoreThanHalfAMinuteIsNotWaitedOut() throws Exception {
        archive.mode = "busy";
        archive.resetSeconds = 31;
        long started = System.nanoTime();
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        assertTrue((System.nanoTime() - started) / 1_000_000 < 3_000);
        assertEquals(ArcticShift.Trouble.RESTING, search.trouble());
        assertEquals(1, search.tries());
        assertTrue(ArcticShift.pauseLeft() > 25_000 && ArcticShift.pauseLeft() <= 31_000);
        // Until then no search begins, and none of this is a failure of the archive's.
        ArcticShift.Search next = comments(USER);
        assertTrue(next.isDone());
        assertEquals(ArcticShift.Trouble.RESTING, next.trouble());
        assertEquals(1, archive.asked.size());
        ShiftTesting.pauseOver();
        archive.mode = "invalid";
        for (int i = 0; i < 2; i++) {
            ArcticShift.Search failing = comments("user" + i);
            assertTrue(failing.claim());
            failing.run();
            failing.leave();
        }
        assertTrue(ArcticShift.available());
    }

    @Test
    public void aBreakThatEndsAfterTheSearchsOwnTimeIsNotWaitedOut() throws Exception {
        // No try would follow it. Whoever waits for the search is not kept waiting for nothing.
        archive.mode = "busy";
        archive.resetSeconds = 6;
        ShiftTesting.longestSearch(2_000);
        long started = System.nanoTime();
        ArcticShift.Search search = begin(comments(USER));
        over(search);
        long tookMs = (System.nanoTime() - started) / 1_000_000;
        assertTrue("took " + tookMs, tookMs < 4_000);
        assertEquals(ArcticShift.Trouble.RESTING, search.trouble());
        assertEquals(1, search.tries());
        assertEquals(1, archive.asked.size());
    }

    @Test
    public void aBreakWithoutANumberIsAMinuteAndOneOfDaysIsTenMinutes() throws Exception {
        archive.mode = "busy";
        // No number at all, something that is none, and a number of days.
        int[] named = {0, -1, 1_000_000};
        long[] seconds = {60, 60, 600};
        for (int i = 0; i < named.length; i++) {
            archive.resetSeconds = named[i];
            ArcticShift.Search search = begin(comments("user" + i));
            over(search);
            assertEquals(ArcticShift.Trouble.RESTING, search.trouble());
            assertEquals(1, search.tries());
            long left = ArcticShift.pauseLeft();
            assertTrue(named[i] + ": " + left, left > (seconds[i] - 5) * 1_000 && left <= seconds[i] * 1_000);
            search.leave();
            ShiftTesting.pauseOver();
        }
        assertEquals(3, archive.asked.size());
    }
}
