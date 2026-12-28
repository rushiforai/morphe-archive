/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavinhoque33, 2026-12-03.
 * Written by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.crossfade;

import org.junit.Test;

import static org.junit.Assert.*;

public class FadeIntentTest {
    private final FadeIntent intent = new FadeIntent();

    @Test public void pauseRequestArmsOneTrackPause() {
        intent.onPlayWhenReady(false, 1_000);
        assertTrue(intent.consumePause(1_100));
        assertFalse("one request, one pause", intent.consumePause(1_101));
    }

    @Test public void mutedPauseCancelsDelayedAudioButPreservesTheNextResumeRamp() {
        intent.armSeek(1_000);
        intent.onPlayWhenReady(false, 1_005);
        intent.onMutedPause();
        assertFalse(intent.consumePause(1_010));
        assertFalse(intent.consumeSeekPause(1_010));
        intent.onPlayWhenReady(true, 2_000);
        assertTrue(intent.consumeResume(2_010));
    }

    @Test public void pauseThatReachesTheTrackTooLateIsPlain() {
        intent.onPlayWhenReady(false, 1_000);
        assertFalse(intent.consumePause(1_000 + FadeIntent.REQUEST_TTL_MS));
    }

    @Test public void onlyATrackTheListenerPausedFadesBackIn() {
        intent.onPlayWhenReady(true, 1_000);
        assertFalse("a first start is plain", intent.consumeResume(1_050));

        intent.onPlayWhenReady(false, 2_000);
        intent.consumePause(2_010);
        intent.onPlayWhenReady(true, 3_000);
        assertTrue(intent.consumeResume(3_050));
        assertFalse(intent.consumeResume(3_051));
    }

    @Test public void aRepeatedResumeRequestKeepsTheFadeInArmed() {
        intent.onPlayWhenReady(false, 1_000);
        intent.consumePause(1_010);

        intent.onPlayWhenReady(true, 3_000);
        intent.onPlayWhenReady(true, 3_005);

        assertTrue("the second request must not cancel the first", intent.consumeResume(3_050));
    }

    @Test public void aResumeRequestThatRepeatsAfterTheTrackStartedFadesNothing() {
        intent.onPlayWhenReady(false, 1_000);
        intent.consumePause(1_010);

        intent.onPlayWhenReady(true, 3_000);
        assertTrue(intent.consumeResume(3_010));
        intent.onPlayWhenReady(true, 3_020);

        assertFalse("the track already started", intent.consumeResume(3_030));
    }

    @Test public void aNewTrackStartsPlainEvenAfterAPause() {
        intent.onPlayWhenReady(false, 1_000);
        intent.onTrackBoundary(1_500);
        intent.onPlayWhenReady(true, 2_000);
        assertFalse(intent.consumeResume(2_050));
    }

    @Test public void pausingAgainCancelsAPendingResume() {
        intent.onPlayWhenReady(false, 1_000);
        intent.onPlayWhenReady(true, 1_100);
        intent.onPlayWhenReady(false, 1_200);
        assertFalse(intent.consumeResume(1_250));
        assertTrue(intent.consumePause(1_250));
    }

    @Test public void modeSwitchSilencesEveryFadeForItsWindow() {
        intent.onModeSwitch(1_000);
        intent.onPlayWhenReady(false, 1_100);
        intent.armSeek(1_100);
        assertTrue(intent.suppressed(1_100));
        assertFalse(intent.consumePause(1_150));
        assertFalse(intent.consumeSeekPause(1_150));
        assertFalse(intent.seekFadePending(1_150));

        long after = 1_000 + FadeIntent.MODE_SWITCH_MS;
        assertFalse(intent.suppressed(after));
        intent.onPlayWhenReady(false, after);
        assertTrue(intent.consumePause(after + 10));
    }

    @Test public void modeSwitchDropsWhatWasArmedBeforeIt() {
        intent.onPlayWhenReady(false, 1_000);
        intent.armSeek(1_000);
        intent.onModeSwitch(1_010);
        assertFalse(intent.consumePause(1_020));
        assertFalse(intent.consumeSeekPause(1_020));
    }

    @Test public void seekArmsTheOldTrackPauseOnceAndTheNewAudioFadeInUntilItExpires() {
        intent.armSeek(1_000);
        assertFalse("nothing fades in before the old audio was paused", intent.seekFadePending(1_050));
        assertTrue(intent.consumeSeekPause(1_100));
        assertFalse(intent.consumeSeekPause(1_101));
        assertTrue("the new position still fades in", intent.seekFadePending(1_200));
        assertTrue(intent.seekFadePending(1_201));
        assertFalse(intent.seekFadePending(1_100 + FadeIntent.SEEK_TTL_MS));
    }

    @Test public void seekOfPausedAudioNeverPausesATrackSoNothingFadesIn() {
        intent.armSeek(1_000);

        assertFalse(intent.seekFadePending(1_200));
        assertFalse("the arm expires unused", intent.consumeSeekPause(1_000 + FadeIntent.SEEK_TTL_MS));
        assertFalse(intent.seekFadePending(1_000 + FadeIntent.SEEK_TTL_MS));
    }

    @Test public void aSeekRightAfterATrackLoadsIsTheLoadsNotTheListeners() {
        intent.onTrackBoundary(1_000);

        intent.armSeek(1_000 + FadeIntent.LOAD_SEEK_QUIET_MS - 1);
        assertFalse(intent.consumeSeekPause(1_000 + FadeIntent.LOAD_SEEK_QUIET_MS));

        intent.armSeek(1_000 + FadeIntent.LOAD_SEEK_QUIET_MS);
        assertTrue(intent.consumeSeekPause(1_000 + FadeIntent.LOAD_SEEK_QUIET_MS + 10));
    }

    @Test public void unpluggedHeadphonesNeverFadeAndDropPendingFades() {
        intent.onPlayWhenReady(false, 1_000);
        intent.armSeek(1_000);
        intent.consumeSeekPause(1_020);
        intent.onNoisy(1_050);
        assertFalse(intent.consumePause(1_060));
        assertFalse(intent.consumeSeekPause(1_060));
        assertFalse(intent.seekFadePending(1_060));

        long after = 1_050 + FadeIntent.NOISY_MS;
        intent.onPlayWhenReady(false, after);
        assertTrue(intent.consumePause(after + 10));
    }

    @Test public void aPauseDuringANoisyWindowIsCutEvenWhenItArrivesFirst() {
        intent.onNoisy(1_000);
        intent.onPlayWhenReady(false, 1_010);
        assertFalse(intent.consumePause(1_020));
    }
}
