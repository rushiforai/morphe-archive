/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TtsPlaybackPolicyTest {
    @Test
    public void pauseResumesSameClipFromItsPosition() {
        TtsPlaybackPolicy policy = new TtsPlaybackPolicy();
        policy.dispatched(4);

        assertEquals(TtsPlaybackPolicy.Action.HOLD, policy.action(false, 2_400, 1_000, 5_000));
        assertEquals(TtsPlaybackPolicy.Action.PLAY, policy.action(true, 2_400, 1_000, 5_000));
        assertFalse(policy.canDispatch(4));
        assertFalse(policy.canDispatch(3));
        assertEquals(new TtsPlaybackPolicy.Start(1_370, 1.0f),
                TtsPlaybackPolicy.start(2_400, 1_000, 5_000, 3_500, 1_370, true, true, 1.5f));
    }

    @Test
    public void expiredSlotCannotResumeOrRedispatch() {
        TtsPlaybackPolicy policy = new TtsPlaybackPolicy();
        policy.dispatched(4);

        assertEquals(TtsPlaybackPolicy.Action.DISCARD, policy.action(true, 5_000, 1_000, 5_000));
        assertNull(TtsPlaybackPolicy.start(5_000, 1_000, 5_000, 6_000, 500, true, true, 1.5f));
        assertFalse(policy.canDispatch(4));
        assertTrue(policy.canDispatch(5));
    }

    @Test
    public void lateClipUsesItsPlannedFitRateAndSkipsWhenItsAudioIsAlreadyOver() {
        assertEquals(new TtsPlaybackPolicy.Start(1_500, 1.5f),
                TtsPlaybackPolicy.start(2_000, 1_000, 5_000, 6_000, 0, false, true, 1.5f));
        assertNull(TtsPlaybackPolicy.start(4_000, 1_000, 5_000, 2_000, 0, false, true, 1.5f));
    }

    @Test
    public void seekWithinSameSlotInvalidatesTheOldDecoderBeforeNewClockSample() {
        TtsPlaybackPolicy policy = new TtsPlaybackPolicy();
        policy.dispatched(4);
        policy.seek();

        assertEquals(TtsPlaybackPolicy.Action.DISCARD, policy.action(true, 2_000, 1_000, 5_000));
        assertFalse(policy.canDispatch(4));
        assertTrue(policy.onClockSample());
        assertTrue(policy.canDispatch(4));
        assertEquals(new TtsPlaybackPolicy.Start(2_000, 1.0f),
                TtsPlaybackPolicy.start(3_000, 1_000, 5_000, 4_000, 0, false, true, 1.5f));
    }

    @Test
    public void nativeSeekRequiresTheClockToReachItsDestination() {
        TtsPlaybackPolicy policy = new TtsPlaybackPolicy();
        policy.dispatched(4);
        policy.requestNativeSeek(3_200, 10_000, true);
        assertFalse(policy.confirmNativeSeek(2_000, 2_000, 100, 10_100, 1.0f));
        assertFalse(policy.confirmNativeSeek(2_000, 2_150, 150, 10_250, 1.0f));
        assertFalse(policy.canDispatch(4));

        assertTrue(policy.confirmNativeSeek(2_150, 3_300, 100, 10_350, 1.0f));
        policy.seek();
        assertTrue(policy.onClockSample());
        assertTrue(policy.canDispatch(4));

        policy.requestNativeSeek(2_500, 12_000, true);
        assertTrue(policy.confirmNativeSeek(3_300, 2_550, 100, 12_100, 1.0f));
    }

    @Test
    public void rejectedNativeSeekDoesNotRewindWhenNormalPlaybackReachesTheSamePosition() {
        TtsPlaybackPolicy policy = new TtsPlaybackPolicy();
        policy.dispatched(4);
        policy.requestNativeSeek(2_100, 10_000, true);

        assertFalse(policy.confirmNativeSeek(2_000, 2_100, 100, 10_100, 1.0f));
        assertFalse(policy.confirmNativeSeek(2_100, 2_400, 100, 12_001, 1.0f));
        assertFalse(policy.canDispatch(4));
    }

    @Test
    public void bufferingHoldsBothNewlyPreparedAndAlreadyPlayingClips() {
        TtsPlaybackPolicy policy = new TtsPlaybackPolicy();
        policy.dispatched(4);

        assertEquals(TtsPlaybackPolicy.Action.HOLD, policy.action(false, 1_000, 1_000, 5_000));
        assertEquals(TtsPlaybackPolicy.Action.HOLD, policy.action(false, 2_350, 1_000, 5_000));
        assertEquals(TtsPlaybackPolicy.Action.DISCARD, policy.action(false, 5_000, 1_000, 5_000));
    }

    @Test
    public void edgeCacheMissUsesDecodedDurationAndRecomputesAfterAlignment() {
        TtsPlaybackPolicy.Start afterDecode = TtsPlaybackPolicy.start(
                1_750, 1_000, 5_000, 4_800, 0, false, true, 1.5f);
        assertEquals(900, afterDecode.offsetMs());

        TtsPlaybackPolicy.Start afterSeek = TtsPlaybackPolicy.start(
                2_000, 1_000, 5_000, 4_800, 900, false, false, 1.5f);
        assertEquals(900, afterSeek.offsetMs());
        assertEquals(1.3f, afterSeek.rate(), 0.001f);
    }

    @Test
    public void lateResumeNeverRewindsAndSkipsForwardOnlyIfTheRemainderCannotFit() {
        assertEquals(new TtsPlaybackPolicy.Start(2_900, 1.1f),
                TtsPlaybackPolicy.start(4_000, 1_000, 5_000, 4_000, 2_900, true, true, 1.5f));
        assertEquals(new TtsPlaybackPolicy.Start(4_500, 1.5f),
                TtsPlaybackPolicy.start(4_000, 1_000, 5_000, 6_000, 1_000, true, true, 1.5f));
    }
}
