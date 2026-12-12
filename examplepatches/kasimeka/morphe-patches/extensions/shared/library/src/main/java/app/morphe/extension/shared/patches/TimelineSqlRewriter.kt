package app.morphe.extension.shared.patches

/**
 * Rewrites Google Photos timeline SQL for the folder filter. Pure string logic, kept apart from
 * PhotosTimelineFilter so the rules run in JVM tests.
 */
object TimelineSqlRewriter {
    const val DEFAULT_CAMERA_BUCKET_ID = "-1739773001"

    private const val LOCAL_CAMERA = "local_media.in_camera_folder = 1"
    private const val LOCAL_CAMERA_TIGHT = "local_media.in_camera_folder=1"
    private const val LOCAL_CAMERA_OFF = "local_media.in_camera_folder = -1"
    private const val LOCAL_CAMERA_OFF_TIGHT = "local_media.in_camera_folder=-1"
    private const val PLUS_CAMERA = "+local_in_camera_folder = 1"
    private const val PLUS_CAMERA_TIGHT = "+local_in_camera_folder=1"
    private const val PLUS_CAMERA_OFF = "+local_in_camera_folder = -1"
    private const val PLUS_CAMERA_OFF_TIGHT = "+local_in_camera_folder=-1"
    private const val NOT_CAMERA_FOLDER = "LOWER(COALESCE(folder_name, '')) != 'camera'"
    private const val BURST_FILTER = "burst_media.bucket_id IS NULL"
    private const val NOT_DELETED = "media.is_deleted = 0"

    private const val LOCAL_ROW_ALIVE =
        "(state = 0 OR state IS NULL) " +
            "AND (desired_state != 2 OR desired_state IS NULL) " +
            "AND (trash_timestamp IS NULL OR trash_timestamp = 0)"

    private const val MEDIA_ALIVE =
        "(media.trash_timestamp IS NULL OR media.trash_timestamp = 0) AND $NOT_DELETED"

    private const val ACTIVE_CLOUD_CONDITION =
        "(((media.canonical_media_key IS NOT NULL " +
            "AND media.dedup_key IN (SELECT dedup_key FROM remote_media WHERE state = 0)) " +
            "OR (media.has_local = 0 " +
            "AND NOT EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0))) " +
            "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
            "AND $NOT_DELETED)"

    private const val DATE_HEADER_FILTERS =
        "(media.is_hidden = 0) " +
            "AND (media.trash_timestamp IS NULL OR media.trash_timestamp = 0) " +
            "AND NOT (media.has_local = 0 AND EXISTS (SELECT 1 FROM remote_media rm WHERE rm.dedup_key = media.dedup_key AND rm.state != 0)) " +
            "AND media.is_archived = 0 " +
            "AND $NOT_DELETED "

    private const val DATE_HEADER_GROUPING =
        "GROUP BY media.date_header_utc_timestamp ORDER BY media.date_header_utc_timestamp ASC"

    // The stock AllMediaQuery date-header aggregation (Photos 8.3, Laatm.f).
    private const val BASE_DATE_HEADER_QUERY =
        "SELECT date_header_utc_timestamp, COUNT(*) AS count " +
            "FROM media LEFT JOIN burst_media USING (dedup_key) " +
            "WHERE $BURST_FILTER " +
            "AND $DATE_HEADER_FILTERS" +
            "AND (burst_media.is_primary != 0 OR burst_media.is_primary IS NULL) " +
            DATE_HEADER_GROUPING

    private const val BASE_DATE_HEADER_QUERY_NO_BURST =
        "SELECT date_header_utc_timestamp, COUNT(*) AS count " +
            "FROM media " +
            "WHERE $DATE_HEADER_FILTERS" +
            DATE_HEADER_GROUPING

    // media./local_media.-qualified owner_package_name IN(...) emitted by AllMediaQuery (v8.3).
    private val OWNER_PACKAGE_IN = Regex("""(?:media|local_media)\.owner_package_name\s+IN\s*\(""")
    private val ENDS_WITH_NOT = Regex("""(?is).*\bNOT\s+""")
    private val NUMERIC_ID = Regex("""-?\d+""")
    private const val NOT_LOOKBEHIND = 8

    // Stock screenshot bypasses that would leak folders outside the selection (#46, #106).
    private val SCREENSHOT_BYPASSES =
        listOf(
            " OR has_local = 1",
            " OR media.has_local = 1",
            " OR (has_local = 1 AND in_camera_folder = 0)",
            " OR (has_local = 1 AND media.in_camera_folder = 0)",
            " OR (media.has_local = 1 AND media.in_camera_folder = 0)",
        )

