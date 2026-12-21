import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import cv.nguoiquanli.nqlpatches.patches.soundcloud.compatibleValue

class TranslationTest {
    private fun node(xml: String) = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(xml.byteInputStream()).documentElement

    @Test fun preservesFormatting() {
        val base = node("<string>Play %s for %d minutes</string>")
        assertTrue(compatibleValue("string", base, node("<string>Phát %s trong %d phút</string>")))
        assertFalse(compatibleValue("string", base, node("<string>%d phút cho %s</string>")))
        assertFalse(compatibleValue("string", base, node("<string>Phát %s</string>")))
    }

    @Test fun preservesArrayLength() {
        val base = node("<string-array><item>A</item><item>B</item></string-array>")
        assertFalse(compatibleValue("string-array", base, node("<string-array><item>A</item></string-array>")))
    }
}
