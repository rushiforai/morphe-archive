package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.view.inputmethod.EditorInfo;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests {@link RamblerUnigramTokenizer}, {@link RamblerOnnxNmtEngine}, NMT pack catalog routing,
 * 2-hop English pivoting, and {@link RamblerOfflineVoiceBackendClient} offline translation.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineNmtTest {
    @Rule
    public final TemporaryFolder tmp = new TemporaryFolder();

    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        cleanAllTranslatePacks();
        RamblerOfflineInferenceService.setTranslateDelegate(null);
        RamblerVoiceTranslateEngine.setOfflineBackend(null);
        RamblerVoiceTranslateEngine.setHttpTransportForTesting(null);
    }

    @After
    public void tearDown() {
        cleanAllTranslatePacks();
        RamblerOfflineInferenceService.setTranslateDelegate(null);
        RamblerVoiceTranslateEngine.setOfflineBackend(null);
        RamblerVoiceTranslateEngine.setHttpTransportForTesting(null);
        RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(ctx);
    }

    private void cleanAllTranslatePacks() {
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p :
                RamblerOfflineModelCatalog.getOfflineTranslatePacks()) {
            RamblerDirectAsrModelManager.deletePack(ctx, p.id);
        }
    }

    @Test
    public void unigramTokenizerEncodesViterbiPrefixesNfkcAndDecodesCleanly() throws Exception {
        JSONObject tokJson = new JSONObject();
        tokJson.put("eos_token_id", 0);
        tokJson.put("unk_token_id", 1);
        tokJson.put("pad_token_id", 99);
        tokJson.put("decoder_start_token_id", 99);
        tokJson.put("nfkc_normalize", true);

        JSONObject specials = new JSONObject();
        specials.put(">>spa<<", 50);
        specials.put("</s>", 0);
        specials.put("<unk>", 1);
        specials.put("<pad>", 99);
        tokJson.put("special_tokens", specials);

        JSONArray pieces = new JSONArray();
        pieces.put(new JSONArray().put("\u2581hello").put(-1.2).put(10));
        pieces.put(new JSONArray().put("\u2581he").put(-2.5).put(11));
        pieces.put(new JSONArray().put("llo").put(-2.5).put(12));
        pieces.put(new JSONArray().put("\u2581world").put(-1.4).put(13));
        pieces.put(new JSONArray().put("\u2581").put(-4.0).put(14));
        tokJson.put("src_pieces", pieces);

        JSONArray tgtVocab = new JSONArray();
        for (int i = 0; i < 100; i++) tgtVocab.put("");
        tgtVocab.put(0, "</s>");
        tgtVocab.put(1, "<unk>");
        tgtVocab.put(10, "\u2581Hola");
        tgtVocab.put(13, "\u2581mundo");
        tgtVocab.put(15, "\u2581\u09AF\u09BC");
        tgtVocab.put(16, "\u2581caf\u0065\u0301");
        tgtVocab.put(50, ">>spa<<");
        tgtVocab.put(99, "<pad>");
        tokJson.put("tgt_vocab", tgtVocab);

        RamblerUnigramTokenizer tok = RamblerUnigramTokenizer.fromJson(tokJson);
        assertArrayEquals(new int[] {50, 10, 13, 0}, tok.encode("  \uff48\uff45\uff4c\uff4c\uff4f   world ", ">>spa<<"));
        assertArrayEquals(new int[] {50, 10, 13, 0}, tok.encode(">>spa<< hello world", null));
        assertArrayEquals(new int[] {10, 14, 1, 0}, tok.encode("hello \uD83D\uDE00", null));
        assertArrayEquals(new int[] {10, 14, 1, 0}, tok.encode("hello \uD83D\uDE00\uD83D\uDE01", null));
        assertArrayEquals(new int[] {50, 0}, tok.encode("   ", ">>spa<<"));

        assertEquals("Hola mundo \u09DF caf\u00e9", tok.decode(new int[] {99, 50, 10, 1, 13, 15, 16, 0}, 8));
    }

    @Test
    public void onnxNmtSelectNextTokenAlwaysMasksPadAndBlocksRepeatingTrigrams() {
        float[] logits = new float[16];
        Arrays.fill(logits, -60.0f);
        logits[15] = 0.0f; // pad logit == 0.0 while real tokens are negative (Marian behavior)
        logits[4] = -12.5f;
        int[] hist0 = new int[] {15};
        assertEquals(4, RamblerOnnxNmtEngine.selectNextToken(logits, hist0, 1, 0, 15));

        float[] repLogits = new float[16];
        Arrays.fill(repLogits, -10.0f);
        repLogits[15] = 0.0f;
        repLogits[7] = 5.0f; // would form repeating trigram (3, 5, 7)
        repLogits[9] = 3.5f;
        int[] histRep = new int[] {15, 3, 5, 7, 3, 5};
        assertEquals(9, RamblerOnnxNmtEngine.selectNextToken(repLogits, histRep, histRep.length, 0, 15));

        float[] eosLogits = new float[16];
        Arrays.fill(eosLogits, -10.0f);
        eosLogits[15] = 0.0f;
        eosLogits[0] = 6.0f; // EOS must never be blocked even if repeated
        int[] histEos = new int[] {15, 3, 5, 0, 3, 5};
        assertEquals(0, RamblerOnnxNmtEngine.selectNextToken(eosLogits, histEos, histEos.length, 0, 15));

        List<String> segs = RamblerOnnxNmtEngine.splitSegments(
                "First short sentence. Second sentence is also concise. Third sentence pushes past limit cleanly.",
                55);
        assertTrue(segs.size() >= 2);

        List<String> unpunctuatedSegs = RamblerOnnxNmtEngine.splitSegments(
                "wordone wordtwo wordthree wordfour wordfive wordsix wordseven wordeight wordnine wordten",
                30);
        assertTrue("Long unpunctuated input must split cleanly at whitespace", unpunctuatedSegs.size() >= 3);

        // >128-token chunking preserves optional language prefix + EOS on every chunk
        int[] longIds = new int[260];
        longIds[0] = 50; // >>spa<< prefix
        for (int i = 1; i < 259; i++) longIds[i] = 10 + (i % 5);
        longIds[259] = 0; // EOS
        List<int[]> chunks = RamblerOnnxNmtEngine.chunkTokenIds(longIds, 128, 0, true);
        assertEquals(3, chunks.size());
        assertEquals(128, chunks.get(0).length);
        assertEquals(50, chunks.get(0)[0]);
        assertEquals(0, chunks.get(0)[127]);
        assertEquals(128, chunks.get(1).length);
        assertEquals(50, chunks.get(1)[0]);
        assertEquals(0, chunks.get(1)[127]);
        assertEquals(50, chunks.get(2)[0]);
        assertEquals(0, chunks.get(2)[chunks.get(2).length - 1]);
    }

    @Test
    public void catalogNmtPacksAndPivotRoutingWorkDeterministically() {
        assertEquals(8, RamblerOfflineModelCatalog.getOfflineVoicePacks().size());
        assertEquals(6, RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks().size());
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> nmtPacks =
                RamblerOfflineModelCatalog.getOfflineTranslatePacks();
        assertEquals(4, nmtPacks.size());
        assertEquals(12, RamblerOfflineModelCatalog.getAllOfflinePacks().size());

        // Latin script returns null (never misclassified as "en"), while non-Latin scripts detect cleanly
        assertNull(RamblerVoiceTranslateEngine.detectScriptHeuristic("Bonjour comment allez-vous?"));
        assertNull(RamblerVoiceTranslateEngine.detectScriptHeuristic("Hola amigo, estoy bien"));
        assertNull(RamblerVoiceTranslateEngine.detectScriptHeuristic("Hello world"));
        assertEquals("bn", RamblerVoiceTranslateEngine.detectScriptHeuristic("\u0986\u09AE\u09BF \u09AD\u09BE\u09B2\u09CB"));
        assertEquals("ar", RamblerVoiceTranslateEngine.detectScriptHeuristic("\u0645\u0631\u062D\u0628\u0627 \u0628\u0643\u0645"));
        assertEquals("hi", RamblerVoiceTranslateEngine.detectScriptHeuristic("\u0928\u092E\u0938\u094D\u0924\u0947"));
        assertEquals("ja", RamblerVoiceTranslateEngine.detectScriptHeuristic("\u3053\u3093\u306B\u3061\u306F"));
        assertEquals("ko", RamblerVoiceTranslateEngine.detectScriptHeuristic("\uC548\uB155\uD558\uC138\uC694"));
        assertEquals("zh", RamblerVoiceTranslateEngine.detectScriptHeuristic("\u4F60\u597D\u4E16\u754C"));

        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : nmtPacks) {
            assertEquals(RamblerOfflineModelCatalog.ENGINE_TYPE_ONNX_NMT, p.engineType);
            assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(p.downloadUrl));
            assertTrue(RamblerDirectAsrModelManager.isValidSha256(p.sha256));
            assertTrue(p.sizeBytes > 100_000_000L);
            assertNotNull(RamblerDirectAsrModelManager.findPackById(p.id));
            assertEquals(4, p.requiredFiles.size());
        }

        Set<String> bnAndMulti = new HashSet<>(Arrays.asList(
                RamblerOfflineModelCatalog.PACK_NMT_BN_EN,
                RamblerOfflineModelCatalog.PACK_NMT_EN_MUL,
                RamblerOfflineModelCatalog.PACK_NMT_MUL_EN));

        List<RamblerOfflineModelCatalog.TranslationHop> bnToEn =
                RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(
                        bnAndMulti, "bn", "en", "\u0986\u09AE\u09BF");
        assertEquals(1, bnToEn.size());
        assertEquals(RamblerOfflineModelCatalog.PACK_NMT_BN_EN, bnToEn.get(0).packId);

        List<RamblerOfflineModelCatalog.TranslationHop> bnToEs =
                RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(
                        bnAndMulti, "bn", "es", "\u0986\u09AE\u09BF");
        assertEquals(2, bnToEs.size());
        assertEquals(RamblerOfflineModelCatalog.PACK_NMT_BN_EN, bnToEs.get(0).packId);
        assertEquals(RamblerOfflineModelCatalog.PACK_NMT_EN_MUL, bnToEs.get(1).packId);
        assertEquals("es", bnToEs.get(1).targetLang);

        List<RamblerOfflineModelCatalog.TranslationHop> autoBnToEs =
                RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(
                        bnAndMulti, "auto", "es", "\u0986\u09AE\u09BF \u09AD\u09BE\u09B2\u09CB");
        assertEquals(2, autoBnToEs.size());
        assertEquals(RamblerOfflineModelCatalog.PACK_NMT_BN_EN, autoBnToEs.get(0).packId);

        // Fallback to mul-en when dedicated bn-en is not installed
        Set<String> onlyMulti = new HashSet<>(Arrays.asList(
                RamblerOfflineModelCatalog.PACK_NMT_MUL_EN,
                RamblerOfflineModelCatalog.PACK_NMT_EN_MUL));
        List<RamblerOfflineModelCatalog.TranslationHop> fallbackBnEn =
                RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(
                        onlyMulti, "bn", "en", null);
        assertEquals(1, fallbackBnEn.size());
        assertEquals(RamblerOfflineModelCatalog.PACK_NMT_MUL_EN, fallbackBnEn.get(0).packId);

        // Unsupported en-mul targets fail closed cleanly
        assertTrue(RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(
                onlyMulti, "en", "ko", "hello").isEmpty());

        // Single en->bn pack works directly for auto -> bn precheck
        Set<String> onlyEnBn = Collections.singleton(RamblerOfflineModelCatalog.PACK_NMT_EN_BN);
        List<RamblerOfflineModelCatalog.TranslationHop> autoEnBn =
                RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(
                        onlyEnBn, "auto", "bn", null);
        assertEquals(1, autoEnBn.size());
        assertEquals(RamblerOfflineModelCatalog.PACK_NMT_EN_BN, autoEnBn.get(0).packId);

        // French text with sourceLang="auto" -> "en" routes through mul->en (never treated as same-language "en")
        List<RamblerOfflineModelCatalog.TranslationHop> autoFrToEn =
                RamblerOfflineModelCatalog.resolveTranslationPlanFromInstalled(
                        bnAndMulti, "auto", "en", "Bonjour tout le monde");
        assertEquals(1, autoFrToEn.size());
        assertEquals(RamblerOfflineModelCatalog.PACK_NMT_MUL_EN, autoFrToEn.get(0).packId);
    }

    @Test
    public void backendClientTranslatesTwoHopPivotOfflineWithZeroNetworkCalls() throws Exception {
        File fakeNativeDir = tmp.newFolder("native-arm64");
        File fakeSo = new File(fakeNativeDir, RamblerDirectAsrModelManager.NATIVE_LIBRARY_FILE);
        try (FileOutputStream fos = new FileOutputStream(fakeSo)) {
            fos.write(new byte[] {0x7F, 'E', 'L', 'F'});
        }
        Context fakeCtx = new ContextWrapper(ctx) {
            @Override
            public ApplicationInfo getApplicationInfo() {
                ApplicationInfo ai = new ApplicationInfo(super.getApplicationInfo());
                ai.nativeLibraryDir = fakeNativeDir.getAbsolutePath();
                return ai;
            }
        };

        // Without installed packs -> REASON_OFFLINE_PACK_MISSING
        RamblerVoiceTranslateSettings.Snapshot bnEsCfg = new RamblerVoiceTranslateSettings.Snapshot(
                true, "bn", "es", false, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX,
                true, true, true, false, Arrays.asList("es", "en"));
        EditorInfo editor = new EditorInfo();
        editor.inputType = EditorInfo.TYPE_CLASS_TEXT;
        RamblerVoiceTranslateEngine.TranslationResult missingRes =
                RamblerVoiceTranslateEngine.translateSync(fakeCtx, editor, "\u0986\u09AE\u09BF", bnEsCfg, true);
        assertFalse(missingRes.ok);
        assertEquals(RamblerVoiceTranslateEngine.REASON_OFFLINE_PACK_MISSING, missingRes.reason);

        // Install stub files for bn->en and en->mul packs
        installStubPack(ctx, RamblerOfflineModelCatalog.PACK_NMT_BN_EN);
        installStubPack(ctx, RamblerOfflineModelCatalog.PACK_NMT_EN_MUL);

        AtomicInteger httpCalls = new AtomicInteger(0);
        RamblerVoiceTranslateEngine.setHttpTransportForTesting((url, headers, json, ct, rt) -> {
            httpCalls.incrementAndGet();
            return new RamblerByokCleanupEngine.HttpResponse(200, "{}");
        });
        RamblerOfflineInferenceService.setTranslateDelegate((c, packId, text, src, dst) -> {
            if (RamblerOfflineModelCatalog.PACK_NMT_BN_EN.equals(packId)) {
                return "I will go to Dhaka tomorrow.";
            }
            if (RamblerOfflineModelCatalog.PACK_NMT_EN_MUL.equals(packId) && "es".equals(dst)) {
                return "Manana ire a Dhaka.";
            }
            return "";
        });

        RamblerVoiceTranslateEngine.TranslationResult res =
                RamblerVoiceTranslateEngine.translateSync(
                        fakeCtx, editor, "\u0986\u09AE\u09BF \u0986\u0997\u09BE\u09AE\u09C0\u0995\u09BE\u09B2 \u09A2\u09BE\u0995\u09BE \u09AF\u09BE\u09AC\u0964",
                        bnEsCfg, true);
        assertEquals(0, httpCalls.get());
        assertTrue(res.ok);
        assertEquals(RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, res.engineUsed);
        assertEquals("Manana ire a Dhaka.", res.translatedText);
    }

    private static void installStubPack(Context ctx, String packId) throws Exception {
        RamblerDirectAsrModelManager.ModelPackDescriptor pack =
                RamblerOfflineModelCatalog.findPack(packId);
        assertNotNull(pack);
        File dir = RamblerDirectAsrModelManager.getPackDir(ctx, pack.id);
        assertTrue(dir.exists() || dir.mkdirs());
        for (String rel : pack.requiredFiles) {
            File out = new File(dir, rel);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write("stub".getBytes(StandardCharsets.UTF_8));
            }
        }
    }
}
