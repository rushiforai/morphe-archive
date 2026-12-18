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
import android.os.StatFs;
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
import java.util.ArrayDeque;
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
 * Downloads, SHA-256 verifies, stages atomically, and manages on-device offline ASR, VAD, and NMT
 * model packs strictly under {@code <filesDir>/rambler-asr-models/} (never {@code rambler-neural/}).
 */
public final class RamblerDirectAsrModelManager {
    private static final String TAG = "RamblerAsrModels";

    public static final String MODELS_DIR_NAME = "rambler-asr-models";
    public static final String ENGINE_SHERPA_ONNX_WHISPER_BN = "sherpa_onnx_whisper_bn";
    public static final String ENGINE_BYT5_GER_ONNX = "byt5_ger_onnx";
    public static final String NATIVE_LIBRARY_FILE = "libsherpa-onnx-jni.so";

    public static final long MAX_PACK_BYTES = 1024L * 1024L * 1024L;
    private static final long MAX_EXTRACTED_BYTES = 1536L * 1024L * 1024L;
    private static final int MAX_ZIP_ENTRIES = 256;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 5;
    private static final long MIN_STORAGE_HEADROOM_BYTES = 64L * 1024L * 1024L;
    private static final String VERIFIED_MARKER_FILE = ".verified.sha256";

