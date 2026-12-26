package app.morphe.extension.shared.patches

import org.junit.Assert.assertEquals
import org.junit.Test

class BackupQueryTest {
    private val photo = "local_media.type != 2"

    private fun check(expected: String, grouped: Boolean, sql: String) {
        assertEquals(BackupQuery.Result(expected, grouped), BackupQuery.excluding(sql, photo))
    }

    @Test
    fun aPlainConditionOnlyGetsOneMore() {
        check("state = 0 AND $photo", false, "state = 0")
        check("state = 0 AND $photo ", false, "state = 0 ")
        check("(a = 1 OR b = 2) AND c = 3 AND $photo", false, "(a = 1 OR b = 2) AND c = 3")
    }

    @Test
    fun alternativesAreHeldTogether() {
        check(
            "(in_camera_folder = 1 OR backup_folders.bucket_id IS NOT NULL) AND $photo ",
            true,
            "in_camera_folder = 1 OR backup_folders.bucket_id IS NOT NULL ",
        )
        check("(a = 1 or b = 2) AND $photo", true, "a = 1 or b = 2")
    }

    @Test
    fun onlyTheConditionOfAWholeQueryIsGrouped() {
        check(
            "SELECT x FROM t LEFT JOIN u ON (t.a = u.a OR t.b = u.b) WHERE (a = 1 OR b = 2) AND $photo",
            true,
            "SELECT x FROM t LEFT JOIN u ON (t.a = u.a OR t.b = u.b) WHERE a = 1 OR b = 2",
        )
        check("WHERE (a OR b) AND $photo", true, "WHERE a OR b")
        check("WHERE a AND $photo", false, "WHERE a")
    }

    @Test
    fun wordsInsideQuotesBracketsAndNamesAreNotAlternatives() {
        check("a = ' OR ' AND $photo", false, "a = ' OR '")
        check("a IN (SELECT b FROM c WHERE d OR e) AND $photo", false, "a IN (SELECT b FROM c WHERE d OR e)")
        check("order_or = 1 AND t.or = 2 AND $photo", false, "order_or = 1 AND t.or = 2")
    }
}
