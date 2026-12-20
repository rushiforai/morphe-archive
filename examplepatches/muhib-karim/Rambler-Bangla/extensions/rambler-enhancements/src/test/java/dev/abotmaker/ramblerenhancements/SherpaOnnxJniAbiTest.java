package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.res.AssetManager;

import com.k2fsa.sherpa.onnx.*;

import org.junit.Test;

import java.lang.reflect.*;

public final class SherpaOnnxJniAbiTest {
    private static void assertField(Class<?> cls, String name, Class<?> exp) throws Exception {
        assertEquals(cls.getSimpleName() + "." + name, exp, cls.getDeclaredField(name).getType());
    }
    private static void assertNative(Class<?> cls, String name, Class<?> ret, Class<?>... params) throws Exception {
        Method m = cls.getDeclaredMethod(name, params);
        assertTrue(cls.getSimpleName() + "." + name, Modifier.isNative(m.getModifiers()));
        assertEquals(ret, m.getReturnType());
    }
    private static void assertFields(Object[][] spec) throws Exception {
        for (Object[] r : spec) assertField((Class<?>) r[0], (String) r[1], (Class<?>) r[2]);
    }

    @Test
    public void offlineRecognizerConfigMatchesJniFieldNamesAndTypes() throws Exception {
        assertFields(new Object[][]{
                {OfflineRecognizerConfig.class, "featConfig", FeatureConfig.class}, {OfflineRecognizerConfig.class, "modelConfig", OfflineModelConfig.class},
                {OfflineRecognizerConfig.class, "hr", HomophoneReplacerConfig.class}, {OfflineRecognizerConfig.class, "decodingMethod", String.class},
                {OfflineRecognizerConfig.class, "maxActivePaths", int.class}, {OfflineRecognizerConfig.class, "hotwordsFile", String.class},
                {OfflineRecognizerConfig.class, "hotwordsScore", float.class}, {OfflineRecognizerConfig.class, "ruleFsts", String.class},
                {OfflineRecognizerConfig.class, "ruleFars", String.class}, {OfflineRecognizerConfig.class, "blankPenalty", float.class}
        });
        OfflineRecognizerConfig cfg = new OfflineRecognizerConfig();
        assertNotNull(cfg.getFeatConfig()); assertNotNull(cfg.getModelConfig()); assertNotNull(cfg.getHr());
        assertEquals("greedy_search", cfg.getDecodingMethod());
    }

    @Test
    public void offlineModelConfigAndSubConfigsMatchJniFieldNamesAndTypes() throws Exception {
        assertFields(new Object[][]{
                {OfflineModelConfig.class, "transducer", OfflineTransducerModelConfig.class}, {OfflineModelConfig.class, "paraformer", OfflineParaformerModelConfig.class},
                {OfflineModelConfig.class, "whisper", OfflineWhisperModelConfig.class}, {OfflineModelConfig.class, "fireRedAsr", OfflineFireRedAsrModelConfig.class},
                {OfflineModelConfig.class, "moonshine", OfflineMoonshineModelConfig.class}, {OfflineModelConfig.class, "nemo", OfflineNemoEncDecCtcModelConfig.class},
                {OfflineModelConfig.class, "senseVoice", OfflineSenseVoiceModelConfig.class}, {OfflineModelConfig.class, "dolphin", OfflineDolphinModelConfig.class},
                {OfflineModelConfig.class, "zipformerCtc", OfflineZipformerCtcModelConfig.class}, {OfflineModelConfig.class, "wenetCtc", OfflineWenetCtcModelConfig.class},
                {OfflineModelConfig.class, "omnilingual", OfflineOmnilingualAsrCtcModelConfig.class}, {OfflineModelConfig.class, "medasr", OfflineMedAsrCtcModelConfig.class},
                {OfflineModelConfig.class, "funasrNano", OfflineFunAsrNanoModelConfig.class}, {OfflineModelConfig.class, "qwen3Asr", OfflineQwen3AsrModelConfig.class},
                {OfflineModelConfig.class, "fireRedAsrCtc", OfflineFireRedAsrCtcModelConfig.class}, {OfflineModelConfig.class, "canary", OfflineCanaryModelConfig.class},
                {OfflineModelConfig.class, "cohereTranscribe", OfflineCohereTranscribeModelConfig.class}, {OfflineModelConfig.class, "teleSpeech", String.class},
                {OfflineModelConfig.class, "numThreads", int.class}, {OfflineModelConfig.class, "debug", boolean.class},
                {OfflineModelConfig.class, "provider", String.class}, {OfflineModelConfig.class, "modelType", String.class},
                {OfflineModelConfig.class, "tokens", String.class}, {OfflineModelConfig.class, "modelingUnit", String.class}, {OfflineModelConfig.class, "bpeVocab", String.class},
                {FeatureConfig.class, "sampleRate", int.class}, {FeatureConfig.class, "featureDim", int.class}, {FeatureConfig.class, "dither", float.class},
                {HomophoneReplacerConfig.class, "dictDir", String.class}, {HomophoneReplacerConfig.class, "lexicon", String.class}, {HomophoneReplacerConfig.class, "ruleFsts", String.class},
                {QnnConfig.class, "backendLib", String.class}, {QnnConfig.class, "contextBinary", String.class}, {QnnConfig.class, "systemLib", String.class},
                {OfflineTransducerModelConfig.class, "encoder", String.class}, {OfflineTransducerModelConfig.class, "decoder", String.class}, {OfflineTransducerModelConfig.class, "joiner", String.class},
                {OfflineWhisperModelConfig.class, "encoder", String.class}, {OfflineWhisperModelConfig.class, "decoder", String.class},
                {OfflineWhisperModelConfig.class, "language", String.class}, {OfflineWhisperModelConfig.class, "task", String.class}, {OfflineWhisperModelConfig.class, "tailPaddings", int.class},
                {OfflineSenseVoiceModelConfig.class, "model", String.class}, {OfflineSenseVoiceModelConfig.class, "language", String.class}, {OfflineSenseVoiceModelConfig.class, "useInverseTextNormalization", boolean.class},
                {OfflineNemoEncDecCtcModelConfig.class, "model", String.class}
        });
        OfflineModelConfig mc = new OfflineModelConfig(); mc.setTokens(null); mc.setProvider(null);
        assertEquals("", mc.getTokens()); assertEquals("cpu", mc.getProvider());
    }

