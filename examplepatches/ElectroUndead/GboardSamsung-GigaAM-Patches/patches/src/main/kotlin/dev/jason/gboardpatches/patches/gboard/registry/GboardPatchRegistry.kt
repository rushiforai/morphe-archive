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
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardAdapterTrimPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardColumnCountPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardItemBindPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardLoaderPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardPrunePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.disablegifsstickers.gboardDisableGifsStickersFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions.gboardCloseProactiveSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.developeroptions.gboardDeveloperOptionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeAssetsPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.customtheme.gboardCustomThemeOfficialImportPatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardAmoledBlackFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.websearch.gboardFloatingWebSearchManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardDeviceIntelligenceFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardDeviceIntelligenceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardGrammarCheckerFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardGrammarCheckerFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardKeyShapeSelectionFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardKeyShapeSelectionFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.manualincognito.gboardManualIncognitoPolicyPatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.GboardPackageRenameTarget
import dev.jason.gboardpatches.patches.gboard.features.packagerename.applyGboardApplicationDisplayName
import dev.jason.gboardpatches.patches.gboard.features.packagerename.gboardPackageRenameResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.playstoreupdates.gboardDisablePlayStoreUpdatesResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.appicon.gboardCustomAppIconResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.isValidGboardAppDisplayName
import dev.jason.gboardpatches.patches.gboard.features.packagerename.isValidGboardTargetPackageName
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.liquidglass.gboardLiquidGlassFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.liquidglass.gboardLiquidGlassSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.liquidglass.gboardLiquidGlassPopupPatch
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.gboardSettingsHomepageBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.settingshomepage.gboardSettingsHomepageFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardAccessPointPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardModePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursormagnifier.gboardCursorMagnifierFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursormagnifier.gboardCursorAnchorInfoBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.shiftcase.gboardShiftCaseFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardCircleToSearchEnterFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.toprownumberhints.gboardTopRowNumberHintsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toprownumberhints.gboardTopRowNumberHintsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardWhatsAppEnterFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.textshortcuts.gboardTextShortcutsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardCustomSoundsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.keyeffects.gboardKeyEffectsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.typingstats.gboardTypingStatsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.autofill.gboardAutofillToolbarFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardSmoothSuggestionsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardToolbarRoundChipsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardToolbarRoundChipsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.gboardSymbolFooterOrderBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.symbolfooter.gboardSymbolFooterOrderFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.gboardSwipeDismissBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.swipedismiss.gboardSwipeDismissFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributionsPatch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_DEFAULT_PATCHED_PACKAGE_NAME
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PACKAGE_NAME

@Suppress("unused")
val gboardLanguageModelVersionsPatch = gboardPublicResourcePatch(
    featureId = "language_model_versions",
    name = "Dictionaries & Predictions",
    description = "Choose resource versions for dictionaries, predictions, and input correction.\n" +
        "Выбор версий ресурсов для словарей, подсказок и исправления ввода.",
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
    description = "Restore the Emoji Kitchen expand browse button, mix animation, share confirmation preview popup, and search language support.\n" +
        "Восстанавливает кнопку обзора Emoji Kitchen, анимацию смешивания, окно предпросмотра перед отправкой и поддержку языков поиска.",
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
val gboardKeypressHapticsPatch = gboardPublicResourcePatch(
    featureId = "keypress_haptics",
    name = "Keypress Vibration Intensity Control",
    description = "Control keypress vibration intensity instead of duration.\n" +
        "Управление силой вибрации при нажатии клавиш вместо её длительности.",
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
            category("GboardSamsung")
            block()
            GboardContributionWiring.wireAdmitted(featureId, admitted, this)
        }
    }
}

