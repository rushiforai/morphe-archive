package app.morphe.extension.shared.patches.toolkit

import android.content.ContentUris
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.os.Build
import android.provider.MediaStore
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import java.io.File

/** A candidate local file path or content URI and whether it matched by exact dedup key. */
internal data class LocalMatch(val location: String, val exactDedupMatch: Boolean)

/** Where an item's original lives on this device, by dedup key or filename + capture timestamp. */
internal object LocalMediaPath {
    // Photos builds name the path column differently; query all present ones in priority order.
    private val PATH_COLUMNS = listOf("content_uri", "filepath", "_data", "file_path")
    private val FILE_PATH_COLUMNS = listOf("filepath", "_data", "file_path")
    private const val MAX_DB_ROWS = 8
    private const val MAX_CANDIDATES = 12
    private const val TIMESTAMP_TOLERANCE_MS = 2_000L

    fun resolve(account: AccountInfo?, dedupKey: String?): String? {
        val file = account?.let { File(it.dbPath) }?.takeIf { it.exists() }
        if (file == null || dedupKey.isNullOrEmpty()) {
            return null
        }
        return runCatching { PhotosDb.read(file) { db -> inDb(db, dedupKey) } }.getOrNull()
    }

    /** The path, or content URI, of [dedupKey]'s local file as [db] records it. */
    fun inDb(db: SQLiteDatabase, dedupKey: String): String? =
        fromLocalMedia(db, dedupKey) ?: fromSyncedFolders(db, dedupKey)

    /**
     * The dedup keys of the `local_media` rows whose file path is [path], or null when this Photos
     * build has no path column to ask.
     */
    fun keysAtPath(db: SQLiteDatabase, path: String): List<String>? {
        if (!PhotosDb.hasTable(db, LOCAL_MEDIA)) return null
        val column =
            FILE_PATH_COLUMNS.firstOrNull { PhotosDb.hasColumn(db, LOCAL_MEDIA, it) } ?: return null
        if (!PhotosDb.hasColumn(db, LOCAL_MEDIA, "dedup_key")) return null
        return db.rawQuery(
                "SELECT dedup_key FROM $LOCAL_MEDIA WHERE $column = ? LIMIT $MAX_DB_ROWS",
                arrayOf(path),
            )
            .use { c ->
                buildList {
                    while (c.moveToNext()) {
                        c.getString(0)?.let(::add)
                    }
                }
            }
    }

    /** Cloud upload timestamp (`server_creation_timestamp`) from `remote_media`, or 0 if absent. */
    fun resolveUploadTimestamp(account: AccountInfo?, dedupKey: String?): Long {
        val file = account?.let { File(it.dbPath) }?.takeIf { it.exists() }
        if (file == null || dedupKey.isNullOrEmpty()) return 0L
        return runCatching {
                PhotosDb.read(file) { db ->
                    if (
                        !PhotosDb.hasTable(db, REMOTE_MEDIA) ||
                            !PhotosDb.hasColumn(db, REMOTE_MEDIA, "server_creation_timestamp")
                    ) {
                        return@read 0L
                    }
                    db.rawQuery(
                            "SELECT server_creation_timestamp FROM $REMOTE_MEDIA WHERE dedup_key = ? LIMIT 1",
                            arrayOf(dedupKey),
                        )
                        .use { c -> if (c.moveToFirst()) c.getLong(0) else 0L }
                }
            }
            .getOrDefault(0L)
    }

    /**
     * Ordered, bounded list of local copies to try before downloading from the cloud:
     * 1. Exact `dedup_key` matches in `local_media` (all present URI/path columns).
     * 2. Exact `dedup_key` matches in `synced_folder_media_metadata`.
     * 3. Filename + capture timestamp (±2s) matches in `local_media` (recovers full-quality local
     *    originals when the cloud copy was compressed by Storage Saver with a different dedup key).
     * 4. Android `MediaStore` fallback by `DISPLAY_NAME` + `DATE_TAKEN` (±2s).
     */
    fun findCandidates(
        context: Context,
        account: AccountInfo?,
        item: MediaItem,
        isVideo: Boolean,
    ): List<LocalMatch> {
        val seen = LinkedHashSet<String>()
        val results = ArrayList<LocalMatch>(MAX_CANDIDATES)
        fun add(location: String?, exact: Boolean) {
            if (results.size >= MAX_CANDIDATES) return
            val trimmed = location?.trim().orEmpty()
            if (trimmed.isEmpty() || ItemPipelinePolicy.isExportOutputPath(trimmed)) return
            if (seen.add(trimmed)) {
                results.add(LocalMatch(trimmed, exact))
            }
        }

        val dbFile = account?.let { File(it.dbPath) }?.takeIf { it.exists() }
        if (dbFile != null) {
            runCatching {
                PhotosDb.read(dbFile) { db ->
                    if (!item.dedupKey.isNullOrEmpty()) {
                        allFromLocalMediaByDedup(db, item.dedupKey).forEach { add(it, exact = true) }
                        allFromSyncedFolders(db, item.dedupKey).forEach { add(it, exact = true) }
                    }
                    if (results.size < MAX_CANDIDATES) {
                        allFromLocalMediaByNameAndTime(db, item).forEach { add(it, exact = false) }
                    }
                }
            }
        }

        if (results.size < MAX_CANDIDATES) {
            fromMediaStore(context, item, isVideo).forEach { add(it, exact = false) }
        }
        return results
    }

