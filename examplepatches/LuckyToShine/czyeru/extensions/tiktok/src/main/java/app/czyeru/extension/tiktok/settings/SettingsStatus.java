/*
 * Forked from:
 * https://github.com/ReVanced/revanced-patches/blob/377d4e15016296b45d809697f7f69bce74badd3a/extensions/tiktok/src/main/java/app/revanced/extension/tiktok/settings/SettingsStatus.java
 */

package app.czyeru.extension.tiktok.settings;

public class SettingsStatus {
    public static boolean feedFilterEnabled = false;
    public static boolean hideAiContentEnabled = false;
    public static boolean hideFypSlopEnabled = false;
    public static boolean feedNavigationEnabled = false;
    public static boolean commentTranslationEnabled = false;
    public static boolean hideCommentQuickReactionsEnabled = false;
    public static boolean hideFeedFollowButtonEnabled = false;
    public static boolean hideFeedSaveButtonEnabled = false;
    public static boolean hideFeedLiveButtonEnabled = false;
    public static boolean hideFeedSearchButtonEnabled = false;
    public static boolean hideSuggestedAccountsEnabled = false;
    public static boolean copyCommentsWithoutUsernameEnabled = false;
    public static boolean downloadEnabled = false;
    public static boolean simSpoofEnabled = false;
    public static boolean captchaPopupSuppressionEnabled = false;
    public static boolean promotionalBannersEnabled = false;
    public static boolean longPressSpeedLockEnabled = false;
    public static boolean disableLongPressQuickShareEnabled = false;
    public static boolean disableLongPressRepostEnabled = false;
    public static boolean nonPersonalizedSearchEnabled = false;
    public static boolean liveSearchEnabled = false;
    public static boolean seekbarThumbnailEnabled = false;
    public static boolean stopVideoLoopingEnabled = false;
    public static boolean resumeVideoAfterScrollEnabled = false;
    public static boolean externalBrowserEnabled = false;
    public static boolean alwaysShowPublishDateEnabled = false;
    public static boolean foldableSplitViewEnabled = false;
    public static boolean commentSortControlsEnabled = false;
    public static boolean diagnosticsEnabled = false;
    public static boolean shareSheetEnabled = false;
    public static boolean autoScrollEnabled = false;
    public static boolean favoritePlaylistGridEnabled = false;
    public static boolean favoritePlaylistSearchEnabled = false;
    public static boolean likedVideosSearchEnabled = false;
    public static boolean likedVideosServerSearchEnabled = false;
    public static boolean chooseCollectionSearchEnabled = false;
    public static boolean collectionCardCountEnabled = false;
    public static boolean collectionCoversEnabled = false;
    public static boolean defaultCollectionEnabled = false;
    public static boolean downloadCollectionEnabled = false;
    public static boolean removeUnavailableEnabled = false;
    public static boolean favoritesSearchEnabled = false;
    public static boolean favoritesLibraryEnabled = false;
    public static boolean collectionTotalsEnabled = false;
    public static boolean alreadySavedEnabled = false;
    public static boolean exportFavoritesEnabled = false;
    public static boolean exportCollectionEnabled = false;
    public static boolean findDuplicatesEnabled = false;
    public static boolean collectionVideoSortEnabled = false;
    public static boolean randomCollectionVideoEnabled = false;
    public static boolean pinCollectionsEnabled = false;
    public static boolean quickSaveTenEnabled = false;
    public static boolean keepCollectionsLoadedEnabled = false;
    public static boolean collectionSortEnabled = false;
    public static boolean collectionVideosSearchEnabled = false;
    public static boolean inboxActivitySearchEnabled = false;
    public static boolean favoritesRetryEnabled = false;
    public static boolean keepFavoritesTabEnabled = false;
    public static boolean exactCountsEnabled = false;
    public static boolean expandActivityListEnabled = false;
    public static boolean copyIdsEnabled = false;
    public static boolean blockAuthorEnabled = false;
    public static boolean notInterestedEnabled = false;
    public static boolean commentToolsEnabled = false;
    public static boolean doubleTapEnabled = false;

    // Patched load() marks the features included in this APK. Run it before
    // any feature reads these flags, including feed hooks reached at startup.
    static {
        load();
    }

    public static void enableFeedFilter() {
        feedFilterEnabled = true;
    }

    public static void enableHideAiContent() {
        hideAiContentEnabled = true;
    }

