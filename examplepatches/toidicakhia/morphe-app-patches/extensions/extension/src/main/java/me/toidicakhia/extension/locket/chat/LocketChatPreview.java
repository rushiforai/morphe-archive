package me.toidicakhia.extension.locket.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import kotlin.jvm.functions.Function0;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.extra.LocketExtraEntry;
import me.toidicakhia.extension.locket.friends.LocketFriendExtras;
import me.toidicakhia.extension.locket.friends.LocketFriendInfo;
import me.toidicakhia.extension.locket.friends.LocketFriendRows;
import me.toidicakhia.extension.locket.friends.LocketPins;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Long-press on a conversation row in the Chat inbox to read its latest message in a dialog
 * without opening the chat or marking it as seen.
 */
@SuppressWarnings("unused")
public final class LocketChatPreview {
    private static final String TAG = "LocketChatPreview";

    public static final class ConvoSnapshot {
        public final String id;
        public final String peerUid;
        public final String peerName;
        public final String latestBody;
        public final long timestampMs;
        public final boolean unread;

        ConvoSnapshot(String id, String peerUid, String peerName, String latestBody, long timestampMs, boolean unread) {
            this.id = id == null ? "" : id;
            this.peerUid = peerUid == null ? "" : peerUid;
            this.peerName = peerName == null ? "" : peerName;
            this.latestBody = latestBody == null ? "" : latestBody;
            this.timestampMs = timestampMs;
            this.unread = unread;
        }
    }

    private static volatile List<ConvoSnapshot> latestConversations = Collections.emptyList();

    private LocketChatPreview() {}

    /** Hooked on Lkg4;-><init>(Ljava/util/List;ZZLrw3;Z)V (DirectInboxState). */
    public static void onInboxConversations(Object listObj) {
        if (!(listObj instanceof List<?>)) return;
        try {
            List<?> raw = (List<?>) listObj;
            List<ConvoSnapshot> parsed = new ArrayList<>(raw.size());
            boolean recordMoments = LocketSettings.isFriendLastSendActive();
            Context appCtx = recordMoments ? LocketSettings.getAppContext() : null;
            List<LocketFriendExtras.FriendMomentEntry> momentBatch =
                    (recordMoments && appCtx != null) ? new ArrayList<>() : null;
            for (Object item : raw) {
                if (item == null) continue;
                String id = readString(item, "a");
                String peerUid = readString(item, "b");
                Object latestMsg = readObject(item, "c");
                // 2.5.2 qe4: d = unread_count, e = isRead. The latest
                // message timestamp lives in ig4.d (DirectTimestamp
                // seconds in field "a", nanos in "b").
                boolean unread = readUnreadFlag(item);
                long ts = readDirectTimestampMs(latestMsg);
                String body = extractMessageText(latestMsg, id, peerUid);
                LocketFriendInfo.UserRecord user = LocketFriendInfo.findByUid(peerUid);
                String peerName = user != null ? user.displayName() : peerUid;
                parsed.add(new ConvoSnapshot(id, peerUid, peerName, body, ts, unread));
                if (momentBatch != null && ts > 0L && peerUid != null && !peerUid.isEmpty()) {
                    momentBatch.add(new LocketFriendExtras.FriendMomentEntry(peerUid, peerName, ts));
                }
            }
            if (momentBatch != null && !momentBatch.isEmpty()) {
                LocketFriendExtras.recordFriendMoments(appCtx, momentBatch);
            }
            latestConversations = parsed;
        } catch (Throwable t) {
            LocketLogger.d(TAG, "onInboxConversations skipped: " + t.getMessage());
        }
    }

    /**
     * Hook: a conversation row of the inbox. Returns the row's click modifier with a long-press
     * preview, or null to keep Locket's own. {@code onClick} is the stock lambda that opens the chat.
     */
    public static Object row(Object base, Object onClick) {
        try {
            LocketComposeBridge.observeSettingsTick();
            if (!LocketSettings.CHAT_PREVIEW.isActive()) {
                return null;
            }
            ConvoSnapshot convo = readRow(findRow(onClick));
            if (convo == null || !(onClick instanceof Function0)) {
                return null;
            }
            Object modifier = LocketComposeBridge.combinedClickable(base, null, true, () -> preview(convo),
                    () -> ((Function0<?>) onClick).invoke());
            return modifier == base ? null : modifier;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Preview unavailable for this row", error);
            return null;
        }
    }

    private static void preview(ConvoSnapshot convo) {
        Activity activity = LocketExtraEntry.getResumedActivity();
        if (activity != null && LocketSettings.CHAT_PREVIEW.isActive()) {
            showPreviewDialog(activity, convo);
        }
    }

