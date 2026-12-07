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
import dev.jason.gboardpatches.patches.gboard.features.accesspointcount.gboardAccessPointCountFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointcount.gboardAccessPointCountFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.gboardAccessPointsMenuFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.gboardAccessPointsMenuFlagValuePatch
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
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardAdapterTrimPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardColumnCountPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardItemBindPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardLoaderPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardPrunePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.developeroptions.gboardDeveloperOptionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeOfficialImportPatch
import dev.jason.gboardpatches.patches.gboard.features.emojisize.gboardEmojiSizeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.emojisize.gboardEmojiSizeFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardCustomKeySoundsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardKeyEffectsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardKeyEffectsLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardKeySoundsBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardCapturePatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishUppercaseToggleFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.vietnamesetone.gboardVietnameseToneBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.vietnamesetone.gboardVietnameseToneFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.learntypedwords.gboardLearnTypedWordsBytecodePatch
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
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoPolicyPatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.applyGboardApplicationDisplayName
import dev.jason.gboardpatches.patches.gboard.features.packagerename.isValidGboardAppDisplayName
import dev.jason.gboardpatches.patches.gboard.features.quickinsert.gboardQuickInsertFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.quickinsert.gboardQuickInsertFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.googlecomponents.gboardRemoveGoogleComponentsPatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.expressivekeyboard.gboardExpressiveKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.expressivekeyboard.gboardExpressiveKeyboardSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.gboardSettingsHomepageBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.gboardSettingsHomepageFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.signaturebypass.gboardSignatureBypassBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardAccessPointPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardModePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.gboardSymbolFooterOrderBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.gboardSymbolFooterOrderFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.gboardSwipeDismissBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.gboardSwipeDismissFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.swipeleftdelete.gboardSwipeLeftDeletePatch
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
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributions1803Patch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.features.zhuyinbottomrow.gboardZhuyinBottomRowWeightFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyinbottomrow.gboardZhuyinBottomRowWeightSoftKeyPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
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
import dev.jason.gboardpatches.patches.gboard.features.textshortcuts.gboardTextShortcutsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardSmoothSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardToolbarRoundChipsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardWhatsAppEnterFeatureMarkerPatch
import app.morphe.patches.gboard.gboardAaptWorkaroundPatch
import app.morphe.patches.gboard.gboardAmoledPatch
import app.morphe.patches.gboard.gboardBlockTelemetryPatch
import app.morphe.patches.gboard.gboardClipboardEnhancementsPatch
import app.morphe.patches.gboard.gboardClonePatch
import app.morphe.patches.gboard.gboardCoreIntegrityPatch
import app.morphe.patches.gboard.gboardDecoupleHapticsPatch
import app.morphe.patches.gboard.gboardDisableBackgroundSyncPatch
import app.morphe.patches.gboard.gboardDisableCloudBackupPatch
import app.morphe.patches.gboard.gboardDisablePhenotypeSyncPatch
import app.morphe.patches.gboard.gboardDisablePlayServicesPatch
import app.morphe.patches.gboard.gboardFeatureFlagsPatch
import app.morphe.patches.gboard.gboardHardenedIntentSecurityPatch
import app.morphe.patches.gboard.gboardModernHapticsPatch
import app.morphe.patches.gboard.gboardOfflineOnlyPatch
import app.morphe.patches.gboard.gboardResourceSlimmerPatch
import app.morphe.patches.gboard.gboardSettingsMenuPatch
import app.morphe.patches.gboard.gboardStripPermissionsPatch
import app.morphe.patches.gboard.gboardTranslateLimitPatch
import app.morphe.patches.gboard.gboardVoiceTypingIncognitoPatch
import app.morphe.patches.gboard.gboardZeroBottomInsetPatch

@Suppress("unused")
val gboardLanguageModelVersionsPatch = gboardPublicResourcePatch(
    featureId = "language_model_versions",
    // Not offered on 18.8.1; the code stays in the tree for a later port.
    name = null,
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
    compatibleWith(gboardCompatibility18_8())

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
    compatibleWith(gboardCompatibility18_8())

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
    compatibleWith(gboardCompatibility18_8())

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
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSpacebarGestureFeatureMarkerPatch,
        gboardSpacebarGestureResourcePatch,
    )
    // The bytecode and soft-key halves are capability contributions, admitted and wired by
    // GboardContributionWiring rather than depended on directly here.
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
    compatibleWith(COMPATIBILITY_GBOARD)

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
val gboardEmojiSizePatch = gboardPublicResourcePatch(
    featureId = "change_emoji_size",
    name = "Change emoji size",
    description = "變更表情符號大小\nChange emoji size.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardEmojiSizeFeatureMarkerPatch,
        gboardEmojiSizeFlagValuePatch,
    )
}

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


