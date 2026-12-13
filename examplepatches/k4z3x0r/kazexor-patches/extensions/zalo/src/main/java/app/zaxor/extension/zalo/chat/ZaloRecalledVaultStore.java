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
import java.util.Comparator;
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
    public static final String MEDIA_DIR_NAME = "zaxor_recalled_media";
    public static final int MAX_ENTRIES = 500;
    private static final int MAX_TEXT_LENGTH = 2000;
    private static final int MAX_FILE_BYTES = 2 * 1024 * 1024;
    public static final long MAX_SINGLE_MEDIA_BYTES = 8L * 1024L * 1024L;
    public static final long MAX_TOTAL_MEDIA_BYTES = 80L * 1024L * 1024L;

    public static final String CAT_ALL = "all";
    public static final String CAT_TEXT = "text";
    public static final String CAT_MEDIA = "media";
    public static final String CAT_PHOTO_VIDEO = "photo_video";
    public static final String CAT_VOICE = "voice";
    public static final String CAT_STICKER_FILE = "sticker_file";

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
        public final String archivedMediaPath;
        public final int eventType;

        public Entry(String id, long timestampMs, long recalledAtMs, String convId, String senderId,
                String senderName, String convName, int msgType, String text, String mediaPath, int eventType) {
            this(id, timestampMs, recalledAtMs, convId, senderId, senderName, convName,
                msgType, text, mediaPath, "", eventType);
        }

        public Entry(String id, long timestampMs, long recalledAtMs, String convId, String senderId,
                String senderName, String convName, int msgType, String text, String mediaPath,
                String archivedMediaPath, int eventType) {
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
            this.archivedMediaPath = truncate(safeTrim(archivedMediaPath), 512);
            this.eventType = eventType;
        }

        public boolean isMedia() {
            return msgType > 1 || !mediaPath.isEmpty() || !archivedMediaPath.isEmpty();
        }

        public String mediaKind() {
            return mediaKindOf(msgType, !archivedMediaPath.isEmpty() ? archivedMediaPath : mediaPath);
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

    /** Classifies a recalled message into {@code text}, {@code photo_video}, {@code voice}, or {@code sticker_file}. */
    public static String mediaKindOf(int msgType, String path) {
        String lower = path == null ? "" : path.trim().toLowerCase(Locale.ROOT);
        if (msgType == 10 || msgType == 23
                || lower.endsWith(".m4a") || lower.endsWith(".aac") || lower.endsWith(".ogg")
                || lower.endsWith(".opus") || lower.endsWith(".mp3") || lower.endsWith(".wav")
                || lower.endsWith(".amr")) {
            return CAT_VOICE;
        }
        if (msgType == 2 || msgType == 6 || msgType == 19 || msgType == 25 || msgType == 26
                || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")
                || lower.endsWith(".webp") || lower.endsWith(".gif") || lower.endsWith(".mp4")
                || lower.endsWith(".mkv") || lower.endsWith(".mov")) {
            return CAT_PHOTO_VIDEO;
        }
        if (msgType == 3 || msgType == 4 || msgType == 15 || msgType == 18
                || msgType == 29 || msgType == 31 || msgType > 1 || !lower.isEmpty()) {
            return CAT_STICKER_FILE;
        }
        return CAT_TEXT;
    }

    /** True when the recalled entry represents a previewable image, GIF, or static/webp sticker. */
    public static boolean isImageLike(Entry entry) {
        if (entry == null) return false;
        String p = (!entry.archivedMediaPath.isEmpty() ? entry.archivedMediaPath : entry.mediaPath)
            .toLowerCase(Locale.ROOT);
        if (p.endsWith(".jpg") || p.endsWith(".jpeg") || p.endsWith(".png")
                || p.endsWith(".webp") || p.endsWith(".gif")) {
            return true;
        }
        return entry.msgType == 2 || entry.msgType == 3 || entry.msgType == 4
            || entry.msgType == 25 || entry.msgType == 26;
    }

    /** True when the recalled entry represents a playable voice message or audio clip. */
    public static boolean isVoiceLike(Entry entry) {
        return entry != null && CAT_VOICE.equals(entry.mediaKind());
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
            boolean archiveMedia = ZaloRecalledMessageKeeper.isMediaArchiveEnabled(context);

            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            String acct = account;
            long gen = MUTATION_GENERATION.get();
            final String fConvId = convId;
            final String fSenderId = senderId;
            final String fSenderName = senderName;
            final String fText = text;
            final int fMsgType = msgType;
            final long fMsgTs = msgTs;
            final String fMediaPath = mediaPath;
            WRITER.execute(() -> {
                try {
                    String archivedPath = "";
                    if (archiveMedia && !fMediaPath.isEmpty()) {
                        archivedPath = archiveLocalMedia(app, idKey, fMediaPath, fMsgType);
                    }
                    Entry entry = new Entry(
                        idKey, fMsgTs, now, fConvId, fSenderId, fSenderName, "",
                        fMsgType, fText, fMediaPath, archivedPath, eventType
                    );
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
                        "saved recalled entry type=" + fMsgType + " hasText=" + !fText.isEmpty()
                            + " archivedMedia=" + !archivedPath.isEmpty() + " origFound=" + (original != null));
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

    /** Vietnamese diacritic-insensitive search + category filter ({@code all}, {@code text}, {@code media}, {@code photo_video}, {@code voice}, {@code sticker_file}). */
    public static List<Entry> filterEntries(List<Entry> entries, String category, String query) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        boolean allCats = category == null || category.isEmpty() || CAT_ALL.equals(category);
        String q = query == null ? "" : query.trim();
        List<Entry> out = new ArrayList<>();
        for (Entry e : entries) {
            if (e == null) continue;
            if (!allCats) {
                if (CAT_MEDIA.equals(category)) {
                    if (!e.isMedia()) continue;
                } else if (CAT_TEXT.equals(category)) {
                    if (e.isMedia()) continue;
                } else if (!category.equals(e.mediaKind())) {
                    continue;
                }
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
                if (!e.archivedMediaPath.isEmpty()) {
                    obj.put("archivedMedia", e.archivedMediaPath);
                }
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
                    strVal(obj.get("archivedMedia")),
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
        sb.append(vietnamese ? "=== Zalo Aurora — Kho tin nh\u1eafn \u0111\u00e3 thu h\u1ed3i ===\n"
            : "=== Zalo Aurora — Recalled Message Vault ===\n");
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

    public static void invalidateCache() {
        synchronized (LOCK) {
            MUTATION_GENERATION.incrementAndGet();
            cachedAccount = null;
            cachedEntries = null;
        }
    }

    public static void deleteEntry(Context context, String id) {
        if (context == null || id == null || id.isEmpty()) return;
        String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
        if (account == null || account.isEmpty()) account = "default";
        List<String> mediaToPurge = new ArrayList<>();
        synchronized (LOCK) {
            MUTATION_GENERATION.incrementAndGet();
            File file = storeFile(context, account);
            List<Entry> current = account.equals(cachedAccount) && cachedEntries != null
                ? cachedEntries
                : loadLocked(file);
            for (Entry item : current) {
                if (item != null && id.equals(item.id) && !item.archivedMediaPath.isEmpty()) {
                    mediaToPurge.add(item.archivedMediaPath);
                }
            }
            List<Entry> updated = removeEntryById(current, id);
            saveLocked(file, updated);
            cachedAccount = account;
            cachedEntries = new ArrayList<>(updated);
        }
        for (String path : mediaToPurge) {
            deleteConfinedMedia(context, new File(path));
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
        purgeArchivedMediaDir(context);
        ZaxorLog.i(Patch.RECALLED_MESSAGE_VAULT, TAG, "recalled vault cleared");
    }

    // ==================== Confined Local Media Archiver ====================

    public static File mediaDir(Context context) {
        if (context == null || context.getFilesDir() == null) return null;
        return new File(context.getFilesDir(), MEDIA_DIR_NAME);
    }

    /** Returns the readable archived media file (confined to {@code zaxor_recalled_media}) or readable original path. */
    public static File resolveLocalMediaFile(Context context, Entry entry) {
        if (entry == null) return null;
        if (!entry.archivedMediaPath.isEmpty()) {
            File archived = new File(entry.archivedMediaPath);
            if (isConfinedArchivedMedia(context, archived) && archived.isFile() && archived.canRead() && archived.length() > 0L) {
                return archived;
            }
        }
        if (!entry.mediaPath.isEmpty()) {
            File orig = new File(entry.mediaPath);
            if (orig.isFile() && orig.canRead() && orig.length() > 0L) {
                return orig;
            }
        }
        return null;
    }

    /** Verifies {@code candidate} is a direct non-symlink child of {@code filesDir/zaxor_recalled_media}. */
    public static boolean isConfinedArchivedMedia(Context context, File candidate) {
        return isConfinedArchivedMediaInDir(mediaDir(context), candidate);
    }

    static boolean isConfinedArchivedMediaInDir(File dir, File candidate) {
        if (dir == null || candidate == null || !dir.isDirectory()) return false;
        try {
            File canonDir = dir.getCanonicalFile();
            File canonFile = candidate.getCanonicalFile();
            File canonParent = canonFile.getParentFile();
            if (canonParent == null || !canonParent.equals(canonDir)) return false;
            File expectedLogical = new File(canonDir, candidate.getName());
            return expectedLogical.getCanonicalFile().equals(expectedLogical)
                && canonFile.getName().equals(candidate.getName());
        } catch (IOException ignored) {
            return false;
        }
    }

    private static String archiveLocalMedia(Context app, String entryId, String sourcePath, int msgType) {
        if (app == null || sourcePath == null || sourcePath.isEmpty()) return "";
        File dir = mediaDir(app);
        if (dir == null) return "";
        File archived = archiveMediaFileIntoDir(dir, entryId, new File(sourcePath), msgType,
            MAX_SINGLE_MEDIA_BYTES, MAX_TOTAL_MEDIA_BYTES);
        return archived != null ? archived.getAbsolutePath() : "";
    }

    /**
     * Copies a readable local media file (<= {@code maxSingleBytes}) into {@code mediaDir} with atomic
     * temp-rename and enforces an oldest-first LRU total byte cap ({@code maxTotalBytes}). Pure JVM testable.
     */
    static File archiveMediaFileIntoDir(
            File mediaDir,
            String entryId,
            File sourceFile,
            int msgType,
            long maxSingleBytes,
            long maxTotalBytes
    ) {
        if (mediaDir == null || sourceFile == null || !sourceFile.isFile() || !sourceFile.canRead()) return null;
        long len = sourceFile.length();
        if (len <= 0L || len > maxSingleBytes) return null;
        if (!mediaDir.isDirectory() && !mediaDir.mkdirs()) return null;
        try {
            if (!sourceFile.getAbsoluteFile().getCanonicalPath().equals(sourceFile.getAbsoluteFile().getPath())
                    && sourceFile.getParentFile() != null
                    && !sourceFile.getCanonicalFile().getName().equals(sourceFile.getName())) {
                return null;
            }
            String ext = safeMediaExtension(sourceFile.getName(), msgType);
            String targetName = "rec_" + sha256Short(entryId + "|" + sourceFile.getName()) + "." + ext;
            File target = new File(mediaDir, targetName);
            File tmp = new File(mediaDir, targetName + ".tmp");
            long copied = 0L;
            try (FileInputStream in = new FileInputStream(sourceFile);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[16 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) {
                    copied += n;
                    if (copied > maxSingleBytes) {
                        //noinspection ResultOfMethodCallIgnored
                        tmp.delete();
                        return null;
                    }
                    out.write(buf, 0, n);
                }
                out.flush();
            }
            if (!tmp.renameTo(target)) {
                //noinspection ResultOfMethodCallIgnored
                target.delete();
                if (!tmp.renameTo(target)) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                    return null;
                }
            }
            evictMediaCacheToCap(mediaDir, maxTotalBytes, target);
            return target;
        } catch (IOException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "archive media failed", failure);
            return null;
        }
    }

    /** Enforces the total byte ceiling inside {@code mediaDir} by deleting oldest files first (preserving {@code keep}). */
    static int evictMediaCacheToCap(File mediaDir, long maxTotalBytes, File keep) {
        if (mediaDir == null || !mediaDir.isDirectory()) return 0;
        File[] files = mediaDir.listFiles();
        if (files == null || files.length == 0) return 0;
        long total = 0L;
        List<File> candidates = new ArrayList<>();
        for (File f : files) {
            if (!f.isFile()) continue;
            total += f.length();
            if (keep == null || !f.equals(keep)) {
                candidates.add(f);
            }
        }
        if (total <= maxTotalBytes) return 0;
        candidates.sort(Comparator.comparingLong(File::lastModified));
        int evicted = 0;
        for (File f : candidates) {
            if (total <= maxTotalBytes) break;
            long sz = f.length();
            if (f.delete()) {
                total -= sz;
                evicted++;
            }
        }
        return evicted;
    }

    static String safeMediaExtension(String fileName, int msgType) {
        if (fileName != null) {
            int dot = fileName.lastIndexOf('.');
            if (dot > 0 && dot + 1 < fileName.length()) {
                String ext = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
                if (ext.matches("jpg|jpeg|png|webp|gif|m4a|aac|ogg|opus|mp3|wav|amr|mp4|pdf|txt|zip")) {
                    return ext;
                }
            }
        }
        if (msgType == 2) return "jpg";
        if (msgType == 3 || msgType == 4) return "webp";
        if (msgType == 25 || msgType == 26) return "gif";
        if (msgType == 10 || msgType == 23) return "m4a";
        if (msgType == 6 || msgType == 19) return "mp4";
        return "bin";
    }

    private static String mimeForExtension(String ext) {
        String e = ext == null ? "" : ext.toLowerCase(Locale.ROOT);
        if ("jpg".equals(e) || "jpeg".equals(e)) return "image/jpeg";
        if ("png".equals(e)) return "image/png";
        if ("webp".equals(e)) return "image/webp";
        if ("gif".equals(e)) return "image/gif";
        if ("m4a".equals(e) || "aac".equals(e)) return "audio/mp4";
        if ("ogg".equals(e) || "opus".equals(e)) return "audio/ogg";
        if ("mp3".equals(e)) return "audio/mpeg";
        if ("wav".equals(e)) return "audio/x-wav";
        if ("mp4".equals(e)) return "video/mp4";
        if ("pdf".equals(e)) return "application/pdf";
        return "application/octet-stream";
    }

    private static void deleteConfinedMedia(Context context, File file) {
        if (isConfinedArchivedMedia(context, file)) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static void purgeArchivedMediaDir(Context context) {
        File dir = mediaDir(context);
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (isConfinedArchivedMediaInDir(dir, f)) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    /** Copies a recalled entry's surviving media file into {@code Download/Zaxor/zaxor-recalled-media-*}. */
    public static void saveMediaToDownloads(Context context, Entry entry, ExportCallback callback) {
        if (context == null || entry == null) {
            if (callback != null) callback.done(null, 0);
            return;
        }
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            String savedPath = null;
            try {
                File src = resolveLocalMediaFile(app, entry);
                if (src != null && src.isFile() && src.length() > 0L && src.length() <= MAX_SINGLE_MEDIA_BYTES) {
                    byte[] bytes;
                    try (FileInputStream in = new FileInputStream(src)) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream((int) src.length());
                        byte[] buf = new byte[16 * 1024];
                        int n;
                        while ((n = in.read(buf)) > 0) baos.write(buf, 0, n);
                        bytes = baos.toByteArray();
                    }
                    String ext = safeMediaExtension(src.getName(), entry.msgType);
                    String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                    String fileName = "zaxor-recalled-media-" + stamp + "." + ext;
                    savedPath = writeDownloadFile(app, fileName, mimeForExtension(ext), bytes);
                }
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.w(Patch.RECALLED_MESSAGE_VAULT, TAG, "save recalled media failed", failure);
            }
            String out = savedPath;
            main.post(() -> {
                if (callback != null) callback.done(out, out != null ? 1 : 0);
            });
        }, "ZaxorRecalledMediaExport");
        worker.setDaemon(true);
        worker.start();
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
            String encoded = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
            return encoded.length() > 24 ? encoded.substring(0, 24) : encoded;
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
