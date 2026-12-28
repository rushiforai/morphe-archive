package app.morphe.extension.shared.patches.backup.health;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Pure Java rules for the Backup Health "Not backed up" list: why an item is likely still
 * local-only, which items a bulk retry may touch, and the copyable report. Zero Android dependencies.
 *
 * <p>The reasons are derived from what Google Photos keeps in its own database, so they describe
 * the item's situation, not a server error code.
 */
public final class BackupPendingPlanner {

    public static final String REASON_MISSING = "Source file not found on device";
    public static final String REASON_REVIEW = "Needs manual review (retried twice)";
    public static final String REASON_VIDEO_SKIPPED = "Video skipped: Upload photos only is ON";
    public static final String REASON_QUEUED = "In the Photos backup queue";
    public static final String REASON_FOLDER = "Device folder: backs up only if this folder is turned on in Photos";
    public static final String REASON_WAITING = "Camera item not uploaded yet";
    public static final String REASON_CLOUD_TWIN = "Likely in the cloud already: an item with the same name and time is there";
    public static final String REASON_CLOUD_SAME_NAME = "Possibly in the cloud already: an item with the same name is there";

    /** How closely a real cloud item resembles a listed local file whose own key has no cloud copy. */
    public static final int CLOUD_MATCH_NONE = 0, CLOUD_MATCH_NAME = 1, CLOUD_MATCH_NAME_AND_TIME = 2;

    /** Bulk retries per item before it is left for a manual decision. */
    public static final int MAX_AUTO_ATTEMPTS = 2;
    /** Matches the manual-backup window the Toolkit already uses. */
    public static final int RETRY_BATCH_CAP = 200;

    private static final String[] VIDEO_EXTS = {".mp4", ".mov", ".mkv", ".webm", ".3gp", ".avi", ".m4v"};
    private static final Map<String, Integer> ATTEMPTS = new HashMap<>();

    private BackupPendingPlanner() {}

    public static final class Item {
        public final String dedupKey, filename, folder, statusDetail;
        public final long sizeBytes, captureTimeMs;
        public final boolean inCameraFolder, isVideo, fileExists, hasQueueRow;
        /** Where the item lives on this device. Used only to open it in Photos; never written to the report. */
        public final String localPath, contentUri;
        /** One of the {@code CLOUD_MATCH_*} values. A resemblance, never proof of a backup. */
        public final int cloudMatch;

        public Item(String dedupKey, String filename, String folder, long sizeBytes, long captureTimeMs,
                    boolean inCameraFolder, boolean isVideo, boolean fileExists, boolean hasQueueRow, String statusDetail) {
            this(dedupKey, filename, folder, sizeBytes, captureTimeMs, inCameraFolder, isVideo, fileExists, hasQueueRow,
                    statusDetail, null, null);
        }

        public Item(String dedupKey, String filename, String folder, long sizeBytes, long captureTimeMs,
                    boolean inCameraFolder, boolean isVideo, boolean fileExists, boolean hasQueueRow, String statusDetail,
                    String localPath, String contentUri) {
            this(dedupKey, filename, folder, sizeBytes, captureTimeMs, inCameraFolder, isVideo, fileExists, hasQueueRow,
                    statusDetail, localPath, contentUri, CLOUD_MATCH_NONE);
        }

        public Item(String dedupKey, String filename, String folder, long sizeBytes, long captureTimeMs,
                    boolean inCameraFolder, boolean isVideo, boolean fileExists, boolean hasQueueRow, String statusDetail,
                    String localPath, String contentUri, int cloudMatch) {
            this.cloudMatch = cloudMatch == CLOUD_MATCH_NAME || cloudMatch == CLOUD_MATCH_NAME_AND_TIME ? cloudMatch : CLOUD_MATCH_NONE;
            this.localPath = localPath != null ? localPath : "";
            this.contentUri = contentUri != null ? contentUri : "";
            this.dedupKey = dedupKey != null ? dedupKey : "";
            this.filename = filename != null && !filename.isEmpty() ? filename : "(unnamed)";
            this.folder = folder != null ? folder : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.captureTimeMs = captureTimeMs;
            this.inCameraFolder = inCameraFolder;
            this.isVideo = isVideo;
            this.fileExists = fileExists;
            this.hasQueueRow = hasQueueRow;
            this.statusDetail = statusDetail != null ? statusDetail : "";
        }
    }

    public static boolean isVideoName(String filename, String mimeType) {
        if (mimeType != null && mimeType.toLowerCase(Locale.US).startsWith("video/")) return true;
        if (filename == null) return false;
        String n = filename.toLowerCase(Locale.US);
        for (String ext : VIDEO_EXTS) if (n.endsWith(ext)) return true;
        return false;
    }

    public static String classify(Item item, boolean photosOnly) {
        if (item == null) return REASON_WAITING;
        if (!item.fileExists) return REASON_MISSING;
        if (attemptsFor(item.dedupKey) >= MAX_AUTO_ATTEMPTS) return REASON_REVIEW;
        // Same name and capture time as a real cloud item: most likely another copy of something already
        // backed up (a creation saved to the device, a re-saved file). Kept out of bulk retry.
        if (item.cloudMatch == CLOUD_MATCH_NAME_AND_TIME) return REASON_CLOUD_TWIN;
        if (photosOnly && item.isVideo) return REASON_VIDEO_SKIPPED;
        if (item.hasQueueRow) return REASON_QUEUED;
        // A name alone is weak evidence, so it only replaces the device-folder reason, never a camera item's.
        if (!item.inCameraFolder) return item.cloudMatch == CLOUD_MATCH_NAME ? REASON_CLOUD_SAME_NAME : REASON_FOLDER;
        return REASON_WAITING;
    }

