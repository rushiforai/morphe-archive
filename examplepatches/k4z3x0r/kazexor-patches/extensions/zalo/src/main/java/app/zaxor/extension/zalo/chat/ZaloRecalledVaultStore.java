/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloRecalledVaultStore.java
// Java / Android API 26+ / Bounded per-account local vault of recalled Zalo messages (async atomic I/O + export)

package app.zaxor.extension.zalo.chat;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.SettingsSearch;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * Bounded per-account on-device vault of incoming recalled Zalo messages (max {@value #MAX_ENTRIES}).
 *
 * <p>Stored strictly in app-private storage via atomic write-temp-rename on a dedicated daemon
 * thread so Zalo's socket processor never stalls on disk I/O. Never uploaded or included in
 * portable settings backups.</p>
 */
public final class ZaloRecalledVaultStore {
    private ZaloRecalledVaultStore() { }

    private static final String TAG = "ZaloRecalledVault";
    private static final String EXPORT_FOLDER = "Zaxor";
    public static final int MAX_ENTRIES = 500;
    private static final int MAX_TEXT_LENGTH = 2000;
    private static final int MAX_FILE_BYTES = 2 * 1024 * 1024;

    public static final String CAT_ALL = "all";
    public static final String CAT_TEXT = "text";
    public static final String CAT_MEDIA = "media";

    private static final Object LOCK = new Object();
    private static final AtomicLong MUTATION_GENERATION = new AtomicLong(0L);
    private static String cachedAccount;
    private static List<Entry> cachedEntries;

    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-recalled-vault");
        t.setDaemon(true);
        return t;
    });

    /** Baked by {@code RecalledMessageVaultPatch}: repository field on SpecialMessageProcessor. */
    private static String bakedRepoField() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: lookup(MessageId) method name on repository. */
    private static String bakedRepoLookupMethod() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: sender UID String field on message entity. */
    private static String bakedSenderField() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: text body String field on message entity. */
    private static String bakedTextField() { return ""; }

    public interface ExportCallback {
        void done(String displayPath, int exportedCount);
    }

    public static final class Entry {
        public final String id;
        public final long timestampMs;
        public final long recalledAtMs;
        public final String convId;
        public final String senderId;
        public final String senderName;
        public final String convName;
        public final int msgType;
        public final String text;
        public final String mediaPath;
        public final int eventType;

        public Entry(String id, long timestampMs, long recalledAtMs, String convId, String senderId,
                String senderName, String convName, int msgType, String text, String mediaPath, int eventType) {
            this.id = safeTrim(id);
            this.timestampMs = timestampMs;
            this.recalledAtMs = recalledAtMs > 0L ? recalledAtMs : timestampMs;
            this.convId = safeTrim(convId);
            this.senderId = safeTrim(senderId);
            this.senderName = truncate(safeTrim(senderName), 160);
            this.convName = truncate(safeTrim(convName), 160);
            this.msgType = msgType;
            this.text = truncate(safeTrim(text), MAX_TEXT_LENGTH);
            this.mediaPath = truncate(safeTrim(mediaPath), 512);
            this.eventType = eventType;
        }

        public boolean isMedia() {
            return msgType > 1 || !mediaPath.isEmpty();
        }

        public String displayTitle(boolean vietnamese) {
            if (!senderName.isEmpty() && !convName.isEmpty() && !senderName.equals(convName)) {
                return senderName + " \u00b7 " + convName;
            }
            if (!senderName.isEmpty()) return senderName;
            if (!convName.isEmpty()) return convName;
            if (!senderId.isEmpty()) return senderId;
            return vietnamese ? "Kh\u00f4ng r\u00f5 ng\u01b0\u1eddi g\u1eedi" : "Unknown sender";
        }

        public String displayBody(boolean vietnamese) {
            String typeLbl = typeLabel(msgType, vietnamese);
            if (!text.isEmpty()) {
                if (typeLbl != null && msgType > 1) {
                    return "[" + typeLbl + "] " + text;
                }
                return text;
            }
            if (typeLbl != null) return "[" + typeLbl + "]";
            return vietnamese ? "(Kh\u00f4ng c\u00f3 n\u1ed9i dung v\u0103n b\u1ea3n)" : "(No text content)";
        }
    }

    /** Human-readable label for Zalo message type codes, or {@code null} for plain text. */
    public static String typeLabel(int msgType, boolean vietnamese) {
        switch (msgType) {
            case 0:
            case 1:
                return null;
            case 2:
                return vietnamese ? "H\u00ecnh \u1ea3nh" : "Photo";
            case 3:
            case 4:
                return vietnamese ? "Nh\u00e3n d\u00e1n" : "Sticker";
            case 6:
            case 19:
                return "Video";
            case 10:
            case 23:
                return vietnamese ? "Tin nh\u1eafn tho\u1ea1i" : "Voice message";
            case 12:
                return vietnamese ? "Li\u00ean k\u1ebft" : "Link";
            case 15:
            case 18:
                return vietnamese ? "T\u1ec7p \u0111\u00ednh k\u00e8m" : "File";
            case 20:
            case 21:
                return vietnamese ? "V\u1ecb tr\u00ed" : "Location";
            case 22:
                return vietnamese ? "Danh thi\u1ebfp" : "Contact card";
            case 25:
            case 26:
                return vietnamese ? "\u1ea2nh GIF" : "GIF";
            case 29:
            case 31:
                return vietnamese ? "Th\u1ebb ph\u01b0\u01a1ng ti\u1ec7n" : "Media card";
            default:
                return msgType > 0 ? (vietnamese ? "\u0110a ph\u01b0\u01a1ng ti\u1ec7n" : "Media") : null;
        }
    }

    /**
     * Captures the original message content via Zalo's local message store right before the incoming
     * recall is suppressed and queues an asynchronous atomic disk save. Never throws.
     */
    public static void recordFromProcessor(
            Object processor, Object targetMessageId, Object eventMessage, int eventType) {
        try {
            Context context = ZaloEnv.appContext(Patch.RECALLED_MESSAGE_VAULT);
            if (context == null || targetMessageId == null) return;
            String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
            if (account == null || account.isEmpty()) return;

            String idKey = buildIdKey(targetMessageId);
            if (idKey.isEmpty()) return;

            Object original = lookupOriginalMessage(processor, targetMessageId);
            String senderField = bakedSenderField();
            String sField = senderField.isEmpty() ? "c" : senderField;
            String convId = readString(targetMessageId, "c");
            String senderId = original != null ? readString(original, sField) : readString(eventMessage, sField);
            if (convId.isEmpty() && original != null) {
                convId = MessageMenuRegistry.extractConvId(original, null);
            }
            String senderName = original != null ? MessageMenuRegistry.extractSenderName(original) : "";
            String text = extractText(original);
            int msgType = original != null ? Math.max(0, MessageMenuRegistry.extractMessageType(original)) : 0;
            long msgTs = original != null ? MessageMenuRegistry.extractTimestamp(original) : 0L;
            long now = System.currentTimeMillis();
            if (msgTs <= 0L) msgTs = now;
            String mediaPath = original != null ? safeTrim(MessageMenuRegistry.extractLocalMediaPath(original)) : "";

            Entry entry = new Entry(
                idKey, msgTs, now, convId, senderId, senderName, "", msgType, text, mediaPath, eventType
            );
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            String acct = account;
            long gen = MUTATION_GENERATION.get();
            WRITER.execute(() -> {
                try {
                    synchronized (LOCK) {
                        if (MUTATION_GENERATION.get() != gen) return;
                        File file = storeFile(app, acct);
                        List<Entry> current = acct.equals(cachedAccount) && cachedEntries != null
                            ? cachedEntries
                            : loadLocked(file);
                        List<Entry> updated = addEntry(current, entry, MAX_ENTRIES);
                        saveLocked(file, updated);
                        cachedAccount = acct;
                        cachedEntries = new ArrayList<>(updated);
                    }
                    ZaxorLog.i(Patch.RECALLED_MESSAGE_VAULT, TAG,
                        "saved recalled entry type=" + msgType + " hasText=" + !text.isEmpty()
                            + " origFound=" + (original != null));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "async save failed", failure);
                }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "recordFromProcessor failed", failure);
        }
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

    /** Removes a single entry by ID from a list (pure helper for unit tests and UI deletion). */
    public static List<Entry> removeEntryById(List<Entry> existing, String id) {
        if (existing == null || existing.isEmpty()) return Collections.emptyList();
        if (id == null || id.isEmpty()) return new ArrayList<>(existing);
        List<Entry> out = new ArrayList<>(existing.size());
        for (Entry item : existing) {
            if (item != null && !id.equals(item.id)) {
                out.add(item);
            }
        }
        return out;
    }

    /** Vietnamese diacritic-insensitive search + category filter ({@code all}, {@code text}, {@code media}). */
    public static List<Entry> filterEntries(List<Entry> entries, String category, String query) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        boolean allCats = category == null || category.isEmpty() || CAT_ALL.equals(category);
        String q = query == null ? "" : query.trim();
        List<Entry> out = new ArrayList<>();
        for (Entry e : entries) {
            if (e == null) continue;
            if (!allCats) {
                if (CAT_MEDIA.equals(category) && !e.isMedia()) continue;
                if (CAT_TEXT.equals(category) && e.isMedia()) continue;
            }
            if (!q.isEmpty()) {
                String haystack = e.senderName + " " + e.convName + " " + e.text + " " + e.senderId;
                if (!SettingsSearch.matches(haystack, q)) continue;
            }
            out.add(e);
        }
        return out;
    }

    public static String toJson(List<Entry> entries, boolean pretty) {
        List<Object> array = new ArrayList<>();
        if (entries != null) {
            for (Entry e : entries) {
                if (e == null) continue;
                Map<String, Object> obj = new LinkedHashMap<>();
                obj.put("id", e.id);
                obj.put("ts", e.timestampMs);
                obj.put("recalledAt", e.recalledAtMs);
                obj.put("convId", e.convId);
                obj.put("senderId", e.senderId);
                obj.put("senderName", e.senderName);
                obj.put("convName", e.convName);
                obj.put("type", e.msgType);
                obj.put("text", e.text);
                obj.put("mediaPath", e.mediaPath);
                obj.put("event", e.eventType);
                array.add(obj);
            }
        }
        return SimpleJson.stringify(array, pretty);
    }

    @SuppressWarnings("unchecked")
    public static List<Entry> fromJson(String json) {
        List<Entry> result = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return result;
        try {
            List<Object> array = SimpleJson.parseArray(json);
            int limit = Math.min(array.size(), MAX_ENTRIES);
            for (int i = 0; i < limit; i++) {
                Object raw = array.get(i);
                if (!(raw instanceof Map)) continue;
                Map<String, Object> obj = (Map<String, Object>) raw;
                String id = strVal(obj.get("id"));
                if (id.isEmpty()) continue;
                long ts = longVal(obj.get("ts"), 0L);
                long recalledAt = longVal(obj.get("recalledAt"), ts);
                result.add(new Entry(
                    id,
                    ts,
                    recalledAt,
                    strVal(obj.get("convId")),
                    strVal(obj.get("senderId")),
                    strVal(obj.get("senderName")),
                    strVal(obj.get("convName")),
                    intVal(obj.get("type"), 0),
                    strVal(obj.get("text")),
                    strVal(obj.get("mediaPath")),
                    intVal(obj.get("event"), 0)
                ));
            }
        } catch (SimpleJson.ParseException ignored) { }
        return result;
    }

    /** Renders a clean human-readable plain-text transcript of the recalled vault for offline export. */
    public static String renderPlainText(List<Entry> entries, boolean vietnamese) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        StringBuilder sb = new StringBuilder(Math.max(256, entries == null ? 256 : entries.size() * 80));
        sb.append(vietnamese ? "=== Zalo X0R — Kho tin nh\u1eafn \u0111\u00e3 thu h\u1ed3i ===\n"
            : "=== Zalo X0R — Recalled Message Vault ===\n");
        sb.append(vietnamese ? "Xu\u1ea5t l\u00fac: " : "Exported: ").append(fmt.format(new Date())).append('\n');
        sb.append(vietnamese ? "T\u1ed5ng s\u1ed1 m\u1ee5c: " : "Entries: ")
            .append(entries == null ? 0 : entries.size()).append("\n\n");
        if (entries != null) {
            for (Entry e : entries) {
                if (e == null) continue;
                String ts = e.timestampMs > 0L ? fmt.format(new Date(e.timestampMs)) : "unknown";
                sb.append('[').append(ts).append("] ")
                    .append(e.displayTitle(vietnamese)).append(": ")
                    .append(e.displayBody(vietnamese)).append('\n');
            }
        }
        return sb.toString();
    }

    public static List<Entry> loadAll(Context context) {
        if (context == null) return Collections.emptyList();
        String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
        if (account == null || account.isEmpty()) account = "default";
        synchronized (LOCK) {
            if (account.equals(cachedAccount) && cachedEntries != null) {
                return new ArrayList<>(cachedEntries);
            }
            List<Entry> loaded = loadLocked(storeFile(context, account));
            cachedAccount = account;
            cachedEntries = new ArrayList<>(loaded);
            return loaded;
        }
    }

    public static int count(Context context) {
        if (context == null) return 0;
        String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
        if (account == null || account.isEmpty()) account = "default";
        synchronized (LOCK) {
            if (account.equals(cachedAccount) && cachedEntries != null) {
                return cachedEntries.size();
            }
            List<Entry> loaded = loadLocked(storeFile(context, account));
            cachedAccount = account;
            cachedEntries = new ArrayList<>(loaded);
            return loaded.size();
        }
    }

    public static void deleteEntry(Context context, String id) {
        if (context == null || id == null || id.isEmpty()) return;
        String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
        if (account == null || account.isEmpty()) account = "default";
        synchronized (LOCK) {
            MUTATION_GENERATION.incrementAndGet();
            File file = storeFile(context, account);
            List<Entry> current = account.equals(cachedAccount) && cachedEntries != null
                ? cachedEntries
                : loadLocked(file);
            List<Entry> updated = removeEntryById(current, id);
            saveLocked(file, updated);
            cachedAccount = account;
            cachedEntries = new ArrayList<>(updated);
        }
    }

    public static void clearAll(Context context) {
        if (context == null) return;
        String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
        if (account == null || account.isEmpty()) account = "default";
        synchronized (LOCK) {
            MUTATION_GENERATION.incrementAndGet();
            File file = storeFile(context, account);
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
            cachedAccount = account;
            cachedEntries = new ArrayList<>();
        }
        ZaxorLog.i(Patch.RECALLED_MESSAGE_VAULT, TAG, "recalled vault cleared");
    }

    /** Exports the local recalled vault to {@code Download/Zaxor/zaxor-recalled-<stamp>.(json|txt)}. */
    public static void exportToDownloads(Context context, boolean asJson, boolean vietnamese, ExportCallback callback) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            String path = null;
            int exported = 0;
            try {
                List<Entry> entries = loadAll(app);
                exported = entries.size();
                String content = asJson ? toJson(entries, true) : renderPlainText(entries, vietnamese);
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                String ext = asJson ? "json" : "txt";
                String mime = asJson ? "application/json" : "text/plain";
                String fileName = "zaxor-recalled-" + stamp + "." + ext;
                path = writeDownloadFile(app, fileName, mime, content.getBytes(StandardCharsets.UTF_8));
                ZaxorLog.i(Patch.RECALLED_MESSAGE_VAULT, TAG, "exported " + exported + " recalled entries to " + path);
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.e(Patch.RECALLED_MESSAGE_VAULT, TAG, "export failed", failure);
            }
            String outPath = path;
            int outCount = exported;
            main.post(() -> {
                if (callback != null) callback.done(outPath, outCount);
            });
        }, "ZaxorRecalledExport");
        worker.setDaemon(true);
        worker.start();
    }

    private static Object lookupOriginalMessage(Object processor, Object targetMessageId) {
        if (processor == null || targetMessageId == null) return null;
        try {
            String repoFieldName = bakedRepoField();
            String lookupMethodName = bakedRepoLookupMethod();
            if (repoFieldName.isEmpty() || lookupMethodName.isEmpty()) return null;
            Object repo = ZaloReflectCache.readField(processor, repoFieldName);
            if (repo == null) return null;
            Method lookup = ZaloReflectCache.findMethod(repo.getClass(), lookupMethodName, targetMessageId.getClass());
            if (lookup == null) return null;
            return lookup.invoke(repo, targetMessageId);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "original message lookup unavailable", failure);
            return null;
        }
    }

    private static String extractText(Object message) {
        if (message == null) return "";
        String field = bakedTextField();
        if (!field.isEmpty()) {
            String body = readString(message, field);
            if (!body.isEmpty()) return body;
        }
        String viaMenu = MessageMenuRegistry.extractText(message);
        if (viaMenu != null && !viaMenu.trim().isEmpty()) return viaMenu.trim();
        return "";
    }

    private static String buildIdKey(Object messageId) {
        String owner = readString(messageId, "c");
        String globalId = readString(messageId, "b");
        String clientId = readString(messageId, "a");
        if (owner.isEmpty()) return "";
        if (!globalId.isEmpty() && !"0".equals(globalId)) {
            return owner + ":g:" + globalId;
        }
        if (!clientId.isEmpty() && !"0".equals(clientId)) {
            return owner + ":c:" + clientId;
        }
        return "";
    }

    private static String writeDownloadFile(Context context, String name, String mime, byte[] bytes) throws IOException {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, name);
            values.put(MediaStore.Downloads.MIME_TYPE, mime);
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + EXPORT_FOLDER);
            values.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("MediaStore insert failed");
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) throw new IOException("no output stream");
                out.write(bytes);
                out.flush();
            } catch (IOException | RuntimeException failure) {
                resolver.delete(uri, null, null);
                throw failure;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Downloads.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
            return "Download/" + EXPORT_FOLDER + "/" + name;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), EXPORT_FOLDER);
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Cannot create Downloads/Zaxor");
        File file = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
            out.flush();
        }
        return file.getAbsolutePath();
    }

    private static File storeFile(Context context, String account) {
        return new File(context.getFilesDir(), "zaxor_recalled_vault_" + sha256Short(account) + ".json");
    }

    private static List<Entry> loadLocked(File file) {
        if (file == null || !file.isFile()) return new ArrayList<>();
        if (file.length() > MAX_FILE_BYTES) {
            ZaxorLog.w(Patch.RECALLED_MESSAGE_VAULT, TAG, "vault file exceeded byte cap: " + file.length());
            return new ArrayList<>();
        }
        try (FileInputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = in.read(buf)) >= 0) {
                total += n;
                if (total > MAX_FILE_BYTES) return new ArrayList<>();
                out.write(buf, 0, n);
            }
            return fromJson(new String(out.toByteArray(), StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "vault load failed", failure);
            return new ArrayList<>();
        }
    }

    private static void saveLocked(File file, List<Entry> entries) {
        File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
        try {
            byte[] bytes = toJson(entries, false).getBytes(StandardCharsets.UTF_8);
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
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "vault save failed", failure);
        }
    }

    private static String readString(Object target, String fieldName) {
        if (target == null || fieldName == null || fieldName.isEmpty()) return "";
        Object val = ZaloReflectCache.readField(target, fieldName);
        return val instanceof String ? safeTrim((String) val) : "";
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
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

    private static String truncate(String text, int maxLen) {
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 1) + "\u2026";
    }

    private static String sha256Short(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8));
            String encoded = Base64.encodeToString(digest, Base64.NO_WRAP | Base64.URL_SAFE | Base64.NO_PADDING);
            return encoded.length() > 24 ? encoded.substring(0, 24) : encoded;
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
