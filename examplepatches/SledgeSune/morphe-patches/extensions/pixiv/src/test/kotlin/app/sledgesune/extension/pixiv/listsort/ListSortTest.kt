package app.sledgesune.extension.pixiv.listsort

import app.sledgesune.extension.pixiv.listsort.ListSort.Options
import app.sledgesune.extension.pixiv.listsort.ListSort.Sort
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Call
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.lang.reflect.Proxy

class ListSortTest {
    private fun work(id: Int, day: Int, marks: Int, title: String, tag: String, translated: String? = null) = JSONObject(
        """{"id":$id,"create_date":"2025-01-0${day}T10:00:00+09:00","total_bookmarks":$marks,
        "user":{"name":"Artist"},"series":null}""",
    ).put("title", title).put(
        "tags",
        JSONArray().put(JSONObject().put("name", tag).put("translated_name", translated ?: JSONObject.NULL)),
    )

    private val works = listOf(
        work(1, 2, 50, "Summer", "初音ミク", "Hatsune Miku"),
        work(2, 3, 900, "ＡＢＣ", "original"),
        work(3, 1, 200, "Winter", "初音ミク", "Hatsune Miku"),
    )

    private fun ids(sort: Sort, query: String = "") = ListSort.arrange(works, Options(sort, query)).map { it.getInt("id") }

    @Test
    fun sortsAndSearches() {
        assertEquals(listOf(1, 2, 3), ids(Sort.PIXIV))
        assertEquals(listOf(2, 1, 3), ids(Sort.NEWEST))
        assertEquals(listOf(3, 1, 2), ids(Sort.OLDEST))
        assertEquals(listOf(2, 3, 1), ids(Sort.BOOKMARKS))
        assertEquals("translated tag, sorted", listOf(3, 1), ids(Sort.BOOKMARKS, "miku"))
        assertEquals("every word", listOf(1), ids(Sort.PIXIV, " MIKU  summer "))
        assertEquals("full-width letters", listOf(2), ids(Sort.PIXIV, "abc"))
        assertEquals("a missing translation is not text", emptyList<Int>(), ids(Sort.PIXIV, "null"))
    }

    @Test
    fun pagesFollowEachOtherAndEnd() {
        val many = (1..65).map { JSONObject().put("id", it) }
        var url: String? = "https://app-api.pixiv.net/v1/user/illusts?user_id=5&sledgesune_list=0"
        val seen = mutableListOf<Int>()
        var pages = 0
        while (url != null) {
            val at = url.toHttpUrl()
            val from = at.queryParameter("sledgesune_from")?.toInt() ?: 0
            val page = JSONObject(ListSort.pageOf("""{"user":{"id":5},"total":900,"next_url":"x"}""", "illusts", many, from, at))
            assertEquals(5, page.getJSONObject("user").getInt("id"))
            assertEquals(65, page.getInt("total"))
            val items = page.getJSONArray("illusts")
            for (i in 0 until items.length()) seen += items.getJSONObject(i).getInt("id")
            url = if (page.isNull("next_url")) null else page.getString("next_url")
            assertTrue(++pages <= 3)
        }
        assertEquals((1..65).toList(), seen)
    }

    private inline fun <reified T> fake(crossinline answer: (String, Array<Any?>?) -> Any?): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, m, args -> answer(m.name, args) } as T

    /** Reads a list whose pages have these bodies. */
    private fun read(vararg pages: String): ListSort.Stored {
        var asked = 0
        val call = fake<Call> { _, _ -> false }
        val first = Request.Builder().url("https://app-api.pixiv.net/v1/user/illusts?user_id=5").build()
        val chain = fake<Interceptor.Chain> { name, args ->
            when (name) {
                "call" -> call
                "request" -> first
                else -> Response.Builder().request(args!![0] as Request).protocol(Protocol.HTTP_1_1).code(200).message("")
                    .body(pages[asked++].toResponseBody()).build()
            }
        }
        return ListSort.readAll(chain, "illusts") as ListSort.Stored
    }

    @Test
    fun aBadPageKeepsWhatWasReadAndIsNotRemembered() {
        fun page(id: Int, next: String?) = JSONObject().put("illusts", JSONArray().put(JSONObject().put("id", id)))
            .put("next_url", next ?: JSONObject.NULL).toString()
        val next = "https://app-api.pixiv.net/v1/user/illusts?user_id=5&offset=30"

        val whole = read(page(1, next), page(2, null))
        assertEquals(listOf(1, 2), whole.works.map { it.getInt("id") })
        assertEquals(false, whole.cutShort)

        val broken = read(page(1, next), page(2, next), "<html>maintenance</html>")
        assertEquals(listOf(1, 2), broken.works.map { it.getInt("id") })
        assertEquals(true, broken.cutShort)

        assertThrows(IOException::class.java) { read("<html>maintenance</html>") }
        assertEquals("never leaves pixiv", 1, read(page(1, "https://example.com/v1/user/illusts")).works.size)
    }
}
