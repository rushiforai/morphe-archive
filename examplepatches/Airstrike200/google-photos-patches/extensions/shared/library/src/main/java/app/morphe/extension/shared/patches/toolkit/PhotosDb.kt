package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Opening Photos' per-account databases, and which tables and columns this Photos build has. */
internal object PhotosDb {
    private val tables = ConcurrentHashMap<String, Boolean>()
    private val columns = ConcurrentHashMap<String, Set<String>>()

    fun accountFile(context: Context, accountId: Int): File =
        context.getDatabasePath("gphotos$accountId.db")

    fun <T> read(file: File, body: (SQLiteDatabase) -> T): T =
        open(file, SQLiteDatabase.OPEN_READONLY).use(body)

    fun <T> write(file: File, body: (SQLiteDatabase) -> T): T =
        open(file, SQLiteDatabase.OPEN_READWRITE).use(body)

    /** A larger page cache and in-memory temp tables for the toolkit's big scans. */
    fun tune(db: SQLiteDatabase) {
        listOf("PRAGMA cache_size = -8000", "PRAGMA temp_store = MEMORY").forEach { pragma ->
            runCatching { db.rawQuery(pragma, null).use { it.moveToFirst() } }
        }
    }

    fun hasTable(db: SQLiteDatabase, table: String): Boolean {
        val key = key(db, table)
        tables[key]?.let {
            return it
        }
        return runCatching {
                exists(
                    db,
                    SqlQuery(
                        "SELECT 1 FROM sqlite_master WHERE type IN ('table','view') AND name=?",
                        listOf(table),
                    ),
                )
            }
            .onSuccess { tables[key] = it }
            .getOrDefault(false)
    }

    fun hasTables(db: SQLiteDatabase, vararg names: String): Boolean = names.all {
        hasTable(db, it)
    }

    fun hasColumn(db: SQLiteDatabase, table: String, column: String): Boolean =
        column.lowercase(Locale.ROOT) in columns(db, table)

    /** Lower-case column names; empty when the table is missing or unreadable. */
    fun columns(db: SQLiteDatabase, table: String): Set<String> =
        columns.getOrPut(key(db, table)) {
            runCatching {
                    db.rawQuery("PRAGMA table_info($table)", null).use { c ->
                        buildSet {
                            while (c.moveToNext()) {
                                c.getString(1)?.let { add(it.lowercase(Locale.ROOT)) }
                            }
                        }
                    }
                }
                .getOrDefault(emptySet())
        }

    fun exists(db: SQLiteDatabase, query: SqlQuery): Boolean =
        db.rawQuery(query.sql, query.args.toTypedArray()).use { it.moveToFirst() }

    /** The first column of the first row, or null when there is no row. */
    fun firstString(db: SQLiteDatabase, sql: String, vararg args: String): String? =
        db.rawQuery(sql, args).use { c -> if (c.moveToFirst()) c.getString(0) else null }

    private fun open(file: File, mode: Int): SQLiteDatabase =
        SQLiteDatabase.openDatabase(
            file.absolutePath,
            null,
            mode or SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING,
        )

    private fun key(db: SQLiteDatabase, table: String) =
        "${db.path}:${table.lowercase(Locale.ROOT)}"
}
