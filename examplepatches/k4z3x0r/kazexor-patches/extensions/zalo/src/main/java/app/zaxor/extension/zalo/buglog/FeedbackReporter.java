/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.buglog;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

import app.zaxor.extension.zalo.settings.ZaxorBuildInfo;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Explicit opt-in 1-tap feedback & bug report sender.
 *
 * <p>Never uploads anything in the background. When the user taps "Send", this class enforces a
 * local anti-spam cooldown, solves a lightweight 14-bit SHA-256 Proof-of-Work (~0.1s), and POSTs
 * the report (plus optional redacted bug log) to the Zaxor Cloudflare Worker gateway, which holds
 * all GitHub & Telegram secrets server-side.
 */
public final class FeedbackReporter {
    private FeedbackReporter() { }

    private static final String TAG = "FeedbackReporter";
    static final String DEFAULT_ENDPOINT = "https://zaxor-feedback.k4z3x0r.workers.dev/v1/report";
    static final String FALLBACK_ISSUES_URL = "https://github.com/k4z3x0r/kazexor-patches/issues/new";
    static final int MAX_FALLBACK_URL_CHARS = 1800;
    static final int POW_BITS = 14;
    static final int MIN_MESSAGE_LEN = 10;
    static final int MAX_MESSAGE_LEN = 1000;
    static final int MAX_CONTACT_LEN = 80;
    static final int MAX_UPLOAD_LOG_CHARS = 110_000;
    static final long COOLDOWN_MS = 10L * 60 * 1000L; // 10 minutes between reports
    static final int MAX_DAILY_REPORTS = 3;
    private static final int MAX_RESPONSE_BYTES = 32 * 1024;

    public interface Callback {
        void onDone(Outcome outcome);
    }

    public static final class Outcome {
        public final boolean ok;
        public final String reportId;
        public final boolean duplicate;
        public final String issueUrl;
        public final String errorCode;

        Outcome(boolean ok, String reportId, boolean duplicate, String issueUrl, String errorCode) {
            this.ok = ok;
            this.reportId = reportId;
            this.duplicate = duplicate;
            this.issueUrl = issueUrl;
            this.errorCode = errorCode;
        }
    }

    /** Gateway endpoint URL; BugLogPatch can bake a custom endpoint at patch time. */
    public static String endpoint() {
        return DEFAULT_ENDPOINT;
    }

    /** Returns remaining client-side cooldown in whole minutes (0 when allowed to send). */
    public static int cooldownRemainingMinutes(Context context) {
        if (context == null) return 0;
        long last = readLong(context, ZaxorPrefs.FEEDBACK_LAST_SENT, 0L);
        long elapsed = System.currentTimeMillis() - last;
        if (last <= 0 || elapsed < 0 || elapsed >= COOLDOWN_MS) return 0;
        return (int) Math.max(1L, (COOLDOWN_MS - elapsed + 59_999L) / 60_000L);
    }

    /** Returns true when this device already reached the local 3 reports / day cap. */
    public static boolean dailyLimitReached(Context context) {
        if (context == null) return false;
        long today = System.currentTimeMillis() / 86_400_000L;
        long storedDay = readLong(context, ZaxorPrefs.FEEDBACK_DAILY_DAY, -1L);
        int count = ZaxorPrefs.integer(context, ZaxorPrefs.FEEDBACK_DAILY_COUNT, 0);
        return storedDay == today && count >= MAX_DAILY_REPORTS;
    }

    private static void recordSent(Context context) {
        if (context == null) return;
        long now = System.currentTimeMillis();
        long today = now / 86_400_000L;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        long storedDay = readLong(context, ZaxorPrefs.FEEDBACK_DAILY_DAY, -1L);
        int count = storedDay == today ? ZaxorPrefs.integer(context, ZaxorPrefs.FEEDBACK_DAILY_COUNT, 0) : 0;
        prefs.edit()
            .putLong(ZaxorPrefs.FEEDBACK_LAST_SENT, now)
            .putLong(ZaxorPrefs.FEEDBACK_DAILY_DAY, today)
            .putInt(ZaxorPrefs.FEEDBACK_DAILY_COUNT, count + 1)
            .apply();
    }