    public static void enableHideFypSlop() {
        hideFypSlopEnabled = true;
    }

    public static void enableFeedNavigation() {
        feedNavigationEnabled = true;
    }

    public static void enableCommentTranslation() {
        commentTranslationEnabled = true;
    }

    public static void enableHideCommentQuickReactions() {
        hideCommentQuickReactionsEnabled = true;
    }

    public static void enableHideFeedFollowButton() {
        hideFeedFollowButtonEnabled = true;
    }

    public static void enableHideFeedSaveButton() {
        hideFeedSaveButtonEnabled = true;
    }

    public static void enableHideFeedLiveButton() {
        hideFeedLiveButtonEnabled = true;
    }

    public static void enableHideFeedSearchButton() {
        hideFeedSearchButtonEnabled = true;
    }

    public static void enableHideSuggestedAccounts() {
        hideSuggestedAccountsEnabled = true;
    }

    public static void enableCopyCommentsWithoutUsername() {
        copyCommentsWithoutUsernameEnabled = true;
    }

    public static void enableDownload() {
        downloadEnabled = true;
    }

    public static void enableSimSpoof() {
        simSpoofEnabled = true;
    }

    public static void enableCaptchaPopupSuppression() {
        captchaPopupSuppressionEnabled = true;
    }

    public static void enablePromotionalBanners() {
        promotionalBannersEnabled = true;
    }

    public static void enableLongPressSpeedLock() {
        longPressSpeedLockEnabled = true;
    }

    public static void enableDisableLongPressQuickShare() {
        disableLongPressQuickShareEnabled = true;
    }

    public static void enableDisableLongPressRepost() {
        disableLongPressRepostEnabled = true;
    }

    public static void enableNonPersonalizedSearch() {
        nonPersonalizedSearchEnabled = true;
    }

    public static void enableLiveSearch() {
        liveSearchEnabled = true;
    }

    public static void enableSeekbarThumbnail() {
        seekbarThumbnailEnabled = true;
    }

    public static void enableStopVideoLooping() {
        stopVideoLoopingEnabled = true;
    }

    public static void enableResumeVideoAfterScroll() {
        resumeVideoAfterScrollEnabled = true;
    }

    public static void enableExternalBrowser() {
        externalBrowserEnabled = true;
    }

    public static void enableAlwaysShowPublishDate() {
        alwaysShowPublishDateEnabled = true;
    }

    public static void enableFoldableSplitView() {
        foldableSplitViewEnabled = true;
    }

    public static void enableCommentSortControls() {
        commentSortControlsEnabled = true;
    }

    public static void enableDiagnostics() {
        diagnosticsEnabled = true;
    }

    public static void enableShareSheet() {
        shareSheetEnabled = true;
    }

    public static void enableAutoScroll() {
        autoScrollEnabled = true;
    }

    public static void enableFavoritePlaylistGrid() {
        favoritePlaylistGridEnabled = true;
    }

    public static void enableFavoritePlaylistSearch() {
        favoritePlaylistSearchEnabled = true;
    }

    public static void enableLikedVideosSearch() {
        likedVideosSearchEnabled = true;
    }

    public static void enableLikedVideosServerSearch() {
        likedVideosServerSearchEnabled = true;
    }

    public static void enableChooseCollectionSearch() {
        chooseCollectionSearchEnabled = true;
    }

    public static void enableCollectionCardCount() {
        collectionCardCountEnabled = true;
    }

    public static void enableCollectionCovers() {
        collectionCoversEnabled = true;
    }

    public static void enableDefaultCollection() {
        defaultCollectionEnabled = true;
    }

    public static void enableDownloadCollection() {
        downloadCollectionEnabled = true;
    }

    public static void enableRemoveUnavailable() {
        removeUnavailableEnabled = true;
    }

    public static void enableFavoritesSearch() {
        favoritesSearchEnabled = true;
    }

    public static void enableCollectionTotals() {
        collectionTotalsEnabled = true;
    }

    public static void enableAlreadySaved() {
        alreadySavedEnabled = true;
    }

    public static void enableExportFavorites() {
        exportFavoritesEnabled = true;
    }

    public static void enableExportCollection() {
        exportCollectionEnabled = true;
    }

    public static void enableFindDuplicates() {
        findDuplicatesEnabled = true;
    }

    public static void enableFavoritesLibrary() {
        favoritesLibraryEnabled = true;
    }

