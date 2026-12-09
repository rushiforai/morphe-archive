// patches/src/test/kotlin/app/zaxor/patches/instagram/InstagramExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Strict 80-patch contract, 1:1 sync & non-root hygiene tests for Instagram X0R

package app.zaxor.patches.instagram

import app.morphe.patcher.patch.Patch
import app.zaxor.patches.instagram.ads.*
import app.zaxor.patches.instagram.appearance.*
import app.zaxor.patches.instagram.dm.*
import app.zaxor.patches.instagram.feed.*
import app.zaxor.patches.instagram.media.*
import app.zaxor.patches.instagram.privacy.*
import app.zaxor.patches.instagram.reels.*
import app.zaxor.patches.instagram.settings.*
import app.zaxor.patches.instagram.setup.*
import app.zaxor.patches.instagram.shared.InstagramConstants
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.stories.*
import app.zaxor.patches.instagram.tracking.*
import app.zaxor.patches.instagram.wavev.*
import java.io.File
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class InstagramExtensionSyncTest {

    private val allInstagramPatches: List<Patch> = listOf(
        // 1. Setup & Coexistence (8)
        installBesideMetaAppsPatch,
        restoreTrustPatch,
        removeBuildExpiredPopupPatch,
        disablePlayAutoUpdatesPatch,
        cloneInstagramPatch,
        gmscoreSupportPatch,
        customAppNamePatch,
        translatedStartX86Patch,
        // 2. Settings & Power Tools (5)
        instagramSettingsMenuPatch,
        unlockDeveloperOptionsPatch,
        mobileConfigOverrideEnginePatch,
        clearMediaCacheToolPatch,
        offlineUsageInsightsPatch,
        // 3. Privacy & Ghost Mode (16)
        ghostStoriesPatch,
        ghostLivePatch,
        ghostDmSeenPatch,
        markReadAfterReplyPatch,
        ghostTypingPatch,
        ghostOnlineStatusPatch,
        ghostInstantsPatch,
        ghostDmVisualMediaPatch,
        ghostFeedHistoryPatch,
        blockScreenshotDetectionPatch,
        allowScreenshotsPatch,
        sanitizeShareLinksPatch,
        customSharingDomainPatch,
        openLinksExternallyPatch,
        appBiometricLockPatch,
        appProxyRouterPatch,
        confirmBeforeFollowPatch,
        dontSaveRecentSearchesPatch,
        hideGalleryLocationsPatch,
        ghostBlendVisitsPatch,
        // 4. Ads & Meta AI (10)
        hideFeedAdsPatch,
        hideReelsStoriesAdsPatch,
        hideSuggestedPostsPatch,
        hidePaidPartnershipsPatch,
        hideMetaAiPatch,
        hideAiLabeledContentPatch,
        hideMadeWithEditsPatch,
        hideAdDataRemindersPatch,
        hideShoppingAndPromosPatch,
        hideNotificationPromptsPatch,
        // 5. Feed & Distraction-Free (8)
        limitFeedToFollowingPatch,
        hideHomeFeedPatch,
        hideReelsInFeedPatch,
        hideExploreGridPatch,
        hideStoriesTrayPatch,
        hideSuggestedStoriesPatch,
        hideCommentsEverywherePatch,
        hideLikeCountsPatch,
        disableDoubleTapLikePatch,
        confirmBeforeLikePatch,
        stopSwipeToCreatePatch,
        hideProfileSuggestedAccountsPatch,
        skipCollectionsTrayPatch,
        keepHomeScrollPlacePatch,
        // 6. Reels Controls (7)
        disableReelsCompletelyPatch,
        disableEndlessReelsScrollPatch,
        keepScreenOnVideoPatch,
        consciousScrollGatePatch,
        stopVideoLoopingPatch,
        disableVideoAutoplayPatch,
        startMediaWithSoundPatch,
        // 7. Stories Controls (4)
        disableStorySwipeUpPatch,
        storyMentionIndicatorPatch,
        disableHighlightsPatch,
        stopStoryAutoAdvancePatch,
        keepStoriesPlayingOnZoomPatch,
        // 8. Direct Messages (7)
        keepDmScrollPositionPatch,
        hideNotesTrayPatch,
        disableDisappearingSwipePatch,
        makeEphemeralPermanentPatch,
        hideDmSuggestedAccountsPatch,
        chatOnlyModePatch,
        confirmBeforeCallPatch,
        // 9. Media, Instants & Creation (9)
        downloadMediaHdPatch,
        saveProfilePicturePatch,
        saveInstantsMediaPatch,
        externalDownloaderHandoffPatch,
        fullResolutionUploadsPatch,
        preservePostCaptionPatch,
        passiveFollowerTrackerPatch,
        downloadDmVoiceAndMediaPatch,
        stripUploadExifGpsPatch,
        preferVp9OverAv1Patch,
        // 10. Appearance & Display (11)
        amoledPureBlackPatch,
        accentColorStudioPatch,
        liquidGlassTabBarPatch,
        customizeNavTabsPatch,
        forceSdrDisplayPatch,
        screenRefreshRatePatch,
        amoledNightDimmerPatch,
        customHomeHeaderPatch,
        hideInstagramPopupsPatch,
        hideProfileThreadsButtonPatch,
        allowLandscapeSplitScreenPatch,
        showFollowsYouBadgePatch,
        videoTextureGlassPatch,
        removeBottomSpacePatch,
        // 11. Telemetry & System (8)
        blockTelemetryTrackersPatch,
        blockCrashDiagnosticsPatch,
        forceNotificationGroupingPatch,
        stopBackgroundWakeupsPatch,
        hideClutterUfiButtonsPatch,
        disableHapticsPatch,
        doubleBackExitPatch,
        fixNotificationRegistrationCrashPatch,
        // 12. Wave M Superset Expansion (20)
        hideInstantsPatch,
        inboxTabsPatch,
        splitNotesRowPatch,
        hideKindnessReminderPatch,
        hidePlusUpsellPatch,
        skipSetupPopupsPatch,
        loopStoryPatch,
        smoothStoryOpenPatch,
        showStoryExactTimePatch,
        pinchZoomReelsPatch,
        keepReelsTopBarPatch,
        hideReelFastPlayLabelPatch,
        hideActivityBubblesPatch,
        hideProfileNotesPatch,
        stopTabSwipingPatch,
        openCommentsNoKeyboardPatch,
        keepHomeTopBarPatch,
        backLeavesHomePatch,
        hideFeedAudioIconPatch,
        hideCommentEmojiRowPatch,
        // 13. Wave O Direct Messages & Privacy Superset (15)
        chatBubblesPatch,
        callBlockerPatch,
        copyChatButtonLinksPatch,
        blockGhostActionsPatch,
        glassChatAndWallpaperPatch,
        centerChatHeaderPatch,
        chatHistoryToolsPatch,
        perChatLockAndVaultPatch,
        swipeChatReelsPatch,
        previewChatsPatch,
        customizeChatComposerPatch,
        hideInboxSearchAndComposePatch,
        markViewOnceMediaPatch,
        sendKeyboardGifsPatch,
        manualReadAndInboxToolsPatch,
        // 14. Wave O Feed, Explore & Comments Superset (25)
        startHomeOnFollowingPatch,
        feedVideoSeekBarPatch,
        startFeedVideosWithSoundPatch,
        tapFeedVideoToPausePatch,
        holdFeedVideo2xPatch,
        watchAgainInFeedPatch,
        homeReelsBelowNamePatch,
        feedAutoScrollPatch,
        longPressZoomPatch,
        carouselArrowsPatch,
        expandCaptionsPatch,
        hideCaptionsPatch,
        showPostExactTimePatch,
        roundedPostCornersPatch,
        askBeforeRefreshPatch,
        hideBlockedPostsNowPatch,
        hideFeedFollowButtonPatch,
        hideHeaderSubtitleLinePatch,
        granularUfiButtonHiderPatch,
        exploreAndSearchToolsPatch,
        copyAndSaveCommentsPatch,
        autoTranslateCommentsPatch,
        hideCommentGifsAndClutterPatch,
        disableCommentTapReplyPatch,
        commentMediaZoomAndBackPatch,
        // 15. Wave O Reels Superset (17)
        cleanUpReelsPatch,
        reelSeekBarAlwaysPatch,
        doubleTapSkipReelsPatch,
        reelTapAndVolumePatch,
        keepReelSpeedPatch,
        keepReelsAutoScrollPatch,
        controlReelAboveCommentsPatch,
        showReelExactTimePatch,
        filterByCaptionWordsPatch,
        filterReelsByMetricsPatch,
        hideLiveReelsPatch,
        hideReelsSuggestionsPatch,
        hideSeenReelsPatch,
        openReelLinksDirectlyPatch,
        keepTabBarOnReelNavPatch,
        reelScreenSleepOnPausePatch,
        pauseReelsWatchHistoryPatch,
        // 16. Wave O Stories Superset (9)
        storySeekBarPatch,
        storyPlaybackSpeedPatch,
        storiesPriorityPatch,
        filterStoriesByCategoryPatch,
        customizeStoryRingsAndBarPatch,
        hideStoryFollowAndReplyBoxPatch,
        savedPostsStoryRingsPatch,
        iosSharedPostStoryCardPatch,
        archiveOwnStoryViewersPatch,
        // 17. Wave O Media, Playback & Profile Superset (16)
        backgroundPlayAndPipPatch,
        defaultPlaybackQualityPatch,
        mediaDataSaverPatch,
        resumeLongVideosPatch,
        uploadFullQualityVideoPatch,
        keepHdrUploadsPatch,
        fullResPhotoLoaderPatch,
        profileViewerAndCopyToolsPatch,
        profileGridJumpToDatePatch,
        profilePostsAsListPatch,
        sortProfileReelsPatch,
        savedTabAndFastScrollPatch,
        hideProfileClutterPatch,
        sentFollowRequestsTrackerPatch,
        searchBlockedAccountsPatch,
        activitySelectAllPatch,
        // 18. Wave O Appearance, Meta AI & System Superset (16)
        fullScreenImmersiveBarsPatch,
        tabBarLayoutSwitcherPatch,
        customAppFontPatch,
        customEmojiStylePatch,
        forcePhoneLayoutPatch,
        hideInstagramSettingsRowsPatch,
        hideShareSheetGroupsAndClutterPatch,
        hiddenHomeBackExitPatch,
        stopOsBackgroundWakeupsPatch,
        autoPruneMediaCachePatch,
        spoofLocationPatch,
        hideAppRatingPromptPatch,
        stripUnusedPermissionsPatch,
        optionalArSlimmerPatch,
        hideMetaAiExpandedPatch,
        recommendedMcPresetsPatch,
        // 19. Wave O Original Innovations (14)
        accountWorkspacesPatch,
        feedTypeFilterPillsPatch,
        scheduledFocusRulesPatch,
        oledHudGuardPatch,
        carouselGridAndBatchSavePatch,
        reelsGestureStudioPatch,
        accessibilityAltTextReaderPatch,
        offlineBookmarkVaultPatch,
        ownStoryLikeHistoryPatch,
        dmQuickTemplatesPatch,
        storageBreakdownCleanerPatch,
        thermalBatteryMediaGuardPatch,
        captionLinkExtractorPatch,
        hookHealthTelemetryLocalPatch,
        // 20. Wave P Fresh Upstream Sync & Ergonomics (8)
        reelsNoLongPressMenuPatch,
        reelsStartOnFollowingPatch,
        reelsDontSuggestAccountPatch,
        videoEndedReplayButtonPatch,
        searchDateFilterButtonPatch,
        hideRecentStoriesInSearchPatch,
        reelAccentCaptionTintPatch,
        saveDmChatMediaGuardPatch,
        // 21. Wave T Mega-Expansion (+52: Piko + HushGram + 457 Surface Blockers + Flagship Innovations)
        runWithoutPlayServicesPatch,
        directShareShortcutLimitPatch,
        hideChatCallButtonsPatch,
        saveDeletedDmMessagesPatch,
        hideHiddenRequestsRowPatch,
        hiddenChatsVaultPatch,
        chatMediaWalkPatch,
        preserveUnknownFriendshipStatePatch,
        dmChatThemeOverridePatch,
        sanitizeIncomingIntentsPatch,
        resumeReelsAfterScrollingPatch,
        swipeSavedReelsPatch,
        findReelOriginPatch,
        hideReelAuthorCommentsPatch,
        hideReelsCommentBarPatch,
        hideReelsSaveButtonPatch,
        hideLikeButtonsPatch,
        blurReelBarsPatch,
        swipeLeftReelProfilePatch,
        storyButtonsRoomPatch,
        customStoryTimestampFormatPatch,
        hideFriendMapPatch,
        hideSchoolsPromptsPatch,
        blockAiStudioCharactersPatch,
        blockGenAiPromptsPatch,
        hideThreadsCrosspostsPatch,
        hideBoostPromoteUpsellsPatch,
        blockLeadGenAdFormsPatch,
        hideFanclubSubscriptionUpsellsPatch,
        hideCarrierZeroRatingBannersPatch,
        hideAvatarPromptsPatch,
        disableDiscoverPeoplePatch,
        ambientLightFeedGlowPatch,
        customLikeAnimationPatch,
        saveInPostMenuPatch,
        customizeThreeDotMenuPatch,
        exploreNoPersonalizationPatch,
        showAllRecentSearchesPatch,
        reelsInterestQuickControlsPatch,
        exactLastActiveIndicatorPatch,
        disableCommentDmDoubleTapPatch,
        uploadVideo60fpsBitratePatch,
        reelsAudioOnlyFocusPatch,
        dailyReelsTimeBudgetPatch,
        mediaMetadataInspectorPatch,
        dmPhishingLinkShieldPatch,
        dmSecretLeakGuardPatch,
        commentKeywordMuteFilterPatch,
        dyslexiaReaderCaptionsPatch,
        savedCollectionsExporterPatch,
        grayscaleBedtimeFilterPatch,
        quickProfilePresetsEnginePatch,
        // 22. Wave V Unique Reclamation Additions (+2 -> 302 Total)
        hideProfileFollowerCountsPatch,
        hideReelsFollowButtonPatch,
    )

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (File(dir, "extensions/instagram").isDirectory) return dir
            dir = dir.parentFile ?: return dir
        }
        return File(System.getProperty("user.dir")).canonicalFile
    }

    @Test
    fun `patch catalog has exactly 302 unique valid Instagram patches with verified Meta certs`() {
        assertEquals(302, allInstagramPatches.size)
        val names = LinkedHashSet<String>()
        for (p in allInstagramPatches) {
            val name = p.name
            assertNotNull(name, "Every exported Instagram patch must have a non-null name")
            assertTrue(name.isNotBlank(), "Patch name must be non-blank")
            assertTrue(names.add(name), "Duplicate Instagram patch name: $name")
            assertFalse(p.description.isNullOrBlank(), "Blank description for $name")

            val compat = p.compatibility?.singleOrNull()
            assertNotNull(compat, "Patch $name missing Compatibility")
            assertEquals(InstagramConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                InstagramConstants.IG_CERT_SHA256_ROTATED in (compat.signatures ?: emptySet()),
                "Patch $name missing rotated Meta certificate SHA-256",
            )
            assertTrue(
                InstagramConstants.IG_CERT_SHA256_LEGACY in (compat.signatures ?: emptySet()),
                "Patch $name missing legacy Instagram certificate SHA-256",
            )
        }
    }

    @Test
    fun `InstagramFeatureId stays strictly 1 to 1 synced with Java InstagramPatchFeature`() {
        val kotlinIds = InstagramFeatureId::class.java.declaredFields
            .filter { Modifier.isStatic(it.modifiers) && it.type == String::class.java }
            .map {
                it.isAccessible = true
                it.get(null) as String
            }
            .toSet()
        assertEquals(301, kotlinIds.size)

        val javaEnumFile = File(
            repoRoot(),
            "extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPatchFeature.java",
        )
        assertTrue(javaEnumFile.isFile, "Missing InstagramPatchFeature.java at ${javaEnumFile.absolutePath}")
        val enumText = javaEnumFile.readText()
        val javaIds = Regex("""\b[A-Z0-9_]+\(\s*"([a-z0-9_]+)",""")
            .findAll(enumText)
            .map { it.groupValues[1] }
            .toSet()

        assertEquals(kotlinIds, javaIds, "Mismatch between Kotlin InstagramFeatureId and Java InstagramPatchFeature")
    }

    @Test
    fun `required Java extension classes and static DEX bridges exist`() {
        val extDir = File(repoRoot(), "extensions/instagram/src/main/java/app/zaxor/extension/instagram")
        val requiredFiles = listOf(
            "InstagramI18n.java",
            "InstagramLogger.java",
            "InstagramPatchFeature.java",
            "InstagramSettings.java",
            "InstagramSignature.java",
            "InstagramNetworkAndFeedHelpers.java",
            "InstagramPrivacyAndDmHelpers.java",
            "InstagramMediaAndCreationHelpers.java",
            "InstagramAppearanceAndSystemHelpers.java",
            "InstagramInteractionGuards.java",
            "InstagramSupersetHooks.java",
            "InstagramWaveODmProfileHelpers.java",
            "InstagramWaveOFeedCommentsHelpers.java",
            "InstagramWaveOPlaybackStoriesHelpers.java",
            "InstagramWaveOSystemInnovationsHelpers.java",
            "InstagramWaveTSupersetHelpers.java",
            "InstagramWaveTInnovationsHelpers.java",
            "InstagramWaveVHelpers.java",
            "InstagramRuntime.java",
            "InstagramSettingsActivity.java",
            "InstagramSettingsDialog.java",
        )
        for (name in requiredFiles) {
            assertTrue(File(extDir, name).isFile, "Missing extension file: $name")
        }
        val runtimeText = File(extDir, "InstagramRuntime.java").readText()
        assertTrue("tryInstantiateExtensionActivity(" in runtimeText)
        assertTrue("onApplicationCreate(" in runtimeText)
        assertTrue("enforceAppLockOverlay(" in runtimeText)
        assertTrue("syncProxySelector(" in runtimeText)
        val mediaText = File(extDir, "InstagramMediaAndCreationHelpers.java").readText()
        assertTrue("isDeveloperOptionsUnlocked(" in mediaText)
        assertTrue("saveDirectVoice(" in mediaText)
        assertTrue("offerDirectSave(" in mediaText)
        val sigText = File(extDir, "InstagramSignature.java").readText()
        assertTrue("isOwnCertificate(" in sigText)
        assertTrue("areBothOwnCertificate(" in sigText)
        assertTrue("getOriginalVersionCode(" in sigText)
    }

    @Test
    fun `static non-root hygiene and zero hardcoded LX class pins across Instagram module`() {
        val forbiddenRootTokens = listOf(
            "su -c",
            "/system/bin/su",
            "/sbin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder",
            "de.robv.android",
            "lsposed",
            "magisk",
            "kernelsu",
            "HiddenApiBypass",
            "SYSTEM_ALERT_WINDOW",
            "WRITE_SETTINGS",
            "QUERY_ALL_PACKAGES",
            "MANAGE_EXTERNAL_STORAGE",
        )
        val hardcodedLxRegex = Regex("""LX/[A-Za-z0-9_]+;""")
        val hardcodedResHexRegex = Regex("""0x7f[0-9a-fA-F]{6}""")

        val dirsToScan = listOf(
            File(repoRoot(), "extensions/instagram/src/main/java"),
            File(repoRoot(), "patches/src/main/kotlin/app/zaxor/patches/instagram"),
        )
        for (dir in dirsToScan) {
            assertTrue(dir.isDirectory, "Missing source dir: ${dir.absolutePath}")
            dir.walkTopDown().filter { it.isFile && (it.extension == "java" || it.extension == "kt") }.forEach { f ->
                val text = f.readText()
                val lower = text.lowercase()
                for (tok in forbiddenRootTokens) {
                    assertFalse(
                        tok.lowercase() in lower,
                        "Forbidden root/hooking token '$tok' found in ${f.name}",
                    )
                }
                assertFalse(
                    hardcodedLxRegex.containsMatchIn(text),
                    "Hardcoded obfuscated LX/* class pin found in ${f.name}",
                )
                assertFalse(
                    hardcodedResHexRegex.containsMatchIn(text),
                    "Hardcoded 0x7f resource hex ID found in ${f.name}",
                )
            }
        }
    }

    @Test
    fun `Every non-buildTimeOnly InstagramPatchFeature is genuinely wired in runtime Java extension code`() {
        val extDir = File(repoRoot(), "extensions/instagram/src/main/java/app/zaxor/extension/instagram")
        val enumText = File(extDir, "InstagramPatchFeature.java").readText()
        val entryRegex = Regex("""([A-Z0-9_]+)\(\s*"([a-z0-9_]+)",\s*"[^"]+",\s*(true|false),\s*Section\.[A-Z0-9_]+,\s*(true|false),""")
        val runtimeFeatures = entryRegex.findAll(enumText)
            .map { it.groupValues[1] to it.groupValues[2] }
            .toList()
        assertTrue(runtimeFeatures.size >= 200, "Expected >=200 non-buildTimeOnly Instagram features, parsed ${runtimeFeatures.size}")
        val javaCorpus = extDir.walkTopDown()
            .filter { it.isFile && it.extension == "java" && it.name != "InstagramPatchFeature.java" && it.name != "InstagramSettings.java" }
            .joinToString("\n") { it.readText() }
        val settingsText = File(extDir, "InstagramSettings.java").readText()
        val settingsRuntime = settingsText.substringAfter("public static boolean isActive(", "")
        val unwired = runtimeFeatures.filter { (enumName, id) ->
            !javaCorpus.contains("\"$id\"") &&
                !javaCorpus.contains("InstagramPatchFeature.$enumName") &&
                !settingsRuntime.contains("InstagramPatchFeature.$enumName")
        }
        assertTrue(unwired.isEmpty(), "Unwired Instagram runtime feature switches detected: $unwired")
    }

    @Test
    fun `Every Wave T feature helper is genuinely invoked from production runtime or Kotlin bytecode hooks`() {
        val extDir = File(repoRoot(), "extensions/instagram/src/main/java/app/zaxor/extension/instagram")
        val ktDir = File(repoRoot(), "patches/src/main/kotlin/app/zaxor/patches/instagram")
        val prodNonWaveTJava = extDir.walkTopDown()
            .filter {
                it.isFile && it.extension == "java" &&
                    it.name != "InstagramWaveTSupersetHelpers.java" &&
                    it.name != "InstagramWaveTInnovationsHelpers.java"
            }
            .joinToString("\n") { it.readText() }
        val prodKotlin = ktDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .joinToString("\n") { it.readText() }
        val prodCallers = prodNonWaveTJava + "\n" + prodKotlin

        // Every Wave T helper entrypoint must have at least one live non-test production caller
        val requiredLiveEntrypoints = listOf(
            "getImmutableFirebaseBroadcast",
            "getDynamicShortcutLimit",
            "shouldHideChatCallButtons",
            "archiveIncomingDmMessage",
            "observeDmUnsendNetworkPath",
            "getSavedDeletedMessagesSummary",
            "clearSavedDeletedMessages",
            "shouldHideHiddenRequestsRow",
            "isThreadHiddenInVault",
            "toggleHiddenChatThread",
            "recordChatMediaItem",
            "getChatMediaPlaylist",
            "clearChatMediaPlaylists",
            "mergeFriendshipStatus",
            "applyWaveTActivityDecor",
            "sanitizeIncomingIntent",
            "sanitizeRawIntent",
            "onIgdsBannerSetBody",
            "onReelScrollOut",
            "getResumeReelPositionMs",
            "shouldKeepSavedReelsSequential",
            "rememberOriginReel",
            "consumePendingOriginReel",
            "shouldHideReelAuthorCommentOverlay",
            "shouldHideReelsSaveButton",
            "shouldHideLikeButtons",
            "shouldRestoreReelSwipeLeftProfile",
            "formatCustomStoryTimestamp",
            "shouldBlockWaveTNetworkPath",
            "shouldDropWaveTFeedUnitKey",
            "shouldDropWaveTQuickPromotion",
            "applyAmbientBackdrop",
            "resolveCustomLikeAnimationMode",
            "shouldShowSaveInPostMenu",
            "shouldKeepOverflowMenuOption",
            "getOverflowOptionPriority",
            "expandRecentSearchLimit",
            "markReelTopicNotInterested",
            "isMutedReelTopicOrAuthor",
            "formatExactActiveStatus",
            "shouldBlockSecondaryDoubleTap",
            "preserveHighFpsClipMetadata",
            "shouldUseAudioOnlyBandwidthMode",
            "selectAudioOnlyVideoCapBitrate",
            "isDailyReelsBudgetExceeded",
            "onActivityResumed",
            "onActivityPaused",
            "captureMediaTechSpecs",
            "getRedactedMediaSpecsSummary",
            "inspectAndGuardIntent",
            "inspectLinkSafety",
            "detectSensitiveOutboundSecret",
            "shouldMuteTextByRules",
            "onSavedCollectionAddMedia",
            "exportSavedCollectionsMarkdown",
            "applyNamedX0rProfile",
            "rollbackNamedX0rProfile",
            "applyProfileFollowerCountsVisibility",
            "shouldHideProfileFollowerCounts",
            "shouldHideReelsFollowButton",
        )
        val missingCallers = requiredLiveEntrypoints.filter { fn ->
            !prodCallers.contains(".$fn(") && !prodCallers.contains("->$fn(")
        }
        assertTrue(missingCallers.isEmpty(), "Dead Wave T helpers with zero production callers: $missingCallers")
    }
}
