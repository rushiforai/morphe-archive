package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.*
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.*
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.*
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.*
import dev.jason.gboardpatches.patches.gboard.features.backuprestore.*
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.*
import dev.jason.gboardpatches.patches.gboard.features.emojibar.*
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.*
import dev.jason.gboardpatches.patches.gboard.features.languagemodels.*
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.*
import dev.jason.gboardpatches.patches.gboard.features.ocr.*
import dev.jason.gboardpatches.patches.gboard.features.rambler.*
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.*
import dev.jason.gboardpatches.patches.gboard.features.writingtools.*
import dev.jason.gboardpatches.patches.gboard.features.zhuyinslide.*
import dev.jason.gboardpatches.patches.gboard.features.zhuyintraditionalsimplifiedtoggle.*
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributions1803Patch

internal class GboardContributionWiringUnit(val contributionIds: Set<String>, private val supplier: () -> Array<Patch>) {
    fun dependencies(): Array<Patch> = supplier()
}

internal object GboardContributionWiring {
    private val unitsByFeature = mapOf(
        "language_model_versions" to listOf(
            unit("language_model_versions.flag") { arrayOf(gboardLanguageModelFlagValuePatch) },
            unit("language_model_versions.cache") { arrayOf(gboardLanguageModelCachePatch) },
            unit("language_model_versions.hmm") { arrayOf(gboardLanguageModelHmmPatch) },
            unit("language_model_versions.decoder") { arrayOf(gboardLanguageModelDecoderPatch) },
        ),
        "ai_writing_tools" to listOf(
            unit("ai_writing_tools.flag") { arrayOf(gboardAiWritingToolsFlagValuePatch) },
            unit("ai_writing_tools.preference_observer") { arrayOf(gboardAiWritingTools1853PreferenceObserverPatch) },
        ),
        "access_points_menu_style" to listOf(
            unit("access_points_menu_style.flag") { arrayOf(gboardAccessPointsMenuFlagValuePatch) },
            unit("access_points_menu_style.bytecode") { arrayOf(gboardAccessPointsMenu1853Patch) },
        ),
        "enable_cursor_trackpad_mode" to listOf(
            unit("enable_cursor_trackpad_mode.flag") { arrayOf(gboardCursorTrackpadFlagValuePatch) },
            unit("enable_cursor_trackpad_mode.preferences") { arrayOf(gboardCursorTrackpadPreferencePatch) },
        ),
        "advanced_voice_typing" to listOf(
            unit("advanced_voice_typing.flag") { arrayOf(gboardAdvancedVoiceFlagValuePatch) },
            unit("advanced_voice_typing.bytecode") { arrayOf(gboardAdvancedVoice1803ZhTwPatch, gboardRambler1803OfficialSelectorPatch, gboardRamblerAutoStopPatch, gboardS3AirplaneModePatch) },
        ),
        "backup_restore" to listOf(
            unit("backup_restore.resources") { arrayOf(gboardBackupRestoreFeatureMarkerPatch, gboardBackupRestoreManifestPatch) },
            unit("backup_restore.flag") { arrayOf(gboardDataBackupFlagValuePatch) },
        ),
        "custom_symbols" to listOf(
            unit("custom_symbols.soft_key") { arrayOf(gboardZhuyinCustomSymbolsEntryPatch) },
            unit("custom_symbols.bytecode") { arrayOf(gboardZhuyinCustomSymbolsCorpusPatch, gboardZhuyinCustomSymbolsRoutingPatch, gboardZhuyinCustomSymbolsEmoticonStatePatch, gboardZhuyinCustomSymbolsHistoryPatch, gboardZhuyinCustomSymbolsRecyclerPatch) },
        ),
        "enable_ocr_scan_text" to listOf(
            unit("enable_ocr_scan_text.flag") { arrayOf(gboardOcrFlagValuePatch) },
            unit("enable_ocr_scan_text.bytecode") { arrayOf(gboardOcrRuntimePatch) },
        ),
        "english_qwerty_up_flick_uppercase" to listOf(
            unit("english_qwerty_up_flick_uppercase.soft_key") { arrayOf(gboardEnglishQwertySoftKeyPatch) },
            unit("english_qwerty_up_flick_uppercase.pointer") { arrayOf(gboardEnglishQwertyPointerPatch) },
        ),
        "g_logo_on_spacebar" to listOf(unit("g_logo_on_spacebar.before_bind", "g_logo_on_spacebar.after_bind") { arrayOf(gboardSpacebarLogoSoftKeyPatch) }),
        "long_press_editing_shortcuts" to listOf(
            unit("long_press_editing_shortcuts.soft_key") { arrayOf(gboardLongPressQuickActionsSoftKeyPatch) },
            unit("long_press_editing_shortcuts.input_event") { arrayOf(gboardLongPressQuickActionsInputEventPatch) },
            unit("long_press_editing_shortcuts.pointer") { arrayOf(gboardLongPressQuickActionsPointerOwnerPatch) },
            unit("long_press_editing_shortcuts.gesture") { arrayOf(gboardLongPressQuickActionsGesturePatch) },
        ),
        "rounded_keyboard_panel" to listOf(unit("rounded_keyboard_panel.admission", "rounded_keyboard_panel.style") { arrayOf(gboardRoundedKeyboardBytecodePatch) }),
        "swipeable_custom_top_row" to listOf(
            unit("swipeable_custom_top_row.soft_key_before", "swipeable_custom_top_row.soft_key_after") { arrayOf(gboardTopRowSwipeSoftKeyPatch) },
            unit("swipeable_custom_top_row.pointer") { arrayOf(gboardTopRowSwipePointerPatch) },
            unit("swipeable_custom_top_row.gesture") { arrayOf(gboardTopRowSwipeGesturePatch) },
            unit("swipeable_custom_top_row.runtime") { arrayOf(gboardTopRowPanelLifecyclePatch, gboardAccessPointContributions1803Patch) },
        ),
        "zhuyin_quick_traditional_simplified_toggle" to listOf(
            unit("zhuyin_quick_traditional_simplified_toggle.gesture") { arrayOf(gboardZhuyinTraditionalSimplifiedToggleGesturePatch) },
            unit("zhuyin_quick_traditional_simplified_toggle.soft_key", "zhuyin_quick_traditional_simplified_toggle.soft_key_after") { arrayOf(gboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch) },
            unit("zhuyin_quick_traditional_simplified_toggle.popup") { arrayOf(gboardZhuyinTraditionalSimplifiedTogglePopupPatch) },
        ),
        "emoji_fast_access_row_stability" to listOf(unit("emoji_fast_access_row_stability.all_apps_preference", "emoji_fast_access_row_stability.all_apps_bytecode", "emoji_fast_access_row_stability.bytecode") { arrayOf(gboardEmojiFastAccessRowAllAppsPreferencesPatch, gboardEmojiFastAccessRowAllAppsBytecodePatch, gboardEmojiFastAccessRowBytecodePatch) }),
        "zhuyin_slide_input" to listOf(
            unit("zhuyin_slide_input.soft_key") { arrayOf(gboardZhuyinSlideSoftKeyPatch) },
            unit("zhuyin_slide_input.pointer") { arrayOf(gboardZhuyinSlidePointerAnchorPatch) },
        ),
    )

