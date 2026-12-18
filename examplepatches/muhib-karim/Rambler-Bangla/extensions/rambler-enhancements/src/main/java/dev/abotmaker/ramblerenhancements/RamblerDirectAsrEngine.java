/*
 * Tier 4 direct audio capture utilities & cloud/on-device Bangladeshi speech-to-text engine.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.util.Base64;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Tier 4 Direct Bangladeshi Audio ASR engine: PCM16-to-WAV encoding, RMS metering,
 * Gemini inline audio, OpenAI/Groq Whisper multipart, and on-device Sherpa-ONNX bridge.
 */
public final class RamblerDirectAsrEngine {
    private static final String TAG = "RamblerDirectAsr";

    public static final int SAMPLE_RATE_HZ = 16000;
    public static final int CHANNELS_MONO = 1;
    public static final int BITS_PER_SAMPLE = 16;
    public static final int WAV_HEADER_BYTES = 44;

    public static final String MODE_GEMINI_AUDIO = "gemini_audio";
    public static final String MODE_WHISPER_API = "whisper_api";
    public static final String MODE_ON_DEVICE_SHERPA = "on_device_sherpa";

    public static final String DEFAULT_GEMINI_AUDIO_MODEL = "gemini-2.5-flash";
    public static final String DEFAULT_WHISPER_MODEL = "whisper-large-v3-turbo";
    public static final String DEFAULT_WHISPER_ENDPOINT =
            "https://api.groq.com/openai/v1/audio/transcriptions";
    public static final String DEFAULT_WHISPER_LANGUAGE = "bn";
    public static final String DEFAULT_BANGLA_AUDIO_PROMPT =
            "Transcribe this Bangladeshi Bangla and English voice dictation accurately. "
                    + "Use natural Bengali Unicode (বাংলা) for Bangla speech and clean English "
                    + "spelling for English words. Add natural punctuation and return ONLY the "
                    + "spoken transcript with no explanations or markdown.";

    public static final int CONNECT_TIMEOUT_MS = 3000;
    public static final int DEFAULT_READ_TIMEOUT_MS = 20_000;
    public static final int MIN_READ_TIMEOUT_MS = 1000;
    public static final int MAX_READ_TIMEOUT_MS = 60_000;
    private static final double RMS_SILENCE_FLOOR = 1e-4;
    private static final double RMS_MIN_DB = -55.0;
    private static final double RMS_DB_RANGE = 52.0;

    public interface AudioRecorder {
        boolean start(int sampleRateHz) throws IOException;
        int read(short[] buffer, int offset, int maxSamples);
        void stopAndRelease();
    }

    public interface AudioRecorderFactory { AudioRecorder create(); }

    public static final class AsrHttpResponse {
        public final int statusCode;
        public final String body;

