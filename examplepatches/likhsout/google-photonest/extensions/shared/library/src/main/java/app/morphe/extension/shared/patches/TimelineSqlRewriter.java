package app.morphe.extension.shared.patches;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure-Java SQL rewriting helpers for {@link PhotosTimelineFilter}. */
public final class TimelineSqlRewriter {

    public static final String DEFAULT_CAMERA_BUCKET_ID = "-1739773001";

    private static final Pattern OWNER_PACKAGE_IN_PATTERN = Pattern.compile(
            "(?:(?:media|local_media)\\.)?owner_package_name\\s+IN\\s*\\(");
    private static final Pattern TRASH_QUERY_PATTERN = Pattern.compile(
            "(?i)(?:trash_timestamp\\s*(?:>|!=|<>|IS\\s+NOT\\s+NULL)|is_trashed\\s*=\\s*1|\\b(?:state|desired_state)\\s*=\\s*2\\b)");

    private static final String LOCAL_MEDIA_ACTIVE =
            "(state = 0 OR state IS NULL) AND (desired_state != 2 OR desired_state IS NULL) AND (trash_timestamp IS NULL OR trash_timestamp = 0)";

    // Every test against local_media / remote_media below is a keyed lookup for the row at hand
    // (EXISTS ... dedup_key = media.dedup_key). The earlier IN (SELECT dedup_key FROM ...) form made
    // SQLite read the whole table once per query, which added seconds to screens that run many
    // small queries, such as Collections after a cold start.
    private static final String ACTIVE_CLOUD_CONDITION = "(((media.canonical_media_key IS NOT NULL "
            + "AND EXISTS (SELECT 1 FROM remote_media rma WHERE rma.dedup_key = media.dedup_key AND rma.state = 0)) "
            + "OR (media.has_local = 0 "
            + "AND NOT EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0))) "
            + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) AND media.is_deleted = 0)";

    public static final String BASE_DATE_HEADER_QUERY =
            "SELECT date_header_utc_timestamp, COUNT(*) AS count "
            + "FROM media LEFT JOIN burst_media USING (dedup_key) "
            + "WHERE burst_media.bucket_id IS NULL "
            + "AND (media.is_hidden = 0) "
            + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) "
            + "AND NOT (media.has_local = 0 AND EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0)) "
            + "AND media.is_archived = 0 AND media.is_deleted = 0 "
            + "AND (burst_media.is_primary != 0 OR burst_media.is_primary IS NULL) "
            + "GROUP BY media.date_header_utc_timestamp ORDER BY media.date_header_utc_timestamp ASC";

    public static final String BASE_DATE_HEADER_QUERY_NO_BURST =
            "SELECT date_header_utc_timestamp, COUNT(*) AS count "
            + "FROM media WHERE (media.is_hidden = 0) "
            + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) "
            + "AND NOT (media.has_local = 0 AND EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0)) "
            + "AND media.is_archived = 0 AND media.is_deleted = 0 "
            + "GROUP BY media.date_header_utc_timestamp ORDER BY media.date_header_utc_timestamp ASC";

    private static final String[] FOLDER_QUERY_TOKENS = {
        "local_media.bucket_id IN (", "local_media.bucket_id =", "local_media.bucket_id=",
        "bucket_id IN (", "bucket_id =", "in_primary_storage IN",
        "+local_in_camera_folder = 1", "+local_in_camera_folder=1",
        "media_store_id =", "media_store_id=", "media_store_id IN",
        "local_media_store_id =", "local_media_store_id=", "local_media_store_id IN",
        "FROM memories", "memories.memory_key IN",
        "media._id IN", "media._id =", "media._id=",
        "remote_media.media_key IN", "remote_media.media_key =", "remote_media.media_key=",
        "WHERE local_media.desired_state", "WHERE local_media.state",
        "FROM edits WHERE status =", "FROM edits WHERE status="
    };

    private static final String[] HAS_LOCAL_BYPASSES = {
        " OR has_local = 1", " OR media.has_local = 1",
        " OR (has_local = 1 AND in_camera_folder = 0)",
        " OR (has_local = 1 AND media.in_camera_folder = 0)",
        " OR (media.has_local = 1 AND media.in_camera_folder = 0)"
    };

    private static final String[] IS_HIDDEN_TARGETS = {
        "+media.is_hidden = 0", "media.is_hidden = 0", "+is_hidden = 0", "is_hidden = 0"
    };

    private TimelineSqlRewriter() {}

    public static String buildDateHeaderQuery(boolean hasBurstMedia, Set<String> buckets,
                                              boolean excludeMode, boolean autoShowAllUnbacked) {
        return rewriteTimelineSqlQuery(hasBurstMedia ? BASE_DATE_HEADER_QUERY : BASE_DATE_HEADER_QUERY_NO_BURST,
                buckets, excludeMode, autoShowAllUnbacked);
    }

    private static Set<String> sanitizeBuckets(Set<String> buckets) {
        Set<String> clean = new HashSet<>();
        if (buckets == null) return clean;
        for (String b : buckets) {
            if (b != null) {
                String t = b.trim();
                if (!t.isEmpty() && t.matches("-?\\d+")) clean.add(t);
            }
        }
        return clean;
    }

    private static String bypassIsHidden(String sql, String matchClause) {
        for (String target : IS_HIDDEN_TARGETS) {
            if (sql.contains(target)) return sql.replace(target, "(" + target + " OR " + matchClause + ")");
        }
        return sql;
    }

    private static String replaceCameraFlag(String sql, String localMediaRep, boolean disableLocalCamera) {
        if (localMediaRep != null) {
            sql = sql.replace("local_media.in_camera_folder = 1", localMediaRep)
                     .replace("local_media.in_camera_folder=1", localMediaRep);
        }
        if (disableLocalCamera) {
            sql = sql.replace("+local_in_camera_folder = 1", "+local_in_camera_folder = -1")
                     .replace("+local_in_camera_folder=1", "+local_in_camera_folder=-1");
        }
        return sql;
    }

    private static String injectTopLevelFilter(String sql, String topLevelFilter) {
        int andIdx = sql.indexOf("burst_media.bucket_id IS NULL AND");
        if (andIdx >= 0) {
            int at = andIdx + "burst_media.bucket_id IS NULL AND".length();
            return sql.substring(0, at) + " " + topLevelFilter + " AND" + sql.substring(at);
        }
        int baseIdx = sql.indexOf("burst_media.bucket_id IS NULL");
        if (baseIdx >= 0) {
            int at = baseIdx + "burst_media.bucket_id IS NULL".length();
            return sql.substring(0, at) + " AND " + topLevelFilter + sql.substring(at);
        }
        if (sql.contains("media.is_deleted = 0")) {
            int at = sql.lastIndexOf("media.is_deleted = 0") + "media.is_deleted = 0".length();
            return sql.substring(0, at) + " AND " + topLevelFilter + sql.substring(at);
        }
        return sql;
    }

    static String neutralizeOwnerPackageBypass(String sql) {
        Matcher m = OWNER_PACKAGE_IN_PATTERN.matcher(sql);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String prefix = sql.substring(Math.max(0, m.start() - 8), m.start());
            if (!prefix.matches("(?is).*\\bNOT\\s+")) {
                m.appendReplacement(sb, Matcher.quoteReplacement("0=1 AND " + m.group()));
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static String joinBuckets(Set<String> bucketIds) {
        StringBuilder sb = new StringBuilder();
        for (String b : bucketIds) {
            if (b != null && !b.trim().isEmpty()) {
                if (sb.length() > 0) sb.append(',');
                sb.append(b.trim());
            }
        }
        return sb.toString();
    }

    public static boolean isFolderQuery(String sql) {
        if (sql == null || sql.isEmpty()) return false;
        for (String tok : FOLDER_QUERY_TOKENS) if (sql.contains(tok)) return true;
        return TRASH_QUERY_PATTERN.matcher(sql).find();
    }

    public static String rewriteTimelineSqlQuery(String sql, Set<String> selectedBuckets) {
        return rewriteTimelineSqlQuery(sql, selectedBuckets, false, true);
    }

    public static String rewriteTimelineSqlQuery(String sql, Set<String> buckets,
                                                 boolean excludeMode, boolean autoShowAllUnbacked) {
        if (sql == null || sql.isEmpty() || isFolderQuery(sql)) return sql;
        if (excludeMode) return rewriteExcludeMode(sql, buckets, autoShowAllUnbacked);

        Set<String> safeSelected = buckets != null ? sanitizeBuckets(buckets) : Collections.singleton(DEFAULT_CAMERA_BUCKET_ID);
        boolean hideCamera = !safeSelected.contains(DEFAULT_CAMERA_BUCKET_ID);
        Set<String> customNonCamera = new HashSet<>();
        for (String b : safeSelected) if (!DEFAULT_CAMERA_BUCKET_ID.equals(b)) customNonCamera.add(b);
        boolean hasCustom = !customNonCamera.isEmpty();

        String result = neutralizeOwnerPackageBypass(sql);
        for (String bp : HAS_LOCAL_BYPASSES) result = result.replace(bp, "");

        String customMatch = null;
        if (hasCustom) {
            String bucketList = joinBuckets(customNonCamera);
            customMatch = "(EXISTS (SELECT 1 FROM local_media lmc WHERE lmc.dedup_key = media.dedup_key AND lmc.bucket_id IN ("
                    + bucketList + ") AND " + LOCAL_MEDIA_ACTIVE + ") "
                    + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) AND media.is_deleted = 0)";
            result = bypassIsHidden(result, customMatch);
        }

        if (hideCamera) result = replaceCameraFlag(result, "local_media.in_camera_folder = -1", true);
        if (hasCustom) {
            String inBuckets = "local_media.bucket_id IN (" + joinBuckets(customNonCamera) + ")";
            if (result.contains("local_media.in_camera_folder = -1") || result.contains("local_media.in_camera_folder=-1")) {
                result = result.replace("local_media.in_camera_folder = -1", inBuckets)
                               .replace("local_media.in_camera_folder=-1", inBuckets);
            } else {
                result = result.replace("local_media.in_camera_folder = 1", "(local_media.in_camera_folder = 1 OR " + inBuckets + ")")
                               .replace("local_media.in_camera_folder=1", "(local_media.in_camera_folder=1 OR " + inBuckets + ")");
            }
        }

        StringBuilder topLevel = new StringBuilder("(").append(ACTIVE_CLOUD_CONDITION);
        if (!hideCamera) {
            Set<String> allAllowed = new HashSet<>(customNonCamera);
            allAllowed.add(DEFAULT_CAMERA_BUCKET_ID);
            topLevel.append(" OR (media.in_camera_folder = 1 AND NOT EXISTS ("
                    + "SELECT 1 FROM local_media lmo WHERE lmo.dedup_key = media.dedup_key AND lmo.bucket_id NOT IN (" + joinBuckets(allAllowed)
                    + ") AND LOWER(COALESCE(lmo.folder_name, '')) != 'camera'))");
        }
        if (customMatch != null) topLevel.append(" OR ").append(customMatch);
        topLevel.append(')');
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
            if (hideCamera) hiddenWhere = "(" + hiddenWhere + " OR LOWER(COALESCE(folder_name, '')) = 'camera')";
            StringBuilder nh = new StringBuilder("(NOT EXISTS (SELECT 1 FROM local_media lmh WHERE lmh.dedup_key = media.dedup_key AND ")
                    .append(hiddenWhere).append(" AND ").append(LOCAL_MEDIA_ACTIVE).append(')');
            if (hideCamera) {
                nh.append(" AND NOT (media.has_local = 1 AND media.in_camera_folder = 1 "
                        + "AND NOT EXISTS (SELECT 1 FROM local_media lm WHERE lm.dedup_key = media.dedup_key))");
            }
            nh.append(')');
            notHiddenLocal = nh.toString();
        }

        if (!autoShowAllUnbacked) {
            if (!hasHidden) return sql;
            return injectTopLevelFilter(hideCamera ? replaceCameraFlag(sql, "local_media.in_camera_folder = -1", true) : sql, notHiddenLocal);
        }

        StringBuilder lmWhere = new StringBuilder(LOCAL_MEDIA_ACTIVE);
        if (hasHidden) lmWhere.append(" AND bucket_id NOT IN (").append(hiddenCsv).append(')');
        if (hideCamera) lmWhere.append(" AND LOWER(COALESCE(folder_name, '')) != 'camera'");
        String nonHiddenLocalMatch = "(EXISTS (SELECT 1 FROM local_media lmn WHERE lmn.dedup_key = media.dedup_key AND " + lmWhere
                + ") AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) AND media.is_deleted = 0)";

        String result = bypassIsHidden(sql, nonHiddenLocalMatch);
        String camRep = hasHidden
                ? "(local_media.bucket_id NOT IN (" + hiddenCsv + ")"
                        + (hideCamera ? " AND LOWER(COALESCE(local_media.folder_name, '')) != 'camera'" : "") + ")"
                : "1=1";
        result = replaceCameraFlag(result, camRep, hideCamera);

        StringBuilder allowedBase = new StringBuilder("(").append(ACTIVE_CLOUD_CONDITION).append(" OR ").append(nonHiddenLocalMatch);
        if (!hideCamera) allowedBase.append(" OR (media.in_camera_folder = 1 AND media.has_local = 1)");
        allowedBase.append(')');
        return injectTopLevelFilter(result, hasHidden ? "(" + allowedBase + " AND " + notHiddenLocal + ")" : allowedBase.toString());
    }
}
