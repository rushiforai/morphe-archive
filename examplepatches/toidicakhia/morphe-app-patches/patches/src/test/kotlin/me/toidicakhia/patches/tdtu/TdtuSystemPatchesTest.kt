package me.toidicakhia.patches.tdtu

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.system.applyDisableImpellerManifest
import me.toidicakhia.patches.tdtu.system.tdtuDisableImpellerPatch
import me.toidicakhia.patches.tdtu.system.tdtuDisableInAppUpdatesPatch
import me.toidicakhia.patches.tdtu.system.tdtuDisablePlayStoreUpdatesPatch
import org.w3c.dom.Document
import org.w3c.dom.Element
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TdtuSystemPatchesTest {

    private companion object {
        const val IMPELLER_META_KEY = "io.flutter.embedding.android.EnableImpeller"
    }

    private fun directMetaDataElements(doc: Document): List<Element> =
        directChildElements(doc.getElementsByTagName("application").item(0) as Element, "meta-data")

    @Test
    fun `system patches declare exact metadata, defaults, compatibility, and dependencies`() {
        // 1. TdtuDisableInAppUpdatesPatch
        assertEquals("Disable in-app update prompts", tdtuDisableInAppUpdatesPatch.name)
        assertEquals(
            "Suppresses UpgradeAlert Play Store update dialogs inside TDTU Student without spoofing the displayed app version.",
            tdtuDisableInAppUpdatesPatch.description,
        )
        assertTrue(tdtuDisableInAppUpdatesPatch.default)
        assertNull(tdtuDisableInAppUpdatesPatch.category)
        assertTrue(tdtuDisableInAppUpdatesPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertEquals(1, tdtuDisableInAppUpdatesPatch.dependencies.size)
        assertTrue(tdtuPrefsHookPatch in tdtuDisableInAppUpdatesPatch.dependencies)

        // 2. TdtuDisablePlayStoreUpdatesPatch
        assertEquals("Disable Play Store auto-updates", tdtuDisablePlayStoreUpdatesPatch.name)
        assertEquals(
            "Prevents Google Play Store from overwriting the patched TDTU Student build while preserving the real version code inside the app.",
            tdtuDisablePlayStoreUpdatesPatch.description,
        )
        assertTrue(tdtuDisablePlayStoreUpdatesPatch.default)
        assertNull(tdtuDisablePlayStoreUpdatesPatch.category)
        assertTrue(tdtuDisablePlayStoreUpdatesPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertEquals(1, tdtuDisablePlayStoreUpdatesPatch.dependencies.size)
        val manifestDep = tdtuDisablePlayStoreUpdatesPatch.dependencies.single()
        assertNull(manifestDep.name)
        assertNull(manifestDep.description)

        // 3. TdtuDisableImpellerPatch
        assertEquals("Disable Impeller renderer", tdtuDisableImpellerPatch.name)
        assertEquals(
            "Forces Flutter to use the Skia rendering backend instead of Impeller Vulkan/GLES to avoid GPU glitches or jank on affected devices.",
            tdtuDisableImpellerPatch.description,
        )
        assertFalse(tdtuDisableImpellerPatch.default)
        assertNull(tdtuDisableImpellerPatch.category)
        assertTrue(tdtuDisableImpellerPatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)
        assertTrue(tdtuDisableImpellerPatch.dependencies.isEmpty())
    }

    @Test
    fun `applyDisableImpellerManifest inserts EnableImpeller false under application`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tdtu.edu.vn.apptdtsinhvien">
                <application android:label="TDTU Student">
                    <meta-data android:name="flutterEmbedding" android:value="2" />
                </application>
            </manifest>
        """.trimIndent()

        for (nsAware in listOf(false, true)) {
            val doc = parseXml(xml, namespaceAware = nsAware)
            applyDisableImpellerManifest(doc)

            val metaData = directMetaDataElements(doc)
            val impellerNodes = metaData.filter { it.getAttribute("android:name") == IMPELLER_META_KEY }
            assertEquals(1, impellerNodes.size, "Expected single EnableImpeller meta-data (nsAware=$nsAware)")
            assertEquals("false", impellerNodes.single().getAttribute("android:value"))

            val embeddingNodes = metaData.filter { it.getAttribute("android:name") == "flutterEmbedding" }
            assertEquals(1, embeddingNodes.size)
            assertEquals("2", embeddingNodes.single().getAttribute("android:value"))
        }
    }

    @Test
    fun `applyDisableImpellerManifest replaces existing EnableImpeller true without duplicates`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tdtu.edu.vn.apptdtsinhvien">
                <application android:label="TDTU Student">
                    <meta-data android:name="io.flutter.embedding.android.EnableImpeller" android:value="true" />
                    <meta-data android:name="flutterEmbedding" android:value="2" />
                </application>
            </manifest>
        """.trimIndent()

        for (nsAware in listOf(false, true)) {
            val doc = parseXml(xml, namespaceAware = nsAware)
            applyDisableImpellerManifest(doc)
            // Idempotent when applied twice.
            applyDisableImpellerManifest(doc)

            val metaData = directMetaDataElements(doc)
            val impellerNodes = metaData.filter { it.getAttribute("android:name") == IMPELLER_META_KEY }
            assertEquals(1, impellerNodes.size, "Must replace existing entry without duplicates (nsAware=$nsAware)")
            assertEquals("false", impellerNodes.single().getAttribute("android:value"))
            assertEquals(2, metaData.size)
        }
    }

    @Test
    fun `applyDisableImpellerManifest throws PatchException when application element is missing`() {
        val doc = parseXml(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="tdtu.edu.vn.apptdtsinhvien" />""",
        )
        assertFailsWith<PatchException> {
            applyDisableImpellerManifest(doc)
        }
    }
}
