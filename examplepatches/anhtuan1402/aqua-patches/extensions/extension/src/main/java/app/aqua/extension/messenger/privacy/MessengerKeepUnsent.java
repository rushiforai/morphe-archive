package app.aqua.extension.messenger.privacy;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import app.aqua.extension.messenger.settings.MessengerPrefs;
import app.aqua.extension.messenger.shared.MessengerEnv;

/**
 * Runtime hooks for Keep unsent messages: blocks local revoke handling, suppresses
 * the is_unsent flag, caches E2EE row & notification text, and marks restored rows [unsent].
 */
@SuppressWarnings("unused")
public final class MessengerKeepUnsent {
    private static final String TAG = "AquaMsgKeepUnsent";
    private static final String KEPT_UNSENT_KEY = "kept_unsent_ids";
    private static final String KEPT_UNSENT_ORDER_KEY = "kept_unsent_order";
    private static final int KEPT_UNSENT_LIMIT = 4096;
    private static final int ROW_TEXT_LIMIT = 1024;
    private static final int UNSENT_PLACEHOLDER_TYPE = 5;
    private static final int UNSENT_PLACEHOLDER_SUBTYPE = 1;
    private static final String SHARED_STAMP = "";
    private static final Object KEPT_UNSENT_LOCK = new Object();

    private static final Map<String, String> ROW_TEXT = Collections.synchronizedMap(
        new LinkedHashMap<String, String>(64, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > ROW_TEXT_LIMIT;
            }
        }
    );

    private static final Map<String, String> STAMP_OWNER = Collections.synchronizedMap(
        new LinkedHashMap<String, String>(64, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > ROW_TEXT_LIMIT;
            }
        }
    );

    private MessengerKeepUnsent() { }

    public static boolean keepUnsent() {
        return MessengerPrefs.bool(MessengerPrefs.KEEP_UNSENT, MessengerPrefs.DEFAULT_KEEP_UNSENT);
    }

    public static void recordUnsent(String messageId) {
        if (messageId == null || messageId.isEmpty() || !keepUnsent()) return;
        Context context = MessengerEnv.appContext();
        if (context == null) return;
        SharedPreferences prefs = MessengerPrefs.of(context);
        synchronized (KEPT_UNSENT_LOCK) {
            Set<String> previous = prefs.getStringSet(KEPT_UNSENT_KEY, Collections.emptySet());
            if (previous.size() > KEPT_UNSENT_LIMIT || !previous.contains(messageId)) {
                String[] order = prefs.getString(KEPT_UNSENT_ORDER_KEY, "").split("\n");
                Set<String> ordered = new HashSet<>(Arrays.asList(order));
                LinkedHashSet<String> ids = new LinkedHashSet<>();
                for (String id : previous) if (!ordered.contains(id)) ids.add(id);
                for (String id : order) if (previous.contains(id)) ids.add(id);
                ids.remove(messageId);
                ids.add(messageId);
                Iterator<String> oldest = ids.iterator();
                for (int extra = ids.size() - KEPT_UNSENT_LIMIT; extra > 0; extra--) {
                    oldest.next();
                    oldest.remove();
                }
                prefs.edit()
                    .putStringSet(KEPT_UNSENT_KEY, new HashSet<>(ids))
                    .putString(KEPT_UNSENT_ORDER_KEY, String.join("\n", ids))
                    .apply();
            }
        }
    }

    private static boolean isKeptUnsent(String messageId) {
        if (messageId == null || messageId.isEmpty()) return false;
        Context context = MessengerEnv.appContext();
        if (context == null) return false;
        return MessengerPrefs.of(context)
            .getStringSet(KEPT_UNSENT_KEY, Collections.emptySet())
            .contains(messageId);
    }

    public static String labelKeptUnsent(String text, String messageId) {
        if (text == null) return null;
        if (keepUnsent() && isKeptUnsent(messageId)) return "[unsent] " + text;
        return text;
    }

    public static boolean suppressUnsent(boolean original, String messageId) {
        if (original && keepUnsent() && isKeptUnsent(messageId)) return false;
        return original;
    }

    public static boolean watchesUnsentRows() {
        boolean enabled = keepUnsent();
        if (enabled) MessengerUnsentWords.warmUp();
        return enabled;
    }

    public static String labelKeptUnsentRow(
        String text,
        String messageId,
        String threadingId,
        long timestamp,
        long senderId,
        int contentType,
        int contentSubtype
    ) {
        try {
            if (!keepUnsent()) return text;
            String key = threadingId != null && !threadingId.isEmpty() ? threadingId : messageId;
            if (key == null || key.isEmpty()) return text;
            boolean hasText = text != null && !text.isEmpty();
            String stamp = rowStamp(timestamp, senderId);
            if (contentType == UNSENT_PLACEHOLDER_TYPE && contentSubtype == UNSENT_PLACEHOLDER_SUBTYPE) {
                String words = stamp == null ? null : keptWords(stamp);
                String under = stamp;
                if (words == null && stamp != null) {
                    under = lineStamp(timestamp);
                    words = keptWords(under);
                }
                if (words == null) return text;
                MessengerUnsentWords.keep(under, words);
                return "[unsent] " + words;
            }
            if (!isKeptUnsent(threadingId) && !isKeptUnsent(messageId)) {
                if (hasText) {
                    ROW_TEXT.put(key, text);
                    rememberStamp(stamp, key, text);
                }
                return text;
            }
            String original = hasText ? text : keptWords(key);
            String under = key;
            if (original == null && messageId != null && !messageId.equals(key)) {
                under = messageId;
                original = keptWords(under);
            }
            if (original == null) return text;
            MessengerUnsentWords.keep(under, original);
            return "[unsent] " + original;
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to label unsent E2EE row", failure);
            return text;
        }
    }

    public static boolean unsentRecall(String messageId) {
        try {
            if (messageId == null || messageId.isEmpty() || !keepUnsent()) return false;
            if (!ROW_TEXT.containsKey(messageId)) {
                try {
                    MessengerChatNotifications.Line shown =
                        MessengerChatNotifications.line(MessengerEnv.appContext(), messageId);
                    if (shown != null && shown.text != null && !shown.text.isEmpty()) {
                        ROW_TEXT.put(messageId, shown.text);
                        String stamp = lineStamp(shown.time);
                        rememberStamp(stamp, messageId, shown.text);
                        MessengerUnsentWords.keep(messageId, shown.text);
                        MessengerUnsentWords.keep(stamp, shown.text);
                    }
                } catch (RuntimeException ignored) {
                    // Row cache may still have the text.
                }
            }
            recordUnsent(messageId);
            return true;
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to preserve unsent notification", failure);
            return false;
        }
    }

    private static String keptWords(String key) {
        if (key == null) return null;
        String words = ROW_TEXT.get(key);
        return words != null ? words : MessengerUnsentWords.words(key);
    }

    private static String rowStamp(long timestamp, long senderId) {
        return timestamp > 0 ? "at:" + timestamp + ":" + senderId : null;
    }

    private static String lineStamp(long timestamp) {
        return timestamp > 0 ? "at:" + timestamp : null;
    }

    private static void rememberStamp(String stamp, String owner, String text) {
        if (stamp == null) return;
        synchronized (STAMP_OWNER) {
            String had = STAMP_OWNER.get(stamp);
            if (had == null || had.equals(owner)) {
                STAMP_OWNER.put(stamp, owner);
                ROW_TEXT.put(stamp, text);
            } else if (!had.equals(SHARED_STAMP)) {
                STAMP_OWNER.put(stamp, SHARED_STAMP);
                ROW_TEXT.remove(stamp);
            }
        }
    }
}
