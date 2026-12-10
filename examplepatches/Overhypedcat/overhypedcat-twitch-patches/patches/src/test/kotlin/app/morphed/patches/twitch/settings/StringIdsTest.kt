package app.morphed.patches.twitch.settings

import org.junit.Assert.assertEquals
import org.junit.Test
import javax.xml.parsers.DocumentBuilderFactory

/** The texts' resource IDs are read from public.xml by name; other resource types are left out. */
class StringIdsTest {
    @Test
    fun stringEntriesAreReadByName() {
        val xml = """
            <resources>
                <public type="drawable" name="account" id="0x7f0800b3" />
                <public type="string" name="account" id="0x7f15003a" />
                <public type="string" name="audio_only_label" id="0x7f1500f0" />
                <public type="string" name="no_id" />
            </resources>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        val ids = stringIds(document.getElementsByTagName("public"))
        assertEquals(mapOf("account" to 0x7f15003a, "audio_only_label" to 0x7f1500f0), ids)
    }
}
