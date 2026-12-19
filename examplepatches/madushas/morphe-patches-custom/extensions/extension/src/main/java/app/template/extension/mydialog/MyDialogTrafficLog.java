package app.template.extension.mydialog;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * The data viewer's feed: the app's own account/service API payloads, captured
 * from the RN networking layer (patch-side hook, MyDialogTrafficCapturePatch).
 *
 * Bounded strictly: a ring of at most [MAX_ENTRIES] entries, each body capped at
 * [MAX_BODY_CHARS]. Secret-bearing JSON fields (tokens, passwords, OTPs, session
 * ids) are redacted at ingress so the buffer can never hold credentials — it is
 * still the user's own data, on their own device, and nothing is ever sent out.
 * Non-service payloads (login, config, FCM, analytics) are dropped at ingress.
 *
 * Thread-safe: capture happens on RN network threads.
 */
public final class MyDialogTrafficLog {

    public static final int MAX_ENTRIES = 20;
    public static final int MAX_BODY_CHARS = 3_072;
    public static final String REDACTED = "[redacted]";

    /** One captured payload. */
    public static final class Entry {
        public final String url;
        public final String body;
        public final long timestampMillis;

        Entry(String url, String body, long timestampMillis) {
            this.url = url;
            this.body = body;
            this.timestampMillis = timestampMillis;
        }

        /** "14:32  •  /scapp/balance" style label for the viewer list. */
        public String label() {
            String path = url;
            int q = path.indexOf('?');
            if (q >= 0) path = path.substring(0, q);
            int slash = path.lastIndexOf('/');
            path = slash >= 0 ? path.substring(slash + 1) : path;
            if (path.isEmpty()) path = url;
            return new java.text.SimpleDateFormat("HH:mm", java.util.Locale.US)
                    .format(new java.util.Date(timestampMillis)) + "  \u2022  " + path;
        }
    }

    private static final Deque<Entry> BUFFER = new ArrayDeque<>(MAX_ENTRIES);

    private MyDialogTrafficLog() {
    }

    // ── ingress filters ──────────────────────────────────────────────────────

    private static final String[] SERVICE_KEYWORDS = {
            "balance", "usage", "quota", "tariff", "plan", "tier", "device", "resource",
    };

    /** JSON keys of a body: `"key":` occurrences (values are not inspected). */
    private static final Pattern JSON_KEY = Pattern.compile("\"([A-Za-z0-9_.]{2,48})\"\\s*:");

    /**
     * JSON from an account/service endpoint — the payloads worth viewing.
     * Keywords match the URL or the JSON KEYS only: a payload like FCM's
     * `{"to":"device"}` must not qualify just because a value mentions a device.
     */
    public static boolean isServicePayload(String url, String body) {
        if (url == null || body == null) return false;
        String trimmed = body.trim();
        if (!trimmed.startsWith("{")) return false; // errors, HTML, empty — not the viewer's
        String hayUrl = url.toLowerCase(java.util.Locale.US);
        for (String keyword : SERVICE_KEYWORDS) {
            if (hayUrl.contains(keyword)) return true;
        }
        java.util.regex.Matcher keys = JSON_KEY.matcher(trimmed);
        while (keys.find()) {
            String key = keys.group(1).toLowerCase(java.util.Locale.US);
            for (String keyword : SERVICE_KEYWORDS) {
                if (key.contains(keyword)) return true;
            }
        }
        return false;
    }

    private static final Pattern SECRET_FIELD = Pattern.compile(
            "\"(access_?token|refresh_?token|password|otp|session_?id|secret|pin|authorization|"
                    + "api_?key)\"\\s*:\\s*(\"[^\"]*\"|-?\\d+)",
            Pattern.CASE_INSENSITIVE);

    /** Replaces secret-bearing values with [REDACTED], keeping the keys visible. */
    public static String redact(String body) {
        if (body == null) return "";
        return SECRET_FIELD.matcher(body).replaceAll("\"$1\":\"" + REDACTED + "\"");
    }

    // ── buffer ───────────────────────────────────────────────────────────────

    /** Capture a payload. Returns the stored entry, or null when dropped. */
    public static synchronized Entry record(String url, String body) {
        if (!isServicePayload(url, body)) return null;
        String safe = redact(body);
        if (safe.length() > MAX_BODY_CHARS) {
            safe = safe.substring(0, MAX_BODY_CHARS) + "\n… truncated";
        }
        Entry entry = new Entry(url, safe, System.currentTimeMillis());
        while (BUFFER.size() >= MAX_ENTRIES) {
            BUFFER.pollFirst();
        }
        BUFFER.addLast(entry);
        return entry;
    }

    public static synchronized List<Entry> entries() {
        return Collections.unmodifiableList(new ArrayList<>(BUFFER));
    }

    static synchronized void clearForTest() {
        BUFFER.clear();
    }

    /** Builds a redacted, capped entry without touching the buffer (tests). */
    public static Entry newEntry(String url, String body) {
        String safe = redact(body);
        if (safe.length() > MAX_BODY_CHARS) {
            safe = safe.substring(0, MAX_BODY_CHARS) + "\n… truncated";
        }
        return new Entry(url, safe, System.currentTimeMillis());
    }

    /** Minutes:seconds age used by the viewer rows. */
    public static String age(Entry entry) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(
                System.currentTimeMillis() - entry.timestampMillis);
        return minutes <= 0 ? "now" : minutes + "m ago";
    }
}