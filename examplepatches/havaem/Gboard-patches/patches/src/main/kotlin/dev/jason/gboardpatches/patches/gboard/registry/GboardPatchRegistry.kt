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
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.gboardBluetoothMicrophoneFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.gboardBluetoothMicrophoneFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.gboardBackupRestoreFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.gboardBackupRestoreManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.calculator.gboardCalculatorFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.calculator.gboardCalculatorLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.about.gboardAboutPageResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardCustomSymbolsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardSelectAllPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardAdapterTrimPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardColumnCountPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardItemBindPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardLoaderPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardPrunePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardUrlCleanerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.developeroptions.gboardDeveloperOptionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.customstickers.gboardCustomStickersFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.customstickers.gboardCustomStickersPackListPatch
import dev.jason.gboardpatches.patches.gboard.features.customstickers.gboardCustomStickersPanelPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeOfficialImportPatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardCapturePatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.gboardWebClipboardManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishUppercaseToggleFeatureMarkerPatch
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
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.latinglobe.gboardLatinGlobeKeyIgnoreIntervalBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.latinglobe.gboardLatinGlobeKeyIgnoreIntervalFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoPolicyPatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.applyGboardApplicationDisplayName
import dev.jason.gboardpatches.patches.gboard.features.packagerename.gboardPackageRenameResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.isValidGboardPackageName
import dev.jason.gboardpatches.patches.gboard.features.packagerename.isValidGboardAppDisplayName
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.gboardSettingsHomepageBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.gboardSettingsHomepageFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardAccessPointPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardModePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.gboardSymbolFooterOrderBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.gboardSymbolFooterOrderFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.shiftdelete.gboardShiftDeleteBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.shiftdelete.gboardShiftDeleteFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.textexpander.gboardTextExpanderBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.textexpander.gboardTextExpanderFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.typingsuggestions.gboardTypingSuggestionsLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.vietnamesetone.gboardVietnameseToneBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.applanguage.gboardAppLanguageFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.appcorrection.gboardAppCorrectionBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.appcorrection.gboardAppCorrectionFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.appsuggestions.gboardAppSuggestionsBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.appsuggestions.gboardAppSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.spaceswipe.gboardSpaceSwipeLanguageBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spaceswipe.gboardSpaceSwipeLanguageFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.suggestionslots.gboardSuggestionSlotsBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.suggestionslots.gboardSuggestionSlotsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.vietnamesetone.gboardVietnameseToneFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.showallemoji.gboardShowAllEmojiBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.showallemoji.gboardShowAllEmojiFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.gboardSwipeDismissBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.gboardSwipeDismissFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowPanelLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowSwipeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributionsPatch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.features.zhuyinbottomrow.gboardZhuyinBottomRowWeightFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyinbottomrow.gboardZhuyinBottomRowWeightSoftKeyPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_DEFAULT_PATCHED_PACKAGE_NAME
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PACKAGE_NAME

@Suppress("unused")
val gboardLanguageModelVersionsPatch = gboardPublicResourcePatch(
    featureId = "language_model_versions",
    name = "Dictionaries & Predictions",
    description = "Choose resource versions for dictionaries, predictions, and input correction.\n" +
        "Chọn phiên bản tài nguyên cho từ điển, dự đoán và sửa lỗi nhập.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesSettingsPatch,
        dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelFeatureMarkerPatch,
        dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelResourcesPatch)
}

@Suppress("unused")
val gboardEmojiKitchenBrowsePatch = gboardPublicResourcePatch(
    featureId = "emoji_kitchen_browse",
    name = "Emoji Kitchen Browse",
    description = "Enable the Emoji Kitchen expand browse button.\n" +
        "Bật nút mở rộng để duyệt Emoji Kitchen.",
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
val gboardShowAllEmojiPatch = gboardPublicResourcePatch(
    featureId = "show_all_emoji",
    name = "Show All Emoji",
    description = "Keep emoji that the system font can't draw in the emoji panel. They usually appear as empty boxes.\n" +
        "Giữ lại trong bảng emoji những emoji mà phông chữ hệ thống không hiển thị được. Chúng thường hiện thành ô trống.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardShowAllEmojiFeatureMarkerPatch,
        gboardShowAllEmojiBytecodePatch,
    )
}

