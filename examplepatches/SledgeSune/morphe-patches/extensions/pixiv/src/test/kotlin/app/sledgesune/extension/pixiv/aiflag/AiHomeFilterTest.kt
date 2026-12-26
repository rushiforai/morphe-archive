package app.sledgesune.extension.pixiv.aiflag

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class AiHomeFilterTest {
    @Test
    fun dropsFlaggedWorksAndEmptiedSections() {
        fun work(id: Int, ai: Int) =
            """{"type":"illust","app_model":{"id":$id,"illust_ai_type":$ai,"user":{"id":7,"name":"n"},"tags":[{"name":"t","translated_name":null}]}}"""
        val home = JSONObject(
            """{"contents":[{"kind":"illust","thumbnails":[${work(1, 2)}]},
                {"kind":"ranking","thumbnails":[${work(2, 2)},${work(3, 1)},{"type":"other"}]},
                {"kind":"lead"},{"kind":"x","thumbnails":[]}],"next_params":{"p":1}}"""
        )
        AiHomeFilter.drop(home) {
            assertEquals("7", it.userId)
            assertEquals(listOf("t"), it.tags)
            it.aiType == 2
        }
        val contents = home.getJSONArray("contents")
        assertEquals(listOf("ranking", "lead", "x"), (0 until contents.length()).map { contents.getJSONObject(it).getString("kind") })
        val ranking = contents.getJSONObject(0).getJSONArray("thumbnails")
        assertEquals(2, ranking.length())
        assertEquals(3, ranking.getJSONObject(0).getJSONObject("app_model").getInt("id"))
        assertEquals(1, home.getJSONObject("next_params").getInt("p"))
    }
}