@Suppress("unused")
val gboardAccessPointsMenuStylePatch = gboardPublicResourcePatch(
    featureId = "access_points_menu_style",
    name = "Access Points menu style",
    description = "切換新版或舊版 Access Points 選單樣式\n" +
        "Switch between the new and legacy Access Points menu styles.",
    // Not verified on Gboard 18.6.3: its fingerprints still resolve to the older
    // (mitigated) binding set and the patch refuses to apply. Kept disabled by default.
    // 18.6.3 moved the access-point menu onto Lmpq (fields p/r/k still match) but the menu
    // panel contract (Lmte/Lmtc + Lpms body id) no longer exists, so this needs a rewrite,
    // not a rebind. Disabled until that is done.
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAccessPointsMenuFeatureMarkerPatch,
        gboardAccessPointsMenuFlagValuePatch,
    )
}

@Suppress("unused")
val gboardSplitKeyboardPatch = gboardPublicResourcePatch(
    featureId = "enable_split_keyboard",
    name = "Enable split keyboard",
    description = "啟用分離式鍵盤\nEnable the split keyboard layout.",
        default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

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

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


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

// Duplicate of a patch already shipped by the ported suite: this registration was
// removed so the bundle exposes a single implementation of the feature.


@Suppress("unused")
val gboardQuickInsertPatch = gboardPublicResourcePatch(
    featureId = "quick_insert",
    name = "Quick Insert",
    description = "啟用快速插入面板與工具列入口\n" +
        "Enable the Quick Insert panel and toolbar access point.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardQuickInsertFeatureMarkerPatch,
        gboardQuickInsertFlagValuePatch,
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
    compatibleWith(COMPATIBILITY_GBOARD)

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
    compatibleWith(gboardCompatibility18_8())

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
    compatibleWith(COMPATIBILITY_GBOARD)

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
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSettingsHomepageFeatureMarkerPatch,
        gboardSettingsHomepageBytecodePatch
    )
}

@Suppress("unused")
val gboardLatinGlobeKeyIgnoreIntervalPatch = gboardPublicResourcePatch(
    featureId = "latin_globe_key_ignore_interval",
    // Not offered on 18.8.1; the code stays in the tree for a later port.
    name = null,
    description = "新增英文鍵盤地球鍵忽略時間覆寫，可獨立控制輸入後切語言延遲\nAdd an independent English globe key ignore interval override for post-typing language-switch delay.",
    // Not verified on Gboard 18.6.3: its fingerprints still resolve to the older
    // (mitigated) binding set and the patch refuses to apply. Kept disabled by default.
    // LatinIme->Q()Lykz is the 18.6.3 globe factory, but Lykz has several float fields and
    // nothing marks which one is the ignore interval; guessing would silently change the
    // keyboard delay. Disabled until the field is confirmed.
    default = false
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
    // Not offered on 18.8.1; the code stays in the tree for a later port.
    name = null,
    description = "Enhance clipboard retention time, item count limit, preview lines, countdown/creation time labels, order index, and column count.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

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
    // Not offered on 18.8.1; the code stays in the tree for a later port.
    name = null,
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
    // Not offered on 18.8.1; the code stays in the tree for a later port.
    name = null,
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
    compatibleWith(gboardCompatibility18_8())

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
    compatibleWith(gboardCompatibility18_8())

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
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCustomKeySoundsFeatureMarkerPatch,
        gboardKeyEffectsLifecyclePatch,
        gboardKeySoundsBytecodePatch,
    )
}

@Suppress("unused")
val gboardSmoothSuggestionAnimationsPatch = gboardDirectResourcePatch(
    name = "Smooth Suggestion Animations",
    description = "Animate updated suggestions with one of six selectable visual styles.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSmoothSuggestionsFeatureMarkerPatch,
        gboardToolbarRoundChipsSoftKeyPatch,
    )
}

@Suppress("unused")
val gboardExpressiveKeyboardPatch = gboardDirectResourcePatch(
    name = "Expressive Keyboard (Beta)",
    description = "[Beta] Add Expressive Keyboard styles, Material 3 Expressive shapes, AGSL Liquid Glass, sounds, OpenGL shaders, and QuickJS mods to Gboard.",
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
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardClipboardHistoryPatch)
}

@Suppress("unused")
val gboardClipboardLinkCleanerPublicPatch = gboardDirectResourcePatch(
    name = "Clean clipboard links",
    description = "Remove common tracking parameters from links when copied, including YouTube's " +
        "si value and website utm_ tags. Turn it off in Gboard Patches → Clipboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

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
    compatibleWith(gboardCompatibility18_8())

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
    compatibleWith(gboardCompatibility18_8())

    dependsOn(
        gboardLearnTypedWordsBytecodePatch,
    )
}

