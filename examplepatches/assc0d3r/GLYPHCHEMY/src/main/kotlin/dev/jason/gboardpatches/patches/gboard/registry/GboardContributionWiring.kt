package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.ResourcePatchBuilder
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadPreferencePatch
import dev.jason.gboardpatches.patches.gboard.features.signaturebypass.gboardEdgeToEdgeKeyboardFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.signaturebypass.gboardSignatureBypassBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spaceswipe.gboardSpaceSwipeLanguageBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.suggestionslots.gboardSuggestionSlotsBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.disablegifsstickers.gboardDisableGifsStickersFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.gboardInlineSuggestionsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.frostedglass.gboardFrostedGlassLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.textshortcuts.gboardTextShortcutsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.settings.gboardNewSettingsHighlightPatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingToolsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.writingtools.gboardAiWritingTools1853PreferenceObserverPatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardZhuyinCustomSymbolsCorpusPatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardZhuyinCustomSymbolsEmoticonStatePatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardZhuyinCustomSymbolsEntryPatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardZhuyinCustomSymbolsHistoryPatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardZhuyinCustomSymbolsRecyclerPatch
import dev.jason.gboardpatches.patches.gboard.features.addsymbols.gboardZhuyinCustomSymbolsRoutingPatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceZhTwPatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishQwertyPointerPatch
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.gboardEnglishQwertySoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsInputEventPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsGesturePatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsPointerOwnerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardLongPressQuickActionsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents.gboardHideLongPressAccentsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.vietnamesetone.gboardVietnameseToneBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.vietnamesetone.gboardVietnameseToneFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.learntypedwords.gboardLearnTypedWordsBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.gboardOcrRuntimePatch
import dev.jason.gboardpatches.patches.gboard.features.roundedkeyboard.gboardRoundedKeyboardBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.spacebargesture.gboardSpacebarGestureSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.spacebarlogo.gboardSpacebarLogoSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips.gboardToolbarRoundChipsDeltaPatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowPanelLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyinslide.gboardZhuyinSlidePointerAnchorPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyinslide.gboardZhuyinSlideSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyintraditionalsimplifiedtoggle.gboardZhuyinTraditionalSimplifiedToggleGesturePatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyintraditionalsimplifiedtoggle.gboardZhuyinTraditionalSimplifiedTogglePopupPatch
import dev.jason.gboardpatches.patches.gboard.features.zhuyintraditionalsimplifiedtoggle.gboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.toprownumberhints.gboardTopRowNumberHintsSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.cursormagnifier.gboardCursorAnchorInfoBytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.cursormagnifier.gboardCursorMagnifierFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.shiftcase.gboardShiftCaseFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.autofill.gboardAutofillToolbarFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.typingstats.gboardTypingStatsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardCircleToSearchEnterFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.longpressquickactions.gboardWhatsAppEnterFeatureMarkerPatch

import dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelCachePatch
import dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelHmmPatch
import dev.jason.gboardpatches.patches.gboard.features.languagemodels.gboardLanguageModelDecoderPatch

/** The only target the 18.5.4 access-point menu bytecode knows how to patch. */

