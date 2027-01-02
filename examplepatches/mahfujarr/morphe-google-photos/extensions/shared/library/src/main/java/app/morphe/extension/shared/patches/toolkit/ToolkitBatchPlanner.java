package app.morphe.extension.shared.patches.toolkit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Pure-Java batch-slicing and Safe Local Clean verification rules shared between
 * the Android toolkit UI/scanner and offline unit tests.
 */
public final class ToolkitBatchPlanner {

    public static final long DEFAULT_RESERVE_BYTES = 5L * 1024L * 1024L * 1024L;
    public static final long MIN_RESERVE_BYTES = 2L * 1024L * 1024L * 1024L;

    private ToolkitBatchPlanner() {}

    /** Photos' own value of {@code remote_media.upload_status} for a complete, full-quality upload. */
    public static final int UPLOAD_STATUS_FULL_QUALITY = 100;

    /**
     * Query that finds a re-uploaded copy good enough to trash its original: present, not in trash,
     * free of quota and uploaded completely (placeholder and preview rows do not count).
     */
    public static String confirmedCopyQuery(Predicate<String> hasRemoteMediaColumn) {
        StringBuilder sql = new StringBuilder("SELECT 1 FROM remote_media WHERE dedup_key = ? AND state = 0");
        if (hasRemoteMediaColumn.test("upload_status")) {
            sql.append(" AND upload_status = ").append(UPLOAD_STATUS_FULL_QUALITY);
        }
        if (hasRemoteMediaColumn.test("trash_timestamp")) {
            sql.append(" AND (trash_timestamp IS NULL OR trash_timestamp = 0)");
        }
        if (hasRemoteMediaColumn.test("quota_charged_bytes")) {
            sql.append(" AND (quota_charged_bytes IS NULL OR quota_charged_bytes = 0)");
        }
        return sql.append(" LIMIT 1").toString();
    }

    public static final class BatchSelection {
        public final List<Integer> selectedIndices;
        public final long totalBytes;
        public final int skippedAlreadyDone;
        public final int skippedTooLarge;

        public BatchSelection(List<Integer> selectedIndices, long totalBytes,
                              int skippedAlreadyDone, int skippedTooLarge) {
            this.selectedIndices = selectedIndices;
            this.totalBytes = totalBytes;
            this.skippedAlreadyDone = skippedAlreadyDone;
            this.skippedTooLarge = skippedTooLarge;
        }
    }

    public enum LocalCleanVerdict {
        SAFE_TO_DELETE("Verified backed up & free quota"),
        BLOCKED_NOT_BACKED_UP("Not yet backed up in remote_media"),
        BLOCKED_UPLOAD_IN_PROGRESS("Upload still in queue or incomplete"),
        BLOCKED_TRASH_EXISTS("Copied original still exists in Cloud Trash"),
        BLOCKED_STILL_QUOTA_CONSUMING("Still consuming cloud quota");

        public final String reason;

        LocalCleanVerdict(String reason) {
            this.reason = reason;
        }
    }

    /**
     * Computes a safe cumulative export budget given current free device bytes,
     * safety reserve, and an optional user-selected cap (0 = auto-fit free space).
     */
    public static long computeSafeBatchBudgetBytes(long freeDeviceBytes, long reserveBytes, long customCapBytes) {
        long effectiveReserve = Math.max(MIN_RESERVE_BYTES, reserveBytes);
        long usable = Math.max(0L, freeDeviceBytes - effectiveReserve);
        if (customCapBytes > 0L) {
            return Math.min(usable, customCapBytes);
        }
        return usable;
    }

    /**
     * Greedily packs items in caller order (e.g. highest quota / size first) without
     * exceeding {@code budgetBytes}, skipping already-exported items and oversized outliers.
     */
    public static BatchSelection selectBatchIndices(long[] itemSizes,
                                                      boolean[] skipAlreadyDone,
                                                      long budgetBytes,
                                                      int maxCount) {
        List<Integer> picked = new ArrayList<>();
        if (itemSizes == null || itemSizes.length == 0 || budgetBytes <= 0L) {
            return new BatchSelection(picked, 0L, 0, 0);
        }
        int limit = maxCount > 0 ? maxCount : Integer.MAX_VALUE;
        long sum = 0L;
        int alreadyDone = 0;
        int tooLarge = 0;

        for (int i = 0; i < itemSizes.length; i++) {
            if (picked.size() >= limit) break;
            if (skipAlreadyDone != null && i < skipAlreadyDone.length && skipAlreadyDone[i]) {
                alreadyDone++;
                continue;
            }
            long sz = Math.max(0L, itemSizes[i]);
            if (sz > budgetBytes) {
                tooLarge++;
                continue;
            }
            if (sum + sz <= budgetBytes) {
                picked.add(i);
                sum += sz;
            }
        }
        return new BatchSelection(picked, sum, alreadyDone, tooLarge);
    }

    /**
     * Evaluates whether a local file inside {@code Pictures/GooglePhotos_Export}
     * can be safely deleted without risking data loss or keeping quota-charged duplicates.
     */
    public static LocalCleanVerdict evaluateLocalCleanCandidate(boolean hasActiveRemote,
                                                                boolean hasRemoteTrashForKey,
                                                                boolean hasPendingUpload,
                                                                int remoteWidth,
                                                                int remoteHeight,
                                                                long remoteSizeBytes,
                                                                long remoteQuotaBytes,
                                                                boolean allowQuotaConsuming) {
        if (hasPendingUpload) {
            return LocalCleanVerdict.BLOCKED_UPLOAD_IN_PROGRESS;
        }
        if (hasRemoteTrashForKey) {
            return LocalCleanVerdict.BLOCKED_TRASH_EXISTS;
        }
        if (!hasActiveRemote || (remoteWidth <= 0 && remoteHeight <= 0 && remoteSizeBytes <= 0L)) {
            return LocalCleanVerdict.BLOCKED_NOT_BACKED_UP;
        }
        if (!allowQuotaConsuming && remoteQuotaBytes > 0L) {
            return LocalCleanVerdict.BLOCKED_STILL_QUOTA_CONSUMING;
        }
        return LocalCleanVerdict.SAFE_TO_DELETE;
    }

    /**
     * Parses the total entity length from an HTTP {@code Content-Range} header
     * (e.g. {@code bytes 0-999/1000} or {@code bytes *\/1000}). Returns {@code -1} if unknown.
     */
    public static long parseContentRangeTotal(String contentRangeHeader) {
        if (contentRangeHeader == null) return -1L;
        int slash = contentRangeHeader.lastIndexOf('/');
        if (slash < 0 || slash + 1 >= contentRangeHeader.length()) return -1L;
        String tail = contentRangeHeader.substring(slash + 1).trim();
        if (tail.isEmpty() || "*".equals(tail)) return -1L;
        try {
            long total = Long.parseLong(tail);
            return total > 0L ? total : -1L;
        } catch (NumberFormatException ignored) {
            return -1L;
        }
    }

    /**
     * Determines download completion using authoritative HTTP response framing
     * ({@code serverTotal} from {@code Content-Length}/{@code Content-Range} or clean EOF on
     * chunked responses), avoiding infinite loops when SQLite {@code size_bytes} differs.
     */
    public static boolean isTransferComplete(long totalWritten, long serverTotal, boolean cleanEof) {
        if (totalWritten <= 0L) return false;
        if (serverTotal > 0L) {
            return totalWritten >= serverTotal;
        }
        return cleanEof;
    }
}
