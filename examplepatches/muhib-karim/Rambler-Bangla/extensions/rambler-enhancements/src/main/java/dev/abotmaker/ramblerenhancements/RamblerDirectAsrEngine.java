/*
 * Tier 4 direct audio capture utilities & cloud/on-device Bangladeshi speech-to-text engine.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.*;
import android.util.*;
import org.json.*;
import java.io.*;
import java.lang.reflect.Method;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import java.util.function.Supplier;

/** Tier 4 Direct Bangladeshi Audio ASR engine: PCM16 WAV, Gemini audio, Whisper multipart, Sherpa bridge. */
public final class RamblerDirectAsrEngine {
    private static final String TAG = "RamblerDirectAsr";
    public static final int SAMPLE_RATE_HZ = 16000, CHANNELS_MONO = 1, BITS_PER_SAMPLE = 16, WAV_HEADER_BYTES = 44,
            CONNECT_TIMEOUT_MS = 3000, DEFAULT_READ_TIMEOUT_MS = 20_000, MIN_READ_TIMEOUT_MS = 1000, MAX_READ_TIMEOUT_MS = 60_000;
    public static final String MODE_GEMINI_AUDIO = "gemini_audio", MODE_WHISPER_API = "whisper_api",
            MODE_ON_DEVICE_SHERPA = "on_device_sherpa", DEFAULT_GEMINI_AUDIO_MODEL = "gemini-2.5-flash",
            DEFAULT_WHISPER_MODEL = "whisper-large-v3-turbo",
            DEFAULT_WHISPER_ENDPOINT = "https://api.groq.com/openai/v1/audio/transcriptions", DEFAULT_WHISPER_LANGUAGE = "bn";
    public static final String DEFAULT_BANGLA_AUDIO_PROMPT =
            "Transcribe this Bangladeshi Bangla and English voice dictation accurately. Use natural Bengali Unicode (বাংলা) for Bangla speech and clean English spelling for English words. Add natural punctuation and return ONLY the spoken transcript with no explanations or markdown.";
    private static final double RMS_SILENCE_FLOOR = 1e-4, RMS_MIN_DB = -55.0, RMS_DB_RANGE = 52.0;

    public interface AudioRecorder {
        boolean start(int sampleRateHz) throws IOException;
        int read(short[] buffer, int offset, int maxSamples);
        void stopAndRelease();
    }
    public interface AudioRecorderFactory { AudioRecorder create(); }

    public static final class AsrHttpResponse {
        public final int statusCode; public final String body;
        public AsrHttpResponse(int c, String b) { statusCode = c; body = b == null ? "" : b; }
    }

    public interface AsrHttpTransport {
        AsrHttpResponse postBytes(String url, Map<String, String> headers, String ct, byte[] body, int cMs, int rMs) throws IOException;
    }

    public static final class AsrConfig {
        public final String mode, apiKey, model, endpointUrl, language, prompt, localPackId; public final int timeoutMs;
        public AsrConfig(String mode, String apiKey, String model, String ep, String lang, String prompt, String packId, int timeoutMs) {
            this.mode = normalizeMode(mode); this.apiKey = RamblerByokCleanupEngine.sanitizeHeaderToken(apiKey);
            this.model = trimOrDefault(model, MODE_WHISPER_API.equals(this.mode) ? DEFAULT_WHISPER_MODEL : DEFAULT_GEMINI_AUDIO_MODEL);
            endpointUrl = trimOrDefault(ep, ""); language = trimOrDefault(lang, DEFAULT_WHISPER_LANGUAGE);
            this.prompt = trimOrDefault(prompt, DEFAULT_BANGLA_AUDIO_PROMPT); localPackId = trimOrDefault(packId, "");
            this.timeoutMs = clampTimeoutMs(timeoutMs);
        }
        public static AsrConfig forGeminiAudio(String key, String model, int ms) { return forGeminiAudio("", key, model, ms); }
        public static AsrConfig forGeminiAudio(String ep, String key, String model, int ms) { return new AsrConfig(MODE_GEMINI_AUDIO, key, model, ep, DEFAULT_WHISPER_LANGUAGE, "", "", ms); }
        public static AsrConfig forWhisperApi(String ep, String key, String model, String lang, int ms) { return new AsrConfig(MODE_WHISPER_API, key, model, ep, lang, "", "", ms); }
        public static AsrConfig forOnDeviceSherpa(String packId) { return new AsrConfig(MODE_ON_DEVICE_SHERPA, "", "", "", DEFAULT_WHISPER_LANGUAGE, "", packId, DEFAULT_READ_TIMEOUT_MS); }
    }