@Suppress("unused")
val gboardKeypressHapticsPatch = gboardPublicResourcePatch(
    featureId = "keypress_haptics",
    name = "Keypress Vibration Intensity Control",
    description = "Control keypress vibration intensity instead of duration.\n" +
        "Điều chỉnh cường độ rung khi nhấn phím thay vì thời lượng.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesSettingsPatch,
        dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.gboardKeypressHapticsFeatureMarkerPatch,
        dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.gboardKeypressHapticsFlagValuePatch)
}

private fun gboardPublicResourcePatch(
    featureId: String,
    name: String,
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
    description = "Enable slide-up and slide-down input on the Zhuyin keyboard.\n" +
        "Bật nhập bằng cách vuốt lên và vuốt xuống trên bàn phím Zhuyin.",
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
    name = "English QWERTY Up-Flick Uppercase",
    description = "Flick up on the English QWERTY keyboard to toggle uppercase and lowercase.\n" +
        "Vuốt lên trên bàn phím QWERTY tiếng Anh để đổi giữa chữ hoa và chữ thường.",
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
    description = "Hide accented Latin letter variants in long-press popups while keeping symbols and editing shortcuts.\n" +
        "Ẩn các chữ Latinh có dấu khi nhấn giữ phím, vẫn giữ ký hiệu và lối tắt chỉnh sửa.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardHideLongPressAccentsFeatureMarkerPatch,
        gboardHideLongPressAccentsSoftKeyPatch,
    )
}

@Suppress("unused")
val gboardLongPressQuickActionsPatch = gboardPublicResourcePatch(
    featureId = "long_press_editing_shortcuts",
    name = "Long-Press Editing Shortcuts",
    description = "Add Select all, Undo, Copy, Cut, Paste, and Redo long-press shortcuts to English QWERTY and Zhuyin.\n" +
        "Thêm lối tắt nhấn giữ Chọn tất cả, Hoàn tác, Sao chép, Cắt, Dán và Làm lại cho bàn phím QWERTY tiếng Anh và Zhuyin.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardLongPressQuickActionsFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardSpacebarLogoPatch = gboardPublicResourcePatch(
    featureId = "g_logo_on_spacebar",
    name = "G Logo on Spacebar",
    description = "Choose a built-in or imported spacebar image, its colors and size, and hide the language label.\n" +
        "Chọn hình có sẵn hoặc nhập hình cho phím cách, chỉnh màu và kích thước, ẩn tên ngôn ngữ.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSpacebarLogoFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardManualIncognitoModePatch = gboardPublicResourcePatch(
    featureId = "incognito_mode_toggle",
    name = "Incognito Mode Toggle",
    description = "Add an Incognito toggle to the Access Point toolbar and configure clipboard and voice typing availability while Incognito mode is active.\n" +
        "Thêm nút bật/tắt chế độ ẩn danh vào thanh công cụ Access Point, chọn có cho dùng bảng nhớ tạm và nhập bằng giọng nói khi ẩn danh hay không.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardManualIncognitoFeatureMarkerPatch,
        gboardManualIncognitoLifecyclePatch,
        gboardManualIncognitoPolicyPatch,
        gboardAccessPointContributionsPatch,
    )
}

@Suppress("unused")
val gboardEditingAccessPointsPatch = gboardPublicResourcePatch(
    featureId = "editing_access_points",
    name = "Toolbar Editing Buttons",
    description = "Add editing and cursor buttons such as Select All, Copy, Cut, Paste, Forward Delete, Home/End, Tab, and arrows to the menu.\n" +
        "Thêm vào menu các nút chỉnh sửa và con trỏ như Chọn tất cả, Sao chép, Cắt, Dán, Xóa phía trước, Home/End, Tab và mũi tên.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardEditingAccessPointsFeatureMarkerPatch,
        gboardEditingAccessPointsLifecyclePatch,
        gboardAccessPointContributionsPatch,
    )
}

