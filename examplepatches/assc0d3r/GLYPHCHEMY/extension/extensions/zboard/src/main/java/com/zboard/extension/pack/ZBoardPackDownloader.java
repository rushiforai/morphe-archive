package com.zboard.extension.pack;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * User-initiated HTTPS-only font & emoji pack downloader for Z-Board.
 * Pure Android SDK HttpURLConnection — zero OkHttp, zero telemetry, zero background fetches.
 * Validates font magic bytes and Typeface.createFromFile before atomic rename.
 */
public final class ZBoardPackDownloader {
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 5;
    private static final long MAX_BYTES = 45L * 1024L * 1024L;

    private static final ExecutorService EXEC = createIdleTimeoutExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static ExecutorService createIdleTimeoutExecutor() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                1, 1, 15L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(),
                r -> {
                    Thread t = new Thread(r, "ZBoardPackDL");
                    t.setDaemon(true);
                    return t;
                });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    public interface Callback {
        void onProgress(int percent);
        void onSuccess(File savedFile);
        void onError(String message);
    }

    public static final class CancelToken {
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        public void cancel() { cancelled.set(true); }
    }

    private ZBoardPackDownloader() {}

    public static CancelToken downloadPack(Context context, String urlStr, String packId,
                                           boolean isEmojiPack, Callback callback) {
        CancelToken token = new CancelToken();
        if (urlStr == null || !urlStr.startsWith("https://")) {
            MAIN.post(() -> callback.onError("Only HTTPS URLs are allowed"));
            return token;
        }
        File dir = new File(context.getFilesDir(), isEmojiPack ? "zboard_emoji_packs" : "zboard_fonts");
        EXEC.execute(() -> runDownload(dir, urlStr, packId, token, callback));
        return token;
    }

    private static void runDownload(File dir, String initialUrl, String packId,
                                    CancelToken token, Callback callback) {
        if (!dir.exists() && !dir.mkdirs()) {
            MAIN.post(() -> callback.onError("Cannot create storage folder"));
            return;
        }
        File tmp = new File(dir, ".tmp_" + packId + "_" + System.currentTimeMillis());
        HttpURLConnection conn = null;
        try {
            String currentUrl = initialUrl;
            int code = -1;
            for (int r = 0; r <= MAX_REDIRECTS; r++) {
                if (token.cancelled.get()) {
                    tmp.delete();
                    return;
                }
                if (!currentUrl.startsWith("https://")) {
                    MAIN.post(() -> callback.onError("Redirect blocked: non-HTTPS"));
                    return;
                }
                conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setRequestProperty("Accept-Encoding", "identity");
                code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    if (loc == null || loc.isEmpty()) {
                        MAIN.post(() -> callback.onError("Invalid redirect"));
                        return;
                    }
                    currentUrl = new URL(new URL(currentUrl), loc).toString();
                    continue;
                }
                break;
            }
            if (code != 200 || conn == null) {
                final int finalCode = code;
                MAIN.post(() -> callback.onError("Download failed: HTTP " + finalCode));
                return;
            }

            long total = conn.getContentLengthLong();
            if (total > MAX_BYTES) {
                MAIN.post(() -> callback.onError("File exceeds 45 MB limit"));
                return;
            }

            byte[] header = new byte[4];
            int headerRead = 0;
            long written = 0;
            int lastPct = -1;
            try (InputStream in = conn.getInputStream();
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (token.cancelled.get()) {
                        tmp.delete();
                        return;
                    }
                    if (headerRead < 4) {
                        int copy = Math.min(4 - headerRead, n);
                        System.arraycopy(buf, 0, header, headerRead, copy);
                        headerRead += copy;
                    }
                    written += n;
                    if (written > MAX_BYTES) {
                        tmp.delete();
                        MAIN.post(() -> callback.onError("File exceeds 45 MB limit"));
                        return;
                    }
                    out.write(buf, 0, n);
                    if (total > 0) {
                        int pct = (int) Math.min(100, (written * 100L) / total);
                        if (pct != lastPct) {
                            lastPct = pct;
                            final int p = pct;
                            MAIN.post(() -> callback.onProgress(p));
                        }
                    }
                }
            }

            if (headerRead >= 4 && ZBoardFontInspector.isZipHeader(header)) {
                File extractDir = new File(dir, ".zip_tmp_" + System.currentTimeMillis());
                try {
                    File extracted = ZBoardFontInspector.extractFontFromZip(tmp, extractDir, dir.getName().contains("emoji"));
                    tmp.delete();
                    if (extracted == null) {
                        MAIN.post(() -> callback.onError("No .ttf/.otf found in zip"));
                        return;
                    }
                    Typeface tf = Typeface.createFromFile(extracted);
                    if (tf == null) {
                        extracted.delete();
                        MAIN.post(() -> callback.onError("Extracted font failed validation"));
                        return;
                    }
                    File target = new File(dir, packId.replaceAll("[^A-Za-z0-9._-]", "_") + ".ttf");
                    if (target.exists()) target.delete();
                    if (!extracted.renameTo(target)) {
                        extracted.delete();
                        MAIN.post(() -> callback.onError("Failed to save extracted font"));
                        return;
                    }
                    MAIN.post(() -> callback.onSuccess(target));
                    return;
                } finally {
                    File[] leftovers = extractDir.listFiles();
                    if (leftovers != null) for (File f : leftovers) f.delete();
                    extractDir.delete();
                }
            }

            if (headerRead < 4 || !isValidFontMagic(header)) {
                tmp.delete();
                MAIN.post(() -> callback.onError("Invalid font file"));
                return;
            }

            Typeface tf = Typeface.createFromFile(tmp);
            if (tf == null) {
                tmp.delete();
                MAIN.post(() -> callback.onError("Font failed Android validation"));
                return;
            }

            File target = new File(dir, packId.replaceAll("[^A-Za-z0-9._-]", "_") + ".ttf");
            if (target.exists()) target.delete();
            if (!tmp.renameTo(target)) {
                tmp.delete();
                MAIN.post(() -> callback.onError("Failed to save font file"));
                return;
            }
            MAIN.post(() -> callback.onSuccess(target));
        } catch (Exception e) {
            tmp.delete();
            String msg = e.getMessage() == null ? "Offline — check internet" : e.getMessage();
            MAIN.post(() -> callback.onError(msg));
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static boolean isValidFontMagic(byte[] h) {
        if (h == null || h.length < 4) return false;
        // TrueType: 00 01 00 00
        if (h[0] == 0x00 && h[1] == 0x01 && h[2] == 0x00 && h[3] == 0x00) return true;
        // OpenType CFF: OTTO
        if (h[0] == 'O' && h[1] == 'T' && h[2] == 'T' && h[3] == 'O') return true;
        // Apple TrueType: true
        if (h[0] == 't' && h[1] == 'r' && h[2] == 'u' && h[3] == 'e') return true;
        // Type 1: typ1
        if (h[0] == 't' && h[1] == 'y' && h[2] == 'p' && h[3] == '1') return true;
        return false;
    }
}
