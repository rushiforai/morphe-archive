// patches/src/test/kotlin/app/zaxor/patches/locket/LocketWave10FeaturesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit + synthetic HBC96 tests for Wave 10 hidden native unlocks & patches

package app.zaxor.patches.locket

import app.zaxor.patches.locket.camera.cameraExposureAndFocusPatch
import app.zaxor.patches.locket.camera.dualCameraPipPatch
import app.zaxor.patches.locket.camera.granularCaptionFiltersPatch
import app.zaxor.patches.locket.camera.interactiveZoomPickerPatch
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.camera.nightBoostAndOpticalProPatch
import app.zaxor.patches.locket.camera.pollStreakZodiacCaptionsPatch
import app.zaxor.patches.locket.camera.quickCaptionTemplatesPatch
import app.zaxor.patches.locket.camera.storyCardStudioPatch
import app.zaxor.patches.locket.camera.unlockOverlaysPatch
import app.zaxor.patches.locket.camera.virtualHorizonAndProHudPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.unlockGroupsAndRollcallPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.HbcTestFixtures
import app.zaxor.patches.locket.shared.SyntheticFunction
import app.zaxor.patches.locket.shared.hermes.HbcDocument
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import app.zaxor.patches.locket.shared.hermes.TaggedMutation
import app.zaxor.patches.locket.widget.quickSettingsTileAndShortcutsPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocketWave10FeaturesTest {

    @Test
    fun `all 10 Wave 10 patches declare defaults, compatibility, and dependencies`() {
        val wave10 = listOf(
            interactiveZoomPickerPatch,
            nightBoostAndOpticalProPatch,
            virtualHorizonAndProHudPatch,
            pollStreakZodiacCaptionsPatch,
            dualCameraPipPatch,
            storyCardStudioPatch,
            quickSettingsTileAndShortcutsPatch,
            quickCaptionTemplatesPatch,
            unlockGroupsAndRollcallPatch,
            granularCaptionFiltersPatch,
        )
        assertEquals(10, wave10.size)
        for (p in wave10) {
            assertTrue(p.default, "${p.name} must default ON.")
            assertEquals("com.locket.Locket", p.compatibility?.singleOrNull()?.packageName)
            assertTrue(spoofFirebaseCertPatch in p.dependencies, "${p.name} must depend on spoofFirebaseCertPatch")
            assertTrue(locketSettingsMenuPatch in p.dependencies, "${p.name} must depend on locketSettingsMenuPatch")
        }
        assertTrue(cameraExposureAndFocusPatch in interactiveZoomPickerPatch.dependencies)
        assertTrue(cameraExposureAndFocusPatch in nightBoostAndOpticalProPatch.dependencies)
        assertTrue(cameraExposureAndFocusPatch in virtualHorizonAndProHudPatch.dependencies)
        assertTrue(unlockOverlaysPatch in pollStreakZodiacCaptionsPatch.dependencies)
        assertTrue(liveCameraFiltersPatch in dualCameraPipPatch.dependencies)
        assertTrue(unlockOverlaysPatch in granularCaptionFiltersPatch.dependencies)
        assertEquals(30, unlockGroupsAndRollcallPatch.options["groupsUserLimitCap"].default)
        assertEquals("frosted_glass", storyCardStudioPatch.options["defaultStoryTheme"].default)
        assertEquals("top_left", dualCameraPipPatch.options["pipCorner"].default)
    }

    @Test
    fun `UnlockCameraDebugOverlay trampoline patches synthetic useCameraDebugOverlayEnabled cleanly`() {
        val strings = listOf(
            "useCameraDebugOverlayEnabled",
            "CAMERA_DEBUG_OVERLAY_ENABLED_KEY",
            "expoConfig",
            "extra",
            "isBeta",
            "camera_debug_overlay_enabled",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        // Synthetic useCameraDebugOverlayEnabled matching Locket 1.247.3 exact instruction shape:
        // GetById r0, r1, "CAMERA_DEBUG_OVERLAY_ENABLED_KEY"
        // GetById r0, r1, "expoConfig"
        // GetById r0, r1, "extra"
        // GetById r4, r1, "isBeta"
        // LoadConstTrue r1
        // StrictEq r6, r4, r1
        // JmpFalse +7, r6   (jumps to Ret r6)
        // StrictEq r6, r2, r1
        // Ret r6
        val code = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 0, 1, 0, *u16(sid("CAMERA_DEBUG_OVERLAY_ENABLED_KEY")),
            HbcOpcodes.OP_GET_BY_ID, 0, 1, 1, *u16(sid("expoConfig")),
            HbcOpcodes.OP_GET_BY_ID, 0, 1, 2, *u16(sid("extra")),
            HbcOpcodes.OP_GET_BY_ID, 4, 1, 3, *u16(sid("isBeta")),
            HbcOpcodes.OP_LOAD_CONST_TRUE, 1,
            HbcOpcodes.OP_STRICT_EQ, 6, 4, 1,
            HbcOpcodes.OP_JMP_FALSE, 7, 6,
            HbcOpcodes.OP_STRICT_EQ, 6, 2, 1,
            HbcOpcodes.OP_RET, 6,
        )

        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(
                    nameId = sid("useCameraDebugOverlayEnabled"),
                    code = code,
                    frameSize = 20,
                    readCacheCount = 4,
                ),
            ),
        )
        val result = HermesPatcher.patch(bundle, HermesMutation.UnlockCameraDebugOverlay())
        assertEquals(1, result.appliedSites.size)
        val reparsed = HbcDocument.parse(result.bytes)
        val patchedMeta = reparsed.readFunctionMeta(0)
        assertTrue(patchedMeta.codeSize > code.size, "Relocated trampoline must expand function body.")
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `UnlockGroupsAndRollcall guards all 6 RC getters on synthetic HBC96 bundle`() {
        val strings = listOf(
            "groupsFeatureMode",
            "groups_feature_mode",
            "enabled",
            "groupsUserLimit",
            "groups_user_limit",
            "androidRollcallEnabled",
            "android_rollcall_enabled",
            "androidRollcallNotificationsV2Enabled",
            "android_rollcall_notifications_v2_enabled",
            "androidPrivacyChoicesSettingEnabled",
            "android_privacy_choices_setting_enabled",
            "androidUploadFailureNotificationEnabled",
            "android_upload_failure_notification_enabled",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())
        fun loadStrRet(vararg reqs: String): ByteArray {
            val out = ArrayList<Byte>()
            for (r in reqs) {
                out.add(HbcOpcodes.OP_LOAD_CONST_STRING)
                out.add(0)
                for (b in u16(sid(r))) out.add(b)
            }
            out.add(HbcOpcodes.OP_RET)
            out.add(0)
            return out.toByteArray()
        }

        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid("groupsFeatureMode"), loadStrRet("groups_feature_mode", "enabled")),
                SyntheticFunction(sid("groupsUserLimit"), loadStrRet("groups_user_limit")),
                SyntheticFunction(sid("androidRollcallEnabled"), loadStrRet("android_rollcall_enabled")),
                SyntheticFunction(
                    sid("androidRollcallNotificationsV2Enabled"),
                    loadStrRet("android_rollcall_notifications_v2_enabled"),
                ),
                SyntheticFunction(
                    sid("androidPrivacyChoicesSettingEnabled"),
                    loadStrRet("android_privacy_choices_setting_enabled"),
                ),
                SyntheticFunction(
                    sid("androidUploadFailureNotificationEnabled"),
                    loadStrRet("android_upload_failure_notification_enabled"),
                ),
            ),
        )

        val result = HermesPatcher.patch(
            bundle,
            HermesMutation.UnlockGroupsAndRollcall(defaultGroupsUserLimit = 50),
        )
        assertEquals(6, result.appliedSites.size)
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `InjectVietnameseCaptionPresets deduplicates cleanly across 3 cooperating caption patches`() {
        val strings = listOf(
            "overlayItems",
            "overlay_items",
            "Invalid JSON in overlay_items",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(
                    nameId = sid("overlayItems"),
                    code = byteArrayOf(HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0, HbcOpcodes.OP_RET, 0),
                ),
            ),
        )

        val entries = listOf(
            TaggedMutation("Vietnamese viral caption pack", HermesMutation.InjectVietnameseCaptionPresets()),
            TaggedMutation("Interactive Poll, Streak & Zodiac captions", HermesMutation.InjectVietnameseCaptionPresets()),
            TaggedMutation("Granular caption overlay filters", HermesMutation.InjectVietnameseCaptionPresets()),
        )
        val result = HermesPatcher.patchTagged(bundle, entries)
        assertEquals(1, result.appliedSites.size, "Duplicate overlayItems relocations must deduplicate to 1.")
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }
}
