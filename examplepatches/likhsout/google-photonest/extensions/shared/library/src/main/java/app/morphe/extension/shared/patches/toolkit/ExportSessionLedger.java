package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;
import app.morphe.extension.shared.requests.ExportSafety;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Persistent export session state and queue ledger keyed by {@code dedupKey} for crash-safe resume. */
public final class ExportSessionLedger {
    public enum SessionState { IDLE, RUNNING, PAUSED, COMPLETED, CANCELLED }
    public enum ItemStatus { PENDING, ACTIVE, PUBLISHED, FAILED }

    public static final class Entry {
        public final StorageScanner.MediaItem item;
        public final String itemKey, sanitizedFilename, resolvedMime, stageFilename;
        public final boolean isVideo, isLarge;
        public volatile ItemStatus status = ItemStatus.PENDING;
        public volatile long bytesDownloaded, expectedBytes;
        public volatile int retryCount;
        public volatile String error = "", publishedUri = "";
        public volatile boolean isTrashed, usedThumbFallback, dedupTagged = true;

        public Entry(StorageScanner.MediaItem item, String itemKey) {
            this.item = item;
            this.itemKey = itemKey;
            String rawName = (item.filename != null && !item.filename.trim().isEmpty())
                    ? item.filename.trim() : ("photo_" + item.captureTimestamp);
            boolean vid = ExportSafety.isVideo(rawName, item.mimeType, item.duration);
            if (!rawName.contains(".")) rawName += vid ? ".mp4" : ".jpg";
            this.sanitizedFilename = ExportSafety.filename(rawName);
            this.isVideo = vid || ExportSafety.isVideo(this.sanitizedFilename, item.mimeType, item.duration);
            this.resolvedMime = ExportSafety.resolveMimeType(this.sanitizedFilename, item.mimeType);
            this.expectedBytes = Math.max(0L, item.sizeBytes);
            this.isLarge = this.expectedBytes >= (50L << 20) || (this.isVideo && this.expectedBytes <= 0L);
            this.stageFilename = sha256Hex(itemKey) + ".part";
        }

        public long estimatedBytes() {
            return expectedBytes > 0L ? expectedBytes : (isVideo ? (200L << 20) : (5L << 20));
        }
    }

    public static final class SessionSnapshot {
        public final SessionState state;
        public final boolean deleteFromCloudAfter;
        public final String statusNote;
        public final int totalCount, pendingCount, activeCount, doneCount, failedCount, trashedCount;
        public final long downloadedBytes, totalEstimatedBytes, etaSeconds;
        public final double speedMBs;
        public final List<EntrySnapshot> activeEntries;

        public SessionSnapshot(SessionState state, boolean deleteFromCloudAfter, String statusNote,
                               int totalCount, int pendingCount, int activeCount, int doneCount,
                               int failedCount, int trashedCount, long downloadedBytes,
                               long totalEstimatedBytes, double speedMBs, long etaSeconds,
                               List<EntrySnapshot> activeEntries) {
            this.state = state; this.deleteFromCloudAfter = deleteFromCloudAfter; this.statusNote = statusNote;
            this.totalCount = totalCount; this.pendingCount = pendingCount; this.activeCount = activeCount;
            this.doneCount = doneCount; this.failedCount = failedCount; this.trashedCount = trashedCount;
            this.downloadedBytes = downloadedBytes; this.totalEstimatedBytes = totalEstimatedBytes;
            this.speedMBs = speedMBs; this.etaSeconds = etaSeconds; this.activeEntries = activeEntries;
        }
    }

    public static final class EntrySnapshot {
        public final String itemKey, filename, error;
        public final ItemStatus status;
        public final long bytesDownloaded, totalBytes;
        public final int retryCount;
        public final boolean isLarge;

        public EntrySnapshot(Entry e) {
            this.itemKey = e.itemKey; this.filename = e.sanitizedFilename; this.status = e.status;
            this.bytesDownloaded = e.bytesDownloaded;
            this.totalBytes = e.expectedBytes > 0L ? e.expectedBytes : e.bytesDownloaded;
            this.retryCount = e.retryCount; this.error = e.error != null ? e.error : ""; this.isLarge = e.isLarge;
        }
    }

    private final File ledgerFile, stageDir;
    private final Object lock = new Object();
    private final List<Entry> entries = new ArrayList<>();
    private final Map<String, Entry> entryMap = new LinkedHashMap<>();