@Suppress("unused")
val gboardFloatingWebSearchPatch = gboardPublicResourcePatch(
    featureId = "floating_web_search",
    name = "Floating Web Search",
    description = "Open a floating web page directly from Gboard to quickly search for the information you need.\n" +
        "Mở trang web nổi ngay từ Gboard để tìm nhanh thông tin bạn cần.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardFloatingWebSearchFeatureMarkerPatch,
        gboardFloatingWebSearchManifestPatch,
        gboardAccessPointContributionsPatch,
    )
}

@Suppress("unused")
val gboardSimpleCalculatorPatch = gboardPublicResourcePatch(
    featureId = "simple_calculator",
    name = "Simple Calculator",
    description = "Type an expression and show a scrollable equation plus its answer in Gboard's suggestion row.\n" +
        "Gõ phép tính để hiện biểu thức cuộn được và kết quả trên hàng gợi ý của Gboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCalculatorFeatureMarkerPatch,
        gboardCalculatorLifecyclePatch,
    )
}

@Suppress("unused")
val gboardSwipeDismissPatch = gboardPublicResourcePatch(
    featureId = "swipe_down_to_dismiss_keyboard",
    name = "Swipe Down to Dismiss Keyboard",
    description = "Swipe down from the suggestions or toolbar to close the keyboard.\n" +
        "Vuốt xuống từ thanh gợi ý hoặc thanh công cụ để đóng bàn phím.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSwipeDismissFeatureMarkerPatch,
        gboardSwipeDismissBytecodePatch,
    )
}

@Suppress("unused")
val gboardShiftDeletePatch = gboardPublicResourcePatch(
    featureId = "shift_backspace_forward_delete",
    name = "Shift + Backspace Forward Delete",
    description = "Hold Shift and press Backspace to delete the character after the cursor, like the Delete key on a computer keyboard.\n" +
        "Giữ Shift rồi nhấn Backspace để xóa ký tự sau con trỏ, giống phím Delete trên bàn phím máy tính.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardShiftDeleteFeatureMarkerPatch,
        gboardShiftDeleteBytecodePatch,
    )
}

@Suppress("unused")
val gboardVietnameseToneStylePatch = gboardPublicResourcePatch(
    featureId = "vietnamese_tone_style",
    name = "Vietnamese Tone Style",
    description = "Choose where Vietnamese tone marks go in oa, oe and uy: old style hòa or new style hoà.\n" +
        "Chọn vị trí đặt dấu thanh trong oa, oe và uy: kiểu cũ hòa hoặc kiểu mới hoà.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVietnameseToneFeatureMarkerPatch,
        gboardVietnameseToneBytecodePatch,
    )
}

@Suppress("unused")
val gboardTextExpanderPatch = gboardPublicResourcePatch(
    featureId = "text_expander",
    name = "Text Expander",
    description = "Type a shortcut and press Space to insert longer text.\n" +
        "Gõ từ viết tắt rồi nhấn phím cách để chèn đoạn văn bản dài hơn.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTextExpanderFeatureMarkerPatch,
        gboardTextExpanderBytecodePatch,
        gboardTypingSuggestionsLifecyclePatch,
    )
}

@Suppress("unused")
val gboardAppLanguagePatch = gboardPublicResourcePatch(
    featureId = "app_language",
    name = "Per-App Language",
    description = "Switches back to the keyboard language you last used in each app.\n" +
        "Chuyển lại ngôn ngữ bàn phím bạn dùng lần cuối trong từng ứng dụng.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAppLanguageFeatureMarkerPatch,
        gboardTypingSuggestionsLifecyclePatch,
    )
}

