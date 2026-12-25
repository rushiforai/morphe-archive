package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.Manifest;
import android.app.Application;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerNeuralAndDirectAsrTest {
    private static final Executor INLINE = Runnable::run;
    private Application app;
    private boolean prevBangla, prevProd;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        prevBangla = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC; prevProd = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        resetAllRuntimes(app);
    }

    @After public void tearDown() {
        resetAllRuntimes(app);
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevBangla; RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevProd;
        deleteRecursively(RamblerDirectAsrModelManager.getModelsRootDir(app));
        deleteRecursively(new File(app.getFilesDir(), "rambler-neural"));
    }

    private static short[] samples(int n, short v) { short[] s = new short[n]; Arrays.fill(s, v); return s; }
    private static int i32(byte[] d, int o) { return (d[o] & 0xFF) | ((d[o + 1] & 0xFF) << 8) | ((d[o + 2] & 0xFF) << 16) | ((d[o + 3] & 0xFF) << 24); }
    private static int i16(byte[] d, int o) { return (d[o] & 0xFF) | ((d[o + 1] & 0xFF) << 8); }
    private static boolean hasBn(String s) { if (s == null) return false; for (int i = 0; i < s.length(); i++) if (s.charAt(i) >= '\u0980' && s.charAt(i) <= '\u09FF') return true; return false; }

    @Test public void byokEndpointAllowlistEnforcesHttpsAndLoopbackOnly() {
        for (String ok : new String[]{
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent",
                "https://api.groq.com/openai/v1/chat/completions", "http://127.0.0.1:8080/v1/chat/completions",
                "http://localhost:11434/v1/chat/completions", "http://LOCALHOST/v1/chat/completions"}) assertTrue(ok, RamblerByokCleanupEngine.isAllowedEndpoint(ok));
        for (String bad : new String[]{
                "http://api.openai.com/v1/chat/completions", "http://192.168.1.10:8080/v1/chat/completions",
                "http://0.0.0.0:8080/v1/chat/completions", "http://127.0.0.2:8080/v1/chat/completions",
                "http://localhost.evil.com/v1/chat/completions", "http://127.0.0.1.evil.com/v1/chat/completions",
                "https://127.0.0.1@evil.com/v1/chat/completions", "file:///etc/passwd", "ftp://example.com/v1",
                "javascript:alert(1)", "", "   ", null, "https://bad host/v1", "https://example.com/v1\nX-Inject: 1"}) assertFalse(String.valueOf(bad), RamblerByokCleanupEngine.isAllowedEndpoint(bad));
    }

    @Test public void byokPrivacyAndIncognitoFieldsFailClosedWithoutNetworkCall() {
        FakeImeService ims = Robolectric.setupService(FakeImeService.class); ims.initBuffer("আমি বাসাই যাচ্ছি");
        AtomicInteger calls = new AtomicInteger(0);
        RamblerByokCleanupEngine.setHttpTransportForTesting((u, h, b, c, r) -> { calls.incrementAndGet(); return new RamblerByokCleanupEngine.HttpResponse(200, "{}"); });
        RamblerByokCleanupEngine.setExecutorForTesting(INLINE);
        RamblerByokCleanupEngine.Config cfg = RamblerByokCleanupEngine.Config.forGemini("test-secret-key", RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL, 2000);
        assertFalse(RamblerByokCleanupEngine.schedulePostCommitRefine(app, ims, null, "আমি বাসাই যাচ্ছি", RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg));
        EditorInfo[] blocked = {
            editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0),
            editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD, 0),
            editor(null, InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 0),
            editor(null, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)
        };
        String[] inputs = {"আমি বাসাই যাচ্ছি", "আমি বাসাই যাচ্ছি", "1234", "আমি বাসাই যাচ্ছি"};
        for (int i = 0; i < blocked.length; i++) assertFalse(RamblerByokCleanupEngine.schedulePostCommitRefine(app, ims, blocked[i], inputs[i], RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg));
        idle(); assertEquals(0, calls.get());
    }

    @Test public void geminiAndOpenAiJsonBuildersAndParsersRoundTripCleanly() throws Exception {
        JSONObject gemReq = new JSONObject(RamblerByokCleanupEngine.buildGeminiRequestBody("আমি আজকে বাসাই যাচ্ছি", RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA));
        assertTrue(gemReq.getJSONObject("systemInstruction").getJSONArray("parts").getJSONObject(0).getString("text").contains("All Bangla"));
        assertEquals("আমি আজকে বাসাই যাচ্ছি", gemReq.getJSONArray("contents").getJSONObject(0).getJSONArray("parts").getJSONObject(0).getString("text"));
        String gemResp = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"আমি আজকে বাসায\u09BC \"},{\"text\":\"যাচ্ছি।\"}]}}]}";
        assertEquals(Normalizer.normalize("আমি আজকে বাসায় যাচ্ছি।", Normalizer.Form.NFC), RamblerByokCleanupEngine.parseGeminiResponse(gemResp));
        assertNull(RamblerByokCleanupEngine.parseGeminiResponse("{}")); assertNull(RamblerByokCleanupEngine.parseGeminiResponse("not-json"));

        JSONObject oaiReq = new JSONObject(RamblerByokCleanupEngine.buildOpenAiRequestBody("llama-3.3-70b-versatile", "ajke office meeting ache", RamblerByokCleanupEngine.LAYOUT_MIXED_BN_EN));
        assertEquals("llama-3.3-70b-versatile", oaiReq.getString("model"));
        JSONArray msgs = oaiReq.getJSONArray("messages"); assertEquals(2, msgs.length());
        assertEquals("system", msgs.getJSONObject(0).getString("role")); assertTrue(msgs.getJSONObject(0).getString("content").contains("Mixed Bangla"));
        assertEquals("user", msgs.getJSONObject(1).getString("role")); assertEquals("ajke office meeting ache", msgs.getJSONObject(1).getString("content"));
        assertEquals("আজকে office meeting আছে।", RamblerByokCleanupEngine.parseOpenAiResponse("{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"  আজকে office meeting আছে।  \"}}]}"));
        assertNull(RamblerByokCleanupEngine.parseOpenAiResponse("{\"choices\":[]}")); assertNull(RamblerByokCleanupEngine.parseOpenAiResponse(""));

        AtomicReference<Map<String, String>> capHeaders = new AtomicReference<>(); AtomicReference<String> capUrl = new AtomicReference<>();
        RamblerByokCleanupEngine.HttpTransport mockTx = (url, hdrs, body, cMs, rMs) -> {
            capUrl.set(url); capHeaders.set(hdrs); assertEquals(RamblerByokCleanupEngine.CONNECT_TIMEOUT_MS, cMs);
            return new RamblerByokCleanupEngine.HttpResponse(200, "{\"choices\":[{\"message\":{\"content\":\"আমি বাসায় যাচ্ছি।\"}}]}");
        };
        RamblerByokCleanupEngine.Config gerCfg = RamblerByokCleanupEngine.Config.forOpenAiCompat("http://127.0.0.1:8080/v1/chat/completions", "", "local-byt5-ger", 1800);
        String refined = RamblerByokCleanupEngine.refineSync("আমি বাসাই যাচ্ছি ", RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, gerCfg, mockTx);
        assertEquals("http://127.0.0.1:8080/v1/chat/completions", capUrl.get());
        assertFalse(capHeaders.get().containsKey("Authorization")); assertEquals("আমি বাসায় যাচ্ছি। ", refined);
    }

    @Test public void refinementSanityGuardEnforcesRatioNfcAndNoLeakage() {
        assertTrue(RamblerByokCleanupEngine.isAcceptableRefinement("আমি আজকে বাসাই যাচ্ছি", "আমি আজকে বাসায় যাচ্ছি।"));
        assertTrue(RamblerByokCleanupEngine.isAcceptableRefinement("আমি যাই", "আমি যায\u09BC।"));
        assertTrue(RamblerByokCleanupEngine.isAcceptableRefinement("ok", "Okay."));
        String[][] bad = {
            {"আমি যাচ্ছি", ""}, {"আমি যাচ্ছি", "   "}, {"আমি যাচ্ছি", null},
            {"আমি আজকে বিকেলে অফিস থেকে ফিরে বন্ধুর সাথে দেখা করব", "আমি যাব।"},
            {"আমি আজকে অফিস যাচ্ছি", "আমি আজকে অফিস যাচ্ছি এবং তারপর আরও অনেক বিস্তারিত বিবরণ এখানে যোগ করে দিলাম যাতে এটি অনেক বড় হয়ে যায়"},
            {"আমি বাসাই যাচ্ছি", "```text\nআমি বাসায় যাচ্ছি।\n```"}, {"আমি বাসাই যাচ্ছি", "Here is the corrected text: আমি বাসায় যাচ্ছি।"},
            {"আমি বাসাই যাচ্ছি", "As an AI, I can help with that."}, {"আমি বাসাই যাচ্ছি", "Sure!\nআমি বাসায় যাচ্ছি।"}
        };
        for (String[] b : bad) assertFalse(RamblerByokCleanupEngine.isAcceptableRefinement(b[0], b[1]));
    }

    @Test public void atomicPostCommitReplacementHandlesMatchingCaretMovedCaretAndActiveSelection() {
        View host = new View(app); RecInputConn matchIc = new RecInputConn(host, "হ্যালো আমি বাসাই যাচ্ছি");
        assertTrue(RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(matchIc, "আমি বাসাই যাচ্ছি", "আমি বাসায় যাচ্ছি।"));
        assertEquals("হ্যালো আমি বাসায় যাচ্ছি।", matchIc.getText());
        assertEquals(Arrays.asList("beginBatch", "select(7,23)", "commit", "endBatch"), matchIc.ops);
        assertEquals(0, matchIc.deleteCalls);

        RecInputConn movedIc = new RecInputConn(host, "হ্যালো আমি বাসাই যাচ্ছি!");
        assertFalse(RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(movedIc, "আমি বাসাই যাচ্ছি", "আমি বাসায় যাচ্ছি।"));
        assertEquals("হ্যালো আমি বাসাই যাচ্ছি!", movedIc.getText()); assertTrue(movedIc.ops.isEmpty());

        RecInputConn selIc = new RecInputConn(host, "আমি বাসাই যাচ্ছি"); selIc.selected = "যাচ্ছি";
        assertFalse(RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(selIc, "আমি বাসাই যাচ্ছি", "আমি বাসায় যাচ্ছি।"));
        assertEquals("আমি বাসাই যাচ্ছি", selIc.getText()); assertTrue(selIc.ops.isEmpty());

        FakeImeService ims = Robolectric.setupService(FakeImeService.class); ims.initBuffer("আমি বাসাই যাচ্ছি");
        EditorInfo normalField = textEditor("com.example.chat"); ims.editorInfo = normalField;
        RamblerByokCleanupEngine.setExecutorForTesting(INLINE);
        RamblerByokCleanupEngine.setHttpTransportForTesting((u, h, b, c, r) -> {
            assertEquals("test-key", h.get("x-goog-api-key"));
            return new RamblerByokCleanupEngine.HttpResponse(200, "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"আমি বাসায় যাচ্ছি।\"}]}}]}");
        });
        RamblerByokCleanupEngine.Config cfg = RamblerByokCleanupEngine.Config.forGemini("test-key", RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL, 2500);
        AtomicReference<String> reasonRef = new AtomicReference<>();
        assertTrue(RamblerByokCleanupEngine.schedulePostCommitRefine(app, ims, normalField, "আমি বাসাই যাচ্ছি", RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg, (ok, t, r) -> reasonRef.set(r)));
        idle(); assertEquals("replaced", reasonRef.get()); assertEquals("আমি বাসায় যাচ্ছি।", ims.ic.getText());
    }

    @Test public void wavEncoderProducesValid44ByteRiffHeaderAndPcmPayload() {
        short[] s = new short[160]; for (int i = 0; i < s.length; i++) s[i] = (short) ((i * 257) - 20000);
        byte[] pcm = RamblerDirectAsrEngine.shortsToPcm16Le(s, s.length); assertEquals(320, pcm.length);
        byte[] wav = RamblerDirectAsrEngine.encodePcm16ToWav(pcm, 16000, 1); assertEquals(364, wav.length);
        assertEquals("RIFF", new String(wav, 0, 4, StandardCharsets.US_ASCII)); assertEquals(356, i32(wav, 4));
        assertEquals("WAVE", new String(wav, 8, 4, StandardCharsets.US_ASCII)); assertEquals("fmt ", new String(wav, 12, 4, StandardCharsets.US_ASCII));
        assertEquals(16, i32(wav, 16)); assertEquals(1, i16(wav, 20)); assertEquals(1, i16(wav, 22)); assertEquals(16000, i32(wav, 24));
        assertEquals(32000, i32(wav, 28)); assertEquals(2, i16(wav, 32)); assertEquals(16, i16(wav, 34));
        assertEquals("data", new String(wav, 36, 4, StandardCharsets.US_ASCII)); assertEquals(320, i32(wav, 40));
        assertArrayEquals(pcm, Arrays.copyOfRange(wav, 44, wav.length));
    }

    @Test public void rmsLevelMeterIsBoundedZeroForSilenceAndMonotonic() {
        assertEquals(0.0f, RamblerDirectAsrEngine.computeRmsLevel(null, 100), 0.0001f);
        assertEquals(0.0f, RamblerDirectAsrEngine.computeRmsLevel(new short[64], 0), 0.0001f);
        assertEquals(0.0f, RamblerDirectAsrEngine.computeRmsLevel(new short[64], 64), 0.0001f);
        float q = RamblerDirectAsrEngine.computeRmsLevel(samples(64, (short) 600), 64), m = RamblerDirectAsrEngine.computeRmsLevel(samples(64, (short) 3000), 64),
                l = RamblerDirectAsrEngine.computeRmsLevel(samples(64, (short) 14000), 64), p = RamblerDirectAsrEngine.computeRmsLevel(samples(64, Short.MAX_VALUE), 64),
                n = RamblerDirectAsrEngine.computeRmsLevel(samples(64, Short.MIN_VALUE), 64);
        assertTrue(q > 0.0f && q < 1.0f && m > q && l > m && p >= l && p <= 1.0f);
        assertEquals(1.0f, p, 0.0001f); assertEquals(1.0f, n, 0.0001f);
    }

    @Test public void geminiAudioAndWhisperMultipartBuildersAndTransportsWorkOffline() throws Exception {
        byte[] wav = RamblerDirectAsrEngine.encodePcm16ToWav(RamblerDirectAsrEngine.shortsToPcm16Le(samples(320, (short) 2500), 320), 16000, 1);
        JSONArray parts = new JSONObject(RamblerDirectAsrEngine.buildGeminiAudioRequestBody(wav, "Bangla test prompt")).getJSONArray("contents").getJSONObject(0).getJSONArray("parts");
        assertEquals("Bangla test prompt", parts.getJSONObject(0).getString("text"));
        JSONObject inlineData = parts.getJSONObject(1).getJSONObject("inlineData");
        assertEquals("audio/wav", inlineData.getString("mimeType")); assertTrue(inlineData.getString("data").length() > 50);

        AtomicReference<String> gemKey = new AtomicReference<>();
        String gemOut = RamblerDirectAsrEngine.transcribeViaGeminiAudio(wav, "gem-api-key", "gemini-2.5-flash", "", "prompt", 5000, (url, h, ct, b, c, r) -> {
            assertTrue(url.startsWith("https://generativelanguage.googleapis.com/")); gemKey.set(h.get("x-goog-api-key")); assertTrue(ct.startsWith("application/json"));
            return new RamblerDirectAsrEngine.AsrHttpResponse(200, "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"কেমন আছেন?\"}]}}]}");
        });
        assertEquals("gem-api-key", gemKey.get()); assertEquals("কেমন আছেন?", gemOut);

        String mpText = new String(RamblerDirectAsrEngine.buildWhisperMultipartBody("TestBoundary123", wav, "whisper-large-v3-turbo", "bn", "Dhaka Bangla"), StandardCharsets.ISO_8859_1);
        for (String sub : new String[]{"--TestBoundary123\r\n", "name=\"file\"; filename=\"dictation.wav\"", "Content-Type: audio/wav", "RIFF", "name=\"model\"\r\n\r\nwhisper-large-v3-turbo", "name=\"language\"\r\n\r\nbn", "name=\"prompt\"\r\n\r\nDhaka Bangla"}) assertTrue(mpText.contains(sub));
        assertTrue(mpText.endsWith("--TestBoundary123--\r\n"));
        assertEquals("আজকে ঢাকা খুব গরম।", RamblerDirectAsrEngine.parseWhisperResponse("{\"text\":\"  আজকে ঢাকা খুব গরম।  \"}"));
        assertNull(RamblerDirectAsrEngine.parseWhisperResponse("{}"));

        AtomicReference<String> wAuth = new AtomicReference<>(), wCt = new AtomicReference<>();
        String wOut = RamblerDirectAsrEngine.transcribeViaWhisperMultipart(wav, RamblerDirectAsrEngine.DEFAULT_WHISPER_ENDPOINT, "groq-secret", "whisper-large-v3-turbo", "bn", "Bangladeshi Bangla", 5000,
                (u, h, ct, b, c, r) -> { wAuth.set(h.get("Authorization")); wCt.set(ct); return new RamblerDirectAsrEngine.AsrHttpResponse(200, "{\"text\":\"আমি এখন বাসায় যাচ্ছি।\"}"); });
        assertEquals("Bearer groq-secret", wAuth.get()); assertTrue(wCt.get().startsWith("multipart/form-data; boundary=")); assertEquals("আমি এখন বাসায় যাচ্ছি।", wOut);
        try { RamblerDirectAsrEngine.transcribeViaWhisperMultipart(wav, "http://evil.example.com/v1/audio/transcriptions", "k", "m", "bn", "", 5000, null); fail("Expected IOException"); }
        catch (IOException expected) { assertTrue(expected.getMessage().contains("disallowed")); }
    }

    @Test public void modelManagerEnforcesAllowlistIsolationSha256AndNativeSupport() throws Exception {
        File modelsRoot = RamblerDirectAsrModelManager.getModelsRootDir(app); assertNotNull(modelsRoot);
        assertEquals("rambler-asr-models", modelsRoot.getName()); assertFalse(modelsRoot.getAbsolutePath().contains("rambler-neural"));
        assertFalse(RamblerDirectAsrModelManager.getCatalog().isEmpty());
        for (RamblerDirectAsrModelManager.ModelPackDescriptor item : RamblerDirectAsrModelManager.getCatalog()) assertTrue(item.downloadUrl, RamblerDirectAsrModelManager.isAllowedDownloadUrl(item.downloadUrl));
        for (String ok : new String[]{
                "https://github.com/muhib-karim/Rambler-Bangla/releases/download/v1/p.zip", "https://objects.githubusercontent.com/github-production-release-asset/p.zip",
                "https://release-assets.githubusercontent.com/assets/p.zip", "https://huggingface.co/muhib-karim/model/resolve/main/p.zip",
                "https://cdn-lfs.huggingface.co/repos/p.zip", "https://cdn-lfs-us-1.huggingface.co/repos/p.zip",
                "https://cdn-lfs-eu-1.huggingface.co/repos/p.zip", "https://cdn-lfs-ap-1.huggingface.co/repos/p.zip", "https://cas-bridge.xethub.hf.co/repos/p.bin"}) assertTrue(ok, RamblerDirectAsrModelManager.isAllowedDownloadUrl(ok));
        for (String bad : new String[]{
                "http://github.com/muhib-karim/Rambler-Bangla/releases/download/v1/p.zip", "https://github.com.evil.com/p.zip",
                "https://evil-huggingface.co/p.zip", "https://evil-hf.co/p.zip", "https://evil.huggingface.co/p.zip", "file:///data/local/tmp/p.zip"}) assertFalse(bad, RamblerDirectAsrModelManager.isAllowedDownloadUrl(bad));

        byte[] validZip = buildZip("encoder.int8.onnx", "ENC_BYTES".getBytes(StandardCharsets.UTF_8), "decoder.int8.onnx", "DEC_BYTES".getBytes(StandardCharsets.UTF_8), "tokens.txt", "0 <blk>\n1 আ\n".getBytes(StandardCharsets.UTF_8));
        RamblerDirectAsrModelManager.ModelPackDescriptor pack = new RamblerDirectAsrModelManager.ModelPackDescriptor(
                "test-whisper-bn", "Test Bangla Whisper", RamblerDirectAsrModelManager.ENGINE_SHERPA_ONNX_WHISPER_BN, validZip.length,
                "https://huggingface.co/muhib-karim/rambler-bangla-asr-models/resolve/main/test-pack.zip", RamblerDirectAsrModelManager.sha256Hex(validZip),
                Arrays.asList("encoder.int8.onnx", "decoder.int8.onnx", "tokens.txt"), "Unit test pack");
        RamblerDirectAsrModelManager.setStreamOpenerForTesting((u, c) -> new RamblerDirectAsrModelManager.OpenedStream(new ByteArrayInputStream(validZip), validZip.length, u, null));
        File installedDir = RamblerDirectAsrModelManager.downloadAndVerifySync(app, pack, new AtomicBoolean(false)); assertNotNull(installedDir);
        assertEquals(modelsRoot.getCanonicalPath(), installedDir.getParentFile().getCanonicalPath());
        assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, pack));
        assertNotNull(RamblerDirectAsrModelManager.getProgressSnapshot()); assertTrue(RamblerDirectAsrModelManager.getProgressSnapshot().completed);

        File legacyDir = new File(app.getFilesDir(), "rambler-neural"); assertTrue(legacyDir.mkdirs()); writeUtf8(new File(legacyDir, "old.gguf"), "1234");
        RamblerTextPipeline.cleanupLegacyNeuralCacheDir(legacyDir); assertFalse(legacyDir.exists());
        assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, pack));
        assertTrue(RamblerDirectAsrModelManager.deletePack(app, pack.id)); assertFalse(RamblerDirectAsrModelManager.isPackInstalled(app, pack));

        byte[] tampered = Arrays.copyOf(validZip, validZip.length); tampered[tampered.length - 1] ^= 0x55;
        RamblerDirectAsrModelManager.setStreamOpenerForTesting((u, c) -> new RamblerDirectAsrModelManager.OpenedStream(new ByteArrayInputStream(tampered), tampered.length, u, null));
        try { RamblerDirectAsrModelManager.downloadAndVerifySync(app, pack, new AtomicBoolean(false)); fail("Expected IOException"); }
        catch (IOException expected) { assertTrue(expected.getMessage().contains("SHA-256")); }
        assertFalse(RamblerDirectAsrModelManager.isPackInstalled(app, pack));
        File[] leftovers = modelsRoot.listFiles(); if (leftovers != null) for (File f : leftovers) assertFalse(f.getName().endsWith(".part"));

        File fakeNative = new File(app.getCacheDir(), "fake-native-libs-" + System.nanoTime()); assertTrue(fakeNative.mkdirs());
        try {
            Context fakeCtx = new ContextWrapper(app) {
                @Override public ApplicationInfo getApplicationInfo() { ApplicationInfo info = new ApplicationInfo(super.getApplicationInfo()); info.nativeLibraryDir = fakeNative.getAbsolutePath(); return info; }
            };
            assertFalse(RamblerDirectAsrModelManager.hasNativeRuntimeSupport(fakeCtx));
            try (FileOutputStream fos = new FileOutputStream(new File(fakeNative, RamblerDirectAsrModelManager.NATIVE_LIBRARY_FILE))) { fos.write(new byte[]{0x7F, 'E', 'L', 'F'}); }
            assertTrue(RamblerDirectAsrModelManager.hasNativeRuntimeSupport(fakeCtx));
        } finally { deleteRecursively(fakeNative); }
    }

    @Test public void directAsrControllerEnforcesPrivacyPermissionAndCommitsPipelineOutput() throws Exception {
        RamblerFlagRuntime.seedApplicationContext(app); RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true; RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        FakeImeService ims = Robolectric.setupService(FakeImeService.class); ims.initBuffer(""); EditorInfo normalField = textEditor("com.example.chat"); ims.editorInfo = normalField;
        AtomicInteger recStarts = new AtomicInteger(0);
        RamblerDirectAsrController.Config ctrlCfg = new RamblerDirectAsrController.Config(RamblerDirectAsrEngine.AsrConfig.forWhisperApi(RamblerDirectAsrEngine.DEFAULT_WHISPER_ENDPOINT, "test-groq-key", RamblerDirectAsrEngine.DEFAULT_WHISPER_MODEL, "bn", 5000), 10, true, null);
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.RECORD_AUDIO);
        assertFalse(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg)); assertFalse(RamblerDirectAsrController.isListening()); assertEquals(0, recStarts.get());

        Shadows.shadowOf(app).grantPermissions(Manifest.permission.RECORD_AUDIO);
        ims.editorInfo = editor("com.example.chat", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        assertFalse(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg)); assertFalse(RamblerDirectAsrController.isListening());
        ims.editorInfo = editor("com.example.chat", InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        assertFalse(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg)); assertFalse(RamblerDirectAsrController.isListening());

        ims.editorInfo = normalField; CountDownLatch firstChunk = new CountDownLatch(1);
        RamblerDirectAsrController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() {
            private int reads;
            @Override public boolean start(int hz) { recStarts.incrementAndGet(); return true; }
            @Override public int read(short[] b, int off, int max) {
                int n = Math.min(max, 400); Arrays.fill(b, off, off + n, (short) 4500);
                if (++reads == 1) { firstChunk.countDown(); return n; }
                try { Thread.sleep(10L); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); return -1; }
                return reads <= 400 ? n : -1;
            }
            @Override public void stopAndRelease() {}
        });
        RamblerDirectAsrEngine.setHttpTransportForTesting((u, h, ct, b, c, r) -> { assertTrue(b.length > RamblerDirectAsrEngine.WAV_HEADER_BYTES); return new RamblerDirectAsrEngine.AsrHttpResponse(200, "{\"text\":\"ami ajke bashay jabo\"}"); });
        AtomicReference<Float> maxLvl = new AtomicReference<>(0.0f); AtomicReference<String> committedRef = new AtomicReference<>();
        RamblerDirectAsrController.Listener listener = new RamblerDirectAsrController.Listener() {
            @Override public void onListeningStarted() {} @Override public void onAudioLevel(float l) { if (l > maxLvl.get()) maxLvl.set(l); }
            @Override public void onTranscribing() {} @Override public void onTranscriptCommitted(String raw, String out) { committedRef.set(out); }
            @Override public void onError(String m) { fail("Unexpected direct ASR error: " + m); } @Override public void onStopped() {}
        };
        assertTrue(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg, listener)); assertTrue(firstChunk.await(2000L, TimeUnit.MILLISECONDS));
        assertTrue(RamblerDirectAsrController.isListening()); assertTrue(RamblerDirectAsrController.stopAndTranscribe());
        assertTrue(RamblerDirectAsrController.awaitWorkerFinishedForTesting(3000L)); idle();
        assertFalse(RamblerDirectAsrController.isListening()); assertFalse(RamblerDirectAsrController.isTranscribing()); assertEquals(1, recStarts.get());
        assertTrue(maxLvl.get() > 0.2f); assertNotNull(committedRef.get()); assertEquals(committedRef.get(), ims.ic.getText()); assertTrue(hasBn(committedRef.get()));

        ims.initBuffer(""); CountDownLatch cancelChunk = new CountDownLatch(1);
        RamblerDirectAsrController.setRecorderFactoryForTesting(() -> new RamblerDirectAsrEngine.AudioRecorder() {
            @Override public boolean start(int hz) { return true; }
            @Override public int read(short[] b, int off, int max) { cancelChunk.countDown(); try { Thread.sleep(20L); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); } return 160; }
            @Override public void stopAndRelease() {}
        });
        assertTrue(RamblerDirectAsrController.toggleOrStart(app, ims, ctrlCfg)); assertTrue(cancelChunk.await(2000L, TimeUnit.MILLISECONDS));
        RamblerDirectAsrController.cancel(); assertTrue(RamblerDirectAsrController.awaitWorkerFinishedForTesting(3000L)); idle();
        assertFalse(RamblerDirectAsrController.isListening()); assertEquals("", ims.ic.getText());
    }

    @Test public void byokPostCommitFailsClosedWhenLiveEditorInfoBecomesNull() {
        FakeImeService ims = Robolectric.setupService(FakeImeService.class); ims.initBuffer("আমি বাসাই যাচ্ছি");
        EditorInfo normalField = textEditor("com.example.chat"); ims.editorInfo = normalField;
        RamblerByokCleanupEngine.setExecutorForTesting(INLINE);
        RamblerByokCleanupEngine.setHttpTransportForTesting((u, h, b, c, r) -> { ims.editorInfo = null; return new RamblerByokCleanupEngine.HttpResponse(200, "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"আমি বাসায় যাচ্ছি।\"}]}}]}"); });
        RamblerByokCleanupEngine.Config cfg = RamblerByokCleanupEngine.Config.forGemini("sk-test\r\nX-Injected: bad", RamblerByokCleanupEngine.DEFAULT_GEMINI_MODEL, 2500);
        assertEquals("sk-testX-Injected: bad", cfg.apiKey);
        AtomicReference<String> reasonRef = new AtomicReference<>();
        assertTrue(RamblerByokCleanupEngine.schedulePostCommitRefine(app, ims, normalField, "আমি বাসাই যাচ্ছি", RamblerByokCleanupEngine.LAYOUT_ALL_BANGLA, cfg, (ok, txt, r) -> { assertFalse(ok); reasonRef.set(r); }));
        idle(); assertEquals("field_changed_or_sensitive", reasonRef.get()); assertEquals("আমি বাসাই যাচ্ছি", ims.ic.getText());
    }

    @Test public void defaultDirectAsrPackIdMatchesCatalogAndRedirectRejectsMaliciousUrls() throws Exception {
        RamblerDirectAsrModelManager.ModelPackDescriptor defPack = RamblerDirectAsrModelManager.findPackById(RamblerEnhancementsSettings.DEFAULT_DIRECT_ASR_PACK_ID);
        assertNotNull(defPack); assertEquals("sherpa-whisper-small-bn-bd-int8", defPack.id);
        assertTrue(RamblerDirectAsrModelManager.isAllowedRedirectUrl(new URL("https://objects.githubusercontent.com/release/model.zip")));
        assertFalse(RamblerDirectAsrModelManager.isAllowedRedirectUrl(new URL("http://objects.githubusercontent.com/release/model.zip")));
        assertFalse(RamblerDirectAsrModelManager.isAllowedRedirectUrl(new URL("https://evil.example.com/model.zip")));
        assertFalse(RamblerDirectAsrModelManager.isAllowedRedirectUrl(new URL("https://user@github.com/model.zip")));
        assertEquals("key-123Injected: 1", RamblerDirectAsrEngine.AsrConfig.forGeminiAudio("key-123\r\nInjected: 1", "", 4000).apiKey);
        assertEquals("https://proxy.example.com/v1beta/models/gemini-2.5-flash:generateContent", RamblerDirectAsrEngine.resolveGeminiAudioUrl("https://proxy.example.com/v1beta/", "gemini-2.5-flash"));
        assertEquals("http://127.0.0.1:8080/v1beta/models/gemini-2.5-flash:generateContent", RamblerDirectAsrEngine.resolveGeminiAudioUrl("http://127.0.0.1:8080", "gemini-2.5-flash"));
        assertEquals("http://localhost:8080/v1beta", RamblerDirectAsrEngine.AsrConfig.forGeminiAudio("http://localhost:8080/v1beta", "", "gemini-2.5-flash", 3000).endpointUrl);
    }
}
