/*
 * Tier 4 on-device Bangladeshi Whisper / Sherpa-ONNX & ByT5 GER model pack manager.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.*;
import android.util.Log;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.*;
import java.util.zip.*;

/** Downloads, SHA-256 verifies, stages atomically, and manages on-device ASR/VAD/NMT packs. */
public final class RamblerDirectAsrModelManager {
    private static final String TAG = "RamblerAsrModels", VERIFIED_MARKER_FILE = ".verified.sha256";
    public static final String MODELS_DIR_NAME = "rambler-asr-models",
            ENGINE_SHERPA_ONNX_WHISPER_BN = "sherpa_onnx_whisper_bn", ENGINE_BYT5_GER_ONNX = "byt5_ger_onnx",
            NATIVE_LIBRARY_FILE = "libsherpa-onnx-jni.so";
    public static final long MAX_PACK_BYTES = 1536L * 1024L * 1024L;
    private static final long MAX_EXTRACTED_BYTES = 1536L * 1024L * 1024L, MIN_STORAGE_HEADROOM_BYTES = 64L * 1024L * 1024L;
    private static final int MAX_ZIP_ENTRIES = 256, CONNECT_TIMEOUT_MS = 15_000, READ_TIMEOUT_MS = 30_000, MAX_REDIRECTS = 5;
    private static final Set<String> ALLOWED_HOSTS = Set.of("github.com", "objects.githubusercontent.com", "release-assets.githubusercontent.com", "huggingface.co");

    public static final class PackFileSpec {
        public final String relativePath, downloadUrl, sha256; public final long sizeBytes;
        public PackFileSpec(String r, long b, String u, String s) {
            relativePath = r == null ? "" : r.trim(); sizeBytes = Math.max(0L, b);
            downloadUrl = u == null ? "" : u.trim(); sha256 = s == null ? "" : s.trim().toLowerCase(Locale.US);
        }
        public boolean hasValidSha256() { return isValidSha256(sha256); }
    }

    public static final class ModelPackDescriptor {
        public final String id, displayName, engineType, downloadUrl, sha256, description;
        public final long sizeBytes; public final int minRamMb, ramMb;
        public final List<String> requiredFiles; public final List<PackFileSpec> files;

        public ModelPackDescriptor(String id, String name, String eng, long bytes, String url, String sha, List<String> req, String desc) {
            this(id, name, eng, bytes, url, sha, req, null, 0, 0, desc);
        }
        public ModelPackDescriptor(String id, String name, String eng, long bytes, String url, String sha,
                List<String> req, List<PackFileSpec> files, int minRam, int ram, String desc) {
            this.id = id == null ? "" : id.trim(); displayName = name == null ? "" : name.trim();
            engineType = eng == null ? "" : eng.trim(); sizeBytes = Math.max(0L, bytes);
            downloadUrl = url == null ? "" : url.trim(); sha256 = sha == null ? "" : sha.trim().toLowerCase(Locale.US);
            requiredFiles = req == null ? Collections.emptyList() : Collections.unmodifiableList(Arrays.asList(req.toArray(new String[0])));
            this.files = files == null ? Collections.emptyList() : Collections.unmodifiableList(Arrays.asList(files.toArray(new PackFileSpec[0])));
            minRamMb = Math.max(0, minRam); ramMb = Math.max(0, ram); description = desc == null ? "" : desc.trim();
        }
        public boolean hasValidSha256() {
            if (files.isEmpty()) return isValidSha256(sha256);
            for (PackFileSpec f : files) if (!f.hasValidSha256()) return false; return true;
        }
    }

    public static final class DownloadProgressSnapshot {
        public final String packId, statusMessage, errorMessage; public final boolean inProgress, verifying, completed;
        public final int percent; public final long downloadedBytes, totalBytes;
        public DownloadProgressSnapshot(String id, boolean inP, boolean ver, int pct, long done, long tot, String msg, String err, boolean comp) {
            packId = id == null ? "" : id; inProgress = inP; verifying = ver; percent = Math.max(0, Math.min(100, pct));
            downloadedBytes = Math.max(0L, done); totalBytes = Math.max(0L, tot);
            statusMessage = msg == null ? "" : msg; errorMessage = err; completed = comp;
        }
    }

    public interface DownloadCallback {
        void onProgress(DownloadProgressSnapshot s); void onCompleted(ModelPackDescriptor p, File dir, String sha); void onError(String id, String msg);
    }
    public interface ProgressListener { void onSnapshotChanged(DownloadProgressSnapshot snapshot); }

    public static final class OpenedStream implements Closeable {
        public final InputStream inputStream; public final long contentLength; public final String finalUrl; private final Closeable closer;
        public OpenedStream(InputStream in, long len, String url, Closeable c) { inputStream = in; contentLength = len; finalUrl = url; closer = c; }
        @Override public void close() throws IOException { try { if (inputStream != null) inputStream.close(); } finally { if (closer != null) closer.close(); } }
    }

    public interface DownloadStreamOpener { OpenedStream open(String url, AtomicBoolean cancelFlag) throws IOException; }

    private static final class DownloadAttempt {
        final String packId; final AtomicBoolean cancelled; final AtomicReference<HttpURLConnection> connection = new AtomicReference<>();
        DownloadAttempt(String id, AtomicBoolean ext) { packId = id; cancelled = ext != null ? ext : new AtomicBoolean(false); }
        boolean isCancelled() { return cancelled.get(); }
        void cancel() {
            cancelled.set(true); HttpURLConnection c = connection.getAndSet(null);
            if (c != null) startDaemon("rambler-asr-download-cancel", () -> { try { c.disconnect(); } catch (Throwable ignored) {} });
        }
    }