    private static final Set<String> ALLOWED_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "github.com", "objects.githubusercontent.com", "release-assets.githubusercontent.com",
            "huggingface.co")));

    public static final class PackFileSpec {
        public final String relativePath, downloadUrl, sha256;
        public final long sizeBytes;

        public PackFileSpec(String relativePath, long sizeBytes, String downloadUrl, String sha256) {
            this.relativePath = relativePath == null ? "" : relativePath.trim();
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.downloadUrl = downloadUrl == null ? "" : downloadUrl.trim();
            this.sha256 = sha256 == null ? "" : sha256.trim().toLowerCase(Locale.US);
        }

        public boolean hasValidSha256() { return isValidSha256(sha256); }
    }

    /** Descriptor for a downloadable Bangladeshi ASR, VAD, Repair, or NMT model pack. */
    public static final class ModelPackDescriptor {
        public final String id, displayName, engineType, downloadUrl, sha256, description;
        public final long sizeBytes;
        public final int minRamMb, ramMb;
        public final List<String> requiredFiles;
        public final List<PackFileSpec> files;

        public ModelPackDescriptor(
                String id, String displayName, String engineType, long sizeBytes,
                String downloadUrl, String sha256, List<String> requiredFiles, String description) {
            this(id, displayName, engineType, sizeBytes, downloadUrl, sha256,
                    requiredFiles, null, 0, 0, description);
        }

        public ModelPackDescriptor(
                String id, String displayName, String engineType, long sizeBytes,
                String downloadUrl, String sha256, List<String> requiredFiles,
                List<PackFileSpec> files, int minRamMb, int ramMb, String description) {
            this.id = id == null ? "" : id.trim();
            this.displayName = displayName == null ? "" : displayName.trim();
            this.engineType = engineType == null ? "" : engineType.trim();
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.downloadUrl = downloadUrl == null ? "" : downloadUrl.trim();
            this.sha256 = sha256 == null ? "" : sha256.trim().toLowerCase(Locale.US);
            this.requiredFiles = requiredFiles == null ? Collections.emptyList()
                    : Collections.unmodifiableList(Arrays.asList(requiredFiles.toArray(new String[0])));
            this.files = files == null ? Collections.emptyList()
                    : Collections.unmodifiableList(Arrays.asList(files.toArray(new PackFileSpec[0])));
            this.minRamMb = Math.max(0, minRamMb);
            this.ramMb = Math.max(0, ramMb);
            this.description = description == null ? "" : description.trim();
        }

        public boolean hasValidSha256() {
            if (!files.isEmpty()) {
                for (PackFileSpec f : files) if (!f.hasValidSha256()) return false;
                return true;
            }
            return isValidSha256(sha256);
        }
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

    private static final class InstallResult {
        final File targetDir;
        final long doneBytes;
        final long totalBytes;

        InstallResult(File targetDir, long doneBytes, long totalBytes) {
            this.targetDir = targetDir;
            this.doneBytes = doneBytes;
            this.totalBytes = totalBytes;
        }
    }

    private static final ModelPackDescriptor LEGACY_DEFAULT_DIRECT_ASR_PACK = new ModelPackDescriptor(
            RamblerEnhancementsSettings.DEFAULT_DIRECT_ASR_PACK_ID,
            "Bangladeshi Whisper Small (Legacy)",
            ENGINE_SHERPA_ONNX_WHISPER_BN,
            148L * 1024L * 1024L,
            "https://huggingface.co/muhib-karim/rambler-bangla-asr-models/resolve/main/sherpa-whisper-small-bn-bd-int8.zip",
            "",
            Arrays.asList("encoder.int8.onnx", "decoder.int8.onnx", "tokens.txt"),
            "Legacy Direct ASR pack identifier retained only for settings compatibility.");

    private static final Object INSTALL_LOCK = new Object();
    private static final AtomicReference<DownloadAttempt> ACTIVE_ATTEMPT = new AtomicReference<>();
    private static final AtomicReference<DownloadProgressSnapshot> PROGRESS_SNAPSHOT = new AtomicReference<>();
    private static final CopyOnWriteArraySet<ProgressListener> PROGRESS_LISTENERS = new CopyOnWriteArraySet<>();
    private static volatile DownloadStreamOpener streamOpenerOverrideForTesting;
    private static volatile Long availableStorageBytesOverrideForTesting;
    private static volatile ModelPackDescriptor companionVadPackOverrideForTesting;

    private RamblerDirectAsrModelManager() {}

    static void setStreamOpenerForTesting(DownloadStreamOpener opener) { streamOpenerOverrideForTesting = opener; }
    static void setAvailableStorageBytesOverrideForTesting(Long bytes) { availableStorageBytesOverrideForTesting = bytes; }
    static void setCompanionVadPackOverrideForTesting(ModelPackDescriptor pack) { companionVadPackOverrideForTesting = pack; }

    static void resetForTesting() {
        cancelDownload();
        streamOpenerOverrideForTesting = null;
        availableStorageBytesOverrideForTesting = null;
        companionVadPackOverrideForTesting = null;
        PROGRESS_SNAPSHOT.set(null);
        PROGRESS_LISTENERS.clear();
    }

    public static List<ModelPackDescriptor> getCatalog() {
        return RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks();
    }

    public static ModelPackDescriptor findPackById(String packId) {
        if (packId == null || packId.trim().isEmpty()) return null;
        String needle = packId.trim();
        ModelPackDescriptor found = RamblerOfflineModelCatalog.findPack(needle);
        if (found != null) return found;
        if (LEGACY_DEFAULT_DIRECT_ASR_PACK.id.equals(needle)) {
            return LEGACY_DEFAULT_DIRECT_ASR_PACK;
        }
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
        if (host == null) return false;
        String h = host.trim().toLowerCase(Locale.US);
        if (h.isEmpty() || h.startsWith(".") || h.endsWith(".") || h.contains("..")) return false;
        if (!isSimpleDnsHost(h)) return false;
        if (ALLOWED_HOSTS.contains(h)) return true;
        if (h.endsWith(".hf.co") && h.length() > ".hf.co".length()) {
            return true;
        }
        if (h.startsWith("cdn-lfs") && h.endsWith(".huggingface.co")) {
            String prefix = h.substring(0, h.length() - ".huggingface.co".length());
            return prefix.indexOf('.') < 0;
        }
        return false;
    }

    private static boolean isSimpleDnsHost(String h) {
        for (int i = 0; i < h.length(); i++) {
            char c = h.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-' || c == '.')) {
                return false;
            }
        }
        return true;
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
            if (appInfo != null && appInfo.nativeLibraryDir != null && !appInfo.nativeLibraryDir.trim().isEmpty()) {
                File libFile = new File(appInfo.nativeLibraryDir, NATIVE_LIBRARY_FILE);
                if (libFile.isFile() && libFile.length() > 0L) return true;
            }
            return RamblerOfflineNativeLoader.hasPackagedAssets(ctx);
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
            if (ACTIVE_ATTEMPT.compareAndSet(current, null)) {
                current.cancel();
                publishSnapshot(new DownloadProgressSnapshot(
                        current.packId, false, false, 0, 0L, 0L, "Download cancelled.", null, false));
            } else {
                current.cancel();
            }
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
        if (cancelFlag != null && cancelFlag.get()) throw new IOException("Cancelled");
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
        if (!pack.files.isEmpty()) {
            long sumBytes = 0L;
            for (PackFileSpec f : pack.files) {
                if (f.relativePath.isEmpty() || f.relativePath.contains("..")) return "Invalid file path in pack.";
                if (!isAllowedDownloadUrl(f.downloadUrl)) return "Blocked download URL outside GitHub/Hugging Face HTTPS allowlist.";
                if (!isValidSha256(f.sha256)) return "Missing or invalid SHA-256 checksum; aborting for safety.";
                sumBytes += f.sizeBytes;
            }
            if (sumBytes > MAX_PACK_BYTES || pack.sizeBytes > MAX_PACK_BYTES) return "Model pack exceeds maximum allowed size.";
            return null;
        }
        if (!isAllowedDownloadUrl(pack.downloadUrl)) return "Blocked download URL outside GitHub/Hugging Face HTTPS allowlist.";
        if (!isValidSha256(pack.sha256)) return "Missing or invalid SHA-256 checksum; aborting for safety.";
        if (pack.sizeBytes > MAX_PACK_BYTES) return "Model pack exceeds maximum allowed size.";
        return null;
    }

    private static void runDownloadAttempt(
            Context appCtx, ModelPackDescriptor pack, DownloadAttempt attempt, Handler main, DownloadCallback callback) {
        try {
            File installedDir = executeDownloadCore(appCtx, pack, attempt, main, callback);
            if (installedDir != null && !attempt.isCancelled() && ACTIVE_ATTEMPT.get() == attempt && callback != null) {
                main.post(() -> callback.onCompleted(pack, installedDir, pack.sha256));
            }
        } catch (Throwable err) {
            if (attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt) return;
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
        boolean autoFetchVad = shouldAutoFetchSileroVad(pack.id);
        InstallResult result = executeSinglePackInstallCore(
                appCtx, pack, attempt, main, callback, true, !autoFetchVad);
        if (autoFetchVad && !attempt.isCancelled()) {
            publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                    pack.id, true, true, 99, result.doneBytes, result.totalBytes,
                    "Checking Silero VAD...", null, false), main, callback);
            ensureCompanionSileroVadInstalled(appCtx, attempt);
            if (attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt) {
                throw new IOException("Cancelled");
            }
            publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                    pack.id, false, false, 100, result.doneBytes, result.totalBytes,
                    pack.displayName + " ready.", null, true), main, callback);
        }
        return result.targetDir;
    }

    private static boolean shouldAutoFetchSileroVad(String packId) {
        return RamblerOfflineModelCatalog.PACK_SHOBDO_EAR.equals(packId)
                || RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN.equals(packId)
                || RamblerOfflineModelCatalog.PACK_PARAKEET_FAST.equals(packId)
                || RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY.equals(packId)
                || RamblerOfflineModelCatalog.PACK_HEX_WHISPER_BASE.equals(packId)
                || RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL.equals(packId)
                || RamblerOfflineModelCatalog.PACK_WHISPER_TINY.equals(packId);
    }

    private static void ensureCompanionSileroVadInstalled(Context appCtx, DownloadAttempt attempt) {
        ModelPackDescriptor override = companionVadPackOverrideForTesting;
        ModelPackDescriptor vadPack = override != null
                ? override
                : RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SILERO_VAD);
        if (vadPack == null || isPackInstalled(appCtx, vadPack)) return;
        if (validateDescriptorForDownload(vadPack) != null) return;
        try {
            executeSinglePackInstallCore(appCtx, vadPack, attempt, null, null, false, false);
        } catch (Throwable err) {
            Log.w(TAG, "Companion Silero VAD auto-download failed (non-fatal): " + err.getMessage());
        }
    }

    private static InstallResult executeSinglePackInstallCore(
            Context appCtx,
            ModelPackDescriptor pack,
            DownloadAttempt attempt,
            Handler main,
            DownloadCallback callback,
            boolean publishProgress,
            boolean emitCompletedNow) throws IOException {
        File rootDir = getModelsRootDir(appCtx);
        if (rootDir == null) throw new IOException("App files directory unavailable.");
        ensureDir(rootDir, "Could not create rambler-asr-models directory.");
        ensureSufficientStorage(rootDir, pack);
        File targetDir = new File(rootDir, pack.id);
        File tempFile = null, stagingDir = null;
        try {
            checkAttemptActive(attempt);
            if (publishProgress) {
                publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                        pack.id, true, false, 0, 0L, pack.sizeBytes,
                        "Downloading " + pack.displayName + "...", null, false), main, callback);
            }

            if (!pack.files.isEmpty()) {
                stagingDir = new File(rootDir, "." + pack.id + ".staging-" + System.nanoTime());
                if (!stagingDir.mkdirs()) throw new IOException("Could not create staging directory.");
                StringBuilder verifiedHashes = new StringBuilder();
                long totalPackBytes = 0L;
                for (PackFileSpec spec : pack.files) totalPackBytes += spec.sizeBytes;
                long accBytes = 0L;
                for (int idx = 0; idx < pack.files.size(); idx++) {
                    PackFileSpec spec = pack.files.get(idx);
                    checkAttemptActive(attempt);
                    File partFile = File.createTempFile("asr-part-", ".part", rootDir);
                    try {
                        String fileSha = downloadSingleStreamToFile(
                                pack.id, pack.displayName + " (" + (idx + 1) + "/" + pack.files.size() + ")",
                                spec.downloadUrl, spec.sizeBytes, totalPackBytes, accBytes,
                                partFile, attempt, publishProgress ? main : null, publishProgress ? callback : null,
                                publishProgress);
                        if (!spec.sha256.equalsIgnoreCase(fileSha)) {
                            throw new IOException("SHA-256 mismatch on " + spec.relativePath + "; download rejected.");
                        }
                        File stagedFile = resolveSafeChild(stagingDir, spec.relativePath);
                        ensureDir(stagedFile.getParentFile(), "Could not create staged parent directory.");
                        if (!partFile.renameTo(stagedFile)) copyFile(partFile, stagedFile);
                        accBytes += spec.sizeBytes;
                        verifiedHashes.append(fileSha).append("  ").append(spec.relativePath).append('\n');
                    } finally {
                        if (partFile.exists()) {
                            //noinspection ResultOfMethodCallIgnored
                            partFile.delete();
                        }
                    }
                }
                verifyAndPromoteRequiredFiles(stagingDir, pack.requiredFiles);
                checkAttemptActive(attempt);
                writeUtf8File(new File(stagingDir, VERIFIED_MARKER_FILE), verifiedHashes.toString());
                commitVerifiedDirectory(attempt, stagingDir, targetDir, rootDir, pack.id);
                stagingDir = null;
                long doneBytes = Math.max(accBytes, pack.sizeBytes);
                if (publishProgress && emitCompletedNow) {
                    publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                            pack.id, false, false, 100, doneBytes, doneBytes,
                            pack.displayName + " ready.", null, true), main, callback);
                }
                return new InstallResult(targetDir, doneBytes, doneBytes);
            }

            tempFile = File.createTempFile("asr-pack-", ".part", rootDir);
            final String actualSha = downloadSingleStreamToFile(
                    pack.id, pack.displayName, pack.downloadUrl, pack.sizeBytes, pack.sizeBytes, 0L,
                    tempFile, attempt, publishProgress ? main : null, publishProgress ? callback : null,
                    publishProgress);
            final long downloaded = tempFile.length();

            checkAttemptActive(attempt);
            long finalTotal = Math.max(downloaded, pack.sizeBytes);
            if (publishProgress) {
                publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                        pack.id, true, true, 100, downloaded, finalTotal,
                        "Verifying SHA-256 checksum...", null, false), main, callback);
            }

            if (!pack.sha256.equalsIgnoreCase(actualSha)) {
                throw new IOException("SHA-256 mismatch! Model pack download rejected for safety.");
            }

            stagingDir = new File(rootDir, "." + pack.id + ".staging-" + System.nanoTime());
            if (!stagingDir.mkdirs()) throw new IOException("Could not create staging directory.");

            if (isZipFile(tempFile)) {
                if (publishProgress) {
                    publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                            pack.id, true, true, 0, 0L, finalTotal,
                            "Extracting model...", null, false), main, callback);
                }
                extractZipSafely(tempFile, stagingDir, attempt.cancelled);
            } else if (RamblerTarBz2Extractor.isBzip2File(tempFile)) {
                if (publishProgress) {
                    publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                            pack.id, true, true, 0, 0L, finalTotal,
                            "Extracting model...", null, false), main, callback);
                }
                Set<String> allowed = pack.requiredFiles.isEmpty() ? null : new HashSet<>(pack.requiredFiles);
                final int[] lastExtractPct = {-1};
                RamblerTarBz2Extractor.extract(
                        tempFile, stagingDir, allowed, true, MAX_EXTRACTED_BYTES, attempt.cancelled,
                        publishProgress ? (extractedBytes, entryName) -> {
                            long estTotal = Math.max(finalTotal, extractedBytes);
                            int pct = estTotal > 0L ? (int) Math.min(99L, (extractedBytes * 100L) / estTotal) : 0;
                            if (pct != lastExtractPct[0] && (pct == 0 || pct - lastExtractPct[0] >= 5)) {
                                lastExtractPct[0] = pct;
                                publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                                        pack.id, true, true, pct, extractedBytes, estTotal,
                                        "Extracting model... " + pct + "%", null, false), main, callback);
                            }
                        } : null);
            } else {
                String singleName = pack.requiredFiles.size() == 1 ? pack.requiredFiles.get(0) : "model.bin";
                File stagedSingle = resolveSafeChild(stagingDir, singleName);
                ensureDir(stagedSingle.getParentFile(), "Could not create staged parent directory.");
                if (!tempFile.renameTo(stagedSingle)) copyFile(tempFile, stagedSingle);
            }

            checkAttemptActive(attempt);
            verifyAndPromoteRequiredFiles(stagingDir, pack.requiredFiles);

            writeUtf8File(new File(stagingDir, VERIFIED_MARKER_FILE), actualSha + "\n");
            commitVerifiedDirectory(attempt, stagingDir, targetDir, rootDir, pack.id);
            stagingDir = null;

            if (publishProgress && emitCompletedNow) {
                publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                        pack.id, false, false, 100, downloaded, finalTotal,
                        pack.displayName + " ready.", null, true), main, callback);
            }
            return new InstallResult(targetDir, downloaded, finalTotal);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tempFile.delete();
            }
            if (stagingDir != null && stagingDir.exists()) deleteRecursively(stagingDir);
        }
    }

    private static void checkAttemptActive(DownloadAttempt attempt) throws IOException {
        if (attempt == null || attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt) {
            throw new IOException("Cancelled");
        }
    }

    private static void commitVerifiedDirectory(
            DownloadAttempt attempt, File stagingDir, File targetDir, File rootDir, String packId)
            throws IOException {
        synchronized (INSTALL_LOCK) {
            checkAttemptActive(attempt);
            atomicReplaceDirectory(stagingDir, targetDir, rootDir, packId);
        }
    }

    static void verifyAndPromoteRequiredFiles(File stagingDir, List<String> requiredFiles) throws IOException {
        if (requiredFiles == null || requiredFiles.isEmpty()) return;
        for (String required : requiredFiles) {
            File reqFile = resolveSafeChild(stagingDir, required);
            if (reqFile.isFile() && reqFile.length() > 0L) {
                continue;
            }
            String targetBaseName = new File(required).getName();
            File nested = findShallowestFileByName(stagingDir, targetBaseName);
            if (nested != null && nested.isFile() && nested.length() > 0L) {
                ensureDir(reqFile.getParentFile(), "Could not create staged parent directory.");
                if (!nested.renameTo(reqFile)) {
                    copyFile(nested, reqFile);
                    //noinspection ResultOfMethodCallIgnored
                    nested.delete();
                }
            }
            if (!reqFile.isFile() || reqFile.length() <= 0L) {
                throw new IOException("Downloaded pack is missing required file: " + required);
            }
        }
    }

    private static File findShallowestFileByName(File rootDir, String baseName) {
        if (rootDir == null || !rootDir.isDirectory() || baseName == null || baseName.isEmpty()) return null;
        ArrayDeque<File> queue = new ArrayDeque<>();
        queue.add(rootDir);
        while (!queue.isEmpty()) {
            File dir = queue.poll();
            File[] children = dir.listFiles();
            if (children == null) continue;
            Arrays.sort(children, (a, b) -> a.getName().compareTo(b.getName()));
            for (File c : children) {
                if (c.isFile() && baseName.equals(c.getName()) && c.length() > 0L) {
                    return c;
                }
            }
            for (File c : children) {
                if (c.isDirectory() && !c.getName().startsWith(".")) {
                    queue.add(c);
                }
            }
        }
        return null;
    }

    static long requiredFreeBytesForPack(ModelPackDescriptor pack) {
        long packBytes = effectivePackBytes(pack);
        long threeX = packBytes > (Long.MAX_VALUE / 3L) ? Long.MAX_VALUE : packBytes * 3L;
        long withHeadroom = packBytes > (Long.MAX_VALUE - MIN_STORAGE_HEADROOM_BYTES)
                ? Long.MAX_VALUE : packBytes + MIN_STORAGE_HEADROOM_BYTES;
        return Math.max(threeX, withHeadroom);
    }

    private static long effectivePackBytes(ModelPackDescriptor pack) {
        if (pack == null) return 0L;
        if (pack.sizeBytes > 0L) return pack.sizeBytes;
        long sum = 0L;
        for (PackFileSpec f : pack.files) sum += f.sizeBytes;
        return sum;
    }

    static void ensureSufficientStorage(File rootDir, ModelPackDescriptor pack) throws IOException {
        long required = requiredFreeBytesForPack(pack);
        long available = queryAvailableStorageBytes(rootDir);
        if (available >= 0L && available < required) {
            throw new IOException(String.format(Locale.US,
                    "Insufficient storage space for %s (need %.1f MB free, only %.1f MB available).",
                    pack.displayName,
                    required / (1024.0 * 1024.0),
                    available / (1024.0 * 1024.0)));
        }
    }

    static long queryAvailableStorageBytes(File dir) {
        Long override = availableStorageBytesOverrideForTesting;
        if (override != null) {
            return override;
        }
        if (dir == null) return -1L;
        try {
            StatFs stat = new StatFs(dir.getAbsolutePath());
            long totalBlocks = stat.getBlockCountLong();
            long availBytes = stat.getAvailableBytes();
            if (totalBlocks > 0L) {
                return Math.max(0L, availBytes);
            }
        } catch (Throwable ignored) {}
        try {
            long usable = dir.getUsableSpace();
            return usable > 0L ? usable : -1L;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    private static String downloadSingleStreamToFile(
            String packId, String label, String url, long partBytes, long totalPackBytes, long accOffset,
            File dstFile, DownloadAttempt attempt, Handler main, DownloadCallback callback,
            boolean publishProgress) throws IOException {
        DownloadStreamOpener opener = streamOpenerOverrideForTesting;
        OpenedStream opened = opener != null ? opener.open(url, attempt.cancelled)
                : openDefaultHttpsStream(url, attempt);
        try {
            if (opened == null || opened.inputStream == null) throw new IOException("Download stream unavailable.");
            if (opened.finalUrl != null && !isAllowedDownloadUrl(opened.finalUrl)) {
                throw new IOException("Blocked redirect to untrusted host.");
            }
            long effectiveTotal = totalPackBytes > 0L ? totalPackBytes
                    : (opened.contentLength > 0L ? opened.contentLength : partBytes);
            if (effectiveTotal > MAX_PACK_BYTES) throw new IOException("Model pack exceeds maximum allowed size.");
            MessageDigest md;
            try { md = MessageDigest.getInstance("SHA-256"); }
            catch (Exception noSha) { throw new IOException("SHA-256 unavailable.", noSha); }
            long bytesRead = 0L;
            int lastPct = -1;
            try (InputStream in = new BufferedInputStream(opened.inputStream);
                 FileOutputStream out = new FileOutputStream(dstFile)) {
                byte[] buf = new byte[32 * 1024];
                int n;
                while ((n = in.read(buf)) != -1) {
                    checkAttemptActive(attempt);
                    bytesRead += n;
                    if (accOffset + bytesRead > MAX_PACK_BYTES) {
                        throw new IOException("Model pack exceeds maximum allowed size.");
                    }
                    out.write(buf, 0, n);
                    md.update(buf, 0, n);
                    if (publishProgress && effectiveTotal > 0L) {
                        int pct = (int) Math.min(99L, ((accOffset + bytesRead) * 100L) / effectiveTotal);
                        if (pct != lastPct) {
                            lastPct = pct;
                            publishAttemptProgress(attempt, new DownloadProgressSnapshot(
                                    packId, true, false, pct, accOffset + bytesRead, effectiveTotal,
                                    "Downloading " + label + "... " + pct + "%",
                                    null, false), main, callback);
                        }
                    }
                }
                out.flush();
            }
            return toHex(md.digest());
        } finally {
            if (opened != null) { try { opened.close(); } catch (IOException ignored) {} }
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

    private static void extractZipSafely(
            File zipFile, File destDir, AtomicBoolean cancelFlag) throws IOException {
        long totalExtracted = 0L;
        int entries = 0;
        String baseCanonical = destDir.getCanonicalPath();
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
            byte[] buf = new byte[16 * 1024];
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (cancelFlag != null && cancelFlag.get()) throw new IOException("Cancelled");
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
                            if (cancelFlag != null && cancelFlag.get()) throw new IOException("Cancelled");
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

    static void publishSnapshotForTesting(DownloadProgressSnapshot snapshot) {
        publishSnapshot(snapshot);
    }

    private static void publishSnapshot(DownloadProgressSnapshot snapshot) {
        PROGRESS_SNAPSHOT.set(snapshot);
        for (ProgressListener listener : PROGRESS_LISTENERS) {
            try { listener.onSnapshotChanged(snapshot); } catch (Throwable ignored) {}
        }
    }

    private static void publishAttemptProgress(
            DownloadAttempt attempt, DownloadProgressSnapshot snapshot, Handler main, DownloadCallback callback) {
        if (attempt != null && (attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt)) {
            return;
        }
        publishAndDispatchProgress(snapshot, main, callback);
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
