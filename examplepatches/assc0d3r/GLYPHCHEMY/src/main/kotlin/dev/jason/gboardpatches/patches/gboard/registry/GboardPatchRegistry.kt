package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import dev.jason.gboardpatches.patches.gboard.features.editingaccesspoints.gboardEditingAccessPointsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.editingaccesspoints.gboardEditingAccessPointsLifecyclePatch
import app.morphe.patcher.patch.ResourcePatchBuilder
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import dev.jason.gboardpatches.patches.gboard.features.accessibilitylayout.gboardAccessibilityLayoutFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accessibilitylayout.gboardAccessibilityLayoutFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.emojibar.gboardEmojiFastAccessRowBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishUppercaseToggleFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.gboardAccessPointsMenuFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.gboardAccessPointsMenuFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.quickinsert.gboardQuickInsertFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.quickinsert.gboardQuickInsertFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.emojisize.gboardEmojiSizeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.emojisize.gboardEmojiSizeFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.emojibar.gboardEmojiFastAccessRowFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.showallemoji.gboardShowAllEmojiBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.showallemoji.gboardShowAllEmojiFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointcount.gboardAccessPointCountFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointcount.gboardAccessPointCountFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.advisor.gboardPatchAdvisorPatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.atmention.gboardAtMentionSuggestionsPatch
import dev.jason.gboardpatches.patches.gboard.features.swiftkey.gboardSwiftKeyModePatch
import dev.jason.gboardpatches.patches.gboard.features.biggertoolbar.gboardBiggerToolbarPatch
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.gboardBluetoothMicrophoneFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.gboardBluetoothMicrophoneFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.gboardBackupRestoreFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.gboardBackupRestoreManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.gboardDataBackupFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.calculator.gboardCalculatorFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.calculator.gboardCalculatorLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.about.gboardAboutPageResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardCustomSymbolsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardLinkCleanerBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardLinkCleanerFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.ramblerSilenceStop
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyComposerPatch
import dev.zioyre.ramblercustomendpoint.patches.ramblerCustomEndpointPatch
import dev.zioyre.ramblercustomendpoint.patches.ramblerCustomEndpointResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerWaveformAnimationPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerContactNamesPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerProductivityToolsPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerWritingToolsPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerToolbarExtrasPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerAtMentionSuggestionsPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerSharedExtensionPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerSharedSettingsResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerWaveformResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerCustomInstructionsResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerPersonalDictionaryResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerContactNamesResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerCursorEditingResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerAppContextResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerProductivityToolsResourcePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerWritingToolsResourcePatch
import dev.abotmaker.ramblerenhancements.patches.gboardClipboardReorderPatch
import dev.abotmaker.ramblerenhancements.patches.gboardHiddenFlagsOverridePatch
import dev.abotmaker.ramblerenhancements.patches.fullTranscriptChipPatch
import dev.abotmaker.ramblerenhancements.patches.verbatimModePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerSpoofVersionPatch
import dev.abotmaker.ramblerenhancements.patches.gboardUnlimitedUndoPatch
import dev.abotmaker.ramblerenhancements.patches.gboardFeaturesMenuAccessibilityPatch
import dev.abotmaker.ramblerenhancements.patches.gboardRowSwipeUndoPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerScriptPolicyPatch
import dev.abotmaker.ramblerenhancements.patches.ramblerPhoneticEnginePatch
import dev.abotmaker.ramblerenhancements.patches.ramblerHinglishLayoutPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardAdapterTrimPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardColumnCountPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardItemBindPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardLoaderPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardPrunePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.extraflags.gboardClutterFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.extraflags.gboardTypingLayoutFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.extraflags.gboardVoiceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.fullkeyboardsetting.gboardFullKeyboardLayoutSettingResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.developeroptions.gboardDeveloperOptionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.dictationcleaner.gboardDictationCleanerPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeOfficialImportPatch
import dev.jason.gboardpatches.patches.gboard.gboardRoundedKeyboardPanelPatch
import dev.jason.gboardpatches.patches.gboard.gboardFrostedGlassPatch
import dev.jason.gboardpatches.patches.gboard.gboardCustomThemePatch
import dev.jason.gboardpatches.patches.gboard.gboardAmoledDynamicDarkPatch
import dev.jason.gboardpatches.patches.gboard.gboardSpacebarLogoPatch
import dev.jason.gboardpatches.patches.gboard.gboardToolbarRoundChipsPatch
import dev.jason.gboardpatches.patches.gboard.gboardKeyShapeSelectionPatch
import dev.jason.gboardpatches.patches.gboard.gboardOcrScanTextPatch
import dev.jason.gboardpatches.patches.gboard.gboardAiWritingToolsPatch
import dev.jason.gboardpatches.patches.gboard.features.smartpair.gboardSmartPairPatch
import dev.jason.gboardpatches.patches.gboard.features.smartspace.gboardSmartSpaceBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.micunblock.gboardMicUnblockPatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardCustomKeySoundsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardKeyEffectsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardKeyEffectsLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardCapturePatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishQwertyPointerPatch
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishUppercaseToggleFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.vietnamesetone.gboardVietnameseToneBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.vietnamesetone.gboardVietnameseToneFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.learntypedwords.gboardLearnTypedWordsBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.learntypedwords.gboardLearnedWordsBackupPatch
import dev.jason.gboardpatches.patches.gboard.features.learntypedwords.gboardLwHubPatch
import dev.jason.gboardpatches.patches.gboard.features.learntypedwords.perAppKeyboardLanguagePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardDeviceIntelligenceFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardDeviceIntelligenceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardGrammarCheckerFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardGrammarCheckerFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardKeyShapeSelectionFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardKeyShapeSelectionFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.lanftp.gboardLanFtpFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.lanftp.gboardLanFtpManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.immersive.gboardEmojiKeyOnRightPatch
import dev.jason.gboardpatches.patches.gboard.features.immersive.gboardGlassPanelPatch
import dev.jason.gboardpatches.patches.gboard.features.immersive.gboardGlassPressEffectPatch
import dev.jason.gboardpatches.patches.gboard.features.immersive.gboardImmersiveKeyboardPatch
import dev.jason.gboardpatches.patches.gboard.features.immersive.gboardKeyMapperWatchdogPatch
import dev.jason.gboardpatches.patches.gboard.features.immersive.gboardThemeFollowsDarkModePatch
import dev.jason.gboardpatches.patches.gboard.features.immersive.gboardTranslucentBottomBarPatch
import dev.jason.gboardpatches.patches.gboard.features.ioslayout.gboardIosFlickLayoutPatch
import dev.jason.gboardpatches.patches.gboard.features.ioslayout.gboardIosQwertyLayoutPatch
import dev.jason.gboardpatches.patches.gboard.features.latinglobe.gboardLatinGlobeKeyIgnoreIntervalBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.latinglobe.gboardLatinGlobeKeyIgnoreIntervalFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsPointerOwnerPatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoPolicyPatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.applyGboardApplicationDisplayName
import dev.jason.gboardpatches.patches.gboard.features.packagerename.isValidGboardAppDisplayName
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.googlecomponents.gboardRemoveGoogleComponentsPatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.expressivekeyboard.gboardExpressiveKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.expressivekeyboard.gboardExpressiveKeyboardSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.gboardSettingsHomepageBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.gboardSettingsHomepageFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardAccessPointPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardModePatch
import dev.jason.gboardpatches.patches.gboard.features.spaceswipe.gboardSpaceSwipeLanguageBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spaceswipe.gboardSpaceSwipeLanguageFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.suggestionslots.gboardSuggestionSlotsBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.suggestionslots.gboardSuggestionSlotsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.gboardSymbolFooterOrderBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.gboardSymbolFooterOrderFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.gboardSwipeDismissBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.gboardSwipeDismissFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.shiftdelete.gboardShiftDeleteBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.shiftdelete.gboardShiftDeleteFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.swipeleftdelete.gboardSwipeLeftDeletePatch
import dev.jason.gboardpatches.patches.gboard.features.swipeleftdelete.gboardSwipeLeftDeletePointerPatch
import dev.jason.gboardpatches.patches.gboard.features.swiperightundo.gboardSwipeRightUndoPatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowPanelLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowSwipeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPointerOwnerComposerPatch
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributions1803Patch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.features.zhuyinbottomrow.gboardZhuyinBottomRowWeightFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyinbottomrow.gboardZhuyinBottomRowWeightSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyinslide.gboardZhuyinSlidePointerAnchorPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD_BETA
import dev.srwi.gintype.patches.gboard.registry.gintypeCustomHoldPopupsPatch
import dev.srwi.gintype.patches.gboard.registry.gintypeMultiglidePatch
import dev.srwi.gintype.patches.gboard.registry.gintypeThiccTopBarPatch
import dev.srwi.gintype.patches.gboard.registry.gintypeTypingEffectsPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadPreferencePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardhistory.gboardClipboardHistoryPatch
import dev.jason.gboardpatches.patches.gboard.features.crashreporter.gboardCrashReporterPatch
import dev.jason.gboardpatches.patches.gboard.features.suggestedsettings.gboardSuggestedSettingsPatch
import dev.jason.gboardpatches.patches.gboard.features.bottomrow.gboardSpaceBarRowHeightPatch
import dev.jason.gboardpatches.patches.gboard.features.appicon.gboardCustomAppIconResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.toolbar.gboardImeServiceCapturePatch
import dev.jason.gboardpatches.patches.gboard.features.toolbar.gboardToolbarButtonsBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.toolbar.gboardToolbarHotkeysBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.toolbar.gboardToolbarHotkeysFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbar.gboardToolbarIdAdmissionPatch
import dev.jason.gboardpatches.patches.gboard.features.playstoreupdates.gboardDisablePlayStoreUpdatesResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.liquidglass.gboardLiquidGlassFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.liquidglass.gboardLiquidGlassPopupPatch
import dev.jason.gboardpatches.patches.gboard.features.liquidglass.gboardLiquidGlassSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.textshortcuts.gboardTextShortcutsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardSmoothSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardToolbarRoundChipsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardWhatsAppEnterFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardCircleToSearchEnterFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toprownumberhints.gboardTopRowNumberHintsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toprownumberhints.gboardTopRowNumberHintsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.cursormagnifier.gboardCursorMagnifierFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursormagnifier.gboardCursorAnchorInfoBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.shiftcase.gboardShiftCaseFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.autofill.gboardAutofillToolbarFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.typingstats.gboardTypingStatsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.swipeselection.gboardSwipeSelectionLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.favemoji.gboardFavemojiLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.customsettings.gboardCustomSettingsEmojiColumnsFlagPatch
import dev.jason.gboardpatches.patches.gboard.features.customsettings.gboardCustomSettingsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.customsettings.gboardCustomSettingsLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.customsettings.gboardCustomSettingsUndoFlagPatch
import dev.electroundead.gboardvoice.patches.gboardVoiceInputPatch
import dev.custom.gboardpatches.patches.extras.multilingualSuggestionPatch
import dev.custom.gboardpatches.patches.keyboard.spacebarDoubleTapUndoRedoPatch
import dev.custom.gboardpatches.patches.enterkey.disableOneHandedEnterPatch
import dev.custom.gboardpatches.patches.enterkey.disableOneHandedEnterSettingsPatch
import dev.custom.gboardpatches.patches.haptics.modernKeypressHapticsPatch
import dev.custom.gboardpatches.patches.haptics.modernKeypressHapticsSettingsPatch
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch
import dev.custom.gboardpatches.patches.shared.gboardSettingsUiBridgePatch
import dev.arch.gboardairewrite.patches.oneTapAiRewritePatch
import dev.custom.gboardpatches.patches.punctuation.punctuationSpacingPatch
import dev.panta.patches.pantaBrandingPatch
import dev.panta.patches.pantaOfflinePatch
import dev.panta.patches.pantaScienceThemePatch

