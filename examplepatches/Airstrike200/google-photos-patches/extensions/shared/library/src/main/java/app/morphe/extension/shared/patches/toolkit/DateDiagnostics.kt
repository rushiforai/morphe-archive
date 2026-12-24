package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

/**
 * Logs the time-related columns Photos holds for the first few exported items, so a wrong time on
 * an exported copy can be traced to the stored value. Read-only, best effort, and capped.
 */
internal object DateDiagnostics {
    private const val MAX_ROWS = 12
    private const val TABLE = "remote_media"
    private val TIME_COLUMN = Regex("time|offset|zone|tz|date|utc")
    private val logged = AtomicInteger()

    fun log(dbPath: String?, dedupKey: String, filename: String, localMtimeMillis: Long) {
        if (dbPath == null || dedupKey.isEmpty() || logged.get() >= MAX_ROWS) return
        if (logged.incrementAndGet() > MAX_ROWS) return
        runCatching {
                val file = File(dbPath).takeIf { it.exists() } ?: return
                PhotosDb.read(file) { db ->
                    val timeColumns =
                        PhotosDb.columns(db, TABLE).filter(TIME_COLUMN::containsMatchIn).sorted()
                    if (timeColumns.isEmpty()) {
                        Logger.printInfo { "Date columns: $TABLE has none that look like times" }
                        return@read
                    }
                    db.rawQuery(
                            "SELECT ${timeColumns.joinToString(",")} FROM $TABLE " +
                                "WHERE dedup_key = ? LIMIT 1",
                            arrayOf(dedupKey),
                        )
                        .use { c ->
                            if (!c.moveToFirst()) {
                                Logger.printInfo { "Date columns for $filename: no row" }
                                return@use
                            }
                            val values =
                                timeColumns.indices.joinToString(", ") { i ->
                                    "${timeColumns[i]}=${c.getString(i)}"
                                }
                            Logger.printInfo {
                                "Date columns for $filename (device file modified " +
                                    "$localMtimeMillis): $values"
                            }
                        }
                }
            }
            .onFailure { Logger.printException({ "Date columns for $filename failed" }, it) }
    }
}
