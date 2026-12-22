package app.tweakbox.extension.reddit;

import okhttp3.HttpUrl;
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
        assertEquals(ChatSpeed.Event.INVITED, ChatSpeed.event("POST", root + "rooms/room/invite"));
        assertEquals(ChatSpeed.Event.POLL, ChatSpeed.event("GET", root + "sync"));
        assertEquals(ChatSpeed.Event.SENT, ChatSpeed.event("PUT", root + "rooms/r/send/m/txn"));
        assertNull(ChatSpeed.event("GET", root + "createRoom"));
        assertNull(ChatSpeed.event("GET", root + "rooms/room/invite"));
        assertNull(ChatSpeed.event("POST", root + "join/room/other"));
        assertNull(ChatSpeed.event("POST", "/other/createRoom"));
    }

    @Test public void isLongPollExcludesInitialImmediateAndOfflineWorkerSyncs() {
        String base = "https://matrix.redditspace.com/_matrix/client/r0/sync";
        assertTrue(ChatSpeed.isLongPoll(HttpUrl.parse(base + "?since=s1&timeout=10000&set_presence=online&streaming=true")));
        assertFalse(ChatSpeed.isLongPoll(HttpUrl.parse(base + "?timeout=10000&set_presence=online")));
        assertFalse(ChatSpeed.isLongPoll(HttpUrl.parse(base + "?since=s1&timeout=0&set_presence=online")));
        assertFalse(ChatSpeed.isLongPoll(HttpUrl.parse(base + "?since=s1&timeout=30000&set_presence=offline")));
        assertFalse(ChatSpeed.isLongPoll(HttpUrl.parse(base + "?since=s1")));
        assertFalse(ChatSpeed.isLongPoll(null));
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
        Object call = new Object();
        assertNull(state.started(owner, job));
        assertNull(state.pollStarted(call));
        assertSame(job, state.wake());
        assertNull(state.wake());
        state.pollEnded(call);
        state.finished(owner);
        assertEquals(0, state.begin(owner, 30000, 10));
        assertEquals(10000, state.begin(owner, 30000, 10));
    }

    @Test public void wakeBetweenIterationsAndPreNetworkCancelsStaleLongPoll() {
        ChatWake state = new ChatWake();
        Thread owner = Thread.currentThread();
        // Wake lands between finished() and next begin() — must not be dropped.
        assertEquals(10000, state.begin(owner, 30000, 10));
        state.finished(owner);
        assertNull(state.wake());
        assertEquals(0, state.begin(owner, 30000, 10));
        state.finished(owner);

        // Wake lands between begin() and started() — started() cancels immediately.
        assertEquals(10000, state.begin(owner, 30000, 10));
        assertNull(state.wake());
        Object preLaunchJob = new Object();
        assertSame(preLaunchJob, state.started(owner, preLaunchJob));
        state.finished(owner);
        assertEquals(0, state.begin(owner, 30000, 10));
        state.finished(owner);

        // Wake lands after started() but before HTTP enters intercept — pollStarted() cancels before network.
        assertEquals(10000, state.begin(owner, 30000, 10));
        Object preHttpJob = new Object();
        assertNull(state.started(owner, preHttpJob));
        assertNull(state.wake());
        assertSame(preHttpJob, state.pollStarted(new Object()));
        state.finished(owner);
        assertEquals(0, state.begin(owner, 30000, 10));
    }

    @Test public void delayedCronetTeardownDoesNotBlockSubsequentWake() {
        ChatWake state = new ChatWake();
        Thread owner = Thread.currentThread();
        assertEquals(10000, state.begin(owner, 30000, 10));
        Object job1 = new Object();
        Object call1 = new Object();
        assertNull(state.started(owner, job1));
        assertNull(state.pollStarted(call1));
        assertSame(job1, state.wake());
        // Simulate SyncThread moving on before Cronet's 500ms cancel-poller finishes call1.
        state.finished(owner);
        assertEquals(0, state.begin(owner, 30000, 10));
        state.finished(owner);
        assertEquals(10000, state.begin(owner, 30000, 10));
        Object job2 = new Object();
        Object call2 = new Object();
        assertNull(state.started(owner, job2));
        assertNull(state.pollStarted(call2));
        // Second write wakes job2 even though call1 has not hit pollEnded() yet.
        assertSame(job2, state.wake());
        // Late teardown of call1 must not affect later polls.
        state.pollEnded(call1);
        state.pollEnded(call2);
    }

    @Test public void terminatedSyncThreadIsPrunedAfterSessionSwitch() throws InterruptedException {
        ChatWake state = new ChatWake();
        Thread oldSync = new Thread(() -> {});
        oldSync.start();
        oldSync.join();
        assertEquals(10000, state.begin(oldSync, 30000, 10));

        Thread current = Thread.currentThread();
        assertEquals(10000, state.begin(current, 30000, 10));
        Object job = new Object();
        Object call = new Object();
        assertNull(state.started(current, job));
        assertNull(state.pollStarted(call));
        assertSame(job, state.wake());
        state.pollEnded(call);
    }

    @Test public void responseProcessingImmediateSyncAndAmbiguousJobsAreNeverCancelled() {
        ChatWake state = new ChatWake();
        Thread owner = Thread.currentThread();
        // Immediate (0ms) sync is never cancelled even if a write arrives.
        assertEquals(0, state.begin(owner, 0, 10));
        assertNull(state.started(owner, new Object()));
        assertNull(state.wake());
        state.finished(owner);
        assertEquals(0, state.begin(owner, 30000, 10));
        state.finished(owner);

        // Response processing (after pollEnded) is never cancelled.
        assertEquals(10000, state.begin(owner, 30000, 10));
        Object call = new Object();
        assertNull(state.started(owner, new Object()));
        assertNull(state.pollStarted(call));
        state.pollEnded(call);
        assertNull(state.wake());
        state.finished(owner);
        assertEquals(0, state.begin(owner, 30000, 10));
        state.finished(owner);

        // Ambiguous live loops are never cancelled.
        assertEquals(10000, state.begin(owner, 30000, 10));
        assertNull(state.started(owner, new Object()));
        Thread other = new Thread();
        assertEquals(10000, state.begin(other, 30000, 10));
        Object active = new Object();
        assertNull(state.pollStarted(active));
        assertNull(state.wake());
        state.pollEnded(active);
        state.finished(other);
        state.finished(owner);
        assertNull(state.wake());
    }
}
