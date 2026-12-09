package app.morphe.extension.shared.patches;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java SQL rewriting helpers for {@link PhotosTimelineFilter}.
 * Separated from Android UI/SharedPreferences code so timeline SQL rules can be unit-tested directly.
 */
public final class TimelineSqlRewriter {

    public static final String DEFAULT_CAMERA_BUCKET_ID = "-1739773001";

    // Matches owner_package_name IN(...) with optional media./local_media. qualifier and whitespace,
    // as emitted by AllMediaQuery (both legacy Lcctu.f "IN(" and v8.3 Laauf "media.owner_package_name IN(").
    private static final Pattern OWNER_PACKAGE_IN_PATTERN = Pattern.compile(
            "(?:(?:media|local_media)\\.)?owner_package_name\\s+IN\\s*\\("
    );

    private TimelineSqlRewriter() {}

    static String neutralizeOwnerPackageBypass(String sql) {
        Matcher matcher = OWNER_PACKAGE_IN_PATTERN.matcher(sql);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            int start = matcher.start();
            String prefix = sql.substring(Math.max(0, start - 6), start).toUpperCase(Locale.ROOT);
            if (prefix.endsWith("NOT ") || prefix.endsWith("NOT\t")) {
                continue;
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement("0=1 AND " + matcher.group()));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    static String joinBuckets(Set<String> bucketIds) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String b : bucketIds) {
            if (b == null || b.trim().isEmpty()) continue;
            if (!first) sb.append(",");
            sb.append(b.trim());
            first = false;
        }
        return sb.toString();
    }

    /**
     * Checks if this query is explicitly scoped to specific folder buckets, the Camera folder,
     * specific media items (e.g. cover thumbnails for device folders via media_store_id), or memories.
     * Non-timeline queries must NEVER be filtered or suppressed by timeline rules.
     */
    public static boolean isFolderQuery(String sql) {
        if (sql == null || sql.isEmpty()) return false;
        if (sql.contains("local_media.bucket_id IN (") ||
            sql.contains("local_media.bucket_id =") ||
            sql.contains("local_media.bucket_id=") ||
            sql.contains("bucket_id IN (") ||
            sql.contains("bucket_id =")) {
            return true;
        }
        if (sql.contains("in_primary_storage IN") ||
            sql.contains("+local_in_camera_folder = 1") ||
            sql.contains("+local_in_camera_folder=1")) {
            return true;
        }
        if (sql.contains("media_store_id =") ||
            sql.contains("media_store_id=") ||
            sql.contains("media_store_id IN") ||
            sql.contains("local_media_store_id =") ||
            sql.contains("local_media_store_id=") ||
            sql.contains("local_media_store_id IN")) {
            return true;
        }
        if (sql.contains("FROM memories") ||
            sql.contains("memories.memory_key IN")) {
            return true;
        }
        // Internal item lookups, sync hydrations, pending edits, and backup upload queue queries
        if (sql.contains("media._id IN") ||
            sql.contains("media._id =") ||
            sql.contains("media._id=") ||
            sql.contains("remote_media.media_key IN") ||
            sql.contains("remote_media.media_key =") ||
            sql.contains("remote_media.media_key=") ||
            sql.contains("WHERE local_media.desired_state") ||
            sql.contains("WHERE local_media.state") ||
            sql.contains("FROM edits WHERE status =") ||
            sql.contains("FROM edits WHERE status=")) {
            return true;
        }
        return false;
    }

    /**
     * Rewrites a timeline SQL query according to the user's selected device folder bucket IDs.
     * Returns the original {@code sql} unmodified if it is null, empty, or a folder-scoped query.
     */
    public static String rewriteTimelineSqlQuery(String sql, Set<String> selectedBuckets) {
        if (sql == null || sql.isEmpty() || isFolderQuery(sql)) {
            return sql;
        }

        Set<String> safeSelected = selectedBuckets != null ? selectedBuckets : Set.of(DEFAULT_CAMERA_BUCKET_ID);
        boolean hideCamera = !safeSelected.contains(DEFAULT_CAMERA_BUCKET_ID);

        Set<String> customNonCamera = new HashSet<>();
        for (String b : safeSelected) {
            if (b != null && !b.trim().isEmpty() && !DEFAULT_CAMERA_BUCKET_ID.equals(b)) {
                customNonCamera.add(b.trim());
            }
        }
        boolean hasCustom = !customNonCamera.isEmpty();

        String result = sql;

        // 1. Always neutralize stock screenshot bypasses so device folders outside Camera
        // (such as com.android.systemui Screenshots) only appear if explicitly selected in Custom Folders (#46, #106).
        result = neutralizeOwnerPackageBypass(result);
        result = result.replace(" OR has_local = 1", "");
        result = result.replace(" OR media.has_local = 1", "");
        result = result.replace(" OR (has_local = 1 AND in_camera_folder = 0)", "");
        result = result.replace(" OR (has_local = 1 AND media.in_camera_folder = 0)", "");
        result = result.replace(" OR (media.has_local = 1 AND media.in_camera_folder = 0)", "");

        String customMatch = null;
        if (hasCustom) {
            String buckets = joinBuckets(customNonCamera);
            customMatch = "(media.dedup_key IN (SELECT dedup_key FROM local_media WHERE bucket_id IN (" + buckets + ") " +
                    "AND (state = 0 OR state IS NULL) " +
                    "AND (desired_state != 2 OR desired_state IS NULL) " +
                    "AND (trash_timestamp IS NULL OR trash_timestamp = 0)) " +
                    "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
                    "AND media.is_deleted = 0)";
        }

        // 2. Hide Camera (#89):
        if (hideCamera) {
            result = result.replace("local_media.in_camera_folder = 1", "local_media.in_camera_folder = -1");
            result = result.replace("local_media.in_camera_folder=1", "local_media.in_camera_folder=-1");
            result = result.replace("+local_in_camera_folder = 1", "+local_in_camera_folder = -1");
            result = result.replace("+local_in_camera_folder=1", "+local_in_camera_folder=-1");
        }

        // 3. Custom Folders (#46):
        if (hasCustom) {
            String buckets = joinBuckets(customNonCamera);

            if (result.contains("+media.is_hidden = 0")) {
                result = result.replace("+media.is_hidden = 0", "(+media.is_hidden = 0 OR " + customMatch + ")");
            } else if (result.contains("media.is_hidden = 0")) {
                result = result.replace("media.is_hidden = 0", "(media.is_hidden = 0 OR " + customMatch + ")");
            } else if (result.contains("+is_hidden = 0")) {
                result = result.replace("+is_hidden = 0", "(+is_hidden = 0 OR " + customMatch + ")");
            } else if (result.contains("is_hidden = 0")) {
                result = result.replace("is_hidden = 0", "(is_hidden = 0 OR " + customMatch + ")");
            }

            if (result.contains("local_media.in_camera_folder = -1")) {
                result = result.replace("local_media.in_camera_folder = -1", "local_media.bucket_id IN (" + buckets + ")");
            } else if (result.contains("local_media.in_camera_folder = 1")) {
                result = result.replace("local_media.in_camera_folder = 1", "(local_media.in_camera_folder = 1 OR local_media.bucket_id IN (" + buckets + "))");
            }
        }

        // 4. Top-level enforcement (#46, #89, #106):
        // Preserve backed-up cloud items as well as pure cloud-only items (has_local = 0)
        // whose remote_media/canonical_media_key link is still syncing, while excluding trashed/deleted items.
        String activeCloudCondition = "(((media.canonical_media_key IS NOT NULL " +
                "AND media.dedup_key IN (SELECT dedup_key FROM remote_media WHERE state = 0)) " +
                "OR (media.has_local = 0 " +
                "AND NOT EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0))) " +
                "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
                "AND media.is_deleted = 0)";
        StringBuilder topLevel = new StringBuilder("(").append(activeCloudCondition);
        if (!hideCamera) {
            Set<String> allAllowedBuckets = new HashSet<>(customNonCamera);
            allAllowedBuckets.add(DEFAULT_CAMERA_BUCKET_ID);
            String cameraFilter = "(media.in_camera_folder = 1 AND media.dedup_key NOT IN (" +
                    "SELECT dedup_key FROM local_media WHERE bucket_id NOT IN (" + joinBuckets(allAllowedBuckets) + ") " +
                    "AND LOWER(COALESCE(folder_name, '')) != 'camera'))";
            topLevel.append(" OR ").append(cameraFilter);
        }
        if (customMatch != null) {
            topLevel.append(" OR ").append(customMatch);
        }
        topLevel.append(")");
        String topLevelFilter = topLevel.toString();

        int andIdx = result.indexOf("burst_media.bucket_id IS NULL AND");
        if (andIdx >= 0) {
            int insertAt = andIdx + "burst_media.bucket_id IS NULL AND".length();
            result = result.substring(0, insertAt) + " " + topLevelFilter + " AND" + result.substring(insertAt);
        } else if (result.contains("burst_media.bucket_id IS NULL")) {
            int insertAt = result.indexOf("burst_media.bucket_id IS NULL") + "burst_media.bucket_id IS NULL".length();
            result = result.substring(0, insertAt) + " AND " + topLevelFilter + result.substring(insertAt);
        } else if (result.contains("media.is_deleted = 0")) {
            int idx = result.indexOf("media.is_deleted = 0") + "media.is_deleted = 0".length();
            result = result.substring(0, idx) + " AND " + topLevelFilter + result.substring(idx);
        }

        return result;
    }
}
