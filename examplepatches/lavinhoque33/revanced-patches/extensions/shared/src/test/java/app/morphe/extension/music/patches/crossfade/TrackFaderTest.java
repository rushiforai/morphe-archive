/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-02.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.crossfade;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.patches.crossfade.TrackFader.Phase;

import static org.junit.Assert.*;

public class TrackFaderTest {
    private final FakeTrack track = new FakeTrack();
    private final ManualTimer timer = new ManualTimer();

    private TrackFader fader(boolean playing) {
        return new TrackFader(track, timer, playing);
    }

    @Test public void pauseFadesOutThenPausesAfterTheRamp() {
        TrackFader fader = fader(true);

        fader.pause(200);
        assertEquals(Phase.FADING_OUT, fader.phase());
        assertEquals(List.of("ramp out 200"), track.calls);

        timer.advanceTo(200 + TrackFader.GRACE_MS - 1);
        assertEquals("the track keeps playing during the ramp", List.of("ramp out 200"), track.calls);

        timer.advanceTo(200 + TrackFader.GRACE_MS);
        assertEquals(Phase.PAUSED, fader.phase());
        assertEquals(List.of("ramp out 200", "pause"), track.calls);
    }

    @Test public void duplicateReleaseBeforeAndAfterTheRampReleasesTheNativeTrackOnlyOnce() {
        TrackFader fader = fader(true);
        fader.pause(200);
        fader.release();
        fader.release();
        assertEquals(0, track.count("release"));
        timer.advanceTo(1_000);
        fader.release();
        assertEquals(1, track.count("release"));
    }

    @Test public void pauseWithoutBudgetPausesAtOnce() {
        TrackFader fader = fader(true);

        fader.pause(0);

        assertEquals(Phase.PAUSED, fader.phase());
        assertEquals(List.of("pause"), track.calls);
        assertEquals("no timer is left behind", 0, timer.pending());
    }

    @Test public void pauseOnADeviceThatCannotRampStillPauses() {
        track.rampWorks = false;
        TrackFader fader = fader(true);

        fader.pause(200);

        assertEquals(Phase.PAUSED, fader.phase());
        assertEquals(List.of("ramp out 200", "pause"), track.calls);
    }

    @Test public void resumeBeforeTheFadeEndsClimbsBackAndNeverPauses() {
        TrackFader fader = fader(true);
        fader.pause(200);
        timer.advanceTo(100);

        fader.play(0);

        assertEquals(Phase.FADING_IN, fader.phase());
        assertEquals("climb back over at least the restore time",
                List.of("ramp out 200", "ramp in " + FadeShape.RESTORE_MS, "play"), track.calls);

        timer.advanceTo(10_000);
        assertEquals("the stale pause must not fire", Phase.PLAYING, fader.phase());
        assertFalse(track.calls.contains("pause"));
        assertEquals("the ramp is removed once at full volume", 1, track.count("clear"));
    }

    @Test public void resumeFadeLongerThanTheRestoreTimeIsKept() {
        TrackFader fader = fader(true);
        fader.pause(200);

        fader.play(400);

        assertEquals("ramp in 400", track.calls.get(1));
    }

    @Test public void rapidPausePlayPauseEndsPausedExactlyOnce() {
        TrackFader fader = fader(true);

        fader.pause(200);
        timer.advanceTo(50);
        fader.play(0);
        timer.advanceTo(60);
        fader.pause(200);
        timer.advanceTo(10_000);

        assertEquals(Phase.PAUSED, fader.phase());
        assertEquals(1, track.count("pause"));
    }

    @Test public void startFromPausedFadesInThenDropsTheRamp() {
        TrackFader fader = fader(false);
        fader.pause(0);
        track.calls.clear();

        fader.play(250);

        assertEquals(Phase.FADING_IN, fader.phase());
        assertEquals("the ramp is in place before any sound", List.of("ramp in 250", "play"), track.calls);

        timer.advanceTo(250 + TrackFader.GRACE_MS);
        assertEquals(Phase.PLAYING, fader.phase());
        assertEquals(1, track.count("clear"));
    }

    @Test public void plainStartRemovesAnOldRampSoNothingStaysSilent() {
        TrackFader fader = fader(true);
        fader.pause(200);
        timer.advanceTo(10_000);
        track.calls.clear();

        fader.play(0);

        assertEquals(Phase.PLAYING, fader.phase());
        assertEquals(List.of("clear", "play"), track.calls);
    }

