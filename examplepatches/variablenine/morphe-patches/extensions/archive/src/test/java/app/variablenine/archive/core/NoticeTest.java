package app.variablenine.archive.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Which messages are shown, and which are held back because they were shown a moment ago. */
public class NoticeTest {

    @Before
    public void setUp() {
        Notice.forget();
    }

    @After
    public void tearDown() {
        Notice.forget();
    }

    @Test
    public void theSameMessageIsNotShownTwiceInHalfAMinute() {
        assertTrue(Notice.due("one", 1_000));
        assertFalse(Notice.due("one", 1_001));
        assertFalse(Notice.due("one", 30_999));
        assertTrue(Notice.due("one", 31_000));
        // Counted from when it was last shown, not from when it was last held back.
        assertFalse(Notice.due("one", 60_999));
        assertTrue(Notice.due("one", 61_000));
    }

    @Test
    public void anotherMessageIsNotHeldBackByTheOneBefore() {
        // A page says that the archive has not answered yet, and a moment later the answer is there.
        assertTrue(Notice.due("not yet", 1_000));
        assertTrue(Notice.due("answered", 1_500));
        assertFalse(Notice.due("not yet", 2_000));
        assertFalse(Notice.due("answered", 2_000));
    }

    @Test
    public void onlyAnAppThatCanBeSeenIsInFrontOfSomebody() {
        // Android's numbers for how much an app matters at the moment, from the reference of
        // ActivityManager.RunningAppProcessInfo. Smaller is more important, and still this
        // is not a range: 125 lies between two numbers that count.
        assertTrue(Notice.inFront(100));    // at the top of the screen
        assertTrue(Notice.inFront(200));    // visible behind something else
        assertTrue(Notice.inFront(0));      // never filled in
        assertFalse(Notice.inFront(125));   // goes on with something while the person is elsewhere
        assertFalse(Notice.inFront(230));   // perceptible, not visible
        assertFalse(Notice.inFront(300));   // only a service runs
        assertFalse(Notice.inFront(325));   // at the top of a screen that is off
        assertFalse(Notice.inFront(350));   // kept because it cannot save its state
        assertFalse(Notice.inFront(400));   // kept for later
        assertFalse(Notice.inFront(1_000)); // gone
    }

    @Test
    public void onlyTheLastFewMessagesAreRemembered() {
        for (int i = 0; i < 30; i++) assertTrue(Notice.due("message " + i, 1_000 + i));
        // The newest are still held back, the oldest are shown again.
        assertFalse(Notice.due("message 29", 2_000));
        assertFalse(Notice.due("message 10", 2_000));
        assertTrue(Notice.due("message 0", 2_000));
    }
}
