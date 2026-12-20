package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardPublishedPatchCatalogContractTest {
    @Test
    fun catalogExposesEachPublishedMorpheRegistrationExactlyOnce() {
        val regs = GboardPublishedPatchCatalog.morpheRegistrations
        assertTrue(regs.isNotEmpty())
        assertEquals(regs.size, regs.map { it.name }.distinct().size)
        assertSame(gboardInlineSuggestionsFlagPatch, regs.single { it.name == "Inline Suggestions" })
        assertSame(gboardSignatureBypassPatch, regs.single { it.name == "Add Gboard Signature Bypass" })
        assertSame(gboardOcrScanTextPatch, regs.single { it.name == "Enable OCR / Scan Text" })
    }

    @Test
    fun catalogRendersThePublishedInventoryFromItsMorpheRegistrations() {
        val inventory = generatedPublishedInventory("test-version")
        val patches = inventory.getAsJsonArray("patches").map { it.asJsonObject }
        assertEquals("test-version", inventory.get("version").asString)
        assertEquals(patches.map { it.get("name").asString }.sorted(), patches.map { it.get("name").asString })

        val inline = patches.single { it.get("name").asString == "Inline Suggestions" }
        assertTrue(inline.get("use").asBoolean)
        assertEquals(emptyList<String>(), inline.getAsJsonArray("dependencies").map { it.asString })
        assertEquals(listOf(GBOARD_TARGET_VER), inline.getAsJsonObject("compatiblePackages").getAsJsonArray(GBOARD_PKG).map { it.asString })
        assertTrue(inline.getAsJsonArray("options").isEmpty)
    }

    @Test
    fun catalogUsesOnlyTheGeneratedTargetAdmission() {
        val patches = generatedPublishedPatches()
        assertMatchesPublishedRegistrationCount(patches.size)
        assertEquals(
            setOf(GboardTargetAdmission.packageName),
            patches.flatMap { it.getAsJsonObject("compatiblePackages").keySet() }.toSet(),
        )
        assertEquals(
            GboardTargetAdmission.versionNames.toSet(),
            patches.flatMap { it.getAsJsonObject("compatiblePackages").getAsJsonArray(GboardTargetAdmission.packageName).map { v -> v.asString } }.toSet(),
        )
    }
}