    @Test public void startOnADeviceThatCannotRampStartsPlain() {
        track.rampWorks = false;
        TrackFader fader = fader(false);

        fader.play(250);

        assertEquals(Phase.PLAYING, fader.phase());
        assertEquals(List.of("ramp in 250", "clear", "play"), track.calls);
    }

    @Test public void flushDuringTheFadeOutKeepsTheAudio() {
        TrackFader fader = fader(true);
        fader.pause(200);
        track.calls.clear();

        fader.pauseForFlush();
        fader.flush();

        assertEquals(Phase.FADING_OUT, fader.phase());
        assertTrue("neither the pause nor the flush may cut the fade", track.calls.isEmpty());
    }

    @Test public void flushOfAPlayingTrackPausesItThenFlushes() {
        TrackFader fader = fader(true);

        fader.pauseForFlush();
        fader.flush();

        assertEquals(Phase.PAUSED, fader.phase());
        assertEquals(List.of("pause", "flush"), track.calls);
    }

    @Test public void releaseDuringTheFadeOutWaitsForTheEndAndHappensOnce() {
        TrackFader fader = fader(true);
        fader.pause(200);

        fader.release();
        assertEquals("the release returns at once, so the player never waits", Phase.FADING_OUT, fader.phase());
        assertEquals(0, track.count("release"));

        timer.advanceTo(10_000);
        assertEquals(Phase.RELEASED, fader.phase());
        assertEquals(List.of("ramp out 200", "pause", "release"), track.calls);
    }

    @Test public void releaseOfAnIdleTrackIsImmediate() {
        TrackFader fader = fader(true);
        fader.pause(0);

        fader.release();

        assertEquals(Phase.RELEASED, fader.phase());
        assertEquals(1, track.count("release"));
    }

    @Test public void aReleasedTrackIgnoresLateCalls() {
        TrackFader fader = fader(true);
        fader.pause(200);
        fader.release();
        timer.advanceTo(10_000);
        track.calls.clear();

        fader.play(100);
        fader.pause(100);
        fader.pauseForFlush();
        fader.flush();

        assertEquals(Phase.RELEASED, fader.phase());
        assertTrue(track.calls.isEmpty());
    }

    @Test public void startAfterAReleaseRequestDoesNotRevivePlayback() {
        TrackFader fader = fader(true);
        fader.pause(200);
        fader.release();

        fader.play(100);
        timer.advanceTo(10_000);

        assertEquals(Phase.RELEASED, fader.phase());
        assertEquals(1, track.count("release"));
        assertFalse(track.calls.contains("play"));
    }

    @Test public void cutEndsAFadeOutAtOnceAndFinishesAPendingRelease() {
        TrackFader fader = fader(true);
        fader.pause(200);
        fader.release();

        fader.cut();

        assertEquals(Phase.RELEASED, fader.phase());
        assertEquals(List.of("ramp out 200", "pause", "release"), track.calls);

        timer.advanceTo(10_000);
        assertEquals("the timer of the cut fade is stale", 1, track.count("pause"));
    }

    @Test public void cutLeavesAPlayingTrackAlone() {
        TrackFader playing = fader(true);
        playing.cut();
        assertEquals(Phase.PLAYING, playing.phase());
        assertTrue(track.calls.isEmpty());
    }

    @Test public void pausingAPausedTrackJustPausesIt() {
        TrackFader fader = fader(false);

        fader.pause(200);

        assertEquals(Phase.PAUSED, fader.phase());
        assertEquals(List.of("pause"), track.calls);
    }

    @Test public void fedFadeOutOfAnyLengthIsGrantedWhenTheQueueIsKeptFull() {
        TrackFader fader = fader(true);

        fader.pause(1_000, true);
        for (long time = FadeShape.WATCH_MS; time < 1_000; time += FadeShape.WATCH_MS) {
            track.queued = 250;
            timer.advanceTo(time);
        }

        assertEquals("one ramp for the whole second", List.of("ramp out 1000"), track.calls);
        assertEquals(Phase.FADING_OUT, fader.phase());

        timer.advanceTo(1_000 + TrackFader.GRACE_MS);
        assertEquals(Phase.PAUSED, fader.phase());
        assertEquals(List.of("ramp out 1000", "pause"), track.calls);
    }

