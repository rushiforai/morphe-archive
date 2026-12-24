package app.morphe.extension.shared.patches

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.provider.MediaStore
import app.morphe.extension.shared.Logger

/** Lists the device folders that hold photos or videos, from Photos' database and MediaStore. */
internal object DeviceFolderScanner {
    private const val LOCAL_MEDIA_FOLDERS =
        "SELECT bucket_id, folder_name, filepath, COUNT(*) " +
            "FROM local_media WHERE (state = 0 OR state IS NULL) " +
            "AND (trash_timestamp IS NULL OR trash_timestamp = 0) " +
            "GROUP BY bucket_id"

    private const val BUCKET_COLUMN = 0
    private const val NAME_COLUMN = 1
    private const val PATH_COLUMN = 2
    private const val COUNT_COLUMN = 3

    /** Reads disk; call off the main thread. */
    fun scan(context: Context): List<DeviceFolder> {
        val folders = linkedMapOf(cameraFolder.bucketId to cameraFolder)
        localMediaFolders(context).forEach { folders[it.bucketId] = it }
        mediaStoreFolders(context).forEach {
            folders[it.bucketId] = mergeFolder(folders[it.bucketId], it)
        }
        return folders.values.sortedWith(folderOrder)
    }

    private fun localMediaFolders(context: Context): List<DeviceFolder> =
        runCatching { PhotosDatabases.names(context).flatMap { localMediaFolders(context, it) } }
            .onFailure { Logger.printException({ "Failed to query local_media for folders" }, it) }
            .getOrDefault(emptyList())

    private fun localMediaFolders(context: Context, dbName: String): List<DeviceFolder> {
        val file = context.getDatabasePath(dbName)
        if (!file.exists()) return emptyList()
        return runCatching {
                SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { db
                    ->
                    PhotosDatabases.waitWhenBusy(db)
                    db.rawQuery(LOCAL_MEDIA_FOLDERS, null).use { cursor ->
                        cursor.mapRows(::localMediaFolder)
                    }
                }
            }
            .onFailure {
                Logger.printInfo({ "Failed reading $dbName for device folders" }, it as? Exception)
            }
            .getOrDefault(emptyList())
    }

    private fun localMediaFolder(cursor: Cursor): DeviceFolder? {
        val bucketId = cursor.getString(BUCKET_COLUMN)
        if (bucketId.isNullOrEmpty()) return null
        return deviceFolder(
            bucketId = bucketId,
            name = cursor.getString(NAME_COLUMN),
            path = cursor.getString(PATH_COLUMN),
            itemCount = cursor.getInt(COUNT_COLUMN),
        )
    }

    @Suppress("DEPRECATION") // DATA is the only column with the file's full path
    private fun mediaStoreFolders(context: Context): List<DeviceFolder> =
        runCatching {
                val projection =
                    arrayOf(
                        MediaStore.MediaColumns.BUCKET_ID,
                        MediaStore.MediaColumns.BUCKET_DISPLAY_NAME,
                        MediaStore.MediaColumns.DATA,
                    )
                val type = MediaStore.Files.FileColumns.MEDIA_TYPE
                val selection =
                    "$type=${MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE} " +
                        "OR $type=${MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO}"
                context.contentResolver
                    .query(
                        MediaStore.Files.getContentUri("external"),
                        projection,
                        selection,
                        null,
                        null,
                    )
                    ?.use(::tallyBuckets)
                    .orEmpty()
            }
            .onFailure {
                Logger.printException({ "Failed to query MediaStore device folders" }, it)
            }
            .getOrDefault(emptyList())

    @Suppress("DEPRECATION") // DATA, as above
    private fun tallyBuckets(cursor: Cursor): List<DeviceFolder> {
        val idColumn = cursor.getColumnIndex(MediaStore.MediaColumns.BUCKET_ID)
        val nameColumn = cursor.getColumnIndex(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
        val pathColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
        val tally = BucketTally()
        while (cursor.moveToNext()) {
            val id = cursor.getString(idColumn)
            if (!id.isNullOrEmpty()) {
                tally.add(id, cursor.stringOrNull(pathColumn), cursor.stringOrNull(nameColumn))
            }
        }
        return tally.folders()
    }

    private fun Cursor.stringOrNull(column: Int): String? =
        if (column == -1) null else getString(column)
}

/** One MediaStore bucket: its item count, and the first path and name MediaStore gave for it. */
private data class Bucket(val itemCount: Int, val path: String?, val name: String?)

private fun Bucket.withItem(path: String?, name: String?): Bucket =
    Bucket(itemCount + 1, this.path ?: path, this.name ?: name)

private class BucketTally {
    private val buckets = LinkedHashMap<String, Bucket>()

    fun add(bucketId: String, path: String?, name: String?) {
        buckets[bucketId] = buckets[bucketId]?.withItem(path, name) ?: Bucket(1, path, name)
    }

    fun folders(): List<DeviceFolder> = buckets.mapNotNull { (bucketId, bucket) ->
        deviceFolder(
            bucketId = bucketId,
            name = bucket.name,
            path = bucket.path,
            itemCount = bucket.itemCount,
        )
    }
}
