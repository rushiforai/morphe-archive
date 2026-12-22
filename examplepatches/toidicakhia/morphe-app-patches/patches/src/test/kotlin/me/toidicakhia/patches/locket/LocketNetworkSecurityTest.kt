package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import me.toidicakhia.patches.locket.network.NetworkSecurityPlan
import me.toidicakhia.patches.locket.network.buildDefaultNetworkSecurityConfig
import me.toidicakhia.patches.locket.network.resolveLocketNetworkSecurityPlan
import me.toidicakhia.patches.util.addUserTrustAnchors
import org.w3c.dom.Document
import org.w3c.dom.Element

class LocketNetworkSecurityTest {
    private fun parseXml(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `creates default config with cleartext false when manifest omits attributes`() {
        val manifest = parseXml(
            """
            <manifest package="com.locket.Locket">
                <application android:name=".LocketApplication" />
            </manifest>
            """.trimIndent(),
        )
        val plan = resolveLocketNetworkSecurityPlan(manifest)
        assertEquals(NetworkSecurityPlan.CreateDefault(cleartextPermitted = false), plan)

        val application = manifest.getElementsByTagName("application").item(0) as Element
        assertEquals("@xml/network_security_config", application.getAttribute("android:networkSecurityConfig"))
    }

    @Test
    fun `preserves usesCleartextTraffic true when creating default config`() {
        val manifest = parseXml(
            """
            <manifest package="com.locket.Locket">
                <application android:usesCleartextTraffic="true" />
            </manifest>
            """.trimIndent(),
        )
        val plan = resolveLocketNetworkSecurityPlan(manifest)
        assertEquals(NetworkSecurityPlan.CreateDefault(cleartextPermitted = true), plan)

        val xml = buildDefaultNetworkSecurityConfig(cleartextPermitted = true)
        assertTrue(xml.contains("""cleartextTrafficPermitted="true""""))
        assertTrue(xml.contains("""<certificates src="system" />"""))
        assertTrue(xml.contains("""<certificates src="user" overridePins="true" />"""))
    }

    @Test
    fun `resolves existing @xml networkSecurityConfig without overwriting manifest attribute`() {
        val manifest = parseXml(
            """
            <manifest package="com.locket.Locket">
                <application android:networkSecurityConfig="@xml/custom_nsc" />
            </manifest>
            """.trimIndent(),
        )
        val plan = resolveLocketNetworkSecurityPlan(manifest)
        assertEquals(NetworkSecurityPlan.Existing("res/xml/custom_nsc.xml"), plan)

        val application = manifest.getElementsByTagName("application").item(0) as Element
        assertEquals("@xml/custom_nsc", application.getAttribute("android:networkSecurityConfig"))
    }

    @Test
    fun `rejects missing application, invalid path, and non-xml reference`() {
        assertFailsWith<PatchException> {
            resolveLocketNetworkSecurityPlan(parseXml("""<manifest package="com.locket.Locket" />"""))
        }
        assertFailsWith<PatchException> {
            resolveLocketNetworkSecurityPlan(
                parseXml("""<manifest><application android:networkSecurityConfig="@xml/../evil" /></manifest>"""),
            )
        }
        assertFailsWith<PatchException> {
            resolveLocketNetworkSecurityPlan(
                parseXml("""<manifest><application android:networkSecurityConfig="@0x7f130001" /></manifest>"""),
            )
        }
    }

    @Test
    fun `existing network security config gets system and user trust anchors`() {
        val config = parseXml(
            """
            <network-security-config>
                <base-config cleartextTrafficPermitted="true" />
            </network-security-config>
            """.trimIndent(),
        )
        config.addUserTrustAnchors(createIfMissing = true)

        val baseConfig = config.documentElement.getElementsByTagName("base-config").item(0) as Element
        assertEquals("true", baseConfig.getAttribute("cleartextTrafficPermitted"))
        val certs = baseConfig.getElementsByTagName("certificates")
        val bySrc = (0 until certs.length)
            .map { certs.item(it) as Element }
            .associateBy { it.getAttribute("src") }
        assertEquals(setOf("system", "user"), bySrc.keys)
        assertEquals("true", bySrc.getValue("user").getAttribute("overridePins"))
    }
}
