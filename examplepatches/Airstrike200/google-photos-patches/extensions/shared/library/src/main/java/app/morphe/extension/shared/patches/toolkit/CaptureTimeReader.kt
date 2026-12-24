package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.Logger
import java.io.File

/** Reads an item's stored UTC time and zone offset from Photos' database; see [CaptureTime]. */
internal object CaptureTimeReader {
    private const val TABLE = "remote_media"
    private const val UTC = "utc_timestamp"
    private const val OFFSET = "timezone_offset"

    fun read(dbPath: String?, dedupKey: String, captureMillis: Long): CaptureTime.Resolved {
        val unchanged = CaptureTime.Resolved(captureMillis, null)
        if (captureMillis <= 0L || dbPath == null || dedupKey.isEmpty()) return unchanged
        return runCatching {
                val file = File(dbPath).takeIf { it.exists() } ?: return unchanged
                PhotosDb.read(file) { db ->
                    val columns = PhotosDb.columns(db, TABLE)
                    if (UTC !in columns && OFFSET !in columns) return@read unchanged
                    val utc = if (UTC in columns) UTC else "NULL"
                    val offset = if (OFFSET in columns) OFFSET else "NULL"
                    db.rawQuery(
                            "SELECT $utc, $offset FROM $TABLE WHERE dedup_key = ? LIMIT 1",
                            arrayOf(dedupKey),
                        )
                        .use { c ->
                            if (!c.moveToFirst()) {
                                unchanged
                            } else {
                                CaptureTime.resolve(
                                    captureMillis,
                                    if (c.isNull(0)) null else c.getLong(0),
                                    if (c.isNull(1)) null else c.getLong(1),
                                )
                            }
                        }
                }
            }
            .onFailure { Logger.printException({ "Could not read the time zone offset" }, it) }
            .getOrDefault(unchanged)
    }
}