@Suppress("unused")
val gboardLongPressQuickActionsPatch = gboardPublicResourcePatch(
    featureId = "long_press_editing_shortcuts",
    name = "Long-Press Editing Shortcuts",
    description = "Add Select all, Undo, Copy, Cut, Paste, and Redo long-press shortcuts " +
        "to English QWERTY and Zhuyin.\n" +
        "Добавляет быстрые действия по долгому нажатию (Выбрать всё, Отменить, Копировать, Вырезать, Вставить, Повторить) на английской QWERTY и Zhuyin.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardLongPressQuickActionsFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardManualIncognitoModePatch = gboardPublicResourcePatch(
    featureId = "incognito_mode_toggle",
    name = "Incognito Mode Toggle",
    description = "Add an Incognito toggle to the Access Point toolbar and configure clipboard and voice typing availability while Incognito mode is active.\n" +
        "Добавляет переключатель режима инкогнито на панель инструментов и позволяет настроить работу буфера обмена и голосового ввода в этом режиме.",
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
    description = "Add Select All, Copy, Cut and Paste to the menu.\n" +
        "Добавляет кнопки «Выбрать всё», «Копировать», «Вырезать» и «Вставить» в меню панели инструментов.",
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
        "Открывает плавающее окно веб-поиска прямо из Gboard для быстрого поиска информации.",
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
        "Показывает введённое математическое выражение и результат вычисления в строке подсказок Gboard.",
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
        "Свайп вниз от строки подсказок или панели инструментов для закрытия клавиатуры.",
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
val gboardSpacebarLogoPatch = gboardPublicResourcePatch(
    featureId = "g_logo_on_spacebar",
    name = "G Logo on Spacebar",
    description = "Choose a built-in or imported spacebar image, its colors and size, and hide the language label.\n" +
        "Выбор встроенного или собственного изображения на пробеле, настройка его цвета и размера со скрытием названия языка.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSpacebarLogoFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardSamsungSpacebarGesturesPatch = gboardPublicResourcePatch(
    featureId = "samsung_spacebar_gestures",
    name = "Samsung Spacebar Gestures",
    description = "Enable Samsung-style spacebar gestures: swipe left/right to switch languages, long-press to move the cursor in 2D with smooth swipe acceleration and edge auto-repeat when holding near the left or right edge, and optionally hide the language switch key.\n" +
        "Жесты на пробеле в стиле Samsung: свайп влево/вправо переключает язык, удержание открывает 2D-перемещение курсора с плавным ускорением на быстрых свайпах и авто-доездом при удержании у левого или правого края экрана, а также доступна настройка скрытия клавиши переключения языка.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSpacebarGestureFeatureMarkerPatch,
        gboardSpacebarGestureResourcePatch,
    )
}

@Suppress("unused")
val gboardCustomAppIconPatch = gboardPublicResourcePatch(
    featureId = "custom_app_icon",
    name = "Custom App Icon",
    description = "Replace Gboard's launcher icon with the GboardSamsung Light/Dark adaptive icon.\n" +
        "Заменяет иконку приложения на фирменную адаптивную иконку GboardSamsung (светлая и тёмная темы).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardCustomAppIconResourcePatch,
    )
}

@Suppress("unused")
val gboardLiquidGlassPatch = gboardPublicResourcePatch(
    featureId = "liquid_glass",
    name = "Liquid Glass Keys",
    description = "Render keyboard keys with a real-time AGSL liquid glass shader (Fresnel rim, angled glare, chromatic dispersion, pressed-key lens, and spring squish) that pairs cleanly with Frosted Glass.\n" +
        "Отрисовывает клавиши в стиле жидкого стекла с помощью AGSL-шейдера (Френелевский обод, блики, хроматическая дисперсия, эффект линзы при нажатии и пружинный отклик).",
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
val gboardToolbarRoundChipsPatch = gboardPublicResourcePatch(
    featureId = "toolbar_round_chips",
    name = "Toolbar Round Chips",
    description = "Add adaptive circular backgrounds behind eligible icons in Gboard's top toolbar.\n" +
        "Добавляет адаптивные круглые подложки под подходящими значками верхней панели Gboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardToolbarRoundChipsFeatureMarkerPatch,
        gboardToolbarRoundChipsSoftKeyPatch,
    )
}


@Suppress("unused")
val gboardTextShortcutsPatch = gboardPublicResourcePatch(
    featureId = "text_shortcuts",
    name = "Text Shortcuts",
    description = "Add Samsung Keyboard-style case-sensitive Text Shortcuts with top-bar suggestion pill, optional Space auto-replace, and a quick-access tile in the toolbar grid.\n" +
        "Добавляет текстовые ярлыки в стиле клавиатуры Samsung с учётом регистра, подсказкой в верхней полосе, опцией автозамены по пробелу и плиткой быстрого доступа в сетке значков.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTextShortcutsFeatureMarkerPatch,
        gboardToolbarRoundChipsSoftKeyPatch,
        gboardManualIncognitoLifecyclePatch,
    )
}