internal class GboardContributionWiringUnit(
    val contributionIds: Set<String>,
    private val dependencySupplier: () -> Array<Patch>,
) {
    fun dependencies(): Array<Patch> = dependencySupplier()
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
        "enable_cursor_trackpad_mode" to listOf(
            unit("enable_cursor_trackpad_mode.flag") { arrayOf(gboardCursorTrackpadFlagValuePatch) },
            unit("enable_cursor_trackpad_mode.preferences") { arrayOf(gboardCursorTrackpadPreferencePatch) },
        ),
                "emoji_kitchen_browse" to listOf(
                    unit("emoji_kitchen_browse.flag") { arrayOf(gboardEmojiKitchenBrowseFlagValuePatch) },
                ),
                                "disable_gifs_stickers" to listOf(
                                    unit("disable_gifs_stickers.flag") { arrayOf(gboardDisableGifsStickersFlagValuePatch) },
                                ),
                                "add_gboard_signature_bypass" to listOf(
                                    unit("add_gboard_signature_bypass.bytecode") {
                                        arrayOf(gboardSignatureBypassBytecodePatch)
                                    },
                                    unit("add_gboard_signature_bypass.edge_to_edge_flag") {
                                        arrayOf(gboardEdgeToEdgeKeyboardFlagValuePatch)
                                    },
                                ),
                                "space_swipe_language" to listOf(
                                    unit("space_swipe_language.input") {
                                        arrayOf(gboardSpaceSwipeLanguageBytecodePatch)
                                    },
                                ),
                                "suggestion_slots" to listOf(
                                    unit("suggestion_slots.holder_count") {
                                        arrayOf(gboardSuggestionSlotsBytecodePatch)
                                    },
                                ),
                                "inline_suggestions" to listOf(
                                    unit("inline_suggestions.flag") {
                                        arrayOf(gboardInlineSuggestionsFlagValuePatch)
                                    },
                                ),
                                "frosted_glass" to listOf(
                                    unit("frosted_glass.lifecycle") {
                                        arrayOf(gboardFrostedGlassLifecyclePatch)
                                    },
                                ),
                                "text_shortcuts" to listOf(
                                    unit("text_shortcuts.return") {
                                        arrayOf(gboardTextShortcutsFeatureMarkerPatch)
                                    },
                                ),
                                "restart_indicator" to listOf(
                                    unit("restart_indicator.highlight") {
                                        arrayOf(gboardNewSettingsHighlightPatch)
                                    },
                                ),
                                "advanced_voice_typing" to listOf(
            unit("advanced_voice_typing.flag") {
                arrayOf(gboardAdvancedVoiceFlagValuePatch)
            },
            // gboardRambler1803OfficialSelectorPatch is intentionally not wired here: every one
            // of its targets is gone from 18.6.3 (Lflb; is now an IntPredicate lambda holder and
            // VoiceSettingsFragment lost ac()/aE(...)). It needs its own retarget before it can
            // run again; AVT itself is the flag gate plus the zh-TW punctuation/native/MDD chain.
            unit("advanced_voice_typing.bytecode") {
                arrayOf(gboardAdvancedVoiceZhTwPatch)
            },
        ),
        "custom_symbols" to listOf(
            unit("custom_symbols.soft_key") {
                arrayOf(gboardZhuyinCustomSymbolsEntryPatch)
            },
            unit("custom_symbols.bytecode") {
                arrayOf(
                    gboardZhuyinCustomSymbolsCorpusPatch,
                    gboardZhuyinCustomSymbolsRoutingPatch,
                    gboardZhuyinCustomSymbolsEmoticonStatePatch,
                    gboardZhuyinCustomSymbolsHistoryPatch,
                    gboardZhuyinCustomSymbolsRecyclerPatch,
                )
            },
        ),
        "enable_ocr_scan_text" to listOf(
            unit("enable_ocr_scan_text.flag") {
                arrayOf(gboardOcrFlagValuePatch)
            },
            unit("enable_ocr_scan_text.bytecode") {
                arrayOf(gboardOcrRuntimePatch)
            },
        ),
        "english_qwerty_up_flick_uppercase" to listOf(
            unit("english_qwerty_up_flick_uppercase.soft_key") {
                arrayOf(gboardEnglishQwertySoftKeyPatch)
            },
            unit("english_qwerty_up_flick_uppercase.pointer") {
                arrayOf(gboardEnglishQwertyPointerPatch)
            },
        ),
        "hide_long_press_accents" to listOf(
            unit("hide_long_press_accents.soft_key") {
                arrayOf(gboardHideLongPressAccentsSoftKeyPatch)
            },
        ),
        "vietnamese_tone_style" to listOf(
            unit("vietnamese_tone_style.input_connection") {
                arrayOf(gboardVietnameseToneBytecodePatch, gboardVietnameseToneFeatureMarkerPatch)
            },
        ),
        "learn_typed_words" to listOf(
            unit("learn_typed_words.bytecode") {
                arrayOf(gboardLearnTypedWordsBytecodePatch)
            },
        ),
        "g_logo_on_spacebar" to listOf(
            unit(
                "g_logo_on_spacebar.before_bind",
                "g_logo_on_spacebar.after_bind",
            ) {
                arrayOf(gboardSpacebarLogoSoftKeyPatch)
            },
        ),
        "long_press_editing_shortcuts" to listOf(
            unit("long_press_editing_shortcuts.soft_key") {
                arrayOf(gboardLongPressQuickActionsSoftKeyPatch)
            },
            unit("long_press_editing_shortcuts.input_event") {
                arrayOf(gboardLongPressQuickActionsInputEventPatch)
            },
            unit("long_press_editing_shortcuts.pointer") {
                arrayOf(gboardLongPressQuickActionsPointerOwnerPatch)
            },
            unit("long_press_editing_shortcuts.gesture") {
                arrayOf(gboardLongPressQuickActionsGesturePatch)
            },
        ),
        "samsung_spacebar_gestures" to listOf(
            unit("samsung_spacebar_gestures.bytecode") {
                arrayOf(gboardSpacebarGestureBytecodePatch)
            },
            unit("samsung_spacebar_gestures.soft_key") {
                arrayOf(gboardSpacebarGestureSoftKeyPatch)
            },
        ),
        "rounded_keyboard_panel" to listOf(
            unit(
                "rounded_keyboard_panel.admission",
                "rounded_keyboard_panel.style",
            ) {
                arrayOf(gboardRoundedKeyboardBytecodePatch)
            },
        ),
        "swipeable_custom_top_row" to listOf(
            unit("swipeable_custom_top_row.panel") {
                arrayOf(gboardTopRowPanelLifecyclePatch)
            },
        ),
        "second_toolbar_row" to listOf(
            unit("second_toolbar_row.lifecycle") {
                arrayOf(gboardSecondToolbarLifecyclePatch)
            },
            unit("second_toolbar_row.toolbar_round_chips_delta") {
                arrayOf(gboardToolbarRoundChipsDeltaPatch)
            },
        ),
        "zhuyin_quick_traditional_simplified_toggle" to listOf(
            unit("zhuyin_quick_traditional_simplified_toggle.gesture") {
                arrayOf(gboardZhuyinTraditionalSimplifiedToggleGesturePatch)
            },
            unit(
                "zhuyin_quick_traditional_simplified_toggle.soft_key",
                "zhuyin_quick_traditional_simplified_toggle.soft_key_after",
            ) {
                arrayOf(gboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch)
            },
            unit("zhuyin_quick_traditional_simplified_toggle.popup") {
                arrayOf(gboardZhuyinTraditionalSimplifiedTogglePopupPatch)
            },
        ),
        "zhuyin_slide_input" to listOf(
            unit("zhuyin_slide_input.soft_key") {
                arrayOf(gboardZhuyinSlideSoftKeyPatch)
            },
            unit("zhuyin_slide_input.pointer") {
                arrayOf(gboardZhuyinSlidePointerAnchorPatch)
            },
        ),
        "top_row_number_hints" to listOf(
            unit("top_row_number_hints.soft_key") {
                arrayOf(gboardTopRowNumberHintsSoftKeyPatch)
            },
        ),
        "cursor_magnifier" to listOf(
            unit("cursor_magnifier.resources") {
                arrayOf(
                    gboardCursorMagnifierFeatureMarkerPatch,
                    gboardCursorAnchorInfoBytecodePatch,
                )
            },
        ),
        "shift_case_cycling" to listOf(
            unit("shift_case_cycling.resources") {
                arrayOf(gboardShiftCaseFeatureMarkerPatch)
            },
        ),
        "autofill_toolbar_button" to listOf(
            unit("autofill_toolbar_button.resources") {
                arrayOf(gboardAutofillToolbarFeatureMarkerPatch)
            },
        ),
        "typing_stats" to listOf(
            unit("typing_stats.resources") {
                arrayOf(gboardTypingStatsFeatureMarkerPatch)
            },
        ),
        "whatsapp_enter_key" to listOf(
            unit("whatsapp_enter_key.resources") {
                arrayOf(gboardWhatsAppEnterFeatureMarkerPatch)
            },
        ),
        "circle_to_search_enter_key" to listOf(
            unit("circle_to_search_enter_key.resources") {
                arrayOf(gboardCircleToSearchEnterFeatureMarkerPatch)
            },
        ),
    )

    val registeredContributionIdsByFeature: Map<String, Set<String>> =
        unitsByFeature.mapValues { (_, units) ->
            units.flatMapTo(linkedSetOf()) { unit -> unit.contributionIds }
        }

    fun activeContributionIds(featureId: String, admitted: Set<String>): Set<String> =
        activeUnits(featureId, admitted).flatMapTo(linkedSetOf()) { unit -> unit.contributionIds }

    fun wireAdmitted(
        featureId: String,
        admitted: Set<String>,
        builder: ResourcePatchBuilder,
    ) {
        activeUnits(featureId, admitted).forEach { unit ->
            builder.dependsOn(*unit.dependencies())
        }
    }

    private fun activeUnits(
        featureId: String,
        admitted: Set<String>,
    ): List<GboardContributionWiringUnit> {
        val units = unitsByFeature[featureId] ?: return emptyList()
        val registeredIds = units.flatMapTo(linkedSetOf()) { unit -> unit.contributionIds }
        check(admitted.all { contributionId -> contributionId in registeredIds }) {
            "$featureId admits unregistered contribution IDs ${(admitted - registeredIds).sorted()}"
        }
        units.forEach { unit ->
            val admittedUnitIds = unit.contributionIds.intersect(admitted)
            check(admittedUnitIds.isEmpty() || admittedUnitIds == unit.contributionIds) {
                "$featureId partially admits indivisible execution unit " +
                    "${unit.contributionIds.sorted()}: ${admittedUnitIds.sorted()}"
            }
        }
        return units.filter { unit -> unit.contributionIds.all(admitted::contains) }
    }

    private fun unit(
        vararg contributionIds: String,
        dependencySupplier: () -> Array<Patch>,
    ) = GboardContributionWiringUnit(contributionIds.toSet(), dependencySupplier)
}