    public static final class AndroidAudioRecorder implements AudioRecorder {
        private AudioRecord record;
        @Override @SuppressLint("MissingPermission")
        public boolean start(int sampleRateHz) throws IOException {
            int minBuf = AudioRecord.getMinBufferSize(sampleRateHz, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            if (minBuf <= 0) minBuf = sampleRateHz * 2 / 5;
            int bufBytes = computeRecorderBufferBytes(minBuf, sampleRateHz);
            AudioRecord cand = tryOpenAndStart(MediaRecorder.AudioSource.VOICE_RECOGNITION, sampleRateHz, bufBytes);
            if (cand == null) cand = tryOpenAndStart(MediaRecorder.AudioSource.MIC, sampleRateHz, bufBytes);
            if (cand == null) return false;
            record = cand; return true;
        }
        @SuppressLint("MissingPermission")
        private static AudioRecord tryOpenAndStart(int audioSource, int sampleRateHz, int bufBytes) throws IOException {
            AudioRecord cand;
            try {
                cand = new AudioRecord(audioSource, sampleRateHz, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufBytes);
            } catch (SecurityException s) { throw new IOException("RECORD_AUDIO permission denied.", s); }
            catch (IllegalArgumentException e) {
                if (audioSource == MediaRecorder.AudioSource.MIC) throw new IOException("Unable to initialize AudioRecord.", e);
                Log.w(TAG, "AudioRecord init failed for source " + audioSource + "; retrying MIC", e);
                return null;
            }
            if (cand.getState() != AudioRecord.STATE_INITIALIZED) {
                Log.w(TAG, "AudioRecord uninitialized for source " + audioSource);
                releaseQuietly(cand);
                return null;
            }
            RamblerBluetoothAudioRuntime.configureAudioRecordBeforeStart(cand);
            try { cand.startRecording(); }
            catch (IllegalStateException e) {
                releaseQuietly(cand);
                if (audioSource == MediaRecorder.AudioSource.MIC) throw new IOException("AudioRecord failed to start recording.", e);
                Log.w(TAG, "AudioRecord start failed for source " + audioSource + "; retrying MIC", e);
                return null;
            }
            return cand;
        }
        @Override public int read(short[] buf, int off, int max) { AudioRecord r = record; return (r == null || buf == null || max <= 0) ? -1 : r.read(buf, off, max); }
        @Override public void stopAndRelease() {
            AudioRecord r = record; record = null; if (r == null) return;
            try { if (r.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) r.stop(); } catch (Throwable ignored) {}
            releaseQuietly(r);
        }
        private static void releaseQuietly(AudioRecord r) { try { r.release(); } catch (Throwable ignored) {} }
    }

    static int computeRecorderBufferBytes(int minBuf, int hz) { return Math.max(Math.max(0, minBuf) * 2, Math.max(16_000, hz) * 4); }

    private static final AudioRecorderFactory DEFAULT_RECORDER_FACTORY = AndroidAudioRecorder::new;
    private static final AsrHttpTransport DEFAULT_HTTP_TRANSPORT = (url, hdrs, ct, body, cMs, rMs) -> {
        RamblerByokCleanupEngine.HttpResponse resp = RamblerByokCleanupEngine.executeHttpPost(
                url, hdrs, ct, body, Math.max(200, cMs), Math.max(500, rMs), "Blocked disallowed ASR endpoint.");
        return new AsrHttpResponse(resp.statusCode, resp.body);
    };
    private static volatile AsrHttpTransport transportOverrideForTesting;

    private RamblerDirectAsrEngine() {}

    public static AudioRecorderFactory defaultRecorderFactory() { return DEFAULT_RECORDER_FACTORY; }
    public static AsrHttpTransport defaultHttpTransport() { return DEFAULT_HTTP_TRANSPORT; }
    static void setHttpTransportForTesting(AsrHttpTransport t) { transportOverrideForTesting = t; }
    static void resetForTesting() { transportOverrideForTesting = null; }

