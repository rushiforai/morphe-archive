package dev.zioyre.ramblercustomendpoint.patches

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDateTime

class PatchCatalogTest {
    @Test
    fun catalogPublishesExactlyOneDefaultOnGboardPatch() {
        val patches = PatchCatalog.morpheRegistrations
        assertEquals(listOf("Rambler Custom Endpoint"), patches.map { it.name })
        val patch = patches.single()
        assertTrue(patch.default)
        assertTrue(patch.description.orEmpty().length in 40..400)
        val compat = patch.compatibility!!.single()
        assertEquals(GBOARD_PACKAGE, compat.packageName)
        assertTrue(compat.targets.any { it.version == VERIFIED_GBOARD_VERSION && !it.isExperimental })
        assertTrue(compat.targets.any { it.version == EXPERIMENTAL_GBOARD_VERSION && it.isExperimental })
        // Same verified target string as GboardWu v4.5.0 and Rambler Enhancements v1.3.8.
        assertEquals("18.5.4.993608717-release-arm64-v8a", VERIFIED_GBOARD_VERSION)
    }

    @Test
    fun publishedInventoryMatchesCommittedPatchesList() {
        val inventory = JsonParser.parseString(PatchCatalog.publishedInventory("1.0.0")).asJsonObject
        val entry = inventory.getAsJsonArray("patches").single().asJsonObject
        assertEquals("Rambler Custom Endpoint", entry.get("name").asString)
        val versions = entry.getAsJsonObject("compatiblePackages").getAsJsonArray(GBOARD_PACKAGE)
            .map { it.asString }
        assertEquals(listOf(VERIFIED_GBOARD_VERSION, EXPERIMENTAL_GBOARD_VERSION), versions)
        // Internal resource patch is unnamed so it never shows up as a user-facing toggle.
        assertEquals(0, entry.getAsJsonArray("dependencies").size())

        val committed = listOf(File("patches-list.json"), File("../patches-list.json")).firstOrNull { it.isFile }
        if (committed != null) {
            val json = JsonParser.parseString(committed.readText()).asJsonObject
            val names = json.getAsJsonArray("patches").map { it.asJsonObject.get("name").asString }
            assertEquals(listOf("Rambler Custom Endpoint"), names)
        }
    }

    @Test
    fun patchesBundleJsonUsesMorpheLocalDateTimeSchema() {
        val bundle = listOf(File("patches-bundle.json"), File("../patches-bundle.json")).first { it.isFile }
        val json = JsonParser.parseString(bundle.readText()).asJsonObject
        // Morphe Manager parses created_at with LocalDateTime.parse (no zone suffix allowed).
        val created = LocalDateTime.parse(json.get("created_at").asString)
        assertTrue(created.year >= 2026)
        assertTrue(json.get("download_url").asString.endsWith(".mpp"))
        assertTrue(json.get("download_url").asString.contains("Zioyre/gboard-rambler-custom-endpoint"))
        assertFalse(json.get("version").asString.isBlank())
    }

    @Test
    fun identifiersNeverCollideWithOtherPacks() {
        assertTrue(OPEN_SETTINGS_ACTION.startsWith("dev.zioyre.ramblercustomendpoint."))
        assertFalse(OPEN_SETTINGS_ACTION == "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS")
        assertTrue(SETTINGS_ACTIVITY_CLASS.startsWith(EXTENSION_PACKAGE))
        listOf(PREF_KEY_CATEGORY, PREF_KEY_ENTRY, PREF_KEY_VOICE_CATEGORY, PREF_KEY_VOICE_ENTRY).forEach {
            assertTrue(it, it.startsWith("pref_rce_"))
        }
        ResourceInjection.ENGLISH_STRINGS.forEach { (name, _) -> assertTrue(name.startsWith("rce_")) }
    }
}