@Suppress("unused")
val gboardLanguageModelVersionsPatch = gboardPublicResourcePatch(
    featureId = "language_model_versions",
    name = "Dictionaries & Predictions",
    description = "可選擇字典、預測及輸入修正的資源版本\nChoose resource versions for dictionaries, predictions, and input correction.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesSettingsPatch,
        dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelFeatureMarkerPatch,
        dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelResourcesPatch)
}

@Suppress("unused")
val gboardKeypressHapticsPatch = gboardPublicResourcePatch(
    featureId = "keypress_haptics",
    name = "Keypress Vibration Intensity Control",
    description = "將按鍵震動由持續時間改為力度控制。\nControl keypress vibration intensity instead of duration.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesSettingsPatch,
        dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.gboardKeypressHapticsFeatureMarkerPatch,
        dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.gboardKeypressHapticsFlagValuePatch)
}

@Suppress("unused")
val gboardTypingStatsPatch = gboardPublicResourcePatch(
    featureId = "typing_stats",
    name = "Typing Statistics & Typo Analyze",
    description = "Inspired by Samsung Keys Cafe: local typing statistics dashboard (WPM speed, word count, accuracy %, Today/7-day toggle), visual mini-keyboard Typo Analyze heatmap (Typo vs Expected), Top-3 frequent typos, and a quick-access tile in the toolbar grid. Strictly privacy-first: never logs typed text and auto-pauses in passwords and Incognito mode.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTypingStatsFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardAutofillToolbarButtonPatch = gboardPublicResourcePatch(
    featureId = "autofill_toolbar_button",
    name = "Autofill Toolbar Button",
    description = "Adds a secure Autofill quick-access button to the toolbar and tools grid to manually trigger your active Android Autofill provider (Bitwarden, Google Password Manager, Samsung Pass, 1Password, KeePassDX, Proton Pass) when automatic suggestions do not appear. Includes an optional fallback to open your password manager if the active field rejects manual Autofill.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAutofillToolbarFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardWhatsAppEnterKeyPatch = gboardPublicResourcePatch(
    featureId = "whatsapp_enter_key",
    name = "WhatsApp Enter Key",
    description = "Show the newline Enter key instead of the Send button in WhatsApp chats without affecting Search in other apps.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardWhatsAppEnterFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardQuickInsertPatch = gboardPublicResourcePatch(
    featureId = "quick_insert",
    name = "Quick Insert",
    description = "Enable the Quick Insert panel and toolbar access point.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardQuickInsertFeatureMarkerPatch,
        gboardQuickInsertFlagValuePatch,
    )
}

@Suppress("unused")
val gboardAccessPointsMenuStylePatch = gboardPublicResourcePatch(
    featureId = "access_points_menu_style",
    name = "Access Points menu style",
    description = "Switch between the new and legacy Access Points menu styles.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAccessPointsMenuFeatureMarkerPatch,
        gboardAccessPointsMenuFlagValuePatch,
    )
}

@Suppress("unused")
val gboardTextShortcutsPatch = gboardPublicResourcePatch(
    featureId = "text_shortcuts",
    name = "Text Shortcuts",
    description = "Add Samsung Keyboard-style case-sensitive Text Shortcuts with top-bar suggestion pill, optional Space auto-replace, and a quick-access tile in the toolbar grid.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTextShortcutsFeatureMarkerPatch,
        gboardToolbarRoundChipsSoftKeyPatch,
    )
}




@Suppress("unused")
val gboardCircleToSearchEnterKeyPatch = gboardPublicResourcePatch(
    featureId = "circle_to_search_enter_key",
    name = "Circle to Search Enter Key",
    description = "Replace the newline key with a familiar Search button when typing follow-up queries in Google Circle to Search so you can submit with one tap.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCircleToSearchEnterFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardTopRowNumberHintsPatch = gboardPublicResourcePatch(
    featureId = "top_row_number_hints",
    name = "Hide Top Row Number Hints",
    description = "Hide 0-9 digit hints on the top letter row while keeping all other symbol hints on the keyboard unchanged.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTopRowNumberHintsFeatureMarkerPatch,
        gboardTopRowNumberHintsSoftKeyPatch,
    )
}

