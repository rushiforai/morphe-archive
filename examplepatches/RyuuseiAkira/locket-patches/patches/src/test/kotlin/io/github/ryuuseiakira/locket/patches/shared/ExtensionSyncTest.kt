// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/shared/ExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Cross-check contract tests between Kotlin patches and Java LocketPatchFeature registry

package io.github.ryuuseiakira.locket.patches.shared

import io.github.ryuuseiakira.locket.patches.locket.ads.removeAdsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.alwaysOnTorchPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.autoSaveSentMomentsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.cameraCaptureStabilityPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.cameraExposureAndFocusPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.cameraGridOverlayPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.cameraViewfinderDefaultsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.captionOverlaysAndCopyPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.composerSafetyAndRecipientsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.fixWeatherLocationOverlaysPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.forceSilentShutterPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.highQualityMediaPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.microphoneTogglePatch
import io.github.ryuuseiakira.locket.patches.locket.camera.momentDraftsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.musicCaptionSpooferPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.noCropGalleryFitPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.selfieScreenFlashPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.unlimitedCaptionsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.unlockQrCodePatch
import io.github.ryuuseiakira.locket.patches.locket.camera.videoPlaybackControlPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.videoToolkitPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.volumeZoomAndTimerPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.zoomTapStopsPatch
import io.github.ryuuseiakira.locket.patches.locket.gold.locketGoldPatch
import io.github.ryuuseiakira.locket.patches.locket.history.customQuickReactionsPatch
import io.github.ryuuseiakira.locket.patches.locket.history.historyFeedAndReactionsPatch
import io.github.ryuuseiakira.locket.patches.locket.history.historySearchAndBookmarksPatch
import io.github.ryuuseiakira.locket.patches.locket.history.historySpeedBoostPatch
import io.github.ryuuseiakira.locket.patches.locket.misc.remoteConfigExplorerPatch
import io.github.ryuuseiakira.locket.patches.locket.misc.showEmailLoginPatch
import io.github.ryuuseiakira.locket.patches.locket.misc.streakNudgeSilencerPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.accountExportAndLinkPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.antiUnsendPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.appChatLockPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.bypassRecaptchaGatesPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.chatExportPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.disableTrackingPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.friendMutePatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.ghostModePatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.notificationPrivacyShieldPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.privacyExifScrubberPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.screenshotPrivacyPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.unlockGroupsAndRollcallPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.unsendDeletePatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.usernameInFriendListsPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.usernameLookupBypassPatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.locket.share.momentSaveSharePatch
import io.github.ryuuseiakira.locket.patches.locket.share.shareToLocketPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.amoledBackdropThemePatch
import io.github.ryuuseiakira.locket.patches.locket.ui.coverScreenLayoutPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.customFontPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.defaultStartTabPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.displayAndFeedbackPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.fullResAvatarSavePatch
import io.github.ryuuseiakira.locket.patches.locket.ui.hideUiClutterPatch
import io.github.ryuuseiakira.locket.patches.locket.updates.bypassForcedUpdatesPatch
import io.github.ryuuseiakira.locket.patches.locket.updates.disablePlayStoreUpdatesPatch
import io.github.ryuuseiakira.locket.patches.locket.widget.cleanMinimalWidgetPatch
import io.github.ryuuseiakira.locket.patches.locket.widget.quickSettingsTileAndShortcutsPatch
import io.github.ryuuseiakira.locket.patches.locket.widget.widgetControlPatch
import java.io.File
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExtensionSyncTest {

    companion object {
        internal val ALL_PATCHES = listOf(
            locketSettingsMenuPatch,
            locketGoldPatch,
            displayAndFeedbackPatch,
            defaultStartTabPatch,
            cameraCaptureStabilityPatch,
            momentSaveSharePatch,
            videoToolkitPatch,
            cameraViewfinderDefaultsPatch,
            highQualityMediaPatch,
            captionOverlaysAndCopyPatch,
            unlockQrCodePatch,
            cameraGridOverlayPatch,
            zoomTapStopsPatch,
            volumeZoomAndTimerPatch,
            forceSilentShutterPatch,
            selfieScreenFlashPatch,
            alwaysOnTorchPatch,
            microphoneTogglePatch,
            unlimitedCaptionsPatch,
            historyFeedAndReactionsPatch,
            customQuickReactionsPatch,
            appChatLockPatch,
            ghostModePatch,
            unsendDeletePatch,
            antiUnsendPatch,
            fullResAvatarSavePatch,
            screenshotPrivacyPatch,
            accountExportAndLinkPatch,
            removeAdsPatch,
            hideUiClutterPatch,
            bypassForcedUpdatesPatch,
            disableTrackingPatch,
            remoteConfigExplorerPatch,
            widgetControlPatch,
            streakNudgeSilencerPatch,
            friendMutePatch,
            chatExportPatch,
            videoPlaybackControlPatch,
            fixWeatherLocationOverlaysPatch,
            bypassRecaptchaGatesPatch,
            autoSaveSentMomentsPatch,
            notificationPrivacyShieldPatch,
            cleanMinimalWidgetPatch,
            usernameInFriendListsPatch,
            amoledBackdropThemePatch,
            cameraExposureAndFocusPatch,
            noCropGalleryFitPatch,
            customFontPatch,
            usernameLookupBypassPatch,
            showEmailLoginPatch,
            privacyExifScrubberPatch,
            disablePlayStoreUpdatesPatch,
            musicCaptionSpooferPatch,
            historySpeedBoostPatch,
            quickSettingsTileAndShortcutsPatch,
            momentDraftsPatch,
            coverScreenLayoutPatch,
            unlockGroupsAndRollcallPatch,
            composerSafetyAndRecipientsPatch,
            shareToLocketPatch,
            historySearchAndBookmarksPatch,
        )
    }

    private val allPatches = ALL_PATCHES

    @Test
    fun `every patch declares a non-blank category, enabled default, and Locket compatibility`() {
        val allowedCategories = setOf(
            Constants.CATEGORY_SETTINGS,
            Constants.CATEGORY_APPEARANCE,
            Constants.CATEGORY_CAPTIONS,
            Constants.CATEGORY_CAMERA_MEDIA,
            Constants.CATEGORY_FEED_PRIVACY,
            Constants.CATEGORY_WIDGETS_SYSTEM,
        )
        val optInPatchNames = setOf("Disable Play Store auto-updates")
        assertEquals(61, allPatches.size)
        for (patch in allPatches) {
            assertFalse(patch.name.isNullOrBlank(), "Patch name must not be blank.")
            assertFalse(patch.description.isNullOrBlank(), "Patch ${patch.name} missing description.")
            assertEquals(
                patch.name !in optInPatchNames,
                patch.default,
                "Patch ${patch.name} default state mismatch.",
            )
            assertTrue(
                patch.category in allowedCategories,
                "Patch ${patch.name} has unexpected category: ${patch.category}",
            )
            assertEquals(
                "com.locket.Locket",
                patch.compatibility?.singleOrNull()?.packageName,
                "Patch ${patch.name} compatibility mismatch.",
            )
        }
    }

    @Test
    fun `patch feature IDs, runtime config keys, and DEX hooks stay 1-to-1 with LocketPatchFeature`() {
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket")
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")

        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()
        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()
        val runtimeJava = File(extRoot, "LocketPatchesRuntime.java").readText()

        val patchSources = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .map { it.name to it.readText() }
            .toList()
        assertEquals(61, patchSources.size, "Expected 61 Kotlin patch files.")

        // 1. Parse all enum feature IDs, prefKeys, runtimeConfigKeys, and Sections from LocketPatchFeature.java.
        val enumEntryRegex = Regex(
            """([A-Z0-9_]+)\(\s*"([^"]+)",\s*"([^"]+)",\s*(?:"([^"]+)"|null),\s*(?:"([^"]+)"|null),\s*(true|false),\s*Section\.([A-Z0-9_]+)""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureEntries = enumEntryRegex.findAll(featureJava).toList()
        val javaFeatureConsts = javaFeatureEntries.map { it.groupValues[1] }.toSet()
        val javaFeatureIds = javaFeatureEntries.map { it.groupValues[2] }.toSet()
        val javaFeaturePrefKeysList = javaFeatureEntries.mapNotNull { it.groupValues[4].takeIf(String::isNotEmpty) }
        val javaFeaturePrefKeys = javaFeaturePrefKeysList.toSet()
        val javaConfigKeys = javaFeatureEntries.mapNotNull { it.groupValues[5].takeIf(String::isNotEmpty) }.toSet()
        val javaSectionByConst = javaFeatureEntries.associate { it.groupValues[1] to it.groupValues[7] }
        assertEquals(94, javaFeatureIds.size, "Expected 94 feature entries in LocketPatchFeature.java.")
        assertEquals(javaFeaturePrefKeysList.size, javaFeaturePrefKeys.size, "Feature SharedPreferences keys must be unique.")
        assertTrue(
            javaFeaturePrefKeys.all { it.startsWith("lp_") },
            "Every non-null LocketPatchFeature prefKey must start with lp_.",
        )
        assertEquals(94, javaSectionByConst.size, "Expected 94 Section mappings in LocketPatchFeature.java.")

        // 2. Every generated PatchFeatureId.* constant matches LocketPatchFeature (name -> id) 1-to-1.
        val javaFeatureMap = javaFeatureEntries.associate { it.groupValues[1] to it.groupValues[2] }
        val kotlinFeatureMap = reflectStringConstants(PatchFeatureId::class.java)
        assertEquals(
            javaFeatureMap,
            kotlinFeatureMap,
            "Generated Kotlin PatchFeatureId must match Java LocketPatchFeature (name -> id) 1-to-1.",
        )

        // 3. Every feature ID is marked applied in some Kotlin patch, and every Kotlin patch's category
        //    maps 1:1 to its marked LocketPatchFeature.Section (with LocketSettingsMenuPatch == CATEGORY_SETTINGS).
        val markFeatureRegex = Regex("""markFeatureAppliedInMainApplication\(PatchFeatureId\.([A-Z0-9_]+)\)""")
        val markedConsts = markFeatureRegex
            .findAll(patchSources.joinToString("\n") { it.second })
            .map { it.groupValues[1] }
            .toSet()
        assertEquals(
            javaFeatureConsts,
            markedConsts,
            "All 94 LocketPatchFeature enum entries must be wired by at least one of the 61 patches with zero orphaned IDs.",
        )

        val sectionToCategory = mapOf(
            "APPEARANCE" to Constants.CATEGORY_APPEARANCE,
            "CAPTIONS" to Constants.CATEGORY_CAPTIONS,
            "CAMERA_MEDIA" to Constants.CATEGORY_CAMERA_MEDIA,
            "FEED_PRIVACY" to Constants.CATEGORY_FEED_PRIVACY,
            "WIDGETS_SYSTEM" to Constants.CATEGORY_WIDGETS_SYSTEM,
        )
        val patchesByName = allPatches.associateBy { checkNotNull(it.name) }
        val patchNameRegex = Regex("""patch\s*\(\s*name\s*=\s*"([^"]+)"""", RegexOption.DOT_MATCHES_ALL)
        var verifiedSettingsPatch = false
        var verifiedFeaturePatches = 0
        for ((fileName, sourceText) in patchSources) {
            val patchName = checkNotNull(patchNameRegex.find(sourceText)?.groupValues?.get(1)) {
                "Could not parse patch(name = ...) in $fileName."
            }
            val patchObj = checkNotNull(patchesByName[patchName]) {
                "Patch '$patchName' from $fileName is missing from ExtensionSyncTest.ALL_PATCHES."
            }
            val fileMarked = markFeatureRegex.findAll(sourceText).map { it.groupValues[1] }.toList()
            if (fileName == "LocketSettingsMenuPatch.kt") {
                assertEquals(Constants.CATEGORY_SETTINGS, patchObj.category, "LocketSettingsMenuPatch must use CATEGORY_SETTINGS.")
                assertEquals(
                    setOf("KEEP_SCREEN_AWAKE", "RECENTS_PRIVACY_SHIELD"),
                    fileMarked.toSet(),
                    "LocketSettingsMenuPatch must mark only built-in LocketLifecycle features KEEP_SCREEN_AWAKE and RECENTS_PRIVACY_SHIELD.",
                )
                verifiedSettingsPatch = true
            } else {
                assertTrue(fileMarked.isNotEmpty(), "$fileName must mark at least one PatchFeatureId.")
                for (featureConst in fileMarked) {
                    val javaSection = checkNotNull(javaSectionByConst[featureConst]) {
                        "Missing Java LocketPatchFeature.Section for $featureConst (from $fileName)."
                    }
                    val expectedCategory = checkNotNull(sectionToCategory[javaSection]) {
                        "Unmapped Java Section.$javaSection for $featureConst."
                    }
                    assertEquals(
                        expectedCategory,
                        patchObj.category,
                        "Kotlin category mismatch in $fileName for $featureConst (Java Section.$javaSection -> '$expectedCategory', Kotlin='${patchObj.category}').",
                    )
                }
                verifiedFeaturePatches++
            }
        }
        assertTrue(verifiedSettingsPatch, "Expected to verify LocketSettingsMenuPatch.kt category alignment.")
        assertEquals(60, verifiedFeaturePatches, "Expected 60 feature patches to align 1:1 with Java LocketPatchFeature.Section.")

        // 4. Every configKey used in runtime-guarded Hermes mutations is declared in LocketPatchFeature or LocketPatchOption.
        val optionEntryRegex = Regex(
            """([A-Z0-9_]+)\(\s*"([^"]+)",\s*LocketPatchFeature\.[A-Z0-9_]+,\s*"([^"]+)",\s*(?:"([^"]+)"|null)""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaOptionEntries = optionEntryRegex.findAll(optionJava).toList()
        val javaOptionConsts = javaOptionEntries.map { it.groupValues[1] }.toSet()
        val javaOptionIds = javaOptionEntries.map { it.groupValues[2] }.toSet()
        val javaOptionPrefKeys = javaOptionEntries.map { it.groupValues[3] }.toSet()
        val javaOptionValueKeysList = javaOptionEntries.mapNotNull { it.groupValues[4].takeIf(String::isNotEmpty) }
        val javaOptionValueKeys = javaOptionValueKeysList.toSet()
        assertEquals(109, javaOptionIds.size, "Expected 109 option entries in LocketPatchOption.java.")
        assertEquals(109, javaOptionPrefKeys.size, "Option SharedPreferences keys must be unique.")
        assertTrue(
            javaOptionPrefKeys.all { it.startsWith("lp_opt_") },
            "Every LocketPatchOption prefKey must start with lp_opt_.",
        )
        assertEquals(javaOptionValueKeysList.size, javaOptionValueKeys.size, "Option RNFBConfigModule valueKeys must be unique.")
        assertEquals(46, javaOptionValueKeys.size, "Expected 46 Hermes-wired option valueKeys (63 native-only options have null valueKey).")
        assertTrue(
            (javaConfigKeys intersect javaOptionValueKeys).isEmpty(),
            "Option valueKeys must not collide with LocketPatchFeature runtimeConfigKeys: ${javaConfigKeys intersect javaOptionValueKeys}",
        )

        val javaOptionMap = javaOptionEntries.associate { it.groupValues[1] to it.groupValues[2] }
        val kotlinOptionMap = reflectStringConstants(PatchOptionId::class.java)
        assertEquals(
            javaOptionMap,
            kotlinOptionMap,
            "Generated Kotlin PatchOptionId must match Java LocketPatchOption (name -> id) 1-to-1.",
        )

        val appliedDefaultConsts = Regex("""applyPatchDefaultInMainApplication\(\s*PatchOptionId\.([A-Z0-9_]+),""")
            .findAll(patchSources.joinToString("\n") { it.second })
            .map { it.groupValues[1] }
            .toSet()
        assertEquals(
            javaOptionConsts,
            appliedDefaultConsts,
            "All 110 LocketPatchOption enum entries must register defaults in the patches with zero orphaned IDs.",
        )

        val guardKeyRegex = Regex(
            """(?:GuardWithRNFBConfig|GuardIntWithRNFBConfig|GuardDoubleWithRNFBConfig|UpgradeCameraQualityAndVideoConfig|UnlockAllCaptionOverlays|UnlockQrCode|UnlockMomentSavingAndSharing|CustomQuickReactions|GuardChatReadReceipts|GhostMomentManualView|UnlockUnsendAndDelete|UnlockUnlimitedCaptions|UnmirrorFrontCameraSelfie|ForceGoldAvatarRing|ForceSelfGoldBadge|BypassCaptureMethodTakePhoto|GuardInitialCameraFacing|FilterSnapshotFallbackCatch|UnlockCatchUpPreview|ZoomTapStops|ExactTimestamps|AntiUnsend|CopyText|HideSettingsInviteBanner|StreakNudgeSilencer|DefaultStartTab|SelfieScreenFlash|AlwaysOnTorch|LocalFriendMute|VideoPlaybackControl|UnlockMonthlyRewind247|FasterPhotoFallback|KeepDeletedLockets|KeepHolidayCaptions|ShowEmailLogin|AlwaysShowZoomButton|SpoofMusicCaption|SpoofZodiacSeason|MomentDrafts|CoverScreenLayout|UnlockGroupsAndRollcall|RememberRecipients|ConfirmBeforeSend|DoubleTapQuickReact|HistorySearchFilter|BookmarksVault)\([^)]*configKey\s*=\s*"([^"]+)"""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val ghostReactKeyRegex = Regex(
            """GhostReactWithoutViewing\([^)]*ghostMomentsConfigKey\s*=\s*"([^"]+)"[^)]*reactUnseenConfigKey\s*=\s*"([^"]+)"""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val usedConfigKeys = patchSources.flatMap { (_, text) ->
            guardKeyRegex.findAll(text).map { it.groupValues[1] } +
                ghostReactKeyRegex.findAll(text).flatMap { sequenceOf(it.groupValues[1], it.groupValues[2]) }
        }.toSet()
        val expectedUsedKeys = javaConfigKeys + setOf(
            "android_catch_up_debug_always_open",
            "android_mark_moment_as_viewed",
            "read_receipts",
            "reactToMoment",
            "android_gallery_flash_list_enabled",
            "deletedMessageUids",
            "deletedMoments",
        )
        assertEquals(expectedUsedKeys, usedConfigKeys, "Hermes runtime config keys must match LocketPatchFeature + option trigger keys 1-to-1.")

        // 5. Verify unified DEX bridge methods exist on LocketPatchesSettings and LocketPatchesRuntime.
        assertTrue(settingsJava.contains("public static void markApplied(String featureId)"))
        assertTrue(settingsJava.contains("public static void applyPatchDefault(String idEqValue)"))
        assertTrue(settingsJava.contains("public static void setDefaultLogMode(String modeId)"))
        assertTrue(settingsJava.contains("public static boolean isActive(String featureId)"))
        assertTrue(runtimeJava.contains("public static void addConfigConstants(Map values)"))

        // 6. Verify default-OFF / default-ON settings contract across opt-in and always-on features.
        val defaultsById = javaFeatureEntries.associate { it.groupValues[2] to (it.groupValues[6] == "true") }
        assertEquals(false, defaultsById["gold_badge"], "Gold heart badge must default OFF in Settings.")
        assertEquals(false, defaultsById["ghost_mode"], "Ghost mode must default OFF in Settings.")
        assertEquals(false, defaultsById["disable_haptics"], "Disable haptic feedback must default OFF in Settings.")
        assertEquals(false, defaultsById["unmirror_selfie"], "Unmirror front camera must default OFF in Settings.")
        assertEquals(false, defaultsById["custom_quick_reactions"], "Custom quick reactions must default OFF in Settings.")
        assertEquals(false, defaultsById["camera_grid_overlay"], "Camera grid overlay must default OFF in Settings.")
        assertEquals(true, defaultsById["gold_ring"], "Gold avatar ring must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_gold"], "Unlock Gold must default ON in Settings.")
        assertEquals(true, defaultsById["high_quality_media"], "High-quality media must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_overlays"], "Unlock overlays must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_qr_code"], "Unlock QR code must default ON in Settings.")
        assertEquals(false, defaultsById["default_back_camera"], "Default back camera must default OFF in Settings.")
        assertEquals(true, defaultsById["video_passthrough"], "Lossless square video passthrough must default ON in Settings.")
        assertEquals(true, defaultsById["smooth_camera_render"], "Smooth camera UI render must default ON in Settings.")
        assertEquals(true, defaultsById["prevent_double_shutter"], "Prevent double shutter firing must default ON in Settings.")
        assertEquals(true, defaultsById["save_moments"], "Save & share any moment must default ON in Settings.")
        assertEquals(true, defaultsById["unlimited_captions"], "Unlimited captions must default ON in Settings.")
        assertEquals(false, defaultsById["unlock_catch_up"], "Unlock Catch Up must default OFF in Settings.")
        assertEquals(true, defaultsById["unsend_delete"], "Unsend & delete must default ON in Settings.")
        assertEquals(true, defaultsById["screenshot_privacy"], "Screenshot privacy must default ON in Settings.")
        assertEquals(true, defaultsById["account_export_link"], "Account export & copy link must default ON in Settings.")
        assertEquals(true, defaultsById["zoom_tap_stops"], "Extended zoom tap stops must default ON in Settings.")
        assertEquals(false, defaultsById["exact_timestamps"], "Exact timestamps must default OFF in Settings.")
        assertEquals(true, defaultsById["remote_config_explorer"], "Remote Config explorer must default ON in Settings.")
        assertEquals(true, defaultsById["widget_control"], "Widget refresh control must default ON in Settings.")
        assertEquals(true, defaultsById["anti_unsend"], "Anti-unsend must default ON in Settings.")
        assertEquals(true, defaultsById["copy_text"], "Long-press copy captions must default ON in Settings.")
        assertEquals(true, defaultsById["full_res_avatar_save"], "Full-res avatar viewer & save must default ON in Settings.")
        assertEquals(true, defaultsById["volume_zoom_and_timer"], "Volume zoom & self-timer must default ON in Settings.")
        assertEquals(true, defaultsById["force_silent_shutter"], "Force-silent shutter must default ON in Settings.")
        assertEquals(true, defaultsById["streak_nudge_silencer"], "Streak & nudge silencer must default ON in Settings.")
        assertEquals(false, defaultsById["app_chat_lock"], "App & chat biometric lock must default OFF in Settings.")
        assertEquals(true, defaultsById["default_start_tab"], "Default start tab must default ON in Settings.")
        assertEquals(true, defaultsById["selfie_screen_flash"], "Selfie screen-flash boost must default ON in Settings.")
        assertEquals(true, defaultsById["always_on_torch"], "Always-on flash (hold icon) must default ON in Settings.")
        assertEquals(true, defaultsById["local_friend_mute"], "Local friend feed mute must default ON in Settings.")
        assertEquals(true, defaultsById["friend_notif_mute"], "Per-friend notification mute must default ON in Settings.")
        assertEquals(true, defaultsById["bulk_save_moments"], "Bulk save moments must default ON in Settings.")
        assertEquals(true, defaultsById["chat_export"], "Chat conversation export must default ON in Settings.")
        assertEquals(true, defaultsById["video_playback_control"], "Video autoplay & data saver must default ON in Settings.")
        assertEquals(true, defaultsById["microphone_audio"], "Microphone toggle must default ON in Settings.")
        assertEquals(true, defaultsById["fix_weather_location_overlays"], "Fix Weather & Location overlays must default ON in Settings.")
        assertEquals(true, defaultsById["bypass_recaptcha_gates"], "Bypass remaining reCAPTCHA gates must default ON in Settings.")
        assertEquals(false, defaultsById["auto_save_sent_moments"], "Auto-save sent moments must default OFF in Settings.")
        assertEquals(true, defaultsById["high_refresh_rate"], "High refresh rate (120Hz) must default ON in Settings.")
        assertEquals(true, defaultsById["monthly_rewind_247"], "Monthly Rewind 24/7 must default ON in Settings.")
        assertEquals(true, defaultsById["username_in_friend_lists"], "Show usernames in friend lists must default ON in Settings.")
        assertEquals(false, defaultsById["notification_privacy_shield"], "Notification privacy shield must default OFF in Settings.")
        assertEquals(false, defaultsById["recents_privacy_shield"], "Hide Locket in Recents must default OFF in Settings.")
        assertEquals(false, defaultsById["clean_minimal_widget"], "Minimalist home-screen widget must default OFF in Settings.")
        assertEquals(false, defaultsById["keep_screen_awake"], "Keep screen awake must default OFF in Settings.")
        // Wave C Tier 2 defaults (4 default ON, 4 default OFF, 1 patch-time only)
        assertEquals(false, defaultsById["camera_exposure_focus"], "Pro exposure (EV) & focus ring must default OFF in Settings.")
        assertEquals(true, defaultsById["faster_photo_fallback"], "Faster photo fallback must default ON in Settings.")
        assertEquals(true, defaultsById["force_jpeg_uploads"], "Force crisp JPEG uploads must default ON in Settings.")
        assertEquals(true, defaultsById["camera_orientation_rotation"], "Camera orientation rotation must default ON in Settings.")
        assertEquals(true, defaultsById["camera_roll_home_preview"], "Force camera roll home preview must default ON in Settings.")
        assertEquals(true, defaultsById["cap_camera_photo_resolution"], "Cap camera photo resolution is patch-time enabled.")
        assertEquals(false, defaultsById["amoled_backdrop_theme"], "AMOLED backdrop theme must default OFF in Settings.")
        assertEquals(false, defaultsById["weather_location_spoofer"], "Weather & location overlay spoofer must default OFF in Settings.")
        assertEquals(false, defaultsById["hide_rollcall_banners"], "Hide Rollcall banners must default OFF in Settings.")
        assertEquals(false, defaultsById["hide_history_friend_card"], "Hide History friend suggestions must default OFF in Settings.")
        // Unified No-Crop photos & videos
        assertEquals(false, defaultsById["no_crop_gallery_fit"], "No-Crop photos & videos must default OFF in Settings.")
        // Community 79ee42de additions (2 default ON, 1 patch-time, 1 default OFF; Keep deleted Lockets merged into anti_unsend)
        assertEquals(true, defaultsById["keep_holiday_captions"], "Keep holiday captions must default ON in Settings.")
        assertEquals(true, defaultsById["music_caption"], "Music caption must default ON in Settings.")
        assertEquals(true, defaultsById["gold_color"], "Gold colour is patch-time enabled.")
        assertEquals(false, defaultsById["custom_font"], "Custom font must default OFF in Settings.")
        assertEquals(true, defaultsById["moment_drafts"], "Moment drafts must default ON in Settings.")
        assertEquals(true, defaultsById["cover_screen_layout"], "Cover screen & Z Flip layout must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_groups_rollcall"], "Unlock Groups, Rollcall & Birthday must default ON in Settings.")
        assertEquals(false, defaultsById["remember_recipients"], "Remember recipients & presets must default OFF in Settings.")
        assertEquals(false, defaultsById["confirm_before_send"], "Confirm before sending must default OFF in Settings.")
        assertEquals(true, defaultsById["share_to_locket"], "Share to Locket must default ON in Settings.")
        assertEquals(false, defaultsById["double_tap_quick_react"], "Double-tap to quick-react must default OFF in Settings.")
        assertEquals(true, defaultsById["history_search_filter"], "History search & filters must default ON in Settings.")
        assertEquals(true, defaultsById["bookmarks_vault"], "Bookmarks & favorites vault must default ON in Settings.")
        // Item 1 + M9: Volume rocker action exact 8th constructor argument (defaultValue) is "shutter"
        assertTrue(
            Regex(
                """VOLUME_KEY_ACTION\(\s*"[^"]+"\s*,\s*LocketPatchFeature\.[A-Z0-9_]+\s*,\s*"[^"]+"\s*,\s*(?:"[^"]+"|null)\s*,\s*Type\.[A-Z0-9_]+\s*,\s*-?\d+\s*,\s*-?\d+\s*,\s*"shutter"\s*,""",
                RegexOption.DOT_MATCHES_ALL,
            ).containsMatchIn(optionJava),
            "LocketPatchOption.VOLUME_KEY_ACTION 8th constructor arg (defaultValue) must be \"shutter\".",
        )
    }

    @Test
    fun `settings dialog credits section stays synced with patches build metadata and public Android APIs`() {
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val patchesGradle = File(repoRoot, "patches/build.gradle.kts").readText()
        val dialogJava = File(extRoot, "LocketPatchesDialog.java").readText()
        val brandIconsJava = File(extRoot, "LocketBrandIcons.java").readText()

        val sourceMatch = Regex("""source\s*=\s*"([^"]+)"""").find(patchesGradle)
        val expectedRepoUrl = checkNotNull(sourceMatch?.groupValues?.get(1)) {
            "Could not extract about.source from patches/build.gradle.kts"
        }
        assertEquals("https://github.com/RyuuseiAkira/locket-patches", expectedRepoUrl)
        assertTrue(
            dialogJava.contains("""AUTHOR_NAME = "RyuuseiAkira"""") &&
                dialogJava.contains("ui.addAuthorSpotlightCard("),
            "LocketPatchesDialog CREDITS card must highlight main author RyuuseiAkira via addAuthorSpotlightCard.",
        )
        assertTrue(
            dialogJava.contains("""GITHUB_REPO_URL = "$expectedRepoUrl""""),
            "LocketPatchesDialog.GITHUB_REPO_URL must match patches/build.gradle.kts about.source.",
        )
        assertTrue(
            dialogJava.contains("""DISCORD_USERNAME = "_4k1ra1310""""),
            "LocketPatchesDialog.DISCORD_USERNAME must be _4k1ra1310.",
        )
        assertTrue(
            dialogJava.contains("""ui.addSection(content, "CREDITS", creditsCard)"""),
            "LocketPatchesDialog must register the CREDITS section.",
        )
        assertTrue(
            dialogJava.contains("LocketBrandIcons.buildGitHubDrawable") &&
                dialogJava.contains("LocketBrandIcons.buildDiscordDrawable"),
            "LocketPatchesDialog CREDITS card must wire both GitHub and Discord brand icons.",
        )
        assertFalse(
            brandIconsJava.contains("PathParser"),
            "LocketBrandIcons must not reference @hide android.util.PathParser.",
        )

        // Community GPL-3.0 attributions in LocketPatchesDialog CREDITS card and root NOTICE.
        assertTrue(
            dialogJava.contains("k4z3x0r/kazexor-patches") &&
                dialogJava.contains("https://github.com/k4z3x0r/kazexor-patches"),
            "LocketPatchesDialog CREDITS card must credit k4z3x0r/kazexor-patches with its GitHub URL.",
        )
        assertTrue(
            dialogJava.contains("toidicakhia/morphe-app-patches") &&
                dialogJava.contains("https://github.com/toidicakhia/morphe-app-patches"),
            "LocketPatchesDialog CREDITS card must credit toidicakhia/morphe-app-patches with its GitHub URL.",
        )
        val noticeText = File(repoRoot, "NOTICE").readText()
        assertTrue(
            noticeText.contains("7c. Project Name Restriction"),
            "NOTICE must preserve Morphe Section 7c notice verbatim.",
        )
        assertTrue(
            noticeText.contains("k4z3x0r/kazexor-patches") &&
                Regex("""Copyright\s*\([Cc]\).*k4z3x0r""").containsMatchIn(noticeText),
            "NOTICE must attribute k4z3x0r/kazexor-patches with an explicit Copyright (C) line.",
        )
        assertTrue(
            noticeText.contains("toidicakhia/morphe-app-patches") &&
                Regex("""Copyright\s*\([Cc]\).*toidicakhia""").containsMatchIn(noticeText),
            "NOTICE must attribute toidicakhia/morphe-app-patches with an explicit Copyright (C) line.",
        )
        assertTrue(
            noticeText.contains("2026"),
            "NOTICE must record the 2026 modification date per GPL-3.0 Section 5a.",
        )
        for (removedFeaturePhrase in listOf(
            "App Icon Studio",
            "Photobooth",
            "bilingual",
            "EN/VI",
            "retro 90s",
            "live GPU camera filters",
            "Vietnamese",
            "Locket Wrapped",
        )) {
            assertFalse(
                noticeText.contains(removedFeaturePhrase, ignoreCase = true),
                "NOTICE must not reference removed feature phrase '$removedFeaturePhrase'.",
            )
        }
    }

    @Test
    fun `all extension Dialog subclasses initialize content view before accessing WindowInsetsController`() {
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val extendsDialogRegex = Regex("""\bextends\s+(?:Dialog|LocketBaseSheetDialog)\b""")
        val extendsBaseSheetRegex = Regex("""\bextends\s+LocketBaseSheetDialog\b""")
        val onCreateRegex = Regex("""\bvoid\s+onCreate\s*\([^)]*\)\s*\{""")
        val onStartRegex = Regex("""\bvoid\s+onStart\s*\(\s*\)\s*\{""")
        val showRegex = Regex("""\bpublic\s+void\s+show\s*\(\s*\)\s*\{""")

        val dialogFiles = extRoot.listFiles { file ->
            file.isFile && file.extension == "java" && extendsDialogRegex.containsMatchIn(file.readText())
        }?.sortedBy { it.name }.orEmpty()

        assertTrue(
            dialogFiles.size >= 12,
            "Expected at least 12 extension Dialog subclasses, found ${dialogFiles.size}: ${dialogFiles.map { it.name }}",
        )

        for (dialogFile in dialogFiles) {
            val source = dialogFile.readText()
            assertFalse(
                source.contains("Theme_DeviceDefault_Dialog_Alert"),
                "${dialogFile.name} must use dark LocketSheetComponents confirmation modals instead of Theme_DeviceDefault_Dialog_Alert.",
            )

            val inheritsBaseSheet = extendsBaseSheetRegex.containsMatchIn(source)
            val showBodies = extractAllJavaMethodBodies(source, showRegex)
            if (!inheritsBaseSheet) {
                assertTrue(
                    showBodies.isNotEmpty(),
                    "${dialogFile.name} must override public void show().",
                )
            }
            if (dialogFile.name == "LocketFriendMuteDialog.java" ||
                dialogFile.name == "LocketRemoteConfigDialog.java" ||
                dialogFile.name == "LocketRecipientPresetsDialog.java"
            ) {
                assertTrue(
                    showBodies.isNotEmpty(),
                    "${dialogFile.name} must guard its inner Dialog.show() override (found ${showBodies.size}).",
                )
            }
            for ((idx, showBody) in showBodies.withIndex()) {
                assertTrue(
                    showBody.contains("isFinishing()") &&
                        showBody.contains("isDestroyed()"),
                    "${dialogFile.name} show() #$idx must include isFinishing() / isDestroyed() lifecycle guard.",
                )
                val delegatesToBaseSuperShow = inheritsBaseSheet &&
                    showBody.contains("super.show();") &&
                    !showBody.contains("LocketLifecycle.registerDialog(")
                if (!delegatesToBaseSuperShow) {
                    assertTrue(
                        showBody.contains("try") &&
                            showBody.contains("catch") &&
                            showBody.contains("RuntimeException"),
                        "${dialogFile.name} show() #$idx must catch RuntimeException around super.show() (BadTokenException safety, H21).",
                    )
                }
            }
            if (!inheritsBaseSheet) {
                assertTrue(
                    source.contains("LocketLifecycle.registerDialog(") &&
                        source.contains("LocketLifecycle.unregisterDialog("),
                    "${dialogFile.name} must register and unregister with LocketLifecycle for App Lock & FLAG_SECURE sync (C2).",
                )
            }

            if (!source.contains("getInsetsController(")) {
                continue
            }

            val onCreateBody = extractJavaMethodBody(source, onCreateRegex)
            if (onCreateBody != null && onCreateBody.contains("getInsetsController(")) {
                val setContentIndex = onCreateBody.indexOf("setContentView(")
                val insetsIndex = onCreateBody.indexOf("getInsetsController(")
                assertTrue(
                    setContentIndex in 0 until insetsIndex,
                    "${dialogFile.name} must call setContentView(...) before getInsetsController() inside onCreate(...).",
                )
            }

            val sourceOutsideOnCreate = if (onCreateBody != null) {
                source.replace(onCreateBody, "")
            } else {
                source
            }
            if (sourceOutsideOnCreate.contains("getInsetsController(")) {
                assertTrue(
                    source.contains("setContentView("),
                    "${dialogFile.name} calls getInsetsController() outside onCreate(...) without calling setContentView(...).",
                )
            }
        }

        val baseSheetDialogFile = File(extRoot, "LocketBaseSheetDialog.java")
        assertTrue(baseSheetDialogFile.isFile, "Expected LocketBaseSheetDialog.java to exist.")
        val baseSheetDialog = baseSheetDialogFile.readText()
        val baseOnStart = extractJavaMethodBody(baseSheetDialog, onStartRegex)
        assertTrue(
            baseOnStart != null && baseOnStart.contains("applyBottomSheetWindowInsets("),
            "LocketBaseSheetDialog must configure bottom-sheet window insets inside onStart().",
        )
        val baseShow = extractJavaMethodBody(baseSheetDialog, showRegex)
        assertTrue(
            baseShow != null &&
                Regex("""\bisFinishing\(\)\s*\|\|\s*(?:[A-Za-z0-9_]+\.)?isDestroyed\(\)""").containsMatchIn(baseShow) &&
                baseShow.contains("LocketLifecycle.registerDialog("),
            "LocketBaseSheetDialog.show() must check isFinishing() || isDestroyed() and register with LocketLifecycle.",
        )
        val dismissRegex = Regex("""(?:public|protected)\s+void\s+dismiss\s*\(\s*\)\s*\{""")
        val baseDismiss = extractJavaMethodBody(baseSheetDialog, dismissRegex)
        assertTrue(
            baseDismiss != null && baseDismiss.contains("LocketLifecycle.unregisterDialog("),
            "LocketBaseSheetDialog.dismiss() must unregister with LocketLifecycle.",
        )

        val backupDialogFile = File(extRoot, "LocketBackupDialog.java")
        assertTrue(backupDialogFile.isFile, "Expected LocketBackupDialog.java to exist.")
        val backupDialog = backupDialogFile.readText()

        val backupOnCreate = extractJavaMethodBody(backupDialog, onCreateRegex)
        assertFalse(
            backupOnCreate?.contains("getInsetsController(") == true,
            "LocketBackupDialog must not override onCreate(...) with getInsetsController().",
        )
        assertTrue(
            backupDialog.contains("buildUi()"),
            "LocketBackupDialog must build its view hierarchy via buildUi().",
        )
        assertTrue(
            backupDialog.contains("setContentView("),
            "LocketBackupDialog must initialize its content view via setContentView(...).",
        )
        val backupExtendsBase = Regex("""\bclass\s+LocketBackupDialog\s+extends\s+LocketBaseSheetDialog\b""").containsMatchIn(backupDialog)
        val backupOnStart = extractJavaMethodBody(backupDialog, onStartRegex)
        val backupShow = extractJavaMethodBody(backupDialog, showRegex)
        assertTrue(
            backupExtendsBase ||
                (
                    backupOnStart != null &&
                        (backupOnStart.contains("getInsetsController(") || backupOnStart.contains("applyEdgeToEdgeDialogWindow(")) &&
                        backupShow != null &&
                        Regex("""\bisFinishing\(\)\s*\|\|\s*(?:[A-Za-z0-9_]+\.)?isDestroyed\(\)""").containsMatchIn(backupShow)
                    ),
            "LocketBackupDialog must extend LocketBaseSheetDialog or configure edge-to-edge onStart() & guarded show().",
        )
        val sheetComponents = File(extRoot, "LocketSheetComponents.java").readText()
        assertTrue(
            sheetComponents.contains("applyEdgeToEdgeDialogWindow") && sheetComponents.contains("getInsetsController("),
            "LocketSheetComponents.applyEdgeToEdgeDialogWindow must configure WindowInsetsController safely.",
        )

        val musicSpooferDialog = File(extRoot, "LocketMusicSpooferDialog.java").readText()
        val musicExtendsBase = Regex("""\bclass\s+LocketMusicSpooferDialog\s+extends\s+LocketBaseSheetDialog\b""").containsMatchIn(musicSpooferDialog)
        assertTrue(
            musicExtendsBase || musicSpooferDialog.contains("applyBottomSheetWindowInsets("),
            "LocketMusicSpooferDialog must extend LocketBaseSheetDialog or apply bottom-sheet window & IME insets via applyBottomSheetWindowInsets (H21).",
        )

        val optionJava = File(extRoot, "LocketPatchOption.java").readText()
        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()
        val formatTokenBody = checkNotNull(
            extractJavaMethodBody(settingsJava, Regex("""\bString\s+formatCompactOptionToken\s*\([^)]*\)\s*\{""")),
        ) { "Could not locate formatCompactOptionToken in LocketPatchesSettings.java." }
        val boolOptionConsts = Regex(
            """([A-Z0-9_]+)\(\s*"[^"]+",\s*LocketPatchFeature\.[A-Z0-9_]+,\s*"[^"]+",\s*(?:"[^"]+"|null),\s*Type\.BOOL\b""",
            RegexOption.DOT_MATCHES_ALL,
        ).findAll(optionJava).map { it.groupValues[1] }.toList()
        assertTrue(boolOptionConsts.size >= 30, "Expected >= 30 Type.BOOL options in LocketPatchOption.java.")
        for (constName in boolOptionConsts) {
            assertTrue(
                Regex("""\bcase\s+$constName\s*:""").containsMatchIn(formatTokenBody),
                "LocketPatchesSettings.formatCompactOptionToken must declare an explicit labeled case for Type.BOOL option $constName (M8).",
            )
        }
    }

    @Test
    fun `backup manager preserves spoofer, VIP friends, custom captions, and syncs live subsystems`() {
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val backupManager = File(extRoot, "LocketBackupManager.java").readText()
        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()

        val requiredBackupTokens = listOf(
            """"spoofLocationName"""",
            """"spoofLocationSubtitle"""",
            """"customCaptionsSpec"""",
            """"vipFriends"""",
            "LocketVipStore.exportVipUidsJson",
            "LocketVipStore.importVipUidsJson",
            "LocketPatchesSettings.syncAllLiveSubsystems(",
        )
        for (token in requiredBackupTokens) {
            assertTrue(
                backupManager.contains(token),
                "LocketBackupManager.java must wire $token during backup export/import.",
            )
        }

        val syncAllBody = checkNotNull(
            extractJavaMethodBody(settingsJava, Regex("""\bvoid\s+syncAllLiveSubsystems\s*\([^)]*\)\s*\{""")),
        ) { "LocketPatchesSettings.java must define syncAllLiveSubsystems(Context)." }
        val requiredSyncTokens = listOf(
            "LocketLifecycle.refreshWindowFlags()",
            "LocketCleanWidget.requestWidgetRefresh(",
            "LocketBackdropTheme.refreshMountedViews()",
            "LocketCameraProController.applyCurrentEv()",
            "LocketCameraProController.applyOpticalControls()",
            "LocketOverlayFallback.clearWeatherCache()",
            "LocketShortcutsManager.syncShortcuts(",
        )
        for (token in requiredSyncTokens) {
            assertTrue(
                syncAllBody.contains(token),
                "LocketPatchesSettings.syncAllLiveSubsystems must wire $token.",
            )
        }
    }

    private fun reflectStringConstants(holder: Class<*>): Map<String, String> =
        holder.declaredFields
            .filter { field ->
                field.type == String::class.java &&
                    Modifier.isStatic(field.modifiers) &&
                    Modifier.isFinal(field.modifiers)
            }
            .associate { field ->
                field.isAccessible = true
                field.name to checkNotNull(field.get(null) as? String) {
                    "Expected non-null String constant ${holder.simpleName}.${field.name}"
                }
            }

    private fun extractJavaMethodBody(source: String, signatureRegex: Regex): String? =
        extractAllJavaMethodBodies(source, signatureRegex).firstOrNull()

    private fun extractAllJavaMethodBodies(source: String, signatureRegex: Regex): List<String> {
        val bodies = mutableListOf<String>()
        for (match in signatureRegex.findAll(source)) {
            val body = extractBlockFromOpenBrace(source, match.range.last)
            if (body != null) bodies.add(body)
        }
        return bodies
    }

    private fun extractBlockFromOpenBrace(source: String, openBrace: Int): String? {
        var depth = 0
        var i = openBrace
        var inLineComment = false
        var inBlockComment = false
        var inString = false
        var inChar = false

        while (i < source.length) {
            val c = source[i]
            val next = if (i + 1 < source.length) source[i + 1] else '\u0000'
            when {
                inLineComment -> {
                    if (c == '\n') inLineComment = false
                }
                inBlockComment -> {
                    if (c == '*' && next == '/') {
                        inBlockComment = false
                        i++
                    }
                }
                inString -> {
                    if (c == '\\') {
                        i++
                    } else if (c == '"') {
                        inString = false
                    }
                }
                inChar -> {
                    if (c == '\\') {
                        i++
                    } else if (c == '\'') {
                        inChar = false
                    }
                }
                c == '/' && next == '/' -> {
                    inLineComment = true
                    i++
                }
                c == '/' && next == '*' -> {
                    inBlockComment = true
                    i++
                }
                c == '"' -> inString = true
                c == '\'' -> inChar = true
                c == '{' -> depth++
                c == '}' -> {
                    depth--
                    if (depth == 0) {
                        return source.substring(openBrace, i + 1)
                    }
                }
            }
            i++
        }
        return null
    }


    @Test
    fun `LocketPatchFeature distinct patchGroup count matches total Morphe patch count`() {
        val repoRoot = HbcTestFixtures.locateRepoRoot() ?: return
        val featureFile = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchFeature.java",
        )
        val src = featureFile.readText(Charsets.UTF_8)
        val matches = Regex("""(?m)^\s*([A-Z0-9_]+)\(\s*\n?\s*"([^"]+)"\s*,\s*\n?\s*"([^"]+)"""").findAll(src).toList()
        val distinctGroups = matches.map { it.groupValues[3] }.toSet()
        assertEquals(
            allPatches.size,
            distinctGroups.size,
            "Distinct patchGroup count (${distinctGroups.size}) must match Morphe patch count (${allPatches.size}).",
        )
    }

    @Test
    fun `registry generator masks string and char interiors before matching enum terminator`() {
        val repoRoot = HbcTestFixtures.locateRepoRoot() ?: return
        val buildGradle = File(repoRoot, "patches/build.gradle.kts").readText(Charsets.UTF_8)
        assertTrue(
            buildGradle.contains("blankStringAndCharInteriors(stripped)"),
            "patches/build.gradle.kts parseEnumIds must mask string/char interiors before scanning for terminator.",
        )

        fun blankStringAndCharInteriors(source: String): String {
            val out = StringBuilder(source.length)
            var i = 0
            val n = source.length
            var quote = '\u0000'
            while (i < n) {
                val c = source[i]
                if (quote == '\u0000') {
                    out.append(c)
                    if (c == '"' || c == '\'') quote = c
                    i++
                } else if (c == '\\' && i + 1 < n) {
                    val next = source[i + 1]
                    out.append(' ')
                    out.append(if (next == '\n' || next == '\r') next else ' ')
                    i += 2
                } else if (c == quote) {
                    out.append(c)
                    quote = '\u0000'
                    i++
                } else {
                    out.append(if (c == '\n' || c == '\r') c else ' ')
                    i++
                }
            }
            return out.toString()
        }

        val trickyEnum = """
            public enum DemoFeature {
                FIRST("first);\n_id", "grp"),
                SECOND("sec/*ond*/_id", "grp"),
                THIRD("third_id", "grp");

                private final String id;
                DemoFeature(String id, String g) { this.id = id; }
            }
        """.trimIndent()
        val masked = blankStringAndCharInteriors(trickyEnum)
        assertEquals(trickyEnum.length, masked.length)
        val headerMatch = Regex("""public\s+enum\s+DemoFeature\s*\{""").find(masked)!!
        val startOffset = headerMatch.range.last + 1
        val endMatch = Regex("""(?m)(?:^\s*|\)\s*);\s*$""").find(masked.substring(startOffset))!!
        val section = trickyEnum.substring(startOffset, startOffset + endMatch.range.last + 1)
        val ids = Regex("""(?m)^\s*([A-Z0-9_]+)\(\s*"([^"]+)"""").findAll(section)
            .map { it.groupValues[1] to it.groupValues[2] }.toList()
        assertEquals(
            listOf("FIRST" to "first);\\n_id", "SECOND" to "sec/*ond*/_id", "THIRD" to "third_id"),
            ids,
        )
    }
}
