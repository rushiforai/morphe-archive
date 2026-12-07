// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VolumeZoomAndTimerPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Volume zoom & self-timer patch metadata & real-bundle HBC verification

package io.github.ryuuseiakira.locket.patches.locket.camera

import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class VolumeZoomAndTimerPatchTest {

    @Test
    fun `patch declares metadata and volumeKeyAction + selfTimerSec options`() {
        assertEquals("Volume zoom & self-timer", volumeZoomAndTimerPatch.name)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, volumeZoomAndTimerPatch.category)
        assertTrue(volumeZoomAndTimerPatch.default)
        assertTrue(
            volumeZoomAndTimerPatch.description?.contains("Stock shutter default") == true,
            "VolumeZoomAndTimerPatch description must lead with Stock shutter default.",
        )
        assertTrue("volumeKeyAction" in volumeZoomAndTimerPatch.options)
        val volOpt = volumeZoomAndTimerPatch.options["volumeKeyAction"]!!
        assertEquals("shutter", volOpt.default)
        val volLabels = volOpt.values?.keys.orEmpty()
        assertTrue("Stock shutter (Default)" in volLabels, "Expected 'Stock shutter (Default)' in volumeKeyAction options.")
        assertFalse("Zoom stops (Default)" in volLabels, "Stale 'Zoom stops (Default)' label must not be present.")
        assertTrue("selfTimerSec" in volumeZoomAndTimerPatch.options)
        assertTrue("showTimerQuickToggle" in volumeZoomAndTimerPatch.options)
        val timerOpt = volumeZoomAndTimerPatch.options["selfTimerSec"]!!
        assertEquals(0, timerOpt.default)
        assertTrue(timerOpt.values?.values?.containsAll(listOf(0, 2, 3, 5, 10, 15)) == true)
    }

    @Test
    fun `VolumeZoomAndTimer rewrites listener, Home onPress + mode change, and CaptureSendButton photo + video self-timer`() {
        val bundle = HbcTestFixtures.readRealBundleIfAvailable() ?: return
        val origDoc = HbcDocument.parse(bundle)

        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.ZoomTapStops(),
                HermesMutation.VolumeZoomAndTimer(),
            ),
        )
        val sites = result.appliedSites.filter { it.label.startsWith("VolumeZoomAndTimer") }
        assertEquals(
            6,
            sites.size,
            "Expected 6 sites (useVolumeKeysListener, HomeVolumeOnPress, HomeCameraTypeChange, CapturePhotoSelfTimer, CaptureVideoSelfTimer, CaptureButtonTap).",
        )
        assertTrue(sites.any { it.label.endsWith(":useVolumeKeysListener") })
        assertTrue(sites.any { it.label.endsWith(":HomeVolumeOnPress") })
        assertTrue(sites.any { it.label.endsWith(":HomeCameraTypeChange") })
        assertTrue(sites.any { it.label.endsWith(":CaptureVideoSelfTimer") })
        assertTrue(sites.any { it.label.endsWith(":CaptureButtonTap") })

        val timerSite = sites.single { it.label.endsWith(":CapturePhotoSelfTimer") }
        val patchedDoc = HbcDocument.parse(result.bytes)
        val origMeta = origDoc.readFunctionMeta(timerSite.functionIndex)
        val newMeta = patchedDoc.readFunctionMeta(timerSite.functionIndex)
        assertNotEquals(
            origMeta.codeOffset,
            newMeta.codeOffset,
            "CapturePhotoSelfTimer wrapper must be relocated away from its shared bytecode body.",
        )
        // Verify PRECAPTURE's JStrictEqual jumps directly onto our JmpLong zoom trampoline (not past it!).
        val onPressSite = sites.single { it.label.endsWith(":HomeVolumeOnPress") }
        val onPressMeta = patchedDoc.readFunctionMeta(onPressSite.functionIndex)
        val onPressCode = patchedDoc.copySlice(onPressMeta.codeOffset, onPressMeta.codeSize)
        var pos = 0
        var firstJStrictEqTarget = -1
        while (pos < onPressCode.size) {
            val op = onPressCode[pos]
            val len = HbcOpcodes.stepInstruction(onPressCode, pos, onPressCode.size)
            if (op == 0xbc.toByte() || op == HbcOpcodes.OP_JSTRICT_EQUAL_LONG) {
                firstJStrictEqTarget = HbcDecoder.decodeJump(onPressCode, pos, onPressCode.size)!!.targetRelPc
                break
            }
            pos += len
        }
        assertTrue(firstJStrictEqTarget > 0, "Expected PRECAPTURE JStrictEqual in patched HomeVolumeOnPress.")
        assertEquals(
            HbcOpcodes.OP_JMP_LONG,
            onPressCode[firstJStrictEqTarget],
            "PRECAPTURE branch must jump directly onto JmpLong zoom trampoline (PC +$firstJStrictEqTarget).",
        )

        // Verify original shared bytes at origMeta.codeOffset were NOT modified in place.
        val origSlice = origDoc.copySlice(origMeta.codeOffset, origMeta.codeSize)
        val untouchedSlice = patchedDoc.copySlice(origMeta.codeOffset, origMeta.codeSize)
        assertTrue(origSlice.contentEquals(untouchedSlice), "Shared bytecode at original offset must remain untouched.")
    }

    @Test
    fun `all Wave-4 Phase 1 and Phase 2 Hermes mutations compose cleanly on the real bundle`() {
        val bundle = HbcTestFixtures.readRealBundleIfAvailable() ?: return
        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.ZoomTapStops(),
                HermesMutation.ExactTimestamps(),
                HermesMutation.UnlockUnlimitedCaptions(),
                HermesMutation.ForceGoldAvatarRing(),
                HermesMutation.AntiUnsend(showBadge = true),
                HermesMutation.CopyText(),
                HermesMutation.FullResAvatarSave,
                HermesMutation.VolumeZoomAndTimer(),
            ),
        )
        assertTrue(result.appliedSites.size >= 15, "Expected >= 15 combined Wave-4 sites, got ${result.appliedSites.size}.")
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }
}
