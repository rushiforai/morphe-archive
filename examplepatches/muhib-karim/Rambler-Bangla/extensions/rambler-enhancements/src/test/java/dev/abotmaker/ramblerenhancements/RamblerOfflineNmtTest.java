package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.*;
import android.content.pm.ApplicationInfo;
import android.view.inputmethod.EditorInfo;

import org.json.*;
import org.junit.*;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineNmtTest {
    @Rule public final TemporaryFolder tmp = new TemporaryFolder();
    private Context ctx;

    @Before public void setUp() { ctx = RuntimeEnvironment.getApplication(); clean(); }
    @After public void tearDown() { clean(); RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(ctx); }

    private void clean() {
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : RamblerOfflineModelCatalog.getOfflineTranslatePacks())
            RamblerDirectAsrModelManager.deletePack(ctx, p.id);
        RamblerOfflineInferenceService.setTranslateDelegate(null);
        RamblerVoiceTranslateEngine.setOfflineBackend(null);
        RamblerVoiceTranslateEngine.setHttpTransportForTesting(null);
        RamblerVoiceTranslateEngine.setGoogleTranslateTransportForTesting(null);
    }

    @Test
    public void unigramTokenizerEncodesViterbiPrefixesNfkcAndDecodesCleanly() throws Exception {
        JSONObject tokJson = new JSONObject().put("eos_token_id", 0).put("unk_token_id", 1).put("pad_token_id", 99)
                .put("decoder_start_token_id", 99).put("nfkc_normalize", true)
                .put("special_tokens", new JSONObject().put(">>spa<<", 50).put("</s>", 0).put("<unk>", 1).put("<pad>", 99))
                .put("src_pieces", new JSONArray()
                        .put(new JSONArray().put("\u2581hello").put(-1.2).put(10))
                        .put(new JSONArray().put("\u2581he").put(-2.5).put(11))
                        .put(new JSONArray().put("llo").put(-2.5).put(12))
                        .put(new JSONArray().put("\u2581world").put(-1.4).put(13))
                        .put(new JSONArray().put("\u2581").put(-4.0).put(14)));
        JSONArray tgt = new JSONArray(); for (int i = 0; i < 100; i++) tgt.put("");
        tgt.put(0, "</s>").put(1, "<unk>").put(10, "\u2581Hola").put(13, "\u2581mundo")
                .put(15, "\u2581\u09AF\u09BC").put(16, "\u2581caf\u0065\u0301").put(50, ">>spa<<").put(99, "<pad>");
        tokJson.put("tgt_vocab", tgt);

        RamblerUnigramTokenizer tok = RamblerUnigramTokenizer.fromJson(tokJson);
        assertArrayEquals(new int[]{50, 10, 13, 0}, tok.encode("  \uff48\uff45\uff4c\uff4c\uff4f   world ", ">>spa<<"));
        assertArrayEquals(new int[]{50, 10, 13, 0}, tok.encode(">>spa<< hello world", null));
        assertArrayEquals(new int[]{10, 14, 1, 0}, tok.encode("hello \uD83D\uDE00", null));
        assertArrayEquals(new int[]{10, 14, 1, 0}, tok.encode("hello \uD83D\uDE00\uD83D\uDE01", null));
        assertArrayEquals(new int[]{50, 0}, tok.encode("   ", ">>spa<<"));
        assertEquals("Hola mundo \u09DF caf\u00e9", tok.decode(new int[]{99, 50, 10, 1, 13, 15, 16, 0}, 8));
    }

    @Test
    public void onnxNmtSelectNextTokenAlwaysMasksPadAndBlocksRepeatingTrigrams() {
        float[] logits = new float[16]; Arrays.fill(logits, -60f); logits[15] = 0f; logits[4] = -12.5f;
        assertEquals(4, RamblerOnnxNmtEngine.selectNextToken(logits, new int[]{15}, 1, 0, 15));

        float[] rep = new float[16]; Arrays.fill(rep, -10f); rep[15] = 0f; rep[7] = 5f; rep[9] = 3.5f;
        assertEquals(9, RamblerOnnxNmtEngine.selectNextToken(rep, new int[]{15, 3, 5, 7, 3, 5}, 6, 0, 15));

        float[] eos = new float[16]; Arrays.fill(eos, -10f); eos[15] = 0f; eos[0] = 6f;
        assertEquals(0, RamblerOnnxNmtEngine.selectNextToken(eos, new int[]{15, 3, 5, 0, 3, 5}, 6, 0, 15));

        assertTrue(RamblerOnnxNmtEngine.splitSegments("First short sentence. Second sentence is also concise. Third sentence pushes past limit cleanly.", 55).size() >= 2);
        assertTrue(RamblerOnnxNmtEngine.splitSegments("wordone wordtwo wordthree wordfour wordfive wordsix wordseven wordeight wordnine wordten", 30).size() >= 3);

        int[] longIds = new int[260]; longIds[0] = 50; for (int i = 1; i < 259; i++) longIds[i] = 10 + (i % 5); longIds[259] = 0;
        List<int[]> chunks = RamblerOnnxNmtEngine.chunkTokenIds(longIds, 128, 0, true);
        assertEquals(3, chunks.size());
        assertEquals(128, chunks.get(0).length); assertEquals(50, chunks.get(0)[0]); assertEquals(0, chunks.get(0)[127]);
        assertEquals(128, chunks.get(1).length); assertEquals(50, chunks.get(1)[0]); assertEquals(0, chunks.get(1)[127]);
        assertEquals(50, chunks.get(2)[0]); assertEquals(0, chunks.get(2)[chunks.get(2).length - 1]);
    }

    @Test
    public void catalogNmtPacksAndPivotRoutingWorkDeterministically() {
        assertEquals(11, RamblerOfflineModelCatalog.getOfflineVoicePacks().size());
        assertEquals(3, RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks().size());
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> nmt = RamblerOfflineModelCatalog.getOfflineTranslatePacks();
        assertEquals(4, nmt.size()); assertEquals(17, RamblerOfflineModelCatalog.getAllOfflinePacks().size());

        for (String latin : new String[]{"Bonjour comment allez-vous?", "Hola amigo, estoy bien", "Hello world"})
            assertNull(RamblerVoiceTranslateEngine.detectScriptHeuristic(latin));
        for (String[] sc : new String[][]{{"\u0986\u09AE\u09BF \u09AD\u09BE\u09B2\u09CB", "bn"}, {"\u0645\u0631\u062D\u0628\u0627 \u0628\u0643\u0645", "ar"},
                {"\u0928\u092E\u0938\u094D\u0924\u0947", "hi"}, {"\u3053\u3093\u306B\u3061\u306F", "ja"}, {"\uC548\uB155\uD558\uC138\uC694", "ko"}, {"\u4F60\u597D\u4E16\u754C", "zh"}})
            assertEquals(sc[1], RamblerVoiceTranslateEngine.detectScriptHeuristic(sc[0]));

        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : nmt) {
            assertEquals(RamblerOfflineModelCatalog.ENGINE_TYPE_ONNX_NMT, p.engineType);
            assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(p.downloadUrl) && RamblerDirectAsrModelManager.isValidSha256(p.sha256) && p.sizeBytes > 100_000_000L);
            assertNotNull(RamblerDirectAsrModelManager.findPackById(p.id)); assertEquals(4, p.requiredFiles.size());
        }

        Set<String> bnAndMulti = new HashSet<>(Arrays.asList(RamblerOfflineModelCatalog.PACK_NMT_BN_EN, RamblerOfflineModelCatalog.PACK_NMT_EN_MUL, RamblerOfflineModelCatalog.PACK_NMT_MUL_EN));
        List<RamblerOfflineModelCatalog.TranslationHop> bnEn = RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(bnAndMulti, "bn", "en", "\u0986\u09AE\u09BF");
        assertEquals(1, bnEn.size()); assertEquals(RamblerOfflineModelCatalog.PACK_NMT_BN_EN, bnEn.get(0).packId);

        List<RamblerOfflineModelCatalog.TranslationHop> bnEs = RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(bnAndMulti, "bn", "es", "\u0986\u09AE\u09BF");
        assertEquals(2, bnEs.size()); assertEquals(RamblerOfflineModelCatalog.PACK_NMT_BN_EN, bnEs.get(0).packId);
        assertEquals(RamblerOfflineModelCatalog.PACK_NMT_EN_MUL, bnEs.get(1).packId); assertEquals("es", bnEs.get(1).targetLang);

        List<RamblerOfflineModelCatalog.TranslationHop> autoBnEs = RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(bnAndMulti, "auto", "es", "\u0986\u09AE\u09BF \u09AD\u09BE\u09B2\u09CB");
        assertEquals(2, autoBnEs.size()); assertEquals(RamblerOfflineModelCatalog.PACK_NMT_BN_EN, autoBnEs.get(0).packId);

        Set<String> onlyMulti = new HashSet<>(Arrays.asList(RamblerOfflineModelCatalog.PACK_NMT_MUL_EN, RamblerOfflineModelCatalog.PACK_NMT_EN_MUL));
        List<RamblerOfflineModelCatalog.TranslationHop> fb = RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(onlyMulti, "bn", "en", null);
        assertEquals(1, fb.size()); assertEquals(RamblerOfflineModelCatalog.PACK_NMT_MUL_EN, fb.get(0).packId);
        assertTrue(RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(onlyMulti, "en", "ko", "hello").isEmpty());

        List<RamblerOfflineModelCatalog.TranslationHop> enBn = RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(Collections.singleton(RamblerOfflineModelCatalog.PACK_NMT_EN_BN), "auto", "bn", null);
        assertEquals(1, enBn.size()); assertEquals(RamblerOfflineModelCatalog.PACK_NMT_EN_BN, enBn.get(0).packId);
        List<RamblerOfflineModelCatalog.TranslationHop> frEn = RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(bnAndMulti, "auto", "en", "Bonjour tout le monde");
        assertEquals(1, frEn.size()); assertEquals(RamblerOfflineModelCatalog.PACK_NMT_MUL_EN, frEn.get(0).packId);
    }

    @Test
    public void backendClientTranslatesTwoHopPivotOfflineWithZeroNetworkCalls() throws Exception {
        File natDir = tmp.newFolder("native-arm64");
        try (FileOutputStream fos = new FileOutputStream(new File(natDir, RamblerDirectAsrModelManager.NATIVE_LIBRARY_FILE))) { fos.write(new byte[]{0x7F, 'E', 'L', 'F'}); }
        Context fakeCtx = new ContextWrapper(ctx) {
            @Override public ApplicationInfo getApplicationInfo() {
                ApplicationInfo ai = new ApplicationInfo(super.getApplicationInfo()); ai.nativeLibraryDir = natDir.getAbsolutePath(); return ai;
            }
        };
        RamblerVoiceTranslateSettings.Snapshot cfg = new RamblerVoiceTranslateSettings.Snapshot(
                true, "bn", "es", false, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, true, true, true, false, Arrays.asList("es", "en"));
        EditorInfo editor = RamblerTestFixtures.textEditor(null);
        RamblerVoiceTranslateEngine.TranslationResult miss = RamblerVoiceTranslateEngine.translateSync(fakeCtx, editor, "\u0986\u09AE\u09BF", cfg, true);
        assertFalse(miss.ok); assertEquals(RamblerVoiceTranslateEngine.REASON_OFFLINE_PACK_MISSING, miss.reason);

        installStubPack(ctx, RamblerOfflineModelCatalog.PACK_NMT_BN_EN);
        installStubPack(ctx, RamblerOfflineModelCatalog.PACK_NMT_EN_MUL);
        AtomicInteger http = new AtomicInteger();
        RamblerVoiceTranslateEngine.setHttpTransportForTesting((u, h, j, c, r) -> { http.incrementAndGet(); return new RamblerByokCleanupEngine.HttpResponse(200, "{}"); });
        RamblerOfflineInferenceService.setTranslateDelegate((c, pid, t, s, d) ->
                RamblerOfflineModelCatalog.PACK_NMT_BN_EN.equals(pid) ? "I will go to Dhaka tomorrow."
                        : (RamblerOfflineModelCatalog.PACK_NMT_EN_MUL.equals(pid) && "es".equals(d)) ? "Manana ire a Dhaka." : "");
        RamblerVoiceTranslateEngine.TranslationResult res = RamblerVoiceTranslateEngine.translateSync(
                fakeCtx, editor, "\u0986\u09AE\u09BF \u0986\u0997\u09BE\u09AE\u09C0\u0995\u09BE\u09B2 \u09A2\u09BE\u0995\u09BE \u09AF\u09BE\u09AC\u0964", cfg, true);
        assertEquals(0, http.get()); assertTrue(res.ok);
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, res.engineUsed);
        assertEquals("Manana ire a Dhaka.", res.translatedText);
    }

    @Test
    public void googleTranslateDefaultsOnlineBlocksOfflineAndFallsBackToInstalledNmt() throws Exception {
        RamblerVoiceTranslateSettings.writeEngine(ctx, RamblerVoiceTranslateSettings.ENGINE_AUTO);
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_GOOGLE_TRANSLATE, RamblerVoiceTranslateSettings.effectiveEngine(ctx, false));
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_GOOGLE_TRANSLATE, RamblerVoiceTranslateSettings.effectiveEngine(ctx, true));
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_GOOGLE_TRANSLATE, RamblerVoiceTranslateSettings.normalizeEngine("gboard_translate"));
        assertEquals("zh-CN", RamblerVoiceTranslateEngine.mapGoogleLangCode("zh"));
        assertEquals("tl", RamblerVoiceTranslateEngine.mapGoogleLangCode("fil"));
        assertEquals("Hello world!", RamblerVoiceTranslateEngine.parseGoogleTranslateResponse(
                "[[[\"Hello \",\"হ্যালো \"],[\"world!\",\"পৃথিবী!\"]],null,\"bn\"]"));
        assertNull(RamblerVoiceTranslateEngine.parseGoogleTranslateResponse("not-json"));

        // Same-language prevention (never BN -> BN or EN -> EN).
        RamblerVoiceTranslateSettings.writeSourceLang(ctx, "bn");
        RamblerVoiceTranslateSettings.writeTargetLang(ctx, "bn");
        assertEquals("auto", RamblerVoiceTranslateSettings.snapshot(ctx).sourceLang);
        assertEquals("bn", RamblerVoiceTranslateSettings.snapshot(ctx).targetLang);
        RamblerVoiceTranslateSettings.writeSourceLang(ctx, "bn");
        assertEquals("bn", RamblerVoiceTranslateSettings.snapshot(ctx).sourceLang);
        assertEquals("en", RamblerVoiceTranslateSettings.snapshot(ctx).targetLang);

        List<String> urls = new ArrayList<>();
        RamblerVoiceTranslateEngine.setGoogleTranslateTransportForTesting((url, hdrs, cMs, rMs) -> {
            urls.add(url);
            return new RamblerByokCleanupEngine.HttpResponse(200, "[[[\"Translated chunk\",\"src\"]],null,\"bn\"]");
        });
        RamblerVoiceTranslateSettings.Snapshot autoCfg = new RamblerVoiceTranslateSettings.Snapshot(
                true, "bn", "en", false, RamblerVoiceTranslateSettings.ENGINE_AUTO, true, true, true, false, Arrays.asList("en", "bn"));
        EditorInfo editor = RamblerTestFixtures.textEditor(null);

        RamblerVoiceTranslateEngine.TranslationResult ok = RamblerVoiceTranslateEngine.translateSync(ctx, editor, "আমি ভালো আছি।", autoCfg, false);
        assertTrue(ok.ok);
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_GOOGLE_TRANSLATE, ok.engineUsed);
        assertEquals("Translated chunk", ok.translatedText);
        assertEquals(1, urls.size());
        assertTrue(urls.get(0).startsWith("https://translate.googleapis.com/translate_a/single?client=gtx&sl=bn&tl=en&dt=t&ie=UTF-8&oe=UTF-8&q="));

        // Long input splits cleanly into multiple chunks.
        urls.clear();
        StringBuilder longBn = new StringBuilder();
        for (int i = 0; i < 60; i++) longBn.append("আমি বাংলায় কথা বলছি। ");
        RamblerVoiceTranslateEngine.TranslationResult chunked = RamblerVoiceTranslateEngine.translateSync(ctx, editor, longBn.toString(), autoCfg, false);
        assertTrue(chunked.ok);
        assertTrue("Expected multi-chunk request, got " + urls.size(), urls.size() >= 2);

        // Bengali script guard: if sl=auto&tl=bn returns Latin/Banglish without Bengali script, retry with sl=en.
        urls.clear();
        RamblerVoiceTranslateEngine.setGoogleTranslateTransportForTesting((url, hdrs, cMs, rMs) -> {
            urls.add(url);
            String body = url.contains("sl=en&") ? "[[[\"হ্যালো কেমন আছেন\",\"hello\"]]]" : "[[[\"Hello kemon achen\",\"hello\"]]]";
            return new RamblerByokCleanupEngine.HttpResponse(200, body);
        });
        RamblerVoiceTranslateSettings.Snapshot autoToBn = new RamblerVoiceTranslateSettings.Snapshot(
                true, "auto", "bn", false, RamblerVoiceTranslateSettings.ENGINE_AUTO, true, true, true, false, Arrays.asList("bn", "en"));
        RamblerVoiceTranslateEngine.TranslationResult bnGuard = RamblerVoiceTranslateEngine.translateSync(ctx, editor, "Hello how are you", autoToBn, false);
        assertTrue(bnGuard.ok);
        assertEquals("হ্যালো কেমন আছেন", bnGuard.translatedText);
        assertEquals(2, urls.size());
        assertTrue(urls.get(0).contains("sl=auto&tl=bn") && urls.get(1).contains("sl=en&tl=bn"));

        // ENGINE_AUTO in Offline voice mode falls back to Google Translate when no NMT pack is installed.
        urls.clear();
        RamblerVoiceTranslateEngine.setGoogleTranslateTransportForTesting((url, hdrs, cMs, rMs) -> {
            urls.add(url);
            return new RamblerByokCleanupEngine.HttpResponse(200, "[[[\"Google offline fallback\",\"src\"]],null,\"bn\"]");
        });
        RamblerVoiceTranslateEngine.TranslationResult offAutoNoPack = RamblerVoiceTranslateEngine.translateSync(ctx, editor, "আমি ভালো আছি।", autoCfg, true);
        assertTrue(offAutoNoPack.ok);
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_GOOGLE_TRANSLATE, offAutoNoPack.engineUsed);
        assertEquals("Google offline fallback", offAutoNoPack.translatedText);
        assertEquals(1, urls.size());

        // When an NMT pack IS installed, ENGINE_AUTO in Offline voice mode uses On-Device NMT with zero network calls.
        urls.clear();
        RamblerVoiceTranslateEngine.setOfflineBackend(new RamblerVoiceTranslateEngine.OfflineTranslatorBackend() {
            @Override public boolean isPairSupported(Context c, String s, String t) { return true; }
            @Override public String translate(Context c, String text, String s, String t) { return "Offline result"; }
        });
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, RamblerVoiceTranslateSettings.effectiveEngine(ctx, true));
        RamblerVoiceTranslateEngine.TranslationResult offRes = RamblerVoiceTranslateEngine.translateSync(ctx, editor, "আমি ভালো আছি।", autoCfg, true);
        assertTrue(offRes.ok);
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, offRes.engineUsed);
        assertEquals("Offline result", offRes.translatedText);
        assertEquals(0, urls.size());

        // Explicit ENGINE_OFFLINE_ONNX strictly blocks network calls even when no NMT pack is installed.
        urls.clear();
        RamblerVoiceTranslateEngine.setOfflineBackend(new RamblerVoiceTranslateEngine.OfflineTranslatorBackend() {
            @Override public boolean isPairSupported(Context c, String s, String t) { return false; }
            @Override public String translate(Context c, String text, String s, String t) { return ""; }
        });
        RamblerVoiceTranslateSettings.Snapshot explicitOff = new RamblerVoiceTranslateSettings.Snapshot(
                true, "bn", "en", false, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, true, true, true, false, Arrays.asList("en", "bn"));
        RamblerVoiceTranslateEngine.TranslationResult strictFail = RamblerVoiceTranslateEngine.translateSync(ctx, editor, "আমি ভালো আছি।", explicitOff, true);
        assertFalse(strictFail.ok);
        assertEquals(RamblerVoiceTranslateEngine.REASON_OFFLINE_PACK_MISSING, strictFail.reason);
        assertEquals(0, urls.size());

        // Online ENGINE_AUTO gracefully falls back to installed NMT when Google returns HTTP 429.
        RamblerVoiceTranslateEngine.setOfflineBackend(new RamblerVoiceTranslateEngine.OfflineTranslatorBackend() {
            @Override public boolean isPairSupported(Context c, String s, String t) { return true; }
            @Override public String translate(Context c, String text, String s, String t) { return "Offline result"; }
        });
        RamblerVoiceTranslateEngine.setGoogleTranslateTransportForTesting((url, hdrs, cMs, rMs) ->
                new RamblerByokCleanupEngine.HttpResponse(429, ""));
        RamblerVoiceTranslateEngine.TranslationResult fb = RamblerVoiceTranslateEngine.translateSync(ctx, editor, "আমি ভালো আছি।", autoCfg, false);
        assertTrue(fb.ok);
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, fb.engineUsed);
        assertEquals("Offline result", fb.translatedText);

        // Explicit Google engine in online mode reports HTTP error without silently switching engines.
        RamblerVoiceTranslateSettings.writeEngine(ctx, RamblerVoiceTranslateSettings.ENGINE_GOOGLE_TRANSLATE);
        RamblerVoiceTranslateSettings.Snapshot explicitGoogle = new RamblerVoiceTranslateSettings.Snapshot(
                true, "bn", "en", false, RamblerVoiceTranslateSettings.ENGINE_GOOGLE_TRANSLATE, true, true, true, false, Arrays.asList("en", "bn"));
        RamblerVoiceTranslateEngine.TranslationResult err = RamblerVoiceTranslateEngine.translateSync(ctx, editor, "আমি ভালো আছি।", explicitGoogle, false);
        assertFalse(err.ok);
        assertEquals(RamblerVoiceTranslateEngine.REASON_HTTP_ERROR, err.reason);
    }

    private static void installStubPack(Context ctx, String packId) throws Exception {
        RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerOfflineModelCatalog.findPack(packId);
        assertNotNull(pack);
        File dir = RamblerDirectAsrModelManager.getPackDir(ctx, pack.id);
        assertTrue(dir.exists() || dir.mkdirs());
        for (String rel : pack.requiredFiles)
            try (FileOutputStream fos = new FileOutputStream(new File(dir, rel))) { fos.write("stub".getBytes(StandardCharsets.UTF_8)); }
    }
}