    private static final class InstallResult {
        final File targetDir; final long doneBytes, totalBytes;
        InstallResult(File d, long done, long tot) { targetDir = d; doneBytes = done; totalBytes = tot; }
    }

    private static final ModelPackDescriptor LEGACY_DEFAULT_DIRECT_ASR_PACK = new ModelPackDescriptor(
            RamblerEnhancementsSettings.DEFAULT_DIRECT_ASR_PACK_ID, "Bangladeshi Whisper Small (Legacy)",
            ENGINE_SHERPA_ONNX_WHISPER_BN, 148L * 1024L * 1024L,
            "https://huggingface.co/muhib-karim/rambler-bangla-asr-models/resolve/main/sherpa-whisper-small-bn-bd-int8.zip",
            "", Arrays.asList("encoder.int8.onnx", "decoder.int8.onnx", "tokens.txt"),
            "Legacy Direct ASR pack identifier retained only for settings compatibility.");

    private static final Object INSTALL_LOCK = new Object();
    private static final AtomicReference<DownloadAttempt> ACTIVE_ATTEMPT = new AtomicReference<>();
    private static final AtomicReference<DownloadProgressSnapshot> PROGRESS_SNAPSHOT = new AtomicReference<>();
    private static final CopyOnWriteArraySet<ProgressListener> PROGRESS_LISTENERS = new CopyOnWriteArraySet<>();
    private static volatile DownloadStreamOpener streamOpenerOverrideForTesting;
    private static volatile Long availableStorageBytesOverrideForTesting;
    private static volatile ModelPackDescriptor companionVadPackOverrideForTesting;

    private RamblerDirectAsrModelManager() {}

    static void setStreamOpenerForTesting(DownloadStreamOpener o) { streamOpenerOverrideForTesting = o; }
    static void setAvailableStorageBytesOverrideForTesting(Long b) { availableStorageBytesOverrideForTesting = b; }
    static void setCompanionVadPackOverrideForTesting(ModelPackDescriptor p) { companionVadPackOverrideForTesting = p; }
    static void resetForTesting() {
        cancelDownload(); streamOpenerOverrideForTesting = null; availableStorageBytesOverrideForTesting = null;
        companionVadPackOverrideForTesting = null; PROGRESS_SNAPSHOT.set(null); PROGRESS_LISTENERS.clear();
    }

    public static List<ModelPackDescriptor> getCatalog() { return RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks(); }
    public static ModelPackDescriptor findPackById(String id) {
        if (id == null || id.trim().isEmpty()) return null; String needle = id.trim();
        ModelPackDescriptor f = RamblerOfflineModelCatalog.findPack(needle);
        return f != null ? f : (LEGACY_DEFAULT_DIRECT_ASR_PACK.id.equals(needle) ? LEGACY_DEFAULT_DIRECT_ASR_PACK : null);
    }

    public static File getModelsRootDir(Context ctx) {
        if (ctx == null) return null; Context app = ctx.getApplicationContext();
        File f = (app != null ? app : ctx).getFilesDir(); return f == null ? null : new File(f, MODELS_DIR_NAME);
    }
    public static File getPackDir(Context ctx, String id) {
        File root = isValidPackId(id) ? getModelsRootDir(ctx) : null; return root == null ? null : new File(root, id.trim());
    }

