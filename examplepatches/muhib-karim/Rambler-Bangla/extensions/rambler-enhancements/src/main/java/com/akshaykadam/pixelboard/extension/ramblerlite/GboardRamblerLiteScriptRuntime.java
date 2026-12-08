/*
 * PixelBoard Bengali script-policy runtime for Rambler / Jetson Lite cleanup.
 *
 * Copyright (C) 2026 PixelBoard contributors
 * Derived from PixelBoard (https://github.com/Akshayykadam/PixelBoard),
 * licensed under the GNU General Public License v3.0. See LICENSE.
 *
 * This runtime is loaded by the Bengali script patch. It decides the output
 * script policy for the Jetson Lite cleanup stage from the enabled-language
 * data that already flows through kfd.d ({ENABLED_LANGUAGES} joined from the
 * enabled-language collection). It performs NO transliteration itself and
 * never disables cleanup; it only narrows two stock prompt policies:
 *
 *   1. The unconditional "Hinglish Override" rule injected by kfd.d is kept
 *      only when the enabled Indic languages are explicit Latin variants
 *      (e.g. bn-Latn). With a native Indic tag present (bn-BD, bn-IN,
 *      bn-Beng, ...) it is replaced with a native-script preservation rule.
 *   2. The "SCRIPT GATE" Branch A ASCII-Romanization mandate inside the Lite
 *      cleanup prompt is rewritten, only under a native Indic policy, into an
 *      enabled-language-driven script rule. All other priorities of the
 *      prompt (disfluencies, dictionary, edits, emoji, punctuation, grammar)
 *      are left byte-identical.
 *
 * Fail-safe contract: any null/blank/unknown input returns the stock input
 * unchanged. The bytecode patcher additionally refuses to install these hooks
 * unless the stock string fingerprints match, so an unexpected Gboard build
 * keeps completely stock behavior instead of getting a guessed patch.
 */
