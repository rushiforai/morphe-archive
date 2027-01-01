package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.content.res.AssetManager;
import android.os.*;

import com.k2fsa.sherpa.onnx.*;

import org.itadaki.bzip2.BZip2OutputStream;
import org.junit.*;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.zip.GZIPOutputStream;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineEnginesAndIpcTest {
    @Rule public final TemporaryFolder tmp = new TemporaryFolder();
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        RamblerDirectAsrModelManager.resetForTesting();
        RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(app);
        HexOfflineSettings.preferencesOrNull(app).edit().clear().commit();
    }

    @After
    public void tearDown() {
        RamblerDirectAsrModelManager.resetForTesting();
        RamblerOfflineVoiceBackendClient.getInstance().resetBindingForTesting(app);
        HexOfflineSettings.preferencesOrNull(app).edit().clear().commit();
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : RamblerOfflineModelCatalog.getAllOfflinePacks())
            RamblerDirectAsrModelManager.deletePack(app, p.id);
    }

    @Test
    public void sherpaOnlineWrapperAbiAndZeroPtrGuardsMatchJniContract() throws Exception {
        Object[][] fields = {
                {OnlineRecognizer.class, "config", OnlineRecognizerConfig.class}, {OnlineRecognizer.class, "ptr", long.class},
                {OnlineRecognizerConfig.class, "featConfig", FeatureConfig.class}, {OnlineRecognizerConfig.class, "modelConfig", OnlineModelConfig.class},
                {OnlineRecognizerConfig.class, "lmConfig", OnlineLMConfig.class}, {OnlineRecognizerConfig.class, "ctcFstDecoderConfig", OnlineCtcFstDecoderConfig.class},
                {OnlineRecognizerConfig.class, "hr", HomophoneReplacerConfig.class}, {OnlineRecognizerConfig.class, "endpointConfig", EndpointConfig.class},
                {OnlineRecognizerConfig.class, "enableEndpoint", boolean.class}, {OnlineRecognizerConfig.class, "decodingMethod", String.class},
                {OnlineRecognizerConfig.class, "maxActivePaths", int.class}, {OnlineRecognizerConfig.class, "hotwordsFile", String.class},
                {OnlineRecognizerConfig.class, "hotwordsScore", float.class}, {OnlineRecognizerConfig.class, "ruleFsts", String.class},
                {OnlineRecognizerConfig.class, "ruleFars", String.class}, {OnlineRecognizerConfig.class, "blankPenalty", float.class},
                {OnlineModelConfig.class, "transducer", OnlineTransducerModelConfig.class}, {OnlineModelConfig.class, "paraformer", OnlineParaformerModelConfig.class},
                {OnlineModelConfig.class, "zipformer2Ctc", OnlineZipformer2CtcModelConfig.class}, {OnlineModelConfig.class, "neMoCtc", OnlineNeMoCtcModelConfig.class},
                {OnlineModelConfig.class, "toneCtc", OnlineToneCtcModelConfig.class}, {OnlineModelConfig.class, "tokens", String.class},
                {OnlineModelConfig.class, "numThreads", int.class}, {OnlineModelConfig.class, "debug", boolean.class},
                {OnlineModelConfig.class, "provider", String.class}, {OnlineModelConfig.class, "modelType", String.class},
                {OnlineModelConfig.class, "modelingUnit", String.class}, {OnlineModelConfig.class, "bpeVocab", String.class},
                {OnlineTransducerModelConfig.class, "encoder", String.class}, {OnlineTransducerModelConfig.class, "decoder", String.class},
                {OnlineTransducerModelConfig.class, "joiner", String.class}, {OnlineTransducerModelConfig.class, "qnnConfig", QnnConfig.class},
                {OnlineStream.class, "ptr", long.class}, {OnlineRecognizerResult.class, "text", String.class},
                {OnlineRecognizerResult.class, "tokens", String[].class}, {OnlineRecognizerResult.class, "timestamps", float[].class},
                {OnlineRecognizerResult.class, "ysProbs", float[].class},
                {OnlineParaformerModelConfig.class, "encoder", String.class}, {OnlineParaformerModelConfig.class, "decoder", String.class},
                {OnlineZipformer2CtcModelConfig.class, "model", String.class}, {OnlineNeMoCtcModelConfig.class, "model", String.class},
                {OnlineToneCtcModelConfig.class, "model", String.class}, {OnlineLMConfig.class, "model", String.class}, {OnlineLMConfig.class, "scale", float.class},
                {OnlineCtcFstDecoderConfig.class, "graph", String.class}, {OnlineCtcFstDecoderConfig.class, "maxActive", int.class},
                {EndpointConfig.class, "rule1", EndpointRule.class}, {EndpointConfig.class, "rule2", EndpointRule.class}, {EndpointConfig.class, "rule3", EndpointRule.class},
                {EndpointRule.class, "mustContainNonSilence", boolean.class}, {EndpointRule.class, "minTrailingSilence", float.class}, {EndpointRule.class, "minUtteranceLength", float.class}
        };
        for (Object[] f : fields) assertField((Class<?>) f[0], (String) f[1], (Class<?>) f[2]);

        Object[][] natives = {
                {OnlineRecognizer.class, "delete", void.class, new Class<?>[]{long.class}},
                {OnlineRecognizer.class, "newFromAsset", long.class, new Class<?>[]{AssetManager.class, OnlineRecognizerConfig.class}},
                {OnlineRecognizer.class, "newFromFile", long.class, new Class<?>[]{OnlineRecognizerConfig.class}},
                {OnlineRecognizer.class, "createStream", long.class, new Class<?>[]{long.class, String.class}},
                {OnlineRecognizer.class, "reset", void.class, new Class<?>[]{long.class, long.class}},
                {OnlineRecognizer.class, "decode", void.class, new Class<?>[]{long.class, long.class}},
                {OnlineRecognizer.class, "isEndpoint", boolean.class, new Class<?>[]{long.class, long.class}},
                {OnlineRecognizer.class, "isReady", boolean.class, new Class<?>[]{long.class, long.class}},
                {OnlineRecognizer.class, "getResult", OnlineRecognizerResult.class, new Class<?>[]{long.class, long.class}},
                {OnlineRecognizer.class, "prependAdspLibraryPath", void.class, new Class<?>[]{String.class}},
                {OnlineStream.class, "acceptWaveform", void.class, new Class<?>[]{long.class, float[].class, int.class}},
                {OnlineStream.class, "inputFinished", void.class, new Class<?>[]{long.class}},
                {OnlineStream.class, "setOption", void.class, new Class<?>[]{long.class, String.class, String.class}},
                {OnlineStream.class, "getOption", String.class, new Class<?>[]{long.class, String.class}},
                {OnlineStream.class, "delete", void.class, new Class<?>[]{long.class}}
        };
        for (Object[] m : natives) assertNativeMethod((Class<?>) m[0], (String) m[1], (Class<?>) m[2], (Class<?>[]) m[3]);

        OfflineStream zeroOff = new OfflineStream(0L);
        assertIse(() -> zeroOff.acceptWaveform(new float[16], 16000));
        assertIse(() -> zeroOff.setOption("k", "v"));
        assertIse(() -> zeroOff.getOption("k"));
        zeroOff.release();

        OnlineStream zeroOn = new OnlineStream();
        assertIse(() -> zeroOn.acceptWaveform(new float[16], 16000));
        assertIse(() -> zeroOn.setOption("k", "v"));
        assertIse(() -> zeroOn.getOption("k"));
        assertIse(zeroOn::inputFinished);
        zeroOn.release();

        OnlineRecognizer rec = OnlineRecognizer.createUninitializedForTesting();
        assertIse(rec::createStream);
        assertIse(() -> rec.createStream("hotword"));
        assertIse(() -> rec.reset(zeroOn));
        assertIse(() -> rec.decode(zeroOn));
        assertIse(() -> rec.isEndpoint(zeroOn));
        assertIse(() -> rec.isReady(zeroOn));
        assertIse(() -> rec.getResult(zeroOn));
        rec.release();
    }

    @Test
    public void hexWhisperJniAbiLanguageAllowlistAndHallucinationGuardWorkCleanly() throws Exception {
        Object[][] natives = {
                {"load", long.class, new Class<?>[]{AssetManager.class, String.class}},
                {"free", void.class, new Class<?>[]{long.class}},
                {"abort", void.class, new Class<?>[]{long.class}},
                {"usableCores", long.class, new Class<?>[]{long.class, int.class}},
                {"poolCores", long.class, new Class<?>[]{long.class}},
                {"threadPool", boolean.class, new Class<?>[]{long.class, int.class, long.class}},
                {"timings", long[].class, new Class<?>[0]},
                {"library", String.class, new Class<?>[0]},
                {"language", long[].class, new Class<?>[0]},
                {"decode", byte[].class, new Class<?>[]{long.class, boolean.class, short[].class, int.class, int.class, String.class, boolean.class, String.class, long.class}}
        };
        for (Object[] n : natives) assertNativeMethod(RamblerHexWhisperNative.class, (String) n[0], (Class<?>) n[1], (Class<?>[]) n[2]);

        assertEquals(99, RamblerHexWhisperEngine.WHISPER_LANGUAGES.size());
        for (String[] p : new String[][]{{"bn-BD", "bn"}, {"en_US", "en"}, {"iw", "he"}, {"HAW", "haw"},
                {"unknown-lang", "auto"}, {"bn;rm -rf", "auto"}, {"", "auto"}, {null, "auto"}})
            assertEquals(p[1], RamblerHexWhisperEngine.normalizeWhisperLanguage(p[0]));

        short[] sil = new short[3200], sp = new short[3200];
        Arrays.fill(sp, (short) 4000);
        float[] silS = RamblerHexWhisperEngine.computeRmsAndPeak(sil, sil.length);
        float[] spS = RamblerHexWhisperEngine.computeRmsAndPeak(sp, sp.length);
        assertTrue(silS[0] < RamblerHexWhisperEngine.MIN_SPEECH_RMS && silS[1] < RamblerHexWhisperEngine.MIN_SPEECH_PEAK);
        assertTrue(spS[0] > RamblerHexWhisperEngine.MIN_SPEECH_RMS && spS[1] > RamblerHexWhisperEngine.MIN_SPEECH_PEAK);

        Object[][] hal = {
                {"[BLANK_AUDIO]", 0.03f, true, ""}, {"[MUSIC] (noise) *cough*", 0.05f, true, ""}, {"...।", 0.05f, true, ""},
                {"you", 0.006f, false, ""}, {"Thank you.", 0.009f, false, ""}, {"Thanks for watching!", 0.008f, true, ""},
                {"MBC", 0.010f, false, ""}, {"Thank you.", 0.06f, true, "Thank you."},
                {"Hello [MUSIC] world. (background noise)", 0.05f, true, "Hello world."},
                {"আমি বাসায\u09BC যাচ্ছি।", 0.05f, true, "আমি বাসায় যাচ্ছি।"},
                {"ಕಿರಿಕರಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕಿಕ.", 0.05f, true, ""},
                {"Hello world\uFFFD", 0.05f, true, "Hello world"},
                {"আমি ধীরে ধীরে বাংলা বলছি।", 0.05f, true, "আমি ধীরে ধীরে বাংলা বলছি।"},
                {"very very good", 0.05f, true, "very very good"}
        };
        for (Object[] h : hal) assertEquals(h[3], RamblerHexWhisperEngine.filterHallucinations((String) h[0], (Float) h[1], (Boolean) h[2]));
        assertFalse(RamblerOfflineNativeLoader.ensureHexSpeechLoaded(app));
    }

    @Test
    public void shobdoKnLmRescoresCtcNbestAndFallsBackToGreedyWhenAbsent() throws Exception {
        String knJson = "{\"schema_version\":2,\"v\":[\"<s>\",\"</s>\",\"\u0986\u09ae\u09bf\",\"\u09ac\u09be\u09b8\u09be\u09df\",\"\u09ac\u09be\u09b8\u09be\u0987\",\"\u09af\u09be\u099a\u09cd\u099b\u09bf\"],"
                + "\"u\":[[2,-1.2],[3,-1.5],[4,-5.0],[5,-1.3]],\"b\":[[0,[[2,-0.3]],-0.4],[2,[[3,-0.4],[4,-4.5]],-0.5],[3,[[5,-0.3]],-0.3]],"
                + "\"t\":[[2,3,[[5,-0.2]],-0.2]],\"c\":{\"u\":{\"\u0986\":-1.8,\"\u09ae\":-1.9,\"\u09bf\":-1.5,\"^\":-1.0,\"$\":-1.0},"
                + "\"n2\":{\"^\":{\"\u0986\":-0.8},\"\u0986\":{\"\u09ae\":-0.9}},\"n3\":{\"^^\":{\"\u0986\":-0.7}},\"n4\":{\"^^^\":{\"\u0986\":-0.6}},"
                + "\"bo2\":{\"^\":-0.3},\"bo3\":{\"^^\":-0.2},\"bo4\":{\"^^^\":-0.1},\"unk\":-7.5,\"ref\":-2.2},\"unk\":-11.5,\"tail\":-9.5,\"ceil\":-7.0,\"slope\":2.5,\"cw\":0.7}";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(baos)) { gz.write(knJson.getBytes(StandardCharsets.UTF_8)); }

        RamblerShobdoKnLm lm = RamblerShobdoKnLm.fromGzipBytes(baos.toByteArray());
        assertEquals(4, lm.vocabSize); assertEquals(4, lm.bigramCount); assertEquals(1, lm.trigramCount);
        assertTrue(lm.containsWord("\u0986\u09ae\u09bf") && lm.containsWord("\u09ac\u09be\u09b8\u09be\u09df"));
        assertTrue(lm.score("\u0986\u09ae\u09bf \u09ac\u09be\u09b8\u09be\u09df \u09af\u09be\u099a\u09cd\u099b\u09bf") > lm.score("\u0986\u09ae\u09bf \u09ac\u09be\u09b8\u09be\u0987 \u09af\u09be\u099a\u09cd\u099b\u09bf"));
        assertEquals(0.0, RamblerShobdoKnLm.banglaOrthographyPenaltyPerChar("\u09ac\u09be\u09b8\u09be\u09df"), 1e-6);
        assertTrue(RamblerShobdoKnLm.banglaOrthographyPenaltyPerChar("\u0995\u09cd\u09cd\u09b0") < -0.5);
        assertTrue(RamblerShobdoKnLm.banglaOrthographyPenaltyPerChar("\u09be\u0995") < -0.5);

        List<String> pieces = Arrays.asList("<blank>", "\u2581\u0986\u09ae\u09bf", "\u2581\u09ac\u09be\u09b8\u09be\u09df", "\u2581\u09ac\u09be\u09b8\u09be\u0987", "\u2581\u09af\u09be\u099a\u09cd\u099b\u09bf");
        float[][] logProbs = {{-9f, -0.1f, -9f, -9f, -9f}, {-9f, -9f, -0.60f, -0.55f, -9f}, {-9f, -9f, -9f, -9f, -0.1f}};
        assertEquals("\u0986\u09ae\u09bf \u09ac\u09be\u09b8\u09be\u0987 \u09af\u09be\u099a\u09cd\u099b\u09bf", RamblerShobdoEarEngine.ctcBeamWithKnLmDecode(logProbs, pieces, 8, 0, null));
        assertEquals("\u0986\u09ae\u09bf \u09ac\u09be\u09b8\u09be\u09df \u09af\u09be\u099a\u09cd\u099b\u09bf", RamblerShobdoEarEngine.ctcBeamWithKnLmDecode(logProbs, pieces, 8, 0, lm));
    }

    @Test
    public void catalogRoutingNestedTarExtractionAndVadSnapshotOrderingWorkCleanly() throws Exception {
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> visible = RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks();
        assertEquals(3, visible.size());
        String[] expIds = {RamblerOfflineModelCatalog.PACK_TINYASR_BN,
                RamblerOfflineModelCatalog.PACK_PARAKEET_FAST, RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL};
        for (int i = 0; i < expIds.length; i++) assertEquals(expIds[i], visible.get(i).id);
        assertTrue(RamblerOfflineModelCatalog.supportsStreamingPartials(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_BN)));
        assertTrue(RamblerOfflineModelCatalog.supportsStreamingPartials(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN_V2)));
        assertTrue(RamblerOfflineModelCatalog.supportsStreamingPartials(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN)));
        assertTrue(RamblerOfflineModelCatalog.supportsStreamingPartials(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST)));
        assertTrue(RamblerOfflineModelCatalog.supportsStreamingPartials(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR)));
        assertFalse(RamblerOfflineModelCatalog.supportsStreamingPartials(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL)));
        assertFalse(RamblerOfflineModelCatalog.supportsStreamingPartials(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY)));
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : RamblerOfflineModelCatalog.getAllOfflinePacks())
            assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(p.downloadUrl) && p.hasValidSha256());

        File tarBz2 = tmp.newFile("nested-zipformer.tar.bz2");
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("sherpa-zipformer-bn/am/encoder.onnx", "ENC".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-zipformer-bn/am/decoder.onnx", "DEC".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-zipformer-bn/am/joiner.onnx", "JOIN".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-zipformer-bn/lang/tokens.txt", "0 <blk>\n".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-zipformer-bn/extra/fp32.onnx", "IGNORED".getBytes(StandardCharsets.UTF_8));
        byte[] tarBytes = buildTarBz2Bytes(entries);
        try (FileOutputStream fos = new FileOutputStream(tarBz2)) { fos.write(tarBytes); }

        RamblerDirectAsrModelManager.ModelPackDescriptor zipTest = new RamblerDirectAsrModelManager.ModelPackDescriptor(
                RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, "Zipformer Test", RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER,
                tarBytes.length, "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/zipformer-test.tar.bz2",
                RamblerDirectAsrModelManager.sha256Hex(tarBytes), Arrays.asList("encoder.onnx", "decoder.onnx", "joiner.onnx", "tokens.txt"), "Test");
        byte[] vadBytes = "VAD-MODEL".getBytes(StandardCharsets.UTF_8);
        RamblerDirectAsrModelManager.ModelPackDescriptor vadTest = new RamblerDirectAsrModelManager.ModelPackDescriptor(
                RamblerOfflineModelCatalog.PACK_SILERO_VAD, "Silero VAD Test", RamblerOfflineModelCatalog.ENGINE_TYPE_VAD,
                vadBytes.length, "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/silero_vad.int8.onnx",
                RamblerDirectAsrModelManager.sha256Hex(vadBytes), Collections.singletonList("silero_vad.int8.onnx"), "VAD");

        List<RamblerDirectAsrModelManager.DownloadProgressSnapshot> snaps = new ArrayList<>();
        RamblerDirectAsrModelManager.ProgressListener listener = snaps::add;
        RamblerDirectAsrModelManager.addProgressListener(listener);
        try {
            RamblerDirectAsrModelManager.setAvailableStorageBytesOverrideForTesting(512L * 1024L * 1024L);
            RamblerDirectAsrModelManager.setCompanionVadPackOverrideForTesting(vadTest);
            RamblerDirectAsrModelManager.setStreamOpenerForTesting((u, c) -> {
                byte[] pl = u.contains("silero_vad") ? vadBytes : tarBytes;
                return new RamblerDirectAsrModelManager.OpenedStream(new ByteArrayInputStream(pl), pl.length, u, null);
            });
            File dir = RamblerDirectAsrModelManager.downloadAndVerifySync(app, zipTest, new AtomicBoolean(false));
            assertTrue(new File(dir, "encoder.onnx").isFile() && new File(dir, "tokens.txt").isFile());
            assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN));
            assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_SILERO_VAD));

            RamblerDirectAsrModelManager.DownloadProgressSnapshot fin = RamblerDirectAsrModelManager.getProgressSnapshot();
            assertNotNull(fin); assertEquals(RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, fin.packId);
            assertTrue(fin.completed); assertEquals(100, fin.percent);
            for (RamblerDirectAsrModelManager.DownloadProgressSnapshot s : snaps)
                assertFalse(RamblerOfflineModelCatalog.PACK_SILERO_VAD.equals(s.packId));
        } finally { RamblerDirectAsrModelManager.removeProgressListener(listener); }

        RamblerDirectAsrModelManager.ModelPackDescriptor bnRes = RamblerOfflineModelCatalog.resolveInstalledPackFor(app, HexOfflineSettings.ENGINE_AUTO, "bn");
        assertNotNull(bnRes); assertEquals(RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, bnRes.id);
        assertNull(RamblerOfflineModelCatalog.resolveInstalledPackFor(app, HexOfflineSettings.ENGINE_AUTO, "en"));
        assertNull(RamblerOfflineModelCatalog.resolveInstalledPackFor(app, HexOfflineSettings.ENGINE_AUTO, "es"));

        byte[] dummy = new byte[4096];
        RamblerDirectAsrModelManager.ModelPackDescriptor cancelPack = new RamblerDirectAsrModelManager.ModelPackDescriptor(
                "cancel-race-pack", "Cancel Race Test", RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_WHISPER, dummy.length,
                "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny-q5_1.bin",
                RamblerDirectAsrModelManager.sha256Hex(dummy), Collections.singletonList("ggml-tiny-q5_1.bin"), "Cancel test");
        RamblerDirectAsrModelManager.setStreamOpenerForTesting((u, f) -> {
            f.set(true); RamblerDirectAsrModelManager.cancelDownload(f);
            return new RamblerDirectAsrModelManager.OpenedStream(new ByteArrayInputStream(dummy), dummy.length, u, null);
        });
        try { RamblerDirectAsrModelManager.downloadAndVerifySync(app, cancelPack, new AtomicBoolean(false)); fail(); }
        catch (IOException expected) { assertTrue(expected.getMessage().contains("Cancelled")); }
        assertFalse(RamblerDirectAsrModelManager.isPackInstalled(app, cancelPack));
    }

    @Test
    public void ipcVocabPromptAbortBindLatchTimeoutAndServiceCleanupWorkCleanly() throws Exception {
        AtomicReference<String> seenPrompt = new AtomicReference<>();
        AtomicReference<String> seenPrewarm = new AtomicReference<>("");
        AtomicInteger abortCount = new AtomicInteger();
        Binder server = RamblerOfflineIpc.createServerBinder(new RamblerOfflineIpc.ServiceHandler() {
            @Override public String onPing() { return "{\"ok\":true}"; }
            @Override public void onBeginAudio(String s) {}
            @Override public void onAppendAudio(String s, byte[] p) {}
            @Override public String onTranscribe(String s, String p, String l, boolean pa, boolean v) { return "legacy"; }
            @Override public String onTranscribe(String s, String p, String l, boolean pa, boolean v, String vp) { seenPrompt.set(vp); return "prompt=" + vp; }
            @Override public void onEndAudio(String s) {}
            @Override public void onUnloadIdle() {}
            @Override public String onTranslateOffline(String p, String t, String s, String d) { return ""; }
            @Override public void onAbort() { abortCount.incrementAndGet(); }
            @Override public void onPrewarmPack(String p, String l) { seenPrewarm.set(p + "|" + l); }
        });
        assertEquals("prompt=Dhaka, Rambler", RamblerOfflineIpc.transcribe(server, "s1", "hex-whisper", "bn", false, true, "Dhaka, Rambler"));
        assertEquals("Dhaka, Rambler", seenPrompt.get());
        RamblerOfflineIpc.prewarmPack(server, "zipformer-bn-v2", "bn-mix");
        assertEquals("zipformer-bn-v2|bn-mix", seenPrewarm.get());

        Parcel ld = Parcel.obtain(), lr = Parcel.obtain();
        try {
            ld.writeInterfaceToken(RamblerOfflineIpc.DESCRIPTOR); ld.writeString("s1"); ld.writeString("shobdo"); ld.writeString("bn"); ld.writeInt(0); ld.writeInt(1);
            server.transact(RamblerOfflineIpc.TX_TRANSCRIBE, ld, lr, 0); lr.readException();
            assertEquals("prompt=", lr.readString());
        } finally { lr.recycle(); ld.recycle(); }
        RamblerOfflineIpc.abort(server); assertEquals(1, abortCount.get());

        RamblerOfflineInferenceService svc = Robolectric.buildService(RamblerOfflineInferenceService.class).create().get();
        IBinder sb = svc.onBind(new Intent());
        RamblerOfflineIpc.beginAudio(sb, "orphan-session");
        RamblerOfflineIpc.appendAudioShorts(sb, "orphan-session", new short[]{100, 200}, 0, 2);
        assertEquals(1, svc.getActiveAudioSessionCountForTesting());
        long ep0 = svc.getAbortEpochForTesting();
        svc.onUnbind(new Intent());
        assertEquals(0, svc.getActiveAudioSessionCountForTesting()); assertTrue(svc.getAbortEpochForTesting() > ep0);
        svc.onDestroy();

        HexVocabularyStore.addWord(app, "BanglaTalk"); HexVocabularyStore.addWord(app, "Chattogram");
        String vp = RamblerOfflineVoiceBackendClient.buildVocabPrompt(app);
        assertTrue(vp.contains("BanglaTalk") && vp.contains("Chattogram"));

        RamblerOfflineVoiceBackendClient client = RamblerOfflineVoiceBackendClient.getInstance();
        AtomicInteger unbinds = new AtomicInteger(); CountDownLatch boundRet = new CountDownLatch(1);
        Context slowBind = new ContextWrapper(app) {
            @Override public Context getApplicationContext() { return this; }
            @Override public boolean bindService(Intent s, ServiceConnection c, int f) { boundRet.countDown(); return true; }
            @Override public void unbindService(ServiceConnection c) { unbinds.incrementAndGet(); }
        };
        Thread waiter = new Thread(() -> client.ensureBound(slowBind), "test-bind-waiter");
        waiter.start(); assertTrue(boundRet.await(1_000L, TimeUnit.MILLISECONDS));
        Thread.sleep(30L); client.unbindIfIdle(); waiter.join(1_000L);
        assertFalse(waiter.isAlive()); assertTrue(unbinds.get() >= 1);

        // Verify onInputViewFinished retains warm binding while explicit unbindIfIdle unbinds.
        assertEquals(900L, RamblerOfflineVoiceController.SEGMENT_PAUSE_COMMIT_MS);
        assertEquals(14_400, RamblerOfflineVoiceController.SEGMENT_PAUSE_SILENCE_SAMPLES);
        assertEquals(6_400, RamblerOfflineVoiceController.MIN_SEGMENT_VOICED_SAMPLES);
        AtomicInteger warmUnbinds = new AtomicInteger();
        Context warmCtx = new ContextWrapper(app) {
            @Override public Context getApplicationContext() { return this; }
            @Override public boolean bindService(Intent s, ServiceConnection c, int f) { c.onServiceConnected(new ComponentName(app, RamblerOfflineInferenceService.class), server); return true; }
            @Override public void unbindService(ServiceConnection c) { warmUnbinds.incrementAndGet(); }
        };
        assertSame(server, client.ensureBound(warmCtx));
        RamblerOfflineVoiceController.onInputViewFinished();
        assertEquals(0, warmUnbinds.get());
        client.unbindIfIdle();
        assertEquals(1, warmUnbinds.get());
    }

    private static byte[] buildTarBz2Bytes(Map<String, byte[]> entries) throws IOException {
        ByteArrayOutputStream tar = new ByteArrayOutputStream();
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            byte[] pl = e.getValue(), hdr = new byte[512], nb = e.getKey().getBytes(StandardCharsets.UTF_8);
            System.arraycopy(nb, 0, hdr, 0, Math.min(nb.length, 100));
            putAscii(hdr, 100, "0000644\0"); putAscii(hdr, 108, "0000000\0"); putAscii(hdr, 116, "0000000\0");
            putAscii(hdr, 124, String.format(Locale.ROOT, "%011o\0", pl.length)); putAscii(hdr, 136, "00000000000\0");
            Arrays.fill(hdr, 148, 156, (byte) ' '); hdr[156] = '0'; putAscii(hdr, 257, "ustar\0"); putAscii(hdr, 263, "00");
            int sum = 0; for (byte b : hdr) sum += (b & 0xFF);
            putAscii(hdr, 148, String.format(Locale.ROOT, "%06o\0 ", sum));
            tar.write(hdr); tar.write(pl);
            int pad = (512 - (pl.length % 512)) % 512; if (pad > 0) tar.write(new byte[pad]);
        }
        tar.write(new byte[1024]);
        ByteArrayOutputStream bzOut = new ByteArrayOutputStream();
        try (BZip2OutputStream bz = new BZip2OutputStream(bzOut)) { bz.write(tar.toByteArray()); bz.finish(); }
        return bzOut.toByteArray();
    }

    private static void putAscii(byte[] dst, int off, String s) { byte[] b = s.getBytes(StandardCharsets.US_ASCII); System.arraycopy(b, 0, dst, off, b.length); }
    private static void assertField(Class<?> cls, String n, Class<?> t) throws Exception { assertEquals(cls.getSimpleName() + "." + n, t, cls.getDeclaredField(n).getType()); }
    private static void assertNativeMethod(Class<?> cls, String n, Class<?> rt, Class<?>... p) throws Exception {
        Method m = cls.getDeclaredMethod(n, p); assertTrue(Modifier.isNative(m.getModifiers())); assertEquals(rt, m.getReturnType());
    }
    private static void assertIse(Runnable a) { try { a.run(); fail("Expected ISE"); } catch (IllegalStateException e) { assertNotNull(e.getMessage()); } }
}
