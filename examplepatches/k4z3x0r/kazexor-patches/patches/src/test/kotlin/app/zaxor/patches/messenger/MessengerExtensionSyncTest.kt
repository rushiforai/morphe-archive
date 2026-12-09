// patches/src/test/kotlin/app/zaxor/patches/messenger/MessengerExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Strict 161-patch contract & non-root hygiene tests for Messenger X0R Wave 3

package app.zaxor.patches.messenger

import app.zaxor.patches.messenger.ads.disableAudienceNetworkPatch
import app.zaxor.patches.messenger.ads.hideAdContextBannerPatch
import app.zaxor.patches.messenger.ads.hideAiStickersPatch
import app.zaxor.patches.messenger.ads.hideAiSummariesPatch
import app.zaxor.patches.messenger.ads.hideBusinessSuggestionsPatch
import app.zaxor.patches.messenger.ads.hideChatPromotionsPatch
import app.zaxor.patches.messenger.ads.hideEventPromotionsPatch
import app.zaxor.patches.messenger.ads.hideGrowthPromptsPatch
import app.zaxor.patches.messenger.ads.hideInboxAdsPatch
import app.zaxor.patches.messenger.ads.hideInboxPromotionsPatch
import app.zaxor.patches.messenger.ads.hideSuggestedRepliesPatch
import app.zaxor.patches.messenger.ads.removeMetaAiPatch
import app.zaxor.patches.messenger.ads.removeQuickSnapPatch
import app.zaxor.patches.messenger.appearance.allowLandscapePatch
import app.zaxor.patches.messenger.appearance.amoledDarkThemePatch
import app.zaxor.patches.messenger.appearance.blurBehindMenusPatch
import app.zaxor.patches.messenger.appearance.customAppNamePatch
import app.zaxor.patches.messenger.appearance.customHomeHeaderPatch
import app.zaxor.patches.messenger.appearance.customLauncherIconPatch
import app.zaxor.patches.messenger.appearance.customTabIconsPatch
import app.zaxor.patches.messenger.appearance.enableChatHeadsAndSplitScreenPatch
import app.zaxor.patches.messenger.appearance.floatingTabBarPatch
import app.zaxor.patches.messenger.appearance.hideStoriesTabPatch
import app.zaxor.patches.messenger.appearance.hideTabBadgesPatch
import app.zaxor.patches.messenger.appearance.hideTabBarWhileScrollingPatch
import app.zaxor.patches.messenger.appearance.hideTabLabelsPatch
import app.zaxor.patches.messenger.appearance.invisibleButtonsPatch
import app.zaxor.patches.messenger.appearance.keepScreenAwakePatch
import app.zaxor.patches.messenger.appearance.liquidGlassTabBarPatch
import app.zaxor.patches.messenger.appearance.materialYouThemePatch
import app.zaxor.patches.messenger.appearance.screenRefreshRatePatch
import app.zaxor.patches.messenger.appearance.seeThroughTabBarPatch
import app.zaxor.patches.messenger.appearance.showInstantsTabPatch
import app.zaxor.patches.messenger.appearance.showMenuTabPatch
import app.zaxor.patches.messenger.appearance.showPeopleTabPatch
import app.zaxor.patches.messenger.appearance.showSettingsTabPatch
import app.zaxor.patches.messenger.appearance.slideChatTransitionsPatch
import app.zaxor.patches.messenger.appearance.smallerStoriesRowPatch
import app.zaxor.patches.messenger.appearance.squareProfilePicturesPatch
import app.zaxor.patches.messenger.appearance.swipeBetweenTabsPatch
import app.zaxor.patches.messenger.appearance.thinStoryRingsPatch
import app.zaxor.patches.messenger.appearance.translucentChatBarsPatch
import app.zaxor.patches.messenger.appearance.useOwnFontPatch
import app.zaxor.patches.messenger.appearance.useSystemEmojiPatch
import app.zaxor.patches.messenger.conversations.autoReplyPatch
import app.zaxor.patches.messenger.conversations.biggerChatPreviewPatch
import app.zaxor.patches.messenger.conversations.boldItalicTextPatch
import app.zaxor.patches.messenger.conversations.chatFocusTimerPatch
import app.zaxor.patches.messenger.conversations.chatPreviewLongPressPatch
import app.zaxor.patches.messenger.conversations.compactReplyQuotePreviewPatch
import app.zaxor.patches.messenger.conversations.customizeMessageActionsPatch
import app.zaxor.patches.messenger.conversations.disableDisappearingSwipePatch
import app.zaxor.patches.messenger.conversations.doubleBackExitGuardPatch
import app.zaxor.patches.messenger.conversations.hideChatMenuItemsPatch
import app.zaxor.patches.messenger.conversations.hideProfileMenuItemsPatch
import app.zaxor.patches.messenger.conversations.hideYourStoryOnSharePatch
import app.zaxor.patches.messenger.conversations.highContrastChatTimestampsPatch
import app.zaxor.patches.messenger.conversations.holdStoryAtEndPatch
import app.zaxor.patches.messenger.conversations.jumpToFirstOrDatePatch
import app.zaxor.patches.messenger.conversations.keepTapsInChatPreviewPatch
import app.zaxor.patches.messenger.conversations.messageLogExportPatch
import app.zaxor.patches.messenger.conversations.meteredMediaPreloadGuardPatch
import app.zaxor.patches.messenger.conversations.miniChatBoundsRotationGuardPatch
import app.zaxor.patches.messenger.conversations.openLinksExternallyPatch
import app.zaxor.patches.messenger.conversations.pinMoreChatsPatch
import app.zaxor.patches.messenger.conversations.playSoundInOpenChatPatch
import app.zaxor.patches.messenger.conversations.preSendExifScrubberPatch
import app.zaxor.patches.messenger.conversations.quickReplyTemplatesPatch
import app.zaxor.patches.messenger.conversations.quicksnapSelectAllPatch
import app.zaxor.patches.messenger.conversations.scheduledMessagesPatch
import app.zaxor.patches.messenger.conversations.searchSavedMessagesPatch
import app.zaxor.patches.messenger.conversations.selectAllChatsPatch
import app.zaxor.patches.messenger.conversations.showPinnedMessagesPatch
import app.zaxor.patches.messenger.conversations.thermalScrollGovernorPatch
import app.zaxor.patches.messenger.conversations.typingInChatListPatch
import app.zaxor.patches.messenger.conversations.unsendSeveralMessagesPatch
import app.zaxor.patches.messenger.conversations.voiceSpeedMemoryPatch
import app.zaxor.patches.messenger.conversations.writeLongerNotesPatch
import app.zaxor.patches.messenger.declutter.chatBarPlusPatch
import app.zaxor.patches.messenger.declutter.hideAddFriendPatch
import app.zaxor.patches.messenger.declutter.hideAvatarStickersPatch
import app.zaxor.patches.messenger.declutter.hideCallGamesPatch
import app.zaxor.patches.messenger.declutter.hideChatMomentsPatch
import app.zaxor.patches.messenger.declutter.hideChosenChatsPatch
import app.zaxor.patches.messenger.declutter.hideCreateStoryTilePatch
import app.zaxor.patches.messenger.declutter.hideCustomizeButtonPatch
import app.zaxor.patches.messenger.declutter.hideFacebookButtonsPatch
import app.zaxor.patches.messenger.declutter.hideFriendRequestsPatch
import app.zaxor.patches.messenger.declutter.hideInboxSubtabsPatch
import app.zaxor.patches.messenger.declutter.hideInstantsButtonPatch
import app.zaxor.patches.messenger.declutter.hideJoinedCommunityChatsPatch
import app.zaxor.patches.messenger.declutter.hideMarkReadActionPatch
import app.zaxor.patches.messenger.declutter.hideNewMessageButtonPatch
import app.zaxor.patches.messenger.declutter.hideNotificationsTabPatch
import app.zaxor.patches.messenger.declutter.hidePeopleTabPatch
import app.zaxor.patches.messenger.declutter.hidePymkPatch
import app.zaxor.patches.messenger.declutter.hideRecentPhotoCardPatch
import app.zaxor.patches.messenger.declutter.hideReelsBadgePatch
import app.zaxor.patches.messenger.declutter.hideSearchReelsPatch
import app.zaxor.patches.messenger.declutter.hideSearchStrangersPatch
import app.zaxor.patches.messenger.declutter.hideSearchSuggestedPatch
import app.zaxor.patches.messenger.declutter.hideStoriesTrayPatch
import app.zaxor.patches.messenger.declutter.hideViewProfileButtonPatch
import app.zaxor.patches.messenger.declutter.keepEmojiSearchPatch
import app.zaxor.patches.messenger.declutter.keepSearchBarPatch
import app.zaxor.patches.messenger.declutter.restoreOldEmojiDrawerPatch
import app.zaxor.patches.messenger.media.changePhotosPickerPackagePatch
import app.zaxor.patches.messenger.media.customChatSoundsPatch
import app.zaxor.patches.messenger.media.customNewMessageSoundPatch
import app.zaxor.patches.messenger.media.fixChatHeadVideoPatch
import app.zaxor.patches.messenger.media.fixPhotosPickerPatch
import app.zaxor.patches.messenger.media.fixXheAudioVideoPatch
import app.zaxor.patches.messenger.media.offerViewOnceEverywherePatch
import app.zaxor.patches.messenger.media.openGalleryAppPatch
import app.zaxor.patches.messenger.media.originalPhotoQualityPatch
import app.zaxor.patches.messenger.media.originalVideoPassthroughPatch
import app.zaxor.patches.messenger.media.pastePhotoToComposerPatch
import app.zaxor.patches.messenger.media.playVideoLinksInChatPatch
import app.zaxor.patches.messenger.media.putGalleryPicksInChatPatch
import app.zaxor.patches.messenger.media.putWordsAbovePhotoPatch
import app.zaxor.patches.messenger.media.saveAnyStoryPatch
import app.zaxor.patches.messenger.media.saveQuicksnapViewOncePatch
import app.zaxor.patches.messenger.media.saveVoiceButtonPatch
import app.zaxor.patches.messenger.media.saveVoiceMessagesPatch
import app.zaxor.patches.messenger.media.sendInstantsFromGalleryPatch
import app.zaxor.patches.messenger.media.usePhoneCameraAppPatch
import app.zaxor.patches.messenger.privacy.allowScreenshotsPatch
import app.zaxor.patches.messenger.privacy.anonymousStoriesPatch
import app.zaxor.patches.messenger.privacy.appearOfflinePatch
import app.zaxor.patches.messenger.privacy.blockMetaAiChatsPatch
import app.zaxor.patches.messenger.privacy.blockScreenshotDetectionPatch
import app.zaxor.patches.messenger.privacy.cleanTrackingUrlsPatch
import app.zaxor.patches.messenger.privacy.confirmBeforeCallPatch
import app.zaxor.patches.messenger.privacy.confirmBeforeStrangersPatch
import app.zaxor.patches.messenger.privacy.hideBlockedPicturesPatch
import app.zaxor.patches.messenger.privacy.hideCallButtonsPatch
import app.zaxor.patches.messenger.privacy.hideDeliveryReceiptsPatch
import app.zaxor.patches.messenger.privacy.hideKeywordMessagesPatch
import app.zaxor.patches.messenger.privacy.hideReadReceiptsPatch
import app.zaxor.patches.messenger.privacy.hideTypingIndicatorPatch
import app.zaxor.patches.messenger.privacy.keepUnsentMessagesPatch
import app.zaxor.patches.messenger.privacy.liveCaptionsOnCallsPatch
import app.zaxor.patches.messenger.privacy.localReadStatePatch
import app.zaxor.patches.messenger.privacy.markChatsReadLocallyPatch
import app.zaxor.patches.messenger.privacy.markReadButtonPatch
import app.zaxor.patches.messenger.privacy.messageLogPatch
import app.zaxor.patches.messenger.privacy.messengerAppLockPatch
import app.zaxor.patches.messenger.privacy.notifyRestrictedChatsPatch
import app.zaxor.patches.messenger.privacy.quicksnapViewOnceReplayPatch
import app.zaxor.patches.messenger.privacy.quietIncomingCallsPatch
import app.zaxor.patches.messenger.privacy.quietModePatch
import app.zaxor.patches.messenger.privacy.recordCallsPatch
import app.zaxor.patches.messenger.privacy.secureChatPatch
import app.zaxor.patches.messenger.privacy.seenMessageBordersPatch
import app.zaxor.patches.messenger.privacy.showRecoveryCodePatch
import app.zaxor.patches.messenger.privacy.specialContactsPatch
import app.zaxor.patches.messenger.privacy.stopNearbyScansPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.setup.androidAutoMessagesPatch
import app.zaxor.patches.messenger.setup.cloneCompatPatch
import app.zaxor.patches.messenger.setup.cloneInstallPatch
import app.zaxor.patches.messenger.setup.gmsCoreSupportPatch
import app.zaxor.patches.messenger.setup.installBesideMetaAppsPatch
import app.zaxor.patches.messenger.setup.keepChatPopupsPatch
import app.zaxor.patches.messenger.setup.openSettingsFromMenuPatch
import app.zaxor.patches.messenger.setup.restoreTrustPatch
import app.zaxor.patches.messenger.setup.skipPasskeyLoginPatch
import app.zaxor.patches.messenger.setup.spoofInstallSourcePatch
import app.zaxor.patches.messenger.shared.MessengerConstants
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.tracking.blockAnalyticsUploadsPatch
import app.zaxor.patches.messenger.tracking.spoofPackageVersionPatch
import app.zaxor.patches.messenger.tracking.stopAdEventsPatch
import app.zaxor.patches.messenger.tracking.stopAttributionUploadsPatch
import app.zaxor.patches.messenger.tracking.stopDwellTrackingPatch
import app.zaxor.patches.messenger.tracking.stopMqttTelemetryPatch
import app.zaxor.patches.messenger.tracking.stopPhoneIdSyncPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MessengerExtensionSyncTest {

    private val allPatches = listOf(
        // Setup & Coexistence (10)
        installBesideMetaAppsPatch,
        restoreTrustPatch,
        skipPasskeyLoginPatch,
        keepChatPopupsPatch,
        cloneCompatPatch,
        cloneInstallPatch,
        gmsCoreSupportPatch,
        spoofInstallSourcePatch,
        androidAutoMessagesPatch,
        openSettingsFromMenuPatch,
        // Settings Hub (1)
        messengerSettingsMenuPatch,
        // Privacy, Ghost Mode & Calls (30)
        hideReadReceiptsPatch,
        hideDeliveryReceiptsPatch,
        hideTypingIndicatorPatch,
        appearOfflinePatch,
        anonymousStoriesPatch,
        quicksnapViewOnceReplayPatch,
        keepUnsentMessagesPatch,
        messageLogPatch,
        allowScreenshotsPatch,
        blockScreenshotDetectionPatch,
        secureChatPatch,
        blockMetaAiChatsPatch,
        stopNearbyScansPatch,
        quietIncomingCallsPatch,
        quietModePatch,
        recordCallsPatch,
        liveCaptionsOnCallsPatch,
        notifyRestrictedChatsPatch,
        hideBlockedPicturesPatch,
        showRecoveryCodePatch,
        hideKeywordMessagesPatch,
        confirmBeforeStrangersPatch,
        hideCallButtonsPatch,
        confirmBeforeCallPatch,
        localReadStatePatch,
        markChatsReadLocallyPatch,
        markReadButtonPatch,
        specialContactsPatch,
        seenMessageBordersPatch,
        cleanTrackingUrlsPatch,
        messengerAppLockPatch,
        // Ads & Meta AI (11)
        hideInboxAdsPatch,
        removeMetaAiPatch,
        hideAiSummariesPatch,
        hideAiStickersPatch,
        hideInboxPromotionsPatch,
        hideChatPromotionsPatch,
        hideEventPromotionsPatch,
        hideAdContextBannerPatch,
        hideSuggestedRepliesPatch,
        hideBusinessSuggestionsPatch,
        hideGrowthPromptsPatch,
        // Inbox, Tabs & Declutter (28)
        hideStoriesTrayPatch,
        hideInboxSubtabsPatch,
        hidePymkPatch,
        hideFriendRequestsPatch,
        hideFacebookButtonsPatch,
        hidePeopleTabPatch,
        hideNotificationsTabPatch,
        hideChatMomentsPatch,
        hideReelsBadgePatch,
        hideAvatarStickersPatch,
        hideCustomizeButtonPatch,
        hideMarkReadActionPatch,
        hideRecentPhotoCardPatch,
        hideInstantsButtonPatch,
        hideCreateStoryTilePatch,
        hideCallGamesPatch,
        hideNewMessageButtonPatch,
        hideViewProfileButtonPatch,
        hideAddFriendPatch,
        hideChosenChatsPatch,
        hideJoinedCommunityChatsPatch,
        hideSearchSuggestedPatch,
        hideSearchReelsPatch,
        hideSearchStrangersPatch,
        keepSearchBarPatch,
        restoreOldEmojiDrawerPatch,
        keepEmojiSearchPatch,
        chatBarPlusPatch,
        // Media, Picker & Audio (19)
        originalPhotoQualityPatch,
        originalVideoPassthroughPatch,
        fixXheAudioVideoPatch,
        fixChatHeadVideoPatch,
        changePhotosPickerPackagePatch,
        fixPhotosPickerPatch,
        saveQuicksnapViewOncePatch,
        saveAnyStoryPatch,
        saveVoiceMessagesPatch,
        saveVoiceButtonPatch,
        offerViewOnceEverywherePatch,
        pastePhotoToComposerPatch,
        openGalleryAppPatch,
        putGalleryPicksInChatPatch,
        usePhoneCameraAppPatch,
        sendInstantsFromGalleryPatch,
        putWordsAbovePhotoPatch,
        customChatSoundsPatch,
        customNewMessageSoundPatch,
        // Conversations & Power Tools (24)
        openLinksExternallyPatch,
        playVideoLinksInChatPatch,
        disableDisappearingSwipePatch,
        writeLongerNotesPatch,
        holdStoryAtEndPatch,
        playSoundInOpenChatPatch,
        quicksnapSelectAllPatch,
        typingInChatListPatch,
        chatPreviewLongPressPatch,
        biggerChatPreviewPatch,
        keepTapsInChatPreviewPatch,
        boldItalicTextPatch,
        autoReplyPatch,
        hideYourStoryOnSharePatch,
        pinMoreChatsPatch,
        showPinnedMessagesPatch,
        selectAllChatsPatch,
        jumpToFirstOrDatePatch,
        searchSavedMessagesPatch,
        scheduledMessagesPatch,
        unsendSeveralMessagesPatch,
        customizeMessageActionsPatch,
        hideChatMenuItemsPatch,
        hideProfileMenuItemsPatch,
        messageLogExportPatch,
        quickReplyTemplatesPatch,
        chatFocusTimerPatch,
        // Appearance, Navigation & Themes (31)
        amoledDarkThemePatch,
        materialYouThemePatch,
        liquidGlassTabBarPatch,
        floatingTabBarPatch,
        seeThroughTabBarPatch,
        hideTabBarWhileScrollingPatch,
        swipeBetweenTabsPatch,
        customTabIconsPatch,
        translucentChatBarsPatch,
        enableChatHeadsAndSplitScreenPatch,
        keepScreenAwakePatch,
        customAppNamePatch,
        hideStoriesTabPatch,
        showMenuTabPatch,
        showPeopleTabPatch,
        showSettingsTabPatch,
        showInstantsTabPatch,
        hideTabLabelsPatch,
        hideTabBadgesPatch,
        useSystemEmojiPatch,
        useOwnFontPatch,
        allowLandscapePatch,
        screenRefreshRatePatch,
        blurBehindMenusPatch,
        slideChatTransitionsPatch,
        thinStoryRingsPatch,
        squareProfilePicturesPatch,
        smallerStoriesRowPatch,
        invisibleButtonsPatch,
        customHomeHeaderPatch,
        customLauncherIconPatch,
        // Tracking & Telemetry (7)
        blockAnalyticsUploadsPatch,
        stopAttributionUploadsPatch,
        stopAdEventsPatch,
        stopDwellTrackingPatch,
        stopMqttTelemetryPatch,
        stopPhoneIdSyncPatch,
        spoofPackageVersionPatch,
        // Wave M Superset (+2)
        disableAudienceNetworkPatch,
        removeQuickSnapPatch,
        // Wave V Hardening & Original Innovations (+8)
        miniChatBoundsRotationGuardPatch,
        preSendExifScrubberPatch,
        voiceSpeedMemoryPatch,
        meteredMediaPreloadGuardPatch,
        compactReplyQuotePreviewPatch,
        highContrastChatTimestampsPatch,
        doubleBackExitGuardPatch,
        thermalScrollGovernorPatch,
    )

    private fun resolveRepoRoot(): File {
        var dir = File(System.getProperty("user.dir")).canonicalFile
        repeat(5) {
            if (File(dir, "extensions/messenger").exists()) return dir
            dir = dir.parentFile ?: return dir
        }
        return File(System.getProperty("user.dir")).canonicalFile
    }

    @Test
    fun `all 175 Messenger patches have unique names and target com_facebook_orca`() {
        assertEquals(175, allPatches.size)
        val names = allPatches.mapNotNull { it.name }
        assertEquals(allPatches.size, names.size)
        assertEquals(allPatches.size, names.toSet().size)
        allPatches.forEach { p ->
            assertTrue(!p.description.isNullOrBlank(), "Missing description for ${p.name}")
            val compat = p.compatibility?.singleOrNull()
            assertEquals(MessengerConstants.PACKAGE_NAME, compat?.packageName, "${p.name} missing Messenger compatibility")
            val sigs = compat?.signatures.orEmpty()
            assertTrue(
                MessengerConstants.META_CERT_SHA256_API33 in sigs &&
                    MessengerConstants.META_CERT_SHA256_LEGACY in sigs,
                "${p.name} missing verified Meta signatures",
            )
        }
    }

    @Test
    fun `MessengerFeatureId constants match Java MessengerPatchFeature enum 1-to-1`() {
        val kotlinIds = setOf(
            // Setup (10)
            MessengerFeatureId.INSTALL_BESIDE_META_APPS,
            MessengerFeatureId.RESTORE_TRUST,
            MessengerFeatureId.SKIP_PASSKEY_LOGIN,
            MessengerFeatureId.KEEP_CHAT_POPUPS,
            MessengerFeatureId.CLONE_COMPAT,
            MessengerFeatureId.CLONE_INSTALL,
            MessengerFeatureId.GMSCORE_SUPPORT,
            MessengerFeatureId.SPOOF_INSTALL_SOURCE,
            MessengerFeatureId.ANDROID_AUTO_MESSAGES,
            MessengerFeatureId.OPEN_SETTINGS_FROM_MENU,
            // Privacy (30)
            MessengerFeatureId.HIDE_READ_RECEIPTS,
            MessengerFeatureId.HIDE_DELIVERY_RECEIPTS,
            MessengerFeatureId.HIDE_TYPING_INDICATOR,
            MessengerFeatureId.APPEAR_OFFLINE,
            MessengerFeatureId.ANONYMOUS_STORIES,
            MessengerFeatureId.QUICKSNAP_VIEWONCE_REPLAY,
            MessengerFeatureId.KEEP_UNSENT_MESSAGES,
            MessengerFeatureId.MESSAGE_LOG,
            MessengerFeatureId.ALLOW_SCREENSHOTS,
            MessengerFeatureId.BLOCK_SCREENSHOT_DETECTION,
            MessengerFeatureId.SECURE_CHAT,
            MessengerFeatureId.BLOCK_META_AI_CHATS,
            MessengerFeatureId.STOP_NEARBY_SCANS,
            MessengerFeatureId.QUIET_INCOMING_CALLS,
            MessengerFeatureId.QUIET_MODE,
            MessengerFeatureId.RECORD_CALLS,
            MessengerFeatureId.LIVE_CAPTIONS_ON_CALLS,
            MessengerFeatureId.NOTIFY_RESTRICTED_CHATS,
            MessengerFeatureId.HIDE_BLOCKED_PICTURES,
            MessengerFeatureId.SHOW_RECOVERY_CODE,
            MessengerFeatureId.HIDE_KEYWORD_MESSAGES,
            MessengerFeatureId.CONFIRM_BEFORE_STRANGERS,
            MessengerFeatureId.HIDE_CALL_BUTTONS,
            MessengerFeatureId.CONFIRM_BEFORE_CALL,
            MessengerFeatureId.LOCAL_READ_STATE,
            MessengerFeatureId.MARK_CHATS_READ_LOCALLY,
            MessengerFeatureId.MARK_READ_BUTTON,
            MessengerFeatureId.SPECIAL_CONTACTS,
            MessengerFeatureId.SEEN_MESSAGE_BORDERS,
            MessengerFeatureId.CLEAN_TRACKING_URLS,
            MessengerFeatureId.MESSENGER_APP_LOCK,
            // Ads & AI (11)
            MessengerFeatureId.HIDE_INBOX_ADS,
            MessengerFeatureId.REMOVE_META_AI,
            MessengerFeatureId.HIDE_AI_SUMMARIES,
            MessengerFeatureId.HIDE_AI_STICKERS,
            MessengerFeatureId.HIDE_INBOX_PROMOTIONS,
            MessengerFeatureId.HIDE_CHAT_PROMOTIONS,
            MessengerFeatureId.HIDE_EVENT_PROMOTIONS,
            MessengerFeatureId.HIDE_AD_CONTEXT_BANNER,
            MessengerFeatureId.HIDE_SUGGESTED_REPLIES,
            MessengerFeatureId.HIDE_BUSINESS_SUGGESTIONS,
            MessengerFeatureId.HIDE_GROWTH_PROMPTS,
            // Declutter (28)
            MessengerFeatureId.HIDE_STORIES_TRAY,
            MessengerFeatureId.HIDE_INBOX_SUBTABS,
            MessengerFeatureId.HIDE_PYMK,
            MessengerFeatureId.HIDE_FRIEND_REQUESTS,
            MessengerFeatureId.HIDE_FACEBOOK_BUTTONS,
            MessengerFeatureId.HIDE_PEOPLE_TAB,
            MessengerFeatureId.HIDE_NOTIFICATIONS_TAB,
            MessengerFeatureId.HIDE_CHAT_MOMENTS,
            MessengerFeatureId.HIDE_REELS_BADGE,
            MessengerFeatureId.HIDE_AVATAR_STICKERS,
            MessengerFeatureId.HIDE_CUSTOMIZE_BUTTON,
            MessengerFeatureId.HIDE_MARK_READ_ACTION,
            MessengerFeatureId.HIDE_RECENT_PHOTO_CARD,
            MessengerFeatureId.HIDE_INSTANTS_BUTTON,
            MessengerFeatureId.HIDE_CREATE_STORY_TILE,
            MessengerFeatureId.HIDE_CALL_GAMES,
            MessengerFeatureId.HIDE_NEW_MESSAGE_BUTTON,
            MessengerFeatureId.HIDE_VIEW_PROFILE_BUTTON,
            MessengerFeatureId.HIDE_ADD_FRIEND,
            MessengerFeatureId.HIDE_CHOSEN_CHATS,
            MessengerFeatureId.HIDE_JOINED_COMMUNITY_CHATS,
            MessengerFeatureId.HIDE_SEARCH_SUGGESTED,
            MessengerFeatureId.HIDE_SEARCH_REELS,
            MessengerFeatureId.HIDE_SEARCH_STRANGERS,
            MessengerFeatureId.KEEP_SEARCH_BAR,
            MessengerFeatureId.RESTORE_OLD_EMOJI_DRAWER,
            MessengerFeatureId.KEEP_EMOJI_SEARCH,
            MessengerFeatureId.CHAT_BAR_PLUS,
            // Media (19)
            MessengerFeatureId.ORIGINAL_PHOTO_QUALITY,
            MessengerFeatureId.ORIGINAL_VIDEO_PASSTHROUGH,
            MessengerFeatureId.FIX_XHE_AUDIO_VIDEO,
            MessengerFeatureId.FIX_CHAT_HEAD_VIDEO,
            MessengerFeatureId.CHANGE_PHOTOS_PICKER_PACKAGE,
            MessengerFeatureId.FIX_PHOTOS_PICKER,
            MessengerFeatureId.SAVE_QUICKSNAP_VIEWONCE,
            MessengerFeatureId.SAVE_ANY_STORY,
            MessengerFeatureId.SAVE_VOICE_MESSAGES,
            MessengerFeatureId.SAVE_VOICE_BUTTON,
            MessengerFeatureId.OFFER_VIEW_ONCE_EVERYWHERE,
            MessengerFeatureId.PASTE_PHOTO_TO_COMPOSER,
            MessengerFeatureId.OPEN_GALLERY_APP,
            MessengerFeatureId.PUT_GALLERY_PICKS_IN_CHAT,
            MessengerFeatureId.USE_PHONE_CAMERA_APP,
            MessengerFeatureId.SEND_INSTANTS_FROM_GALLERY,
            MessengerFeatureId.PUT_WORDS_ABOVE_PHOTO,
            MessengerFeatureId.CUSTOM_CHAT_SOUNDS,
            MessengerFeatureId.CUSTOM_NEW_MESSAGE_SOUND,
            // Conversations (24)
            MessengerFeatureId.OPEN_LINKS_EXTERNALLY,
            MessengerFeatureId.PLAY_VIDEO_LINKS_IN_CHAT,
            MessengerFeatureId.DISABLE_DISAPPEARING_SWIPE,
            MessengerFeatureId.WRITE_LONGER_NOTES,
            MessengerFeatureId.HOLD_STORY_AT_END,
            MessengerFeatureId.OPEN_CHAT_SOUND,
            MessengerFeatureId.QUICKSNAP_SELECT_ALL,
            MessengerFeatureId.TYPING_IN_CHAT_LIST,
            MessengerFeatureId.CHAT_PREVIEW_LONG_PRESS,
            MessengerFeatureId.BIGGER_CHAT_PREVIEW,
            MessengerFeatureId.KEEP_TAPS_IN_CHAT_PREVIEW,
            MessengerFeatureId.BOLD_ITALIC_TEXT,
            MessengerFeatureId.AUTO_REPLY,
            MessengerFeatureId.HIDE_YOUR_STORY_ON_SHARE,
            MessengerFeatureId.PIN_MORE_CHATS,
            MessengerFeatureId.SHOW_PINNED_MESSAGES,
            MessengerFeatureId.SELECT_ALL_CHATS,
            MessengerFeatureId.JUMP_TO_FIRST_OR_DATE,
            MessengerFeatureId.SEARCH_SAVED_MESSAGES,
            MessengerFeatureId.SCHEDULED_MESSAGES,
            MessengerFeatureId.UNSEND_SEVERAL_MESSAGES,
            MessengerFeatureId.CUSTOMIZE_MESSAGE_ACTIONS,
            MessengerFeatureId.HIDE_CHAT_MENU_ITEMS,
            MessengerFeatureId.HIDE_PROFILE_MENU_ITEMS,
            MessengerFeatureId.MESSAGE_LOG_EXPORT,
            MessengerFeatureId.QUICK_REPLY_TEMPLATES,
            MessengerFeatureId.CHAT_FOCUS_TIMER,
            // Appearance (31)
            MessengerFeatureId.AMOLED_DARK_THEME,
            MessengerFeatureId.MATERIAL_YOU_THEME,
            MessengerFeatureId.LIQUID_GLASS_TAB_BAR,
            MessengerFeatureId.FLOATING_TAB_BAR,
            MessengerFeatureId.SEE_THROUGH_TAB_BAR,
            MessengerFeatureId.HIDE_TAB_BAR_SCROLLING,
            MessengerFeatureId.SWIPE_BETWEEN_TABS,
            MessengerFeatureId.CUSTOM_TAB_ICONS,
            MessengerFeatureId.TRANSLUCENT_CHAT_BARS,
            MessengerFeatureId.ENABLE_CHAT_HEADS_SPLIT,
            MessengerFeatureId.KEEP_SCREEN_AWAKE,
            MessengerFeatureId.CUSTOM_APP_NAME,
            MessengerFeatureId.HIDE_STORIES_TAB,
            MessengerFeatureId.SHOW_MENU_TAB,
            MessengerFeatureId.SHOW_PEOPLE_TAB,
            MessengerFeatureId.SHOW_SETTINGS_TAB,
            MessengerFeatureId.SHOW_INSTANTS_TAB,
            MessengerFeatureId.HIDE_TAB_LABELS,
            MessengerFeatureId.HIDE_TAB_BADGES,
            MessengerFeatureId.USE_SYSTEM_EMOJI,
            MessengerFeatureId.USE_OWN_FONT,
            MessengerFeatureId.ALLOW_LANDSCAPE,
            MessengerFeatureId.SCREEN_REFRESH_RATE,
            MessengerFeatureId.BLUR_BEHIND_MENUS,
            MessengerFeatureId.SLIDE_CHAT_TRANSITIONS,
            MessengerFeatureId.THIN_STORY_RINGS,
            MessengerFeatureId.SQUARE_PROFILE_PICTURES,
            MessengerFeatureId.SMALLER_STORIES_ROW,
            MessengerFeatureId.INVISIBLE_BUTTONS,
            MessengerFeatureId.CUSTOM_HOME_HEADER,
            MessengerFeatureId.CUSTOM_LAUNCHER_ICON,
            // Tracking (7)
            MessengerFeatureId.BLOCK_ANALYTICS,
            MessengerFeatureId.STOP_ATTRIBUTION_UPLOADS,
            MessengerFeatureId.STOP_AD_EVENTS,
            MessengerFeatureId.STOP_DWELL_TRACKING,
            MessengerFeatureId.STOP_MQTT_TELEMETRY,
            MessengerFeatureId.STOP_PHONEID_SYNC,
            MessengerFeatureId.SPOOF_PACKAGE_VERSION,
            MessengerFeatureId.DISABLE_AUDIENCE_NETWORK,
            MessengerFeatureId.REMOVE_QUICKSNAP,
            // Wave V (+8)
            MessengerFeatureId.MINICHAT_BOUNDS_ROTATION_GUARD,
            MessengerFeatureId.PRE_SEND_EXIF_SCRUBBER,
            MessengerFeatureId.VOICE_SPEED_MEMORY,
            MessengerFeatureId.METERED_MEDIA_PRELOAD_GUARD,
            MessengerFeatureId.COMPACT_REPLY_QUOTE_PREVIEW,
            MessengerFeatureId.HIGH_CONTRAST_CHAT_TIMESTAMPS,
            MessengerFeatureId.DOUBLE_BACK_EXIT_GUARD,
            MessengerFeatureId.THERMAL_SCROLL_GOVERNOR,
        )
        assertEquals(174, kotlinIds.size)

        val root = resolveRepoRoot()
        val featureFile = File(root, "extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerPatchFeature.java")
        assertTrue(featureFile.isFile, "Missing ${featureFile.absolutePath}")
        val src = featureFile.readText()
        val javaIds = Regex("""\b[A-Z0-9_]+\(\s*"([a-z0-9_]+)",""").findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(kotlinIds, javaIds, "Mismatch between MessengerFeatureId and MessengerPatchFeature.java")
    }

    @Test
    fun `required extension classes and Wave 3 DEX bridge methods exist with zero root dependencies`() {
        val root = resolveRepoRoot()
        val javaDir = File(root, "extensions/messenger/src/main/java/app/zaxor/extension/messenger")
        val requiredJava = listOf(
            "MessengerI18n.java",
            "MessengerLogger.java",
            "MessengerPatchFeature.java",
            "MessengerSettings.java",
            "MessengerSignature.java",
            "MessengerMessageLog.java",
            "MessengerQuickTemplates.java",
            "MessengerFocusTimer.java",
            "MessengerMediaHelpers.java",
            "MessengerQuicksnapHelpers.java",
            "MessengerCloneCompat.java",
            "MessengerVoiceAndStoryHelpers.java",
            "MessengerPrivacySafetyHelpers.java",
            "MessengerAppearanceNavHelpers.java",
            "MessengerGlassTabBar.java",
            "MessengerSystemAndCallsHelpers.java",
            "MessengerPrivacyAndContactsHelpers.java",
            "MessengerInboxAndChatHelpers.java",
            "MessengerMediaAndMenusHelpers.java",
            "MessengerAppearanceWave3Helpers.java",
            "MessengerGalleryActivity.java",
            "MessengerCameraActivity.java",
            "MessengerCameraProvider.java",
            "MessengerLocalSearchActivity.java",
            "MessengerScheduledSendReceiver.java",
            "MessengerRuntime.java",
            "MessengerSettingsUi.java",
            "MessengerVectorIcons.java",
            "MessengerLinkCleaner.java",
            "MessengerAppLock.java",
            "MessengerWaveVHelpers.java",
            "MessengerSettingsDialog.java",
            "MessengerSettingsActivity.java",
        )
        requiredJava.forEach { file ->
            assertTrue(File(javaDir, file).isFile, "Missing $file")
        }

        val sysCalls = File(javaDir, "MessengerSystemAndCallsHelpers.java").readText()
        listOf(
            "setOriginalVersionCode",
            "readVersionCode",
            "readLongVersionCode",
            "setSpoofedInstallerPackage",
            "getSpoofedInstaller",
            "getSpoofedPackageSource",
            "setGmscoreBundled",
            "gmsAvailability",
            "shouldBypassPlatformCredentialManager",
            "allowCarExtension",
            "enrichCarExtensionBundle",
            "filterMessageNotificationForQuietMode",
            "appendJavaAudioOverlayLayer",
            "onCallPlayoutStarted",
            "onCallPlayoutStopped",
            "onFarEndPcm",
            "onNearEndPcm",
        ).forEach { assertTrue(sysCalls.contains(it), "MessengerSystemAndCallsHelpers missing $it") }

        val privContacts = File(javaDir, "MessengerPrivacyAndContactsHelpers.java").readText()
        listOf(
            "filterTitleBarButtons",
            "blankAddFriendSlots",
            "onPresenceItemCreated",
            "onTypingBroadcast",
            "registerChatSeenMethod",
            "onChatSeenBroadcast",
            "recordHeldChatSeen",
            "recordHeldE2eeMarker",
            "registerSdkThreadMapping",
            "shouldSuppressModularMarkRead",
            "hasHeldReadForThread",
            "onConfirmedReadWatermark",
            "onComponentHostDispatchDraw",
        ).forEach { assertTrue(privContacts.contains(it), "MessengerPrivacyAndContactsHelpers missing $it") }

        val privSafety = File(javaDir, "MessengerPrivacySafetyHelpers.java").readText()
        listOf(
            "evaluateLocalReadComparison",
            "overrideCommunityThreadUnread",
            "overrideThreadUnread",
            "interceptMarkThreads",
            "onUnreadBadgeUpdate",
            "adjustUnreadBadgeCount",
            "onChatViewOpened",
            "markThreadLocallyReadManual",
            "registerInboxSupplier",
            "registerInboxCoordinator",
            "setInboxRefreshMethodName",
            "setSummaryTimestampFields",
        ).forEach { assertTrue(privSafety.contains(it), "MessengerPrivacySafetyHelpers missing $it") }

        val inboxChat = File(javaDir, "MessengerInboxAndChatHelpers.java").readText()
        listOf(
            "chatBarPlusFlag",
            "onMsysChatViewCreated",
            "filterInboxThreadSummaries",
            "pinnedChatLimit",
            "onMultiSelectBarBuilt",
            "onChatSearchQuery",
            "unsendPickMoreLabel",
            "setPinnedSheetShowMethod",
            "setUnsendExecutorMeta",
        ).forEach { assertTrue(inboxChat.contains(it), "MessengerInboxAndChatHelpers missing $it") }

        val mediaMenus = File(javaDir, "MessengerMediaAndMenusHelpers.java").readText()
        listOf(
            "onLogoLongPressed",
            "maybeSwapExternalMediaIntent",
            "maybeSwapMediaRequestCode",
            "forceGalleryTrayEnabled",
            "isTrustedCapturedUri",
            "replaceInstantFrameIfReady",
            "shouldSendCaptionBeforeMedia",
            "tryPlayVideoLinkInChat",
            "onVoiceUriResolved",
            "openCustomChatSoundFd",
            "filterMessageActions",
            "filterChatLongPressRows",
            "filterProfilePopupMenu",
        ).forEach { assertTrue(mediaMenus.contains(it), "MessengerMediaAndMenusHelpers missing $it") }

        val appW3 = File(javaDir, "MessengerAppearanceWave3Helpers.java").readText()
        listOf(
            "remapMaterialYouDarkColor",
            "DARK_080809",
            "floatingTabBarFlag",
            "seeThroughTabBarColor",
            "tabBarScrollAwayFlag",
            "setTabSwipeRoute",
            "wrapTabRootForSwipe",
            "customizeTabIcon",
            "avatarIsCircular",
            "avatarCornerRadius",
            "avatarCornerRadii",
            "setAvatarTileShape",
            "drawAvatarOval",
            "resolveCustomFont",
            "applyCustomFontToTextView",
        ).forEach { assertTrue(appW3.contains(it), "MessengerAppearanceWave3Helpers missing $it") }

        // Strict static non-root hygiene check across ALL Messenger extension Java + patch Kotlin files
        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "/sbin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder",
            "de.robv.android",
            "lsposed",
            "magisk",
            "kernelsu",
        )
        val ktDir = File(root, "patches/src/main/kotlin/app/zaxor/patches/messenger")
        val allSources = javaDir.walkTopDown().filter { it.extension == "java" }.toList() +
            ktDir.walkTopDown().filter { it.extension == "kt" }.toList()
        assertTrue(allSources.size >= 145, "Expected >= 145 Messenger source files, found ${allSources.size}")
        for (file in allSources) {
            val contentLower = file.readText().lowercase()
            for (token in forbiddenTokens) {
                assertFalse(contentLower.contains(token.lowercase()), "Forbidden root/hook token '$token' found in ${file.name}")
            }
        }
    }
}
