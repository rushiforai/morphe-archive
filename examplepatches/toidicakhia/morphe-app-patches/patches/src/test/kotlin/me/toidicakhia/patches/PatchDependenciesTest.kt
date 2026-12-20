package me.toidicakhia.patches

import me.toidicakhia.patches.calc991.disableAppLovinCrashReporterPatch
import me.toidicakhia.patches.calc991.pairIpBypassPatch
import me.toidicakhia.patches.gnav.account.gnavDisableForcedSignOutPatch
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.misc.gnavDisableUpdatePromptsPatch
import me.toidicakhia.patches.gnav.misc.gnavNavigationUxTweaksPatch
import me.toidicakhia.patches.gnav.premium.gnavUnlockPremiumPatch
import me.toidicakhia.patches.gnav.privacy.gnavDisableTelemetryPatch
import me.toidicakhia.patches.gnav.system.gnavMicroGSupportPatch
import me.toidicakhia.patches.gnav.watch.gnavUnlockHuaweiHealthPatch
import me.toidicakhia.patches.gnav.watch.gnavUnlockMiFitnessPatch
import me.toidicakhia.patches.locket.camera.*
import me.toidicakhia.patches.locket.debug.locketUploadSizePatch
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.locket.privacy.locketHideFromRecentsPatch
import me.toidicakhia.patches.netmonster.netMonsterBypassPairIpPatch
import me.toidicakhia.patches.netmonster.netMonsterFixGoogleMapsPatch
import me.toidicakhia.patches.universalcopy.bypassPairIpPatch
import me.toidicakhia.patches.universalcopy.removeInternetPermissionPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PatchDependenciesTest {
    @Test
    fun `standalone patches declare required PairIP, permission, and config dependencies`() {
        assertTrue(pairIpBypassPatch in disableAppLovinCrashReporterPatch.dependencies)
        assertTrue(netMonsterBypassPairIpPatch in netMonsterFixGoogleMapsPatch.dependencies)
        assertTrue(bypassPairIpPatch in removeInternetPermissionPatch.dependencies)
        assertTrue(locketMicrophonePermissionPatch in locketRecordVideoPatch.dependencies)
        assertTrue(locketCameraZoomClampPatch in locketVolumeZoomPatch.dependencies)
        assertTrue(locketZoomPickerPatch in locketCustomZoomStopsPatch.dependencies)
        assertTrue(locketConfigConstantsPatch in locketFastCameraPatch.dependencies)
        assertTrue(locketConfigConstantsPatch in locketUploadSizePatch.dependencies)
    }

    @Test
    fun `locket patches share camera controls and settings init dependencies`() {
        assertTrue(locketCameraControlsPatch in locketMicrophoneTogglePatch.dependencies)
        assertTrue(locketCameraControlsPatch in locketZoomPickerPatch.dependencies)
        assertTrue(locketCameraControlsPatch in locketVolumeZoomPatch.dependencies)
        assertTrue(locketCameraControlsPatch in locketFlashlightPatch.dependencies)
        assertTrue(locketSettingsInitPatch in locketCustomZoomStopsPatch.dependencies)
        assertTrue(locketSettingsInitPatch in locketHideFromRecentsPatch.dependencies)
        assertTrue(locketSettingsInitPatch in locketExtraMenuPatch.dependencies)
        assertTrue(locketSettingsInitPatch in locketConfigConstantsPatch.dependencies)
    }

    @Test
    fun `camera control visibility fingerprint is hooked only in LocketSharedPatches`() {
        val locketRoot = File("src/main/kotlin/me/toidicakhia/patches/locket")
        val hookFiles = locketRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.name != "LocketFingerprints.kt" }
            .filter { it.readText().contains("LocketCameraControlVisibilityFingerprint") }
            .map { it.relativeTo(locketRoot).path.replace('\\', '/') }
            .sorted()
            .toList()
        assertEquals(listOf("LocketSharedPatches.kt"), hookFiles)
    }

    @Test
    fun `gnav patches declare integrity bypass dependency`() {
        assertTrue(gnavBypassIntegrityPatch in gnavUnlockPremiumPatch.dependencies)
        assertTrue(gnavBypassIntegrityPatch in gnavMicroGSupportPatch.dependencies)
        assertTrue(gnavBypassIntegrityPatch in gnavUnlockMiFitnessPatch.dependencies)
        assertTrue(gnavBypassIntegrityPatch in gnavUnlockHuaweiHealthPatch.dependencies)
        assertTrue(gnavBypassIntegrityPatch in gnavDisableUpdatePromptsPatch.dependencies)
        assertTrue(gnavBypassIntegrityPatch in gnavDisableTelemetryPatch.dependencies)
        assertTrue(gnavBypassIntegrityPatch in gnavDisableForcedSignOutPatch.dependencies)
        assertTrue(gnavBypassIntegrityPatch in gnavNavigationUxTweaksPatch.dependencies)
    }
}