    public static void enableCollectionVideoSort() {
        collectionVideoSortEnabled = true;
    }

    public static void enableRandomCollectionVideo() {
        randomCollectionVideoEnabled = true;
    }

    public static void enablePinCollections() {
        pinCollectionsEnabled = true;
    }

    public static void enableQuickSaveTen() {
        quickSaveTenEnabled = true;
    }

    public static void enableKeepCollectionsLoaded() {
        keepCollectionsLoadedEnabled = true;
    }

    public static void enableCollectionSort() {
        collectionSortEnabled = true;
    }

    public static void enableCollectionVideosSearch() {
        collectionVideosSearchEnabled = true;
    }

    public static void enableInboxActivitySearch() {
        inboxActivitySearchEnabled = true;
    }

    public static void enableFavoritesRetry() {
        favoritesRetryEnabled = true;
    }

    public static void enableKeepFavoritesTab() {
        keepFavoritesTabEnabled = true;
        app.czyeru.extension.tiktok.favorites.FavoritesTab.installed();
    }

    public static void enableExactCounts() {
        exactCountsEnabled = true;
    }

    public static void enableExpandActivityList() {
        expandActivityListEnabled = true;
    }

    public static void enableCopyIds() {
        copyIdsEnabled = true;
    }

    public static void enableBlockAuthor() {
        blockAuthorEnabled = true;
    }

    public static void enableNotInterested() {
        notInterestedEnabled = true;
    }

    public static void enableCommentTools() {
        commentToolsEnabled = true;
    }

    public static void enableDoubleTap() {
        doubleTapEnabled = true;
    }

    public static void load() {
    }

    // Ported from Hushfeed at b05529fe9.
    /** Hushfeed's Advanced downloads is not in czyeru, so this stays false. */
    public static boolean advancedDownloadsEnabled;
    /** Skip the splash ad put its switch in front of the splash tasks and gates. */
    public static boolean skipSplashAdEnabled = false;

    public static void enableSkipSplashAd() {
        skipSplashAdEnabled = true;
    }

    public static boolean sdrPlaybackEnabled;
    public static boolean h264PlaybackEnabled;
    /** Stop on-device AI profiling put its switch in front of the Pitaya start-up. */
    public static boolean aiProfilingEnabled = false;
    /** Keep the app language put its switch in front of TikTok's language reset. */
    public static boolean appLanguageEnabled = false;
    public static boolean browserPrivacyGuardEnabled = false;
    public static boolean cameraBrightnessEnabled = false;
    public static boolean cameraMicIndicatorEnabled = false;
    public static boolean contactListBlockerEnabled = false;
    public static boolean devicePrivacyGuardEnabled = false;
    public static boolean disableTelemetryEnabled = false;
    public static boolean duetStitchEnabled = false;
    public static boolean hdUploadEnabled = false;
    public static boolean hideReadReceiptsEnabled = false;
    public static boolean installedAppsBlockerEnabled = false;
    public static boolean keepPulledSoundsEnabled = false;
    public static boolean launcherShortcutsEnabled = false;
    public static boolean lengthLimitsEnabled = false;
    public static boolean locationGovernorEnabled = false;
    public static boolean originalAudioEnabled = false;
    /** Skip passkey sign-in put its switch in front of TikTok's passkey support check. */
    public static boolean passkeySignInEnabled = false;
    public static boolean refreshRateEnabled = false;
    /** Freeze TikTok's experiments put its switch in front of TikTok's three server settings stores. */
    public static boolean remoteConfigFreezeEnabled = false;
    public static boolean resourceGovernorEnabled = false;
    public static boolean screenTransitionsEnabled = false;
    public static boolean searchAutoplayEnabled = false;
    public static boolean searchHistoryEnabled = false;
    public static boolean suggestedVideoPushBlockEnabled = false;
    public static boolean turnOffHapticsEnabled = false;
    public static boolean watchHistoryEnabled = false;