@Suppress("unused")
val gboardAppSuggestionsPatch = gboardPublicResourcePatch(
    featureId = "app_suggestions",
    name = "Per-App Suggestions Off",
    description = "Turns off suggestions and autocorrect in the apps you pick.\n" +
        "Tắt gợi ý và tự động sửa trong các ứng dụng bạn chọn.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAppSuggestionsFeatureMarkerPatch,
        gboardAppSuggestionsBytecodePatch,
    )
}

@Suppress("unused")
val gboardAppCorrectionPatch = gboardPublicResourcePatch(
    featureId = "app_correction",
    name = "Per-App Correction Off",
    description = "Turns off autocorrect in the apps you pick and keeps suggestions.\n" +
        "Tắt tự động sửa trong các ứng dụng bạn chọn, vẫn giữ gợi ý.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAppCorrectionFeatureMarkerPatch,
        gboardAppCorrectionBytecodePatch,
    )
}

@Suppress("unused")
val gboardSuggestionSlotsPatch = gboardPublicResourcePatch(
    featureId = "suggestion_slots",
    name = "Suggestion Strip Slots",
    description = "Shows up to 5 words in the suggestion strip instead of 3.\n" +
        "Hiện tối đa 5 từ trên thanh gợi ý thay vì 3.",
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
val gboardSpaceSwipeLanguagePatch = gboardPublicResourcePatch(
    featureId = "space_swipe_language",
    name = "Swipe Space to Switch Language",
    description = "Swipe left or right on the space bar to switch keyboard language instead of moving the cursor.\n" +
        "Vuốt trái hoặc phải trên phím cách để chuyển ngôn ngữ bàn phím thay vì di chuyển con trỏ.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSpaceSwipeLanguageFeatureMarkerPatch,
        gboardSpaceSwipeLanguageBytecodePatch,
    )
}

@Suppress("unused")
val gboardAdvancedVoiceTypingPatch = gboardPublicResourcePatch(
    featureId = "advanced_voice_typing",
    name = "Advanced Voice Typing",
    description = "Enable Advanced Voice Typing with automatic punctuation, and separately enable automatic punctuation for Traditional Chinese voice typing, which does not support Advanced Voice Typing.\n" +
        "Bật nhập bằng giọng nói nâng cao có tự động thêm dấu câu, đồng thời bật riêng dấu câu tự động cho tiếng Trung phồn thể (ngôn ngữ chưa được tính năng này hỗ trợ).",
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
    description = "Enable Voice typing -> Use Bluetooth microphone.\n" +
        "Bật Nhập bằng giọng nói -> Dùng micrô Bluetooth.",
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
val gboardCursorTrackpadPatch = gboardPublicResourcePatch(
    featureId = "enable_cursor_trackpad_mode",
    name = "Enable cursor trackpad mode",
    description = "Long-press the space bar to use cursor trackpad and lock modes.\n" +
        "Nhấn giữ phím cách để dùng chế độ bàn di chuột và chế độ khóa.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCursorTrackpadFeatureMarkerPatch,
        gboardCursorTrackpadFlagValuePatch,
    )
}

@Suppress("unused")
val gboardSplitKeyboardPatch = gboardPublicResourcePatch(
    featureId = "enable_split_keyboard",
    name = "Enable split keyboard",
    description = "Enable the split keyboard layout.\n" +
        "Bật bố cục bàn phím tách đôi.",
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
    description = "Enable accessibility layout.\n" +
        "Bật bố cục hỗ trợ tiếp cận.",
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
val gboardRoundedKeyboardPanelPatch = gboardPublicResourcePatch(
    featureId = "rounded_keyboard_panel",
    name = "Rounded Keyboard Panel",
    description = "Customize which corners of the keyboard panel are rounded, and set the top and bottom radii separately.\n" +
        "Chọn góc nào của bàn phím được bo tròn, đặt riêng bán kính phía trên và phía dưới.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardRoundedKeyboardFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardFrostedGlassPatch = gboardPublicResourcePatch(
    featureId = "frosted_glass",
    name = "Frosted Glass",
    description = "Add live background blur and custom-theme opacity to the keyboard.\n" +
        "Thêm hiệu ứng làm mờ nền trực tiếp và độ trong suốt của chủ đề tùy chỉnh cho bàn phím.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardFrostedGlassFeatureMarkerPatch,
        gboardFrostedGlassLifecyclePatch,
    )
}

