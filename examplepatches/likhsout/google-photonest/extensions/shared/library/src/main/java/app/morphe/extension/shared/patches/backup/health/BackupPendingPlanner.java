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

        public Item(String dedupKey, String filename, String folder, long sizeBytes, long captureTimeMs,
                    boolean inCameraFolder, boolean isVideo, boolean fileExists, boolean hasQueueRow, String statusDetail) {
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
        if (photosOnly && item.isVideo) return REASON_VIDEO_SKIPPED;
        if (item.hasQueueRow) return REASON_QUEUED;
        if (!item.inCameraFolder) return REASON_FOLDER;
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
