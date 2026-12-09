// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketUnsentStore.java
// Java / Android API 26+ / Thread-safe atomic JSON vault for persistent 1-on-1 DM anti-unsend + TTL pruning

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Persists kept 1-on-1 DM unsent messages (and rolling incoming friend message snapshots in
 * {@code Full vault} mode) in app-private storage ({@code files/locket_patches_unsent_dm.json})
 * with configurable TTL auto-deletion and bounded per-chat / global caps.
 *
 * <p>Stored message bodies always keep their clean unbadged text so toggling
 * {@link LocketPatchOption#ANTI_UNSEND_SHOW_BADGE} applies retroactively across restarts.
 */
@SuppressWarnings("unused")
public final class LocketUnsentStore {

    public static final int MODE_MEMORY = 0;
    public static final int MODE_LIVE_UNSENT = 1;
    public static final int MODE_VAULT = 2;

    static final int MAX_PER_CONVERSATION = 60;
    static final int MAX_TOTAL_ENTRIES = 500;
    static final long DEFAULT_ROLLING_WINDOW_MS = 7L * 24L * 3_600_000L;
    private static final long MAX_STORE_FILE_BYTES = 8L * 1024L * 1024L;
    private static final String FILE_NAME = "locket_patches_unsent_dm.json";
    private static final String BADGE_PREFIX = "[unsent] ";

    private static final Object LOCK = new Object();
    private static final Object IO_LOCK = new Object();
    private static final AtomicLong PERSIST_GEN = new AtomicLong(0L);
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketUnsentStoreIO");
        t.setDaemon(true);
        return t;
    });

    private static volatile File storeDir;
    private static boolean loaded;
    private static final Map<String, List<Entry>> CONVERSATIONS = new LinkedHashMap<>();

    private LocketUnsentStore() {
    }

    public static final class Stats {
        public final int unsentCount;
        public final int cachedCount;
        public final int convCount;
        public final long fileBytes;

        Stats(int unsentCount, int cachedCount, int convCount, long fileBytes) {
            this.unsentCount = unsentCount;
            this.cachedCount = cachedCount;
            this.convCount = convCount;
            this.fileBytes = fileBytes;
        }
    }

    private static final class Entry {
        String uid;
        JSONObject message;
        boolean unsent;
        long timestampMs;
        long createdAtMs;

        Entry(String uid, JSONObject message, boolean unsent, long timestampMs, long createdAtMs) {
            this.uid = uid;
            this.message = message;
            this.unsent = unsent;
            this.timestampMs = timestampMs;
            this.createdAtMs = createdAtMs;
        }
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        File dir = context.getFilesDir();
        if (dir != null) {
            initDir(dir);
        }
    }

    /** Package-private hook for deterministic JVM unit tests. */
    static void initDir(File dir) {
        synchronized (LOCK) {
            if (dir != null && !dir.equals(storeDir)) {
                storeDir = dir;
                loaded = false;
                CONVERSATIONS.clear();
            }
        }
    }

    public static int parseModeCode(String raw) {
        if ("memory".equals(raw)) {
            return MODE_MEMORY;
        }
        if ("live_unsent".equals(raw)) {
            return MODE_LIVE_UNSENT;
        }
        return MODE_VAULT;
    }

    public static long hoursToRetentionMs(int hours) {
        if (hours <= 0) {
            return 0L;
        }
        return (long) hours * 3_600_000L;
    }

    /**
     * Loads and prunes the vault synchronously for {@code RNFBConfigModule.getConstants()},
     * returning a compact JSON string consumed once by Hermes on startup.
     */
    public static String buildStartupSnapshotJson() {
        int mode = parseModeCode(LocketPatchesSettings.getOptionString(LocketPatchOption.ANTI_UNSEND_MODE));
        long retentionMs = hoursToRetentionMs(
                LocketPatchesSettings.getOptionInt(LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS)
        );
        return buildStartupSnapshotJson(System.currentTimeMillis(), mode, retentionMs);
    }

    static String buildStartupSnapshotJson(long nowMs, int mode, long retentionMs) {
        if (mode == MODE_MEMORY) {
            return "{}";
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            boolean changed = pruneLocked(nowMs, mode, retentionMs);
            if (changed) {
                persistSyncLocked();
            }
            return serializeLocked(mode);
        }
    }

    /**
     * Handles a tagged {@code locket:unsend:<json>} command from Hermes JS.
     */
    public static void handleBridgePayload(String jsonPayload) {
        if (jsonPayload == null || jsonPayload.isEmpty()) {
            return;
        }
        int mode = parseModeCode(LocketPatchesSettings.getOptionString(LocketPatchOption.ANTI_UNSEND_MODE));
        long retentionMs = hoursToRetentionMs(
                LocketPatchesSettings.getOptionInt(LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS)
        );
        handleBridgePayload(jsonPayload, System.currentTimeMillis(), mode, retentionMs, true);
    }

    static void handleBridgePayload(
            String jsonPayload,
            long nowMs,
            int mode,
            long retentionMs,
            boolean asyncWrite
    ) {
        if (jsonPayload == null || jsonPayload.isEmpty()) {
            return;
        }
        JSONObject obj;
        try {
            obj = new JSONObject(jsonPayload);
        } catch (JSONException e) {
            LocketPatchesLogger.warn("AntiUnsend", "Malformed bridge payload: " + e.getMessage());
            return;
        }
        String op = obj.optString("op", "");
        String convUid = obj.optString("c", "");
        if (convUid.isEmpty()) {
            return;
        }

        boolean mutated = false;
        synchronized (LOCK) {
            if (mode != MODE_MEMORY) {
                ensureLoadedLocked();
            }
            if ("u".equals(op)) {
                JSONObject msg = obj.optJSONObject("m");
                if (msg != null) {
                    long unsentAt = obj.optLong("t", nowMs);
                    if (unsentAt <= 0L) {
                        unsentAt = nowMs;
                    }
                    mutated = upsertMessageLocked(convUid, msg, true, unsentAt, nowMs);
                }
            } else if ("s".equals(op)) {
                if (mode == MODE_VAULT) {
                    JSONArray list = obj.optJSONArray("list");
                    if (list != null) {
                        int n = Math.min(list.length(), MAX_PER_CONVERSATION);
                        for (int i = 0; i < n; i++) {
                            JSONObject msg = list.optJSONObject(i);
                            if (msg != null && upsertMessageLocked(convUid, msg, false, nowMs, nowMs)) {
                                mutated = true;
                            }
                        }
                    } else {
                        JSONObject single = obj.optJSONObject("m");
                        if (single != null) {
                            mutated = upsertMessageLocked(convUid, single, false, nowMs, nowMs);
                        }
                    }
                }
            } else if ("d".equals(op)) {
                String msgUid = obj.optString("id", "");
                if (!msgUid.isEmpty()) {
                    mutated = removeMessageLocked(convUid, msgUid);
                }
            }
            if (mutated) {
                pruneLocked(nowMs, mode, retentionMs);
                if (mode != MODE_MEMORY) {
                    if (asyncWrite) {
                        schedulePersistLocked();
                    } else {
                        persistSyncLocked();
                    }
                }
            }
        }
    }

    public static void pruneNow() {
        int mode = parseModeCode(LocketPatchesSettings.getOptionString(LocketPatchOption.ANTI_UNSEND_MODE));
        long retentionMs = hoursToRetentionMs(
                LocketPatchesSettings.getOptionInt(LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS)
        );
        pruneNow(System.currentTimeMillis(), mode, retentionMs);
    }

    static void pruneNow(long nowMs, int mode, long retentionMs) {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (pruneLocked(nowMs, mode, retentionMs) && mode != MODE_MEMORY) {
                schedulePersistLocked();
            }
        }
    }

    public static Stats getStats() {
        int mode = parseModeCode(LocketPatchesSettings.getOptionString(LocketPatchOption.ANTI_UNSEND_MODE));
        long retentionMs = hoursToRetentionMs(
                LocketPatchesSettings.getOptionInt(LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS)
        );
        return getStats(System.currentTimeMillis(), mode, retentionMs);
    }

    static Stats getStats(long nowMs, int mode, long retentionMs) {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (pruneLocked(nowMs, mode, retentionMs) && mode != MODE_MEMORY) {
                schedulePersistLocked();
            }
            int unsent = 0;
            int cached = 0;
            int convsWithUnsent = 0;
            for (List<Entry> entries : CONVERSATIONS.values()) {
                boolean hasUnsent = false;
                for (Entry e : entries) {
                    if (e.unsent) {
                        unsent++;
                        hasUnsent = true;
                    } else {
                        cached++;
                    }
                }
                if (hasUnsent) {
                    convsWithUnsent++;
                }
            }
            File file = storeFile();
            long bytes = (file != null && file.isFile()) ? file.length() : 0L;
            return new Stats(unsent, cached, convsWithUnsent, bytes);
        }
    }

    public static void clearAll() {
        final File file;
        final long gen;
        synchronized (LOCK) {
            gen = PERSIST_GEN.incrementAndGet();
            CONVERSATIONS.clear();
            loaded = true;
            file = storeFile();
        }
        if (file != null) {
            synchronized (IO_LOCK) {
                if (gen == PERSIST_GEN.get()) {
                    File tmp = new File(file.getParentFile(), FILE_NAME + ".tmp");
                    if (tmp.exists() && !tmp.delete()) {
                        LocketPatchesLogger.warn("AntiUnsend", "Failed to delete temp vault file");
                    }
                    if (file.exists() && !file.delete()) {
                        LocketPatchesLogger.warn("AntiUnsend", "Failed to delete vault file");
                    }
                }
            }
        }
        LocketPatchesLogger.info("AntiUnsend", "Cleared saved 1-on-1 unsent messages");
    }

    private static File storeFile() {
        File dir = storeDir;
        if (dir == null) {
            return null;
        }
        return new File(dir, FILE_NAME);
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        loaded = true;
        CONVERSATIONS.clear();
        File file = storeFile();
        if (file == null || !file.isFile()) {
            return;
        }
        String text;
        synchronized (IO_LOCK) {
            text = readFileUtf8(file);
        }
        if (text == null || text.isEmpty()) {
            return;
        }
        try {
            parseAndCapVaultJson(text, CONVERSATIONS);
        } catch (JSONException e) {
            LocketPatchesLogger.warn("AntiUnsend", "Corrupt vault JSON; resetting: " + e.getMessage());
            CONVERSATIONS.clear();
        }
    }

    private static void parseAndCapVaultJson(String text, Map<String, List<Entry>> target) throws JSONException {
        target.clear();
        JSONObject root = new JSONObject(text);
        JSONObject convsObj = root.optJSONObject("conversations");
        if (convsObj == null) {
            return;
        }
        Iterator<String> keys = convsObj.keys();
        while (keys.hasNext()) {
            String convUid = keys.next();
            if (convUid == null || convUid.trim().isEmpty()) {
                continue;
            }
            JSONArray arr = convsObj.optJSONArray(convUid);
            if (arr == null || arr.length() == 0) {
                continue;
            }
            List<Entry> list = new ArrayList<>(Math.min(arr.length(), MAX_PER_CONVERSATION));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                JSONObject msg = item.optJSONObject("m");
                if (msg == null) {
                    continue;
                }
                String uid = extractMessageUid(msg);
                if (uid.isEmpty()) {
                    continue;
                }
                JSONObject clean = sanitizeMessage(msg, uid);
                boolean unsent = item.optBoolean("u", false);
                long ts = item.optLong("t", 0L);
                long createdAt = clean.optLong("createdAt", 0L);
                list.add(new Entry(uid, clean, unsent, ts, createdAt));
            }
            if (list.size() > MAX_PER_CONVERSATION) {
                sortPriorityNewestFirst(list);
                list = new ArrayList<>(list.subList(0, MAX_PER_CONVERSATION));
            }
            if (!list.isEmpty()) {
                target.put(convUid, list);
            }
        }
        enforceGlobalCap(target);
    }

    private static boolean enforceGlobalCap(Map<String, List<Entry>> map) {
        int total = 0;
        for (List<Entry> list : map.values()) {
            total += list.size();
        }
        if (total <= MAX_TOTAL_ENTRIES) {
            return false;
        }
        boolean changed = false;
        List<Object[]> flat = new ArrayList<>(total);
        for (Map.Entry<String, List<Entry>> me : map.entrySet()) {
            for (Entry e : me.getValue()) {
                flat.add(new Object[]{me.getKey(), e});
            }
        }
        Collections.sort(flat, (a, b) -> comparePriority((Entry) a[1], (Entry) b[1]));
        int toDrop = total - MAX_TOTAL_ENTRIES;
        for (int i = flat.size() - 1; i >= 0 && toDrop > 0; i--, toDrop--) {
            String convUid = (String) flat.get(i)[0];
            Entry drop = (Entry) flat.get(i)[1];
            List<Entry> list = map.get(convUid);
            if (list != null && list.remove(drop)) {
                changed = true;
                if (list.isEmpty()) {
                    map.remove(convUid);
                }
            }
        }
        return changed;
    }

    private static boolean upsertMessageLocked(
            String convUid,
            JSONObject rawMsg,
            boolean markUnsent,
            long timestampMs,
            long nowMs
    ) {
        String uid = extractMessageUid(rawMsg);
        if (uid.isEmpty()) {
            return false;
        }
        JSONObject clean = sanitizeMessage(rawMsg, uid);
        long createdAt = clean.optLong("createdAt", nowMs);
        if (createdAt <= 0L) {
            createdAt = nowMs;
            try {
                clean.put("createdAt", createdAt);
            } catch (JSONException ignored) {
                // Best effort.
            }
        }
        List<Entry> list = CONVERSATIONS.get(convUid);
        if (list == null) {
            list = new ArrayList<>();
            CONVERSATIONS.put(convUid, list);
        }
        String newSender = clean.optString("sender", "");
        String newBody = clean.optString("body", "");
        boolean isSyntheticNew = uid.indexOf(':') >= 0 || uid.startsWith("lp_");
        for (Entry existing : list) {
            boolean exactUid = uid.equals(existing.uid);
            boolean syntheticUpgrade = !exactUid
                    && (!isSyntheticNew && (existing.uid.indexOf(':') >= 0 || existing.uid.startsWith("lp_")))
                    && Math.abs(existing.createdAtMs - createdAt) < 2000L
                    && newSender.equals(existing.message.optString("sender", ""))
                    && newBody.equals(existing.message.optString("body", ""));
            if (exactUid || syntheticUpgrade) {
                boolean changed = false;
                if (syntheticUpgrade) {
                    existing.uid = uid;
                    existing.message = clean;
                    existing.createdAtMs = createdAt;
                    changed = true;
                }
                if (markUnsent && !existing.unsent) {
                    existing.unsent = true;
                    existing.timestampMs = timestampMs;
                    changed = true;
                }
                // Preserve cleaner/richer message object (never downgrade with empty body).
                String oldBody = existing.message.optString("body", "");
                if (!newBody.equals(oldBody) && !newBody.isEmpty()) {
                    existing.message = clean;
                    existing.createdAtMs = createdAt;
                    changed = true;
                }
                return changed;
            }
        }
        list.add(new Entry(uid, clean, markUnsent, timestampMs, createdAt));
        return true;
    }

    private static boolean removeMessageLocked(String convUid, String msgUid) {
        List<Entry> list = CONVERSATIONS.get(convUid);
        if (list == null) {
            return false;
        }
        boolean removed = false;
        Iterator<Entry> it = list.iterator();
        while (it.hasNext()) {
            if (msgUid.equals(it.next().uid)) {
                it.remove();
                removed = true;
            }
        }
        if (list.isEmpty()) {
            CONVERSATIONS.remove(convUid);
        }
        return removed;
    }

    private static boolean pruneLocked(long nowMs, int mode, long retentionMs) {
        boolean changed = false;
        long rollingWindowMs = retentionMs > 0L ? retentionMs : DEFAULT_ROLLING_WINDOW_MS;

        Iterator<Map.Entry<String, List<Entry>>> convIt = CONVERSATIONS.entrySet().iterator();
        while (convIt.hasNext()) {
            List<Entry> list = convIt.next().getValue();
            Iterator<Entry> it = list.iterator();
            while (it.hasNext()) {
                Entry e = it.next();
                if (e.unsent) {
                    if (retentionMs > 0L && e.timestampMs > 0L && (nowMs - e.timestampMs) > retentionMs) {
                        it.remove();
                        changed = true;
                    }
                } else {
                    if (mode != MODE_VAULT) {
                        it.remove();
                        changed = true;
                    } else {
                        long refTime = e.createdAtMs > 0L ? e.createdAtMs : e.timestampMs;
                        if (refTime > 0L && (nowMs - refTime) > rollingWindowMs) {
                            it.remove();
                            changed = true;
                        }
                    }
                }
            }
            if (list.size() > MAX_PER_CONVERSATION) {
                sortPriorityNewestFirst(list);
                while (list.size() > MAX_PER_CONVERSATION) {
                    list.remove(list.size() - 1);
                    changed = true;
                }
            }
            if (list.isEmpty()) {
                convIt.remove();
                changed = true;
            }
        }

        // Enforce global cap across all conversations (confirmed unsent entries survive over non-unsent cache).
        if (enforceGlobalCap(CONVERSATIONS)) {
            changed = true;
        }
        return changed;
    }

    private static void sortPriorityNewestFirst(List<Entry> list) {
        Collections.sort(list, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                return comparePriority(a, b);
            }
        });
    }

    private static int comparePriority(Entry a, Entry b) {
        if (a.unsent != b.unsent) {
            return a.unsent ? -1 : 1;
        }
        long aTime = a.unsent ? a.timestampMs : a.createdAtMs;
        long bTime = b.unsent ? b.timestampMs : b.createdAtMs;
        return Long.compare(bTime, aTime);
    }

    private static String extractMessageUid(JSONObject msg) {
        String uid = msg.optString("uid", "");
        if (!uid.isEmpty()) {
            return uid;
        }
        long createdAt = msg.optLong("createdAt", 0L);
        String sender = msg.optString("sender", "");
        if (createdAt > 0L && !sender.isEmpty()) {
            return "lp_" + sender + "_" + createdAt;
        }
        return "";
    }

    private static JSONObject sanitizeMessage(JSONObject raw, String uid) {
        JSONObject clean = new JSONObject();
        try {
            clean.put("uid", uid);
            Object bodyObj = raw.opt("body");
            if (bodyObj instanceof String) {
                String body = (String) bodyObj;
                while (body.startsWith(BADGE_PREFIX)) {
                    body = body.substring(BADGE_PREFIX.length());
                }
                clean.put("body", body);
            }
            if (raw.has("createdAt") && !raw.isNull("createdAt")) {
                clean.put("createdAt", raw.optLong("createdAt", 0L));
            }
            if (raw.has("sender") && !raw.isNull("sender")) {
                clean.put("sender", raw.optString("sender", ""));
            }
            if (raw.has("clientToken") && !raw.isNull("clientToken")) {
                clean.put("clientToken", raw.optString("clientToken", ""));
            }
            if (raw.has("replyMoment") && !raw.isNull("replyMoment")) {
                clean.put("replyMoment", raw.opt("replyMoment"));
            }
            if (raw.has("thumbnailUrl") && !raw.isNull("thumbnailUrl")) {
                clean.put("thumbnailUrl", raw.optString("thumbnailUrl", ""));
            }
            if (raw.has("deletedMoment") && !raw.isNull("deletedMoment")) {
                clean.put("deletedMoment", raw.opt("deletedMoment"));
            }
            JSONArray reactions = raw.optJSONArray("reactions");
            clean.put("reactions", reactions != null ? reactions : new JSONArray());
        } catch (JSONException ignored) {
            // Best effort sanitization.
        }
        return clean;
    }

    private static String serializeLocked(int mode) {
        JSONObject root = new JSONObject();
        JSONObject convsObj = new JSONObject();
        try {
            root.put("v", 1);
            for (Map.Entry<String, List<Entry>> me : CONVERSATIONS.entrySet()) {
                JSONArray arr = new JSONArray();
                for (Entry e : me.getValue()) {
                    if (!e.unsent && mode != MODE_VAULT) {
                        continue;
                    }
                    JSONObject item = new JSONObject();
                    item.put("m", e.message);
                    item.put("u", e.unsent);
                    item.put("t", e.timestampMs);
                    arr.put(item);
                }
                if (arr.length() > 0) {
                    convsObj.put(me.getKey(), arr);
                }
            }
            root.put("conversations", convsObj);
        } catch (JSONException ignored) {
            return "{}";
        }
        return root.toString();
    }

    /**
     * Returns a detached in-memory snapshot of all tracked conversations (including session-only
     * {@link #MODE_MEMORY} unsent messages) for {@link LocketChatExporter}.
     */
    public static Map<String, JSONArray> exportConversationsSnapshot() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            Map<String, JSONArray> snapshot = new LinkedHashMap<>();
            try {
                for (Map.Entry<String, List<Entry>> me : CONVERSATIONS.entrySet()) {
                    JSONArray arr = new JSONArray();
                    for (Entry e : me.getValue()) {
                        JSONObject item = new JSONObject();
                        item.put("m", new JSONObject(e.message.toString()));
                        item.put("u", e.unsent);
                        item.put("t", e.timestampMs);
                        arr.put(item);
                    }
                    if (arr.length() > 0) {
                        snapshot.put(me.getKey(), arr);
                    }
                }
            } catch (JSONException ignored) {
                // Return best-effort snapshot.
            }
            return snapshot;
        }
    }

    /** Returns the full raw JSON snapshot of the 1-on-1 unsent vault for opt-in backup export. */
    public static String exportRawVaultJson() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (CONVERSATIONS.isEmpty()) {
                return null;
            }
            return serializeLocked(MODE_VAULT);
        }
    }

    /** Atomically replaces the on-disk 1-on-1 unsent vault from a validated, sanitized backup snapshot. */
    public static void importRawVaultJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return;
        }
        Map<String, List<Entry>> parsed = new LinkedHashMap<>();
        try {
            parseAndCapVaultJson(rawJson, parsed);
        } catch (JSONException e) {
            LocketPatchesLogger.warn("AntiUnsend", "Rejected malformed vault JSON on import: " + e.getMessage());
            return;
        }
        final File target;
        final String sanitizedJson;
        final boolean empty;
        synchronized (LOCK) {
            PERSIST_GEN.incrementAndGet();
            CONVERSATIONS.clear();
            CONVERSATIONS.putAll(parsed);
            loaded = true;
            target = storeFile();
            empty = CONVERSATIONS.isEmpty();
            sanitizedJson = empty ? null : serializeLocked(MODE_VAULT);
        }
        if (target != null) {
            synchronized (IO_LOCK) {
                if (empty) {
                    if (target.exists() && !target.delete()) {
                        LocketPatchesLogger.warn("AntiUnsend", "Failed to remove empty vault file on import");
                    }
                } else {
                    writeAtomicUtf8Locked(target, sanitizedJson);
                }
            }
        }
    }

    private static void schedulePersistLocked() {
        final File target = storeFile();
        if (target == null) {
            return;
        }
        final long gen = PERSIST_GEN.incrementAndGet();
        final boolean empty = CONVERSATIONS.isEmpty();
        final String snapshot = empty ? null : serializeLocked(MODE_VAULT);
        IO_EXECUTOR.execute(() -> {
            synchronized (IO_LOCK) {
                if (gen != PERSIST_GEN.get()) {
                    return;
                }
                if (empty) {
                    if (target.exists() && !target.delete()) {
                        LocketPatchesLogger.warn("AntiUnsend", "Failed to remove empty vault file");
                    }
                    return;
                }
                writeAtomicUtf8Locked(target, snapshot);
            }
        });
    }

    private static void persistSyncLocked() {
        PERSIST_GEN.incrementAndGet();
        File target = storeFile();
        if (target == null) {
            return;
        }
        synchronized (IO_LOCK) {
            if (CONVERSATIONS.isEmpty()) {
                if (target.exists() && !target.delete()) {
                    LocketPatchesLogger.warn("AntiUnsend", "Failed to remove empty vault file");
                }
                return;
            }
            writeAtomicUtf8Locked(target, serializeLocked(MODE_VAULT));
        }
    }

    private static void writeAtomicUtf8Locked(File target, String content) {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return;
        }
        File tmp = new File(parent, FILE_NAME + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            fos.getFD().sync();
        } catch (IOException e) {
            LocketPatchesLogger.warn("AntiUnsend", "Failed writing vault temp file: " + e.getMessage());
            return;
        }
        if (!tmp.renameTo(target)) {
            if (target.exists() && !target.delete()) {
                LocketPatchesLogger.warn("AntiUnsend", "Failed replacing vault file");
                return;
            }
            if (!tmp.renameTo(target)) {
                LocketPatchesLogger.warn("AntiUnsend", "Failed renaming vault temp file");
            }
        }
    }

    private static String readFileUtf8(File file) {
        if (file == null || file.length() > MAX_STORE_FILE_BYTES) {
            LocketPatchesLogger.warn("AntiUnsend", "Vault file exceeded 8 MiB safety cap");
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = fis.read(buf)) >= 0) {
                total += n;
                if (total > MAX_STORE_FILE_BYTES) {
                    LocketPatchesLogger.warn("AntiUnsend", "Vault file stream exceeded 8 MiB safety cap");
                    return null;
                }
                baos.write(buf, 0, n);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LocketPatchesLogger.warn("AntiUnsend", "Failed reading vault file: " + e.getMessage());
            return null;
        }
    }
}
