/* PixelBoard Bengali script-policy runtime for Rambler / Jetson Lite cleanup. GPL-3.0. */
package com.akshaykadam.pixelboard.extension.ramblerlite;

import java.util.*;

public final class GboardRamblerLiteScriptRuntime {
    public static final String HOOK_VERSION = "1.0.0";
    private static final Set<String> INDIC_BASES = new HashSet<String>(Arrays.asList(
        "as", "bn", "bho", "gu", "hi", "kn", "kok", "mai", "ml", "mr", "ne", "or", "pa", "sa", "sd", "ta", "te", "ur"));
    public static final String NATIVE_SCRIPT_RULE =
        "3. Native Script Preservation: For any combination of Indian languages (e.g., Hindi, Bengali, Marathi, Kannada, etc.)"
        + " and English, preserve each language in its own script. Keep Bengali and other Indic languages in their native"
        + " Unicode scripts and keep English words in Latin characters. Only use Romanized script (e.g., Banglish)"
        + " when the enabled language tag explicitly requests a Latin variant (e.g., bn-Latn).";
    static final String BRANCH_A_BULLET_START = "   * Mandatory Indic Romanization (Anti-Gravity Gate)", BRANCH_A_BLOCK_END = "   * Universal Latin";
    static final String BRANCH_A_REQUIRED_SENTINEL_1 = "Bengali", BRANCH_A_REQUIRED_SENTINEL_2 = "NEVER revert";

    public enum IndicScriptPolicy { NO_INDIC, EXPLICIT_LATIN_ONLY, NATIVE_PRESENT, UNKNOWN }
    public static volatile String lastHookStatus = "none";
    private GboardRamblerLiteScriptRuntime() {}

    public static IndicScriptPolicy classifyEnabledLanguages(String enabledLanguages) {
        if (enabledLanguages == null || enabledLanguages.trim().isEmpty()) return IndicScriptPolicy.UNKNOWN;
        int nativeCount = 0, latinCount = 0;
        for (String raw : enabledLanguages.split("[,;\\s]+")) {
            String tag = raw.trim().toLowerCase(Locale.ROOT).replace('_', '-');
            if (tag.isEmpty() || !INDIC_BASES.contains(tag.split("-", 2)[0])) continue;
            if (tag.matches(".*-latn(-.*)?$")) latinCount++; else nativeCount++;
        }
        return nativeCount > 0 ? IndicScriptPolicy.NATIVE_PRESENT : (latinCount > 0 ? IndicScriptPolicy.EXPLICIT_LATIN_ONLY : IndicScriptPolicy.NO_INDIC);
    }

    public static String selectHinglishOverrideRule(String stockRule, String enabledLanguages) {
        switch (classifyEnabledLanguages(enabledLanguages)) {
            case NATIVE_PRESENT: lastHookStatus = "hinglish:native-preserve"; return NATIVE_SCRIPT_RULE;
            case EXPLICIT_LATIN_ONLY: lastHookStatus = "hinglish:stock-latn"; return stockRule;
            case NO_INDIC: lastHookStatus = "hinglish:dropped-no-indic"; return "";
            default: lastHookStatus = "hinglish:stock-unknown"; return stockRule;
        }
    }

    public static String rewriteCleanupPromptScriptGate(String prompt, String enabledLanguages) {
        if (prompt == null) return null;
        if (classifyEnabledLanguages(enabledLanguages) != IndicScriptPolicy.NATIVE_PRESENT) { lastHookStatus = "scriptgate:untouched"; return prompt; }
        int start = prompt.indexOf(BRANCH_A_BULLET_START), end = start < 0 ? -1 : prompt.indexOf(BRANCH_A_BLOCK_END, start);
        if (start < 0 || end < 0) { lastHookStatus = "scriptgate:sentinels-missing-noop"; return prompt; }
        String block = prompt.substring(start, end);
        if (!block.contains(BRANCH_A_REQUIRED_SENTINEL_1) || !block.contains(BRANCH_A_REQUIRED_SENTINEL_2)) { lastHookStatus = "scriptgate:block-drift-noop"; return prompt; }
        lastHookStatus = "scriptgate:rewritten-native";
        return prompt.substring(0, start)
            + "   * Enabled-Language Script Policy: Choose the output script from the active enabled languages (" + (enabledLanguages == null ? "" : enabledLanguages.trim()) + "), not from the keyboard layout alone.\n"
            + "     - Explicit Latin Indic variants: If the enabled languages contain an explicit Latin-script Indic variant (e.g., bn-Latn, hi-Latn), phonetically Romanize Indic words into ASCII Latin.\n"
            + "     - Native Indic variants: If the enabled languages contain a native Indic language (e.g., bn-BD, bn-IN, bn-Beng, hi, ta) without a Latin-script subtag, keep that language in its native script (Bengali stays in Bengali Unicode). If the ASR transcript Romanized a native Indic language, restore the correct native script.\n"
            + "     - Never translate semantic meaning between languages.\n"
            + prompt.substring(end);
    }

    public static Set<Object> admitExactBengaliLocales(Set<?> supported) {
        if (supported == null) return null;
        LinkedHashSet<Object> result = new LinkedHashSet<Object>(supported);
        boolean hasBnBd = false, hasBnIn = false; Class<?> elemType = null;
        for (Object e : supported) {
            if (e == null) continue;
            if (elemType == null) elemType = e.getClass();
            String s = e.toString().replace('_', '-');
            if (s.equalsIgnoreCase("bn-BD")) hasBnBd = true;
            if (s.equalsIgnoreCase("bn-IN")) hasBnIn = true;
        }
        if (elemType == null) return result;
        boolean asLocale = Locale.class.isAssignableFrom(elemType);
        if (!asLocale && !String.class.isAssignableFrom(elemType)) return result;
        if (!hasBnBd) result.add(asLocale ? Locale.forLanguageTag("bn-BD") : "bn-BD");
        if (!hasBnIn) result.add(asLocale ? Locale.forLanguageTag("bn-IN") : "bn-IN");
        return result;
    }
}
