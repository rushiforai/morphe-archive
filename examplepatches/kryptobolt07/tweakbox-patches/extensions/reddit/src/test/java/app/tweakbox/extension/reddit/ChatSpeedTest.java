package app.tweakbox.extension.reddit;

import org.junit.Test;
import static org.junit.Assert.*;

public class ChatSpeedTest {
    @Test public void onlyUnloadedPinsNeedSummaries() {
        assertEquals(java.util.Collections.singleton("old"), ChatPins.missing(
                java.util.Arrays.asList("recent", "old", "old"),
                java.util.Arrays.asList("recent", "other"), Object::toString));
    }

    @Test public void onlyMatrixWritesWake() {
        String root = "/_matrix/client/r0/";
        assertEquals(ChatSpeed.Event.JOINED, ChatSpeed.event("POST", root + "join/room"));
        assertEquals(ChatSpeed.Event.JOINED, ChatSpeed.event("POST", root + "rooms/room/join"));
        assertEquals(ChatSpeed.Event.CREATED, ChatSpeed.event("POST", root + "createRoom"));
        assertEquals(ChatSpeed.Event.POLL, ChatSpeed.event("GET", root + "sync"));
        assertEquals(ChatSpeed.Event.SENT, ChatSpeed.event("PUT", root + "rooms/r/send/m/txn"));
        assertNull(ChatSpeed.event("GET", root + "createRoom"));
        assertNull(ChatSpeed.event("POST", root + "join/room/other"));
        assertNull(ChatSpeed.event("POST", "/other/createRoom"));
        assertFalse(ExtraFeatures.startsOn(ChatSpeed.LOG));
    }

    @Test public void wakeOnceAndKeepSdkZero() {
        ChatWake state = new ChatWake();
        Thread owner = Thread.currentThread();
        for (int seconds = 10; seconds <= 30; seconds += 5) {
            assertEquals(seconds * 1000L, state.begin(owner, 30000, seconds));
            assertEquals(0, state.begin(owner, 0, seconds));
        }
        assertEquals(12345, state.begin(owner, 12345, 0));
        Object job = new Object();
        state.started(owner, job);
        state.polling(true);
        assertSame(job, state.wake());
        assertNull(state.wake());
        state.polling(false);
        state.finished(owner);
        assertEquals(0, state.begin(owner, 30000, 10));
        assertEquals(10000, state.begin(owner, 30000, 10));
    }

    @Test public void responseProcessingAndAmbiguousJobsAreNeverCancelled() {
        ChatWake state = new ChatWake();
        Thread owner = Thread.currentThread();
        state.begin(owner, 30000, 10);
        state.started(owner, new Object());
        assertNull(state.wake());
        state.finished(owner);
        assertEquals(0, state.begin(owner, 30000, 10));
        state.started(owner, new Object());
        Thread other = new Thread();
        state.begin(other, 30000, 10);
        state.polling(true);
        assertNull(state.wake());
        state.finished(other);
        state.finished(owner);
        assertNull(state.wake());
    }
}
