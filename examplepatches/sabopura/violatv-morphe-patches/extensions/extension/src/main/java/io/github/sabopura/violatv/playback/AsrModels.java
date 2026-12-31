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
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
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

    private static volatile Spec downloading;
    private static volatile long downloadedBytes;
    private static volatile long totalBytes;
    private static volatile boolean verifying;
    private static volatile String lastError = "";
    private static final Download foreground = new Download();
    static volatile Download vadDownload;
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

    static Spec available(Context context, String preferredId) {
        if (context == null) return null;
        Spec first = spec(preferredId);
        if (isInstalled(context, first)) return first;
        Spec other = first == Q4 ? Q8 : Q4;
        return isInstalled(context, other) ? other : null;
    }

    public static File resolveActive(Context context, String preferredId) {
        Spec selected = available(context, preferredId);
        return selected == null ? null : modelFile(context, selected);
    }

    static boolean downloadingVad() {
        return downloading == VAD || vadDownload == foreground || (downloading == null && vadDownload != null);
    }

    public static boolean isDownloading() {
        return downloading != null;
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

    /** A speech model and a background VAD request can run together. Each owns only its connection. */
    static final class Download {
        volatile boolean cancelled;
        final AtomicReference<HttpURLConnection> connection = new AtomicReference<>();

        void cancel() {
            cancelled = true;
            HttpURLConnection conn = connection.getAndSet(null);
            if (conn == null) return;
            // Android may wait for the socket while disconnecting. Keep it off the UI thread.
            Thread closer = new Thread(() -> {
                try {
                    conn.disconnect();
                } catch (RuntimeException ignored) {
                    // The worker also checks cancelled before it writes or installs anything.
                }
            }, "ViolaTV asr-cancel");
            closer.setDaemon(true);
            closer.start();
        }

        void close(HttpURLConnection conn) {
            if (connection.compareAndSet(conn, null)) conn.disconnect();
        }
    }

    static boolean cancelling() {
        return foreground.cancelled;
    }

    public static synchronized void cancelDownload() {
        if (downloading == null || foreground.cancelled) return;
        foreground.cancel();
        notifyListeners();
    }

    public static synchronized boolean deleteModel(Context context, Spec spec) {
        if (context == null || spec == null) return false;
        if (downloading == spec) foreground.cancel();
        File f = modelFile(context, spec);
        File part = new File(f.getParentFile(), spec.fileName + ".part");
        boolean ok = (!f.exists() || f.delete()) & (!part.exists() || part.delete());
        if (spec == VAD || ((spec == Q4 || spec == Q8) && !hasSpeechModel(context))) {
            if (vadDownload != null) vadDownload.cancel();
            if (downloading == VAD) foreground.cancel();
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

    private static boolean hasSpeechModel(Context app) {
        return isInstalled(app, Q4) || isInstalled(app, Q8);
    }

    public static void startDownload(Context context, Spec spec) {
        if (context == null || spec == null) return;
        synchronized (AsrModels.class) {
            if (isDownloading() || (spec == VAD && vadDownload != null)) return;
            downloading = spec;
            downloadedBytes = 0L;
            totalBytes = spec.sizeBytes;
            verifying = false;
            lastError = "";
            foreground.cancelled = false;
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
    public static synchronized void ensureVadAsync(Context context) {
        if (context == null || isDownloading() || vadDownload != null || isInstalled(context, VAD)) return;
        if (clock.getAsLong() < vadRetryAt || !online.test(context)) return;
        if (!hasSpeechModel(context)) return;
        vadDownload = new Download();
        final Context app = context.getApplicationContext();
        Thread t = new Thread(() -> downloadVad(app), "ViolaTV vad-download");
        t.setDaemon(true);
        t.start();
    }

    private static void downloadVad(Context app) {
        boolean ok = false;
        try {
            notifyListeners();
            ok = download(app, VAD, false);
        } finally {
            synchronized (AsrModels.class) {
                if (!ok && !vadDownload.cancelled) {
                    int idx = Math.min(vadFailures, VAD_BACKOFF_MS.length - 1);
                    vadRetryAt = clock.getAsLong() + VAD_BACKOFF_MS[idx];
                    vadFailures++;
                }
                vadDownload = null;
            }
            if (!isDownloading()) notifyListeners();
        }
    }

    static void runDownload(Context app, Spec spec) {
        try {
            if (!download(app, spec, true) || (spec != Q4 && spec != Q8)) return;
            synchronized (AsrModels.class) {
                if (foreground.cancelled || vadDownload != null || isInstalled(app, VAD)) return;
                vadDownload = foreground;
            }
            downloadVad(app);
        } finally {
            synchronized (AsrModels.class) {
                foreground.cancelled = false;
                verifying = false;
                downloading = null;
            }
            notifyListeners();
        }
    }

    private static final class DownloadError extends IOException {
        DownloadError(String message) {
            super(message);
        }
    }

    private static boolean download(Context app, Spec spec, boolean trackUi) {
        Download job = trackUi ? foreground : vadDownload;
        File dest = modelFile(app, spec);
        File part = new File(dest.getParentFile(), spec.fileName + ".part");
        boolean completed = false;
        try {
            if (job.cancelled) return false;
            Files.deleteIfExists(part.toPath());
            if (dest.getParentFile().getUsableSpace() < spec.sizeBytes) {
                throw new DownloadError(Notice.text("Not enough storage", "空き容量が不足しています"));
            }
            long deadline = clock.getAsLong() + (spec == VAD ? TimeUnit.MINUTES.toMillis(5) : TimeUnit.HOURS.toMillis(2));
            HttpURLConnection conn = openFollowingRedirects(spec.url, job);
            try {
                long len = conn.getContentLengthLong();
                if (len >= 0 && len != spec.sizeBytes) {
                    throw new DownloadError(Notice.text("Unexpected model size", "モデルのサイズが一致しません"));
                }
                MessageDigest sha = MessageDigest.getInstance("SHA-256");
                byte[] buf = new byte[64 * 1024];
                long got = 0L;
                long lastNotify = 0L;
                try (InputStream in = new BufferedInputStream(conn.getInputStream());
                     FileOutputStream out = new FileOutputStream(part)) {
                    while (true) {
                        int n = in.read(buf);
                        if (job.cancelled) return false;
                        if (clock.getAsLong() >= deadline) {
                            throw new DownloadError(Notice.text("Download timed out", "ダウンロードがタイムアウトしました"));
                        }
                        if (n < 0) break;
                        if (n == 0) continue;
                        if (n > spec.sizeBytes - got) {
                            throw new DownloadError(Notice.text("Model is too large", "モデルが予定のサイズを超えました"));
                        }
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
                    if (got != spec.sizeBytes) {
                        throw new DownloadError(Notice.text("Incomplete model", "モデルの取得が途中で終了しました"));
                    }
                    out.getFD().sync();
                }
                if (trackUi) {
                    verifying = true;
                    notifyListeners();
                }
                String actual = toHex(sha.digest());
                if (!spec.sha256.equalsIgnoreCase(actual)) {
                    throw new DownloadError(Notice.text("SHA-256 mismatch", "SHA-256 が一致しません"));
                }
                synchronized (AsrModels.class) {
                    if (job.cancelled) return false;
                    try {
                        Files.move(part.toPath(), dest.toPath(), StandardCopyOption.ATOMIC_MOVE);
                    } catch (IOException error) {
                        throw new DownloadError(Notice.text("Could not move model into place", "モデルを保存できませんでした"));
                    }
                    completed = true;
                    vadFailures = 0;
                    vadRetryAt = 0L;
                    if (trackUi) lastError = "";
                }
            } finally {
                job.close(conn);
            }
        } catch (Throwable error) {
            if (!completed) reportFailure(spec, trackUi, job, error);
        } finally {
            if (!completed) part.delete();
        }
        return completed;
    }

    // Serialize the cancellation check and error update with deleteModel, which clears the error.
    private static synchronized void reportFailure(Spec spec, boolean trackUi, Download job, Throwable error) {
        if (job.cancelled) return;
        String failure = error instanceof DownloadError ? error.getMessage() : error.getClass().getSimpleName();
        if (trackUi) lastError = failure;
        Log.w(Guard.TAG, "ASR model download failed (" + spec.id + "): " + failure);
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

    static HttpURLConnection openFollowingRedirects(String initialUrl, Download job) throws IOException {
        URL url = new URL(initialUrl);
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            String host = url.getHost().toLowerCase(Locale.ROOT);
            if (!"https".equals(url.getProtocol()) || !url.getHost().equals(url.getAuthority())
                    || !("huggingface.co".equals(host) || "us.aws.cdn.hf.co".equals(host))) {
                throw new DownloadError(Notice.text("Untrusted HTTPS destination", "許可のない HTTPS 接続先です"));
            }
            HttpURLConnection conn = opener.open(url);
            boolean accepted = false;
            job.connection.set(conn);
            try {
                if (job.cancelled) throw new InterruptedIOException();
                conn.setRequestProperty("User-Agent", "ViolaTV");
                int code = conn.getResponseCode();
                if (job.cancelled) throw new InterruptedIOException();
                if (code == HttpURLConnection.HTTP_OK) {
                    accepted = true;
                    return conn;
                }
                if (code != 301 && code != 302 && code != 303 && code != 307 && code != 308) {
                    throw new DownloadError("HTTP " + code);
                }
                String loc = conn.getHeaderField("Location");
                if (loc == null || loc.isEmpty()) {
                    throw new DownloadError(Notice.text("Redirect without Location", "転送先の Location がありません"));
                }
                url = new URL(url, loc);
            } finally {
                if (!accepted) job.close(conn);
            }
        }
        throw new DownloadError(Notice.text("Too many redirects", "転送回数が上限を超えました"));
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
