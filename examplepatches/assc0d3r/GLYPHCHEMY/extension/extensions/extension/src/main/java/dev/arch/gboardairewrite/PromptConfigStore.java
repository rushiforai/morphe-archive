package dev.arch.gboardairewrite;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Configuration store with Credential-Protected storage primary + Direct-Boot fallback
 * (matching {@code RamblerEnhancementsSettings} and {@code GboardPatchesSettings} so saved
 * Rambler prompts and toggles stay synchronized across settings UI and IME sessions).
 */
public final class PromptConfigStore {
    private static final String TAG = "GboardAiRewrite";

    public static final String PREF_FILE = "gboard_ai_rewrite_prefs";
    public static final String PREF_KEY_BUTTON_ENABLED = "pref_rewrite_button_enabled";
    public static final String PREF_KEY_MODE = "pref_rewrite_prompt_mode";
    public static final String PREF_KEY_RAMBLER_PROMPT_ID = "pref_rewrite_rambler_prompt_id";
    public static final String PREF_KEY_CUSTOM_PROMPT = "pref_rewrite_custom_prompt";
    public static final String PREF_KEY_REWRITE_BACKEND = "pref_rewrite_backend";
    public static final String PREF_KEY_REWRITE_STYLE = "pref_rewrite_style";
    public static final String PREF_KEY_AUTO_SEND_MODE = "pref_rewrite_auto_send_mode";
    public static final String PREF_KEY_LAST_ACTIVE_SEND_MODE = "pref_rewrite_last_active_send_mode";
    public static final String PREF_KEY_AUTO_SEND_DELAY_MS = "pref_rewrite_auto_send_delay_ms";
    public static final String PREF_KEY_TRANSLATE_LANGUAGE = "pref_rewrite_translate_language";
    public static final String PREF_KEY_SHOW_QUICK_PRESETS = "pref_rewrite_show_quick_presets";
    public static final String PREF_KEY_PRESET_AUTO_SEND = "pref_rewrite_preset_auto_send";
    public static final String PREF_KEY_HAPTIC_FEEDBACK = "pref_rewrite_haptic_feedback";
    public static final String PREF_KEY_TTS_SPEED_PERCENT = "pref_rewrite_tts_speed_percent";

    public static final int AUTO_SEND_DELAY_INSTANT = 0;
    public static final int AUTO_SEND_DELAY_DEFAULT = 3000;
    public static final int AUTO_SEND_DELAY_MAX_MS = 15000;
    public static final int DEFAULT_TTS_SPEED_PERCENT = 165;
    public static final int MIN_TTS_SPEED_PERCENT = 100;
    public static final int MAX_TTS_SPEED_PERCENT = 220;

    public static final String DEFAULT_TRANSLATE_LANGUAGE = "Spanish";
    public static final String[] TRANSLATE_LANGUAGES = {
            "Spanish", "Hindi", "Gujarati", "French", "German", "Japanese"
    };

    public static final String BACKEND_RAMBLER_TTS = "rambler_tts";
    public static final String BACKEND_WRITING_TOOLS = "writing_tools";

    public static final String RAMBLER_PREF_FILE = "rambler_enhancements_prefs";
    public static final String RAMBLER_KEY_SAVED_PROMPTS = "pref_rambler_ai_write_saved_prompts_v1";

    public static final String MODE_AUTO_BRITISH = "auto_british";
    public static final String MODE_RAMBLER_ID = "rambler_id";
    public static final String MODE_CUSTOM = "custom";

    public static final String STYLE_REPHRASE = "rephrase";
    public static final String STYLE_BALANCED = "balanced";
    public static final String STYLE_LIGHT = "light";

    public static final String AUTO_SEND_OFF = "off";
    public static final String AUTO_SEND_SMART = "smart";
    public static final String AUTO_SEND_IME_ACTION = "ime_send";
    public static final String AUTO_SEND_ENTER = "enter";

    public static final String DEFAULT_BRITISH_PROMPT =
            "Rephrase this so it sounds naturally written by a British speaker, using authentic UK English phrasing, vocabulary, and British spelling while keeping the same meaning.";

    public static final class RamblerPrompt {
        public final String id;
        public final String label;
        public final String instruction;

