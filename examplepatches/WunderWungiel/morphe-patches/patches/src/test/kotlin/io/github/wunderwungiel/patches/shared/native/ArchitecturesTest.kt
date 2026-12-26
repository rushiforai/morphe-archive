package io.github.wunderwungiel.patches.shared.native

import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchAvailability
import io.github.wunderwungiel.patches.eduvulcan.pullToRefreshPatch
import io.github.wunderwungiel.patches.eduvulcan.webMessagesPatch
import io.github.wunderwungiel.patches.fruitninja.fixHighRefreshRatePatch
import kotlin.test.*
import io.github.wunderwungiel.patches.eduvulcan.unlockPremiumPatch as eduVulcanPremiumPatch
import io.github.wunderwungiel.patches.stepsapp.unlockPremiumPatch as stepsAppPremiumPatch

class ArchitecturesTest {
    private fun assertEnabledOnlyFor(patch: Patch<*>, vararg expected: ApkArchitecture) {
        for (installer in InstallerType.entries) for (architecture in ApkArchitecture.entries) {
            val availability = if (architecture in expected) PatchAvailability.ENABLED else PatchAvailability.UNAVAILABLE
            assertEquals(availability, patch.availability!!.resolve(installer, architecture), "${patch.name} $architecture")
        }
    }

    @Test
    fun `native patches are available only for the ABIs they cover`() {
        for (patch in listOf(eduVulcanPremiumPatch, pullToRefreshPatch, webMessagesPatch)) {
            assertEnabledOnlyFor(patch, ApkArchitecture.ARM64_V8A, ApkArchitecture.UNIVERSAL)
        }
        for (patch in listOf(fixHighRefreshRatePatch, stepsAppPremiumPatch)) {
            assertEnabledOnlyFor(patch, ApkArchitecture.ARM64_V8A, ApkArchitecture.ARMEABI_V7A, ApkArchitecture.UNIVERSAL)
        }
    }
}