    val registeredContributionIdsByFeature: Map<String, Set<String>> =
        unitsByFeature.mapValues { (_, units) -> units.flatMapTo(linkedSetOf()) { it.contributionIds } }

    fun activeContributionIds(featureId: String, admitted: Set<String>): Set<String> =
        activeUnits(featureId, admitted).flatMapTo(linkedSetOf()) { it.contributionIds }

    fun wireAdmitted(featureId: String, admitted: Set<String>, builder: ResourcePatchBuilder) =
        activeUnits(featureId, admitted).forEach { builder.dependsOn(*it.dependencies()) }

    private fun activeUnits(featureId: String, admitted: Set<String>): List<GboardContributionWiringUnit> {
        val units = unitsByFeature[featureId] ?: return emptyList()
        val registeredIds = units.flatMapTo(linkedSetOf()) { it.contributionIds }
        check(admitted.all { it in registeredIds }) { "$featureId admits unregistered contribution IDs ${(admitted - registeredIds).sorted()}" }
        units.forEach { u ->
            val admittedUnitIds = u.contributionIds.intersect(admitted)
            check(admittedUnitIds.isEmpty() || admittedUnitIds == u.contributionIds) { "$featureId partially admits indivisible execution unit ${u.contributionIds.sorted()}: ${admittedUnitIds.sorted()}" }
        }
        return units.filter { it.contributionIds.all(admitted::contains) }
    }

    private fun unit(vararg contributionIds: String, supplier: () -> Array<Patch>) =
        GboardContributionWiringUnit(contributionIds.toSet(), supplier)
}