@Suppress("unused")
val gboardSmoothSuggestionsPatch = gboardPublicResourcePatch(
    featureId = "smooth_suggestions",
    name = "Smooth Suggestion Animations",
    description = "Add 6 selectable Keys Cafe-style animations (Soft wave, Bounce, Shrink pop, Zoom pop, Wobble, Slide wave) with a live visual picker when predicted words update in Gboard's top suggestion strip.\n" +
        "Добавляет 6 стилей анимации обновления слов в верхней строке подсказок Gboard в духе Keys Cafe (Мягкая волна, Прыжок, Сжатие, Увеличение, Покачивание, Сдвиг) с живым визуальным превью.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSmoothSuggestionsFeatureMarkerPatch,
        gboardToolbarRoundChipsSoftKeyPatch,
    )
}


@Suppress("unused")
val gboardKeyEffectsPatch = gboardPublicResourcePatch(
    featureId = "key_press_effects",
    name = "Key Press Visual Effects",
    description = "Inspired by Samsung Keys Cafe and faithfully recreated for Gboard as closely as possible: 2-layer visual key press effects (8 underlay effects rendered beneath the key grid and suggestion strip, plus 6 keycap color effects behind crisp letters) with independent color palettes, a visual 4-color HSV picker, and live-animated studio previews.\n" +
        "Вдохновлено плагином Samsung Keys Cafe и перенесено на Gboard максимально точно: 2-слойные визуальные эффекты нажатия (8 эффектов подложки под сеткой клавиш и строкой подсказок + 6 эффектов цвета клавиши под буквой) с раздельными палитрами, визуальным HSV-пикером на 4 цвета и живым анимированным превью.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardKeyEffectsFeatureMarkerPatch,
        gboardManualIncognitoLifecyclePatch,
    )
}

@Suppress("unused")
val gboardCustomSoundsPatch = gboardPublicResourcePatch(
    featureId = "custom_key_sounds",
    name = "Custom Key Press Sounds",
    description = "Inspired by Samsung Keys Cafe: standalone custom key press sound engine with .zip sound pack import (separate key, backspace, and function key roles), a dedicated volume slider, automatic muting of stock Gboard keypress sound, and full Backup & Restore support for imported sound packs.\n" +
        "Вдохновлено Samsung Keys Cafe: отдельный движок кастомных звуков нажатия с импортом .zip-паков (раздельные звуки обычных клавиш, Backspace и функциональных клавиш), своим ползунком громкости, автоотключением штатного звука Gboard и сохранением звуков в бэкап.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCustomSoundsFeatureMarkerPatch,
        gboardManualIncognitoLifecyclePatch,
    )
}

@Suppress("unused")
val gboardTypingStatsPatch = gboardPublicResourcePatch(
    featureId = "typing_stats",
    name = "Typing Statistics & Typo Analyze",
    description = "Inspired by Samsung Keys Cafe: local typing statistics dashboard (WPM speed, word count, accuracy %, Today/7-day toggle), visual mini-keyboard Typo Analyze heatmap (Typo vs Expected), Top-3 frequent typos, and a quick-access tile in the toolbar grid. Strictly privacy-first: never logs typed text and auto-pauses in passwords and Incognito mode.\n" +
        "Вдохновлено Samsung Keys Cafe: локальная статистика набора (скорость WPM, счётчик слов, точность %, переключатель Сегодня/7 дней), мини-клавиатура анализа опечаток (опечатка vs нужная клавиша), топ-3 частых опечаток и плитка быстрого доступа в сетке значков. Без сохранения текста, с автопаузой в паролях и Инкогнито.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardTypingStatsFeatureMarkerPatch,
        gboardManualIncognitoLifecyclePatch,
    )
}

