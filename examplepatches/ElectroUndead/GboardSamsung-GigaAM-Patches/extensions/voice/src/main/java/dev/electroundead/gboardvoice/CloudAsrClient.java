package dev.electroundead.gboardvoice;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class CloudAsrClient {
    private static final int SAMPLE_RATE = 16000;

    private CloudAsrClient() {}

    public static byte[] encodeWav16kMono(float[] pcm) {
        int n = pcm == null ? 0 : pcm.length;
        int dataSize = n * 2;
        byte[] out = new byte[44 + dataSize];
        writeAscii(out, 0, "RIFF");
        writeIntLE(out, 4, 36 + dataSize);
        writeAscii(out, 8, "WAVE");
        writeAscii(out, 12, "fmt ");
        writeIntLE(out, 16, 16);
        writeShortLE(out, 20, 1);
        writeShortLE(out, 22, 1);
        writeIntLE(out, 24, SAMPLE_RATE);
        writeIntLE(out, 28, SAMPLE_RATE * 2);
        writeShortLE(out, 32, 2);
        writeShortLE(out, 34, 16);
        writeAscii(out, 36, "data");
        writeIntLE(out, 40, dataSize);
        int off = 44;
        for (int i = 0; i < n; i++) {
            float v = pcm[i];
            if (v > 1.0f) v = 1.0f;
            if (v < -1.0f) v = -1.0f;
            int s = Math.round(v * 32767.0f);
            out[off++] = (byte) (s & 0xFF);
            out[off++] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }

    public static String transcribeElevenLabs(String apiKey, float[] pcm, String lang) throws Exception {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Не задан API-ключ ElevenLabs");
        }
        byte[] wav = encodeWav16kMono(pcm);
        String boundary = "----GboardVoice" + System.currentTimeMillis();
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        appendFormField(body, boundary, "model_id", "scribe_v2");
        if (lang != null && !lang.isEmpty() && !"auto".equals(lang)) {
            appendFormField(body, boundary, "language_code", lang);
        }
        appendFormFile(body, boundary, "file", "audio.wav", "audio/wav", wav);
        body.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpURLConnection conn = (HttpURLConnection) new URL("https://api.elevenlabs.io/v1/speech-to-text").openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(45000);
            conn.setRequestProperty("User-Agent", "GboardASR/1.0");
            conn.setRequestProperty("xi-api-key", apiKey.trim());
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            byte[] payload = body.toByteArray();
            conn.setFixedLengthStreamingMode(payload.length);
            try (OutputStream os = conn.getOutputStream()) { os.write(payload); }
            String resp = readResponse(conn, "ElevenLabs");
            return new JSONObject(resp).optString("text", "").trim();
        } finally {
            conn.disconnect();
        }
    }

    public static String transcribeDeepgram(String apiKey, float[] pcm, String lang) throws Exception {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Не задан API-ключ Deepgram");
        }
        byte[] wav = encodeWav16kMono(pcm);
        String langParam = (lang == null || lang.isEmpty() || "auto".equals(lang)) ? "multi" : URLEncoder.encode(lang, "UTF-8");
        String url = "https://api.deepgram.com/v1/listen?model=nova-3&smart_format=true&punctuate=true&language=" + langParam;
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(45000);
            conn.setRequestProperty("User-Agent", "GboardASR/1.0");
            conn.setRequestProperty("Authorization", "Token " + apiKey.trim());
            conn.setRequestProperty("Content-Type", "audio/wav");
            conn.setFixedLengthStreamingMode(wav.length);
            try (OutputStream os = conn.getOutputStream()) { os.write(wav); }
            String resp = readResponse(conn, "Deepgram");
            JSONObject root = new JSONObject(resp);
            JSONArray channels = root.optJSONObject("results") != null
                    ? root.optJSONObject("results").optJSONArray("channels") : null;
            if (channels != null && channels.length() > 0) {
                JSONArray alts = channels.getJSONObject(0).optJSONArray("alternatives");
                if (alts != null && alts.length() > 0) {
                    return alts.getJSONObject(0).optString("transcript", "").trim();
                }
            }
            return "";
        } finally {
            conn.disconnect();
        }
    }

    public static String transcribeGroq(String apiKey, float[] pcm, String lang) throws Exception {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Не задан API-ключ Groq");
        }
        byte[] wav = encodeWav16kMono(pcm);
        String boundary = "----GboardVoice" + System.currentTimeMillis();
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        appendFormField(body, boundary, "model", "whisper-large-v3-turbo");
        appendFormField(body, boundary, "response_format", "json");
        if (lang != null && !lang.isEmpty() && !"auto".equals(lang)) {
            appendFormField(body, boundary, "language", lang);
        }
        appendFormFile(body, boundary, "file", "audio.wav", "audio/wav", wav);
        body.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpURLConnection conn = (HttpURLConnection) new URL("https://api.groq.com/openai/v1/audio/transcriptions").openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(45000);
            conn.setRequestProperty("User-Agent", "GboardASR/1.0");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey.trim());
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            byte[] payload = body.toByteArray();
            conn.setFixedLengthStreamingMode(payload.length);
            try (OutputStream os = conn.getOutputStream()) { os.write(payload); }
            String resp = readResponse(conn, "Groq");
            return new JSONObject(resp).optString("text", "").trim();
        } finally {
            conn.disconnect();
        }
    }

    private static void appendFormField(ByteArrayOutputStream out, String boundary, String name, String value) throws Exception {
        String s = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + name + "\"\r\n\r\n" + value + "\r\n";
        out.write(s.getBytes(StandardCharsets.UTF_8));
    }

    private static void appendFormFile(ByteArrayOutputStream out, String boundary, String name, String fileName, String mime, byte[] data) throws Exception {
        String header = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + name + "\"; filename=\"" + fileName + "\"\r\nContent-Type: " + mime + "\r\n\r\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.write(data);
        out.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }

    private static String readResponse(HttpURLConnection conn, String provider) throws Exception {
        int code = conn.getResponseCode();
        InputStream stream = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        String body = "";
        if (stream != null) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int r;
            while ((r = stream.read(buf)) > 0) bos.write(buf, 0, r);
            stream.close();
            body = new String(bos.toByteArray(), StandardCharsets.UTF_8);
        }
        if (code < 200 || code >= 300) {
            String snippet = body.length() > 160 ? body.substring(0, 160) : body;
            throw new IllegalStateException(provider + " HTTP " + code + ": " + snippet);
        }
        return body;
    }

    private static void writeAscii(byte[] b, int off, String s) {
        for (int i = 0; i < s.length(); i++) b[off + i] = (byte) s.charAt(i);
    }

    private static void writeIntLE(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >> 8) & 0xFF);
        b[off + 2] = (byte) ((v >> 16) & 0xFF);
        b[off + 3] = (byte) ((v >> 24) & 0xFF);
    }

    private static void writeShortLE(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >> 8) & 0xFF);
    }
}