@Suppress("unused")
val gboardCursorMagnifierPatch = gboardPublicResourcePatch(
    featureId = "cursor_magnifier",
    name = "Cursor Magnifier",
    description = "Show an adaptive floating cursor magnifier during spacebar cursor control across external apps and built-in Gboard editors, matching Liquid Glass, Frosted Glass, or Stock themes.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCursorMagnifierFeatureMarkerPatch,
        gboardSpacebarGestureBytecodePatch,
        gboardCursorAnchorInfoBytecodePatch,
    )
}

@Suppress("unused")
val gboardShiftCaseCyclingPatch = gboardPublicResourcePatch(
    featureId = "shift_case_cycling",
    name = "Shift Case Cycling",
    description = "Cycle the case of selected text by tapping Shift: lowercase, Capitalized, UPPERCASE. Keep selection when you cycle. Off by default.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardShiftCaseFeatureMarkerPatch,
        gboardSpacebarGestureBytecodePatch,
    )
}

@Suppress("unused")
val gboardShowAllEmojiPatch = gboardPublicResourcePatch(
    featureId = "show_all_emoji",
    name = "Show All Emoji",
    description = "在表情符號面板中保留系統字型無法顯示的表情符號，通常顯示為方框。\n" +
        "Keep emoji that the system font can't draw in the emoji panel. They usually appear as empty boxes.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardShowAllEmojiFeatureMarkerPatch,
        gboardShowAllEmojiBytecodePatch,
    )
}

private fun gboardPublicResourcePatch(
    featureId: String,
    // Null publishes nothing: the registry builds an unnamed patch that the bundle does not offer.
    name: String?,
    description: String,
    default: Boolean,
    block: ResourcePatchBuilder.() -> Unit,
) = GboardTargetAdmission.admittedContributions(featureId).let { admitted ->
    resourcePatch(
        name = name.takeIf { admitted.isNotEmpty() },
        description = description,
        default = default,
    ) {
        if (admitted.isNotEmpty()) {
            block()
            GboardContributionWiring.wireAdmitted(featureId, admitted, this)
        }
    }
}

@Suppress("unused")
val gboardZhuyinSlideInputPatch = gboardPublicResourcePatch(
    featureId = "zhuyin_slide_input",
    name = "Zhuyin Slide Input",
    description = "注音鍵盤支持上下滑輸入\nEnable slide-up and slide-down input on the Zhuyin keyboard.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardAboutPageResourcePatch,
        gboardPatchesExtensionCarrierPatch,
    )
}

@Suppress("unused")
val gboardEnglishQwertySlideUppercaseTogglePatch = gboardPublicResourcePatch(
    featureId = "english_qwerty_up_flick_uppercase",
    name = "English QWERTY Flick Case",
    description = "英文 QWERTY 鍵盤上滑大寫、下滑小寫\nFlick up for uppercase and flick down for lowercase on the English QWERTY keyboard. Flicking down also overrides auto-capitalization.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardAboutPageResourcePatch,
        gboardPatchesSettingsPatch,
        gboardEnglishUppercaseToggleFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardHideLongPressAccentsPatch = gboardPublicResourcePatch(
    featureId = "hide_long_press_accents",
    name = "Hide Long-Press Accents",
    description = "隱藏拉丁字母長按彈窗中的重音變體，同時保留符號、編輯快捷鍵與非拉丁鍵盤\n" +
        "Hide accented Latin variants in letter long-press popups while keeping symbols, editing shortcuts, and non-Latin keyboards unchanged.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardAboutPageResourcePatch,
        gboardPatchesSettingsPatch,
        gboardHideLongPressAccentsFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardLongPressQuickActionsPatch = gboardPublicResourcePatch(
    featureId = "long_press_editing_shortcuts",
    name = "Long-Press Editing Shortcuts",
    description = "在英文 QWERTY 與注音鍵盤加入全選、復原、複製、剪下、貼上與重做長按快捷鍵\n" +
        "Add Select all, Undo, Copy, Cut, Paste, and Redo long-press shortcuts " +
        "to English QWERTY and Zhuyin.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardLongPressQuickActionsFeatureMarkerPatch,
    )
}

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


@Suppress("unused")
val gboardFloatingWebSearchPatch = gboardPublicResourcePatch(
    featureId = "floating_web_search",
    name = "Floating Web Search",
    description = "直接從 Gboard 開啟懸浮網頁，快速搜尋需要的資訊。\n" +
        "Open a floating web page directly from Gboard to quickly search for the information you need.",
        default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardFloatingWebSearchFeatureMarkerPatch,
        gboardFloatingWebSearchManifestPatch,
        gboardAccessPointContributions1803Patch,
    )
}

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


@Suppress("unused")
val gboardSwipeDismissPatch = gboardPublicResourcePatch(
    featureId = "swipe_down_to_dismiss_keyboard",
    name = "Swipe Down to Dismiss Keyboard",
    description = "從建議列或工具列向下滑動以關閉鍵盤。\n" +
        "Swipe down from the suggestions or toolbar to close the keyboard.",
    default = true,
) {
    // KeyboardViewHolder.dispatchTouchEvent(MotionEvent)Z is not obfuscated and keeps its six
    // registers on 18.8.0, so the interceptor needs no per-release target and only the gate.
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSwipeDismissFeatureMarkerPatch,
        gboardSwipeDismissBytecodePatch,
    )
}

@Suppress("unused")
val gboardSamsungSpacebarGesturesPatch = gboardPublicResourcePatch(
    featureId = "samsung_spacebar_gestures",
    name = "Samsung Spacebar Gestures",
    description = "在空白鍵手勢中加入 Samsung 風格操作：左右滑動切換語言、長按移動游標，並可隱藏語言切換鍵。\n" +
        "Enable Samsung-style spacebar gestures: swipe left/right to switch languages, long-press to move the cursor, and optionally hide the language switch key.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSpacebarGestureFeatureMarkerPatch,
        gboardSpacebarGestureResourcePatch,
    )
    // The bytecode and soft-key halves are capability contributions, admitted and wired by
    // GboardContributionWiring rather than depended on directly here.
}

@Suppress("unused")
val gboardSpaceSwipeLanguagePatch = gboardPublicResourcePatch(
    featureId = "space_swipe_language",
    name = "Swipe Space to Switch Language",
    description = "在空白鍵上左右滑動切換鍵盤語言，而不是移動游標。\n" +
        "Swipe left or right on the space bar to switch keyboard language instead of moving the cursor.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSpaceSwipeLanguageFeatureMarkerPatch,
        gboardSpaceSwipeLanguageBytecodePatch,
    )
}

@Suppress("unused")
val gboardSuggestionSlotsPatch = gboardPublicResourcePatch(
    featureId = "suggestion_slots",
    name = "Suggestion Strip Slots",
    description = "讓鍵盤上方的建議列可顯示 5 個字詞，而不是 3 個（預設仍為 3）。\n" +
        "Lets the suggestion strip above the keys show 5 words instead of 3 (3 by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSuggestionSlotsFeatureMarkerPatch,
        gboardSuggestionSlotsBytecodePatch,
    )
}

@Suppress("unused")
val gboardAdvancedVoiceTypingPatch = gboardPublicResourcePatch(
    featureId = "advanced_voice_typing",
    name = "Advanced Voice Typing",
    description = "啟用進階語音輸入（包含自動標點功能），並另外為不支援進階語音輸入的繁體中文語音啟用自動標點\n" +
        "Enable Advanced Voice Typing with automatic punctuation, and separately enable automatic punctuation for Traditional Chinese voice typing, which does not support Advanced Voice Typing.",
    // Retargeted to the real 18.6.3 chain through GboardVersionBindings: native readiness
    // Lsmi;->a()Z, eligibility Lsmz;, formatter Lsgm;, model download Lsdx;(Context,Lsdy;,,Lacdy;),
    // journal Labue;->bJ, zh-TW callback Lsdw;, and the Leqn;->c:Leqh; config gate. Applies on
    // 18.6.3; not yet runtime-verified on a device, so the flag overrides stay best-effort.
    default = true,
) {
    // Advanced Voice Typing binds to classes absent from the 18.8.3 release APK
    // (Lakzk;, Lalyi;, Latta;, Lalzk;, Lbffa;, Lakzj;, Lalhf;), so it stays on the
    // non-release target set. All other features use COMPATIBILITY_GBOARD which now includes the release.
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAdvancedVoiceFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardBluetoothMicrophonePatch = gboardPublicResourcePatch(
    featureId = "use_bluetooth_microphone",
    name = "Use Bluetooth Microphone",
    description = "啟用 語音輸入 -> 使用藍芽麥克風\n" +
        "Enable Voice typing -> Use Bluetooth microphone.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardBluetoothMicrophoneFeatureMarkerPatch,
        gboardBluetoothMicrophoneFlagValuePatch,
    )
}

