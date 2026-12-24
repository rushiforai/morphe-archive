package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry
import java.io.File

/**
 * One log line per copy that is not uploading, saying what Photos knows about it: whether its
 * file is indexed under the new key, whether it has a backup item or open requests, and whether
 * the cloud already holds that key. It reads Photos' database only.
 */
internal object UploadDiagnosis {
    fun describe(
        context: Context,
        account: StorageScanner.AccountInfo,
        entries: List<Entry>,
    ): List<String> {
        val file = File(account.dbPath)
        if (!file.exists()) {
            return emptyList()
        }
        return runCatching {
                PhotosDb.read(file) { db ->
                    entries.mapNotNull { entry ->
                        runCatching { line(context, db, entry) }
                            .onFailure {
                                Logger.printException(
                                    { "Could not describe ${entry.sanitizedFilename}" },
                                    it,
                                )
                            }
                            .getOrNull()
                    }
                }
            }
            .onFailure { Logger.printException({ "Could not describe upload state" }, it) }
            .getOrDefault(emptyList())
    }

    private fun line(context: Context, db: SQLiteDatabase, entry: Entry): String? {
        val key = entry.reuploadKey() ?: return null
        val path = (entry.target().file as? CopyFile.At)?.path
        val onDisk =
            when {
                path == null -> "path not recorded"
                File(path).exists() -> "${File(path).length()} B"
                else -> "missing"
            }
        val store =
            path?.let { LocalOriginalTrash.currentBytes(context, it) }?.let { "$it B" } ?: "no row"
        return "Upload detail ${entry.sanitizedFilename}: file $onDisk, MediaStore $store, " +
            "Photos' local row for the file: ${indexed(db, path, key, entry.item.dedupKey)}, " +
            "for the new key: ${LocalMediaPath.inDb(db, key)?.let { "present" } ?: "none"}, " +
            "backup item: ${backupItem(db, key)}, requests: ${requests(db, key)}, " +
            "cloud rows for the new key: ${cloud(db, key)}"
    }

    private fun indexed(db: SQLiteDatabase, path: String?, newKey: String, oldKey: String): String {
        val keys = path?.let { LocalMediaPath.keysAtPath(db, it) } ?: return "unknown"
        return when {
            keys.isEmpty() -> "none"
            newKey in keys -> "new key"
            oldKey in keys -> "old key, not hashed again yet"
            else -> "another key"
        }
    }

    private fun backupItem(db: SQLiteDatabase, key: String): String {
        if (!PhotosDb.hasTable(db, "backup_item_status")) return "unknown"
        return PhotosDb.firstString(
                db,
                "SELECT state FROM backup_item_status WHERE dedup_key = ? LIMIT 1",
                key,
            )
            ?.let { "state $it" } ?: "none"
    }

    private fun requests(db: SQLiteDatabase, key: String): String {
        if (!PhotosDb.hasTable(db, "upload_requests")) return "unknown"
        var open = 0
        var cancelled = 0
        db.rawQuery(
                "SELECT cancellation_type, COUNT(*) FROM upload_requests WHERE dedup_key = ? " +
                    "GROUP BY cancellation_type",
                arrayOf(key),
            )
            .use { c ->
                while (c.moveToNext()) {
                    if (c.getInt(0) == 0) open += c.getInt(1) else cancelled += c.getInt(1)
                }
            }
        return "$open open, $cancelled cancelled"
    }

    private fun cloud(db: SQLiteDatabase, key: String): String {
        val columns = listOf("state", "quota_charged_bytes", "trash_timestamp")
        if (
            !PhotosDb.hasTable(db, REMOTE_MEDIA) ||
                columns.any { !PhotosDb.hasColumn(db, REMOTE_MEDIA, it) }
        ) {
            return "unknown"
        }
        val rows = mutableListOf<String>()
        db.rawQuery(
                "SELECT state, quota_charged_bytes, " +
                    "(trash_timestamp IS NOT NULL AND trash_timestamp != 0) " +
                    "FROM $REMOTE_MEDIA WHERE dedup_key = ? LIMIT $MAX_CLOUD_ROWS",
                arrayOf(key),
            )
            .use { c ->
                while (c.moveToNext()) {
                    rows.add(
                        "state ${c.getInt(0)}, quota ${c.getLong(1)} B, " +
                            "trashed ${c.getInt(2) != 0}"
                    )
                }
            }
        return if (rows.isEmpty()) "none" else rows.joinToString(prefix = "[", postfix = "]")
    }

    private const val MAX_CLOUD_ROWS = 3
}
