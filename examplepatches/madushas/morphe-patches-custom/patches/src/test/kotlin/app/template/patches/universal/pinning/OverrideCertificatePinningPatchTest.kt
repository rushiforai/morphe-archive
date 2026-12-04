package app.template.patches.universal.pinning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

class OverrideCertificatePinningPatchTest {
    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(InputSource(StringReader(xml)))

    private fun certificates(section: Element, source: String): List<Element> =
        (0 until section.getElementsByTagName("certificates").length)
            .map { section.getElementsByTagName("certificates").item(it) as Element }
            .filter { it.getAttribute("src") == source }

    @Test
    fun `existing configs trust user CAs override pins and preserve system CAs`() {
        val doc = parse(
            """
            <network-security-config>
                <base-config>
                    <trust-anchors><certificates src="system" /></trust-anchors>
                    <pin-set><pin digest="SHA-256">AA==</pin></pin-set>
                </base-config>
                <domain-config>
                    <trust-anchors><certificates src="user" overridePins="false" /></trust-anchors>
                </domain-config>
            </network-security-config>
            """.trimIndent(),
        )

        applyUserCaTrust(doc)

        val base = doc.getElementsByTagName("base-config").item(0) as Element
        val domain = doc.getElementsByTagName("domain-config").item(0) as Element
        assertEquals(1, certificates(base, "system").size)
        assertEquals(1, certificates(base, "user").size)
        assertEquals("true", certificates(base, "user").single().getAttribute("overridePins"))
        assertEquals("true", certificates(domain, "user").single().getAttribute("overridePins"))
        assertEquals("", doc.getElementsByTagName("pin-set").item(0).attributes.getNamedItem("overridePins")?.nodeValue ?: "")
    }

    @Test
    fun `empty config gains base config with system and overriding user anchors`() {
        val doc = parse("<network-security-config />")

        applyUserCaTrust(doc)

        val base = doc.getElementsByTagName("base-config").item(0) as Element
        assertEquals(1, certificates(base, "system").size)
        assertEquals(1, certificates(base, "user").size)
        assertEquals("true", certificates(base, "user").single().getAttribute("overridePins"))
    }

    @Test
    fun `debug overrides are covered without duplicating anchors on repeated runs`() {
        val doc = parse(
            """
            <network-security-config>
                <debug-overrides>
                    <trust-anchors><certificates src="user" /></trust-anchors>
                </debug-overrides>
            </network-security-config>
            """.trimIndent(),
        )

        applyUserCaTrust(doc)
        applyUserCaTrust(doc)

        val debug = doc.getElementsByTagName("debug-overrides").item(0) as Element
        assertEquals(1, certificates(debug, "system").size)
        assertEquals(1, certificates(debug, "user").size)
        assertEquals("true", certificates(debug, "user").single().getAttribute("overridePins"))
    }

    @Test
    fun `every user certificate is updated and every config keeps one system anchor`() {
        val doc = parse(
            """
            <network-security-config>
                <domain-config>
                    <trust-anchors>
                        <certificates src="user" />
                        <certificates src="user" overridePins="false" />
                    </trust-anchors>
                </domain-config>
            </network-security-config>
            """.trimIndent(),
        )

        applyUserCaTrust(doc)

        val domain = doc.getElementsByTagName("domain-config").item(0) as Element
        assertEquals(2, certificates(domain, "user").size)
        certificates(domain, "user").forEach {
            assertEquals("true", it.getAttribute("overridePins"))
        }
        assertEquals(1, certificates(domain, "system").size)
        assertTrue(doc.getElementsByTagName("pin-set").length == 0)
    }
}
