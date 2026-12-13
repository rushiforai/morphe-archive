/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/test/kotlin/app/zaxor/patches/messenger/MessengerExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Strict 82-patch curated flagship contract & non-root hygiene tests for Messenger X0R

package app.zaxor.patches.messenger

import app.zaxor.patches.messenger.ads.disableAudienceNetworkPatch
import app.zaxor.patches.messenger.ads.hideAiStickersPatch
import app.zaxor.patches.messenger.ads.hideAiSummariesPatch
import app.zaxor.patches.messenger.ads.hideChatPromotionsPatch
import app.zaxor.patches.messenger.ads.hideGrowthPromptsPatch
import app.zaxor.patches.messenger.ads.hideInboxAdsPatch
import app.zaxor.patches.messenger.ads.hideInboxPromotionsPatch
import app.zaxor.patches.messenger.ads.removeMetaAiPatch
import app.zaxor.patches.messenger.appearance.amoledDarkThemePatch
import app.zaxor.patches.messenger.appearance.blurBehindMenusPatch
import app.zaxor.patches.messenger.appearance.customHomeHeaderPatch
import app.zaxor.patches.messenger.appearance.enableChatHeadsAndSplitScreenPatch
import app.zaxor.patches.messenger.appearance.floatingTabBarPatch
import app.zaxor.patches.messenger.appearance.hideStoriesTabPatch
import app.zaxor.patches.messenger.appearance.hideTabBadgesPatch
import app.zaxor.patches.messenger.appearance.hideTabBarWhileScrollingPatch
import app.zaxor.patches.messenger.appearance.hideTabLabelsPatch
import app.zaxor.patches.messenger.appearance.materialYouThemePatch
import app.zaxor.patches.messenger.appearance.screenRefreshRatePatch
import app.zaxor.patches.messenger.appearance.seeThroughTabBarPatch
import app.zaxor.patches.messenger.appearance.slideChatTransitionsPatch
import app.zaxor.patches.messenger.appearance.swipeBetweenTabsPatch
import app.zaxor.patches.messenger.appearance.translucentChatBarsPatch
import app.zaxor.patches.messenger.appearance.useOwnFontPatch
import app.zaxor.patches.messenger.appearance.useSystemEmojiPatch
import app.zaxor.patches.messenger.appearance.x0rCustomChatAudioPatch
import app.zaxor.patches.messenger.appearance.x0rFreeLandscapePatch
import app.zaxor.patches.messenger.conversations.biggerChatPreviewPatch
import app.zaxor.patches.messenger.conversations.boldItalicTextPatch
import app.zaxor.patches.messenger.conversations.chatPreviewLongPressPatch
import app.zaxor.patches.messenger.conversations.confirmBeforeLikePatch
import app.zaxor.patches.messenger.conversations.disableDisappearingSwipePatch
import app.zaxor.patches.messenger.conversations.exactMessageTimestampPatch
import app.zaxor.patches.messenger.conversations.inlineTranslatePatch
import app.zaxor.patches.messenger.conversations.keepTapsInChatPreviewPatch
import app.zaxor.patches.messenger.conversations.miniChatBoundsRotationGuardPatch
import app.zaxor.patches.messenger.conversations.openLinksExternallyPatch
import app.zaxor.patches.messenger.conversations.pinMoreChatsPatch
import app.zaxor.patches.messenger.conversations.preSendExifScrubberPatch
import app.zaxor.patches.messenger.conversations.smartAutoReplyPatch
import app.zaxor.patches.messenger.conversations.typingInChatListPatch
import app.zaxor.patches.messenger.conversations.unsendSeveralMessagesPatch
import app.zaxor.patches.messenger.conversations.writeLongerNotesPatch
import app.zaxor.patches.messenger.conversations.x0rActionMenuEditorPatch
import app.zaxor.patches.messenger.conversations.x0rBatchSelectRestrictedPatch
import app.zaxor.patches.messenger.conversations.x0rE2eePinnedBannerPatch
import app.zaxor.patches.messenger.conversations.x0rInlineVideoPipPatch
import app.zaxor.patches.messenger.conversations.x0rKeywordShieldPatch
import app.zaxor.patches.messenger.conversations.x0rScheduledDispatchPatch
import app.zaxor.patches.messenger.conversations.x0rSendAnyFilePatch
import app.zaxor.patches.messenger.conversations.x0rQuickMacrosPatch
import app.zaxor.patches.messenger.conversations.x0rVoiceSpeedStudioPatch
import app.zaxor.patches.messenger.conversations.x0rPrivacyBlurModePatch
import app.zaxor.patches.messenger.conversations.x0rCustomWallpaperPatch
import app.zaxor.patches.messenger.conversations.x0rAvatarHdViewerPatch
import app.zaxor.patches.messenger.conversations.x0rDoubleTapActionPatch
import app.zaxor.patches.messenger.conversations.x0rSmartCacheCleanerPatch
import app.zaxor.patches.messenger.conversations.x0rContactNotesPatch
import app.zaxor.patches.messenger.conversations.x0rMessageReminderPatch
import app.zaxor.patches.messenger.conversations.x0rVaultEncryptedBackupPatch
import app.zaxor.patches.messenger.conversations.x0rChatFontScalePatch
import app.zaxor.patches.messenger.conversations.x0rAutoMuteVideosPatch
import app.zaxor.patches.messenger.conversations.x0rChatQuickDockPatch
import app.zaxor.patches.messenger.conversations.x0rPhotoWatermarkPatch
import app.zaxor.patches.messenger.conversations.x0rSensitiveLeakGuardPatch
import app.zaxor.patches.messenger.conversations.x0rVaultHtmlExporterPatch
import app.zaxor.patches.messenger.appearance.x0rCustomAppIconPatch
import app.zaxor.patches.messenger.appearance.x0rMetaOneAppIconsPatch
import app.zaxor.patches.messenger.appearance.x0rUnlockHiddenFeaturesPatch
import app.zaxor.patches.messenger.appearance.x0rQuicksnapDailyVaultPatch
import app.zaxor.patches.messenger.appearance.x0rCustomAppNamePatch
import app.zaxor.patches.messenger.appearance.x0rCustomAccentColorPatch
import app.zaxor.patches.messenger.appearance.x0rHideReelsTabBadgePatch
import app.zaxor.patches.messenger.appearance.x0rCompactInboxDensityPatch
import app.zaxor.patches.messenger.appearance.x0rHideChatAvatarsPrivacyPatch
import app.zaxor.patches.messenger.appearance.x0rOledStatusNavBarsPatch
import app.zaxor.patches.messenger.privacy.x0rHideActiveNowBarPatch
import app.zaxor.patches.messenger.privacy.x0rHideChannelSuggestionsPatch
import app.zaxor.patches.messenger.privacy.x0rHideMarketplaceThreadsPatch
import app.zaxor.patches.messenger.privacy.x0rDisableLinkPreviewsPatch
import app.zaxor.patches.messenger.privacy.x0rDisableAutoPlayGifsPatch
import app.zaxor.patches.messenger.privacy.x0rCopyWithoutFormattingPatch
import app.zaxor.patches.messenger.privacy.x0rIncognitoKeyboardPatch
import app.zaxor.patches.messenger.privacy.x0rPreventAccidentalVoiceRecordPatch
import app.zaxor.patches.messenger.privacy.x0rKeepScreenOnInChatPatch
import app.zaxor.patches.messenger.privacy.x0rBlockAdAttributionLinksPatch
import app.zaxor.patches.messenger.privacy.x0rVaultAutoPrunePolicyPatch
import app.zaxor.patches.messenger.privacy.x0rSessionDiagnosticsDashboardPatch
import app.zaxor.patches.messenger.conversations.x0rThreadTimeJumpPatch
import app.zaxor.patches.messenger.declutter.hideChosenChatsPatch
import app.zaxor.patches.messenger.declutter.hideCreateStoryTilePatch
import app.zaxor.patches.messenger.declutter.hideFacebookButtonsPatch
import app.zaxor.patches.messenger.declutter.hideFriendRequestsPatch
import app.zaxor.patches.messenger.declutter.hideInstantsButtonPatch
import app.zaxor.patches.messenger.declutter.hidePymkPatch
import app.zaxor.patches.messenger.declutter.hideSearchStrangersPatch
import app.zaxor.patches.messenger.declutter.hideSearchSuggestedPatch
import app.zaxor.patches.messenger.declutter.hideStoriesTrayPatch
import app.zaxor.patches.messenger.declutter.keepSearchBarPatch
import app.zaxor.patches.messenger.declutter.x0rCleanInboxSubtabsPatch
import app.zaxor.patches.messenger.media.fixChatHeadVideoPatch
import app.zaxor.patches.messenger.media.fixPhotosPickerPatch
import app.zaxor.patches.messenger.media.fixXheAudioVideoPatch
import app.zaxor.patches.messenger.media.mediaViewHdSaverPatch
import app.zaxor.patches.messenger.media.originalPhotoQualityPatch
import app.zaxor.patches.messenger.media.originalVideoPassthroughPatch
import app.zaxor.patches.messenger.media.saveAnyStoryPatch
import app.zaxor.patches.messenger.media.saveVoiceButtonPatch
import app.zaxor.patches.messenger.media.saveVoiceMessagesPatch
import app.zaxor.patches.messenger.media.x0rClipboardImagePastePatch
import app.zaxor.patches.messenger.media.x0rNativeCameraStoryPatch
import app.zaxor.patches.messenger.media.x0rStoryFreezeEndPatch
import app.zaxor.patches.messenger.media.x0rUniversalViewOncePatch
import app.zaxor.patches.messenger.privacy.anonymousStoriesPatch
import app.zaxor.patches.messenger.privacy.appearOfflinePatch
import app.zaxor.patches.messenger.privacy.blockMetaAiChatsPatch
import app.zaxor.patches.messenger.privacy.cleanTrackingUrlsPatch
import app.zaxor.patches.messenger.privacy.confirmBeforeCallPatch
import app.zaxor.patches.messenger.privacy.hideDeliveryReceiptsPatch
import app.zaxor.patches.messenger.privacy.hideReadReceiptsPatch
import app.zaxor.patches.messenger.privacy.hideTypingIndicatorPatch
import app.zaxor.patches.messenger.privacy.localReadStatePatch
import app.zaxor.patches.messenger.privacy.markChatsReadLocallyPatch
import app.zaxor.patches.messenger.privacy.markReadButtonPatch
import app.zaxor.patches.messenger.privacy.messengerAppLockPatch
import app.zaxor.patches.messenger.privacy.phishingLinkGuardPatch
import app.zaxor.patches.messenger.privacy.recalledMessageVaultPatch
import app.zaxor.patches.messenger.privacy.recordCallsPatch
import app.zaxor.patches.messenger.privacy.secureChatPatch
import app.zaxor.patches.messenger.privacy.showRecoveryCodePatch
import app.zaxor.patches.messenger.privacy.x0rEphemeralCapturePatch
import app.zaxor.patches.messenger.privacy.x0rPerChatLockPatch
import app.zaxor.patches.messenger.privacy.x0rSilentIncomingCallsPatch
import app.zaxor.patches.messenger.privacy.x0rStrangerSendGuardPatch
import app.zaxor.patches.messenger.privacy.x0rVipPresenceRadarPatch
import app.zaxor.patches.messenger.settings.messengerMobileConfigLabPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.setup.cloneCompatPatch
import app.zaxor.patches.messenger.setup.cloneInstallPatch
import app.zaxor.patches.messenger.setup.installBesideMetaAppsPatch
import app.zaxor.patches.messenger.setup.keepChatPopupsPatch
import app.zaxor.patches.messenger.setup.openSettingsFromMenuPatch
import app.zaxor.patches.messenger.setup.restoreTrustPatch
import app.zaxor.patches.messenger.setup.skipPasskeyLoginPatch
import app.zaxor.patches.messenger.setup.x0rBlockUpdateNagsPatch
import app.zaxor.patches.messenger.setup.x0rCallCaptionsBridgePatch
import app.zaxor.patches.messenger.shared.MessengerConstants
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.tracking.blockAnalyticsUploadsPatch
import app.zaxor.patches.messenger.tracking.spoofPackageVersionPatch
import app.zaxor.patches.messenger.tracking.stopMqttTelemetryPatch
import app.zaxor.patches.messenger.tracking.stopPhoneIdSyncPatch
import app.zaxor.patches.messenger.tracking.x0rDeepPrivacyFirewallPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MessengerExtensionSyncTest {

    private val allPatches = listOf(
        // 1. Setup & Coexistence (7) + Settings Hub (1) = 8
        installBesideMetaAppsPatch,
        restoreTrustPatch,
        skipPasskeyLoginPatch,
        keepChatPopupsPatch,
        cloneCompatPatch,
        cloneInstallPatch,
        openSettingsFromMenuPatch,
        messengerSettingsMenuPatch,
        x0rBlockUpdateNagsPatch,
        x0rCallCaptionsBridgePatch,
        x0rSendAnyFilePatch,
        x0rQuickMacrosPatch,
        x0rVoiceSpeedStudioPatch,
        x0rPrivacyBlurModePatch,
        x0rCustomWallpaperPatch,
        x0rAvatarHdViewerPatch,
        x0rDoubleTapActionPatch,
        x0rSmartCacheCleanerPatch,
        x0rContactNotesPatch,
        x0rMessageReminderPatch,
        x0rVaultEncryptedBackupPatch,
        x0rChatFontScalePatch,
        x0rAutoMuteVideosPatch,
        x0rChatQuickDockPatch,
        messengerMobileConfigLabPatch,
        // 2. Privacy, Ghost Mode & Security (16)
        hideReadReceiptsPatch,
        localReadStatePatch,
        markChatsReadLocallyPatch,
        markReadButtonPatch,
        hideTypingIndicatorPatch,
        hideDeliveryReceiptsPatch,
        appearOfflinePatch,
        anonymousStoriesPatch,
        messengerAppLockPatch,
        secureChatPatch,
        confirmBeforeCallPatch,
        recordCallsPatch,
        cleanTrackingUrlsPatch,
        blockMetaAiChatsPatch,
        showRecoveryCodePatch,
        preSendExifScrubberPatch,
        recalledMessageVaultPatch,
        phishingLinkGuardPatch,
        x0rEphemeralCapturePatch,
        x0rSilentIncomingCallsPatch,
        x0rPerChatLockPatch,
        x0rStrangerSendGuardPatch,
        x0rVipPresenceRadarPatch,
        // 3. Ads & Meta AI (8)
        hideInboxAdsPatch,
        removeMetaAiPatch,
        hideAiSummariesPatch,
        hideAiStickersPatch,
        hideInboxPromotionsPatch,
        hideChatPromotionsPatch,
        hideGrowthPromptsPatch,
        disableAudienceNetworkPatch,
        // 4. Inbox & Search Declutter (10)
        hideFacebookButtonsPatch,
        hidePymkPatch,
        hideFriendRequestsPatch,
        hideStoriesTrayPatch,
        hideCreateStoryTilePatch,
        hideInstantsButtonPatch,
        hideChosenChatsPatch,
        hideSearchSuggestedPatch,
        hideSearchStrangersPatch,
        keepSearchBarPatch,
        x0rCleanInboxSubtabsPatch,
        // 5. Media, Quality & Voice (8)
        originalPhotoQualityPatch,
        originalVideoPassthroughPatch,
        fixXheAudioVideoPatch,
        fixChatHeadVideoPatch,
        fixPhotosPickerPatch,
        saveAnyStoryPatch,
        saveVoiceButtonPatch,
        saveVoiceMessagesPatch,
        mediaViewHdSaverPatch,
        x0rStoryFreezeEndPatch,
        x0rUniversalViewOncePatch,
        x0rClipboardImagePastePatch,
        x0rNativeCameraStoryPatch,
        // 6. Conversations & UX (13)
        chatPreviewLongPressPatch,
        biggerChatPreviewPatch,
        keepTapsInChatPreviewPatch,
        pinMoreChatsPatch,
        typingInChatListPatch,
        unsendSeveralMessagesPatch,
        writeLongerNotesPatch,
        openLinksExternallyPatch,
        disableDisappearingSwipePatch,
        boldItalicTextPatch,
        confirmBeforeLikePatch,
        inlineTranslatePatch,
        smartAutoReplyPatch,
        exactMessageTimestampPatch,
        x0rScheduledDispatchPatch,
        x0rThreadTimeJumpPatch,
        x0rE2eePinnedBannerPatch,
        x0rInlineVideoPipPatch,
        x0rKeywordShieldPatch,
        x0rActionMenuEditorPatch,
        x0rBatchSelectRestrictedPatch,
        // 7. Appearance, iOS 27.3 RC Liquid Glass & Chat Heads (18 + Settings liquid_glass_tab_bar = 19)
        translucentChatBarsPatch,
        floatingTabBarPatch,
        seeThroughTabBarPatch,
        blurBehindMenusPatch,
        enableChatHeadsAndSplitScreenPatch,
        miniChatBoundsRotationGuardPatch,
        amoledDarkThemePatch,
        materialYouThemePatch,
        screenRefreshRatePatch,
        slideChatTransitionsPatch,
        swipeBetweenTabsPatch,
        hideTabBarWhileScrollingPatch,
        hideTabLabelsPatch,
        hideTabBadgesPatch,
        hideStoriesTabPatch,
        customHomeHeaderPatch,
        useSystemEmojiPatch,
        useOwnFontPatch,
        x0rFreeLandscapePatch,
        x0rCustomChatAudioPatch,
        // 8. Tracking & System (4)
        blockAnalyticsUploadsPatch,
        stopMqttTelemetryPatch,
        stopPhoneIdSyncPatch,
        spoofPackageVersionPatch,
        x0rDeepPrivacyFirewallPatch,
        x0rPhotoWatermarkPatch,
        x0rSensitiveLeakGuardPatch,
        x0rVaultHtmlExporterPatch,
        // Wave G (10) & Wave H (12) -> 151 total
        x0rCustomAppIconPatch,
        x0rMetaOneAppIconsPatch,
        x0rUnlockHiddenFeaturesPatch,
        x0rQuicksnapDailyVaultPatch,
        x0rCustomAppNamePatch,
        x0rCustomAccentColorPatch,
        x0rHideReelsTabBadgePatch,
        x0rCompactInboxDensityPatch,
        x0rHideChatAvatarsPrivacyPatch,
        x0rOledStatusNavBarsPatch,
        x0rHideActiveNowBarPatch,
        x0rHideChannelSuggestionsPatch,
        x0rHideMarketplaceThreadsPatch,
        x0rDisableLinkPreviewsPatch,
        x0rDisableAutoPlayGifsPatch,
        x0rCopyWithoutFormattingPatch,
        x0rIncognitoKeyboardPatch,
        x0rPreventAccidentalVoiceRecordPatch,
        x0rKeepScreenOnInChatPatch,
        x0rBlockAdAttributionLinksPatch,
        x0rVaultAutoPrunePolicyPatch,
        x0rSessionDiagnosticsDashboardPatch,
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
    fun `all 151 curated Messenger patches have unique names and target com_facebook_orca`() {
        assertEquals(151, allPatches.size)
        val names = allPatches.mapNotNull { it.name }
        assertEquals(allPatches.size, names.size)
        assertEquals(allPatches.size, names.toSet().size)
        assertTrue(floatingTabBarPatch.default, "Floating tab bar must default ON for full iOS 27.3 Liquid Glass combo")
        assertTrue(seeThroughTabBarPatch.default, "See-through tab bar must default ON for full iOS 27.3 Liquid Glass combo")
        assertTrue(translucentChatBarsPatch.default, "Liquid Glass chat bars must default ON")
        allPatches.forEach { p ->
            assertTrue(!p.description.isNullOrBlank(), "Missing description for ${p.name}")
            val compat = p.compatibility?.singleOrNull()
            assertEquals(MessengerConstants.PACKAGE_NAME, compat?.packageName, "${p.name} missing Messenger compatibility")
            assertEquals(
                listOf("590.0.0.61.199"),
                compat?.targets?.map { it.version },
                "${p.name} must target only latest Messenger 590.0.0.61.199",
            )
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
            // Setup (7)
            MessengerFeatureId.INSTALL_BESIDE_META_APPS,
            MessengerFeatureId.RESTORE_TRUST,
            MessengerFeatureId.SKIP_PASSKEY_LOGIN,
            MessengerFeatureId.KEEP_CHAT_POPUPS,
            MessengerFeatureId.CLONE_COMPAT,
            MessengerFeatureId.CLONE_INSTALL,
            MessengerFeatureId.OPEN_SETTINGS_FROM_MENU,
            // Privacy (16)
            MessengerFeatureId.HIDE_READ_RECEIPTS,
            MessengerFeatureId.LOCAL_READ_STATE,
            MessengerFeatureId.MARK_CHATS_READ_LOCALLY,
            MessengerFeatureId.MARK_READ_BUTTON,
            MessengerFeatureId.HIDE_TYPING_INDICATOR,
            MessengerFeatureId.HIDE_DELIVERY_RECEIPTS,
            MessengerFeatureId.APPEAR_OFFLINE,
            MessengerFeatureId.ANONYMOUS_STORIES,
            MessengerFeatureId.MESSENGER_APP_LOCK,
            MessengerFeatureId.SECURE_CHAT,
            MessengerFeatureId.CONFIRM_BEFORE_CALL,
            MessengerFeatureId.RECORD_CALLS,
            MessengerFeatureId.CLEAN_TRACKING_URLS,
            MessengerFeatureId.BLOCK_META_AI_CHATS,
            MessengerFeatureId.SHOW_RECOVERY_CODE,
            MessengerFeatureId.PRE_SEND_EXIF_SCRUBBER,
            MessengerFeatureId.RECALLED_MESSAGE_VAULT,
            MessengerFeatureId.PHISHING_LINK_GUARD,
            // Ads & AI (8)
            MessengerFeatureId.HIDE_INBOX_ADS,
            MessengerFeatureId.REMOVE_META_AI,
            MessengerFeatureId.HIDE_AI_SUMMARIES,
            MessengerFeatureId.HIDE_AI_STICKERS,
            MessengerFeatureId.HIDE_INBOX_PROMOTIONS,
            MessengerFeatureId.HIDE_CHAT_PROMOTIONS,
            MessengerFeatureId.HIDE_GROWTH_PROMPTS,
            MessengerFeatureId.DISABLE_AUDIENCE_NETWORK,
            // Declutter (10)
            MessengerFeatureId.HIDE_FACEBOOK_BUTTONS,
            MessengerFeatureId.HIDE_PYMK,
            MessengerFeatureId.HIDE_FRIEND_REQUESTS,
            MessengerFeatureId.HIDE_STORIES_TRAY,
            MessengerFeatureId.HIDE_CREATE_STORY_TILE,
            MessengerFeatureId.HIDE_INSTANTS_BUTTON,
            MessengerFeatureId.HIDE_CHOSEN_CHATS,
            MessengerFeatureId.HIDE_SEARCH_SUGGESTED,
            MessengerFeatureId.HIDE_SEARCH_STRANGERS,
            MessengerFeatureId.KEEP_SEARCH_BAR,
            // Media (8)
            MessengerFeatureId.ORIGINAL_PHOTO_QUALITY,
            MessengerFeatureId.ORIGINAL_VIDEO_PASSTHROUGH,
            MessengerFeatureId.FIX_XHE_AUDIO_VIDEO,
            MessengerFeatureId.FIX_CHAT_HEAD_VIDEO,
            MessengerFeatureId.FIX_PHOTOS_PICKER,
            MessengerFeatureId.SAVE_ANY_STORY,
            MessengerFeatureId.SAVE_VOICE_BUTTON,
            MessengerFeatureId.SAVE_VOICE_MESSAGES,
            MessengerFeatureId.MEDIA_VIEW_HD_SAVER,
            // Conversations (13)
            MessengerFeatureId.CHAT_PREVIEW_LONG_PRESS,
            MessengerFeatureId.BIGGER_CHAT_PREVIEW,
            MessengerFeatureId.KEEP_TAPS_IN_CHAT_PREVIEW,
            MessengerFeatureId.PIN_MORE_CHATS,
            MessengerFeatureId.TYPING_IN_CHAT_LIST,
            MessengerFeatureId.UNSEND_SEVERAL_MESSAGES,
            MessengerFeatureId.WRITE_LONGER_NOTES,
            MessengerFeatureId.OPEN_LINKS_EXTERNALLY,
            MessengerFeatureId.DISABLE_DISAPPEARING_SWIPE,
            MessengerFeatureId.BOLD_ITALIC_TEXT,
            MessengerFeatureId.CONFIRM_BEFORE_LIKE,
            MessengerFeatureId.INLINE_TRANSLATE,
            MessengerFeatureId.SMART_AUTO_REPLY,
            MessengerFeatureId.EXACT_MESSAGE_TIMESTAMPS,
            MessengerFeatureId.X0R_EPHEMERAL_CAPTURE,
            MessengerFeatureId.X0R_BLOCK_UPDATE_NAGS,
            MessengerFeatureId.X0R_FREE_LANDSCAPE,
            MessengerFeatureId.X0R_STORY_FREEZE_END,
            MessengerFeatureId.X0R_SILENT_INCOMING_CALLS,
            MessengerFeatureId.X0R_DEEP_PRIVACY_FIREWALL,
            MessengerFeatureId.X0R_PER_CHAT_LOCK,
            MessengerFeatureId.X0R_SCHEDULED_DISPATCH,
            MessengerFeatureId.X0R_THREAD_TIME_JUMP,
            MessengerFeatureId.X0R_E2EE_PINNED_BANNER,
            MessengerFeatureId.X0R_UNIVERSAL_VIEW_ONCE,
            MessengerFeatureId.X0R_INLINE_VIDEO_PIP,
            MessengerFeatureId.X0R_CLIPBOARD_IMAGE_PASTE,
            MessengerFeatureId.X0R_NATIVE_CAMERA_STORY,
            MessengerFeatureId.X0R_CLEAN_INBOX_SUBTABS,
            MessengerFeatureId.X0R_KEYWORD_SHIELD,
            MessengerFeatureId.X0R_STRANGER_SEND_GUARD,
            MessengerFeatureId.X0R_VIP_PRESENCE_RADAR,
            MessengerFeatureId.X0R_CUSTOM_CHAT_AUDIO,
            MessengerFeatureId.X0R_ACTION_MENU_EDITOR,
            MessengerFeatureId.X0R_BATCH_SELECT_RESTRICTED,
            MessengerFeatureId.X0R_CALL_CAPTIONS_BRIDGE,
            // Appearance (19)
            MessengerFeatureId.LIQUID_GLASS_TAB_BAR,
            MessengerFeatureId.TRANSLUCENT_CHAT_BARS,
            MessengerFeatureId.FLOATING_TAB_BAR,
            MessengerFeatureId.SEE_THROUGH_TAB_BAR,
            MessengerFeatureId.BLUR_BEHIND_MENUS,
            MessengerFeatureId.ENABLE_CHAT_HEADS_SPLIT,
            MessengerFeatureId.MINICHAT_BOUNDS_ROTATION_GUARD,
            MessengerFeatureId.AMOLED_DARK_THEME,
            MessengerFeatureId.MATERIAL_YOU_THEME,
            MessengerFeatureId.SCREEN_REFRESH_RATE,
            MessengerFeatureId.SLIDE_CHAT_TRANSITIONS,
            MessengerFeatureId.SWIPE_BETWEEN_TABS,
            MessengerFeatureId.HIDE_TAB_BAR_SCROLLING,
            MessengerFeatureId.HIDE_TAB_LABELS,
            MessengerFeatureId.HIDE_TAB_BADGES,
            MessengerFeatureId.HIDE_STORIES_TAB,
            MessengerFeatureId.CUSTOM_HOME_HEADER,
            MessengerFeatureId.USE_SYSTEM_EMOJI,
            MessengerFeatureId.USE_OWN_FONT,
            // Tracking (4)
            MessengerFeatureId.BLOCK_ANALYTICS,
            MessengerFeatureId.STOP_MQTT_TELEMETRY,
            MessengerFeatureId.STOP_PHONEID_SYNC,
            MessengerFeatureId.SPOOF_PACKAGE_VERSION,
            // Wave D (8)
            MessengerFeatureId.X0R_SEND_ANY_FILE,
            MessengerFeatureId.X0R_QUICK_MACROS,
            MessengerFeatureId.X0R_VOICE_SPEED_STUDIO,
            MessengerFeatureId.X0R_PRIVACY_BLUR_MODE,
            MessengerFeatureId.X0R_CUSTOM_WALLPAPER,
            MessengerFeatureId.X0R_AVATAR_HD_VIEWER,
            MessengerFeatureId.X0R_DOUBLE_TAP_ACTION,
            MessengerFeatureId.X0R_SMART_CACHE_CLEANER,
            // Wave E (6)
            MessengerFeatureId.X0R_CONTACT_NOTES,
            MessengerFeatureId.X0R_MESSAGE_REMINDER,
            MessengerFeatureId.X0R_VAULT_ENCRYPTED_BACKUP,
            MessengerFeatureId.X0R_CHAT_FONT_SCALE,
            MessengerFeatureId.X0R_AUTO_MUTE_VIDEOS,
            MessengerFeatureId.X0R_CHAT_QUICK_DOCK,
            MessengerFeatureId.MOBILECONFIG_DEV_LAB,
            // Wave F (3)
            MessengerFeatureId.X0R_PHOTO_WATERMARK,
            MessengerFeatureId.X0R_SENSITIVE_LEAK_GUARD,
            MessengerFeatureId.X0R_VAULT_HTML_EXPORTER,
            // Wave G (10) & Wave H (12)
            MessengerFeatureId.X0R_CUSTOM_APP_ICON,
            MessengerFeatureId.X0R_META_ONE_APP_ICONS,
            MessengerFeatureId.X0R_UNLOCK_HIDDEN_FEATURES,
            MessengerFeatureId.X0R_QUICKSNAP_DAILY_VAULT,
            MessengerFeatureId.X0R_CUSTOM_APP_NAME,
            MessengerFeatureId.X0R_CUSTOM_ACCENT_COLOR,
            MessengerFeatureId.X0R_HIDE_REELS_TAB_BADGE,
            MessengerFeatureId.X0R_COMPACT_INBOX_DENSITY,
            MessengerFeatureId.X0R_HIDE_CHAT_AVATARS_PRIVACY,
            MessengerFeatureId.X0R_OLED_STATUS_NAV_BARS,
            MessengerFeatureId.X0R_HIDE_ACTIVE_NOW_BAR,
            MessengerFeatureId.X0R_HIDE_CHANNEL_SUGGESTIONS,
            MessengerFeatureId.X0R_HIDE_MARKETPLACE_THREADS,
            MessengerFeatureId.X0R_DISABLE_LINK_PREVIEWS,
            MessengerFeatureId.X0R_DISABLE_AUTO_PLAY_GIFS,
            MessengerFeatureId.X0R_COPY_WITHOUT_FORMATTING,
            MessengerFeatureId.X0R_INCOGNITO_KEYBOARD,
            MessengerFeatureId.X0R_PREVENT_ACCIDENTAL_VOICE_RECORD,
            MessengerFeatureId.X0R_KEEP_SCREEN_ON_IN_CHAT,
            MessengerFeatureId.X0R_BLOCK_AD_ATTRIBUTION_LINKS,
            MessengerFeatureId.X0R_VAULT_AUTO_PRUNE_POLICY,
            MessengerFeatureId.X0R_SESSION_DIAGNOSTICS_DASHBOARD,
        )
        assertEquals(151, kotlinIds.size)

        val root = resolveRepoRoot()
        val featureFile = File(root, "extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerPatchFeature.java")
        assertTrue(featureFile.isFile, "Missing ${featureFile.absolutePath}")
        val src = featureFile.readText()
        val javaIds = Regex("""\b[A-Z0-9_]+\(\s*"([a-z0-9_]+)",""").findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(kotlinIds, javaIds, "Mismatch between MessengerFeatureId and MessengerPatchFeature.java")
    }

    @Test
    fun `required extension classes and curated DEX bridge methods exist with zero root or broken-590 regressions`() {
        val root = resolveRepoRoot()
        val javaDir = File(root, "extensions/messenger/src/main/java/app/zaxor/extension/messenger")
        val requiredJava = listOf(
            "MessengerI18n.java",
            "MessengerLogger.java",
            "MessengerPatchFeature.java",
            "MessengerSettings.java",
            "MessengerSignature.java",
            "MessengerMediaHelpers.java",
            "MessengerCloneCompat.java",
            "MessengerVoiceAndStoryHelpers.java",
            "MessengerPrivacySafetyHelpers.java",
            "MessengerAppearanceNavHelpers.java",
            "MessengerGlassTabBar.java",
            "MessengerChatGlass.java",
            "MessengerSystemAndCallsHelpers.java",
            "MessengerPrivacyAndContactsHelpers.java",
            "MessengerInboxAndChatHelpers.java",
            "MessengerMediaAndMenusHelpers.java",
            "MessengerAppearanceWave3Helpers.java",
            "MessengerRuntime.java",
            "MessengerSettingsUi.java",
            "MessengerVectorIcons.java",
            "MessengerLinkCleaner.java",
            "MessengerAppLock.java",
            "MessengerWaveVHelpers.java",
            "MessengerRecalledVaultStore.java",
            "MessengerRecalledMessageKeeper.java",
            "MessengerRecalledVaultStudio.java",
            "MessengerPhishingGuard.java",
            "MessengerTranslatorEngine.java",
            "MessengerMediaHdSaver.java",
            "MessengerAutoReplyEngine.java",
            "MessengerTimestampHelper.java",
            "MessengerWave6Helpers.java",
            "MessengerWave7Helpers.java",
            "MessengerWave8Helpers.java",
            "MessengerWave9Helpers.java",
            "MessengerSettingsDialog.java",
            "MessengerSettingsActivity.java",
            "liquidglass/MessengerGlassStyle.java",
            "liquidglass/MessengerLiquidGlassView.java",
        )
        requiredJava.forEach { file ->
            assertTrue(File(javaDir, file).isFile, "Missing $file")
        }

        val sysCalls = File(javaDir, "MessengerSystemAndCallsHelpers.java").readText()
        listOf(
            "setOriginalVersionCode",
            "readVersionCode",
            "readLongVersionCode",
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
            "registerChatSeenMethod",
            "onChatSeenBroadcast",
            "recordHeldChatSeen",
            "recordHeldE2eeMarker",
            "registerSdkThreadMapping",
            "shouldSuppressModularMarkRead",
            "hasHeldReadForThread",
            "onConfirmedReadWatermark",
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
            "onMsysChatViewCreated",
            "filterInboxThreadSummaries",
            "pinnedChatLimit",
            "unsendPickMoreLabel",
            "setUnsendExecutorMeta",
        ).forEach { assertTrue(inboxChat.contains(it), "MessengerInboxAndChatHelpers missing $it") }

        val mediaMenus = File(javaDir, "MessengerMediaAndMenusHelpers.java").readText()
        listOf(
            "onLogoLongPressed",
            "onVoiceUriResolved",
            "injectSaveVoiceAction",
            "filterChatLongPressRows",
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
            "onChatViewCreatedForTranslucentBars",
            "resolveCustomFont",
            "applyCustomFontToTextView",
        ).forEach { assertTrue(appW3.contains(it), "MessengerAppearanceWave3Helpers missing $it") }

        val recalledKeeper = File(javaDir, "MessengerRecalledMessageKeeper.java").readText()
        listOf(
            "configureBridge",
            "onMessageMarshalled",
            "shouldBlockModularUnsend",
            "onInboxSnippetBuilt",
            "onNewMessageNotification",
            "shouldKeepRecalledNotification",
            "extractTextAndIdFromVsb",
            "shouldSuppressMustache",
            "styleMustacheText",
        ).forEach { assertTrue(recalledKeeper.contains(it), "MessengerRecalledMessageKeeper missing $it") }

        assertTrue(File(javaDir, "MessengerPhishingGuard.java").readText().contains("interceptUnsafeUrl"))
        assertTrue(File(javaDir, "MessengerTranslatorEngine.java").readText().contains("onMessageLongPressed"))
        assertTrue(File(javaDir, "MessengerMediaHdSaver.java").readText().contains("onMediaViewCreated"))
        assertTrue(File(javaDir, "MessengerAutoReplyEngine.java").readText().contains("onNotificationPosted"))
        assertTrue(File(javaDir, "MessengerWave6Helpers.java").readText().contains("shouldInterceptHotLikeBus"))

        // Strict static non-root, policy, and broken-590 regression hygiene check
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
        val forbiddenPolicyAndBrokenTokens = listOf(
            "quicksnapViewOnceReplayPatch",
            "saveQuicksnapViewOncePatch",
            "allowScreenshotsPatch",
            "blockScreenshotDetectionPatch",
            "QUICKSNAP_VIEWONCE_REPLAY",
            "SAVE_QUICKSNAP_VIEWONCE",
            "ALLOW_SCREENSHOTS",
            "BLOCK_SCREENSHOT_DETECTION",
            "ensureMediaViewFragmentHooked",
            "ensureEphemeralMediaActionHooked",
            "shouldBlockEphemeralAction",
            "shouldAllowScreenshots",
            "shouldBlockScreenshotDetection",
            // Broken or silent zero-hook patches on Messenger 590.0.0.12.199 (pruned permanently)
            "holdStoryAtEndPatch",
            "removeQuickSnapPatch",
            "meteredMediaPreloadGuardPatch",
            "doubleBackExitGuardPatch",
            "voiceSpeedMemoryPatch",
            "keepUnsentMessagesPatch",
            "messageLogPatch",
            "messageLogExportPatch",
            "KEEP_UNSENT_MESSAGES",
            "MESSAGE_LOG",
            "MESSAGE_LOG_EXPORT",
            "MessengerMessageLog",
        )
        val ktDir = File(root, "patches/src/main/kotlin/app/zaxor/patches/messenger")
        val allSources = javaDir.walkTopDown().filter { it.extension == "java" }.toList() +
            ktDir.walkTopDown().filter { it.extension == "kt" }.toList()
        assertTrue(allSources.size >= 100, "Expected >= 100 curated Messenger source files, found ${allSources.size}")
        for (file in allSources) {
            val raw = file.readText()
            val contentLower = raw.lowercase()
            for (token in forbiddenTokens) {
                assertFalse(contentLower.contains(token.lowercase()), "Forbidden root/hook token '$token' found in ${file.name}")
            }
            for (token in forbiddenPolicyAndBrokenTokens) {
                assertFalse(raw.contains(token), "Forbidden policy/broken-590 token '$token' found in ${file.name}")
            }
        }
    }
}
