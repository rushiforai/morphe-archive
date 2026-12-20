package io.github.sabopura.violatv.playback;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;

/**
 * Manages the on-device Cohere Transcribe 2.0 Nano quantized GGUF models and Silero VAD v6.2 GGUF
 * inside ViolaTV's own no-backup files directory, with redirect-following HTTPS download, progress
 * reporting, SHA-256 verification, and atomic installation.
 */
public final class AsrModels {
    public static final String ID_Q4 = "q4";
    public static final String ID_Q8 = "q8";
    public static final String ID_VAD = "vad";

    public static final class Spec {
        public final String id;
        public final String fileName;
        public final String displayName;
        public final String url;
        public final long sizeBytes;
        public final String sha256;

        Spec(String id, String fileName, String displayName, String url, long sizeBytes, String sha256) {
            this.id = id;
            this.fileName = fileName;
            this.displayName = displayName;
            this.url = url;
            this.sizeBytes = sizeBytes;
            this.sha256 = sha256;
        }
    }

    public static final Spec Q4 = new Spec(
            ID_Q4,
            "cohere-transcribe-2.0-nano-Q4_K_M.gguf",
            "Cohere Transcribe 2.0 Nano (Q4_K_M)",
            "https://huggingface.co/handy-computer/cohere-transcribe-2.0-nano-gguf/resolve/main/cohere-transcribe-2.0-nano-Q4_K_M.gguf?download=true",
            334_728_224L,
            "96685bb54510d43e6cd7c729d02931a232466721cc4de3cec5d5d4f3438bcf81");

    public static final Spec Q8 = new Spec(
            ID_Q8,
            "cohere-transcribe-2.0-nano-Q8_0.gguf",
            "Cohere Transcribe 2.0 Nano (Q8_0)",
            "https://huggingface.co/handy-computer/cohere-transcribe-2.0-nano-gguf/resolve/main/cohere-transcribe-2.0-nano-Q8_0.gguf?download=true",
            527_797_280L,
            "2afb16bce03e75f2c25aefc3dbc0eaba8734a98a6ddb3bba50147d6b6fcbcd89");

    public static final Spec VAD = new Spec(
            ID_VAD,
            "silero-vad-v6.2-F32.gguf",
            "Silero VAD v6.2",
            "https://huggingface.co/handy-computer/silero-vad-v6.2-gguf/resolve/main/silero-vad-v6.2-F32.gguf?download=true",
            1_241_056L,
            "0d871a800c420fdd5d1b17a3aea4296d1c39608f0ff4a9295eb76457eb1c88e6");

    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 6;
    private static final String DIR_NAME = "violatv_asr_models";

    static final long[] VAD_BACKOFF_MS = {30_000L, 120_000L, 600_000L};

    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    static Consumer<Runnable> post = MAIN::post;
    static LongSupplier clock = SystemClock::elapsedRealtime;
    static Predicate<Context> online = Retry::online;

    private static volatile boolean downloading;
    private static volatile long downloadedBytes;
    private static volatile long totalBytes;
    private static volatile boolean verifying;
    private static volatile String lastError = "";
    private static final AtomicBoolean cancelFlag = new AtomicBoolean(false);
    static final AtomicBoolean vadBusy = new AtomicBoolean(false);
    static volatile int vadFailures;
    static volatile long vadRetryAt;

    private AsrModels() {
    }

    public static Spec spec(String id) {
        if (ID_VAD.equals(id)) return VAD;
        return ID_Q8.equals(id) ? Q8 : Q4;
    }

