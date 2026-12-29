/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.spoof;

import android.os.Looper;

import org.junit.Test;

import java.nio.ByteBuffer;

import app.morphe.extension.shared.spoof.MusicBuffering.Response;
import app.morphe.extension.shared.spoof.MusicBuffering.Sessions;

import static org.junit.Assert.*;

public class MusicBufferingTest {
    private static final byte[] CONTROL = {51, 2, 8, 1};
    private static final byte[] MEDIA = {51, 2, 8, 1, 21, 4, 1, -1, 44, 58};
    private static final long STUCK = 59_600;

    private static final class Owner implements MusicBuffering.Player {
        Object source = new String("receiver");

        public Object patch_bufferingSource() { return source; }
        public Looper patch_bufferingLooper() { throw new AssertionError(); }
        public long patch_bufferingPosition() { throw new AssertionError(); }
        public void patch_bufferingError() { throw new AssertionError(); }
    }

    private final Sessions sessions = new Sessions();
    private final Owner owner = new Owner();
    private final Object factory = new Object();

    public MusicBufferingTest() {
        sessions.link(owner, factory, owner.source, 0);
    }

    private Object begin(Object source, int http, byte[] bytes) {
        Object callback = new Object();
        sessions.start(source, callback);
        Response response = sessions.find(callback);
        response.http(http);

        for (int i = 0; i < bytes.length; i++) {
            ByteBuffer chunk = ByteBuffer.wrap(bytes, i, 1).asReadOnlyBuffer();
            response.body(chunk);
            assertEquals(i, chunk.position());
        }
        return callback;
    }

    private Response complete(Object source, byte[] bytes) {
        return sessions.finish(begin(source, 200, bytes), false);
    }

    private boolean poll(long now, long position) {
        Response response = complete(factory, CONTROL);
        assertNotNull(response);
        return sessions.sample(response, position, now, now, owner.source);
    }

    private void approachThreshold() {
        assertNull(complete(factory, MEDIA));
        assertFalse(poll(11_000, STUCK));
        assertFalse(poll(13_000, STUCK));
    }

    @Test public void requiresBothDurationAndCountAndFiresOnceEvenAcrossRelink() {
        assertNull(complete(factory, CONTROL));
        assertNull(complete(factory, MEDIA));
        assertFalse(poll(0, STUCK));
        assertFalse(poll(4_000, STUCK)); // Duration alone, only two polls.
        assertFalse(poll(5_000, -1));
        for (long now = 6_000; now < 10_000; now += 500) assertFalse(poll(now, STUCK));

        Response last = complete(factory, CONTROL);
        assertTrue(sessions.sample(last, STUCK, 10_000, 10_000, owner.source));
        assertFalse(sessions.sample(last, STUCK, 10_000, 10_000, owner.source));
        sessions.close(owner);
        sessions.link(owner, factory, owner.source, 0);
        Object callback = new Object();
        sessions.start(factory, callback);
        assertNull(sessions.find(callback));
    }

    @Test public void advancingPausedUnselectedAndZeroPositionsCannotAccumulateTime() {
        approachThreshold();
        for (long now = 14_000; now <= 34_000; now += 2_000) assertFalse(poll(now, STUCK + now));
        for (long now = 36_000; now <= 56_000; now += 2_000) assertFalse(poll(now, -1));
        for (long now = 58_000; now <= 78_000; now += 2_000) assertFalse(poll(now, 0));
        assertFalse(poll(80_000, STUCK));
        assertFalse(poll(82_000, STUCK));
        assertTrue(poll(84_000, STUCK));
    }

    @Test public void discontinuityAndDelayedLooperDiscardEarlierPolls() {
        approachThreshold();
        assertFalse(poll(19_000, STUCK));
        assertFalse(poll(21_000, STUCK));
        assertFalse(sessions.sample(complete(factory, CONTROL), STUCK, 23_000, 29_000, owner.source));
        assertFalse(poll(30_000, STUCK));
    }

    @Test public void inFlightResponseInvalidatesQueuedCheckEvenBeforeItsBodyArrives() {
        approachThreshold();
        Response queued = complete(factory, CONTROL);
        Object callback = new Object();
        sessions.start(factory, callback);
        assertFalse(sessions.sample(queued, STUCK, 15_000, 15_000, owner.source));
        assertNull(complete(factory, CONTROL));

        Response recovery = sessions.find(callback);
        recovery.http(200);
        recovery.body(ByteBuffer.wrap(MEDIA));
        assertNull(sessions.finish(callback, false));
        assertFalse(sessions.sample(queued, STUCK, 15_000, 15_100, owner.source));
        assertFalse(poll(16_000, STUCK));
    }