    private val IS_HIDDEN_FORMS =
        listOf("+media.is_hidden = 0", "media.is_hidden = 0", "+is_hidden = 0", "is_hidden = 0")

    private val SHOW_SELECTED_CAMERA_OFF =
        listOf(
            LOCAL_CAMERA to LOCAL_CAMERA_OFF,
            LOCAL_CAMERA_TIGHT to LOCAL_CAMERA_OFF,
            PLUS_CAMERA to PLUS_CAMERA_OFF,
            PLUS_CAMERA_TIGHT to PLUS_CAMERA_OFF_TIGHT,
        )

    private val HIDE_SELECTED_CAMERA_OFF =
        listOf(
            LOCAL_CAMERA to LOCAL_CAMERA_OFF,
            LOCAL_CAMERA_TIGHT to LOCAL_CAMERA_OFF_TIGHT,
            PLUS_CAMERA to PLUS_CAMERA_OFF,
            PLUS_CAMERA_TIGHT to PLUS_CAMERA_OFF_TIGHT,
        )

    // Folder, Camera, item, memory and internal lookups that timeline rules must never touch.
    private val NON_TIMELINE_MARKERS =
        listOf(
            "local_media.bucket_id IN (",
            "local_media.bucket_id =",
            "local_media.bucket_id=",
            "bucket_id IN (",
            "bucket_id =",
            "in_primary_storage IN",
            PLUS_CAMERA,
            PLUS_CAMERA_TIGHT,
            "media_store_id =",
            "media_store_id=",
            "media_store_id IN",
            "local_media_store_id =",
            "local_media_store_id=",
            "local_media_store_id IN",
            "FROM memories",
            "memories.memory_key IN",
            "media._id IN",
            "media._id =",
            "media._id=",
            "remote_media.media_key IN",
            "remote_media.media_key =",
            "remote_media.media_key=",
            "WHERE local_media.desired_state",
            "WHERE local_media.state",
            "FROM edits WHERE status =",
            "FROM edits WHERE status=",
        )

    private enum class FilterMode {
        SHOW_SELECTED,
        HIDE_SELECTED_KEEP_STOCK,
        HIDE_SELECTED_SHOW_ALL,
    }

    private data class HiddenFolders(val ids: Set<String>) {
        val hidesCamera = DEFAULT_CAMERA_BUCKET_ID in ids
        val csv = ids.joinToString(",")
    }

    @JvmStatic
    fun buildDateHeaderQuery(
        hasBurstMedia: Boolean,
        buckets: Set<String?>?,
        excludeMode: Boolean,
        autoShowAllUnbacked: Boolean,
    ): String {
        val base = if (hasBurstMedia) BASE_DATE_HEADER_QUERY else BASE_DATE_HEADER_QUERY_NO_BURST
        return rewriteTimelineSqlQuery(base, buckets, excludeMode, autoShowAllUnbacked) ?: base
    }

    @JvmStatic
    fun isFolderQuery(sql: String?): Boolean =
        !sql.isNullOrEmpty() && NON_TIMELINE_MARKERS.any { it in sql }

    /** Rewrites [sql] in "Show selected folders" mode. */
    @JvmStatic
    fun rewriteTimelineSqlQuery(sql: String?, selectedBuckets: Set<String?>?): String? =
        rewriteTimelineSqlQuery(sql, selectedBuckets, false, true)

    /**
     * Rewrites a timeline query for the folder filter (#46, #89, #106, #110). [buckets] are the
     * shown folders, or the hidden ones when [excludeMode] is set; then [autoShowAllUnbacked] also
     * shows new unbacked local folders instead of keeping stock visibility. Null, empty and
     * non-timeline queries come back unchanged.
     */
    @JvmStatic
    fun rewriteTimelineSqlQuery(
        sql: String?,
        buckets: Set<String?>?,
        excludeMode: Boolean,
        autoShowAllUnbacked: Boolean,
    ): String? {
        if (sql.isNullOrEmpty() || isFolderQuery(sql)) return sql
        val mode =
            when {
                !excludeMode -> FilterMode.SHOW_SELECTED
                autoShowAllUnbacked -> FilterMode.HIDE_SELECTED_SHOW_ALL
                else -> FilterMode.HIDE_SELECTED_KEEP_STOCK
            }
        return when (mode) {
            FilterMode.SHOW_SELECTED ->
                showSelected(
                    sql,
                    buckets?.let(::sanitizeBuckets) ?: setOf(DEFAULT_CAMERA_BUCKET_ID),
                )
            FilterMode.HIDE_SELECTED_KEEP_STOCK ->
                hideSelectedKeepStock(sql, HiddenFolders(sanitizeBuckets(buckets)))
            FilterMode.HIDE_SELECTED_SHOW_ALL ->
                hideSelectedShowAll(sql, HiddenFolders(sanitizeBuckets(buckets)))
        }
    }

