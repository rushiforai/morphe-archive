package app.template.patches.ninjavpn

import app.morphe.patcher.patch.PatchException
import app.template.patches.ninjavpn.ads.NINJA_AD_COMPONENTS
import app.template.patches.ninjavpn.ads.NINJA_AD_METADATA
import app.template.patches.ninjavpn.ads.NINJA_AD_PERMISSIONS
import app.template.patches.ninjavpn.ads.applyNinjaAdManifest
import app.template.patches.ninjavpn.debloat.NINJA_DEBLOAT_COMPONENTS
import app.template.patches.ninjavpn.debloat.applyNinjaDebloatManifest
import app.template.patches.ninjavpn.trackers.NINJA_INSTALL_REFERRER_PERMISSION
import app.template.patches.ninjavpn.trackers.NINJA_TRACKER_COMPONENTS
import app.template.patches.ninjavpn.trackers.NINJA_TRACKER_OPT_OUTS
import app.template.patches.ninjavpn.trackers.applyNinjaTrackerManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

/** Manifest transformations for the Ninja VPN ad / tracker / debloat patches. */
class NinjaManifestTest {

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

    private fun Document.elements(tag: String): List<org.w3c.dom.Element> {
        val nodes = getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it) as org.w3c.dom.Element }
    }

    private fun Document.byName(name: String): org.w3c.dom.Element =
        elements("*").single { it.getAttribute("android:name") == name }

    private fun manifest(
        adComponents: List<String> = NINJA_AD_COMPONENTS,
        trackerComponents: List<String> = NINJA_TRACKER_COMPONENTS,
        debloatComponents: List<String> = NINJA_DEBLOAT_COMPONENTS,
        permissions: Set<String> = NINJA_AD_PERMISSIONS + NINJA_INSTALL_REFERRER_PERMISSION,
        metadata: List<String> = NINJA_AD_METADATA.toList(),
    ): String {
        val components = buildString {
            adComponents.forEach { append("""<provider android:name="$it" android:exported="false"/>""") }
            trackerComponents.forEach { append("""<service android:name="$it" android:exported="false"/>""") }
            debloatComponents.forEach { append("""<service android:name="$it" android:exported="false"/>""") }
            metadata.forEach { append("""<meta-data android:name="$it" android:value="x"/>""") }
        }
        val permissionXml = permissions.joinToString("") {
            """<uses-permission android:name="$it"/>"""
        }
        return """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android"
                package="app.ninjavpn.android">
                $permissionXml
                <application android:label="Ninja VPN">
                    $components
                </application>
            </manifest>
        """.trimIndent()
    }

    @Test
    fun `remove ads disables AdMob components and strips advertising permissions`() {
        val doc = parse(manifest())
        applyNinjaAdManifest(doc)

        NINJA_AD_COMPONENTS.forEach {
            assertEquals("$it not disabled", "false", doc.byName(it).getAttribute("android:enabled"))
        }
        NINJA_AD_PERMISSIONS.forEach {
            assertFalse("$it still declared", doc.elements("uses-permission").any { p ->
                p.getAttribute("android:name") == it
            })
        }
        NINJA_AD_METADATA.forEach {
            assertFalse("$it still present", doc.elements("meta-data").any { m ->
                m.getAttribute("android:name") == it
            })
        }
        // Billing / install-referrer are out of scope for the ads patch.
        assertTrue(doc.elements("uses-permission").any {
            it.getAttribute("android:name") == NINJA_INSTALL_REFERRER_PERMISSION
        })
    }

    @Test
    fun `remove ads fails closed when an AdMob component is missing`() {
        val doc = parse(manifest(adComponents = NINJA_AD_COMPONENTS.drop(1)))
        try {
            applyNinjaAdManifest(doc)
            throw AssertionError("expected PatchException")
        } catch (expected: PatchException) {
            assertTrue(expected.message.orEmpty().contains(NINJA_AD_COMPONENTS.first()))
        }
    }

    @Test
    fun `disable trackers disables measurement and writes opt-outs`() {
        val doc = parse(manifest())
        applyNinjaTrackerManifest(doc)

        NINJA_TRACKER_COMPONENTS.forEach {
            assertEquals("$it not disabled", "false", doc.byName(it).getAttribute("android:enabled"))
        }
        NINJA_TRACKER_OPT_OUTS.forEach { (name, value) ->
            val meta = doc.elements("meta-data").single { it.getAttribute("android:name") == name }
            assertEquals(value, meta.getAttribute("android:value"))
        }
        assertFalse(doc.elements("uses-permission").any {
            it.getAttribute("android:name") == NINJA_INSTALL_REFERRER_PERMISSION
        })
        // The ads permissions are left to the ads patch.
        assertTrue(doc.elements("uses-permission").any {
            it.getAttribute("android:name") == "com.google.android.gms.permission.AD_ID"
        })
    }

    @Test
    fun `disable trackers fails closed when the referrer permission is missing`() {
        val doc = parse(manifest(permissions = NINJA_AD_PERMISSIONS))
        try {
            applyNinjaTrackerManifest(doc)
            throw AssertionError("expected PatchException")
        } catch (expected: PatchException) {
            assertTrue(expected.message.orEmpty().contains(NINJA_INSTALL_REFERRER_PERMISSION))
        }
    }

    @Test
    fun `debloat disables dead WorkManager and Room components`() {
        val doc = parse(manifest())
        applyNinjaDebloatManifest(doc)

        NINJA_DEBLOAT_COMPONENTS.forEach {
            assertEquals("$it not disabled", "false", doc.byName(it).getAttribute("android:enabled"))
            assertEquals("$it still exported", "false", doc.byName(it).getAttribute("android:exported"))
        }
    }

    @Test
    fun `debloat fails closed when a component is missing`() {
        val doc = parse(manifest(debloatComponents = NINJA_DEBLOAT_COMPONENTS.dropLast(1)))
        try {
            applyNinjaDebloatManifest(doc)
            throw AssertionError("expected PatchException")
        } catch (expected: PatchException) {
            assertTrue(expected.message.orEmpty().contains(NINJA_DEBLOAT_COMPONENTS.last()))
        }
    }
}
