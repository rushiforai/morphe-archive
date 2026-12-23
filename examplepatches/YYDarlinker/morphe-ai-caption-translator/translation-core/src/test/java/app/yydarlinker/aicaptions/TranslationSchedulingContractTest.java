package app.yydarlinker.aicaptions;

import static org.junit.Assert.*;

import android.media.session.PlaybackState;
import android.os.SystemClock;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import okhttp3.mockwebserver.MockResponse;
import org.json.JSONArray;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
@LooperMode(LooperMode.Mode.PAUSED)
public class TranslationSchedulingContractTest extends TranslationPlaybackFixture {
    @Test public void playbackRoundBudget() throws Exception {
        activate();
        awaitText(TRANSLATION);
        measuring = true;
        for (String mode : List.of("paused", "playing", "hook", "fallback")) {
            clockReads = mediaReads = surfaces = positions = 0;
            playing = mode.equals("playing");
            missingNative = mode.equals("fallback");
            if (mode.equals("hook")) {
                for (int i = 0; i < 10; i++) at(i * 40);
            } else idle(800);
            System.out.println("CLOCK_BUDGET " + mode + " native=" + clockReads + " media=" + mediaReads
                    + " surfaces=" + surfaces + " positions=" + positions);
            assertEquals(10, positions);
            assertEquals(10, clockReads);
            assertEquals(missingNative ? 10 : 0, mediaReads);
            assertEquals(mode.equals("hook") ? 0 : 10, surfaces);
        }
    }

    @Test public void delayedGuardResamplesPausedScrubbingAfterDispatch() throws Exception {
        activate();
        awaitText(TRANSLATION);
        measuring = true;
        for (long seek : new long[] {420, 1700, 650, 660}) {
            at(seek);
            assertEquals(seek, lastDisplay);
        }
        assertEquals(4, clockReads);
        position = 1250;
        assertEquals(1250, guard.displayPosition(lastDisplay));
        assertEquals(5, clockReads);
        assertEquals(0, mediaReads);
    }

    @Test public void missingNativeFallsBackToMediaThenYieldsToNative() throws Exception {
        missingNative = true;
        activate();
        awaitText(TRANSLATION);
        media = new PlaybackState.Builder().setState(PlaybackState.STATE_PAUSED, 1200, 0,
                SystemClock.elapsedRealtime()).build();
        measuring = true;
        idle(80);
        assertEquals(1200, lastDisplay);
        missingNative = false;
        position = 650;
        idle(80);
        assertEquals(650, lastDisplay);
        assertEquals(1, mediaReads);
    }

    @Test public void speedSwitchUpdatesProjectionOnNextRound() throws Exception {
        activate();
        awaitText(TRANSLATION);
        playing = true;
        measuring = true;
        for (float rate : new float[] {1.25f, 1.5f, 2f, 1f}) {
            playbackSpeed = rate;
            missingNative = false;
            at(position + 200);
            assertEquals(position, lastDisplay);
            missingNative = true;
            idle(80);
            long projected = guard.displayPosition(lastDisplay);
            assertEquals(position + Math.round(80 * rate), projected);
        }
        assertEquals(12, clockReads);
        assertEquals(4, mediaReads);
    }

    @Test public void lateNativeReadCannotRewindOrFabricateASeek() {
        var clock = new RebuildClock();
        clock.acceptNative(VIDEO, 2400, 100, PlaybackState.STATE_PAUSED, 1);
        long serial = clock.seekSerial();
        clock.acceptNative(VIDEO, 300, 90, PlaybackState.STATE_PLAYING, 2);
        assertEquals(serial, clock.seekSerial());
        assertEquals(2400, clock.observation(110).position);
        assertTrue(clock.observation(110).paused());
    }

    static final String RUNNING = "预算每年都在增长，而军队变化缓慢。";
    static final String LANDING = "新的播放位置。";

    @Test public void playingBootstrapSchedulesPrefetchWhileColdProbeOwnsTheFirstPost() throws Exception {
        source = sentences(18);
        playing = true;
        at(500);
        var release = new CountDownLatch(1);
        reply = (http, payload) -> {
            if (payload.getString("block").startsWith("b0_")) assertTrue(release.await(6, TimeUnit.SECONDS));
            return envelope(response(payload, RUNNING));
        };
        try {
            activate();
            await("opening request underway", () -> !requests.isEmpty());
            at(500);
            await("prefetch scheduled while opening probes", () -> diagnostics.stream()
                    .anyMatch(line -> line.startsWith("REBUILD_REQUEST ") && line.contains("purpose=prefetch")));
            assertTrue(requests.get(0).getString("block").startsWith("b0_"));
            assertEquals(1, requests.size());
            assertTrue(frames.isEmpty());
        } finally {
            release.countDown();
        }
        awaitText(RUNNING);
        await("prefetch reuses the opening strategy", () -> requests.size() >= 2);
        assertTrue(requests.get(1).getString("block").startsWith("b1_"));
    }

    @Test public void pausedBootstrapRequestsOnlyTheLandingBlock() throws Exception {
        source = sentences(18);
        reply = (http, payload) -> envelope(response(payload, RUNNING));
        activate();
        awaitText(RUNNING);
        idle(2_000);
        assertEquals(1, requests.size());
    }

