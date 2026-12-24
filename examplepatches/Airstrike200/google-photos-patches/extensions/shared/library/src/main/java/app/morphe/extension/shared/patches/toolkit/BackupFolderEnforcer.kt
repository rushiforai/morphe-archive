package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.media.MediaScannerConnection
import android.os.Environment
import android.util.Base64
import app.morphe.extension.shared.Logger
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean

/**
 * What Safe Offload reads from and asks of Photos about the export folder: the copies' dedup keys,
 * their upload and trash state, and keeping the folder out of auto backup.
 */
internal object BackupFolderEnforcer {
    private const val EXPORT_FOLDER_NAME = "GooglePhotos_Export"
    private const val QUERY_BATCH = 200
    private const val CONTENT_SCHEME = "content://"
    private const val ACTIVE = "state = 0 AND (trash_timestamp IS NULL OR trash_timestamp = 0)"
    private const val SCAN_BATCH = 200
    private const val READ_BUFFER = 256 * 1024
    private const val TASK_OK = 200
    private const val RESCAN_MIN_INTERVAL_MS = 10L * 60L * 1000L
    private const val FILES_RESCAN_MIN_INTERVAL_MS = 2L * 60L * 1000L
    private const val FOLDER_TASK =
        "com.google.android.apps.photos.localmedia.ui.ChangeFolderBackupStatusTask"

    private val rescanRunning = AtomicBoolean()
    @Volatile private var lastRescanMs = 0L
    private val filesScanRunning = AtomicBoolean()
    @Volatile private var lastFilesScanMs = 0L

