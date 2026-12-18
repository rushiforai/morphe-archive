package app.streamiocast.extension;

import android.app.Application;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.system.Os;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * The ffmpeg and ffprobe that the patch adds to the app's native libraries
 * (scripts/build-ffmpeg-android.sh), and the patch's audio converter ({@link ConvertServer}).
 *
 * <p>Chromecasts cannot decode the DD+, AC3, DTS or TrueHD audio of most releases. As desktop
 * Stremio does, the stream then goes to the Chromecast through ffmpeg: the video copied, the audio
 * as stereo AAC, in one Matroska stream. The converter runs in {@link CastService}, which keeps
 * the app's main process running while the TV plays.
 */
final class Ffmpeg {
    static final String FFMPEG = "libstreamiocast_ffmpeg.so";
    static final String FFPROBE = "libstreamiocast_ffprobe.so";
    private static final String KEY_FILE = "streamiocast_convert.key";
    private static final String LOG_FILE = "streamiocast_convert.log";

    /** Audio codecs a Chromecast plays itself; those streams go as they are. */
    static final String[] CHROMECAST_AUDIO = {"aac", "mp3", "opus"};

    private static ConvertServer server;
    /** Guarded by the class lock, as {@link #key}. */
    private static String cachedKey;

    private Ffmpeg() {
    }

    /**
     * Called in Application.onCreate of every process. Sets FFMPEG_BIN and FFPROBE_BIN, which
     * Stremio's server reads when it starts (its /hlsv2/probe gives the codecs).
     */
    static void onApplicationCreate(Context context) {
        try {
            File ffmpeg = binary(context, FFMPEG);
            File ffprobe = binary(context, FFPROBE);
            if (ffmpeg == null || ffprobe == null) {
                Log.w(CastHook.TAG, "ffmpeg not in the native libraries, no audio conversion for casting");
                return;
            }
            Os.setenv("FFMPEG_BIN", ffmpeg.getAbsolutePath(), true);
            Os.setenv("FFPROBE_BIN", ffprobe.getAbsolutePath(), true);
        } catch (Throwable t) {
            Log.w(CastHook.TAG, "ffmpeg setup failed", t);
        }
    }

    /**
     * Starts the converter, from {@link CastService}: it listens only while the service runs, in the
     * app's main process, which the service keeps running while the TV plays.
     */
    static synchronized boolean startServer(Context context) {
        if (server != null) return true;
        File ffmpeg = binary(context, FFMPEG);
        if (ffmpeg == null) return false;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        ConvertServer candidate = new ConvertServer(ffmpeg.getAbsolutePath(), logFile(app), () -> key(app));
        try {
            key(app);
            candidate.start(ConvertServer.PORT);
            server = candidate;
            Log.i(CastHook.TAG, "Audio converter listening on port " + ConvertServer.PORT
                    + " in " + Application.getProcessName());
            return true;
        } catch (IOException e) {
            // Another process has the port: that one converts.
            Log.i(CastHook.TAG, "Audio converter not started here: " + e.getMessage());
            return false;
        }
    }

    static synchronized void stopServer() {
        if (server == null) return;
        server.stop();
        server = null;
        Log.i(CastHook.TAG, "Audio converter stopped");
    }

    /** A GET of a small text (a subtitle from Stremio's server). Null if it worked, else what went wrong. */
    static String httpGet(String address, String[] body) {
        return get(address, null, body, 0);
    }

    /** Why the binaries cannot be used, for the error details; null if they can. */
    static String missing(Context context) {
        ApplicationInfo info = context.getApplicationInfo();
        if (info == null || info.nativeLibraryDir == null) return "no native library folder";
        for (String name : new String[]{FFMPEG, FFPROBE}) {
            File file = new File(info.nativeLibraryDir, name);
            if (!file.isFile()) return name + " is not in the app (patched without it?)";
            if (!file.canExecute()) return name + " cannot be run";
        }
        return null;
    }