    public volatile int accountId = -1;
    public volatile String accountName = "", accountDbPath = "", accountGaiaId = "", pauseReason = "";
    public volatile boolean deleteFromCloudAfter;
    public volatile SessionState state = SessionState.IDLE;
    public volatile long createdAtMs;
    private volatile boolean dirty;
    private volatile long lastSaveMs;

    public ExportSessionLedger(Context context) {
        Context appCtx = context.getApplicationContext();
        File root = new File(appCtx.getFilesDir(), "morphe_toolkit");
        if (!root.exists()) root.mkdirs();
        this.ledgerFile = new File(root, "export_session.json");
        this.stageDir = new File(appCtx.getCacheDir(), "morphe_export_stage");
        if (!this.stageDir.exists()) this.stageDir.mkdirs();
    }

    public File getStageDir() { if (!stageDir.exists()) stageDir.mkdirs(); return stageDir; }
    public File getStageFile(Entry e) { return new File(getStageDir(), e.stageFilename); }

    public void resetNewSession(StorageScanner.AccountInfo account, List<StorageScanner.MediaItem> items, boolean deleteFromCloudAfter) {
        synchronized (lock) {
            entries.clear(); entryMap.clear();
            this.accountId = account != null ? account.accountId : -1;
            this.accountName = account != null && account.accountName != null ? account.accountName : "";
            this.accountDbPath = account != null && account.dbPath != null ? account.dbPath : "";
            this.accountGaiaId = account != null && account.gaiaId != null ? account.gaiaId : "";
            this.deleteFromCloudAfter = deleteFromCloudAfter;
            this.state = SessionState.RUNNING; this.pauseReason = ""; this.createdAtMs = System.currentTimeMillis();
            if (items != null) {
                for (StorageScanner.MediaItem item : items) {
                    if (item == null) continue;
                    String key = buildItemKey(item);
                    if (entryMap.containsKey(key)) continue;
                    Entry entry = new Entry(item, key);
                    entries.add(entry); entryMap.put(key, entry);
                }
            }
            dirty = true;
        }
        sweepUnusedStageFiles();
        save(true);
    }