    public static boolean isAllowedHost(String host) {
        if (host == null) return false; String h = host.trim().toLowerCase(Locale.US);
        if (h.isEmpty() || h.startsWith(".") || h.endsWith(".") || h.contains("..")) return false;
        for (int i = 0; i < h.length(); i++) { char c = h.charAt(i); if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-' || c == '.')) return false; }
        return ALLOWED_HOSTS.contains(h) || (h.endsWith(".hf.co") && h.length() > 6)
                || (h.startsWith("cdn-lfs") && h.endsWith(".huggingface.co") && h.substring(0, h.length() - ".huggingface.co".length()).indexOf('.') < 0);
    }

    private static boolean isAllowedHttpsUri(URI u, URL l) {
        if (!"https".equalsIgnoreCase(u.getScheme()) || !"https".equalsIgnoreCase(l.getProtocol()) || u.getUserInfo() != null || l.getUserInfo() != null) return false;
        String uh = u.getHost(), lh = l.getHost(); return uh != null && lh != null && uh.equalsIgnoreCase(lh) && isAllowedHost(uh);
    }

    public static boolean isAllowedDownloadUrl(String raw) {
        if (raw == null) return false; String t = raw.trim();
        if (t.isEmpty() || t.indexOf('\r') >= 0 || t.indexOf('\n') >= 0 || t.contains("..")) return false;
        try { return isAllowedHttpsUri(new URI(t), new URL(t)); } catch (Exception bad) { return false; }
    }

    static boolean isAllowedRedirectUrl(URL url) {
        if (url == null) return false;
        try {
            String raw = url.toExternalForm(); if (raw == null || raw.isEmpty()) return false;
            for (int i = 0; i < raw.length(); i++) if (raw.charAt(i) <= 0x20 || raw.charAt(i) == 0x7f) return false;
            return isAllowedHttpsUri(url.toURI(), url);
        } catch (Exception bad) { return false; }
    }

    public static boolean isValidSha256(String s) { return RamblerIo.isHexSha256(s); }
    public static boolean isValidPackId(String id) {
        if (id == null) return false; String s = id.trim();
        if (s.isEmpty() || s.length() > 80 || s.contains("..") || s.startsWith(".")) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i); if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.')) return false;
        }
        return true;
    }

    public static boolean hasNativeRuntimeSupport() { return hasNativeRuntimeSupport(RamblerFlagRuntime.resolveContext()); }
    public static boolean hasNativeRuntimeSupport(Context ctx) {
        if (ctx == null) return false;
        try {
            ApplicationInfo ai = ctx.getApplicationInfo();
            if (ai != null && ai.nativeLibraryDir != null && !ai.nativeLibraryDir.trim().isEmpty()) {
                File f = new File(ai.nativeLibraryDir, NATIVE_LIBRARY_FILE); if (f.isFile() && f.length() > 0L) return true;
            }
            return RamblerOfflineNativeLoader.hasPackagedAssets(ctx);
        } catch (Throwable ignored) { return false; }
    }

    public static boolean isPackInstalled(Context ctx, String id) {
        ModelPackDescriptor cp = findPackById(id); if (cp != null) return isPackInstalled(ctx, cp);
        File dir = getPackDir(ctx, id), m = (dir != null && dir.isDirectory()) ? new File(dir, VERIFIED_MARKER_FILE) : null;
        return m != null && m.isFile() && m.length() >= 64L;
    }

    public static boolean isPackInstalled(Context ctx, ModelPackDescriptor pack) {
        if (ctx == null || pack == null || !isValidPackId(pack.id)) return false;
        File dir = getPackDir(ctx, pack.id); String cDir = (dir != null && dir.isDirectory()) ? canonicalPathSafely(dir) : null;
        if (cDir == null) return false;
        if (pack.requiredFiles.isEmpty()) { File m = new File(dir, VERIFIED_MARKER_FILE); return m.isFile() && m.length() >= 64L; }
        for (String rel : pack.requiredFiles) {
            if (rel == null || rel.trim().isEmpty()) return false;
            File f = new File(dir, rel); String cf = canonicalPathSafely(f);
            if (cf == null || !cf.startsWith(cDir + File.separator) || !f.isFile() || f.length() <= 0L) return false;
        }
        return true;
    }

    public static boolean deletePack(Context ctx, String id) {
        if (ctx == null || !isValidPackId(id)) return false;
        DownloadAttempt act = ACTIVE_ATTEMPT.get(); if (act != null && act.packId.equals(id.trim())) cancelDownload(act.cancelled);
        File dir = getPackDir(ctx, id); return dir != null && (!dir.exists() || deleteRecursively(dir));
    }

    public static long getInstalledBytes(Context ctx) { File r = getModelsRootDir(ctx); return (r == null || !r.isDirectory()) ? 0L : sumFileBytes(r); }
    public static DownloadProgressSnapshot getProgressSnapshot() { return PROGRESS_SNAPSHOT.get(); }
    public static void addProgressListener(ProgressListener l) { if (l != null) PROGRESS_LISTENERS.add(l); }
    public static void removeProgressListener(ProgressListener l) { if (l != null) PROGRESS_LISTENERS.remove(l); }
    public static boolean isDownloadInProgress() { DownloadAttempt c = ACTIVE_ATTEMPT.get(); return c != null && !c.isCancelled(); }
    public static void cancelDownload() { cancelDownload(null); }

    public static void cancelDownload(AtomicBoolean cancelFlag) {
        if (cancelFlag != null) cancelFlag.set(true);
        DownloadAttempt cur = ACTIVE_ATTEMPT.get();
        if (cur != null && (cancelFlag == null || currentCancelledSame(cur, cancelFlag))) {
            if (ACTIVE_ATTEMPT.compareAndSet(cur, null)) { cur.cancel(); publishSnapshot(snap(cur.packId, false, false, 0, 0L, 0L, "Download cancelled.", null, false)); }
            else cur.cancel();
        }
    }
    private static boolean currentCancelledSame(DownloadAttempt cur, AtomicBoolean f) { return cur.cancelled == f; }

    public static void downloadPackAsync(Context ctx, ModelPackDescriptor pack, DownloadCallback cb) { downloadPackAsync(ctx, pack, null, cb); }
    public static void downloadPackAsync(Context ctx, ModelPackDescriptor pack, AtomicBoolean cf, DownloadCallback cb) {
        Handler main = new Handler(Looper.getMainLooper());
        if (ctx == null || pack == null) { notifyError(main, cb, "", "Invalid download request."); return; }
        if (cf != null && cf.get()) return;
        String err = validateDescriptorForDownload(pack); if (err != null) { notifyError(main, cb, pack.id, err); return; }
        DownloadAttempt attempt = new DownloadAttempt(pack.id, cf);
        if (!acquireSlot(attempt)) { notifyError(main, cb, pack.id, "Another model pack download is already in progress."); return; }
        Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        startDaemon("rambler-asr-model-download", () -> runDownloadAttempt(app, pack, attempt, main, cb));
    }

    public static File downloadAndVerifySync(Context ctx, ModelPackDescriptor pack, AtomicBoolean cf) throws IOException {
        if (ctx == null || pack == null) throw new IOException("Context and pack descriptor are required.");
        if (cf != null && cf.get()) throw new IOException("Cancelled");
        String err = validateDescriptorForDownload(pack); if (err != null) throw new IOException(err);
        DownloadAttempt attempt = new DownloadAttempt(pack.id, cf);
        if (!acquireSlot(attempt)) throw new IOException("Another model pack download is already in progress.");
        Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        try { return executeDownloadCore(app, pack, attempt, null, null); } finally { ACTIVE_ATTEMPT.compareAndSet(attempt, null); }
    }

    private static boolean acquireSlot(DownloadAttempt attempt) {
        while (true) {
            DownloadAttempt ex = ACTIVE_ATTEMPT.get(); if (ex != null && !ex.isCancelled()) return false;
            if (ACTIVE_ATTEMPT.compareAndSet(ex, attempt)) return true;
        }
    }

    private static String validateDescriptorForDownload(ModelPackDescriptor pack) {
        if (!isValidPackId(pack.id)) return "Invalid model pack ID.";
        if (!pack.files.isEmpty()) {
            long sum = 0L;
            for (PackFileSpec f : pack.files) {
                if (f.relativePath.isEmpty() || f.relativePath.contains("..")) return "Invalid file path in pack.";
                String e = validateSingleSpec(f.downloadUrl, f.sha256, f.sizeBytes); if (e != null) return e; sum += f.sizeBytes;
            }
            return (sum > MAX_PACK_BYTES || pack.sizeBytes > MAX_PACK_BYTES) ? "Model pack exceeds maximum allowed size." : null;
        }
        return validateSingleSpec(pack.downloadUrl, pack.sha256, pack.sizeBytes);
    }

    private static String validateSingleSpec(String url, String sha, long bytes) {
        if (!isAllowedDownloadUrl(url)) return "Blocked download URL outside GitHub/Hugging Face HTTPS allowlist.";
        if (!isValidSha256(sha)) return "Missing or invalid SHA-256 checksum; aborting for safety.";
        return bytes > MAX_PACK_BYTES ? "Model pack exceeds maximum allowed size." : null;
    }

    private static void runDownloadAttempt(Context appCtx, ModelPackDescriptor pack, DownloadAttempt attempt, Handler main, DownloadCallback cb) {
        try {
            File dir = executeDownloadCore(appCtx, pack, attempt, main, cb);
            if (dir != null && !attempt.isCancelled() && ACTIVE_ATTEMPT.get() == attempt && cb != null) main.post(() -> cb.onCompleted(pack, dir, pack.sha256));
        } catch (Throwable err) {
            if (attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt) return;
            Log.w(TAG, "Model pack download failed", err);
            String msg = (err.getMessage() == null || err.getMessage().trim().isEmpty()) ? err.getClass().getSimpleName() : err.getMessage();
            publishSnapshot(snap(pack.id, false, false, 0, 0L, pack.sizeBytes, msg, msg, false)); notifyError(main, cb, pack.id, msg);
        } finally { ACTIVE_ATTEMPT.compareAndSet(attempt, null); }
    }

    public static String formatProgressSummary(DownloadProgressSnapshot s) {
        if (s == null) return "";
        if (s.totalBytes > 0L && !s.verifying) {
            return String.format(Locale.US, "%d%% \u00B7 %.1f / %.1f MB",
                    s.percent, s.downloadedBytes / (1024.0 * 1024.0), s.totalBytes / (1024.0 * 1024.0));
        }
        return s.statusMessage != null && !s.statusMessage.isEmpty() ? s.statusMessage : (s.percent + "%");
    }

    private static File executeDownloadCore(Context appCtx, ModelPackDescriptor pack, DownloadAttempt attempt, Handler main, DownloadCallback cb) throws IOException {
        boolean autoTinyVad = shouldAutoFetchTinyAsrVad(pack.id);
        boolean autoVad = shouldAutoFetchSileroVad(pack.id);
        boolean hasCompanion = autoTinyVad || autoVad;
        InstallResult res = executeSinglePackInstallCore(appCtx, pack, attempt, main, cb, true, !hasCompanion);
        if (autoTinyVad && !attempt.isCancelled()) {
            publishAttempt(attempt, snap(pack.id, true, true, 98, res.doneBytes, res.totalBytes, "Preparing Silero VAD for TinyASR...", null, false), main, cb);
            ModelPackDescriptor tvad = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_VAD);
            if (tvad != null && !isPackInstalled(appCtx, tvad) && validateDescriptorForDownload(tvad) == null) {
                executeSinglePackInstallCore(appCtx, tvad, attempt, null, null, false, false);
            }
            checkAttemptActive(attempt);
            publishAttempt(attempt, snap(pack.id, false, false, 100, res.doneBytes, res.totalBytes, pack.displayName + " ready.", null, true), main, cb);
        } else if (autoVad && !attempt.isCancelled()) {
            publishAttempt(attempt, snap(pack.id, true, true, 99, res.doneBytes, res.totalBytes, "Checking Silero VAD...", null, false), main, cb);
            ModelPackDescriptor vad = companionVadPackOverrideForTesting != null
                    ? companionVadPackOverrideForTesting : RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SILERO_VAD);
            if (vad != null && !isPackInstalled(appCtx, vad) && validateDescriptorForDownload(vad) == null) {
                try { executeSinglePackInstallCore(appCtx, vad, attempt, null, null, false, false); }
                catch (Throwable err) { Log.w(TAG, "Companion Silero VAD auto-download failed (non-fatal): " + err.getMessage()); }
            }
            checkAttemptActive(attempt);
            publishAttempt(attempt, snap(pack.id, false, false, 100, res.doneBytes, res.totalBytes, pack.displayName + " ready.", null, true), main, cb);
        }
        return res.targetDir;
    }

    private static boolean shouldAutoFetchTinyAsrVad(String id) {
        return RamblerOfflineModelCatalog.PACK_TINYASR_BN.equals(id);
    }

    private static boolean shouldAutoFetchSileroVad(String id) {
        return RamblerOfflineModelCatalog.PACK_SHOBDO_EAR.equals(id) || RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN_V2.equals(id)
                || RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN.equals(id)
                || RamblerOfflineModelCatalog.PACK_PARAKEET_FAST.equals(id) || RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY.equals(id)
                || RamblerOfflineModelCatalog.PACK_HEX_WHISPER_BASE.equals(id) || RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL.equals(id)
                || RamblerOfflineModelCatalog.PACK_WHISPER_TINY.equals(id);
    }

    private static InstallResult executeSinglePackInstallCore(Context appCtx, ModelPackDescriptor pack, DownloadAttempt attempt,
            Handler main, DownloadCallback cb, boolean pub, boolean emitDone) throws IOException {
        File rootDir = getModelsRootDir(appCtx); if (rootDir == null) throw new IOException("App files directory unavailable.");
        ensureDir(rootDir, "Could not create rambler-asr-models directory."); ensureSufficientStorage(rootDir, pack);
        File targetDir = new File(rootDir, pack.id), tempFile = null, stagingDir = null;
        try {
            checkAttemptActive(attempt);
            if (pub) publishAttempt(attempt, snap(pack.id, true, false, 0, 0L, pack.sizeBytes, "Downloading " + pack.displayName + "...", null, false), main, cb);
            stagingDir = new File(rootDir, "." + pack.id + ".staging-" + System.nanoTime());
            if (!stagingDir.mkdirs()) throw new IOException("Could not create staging directory.");
            long doneBytes, totalBytes; String markerText;
            if (!pack.files.isEmpty()) {
                long totalPack = effectivePackBytes(pack), acc = 0L; StringBuilder hashes = new StringBuilder();
                for (int i = 0; i < pack.files.size(); i++) {
                    PackFileSpec sp = pack.files.get(i); checkAttemptActive(attempt);
                    File part = File.createTempFile("asr-part-", ".part", rootDir);
                    try {
                        String sha = downloadSingleStreamToFile(pack.id, pack.displayName + " (" + (i + 1) + "/" + pack.files.size() + ")",
                                sp.downloadUrl, sp.sizeBytes, totalPack, acc, part, attempt, pub ? main : null, pub ? cb : null, pub, false);
                        if (!sp.sha256.equalsIgnoreCase(sha)) throw new IOException("SHA-256 mismatch on " + sp.relativePath + "; download rejected.");
                        moveOrCopy(part, resolveSafeChild(stagingDir, sp.relativePath));
                        acc += sp.sizeBytes; hashes.append(sha).append("  ").append(sp.relativePath).append('\n');
                    } finally { part.delete(); }
                }
                doneBytes = totalBytes = Math.max(acc, pack.sizeBytes); markerText = hashes.toString();
            } else {
                boolean isHexLlm = RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_LLM.equals(pack.engineType);
                tempFile = File.createTempFile("asr-pack-", ".part", rootDir);
                String sha = downloadSingleStreamToFile(pack.id, pack.displayName, pack.downloadUrl, pack.sizeBytes, pack.sizeBytes, 0L,
                        tempFile, attempt, pub ? main : null, pub ? cb : null, pub, isHexLlm);
                doneBytes = tempFile.length(); totalBytes = Math.max(doneBytes, pack.sizeBytes); checkAttemptActive(attempt);
                if (pub) publishAttempt(attempt, snap(pack.id, true, true, 100, doneBytes, totalBytes, "Verifying SHA-256 checksum...", null, false), main, cb);
                if (isHexLlm && pack.sizeBytes > 0L && doneBytes != pack.sizeBytes) throw new IOException("Model file size mismatch; download rejected.");
                if (!pack.sha256.equalsIgnoreCase(sha)) throw new IOException("SHA-256 mismatch! Model pack download rejected for safety.");
                if (isHexLlm) {
                    moveOrCopy(tempFile, resolveSafeChild(stagingDir, pack.requiredFiles.size() == 1 ? pack.requiredFiles.get(0) : "model.gguf"));
                } else if (isZipFile(tempFile)) {
                    if (pub) publishAttempt(attempt, snap(pack.id, true, true, 0, 0L, totalBytes, "Extracting model...", null, false), main, cb);
                    extractZipSafely(tempFile, stagingDir, attempt.cancelled);
                } else if (RamblerTarBz2Extractor.isBzip2File(tempFile)) {
                    if (pub) publishAttempt(attempt, snap(pack.id, true, true, 0, 0L, totalBytes, "Extracting model...", null, false), main, cb);
                    Set<String> allowed = pack.requiredFiles.isEmpty() ? null : new HashSet<>(pack.requiredFiles); int[] lastPct = {-1};
                    RamblerTarBz2Extractor.extract(tempFile, stagingDir, allowed, true, MAX_EXTRACTED_BYTES, attempt.cancelled,
                            pub ? (ext, name) -> {
                                long est = Math.max(totalBytes, ext); int pct = est > 0L ? (int) Math.min(99L, (ext * 100L) / est) : 0;
                                if (pct != lastPct[0] && (pct == 0 || pct - lastPct[0] >= 5)) {
                                    lastPct[0] = pct; publishAttempt(attempt, snap(pack.id, true, true, pct, ext, est, "Extracting model... " + pct + "%", null, false), main, cb);
                                }
                            } : null);
                } else if (isGzipFile(tempFile) && pack.requiredFiles.size() == 1 && !pack.requiredFiles.get(0).toLowerCase(Locale.US).endsWith(".gz")) {
                    if (pub) publishAttempt(attempt, snap(pack.id, true, true, 96, doneBytes, totalBytes, "Decompressing model...", null, false), main, cb);
                    extractGzipSingleFileSafely(tempFile, resolveSafeChild(stagingDir, pack.requiredFiles.get(0)), attempt.cancelled);
                } else moveOrCopy(tempFile, resolveSafeChild(stagingDir, pack.requiredFiles.size() == 1 ? pack.requiredFiles.get(0) : "model.bin"));
                markerText = sha + "\n";
            }
            checkAttemptActive(attempt); verifyAndPromoteRequiredFiles(stagingDir, pack.requiredFiles);
            RamblerIo.writeAtomicUtf8(new File(stagingDir, VERIFIED_MARKER_FILE), markerText);
            synchronized (INSTALL_LOCK) { checkAttemptActive(attempt); atomicReplaceDirectory(stagingDir, targetDir, rootDir, pack.id); }
            stagingDir = null;
            if (pub && emitDone) publishAttempt(attempt, snap(pack.id, false, false, 100, doneBytes, totalBytes, pack.displayName + " ready.", null, true), main, cb);
            return new InstallResult(targetDir, doneBytes, totalBytes);
        } finally { if (tempFile != null && tempFile.exists()) tempFile.delete(); if (stagingDir != null && stagingDir.exists()) deleteRecursively(stagingDir); }
    }

    private static void moveOrCopy(File src, File dst) throws IOException {
        ensureDir(dst.getParentFile(), "Could not create staged parent directory.");
        if (!src.renameTo(dst)) try (InputStream in = new BufferedInputStream(new FileInputStream(src)); OutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[16 * 1024]; for (int n; (n = in.read(buf)) != -1; ) out.write(buf, 0, n); out.flush();
        }
    }
    private static void checkAttemptActive(DownloadAttempt a) throws IOException { if (a == null || a.isCancelled() || ACTIVE_ATTEMPT.get() != a) throw new IOException("Cancelled"); }

    static void verifyAndPromoteRequiredFiles(File stagingDir, List<String> requiredFiles) throws IOException {
        if (requiredFiles == null || requiredFiles.isEmpty()) return;
        for (String req : requiredFiles) {
            File reqFile = resolveSafeChild(stagingDir, req);
            if (!reqFile.isFile() || reqFile.length() <= 0L) {
                File nested = findShallowestFileByName(stagingDir, new File(req).getName());
                if (nested != null && nested.isFile() && nested.length() > 0L) { moveOrCopy(nested, reqFile); nested.delete(); }
            }
            if (!reqFile.isFile() || reqFile.length() <= 0L) throw new IOException("Downloaded pack is missing required file: " + req);
        }
    }

    private static File findShallowestFileByName(File rootDir, String baseName) {
        if (rootDir == null || !rootDir.isDirectory() || baseName == null || baseName.isEmpty()) return null;
        ArrayDeque<File> q = new ArrayDeque<>(); q.add(rootDir);
        while (!q.isEmpty()) {
            File[] children = q.poll().listFiles(); if (children == null) continue;
            Arrays.sort(children, Comparator.comparing(File::getName));
            for (File c : children) if (c.isFile() && baseName.equals(c.getName()) && c.length() > 0L) return c;
            for (File c : children) if (c.isDirectory() && !c.getName().startsWith(".")) q.add(c);
        }
        return null;
    }

    static long requiredFreeBytesForPack(ModelPackDescriptor pack) {
        long b = effectivePackBytes(pack);
        if (pack != null && RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_LLM.equals(pack.engineType)) {
            return b > (Long.MAX_VALUE - MIN_STORAGE_HEADROOM_BYTES) ? Long.MAX_VALUE : b + MIN_STORAGE_HEADROOM_BYTES;
        }
        return Math.max(b > (Long.MAX_VALUE / 3L) ? Long.MAX_VALUE : b * 3L,
                b > (Long.MAX_VALUE - MIN_STORAGE_HEADROOM_BYTES) ? Long.MAX_VALUE : b + MIN_STORAGE_HEADROOM_BYTES);
    }

    private static long effectivePackBytes(ModelPackDescriptor pack) {
        if (pack == null) return 0L; if (pack.sizeBytes > 0L) return pack.sizeBytes;
        long s = 0L; for (PackFileSpec f : pack.files) s += f.sizeBytes; return s;
    }

    static void ensureSufficientStorage(File rootDir, ModelPackDescriptor pack) throws IOException {
        long req = requiredFreeBytesForPack(pack), avail = queryAvailableStorageBytes(rootDir);
        if (avail >= 0L && avail < req) {
            throw new IOException(String.format(Locale.US, "Insufficient storage space for %s (need %.1f MB free, only %.1f MB available).",
                    pack.displayName, req / (1024.0 * 1024.0), avail / (1024.0 * 1024.0)));
        }
    }

    static long queryAvailableStorageBytes(File dir) {
        Long ov = availableStorageBytesOverrideForTesting; if (ov != null) return ov; if (dir == null) return -1L;
        try { StatFs s = new StatFs(dir.getAbsolutePath()); if (s.getBlockCountLong() > 0L) return Math.max(0L, s.getAvailableBytes()); } catch (Throwable ignored) {}
        try { long u = dir.getUsableSpace(); return u > 0L ? u : -1L; } catch (Throwable ignored) { return -1L; }
    }

    private static String downloadSingleStreamToFile(String packId, String label, String url, long partBytes, long totalPackBytes,
            long accOffset, File dstFile, DownloadAttempt attempt, Handler main, DownloadCallback cb, boolean pub, boolean enforceExactSize) throws IOException {
        DownloadStreamOpener opener = streamOpenerOverrideForTesting;
        OpenedStream opened = opener != null ? opener.open(url, attempt.cancelled) : openDefaultHttpsStream(url, attempt);
        try {
            if (opened == null || opened.inputStream == null) throw new IOException("Download stream unavailable.");
            if (opened.finalUrl != null && !isAllowedDownloadUrl(opened.finalUrl)) throw new IOException("Blocked redirect to untrusted host.");
            if (enforceExactSize && partBytes > 0L && opened.contentLength > 0L && opened.contentLength != partBytes) {
                throw new IOException("Model file size mismatch; download rejected.");
            }
            long effTotal = totalPackBytes > 0L ? totalPackBytes : (opened.contentLength > 0L ? opened.contentLength : partBytes);
            if (effTotal > MAX_PACK_BYTES) throw new IOException("Model pack exceeds maximum allowed size.");
            MessageDigest md = RamblerIo.newSha256(); long readBytes = 0L; int lastPct = -1;
            try (InputStream in = new BufferedInputStream(opened.inputStream); FileOutputStream out = new FileOutputStream(dstFile)) {
                byte[] buf = new byte[32 * 1024];
                for (int n; (n = in.read(buf)) != -1; ) {
                    checkAttemptActive(attempt); readBytes += n;
                    if (accOffset + readBytes > MAX_PACK_BYTES) throw new IOException("Model pack exceeds maximum allowed size.");
                    if (enforceExactSize && partBytes > 0L && readBytes > partBytes) throw new IOException("Model file size mismatch; download rejected.");
                    out.write(buf, 0, n); md.update(buf, 0, n);
                    if (pub && effTotal > 0L) {
                        int pct = (int) Math.min(99L, ((accOffset + readBytes) * 100L) / effTotal);
                        if (pct != lastPct) { lastPct = pct; publishAttempt(attempt, snap(packId, true, false, pct, accOffset + readBytes, effTotal, "Downloading " + label + "... " + pct + "%", null, false), main, cb); }
                    }
                }
                out.flush();
            }
            if (enforceExactSize && partBytes > 0L && readBytes != partBytes) throw new IOException("Model file size mismatch; download rejected.");
            return RamblerIo.toHex(md.digest());
        } finally { RamblerIo.closeQuietly(opened); }
    }

    private static OpenedStream openDefaultHttpsStream(String rawUrl, DownloadAttempt attempt) throws IOException {
        HttpURLConnection conn = openSafeConnectionFollowingRedirects(rawUrl, attempt); boolean handedOff = false;
        try {
            int code = conn.getResponseCode(); if (code != HttpURLConnection.HTTP_OK) throw new IOException("Download failed (HTTP " + code + ").");
            if (!isAllowedRedirectUrl(conn.getURL())) throw new IOException("Blocked redirect to untrusted host.");
            OpenedStream opened = new OpenedStream(conn.getInputStream(), conn.getContentLengthLong(),
                    conn.getURL().toString(), () -> { attempt.connection.compareAndSet(conn, null); conn.disconnect(); });
            handedOff = true; return opened;
        } finally { if (!handedOff) { attempt.connection.compareAndSet(conn, null); conn.disconnect(); } }
    }

    private static HttpURLConnection openSafeConnectionFollowingRedirects(String rawUrl, DownloadAttempt attempt) throws IOException {
        URL cur = new URL(rawUrl);
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (attempt != null && attempt.isCancelled()) throw new IOException("Cancelled");
            if (!isAllowedRedirectUrl(cur)) throw new IOException("Blocked request to untrusted host.");
            HttpURLConnection conn = (HttpURLConnection) cur.openConnection();
            conn.setInstanceFollowRedirects(false); conn.setConnectTimeout(CONNECT_TIMEOUT_MS); conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", "Rambler-Bangla"); conn.setRequestProperty("Accept", "application/octet-stream");
            boolean keepOpen = false;
            try {
                if (attempt != null) { attempt.connection.set(conn); if (attempt.isCancelled()) throw new IOException("Cancelled"); }
                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER || code == 307 || code == 308) {
                    String loc = conn.getHeaderField("Location"); if (loc == null || loc.trim().isEmpty()) throw new IOException("Redirect missing Location header.");
                    URL next = new URL(cur, loc.trim()); if (!isAllowedRedirectUrl(next)) throw new IOException("Blocked redirect to untrusted host.");
                    cur = next; continue;
                }
                if (!isAllowedRedirectUrl(conn.getURL())) throw new IOException("Blocked redirect to untrusted host.");
                keepOpen = true; return conn;
            } finally { if (!keepOpen) { if (attempt != null) attempt.connection.compareAndSet(conn, null); conn.disconnect(); } }
        }
        throw new IOException("Too many redirects.");
    }

    private static boolean isGzipFile(File f) throws IOException {
        if (f.length() < 2L) return false; byte[] m = new byte[2];
        try (FileInputStream fis = new FileInputStream(f)) { return fis.read(m) == 2 && (m[0] & 0xFF) == 0x1F && (m[1] & 0xFF) == 0x8B; }
    }

    static void extractGzipSingleFileSafely(File gzFile, File outFile, AtomicBoolean cf) throws IOException {
        ensureDir(outFile.getParentFile(), "Could not create archive parent directory.");
        long total = 0L;
        try (GZIPInputStream gis = new GZIPInputStream(new BufferedInputStream(new FileInputStream(gzFile)), 32 * 1024);
             FileOutputStream fos = new FileOutputStream(outFile)) {
            byte[] buf = new byte[32 * 1024];
            for (int n; (n = gis.read(buf)) != -1; ) {
                if (cf != null && cf.get()) throw new IOException("Cancelled");
                if ((total += n) > MAX_EXTRACTED_BYTES) throw new IOException("Decompressed model exceeds maximum allowed size.");
                fos.write(buf, 0, n);
            }
            fos.flush();
        }
    }

    private static boolean isZipFile(File f) throws IOException {
        if (f.length() < 4L) return false; byte[] m = new byte[4];
        try (FileInputStream fis = new FileInputStream(f)) { return fis.read(m) == 4 && m[0] == 0x50 && m[1] == 0x4B && m[2] == 0x03 && m[3] == 0x04; }
    }

    private static void extractZipSafely(File zipFile, File destDir, AtomicBoolean cf) throws IOException {
        long total = 0L; int entries = 0; String baseCanon = destDir.getCanonicalPath();
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
            byte[] buf = new byte[16 * 1024];
            for (ZipEntry entry; (entry = zis.getNextEntry()) != null; zis.closeEntry()) {
                if (cf != null && cf.get()) throw new IOException("Cancelled");
                if (++entries > MAX_ZIP_ENTRIES) throw new IOException("Archive exceeds maximum entry count.");
                String name = entry.getName(); if (name == null || name.trim().isEmpty()) continue;
                if (entry.isDirectory()) {
                    if (!new File(destDir, name).getCanonicalPath().equals(baseCanon)) ensureDir(resolveSafeChild(destDir, name), "Could not create archive directory.");
                } else {
                    File out = resolveSafeChild(destDir, name); ensureDir(out.getParentFile(), "Could not create archive parent directory.");
                    try (FileOutputStream fos = new FileOutputStream(out)) {
                        for (int n; (n = zis.read(buf)) != -1; ) {
                            if (cf != null && cf.get()) throw new IOException("Cancelled");
                            if ((total += n) > MAX_EXTRACTED_BYTES) throw new IOException("Archive exceeds maximum extracted size.");
                            fos.write(buf, 0, n);
                        }
                    }
                }
            }
        }
    }

    private static File resolveSafeChild(File baseDir, String rel) throws IOException {
        if (rel == null || rel.trim().isEmpty()) throw new IOException("Invalid empty relative file path.");
        File cand = new File(baseDir, rel);
        if (!cand.getCanonicalPath().startsWith(baseDir.getCanonicalPath() + File.separator)) throw new IOException("Blocked path traversal entry in model pack.");
        return cand;
    }

    private static void atomicReplaceDirectory(File stagingDir, File targetDir, File rootDir, String packId) throws IOException {
        File backup = null;
        if (targetDir.exists()) {
            backup = new File(rootDir, "." + packId + ".backup-" + System.nanoTime());
            if (!targetDir.renameTo(backup)) { deleteRecursively(targetDir); backup = null; }
        }
        if (!stagingDir.renameTo(targetDir)) {
            if (backup != null && backup.exists()) backup.renameTo(targetDir);
            throw new IOException("Could not atomically install verified model pack.");
        }
        if (backup != null && backup.exists()) deleteRecursively(backup);
    }

    private static DownloadProgressSnapshot snap(String id, boolean p, boolean v, int pct, long d, long t, String m, String e, boolean c) {
        return new DownloadProgressSnapshot(id, p, v, pct, d, t, m, e, c);
    }
    static void publishSnapshotForTesting(DownloadProgressSnapshot s) { publishSnapshot(s); }
    private static void publishSnapshot(DownloadProgressSnapshot s) {
        PROGRESS_SNAPSHOT.set(s); for (ProgressListener l : PROGRESS_LISTENERS) try { l.onSnapshotChanged(s); } catch (Throwable ignored) {}
    }
    private static void publishAttempt(DownloadAttempt a, DownloadProgressSnapshot s, Handler m, DownloadCallback cb) {
        if (a != null && (a.isCancelled() || ACTIVE_ATTEMPT.get() != a)) return;
        publishSnapshot(s); if (cb != null && m != null) m.post(() -> cb.onProgress(s));
    }
    private static void notifyError(Handler m, DownloadCallback cb, String id, String msg) { if (cb != null) m.post(() -> cb.onError(id, msg)); }
    private static void ensureDir(File d, String err) throws IOException { if (d != null && !d.exists() && !d.mkdirs()) throw new IOException(err); }
    private static void startDaemon(String n, Runnable r) { Thread t = new Thread(r, n); t.setDaemon(true); t.start(); }
    private static String canonicalPathSafely(File f) { try { return f.getCanonicalPath(); } catch (IOException ignored) { return null; } }
    private static boolean deleteRecursively(File f) {
        if (f == null || !f.exists()) return true; File[] ch = f.isDirectory() ? f.listFiles() : null;
        if (ch != null) for (File c : ch) deleteRecursively(c); return f.delete();
    }
    private static long sumFileBytes(File f) {
        if (f == null || !f.exists()) return 0L; if (f.isFile()) return f.length();
        long s = 0L; File[] ch = f.listFiles(); if (ch != null) for (File c : ch) s += sumFileBytes(c); return s;
    }
    public static String sha256Hex(byte[] data) { return RamblerIo.sha256Hex(data); }
}