    public static byte[] encodePcm16ToWav(byte[] pcmBytes, int sampleRate, int channels) {
        if (sampleRate <= 0) throw new IllegalArgumentException("sampleRate must be positive");
        if (channels != 1 && channels != 2) throw new IllegalArgumentException("channels must be 1 (mono) or 2 (stereo)");
        byte[] data = pcmBytes == null ? new byte[0] : pcmBytes;
        int sz = data.length, ba = channels * (BITS_PER_SAMPLE / 8);
        byte[] wav = new byte[WAV_HEADER_BYTES + sz];
        ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
                .put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + sz)
                .put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16)
                .putShort((short) 1).putShort((short) channels).putInt(sampleRate).putInt(sampleRate * ba)
                .putShort((short) ba).putShort((short) BITS_PER_SAMPLE).put("data".getBytes(StandardCharsets.US_ASCII)).putInt(sz);
        if (sz > 0) System.arraycopy(data, 0, wav, WAV_HEADER_BYTES, sz);
        return wav;
    }

    public static byte[] shortsToPcm16Le(short[] samples, int count) {
        return (samples == null || count <= 0) ? new byte[0] : RamblerOfflineIpc.shortsToLittleEndianBytes(samples, 0, Math.min(count, samples.length));
    }

    public static float computeRmsLevel(short[] samples, int count) {
        if (samples == null || count <= 0) return 0.0f;
        int n = Math.min(count, samples.length); if (n <= 0) return 0.0f;
        double sumSq = 0.0;
        for (int i = 0; i < n; i++) { double norm = samples[i] / 32768.0; sumSq += norm * norm; }
        double rms = Math.sqrt(sumSq / n);
        if (Double.isNaN(rms) || rms <= RMS_SILENCE_FLOOR) return 0.0f;
        return (float) Math.max(0.0, Math.min(1.0, (20.0 * Math.log10(rms) - RMS_MIN_DB) / RMS_DB_RANGE));
    }

    public static String buildGeminiAudioRequestBody(byte[] wav, String prompt) {
        try {
            String b64 = android.util.Base64.encodeToString(wav == null ? new byte[0] : wav, android.util.Base64.NO_WRAP);
            JSONArray parts = new JSONArray().put(new JSONObject().put("text", trimOrDefault(prompt, DEFAULT_BANGLA_AUDIO_PROMPT)))
                    .put(new JSONObject().put("inlineData", new JSONObject().put("mimeType", "audio/wav").put("data", b64)));
            return new JSONObject().put("contents", new JSONArray().put(new JSONObject().put("role", "user").put("parts", parts)))
                    .put("generationConfig", new JSONObject().put("temperature", 0.0).put("maxOutputTokens", 1024)).toString();
        } catch (JSONException e) { throw new IllegalStateException("Failed to build Gemini audio JSON request", e); }
    }

    public static String transcribeViaGeminiAudio(byte[] wav, String key, String model, String prompt, int ms) throws IOException {
        return transcribeViaGeminiAudio(wav, key, model, "", prompt, ms, activeTransport());
    }
    public static String transcribeViaGeminiAudio(byte[] wav, String key, String model, String ep, String prompt, int ms) throws IOException {
        return transcribeViaGeminiAudio(wav, key, model, ep, prompt, ms, activeTransport());
    }

    static String resolveGeminiAudioUrl(String ep, String model) {
        String sm = trimOrDefault(model, DEFAULT_GEMINI_AUDIO_MODEL), tr = ep == null ? "" : ep.trim();
        if (tr.isEmpty()) return RamblerByokCleanupEngine.resolveGeminiGenerateUrl("", sm);
        if (tr.contains(":generateContent") || tr.contains(":streamGenerateContent")) return tr;
        String base = tr.endsWith("/") && tr.length() > 1 ? tr.substring(0, tr.length() - 1) : tr, low = base.toLowerCase(Locale.US);
        if (low.endsWith("/v1beta/models") || low.endsWith("/v1/models")) return base + "/" + sm + ":generateContent";
        if (low.endsWith("/v1beta") || low.endsWith("/v1")) return base + "/models/" + sm + ":generateContent";
        return RamblerByokCleanupEngine.resolveGeminiGenerateUrl(base, sm);
    }

    public static String transcribeViaGeminiAudio(byte[] wav, String key, String model, String ep, String prompt, int ms, AsrHttpTransport tx) throws IOException {
        String resp = postValidatedAudioRequest(wav, resolveGeminiAudioUrl(ep, model), key, "Gemini", "x-goog-api-key", "",
                "application/json; charset=UTF-8", () -> buildGeminiAudioRequestBody(wav, prompt).getBytes(StandardCharsets.UTF_8),
                ms, tx, "Gemini audio transcription failed");
        String t = RamblerByokCleanupEngine.parseGeminiResponse(resp);
        return t == null ? "" : t;
    }

    public static byte[] buildWhisperMultipartBody(String boundary, byte[] wav, String model, String lang, String prompt) {
        String sb = stripCrLf(boundary);
        if (sb.isEmpty()) throw new IllegalArgumentException("boundary must not be empty");
        String rm = stripCrLf(model), rl = stripCrLf(lang);
        if (rm.isEmpty()) rm = DEFAULT_WHISPER_MODEL; if (rl.isEmpty()) rl = DEFAULT_WHISPER_LANGUAGE;
        byte[] audio = wav == null ? new byte[0] : wav;
        ByteArrayOutputStream out = new ByteArrayOutputStream(audio.length + 512);
        try {
            writeAscii(out, "--" + sb + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"dictation.wav\"\r\nContent-Type: audio/wav\r\n\r\n");
            out.write(audio); writeAscii(out, "\r\n");
            writeField(out, sb, "model", rm); writeField(out, sb, "language", rl); writeField(out, sb, "response_format", "json");
            if (prompt != null && !prompt.trim().isEmpty()) writeField(out, sb, "prompt", prompt.trim());
            writeAscii(out, "--" + sb + "--\r\n");
        } catch (IOException impossible) { throw new IllegalStateException("ByteArrayOutputStream write failed", impossible); }
        return out.toByteArray();
    }

    public static String parseWhisperResponse(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try { String t = new JSONObject(json).optString("text", "").trim(); return t.isEmpty() ? null : Normalizer.normalize(t, Normalizer.Form.NFC); }
        catch (JSONException ignored) { return null; }
    }

    public static String transcribeViaWhisperMultipart(byte[] wav, String ep, String key, String m, String l, String p, int ms) throws IOException {
        return transcribeViaWhisperMultipart(wav, ep, key, m, l, p, ms, activeTransport());
    }
    public static String transcribeViaWhisperMultipart(byte[] wav, String ep, String key, String m, String l, String p, int ms, AsrHttpTransport tx) throws IOException {
        String b = "----RamblerAsrBoundary" + UUID.randomUUID().toString().replace("-", "");
        String resp = postValidatedAudioRequest(wav, trimOrDefault(ep, DEFAULT_WHISPER_ENDPOINT), key, "Whisper", "Authorization", "Bearer ",
                "multipart/form-data; boundary=" + b, () -> buildWhisperMultipartBody(b, wav, m, l, p), ms, tx, "Whisper transcription failed");
        String t = parseWhisperResponse(resp);
        return t == null ? "" : t;
    }

    private static String postValidatedAudioRequest(byte[] wav, String url, String key, String label, String authHdr, String authPfx,
            String ct, Supplier<byte[]> bodyFn, int ms, AsrHttpTransport tx, String failPfx) throws IOException {
        if (wav == null || wav.length <= WAV_HEADER_BYTES) throw new IOException("No audio samples captured.");
        if (!RamblerByokCleanupEngine.isAllowedEndpoint(url)) throw new IOException("Blocked disallowed " + label + " ASR endpoint.");
        String tk = RamblerByokCleanupEngine.sanitizeHeaderToken(key);
        if (!RamblerByokCleanupEngine.isLoopbackEndpoint(url) && tk.isEmpty()) throw new IOException(label + " API key is required.");
        Map<String, String> hdrs = new LinkedHashMap<>(); if (!tk.isEmpty()) hdrs.put(authHdr, authPfx + tk);
        AsrHttpResponse resp = (tx != null ? tx : activeTransport()).postBytes(url, Collections.unmodifiableMap(hdrs), ct, bodyFn.get(), CONNECT_TIMEOUT_MS, clampTimeoutMs(ms));
        if (resp == null || resp.statusCode < 200 || resp.statusCode >= 300) throw new IOException(failPfx + " (HTTP " + (resp == null ? -1 : resp.statusCode) + ").");
        return resp.body;
    }

    public static String transcribeOnDevice(Context ctx, byte[] pcm16, int hz, String packId) throws IOException {
        if (pcm16 == null || pcm16.length < 2) throw new IOException("No audio samples captured.");
        if (!RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx)) throw new IOException("On-device Sherpa-ONNX native runtime (libsherpa-onnx-jni.so) is not bundled in this build.");
        if (!RamblerDirectAsrModelManager.isPackInstalled(ctx, packId)) throw new IOException("Bangladeshi Whisper model pack is not installed: " + packId);
        File dir = RamblerDirectAsrModelManager.getPackDir(ctx, packId);
        if (dir == null || !dir.isDirectory()) throw new IOException("Model pack directory unavailable.");
        try {
            Method dec = Class.forName("dev.abotmaker.ramblerenhancements.RamblerSherpaOnnxBridge").getMethod("transcribePcm16", File.class, byte[].class, int.class);
            Object res = dec.invoke(null, dir, pcm16, hz);
            String t = res instanceof String s ? s.trim() : "";
            return t.isEmpty() ? "" : Normalizer.normalize(t, Normalizer.Form.NFC);
        } catch (ClassNotFoundException | NoSuchMethodException abs) {
            throw new IOException("On-device Sherpa-ONNX JNI bridge is not linked in this build.", abs);
        } catch (Throwable err) {
            Log.w(TAG, "On-device Sherpa-ONNX decode failed (" + err.getClass().getSimpleName() + ")");
            throw new IOException("On-device transcription failed.", err);
        }
    }

    public static String transcribe(Context ctx, byte[] pcm16, int hz, AsrConfig cfg) throws IOException {
        if (cfg == null) throw new IOException("ASR configuration is required.");
        if (pcm16 == null || pcm16.length < 2) throw new IOException("No audio samples captured.");
        if (MODE_ON_DEVICE_SHERPA.equals(cfg.mode)) return transcribeOnDevice(ctx, pcm16, hz, cfg.localPackId);
        byte[] wav = encodePcm16ToWav(pcm16, hz, CHANNELS_MONO);
        return MODE_WHISPER_API.equals(cfg.mode)
                ? transcribeViaWhisperMultipart(wav, cfg.endpointUrl, cfg.apiKey, cfg.model, cfg.language, cfg.prompt, cfg.timeoutMs, activeTransport())
                : transcribeViaGeminiAudio(wav, cfg.apiKey, cfg.model, cfg.endpointUrl, cfg.prompt, cfg.timeoutMs, activeTransport());
    }

    private static AsrHttpTransport activeTransport() { AsrHttpTransport ov = transportOverrideForTesting; return ov != null ? ov : DEFAULT_HTTP_TRANSPORT; }

    private static String normalizeMode(String raw) {
        if (raw == null) return MODE_GEMINI_AUDIO;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case MODE_WHISPER_API, "whisper", "groq" -> MODE_WHISPER_API;
            case MODE_ON_DEVICE_SHERPA, "sherpa", "local" -> MODE_ON_DEVICE_SHERPA;
            default -> MODE_GEMINI_AUDIO;
        };
    }

    private static String trimOrDefault(String raw, String fb) { String t = raw == null ? "" : raw.trim(); return t.isEmpty() ? fb : t; }
    private static int clampTimeoutMs(int ms) { return ms <= 0 ? DEFAULT_READ_TIMEOUT_MS : Math.max(MIN_READ_TIMEOUT_MS, Math.min(MAX_READ_TIMEOUT_MS, ms)); }
    private static void writeField(ByteArrayOutputStream o, String b, String n, String v) throws IOException {
        writeAscii(o, "--" + b + "\r\nContent-Disposition: form-data; name=\"" + stripCrLf(n) + "\"\r\n\r\n"); o.write(v.getBytes(StandardCharsets.UTF_8)); writeAscii(o, "\r\n");
    }
    private static void writeAscii(ByteArrayOutputStream o, String s) throws IOException { o.write(s.getBytes(StandardCharsets.US_ASCII)); }
    private static String stripCrLf(String s) { return s == null ? "" : s.replace("\r", "").replace("\n", "").replace("\"", "").trim(); }
}