    /**
     * The key the converter wants in every request, so that nothing else on the network can use
     * it. Kept in the app's files, which both processes read.
     */
    static synchronized String key(Context context) {
        if (cachedKey != null) return cachedKey;
        File file = new File(context.getFilesDir(), KEY_FILE);
        String key = read(file);
        if (valid(key)) return cachedKey = key;
        byte[] random = new byte[24];
        new SecureRandom().nextBytes(random);
        StringBuilder hex = new StringBuilder();
        for (byte b : random) hex.append(String.format("%02x", b & 0xff));
        File temp = new File(context.getFilesDir(), KEY_FILE + "." + android.os.Process.myPid() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(temp)) {
            out.write(hex.toString().getBytes(StandardCharsets.US_ASCII));
        } catch (IOException e) {
            return null;
        }
        // The other process may have written one meanwhile: the file that is there wins.
        if (!file.exists() && !temp.renameTo(file)) Log.w(CastHook.TAG, "Could not save the converter key");
        //noinspection ResultOfMethodCallIgnored
        temp.delete();
        key = read(file);
        if (valid(key)) cachedKey = key;
        return key;
    }

    /** A saved key is only replaced when it is missing or too short, so a valid one is kept in memory. */
    private static boolean valid(String key) {
        return key != null && key.length() >= 32;
    }

    static File logFile(Context context) {
        return new File(context.getCacheDir(), LOG_FILE);
    }

