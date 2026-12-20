package dev.jason.gboardpatches.patches.gboard.shared

import dev.jason.gboardpatches.patches.gboard.registry.GboardPublishedPatchCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardPatchesSettingsVersionSummaryTest {
    @Test
    fun `summary renders the installed rambler bangla version`() {
        assertEquals("Rambler Bangla v40.18.0", patchesEntrySummary("40.18.0"))
    }

    @Test
    fun `patches entry exposes the version summary on every settings page`() {
        val manifest = parseTestXml(testFixtureBytes("/gboard/18.5.3/packagerename/AndroidManifest.xml"))
        val settings = listOf("/gboard/18.5.3/packagerename/settings.xml", "/gboard/18.5.3/packagerename/settings_legacy.xml")
            .map { parseTestXml(testFixtureBytes(it)) }
        applyGboardPatchesSettings(manifest, settings)
        settings.forEach { doc ->
            val entry = doc.xmlElementsByTag("com.google.android.libraries.inputmethod.settings.widget.HeaderPreference")
                .single { it.testAndroidAttr("key") == "gboard_patches_entry" }
            val summary = entry.testAndroidAttr("summary")
            assertNotNull(summary)
            assertTrue("Expected a version summary, got '$summary'", summary!!.startsWith("Rambler Bangla v"))
            assertTrue(summary.removePrefix("Rambler Bangla v").isNotEmpty())
        }
    }

    @Test
    fun `published catalog exposes the stable emoji fast-access row patch`() {
        val patch = GboardPublishedPatchCatalog.morpheRegistrations.single { it.name == "Stable Emoji Fast-Access Row" }
        assertTrue(patch.default)
        assertTrue(patch.dependencies.isNotEmpty())
    }
}
