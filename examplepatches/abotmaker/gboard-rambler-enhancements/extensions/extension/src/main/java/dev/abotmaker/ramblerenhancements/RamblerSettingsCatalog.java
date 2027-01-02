package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Curated 1-tap waveform presets and full searchable settings index for the Hub search bar.
 */
final class RamblerSettingsCatalog {
    static final String KEY_TRY_SANDBOX = "try_sandbox";
    /** What these pages were called before, so a search for the old name still works. */
    private static final String OLD_ACTIONS_NAMES =
            "voice actions and replacements голосовые действия и замены голосові дії та заміни";
    private static final String OLD_DICTIONARY_NAMES = "voice dictionary & contacts "
            + "голосовой словарь и контакты использовать слова из словаря "
            + "голосовий словник і контакти використовувати слова словника";

    static final String KEY_UI_LANGUAGE = "ui_language";
    static final String KEY_UI_ACCENT_COLOR = "ui_accent_color";
    static final String KEY_REPORT_PROBLEM = "report_problem";

    static final class WaveformPreset {
        final String id;
        final String label;
        final int labelResId;
        final int dotColor;
        final RamblerWaveformSettings.SettingsSnapshot snapshot;

        WaveformPreset(
                String id,
                String label,
                int labelResId,
                int dotColor,
                RamblerWaveformSettings.SettingsSnapshot snapshot) {
            this.id = id;
            this.label = label;
            this.labelResId = labelResId;
            this.dotColor = dotColor;
            this.snapshot = snapshot;
        }

        String localizedLabel(Context context) {
            return RamblerText.get(context, labelResId);
        }
    }

    static final class SettingSearchItem {
        final String key;
        final String fallbackKey;
        final String section;
        final String sectionLabel;
        final String title;
        final String summary;
        final String keywords;
        final RamblerUiKit.IconType iconType;

        SettingSearchItem(
                String key,
                String fallbackKey,
                String section,
                String sectionLabel,
                String title,
                String summary,
                String keywords,
                RamblerUiKit.IconType iconType) {
            this.key = key;
            this.fallbackKey = fallbackKey;
            this.section = section;
            this.sectionLabel = sectionLabel;
            this.title = title;
            this.summary = summary;
            this.keywords = keywords;
            this.iconType = iconType;
        }
    }

    static final List<WaveformPreset> WAVEFORM_PRESETS;