    @Test public void abandonedFetchLosesEvidenceButDoesNotBlockLaterMedia() {
        approachThreshold();
        Object abandoned = begin(factory, 200, CONTROL);
        sessions.find(abandoned).callback.clear();

        assertNull(complete(factory, CONTROL));
        assertNull(complete(factory, MEDIA));
        assertFalse(poll(15_000, STUCK));
        assertFalse(poll(17_000, STUCK));
        assertTrue(poll(19_000, STUCK));
    }

    @Test public void opaqueMediaRestartsTheObservationWindow() {
        approachThreshold();
        assertNull(complete(factory, MEDIA));
        assertFalse(poll(15_000, STUCK));
        assertFalse(poll(17_000, STUCK));
        assertTrue(poll(19_000, STUCK));
    }

    @Test public void concurrentFactoriesAndLateCloseCannotShareEvidence() {
        approachThreshold();
        Owner other = new Owner();
        Object second = new String("same");
        Object third = new String("same");
        Owner prefetch = new Owner();
        sessions.link(other, second, other.source, 14_000);
        sessions.link(prefetch, third, prefetch.source, 14_000);
        assertNull(complete(second, CONTROL));
        assertNull(complete(second, MEDIA));
        Response queued = complete(factory, CONTROL);
        assertNull(complete(third, CONTROL));
        assertNotNull(complete(second, CONTROL));
        sessions.close(prefetch);
        assertTrue(sessions.sample(queued, STUCK, 15_000, 15_000, owner.source));

        sessions.link(other, factory, other.source, 16_000);
        sessions.close(owner);
        assertNull(complete(factory, MEDIA));
        assertFalse(poll(16_000, STUCK));
    }

    @Test public void factoryReassignmentIgnoresOldCompletionAndLateClose() {
        approachThreshold();
        Object oldCallback = begin(factory, 200, MEDIA);
        Owner next = new Owner();
        sessions.link(next, factory, next.source, 14_000);
        sessions.close(owner);
        assertNull(sessions.finish(oldCallback, false));
        assertNull(complete(factory, CONTROL));
        assertNull(complete(factory, MEDIA));
        assertFalse(poll(15_000, STUCK));
        sessions.close(next);
    }

    @Test public void replacingFactoryOrClosingInvalidatesOldWork() {
        approachThreshold();
        Response queued = complete(factory, CONTROL);
        Object replacement = new Object();
        sessions.link(owner, replacement, owner.source, 14_000);
        assertFalse(sessions.sample(queued, STUCK, 15_000, 15_000, owner.source));
        assertNull(complete(replacement, CONTROL));
        assertNull(complete(replacement, MEDIA));
        Response next = complete(replacement, CONTROL);
        sessions.close(owner);
        assertFalse(sessions.pending(next));
    }

    private void dispatch() {
        approachThreshold();
        assertFalse(sessions.isRecovering(owner.source, 14_000));
        assertTrue(poll(15_000, STUCK));
        sessions.close(owner);
    }

    @Test public void retryInheritsOnlyMediaAndMustConfirmItsOwnStall() {
        dispatch();
        Owner prefetch = new Owner();
        sessions.link(prefetch, factory, prefetch.source, 16_000);
        assertNull(complete(factory, CONTROL));

        Owner retry = new Owner();
        retry.source = owner.source;
        sessions.link(retry, factory, retry.source, 16_500);
        sessions.close(owner);
        assertFalse(poll(17_000, STUCK));
        assertFalse(poll(19_000, STUCK));
        assertTrue(poll(21_000, STUCK));

        Owner third = new Owner();
        third.source = owner.source;
        sessions.link(third, factory, third.source, 22_000);
        assertNull(complete(factory, CONTROL));
        assertTrue(sessions.isRecovering(owner.source, 32_000));
    }

    @Test public void cancelledRetryLosesInheritedEvidenceButCanReceiveNewMedia() {
        dispatch();
        Owner retry = new Owner();
        retry.source = owner.source;
        sessions.link(retry, factory, retry.source, 16_000);
        assertFalse(poll(17_000, STUCK));
        assertNull(sessions.finish(begin(factory, 200, CONTROL), true));
        assertNull(complete(factory, CONTROL));

        assertNull(complete(factory, MEDIA));
        assertFalse(poll(33_000, STUCK));
        assertFalse(poll(35_000, STUCK));
        assertTrue(poll(37_000, STUCK));
    }

