/*
 * Rambler Bangla in-app GitHub Release auto-updater (SHA-256 verified, PackageInstaller 1-tap update).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Checks {@code muhib-karim/Rambler-Bangla} GitHub Releases for newer maintainer-signed APKs,
 * verifies the downloaded APK's SHA-256 digest against {@code SHA256SUMS.txt}, and launches
 * Android's native 1-tap {@link PackageInstaller} update confirmation sheet.
 *
 * <p>Fail-closed security:
 * <ul>
 *   <li>Only contacts {@code https://api.github.com/repos/muhib-karim/Rambler-Bangla/releases/latest}
 *       and downloads strictly from {@code https://github.com/muhib-karim/Rambler-Bangla/releases/download/}.</li>
 *   <li>Never sends any typed text, dictation, device identifiers, or telemetry.</li>
 *   <li>Verifies SHA-256 against the release's {@code SHA256SUMS.txt} before invoking {@link PackageInstaller};
 *       Android additionally enforces the persistent maintainer signing certificate.</li>
 * </ul>
 */
public final class RamblerAutoUpdater {
    private static final String TAG = "RamblerUpdater";
    public static final String CURRENT_VERSION = "40.1.0";
    public static final String REPO_SLUG = "muhib-karim/Rambler-Bangla";
    public static final String RELEASE_API_URL =
            "https://api.github.com/repos/" + REPO_SLUG + "/releases/latest";
    public static final String ALLOWED_DOWNLOAD_PREFIX =
            "https://github.com/" + REPO_SLUG + "/releases/download/";
    public static final String ACTION_INSTALL_RESULT =
            "dev.abotmaker.ramblerenhancements.ACTION_UPDATE_INSTALL_RESULT";
    public static final long AUTO_CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L; // 12 hours
    public static final long MAX_APK_BYTES = 250L * 1024L * 1024L;
    private static final String CACHED_APK_NAME = "rambler-bangla-update.apk";
    private static final String CACHED_META_NAME = "rambler-bangla-update.meta";
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 5;
    private static final int INSTALL_REQUEST_CODE = 0x5242;
    private static final Object CHECK_LOCK = new Object();
    private static boolean checkInFlight = false;
    private static final List<CheckCallback> PENDING_CHECK_CALLBACKS =
            new ArrayList<CheckCallback>();
    private static final AtomicReference<DownloadAttempt> ACTIVE_ATTEMPT =
            new AtomicReference<DownloadAttempt>();
    private static final AtomicReference<HttpURLConnection> ACTIVE_DOWNLOAD_CONN =
            new AtomicReference<HttpURLConnection>();
    private static final AtomicBoolean INSTALL_IN_PROGRESS = new AtomicBoolean(false);
    private static final AtomicReference<VerifiedApkRecord> LAST_VERIFIED_APK =
            new AtomicReference<VerifiedApkRecord>();

    private static final class DownloadAttempt {
        final AtomicBoolean cancelled;
        final AtomicReference<HttpURLConnection> connection =
                new AtomicReference<HttpURLConnection>();

        DownloadAttempt(AtomicBoolean externalCancelFlag) {
            this.cancelled = externalCancelFlag != null
                    ? externalCancelFlag
                    : new AtomicBoolean(false);
        }

        boolean isCancelled() {
            return cancelled.get();
        }

        void setConnection(HttpURLConnection conn) {
            connection.set(conn);
            ACTIVE_DOWNLOAD_CONN.set(conn);
        }

        void clearConnection(HttpURLConnection conn) {
            connection.compareAndSet(conn, null);
            ACTIVE_DOWNLOAD_CONN.compareAndSet(conn, null);
        }

        void cancel() {
            cancelled.set(true);
            HttpURLConnection conn = connection.getAndSet(null);
            if (conn != null) {
                ACTIVE_DOWNLOAD_CONN.compareAndSet(conn, null);
                disconnectAsync(conn);
            }
        }
    }

    private static final class VerifiedApkRecord {
        final String canonicalPath;
        final String version;
        final String sha256Hex;

        VerifiedApkRecord(String canonicalPath, String version, String sha256Hex) {
            this.canonicalPath = canonicalPath;
            this.version = version;
            this.sha256Hex = sha256Hex;
        }
    }

    public static final class ReleaseInfo {
        public final String tagName;
        public final String version;
        public final String htmlUrl;
        public final String apkName;
        public final String apkDownloadUrl;
        public final long apkSizeBytes;
        public final String sha256SumsUrl;
        public final String notesPreview;

        public ReleaseInfo(
                String tagName,
                String version,
                String htmlUrl,
                String apkName,
                String apkDownloadUrl,
                long apkSizeBytes,
                String sha256SumsUrl,
                String notesPreview) {
            this.tagName = tagName == null ? "" : tagName;
            this.version = version == null ? "" : version;
            this.htmlUrl = htmlUrl == null ? "" : htmlUrl;
            this.apkName = apkName == null ? "" : apkName;
            this.apkDownloadUrl = apkDownloadUrl == null ? "" : apkDownloadUrl;
            this.apkSizeBytes = apkSizeBytes;
            this.sha256SumsUrl = sha256SumsUrl == null ? "" : sha256SumsUrl;
            this.notesPreview = notesPreview == null ? "" : notesPreview;
        }

