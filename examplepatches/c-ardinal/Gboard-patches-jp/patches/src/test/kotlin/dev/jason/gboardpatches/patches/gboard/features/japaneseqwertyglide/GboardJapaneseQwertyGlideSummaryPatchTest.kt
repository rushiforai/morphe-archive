package dev.jason.gboardpatches.patches.gboard.features.japaneseqwertyglide

import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document

class GboardJapaneseQwertyGlideSummaryPatchTest {
    @Test
    fun `glide summary loses the Japanese keyboard note`() {
        val document = parse(
            """<string name="string_0x7f140bc9">$STOCK_GLIDE_SUMMARY_JA</string>""" +
                """<string name="string_0x7f140c61">Delete キーから指を左に滑らせて単語を削除する（日本語キーボードでは適用されません）</string>""",
        )
        assertTrue(applyGboardJapaneseGlideSummaryPatch(document))
        val strings = document.getElementsByTagName("string")
        assertEquals(PATCHED_GLIDE_SUMMARY_JA, strings.item(0).textContent)
        assertEquals(
            "Delete キーから指を左に滑らせて単語を削除する（日本語キーボードでは適用されません）",
            strings.item(1).textContent,
        )
    }

    @Test
    fun `missing or duplicated summaries are left untouched`() {
        assertFalse(applyGboardJapaneseGlideSummaryPatch(parse("""<string name="a">x</string>""")))
        val duplicated = parse(
            """<string name="a">$STOCK_GLIDE_SUMMARY_JA</string><string name="b">$STOCK_GLIDE_SUMMARY_JA</string>""",
        )
        assertFalse(applyGboardJapaneseGlideSummaryPatch(duplicated))
        assertEquals(STOCK_GLIDE_SUMMARY_JA, duplicated.getElementsByTagName("string").item(0).textContent)
    }

    private fun parse(strings: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream("<resources>$strings</resources>".toByteArray(Charsets.UTF_8)))
}
