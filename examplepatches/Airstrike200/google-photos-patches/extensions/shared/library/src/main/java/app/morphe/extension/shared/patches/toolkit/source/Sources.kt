package app.morphe.extension.shared.patches.toolkit.source

import android.content.Context
import android.database.AbstractWindowedCursor
import android.database.Cursor
import android.database.CursorWindow
import android.database.sqlite.SQLiteDatabase
import android.os.Build
import android.os.Environment
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.DeviceFolderScanner
import app.morphe.extension.shared.patches.toolkit.LOCAL_MEDIA
import app.morphe.extension.shared.patches.toolkit.PhotosDb
import app.morphe.extension.shared.patches.toolkit.REMOTE_MEDIA
import app.morphe.extension.shared.patches.toolkit.SHARED_MEDIA
import app.morphe.extension.shared.patches.toolkit.SqlQuery
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import java.io.File

/**
 * What a source holds, the albums and phone folders there are to pick from, and which items are
 * still in the library. Each call reads disk; call it off the main thread.
 */
internal object Sources {
    // A scan returns up to SourceQuery.LIMIT rows of ~300-500 bytes. The default 2 MB cursor window
    // holds a few thousand, and each refill re-runs the grouped, sorted query from the start.
    private const val SCAN_WINDOW_BYTES = 16L * 1024 * 1024

    // SQLite allows 999 host parameters in one statement.
    private const val KEYS_PER_QUERY = 500

    /**
     * [source]'s items that [purpose] wants, largest first; empty when Photos' database is
     * unreadable.
     */
    fun itemsFor(account: AccountInfo, source: Source, purpose: Purpose): List<MediaItem> =
        filtered(account, source, purpose, ItemFilter.NONE).orEmpty()

    /** [source]'s items that [purpose] wants and [filter] allows; null when unreadable. */
    fun filtered(
        account: AccountInfo,
        source: Source,
        purpose: Purpose,
        filter: ItemFilter,
    ): List<MediaItem>? {
        val items =
            read(account, "items of $source") { db ->
                PhotosDb.tune(db)
                val shape = shapeOf(db, REMOTE_MEDIA)
                val library =
                    SourceQuery.library(
                        source,
                        purpose,
                        shape,
                        PhotosDb.hasTable(db, LOCAL_MEDIA),
                        narrowing(db, filter, shape),
                    )
                val shared =
                    (source as? Source.Album)
                        ?.takeIf { PhotosDb.hasTable(db, SHARED_MEDIA) }
                        ?.let {
                            val own = shapeOf(db, SHARED_MEDIA)
                            SourceQuery.sharedAlbum(
                                it.album,
                                purpose,
                                own,
                                narrowing(db, filter, own),
                            )
                        }
                val found = listOfNotNull(library, shared).flatMap { rows(db, it, filter) }
                SourceQuery.ordered(found, filter)
            }
        val narrowed = if (filter.isSet) " after filtering" else ""
        Logger.printInfo { "$source for $purpose: ${items.orEmpty().size} items$narrowed" }
        return items
    }

    /**
     * The library's items among [keys] that [purpose] wants and [filter] allows; null when it
     * cannot be read.
     */
    fun itemsWithKeys(
        account: AccountInfo,
        keys: Collection<String>,
        purpose: Purpose,
        filter: ItemFilter = ItemFilter.NONE,
    ): List<MediaItem>? =
        read(account, "items by key") { db ->
            PhotosDb.tune(db)
            val shape = shapeOf(db, REMOTE_MEDIA)
            val narrowing = narrowing(db, filter, shape)
            val found =
                keys
                    .chunked(KEYS_PER_QUERY)
                    .mapNotNull { SourceQuery.withKeys(it, purpose, shape, narrowing) }
                    .flatMap { rows(db, it, filter) }
            SourceQuery.ordered(found, filter)
        }

    /** The filters this Photos build's database can answer; null when it cannot be read. */
    fun filterSupport(account: AccountInfo): FilterSupport? =
        read(account, "filter columns") { db ->
                FilterSupport.of(shapeOf(db, REMOTE_MEDIA), PhotosDb.hasTable(db, SHARED_MEDIA))
            }
            .also { Logger.printInfo { "Filters available: $it" } }

