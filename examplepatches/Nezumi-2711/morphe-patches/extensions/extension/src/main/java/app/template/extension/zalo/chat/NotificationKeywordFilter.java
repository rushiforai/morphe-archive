package app.template.extension.zalo.chat;

import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Notification keyword filter: hides a notification whose content contains one of the user's keywords
 * (see {@link NotificationKeywords} for the matching rules). The patch calls in from four places:
 * <ul>
 *   <li>{@link #shouldSuppressChat} where Zalo decides whether a chat message notifies (chat head, in-app
 *       banner and system notification); the patch skips that call when the message mentions me;</li>
 *   <li>{@link #shouldSuppressChatFallback} where a chat notification is built, for the paths that do not
 *       pass the first hook (an existing notification is then left untouched);</li>
 *   <li>{@link #shouldSuppressSystem} right before any other Zalo notification is posted;</li>
 *   <li>{@link #shouldSuppressFcm} where Firebase would display a notification message by itself.</li>
 * </ul>
 * Every entry point is cheap when the filter is off or has no keyword, never throws and returns false
 * on any failure, so a broken lookup shows the notification. On a suppression only the source and the
 * keyword's line number are logged, never the content.
 */
public final class NotificationKeywordFilter {
    private NotificationKeywordFilter() { }

    private static final Patch PATCH = Patch.NOTIFICATION_KEYWORD_FILTER;
    private static final String TAG = "NotificationKeywordFilter";

    /**
     * Zalo notification types (kbu type) the system hook leaves alone: chat notifications are filtered
     * upstream (where the @me exception is known), reactions are not filtered, and downloads, progress and
     * service notifications carry no message content. Call notifications (incoming and missed) are never
     * filtered, so a keyword can not silence a ringing call or hide a missed one.
     */
    static final Set<String> SYSTEM_SKIPPED_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "chat_1_1", "chat_group", "hidden", "chat_reaction", "group_reaction", "chat_download",
        "video_processing", "live_location", "db",
        "incoming_call", "incall", "miss_call_zalo", "miss_call_native", "miss_call_stranger_zalo",
        "miss_call_stranger_native")));

    /** The parsed keywords and the stored text they came from; replaced whenever the stored text changes. */
    private static final class Cache {
        final String raw;
        final NotificationKeywords keywords;

        Cache(String raw, NotificationKeywords keywords) {
            this.raw = raw;
            this.keywords = keywords;
        }
    }

    private static volatile Cache cache;
    private static volatile SharedPreferences prefs;

    // ---- settings ----

    /** The master switch; on by default, so applying the patch and adding keywords is enough. */
    public static boolean isSwitchOn(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.NOTIFICATION_KEYWORD_FILTER, true);
    }

    public static void setSwitchOn(Context context, boolean enabled) {
        if (context == null) return;
        NezumiPrefs.of(context).edit().putBoolean(NezumiPrefs.NOTIFICATION_KEYWORD_FILTER, enabled).apply();
        NezumiLog.i(PATCH, TAG, "setting notification_keyword_filter=" + enabled);
    }

    /** The stored keyword text, one keyword per line. */
    public static String keywordText(Context context) {
        if (context == null) return "";
        String raw = NezumiPrefs.of(context).getString(NezumiPrefs.NOTIFICATION_KEYWORDS, "");
        return raw == null ? "" : raw;
    }

    /** Stores what the user typed, cleaned by {@link NotificationKeywords#clean}; returns the keyword count. */
    public static int saveKeywordText(Context context, String typed) {
        if (context == null) return 0;
        String cleaned = NotificationKeywords.clean(typed);
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.NOTIFICATION_KEYWORDS, cleaned).apply();
        int count = NotificationKeywords.parse(cleaned).size();
        NezumiLog.i(PATCH, TAG, "keywords saved, count=" + count);
        return count;
    }

    /** Number of keywords that take effect. */
    public static int keywordCount(Context context) {
        return NotificationKeywords.parse(keywordText(context)).size();
    }

    // ---- hooks ----

    /** True when the switch is on and at least one keyword is set. Read for every chat notification. */
    public static boolean isEnabled() {
        try {
            return active() != null;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "filter state lookup failed", failure);
            return false;
        }
    }

    /**
     * Chat message (primary hook). {@code preview} is Zalo's rendered notification text and
     * {@code notifyTxt} the server's replacement text, which Zalo shows instead when it is not empty;
     * the message is suppressed when either matches.
     */
    public static boolean shouldSuppressChat(String preview, String notifyTxt) {
        return chat("chat", preview, notifyTxt);
    }

    /** Chat message at notification build time (fallback hook); same rule as {@link #shouldSuppressChat}. */
    public static boolean shouldSuppressChatFallback(String preview, String notifyTxt) {
        return chat("chat-fallback", preview, notifyTxt);
    }

    /**
     * Any other Zalo notification, right before it is posted. {@code type} is Zalo's notification type
     * (may be null); chat, reaction and progress types are left alone. Matches the content text, or the
     * expanded text when there is none; never the title or older messages of a thread.
     */
    public static boolean shouldSuppressSystem(Notification notification, String type) {
        try {
            if (notification == null || (type != null && SYSTEM_SKIPPED_TYPES.contains(type))) return false;
            NotificationKeywords keywords = active();
            if (keywords == null) return false;
            Bundle extras = notification.extras;
            if (extras == null) return false;
            CharSequence text = extras.getCharSequence(Notification.EXTRA_TEXT);
            if (text == null || text.length() == 0) text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
            return suppressed("system", keywords.match(text));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "system notification check failed", failure);
            return false;
        }
    }

    /** A Firebase notification message Zalo would display without its own code; {@code body} may be null. */
    public static boolean shouldSuppressFcm(String body) {
        try {
            NotificationKeywords keywords = active();
            if (keywords == null) return false;
            return suppressed("fcm", keywords.match(body));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "fcm notification check failed", failure);
            return false;
        }
    }

    private static boolean chat(String source, String preview, String notifyTxt) {
        try {
            NotificationKeywords keywords = active();
            if (keywords == null) return false;
            int line = notifyTxt == null || notifyTxt.isEmpty() ? 0 : keywords.match(notifyTxt);
            if (line == 0) line = keywords.match(preview);
            return suppressed(source, line);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, source + " notification check failed", failure);
            return false;
        }
    }

    private static boolean suppressed(String source, int line) {
        if (line == 0) return false;
        NezumiLog.i(PATCH, TAG, "notification suppressed source=" + source + " keyword=#" + line);
        return true;
    }

    /** The keywords in effect, or null when the switch is off or none is set. */
    private static NotificationKeywords active() {
        SharedPreferences preferences = prefs();
        if (preferences == null || !preferences.getBoolean(NezumiPrefs.NOTIFICATION_KEYWORD_FILTER, true)) return null;
        String raw = preferences.getString(NezumiPrefs.NOTIFICATION_KEYWORDS, null);
        if (raw == null || raw.isEmpty()) return null;
        Cache current = cache;
        if (current == null || !raw.equals(current.raw)) {
            current = new Cache(raw, NotificationKeywords.parse(raw));
            cache = current;
        }
        return current.keywords.isEmpty() ? null : current.keywords;
    }

    private static SharedPreferences prefs() {
        SharedPreferences cached = prefs;
        if (cached != null) return cached;
        Context context = ZaloEnv.appContext(PATCH);
        if (context == null) return null;
        cached = NezumiPrefs.of(context);
        prefs = cached;
        return cached;
    }
}
