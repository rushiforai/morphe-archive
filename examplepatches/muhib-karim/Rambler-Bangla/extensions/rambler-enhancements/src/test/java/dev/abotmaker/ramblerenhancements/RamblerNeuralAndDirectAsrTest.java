package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.Manifest;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowLooper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerNeuralAndDirectAsrTest {

    private boolean prevFeatureBangla;
    private boolean prevFeatureProductivity;

    @Before
    public void setUp() {
        prevFeatureBangla = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        prevFeatureProductivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        RamblerByokCleanupEngine.resetForTesting();
        RamblerDirectAsrModelManager.resetForTesting();
        RamblerDirectAsrEngine.resetForTesting();
        RamblerDirectAsrController.resetForTesting();
        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        GboardRamblerScriptFix.jvmLayoutKind = 0;
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
    }

    @After
    public void tearDown() {
        RamblerByokCleanupEngine.resetForTesting();
        RamblerDirectAsrModelManager.resetForTesting();
        RamblerDirectAsrEngine.resetForTesting();
        RamblerDirectAsrController.resetForTesting();
        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        GboardRamblerScriptFix.jvmLayoutKind = 0;
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevFeatureBangla;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevFeatureProductivity;

        Application app = RuntimeEnvironment.getApplication();
        File modelsDir = RamblerDirectAsrModelManager.getModelsRootDir(app);
        if (modelsDir != null && modelsDir.exists()) {
            deleteRecursively(modelsDir);
        }
        File legacyNeural = new File(app.getFilesDir(), "rambler-neural");
        if (legacyNeural.exists()) {
            deleteRecursively(legacyNeural);
        }
    }

    @Test
    public void byokEndpointAllowlistEnforcesHttpsAndLoopbackOnly() {
        // Allowed: HTTPS remote + loopback HTTP for local on-device Neural GER server
        assertTrue(RamblerByokCleanupEngine.isAllowedEndpoint(
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent"));
        assertTrue(RamblerByokCleanupEngine.isAllowedEndpoint(
                "https://api.groq.com/openai/v1/chat/completions"));
        assertTrue(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://127.0.0.1:8080/v1/chat/completions"));
        assertTrue(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://localhost:11434/v1/chat/completions"));
        assertTrue(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://LOCALHOST/v1/chat/completions"));

        // Rejected: remote cleartext HTTP, non-loopback LAN IPs, host spoofing, file://, malformed
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://api.openai.com/v1/chat/completions"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://192.168.1.10:8080/v1/chat/completions"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://0.0.0.0:8080/v1/chat/completions"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://127.0.0.2:8080/v1/chat/completions"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://localhost.evil.com/v1/chat/completions"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(
                "http://127.0.0.1.evil.com/v1/chat/completions"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(
                "https://127.0.0.1@evil.com/v1/chat/completions"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint("file:///etc/passwd"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint("ftp://example.com/v1"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint("javascript:alert(1)"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(""));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint("   "));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint(null));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint("https://bad host/v1"));
        assertFalse(RamblerByokCleanupEngine.isAllowedEndpoint("https://example.com/v1\nX-Inject: 1"));
    }

    @Test
    public void byokPrivacyAndIncognitoFieldsFailClosedWithoutNetworkCall() {
        Application app = RuntimeEnvironment.getApplication();
        FakeImeService ims = Robolectric.setupService(FakeImeService.class);
        ims.initBuffer("আমি বাসাই যাচ্ছি");

        final AtomicInteger networkCalls = new AtomicInteger(0);
        RamblerByokCleanupEngine.setHttpTransportForTesting(
                new RamblerByokCleanupEngine.HttpTransport() {
                    @Override
                    public RamblerByokCleanupEngine.HttpResponse postJson(
                            String url,
                            Map<String, String> headers,
                            String jsonBody,
                            int connectTimeoutMs,
                            int readTimeoutMs) {
                        networkCalls.incrementAndGet();
                        return new RamblerByokCleanupEngine.HttpResponse(200, "{}");
                    }
                });
        RamblerByokCleanupEngine.setExecutorForTesting(INLINE_EXECUTOR);

        RamblerByokCleanupEngine.Config cfg = RamblerByokCleanupEngine.Config.forGemini(
                "test-secret-key", RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL, 2000);

        // Null EditorInfo -> fail closed
        assertFalse(RamblerByokCleanupEngine.schedulePostCommitRefine(
                app, ims, null, "আমি বাসাই যাচ্ছি",
                RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg));

        // Text password
        EditorInfo pwText = makeEditorInfo(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        assertFalse(RamblerByokCleanupEngine.schedulePostCommitRefine(
                app, ims, pwText, "আমি বাসাই যাচ্ছি",
                RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg));

        // Web password
        EditorInfo pwWeb = makeEditorInfo(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD, 0);
        assertFalse(RamblerByokCleanupEngine.schedulePostCommitRefine(
                app, ims, pwWeb, "আমি বাসাই যাচ্ছি",
                RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg));

        // Numeric PIN password
        EditorInfo pwPin = makeEditorInfo(
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 0);
        assertFalse(RamblerByokCleanupEngine.schedulePostCommitRefine(
                app, ims, pwPin, "1234",
                RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg));

        // Incognito / no personalized learning
        EditorInfo incognito = makeEditorInfo(
                InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        assertFalse(RamblerByokCleanupEngine.schedulePostCommitRefine(
                app, ims, incognito, "আমি বাসাই যাচ্ছি",
                RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg));

        ShadowLooper.idleMainLooper();
        assertEquals("Sensitive/incognito fields must never trigger HTTP requests",
                0, networkCalls.get());
    }

    @Test
    public void geminiAndOpenAiJsonBuildersAndParsersRoundTripCleanly() throws Exception {
        // Gemini request JSON
        String geminiReq = RamblerByokCleanupEngine.buildGeminiRequestBody(
                "আমি আজকে বাসাই যাচ্ছি", RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA);
        JSONObject geminiRoot = new JSONObject(geminiReq);
        String sysPrompt = geminiRoot
                .getJSONObject("systemInstruction")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text");
        assertTrue(sysPrompt.contains("All Bangla"));
        assertEquals("আমি আজকে বাসাই যাচ্ছি",
                geminiRoot.getJSONArray("contents")
                        .getJSONObject(0)
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text"));

        // Gemini response JSON (including NFD -> NFC normalization across multiple parts)
        String nfdBangla = "আমি আজকে বাসায\u09BC ";
        String geminiRespJson = "{\"candidates\":[{\"content\":{\"parts\":["
                + "{\"text\":\"" + nfdBangla + "\"},"
                + "{\"text\":\"যাচ্ছি।\"}"
                + "]}}]}";
        String parsedGemini = RamblerByokCleanupEngine.parseGeminiResponse(geminiRespJson);
        assertEquals(Normalizer.normalize("আমি আজকে বাসায় যাচ্ছি।", Normalizer.Form.NFC),
                parsedGemini);
        assertNull(RamblerByokCleanupEngine.parseGeminiResponse("{}"));
        assertNull(RamblerByokCleanupEngine.parseGeminiResponse("not-json"));

        // OpenAI-compatible request JSON
        String openAiReq = RamblerByokCleanupEngine.buildOpenAiRequestBody(
                "llama-3.3-70b-versatile",
                "ajke office meeting ache",
                RamblerByokCleanupEngine.LAYOUT_MIXED_BN_EN);
        JSONObject openAiRoot = new JSONObject(openAiReq);
        assertEquals("llama-3.3-70b-versatile", openAiRoot.getString("model"));
        JSONArray messages = openAiRoot.getJSONArray("messages");
        assertEquals(2, messages.length());
        assertEquals("system", messages.getJSONObject(0).getString("role"));
        assertTrue(messages.getJSONObject(0).getString("content").contains("Mixed Bangla"));
        assertEquals("user", messages.getJSONObject(1).getString("role"));
        assertEquals("ajke office meeting ache", messages.getJSONObject(1).getString("content"));

        // OpenAI-compatible response JSON
        String openAiResp = "{\"choices\":[{\"message\":{\"role\":\"assistant\","
                + "\"content\":\"  আজকে office meeting আছে।  \"}}]}";
        assertEquals("আজকে office meeting আছে।",
                RamblerByokCleanupEngine.parseOpenAiResponse(openAiResp));
        assertNull(RamblerByokCleanupEngine.parseOpenAiResponse("{\"choices\":[]}"));
        assertNull(RamblerByokCleanupEngine.parseOpenAiResponse(""));

        // Local loopback GER server works without an API key and sends no Authorization header
        final AtomicReference<Map<String, String>> capturedHeaders =
                new AtomicReference<Map<String, String>>();
        final AtomicReference<String> capturedUrl = new AtomicReference<String>();
        RamblerByokCleanupEngine.HttpTransport mockTx = new RamblerByokCleanupEngine.HttpTransport() {
            @Override
            public RamblerByokCleanupEngine.HttpResponse postJson(
                    String url,
                    Map<String, String> headers,
                    String jsonBody,
                    int connectTimeoutMs,
                    int readTimeoutMs) {
                capturedUrl.set(url);
                capturedHeaders.set(headers);
                assertEquals(RamblerByokCleanupEngine.CONNECT_TIMEOUT_MS, connectTimeoutMs);
                return new RamblerByokCleanupEngine.HttpResponse(
                        200,
                        "{\"choices\":[{\"message\":{\"content\":\"আমি বাসায় যাচ্ছি।\"}}]}");
            }
        };
        RamblerByokCleanupEngine.Config localGerCfg =
                RamblerByokCleanupEngine.Config.forOpenAiCompat(
                        "http://127.0.0.1:8080/v1/chat/completions", "", "local-byt5-ger", 1800);
        String refined = RamblerByokCleanupEngine.refineSync(
                "আমি বাসাই যাচ্ছি ", RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA,
                localGerCfg, mockTx);
        assertEquals("http://127.0.0.1:8080/v1/chat/completions", capturedUrl.get());
        assertFalse(capturedHeaders.get().containsKey("Authorization"));
        assertEquals("আমি বাসায় যাচ্ছি। ", refined);
    }

    @Test
    public void refinementSanityGuardEnforcesRatioNfcAndNoLeakage() {
        // Valid refinements (normal & small-string floor & NFD input)
        assertTrue(RamblerByokCleanupEngine.isAcceptableRefinement(
                "আমি আজকে বাসাই যাচ্ছি", "আমি আজকে বাসায় যাচ্ছি।"));
        assertTrue(RamblerByokCleanupEngine.isAcceptableRefinement(
                "আমি যাই", "আমি যায\u09BC।"));
        assertTrue(RamblerByokCleanupEngine.isAcceptableRefinement("ok", "Okay."));

        // Empty / null
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement("আমি যাচ্ছি", ""));
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement("আমি যাচ্ছি", "   "));
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement("আমি যাচ্ছি", null));

        // Ratio violations: < 0.45x truncation and > 1.85x expansion
        String longSentence = "আমি আজকে বিকেলে অফিস থেকে ফিরে বন্ধুর সাথে দেখা করব";
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement(
                longSentence, "আমি যাব।"));
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement(
                "আমি আজকে অফিস যাচ্ছি",
                "আমি আজকে অফিস যাচ্ছি এবং তারপর আরও অনেক বিস্তারিত বিবরণ এখানে যোগ করে দিলাম যাতে এটি অনেক বড় হয়ে যায়"));

        // Markdown code fences & prompt leakage rejected
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement(
                "আমি বাসাই যাচ্ছি", "```text\nআমি বাসায় যাচ্ছি।\n```"));
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement(
                "আমি বাসাই যাচ্ছি", "Here is the corrected text: আমি বাসায় যাচ্ছি।"));
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement(
                "আমি বাসাই যাচ্ছি", "As an AI, I can help with that."));
        assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement(
                "আমি বাসাই যাচ্ছি", "Sure!\nআমি বাসায় যাচ্ছি।"));
    }

    @Test
    public void atomicPostCommitReplacementHandlesMatchingCaretMovedCaretAndActiveSelection() {
        Application app = RuntimeEnvironment.getApplication();
        View hostView = new View(app);

        // Case 1: Matching caret & empty selection -> atomic batch replace succeeds
        BufferInputConnection matchingIc = new BufferInputConnection(
                hostView, "হ্যালো আমি বাসাই যাচ্ছি");
        boolean replaced = RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(
                matchingIc, "আমি বাসাই যাচ্ছি", "আমি বাসায় যাচ্ছি।");
        assertTrue(replaced);
        assertEquals("হ্যালো আমি বাসায় যাচ্ছি।", matchingIc.getText());
        assertEquals(Arrays.asList("beginBatch", "delete(16,0)", "commit", "endBatch"),
                matchingIc.ops);

        // Case 2: Caret moved / user edited text after commit -> declines cleanly
        BufferInputConnection movedIc = new BufferInputConnection(
                hostView, "হ্যালো আমি বাসাই যাচ্ছি!");
        boolean declinedMoved = RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(
                movedIc, "আমি বাসাই যাচ্ছি", "আমি বাসায় যাচ্ছি।");
        assertFalse(declinedMoved);
        assertEquals("হ্যালো আমি বাসাই যাচ্ছি!", movedIc.getText());
        assertTrue("Moved caret must perform zero mutations", movedIc.ops.isEmpty());

        // Case 3: Active text selection -> declines cleanly
        BufferInputConnection selectedIc = new BufferInputConnection(
                hostView, "আমি বাসাই যাচ্ছি");
        selectedIc.selectedText = "যাচ্ছি";
        boolean declinedSelected = RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(
                selectedIc, "আমি বাসাই যাচ্ছি", "আমি বাসায় যাচ্ছি।");
        assertFalse(declinedSelected);
        assertEquals("আমি বাসাই যাচ্ছি", selectedIc.getText());
        assertTrue("Active selection must perform zero mutations", selectedIc.ops.isEmpty());

        // Case 4: Full schedulePostCommitRefine async -> main looper atomic commit
        FakeImeService ims = Robolectric.setupService(FakeImeService.class);
        ims.initBuffer("আমি বাসাই যাচ্ছি");
        EditorInfo normalField = makeEditorInfo(InputType.TYPE_CLASS_TEXT, 0);
        ims.currentEditorInfo = normalField;

        RamblerByokCleanupEngine.setExecutorForTesting(INLINE_EXECUTOR);
        RamblerByokCleanupEngine.setHttpTransportForTesting(
                new RamblerByokCleanupEngine.HttpTransport() {
                    @Override
                    public RamblerByokCleanupEngine.HttpResponse postJson(
                            String url,
                            Map<String, String> headers,
                            String jsonBody,
                            int connectTimeoutMs,
                            int readTimeoutMs) {
                        assertEquals("test-key", headers.get("x-goog-api-key"));
                        return new RamblerByokCleanupEngine.HttpResponse(
                                200,
                                "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"আমি বাসায় যাচ্ছি।\"}]}}]}");
                    }
                });
        RamblerByokCleanupEngine.Config cfg = RamblerByokCleanupEngine.Config.forGemini(
                "test-key", RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL, 2500);
        final AtomicReference<String> callbackReason = new AtomicReference<String>();
        boolean scheduled = RamblerByokCleanupEngine.schedulePostCommitRefine(
                app, ims, normalField, "আমি বাসাই যাচ্ছি",
                RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg,
                new RamblerByokCleanupEngine.RefineCallback() {
                    @Override
                    public void onComplete(boolean didReplace, String refinedText, String reason) {
                        callbackReason.set(reason);
                    }
                });
        assertTrue(scheduled);
        ShadowLooper.idleMainLooper();
        assertEquals("replaced", callbackReason.get());
        assertEquals("আমি বাসায় যাচ্ছি।", ims.bufferConnection.getText());
    }

    @Test
    public void wavEncoderProducesValid44ByteRiffHeaderAndPcmPayload() {
        short[] samples = new short[160];
        for (int i = 0; i < samples.length; i++) {
            samples[i] = (short) ((i * 257) - 20000);
        }
        byte[] pcm = RamblerDirectAsrEngine.shortsToPcm16Le(samples, samples.length);
        assertEquals(320, pcm.length);

        byte[] wav = RamblerDirectAsrEngine.encodePcm16ToWav(pcm, 16000, 1);
        assertEquals(44 + 320, wav.length);
        assertEquals("RIFF", new String(wav, 0, 4, StandardCharsets.US_ASCII));
        assertEquals(36 + 320, readInt32Le(wav, 4));
        assertEquals("WAVE", new String(wav, 8, 4, StandardCharsets.US_ASCII));
        assertEquals("fmt ", new String(wav, 12, 4, StandardCharsets.US_ASCII));
        assertEquals(16, readInt32Le(wav, 16));    // PCM subchunk size
        assertEquals(1, readInt16Le(wav, 20));     // AudioFormat PCM = 1
        assertEquals(1, readInt16Le(wav, 22));     // Mono
        assertEquals(16000, readInt32Le(wav, 24)); // Sample rate
        assertEquals(32000, readInt32Le(wav, 28)); // Byte rate = 16000 * 1 * 2
        assertEquals(2, readInt16Le(wav, 32));     // Block align = 1 * 2
        assertEquals(16, readInt16Le(wav, 34));    // Bits per sample
        assertEquals("data", new String(wav, 36, 4, StandardCharsets.US_ASCII));
        assertEquals(320, readInt32Le(wav, 40));   // Data size
        byte[] actualPayload = Arrays.copyOfRange(wav, 44, wav.length);
        assertArrayEquals(pcm, actualPayload);
    }

    @Test
    public void rmsLevelMeterIsBoundedZeroForSilenceAndMonotonic() {
        assertEquals(0.0f, RamblerDirectAsrEngine.computeRmsLevel(null, 100), 0.0001f);
        assertEquals(0.0f, RamblerDirectAsrEngine.computeRmsLevel(new short[64], 0), 0.0001f);
        assertEquals(0.0f, RamblerDirectAsrEngine.computeRmsLevel(new short[64], 64), 0.0001f);

        short[] quiet = constantSamples(64, (short) 600);
        short[] medium = constantSamples(64, (short) 3000);
        short[] loud = constantSamples(64, (short) 14000);
        short[] maxPos = constantSamples(64, Short.MAX_VALUE);
        short[] maxNeg = constantSamples(64, Short.MIN_VALUE);

        float qLevel = RamblerDirectAsrEngine.computeRmsLevel(quiet, quiet.length);
        float mLevel = RamblerDirectAsrEngine.computeRmsLevel(medium, medium.length);
        float lLevel = RamblerDirectAsrEngine.computeRmsLevel(loud, loud.length);
        float pLevel = RamblerDirectAsrEngine.computeRmsLevel(maxPos, maxPos.length);
        float nLevel = RamblerDirectAsrEngine.computeRmsLevel(maxNeg, maxNeg.length);

        assertTrue("Quiet speech must be > 0", qLevel > 0.0f && qLevel < 1.0f);
        assertTrue("Medium must exceed quiet", mLevel > qLevel);
        assertTrue("Loud must exceed medium", lLevel > mLevel);
        assertTrue("Full scale must clamp <= 1.0f", pLevel >= lLevel && pLevel <= 1.0f);
        assertEquals(1.0f, pLevel, 0.0001f);
        assertEquals(1.0f, nLevel, 0.0001f);
    }

    @Test
    public void geminiAudioAndWhisperMultipartBuildersAndTransportsWorkOffline() throws Exception {
        byte[] pcm = RamblerDirectAsrEngine.shortsToPcm16Le(constantSamples(320, (short) 2500), 320);
        byte[] wav = RamblerDirectAsrEngine.encodePcm16ToWav(pcm, 16000, 1);

        // Gemini inline audio/wav payload + transport
        String geminiAudioBody = RamblerDirectAsrEngine.buildGeminiAudioRequestBody(
                wav, "Bangla test prompt");
        JSONObject geminiObj = new JSONObject(geminiAudioBody);
        JSONArray parts = geminiObj.getJSONArray("contents")
                .getJSONObject(0)
                .getJSONArray("parts");
        assertEquals("Bangla test prompt", parts.getJSONObject(0).getString("text"));
        JSONObject inlineData = parts.getJSONObject(1).getJSONObject("inlineData");
        assertEquals("audio/wav", inlineData.getString("mimeType"));
        assertTrue(inlineData.getString("data").length() > 50);

        final AtomicReference<String> geminiHeaderKey = new AtomicReference<String>();
        String geminiTranscript = RamblerDirectAsrEngine.transcribeViaGeminiAudio(
                wav, "gem-api-key", "gemini-2.5-flash", "", "prompt", 5000,
                new RamblerDirectAsrEngine.AsrHttpTransport() {
                    @Override
                    public RamblerDirectAsrEngine.AsrHttpResponse postBytes(
                            String url,
                            Map<String, String> headers,
                            String contentType,
                            byte[] body,
                            int connectTimeoutMs,
                            int readTimeoutMs) {
                        assertTrue(url.startsWith("https://generativelanguage.googleapis.com/"));
                        geminiHeaderKey.set(headers.get("x-goog-api-key"));
                        assertTrue(contentType.startsWith("application/json"));
                        return new RamblerDirectAsrEngine.AsrHttpResponse(
                                200,
                                "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"কেমন আছেন?\"}]}}]}");
                    }
                });
        assertEquals("gem-api-key", geminiHeaderKey.get());
        assertEquals("কেমন আছেন?", geminiTranscript);

        // Whisper multipart/form-data payload + transport
        byte[] mp = RamblerDirectAsrEngine.buildWhisperMultipartBody(
                "TestBoundary123", wav, "whisper-large-v3-turbo", "bn", "Dhaka Bangla");
        String mpText = new String(mp, StandardCharsets.ISO_8859_1);
        assertTrue(mpText.contains("--TestBoundary123\r\n"));
        assertTrue(mpText.contains("name=\"file\"; filename=\"dictation.wav\""));
        assertTrue(mpText.contains("Content-Type: audio/wav"));
        assertTrue(mpText.contains("RIFF"));
        assertTrue(mpText.contains("name=\"model\"\r\n\r\nwhisper-large-v3-turbo"));
        assertTrue(mpText.contains("name=\"language\"\r\n\r\nbn"));
        assertTrue(mpText.contains("name=\"prompt\"\r\n\r\nDhaka Bangla"));
        assertTrue(mpText.endsWith("--TestBoundary123--\r\n"));

        assertEquals("আজকে ঢাকা খুব গরম।",
                RamblerDirectAsrEngine.parseWhisperResponse(
                        "{\"text\":\"  আজকে ঢাকা খুব গরম।  \"}"));
        assertNull(RamblerDirectAsrEngine.parseWhisperResponse("{}"));

        final AtomicReference<String> whisperAuth = new AtomicReference<String>();
        final AtomicReference<String> whisperContentType = new AtomicReference<String>();
        String whisperTranscript = RamblerDirectAsrEngine.transcribeViaWhisperMultipart(
                wav,
                RamblerDirectAsrEngine.DEFAULT_WHISPER_ENDPOINT,
                "groq-secret",
                "whisper-large-v3-turbo",
                "bn",
                "Bangladeshi Bangla",
                5000,
                new RamblerDirectAsrEngine.AsrHttpTransport() {
                    @Override
                    public RamblerDirectAsrEngine.AsrHttpResponse postBytes(
                            String url,
                            Map<String, String> headers,
                            String contentType,
                            byte[] body,
                            int connectTimeoutMs,
                            int readTimeoutMs) {
                        whisperAuth.set(headers.get("Authorization"));
                        whisperContentType.set(contentType);
                        return new RamblerDirectAsrEngine.AsrHttpResponse(
                                200, "{\"text\":\"আমি এখন বাসায় যাচ্ছি।\"}");
                    }
                });
        assertEquals("Bearer groq-secret", whisperAuth.get());
        assertTrue(whisperContentType.get().startsWith("multipart/form-data; boundary="));
        assertEquals("আমি এখন বাসায় যাচ্ছি।", whisperTranscript);

        // Cleartext remote HTTP URL rejected
        try {
            RamblerDirectAsrEngine.transcribeViaWhisperMultipart(
                    wav, "http://evil.example.com/v1/audio/transcriptions",
                    "k", "m", "bn", "", 5000, null);
            fail("Expected IOException for cleartext remote Whisper URL");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("disallowed"));
        }
    }

    @Test
    public void modelManagerEnforcesAllowlistIsolationSha256AndNativeSupport() throws Exception {
        Application app = RuntimeEnvironment.getApplication();

        // Storage dir isolation: strictly rambler-asr-models, NEVER rambler-neural
        File modelsRoot = RamblerDirectAsrModelManager.getModelsRootDir(app);
        assertNotNull(modelsRoot);
        assertEquals("rambler-asr-models", modelsRoot.getName());
        assertFalse(modelsRoot.getAbsolutePath().contains("rambler-neural"));

        // Catalog packs must all satisfy the HTTPS allowlist
        assertFalse(RamblerDirectAsrModelManager.getCatalog().isEmpty());
        for (RamblerDirectAsrModelManager.ModelPackDescriptor item :
                RamblerDirectAsrModelManager.getCatalog()) {
            assertTrue("Catalog URL must be allowlisted: " + item.downloadUrl,
                    RamblerDirectAsrModelManager.isAllowedDownloadUrl(item.downloadUrl));
        }

        // Strict HTTPS allowlist checks
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://github.com/muhib-karim/Rambler-Bangla/releases/download/v1/p.zip"));
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/p.zip"));
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://release-assets.githubusercontent.com/assets/p.zip"));
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://huggingface.co/muhib-karim/model/resolve/main/p.zip"));
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://cdn-lfs.huggingface.co/repos/p.zip"));
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://cdn-lfs-us-1.huggingface.co/repos/p.zip"));
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://cdn-lfs-eu-1.huggingface.co/repos/p.zip"));
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://cdn-lfs-ap-1.huggingface.co/repos/p.zip"));
        assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://cas-bridge.xethub.hf.co/repos/p.bin"));

        assertFalse(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "http://github.com/muhib-karim/Rambler-Bangla/releases/download/v1/p.zip"));
        assertFalse(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://github.com.evil.com/p.zip"));
        assertFalse(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://evil-huggingface.co/p.zip"));
        assertFalse(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://evil-hf.co/p.zip"));
        assertFalse(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "https://evil.huggingface.co/p.zip"));
        assertFalse(RamblerDirectAsrModelManager.isAllowedDownloadUrl(
                "file:///data/local/tmp/p.zip"));

        // Build a valid in-memory ZIP pack and verify streaming SHA-256 PASS
        final byte[] validZip = buildTestZip(
                "encoder.int8.onnx", "ENC_BYTES".getBytes(StandardCharsets.UTF_8),
                "decoder.int8.onnx", "DEC_BYTES".getBytes(StandardCharsets.UTF_8),
                "tokens.txt", "0 <blk>\n1 আ\n".getBytes(StandardCharsets.UTF_8));
        final String validSha = RamblerDirectAsrModelManager.sha256Hex(validZip);
        final String testUrl =
                "https://huggingface.co/muhib-karim/rambler-bangla-asr-models/resolve/main/test-pack.zip";
        RamblerDirectAsrModelManager.ModelPackDescriptor validPack =
                new RamblerDirectAsrModelManager.ModelPackDescriptor(
                        "test-whisper-bn",
                        "Test Bangla Whisper",
                        RamblerDirectAsrModelManager.ENGINE_SHERPA_ONNX_WHISPER_BN,
                        validZip.length,
                        testUrl,
                        validSha,
                        Arrays.asList("encoder.int8.onnx", "decoder.int8.onnx", "tokens.txt"),
                        "Unit test pack");

        RamblerDirectAsrModelManager.setStreamOpenerForTesting(
                new RamblerDirectAsrModelManager.DownloadStreamOpener() {
                    @Override
                    public RamblerDirectAsrModelManager.OpenedStream open(
                            String url, AtomicBoolean cancelFlag) {
                        return new RamblerDirectAsrModelManager.OpenedStream(
                                new ByteArrayInputStream(validZip),
                                validZip.length,
                                url,
                                null);
                    }
                });

        File installedDir = RamblerDirectAsrModelManager.downloadAndVerifySync(
                app, validPack, new AtomicBoolean(false));
        assertNotNull(installedDir);
        assertEquals(modelsRoot.getCanonicalPath(), installedDir.getParentFile().getCanonicalPath());
        assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, validPack));
        assertNotNull(RamblerDirectAsrModelManager.getProgressSnapshot());
        assertTrue(RamblerDirectAsrModelManager.getProgressSnapshot().completed);

        // Legacy rambler-neural cleanup must NOT touch rambler-asr-models!
        File legacyDir = new File(app.getFilesDir(), "rambler-neural");
        assertTrue(legacyDir.mkdirs());
        File legacyFile = new File(legacyDir, "old.gguf");
        try (FileOutputStream fos = new FileOutputStream(legacyFile)) {
            fos.write(new byte[] {1, 2, 3, 4});
        }
        RamblerTextPipeline.cleanupLegacyNeuralCacheDir(legacyDir);
        assertFalse("Legacy rambler-neural dir must be deleted", legacyDir.exists());
        assertTrue("rambler-asr-models pack must remain intact after legacy cleanup",
                RamblerDirectAsrModelManager.isPackInstalled(app, validPack));

        // Delete pack cleanly
        assertTrue(RamblerDirectAsrModelManager.deletePack(app, validPack.id));
        assertFalse(RamblerDirectAsrModelManager.isPackInstalled(app, validPack));

        // Tampered payload -> streaming SHA-256 MUST reject and leave zero installed files
        final byte[] tamperedZip = Arrays.copyOf(validZip, validZip.length);
        tamperedZip[tamperedZip.length - 1] ^= 0x55;
        RamblerDirectAsrModelManager.setStreamOpenerForTesting(
                new RamblerDirectAsrModelManager.DownloadStreamOpener() {
                    @Override
                    public RamblerDirectAsrModelManager.OpenedStream open(
                            String url, AtomicBoolean cancelFlag) {
                        return new RamblerDirectAsrModelManager.OpenedStream(
                                new ByteArrayInputStream(tamperedZip),
                                tamperedZip.length,
                                url,
                                null);
                    }
                });
        try {
            RamblerDirectAsrModelManager.downloadAndVerifySync(
                    app, validPack, new AtomicBoolean(false));
            fail("Expected IOException on tampered SHA-256 payload");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("SHA-256"));
        }
        assertFalse("Tampered pack must NEVER be installed",
                RamblerDirectAsrModelManager.isPackInstalled(app, validPack));
        File[] leftovers = modelsRoot.listFiles();
        if (leftovers != null) {
            for (File f : leftovers) {
                assertFalse("No .part temp files should remain", f.getName().endsWith(".part"));
            }
        }

        // Native runtime support check (absent vs present in nativeLibraryDir)
        final File fakeNativeDir = new File(app.getCacheDir(), "fake-native-libs-" + System.nanoTime());
        assertTrue(fakeNativeDir.mkdirs());
        try {
            Context fakeNativeCtx = new ContextWrapper(app) {
                @Override
                public ApplicationInfo getApplicationInfo() {
                    ApplicationInfo info = new ApplicationInfo(super.getApplicationInfo());
                    info.nativeLibraryDir = fakeNativeDir.getAbsolutePath();
                    return info;
                }
            };
            assertFalse(RamblerDirectAsrModelManager.hasNativeRuntimeSupport(fakeNativeCtx));
            File fakeSo = new File(
                    fakeNativeDir, RamblerDirectAsrModelManager.NATIVE_LIBRARY_FILE);
            try (FileOutputStream fos = new FileOutputStream(fakeSo)) {
                fos.write(new byte[] {0x7F, 'E', 'L', 'F'});
            }
            assertTrue(RamblerDirectAsrModelManager.hasNativeRuntimeSupport(fakeNativeCtx));
        } finally {
            deleteRecursively(fakeNativeDir);
        }
    }

    @Test
    public void directAsrControllerEnforcesPrivacyPermissionAndCommitsPipelineOutput()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");

        FakeImeService ims = Robolectric.setupService(FakeImeService.class);
        ims.initBuffer("");
        EditorInfo normalField = makeEditorInfo(InputType.TYPE_CLASS_TEXT, 0);
        ims.currentEditorInfo = normalField;

        final AtomicInteger recorderStarts = new AtomicInteger(0);
        RamblerDirectAsrEngine.AsrConfig asrCfg = RamblerDirectAsrEngine.AsrConfig.forWhisperApi(
                RamblerDirectAsrEngine.DEFAULT_WHISPER_ENDPOINT,
                "test-groq-key",
                RamblerDirectAsrEngine.DEFAULT_WHISPER_MODEL,
                "bn",
                5000);
        RamblerDirectAsrController.Config ctrlCfg =
                new RamblerDirectAsrController.Config(asrCfg, 10, true, null);

        // 1. Without RECORD_AUDIO permission -> refuses cleanly
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.RECORD_AUDIO);
        assertFalse(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg));
        assertFalse(RamblerDirectAsrController.isListening());
        assertEquals(0, recorderStarts.get());

        // 2. Grant RECORD_AUDIO, test sensitive/incognito field -> fails closed
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.RECORD_AUDIO);
        ims.currentEditorInfo = makeEditorInfo(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        assertFalse(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg));
        assertFalse(RamblerDirectAsrController.isListening());

        ims.currentEditorInfo = makeEditorInfo(
                InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        assertFalse(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg));
        assertFalse(RamblerDirectAsrController.isListening());

        // 3. Normal field -> listens, meters audio, stops & transcribes, runs RamblerTextPipeline, commits
        ims.currentEditorInfo = normalField;
        final CountDownLatch firstChunkRead = new CountDownLatch(1);
        RamblerDirectAsrController.setRecorderFactoryForTesting(
                new RamblerDirectAsrEngine.AudioRecorderFactory() {
                    @Override
                    public RamblerDirectAsrEngine.AudioRecorder create() {
                        return new RamblerDirectAsrEngine.AudioRecorder() {
                            private int reads;

                            @Override
                            public boolean start(int sampleRateHz) {
                                recorderStarts.incrementAndGet();
                                return true;
                            }

                            @Override
                            public int read(short[] buffer, int offset, int maxSamples) {
                                int n = Math.min(maxSamples, 400);
                                for (int i = 0; i < n; i++) {
                                    buffer[offset + i] = (short) 4500;
                                }
                                reads++;
                                if (reads == 1) {
                                    firstChunkRead.countDown();
                                    return n;
                                }
                                try {
                                    Thread.sleep(10L);
                                } catch (InterruptedException ignored) {
                                    Thread.currentThread().interrupt();
                                    return -1;
                                }
                                return reads <= 400 ? n : -1;
                            }

                            @Override
                            public void stopAndRelease() {
                            }
                        };
                    }
                });

        RamblerDirectAsrEngine.setHttpTransportForTesting(
                new RamblerDirectAsrEngine.AsrHttpTransport() {
                    @Override
                    public RamblerDirectAsrEngine.AsrHttpResponse postBytes(
                            String url,
                            Map<String, String> headers,
                            String contentType,
                            byte[] body,
                            int connectTimeoutMs,
                            int readTimeoutMs) {
                        assertTrue(body.length > RamblerDirectAsrEngine.WAV_HEADER_BYTES);
                        return new RamblerDirectAsrEngine.AsrHttpResponse(
                                200, "{\"text\":\"ami ajke bashay jabo\"}");
                    }
                });

        final AtomicReference<Float> maxObservedLevel = new AtomicReference<Float>(0.0f);
        final AtomicReference<String> committedRef = new AtomicReference<String>();
        RamblerDirectAsrController.Listener listener = new RamblerDirectAsrController.Listener() {
            @Override
            public void onListeningStarted() {
            }

            @Override
            public void onAudioLevel(float level) {
                if (level > maxObservedLevel.get()) {
                    maxObservedLevel.set(level);
                }
            }

            @Override
            public void onTranscribing() {
            }

            @Override
            public void onTranscriptCommitted(String rawTranscript, String committedText) {
                committedRef.set(committedText);
            }

            @Override
            public void onError(String message) {
                fail("Unexpected direct ASR error: " + message);
            }

            @Override
            public void onStopped() {
            }
        };

        assertTrue(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg, listener));
        assertTrue(firstChunkRead.await(2000L, TimeUnit.MILLISECONDS));
        assertTrue(RamblerDirectAsrController.isListening());
        assertTrue(RamblerDirectAsrController.stopAndTranscribe());
        assertTrue(RamblerDirectAsrController.awaitWorkerFinishedForTesting(3000L));
        ShadowLooper.idleMainLooper();

        assertFalse(RamblerDirectAsrController.isListening());
        assertFalse(RamblerDirectAsrController.isTranscribing());
        assertEquals(1, recorderStarts.get());
        assertTrue("Expected positive speech level during recording", maxObservedLevel.get() > 0.2f);
        assertNotNull("Expected transcript to be committed", committedRef.get());
        assertEquals(committedRef.get(), ims.bufferConnection.getText());
        assertTrue("RamblerTextPipeline should convert Romanized Bangla to Bengali Unicode: "
                        + committedRef.get(),
                containsBengali(committedRef.get()));

        // 4. Cancel aborts recording cleanly with zero commit
        ims.initBuffer("");
        final CountDownLatch cancelChunkRead = new CountDownLatch(1);
        RamblerDirectAsrController.setRecorderFactoryForTesting(
                new RamblerDirectAsrEngine.AudioRecorderFactory() {
                    @Override
                    public RamblerDirectAsrEngine.AudioRecorder create() {
                        return new RamblerDirectAsrEngine.AudioRecorder() {
                            @Override
                            public boolean start(int sampleRateHz) {
                                return true;
                            }

                            @Override
                            public int read(short[] buffer, int offset, int maxSamples) {
                                cancelChunkRead.countDown();
                                try {
                                    Thread.sleep(20L);
                                } catch (InterruptedException ignored) {
                                    Thread.currentThread().interrupt();
                                }
                                return 160;
                            }

                            @Override
                            public void stopAndRelease() {
                            }
                        };
                    }
                });
        assertTrue(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg));
        assertTrue(cancelChunkRead.await(2000L, TimeUnit.MILLISECONDS));
        RamblerDirectAsrController.cancel();
        assertTrue(RamblerDirectAsrController.awaitWorkerFinishedForTesting(3000L));
        ShadowLooper.idleMainLooper();
        assertFalse(RamblerDirectAsrController.isListening());
        assertEquals("", ims.bufferConnection.getText());
    }

    // ---- Test Helpers ----

    private static final Executor INLINE_EXECUTOR = new Executor() {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    };

    private static EditorInfo makeEditorInfo(int inputType, int imeOptions) {
        EditorInfo info = new EditorInfo();
        info.packageName = "com.example.chat";
        info.fieldId = 42;
        info.inputType = inputType;
        info.imeOptions = imeOptions;
        return info;
    }

    private static short[] constantSamples(int count, short value) {
        short[] samples = new short[count];
        Arrays.fill(samples, value);
        return samples;
    }

    private static int readInt32Le(byte[] data, int offset) {
        return (data[offset] & 0xFF)
                | ((data[offset + 1] & 0xFF) << 8)
                | ((data[offset + 2] & 0xFF) << 16)
                | ((data[offset + 3] & 0xFF) << 24);
    }

    private static int readInt16Le(byte[] data, int offset) {
        return (data[offset] & 0xFF) | ((data[offset + 1] & 0xFF) << 8);
    }

    private static byte[] buildTestZip(Object... nameAndBytesPairs) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (int i = 0; i + 1 < nameAndBytesPairs.length; i += 2) {
                String entryName = (String) nameAndBytesPairs[i];
                byte[] content = (byte[]) nameAndBytesPairs[i + 1];
                zos.putNextEntry(new ZipEntry(entryName));
                zos.write(content);
                zos.closeEntry();
            }
        }
        return baos.toByteArray();
    }

    private static boolean containsBengali(String s) {
        if (s == null) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF') {
                return true;
            }
        }
        return false;
    }

    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    @Test
    public void byokPostCommitFailsClosedWhenLiveEditorInfoBecomesNull() {
        Application app = RuntimeEnvironment.getApplication();
        FakeImeService ims = Robolectric.setupService(FakeImeService.class);
        ims.initBuffer("আমি বাসাই যাচ্ছি");
        EditorInfo normalField = makeEditorInfo(InputType.TYPE_CLASS_TEXT, 0);
        ims.currentEditorInfo = normalField;

        RamblerByokCleanupEngine.setExecutorForTesting(INLINE_EXECUTOR);
        RamblerByokCleanupEngine.setHttpTransportForTesting(
                new RamblerByokCleanupEngine.HttpTransport() {
                    @Override
                    public RamblerByokCleanupEngine.HttpResponse postJson(
                            String url,
                            Map<String, String> headers,
                            String jsonBody,
                            int connectTimeoutMs,
                            int readTimeoutMs) {
                        // Simulate editor closing before main-thread replacement runs
                        ims.currentEditorInfo = null;
                        return new RamblerByokCleanupEngine.HttpResponse(
                                200,
                                "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"আমি বাসায় যাচ্ছি।\"}]}}]}");
                    }
                });
        RamblerByokCleanupEngine.Config cfg = RamblerByokCleanupEngine.Config.forGemini(
                "sk-test\r\nX-Injected: bad", RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL, 2500);
        assertEquals("sk-testX-Injected: bad", cfg.apiKey);

        final AtomicReference<String> callbackReason = new AtomicReference<String>();
        boolean scheduled = RamblerByokCleanupEngine.schedulePostCommitRefine(
                app, ims, normalField, "আমি বাসাই যাচ্ছি",
                RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg,
                new RamblerByokCleanupEngine.RefineCallback() {
                    @Override
                    public void onComplete(boolean didReplace, String refinedText, String reason) {
                        assertFalse(didReplace);
                        callbackReason.set(reason);
                    }
                });
        assertTrue(scheduled);
        ShadowLooper.idleMainLooper();
        assertEquals("field_changed_or_sensitive", callbackReason.get());
        assertEquals("আমি বাসাই যাচ্ছি", ims.bufferConnection.getText());
    }

    @Test
    public void defaultDirectAsrPackIdMatchesCatalogAndRedirectRejectsMaliciousUrls() throws Exception {
        RamblerDirectAsrModelManager.ModelPackDescriptor defaultPack =
                RamblerDirectAsrModelManager.findPackById(
                        RamblerEnhancementsSettings.DEFAULT_DIRECT_ASR_PACK_ID);
        assertNotNull("DEFAULT_DIRECT_ASR_PACK_ID must match a catalog pack", defaultPack);
        assertEquals("sherpa-whisper-small-bn-bd-int8", defaultPack.id);

        assertTrue(RamblerDirectAsrModelManager.isAllowedRedirectUrl(
                new java.net.URL("https://objects.githubusercontent.com/release/model.zip")));
        assertFalse(RamblerDirectAsrModelManager.isAllowedRedirectUrl(
                new java.net.URL("http://objects.githubusercontent.com/release/model.zip")));
        assertFalse(RamblerDirectAsrModelManager.isAllowedRedirectUrl(
                new java.net.URL("https://evil.example.com/model.zip")));
        assertFalse(RamblerDirectAsrModelManager.isAllowedRedirectUrl(
                new java.net.URL("https://user@github.com/model.zip")));

        RamblerDirectAsrEngine.AsrConfig asrCfg = RamblerDirectAsrEngine.AsrConfig.forGeminiAudio(
                "key-123\r\nInjected: 1", "", 4000);
        assertEquals("key-123Injected: 1", asrCfg.apiKey);

        assertEquals("https://proxy.example.com/v1beta/models/gemini-2.5-flash:generateContent",
                RamblerDirectAsrEngine.resolveGeminiAudioUrl("https://proxy.example.com/v1beta/", "gemini-2.5-flash"));
        assertEquals("http://127.0.0.1:8080/v1beta/models/gemini-2.5-flash:generateContent",
                RamblerDirectAsrEngine.resolveGeminiAudioUrl("http://127.0.0.1:8080", "gemini-2.5-flash"));
        RamblerDirectAsrEngine.AsrConfig customGemCfg = RamblerDirectAsrEngine.AsrConfig.forGeminiAudio(
                "http://localhost:8080/v1beta", "", "gemini-2.5-flash", 3000);
        assertEquals("http://localhost:8080/v1beta", customGemCfg.endpointUrl);
    }

    public static final class FakeImeService extends InputMethodService {
        EditorInfo currentEditorInfo;
        BufferInputConnection bufferConnection;

        void initBuffer(String initialText) {
            bufferConnection = new BufferInputConnection(new View(this), initialText);
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return bufferConnection;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return currentEditorInfo;
        }
    }

    private static final class BufferInputConnection extends BaseInputConnection {
        private final StringBuilder text;
        final List<String> ops = new ArrayList<String>();
        CharSequence selectedText;

        BufferInputConnection(View targetView, String initialText) {
            super(targetView, false);
            this.text = new StringBuilder(initialText == null ? "" : initialText);
        }

        String getText() {
            return text.toString();
        }

        @Override
        public CharSequence getSelectedText(int flags) {
            return selectedText;
        }

        @Override
        public CharSequence getTextBeforeCursor(int n, int flags) {
            if (n <= 0) {
                return "";
            }
            int len = text.length();
            int start = Math.max(0, len - n);
            return text.substring(start, len);
        }

        @Override
        public boolean beginBatchEdit() {
            ops.add("beginBatch");
            return true;
        }

        @Override
        public boolean endBatchEdit() {
            ops.add("endBatch");
            return true;
        }

        @Override
        public boolean deleteSurroundingText(int beforeLength, int afterLength) {
            ops.add("delete(" + beforeLength + "," + afterLength + ")");
            int len = text.length();
            int deleteCount = Math.min(len, Math.max(0, beforeLength));
            text.delete(len - deleteCount, len);
            return true;
        }

        @Override
        public boolean commitText(CharSequence newText, int newCursorPosition) {
            ops.add("commit");
            if (newText != null) {
                text.append(newText);
            }
            return true;
        }
    }
}
