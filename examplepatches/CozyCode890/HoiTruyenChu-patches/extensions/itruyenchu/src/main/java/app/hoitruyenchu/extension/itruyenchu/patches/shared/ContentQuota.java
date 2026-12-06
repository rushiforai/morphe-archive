package app.hoitruyenchu.extension.itruyenchu.patches.shared;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Pattern;

/**
 * Daily chapter reads ("lượt đọc chương") of the account, counted on this device.
 * <p>
 * The server allows a number of {@code GET /chapters/{slug}/content/{n}} a day. Every call uses one,
 * whatever the chapter, and the answer has no counter header. When none are left it still answers
 * HTTP 200, with a sentence instead of the link ({@code {"content": "Bạn đã đọc hết lượt chương..."}}).
 * <p>
 * This class counts the calls of the app and of the patches, and remembers the server's refusal until
 * the next day (Vietnam time, like the server) or until a call gets a link again, so that the patches
 * stop calling. It is kept in its own SharedPreferences file, outside the settings, so exporting,
 * importing or resetting the settings leaves it alone.
 */
public final class ContentQuota {
    private static final String TAG = "HTC-Quota";
    private static final String PREFS = "htc_quota";
    private static final String KEY_DAY = "day";
    private static final String KEY_COUNT = "count";
    private static final String KEY_REFUSAL = "refusal";
    private static final Pattern CONTENT_PATH = Pattern.compile("^/chapters/[^/]+/content/[^/]+$");
    private static final String SESSION_EXPIRED = "Phiên đăng nhập hết hạn";
    private static final int MAX_MESSAGE = 200;
    /** Most of an answer read to look for the refusal (the answer is a small JSON). */
    public static final long PEEK_BYTES = 64 * 1024;

    private static final Object lock = new Object();
    private static final SimpleDateFormat DAY_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    static {
        DAY_FORMAT.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
    }

    private static boolean loaded;
    private static SharedPreferences prefs;
    private static String day;
    private static int count;
    private static String refusal;
    private static volatile long testNow;

    private ContentQuota() {
    }

    /** True for {@code /chapters/{slug}/content/{n}}, the call that uses a chapter read. */
    public static boolean isContentPath(String encodedPath) {
        return encodedPath != null && CONTENT_PATH.matcher(encodedPath).matches();
    }

    /**
     * An answer to {@code GET /chapters/{slug}/content/{n}} came back (any status; not for network errors).
     *
     * @param body the answer's text when the status is 2xx, else null.
     */
    public static void onResponse(int httpCode, String body) {
        boolean ok = httpCode >= 200 && httpCode < 300;
        String message = ok ? refusalText(body) : null;
        boolean gotLink = ok && message == null && isHttpUrl(text(parse(body), "content"));
        synchronized (lock) {
            rollLocked();
            count++;
            if (message != null) {
                if (refusal == null) Log.w(TAG, "the server refuses chapter reads: " + message);
                refusal = message;
            } else if (gotLink && refusal != null) {
                Log.i(TAG, "the server gives chapters again");
                refusal = null;
            }
            saveLocked();
        }
    }

    /** True when a 2xx answer has the server's sentence instead of a link. */
    public static boolean isRefusal(int httpCode, String body) {
        return httpCode >= 200 && httpCode < 300 && refusalText(body) != null;
    }

    /** Calls to /content counted today on this device. */
    public static int countToday() {
        synchronized (lock) {
            rollLocked();
            return count;
        }
    }

    /** True when the server refused chapter reads today and gave no link since. */
    public static boolean isRefused() {
        return refusalMessage() != null;
    }

    /** The server's sentence, or null if it did not refuse today. */
    public static String refusalMessage() {
        synchronized (lock) {
            rollLocked();
            return refusal;
        }
    }

    /** For the settings screen. */
    public static String summary() {
        synchronized (lock) {
            rollLocked();
            String text = count + " lượt (đếm trên máy này)";
            if (refusal != null) text += ". Máy chủ đã từ chối: " + refusal;
            return text;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Tests (JVM): no Context, so nothing is saved.

    /** Clock in ms for the tests, 0 = real time. */
    public static void setNowForTest(long now) {
        testNow = now;
    }

    public static void resetForTest() {
        synchronized (lock) {
            loaded = true;
            prefs = null;
            day = null;
            count = 0;
            refusal = null;
            testNow = 0;
        }
    }

    // ---------------------------------------------------------------------------------------------

    /** The sentence of a 2xx answer that has no link, or null. */
    static String refusalText(String body) {
        JSONObject json = parse(body);
        if (json == null) return null;
        String message = text(json, "content");
        if (!message.isEmpty()) {
            if (isHttpUrl(message)) return null;
        } else {
            message = text(json, "message");
            if (message.isEmpty()) message = text(json, "error");
            if (message.isEmpty()) return null;
        }
        if (message.contains(SESSION_EXPIRED)) return null;
        return message.length() > MAX_MESSAGE ? message.substring(0, MAX_MESSAGE) : message;
    }

    private static JSONObject parse(String body) {
        if (body == null) return null;
        String trimmed = body.trim();
        if (!trimmed.startsWith("{")) return null;
        try {
            return new JSONObject(trimmed);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String text(JSONObject json, String key) {
        if (json == null || !json.has(key) || json.isNull(key)) return "";
        Object value = json.opt(key);
        return value instanceof String ? ((String) value).trim() : "";
    }

    private static boolean isHttpUrl(String value) {
        return value.regionMatches(true, 0, "http://", 0, 7) || value.regionMatches(true, 0, "https://", 0, 8);
    }

    private static void rollLocked() {
        if (!loaded) {
            loaded = true;
            try {
                Context context = HtcSettings.context();
                if (context != null) {
                    prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                    day = prefs.getString(KEY_DAY, null);
                    count = prefs.getInt(KEY_COUNT, 0);
                    refusal = prefs.getString(KEY_REFUSAL, null);
                }
            } catch (Throwable t) {
                Log.w(TAG, "could not read the counter", t);
            }
        }
        long now = testNow != 0 ? testNow : System.currentTimeMillis();
        String today = DAY_FORMAT.format(new Date(now));
        if (!today.equals(day)) {
            day = today;
            count = 0;
            refusal = null;
            saveLocked();
        }
    }

    private static void saveLocked() {
        if (prefs == null) return;
        try {
            prefs.edit().putString(KEY_DAY, day).putInt(KEY_COUNT, count).putString(KEY_REFUSAL, refusal).apply();
        } catch (Throwable t) {
            Log.w(TAG, "could not save the counter", t);
        }
    }
}