    /** Bulk retry only covers items Photos itself is meant to back up; everything else needs a per-item tap. */
    public static boolean isBulkRetryable(Item item, boolean photosOnly) {
        String reason = classify(item, photosOnly);
        return !item.dedupKey.isEmpty() && (REASON_QUEUED.equals(reason) || REASON_WAITING.equals(reason));
    }

    /** A single explicit tap may back up anything whose source file still exists. */
    public static boolean isManuallyRetryable(Item item) {
        return item != null && item.fileExists && !item.dedupKey.isEmpty();
    }

    /**
     * SQL test for "this remote_media row is a real cloud item". Photos keeps two key columns: an
     * uploaded item can keep a client-made {@code local:} value in {@code media_key} while the
     * server's key is in {@code remote_media_key}, so either column holding a server key counts.
     * Returns an empty string when the table has neither column.
     *
     * @param alias table alias with its dot (for example {@code "rm."}), or empty
     */
    public static String realCloudKeySql(String alias, boolean hasMediaKey, boolean hasRemoteMediaKey) {
        String a = alias != null ? alias : "";
        String byMediaKey = "(" + a + "media_key IS NOT NULL AND " + a + "media_key != '' AND " + a + "media_key NOT LIKE 'local:%')";
        String byRemoteKey = "(" + a + "remote_media_key IS NOT NULL AND " + a + "remote_media_key != '' AND " + a + "remote_media_key NOT LIKE 'local:%')";
        if (hasMediaKey && hasRemoteMediaKey) return "(" + byMediaKey + " OR " + byRemoteKey + ")";
        return hasMediaKey ? byMediaKey : hasRemoteMediaKey ? byRemoteKey : "";
    }

    /** True for an address in the device media library, the only kind handed to the Photos viewer as-is. */
    public static boolean isMediaStoreUri(String uri) {
        return uri != null && uri.startsWith("content://media/") && uri.length() > "content://media/".length();
    }

    /** An item can be opened in Photos when its file is still there and it has a media address or an absolute path. */
    public static boolean canOpen(Item item) {
        return item != null && item.fileExists && (isMediaStoreUri(item.contentUri) || item.localPath.startsWith("/"));
    }

    public static String viewMimeType(Item item) {
        return item != null && item.isVideo ? "video/*" : "image/*";
    }

    public static List<String> selectRetryKeys(List<Item> items, boolean photosOnly, int cap) {
        Set<String> keys = new LinkedHashSet<>();
        if (items != null && cap > 0) {
            for (Item item : items) {
                if (item != null && isBulkRetryable(item, photosOnly)) {
                    keys.add(item.dedupKey);
                    if (keys.size() >= cap) break;
                }
            }
        }
        return new ArrayList<>(keys);
    }

    public static Map<String, Integer> summarize(List<Item> items, boolean photosOnly) {
        Map<String, Integer> out = new LinkedHashMap<>();
        if (items == null) return out;
        for (Item item : items) {
            String reason = classify(item, photosOnly);
            Integer cur = out.get(reason);
            out.put(reason, cur == null ? 1 : cur + 1);
        }
        return out;
    }

    public static synchronized int attemptsFor(String dedupKey) {
        Integer n = dedupKey != null ? ATTEMPTS.get(dedupKey) : null;
        return n != null ? n : 0;
    }

    public static synchronized void recordAttempts(List<String> dedupKeys) {
        if (dedupKeys == null) return;
        for (String key : dedupKeys) {
            if (key == null || key.isEmpty()) continue;
            Integer n = ATTEMPTS.get(key);
            ATTEMPTS.put(key, n == null ? 1 : n + 1);
        }
    }

    public static synchronized void resetAttempts() { ATTEMPTS.clear(); }

    /** Replaces the counts with ones saved earlier, so the bulk-retry cap survives an app restart. */
    public static synchronized void restoreAttempts(Map<String, Integer> saved) {
        ATTEMPTS.clear();
        if (saved == null) return;
        for (Map.Entry<String, Integer> e : saved.entrySet()) {
            if (e.getKey() != null && !e.getKey().isEmpty() && e.getValue() != null && e.getValue() > 0) ATTEMPTS.put(e.getKey(), e.getValue());
        }
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        double v = bytes / 1024.0;
        String[] units = {"KB", "MB", "GB", "TB"};
        int i = 0;
        while (v >= 1024.0 && i < units.length - 1) { v /= 1024.0; i++; }
        return String.format(Locale.US, "%.1f %s", v, units[i]);
    }

    /** Filenames and folders only: no account name, no media bytes, no dedup keys. */
    public static String formatReport(List<Item> items, int totalNotBackedUp, boolean photosOnly) {
        StringBuilder sb = new StringBuilder("Backup Health: items not backed up\n");
        int listed = items != null ? items.size() : 0;
        sb.append("Total: ").append(totalNotBackedUp).append(" (listing ").append(listed).append(")\n");
        for (Map.Entry<String, Integer> e : summarize(items, photosOnly).entrySet()) {
            sb.append("- ").append(e.getKey()).append(": ").append(e.getValue()).append('\n');
        }
        if (items != null) {
            sb.append('\n');
            for (Item item : items) {
                sb.append(item.filename).append(" | ").append(formatSize(item.sizeBytes));
                if (!item.folder.isEmpty()) sb.append(" | ").append(item.folder);
                sb.append(" | ").append(classify(item, photosOnly));
                if (!item.statusDetail.isEmpty()) sb.append(" | ").append(item.statusDetail);
                sb.append('\n');
            }
        }
        return sb.toString();
    }
}
