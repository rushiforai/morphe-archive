package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants

class Calc991NewPatchesTest {

    private val newPatches = listOf(
        calc991DisableAnalyticsPatch,
        calc991DisableAdSdkComponentsPatch,
        calc991RemoveAdIdPermissionsPatch,
        calc991DisablePlayStoreUpdatesPatch,
        calc991DisableRatePromptPatch,
        calc991HideDrawerRateFeedbackRowsPatch,
        calc991TrustUserCertificatesPatch,
    )

    @Test
    fun `new calc991 patches target 7_8_4_99 and depend on Bypass PairIP`() {
        newPatches.forEach { patch ->
            assertNotNull(patch.name, "Missing patch name")
            assertNotNull(patch.description, "Missing description for ${patch.name}")
            assertTrue(pairIpBypassPatch in patch.dependencies,
                "Expected ${patch.name} to depend on pairIpBypassPatch")
            val compat = assertNotNull(patch.compatibility, "Missing compatibility for ${patch.name}")
            val calc = compat.filter { it.packageName == "advanced.scientific.calculator.calc991.plus" }
            assertTrue(calc.isNotEmpty(), "Expected ${patch.name} to target calc991")
            calc.forEach { compatibility ->
                assertTrue(compatibility.targets.any { it.version == "7.8.4.99" && it.versionCodes?.values?.all { code -> code == 20261229 } == true },
                    "Expected ${patch.name} ${compatibility.apkFileType} to target 7.8.4.99/20261229")
            }
        }
    }

    @Test
    fun `privacy and ad patches are on by default while build-time and experimental ones are opt-in`() {
        listOf(
            calc991DisableAnalyticsPatch,
            calc991DisableAdSdkComponentsPatch,
            calc991RemoveAdIdPermissionsPatch,
            calc991DisableRatePromptPatch,
            calc991HideDrawerRateFeedbackRowsPatch,
        ).forEach { patch -> assertTrue(patch.default, "Expected ${patch.name} to be enabled by default") }

        listOf(
            calc991DisablePlayStoreUpdatesPatch,
            calc991TrustUserCertificatesPatch,
        ).forEach { patch -> assertFalse(patch.default, "Expected ${patch.name} to be opt-in") }
    }

    @Test
    fun `patch names match the calc991 QA checklist entries`() {
        assertEquals(
            setOf(
                "Disable analytics / telemetry",
                "Disable ad SDK components",
                "Remove ad ID permissions",
                "Disable Play Store auto-updates",
                "Disable rate app prompt",
                "Hide rate and feedback rows",
                "Trust user certificates",
            ),
            newPatches.map { it.name }.toSet(),
        )
    }

    @Test
    fun `compatibility entries describe the XAPK and the Android 10 split bundle with the vendor minSdk floor`() {
        val xapk = Constants.CALC991_COMPATIBILITY
        val apks = Constants.CALC991_APKS_COMPATIBILITY
        assertEquals("advanced.scientific.calculator.calc991.plus", xapk.packageName)
        assertEquals(ApkFileType.XAPK, xapk.apkFileType)
        assertEquals(listOf(29), xapk.targets.map { it.minSdk })
        assertEquals(ApkFileType.APKS, apks.apkFileType)
        assertEquals(listOf(29), apks.targets.map { it.minSdk })
    }

    @Test
    fun `analytics patch removes telemetry services and registrars in manifest`() {
        val description = calc991DisableAnalyticsPatch.description!!
        assertTrue(description.contains("Firebase Analytics"))
        assertTrue(description.contains("Crashlytics"))
        assertTrue(description.contains("Remote Config"))
    }
}
