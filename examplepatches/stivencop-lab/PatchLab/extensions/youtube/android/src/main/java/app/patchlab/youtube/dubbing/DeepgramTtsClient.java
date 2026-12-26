package app.patchlab.youtube.dubbing;

import android.content.Context;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.BooleanSupplier;

/**
 * Synthesizes natural Spanish voice clips via Deepgram Aura-2 (`POST /v1/speak`, 24kHz WAV)
 * with a bounded LRU disk cache so rewinding or re-watching costs $0 and plays instantaneously.
 */
public final class DeepgramTtsClient {
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 22_000;
    private static final int MAX_AUDIO_BYTES = 6 * 1024 * 1024;
    private static final long MAX_CACHE_BYTES = 16L * 1024L * 1024L;
    private static final String CACHE_DIR_NAME = "patchlab_dub_cache";

    public static final class TtsClip {
        public final boolean ok;
        public final byte[] wavBytes;
        public final int sampleRate;
        public final long durationMs;
        public final int httpCode;
        public final String error;

        private TtsClip(boolean ok, byte[] wavBytes, int sampleRate, long durationMs, int httpCode, String error) {
            this.ok = ok;
            this.wavBytes = wavBytes;
            this.sampleRate = sampleRate;
            this.durationMs = durationMs;
            this.httpCode = httpCode;
            this.error = error;
        }

        static TtsClip success(byte[] wav) {
            int sr = parseWavSampleRate(wav);
            int dataBytes = Math.max(0, wav.length - findWavDataOffset(wav));
            long durMs = (sr > 0) ? (dataBytes * 1000L) / (sr * 2L) : 0L;
            return new TtsClip(true, wav, sr, durMs, 200, null);
        }

        static TtsClip fail(int code, String msg) {
            return new TtsClip(false, null, 0, 0L, code, msg);
        }
    }

    private DeepgramTtsClient() {}