@Suppress("unused")
val gboardAccessPointCountPatch = gboardPublicResourcePatch(
    featureId = "access_point_count",
    name = "Top Toolbar Item Count",
    description = "Customize the Gboard top toolbar item count.\n" +
        "Tùy chỉnh số mục trên thanh công cụ trên cùng của Gboard.",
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
    description = "Show a dismiss button in the proactive suggestions bar.\n" +
        "Hiện nút đóng trên thanh gợi ý chủ động.",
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
val gboardCustomThemePatch = gboardPublicResourcePatch(
    featureId = "custom_theme",
    name = "Custom Theme",
    description = "Import custom ZIP themes and beautiful themes from the official Rboard repository.\n" +
        "Nhập chủ đề ZIP tùy chỉnh và các chủ đề đẹp từ kho Rboard chính thức.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCustomThemeFeatureMarkerPatch,
        gboardCustomThemeAssetsPatch,
        gboardCustomThemeManifestPatch,
        gboardCustomThemeOfficialImportPatch,
    )
}

@Suppress("unused")
val gboardZhuyinQuickTraditionalSimplifiedTogglePatch = gboardPublicResourcePatch(
    featureId = "zhuyin_quick_traditional_simplified_toggle",
    name = "Zhuyin Quick Traditional/Simplified Toggle",
    description = "Swipe up on Zhuyin ㄥ to quickly toggle Traditional and Simplified Chinese.\n" +
        "Vuốt lên trên phím ㄥ của bàn phím Zhuyin để chuyển nhanh giữa chữ Trung phồn thể và giản thể.",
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
    description = "Open a toolbar panel with custom symbol groups, favorites, and recently used symbols.\n" +
        "Mở bảng ký hiệu từ thanh công cụ, có nhóm riêng, mục yêu thích và ký hiệu dùng gần đây.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCustomSymbolsFeatureMarkerPatch,
        gboardTopRowPanelLifecyclePatch,
        gboardAccessPointContributionsPatch,
    )
}

@Suppress("unused")
val gboardCustomTopRowSwipePatch = gboardPublicResourcePatch(
    featureId = "swipeable_custom_top_row",
    name = "Snippets & Scripts",
    description = "Insert saved text snippets or run JavaScript scripts from the toolbar floating panel.\n" +
        "Chèn đoạn văn bản đã lưu hoặc chạy tập lệnh JavaScript từ bảng nổi trên thanh công cụ.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTopRowSwipeFeatureMarkerPatch,
        gboardTopRowPanelLifecyclePatch,
        gboardAccessPointContributionsPatch,
    )
}

@Suppress("unused")
val gboardSecondToolbarRowPatch = gboardPublicResourcePatch(
    featureId = "second_toolbar_row",
    name = "Second Toolbar Row",
    description = "Keep a persistent second row of Gboard toolbar buttons visible even while typing.\n" +
        "Giữ hàng nút công cụ thứ hai của Gboard luôn hiển thị, kể cả khi đang gõ.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSecondToolbarFeatureMarkerPatch,
        gboardSecondToolbarLifecyclePatch,
        gboardAccessPointContributionsPatch,
    )
}

@Suppress("unused")
val gboardDeveloperOptionsPatch = gboardPublicResourcePatch(
    featureId = "developer_options",
    name = "Developer options",
    description = "Enable Developer options and the Flag Editor, allowing you to modify flag values.\n" +
        "Bật Tùy chọn cho nhà phát triển và Trình chỉnh sửa flag để tự thay đổi giá trị flag.",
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
    description = "Export or restore Patches settings and Gboard personal data, and back up, compare, or restore the Gboard PB/XML flag store.\n" +
        "Xuất hoặc khôi phục cài đặt Patches và dữ liệu cá nhân của Gboard; sao lưu, so sánh hoặc khôi phục kho flag PB/XML của Gboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardBackupRestoreFeatureMarkerPatch,
        gboardBackupRestoreManifestPatch,
    )
}

