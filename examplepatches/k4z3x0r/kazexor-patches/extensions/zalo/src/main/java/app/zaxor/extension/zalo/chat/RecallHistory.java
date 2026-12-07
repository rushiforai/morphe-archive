package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Bounded per-account local vault of incoming recalled messages (max {@value #MAX_ENTRIES}).
 * Stored strictly on-device inside app-private files; never uploaded.
 */
public final class RecallHistory {
    private RecallHistory() { }

    private static final String TAG = "RecallHistory";
    public static final int MAX_ENTRIES = 200;
    private static final int MAX_TEXT_LENGTH = 2000;
    private static final Object LOCK = new Object();

    private static volatile Method profileCacheMethod;
    private static volatile Method profileNameMethod;

    public static final class Entry {
        public final String id;
        public final long timestampMs;
        public final String convId;
        public final String senderId;
        public final String senderName;
        public final String convName;
        public final int msgType;
        public final String text;
        public final int eventType;

        public Entry(String id, long timestampMs, String convId, String senderId,
                String senderName, String convName, int msgType, String text, int eventType) {
            this.id = id == null ? "" : id;
            this.timestampMs = timestampMs;
            this.convId = convId == null ? "" : convId;
            this.senderId = senderId == null ? "" : senderId;
            this.senderName = senderName == null ? "" : senderName;
            this.convName = convName == null ? "" : convName;
            this.msgType = msgType;
            this.text = truncate(text == null ? "" : text.trim(), MAX_TEXT_LENGTH);
            this.eventType = eventType;
        }

        public String displayTitle(boolean vietnamese) {
            if (!senderName.isEmpty() && !convName.isEmpty() && !senderName.equals(convName)) {
                return senderName + " · " + convName;
            }
            if (!senderName.isEmpty()) return senderName;
            if (!convName.isEmpty()) return convName;
            if (!senderId.isEmpty()) return senderId;
            return vietnamese ? "Không rõ người gửi" : "Unknown sender";
        }

        public String displayBody(boolean vietnamese) {
            String typeLabel = typeLabel(msgType, vietnamese);
            if (!text.isEmpty()) {
                if (typeLabel != null && msgType != 0 && msgType != 1) {
                    return "[" + typeLabel + "] " + text;
                }
                return text;
            }
            if (typeLabel != null) return "[" + typeLabel + "]";
            return vietnamese ? "(Không có nội dung văn bản)" : "(No text content)";
        }
    }

    /** Human-readable label for Zalo h04.p message types, or null for plain text. */
    public static String typeLabel(int msgType, boolean vietnamese) {
        switch (msgType) {
            case 0:
            case 1:
                return null;
            case 2:
                return vietnamese ? "Hình ảnh" : "Photo";
            case 3:
            case 4:
                return vietnamese ? "Nhãn dán" : "Sticker";
            case 6:
            case 19:
                return vietnamese ? "Video" : "Video";
            case 10:
            case 23:
                return vietnamese ? "Tin nhắn thoại" : "Voice message";
            case 12:
                return vietnamese ? "Liên kết" : "Link";
            case 15:
            case 18:
                return vietnamese ? "Tệp đính kèm" : "File";
            case 20:
            case 21:
                return vietnamese ? "Vị trí" : "Location";
            case 22:
                return vietnamese ? "Danh thiếp" : "Contact card";
            case 25:
            case 26:
                return vietnamese ? "Ảnh GIF" : "GIF";
            case 29:
            case 31:
                return vietnamese ? "Thẻ phương tiện" : "Media card";
            default:
                return msgType > 0 ? (vietnamese ? "Đa phương tiện" : "Media") : null;
        }
    }

    /** Pure JSON serialization for unit tests and local disk storage. */
    public static String toJson(List<Entry> entries) {
        List<Object> array = new ArrayList<>();
        if (entries != null) {
            for (Entry entry : entries) {
                if (entry == null) continue;
                Map<String, Object> obj = new LinkedHashMap<>();
                obj.put("id", entry.id);
                obj.put("ts", entry.timestampMs);
                obj.put("convId", entry.convId);
                obj.put("senderId", entry.senderId);
                obj.put("senderName", entry.senderName);
                obj.put("convName", entry.convName);
                obj.put("type", entry.msgType);
                obj.put("text", entry.text);
                obj.put("event", entry.eventType);
                array.add(obj);
            }
        }
        return SimpleJson.stringify(array, false);
    }

    /** Pure JSON deserialization; corrupt or non-array payloads safely return an empty list. */
    @SuppressWarnings("unchecked")
    public static List<Entry> fromJson(String json) {
        List<Entry> result = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return result;
        try {
            List<Object> array = SimpleJson.parseArray(json);
            int limit = Math.min(array.size(), MAX_ENTRIES);
            for (int i = 0; i < limit; i++) {
                Object item = array.get(i);
                if (!(item instanceof Map)) continue;
                Map<String, Object> obj = (Map<String, Object>) item;
                String id = strVal(obj.get("id"));
                if (id.isEmpty()) continue;
                result.add(new Entry(
                    id,
                    longVal(obj.get("ts"), 0L),
                    strVal(obj.get("convId")),
                    strVal(obj.get("senderId")),
                    strVal(obj.get("senderName")),
                    strVal(obj.get("convName")),
                    intVal(obj.get("type"), 0),
                    strVal(obj.get("text")),
                    intVal(obj.get("event"), 0)
                ));
            }
        } catch (SimpleJson.ParseException ignored) { }
        return result;
    }

    private static String strVal(Object v) {
        return v instanceof String ? (String) v : "";
    }

    private static int intVal(Object v, int fallback) {
        return v instanceof Number ? ((Number) v).intValue() : fallback;
    }

    private static long longVal(Object v, long fallback) {
        return v instanceof Number ? ((Number) v).longValue() : fallback;
    }

    /** Prepends {@code entry}, deduplicating by {@code id} and enforcing {@code maxEntries}. */
    public static List<Entry> addEntry(List<Entry> existing, Entry entry, int maxEntries) {
        int cap = Math.max(1, maxEntries);
        List<Entry> next = new ArrayList<>(cap);
        if (entry != null && !entry.id.isEmpty()) {
            next.add(entry);
        }
        if (existing != null) {
            for (Entry item : existing) {
                if (item == null || item.id.isEmpty()) continue;
                if (entry != null && item.id.equals(entry.id)) continue;
                if (next.size() >= cap) break;
                next.add(item);
            }
        }
        return next;
    }

    /** Case-insensitive search across sender name, conversation name, and message content. */
    public static List<Entry> filterEntries(List<Entry> entries, String query) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        if (query == null || query.trim().isEmpty()) return new ArrayList<>(entries);
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<Entry> matches = new ArrayList<>();
        for (Entry e : entries) {
            if (e == null) continue;
            if (containsIgnoreCase(e.senderName, needle)
                    || containsIgnoreCase(e.convName, needle)
                    || containsIgnoreCase(e.text, needle)
                    || containsIgnoreCase(e.senderId, needle)) {
                matches.add(e);
            }
        }
        return matches;
    }

    /**
     * Captures the original message content via {@code SpecialMessageProcessor.a.l(targetMessageId)}
     * right before the incoming recall is suppressed. Never throws.
     */
    public static void recordFromProcessor(Object processor, Object targetMessageId,
            Object eventMessage, int eventType) {
        try {
            Context context = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
            if (context == null || targetMessageId == null) return;
            String account = ZaloEnv.currentAccount(Patch.KEEP_RECALLED_MESSAGES);
            if (account == null || account.isEmpty()) return;

            Object original = lookupOriginalMessage(processor, targetMessageId);
            String idKey = buildIdKey(targetMessageId);
            if (idKey.isEmpty()) return;

            String convId = stringField(targetMessageId, "c");
            String senderId = original != null ? stringField(original, "c") : stringField(eventMessage, "c");
            if ((convId == null || convId.isEmpty()) && original != null) {
                convId = stringField(original, "d");
            }
            String senderName = original != null ? stringField(original, "o") : "";
            String text = extractMessageText(original);
            int msgType = original != null ? intField(original, "p", 0) : 0;
            long ts = original != null ? longField(original, "k", 0L) : 0L;
            if (ts <= 0L) ts = System.currentTimeMillis();

            if (senderName == null || senderName.isEmpty()) {
                senderName = resolveProfileName(senderId);
            }
            String convName = "";
            if (convId != null && !convId.isEmpty() && !convId.equals(senderId)) {
                convName = resolveProfileName(convId);
            }

            Entry entry = new Entry(idKey, ts, convId, senderId, senderName, convName, msgType, text, eventType);
            synchronized (LOCK) {
                File file = storeFile(context, account);
                List<Entry> current = loadLocked(file);
                List<Entry> updated = addEntry(current, entry, MAX_ENTRIES);
                saveLocked(file, updated);
            }
            ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, TAG,
                "recorded recall type=" + msgType + " hasText=" + !text.isEmpty() + " originalFound=" + (original != null));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, TAG, "recordFromProcessor failed", failure);
        }
    }

    public static List<Entry> loadAll(Context context) {
        if (context == null) return Collections.emptyList();
        String account = ZaloEnv.currentAccount(Patch.KEEP_RECALLED_MESSAGES);
        if (account == null || account.isEmpty()) return Collections.emptyList();
        synchronized (LOCK) {
            return loadLocked(storeFile(context, account));
        }
    }

    public static int count(Context context) {
        return loadAll(context).size();
    }

    public static void clearAll(Context context) {
        if (context == null) return;
        String account = ZaloEnv.currentAccount(Patch.KEEP_RECALLED_MESSAGES);
        if (account == null || account.isEmpty()) return;
        synchronized (LOCK) {
            File file = storeFile(context, account);
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
        ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, TAG, "recall history cleared");
    }

    private static Object lookupOriginalMessage(Object processor, Object targetMessageId) {
        if (processor == null || targetMessageId == null) return null;
        try {
            Field repoField = processor.getClass().getField("a");
            Object repo = repoField.get(processor);
            if (repo == null) return null;
            Method lookup = repo.getClass().getMethod("l", targetMessageId.getClass());
            return lookup.invoke(repo, targetMessageId);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, TAG, "original message lookup unavailable", failure);
            return null;
        }
    }

    private static String extractMessageText(Object message) {
        if (message == null) return "";
        String body = stringField(message, "f");
        if (body != null && !body.trim().isEmpty()) return body.trim();
        try {
            Object fallback = message.getClass().getMethod("A0").invoke(message);
            if (fallback instanceof String && !((String) fallback).trim().isEmpty()) {
                return ((String) fallback).trim();
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        String sub = stringField(message, "j");
        return sub == null ? "" : sub.trim();
    }

    private static String resolveProfileName(String uid) {
        if (uid == null || uid.isEmpty()) return "";
        try {
            Method lookup = profileCacheMethod;
            if (lookup == null) {
                lookup = Class.forName("aak").getMethod("l", String.class);
                profileCacheMethod = lookup;
            }
            Object profile = lookup.invoke(null, uid);
            if (profile == null) return "";
            Method nameMethod = profileNameMethod;
            if (nameMethod == null || !nameMethod.getDeclaringClass().isInstance(profile)) {
                nameMethod = profile.getClass().getMethod("u0");
                profileNameMethod = nameMethod;
            }
            Object name = nameMethod.invoke(profile);
            if (name instanceof String && !((String) name).trim().isEmpty()) {
                return ((String) name).trim();
            }
            String dpn = stringField(profile, "d");
            return dpn == null ? "" : dpn.trim();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return "";
        }
    }

    private static String buildIdKey(Object messageId) {
        String owner = stringField(messageId, "c");
        String globalId = stringField(messageId, "b");
        String clientId = stringField(messageId, "a");
        if (owner == null || owner.isEmpty()) return "";
        if (globalId != null && !globalId.isEmpty() && !"0".equals(globalId)) {
            return owner + ":g:" + globalId;
        }
        if (clientId != null && !clientId.isEmpty() && !"0".equals(clientId)) {
            return owner + ":c:" + clientId;
        }
        return "";
    }

    private static File storeFile(Context context, String account) {
        return new File(context.getFilesDir(), "zaxor_recall_history_" + sha256Short(account) + ".json");
    }

    private static List<Entry> loadLocked(File file) {
        if (file == null || !file.isFile()) return new ArrayList<>();
        try (FileInputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
            return fromJson(new String(out.toByteArray(), StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, TAG, "history load failed", failure);
            return new ArrayList<>();
        }
    }

    private static void saveLocked(File file, List<Entry> entries) {
        File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
        try {
            byte[] bytes = toJson(entries).getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
                out.flush();
            }
            if (!tmp.renameTo(file)) {
                try (FileOutputStream out = new FileOutputStream(file)) {
                    out.write(bytes);
                    out.flush();
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } catch (IOException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, TAG, "history save failed", failure);
        }
    }

    private static String stringField(Object target, String name) {
        if (target == null) return "";
        try {
            Object val = target.getClass().getField(name).get(target);
            return val instanceof String ? (String) val : "";
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }

    private static int intField(Object target, String name, int fallback) {
        if (target == null) return fallback;
        try {
            return target.getClass().getField(name).getInt(target);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return fallback;
        }
    }

    private static long longField(Object target, String name, long fallback) {
        if (target == null) return fallback;
        try {
            return target.getClass().getField(name).getLong(target);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return fallback;
        }
    }

    private static String sha256Short(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            String encoded = Base64.encodeToString(digest, Base64.NO_WRAP | Base64.URL_SAFE | Base64.NO_PADDING);
            return encoded.length() > 24 ? encoded.substring(0, 24) : encoded;
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private static boolean containsIgnoreCase(String value, String lowerNeedle) {
        return value != null && !value.isEmpty() && value.toLowerCase(Locale.ROOT).contains(lowerNeedle);
    }

    private static String truncate(String text, int maxLen) {
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 1) + "\u2026";
    }
}
