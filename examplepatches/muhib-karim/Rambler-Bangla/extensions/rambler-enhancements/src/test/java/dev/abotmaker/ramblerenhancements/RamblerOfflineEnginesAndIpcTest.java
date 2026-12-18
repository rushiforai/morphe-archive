package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.AssetManager;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;

import com.k2fsa.sherpa.onnx.EndpointConfig;
import com.k2fsa.sherpa.onnx.EndpointRule;
import com.k2fsa.sherpa.onnx.FeatureConfig;
import com.k2fsa.sherpa.onnx.HomophoneReplacerConfig;
import com.k2fsa.sherpa.onnx.OfflineStream;
import com.k2fsa.sherpa.onnx.OnlineCtcFstDecoderConfig;
import com.k2fsa.sherpa.onnx.OnlineLMConfig;
import com.k2fsa.sherpa.onnx.OnlineModelConfig;
import com.k2fsa.sherpa.onnx.OnlineNeMoCtcModelConfig;
import com.k2fsa.sherpa.onnx.OnlineParaformerModelConfig;
import com.k2fsa.sherpa.onnx.OnlineRecognizer;
import com.k2fsa.sherpa.onnx.OnlineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OnlineRecognizerResult;
import com.k2fsa.sherpa.onnx.OnlineStream;
import com.k2fsa.sherpa.onnx.OnlineToneCtcModelConfig;
import com.k2fsa.sherpa.onnx.OnlineTransducerModelConfig;
import com.k2fsa.sherpa.onnx.OnlineZipformer2CtcModelConfig;
import com.k2fsa.sherpa.onnx.QnnConfig;

import org.itadaki.bzip2.BZip2OutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPOutputStream;