    private fun fromLocalMedia(db: SQLiteDatabase, dedupKey: String): String? {
        if (!PhotosDb.hasTable(db, LOCAL_MEDIA)) {
            return null
        }
        val column =
            PATH_COLUMNS.firstOrNull { PhotosDb.hasColumn(db, LOCAL_MEDIA, it) } ?: return null
        return PhotosDb.firstString(
                db,
                "SELECT $column FROM local_media WHERE dedup_key = ? LIMIT 1",
                dedupKey,
            )
            ?.takeIf { it.isNotEmpty() }
    }

    private fun fromSyncedFolders(db: SQLiteDatabase, dedupKey: String): String? =
        if (PhotosDb.hasTable(db, "synced_folder_media_metadata")) {
            PhotosDb.firstString(
                    db,
                    "SELECT file_path FROM synced_folder_media_metadata WHERE dedup_key = ? LIMIT 1",
                    dedupKey,
                )
                ?.takeIf { it.isNotEmpty() }
        } else {
            null
        }

    private fun allFromLocalMediaByDedup(db: SQLiteDatabase, dedupKey: String): List<String> {
        if (!PhotosDb.hasTable(db, LOCAL_MEDIA)) return emptyList()
        val cols = PATH_COLUMNS.filter { PhotosDb.hasColumn(db, LOCAL_MEDIA, it) }
        if (cols.isEmpty()) return emptyList()
        val sql = "SELECT ${cols.joinToString(", ")} FROM $LOCAL_MEDIA WHERE dedup_key = ? LIMIT $MAX_DB_ROWS"
        return buildList {
            db.rawQuery(sql, arrayOf(dedupKey)).use { c ->
                while (c.moveToNext()) {
                    for (i in cols.indices) {
                        c.getString(i)?.takeIf { it.isNotEmpty() }?.let(::add)
                    }
                }
            }
        }
    }

    private fun allFromSyncedFolders(db: SQLiteDatabase, dedupKey: String): List<String> {
        if (!PhotosDb.hasTable(db, "synced_folder_media_metadata")) return emptyList()
        return buildList {
            db.rawQuery(
                    "SELECT file_path FROM synced_folder_media_metadata WHERE dedup_key = ? LIMIT $MAX_DB_ROWS",
                    arrayOf(dedupKey),
                )
                .use { c ->
                    while (c.moveToNext()) {
                        c.getString(0)?.takeIf { it.isNotEmpty() }?.let(::add)
                    }
                }
        }
    }

    private fun allFromLocalMediaByNameAndTime(db: SQLiteDatabase, item: MediaItem): List<String> {
        val name = item.filename.trim()
        if (
            name.isEmpty() ||
                name == "Unknown" ||
                item.captureTimestamp <= 0L ||
                !PhotosDb.hasTable(db, LOCAL_MEDIA) ||
                !PhotosDb.hasColumn(db, LOCAL_MEDIA, "capture_timestamp")
        ) {
            return emptyList()
        }
        val pathCol = FILE_PATH_COLUMNS.firstOrNull { PhotosDb.hasColumn(db, LOCAL_MEDIA, it) }
        val selectCols = PATH_COLUMNS.filter { PhotosDb.hasColumn(db, LOCAL_MEDIA, it) }
        if (pathCol == null || selectCols.isEmpty()) return emptyList()

        val lo = (item.captureTimestamp - TIMESTAMP_TOLERANCE_MS).toString()
        val hi = (item.captureTimestamp + TIMESTAMP_TOLERANCE_MS).toString()
        val sql =
            "SELECT ${selectCols.joinToString(", ")} FROM $LOCAL_MEDIA " +
                "WHERE capture_timestamp BETWEEN ? AND ? AND $pathCol LIKE ? ESCAPE '\\' LIMIT $MAX_DB_ROWS"
        val escapedName = name.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        return buildList {
            db.rawQuery(sql, arrayOf(lo, hi, "%/$escapedName")).use { c ->
                while (c.moveToNext()) {
                    for (i in selectCols.indices) {
                        c.getString(i)?.takeIf { it.isNotEmpty() }?.let(::add)
                    }
                }
            }
        }
    }

    private fun fromMediaStore(context: Context, item: MediaItem, isVideo: Boolean): List<String> {
        val name = item.filename.trim()
        if (name.isEmpty() || name == "Unknown" || item.captureTimestamp <= 0L) {
            return emptyList()
        }
        val collection =
            if (isVideo) {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
        val lo = (item.captureTimestamp - TIMESTAMP_TOLERANCE_MS).toString()
        val hi = (item.captureTimestamp + TIMESTAMP_TOLERANCE_MS).toString()
        val projection =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.RELATIVE_PATH)
            } else {
                arrayOf(MediaStore.MediaColumns._ID)
            }
        val selection =
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.DATE_TAKEN} BETWEEN ? AND ?"
        return runCatching {
                buildList {
                    context.contentResolver
                        .query(collection, projection, selection, arrayOf(name, lo, hi), null)
                        ?.use { c ->
                            var count = 0
                            while (c.moveToNext() && count < MAX_DB_ROWS) {
                                val relPath =
                                    if (projection.size > 1) c.getString(1) else null
                                if (ItemPipelinePolicy.isExportOutputPath(relPath)) continue
                                val id = c.getLong(0)
                                add(ContentUris.withAppendedId(collection, id).toString())
                                count++
                            }
                        }
                }
            }
            .getOrDefault(emptyList())
    }
}