@Suppress("unused")
val gboardAutofillToolbarButtonPatch = gboardPublicResourcePatch(
    featureId = "autofill_toolbar_button",
    name = "Autofill Toolbar Button",
    description = "Adds a secure Autofill quick-access button to the toolbar and tools grid to manually trigger your active Android Autofill provider (Bitwarden, Google Password Manager, Samsung Pass, 1Password, KeePassDX, Proton Pass) when automatic suggestions do not appear. Includes an optional fallback to open your password manager if the active field rejects manual Autofill.\n" +
        "Добавляет кнопку быстрого доступа к автозаполнению (Autofill) в сетку инструментов и на тулбар для ручного вызова активного менеджера паролей Android (Bitwarden, Google Менеджер паролей, Samsung Pass, 1Password, KeePassDX, Proton Pass), если подсказки не появились автоматически. Включает опциональный переход в менеджер паролей, если поле не поддерживает ручной Autofill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAutofillToolbarFeatureMarkerPatch,
        gboardManualIncognitoLifecyclePatch,
    )
}

@Suppress("unused")
val gboardWhatsAppEnterKeyPatch = gboardPublicResourcePatch(
    featureId = "whatsapp_enter_key",
    name = "WhatsApp Enter Key",
    description = "Show the newline Enter key instead of the Send button in WhatsApp chats without affecting Search in other apps.\n" +
        "Показывает клавишу переноса строки (Enter) вместо кнопки отправки в чатах WhatsApp, не затрагивая поиск в других приложениях.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardWhatsAppEnterFeatureMarkerPatch,
        gboardManualIncognitoLifecyclePatch,
    )
}

@Suppress("unused")
val gboardCircleToSearchEnterKeyPatch = gboardPublicResourcePatch(
    featureId = "circle_to_search_enter_key",
    name = "Circle to Search Enter Key",
    description = "Replace the newline key with a familiar Search button when typing follow-up queries in Google Circle to Search so you can submit with one tap.\n" +
        "Заменяет кнопку переноса строки на кнопку поиска при вводе уточняющего запроса в Circle to Search, чтобы отправлять запрос одним нажатием.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCircleToSearchEnterFeatureMarkerPatch,
        gboardManualIncognitoLifecyclePatch,
    )
}

@Suppress("unused")
val gboardHideLongPressAccentsPatch = gboardPublicResourcePatch(
    featureId = "hide_long_press_accents",
    name = "Hide Long-Press Accents",
    description = "Hide diacritic and accent letter variants from long-press popups while keeping digits, punctuation, and Cyrillic yo/short-i.\n" +
        "Скрывает дополнительные буквы с диакритическими знаками и акцентами при долгом нажатии на клавиши. Цифры, знаки препинания и русские буквы «ё» и «й» остаются на месте.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardHideLongPressAccentsFeatureMarkerPatch,
        gboardHideLongPressAccentsSoftKeyPatch,
    )
}

@Suppress("unused")
val gboardTopRowNumberHintsPatch = gboardPublicResourcePatch(
    featureId = "top_row_number_hints",
    name = "Hide Top Row Number Hints",
    description = "Hide 0-9 digit hints on the top letter row while keeping all other symbol hints on the keyboard unchanged.\n" +
        "Скрывает мелкие подсказки цифр 0-9 в верхнем ряду букв, оставляя все остальные символы на клавиатуре без изменений.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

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
    description = "Show an adaptive floating cursor magnifier during spacebar cursor control across external apps and built-in Gboard editors, matching Liquid Glass, Frosted Glass, or Stock themes.\n" +
        "Показывает адаптивную всплывающую лупу курсора при перемещении курсора пробелом во внешних приложениях и встроенных редакторах (Переводчик, поиск), подстраиваясь под Liquid Glass, Frosted Glass и обычную тему.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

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
    description = "Port from Microsoft SwiftKey: cycle the case of the word at the cursor by tapping Shift without selection (lowercase, capitalized, ALL CAPS). Disabled by default.\n" +
        "Перенос фичи из Microsoft SwiftKey: переключает регистр слова у курсора тапом по Shift без выделения (строчные, с заглавной буквы, все заглавные). Выключено по умолчанию.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardShiftCaseFeatureMarkerPatch,
        gboardSpacebarGestureBytecodePatch,
    )
}