@Suppress("unused")
val gboardSplitKeyboardPatch = gboardPublicResourcePatch(
    featureId = "enable_split_keyboard",
    name = "Enable split keyboard",
    description = "啟用分離式鍵盤\nEnable the split keyboard layout.",
        default = true,
) {
    // Split Keyboard binds to classes absent from the 18.8.3 release APK
    // (Lafvk;, Lafri;), so it stays on the non-release target set.
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSplitKeyboardFeatureMarkerPatch,
        gboardSplitKeyboardAccessPointPatch,
        gboardSplitKeyboardModePatch,
    )
}

@Suppress("unused")
val gboardAccessibilityLayoutPatch = gboardPublicResourcePatch(
    featureId = "enable_accessibility_layout",
    name = "Enable accessibility layout",
    description = "啟用無障礙鍵盤配置\nEnable accessibility layout.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAccessibilityLayoutFeatureMarkerPatch,
        gboardAccessibilityLayoutFlagValuePatch,
    )
}

@Suppress("unused")
val gboardEmojiKitchenBrowsePatch = gboardPublicResourcePatch(
    featureId = "emoji_kitchen_browse",
    name = "Emoji Kitchen Browse",
    description = "啟用 Emoji Kitchen 瀏覽介面\nEnable Emoji Kitchen browse interface.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        gboardEmojiKitchenBrowseFeatureMarkerPatch,
        gboardEmojiKitchenBrowseFlagValuePatch,
    )
}


@Suppress("unused")
val gboardEmojiFastAccessRowPatch = gboardPublicResourcePatch(
    featureId = "emoji_fast_access_row_stability",
    name = "Stable Emoji Fast-Access Row",
    description = "Keeps Gboard's emoji fast-access row mounted while the keyboard stays visible, " +
        "preventing the row from collapsing and re-animating on every keyboard-context switch.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardEmojiFastAccessRowFeatureMarkerPatch,
        gboardEmojiFastAccessRowBytecodePatch,
    )
}

@Suppress("unused")
val gboardEmojiSizePatch = gboardPublicResourcePatch(
    featureId = "emoji_size",
    name = "Change Emoji Size",
    description = "自訂 Gboard Emoji 顯示大小\n" +
        "Customize Gboard emoji display size.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        gboardEmojiSizeFeatureMarkerPatch,
        gboardEmojiSizeFlagValuePatch,
    )
}

@Suppress("unused")
val gboardAccessPointCountPatch = gboardPublicResourcePatch(
    featureId = "access_point_count",
    name = "Top Toolbar Item Count",
    description = "自訂 Gboard 頂端工具列項目數量\n" +
        "Customize the Gboard top toolbar item count.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAccessPointCountFeatureMarkerPatch,
        gboardAccessPointCountFlagValuePatch,
    )
}

@Suppress("unused")
val gboardCloseProactiveSuggestionsPatch = gboardPublicResourcePatch(
    featureId = "close_proactive_suggestions",
    name = "Close Proactive Suggestions",
    description = "在主動建議列顯示關閉按鈕\n" +
        "Show a dismiss button in the proactive suggestions bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCloseProactiveSuggestionsFeatureMarkerPatch,
        gboardCloseProactiveSuggestionsFlagValuePatch,
    )
}

@Suppress("unused")
val gboardZhuyinQuickTraditionalSimplifiedTogglePatch = gboardPublicResourcePatch(
    featureId = "zhuyin_quick_traditional_simplified_toggle",
    name = "Zhuyin Quick Traditional/Simplified Toggle",
    description = "注音 ㄥ 上滑快速切換繁簡\nSwipe up on Zhuyin ㄥ to quickly toggle Traditional and Simplified Chinese.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardZhuyinSlideInputPatch,
    )
}

@Suppress("unused")
val gboardCustomSymbolsPatch = gboardPublicResourcePatch(
    featureId = "custom_symbols",
    name = "Custom Symbols",
    description = "新增獨立的特殊符號分頁，長按逗號->愛心\nAdd a dedicated custom symbols tab and replace the long-press comma entry with a heart shortcut.",
    // Verified on Gboard 18.6.3 arm64: the provider/receiver wrapper is
    // Lpey; (KeyboardProviderReceiverWrapper, per its own log strings), the keyboard
    // wrapper Lpbw; is Lovs; ("KeyboardWrapper.onKeyboardReady"), metrics is
    // Lidl;->b(Lpwf;)Lxai; and the footer consumer is Lgve;. All six sub-patches apply.
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardAboutPageResourcePatch,
        gboardCustomSymbolsFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardRoundedKeyboardPatch = gboardPublicResourcePatch(
    featureId = "rounded_keyboard_panel",
    name = "Rounded Keyboard Panel",
    description = "調整鍵盤面板圓角，支援每個角獨立設定半徑\nAdjust keyboard panel corner radii, with per-corner radius control.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardRoundedKeyboardFeatureMarkerPatch,
        gboardRoundedKeyboardBytecodePatch,
    )
}

@Suppress("unused")
val gboardCustomTopRowSwipePatch = gboardDirectResourcePatch(
    name = "Snippets & Scripts",
    description = "透過工具列懸浮面板輸入常用文字片段或執行 JavaScript 腳本\n" +
        "Insert saved text snippets or run JavaScript scripts from the toolbar floating panel.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTopRowSwipeFeatureMarkerPatch,
        gboardTopRowPanelLifecyclePatch,
        gboardAccessPointContributions1803Patch,
    )
}

@Suppress("unused")
val gboardSecondToolbarRowPatch = gboardDirectResourcePatch(
    name = "Second Toolbar Row",
    description = "新增常駐的第二排 Gboard 工具列按鈕，打字出現候選字時也不會消失\n" +
        "Keep a persistent second row of Gboard toolbar buttons visible even while typing.",
    default = true
) {
    // The lifecycle half consumes GboardEditingAccessPointsTargets, which are still 18.8.1
    // shapes. They do not resolve on the 18.8.3 release, so offer this patch on the beta set
    // only, matching patches-list.json.
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSecondToolbarFeatureMarkerPatch,
        gboardSecondToolbarLifecyclePatch,
        gboardAccessPointContributions1803Patch,
    )
}

@Suppress("unused")
val gboardDeveloperOptionsPatch = gboardPublicResourcePatch(
    featureId = "developer_options",
    name = "Developer options",
    description = "啟用 開發人員選項 與 Flag 編輯器，你可以自己修改Flag的值\nEnable Developer options and the Flag Editor, allowing you to modify flag values.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardDeveloperOptionsFeatureMarkerPatch
    )
}

@Suppress("unused")
val gboardBackupRestorePatch = gboardPublicResourcePatch(
    featureId = "backup_restore",
    name = "Backup & Restore",
    description = "匯出或還原全部 Patches 設定，並備份、比較及還原 Gboard PB/XML flag store\n" +
        "Export or restore all Patches settings, and back up, compare, or restore the Gboard PB/XML flag store.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardBackupRestoreFeatureMarkerPatch,
        gboardBackupRestoreManifestPatch,
        gboardDataBackupFlagValuePatch,
    )
}

@Suppress("unused")
val gboardSymbolsFooterOrderPatch = gboardPublicResourcePatch(
    featureId = "emojis_stickers_gifs_tab_order",
    name = "Emojis, stickers & GIFs Tab Order",
    description = "自訂 Gboard「Emojis, stickers & GIFs」底部 tabs 的排序，支援拖曳調整\nCustomize the bottom tab order in Gboard's Emojis, stickers & GIFs panel with drag-and-drop reordering.",
        default = true
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSymbolFooterOrderFeatureMarkerPatch,
        gboardSymbolFooterOrderBytecodePatch
    )
}

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


