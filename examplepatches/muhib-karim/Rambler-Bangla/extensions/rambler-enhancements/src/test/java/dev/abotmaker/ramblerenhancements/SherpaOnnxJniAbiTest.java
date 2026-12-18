package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.res.AssetManager;

import com.k2fsa.sherpa.onnx.FeatureConfig;
import com.k2fsa.sherpa.onnx.HomophoneReplacerConfig;
import com.k2fsa.sherpa.onnx.OfflineCanaryModelConfig;
import com.k2fsa.sherpa.onnx.OfflineCohereTranscribeModelConfig;
import com.k2fsa.sherpa.onnx.OfflineDolphinModelConfig;
import com.k2fsa.sherpa.onnx.OfflineFireRedAsrCtcModelConfig;
import com.k2fsa.sherpa.onnx.OfflineFireRedAsrModelConfig;
import com.k2fsa.sherpa.onnx.OfflineFunAsrNanoModelConfig;
import com.k2fsa.sherpa.onnx.OfflineMedAsrCtcModelConfig;
import com.k2fsa.sherpa.onnx.OfflineModelConfig;
import com.k2fsa.sherpa.onnx.OfflineMoonshineModelConfig;
import com.k2fsa.sherpa.onnx.OfflineNemoEncDecCtcModelConfig;
import com.k2fsa.sherpa.onnx.OfflineOmnilingualAsrCtcModelConfig;
import com.k2fsa.sherpa.onnx.OfflineParaformerModelConfig;
import com.k2fsa.sherpa.onnx.OfflineQwen3AsrModelConfig;
import com.k2fsa.sherpa.onnx.OfflineRecognizer;
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OfflineRecognizerResult;
import com.k2fsa.sherpa.onnx.OfflineSenseVoiceModelConfig;
import com.k2fsa.sherpa.onnx.OfflineStream;
import com.k2fsa.sherpa.onnx.OfflineTransducerModelConfig;
import com.k2fsa.sherpa.onnx.OfflineWenetCtcModelConfig;
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig;
import com.k2fsa.sherpa.onnx.OfflineZipformerCtcModelConfig;
import com.k2fsa.sherpa.onnx.QnnConfig;
import com.k2fsa.sherpa.onnx.SileroVadModelConfig;
import com.k2fsa.sherpa.onnx.SpeechSegment;
import com.k2fsa.sherpa.onnx.TenVadModelConfig;
import com.k2fsa.sherpa.onnx.Vad;
import com.k2fsa.sherpa.onnx.VadModelConfig;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Verifies pure-Java {@code com.k2fsa.sherpa.onnx} JNI ABI compatibility against
 * {@code libsherpa-onnx-jni.so} (v1.13.8) without loading native ARM64 binaries on JVM.
 */
public final class SherpaOnnxJniAbiTest {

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

    @Test
    public void offlineRecognizerConfigMatchesJniFieldNamesAndTypes() throws Exception {
        assertField(OfflineRecognizerConfig.class, "featConfig", FeatureConfig.class);
        assertField(OfflineRecognizerConfig.class, "modelConfig", OfflineModelConfig.class);
        assertField(OfflineRecognizerConfig.class, "hr", HomophoneReplacerConfig.class);
        assertField(OfflineRecognizerConfig.class, "decodingMethod", String.class);
        assertField(OfflineRecognizerConfig.class, "maxActivePaths", int.class);
        assertField(OfflineRecognizerConfig.class, "hotwordsFile", String.class);
        assertField(OfflineRecognizerConfig.class, "hotwordsScore", float.class);
        assertField(OfflineRecognizerConfig.class, "ruleFsts", String.class);
        assertField(OfflineRecognizerConfig.class, "ruleFars", String.class);
        assertField(OfflineRecognizerConfig.class, "blankPenalty", float.class);

        OfflineRecognizerConfig cfg = new OfflineRecognizerConfig();
        assertNotNull(cfg.getFeatConfig());
        assertNotNull(cfg.getModelConfig());
        assertNotNull(cfg.getHr());
        assertEquals("greedy_search", cfg.getDecodingMethod());
    }

