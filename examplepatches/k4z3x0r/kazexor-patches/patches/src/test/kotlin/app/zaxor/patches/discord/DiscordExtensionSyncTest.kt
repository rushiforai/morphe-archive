// patches/src/test/kotlin/app/zaxor/patches/discord/DiscordExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, pure-ASCII bootstrap, zero paid-Nitro & zero ToS-abuse policy test

package app.zaxor.patches.discord

import app.zaxor.patches.discord.media.discordAnimationSpeedBoostPatch
import app.zaxor.patches.discord.media.discordAudioToVoiceMessagePatch
import app.zaxor.patches.discord.media.discordAutoMuteVoiceJoinPatch
import app.zaxor.patches.discord.media.discordBackgroundMediaPipPatch
import app.zaxor.patches.discord.media.discordBluetoothA2dpClarityPatch
import app.zaxor.patches.discord.media.discordBringBackTenorGifsPatch
import app.zaxor.patches.discord.media.discordBrowseSaveExpressionsPatch
import app.zaxor.patches.discord.media.discordCallHapticVibrationPatch
import app.zaxor.patches.discord.media.discordCompressLargeUploadsPatch
import app.zaxor.patches.discord.media.discordCopySpotifyTrackArtPatch
import app.zaxor.patches.discord.media.discordDownloadVoiceMessagesPatch
import app.zaxor.patches.discord.media.discordFavouriteAnyMediaPatch
import app.zaxor.patches.discord.media.discordForceKrispFullbandPatch
import app.zaxor.patches.discord.media.discordFullResImagesPatch
import app.zaxor.patches.discord.media.discordHighRefreshRatePatch
import app.zaxor.patches.discord.media.discordKeepMediaPlayingPatch
import app.zaxor.patches.discord.media.discordKeepScreenAwakePatch
import app.zaxor.patches.discord.media.discordLiveVoiceCallTimerPatch
import app.zaxor.patches.discord.media.discordPauseGifPickerPatch
import app.zaxor.patches.discord.media.discordPickerFileSizesPatch
import app.zaxor.patches.discord.media.discordPreventAfkDisconnectPatch
import app.zaxor.patches.discord.media.discordPreventVoiceNoteCancelPatch
import app.zaxor.patches.discord.media.discordReanimatedSmoothEnginePatch
import app.zaxor.patches.discord.media.discordReverseImageSearchPatch
import app.zaxor.patches.discord.media.discordSaveMessageAttachmentsPatch
import app.zaxor.patches.discord.media.discordSaveProfileServerMediaPatch
import app.zaxor.patches.discord.media.discordScreenshareFgsCompatFixPatch
import app.zaxor.patches.discord.media.discordVoiceCallTimerAlertPatch
import app.zaxor.patches.discord.media.discordVoiceCallWellnessPatch
import app.zaxor.patches.discord.media.discordVoiceChannelOptionsPatch
import app.zaxor.patches.discord.media.discordVoiceChannelStatusEditorPatch
import app.zaxor.patches.discord.media.discordVoiceJoinLeaveAlertsPatch
import app.zaxor.patches.discord.media.discordVoiceSleepTimerPatch
import app.zaxor.patches.discord.media.discordVoiceVolumeBoostPatch
import app.zaxor.patches.discord.privacy.discordAnonymousFileNamesPatch
import app.zaxor.patches.discord.privacy.discordBlockAdsAttributionPatch
import app.zaxor.patches.discord.privacy.discordBlockAnalyticsPatch
import app.zaxor.patches.discord.privacy.discordBlockCrashReportingPatch
import app.zaxor.patches.discord.privacy.discordBlockJankTtiPatch
import app.zaxor.patches.discord.privacy.discordCleanTrackingLinksPatch
import app.zaxor.patches.discord.privacy.discordOpenLinksExternallyPatch
import app.zaxor.patches.discord.privacy.discordRevealMaskedLinksPatch
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.system.discordAmoledDarkThemePatch
import app.zaxor.patches.discord.system.discordBannersInDndPatch
import app.zaxor.patches.discord.system.discordBetterFriendListCounterPatch
import app.zaxor.patches.discord.system.discordBetterYouBarPatch
import app.zaxor.patches.discord.system.discordBiometricAppLockPatch
import app.zaxor.patches.discord.system.discordChangePackageNamePatch
import app.zaxor.patches.discord.system.discordCleanComposerButtonsPatch
import app.zaxor.patches.discord.system.discordCleanUsernameFlairPatch
import app.zaxor.patches.discord.system.discordCrashGuardCleanerPatch
import app.zaxor.patches.discord.system.discordCustomBrandingPatch
import app.zaxor.patches.discord.system.discordCustomChatWallpapersPatch
import app.zaxor.patches.discord.system.discordCustomFontOverridePatch
import app.zaxor.patches.discord.system.discordCustomIconPacksPatch
import app.zaxor.patches.discord.system.discordCustomIdleTimeoutPatch
import app.zaxor.patches.discord.system.discordCustomJsonThemesPatch
import app.zaxor.patches.discord.system.discordCustomStatusPresetsPatch
import app.zaxor.patches.discord.system.discordDoubleBackExitPatch
import app.zaxor.patches.discord.system.discordFloatingSettingsPillPatch
import app.zaxor.patches.discord.system.discordHeaderServerClockPatch
import app.zaxor.patches.discord.system.discordLandscapeFullscreenChatPatch
import app.zaxor.patches.discord.system.discordMaterialYouColorsPatch
import app.zaxor.patches.discord.system.discordMessageHighlightGutterPatch
import app.zaxor.patches.discord.system.discordOledNightDimmerPatch
import app.zaxor.patches.discord.system.discordPasskeyResignHintPatch
import app.zaxor.patches.discord.system.discordPerformanceSpeedBoosterPatch
import app.zaxor.patches.discord.system.discordPinBuiltinBundlePatch
import app.zaxor.patches.discord.system.discordPrivacyRecentsShieldPatch
import app.zaxor.patches.discord.system.discordQuickPrivacyPanelPatch
import app.zaxor.patches.discord.system.discordRemoveAnythingEditorPatch
import app.zaxor.patches.discord.system.discordScheduledQuietHoursPatch
import app.zaxor.patches.discord.system.discordShowMeYourNamePatch
import app.zaxor.patches.discord.system.discordStartupMemoryUploadProfilerPatch
import app.zaxor.patches.discord.system.discordSystemEmojiOverridePatch
import app.zaxor.patches.discord.ui.discordAccordionServerFoldersPatch
import app.zaxor.patches.discord.ui.discordAlwaysExpandBiosPatch
import app.zaxor.patches.discord.ui.discordAlwaysTrustLinksFilesPatch
import app.zaxor.patches.discord.ui.discordAutoMuteNewServersPatch
import app.zaxor.patches.discord.ui.discordAutoSpoilerUploadsPatch
import app.zaxor.patches.discord.ui.discordCapitalizeFirstLetterPatch
import app.zaxor.patches.discord.ui.discordCapsLockGuardPatch
import app.zaxor.patches.discord.ui.discordChannelMuteTimerPresetsPatch
import app.zaxor.patches.discord.ui.discordClampRepeatedCharsPatch
import app.zaxor.patches.discord.ui.discordCleanChannelNamesPatch
import app.zaxor.patches.discord.ui.discordCleanCopiedLinksPatch
import app.zaxor.patches.discord.ui.discordClickableComposerMentionsPatch
import app.zaxor.patches.discord.ui.discordClipboardSmartPastePatch
import app.zaxor.patches.discord.ui.discordClipboardTokenLeakShieldPatch
import app.zaxor.patches.discord.ui.discordCollapseFoldersOnLaunchPatch
import app.zaxor.patches.discord.ui.discordComposerMarkdownPreviewPatch
import app.zaxor.patches.discord.ui.discordConfirmCallsReactionsPatch
import app.zaxor.patches.discord.ui.discordConfirmLeaveGroupDmPatch
import app.zaxor.patches.discord.ui.discordCopyCodeBlocksPatch
import app.zaxor.patches.discord.ui.discordCopyMessageEmbedsPatch
import app.zaxor.patches.discord.ui.discordCopyProfileBiosPatch
import app.zaxor.patches.discord.ui.discordCopyProfileDetailsPatch
import app.zaxor.patches.discord.ui.discordCopyWithMetadataPatch
import app.zaxor.patches.discord.ui.discordCustomTextMacrosPatch
import app.zaxor.patches.discord.ui.discordCustomWaveMessagePatch
import app.zaxor.patches.discord.ui.discordDiceAndCoinShortcutsPatch
import app.zaxor.patches.discord.ui.discordDirectFriendInvitesPatch
import app.zaxor.patches.discord.ui.discordDoubleTapGesturesPatch
import app.zaxor.patches.discord.ui.discordDuplicateSendGuardPatch
import app.zaxor.patches.discord.ui.discordDyslexiaReadingModePatch
import app.zaxor.patches.discord.ui.discordEditMessageLocalPatch
import app.zaxor.patches.discord.ui.discordEditServersLocallyPatch
import app.zaxor.patches.discord.ui.discordEmoticonsToEmojiPatch
import app.zaxor.patches.discord.ui.discordEnhancedDevModePatch
import app.zaxor.patches.discord.ui.discordExactMessageTimestampsPatch
import app.zaxor.patches.discord.ui.discordExpandMessageBarPatch
import app.zaxor.patches.discord.ui.discordFixSocialEmbedsPatch
import app.zaxor.patches.discord.ui.discordFixUnknownMentionsPatch
import app.zaxor.patches.discord.ui.discordFocusWorkspaceModePatch
import app.zaxor.patches.discord.ui.discordFreezeAnimatedStickersPatch
import app.zaxor.patches.discord.ui.discordFullTypingUsernamesPatch
import app.zaxor.patches.discord.ui.discordHardwareKeyVoiceMutePatch
import app.zaxor.patches.discord.ui.discordHideBlockedMessagesPatch
import app.zaxor.patches.discord.ui.discordHideCosmeticsFlairPatch
import app.zaxor.patches.discord.ui.discordHideGiftButtonPatch
import app.zaxor.patches.discord.ui.discordHideNitroUpsellsPatch
import app.zaxor.patches.discord.ui.discordHideQuestBannerPatch
import app.zaxor.patches.discord.ui.discordHideServerOnboardingPatch
import app.zaxor.patches.discord.ui.discordHideSingleMessageLocalPatch
import app.zaxor.patches.discord.ui.discordHideSystemMessagesPatch
import app.zaxor.patches.discord.ui.discordHideTypingClutterPatch
import app.zaxor.patches.discord.ui.discordInviteGuardPatch
import app.zaxor.patches.discord.ui.discordInviteLinkInspectorPatch
import app.zaxor.patches.discord.ui.discordJumpToFirstMessagePatch
import app.zaxor.patches.discord.ui.discordKeywordHighlightAlertsPatch
import app.zaxor.patches.discord.ui.discordLeaveEmptyVoicePatch
import app.zaxor.patches.discord.ui.discordLeaveWhenDeafenedPatch
import app.zaxor.patches.discord.ui.discordLiveCharCounterPatch
import app.zaxor.patches.discord.ui.discordLocalActivityTrackersPatch
import app.zaxor.patches.discord.ui.discordLocalBookmarksFilterPatch
import app.zaxor.patches.discord.ui.discordLocalChannelDigestPatch
import app.zaxor.patches.discord.ui.discordLocalEncryptedVaultPatch
import app.zaxor.patches.discord.ui.discordLocalMilestonesSocialPatch
import app.zaxor.patches.discord.ui.discordLocalUserNicknamesPatch
import app.zaxor.patches.discord.ui.discordLongMessageGuardPatch
import app.zaxor.patches.discord.ui.discordMarkdownTableCopyExportPatch
import app.zaxor.patches.discord.ui.discordMentionGuardPatch
import app.zaxor.patches.discord.ui.discordMessageLinksListPatch
import app.zaxor.patches.discord.ui.discordMessageRemindersPatch
import app.zaxor.patches.discord.ui.discordMeteredDataSaverPatch
import app.zaxor.patches.discord.ui.discordMobileQuickSwitcherPatch
import app.zaxor.patches.discord.ui.discordModPauseInvitesPatch
import app.zaxor.patches.discord.ui.discordMuteKeywordsLongMessagesPatch
import app.zaxor.patches.discord.ui.discordMutualGroupDmsPatch
import app.zaxor.patches.discord.ui.discordOfflineChatExporterPatch
import app.zaxor.patches.discord.ui.discordOledBurnInGuardPatch
import app.zaxor.patches.discord.ui.discordOneHandedErgonomicsPatch
import app.zaxor.patches.discord.ui.discordOpenSpotifyInAppPatch
import app.zaxor.patches.discord.ui.discordPastelRoleColorsPatch
import app.zaxor.patches.discord.ui.discordPerChannelDensityPatch
import app.zaxor.patches.discord.ui.discordPermissionsViewerPatch
import app.zaxor.patches.discord.ui.discordPersistentDraftsPatch
import app.zaxor.patches.discord.ui.discordPersistentDraftsSafeIoPatch
import app.zaxor.patches.discord.ui.discordPersonalNoteBadgesPatch
import app.zaxor.patches.discord.ui.discordPiiSendGuardRailPatch
import app.zaxor.patches.discord.ui.discordPinDmsToTopPatch
import app.zaxor.patches.discord.ui.discordPinnedFavoriteChannelsPatch
import app.zaxor.patches.discord.ui.discordPreviewMessageLinksPatch
import app.zaxor.patches.discord.ui.discordQuickDeleteMessagesPatch
import app.zaxor.patches.discord.ui.discordQuickReplySnippetsPatch
import app.zaxor.patches.discord.ui.discordQuickTextTransformsPatch
import app.zaxor.patches.discord.ui.discordQuietCallNotificationsPatch
import app.zaxor.patches.discord.ui.discordQuietRepliesDefaultPatch
import app.zaxor.patches.discord.ui.discordReadAllButtonPatch
import app.zaxor.patches.discord.ui.discordRecentChannelsSwitcherPatch
import app.zaxor.patches.discord.ui.discordReduceChatAnimationsPatch
import app.zaxor.patches.discord.ui.discordRemovedConnectionAlertsPatch
import app.zaxor.patches.discord.ui.discordRoleInfoMembersPatch
import app.zaxor.patches.discord.ui.discordSafeScreenshotsRedactorPatch
import app.zaxor.patches.discord.ui.discordScrollableExpandedBarPatch
import app.zaxor.patches.discord.ui.discordSearchMessageWebPatch
import app.zaxor.patches.discord.ui.discordSelectiveCopyQuotePatch
import app.zaxor.patches.discord.ui.discordSendSafetyGuardPatch
import app.zaxor.patches.discord.ui.discordServerInfoMemberCountPatch
import app.zaxor.patches.discord.ui.discordShareMessageQuotePatch
import app.zaxor.patches.discord.ui.discordShowDeviceIndicatorsPatch
import app.zaxor.patches.discord.ui.discordShowStaffTagsPatch
import app.zaxor.patches.discord.ui.discordShowTimeoutDurationPatch
import app.zaxor.patches.discord.ui.discordShowUserPronounsPatch
import app.zaxor.patches.discord.ui.discordSilentMessagesDefaultPatch
import app.zaxor.patches.discord.ui.discordSkipBlockIgnoreConfirmPatch
import app.zaxor.patches.discord.ui.discordSkipPinConfirmationPatch
import app.zaxor.patches.discord.ui.discordSnowflakeCreationDatesPatch
import app.zaxor.patches.discord.ui.discordSplitLongMessagesPatch
import app.zaxor.patches.discord.ui.discordSpoilerWrapShortcutPatch
import app.zaxor.patches.discord.ui.discordSuppressLinkEmbedsPatch
import app.zaxor.patches.discord.ui.discordThermalBatteryGovernorPatch
import app.zaxor.patches.discord.ui.discordTidyOutgoingTextPatch
import app.zaxor.patches.discord.ui.discordTimestampBuilderSheetPatch
import app.zaxor.patches.discord.ui.discordTimestampShortcutsPatch
import app.zaxor.patches.discord.ui.discordTranslateIncomingMessagesPatch
import app.zaxor.patches.discord.ui.discordTranslateOutgoingMessagesPatch
import app.zaxor.patches.discord.ui.discordTypingAvatarsCldrCapPatch
import app.zaxor.patches.discord.ui.discordTypingBarAvatarsPatch
import app.zaxor.patches.discord.ui.discordUnfriendRequestGuardPatch
import app.zaxor.patches.discord.ui.discordUnreadMentionsInboxPatch
import app.zaxor.patches.discord.ui.discordUserActivityNotifsPatch
import app.zaxor.patches.discord.ui.discordUserLocalTimezonesPatch
import app.zaxor.patches.discord.ui.discordViewRawJsonDataPatch
import app.zaxor.patches.discord.ui.discordVoiceAccessibilityAudioPatch
import app.zaxor.patches.discord.ui.discordVoiceBitrateHealthHudPatch
import app.zaxor.patches.discord.ui.discordCompactMemberSidebarPatch
import app.zaxor.patches.discord.ui.discordCompactThreadForumCardsPatch
import app.zaxor.patches.discord.ui.discordCumulativeVoiceTimeLedgerPatch
import app.zaxor.patches.discord.ui.discordDetailedMessageReactorsPatch
import app.zaxor.patches.discord.ui.discordMutedVoiceJoinReminderPatch
import app.zaxor.patches.discord.ui.discordOfflineChannelNotesPatch
import app.zaxor.patches.discord.ui.discordPerChannelQuietFilterPatch
import app.zaxor.patches.discord.ui.discordPostCallVoiceSummaryPatch
import app.zaxor.patches.discord.ui.discordQuickPinThreadJumpBarPatch
import app.zaxor.patches.discord.ui.discordRoleOptionsQuickCopyPatch
import app.zaxor.patches.discord.ui.discordVoiceAudioClippingGuardPatch
import app.zaxor.patches.discord.ui.discordVoiceParticipantCountBadgePatch
import app.zaxor.patches.discord.shared.DiscordConstants
import app.zaxor.patches.discord.shared.DiscordFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DiscordExtensionSyncTest {

    private val allPatches = listOf(
        // Settings (1)
        discordSettingsMenuPatch,
        // Privacy & Telemetry (24)
        discordAlwaysTrustLinksFilesPatch,
        discordAnonymousFileNamesPatch,
        discordAutoSpoilerUploadsPatch,
        discordBlockAdsAttributionPatch,
        discordBlockAnalyticsPatch,
        discordBlockCrashReportingPatch,
        discordBlockJankTtiPatch,
        discordCapsLockGuardPatch,
        discordCleanCopiedLinksPatch,
        discordCleanTrackingLinksPatch,
        discordClipboardSmartPastePatch,
        discordConfirmLeaveGroupDmPatch,
        discordDuplicateSendGuardPatch,
        discordInviteGuardPatch,
        discordInviteLinkInspectorPatch,
        discordLongMessageGuardPatch,
        discordMentionGuardPatch,
        discordOpenLinksExternallyPatch,
        discordPiiSendGuardRailPatch,
        discordQuickPrivacyPanelPatch,
        discordRemovedConnectionAlertsPatch,
        discordRevealMaskedLinksPatch,
        discordSafeScreenshotsRedactorPatch,
        discordUnfriendRequestGuardPatch,
        // Clean UI & Anti-Upsell (35)
        discordAccordionServerFoldersPatch,
        discordAlwaysExpandBiosPatch,
        discordBannersInDndPatch,
        discordBetterFriendListCounterPatch,
        discordBetterYouBarPatch,
        discordCleanChannelNamesPatch,
        discordCleanComposerButtonsPatch,
        discordCleanUsernameFlairPatch,
        discordCollapseFoldersOnLaunchPatch,
        discordCustomChatWallpapersPatch,
        discordCustomIconPacksPatch,
        discordDyslexiaReadingModePatch,
        discordEditServersLocallyPatch,
        discordFocusWorkspaceModePatch,
        discordFreezeAnimatedStickersPatch,
        discordHeaderServerClockPatch,
        discordHideBlockedMessagesPatch,
        discordHideCosmeticsFlairPatch,
        discordHideGiftButtonPatch,
        discordHideNitroUpsellsPatch,
        discordHideQuestBannerPatch,
        discordHideServerOnboardingPatch,
        discordHideSingleMessageLocalPatch,
        discordHideSystemMessagesPatch,
        discordHideTypingClutterPatch,
        discordLandscapeFullscreenChatPatch,
        discordMessageHighlightGutterPatch,
        discordMuteKeywordsLongMessagesPatch,
        discordPerChannelDensityPatch,
        discordReduceChatAnimationsPatch,
        discordRemoveAnythingEditorPatch,
        discordShowMeYourNamePatch,
        discordSkipBlockIgnoreConfirmPatch,
        discordSkipPinConfirmationPatch,
        discordSuppressLinkEmbedsPatch,
        // Chat & Productivity (74)
        discordCapitalizeFirstLetterPatch,
        discordClampRepeatedCharsPatch,
        discordClickableComposerMentionsPatch,
        discordComposerMarkdownPreviewPatch,
        discordConfirmCallsReactionsPatch,
        discordCopyCodeBlocksPatch,
        discordCopyMessageEmbedsPatch,
        discordCopyProfileBiosPatch,
        discordCopyProfileDetailsPatch,
        discordCopyWithMetadataPatch,
        discordCustomStatusPresetsPatch,
        discordCustomTextMacrosPatch,
        discordCustomWaveMessagePatch,
        discordDiceAndCoinShortcutsPatch,
        discordDirectFriendInvitesPatch,
        discordDoubleTapGesturesPatch,
        discordEditMessageLocalPatch,
        discordEmoticonsToEmojiPatch,
        discordExactMessageTimestampsPatch,
        discordExpandMessageBarPatch,
        discordFixSocialEmbedsPatch,
        discordFixUnknownMentionsPatch,
        discordFullTypingUsernamesPatch,
        discordJumpToFirstMessagePatch,
        discordKeywordHighlightAlertsPatch,
        discordLiveCharCounterPatch,
        discordLocalActivityTrackersPatch,
        discordLocalBookmarksFilterPatch,
        discordLocalChannelDigestPatch,
        discordLocalMilestonesSocialPatch,
        discordLocalUserNicknamesPatch,
        discordMessageLinksListPatch,
        discordMessageRemindersPatch,
        discordMobileQuickSwitcherPatch,
        discordModPauseInvitesPatch,
        discordMutualGroupDmsPatch,
        discordOfflineChatExporterPatch,
        discordOneHandedErgonomicsPatch,
        discordPermissionsViewerPatch,
        discordPersistentDraftsPatch,
        discordPersonalNoteBadgesPatch,
        discordPinDmsToTopPatch,
        discordPinnedFavoriteChannelsPatch,
        discordPreviewMessageLinksPatch,
        discordQuickDeleteMessagesPatch,
        discordQuickReplySnippetsPatch,
        discordQuickTextTransformsPatch,
        discordQuietRepliesDefaultPatch,
        discordReadAllButtonPatch,
        discordRecentChannelsSwitcherPatch,
        discordRoleInfoMembersPatch,
        discordSearchMessageWebPatch,
        discordSelectiveCopyQuotePatch,
        discordSendSafetyGuardPatch,
        discordServerInfoMemberCountPatch,
        discordShareMessageQuotePatch,
        discordShowDeviceIndicatorsPatch,
        discordShowStaffTagsPatch,
        discordShowTimeoutDurationPatch,
        discordShowUserPronounsPatch,
        discordSilentMessagesDefaultPatch,
        discordSnowflakeCreationDatesPatch,
        discordSplitLongMessagesPatch,
        discordSpoilerWrapShortcutPatch,
        discordTidyOutgoingTextPatch,
        discordTimestampBuilderSheetPatch,
        discordTimestampShortcutsPatch,
        discordTranslateIncomingMessagesPatch,
        discordTranslateOutgoingMessagesPatch,
        discordTypingBarAvatarsPatch,
        discordUnreadMentionsInboxPatch,
        discordUserActivityNotifsPatch,
        discordUserLocalTimezonesPatch,
        discordViewRawJsonDataPatch,
        // Voice, Media & Performance (45)
        discordAnimationSpeedBoostPatch,
        discordAudioToVoiceMessagePatch,
        discordAutoMuteNewServersPatch,
        discordAutoMuteVoiceJoinPatch,
        discordBackgroundMediaPipPatch,
        discordBluetoothA2dpClarityPatch,
        discordBringBackTenorGifsPatch,
        discordBrowseSaveExpressionsPatch,
        discordCallHapticVibrationPatch,
        discordCompressLargeUploadsPatch,
        discordCopySpotifyTrackArtPatch,
        discordDownloadVoiceMessagesPatch,
        discordFavouriteAnyMediaPatch,
        discordForceKrispFullbandPatch,
        discordFullResImagesPatch,
        discordHardwareKeyVoiceMutePatch,
        discordHighRefreshRatePatch,
        discordKeepMediaPlayingPatch,
        discordKeepScreenAwakePatch,
        discordLeaveEmptyVoicePatch,
        discordLeaveWhenDeafenedPatch,
        discordLiveVoiceCallTimerPatch,
        discordMeteredDataSaverPatch,
        discordOpenSpotifyInAppPatch,
        discordPastelRoleColorsPatch,
        discordPauseGifPickerPatch,
        discordPerformanceSpeedBoosterPatch,
        discordPickerFileSizesPatch,
        discordPreventAfkDisconnectPatch,
        discordPreventVoiceNoteCancelPatch,
        discordQuietCallNotificationsPatch,
        discordReanimatedSmoothEnginePatch,
        discordReverseImageSearchPatch,
        discordSaveMessageAttachmentsPatch,
        discordSaveProfileServerMediaPatch,
        discordScreenshareFgsCompatFixPatch,
        discordThermalBatteryGovernorPatch,
        discordVoiceAccessibilityAudioPatch,
        discordVoiceCallTimerAlertPatch,
        discordVoiceCallWellnessPatch,
        discordVoiceChannelOptionsPatch,
        discordVoiceChannelStatusEditorPatch,
        discordVoiceJoinLeaveAlertsPatch,
        discordVoiceSleepTimerPatch,
        discordVoiceVolumeBoostPatch,
        // Display, Security & System (21)
        discordAmoledDarkThemePatch,
        discordBiometricAppLockPatch,
        discordChangePackageNamePatch,
        discordCrashGuardCleanerPatch,
        discordCustomBrandingPatch,
        discordCustomFontOverridePatch,
        discordCustomIdleTimeoutPatch,
        discordCustomJsonThemesPatch,
        discordDoubleBackExitPatch,
        discordEnhancedDevModePatch,
        discordFloatingSettingsPillPatch,
        discordLocalEncryptedVaultPatch,
        discordMaterialYouColorsPatch,
        discordOledBurnInGuardPatch,
        discordOledNightDimmerPatch,
        discordPasskeyResignHintPatch,
        discordPinBuiltinBundlePatch,
        discordPrivacyRecentsShieldPatch,
        discordScheduledQuietHoursPatch,
        discordStartupMemoryUploadProfilerPatch,
        discordSystemEmojiOverridePatch,
        // Wave P Fresh fifix 0.1.17 Upstream Sync & Innovations (7)
        discordScrollableExpandedBarPatch,
        discordTypingAvatarsCldrCapPatch,
        discordPersistentDraftsSafeIoPatch,
        discordChannelMuteTimerPresetsPatch,
        discordVoiceBitrateHealthHudPatch,
        discordMarkdownTableCopyExportPatch,
        discordClipboardTokenLeakShieldPatch,
        // Wave V Bettercord/Fifix/JaPatch Parity & Original Innovations (12)
        discordDetailedMessageReactorsPatch,
        discordMutedVoiceJoinReminderPatch,
        discordVoiceParticipantCountBadgePatch,
        discordCumulativeVoiceTimeLedgerPatch,
        discordPostCallVoiceSummaryPatch,
        discordRoleOptionsQuickCopyPatch,
        discordPerChannelQuietFilterPatch,
        discordCompactThreadForumCardsPatch,
        discordQuickPinThreadJumpBarPatch,
        discordVoiceAudioClippingGuardPatch,
        discordOfflineChannelNotesPatch,
        discordCompactMemberSidebarPatch,
    )

    private val optInPatches = setOf(
        discordAccordionServerFoldersPatch,
        discordAlwaysTrustLinksFilesPatch,
        discordAnimationSpeedBoostPatch,
        discordAnonymousFileNamesPatch,
        discordAudioToVoiceMessagePatch,
        discordAutoMuteNewServersPatch,
        discordAutoMuteVoiceJoinPatch,
        discordAutoSpoilerUploadsPatch,
        discordBannersInDndPatch,
        discordBetterYouBarPatch,
        discordBiometricAppLockPatch,
        discordBringBackTenorGifsPatch,
        discordCallHapticVibrationPatch,
        discordCapitalizeFirstLetterPatch,
        discordCapsLockGuardPatch,
        discordChangePackageNamePatch,
        discordClampRepeatedCharsPatch,
        discordCleanChannelNamesPatch,
        discordCleanUsernameFlairPatch,
        discordCollapseFoldersOnLaunchPatch,
        discordCopyWithMetadataPatch,
        discordCustomBrandingPatch,
        discordCustomChatWallpapersPatch,
        discordCustomFontOverridePatch,
        discordCustomIconPacksPatch,
        discordCustomIdleTimeoutPatch,
        discordCustomJsonThemesPatch,
        discordCustomStatusPresetsPatch,
        discordCustomTextMacrosPatch,
        discordCustomWaveMessagePatch,
        discordDirectFriendInvitesPatch,
        discordDoubleTapGesturesPatch,
        discordDyslexiaReadingModePatch,
        discordEditMessageLocalPatch,
        discordEditServersLocallyPatch,
        discordEmoticonsToEmojiPatch,
        discordEnhancedDevModePatch,
        discordExactMessageTimestampsPatch,
        discordFixSocialEmbedsPatch,
        discordFocusWorkspaceModePatch,
        discordForceKrispFullbandPatch,
        discordFreezeAnimatedStickersPatch,
        discordHardwareKeyVoiceMutePatch,
        discordHeaderServerClockPatch,
        discordHideCosmeticsFlairPatch,
        discordHideSingleMessageLocalPatch,
        discordHideSystemMessagesPatch,
        discordHideTypingClutterPatch,
        discordLeaveEmptyVoicePatch,
        discordLeaveWhenDeafenedPatch,
        discordLocalActivityTrackersPatch,
        discordLocalEncryptedVaultPatch,
        discordLocalMilestonesSocialPatch,
        discordLocalUserNicknamesPatch,
        discordLongMessageGuardPatch,
        discordMaterialYouColorsPatch,
        discordMessageHighlightGutterPatch,
        discordModPauseInvitesPatch,
        discordMuteKeywordsLongMessagesPatch,
        discordOledBurnInGuardPatch,
        discordOneHandedErgonomicsPatch,
        discordOpenLinksExternallyPatch,
        discordPastelRoleColorsPatch,
        discordPerChannelDensityPatch,
        discordPreventAfkDisconnectPatch,
        discordPrivacyRecentsShieldPatch,
        discordQuickDeleteMessagesPatch,
        discordQuickPrivacyPanelPatch,
        discordQuickReplySnippetsPatch,
        discordQuickTextTransformsPatch,
        discordQuietCallNotificationsPatch,
        discordReanimatedSmoothEnginePatch,
        discordReduceChatAnimationsPatch,
        discordRemoveAnythingEditorPatch,
        discordRemovedConnectionAlertsPatch,
        discordReverseImageSearchPatch,
        discordSafeScreenshotsRedactorPatch,
        discordScheduledQuietHoursPatch,
        discordSearchMessageWebPatch,
        discordShowDeviceIndicatorsPatch,
        discordShowMeYourNamePatch,
        discordSilentMessagesDefaultPatch,
        discordSkipBlockIgnoreConfirmPatch,
        discordSkipPinConfirmationPatch,
        discordSuppressLinkEmbedsPatch,
        discordSystemEmojiOverridePatch,
        discordTranslateIncomingMessagesPatch,
        discordTranslateOutgoingMessagesPatch,
        discordTypingBarAvatarsPatch,
        discordUserActivityNotifsPatch,
        discordUserLocalTimezonesPatch,
        discordViewRawJsonDataPatch,
        discordVoiceAccessibilityAudioPatch,
        discordVoiceCallWellnessPatch,
        discordVoiceChannelOptionsPatch,
        discordVoiceChannelStatusEditorPatch,
        discordVoiceJoinLeaveAlertsPatch,
        discordVoiceSleepTimerPatch,
        discordTypingAvatarsCldrCapPatch,
        discordChannelMuteTimerPresetsPatch,
        discordVoiceBitrateHealthHudPatch,
        // Wave V opt-in patches (4)
        discordPerChannelQuietFilterPatch,
        discordCompactThreadForumCardsPatch,
        discordVoiceAudioClippingGuardPatch,
        discordCompactMemberSidebarPatch,
    )

    private fun locateRepoRoot(): File? {
        var cur: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "extensions/discord").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        return null
    }

    @Test
    fun `every Discord patch has valid metadata, category, defaults, and verified Discord signature`() {
        val allowedCategories = setOf(
            DiscordConstants.CATEGORY_SETTINGS,
            DiscordConstants.CATEGORY_PRIVACY,
            DiscordConstants.CATEGORY_CLEAN_UI,
            DiscordConstants.CATEGORY_CHAT,
            DiscordConstants.CATEGORY_VOICE_MEDIA,
            DiscordConstants.CATEGORY_SYSTEM,
        )
        assertEquals(219, allPatches.size, "Expected 219 Discord patches (1 base + 218 features).")
        assertEquals(219, allPatches.mapNotNull { it.name }.toSet().size, "All Discord patch names must be unique.")

        for (patch in allPatches) {
            assertFalse(patch.name.isNullOrBlank(), "Patch name must not be blank.")
            assertFalse(patch.description.isNullOrBlank(), "Patch ${patch.name} missing description.")
            assertTrue(
                patch.category in allowedCategories,
                "Patch ${patch.name} has unexpected category: ${patch.category}",
            )
            if (patch in optInPatches) {
                assertFalse(patch.default, "Opt-in patch ${patch.name} must default to OFF.")
            } else {
                assertTrue(patch.default, "Core patch ${patch.name} must default to ON.")
            }
            val compat = patch.compatibility?.singleOrNull()
            assertNotNull(compat, "Patch ${patch.name} must declare Discord compatibility.")
            assertEquals(DiscordConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                compat.signatures?.contains(DiscordConstants.DISCORD_CERT_SHA256) == true,
                "Patch ${patch.name} must include verified official Discord SHA-256 signature.",
            )
        }
    }

    @Test
    fun `Kotlin DiscordFeatureId stays 1-to-1 with Java DiscordPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/discord")
        val extRoot = File(repoRoot, "extensions/discord/src/main/java/app/zaxor/extension/discord")

        val featureJava = File(extRoot, "DiscordPatchFeature.java").readText()
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*Section\.[A-Z0-9_]+,\s*(true|false),""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(218, javaFeatureIds.size, "Expected 218 enum entries in DiscordPatchFeature.java.")

        val kotlinFeatureIds = setOf(
            DiscordFeatureId.BLOCK_ANALYTICS,
            DiscordFeatureId.BLOCK_CRASH_REPORTING,
            DiscordFeatureId.BLOCK_JANK_TTI_TELEMETRY,
            DiscordFeatureId.BLOCK_ADS_ATTRIBUTION,
            DiscordFeatureId.CLEAN_TRACKING_LINKS,
            DiscordFeatureId.REVEAL_MASKED_LINKS,
            DiscordFeatureId.OPEN_LINKS_EXTERNALLY,
            DiscordFeatureId.ANONYMOUS_FILE_NAMES,
            DiscordFeatureId.INVITE_GUARD,
            DiscordFeatureId.MENTION_GUARD,
            DiscordFeatureId.DUPLICATE_SEND_GUARD,
            DiscordFeatureId.CAPS_LOCK_GUARD,
            DiscordFeatureId.CLEAN_COPIED_LINKS,
            DiscordFeatureId.INVITE_LINK_INSPECTOR,
            DiscordFeatureId.REMOVED_CONNECTION_ALERTS,
            DiscordFeatureId.SAFE_SCREENSHOTS_REDACTOR,
            DiscordFeatureId.CONFIRM_LEAVE_GROUP_DM,
            DiscordFeatureId.UNFRIEND_REQUEST_GUARD,
            DiscordFeatureId.PII_SEND_GUARD_RAIL,
            DiscordFeatureId.LONG_MESSAGE_GUARD,
            DiscordFeatureId.AUTO_SPOILER_UPLOADS,
            DiscordFeatureId.ALWAYS_TRUST_LINKS_FILES,
            DiscordFeatureId.QUICK_PRIVACY_PANEL,
            DiscordFeatureId.CLIPBOARD_SMART_PASTE,
            DiscordFeatureId.HIDE_NITRO_UPSELLS,
            DiscordFeatureId.HIDE_GIFT_BUTTON,
            DiscordFeatureId.HIDE_QUEST_BANNER,
            DiscordFeatureId.HIDE_COSMETICS_FLAIR,
            DiscordFeatureId.HIDE_BLOCKED_MESSAGES,
            DiscordFeatureId.HIDE_SYSTEM_MESSAGES,
            DiscordFeatureId.CLEAN_CHANNEL_NAMES,
            DiscordFeatureId.ALWAYS_EXPAND_BIOS,
            DiscordFeatureId.COLLAPSE_FOLDERS_ON_LAUNCH,
            DiscordFeatureId.REDUCE_CHAT_ANIMATIONS,
            DiscordFeatureId.FREEZE_ANIMATED_STICKERS,
            DiscordFeatureId.SUPPRESS_LINK_EMBEDS,
            DiscordFeatureId.HIDE_SERVER_ONBOARDING,
            DiscordFeatureId.SKIP_PIN_CONFIRMATION,
            DiscordFeatureId.HIDE_TYPING_CLUTTER,
            DiscordFeatureId.MESSAGE_HIGHLIGHT_GUTTER,
            DiscordFeatureId.CLEAN_COMPOSER_BUTTONS,
            DiscordFeatureId.REMOVE_ANYTHING_EDITOR,
            DiscordFeatureId.LANDSCAPE_FULLSCREEN_CHAT,
            DiscordFeatureId.CUSTOM_CHAT_WALLPAPERS,
            DiscordFeatureId.CUSTOM_ICON_PACKS,
            DiscordFeatureId.CLEAN_USERNAME_FLAIR,
            DiscordFeatureId.SHOW_ME_YOUR_NAME,
            DiscordFeatureId.HEADER_SERVER_CLOCK,
            DiscordFeatureId.BETTER_YOU_BAR,
            DiscordFeatureId.BETTER_FRIEND_LIST_COUNTER,
            DiscordFeatureId.BANNERS_IN_DND,
            DiscordFeatureId.ACCORDION_SERVER_FOLDERS,
            DiscordFeatureId.EDIT_SERVERS_LOCALLY,
            DiscordFeatureId.HIDE_SINGLE_MESSAGE_LOCAL,
            DiscordFeatureId.SKIP_BLOCK_IGNORE_CONFIRM,
            DiscordFeatureId.DYSLEXIA_READING_MODE,
            DiscordFeatureId.FOCUS_WORKSPACE_MODE,
            DiscordFeatureId.PER_CHANNEL_DENSITY,
            DiscordFeatureId.MUTE_KEYWORDS_LONG_MESSAGES,
            DiscordFeatureId.FIX_SOCIAL_EMBEDS,
            DiscordFeatureId.SPLIT_LONG_MESSAGES,
            DiscordFeatureId.SEND_SAFETY_GUARD,
            DiscordFeatureId.CONFIRM_CALLS_REACTIONS,
            DiscordFeatureId.QUICK_DELETE_MESSAGES,
            DiscordFeatureId.QUIET_REPLIES_DEFAULT,
            DiscordFeatureId.SNOWFLAKE_CREATION_DATES,
            DiscordFeatureId.PERSISTENT_DRAFTS,
            DiscordFeatureId.LOCAL_BOOKMARKS_FILTER,
            DiscordFeatureId.TIMESTAMP_SHORTCUTS,
            DiscordFeatureId.CAPITALIZE_FIRST_LETTER,
            DiscordFeatureId.EMOTICONS_TO_EMOJI,
            DiscordFeatureId.TIDY_OUTGOING_TEXT,
            DiscordFeatureId.CLAMP_REPEATED_CHARS,
            DiscordFeatureId.DICE_AND_COIN_SHORTCUTS,
            DiscordFeatureId.SPOILER_WRAP_SHORTCUT,
            DiscordFeatureId.QUICK_REPLY_SNIPPETS,
            DiscordFeatureId.SILENT_MESSAGES_DEFAULT,
            DiscordFeatureId.COPY_WITH_METADATA,
            DiscordFeatureId.CUSTOM_STATUS_PRESETS,
            DiscordFeatureId.READ_ALL_BUTTON,
            DiscordFeatureId.JUMP_TO_FIRST_MESSAGE,
            DiscordFeatureId.PIN_DMS_TO_TOP,
            DiscordFeatureId.PINNED_FAVORITE_CHANNELS,
            DiscordFeatureId.RECENT_CHANNELS_SWITCHER,
            DiscordFeatureId.UNREAD_MENTIONS_INBOX,
            DiscordFeatureId.LOCAL_USER_NICKNAMES,
            DiscordFeatureId.EXACT_MESSAGE_TIMESTAMPS,
            DiscordFeatureId.SHOW_STAFF_TAGS,
            DiscordFeatureId.SHOW_TIMEOUT_DURATION,
            DiscordFeatureId.SHOW_DEVICE_INDICATORS,
            DiscordFeatureId.SHOW_USER_PRONOUNS,
            DiscordFeatureId.PERSONAL_NOTE_BADGES,
            DiscordFeatureId.USER_LOCAL_TIMEZONES,
            DiscordFeatureId.FULL_TYPING_USERNAMES,
            DiscordFeatureId.TYPING_BAR_AVATARS,
            DiscordFeatureId.FIX_UNKNOWN_MENTIONS,
            DiscordFeatureId.EXPAND_MESSAGE_BAR,
            DiscordFeatureId.LIVE_CHAR_COUNTER,
            DiscordFeatureId.DOUBLE_TAP_GESTURES,
            DiscordFeatureId.CLICKABLE_COMPOSER_MENTIONS,
            DiscordFeatureId.CUSTOM_TEXT_MACROS,
            DiscordFeatureId.QUICK_TEXT_TRANSFORMS,
            DiscordFeatureId.TIMESTAMP_BUILDER_SHEET,
            DiscordFeatureId.TRANSLATE_INCOMING_MESSAGES,
            DiscordFeatureId.TRANSLATE_OUTGOING_MESSAGES,
            DiscordFeatureId.CUSTOM_WAVE_MESSAGE,
            DiscordFeatureId.COPY_CODE_BLOCKS,
            DiscordFeatureId.COPY_MESSAGE_EMBEDS,
            DiscordFeatureId.SELECTIVE_COPY_QUOTE,
            DiscordFeatureId.SHARE_MESSAGE_QUOTE,
            DiscordFeatureId.MESSAGE_LINKS_LIST,
            DiscordFeatureId.SEARCH_MESSAGE_WEB,
            DiscordFeatureId.PREVIEW_MESSAGE_LINKS,
            DiscordFeatureId.EDIT_MESSAGE_LOCAL,
            DiscordFeatureId.MESSAGE_REMINDERS,
            DiscordFeatureId.OFFLINE_CHAT_EXPORTER,
            DiscordFeatureId.COPY_PROFILE_BIOS,
            DiscordFeatureId.COPY_PROFILE_DETAILS,
            DiscordFeatureId.MUTUAL_GROUP_DMS,
            DiscordFeatureId.PERMISSIONS_VIEWER,
            DiscordFeatureId.ROLE_INFO_MEMBERS,
            DiscordFeatureId.SERVER_INFO_MEMBER_COUNT,
            DiscordFeatureId.VIEW_RAW_JSON_DATA,
            DiscordFeatureId.KEYWORD_HIGHLIGHT_ALERTS,
            DiscordFeatureId.USER_ACTIVITY_NOTIFS,
            DiscordFeatureId.MOD_PAUSE_INVITES,
            DiscordFeatureId.LOCAL_ACTIVITY_TRACKERS,
            DiscordFeatureId.DIRECT_FRIEND_INVITES,
            DiscordFeatureId.LOCAL_MILESTONES_SOCIAL,
            DiscordFeatureId.LOCAL_CHANNEL_DIGEST,
            DiscordFeatureId.MOBILE_QUICK_SWITCHER,
            DiscordFeatureId.COMPOSER_MARKDOWN_PREVIEW,
            DiscordFeatureId.ONE_HANDED_ERGONOMICS,
            DiscordFeatureId.PAUSE_GIF_PICKER,
            DiscordFeatureId.KEEP_MEDIA_PLAYING,
            DiscordFeatureId.FULL_RES_IMAGES,
            DiscordFeatureId.AUTO_MUTE_VOICE_JOIN,
            DiscordFeatureId.VOICE_CALL_TIMER_ALERT,
            DiscordFeatureId.PREVENT_AFK_DISCONNECT,
            DiscordFeatureId.ANIMATION_SPEED_BOOST,
            DiscordFeatureId.HIGH_REFRESH_RATE,
            DiscordFeatureId.KEEP_SCREEN_AWAKE,
            DiscordFeatureId.AUTO_MUTE_NEW_SERVERS,
            DiscordFeatureId.LEAVE_EMPTY_VOICE,
            DiscordFeatureId.LEAVE_WHEN_DEAFENED,
            DiscordFeatureId.QUIET_CALL_NOTIFICATIONS,
            DiscordFeatureId.OPEN_SPOTIFY_IN_APP,
            DiscordFeatureId.PASTEL_ROLE_COLORS,
            DiscordFeatureId.BLUETOOTH_A2DP_CLARITY,
            DiscordFeatureId.BACKGROUND_MEDIA_PIP,
            DiscordFeatureId.COMPRESS_LARGE_UPLOADS,
            DiscordFeatureId.AUDIO_TO_VOICE_MESSAGE,
            DiscordFeatureId.SCREENSHARE_FGS_COMPAT_FIX,
            DiscordFeatureId.REANIMATED_SMOOTH_ENGINE,
            DiscordFeatureId.SAVE_MESSAGE_ATTACHMENTS,
            DiscordFeatureId.DOWNLOAD_VOICE_MESSAGES,
            DiscordFeatureId.SAVE_PROFILE_SERVER_MEDIA,
            DiscordFeatureId.BROWSE_SAVE_EXPRESSIONS,
            DiscordFeatureId.REVERSE_IMAGE_SEARCH,
            DiscordFeatureId.FAVOURITE_ANY_MEDIA,
            DiscordFeatureId.BRING_BACK_TENOR_GIFS,
            DiscordFeatureId.PICKER_FILE_SIZES,
            DiscordFeatureId.COPY_SPOTIFY_TRACK_ART,
            DiscordFeatureId.VOICE_VOLUME_BOOST,
            DiscordFeatureId.VOICE_CHANNEL_OPTIONS,
            DiscordFeatureId.PREVENT_VOICE_NOTE_CANCEL,
            DiscordFeatureId.VOICE_SLEEP_TIMER,
            DiscordFeatureId.CALL_HAPTIC_VIBRATION,
            DiscordFeatureId.VOICE_JOIN_LEAVE_ALERTS,
            DiscordFeatureId.VOICE_CALL_WELLNESS,
            DiscordFeatureId.FORCE_KRISP_FULLBAND,
            DiscordFeatureId.VOICE_CHANNEL_STATUS_EDITOR,
            DiscordFeatureId.LIVE_VOICE_CALL_TIMER,
            DiscordFeatureId.PERFORMANCE_SPEED_BOOSTER,
            DiscordFeatureId.METERED_DATA_SAVER,
            DiscordFeatureId.THERMAL_BATTERY_GOVERNOR,
            DiscordFeatureId.VOICE_ACCESSIBILITY_AUDIO,
            DiscordFeatureId.HARDWARE_KEY_VOICE_MUTE,
            DiscordFeatureId.AMOLED_DARK_THEME,
            DiscordFeatureId.OLED_NIGHT_DIMMER,
            DiscordFeatureId.BIOMETRIC_APP_LOCK,
            DiscordFeatureId.PRIVACY_RECENTS_SHIELD,
            DiscordFeatureId.DOUBLE_BACK_EXIT,
            DiscordFeatureId.FLOATING_SETTINGS_PILL,
            DiscordFeatureId.PIN_BUILTIN_BUNDLE,
            DiscordFeatureId.PASSKEY_RESIGN_HINT,
            DiscordFeatureId.CHANGE_PACKAGE_NAME,
            DiscordFeatureId.CUSTOM_BRANDING,
            DiscordFeatureId.CRASH_GUARD_CLEANER,
            DiscordFeatureId.CUSTOM_FONT_OVERRIDE,
            DiscordFeatureId.SYSTEM_EMOJI_OVERRIDE,
            DiscordFeatureId.MATERIAL_YOU_COLORS,
            DiscordFeatureId.CUSTOM_JSON_THEMES,
            DiscordFeatureId.SCHEDULED_QUIET_HOURS,
            DiscordFeatureId.CUSTOM_IDLE_TIMEOUT,
            DiscordFeatureId.STARTUP_MEMORY_UPLOAD_PROFILER,
            DiscordFeatureId.ENHANCED_DEV_MODE,
            DiscordFeatureId.OLED_BURNIN_GUARD,
            DiscordFeatureId.LOCAL_ENCRYPTED_VAULT,
            DiscordFeatureId.SCROLLABLE_EXPANDED_BAR,
            DiscordFeatureId.TYPING_AVATARS_CLDR_CAP,
            DiscordFeatureId.PERSISTENT_DRAFTS_SAFE_IO,
            DiscordFeatureId.CHANNEL_MUTE_TIMER_PRESETS,
            DiscordFeatureId.VOICE_BITRATE_HEALTH_HUD,
            DiscordFeatureId.MARKDOWN_TABLE_COPY_EXPORT,
            DiscordFeatureId.CLIPBOARD_TOKEN_LEAK_SHIELD,
            DiscordFeatureId.DETAILED_MESSAGE_REACTORS,
            DiscordFeatureId.MUTED_VOICE_JOIN_REMINDER,
            DiscordFeatureId.VOICE_PARTICIPANT_COUNT_BADGE,
            DiscordFeatureId.CUMULATIVE_VOICE_TIME_LEDGER,
            DiscordFeatureId.POST_CALL_VOICE_SUMMARY,
            DiscordFeatureId.ROLE_OPTIONS_QUICK_COPY,
            DiscordFeatureId.PER_CHANNEL_QUIET_FILTER,
            DiscordFeatureId.COMPACT_THREAD_FORUM_CARDS,
            DiscordFeatureId.QUICK_PIN_THREAD_JUMP_BAR,
            DiscordFeatureId.VOICE_AUDIO_CLIPPING_GUARD,
            DiscordFeatureId.OFFLINE_CHANNEL_NOTES,
            DiscordFeatureId.COMPACT_MEMBER_SIDEBAR,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin DiscordFeatureId must match Java DiscordPatchFeature 1:1.")

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRegex = Regex("""markDiscordFeatureApplied\(DiscordFeatureId\.([A-Z0-9_]+)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(218, markedConsts.size, "All 218 feature patches must call markDiscordFeatureApplied(...).")

        // Anti-fake-switch CI gate: every non-build-time Discord feature key MUST be wired in bootstrap.js or runtime Java.
        val bootstrapSrc = File(repoRoot, "patches/src/main/resources/zaxor/discord/bootstrap.js").readText(Charsets.UTF_8)
        val runtimeJavaSrc = File(repoRoot, "extensions/discord/src/main/java/app/zaxor/extension/discord")
            .walkTopDown()
            .filter { it.isFile && it.extension == "java" && it.name != "DiscordPatchFeature.java" && !it.name.contains("SettingsDialog") && !it.name.contains("I18n") }
            .joinToString("\n") { it.readText(Charsets.UTF_8) }
        val combinedRuntime = bootstrapSrc + "\n" + runtimeJavaSrc
        val buildTimeOnlyKeys = setOf("change_package_name", "custom_branding", "screenshare_fgs_compat_fix")
        val unwired = javaFeatureIds.filter { key ->
            key !in buildTimeOnlyKeys && !combinedRuntime.contains("\"$key\"") && !combinedRuntime.contains(key.uppercase())
        }
        assertTrue(unwired.isEmpty(), "Unwired/fake Discord feature switches detected: $unwired")
    }

    @Test
    fun `Discord bootstrap is pure 7-bit ASCII and entire suite enforces zero Nitro bypasses, zero ToS exploits, zero root`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val bootstrapFile = File(repoRoot, "patches/src/main/resources/zaxor/discord/bootstrap.js")
        assertTrue(bootstrapFile.isFile, "Missing Discord bootstrap.js resource.")
        val js = bootstrapFile.readText(Charsets.UTF_8)
        assertTrue(js.all { it.code in 0..127 }, "bootstrap.js MUST be pure 7-bit ASCII for HBC98 DP prelude injection.")
        assertTrue(js.contains("/*__ZAXOR_FEATURES__*/{}"), "bootstrap.js must preserve feature injection marker.")

        val scanDirs = listOf(
            File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/discord"),
            File(repoRoot, "extensions/discord/src/main/java/app/zaxor/extension/discord"),
            bootstrapFile,
        )
        val forbiddenTokens = listOf(
            "org.lsposed",
            "HiddenApiBypass",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "SYSTEM_ALERT_WINDOW",
            "WRITE_SETTINGS",
            "QUERY_ALL_PACKAGES",
            "MANAGE_EXTERNAL_STORAGE",
            "de.robv.android.xposed",
            // Zero paid Nitro / entitlement bypasses:
            "freeNitro",
            "unlockStreamQuality",
            "unlockSoundboard",
            "unlockSpotifyFree",
            "premiumType",
            // Zero Account-Risk ToS exploits:
            "platformSpoof",
            "silentEdit",
            "silentDelete",
            "fastDeleteChannels",
            "bypassSlowmode",
            "fakeDeafen",
            "noTyping",
            "noDelete",
        )
        for (target in scanDirs) {
            val files = if (target.isFile) listOf(target) else target.walkTopDown().filter { it.isFile }.toList()
            for (f in files) {
                val content = f.readText()
                for (tok in forbiddenTokens) {
                    assertFalse(
                        content.contains(tok),
                        "Forbidden policy/root/Nitro/ToS token '$tok' found in ${f.name}",
                    )
                }
            }
        }
    }
}
