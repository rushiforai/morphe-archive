package me.toidicakhia.patches.claude

import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import me.toidicakhia.patches.claude.network.claudeTrustUserCertificatesPatch
import me.toidicakhia.patches.util.ensureBlockTrustAnchors
import org.w3c.dom.Document
import org.w3c.dom.Element

class ClaudeTrustUserCertificatesPatchTest {
    private fun parseXml(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    // Mirrors the stock 1.261218.19 config: no trust-anchors element, so
    // Android defaults to trusting system CAs only.
    private val stockConfig = """
        <network-security-config>
            <base-config cleartextTrafficPermitted="false"/>
            <domain-config cleartextTrafficPermitted="false">
                <domain includeSubdomains="true">localhost</domain>
            </domain-config>
        </network-security-config>
    """.trimIndent()

    private fun certificatesBySrc(block: Element): Map<String, Element> {
        val anchors = block.getElementsByTagName("trust-anchors")
        assertEquals(1, anchors.length, "expected exactly one trust-anchors element")
        val set = anchors.item(0) as Element
        val certs = set.getElementsByTagName("certificates")
        return (0 until certs.length)
            .map { certs.item(it) as Element }
            .associateBy { it.getAttribute("src") }
    }

    @Test
    fun `patch metadata targets Claude and is opt-in`() {
        assertEquals("Trust user certificates", claudeTrustUserCertificatesPatch.name)
        assertFalse(claudeTrustUserCertificatesPatch.default)
        assertNotNull(claudeTrustUserCertificatesPatch.description)
        val compat = claudeTrustUserCertificatesPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.anthropic.claude" })
    }

    @Test
    fun `adds system and user anchors to every config block`() {
        val config = parseXml(stockConfig)
        val root = config.documentElement
        for (tag in listOf("base-config", "domain-config")) {
            val block = root.getElementsByTagName(tag).item(0) as Element
            config.ensureBlockTrustAnchors(block, createIfMissing = true)

            val bySrc = certificatesBySrc(block)
            assertEquals(setOf("system", "user"), bySrc.keys)
            assertEquals("true", bySrc.getValue("user").getAttribute("overridePins"))
        }
    }

    @Test
    fun `keeps stock system trust when trust-anchors already lists only user`() {
        // Regression test: a trust-anchors element that lists only user CAs
        // makes Android distrust system CAs, so real certificates fail with
        // "Trust anchor for certification path not found" on direct traffic.
        val config = parseXml(
            """
            <network-security-config>
                <base-config>
                    <trust-anchors>
                        <certificates src="user"/>
                    </trust-anchors>
                </base-config>
            </network-security-config>
            """.trimIndent(),
        )
        val block = config.documentElement.getElementsByTagName("base-config").item(0) as Element
        config.ensureBlockTrustAnchors(block, createIfMissing = true)

        val bySrc = certificatesBySrc(block)
        assertEquals(setOf("system", "user"), bySrc.keys)
        assertEquals("true", bySrc.getValue("user").getAttribute("overridePins"))
    }

    @Test
    fun `is idempotent`() {
        val config = parseXml(stockConfig)
        val block = config.documentElement.getElementsByTagName("base-config").item(0) as Element
        config.ensureBlockTrustAnchors(block, createIfMissing = true)
        config.ensureBlockTrustAnchors(block, createIfMissing = true)

        val anchors = block.getElementsByTagName("trust-anchors").item(0) as Element
        val certs = anchors.getElementsByTagName("certificates")
        val srcs = (0 until certs.length).map { (certs.item(it) as Element).getAttribute("src") }
        assertEquals(listOf("system", "user"), srcs)
    }

    @Test
    fun `nested domain-config trust-anchors do not shadow outer domain-config`() {
        val config = parseXml(
            """
            <network-security-config>
                <domain-config>
                    <domain includeSubdomains="true">example.com</domain>
                    <domain-config>
                        <domain includeSubdomains="true">sub.example.com</domain>
                        <trust-anchors>
                            <certificates src="system"/>
                        </trust-anchors>
                    </domain-config>
                </domain-config>
            </network-security-config>
            """.trimIndent(),
        )
        val outerDomain = config.documentElement.getElementsByTagName("domain-config").item(0) as Element
        val innerDomain = config.documentElement.getElementsByTagName("domain-config").item(1) as Element

        config.ensureBlockTrustAnchors(outerDomain, createIfMissing = true)
        config.ensureBlockTrustAnchors(innerDomain, createIfMissing = true)

        val outerDirectAnchors = (0 until outerDomain.childNodes.length)
            .mapNotNull { outerDomain.childNodes.item(it) as? Element }
            .filter { it.tagName == "trust-anchors" }
        assertEquals(1, outerDirectAnchors.size, "Outer domain-config must receive its own trust-anchors")
        val outerCerts = (0 until outerDirectAnchors[0].childNodes.length)
            .mapNotNull { outerDirectAnchors[0].childNodes.item(it) as? Element }
            .filter { it.tagName == "certificates" }
            .associateBy { it.getAttribute("src") }
        assertEquals(setOf("system", "user"), outerCerts.keys)
        assertEquals("true", outerCerts.getValue("user").getAttribute("overridePins"))

        val innerDirectAnchors = (0 until innerDomain.childNodes.length)
            .mapNotNull { innerDomain.childNodes.item(it) as? Element }
            .filter { it.tagName == "trust-anchors" }
        assertEquals(1, innerDirectAnchors.size)
        val innerCerts = (0 until innerDirectAnchors[0].childNodes.length)
            .mapNotNull { innerDirectAnchors[0].childNodes.item(it) as? Element }
            .filter { it.tagName == "certificates" }
            .associateBy { it.getAttribute("src") }
        assertEquals(setOf("system", "user"), innerCerts.keys)
        assertEquals("true", innerCerts.getValue("user").getAttribute("overridePins"))
    }
}