/**
 * Comprehensive tests for PR 2 online Sherpa ABI, Hex Whisper guards, Shobdo KN3-LM rescoring,
 * catalog routing, nested tar extraction, VAD snapshot ordering, and IPC abort/vocab contracts.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOfflineEnginesAndIpcTest {
    @Rule
    public final TemporaryFolder tmp = new TemporaryFolder();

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
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p :
                RamblerOfflineModelCatalog.getAllOfflinePacks()) {
            RamblerDirectAsrModelManager.deletePack(app, p.id);
        }
    }

    @Test
    public void sherpaOnlineWrapperAbiAndZeroPtrGuardsMatchJniContract() throws Exception {
        assertField(OnlineRecognizer.class, "config", OnlineRecognizerConfig.class);
        assertField(OnlineRecognizer.class, "ptr", long.class);

        assertField(OnlineRecognizerConfig.class, "featConfig", FeatureConfig.class);
        assertField(OnlineRecognizerConfig.class, "modelConfig", OnlineModelConfig.class);
        assertField(OnlineRecognizerConfig.class, "lmConfig", OnlineLMConfig.class);
        assertField(OnlineRecognizerConfig.class, "ctcFstDecoderConfig", OnlineCtcFstDecoderConfig.class);
        assertField(OnlineRecognizerConfig.class, "hr", HomophoneReplacerConfig.class);
        assertField(OnlineRecognizerConfig.class, "endpointConfig", EndpointConfig.class);
        assertField(OnlineRecognizerConfig.class, "enableEndpoint", boolean.class);
        assertField(OnlineRecognizerConfig.class, "decodingMethod", String.class);
        assertField(OnlineRecognizerConfig.class, "maxActivePaths", int.class);
        assertField(OnlineRecognizerConfig.class, "hotwordsFile", String.class);
        assertField(OnlineRecognizerConfig.class, "hotwordsScore", float.class);
        assertField(OnlineRecognizerConfig.class, "ruleFsts", String.class);
        assertField(OnlineRecognizerConfig.class, "ruleFars", String.class);
        assertField(OnlineRecognizerConfig.class, "blankPenalty", float.class);

        assertField(OnlineModelConfig.class, "transducer", OnlineTransducerModelConfig.class);
        assertField(OnlineModelConfig.class, "paraformer", OnlineParaformerModelConfig.class);
        assertField(OnlineModelConfig.class, "zipformer2Ctc", OnlineZipformer2CtcModelConfig.class);
        assertField(OnlineModelConfig.class, "neMoCtc", OnlineNeMoCtcModelConfig.class);
        assertField(OnlineModelConfig.class, "toneCtc", OnlineToneCtcModelConfig.class);
        assertField(OnlineModelConfig.class, "tokens", String.class);
        assertField(OnlineModelConfig.class, "numThreads", int.class);
        assertField(OnlineModelConfig.class, "debug", boolean.class);
        assertField(OnlineModelConfig.class, "provider", String.class);
        assertField(OnlineModelConfig.class, "modelType", String.class);
        assertField(OnlineModelConfig.class, "modelingUnit", String.class);
        assertField(OnlineModelConfig.class, "bpeVocab", String.class);

        assertField(OnlineTransducerModelConfig.class, "encoder", String.class);
        assertField(OnlineTransducerModelConfig.class, "decoder", String.class);
        assertField(OnlineTransducerModelConfig.class, "joiner", String.class);
        assertField(OnlineTransducerModelConfig.class, "qnnConfig", QnnConfig.class);

        assertField(OnlineStream.class, "ptr", long.class);
        assertField(OnlineRecognizerResult.class, "text", String.class);
        assertField(OnlineRecognizerResult.class, "tokens", String[].class);
        assertField(OnlineRecognizerResult.class, "timestamps", float[].class);
        assertField(OnlineRecognizerResult.class, "ysProbs", float[].class);

        assertField(OnlineParaformerModelConfig.class, "encoder", String.class);
        assertField(OnlineParaformerModelConfig.class, "decoder", String.class);
        assertField(OnlineZipformer2CtcModelConfig.class, "model", String.class);
        assertField(OnlineNeMoCtcModelConfig.class, "model", String.class);
        assertField(OnlineToneCtcModelConfig.class, "model", String.class);
        assertField(OnlineLMConfig.class, "model", String.class);
        assertField(OnlineLMConfig.class, "scale", float.class);
        assertField(OnlineCtcFstDecoderConfig.class, "graph", String.class);
        assertField(OnlineCtcFstDecoderConfig.class, "maxActive", int.class);
        assertField(EndpointConfig.class, "rule1", EndpointRule.class);
        assertField(EndpointConfig.class, "rule2", EndpointRule.class);
        assertField(EndpointConfig.class, "rule3", EndpointRule.class);
        assertField(EndpointRule.class, "mustContainNonSilence", boolean.class);
        assertField(EndpointRule.class, "minTrailingSilence", float.class);
        assertField(EndpointRule.class, "minUtteranceLength", float.class);

        assertNativeMethod(OnlineRecognizer.class, "delete", void.class, long.class);
        assertNativeMethod(OnlineRecognizer.class, "newFromAsset", long.class,
                AssetManager.class, OnlineRecognizerConfig.class);
        assertNativeMethod(OnlineRecognizer.class, "newFromFile", long.class, OnlineRecognizerConfig.class);
        assertNativeMethod(OnlineRecognizer.class, "createStream", long.class, long.class, String.class);
        assertNativeMethod(OnlineRecognizer.class, "reset", void.class, long.class, long.class);
        assertNativeMethod(OnlineRecognizer.class, "decode", void.class, long.class, long.class);
        assertNativeMethod(OnlineRecognizer.class, "isEndpoint", boolean.class, long.class, long.class);
        assertNativeMethod(OnlineRecognizer.class, "isReady", boolean.class, long.class, long.class);
        assertNativeMethod(OnlineRecognizer.class, "getResult", OnlineRecognizerResult.class, long.class, long.class);
        assertNativeMethod(OnlineRecognizer.class, "prependAdspLibraryPath", void.class, String.class);

        assertNativeMethod(OnlineStream.class, "acceptWaveform", void.class, long.class, float[].class, int.class);
        assertNativeMethod(OnlineStream.class, "inputFinished", void.class, long.class);
        assertNativeMethod(OnlineStream.class, "setOption", void.class, long.class, String.class, String.class);
        assertNativeMethod(OnlineStream.class, "getOption", String.class, long.class, String.class);
        assertNativeMethod(OnlineStream.class, "delete", void.class, long.class);

        OfflineStream zeroOffline = new OfflineStream(0L);
        assertThrowsIllegalState(() -> zeroOffline.acceptWaveform(new float[16], 16000));
        assertThrowsIllegalState(() -> zeroOffline.setOption("k", "v"));
        assertThrowsIllegalState(() -> zeroOffline.getOption("k"));
        zeroOffline.release();

        OnlineStream zeroOnline = new OnlineStream();
        assertThrowsIllegalState(() -> zeroOnline.acceptWaveform(new float[16], 16000));
        assertThrowsIllegalState(() -> zeroOnline.setOption("k", "v"));
        assertThrowsIllegalState(() -> zeroOnline.getOption("k"));
        assertThrowsIllegalState(zeroOnline::inputFinished);
        zeroOnline.release();

        OnlineRecognizer rec = OnlineRecognizer.createUninitializedForTesting();
        assertThrowsIllegalState(rec::createStream);
        assertThrowsIllegalState(() -> rec.createStream("hotword"));
        assertThrowsIllegalState(() -> rec.reset(zeroOnline));
        assertThrowsIllegalState(() -> rec.decode(zeroOnline));
        assertThrowsIllegalState(() -> rec.isEndpoint(zeroOnline));
        assertThrowsIllegalState(() -> rec.isReady(zeroOnline));
        assertThrowsIllegalState(() -> rec.getResult(zeroOnline));
        rec.release();
    }

    @Test
    public void hexWhisperJniAbiLanguageAllowlistAndHallucinationGuardWorkCleanly() throws Exception {
        assertNativeMethod(RamblerHexWhisperNative.class, "load", long.class, AssetManager.class, String.class);
        assertNativeMethod(RamblerHexWhisperNative.class, "free", void.class, long.class);
        assertNativeMethod(RamblerHexWhisperNative.class, "abort", void.class, long.class);
        assertNativeMethod(RamblerHexWhisperNative.class, "usableCores", long.class, long.class, int.class);
        assertNativeMethod(RamblerHexWhisperNative.class, "poolCores", long.class, long.class);
        assertNativeMethod(RamblerHexWhisperNative.class, "threadPool", boolean.class, long.class, int.class, long.class);
        assertNativeMethod(RamblerHexWhisperNative.class, "timings", long[].class);
        assertNativeMethod(RamblerHexWhisperNative.class, "library", String.class);
        assertNativeMethod(RamblerHexWhisperNative.class, "language", long[].class);
        assertNativeMethod(RamblerHexWhisperNative.class, "decode", byte[].class,
                long.class, boolean.class, short[].class, int.class, int.class,
                String.class, boolean.class, String.class, long.class);

        assertEquals(99, RamblerHexWhisperEngine.WHISPER_LANGUAGES.size());
        assertEquals("bn", RamblerHexWhisperEngine.normalizeWhisperLanguage("bn-BD"));
        assertEquals("en", RamblerHexWhisperEngine.normalizeWhisperLanguage("en_US"));
        assertEquals("he", RamblerHexWhisperEngine.normalizeWhisperLanguage("iw"));
        assertEquals("haw", RamblerHexWhisperEngine.normalizeWhisperLanguage("HAW"));
        assertEquals("auto", RamblerHexWhisperEngine.normalizeWhisperLanguage("unknown-lang"));
        assertEquals("auto", RamblerHexWhisperEngine.normalizeWhisperLanguage("bn;rm -rf"));
        assertEquals("auto", RamblerHexWhisperEngine.normalizeWhisperLanguage(""));
        assertEquals("auto", RamblerHexWhisperEngine.normalizeWhisperLanguage(null));

        short[] silence = new short[3200];
        float[] silStats = RamblerHexWhisperEngine.computeRmsAndPeak(silence, silence.length);
        assertTrue(silStats[0] < RamblerHexWhisperEngine.MIN_SPEECH_RMS);
        assertTrue(silStats[1] < RamblerHexWhisperEngine.MIN_SPEECH_PEAK);

        short[] speech = new short[3200];
        Arrays.fill(speech, (short) 4000);
        float[] spStats = RamblerHexWhisperEngine.computeRmsAndPeak(speech, speech.length);
        assertTrue(spStats[0] > RamblerHexWhisperEngine.MIN_SPEECH_RMS);
        assertTrue(spStats[1] > RamblerHexWhisperEngine.MIN_SPEECH_PEAK);

        assertEquals("", RamblerHexWhisperEngine.filterHallucinations("[BLANK_AUDIO]", 0.03f, true));
        assertEquals("", RamblerHexWhisperEngine.filterHallucinations("[MUSIC] (noise) *cough*", 0.05f, true));
        assertEquals("", RamblerHexWhisperEngine.filterHallucinations("...।", 0.05f, true));
        assertEquals("", RamblerHexWhisperEngine.filterHallucinations("you", 0.006f, false));
        assertEquals("", RamblerHexWhisperEngine.filterHallucinations("Thank you.", 0.009f, false));
        assertEquals("", RamblerHexWhisperEngine.filterHallucinations("Thanks for watching!", 0.008f, true));
        assertEquals("", RamblerHexWhisperEngine.filterHallucinations("MBC", 0.010f, false));
        assertEquals("Thank you.", RamblerHexWhisperEngine.filterHallucinations("Thank you.", 0.06f, true));
        assertEquals("Hello world.",
                RamblerHexWhisperEngine.filterHallucinations("Hello [MUSIC] world. (background noise)", 0.05f, true));
        assertEquals("আমি বাসায় যাচ্ছি।",
                RamblerHexWhisperEngine.filterHallucinations("আমি বাসায\u09BC যাচ্ছি।", 0.05f, true));

        assertFalse(RamblerOfflineNativeLoader.ensureHexSpeechLoaded(app));
    }

    @Test
    public void shobdoKnLmRescoresCtcNbestAndFallsBackToGreedyWhenAbsent() throws Exception {
        String knJson = "{"
                + "\"schema_version\":2,"
                + "\"v\":[\"<s>\",\"</s>\",\"\u0986\u09ae\u09bf\",\"\u09ac\u09be\u09b8\u09be\u09df\",\"\u09ac\u09be\u09b8\u09be\u0987\",\"\u09af\u09be\u099a\u09cd\u099b\u09bf\"],"
                + "\"u\":[[2,-1.2],[3,-1.5],[4,-5.0],[5,-1.3]],"
                + "\"b\":["
                + "  [0,[[2,-0.3]],-0.4],"
                + "  [2,[[3,-0.4],[4,-4.5]],-0.5],"
                + "  [3,[[5,-0.3]],-0.3]"
                + "],"
                + "\"t\":["
                + "  [2,3,[[5,-0.2]],-0.2]"
                + "],"
                + "\"c\":{"
                + "  \"u\":{\"\u0986\":-1.8,\"\u09ae\":-1.9,\"\u09bf\":-1.5,\"^\":-1.0,\"$\":-1.0},"
                + "  \"n2\":{\"^\":{\"\u0986\":-0.8},\"\u0986\":{\"\u09ae\":-0.9}},"
                + "  \"n3\":{\"^^\":{\"\u0986\":-0.7}},"
                + "  \"n4\":{\"^^^\":{\"\u0986\":-0.6}},"
                + "  \"bo2\":{\"^\":-0.3},\"bo3\":{\"^^\":-0.2},\"bo4\":{\"^^^\":-0.1},"
                + "  \"unk\":-7.5,\"ref\":-2.2"
                + "},"
                + "\"unk\":-11.5,\"tail\":-9.5,\"ceil\":-7.0,\"slope\":2.5,\"cw\":0.7"
                + "}";

        byte[] gzBytes;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(baos)) {
            gz.write(knJson.getBytes(StandardCharsets.UTF_8));
        }
        gzBytes = baos.toByteArray();

        RamblerShobdoKnLm lm = RamblerShobdoKnLm.fromGzipBytes(gzBytes);
        assertEquals(4, lm.vocabSize);
        assertEquals(4, lm.bigramCount);
        assertEquals(1, lm.trigramCount);
        assertTrue(lm.containsWord("\u0986\u09ae\u09bf"));
        assertTrue(lm.containsWord("\u09ac\u09be\u09b8\u09be\u09df"));

        double goodScore = lm.score("\u0986\u09ae\u09bf \u09ac\u09be\u09b8\u09be\u09df \u09af\u09be\u099a\u09cd\u099b\u09bf");
        double badScore = lm.score("\u0986\u09ae\u09bf \u09ac\u09be\u09b8\u09be\u0987 \u09af\u09be\u099a\u09cd\u099b\u09bf");
        assertTrue("Expected natural Bangla trigram to outscore typo", goodScore > badScore);

        assertEquals(0.0, RamblerShobdoKnLm.banglaOrthographyPenaltyPerChar("\u09ac\u09be\u09b8\u09be\u09df"), 1e-6);
        assertTrue(RamblerShobdoKnLm.banglaOrthographyPenaltyPerChar("\u0995\u09cd\u09cd\u09b0") < -0.5);
        assertTrue(RamblerShobdoKnLm.banglaOrthographyPenaltyPerChar("\u09be\u0995") < -0.5);

        // Two nearly tied CTC acoustic hypotheses where KN3-LM breaks tie toward valid grammar
        List<String> pieces = Arrays.asList(
                "<blank>",
                "\u2581\u0986\u09ae\u09bf",
                "\u2581\u09ac\u09be\u09b8\u09be\u09df",
                "\u2581\u09ac\u09be\u09b8\u09be\u0987",
                "\u2581\u09af\u09be\u099a\u09cd\u099b\u09bf");
        float[][] logProbs = new float[][] {
                {-9f, -0.1f, -9f, -9f, -9f},
                {-9f, -9f, -0.60f, -0.55f, -9f},
                {-9f, -9f, -9f, -9f, -0.1f},
        };
        assertEquals("\u0986\u09ae\u09bf \u09ac\u09be\u09b8\u09be\u0987 \u09af\u09be\u099a\u09cd\u099b\u09bf",
                RamblerShobdoEarEngine.ctcBeamWithKnLmDecode(logProbs, pieces, 8, 0, null));
        assertEquals("\u0986\u09ae\u09bf \u09ac\u09be\u09b8\u09be\u09df \u09af\u09be\u099a\u09cd\u099b\u09bf",
                RamblerShobdoEarEngine.ctcBeamWithKnLmDecode(logProbs, pieces, 8, 0, lm));
    }

    @Test
    public void catalogRoutingNestedTarExtractionAndVadSnapshotOrderingWorkCleanly() throws Exception {
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> visible =
                RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks();
        assertEquals(6, visible.size());
        assertEquals(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, visible.get(0).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, visible.get(1).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST, visible.get(2).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY, visible.get(3).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_BASE, visible.get(4).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL, visible.get(5).id);

        for (RamblerDirectAsrModelManager.ModelPackDescriptor p :
                RamblerOfflineModelCatalog.getAllOfflinePacks()) {
            assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(p.downloadUrl));
            assertTrue(p.hasValidSha256());
        }

        // Nested tar.bz2 extraction flattening for Zipformer BN (two nested subdir levels)
        File tarBz2 = tmp.newFile("nested-zipformer.tar.bz2");
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("sherpa-zipformer-bn/am/encoder.onnx", "ENC".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-zipformer-bn/am/decoder.onnx", "DEC".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-zipformer-bn/am/joiner.onnx", "JOIN".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-zipformer-bn/lang/tokens.txt", "0 <blk>\n".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-zipformer-bn/extra/fp32.onnx", "IGNORED".getBytes(StandardCharsets.UTF_8));
        byte[] tarBytes = buildTarBz2Bytes(entries);
        try (FileOutputStream fos = new FileOutputStream(tarBz2)) {
            fos.write(tarBytes);
        }
        String tarSha = RamblerDirectAsrModelManager.sha256Hex(tarBytes);

        RamblerDirectAsrModelManager.ModelPackDescriptor zipformerTestPack =
                new RamblerDirectAsrModelManager.ModelPackDescriptor(
                        RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN,
                        "Zipformer Test",
                        RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_ONLINE_TRANSDUCER,
                        tarBytes.length,
                        "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/zipformer-test.tar.bz2",
                        tarSha,
                        Arrays.asList("encoder.onnx", "decoder.onnx", "joiner.onnx", "tokens.txt"),
                        "Test");

        byte[] vadBytes = "VAD-MODEL".getBytes(StandardCharsets.UTF_8);
        RamblerDirectAsrModelManager.ModelPackDescriptor testVadPack =
                new RamblerDirectAsrModelManager.ModelPackDescriptor(
                        RamblerOfflineModelCatalog.PACK_SILERO_VAD,
                        "Silero VAD Test",
                        RamblerOfflineModelCatalog.ENGINE_TYPE_VAD,
                        vadBytes.length,
                        "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/silero_vad.int8.onnx",
                        RamblerDirectAsrModelManager.sha256Hex(vadBytes),
                        Collections.singletonList("silero_vad.int8.onnx"),
                        "VAD");

        List<RamblerDirectAsrModelManager.DownloadProgressSnapshot> snapshots = new ArrayList<>();
        RamblerDirectAsrModelManager.ProgressListener listener = snapshots::add;
        RamblerDirectAsrModelManager.addProgressListener(listener);
        try {
            RamblerDirectAsrModelManager.setAvailableStorageBytesOverrideForTesting(512L * 1024L * 1024L);
            RamblerDirectAsrModelManager.setCompanionVadPackOverrideForTesting(testVadPack);
            RamblerDirectAsrModelManager.setStreamOpenerForTesting((url, cancel) -> {
                byte[] payload = url.contains("silero_vad") ? vadBytes : tarBytes;
                return new RamblerDirectAsrModelManager.OpenedStream(
                        new ByteArrayInputStream(payload), payload.length, url, null);
            });
            File installedDir = RamblerDirectAsrModelManager.downloadAndVerifySync(
                    app, zipformerTestPack, new AtomicBoolean(false));
            assertTrue(new File(installedDir, "encoder.onnx").isFile());
            assertTrue(new File(installedDir, "tokens.txt").isFile());
            assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN));
            assertTrue(RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_SILERO_VAD));

            RamblerDirectAsrModelManager.DownloadProgressSnapshot finalSnap =
                    RamblerDirectAsrModelManager.getProgressSnapshot();
            assertNotNull(finalSnap);
            assertEquals(RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, finalSnap.packId);
            assertTrue(finalSnap.completed);
            assertEquals(100, finalSnap.percent);
            for (RamblerDirectAsrModelManager.DownloadProgressSnapshot s : snapshots) {
                assertFalse("Companion Silero VAD must never clobber ASR progress snapshots",
                        RamblerOfflineModelCatalog.PACK_SILERO_VAD.equals(s.packId));
            }
        } finally {
            RamblerDirectAsrModelManager.removeProgressListener(listener);
        }

        // Auto routing resolves installed Zipformer BN for Bangla, Parakeet for English
        RamblerDirectAsrModelManager.ModelPackDescriptor bnResolved =
                RamblerOfflineModelCatalog.resolveInstalledPackFor(app, HexOfflineSettings.ENGINE_AUTO, "bn");
        assertNotNull(bnResolved);
        assertEquals(RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, bnResolved.id);

        // Cancel race: cancelling mid-download leaves no installed files and keeps cancelled snapshot
        AtomicBoolean cancelFlag = new AtomicBoolean(false);
        byte[] dummyBin = new byte[4096];
        RamblerDirectAsrModelManager.ModelPackDescriptor cancelPack =
                new RamblerDirectAsrModelManager.ModelPackDescriptor(
                        "cancel-race-pack",
                        "Cancel Race Test",
                        RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_WHISPER,
                        dummyBin.length,
                        "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny-q5_1.bin",
                        RamblerDirectAsrModelManager.sha256Hex(dummyBin),
                        Collections.singletonList("ggml-tiny-q5_1.bin"),
                        "Cancel test");
        RamblerDirectAsrModelManager.setStreamOpenerForTesting((url, flag) -> {
            flag.set(true);
            RamblerDirectAsrModelManager.cancelDownload(flag);
            return new RamblerDirectAsrModelManager.OpenedStream(
                    new ByteArrayInputStream(dummyBin), dummyBin.length, url, null);
        });
        try {
            RamblerDirectAsrModelManager.downloadAndVerifySync(app, cancelPack, cancelFlag);
            fail("Expected IOException when download cancelled mid-stream");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("Cancelled"));
        }
        assertFalse(RamblerDirectAsrModelManager.isPackInstalled(app, cancelPack));
    }

    @Test
    public void ipcVocabPromptAbortBindLatchTimeoutAndServiceCleanupWorkCleanly() throws Exception {
        AtomicReference<String> seenPrompt = new AtomicReference<>();
        AtomicInteger abortCount = new AtomicInteger(0);
        Binder server = RamblerOfflineIpc.createServerBinder(new RamblerOfflineIpc.ServiceHandler() {
            @Override public String onPing() { return "{\"ok\":true}"; }
            @Override public void onBeginAudio(String sessionId) {}
            @Override public void onAppendAudio(String sessionId, byte[] pcm16Le) {}
            @Override public String onTranscribe(String s, String p, String l, boolean pa, boolean v) {
                return "legacy";
            }
            @Override public String onTranscribe(
                    String s, String p, String l, boolean pa, boolean v, String vocabPrompt) {
                seenPrompt.set(vocabPrompt);
                return "prompt=" + vocabPrompt;
            }
            @Override public void onEndAudio(String sessionId) {}
            @Override public void onUnloadIdle() {}
            @Override public String onTranslateOffline(String p, String t, String s, String d) { return ""; }
            @Override public void onAbort() { abortCount.incrementAndGet(); }
        });

        assertEquals("prompt=Dhaka, Rambler",
                RamblerOfflineIpc.transcribe(server, "s1", "hex-whisper", "bn", false, true, "Dhaka, Rambler"));
        assertEquals("Dhaka, Rambler", seenPrompt.get());

        // Legacy 5-field TX_TRANSCRIBE parcel without trailing vocabPrompt remains backward compatible
        Parcel legacyData = Parcel.obtain();
        Parcel legacyReply = Parcel.obtain();
        try {
            legacyData.writeInterfaceToken(RamblerOfflineIpc.DESCRIPTOR);
            legacyData.writeString("s1");
            legacyData.writeString("shobdo");
            legacyData.writeString("bn");
            legacyData.writeInt(0);
            legacyData.writeInt(1);
            server.transact(RamblerOfflineIpc.TX_TRANSCRIBE, legacyData, legacyReply, 0);
            legacyReply.readException();
            assertEquals("prompt=", legacyReply.readString());
        } finally {
            legacyReply.recycle();
            legacyData.recycle();
        }

        RamblerOfflineIpc.abort(server);
        assertEquals(1, abortCount.get());

        // Service onUnbind clears buffered audio and increments abortEpoch
        RamblerOfflineInferenceService service =
                Robolectric.buildService(RamblerOfflineInferenceService.class).create().get();
        IBinder svcBinder = service.onBind(new Intent());
        RamblerOfflineIpc.beginAudio(svcBinder, "orphan-session");
        RamblerOfflineIpc.appendAudioShorts(svcBinder, "orphan-session", new short[] {100, 200}, 0, 2);
        assertEquals(1, service.getActiveAudioSessionCountForTesting());
        long epochBefore = service.getAbortEpochForTesting();
        service.onUnbind(new Intent());
        assertEquals(0, service.getActiveAudioSessionCountForTesting());
        assertTrue(service.getAbortEpochForTesting() > epochBefore);
        service.onDestroy();

        // BackendClient vocab prompt & unbindIfIdle / resetBinding latch release
        HexVocabularyStore.addWord(app, "BanglaTalk");
        HexVocabularyStore.addWord(app, "Chattogram");
        String prompt = RamblerOfflineVoiceBackendClient.buildVocabPrompt(app);
        assertTrue(prompt.contains("BanglaTalk"));
        assertTrue(prompt.contains("Chattogram"));

        RamblerOfflineVoiceBackendClient client = RamblerOfflineVoiceBackendClient.getInstance();
        AtomicInteger unbinds = new AtomicInteger(0);
        CountDownLatch boundReturned = new CountDownLatch(1);
        Context slowBindCtx = new ContextWrapper(app) {
            @Override public Context getApplicationContext() { return this; }
            @Override public boolean bindService(Intent s, ServiceConnection c, int f) {
                boundReturned.countDown();
                return true;
            }
            @Override public void unbindService(ServiceConnection c) { unbinds.incrementAndGet(); }
        };
        Thread waiter = new Thread(() -> client.ensureBound(slowBindCtx), "test-bind-waiter");
        waiter.start();
        assertTrue(boundReturned.await(1_000L, TimeUnit.MILLISECONDS));
        Thread.sleep(30L);
        client.unbindIfIdle();
        waiter.join(1_000L);
        assertFalse("unbindIfIdle must unblock any waiting bindLatch immediately", waiter.isAlive());
        assertTrue(unbinds.get() >= 1);
    }

    private static byte[] buildTarBz2Bytes(Map<String, byte[]> entries) throws IOException {
        ByteArrayOutputStream tar = new ByteArrayOutputStream();
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            byte[] payload = e.getValue();
            byte[] hdr = new byte[512];
            byte[] nameBytes = e.getKey().getBytes(StandardCharsets.UTF_8);
            System.arraycopy(nameBytes, 0, hdr, 0, Math.min(nameBytes.length, 100));
            putAscii(hdr, 100, "0000644\0");
            putAscii(hdr, 108, "0000000\0");
            putAscii(hdr, 116, "0000000\0");
            putAscii(hdr, 124, String.format(Locale.ROOT, "%011o\0", payload.length));
            putAscii(hdr, 136, "00000000000\0");
            Arrays.fill(hdr, 148, 156, (byte) ' ');
            hdr[156] = '0';
            putAscii(hdr, 257, "ustar\0");
            putAscii(hdr, 263, "00");
            int sum = 0;
            for (byte b : hdr) sum += (b & 0xFF);
            putAscii(hdr, 148, String.format(Locale.ROOT, "%06o\0 ", sum));
            tar.write(hdr);
            tar.write(payload);
            int pad = (512 - (payload.length % 512)) % 512;
            if (pad > 0) tar.write(new byte[pad]);
        }
        tar.write(new byte[1024]);
        ByteArrayOutputStream bzOut = new ByteArrayOutputStream();
        try (BZip2OutputStream bz = new BZip2OutputStream(bzOut)) {
            bz.write(tar.toByteArray());
            bz.finish();
        }
        return bzOut.toByteArray();
    }

    private static void putAscii(byte[] dst, int off, String s) {
        byte[] b = s.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(b, 0, dst, off, b.length);
    }

    private static void assertField(Class<?> cls, String name, Class<?> expectedType) throws Exception {
        Field f = cls.getDeclaredField(name);
        assertEquals(cls.getSimpleName() + "." + name + " type mismatch", expectedType, f.getType());
    }

    private static void assertNativeMethod(
            Class<?> cls, String name, Class<?> returnType, Class<?>... params) throws Exception {
        Method m = cls.getDeclaredMethod(name, params);
        assertTrue(cls.getSimpleName() + "." + name + " must be native", Modifier.isNative(m.getModifiers()));
        assertEquals(cls.getSimpleName() + "." + name + " return type", returnType, m.getReturnType());
    }

    private static void assertThrowsIllegalState(Runnable action) {
        try {
            action.run();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
            assertNotNull(expected.getMessage());
        }
    }
}
