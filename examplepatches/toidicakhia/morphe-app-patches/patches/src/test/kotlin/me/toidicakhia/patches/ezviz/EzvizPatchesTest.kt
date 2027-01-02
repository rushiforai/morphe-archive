package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

class EzvizPatchesTest {

    private val allPatches: List<Patch> = listOf(
        ezvizBlockFirmwareUpgradePatch,
        ezvizSignatureCheckPatch,
        ezvizSslUnpinningPatch,
        ezvizDisableAppUpdatePatch,
        ezvizDisableTelemetryPatch,
        ezvizHideMallTabPatch,
        ezvizHidePromosPatch,
        ezvizHideShortPlayTabPatch,
        ezvizRemoveAdsPatch,
        ezvizRemoveWatermarkPatch,
        ezvizDisableBatteryOptimizationPromptPatch,
    )

    @Test
    fun `all EZVIZ patches target the EZVIZ compatibility entries with unique names`() {
        assertEquals(11, allPatches.size)
        val names = allPatches.map { assertNotNull(it.name, "Missing patch name") }
        assertEquals(11, names.toSet().size, "Patch names must be unique: $names")

        for (patch in allPatches) {
            val compatibility = assertNotNull(patch.compatibility, "Missing compatibility on ${patch.name}")
            assertTrue(EZVIZ_COMPATIBILITY in compatibility,
                "Expected EZVIZ_COMPATIBILITY on ${patch.name}")
            assertTrue(EZVIZ_XAPK_COMPATIBILITY in compatibility,
                "Expected EZVIZ_XAPK_COMPATIBILITY on ${patch.name}")
            assertTrue(compatibility.all { it.packageName == "com.ezviz" })
        }
    }

    @Test
    fun `default patch selection matches the published defaults`() {
        assertTrue(ezvizBlockFirmwareUpgradePatch.default == true)
        assertTrue(ezvizSignatureCheckPatch.default == true)
        assertFalse(ezvizSslUnpinningPatch.default == true)
        assertTrue(ezvizDisableAppUpdatePatch.default == true)
        assertTrue(ezvizDisableTelemetryPatch.default == true)
        assertTrue(ezvizHideMallTabPatch.default == true)
        assertTrue(ezvizHidePromosPatch.default == true)
        assertTrue(ezvizHideShortPlayTabPatch.default == true)
        assertTrue(ezvizRemoveAdsPatch.default == true)
        assertFalse(ezvizRemoveWatermarkPatch.default == true)
        assertTrue(ezvizDisableBatteryOptimizationPromptPatch.default == true)
    }

    @Test
    fun `telemetry patch declares the Firebase and Facebook collection manifest dependency`() {
        assertTrue(ezvizTelemetryManifestPatch in ezvizDisableTelemetryPatch.dependencies)
    }
}
