package app.morphe.extension.shared.patches.toolkit.source

import app.morphe.extension.shared.patches.toolkit.placeholders
import java.time.ZoneId

/** One condition of a WHERE and the values of its placeholders. */
internal data class SqlClause(val sql: String, val args: List<String> = emptyList())

/** Which filters this Photos build's database can answer. */
internal data class FilterSupport(
    val uploadDate: Boolean,
    val favourite: Boolean,
    val archived: Boolean,
    val description: Boolean,
    val location: Boolean,
    val sharedAlbums: Boolean,
) {
    companion object {
        fun of(library: TableShape, hasSharedMedia: Boolean) =
            FilterSupport(
                uploadDate = library.has(FilterSql.UPLOADED),
                favourite = library.has(FilterSql.FAVOURITE),
                archived = library.has(FilterSql.ARCHIVED),
                description = library.has("caption") || library.has("user_specified_caption"),
                location = library.has("latitude") && library.has("longitude"),
                sharedAlbums = hasSharedMedia,
            )
    }
}

/**
 * The parts of a filter only Photos' database can answer. A part it cannot answer lets nothing
 * through: what is listed here may be moved to the trash.
 */
internal object FilterSql {
    const val UPLOADED = "server_creation_timestamp"
    const val FAVOURITE = "is_favorite"
    const val ARCHIVED = "is_archived"
    private const val NOTHING = "0"

    // NULL is neither in nor outside a list in SQL, which would drop the row from both.
    private const val KEY = "COALESCE(dedup_key, '')"

    /** @param table the shape of the table asked, [library] that of `remote_media`. */
    fun clauses(
        filter: ItemFilter,
        table: TableShape,
        library: TableShape,
        hasSharedMedia: Boolean,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<SqlClause> =
        listOfNotNull(
            flag(FAVOURITE, filter.favourite, table, library),
            flag(ARCHIVED, filter.archived, table, library),
            uploaded(filter.dates, table, zone),
            notInAlbums(filter.albumsLeftOut.map(PhotosAlbum::key), library, hasSharedMedia),
            notShared(filter.sharedLeftOut, hasSharedMedia),
        )

    // An item has a row for the library and one for each album, and only some carry the flag.
    private fun flag(
        column: String,
        need: Need,
        table: TableShape,
        library: TableShape,
    ): SqlClause? {
        if (need == Need.EITHER) return null
        val own = "COALESCE($column, 0) = 1".takeIf { table.has(column) }
        val any = "$KEY IN (${keysOf("remote_media", "$column = 1")})".takeIf { library.has(column) }
        val set = listOfNotNull(own, any).joinToString(" OR ")
        return when {
            set.isEmpty() -> SqlClause(NOTHING)
            need == Need.WITH -> SqlClause("($set)")
            else -> SqlClause("NOT ($set)")
        }
    }

    private fun uploaded(dates: DateRange, table: TableShape, zone: ZoneId): SqlClause? {
        if (dates.kind != DateKind.UPLOADED || dates.isOpen) return null
        if (!table.has(UPLOADED)) return SqlClause(NOTHING)
        val span = dates.millis(zone)
        val inside =
            listOfNotNull(
                    span.min?.let { "$UPLOADED >= $it" },
                    span.max?.let { "$UPLOADED <= $it" },
                )
                .joinToString(" AND ")
        val not = if (dates.outside) "NOT " else ""
        return SqlClause("($UPLOADED > 0 AND $not($inside))")
    }

    private fun notInAlbums(
        albums: List<String>,
        library: TableShape,
        hasSharedMedia: Boolean,
    ): SqlClause? {
        if (albums.isEmpty()) return null
        val inAlbum = "collection_id IN (${placeholders(albums.size)})"
        val tables =
            listOfNotNull(
                "remote_media".takeIf { library.has("collection_id") },
                "shared_media".takeIf { hasSharedMedia },
            )
        if (tables.isEmpty()) return SqlClause(NOTHING)
        return SqlClause(
            tables.joinToString(" AND ") { "$KEY NOT IN (${keysOf(it, inAlbum)})" },
            tables.flatMap { albums },
        )
    }

    private fun notShared(leftOut: Boolean, hasSharedMedia: Boolean): SqlClause? =
        SqlClause("$KEY NOT IN (${keysOf("shared_media", "1")})").takeIf {
            leftOut && hasSharedMedia
        }

    private fun keysOf(table: String, condition: String): String =
        "SELECT dedup_key FROM $table WHERE dedup_key IS NOT NULL AND $condition"
}
