package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** B19: a reply gets no header while the switch is on; other messages, and everything while it is off, keep theirs. */
public class RepliesTest {
    @Before
    public void on() {
        Switches.reset();
        Switches.set(Features.CHAT_HIDE_REPLIES, true);
    }

    @After
    public void reset() {
        Switches.reset();
    }

    /** [header] for a message whose reply the bridge reads as [reply]. */
    private static boolean header(Object message, Object reply) {
        try (MockedStatic<Replies> replies = mockStatic(Replies.class, CALLS_REAL_METHODS)) {
            replies.when(() -> Replies.replyOf(any())).thenAnswer(call -> {
                if (reply instanceof RuntimeException) throw (RuntimeException) reply;
                return reply;
            });
            return Replies.header(message);
        }
    }

    @Test
    public void aReplyGetsNoHeader() {
        assertTrue(header("message", "parent"));
    }

    @Test
    public void otherMessagesKeepTheirHeader() {
        assertFalse(header("message", null));
        assertFalse(header(null, "parent"));
    }

    @Test
    public void offKeepsEveryHeader() {
        Switches.set(Features.CHAT_HIDE_REPLIES, false);
        assertFalse(header("message", "parent"));
    }

    @Test
    public void aFailureStopsTheFeature() {
        assertFalse(header("message", new IllegalStateException("a newer Twitch")));
        assertTrue(Guard.failed(Features.CHAT_HIDE_REPLIES));
        assertFalse(header("message", "parent"));
    }

    @Test
    public void theUnpatchedBridgeReadsNothing() {
        assertFalse(Replies.header("message"));
    }
}
