/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.testing.RecordingHttpServer;
import app.morphe.extension.youtube.testing.RecordingHttpServer.Reply;
import app.morphe.extension.youtube.testing.RecordingHttpServer.Request;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

/**
 * The connection test of the custom provider against a local server that records every request.
 * The text of a string resource is its key, as the test application has no string resources.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class CustomProviderConnectionTestFlowTest {
    private static final String API_KEY = "sk-test/SECRET+1234";
    private static final String MODEL = "claude-haiku-5-5";

    private RecordingHttpServer server;
    private volatile Function<Request, Reply> responder;

    @Before
    public void setUp() throws Exception {
        YouTubeTestApp.install();
        ShadowToast.reset();

        responder = request -> completion("OK");
        server = new RecordingHttpServer(request -> responder.apply(request));

        Settings.GOOGLE_VOT_TRANSLATION_SERVICE.save("custom");
        Settings.GOOGLE_VOT_CUSTOM_BASE_URL.save("http://127.0.0.1:" + server.port() + "/v1/gateway");
        Settings.GOOGLE_VOT_CUSTOM_API_KEY.save(API_KEY);
        Settings.GOOGLE_VOT_CUSTOM_MODEL.save(MODEL);
    }

    @After
    public void tearDown() {
        server.stop();
    }

    private static Reply completion(String content) {
        try {
            JSONObject message = new JSONObject().put("role", "assistant").put("content", content);
            JSONObject response = new JSONObject().put("choices", new org.json.JSONArray()
                    .put(new JSONObject().put("index", 0).put("message", message)));
            return new Reply(200, "application/json", response.toString());
        } catch (Exception ex) {
            throw new AssertionError(ex);
        }
    }

    @Test
    public void oneSmallRequestWithTheSavedFieldsAnswersWithStatusModelAndReply() throws Exception {
        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertEquals(1, server.requests().size());
        Request request = server.requests().get(0);
        assertEquals("POST", request.method);
        assertEquals("/v1/gateway/chat/completions", request.path);
        assertEquals("Bearer " + API_KEY, request.headers.get("authorization"));
        assertTrue(request.headers.get("user-agent").startsWith("Mozilla/5.0"));

        JSONObject body = new JSONObject(request.body);
        assertEquals(MODEL, body.getString("model"));
        assertEquals(2, body.length());
        assertEquals(1, body.getJSONArray("messages").length());
        assertTrue(request.body.length() < 300);

        assertTrue(result.success);
        assertEquals(200, result.httpStatus);
        assertEquals(MODEL, result.model);
        assertEquals("127.0.0.1", result.host);
        assertEquals("OK", result.text);
        assertTrue(result.latencyMs >= 0);
    }

    @Test
    public void changedFieldsAreUsedByTheNextTest() {
        Settings.GOOGLE_VOT_CUSTOM_MODEL.save("another-model");
        Settings.GOOGLE_VOT_CUSTOM_API_KEY.save("");

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertEquals("another-model", result.model);
        assertFalse(server.requests().get(0).headers.containsKey("authorization"));
    }

    @Test
    public void rejectedKeyIsShownWithStatusAndReasonButNeverTheKey() {
        responder = request -> new Reply(401, "application/json", "{\"detail\":{\"message\":\"Invalid API key "
                + API_KEY + " and escaped sk-test\\/SECRET+1234\"}}");

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertFalse(result.success);
        assertEquals(401, result.httpStatus);
        assertEquals("Invalid API key *** and escaped ***", result.text);
        assertFalse(CustomProviderConnectionTest.formatReport(result, "custom").contains(API_KEY));
    }

    @Test
    public void echoedKeyInTheModelReplyIsRemoved() {
        responder = request -> completion("your key is " + API_KEY);

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertTrue(result.success);
        assertEquals("your key is ***", result.text);
    }

    @Test
    public void longReplyIsCutToAWholeDialogAmount() {
        responder = request -> completion("x".repeat(5_000));

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertTrue(result.success);
        assertTrue(result.text.length() <= 301);
    }

    @Test
    public void answerFarLargerThanAChatCompletionIsReadOnlyInPart() {
        responder = request -> completion("x".repeat(200_000));

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertEquals(200, result.httpStatus);
        assertTrue(result.text.length() <= 301);
    }

    @Test
    public void errorPageOfAProxyIsShownAsOneBoundedLine() {
        responder = request -> new Reply(502, "text/html",
                "<html>\n<body>\n  <h1>502 Bad Gateway</h1>\n</body>\n</html>" + " padding".repeat(5000));

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertEquals(502, result.httpStatus);
        assertFalse(result.success);
        assertFalse(result.text.contains("\n"));
        assertTrue(result.text.startsWith("<html> <body> <h1>502 Bad Gateway</h1>"));
        assertTrue(result.text.length() <= 301);
    }

    @Test
    public void successStatusWithoutAChatCompletionIsNotASuccess() {
        responder = request -> new Reply(200, "application/json", "{\"detail\":\"no such model\"}");

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertFalse(result.success);
        assertEquals(200, result.httpStatus);
        assertEquals("no such model", result.text);
        assertTrue(CustomProviderConnectionTest.formatReport(result, "custom")
                .contains("morphe_vot_custom_test_not_chat_completion"));
    }

    @Test
    public void unreachableServerHasNoStatusAndTheReason() {
        server.stop();

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertFalse(result.success);
        assertEquals(0, result.httpStatus);
        assertTrue(result.text, result.text.contains("ConnectException"));
        assertTrue(CustomProviderConnectionTest.formatReport(result, "custom")
                .contains("morphe_vot_custom_test_status_none"));
    }

    @Test
    public void reportNamesTheOtherProviderWhenVoiceOverDoesNotUseTheCustomOne() {
        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertFalse(CustomProviderConnectionTest.formatReport(result, "custom")
                .contains("morphe_vot_custom_test_provider_note"));
        assertTrue(CustomProviderConnectionTest.formatReport(result, "google")
                .contains("morphe_vot_custom_test_provider_note"));
    }

    @Test
    public void secondTapWhileATestRunsSendsNothingMore() throws Exception {
        responder = request -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {
            }
            return completion("OK");
        };
        AtomicInteger finished = new AtomicInteger();

        assertTrue(CustomProviderConnectionTest.start(null, finished::incrementAndGet));
        assertFalse(CustomProviderConnectionTest.start(null, finished::incrementAndGet));
        waitUntilFinished(finished, 1);

        assertEquals(1, server.requests().size());
        assertEquals(1, finished.get());

        // The next tap after the result starts a new test.
        assertTrue(CustomProviderConnectionTest.start(null, finished::incrementAndGet));
        waitUntilFinished(finished, 2);
        assertEquals(2, server.requests().size());
    }

    @Test
    public void unusableFieldsSendNothingAndFreeTheButton() throws Exception {
        Settings.GOOGLE_VOT_CUSTOM_MODEL.save("");
        AtomicInteger finished = new AtomicInteger();

        assertTrue(CustomProviderConnectionTest.start(null, finished::incrementAndGet));
        waitUntilFinished(finished, 1);

        assertTrue(server.requests().isEmpty());
        assertTrue(CustomProviderConnectionTest.start(null, finished::incrementAndGet));
        waitUntilFinished(finished, 2);
    }

    @Test
    public void resultForAScreenThatIsGoneIsDroppedWithoutAToastAndTheButtonIsFree() throws Exception {
        Activity destroyed = Robolectric.buildActivity(Activity.class).create().destroy().get();
        AtomicInteger finished = new AtomicInteger();

        assertTrue(CustomProviderConnectionTest.start(destroyed, finished::incrementAndGet));
        waitUntilFinished(finished, 1);

        assertEquals(1, server.requests().size());
        assertEquals("the report holds settings details and is shown nowhere else", 0, ShadowToast.shownToastCount());
        assertTrue(CustomProviderConnectionTest.start(destroyed, finished::incrementAndGet));
        waitUntilFinished(finished, 2);
    }

    @Test
    public void keyPastedAsTheModelIsNeverShown() {
        Settings.GOOGLE_VOT_CUSTOM_MODEL.save(API_KEY);
        responder = request -> new Reply(404, "application/json",
                "{\"error\":{\"message\":\"model " + API_KEY + " not found\"}}");

        OpenAiChatClient.ConnectionTestResult result = OpenAiChatClient.testConnection();

        assertEquals("***", result.model);
        assertEquals("model *** not found", result.text);
        assertFalse(CustomProviderConnectionTest.formatReport(result, "google").contains(API_KEY));
    }

    private static void waitUntilFinished(AtomicInteger finished, int expected) throws Exception {
        final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (finished.get() < expected) {
            if (System.nanoTime() > deadline) throw new AssertionError("test did not finish");
            ShadowLooper.idleMainLooper();
            Thread.sleep(5);
        }
    }
}