    public static void enableAiProfiling() {
        aiProfilingEnabled = true;
    }
    public static void enableAppLanguage() {
        appLanguageEnabled = true;
    }
    public static void enableBrowserPrivacyGuard() {
        browserPrivacyGuardEnabled = true;
    }
    public static void enableCameraBrightness() {
        cameraBrightnessEnabled = true;
    }
    public static void enableCameraMicIndicator() {
        cameraMicIndicatorEnabled = true;
    }
    public static void enableContactListBlocker() {
        contactListBlockerEnabled = true;
    }
    public static void enableDevicePrivacyGuard() {
        devicePrivacyGuardEnabled = true;
    }
    public static void enableDisableTelemetry() {
        disableTelemetryEnabled = true;
    }
    public static void enableDuetStitch() {
        duetStitchEnabled = true;
    }
    public static void enableH264Playback() { h264PlaybackEnabled = true; }
    public static void enableHdUpload() {
        hdUploadEnabled = true;
    }
    public static void enableHideReadReceipts() {
        hideReadReceiptsEnabled = true;
    }
    public static void enableInstalledAppsBlocker() {
        installedAppsBlockerEnabled = true;
    }
    public static void enableKeepPulledSounds() {
        keepPulledSoundsEnabled = true;
    }
    public static void enableLauncherShortcuts() {
        launcherShortcutsEnabled = true;
    }
    public static void enableLengthLimits() {
        lengthLimitsEnabled = true;
    }
    public static void enableLocationGovernor() {
        locationGovernorEnabled = true;
    }
    public static void enableOriginalAudio() {
        originalAudioEnabled = true;
    }
    public static void enablePasskeySignIn() {
        passkeySignInEnabled = true;
    }
    public static void enableRefreshRate() {
        refreshRateEnabled = true;
    }
    public static void enableRemoteConfigFreeze() {
        remoteConfigFreezeEnabled = true;
    }
    public static void enableResourceGovernor() {
        resourceGovernorEnabled = true;
    }
    public static void enableScreenTransitions() {
        screenTransitionsEnabled = true;
    }
    public static void enableSdrPlayback() { sdrPlaybackEnabled = true; }
    public static void enableSearchAutoplay() {
        searchAutoplayEnabled = true;
    }
    public static void enableSearchHistory() {
        searchHistoryEnabled = true;
    }
    public static void enableSuggestedVideoPushBlock() {
        suggestedVideoPushBlockEnabled = true;
    }
    public static void enableTurnOffHaptics() {
        turnOffHapticsEnabled = true;
    }
    public static void enableWatchHistory() {
        watchHistoryEnabled = true;
    }

    // Ported from Hushfeed at b05529fe9.
    /** Hide profile shortcuts found where your profile's header shows its Add bio prompt, and hooked it. */
    public static boolean addBioEnabled = false;
    public static boolean authorRegionEnabled = false;
    /**
     * Show author region decorates TikTok's own row and caption. TikTok Lite (#502) only adds the
     * country after the date, so the caption line and handle options stay off its page.
     */
    public static boolean authorRegionFullRowEnabled = false;
    /** Skip content warnings found the Know the facts banner gate and share prompt, so the Check your sources switch works. */
    public static boolean checkYourSourcesEnabled = false;
    /** Show commenter handle and region hooked the comment cell's name, reply label and time. */
    public static boolean commenterDetailsEnabled = false;
    public static boolean commentsFullHeightEnabled = false;
    public static boolean engagementRateEnabled = false;
    public static boolean hideCommentEggsEnabled = false;
    public static boolean hideSearchSuggestionsEnabled = false;
    public static boolean hideSoundPageButtonsEnabled = false;
    /** Hide profile shortcuts found the question your profile's menu asks about each cell, and hooked it. */
    public static boolean profileMenuCellsEnabled = false;
    public static boolean profileShortcutsEnabled = false;
    /** Hide profile shortcuts found the profile pager's tab list and TikTok's tab names, and hooked them. */
    public static boolean profileTabsEnabled = false;
    /** Hide profile shortcuts found the profile picture's Thoughts bubble on this build and hooked it. */
    public static boolean profileThoughtsEnabled = false;
    /** Hide profile shortcuts hooked TikTok's tip bubbles, so Hide tips on your profile covers them too (#546). */
    public static boolean profileTipsEnabled = false;
    public static boolean sensitiveWarningsEnabled = false;
    public static boolean smallerTextSizesEnabled = false;
    /** Hide profile shortcuts found TikTok's two Thoughts gates on this build and put the switch in front. */
    public static boolean thoughtsSwitchEnabled = false;
    /** Skip content warnings found Aweme's risk model getter, so the unverified notices switch works. */
    public static boolean unverifiedNoticesEnabled = false;
    public static boolean videoFitEnabled = false;