@Suppress("unused")
val gboardCustomStickersPatch = gboardPublicResourcePatch(
    featureId = "custom_stickers",
    name = "Custom Stickers",
    description = "Create your own sticker packs and use them in Gboard's Stickers tab.\n" +
        "Tạo các gói sticker riêng và dùng trong thẻ Sticker của Gboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCustomStickersFeatureMarkerPatch,
        gboardCustomStickersPackListPatch,
        gboardCustomStickersPanelPatch,
        gboardTypingSuggestionsLifecyclePatch,
    )
}

@Suppress("unused")
val gboardSymbolsFooterOrderPatch = gboardPublicResourcePatch(
    featureId = "emojis_stickers_gifs_tab_order",
    name = "Emojis, stickers & GIFs Tab Order",
    description = "Customize the bottom tab order in Gboard's Emojis, stickers & GIFs panel with drag-and-drop reordering.\n" +
        "Kéo thả để sắp xếp các thẻ dưới cùng trong bảng Emojis, stickers & GIFs của Gboard.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSymbolFooterOrderFeatureMarkerPatch,
        gboardSymbolFooterOrderBytecodePatch
    )
}

@Suppress("unused")
val gboardClipboardEnhancementsPatch = gboardPublicResourcePatch(
    featureId = "clipboard_enhancements",
    name = "Clipboard Enhancements",
    description = "Enhance clipboard retention time, item count limit, preview lines, countdown/creation time labels, order index, and column count, and remove tracking parameters from copied links.\n" +
        "Nâng cấp bảng nhớ tạm: thời gian lưu, số mục tối đa, số dòng xem trước, nhãn đếm ngược/thời gian tạo, số thứ tự và số cột; xóa tham số theo dõi khỏi liên kết đã sao chép.",
    default = true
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
        gboardClipboardSelectAllPatch,
        gboardClipboardUrlCleanerPatch,
    )
}

@Suppress("unused")
val gboardClipboardContentLimitPatch = gboardPublicResourcePatch(
    featureId = "clipboard_custom_character_limit",
    name = "Clipboard Custom Character Limit",
    description = "Customize the maximum character count for each text clipboard item.\n" +
        "Tùy chỉnh số ký tự tối đa của mỗi mục văn bản trong bảng nhớ tạm.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardClipboardContentLimitFeatureMarkerPatch,
        gboardClipboardContentLimitFlagValuePatch
    )
}

@Suppress("unused")
val gboardWebClipboardPatch = gboardPublicResourcePatch(
    featureId = "web_clipboard",
    name = "Web Clipboard",
    description = "Add the phone-hosted Web Clipboard with browser sync, pairing, and a Quick Settings Tile.\n" +
        "Thêm Web Clipboard chạy ngay trên điện thoại, có đồng bộ với trình duyệt, ghép nối và ô Cài đặt nhanh.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardWebClipboardFeatureMarkerPatch,
        gboardWebClipboardManifestPatch,
        gboardWebClipboardAssetsPatch,
        gboardWebClipboardCapturePatch
    )
}

@Suppress("unused")
val gboardLanFtpServerPatch = gboardPublicResourcePatch(
    featureId = "lan_ftp_server",
    name = "FTP Server",
    description = "Add a LAN FTP server with file browsing, transfers, and download resume.\n" +
        "Thêm máy chủ FTP trong mạng LAN, hỗ trợ duyệt, truyền tệp và tiếp tục tải xuống.",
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
    description = "Enable Inline Autofill Suggestions\n" +
        "Bật gợi ý tự động điền ngay trên bàn phím",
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
    description = "Enable Text correction > Grammar check.\n" +
        "Bật Sửa văn bản > Kiểm tra ngữ pháp.",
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
    description = "Enable Text correction > Smart Compose.\n" +
        "Bật Sửa văn bản > Smart Compose.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        gboardInlineSuggestionsFlagValuePatch,
        gboardInlineSuggestionsFeatureMarkerPatch
    )
}