@Suppress("unused")
val gboardClipboardContentLimitPatch = gboardPublicResourcePatch(
    featureId = "clipboard_custom_character_limit",
    name = "Clipboard Custom Character Limit",
    description = "自訂每個文字剪貼簿項目的最大字元數\nCustomize the maximum character count for each text clipboard item.",
    default = true
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardClipboardContentLimitFeatureMarkerPatch,
        gboardClipboardContentLimitFlagValuePatch
    )
}

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


@Suppress("unused")
val gboardLanFtpServerPatch = gboardPublicResourcePatch(
    featureId = "lan_ftp_server",
    name = "FTP Server",
    description = "新增區域網路 FTP 伺服器，支援檔案瀏覽、傳輸與下載續傳\n" +
        "Add a LAN FTP server with file browsing, transfers, and download resume.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardLanFtpFeatureMarkerPatch,
        gboardLanFtpManifestPatch,
    )
}

@Suppress("unused")
val gboardDeviceIntelligencePatch = gboardPublicResourcePatch(
    featureId = "enable_inline_autofill_suggestions",
    name = "Enable Inline Autofill Suggestions",
    description = "啟用內嵌自動填入建議\nEnable Inline Autofill Suggestions",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        gboardDeviceIntelligenceFlagValuePatch,
        gboardDeviceIntelligenceFeatureMarkerPatch
    )
}

@Suppress("unused")
val gboardGrammarCheckerFlagPatch = gboardPublicResourcePatch(
    featureId = "grammar_checker",
    name = "Grammar Checker",
    description = "啟用 修正和建議 > 文法檢查\nEnable Text correction > Grammar check.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        gboardGrammarCheckerFlagValuePatch,
        gboardGrammarCheckerFeatureMarkerPatch
    )
}

@Suppress("unused")
val gboardInlineSuggestionsFlagPatch = gboardPublicResourcePatch(
    featureId = "inline_suggestions",
    name = "Inline Suggestions",
    description = "啟用 修正和建議 > 智慧撰寫\nEnable Text correction > Smart Compose.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        gboardInlineSuggestionsFlagValuePatch,
        gboardInlineSuggestionsFeatureMarkerPatch
    )
}

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


@Suppress("unused")
val gboardSettingsHomepagePatch = gboardPublicResourcePatch(
    featureId = "settings_homepage_override",
    name = "Settings Homepage Override",
    description = "允許切換新版或舊版 Gboard 設定頁面\nAllow switching between the new and legacy Gboard settings pages.",
    default = true
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSettingsHomepageFeatureMarkerPatch,
        gboardSettingsHomepageBytecodePatch
    )
}

@Suppress("unused")
val gboardLatinGlobeKeyIgnoreIntervalPatch = gboardPublicResourcePatch(
    featureId = "latin_globe_key_ignore_interval",
    name = "Latin Globe Key Ignore Interval",
    description = "新增英文鍵盤地球鍵忽略時間覆寫，可獨立控制輸入後切語言延遲\nAdd an independent English globe key ignore interval override for post-typing language-switch delay.",
    // Not verified on Gboard 18.6.3: its fingerprints still resolve to the older
    // (mitigated) binding set and the patch refuses to apply. Kept disabled by default.
    // LatinIme->Q()Lykz is the 18.6.3 globe factory, but Lykz has several float fields and
    // nothing marks which one is the ignore interval; guessing would silently change the
    // keyboard delay. Disabled until the field is confirmed.
        default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardLatinGlobeKeyIgnoreIntervalFeatureMarkerPatch,
        gboardLatinGlobeKeyIgnoreIntervalBytecodePatch
    )
}

@Suppress("unused")
val gboardZhuyinBottomRowWeightPatch = gboardPublicResourcePatch(
    featureId = "zhuyin_bottom_row_key_sizes",
    name = "Zhuyin Bottom Row Key Sizes",
    description = "調整注音鍵盤底排按鍵大小\nAdjust Zhuyin keyboard bottom-row key sizes.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardZhuyinBottomRowWeightFeatureMarkerPatch,
        gboardZhuyinBottomRowWeightSoftKeyPatch
    )
}

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.



// ---------------------------------------------------------------------------
// Patches that used to be registered from the second, forked copy of this suite
// (src/main/kotlin/patches). They are declared here so every feature has exactly
// one implementation: the forked tree was removed so a fix can no longer land in
// a copy that nothing compiles into the bundle.
// ---------------------------------------------------------------------------
private fun gboardDirectResourcePatch(
    // Null publishes nothing: the registry builds an unnamed patch that the bundle does not offer.
    name: String?,
    description: String,
    default: Boolean,
    block: ResourcePatchBuilder.() -> Unit,
) = resourcePatch(
    name = name,
    description = description,
    default = default,
) {
    block()
}

@Suppress("unused")
val gboardClipboardEnhancementsPublicPatch = gboardDirectResourcePatch(
    name = "Clipboard Enhancements",
    description = "Enhance clipboard retention time, item count limit, preview lines, countdown/creation time labels, order index, and column count.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardAboutPageResourcePatch,
        gboardPatchesSettingsPatch,
        gboardClipboardFeatureMarkerPatch,
        gboardClipboardLoaderPatch,
        gboardClipboardPrunePatch,
        gboardClipboardColumnCountPatch,
        gboardClipboardAdapterTrimPatch,
        gboardClipboardItemBindPatch,
    )
}

@Suppress("unused")
val gboardWebClipboardPatch = gboardDirectResourcePatch(
    name = "Web Clipboard",
    description = "Add the phone-hosted Web Clipboard with browser sync, pairing, and a Quick Settings Tile.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardWebClipboardFeatureMarkerPatch,
        gboardWebClipboardManifestPatch,
        gboardWebClipboardAssetsPatch,
        gboardWebClipboardCapturePatch,
    )
}

@Suppress("unused")
val gboardEditingAccessPointsPatch = gboardDirectResourcePatch(
    name = "Toolbar Editing Buttons",
    description = "Add Select All, Copy, Cut and Paste to the menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardEditingAccessPointsFeatureMarkerPatch,
        gboardEditingAccessPointsLifecyclePatch,
        gboardAccessPointContributions1803Patch,
    )
}

@Suppress("unused")
val gboardCursorTrackpadPatch = gboardDirectResourcePatch(
    name = "Enable cursor trackpad mode",
    description = "Long-press the space bar to use cursor trackpad and lock modes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCursorTrackpadFeatureMarkerPatch,
        gboardCursorTrackpadFlagValuePatch,
        gboardCursorTrackpadPreferencePatch,
    )
}

@Suppress("unused")
val gboardManualIncognitoModePatch = gboardDirectResourcePatch(
    name = "Incognito Mode Toggle",
    description = "Add an Incognito toggle to the Access Point toolbar and configure clipboard and voice typing availability while Incognito mode is active.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardManualIncognitoFeatureMarkerPatch,
        gboardManualIncognitoLifecyclePatch,
        gboardManualIncognitoPolicyPatch,
        gboardAccessPointContributions1803Patch,
    )
}

@Suppress("unused")
val gboardSimpleCalculatorPatch = gboardDirectResourcePatch(
    name = "Simple Calculator",
    description = "Type an expression and show a scrollable equation plus its answer in Gboard's suggestion row.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCalculatorFeatureMarkerPatch,
        gboardCalculatorLifecyclePatch,
    )
}

@Suppress("unused")
val gboardKeyPressVisualEffectsPatch = gboardDirectResourcePatch(
    name = "Key Press Visual Effects",
    description = "Add layered keyboard-underlay and keycap visual effects with customizable palettes.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardKeyEffectsFeatureMarkerPatch,
        gboardKeyEffectsLifecyclePatch,
    )
}

@Suppress("unused")
val gboardCustomKeySoundsPatch = gboardDirectResourcePatch(
    name = "Custom Key Sounds",
    description = "Import sound packs and assign sounds to regular, backspace, and function keys.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCustomKeySoundsFeatureMarkerPatch,
        gboardKeyEffectsLifecyclePatch,
    )
}