    fun albums(account: AccountInfo): List<PhotosAlbum> =
        read(account, "albums", Albums::inDb).orEmpty()

    fun folders(context: Context): List<PhoneFolder> {
        val root = Environment.getExternalStorageDirectory()
        return DeviceFolderScanner.scan(context).mapNotNull { PhoneFolder.from(it, root) }
    }

    /** The dedup keys among [keys] still in the library: neither trashed nor removed. */
    fun present(account: AccountInfo, keys: Collection<String>): Set<String> =
        read(account, "library presence") { db ->
                val shape = shapeOf(db, REMOTE_MEDIA)
                keys
                    .chunked(KEYS_PER_QUERY)
                    .flatMap { batch -> column(db, SourceQuery.present(batch, shape)) }
                    .toSet()
            }
            .orEmpty()

    private fun <T> read(account: AccountInfo, what: String, body: (SQLiteDatabase) -> T): T? {
        val file = File(account.dbPath).takeIf { it.exists() } ?: return null
        return runCatching { PhotosDb.read(file, body) }
            .onFailure { Logger.printException({ "Could not read $what" }, it) }
            .getOrNull()
    }

    private fun shapeOf(db: SQLiteDatabase, table: String) = TableShape(PhotosDb.columns(db, table))

    private fun column(db: SQLiteDatabase, query: SqlQuery): List<String> =
        db.rawQuery(query.sql, query.args.toTypedArray()).use { c ->
            buildList {
                while (c.moveToNext()) {
                    c.getString(0)?.let(::add)
                }
            }
        }

    private fun narrowing(db: SQLiteDatabase, filter: ItemFilter, table: TableShape): Narrowing =
        Narrowing.of(
            filter,
            FilterSql.clauses(
                filter,
                table,
                shapeOf(db, REMOTE_MEDIA),
                PhotosDb.hasTable(db, SHARED_MEDIA),
            ),
        )

    private fun rows(db: SQLiteDatabase, query: SqlQuery, filter: ItemFilter): List<MediaItem> =
        db.rawQuery(query.sql, query.args.toTypedArray()).use { c ->
            widen(c)
            buildList {
                while (c.moveToNext()) {
                    item(c).takeIf(filter::allows)?.let(::add)
                }
            }
        }

    private fun widen(cursor: Cursor) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            (cursor as? AbstractWindowedCursor)?.window = CursorWindow(null, SCAN_WINDOW_BYTES)
        }
    }

    private fun item(c: Cursor): MediaItem =
        MediaItem(
            c.getString(Col.DEDUP_KEY),
            c.getString(Col.MEDIA_KEY),
            c.getString(Col.FILENAME),
            c.getLong(Col.SIZE),
            c.getLong(Col.QUOTA),
            c.getLong(Col.CAPTURED),
            c.getString(Col.URL),
            c.getLong(Col.TRASHED),
            c.getInt(Col.WIDTH),
            c.getInt(Col.HEIGHT),
            c.getLong(Col.DURATION),
            c.getInt(Col.ARCHIVED) == 1,
            c.getInt(Col.FAVORITE) == 1,
            c.getInt(Col.MICRO_VIDEO) == 1,
            c.getString(Col.MIME),
            c.getDouble(Col.LATITUDE),
            c.getDouble(Col.LONGITUDE),
            c.getString(Col.CAPTION),
        )

    private object Col {
        const val DEDUP_KEY = 0
        const val MEDIA_KEY = 1
        const val FILENAME = 2
        const val SIZE = 3
        const val QUOTA = 4
        const val CAPTURED = 5
        const val URL = 6
        const val TRASHED = 7
        const val WIDTH = 8
        const val HEIGHT = 9
        const val DURATION = 10
        const val ARCHIVED = 11
        const val FAVORITE = 12
        const val MICRO_VIDEO = 13
        const val MIME = 14
        const val LATITUDE = 15
        const val LONGITUDE = 16
        const val CAPTION = 17
    }
}
