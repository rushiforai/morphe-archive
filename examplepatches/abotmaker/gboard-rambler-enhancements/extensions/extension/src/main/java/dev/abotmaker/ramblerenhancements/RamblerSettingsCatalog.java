package dev.abotmaker.ramblerenhancements;

import android.graphics.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Curated 1-tap waveform presets and full searchable settings index for the Hub search bar.
 */
final class RamblerSettingsCatalog {
    static final String KEY_TRY_SANDBOX = "try_sandbox";

    static final class WaveformPreset {
        final String id;
        final String label;
        final int dotColor;
        final RamblerWaveformSettings.SettingsSnapshot snapshot;

        WaveformPreset(
                String id,
                String label,
                int dotColor,
                RamblerWaveformSettings.SettingsSnapshot snapshot) {
            this.id = id;
            this.label = label;
            this.dotColor = dotColor;
            this.snapshot = snapshot;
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
        List<SettingSearchItem> items = new ArrayList<SettingSearchItem>();

        items.add(new SettingSearchItem(
                KEY_TRY_SANDBOX, null, null, "Hub",
                "Try Rambler here",
                "Interactive dictation sandbox & Search bar mode tester inside Settings.",
                "sandbox test try practice dictation microphone search bar ime",
                RamblerUiKit.IconType.SANDBOX));

        if (RamblerDynamicConfig.FEATURE_WAVEFORM) {
            String sec = RamblerEnhancementsActivity.SECTION_WAVEFORM;
            String secLabel = "Waveform animation";
            items.add(new SettingSearchItem(
                    "waveform_presets", null, sec, secLabel,
                    "Waveform presets",
                    "1-tap Hex Pearl, Ocean Glow, Amber Warmth, Neon Matrix, and Minimal themes.",
                    "preset theme look style pearl ocean amber neon minimal",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "listening_animation", null, sec, secLabel,
                    "Listening animation",
                    "Choose Hex Dot Scope, Hex Android Wave, or Gboard Default.",
                    "waveform speaking animation scope wave stock bar",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "processing_animation", null, sec, secLabel,
                    "Processing animation",
                    "Choose Flow, Pulse, or Sweep while Rambler transcribes.",
                    "transcribing loading commit flow pulse sweep",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "listening_color", null, sec, secLabel,
                    "Listening color",
                    "Waveform color shown while you speak.",
                    "color palette tint hex custom speaking",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "processing_color", null, sec, secLabel,
                    "Processing color",
                    "Animation color shown while Rambler transcribes.",
                    "color palette tint hex custom loading",
                    RamblerUiKit.IconType.WAVEFORM));
            items.add(new SettingSearchItem(
                    "hex_tuning", null, sec, secLabel,
                    "Hex tuning",
                    "Glow style (Strip trace or iOS halo), dot spacing, glow strength, and voice response.",
                    "halo glow spacing sensitivity slider tuning",
                    RamblerUiKit.IconType.WAVEFORM));
        }

        if (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            String sec = RamblerEnhancementsActivity.SECTION_CUSTOM_INSTRUCTIONS;
            String secLabel = "Instructions & app rules";
            items.add(new SettingSearchItem(
                    "default_instruction", null, sec, secLabel,
                    "Default instruction",
                    "Fallback custom prompt applied in apps without a matching rule.",
                    "prompt style tone grammar system instruction template",
                    RamblerUiKit.IconType.INSTRUCTIONS));
            if (RamblerDynamicConfig.FEATURE_SCRIPT_OUTPUT) {
                items.add(new SettingSearchItem(
                        "output_script", null, sec, secLabel,
                        "Prefer native Indic script (Experimental)",
                        "Very unstable. Native-script output is not guaranteed.",
                        "language Devanagari Hindi Bengali Hinglish romanization transliteration",
                        RamblerUiKit.IconType.INSTRUCTIONS));
            }
            items.add(new SettingSearchItem(
                    "app_rules", null, sec, secLabel,
                    "Per-app rules & behavior overrides",
                    "Named custom instructions and behavior overrides for chosen apps.",
                    "per app rule override chat slack gmail whatsapp casual email",
                    RamblerUiKit.IconType.INSTRUCTIONS));
            items.add(new SettingSearchItem(
                    "locale_rules", null, sec, secLabel,
                    "Per-language rules",
                    "Automatic tone or spelling instructions by keyboard locale (en-gb, es, de, ja).",
                    "language locale british spelling bilingual",
                    RamblerUiKit.IconType.INSTRUCTIONS));
            items.add(new SettingSearchItem(
                    "disabled_apps", null, sec, secLabel,
                    "Disabled apps",
                    "Never send any custom instructions in selected apps.",
                    "exclude blacklist turn off apps",
                    RamblerUiKit.IconType.INSTRUCTIONS));
        }

        if (RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            String sec = RamblerEnhancementsActivity.SECTION_WRITING_TOOLS;
            String secLabel = "AI Rewrite enhancements";
            items.add(new SettingSearchItem(
                    "writing_tools_prompt_fix", null, sec, secLabel,
                    "Fix \"Describe your edit\" (v10)",
                    "Repairs Gboard Writing Tools V2 server prompt formatting and <DRAFT> recovery.",
                    "ai rewrite ai write writing tools describe your edit v10 prompt fix jarvis",
                    RamblerUiKit.IconType.AI_REWRITE));
            items.add(new SettingSearchItem(
                    "writing_tools_saved_prompts_bar", null, sec, secLabel,
                    "Show saved prompts on AI Rewrite bar",
                    "Show quick-tap saved instruction chips and a save star button in AI Rewrite.",
                    "ai rewrite ai write chips quick bar star bookmark describe your edit",
                    RamblerUiKit.IconType.AI_REWRITE));
            items.add(new SettingSearchItem(
                    "writing_tools_main_placement", null, sec, secLabel,
                    "Saved prompt position on AI Rewrite bar",
                    "Choose where saved prompts appear relative to built-in AI Rewrite styles.",
                    "ai rewrite saved prompt position order bar built-in styles",
                    RamblerUiKit.IconType.AI_REWRITE));
            items.add(new SettingSearchItem(
                    "writing_tools_saved_prompts", null, sec, secLabel,
                    "Saved AI Rewrite prompts",
                    "Add, edit, reorder, or delete custom edit instructions shown in AI Rewrite.",
                    "saved prompts custom instructions presets manage ai rewrite ai write chips",
                    RamblerUiKit.IconType.AI_REWRITE));
            items.add(new SettingSearchItem(
                    "writing_tools_byok_config", "writing_tools_byok_enabled", sec, secLabel,
                    "Custom LLM API (BYOK)",
                    "Use Groq, Gemini, OpenRouter, OpenAI, or Ollama for AI Rewrite.",
                    "byok api key groq qwen gemini openai openrouter ollama custom llm translate long text ai rewrite",
                    RamblerUiKit.IconType.LLM_API));
        }

        if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_APP_CONTEXT
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            String sec = RamblerEnhancementsActivity.SECTION_BEHAVIOR;
            String secLabel = "Dictation & reliability";
            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                items.add(new SettingSearchItem(
                        "append_only", null, sec, secLabel,
                        "Append-only dictation",
                        "Insert new speech purely at the cursor instead of rewriting earlier words.",
                        "append overwrite rewrite cursor insert",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "cursor_editing", null, sec, secLabel,
                        "Cursor-aware editing",
                        "Send text after the cursor and enable selected-text spoken edits.",
                        "selection edit mid-text cursor",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "smart_cursor", null, sec, secLabel,
                        "Smart cursor after edit",
                        "Place the cursor right after changed words instead of jumping to the end.",
                        "caret position cursor edit",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "reselect_after_edit", null, sec, secLabel,
                        "Re-select after edit",
                        "Keep edited text highlighted for chained voice edits.",
                        "highlight chain selection",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            if (RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                    || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                items.add(new SettingSearchItem(
                        "keep_transcript_undo", null, sec, secLabel,
                        "Keep transcript on undo",
                        "Toggle Undo back and forth between Full transcript and Cleaned up.",
                        "revert undo raw transcript",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            if (RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
                items.add(new SettingSearchItem(
                        "app_context", null, sec, secLabel,
                        "App context",
                        "Share active app name, input type, and field hint so Rambler adapts tone.",
                        "context hint field tone",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                items.add(new SettingSearchItem(
                        "strip_trailing_period", null, sec, secLabel,
                        "Strip trailing period",
                        "Remove the final period on casual dictations while keeping abbreviations.",
                        "punctuation dot period casual",
                        RamblerUiKit.IconType.BEHAVIOR));
                if (RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
                    items.add(new SettingSearchItem(
                            "minimize_keyboard_button", null, sec, secLabel,
                            "Minimize keyboard button on Rambler bar",
                            "Show a downward arrow on the left of the Rambler bar to collapse the keyboard while dictating.",
                            "minimize collapse hide keyboard arrow chevron compact bar fold screen space",
                            RamblerUiKit.IconType.BEHAVIOR));
                }
                if (RamblerDynamicConfig.FEATURE_ROTATION_GRACE) {
                    items.add(new SettingSearchItem(
                            "survive_screen_rotation", null, sec, secLabel,
                            "Survive screen rotation",
                            "Give active dictation 2.5 seconds to reconnect when the keyboard detaches.",
                            "orientation rotate portrait landscape reconnect",
                            RamblerUiKit.IconType.BEHAVIOR));
                    items.add(new SettingSearchItem(
                            "rescue_detached_transcript", null, sec, secLabel,
                            "Rescue detached transcript to clipboard",
                            "Copy the finalized transcript if the original text field stays detached.",
                            "clipboard rescue copy transcript detached rotation",
                            RamblerUiKit.IconType.BEHAVIOR));
                }
                items.add(new SettingSearchItem(
                        "dictation_haptics", null, sec, secLabel,
                        "Dictation haptics",
                        "Crisp tactile cues when Rambler starts, stops, cancels, or finishes.",
                        "vibration vibrate tactile feedback",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "dictation_sounds", null, sec, secLabel,
                        "Dictation sounds",
                        "Custom Start & Commit audio cues replacing Gboard's stock mic beep.",
                        "audio chime beep tone sound",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "sound_style", "dictation_sounds", sec, secLabel,
                        "Sound style",
                        "Choose Soft, Click, Wood, Thock, or Classic audio cues.",
                        "soft click wood thock classic chime audio sound",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "sound_volume", "dictation_sounds", sec, secLabel,
                        "Sound volume",
                        "Choose Subtle, Balanced, or Crisp cue volume.",
                        "loudness quiet loud subtle balanced crisp audio volume",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "headphones_only", "dictation_sounds", sec, secLabel,
                        "Headphones & earbuds only",
                        "Only play dictation sounds over wired or Bluetooth headphones/earbuds.",
                        "earbuds bluetooth speaker silent audio",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "auto_parallel_retry", null, sec, secLabel,
                        "Auto parallel retry (flaky networks)",
                        "Buffer PCM audio locally and silently retry when Wi-Fi or 5G drops.",
                        "network offline flaky wifi 5g retry buffer",
                        RamblerUiKit.IconType.BEHAVIOR));
                items.add(new SettingSearchItem(
                        "max_duration", null, sec, secLabel,
                        "Max dictation duration",
                        "Override Rambler's session timeout for long voice dumps.",
                        "timeout length minutes seconds long recording",
                        RamblerUiKit.IconType.BEHAVIOR));
            }
            items.add(new SettingSearchItem(
                    "toolbar_button", null, sec, secLabel,
                    "Toolbar quick-access button",
                    "Adds a draggable Rambler button in Gboard's 4-dots toolbar menu.",
                    "pin shortcut toolbar icon quick access",
                    RamblerUiKit.IconType.BEHAVIOR));
            items.add(new SettingSearchItem(
                    "spacebar_long_press", null, sec, secLabel,
                    "Long-press spacebar for Rambler",
                    "Hold the spacebar stationary to trigger Rambler right under your thumb.",
                    "spacebar hold ptt push to talk trigger",
                    RamblerUiKit.IconType.BEHAVIOR));
            items.add(new SettingSearchItem(
                    "spacebar_mode", "spacebar_long_press", sec, secLabel,
                    "Spacebar trigger mode",
                    "Switch between Smart hybrid, Hold to talk, and Hands-free toggle.",
                    "hybrid hold toggle ptt spacebar",
                    RamblerUiKit.IconType.BEHAVIOR));
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            String sec = RamblerEnhancementsActivity.SECTION_PRODUCTIVITY;
            String secLabel = "Voice actions, snippets & replace";
            items.add(new SettingSearchItem(
                    "voice_send", null, sec, secLabel,
                    "Voice send suffix",
                    "Say a trigger phrase like \"hit send\" to insert and tap Send automatically.",
                    "send message hands free suffix trigger",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "voice_search", null, sec, secLabel,
                    "Voice search suffix",
                    "Say a trigger phrase like \"hit search\" to submit Search fields.",
                    "search query hands free suffix trigger",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "search_strip_period", null, sec, secLabel,
                    "Auto-strip period in search bars",
                    "Automatically remove trailing periods in Search bars and address bars.",
                    "browser url dot period search bar",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "auto_search", null, sec, secLabel,
                    "Auto-search on commit",
                    "Immediately submit Search bars after dictation finishes in chosen apps.",
                    "chrome youtube auto submit search apps",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "voice_snippets", null, sec, secLabel,
                    "Voice snippets",
                    "Expand spoken phrases into exact emails, URLs, handles, or templates.",
                    "macros templates email link calendar shortcut expansion",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "auto_learn", null, sec, secLabel,
                    "Auto-learn from my fixes",
                    "Automatically learn misheard words after you correct them twice.",
                    "beta correction learning typos fix",
                    RamblerUiKit.IconType.PRODUCTIVITY));
            items.add(new SettingSearchItem(
                    "find_replace", null, sec, secLabel,
                    "Find & replace",
                    "Automatically fix recurring misspellings with plain text or regex rules.",
                    "regex substitution replace spelling",
                    RamblerUiKit.IconType.PRODUCTIVITY));
        }

        if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            String sec = RamblerEnhancementsActivity.SECTION_DICTIONARY;
            String secLabel = "Voice dictionary & contacts";
            if (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
                items.add(new SettingSearchItem(
                        "use_dictionary", null, sec, secLabel,
                        "Use dictionary words",
                        "Send stored MUSE_STATS biasing words with every Rambler dictation.",
                        "vocabulary jargon custom words dictionary",
                        RamblerUiKit.IconType.DICTIONARY));
                items.add(new SettingSearchItem(
                        "stored_words", null, sec, secLabel,
                        "Stored words & import/export",
                        "Browse, add, import (.txt), or export your personal voice dictionary.",
                        "add words import export txt list",
                        RamblerUiKit.IconType.DICTIONARY));
            }
            items.add(new SettingSearchItem(
                    "strict_guard", null, sec, secLabel,
                    "Strict name & word guard",
                    "Require exact phonetic match before substituting contact or dictionary words.",
                    "false positive phonetic accuracy guard",
                    RamblerUiKit.IconType.DICTIONARY));
            items.add(new SettingSearchItem(
                    "dual_stream", null, sec, secLabel,
                    "Dual-stream phonetic arbitration",
                    "Run biased and unbiased recognition in parallel for cleaner name swaps.",
                    "experimental accuracy phonetic arbitration",
                    RamblerUiKit.IconType.DICTIONARY));
            if (RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                items.add(new SettingSearchItem(
                        "sync_contacts", null, sec, secLabel,
                        "Sync contact names",
                        "Seed up to 1,000 contact names into Rambler's voice dictionary.",
                        "people contacts address book sync",
                        RamblerUiKit.IconType.DICTIONARY));
            }
        }

        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            String sec = RamblerEnhancementsActivity.SECTION_HISTORY;
            String secLabel = "Dictation stats & history";
            items.add(new SettingSearchItem(
                    "dictation_stats", null, sec, secLabel,
                    "On-device dictation stats",
                    "Local WPM, cloud latency, words dictated, and estimated time saved.",
                    "wpm speed metrics analytics typing baseline",
                    RamblerUiKit.IconType.HISTORY));
            items.add(new SettingSearchItem(
                    "dictation_history", null, sec, secLabel,
                    "Dictation history",
                    "Browse, search, copy, fix & learn, or delete your last 50 dictations.",
                    "recent log transcripts undo delete history",
                    RamblerUiKit.IconType.HISTORY));
        }

        items.add(new SettingSearchItem(
                "backup_export", null, RamblerEnhancementsActivity.SECTION_BACKUP,
                "Backup & restore",
                "Export & import backup (.json)",
                "Save or restore all settings, rules, snippets, and dictionary words.",
                "json restore transfer export import backup",
                RamblerUiKit.IconType.BACKUP));

        return items;
    }

    static List<SettingSearchItem> filterSettings(String rawQuery) {
        if (rawQuery == null) {
            return Collections.emptyList();
        }
        String trimmed = rawQuery.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) {
            return Collections.emptyList();
        }
        String[] tokens = trimmed.split("\\s+");
        List<SettingSearchItem> titlePrefix = new ArrayList<SettingSearchItem>();
        List<SettingSearchItem> titleMatch = new ArrayList<SettingSearchItem>();
        List<SettingSearchItem> bodyMatch = new ArrayList<SettingSearchItem>();

        for (SettingSearchItem item : allSearchableSettings()) {
            String titleL = item.title.toLowerCase(Locale.ROOT);
            String haystack = titleL + " "
                    + item.summary.toLowerCase(Locale.ROOT) + " "
                    + item.keywords.toLowerCase(Locale.ROOT) + " "
                    + item.sectionLabel.toLowerCase(Locale.ROOT);
            boolean allMatched = true;
            for (String token : tokens) {
                if (!token.isEmpty() && !haystack.contains(token)) {
                    allMatched = false;
                    break;
                }
            }
            if (!allMatched) {
                continue;
            }
            if (titleL.startsWith(trimmed)) {
                titlePrefix.add(item);
            } else if (titleL.contains(trimmed)) {
                titleMatch.add(item);
            } else {
                bodyMatch.add(item);
            }
        }
        List<SettingSearchItem> results = new ArrayList<SettingSearchItem>(
                titlePrefix.size() + titleMatch.size() + bodyMatch.size());
        results.addAll(titlePrefix);
        results.addAll(titleMatch);
        results.addAll(bodyMatch);
        return results;
    }
}
