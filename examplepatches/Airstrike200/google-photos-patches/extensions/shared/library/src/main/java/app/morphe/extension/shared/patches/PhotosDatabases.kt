package app.morphe.extension.shared.patches

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

/** Photos' own `gphotos*.db` files, opened beside Photos while it runs. */
internal object PhotosDatabases {
    fun names(context: Context): List<String> =
        context.databaseList().orEmpty().filter { it.startsWith("gphotos") && it.endsWith(".db") }

    /** Waits up to 3 s for Photos' own writers instead of failing with SQLITE_BUSY. */
    fun waitWhenBusy(db: SQLiteDatabase) {
        runCatching { db.rawQuery("PRAGMA busy_timeout = 3000", null).use { it.moveToFirst() } }
    }
}

/** Reads each row with [read], keeping the non-null results. */
internal fun <T : Any> Cursor.mapRows(read: (Cursor) -> T?): List<T> {
    val rows = ArrayList<T>()
    while (moveToNext()) {
        read(this)?.let { rows.add(it) }
    }
    return rows
}
