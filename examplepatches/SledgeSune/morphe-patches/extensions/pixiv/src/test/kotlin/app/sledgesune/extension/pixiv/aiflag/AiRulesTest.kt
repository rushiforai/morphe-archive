package app.sledgesune.extension.pixiv.aiflag

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AiRulesTest {

    /** Laid out like Pixiv 6.207.0's toString(), with misleading text in the free fields. */
    private fun illust(aiType: Int, tags: String) =
        "PixivIllust(id=5, title=AiType=2, PixivTag(name=AI, imageUrls=ImageUrls(medium=m, large=l, squareMedium=s), " +
            "user=PixivUser(id=42, name=A, B (c), account=acc, comment=null, isFollowed=false), tags=[$tags], " +
            "caption=illustAiType=2, isBookmarked=false, metaPages=[], series=null, illustAiType=$aiType, " +
            "illustBookStyle=0, translation=null)"

    private fun work(vararg tags: String, aiType: Int = 0) = WorkInfo(aiType, "42", "A", tags.toList())

    private fun rules(flagged: Set<String> = emptySet(), trusted: Set<String> = emptySet(), whitelist: Set<String> = emptySet()) =
        AiRules(setOf("AI"), setOf("Flux", "AIイラスト", "AI生成", "AI-generated"), whitelist, flagged, trusted)

    @Test
    fun readsWork() {
        val work = WorkInfo.parse(illust(1, "PixivTag(name=猫 (cat), translatedName=cat), PixivTag(name=x, translatedName=null)"))!!
        assertEquals(1, work.aiType)
        assertEquals("42", work.userId)
        assertEquals("A, B (c)", work.userName)
        assertEquals(listOf("猫 (cat)", "cat", "x"), work.tags)
        assertEquals(2, WorkInfo.parse(illust(2, ""))!!.aiType)
        assertEquals(emptyList<String>(), WorkInfo.parse(illust(2, ""))!!.tags)
        assertNull(WorkInfo.parse("SomethingElse(id=5)"))
    }

    @Test
    fun matchesTags() {
        for (tag in listOf("ai", "AIイラスト", "Flux.1", "made with flux", "AI生成", "AI-Generated")) {
            assertEquals(tag, AiReason.TAG, rules().verdict(work("x", tag))?.reason)
        }
        for (tag in listOf("Influx", "SAIイラスト", "AI生成ではありません", "非AI生成", "not AI-generated", "AI生成不使用", "Aiko")) {
            assertNull(tag, rules().verdict(work(tag)))
        }
    }

    @Test
    fun ordersReasons() {
        assertEquals(AiReason.LABEL, rules().verdict(work("AI", aiType = 2))?.reason)
        assertEquals(AiReason.ARTIST, rules(flagged = setOf("42")).verdict(work("x", aiType = 1))?.reason)
        assertNull(rules(trusted = setOf("42")).verdict(work("AI", aiType = 2)))
        assertNull(rules(whitelist = setOf("ok")).verdict(work("OK", aiType = 2)))
        assertNull(rules().verdict(work("x")))
    }
}