        public boolean hasDirectApk() {
            return isAllowedDownloadUrl(apkDownloadUrl) && apkName.toLowerCase(Locale.US).endsWith(".apk");
        }
    }

    public interface CheckCallback {
        void onResult(ReleaseInfo latest, boolean updateAvailable, String errorMessage);
    }

    public interface DownloadCallback {
        void onProgress(int percent, long downloadedBytes, long totalBytes);
        void onReadyToInstall(File verifiedApk, String sha256Hex);
        void onError(String message);
    }

    public interface InstallStageCallback {
        void onStageProgress(int percent);
        void onCommitted(int sessionId);
        void onStageError(String message);
    }

    private RamblerAutoUpdater() {
    }

    public static String normalizeVersion(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            s = s.substring(1).trim();
        }
        int dash = s.indexOf('-');
        if (dash > 0) {
            s = s.substring(0, dash);
        }
        return s;
    }

    /**
     * Compares dotted numeric semantic versions (e.g. "v31.5.0" vs "31.4.1").
     * Returns &gt; 0 if {@code candidate} is newer than {@code current}.
     */
    public static int compareVersions(String candidate, String current) {
        String a = normalizeVersion(candidate);
        String b = normalizeVersion(current);
        if (a.equals(b)) {
            return 0;
        }
        String[] pa = a.isEmpty() ? new String[0] : a.split("\\.");
        String[] pb = b.isEmpty() ? new String[0] : b.split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length ? parseIntSafe(pa[i]) : 0;
            int vb = i < pb.length ? parseIntSafe(pb[i]) : 0;
            if (va != vb) {
                return Integer.compare(va, vb);
            }
        }
        return 0;
    }

    public static boolean isNewerVersion(String latestTag, String currentVersion) {
        return compareVersions(latestTag, currentVersion) > 0;
    }

    public static boolean isAllowedDownloadUrl(String url) {
        if (url == null) {
            return false;
        }
        String trimmed = url.trim();
        return trimmed.startsWith(ALLOWED_DOWNLOAD_PREFIX)
                && trimmed.indexOf('\n') < 0
                && trimmed.indexOf('\r') < 0
                && !trimmed.contains("..");
    }

    static boolean isAllowedHost(String host) {
        if (host == null) {
            return false;
        }
        String lower = host.trim().toLowerCase(Locale.US);
        return "github.com".equals(lower)
                || "api.github.com".equals(lower)
                || "objects.githubusercontent.com".equals(lower)
                || "release-assets.githubusercontent.com".equals(lower)
                || "github-releases.githubusercontent.com".equals(lower);
    }

    static boolean isAllowedRedirectUrl(URL url) {
        return url != null
                && "https".equalsIgnoreCase(url.getProtocol())
                && isAllowedHost(url.getHost());
    }

    private static int parseIntSafe(String part) {
        if (part == null || part.isEmpty()) {
            return 0;
        }
        long val = 0L;
        for (int i = 0; i < part.length(); i++) {
            char c = part.charAt(i);
            if (c < '0' || c > '9') {
                break;
            }
            val = val * 10L + (c - '0');
            if (val >= Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            }
        }
        return (int) val;
    }

    /**
     * Parses the GitHub Releases API JSON payload using pure Java (no Android org.json dependency)
     * so unit tests verify the exact runtime parser on JVM.
     */
    public static ReleaseInfo parseLatestReleaseJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        String tag = extractTopLevelJsonString(json, "tag_name");
        if (tag == null || tag.trim().isEmpty()) {
            return null;
        }
        String htmlUrl = extractTopLevelJsonString(json, "html_url");
        String body = extractTopLevelJsonString(json, "body");

        String apkName = "";
        String apkUrl = "";
        long apkSize = 0L;
        boolean matchedPrimaryApk = false;
        String sumsUrl = "";

        int assetsStart = findTopLevelValueStart(json, "assets");
        if (assetsStart >= 0 && assetsStart < json.length() && json.charAt(assetsStart) == '[') {
            int pos = assetsStart + 1;
            int len = json.length();
            boolean inStr = false;
            boolean esc = false;
            while (pos < len) {
                char c = json.charAt(pos);
                if (inStr) {
                    if (esc) {
                        esc = false;
                    } else if (c == '\\') {
                        esc = true;
                    } else if (c == '"') {
                        inStr = false;
                    }
                    pos++;
                    continue;
                }
                if (c == '"') {
                    inStr = true;
                    pos++;
                    continue;
                }
                if (c == ']') {
                    break;
                }
                if (c == '{') {
                    int objEnd = findMatchingBrace(json, pos);
                    if (objEnd < 0) {
                        break;
                    }
                    String obj = json.substring(pos, objEnd + 1);
                    String name = extractTopLevelJsonString(obj, "name");
                    String dl = extractTopLevelJsonString(obj, "browser_download_url");
                    long size = extractTopLevelJsonLong(obj, "size");
                    if (name != null && dl != null) {
                        String lower = name.toLowerCase(Locale.US);
                        if (lower.endsWith(".apk") && isAllowedDownloadUrl(dl)) {
                            boolean isPrimary = name.startsWith("RamblerBangla-");
                            if (isPrimary && !matchedPrimaryApk) {
                                apkName = name;
                                apkUrl = dl;
                                apkSize = size;
                                matchedPrimaryApk = true;
                            } else if (!matchedPrimaryApk && apkName.isEmpty()) {
                                apkName = name;
                                apkUrl = dl;
                                apkSize = size;
                            }
                        } else if ("sha256sums.txt".equals(lower) && isAllowedDownloadUrl(dl)) {
                            sumsUrl = dl;
                        }
                    }
                    pos = objEnd + 1;
                } else {
                    pos++;
                }
            }
        }

        String preview = summarizeNotes(body);
        return new ReleaseInfo(
                tag.trim(),
                normalizeVersion(tag),
                htmlUrl == null ? "" : htmlUrl,
                apkName,
                apkUrl,
                apkSize,
                sumsUrl,
                preview);
    }

    /** Extracts the 64-hex SHA-256 digest for {@code targetFileName} from {@code SHA256SUMS.txt}. */
    public static String parseExpectedSha256(String sumsText, String targetFileName) {
        if (sumsText == null || targetFileName == null || targetFileName.trim().isEmpty()) {
            return null;
        }
        String wanted = targetFileName.trim();
        for (String rawLine : sumsText.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\\s+", 2);
            if (parts.length == 2) {
                String digest = parts[0].trim().toLowerCase(Locale.US);
                String name = parts[1].trim();
                if (name.startsWith("*")) {
                    name = name.substring(1).trim();
                }
                if (wanted.equals(name) && digest.matches("[0-9a-f]{64}")) {
                    return digest;
                }
            }
        }
        return null;
    }

    static boolean shouldAutoCheckNow(long lastMs, long nowMs) {
        if (lastMs <= 0L) {
            return true;
        }
        // Trigger a fresh check if the wall clock jumped backward (nowMs < lastMs).
        if (nowMs < lastMs) {
            return true;
        }
        return (nowMs - lastMs) >= AUTO_CHECK_INTERVAL_MS;
    }

    public static void checkForUpdateAsync(Context context, boolean force, CheckCallback callback) {
        if (callback == null) {
            return;
        }
        final Context appCtx = context == null
                ? null
                : (context.getApplicationContext() != null
                        ? context.getApplicationContext()
                        : context);
        if (!force && appCtx != null) {
            if (!RamblerEnhancementsSettings.readAutoCheckUpdates(appCtx)) {
                return;
            }
            long lastMs = RamblerEnhancementsSettings.readLastUpdateCheckMs(appCtx);
            if (!shouldAutoCheckNow(lastMs, System.currentTimeMillis())) {
                return;
            }
        }
        synchronized (CHECK_LOCK) {
            PENDING_CHECK_CALLBACKS.add(callback);
            if (checkInFlight) {
                return;
            }
            checkInFlight = true;
        }
        Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            ReleaseInfo resultInfo = null;
            boolean resultNewer = false;
            String resultError = null;
            try {
                cleanupStaleCachedApk(appCtx, null);
                String json = httpGetText(RELEASE_API_URL, "application/vnd.github+json");
                ReleaseInfo info = parseLatestReleaseJson(json);
                if (info == null) {
                    resultError = "Could not parse GitHub release metadata.";
                } else {
                    if (appCtx != null) {
                        RamblerEnhancementsSettings.writeLastUpdateCheck(
                                appCtx, System.currentTimeMillis(), info.tagName);
                    }
                    resultInfo = info;
                    resultNewer = isNewerVersion(info.tagName, CURRENT_VERSION);
                    if (!resultNewer) {
                        cleanupStaleCachedApk(appCtx, info);
                    }
                }
            } catch (Throwable err) {
                Log.w(TAG, "Update check failed", err);
                resultError = err.getMessage() == null
                        ? err.getClass().getSimpleName()
                        : err.getMessage();
            }
            final List<CheckCallback> callbacks;
            synchronized (CHECK_LOCK) {
                callbacks = new ArrayList<CheckCallback>(PENDING_CHECK_CALLBACKS);
                PENDING_CHECK_CALLBACKS.clear();
                checkInFlight = false;
            }
            final ReleaseInfo finalInfo = resultInfo;
            final boolean finalNewer = resultNewer;
            final String finalError = resultError;
            main.post(() -> {
                for (CheckCallback cb : callbacks) {
                    try {
                        cb.onResult(finalInfo, finalNewer, finalError);
                    } catch (Throwable err) {
                        Log.w(TAG, "Update check callback failed", err);
                    }
                }
            });
        }, "rambler-update-check");
        worker.setDaemon(true);
        worker.start();
    }

    /** Deletes stale cached update APK if installed version is already >= cached version. */
    public static void cleanupStaleCachedApk(Context context) {
        cleanupStaleCachedApk(context, null);
    }

    private static void cleanupStaleCachedApk(Context context, ReleaseInfo latestRelease) {
        if (context == null || isDownloadInProgress() || isInstallInProgress()) {
            return;
        }
        try {
            File cacheDir = context.getCacheDir();
            if (cacheDir == null) {
                return;
            }
            File cachedApk = new File(cacheDir, CACHED_APK_NAME);
            File metaFile = new File(cacheDir, CACHED_META_NAME);
            if (!cachedApk.isFile()) {
                if (metaFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    metaFile.delete();
                }
                return;
            }
            boolean stale = false;
            VerifiedApkRecord meta = readCachedMeta(cachedApk, metaFile);
            if (meta != null && !meta.version.isEmpty()
                    && compareVersions(CURRENT_VERSION, meta.version) >= 0) {
                stale = true;
            }
            if (!stale && latestRelease != null
                    && !isNewerVersion(latestRelease.tagName, CURRENT_VERSION)) {
                stale = true;
            }
            if (!stale) {
                PackageManager pm = context.getPackageManager();
                if (pm != null) {
                    PackageInfo archive = pm.getPackageArchiveInfo(cachedApk.getAbsolutePath(), 0);
                    PackageInfo installed = pm.getPackageInfo(context.getPackageName(), 0);
                    if (archive != null && installed != null
                            && readVersionCode(installed) > readVersionCode(archive)) {
                        stale = true;
                    }
                }
            }
            if (stale) {
                //noinspection ResultOfMethodCallIgnored
                cachedApk.delete();
                if (metaFile.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    metaFile.delete();
                }
                LAST_VERIFIED_APK.set(null);
            }
        } catch (Throwable ignored) {
            // Best-effort cache cleanup.
        }
    }

    @SuppressWarnings("deprecation")
    private static long readVersionCode(PackageInfo info) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return info.getLongVersionCode();
        }
        return info.versionCode;
    }

    private static void disconnectAsync(final HttpURLConnection conn) {
        if (conn == null) {
            return;
        }
        Thread disconnectThread = new Thread(() -> {
            try {
                conn.disconnect();
            } catch (Throwable ignored) {
            }
        }, "rambler-update-cancel");
        disconnectThread.setDaemon(true);
        disconnectThread.start();
    }

    /** Cancels an active download and releases the single-flight slot so immediate retry works. */
    public static void cancelDownload(AtomicBoolean cancelFlag) {
        if (cancelFlag != null) {
            cancelFlag.set(true);
        }
        DownloadAttempt current = ACTIVE_ATTEMPT.get();
        if (current != null && (cancelFlag == null || current.cancelled == cancelFlag)) {
            ACTIVE_ATTEMPT.compareAndSet(current, null);
            current.cancel();
            return;
        }
        if (cancelFlag == null) {
            final HttpURLConnection conn = ACTIVE_DOWNLOAD_CONN.getAndSet(null);
            if (conn != null) {
                disconnectAsync(conn);
            }
        }
    }

    static boolean isDownloadInProgress() {
        DownloadAttempt current = ACTIVE_ATTEMPT.get();
        return current != null && !current.isCancelled();
    }

    static void setDownloadInProgressForTesting(boolean inProgress) {
        ACTIVE_ATTEMPT.set(inProgress ? new DownloadAttempt(null) : null);
    }

    static boolean isInstallInProgress() {
        return INSTALL_IN_PROGRESS.get();
    }

    static void setInstallInProgressForTesting(boolean inProgress) {
        INSTALL_IN_PROGRESS.set(inProgress);
    }

    public static void downloadAndVerifyAsync(
            Context context,
            ReleaseInfo info,
            DownloadCallback callback) {
        downloadAndVerifyAsync(context, info, null, callback);
    }

    public static void downloadAndVerifyAsync(
            Context context,
            ReleaseInfo info,
            AtomicBoolean cancelFlag,
            DownloadCallback callback) {
        if (context == null || info == null || callback == null) {
            return;
        }
        if (cancelFlag != null && cancelFlag.get()) {
            return;
        }
        if (!info.hasDirectApk()) {
            callback.onError("No verified direct APK found on release " + info.tagName + ".");
            return;
        }
        final DownloadAttempt attempt = new DownloadAttempt(cancelFlag);
        while (true) {
            DownloadAttempt existing = ACTIVE_ATTEMPT.get();
            if (existing == null || existing.isCancelled()) {
                if (ACTIVE_ATTEMPT.compareAndSet(existing, attempt)) {
                    break;
                }
                continue;
            }
            callback.onError("An update download is already in progress.");
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            File cacheDir = appCtx.getCacheDir();
            File target = new File(cacheDir, CACHED_APK_NAME);
            File metaFile = new File(cacheDir, CACHED_META_NAME);
            File temp = null;
            try {
                if (attempt.isCancelled()) {
                    return;
                }
                String expectedSha = null;
                if (isAllowedDownloadUrl(info.sha256SumsUrl)) {
                    String sums = httpGetTextCancellable(
                            info.sha256SumsUrl, "text/plain", attempt);
                    expectedSha = parseExpectedSha256(sums, info.apkName);
                }
                if (attempt.isCancelled()) {
                    return;
                }
                if (expectedSha == null) {
                    main.post(() -> callback.onError(
                            "Release SHA256SUMS.txt missing or invalid; aborting for safety."));
                    return;
                }

                temp = File.createTempFile("rambler-bangla-update-", ".apk.part", cacheDir);
                HttpURLConnection conn = openSafeConnectionFollowingRedirects(
                        info.apkDownloadUrl, "application/octet-stream", attempt);
                try {
                    if (attempt.isCancelled()) {
                        conn.disconnect();
                        return;
                    }
                    int code = conn.getResponseCode();
                    if (code != HttpURLConnection.HTTP_OK) {
                        main.post(() -> callback.onError("Download failed (HTTP " + code + ")."));
                        return;
                    }
                    if (!isAllowedRedirectUrl(conn.getURL())) {
                        main.post(() -> callback.onError(
                                "Blocked redirect to untrusted host; aborting for safety."));
                        return;
                    }
                    long contentLength = conn.getContentLengthLong();
                    if (contentLength > MAX_APK_BYTES) {
                        main.post(() -> callback.onError(
                                "Update APK exceeds maximum allowed size (250 MB)."));
                        return;
                    }
                    long total = contentLength > 0L ? contentLength : info.apkSizeBytes;
                    if (total > MAX_APK_BYTES) {
                        main.post(() -> callback.onError(
                                "Update APK exceeds maximum allowed size (250 MB)."));
                        return;
                    }
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    long downloaded = 0L;
                    int lastPct = -1;
                    try (InputStream in = new BufferedInputStream(conn.getInputStream());
                         FileOutputStream out = new FileOutputStream(temp)) {
                        byte[] buf = new byte[32 * 1024];
                        int n;
                        while ((n = in.read(buf)) != -1) {
                            if (attempt.isCancelled()) {
                                conn.disconnect();
                                return;
                            }
                            downloaded += n;
                            if (downloaded > MAX_APK_BYTES) {
                                conn.disconnect();
                                main.post(() -> callback.onError(
                                        "Update APK exceeds maximum allowed size (250 MB)."));
                                return;
                            }
                            out.write(buf, 0, n);
                            md.update(buf, 0, n);
                            if (total > 0L) {
                                int pct = (int) Math.min(100L, (downloaded * 100L) / total);
                                if (pct != lastPct) {
                                    lastPct = pct;
                                    final int fPct = pct;
                                    final long fDl = downloaded;
                                    final long fTot = total;
                                    main.post(() -> callback.onProgress(fPct, fDl, fTot));
                                }
                            }
                        }
                    }
                    if (attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt) {
                        conn.disconnect();
                        return;
                    }
                    String actualSha = toHex(md.digest());
                    if (!expectedSha.equalsIgnoreCase(actualSha)) {
                        // Fail closed: delete unverified file immediately
                        main.post(() -> callback.onError(
                                "SHA-256 mismatch! Download aborted for safety."));
                        return;
                    }
                    if (target.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        target.delete();
                    }
                    if (!temp.renameTo(target)) {
                        main.post(() -> callback.onError("Could not stage verified APK in cache."));
                        return;
                    }
                    VerifiedApkRecord record = new VerifiedApkRecord(
                            canonicalPathSafely(target),
                            normalizeVersion(info.tagName),
                            actualSha);
                    LAST_VERIFIED_APK.set(record);
                    writeCachedMeta(metaFile, record);
                    main.post(() -> callback.onReadyToInstall(target, actualSha));
                } finally {
                    attempt.clearConnection(conn);
                    conn.disconnect();
                }
            } catch (Throwable err) {
                if (attempt.isCancelled()) {
                    return;
                }
                Log.w(TAG, "Update download failed", err);
                String msg = err.getMessage() == null
                        ? err.getClass().getSimpleName()
                        : err.getMessage();
                main.post(() -> callback.onError(msg));
            } finally {
                if (temp != null && temp.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    temp.delete();
                }
                ACTIVE_ATTEMPT.compareAndSet(attempt, null);
            }
        }, "rambler-update-download");
        worker.setDaemon(true);
        worker.start();
    }

    public static boolean canRequestPackageInstalls(Context context) {
        if (context == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return true;
        }
        try {
            return context.getPackageManager().canRequestPackageInstalls();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void openUnknownAppSourcesSettings(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        Intent intent = new Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + activity.getPackageName()));
        activity.startActivity(intent);
    }

    /**
     * Streams a SHA-256-verified APK into Android's {@link PackageInstaller} on a background
     * thread (never blocking the UI thread), re-verifying its SHA-256 digest during staging
     * before committing to an explicit package-scoped {@link PendingIntent#getBroadcast} receiver.
     */
    public static void launchPackageInstallerAsync(
            Context context,
            File verifiedApk,
            InstallStageCallback callback) {
        String expectedSha = resolveExpectedShaForApk(context, verifiedApk);
        launchPackageInstallerAsync(context, verifiedApk, expectedSha, callback);
    }

    public static void launchPackageInstallerAsync(
            Context context,
            File verifiedApk,
            String expectedSha256,
            InstallStageCallback callback) {
        if (context == null || verifiedApk == null || !verifiedApk.isFile()) {
            if (callback != null) {
                callback.onStageError("Verified APK file missing.");
            }
            return;
        }
        final String normalizedExpectedSha = expectedSha256 == null
                ? null
                : expectedSha256.trim().toLowerCase(Locale.US);
        if (normalizedExpectedSha == null || !normalizedExpectedSha.matches("[0-9a-f]{64}")) {
            if (callback != null) {
                callback.onStageError(
                        "Missing expected SHA-256 digest; refusing to install unverified APK.");
            }
            return;
        }
        if (!INSTALL_IN_PROGRESS.compareAndSet(false, true)) {
            if (callback != null) {
                callback.onStageError("An update installation is already in progress.");
            }
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        final Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            PackageInstaller installer = appCtx.getPackageManager().getPackageInstaller();
            PackageInstaller.Session session = null;
            try {
                // Clean up any abandoned older sessions created by our own app
                try {
                    for (PackageInstaller.SessionInfo si : installer.getMySessions()) {
                        if (si != null && !si.isActive()) {
                            installer.abandonSession(si.getSessionId());
                        }
                    }
                } catch (Throwable ignored) {
                }

                long totalBytes = verifiedApk.length();
                if (totalBytes <= 0L || totalBytes > MAX_APK_BYTES) {
                    if (callback != null) {
                        main.post(() -> callback.onStageError(
                                "Verified APK size is invalid or exceeds 250 MB limit."));
                    }
                    return;
                }
                PackageInstaller.SessionParams params =
                        new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
                params.setAppPackageName(appCtx.getPackageName());
                params.setSize(totalBytes);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED);
                    params.setInstallScenario(PackageManager.INSTALL_SCENARIO_FAST);
                }
                int sessionId = installer.createSession(params);
                session = installer.openSession(sessionId);
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                long written = 0L;
                try (InputStream in = new BufferedInputStream(new FileInputStream(verifiedApk), 256 * 1024);
                     OutputStream out = session.openWrite("base.apk", 0L, totalBytes)) {
                    byte[] buf = new byte[256 * 1024];
                    int lastPct = -1;
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        written += n;
                        if (written > MAX_APK_BYTES) {
                            throw new IOException("APK exceeds maximum allowed size (250 MB).");
                        }
                        out.write(buf, 0, n);
                        md.update(buf, 0, n);
                        if (callback != null && totalBytes > 0L) {
                            int pct = (int) Math.min(100L, (written * 100L) / totalBytes);
                            if (pct != lastPct && (pct == 100 || pct - lastPct >= 5)) {
                                lastPct = pct;
                                final int fPct = pct;
                                main.post(() -> callback.onStageProgress(fPct));
                            }
                        }
                    }
                    session.fsync(out);
                }
                String actualSha = toHex(md.digest());
                if (written != totalBytes || !normalizedExpectedSha.equalsIgnoreCase(actualSha)) {
                    try {
                        session.abandon();
                    } catch (Throwable ignored) {
                    }
                    //noinspection ResultOfMethodCallIgnored
                    verifiedApk.delete();
                    LAST_VERIFIED_APK.set(null);
                    if (callback != null) {
                        main.post(() -> callback.onStageError(
                                "SHA-256 re-verification failed before install; aborted for safety."));
                    }
                    return;
                }

                Intent callbackIntent = new Intent(ACTION_INSTALL_RESULT);
                callbackIntent.setPackage(appCtx.getPackageName());
                int flags = PendingIntent.FLAG_UPDATE_CURRENT;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    flags |= PendingIntent.FLAG_MUTABLE;
                }
                PendingIntent pi = PendingIntent.getBroadcast(
                        appCtx, sessionId, callbackIntent, flags);
                session.commit(pi.getIntentSender());
                final int committedId = sessionId;
                if (callback != null) {
                    main.post(() -> callback.onCommitted(committedId));
                }
            } catch (Throwable err) {
                if (session != null) {
                    try {
                        session.abandon();
                    } catch (Throwable ignored) {
                    }
                }
                Log.w(TAG, "PackageInstaller commit failed", err);
                String msg = err.getMessage() == null ? err.getClass().getSimpleName() : err.getMessage();
                if (callback != null) {
                    main.post(() -> callback.onStageError(msg));
                }
            } finally {
                if (session != null) {
                    try {
                        session.close();
                    } catch (Throwable ignored) {
                    }
                }
                INSTALL_IN_PROGRESS.set(false);
            }
        }, "rambler-update-install");
        worker.setDaemon(true);
        worker.start();
    }

    static String sanitizeDownloadFileName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) {
            return "RamblerBangla-update.apk";
        }
        String raw = displayName.trim();
        // Strip any path segments before sanitizing characters.
        int lastSlash = Math.max(raw.lastIndexOf('/'), raw.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            if (lastSlash + 1 >= raw.length()) {
                return "RamblerBangla-update.apk";
            }
            raw = raw.substring(lastSlash + 1);
        }
        StringBuilder cleaned = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if ((c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '.'
                    || c == '-'
                    || c == '_') {
                cleaned.append(c);
            } else if (c == ' ') {
                cleaned.append('_');
            }
        }
        String sanitized = cleaned.toString();
        while (sanitized.contains("..")) {
            sanitized = sanitized.replace("..", "_");
        }
        while (sanitized.startsWith(".") || sanitized.startsWith("_")) {
            sanitized = sanitized.substring(1);
        }
        if (sanitized.isEmpty() || ".apk".equalsIgnoreCase(sanitized)
                || "apk".equalsIgnoreCase(sanitized)) {
            return "RamblerBangla-update.apk";
        }
        if (!sanitized.toLowerCase(Locale.US).endsWith(".apk")) {
            sanitized = sanitized + ".apk";
        }
        return sanitized;
    }

    /** Copies the SHA-256-verified APK into the device Downloads folder as a manual fallback. */
    public static String saveApkToDownloads(Context context, File verifiedApk, String displayName) throws IOException {
        if (context == null || verifiedApk == null || !verifiedApk.isFile()) {
            throw new IOException("Verified APK file missing.");
        }
        String fileName = sanitizeDownloadFileName(displayName);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive");
            cv.put(MediaStore.Downloads.RELATIVE_PATH, "Download/");
            cv.put(MediaStore.Downloads.IS_PENDING, 1);
            ContentResolver cr = context.getContentResolver();
            Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) {
                throw new IOException("Could not create file in Downloads.");
            }
            boolean completed = false;
            try {
                try (InputStream in = new BufferedInputStream(new FileInputStream(verifiedApk));
                     OutputStream out = cr.openOutputStream(uri)) {
                    if (out == null) {
                        throw new IOException("Could not open Downloads output stream.");
                    }
                    byte[] buf = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                    out.flush();
                }
                ContentValues publish = new ContentValues();
                publish.put(MediaStore.Downloads.IS_PENDING, 0);
                cr.update(uri, publish, null, null);
                completed = true;
                return "Download/" + fileName;
            } finally {
                if (!completed) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        File ext = context.getExternalFilesDir(null);
        if (ext == null) {
            throw new IOException("Storage unavailable.");
        }
        File dst = new File(ext, fileName);
        String extCanonical = ext.getCanonicalPath();
        String dstCanonical = dst.getCanonicalPath();
        if (!dstCanonical.startsWith(extCanonical + File.separator)) {
            throw new IOException("Invalid destination filename.");
        }
        try (InputStream in = new BufferedInputStream(new FileInputStream(verifiedApk));
             OutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
        }
        return dst.getAbsolutePath();
    }

    private static String resolveExpectedShaForApk(Context context, File apk) {
        if (apk == null) {
            return null;
        }
        String canonical = canonicalPathSafely(apk);
        VerifiedApkRecord mem = LAST_VERIFIED_APK.get();
        if (mem != null && canonical.equals(mem.canonicalPath)) {
            return mem.sha256Hex;
        }
        if (context != null && context.getCacheDir() != null) {
            File metaFile = new File(context.getCacheDir(), CACHED_META_NAME);
            VerifiedApkRecord disk = readCachedMeta(apk, metaFile);
            if (disk != null && canonical.equals(disk.canonicalPath)) {
                return disk.sha256Hex;
            }
        }
        return null;
    }

    private static String canonicalPathSafely(File file) {
        try {
            return file.getCanonicalPath();
        } catch (IOException ignored) {
            return file.getAbsolutePath();
        }
    }

    private static void writeCachedMeta(File metaFile, VerifiedApkRecord record) {
        if (metaFile == null || record == null) {
            return;
        }
        try (FileOutputStream out = new FileOutputStream(metaFile)) {
            String payload = record.version + "\n" + record.sha256Hex + "\n";
            out.write(payload.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
            // Best-effort sidecar metadata.
        }
    }

    private static VerifiedApkRecord readCachedMeta(File cachedApk, File metaFile) {
        if (cachedApk == null || metaFile == null || !metaFile.isFile()) {
            return null;
        }
        try (InputStream in = new BufferedInputStream(new FileInputStream(metaFile))) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[512];
            int n;
            while ((n = in.read(chunk)) != -1) {
                buf.write(chunk, 0, n);
                if (buf.size() > 2048) {
                    return null;
                }
            }
            String text = new String(buf.toByteArray(), StandardCharsets.UTF_8);
            String[] lines = text.split("\\r?\\n");
            if (lines.length < 2) {
                return null;
            }
            String version = lines[0].trim();
            String sha = lines[1].trim().toLowerCase(Locale.US);
            if (!sha.matches("[0-9a-f]{64}")) {
                return null;
            }
            return new VerifiedApkRecord(canonicalPathSafely(cachedApk), version, sha);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static HttpURLConnection openSingleHopConnection(URL url, String accept)
            throws IOException {
        if (!isAllowedRedirectUrl(url)) {
            throw new IOException("Blocked request to untrusted host.");
        }
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setRequestProperty("User-Agent", "Rambler-Bangla/" + CURRENT_VERSION);
        if (accept != null) {
            conn.setRequestProperty("Accept", accept);
        }
        return conn;
    }

    private static HttpURLConnection openSafeConnectionFollowingRedirects(
            String rawUrl, String accept, DownloadAttempt attempt) throws IOException {
        URL currentUrl = new URL(rawUrl);
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (attempt != null && attempt.isCancelled()) {
                throw new IOException("Cancelled");
            }
            HttpURLConnection conn = openSingleHopConnection(currentUrl, accept);
            boolean keepOpen = false;
            try {
                if (attempt != null) {
                    attempt.setConnection(conn);
                    if (attempt.isCancelled()) {
                        throw new IOException("Cancelled");
                    }
                }
                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM
                        || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER
                        || code == 307
                        || code == 308) {
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.trim().isEmpty()) {
                        throw new IOException("Redirect missing Location header.");
                    }
                    URL nextUrl = new URL(currentUrl, location.trim());
                    if (!isAllowedRedirectUrl(nextUrl)) {
                        throw new IOException("Blocked redirect to untrusted host.");
                    }
                    currentUrl = nextUrl;
                    continue;
                }
                if (!isAllowedRedirectUrl(conn.getURL())) {
                    throw new IOException("Blocked redirect to untrusted host.");
                }
                keepOpen = true;
                return conn;
            } finally {
                if (!keepOpen) {
                    if (attempt != null) {
                        attempt.clearConnection(conn);
                    }
                    conn.disconnect();
                }
            }
        }
        throw new IOException("Too many redirects.");
    }

    private static String httpGetText(String rawUrl, String accept) throws IOException {
        return httpGetTextCancellable(rawUrl, accept, null);
    }

    private static String httpGetTextCancellable(
            String rawUrl, String accept, DownloadAttempt attempt) throws IOException {
        HttpURLConnection conn = openSafeConnectionFollowingRedirects(rawUrl, accept, attempt);
        try {
            if (attempt != null && attempt.isCancelled()) {
                throw new IOException("Cancelled");
            }
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + code);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = new BufferedInputStream(conn.getInputStream())) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (attempt != null && attempt.isCancelled()) {
                        throw new IOException("Cancelled");
                    }
                    out.write(buf, 0, n);
                    if (out.size() > 512 * 1024) {
                        throw new IOException("Response too large");
                    }
                }
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            if (attempt != null) {
                attempt.clearConnection(conn);
            }
            conn.disconnect();
        }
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

    private static int findMatchingBrace(String s, int openIdx) {
        int depth = 0;
        boolean inStr = false;
        boolean esc = false;
        for (int i = openIdx; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inStr) {
                if (esc) {
                    esc = false;
                } else if (c == '\\') {
                    esc = true;
                } else if (c == '"') {
                    inStr = false;
                }
            } else {
                if (c == '"') {
                    inStr = true;
                } else if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    private static String extractTopLevelJsonString(String json, String key) {
        int v = findTopLevelValueStart(json, key);
        if (v < 0 || v >= json.length() || json.charAt(v) != '"') {
            return null;
        }
        return readJsonString(json, v);
    }

    private static long extractTopLevelJsonLong(String json, String key) {
        int v = findTopLevelValueStart(json, key);
        if (v < 0 || v >= json.length()) {
            return 0L;
        }
        int end = v;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        if (end == v) {
            return 0L;
        }
        try {
            return Long.parseLong(json.substring(v, end));
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    /**
     * Depth-aware JSON scanner that locates {@code key} strictly at top object depth
     * ({@code braceDepth == 1 && bracketDepth == 0}), skipping string literals, escapes,
     * arrays, and nested objects so keys mentioned inside release markdown never shadow
     * GitHub's outer release metadata.
     */
    private static int findTopLevelValueStart(String json, String key) {
        if (json == null || key == null) {
            return -1;
        }
        int len = json.length();
        int braceDepth = 0;
        int bracketDepth = 0;
        boolean inStr = false;
        boolean esc = false;
        for (int i = 0; i < len; i++) {
            char c = json.charAt(i);
            if (inStr) {
                if (esc) {
                    esc = false;
                } else if (c == '\\') {
                    esc = true;
                } else if (c == '"') {
                    inStr = false;
                }
                continue;
            }
            if (c == '"') {
                if (braceDepth == 1 && bracketDepth == 0) {
                    int endQuote = skipJsonStringEnd(json, i);
                    String cand = readJsonString(json, i);
                    int after = skipWs(json, endQuote + 1);
                    if (after < len && json.charAt(after) == ':' && key.equals(cand)) {
                        return skipWs(json, after + 1);
                    }
                    i = endQuote;
                    continue;
                }
                inStr = true;
            } else if (c == '{') {
                braceDepth++;
            } else if (c == '}') {
                if (braceDepth > 0) braceDepth--;
            } else if (c == '[') {
                bracketDepth++;
            } else if (c == ']') {
                if (bracketDepth > 0) bracketDepth--;
            }
        }
        return -1;
    }

    private static int skipJsonStringEnd(String s, int openQuote) {
        int i = openQuote + 1;
        boolean esc = false;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (esc) {
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else if (c == '"') {
                return i;
            }
            i++;
        }
        return s.length() - 1;
    }

    private static int skipWs(String s, int i) {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
        return i;
    }

    private static String readJsonString(String s, int openQuote) {
        StringBuilder sb = new StringBuilder();
        int i = openQuote + 1;
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\' && i < s.length()) {
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'u':
                        if (i + 4 <= s.length()) {
                            try {
                                sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                                i += 4;
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        break;
                    default:
                        sb.append(e);
                        break;
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String summarizeNotes(String body) {
        if (body == null || body.trim().isEmpty()) {
            return "New Rambler Bangla release is available on GitHub.";
        }
        StringBuilder out = new StringBuilder();
        int lines = 0;
        for (String raw : body.split("\\r?\\n")) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("```") || line.startsWith("|")) {
                continue;
            }
            line = line.replaceAll("^#{1,4}\\s*", "").replace("**", "");
            if (out.length() > 0) {
                out.append('\n');
            }
            out.append(line);
            lines++;
            if (lines >= 6 || out.length() >= 360) {
                break;
            }
        }
        return out.length() == 0 ? "New Rambler Bangla release is available on GitHub." : out.toString();
    }
}
