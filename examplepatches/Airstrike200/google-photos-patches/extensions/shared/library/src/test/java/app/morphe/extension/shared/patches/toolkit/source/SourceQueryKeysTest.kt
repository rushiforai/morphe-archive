package app.morphe.extension.shared.patches.toolkit.source

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SourceQueryKeysTest {
    private val shape =
        TableShape(setOf("quota_charged_bytes", "state", "trash_timestamp", "remote_url"))

    @Test
    fun itAsksForTheKeysThatUseStorageAndAreNotTrashed() {
        val query = checkNotNull(SourceQuery.withKeys(listOf("A", "B"), Purpose.OFFLOAD, shape))
        assertTrue("dedup_key IN (?" in query.sql)
        assertTrue("quota_charged_bytes > 0" in query.sql)
        assertTrue("state != 2" in query.sql)
        assertTrue("trash_timestamp" in query.sql)
        assertEquals(listOf("A", "B"), query.args)
        assertEquals(query.args.size, query.sql.count { it == '?' })
    }

    @Test
    fun itReadsTheSameColumnsAsAWholeLibraryScan() {
        val all = checkNotNull(SourceQuery.library(Source.Everything, Purpose.OFFLOAD, shape, true))
        val some = checkNotNull(SourceQuery.withKeys(listOf("A"), Purpose.OFFLOAD, shape))
        assertEquals(all.sql.substringBefore(" WHERE "), some.sql.substringBefore(" WHERE "))
    }

    @Test
    fun withoutAQuotaColumnItCannotSay() {
        assertNull(SourceQuery.withKeys(listOf("A"), Purpose.OFFLOAD, TableShape(setOf("state"))))
    }
}
