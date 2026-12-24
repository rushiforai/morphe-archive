package app.morphe.extension.shared.patches

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteStatement
import android.net.Uri
import android.provider.MediaStore
import app.morphe.extension.shared.Logger

/**
 * Rebuilds Photos' cached timeline date headers and counts after the folder choice changes.
 *
 * Photos 8.3+ shows an empty white grid on the first launch after a restart while it rebuilds these
 * caches in the background, so they are refilled right away from the filtered query instead of only
 * being cleared. The headers are computed before the write transaction so Photos' write lock is
 * held for milliseconds only.
 */
internal object TimelineGridCache {
    private const val FIRE_ALARM = "com.google.android.libraries.social.mediamonitor.FIRE_ALARM"
    private const val HEADER_MAP = "header_map"
    private const val QUERIED_HEADERS = "main_grid_queried_date_headers"

    private val cacheTables =
        listOf(
            QUERIED_HEADERS,
            "main_grid_query_date_headers",
            "main_grid_date_headers",
            "main_grid_queried_count",
            "all_media_count",
            "all_media_count_nd_collapsed",
            "day_segmented_date_headers",
            "day_segmented_date_headers_nd_collapsed",
            "day_segmented_location_header_states",
            "day_segmented_location_headers",
            "month_date_headers",
            "year_date_headers",
        )

    private const val START_TIME = "start_time"
    private const val ITEMS_UNDER_HEADER = "items_under_header"

    private val headerTables =
        listOf(
            HeaderTable("day_segmented_date_headers", START_TIME, ITEMS_UNDER_HEADER),
            HeaderTable(
                "day_segmented_date_headers_nd_collapsed",
                "start_time",
                "items_under_header",
            ),
            HeaderTable("main_grid_query_date_headers", START_TIME, ITEMS_UNDER_HEADER),
            HeaderTable("main_grid_date_headers", "timestamp_ms", "item_count"),
        )

    private val countTables =
        listOf("all_media_count", "all_media_count_nd_collapsed", "main_grid_queried_count")

    private val mediaTables = setOf("media", "local_media", "remote_media")

    private val notifyPaths = listOf("all_photos", "all_media", "media")

    fun rebuild(context: Context, config: TimelineConfig) {
        val names = databaseNames(context) ?: return
        names.forEach { rebuildIn(context, it, config) }
        notifyTimelineChanged(context)
    }

    private fun databaseNames(context: Context): List<String>? =
        runCatching { PhotosDatabases.names(context) }
            .onFailure { Logger.printException({ "Failed to clear grid cache" }, it) }
            .getOrNull()

    private fun rebuildIn(context: Context, dbName: String, config: TimelineConfig) {
        runCatching { openReadWrite(context, dbName).use { rebuildOpen(it, dbName, config) } }
            .onFailure { Logger.printException({ "Failed to clear cache in $dbName" }, it) }
    }

    private fun openReadWrite(context: Context, dbName: String): SQLiteDatabase {
        val file = context.getDatabasePath(dbName)
        return if (file.exists()) {
            SQLiteDatabase.openDatabase(
                file.path,
                null,
                SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING,
            )
        } else {
            context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
        }
    }

    private fun rebuildOpen(db: SQLiteDatabase, dbName: String, config: TimelineConfig) {
        PhotosDatabases.waitWhenBusy(db)
        val tables = tableNames(db)
        val rebuild = computeRebuild(db, dbName, tables, config)
        val cleared = writeCache(db, dbName, tables, rebuild)
        runCatching {
            db.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
        }
        when (rebuild) {
            is GridRebuild.Rebuilt ->
                Logger.printInfo {
                    "Rebuilt grid cache in $dbName: ${rebuild.headers.size} headers, " +
                        "${rebuild.totalItems} items, slots=${rebuild.slotIds} " +
                        "(cleared $cleared tables)"
                }
            GridRebuild.ClearOnly ->
                Logger.printInfo { "Cleared $cleared grid cache tables in $dbName" }
        }
    }