object GboardPublishedPatchCatalog {
@Suppress("unused")
val gboardKveldCoreIntegrityPatch = gboardCoreIntegrityPatch

@Suppress("unused")
val gboardKveldAaptWorkaroundPatch = gboardAaptWorkaroundPatch

@Suppress("unused")
val gboardKveldAmoledPatch = gboardAmoledPatch

@Suppress("unused")
val gboardKveldBlockTelemetryPatch = gboardBlockTelemetryPatch

@Suppress("unused")
val gboardKveldClipboardEnhancementsPatch = gboardClipboardEnhancementsPatch

@Suppress("unused")
val gboardKveldClonePatch = gboardClonePatch

@Suppress("unused")
val gboardKveldDecoupleHapticsPatch = gboardDecoupleHapticsPatch

@Suppress("unused")
val gboardKveldDisableBackgroundSyncPatch = gboardDisableBackgroundSyncPatch

@Suppress("unused")
val gboardKveldDisableCloudBackupPatch = gboardDisableCloudBackupPatch

@Suppress("unused")
val gboardKveldDisablePhenotypeSyncPatch = gboardDisablePhenotypeSyncPatch

@Suppress("unused")
val gboardKveldDisablePlayServicesPatch = gboardDisablePlayServicesPatch

@Suppress("unused")
val gboardKveldFeatureFlagsPatch = gboardFeatureFlagsPatch

@Suppress("unused")
val gboardKveldHardenedIntentSecurityPatch = gboardHardenedIntentSecurityPatch

@Suppress("unused")
val gboardKveldModernHapticsPatch = gboardModernHapticsPatch

@Suppress("unused")
val gboardKveldOfflineOnlyPatch = gboardOfflineOnlyPatch

@Suppress("unused")
val gboardKveldResourceSlimmerPatch = gboardResourceSlimmerPatch

@Suppress("unused")
val gboardKveldSettingsMenuPatch = gboardSettingsMenuPatch

@Suppress("unused")
val gboardKveldStripPermissionsPatch = gboardStripPermissionsPatch

@Suppress("unused")
val gboardKveldTranslateLimitPatch = gboardTranslateLimitPatch

@Suppress("unused")
val gboardKveldVoiceTypingIncognitoPatch = gboardVoiceTypingIncognitoPatch

@Suppress("unused")
val gboardKveldZeroBottomInsetPatch = gboardZeroBottomInsetPatch

// Deduplication notes:
// - GboardTopToolbarItemCount skipped: duplicates gboardAccessPointCountPatch ("Top Toolbar Item Count")
// - GboardForceIncognito skipped: duplicates gboardManualIncognitoFeatureMarkerPatch

    val morpheRegistrations: Set<Patch> = linkedSetOf(
        gboardZhuyinSlideInputPatch,
        gboardEnglishQwertySlideUppercaseTogglePatch,
        gboardHideLongPressAccentsPatch,
        gboardVietnameseToneStylePatch,
        gboardLearnTypedWordsPatch,
        gboardLongPressQuickActionsPatch,
        gboardFloatingWebSearchPatch,
        gboardSwipeDismissPatch,
        gboardSwipeLeftDeletePatch,
        gboardSwipeRightUndoPatch,
        gboardSamsungSpacebarGesturesPatch,
        gboardAdvancedVoiceTypingPatch,
        gboardBluetoothMicrophonePatch,
        gboardEmojiSizePatch,
        gboardAccessPointsMenuStylePatch,
        gboardSplitKeyboardPatch,
        gboardAccessibilityLayoutPatch,
        gboardAccessPointCountPatch,
        gboardCloseProactiveSuggestionsPatch,
        gboardQuickInsertPatch,
        gboardZhuyinQuickTraditionalSimplifiedTogglePatch,
        gboardCustomSymbolsPatch,
        gboardRoundedKeyboardPatch,
        gboardCustomTopRowSwipePatch,
        gboardSecondToolbarRowPatch,
        gboardBackupRestorePatch,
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
        gboardTextShortcutsFeatureMarkerPatch,
        gboardSmoothSuggestionsFeatureMarkerPatch,
        gboardWhatsAppEnterFeatureMarkerPatch,
        gboardAtMentionSuggestionsPatch,
        gboardSwiftKeyModePatch,
        gboardRemoveGoogleComponentsPublicPatch,
        gboardClipboardHistoryPublicPatch,
        gboardClipboardLinkCleanerPublicPatch,
        ramblerSilenceStop,
        gboardSpaceBarRowHeightPublicPatch,
        gboardCrashReporterPatch,
        gboardBiggerToolbarPatch,
        gboardSuggestedSettingsPatch,
        gboardKveldCoreIntegrityPatch,
        gboardKveldAaptWorkaroundPatch,
        gboardKveldAmoledPatch,
        gboardKveldBlockTelemetryPatch,
        gboardKveldClipboardEnhancementsPatch,
        gboardKveldClonePatch,
        gboardKveldDecoupleHapticsPatch,
        gboardKveldDisableBackgroundSyncPatch,
        gboardKveldDisableCloudBackupPatch,
        gboardKveldDisablePhenotypeSyncPatch,
        gboardKveldDisablePlayServicesPatch,
        gboardKveldFeatureFlagsPatch,
        gboardKveldHardenedIntentSecurityPatch,
        gboardKveldModernHapticsPatch,
        gboardKveldOfflineOnlyPatch,
        gboardKveldResourceSlimmerPatch,
        gboardKveldSettingsMenuPatch,
        gboardKveldStripPermissionsPatch,
        gboardKveldTranslateLimitPatch,
        gboardKveldVoiceTypingIncognitoPatch,
        gboardKveldZeroBottomInsetPatch,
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