    @Test public void fedFadeOutIsShortenedBeforeTheAudioRunsOut() {
        TrackFader fader = fader(true);
        fader.pause(1_000, true);

        track.queued = 100;
        timer.advanceTo(FadeShape.WATCH_MS);
        assertEquals("still enough audio", List.of("ramp out 1000"), track.calls);

        track.queued = 50;
        timer.advanceTo(2 * FadeShape.WATCH_MS);
        long shortMs = FadeShape.shortFadeMs(50);
        assertEquals(List.of("ramp out 1000", "ramp out " + shortMs), track.calls);
        assertTrue("the short ramp ends before the audio does", shortMs < 50);
        assertEquals(Phase.FADING_OUT, fader.phase());

        timer.advanceTo(10_000);
        assertEquals("paused once, after the short ramp", List.of("ramp out 1000", "ramp out " + shortMs, "pause"),
                track.calls);
        assertEquals(Phase.PAUSED, fader.phase());
    }

    @Test public void aShortenedFadeIsNotShortenedAgain() {
        TrackFader fader = fader(true);
        fader.pause(1_000, true);
        track.queued = 30;

        timer.advanceTo(FadeShape.WATCH_MS);
        for (long time = 2 * FadeShape.WATCH_MS; time < 400; time += FadeShape.WATCH_MS) timer.advanceTo(time);

        long shortMs = FadeShape.shortFadeMs(30);
        assertEquals("one short ramp, then the pause", List.of("ramp out 1000", "ramp out " + shortMs, "pause"),
                track.calls);
    }

    @Test public void aSeekFadeOutIsNeverWatchedBecauseItsTrackIsNotFed() {
        TrackFader fader = fader(true);
        fader.pause(200);
        track.queued = 10;

        timer.advanceTo(100);

        assertEquals(List.of("ramp out 200"), track.calls);
        assertEquals(1, timer.pending());
    }

    @Test public void anUnknownQueueNeverShortensAFedFade() {
        TrackFader fader = fader(true);
        fader.pause(400, true);
        track.queued = -1;

        for (long time = FadeShape.WATCH_MS; time < 400; time += FadeShape.WATCH_MS) timer.advanceTo(time);

        assertEquals(List.of("ramp out 400"), track.calls);
    }

    @Test public void resumeDuringAFedFadeStopsTheWatchAndClimbsBack() {
        TrackFader fader = fader(true);
        fader.pause(1_000, true);
        timer.advanceTo(100);

        fader.play(0);
        track.queued = 10;
        track.calls.clear();

        for (long time = 115; time < 2_000; time += FadeShape.WATCH_MS) timer.advanceTo(time);

        assertEquals("no short ramp and no pause after the resume", 0, track.count("pause"));
        assertFalse(track.calls.stream().anyMatch(call -> call.startsWith("ramp out")));
        assertEquals(Phase.PLAYING, fader.phase());
    }

    private static final class FakeTrack implements TrackFader.Actuator {
        final List<String> calls = new ArrayList<>();
        boolean rampWorks = true;
        long queued = 1_000;

        int count(String call) {
            int total = 0;
            for (String entry : calls) if (entry.equals(call)) total++;
            return total;
        }

        public void play() { calls.add("play"); }

        public void pause() { calls.add("pause"); }

        public void flush() { calls.add("flush"); }

        public void release() { calls.add("release"); }

        public boolean ramp(boolean fadeIn, long durationMs) {
            calls.add("ramp " + (fadeIn ? "in " : "out ") + durationMs);
            return rampWorks;
        }

        public void clearRamp() { calls.add("clear"); }

        public long queuedMs() { return queued; }
    }

    private static final class ManualTimer implements TrackFader.Timer {
        private final List<long[]> due = new ArrayList<>();
        private final List<Runnable> tasks = new ArrayList<>();
        private long now;

        public void after(long delayMs, Runnable task) {
            due.add(new long[]{now + delayMs});
            tasks.add(task);
        }

        int pending() { return tasks.size(); }

        void advanceTo(long time) {
            now = time;
            for (int index = 0; index < tasks.size(); ) {
                if (due.get(index)[0] <= now) {
                    due.remove(index);
                    tasks.remove(index).run();
                } else {
                    index++;
                }
            }
        }
    }
}