    public static void enableAddBio() {
        addBioEnabled = true;
    }
    public static void enableAuthorRegion() {
        authorRegionEnabled = true;
    }
    public static void enableAuthorRegionFullRow() {
        authorRegionFullRowEnabled = true;
    }
    public static void enableCheckYourSources() {
        checkYourSourcesEnabled = true;
    }
    public static void enableCommentsFullHeight() {
        commentsFullHeightEnabled = true;
    }
    public static void enableEngagementRate() {
        engagementRateEnabled = true;
    }
    public static void enableHideCommentEggs() {
        hideCommentEggsEnabled = true;
    }
    public static void enableHideSearchSuggestions() {
        hideSearchSuggestionsEnabled = true;
    }
    public static void enableHideSoundPageButtons() {
        hideSoundPageButtonsEnabled = true;
    }
    public static void enableProfileMenuCells() {
        profileMenuCellsEnabled = true;
    }
    public static void enableProfileShortcuts() {
        profileShortcutsEnabled = true;
    }
    public static void enableProfileTabs() {
        profileTabsEnabled = true;
    }
    public static void enableProfileThoughts() {
        profileThoughtsEnabled = true;
    }
    public static void enableProfileTips() {
        profileTipsEnabled = true;
    }
    public static void enableSensitiveWarnings() {
        sensitiveWarningsEnabled = true;
    }
    public static void enableSmallerTextSizes() {
        smallerTextSizesEnabled = true;
    }
    public static void enableThoughtsSwitch() {
        thoughtsSwitchEnabled = true;
    }
    public static void enableUnverifiedNotices() {
        unverifiedNoticesEnabled = true;
    }
    public static void enableVideoFit() {
        videoFitEnabled = true;
    }

    // Ported from Hushfeed at b05529fe9.
    public static boolean bundleActivityLikesEnabled = false;
    public static boolean confirmInteractionsEnabled;
    public static boolean feedMuteEnabled = false;
    public static boolean longPressEnabled;
    public static boolean seenVideoFilterEnabled = false;
    public static boolean soundPageBlockEnabled = false;
    public static boolean splitActivityListEnabled = false;
    public static boolean swipeLeftEnabled;

    public static void enableBundleActivityLikes() {
        bundleActivityLikesEnabled = true;
    }
    public static void enableCommenterDetails() {
        commenterDetailsEnabled = true;
    }
    public static void enableConfirmInteractions() { confirmInteractionsEnabled = true; }
    public static void enableFeedMute() {
        feedMuteEnabled = true;
    }
    public static void enableLongPress() { longPressEnabled = true; }
    public static void enableSeenVideoFilter() {
        seenVideoFilterEnabled = true;
    }
    public static void enableSoundPageBlock() {
        soundPageBlockEnabled = true;
    }
    public static void enableSplitActivityList() {
        splitActivityListEnabled = true;
    }
    public static void enableSwipeLeft() { swipeLeftEnabled = true; }

    // Ported from Hushfeed at b05529fe9.
    public static boolean captionsAvailableEnabled;
    public static boolean promoSkipEnabled;
    public static boolean stickerCreatorEnabled = false;
    public static boolean subtitleToolsEnabled;

    public static void enableAdvancedDownloads() { advancedDownloadsEnabled = true; }
    public static void enableCaptionsAvailable() { captionsAvailableEnabled = true; }
    public static void enablePromoSkip() { promoSkipEnabled = true; }
    public static void enableSubtitleTools() { subtitleToolsEnabled = true; }
    public static void enableStickerCreator() { stickerCreatorEnabled = true; }

    // Ported from Hushfeed at b05529fe9.
    public static boolean accountCleanupEnabled = false;
    public static boolean appLockEnabled = false;
    public static boolean feedTextSizeEnabled = false;
    public static boolean networkProxyEnabled;
    /** Account cleanup's grid and Reposts tap hooks went in, so Tap a video to remove it can work (#401). */
    public static boolean quickRemoveEnabled = false;
    public static boolean storeIdentityEnabled = false;
    public static boolean uiScaleEnabled = false;

    public static void enableAccountCleanup() { accountCleanupEnabled = true; }
    public static void enableAppLock() {
        appLockEnabled = true;
    }
    public static void enableFeedTextSize() {
        feedTextSizeEnabled = true;
    }
    public static void enableNetworkProxy() { networkProxyEnabled = true; }
    public static void enableQuickRemove() { quickRemoveEnabled = true; }
    public static void enableStoreIdentity() {
        storeIdentityEnabled = true;
    }
    public static void enableUiScale() {
        uiScaleEnabled = true;
    }