@Suppress("unused")
val gboardSmoothSuggestionAnimationsPatch = gboardDirectResourcePatch(
    name = "Smooth Suggestion Animations",
    description = "Animate updated suggestions with one of six selectable visual styles.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSmoothSuggestionsFeatureMarkerPatch,
        gboardToolbarRoundChipsSoftKeyPatch,
    )
}

@Suppress("unused")
val gboardExpressiveKeyboardPatch = gboardDirectResourcePatch(
    name = "Expressive Keyboard",
    description = "Add Expressive Keyboard styles, Material 3 Expressive shapes, AGSL Liquid Glass, sounds, OpenGL shaders, and QuickJS mods to Gboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardExpressiveKeyboardFeatureMarkerPatch,
        gboardFrostedGlassLifecyclePatch,
        gboardExpressiveKeyboardSoftKeyPatch,
    )
}

// The iOS layouts are resource-only patches: they replace keyboard definition XML and the layouts it
// includes. The keyboard-definition cache keeps the parsed definitions across updates, so both
// depend on the cache refresh to show up on an update of an already patched install.
@Suppress("unused")
val gboardIosQwertyLayoutPublicPatch = gboardDirectResourcePatch(
    name = "iOS QWERTY layout",
    description = "Puts the globe key of the letter keyboards at the bottom left, where it is on the " +
        "Japanese 12-key keyboards, and lays out the English symbol keyboard like the iOS \"123\" and " +
        "\"#+=\" pages. Gboard's number row setting keeps working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardIosQwertyLayoutPatch)
}

@Suppress("unused")
val gboardIosFlickLayoutPublicPatch = gboardDirectResourcePatch(
    name = "iOS flick layout",
    description = "Changes the Japanese 12-key keyboard to the layout of iOS with \"flick only\" enabled: " +
        "123, ABC and あいう keys and the globe key on the left, and backspace, space and a two-row " +
        "enter key on the right.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardIosFlickLayoutPatch)
}

// Ported from JacksonJones2003/immersive-keyboard-patches (GPLv3). The drawing and theme hooks
// live in that project's runtime extension, bundled here as extensions/immersive-keyboard.mpe.
@Suppress("unused")
val gboardImmersiveKeyboardPublicPatch = gboardDirectResourcePatch(
    name = "Immersive Keyboard",
    description = "Extends the keyboard under the camera cutout in landscape instead of leaving " +
        "an empty strip beside it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardImmersiveKeyboardPatch)
}

@Suppress("unused")
val gboardEmojiKeyOnRightPublicPatch = gboardDirectResourcePatch(
    name = "Emoji Key On Right",
    description = "Moves the dedicated emoji key from the left of the spacebar to just left of " +
        "the enter / search key.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardEmojiKeyOnRightPatch)
}

@Suppress("unused")
val gboardTranslucentBottomBarPublicPatch = gboardDirectResourcePatch(
    name = "Translucent Bottom Bar",
    description = "Makes the bar under the keyboard (behind the globe and close buttons) match the " +
        "keyboard's color, opacity and blur, for use with transparent themes such as Frosted Glass.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardTranslucentBottomBarPatch)
}

@Suppress("unused")
val gboardGlassPanelPublicPatch = gboardDirectResourcePatch(
    name = "Glass Panel",
    description = "Turns the translucent keyboard panel into glass, with the system's own glass " +
        "material on vivo OriginOS and lit edges and a sheen elsewhere. Keys are left as they are. " +
        "Works on top of Translucent Bottom Bar and Frosted Glass.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardGlassPanelPatch)
}

@Suppress("unused")
val gboardGlassPressEffectPublicPatch = gboardDirectResourcePatch(
    name = "Glass Press Effect",
    description = "Adds vivo-style liquid glass touch feedback: a soft light blooms out from your " +
        "finger across the keyboard background, and the keys around your finger dip and spring back.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardGlassPressEffectPatch)
}

@Suppress("unused")
val gboardLiquidGlassPatch = gboardPublicResourcePatch(
    featureId = "liquid_glass",
    name = "Liquid Glass Keys",
    description = "Render keyboard keys with a real-time AGSL liquid glass shader (Fresnel rim, angled glare, chromatic dispersion, pressed-key lens, and spring squish) that pairs cleanly with Frosted Glass.\n" +
        "???????????? ??????? ? ????? ??????? ?????? ? ??????? AGSL-??????? (???????????? ????, ?????, ????????????? ?????????, ?????? ????? ??? ??????? ? ????????? ??????).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardLiquidGlassFeatureMarkerPatch,
        gboardLiquidGlassSoftKeyPatch,
        gboardLiquidGlassPopupPatch,
    )
}

@Suppress("unused")
val gboardThemeFollowsDarkModePublicPatch = gboardDirectResourcePatch(
    name = "Theme Follows Dark Mode",
    description = "Adds a \"Light & dark pair\" menu to the top of Gboard's Themes screen, so the " +
        "keyboard switches theme when the system dark mode changes. It can switch the wallpaper " +
        "between a light and a dark image too.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardThemeFollowsDarkModePatch)
}

@Suppress("unused")
val gboardKeyMapperWatchdogPublicPatch = gboardDirectResourcePatch(
    name = "Key Mapper Watchdog",
    description = "Uses Shizuku to restart Key Mapper's Expert Mode system bridge when it stops. " +
        "Lets Gboard run shell commands, so only use it if you want this.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardKeyMapperWatchdogPatch)
}

// Ported from ImNoammm/Noams-Morphe-Patches. It is manifest-only, so it carries no obfuscated
// target and needs no per-release derivation. That project's patch also disables cloud backup;
// this repo already has "Disable Cloud Backup" for that, so the two do not overlap here.
@Suppress("unused")
val gboardRemoveGoogleComponentsPublicPatch = gboardDirectResourcePatch(
    name = "Remove Google components",
    description = "移除 Play services、Phenotype 與 Pixel 應用會呼叫的 receiver 和 service，" +
        "以及 Google 套件可見性與 Google metadata。\n" +
        "Remove the receivers and services that Play services, Phenotype and Pixel apps call " +
        "into, Google package visibility, and Google metadata.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardRemoveGoogleComponentsPatch)
}

// Ported from ImNoammm/Noams-Morphe-Patches. Their settings screen lets the window be changed at
// runtime; here it is a patch option, so no part of their extension is carried.
@Suppress("unused")
val gboardClipboardHistoryPublicPatch = gboardDirectResourcePatch(
    name = "Clipboard history",
    description = "延長剪貼簿歷史保留時間：永久，或指定小時數。\n" +
        "Keep clipboard history longer: forever, or a chosen number of hours.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(gboardClipboardHistoryPatch)
}

@Suppress("unused")
val gboardClipboardLinkCleanerPublicPatch = gboardDirectResourcePatch(
    name = "Clean clipboard links",
    description = "Remove common tracking parameters from links when copied, including YouTube's " +
        "si value and website utm_ tags. Turn it off in Gboard Patches → Clipboard.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardClipboardLinkCleanerFeatureMarkerPatch,
        gboardClipboardLinkCleanerBytecodePatch,
    )
}

// Ported from ImNoammm/Noams-Morphe-Patches. Their settings screen lets the share be changed at
// runtime; here it is a patch option, and the row scaling lives in this repo's own extension.
@Suppress("unused")
val gboardSpaceBarRowHeightPublicPatch = gboardDirectResourcePatch(
    name = "Space bar row height",
    description = "縮短空白鍵所在的鍵盤底排，讓鍵盤佔用更少螢幕。\n" +
        "Shrink the keyboard row that holds the space bar so the keyboard takes less of the screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardSpaceBarRowHeightPatch)
}

@Suppress("unused")
val gboardVietnameseToneStylePatch = gboardPublicResourcePatch(
    featureId = "vietnamese_tone_style",
    name = "Vietnamese Tone Style",
    description = "Choose where Vietnamese tone marks go in oa, oe and uy: old style hoa or new style hoa.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVietnameseToneFeatureMarkerPatch,
        gboardVietnameseToneBytecodePatch,
    )
}