    static {
        List<WaveformPreset> presets = new ArrayList<WaveformPreset>();
        presets.add(new WaveformPreset(
                "hex_pearl",
                "Hex Pearl",
                R.string.rambler_preset_hex_pearl,
                Color.parseColor("#DBD4C4"),
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                        RamblerWaveformSettings.PROCESSING_FLOW,
                        RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                        RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                        RamblerWaveformSettings.GLOW_LOOK_STRIP,
                        RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP,
                        RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY,
                        RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE)));
        presets.add(new WaveformPreset(
                "ocean_glow",
                "Ocean Glow",
                R.string.rambler_preset_ocean_glow,
                Color.parseColor("#22D3EE"),
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                        RamblerWaveformSettings.PROCESSING_PULSE,
                        RamblerWaveformSettings.PRESET_CYAN,
                        RamblerWaveformSettings.PRESET_AGENT_BLUE,
                        RamblerWaveformSettings.GLOW_LOOK_IOS_HALO,
                        3.3f,
                        1.45f,
                        1.15f)));
        presets.add(new WaveformPreset(
                "amber_warmth",
                "Amber Warmth",
                R.string.rambler_preset_amber_warmth,
                Color.parseColor("#FBBF24"),
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                        RamblerWaveformSettings.PROCESSING_FLOW,
                        RamblerWaveformSettings.PRESET_AMBER,
                        RamblerWaveformSettings.PRESET_CORAL,
                        RamblerWaveformSettings.GLOW_LOOK_IOS_HALO,
                        3.5f,
                        1.35f,
                        1.05f)));
        presets.add(new WaveformPreset(
                "neon_matrix",
                "Neon Matrix",
                R.string.rambler_preset_neon_matrix,
                Color.parseColor("#34D399"),
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
                        RamblerWaveformSettings.PROCESSING_SWEEP,
                        RamblerWaveformSettings.PRESET_EMERALD,
                        RamblerWaveformSettings.PRESET_CYAN,
                        RamblerWaveformSettings.GLOW_LOOK_STRIP,
                        2.9f,
                        1.6f,
                        1.35f)));
        presets.add(new WaveformPreset(
                "minimal",
                "Minimal",
                R.string.rambler_preset_minimal,
                Color.parseColor("#8AB4F8"),
                new RamblerWaveformSettings.SettingsSnapshot(
                        RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                        RamblerWaveformSettings.PROCESSING_SWEEP,
                        RamblerWaveformSettings.COLOR_THEME_AUTO,
                        RamblerWaveformSettings.COLOR_THEME_AUTO,
                        RamblerWaveformSettings.GLOW_LOOK_STRIP,
                        3.8f,
                        0.35f,
                        0.9f)));
        WAVEFORM_PRESETS = Collections.unmodifiableList(presets);
    }

    private RamblerSettingsCatalog() {
    }

    static WaveformPreset findPresetById(String id) {
        if (id == null) {
            return null;
        }
        for (WaveformPreset preset : WAVEFORM_PRESETS) {
            if (id.equals(preset.id)) {
                return preset;
            }
        }
        return null;
    }

    static String findMatchingPresetId(RamblerWaveformSettings.SettingsSnapshot snapshot) {
        if (snapshot == null) {
            return null;
        }
        for (WaveformPreset preset : WAVEFORM_PRESETS) {
            RamblerWaveformSettings.SettingsSnapshot p = preset.snapshot;
            if (p.getListeningStyle().equals(snapshot.getListeningStyle())
                    && p.getProcessingStyle().equals(snapshot.getProcessingStyle())
                    && p.getListeningColorValue().equalsIgnoreCase(snapshot.getListeningColorValue())
                    && p.getProcessingColorValue().equalsIgnoreCase(snapshot.getProcessingColorValue())
                    && p.getGlowLook().equals(snapshot.getGlowLook())
                    && Math.abs(p.getDotSpacingDp() - snapshot.getDotSpacingDp()) < 0.05f
                    && Math.abs(p.getGlowIntensity() - snapshot.getGlowIntensity()) < 0.05f
                    && Math.abs(p.getVoiceResponse() - snapshot.getVoiceResponse()) < 0.05f) {
                return preset.id;
            }
        }
        return null;
    }

    static List<SettingSearchItem> allSearchableSettings() {
        return allSearchableSettings(null);
    }

    static List<SettingSearchItem> allSearchableSettings(Context context) {
        List<SettingSearchItem> items = new ArrayList<SettingSearchItem>();
        String hubLabel = RamblerText.get(context, R.string.rambler_section_hub_short);

        items.add(new SettingSearchItem(
                KEY_TRY_SANDBOX, null, null, hubLabel,
                RamblerText.get(context, R.string.rambler_hub_sandbox_title),
                RamblerText.get(context, R.string.rambler_cat_sandbox_summary),
                "sandbox test try practice dictation microphone search bar ime "
                            + "песочница проверить пісочниця",
                RamblerUiKit.IconType.SANDBOX));

        items.add(new SettingSearchItem(
                KEY_UI_LANGUAGE, null, null, hubLabel,
                RamblerText.get(context, R.string.rambler_ui_language_title),
                RamblerText.get(context, R.string.rambler_ui_language_summary),
                RamblerText.get(context, R.string.rambler_ui_language_search_keywords),
                RamblerUiKit.IconType.LANGUAGE));

        items.add(new SettingSearchItem(
                KEY_UI_ACCENT_COLOR, null, null, hubLabel,
                RamblerText.get(context, R.string.rambler_ui_accent_title),
                RamblerText.get(context, R.string.rambler_ui_accent_summary),
                "accent color theme colour palette material you monet hex monochrome blue teal violet rose amber "
                        + "цвет акцента тема палитра колір акценту 強調色 主題顏色",
                RamblerUiKit.IconType.PALETTE));

        items.add(new SettingSearchItem(
                KEY_REPORT_PROBLEM, null, null, hubLabel,
                RamblerText.get(context, R.string.rambler_report_title),
                RamblerText.get(context, R.string.rambler_report_summary),
                "report a problem bug debug log logs diagnostics support issue help broken "
                        + "сообщить о проблеме повідомити про проблему 回報問題",
                RamblerUiKit.IconType.HELP));

        if (RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
            String sec = RamblerEnhancementsActivity.SECTION_LOCAL_ASR;
            String secLabel = RamblerText.get(context, R.string.rambler_section_local_asr);
            items.add(new SettingSearchItem(
                    "local_asr_engine", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_local_asr_engine_header),
                    RamblerText.get(context, R.string.rambler_hub_local_asr_summary),
                    "local offline tinyasr telegram asr voice engine speech model on-device private "
                            + "offline dictation without internet локальный офлайн тиниаср локальний "
                            + "офлайн-диктовка без интернета офлайн-диктування без інтернету 離線聽寫 不需網路",
                    RamblerUiKit.IconType.LOCAL_VOICE));
            items.add(new SettingSearchItem(
                    "local_asr_mic_swipe", "local_asr_engine", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_local_asr_mic_swipe_title),
                    RamblerText.get(context, R.string.rambler_local_asr_mic_swipe_summary),
                    "swipe mic microphone up down switch toggle online offline automatic engine "
                            + "свайп микрофон вверх вниз переключить свайп мікрофон вгору вниз перемкнути "
                            + "滑動 麥克風 切換 線上 離線",
                    RamblerUiKit.IconType.LOCAL_VOICE));
            items.add(new SettingSearchItem(
                    "local_asr_language", "local_asr_engine", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_local_asr_lang_title),
                    RamblerText.get(context, R.string.rambler_local_asr_lang_summary),
                    "spoken language offline tinyasr auto keyboard locale switch languages button "
                            + "bilingual two languages retry wrong language",
                    RamblerUiKit.IconType.LOCAL_VOICE));
            items.add(new SettingSearchItem(
                    "local_asr_suggest", "local_asr_language", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_local_asr_suggest_title),
                    RamblerText.format(context, R.string.rambler_local_asr_suggest_summary,
                            RamblerTinyAsrModels.LANGUAGE_CHECK.approxDownloadMb),
                    "detect language automatically auto-detect recognize spoken language offline",
                    RamblerUiKit.IconType.LOCAL_VOICE));
            items.add(new SettingSearchItem(
                    "local_asr_paragraphs", "local_asr_language", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_local_asr_paragraphs_title),
                    RamblerText.format(context, R.string.rambler_local_asr_paragraphs_summary,
                            RamblerTinyAsrModels.PARAGRAPHS.approxDownloadMb),
                    "paragraph line break new line blank line split long text offline "
                            + "абзац перенос строки абзац новий рядок 段落 換行",
                    RamblerUiKit.IconType.LOCAL_VOICE));
            items.add(new SettingSearchItem(
                    "local_asr_packs", "local_asr_engine", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_local_asr_packs_header),
                    RamblerText.get(context, R.string.rambler_local_asr_credit),
                    "download model pack language offline tinyasr delete storage",
                    RamblerUiKit.IconType.LOCAL_VOICE));
        }

        if (RamblerDynamicConfig.FEATURE_LIVE_PREVIEW) {
            String sec = RamblerEnhancementsActivity.SECTION_LIVE_PREVIEW;
            String secLabel = RamblerText.get(context, R.string.rambler_section_live_preview);
            items.add(new SettingSearchItem(
                    "live_transcription_preview", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_beh_live_preview_title),
                    RamblerText.get(context, R.string.rambler_beh_live_preview_summary),
                    "live preview partial interim streaming faint text box transcript captions experimental",
                    RamblerUiKit.IconType.LIVE_PREVIEW));
            items.add(new SettingSearchItem(
                    "live_preview_style", "live_transcription_preview", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_lp_style_title),
                    RamblerText.get(context, R.string.rambler_lp_style_pill_desc),
                    "floating pill docked bar caption strip appearance style",
                    RamblerUiKit.IconType.LIVE_PREVIEW));
            items.add(new SettingSearchItem(
                    "live_preview_lines", "live_transcription_preview", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_lp_lines_title),
                    RamblerText.get(context, R.string.rambler_lp_lines_two_desc),
                    "compact 1 line 2 lines height ticker landscape",
                    RamblerUiKit.IconType.LIVE_PREVIEW));
            items.add(new SettingSearchItem(
                    "live_preview_language", "live_transcription_preview", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_lp_lang_title),
                    RamblerText.get(context, R.string.rambler_lp_lang_fast_desc),
                    "multilingual auto detect language fast keyboard recognizer",
                    RamblerUiKit.IconType.LIVE_PREVIEW));
            items.add(new SettingSearchItem(
                    "live_preview_show_waiting", "live_transcription_preview", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_lp_waiting_title),
                    RamblerText.get(context, R.string.rambler_lp_waiting_summary),
                    "instant listening indicator waiting wave coral red",
                    RamblerUiKit.IconType.LIVE_PREVIEW));
            items.add(new SettingSearchItem(
                    "live_preview_active_badges", "live_transcription_preview", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_lp_badges_title),
                    RamblerText.get(context, R.string.rambler_lp_badges_summary),
                    "active rule translation badge pill style indicator live preview",
                    RamblerUiKit.IconType.LIVE_PREVIEW));
        }

        if (RamblerDynamicConfig.FEATURE_WAVEFORM) {
            String sec = RamblerEnhancementsActivity.SECTION_WAVEFORM;
            String secLabel = RamblerText.get(context, R.string.rambler_section_waveform);
            items.add(new SettingSearchItem(
                    "waveform_presets", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_cat_presets_title),
                    RamblerText.get(context, R.string.rambler_cat_presets_summary),
                    "preset theme look style pearl ocean amber neon minimal "
                            + "waveform animation presets пресеты шаблони анимация волны анімація хвилі",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "listening_animation", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_wf_row_listening_title),
                    RamblerText.get(context, R.string.rambler_cat_listening_summary),
                    "waveform speaking animation scope wave stock bar "
                            + "прослушивание прослуховування",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "processing_animation", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_wf_row_processing_title),
                    RamblerText.get(context, R.string.rambler_cat_processing_summary),
                    "transcribing loading commit flow pulse sweep",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "listening_color", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_wf_row_listening_color_title),
                    RamblerText.get(context, R.string.rambler_wf_row_listening_color_summary),
                    "color palette tint hex custom speaking",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "processing_color", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_wf_row_processing_color_title),
                    RamblerText.get(context, R.string.rambler_wf_row_processing_color_summary),
                    "color palette tint hex custom loading",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "hex_tuning", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_wf_row_tuning_title),
                    RamblerText.get(context, R.string.rambler_wf_row_tuning_summary),
                    "halo glow spacing sensitivity slider tuning "
                            + "hex waveform шаг отклик",
                    RamblerUiKit.IconType.WAVEFORM));
        }

        if (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            String sec = RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS;
            String secLabel = RamblerText.get(context, R.string.rambler_section_custom_instructions);
            items.add(new SettingSearchItem(
                    "default_instruction", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_ci_row_default_title),
                    RamblerText.get(context, R.string.rambler_cat_default_instr_summary),
                    "prompt style tone grammar system instruction template",
                    RamblerUiKit.IconType.INSTRUCTIONS));
            items.add(new SettingSearchItem(
                    "app_rules", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_ci_sec_app_rules),
                    RamblerText.get(context, R.string.rambler_cat_app_rules_summary),
                    "per app rule override chat slack gmail whatsapp casual email",
                    RamblerUiKit.IconType.INSTRUCTIONS));
            items.add(new SettingSearchItem(
                    "locale_rules", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_cat_locale_rules_title),
                    RamblerText.get(context, R.string.rambler_cat_locale_rules_summary),
                    "language locale british spelling bilingual",
                    RamblerUiKit.IconType.INSTRUCTIONS));
            items.add(new SettingSearchItem(
                    "disabled_apps", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_ci_row_disabled_title),
                    RamblerText.get(context, R.string.rambler_cat_disabled_apps_summary),
                    "exclude blacklist turn off apps",
                    RamblerUiKit.IconType.INSTRUCTIONS));
        }

        if (RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            String sec = RamblerEnhancementsActivity.SECTION_WRITING_TOOLS;
            String secLabel = RamblerText.get(context, R.string.rambler_section_writing_tools);
            items.add(new SettingSearchItem(
                    "writing_tools_saved_prompts_bar", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_wt_row_bar_title),
                    RamblerText.get(context, R.string.rambler_cat_wt_bar_summary),
                    "ai rewrite ai write chips quick bar star bookmark describe your edit",
                    RamblerUiKit.IconType.AI_REWRITE));
            items.add(new SettingSearchItem(
                    "writing_tools_main_placement", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_wt_row_placement_title),
                    RamblerText.get(context, R.string.rambler_cat_wt_placement_summary),
                    "ai rewrite saved prompt position order bar built-in styles",
                    RamblerUiKit.IconType.AI_REWRITE));
            items.add(new SettingSearchItem(
                    "writing_tools_saved_prompts", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_cat_wt_saved_title),
                    RamblerText.get(context, R.string.rambler_cat_wt_saved_summary),
                    "saved prompts custom instructions presets manage ai rewrite ai write chips",
                    RamblerUiKit.IconType.AI_REWRITE));
            items.add(new SettingSearchItem(
                    "writing_tools_byok_config", "writing_tools_byok_enabled", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_hub_byok_title),
                    RamblerText.get(context, R.string.rambler_cat_wt_byok_summary),
                    "byok api key groq qwen gemini openai openrouter ollama custom llm translate long text ai rewrite ai service provider backup failover fallback rate limit multiple keys second key",
                    RamblerUiKit.IconType.LLM_API));
        }

        {
            String sec = RamblerEnhancementsActivity.SECTION_BEHAVIOR;
            String secLabel = RamblerText.get(context, R.string.rambler_section_behavior);
            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                items.add(new SettingSearchItem(
                        "append_only", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_append_title),
                        RamblerText.get(context, R.string.rambler_cat_append_summary),
                        "append overwrite rewrite cursor insert append only append-only add new words only never rewrite",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "cursor_editing", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_cursor_title),
                        RamblerText.get(context, R.string.rambler_cat_cursor_summary),
                        "selection edit mid-text cursor-aware editing",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "smart_cursor", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_smart_cursor_title),
                        RamblerText.get(context, R.string.rambler_cat_smart_cursor_summary),
                        "caret position cursor edit "
                            + "умный розумний",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "reselect_after_edit", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_reselect_title),
                        RamblerText.get(context, R.string.rambler_cat_reselect_summary),
                        "highlight chain selection",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                    || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                items.add(new SettingSearchItem(
                        "keep_transcript_undo", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_keep_undo_title),
                        RamblerText.get(context, R.string.rambler_cat_keep_undo_summary),
                        "revert undo raw transcript",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
                items.add(new SettingSearchItem(
                        "app_context", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_app_ctx_title),
                        RamblerText.get(context, R.string.rambler_cat_app_ctx_summary),
                        "context hint field tone",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                items.add(new SettingSearchItem(
                        "strip_trailing_period", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_strip_period_title),
                        RamblerText.get(context, R.string.rambler_cat_strip_period_summary),
                        "punctuation dot period casual",
                        RamblerUiKit.IconType.BEHAVIOR));
                if (RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
                    items.add(new SettingSearchItem(
                            "minimize_keyboard_button", null, sec, secLabel,
                            RamblerText.get(context, R.string.rambler_beh_minimize_btn_title),
                            RamblerText.get(context, R.string.rambler_cat_minimize_summary),
                            "minimize collapse hide keyboard arrow chevron compact bar fold screen space",
                            RamblerUiKit.IconType.BEHAVIOR));
                }
                if (RamblerDynamicConfig.FEATURE_ROTATION_GRACE) {
                    items.add(new SettingSearchItem(
                            "survive_screen_rotation", null, sec, secLabel,
                            RamblerText.get(context, R.string.rambler_beh_rotation_title),
                            RamblerText.get(context, R.string.rambler_cat_rotation_summary),
                            "orientation rotate portrait landscape reconnect "
                            + "survive screen rotation переживать зберігати",
                            RamblerUiKit.IconType.BEHAVIOR));
                    items.add(new SettingSearchItem(
                            "rescue_detached_transcript", null, sec, secLabel,
                            RamblerText.get(context, R.string.rambler_beh_rescue_title),
                            RamblerText.get(context, R.string.rambler_cat_rescue_summary),
                            "clipboard rescue copy transcript detached rotation",
                            RamblerUiKit.IconType.BEHAVIOR));
                }
                items.add(new SettingSearchItem(
                        "dictation_haptics", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_haptics_title),
                        RamblerText.get(context, R.string.rambler_cat_haptics_summary),
                        "vibration vibrate tactile feedback haptic haptics buzz",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "dictation_sounds", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_sounds_title),
                        RamblerText.get(context, R.string.rambler_cat_sounds_summary),
                        "audio chime beep tone sound",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "sound_style", "dictation_sounds", sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_sound_style_title),
                        RamblerText.get(context, R.string.rambler_cat_sound_style_summary),
                        "soft click wood thock classic chime audio sound",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "sound_volume", "dictation_sounds", sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_sound_volume_title),
                        RamblerText.get(context, R.string.rambler_cat_sound_volume_summary),
                        "loudness quiet loud subtle balanced crisp audio volume",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "headphones_only", "dictation_sounds", sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_headphones_title),
                        RamblerText.get(context, R.string.rambler_cat_headphones_summary),
                        "earbuds bluetooth speaker silent audio",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "auto_parallel_retry", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_retry_title),
                        RamblerText.get(context, R.string.rambler_cat_retry_summary),
                        "network offline flaky wifi 5g retry buffer "
                            + "parallel",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "max_duration", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_duration_title),
                        RamblerText.get(context, R.string.rambler_cat_duration_summary),
                        "timeout length minutes seconds long recording "
                            + "max session duration",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            items.add(new SettingSearchItem(
                    "toolbar_button", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_beh_toolbar_title),
                    RamblerText.get(context, R.string.rambler_cat_toolbar_summary),
                    "pin shortcut toolbar icon quick access",
                    RamblerUiKit.IconType.BEHAVIOR));
            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                    || RamblerDynamicConfig.FEATURE_LOCAL_TINYASR) {
                items.add(new SettingSearchItem(
                        "swap_toolbar_mic_menu", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_swap_mic_menu_title),
                        RamblerText.get(context, R.string.rambler_beh_swap_mic_menu_summary),
                        "swap move mic microphone left right four dots menu toolbar position "
                                + "left-handed поменять микрофон меню слева справа "
                                + "поміняти мікрофон меню ліворуч праворуч 交換 麥克風 選單 左邊 右邊",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            items.add(new SettingSearchItem(
                    "spacebar_long_press", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_beh_spacebar_title),
                    RamblerText.get(context, R.string.rambler_cat_spacebar_summary),
                    "spacebar hold ptt push to talk trigger",
                    RamblerUiKit.IconType.BEHAVIOR));
            items.add(new SettingSearchItem(
                    "spacebar_mode", "spacebar_long_press", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_beh_spacebar_mode_title),
                    RamblerText.get(context, R.string.rambler_cat_spacebar_mode_summary),
                    "hybrid hold toggle ptt spacebar "
                            + "smart hands-free trigger mode гибрид переключатель гібрид перемикач",
                    RamblerUiKit.IconType.BEHAVIOR));
            items.add(new SettingSearchItem(
                    "spacebar_gestures", "spacebar_long_press", sec, secLabel,
                    RamblerText.get(context, R.string.rambler_beh_spacebar_gestures_title),
                    RamblerText.get(context, R.string.rambler_cat_spacebar_gestures_summary),
                    "swipe left cancel up lock dim keys spacebar gesture "
                            + "фиксация закрепить фіксація закріпити",
                    RamblerUiKit.IconType.BEHAVIOR));
            if (RamblerDynamicConfig.FEATURE_PAUSE_RESUME) {
                items.add(new SettingSearchItem(
                        "pause_resume_dictation", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_beh_pause_resume_title),
                        RamblerText.get(context, R.string.rambler_beh_pause_resume_summary),
                        "pause resume dictation experimental opus",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "pause_transcript_peek", "pause_resume_dictation", sec, secLabel,
                        RamblerText.get(context, R.string.rambler_pause_peek_title),
                        RamblerText.get(context, R.string.rambler_pause_peek_summary),
                        "pause bar transcript peek captured text words snippet",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            String sec = RamblerEnhancementsActivity.SECTION_PRODUCTIVITY;
            String secLabel = RamblerText.get(context, R.string.rambler_section_productivity);
            items.add(new SettingSearchItem(
                    "voice_send", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_prod_voice_send_title),
                    RamblerText.get(context, R.string.rambler_cat_voice_send_summary),
                    "send message hands free suffix trigger "
                            + "voice триггер тригер",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "voice_search", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_prod_voice_search_title),
                    RamblerText.get(context, R.string.rambler_cat_voice_search_summary),
                    "search query hands free suffix trigger "
                            + "voice триггер тригер",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "search_strip_period", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_prod_search_strip_title),
                    RamblerText.get(context, R.string.rambler_cat_search_strip_summary),
                    "browser url dot period search bar "
                            + "auto-strip автоудаление автовидалення",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "auto_search", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_prod_auto_search_title),
                    RamblerText.get(context, R.string.rambler_cat_auto_search_summary),
                    "chrome youtube auto submit search apps "
                            + "auto-search commit автопоиск автопошук",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "voice_snippets", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_prod_sec_snippets),
                    RamblerText.get(context, R.string.rambler_cat_snippets_summary),
                    "macros templates email link calendar shortcut expansion "
                            + "voice snippets сниппеты сніпети " + OLD_ACTIONS_NAMES,
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "voice_translate", null, RamblerEnhancementsActivity.SECTION_POST_AI,
                    RamblerText.get(context, R.string.rambler_section_post_ai),
                    RamblerText.get(context, R.string.rambler_pd_translate_enable_title),
                    RamblerText.get(context, R.string.rambler_cat_translate_summary),
                    "translate language hindi english french spanish bilingual ai post post-processing post processing ai actions",
                    RamblerUiKit.IconType.AI_ACTIONS));
            items.add(new SettingSearchItem(
                    "custom_post_prompts", null, RamblerEnhancementsActivity.SECTION_POST_AI,
                    RamblerText.get(context, R.string.rambler_section_post_ai),
                    RamblerText.get(context, R.string.rambler_pd_cp_enable_title),
                    RamblerText.get(context, R.string.rambler_cat_templates_summary),
                    "custom prompt post ai rewrite bullet points email meeting summary trigger post-processing post processing ai actions",
                    RamblerUiKit.IconType.AI_ACTIONS));
            items.add(new SettingSearchItem(
                    "spoken_templates", null, RamblerEnhancementsActivity.SECTION_POST_AI,
                    RamblerText.get(context, R.string.rambler_section_post_ai),
                    RamblerText.get(context, R.string.rambler_pd_templates_enable_title),
                    RamblerText.get(context, R.string.rambler_pd_templates_enable_summary),
                    "dynamic templates placeholders meeting summary stand-up bug report trigger",
                    RamblerUiKit.IconType.AI_ACTIONS));
            items.add(new SettingSearchItem(
                    "post_action_chips", null, RamblerEnhancementsActivity.SECTION_POST_AI,
                    RamblerText.get(context, R.string.rambler_section_post_ai),
                    RamblerText.get(context, R.string.rambler_pd_chips_enable_title),
                    RamblerText.get(context, R.string.rambler_cat_chips_summary),
                    "quick action chips toolbar button on demand sticky post dictation translate polish shorten undo pill bar post-processing post processing ai actions",
                    RamblerUiKit.IconType.AI_ACTIONS));
            items.add(new SettingSearchItem(
                    "post_action_bar_countdown", "post_action_chips", RamblerEnhancementsActivity.SECTION_POST_AI,
                    RamblerText.get(context, R.string.rambler_section_post_ai),
                    RamblerText.get(context, R.string.rambler_pd_countdown_title),
                    RamblerText.get(context, R.string.rambler_pd_countdown_summary),
                    "countdown timer hairline progress bar swipe down dismiss quick actions",
                    RamblerUiKit.IconType.AI_ACTIONS));
        }

        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            String sec = RamblerEnhancementsActivity.SECTION_DICTIONARY;
            String secLabel = RamblerText.get(context, R.string.rambler_section_dictionary);
            if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                items.add(new SettingSearchItem(
                        "use_dictionary", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_dict_use_title),
                        RamblerText.get(context, R.string.rambler_dict_use_summary),
                        "vocabulary jargon custom use dictionary words muse_stats muse " + OLD_DICTIONARY_NAMES,
                        RamblerUiKit.IconType.DICTIONARY));
                items.add(new SettingSearchItem(
                        "stored_words", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_cat_stored_words_title),
                        RamblerText.get(context, R.string.rambler_cat_stored_words_summary),
                        "add stored words import export txt list muse_stats muse " + OLD_DICTIONARY_NAMES,
                        RamblerUiKit.IconType.DICTIONARY));
            }
            items.add(new SettingSearchItem(
                    "strict_guard", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_dict_strict_title),
                    RamblerText.get(context, R.string.rambler_cat_strict_guard_summary),
                    "false positive phonetic accuracy guard "
                            + "strict word",
                    RamblerUiKit.IconType.DICTIONARY));
            items.add(new SettingSearchItem(
                    "dual_stream", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_dict_dual_title),
                    RamblerText.get(context, R.string.rambler_cat_dual_stream_summary),
                    "experimental accuracy phonetic arbitration dual-stream dual stream double check names",
                    RamblerUiKit.IconType.DICTIONARY));
            if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                items.add(new SettingSearchItem(
                        "auto_sync_contacts", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_dict_auto_sync_title),
                        RamblerText.get(context, R.string.rambler_cat_auto_sync_summary),
                        "people contacts address book auto sync disable stop "
                            + "auto-sync автосинхронизация автосинхронізація",
                        RamblerUiKit.IconType.DICTIONARY));
                items.add(new SettingSearchItem(
                        "sync_contacts", null, sec, secLabel,
                        RamblerText.get(context, R.string.rambler_dict_sync_now_title),
                        RamblerText.get(context, R.string.rambler_cat_sync_contacts_summary),
                        "people contacts address book sync "
                            + "синхронизировать синхронізувати",
                        RamblerUiKit.IconType.DICTIONARY));
            }
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            String sec = RamblerEnhancementsActivity.SECTION_DICTIONARY;
            String secLabel = RamblerText.get(context, R.string.rambler_section_dictionary);
            items.add(new SettingSearchItem(
                    "auto_learn", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_prod_autolearn_title),
                    RamblerText.get(context, R.string.rambler_cat_autolearn_summary),
                    "beta correction learning typos fix "
                            + "auto-learn автообучение автонавчання "
                            + OLD_ACTIONS_NAMES,
                    RamblerUiKit.IconType.DICTIONARY));
            items.add(new SettingSearchItem(
                    "find_replace", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_prod_sec_replace),
                    RamblerText.get(context, R.string.rambler_cat_replace_summary),
                    "regex substitution replace spelling "
                            + "find & replace поиск и замена пошук і заміна "
                            + OLD_ACTIONS_NAMES,
                    RamblerUiKit.IconType.DICTIONARY));
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            String sec = RamblerEnhancementsActivity.SECTION_HISTORY;
            String secLabel = RamblerText.get(context, R.string.rambler_section_history);
            items.add(new SettingSearchItem(
                    "dictation_stats", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_stats_card_title),
                    RamblerText.get(context, R.string.rambler_cat_stats_summary),
                    "wpm speed metrics analytics typing baseline latency cloud average wait",
                    RamblerUiKit.IconType.HISTORY));
            items.add(new SettingSearchItem(
                    "dictation_history", null, sec, secLabel,
                    RamblerText.get(context, R.string.rambler_section_history_list),
                    RamblerText.get(context, R.string.rambler_cat_history_summary),
                    "recent log transcripts undo delete history "
                            + "view local",
                    RamblerUiKit.IconType.HISTORY));
        }

        items.add(new SettingSearchItem(
                "backup_export", null, RamblerEnhancementsActivity.SECTION_BACKUP,
                RamblerText.get(context, R.string.rambler_section_backup),
                RamblerText.get(context, R.string.rambler_cat_backup_title),
                RamblerText.get(context, R.string.rambler_cat_backup_summary),
                "json restore transfer export import backup "
                            + "экспорт импорт експорт імпорт",
                RamblerUiKit.IconType.BACKUP));

        return items;
    }

    static List<SettingSearchItem> filterSettings(String rawQuery) {
        return filterSettings(null, rawQuery);
    }

    static List<SettingSearchItem> filterSettings(Context context, String rawQuery) {
        List<SettingSearchItem> items = allSearchableSettings(context);
        List<SettingSearchItem> results = new ArrayList<SettingSearchItem>();
        for (RamblerSettingsSearch.Match match
                : RamblerSettingsSearch.find(RamblerSettingsSearch.fromCatalog(items), rawQuery).matches) {
            for (SettingSearchItem item : items) {
                if (item.key.equals(match.entry.key)) {
                    results.add(item);
                    break;
                }
            }
        }
        return results;
    }
}