@Suppress("unused")
val gboardKeyShapeSelectionFlagPatch = gboardPublicResourcePatch(
    featureId = "key_shape_selection",
    name = "Key Shape Selection",
    description = "Enable Key shape in Theme details.\n" +
        "Bật mục Hình dạng phím trong Chi tiết chủ đề.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesExtensionCarrierPatch,
        gboardKeyShapeSelectionFlagValuePatch,
        gboardKeyShapeSelectionFeatureMarkerPatch
    )
}

@Suppress("unused")
val gboardAiWritingToolsPatch = gboardPublicResourcePatch(
    featureId = "ai_writing_tools",
    name = "AI Writing Tools",
    description = "Enable AI writing tools with support for all languages.\n" +
        "Bật công cụ viết bằng AI, hỗ trợ mọi ngôn ngữ.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAiWritingToolsFeatureMarkerPatch,
        gboardAiWritingToolsFlagValuePatch,
    )
}

@Suppress("unused")
val gboardOcrScanTextPatch = gboardPublicResourcePatch(
    featureId = "enable_ocr_scan_text",
    name = "Enable OCR / Scan Text",
    description = "Enable the OCR / Scan Text feature with Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.\n" +
        "Bật tính năng OCR / Quét văn bản, nhận dạng chữ Latinh, Trung, Nhật, Hàn và Devanagari.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardOcrFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardSettingsHomepagePatch = gboardPublicResourcePatch(
    featureId = "settings_homepage_override",
    name = "Settings Homepage Override",
    description = "Allow switching between the new and legacy Gboard settings pages.\n" +
        "Cho phép chuyển giữa trang cài đặt Gboard mới và cũ.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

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
    description = "Add an independent English globe key ignore interval override for post-typing language-switch delay.\n" +
        "Thêm tùy chỉnh riêng về thời gian bỏ qua phím quả cầu trên bàn phím tiếng Anh, để đặt độ trễ chuyển ngôn ngữ sau khi gõ.",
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
    description = "Adjust Zhuyin keyboard bottom-row key sizes.\n" +
        "Điều chỉnh kích thước phím ở hàng dưới cùng của bàn phím Zhuyin.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardZhuyinBottomRowWeightFeatureMarkerPatch,
        gboardZhuyinBottomRowWeightSoftKeyPatch
    )
}

@Suppress("unused")
val gboardPackageRenamePatch = gboardPublicResourcePatch(
    featureId = "package_rename",
    name = "Package Rename",
    description = "Rename the package to a configurable name (default dev.jason.com...latin) and allow a custom app name so it can be installed alongside the official Gboard.\n" +
        "Đổi tên gói thành giá trị tùy chỉnh (mặc định dev.jason.com...latin) và cho phép đặt tên ứng dụng riêng để cài song song với Gboard chính thức.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    val appDisplayName = stringOption(
        key = "app_display_name",
        default = "GboardHavaem",
        values = linkedMapOf(
            "Gboard" to "Gboard",
            "Gboard Dev" to "Gboard Dev",
            "Gboard Patches" to "Gboard Patches",
            "Gboard Mod" to "Gboard Mod",
            "GboardHavaem" to "GboardHavaem",
        ),
        title = "App name / Tên ứng dụng",
        description = "",
        required = true,
    ) { value ->
        isValidGboardAppDisplayName(value)
    }

    val packageName = stringOption(
        key = "package_name",
        default = GBOARD_DEFAULT_PATCHED_PACKAGE_NAME,
        values = linkedMapOf(
            GBOARD_DEFAULT_PATCHED_PACKAGE_NAME to GBOARD_DEFAULT_PATCHED_PACKAGE_NAME,
            GBOARD_PACKAGE_NAME to GBOARD_PACKAGE_NAME,
        ),
        title = "Package name / Tên gói",
        description = "Must be a valid Android package name. Choosing the official package com.google.android.inputmethod.latin changes only the app name and keeps the package, so it cannot be installed alongside the official Gboard. Packages renamed by other tools are not supported.\n" +
            "Phải là tên gói Android hợp lệ. Nếu chọn gói chính thức com.google.android.inputmethod.latin thì chỉ đổi tên ứng dụng, giữ nguyên tên gói, nên không thể cài song song với Gboard chính thức. Không hỗ trợ gói đã bị công cụ khác đổi tên.",
        required = true,
    ) { value ->
        isValidGboardPackageName(value)
    }

    dependsOn(
        gboardPackageRenameResourcePatch { checkNotNull(packageName.value) }
    )

    finalize {
        applyGboardApplicationDisplayName(displayName = checkNotNull(appDisplayName.value))
    }
}

