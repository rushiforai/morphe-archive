package app.sledgesune.extension.pixiv

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Date

/** The stand-ins below use the names and types of pixiv's own data classes. */
class NativeWorkTest {
    class Urls { @JvmField var medium: String? = null; @JvmField var squareMedium: String? = null }
    class Original { @JvmField var originalImageUrl: String? = null }
    class Series { @JvmField var id = 0L; @JvmField var title: String? = null }
    class User {
        @JvmField var id = 0L
        @JvmField var name: String? = null
        @JvmField var account: String? = null
        @JvmField var isAccessBlockingUser: java.lang.Boolean? = null
        @JvmField var profileImageUrls: Urls? = null
    }
    class PixivTagApiModel { @JvmField var name: String? = null; @JvmField var translatedName: String? = null }
    class PixivMetaPageApiModel { @JvmField var imageUrls: Urls? = null }
    class PixivIllustApiModel {
        @JvmField var id = 0L
        @JvmField var title: String? = null
        @JvmField var caption: String? = null
        @JvmField var type: String? = null
        @JvmField var createDate: Date? = null
        @JvmField var xRestrict = 0
        @JvmField var illustAiType = 0
        @JvmField var isBookmarked = false
        @JvmField var visible = false
        @JvmField var tags: List<Any>? = null
        @JvmField var metaPages: List<Any>? = null
        @JvmField var restrictionAttributes: List<Any>? = null
        @JvmField var user: User? = null
        @JvmField var imageUrls: Urls? = null
        @JvmField var metaSinglePage: Original? = null
        @JvmField var series: Series? = null
        @JvmField var request: Original? = null
    }

    private fun fill(json: JSONObject) =
        NativeWork.fill(PixivIllustApiModel::class.java, json) as PixivIllustApiModel

    @Test
    fun websiteWork() {
        val web = JSONObject(
            """{"id":"123456789012","title":"T","illustType":2,"xRestrict":1,"aiType":2,"tags":["a","b"],
            "userId":"77","userName":"U","pageCount":1,"bookmarkData":{"id":"5"},"profileImageUrl":"p",
            "createDate":"2025-12-25T10:00:00+09:00"}""",
        )
        val work = fill(NativeWork.fromWeb(web, "thumb"))
        assertEquals(123456789012L, work.id)
        assertEquals("ugoira", work.type)
        assertEquals("", work.caption)
        assertEquals(1766624400000L, work.createDate!!.time)
        assertEquals(1, work.xRestrict)
        assertEquals(2, work.illustAiType)
        assertEquals(true, work.isBookmarked)
        assertEquals(true, work.visible)
        assertEquals(listOf("a", "b"), work.tags!!.map { (it as PixivTagApiModel).name })
        assertNull((work.tags!![0] as PixivTagApiModel).translatedName)
        assertEquals(77L, work.user!!.id)
        assertEquals("p", work.user!!.profileImageUrls!!.medium)
        assertEquals("thumb", work.imageUrls!!.squareMedium)
        // Everything pixiv's converter reads without a null check.
        assertNotNull(work.metaSinglePage)
        assertEquals(emptyList<Any>(), work.metaPages)
        assertEquals(emptyList<Any>(), work.restrictionAttributes)
        assertNull(work.series)
        assertNull(work.request)
    }

    @Test
    fun appWork() {
        val work = fill(
            JSONObject(
                """{"id":1,"series":{"id":9,"title":"S"},"meta_single_page":{"original_image_url":"o"},
                "meta_pages":[{"image_urls":{"medium":"m"}}],"request":{"x":1},"is_bookmarked":false}""",
            ),
        )
        assertEquals("S", work.series!!.title)
        assertEquals("o", work.metaSinglePage!!.originalImageUrl)
        assertEquals("m", (work.metaPages!![0] as PixivMetaPageApiModel).imageUrls!!.medium)
        assertNull(work.request)
        assertNull(fill(JSONObject("""{"series":{}}""")).series)
    }
}
