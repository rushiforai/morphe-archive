package app.zaxor.extension.messenger;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Local private Message Log & Unsent Message tracker.
 *
 * <p>Captures incoming messages (including muted chats) and flags messages whose revocation intent
 * was intercepted by Keep Unsent Messages. Persists atomically inside app-private filesDir
 * (MODE_PRIVATE sandbox, zero root required, zero external permissions).
 */
public final class MessengerMessageLog {
    private static final int MAX_ENTRIES = 1500;
    private static final String LOG_FILE_NAME = "zaxor_messenger_log_v1.json";

    public static final class Entry {
        public final String messageId;
        public final String threadKey;
        public final String text;
        public final long timestampMs;
        public volatile boolean unsent;

        public Entry(String messageId, String threadKey, String text, long timestampMs, boolean unsent) {
            this.messageId = messageId;
            this.threadKey = threadKey;
            this.text = text;
            this.timestampMs = timestampMs;
            this.unsent = unsent;
        }
    }

    private static final LinkedHashMap<String, Entry> ENTRIES = new LinkedHashMap<String, Entry>(256, 0.75f, false) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, MessengerMessageLog.Entry> eldest) {
            return size() > MAX_ENTRIES;
        }
    };
    private static final Set<String> UNSENT_IDS = ConcurrentHashMap.newKeySet();
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorMessenger-LogIO");
        t.setDaemon(true);
        return t;
    });

    private static volatile boolean loaded;
    private static volatile long lastDiskModTime;
    private static final ThreadLocal<String> PENDING_MESSAGE_ID = new ThreadLocal<>();

    private MessengerMessageLog() {}

    public static void ensureLoaded() {
        if (loaded) return;
        synchronized (ENTRIES) {
            if (loaded) return;
            loaded = true;
            loadFromDiskLocked();
        }
    }

    public static void reloadIfModified() {
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        File dir = ctx.getFilesDir();
        if (dir == null) return;
        File dst = new File(dir, LOG_FILE_NAME);
        long mod = dst.isFile() ? dst.lastModified() : 0L;
        if (!loaded || mod != lastDiskModTime) {
            synchronized (ENTRIES) {
                ENTRIES.clear();
                UNSENT_IDS.clear();
                loaded = true;
                loadFromDiskLocked();
            }
        }
    }

    /** Called by NewMessageNotification.<init> hook (part 1: captures message_id before body). */
    public static void stageMessageId(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            PENDING_MESSAGE_ID.remove();
        } else {
            PENDING_MESSAGE_ID.set(messageId);
        }
    }

    private static final String MARKER_MEDIA = "__ZAXOR_MEDIA__";
    private static final String MARKER_UNSENT_PREFIX = "__ZAXOR_UNSENT__:";
    private static final String THREAD_UNKNOWN = "unknown";
    private static final String THREAD_RECALLED = "recalled";

    /** Called by NewMessageNotification.<init> hook (part 2: records threadKey + plaintext body). */
    public static void recordIncoming(Object threadKeyObj, String bodyText) {
        String msgId = PENDING_MESSAGE_ID.get();
        PENDING_MESSAGE_ID.remove();
        try {
            String threadKey = threadKeyObj != null ? String.valueOf(threadKeyObj) : THREAD_UNKNOWN;
            MessengerPrivacySafetyHelpers.onIncomingNotificationMessage(threadKey, msgId, bodyText);
            if (!MessengerSettings.isActive(MessengerPatchFeature.MESSAGE_LOG)) return;
            ensureLoaded();
            if (msgId == null || msgId.isEmpty()) {
                msgId = "auto_" + System.currentTimeMillis() + "_" + System.nanoTime();
            }
            String cleanText = (bodyText == null || bodyText.isEmpty()) ? MARKER_MEDIA : bodyText;
            recordDirect(msgId, threadKey, cleanText, System.currentTimeMillis());
        } catch (Throwable t) {
            MessengerLogger.e("recordIncoming failed", t);
        }
    }

    public static void recordDirect(String messageId, String threadKey, String text, long timestampMs) {
        if (messageId == null || messageId.isEmpty()) return;
        boolean wasUnsent = UNSENT_IDS.contains(messageId);
        synchronized (ENTRIES) {
            Entry existing = ENTRIES.get(messageId);
            if (existing != null) {
                existing.unsent = existing.unsent || wasUnsent;
            } else {
                ENTRIES.put(messageId, new Entry(
                        messageId,
                        threadKey == null ? THREAD_UNKNOWN : threadKey,
                        text == null ? MARKER_MEDIA : text,
                        timestampMs > 0 ? timestampMs : System.currentTimeMillis(),
                        wasUnsent
                ));
            }
        }
        schedulePersist();
    }

    /** Called by ACTION_REVOKE_MESSAGE hook when a sender unsends a message. */
    public static void recordUnsent(String messageId) {
        if (messageId == null || messageId.isEmpty()) return;
        ensureLoaded();
        UNSENT_IDS.add(messageId);
        synchronized (ENTRIES) {
            Entry existing = ENTRIES.get(messageId);
            if (existing != null) {
                existing.unsent = true;
            } else {
                ENTRIES.put(messageId, new Entry(
                        messageId,
                        THREAD_RECALLED,
                        MARKER_UNSENT_PREFIX + messageId,
                        System.currentTimeMillis(),
                        true
                ));
            }
        }
        MessengerLogger.i("Intercepted unsend for message_id=" + messageId);
        schedulePersist();
    }

    public static boolean isUnsent(String messageId) {
        return messageId != null && UNSENT_IDS.contains(messageId);
    }

    public static List<Entry> snapshotNewestFirst(String query) {
        ensureLoaded();
        String needle = MessengerI18n.fold(query);
        List<Entry> all;
        synchronized (ENTRIES) {
            all = new ArrayList<>(ENTRIES.values());
        }
        List<Entry> result = new ArrayList<>(all.size());
        for (int i = all.size() - 1; i >= 0; i--) {
            Entry e = all.get(i);
            if (needle.isEmpty()
                    || MessengerI18n.fold(formatDisplayText(e.text)).contains(needle)
                    || MessengerI18n.fold(e.threadKey).contains(needle)
                    || (e.unsent && ("unsent".contains(needle) || "thu hoi".contains(needle) || "da thu hoi".contains(needle)))) {
                result.add(e);
            }
        }
        return result;
    }

    public static int size() {
        ensureLoaded();
        synchronized (ENTRIES) {
            return ENTRIES.size();
        }
    }

    public static void clear() {
        synchronized (ENTRIES) {
            ENTRIES.clear();
            UNSENT_IDS.clear();
        }
        schedulePersist();
    }

    private static String formatDisplayText(String raw) {
        if (raw == null || raw.isEmpty() || MARKER_MEDIA.equals(raw) || "[Media / Attachment]".equals(raw)) {
            return MessengerI18n.t("[Ảnh / Video / Tệp đính kèm]", "[Media / Attachment]");
        }
        if (raw.startsWith(MARKER_UNSENT_PREFIX)) {
            String id = raw.substring(MARKER_UNSENT_PREFIX.length());
            return MessengerI18n.t("[Tin nhắn đã bị thu hồi • mã ", "[Unsent message • id=") + id + "]";
        }
        return raw;
    }

    private static String formatDisplayThread(String threadKey) {
        if (threadKey == null || threadKey.isEmpty() || THREAD_UNKNOWN.equals(threadKey)) {
            return MessengerI18n.t("Không rõ", "Unknown");
        }
        if (THREAD_RECALLED.equals(threadKey)) {
            return MessengerI18n.t("Tin thu hồi", "Recalled");
        }
        return threadKey;
    }

    public static String formatEntry(Entry e) {
        String ts;
        try {
            ts = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date(e.timestampMs));
        } catch (Throwable ignored) {
            ts = "";
        }
        String badge = e.unsent ? MessengerI18n.t("[ĐÃ THU HỒI] ", "[UNSENT] ") : "";
        String threadLabel = MessengerI18n.t("Cuộc trò chuyện: ", "Thread: ");
        return ts + " • " + badge + formatDisplayText(e.text) + "\n" + threadLabel + formatDisplayThread(e.threadKey);
    }

    /** Exports filtered log entries as human-readable plain text (capped at 500 entries, pure-JVM unit-testable). */
    public static String exportAsText(String query) {
        List<Entry> entries = snapshotNewestFirst(query);
        int limit = Math.min(entries.size(), 500);
        StringBuilder sb = new StringBuilder(limit * 96 + 128);
        sb.append("# Messenger X0R Message Log (").append(limit).append(" entries)\n");
        for (int i = 0; i < limit; i++) {
            sb.append(formatEntry(entries.get(i))).append("\n---\n");
        }
        return sb.toString();
    }

    /** Exports filtered log entries as structured JSON v1 archive (capped at 500 entries, pure-JVM unit-testable). */
    public static String exportAsJson(String query) {
        List<Entry> entries = snapshotNewestFirst(query);
        int limit = Math.min(entries.size(), 500);
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-messenger-log-export");
            root.put("version", 1);
            root.put("count", limit);
            JSONArray arr = new JSONArray();
            for (int i = 0; i < limit; i++) {
                Entry e = entries.get(i);
                JSONObject o = new JSONObject();
                o.put("messageId", e.messageId);
                o.put("threadKey", e.threadKey);
                o.put("text", e.text);
                o.put("timestampMs", e.timestampMs);
                o.put("unsent", e.unsent);
                arr.put(o);
            }
            root.put("entries", arr);
            return root.toString(2);
        } catch (Throwable t) {
            return "{\"schema\":\"zaxor-messenger-log-export\",\"version\":1,\"count\":0,\"entries\":[]}";
        }
    }

    private static void schedulePersist() {
        final Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        IO_EXEC.execute(() -> persistToDisk(ctx));
    }

    private static void persistToDisk(Context ctx) {
        try {
            JSONArray arr = new JSONArray();
            synchronized (ENTRIES) {
                for (Entry e : ENTRIES.values()) {
                    JSONObject o = new JSONObject();
                    o.put("id", e.messageId);
                    o.put("t", e.threadKey);
                    o.put("b", e.text);
                    o.put("ts", e.timestampMs);
                    o.put("u", e.unsent);
                    arr.put(o);
                }
            }
            File dir = ctx.getFilesDir();
            if (dir == null) return;
            File tmp = new File(dir, LOG_FILE_NAME + ".tmp");
            File dst = new File(dir, LOG_FILE_NAME);
            byte[] bytes = arr.toString().getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(bytes);
                fos.flush();
            }
            if (!tmp.renameTo(dst)) {
                try (FileOutputStream fos = new FileOutputStream(dst)) {
                    fos.write(bytes);
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } catch (Throwable t) {
            MessengerLogger.w("MessageLog persist failed: " + t.getMessage());
        }
    }

    private static void loadFromDiskLocked() {
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        File dir = ctx.getFilesDir();
        if (dir == null) return;
        File dst = new File(dir, LOG_FILE_NAME);
        if (!dst.isFile()) return;
        long len = dst.length();
        if (len <= 0 || len > 4 * 1024 * 1024) return;
        try (FileInputStream fis = new FileInputStream(dst)) {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream((int) Math.min(len, 65536L));
            byte[] chunk = new byte[8192];
            int total = 0;
            int n;
            while ((n = fis.read(chunk)) != -1) {
                total += n;
                if (total > 4 * 1024 * 1024) return;
                baos.write(chunk, 0, n);
            }
            lastDiskModTime = dst.lastModified();
            JSONArray arr = new JSONArray(new String(baos.toByteArray(), StandardCharsets.UTF_8));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id", "");
                if (id.isEmpty()) continue;
                boolean u = o.optBoolean("u", false);
                if (u) UNSENT_IDS.add(id);
                ENTRIES.put(id, new Entry(
                        id,
                        o.optString("t", "unknown"),
                        o.optString("b", ""),
                        o.optLong("ts", 0L),
                        u
                ));
            }
        } catch (Throwable t) {
            MessengerLogger.w("MessageLog load failed: " + t.getMessage());
        }
    }

    static void clearTestState() {
        synchronized (ENTRIES) {
            ENTRIES.clear();
            UNSENT_IDS.clear();
            loaded = false;
            lastDiskModTime = 0L;
            PENDING_MESSAGE_ID.remove();
        }
    }
}