    public static TtsClip synthesize(
            Context ctx,
            String videoId,
            String voiceModelId,
            long startMs,
            String text,
            String deepgramApiKey,
            BooleanSupplier isCancelled
    ) {
        String cleanText = cleanForTts(text);
        if (cleanText.isEmpty()) return TtsClip.fail(0, "Empty text");
        if (deepgramApiKey == null || deepgramApiKey.trim().isEmpty()) {
            return TtsClip.fail(401, "Missing Deepgram API key");
        }
        String model = DeepgramVoiceCatalog.resolveOrDefault(voiceModelId).modelId;
        File cacheFile = cacheFileFor(ctx, videoId, model, startMs, cleanText);
        if (cacheFile != null && cacheFile.isFile() && cacheFile.length() > 128L) {
            byte[] cached = readFile(cacheFile);
            if (cached != null && isWav(cached)) {
                cacheFile.setLastModified(System.currentTimeMillis());
                return TtsClip.success(cached);
            }
        }
        if (isCancelled != null && isCancelled.getAsBoolean()) return TtsClip.fail(0, "Cancelled");

        String endpoint = "https://api.deepgram.com/v1/speak?model=" + model
                + "&encoding=linear16&container=wav&sample_rate=24000";
        HttpURLConnection conn = null;
        try {
            String payload = new JSONObject().put("text", cleanText).toString();
            conn = (HttpURLConnection) new URL(endpoint).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Authorization", "Token " + deepgramApiKey.trim());
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Accept", "audio/wav, */*");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }
            if (isCancelled != null && isCancelled.getAsBoolean()) return TtsClip.fail(0, "Cancelled");
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                byte[] wav = readStream(conn.getInputStream(), MAX_AUDIO_BYTES);
                if (wav.length < 128 || !isWav(wav)) {
                    return TtsClip.fail(code, "Deepgram returned invalid WAV");
                }
                writeCache(ctx, cacheFile, wav);
                return TtsClip.success(wav);
            }
            String err = readError(conn.getErrorStream());
            if (code == 401 || code == 403) return TtsClip.fail(code, "Deepgram API key invalid (HTTP " + code + ")");
            if (code == 402) return TtsClip.fail(code, "Deepgram credits exhausted (HTTP 402)");
            if (code == 429) return TtsClip.fail(code, "Deepgram rate limit (HTTP 429)");
            return TtsClip.fail(code, "Deepgram HTTP " + code + (err.isEmpty() ? "" : ": " + err));
        } catch (Throwable t) {
            String msg = t.getMessage();
            if (msg != null) {
                msg = msg.replaceAll("[\\r\\n]+", " ").trim();
                if (msg.length() > 60) msg = msg.substring(0, 60);
            }
            return TtsClip.fail(0, "Deepgram error: " + t.getClass().getSimpleName()
                    + (msg == null || msg.isEmpty() ? "" : " (" + msg + ")"));
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static void clearCache(Context ctx) {
        if (ctx == null) return;
        File dir = new File(ctx.getCacheDir(), CACHE_DIR_NAME);
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    public static boolean isWav(byte[] b) {
        return b != null && b.length >= 44
                && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'A' && b[10] == 'V' && b[11] == 'E';
    }

    public static int parseWavSampleRate(byte[] wav) {
        if (!isWav(wav)) return 24000;
        return (wav[24] & 0xFF)
                | ((wav[25] & 0xFF) << 8)
                | ((wav[26] & 0xFF) << 16)
                | ((wav[27] & 0xFF) << 24);
    }

    public static int findWavDataOffset(byte[] wav) {
        if (!isWav(wav)) return 0;
        int pos = 12;
        while (pos + 8 <= wav.length) {
            boolean isData = wav[pos] == 'd' && wav[pos + 1] == 'a' && wav[pos + 2] == 't' && wav[pos + 3] == 'a';
            int size = (wav[pos + 4] & 0xFF)
                    | ((wav[pos + 5] & 0xFF) << 8)
                    | ((wav[pos + 6] & 0xFF) << 16)
                    | ((wav[pos + 7] & 0xFF) << 24);
            if (isData) return Math.min(wav.length, pos + 8);
            if (size < 0) break;
            pos += 8 + size;
        }
        return Math.min(wav.length, 44);
    }

    private static String cleanForTts(String s) {
        if (s == null) return "";
        return s.replaceAll("<[^>]{1,80}>", " ")
                .replaceAll("https?://\\S+", " ")
                .replace("C++", "C plus plus")
                .replace("c++", "C plus plus")
                .replaceAll("[*_#`~]+", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static File cacheFileFor(Context ctx, String vid, String model, long startMs, String text) {
        if (ctx == null) return null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((vid + "|" + model + "|" + startMs + "|" + text).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(32);
            for (int i = 0; i < 16; i++) {
                sb.append(String.format("%02x", h[i] & 0xFF));
            }
            File dir = new File(ctx.getCacheDir(), CACHE_DIR_NAME);
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            return new File(dir, sb.toString() + ".wav");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void writeCache(Context ctx, File file, byte[] wav) {
        if (ctx == null || file == null) return;
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(wav);
        } catch (Throwable ignored) {
            return;
        }
        trimCache(new File(ctx.getCacheDir(), CACHE_DIR_NAME));
    }

    private static void trimCache(File dir) {
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) return;
        long total = 0L;
        for (File f : files) total += f.length();
        if (total <= MAX_CACHE_BYTES) return;
        Arrays.sort(files, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return Long.compare(a.lastModified(), b.lastModified());
            }
        });
        for (File f : files) {
            if (total <= (MAX_CACHE_BYTES * 3L) / 4L) break;
            long len = f.length();
            if (f.delete()) total -= len;
        }
    }

    private static byte[] readFile(File f) {
        try (FileInputStream fis = new FileInputStream(f)) {
            return readStream(fis, MAX_AUDIO_BYTES);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readError(InputStream es) {
        if (es == null) return "";
        try {
            byte[] b = readStream(es, 2048);
            String s = new String(b, StandardCharsets.UTF_8).trim();
            return s.length() > 100 ? s.substring(0, 100) : s;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static byte[] readStream(InputStream is, int maxBytes) throws Exception {
        if (is == null) return new byte[0];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int r;
        try (InputStream in = is) {
            while ((r = in.read(buf)) != -1) {
                total += r;
                if (total > maxBytes) throw new java.io.IOException("Audio exceeds limit");
                out.write(buf, 0, r);
            }
        }
        return out.toByteArray();
    }
}