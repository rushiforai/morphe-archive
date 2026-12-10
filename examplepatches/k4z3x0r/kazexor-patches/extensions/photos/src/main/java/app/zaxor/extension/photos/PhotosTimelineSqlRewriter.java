/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTimelineSqlRewriter.java
// Java / Android API 26+ / Pure-Java v8.3 timeline SQL rewriting helpers for PhotosTimelineFilter
// GPL-3.0 upstream credit: Akash-Sriram/morphe-google-photos@bed01b4c
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.extension.photos;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java SQL rewriting helpers for {@link PhotosTimelineFilter}.
 * Strictly Android API 26+ compatible (zero Java 9+ collection factories).
 */
public final class PhotosTimelineSqlRewriter {

    public static final String DEFAULT_CAMERA_BUCKET_ID = "-1739773001";

    // Matches owner_package_name IN(...) with optional media./local_media. qualifier and whitespace
    // (supports both legacy AllMediaQuery "IN(" and Google Photos v8.3 "media.owner_package_name IN(").
    private static final Pattern OWNER_PACKAGE_IN_PATTERN = Pattern.compile(
            "(?:(?:media|local_media)\\.)?owner_package_name\\s+IN\\s*\\(",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern TRAILING_SQL_NOT_PATTERN = Pattern.compile("(?i)\\bNOT\\s*\\(?$");

    private PhotosTimelineSqlRewriter() {
    }

    /** Computes AOSP MediaStore BUCKET_ID (exact {@code FileUtils.computeBucketId} formula). */
    public static String computeMediaStoreBucketId(String dirPath) {
        if (dirPath == null || dirPath.trim().isEmpty()) return "";
        String norm = dirPath.trim().replace('\\', '/');
        while (norm.endsWith("/") && norm.length() > 1) {
            norm = norm.substring(0, norm.length() - 1);
        }
        return Integer.toString(norm.toLowerCase(Locale.ROOT).hashCode());
    }

    static String neutralizeOwnerPackageBypass(String sql) {
        Matcher matcher = OWNER_PACKAGE_IN_PATTERN.matcher(sql);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            int start = matcher.start();
            String prefix = sql.substring(Math.max(0, start - 16), start);
            if (TRAILING_SQL_NOT_PATTERN.matcher(prefix).find()) {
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
            if (b == null) continue;
            String trimmed = b.trim();
            if (!isSafeBucketId(trimmed)) continue;
            if (!first) sb.append(",");
            sb.append(trimmed);
            first = false;
        }
        return sb.toString();
    }

    public static boolean isSafeBucketId(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > 20) return false;
        int start = raw.charAt(0) == '-' ? 1 : 0;
        if (start == raw.length()) return false;
        for (int i = start; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    /**
     * Checks if this query is explicitly scoped to specific folder buckets, the Camera folder,
     * specific media items (e.g. cover thumbnails via media_store_id), memories, or upload queues.
     * Non-timeline queries must NEVER be filtered or suppressed by timeline rules.
     */
    public static boolean isFolderQuery(String sql) {
        if (sql == null || sql.isEmpty()) return false;
        if (sql.contains("local_media.bucket_id IN (")
                || sql.contains("local_media.bucket_id IN(")
                || sql.contains("local_media.bucket_id =")
                || sql.contains("local_media.bucket_id=")
                || sql.contains("bucket_id IN (")
                || sql.contains("bucket_id IN(")
                || sql.contains("bucket_id =")
                || sql.contains("bucket_id=")) {
            return true;
        }
        if (sql.contains("in_primary_storage IN")) {
            return true;
        }
        if (sql.contains("media_store_id =")
                || sql.contains("media_store_id=")
                || sql.contains("media_store_id IN")
                || sql.contains("local_media_store_id =")
                || sql.contains("local_media_store_id=")
                || sql.contains("local_media_store_id IN")) {
            return true;
        }
        if (sql.contains("FROM memories") || sql.contains("memories.memory_key IN")) {
            return true;
        }
        if (sql.contains("media._id IN")
                || sql.contains("media._id =")
                || sql.contains("media._id=")
                || sql.contains("remote_media.media_key IN")
                || sql.contains("remote_media.media_key =")
                || sql.contains("remote_media.media_key=")
                || sql.contains("WHERE local_media.desired_state")
                || sql.contains("WHERE local_media.state")
                || sql.contains("FROM edits WHERE status =")
                || sql.contains("FROM edits WHERE status=")) {
            return true;
        }
        return false;
    }

    /**
     * Rewrites a timeline SQL query according to the user's selected device folder bucket IDs.
     * Returns {@code sql} unmodified if it is null, empty, or a non-timeline folder/item query.
     */
    public static String rewriteTimelineSqlQuery(String sql, Set<String> selectedBuckets) {
        if (sql == null || sql.isEmpty() || isFolderQuery(sql)) {
            return sql;
        }

        Set<String> safeSelected = selectedBuckets != null
                ? selectedBuckets
                : Collections.singleton(DEFAULT_CAMERA_BUCKET_ID);
        boolean includeCamera = false;
        Set<String> customNonCamera = new LinkedHashSet<>();
        for (String b : safeSelected) {
            if (b != null) {
                String trimmed = b.trim();
                if (!isSafeBucketId(trimmed)) continue;
                if (DEFAULT_CAMERA_BUCKET_ID.equals(trimmed)) {
                    includeCamera = true;
                } else {
                    customNonCamera.add(trimmed);
                }
            }
        }
        boolean hideCamera = !includeCamera;
        boolean hasCustom = !customNonCamera.isEmpty();

        String result = sql;

        // 1. Neutralize stock screenshot bypasses so non-Camera folders appear only when selected
        result = neutralizeOwnerPackageBypass(result);
        result = result.replace(" OR has_local = 1", "");
        result = result.replace(" OR media.has_local = 1", "");
        result = result.replace(" OR (has_local = 1 AND in_camera_folder = 0)", "");
        result = result.replace(" OR (has_local = 1 AND media.in_camera_folder = 0)", "");
        result = result.replace(" OR (media.has_local = 1 AND media.in_camera_folder = 0)", "");

        String customMatch = null;
        if (hasCustom) {
            String buckets = joinBuckets(customNonCamera);
            customMatch = "(media.dedup_key IN (SELECT dedup_key FROM local_media WHERE bucket_id IN (" + buckets + ") "
                    + "AND (state = 0 OR state IS NULL) "
                    + "AND (desired_state != 2 OR desired_state IS NULL) "
                    + "AND (trash_timestamp IS NULL OR trash_timestamp = 0)) "
                    + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) "
                    + "AND media.is_deleted = 0)";
        }

        // 2. Top-level enforcement anchored BEFORE Step 3 injects customMatch (which contains its own
        //    nested media.is_deleted = 0 inside an OR branch), preventing mis-anchored fallback injection.
        String activeCloudCondition = "(((media.canonical_media_key IS NOT NULL "
                + "AND media.dedup_key IN (SELECT dedup_key FROM remote_media WHERE state = 0)) "
                + "OR (media.has_local = 0 "
                + "AND NOT EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0))) "
                + "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) "
                + "AND media.is_deleted = 0)";
        StringBuilder topLevel = new StringBuilder("(").append(activeCloudCondition);
        if (!hideCamera) {
            Set<String> allAllowedBuckets = new LinkedHashSet<>(customNonCamera);
            allAllowedBuckets.add(DEFAULT_CAMERA_BUCKET_ID);
            String cameraFilter = "(media.in_camera_folder = 1 AND media.dedup_key NOT IN ("
                    + "SELECT dedup_key FROM local_media WHERE bucket_id NOT IN (" + joinBuckets(allAllowedBuckets) + ") "
                    + "AND LOWER(COALESCE(folder_name, '')) != 'camera'))";
            topLevel.append(" OR ").append(cameraFilter);
        }
        if (customMatch != null) {
            topLevel.append(" OR ").append(customMatch);
        }
        topLevel.append(")");
        String topLevelFilter = topLevel.toString();

        // 3. Hide Camera when unselected
        if (hideCamera) {
            result = result.replace("local_media.in_camera_folder = 1", "local_media.in_camera_folder = -1");
            result = result.replace("local_media.in_camera_folder=1", "local_media.in_camera_folder=-1");
            result = result.replace("+local_in_camera_folder = 1", "+local_in_camera_folder = -1");
            result = result.replace("+local_in_camera_folder=1", "+local_in_camera_folder=-1");
        }

        // 4. Anchor topLevelFilter to the outer WHERE clause before Step 5 injects nested customMatch clauses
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

        // 5. Custom Folders inclusion (handles both spaced and unspaced SQL predicates)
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
            } else if (result.contains("local_media.in_camera_folder=-1")) {
                result = result.replace("local_media.in_camera_folder=-1", "local_media.bucket_id IN (" + buckets + ")");
            } else if (result.contains("local_media.in_camera_folder = 1")) {
                result = result.replace(
                        "local_media.in_camera_folder = 1",
                        "(local_media.in_camera_folder = 1 OR local_media.bucket_id IN (" + buckets + "))"
                );
            } else if (result.contains("local_media.in_camera_folder=1")) {
                result = result.replace(
                        "local_media.in_camera_folder=1",
                        "(local_media.in_camera_folder=1 OR local_media.bucket_id IN (" + buckets + "))"
                );
            }
        }

        return result;
    }
}
