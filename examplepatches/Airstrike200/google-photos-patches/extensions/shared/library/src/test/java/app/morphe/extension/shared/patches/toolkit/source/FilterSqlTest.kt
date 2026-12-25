package app.morphe.extension.shared.patches.toolkit.source

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterSqlTest {
    private val full =
        TableShape(
            setOf(
                "quota_charged_bytes", "state", "trash_timestamp", "collection_id",
                "is_favorite", "is_archived", "server_creation_timestamp",
            )
        )
    private val bare = TableShape(setOf("quota_charged_bytes"))
    private val album = PhotosAlbum("album-key", "Family", 3)

    private fun query(filter: ItemFilter, shape: TableShape = full, shared: Boolean = true) =
        checkNotNull(
            SourceQuery.library(
                Source.Album(PhotosAlbum("source-key", "Trip", 1)),
                Purpose.OFFLOAD,
                shape,
                true,
                Narrowing.of(filter, FilterSql.clauses(filter, shape, shape, shared)),
            )
        )

    @Test
    fun withoutAFilterTheQueryIsUnchanged() {
        val plain =
            SourceQuery.library(
                Source.Album(PhotosAlbum("source-key", "Trip", 1)),
                Purpose.OFFLOAD,
                full,
                true,
            )
        assertEquals(plain, query(ItemFilter.NONE))
        assertTrue(checkNotNull(plain).sql.endsWith("ORDER BY size_bytes DESC LIMIT 20000"))
    }

    @Test
    fun aFilterMovesTheLimitBehindTheRowsItTurnsAway() {
        val query = query(ItemFilter(kind = ItemKind.VIDEO))
        assertFalse("LIMIT" in query.sql)
        assertTrue("quota_charged_bytes > 0" in query.sql)
    }

    @Test
    fun placeholdersMatchTheirValuesInOrder() {
        val query = query(ItemFilter(albumsLeftOut = listOf(album)))
        assertEquals(listOf("source-key", "album-key", "album-key"), query.args)
        assertEquals(query.args.size, query.sql.count { it == '?' })
    }

    @Test
    fun whatTheTablesCannotAnswerLetsNothingThrough() {
        val uploaded =
            ItemFilter(dates = DateRange(DateKind.UPLOADED, from = LocalDate.parse("2026-01-01")))
        listOf(
                ItemFilter(favourite = Need.WITHOUT),
                ItemFilter(archived = Need.WITH),
                ItemFilter(albumsLeftOut = listOf(album)),
                uploaded,
            )
            .forEach { filter ->
                val clauses = FilterSql.clauses(filter, bare, bare, false)
                assertEquals(filter.toString(), listOf(SqlClause("0")), clauses)
            }
    }

    @Test
    fun uploadDaysStartAtMidnightOnThePhone() {
        val day = LocalDate.parse("2026-01-01")
        val clause =
            FilterSql.clauses(
                    ItemFilter(dates = DateRange(DateKind.UPLOADED, from = day, to = day)),
                    full,
                    full,
                    false,
                    ZoneId.of("Africa/Cairo"),
                )
                .single()
        // 2025-12-31T22:00Z, and a day less a millisecond later.
        assertTrue("server_creation_timestamp >= 1767218400000" in clause.sql)
        assertTrue("server_creation_timestamp <= 1767304799999" in clause.sql)
    }
}
