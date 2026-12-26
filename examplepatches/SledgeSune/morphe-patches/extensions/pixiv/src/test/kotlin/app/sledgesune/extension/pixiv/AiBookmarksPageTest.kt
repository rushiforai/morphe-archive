package app.sledgesune.extension.pixiv

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class AiBookmarksPageTest {
    @Test
    fun readsBookmarkPage() {
        val work = AiBookmarksPage.parse(JSONObject(
            """{"illusts":[{"id":123456789,"title":"t","image_urls":{"square_medium":"https://i.pximg.net/s.jpg"},
                "illust_ai_type":2,"user":{"id":7,"name":"n"},"tags":[{"name":"a","translated_name":"b"}]}],"next_url":null}"""
        )).single()
        assertEquals("123456789", work.id)
        assertEquals("https://i.pximg.net/s.jpg", work.thumb)
        assertEquals(2, work.info.aiType)
        assertEquals("7", work.info.userId)
        assertEquals(listOf("a", "b"), work.info.tags)
    }
}