@Suppress("unused")
val gboardLearnTypedWordsPatch = gboardPublicResourcePatch(
    featureId = "learn_typed_words",
    name = "Learn typed words",
    description = "Gboard remembers the words you type (Arabic and English), stores them only on " +
        "the phone, and suggests them from the first letters once you have typed a word twice.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())

    dependsOn(
        gboardLearnTypedWordsBytecodePatch,
    )
}

@Suppress("unused")
val gboardShiftDeletePatch = gboardDirectResourcePatch(
    name = "Shift + Backspace Forward Delete",
    description = "按住 Shift 再按退格鍵，會刪除游標右邊的字，作用等同電腦鍵盤的 Delete 鍵。\n" +
        "Hold Shift and press Backspace to delete the character after the cursor, like the Delete key on a computer keyboard.",
    default = true,
) {
    // Lpki;->dQ(Lojj;)V exists only on the 18.8.3 release upload, so this patch is gated to it.
    compatibleWith(gboardCompatibility18_8_3Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardShiftDeleteFeatureMarkerPatch,
        gboardShiftDeleteBytecodePatch,
    )
}

// Ported from leverageinventions/GboardTweaks (v1.0.47, GPL-3.0).
// Horizontal swipe across the keyboard to move the cursor, or drag from Shift/Delete for
// character selection. Hooks Lpki;->onStartInputView, Lpki;->onWindowHidden, and
// SoftKeyboardView.dispatchTouchEvent (obfuscated target — release-gated).
@Suppress("unused")
val gboardSwipeSelectionPatch = gboardDirectResourcePatch(
    name = "Swipe Selection",
    description = "Swipe horizontally across the keyboard to move the cursor linearly, or drag " +
        "starting from Shift / Delete for character selection. Off by default; symbols, editing " +
        "shortcuts, and non-Latin keyboards are unaffected.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSwipeSelectionLifecyclePatch,
    )
}

// Ported from leverageinventions/GboardTweaks (v1.0.47, GPL-3.0).
// Pins favorite emojis in Gboard's Recent Emojis tab in user-defined order. Installs SQLite
// write-freeze triggers on Gboard's emoji_shares table so Gboard cannot overwrite pinned rows.
// Hooks Lpki;->onStartInputView (obfuscated target — release-gated).
@Suppress("unused")
val gboardFavemojiPatch = gboardDirectResourcePatch(
    name = "Favemoji",
    description = "Pin favorite emojis in Gboard's Recent Emojis tab in exact user-defined order. " +
        "Installs SQLite write-freeze triggers on the emoji_shares table so Gboard cannot " +
        "overwrite or reorder pinned rows.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardFavemojiLifecyclePatch,
    )
}

// Ported from leverageinventions/GboardTweaks (v1.0.52, GPL-3.0).
// Adds the Custom Settings controls to the Gboard Patches settings host and routes the two
// Phenotype flag overrides (undo_max_chunk, emoji_picker_columns) through the audited
// GboardFlagFamilyComposer hook. undo_suppress_app_pattern was dropped upstream in v1.0.48.
@Suppress("unused")
val gboardCustomSettingsPatch = gboardDirectResourcePatch(
    name = "Custom Settings",
    description = "Adds the GboardTweaks controls to the Gboard Patches settings: Swipe Selection, " +
        "Favemoji, Emoji Picker Columns, Hide Undo/Redo Suggestions and the 0-9 digit snippets. " +
        "Applies the undo_max_chunk and emoji_picker_columns flag overrides.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3Release())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCustomSettingsFeatureMarkerPatch,
        gboardCustomSettingsLifecyclePatch,
        gboardCustomSettingsUndoFlagPatch,
        gboardCustomSettingsEmojiColumnsFlagPatch,
    )
}

// Wrapper that exposes the Gboard signature bypass bytecode patch as a named,
// published patch so it appears in the patch inventory and can be toggled.
@Suppress("unused")
val gboardSignatureBypassPatch = gboardPublicResourcePatch(
    featureId = "add_gboard_signature_bypass",
    name = "Add Gboard Signature Bypass",
    description = "Bypass Gboard's own APK signature whitelist so a patched, re-signed " +
        "Gboard can use features that verify the signer, such as themes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(dev.jason.gboardpatches.patches.gboard.features.signaturebypass.gboardSignatureBypassBytecodePatch)
}

@Suppress("unused")
val gboardTypingLayoutFlagsPatch = resourcePatch(
    name = "Typing & Layout Flags (18.8.3)",
    description = "Typing and layout flags for Gboard 18.8.3, ported from bin0culars/bin0culars-patches:\n" +
        "Manual capitals are protected, physical-keyboard auto-capitalization is on, and Emoji " +
        "Kitchen suggestions stay out of the typing strip.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTypingLayoutFlagValuePatch,
    )
}

@Suppress("unused")
val gboardClutterFlagsPatch = resourcePatch(
    name = "Paste, Privacy & Promo Flags (18.8.3)",
    description = "Clipboard, privacy and clutter flags for Gboard 18.8.3, ported from " +
        "bin0culars/bin0culars-patches:\n" +
        "A plain-text paste chip, no Rambler voice clips kept for training, and Gboard tips, " +
        "promos, banners and tooltips turned off.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardClutterFlagValuePatch,
    )
}

@Suppress("unused")
val gboardVoiceFlagsPatch = resourcePatch(
    name = "Voice & Rambler Flags (18.8.3)",
    description = "Voice and Rambler flags for Gboard 18.8.3, ported from bin0culars/bin0culars-patches:\n" +
        "Calmer Rambler animations, no Rambler promos or survey, voice auto-punctuation and end " +
        "beep, and an Enter key on the voice toolbar.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVoiceFlagValuePatch,
    )
}

@Suppress("unused")
val gboardFullKeyboardOptionPatch = resourcePatch(
    name = "Full keyboard option (18.8.3)",
    description = "Gboard's own option for a full keyboard with Esc, Tab, Ctrl and arrow keys, " +
        "which it hides behind the enable_pk_simulator flag. Ported from " +
        "bin0culars/bin0culars-patches.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(
        gboardFullKeyboardLayoutSettingResourcePatch,
    )
}

