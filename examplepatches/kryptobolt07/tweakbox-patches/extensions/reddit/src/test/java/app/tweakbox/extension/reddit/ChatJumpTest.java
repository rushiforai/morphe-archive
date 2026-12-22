package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChatJumpTest {
    private static ChatJump jump(int newer) { return new ChatJump("!room", "$target", newer); }

    @Test public void finalFullPageStillOwnsItsDelayedNativeAnchor() {
        ChatJump jump = jump(30);
        long now = System.currentTimeMillis();
        assertFalse(jump.count(0, now));
        assertTrue(jump.count(30, now + 10));
        assertTrue(jump.over());
        assertTrue(jump.centers("$target", now + 100));
        assertFalse(jump.centers("$other", now + 100));
        assertFalse(jump.centers("$target", now + 2000));
        assertFalse(jump(30).centers("$target", now + 20000));
    }

    @Test public void sendsAgainWhenLaterMessagesArrive() {
        ChatJump jump = jump(100);
        assertFalse(jump.count(-1, 1000));
        assertFalse(jump.loaded());
        assertFalse(jump.count(0, 1100));
        assertTrue(jump.loaded());
        assertFalse(jump.settled(1200));
        assertTrue(jump.count(50, 1300));
        assertTrue(jump.settled(1300));
        assertFalse(jump.count(90, 1400));
    }

    @Test public void leavesAChatAloneThatHadEverything() {
        ChatJump jump = jump(100);
        assertFalse(jump.count(40, 1000));
        assertTrue(jump.settled(1000));
        assertFalse(jump.count(80, 1100));
    }

    @Test public void doesNotWaitAtTheEndOfAChat() {
        ChatJump jump = jump(2);
        assertFalse(jump.count(2, 1000));
        assertTrue(jump.settled(1000));
    }

    @Test public void stopsBeforeTheUserScrollsOn() {
        ChatJump jump = jump(100);
        assertFalse(jump.count(0, 1000));
        assertTrue(jump.settled(1800));
        assertFalse(jump.count(50, 2600));
    }
}
