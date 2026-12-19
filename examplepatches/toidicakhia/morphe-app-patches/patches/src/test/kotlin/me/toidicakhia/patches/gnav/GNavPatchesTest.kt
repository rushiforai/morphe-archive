package me.toidicakhia.patches.gnav

import me.toidicakhia.patches.gnav.account.gnavDisableForcedSignOutPatch
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.misc.gnavDisableUpdatePromptsPatch
import me.toidicakhia.patches.gnav.misc.gnavNavigationUxTweaksPatch
import me.toidicakhia.patches.gnav.premium.gnavUnlockPremiumPatch
import me.toidicakhia.patches.gnav.privacy.gnavDisableTelemetryPatch
import me.toidicakhia.patches.gnav.system.gnavMicroGSupportPatch
import me.toidicakhia.patches.gnav.watch.gnavUnlockHuaweiHealthPatch
import me.toidicakhia.patches.gnav.watch.gnavUnlockMiFitnessPatch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GNavPatchesTest {
    @Test
    fun `patch metadata, defaults, and compatibility match G Navigation 2_7, 2_8, and 2_9 releases`() {
        val compat = GNAV_COMPATIBILITY
        assertEquals("com.gnavigation.mobile", compat.packageName)
        assertEquals("G Navigation", compat.name)
        assertTrue(compat.signatures?.contains(GNAV_SIGNATURE_SHA256) == true)

        assertEquals(listOf("2.9", "2.8", "2.7"), compat.targets.map { it.version })
        assertEquals(
            listOf(2148, 2130, 2106),
            compat.targets.map { it.versionCodes?.values?.distinct()?.singleOrNull() },
        )
        assertTrue(compat.targets.all { it.minSdk == 32 })

        val defaultEnabledPatches = listOf(
            gnavBypassIntegrityPatch,
            gnavUnlockPremiumPatch,
        )
        val defaultDisabledPatches = listOf(
            gnavMicroGSupportPatch,
            gnavUnlockMiFitnessPatch,
            gnavUnlockHuaweiHealthPatch,
            gnavDisableUpdatePromptsPatch,
            gnavDisableTelemetryPatch,
            gnavDisableForcedSignOutPatch,
            gnavNavigationUxTweaksPatch,
        )
        val allPatches = defaultEnabledPatches + defaultDisabledPatches

        assertEquals(9, allPatches.size)
        assertEquals(9, allPatches.mapNotNull { it.name }.toSet().size)

        for (patch in defaultEnabledPatches) {
            assertNotNull(patch.name)
            assertTrue(patch.default, "Expected default=true for ${patch.name}")
            assertTrue(
                patch.compatibility?.contains(compat) == true,
                "Missing GNAV_COMPATIBILITY on ${patch.name}",
            )
        }

        for (patch in defaultDisabledPatches) {
            assertNotNull(patch.name)
            assertFalse(patch.default, "Expected default=false for ${patch.name}")
            assertTrue(
                patch.compatibility?.contains(compat) == true,
                "Missing GNAV_COMPATIBILITY on ${patch.name}",
            )
        }

        val dependentPatches = listOf(
            gnavUnlockPremiumPatch,
            gnavMicroGSupportPatch,
            gnavUnlockMiFitnessPatch,
            gnavUnlockHuaweiHealthPatch,
            gnavDisableUpdatePromptsPatch,
            gnavDisableTelemetryPatch,
            gnavDisableForcedSignOutPatch,
            gnavNavigationUxTweaksPatch,
        )
        for (patch in dependentPatches) {
            assertTrue(
                gnavBypassIntegrityPatch in patch.dependencies,
                "Expected gnavBypassIntegrityPatch dependency on ${patch.name}",
            )
        }
    }

    @Test
    fun `optional patch options expose expected keys and defaults`() {
        val xiaomiDirectBle = assertNotNull(
            gnavBypassIntegrityPatch.options["xiaomiDirectBle"],
            "Missing xiaomiDirectBle option on gnavBypassIntegrityPatch",
        )
        assertEquals(true, xiaomiDirectBle.default)

        val enableHiddenTools = assertNotNull(
            gnavUnlockMiFitnessPatch.options["enableHiddenTools"],
            "Missing enableHiddenTools option on gnavUnlockMiFitnessPatch",
        )
        assertEquals(true, enableHiddenTools.default)

        val preserveUnpaved = assertNotNull(
            gnavNavigationUxTweaksPatch.options["preserveUnpavedRoadSetting"],
            "Missing preserveUnpavedRoadSetting option on gnavNavigationUxTweaksPatch",
        )
        assertEquals(true, preserveUnpaved.default)

        val autoAcceptConsent = assertNotNull(
            gnavNavigationUxTweaksPatch.options["autoAcceptPrivacyConsent"],
            "Missing autoAcceptPrivacyConsent option on gnavNavigationUxTweaksPatch",
        )
        assertEquals(false, autoAcceptConsent.default)

        val forceRoadSign = assertNotNull(
            gnavNavigationUxTweaksPatch.options["forceRoadSignDisplay"],
            "Missing forceRoadSignDisplay option on gnavNavigationUxTweaksPatch",
        )
        assertEquals(false, forceRoadSign.default)
    }
}
