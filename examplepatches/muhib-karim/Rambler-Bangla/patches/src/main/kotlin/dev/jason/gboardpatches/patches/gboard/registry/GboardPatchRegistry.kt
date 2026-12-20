package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.*
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import dev.jason.gboardpatches.patches.gboard.features.about.gboardAboutPageResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.accessibilitylayout.*
import dev.jason.gboardpatches.patches.gboard.features.accesspointcount.*
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.*
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardCustomSymbolsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.*
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.*
import dev.jason.gboardpatches.patches.gboard.features.calculator.*
import dev.jason.gboardpatches.patches.gboard.features.clipboard.*
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.*
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.*
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.*
import dev.jason.gboardpatches.patches.gboard.features.customtheme.*
import dev.jason.gboardpatches.patches.gboard.features.developeroptions.gboardDeveloperOptionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.editingaccesspoints.*
import dev.jason.gboardpatches.patches.gboard.features.emojibar.*
import dev.jason.gboardpatches.patches.gboard.features.emojisize.*
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishUppercaseToggleFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.*
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.*
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.*
import dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.*
import dev.jason.gboardpatches.patches.gboard.features.lanftp.*
import dev.jason.gboardpatches.patches.gboard.features.languagemodels.*
import dev.jason.gboardpatches.patches.gboard.features.latinglobe.*
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.*
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.*
import dev.jason.gboardpatches.patches.gboard.features.quickinsert.*
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.*
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.*
import dev.jason.gboardpatches.patches.gboard.features.shiftdelete.*
import dev.jason.gboardpatches.patches.gboard.features.signaturebypass.gboardSignatureBypassBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.*
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.*
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.*
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowSwipeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.webclipboard.*
import dev.jason.gboardpatches.patches.gboard.features.websearch.*
import dev.jason.gboardpatches.patches.gboard.features.writingtools.*
import dev.jason.gboardpatches.patches.gboard.features.zhuyinbottomrow.*
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributions1803Patch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_DEFAULT_PATCHED_PACKAGE_NAME
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PACKAGE_NAME

