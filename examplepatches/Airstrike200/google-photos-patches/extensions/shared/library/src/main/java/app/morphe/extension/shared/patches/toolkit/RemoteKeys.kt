package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import java.util.IdentityHashMap

/**
 * The ids Photos knows an item by: its server media key when it has been backed up, else its local
 * media row. Photos' own `local:` keys never count as server keys.
 */
internal object RemoteKeys {
    private const val LOCAL_PREFIX = "local:"
    private val LOCAL_ROW_TABLES = listOf(MEDIA, LOCAL_LOCKED_MEDIA, REMOTE_LOCKED_MEDIA)

    /** The server media key of each item that has one; items without one are absent. */
    fun resolve(context: Context?, accountId: Int, items: List<MediaItem>): Map<MediaItem, String> {
        val file = context?.let { PhotosDb.accountFile(it, accountId) }?.takeIf { it.exists() }
        if (file == null || items.isEmpty()) {
            return emptyMap()
        }
        return runCatching {
                PhotosDb.read(file) { db ->
                    items
                        .mapNotNull { item -> keyOf(db, item)?.let { item to it } }
                        .toMap(IdentityHashMap())
                }
            }
            .onFailure { Logger.printException({ "Could not resolve server media keys" }, it) }
            .getOrDefault(emptyMap())
    }

    /** The local media row id of each item on this device; items without one are absent. */
    fun localIds(context: Context?, accountId: Int, items: List<MediaItem>): Map<MediaItem, Long> {
        val file = context?.let { PhotosDb.accountFile(it, accountId) }?.takeIf { it.exists() }
        if (file == null || items.isEmpty()) {
            return emptyMap()
        }
        return runCatching {
                PhotosDb.read(file) { db ->
                    items
                        .mapNotNull { item ->
                            item.dedupKey
                                .trim()
                                .takeIf { it.isNotEmpty() }
                                ?.let { localId(db, it) }
                                ?.let { item to it }
                        }
                        .toMap(IdentityHashMap())
                }
            }
            .onFailure { Logger.printException({ "Error resolving media ids from database" }, it) }
            .getOrDefault(emptyMap())
    }

    private fun localId(db: SQLiteDatabase, dedupKey: String): Long? =
        LOCAL_ROW_TABLES.filter { PhotosDb.hasTable(db, it) }
            .firstNotNullOfOrNull { table ->
                // A media row of an item that is only on the server has no local file; Photos
                // resolves its id to a `local:` key it then cannot find.
                val local = table == MEDIA && PhotosDb.hasColumn(db, MEDIA, "has_local")
                val onDevice = if (local) " AND has_local = 1" else ""
                runCatching {
                        db.rawQuery(
                                "SELECT _id FROM $table WHERE dedup_key = ?$onDevice LIMIT 1",
                                arrayOf(dedupKey),
                            )
                            .use { c -> if (c.moveToFirst()) c.getLong(0) else null }
                    }
                    .getOrNull()
            }

    private fun keyOf(db: SQLiteDatabase, item: MediaItem): String? {
        val dedupKey = item.dedupKey.trim()
        val byDedup =
            if (dedupKey.isEmpty()) {
                emptySequence()
            } else {
                sequenceOf(
                    { library(db, dedupKey) },
                    { canonical(db, dedupKey) },
                    { shared(db, dedupKey) },
                    { locked(db, dedupKey) },
                )
            }
        return (byDedup + sequenceOf({ ownKey(db, item.mediaKey) }))
            .mapNotNull { lookup -> runCatching(lookup).getOrNull()?.let(::serverKey) }
            .firstOrNull()
    }

    // Prefer the library row over album rows, and the canonical row among those.
    private fun library(db: SQLiteDatabase, dedupKey: String): String? {
        if (!PhotosDb.hasTable(db, REMOTE_MEDIA)) {
            return null
        }
        return PhotosDb.firstString(
            db,
            "SELECT ${keyColumn(db, REMOTE_MEDIA)} FROM remote_media WHERE dedup_key = ? " +
                "${LibraryRows.libraryFirst(db)}LIMIT 1",
            dedupKey,
        )
    }

    private fun canonical(db: SQLiteDatabase, dedupKey: String): String? =
        if (PhotosDb.hasTable(db, MEDIA) && PhotosDb.hasColumn(db, MEDIA, "canonical_media_key")) {
            PhotosDb.firstString(
                db,
                "SELECT canonical_media_key FROM media WHERE dedup_key = ? AND canonical_media_key IS NOT NULL AND canonical_media_key != '' AND canonical_media_key NOT LIKE 'local:%' LIMIT 1",
                dedupKey,
            )
        } else {
            null
        }

    private fun shared(db: SQLiteDatabase, dedupKey: String): String? =
        if (
            PhotosDb.hasTable(db, SHARED_MEDIA) &&
                PhotosDb.hasColumn(db, SHARED_MEDIA, REMOTE_MEDIA_KEY)
        ) {
            PhotosDb.firstString(
                db,
                "SELECT remote_media_key FROM shared_media WHERE dedup_key = ? AND remote_media_key IS NOT NULL AND remote_media_key != '' AND remote_media_key NOT LIKE 'local:%' LIMIT 1",
                dedupKey,
            )
        } else {
            null
        }

    private fun locked(db: SQLiteDatabase, dedupKey: String): String? =
        if (PhotosDb.hasTable(db, REMOTE_LOCKED_MEDIA)) {
            PhotosDb.firstString(
                db,
                "SELECT ${keyColumn(db, REMOTE_LOCKED_MEDIA)} FROM remote_locked_media WHERE dedup_key = ? LIMIT 1",
                dedupKey,
            )
        } else {
            null
        }

    // The item's own key counts only when a library or locked row on the server carries it.
    private fun ownKey(db: SQLiteDatabase, mediaKey: String?): String? {
        val key = mediaKey?.trim()?.takeIf { serverKey(it) != null } ?: return null
        val checks =
            listOf(REMOTE_MEDIA, REMOTE_LOCKED_MEDIA)
                .filter { PhotosDb.hasTable(db, it) }
                .map { table ->
                    val hasRemote = PhotosDb.hasColumn(db, table, REMOTE_MEDIA_KEY)
                    val byRemote = if (hasRemote) " OR remote_media_key = ?" else ""
                    SqlQuery(
                        "SELECT 1 FROM $table WHERE media_key = ?$byRemote LIMIT 1",
                        if (byRemote.isEmpty()) listOf(key) else listOf(key, key),
                    )
                }
        return key.takeIf { checks.any { PhotosDb.exists(db, it) } }
    }

    private fun keyColumn(db: SQLiteDatabase, table: String): String =
        if (PhotosDb.hasColumn(db, table, REMOTE_MEDIA_KEY)) SERVER_KEY else "media_key"

    private fun serverKey(raw: String): String? =
        raw.trim().takeIf { it.isNotEmpty() && !it.startsWith(LOCAL_PREFIX) }
}