@Suppress("unused")
val gboardSignatureBypassPatch = gboardPublicResourcePatch(
    featureId = "add_gboard_signature_bypass",
    name = "Add Gboard Signature Bypass",
    description = "Bypass Gboard signature whitelist checks and force them to pass.\n" +
        "Bỏ qua bước kiểm tra chữ ký của Gboard và luôn cho kết quả hợp lệ.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)
}

object GboardPublishedPatchCatalog {
    val morpheRegistrations: Set<Patch> = linkedSetOf(
        gboardZhuyinSlideInputPatch,
        gboardEnglishQwertySlideUppercaseTogglePatch,
        gboardHideLongPressAccentsPatch,
        gboardLongPressQuickActionsPatch,
        gboardSpacebarLogoPatch,
        gboardManualIncognitoModePatch,
        gboardFloatingWebSearchPatch,
        gboardEditingAccessPointsPatch,
        gboardSimpleCalculatorPatch,
        gboardSwipeDismissPatch,
        gboardShiftDeletePatch,
        gboardTextExpanderPatch,
        gboardVietnameseToneStylePatch,
        gboardAppLanguagePatch,
        gboardAppSuggestionsPatch,
        gboardAppCorrectionPatch,
        gboardSuggestionSlotsPatch,
        gboardSpaceSwipeLanguagePatch,
        gboardAdvancedVoiceTypingPatch,
        gboardBluetoothMicrophonePatch,
        gboardCursorTrackpadPatch,
        gboardSplitKeyboardPatch,
        gboardAccessibilityLayoutPatch,
        gboardRoundedKeyboardPanelPatch,
        gboardFrostedGlassPatch,
        gboardAccessPointCountPatch,
        gboardCloseProactiveSuggestionsPatch,
        gboardCustomThemePatch,
        gboardZhuyinQuickTraditionalSimplifiedTogglePatch,
        gboardCustomSymbolsPatch,
        gboardCustomTopRowSwipePatch,
        gboardSecondToolbarRowPatch,
        gboardBackupRestorePatch,
        gboardDeveloperOptionsPatch,
        gboardSymbolsFooterOrderPatch,
        gboardCustomStickersPatch,
        gboardClipboardEnhancementsPatch,
        gboardClipboardContentLimitPatch,
        gboardWebClipboardPatch,
        gboardLanFtpServerPatch,
        gboardDeviceIntelligencePatch,
        gboardGrammarCheckerFlagPatch,
        gboardInlineSuggestionsFlagPatch,
        gboardKeyShapeSelectionFlagPatch,
        gboardEmojiKitchenBrowsePatch,
        gboardShowAllEmojiPatch,
        gboardAiWritingToolsPatch,
        gboardLanguageModelVersionsPatch,
        gboardKeypressHapticsPatch,
        gboardOcrScanTextPatch,
        gboardSettingsHomepagePatch,
        gboardLatinGlobeKeyIgnoreIntervalPatch,
        gboardZhuyinBottomRowWeightPatch,
        gboardPackageRenamePatch,
        gboardSignatureBypassPatch,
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