package com.akshaykadam.pixelboard.extension.ramblerlite;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class GboardRamblerLiteScriptRuntime {

    public static final String HOOK_VERSION = "1.0.0";

    /** Base ISO-639 codes treated as Indic for script policy. */
    private static final String[] INDIC_BASES = {
        "as", "bn", "bho", "gu", "hi", "kn", "kok", "mai", "ml", "mr",
        "ne", "or", "pa", "sa", "sd", "ta", "te", "ur",
    };

    /** Native-script replacement for the stock "3. Hinglish Override" rule (legacy fallback). */
    public static final String NATIVE_SCRIPT_RULE =
        "3. Native Script Preservation: For any combination of Indian languages"
        + " (e.g., Hindi, Bengali, Marathi, Kannada, etc.) and English,"
        + " preserve each language in its own script. Keep Bengali and other"
        + " Indic languages in their native Unicode scripts and keep English"
        + " words in Latin characters. Only use Romanized script (e.g.,"
        + " Banglish) when the enabled language tag explicitly requests a"
        + " Latin variant (e.g., bn-Latn).";

    private static final String ALL_BANGLA_SCRIPT_RULE_BASE =
        "3. Native Bengali Script Policy: The user's active keyboard is native"
        + " Bengali (বাংলা). Write ALL spoken Bengali words and clauses in standard,"
        + " natural modern Bangla Academy Bengali Unicode script with accurate spelling"
        + " (e.g., আল্লাহ, আল্লাহর নামে, সব, সবই, সবকিছুই, লেখা, লেখাটা, পারে, লোকজন, জন্য, লিখছিলাম,"
        + " বুঝে, ভালো, সুন্দরভাবে, দেওয়া, এটারে, কেমনে, পায় না, দেয়, ফালায়, এখন, পুরোটা"
        + " — never আল/আলা for আল্লাহ, সাব for সব, লেখ as a noun, লকযন, যনো, লিখচিলাম)."
        + " Distinguish spoken Bengali homophones by context (জোরে not জর্জ, বাড়ি not বারি, আস্তে not আসতে,"
        + " দিন not ডিন, অনেক not অনেকের unless possessive, করতে/বুঝতে পারে not পাড়ে, -ছি/-ছে not -সি/-সে,"
        + " পায় না not পে না, দেয় not ডে, এখন not এখান at clause end,"
        + " attached -টা/-টাও not তা/তাও, আছে vs আসে, পরে vs পড়ে)."
        + " Follow modern Bangla Academy orthography (use -ি not archaic -ী in জরুরি, সরকারি, গাড়ি, বাড়ি, কাহিনি, শ্রেণি, স্টেশন, জিনিস, পুরস্কার;"
        + " no extra া after ্য in ব্যক্তি, ব্যবহার, ব্যবসা, ব্যবস্থা, ব্যথা). Use Bengali dari (।) to end Bengali sentences."
        + " Keep spoken English words, brands, and technical terms in exact standard English Latin spelling"
        + " (e.g., pretty, accurate, improve, conversation, videos, podcast, multiple, powerful, parallel, YouTube-এর)"
        + " — DO NOT guess phonetic Bengali spellings for English words; Rambler Bangla converts them deterministically."
        + " Restore any Romanized Bengali (Banglish) into natural Bengali Unicode."
        + " Keep URLs, emails, #hashtags, and @handles verbatim. Never translate semantic meaning.";

    /** Active-keyboard rule for native Bangla layout (বাংলা): 100% Bengali Unicode + Bengali numerals (default). */
    public static final String ALL_BANGLA_SCRIPT_RULE =
        ALL_BANGLA_SCRIPT_RULE_BASE
        + " Write standalone numbers and percentages in Bengali numerals (০-৯, e.g., ১০০%, ২০, ২০২৬),"
        + " keeping URLs, emails, and version tags in ASCII.";

    /** Variant when the user opts out of Bengali numerals via Settings. */
    public static final String ALL_BANGLA_SCRIPT_RULE_ASCII_DIGITS =
        ALL_BANGLA_SCRIPT_RULE_BASE
        + " Keep numbers in standard ASCII digits (0-9).";

    /** Active-keyboard rule for abc -> বাংলা layout: true intra-sentence mixed Bangla + English. */
    public static final String MIXED_BN_EN_SCRIPT_RULE =
        "3. Natural Mixed Bangla + English Policy: The user's active keyboard is"
        + " Bengali-English transliteration (abc -> বাংলা). Write spoken Bengali"
        + " words and clauses in native Bengali Unicode script (বাংলা — including"
        + " সব, সবই, বানানটা, আসা, পাইছি, আনতে, আর, লেখা, জন্য, লিখছিলাম, লোকজন, মতো, বলছি, করছি, জোরে,"
        + " বাড়ি, আস্তে, দিন, কিছুক্ষণ, পারে, আছে/আসে, পরে/পড়ে, জরুরি, সরকারি, গাড়ি, কাহিনি, ব্যক্তি, ব্যবহার,"
        + " and Bengali suffixes like output-এর, project-টা, keyboard-এ, 6-টা)"
        + " and keep spoken English words and clauses in English Latin script, naturally"
        + " mixing both scripts within the same sentence when the speaker"
        + " switches languages. Restore Romanized Bengali words to Bengali"
        + " Unicode while keeping English words in Latin. Never translate"
        + " semantic meaning.";

    /** Active-keyboard rule for English (US) / Bangla (Latin): strict Latin / phonetic output. */
    public static final String ENGLISH_LATIN_SCRIPT_RULE =
        "3. English & Phonetic Latin Script Policy: The user's active keyboard"
        + " is English / Latin. Keep ALL output strictly in English / ASCII"
        + " Latin script. If the speaker says Bengali or other Indic words,"
        + " write them phonetically in ASCII Latin script (Banglish/Hinglish)"
        + " — NEVER output Bengali Unicode script. Never translate semantic"
        + " meaning.";

    public enum ActiveKeyboardMode {
        /** No active keyboard signal yet; fall back to enabled-language classification. */
        UNSET,
        /** Native Bangla keyboard (বাংলা): 100% Bengali Unicode script. */
        ALL_BANGLA,
        /** Transliteration keyboard (abc -> বাংলা): natural mixed Bangla + English. */
        MIXED_BN_EN,
        /** English (US) or Bangla (Latin): strict English / phonetic Latin script. */
        ENGLISH_LATIN,
    }

    /** Active keyboard mode updated live on AgenticDictationExtension activation. */
    private static volatile ActiveKeyboardMode activeKeyboardMode = ActiveKeyboardMode.UNSET;

    public static void setActiveKeyboardMode(ActiveKeyboardMode mode) {
        activeKeyboardMode = mode == null ? ActiveKeyboardMode.UNSET : mode;
    }

    public static ActiveKeyboardMode getActiveKeyboardMode() {
        return activeKeyboardMode;
    }

    public static void resetActiveKeyboardModeForTesting() {
        activeKeyboardMode = ActiveKeyboardMode.UNSET;
    }

    /** Sentinels delimiting the stock Branch A Romanization bullet. */
    static final String BRANCH_A_BULLET_START =
        "   * Mandatory Indic Romanization (Anti-Gravity Gate)";
    static final String BRANCH_A_BLOCK_END =
        "   * Universal Latin";
    static final String BRANCH_A_REQUIRED_SENTINEL_1 = "Bengali";
    static final String BRANCH_A_REQUIRED_SENTINEL_2 = "NEVER revert";

    public enum IndicScriptPolicy {
        /** No Indic language tag among the enabled languages. */
        NO_INDIC,
        /** Every enabled Indic tag carries an explicit Latin script subtag. */
        EXPLICIT_LATIN_ONLY,
        /** At least one enabled Indic tag is a native-script tag. */
        NATIVE_PRESENT,
        /** Language data missing: caller must keep stock behavior. */
        UNKNOWN,
    }

    /** Observable outcome of the last hook call, for device-side validation. */
    public static volatile String lastHookStatus = "none";

    private GboardRamblerLiteScriptRuntime() {
    }

    public static IndicScriptPolicy classifyEnabledLanguages(String enabledLanguages) {
        if (enabledLanguages == null || enabledLanguages.trim().isEmpty()) {
            return IndicScriptPolicy.UNKNOWN;
        }
        int nativeCount = 0;
        int latinCount = 0;
        int len = enabledLanguages.length();
        int i = 0;
        while (i < len) {
            while (i < len) {
                char c = enabledLanguages.charAt(i);
                if (c != ',' && c != ';' && !Character.isWhitespace(c)) {
                    break;
                }
                i++;
            }
            if (i >= len) {
                break;
            }
            int start = i;
            while (i < len) {
                char c = enabledLanguages.charAt(i);
                if (c == ',' || c == ';' || Character.isWhitespace(c)) {
                    break;
                }
                i++;
            }
            String tag = enabledLanguages.substring(start, i)
                    .toLowerCase(Locale.ROOT)
                    .replace('_', '-');
            if (tag.isEmpty()) {
                continue;
            }
            int dash = tag.indexOf('-');
            String base = dash >= 0 ? tag.substring(0, dash) : tag;
            if (!isIndicBase(base)) {
                continue;
            }
            if (tag.endsWith("-latn") || tag.contains("-latn-")) {
                latinCount++;
            } else {
                nativeCount++;
            }
        }
        if (nativeCount > 0) {
            return IndicScriptPolicy.NATIVE_PRESENT;
        }
        if (latinCount > 0) {
            return IndicScriptPolicy.EXPLICIT_LATIN_ONLY;
        }
        return IndicScriptPolicy.NO_INDIC;
    }

    private static boolean isIndicBase(String base) {
        for (String b : INDIC_BASES) {
            if (b.equals(base)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Hook for kfd.d: chooses what replaces {HINGLISH_OVERRIDE_RULE}.
     * Returns the stock rule only for explicit-Latin Indic selections, the
     * native-preservation rule for native Indic selections, an empty rule for
     * non-Indic selections, and the untouched stock rule when language data is
     * unavailable (fail-safe = stock behavior).
     */
    public static String selectHinglishOverrideRule(String stockRule, String enabledLanguages) {
        if (!GboardRamblerScriptFixSettings.isEnabled()) {
            lastHookStatus = "hinglish:disabled-by-setting";
            return stockRule;
        }
        ActiveKeyboardMode mode = activeKeyboardMode;
        if (mode == ActiveKeyboardMode.ENGLISH_LATIN) {
            lastHookStatus = "hinglish:active-en-latin";
            return ENGLISH_LATIN_SCRIPT_RULE;
        }
        if (mode == ActiveKeyboardMode.ALL_BANGLA) {
            lastHookStatus = "hinglish:active-all-bangla";
            return GboardRamblerScriptFixSettings.isBanglaDigitsEnabled()
                    ? ALL_BANGLA_SCRIPT_RULE
                    : ALL_BANGLA_SCRIPT_RULE_ASCII_DIGITS;
        }
        if (mode == ActiveKeyboardMode.MIXED_BN_EN) {
            lastHookStatus = "hinglish:active-mixed-bn-en";
            return MIXED_BN_EN_SCRIPT_RULE;
        }
        switch (classifyEnabledLanguages(enabledLanguages)) {
            case NATIVE_PRESENT:
                lastHookStatus = "hinglish:native-preserve";
                return NATIVE_SCRIPT_RULE;
            case EXPLICIT_LATIN_ONLY:
                lastHookStatus = "hinglish:stock-latn";
                return stockRule;
            case NO_INDIC:
                lastHookStatus = "hinglish:dropped-no-indic";
                return "";
            case UNKNOWN:
            default:
                lastHookStatus = "hinglish:stock-unknown";
                return stockRule;
        }
    }

    /**
     * Hook for kfd.d: rewrites the SCRIPT GATE Branch A Romanization mandate
     * inside the assembled Lite cleanup prompt according to the active keyboard
     * mode (or enabled-language fallback when unset), only when the expected
     * stock block is present verbatim. Any drift leaves the prompt byte-identical.
     */
    public static String rewriteCleanupPromptScriptGate(String prompt, String enabledLanguages) {
        if (prompt == null) {
            return null;
        }
        if (!GboardRamblerScriptFixSettings.isEnabled()) {
            lastHookStatus = "scriptgate:disabled-by-setting";
            return prompt;
        }
        ActiveKeyboardMode mode = activeKeyboardMode;
        if (mode == ActiveKeyboardMode.UNSET
                && classifyEnabledLanguages(enabledLanguages) != IndicScriptPolicy.NATIVE_PRESENT) {
            lastHookStatus = "scriptgate:untouched";
            return prompt;
        }
        int start = prompt.indexOf(BRANCH_A_BULLET_START);
        int end = start < 0 ? -1 : prompt.indexOf(BRANCH_A_BLOCK_END, start);
        if (start < 0 || end < 0) {
            lastHookStatus = "scriptgate:sentinels-missing-noop";
            return prompt;
        }
        String block = prompt.substring(start, end);
        if (!block.contains(BRANCH_A_REQUIRED_SENTINEL_1)
                || !block.contains(BRANCH_A_REQUIRED_SENTINEL_2)) {
            lastHookStatus = "scriptgate:block-drift-noop";
            return prompt;
        }
        String replacement;
        if (mode == ActiveKeyboardMode.ENGLISH_LATIN) {
            lastHookStatus = "scriptgate:rewritten-en-latin";
            replacement = buildEnglishLatinBranchABlock(enabledLanguages);
        } else if (mode == ActiveKeyboardMode.ALL_BANGLA) {
            lastHookStatus = "scriptgate:rewritten-all-bangla";
            replacement = buildAllBanglaBranchABlock(enabledLanguages);
        } else if (mode == ActiveKeyboardMode.MIXED_BN_EN) {
            lastHookStatus = "scriptgate:rewritten-mixed-bn-en";
            replacement = buildMixedBnEnBranchABlock(enabledLanguages);
        } else {
            lastHookStatus = "scriptgate:rewritten-native";
            replacement = buildNativeBranchABlock(enabledLanguages);
        }
        return prompt.substring(0, start)
            + replacement
            + prompt.substring(end);
    }

    private static String buildAllBanglaBranchABlock(String enabledLanguages) {
        String langs = enabledLanguages == null ? "" : enabledLanguages.trim();
        String digitsLine = GboardRamblerScriptFixSettings.isBanglaDigitsEnabled()
                ? "     - Write standalone numbers and percentages in Bengali numerals (০-৯, e.g., ১০০%, ২০২৬), keeping URLs, emails, and version tags in ASCII.\n"
                : "     - Keep numbers in standard ASCII digits (0-9).\n";
        return
            "   * Active-Keyboard Script Policy (ALL BANGLA, enabled: " + langs + "):"
            + " The user selected the native Bengali keyboard (বাংলা).\n"
            + "     - Write ALL spoken Bengali words in standard, natural modern Bengali Unicode script"
            + " (e.g., আল্লাহ, সব, লেখা, পারে, লোকজন, জন্য, লিখছিলাম, পায় না, দেয়, ফালায়, এখন, রাম্বলার"
            + " — never আল/আলা, সাব, লেখ as noun, পে না for পায় না, or ডে for দেয়).\n"
            + "     - Keep spoken English words and brands in exact standard English Latin spelling"
            + " (e.g., pretty, accurate, improve, conversation, videos, podcast, YouTube-এর)"
            + " so Rambler Bangla's loanword engine converts them deterministically into natural Bengali script.\n"
            + digitsLine
            + "     - If the ASR transcript Romanized Bengali into Latin letters, restore"
            + " it into natural Bengali Unicode script.\n"
            + "     - Keep URLs, emails, #hashtags, and @handles verbatim. Never translate meaning.\n";
    }

    private static String buildMixedBnEnBranchABlock(String enabledLanguages) {
        String langs = enabledLanguages == null ? "" : enabledLanguages.trim();
        return
            "   * Active-Keyboard Script Policy (MIXED BANGLA + ENGLISH, enabled: " + langs + "):"
            + " The user selected the Bengali-English transliteration keyboard (abc -> বাংলা).\n"
            + "     - Write spoken Bengali words and clauses in native Bengali Unicode script (বাংলা — e.g., সব, বানানটা, আসা, পাইছি, আনতে, আর, লেখা, জন্য, লিখছিলাম, পারে).\n"
            + "     - Keep spoken English words and clauses in English Latin script, naturally"
            + " mixing both scripts inside the same sentence when the speaker code-switches, using Bengali case suffixes on English nouns/numbers when spoken (e.g., output-এর, project-টা, keyboard-এ, 6-টা).\n"
            + "     - Restore Romanized Bengali words to Bengali Unicode while keeping English words"
            + " in Latin. Never translate meaning.\n";
    }

    private static String buildEnglishLatinBranchABlock(String enabledLanguages) {
        String langs = enabledLanguages == null ? "" : enabledLanguages.trim();
        return
            "   * Active-Keyboard Script Policy (ENGLISH / PHONETIC LATIN, enabled: " + langs + "):"
            + " The user selected the English / Latin keyboard.\n"
            + "     - Keep ALL output strictly in English / ASCII Latin script.\n"
            + "     - If the speaker says Bengali or other Indic words, phonetically Romanize them"
            + " into ASCII Latin (Banglish/Hinglish). NEVER output Bengali Unicode script.\n"
            + "     - Never translate meaning.\n";
    }

    private static String buildNativeBranchABlock(String enabledLanguages) {
        String langs = enabledLanguages == null ? "" : enabledLanguages.trim();
        return
            "   * Enabled-Language Script Policy: Choose the output script from the"
            + " active enabled languages (" + langs + "), not from the keyboard layout alone.\n"
            + "     - Explicit Latin Indic variants: If the enabled languages contain an explicit"
            + " Latin-script Indic variant (e.g., bn-Latn, hi-Latn), phonetically Romanize Indic"
            + " words into ASCII Latin.\n"
            + "     - Native Indic variants: If the enabled languages contain a native Indic"
            + " language (e.g., bn-BD, bn-IN, bn-Beng, hi, ta) without a Latin-script subtag, keep"
            + " that language in its native script (Bengali stays in Bengali Unicode). If the ASR"
            + " transcript Romanized a native Indic language, restore the correct native script.\n"
            + "     - Never translate semantic meaning between languages.\n";
    }

    /**
     * Hypothesis-stage hook (zh-TW analogue, NOT part of the proven cleanup
     * boundary): admits exact bn-BD / bn-IN into a dictation supported-locale
     * set only if the set exists and lacks them. Element type is preserved
     * (String or java.util.Locale). Returns the input unchanged when the set
     * is null, empty, already admits Bengali, or uses an unknown element type.
     * Ship disabled until device testing confirms Bengali is actually
     * filtered at this gate on 18.3.1.
     */
    public static Set<Object> admitExactBengaliLocales(Set<?> supported) {
        if (supported == null) {
            return null;
        }
        LinkedHashSet<Object> result = new LinkedHashSet<Object>(supported);
        boolean hasBnBd = false;
        boolean hasBnIn = false;
        Class<?> elementType = null;
        for (Object e : supported) {
            if (e == null) {
                continue;
            }
            if (elementType == null) {
                elementType = e.getClass();
            }
            String s = e.toString().replace('_', '-');
            if (s.equalsIgnoreCase("bn-BD")) {
                hasBnBd = true;
            }
            if (s.equalsIgnoreCase("bn-IN")) {
                hasBnIn = true;
            }
        }
        if (elementType == null) {
            return result;
        }
        if (Locale.class.isAssignableFrom(elementType)) {
            if (!hasBnBd) {
                result.add(Locale.forLanguageTag("bn-BD"));
            }
            if (!hasBnIn) {
                result.add(Locale.forLanguageTag("bn-IN"));
            }
        } else if (String.class.isAssignableFrom(elementType)) {
            if (!hasBnBd) {
                result.add("bn-BD");
            }
            if (!hasBnIn) {
                result.add("bn-IN");
            }
        }
        return result;
    }
}
