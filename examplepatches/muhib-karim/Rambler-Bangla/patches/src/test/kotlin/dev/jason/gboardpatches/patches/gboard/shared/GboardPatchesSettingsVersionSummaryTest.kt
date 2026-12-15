package dev.jason.gboardpatches.patches.gboard.shared

import dev.jason.gboardpatches.patches.gboard.registry.GboardPublishedPatchCatalog
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

class GboardPatchesSettingsVersionSummaryTest {
    @Test
    fun `summary renders the installed rambler bangla version`() {
        assertEquals("Rambler Bangla v40.16.0", patchesEntrySummary("40.16.0"))
    }

    @Test
    fun `patches entry exposes the version summary on every settings page`() {
        val manifest = loadFixture(MANIFEST_FIXTURE)
        val settings = listOf(loadFixture(SETTINGS_FIXTURE), loadFixture(SETTINGS_LEGACY_FIXTURE))

        applyGboardPatchesSettings(manifest, settings)

        settings.forEach { document ->
            val entry = elements(document, HEADER_PREFERENCE_TAG).single { element ->
                androidAttribute(element, "key") == "gboard_patches_entry"
            }
            val summary = androidAttribute(entry, "summary")
            assertNotNull(summary)
            assertTrue(
                "Expected a version summary, got '$summary'",
                summary!!.startsWith("Rambler Bangla v"),
            )
            assertTrue(summary.removePrefix("Rambler Bangla v").isNotEmpty())
        }
    }

    @Test
    fun `published catalog exposes the stable emoji fast-access row patch`() {
        val patch = GboardPublishedPatchCatalog.morpheRegistrations.single { registered ->
            registered.name == "Stable Emoji Fast-Access Row"
        }

        assertTrue(patch.default)
        assertTrue(patch.dependencies.isNotEmpty())
    }

    private fun loadFixture(path: String): Document {
        val bytes = checkNotNull(javaClass.getResourceAsStream(path)) {
            "Missing fixture $path"
        }.use { it.readBytes() }
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        return factory.newDocumentBuilder().parse(ByteArrayInputStream(bytes))
    }

    private fun elements(document: Document, tagName: String): List<Element> {
        val nodes = document.getElementsByTagName(tagName)
        return (0 until nodes.length).map { index -> nodes.item(index) as Element }
    }

    private fun androidAttribute(element: Element, localName: String): String? {
        val namespaced = element.getAttributeNS(ANDROID_NS, localName)
        if (namespaced.isNotBlank()) {
            return namespaced
        }
        return element.getAttribute("android:$localName").takeIf { it.isNotBlank() }
    }

    private companion object {
        const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
        const val HEADER_PREFERENCE_TAG =
            "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
        const val MANIFEST_FIXTURE = "/gboard/18.5.3/packagerename/AndroidManifest.xml"
        const val SETTINGS_FIXTURE = "/gboard/18.5.3/packagerename/settings.xml"
        const val SETTINGS_LEGACY_FIXTURE =
            "/gboard/18.5.3/packagerename/settings_legacy.xml"
    }
}
