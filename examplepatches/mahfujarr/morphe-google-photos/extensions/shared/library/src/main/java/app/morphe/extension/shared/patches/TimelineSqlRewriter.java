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

    private static final Pattern TRASH_QUERY_PATTERN = Pattern.compile(
            "(?i)(?:trash_timestamp\\s*(?:>|!=|<>|IS\\s+NOT\\s+NULL)|is_trashed\\s*=\\s*1|\\b(?:state|desired_state)\\s*=\\s*2\\b)"
    );

    private static final String ACTIVE_CLOUD_CONDITION = "(((media.canonical_media_key IS NOT NULL " +
            "AND media.dedup_key IN (SELECT dedup_key FROM remote_media WHERE state = 0)) " +
            "OR (media.has_local = 0 " +
            "AND NOT EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0))) " +
            "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
            "AND media.is_deleted = 0)";

    /**
     * Exact stock AllMediaQuery date-header aggregation SQL used by Google Photos' QDH/date-header
     * cache builders (verified against Photos 8.3 AllMediaQuery / Laatm.f).
     */
    public static final String BASE_DATE_HEADER_QUERY =
            "SELECT date_header_utc_timestamp, COUNT(*) AS count " +
            "FROM media LEFT JOIN burst_media USING (dedup_key) " +
            "WHERE burst_media.bucket_id IS NULL " +
            "AND (media.is_hidden = 0) " +
            "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
            "AND NOT (media.has_local = 0 AND EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0)) " +
            "AND media.is_archived = 0 " +
            "AND media.is_deleted = 0 " +
            "AND (burst_media.is_primary != 0 OR burst_media.is_primary IS NULL) " +
            "GROUP BY media.date_header_utc_timestamp " +
            "ORDER BY media.date_header_utc_timestamp ASC";

    public static final String BASE_DATE_HEADER_QUERY_NO_BURST =
            "SELECT date_header_utc_timestamp, COUNT(*) AS count " +
            "FROM media " +
            "WHERE (media.is_hidden = 0) " +
            "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
            "AND NOT (media.has_local = 0 AND EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0)) " +
            "AND media.is_archived = 0 " +
            "AND media.is_deleted = 0 " +
            "GROUP BY media.date_header_utc_timestamp " +
            "ORDER BY media.date_header_utc_timestamp ASC";

    public static String buildDateHeaderQuery(
            boolean hasBurstMedia,
            Set<String> buckets,
            boolean excludeMode,
            boolean autoShowAllUnbacked
    ) {
        String base = hasBurstMedia ? BASE_DATE_HEADER_QUERY : BASE_DATE_HEADER_QUERY_NO_BURST;
        return rewriteTimelineSqlQuery(base, buckets, excludeMode, autoShowAllUnbacked);
    }

    private TimelineSqlRewriter() {}

    private static Set<String> sanitizeBuckets(Set<String> buckets) {
        Set<String> clean = new HashSet<>();
        if (buckets == null) return clean;
        for (String b : buckets) {
            if (b != null) {
                String trimmed = b.trim();
                if (!trimmed.isEmpty() && trimmed.matches("-?\\d+")) {
                    clean.add(trimmed);
                }
            }
        }
        return clean;
    }

    private static String bypassIsHidden(String sql, String matchClause) {
        if (sql.contains("+media.is_hidden = 0")) {
            return sql.replace("+media.is_hidden = 0", "(+media.is_hidden = 0 OR " + matchClause + ")");
        } else if (sql.contains("media.is_hidden = 0")) {
            return sql.replace("media.is_hidden = 0", "(media.is_hidden = 0 OR " + matchClause + ")");
        } else if (sql.contains("+is_hidden = 0")) {
            return sql.replace("+is_hidden = 0", "(+is_hidden = 0 OR " + matchClause + ")");
        } else if (sql.contains("is_hidden = 0")) {
            return sql.replace("is_hidden = 0", "(is_hidden = 0 OR " + matchClause + ")");
        }
        return sql;
    }

    private static String injectTopLevelFilter(String sql, String topLevelFilter) {
        int andIdx = sql.indexOf("burst_media.bucket_id IS NULL AND");
        if (andIdx >= 0) {
            int insertAt = andIdx + "burst_media.bucket_id IS NULL AND".length();
            return sql.substring(0, insertAt) + " " + topLevelFilter + " AND" + sql.substring(insertAt);
        } else if (sql.contains("burst_media.bucket_id IS NULL")) {
            int insertAt = sql.indexOf("burst_media.bucket_id IS NULL") + "burst_media.bucket_id IS NULL".length();
            return sql.substring(0, insertAt) + " AND " + topLevelFilter + sql.substring(insertAt);
        } else if (sql.contains("media.is_deleted = 0")) {
            int idx = sql.lastIndexOf("media.is_deleted = 0") + "media.is_deleted = 0".length();
            return sql.substring(0, idx) + " AND " + topLevelFilter + sql.substring(idx);
        }
        return sql;
    }

    static String neutralizeOwnerPackageBypass(String sql) {
        Matcher matcher = OWNER_PACKAGE_IN_PATTERN.matcher(sql);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            int start = matcher.start();
            String prefix = sql.substring(Math.max(0, start - 8), start);
            if (prefix.matches("(?is).*\\bNOT\\s+")) {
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
        // Trash / recycle bin queries must never be rewritten with timeline active-item filters (#117)
        if (TRASH_QUERY_PATTERN.matcher(sql).find()) {
            return true;
        }
        return false;
    }

    /**
     * Rewrites a timeline SQL query in allowlist ("Show selected folders") mode.
     * Returns the original {@code sql} unmodified if it is null, empty, or a folder-scoped query.
     */
    public static String rewriteTimelineSqlQuery(String sql, Set<String> selectedBuckets) {
        return rewriteTimelineSqlQuery(sql, selectedBuckets, false, true);
    }

    /**
     * Rewrites a timeline SQL query according to the user's folder filter mode (#46, #89, #106, #110).
     *
     * @param sql                 original SQL query from AllMediaQuery
     * @param buckets             checked bucket IDs (allowed list when {@code excludeMode=false},
     *                            hidden list when {@code excludeMode=true})
     * @param excludeMode         {@code false} = Show selected folders (allowlist),
     *                            {@code true} = Hide selected folders (blocklist)
     * @param autoShowAllUnbacked in exclude mode only: {@code true} auto-shows all non-hidden local
     *                            folders including newly created unbacked folders (Option A);
     *                            {@code false} keeps stock default visibility minus hidden folders (Option B)
     */
    public static String rewriteTimelineSqlQuery(
            String sql,
            Set<String> buckets,
            boolean excludeMode,
            boolean autoShowAllUnbacked
    ) {
        if (sql == null || sql.isEmpty() || isFolderQuery(sql)) {
            return sql;
        }

        if (excludeMode) {
            return rewriteExcludeMode(sql, buckets, autoShowAllUnbacked);
        }

        Set<String> safeSelected = buckets != null ? sanitizeBuckets(buckets) : Set.of(DEFAULT_CAMERA_BUCKET_ID);
        boolean hideCamera = !safeSelected.contains(DEFAULT_CAMERA_BUCKET_ID);

        Set<String> customNonCamera = new HashSet<>();
        for (String b : safeSelected) {
            if (!DEFAULT_CAMERA_BUCKET_ID.equals(b)) {
                customNonCamera.add(b);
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
            String bucketList = joinBuckets(customNonCamera);
            customMatch = "(media.dedup_key IN (SELECT dedup_key FROM local_media WHERE bucket_id IN (" + bucketList + ") " +
                    "AND (state = 0 OR state IS NULL) " +
                    "AND (desired_state != 2 OR desired_state IS NULL) " +
                    "AND (trash_timestamp IS NULL OR trash_timestamp = 0)) " +
                    "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
                    "AND media.is_deleted = 0)";
        }

        // 2. Hide Camera (#89):
        if (hideCamera) {
            result = result.replace("local_media.in_camera_folder = 1", "local_media.in_camera_folder = -1");
            result = result.replace("local_media.in_camera_folder=1", "local_media.in_camera_folder = -1");
            result = result.replace("+local_in_camera_folder = 1", "+local_in_camera_folder = -1");
            result = result.replace("+local_in_camera_folder=1", "+local_in_camera_folder=-1");
        }

        // 3. Custom Folders (#46):
        if (hasCustom) {
            String bucketList = joinBuckets(customNonCamera);
            result = bypassIsHidden(result, customMatch);

            if (result.contains("local_media.in_camera_folder = -1")) {
                result = result.replace("local_media.in_camera_folder = -1", "local_media.bucket_id IN (" + bucketList + ")");
            } else if (result.contains("local_media.in_camera_folder=-1")) {
                result = result.replace("local_media.in_camera_folder=-1", "local_media.bucket_id IN (" + bucketList + ")");
            } else if (result.contains("local_media.in_camera_folder = 1")) {
                result = result.replace("local_media.in_camera_folder = 1", "(local_media.in_camera_folder = 1 OR local_media.bucket_id IN (" + bucketList + "))");
            } else if (result.contains("local_media.in_camera_folder=1")) {
                result = result.replace("local_media.in_camera_folder=1", "(local_media.in_camera_folder=1 OR local_media.bucket_id IN (" + bucketList + "))");
            }
        }

        // 4. Top-level enforcement (#46, #89, #106):
        // Preserve backed-up cloud items as well as pure cloud-only items (has_local = 0)
        // whose remote_media/canonical_media_key link is still syncing, while excluding trashed/deleted items.
        StringBuilder topLevel = new StringBuilder("(").append(ACTIVE_CLOUD_CONDITION);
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

        return injectTopLevelFilter(result, topLevel.toString());
    }

    private static String rewriteExcludeMode(String sql, Set<String> hiddenBuckets, boolean autoShowAllUnbacked) {
        Set<String> safeHidden = sanitizeBuckets(hiddenBuckets);
        boolean hideCamera = safeHidden.contains(DEFAULT_CAMERA_BUCKET_ID);
        boolean hasHidden = !safeHidden.isEmpty();
        String hiddenCsv = hasHidden ? joinBuckets(safeHidden) : "";

        String notHiddenLocal = null;
        if (hasHidden) {
            String hiddenWhere = "bucket_id IN (" + hiddenCsv + ")";
            if (hideCamera) {
                hiddenWhere = "(" + hiddenWhere + " OR LOWER(COALESCE(folder_name, '')) = 'camera')";
            }
            StringBuilder nh = new StringBuilder();
            nh.append("(media.dedup_key NOT IN (SELECT dedup_key FROM local_media WHERE ")
                    .append(hiddenWhere)
                    .append(" AND (state = 0 OR state IS NULL)")
                    .append(" AND (desired_state != 2 OR desired_state IS NULL)")
                    .append(" AND (trash_timestamp IS NULL OR trash_timestamp = 0))");
            if (hideCamera) {
                // Guard local Camera items lacking a local_media row while preserving cloud-only backups (has_local = 0)
                // and Xiaomi non-Camera DCIM subfolders whose local_media row is outside Camera.
                nh.append(" AND NOT (media.has_local = 1 AND media.in_camera_folder = 1")
                        .append(" AND NOT EXISTS (SELECT 1 FROM local_media lm WHERE lm.dedup_key = media.dedup_key))");
            }
            nh.append(")");
            notHiddenLocal = nh.toString();
        }

        // Option B: Stock Photos default visibility minus explicitly hidden folders.
        if (!autoShowAllUnbacked) {
            if (!hasHidden) {
                return sql;
            }
            String result = sql;
            if (hideCamera) {
                result = result.replace("local_media.in_camera_folder = 1", "local_media.in_camera_folder = -1");
                result = result.replace("local_media.in_camera_folder=1", "local_media.in_camera_folder=-1");
                result = result.replace("+local_in_camera_folder = 1", "+local_in_camera_folder = -1");
                result = result.replace("+local_in_camera_folder=1", "+local_in_camera_folder=-1");
            }
            return injectTopLevelFilter(result, notHiddenLocal);
        }

        // Option A: True blocklist — auto-show all non-hidden local folders (including newly created unbacked ones)
        // while keeping hidden buckets strictly excluded.
        String result = sql;
        StringBuilder lmWhere = new StringBuilder(
                "(state = 0 OR state IS NULL) " +
                "AND (desired_state != 2 OR desired_state IS NULL) " +
                "AND (trash_timestamp IS NULL OR trash_timestamp = 0)");
        if (hasHidden) {
            lmWhere.append(" AND bucket_id NOT IN (").append(hiddenCsv).append(")");
        }
        if (hideCamera) {
            lmWhere.append(" AND LOWER(COALESCE(folder_name, '')) != 'camera'");
        }
        String nonHiddenLocalMatch = "(media.dedup_key IN (SELECT dedup_key FROM local_media WHERE " + lmWhere + ") " +
                "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
                "AND media.is_deleted = 0)";

        result = bypassIsHidden(result, nonHiddenLocalMatch);

        String localCameraReplacement;
        if (hasHidden) {
            StringBuilder cond = new StringBuilder("(local_media.bucket_id NOT IN (").append(hiddenCsv).append(")");
            if (hideCamera) {
                cond.append(" AND LOWER(COALESCE(local_media.folder_name, '')) != 'camera'");
            }
            cond.append(")");
            localCameraReplacement = cond.toString();
        } else {
            localCameraReplacement = "1=1";
        }
        result = result.replace("local_media.in_camera_folder = 1", localCameraReplacement);
        result = result.replace("local_media.in_camera_folder=1", localCameraReplacement);
        if (hideCamera) {
            result = result.replace("+local_in_camera_folder = 1", "+local_in_camera_folder = -1");
            result = result.replace("+local_in_camera_folder=1", "+local_in_camera_folder=-1");
        }

        StringBuilder allowedBase = new StringBuilder("(")
                .append(ACTIVE_CLOUD_CONDITION)
                .append(" OR ")
                .append(nonHiddenLocalMatch);
        if (!hideCamera) {
            allowedBase.append(" OR (media.in_camera_folder = 1 AND media.has_local = 1)");
        }
        allowedBase.append(")");

        String topLevelFilter = hasHidden
                ? "(" + allowedBase + " AND " + notHiddenLocal + ")"
                : allowedBase.toString();

        return injectTopLevelFilter(result, topLevelFilter);
    }
}