    private fun showSelected(sql: String, selected: Set<String>): String {
        val hideCamera = DEFAULT_CAMERA_BUCKET_ID !in selected
        val custom = selected.filterTo(HashSet()) { it != DEFAULT_CAMERA_BUCKET_ID }
        val customList = custom.joinToString(",")
        val customMatch =
            if (custom.isEmpty()) {
                null
            } else {
                "(media.dedup_key IN (SELECT dedup_key FROM local_media WHERE bucket_id IN ($customList) " +
                    "AND $LOCAL_ROW_ALIVE) AND $MEDIA_ALIVE)"
            }
        val withoutBypasses =
            SCREENSHOT_BYPASSES.fold(neutralizeOwnerPackageBypass(sql)) { acc, bypass ->
                acc.replace(bypass, "")
            }
        val cameraHandled =
            if (hideCamera) {
                replaceAll(withoutBypasses, SHOW_SELECTED_CAMERA_OFF)
            } else {
                withoutBypasses
            }
        val result =
            if (customMatch == null) {
                cameraHandled
            } else {
                includeCustomFolders(cameraHandled, customMatch, customList)
            }
        val cameraFilter =
            if (hideCamera) {
                ""
            } else {
                val allowed =
                    HashSet(custom).apply { add(DEFAULT_CAMERA_BUCKET_ID) }.joinToString(",")
                " OR (media.in_camera_folder = 1 AND media.dedup_key NOT IN (" +
                    "SELECT dedup_key FROM local_media WHERE bucket_id NOT IN ($allowed) " +
                    "AND $NOT_CAMERA_FOLDER))"
            }
        val customFilter = customMatch?.let { " OR $it" }.orEmpty()
        return injectTopLevelFilter(result, "($ACTIVE_CLOUD_CONDITION$cameraFilter$customFilter)")
    }

    private fun includeCustomFolders(sql: String, customMatch: String, customList: String): String {
        val inCustom = "local_media.bucket_id IN ($customList)"
        return replaceFirstForm(
            bypassIsHidden(sql, customMatch),
            listOf(
                LOCAL_CAMERA_OFF to inCustom,
                LOCAL_CAMERA_OFF_TIGHT to inCustom,
                LOCAL_CAMERA to "($LOCAL_CAMERA OR $inCustom)",
                LOCAL_CAMERA_TIGHT to "($LOCAL_CAMERA_TIGHT OR $inCustom)",
            ),
        )
    }

    // Stock visibility minus the hidden folders.
    private fun hideSelectedKeepStock(sql: String, hidden: HiddenFolders): String {
        if (hidden.ids.isEmpty()) return sql
        val result = if (hidden.hidesCamera) replaceAll(sql, HIDE_SELECTED_CAMERA_OFF) else sql
        return injectTopLevelFilter(result, notHiddenLocal(hidden))
    }

    // A true blocklist: every non-hidden local folder shows, including new unbacked ones.
    private fun hideSelectedShowAll(sql: String, hidden: HiddenFolders): String {
        val hiddenBuckets =
            if (hidden.ids.isEmpty()) "" else " AND bucket_id NOT IN (${hidden.csv})"
        val hiddenCamera = if (hidden.hidesCamera) " AND $NOT_CAMERA_FOLDER" else ""
        val nonHiddenLocalMatch =
            "(media.dedup_key IN (SELECT dedup_key FROM local_media WHERE " +
                "$LOCAL_ROW_ALIVE$hiddenBuckets$hiddenCamera) AND $MEDIA_ALIVE)"
        val localCameraReplacement = localCameraReplacement(hidden)
        val localReplaced =
            bypassIsHidden(sql, nonHiddenLocalMatch)
                .replace(LOCAL_CAMERA, localCameraReplacement)
                .replace(LOCAL_CAMERA_TIGHT, localCameraReplacement)
        val result =
            if (hidden.hidesCamera) {
                localReplaced
                    .replace(PLUS_CAMERA, PLUS_CAMERA_OFF)
                    .replace(PLUS_CAMERA_TIGHT, PLUS_CAMERA_OFF_TIGHT)
            } else {
                localReplaced
            }
        return injectTopLevelFilter(result, showAllTopLevel(hidden, nonHiddenLocalMatch))
    }

