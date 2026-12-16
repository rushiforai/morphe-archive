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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Checks {@code muhib-karim/Rambler-Bangla} GitHub Releases for newer maintainer-signed APKs,
 * verifies the downloaded APK's SHA-256 digest against {@code SHA256SUMS.txt}, and launches
 * Android's native 1-tap {@link PackageInstaller} update confirmation sheet.
 */
public final class RamblerAutoUpdater {
    private static final String TAG = "RamblerUpdater";
    public static final String CURRENT_VERSION = "40.17.0";
    public static final String REPO_SLUG = "muhib-karim/Rambler-Bangla";
    public static final String REPO_WEB_PREFIX = "https://github.com/" + REPO_SLUG + "/";
    public static final String RELEASES_PAGE_URL = REPO_WEB_PREFIX + "releases";
    public static final String RELEASE_API_URL =
            "https://api.github.com/repos/" + REPO_SLUG + "/releases/latest";
    public static final String LATEST_WEB_RELEASE_URL =
            "https://github.com/" + REPO_SLUG + "/releases/latest";
    private static final String RELEASE_TAG_PATH_PREFIX = "/" + REPO_SLUG + "/releases/tag/";
    public static final String ALLOWED_DOWNLOAD_PREFIX =
            "https://github.com/" + REPO_SLUG + "/releases/download/";
    private static final String GITHUB_API_VERSION = "2022-11-28";
    private static final long DEFAULT_RATE_LIMIT_COOLDOWN_MS = 15L * 60L * 1000L;
    private static final long MIN_RATE_LIMIT_COOLDOWN_MS = 60L * 1000L;
    private static final long MAX_RATE_LIMIT_COOLDOWN_MS = 60L * 60L * 1000L;
    public static final String ACTION_INSTALL_RESULT =
            "dev.abotmaker.ramblerenhancements.ACTION_UPDATE_INSTALL_RESULT";
    public static final long AUTO_CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L;
    public static final long MAX_APK_BYTES = 250L * 1024L * 1024L;
    private static final String CACHED_APK_NAME = "rambler-bangla-update.apk";
    private static final String CACHED_META_NAME = "rambler-bangla-update.meta";
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 5;
    private static final Object CHECK_LOCK = new Object();
    private static final Object CACHE_FILE_LOCK = new Object();
    private static boolean checkInFlight = false;
    private static final List<CheckCallback> PENDING_CHECK_CALLBACKS = new ArrayList<>();
    private static final AtomicReference<DownloadAttempt> ACTIVE_ATTEMPT = new AtomicReference<>();
    private static final AtomicReference<HttpURLConnection> ACTIVE_DOWNLOAD_CONN = new AtomicReference<>();
    private static final AtomicBoolean INSTALL_IN_PROGRESS = new AtomicBoolean(false);
    private static final AtomicReference<VerifiedApkRecord> LAST_VERIFIED_APK = new AtomicReference<>();
    private static volatile UpdateHttpClient httpClientOverrideForTesting;

