/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.testing.RecordingHttpServer;
import app.morphe.extension.youtube.testing.RecordingHttpServer.Reply;
import app.morphe.extension.youtube.testing.RecordingHttpServer.Request;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

/**
 * Runs the real translation code of the voice over translation against a local HTTP server that
 * records every request, shaped like the gateway of the issue reporter (BAZE): POST to
 * {@code <base>/chat/completions}, Bearer key, FastAPI style {@code detail} errors.
 *
 * <p>The toast text is the string key, as the test application has no string resources.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class CustomProviderRequestFlowTest {
    private static final String API_KEY = "sk-test-SECRET-1234";
    private static final String MODEL = "claude-sonnet-5";

    private RecordingHttpServer server;
    private volatile Function<Request, Reply> responder;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Before
    public void setUp() throws Exception {
        YouTubeTestApp.install();
        ShadowToast.reset();
        allowProviderToast();

        responder = CustomProviderRequestFlowTest::translateEveryLine;
        server = new RecordingHttpServer(request -> responder.apply(request));

        Settings.GOOGLE_VOT_TRANSLATION_SERVICE.save("custom");
        Settings.GOOGLE_VOT_CUSTOM_BASE_URL.save("http://127.0.0.1:" + server.port() + "/v1/gateway");
        Settings.GOOGLE_VOT_CUSTOM_API_KEY.save(API_KEY);
        Settings.GOOGLE_VOT_CUSTOM_MODEL.save(MODEL);
    }

    /** The patch shows one provider error per video, and keeps that state between tests. */
    private static void allowProviderToast() throws Exception {
        Field shown = GoogleVoiceOverTranslationPatch.class.getDeclaredField("httpErrorDialogShownThisVideo");
        shown.setAccessible(true);
        shown.set(null, false);
    }

    @After
    public void tearDown() {
        server.stop();
        executor.shutdownNow();
    }

    /** A gateway that answers like OpenAI: every numbered input line comes back translated. */
    private static Reply translateEveryLine(Request request) {
        try {
            JSONArray messages = new JSONObject(request.body).getJSONArray("messages");
            String[] lines = messages.getJSONObject(1).getString("content").split("\n");
            StringBuilder answer = new StringBuilder();
            for (String line : lines) {
                int colon = line.indexOf(": ");
                if (answer.length() > 0) answer.append('\n');
                answer.append(line, 0, colon).append(": [ko] ").append(line.substring(colon + 2));
            }
            JSONObject response = new JSONObject().put("id", "chatcmpl-1").put("choices", new JSONArray()
                    .put(new JSONObject().put("index", 0).put("message",
                            new JSONObject().put("role", "assistant").put("content", answer.toString()))));
            return new Reply(200, "application/json", response.toString());
        } catch (Exception ex) {
            return new Reply(500, "text/plain", ex.toString());
        }
    }

    /** Segments as the caption fetcher builds them from a YouTube json3 caption track. */
    private static List<TranscriptSegment> captionSegments(int sentences) throws Exception {
        JSONArray events = new JSONArray();
        for (int i = 0; i < sentences; i++) {
            events.put(new JSONObject()
                    .put("tStartMs", i * 4000L)
                    .put("dDurationMs", 3500)
                    .put("segs", new JSONArray().put(new JSONObject()
                            .put("utf8", "This is caption sentence number " + i
                                    + " and it keeps talking for a little while."))));
        }
        Method parse = TranscriptFetcher.class.getDeclaredMethod("parseJson3", String.class, String.class);
        parse.setAccessible(true);
        //noinspection unchecked
        return (List<TranscriptSegment>) parse.invoke(null, new JSONObject().put("events", events).toString(), "en");
    }

    /**
     * Runs the translation off the main thread, while the main looper delivers its updates.
     *
     * @return the segments as the last update published them.
     */
    private List<TranscriptSegment> translate(List<TranscriptSegment> segments) throws Exception {
        AtomicReference<List<TranscriptSegment>> published = new AtomicReference<>(segments);
        Future<?> result = executor.submit(() -> TranscriptTranslator.translate(
                "video123", segments, "ko-KR", published::set, null));
        final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (!result.isDone()) {
            if (System.nanoTime() > deadline) fail("translation did not finish");
            ShadowLooper.idleMainLooper();
            Thread.sleep(5);
        }
        ShadowLooper.idleMainLooper();
        result.get();
        return published.get();
    }

    private String latestToast() {
        ShadowLooper.idleMainLooper();
        return ShadowToast.getTextOfLatestToast();
    }

    private int toastCount() {
        ShadowLooper.idleMainLooper();
        return ShadowToast.shownToastCount();
    }

    @Test
    public void captionsInTheTargetLanguageNeverReachTheProvider() {
        assertTrue(TranscriptFetcher.isSpokenLanguageDifferent("ko-KR", "en"));
        assertFalse(TranscriptFetcher.isSpokenLanguageDifferent("en-US", "en"));
        assertFalse(TranscriptFetcher.isSpokenLanguageDifferent("ko-KR", "ko"));
    }

    @Test
    public void captionsAreSentToTheGatewayAsAnAuthenticatedChatCompletion() throws Exception {
        List<TranscriptSegment> segments = captionSegments(6);

        List<TranscriptSegment> translated = translate(segments);

        assertFalse(server.requests().isEmpty());
        Request first = server.requests().get(0);
        assertEquals("POST", first.method);
        assertEquals("/v1/gateway/chat/completions", first.path);
        assertEquals("Bearer " + API_KEY, first.headers.get("authorization"));
        assertEquals("application/json", first.headers.get("content-type"));
        assertEquals("application/json", first.headers.get("accept"));
        assertTrue(first.headers.get("user-agent").startsWith("Mozilla/5.0"));

        JSONObject body = new JSONObject(first.body);
        assertEquals(MODEL, body.getString("model"));
        assertFalse(body.has("stream"));
        assertEquals(2, body.getJSONArray("messages").length());

        assertEquals(segments.size(), translated.size());
        for (TranscriptSegment segment : translated) assertTrue(segment.text, segment.text.startsWith("[ko] "));
        assertEquals(0, toastCount());
    }

    @Test
    public void longVideoIsTranslatedInSeveralBatchesThatEachCarryTheKey() throws Exception {
        List<TranscriptSegment> segments = captionSegments(80);

        List<TranscriptSegment> translated = translate(segments);

        assertTrue("expected several batches, got " + server.requests().size(), server.requests().size() > 3);
        for (Request request : server.requests()) {
            assertEquals("Bearer " + API_KEY, request.headers.get("authorization"));
            assertTrue(request.body.length() < 4000);
        }
        for (TranscriptSegment segment : translated) assertTrue(segment.text, segment.text.startsWith("[ko] "));
    }

    @Test
    public void gatewayAuthenticationErrorIsShownWithItsReasonAndNeverTheKey() throws Exception {
        responder = request -> new Reply(401, "application/json", "{\"detail\":{\"code\":401,\"message\":"
                + "\"authentication_error - Invalid API key " + API_KEY + "\"}}");

        translate(captionSegments(6));

        assertEquals("morphe_vot_custom_error: authentication_error - Invalid API key ***", latestToast());
        assertEquals("a rejected key must not be retried for every batch", 1, server.requests().size());
    }

    @Test
    public void firewallBlockWithPlainTextBodyIsShown() throws Exception {
        responder = request -> new Reply(403, "text/plain", "error code: 1010");

        translate(captionSegments(6));

        assertEquals("morphe_vot_custom_error: error code: 1010", latestToast());
    }

    @Test
    public void redirectIsShownAsAnErrorInsteadOfBeingLostSilently() throws Exception {
        responder = request -> new Reply(307, "text/plain", "")
                .header("Location", "http://127.0.0.1:1/v1/gateway/chat/completions/");

        translate(captionSegments(6));

        assertEquals("morphe_vot_custom_error", latestToast());
        assertEquals(1, server.requests().size());
    }

    @Test
    public void successAnswerWithoutChoicesIsShown() throws Exception {
        responder = request -> new Reply(200, "application/json", "{\"detail\":\"no model\"}");

        translate(captionSegments(6));

        assertEquals("morphe_vot_provider_failure", latestToast());
    }

    @Test
    public void unreachableServerIsShownOnceInsteadOfFailingEveryBatchSilently() throws Exception {
        server.stop();

        translate(captionSegments(80));

        assertEquals("morphe_vot_provider_failure", latestToast());
        assertEquals(1, toastCount());
    }

    @Test
    public void baseUrlWithoutSchemeSendsNothingButTellsTheUser() throws Exception {
        Settings.GOOGLE_VOT_CUSTOM_BASE_URL.save("api.baze.co/v1/gateway");

        translate(captionSegments(6));

        assertTrue(server.requests().isEmpty());
        assertEquals("morphe_vot_custom_base_url_invalid", latestToast());
    }

    @Test
    public void emptyModelSendsNothingButTellsTheUser() throws Exception {
        Settings.GOOGLE_VOT_CUSTOM_MODEL.save("  ");

        translate(captionSegments(6));

        assertTrue(server.requests().isEmpty());
        assertEquals("morphe_vot_custom_model_missing", latestToast());
    }

    @Test
    public void captionLinesAreTranslatedWithTheSameRequest() throws Exception {
        List<String> translated = OpenAiChatClient.translateLines(
                List.of("Hello there", "How are you"), "ko-KR", 5000, connection -> {});

        assertEquals(List.of("[ko] Hello there", "[ko] How are you"), translated);
        assertEquals("/v1/gateway/chat/completions", server.requests().get(0).path);
    }

    @Test
    public void captionLineErrorsCarryStatusRetryAdviceAndNoKey() {
        responder = request -> new Reply(429, "application/json",
                "{\"detail\":{\"code\":429,\"message\":\"slow down\"}}").header("Retry-After", "5");
        try {
            OpenAiChatClient.translateLines(List.of("Hello"), "ko-KR", 5000, connection -> {});
            fail("expected a failure");
        } catch (OpenAiChatClient.ChatException failure) {
            assertEquals(429, failure.httpStatus);
            assertEquals("slow down", failure.detail);
            assertEquals(5000, failure.retryAfterMs);
            assertTrue(failure.isRetryable());
        }

        responder = request -> new Reply(401, "application/json", "{\"detail\":\"bad key " + API_KEY + "\"}");
        try {
            OpenAiChatClient.translateLines(List.of("Hello"), "ko-KR", 5000, connection -> {});
            fail("expected a failure");
        } catch (OpenAiChatClient.ChatException failure) {
            assertEquals(401, failure.httpStatus);
            assertFalse(failure.isRetryable());
            assertFalse(failure.getMessage().contains(API_KEY));
            assertFalse(failure.detail.contains(API_KEY));
        }
    }

    @Test
    public void localServerWithoutKeyGetsNoAuthorizationHeader() throws Exception {
        Settings.GOOGLE_VOT_CUSTOM_API_KEY.save("");

        OpenAiChatClient.translateLines(List.of("Hello"), "ko-KR", 5000, connection -> {});

        assertFalse(server.requests().get(0).headers.containsKey("authorization"));
        assertNotNull(server.requests().get(0).headers.get("user-agent"));
    }

    @Test
    public void toastsAreOfTheShortOrLongKind() throws Exception {
        responder = request -> new Reply(403, "text/plain", "error code: 1010");

        translate(captionSegments(6));
        ShadowLooper.idleMainLooper();

        assertEquals(Toast.LENGTH_LONG, ShadowToast.getLatestToast().getDuration());
    }
}