@Suppress("unused")
val gboardAdvancedVoiceTypingPatch = gboardPublicResourcePatch(
    featureId = "advanced_voice_typing",
    name = "Advanced Voice Typing",
    description = "Enable Advanced Voice Typing with automatic punctuation, and separately enable automatic punctuation for Traditional Chinese voice typing, which does not support Advanced Voice Typing.\n" +
        "Включает расширенный голосовой ввод с автопунктуацией, а также отдельно включает автопунктуацию для традиционного китайского.",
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
        "Включает опцию «Голосовой ввод -> Использовать Bluetooth-микрофон».",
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
    description = "Enable the split keyboard layout.\n" +
        "Включает разделённую раскладку клавиатуры.",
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
val gboardRoundedKeyboardPanelPatch = gboardPublicResourcePatch(
    featureId = "rounded_keyboard_panel",
    name = "Rounded Keyboard Panel",
    description = "Customize which corners of the keyboard panel are rounded, and set the top and bottom radii separately.\n" +
        "Позволяет выбрать скругляемые углы панели клавиатуры и отдельно задать верхний и нижний радиусы.",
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
        "Добавляет размытие фона в реальном времени и настройку прозрачности пользовательских тем.",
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
val gboardAmoledBlackPatch = gboardPublicResourcePatch(
    featureId = "amoled_black",
    name = "AMOLED Black",
    description = "Turn Gboard's dark dynamic theme into pure AMOLED black (#000000) without enabling blur or glass effects.\n" +
        "Превращает тёмную динамическую тему Gboard в чисто чёрную AMOLED (#000000) без размытия и стекла.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAmoledBlackFeatureMarkerPatch,
        gboardFrostedGlassLifecyclePatch,
    )
}

@Suppress("unused")
val gboardAccessPointCountPatch = gboardPublicResourcePatch(
    featureId = "access_point_count",
    name = "Top Toolbar Item Count",
    description = "Customize the Gboard top toolbar item count.\n" +
        "Позволяет настроить количество значков на верхней панели инструментов Gboard.",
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
        "Показывает кнопку закрытия на панели проактивных подсказок.",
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
        "Поддерживает импорт пользовательских ZIP-тем и тем из официального репозитория Rboard.",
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
val gboardCustomSymbolsPatch = gboardPublicResourcePatch(
    featureId = "custom_symbols",
    name = "Custom Symbols",
    description = "Add a dedicated custom symbols tab and replace the long-press comma entry with a heart shortcut.\n" +
        "Добавляет отдельную вкладку специальных символов и заменяет долгое нажатие запятой на быстрый переход к символам.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardAboutPageResourcePatch,
        gboardCustomSymbolsFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardDeveloperOptionsPatch = gboardPublicResourcePatch(
    featureId = "developer_options",
    name = "Developer options",
    description = "Enable Developer options and the Flag Editor, allowing you to modify flag values.\n" +
        "Включает параметры разработчика и редактор флагов для ручного изменения значений флагов Gboard.",
    default = true,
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
    description = "Export or restore all Patches settings, and back up, compare, or restore the Gboard PB/XML flag store.\n" +
        "Экспорт и восстановление всех настроек патчей, а также резервное копирование и сравнение хранилища флагов Gboard (PB/XML).",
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
val gboardSymbolsFooterOrderPatch = gboardPublicResourcePatch(
    featureId = "emojis_stickers_gifs_tab_order",
    name = "Emojis, stickers & GIFs Panel",
    description = "Reorder or hide bottom tabs in the Emojis, stickers & GIFs panel, and optionally block loading, buttons, and suggestions for hidden GIFs or stickers.\n" +
        "Порядок и скрытие нижних вкладок панели эмодзи, стикеров и GIF, а также блокировка загрузки, кнопок и подсказок для скрытых GIF и стикеров.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSymbolFooterOrderFeatureMarkerPatch,
        gboardDisableGifsStickersFeatureMarkerPatch,
    )
}

@Suppress("unused")
val gboardClipboardEnhancementsPatch = gboardPublicResourcePatch(
    featureId = "clipboard_enhancements",
    name = "Clipboard Enhancements",
    description = "Enhance clipboard retention time, item count limit, preview lines, countdown/creation time labels, order index, and column count.\n" +
        "Расширяет буфер обмена: срок хранения, лимит записей, строки предпросмотра, таймер/время создания, нумерацию и число столбцов.",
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
        gboardClipboardItemBindPatch
    )
}

@Suppress("unused")
val gboardClipboardContentLimitPatch = gboardPublicResourcePatch(
    featureId = "clipboard_custom_character_limit",
    name = "Clipboard Custom Character Limit",
    description = "Customize the maximum character count for each text clipboard item.\n" +
        "Позволяет задать максимальное количество символов для каждой текстовой записи буфера обмена.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardClipboardContentLimitFeatureMarkerPatch,
        gboardClipboardContentLimitFlagValuePatch
    )
}

@Suppress("unused")
val gboardDeviceIntelligencePatch = gboardPublicResourcePatch(
    featureId = "enable_inline_autofill_suggestions",
    name = "Enable Inline Autofill Suggestions",
    description = "Enable Inline Autofill Suggestions.\n" +
        "Включает встроенные подсказки автозаполнения в строке предложений.",
    default = true,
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
        "Включает раздел «Исправление текста > Проверка грамматики».",
    default = true,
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
        "Включает функцию «Исправление текста > Умный ввод».",
    default = true,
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
        "Включает выбор формы клавиш (включая скруглённые) в параметрах темы.",
    default = true,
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
        "Включает ИИ-инструменты для работы с текстом с поддержкой всех языков.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardAiWritingToolsFeatureMarkerPatch,
        gboardAiWritingToolsFlagValuePatch,
    )
}