    private fun tableNames(db: SQLiteDatabase): Set<String> =
        runCatching {
                db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null).use { cursor
                    ->
                    cursor.mapRows { it.getString(0) }.toSet()
                }
            }
            .getOrDefault(emptySet())

    private fun computeRebuild(
        db: SQLiteDatabase,
        dbName: String,
        tables: Set<String>,
        config: TimelineConfig,
    ): GridRebuild {
        if (!tables.containsAll(mediaTables)) return GridRebuild.ClearOnly
        return runCatching {
                val sql =
                    TimelineSqlRewriter.buildDateHeaderQuery(
                        "burst_media" in tables,
                        config.activeBuckets,
                        config.isExcludeMode,
                        config.isAutoShowAll,
                    )
                val headers = db.rawQuery(sql, null).use { cursor -> cursor.mapRows(::dateHeader) }
                val slotIds = if (HEADER_MAP in tables) slotIds(db) else emptyList()
                GridRebuild.Rebuilt(headers, headers.sumOf { it.itemCount }, slotIds)
            }
            .getOrElse {
                Logger.printInfo(
                    {
                        "Failed computing rebuilt date headers in $dbName; falling back to cache clear"
                    },
                    it as? Exception,
                )
                GridRebuild.ClearOnly
            }
    }

    private fun dateHeader(cursor: Cursor): DateHeader? =
        if (cursor.isNull(0)) {
            null
        } else {
            DateHeader(cursor.getLong(0), cursor.getInt(1)).takeIf { it.itemCount > 0 }
        }

    private fun slotIds(db: SQLiteDatabase): List<Int> =
        runCatching {
                db.rawQuery("SELECT DISTINCT slot_id FROM header_map", null).use { cursor ->
                    cursor.mapRows { if (it.isNull(0)) null else it.getInt(0) }
                }
            }
            .getOrDefault(emptyList())

    private fun writeCache(
        db: SQLiteDatabase,
        dbName: String,
        tables: Set<String>,
        rebuild: GridRebuild,
    ): Int {
        db.beginTransactionNonExclusive()
        try {
            // header_map (slot id -> grid settings) is kept when the headers can be refilled.
            val cleared =
                clearTables(db, dbName, tables) +
                    when (rebuild) {
                        is GridRebuild.Rebuilt -> {
                            refill(db, tables, rebuild)
                            0
                        }
                        GridRebuild.ClearOnly -> {
                            clearHeaderMap(db, tables)
                        }
                    }
            db.setTransactionSuccessful()
            return cleared
        } finally {
            runCatching { db.endTransaction() }
        }
    }

    private fun clearTables(db: SQLiteDatabase, dbName: String, tables: Set<String>): Int =
        cacheTables
            .filter { tables.isEmpty() || it in tables }
            .count { table ->
                runCatching { db.execSQL("DELETE FROM $table;") }
                    .onFailure { error ->
                        if (error.message?.contains("no such table") != true) {
                            Logger.printException(
                                { "Failed deleting cache table $table in $dbName" },
                                error,
                            )
                        }
                    }
                    .isSuccess
            }

    private fun clearHeaderMap(db: SQLiteDatabase, tables: Set<String>): Int {
        if (tables.isNotEmpty() && HEADER_MAP !in tables) return 0
        return if (runCatching { db.execSQL("DELETE FROM $HEADER_MAP;") }.isSuccess) 1 else 0
    }

    private fun refill(db: SQLiteDatabase, tables: Set<String>, rebuilt: GridRebuild.Rebuilt) {
        headerTables
            .filter { it.name in tables && rebuilt.headers.isNotEmpty() }
            .forEach { table ->
                insertRows(
                    db,
                    table.name,
                    "INSERT OR REPLACE INTO ${table.name} (${table.timeColumn}, ${table.countColumn}) VALUES (?, ?)",
                ) { statement ->
                    rebuilt.headers.forEach {
                        statement.insertRow(it.startTime, it.itemCount.toLong())
                    }
                }
            }
        if (
            QUERIED_HEADERS in tables &&
                rebuilt.slotIds.isNotEmpty() &&
                rebuilt.headers.isNotEmpty()
        ) {
            insertRows(
                db,
                QUERIED_HEADERS,
                "INSERT INTO $QUERIED_HEADERS (slot_id, $START_TIME, $ITEMS_UNDER_HEADER) VALUES (?, ?, ?)",
            ) { statement ->
                for (slotId in rebuilt.slotIds) {
                    rebuilt.headers.forEach {
                        statement.insertRow(slotId.toLong(), it.startTime, it.itemCount.toLong())
                    }
                }
            }
        }
        countTables
            .filter { it in tables }
            .forEach { table ->
                insertRows(db, table, "INSERT INTO $table (count) VALUES (?)") {
                    it.insertRow(rebuilt.totalItems.toLong())
                }
            }
    }

    private fun insertRows(
        db: SQLiteDatabase,
        table: String,
        sql: String,
        insert: (SQLiteStatement) -> Unit,
    ) {
        runCatching { db.compileStatement(sql).use(insert) }
            .onFailure { Logger.printInfo({ "Failed repopulating $table" }, it as? Exception) }
    }

    private fun SQLiteStatement.insertRow(vararg values: Long) {
        clearBindings()
        values.forEachIndexed { index, value -> bindLong(index + 1, value) }
        executeInsert()
    }

    private fun notifyTimelineChanged(context: Context) {
        runCatching { context.sendBroadcast(Intent(FIRE_ALARM).setPackage(context.packageName)) }
        val resolver = context.contentResolver ?: return
        runCatching {
            resolver.notifyChange(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null)
            resolver.notifyChange(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null)
        }
        val authorities =
            listOf(
                "${context.packageName}.contentprovider",
                "com.google.android.apps.photos.contentprovider",
                "GPhotos",
            )
        for (authority in authorities) {
            notifyPaths.forEach { path ->
                runCatching { resolver.notifyChange(Uri.parse("content://$authority/$path"), null) }
            }
        }
    }
}

private data class HeaderTable(val name: String, val timeColumn: String, val countColumn: String)

private data class DateHeader(val startTime: Long, val itemCount: Int)

private sealed interface GridRebuild {
    /** Fresh headers and counts from the filtered query, to write back after clearing. */
    data class Rebuilt(val headers: List<DateHeader>, val totalItems: Int, val slotIds: List<Int>) :
        GridRebuild

    /** The headers could not be computed; the caches and header_map are only cleared. */
    data object ClearOnly : GridRebuild
}
