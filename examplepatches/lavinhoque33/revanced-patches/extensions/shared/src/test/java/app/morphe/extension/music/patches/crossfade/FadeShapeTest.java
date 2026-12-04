/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.crossfade;

import org.junit.Test;

import app.morphe.extension.music.patches.CrossfadeManager.FadeCurve;

import static org.junit.Assert.*;

public class FadeShapeTest {
    @Test public void fadeOutNeverOutlastsTheBufferedAudio() {
        assertEquals(210, FadeShape.fadeOutBudgetMs(1_000, 250));
        assertEquals(150, FadeShape.fadeOutBudgetMs(150, 250));
    }

    @Test public void tooLittleBufferedAudioPausesAtOnce() {
        assertEquals(0, FadeShape.fadeOutBudgetMs(250, 40 + FadeShape.MIN_FADE_MS - 1));
        assertEquals(FadeShape.MIN_FADE_MS, FadeShape.fadeOutBudgetMs(250, 40 + FadeShape.MIN_FADE_MS));
    }

    @Test public void unknownQueueOrNoRequestNeverFades() {
        assertEquals(0, FadeShape.fadeOutBudgetMs(250, -1));
        assertEquals(0, FadeShape.fadeOutBudgetMs(0, 500));
    }

    @Test public void aPauseFadeIsGrantedWholeBecauseThePlayerKeepsFeedingTheTrack() {
        assertEquals(1_000, FadeShape.pauseFadeMs(1_000, 250));
        assertEquals(150, FadeShape.pauseFadeMs(150, 250));
    }

    @Test public void aPauseWithTooLittleQueuedAudioOrAnUnknownQueueIsNotFaded() {
        assertEquals(0, FadeShape.pauseFadeMs(1_000, 40 + FadeShape.MIN_FADE_MS - 1));
        assertEquals(1_000, FadeShape.pauseFadeMs(1_000, 40 + FadeShape.MIN_FADE_MS));
        assertEquals(0, FadeShape.pauseFadeMs(1_000, -1));
        assertEquals(0, FadeShape.pauseFadeMs(0, 250));
    }

    @Test public void aShortenedFadeEndsBeforeTheQueuedAudioDoes() {
        assertEquals(45, FadeShape.shortFadeMs(60));
        assertEquals(FadeShape.MIN_SHORT_FADE_MS, FadeShape.shortFadeMs(20));
        assertEquals(FadeShape.MIN_SHORT_FADE_MS, FadeShape.shortFadeMs(0));
        assertTrue(FadeShape.shortFadeMs(FadeShape.GUARD_MS - 1) < FadeShape.GUARD_MS - 1);
    }

    @Test public void theLoopWakesQuicklyOnlyWhileAPauseIsHeld() {
        assertEquals(1_000, FadeShape.wakeIntervalMs(1_000, 500, 500));
        assertEquals(1_000, FadeShape.wakeIntervalMs(1_000, 501, 500));
        assertEquals(FadeShape.FEED_INTERVAL_MS, FadeShape.wakeIntervalMs(1_000, 499, 500));
        assertEquals("a sooner wake-up is kept", 4, FadeShape.wakeIntervalMs(4, 100, 500));
    }

    @Test public void queuedAudioIsCappedByTheTrackBuffer() {
        assertEquals(250, FadeShape.queuedMs(100_000, 40_000, 12_000, 48_000));
        assertEquals(1_000, FadeShape.queuedMs(60_000, 12_000, 0, 48_000));
        assertEquals(0, FadeShape.queuedMs(1_000, 5_000, 12_000, 48_000));
        assertEquals(-1, FadeShape.queuedMs(1_000, 0, 12_000, 0));
    }

    @Test public void everyCurveStartsAndEndsExactlyAndNeverOvershoots() {
        for (FadeCurve curve : FadeCurve.values()) {
            float[] out = FadeShape.volumes(curve, false);
            float[] in = FadeShape.volumes(curve, true);
            assertEquals(FadeShape.POINTS, out.length);
            assertEquals(1f, out[0], 0f);
            assertEquals(0f, out[out.length - 1], 0f);
            assertEquals(0f, in[0], 0f);
            assertEquals(1f, in[in.length - 1], 0f);
            for (int index = 1; index < out.length; index++) {
                assertTrue(curve + " fade-out rises", out[index] <= out[index - 1]);
                assertTrue(curve + " fade-in falls", in[index] >= in[index - 1]);
                assertTrue(curve + " leaves 0..1", out[index] >= 0f && in[index] <= 1f);
            }
        }
    }

    @Test public void curvePositionsAreSortedFromZeroToOne() {
        float[] times = FadeShape.times();
        assertEquals(FadeShape.POINTS, times.length);
        assertEquals(0f, times[0], 0f);
        assertEquals(1f, times[times.length - 1], 0f);
        for (int index = 1; index < times.length; index++) assertTrue(times[index] > times[index - 1]);
    }

    @Test public void platformCurveLimitIsRespected() {
        assertTrue(FadeShape.POINTS <= 16);
    }
}
