package app.sledgesune.extension.pixiv.search

import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PageCacheTest {
    private fun key(query: String) =
        PageCache.signature("https://app-api.pixiv.net/v1/search/illust?word=cat&sort=date_desc$query".toHttpUrl())

    @Test
    fun aFilterIsAnotherSearchAndAPageIsNot() {
        for (filter in listOf("start_date=2026-12-18", "content_type=manga", "bookmark_num_min=100", "tool=SAI")) {
            assertNotEquals(filter, key(""), key("&$filter"))
        }
        assertEquals(key(""), key("&offset=30"))
    }
}