    // Ported from Hushfeed at b05529fe9.
    public static boolean autoAdvanceEnabled;
    public static boolean backgroundPlayEnabled = false;
    public static boolean fullScreenHoldEnabled = false;
    public static boolean fullScreenNextVideosEnabled = false;
    public static boolean playbackQualityEnabled;
    public static boolean storyControlsEnabled = false;

    public static void enableAutoAdvance() { autoAdvanceEnabled = true; }
    public static void enableBackgroundPlay() {
        backgroundPlayEnabled = true;
    }
    public static void enableFullScreenHold() {
        fullScreenHoldEnabled = true;
    }
    public static void enableFullScreenNextVideos() {
        fullScreenNextVideosEnabled = true;
    }
    public static void enablePlaybackQuality() { playbackQualityEnabled = true; }
    public static void enableStoryControls() {
        storyControlsEnabled = true;
    }

    // Ported from Hushfeed at b05529fe9.
    public static boolean ghostModeEnabled = false;
    /** Ghost mode held LIVE room enters (#420). TikTok Lite has no LIVE room to hold them in. */
    public static boolean ghostModeLiveViewsEnabled = false;
    /** Ghost mode answers likes on the phone. TikTok Lite has no network lancet to answer them in. */
    public static boolean ghostModeLocalLikesEnabled = false;
    public static boolean liveControlsEnabled = false;
    public static boolean pictureInPictureEnabled = false;

    public static void enableGhostMode() {
        ghostModeEnabled = true;
    }
    public static void enableGhostModeLiveViews() {
        ghostModeLiveViewsEnabled = true;
    }
    public static void enableGhostModeLocalLikes() {
        ghostModeLocalLikesEnabled = true;
    }
    public static void enableLiveControls() {
        liveControlsEnabled = true;
    }
    public static void enablePictureInPicture() {
        pictureInPictureEnabled = true;
    }

    // Ported from Hushfeed at b05529fe9.
    public static boolean avatarRingsEnabled = false;
    /** Hide video overlays found the Following tab's LIVE and stories row toggle and hooked it (#262). */
    public static boolean followingSkylightEnabled = false;
    /** Hide video overlays found the Footnotes banner's gate on this build and hooked it. */
    public static boolean footnotesEnabled = false;
    /** Hide video overlays found the people you may know tag's gate and hooked it (#462). */
    public static boolean mayKnowTagEnabled = false;
    /** Hide video overlays found the music disc's two animation settings on this build and hooked them (#68). */
    public static boolean musicDiscSpinEnabled = false;
    /** Hide video overlays found both play button classes' pause icon fade and hooked them (#489). */
    public static boolean pauseIconEnabled = false;
    public static boolean popupLabelsEnabled = false;
    /** Hide video overlays found the trigger for the repost chip and hooked it (#319). */
    public static boolean repostChipEnabled = false;
    public static boolean storyOverLiveEnabled = false;
    /** Hide video overlays found the story rows' All button and Create circle and hooked them (#308, #309). */
    public static boolean storyRowButtonsEnabled = false;
    public static boolean systemFontEnabled = false;
    public static boolean videoOverlaysEnabled = false;
    /** Block popups found the wind-down triggers' checks on this build and hooked them. */
    public static boolean windDownScreensEnabled = false;

    public static void enableAvatarRings() {
        avatarRingsEnabled = true;
    }
    public static void enableFollowingSkylight() {
        followingSkylightEnabled = true;
    }
    public static void enableFootnotes() {
        footnotesEnabled = true;
    }
    public static void enableMayKnowTag() {
        mayKnowTagEnabled = true;
    }
    public static void enableMusicDiscSpin() {
        musicDiscSpinEnabled = true;
        app.czyeru.extension.tiktok.feed.MusicDiscSpin.installed();
    }
    public static void enablePauseIcon() {
        pauseIconEnabled = true;
    }
    public static void enablePopupLabels() {
        popupLabelsEnabled = true;
    }
    public static void enableRepostChip() {
        repostChipEnabled = true;
    }
    /**
     * The profile picture's tap was hooked, so the Story first switch has something to change.
     * A build where the tap wasn't found keeps the rings rows without it.
     */
    public static void enableStoryOverLive() {
        storyOverLiveEnabled = true;
    }
    public static void enableStoryRowButtons() {
        storyRowButtonsEnabled = true;
    }
    public static void enableSystemFont() {
        systemFontEnabled = true;
    }
    public static void enableVideoOverlays() {
        videoOverlaysEnabled = true;
    }
    public static void enableWindDownScreens() {
        windDownScreensEnabled = true;
    }