        public AsrHttpResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body == null ? "" : body;
        }
    }

    public interface AsrHttpTransport {
        AsrHttpResponse postBytes(
                String url, Map<String, String> headers, String contentType,
                byte[] body, int connectTimeoutMs, int readTimeoutMs) throws IOException;
    }

    public static final class AsrConfig {
        public final String mode, apiKey, model, endpointUrl, language, prompt, localPackId;
        public final int timeoutMs;

        public AsrConfig(
                String mode, String apiKey, String model, String endpointUrl,
                String language, String prompt, String localPackId, int timeoutMs) {
            this.mode = normalizeMode(mode);
            this.apiKey = RamblerByokCleanupEngine.sanitizeHeaderToken(apiKey);
            this.model = trimOrDefault(model,
                    MODE_WHISPER_API.equals(this.mode) ? DEFAULT_WHISPER_MODEL : DEFAULT_GEMINI_AUDIO_MODEL);
            this.endpointUrl = trimOrDefault(endpointUrl, "");
            this.language = trimOrDefault(language, DEFAULT_WHISPER_LANGUAGE);
            this.prompt = trimOrDefault(prompt, DEFAULT_BANGLA_AUDIO_PROMPT);
            this.localPackId = trimOrDefault(localPackId, "");
            this.timeoutMs = clampTimeoutMs(timeoutMs);
        }

        public static AsrConfig forGeminiAudio(String apiKey, String model, int timeoutMs) {
            return new AsrConfig(MODE_GEMINI_AUDIO, apiKey, model, "", DEFAULT_WHISPER_LANGUAGE, "", "", timeoutMs);
        }

        public static AsrConfig forGeminiAudio(
                String endpointUrl, String apiKey, String model, int timeoutMs) {
            return new AsrConfig(
                    MODE_GEMINI_AUDIO, apiKey, model, endpointUrl, DEFAULT_WHISPER_LANGUAGE, "", "", timeoutMs);
        }

        public static AsrConfig forWhisperApi(
                String endpointUrl, String apiKey, String model, String language, int timeoutMs) {
            return new AsrConfig(MODE_WHISPER_API, apiKey, model, endpointUrl, language, "", "", timeoutMs);
        }

        public static AsrConfig forOnDeviceSherpa(String packId) {
            return new AsrConfig(
                    MODE_ON_DEVICE_SHERPA, "", "", "", DEFAULT_WHISPER_LANGUAGE, "", packId, DEFAULT_READ_TIMEOUT_MS);
        }
    }

    public static final class AndroidAudioRecorder implements AudioRecorder {
        private AudioRecord record;

        @Override
        @SuppressLint("MissingPermission") // Caller verifies RECORD_AUDIO before start().
        public boolean start(int sampleRateHz) throws IOException {
            int minBuf = AudioRecord.getMinBufferSize(
                    sampleRateHz, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            if (minBuf <= 0) minBuf = sampleRateHz * 2 / 5;
            AudioRecord candidate;
            try {
                candidate = new AudioRecord(
                        MediaRecorder.AudioSource.VOICE_RECOGNITION, sampleRateHz,
                        AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
                        computeRecorderBufferBytes(minBuf, sampleRateHz));
            } catch (SecurityException sec) {
                throw new IOException("RECORD_AUDIO permission denied.", sec);
            } catch (IllegalArgumentException argErr) {
                throw new IOException("Unable to initialize AudioRecord.", argErr);
            }
            if (candidate.getState() != AudioRecord.STATE_INITIALIZED) {
                releaseQuietly(candidate);
                return false;
            }
            RamblerBluetoothAudioRuntime.configureAudioRecordBeforeStart(candidate);
            try {
                candidate.startRecording();
            } catch (IllegalStateException startErr) {
                releaseQuietly(candidate);
                throw new IOException("AudioRecord failed to start recording.", startErr);
            }
            this.record = candidate;
            return true;
        }

        @Override
        public int read(short[] buffer, int offset, int maxSamples) {
            AudioRecord r = this.record;
            return (r == null || buffer == null || maxSamples <= 0) ? -1 : r.read(buffer, offset, maxSamples);
        }

        @Override
        public void stopAndRelease() {
            AudioRecord r = this.record;
            this.record = null;
            if (r == null) return;
            try { if (r.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) r.stop(); }
            catch (Throwable ignored) {}
            releaseQuietly(r);
        }

        private static void releaseQuietly(AudioRecord r) {
            try { r.release(); } catch (Throwable ignored) {}
        }
    }

    static int computeRecorderBufferBytes(int minBufBytes, int sampleRateHz) {
        int safeRate = Math.max(16_000, sampleRateHz);
        int doubledMin = Math.max(0, minBufBytes) * 2;
        return Math.max(doubledMin, safeRate * 4);
    }

    private static final AudioRecorderFactory DEFAULT_RECORDER_FACTORY = AndroidAudioRecorder::new;

    private static final AsrHttpTransport DEFAULT_HTTP_TRANSPORT =
            (url, headers, contentType, body, connectMs, readMs) -> {
                RamblerByokCleanupEngine.HttpResponse resp = RamblerByokCleanupEngine.executeHttpPost(
                        url, headers, contentType, body, Math.max(200, connectMs), Math.max(500, readMs),
                        "Blocked disallowed ASR endpoint.");
                return new AsrHttpResponse(resp.statusCode, resp.body);
            };

    private static volatile AsrHttpTransport transportOverrideForTesting;

    private RamblerDirectAsrEngine() {}

    public static AudioRecorderFactory defaultRecorderFactory() { return DEFAULT_RECORDER_FACTORY; }
    public static AsrHttpTransport defaultHttpTransport() { return DEFAULT_HTTP_TRANSPORT; }
    static void setHttpTransportForTesting(AsrHttpTransport transport) { transportOverrideForTesting = transport; }
    static void resetForTesting() { transportOverrideForTesting = null; }

    public static byte[] encodePcm16ToWav(byte[] pcmBytes, int sampleRate, int channels) {
        if (sampleRate <= 0) throw new IllegalArgumentException("sampleRate must be positive");
        if (channels != 1 && channels != 2) {
            throw new IllegalArgumentException("channels must be 1 (mono) or 2 (stereo)");
        }
        byte[] data = pcmBytes == null ? new byte[0] : pcmBytes;
        int dataSize = data.length, blockAlign = channels * (BITS_PER_SAMPLE / 8);
        byte[] wav = new byte[WAV_HEADER_BYTES + dataSize];
        ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
                .put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + dataSize)
                .put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16)
                .putShort((short) 1).putShort((short) channels).putInt(sampleRate)
                .putInt(sampleRate * blockAlign).putShort((short) blockAlign)
                .putShort((short) BITS_PER_SAMPLE)
                .put("data".getBytes(StandardCharsets.US_ASCII)).putInt(dataSize);
        if (dataSize > 0) System.arraycopy(data, 0, wav, WAV_HEADER_BYTES, dataSize);
        return wav;
    }

    public static byte[] shortsToPcm16Le(short[] samples, int count) {
        if (samples == null || count <= 0) return new byte[0];
        int n = Math.min(count, samples.length);
        byte[] out = new byte[n * 2];
        ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(samples, 0, n);
        return out;
    }

    public static float computeRmsLevel(short[] samples, int count) {
        if (samples == null || count <= 0) return 0.0f;
        int n = Math.min(count, samples.length);
        if (n <= 0) return 0.0f;
        double sumSq = 0.0;
        for (int i = 0; i < n; i++) {
            double norm = samples[i] / 32768.0;
            sumSq += norm * norm;
        }
        double rms = Math.sqrt(sumSq / n);
        if (Double.isNaN(rms) || rms <= RMS_SILENCE_FLOOR) return 0.0f;
        return (float) Math.max(0.0, Math.min(1.0, (20.0 * Math.log10(rms) - RMS_MIN_DB) / RMS_DB_RANGE));
    }

    public static String buildGeminiAudioRequestBody(byte[] wavBytes, String prompt) {
        try {
            String base64Wav = Base64.encodeToString(
                    wavBytes == null ? new byte[0] : wavBytes, Base64.NO_WRAP);
            JSONArray parts = new JSONArray()
                    .put(new JSONObject().put("text", trimOrDefault(prompt, DEFAULT_BANGLA_AUDIO_PROMPT)))
                    .put(new JSONObject().put("inlineData",
                            new JSONObject().put("mimeType", "audio/wav").put("data", base64Wav)));
            return new JSONObject()
                    .put("contents", new JSONArray().put(
                            new JSONObject().put("role", "user").put("parts", parts)))
                    .put("generationConfig", new JSONObject()
                            .put("temperature", 0.0).put("maxOutputTokens", 1024))
                    .toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Failed to build Gemini audio JSON request", e);
        }
    }

    public static String transcribeViaGeminiAudio(
            byte[] wavBytes, String apiKey, String model, String prompt, int timeoutMs) throws IOException {
        return transcribeViaGeminiAudio(wavBytes, apiKey, model, "", prompt, timeoutMs, activeTransport());
    }

    public static String transcribeViaGeminiAudio(
            byte[] wavBytes, String apiKey, String model, String endpointOverride,
            String prompt, int timeoutMs) throws IOException {
        return transcribeViaGeminiAudio(
                wavBytes, apiKey, model, endpointOverride, prompt, timeoutMs, activeTransport());
    }

    static String resolveGeminiAudioUrl(String endpointOverride, String model) {
        String safeModel = trimOrDefault(model, DEFAULT_GEMINI_AUDIO_MODEL);
        String trimmed = endpointOverride == null ? "" : endpointOverride.trim();
        if (trimmed.isEmpty()) {
            return RamblerByokCleanupEngine.resolveGeminiGenerateUrl("", safeModel);
        }
        if (trimmed.contains(":generateContent") || trimmed.contains(":streamGenerateContent")) {
            return trimmed;
        }
        String base = trimmed.endsWith("/") && trimmed.length() > 1
                ? trimmed.substring(0, trimmed.length() - 1)
                : trimmed;
        String lower = base.toLowerCase(Locale.US);
        if (lower.endsWith("/v1beta/models") || lower.endsWith("/v1/models")) {
            return base + "/" + safeModel + ":generateContent";
        }
        if (lower.endsWith("/v1beta") || lower.endsWith("/v1")) {
            return base + "/models/" + safeModel + ":generateContent";
        }
        return RamblerByokCleanupEngine.resolveGeminiGenerateUrl(base, safeModel);
    }

    public static String transcribeViaGeminiAudio(
            byte[] wavBytes, String apiKey, String model, String endpointOverride,
            String prompt, int timeoutMs, AsrHttpTransport transport) throws IOException {
        String url = resolveGeminiAudioUrl(endpointOverride, model);
        String respBody = postValidatedAudioRequest(
                wavBytes, url, apiKey, "Gemini", "x-goog-api-key", "",
                "application/json; charset=UTF-8",
                () -> buildGeminiAudioRequestBody(wavBytes, prompt).getBytes(StandardCharsets.UTF_8),
                timeoutMs, transport, "Gemini audio transcription failed");
        String transcript = RamblerByokCleanupEngine.parseGeminiResponse(respBody);
        return transcript == null ? "" : transcript;
    }

    public static byte[] buildWhisperMultipartBody(
            String boundary, byte[] wavBytes, String model, String language, String prompt) {
        String safeBoundary = stripCrLf(boundary);
        if (safeBoundary.isEmpty()) throw new IllegalArgumentException("boundary must not be empty");
        String resolvedModel = stripCrLf(model);
        if (resolvedModel.isEmpty()) resolvedModel = DEFAULT_WHISPER_MODEL;
        String resolvedLang = stripCrLf(language);
        if (resolvedLang.isEmpty()) resolvedLang = DEFAULT_WHISPER_LANGUAGE;
        byte[] audio = wavBytes == null ? new byte[0] : wavBytes;

        ByteArrayOutputStream out = new ByteArrayOutputStream(audio.length + 512);
        try {
            writeAscii(out, "--" + safeBoundary + "\r\n"
                    + "Content-Disposition: form-data; name=\"file\"; filename=\"dictation.wav\"\r\n"
                    + "Content-Type: audio/wav\r\n\r\n");
            out.write(audio);
            writeAscii(out, "\r\n");
            writeMultipartTextField(out, safeBoundary, "model", resolvedModel);
            writeMultipartTextField(out, safeBoundary, "language", resolvedLang);
            writeMultipartTextField(out, safeBoundary, "response_format", "json");
            if (prompt != null && !prompt.trim().isEmpty()) {
                writeMultipartTextField(out, safeBoundary, "prompt", prompt.trim());
            }
            writeAscii(out, "--" + safeBoundary + "--\r\n");
        } catch (IOException impossible) {
            throw new IllegalStateException("ByteArrayOutputStream write failed", impossible);
        }
        return out.toByteArray();
    }

    public static String parseWhisperResponse(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) return null;
        try {
            String text = new JSONObject(responseJson).optString("text", "").trim();
            return text.isEmpty() ? null : Normalizer.normalize(text, Normalizer.Form.NFC);
        } catch (JSONException ignored) {
            return null;
        }
    }

    public static String transcribeViaWhisperMultipart(
            byte[] wavBytes, String endpointUrl, String apiKey, String model,
            String language, String prompt, int timeoutMs) throws IOException {
        return transcribeViaWhisperMultipart(
                wavBytes, endpointUrl, apiKey, model, language, prompt, timeoutMs, activeTransport());
    }

    public static String transcribeViaWhisperMultipart(
            byte[] wavBytes, String endpointUrl, String apiKey, String model,
            String language, String prompt, int timeoutMs, AsrHttpTransport transport) throws IOException {
        String boundary = "----RamblerAsrBoundary" + UUID.randomUUID().toString().replace("-", "");
        String respBody = postValidatedAudioRequest(
                wavBytes, trimOrDefault(endpointUrl, DEFAULT_WHISPER_ENDPOINT), apiKey,
                "Whisper", "Authorization", "Bearer ", "multipart/form-data; boundary=" + boundary,
                () -> buildWhisperMultipartBody(boundary, wavBytes, model, language, prompt),
                timeoutMs, transport, "Whisper transcription failed");
        String transcript = parseWhisperResponse(respBody);
        return transcript == null ? "" : transcript;
    }

    private static String postValidatedAudioRequest(
            byte[] wavBytes, String url, String apiKey, String providerLabel,
            String authHeader, String authPrefix, String contentType, Supplier<byte[]> bodySupplier,
            int timeoutMs, AsrHttpTransport transport, String failPrefix) throws IOException {
        if (wavBytes == null || wavBytes.length <= WAV_HEADER_BYTES) {
            throw new IOException("No audio samples captured.");
        }
        if (!RamblerByokCleanupEngine.isAllowedEndpoint(url)) {
            throw new IOException("Blocked disallowed " + providerLabel + " ASR endpoint.");
        }
        String trimmedKey = RamblerByokCleanupEngine.sanitizeHeaderToken(apiKey);
        if (!RamblerByokCleanupEngine.isLoopbackEndpoint(url) && trimmedKey.isEmpty()) {
            throw new IOException(providerLabel + " API key is required.");
        }
        Map<String, String> headers = new LinkedHashMap<>();
        if (!trimmedKey.isEmpty()) headers.put(authHeader, authPrefix + trimmedKey);
        AsrHttpTransport tx = transport != null ? transport : activeTransport();
        AsrHttpResponse resp = tx.postBytes(
                url, Collections.unmodifiableMap(headers), contentType, bodySupplier.get(),
                CONNECT_TIMEOUT_MS, clampTimeoutMs(timeoutMs));
        if (resp == null || resp.statusCode < 200 || resp.statusCode >= 300) {
            throw new IOException(failPrefix + " (HTTP " + (resp == null ? -1 : resp.statusCode) + ").");
        }
        return resp.body;
    }

    public static String transcribeOnDevice(
            Context ctx, byte[] pcm16Bytes, int sampleRateHz, String packId) throws IOException {
        if (pcm16Bytes == null || pcm16Bytes.length < 2) {
            throw new IOException("No audio samples captured.");
        }
        if (!RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx)) {
            throw new IOException(
                    "On-device Sherpa-ONNX native runtime (libsherpa-onnx-jni.so) is not bundled in this build.");
        }
        if (!RamblerDirectAsrModelManager.isPackInstalled(ctx, packId)) {
            throw new IOException("Bangladeshi Whisper model pack is not installed: " + packId);
        }
        File packDir = RamblerDirectAsrModelManager.getPackDir(ctx, packId);
        if (packDir == null || !packDir.isDirectory()) {
            throw new IOException("Model pack directory unavailable.");
        }
        try {
            Class<?> bridgeClass = Class.forName("dev.abotmaker.ramblerenhancements.RamblerSherpaOnnxBridge");
            Method decode = bridgeClass.getMethod("transcribePcm16", File.class, byte[].class, int.class);
            Object result = decode.invoke(null, packDir, pcm16Bytes, sampleRateHz);
            String text = result instanceof String s ? s.trim() : "";
            return text.isEmpty() ? "" : Normalizer.normalize(text, Normalizer.Form.NFC);
        } catch (ClassNotFoundException | NoSuchMethodException absent) {
            throw new IOException("On-device Sherpa-ONNX JNI bridge is not linked in this build.", absent);
        } catch (Throwable err) {
            Log.w(TAG, "On-device Sherpa-ONNX decode failed (" + err.getClass().getSimpleName() + ")");
            throw new IOException("On-device transcription failed.", err);
        }
    }

    public static String transcribe(Context ctx, byte[] pcm16Bytes, int sampleRateHz, AsrConfig cfg)
            throws IOException {
        if (cfg == null) throw new IOException("ASR configuration is required.");
        if (pcm16Bytes == null || pcm16Bytes.length < 2) throw new IOException("No audio samples captured.");
        if (MODE_ON_DEVICE_SHERPA.equals(cfg.mode)) {
            return transcribeOnDevice(ctx, pcm16Bytes, sampleRateHz, cfg.localPackId);
        }
        byte[] wav = encodePcm16ToWav(pcm16Bytes, sampleRateHz, CHANNELS_MONO);
        if (MODE_WHISPER_API.equals(cfg.mode)) {
            return transcribeViaWhisperMultipart(
                    wav, cfg.endpointUrl, cfg.apiKey, cfg.model, cfg.language, cfg.prompt,
                    cfg.timeoutMs, activeTransport());
        }
        return transcribeViaGeminiAudio(
                wav, cfg.apiKey, cfg.model, cfg.endpointUrl, cfg.prompt, cfg.timeoutMs, activeTransport());
    }

    private static AsrHttpTransport activeTransport() {
        AsrHttpTransport override = transportOverrideForTesting;
        return override != null ? override : DEFAULT_HTTP_TRANSPORT;
    }

    private static String normalizeMode(String raw) {
        if (raw == null) return MODE_GEMINI_AUDIO;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case MODE_WHISPER_API, "whisper", "groq" -> MODE_WHISPER_API;
            case MODE_ON_DEVICE_SHERPA, "sherpa", "local" -> MODE_ON_DEVICE_SHERPA;
            default -> MODE_GEMINI_AUDIO;
        };
    }

    private static String trimOrDefault(String raw, String fallback) {
        if (raw == null) return fallback;
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private static int clampTimeoutMs(int timeoutMs) {
        return timeoutMs <= 0 ? DEFAULT_READ_TIMEOUT_MS
                : Math.max(MIN_READ_TIMEOUT_MS, Math.min(MAX_READ_TIMEOUT_MS, timeoutMs));
    }

    private static void writeMultipartTextField(
            ByteArrayOutputStream out, String boundary, String name, String value) throws IOException {
        writeAscii(out, "--" + boundary + "\r\nContent-Disposition: form-data; name=\""
                + stripCrLf(name) + "\"\r\n\r\n");
        out.write(value.getBytes(StandardCharsets.UTF_8));
        writeAscii(out, "\r\n");
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.US_ASCII));
    }

    private static String stripCrLf(String raw) {
        return raw == null ? "" : raw.replace("\r", "").replace("\n", "").replace("\"", "").trim();
    }
}