    public boolean loadFromDisk() {
        synchronized (lock) {
            if (!ledgerFile.exists() || ledgerFile.length() == 0L) return false;
            try {
                String content = LocalLibraryIndex.readUtf8File(ledgerFile);
                if (content == null || content.trim().isEmpty()) return false;
                JSONObject root = new JSONObject(content);
                accountId = root.optInt("accountId", -1);
                accountName = root.optString("accountName", "");
                accountDbPath = root.optString("accountDbPath", "");
                accountGaiaId = root.optString("accountGaiaId", "");
                deleteFromCloudAfter = root.optBoolean("deleteFromCloudAfter", false);
                pauseReason = root.optString("pauseReason", "");
                createdAtMs = root.optLong("createdAtMs", 0L);
                SessionState loaded;
                try { loaded = SessionState.valueOf(root.optString("state", "IDLE")); }
                catch (IllegalArgumentException ignored) { loaded = SessionState.PAUSED; }
                state = (loaded == SessionState.RUNNING) ? SessionState.PAUSED : loaded;

                entries.clear(); entryMap.clear();
                JSONArray arr = root.optJSONArray("entries");
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.optJSONObject(i);
                        if (o == null) continue;
                        StorageScanner.MediaItem item = new StorageScanner.MediaItem(
                                o.optString("dedupKey", ""), o.optString("mediaKey", ""), o.optString("filename", "Unknown"),
                                o.optLong("sizeBytes", 0L), o.optLong("quotaBytes", 0L), o.optLong("captureTimestamp", 0L),
                                o.optString("remoteUrl", ""), 0L, 0, 0, o.optLong("duration", 0L),
                                false, false, false, o.optString("mimeType", ""), 0.0, 0.0, "");
                        String key = o.optString("itemKey", buildItemKey(item));
                        Entry e = new Entry(item, key);
                        try {
                            ItemStatus st = ItemStatus.valueOf(o.optString("status", "PENDING"));
                            e.status = (st == ItemStatus.ACTIVE) ? ItemStatus.PENDING : st;
                        } catch (IllegalArgumentException ignored) { e.status = ItemStatus.PENDING; }
                        e.expectedBytes = o.optLong("expectedBytes", e.expectedBytes);
                        e.bytesDownloaded = o.optLong("bytesDownloaded", 0L);
                        e.retryCount = o.optInt("retryCount", 0);
                        e.error = o.optString("error", ""); e.publishedUri = o.optString("publishedUri", "");
                        e.isTrashed = o.optBoolean("isTrashed", false);
                        e.usedThumbFallback = o.optBoolean("usedThumbFallback", false);
                        e.dedupTagged = o.optBoolean("dedupTagged", true);
                        if (e.status == ItemStatus.PENDING) {
                            File sf = getStageFile(e);
                            e.bytesDownloaded = sf.exists() ? sf.length() : 0L;
                        }
                        entries.add(e); entryMap.put(key, e);
                    }
                }
                dirty = false;
                return !entries.isEmpty();
            } catch (Throwable t) {
                Logger.printException(() -> "Failed to load export session ledger", t);
                return false;
            }
        }
    }

    public StorageScanner.AccountInfo toAccountInfo() {
        return (accountId < 0 && (accountName == null || accountName.isEmpty())) ? null
                : new StorageScanner.AccountInfo(accountId, accountName, accountDbPath, accountGaiaId);
    }

    public List<Entry> getAllEntriesCopy() { synchronized (lock) { return new ArrayList<>(entries); } }

    public Set<String> getPublishedItemKeys() {
        synchronized (lock) {
            Set<String> keys = new HashSet<>();
            for (Entry e : entries) {
                if (e.status == ItemStatus.PUBLISHED && e.itemKey != null && !e.itemKey.isEmpty()) keys.add(e.itemKey);
            }
            return keys;
        }
    }

    public List<EntrySnapshot> getSnapshots(ItemStatus filterOrNull) {
        synchronized (lock) {
            List<EntrySnapshot> out = new ArrayList<>(filterOrNull == null ? entries.size() : 64);
            for (Entry e : entries) if (filterOrNull == null || e.status == filterOrNull) out.add(new EntrySnapshot(e));
            return out;
        }
    }

    public SessionSnapshot buildSnapshot(String statusNote, double speedMBs) {
        synchronized (lock) {
            int total = entries.size(), pending = 0, active = 0, done = 0, failed = 0, trashed = 0;
            long downloaded = 0L, estTotal = 0L;
            List<EntrySnapshot> activeList = new ArrayList<>();
            for (Entry e : entries) {
                long est = e.estimatedBytes();
                estTotal += est;
                if (e.status == ItemStatus.PUBLISHED) {
                    if (deleteFromCloudAfter && !e.isTrashed && !e.usedThumbFallback && e.dedupTagged) active++; else done++;
                    if (e.isTrashed) trashed++;
                    downloaded += Math.max(e.bytesDownloaded, est);
                } else if (e.status == ItemStatus.ACTIVE) {
                    active++;
                    downloaded += Math.min(e.bytesDownloaded, Math.max(est, e.bytesDownloaded));
                    activeList.add(new EntrySnapshot(e));
                } else if (e.status == ItemStatus.FAILED) {
                    failed++;
                } else {
                    pending++;
                    if (e.bytesDownloaded > 0L) downloaded += Math.min(e.bytesDownloaded, est);
                }
            }
            long denom = Math.max(1L, Math.max(estTotal, downloaded));
            long etaSec = (speedMBs > 0.05) ? (long) (Math.max(0L, denom - downloaded) / (1048576.0 * speedMBs)) : 0L;
            return new SessionSnapshot(state, deleteFromCloudAfter, statusNote, total, pending, active, done,
                    failed, trashed, downloaded, denom, speedMBs, etaSec, activeList);
        }
    }

    public int prepareRetryFailed() {
        int count = 0;
        synchronized (lock) {
            for (Entry e : entries) {
                if (e.status == ItemStatus.FAILED) { e.status = ItemStatus.PENDING; e.retryCount = 0; e.error = ""; count++; }
            }
            if (count > 0) { state = SessionState.RUNNING; pauseReason = ""; dirty = true; }
        }
        if (count > 0) save(true);
        return count;
    }

    public void resetActiveToPendingForPause() {
        synchronized (lock) {
            for (Entry e : entries) {
                if (e.status == ItemStatus.ACTIVE) {
                    e.status = ItemStatus.PENDING;
                    File sf = getStageFile(e);
                    e.bytesDownloaded = sf.exists() ? sf.length() : 0L;
                }
            }
            dirty = true;
        }
    }

    public void markDirty() { dirty = true; }

    public void save(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && (!dirty || (now - lastSaveMs) < 3000L)) return;
        String serialized;
        synchronized (lock) {
            if (!force && !dirty) return;
            try {
                JSONObject root = new JSONObject();
                root.put("accountId", accountId); root.put("accountName", nonNull(accountName));
                root.put("accountDbPath", nonNull(accountDbPath)); root.put("accountGaiaId", nonNull(accountGaiaId));
                root.put("deleteFromCloudAfter", deleteFromCloudAfter); root.put("state", state.name());
                root.put("pauseReason", nonNull(pauseReason)); root.put("createdAtMs", createdAtMs);
                JSONArray arr = new JSONArray();
                for (Entry e : entries) {
                    JSONObject o = new JSONObject();
                    o.put("itemKey", e.itemKey); o.put("dedupKey", nonNull(e.item.dedupKey));
                    o.put("mediaKey", nonNull(e.item.mediaKey)); o.put("filename", nonNull(e.item.filename));
                    o.put("sizeBytes", e.item.sizeBytes); o.put("quotaBytes", e.item.quotaBytes);
                    o.put("captureTimestamp", e.item.captureTimestamp); o.put("remoteUrl", nonNull(e.item.remoteUrl));
                    o.put("duration", e.item.duration); o.put("mimeType", nonNull(e.item.mimeType));
                    o.put("status", e.status.name()); o.put("expectedBytes", e.expectedBytes);
                    o.put("bytesDownloaded", e.bytesDownloaded); o.put("retryCount", e.retryCount);
                    o.put("error", nonNull(e.error)); o.put("publishedUri", nonNull(e.publishedUri));
                    o.put("isTrashed", e.isTrashed); o.put("usedThumbFallback", e.usedThumbFallback);
                    o.put("dedupTagged", e.dedupTagged);
                    arr.put(o);
                }
                root.put("entries", arr);
                serialized = root.toString();
                dirty = false; lastSaveMs = now;
            } catch (Throwable t) { Logger.printException(() -> "Failed serializing export ledger", t); return; }
        }
        try {
            File parent = ledgerFile.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            File tmp = new File(parent, "export_session.json.tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(serialized.getBytes(StandardCharsets.UTF_8));
                fos.flush();
            }
            if (!tmp.renameTo(ledgerFile)) { if (ledgerFile.exists()) ledgerFile.delete(); tmp.renameTo(ledgerFile); }
        } catch (Throwable t) { Logger.printException(() -> "Failed writing export ledger", t); }
    }

    public void sweepUnusedStageFiles() {
        File[] files = getStageDir().listFiles();
        if (files == null || files.length == 0) return;
        Set<String> keep = new HashSet<>();
        synchronized (lock) {
            if (state == SessionState.RUNNING || state == SessionState.PAUSED) {
                for (Entry e : entries) if (e.status == ItemStatus.PENDING || e.status == ItemStatus.ACTIVE) keep.add(e.stageFilename);
            }
        }
        for (File f : files) {
            if (f != null && f.isFile() && !keep.contains(f.getName())) try { f.delete(); } catch (Throwable ignored) {}
        }
    }

    public void clearFinishedLedger() {
        synchronized (lock) {
            entries.clear(); entryMap.clear(); state = SessionState.IDLE; pauseReason = ""; dirty = false;
        }
        sweepUnusedStageFiles();
        try { if (ledgerFile.exists()) ledgerFile.delete(); } catch (Throwable ignored) {}
    }

    public static String buildItemKey(StorageScanner.MediaItem item) {
        if (item == null) return "";
        if (item.dedupKey != null && !item.dedupKey.isEmpty()) return item.dedupKey;
        if (item.mediaKey != null && !item.mediaKey.isEmpty()) return item.mediaKey;
        if (item.remoteUrl != null && !item.remoteUrl.isEmpty()) return item.remoteUrl;
        return (item.filename != null ? item.filename : "media") + ":" + item.captureTimestamp + ":" + item.sizeBytes;
    }

    private static String nonNull(String s) { return s != null ? s : ""; }

    private static String sha256Hex(String input) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) sb.append(String.format(Locale.US, "%02x", b & 0xFF));
            return sb.toString();
        } catch (Throwable t) { return String.valueOf(Math.abs(input.hashCode())); }
    }
}