    /** The end of the converter's log (ffmpeg's errors), for the error details. */
    static String logTail(Context context, int maxChars) {
        File file = logFile(context);
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            long start = Math.max(0, in.length() - maxChars);
            in.seek(start);
            byte[] bytes = new byte[(int) (in.length() - start)];
            in.readFully(bytes);
            String text = new String(bytes, StandardCharsets.UTF_8).trim();
            return text.isEmpty() ? null : text;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Whether the stream's audio needs converting for a Chromecast, from the streams that Stremio's
     * server reports at {@code /hlsv2/probe} (ffprobe).
     *
     * @return Null if it does, else why not.
     */
    static String whyNotConvert(String probeJson) {
        try {
            org.json.JSONArray streams = new org.json.JSONObject(probeJson).getJSONArray("streams");
            String audio = null;
            boolean video = false;
            for (int i = 0; i < streams.length(); i++) {
                org.json.JSONObject stream = streams.getJSONObject(i);
                String track = stream.optString("track");
                if ("video".equals(track)) video = true;
                if (audio == null && "audio".equals(track)) audio = stream.optString("codec");
            }
            if (!video) return "the stream has no video";
            if (audio == null) return "the stream has no audio";
            if (contains(CHROMECAST_AUDIO, audio)) return "not needed, the audio is " + audio;
            return null;
        } catch (org.json.JSONException e) {
            return "could not read the stream's codecs";
        }
    }

    /** The stream's length from the probe, in ms; 0 if unknown. */
    static long durationMs(String probeJson) {
        try {
            double seconds = new org.json.JSONObject(probeJson).getJSONObject("format").optDouble("duration", 0);
            return seconds > 0 && !Double.isInfinite(seconds) && !Double.isNaN(seconds) ? (long) (seconds * 1000) : 0;
        } catch (org.json.JSONException e) {
            return 0;
        }
    }

    /** The result of {@link #checkCodecs}. */
    static final class Codecs {
        /** Null if the audio should be converted, else why not. */
        final String whyNot;
        final long durationMs;

        Codecs(String whyNot, long durationMs) {
            this.whyNot = whyNot;
            this.durationMs = durationMs;
        }
    }

    /** Asks Stremio's server (on the phone) which codecs the stream has, and its length. */
    static Codecs checkCodecs(String sourceUrl) {
        String[] body = new String[1];
        String problem = httpGet(MediaUrls.probeUrl(sourceUrl), body);
        if (problem != null) return new Codecs("the server could not read the stream (" + problem + ")", 0);
        return new Codecs(whyNotConvert(body[0]), durationMs(body[0]));
    }

    /**
     * Where the converted stream for this start begins, in ms of the original: ffmpeg starts at the
     * keyframe before the start (the video is copied, so it cannot cut elsewhere).
     *
     * @return The time, or -1 if the converter could not tell.
     */
    static long convertStartMs(String sourceUrl, String key, long startMs) {
        if (startMs <= 0) return 0;
        String[] body = new String[1];
        String problem = httpGet(MediaUrls.convertStartUrl(sourceUrl, key, startMs), body);
        if (problem != null) return -1;
        try {
            return Math.round(Double.parseDouble(body[0].trim()) * 1000);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Whether the converter answers on this phone. */
    static boolean ping() {
        String[] body = new String[1];
        return httpGet(MediaUrls.convertPingUrl(), body) == null && "ok".equals(body[0]);
    }

    /**
     * Asks the converter for the stream at {@code convertUrl}, over Wi-Fi as the Chromecast will,
     * and reads its start: a Matroska header and then video and audio data.
     *
     * @return Null if it streams, else what went wrong (with ffmpeg's last messages).
     */
    static String checkConverted(Context context, String convertUrl) {
        String[] head = new String[1];
        String problem = get(convertUrl, MediaUrls.lanNetwork(context), head, 256 * 1024);
        if (problem == null) {
            byte[] start = head[0].getBytes(StandardCharsets.ISO_8859_1);
            if (start.length < 4 || (start[0] & 0xff) != 0x1A || (start[1] & 0xff) != 0x45
                    || (start[2] & 0xff) != 0xDF || (start[3] & 0xff) != 0xA3) {
                problem = "the converter sent no video";
            } else if (start.length < 64 * 1024) {
                problem = "the converted stream ended after " + start.length / 1024 + " KB";
            }
        }
        if (problem == null) return null;
        String log = logTail(context, 600);
        return log == null ? problem : problem + "\nffmpeg: " + log;
    }

    /**
     * A GET with a long read timeout (opening a torrent at a new position takes a while).
     *
     * @param maxBytes Read at most this much into {@code body} (as ISO-8859-1) and close; 0 to read it all as UTF-8.
     * @return Null if it worked, else what went wrong.
     */
    private static String get(String address, android.net.Network network, String[] body, int maxBytes) {
        try {
            java.net.URL url = new java.net.URL(address);
            java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                    (network != null ? network.openConnection(url) : url.openConnection());
            try {
                c.setConnectTimeout(5000);
                c.setReadTimeout(45_000);
                int code = c.getResponseCode();
                if (code >= 400) {
                    String error = readAll(c.getErrorStream(), 300, StandardCharsets.UTF_8);
                    return "HTTP " + code + (error == null || error.isEmpty() ? "" : ": " + error.trim());
                }
                String text = readAll(c.getInputStream(), maxBytes > 0 ? maxBytes : 1 << 20,
                        maxBytes > 0 ? StandardCharsets.ISO_8859_1 : StandardCharsets.UTF_8);
                if (body != null) body[0] = text == null ? "" : text;
                return null;
            } finally {
                c.disconnect();
            }
        } catch (IOException | RuntimeException e) {
            return e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
        }
    }

    private static String readAll(java.io.InputStream in, int max, java.nio.charset.Charset charset) throws IOException {
        if (in == null) return null;
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[16 * 1024];
        try (java.io.InputStream stream = in) {
            for (int read; out.size() < max && (read = stream.read(buffer, 0, Math.min(buffer.length, max - out.size()))) >= 0; ) {
                out.write(buffer, 0, read);
            }
        }
        return new String(out.toByteArray(), charset);
    }

    private static String read(File file) {
        if (!file.isFile()) return null;
        try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
            byte[] bytes = new byte[(int) Math.min(file.length(), 256)];
            int n = in.read(bytes);
            return n > 0 ? new String(bytes, 0, n, StandardCharsets.US_ASCII).trim() : null;
        } catch (IOException e) {
            return null;
        }
    }

    private static boolean contains(String[] values, String value) {
        for (String v : values) if (v.equals(value)) return true;
        return false;
    }

    private static File binary(Context context, String name) {
        ApplicationInfo info = context.getApplicationInfo();
        if (info == null || info.nativeLibraryDir == null) return null;
        File file = new File(info.nativeLibraryDir, name);
        return file.isFile() && file.canExecute() ? file : null;
    }
}
