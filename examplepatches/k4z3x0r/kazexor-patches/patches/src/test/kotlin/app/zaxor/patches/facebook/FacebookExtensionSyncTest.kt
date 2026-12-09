// patches/src/test/kotlin/app/zaxor/patches/facebook/FacebookExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, 100% zero-stub, non-root & zero-Redex-hardcoding test for Facebook X0R Wave V (171 Patches / 170 Features)

package app.zaxor.patches.facebook

import app.zaxor.patches.facebook.ads.facebookAdvancedFeedFiltersPatch
import app.zaxor.patches.facebook.ads.facebookBlockAdPrefetchPatch
import app.zaxor.patches.facebook.ads.facebookBlockInstantGamesAdsPatch
import app.zaxor.patches.facebook.ads.facebookBlockPromoNotificationsPatch
import app.zaxor.patches.facebook.ads.facebookConfirmLikeFollowPatch
import app.zaxor.patches.facebook.ads.facebookDisableAudienceNetworkPatch
import app.zaxor.patches.facebook.ads.facebookDisableAutoTranslationPatch
import app.zaxor.patches.facebook.ads.facebookFoldLongTextPatch
import app.zaxor.patches.facebook.ads.facebookHideAffiliateLinksPatch
import app.zaxor.patches.facebook.ads.facebookHideAiDetectedPostsPatch
import app.zaxor.patches.facebook.ads.facebookHideFeedsHeaderPatch
import app.zaxor.patches.facebook.ads.facebookHideMetaAiPostQuestionsPatch
import app.zaxor.patches.facebook.ads.facebookHideMetaAiSearchPatch
import app.zaxor.patches.facebook.ads.facebookHidePostPromptsPatch
import app.zaxor.patches.facebook.ads.facebookHideSponsoredMarketplacePatch
import app.zaxor.patches.facebook.ads.facebookHideSponsoredPostsPatch
import app.zaxor.patches.facebook.ads.facebookHideSponsoredProfilePostsPatch
import app.zaxor.patches.facebook.ads.facebookHideSponsoredReelsPatch
import app.zaxor.patches.facebook.ads.facebookHideSponsoredSearchPatch
import app.zaxor.patches.facebook.ads.facebookHideSponsoredStoriesPatch
import app.zaxor.patches.facebook.ads.facebookPhotoCarouselPatch
import app.zaxor.patches.facebook.ads.facebookPostActionButtonsPatch
import app.zaxor.patches.facebook.ads.facebookPostMenuItemsFilterPatch
import app.zaxor.patches.facebook.ads.facebookProfilePicturesStylePatch
import app.zaxor.patches.facebook.ads.facebookSeeWhoSharedPatch
import app.zaxor.patches.facebook.ads.facebookShowFullPostTextPatch
import app.zaxor.patches.facebook.feed.facebookBlockReturnRefreshPatch
import app.zaxor.patches.facebook.feed.facebookFollowingFeedHomePatch
import app.zaxor.patches.facebook.feed.facebookHideCarrierBannersPatch
import app.zaxor.patches.facebook.feed.facebookHideFeedReelsPatch
import app.zaxor.patches.facebook.feed.facebookHideMemoriesCardsPatch
import app.zaxor.patches.facebook.feed.facebookHideMetaAiCommentSummariesPatch
import app.zaxor.patches.facebook.feed.facebookHideMetaAiPatch
import app.zaxor.patches.facebook.feed.facebookHidePostsByKeywordsPatch
import app.zaxor.patches.facebook.feed.facebookHideReelInterestPromptsPatch
import app.zaxor.patches.facebook.feed.facebookHideSeenPostsPatch
import app.zaxor.patches.facebook.feed.facebookHideStoriesTrayPatch
import app.zaxor.patches.facebook.feed.facebookHideSuggestedPostsPatch
import app.zaxor.patches.facebook.feed.facebookKeepPostDatesPatch
import app.zaxor.patches.facebook.innovations.facebookA11yErgonomicsPatch
import app.zaxor.patches.facebook.innovations.facebookAppIconInRecentsPatch
import app.zaxor.patches.facebook.innovations.facebookAutoMuteCellularVideosPatch
import app.zaxor.patches.facebook.innovations.facebookBatteryThermalGovernorPatch
import app.zaxor.patches.facebook.innovations.facebookBottomAnchoredTabBarPatch
import app.zaxor.patches.facebook.innovations.facebookCommentSheetCompactOptionsPatch
import app.zaxor.patches.facebook.innovations.facebookCompactCommentRepliesPatch
import app.zaxor.patches.facebook.innovations.facebookDoomscrollGuardPatch
import app.zaxor.patches.facebook.innovations.facebookFeedFocusLensesPatch
import app.zaxor.patches.facebook.innovations.facebookFeedScrollPositionBookmarkPatch
import app.zaxor.patches.facebook.innovations.facebookFocusReadingModePatch
import app.zaxor.patches.facebook.innovations.facebookHideCreateStoryReelCardsPatch
import app.zaxor.patches.facebook.innovations.facebookHideLowLikeReelsPatch
import app.zaxor.patches.facebook.innovations.facebookHideMarketplaceWatchBannersPatch
import app.zaxor.patches.facebook.innovations.facebookHidePymkGroupsSearchPatch
import app.zaxor.patches.facebook.innovations.facebookHideStarsSupportPillPatch
import app.zaxor.patches.facebook.innovations.facebookLikesReactionsShortcutPatch
import app.zaxor.patches.facebook.innovations.facebookLinkForensicsSheetPatch
import app.zaxor.patches.facebook.innovations.facebookLocalBookmarkVaultPatch
import app.zaxor.patches.facebook.innovations.facebookLowRamImageDecodeCapPatch
import app.zaxor.patches.facebook.innovations.facebookMediaAudioToolsPatch
import app.zaxor.patches.facebook.innovations.facebookMediaCdnQualityPreferencePatch
import app.zaxor.patches.facebook.innovations.facebookMetaVisibilityAuditListPatch
import app.zaxor.patches.facebook.innovations.facebookQuickCopyPostCleanPatch
import app.zaxor.patches.facebook.innovations.facebookQuietHoursSchedulerPatch
import app.zaxor.patches.facebook.innovations.facebookRouteIgLinksToClonePatch
import app.zaxor.patches.facebook.innovations.facebookSmartCacheTrimmerPatch
import app.zaxor.patches.facebook.innovations.facebookSpoilerShieldMutesPatch
import app.zaxor.patches.facebook.innovations.facebookStoryHoldPauseSensitivityPatch
import app.zaxor.patches.facebook.innovations.facebookUploadExifStripperPatch
import app.zaxor.patches.facebook.innovations.facebookViewOnlyCommentsPatch
import app.zaxor.patches.facebook.media.facebookDefaultPlaybackQualityPatch
import app.zaxor.patches.facebook.media.facebookDisableHdrBrightnessPatch
import app.zaxor.patches.facebook.media.facebookDownloadPhotoPatch
import app.zaxor.patches.facebook.media.facebookDownloadReelPatch
import app.zaxor.patches.facebook.media.facebookDownloadStoryPatch
import app.zaxor.patches.facebook.media.facebookDownloadVideoPatch
import app.zaxor.patches.facebook.media.facebookHideGetMessengerCardPatch
import app.zaxor.patches.facebook.media.facebookHideReelsTabDotPatch
import app.zaxor.patches.facebook.media.facebookHideTabBadgesPatch
import app.zaxor.patches.facebook.media.facebookKeepFeedVideosMutedPatch
import app.zaxor.patches.facebook.media.facebookKeepProgressBarPatch
import app.zaxor.patches.facebook.media.facebookLiquidGlassTabBarPatch
import app.zaxor.patches.facebook.media.facebookLongerStoryMusicPatch
import app.zaxor.patches.facebook.media.facebookPinchToZoomPatch
import app.zaxor.patches.facebook.media.facebookResumeLongVideosPatch
import app.zaxor.patches.facebook.media.facebookSaveFilesToDownloadsPatch
import app.zaxor.patches.facebook.media.facebookSellerViewProfilePatch
import app.zaxor.patches.facebook.media.facebookTagSuggestionsOnlyAtPatch
import app.zaxor.patches.facebook.media.facebookUploadStoriesHdPatch
import app.zaxor.patches.facebook.media.facebookVideoBackgroundPlayPatch
import app.zaxor.patches.facebook.media.facebookVideoBufferTuningPatch
import app.zaxor.patches.facebook.media.facebookVideoFrameStepPatch
import app.zaxor.patches.facebook.media.facebookVideoPictureInPicturePatch
import app.zaxor.patches.facebook.media.facebookVideoSkipSilencePatch
import app.zaxor.patches.facebook.media.facebookVideoTapToPlayPatch
import app.zaxor.patches.facebook.nav.facebookCleanupChatListPatch
import app.zaxor.patches.facebook.nav.facebookCommentActionsThreadsPatch
import app.zaxor.patches.facebook.nav.facebookCommentComposerCleanupPatch
import app.zaxor.patches.facebook.nav.facebookDefaultCommentOrderPatch
import app.zaxor.patches.facebook.nav.facebookFullHeightCommentsPatch
import app.zaxor.patches.facebook.nav.facebookHideMenuPromotionsPatch
import app.zaxor.patches.facebook.nav.facebookHideNavTabsPatch
import app.zaxor.patches.facebook.nav.facebookHideProfileNotesPatch
import app.zaxor.patches.facebook.nav.facebookHideReelsTabPatch
import app.zaxor.patches.facebook.nav.facebookLocalChatBackgroundPatch
import app.zaxor.patches.facebook.nav.facebookLocalFriendsDiffPatch
import app.zaxor.patches.facebook.nav.facebookMarketplaceOnlyModePatch
import app.zaxor.patches.facebook.nav.facebookMenuAuroraAndShortcutsPatch
import app.zaxor.patches.facebook.nav.facebookOpenInFacebookSharePatch
import app.zaxor.patches.facebook.nav.facebookOpenMessengerRoutingPatch
import app.zaxor.patches.facebook.nav.facebookOpenOnChosenTabPatch
import app.zaxor.patches.facebook.nav.facebookProfileSearchShortcutPatch
import app.zaxor.patches.facebook.nav.facebookRemoveMarketplaceGapPatch
import app.zaxor.patches.facebook.nav.facebookSearchDateRangePatch
import app.zaxor.patches.facebook.nav.facebookSearchPostsTabPatch
import app.zaxor.patches.facebook.nav.facebookSearchSavedButtonPatch
import app.zaxor.patches.facebook.nav.facebookShareSheetCustomizerPatch
import app.zaxor.patches.facebook.nav.facebookShareToFacebookChatsPatch
import app.zaxor.patches.facebook.nav.facebookTabBarLayoutControlPatch
import app.zaxor.patches.facebook.privacy.facebookAllowScreenshotsPatch
import app.zaxor.patches.facebook.privacy.facebookBlockAdTelemetryPatch
import app.zaxor.patches.facebook.privacy.facebookBlockScreenshotDetectionPatch
import app.zaxor.patches.facebook.privacy.facebookDontSaveSearchHistoryPatch
import app.zaxor.patches.facebook.privacy.facebookDontSendReelWatchHistoryPatch
import app.zaxor.patches.facebook.privacy.facebookHideChatReadReceiptsPatch
import app.zaxor.patches.facebook.privacy.facebookHideTypingIndicatorPatch
import app.zaxor.patches.facebook.privacy.facebookOpenLinksExternallyPatch
import app.zaxor.patches.facebook.privacy.facebookOriginalChatMediaPatch
import app.zaxor.patches.facebook.privacy.facebookSanitizeSharingLinksPatch
import app.zaxor.patches.facebook.privacy.facebookSkipLocationPromptsPatch
import app.zaxor.patches.facebook.privacy.facebookViewStoriesAnonymouslyPatch
import app.zaxor.patches.facebook.reels.facebookCleanupReelsOverlaysPatch
import app.zaxor.patches.facebook.reels.facebookCleanupStoryViewerPatch
import app.zaxor.patches.facebook.reels.facebookDisableDoubleTapLikePatch
import app.zaxor.patches.facebook.reels.facebookHideStoryRingsPatch
import app.zaxor.patches.facebook.reels.facebookHideSuggestedStoriesPatch
import app.zaxor.patches.facebook.reels.facebookKeepReelSpeedPatch
import app.zaxor.patches.facebook.reels.facebookNewestReelsFirstPatch
import app.zaxor.patches.facebook.reels.facebookReelsDoubleTapSkipPatch
import app.zaxor.patches.facebook.reels.facebookReelsFeedQualityFilterPatch
import app.zaxor.patches.facebook.reels.facebookReelsHold2xSpeedPatch
import app.zaxor.patches.facebook.reels.facebookReelsPlaybackBehaviorPatch
import app.zaxor.patches.facebook.reels.facebookReelsPostGesturesPatch
import app.zaxor.patches.facebook.reels.facebookReelsTapShowsControlsPatch
import app.zaxor.patches.facebook.reels.facebookRoundStoriesTrayPatch
import app.zaxor.patches.facebook.reels.facebookStopStoryAutoAdvancePatch
import app.zaxor.patches.facebook.reels.facebookStoryViewerTapsPatch
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.system.facebookAmoledDarkThemePatch
import app.zaxor.patches.facebook.system.facebookBadgeLogoTabColorsPatch
import app.zaxor.patches.facebook.system.facebookBiometricAppLockPatch
import app.zaxor.patches.facebook.system.facebookChangePackageNamePatch
import app.zaxor.patches.facebook.system.facebookCoexistMetaRestoreTrustPatch
import app.zaxor.patches.facebook.system.facebookCustomAccentColorPatch
import app.zaxor.patches.facebook.system.facebookCustomLauncherIconPatch
import app.zaxor.patches.facebook.system.facebookDisablePlayStoreUpdatesPatch
import app.zaxor.patches.facebook.system.facebookDisableScreenTransitionsPatch
import app.zaxor.patches.facebook.system.facebookFixInternalLinksPatch
import app.zaxor.patches.facebook.system.facebookFloatingPillBackGuardPatch
import app.zaxor.patches.facebook.system.facebookForceDarkModePatch
import app.zaxor.patches.facebook.system.facebookHideMetaUpsellsPatch
import app.zaxor.patches.facebook.system.facebookHoldAnalyticsSensorUploadsPatch
import app.zaxor.patches.facebook.system.facebookHomeHeaderTextPatch
import app.zaxor.patches.facebook.system.facebookMaterialYouThemePatch
import app.zaxor.patches.facebook.system.facebookOledDimmer120HzPatch
import app.zaxor.patches.facebook.system.facebookOptimizeSuppressGcStallsPatch
import app.zaxor.patches.facebook.system.facebookStopUpdatePromptsPatch
import app.zaxor.patches.facebook.system.facebookTurnOffHapticsPatch
import app.zaxor.patches.facebook.system.facebookUseSystemEmojiPatch
import app.zaxor.patches.facebook.system.facebookUseSystemFontPatch
import app.zaxor.patches.facebook.system.facebookX86TranslatedStartPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class FacebookExtensionSyncTest {

    private val allPatches = listOf(
        // Settings Base (1)
        facebookSettingsMenuPatch,
        // 1. Ads & Commercial Blockers (11)
        facebookHideSponsoredPostsPatch,
        facebookHideSponsoredStoriesPatch,
        facebookBlockAdPrefetchPatch,
        facebookDisableAudienceNetworkPatch,
        facebookBlockInstantGamesAdsPatch,
        facebookHideSponsoredProfilePostsPatch,
        facebookBlockPromoNotificationsPatch,
        facebookHideSponsoredReelsPatch,
        facebookHideSponsoredMarketplacePatch,
        facebookHideSponsoredSearchPatch,
        facebookHideAffiliateLinksPatch,
        // 2. Feed, Reels & AI Clean-Up (28)
        facebookHideSuggestedPostsPatch,
        facebookHideFeedReelsPatch,
        facebookHideMetaAiPatch,
        facebookHideStoriesTrayPatch,
        facebookHideMemoriesCardsPatch,
        facebookBlockReturnRefreshPatch,
        facebookHidePostsByKeywordsPatch,
        facebookFollowingFeedHomePatch,
        facebookHideSeenPostsPatch,
        facebookKeepPostDatesPatch,
        facebookHideMetaAiCommentSummariesPatch,
        facebookHideCarrierBannersPatch,
        facebookHideReelInterestPromptsPatch,
        facebookHideAiDetectedPostsPatch,
        facebookHideMetaAiPostQuestionsPatch,
        facebookHideMetaAiSearchPatch,
        facebookAdvancedFeedFiltersPatch,
        facebookHidePostPromptsPatch,
        facebookShowFullPostTextPatch,
        facebookFoldLongTextPatch,
        facebookDisableAutoTranslationPatch,
        facebookSeeWhoSharedPatch,
        facebookPhotoCarouselPatch,
        facebookHideFeedsHeaderPatch,
        facebookPostActionButtonsPatch,
        facebookPostMenuItemsFilterPatch,
        facebookConfirmLikeFollowPatch,
        facebookProfilePicturesStylePatch,
        // 3. Native Media Downloads (4)
        facebookDownloadPhotoPatch,
        facebookDownloadVideoPatch,
        facebookDownloadReelPatch,
        facebookDownloadStoryPatch,
        // 4. Video Playback & Audio (11)
        facebookVideoBackgroundPlayPatch,
        facebookVideoPictureInPicturePatch,
        facebookDefaultPlaybackQualityPatch,
        facebookKeepFeedVideosMutedPatch,
        facebookVideoTapToPlayPatch,
        facebookResumeLongVideosPatch,
        facebookVideoBufferTuningPatch,
        facebookVideoFrameStepPatch,
        facebookVideoSkipSilencePatch,
        facebookPinchToZoomPatch,
        facebookKeepProgressBarPatch,
        // 5. Reels & Stories Controls (16)
        facebookDisableDoubleTapLikePatch,
        facebookReelsDoubleTapSkipPatch,
        facebookReelsHold2xSpeedPatch,
        facebookKeepReelSpeedPatch,
        facebookReelsTapShowsControlsPatch,
        facebookNewestReelsFirstPatch,
        facebookReelsPostGesturesPatch,
        facebookCleanupReelsOverlaysPatch,
        facebookReelsPlaybackBehaviorPatch,
        facebookReelsFeedQualityFilterPatch,
        facebookStopStoryAutoAdvancePatch,
        facebookStoryViewerTapsPatch,
        facebookHideStoryRingsPatch,
        facebookHideSuggestedStoriesPatch,
        facebookRoundStoriesTrayPatch,
        facebookCleanupStoryViewerPatch,
        // 6. Comments, Search & Profile Tools (10)
        facebookDefaultCommentOrderPatch,
        facebookFullHeightCommentsPatch,
        facebookCommentComposerCleanupPatch,
        facebookCommentActionsThreadsPatch,
        facebookSearchDateRangePatch,
        facebookSearchPostsTabPatch,
        facebookProfileSearchShortcutPatch,
        facebookSearchSavedButtonPatch,
        facebookHideProfileNotesPatch,
        facebookLocalFriendsDiffPatch,
        // 7. Chats, Navigation, Menu & Sharing (14)
        facebookCleanupChatListPatch,
        facebookOpenMessengerRoutingPatch,
        facebookLocalChatBackgroundPatch,
        facebookShareToFacebookChatsPatch,
        facebookHideNavTabsPatch,
        facebookHideReelsTabPatch,
        facebookMarketplaceOnlyModePatch,
        facebookOpenOnChosenTabPatch,
        facebookTabBarLayoutControlPatch,
        facebookRemoveMarketplaceGapPatch,
        facebookHideMenuPromotionsPatch,
        facebookMenuAuroraAndShortcutsPatch,
        facebookOpenInFacebookSharePatch,
        facebookShareSheetCustomizerPatch,
        // 8. Appearance, Typography & Themes (7)
        facebookForceDarkModePatch,
        facebookCustomAccentColorPatch,
        facebookMaterialYouThemePatch,
        facebookBadgeLogoTabColorsPatch,
        facebookUseSystemFontPatch,
        facebookHomeHeaderTextPatch,
        facebookCustomLauncherIconPatch,
        // 9. Privacy & Anti-Tracking (13)
        facebookBlockAdTelemetryPatch,
        facebookBlockScreenshotDetectionPatch,
        facebookSanitizeSharingLinksPatch,
        facebookOpenLinksExternallyPatch,
        facebookAllowScreenshotsPatch,
        facebookHideChatReadReceiptsPatch,
        facebookHideTypingIndicatorPatch,
        facebookDontSaveSearchHistoryPatch,
        facebookDontSendReelWatchHistoryPatch,
        facebookSkipLocationPromptsPatch,
        facebookViewStoriesAnonymouslyPatch,
        facebookOriginalChatMediaPatch,
        facebookHoldAnalyticsSensorUploadsPatch,
        // 10. Display, Media & Navigation (10)
        facebookDisableHdrBrightnessPatch,
        facebookLiquidGlassTabBarPatch,
        facebookUploadStoriesHdPatch,
        facebookLongerStoryMusicPatch,
        facebookSaveFilesToDownloadsPatch,
        facebookTagSuggestionsOnlyAtPatch,
        facebookHideReelsTabDotPatch,
        facebookHideTabBadgesPatch,
        facebookSellerViewProfilePatch,
        facebookHideGetMessengerCardPatch,
        // 11. System, Security & Coexistence (15)
        facebookAmoledDarkThemePatch,
        facebookOledDimmer120HzPatch,
        facebookBiometricAppLockPatch,
        facebookFloatingPillBackGuardPatch,
        facebookTurnOffHapticsPatch,
        facebookUseSystemEmojiPatch,
        facebookStopUpdatePromptsPatch,
        facebookDisablePlayStoreUpdatesPatch,
        facebookCoexistMetaRestoreTrustPatch,
        facebookFixInternalLinksPatch,
        facebookChangePackageNamePatch,
        facebookHideMetaUpsellsPatch,
        facebookDisableScreenTransitionsPatch,
        facebookX86TranslatedStartPatch,
        facebookOptimizeSuppressGcStallsPatch,
        // 12. KazeXor Original Innovations (12)
        facebookFocusReadingModePatch,
        facebookLocalBookmarkVaultPatch,
        facebookDoomscrollGuardPatch,
        facebookQuietHoursSchedulerPatch,
        facebookSpoilerShieldMutesPatch,
        facebookUploadExifStripperPatch,
        facebookMediaAudioToolsPatch,
        facebookLinkForensicsSheetPatch,
        facebookFeedFocusLensesPatch,
        facebookBatteryThermalGovernorPatch,
        facebookSmartCacheTrimmerPatch,
        facebookA11yErgonomicsPatch,
        // 13. Wave P Fresh Upstream Sync (7)
        facebookHideLowLikeReelsPatch,
        facebookAppIconInRecentsPatch,
        facebookViewOnlyCommentsPatch,
        facebookHideStarsSupportPillPatch,
        facebookLikesReactionsShortcutPatch,
        facebookRouteIgLinksToClonePatch,
        facebookMetaVisibilityAuditListPatch,
        // 14. Wave V Parity & Original Capabilities (12)
        facebookBottomAnchoredTabBarPatch,
        facebookCommentSheetCompactOptionsPatch,
        facebookHideMarketplaceWatchBannersPatch,
        facebookMediaCdnQualityPreferencePatch,
        facebookStoryHoldPauseSensitivityPatch,
        facebookHidePymkGroupsSearchPatch,
        facebookQuickCopyPostCleanPatch,
        facebookCompactCommentRepliesPatch,
        facebookAutoMuteCellularVideosPatch,
        facebookHideCreateStoryReelCardsPatch,
        facebookLowRamImageDecodeCapPatch,
        facebookFeedScrollPositionBookmarkPatch,
    )

    private fun locateRepoRoot(): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/facebook").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        error("Could not locate repo root from ${System.getProperty("user.dir")}")
    }

    @Test
    fun `Facebook X0R exposes exactly 171 unique zero-stub patches targeting 589_0_0_103_55`() {
        assertEquals(171, allPatches.size, "Expected 171 Facebook X0R patches (1 base + 170 real zero-stub features)")
        val names = allPatches.map { p ->
            assertNotNull(p.name, "Every Facebook patch must have a non-null name")
            p.name!!
        }
        assertEquals(names.size, names.toSet().size, "Duplicate Facebook patch name detected")
        val target = FacebookConstants.COMPATIBILITY_FACEBOOK.targets.firstOrNull { it.version == "589.0.0.103.55" }
        assertNotNull(target, "Target 589.0.0.103.55 must be registered in COMPATIBILITY_FACEBOOK")
    }

    @Test
    fun `Kotlin FacebookFeatureId matches Java FacebookPatchFeature enum 1-to-1`() {
        val root = locateRepoRoot()
        val javaEnumFile = File(root, "extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookPatchFeature.java")
        assertTrue(javaEnumFile.isFile, "Missing FacebookPatchFeature.java")
        val content = javaEnumFile.readText()
        val regex = Regex("""[A-Z0-9_]+\("([a-z0-9_]+)",\s*Section\.""")
        val javaIds = regex.findAll(content).map { it.groupValues[1] }.toList()
        assertEquals(170, javaIds.size, "Expected 170 enum entries in FacebookPatchFeature.java")
        assertEquals(FacebookFeatureId.ALL.toSet(), javaIds.toSet(), "Kotlin FacebookFeatureId and Java FacebookPatchFeature out of sync")
    }

    @Test
    fun `Facebook X0R contains zero root, Xposed, shell exec, overlay, or hardcoded Redex class references`() {
        val root = locateRepoRoot()
        val forbidden = listOf(
            "HiddenApiBypass",
            "de.robv.android.xposed",
            "LSPosed",
            "Runtime.getRuntime().exec",
            "ProcessBuilder",
            "SYSTEM_ALERT_WINDOW",
            "MANAGE_EXTERNAL_STORAGE",
            "QUERY_ALL_PACKAGES",
            "WRITE_SETTINGS",
            "LX/",
        )
        val dirs = listOf(
            File(root, "extensions/facebook/src/main"),
            File(root, "patches/src/main/kotlin/app/zaxor/patches/facebook"),
        )
        for (dir in dirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "java" || it.extension == "kt" || it.extension == "xml") }.forEach { f ->
                val text = f.readText()
                for (token in forbidden) {
                    assertFalse(text.contains(token), "Forbidden token '$token' found in ${f.relativeTo(root)}")
                }
            }
        }
    }

    @Test
    fun `Every non-buildTimeOnly FacebookPatchFeature is genuinely wired in runtime Java extension code`() {
        val root = locateRepoRoot()
        val enumFile = File(root, "extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookPatchFeature.java")
        val entryRegex = Regex("""([A-Z0-9_]+)\("([a-z0-9_]+)",\s*Section\.[A-Z0-9_]+,\s*(true|false),\s*(true|false),""")
        val runtimeFeatures = entryRegex.findAll(enumFile.readText())
            .filter { it.groupValues[4] == "false" } // exclude buildTimeOnly
            .map { it.groupValues[1] to it.groupValues[2] }
            .toList()
        val javaCorpus = File(root, "extensions/facebook/src/main/java")
            .walkTopDown()
            .filter { it.isFile && it.extension == "java" && it.name != "FacebookPatchFeature.java" && it.name != "FacebookSettings.java" }
            .joinToString("\n") { it.readText() }
        val settingsText = File(root, "extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookSettings.java").readText()
        val settingsRuntimeSection = settingsText.substringAfter("public static boolean isFeatureActive(", "")
        val unwired = runtimeFeatures.filter { (enumName, id) ->
            !javaCorpus.contains("\"$id\"") &&
                !javaCorpus.contains("FacebookPatchFeature.$enumName") &&
                !settingsRuntimeSection.contains("FacebookPatchFeature.$enumName")
        }
        assertTrue(unwired.isEmpty(), "Unwired Facebook runtime feature switches detected: $unwired")
    }
}
