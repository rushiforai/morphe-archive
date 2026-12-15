/*
 * Tier 4 on-device Bangladeshi Whisper / Sherpa-ONNX & ByT5 GER model pack manager.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Downloads, SHA-256 verifies, stages atomically, and manages on-device Bangladeshi Whisper
 * (Sherpa-ONNX) and Bangla ByT5 GER model packs strictly under {@code <filesDir>/rambler-asr-models/}
 * (never {@code rambler-neural/}).
 */
public final class RamblerDirectAsrModelManager {
    private static final String TAG = "RamblerAsrModels";

    public static final String MODELS_DIR_NAME = "rambler-asr-models";
    public static final String ENGINE_SHERPA_ONNX_WHISPER_BN = "sherpa_onnx_whisper_bn";
    public static final String ENGINE_BYT5_GER_ONNX = "byt5_ger_onnx";
    public static final String NATIVE_LIBRARY_FILE = "libsherpa-onnx-jni.so";

    public static final long MAX_PACK_BYTES = 1024L * 1024L * 1024L;
    private static final long MAX_EXTRACTED_BYTES = 1536L * 1024L * 1024L;
    private static final int MAX_ZIP_ENTRIES = 128;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 5;
    private static final String VERIFIED_MARKER_FILE = ".verified.sha256";