    /** Submits a user-initiated report asynchronously and invokes {@code callback} on the main thread. */
    public static void submit(Context context, String type, String message, String contact,
            boolean includeLog, Callback callback) {
        Handler main = new Handler(Looper.getMainLooper());
        String trimmed = message == null ? "" : message.trim();
        if (trimmed.length() < MIN_MESSAGE_LEN) {
            main.post(() -> callback.onDone(new Outcome(false, "", false, "", "too_short")));
            return;
        }
        if (trimmed.length() > MAX_MESSAGE_LEN) {
            trimmed = trimmed.substring(0, MAX_MESSAGE_LEN);
        }
        if (cooldownRemainingMinutes(context) > 0) {
            main.post(() -> callback.onDone(new Outcome(false, "", false, "", "cooldown")));
            return;
        }
        if (dailyLimitReached(context)) {
            main.post(() -> callback.onDone(new Outcome(false, "", false, "", "daily_limit")));
            return;
        }

        final String finalType = "feedback".equals(type) ? "feedback" : "bug";
        final String finalMsg = trimmed;
        final String finalContact = contact == null ? "" : contact.trim().substring(0, Math.min(contact.trim().length(), MAX_CONTACT_LEN));
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;

        Thread worker = new Thread(() -> {
            Outcome outcome;
            try {
                outcome = sendSync(app, finalType, finalMsg, finalContact, includeLog);
                if (outcome.ok) recordSent(app);
            } catch (Throwable failure) {
                String code = classifyTransportFailure(failure);
                ZaxorLog.w(Patch.BUG_LOG, TAG, "feedback upload failed (" + code + "): " + failure.getMessage());
                outcome = new Outcome(false, "", false, "", code);
            }
            Outcome delivered = outcome;
            main.post(() -> callback.onDone(delivered));
        }, "ZaxorFeedbackSubmit");
        worker.setDaemon(true);
        worker.start();
    }

