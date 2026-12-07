// patches/src/test/kotlin/app/zaxor/patches/locket/LocketWave12FeaturesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Contract & synthetic HBC96 tests for Wave 12 patches and upstream focus-video isolation

package app.zaxor.patches.locket

import app.zaxor.patches.locket.camera.burstPhotoboothPatch
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.camera.proCameraStudioPatch
import app.zaxor.patches.locket.camera.selfieScreenFlashPatch
import app.zaxor.patches.locket.camera.videoSpeedAndMutePatch
import app.zaxor.patches.locket.misc.nativeUxPolishPackPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.HbcTestFixtures
import app.zaxor.patches.locket.shared.SyntheticFunction
import app.zaxor.patches.locket.shared.hermes.HbcDecoder
import app.zaxor.patches.locket.shared.hermes.HbcDocument
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import app.zaxor.patches.locket.shared.hermes.Wave5Stage2Rewriter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocketWave12FeaturesTest {

    @Test
    fun `all Wave 12 patches declare defaults, compatibility, options, and clean dependency graphs`() {
        val wave12 = listOf(
            videoSpeedAndMutePatch,
            burstPhotoboothPatch,
            nativeUxPolishPackPatch,
        )
        assertEquals(3, wave12.size)
        for (p in wave12) {
            assertTrue(p.default, "${p.name} must default ON.")
            assertEquals("com.locket.Locket", p.compatibility?.singleOrNull()?.packageName)
            assertTrue(spoofFirebaseCertPatch in p.dependencies, "${p.name} must depend on spoofFirebaseCertPatch")
            assertTrue(locketSettingsMenuPatch in p.dependencies, "${p.name} must depend on locketSettingsMenuPatch")
        }
        assertTrue(liveCameraFiltersPatch in burstPhotoboothPatch.dependencies)
        assertTrue(proCameraStudioPatch in burstPhotoboothPatch.dependencies)

        assertEquals("1.0", videoSpeedAndMutePatch.options["defaultVideoSpeed"].default)
        assertEquals(false, videoSpeedAndMutePatch.options["muteExportAudio"].default)
        assertEquals("grid_2x2", burstPhotoboothPatch.options["defaultLayout"].default)
        assertEquals("white", burstPhotoboothPatch.options["defaultTheme"].default)
        assertEquals(true, nativeUxPolishPackPatch.options["hideQrTooltips"].default)
        assertEquals(true, nativeUxPolishPackPatch.options["usernameSuggestions"].default)
        assertEquals(true, nativeUxPolishPackPatch.options["festiveHorseIcon"].default)

        // SelfieScreenFlashPatch upgraded to 12 Studio RGB tones + custom + brightness slider
        assertEquals("white", selfieScreenFlashPatch.options["defaultTone"].default)
        assertEquals(100, selfieScreenFlashPatch.options["flashBrightnessPct"].default)
    }

    @Test
    fun `NativeUxPolishPack guards all 4 unique UX Remote Config getters cleanly`() {
        val strings = listOf(
            "androidCatchUpSkeletonDismissEnabled",
            "android_catch_up_skeleton_dismiss_enabled",
            "androidQrCodeDiscoveryTooltipsEnabled",
            "android_qr_code_discovery_tooltips_enabled",
            "androidUsernameSuggestionsEnabled",
            "android_username_suggestions_enabled",
            "androidYearOfTheHorseIconEnabled",
            "android_year_of_the_horse_icon_enabled",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())
        fun loadStrRet(key: String): ByteArray = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, *u16(sid(key)),
            HbcOpcodes.OP_RET, 0,
        )

        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid("androidCatchUpSkeletonDismissEnabled"), loadStrRet("android_catch_up_skeleton_dismiss_enabled")),
                SyntheticFunction(sid("androidQrCodeDiscoveryTooltipsEnabled"), loadStrRet("android_qr_code_discovery_tooltips_enabled")),
                SyntheticFunction(sid("androidUsernameSuggestionsEnabled"), loadStrRet("android_username_suggestions_enabled")),
                SyntheticFunction(sid("androidYearOfTheHorseIconEnabled"), loadStrRet("android_year_of_the_horse_icon_enabled")),
            ),
        )

        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidCatchUpSkeletonDismissEnabled",
                    configKey = "android_catch_up_skeleton_dismiss_enabled",
                    stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_catch_up_skeleton_dismiss_enabled"),
                ),
                HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidQrCodeDiscoveryTooltipsEnabled",
                    configKey = "android_qr_code_discovery_tooltips_enabled",
                    stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                    requiredStrings = listOf("android_qr_code_discovery_tooltips_enabled"),
                ),
                HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidUsernameSuggestionsEnabled",
                    configKey = "android_username_suggestions_enabled",
                    stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_username_suggestions_enabled"),
                ),
                HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidYearOfTheHorseIconEnabled",
                    configKey = "android_year_of_the_horse_icon_enabled",
                    stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_year_of_the_horse_icon_enabled"),
                ),
            ),
        )

        assertEquals(4, result.appliedSites.size)
        val reparsed = HbcDocument.parse(result.bytes)
        for (idx in 0..3) {
            assertTrue(reparsed.readFunctionMeta(idx).codeSize > 6, "Expected guarded function fn#$idx to grow")
        }
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `HistoryCell and PagerPage active-video focus gates redirect incoming jump and rewrite cleanly`() {
        val strings = listOf(
            "",
            "PagerPage",
            "setActiveReactionsToPlay",
            "currentMomentIndex",
            "currentScreen",
            "capture",
            "history",
            "isFocused",
            "shouldVideoPlay",
            "VideoMoment",
            "video_playback_control",
            "video_autoplay_mode",
            "video_start_muted",
            "video_cellular_data_saver",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        // Synthetic HistoryCell (frameSize=14):
        //  [0]  GetById r1, r0, #0, "currentMomentIndex" (6B)
        //  [6]  GetById r2, r0, #1, "currentScreen" (6B)
        //  [12] GetById r3, r0, #2, "setActiveReactionsToPlay" (6B)
        //  [18] JmpFalse +3 (targets gateStartPc=21 -> incoming jump to gateStartPc!) (3B)
        //  [21] StrictEq r4, r5, r6 (4B)          <-- p0 = gateStartPc
        //  [25] JmpFalse +11 (targets p4=36) (3B) <-- p1
        //  [28] LoadConstString r7, "capture" (4B)<-- p2
        //  [32] StrictNeq r4, r2, r7 (4B)         <-- p3
        //  [36] JmpTrue +11 (targets 47) (3B)     <-- p4
        //  [39] LoadConstString r7, "history" (4B)<-- p5
        //  [43] StrictEq r4, r2, r7 (4B)          <-- p6
        //  [47] GetById r8, r0, #3, "VideoMoment" (6B) <-- gateEndPc
        //  [53] PutNewOwnById r8, r4, "shouldVideoPlay" (5B)
        //  [58] Ret r8 (2B)
        val opStrictNeq: Byte = 0x11
        val historyCellCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 1, 0, 0, *u16(sid("currentMomentIndex")),
            HbcOpcodes.OP_GET_BY_ID, 2, 0, 1, *u16(sid("currentScreen")),
            HbcOpcodes.OP_GET_BY_ID, 3, 0, 2, *u16(sid("setActiveReactionsToPlay")),
            HbcOpcodes.OP_JMP_FALSE, 3, 3,
            HbcOpcodes.OP_STRICT_EQ, 4, 5, 6,
            HbcOpcodes.OP_JMP_FALSE, 11, 4,
            HbcOpcodes.OP_LOAD_CONST_STRING, 7, *u16(sid("capture")),
            opStrictNeq, 4, 2, 7,
            HbcOpcodes.OP_JMP_TRUE, 11, 4,
            HbcOpcodes.OP_LOAD_CONST_STRING, 7, *u16(sid("history")),
            HbcOpcodes.OP_STRICT_EQ, 4, 2, 7,
            HbcOpcodes.OP_GET_BY_ID, 8, 0, 3, *u16(sid("VideoMoment")),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID, 8, 4, *u16(sid("shouldVideoPlay")),
            HbcOpcodes.OP_RET, 8,
        )

        // Synthetic PagerPage (frameSize=18):
        //  [0]  GetById r1, r0, #0, "isFocused" (6B)
        //  [6]  GetById r2, r0, #1, "VideoMoment" (6B)
        //  [12] LoadConstTrue r3 (2B)
        //  [14] PutNewOwnById r2, r3, "shouldVideoPlay" (5B) <-- putPc
        //  [19] Ret r2 (2B)
        val pagerPageCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 1, 0, 0, *u16(sid("isFocused")),
            HbcOpcodes.OP_GET_BY_ID, 2, 0, 1, *u16(sid("VideoMoment")),
            HbcOpcodes.OP_LOAD_CONST_TRUE, 3,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID, 2, 3, *u16(sid("shouldVideoPlay")),
            HbcOpcodes.OP_RET, 2,
        )

        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid(""), historyCellCode, frameSize = 18),
                SyntheticFunction(sid("PagerPage"), pagerPageCode, frameSize = 18),
            ),
        )
        val doc = HbcDocument.parse(bundle)
        doc.indexWantedFunctions(setOf(sid(""), sid("PagerPage")))
        val stringIds = strings.withIndex().associate { it.value to it.index }
        val mut = HermesMutation.VideoPlaybackControl(
            configKey = "video_playback_control",
            autoplayModeValueKey = "video_autoplay_mode",
            startMutedValueKey = "video_start_muted",
            cellularValueKey = "video_cellular_data_saver",
        )

        val hcRes = Wave5Stage2Rewriter.patchHistoryCellActiveVideoGate(doc, stringIds, mut)
        val ppRes = Wave5Stage2Rewriter.patchPagerPageActiveVideoGate(doc, stringIds, mut)
        assertTrue(hcRes.sites.single().label.endsWith(":HistoryCellFocusGate"))
        assertTrue(ppRes.sites.single().label.endsWith(":PagerPageFocusGate"))

        // Verify the incoming JmpFalse at pc=18 in HistoryCell STILL targets pc=21 (the inserted JmpLong
        // trampoline stub), NOT shiftedStart=26!
        val hcNewCode = doc.copySlice(
            doc.readFunctionMeta(0).codeOffset,
            doc.readFunctionMeta(0).codeSize,
        )
        val incomingJmp = HbcDecoder.decodeJump(hcNewCode, 18, hcNewCode.size)
        assertTrue(incomingJmp != null, "Expected incoming jump at pc=18")
        assertEquals(21, incomingJmp.targetRelPc, "Incoming jump must enter HistoryCellFocusGate trampoline stub, not bypass it!")
        assertEquals(HbcOpcodes.OP_JMP_LONG, hcNewCode[21], "Expected OP_JMP_LONG stub at pc=21")
    }
}