    /** The row model is captured by the click lambda; only it has a "direct:" or "group:" key. */
    static Object findRow(Object lambda) throws IllegalAccessException {
        if (lambda == null) {
            return null;
        }
        for (Field field : lambda.getClass().getDeclaredFields()) {
            if (field.getType().isPrimitive() || Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            Object value = field.get(lambda);
            Object key = value == null ? null : call(value, "getKey");
            if (key instanceof String && (((String) key).startsWith("direct:") || ((String) key).startsWith("group:"))) {
                return value;
            }
        }
        return null;
    }

    /**
     * Inbox row: Li68 (a conversation, b user, e preview) or Lk68 (a group, d preview); both have
     * b() activity time and c() unread count.
     */
    static ConvoSnapshot readRow(Object row) {
        if (row == null) {
            return null;
        }
        boolean direct = String.valueOf(call(row, "getKey")).startsWith("direct:");
        String preview = readString(row, direct ? "e" : "d");
        if (preview == null) {
            return null;
        }
        String id = readString(row, "a");
        String peerUid = direct ? readString(row, "b") : "";
        String title = direct ? readString(row, "c") : groupTitle(row);
        long timestamp = asLong(call(row, "b"));
        boolean unread = asLong(call(row, "c")) > 0L;
        // The row shortens long messages; the inbox state has the whole one.
        for (ConvoSnapshot known : latestConversations) {
            if (!known.id.isEmpty() && known.id.equals(id)) {
                return new ConvoSnapshot(id, peerUid, title,
                        known.latestBody.isEmpty() ? preview : known.latestBody,
                        known.timestampMs > 0L ? known.timestampMs : timestamp, unread);
            }
        }
        return new ConvoSnapshot(id, peerUid, title, preview, timestamp, unread);
    }

    /** A group's own name (l), or the names its automatic title (b) is built from. */
    private static String groupTitle(Object row) {
        String custom = readString(row, "l");
        if (custom != null && !custom.trim().isEmpty()) {
            return custom;
        }
        Object automatic = readObject(row, "b");
        StringBuilder names = new StringBuilder();
        for (String field : new String[] {"a", "b", "c"}) {
            String name = automatic == null ? null : readString(automatic, field);
            if (name != null && !name.isEmpty()) {
                names.append(names.length() == 0 ? "" : ", ").append(name);
            }
        }
        return names.toString();
    }

    private static Object call(Object target, String method) {
        try {
            Method m = target.getClass().getMethod(method);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static long asLong(Object value) {
        return value instanceof Long ? (Long) value : 0L;
    }

    private static void showPreviewDialog(Activity activity, ConvoSnapshot convo) {
        if (!LocketUiKit.isActivityAlive(activity)) return;
        LocketFriendInfo.UserRecord user = LocketFriendInfo.findByUid(convo.peerUid);
        StringBuilder msg = new StringBuilder();
        if (user != null && !user.username.isEmpty()) {
            msg.append("@").append(user.username).append(" · ").append(convo.peerUid).append("\n\n");
        } else if (!convo.peerUid.isEmpty()) {
            msg.append(LocketStrings.t("locket.uid_s", convo.peerUid)).append("\n\n");
        }
        msg.append(convo.latestBody.isEmpty()
                ? LocketStrings.t("locket.media_attachment_message")
                : convo.latestBody);
        if (convo.timestampMs > 0) {
            String time = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(new Date(convo.timestampMs));
            msg.append("\n\n").append(time);
        }
        msg.append("\n").append(convo.unread
                ? LocketStrings.t("locket.status_unread_not_marked_as_seen")
                : LocketStrings.t("locket.status_read"));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(convo.peerName.isEmpty()
                        ? LocketStrings.t("locket.chat_preview_title")
                        : LocketStrings.t("locket.chat_preview_s", convo.peerName))
                .setMessage(msg.toString())
                .setPositiveButton(LocketStrings.t("locket.close"), null);
        if (LocketSettings.PIN_FRIENDS.isActive() && !convo.peerUid.isEmpty()) {
            builder.setNeutralButton(
                    LocketStrings.t(LocketPins.isPinned(convo.peerUid) ? "locket.unpin" : "locket.pin_to_top"),
                    (dialog, which) -> LocketFriendRows.togglePin(activity, convo.peerUid, convo.peerName));
        }
        LocketUiKit.showIfAlive(activity, builder.create());
    }

    static String extractMessageText(Object mf4) {
        return extractMessageText(mf4, null, null);
    }

    static String extractMessageText(Object mf4, String convoId, String peerUid) {
        if (mf4 == null) return "";
        // DirectMessage (Lig4) string fields: pick the first non-ID human message body.
        // Exclude fallback field "b" which can hold message IDs or sender UIDs.
        for (String name : new String[] {"c", "e", "f", "g"}) {
            String s = readString(mf4, name);
            if (s != null) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()
                        && !trimmed.startsWith("http")
                        && trimmed.length() < 500
                        && (convoId == null || !trimmed.equals(convoId))
                        && (peerUid == null || !trimmed.equals(peerUid))) {
                    return trimmed;
                }
            }
        }
        return "";
    }

    private static Object readObject(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            return f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readString(Object obj, String field) {
        Object v = readObject(obj, field);
        return v instanceof String ? (String) v : null;
    }

    static long readDirectTimestampMs(Object latestMsg) {
        if (latestMsg == null) return 0L;
        try {
            Object tsObj = readObject(latestMsg, "d");
            if (tsObj == null) return 0L;
            long seconds = tsObj.getClass().getField("a").getLong(tsObj);
            if (seconds <= 0L) return 0L;
            // DirectTimestamp stores epoch seconds; values already in
            // millis (> ~2286 as seconds) are passed through.
            return seconds > 100_000_000_000L ? seconds : seconds * 1000L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    static boolean readUnreadFlag(Object obj) {
        if (obj == null) return false;
        try {
            Field f = obj.getClass().getField("e");
            if (f.getType() == boolean.class) {
                return !f.getBoolean(obj);
            }
            Object v = f.get(obj);
            if (v instanceof Boolean) {
                return !((Boolean) v);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static List<ConvoSnapshot> getLatestConversationsForTest() {
        return latestConversations;
    }

    static void clearForTest() {
        latestConversations = Collections.emptyList();
    }
}
