package dev.utaa.linimal.patches.core

import java.io.ByteArrayInputStream
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class LinimalResourceCatalogTest {
    @AfterTest
    fun tearDown() {
        LinimalResourceIds.reset()
    }

    @Test
    fun `parses hex and decimal public xml entries including uppercase 0X`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <public type="id" name="bnb_news" id="0x7f0b03c9" />
                <public type="layout" name="gcs_ad_section" id="0X7F0E0346" />
                <public type="string" name="access_agenti" id="0x7f15006c" />
                <public type="raw" name="viewer_ic_line_ai" id="2132017332" />
                <public type="id" name="invalid_hex" id="0xZZZZ" />
                <public type="id" name="" id="0x7f0b0001" />
            </resources>
        """.trimIndent()

        val count = LinimalResourceIds.loadFromStream(ByteArrayInputStream(xml.toByteArray()))

        assertEquals(4, count)
        assertEquals(0x7f0b03c9, LinimalResourceIds.id("bnb_news"))
        assertEquals(0x7f0e0346, LinimalResourceIds.layout("gcs_ad_section"))
        assertEquals(0x7f15006c, LinimalResourceIds.string("access_agenti"))
        assertEquals(0x7f1400b4, LinimalResourceIds.raw("viewer_ic_line_ai"))
        assertNull(LinimalResourceIds.id("invalid_hex"))
        assertNull(LinimalResourceIds.drawable("bnb_news"))
    }

    @Test
    fun `rejects conflicting duplicate entries, DOCTYPE declarations, and missing files`() {
        val duplicate = """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <public type="id" name="dup" id="0x7f0b0001" />
                <public type="id" name="dup" id="0x7f0b0002" />
            </resources>
        """.trimIndent()
        assertFailsWith<IllegalArgumentException> {
            parsePublicXml(ByteArrayInputStream(duplicate.toByteArray()))
        }

        val withDoctype = """
            <?xml version="1.0" encoding="utf-8"?>
            <!DOCTYPE resources [ <!ENTITY xxe "bad"> ]>
            <resources><public type="id" name="a" id="0x7f0b0001" /></resources>
        """.trimIndent()
        assertFailsWith<Exception> {
            parsePublicXml(ByteArrayInputStream(withDoctype.toByteArray()))
        }

        val emptyResources = """<?xml version="1.0" encoding="utf-8"?><resources />"""
        assertEquals(0, LinimalResourceIds.loadFromStream(ByteArrayInputStream(emptyResources.toByteArray())))

        assertFailsWith<IllegalArgumentException> {
            LinimalResourceIds.loadFromPublicXml(File("/nonexistent/linimal/public.xml"))
        }
    }

    @Test
    fun `reset clears previously loaded entries`() {
        LinimalResourceIds.loadFromMap(mapOf(("id" to "sample") to 0x7f0b0001))
        assertEquals(0x7f0b0001, LinimalResourceIds.id("sample"))

        LinimalResourceIds.reset()

        assertEquals(0, LinimalResourceIds.size())
        assertNull(LinimalResourceIds.id("sample"))
    }
}
