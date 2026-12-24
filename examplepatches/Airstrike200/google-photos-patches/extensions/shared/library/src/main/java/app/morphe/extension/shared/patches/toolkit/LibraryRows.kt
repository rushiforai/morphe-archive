package app.morphe.extension.shared.patches.toolkit

import android.database.sqlite.SQLiteDatabase

/** How Photos' `remote_media` rows split into the library's and albums'. */
internal object LibraryRows {
    /**
     * SQL true for a row that belongs to an album rather than the library; null when this Photos
     * build has no collections table, so every row is a library row.
     */
    fun albumRow(db: SQLiteDatabase): String? =
        "(collection_id IN (SELECT collection_media_key FROM collections))"
            .takeIf {
                PhotosDb.hasTable(db, COLLECTIONS)
            }

    /** An ORDER BY that puts library rows before album rows, and canonical rows first. */
    fun libraryFirst(db: SQLiteDatabase): String =
        listOfNotNull(
                albumRow(db)?.let { "$it ASC" },
                "is_canonical DESC".takeIf { PhotosDb.hasColumn(db, REMOTE_MEDIA, "is_canonical") },
            )
            .joinToString(", ")
            .let { if (it.isEmpty()) "" else "ORDER BY $it " }
}
