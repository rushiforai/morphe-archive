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

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Tier 4 Direct Bangladeshi Audio ASR engine:
 * <ul>
 *   <li>Pure PCM16-to-WAV (44-byte RIFF/WAVE header) encoding and RMS speech-level metering
 *       ({@code 0.0f..1.0f}) to drive {@link RamblerVoiceOrbRuntime} waveform animation.</li>
 *   <li>Direct Cloud Audio ASR via Google Gemini inline {@code audio/wav}
 *       ({@link #transcribeViaGeminiAudio}) and OpenAI/Groq Whisper {@code multipart/form-data}
 *       ({@link #transcribeViaWhisperMultipart}).</li>
 *   <li>On-device Sherpa-ONNX Bangladeshi Whisper bridge ({@link #transcribeOnDevice}) with
 *       fail-safe checks against {@link RamblerDirectAsrModelManager}.</li>
 *   <li>Injectable {@link AudioRecorder} and {@link AsrHttpTransport} interfaces for 100%
 *       deterministic offline Robolectric unit testing.</li>
 * </ul>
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
    private static final int MAX_RESPONSE_BYTES = 256 * 1024;
    private static final double RMS_SILENCE_FLOOR = 1e-4;
    private static final double RMS_MIN_DB = -55.0;
    private static final double RMS_DB_RANGE = 52.0; // -55 dB -> 0.0f, -3 dB -> 1.0f

    /** Injectable PCM16 audio recorder interface for deterministic unit testing. */
    public interface AudioRecorder {
        boolean start(int sampleRateHz) throws IOException;
        /**
         * Reads up to {@code maxSamples} PCM16 samples into {@code buffer} starting at
         * {@code offset}. Returns the number of samples read ({@code >= 0}) or {@code < 0} on EOF.
         */
        int read(short[] buffer, int offset, int maxSamples);
        void stopAndRelease();
    }

    /** Factory creating fresh {@link AudioRecorder} instances per dictation session. */
    public interface AudioRecorderFactory {
        AudioRecorder create();
    }

    /** Minimal HTTP response container returned by {@link AsrHttpTransport}. */
    public static final class AsrHttpResponse {
        public final int statusCode;
        public final String body;

        public AsrHttpResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body == null ? "" : body;
        }
    }

    /** Injectable raw-byte HTTP POST transport for deterministic ASR unit tests. */
    public interface AsrHttpTransport {
        AsrHttpResponse postBytes(
                String url,
                Map<String, String> headers,
                String contentType,
                byte[] body,
                int connectTimeoutMs,
                int readTimeoutMs) throws IOException;
    }

    /** Immutable configuration for a Tier 4 Direct ASR transcription request. */
    public static final class AsrConfig {
        public final String mode;
        public final String apiKey;
        public final String model;
        public final String endpointUrl;
        public final String language;
        public final String prompt;
        public final String localPackId;
        public final int timeoutMs;

        public AsrConfig(
                String mode,
                String apiKey,
                String model,
                String endpointUrl,
                String language,
                String prompt,
                String localPackId,
                int timeoutMs) {
            this.mode = normalizeMode(mode);
            this.apiKey = RamblerByokCleanupEngine.sanitizeHeaderToken(apiKey);
            String defaultModel = MODE_WHISPER_API.equals(this.mode)
                    ? DEFAULT_WHISPER_MODEL
                    : DEFAULT_GEMINI_AUDIO_MODEL;
            String trimmedModel = model == null ? "" : model.trim();
            this.model = trimmedModel.isEmpty() ? defaultModel : trimmedModel;
            this.endpointUrl = endpointUrl == null ? "" : endpointUrl.trim();
            String trimmedLang = language == null ? "" : language.trim();
            this.language = trimmedLang.isEmpty() ? DEFAULT_WHISPER_LANGUAGE : trimmedLang;
            String trimmedPrompt = prompt == null ? "" : prompt.trim();
            this.prompt = trimmedPrompt.isEmpty() ? DEFAULT_BANGLA_AUDIO_PROMPT : trimmedPrompt;
            this.localPackId = localPackId == null ? "" : localPackId.trim();
            this.timeoutMs = clampTimeoutMs(timeoutMs);
        }

        public static AsrConfig forGeminiAudio(String apiKey, String model, int timeoutMs) {
            return new AsrConfig(
                    MODE_GEMINI_AUDIO, apiKey, model, "", DEFAULT_WHISPER_LANGUAGE, "", "", timeoutMs);
        }

        public static AsrConfig forWhisperApi(
                String endpointUrl, String apiKey, String model, String language, int timeoutMs) {
            return new AsrConfig(
                    MODE_WHISPER_API, apiKey, model, endpointUrl, language, "", "", timeoutMs);
        }

        public static AsrConfig forOnDeviceSherpa(String packId) {
            return new AsrConfig(
                    MODE_ON_DEVICE_SHERPA, "", "", "", DEFAULT_WHISPER_LANGUAGE, "", packId,
                    DEFAULT_READ_TIMEOUT_MS);
        }
    }

    /** Default Android {@link AudioRecord} wrapper (16kHz mono PCM16). */
    public static final class AndroidAudioRecorder implements AudioRecorder {
        private AudioRecord record;

        @Override
        @SuppressLint("MissingPermission") // Caller (RamblerDirectAsrController) verifies RECORD_AUDIO first.
        public boolean start(int sampleRateHz) throws IOException {
            int minBuf = AudioRecord.getMinBufferSize(
                    sampleRateHz,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT);
            if (minBuf <= 0) {
                minBuf = sampleRateHz * 2 / 5; // 200ms fallback
            }
            int bufferBytes = Math.max(minBuf * 2, sampleRateHz / 2);
            AudioRecord candidate;
            try {
                candidate = new AudioRecord(
                        MediaRecorder.AudioSource.VOICE_RECOGNITION,
                        sampleRateHz,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferBytes);
            } catch (SecurityException sec) {
                throw new IOException("RECORD_AUDIO permission denied.", sec);
            } catch (IllegalArgumentException argErr) {
                throw new IOException("Unable to initialize AudioRecord.", argErr);
            }
            if (candidate.getState() != AudioRecord.STATE_INITIALIZED) {
                try {
                    candidate.release();
                } catch (Throwable ignored) {
                }
                return false;
            }
            RamblerBluetoothAudioRuntime.configureAudioRecordBeforeStart(candidate);
            try {
                candidate.startRecording();
            } catch (IllegalStateException startErr) {
                try {
                    candidate.release();
                } catch (Throwable ignored) {
                }
                throw new IOException("AudioRecord failed to start recording.", startErr);
            }
            this.record = candidate;
            return true;
        }

        @Override
        public int read(short[] buffer, int offset, int maxSamples) {
            AudioRecord r = this.record;
            if (r == null || buffer == null || maxSamples <= 0) {
                return -1;
            }
            return r.read(buffer, offset, maxSamples);
        }

        @Override
        public void stopAndRelease() {
            AudioRecord r = this.record;
            this.record = null;
            if (r == null) {
                return;
            }
            try {
                if (r.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) {
                    r.stop();
                }
            } catch (Throwable ignored) {
            }
            try {
                r.release();
            } catch (Throwable ignored) {
            }
        }
    }

    private static final AudioRecorderFactory DEFAULT_RECORDER_FACTORY = new AudioRecorderFactory() {
        @Override
        public AudioRecorder create() {
            return new AndroidAudioRecorder();
        }
    };

    private static final AsrHttpTransport DEFAULT_HTTP_TRANSPORT = new AsrHttpTransport() {
        @Override
        public AsrHttpResponse postBytes(
                String url,
                Map<String, String> headers,
                String contentType,
                byte[] body,
                int connectTimeoutMs,
                int readTimeoutMs) throws IOException {
            if (!RamblerByokCleanupEngine.isAllowedEndpoint(url)) {
                throw new IOException("Blocked disallowed ASR endpoint.");
            }
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(Math.max(200, connectTimeoutMs));
            conn.setReadTimeout(Math.max(500, readTimeoutMs));
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", contentType);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "Rambler-Bangla");
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        conn.setRequestProperty(entry.getKey(), entry.getValue());
                    }
                }
            }
            byte[] payload = body == null ? new byte[0] : body;
            conn.setFixedLengthStreamingMode(payload.length);
            try {
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload);
                    out.flush();
                }
                int code = conn.getResponseCode();
                InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                String respBody = readCappedUtf8(stream, MAX_RESPONSE_BYTES);
                return new AsrHttpResponse(code, respBody);
            } finally {
                conn.disconnect();
            }
        }
    };

    private static volatile AsrHttpTransport transportOverrideForTesting;

    private RamblerDirectAsrEngine() {
    }

    public static AudioRecorderFactory defaultRecorderFactory() {
        return DEFAULT_RECORDER_FACTORY;
    }

    public static AsrHttpTransport defaultHttpTransport() {
        return DEFAULT_HTTP_TRANSPORT;
    }

    static void setHttpTransportForTesting(AsrHttpTransport transport) {
        transportOverrideForTesting = transport;
    }

    static void resetForTesting() {
        transportOverrideForTesting = null;
    }

    /**
     * Encodes raw signed 16-bit little-endian PCM audio bytes into a standard 44-byte RIFF/WAVE
     * container.
     */
    public static byte[] encodePcm16ToWav(byte[] pcmBytes, int sampleRate, int channels) {
        if (sampleRate <= 0) {
            throw new IllegalArgumentException("sampleRate must be positive");
        }
        if (channels != 1 && channels != 2) {
            throw new IllegalArgumentException("channels must be 1 (mono) or 2 (stereo)");
        }
        byte[] data = pcmBytes == null ? new byte[0] : pcmBytes;
        int dataSize = data.length;
        int riffChunkSize = 36 + dataSize;
        int byteRate = sampleRate * channels * (BITS_PER_SAMPLE / 8);
        int blockAlign = channels * (BITS_PER_SAMPLE / 8);

        byte[] wav = new byte[WAV_HEADER_BYTES + dataSize];
        // RIFF chunk descriptor
        wav[0] = 'R';
        wav[1] = 'I';
        wav[2] = 'F';
        wav[3] = 'F';
        writeInt32Le(wav, 4, riffChunkSize);
        wav[8] = 'W';
        wav[9] = 'A';
        wav[10] = 'V';
        wav[11] = 'E';
        // fmt sub-chunk
        wav[12] = 'f';
        wav[13] = 'm';
        wav[14] = 't';
        wav[15] = ' ';
        writeInt32Le(wav, 16, 16); // PCM subchunk1 size
        writeInt16Le(wav, 20, 1);  // AudioFormat = 1 (PCM)
        writeInt16Le(wav, 22, channels);
        writeInt32Le(wav, 24, sampleRate);
        writeInt32Le(wav, 28, byteRate);
        writeInt16Le(wav, 32, blockAlign);
        writeInt16Le(wav, 34, BITS_PER_SAMPLE);
        // data sub-chunk
        wav[36] = 'd';
        wav[37] = 'a';
        wav[38] = 't';
        wav[39] = 'a';
        writeInt32Le(wav, 40, dataSize);
        if (dataSize > 0) {
            System.arraycopy(data, 0, wav, WAV_HEADER_BYTES, dataSize);
        }
        return wav;
    }

    /** Converts {@code count} PCM16 samples to little-endian bytes. */
    public static byte[] shortsToPcm16Le(short[] samples, int count) {
        if (samples == null || count <= 0) {
            return new byte[0];
        }
        int n = Math.min(count, samples.length);
        byte[] out = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            short s = samples[i];
            out[i * 2] = (byte) (s & 0xFF);
            out[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }

    /**
     * Computes a normalized {@code 0.0f..1.0f} perceptual speech level from PCM16 audio samples
     * to drive {@link RamblerVoiceOrbRuntime} waveform animations.
     */
    public static float computeRmsLevel(short[] samples, int count) {
        if (samples == null || count <= 0) {
            return 0.0f;
        }
        int n = Math.min(count, samples.length);
        if (n <= 0) {
            return 0.0f;
        }
        double sumSq = 0.0;
        for (int i = 0; i < n; i++) {
            double norm = samples[i] / 32768.0;
            sumSq += norm * norm;
        }
        double rms = Math.sqrt(sumSq / n);
        if (Double.isNaN(rms) || rms <= RMS_SILENCE_FLOOR) {
            return 0.0f;
        }
        double db = 20.0 * Math.log10(rms);
        double level = (db - RMS_MIN_DB) / RMS_DB_RANGE;
        if (level <= 0.0) {
            return 0.0f;
        }
        if (level >= 1.0) {
            return 1.0f;
        }
        return (float) level;
    }

    /** Builds the Google Gemini {@code generateContent} JSON payload with inline base64 WAV audio. */
    public static String buildGeminiAudioRequestBody(byte[] wavBytes, String prompt) {
        try {
            String effectivePrompt = (prompt == null || prompt.trim().isEmpty())
                    ? DEFAULT_BANGLA_AUDIO_PROMPT
                    : prompt.trim();
            String base64Wav = Base64.encodeToString(
                    wavBytes == null ? new byte[0] : wavBytes, Base64.NO_WRAP);

            JSONObject textPart = new JSONObject();
            textPart.put("text", effectivePrompt);

            JSONObject inlineData = new JSONObject();
            inlineData.put("mimeType", "audio/wav");
            inlineData.put("data", base64Wav);

            JSONObject audioPart = new JSONObject();
            audioPart.put("inlineData", inlineData);

            JSONArray parts = new JSONArray();
            parts.put(textPart);
            parts.put(audioPart);

            JSONObject userContent = new JSONObject();
            userContent.put("role", "user");
            userContent.put("parts", parts);

            JSONArray contents = new JSONArray();
            contents.put(userContent);

            JSONObject genConfig = new JSONObject();
            genConfig.put("temperature", 0.0);
            genConfig.put("maxOutputTokens", 1024);

            JSONObject root = new JSONObject();
            root.put("contents", contents);
            root.put("generationConfig", genConfig);
            return root.toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Failed to build Gemini audio JSON request", e);
        }
    }

    /** Transcribes WAV audio via Google Gemini inline {@code audio/wav} API. */
    public static String transcribeViaGeminiAudio(
            byte[] wavBytes,
            String apiKey,
            String model,
            String prompt,
            int timeoutMs) throws IOException {
        return transcribeViaGeminiAudio(
                wavBytes, apiKey, model, "", prompt, timeoutMs, activeTransport());
    }

    /** Transcribes WAV audio via Google Gemini inline {@code audio/wav} API with injectable transport. */
    public static String transcribeViaGeminiAudio(
            byte[] wavBytes,
            String apiKey,
            String model,
            String endpointOverride,
            String prompt,
            int timeoutMs,
            AsrHttpTransport transport) throws IOException {
        if (wavBytes == null || wavBytes.length <= WAV_HEADER_BYTES) {
            throw new IOException("No audio samples captured.");
        }
        String resolvedModel = (model == null || model.trim().isEmpty())
                ? DEFAULT_GEMINI_AUDIO_MODEL
                : model.trim();
        String url = resolveGeminiEndpoint(endpointOverride, resolvedModel);
        if (!RamblerByokCleanupEngine.isAllowedEndpoint(url)) {
            throw new IOException("Blocked disallowed Gemini ASR endpoint.");
        }
        String trimmedKey = RamblerByokCleanupEngine.sanitizeHeaderToken(apiKey);
        if (!RamblerByokCleanupEngine.isLoopbackEndpoint(url) && trimmedKey.isEmpty()) {
            throw new IOException("Gemini API key is required.");
        }
        Map<String, String> headers = new LinkedHashMap<String, String>();
        if (!trimmedKey.isEmpty()) {
            headers.put("x-goog-api-key", trimmedKey);
        }
        String jsonBody = buildGeminiAudioRequestBody(wavBytes, prompt);
        AsrHttpTransport tx = transport != null ? transport : activeTransport();
        AsrHttpResponse resp = tx.postBytes(
                url,
                Collections.unmodifiableMap(headers),
                "application/json; charset=UTF-8",
                jsonBody.getBytes(StandardCharsets.UTF_8),
                CONNECT_TIMEOUT_MS,
                clampTimeoutMs(timeoutMs));
        if (resp == null || resp.statusCode < 200 || resp.statusCode >= 300) {
            int code = resp == null ? -1 : resp.statusCode;
            throw new IOException("Gemini audio transcription failed (HTTP " + code + ").");
        }
        String transcript = RamblerByokCleanupEngine.parseGeminiResponse(resp.body);
        return transcript == null ? "" : transcript;
    }

    /**
     * Builds an RFC 7578 {@code multipart/form-data} body for OpenAI / Groq Whisper
     * {@code /v1/audio/transcriptions}.
     */
    public static byte[] buildWhisperMultipartBody(
            String boundary,
            byte[] wavBytes,
            String model,
            String language,
            String prompt) {
        String safeBoundary = stripCrLf(boundary);
        if (safeBoundary.isEmpty()) {
            throw new IllegalArgumentException("boundary must not be empty");
        }
        String resolvedModel = stripCrLf(model);
        if (resolvedModel.isEmpty()) {
            resolvedModel = DEFAULT_WHISPER_MODEL;
        }
        String resolvedLang = stripCrLf(language);
        if (resolvedLang.isEmpty()) {
            resolvedLang = DEFAULT_WHISPER_LANGUAGE;
        }
        byte[] audio = wavBytes == null ? new byte[0] : wavBytes;

        ByteArrayOutputStream out = new ByteArrayOutputStream(audio.length + 512);
        try {
            // File part
            writeAscii(out, "--" + safeBoundary + "\r\n");
            writeAscii(out,
                    "Content-Disposition: form-data; name=\"file\"; filename=\"dictation.wav\"\r\n");
            writeAscii(out, "Content-Type: audio/wav\r\n\r\n");
            out.write(audio);
            writeAscii(out, "\r\n");

            // Model part
            writeMultipartTextField(out, safeBoundary, "model", resolvedModel);
            // Language part (defaults to "bn")
            writeMultipartTextField(out, safeBoundary, "language", resolvedLang);
            // JSON response format
            writeMultipartTextField(out, safeBoundary, "response_format", "json");
            // Optional prompt biasing Bangladeshi Bangla + English vocabulary
            if (prompt != null && !prompt.trim().isEmpty()) {
                writeMultipartTextField(out, safeBoundary, "prompt", prompt.trim());
            }

            writeAscii(out, "--" + safeBoundary + "--\r\n");
        } catch (IOException impossible) {
            throw new IllegalStateException("ByteArrayOutputStream write failed", impossible);
        }
        return out.toByteArray();
    }

    /** Parses the {@code text} field from an OpenAI/Groq Whisper JSON transcription response. */
    public static String parseWhisperResponse(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(responseJson);
            String text = root.optString("text", "").trim();
            if (text.isEmpty()) {
                return null;
            }
            return Normalizer.normalize(text, Normalizer.Form.NFC);
        } catch (JSONException ignored) {
            return null;
        }
    }

    /** Transcribes WAV audio via an OpenAI/Groq-compatible Whisper {@code multipart/form-data} endpoint. */
    public static String transcribeViaWhisperMultipart(
            byte[] wavBytes,
            String endpointUrl,
            String apiKey,
            String model,
            String language,
            String prompt,
            int timeoutMs) throws IOException {
        return transcribeViaWhisperMultipart(
                wavBytes, endpointUrl, apiKey, model, language, prompt, timeoutMs,
                activeTransport());
    }

    /** Transcribes WAV audio via Whisper multipart API with an injectable {@link AsrHttpTransport}. */
    public static String transcribeViaWhisperMultipart(
            byte[] wavBytes,
            String endpointUrl,
            String apiKey,
            String model,
            String language,
            String prompt,
            int timeoutMs,
            AsrHttpTransport transport) throws IOException {
        if (wavBytes == null || wavBytes.length <= WAV_HEADER_BYTES) {
            throw new IOException("No audio samples captured.");
        }
        String url = (endpointUrl == null || endpointUrl.trim().isEmpty())
                ? DEFAULT_WHISPER_ENDPOINT
                : endpointUrl.trim();
        if (!RamblerByokCleanupEngine.isAllowedEndpoint(url)) {
            throw new IOException("Blocked disallowed Whisper ASR endpoint.");
        }
        String trimmedKey = RamblerByokCleanupEngine.sanitizeHeaderToken(apiKey);
        if (!RamblerByokCleanupEngine.isLoopbackEndpoint(url) && trimmedKey.isEmpty()) {
            throw new IOException("Whisper API key is required.");
        }
        String boundary = "----RamblerAsrBoundary" + UUID.randomUUID().toString().replace("-", "");
        byte[] multipartBody = buildWhisperMultipartBody(
                boundary, wavBytes, model, language, prompt);
        Map<String, String> headers = new LinkedHashMap<String, String>();
        if (!trimmedKey.isEmpty()) {
            headers.put("Authorization", "Bearer " + trimmedKey);
        }
        AsrHttpTransport tx = transport != null ? transport : activeTransport();
        AsrHttpResponse resp = tx.postBytes(
                url,
                Collections.unmodifiableMap(headers),
                "multipart/form-data; boundary=" + boundary,
                multipartBody,
                CONNECT_TIMEOUT_MS,
                clampTimeoutMs(timeoutMs));
        if (resp == null || resp.statusCode < 200 || resp.statusCode >= 300) {
            int code = resp == null ? -1 : resp.statusCode;
            throw new IOException("Whisper transcription failed (HTTP " + code + ").");
        }
        String transcript = parseWhisperResponse(resp.body);
        return transcript == null ? "" : transcript;
    }

    /**
     * Attempts on-device Sherpa-ONNX Bangladeshi Whisper inference if both the native library
     * ({@code libsherpa-onnx-jni.so}) and installed model pack are present. Fails safely with a
     * clear {@link IOException} when either is absent.
     */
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
            Class<?> bridgeClass = Class.forName(
                    "dev.abotmaker.ramblerenhancements.RamblerSherpaOnnxBridge");
            Method decode = bridgeClass.getMethod(
                    "transcribePcm16", File.class, byte[].class, int.class);
            Object result = decode.invoke(null, packDir, pcm16Bytes, sampleRateHz);
            String text = result instanceof String ? ((String) result).trim() : "";
            return text.isEmpty() ? "" : Normalizer.normalize(text, Normalizer.Form.NFC);
        } catch (ClassNotFoundException | NoSuchMethodException absent) {
            throw new IOException(
                    "On-device Sherpa-ONNX JNI bridge is not linked in this build.", absent);
        } catch (Throwable err) {
            Log.w(TAG, "On-device Sherpa-ONNX decode failed (" + err.getClass().getSimpleName() + ")");
            throw new IOException("On-device transcription failed.", err);
        }
    }

    /** Unified transcription entrypoint dispatching to Gemini Audio, Whisper API, or Sherpa-ONNX. */
    public static String transcribe(
            Context ctx,
            byte[] pcm16Bytes,
            int sampleRateHz,
            AsrConfig cfg) throws IOException {
        if (cfg == null) {
            throw new IOException("ASR configuration is required.");
        }
        if (pcm16Bytes == null || pcm16Bytes.length < 2) {
            throw new IOException("No audio samples captured.");
        }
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
                wav, cfg.apiKey, cfg.model, cfg.endpointUrl, cfg.prompt,
                cfg.timeoutMs, activeTransport());
    }

    private static AsrHttpTransport activeTransport() {
        AsrHttpTransport override = transportOverrideForTesting;
        return override != null ? override : DEFAULT_HTTP_TRANSPORT;
    }

    private static String resolveGeminiEndpoint(String endpointOverride, String model) {
        if (endpointOverride != null && !endpointOverride.trim().isEmpty()) {
            String trimmed = endpointOverride.trim();
            if (trimmed.contains(":generateContent")) {
                return trimmed;
            }
            String base = trimmed.endsWith("/")
                    ? trimmed.substring(0, trimmed.length() - 1)
                    : trimmed;
            return base + "/v1beta/models/" + urlEncodePathSegment(model) + ":generateContent";
        }
        return RamblerByokCleanupEngine.DEFAULT_GEMINI_BASE_URL
                + "/v1beta/models/"
                + urlEncodePathSegment(model)
                + ":generateContent";
    }

    private static String normalizeMode(String raw) {
        if (raw == null) {
            return MODE_GEMINI_AUDIO;
        }
        String lower = raw.trim().toLowerCase(Locale.US);
        if (MODE_WHISPER_API.equals(lower) || "whisper".equals(lower) || "groq".equals(lower)) {
            return MODE_WHISPER_API;
        }
        if (MODE_ON_DEVICE_SHERPA.equals(lower) || "sherpa".equals(lower) || "local".equals(lower)) {
            return MODE_ON_DEVICE_SHERPA;
        }
        return MODE_GEMINI_AUDIO;
    }

    private static int clampTimeoutMs(int timeoutMs) {
        if (timeoutMs <= 0) {
            return DEFAULT_READ_TIMEOUT_MS;
        }
        return Math.max(MIN_READ_TIMEOUT_MS, Math.min(MAX_READ_TIMEOUT_MS, timeoutMs));
    }

    private static void writeMultipartTextField(
            ByteArrayOutputStream out, String boundary, String name, String value)
            throws IOException {
        writeAscii(out, "--" + boundary + "\r\n");
        writeAscii(out, "Content-Disposition: form-data; name=\"" + stripCrLf(name) + "\"\r\n\r\n");
        out.write(value.getBytes(StandardCharsets.UTF_8));
        writeAscii(out, "\r\n");
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.US_ASCII));
    }

    private static String stripCrLf(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("\r", "").replace("\n", "").replace("\"", "").trim();
    }

    private static void writeInt32Le(byte[] dst, int offset, int value) {
        dst[offset] = (byte) (value & 0xFF);
        dst[offset + 1] = (byte) ((value >> 8) & 0xFF);
        dst[offset + 2] = (byte) ((value >> 16) & 0xFF);
        dst[offset + 3] = (byte) ((value >> 24) & 0xFF);
    }

    private static void writeInt16Le(byte[] dst, int offset, int value) {
        dst[offset] = (byte) (value & 0xFF);
        dst[offset + 1] = (byte) ((value >> 8) & 0xFF);
    }

    private static String urlEncodePathSegment(String segment) {
        try {
            return URLEncoder.encode(segment, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException impossible) {
            return segment;
        }
    }

    private static String readCappedUtf8(InputStream stream, int maxBytes) throws IOException {
        if (stream == null) {
            return "";
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = new BufferedInputStream(stream)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                if (out.size() + n > maxBytes) {
                    int remaining = maxBytes - out.size();
                    if (remaining > 0) {
                        out.write(buf, 0, remaining);
                    }
                    break;
                }
                out.write(buf, 0, n);
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
}