@Suppress("unused")
val gboardSecondToolbarRowPatch = gboardPublicResourcePatch(
    featureId = "second_toolbar_row",
    name = "Second Toolbar Row",
    description = "Keep a persistent second row of Gboard toolbar buttons visible even while typing.\n" +
        "Постоянная вторая строка кнопок панели Gboard, не исчезающая при вводе текста.",
    default = true,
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
val gboardOcrScanTextPatch = gboardPublicResourcePatch(
    featureId = "enable_ocr_scan_text",
    name = "Enable OCR / Scan Text",
    description = "啟用 OCR / 掃描文字功能，支援 拉丁、中文、日文、韓文 與 天城文 辨識後端\n" +
        "Enable the OCR / Scan Text feature with Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.",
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
        "Позволяет переключаться между новой и классической главной страницей настроек Gboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSettingsHomepageFeatureMarkerPatch,
        gboardSettingsHomepageBytecodePatch
    )
}

@Suppress("unused")
val gboardPackageRenamePatch = gboardPublicResourcePatch(
    featureId = "package_rename",
    name = "Package Rename",
    description = "Configure the Android package name (default gboardsamsung.com.google.android.inputmethod.latin, " +
        "official com.google.android.inputmethod.latin, or a custom package ID) and allow a custom app name.\n" +
        "Позволяет задать имя Android-пакета (по умолчанию gboardsamsung.com.google.android.inputmethod.latin, " +
        "официальный com.google.android.inputmethod.latin или собственный ID пакета) и пользовательское название приложения.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    val packageName = stringOption(
        key = "package_name",
        default = GBOARD_DEFAULT_PATCHED_PACKAGE_NAME,
        values = linkedMapOf(
            GBOARD_DEFAULT_PATCHED_PACKAGE_NAME to GBOARD_DEFAULT_PATCHED_PACKAGE_NAME,
            GBOARD_PACKAGE_NAME to GBOARD_PACKAGE_NAME,
        ),
        title = "Package name / Имя пакета",
        description = "Android package ID for the patched app: keep the default side-by-side ID, " +
            "use com.google.android.inputmethod.latin, or enter any valid custom Android package name.\n" +
            "ID Android-пакета пропатченного приложения: оставьте значение по умолчанию для установки рядом, " +
            "выберите com.google.android.inputmethod.latin или введите собственное корректное имя пакета.",
        required = true,
    ) { value ->
        isValidGboardTargetPackageName(value)
    }

    val appDisplayName = stringOption(
        key = "app_display_name",
        default = "GboardSamsung",
        values = linkedMapOf(
            "GboardSamsung" to "GboardSamsung",
            "Gboard" to "Gboard",
            "Gboard Dev" to "Gboard Dev",
            "Gboard Patches" to "Gboard Patches",
            "Gboard Mod" to "Gboard Mod",
        ),
        title = "App name / Название приложения",
        description = "",
        required = true,
    ) { value ->
        isValidGboardAppDisplayName(value)
    }

    dependsOn(
        gboardPackageRenameResourcePatch
    )

    execute {
        val resolvedPackageName = checkNotNull(packageName.value)
        require(isValidGboardTargetPackageName(resolvedPackageName)) {
            "Invalid Gboard target package name '$resolvedPackageName'"
        }
        GboardPackageRenameTarget.packageName = resolvedPackageName
    }

    finalize {
        applyGboardApplicationDisplayName(displayName = checkNotNull(appDisplayName.value))
    }
}

