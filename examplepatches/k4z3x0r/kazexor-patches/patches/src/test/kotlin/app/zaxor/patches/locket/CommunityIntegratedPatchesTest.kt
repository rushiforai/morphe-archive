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
import app.zaxor.patches.locket.network.bypassSslPinningPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.appChatLockPatch
import app.zaxor.patches.locket.privacy.bypassRecaptchaGatesPatch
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
import app.zaxor.patches.locket.shared.hermes.CommunityEnhancementsRewriter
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
        assertEquals("Spoof Firebase signing certificate", spoofFirebaseCertPatch.name)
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
        assertTrue(bypassRecaptchaGatesPatch.default)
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
        assertFalse(bypassSslPinningPatch.default)
        assertFalse(uploadSizeDebugPatch.default)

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
            bypassRecaptchaGatesPatch,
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
            bypassSslPinningPatch,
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
    fun `single-pass HBC96 patcher succeeds with all Locket mutations on local 1_247_3 APKM if present`() {
        val apkm = locateLocalLocketApkm() ?: return
        val bundleBytes = extractHbcBundleFromApkm(apkm)
        val parsed = HbcDocument.parse(bundleBytes)
        assertTrue(parsed.functionCount > 10_000, "Expected full Locket HBC96 bundle")

        val allMutations = listOf(
            TaggedMutation(
                "Settings menu",
                HermesMutation.RemoteConfigReturnConst(
                    functionName = "betaFeaturesEnabled",
                    getterMethodName = "getBoolean",
                    configKey = "beta_features_enabled",
                    returnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                ),
            ),
            TaggedMutation("Settings menu", HermesMutation.InjectSettingsRowInAccountManagementSheet()),
            TaggedMutation("Settings menu", HermesMutation.CommandChannel),
            TaggedMutation("Unlock Gold", HermesMutation.GuardWithRNFBConfig("androidGoldSubscriptionOverride", "android_gold_subscription_override", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Gold ring", HermesMutation.ForceGoldAvatarRing()),
            TaggedMutation("Gold badge", HermesMutation.ForceSelfGoldBadge()),
            TaggedMutation("High-quality media", HermesMutation.UpgradeCameraQualityAndVideoConfig()),
            TaggedMutation("Unlock all caption overlays", HermesMutation.UnlockAllCaptionOverlays()),
            TaggedMutation("Extra caption presets", HermesMutation.InjectExtraCaptionPresets),
            TaggedMutation("Show usernames in friend lists", HermesMutation.ShowUsernamesInFriendLists),
            TaggedMutation("Save & share any moment", HermesMutation.UnlockMomentSavingAndSharing()),
            TaggedMutation("Unlimited captions", HermesMutation.UnlockUnlimitedCaptions()),
            TaggedMutation("Unlock QR code", HermesMutation.UnlockQrCode()),
            TaggedMutation("Unlock Catch Up deck", HermesMutation.UnlockCatchUpPreview()),
            TaggedMutation("Unmirror front camera", HermesMutation.UnmirrorFrontCameraSelfie()),
            TaggedMutation("Fix reactions in History", HermesMutation.FixHistoryReactionPayload()),
            TaggedMutation("Keep reaction animations", HermesMutation.KeepReactionAnimations),
            TaggedMutation("Faster camera shutter", HermesMutation.BypassCaptureMethodTakePhoto()),
            TaggedMutation("Default back camera", HermesMutation.GuardInitialCameraFacing()),
            TaggedMutation("Smooth camera UI render", HermesMutation.ReturnTrueFromAsyncCaptureOverrides),
            TaggedMutation("Prevent double shutter firing", HermesMutation.FilterSnapshotFallbackCatch()),
            TaggedMutation("Extended zoom tap stops", HermesMutation.ZoomTapStops()),
            TaggedMutation("Exact timestamps", HermesMutation.ExactTimestamps()),
            TaggedMutation("Anti-unsend", HermesMutation.AntiUnsend()),
            TaggedMutation("Long-press copy captions", HermesMutation.CopyText()),
            TaggedMutation("Full-res avatar viewer & save", HermesMutation.FullResAvatarSave),
            TaggedMutation("Volume zoom & self-timer", HermesMutation.VolumeZoomAndTimer()),
            TaggedMutation("Streak & nudge silencer", HermesMutation.StreakNudgeSilencer()),
            TaggedMutation("Ghost mode", HermesMutation.GhostMomentManualView()),
            TaggedMutation("Chat ghost mode", HermesMutation.GuardChatReadReceipts()),
            TaggedMutation("Unsend & delete", HermesMutation.UnlockUnsendAndDelete()),
            TaggedMutation("Upload videos from camera roll", HermesMutation.EnableCameraRollVideoUpload()),
            TaggedMutation("Camera roll home preview", HermesMutation.GuardWithRNFBConfig("androidCameraRollHomePreviewEnabled", "android_camera_roll_home_preview", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("FlashList fast gallery", HermesMutation.GuardWithRNFBConfig("androidGalleryFlashListEnabled", "android_gallery_flash_list_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Hide History friend suggestions", HermesMutation.GuardWithRNFBConfig("androidHistoryFriendCardEnabled", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Hide History friend suggestions", HermesMutation.GuardWithRNFBConfig("androidUsernameTipEnabled", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Hide History friend suggestions", HermesMutation.GuardWithRNFBConfig("getDismissedHomeQrCodeDiscoveryTooltip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Hide History friend suggestions", HermesMutation.GuardWithRNFBConfig("getDismissedProfileQrCodeDiscoveryTooltip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Hide History friend suggestions", HermesMutation.GuardWithRNFBConfig("getDismissedAddByUsernameTip", "android_history_friend_card_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Hide Rollcall banners", HermesMutation.GuardWithRNFBConfig("androidRollcallBannerHomeEnabledNow", "android_rollcall_banner_config", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Hide Rollcall banners", HermesMutation.GuardWithRNFBConfig("androidRollcallBannerProfileEnabledNow", "android_rollcall_banner_config", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Camera orientation rotation", HermesMutation.GuardWithRNFBConfig("androidOrientationRotationEnabled", "android_orientation_rotation_enabled", HbcOpcodes.OP_LOAD_CONST_TRUE)),
            TaggedMutation("Fix Weather & Location overlays", HermesMutation.GuardWithRNFBConfig("androidLocationCaptionRecaptchaEnabled", "android_location_caption_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidHistoryManagerMaxWindowSize", "android_history_manager_max_window_size", 5000)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardDoubleWithRNFBConfig("androidHistoryCacheMaxWindowAgeMs", "android_history_manager_max_window_size", 7_776_000_000.0)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidHistoryManagerV3SnapshotSize", "android_history_manager_max_window_size", 150)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidHistoryManagerV4PageSize", "android_history_manager_max_window_size", 72)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidHistoryManagerV4MinResults", "android_history_manager_max_window_size", 120)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidGalleryInitialNum", "android_history_manager_max_window_size", 30)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidGalleryWindowSize", "android_history_manager_max_window_size", 15)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardDoubleWithRNFBConfig("androidFriendsCacheThresholdMs", "android_history_manager_max_window_size", 604_800_000.0)),
            TaggedMutation("iOS-smooth History & archive boost", HermesMutation.GuardIntWithRNFBConfig("androidFetchUsersBatchSize", "android_history_manager_max_window_size", 100)),
            TaggedMutation("Monthly Rewind 24/7", HermesMutation.UnlockMonthlyRewind247()),
            TaggedMutation("Vietnamese viral caption pack", HermesMutation.InjectVietnameseCaptionPresets()),
            TaggedMutation("Bypass remaining reCAPTCHA gates", HermesMutation.GuardWithRNFBConfig("androidFriendingRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Bypass remaining reCAPTCHA gates", HermesMutation.GuardWithRNFBConfig("androidGroupMembershipRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Bypass remaining reCAPTCHA gates", HermesMutation.GuardWithRNFBConfig("androidUsernamesRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Bypass remaining reCAPTCHA gates", HermesMutation.GuardWithRNFBConfig("androidDataExportRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Bypass remaining reCAPTCHA gates", HermesMutation.GuardWithRNFBConfig("androidSignupRecaptchaEnabled", "android_friending_recaptcha_enabled", HbcOpcodes.OP_LOAD_CONST_FALSE)),
            TaggedMutation("Default start tab", HermesMutation.DefaultStartTab()),
            TaggedMutation("Selfie screen-flash boost", HermesMutation.SelfieScreenFlash()),
            TaggedMutation("Always-on flash (hold icon)", HermesMutation.AlwaysOnTorch()),
            TaggedMutation("App & chat biometric lock", HermesMutation.AppChatLock),
            TaggedMutation("Local friend feed mute", HermesMutation.FriendDirectorySync),
            TaggedMutation("Local friend feed mute", HermesMutation.LocalFriendMute()),
            TaggedMutation("Bulk save moments", HermesMutation.BulkSaveMoments),
            TaggedMutation("Chat conversation export", HermesMutation.ChatExport),
            TaggedMutation("Video autoplay & data saver", HermesMutation.VideoPlaybackControl()),
            TaggedMutation("Cap camera photo resolution", HermesMutation.CapCameraPhotoResolution),
            TaggedMutation("Faster photo fallback", HermesMutation.FasterPhotoFallback),
            TaggedMutation("Force crisp JPEG uploads", HermesMutation.GuardWithRNFBConfig("androidUploadUseWebpThumbnail", "android_upload_use_webp_thumbnail", HbcOpcodes.OP_LOAD_CONST_FALSE)),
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
        assertTrue(result.appliedSites.size >= 55, "Expected >=55 applied HBC sites, got ${result.appliedSites.size}")

        // Also verify reverse ordering (Vietnamese pack queued before Extra presets) succeeds identically!
        val reversedOrder = HermesPatcher.patchTagged(
            bundleBytes,
            listOf(
                TaggedMutation("Vietnamese viral caption pack", HermesMutation.InjectVietnameseCaptionPresets()),
                TaggedMutation("Extra caption presets", HermesMutation.InjectExtraCaptionPresets),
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