object GboardPublishedPatchCatalog {
    val morpheRegistrations: Set<Patch> = linkedSetOf(
        gboardZhuyinSlideInputPatch,
        gboardEnglishQwertySlideUppercaseTogglePatch,
        gboardPointerOwnerComposerPatch,
        gboardEnglishQwertyPointerPatch,
        gboardLongPressQuickActionsPointerOwnerPatch,
        gboardSwipeLeftDeletePointerPatch,
        gboardZhuyinSlidePointerAnchorPatch,
        gboardHideLongPressAccentsPatch,
        gboardVietnameseToneStylePatch,
        gboardLearnTypedWordsPatch,
        gboardLearnedWordsBackupPatch,
        perAppKeyboardLanguagePatch,
        gboardLongPressQuickActionsPatch,
        gboardFloatingWebSearchPatch,
        gboardSwipeDismissPatch,
        gboardShiftDeletePatch,
        gboardSwipeLeftDeletePatch,
        gboardSwipeRightUndoPatch,
        gboardSamsungSpacebarGesturesPatch,
        gboardSpaceSwipeLanguagePatch,
        gboardSuggestionSlotsPatch,
        gboardAdvancedVoiceTypingPatch,
        gboardBluetoothMicrophonePatch,
        gboardSignatureBypassPatch,
        gboardSplitKeyboardPatch,
        gboardAccessibilityLayoutPatch,
        gboardAccessPointCountPatch,
        gboardCloseProactiveSuggestionsPatch,
        gboardZhuyinQuickTraditionalSimplifiedTogglePatch,
        gboardCustomSymbolsPatch,
        multilingualSuggestionPatch,
        spacebarDoubleTapUndoRedoPatch,
        punctuationSpacingPatch,
        gboardRoundedKeyboardPatch,
        gboardRoundedKeyboardPanelPatch,
        gboardCustomTopRowSwipePatch,
        gboardSecondToolbarRowPatch,
        gboardBackupRestorePatch,
        gboardPatchAdvisorPatch,
        gboardDeveloperOptionsPatch,
        gboardSymbolsFooterOrderPatch,
        gboardClipboardContentLimitPatch,
        gboardLanFtpServerPatch,
        gboardDeviceIntelligencePatch,
        gboardGrammarCheckerFlagPatch,
        gboardInlineSuggestionsFlagPatch,
        gboardLanguageModelVersionsPatch,
        gboardKeypressHapticsPatch,
        gboardSettingsHomepagePatch,
        gboardLatinGlobeKeyIgnoreIntervalPatch,
        gboardZhuyinBottomRowWeightPatch,
        gboardKeyPressVisualEffectsPatch,
        gboardCustomKeySoundsPatch,
        gboardSmoothSuggestionAnimationsPatch,
        gboardExpressiveKeyboardPatch,
        gboardIosQwertyLayoutPublicPatch,
        gboardIosFlickLayoutPublicPatch,
        gboardImmersiveKeyboardPublicPatch,
        gboardEmojiKeyOnRightPublicPatch,
        gboardTranslucentBottomBarPublicPatch,
        gboardGlassPanelPublicPatch,
        gboardGlassPressEffectPublicPatch,
        gboardLiquidGlassPatch,
        gboardThemeFollowsDarkModePublicPatch,
        gboardKeyMapperWatchdogPublicPatch,
        gintypeMultiglidePatch,
        gintypeThiccTopBarPatch,
        gintypeCustomHoldPopupsPatch,
        gintypeTypingEffectsPatch,
        gboardCustomAppIconResourcePatch,
        gboardToolbarButtonsBytecodePatch,
        gboardToolbarHotkeysBytecodePatch,
        gboardImeServiceCapturePatch,
        gboardToolbarIdAdmissionPatch,
        gboardToolbarHotkeysFeatureMarkerPatch,
        gboardDisablePlayStoreUpdatesResourcePatch,
        gboardTextShortcutsPatch,
        gboardSmoothSuggestionsFeatureMarkerPatch,
        gboardWhatsAppEnterFeatureMarkerPatch,
        gboardTypingStatsPatch,
        gboardAutofillToolbarButtonPatch,
        gboardWhatsAppEnterKeyPatch,
        gboardQuickInsertPatch,
        gboardAccessPointsMenuStylePatch,
        gboardCircleToSearchEnterKeyPatch,
        gboardTopRowNumberHintsPatch,
        gboardCursorMagnifierPatch,
        gboardShiftCaseCyclingPatch,
        gboardAtMentionSuggestionsPatch,
        gboardSwiftKeyModePatch,
        gboardRemoveGoogleComponentsPublicPatch,
        gboardClipboardEnhancementsPublicPatch,
        gboardClipboardHistoryPublicPatch,
        gboardClipboardLinkCleanerPublicPatch,
        ramblerSilenceStop,
        ramblerCustomEndpointPatch,
        ramblerWaveformAnimationPatch,
        ramblerContactNamesPatch,
        ramblerProductivityToolsPatch,
        ramblerWritingToolsPatch,
        ramblerToolbarExtrasPatch,
        fullTranscriptChipPatch,
        verbatimModePatch,
        ramblerSpoofVersionPatch,
        gboardUnlimitedUndoPatch,
        gboardFeaturesMenuAccessibilityPatch,
        gboardRowSwipeUndoPatch,
        ramblerScriptPolicyPatch,
        ramblerPhoneticEnginePatch,
        ramblerHinglishLayoutPatch,
        ramblerAtMentionSuggestionsPatch,
        gboardClipboardReorderPatch,
        gboardHiddenFlagsOverridePatch,
        gboardSpaceBarRowHeightPublicPatch,
        gboardCrashReporterPatch,
        gboardCursorTrackpadPatch,
        gboardBiggerToolbarPatch,
        gboardSuggestedSettingsPatch,
        gboardDictationCleanerPatch,
        gboardHermeticFlagOverridesPatch,
        gboardTypingLayoutFlagsPatch,
        gboardClutterFlagsPatch,
        gboardVoiceFlagsPatch,
        gboardFullKeyboardOptionPatch,
        gboardEmojiKitchenBrowsePatch,
        gboardEmojiSizePatch,
        gboardEmojiFastAccessRowPatch,
        gboardShowAllEmojiPatch,
        gboardSwipeSelectionPatch,
        gboardFavemojiPatch,
        gboardCustomSettingsPatch,
        gboardVoiceInputPatch,
        gboardFrostedGlassPatch,
        gboardCustomThemePatch,
        gboardAmoledDynamicDarkPatch,
        gboardOcrScanTextPatch,
        gboardAiWritingToolsPatch,
        gboardSmartPairPatch,
        gboardSmartSpaceBytecodePatch,
        gboardManualIncognitoModePatch,
        gboardMicUnblockPatch,
        gboardSpacebarLogoPatch,
        gboardToolbarRoundChipsPatch,
        gboardKeyShapeSelectionPatch,
        disableOneHandedEnterSettingsPatch,
        disableOneHandedEnterPatch,
        modernKeypressHapticsSettingsPatch,
        modernKeypressHapticsPatch,
        encarnianSettingsHubPatch,
        gboardSettingsUiBridgePatch,
        oneTapAiRewritePatch,
        pantaScienceThemePatch,
        pantaBrandingPatch,
        pantaOfflinePatch,
    ).filterTo(linkedSetOf()) { patch -> patch.name != null }

    fun publishedInventory(version: String): String {
        val publishedPatches = morpheRegistrations.sortedBy { patch -> patch.name }.map { patch ->
            PublishedPatch(
                name = patch.name!!,
                description = patch.description,
                use = patch.default,
                dependencies = patch.dependencies.mapNotNull { dependency -> dependency.name }.sorted(),
                compatiblePackages = patch.compatibility?.mapNotNull { compatibility ->
                    compatibility.publishedPackageVersions()
                }?.toMap(),
                options = patch.options.values.map { option ->
                    PublishedPatch.Option(
                        key = option.key,
                        title = option.title,
                        description = option.description,
                        required = option.required,
                        type = option.type.toString(),
                        default = option.default,
                        values = option.values,
                    )
                },
            )
        }
        val gson = GsonBuilder()
            .serializeNulls()
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create()
        val inventory = JsonObject().apply {
            addProperty("version", version)
            add("patches", gson.toJsonTree(publishedPatches))
        }

        return gson.toJson(inventory) + "\n"
    }

    // Keeps the published package-to-versions shape that patcher 2.x no longer exposes:
    // stable targets win over experimental ones, and any version-less target means all versions.
    private fun Compatibility.publishedPackageVersions(): Pair<String, Set<String>?>? {
        val packageName = packageName ?: return null
        val listedTargets = targets.filter { target -> !target.isExperimental }.ifEmpty { targets }
        if (listedTargets.isEmpty() || listedTargets.any { target -> target.version == null }) {
            return packageName to null
        }
        return packageName to listedTargets.mapTo(linkedSetOf()) { target -> target.version!! }
    }

    private class PublishedPatch(
        val name: String,
        val description: String?,
        val use: Boolean,
        val dependencies: List<String>,
        val compatiblePackages: Map<String, Set<String>?>?,
        val options: List<Option>,
    ) {
        class Option(
            val key: String,
            val title: String?,
            val description: String?,
            val required: Boolean,
            val type: String,
            val default: Any?,
            val values: Map<String, Any?>?,
        )
    }
}

@Suppress("unused")
val gboardHermeticFlagOverridesPatch = app.morphe.patcher.patch.bytecodePatch(
    name = "Hermetic flag overrides (18.8.3+)",
    description = "Hooks Gboard FlagManager (V5) CreateFlag/ResourceFlag to apply typed " +
        "HERMETRIC_OVERRIDE values by flag name. Foundation for 18.8.3+ hidden-flag ports " +
        "(layout/voice/rambler/privacy flags) without per-build obfuscated bindings.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3Release())
    dependsOn(dev.jason.gboardpatches.patches.gboard.shared.gboardHermeticFlagHooksPatch)
}