    @Test
    public void vadConfigsAndResultTypesMatchJniAbi() throws Exception {
        assertFields(new Object[][]{
                {VadModelConfig.class, "sileroVadModelConfig", SileroVadModelConfig.class}, {VadModelConfig.class, "tenVadModelConfig", TenVadModelConfig.class},
                {VadModelConfig.class, "sampleRate", int.class}, {VadModelConfig.class, "numThreads", int.class},
                {VadModelConfig.class, "provider", String.class}, {VadModelConfig.class, "debug", boolean.class},
                {SileroVadModelConfig.class, "model", String.class}, {SileroVadModelConfig.class, "threshold", float.class},
                {SileroVadModelConfig.class, "minSilenceDuration", float.class}, {SileroVadModelConfig.class, "minSpeechDuration", float.class},
                {SileroVadModelConfig.class, "windowSize", int.class}, {SileroVadModelConfig.class, "maxSpeechDuration", float.class},
                {OfflineRecognizerResult.class, "text", String.class}, {OfflineRecognizerResult.class, "tokens", String[].class},
                {OfflineRecognizerResult.class, "timestamps", float[].class}, {OfflineRecognizerResult.class, "lang", String.class},
                {OfflineRecognizerResult.class, "emotion", String.class}, {OfflineRecognizerResult.class, "event", String.class}, {OfflineRecognizerResult.class, "durations", float[].class},
                {SpeechSegment.class, "start", int.class}, {SpeechSegment.class, "samples", float[].class}
        });
        OfflineRecognizerResult r = new OfflineRecognizerResult(null, null, null, null, null, null, null);
        assertEquals("", r.getText()); assertEquals("", r.getLang());
        SpeechSegment seg = new SpeechSegment(42, null);
        assertEquals(42, seg.getStart()); assertArrayEquals(new float[0], seg.getSamples(), 0.0f);
    }

    @Test
    public void nativeMethodSignaturesMatchSherpaOnnxJni() throws Exception {
        Object[][] natives = {
                {OfflineRecognizer.class, "delete", void.class, new Class<?>[]{long.class}},
                {OfflineRecognizer.class, "createStream", long.class, new Class<?>[]{long.class}},
                {OfflineRecognizer.class, "createStreamWithHotwords", long.class, new Class<?>[]{long.class, String.class}},
                {OfflineRecognizer.class, "setConfig", void.class, new Class<?>[]{long.class, OfflineRecognizerConfig.class}},
                {OfflineRecognizer.class, "newFromAsset", long.class, new Class<?>[]{AssetManager.class, OfflineRecognizerConfig.class}},
                {OfflineRecognizer.class, "newFromFile", long.class, new Class<?>[]{OfflineRecognizerConfig.class}},
                {OfflineRecognizer.class, "decode", void.class, new Class<?>[]{long.class, long.class}},
                {OfflineRecognizer.class, "getResult", OfflineRecognizerResult.class, new Class<?>[]{long.class}},
                {OfflineRecognizer.class, "prependAdspLibraryPath", void.class, new Class<?>[]{String.class}},
                {OfflineStream.class, "delete", void.class, new Class<?>[]{long.class}},
                {OfflineStream.class, "acceptWaveform", void.class, new Class<?>[]{long.class, float[].class, int.class}},
                {OfflineStream.class, "setOption", void.class, new Class<?>[]{long.class, String.class, String.class}},
                {OfflineStream.class, "getOption", String.class, new Class<?>[]{long.class, String.class}},
                {Vad.class, "delete", void.class, new Class<?>[]{long.class}},
                {Vad.class, "newFromAsset", long.class, new Class<?>[]{AssetManager.class, VadModelConfig.class}},
                {Vad.class, "newFromFile", long.class, new Class<?>[]{VadModelConfig.class}},
                {Vad.class, "acceptWaveform", void.class, new Class<?>[]{long.class, float[].class}},
                {Vad.class, "compute", float.class, new Class<?>[]{long.class, float[].class}},
                {Vad.class, "empty", boolean.class, new Class<?>[]{long.class}},
                {Vad.class, "pop", void.class, new Class<?>[]{long.class}},
                {Vad.class, "clear", void.class, new Class<?>[]{long.class}},
                {Vad.class, "front", SpeechSegment.class, new Class<?>[]{long.class}},
                {Vad.class, "isSpeechDetected", boolean.class, new Class<?>[]{long.class}},
                {Vad.class, "reset", void.class, new Class<?>[]{long.class}},
                {Vad.class, "flush", void.class, new Class<?>[]{long.class}}
        };
        for (Object[] n : natives) assertNative((Class<?>) n[0], (String) n[1], (Class<?>) n[2], (Class<?>[]) n[3]);
    }
}