    private static final Set<String> ALLOWED_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "github.com", "objects.githubusercontent.com", "release-assets.githubusercontent.com",
            "huggingface.co", "cdn-lfs.huggingface.co", "cdn-lfs-us-1.huggingface.co",
            "cdn-lfs-eu-1.huggingface.co")));

    /** Descriptor for a downloadable Bangladeshi ASR or Neural GER model pack. */
    public static final class ModelPackDescriptor {
        public final String id, displayName, engineType, downloadUrl, sha256, description;
        public final long sizeBytes;
        public final List<String> requiredFiles;

        public ModelPackDescriptor(
                String id, String displayName, String engineType, long sizeBytes,
                String downloadUrl, String sha256, List<String> requiredFiles, String description) {
            this.id = id == null ? "" : id.trim();
            this.displayName = displayName == null ? "" : displayName.trim();
            this.engineType = engineType == null ? "" : engineType.trim();
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.downloadUrl = downloadUrl == null ? "" : downloadUrl.trim();
            this.sha256 = sha256 == null ? "" : sha256.trim().toLowerCase(Locale.US);
            this.requiredFiles = requiredFiles == null ? Collections.emptyList()
                    : Collections.unmodifiableList(Arrays.asList(requiredFiles.toArray(new String[0])));
            this.description = description == null ? "" : description.trim();
        }

        public boolean hasValidSha256() { return isValidSha256(sha256); }
    }

    /** Immutable download progress snapshot that survives Activity rotation cleanly. */
    public static final class DownloadProgressSnapshot {
        public final String packId, statusMessage, errorMessage;
        public final boolean inProgress, verifying, completed;
        public final int percent;
        public final long downloadedBytes, totalBytes;

        public DownloadProgressSnapshot(
                String packId, boolean inProgress, boolean verifying, int percent,
                long downloadedBytes, long totalBytes, String statusMessage,
                String errorMessage, boolean completed) {
            this.packId = packId == null ? "" : packId;
            this.inProgress = inProgress;
            this.verifying = verifying;
            this.percent = Math.max(0, Math.min(100, percent));
            this.downloadedBytes = Math.max(0L, downloadedBytes);
            this.totalBytes = Math.max(0L, totalBytes);
            this.statusMessage = statusMessage == null ? "" : statusMessage;
            this.errorMessage = errorMessage;
            this.completed = completed;
        }
    }

    public interface DownloadCallback {
        void onProgress(DownloadProgressSnapshot snapshot);
        void onCompleted(ModelPackDescriptor pack, File packDir, String verifiedSha256);
        void onError(String packId, String message);
    }

    public interface ProgressListener {
        void onSnapshotChanged(DownloadProgressSnapshot snapshot);
    }

    /** Opened download stream abstraction enabling deterministic offline testing. */
    public static final class OpenedStream implements Closeable {
        public final InputStream inputStream;
        public final long contentLength;
        public final String finalUrl;
        private final Closeable closer;

        public OpenedStream(InputStream inputStream, long contentLength, String finalUrl, Closeable closer) {
            this.inputStream = inputStream;
            this.contentLength = contentLength;
            this.finalUrl = finalUrl;
            this.closer = closer;
        }

        @Override
        public void close() throws IOException {
            try { if (inputStream != null) inputStream.close(); }
            finally { if (closer != null) closer.close(); }
        }
    }

    /** Injectable stream opener for deterministic offline SHA-256 and staging unit tests. */
    public interface DownloadStreamOpener {
        OpenedStream open(String url, AtomicBoolean cancelFlag) throws IOException;
    }

    private static final class DownloadAttempt {
        final String packId;
        final AtomicBoolean cancelled;
        final AtomicReference<HttpURLConnection> connection = new AtomicReference<>();

        DownloadAttempt(String packId, AtomicBoolean externalCancel) {
            this.packId = packId;
            this.cancelled = externalCancel != null ? externalCancel : new AtomicBoolean(false);
        }

        boolean isCancelled() { return cancelled.get(); }
        void setConnection(HttpURLConnection conn) { connection.set(conn); }
        void clearConnection(HttpURLConnection conn) { connection.compareAndSet(conn, null); }

        void cancel() {
            cancelled.set(true);
            HttpURLConnection conn = connection.getAndSet(null);
            if (conn != null) disconnectAsync(conn);
        }
    }

    private static final List<ModelPackDescriptor> CATALOG = Collections.unmodifiableList(Arrays.asList(
            new ModelPackDescriptor(
                    "sherpa-whisper-tiny-bn-bd-int8", "Bangladeshi Whisper Tiny (INT8, Fast)",
                    ENGINE_SHERPA_ONNX_WHISPER_BN, 44L * 1024L * 1024L,
                    "https://github.com/muhib-karim/Rambler-Bangla/releases/download/asr-models-v1/sherpa-whisper-tiny-bn-bd-int8.zip",
                    "", Arrays.asList("encoder.int8.onnx", "decoder.int8.onnx", "tokens.txt"),
                    "Compact INT8 Sherpa-ONNX Whisper pack fine-tuned for spoken Bangladeshi Bangla."),
            new ModelPackDescriptor(
                    "sherpa-whisper-small-bn-bd-int8", "Bangladeshi Whisper Small (INT8, High Accuracy)",
                    ENGINE_SHERPA_ONNX_WHISPER_BN, 148L * 1024L * 1024L,
                    "https://huggingface.co/muhib-karim/rambler-bangla-asr-models/resolve/main/sherpa-whisper-small-bn-bd-int8.zip",
                    "", Arrays.asList("encoder.int8.onnx", "decoder.int8.onnx", "tokens.txt"),
                    "Higher-accuracy INT8 Sherpa-ONNX Whisper pack for Dhaka & regional Bangla + English."),
            new ModelPackDescriptor(
                    "byt5-bn-ger-int8", "Bangla ByT5 Neural GER (INT8)",
                    ENGINE_BYT5_GER_ONNX, 115L * 1024L * 1024L,
                    "https://huggingface.co/muhib-karim/rambler-bangla-asr-models/resolve/main/byt5-bn-ger-int8.zip",
                    "", Arrays.asList("encoder.int8.onnx", "decoder.int8.onnx", "spiece.model"),
                    "On-device byte-level Neural Generative Error Correction pack for Bangla ASR cleanup.")));

    private static final AtomicReference<DownloadAttempt> ACTIVE_ATTEMPT = new AtomicReference<>();
    private static final AtomicReference<DownloadProgressSnapshot> PROGRESS_SNAPSHOT = new AtomicReference<>();
    private static final CopyOnWriteArraySet<ProgressListener> PROGRESS_LISTENERS = new CopyOnWriteArraySet<>();
    private static volatile DownloadStreamOpener streamOpenerOverrideForTesting;

    private RamblerDirectAsrModelManager() {}

    static void setStreamOpenerForTesting(DownloadStreamOpener opener) { streamOpenerOverrideForTesting = opener; }

    static void resetForTesting() {
        cancelDownload();
        streamOpenerOverrideForTesting = null;
        PROGRESS_SNAPSHOT.set(null);
        PROGRESS_LISTENERS.clear();
    }

    public static List<ModelPackDescriptor> getCatalog() { return CATALOG; }

    public static ModelPackDescriptor findPackById(String packId) {
        if (packId == null || packId.trim().isEmpty()) return null;
        String needle = packId.trim();
        for (ModelPackDescriptor pack : CATALOG) if (pack.id.equals(needle)) return pack;
        return null;
    }

    /** Returns {@code new File(ctx.getFilesDir(), "rambler-asr-models")}. Never uses {@code rambler-neural}. */
    public static File getModelsRootDir(Context ctx) {
        if (ctx == null) return null;
        File filesDir = appContextOf(ctx).getFilesDir();
        return filesDir == null ? null : new File(filesDir, MODELS_DIR_NAME);
    }

    public static File getPackDir(Context ctx, String packId) {
        if (!isValidPackId(packId)) return null;
        File root = getModelsRootDir(ctx);
        return root == null ? null : new File(root, packId.trim());
    }

    public static boolean isAllowedHost(String host) {
        return host != null && ALLOWED_HOSTS.contains(host.trim().toLowerCase(Locale.US));
    }

    private static boolean isAllowedHttpsUri(URI uri, URL url) {
        if (!"https".equalsIgnoreCase(uri.getScheme()) || !"https".equalsIgnoreCase(url.getProtocol())
                || uri.getUserInfo() != null || url.getUserInfo() != null) {
            return false;
        }
        String uriHost = uri.getHost(), urlHost = url.getHost();
        return uriHost != null && urlHost != null && uriHost.equalsIgnoreCase(urlHost) && isAllowedHost(uriHost);
    }

    public static boolean isAllowedDownloadUrl(String rawUrl) {
        if (rawUrl == null) return false;
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty() || trimmed.indexOf('\r') >= 0 || trimmed.indexOf('\n') >= 0 || trimmed.contains("..")) {
            return false;
        }
        try { return isAllowedHttpsUri(new URI(trimmed), new URL(trimmed)); }
        catch (Exception malformed) { return false; }
    }

    static boolean isAllowedRedirectUrl(URL url) {
        if (url == null) return false;
        try {
            String raw = url.toExternalForm();
            if (raw == null || raw.isEmpty()) return false;
            for (int i = 0; i < raw.length(); i++) {
                char c = raw.charAt(i);
                if (c <= 0x20 || c == 0x7f) return false;
            }
            return isAllowedHttpsUri(url.toURI(), url);
        } catch (Exception malformed) {
            return false;
        }
    }

    public static boolean isValidSha256(String sha256) {
        if (sha256 == null) return false;
        String s = sha256.trim();
        if (s.length() != 64) return false;
        for (int i = 0; i < 64; i++) {
            char c = s.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) return false;
        }
        return true;
    }

    public static boolean isValidPackId(String packId) {
        if (packId == null) return false;
        String s = packId.trim();
        if (s.isEmpty() || s.length() > 80 || s.contains("..") || s.startsWith(".")) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.')) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasNativeRuntimeSupport() {
        return hasNativeRuntimeSupport(RamblerFlagRuntime.resolveContext());
    }

    public static boolean hasNativeRuntimeSupport(Context ctx) {
        if (ctx == null) return false;
        try {
            ApplicationInfo appInfo = ctx.getApplicationInfo();
            if (appInfo == null || appInfo.nativeLibraryDir == null || appInfo.nativeLibraryDir.trim().isEmpty()) {
                return false;
            }
            File libFile = new File(appInfo.nativeLibraryDir, NATIVE_LIBRARY_FILE);
            return libFile.isFile() && libFile.length() > 0L;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isPackInstalled(Context ctx, String packId) {
        ModelPackDescriptor catalogPack = findPackById(packId);
        if (catalogPack != null) return isPackInstalled(ctx, catalogPack);
        File packDir = getPackDir(ctx, packId);
        if (packDir == null || !packDir.isDirectory()) return false;
        File marker = new File(packDir, VERIFIED_MARKER_FILE);
        return marker.isFile() && marker.length() >= 64L;
    }

    public static boolean isPackInstalled(Context ctx, ModelPackDescriptor pack) {
        if (ctx == null || pack == null || !isValidPackId(pack.id)) return false;
        File packDir = getPackDir(ctx, pack.id);
        if (packDir == null || !packDir.isDirectory()) return false;
        String canonicalPackDir = canonicalPathSafely(packDir);
        if (canonicalPackDir == null) return false;
        if (pack.requiredFiles.isEmpty()) {
            File marker = new File(packDir, VERIFIED_MARKER_FILE);
            return marker.isFile() && marker.length() >= 64L;
        }
        for (String rel : pack.requiredFiles) {
            if (rel == null || rel.trim().isEmpty()) return false;
            File f = new File(packDir, rel);
            String canonicalFile = canonicalPathSafely(f);
            if (canonicalFile == null || !canonicalFile.startsWith(canonicalPackDir + File.separator)
                    || !f.isFile() || f.length() <= 0L) {
                return false;
            }
        }
        return true;
    }

    public static boolean deletePack(Context ctx, String packId) {
        if (ctx == null || !isValidPackId(packId)) return false;
        DownloadAttempt active = ACTIVE_ATTEMPT.get();
        if (active != null && active.packId.equals(packId.trim())) cancelDownload(active.cancelled);
        File packDir = getPackDir(ctx, packId);
        return packDir != null && (!packDir.exists() || deleteRecursively(packDir));
    }

    public static long getInstalledBytes(Context ctx) {
        File root = getModelsRootDir(ctx);
        return (root == null || !root.isDirectory()) ? 0L : sumFileBytes(root);
    }

    public static DownloadProgressSnapshot getProgressSnapshot() { return PROGRESS_SNAPSHOT.get(); }
    public static void addProgressListener(ProgressListener listener) { if (listener != null) PROGRESS_LISTENERS.add(listener); }
    public static void removeProgressListener(ProgressListener listener) { if (listener != null) PROGRESS_LISTENERS.remove(listener); }
    public static boolean isDownloadInProgress() { DownloadAttempt c = ACTIVE_ATTEMPT.get(); return c != null && !c.isCancelled(); }
    public static void cancelDownload() { cancelDownload(null); }

    public static void cancelDownload(AtomicBoolean cancelFlag) {
        if (cancelFlag != null) cancelFlag.set(true);
        DownloadAttempt current = ACTIVE_ATTEMPT.get();
        if (current != null && (cancelFlag == null || current.cancelled == cancelFlag)) {
            ACTIVE_ATTEMPT.compareAndSet(current, null);
            current.cancel();
            publishSnapshot(new DownloadProgressSnapshot(
                    current.packId, false, false, 0, 0L, 0L, "Download cancelled.", null, false));
        }
    }

    public static void downloadPackAsync(Context ctx, ModelPackDescriptor pack, DownloadCallback callback) {
        downloadPackAsync(ctx, pack, null, callback);
    }

    public static void downloadPackAsync(
            Context ctx, ModelPackDescriptor pack, AtomicBoolean cancelFlag, DownloadCallback callback) {
        final Handler main = new Handler(Looper.getMainLooper());
        if (ctx == null || pack == null) { notifyError(main, callback, "", "Invalid download request."); return; }
        if (cancelFlag != null && cancelFlag.get()) return;
        String err = validateDescriptorForDownload(pack);
        if (err != null) { notifyError(main, callback, pack.id, err); return; }
        final DownloadAttempt attempt = new DownloadAttempt(pack.id, cancelFlag);
        if (!acquireSingleFlightSlot(attempt)) {
            notifyError(main, callback, pack.id, "Another model pack download is already in progress.");
            return;
        }
        final Context appCtx = appContextOf(ctx);
        startDaemon("rambler-asr-model-download", () -> runDownloadAttempt(appCtx, pack, attempt, main, callback));
    }

    public static File downloadAndVerifySync(Context ctx, ModelPackDescriptor pack, AtomicBoolean cancelFlag)
            throws IOException {
        if (ctx == null || pack == null) throw new IOException("Context and pack descriptor are required.");
        String err = validateDescriptorForDownload(pack);
        if (err != null) throw new IOException(err);
        final DownloadAttempt attempt = new DownloadAttempt(pack.id, cancelFlag);
        if (!acquireSingleFlightSlot(attempt)) throw new IOException("Another model pack download is already in progress.");
        try { return executeDownloadCore(appContextOf(ctx), pack, attempt, null, null); }
        finally { ACTIVE_ATTEMPT.compareAndSet(attempt, null); }
    }

    private static boolean acquireSingleFlightSlot(DownloadAttempt attempt) {
        while (true) {
            DownloadAttempt existing = ACTIVE_ATTEMPT.get();
            if (existing == null || existing.isCancelled()) {
                if (ACTIVE_ATTEMPT.compareAndSet(existing, attempt)) return true;
                continue;
            }
            return false;
        }
    }

    private static String validateDescriptorForDownload(ModelPackDescriptor pack) {
        if (!isValidPackId(pack.id)) return "Invalid model pack ID.";
        if (!isAllowedDownloadUrl(pack.downloadUrl)) return "Blocked download URL outside GitHub/Hugging Face HTTPS allowlist.";
        if (!isValidSha256(pack.sha256)) return "Missing or invalid SHA-256 checksum; aborting for safety.";
        if (pack.sizeBytes > MAX_PACK_BYTES) return "Model pack exceeds maximum allowed size.";
        return null;
    }

    private static void runDownloadAttempt(
            Context appCtx, ModelPackDescriptor pack, DownloadAttempt attempt, Handler main, DownloadCallback callback) {
        try {
            File installedDir = executeDownloadCore(appCtx, pack, attempt, main, callback);
            if (installedDir != null && !attempt.isCancelled() && callback != null) {
                main.post(() -> callback.onCompleted(pack, installedDir, pack.sha256));
            }
        } catch (Throwable err) {
            if (attempt.isCancelled()) return;
            Log.w(TAG, "Model pack download failed", err);
            String msg = err.getMessage() == null || err.getMessage().trim().isEmpty()
                    ? err.getClass().getSimpleName() : err.getMessage();
            publishSnapshot(new DownloadProgressSnapshot(pack.id, false, false, 0, 0L, pack.sizeBytes, msg, msg, false));
            notifyError(main, callback, pack.id, msg);
        } finally {
            ACTIVE_ATTEMPT.compareAndSet(attempt, null);
        }
    }

    private static File executeDownloadCore(
            Context appCtx, ModelPackDescriptor pack, DownloadAttempt attempt,
            Handler main, DownloadCallback callback) throws IOException {
        File rootDir = getModelsRootDir(appCtx);
        if (rootDir == null) throw new IOException("App files directory unavailable.");
        ensureDir(rootDir, "Could not create rambler-asr-models directory.");
        File targetDir = new File(rootDir, pack.id);
        File tempFile = null, stagingDir = null;
        try {
            if (attempt.isCancelled()) throw new IOException("Cancelled");
            publishAndDispatchProgress(new DownloadProgressSnapshot(
                    pack.id, true, false, 0, 0L, pack.sizeBytes,
                    "Downloading " + pack.displayName + "...", null, false), main, callback);

            tempFile = File.createTempFile("asr-pack-", ".part", rootDir);
            DownloadStreamOpener opener = streamOpenerOverrideForTesting;
            OpenedStream opened = opener != null ? opener.open(pack.downloadUrl, attempt.cancelled)
                    : openDefaultHttpsStream(pack.downloadUrl, attempt);

            final String actualSha;
            final long downloaded;
            try {
                if (opened == null || opened.inputStream == null) throw new IOException("Download stream unavailable.");
                if (opened.finalUrl != null && !isAllowedDownloadUrl(opened.finalUrl)) {
                    throw new IOException("Blocked redirect to untrusted host.");
                }
                long total = opened.contentLength > 0L ? opened.contentLength : pack.sizeBytes;
                if (total > MAX_PACK_BYTES) throw new IOException("Model pack exceeds maximum allowed size.");
                MessageDigest md;
                try { md = MessageDigest.getInstance("SHA-256"); }
                catch (Exception noSha) { throw new IOException("SHA-256 unavailable.", noSha); }
                long bytesRead = 0L;
                int lastPct = -1;
                try (InputStream in = new BufferedInputStream(opened.inputStream);
                     FileOutputStream out = new FileOutputStream(tempFile)) {
                    byte[] buf = new byte[32 * 1024];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        if (attempt.isCancelled()) throw new IOException("Cancelled");
                        bytesRead += n;
                        if (bytesRead > MAX_PACK_BYTES) throw new IOException("Model pack exceeds maximum allowed size.");
                        out.write(buf, 0, n);
                        md.update(buf, 0, n);
                        if (total > 0L) {
                            int pct = (int) Math.min(100L, (bytesRead * 100L) / total);
                            if (pct != lastPct) {
                                lastPct = pct;
                                publishAndDispatchProgress(new DownloadProgressSnapshot(
                                        pack.id, true, false, pct, bytesRead, total,
                                        "Downloading " + pack.displayName + "... " + pct + "%",
                                        null, false), main, callback);
                            }
                        }
                    }
                    out.flush();
                }
                downloaded = bytesRead;
                actualSha = toHex(md.digest());
            } finally {
                if (opened != null) { try { opened.close(); } catch (IOException ignored) {} }
            }

            if (attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt) throw new IOException("Cancelled");
            long finalTotal = Math.max(downloaded, pack.sizeBytes);
            publishAndDispatchProgress(new DownloadProgressSnapshot(
                    pack.id, true, true, 100, downloaded, finalTotal,
                    "Verifying SHA-256 checksum...", null, false), main, callback);

            if (!pack.sha256.equalsIgnoreCase(actualSha)) {
                throw new IOException("SHA-256 mismatch! Model pack download rejected for safety.");
            }

            stagingDir = new File(rootDir, "." + pack.id + ".staging-" + System.nanoTime());
            if (!stagingDir.mkdirs()) throw new IOException("Could not create staging directory.");

            if (isZipFile(tempFile)) {
                extractZipSafely(tempFile, stagingDir);
            } else {
                String singleName = pack.requiredFiles.size() == 1 ? pack.requiredFiles.get(0) : "model.bin";
                File stagedSingle = resolveSafeChild(stagingDir, singleName);
                ensureDir(stagedSingle.getParentFile(), "Could not create staged parent directory.");
                if (!tempFile.renameTo(stagedSingle)) copyFile(tempFile, stagedSingle);
            }

            for (String required : pack.requiredFiles) {
                File reqFile = resolveSafeChild(stagingDir, required);
                if (!reqFile.isFile() || reqFile.length() <= 0L) {
                    throw new IOException("Downloaded pack is missing required file: " + required);
                }
            }

            writeUtf8File(new File(stagingDir, VERIFIED_MARKER_FILE), actualSha + "\n");
            atomicReplaceDirectory(stagingDir, targetDir, rootDir, pack.id);
            stagingDir = null;

            publishAndDispatchProgress(new DownloadProgressSnapshot(
                    pack.id, false, false, 100, downloaded, finalTotal,
                    pack.displayName + " ready.", null, true), main, callback);
            return targetDir;
        } finally {
            if (tempFile != null && tempFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tempFile.delete();
            }
            if (stagingDir != null && stagingDir.exists()) deleteRecursively(stagingDir);
        }
    }

    private static OpenedStream openDefaultHttpsStream(String rawUrl, DownloadAttempt attempt) throws IOException {
        HttpURLConnection conn = openSafeConnectionFollowingRedirects(rawUrl, attempt);
        boolean handedOff = false;
        try {
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("Download failed (HTTP " + code + ").");
            if (!isAllowedRedirectUrl(conn.getURL())) throw new IOException("Blocked redirect to untrusted host.");
            OpenedStream opened = new OpenedStream(conn.getInputStream(), conn.getContentLengthLong(),
                    conn.getURL().toString(), () -> { attempt.clearConnection(conn); conn.disconnect(); });
            handedOff = true;
            return opened;
        } finally {
            if (!handedOff) { attempt.clearConnection(conn); conn.disconnect(); }
        }
    }

    private static HttpURLConnection openSafeConnectionFollowingRedirects(String rawUrl, DownloadAttempt attempt)
            throws IOException {
        URL currentUrl = new URL(rawUrl);
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (attempt != null && attempt.isCancelled()) throw new IOException("Cancelled");
            if (!isAllowedRedirectUrl(currentUrl)) throw new IOException("Blocked request to untrusted host.");
            HttpURLConnection conn = (HttpURLConnection) currentUrl.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", "Rambler-Bangla");
            conn.setRequestProperty("Accept", "application/octet-stream");
            boolean keepOpen = false;
            try {
                if (attempt != null) {
                    attempt.setConnection(conn);
                    if (attempt.isCancelled()) throw new IOException("Cancelled");
                }
                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER || code == 307 || code == 308) {
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.trim().isEmpty()) throw new IOException("Redirect missing Location header.");
                    URL nextUrl = new URL(currentUrl, location.trim());
                    if (!isAllowedRedirectUrl(nextUrl)) throw new IOException("Blocked redirect to untrusted host.");
                    currentUrl = nextUrl;
                    continue;
                }
                if (!isAllowedRedirectUrl(conn.getURL())) throw new IOException("Blocked redirect to untrusted host.");
                keepOpen = true;
                return conn;
            } finally {
                if (!keepOpen) {
                    if (attempt != null) attempt.clearConnection(conn);
                    conn.disconnect();
                }
            }
        }
        throw new IOException("Too many redirects.");
    }

    private static boolean isZipFile(File file) throws IOException {
        if (file.length() < 4L) return false;
        byte[] magic = new byte[4];
        try (FileInputStream fis = new FileInputStream(file)) {
            return fis.read(magic) == 4 && magic[0] == 0x50 && magic[1] == 0x4B
                    && magic[2] == 0x03 && magic[3] == 0x04;
        }
    }

    private static void extractZipSafely(File zipFile, File destDir) throws IOException {
        long totalExtracted = 0L;
        int entries = 0;
        String baseCanonical = destDir.getCanonicalPath();
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
            byte[] buf = new byte[16 * 1024];
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (++entries > MAX_ZIP_ENTRIES) throw new IOException("Archive exceeds maximum entry count.");
                String name = entry.getName();
                if (name == null || name.trim().isEmpty()) { zis.closeEntry(); continue; }
                if (entry.isDirectory()) {
                    if (new File(destDir, name).getCanonicalPath().equals(baseCanonical)) { zis.closeEntry(); continue; }
                    ensureDir(resolveSafeChild(destDir, name), "Could not create archive directory.");
                } else {
                    File outFile = resolveSafeChild(destDir, name);
                    ensureDir(outFile.getParentFile(), "Could not create archive parent directory.");
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        int n;
                        while ((n = zis.read(buf)) != -1) {
                            totalExtracted += n;
                            if (totalExtracted > MAX_EXTRACTED_BYTES) throw new IOException("Archive exceeds maximum extracted size.");
                            fos.write(buf, 0, n);
                        }
                    }
                }
                zis.closeEntry();
            }
        }
    }

    private static File resolveSafeChild(File baseDir, String relativePath) throws IOException {
        if (relativePath == null || relativePath.trim().isEmpty()) throw new IOException("Invalid empty relative file path.");
        File candidate = new File(baseDir, relativePath);
        if (!candidate.getCanonicalPath().startsWith(baseDir.getCanonicalPath() + File.separator)) {
            throw new IOException("Blocked path traversal entry in model pack.");
        }
        return candidate;
    }

    private static void atomicReplaceDirectory(File stagingDir, File targetDir, File rootDir, String packId)
            throws IOException {
        File backupDir = null;
        if (targetDir.exists()) {
            backupDir = new File(rootDir, "." + packId + ".backup-" + System.nanoTime());
            if (!targetDir.renameTo(backupDir)) { deleteRecursively(targetDir); backupDir = null; }
        }
        if (!stagingDir.renameTo(targetDir)) {
            if (backupDir != null && backupDir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                backupDir.renameTo(targetDir);
            }
            throw new IOException("Could not atomically install verified model pack.");
        }
        if (backupDir != null && backupDir.exists()) deleteRecursively(backupDir);
    }

    private static void ensureDir(File dir, String errMsg) throws IOException {
        if (dir != null && !dir.exists() && !dir.mkdirs()) throw new IOException(errMsg);
    }

    private static void copyFile(File src, File dst) throws IOException {
        try (InputStream in = new BufferedInputStream(new FileInputStream(src));
             OutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[16 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            out.flush();
        }
    }

    private static void writeUtf8File(File file, String content) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
        }
    }

    private static void publishSnapshot(DownloadProgressSnapshot snapshot) {
        PROGRESS_SNAPSHOT.set(snapshot);
        for (ProgressListener listener : PROGRESS_LISTENERS) {
            try { listener.onSnapshotChanged(snapshot); } catch (Throwable ignored) {}
        }
    }

    private static void publishAndDispatchProgress(
            DownloadProgressSnapshot snapshot, Handler main, DownloadCallback callback) {
        publishSnapshot(snapshot);
        if (callback != null && main != null) main.post(() -> callback.onProgress(snapshot));
    }

    private static void notifyError(Handler main, DownloadCallback callback, String packId, String msg) {
        if (callback != null) main.post(() -> callback.onError(packId, msg));
    }

    private static void disconnectAsync(HttpURLConnection conn) {
        startDaemon("rambler-asr-download-cancel", () -> {
            try { conn.disconnect(); } catch (Throwable ignored) {}
        });
    }

    private static void startDaemon(String name, Runnable task) {
        Thread t = new Thread(task, name);
        t.setDaemon(true);
        t.start();
    }

    private static Context appContextOf(Context ctx) {
        Context app = ctx.getApplicationContext();
        return app != null ? app : ctx;
    }

    private static boolean deleteRecursively(File file) {
        if (file == null || !file.exists()) return true;
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) deleteRecursively(child);
        }
        return file.delete();
    }

    private static long sumFileBytes(File file) {
        if (file == null || !file.exists()) return 0L;
        if (file.isFile()) return file.length();
        long sum = 0L;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) sum += sumFileBytes(child);
        return sum;
    }

    private static String canonicalPathSafely(File f) {
        try { return f.getCanonicalPath(); } catch (IOException ignored) { return null; }
    }

    public static String sha256Hex(byte[] data) {
        try { return toHex(MessageDigest.getInstance("SHA-256").digest(data == null ? new byte[0] : data)); }
        catch (Exception e) { throw new IllegalStateException("SHA-256 unavailable", e); }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            int v = b & 0xFF;
            if (v < 16) sb.append('0');
            sb.append(Integer.toHexString(v));
        }
        return sb.toString();
    }
}
