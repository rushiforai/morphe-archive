/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-11
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.testing.RecordingHttpServer;
import app.morphe.extension.youtube.testing.RecordingHttpServer.Reply;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

/** Caption translation with the custom provider, against a local recording HTTP server. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class CaptionCustomTranslatorTest {
    private RecordingHttpServer server;
    private volatile int status = 200;
    private volatile String errorBody = "";
    private volatile String answerOverride;
    private CaptionCustomTranslator translator;

    @Before
    public void setUp() throws Exception {
        YouTubeTestApp.install();
        ShadowToast.reset();
        translator = new CaptionCustomTranslator();

        server = new RecordingHttpServer(request -> {
            try {
                return status == 200
                        ? new Reply(200, "application/json", answerFor(request.body))
                        : new Reply(status, "application/json", errorBody);
            } catch (Exception ex) {
                return new Reply(500, "text/plain", ex.toString());
            }
        });

        Settings.GOOGLE_VOT_CUSTOM_BASE_URL.save("http://127.0.0.1:" + server.port() + "/v1");
        Settings.GOOGLE_VOT_CUSTOM_API_KEY.save("sk-caption");
        Settings.GOOGLE_VOT_CUSTOM_MODEL.save("local-model");
    }

    @After
    public void tearDown() {
        server.stop();
    }

    private List<String> requestBodies() {
        List<String> bodies = new ArrayList<>();
        for (RecordingHttpServer.Request request : server.requests()) bodies.add(request.body);
        return bodies;
    }

    private String answerFor(String requestBody) throws Exception {
        String content = answerOverride;
        if (content == null) {
            String[] lines = new JSONObject(requestBody).getJSONArray("messages").getJSONObject(1)
                    .getString("content").split("\n");
            StringBuilder answer = new StringBuilder();
            for (String line : lines) {
                if (answer.length() > 0) answer.append('\n');
                int colon = line.indexOf(": ");
                answer.append(line, 0, colon).append(": de ").append(line.substring(colon + 2));
            }
            content = answer.toString();
        }
        return new JSONObject().put("choices", new JSONArray().put(new JSONObject()
                .put("message", new JSONObject().put("content", content)))).toString();
    }

    @Test
    public void textsAreTranslatedInOneAuthenticatedRequestAndCachedAfterwards() throws Exception {
        List<String> first = translator.translate("en", "de", List.of("Hello", "Good morning"));

        assertEquals(List.of("de Hello", "de Good morning"), first);
        assertEquals(1, requestBodies().size());
        assertEquals("Bearer sk-caption", server.requests().get(0).headers.get("authorization"));
        assertEquals("de Hello", translator.cached("en", "de", "Hello"));

        List<String> second = translator.translate("en", "de", List.of("Hello", "Good morning"));

        assertEquals(first, second);
        assertEquals("cached texts must not be requested again", 1, requestBodies().size());
    }

    @Test
    public void numberedLeadingPeriodIsReassignedOnlyForDisplay() {
        answerOverride = "1: … 끝났습니다\n2: . 하지만";
        var rows = CaptionSessionTest.generatedRows(0, 2000, 2000, 4300);
        var session = new CaptionSession(rows, "en", "ko", null, translator, Runnable::run, () -> {}, () -> {});
        session.demand(0);

        var fit = (CaptionDisplayPlan.Fit) (text, compact) -> false;
        assertEquals("… 끝났습니다.", session.generatedSnapshot(100, 6000, fit).primary);
        assertEquals("하지만", session.generatedSnapshot(2000, 6000, fit).primary);
        assertEquals(". 하지만", translator.cached("en", "ko", rows.get(1).text));
        assertEquals(1, requestBodies().size());
    }

    @Test
    public void onlyTheTextsMissingFromTheCacheAreRequested() throws Exception {
        translator.translate("en", "de", List.of("Hello"));

        List<String> result = translator.translate("en", "de", List.of("Hello", "Again"));

        assertEquals(List.of("de Hello", "de Again"), result);
        assertEquals(2, requestBodies().size());
        String sent = new JSONObject(requestBodies().get(1)).getJSONArray("messages").getJSONObject(1)
                .getString("content");
        assertEquals("1: Again", sent);
    }

    @Test
    public void lineBreaksInACueCannotBeMistakenForNumberedLines() throws Exception {
        List<String> result = translator.translate("en", "de", List.of("first half\nsecond half", "other"));

        assertEquals(List.of("de first half second half", "de other"), result);
    }

    @Test
    public void sameLanguageIsReturnedWithoutAnyRequest() throws Exception {
        assertEquals(List.of("Hello"), translator.translate("en", "EN", List.of("Hello")));

        assertTrue(requestBodies().isEmpty());
    }

    @Test
    public void rejectedKeyIsNotRetryableAndTheToastNamesTheReason() {
        status = 401;
        errorBody = "{\"detail\":{\"code\":401,\"message\":\"authentication_error - Invalid API key\"}}";

        CaptionBlockTranslator.Failure failure = assertThrows(CaptionBlockTranslator.Failure.class,
                () -> translator.translate("en", "de", List.of("Hello")));

        assertFalse(failure.retryable);
        ShadowLooper.idleMainLooper();
        assertEquals("morphe_vot_custom_error: authentication_error - Invalid API key",
                ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void serverErrorsAreRetryable() {
        status = 503;

        CaptionBlockTranslator.Failure failure = assertThrows(CaptionBlockTranslator.Failure.class,
                () -> translator.translate("en", "de", List.of("Hello")));

        assertTrue(failure.retryable);
    }

    @Test
    public void sameFailureIsToastedOnlyOnceWhileCuesKeepRetrying() {
        status = 401;
        errorBody = "{\"detail\":\"Invalid API key\"}";

        for (int i = 0; i < 3; i++) {
            assertThrows(CaptionBlockTranslator.Failure.class,
                    () -> translator.translate("en", "de", List.of("Hello")));
        }

        ShadowLooper.idleMainLooper();
        assertEquals(1, ShadowToast.shownToastCount());
    }

    @Test
    public void failureWithAToastIsAnnouncedSoTheGenericMessageCanBeSkipped() {
        assertFalse(translator.announcedFailure());

        status = 401;
        errorBody = "{\"detail\":\"Invalid API key\"}";
        assertThrows(CaptionBlockTranslator.Failure.class,
                () -> translator.translate("en", "de", List.of("Hello")));

        assertTrue(translator.announcedFailure());
    }

    @Test
    public void failureWithoutAToastIsNotAnnounced() {
        answerOverride = "I cannot help with that";

        assertThrows(CaptionBlockTranslator.Failure.class,
                () -> translator.translate("en", "de", List.of("Hello", "World", "Again")));

        assertFalse(translator.announcedFailure());
    }

    @Test
    public void answerWithoutUsableLinesIsARetryableFailureAndCachesNothing() {
        answerOverride = "I cannot help with that";

        CaptionBlockTranslator.Failure failure = assertThrows(CaptionBlockTranslator.Failure.class,
                () -> translator.translate("en", "de", List.of("Hello", "World", "Again")));

        assertTrue(failure.retryable);
        assertNull(translator.cached("en", "de", "Hello"));
    }

    @Test
    public void missingConfigurationSendsNothingAndIsNotRetryable() {
        Settings.GOOGLE_VOT_CUSTOM_MODEL.save("");

        CaptionBlockTranslator.Failure failure = assertThrows(CaptionBlockTranslator.Failure.class,
                () -> translator.translate("en", "de", List.of("Hello")));

        assertFalse(failure.retryable);
        assertTrue(requestBodies().isEmpty());
        assertFalse(CaptionCustomTranslator.isConfigured());
        ShadowLooper.idleMainLooper();
        assertEquals("morphe_vot_custom_model_missing", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void inactiveSessionSendsNothing() {
        AtomicInteger checks = new AtomicInteger();

        assertThrows(CancellationException.class,
                () -> translator.translate("en", "de", List.of("Hello"), () -> checks.incrementAndGet() < 0));

        assertTrue(requestBodies().isEmpty());
    }

    @Test
    public void unreachableServerIsRetryable() throws IOException {
        server.stop();

        CaptionBlockTranslator.Failure failure = assertThrows(CaptionBlockTranslator.Failure.class,
                () -> translator.translate("en", "de", List.of("Hello")));

        assertTrue(failure.retryable);
    }
}
