package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import dev.zioyre.ramblercustomendpoint.audio.AudioStreamer;
import dev.zioyre.ramblercustomendpoint.protocol.DictationContext;
import dev.zioyre.ramblercustomendpoint.protocol.StartMessageBuilder;
import dev.zioyre.ramblercustomendpoint.session.DictationSession;
import dev.zioyre.ramblercustomendpoint.testing.FakePcmSource;
import dev.zioyre.ramblercustomendpoint.testing.MockGateway;
import dev.zioyre.ramblercustomendpoint.testing.RecordingCallbacks;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

/**
 * Real loopback TCP + RFC 6455 integration tests of the full Protocol v1 lifecycle:
 * start → ready → binary PCM → partial → stop → processing → final, plus cancel and error.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class ProtocolIntegrationTest {
    private static DictationSession newSession(MockGateway gw, FakePcmSource mic,
            RecordingCallbacks cb, int silenceMs, String token) {
        CustomEndpointSettings.Snapshot settings = CustomEndpointSettings.Snapshot.defaults();
        DictationSession.Config c = new DictationSession.Config();
        c.endpoint = EndpointUrl.parse(gw.wsUrl());
        c.token = token;
        c.sessionId = "550e8400-e29b-41d4-a716-446655440000";
        c.silenceTimeoutMs = silenceMs;
        c.finalTimeoutMs = 5000;
        c.readyTimeoutMs = 5000;
        c.startMessage = id -> StartMessageBuilder.buildStart(id, settings, DictationContext.empty());
        return new DictationSession(c, mic, cb, Runnable::run);
    }

    @Test
    public void fullLifecycleStartReadyPcmPartialStopProcessingFinal() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.token = "tok";
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(12, 0, true, 10);
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = newSession(gw, mic, cb, 0, "tok");
            s.start();
            long deadline = System.currentTimeMillis() + 5000;
            while (cb.partials.size() < 3 && System.currentTimeMillis() < deadline) {
                Thread.sleep(10);
            }
            s.stop();
            assertTrue("session should finish", cb.await(8000));
            assertEquals("I was thinking we should ship it tomorrow.", cb.finalText);
            assertEquals("uh I was thinking we should ship it tomorrow", cb.rawTranscript);
            assertNull(cb.errorCode);
            assertEquals(DictationSession.State.FINISHED, s.state());
            assertEquals(Arrays.asList(DictationSession.State.CONNECTING, DictationSession.State.LISTENING,
                    DictationSession.State.PROCESSING, DictationSession.State.FINISHED), cb.states);
            assertTrue(cb.partials.toString(), cb.partials.contains("stt:I was thinking we should"));
            assertTrue(cb.partials.contains("llm:I was thinking we should ship"));
            assertFalse("levels reported", cb.levels.isEmpty());

            gw.awaitSession(3000);
            List<String> texts = gw.receivedText;
            JSONObject start = new JSONObject(texts.get(0));
            assertEquals("start", start.getString("type"));
            assertEquals(1, start.getInt("protocol_version"));
            assertEquals("pcm_s16le", start.getJSONObject("audio").getString("encoding"));
            assertEquals(16000, start.getJSONObject("audio").getInt("sample_rate"));
            assertEquals(1, start.getJSONObject("audio").getInt("channels"));
            assertEquals("auto", start.getString("mode"));
            assertEquals("stop", new JSONObject(texts.get(texts.size() - 1)).getString("type"));
            assertEquals(s.sessionId(), new JSONObject(texts.get(texts.size() - 1)).getString("session_id"));
            assertEquals("Bearer tok", gw.lastRequestHeaders.get("authorization"));
            assertEquals("/v1/rambler/stream", gw.lastRequestPath);
            assertFalse(gw.receivedBinarySizes.isEmpty());
            for (int size : gw.receivedBinarySizes) {
                assertEquals("80 ms pcm_s16le frames", AudioStreamer.FRAME_BYTES, size);
            }
            assertEquals(2560, AudioStreamer.FRAME_BYTES);
            assertTrue(gw.violations.toString(), gw.violations.isEmpty());
            // start strictly precedes all audio; stop strictly follows it.
            assertEquals("start", gw.events.get(0));
        }
    }

    @Test
    public void audioCapturedBeforeReadyIsBufferedAndFlushedInOrder() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.readyDelayMs = 400;
        b.partialEveryFrames = 0;
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(5, 0, true, 0); // all 5 frames exist before ready
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = newSession(gw, mic, cb, 0, "");
            s.start();
            long deadline = System.currentTimeMillis() + 3000;
            while (mic.produced() < 5 && System.currentTimeMillis() < deadline) {
                Thread.sleep(5);
            }
            s.stop(); // stop before ready → stop is deferred until ready + flush
            assertTrue(cb.await(8000));
            assertEquals("I was thinking we should ship it tomorrow.", cb.finalText);
            assertEquals(5, gw.receivedBinarySizes.size());
            List<String> eventsSnapshot = new java.util.ArrayList<>(gw.events);
            assertEquals(Arrays.asList("start", "stop"), eventsSnapshot.subList(0, 2));
        }
    }

    @Test
    public void silenceAutoStopSendsStopWithoutUserAction() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 0;
        try (MockGateway gw = new MockGateway(b)) {
            // 10 speech frames (800 ms) then 40 quiet frames (3.2 s) with a 2 s timeout.
            FakePcmSource mic = new FakePcmSource(10, 40, true, 1);
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = newSession(gw, mic, cb, 2000, "");
            s.start();
            assertTrue("auto-stop should finish the session", cb.await(10000));
            assertEquals(DictationSession.State.FINISHED, s.state());
            assertTrue(gw.events.contains("stop"));
            // 10 speech + 25 silent frames (2000 ms / 80 ms) reach the server before stop.
            assertTrue("frames=" + gw.receivedBinarySizes.size(),
                    gw.receivedBinarySizes.size() >= 35 && gw.receivedBinarySizes.size() <= 45);
        }
    }

    @Test
    public void cancelSendsCancelAndNeverDeliversFinal() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(1000, 0, true, 10);
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = newSession(gw, mic, cb, 0, "");
            s.start();
            long deadline = System.currentTimeMillis() + 3000;
            while (gw.receivedBinarySizes.size() < 3 && System.currentTimeMillis() < deadline) {
                Thread.sleep(5);
            }
            s.cancel();
            assertTrue(cb.await(3000));
            assertTrue(gw.awaitSession(3000));
            assertEquals(DictationSession.State.CANCELLED, s.state());
            assertNull(cb.finalText);
            assertNull(cb.errorCode);
            assertTrue(gw.events.toString(), gw.events.contains("cancel"));
            assertFalse(gw.events.contains("stop"));
            assertTrue(mic.produced() < 1000);
            s.stop(); // idempotent after terminal
            assertEquals(DictationSession.State.CANCELLED, s.state());
        }
    }

    @Test
    public void serverErrorFailsSessionAndStopsMicrophone() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.errorAfterFrames = 4;
        b.errorRetryable = false;
        b.partialEveryFrames = 0;
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(1000, 0, true, 5);
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = newSession(gw, mic, cb, 0, "");
            s.start();
            assertTrue(cb.await(5000));
            assertEquals("backend_error", cb.errorCode);
            assertEquals("STT backend crashed", cb.errorMessage);
            assertEquals(DictationSession.State.FAILED, s.state());
            int producedAtFailure = mic.produced();
            Thread.sleep(150);
            assertTrue("mic stopped", mic.produced() <= producedAtFailure + 1);
        }
    }

    @Test
    public void unauthorizedUpgradeReportsUnauthorized() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.token = "right";
        try (MockGateway gw = new MockGateway(b)) {
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = newSession(gw, new FakePcmSource(100, 0, true, 5), cb, 0, "wrong");
            s.start();
            assertTrue(cb.await(5000));
            assertEquals("unauthorized", cb.errorCode);
        }
    }

    @Test
    public void unreachableGatewayFailsFast() throws Exception {
        int port;
        try (java.net.ServerSocket tmp = new java.net.ServerSocket(0)) {
            port = tmp.getLocalPort();
        }
        CustomEndpointSettings.Snapshot settings = CustomEndpointSettings.Snapshot.defaults();
        DictationSession.Config c = new DictationSession.Config();
        c.endpoint = EndpointUrl.parse("ws://127.0.0.1:" + port);
        c.sessionId = "x";
        c.connectTimeoutMs = 1000;
        c.retryDelaysMs = new long[0];
        c.startMessage = id -> StartMessageBuilder.buildStart(id, settings, null);
        RecordingCallbacks cb = new RecordingCallbacks();
        FakePcmSource mic = new FakePcmSource(1000, 0, true, 5);
        new DictationSession(c, mic, cb, Runnable::run).start();
        assertTrue(cb.await(5000));
        assertEquals("connect_failed", cb.errorCode);
    }

    private static DictationSession retrying(MockGateway gw, FakePcmSource mic, RecordingCallbacks cb) {
        CustomEndpointSettings.Snapshot settings = CustomEndpointSettings.Snapshot.defaults();
        DictationSession.Config c = new DictationSession.Config();
        c.endpoint = EndpointUrl.parse(gw.wsUrl());
        c.sessionId = "first-attempt";
        c.finalTimeoutMs = 5000;
        c.readyTimeoutMs = 3000;
        c.retryDelaysMs = new long[] {50, 100, 150};
        c.startMessage = id -> StartMessageBuilder.buildStart(id, settings, DictationContext.empty());
        return new DictationSession(c, mic, cb, Runnable::run);
    }

    private static void awaitProduced(FakePcmSource mic, int n) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        while (mic.produced() < n && System.currentTimeMillis() < deadline) {
            Thread.sleep(5);
        }
        assertEquals(n, mic.produced());
    }

    private static void assertSameStartExceptSessionId(JSONObject a, JSONObject b) throws Exception {
        JSONObject x = new JSONObject(a.toString());
        JSONObject y = new JSONObject(b.toString());
        assertFalse("each attempt gets a new session_id",
                x.getString("session_id").equals(y.getString("session_id")));
        x.remove("session_id");
        y.remove("session_id");
        assertEquals(x.toString(), y.toString());
    }

    @Test
    public void droppedConnectionMidDictationReconnectsAndReplaysAllBufferedAudio() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 0;
        b.dropAfterFrames = 3;
        b.dropOnConnections = 1;
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(12, 0, true, 15);
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = retrying(gw, mic, cb);
            s.start();
            awaitProduced(mic, 12);
            Thread.sleep(150);
            s.stop();
            assertTrue(cb.await(8000));
            assertEquals("I was thinking we should ship it tomorrow.", cb.finalText);
            assertEquals(1, s.retriesUsed());
            assertEquals(2, gw.connections.get());
            assertEquals("every captured frame reached the new connection, in one piece",
                    Integer.valueOf(12), gw.framesPerConnection.get(1));
            assertSameStartExceptSessionId(gw.starts.get(0), gw.starts.get(1));
            assertEquals(s.sessionId(), gw.starts.get(1).getString("session_id"));
            assertEquals("retries are invisible to the UI state machine",
                    Arrays.asList(DictationSession.State.CONNECTING, DictationSession.State.LISTENING,
                            DictationSession.State.PROCESSING, DictationSession.State.FINISHED),
                    cb.states);
        }
    }

    @Test
    public void finalTimeoutRetriesWithANewSessionAndReplaysTheAudio() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 0;
        b.noFinalOnConnections = 1;
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(6, 0, true, 5);
            RecordingCallbacks cb = new RecordingCallbacks();
            CustomEndpointSettings.Snapshot settings = CustomEndpointSettings.Snapshot.defaults();
            DictationSession.Config c = new DictationSession.Config();
            c.endpoint = EndpointUrl.parse(gw.wsUrl());
            c.sessionId = "a";
            c.finalTimeoutMs = 400;
            c.finalTimeoutMaxMs = 400;
            c.retryDelaysMs = new long[] {50, 50, 50};
            c.startMessage = id -> StartMessageBuilder.buildStart(id, settings, DictationContext.empty());
            DictationSession s = new DictationSession(c, mic, cb, Runnable::run);
            s.start();
            awaitProduced(mic, 6);
            Thread.sleep(100);
            s.stop();
            assertTrue(cb.await(8000));
            assertEquals("I was thinking we should ship it tomorrow.", cb.finalText);
            assertEquals(1, s.retriesUsed());
            assertEquals(2, gw.connections.get());
            assertEquals(gw.framesPerConnection.get(0), gw.framesPerConnection.get(1));
            assertTrue(gw.events.contains("final-withheld"));
            assertTrue("old attempt is cancelled", gw.events.contains("cancel"));
        }
    }

    @Test
    public void retryableServerErrorRetriesThreeTimesThenFailsWithTheBestPartial() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 3; // "I was" arrives before the error on every attempt
        b.errorAfterFrames = 4;
        b.closeAfterError = true;
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(1000, 0, true, 5);
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = retrying(gw, mic, cb);
            s.start();
            assertTrue(cb.await(8000));
            assertEquals("backend_error", cb.errorCode);
            assertEquals(DictationSession.State.FAILED, s.state());
            assertEquals(3, s.retriesUsed());
            assertEquals("1 attempt + 3 retries", 4, gw.connections.get());
            assertEquals("I was", s.bestPartialText());
            assertFalse(s.failedBeforeDictation());
        }
    }

    @Test
    public void nonFatalErrorFramesAreLoggedAndIgnored() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 0;
        b.nonFatalErrorAfterFrames = 2;
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(8, 0, true, 10);
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = retrying(gw, mic, cb);
            s.start();
            awaitProduced(mic, 8);
            Thread.sleep(100);
            assertEquals(DictationSession.State.LISTENING, s.state());
            s.stop();
            assertTrue(cb.await(8000));
            assertTrue(gw.events.contains("nonfatal-error-sent"));
            assertNull(cb.errorCode);
            assertEquals("I was thinking we should ship it tomorrow.", cb.finalText);
            assertEquals(0, s.retriesUsed());
        }
    }

    @Test
    public void unknownErrorCodeFollowedByASocketCloseIsFatal() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 0;
        b.errorAfterFrames = 2;
        b.errorCode = "bad_request";
        b.errorRetryable = false;
        b.closeAfterError = true;
        try (MockGateway gw = new MockGateway(b)) {
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = retrying(gw, new FakePcmSource(1000, 0, true, 5), cb);
            s.start();
            assertTrue(cb.await(5000));
            assertEquals("bad_request", cb.errorCode);
            assertEquals("not retryable", 0, s.retriesUsed());
        }
    }

    @Test
    public void partialsDuringProcessingExtendTheFinalTimeout() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 0;
        b.processingPartials = 6;
        b.processingPartialIntervalMs = 150; // 900 ms of LLM streaming > 400 ms timeout
        try (MockGateway gw = new MockGateway(b)) {
            CustomEndpointSettings.Snapshot settings = CustomEndpointSettings.Snapshot.defaults();
            DictationSession.Config c = new DictationSession.Config();
            c.endpoint = EndpointUrl.parse(gw.wsUrl());
            c.sessionId = "x";
            c.finalTimeoutMs = 400;
            c.finalTimeoutMaxMs = 400;
            c.retryDelaysMs = new long[0];
            c.startMessage = id -> StartMessageBuilder.buildStart(id, settings, DictationContext.empty());
            FakePcmSource mic = new FakePcmSource(4, 0, true, 5);
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = new DictationSession(c, mic, cb, Runnable::run);
            s.start();
            awaitProduced(mic, 4);
            Thread.sleep(100);
            s.stop();
            assertTrue(cb.await(8000));
            assertNull(cb.errorCode);
            assertEquals("I was thinking we should ship it tomorrow.", cb.finalText);
            assertEquals(1, gw.connections.get());
        }
    }

    @Test
    public void finalTimeoutScalesWithDictationLength() throws Exception {
        assertEquals(30000, DictationSession.finalTimeoutFor(30000, 180000, 0));
        assertEquals(60000, DictationSession.finalTimeoutFor(30000, 180000, 60000));
        assertEquals("capped", 180000, DictationSession.finalTimeoutFor(30000, 180000, 600000));
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 0;
        try (MockGateway gw = new MockGateway(b)) {
            FakePcmSource mic = new FakePcmSource(25, 0, true, 2); // 2 s of audio
            RecordingCallbacks cb = new RecordingCallbacks();
            DictationSession s = retrying(gw, mic, cb);
            s.start();
            awaitProduced(mic, 25);
            Thread.sleep(100);
            s.stop();
            assertEquals("5 s base + 2000 ms / 2", 6000, s.armedFinalTimeoutMs());
            assertTrue(cb.await(8000));
        }
    }

    @Test
    public void failFastBeforeReadyReportsTheConnectFailureWithoutRetries() throws Exception {
        int port;
        try (java.net.ServerSocket tmp = new java.net.ServerSocket(0)) {
            port = tmp.getLocalPort();
        }
        CustomEndpointSettings.Snapshot settings = CustomEndpointSettings.Snapshot.defaults();
        DictationSession.Config c = new DictationSession.Config();
        c.endpoint = EndpointUrl.parse("ws://127.0.0.1:" + port);
        c.sessionId = "x";
        c.connectTimeoutMs = 1000;
        c.failFastBeforeReady = true;
        c.startMessage = id -> StartMessageBuilder.buildStart(id, settings, null);
        RecordingCallbacks cb = new RecordingCallbacks();
        FakePcmSource mic = new FakePcmSource(1000, 0, true, 5);
        DictationSession s = new DictationSession(c, mic, cb, Runnable::run);
        s.start();
        assertTrue(cb.await(3000));
        assertEquals("connect_failed", cb.errorCode);
        assertEquals(0, s.retriesUsed());
        assertTrue("eligible for the opt-in Google fallback", s.failedBeforeDictation());
    }
}
