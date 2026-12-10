package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Script preference shared by Rambler session instructions and the Jetson Lite prompt. */
public final class RamblerScriptOutput {
    private static final String HINGLISH_PLACEHOLDER = "{HINGLISH_OVERRIDE_RULE}";
    static final String NATIVE_INDIC_GUIDANCE =
            "Write clearly recognized Indic speech in its usual native script, even when the "
                    + "active keyboard uses Latin script. If the transcript is romanized Hindi, "
                    + "restore its Devanagari spelling. Keep spoken English and French in Latin "
                    + "script. Preserve meaning and code-switching. For example, write "
                    + "\"प्रणाम भाई\" for \"Pranam bhai\" and \"आप कैसे हैं? I'll call tomorrow.\" "
                    + "for \"Aap kaise hain? I'll call tomorrow.\"";

    private static final Pattern SCRIPT_SUMMARY = Pattern.compile(
            "(?m)^1\\. SCRIPT GATE: Enforce active keyboard script \\(transliterate Indic scripts "
                    + "to ASCII Latin; preserve valid foreign scripts without translation; "
                    + "recover/delete hallucinations\\)\\.$");
    private static final Pattern LATIN_INDIC_RULE = Pattern.compile(
            "(?m)^   \\* Mandatory Indic Romanization [^\\n]+\\n"
                    + "     - If input text already contains all latin characters, "
                    + "then NEVER revert Romanized Indic words back into native scripts!$");
    private static final Pattern LATIN_INDIC_EXAMPLE = Pattern.compile(
            "(?m)^   \\* Case 1 \\(Indic to ASCII\\): [^\\n]+$");
    private static final String LOCALE_RULE =
            "Strictly adhere to alphabets and writing scripts associated with {ENABLED_LANGUAGES}.";

    private RamblerScriptOutput() {
    }

    public static boolean isNativeScriptPreferred(Context context) {
        return RamblerEnhancementsSettings.readPreferNativeIndicScript(context);
    }

    public static Locale nativeHindiSpeechLocale(Locale keyboardLocale) {
        if (keyboardLocale == null || !"hi".equals(keyboardLocale.getLanguage())) {
            return null;
        }
        // Gboard's speech allowlist accepts hi-IN. The keyboard can use hi-Deva-IN or hi-Latn-IN.
        return Locale.forLanguageTag("hi-IN");
    }

    public static String applyPreference(String template) {
        try {
            if (template == null || !isNativeScriptPreferred(
                    RamblerFlagRuntime.resolveContext())) {
                return template;
            }
            return preferNativeIndicScript(template);
        } catch (Throwable ignored) {
            // Prompt customization is optional. Keep the original template if it fails.
            return template;
        }
    }

    private static String preferNativeIndicScript(String template) {
        if (template.contains(HINGLISH_PLACEHOLDER)) {
            // Gboard's next replacement only fills a placeholder that is still present.
            return template.replace(HINGLISH_PLACEHOLDER,
                    "\n3. Indic script preference: " + NATIVE_INDIC_GUIDANCE
                            + " Use this rule for Indic speech before applying locale matching "
                            + "or transliteration exceptions.\n");
        }

        Matcher summary = SCRIPT_SUMMARY.matcher(template);
        Matcher rule = LATIN_INDIC_RULE.matcher(template);
        Matcher example = LATIN_INDIC_EXAMPLE.matcher(template);
        if (!template.startsWith("<system_role>\nYou are an AI text cleanup engine for Google Gboard.")
                || !template.contains(LOCALE_RULE)
                || !summary.find() || !rule.find() || !example.find()) {
            return template;
        }

        // Keep all of the surrounding cleanup rules and non-Indic examples from Gboard.
        return summary.replaceFirst("1. SCRIPT GATE: Prefer native Indic scripts for Indic speech. "
                        + "Follow the active keyboard script for other speech, preserve valid foreign "
                        + "scripts without translation, and recover or delete hallucinations.")
                .replace(LOCALE_RULE, NATIVE_INDIC_GUIDANCE
                        + " This Indic preference applies in all branches of the script gate. "
                        + "Treat valid Indic speech as in scope for script checks. "
                        + "For other speech, " + LOCALE_RULE.replace("Strictly", "strictly"))
                .replace(rule.group(), "   * Native Indic output: When ASR writes clearly recognized "
                        + "Indic speech in Latin letters, restore its usual native script.")
                .replace(example.group(), "   * Case 1 (Mixed Hindi and English): "
                        + "\"Aap kaise hain? I'll call tomorrow.\" -> "
                        + "\"आप कैसे हैं? I'll call tomorrow.\"");
    }
}