    @Test
    public void offlineModelConfigAndSubConfigsMatchJniFieldNamesAndTypes() throws Exception {
        assertField(OfflineModelConfig.class, "transducer", OfflineTransducerModelConfig.class);
        assertField(OfflineModelConfig.class, "paraformer", OfflineParaformerModelConfig.class);
        assertField(OfflineModelConfig.class, "whisper", OfflineWhisperModelConfig.class);
        assertField(OfflineModelConfig.class, "fireRedAsr", OfflineFireRedAsrModelConfig.class);
        assertField(OfflineModelConfig.class, "moonshine", OfflineMoonshineModelConfig.class);
        assertField(OfflineModelConfig.class, "nemo", OfflineNemoEncDecCtcModelConfig.class);
        assertField(OfflineModelConfig.class, "senseVoice", OfflineSenseVoiceModelConfig.class);
        assertField(OfflineModelConfig.class, "dolphin", OfflineDolphinModelConfig.class);
        assertField(OfflineModelConfig.class, "zipformerCtc", OfflineZipformerCtcModelConfig.class);
        assertField(OfflineModelConfig.class, "wenetCtc", OfflineWenetCtcModelConfig.class);
        assertField(OfflineModelConfig.class, "omnilingual", OfflineOmnilingualAsrCtcModelConfig.class);
        assertField(OfflineModelConfig.class, "medasr", OfflineMedAsrCtcModelConfig.class);
        assertField(OfflineModelConfig.class, "funasrNano", OfflineFunAsrNanoModelConfig.class);
        assertField(OfflineModelConfig.class, "qwen3Asr", OfflineQwen3AsrModelConfig.class);
        assertField(OfflineModelConfig.class, "fireRedAsrCtc", OfflineFireRedAsrCtcModelConfig.class);
        assertField(OfflineModelConfig.class, "canary", OfflineCanaryModelConfig.class);
        assertField(OfflineModelConfig.class, "cohereTranscribe", OfflineCohereTranscribeModelConfig.class);
        assertField(OfflineModelConfig.class, "teleSpeech", String.class);
        assertField(OfflineModelConfig.class, "numThreads", int.class);
        assertField(OfflineModelConfig.class, "debug", boolean.class);
        assertField(OfflineModelConfig.class, "provider", String.class);
        assertField(OfflineModelConfig.class, "modelType", String.class);
        assertField(OfflineModelConfig.class, "tokens", String.class);
        assertField(OfflineModelConfig.class, "modelingUnit", String.class);
        assertField(OfflineModelConfig.class, "bpeVocab", String.class);

        assertField(FeatureConfig.class, "sampleRate", int.class);
        assertField(FeatureConfig.class, "featureDim", int.class);
        assertField(FeatureConfig.class, "dither", float.class);

        assertField(HomophoneReplacerConfig.class, "dictDir", String.class);
        assertField(HomophoneReplacerConfig.class, "lexicon", String.class);
        assertField(HomophoneReplacerConfig.class, "ruleFsts", String.class);

        assertField(QnnConfig.class, "backendLib", String.class);
        assertField(QnnConfig.class, "contextBinary", String.class);
        assertField(QnnConfig.class, "systemLib", String.class);

        assertField(OfflineTransducerModelConfig.class, "encoder", String.class);
        assertField(OfflineTransducerModelConfig.class, "decoder", String.class);
        assertField(OfflineTransducerModelConfig.class, "joiner", String.class);

        assertField(OfflineWhisperModelConfig.class, "encoder", String.class);
        assertField(OfflineWhisperModelConfig.class, "decoder", String.class);
        assertField(OfflineWhisperModelConfig.class, "language", String.class);
        assertField(OfflineWhisperModelConfig.class, "task", String.class);
        assertField(OfflineWhisperModelConfig.class, "tailPaddings", int.class);

        assertField(OfflineSenseVoiceModelConfig.class, "model", String.class);
        assertField(OfflineSenseVoiceModelConfig.class, "language", String.class);
        assertField(OfflineSenseVoiceModelConfig.class, "useInverseTextNormalization", boolean.class);

        assertField(OfflineNemoEncDecCtcModelConfig.class, "model", String.class);

        OfflineModelConfig mc = new OfflineModelConfig();
        mc.setTokens(null);
        mc.setProvider(null);
        assertEquals("", mc.getTokens());
        assertEquals("cpu", mc.getProvider());
    }