    @Test public void seekRevokesTheOldRenderGuardAndShowsTheNewLanding() throws Exception {
        source = sentences(20);
        reply = (http, payload) -> envelope(response(payload,
                payload.getString("block").startsWith("b0_") ? RUNNING : LANDING));
        activate();
        awaitText(RUNNING);
        var old = guard;
        var priorWindow = sourceOwner;
        assertTrue(priorWindow.sourceGenerationValid());
        at(80_000);
        awaitText(LANDING);
        assertFalse(priorWindow.sourceGenerationValid());
        assertTrue(sourceOwner.sourceGenerationValid());
        assertFalse(old.isValid());
        assertTrue(guard.isValid());
    }

    @Test public void twoFocusAndTwoPrefetchPostsLeaveLaterSeeksQueuedUntilASlotFrees() throws Exception {
        source = sentences(34);
        playing = true;
        at(500);
        var release = new CountDownLatch(1);
        AtomicInteger received = new AtomicInteger();
        reply = (http, payload) -> {
            if (received.incrementAndGet() > 1) assertTrue(release.await(7, TimeUnit.SECONDS));
            return envelope(response(payload, RUNNING));
        };
        try {
            activate();
            awaitText(RUNNING);
            await("two prefetch posts", () -> requests.size() >= 3);
            at(66_000);
            await("first seek's focus post", () -> requests.size() >= 4);
            at(110_000);
            await("second seek's focus post", () -> requests.size() >= 5);
            at(170_000);
            at(225_000);
            idle(200);
            assertEquals(5, requests.size());
            assertEquals(2, diagnostics.stream().filter(line -> line.startsWith("REBUILD_REQUEST ")
                    && line.contains("purpose=prefetch")).count());
        } finally {
            release.countDown();
        }
        await("newest seek gets the free slot", () -> requests.size() >= 6);
        assertTrue(requests.get(5).getString("source_text").contains("sentence 28"));
    }

    @Test public void providerContentFilterDoesNotWasteMorePostsOnTheSameBlock() throws Exception {
        reply = (http, payload) -> new MockResponse().setResponseCode(400).setBody("data_inspection_failed");
        activate();
        await("provider filter", () -> diagnostics.stream().anyMatch(line -> line.contains("reason=content_filter")));
        idle(60_000);
        assertEquals(1, requests.size());
        assertTrue(frames.stream().allMatch(frame -> frame.text.equals("…")));
    }

    @Test public void permanentlyBadPaidRepliesReachAnAbandonmentBudget() throws Exception {
        // Give each failure a framed response and close the connection. Empty 503 responses
        // on a persistent connection can leave the JDK and MockWebServer racing over reuse.
        reply = (http, payload) -> new MockResponse().setResponseCode(503)
                .setHeader("Content-Type", "application/json")
                .setHeader("Connection", "close")
                .setBody("{\"error\":{\"message\":\"Service unavailable\"}}");
        activate();
        for (int attempt = 1; attempt <= 5; attempt++) {
            final int posted = attempt;
            await("provider completed HTTP 503 attempt " + posted, () -> diagnostics.stream()
                    .filter(line -> line.startsWith("REBUILD_EVENTS_REJECTED ") && line.contains(";reason=http_503;"))
                    .count() >= posted);
            assertEquals(posted, requests.size());
            // Cross one 503 cooldown plus one tick, even if the next reply arrives immediately.
            idle(5_080);
            at(position);
        }
        await("bounded budget exhausted", () -> diagnostics.stream().anyMatch(line -> line.startsWith("REBUILD_BLOCK_ABANDONED ")));
        assertEquals(5, requests.size());
        assertEquals(5, server.getRequestCount());
        idle(120_000);
        for (int i = 0; i < 3; i++) {
            at(position);
            idle(80);
        }
        assertEquals(5, requests.size());
        assertEquals(5, server.getRequestCount());
    }

    @Test public void rejectedGapRepairCannotSpendTheWholeBlockBudget() throws Exception {
        source = sentences(1);
        AtomicInteger calls = new AtomicInteger();
        reply = (http, payload) -> {
            if (calls.incrementAndGet() == 1) {
                return envelope(response(payload, new JSONArray().put(event(quote(payload, 0, 7), RUNNING))));
            }
            return new MockResponse().setResponseCode(400).setBody("data_inspection_failed");
        };
        activate();
        await("failed limited subrange request", () -> diagnostics.stream().anyMatch(line -> line.startsWith("REBUILD_HOLE_FAILED ")));
        idle(60_000);
        assertEquals(2, requests.size());
        assertTrue(requests.get(1).getString("repair").startsWith("Translate only this missing source range"));
    }

    @Test public void seekAcrossSourceOnlyCaptionsCannotStartPrefetchOrRepair() throws Exception {
        source = sentences(15);
        playing = true;
        original();
        await("first source caption", () -> !frames.isEmpty());
        for (long position : List.of(95_000L, 20_000L, 50_000L)) {
            at(position);
            idle(1_000);
        }
        assertEquals(0, requests.size());
        assertTrue(frames.size() >= 2);
    }
}

