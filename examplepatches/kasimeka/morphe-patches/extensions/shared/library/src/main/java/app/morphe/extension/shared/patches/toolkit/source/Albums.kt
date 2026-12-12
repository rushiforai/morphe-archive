package app.morphe.extension.shared.patches.toolkit.source

import android.database.sqlite.SQLiteDatabase
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.COLLECTIONS
import app.morphe.extension.shared.patches.toolkit.ENVELOPES
import app.morphe.extension.shared.patches.toolkit.PhotosDb
import app.morphe.extension.shared.patches.toolkit.REMOTE_MEDIA

/** The account's albums for the album picker: own albums, then shared ones. */
internal object Albums {
    private const val KEY_PREFIX = 8
    private const val NOT_HIDDEN = "AND (is_hidden = 0 OR is_hidden IS NULL)"

    fun inDb(db: SQLiteDatabase): List<PhotosAlbum> =
        (own(db) + shared(db)).distinctBy { it.key }.ifEmpty { unnamed(db) }

    private fun own(db: SQLiteDatabase): List<PhotosAlbum> {
        if (!PhotosDb.hasTable(db, COLLECTIONS)) {
            return emptyList()
        }
        val has = { column: String -> PhotosDb.hasColumn(db, COLLECTIONS, column) }
        val title = if (has("title_text")) "coalesce(title_text, title)" else "title"
        val hidden = if (has("is_hidden")) NOT_HIDDEN else ""
        val items = if (has("total_items")) "total_items" else "0"
        val sql =
            "SELECT collection_media_key, $title as album_title, $items" +
                " FROM collections WHERE album_title IS NOT NULL AND album_title != '' $hidden" +
                " ORDER BY album_title COLLATE NOCASE ASC"
        return titled(db, sql, COLLECTIONS)
    }

    private fun shared(db: SQLiteDatabase): List<PhotosAlbum> {
        if (!PhotosDb.hasTable(db, ENVELOPES)) {
            return emptyList()
        }
        val hidden = if (PhotosDb.hasColumn(db, ENVELOPES, "is_hidden")) NOT_HIDDEN else ""
        val count =
            if (PhotosDb.hasColumn(db, ENVELOPES, "total_item_count")) "total_item_count" else "0"
        val sql =
            "SELECT media_key, title, $count" +
                " FROM envelopes WHERE title IS NOT NULL AND title != '' $hidden" +
                " ORDER BY title COLLATE NOCASE ASC"
        return titled(db, sql, ENVELOPES)
    }

    private fun titled(db: SQLiteDatabase, sql: String, table: String): List<PhotosAlbum> =
        runCatching {
                db.rawQuery(sql, null).use { c ->
                    buildList {
                        while (c.moveToNext()) {
                            val key = c.getString(0)
                            val title = c.getString(1)?.trim()
                            if (key != null && !title.isNullOrEmpty()) {
                                add(PhotosAlbum(key, title, c.getInt(2)))
                            }
                        }
                    }
                }
            }
            .onFailure { Logger.printException({ "Error querying $table table" }, it) }
            .getOrDefault(emptyList())

    // Without collection or envelope rows, the album ids referenced by library rows still work.
    private fun unnamed(db: SQLiteDatabase): List<PhotosAlbum> {
        if (!PhotosDb.hasTable(db, REMOTE_MEDIA)) {
            return emptyList()
        }
        return runCatching {
                db.rawQuery(
                        "SELECT DISTINCT collection_id FROM remote_media WHERE collection_id IS NOT NULL AND collection_id != ''",
                        null,
                    )
                    .use { c ->
                        buildList {
                            while (c.moveToNext()) {
                                c.getString(0)
                                    ?.takeIf { it.isNotEmpty() }
                                    ?.let {
                                        add(PhotosAlbum(it, "Album (${it.take(KEY_PREFIX)}…)", 0))
                                    }
                            }
                        }
                    }
            }
            .getOrDefault(emptyList())
    }
}