        public RamblerPrompt(String id, String label, String instruction) {
            this.id = id == null ? "" : id.trim();
            this.label = label == null ? "" : label.trim();
            this.instruction = instruction == null ? "" : instruction.trim();
        }
    }

    public static final class ActivePrompt {
        public final String mode;
        public final String selectedRamblerId;
        public final String label;
        public final String instruction;
        public final String source;

        public ActivePrompt(
                String mode,
                String selectedRamblerId,
                String label,
                String instruction,
                String source) {
            this.mode = mode;
            this.selectedRamblerId = selectedRamblerId == null ? "" : selectedRamblerId;
            this.label = label;
            this.instruction = instruction;
            this.source = source;
        }
    }

    public static final class PresetPrompt {
        public final String id;
        public final String label;
        public final String instruction;

        public PresetPrompt(String id, String label, String instruction) {
            this.id = id;
            this.label = label;
            this.instruction = instruction;
        }
    }

    private PromptConfigStore() {
    }

    private static Context baseAppContext(Context context) {
        if (context == null) {
            return null;
        }
        Context app = context.getApplicationContext();
        return app != null ? app : context;
    }

    public static Context directBootContext(Context context) {
        Context base = baseAppContext(context);
        if (base == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                Context dps = base.createDeviceProtectedStorageContext();
                if (dps != null) {
                    return dps;
                }
            } catch (Throwable ignored) {
                // Unit test environments may return null or throw on DPS context.
            }
        }
        return base;
    }

    private static SharedPreferences openCeFirstPrefs(Context context, String fileName) {
        Context base = baseAppContext(context);
        if (base == null) {
            return null;
        }
        try {
            return base.getSharedPreferences(fileName, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            Context dps = directBootContext(base);
            return dps == null ? null : dps.getSharedPreferences(fileName, Context.MODE_PRIVATE);
        } catch (Throwable err) {
            Log.w(TAG, "Failed opening prefs " + fileName, err);
            return null;
        }
    }

    private static SharedPreferences openDpsPrefs(Context context, String fileName) {
        Context base = baseAppContext(context);
        if (base == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return null;
        }
        try {
            Context dps = base.createDeviceProtectedStorageContext();
            return dps == null || dps == base
                    ? null
                    : dps.getSharedPreferences(fileName, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static SharedPreferences ownPrefs(Context context) {
        SharedPreferences ce = openCeFirstPrefs(context, PREF_FILE);
        SharedPreferences dps = openDpsPrefs(context, PREF_FILE);
        if (ce != null && !ce.getAll().isEmpty()) {
            return ce;
        }
        if (ce != null && dps != null && !dps.getAll().isEmpty()) {
            // Migrate any v1.0.x settings written exclusively to DPS into CE transparently.
            SharedPreferences.Editor editor = ce.edit();
            for (java.util.Map.Entry<String, ?> entry : dps.getAll().entrySet()) {
                Object val = entry.getValue();
                if (val instanceof String s) {
                    editor.putString(entry.getKey(), s);
                } else if (val instanceof Boolean b) {
                    editor.putBoolean(entry.getKey(), b);
                } else if (val instanceof Integer i) {
                    editor.putInt(entry.getKey(), i);
                } else if (val instanceof Long l) {
                    editor.putLong(entry.getKey(), l);
                }
            }
            editor.commit();
            return ce;
        }
        return ce != null ? ce : dps;
    }

    private static boolean commitOwnPref(
            Context context, PrefMutator mutator) {
        SharedPreferences primary = ownPrefs(context);
        if (primary == null) {
            return false;
        }
        SharedPreferences.Editor edit = primary.edit();
        mutator.apply(edit);
        boolean ok = edit.commit();

        SharedPreferences dps = openDpsPrefs(context, PREF_FILE);
        if (dps != null && dps != primary) {
            try {
                SharedPreferences.Editor dpsEdit = dps.edit();
                mutator.apply(dpsEdit);
                dpsEdit.commit();
            } catch (Throwable ignored) {
                // Best-effort mirror for lockscreen Direct Boot.
            }
        }
        return ok;
    }

    private interface PrefMutator {
        void apply(SharedPreferences.Editor editor);
    }

    public static boolean isButtonEnabled(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        return prefs == null || prefs.getBoolean(PREF_KEY_BUTTON_ENABLED, true);
    }

    public static boolean setButtonEnabled(Context context, boolean enabled) {
        return commitOwnPref(context, e -> e.putBoolean(PREF_KEY_BUTTON_ENABLED, enabled));
    }

    public static String readRewriteStyle(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        if (prefs == null) {
            return STYLE_REPHRASE;
        }
        return normalizeRewriteStyle(prefs.getString(PREF_KEY_REWRITE_STYLE, STYLE_REPHRASE));
    }

    public static boolean writeRewriteStyle(Context context, String style) {
        String normalized = normalizeRewriteStyle(style);
        return commitOwnPref(context, e -> e.putString(PREF_KEY_REWRITE_STYLE, normalized));
    }

    public static String normalizeRewriteStyle(String style) {
        if (STYLE_BALANCED.equals(style) || STYLE_LIGHT.equals(style)) {
            return style;
        }
        return STYLE_REPHRASE;
    }

    public static ActivePrompt resolveActivePrompt(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        String mode = prefs != null
                ? prefs.getString(PREF_KEY_MODE, MODE_AUTO_BRITISH)
                : MODE_AUTO_BRITISH;
        String customText = prefs != null ? safeTrim(prefs.getString(PREF_KEY_CUSTOM_PROMPT, "")) : "";
        String selectedRamblerId = prefs != null
                ? safeTrim(prefs.getString(PREF_KEY_RAMBLER_PROMPT_ID, ""))
                : "";

        List<RamblerPrompt> ramblerPrompts = readRamblerSavedPrompts(context);

        if (MODE_CUSTOM.equals(mode) && !customText.isEmpty()) {
            return new ActivePrompt(MODE_CUSTOM, "", "Custom prompt", customText, "custom");
        }

        if (MODE_RAMBLER_ID.equals(mode) && !selectedRamblerId.isEmpty()) {
            for (RamblerPrompt p : ramblerPrompts) {
                if (p.id.equals(selectedRamblerId) && !p.instruction.isEmpty()) {
                    return new ActivePrompt(
                            MODE_RAMBLER_ID,
                            p.id,
                            p.label.isEmpty() ? "Rambler prompt" : p.label,
                            p.instruction,
                            "rambler_selected");
                }
            }
        }

        RamblerPrompt britishMatch = findBritishPrompt(ramblerPrompts);
        if (britishMatch != null) {
            return new ActivePrompt(
                    MODE_AUTO_BRITISH,
                    britishMatch.id,
                    britishMatch.label.isEmpty() ? "British English (Rambler)" : britishMatch.label,
                    britishMatch.instruction,
                    "rambler_auto_british");
        }

        if (!customText.isEmpty()) {
            return new ActivePrompt(MODE_CUSTOM, "", "Custom prompt", customText, "custom_fallback");
        }

        return new ActivePrompt(
                MODE_AUTO_BRITISH,
                "",
                "British English (Default)",
                DEFAULT_BRITISH_PROMPT,
                "builtin_default");
    }

    public static boolean setAutoBritishMode(Context context) {
        return commitOwnPref(context, e -> e.putString(PREF_KEY_MODE, MODE_AUTO_BRITISH));
    }

    public static boolean setRamblerPromptMode(Context context, String promptId) {
        if (promptId == null || promptId.trim().isEmpty()) {
            return false;
        }
        final String cleanId = promptId.trim();
        return commitOwnPref(context, e -> e
                .putString(PREF_KEY_MODE, MODE_RAMBLER_ID)
                .putString(PREF_KEY_RAMBLER_PROMPT_ID, cleanId));
    }

    public static boolean setCustomPromptMode(Context context, String instruction) {
        final String clean = safeTrim(instruction);
        if (clean.isEmpty()) {
            return false;
        }
        return commitOwnPref(context, e -> e
                .putString(PREF_KEY_MODE, MODE_CUSTOM)
                .putString(PREF_KEY_CUSTOM_PROMPT, clean));
    }

    public static String readCustomPromptDraft(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        if (prefs == null) {
            return DEFAULT_BRITISH_PROMPT;
        }
        String custom = safeTrim(prefs.getString(PREF_KEY_CUSTOM_PROMPT, ""));
        if (!custom.isEmpty()) {
            return custom;
        }
        return resolveActivePrompt(context).instruction;
    }

    public static String readRewriteBackend(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        if (prefs == null) {
            return BACKEND_RAMBLER_TTS;
        }
        return normalizeRewriteBackend(
                prefs.getString(PREF_KEY_REWRITE_BACKEND, BACKEND_RAMBLER_TTS));
    }

    public static boolean writeRewriteBackend(Context context, String backend) {
        final String norm = normalizeRewriteBackend(backend);
        return commitOwnPref(context, e -> e.putString(PREF_KEY_REWRITE_BACKEND, norm));
    }

    public static String normalizeRewriteBackend(String raw) {
        if (raw == null) {
            return BACKEND_RAMBLER_TTS;
        }
        String norm = raw.trim().toLowerCase(Locale.US);
        if (BACKEND_WRITING_TOOLS.equals(norm)) {
            return BACKEND_WRITING_TOOLS;
        }
        return BACKEND_RAMBLER_TTS;
    }

    public static String backendLabel(String backend) {
        if (BACKEND_WRITING_TOOLS.equals(normalizeRewriteBackend(backend))) {
            return "Google Writing Tools (Fast)";
        }
        return "Rambler Gemini v3 (TTS)";
    }

    public static String readAutoSendMode(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        if (prefs == null) {
            return AUTO_SEND_OFF;
        }
        return normalizeAutoSendMode(prefs.getString(PREF_KEY_AUTO_SEND_MODE, AUTO_SEND_OFF));
    }

    public static String readPreferredActiveAutoSendMode(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        if (prefs == null) {
            return AUTO_SEND_SMART;
        }
        String saved = prefs.getString(PREF_KEY_LAST_ACTIVE_SEND_MODE, AUTO_SEND_SMART);
        String norm = normalizeAutoSendMode(saved);
        return AUTO_SEND_OFF.equals(norm) ? AUTO_SEND_SMART : norm;
    }

    public static boolean writeAutoSendMode(Context context, String mode) {
        final String norm = normalizeAutoSendMode(mode);
        return commitOwnPref(context, e -> {
            e.putString(PREF_KEY_AUTO_SEND_MODE, norm);
            if (!AUTO_SEND_OFF.equals(norm)) {
                e.putString(PREF_KEY_LAST_ACTIVE_SEND_MODE, norm);
            }
        });
    }

    public static String toggleAutoSend(Context context) {
        String current = readAutoSendMode(context);
        String next = AUTO_SEND_OFF.equals(current)
                ? readPreferredActiveAutoSendMode(context)
                : AUTO_SEND_OFF;
        writeAutoSendMode(context, next);
        return next;
    }

    public static String normalizeAutoSendMode(String mode) {
        if (AUTO_SEND_SMART.equals(mode)
                || AUTO_SEND_IME_ACTION.equals(mode)
                || AUTO_SEND_ENTER.equals(mode)) {
            return mode;
        }
        return AUTO_SEND_OFF;
    }

    public static String autoSendLabel(String mode) {
        if (AUTO_SEND_SMART.equals(mode)) {
            return "Smart Send (IME Send, else Enter)";
        }
        if (AUTO_SEND_IME_ACTION.equals(mode)) {
            return "Send Action only (IME_ACTION_SEND)";
        }
        if (AUTO_SEND_ENTER.equals(mode)) {
            return "Always hit Enter key";
        }
        return "Off (replace text only)";
    }

    public static int readAutoSendDelayMs(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        if (prefs == null) {
            return AUTO_SEND_DELAY_DEFAULT;
        }
        return normalizeAutoSendDelayMs(
                prefs.getInt(PREF_KEY_AUTO_SEND_DELAY_MS, AUTO_SEND_DELAY_DEFAULT));
    }

    public static boolean writeAutoSendDelayMs(Context context, int delayMs) {
        int normalized = normalizeAutoSendDelayMs(delayMs);
        return commitOwnPref(context, e -> e.putInt(PREF_KEY_AUTO_SEND_DELAY_MS, normalized));
    }

    public static int normalizeAutoSendDelayMs(int delayMs) {
        if (delayMs <= 0) {
            return AUTO_SEND_DELAY_INSTANT;
        }
        int clamped = Math.min(delayMs, AUTO_SEND_DELAY_MAX_MS);
        return Math.round(clamped / 100.0f) * 100;
    }

    public static String autoSendDelayLabel(int delayMs) {
        int norm = normalizeAutoSendDelayMs(delayMs);
        if (norm == AUTO_SEND_DELAY_INSTANT) {
            return "Instant (0s)";
        }
        if (norm % 1000 == 0) {
            return (norm / 1000) + "s safety delay";
        }
        return String.format(Locale.US, "%.1fs safety delay", norm / 1000.0);
    }

    public static boolean isQuickPresetsEnabled(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        return prefs == null || prefs.getBoolean(PREF_KEY_SHOW_QUICK_PRESETS, true);
    }

    public static boolean setQuickPresetsEnabled(Context context, boolean enabled) {
        return commitOwnPref(context, e -> e.putBoolean(PREF_KEY_SHOW_QUICK_PRESETS, enabled));
    }

    public static boolean isPresetAutoSendEnabled(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        return prefs == null || prefs.getBoolean(PREF_KEY_PRESET_AUTO_SEND, true);
    }

    public static boolean setPresetAutoSendEnabled(Context context, boolean enabled) {
        return commitOwnPref(context, e -> e.putBoolean(PREF_KEY_PRESET_AUTO_SEND, enabled));
    }

    public static boolean isHapticFeedbackEnabled(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        return prefs == null || prefs.getBoolean(PREF_KEY_HAPTIC_FEEDBACK, true);
    }

    public static boolean setHapticFeedbackEnabled(Context context, boolean enabled) {
        return commitOwnPref(context, e -> e.putBoolean(PREF_KEY_HAPTIC_FEEDBACK, enabled));
    }

    public static int readTtsSpeedPercent(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        if (prefs == null) {
            return DEFAULT_TTS_SPEED_PERCENT;
        }
        return normalizeTtsSpeedPercent(
                prefs.getInt(PREF_KEY_TTS_SPEED_PERCENT, DEFAULT_TTS_SPEED_PERCENT));
    }

    public static boolean writeTtsSpeedPercent(Context context, int percent) {
        int normalized = normalizeTtsSpeedPercent(percent);
        return commitOwnPref(context, e -> e.putInt(PREF_KEY_TTS_SPEED_PERCENT, normalized));
    }

    public static int normalizeTtsSpeedPercent(int percent) {
        if (percent < MIN_TTS_SPEED_PERCENT) {
            return MIN_TTS_SPEED_PERCENT;
        }
        if (percent > MAX_TTS_SPEED_PERCENT) {
            return MAX_TTS_SPEED_PERCENT;
        }
        return Math.round(percent / 5.0f) * 5;
    }

    public static float readTtsSpeechRate(Context context) {
        return readTtsSpeedPercent(context) / 100.0f;
    }

    public static String readTranslateLanguage(Context context) {
        SharedPreferences prefs = ownPrefs(context);
        if (prefs == null) {
            return DEFAULT_TRANSLATE_LANGUAGE;
        }
        String raw = safeTrim(prefs.getString(PREF_KEY_TRANSLATE_LANGUAGE, DEFAULT_TRANSLATE_LANGUAGE));
        return raw.isEmpty() ? DEFAULT_TRANSLATE_LANGUAGE : raw;
    }

    public static boolean writeTranslateLanguage(Context context, String language) {
        String clean = safeTrim(language);
        if (clean.isEmpty()) {
            return false;
        }
        return commitOwnPref(context, e -> e.putString(PREF_KEY_TRANSLATE_LANGUAGE, clean));
    }

    public static String cycleTranslateLanguage(Context context) {
        String current = readTranslateLanguage(context);
        String next = TRANSLATE_LANGUAGES[0];
        for (int i = 0; i < TRANSLATE_LANGUAGES.length; i++) {
            if (TRANSLATE_LANGUAGES[i].equalsIgnoreCase(current)) {
                next = TRANSLATE_LANGUAGES[(i + 1) % TRANSLATE_LANGUAGES.length];
                break;
            }
        }
        writeTranslateLanguage(context, next);
        return next;
    }

    public static List<PresetPrompt> readQuickPresets(Context context) {
        String translateLang = readTranslateLanguage(context);
        List<PresetPrompt> list = new ArrayList<PresetPrompt>(7);
        list.add(new PresetPrompt(
                "formal",
                "Formal",
                "Rewrite in a formal, polite, professional tone while keeping the same meaning."));
        list.add(new PresetPrompt(
                "casual",
                "Casual",
                "Rewrite in a relaxed, friendly, natural casual tone while keeping the same meaning."));
        list.add(new PresetPrompt(
                "shorter",
                "Shorter",
                "Make this much shorter and concise while keeping the core meaning."));
        list.add(new PresetPrompt(
                "longer",
                "Longer",
                "Make this a bit longer and slightly more detailed while keeping the same meaning."));
        list.add(new PresetPrompt(
                "emojify",
                "Emojify",
                "Rewrite naturally and add a few fitting emojis without overdoing it."));
        list.add(new PresetPrompt(
                "emoji",
                "Emoji",
                "Rewrite the message as fitting emojis or add expressive emojis that keep the meaning clear."));
        list.add(new PresetPrompt(
                "translate",
                "Translate (" + translateLang + ")",
                "Translate this naturally into " + translateLang + "."));
        return list;
    }

    public static String rewriteStyleLabel(String style) {
        if (STYLE_LIGHT.equals(style)) {
            return "Light Polish";
        }
        if (STYLE_BALANCED.equals(style)) {
            return "Balanced";
        }
        return "Natural Rephrase";
    }

    public static List<RamblerPrompt> readRamblerSavedPrompts(Context context) {
        List<RamblerPrompt> ceList = readRamblerFromPrefs(openCeFirstPrefs(context, RAMBLER_PREF_FILE));
        SharedPreferences dps = openDpsPrefs(context, RAMBLER_PREF_FILE);
        List<RamblerPrompt> dpsList = dps == null ? Collections.emptyList() : readRamblerFromPrefs(dps);
        if (ceList.isEmpty()) {
            return dpsList;
        }
        if (dpsList.isEmpty()) {
            return ceList;
        }
        List<RamblerPrompt> merged = new ArrayList<RamblerPrompt>(ceList.size() + dpsList.size());
        Set<String> seen = new LinkedHashSet<String>();
        for (RamblerPrompt p : ceList) {
            if (seen.add(p.instruction.toLowerCase(Locale.ROOT))) {
                merged.add(p);
            }
        }
        for (RamblerPrompt p : dpsList) {
            if (seen.add(p.instruction.toLowerCase(Locale.ROOT))) {
                merged.add(p);
            }
        }
        return merged;
    }

    private static List<RamblerPrompt> readRamblerFromPrefs(SharedPreferences prefs) {
        if (prefs == null) {
            return Collections.emptyList();
        }
        try {
            return parseRamblerPromptsJson(prefs.getString(RAMBLER_KEY_SAVED_PROMPTS, "[]"));
        } catch (Throwable err) {
            Log.w(TAG, "Failed reading Rambler saved prompts", err);
            return Collections.emptyList();
        }
    }

    static List<RamblerPrompt> parseRamblerPromptsJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<RamblerPrompt> list = new ArrayList<RamblerPrompt>();
        Set<String> seen = new LinkedHashSet<String>();
        try {
            JSONArray array = new JSONArray(rawJson);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String instruction = safeTrim(obj.optString("instruction", ""));
                if (instruction.isEmpty()) {
                    continue;
                }
                if (!seen.add(instruction.toLowerCase(Locale.ROOT))) {
                    continue;
                }
                String id = safeTrim(obj.optString("id", ""));
                if (id.isEmpty()) {
                    id = "idx_" + i;
                }
                String label = safeTrim(obj.optString("label", ""));
                list.add(new RamblerPrompt(id, label, instruction));
            }
        } catch (Throwable err) {
            Log.w(TAG, "Failed parsing Rambler prompts JSON", err);
        }
        return list;
    }

    static RamblerPrompt findBritishPrompt(List<RamblerPrompt> prompts) {
        if (prompts == null || prompts.isEmpty()) {
            return null;
        }
        for (RamblerPrompt p : prompts) {
            String lbl = p.label.toLowerCase(Locale.ROOT);
            if (lbl.contains("british") || lbl.contains("en-gb") || lbl.contains("uk")) {
                return p;
            }
        }
        for (RamblerPrompt p : prompts) {
            String instr = p.instruction.toLowerCase(Locale.ROOT);
            if (instr.contains("british") || instr.contains("en-gb") || instr.contains("uk english")) {
                return p;
            }
        }
        return null;
    }

    private static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