@Suppress("unused")
val gboardDisablePlayStoreUpdatesPatch = gboardPublicResourcePatch(
    featureId = "disable_play_store_updates",
    name = "Disable Play Store updates",
    description = "Disables Google Play Store updates by setting the version code to the maximum allowed (2147483647). " +
        "Useful when keeping the official com.google.android.inputmethod.latin package name; does not work with root mounting.\n" +
        "Отключает обновления из Google Play Store, устанавливая максимально допустимый код версии (2147483647). " +
        "Полезно при использовании официального имени пакета com.google.android.inputmethod.latin; не работает при корневом монтировании.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardDisablePlayStoreUpdatesResourcePatch,
    )
}

@Suppress("unused")
val gboardSignatureBypassPatch = gboardPublicResourcePatch(
    featureId = "add_gboard_signature_bypass",
    name = "Add Gboard Signature Bypass",
    description = "Bypass Gboard signature whitelist checks and force them to pass.\n" +
        "Обходит проверки белого списка подписей Gboard и принудительно пропускает их.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

}

object GboardPublishedPatchCatalog {
    val morpheRegistrations: Set<Patch<*>> = linkedSetOf(
        gboardLongPressQuickActionsPatch,
        gboardManualIncognitoModePatch,
        gboardFloatingWebSearchPatch,
        gboardEditingAccessPointsPatch,
        gboardSimpleCalculatorPatch,
        gboardSwipeDismissPatch,
        gboardSpacebarLogoPatch,
        gboardSamsungSpacebarGesturesPatch,
        gboardCursorMagnifierPatch,
        gboardShiftCaseCyclingPatch,
        gboardToolbarRoundChipsPatch,
        gboardTextShortcutsPatch,
        gboardSmoothSuggestionsPatch,
        gboardKeyEffectsPatch,
        gboardCustomSoundsPatch,
        gboardTypingStatsPatch,
        gboardAutofillToolbarButtonPatch,
        gboardWhatsAppEnterKeyPatch,
        gboardCircleToSearchEnterKeyPatch,
        gboardHideLongPressAccentsPatch,
        gboardTopRowNumberHintsPatch,
        gboardCustomAppIconPatch,
        gboardAdvancedVoiceTypingPatch,
        gboardBluetoothMicrophonePatch,
        gboardSplitKeyboardPatch,
        gboardRoundedKeyboardPanelPatch,
        gboardFrostedGlassPatch,
        gboardAmoledBlackPatch,
        gboardLiquidGlassPatch,
        gboardSecondToolbarRowPatch,
        gboardAccessPointCountPatch,
        gboardCloseProactiveSuggestionsPatch,
        gboardCustomThemePatch,
        gboardCustomSymbolsPatch,
        gboardBackupRestorePatch,
        gboardDeveloperOptionsPatch,
        gboardSymbolsFooterOrderPatch,
        gboardClipboardEnhancementsPatch,
        gboardClipboardContentLimitPatch,
        gboardDeviceIntelligencePatch,
        gboardGrammarCheckerFlagPatch,
        gboardInlineSuggestionsFlagPatch,
        gboardKeyShapeSelectionFlagPatch,
        gboardAiWritingToolsPatch,
        gboardLanguageModelVersionsPatch,
        gboardKeypressHapticsPatch,
        gboardEmojiKitchenBrowsePatch,
        gboardOcrScanTextPatch,
        gboardSettingsHomepagePatch,
        gboardPackageRenamePatch,
        gboardDisablePlayStoreUpdatesPatch,
        gboardSignatureBypassPatch,
    ).filterTo(linkedSetOf()) { patch -> patch.name != null }

    fun publishedInventory(
        version: String,
        patches: Collection<Patch<*>> = morpheRegistrations,
    ): String {
        val publishedPatches = patches
            .filter { patch -> patch.name != null }
            .sortedBy { patch -> patch.name }
            .map { patch ->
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