    private fun localCameraReplacement(hidden: HiddenFolders): String {
        if (hidden.ids.isEmpty()) return "1=1"
        val camera =
            if (hidden.hidesCamera) {
                " AND LOWER(COALESCE(local_media.folder_name, '')) != 'camera'"
            } else {
                ""
            }
        return "(local_media.bucket_id NOT IN (${hidden.csv})$camera)"
    }

    private fun showAllTopLevel(hidden: HiddenFolders, nonHiddenLocalMatch: String): String {
        val stockCamera =
            if (hidden.hidesCamera) {
                ""
            } else {
                " OR (media.in_camera_folder = 1 AND media.has_local = 1)"
            }
        val allowedBase = "($ACTIVE_CLOUD_CONDITION OR $nonHiddenLocalMatch$stockCamera)"
        return if (hidden.ids.isEmpty()) {
            allowedBase
        } else {
            "($allowedBase AND ${notHiddenLocal(hidden)})"
        }
    }

    private fun notHiddenLocal(hidden: HiddenFolders): String {
        val inHidden = "bucket_id IN (${hidden.csv})"
        val hiddenWhere =
            if (hidden.hidesCamera) {
                "($inHidden OR LOWER(COALESCE(folder_name, '')) = 'camera')"
            } else {
                inHidden
            }
        // Guards local Camera items lacking a local_media row, while keeping cloud-only backups
        // (has_local = 0) and Xiaomi DCIM subfolders whose local_media row is outside Camera.
        val cameraGuard =
            if (hidden.hidesCamera) {
                " AND NOT (media.has_local = 1 AND media.in_camera_folder = 1" +
                    " AND NOT EXISTS (SELECT 1 FROM local_media lm WHERE lm.dedup_key = media.dedup_key))"
            } else {
                ""
            }
        return "(media.dedup_key NOT IN (SELECT dedup_key FROM local_media WHERE " +
            "$hiddenWhere AND $LOCAL_ROW_ALIVE)$cameraGuard)"
    }

    private fun sanitizeBuckets(buckets: Set<String?>?): Set<String> =
        buckets.orEmpty().mapNotNullTo(HashSet()) { bucket ->
            bucket?.trim()?.takeIf { NUMERIC_ID.matches(it) }
        }

    private fun bypassIsHidden(sql: String, matchClause: String): String =
        IS_HIDDEN_FORMS.firstOrNull { it in sql }?.let { sql.replace(it, "($it OR $matchClause)") }
            ?: sql

    private fun replaceAll(sql: String, replacements: List<Pair<String, String>>): String =
        replacements.fold(sql) { acc, (from, to) -> acc.replace(from, to) }

    private fun replaceFirstForm(sql: String, forms: List<Pair<String, String>>): String =
        forms.firstOrNull { (from, _) -> from in sql }?.let { (from, to) -> sql.replace(from, to) }
            ?: sql

    private fun injectTopLevelFilter(sql: String, topLevelFilter: String): String {
        val burstAnd = "$BURST_FILTER AND"
        return when {
            burstAnd in sql -> {
                val at = sql.indexOf(burstAnd) + burstAnd.length
                sql.substring(0, at) + " " + topLevelFilter + " AND" + sql.substring(at)
            }
            BURST_FILTER in sql -> {
                val at = sql.indexOf(BURST_FILTER) + BURST_FILTER.length
                sql.substring(0, at) + " AND " + topLevelFilter + sql.substring(at)
            }
            NOT_DELETED in sql -> {
                val at = sql.lastIndexOf(NOT_DELETED) + NOT_DELETED.length
                sql.substring(0, at) + " AND " + topLevelFilter + sql.substring(at)
            }
            else -> {
                sql
            }
        }
    }

    private fun neutralizeOwnerPackageBypass(sql: String): String =
        OWNER_PACKAGE_IN.replace(sql) { match ->
            val start = match.range.first
            val prefix = sql.substring(maxOf(0, start - NOT_LOOKBEHIND), start)
            if (ENDS_WITH_NOT.matches(prefix)) match.value else "0=1 AND ${match.value}"
        }
}