    public static File modelsDir(Context context) {
        File base = context.getNoBackupFilesDir();
        if (base == null) base = context.getFilesDir();
        File dir = new File(base, DIR_NAME);
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static File modelFile(Context context, Spec spec) {
        return new File(modelsDir(context), spec.fileName);
    }

    public static boolean isInstalled(Context context, Spec spec) {
        if (context == null || spec == null) return false;
        File f = modelFile(context, spec);
        return f.isFile() && f.length() == spec.sizeBytes;
    }

    public static File resolveActive(Context context, String preferredId) {
        if (context == null) return null;
        Spec first = spec(preferredId);
        if (isInstalled(context, first)) return modelFile(context, first);
        Spec other = first == Q4 ? Q8 : Q4;
        if (isInstalled(context, other)) return modelFile(context, other);
        return null;
    }

    public static boolean isDownloading() {
        return downloading;
    }

    public static boolean isVerifying() {
        return verifying;
    }

    public static int progressPercent() {
        long tot = totalBytes;
        if (tot <= 0L) return 0;
        return (int) Math.min(100L, Math.max(0L, (downloadedBytes * 100L) / tot));
    }

    public static long downloadedBytes() {
        return downloadedBytes;
    }

    public static long totalBytes() {
        return totalBytes;
    }

    public static String lastError() {
        return lastError;
    }

    public static void addListener(Runnable listener) {
        if (listener != null) LISTENERS.addIfAbsent(listener);
    }

    public static void removeListener(Runnable listener) {
        if (listener != null) LISTENERS.remove(listener);
    }

    private static void notifyListeners() {
        post.accept(() -> {
            for (Runnable r : LISTENERS) {
                try {
                    r.run();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void cancelDownload() {
        cancelFlag.set(true);
    }

    public static boolean deleteModel(Context context, Spec spec) {
        if (context == null || spec == null) return false;
        File f = modelFile(context, spec);
        File part = new File(f.getParentFile(), spec.fileName + ".part");
        boolean ok = (!f.exists() || f.delete()) & (!part.exists() || part.delete());
        if ((spec == Q4 || spec == Q8) && !isInstalled(context, Q4) && !isInstalled(context, Q8)) {
            File vf = modelFile(context, VAD);
            File vpart = new File(vf.getParentFile(), VAD.fileName + ".part");
            if (vf.exists()) vf.delete();
            if (vpart.exists()) vpart.delete();
        }
        vadFailures = 0;
        vadRetryAt = 0L;
        lastError = "";
        notifyListeners();
        return ok;
    }

    public static void startDownload(Context context, Spec spec) {
        if (context == null || spec == null) return;
        synchronized (AsrModels.class) {
            if (downloading) return;
            downloading = true;
            downloadedBytes = 0L;
            totalBytes = spec.sizeBytes;
            verifying = false;
            lastError = "";
            cancelFlag.set(false);
        }
        notifyListeners();
        final Context app = context.getApplicationContext();
        Thread t = new Thread(() -> runDownload(app, spec), "ViolaTV asr-download");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Transparently downloads and SHA-256-verifies Silero VAD v6.2 in the background when a user who
     * already installed Q4/Q8 in an earlier version starts local captions.
     */
    public static void ensureVadAsync(Context context) {
        if (context == null || isInstalled(context, VAD)) return;
        if (clock.getAsLong() < vadRetryAt || !online.test(context)) return;
        if (!vadBusy.compareAndSet(false, true)) return;
        final Context app = context.getApplicationContext();
        Thread t = new Thread(() -> {
            try {
                if (!isInstalled(app, VAD) && !download(app, VAD, false)) {
                    int idx = Math.min(vadFailures, VAD_BACKOFF_MS.length - 1);
                    vadRetryAt = clock.getAsLong() + VAD_BACKOFF_MS[idx];
                    vadFailures++;
                }
            } finally {
                vadBusy.set(false);
            }
        }, "ViolaTV vad-download");
        t.setDaemon(true);
        t.start();
    }

    static void runDownload(Context app, Spec spec) {
        cancelFlag.set(false);
        try {
            boolean ok = download(app, spec, true);
            if (ok && (spec == Q4 || spec == Q8) && !cancelFlag.get() && !isInstalled(app, VAD)
                    && vadBusy.compareAndSet(false, true)) {
                try {
                    download(app, VAD, false);
                } finally {
                    vadBusy.set(false);
                }
            }
        } finally {
            downloading = false;
            verifying = false;
            notifyListeners();
        }
    }

    static boolean download(Context app, Spec spec, boolean trackUi) {
        File dest = modelFile(app, spec);
        File part = new File(dest.getParentFile(), spec.fileName + ".part");
        boolean completed = false;
        String failure = "";
        try {
            HttpURLConnection conn = openFollowingRedirects(spec.url);
            try {
                long len = conn.getContentLengthLong();
                if (trackUi) {
                    totalBytes = len > 0 ? len : spec.sizeBytes;
                }
                MessageDigest sha = MessageDigest.getInstance("SHA-256");
                byte[] buf = new byte[64 * 1024];
                long got = 0L;
                long lastNotify = 0L;
                try (InputStream in = new BufferedInputStream(conn.getInputStream());
                     FileOutputStream out = new FileOutputStream(part)) {
                    int n;
                    while ((n = in.read(buf)) >= 0) {
                        if (trackUi && cancelFlag.get()) {
                            throw new IOException("cancelled");
                        }
                        if (n == 0) continue;
                        out.write(buf, 0, n);
                        sha.update(buf, 0, n);
                        got += n;
                        if (trackUi) {
                            downloadedBytes = got;
                            long now = System.nanoTime();
                            if (now - lastNotify >= 250_000_000L) {
                                lastNotify = now;
                                notifyListeners();
                            }
                        }
                    }
                    out.getFD().sync();
                }
                if (trackUi) {
                    verifying = true;
                    notifyListeners();
                }
                String actual = toHex(sha.digest());
                if (!spec.sha256.equalsIgnoreCase(actual)) {
                    throw new IOException("SHA-256 mismatch");
                }
                if (dest.exists()) dest.delete();
                if (!part.renameTo(dest)) {
                    throw new IOException("Could not move model into place");
                }
                completed = true;
                vadFailures = 0;
                vadRetryAt = 0L;
                if (trackUi) {
                    lastError = "";
                }
            } finally {
                conn.disconnect();
            }
        } catch (Throwable error) {
            failure = error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
        } finally {
            if (!completed) {
                part.delete();
                if (!"cancelled".equals(failure) && !failure.isEmpty()) {
                    if (trackUi) {
                        lastError = failure;
                    }
                    Log.w(Guard.TAG, "ASR model download failed (" + spec.id + "): " + failure);
                }
            }
        }
        return completed;
    }

    interface Opener {
        HttpURLConnection open(URL url) throws IOException;
    }

    static Opener opener = AsrModels::openConnection;

    static HttpURLConnection openConnection(URL url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        return conn;
    }

    static HttpURLConnection openFollowingRedirects(String initialUrl) throws IOException {
        String current = initialUrl;
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            URL url = new URL(current);
            if (!"https".equalsIgnoreCase(url.getProtocol())) {
                throw new IOException("Refused non-HTTPS redirect");
            }
            HttpURLConnection conn = opener.open(url);
            conn.setRequestProperty("User-Agent", "ViolaTV");
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) throw new IOException("Redirect without Location");
                current = new URL(url, loc).toString();
                continue;
            }
            if (code < 200 || code >= 300) {
                conn.disconnect();
                throw new IOException("HTTP " + code);
            }
            return conn;
        }
        throw new IOException("Too many redirects");
    }

    static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
        }
        return sb.toString();
    }

    static String formatMiB(long bytes) {
        return String.format(Locale.ROOT, "%.0f MiB", bytes / (1024.0 * 1024.0));
    }
}