    @JvmStatic
    fun exportFolder(): File =
        File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            EXPORT_FOLDER_NAME,
        )

    /** Photos' dedup key: URL-safe base64 of the SHA-1 of the file bytes, without padding. */
    @JvmStatic
    @Throws(IOException::class)
    fun dedupKeyOf(file: File): String {
        val digest = MessageDigest.getInstance("SHA-1")
        val buffer = ByteArray(READ_BUFFER)
        file.inputStream().use { input ->
            var read = input.read(buffer)
            while (read != -1) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        return Base64.encodeToString(
            digest.digest(),
            Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP,
        )
    }

    /** Every key gets a state; a key Photos has no row for is NOT_QUEUED. */
    @JvmStatic
    fun uploadStates(
        account: StorageScanner.AccountInfo,
        keys: Collection<String>,
    ): Map<String, UploadState> {
        val states = keys.associateWithTo(HashMap()) { UploadState.NOT_QUEUED }
        read(account, "upload states") { db ->
            keys.chunked(QUERY_BATCH).forEach { batch ->
                val args = batch.toTypedArray()
                val keyIn = "dedup_key IN (${placeholders(batch.size)})"
                db.rawQuery("SELECT dedup_key, state FROM backup_item_status WHERE $keyIn", args)
                    .use { c ->
                        while (c.moveToNext()) {
                            states[c.getString(0)] = UploadState.ofBackupItemState(c.getInt(1))
                        }
                    }
                db.rawQuery(
                        "SELECT DISTINCT dedup_key FROM upload_requests WHERE $keyIn AND cancellation_type = 0",
                        args,
                    )
                    .use { c ->
                        while (c.moveToNext()) {
                            val key = c.getString(0)
                            if (states[key] != UploadState.UPLOADED) {
                                states[key] = UploadState.REQUESTED
                            }
                        }
                    }
            }
        }
        return states
    }

    /**
     * The cloud originals, still charging quota, of the given dedup keys, keyed by dedup key. A
     * [filenames] entry names its item (the row has no name worth showing in the queue).
     */
    @JvmStatic
    fun cloudOriginals(
        account: StorageScanner.AccountInfo,
        keys: Collection<String>,
        filenames: Map<String, String> = emptyMap(),
    ): Map<String, StorageScanner.MediaItem> {
        val found = HashMap<String, StorageScanner.MediaItem>()
        read(account, "cloud originals") { db ->
            keys.forEach { key ->
                db.rawQuery(
                        "SELECT COALESCE(NULLIF(remote_media_key, ''), media_key) FROM remote_media " +
                            "WHERE dedup_key = ? AND state = 0 AND quota_charged_bytes > 0 " +
                            "AND trash_timestamp IS NULL LIMIT 1",
                        arrayOf(key),
                    )
                    .use { c ->
                        if (c.moveToFirst()) {
                            found[key] =
                                StorageScanner.MediaItem(
                                    key,
                                    c.getString(0),
                                    filenames[key].orEmpty(),
                                    0L,
                                    0L,
                                    0L,
                                    null,
                                    0L,
                                    0,
                                    0,
                                    0L,
                                    false,
                                    false,
                                    false,
                                    "",
                                    0.0,
                                    0.0,
                                    "",
                                )
                        }
                    }
            }
        }
        return found
    }

    /** Keys with an active remote row and no quota charged: uploads that did not use storage. */
    @JvmStatic
    fun verifiedWithoutQuota(
        account: StorageScanner.AccountInfo,
        keys: Collection<String>,
    ): Set<String> =
        keysWhere(account, keys, "state = 0 AND quota_charged_bytes = 0", "remote upload state")

    /**
     * What Photos' database says about each target: whether the original is active in the cloud,
     * its own row trashed, or where its local file should be; whether the copy is active in the
     * cloud; and the favourite, archive and own albums of each. Empty when the database could not
     * be read.
     */
    @JvmStatic
    fun readCloud(
        account: StorageScanner.AccountInfo,
        targets: Collection<OffloadTarget>,
    ): Map<OffloadTarget, CloudReading> {
        var seen = emptyMap<OffloadTarget, CloudReading>()
        read(account, "offload targets") { db ->
            val cloudCopies =
                matching(
                    db,
                    REMOTE_MEDIA,
                    "$ACTIVE AND quota_charged_bytes = 0",
                    targets.map { it.copy },
                )
            seen = targets.associateWith {
                CloudReading(
                    original =
                        when (OriginalRows.classify(it.original, it.row, remoteRows(db, it))) {
                            CloudOriginal.ACTIVE -> OriginalRecord.InCloud
                            CloudOriginal.TRASHED -> OriginalRecord.Trashed
                            CloudOriginal.ABSENT ->
                                localRecord(LocalMediaPath.inDb(db, it.original))
                        },
                    copy = presence(it.copy in cloudCopies),
                    library = LibraryReading(library(db, it.original), library(db, it.copy)),
                )
            }
        }
        return seen
    }

    /**
     * Re-uploads go through manual backup, which needs no folder selection. Auto backup of the
     * export folder makes Photos recompute backup status over every file in it on each upload step,
     * which starves the uploader, so the folder is kept out of auto backup.
     */
    @JvmStatic
    fun keepOutOfAutoBackup(context: Context) {
        val folder = exportFolder()
        runCatching {
                val task =
                    Class.forName(FOLDER_TASK)
                        .getConstructor(String::class.java, Boolean::class.javaPrimitiveType)
                        .newInstance(folder.absolutePath, false)
                val done =
                    StorageScanner.getTaskStatusCode(StorageScanner.runTaskSync(context, task)) ==
                        TASK_OK
                Logger.printInfo {
                    "${if (done) "Removed" else "Could not remove"} $folder from auto backup"
                }
            }
            .onFailure {
                Logger.printException({ "Could not remove $folder from auto backup" }, it)
            }
    }

    /**
     * Rewriting a file in place changes its bytes, but MediaStore keeps serving the old size and
     * mtime, so Photos never re-indexes or uploads it. A scan updates the cached row; Photos then
     * notices the change and recomputes the dedup key. At most one scan runs, and not more than
     * every ten minutes.
     */
    @JvmStatic
    fun rescanFolder(context: Context?, folder: File?) {
        if (context == null || folder == null) {
            return
        }
        val now = System.currentTimeMillis()
        if (
            now - lastRescanMs < RESCAN_MIN_INTERVAL_MS || !rescanRunning.compareAndSet(false, true)
        ) {
            return
        }
        lastRescanMs = now
        Thread({ scan(context, folder) }, "MorpheMediaRescan").start()
    }

    /**
     * The same rescan for just [files], wherever they are, so a big folder is not walked for a few
     * rewritten files. At most one runs, and not more than every two minutes unless [force].
     */
    fun rescanFiles(context: Context?, files: Collection<File>, force: Boolean = false) {
        if (context == null || files.isEmpty()) {
            return
        }
        val now = System.currentTimeMillis()
        if (!force && now - lastFilesScanMs < FILES_RESCAN_MIN_INTERVAL_MS) {
            return
        }
        if (!filesScanRunning.compareAndSet(false, true)) {
            return
        }
        lastFilesScanMs = now
        val paths = files.filter(File::isFile).map(File::getAbsolutePath)
        Thread({ scanFiles(context, paths) }, "MorpheMediaRescan").start()
    }

    private fun scanFiles(context: Context, paths: List<String>) {
        try {
            paths.chunked(SCAN_BATCH).forEach {
                MediaScannerConnection.scanFile(context, it.toTypedArray(), null, null)
            }
            Logger.printInfo { "Requested a rescan of ${paths.size} files" }
        } catch (e: RuntimeException) {
            Logger.printException({ "Could not rescan ${paths.size} files" }, e)
        } finally {
            filesScanRunning.set(false)
        }
    }

    private fun scan(context: Context, folder: File) {
        runCatching {
                val files =
                    folder.listFiles().orEmpty().filter(File::isFile).map(File::getAbsolutePath)
                files.chunked(SCAN_BATCH).forEach {
                    MediaScannerConnection.scanFile(context, it.toTypedArray(), null, null)
                }
                Logger.printInfo { "Requested a rescan of ${files.size} files in $folder" }
            }
            .onFailure { Logger.printException({ "Could not rescan $folder" }, it) }
        rescanRunning.set(false)
    }

    private fun keysWhere(
        account: StorageScanner.AccountInfo,
        keys: Collection<String>,
        condition: String,
        what: String,
    ): Set<String> {
        var matched = emptySet<String>()
        read(account, what) { db -> matched = matching(db, REMOTE_MEDIA, condition, keys) }
        return matched
    }

    private fun matching(
        db: SQLiteDatabase,
        table: String,
        condition: String,
        keys: Collection<String>,
    ): Set<String> {
        val matched = HashSet<String>()
        keys.distinct().chunked(QUERY_BATCH).forEach { batch ->
            val sql =
                "SELECT dedup_key FROM $table WHERE $condition AND dedup_key IN (${placeholders(batch.size)})"
            db.rawQuery(sql, batch.toTypedArray()).use { c ->
                while (c.moveToNext()) {
                    matched.add(c.getString(0))
                }
            }
        }
        return matched
    }

    // The rows with the original's dedup key, and the row its trash went by, each placed in the
    // library or an album the way RemoteKeys picks the row a trash goes by.
    private fun remoteRows(db: SQLiteDatabase, target: OffloadTarget): List<RemoteRow> {
        val byKey =
            when (val row = target.row) {
                is OriginalRow.Server ->
                    SqlQuery(" OR media_key = ? OR remote_media_key = ?", listOf(row.key, row.key))
                OriginalRow.ByDedupKey -> SqlQuery("", emptyList())
            }
        val album = LibraryRows.albumRow(db) ?: "0"
        val sql =
            "SELECT media_key, remote_media_key, dedup_key, state, trash_timestamp, $album AS album " +
                "FROM remote_media WHERE dedup_key = ?${byKey.sql}"
        return db.rawQuery(sql, (listOf(target.original) + byKey.args).toTypedArray()).use { c ->
            generateSequence { c.takeIf { it.moveToNext() } }
                .map {
                    RemoteRow(
                        keys = setOfNotNull(it.getString(0), it.getString(1)),
                        dedupKey = it.getString(2).orEmpty(),
                        status =
                            RowStanding.fromRow(
                                it.getInt(it.getColumnIndexOrThrow("state")),
                                it.getLong(it.getColumnIndexOrThrow("trash_timestamp")),
                            ),
                        place =
                            if (it.getInt(it.getColumnIndexOrThrow("album")) == 0) {
                                RowPlace.LIBRARY
                            } else {
                                RowPlace.ALBUM
                            },
                    )
                }
                .toList()
        }
    }

    // Shared albums are left out: their items live in shared_media, and the copy is not put back.
    private fun library(db: SQLiteDatabase, dedupKey: String): LibraryState {
        val flag = { column: String ->
            PhotosDb.hasColumn(db, REMOTE_MEDIA, column) &&
                PhotosDb.firstString(
                    db,
                    "SELECT 1 FROM remote_media WHERE dedup_key = ? AND $ACTIVE AND $column = 1 LIMIT 1",
                    dedupKey,
                ) != null
        }
        return LibraryState(flag("is_favorite"), flag("is_archived"), albums(db, dedupKey))
    }

    private fun albums(db: SQLiteDatabase, dedupKey: String): Set<AlbumKey> {
        if (!PhotosDb.hasTable(db, COLLECTIONS)) {
            return emptySet()
        }
        val sql =
            "SELECT DISTINCT collection_id FROM remote_media WHERE dedup_key = ? AND $ACTIVE " +
                "AND collection_id IN (SELECT collection_media_key FROM collections)"
        return db.rawQuery(sql, arrayOf(dedupKey)).use { c ->
            generateSequence { c.takeIf { it.moveToNext() } }
                .mapNotNull { it.getString(0)?.ifEmpty { null }?.let(::AlbumKey) }
                .toSet()
        }
    }

    private fun localRecord(path: String?): OriginalRecord =
        when {
            path == null -> OriginalRecord.Missing
            path.startsWith(CONTENT_SCHEME) -> OriginalRecord.LocalContent(path)
            else -> OriginalRecord.LocalFile(path)
        }

    private fun presence(present: Boolean): Presence =
        if (present) Presence.PRESENT else Presence.GONE

    private fun read(
        account: StorageScanner.AccountInfo,
        what: String,
        body: (SQLiteDatabase) -> Unit,
    ) {
        // Read-only; a failure is logged and leaves whatever the caller collected so far.
        runCatching {
                SQLiteDatabase.openDatabase(account.dbPath, null, SQLiteDatabase.OPEN_READONLY)
                    .use(body)
            }
            .onFailure { Logger.printException({ "Could not read $what" }, it) }
    }

    private fun placeholders(count: Int): String = List(count) { "?" }.joinToString(",")
}