    @Test
    public void vadConfigsAndResultTypesMatchJniAbi() throws Exception {
        assertField(VadModelConfig.class, "sileroVadModelConfig", SileroVadModelConfig.class);
        assertField(VadModelConfig.class, "tenVadModelConfig", TenVadModelConfig.class);
        assertField(VadModelConfig.class, "sampleRate", int.class);
        assertField(VadModelConfig.class, "numThreads", int.class);
        assertField(VadModelConfig.class, "provider", String.class);
        assertField(VadModelConfig.class, "debug", boolean.class);

        assertField(SileroVadModelConfig.class, "model", String.class);
        assertField(SileroVadModelConfig.class, "threshold", float.class);
        assertField(SileroVadModelConfig.class, "minSilenceDuration", float.class);
        assertField(SileroVadModelConfig.class, "minSpeechDuration", float.class);
        assertField(SileroVadModelConfig.class, "windowSize", int.class);
        assertField(SileroVadModelConfig.class, "maxSpeechDuration", float.class);

        assertField(OfflineRecognizerResult.class, "text", String.class);
        assertField(OfflineRecognizerResult.class, "tokens", String[].class);
        assertField(OfflineRecognizerResult.class, "timestamps", float[].class);
        assertField(OfflineRecognizerResult.class, "lang", String.class);
        assertField(OfflineRecognizerResult.class, "emotion", String.class);
        assertField(OfflineRecognizerResult.class, "event", String.class);
        assertField(OfflineRecognizerResult.class, "durations", float[].class);

        assertField(SpeechSegment.class, "start", int.class);
        assertField(SpeechSegment.class, "samples", float[].class);

        OfflineRecognizerResult r = new OfflineRecognizerResult(null, null, null, null, null, null, null);
        assertEquals("", r.getText());
        assertEquals("", r.getLang());

        SpeechSegment seg = new SpeechSegment(42, null);
        assertEquals(42, seg.getStart());
        assertArrayEquals(new float[0], seg.getSamples(), 0.0f);
    }

    @Test
    public void nativeMethodSignaturesMatchSherpaOnnxJni() throws Exception {
        assertNativeMethod(OfflineRecognizer.class, "delete", void.class, long.class);
        assertNativeMethod(OfflineRecognizer.class, "createStream", long.class, long.class);
        assertNativeMethod(OfflineRecognizer.class, "createStreamWithHotwords", long.class, long.class, String.class);
        assertNativeMethod(OfflineRecognizer.class, "setConfig", void.class, long.class, OfflineRecognizerConfig.class);
        assertNativeMethod(OfflineRecognizer.class, "newFromAsset", long.class, AssetManager.class, OfflineRecognizerConfig.class);
        assertNativeMethod(OfflineRecognizer.class, "newFromFile", long.class, OfflineRecognizerConfig.class);
        assertNativeMethod(OfflineRecognizer.class, "decode", void.class, long.class, long.class);
        assertNativeMethod(OfflineRecognizer.class, "getResult", OfflineRecognizerResult.class, long.class);
        assertNativeMethod(OfflineRecognizer.class, "prependAdspLibraryPath", void.class, String.class);

        assertNativeMethod(OfflineStream.class, "delete", void.class, long.class);
        assertNativeMethod(OfflineStream.class, "acceptWaveform", void.class, long.class, float[].class, int.class);
        assertNativeMethod(OfflineStream.class, "setOption", void.class, long.class, String.class, String.class);
        assertNativeMethod(OfflineStream.class, "getOption", String.class, long.class, String.class);

        assertNativeMethod(Vad.class, "delete", void.class, long.class);
        assertNativeMethod(Vad.class, "newFromAsset", long.class, AssetManager.class, VadModelConfig.class);
        assertNativeMethod(Vad.class, "newFromFile", long.class, VadModelConfig.class);
        assertNativeMethod(Vad.class, "acceptWaveform", void.class, long.class, float[].class);
        assertNativeMethod(Vad.class, "compute", float.class, long.class, float[].class);
        assertNativeMethod(Vad.class, "empty", boolean.class, long.class);
        assertNativeMethod(Vad.class, "pop", void.class, long.class);
        assertNativeMethod(Vad.class, "clear", void.class, long.class);
        assertNativeMethod(Vad.class, "front", SpeechSegment.class, long.class);
        assertNativeMethod(Vad.class, "isSpeechDetected", boolean.class, long.class);
        assertNativeMethod(Vad.class, "reset", void.class, long.class);
        assertNativeMethod(Vad.class, "flush", void.class, long.class);
    }
}
