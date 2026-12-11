// patches/src/test/kotlin/app/zaxor/patches/locket/CommunityIntegratedPatchesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit + real-APKM HBC96 verification for integrated Locket patches

package app.zaxor.patches.locket

import app.zaxor.patches.locket.camera.alwaysOnTorchPatch
import app.zaxor.patches.locket.camera.autoSaveSentMomentsPatch
import app.zaxor.patches.locket.camera.capCameraPhotoResolutionPatch
import app.zaxor.patches.locket.camera.extraCaptionPresetsPatch
import app.zaxor.patches.locket.camera.fasterPhotoFallbackPatch
import app.zaxor.patches.locket.camera.fixWeatherLocationOverlaysPatch
import app.zaxor.patches.locket.camera.forceJpegUploadsPatch
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.camera.microphoneTogglePatch
import app.zaxor.patches.locket.camera.noCropGalleryFitPatch
import app.zaxor.patches.locket.camera.retroDateStampPatch
import app.zaxor.patches.locket.camera.selfieScreenFlashPatch
import app.zaxor.patches.locket.camera.videoPlaybackControlPatch
import app.zaxor.patches.locket.camera.vietnameseCaptionPresetsPatch
import app.zaxor.patches.locket.history.iosSmoothHistoryBoostPatch
import app.zaxor.patches.locket.history.keepReactionAnimationsPatch
import app.zaxor.patches.locket.history.monthlyRewind247Patch
import app.zaxor.patches.locket.misc.uploadSizeDebugPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.appChatLockPatch
import app.zaxor.patches.locket.privacy.chatExportPatch
import app.zaxor.patches.locket.privacy.friendNotificationMutePatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.privacy.notificationPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.recentsPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.usernameInFriendListsPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.ui.defaultStartTabPatch
import app.zaxor.patches.locket.ui.highRefreshRatePatch
import app.zaxor.patches.locket.widget.cleanMinimalWidgetPatch
import app.zaxor.patches.locket.shared.HbcTestFixtures
import app.zaxor.patches.locket.shared.SyntheticFunction
import app.zaxor.patches.locket.shared.hermes.CommunityEnhancementsRewriter
import app.zaxor.patches.locket.shared.hermes.HbcDecoder
import app.zaxor.patches.locket.shared.hermes.HbcDocument
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import app.zaxor.patches.locket.shared.hermes.TaggedMutation
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CommunityIntegratedPatchesTest {

    @Test
    fun `spoof Firebase cert patch validates default SHA-1 option and compatibility`() {
        assertEquals(null, spoofFirebaseCertPatch.name)
        assertTrue(spoofFirebaseCertPatch.default)
        assertEquals(
            "187A27D3D7364A044307F56E66230F973DCCD5B7",
            spoofFirebaseCertPatch.options["originalCertSha1"].default,
        )
        assertEquals("com.locket.Locket", spoofFirebaseCertPatch.compatibility?.single()?.packageName)
    }

    @Test
    fun `integrated community patches declare expected defaults and dependencies`() {
        assertTrue(microphoneTogglePatch.default)
        assertTrue(extraCaptionPresetsPatch.default)
        assertTrue(usernameInFriendListsPatch.default)
        assertTrue(fixWeatherLocationOverlaysPatch.default)
        assertTrue(iosSmoothHistoryBoostPatch.default)
        assertTrue(liveCameraFiltersPatch.default)
        assertTrue(retroDateStampPatch.default)
        assertTrue(noCropGalleryFitPatch.default)
        assertTrue(monthlyRewind247Patch.default)
        assertTrue(vietnameseCaptionPresetsPatch.default)
        assertTrue(alwaysOnTorchPatch.default)
        assertTrue(selfieScreenFlashPatch.default)
        assertTrue(videoPlaybackControlPatch.default)
        assertTrue(appChatLockPatch.default)
        assertTrue(chatExportPatch.default)
        assertTrue(friendNotificationMutePatch.default)
        assertTrue(localFriendMutePatch.default)
        assertTrue(bulkSaveMomentsPatch.default)
        assertTrue(defaultStartTabPatch.default)
        assertTrue(capCameraPhotoResolutionPatch.default)
        assertTrue(fasterPhotoFallbackPatch.default)
        assertTrue(autoSaveSentMomentsPatch.default)
        assertTrue(forceJpegUploadsPatch.default)
        assertTrue(notificationPrivacyShieldPatch.default)
        assertTrue(highRefreshRatePatch.default)
        assertTrue(recentsPrivacyShieldPatch.default)
        assertTrue(cleanMinimalWidgetPatch.default)
        assertTrue(uploadSizeDebugPatch.default)

        for (p in listOf(
            microphoneTogglePatch,
            extraCaptionPresetsPatch,
            usernameInFriendListsPatch,
            fixWeatherLocationOverlaysPatch,
            iosSmoothHistoryBoostPatch,
            liveCameraFiltersPatch,
            retroDateStampPatch,
            noCropGalleryFitPatch,
            monthlyRewind247Patch,
            vietnameseCaptionPresetsPatch,
            alwaysOnTorchPatch,
            selfieScreenFlashPatch,
            videoPlaybackControlPatch,
            appChatLockPatch,
            chatExportPatch,
            friendNotificationMutePatch,
            localFriendMutePatch,
            bulkSaveMomentsPatch,
            defaultStartTabPatch,
            capCameraPhotoResolutionPatch,
            fasterPhotoFallbackPatch,
            autoSaveSentMomentsPatch,
            forceJpegUploadsPatch,
            notificationPrivacyShieldPatch,
            highRefreshRatePatch,
            recentsPrivacyShieldPatch,
            cleanMinimalWidgetPatch,
            uploadSizeDebugPatch,
        )) {
            assertTrue(spoofFirebaseCertPatch in p.dependencies, "${p.name} must depend on spoofFirebaseCertPatch")
            assertTrue(locketSettingsMenuPatch in p.dependencies, "${p.name} must depend on locketSettingsMenuPatch")
        }
    }

    @Test
    fun `minifyJson strips whitespace outside quoted strings while preserving inner spaces`() {
        val raw = """
            [
              {
                "section": "General",
                "text": "Fit check"
              }
            ]
        """.trimIndent()
        assertEquals("""[{"section":"General","text":"Fit check"}]""", CommunityEnhancementsRewriter.minifyJson(raw))
    }

    @Test
    fun `ShowUsernamesInFriendLists structurally rewrites CFG diamond across arbitrary registers`() {
        val strings = listOf("AddFriendFromContact", "username")
        // Non-1.247.3 register layout (r2, r3, r4, r5, r6, r7) and custom skip offset (+0x34):
        // +0  StrictNeq r2, r3, r1
        // +4  Mov       r4, r2
        // +7  JmpFalse  +7 (-> +14), r2
        // +10 LessEq    r4, r3, r5
        // +14 JmpFalse  +9 (-> +23), r4
        // +17 Not       r6, r7
        // +20 Not       r4, r6
        // +23 JmpFalse  +0x34, r4
        // +26 Ret       r4
        val code = byteArrayOf(
            HbcOpcodes.OP_STRICT_NEQ, 2, 3, 1,
            HbcOpcodes.OP_MOV, 4, 2,
            HbcOpcodes.OP_JMP_FALSE, 7, 2,
            HbcOpcodes.OP_LESS_EQ, 4, 3, 5,
            HbcOpcodes.OP_JMP_FALSE, 9, 4,
            HbcOpcodes.OP_NOT, 6, 7,
            HbcOpcodes.OP_NOT, 4, 6,
            HbcOpcodes.OP_JMP_FALSE, 0x34, 4,
            HbcOpcodes.OP_RET, 4,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = 0, code = code, frameSize = 12)),
        )

        val result = HermesPatcher.patch(bundle, HermesMutation.ShowUsernamesInFriendLists)
        assertEquals(1, result.appliedSites.size)
        assertEquals(0, result.appliedSites.single().functionIndex)

        val reparsed = HbcDocument.parse(result.bytes)
        val patchedMeta = reparsed.readFunctionMeta(0)
        val patchedCode = reparsed.copySlice(patchedMeta.codeOffset, patchedMeta.codeSize)
        assertEquals(HbcOpcodes.OP_JMP, patchedCode[7])
        assertEquals(10.toByte(), patchedCode[8])
        assertEquals(HbcOpcodes.OP_UNREACHABLE, patchedCode[9])
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `InjectExtraCaptionPresets structurally rewrites overlayItems and chains with Vietnamese pack in both orders`() {
        val paddedStockJson = """
            [
              {
                "section": "Standard",
                "items": [
                  {
                    "overlay_id": "caption:standard",
                    "source": "remote",
                    "caption": {
                      "text": "Stock \u2728"
                    }
                  }
                ]
              }
            ]
        """.trimIndent() + " ".repeat(2200)
        val strings = listOf(
            "overlayItems",
            paddedStockJson,
            "overlay_items",
            "Invalid JSON in overlay_items",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        // Deliberately tiny 12-byte stock getter with zero relation to Locket 1.247.3 hex bytes.
        val getterCode = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, sid(paddedStockJson).toByte(), 0,
            HbcOpcodes.OP_MOV, 1, 0,
            HbcOpcodes.OP_MOV, 0, 1,
            HbcOpcodes.OP_RET, 0,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = sid("overlayItems"), code = getterCode, frameSize = 4)),
        )

        val forward = HermesPatcher.patchTagged(
            bundle,
            listOf(
                TaggedMutation("Expanded curated caption packs", HermesMutation.InjectExtraCaptionPresets),
                TaggedMutation("Vietnamese viral caption pack", HermesMutation.InjectVietnameseCaptionPresets()),
            ),
        )
        val reparsedForward = HbcDocument.parse(forward.bytes)
        val (_, updatedJson) = reparsedForward.findUniqueStringContaining("caption:fit_check", "extra presets")
        assertTrue(updatedJson.contains("caption:late_night"))
        assertTrue(updatedJson.contains("caption:standard"))
        assertEquals(2, forward.appliedSites.size)
        HbcTestFixtures.assertValidSha1Footer(forward.bytes)

        val reversed = HermesPatcher.patchTagged(
            bundle,
            listOf(
                TaggedMutation("Vietnamese viral caption pack", HermesMutation.InjectVietnameseCaptionPresets()),
                TaggedMutation("Expanded curated caption packs", HermesMutation.InjectExtraCaptionPresets),
            ),
        )
        val reparsedReversed = HbcDocument.parse(reversed.bytes)
        val (_, updatedJsonRev) = reparsedReversed.findUniqueStringContaining("caption:coffee_run", "extra presets rev")
        assertTrue(updatedJsonRev.contains("caption:sunset"))
        assertEquals(2, reversed.appliedSites.size)
        HbcTestFixtures.assertValidSha1Footer(reversed.bytes)
    }

    @Test
    fun `KeepReactionAnimations dynamically decodes arbitrary registers, cache slots, and string IDs`() {
        val strings = listOf(
            "play",
            "Easing",
            "out",
            "quad",
            "easing",
            "reduceMotion",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        // Non-1.247.3 registers (cfg=r1, mod=r2, env=r3, slot=2, easingObj=r4, fn=r5, val=r6) & cache slots (3, 4, 5).
        val code = byteArrayOf(
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 3, 2,
            HbcOpcodes.OP_GET_BY_ID, 4, 2, 3, *u16(sid("Easing")),
            HbcOpcodes.OP_GET_BY_ID, 5, 4, 4, *u16(sid("out")),
            HbcOpcodes.OP_GET_BY_ID, 6, 2, 3, *u16(sid("Easing")),
            HbcOpcodes.OP_GET_BY_ID, 6, 6, 5, *u16(sid("quad")),
            HbcOpcodes.OP_CALL2, 6, 5, 4, 6,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID, 1, 6, *u16(sid("easing")),
            HbcOpcodes.OP_RET, 1,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(nameId = sid("play"), code = code, frameSize = 16, readCacheCount = 6)),
        )

        val result = HermesPatcher.patch(bundle, HermesMutation.KeepReactionAnimations)
        assertEquals(1, result.appliedSites.size)
        val site = result.appliedSites.single()
        assertEquals(0, site.functionIndex)
        assertEquals(6, site.register)

        val reparsed = HbcDocument.parse(result.bytes)
        val patchedMeta = reparsed.readFunctionMeta(0)
        val patchedCode = reparsed.copySlice(patchedMeta.codeOffset, patchedMeta.codeSize)
        assertEquals(code.size, patchedCode.size, "In-place reaction animation patch must preserve exact function size.")
        // Jump from PC 0 lands cleanly on LoadFromEnvironment r2, r3, 2 followed by Easing, quad, easing, reduceMotion!
        val entryJmp = HbcDecoder.decodeJump(patchedCode, 0)
        val bodyStart = entryJmp?.targetRelPc ?: 0
        val envLoad = HbcDecoder.decodeLoadFromEnvironment(patchedCode, bodyStart)
        assertEquals(2, envLoad?.dstReg)
        assertEquals(3, envLoad?.envReg)
        assertEquals(2, envLoad?.slot)
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                patchedCode,
                listOf(sid("Easing"), sid("quad"), sid("easing"), sid("reduceMotion")),
                startOff = bodyStart,
            ),
            "Patched body must reference Easing, quad, easing, and reduceMotion.",
        )
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `single-pass HBC96 patcher succeeds with all Locket mutations on local 1_247_3 APKM if present`() {
        val apkm = locateLocalLocketApkm() ?: return
        val bundleBytes = extractHbcBundleFromApkm(apkm)
        val parsed = HbcDocument.parse(bundleBytes)
        assertTrue(parsed.functionCount > 10_000, "Expected full Locket HBC96 bundle")

        val allMutations = listOf(
            TaggedMutation(
                "Aurora X0R settings hub",
                HermesMutation.RemoteConfigReturnConst(
                    functionName = "betaFeaturesEnabled",
                    getterMethodName = "getBoolean",
                    configKey = "beta_features_enabled",
                    returnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                ),
            ),
            TaggedMutation("Aurora X0R settings hub", HermesMutation.InjectSettingsRowInAccountManagementSheet()),
            TaggedMutation("Aurora X0R settings hub", HermesMutation.CommandChannel),
            TaggedMutation("High-bitrate photo & video capture", HermesMutation.UpgradeCameraQualityAndVideoConfig()),
            TaggedMutation("Enable all interactive caption overlays", HermesMutation.UnlockAllCaptionOverlays()),
            TaggedMutation("Expanded curated caption packs", HermesMutation.InjectExtraCaptionPresets),
            TaggedMutation("Display @handles in friend lists", HermesMutation.ShowUsernamesInFriendLists),
            TaggedMutation("Direct moment download & share", HermesMutation.UnlockMomentSavingAndSharing()),
            TaggedMutation("Extended multi-line caption limits", HermesMutation.UnlockUnlimitedCaptions()),
            TaggedMutation("Unlock QR code", HermesMutation.UnlockQrCode()),
            TaggedMutation("Enable Catch Up recap deck", HermesMutation.UnlockCatchUpPreview()),
            TaggedMutation("Natural unmirrored selfie orientation", HermesMutation.UnmirrorFrontCameraSelfie()),
            TaggedMutation("Restore emoji reactions in History", HermesMutation.FixHistoryReactionPayload()),
            TaggedMutation("Preserve smooth reaction particle motion", HermesMutation.KeepReactionAnimations),
            TaggedMutation("Low-latency instant camera shutter", HermesMutation.BypassCaptureMethodTakePhoto()),
            TaggedMutation("Launch viewfinder on rear lens", HermesMutation.GuardInitialCameraFacing()),
            TaggedMutation("High-fluidity camera UI rendering", HermesMutation.ReturnTrueFromAsyncCaptureOverrides),
            TaggedMutation("Debounce accidental double-shutter taps", HermesMutation.FilterSnapshotFallbackCatch()),
            TaggedMutation("Multi-step optical zoom presets", HermesMutation.ZoomTapStops()),
            TaggedMutation("Precise clock & date timestamps", HermesMutation.ExactTimestamps()),
            TaggedMutation("Hold caption text to copy", HermesMutation.CopyText()),
            TaggedMutation("HD profile avatar inspector & saver", HermesMutation.FullResAvatarSave),
            TaggedMutation("Hardware volume-key zoom & countdown timer", HermesMutation.VolumeZoomAndTimer()),
            TaggedMutation("Mute daily streak & nudge prompts", HermesMutation.StreakNudgeSilencer()),
            TaggedMutation("Stealth moment viewing mode", HermesMutation.GhostMomentManualView()),
            TaggedMutation("Chat ghost mode", HermesMutation.GuardChatReadReceipts()),
            TaggedMutation("Retract & delete sent items", HermesMutation.UnlockUnsendAndDelete()),
            TaggedMutation("Home viewfinder gallery thumbnail", HermesMutation.GuardWithRNFBConfig("androidCameraRollHomePreviewEnabled", "android_camera_roll_home_preview", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("FlashList fast gallery", HermesMutation.GuardWithRNFBConfig("androidGalleryFlashListEnabled", "android_gallery_flash_list_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Hide friend recommendation cards", HermesMutation.GuardWithRNFBConfig("androidHistoryFriendCardEnabled", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Hide friend recommendation cards", HermesMutation.GuardWithRNFBConfig("androidUsernameTipEnabled", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Hide friend recommendation cards", HermesMutation.GuardWithRNFBConfig("getDismissedHomeQrCodeDiscoveryTooltip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Hide friend recommendation cards", HermesMutation.GuardWithRNFBConfig("getDismissedProfileQrCodeDiscoveryTooltip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Hide friend recommendation cards", HermesMutation.GuardWithRNFBConfig("getDismissedAddByUsernameTip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Hide Rollcall prompt banners", HermesMutation.GuardWithRNFBConfig("androidRollcallBannerHomeEnabledNow", "android_rollcall_banner_config", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Hide Rollcall prompt banners", HermesMutation.GuardWithRNFBConfig("androidRollcallBannerProfileEnabledNow", "android_rollcall_banner_config", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Landscape & portrait viewfinder rotation", HermesMutation.GuardWithRNFBConfig("androidOrientationRotationEnabled", "android_orientation_rotation_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Reliable Weather & Location caption data", HermesMutation.GuardWithRNFBConfig("androidLocationCaptionRecaptchaEnabled", "android_location_caption_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidHistoryManagerMaxWindowSize", "android_history_manager_max_window_size", 5000)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardDoubleWithRNFBConfig("androidHistoryCacheMaxWindowAgeMs", "android_history_manager_max_window_size", 7_776_000_000.0)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidHistoryManagerV3SnapshotSize", "android_history_manager_max_window_size", 150)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidHistoryManagerV4PageSize", "android_history_manager_max_window_size", 72)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidHistoryManagerV4MinResults", "android_history_manager_max_window_size", 120)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidGalleryInitialNum", "android_history_manager_max_window_size", 30)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidGalleryWindowSize", "android_history_manager_max_window_size", 15)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardDoubleWithRNFBConfig("androidFriendsCacheThresholdMs", "android_history_manager_max_window_size", 604_800_000.0)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidFetchUsersBatchSize", "android_history_manager_max_window_size", 100)),
            TaggedMutation("Always-accessible Monthly Rewind", HermesMutation.UnlockMonthlyRewind247()),
            TaggedMutation("Vietnamese viral caption pack", HermesMutation.InjectVietnameseCaptionPresets()),
            TaggedMutation("Choose initial startup screen", HermesMutation.DefaultStartTab()),
            TaggedMutation("Soft-box selfie screen illumination", HermesMutation.SelfieScreenFlash()),
            TaggedMutation("Continuous hold-to-torch LED", HermesMutation.AlwaysOnTorch()),
            TaggedMutation("Biometric vault lock for app & chats", HermesMutation.AppChatLock),
            TaggedMutation("Hide selected friends from feed", HermesMutation.FriendDirectorySync),
            TaggedMutation("Hide selected friends from feed", HermesMutation.LocalFriendMute()),
            TaggedMutation("Batch moment gallery exporter", HermesMutation.BulkSaveMoments),
            TaggedMutation("Offline chat transcript exporter", HermesMutation.ChatExport),
            TaggedMutation("Adaptive video autoplay & bandwidth saver", HermesMutation.VideoPlaybackControl()),
            TaggedMutation("Configurable photo capture resolution cap", HermesMutation.CapCameraPhotoResolution),
            TaggedMutation("Quick preview snapshot capture fallback", HermesMutation.FasterPhotoFallback),
            TaggedMutation("High-clarity JPEG upload encoder", HermesMutation.GuardWithRNFBConfig("androidUploadUseWebpThumbnail", "android_upload_use_webp_thumbnail", HbcOpcodes.OP_LOAD_CONST_FALSE)),
        )

        val result = HermesPatcher.patchTagged(bundleBytes, allMutations)
        // Re-parsing validates magic, version 96, updated fileLength, and recomputed SHA-1 footer.
        val reparsed = HbcDocument.parse(result.bytes)
        assertTrue(reparsed.contentEnd > parsed.contentEnd, "Relocation tail should grow cleanly")
        val (_, updatedOverlays) = reparsed.findUniqueStringContaining(
            needle = "caption:fit_check",
            label = "injected Fit check preset",
        )
        assertTrue(updatedOverlays.contains("caption:late_night"))
        assertTrue(result.appliedSites.size >= 40, "Expected >=40 applied HBC sites, got ${result.appliedSites.size}")

        // Also verify reverse ordering (Vietnamese pack queued before Extra presets) succeeds identically!
        val reversedOrder = HermesPatcher.patchTagged(
            bundleBytes,
            listOf(
                TaggedMutation("Vietnamese viral caption pack", HermesMutation.InjectVietnameseCaptionPresets()),
                TaggedMutation("Expanded curated caption packs", HermesMutation.InjectExtraCaptionPresets),
            ),
        )
        HbcDocument.parse(reversedOrder.bytes)
        assertTrue(reversedOrder.appliedSites.size >= 2)
    }

    private fun locateLocalLocketApkm(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            dir?.listFiles()?.firstOrNull {
                it.isFile && it.name.startsWith("com.locket.Locket_1.247.3") && it.name.endsWith(".apkm")
            }?.let { return it }
            dir = dir?.parentFile
        }
        return null
    }

    private fun extractHbcBundleFromApkm(apkm: File): ByteArray {
        ZipFile(apkm).use { outer ->
            val baseEntry = requireNotNull(outer.getEntry("base.apk")) { "base.apk missing in APKM" }
            val baseBytes = outer.getInputStream(baseEntry).use { it.readBytes() }
            ZipInputStream(ByteArrayInputStream(baseBytes)).use { inner ->
                while (true) {
                    val entry = inner.nextEntry ?: break
                    if (entry.name == HbcDocument.BUNDLE_PATH) {
                        return inner.readBytes()
                    }
                }
            }
        }
        error("Could not find ${HbcDocument.BUNDLE_PATH} inside ${apkm.name}")
    }
}