    @Test public void handoffCanExpireDuringSampling() {
        dispatch();
        Owner retry = new Owner();
        retry.source = owner.source;
        sessions.link(retry, factory, retry.source, 26_000);
        assertFalse(poll(27_000, STUCK));
        assertFalse(poll(29_000, STUCK));
        assertFalse(poll(31_000, STUCK));
        assertNull(complete(factory, CONTROL));
        assertFalse(sessions.isRecovering(owner.source, 31_000));
        assertFalse(sessions.retryPreparation(retry, owner.source, 31_000));
    }

    @Test public void onlyDispatchedReceiverCanRetryEachAttachedRequestOnce() {
        Object first = new String("request");
        Object second = new String("request");
        assertFalse(sessions.retryPreparation(first, owner.source, 0));
        dispatch();
        assertFalse(sessions.isRecovering(owner.source, 14_999));
        assertFalse(sessions.isRecovering(null, 16_000));
        assertFalse(sessions.retryPreparation(null, owner.source, 16_000));
        assertFalse(sessions.retryPreparation(first, new Owner().source, 16_000));
        assertTrue(sessions.retryPreparation(first, owner.source, 16_000));
        assertFalse(sessions.retryPreparation(first, owner.source, 16_000));
        assertTrue(sessions.retryPreparation(second, owner.source, 16_000));
        sessions.finishPreparation(second);
        assertFalse(sessions.retryPreparation(first, owner.source, 16_000));
        sessions.finishPreparation(first);
    }

    @Test public void changedReceiverCannotArmQueuedWork() {
        approachThreshold();
        Response queued = complete(factory, CONTROL);
        Object replacement = new Owner().source;
        assertFalse(sessions.sample(queued, STUCK, 15_000, 15_000, replacement));
        assertFalse(sessions.isRecovering(owner.source, 15_000));
        assertFalse(sessions.isRecovering(replacement, 15_000));
    }

    @Test public void closingBeforeDispatchDoesNotArmRecovery() {
        approachThreshold();
        Response queued = complete(factory, CONTROL);
        sessions.close(owner);
        assertFalse(sessions.sample(queued, STUCK, 15_000, 15_000, owner.source));
        assertFalse(sessions.isRecovering(owner.source, 15_000));
    }

    @Test public void emptySessionCannotMatchUnrelatedFallbacks() {
        owner.source = "";
        sessions.link(owner, factory, owner.source, 0);
        dispatch();
        assertFalse(sessions.isRecovering("", 16_000));
        Owner other = new Owner();
        sessions.link(other, factory, "", 16_000);
        assertNull(complete(factory, CONTROL));
    }

    @Test public void missingSessionCannotTransferMedia() {
        owner.source = null;
        sessions.link(owner, factory, null, 0);
        dispatch();
        Owner retry = new Owner();
        retry.source = null;
        sessions.link(retry, factory, null, 16_000);
        assertNull(complete(factory, CONTROL));
        assertFalse(sessions.retryPreparation(retry, null, 16_000));
    }

    @Test public void errorsCancellationProtectionAndIncompleteResponsesBreakEvidence() {
        byte[][] rejected = {
                {}, {51, 0}, {51, 2, 8}, {51, 2, 8, 1, (byte) 128}, {52, 2, 8, 1},
                {51, 2, 8, 1, 44, 0}, {51, 2, 8, 1, 46, 0}, {51, 2, 8, 1, 58, 2, 8, 0},
                {51, 2, 8, 1, 58, 2, 8, 3}, {51, 2, 8, 1, 58, 1, 8}, {51, 2, 8, 1, 44, (byte) 129, 16},
                {51, 2, 8, 1, 21, 0}, {51, 2, 8, 1, 21, 1, 1}, {51, 2, 8, 1, 21, 3, 1, 2}
        };
        for (byte[] bytes : rejected) {
            approachThreshold();
            assertNull(complete(factory, bytes));
            assertNull(complete(factory, CONTROL));
        }

        approachThreshold();
        assertNull(sessions.finish(begin(factory, 206, CONTROL), false));
        assertNull(complete(factory, CONTROL));
        approachThreshold();
        assertNull(sessions.finish(begin(factory, 200, CONTROL), true));
        assertNull(complete(factory, CONTROL));
    }
}
