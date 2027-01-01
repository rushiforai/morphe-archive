package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Script preference shared by Rambler session instructions, the Jetson Lite prompt and the
 * generalized Script Policy. Supports English, Hindi/Devanagari and Hinglish (Romanized Hindi)
 * output policies without hard-coding a single language.
 */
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

    /** Language-requirement rules substituted for Gboard's {HINGLISH_OVERRIDE_RULE}. */
    public static final String NATIVE_SCRIPT_RULE =
            "3. Native Script Preservation: For any combination of Indian languages (e.g., "
                    + "Hindi, Marathi, Nepali, Sanskrit, Gujarati, Punjabi, Tamil, Telugu, Kannada, "
                    + "Malayalam, Odia, Assamese) and English, preserve each language in its own "
                    + "script. Keep Hindi and other Indic languages in their native Unicode scripts "
                    + "(for example Devanagari for Hindi) and keep English words in Latin characters. "
                    + "Only use Romanized script (for example Hinglish) when the enabled language tag "
                    + "explicitly requests a Latin variant (for example hi-Latn). If the ASR "
                    + "transcript Romanized a native Indic language, restore its correct native "
                    + "script. Never translate semantic meaning between languages.";
    public static final String NATIVE_HINDI_SCRIPT_RULE =
            "3. Native Devanagari Script Policy: The enabled languages include native Hindi. "
                    + "Write all spoken Hindi words and clauses in standard, natural Devanagari "
                    + "Unicode script with accurate spelling and matras. Restore any Romanized "
                    + "Hindi (Hinglish) into Devanagari. Keep spoken English words, brands, and "
                    + "technical terms in exact standard English Latin spelling, naturally mixing "
                    + "both scripts inside the same sentence when the speaker code-switches. Keep "
                    + "URLs, emails, #hashtags, and @handles verbatim. Never translate semantic "
                    + "meaning.";
    public static final String HINGLISH_SCRIPT_RULE =
            "3. Hinglish Override: For any combination of Indian languages (e.g., Hindi, Marathi, "
                    + "Nepali, Gujarati, Punjabi, Tamil, Telugu, Kannada, Malayalam) and English, "
                    + "transcribe and edit exclusively in Romanized Latin script (Hinglish). Keep "
                    + "English words in standard English spelling and write Hindi and other Indic "
                    + "words phonetically in ASCII Latin. Example: Use \"Aap kaise ho?\" instead of "
                    + "Devanagari script. Never emit Devanagari or other Indic Unicode script. "
                    + "Never translate semantic meaning.";
    public static final String ENGLISH_LATIN_SCRIPT_RULE =
            "3. English & Phonetic Latin Script Policy: Keep ALL output strictly in English / "
                    + "ASCII Latin script. If the speaker says Hindi or other Indic words, write "
                    + "them phonetically in ASCII Latin script (Hinglish) - NEVER output Devanagari "
                    + "or other Indic Unicode script. Never translate semantic meaning.";

    public enum ScriptPolicy {
        NO_INDIC,
        EXPLICIT_LATIN_ONLY,
        NATIVE_PRESENT,
        UNKNOWN,
    }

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

    /**
     * Selects the rule Gboard substitutes for {HINGLISH_OVERRIDE_RULE}. Called with the stock
     * rule constant and the runtime value of {ENABLED_LANGUAGES}.
     */
    public static String selectOverrideRule(String stockRule, String enabledLanguages) {
        try {
            Context context = RamblerFlagRuntime.resolveContext();
            if (context == null) {
                return stockRule;
            }
            String mode = RamblerEnhancementsSettings.readScriptPolicyMode(context);
            if (RamblerEnhancementsSettings.SCRIPT_POLICY_OFF.equals(mode)) {
                return stockRule;
            }
            if (RamblerEnhancementsSettings.SCRIPT_POLICY_NATIVE.equals(mode)) {
                return nativeRule(enabledLanguages);
            }
            if (RamblerEnhancementsSettings.SCRIPT_POLICY_HINGLISH.equals(mode)) {
                return HINGLISH_SCRIPT_RULE;
            }
            if (RamblerEnhancementsSettings.SCRIPT_POLICY_ENGLISH.equals(mode)) {
                return ENGLISH_LATIN_SCRIPT_RULE;
            }
            switch (classifyEnabledLanguages(enabledLanguages)) {
                case NATIVE_PRESENT:
                    return nativeRule(enabledLanguages);
                case EXPLICIT_LATIN_ONLY:
                    // The stock Gboard rule already asks for Romanized Hinglish output.
                    return stockRule;
                case NO_INDIC:
                    // No Indic language is enabled, so the Hinglish override does not apply.
                    return "";
                case UNKNOWN:
                default:
                    return stockRule;
            }
        } catch (Throwable ignored) {
            return stockRule;
        }
    }

    private static String nativeRule(String enabledLanguages) {
        if (containsNativeHindi(enabledLanguages)) {
            return NATIVE_HINDI_SCRIPT_RULE;
        }
        return NATIVE_SCRIPT_RULE;
    }

    private static boolean containsNativeHindi(String enabledLanguages) {
        if (enabledLanguages == null || enabledLanguages.trim().isEmpty()) {
            return false;
        }
        int len = enabledLanguages.length();
        int i = 0;
        while (i < len) {
            while (i < len && isDelim(enabledLanguages.charAt(i))) i++;
            int start = i;
            while (i < len && !isDelim(enabledLanguages.charAt(i))) i++;
            if (start == i) break;
            int sep = start;
            while (sep < i && enabledLanguages.charAt(sep) != '-' && enabledLanguages.charAt(sep) != '_') {
                sep++;
            }
            if (isIndicBase(enabledLanguages, start, sep) &&
                    enabledLanguages.substring(start, sep).equalsIgnoreCase("hi") &&
                    !hasLatnSubtag(enabledLanguages, sep, i)) {
                return true;
            }
        }
        return false;
    }

    public static ScriptPolicy classifyEnabledLanguages(String enabledLanguages) {
        if (enabledLanguages == null || enabledLanguages.trim().isEmpty()) {
            return ScriptPolicy.UNKNOWN;
        }
        int nativeCount = 0;
        int latinCount = 0;
        int len = enabledLanguages.length();
        int i = 0;
        while (i < len) {
            while (i < len && isDelim(enabledLanguages.charAt(i))) i++;
            int start = i;
            while (i < len && !isDelim(enabledLanguages.charAt(i))) i++;
            if (start == i) break;
            int sep = start;
            while (sep < i && enabledLanguages.charAt(sep) != '-' && enabledLanguages.charAt(sep) != '_') {
                sep++;
            }
            if (!isIndicBase(enabledLanguages, start, sep)) continue;
            if (sep < i && hasLatnSubtag(enabledLanguages, sep, i)) {
                latinCount++;
            } else {
                nativeCount++;
            }
        }
        if (nativeCount > 0) return ScriptPolicy.NATIVE_PRESENT;
        return latinCount > 0 ? ScriptPolicy.EXPLICIT_LATIN_ONLY : ScriptPolicy.NO_INDIC;
    }

    private static boolean isIndicBase(String s, int start, int end) {
        int len = end - start;
        if (len == 2) {
            String code = s.substring(start, end).toLowerCase(Locale.ROOT);
            switch (code) {
                case "as":
                case "bn":
                case "gu":
                case "hi":
                case "kn":
                case "ml":
                case "mr":
                case "ne":
                case "or":
                case "pa":
                case "sa":
                case "sd":
                case "ta":
                case "te":
                    return true;
                default:
                    return false;
            }
        }
        if (len == 3) {
            String code = s.substring(start, end).toLowerCase(Locale.ROOT);
            return code.equals("bho") || code.equals("kok") || code.equals("mai")
                    || code.equals("doi") || code.equals("brx") || code.equals("sat")
                    || code.equals("gon");
        }
        return false;
    }

    private static boolean hasLatnSubtag(String s, int sep, int end) {
        for (int p = sep; p < end; p++) {
            char c = s.charAt(p);
            if ((c == '-' || c == '_') && p + 5 <= end
                    && s.regionMatches(true, p + 1, "latn", 0, 4)
                    && (p + 5 == end || s.charAt(p + 5) == '-' || s.charAt(p + 5) == '_')) {
                return true;
            }
        }
        return false;
    }

    private static boolean isDelim(char c) {
        return c == ',' || c == ';' || Character.isWhitespace(c);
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