    private static final Set<String> ALLOWED_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "github.com", "api.github.com", "objects.githubusercontent.com",
            "release-assets.githubusercontent.com", "github-releases.githubusercontent.com")));

    /** Minimal HTTP response snapshot used for ETag caching and zero-quota fallback checks. */
    static final class HttpResult {
        final int statusCode;
        final String body, location, etag, rateLimitRemaining, rateLimitReset;

        HttpResult(int statusCode, String body, String location, String etag,
                String rateLimitRemaining, String rateLimitReset) {
            this.statusCode = statusCode;
            this.body = body == null ? "" : body;
            this.location = location == null ? "" : location;
            this.etag = etag == null ? "" : etag;
            this.rateLimitRemaining = rateLimitRemaining == null ? "" : rateLimitRemaining;
            this.rateLimitReset = rateLimitReset == null ? "" : rateLimitReset;
        }
    }

    /** Injectable update metadata transport for deterministic offline tests. */
    interface UpdateHttpClient {
        HttpResult fetchReleaseApi(String url, String ifNoneMatch) throws IOException;
        HttpResult fetchLatestRedirect(String url) throws IOException;
        String fetchText(String url, String accept) throws IOException;
        long fetchContentLength(String url) throws IOException;
    }

    private static final UpdateHttpClient DEFAULT_HTTP_CLIENT = new UpdateHttpClient() {
        @Override
        public HttpResult fetchReleaseApi(String url, String ifNoneMatch) throws IOException {
            HttpURLConnection conn = openSafeConnectionFollowingRedirects(
                    url, null, "application/vnd.github+json", null, ifNoneMatch, true);
            try {
                int code = conn.getResponseCode();
                String body = code == HttpURLConnection.HTTP_OK
                        ? readBoundedResponseText(conn.getInputStream(), null) : "";
                return new HttpResult(code, body, "", conn.getHeaderField("ETag"),
                        conn.getHeaderField("X-RateLimit-Remaining"), conn.getHeaderField("X-RateLimit-Reset"));
            } finally {
                conn.disconnect();
            }
        }

        @Override
        public HttpResult fetchLatestRedirect(String url) throws IOException {
            HttpURLConnection conn = openSingleHopConnection(new URL(url), "text/html", null, false);
            try {
                return new HttpResult(conn.getResponseCode(), "", conn.getHeaderField("Location"), "", "", "");
            } finally {
                conn.disconnect();
            }
        }

        @Override
        public String fetchText(String url, String accept) throws IOException {
            return httpGetTextCancellable(url, accept, null);
        }

        @Override
        public long fetchContentLength(String url) throws IOException {
            HttpURLConnection conn = openSafeConnectionFollowingRedirects(url, "HEAD", "*/*", null, null, false);
            try {
                return conn.getResponseCode() == HttpURLConnection.HTTP_OK ? conn.getContentLengthLong() : -1L;
            } finally {
                conn.disconnect();
            }
        }
    };

    static void setHttpClientForTesting(UpdateHttpClient client) { httpClientOverrideForTesting = client; }

    private static final class DownloadAttempt {
        final AtomicBoolean cancelled;
        final AtomicReference<HttpURLConnection> connection = new AtomicReference<>();

        DownloadAttempt(AtomicBoolean externalCancelFlag) {
            this.cancelled = externalCancelFlag != null ? externalCancelFlag : new AtomicBoolean(false);
        }

        boolean isCancelled() { return cancelled.get(); }

        void setConnection(HttpURLConnection conn) {
            if (isCancelled() || ACTIVE_ATTEMPT.get() != this) return;
            connection.set(conn);
            if (ACTIVE_ATTEMPT.get() == this && !isCancelled()) ACTIVE_DOWNLOAD_CONN.set(conn);
            else clearConnection(conn);
            if (isCancelled()) clearConnection(conn);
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
        final String canonicalPath, version, sha256Hex;

        VerifiedApkRecord(String canonicalPath, String version, String sha256Hex) {
            this.canonicalPath = canonicalPath;
            this.version = version;
            this.sha256Hex = sha256Hex;
        }
    }

    public static final class ReleaseInfo {
        public final String tagName, version, htmlUrl, apkName, apkDownloadUrl, sha256SumsUrl, notesPreview;
        public final long apkSizeBytes;

        public ReleaseInfo(String tagName, String version, String htmlUrl, String apkName,
                String apkDownloadUrl, long apkSizeBytes, String sha256SumsUrl, String notesPreview) {
            this.tagName = tagName == null ? "" : tagName;
            this.version = version == null ? "" : version;
            this.htmlUrl = sanitizeHtmlUrl(htmlUrl);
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

    private RamblerAutoUpdater() {}

    private static boolean hasTrustedPrefixNoTraversal(String trimmed, String prefix) {
        return trimmed.startsWith(prefix) && trimmed.indexOf('\n') < 0 && trimmed.indexOf('\r') < 0
                && !trimmed.contains("..") && !trimmed.toLowerCase(Locale.US).contains("%2e");
    }

    public static String sanitizeHtmlUrl(String rawUrl) {
        if (rawUrl != null) {
            String trimmed = rawUrl.trim();
            if (hasTrustedPrefixNoTraversal(trimmed, REPO_WEB_PREFIX)) return trimmed;
        }
        return RELEASES_PAGE_URL;
    }

    private static String stripLeadingV(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        return (s.startsWith("v") || s.startsWith("V")) ? s.substring(1).trim() : s;
    }

    public static String normalizeVersion(String raw) {
        String s = stripLeadingV(raw);
        int plus = s.indexOf('+');
        if (plus > 0) s = s.substring(0, plus);
        int dash = s.indexOf('-');
        return dash > 0 ? s.substring(0, dash) : s;
    }

    private static String extractPrerelease(String raw) {
        String s = stripLeadingV(raw);
        int plus = s.indexOf('+');
        if (plus >= 0) s = s.substring(0, plus);
        int dash = s.indexOf('-');
        return (dash > 0 && dash + 1 < s.length()) ? s.substring(dash + 1).trim() : "";
    }

    private static int comparePrerelease(String preA, String preB) {
        String[] pa = preA.split("\\."), pb = preB.split("\\.");
        int minLen = Math.min(pa.length, pb.length);
        for (int i = 0; i < minLen; i++) {
            if (pa[i].equalsIgnoreCase(pb[i])) continue;
            boolean aNum = isAllAsciiDigits(pa[i]), bNum = isAllAsciiDigits(pb[i]);
            int cmp = (aNum && bNum)
                    ? Integer.compare(parseIntSafe(pa[i]), parseIntSafe(pb[i]))
                    : (aNum != bNum ? (aNum ? -1 : 1) : pa[i].compareToIgnoreCase(pb[i]));
            if (cmp != 0) return cmp;
        }
        return Integer.compare(pa.length, pb.length);
    }

    private static boolean isAllAsciiDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) < '0' || s.charAt(i) > '9') return false;
        return true;
    }

    /** Compares semantic versions, ranking stable above prerelease when numeric cores match. */
    public static int compareVersions(String candidate, String current) {
        String a = normalizeVersion(candidate), b = normalizeVersion(current);
        String[] pa = a.isEmpty() ? new String[0] : a.split("\\.");
        String[] pb = b.isEmpty() ? new String[0] : b.split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length ? parseIntSafe(pa[i]) : 0;
            int vb = i < pb.length ? parseIntSafe(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        String preA = extractPrerelease(candidate), preB = extractPrerelease(current);
        if (preA.isEmpty() && preB.isEmpty()) return 0;
        if (preA.isEmpty()) return 1;
        return preB.isEmpty() ? -1 : comparePrerelease(preA, preB);
    }

    public static boolean isNewerVersion(String latestTag, String currentVersion) {
        return compareVersions(latestTag, currentVersion) > 0;
    }

    public static boolean isAllowedDownloadUrl(String url) {
        return url != null && hasTrustedPrefixNoTraversal(url.trim(), ALLOWED_DOWNLOAD_PREFIX);
    }

    static boolean isAllowedHost(String host) {
        return host != null && ALLOWED_HOSTS.contains(host.trim().toLowerCase(Locale.US));
    }

    static boolean isAllowedRedirectUrl(URL url) {
        if (url == null || !"https".equalsIgnoreCase(url.getProtocol())
                || !isAllowedHost(url.getHost()) || url.getUserInfo() != null) {
            return false;
        }
        int port = url.getPort();
        return port == -1 || port == 443;
    }

    private static boolean isRedirectStatus(int code) {
        return code == HttpURLConnection.HTTP_MOVED_PERM || code == HttpURLConnection.HTTP_MOVED_TEMP
                || code == HttpURLConnection.HTTP_SEE_OTHER || code == 307 || code == 308;
    }

    private static boolean isValidSha256Hex(String sha) { return sha != null && sha.matches("[0-9a-f]{64}"); }

    private static boolean isSafeFilenameChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                || c == '.' || c == '-' || c == '_';
    }

    private static int parseIntSafe(String part) {
        if (part == null || part.isEmpty()) return 0;
        long val = 0L;
        for (int i = 0; i < part.length(); i++) {
            char c = part.charAt(i);
            if (c < '0' || c > '9') break;
            val = val * 10L + (c - '0');
            if (val >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
        }
        return (int) val;
    }

    /** Pure-Java GitHub Releases JSON parser (runs identically on JVM unit tests and Android). */
    public static ReleaseInfo parseLatestReleaseJson(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        String tag = extractTopLevelJsonString(json, "tag_name");
        if (tag == null || tag.trim().isEmpty()) return null;
        String htmlUrl = extractTopLevelJsonString(json, "html_url");
        String body = extractTopLevelJsonString(json, "body");

        String apkName = "", apkUrl = "", sumsUrl = "";
        long apkSize = 0L;
        boolean matchedPrimaryApk = false;

        int assetsStart = findTopLevelValueStart(json, "assets");
        if (assetsStart >= 0 && assetsStart < json.length() && json.charAt(assetsStart) == '[') {
            int pos = assetsStart + 1, len = json.length();
            while (pos < len) {
                char c = json.charAt(pos);
                if (c == '"') { pos = skipJsonStringEnd(json, pos) + 1; continue; }
                if (c == ']') break;
                if (c == '{') {
                    int objEnd = findMatchingBrace(json, pos);
                    if (objEnd < 0) break;
                    String obj = json.substring(pos, objEnd + 1);
                    String name = extractTopLevelJsonString(obj, "name");
                    String dl = extractTopLevelJsonString(obj, "browser_download_url");
                    long size = extractTopLevelJsonLong(obj, "size");
                    if (name != null && dl != null && isAllowedDownloadUrl(dl)) {
                        String lower = name.toLowerCase(Locale.US);
                        if (lower.endsWith(".apk")) {
                            boolean isPrimary = name.startsWith("RamblerBangla-");
                            if ((isPrimary && !matchedPrimaryApk) || (!matchedPrimaryApk && apkName.isEmpty())) {
                                apkName = name;
                                apkUrl = dl;
                                apkSize = size;
                                matchedPrimaryApk = isPrimary;
                            }
                        } else if ("sha256sums.txt".equals(lower)) {
                            sumsUrl = dl;
                        }
                    }
                    pos = objEnd + 1;
                } else {
                    pos++;
                }
            }
        }
        return new ReleaseInfo(tag.trim(), normalizeVersion(tag), htmlUrl == null ? "" : htmlUrl,
                apkName, apkUrl, apkSize, sumsUrl, summarizeNotes(body));
    }

    private static String[] parseSha256SumsLine(String rawLine) {
        String line = rawLine.trim();
        if (line.isEmpty() || line.startsWith("#")) return null;
        String[] parts = line.split("\\s+", 2);
        if (parts.length != 2) return null;
        String digest = parts[0].trim().toLowerCase(Locale.US);
        String name = parts[1].trim();
        if (name.startsWith("*")) name = name.substring(1).trim();
        return isValidSha256Hex(digest) ? new String[]{digest, name} : null;
    }

    public static String parseExpectedSha256(String sumsText, String targetFileName) {
        if (sumsText == null || targetFileName == null || targetFileName.trim().isEmpty()) return null;
        String wanted = targetFileName.trim();
        for (String rawLine : sumsText.split("\\r?\\n")) {
            String[] parsed = parseSha256SumsLine(rawLine);
            if (parsed != null && wanted.equals(parsed[1])) return parsed[0];
        }
        return null;
    }

    public static String parsePrimaryApkNameFromSha256Sums(String sumsText) {
        if (sumsText == null || sumsText.trim().isEmpty()) return null;
        String fallbackApk = null;
        for (String rawLine : sumsText.split("\\r?\\n")) {
            String[] parsed = parseSha256SumsLine(rawLine);
            if (parsed == null || !isSafeReleaseAssetApkName(parsed[1])) continue;
            if (parsed[1].startsWith("RamblerBangla-")) return parsed[1];
            if (fallbackApk == null) fallbackApk = parsed[1];
        }
        return fallbackApk;
    }

    static boolean isSafeReleaseAssetApkName(String name) {
        if (name == null) return false;
        String trimmed = name.trim();
        if (trimmed.isEmpty() || trimmed.length() > 160
                || !trimmed.toLowerCase(Locale.US).endsWith(".apk") || trimmed.contains("..")) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) if (!isSafeFilenameChar(trimmed.charAt(i))) return false;
        return true;
    }

    public static String parseReleaseTagFromRedirectLocation(String location) {
        if (location == null || location.trim().isEmpty()) return null;
        try {
            URL resolved = new URL(new URL(LATEST_WEB_RELEASE_URL), location.trim());
            int port = resolved.getPort();
            if (!"https".equalsIgnoreCase(resolved.getProtocol())
                    || !"github.com".equalsIgnoreCase(resolved.getHost())
                    || resolved.getUserInfo() != null || (port != -1 && port != 443)
                    || resolved.getQuery() != null || resolved.getRef() != null) {
                return null;
            }
            String path = resolved.getPath();
            if (path == null || !path.startsWith(RELEASE_TAG_PATH_PREFIX)) return null;
            String tag = path.substring(RELEASE_TAG_PATH_PREFIX.length()).trim();
            return (tag.isEmpty() || tag.length() > 64 || tag.contains("..") || tag.indexOf('/') >= 0
                    || !tag.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")) ? null : tag;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Fetches latest {@link ReleaseInfo} using ETag-cached GitHub REST API with automatic
     * zero-API-quota fallback to {@code github.com/.../releases/latest} + {@code SHA256SUMS.txt}.
     */
    static ReleaseInfo fetchLatestReleaseInfo(Context appCtx, long nowMs) throws IOException {
        UpdateHttpClient client = httpClientOverrideForTesting != null ? httpClientOverrideForTesting : DEFAULT_HTTP_CLIENT;
        String cachedEtag = appCtx == null ? "" : RamblerEnhancementsSettings.readUpdateApiEtag(appCtx);
        String cachedJson = appCtx == null ? "" : RamblerEnhancementsSettings.readUpdateCachedJson(appCtx);
        long rateLimitResetMs = appCtx == null ? 0L : RamblerEnhancementsSettings.readUpdateRateLimitResetMs(appCtx);

        int apiStatus = 0;
        boolean apiRateLimited = false;
        IOException apiException = null;
        boolean inCooldown = rateLimitResetMs > nowMs && (rateLimitResetMs - nowMs) <= MAX_RATE_LIMIT_COOLDOWN_MS;

        if (!inCooldown) {
            try {
                String etagToSend = (cachedEtag != null && !cachedEtag.isEmpty()
                        && cachedJson != null && !cachedJson.isEmpty()) ? cachedEtag : null;
                HttpResult apiResp = client.fetchReleaseApi(RELEASE_API_URL, etagToSend);
                apiStatus = apiResp == null ? 0 : apiResp.statusCode;
                if (apiResp != null && apiResp.statusCode == HttpURLConnection.HTTP_OK) {
                    ReleaseInfo parsed = parseLatestReleaseJson(apiResp.body);
                    if (parsed != null) {
                        if (appCtx != null) RamblerEnhancementsSettings.writeUpdateApiCache(appCtx, apiResp.etag, apiResp.body);
                        return parsed;
                    }
                    apiException = new IOException("Could not parse GitHub release metadata.");
                } else if (apiResp != null && apiResp.statusCode == HttpURLConnection.HTTP_NOT_MODIFIED) {
                    ReleaseInfo cached = parseLatestReleaseJson(cachedJson);
                    if (cached != null) return cached;
                    apiException = new IOException("Cached release metadata was invalid.");
                } else if (apiResp != null && (apiResp.statusCode == HttpURLConnection.HTTP_FORBIDDEN || apiResp.statusCode == 429)) {
                    apiRateLimited = true;
                    if (appCtx != null) {
                        RamblerEnhancementsSettings.writeUpdateRateLimitResetMs(appCtx,
                                computeRateLimitCooldownEpochMs(nowMs, apiResp.rateLimitRemaining, apiResp.rateLimitReset));
                    }
                    apiException = new IOException("HTTP " + apiResp.statusCode);
                } else {
                    apiException = new IOException("HTTP " + apiStatus);
                }
            } catch (IOException err) {
                apiException = err;
            }
        } else {
            apiRateLimited = true;
            apiStatus = HttpURLConnection.HTTP_FORBIDDEN;
        }

        IOException fallbackException = null;
        try {
            ReleaseInfo webFallback = fetchLatestReleaseViaWebFallback(client);
            if (webFallback != null) return webFallback;
        } catch (IOException fallbackErr) {
            Log.w(TAG, "GitHub web release fallback failed", fallbackErr);
            fallbackException = fallbackErr;
            if (apiException == null) apiException = fallbackErr;
        }

        if (inCooldown && fallbackException != null) throw fallbackException;
        if (apiRateLimited || apiStatus == HttpURLConnection.HTTP_FORBIDDEN || apiStatus == 429) {
            throw new IOException("GitHub rate-limited this network IP (HTTP " + (apiStatus > 0 ? apiStatus : 403)
                    + "). Switch network/Wi-Fi, retry in a few minutes, or tap Open GitHub Releases.");
        }
        throw apiException != null ? apiException : new IOException("Could not reach GitHub Releases.");
    }

    static long computeRateLimitCooldownEpochMs(long nowMs, String remainingHeader, String resetEpochSecondsHeader) {
        if (resetEpochSecondsHeader != null && !resetEpochSecondsHeader.trim().isEmpty()) {
            try {
                long resetSec = Long.parseLong(resetEpochSecondsHeader.trim());
                if (resetSec > 0L && resetSec <= Long.MAX_VALUE / 1000L) {
                    long resetMs = resetSec * 1000L;
                    if (resetMs > nowMs) {
                        return nowMs + Math.max(MIN_RATE_LIMIT_COOLDOWN_MS, Math.min(MAX_RATE_LIMIT_COOLDOWN_MS, resetMs - nowMs));
                    }
                }
            } catch (NumberFormatException ignored) {}
        }
        return nowMs + DEFAULT_RATE_LIMIT_COOLDOWN_MS;
    }

    private static ReleaseInfo fetchLatestReleaseViaWebFallback(UpdateHttpClient client) throws IOException {
        HttpResult redirect = client.fetchLatestRedirect(LATEST_WEB_RELEASE_URL);
        if (redirect == null) return null;
        if (!isRedirectStatus(redirect.statusCode)) {
            throw new IOException("Unexpected redirect status HTTP " + redirect.statusCode);
        }
        String tag = parseReleaseTagFromRedirectLocation(redirect.location);
        if (tag == null) throw new IOException("Could not resolve verified release tag from GitHub redirect.");
        String sumsUrl = ALLOWED_DOWNLOAD_PREFIX + tag + "/SHA256SUMS.txt";
        if (!isAllowedDownloadUrl(sumsUrl)) throw new IOException("Blocked untrusted SHA256SUMS URL.");
        String apkName = parsePrimaryApkNameFromSha256Sums(client.fetchText(sumsUrl, "text/plain"));
        if (apkName == null) throw new IOException("Release SHA256SUMS.txt did not list a verified APK.");
        String apkUrl = ALLOWED_DOWNLOAD_PREFIX + tag + "/" + apkName;
        if (!isAllowedDownloadUrl(apkUrl)) throw new IOException("Blocked untrusted APK download URL.");
        long apkSize = 0L;
        try {
            long contentLen = client.fetchContentLength(apkUrl);
            if (contentLen > 0L && contentLen <= MAX_APK_BYTES) apkSize = contentLen;
        } catch (Throwable ignored) {}
        return new ReleaseInfo(tag, normalizeVersion(tag), REPO_WEB_PREFIX + "releases/tag/" + tag,
                apkName, apkUrl, apkSize, sumsUrl,
                "Latest release " + tag + " (verified via GitHub Releases with full SHA-256 check).");
    }

    static boolean shouldAutoCheckNow(long lastMs, long nowMs) {
        return lastMs <= 0L || nowMs < lastMs || (nowMs - lastMs) >= AUTO_CHECK_INTERVAL_MS;
    }

    public static void checkForUpdateAsync(Context context, boolean force, CheckCallback callback) {
        if (callback == null) return;
        final Context appCtx = appContextOf(context);
        if (!force && appCtx != null
                && (!RamblerEnhancementsSettings.readAutoCheckUpdates(appCtx)
                        || !shouldAutoCheckNow(RamblerEnhancementsSettings.readLastUpdateCheckMs(appCtx), System.currentTimeMillis()))) {
            return;
        }
        synchronized (CHECK_LOCK) {
            PENDING_CHECK_CALLBACKS.add(callback);
            if (checkInFlight) return;
            checkInFlight = true;
        }
        Handler main = new Handler(Looper.getMainLooper());
        startDaemon("rambler-update-check", () -> {
            ReleaseInfo resultInfo = null;
            boolean resultNewer = false;
            String resultError = null;
            try {
                cleanupStaleCachedApk(appCtx, null);
                ReleaseInfo info = fetchLatestReleaseInfo(appCtx, System.currentTimeMillis());
                if (info == null) {
                    resultError = "Could not parse GitHub release metadata.";
                } else {
                    if (appCtx != null) RamblerEnhancementsSettings.writeLastUpdateCheck(appCtx, System.currentTimeMillis(), info.tagName);
                    resultInfo = info;
                    resultNewer = isNewerVersion(info.tagName, CURRENT_VERSION);
                    if (!resultNewer) cleanupStaleCachedApk(appCtx, info);
                }
            } catch (Throwable err) {
                Log.w(TAG, "Update check failed", err);
                resultError = errorMessageOf(err);
            }
            final List<CheckCallback> callbacks;
            synchronized (CHECK_LOCK) {
                callbacks = new ArrayList<>(PENDING_CHECK_CALLBACKS);
                PENDING_CHECK_CALLBACKS.clear();
                checkInFlight = false;
            }
            final ReleaseInfo finalInfo = resultInfo;
            final boolean finalNewer = resultNewer;
            final String finalError = resultError;
            main.post(() -> {
                for (CheckCallback cb : callbacks) {
                    try { cb.onResult(finalInfo, finalNewer, finalError); }
                    catch (Throwable err) { Log.w(TAG, "Update check callback failed", err); }
                }
            });
        });
    }

    /** Deletes stale cached update APK if installed version is already >= cached version. */
    public static void cleanupStaleCachedApk(Context context) { cleanupStaleCachedApk(context, null); }

    private static void cleanupStaleCachedApk(Context context, ReleaseInfo latestRelease) {
        if (context == null || isDownloadInProgress() || isInstallInProgress()) return;
        try {
            File cacheDir = context.getCacheDir();
            if (cacheDir == null) return;
            synchronized (CACHE_FILE_LOCK) {
                if (isDownloadInProgress() || isInstallInProgress()) return;
                File[] entries = cacheDir.listFiles();
                if (entries != null) {
                    for (File entry : entries) {
                        if (entry != null && entry.isFile()) {
                            String name = entry.getName();
                            if ((name.startsWith("rambler-bangla-update-") && name.endsWith(".apk.part"))
                                    || name.equals(CACHED_META_NAME + ".tmp")) {
                                deleteQuietly(entry);
                            }
                        }
                    }
                }
                File cachedApk = new File(cacheDir, CACHED_APK_NAME);
                File metaFile = new File(cacheDir, CACHED_META_NAME);
                if (!cachedApk.isFile()) { deleteQuietly(metaFile); return; }
                VerifiedApkRecord meta = readCachedMeta(cachedApk, metaFile);
                boolean stale = (meta != null && !meta.version.isEmpty() && compareVersions(CURRENT_VERSION, meta.version) >= 0)
                        || (latestRelease != null && !isNewerVersion(latestRelease.tagName, CURRENT_VERSION));
                if (!stale) {
                    PackageManager pm = context.getPackageManager();
                    if (pm != null) {
                        PackageInfo archive = pm.getPackageArchiveInfo(cachedApk.getAbsolutePath(), 0);
                        PackageInfo installed = pm.getPackageInfo(context.getPackageName(), 0);
                        if (archive != null && installed != null && readVersionCode(installed) > readVersionCode(archive)) {
                            stale = true;
                        }
                    }
                }
                if (stale) {
                    deleteQuietly(cachedApk);
                    deleteQuietly(metaFile);
                    LAST_VERIFIED_APK.set(null);
                }
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("deprecation")
    private static long readVersionCode(PackageInfo info) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? info.getLongVersionCode() : info.versionCode;
    }

    private static void disconnectAsync(HttpURLConnection conn) {
        if (conn == null) return;
        startDaemon("rambler-update-cancel", () -> {
            try { conn.disconnect(); } catch (Throwable ignored) {}
        });
    }

    /** Cancels an active download and releases the single-flight slot so immediate retry works. */
    public static void cancelDownload(AtomicBoolean cancelFlag) {
        if (cancelFlag != null) cancelFlag.set(true);
        DownloadAttempt current = ACTIVE_ATTEMPT.get();
        if (current != null && (cancelFlag == null || current.cancelled == cancelFlag)) {
            ACTIVE_ATTEMPT.compareAndSet(current, null);
            current.cancel();
            return;
        }
        if (cancelFlag == null) disconnectAsync(ACTIVE_DOWNLOAD_CONN.getAndSet(null));
    }

    static boolean isDownloadInProgress() {
        DownloadAttempt current = ACTIVE_ATTEMPT.get();
        return current != null && !current.isCancelled();
    }

    static void setDownloadInProgressForTesting(boolean inProgress) {
        ACTIVE_ATTEMPT.set(inProgress ? new DownloadAttempt(null) : null);
    }

    static boolean isInstallInProgress() { return INSTALL_IN_PROGRESS.get(); }
    static void setInstallInProgressForTesting(boolean inProgress) { INSTALL_IN_PROGRESS.set(inProgress); }

    public static void downloadAndVerifyAsync(Context context, ReleaseInfo info, DownloadCallback callback) {
        downloadAndVerifyAsync(context, info, null, callback);
    }

    public static void downloadAndVerifyAsync(
            Context context, ReleaseInfo info, AtomicBoolean cancelFlag, DownloadCallback callback) {
        if (context == null || info == null || callback == null || (cancelFlag != null && cancelFlag.get())) return;
        if (!info.hasDirectApk()) {
            callback.onError("No verified direct APK found on release " + info.tagName + ".");
            return;
        }
        final DownloadAttempt attempt = new DownloadAttempt(cancelFlag);
        while (true) {
            DownloadAttempt existing = ACTIVE_ATTEMPT.get();
            if (existing == null || existing.isCancelled()) {
                if (ACTIVE_ATTEMPT.compareAndSet(existing, attempt)) break;
                continue;
            }
            callback.onError("An update download is already in progress.");
            return;
        }
        final Context appCtx = appContextOf(context);
        final Handler main = new Handler(Looper.getMainLooper());
        startDaemon("rambler-update-download", () -> {
            File temp = null;
            try {
                if (attempt.isCancelled()) return;
                File cacheDir = appCtx.getCacheDir();
                if (cacheDir == null) throw new IOException("Cache storage unavailable; cannot download update.");
                File target = new File(cacheDir, CACHED_APK_NAME);
                File metaFile = new File(cacheDir, CACHED_META_NAME);
                String expectedSha = isAllowedDownloadUrl(info.sha256SumsUrl)
                        ? parseExpectedSha256(httpGetTextCancellable(info.sha256SumsUrl, "text/plain", attempt), info.apkName)
                        : null;
                if (attempt.isCancelled()) return;
                if (expectedSha == null) {
                    throw new IOException("Release SHA256SUMS.txt missing or invalid; aborting for safety.");
                }

                temp = File.createTempFile("rambler-bangla-update-", ".apk.part", cacheDir);
                HttpURLConnection conn = openSafeConnectionFollowingRedirects(
                        info.apkDownloadUrl, null, "application/octet-stream", attempt, null, false);
                try {
                    if (attempt.isCancelled()) return;
                    int code = conn.getResponseCode();
                    if (code != HttpURLConnection.HTTP_OK) throw new IOException("Download failed (HTTP " + code + ").");
                    if (!isAllowedRedirectUrl(conn.getURL())) {
                        throw new IOException("Blocked redirect to untrusted host; aborting for safety.");
                    }
                    long contentLength = conn.getContentLengthLong();
                    long total = contentLength > 0L ? contentLength : info.apkSizeBytes;
                    if (contentLength > MAX_APK_BYTES || total > MAX_APK_BYTES) {
                        throw new IOException("Update APK exceeds maximum allowed size (250 MB).");
                    }
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    long downloaded = 0L, lastUnknownBytes = 0L;
                    int lastPct = -1;
                    try (InputStream in = new BufferedInputStream(conn.getInputStream());
                         FileOutputStream out = new FileOutputStream(temp)) {
                        byte[] buf = new byte[32 * 1024];
                        int n;
                        while ((n = in.read(buf)) != -1) {
                            if (attempt.isCancelled()) return;
                            downloaded += n;
                            if (downloaded > MAX_APK_BYTES) {
                                throw new IOException("Update APK exceeds maximum allowed size (250 MB).");
                            }
                            out.write(buf, 0, n);
                            md.update(buf, 0, n);
                            if (total > 0L) {
                                int pct = (int) Math.min(100L, (downloaded * 100L) / total);
                                if (pct != lastPct) {
                                    lastPct = pct;
                                    final int fPct = pct;
                                    final long fDl = downloaded, fTot = total;
                                    main.post(() -> callback.onProgress(fPct, fDl, fTot));
                                }
                            } else if (lastUnknownBytes == 0L || downloaded - lastUnknownBytes >= 256L * 1024L) {
                                lastUnknownBytes = downloaded;
                                final long fDl = downloaded;
                                main.post(() -> callback.onProgress(-1, fDl, 0L));
                            }
                        }
                    }
                    if (attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt) return;
                    String actualSha = toHex(md.digest());
                    if (!expectedSha.equalsIgnoreCase(actualSha)) {
                        throw new IOException("SHA-256 mismatch! Download aborted for safety.");
                    }
                    synchronized (CACHE_FILE_LOCK) {
                        if (attempt.isCancelled() || ACTIVE_ATTEMPT.get() != attempt) return;
                        if (!renameReplace(temp, target)) {
                            throw new IOException("Could not stage verified APK in cache.");
                        }
                        VerifiedApkRecord record = new VerifiedApkRecord(
                                canonicalPathSafely(target), normalizeVersion(info.tagName), actualSha);
                        LAST_VERIFIED_APK.set(record);
                        writeCachedMeta(metaFile, record);
                        main.post(() -> callback.onReadyToInstall(target, actualSha));
                    }
                } finally {
                    attempt.clearConnection(conn);
                    conn.disconnect();
                }
            } catch (Throwable err) {
                if (attempt.isCancelled()) return;
                Log.w(TAG, "Update download failed", err);
                String msg = errorMessageOf(err);
                main.post(() -> callback.onError(msg));
            } finally {
                deleteQuietly(temp);
                ACTIVE_ATTEMPT.compareAndSet(attempt, null);
            }
        });
    }

    public static boolean canRequestPackageInstalls(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true;
        try { return context.getPackageManager().canRequestPackageInstalls(); }
        catch (Throwable ignored) { return false; }
    }

    public static void openUnknownAppSourcesSettings(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        activity.startActivity(new Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + activity.getPackageName())));
    }

    /**
     * Streams a SHA-256-verified APK into Android's {@link PackageInstaller} on a background thread,
     * re-verifying SHA-256 during staging before committing to a package-scoped broadcast receiver.
     */
    public static void launchPackageInstallerAsync(
            Context context, File verifiedApk, InstallStageCallback callback) {
        launchPackageInstallerAsync(context, verifiedApk, null, callback);
    }

    public static void launchPackageInstallerAsync(
            Context context, File verifiedApk, String expectedSha256, InstallStageCallback callback) {
        if (context == null || verifiedApk == null || !verifiedApk.isFile()) {
            if (callback != null) callback.onStageError("Verified APK file missing.");
            return;
        }
        final String preValidatedSha;
        if (expectedSha256 != null) {
            String normalized = expectedSha256.trim().toLowerCase(Locale.US);
            if (!isValidSha256Hex(normalized)) {
                if (callback != null) {
                    callback.onStageError("Missing expected SHA-256 digest; refusing to install unverified APK.");
                }
                return;
            }
            preValidatedSha = normalized;
        } else {
            preValidatedSha = null;
        }
        if (!INSTALL_IN_PROGRESS.compareAndSet(false, true)) {
            if (callback != null) callback.onStageError("An update installation is already in progress.");
            return;
        }
        final Context appCtx = appContextOf(context);
        final Handler main = new Handler(Looper.getMainLooper());
        startDaemon("rambler-update-install", () -> {
            PackageInstaller.Session session = null;
            try {
                PackageInstaller installer = appCtx.getPackageManager().getPackageInstaller();
                try {
                    for (PackageInstaller.SessionInfo si : installer.getMySessions()) {
                        if (si != null && !si.isActive()) installer.abandonSession(si.getSessionId());
                    }
                } catch (Throwable ignored) {}

                int sessionId;
                synchronized (CACHE_FILE_LOCK) {
                    if (!verifiedApk.isFile()) throw new IOException("Verified APK file missing.");
                    String expectedSha = preValidatedSha;
                    if (expectedSha == null) {
                        String resolved = resolveExpectedShaForApk(appCtx, verifiedApk);
                        expectedSha = resolved == null ? null : resolved.trim().toLowerCase(Locale.US);
                        if (!isValidSha256Hex(expectedSha)) {
                            throw new IOException("Missing expected SHA-256 digest; refusing to install unverified APK.");
                        }
                    }
                    long totalBytes = verifiedApk.length();
                    if (totalBytes <= 0L || totalBytes > MAX_APK_BYTES) {
                        throw new IOException("Verified APK size is invalid or exceeds 250 MB limit.");
                    }
                    PackageInstaller.SessionParams params =
                            new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
                    params.setAppPackageName(appCtx.getPackageName());
                    params.setSize(totalBytes);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED);
                        params.setInstallScenario(PackageManager.INSTALL_SCENARIO_FAST);
                    }
                    sessionId = installer.createSession(params);
                    session = installer.openSession(sessionId);
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    long written = 0L;
                    try (InputStream in = new BufferedInputStream(new FileInputStream(verifiedApk), 256 * 1024);
                         OutputStream out = session.openWrite("base.apk", 0L, totalBytes)) {
                        byte[] buf = new byte[256 * 1024];
                        int lastPct = -1, n;
                        while ((n = in.read(buf)) != -1) {
                            written += n;
                            if (written > MAX_APK_BYTES) throw new IOException("APK exceeds maximum allowed size (250 MB).");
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
                    if (written != totalBytes || !expectedSha.equalsIgnoreCase(toHex(md.digest()))) {
                        deleteQuietly(verifiedApk);
                        File cacheDir = appCtx.getCacheDir();
                        if (cacheDir != null) deleteQuietly(new File(cacheDir, CACHED_META_NAME));
                        LAST_VERIFIED_APK.set(null);
                        throw new IOException("SHA-256 re-verification failed before install; aborted for safety.");
                    }
                }

                Intent callbackIntent = new Intent(ACTION_INSTALL_RESULT).setPackage(appCtx.getPackageName());
                int flags = PendingIntent.FLAG_UPDATE_CURRENT
                        | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_MUTABLE : 0);
                session.commit(PendingIntent.getBroadcast(appCtx, sessionId, callbackIntent, flags).getIntentSender());
                final int committedId = sessionId;
                if (callback != null) main.post(() -> callback.onCommitted(committedId));
            } catch (Throwable err) {
                if (session != null) { try { session.abandon(); } catch (Throwable ignored) {} }
                Log.w(TAG, "PackageInstaller commit failed", err);
                if (callback != null) {
                    String msg = errorMessageOf(err);
                    main.post(() -> callback.onStageError(msg));
                }
            } finally {
                if (session != null) { try { session.close(); } catch (Throwable ignored) {} }
                INSTALL_IN_PROGRESS.set(false);
            }
        });
    }

    static String sanitizeDownloadFileName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) return "RamblerBangla-update.apk";
        String raw = displayName.trim();
        int lastSlash = Math.max(raw.lastIndexOf('/'), raw.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            if (lastSlash + 1 >= raw.length()) return "RamblerBangla-update.apk";
            raw = raw.substring(lastSlash + 1);
        }
        StringBuilder cleaned = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (isSafeFilenameChar(c)) cleaned.append(c);
            else if (c == ' ') cleaned.append('_');
        }
        String sanitized = cleaned.toString();
        while (sanitized.contains("..")) sanitized = sanitized.replace("..", "_");
        while (sanitized.startsWith(".") || sanitized.startsWith("_")) sanitized = sanitized.substring(1);
        if (sanitized.isEmpty() || ".apk".equalsIgnoreCase(sanitized) || "apk".equalsIgnoreCase(sanitized)) {
            return "RamblerBangla-update.apk";
        }
        return sanitized.toLowerCase(Locale.US).endsWith(".apk") ? sanitized : sanitized + ".apk";
    }

    /** Copies the SHA-256-verified APK into the device Downloads folder as a manual fallback. */
    public static String saveApkToDownloads(Context context, File verifiedApk, String displayName)
            throws IOException {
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
            if (uri == null) throw new IOException("Could not create file in Downloads.");
            boolean completed = false;
            try {
                try (OutputStream out = cr.openOutputStream(uri)) {
                    if (out == null) throw new IOException("Could not open Downloads output stream.");
                    copyFileToStream(verifiedApk, out);
                    out.flush();
                }
                ContentValues publish = new ContentValues();
                publish.put(MediaStore.Downloads.IS_PENDING, 0);
                cr.update(uri, publish, null, null);
                completed = true;
                return "Download/" + fileName;
            } finally {
                if (!completed) { try { cr.delete(uri, null, null); } catch (Throwable ignored) {} }
            }
        }
        File ext = context.getExternalFilesDir(null);
        if (ext == null) throw new IOException("Storage unavailable.");
        File dst = new File(ext, fileName);
        if (!dst.getCanonicalPath().startsWith(ext.getCanonicalPath() + File.separator)) {
            throw new IOException("Invalid destination filename.");
        }
        try (OutputStream out = new FileOutputStream(dst)) { copyFileToStream(verifiedApk, out); }
        return dst.getAbsolutePath();
    }

    private static void copyFileToStream(File src, OutputStream out) throws IOException {
        try (InputStream in = new BufferedInputStream(new FileInputStream(src))) {
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        }
    }

    private static String resolveExpectedShaForApk(Context context, File apk) {
        if (apk == null) return null;
        String canonical = canonicalPathSafely(apk);
        synchronized (CACHE_FILE_LOCK) {
            VerifiedApkRecord mem = LAST_VERIFIED_APK.get();
            if (mem != null && canonical.equals(mem.canonicalPath)) return mem.sha256Hex;
            if (context != null && context.getCacheDir() != null) {
                VerifiedApkRecord disk = readCachedMeta(apk, new File(context.getCacheDir(), CACHED_META_NAME));
                if (disk != null && canonical.equals(disk.canonicalPath)) return disk.sha256Hex;
            }
        }
        return null;
    }

    private static String canonicalPathSafely(File file) {
        try { return file.getCanonicalPath(); } catch (IOException ignored) { return file.getAbsolutePath(); }
    }

    private static void writeCachedMeta(File metaFile, VerifiedApkRecord record) {
        if (metaFile == null || record == null) return;
        File parent = metaFile.getParentFile();
        File tmpMeta = parent != null ? new File(parent, metaFile.getName() + ".tmp")
                : new File(metaFile.getPath() + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(tmpMeta)) {
                out.write((record.version + "\n" + record.sha256Hex + "\n").getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            }
            if (!renameReplace(tmpMeta, metaFile)) deleteQuietly(tmpMeta);
        } catch (Throwable ignored) {
            deleteQuietly(tmpMeta);
        }
    }

    private static VerifiedApkRecord readCachedMeta(File cachedApk, File metaFile) {
        if (cachedApk == null || metaFile == null || !metaFile.isFile()) return null;
        try (InputStream in = new FileInputStream(metaFile)) {
            String[] lines = new String(readBoundedBytes(in, 2048, null), StandardCharsets.UTF_8).split("\\r?\\n");
            if (lines.length < 2) return null;
            String sha = lines[1].trim().toLowerCase(Locale.US);
            return isValidSha256Hex(sha)
                    ? new VerifiedApkRecord(canonicalPathSafely(cachedApk), lines[0].trim(), sha) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static HttpURLConnection openSingleHopConnection(
            URL url, String accept, String ifNoneMatch, boolean includeApiVersion) throws IOException {
        if (!isAllowedRedirectUrl(url)) throw new IOException("Blocked request to untrusted host.");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setRequestProperty("User-Agent", "Rambler-Bangla/" + CURRENT_VERSION);
        if (accept != null) conn.setRequestProperty("Accept", accept);
        if (includeApiVersion && "api.github.com".equalsIgnoreCase(url.getHost())) {
            conn.setRequestProperty("X-GitHub-Api-Version", GITHUB_API_VERSION);
        }
        if (ifNoneMatch != null) {
            String etag = ifNoneMatch.trim();
            if (!etag.isEmpty() && etag.length() <= 256 && etag.indexOf('\r') < 0 && etag.indexOf('\n') < 0) {
                conn.setRequestProperty("If-None-Match", etag);
            }
        }
        return conn;
    }

    private static HttpURLConnection openSafeConnectionFollowingRedirects(
            String rawUrl, String method, String accept, DownloadAttempt attempt,
            String ifNoneMatch, boolean includeApiVersion) throws IOException {
        URL currentUrl = new URL(rawUrl);
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (attempt != null && attempt.isCancelled()) throw new IOException("Cancelled");
            HttpURLConnection conn = openSingleHopConnection(
                    currentUrl, accept, hops == 0 ? ifNoneMatch : null, includeApiVersion);
            if (method != null) conn.setRequestMethod(method);
            boolean keepOpen = false;
            try {
                if (attempt != null) {
                    attempt.setConnection(conn);
                    if (attempt.isCancelled()) throw new IOException("Cancelled");
                }
                if (isRedirectStatus(conn.getResponseCode())) {
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.trim().isEmpty()) {
                        throw new IOException("Redirect missing Location header.");
                    }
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

    private static String httpGetTextCancellable(String rawUrl, String accept, DownloadAttempt attempt)
            throws IOException {
        HttpURLConnection conn = openSafeConnectionFollowingRedirects(rawUrl, null, accept, attempt, null, false);
        try {
            if (attempt != null && attempt.isCancelled()) throw new IOException("Cancelled");
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + code);
            return readBoundedResponseText(conn.getInputStream(), attempt);
        } finally {
            if (attempt != null) attempt.clearConnection(conn);
            conn.disconnect();
        }
    }

    private static String readBoundedResponseText(InputStream stream, DownloadAttempt attempt) throws IOException {
        return new String(readBoundedBytes(stream, 512 * 1024, attempt), StandardCharsets.UTF_8);
    }

    private static byte[] readBoundedBytes(InputStream stream, int maxBytes, DownloadAttempt attempt) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = new BufferedInputStream(stream)) {
            byte[] buf = new byte[Math.min(8192, maxBytes)];
            int n;
            while ((n = in.read(buf)) != -1) {
                if (attempt != null && attempt.isCancelled()) throw new IOException("Cancelled");
                out.write(buf, 0, n);
                if (out.size() > maxBytes) throw new IOException("Response too large");
            }
        }
        return out.toByteArray();
    }

    private static boolean renameReplace(File src, File dst) {
        if (src.renameTo(dst)) return true;
        if (dst.exists()) { deleteQuietly(dst); return src.renameTo(dst); }
        return false;
    }

    private static void deleteQuietly(File f) {
        if (f != null && f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    private static Context appContextOf(Context ctx) {
        if (ctx == null) return null;
        Context app = ctx.getApplicationContext();
        return app != null ? app : ctx;
    }

    private static String errorMessageOf(Throwable err) {
        return err.getMessage() == null ? err.getClass().getSimpleName() : err.getMessage();
    }

    private static void startDaemon(String name, Runnable task) {
        Thread t = new Thread(task, name);
        t.setDaemon(true);
        t.start();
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
        for (int i = openIdx; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') i = skipJsonStringEnd(s, i);
            else if (c == '{') depth++;
            else if (c == '}' && --depth == 0) return i;
        }
        return -1;
    }

    private static String extractTopLevelJsonString(String json, String key) {
        int v = findTopLevelValueStart(json, key);
        return (v >= 0 && v < json.length() && json.charAt(v) == '"') ? readJsonString(json, v) : null;
    }

    private static long extractTopLevelJsonLong(String json, String key) {
        int v = findTopLevelValueStart(json, key);
        if (v < 0 || v >= json.length()) return 0L;
        int end = v;
        while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
        if (end == v) return 0L;
        try { return Long.parseLong(json.substring(v, end)); } catch (NumberFormatException ignored) { return 0L; }
    }

    /** Depth-aware JSON scanner locating {@code key} strictly at top object depth. */
    private static int findTopLevelValueStart(String json, String key) {
        if (json == null || key == null) return -1;
        int len = json.length(), braceDepth = 0, bracketDepth = 0;
        for (int i = 0; i < len; i++) {
            char c = json.charAt(i);
            if (c == '"') {
                int endQuote = skipJsonStringEnd(json, i);
                if (braceDepth == 1 && bracketDepth == 0) {
                    int after = skipWs(json, endQuote + 1);
                    if (after < len && json.charAt(after) == ':' && key.equals(readJsonString(json, i))) {
                        return skipWs(json, after + 1);
                    }
                }
                i = endQuote;
            } else if (c == '{') {
                braceDepth++;
            } else if (c == '}' && braceDepth > 0) {
                braceDepth--;
            } else if (c == '[') {
                bracketDepth++;
            } else if (c == ']' && bracketDepth > 0) {
                bracketDepth--;
            }
        }
        return -1;
    }

    private static int skipJsonStringEnd(String s, int openQuote) {
        boolean esc = false;
        for (int i = openQuote + 1; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) esc = false;
            else if (c == '\\') esc = true;
            else if (c == '"') return i;
        }
        return s.length() - 1;
    }

    private static int skipWs(String s, int i) {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        return i;
    }

    private static String readJsonString(String s, int openQuote) {
        StringBuilder sb = new StringBuilder();
        int i = openQuote + 1;
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') return sb.toString();
            if (c == '\\' && i < s.length()) {
                char e = s.charAt(i++);
                switch (e) {
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case '"', '\\', '/' -> sb.append(e);
                    case 'u' -> {
                        if (i + 4 <= s.length()) {
                            try { sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                            catch (NumberFormatException ignored) {}
                        }
                    }
                    default -> sb.append(e);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String summarizeNotes(String body) {
        if (body == null || body.trim().isEmpty()) return "New Rambler Bangla release is available on GitHub.";
        StringBuilder out = new StringBuilder();
        int lines = 0;
        for (String raw : body.split("\\r?\\n")) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("```") || line.startsWith("|")) continue;
            line = line.replaceAll("^#{1,4}\\s*", "").replace("**", "");
            if (out.length() > 0) out.append('\n');
            out.append(line);
            if (++lines >= 6 || out.length() >= 360) break;
        }
        return out.length() == 0 ? "New Rambler Bangla release is available on GitHub." : out.toString();
    }
}