    // Ported from Hushfeed at b05529fe9.
    /** Playback speed found the on-screen player's progress report, so a strip can drag the speed. */
    public static boolean liveSpeedEnabled = false;

    // Ported from Hushfeed at b05529fe9.
    public static boolean autoStreakEnabled = false;
    public static boolean chatDeclutterEnabled = false;
    /** Hide inbox items found the group chat banner's update on this build and hooked it. */
    public static boolean groupChatBannerEnabled = false;
    public static boolean hideInboxStoriesEnabled = false;
    public static boolean inboxFilterEnabled = false;
    public static boolean inboxFilterTabsEnabled = false;
    /** Hide inbox items found the stories tray's On this day cell on this build and hooked its bind. */
    public static boolean inboxOnThisDayEnabled = false;
    /** Hide inbox items found the stories tray's two LIVE cells on this build and hooked their binds. */
    public static boolean inboxSuggestedLivesEnabled = false;
    /** Hide inbox items found the stories tray's story cell on this build and hooked its bind. */
    public static boolean inboxSuggestedStoriesEnabled = false;
    /** Hide inbox items found the stories tray's Widget cell on this build and hooked its bind. */
    public static boolean inboxWidgetGuideEnabled = false;
    public static boolean keepChatPlaceEnabled = false;
    public static boolean keepUnsentEnabled = false;
    /** Limit background traffic put its switch in front of the buffer preload gate. */
    public static boolean limitBackgroundTrafficEnabled = false;
    public static boolean messageSearchRebuildEnabled = false;
    public static boolean messageTimesEnabled = false;
    public static boolean notificationControlsEnabled = false;
    public static boolean pinMoreChatsEnabled = false;
    /**
     * Limit background traffic was patched with Skip notification setup, so its switch stops
     * push setup too, and the row says so. Only ever set alongside the flag above.
     */
    public static boolean skipPushSetupEnabled = false;

    public static void enableAutoStreak() {
        autoStreakEnabled = true;
    }
    public static void enableChatDeclutter() {
        chatDeclutterEnabled = true;
    }
    public static void enableGroupChatBanner() {
        groupChatBannerEnabled = true;
    }
    public static void enableHideInboxStories() {
        hideInboxStoriesEnabled = true;
    }
    public static void enableInboxFilter() {
        inboxFilterEnabled = true;
    }
    public static void enableInboxFilterTabs() {
        inboxFilterTabsEnabled = true;
    }
    public static void enableInboxOnThisDay() {
        inboxOnThisDayEnabled = true;
    }
    public static void enableInboxSuggestedLives() {
        inboxSuggestedLivesEnabled = true;
    }
    public static void enableInboxSuggestedStories() {
        inboxSuggestedStoriesEnabled = true;
    }
    public static void enableInboxWidgetGuide() {
        inboxWidgetGuideEnabled = true;
    }
    /** The chat list's move to its newest message was found and hooked (#503). */
    public static void enableKeepChatPlace() {
        keepChatPlaceEnabled = true;
    }
    public static void enableKeepUnsent() {
        keepUnsentEnabled = true;
    }
    public static void enableMessageSearchRebuild() {
        messageSearchRebuildEnabled = true;
    }
    /** Both chat message row slots were found and hooked, for Show message times. */
    public static void enableMessageTimes() {
        messageTimesEnabled = true;
    }
    public static void enableNotificationControls() {
        notificationControlsEnabled = true;
    }
    /** The cap on pinned chats in the Inbox was found and hooked (#385). */
    public static void enablePinMoreChats() {
        pinMoreChatsEnabled = true;
    }

    // Ported from Hushfeed at b05529fe9.
    public static boolean followStatusEnabled = false;
    /** Profile background put its switch in front of TikTok's profile background gate. */
    public static boolean profileBackgroundEnabled = false;

    public static void enableFollowStatus() {
        followStatusEnabled = true;
    }
    public static void enableProfileBackground() {
        profileBackgroundEnabled = true;
    }
}