@Suppress("unused") val gboardLanguageModelVersionsPatch = gboardPublicResourcePatch(featureId = "language_model_versions", name = "Dictionaries & Predictions",
    description = "可選擇字典、預測及輸入修正的資源版本\nChoose resource versions for dictionaries, predictions, and input correction.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardLanguageModelFeatureMarkerPatch, gboardLanguageModelResourcesPatch) }
@Suppress("unused") val gboardKeypressHapticsPatch = gboardPublicResourcePatch(featureId = "keypress_haptics", name = "Keypress Vibration Intensity Control",
    description = "將按鍵震動由持續時間改為力度控制。\nControl keypress vibration intensity instead of duration.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardKeypressHapticsFeatureMarkerPatch, gboardKeypressHapticsFlagValuePatch) }

private fun gboardPublicResourcePatch(
    featureId: String, name: String, description: String, default: Boolean, block: ResourcePatchBuilder.() -> Unit,
) = GboardTargetAdmission.admittedContributions(featureId).let { admitted ->
    resourcePatch(name = name.takeIf { admitted.isNotEmpty() }, description = description, default = default) {
        if (admitted.isNotEmpty()) { block(); GboardContributionWiring.wireAdmitted(featureId, admitted, this) }
    }
}
@Suppress("unused") val gboardZhuyinSlideInputPatch = gboardPublicResourcePatch(featureId = "zhuyin_slide_input", name = "Zhuyin Slide Input",
    description = "注音鍵盤支持上下滑輸入\nEnable slide-up and slide-down input on the Zhuyin keyboard.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardAboutPageResourcePatch, gboardPatchesExtensionCarrierPatch) }
@Suppress("unused") val gboardEnglishQwertySlideUppercaseTogglePatch = gboardPublicResourcePatch(featureId = "english_qwerty_up_flick_uppercase", name = "English QWERTY Up-Flick Uppercase",
    description = "英文 QWERTY 鍵盤上滑大小寫\nFlick up on the English QWERTY keyboard to toggle uppercase and lowercase.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardAboutPageResourcePatch, gboardPatchesSettingsPatch, gboardEnglishUppercaseToggleFeatureMarkerPatch) }
@Suppress("unused") val gboardHideLongPressAccentsPatch = gboardPublicResourcePatch(featureId = "hide_long_press_accents", name = "Hide Long-Press Accents",
    description = "在拉丁字母長按彈窗中隱藏重音字母，保留符號與長按編輯快捷鍵\nHide accented Latin letter variants in long-press popups while keeping symbols and editing shortcuts.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardHideLongPressAccentsFeatureMarkerPatch, gboardHideLongPressAccentsSoftKeyPatch) }
@Suppress("unused") val gboardLongPressQuickActionsPatch = gboardPublicResourcePatch(featureId = "long_press_editing_shortcuts", name = "Long-Press Editing Shortcuts",
    description = "在英文 QWERTY 與注音鍵盤加入全選、復原、複製、剪下、貼上與重做長按快捷鍵\nAdd Select all, Undo, Copy, Cut, Paste, and Redo long-press shortcuts to English QWERTY and Zhuyin.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardLongPressQuickActionsFeatureMarkerPatch) }
@Suppress("unused") val gboardSpacebarLogoPatch = gboardPublicResourcePatch(featureId = "g_logo_on_spacebar", name = "G Logo on Spacebar",
    description = "自訂空白鍵圖示、圖片、顏色及大小，並隱藏語言名稱\nChoose a built-in or imported spacebar image, its colors and size, and hide the language label.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardSpacebarLogoFeatureMarkerPatch) }
@Suppress("unused") val gboardManualIncognitoModePatch = gboardPublicResourcePatch(featureId = "incognito_mode_toggle", name = "Incognito Mode Toggle",
    description = "在 Access Point 工具列新增無痕模式切換按鈕，並可設定無痕模式下是否啟用剪貼簿與語音輸入\nAdd an Incognito toggle to the Access Point toolbar and configure clipboard and voice typing availability while Incognito mode is active.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardManualIncognitoFeatureMarkerPatch, gboardManualIncognitoLifecyclePatch, gboardManualIncognitoPolicyPatch, gboardAccessPointContributions1803Patch) }
@Suppress("unused") val gboardEditingAccessPointsPatch = gboardPublicResourcePatch(featureId = "editing_access_points", name = "Toolbar Editing Buttons",
    description = "將全選、複製、剪下、貼上、向前刪除、行首／行尾、Tab 與方向鍵等按鈕加入選單。\nAdd editing and cursor buttons such as Select All, Copy, Cut, Paste, Forward Delete, Home/End, Tab, and arrows to the menu.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardEditingAccessPointsFeatureMarkerPatch, gboardEditingAccessPointsLifecyclePatch, gboardAccessPointContributions1803Patch) }
@Suppress("unused") val gboardFloatingWebSearchPatch = gboardPublicResourcePatch(featureId = "floating_web_search", name = "Floating Web Search",
    description = "直接從 Gboard 開啟懸浮網頁，快速搜尋需要的資訊。\nOpen a floating web page directly from Gboard to quickly search for the information you need.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardFloatingWebSearchFeatureMarkerPatch, gboardFloatingWebSearchManifestPatch, gboardAccessPointContributions1803Patch) }
@Suppress("unused") val gboardSimpleCalculatorPatch = gboardPublicResourcePatch(featureId = "simple_calculator", name = "Simple Calculator",
    description = "直接輸入算式，在 Gboard 推薦列顯示可捲動算式與答案。\nType an expression and show a scrollable equation plus its answer in Gboard's suggestion row.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardCalculatorFeatureMarkerPatch, gboardCalculatorLifecyclePatch) }
@Suppress("unused") val gboardSwipeDismissPatch = gboardPublicResourcePatch(featureId = "swipe_down_to_dismiss_keyboard", name = "Swipe Down to Dismiss Keyboard",
    description = "從建議列或工具列向下滑動以關閉鍵盤。\nSwipe down from the suggestions or toolbar to close the keyboard.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardSwipeDismissFeatureMarkerPatch, gboardSwipeDismissBytecodePatch) }
@Suppress("unused") val gboardShiftDeletePatch = gboardPublicResourcePatch(featureId = "shift_backspace_forward_delete", name = "Shift + Backspace Forward Delete",
    description = "按住 Shift 再按退格鍵，會刪除游標右邊的字，作用等同電腦鍵盤的 Delete 鍵。\nHold Shift and press Backspace to delete the character after the cursor, like the Delete key on a computer keyboard.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardShiftDeleteFeatureMarkerPatch, gboardShiftDeleteBytecodePatch) }
@Suppress("unused") val gboardAdvancedVoiceTypingPatch = gboardPublicResourcePatch(featureId = "advanced_voice_typing", name = "Advanced Voice Typing",
    description = "啟用進階語音輸入（包含自動標點功能），並另外為不支援進階語音輸入的繁體中文語音啟用自動標點\nEnable Advanced Voice Typing with automatic punctuation, and separately enable automatic punctuation for Traditional Chinese voice typing, which does not support Advanced Voice Typing.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardAdvancedVoiceFeatureMarkerPatch) }
@Suppress("unused") val gboardBluetoothMicrophonePatch = gboardPublicResourcePatch(featureId = "use_bluetooth_microphone", name = "Use Bluetooth Microphone",
    description = "啟用 語音輸入 -> 使用藍芽麥克風\nEnable Voice typing -> Use Bluetooth microphone.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardBluetoothMicrophoneFeatureMarkerPatch, gboardBluetoothMicrophoneFlagValuePatch) }
@Suppress("unused") val gboardEmojiSizePatch = gboardPublicResourcePatch(featureId = "change_emoji_size", name = "Change emoji size",
    description = "變更表情符號大小\nChange emoji size.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardEmojiSizeFeatureMarkerPatch, gboardEmojiSizeFlagValuePatch) }
@Suppress("unused") val gboardCursorTrackpadPatch = gboardPublicResourcePatch(featureId = "enable_cursor_trackpad_mode", name = "Enable cursor trackpad mode",
    description = "長按空白鍵開啟游標觸控板與鎖定模式\nLong-press the space bar to use cursor trackpad and lock modes.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardCursorTrackpadFeatureMarkerPatch, gboardCursorTrackpadFlagValuePatch) }
@Suppress("unused") val gboardAccessPointsMenuStylePatch = gboardPublicResourcePatch(featureId = "access_points_menu_style", name = "Access Points menu style",
    description = "切換新版或舊版 Access Points 選單樣式\nSwitch between the new and legacy Access Points menu styles.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardAccessPointsMenuFeatureMarkerPatch, gboardAccessPointsMenuFlagValuePatch) }
@Suppress("unused") val gboardSplitKeyboardPatch = gboardPublicResourcePatch(featureId = "enable_split_keyboard", name = "Enable split keyboard",
    description = "啟用分離式鍵盤\nEnable the split keyboard layout.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardSplitKeyboardFeatureMarkerPatch, gboardSplitKeyboardAccessPointPatch, gboardSplitKeyboardModePatch) }
@Suppress("unused") val gboardAccessibilityLayoutPatch = gboardPublicResourcePatch(featureId = "enable_accessibility_layout", name = "Enable accessibility layout",
    description = "啟用無障礙鍵盤配置\nEnable accessibility layout.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardAccessibilityLayoutFeatureMarkerPatch, gboardAccessibilityLayoutFlagValuePatch) }
@Suppress("unused") val gboardRoundedKeyboardPanelPatch = gboardPublicResourcePatch(featureId = "rounded_keyboard_panel", name = "Rounded Keyboard Panel",
    description = "自訂鍵盤面板哪些角落呈現圓角，並分別設定上方與下方半徑。\nCustomize which corners of the keyboard panel are rounded, and set the top and bottom radii separately.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardRoundedKeyboardFeatureMarkerPatch) }
@Suppress("unused") val gboardFrostedGlassPatch = gboardPublicResourcePatch(featureId = "frosted_glass", name = "Frosted Glass",
    description = "為鍵盤加入即時背景模糊與自訂主題透明度。\nAdd live background blur and custom-theme opacity to the keyboard.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardFrostedGlassFeatureMarkerPatch, gboardFrostedGlassLifecyclePatch) }
@Suppress("unused") val gboardAccessPointCountPatch = gboardPublicResourcePatch(featureId = "access_point_count", name = "Top Toolbar Item Count",
    description = "自訂 Gboard 頂端工具列項目數量\nCustomize the Gboard top toolbar item count.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardAccessPointCountFeatureMarkerPatch, gboardAccessPointCountFlagValuePatch) }
@Suppress("unused") val gboardCloseProactiveSuggestionsPatch = gboardPublicResourcePatch(featureId = "close_proactive_suggestions", name = "Close Proactive Suggestions",
    description = "在主動建議列顯示關閉按鈕\nShow a dismiss button in the proactive suggestions bar.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardCloseProactiveSuggestionsFeatureMarkerPatch, gboardCloseProactiveSuggestionsFlagValuePatch) }
@Suppress("unused") val gboardCustomThemePatch = gboardPublicResourcePatch(featureId = "custom_theme", name = "Custom Theme",
    description = "支援匯入自訂 ZIP 主題，並支援從 Rboard 官方儲存庫匯入精美主題。\nImport custom ZIP themes and beautiful themes from the official Rboard repository.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardCustomThemeFeatureMarkerPatch, gboardCustomThemeAssetsPatch, gboardCustomThemeManifestPatch, gboardCustomThemeOfficialImportPatch, gboardCustomThemeDayNightPatch) }
@Suppress("unused") val gboardQuickInsertPatch = gboardPublicResourcePatch(featureId = "quick_insert", name = "Quick Insert",
    description = "啟用快速插入面板與工具列入口\nEnable the Quick Insert panel and toolbar access point.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardQuickInsertFeatureMarkerPatch, gboardQuickInsertFlagValuePatch) }
@Suppress("unused") val gboardZhuyinQuickTraditionalSimplifiedTogglePatch = gboardPublicResourcePatch(featureId = "zhuyin_quick_traditional_simplified_toggle", name = "Zhuyin Quick Traditional/Simplified Toggle",
    description = "注音 ㄥ 上滑快速切換繁簡\nSwipe up on Zhuyin ㄥ to quickly toggle Traditional and Simplified Chinese.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardZhuyinSlideInputPatch) }
@Suppress("unused") val gboardCustomSymbolsPatch = gboardPublicResourcePatch(featureId = "custom_symbols", name = "Custom Symbols",
    description = "新增獨立的特殊符號分頁，長按逗號->愛心\nAdd a dedicated custom symbols tab and replace the long-press comma entry with a heart shortcut.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardAboutPageResourcePatch, gboardCustomSymbolsFeatureMarkerPatch) }
@Suppress("unused") val gboardCustomTopRowSwipePatch = gboardPublicResourcePatch(featureId = "swipeable_custom_top_row", name = "Snippets & Scripts",
    description = "透過工具列懸浮面板輸入常用文字片段或執行 JavaScript 腳本\nInsert saved text snippets or run JavaScript scripts from the toolbar floating panel.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardTopRowSwipeFeatureMarkerPatch) }
@Suppress("unused") val gboardSecondToolbarRowPatch = gboardPublicResourcePatch(featureId = "second_toolbar_row", name = "Second Toolbar Row",
    description = "新增常駐的第二排 Gboard 工具列按鈕，打字出現候選字時也不會消失\nKeep a persistent second row of Gboard toolbar buttons visible even while typing.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardSecondToolbarFeatureMarkerPatch, gboardSecondToolbarLifecyclePatch, gboardAccessPointContributions1803Patch) }
@Suppress("unused") val gboardDeveloperOptionsPatch = gboardPublicResourcePatch(featureId = "developer_options", name = "Developer options",
    description = "啟用 開發人員選項 與 Flag 編輯器，你可以自己修改Flag的值\nEnable Developer options and the Flag Editor, allowing you to modify flag values.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardDeveloperOptionsFeatureMarkerPatch) }
@Suppress("unused") val gboardBackupRestorePatch = gboardPublicResourcePatch(featureId = "backup_restore", name = "Backup & Restore",
    description = "匯出或還原 Patches 設定與 Gboard 個人化資料，並備份、比較及還原 Gboard PB/XML flag store\nExport or restore Patches settings and Gboard personal data, and back up, compare, or restore the Gboard PB/XML flag store.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardBackupRestoreFeatureMarkerPatch, gboardBackupRestoreManifestPatch) }
@Suppress("unused") val gboardSymbolsFooterOrderPatch = gboardPublicResourcePatch(featureId = "emojis_stickers_gifs_tab_order", name = "Emojis, stickers & GIFs Tab Order",
    description = "自訂 Gboard「Emojis, stickers & GIFs」底部 tabs 的排序，支援拖曳調整\nCustomize the bottom tab order in Gboard's Emojis, stickers & GIFs panel with drag-and-drop reordering.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardSymbolFooterOrderFeatureMarkerPatch, gboardSymbolFooterOrderBytecodePatch) }
@Suppress("unused") val gboardClipboardEnhancementsPatch = gboardPublicResourcePatch(featureId = "clipboard_enhancements", name = "Clipboard Enhancements",
    description = "增強剪貼簿的保留時間、數量上限、預覽行數、倒數/建立時間、順序編號與欄數\nEnhance clipboard retention time, item count limit, preview lines, countdown/creation time labels, order index, and column count.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardAboutPageResourcePatch, gboardPatchesSettingsPatch, gboardClipboardFeatureMarkerPatch, gboardClipboardLoaderPatch, gboardClipboardPrunePatch, gboardClipboardColumnCountPatch, gboardClipboardAdapterTrimPatch, gboardClipboardItemBindPatch, gboardClipboardSelectAllPatch) }
@Suppress("unused") val gboardClipboardContentLimitPatch = gboardPublicResourcePatch(featureId = "clipboard_custom_character_limit", name = "Clipboard Custom Character Limit",
    description = "自訂每個文字剪貼簿項目的最大字元數\nCustomize the maximum character count for each text clipboard item.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardClipboardContentLimitFeatureMarkerPatch, gboardClipboardContentLimitFlagValuePatch) }
@Suppress("unused") val gboardWebClipboardPatch = gboardPublicResourcePatch(featureId = "web_clipboard", name = "Web Clipboard",
    description = "新增手機自架的 Web Clipboard，支援瀏覽器同步、配對碼與快速設定開關\nAdd the phone-hosted Web Clipboard with browser sync, pairing, and a Quick Settings Tile.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardWebClipboardFeatureMarkerPatch, gboardWebClipboardManifestPatch, gboardWebClipboardAssetsPatch, gboardWebClipboardCapturePatch) }
@Suppress("unused") val gboardLanFtpServerPatch = gboardPublicResourcePatch(featureId = "lan_ftp_server", name = "FTP Server",
    description = "新增區域網路 FTP 伺服器，支援檔案瀏覽、傳輸與下載續傳\nAdd a LAN FTP server with file browsing, transfers, and download resume.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardLanFtpFeatureMarkerPatch, gboardLanFtpManifestPatch) }
@Suppress("unused") val gboardDeviceIntelligencePatch = gboardPublicResourcePatch(featureId = "enable_inline_autofill_suggestions", name = "Enable Inline Autofill Suggestions",
    description = "啟用內嵌自動填入建議\nEnable Inline Autofill Suggestions", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch, gboardDeviceIntelligenceFlagValuePatch, gboardDeviceIntelligenceFeatureMarkerPatch) }
@Suppress("unused") val gboardGrammarCheckerFlagPatch = gboardPublicResourcePatch(featureId = "grammar_checker", name = "Grammar Checker",
    description = "啟用 修正和建議 > 文法檢查\nEnable Text correction > Grammar check.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch, gboardGrammarCheckerFlagValuePatch, gboardGrammarCheckerFeatureMarkerPatch) }
@Suppress("unused") val gboardInlineSuggestionsFlagPatch = gboardPublicResourcePatch(featureId = "inline_suggestions", name = "Inline Suggestions",
    description = "啟用 修正和建議 > 智慧撰寫\nEnable Text correction > Smart Compose.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch, gboardInlineSuggestionsFlagValuePatch, gboardInlineSuggestionsFeatureMarkerPatch) }
@Suppress("unused") val gboardKeyShapeSelectionFlagPatch = gboardPublicResourcePatch(featureId = "key_shape_selection", name = "Key Shape Selection",
    description = "啟用圓角按鍵，主題詳情 > 按鍵形狀\nEnable Key shape in Theme details.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch, gboardKeyShapeSelectionFlagValuePatch, gboardKeyShapeSelectionFeatureMarkerPatch) }
@Suppress("unused") val gboardAiWritingToolsPatch = gboardPublicResourcePatch(featureId = "ai_writing_tools", name = "AI Writing Tools",
    description = "啟用 AI 撰寫工具，支援所有語言\nEnable AI writing tools with support for all languages.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardAiWritingToolsFeatureMarkerPatch, gboardAiWritingToolsFlagValuePatch) }
@Suppress("unused") val gboardOcrScanTextPatch = gboardPublicResourcePatch(featureId = "enable_ocr_scan_text", name = "Enable OCR / Scan Text",
    description = "啟用 OCR / 掃描文字功能，支援 拉丁、中文、日文、韓文 與 天城文 辨識後端\nEnable the OCR / Scan Text feature with Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardOcrFeatureMarkerPatch) }
@Suppress("unused") val gboardSettingsHomepagePatch = gboardPublicResourcePatch(featureId = "settings_homepage_override", name = "Settings Homepage Override",
    description = "允許切換新版或舊版 Gboard 設定頁面，並將「說明與意見回饋」連到 GitHub Issues\nSwitch between the new and legacy Gboard settings pages, and open GitHub Issues from Help & feedback.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardSettingsHomepageFeatureMarkerPatch, gboardSettingsHomepageBytecodePatch, gboardHelpFeedbackBytecodePatch) }
@Suppress("unused") val gboardLatinGlobeKeyIgnoreIntervalPatch = gboardPublicResourcePatch(featureId = "latin_globe_key_ignore_interval", name = "Latin Globe Key Ignore Interval",
    description = "新增英文鍵盤地球鍵忽略時間覆寫，可獨立控制輸入後切語言延遲\nAdd an independent English globe key ignore interval override for post-typing language-switch delay.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardLatinGlobeKeyIgnoreIntervalFeatureMarkerPatch, gboardLatinGlobeKeyIgnoreIntervalBytecodePatch) }
@Suppress("unused") val gboardEmojiFastAccessRowPatch = gboardPublicResourcePatch(featureId = "emoji_fast_access_row_stability", name = "Stable Emoji Fast-Access Row",
    description = "切換語言時保留表情快速存取列避免整列重繪閃爍，並在表情設定加入「所有 App 都顯示表情列」開關\nKeep the emoji fast-access row mounted across language switches instead of re-animating it, and add a \"Show in all apps\" toggle in Emoji settings.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardEmojiFastAccessRowFeatureMarkerPatch, gboardEmojiFastAccessRowBytecodePatch, gboardEmojiFastAccessRowAllAppsPreferencesPatch, gboardEmojiFastAccessRowAllAppsBytecodePatch) }
@Suppress("unused") val gboardZhuyinBottomRowWeightPatch = gboardPublicResourcePatch(featureId = "zhuyin_bottom_row_key_sizes", name = "Zhuyin Bottom Row Key Sizes",
    description = "調整注音鍵盤底排按鍵大小\nAdjust Zhuyin keyboard bottom-row key sizes.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesSettingsPatch, gboardZhuyinBottomRowWeightFeatureMarkerPatch, gboardZhuyinBottomRowWeightSoftKeyPatch) }
@Suppress("unused")
val gboardPackageRenamePatch = gboardPublicResourcePatch(
    featureId = "package_rename", name = "Package Rename",
    description = "將套件名稱改成可自訂的值(預設 com.aidev2024.ramblerbangla)，並可自訂 App 名稱，以便共存安裝\nRename the package to a configurable name (default com.aidev2024.ramblerbangla) and allow a custom app name so it can be installed alongside the official Gboard.", default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    val appDisplayName = stringOption(
        key = "app_display_name", default = "Rambler Bangla", title = "App 名稱 / App name", description = "", required = true,
        values = linkedMapOf("Rambler Bangla" to "Rambler Bangla", "Gboard" to "Gboard", "Gboard Dev" to "Gboard Dev", "Gboard Patches" to "Gboard Patches", "Gboard Mod" to "Gboard Mod", "GboardWu" to "GboardWu"),
    ) { isValidGboardAppDisplayName(it) }
    val packageName = stringOption(
        key = "package_name", default = "com.aidev2024.ramblerbangla", title = "套件名稱 / Package name", required = true,
        values = linkedMapOf("com.aidev2024.ramblerbangla" to "com.aidev2024.ramblerbangla", GBOARD_DEFAULT_PATCHED_PACKAGE_NAME to GBOARD_DEFAULT_PATCHED_PACKAGE_NAME, GBOARD_PACKAGE_NAME to GBOARD_PACKAGE_NAME),
        description = "必須是有效的 Android 套件名稱。選官方套件名稱 com.google.android.inputmethod.latin 時只改 App 名稱、不改套件名稱，無法與官方 Gboard 共存安裝；其他工具改過的套件名稱不受支援。\nMust be a valid Android package name. Choosing the official package com.google.android.inputmethod.latin changes only the app name and keeps the package, so it cannot be installed alongside the official Gboard. Packages renamed by other tools are not supported.",
    ) { isValidGboardPackageName(it) }
    dependsOn(gboardPackageRenameResourcePatch { checkNotNull(packageName.value) })
    finalize { applyGboardApplicationDisplayName(displayName = checkNotNull(appDisplayName.value)) }
}
@Suppress("unused") val gboardSignatureBypassPatch = gboardPublicResourcePatch(featureId = "add_gboard_signature_bypass", name = "Add Gboard Signature Bypass",
    description = "攔截 Gboard 的簽章白名單檢查並強制通過\nBypass Gboard signature whitelist checks and force them to pass.", default = true,) { compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardSignatureBypassBytecodePatch) }

object GboardPublishedPatchCatalog {
    val morpheRegistrations: Set<Patch> = linkedSetOf(
        gboardZhuyinSlideInputPatch, gboardEnglishQwertySlideUppercaseTogglePatch, gboardHideLongPressAccentsPatch,
        gboardLongPressQuickActionsPatch, gboardSpacebarLogoPatch, gboardManualIncognitoModePatch,
        gboardFloatingWebSearchPatch, gboardEditingAccessPointsPatch, gboardSimpleCalculatorPatch,
        gboardSwipeDismissPatch, gboardShiftDeletePatch, gboardAdvancedVoiceTypingPatch,
        gboardBluetoothMicrophonePatch, gboardEmojiSizePatch, gboardCursorTrackpadPatch,
        gboardAccessPointsMenuStylePatch, gboardSplitKeyboardPatch, gboardAccessibilityLayoutPatch,
        gboardRoundedKeyboardPanelPatch, gboardFrostedGlassPatch, gboardAccessPointCountPatch,
        gboardCloseProactiveSuggestionsPatch, gboardCustomThemePatch, gboardQuickInsertPatch,
        gboardZhuyinQuickTraditionalSimplifiedTogglePatch, gboardCustomSymbolsPatch, gboardCustomTopRowSwipePatch,
        gboardSecondToolbarRowPatch, gboardBackupRestorePatch, gboardDeveloperOptionsPatch,
        gboardSymbolsFooterOrderPatch, gboardClipboardEnhancementsPatch, gboardClipboardContentLimitPatch,
        gboardWebClipboardPatch, gboardLanFtpServerPatch, gboardDeviceIntelligencePatch,
        gboardGrammarCheckerFlagPatch, gboardInlineSuggestionsFlagPatch, gboardKeyShapeSelectionFlagPatch,
        gboardAiWritingToolsPatch, gboardLanguageModelVersionsPatch, gboardKeypressHapticsPatch,
        gboardOcrScanTextPatch, gboardSettingsHomepagePatch, gboardLatinGlobeKeyIgnoreIntervalPatch,
        gboardEmojiFastAccessRowPatch, gboardZhuyinBottomRowWeightPatch, gboardPackageRenamePatch, gboardSignatureBypassPatch,
    ).filterTo(linkedSetOf()) { it.name != null }

    fun publishedInventory(version: String): String {
        val patches = morpheRegistrations.sortedBy { it.name }.map { p ->
            PublishedPatch(
                p.name!!, p.description, p.default, p.dependencies.mapNotNull { it.name }.sorted(),
                p.compatibility?.mapNotNull { it.publishedPackageVersions() }?.toMap(),
                p.options.values.map { o ->
                    PublishedPatch.Option(o.key, o.title, o.description, o.required, o.type.toString(), o.default, o.values)
                },
            )
        }
        val gson = GsonBuilder().serializeNulls().disableHtmlEscaping().setPrettyPrinting().create()
        val inventory = JsonObject().apply { addProperty("version", version); add("patches", gson.toJsonTree(patches)) }
        return gson.toJson(inventory) + "\n"
    }

    // Keeps the published package-to-versions shape that patcher 2.x no longer exposes:
    // stable targets win over experimental ones, and any version-less target means all versions.
    private fun Compatibility.publishedPackageVersions(): Pair<String, Set<String>?>? {
        val pkg = packageName ?: return null
        val listed = targets.filter { !it.isExperimental }.ifEmpty { targets }
        if (listed.isEmpty() || listed.any { it.version == null }) return pkg to null
        return pkg to listed.mapTo(linkedSetOf()) { it.version!! }
    }

    private class PublishedPatch(
        val name: String, val description: String?, val use: Boolean, val dependencies: List<String>,
        val compatiblePackages: Map<String, Set<String>?>?, val options: List<Option>,
    ) {
        class Option(val key: String, val title: String?, val description: String?, val required: Boolean, val type: String, val default: Any?, val values: Map<String, Any?>?)
    }
}