    private static Outcome sendSync(Context context, String type, String message, String contact,
            boolean includeLog) throws Exception {
        String deviceHash = anonymousDeviceHash(context);
        long ts = System.currentTimeMillis() / 1000L;
        String nonce = solvePow(ts, deviceHash, type, message, POW_BITS);

        String summary = "";
        String logText = "";
        if (includeLog) {
            BugLogExport.Snapshot snapshot = BugLogExport.captureForUpload(context, MAX_UPLOAD_LOG_CHARS);
            summary = snapshot.summary;
            logText = snapshot.logText;
        }

        JSONObject body = new JSONObject();
        body.put("type", type);
        body.put("message", message);
        body.put("contact", contact);
        body.put("appVersion", appVersion(context));
        body.put("patchVersion", ZaxorBuildInfo.version());
        body.put("device", Build.MANUFACTURER + " " + Build.MODEL + " (" + Build.DEVICE + ")");
        body.put("androidVersion", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        body.put("summary", summary);
        body.put("log", logText);
        body.put("deviceHash", deviceHash);
        body.put("ts", ts);
        body.put("nonce", nonce);

        byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint()).openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15_000);
            conn.setReadTimeout(20_000);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setFixedLengthStreamingMode(payload.length);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(payload);
            }

            int code = conn.getResponseCode();
            InputStream stream = code >= 200 && code < 400 ? conn.getInputStream() : conn.getErrorStream();
            String respText = stream == null ? "" : readLimited(stream);
            JSONObject resp = respText.startsWith("{") ? new JSONObject(respText) : new JSONObject();
            if (code >= 200 && code < 300 && resp.optBoolean("ok", false)) {
                return new Outcome(
                    true,
                    resp.optString("id", ""),
                    resp.optBoolean("duplicate", false),
                    resp.optString("issueUrl", ""),
                    ""
                );
            }
            String err = resp.optString("error", "");
            if (err.isEmpty()) {
                if (code == 429) err = "rate_limited";
                else if (code == 503) err = "paused";
                else if (code == 404) err = "gateway_not_deployed";
                else err = "http_" + code;
            }
            return new Outcome(false, "", false, "", err);
        } finally {
            conn.disconnect();
        }
    }

    /** Classifies transport failures so DNS/unreachable Worker outages trigger the GitHub fallback cleanly. */
    static String classifyTransportFailure(Throwable failure) {
        Throwable cur = failure;
        for (int depth = 0; cur != null && depth < 8; depth++) {
            if (cur instanceof UnknownHostException || cur instanceof ConnectException) {
                return "gateway_unavailable";
            }
            if (cur instanceof SocketTimeoutException) {
                return "network_timeout";
            }
            cur = cur.getCause();
        }
        return "network_error";
    }

    /** Returns true when the failure indicates the remote 1-tap feedback gateway is unreachable or offline. */
    static boolean shouldOfferManualFallback(String errorCode) {
        return "gateway_unavailable".equals(errorCode)
            || "gateway_not_deployed".equals(errorCode)
            || "paused".equals(errorCode)
            || "service_busy".equals(errorCode)
            || "network_timeout".equals(errorCode)
            || "network_error".equals(errorCode);
    }

    /** Builds a pre-filled, redacted GitHub Issues URL so users can submit reports even if the Worker is offline. */
    public static String buildFallbackIssueUrl(Context context, String type, String message, String contact) {
        return buildFallbackIssueUrl(context, type, message, contact, "");
    }

    /** Builds a pre-filled GitHub Issues URL with an optional short redacted log excerpt & bilingual attach guide. */
    public static String buildFallbackIssueUrl(Context context, String type, String message, String contact,
            String redactedExcerpt) {
        return buildFallbackIssueUrl(
            type,
            message,
            contact,
            context != null ? appVersion(context) : "unknown",
            ZaxorBuildInfo.version(),
            Build.MANUFACTURER + " " + Build.MODEL,
            Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
            redactedExcerpt
        );
    }

    static String buildFallbackIssueUrl(
            String type,
            String message,
            String contact,
            String appVersion,
            String patchVersion,
            String device,
            String androidVersion
    ) {
        return buildFallbackIssueUrl(type, message, contact, appVersion, patchVersion, device, androidVersion, "");
    }

    static String buildFallbackIssueUrl(
            String type,
            String message,
            String contact,
            String appVersion,
            String patchVersion,
            String device,
            String androidVersion,
            String redactedExcerpt
    ) {
        String safeType = "feedback".equals(type) ? "Feedback" : "Bug";
        String cleanMsg = message == null ? "" : message.trim();
        if (cleanMsg.length() > 600) {
            cleanMsg = cleanMsg.substring(0, 600) + "...";
        }
        String firstLine = cleanMsg.replace('\r', ' ').replace('\n', ' ').trim();
        if (firstLine.length() > 64) {
            firstLine = firstLine.substring(0, 64) + "...";
        }
        String title = "[" + safeType + "][Zalo Aurora] " + (firstLine.isEmpty() ? "Report" : firstLine);
        StringBuilder body = new StringBuilder();
        body.append("### Summary\n").append(cleanMsg).append("\n\n");
        body.append("### Environment (Non-Sensitive)\n");
        body.append("- **App:** Zalo (`com.zing.zalo`) ").append(appVersion != null ? appVersion : "unknown").append('\n');
        body.append("- **Bundle:** KazeXor Patches ").append(patchVersion != null ? patchVersion : "unknown").append('\n');
        body.append("- **Device:** ").append(device != null ? device : "unknown").append('\n');
        body.append("- **Android:** ").append(androidVersion != null ? androidVersion : "unknown").append('\n');
        if (contact != null && !contact.trim().isEmpty()) {
            String c = contact.trim();
            if (c.length() > MAX_CONTACT_LEN) c = c.substring(0, MAX_CONTACT_LEN);
            body.append("- **Contact handle:** ").append(c).append('\n');
        }
        String snippet = redactedExcerpt == null ? "" : redactedExcerpt.trim();
        if (!snippet.isEmpty()) {
            if (snippet.length() > 360) {
                snippet = snippet.substring(0, 360) + "\n...";
            }
            body.append("\n### Redacted Log Snippet\n```text\n").append(snippet).append("\n```\n");
        }
        body.append("\n### Attach Full Log / \u0110\u00ednh k\u00e8m t\u1ec7p Log\n");
        body.append("_(H\u00e3y D\u00e1n / Paste log \u0111\u00e3 ch\u00e9p v\u00e0o \u0111\u00e2y ho\u1eb7c \u0111\u00ednh k\u00e8m t\u1ec7p `Download/Zaxor/zaxor-log-*.txt` \u0111\u1ec3 Dev s\u1eeda nhanh nh\u1ea5t \u2022 Paste copied log or attach redacted `zaxor-log-*.txt` here.)_\n");
        String url = FALLBACK_ISSUES_URL + "?title=" + urlEncode(title) + "&body=" + urlEncode(body.toString());
        if (url.length() > MAX_FALLBACK_URL_CHARS) {
            int cut = MAX_FALLBACK_URL_CHARS;
            while (cut > 0 && cut < url.length() && (url.charAt(cut - 1) == '%' || (cut >= 2 && url.charAt(cut - 2) == '%'))) {
                cut--;
            }
            url = url.substring(0, cut);
        }
        return url;
    }

    private static String urlEncode(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, "UTF-8");
        } catch (UnsupportedEncodingException impossible) {
            return "";
        }
    }

    /** Formats the exact SHA-256 input expected by {@code feedback-worker/worker.js}. */
    static String powInput(long ts, String deviceHash, String type, String message, String nonce) {
        String trimmed = message == null ? "" : message.trim();
        String prefix = trimmed.length() > 64 ? trimmed.substring(0, 64) : trimmed;
        return "zaxor-v1|" + ts + "|" + deviceHash + "|" + type + "|" + prefix + "|" + nonce;
    }

    /** Solves the lightweight Hashcash PoW on a background thread (~40-150ms for 14 bits). */
    static String solvePow(long ts, String deviceHash, String type, String message, int bits) {
        String trimmed = message == null ? "" : message.trim();
        String prefix = trimmed.length() > 64 ? trimmed.substring(0, 64) : trimmed;
        String base = "zaxor-v1|" + ts + "|" + deviceHash + "|" + type + "|" + prefix + "|";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (int nonce = 0; nonce < 4_000_000; nonce++) {
                String candidate = Integer.toString(nonce);
                md.reset();
                byte[] digest = md.digest((base + candidate).getBytes(StandardCharsets.UTF_8));
                if (hasLeadingZeroBits(digest, bits)) return candidate;
            }
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
        return "0";
    }

    static boolean verifyPow(long ts, String deviceHash, String type, String message, String nonce, int bits) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(powInput(ts, deviceHash, type, message, nonce).getBytes(StandardCharsets.UTF_8));
            return hasLeadingZeroBits(digest, bits);
        } catch (NoSuchAlgorithmException impossible) {
            return false;
        }
    }

    static boolean hasLeadingZeroBits(byte[] digest, int bits) {
        int fullBytes = bits / 8;
        int remBits = bits % 8;
        for (int i = 0; i < fullBytes; i++) {
            if (digest[i] != 0) return false;
        }
        if (remBits > 0) {
            int mask = (0xFF << (8 - remBits)) & 0xFF;
            if ((digest[fullBytes] & mask) != 0) return false;
        }
        return true;
    }

    private static String anonymousDeviceHash(Context context) {
        String raw = null;
        try {
            raw = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (RuntimeException ignored) { }
        if (raw == null || raw.isEmpty()) {
            SharedPreferences prefs = ZaxorPrefs.of(context);
            raw = prefs.getString(ZaxorPrefs.FEEDBACK_ANON_ID, null);
            if (raw == null || raw.isEmpty()) {
                raw = UUID.randomUUID().toString();
                prefs.edit().putString(ZaxorPrefs.FEEDBACK_ANON_ID, raw).apply();
            }
        }
        return sha256Hex("zaxor-device-v1|" + raw);
    }

    static String sha256Hex(String input) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
            char[] hex = new char[bytes.length * 2];
            final char[] digits = "0123456789abcdef".toCharArray();
            for (int i = 0; i < bytes.length; i++) {
                int v = bytes[i] & 0xFF;
                hex[i * 2] = digits[v >>> 4];
                hex[i * 2 + 1] = digits[v & 0x0F];
            }
            return new String(hex);
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static String appVersion(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return info.versionName != null ? info.versionName : "unknown";
        } catch (Throwable ignored) {
            return "unknown";
        }
    }

    private static long readLong(Context context, String key, long fallback) {
        try {
            return ZaxorPrefs.of(context).getLong(key, fallback);
        } catch (ClassCastException wrongType) {
            return fallback;
        }
    }

    private static String readLimited(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
            if (out.size() > MAX_RESPONSE_BYTES) break;
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
}
