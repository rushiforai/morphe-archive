package app.morphe.extension.shared.patches.toolkit.source

import app.morphe.extension.shared.patches.toolkit.REMOTE_MEDIA_KEY
import app.morphe.extension.shared.patches.toolkit.SERVER_KEY
import app.morphe.extension.shared.patches.toolkit.SqlQuery
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.placeholders

/** Which of the columns the SQL may name a table has in this Photos build. */
internal class TableShape(private val columns: Set<String>) {
    fun has(column: String): Boolean = column in columns
}

/**
 * The SQL that turns a source into items. Every query selects the same eighteen columns, in the
 * order [MediaItem]'s constructor takes them.
 */
internal object SourceQuery {
    /** The most items one source yields; a scan's rows stay within a few megabytes. */
    const val LIMIT = 20_000

    private const val QUOTA = "quota_charged_bytes"
    private const val STATE = "state"
    private const val TRASH_TIMESTAMP = "trash_timestamp"

    /**
     * The library's items of [source] that [purpose] wants, largest first; null when this build's
     * tables cannot say which they are.
     */
    fun library(
        source: Source,
        purpose: Purpose,
        shape: TableShape,
        hasLocalMedia: Boolean,
    ): SqlQuery? {
        val from = sourceClauses(source, hasLocalMedia) ?: return null
        val wanted = purposeClause(purpose, shape) ?: return null
        return items(shape, notRemoved(shape) + from + wanted)
    }

    /** The library's items among [keys] that [purpose] wants; null as for [library]. */
    fun withKeys(keys: List<String>, purpose: Purpose, shape: TableShape): SqlQuery? {
        val wanted = purposeClause(purpose, shape) ?: return null
        val named = Clause("dedup_key IN (${placeholders(keys.size)})", keys)
        return items(shape, notRemoved(shape) + named + wanted)
    }

    private fun items(shape: TableShape, clauses: List<Clause>): SqlQuery {
        val where = clauses.joinToString(" AND ") { it.sql }
        val sql =
            "SELECT dedup_key, ${mediaKey(shape)}, filename, size_bytes, ${orZero(shape, QUOTA)}, " +
                "capture_timestamp, ${remoteUrl(shape)}, 0, width, height, duration, " +
                "${orZero(shape, "is_archived")}, ${orZero(shape, "is_favorite")}, " +
                "${orZero(shape, "is_micro_video")}, mime_type, ${location(shape)}, " +
                "${caption(shape)} FROM remote_media WHERE $where GROUP BY dedup_key " +
                "ORDER BY size_bytes DESC LIMIT $LIMIT"
        return SqlQuery(sql, clauses.flatMap { it.args })
    }

    /** Items of a shared album that only `shared_media` holds; null when the table lacks quota. */
    fun sharedAlbum(album: PhotosAlbum, purpose: Purpose, shape: TableShape): SqlQuery? {
        val wanted = purposeClause(purpose, shape) ?: return null
        val sql =
            "SELECT dedup_key, ${mediaKey(shape)}, filename, size_bytes, ${orZero(shape, QUOTA)}, " +
                "capture_timestamp, remote_url, 0, width, height, duration, 0, " +
                "${orZero(shape, "is_favorite")}, ${orZero(shape, "is_micro_video")}, mime_type, " +
                "${location(shape)}, ${caption(shape)} FROM shared_media " +
                "WHERE collection_id = ? AND ${wanted.sql} LIMIT $LIMIT"
        return SqlQuery(sql, listOf(album.key))
    }

    /** Which of [keys] still have a library row that is neither trashed nor removed. */
    fun present(keys: List<String>, shape: TableShape): SqlQuery {
        val kept = notRemoved(shape).joinToString("") { " AND ${it.sql}" }
        return SqlQuery(
            "SELECT DISTINCT dedup_key FROM remote_media " +
                "WHERE dedup_key IN (${placeholders(keys.size)})$kept",
            keys,
        )
    }

    /** One list from the library's and a shared album's rows: each item once, largest first. */
    fun ordered(rows: List<MediaItem>): List<MediaItem> =
        rows
            .distinctBy { it.dedupKey.ifEmpty { it.mediaKey } }
            .sortedByDescending { it.sizeBytes }
            .take(LIMIT)

    private data class Clause(val sql: String, val args: List<String> = emptyList())

    private fun sourceClauses(source: Source, hasLocalMedia: Boolean): List<Clause>? =
        when (source) {
            Source.Everything -> emptyList()
            is Source.Album -> listOf(Clause("collection_id = ?", listOf(source.album.key)))
            is Source.Folder ->
                if (hasLocalMedia) {
                    listOf(
                        Clause(
                            "dedup_key IN (SELECT dedup_key FROM local_media WHERE bucket_id = ?)",
                            listOf(source.folder.bucketId),
                        )
                    )
                } else {
                    null
                }
        }

    private fun purposeClause(purpose: Purpose, shape: TableShape): Clause? =
        when (purpose) {
            Purpose.OFFLOAD -> if (shape.has(QUOTA)) Clause("$QUOTA > 0") else null
            Purpose.DEDUP ->
                Clause(
                    if (shape.has("type")) {
                        "(mime_type LIKE 'image/%' OR type = 1)"
                    } else {
                        "mime_type LIKE 'image/%'"
                    }
                )
        }

    private fun notRemoved(shape: TableShape): List<Clause> =
        listOfNotNull(
            Clause("($STATE IS NULL OR $STATE != 2)").takeIf { shape.has(STATE) },
            Clause("($TRASH_TIMESTAMP IS NULL OR $TRASH_TIMESTAMP = 0)").takeIf {
                shape.has(TRASH_TIMESTAMP)
            },
        )

    private fun mediaKey(shape: TableShape): String =
        when {
            shape.has(REMOTE_MEDIA_KEY) -> SERVER_KEY
            shape.has("media_key") -> "media_key"
            else -> "dedup_key"
        }

    private fun remoteUrl(shape: TableShape): String =
        if (shape.has("remote_url")) "remote_url" else "''"

    private fun orZero(shape: TableShape, column: String): String =
        if (shape.has(column)) column else "0"

    private fun location(shape: TableShape): String =
        "${if (shape.has("latitude")) "latitude" else "0.0"}, " +
            if (shape.has("longitude")) "longitude" else "0.0"

    private fun caption(shape: TableShape): String {
        val caption = shape.has("caption")
        val user = shape.has("user_specified_caption")
        return when {
            caption && user -> "COALESCE(NULLIF(user_specified_caption, ''), caption, '')"
            user -> "COALESCE(user_specified_caption, '')"
            caption -> "COALESCE(caption, '')"
            else -> "''"
        }
    }
}
