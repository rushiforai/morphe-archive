/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.app.Notification;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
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
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Opt-in bounded local vault of Zalo notifications (max {@value #MAX_ENTRIES} per account).
 * Stored strictly on-device inside app-private files; never uploaded or included in settings backup.
 */
public final class NotificationHistory {
    private NotificationHistory() { }

    private static final String TAG = "NotificationHistory";
    private static final String FOLDER = "Zaxor";
    public static final int MAX_ENTRIES = 500;
    public static final long DEDUP_WINDOW_MS = 15_000L;
    private static final int MAX_TEXT_LENGTH = 1500;
    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_FILE_BYTES = 2 * 1024 * 1024;

    public static final String CAT_ALL = "all";
    public static final String CAT_MESSAGE = "message";
    public static final String CAT_CALL = "call";
    public static final String CAT_OTHER = "other";

    private static final Object LOCK = new Object();
    private static final AtomicLong CLEAR_GENERATION = new AtomicLong(0L);
    private static String cachedAccount;
    private static List<Entry> cachedEntries;
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-notif-history");
        t.setDaemon(true);
        return t;
    });

    public static final class Entry {
        public final long id;
        public final long timestampMs;
        public final int notificationId;
        public final String title;
        public final String text;
        public final String subText;
        public final String type;
        public final String subType;
        public final String channelId;
        public final String category;

        public Entry(long id, long timestampMs, int notificationId, String title, String text,
                String subText, String type, String subType, String channelId, String category) {
            this.id = id;
            this.timestampMs = timestampMs;
            this.notificationId = notificationId;
            this.title = truncate(safeTrim(title), MAX_TITLE_LENGTH);
            this.text = truncate(safeTrim(text), MAX_TEXT_LENGTH);
            this.subText = truncate(safeTrim(subText), MAX_TITLE_LENGTH);
            this.type = safeTrim(type);
            this.subType = safeTrim(subType);
            this.channelId = safeTrim(channelId);
            this.category = normalizeCategory(category, this.type, this.channelId);
        }

        public String displayTitle(boolean vietnamese) {
            if (!title.isEmpty()) return title;
            if (!subText.isEmpty()) return subText;
            return vietnamese ? "Thông báo Zalo" : "Zalo notification";
        }

        public String displayBody(boolean vietnamese) {
            if (!text.isEmpty()) return text;
            if (!subText.isEmpty()) return subText;
            return vietnamese ? "(Không có nội dung)" : "(No content)";
        }
    }

    public interface ExportCallback {
        void done(String displayPath, int exportedCount);
    }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.NOTIFICATION_HISTORY, false);
    }

    /** Classifies a Zalo notification into {@code message}, {@code call}, or {@code other}. */
    public static String classifyCategory(String type, String channelId) {
        String t = type == null ? "" : type.toLowerCase(Locale.ROOT);
        String c = channelId == null ? "" : channelId.toLowerCase(Locale.ROOT);
        if (t.contains("call") || c.contains("call") || c.contains("ring")) {
            return CAT_CALL;
        }
        if (t.startsWith("chat_") || t.equals("hidden") || t.equals("group_reaction")
                || t.equals("message_error") || t.contains("stranger") || t.contains("message")
                || c.contains("msg") || c.contains("chat")) {
            return CAT_MESSAGE;
        }
        return CAT_OTHER;
    }

    private static String normalizeCategory(String category, String type, String channelId) {
        if (CAT_MESSAGE.equals(category) || CAT_CALL.equals(category) || CAT_OTHER.equals(category)) {
            return category;
        }
        return classifyCategory(type, channelId);
    }

    /** Baked at patch time with {@code Lmyu}'s authoritative CID getter method name (e.g. {@code Q}). */
    private static String bakedCidGetter() {
        return "";
    }

    private static String extractCidFromModel(Object model) {
        return NotificationPrivacyShield.extractCidViaGetter(model, bakedCidGetter());
    }

    /** Hooked at entry of Zalo's central notification poster before {@code NotificationManager.notify}. */
    public static void record(int notificationId, Notification notification) {
        record(notificationId, notification, null);
    }

    public static void record(int notificationId, Notification notification, Object notifModel) {
        try {
            if (notification == null) return;
            // Skip ongoing foreground service / progress notifications so the vault stays clean.
            if ((notification.flags & Notification.FLAG_ONGOING_EVENT) != 0) return;
            Context context = ZaloEnv.appContext(Patch.NOTIFICATION_HISTORY);
            if (context == null || !isEnabled(context)) return;

            Bundle extras = notification.extras;
            String title = firstNonEmpty(
                charSeqExtra(extras, Notification.EXTRA_TITLE),
                charSeqExtra(extras, Notification.EXTRA_CONVERSATION_TITLE));
            String text = firstNonEmpty(
                charSeqExtra(extras, Notification.EXTRA_BIG_TEXT),
                charSeqExtra(extras, Notification.EXTRA_TEXT),
                notification.tickerText == null ? "" : notification.tickerText.toString());
            String subText = charSeqExtra(extras, Notification.EXTRA_SUB_TEXT);
            if (title.isEmpty() && text.isEmpty()) return;

            String type = extras == null ? "" : safeTrim(extras.getString("EXTRA_KEY_TYPE"));
            String subType = extras == null ? "" : safeTrim(extras.getString("EXTRA_KEY_SUB_TYPE"));
            String modelCid = safeTrim(extractCidFromModel(notifModel));
            boolean lockedChat = (!modelCid.isEmpty()
                    && app.zaxor.extension.zalo.passcode.BiometricLock.shouldRedactNotificationForChat(context, modelCid))
                || NotificationPrivacyShield.isLockedChatNotificationExtras(context, notification);
            if (lockedChat) {
                boolean vi = ZaloEnv.isVietnamese(Patch.NOTIFICATION_HISTORY, context);
                title = "Zalo";
                text = vi ? "Tin nhắn mới (hội thoại đã khóa)" : "New message (locked chat)";
                subText = "";
                subType = "";
            }
            String channelId = Build.VERSION.SDK_INT >= 26 ? safeTrim(notification.getChannelId()) : "";
            long now = System.currentTimeMillis();
            String category = classifyCategory(type, channelId);
            String account = ZaloEnv.currentAccount(Patch.NOTIFICATION_HISTORY);
            if (account == null || account.isEmpty()) account = "default";

            Entry entry = new Entry(now, now, notificationId, title, text, subText, type, subType, channelId, category);
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            String acct = account;
            long generation = CLEAR_GENERATION.get();
            WRITER.execute(() -> {
                try {
                    synchronized (LOCK) {
                        if (CLEAR_GENERATION.get() != generation) return;
                        File file = storeFile(app, acct);
                        List<Entry> current = acct.equals(cachedAccount) && cachedEntries != null
                            ? cachedEntries
                            : loadLocked(file);
                        List<Entry> updated = addEntry(current, entry, MAX_ENTRIES, DEDUP_WINDOW_MS);
                        saveLocked(file, updated);
                        cachedAccount = acct;
                        cachedEntries = new ArrayList<>(updated);
                    }
                    ZaxorLog.i(Patch.NOTIFICATION_HISTORY, TAG,
                        "recorded notif cat=" + category + " type=" + type + " id=" + notificationId);
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.NOTIFICATION_HISTORY, TAG, "async save failed", failure);
                }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.NOTIFICATION_HISTORY, TAG, "record failed", failure);
        }
    }

    /** Prepends {@code entry}, collapsing duplicate (title, text, type, subType) within {@code dedupWindowMs}. */
    public static List<Entry> addEntry(List<Entry> existing, Entry entry, int maxEntries, long dedupWindowMs) {
        int cap = Math.max(1, maxEntries);
        List<Entry> next = new ArrayList<>(cap);
        if (entry != null && (!entry.title.isEmpty() || !entry.text.isEmpty())) {
            next.add(entry);
        }
        if (existing != null) {
            for (int i = 0; i < existing.size(); i++) {
                Entry item = existing.get(i);
                if (item == null) continue;
                if (i == 0 && entry != null && isDuplicate(entry, item, dedupWindowMs)) {
                    continue;
                }
                if (next.size() >= cap) break;
                next.add(item);
            }
        }
        return next;
    }

    private static boolean isDuplicate(Entry newer, Entry older, long windowMs) {
        long delta = Math.abs(newer.timestampMs - older.timestampMs);
        return delta <= windowMs
            && newer.title.equals(older.title)
            && newer.text.equals(older.text)
            && newer.type.equals(older.type)
            && newer.subType.equals(older.subType);
    }

    /** Accent-insensitive search + category filter for the UI and unit tests. */
    public static List<Entry> filterEntries(List<Entry> entries, String category, String query) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        boolean allCats = category == null || category.isEmpty() || CAT_ALL.equals(category);
        String trimmedQuery = query == null ? "" : query.trim();
        List<Entry> out = new ArrayList<>();
        for (Entry e : entries) {
            if (e == null) continue;
            if (!allCats && !category.equals(e.category)) continue;
            if (!trimmedQuery.isEmpty()) {
                String haystack = e.title + " " + e.text + " " + e.subText + " " + e.type;
                if (!SettingsSearch.matches(haystack, trimmedQuery)) continue;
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
                obj.put("nid", e.notificationId);
                obj.put("title", e.title);
                obj.put("text", e.text);
                obj.put("subText", e.subText);
                obj.put("type", e.type);
                obj.put("subType", e.subType);
                obj.put("channelId", e.channelId);
                obj.put("category", e.category);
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
                String title = strVal(obj.get("title"));
                String text = strVal(obj.get("text"));
                if (title.isEmpty() && text.isEmpty()) continue;
                result.add(new Entry(
                    longVal(obj.get("id"), 0L),
                    longVal(obj.get("ts"), 0L),
                    intVal(obj.get("nid"), 0),
                    title,
                    text,
                    strVal(obj.get("subText")),
                    strVal(obj.get("type")),
                    strVal(obj.get("subType")),
                    strVal(obj.get("channelId")),
                    strVal(obj.get("category"))
                ));
            }
        } catch (SimpleJson.ParseException ignored) { }
        return result;
    }

    public static List<Entry> loadAll(Context context) {
        if (context == null) return Collections.emptyList();
        String account = ZaloEnv.currentAccount(Patch.NOTIFICATION_HISTORY);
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
        String account = ZaloEnv.currentAccount(Patch.NOTIFICATION_HISTORY);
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

    public static void clearAll(Context context) {
        if (context == null) return;
        String account = ZaloEnv.currentAccount(Patch.NOTIFICATION_HISTORY);
        if (account == null || account.isEmpty()) account = "default";
        synchronized (LOCK) {
            CLEAR_GENERATION.incrementAndGet();
            File file = storeFile(context, account);
            if (file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
            cachedAccount = account;
            cachedEntries = new ArrayList<>();
        }
        ZaxorLog.i(Patch.NOTIFICATION_HISTORY, TAG, "notification history cleared");
    }

    /** Exports the local notification vault to {@code Download/Zaxor/zaxor-notifications-<stamp>.json}. */
    public static void exportToDownloads(Context context, ExportCallback callback) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            String path = null;
            int count = 0;
            try {
                List<Entry> entries = loadAll(app);
                count = entries.size();
                String json = toJson(entries, true);
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                String fileName = "zaxor-notifications-" + stamp + ".json";
                path = writeDownloadFile(app, fileName, json.getBytes(StandardCharsets.UTF_8));
                ZaxorLog.i(Patch.NOTIFICATION_HISTORY, TAG, "exported " + count + " notifications to " + path);
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.e(Patch.NOTIFICATION_HISTORY, TAG, "notification export failed", failure);
            }
            String outPath = path;
            int outCount = count;
            main.post(() -> {
                if (callback != null) callback.done(outPath, outCount);
            });
        }, "ZaxorNotifExport");
        worker.setDaemon(true);
        worker.start();
    }

    private static String writeDownloadFile(Context context, String name, byte[] bytes) throws IOException {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, name);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/json");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER);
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
            return "Download/" + FOLDER + "/" + name;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), FOLDER);
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Cannot create Downloads/Zaxor");
        File file = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
            out.flush();
        }
        return file.getAbsolutePath();
    }

    private static File storeFile(Context context, String account) {
        return new File(context.getFilesDir(), "zaxor_notif_history_" + sha256Short(account) + ".json");
    }

    private static List<Entry> loadLocked(File file) {
        if (file == null || !file.isFile()) return new ArrayList<>();
        if (file.length() > MAX_FILE_BYTES) {
            ZaxorLog.w(Patch.NOTIFICATION_HISTORY, TAG, "history file exceeded byte cap: " + file.length());
            return new ArrayList<>();
        }
        try (FileInputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = in.read(buf)) >= 0) {
                total += n;
                if (total > MAX_FILE_BYTES) {
                    ZaxorLog.w(Patch.NOTIFICATION_HISTORY, TAG, "history stream exceeded byte cap");
                    return new ArrayList<>();
                }
                out.write(buf, 0, n);
            }
            return fromJson(new String(out.toByteArray(), StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.NOTIFICATION_HISTORY, TAG, "history load failed", failure);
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
            ZaxorLog.swallowedOnce(Patch.NOTIFICATION_HISTORY, TAG, "history save failed", failure);
        }
    }

    private static String charSeqExtra(Bundle extras, String key) {
        if (extras == null) return "";
        CharSequence cs = extras.getCharSequence(key);
        return cs == null ? "" : safeTrim(cs.toString());
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.isEmpty()) return v;
        }
        return "";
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
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            String encoded = Base64.encodeToString(digest, Base64.NO_WRAP | Base64.URL_SAFE | Base64.NO_PADDING);
            return encoded.length() > 24 ? encoded.substring(0, 24) : encoded;
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
