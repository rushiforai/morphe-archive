/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.content.Context;
import android.os.Build;
import android.os.LocaleList;
import android.view.View;

import java.text.Collator;
import java.text.DateFormat;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Shared global Patch-Settings-only multilingual localization engine (200+ genuinely distinct living
 * languages + regional/script variants + full RTL layout support) and diacritic-/script-aware live
 * search normalizer for Aurora X0R across all patched applications.
 *
 * <p>Strictly isolated to XOR Patch Settings: never mutates host application resources, host app
 * language, or device system locale. 100% pure Java / Android API 24–38 compatible (strictly
 * {@link Locale#ROOT} case-folding and 100% binary compatible with all legacy {@code boolean vi}
 * and {@code auto|en|vi|tr} callers).
 */
public final class AuroraI18n {
    public static final String LANG_AUTO = "auto";
    public static final String LANG_EN = "en";
    public static final String LANG_VI = "vi";
    public static final String LANG_TR = "tr";

    private static volatile String activeLanguageMode = LANG_AUTO;
    private static volatile boolean dualLanguageSubtitleEnabled = false;

    private AuroraI18n() { }

    /**
     * Normalizes any language preference string into {@code auto} or one of the 200+ verified
     * canonical BCP-47 locale codes (e.g. {@code en}, {@code vi}, {@code en-GB}, {@code zh-TW},
     * {@code pt-BR}, {@code sr-Latn}, {@code ar}, {@code ja}, {@code ko}, {@code hi}, {@code he}).
     */
    public static String normalizeMode(String raw) {
        if (raw == null) return LANG_AUTO;
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || LANG_AUTO.equalsIgnoreCase(trimmed)) return LANG_AUTO;
        String canon = AuroraGlobalStrings.canonicalize(trimmed);
        return canon != null ? canon : LANG_AUTO;
    }

    /** Returns true when {@code raw} is {@code "auto"} or any verified Aurora locale code/alias. */
    public static boolean isSupportedMode(String raw) {
        if (raw == null) return false;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return false;
        return LANG_AUTO.equalsIgnoreCase(trimmed) || AuroraGlobalStrings.canonicalize(trimmed) != null;
    }

    /** Records the host app's active language mode so shared Aurora modals follow it automatically. */
    public static void syncActiveLanguageMode(String mode) {
        activeLanguageMode = normalizeMode(mode);
    }

    public static String getActiveLanguageMode() {
        return activeLanguageMode;
    }

    /** Resolves an explicit or {@code auto} language mode to a concrete verified BCP-47 code. */
    public static String resolveEffective(String mode) {
        String norm = normalizeMode(mode);
        if (!LANG_AUTO.equals(norm)) return norm;
        return resolveSystemLanguage();
    }

    /**
     * Resolves the current Android/JVM preferred {@link LocaleList} to the best matching verified
     * locale across all 200+ distinct supported languages and regional/script variants, honoring
     * preferred-locale order and preventing incompatible script fallback before falling back to {@code en}.
     */
    public static String resolveSystemLanguage() {
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                LocaleList list = LocaleList.getDefault();
                if (list != null && list.size() > 0) {
                    Locale[] arr = new Locale[list.size()];
                    for (int i = 0; i < list.size(); i++) {
                        arr[i] = list.get(i);
                    }
                    return resolveFromLocaleList(arr);
                }
            } catch (Throwable ignored) { }
        }
        return resolveFromLocaleList(Locale.getDefault());
    }

    /**
     * Resolves an ordered list of preferred {@link Locale} entries using strict Part 15.7 priority:
     * exact {@code lang-script-region} &rarr; {@code lang-script} &rarr; {@code lang-region} &rarr;
     * script-compatible parent/base language &rarr; next preferred locale &rarr; {@code en}.
     */
    public static String resolveFromLocaleList(Locale... locales) {
        if (locales != null) {
            for (Locale loc : locales) {
                String hit = matchLocale(loc);
                if (hit != null) return hit;
            }
        }
        return LANG_EN;
    }

    private static String matchLocale(Locale loc) {
        if (loc == null) return null;
        String lang = loc.getLanguage();
        if (lang == null || lang.isEmpty()) return null;
        String lowerLang = lang.toLowerCase(Locale.ROOT);
        String country = loc.getCountry() != null ? loc.getCountry().toLowerCase(Locale.ROOT) : "";
        String script = loc.getScript() != null ? loc.getScript().toLowerCase(Locale.ROOT) : "";

        // 1. Exact lang-script-region match (e.g. zh-Hant-HK -> zh-HK, sr-Latn-RS -> sr-Latn).
        if (!script.isEmpty() && !country.isEmpty()) {
            String fullHit = AuroraGlobalStrings.canonicalizeExact(lowerLang + "-" + script + "-" + country);
            if (fullHit != null) return fullHit;
            // Traditional Chinese regional disambiguation (zh-Hant-HK vs zh-Hant-TW).
            if ("zh".equals(lowerLang) && "hant".equals(script)) {
                if ("hk".equals(country) || "mo".equals(country)) {
                    String hk = AuroraGlobalStrings.canonicalizeExact("zh-hk");
                    if (hk != null) return hk;
                }
                String tw = AuroraGlobalStrings.canonicalizeExact("zh-tw");
                if (tw != null) return tw;
            }
            if ("zh".equals(lowerLang) && "hans".equals(script)) {
                String cn = AuroraGlobalStrings.canonicalizeExact("zh-cn");
                if (cn != null) return cn;
            }
        }

        // 2. Exact lang-script match (e.g. sr-Latn, sr-Cyrl, uz-Cyrl, pa-Arab, ms-Arab, zh-Hans, zh-Hant).
        if (!script.isEmpty()) {
            String byScript = AuroraGlobalStrings.canonicalizeExact(lowerLang + "-" + script);
            if (byScript != null) return byScript;
        }

        // 3. Exact lang-region match (e.g. en-GB, en-AU, pt-BR, pt-PT, es-MX, es-AR, fr-CA, de-CH, zh-HK).
        if (!country.isEmpty()) {
            String byRegion = AuroraGlobalStrings.canonicalizeExact(lowerLang + "-" + country);
            if (byRegion != null && isScriptCompatible(byRegion, script)) return byRegion;
        }

        // 4. CLDR parent-locale inheritance (respecting explicit script compatibility).
        if (!country.isEmpty()) {
            AuroraLocaleRegistry.GlobalLocaleEntry entry = AuroraLocaleRegistry.find(lowerLang + "-" + country);
            if (entry != null && entry.parentLocale != null) {
                String parentCanon = AuroraGlobalStrings.canonicalizeExact(entry.parentLocale);
                if (parentCanon != null && isScriptCompatible(parentCanon, script)) return parentCanon;
            }
        }

        // 5. Base language match ONLY when script is compatible (prevents e.g. sr-Latn -> Cyrillic or zh-Hant -> Simplified).
        String baseExact = AuroraGlobalStrings.canonicalizeExact(lowerLang);
        if (baseExact != null && isScriptCompatible(baseExact, script)) {
            return baseExact;
        }
        return null;
    }

    private static boolean isScriptCompatible(String canonicalCode, String requestedScriptLower) {
        if (requestedScriptLower == null || requestedScriptLower.isEmpty()) return true;
        AuroraGlobalStrings.LocaleInfo info = AuroraGlobalStrings.findLocale(canonicalCode);
        if (info == null || info.script == null || info.script.isEmpty()) return true;
        return info.script.toLowerCase(Locale.ROOT).equals(requestedScriptLower);
    }

    /**
     * Resolves the effective Aurora UI language while preserving full binary compatibility with
     * legacy {@code boolean vi} callers across all patched applications.
     */
    public static String resolveForAurora(boolean legacyViFlag) {
        if (legacyViFlag) return LANG_VI;
        return resolveEffective(activeLanguageMode);
    }

    /**
     * Context-aware overload that restores persisted {@link AuroraConfig#getLanguageMode(Context)}.
     * An explicit non-{@code auto} global selection in {@link AuroraConfig} takes precedence over
     * the legacy {@code boolean vi} flag so users on any device can switch to any of the 200+
     * distinct supported languages immediately without affecting the host application's language.
     */
    public static String resolveForAurora(Context ctx, boolean legacyViFlag) {
        if (ctx != null) {
            String saved = AuroraConfig.getLanguageMode(ctx);
            if (!LANG_AUTO.equals(saved)) {
                activeLanguageMode = saved;
                return resolveEffective(saved);
            }
        }
        return resolveForAurora(legacyViFlag);
    }

    public static boolean isVietnamese(String mode) {
        return LANG_VI.equals(resolveEffective(mode));
    }

    public static boolean isTurkish(String mode) {
        return LANG_TR.equals(resolveEffective(mode));
    }

    /** Returns true when the resolved language uses Right-to-Left layout (all RTL scripts + ar|fa|he|ur). */
    public static boolean isRtl(String mode) {
        String eff = resolveEffective(mode);
        return AuroraGlobalStrings.isRtlCode(eff) || AuroraLocaleRegistry.isRtlLocale(eff);
    }

    /** Wraps mixed-direction text (URLs, brand names, version tags) in Unicode FSI/PDI isolation. */
    public static String bidiIsolate(String text) {
        return bidiIsolate(text, true);
    }

    /** Wraps mixed-direction text (URLs, brand names, version tags) in Unicode FSI/PDI isolation. */
    public static String bidiIsolate(String text, boolean rtlContext) {
        if (text == null || text.isEmpty()) return "";
        if (!rtlContext) return text;
        return "\u2068" + text + "\u2069";
    }

    public static Locale toLocaleForCode(String bcp47) {
        if (bcp47 == null || bcp47.trim().isEmpty() || LANG_AUTO.equalsIgnoreCase(bcp47.trim())) {
            return Locale.getDefault();
        }
        try {
            return Locale.forLanguageTag(bcp47.trim().replace('_', '-'));
        } catch (Throwable ignored) {
            return Locale.US;
        }
    }

    public static String formatNumber(String lang, long value) {
        try {
            return NumberFormat.getIntegerInstance(toLocaleForCode(resolveEffective(lang))).format(value);
        } catch (Throwable ignored) {
            return String.valueOf(value);
        }
    }

    public static String formatPercent(String lang, double fraction) {
        try {
            return NumberFormat.getPercentInstance(toLocaleForCode(resolveEffective(lang))).format(fraction);
        } catch (Throwable ignored) {
            return Math.round(fraction * 100.0) + "%";
        }
    }

    public static String formatDate(String lang, long epochMs) {
        try {
            DateFormat df = DateFormat.getDateInstance(DateFormat.MEDIUM, toLocaleForCode(resolveEffective(lang)));
            return df.format(new Date(epochMs));
        } catch (Throwable ignored) {
            return String.valueOf(epochMs);
        }
    }

    public static int compareLocaleAware(String lang, String a, String b) {
        try {
            Collator col = Collator.getInstance(toLocaleForCode(resolveEffective(lang)));
            col.setStrength(Collator.PRIMARY);
            return col.compare(a != null ? a : "", b != null ? b : "");
        } catch (Throwable ignored) {
            return (a != null ? a : "").compareToIgnoreCase(b != null ? b : "");
        }
    }

    public static String normalizeNfc(String input) {
        if (input == null) return "";
        return Normalizer.normalize(input, Normalizer.Form.NFC);
    }

    /** Applies explicit RTL or LTR layout direction to an Aurora root view (API 17+ / Android 7–18). */
    public static void applyLayoutDirection(View root, String mode) {
        if (root == null) return;
        try {
            root.setLayoutDirection(isRtl(mode) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        } catch (Throwable ignored) { }
    }

    /** Returns all verified offline-bundled locale descriptors for searchable language pickers. */
    public static AuroraGlobalStrings.LocaleInfo[] supportedLocales() {
        return AuroraGlobalStrings.supportedLocales();
    }

    /** Cycles through the quick 4-way shortcut ({@code auto -> vi -> tr -> en -> auto}). */
    public static String cycleMode(String current) {
        String norm = normalizeMode(current);
        if (LANG_AUTO.equals(norm)) return LANG_VI;
        if (LANG_VI.equals(norm)) return LANG_TR;
        if (LANG_TR.equals(norm)) return LANG_EN;
        return LANG_AUTO;
    }

    /** Short uppercase badge label for compact chips ({@code AUTO}, {@code EN}, {@code VI}, {@code AR}, {@code JA}, ...). */
    public static String chipLabel(String mode) {
        String norm = normalizeMode(mode);
        if (LANG_AUTO.equals(norm)) return "AUTO";
        return norm.toUpperCase(Locale.ROOT);
    }

    /** Native display label for language pickers and dialogs (always shown in native script). */
    public static String displayLabel(String mode) {
        String norm = normalizeMode(mode);
        if (!LANG_AUTO.equals(norm)) {
            return AuroraGlobalStrings.findLocale(norm).nativeName;
        }
        String eff = resolveSystemLanguage();
        if (LANG_VI.equals(eff)) return "T\u1ef1 \u0111\u1ed9ng (VI)";
        if (LANG_TR.equals(eff)) return "Otomatik (TR)";
        if (LANG_EN.equals(eff)) return "Auto (EN)";
        return s(eff, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM) + " (" + eff.toUpperCase(Locale.ROOT) + ")";
    }

    /**
     * Unified single-slot badge shown on the Settings homepage language tile:
     * in {@code auto} mode clearly shows auto-detected Vietnamese or International language
     * (e.g. {@code Tự động · Tiếng Việt} / {@code Auto · English} / {@code Auto · 日本語});
     * in manual mode shows native script + code (e.g. {@code 日本語 · JA}).
     */
    public static String formatUnifiedLanguageBadge(String savedMode) {
        String norm = normalizeMode(savedMode);
        if (LANG_AUTO.equals(norm)) {
            String sys = resolveSystemLanguage();
            AuroraGlobalStrings.LocaleInfo info = AuroraGlobalStrings.findLocale(sys);
            String autoTag = LANG_VI.equals(sys) ? "T\u1ef1 \u0111\u1ed9ng" : "Auto";
            return autoTag + " \u2022 " + info.code.toUpperCase(Locale.ROOT);
        }
        AuroraGlobalStrings.LocaleInfo info = AuroraGlobalStrings.findLocale(norm);
        return info.nativeName + " \u2022 " + info.code.toUpperCase(Locale.ROOT);
    }

    /** Crisp non-truncating subtitle for the unified single-slot language Bento tile (BiDi-safe 222+). */
    public static String formatUnifiedLanguageHint(String effectiveLang) {
        String eff = resolveEffective(effectiveLang);
        String countIso = "\u2066\u200E" + AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT + "+\u200E\u2069";
        switch (baseCodeForLabels(eff)) {
            case "vi": return countIso + " ng\u00f4n ng\u1eef \u2022 \u0110\u1ed5i";
            case "en": return countIso + " langs \u2022 Switch";
            case "tr": return countIso + " dil \u2022 De\u011fi\u015ftir";
            case "de": return countIso + " Sprachen";
            case "fr": return countIso + " langues";
            case "es": return countIso + " idiomas";
            case "pt": return countIso + " idiomas";
            case "ja": return countIso + " \u8a00\u8a9e \u2022 \u5207\u66ff";
            case "ko": return countIso + " \uc5b8\uc5b4 \u2022 \ubcc0\uacbd";
            case "zh-cn": return countIso + " \u8bed\u8a00 \u2022 \u5207\u6362";
            case "zh-tw": return countIso + " \u8a9e\u8a00 \u2022 \u5207\u63db";
            case "ar": return countIso + " \u0644\u063a\u0629 \u2022 \u062a\u063a\u064a\u064a\u0631";
            case "ru": return countIso + " \u044f\u0437\u044b\u043a\u043e\u0432";
            case "id": return countIso + " bahasa \u2022 Ganti";
            case "th": return countIso + " \u0e20\u0e32\u0e29\u0e32";
            default: return countIso + " " + s(eff, AuroraGlobalStrings.K_LANGUAGE_PICKER);
        }
    }

    /** Crisp non-truncating title for the unified Support & Logs Bento tile across major languages. */
    public static String formatCompactSupportTitle(String effectiveLang) {
        switch (baseCodeForLabels(effectiveLang)) {
            case "vi": return "H\u1ed7 tr\u1ee3 & G\u1eedi Log";
            case "en": return "Support & Logs";
            case "de": return "Hilfe & Logs";
            case "fr": return "Aide & Logs";
            case "es": return "Soporte y Logs";
            case "pt": return "Suporte e Logs";
            case "ja": return "\u30b5\u30dd\u30fc\u30c8\u3068\u30ed\u30b0";
            case "ko": return "\uc9c0\uc6d0 \ubc0f \ub85c\uadf8";
            case "zh-cn": return "\u652f\u6301\u4e0e\u65e5\u5fd7";
            case "zh-tw": return "\u652f\u63f4\u8207\u65e5\u8a8c";
            case "ar": return "\u0627\u0644\u062f\u0639\u0645 \u0648\u0627\u0644\u0645\u0644\u0627\u062d\u0638\u0627\u062a";
            case "tr": return "Destek ve Log";
            case "ru": return "\u041f\u043e\u0434\u0434\u0435\u0440\u0436\u043a\u0430";
            case "id": return "Bantuan & Log";
            case "th": return "\u0e0a\u0e48\u0e27\u0e22\u0e40\u0e2b\u0e25\u0e37\u0e2d & \u0e25\u0e47\u0e2d\u0e01";
            default: return s(effectiveLang, AuroraGlobalStrings.K_SUPPORT_CENTER);
        }
    }

    /** Looks up a verified localized string across all 200+ supported locales by key ID. */
    public static String s(String lang, int keyId) {
        return AuroraGlobalStrings.get(resolveEffective(lang), keyId);
    }

    /** Formats a verified localized string across all 200+ supported locales safely (never throws). */
    public static String sf(String lang, int keyId, Object... args) {
        String eff = resolveEffective(lang);
        String template = AuroraGlobalStrings.get(eff, keyId);
        if (args == null || args.length == 0) return template;
        try {
            return String.format(Locale.US, escapeLiteralPercents(template), args);
        } catch (Throwable ignored) {
            try {
                return String.format(Locale.US, escapeLiteralPercents(AuroraGlobalStrings.get(LANG_EN, keyId)), args);
            } catch (Throwable ignored2) {
                return template;
            }
        }
    }

    /** Escapes literal '%' characters (e.g. "100%" or Turkish "%100") while keeping "%1$s"/"%2$d"/"%%". */
    private static String escapeLiteralPercents(String template) {
        if (template == null || template.indexOf('%') < 0) return template;
        int len = template.length();
        StringBuilder sb = new StringBuilder(len + 4);
        for (int i = 0; i < len; i++) {
            char c = template.charAt(i);
            if (c != '%') {
                sb.append(c);
                continue;
            }
            if (i + 1 < len && template.charAt(i + 1) == '%') {
                sb.append("%%");
                i++;
            } else if (i + 3 < len
                    && template.charAt(i + 1) >= '1' && template.charAt(i + 1) <= '9'
                    && template.charAt(i + 2) == '$'
                    && (template.charAt(i + 3) == 's' || template.charAt(i + 3) == 'd' || template.charAt(i + 3) == 'f')) {
                sb.append(template, i, i + 4);
                i += 3;
            } else {
                sb.append("%%");
            }
        }
        return sb.toString();
    }

    /** Trilingual selector accepting an explicit resolved or raw language mode. */
    public static String t(String lang, String en, String vi, String tr) {
        String eff = resolveEffective(lang);
        if (LANG_VI.equals(eff)) return vi != null ? vi : en;
        if (LANG_TR.equals(eff)) return tr != null ? tr : en;
        return en;
    }

    /**
     * Convenience selector for legacy bilingual {@code (en, vi)} call sites across all apps:
     * returns {@code vi} in Vietnamese, translates {@code en} via {@link AuroraTrDictionary} in
     * Turkish, translates {@code en} via {@link AuroraMultiLangDictionary} across 60+ additional
     * living languages (including Traditional Chinese {@code zh-TW}/{@code zh-HK}, Simplified Chinese
     * {@code zh-CN}, Japanese, Korean, Arabic, Spanish, German, French, Russian, Indonesian, Thai,
     * Hindi, etc.), and returns {@code en} in English.
     */
    public static String selectEnViOrTr(String mode, String en, String vi) {
        String eff = resolveEffective(mode);
        if (LANG_VI.equals(eff)) {
            return formatDualLanguageIfEnabled(eff, vi != null ? vi : en, en);
        }
        if (LANG_TR.equals(eff)) {
            return formatDualLanguageIfEnabled(eff, translateEnToTr(en), en);
        }
        if (LANG_EN.equals(eff) || eff.startsWith("en-")) {
            return en;
        }
        String translated = AuroraMultiLangDictionary.translate(eff, en);
        return formatDualLanguageIfEnabled(eff, translated, en);
    }

    /** Localizes a feature title or description using the active Aurora language (63+ full-feature languages). */
    public static String localize(String en, String vi) {
        return selectEnViOrTr(activeLanguageMode, en, vi);
    }

    /** Localizes a feature title or description using an explicit language mode (63+ full-feature languages). */
    public static String localize(String mode, String en, String vi) {
        return selectEnViOrTr(mode, en, vi);
    }

    /** Returns true when Dual-Language Subtitle Mode (Localized · English) is active. */
    public static boolean isDualLanguageEnabled() {
        return dualLanguageSubtitleEnabled;
    }

    /** Enables or disables Dual-Language Subtitle Mode for technical power users. */
    public static void setDualLanguageEnabled(boolean enabled) {
        dualLanguageSubtitleEnabled = enabled;
    }

    /** Formats a localized string alongside its original English key when both differ. */
    public static String formatDualLanguage(String mode, String localized, String en) {
        if (localized == null || localized.isEmpty()) return en != null ? en : "";
        if (en == null || en.isEmpty() || localized.equalsIgnoreCase(en)) return localized;
        return localized + " \u00b7 " + bidiIsolate(en, isRtl(mode));
    }

    private static String formatDualLanguageIfEnabled(String eff, String localized, String en) {
        if (!dualLanguageSubtitleEnabled) return localized;
        return formatDualLanguage(eff, localized, en);
    }

    /**
     * Cross-language fuzzy search matcher: allows users in ANY UI language to search by native
     * script, English technical name, Vietnamese label, or feature ID simultaneously.
     */
    public static boolean matchesCrossLanguage(
            String query, String localized, String en, String vi, String featureId) {
        String q = foldForSearch(query);
        if (q.isEmpty()) return true;
        String fLoc = foldForSearch(localized);
        String fEn = foldForSearch(en);
        String fVi = foldForSearch(vi);
        String fId = foldForSearch(featureId);
        String[] tokens = q.split("\\s+");
        for (String tok : tokens) {
            if (tok.isEmpty()) continue;
            boolean hit = fLoc.contains(tok) || fEn.contains(tok) || fVi.contains(tok) || fId.contains(tok);
            if (!hit) return false;
        }
        return true;
    }

    /** Translates an English UI label, heading, or patch description into natural Turkish. */
    public static String translateEnToTr(String en) {
        return AuroraTrDictionary.translate(en);
    }

    /** Base language code (e.g. "zh-CN" -> "zh-cn", "en-GB" -> "en", "pt-BR" -> "pt"). */
    private static String baseCodeForLabels(String lang) {
        String eff = resolveEffective(lang).toLowerCase(Locale.ROOT);
        if (eff.startsWith("zh-tw") || eff.startsWith("zh-hk") || eff.startsWith("zh-hant")) return "zh-tw";
        if (eff.startsWith("zh")) return "zh-cn";
        int dash = eff.indexOf('-');
        return dash > 0 ? eff.substring(0, dash) : eff;
    }

    /** Localized "When ON" behavioral badge across major global languages (zero English-only leakage). */
    public static String labelWhenOn(String lang) {
        switch (baseCodeForLabels(lang)) {
            case "vi": return "Khi B\u1eacT";
            case "tr": return "A\u00c7IKKEN";
            case "de": return "Wenn EIN";
            case "fr": return "Si ACTIV\u00c9";
            case "es": return "Al ACTIVAR";
            case "pt": return "Quando ATIVADO";
            case "ja": return "\u30aa\u30f3\u6642";
            case "ko": return "\ucf1c\uc9d0 \uc2dc";
            case "zh-cn": return "\u5f00\u542f\u65f6";
            case "zh-tw": return "\u958b\u555f\u6642";
            case "ar": return "\u0639\u0646\u062f \u0627\u0644\u062a\u0634\u063a\u064a\u0644";
            case "fa": return "\u0647\u0646\u06af\u0627\u0645 \u0631\u0648\u0634\u0646";
            case "he": return "\u05db\u05e9\u05e4\u05d5\u05e2\u05dc";
            case "ru": return "\u041a\u043e\u0433\u0434\u0430 \u0412\u041a\u041b.";
            case "uk": return "\u041a\u043e\u043b\u0438 \u0423\u0412\u0406\u041c\u041a.";
            case "id": return "Saat AKTIF";
            case "ms": return "Bila AKTIF";
            case "th": return "\u0e40\u0e21\u0e37\u0e48\u0e2d\u0e40\u0e1b\u0e34\u0e14";
            case "hi": return "\u091a\u093e\u0932\u0942 \u0939\u094b\u0928\u0947 \u092a\u0930";
            case "it": return "Se ATTIVO";
            case "pl": return "Gdy W\u0141.";
            case "nl": return "Indien AAN";
            case "sv": return "N\u00e4r P\u00c5";
            default: return "When ON";
        }
    }

    /** Localized "When OFF" behavioral badge across major global languages. */
    public static String labelWhenOff(String lang) {
        switch (baseCodeForLabels(lang)) {
            case "vi": return "Khi T\u1eaeT";
            case "tr": return "KAPALIYKEN";
            case "de": return "Wenn AUS";
            case "fr": return "Si D\u00c9SACTIV\u00c9";
            case "es": return "Al DESACTIVAR";
            case "pt": return "Quando DESATIVADO";
            case "ja": return "\u30aa\u30d5\u6642";
            case "ko": return "\uaebc\uc9d0 \uc2dc";
            case "zh-cn": return "\u5173\u95ed\u65f6";
            case "zh-tw": return "\u95dc\u9589\u6642";
            case "ar": return "\u0639\u0646\u062f \u0627\u0644\u0625\u064a\u0642\u0627\u0641";
            case "fa": return "\u0647\u0646\u06af\u0627\u0645 \u062e\u0627\u0645\u0648\u0634";
            case "he": return "\u05db\u05e9\u05db\u05d1\u05d5\u05d9";
            case "ru": return "\u041a\u043e\u0433\u0434\u0430 \u0412\u042b\u041a\u041b.";
            case "uk": return "\u041a\u043e\u043b\u0438 \u0412\u0418\u041c\u041a.";
            case "id": return "Saat NONAKTIF";
            case "ms": return "Bila NYAHAKTIF";
            case "th": return "\u0e40\u0e21\u0e37\u0e48\u0e2d\u0e1b\u0e34\u0e14";
            case "hi": return "\u092c\u0902\u0926 \u0939\u094b\u0928\u0947 \u092a\u0930";
            case "it": return "Se DISATTIVO";
            case "pl": return "Gdy WY\u0141.";
            case "nl": return "Indien UIT";
            case "sv": return "N\u00e4r AV";
            default: return "When OFF";
        }
    }

    /** Compact localized ON status pill text. */
    public static String labelStateOn(String lang) {
        switch (baseCodeForLabels(lang)) {
            case "vi": return "B\u1eacT";
            case "tr": return "A\u00c7IK";
            case "de": return "EIN";
            case "fr": return "ACTIF";
            case "es": return "ACTIVO";
            case "pt": return "ATIVO";
            case "ja": return "\u30aa\u30f3";
            case "ko": return "\ucf1c\uc9d0";
            case "zh-cn": return "\u5f00";
            case "zh-tw": return "\u958b";
            case "ar": return "\u062a\u0634\u063a\u064a\u0644";
            case "fa": return "\u0631\u0648\u0634\u0646";
            case "he": return "\u05e4\u05d5\u05e2\u05dc";
            case "ru": return "\u0412\u041a\u041b";
            case "uk": return "\u0423\u0412\u0406\u041c\u041a";
            case "id": return "AKTIF";
            case "th": return "\u0e40\u0e1b\u0e34\u0e14";
            case "it": return "ATTIVO";
            case "pl": return "W\u0141.";
            case "nl": return "AAN";
            default: return "ON";
        }
    }

    /** Compact localized OFF status pill text. */
    public static String labelStateOff(String lang) {
        switch (baseCodeForLabels(lang)) {
            case "vi": return "T\u1eaeT";
            case "tr": return "KAPALI";
            case "de": return "AUS";
            case "fr": return "INACTIF";
            case "es": return "INACTIVO";
            case "pt": return "INATIVO";
            case "ja": return "\u30aa\u30d5";
            case "ko": return "\uaebc\uc9d0";
            case "zh-cn": return "\u5173";
            case "zh-tw": return "\u95dc";
            case "ar": return "\u0625\u064a\u0642\u0627\u0641";
            case "fa": return "\u062e\u0627\u0645\u0648\u0634";
            case "he": return "\u05db\u05d1\u05d5\u05d9";
            case "ru": return "\u0412\u042b\u041a\u041b";
            case "uk": return "\u0412\u0418\u041c\u041a";
            case "id": return "NONAKTIF";
            case "th": return "\u0e1b\u0e34\u0e14";
            case "it": return "SPENTO";
            case "pl": return "WY\u0141.";
            case "nl": return "UIT";
            default: return "OFF";
        }
    }

    /** Compact localized "Restart required" micro-pill text. */
    public static String labelRestartPill(String lang) {
        switch (baseCodeForLabels(lang)) {
            case "vi": return "Kh\u1edfi \u0111\u1ed9ng l\u1ea1i";
            case "tr": return "Yeniden ba\u015flat";
            case "de": return "Neustart";
            case "fr": return "Red\u00e9marrer";
            case "es": return "Reiniciar";
            case "pt": return "Reiniciar";
            case "ja": return "\u518d\u8d77\u52d5";
            case "ko": return "\uc7ac\uc2dc\uc791";
            case "zh-cn": return "\u9700\u91cd\u542f";
            case "zh-tw": return "\u9700\u91cd\u555f";
            case "ar": return "\u0625\u0639\u0627\u062f\u0629 \u0627\u0644\u062a\u0634\u063a\u064a\u0644";
            case "ru": return "\u041f\u0435\u0440\u0435\u0437\u0430\u043f\u0443\u0441\u043a";
            case "id": return "Muat ulang";
            case "th": return "\u0e23\u0e35\u0e2a\u0e15\u0e32\u0e23\u0e4c\u0e17";
            case "it": return "Riavvia";
            case "pl": return "Restart";
            case "nl": return "Herstart";
            default: return "Restart";
        }
    }

    /** Compact localized "Instant / Live" micro-pill text. */
    public static String labelInstantPill(String lang) {
        switch (baseCodeForLabels(lang)) {
            case "vi": return "T\u1ee9c th\u00ec";
            case "tr": return "An\u0131nda";
            case "de": return "Sofort";
            case "fr": return "Instantan\u00e9";
            case "es": return "Al instante";
            case "pt": return "Imediato";
            case "ja": return "\u5373\u6642";
            case "ko": return "\uc989\uc2dc";
            case "zh-cn": return "\u5373\u65f6";
            case "zh-tw": return "\u5373\u6642";
            case "ar": return "\u0641\u0648\u0631\u064a";
            case "ru": return "\u0421\u0440\u0430\u0437\u0443";
            case "id": return "Instan";
            case "th": return "\u0e17\u0e31\u0e19\u0e17\u0e35";
            case "it": return "Immediato";
            case "pl": return "Natychmiast";
            case "nl": return "Direct";
            default: return "Instant";
        }
    }

    /** Compact localized "Active / In use" pill for selected single-choice rows. */
    public static String labelInUsePill(String lang) {
        switch (baseCodeForLabels(lang)) {
            case "vi": return "\u0110ang d\u00f9ng";
            case "tr": return "Etkin";
            case "de": return "Aktiv";
            case "fr": return "Actif";
            case "es": return "En uso";
            case "pt": return "Em uso";
            case "ja": return "\u4f7f\u7528\u4e2d";
            case "ko": return "\uc0ac\uc6a9 \uc911";
            case "zh-cn": return "\u4f7f\u7528\u4e2d";
            case "zh-tw": return "\u4f7f\u7528\u4e2d";
            case "ar": return "\u0646\u0634\u0637";
            case "ru": return "\u0410\u043a\u0442\u0438\u0432\u043d\u043e";
            case "id": return "Aktif";
            case "th": return "\u0e43\u0e0a\u0e49\u0e07\u0e32\u0e19\u0e2d\u0e22\u0e39\u0e48";
            default: return "Active";
        }
    }

    /** Compact localized hint prompting the user that tapping reveals full ON/OFF details. */
    public static String labelTapForOnOff(String lang) {
        switch (baseCodeForLabels(lang)) {
            case "vi": return "B\u1eadt / T\u1eaft";
            case "tr": return "A\u00e7\u0131k / Kapal\u0131";
            case "de": return "EIN / AUS";
            case "fr": return "Actif / Inactif";
            case "es": return "ON / OFF";
            case "ja": return "\u30aa\u30f3/\u30aa\u30d5\u8a73\u7d30";
            case "ko": return "\ucf1c\uc9d0/\uaebc\uc9d0";
            case "zh-cn": return "\u5f00\u5173\u8bf4\u660e";
            case "zh-tw": return "\u958b\u95dc\u8aaa\u660e";
            case "ar": return "\u062a\u0641\u0627\u0635\u064a\u0644 \u0627\u0644\u062a\u0634\u063a\u064a\u0644";
            case "ru": return "\u0412\u043a\u043b / \u0412\u044b\u043a\u043b";
            default: return "ON / OFF";
        }
    }

    /** Dynamic selected counter label for multi-choice sheets (RTL-safe isolated fraction). */
    public static String labelSelectedCount(String lang, int selected, int total) {
        String frac = "\u2066" + selected + " / " + total + "\u2069";
        switch (baseCodeForLabels(lang)) {
            case "vi": return "\u0110\u00e3 ch\u1ecdn: " + frac;
            case "tr": return "Se\u00e7ili: " + frac;
            case "de": return "Ausgew\u00e4hlt: " + frac;
            case "fr": return "S\u00e9lectionn\u00e9s : " + frac;
            case "es": return "Seleccionados: " + frac;
            case "ja": return "\u9078\u629e\u4e2d: " + frac;
            case "ko": return "\uc120\ud0dd\ub428: " + frac;
            case "zh-cn": return "\u5df2\u9009: " + frac;
            case "zh-tw": return "\u5df2\u9078: " + frac;
            case "ar": return "\u0627\u0644\u0645\u062d\u062f\u062f: " + frac;
            case "ru": return "\u0412\u044b\u0431\u0440\u0430\u043d\u043e: " + frac;
            default: return "Selected: " + frac;
        }
    }

    /**
     * Clear, truthful fallback description when a setting is turned OFF (restoring stock behavior)
     * across major languages for features that only declare an ON description.
     */
    public static String defaultWhenOffFallback(String lang, String appName) {
        String app = (appName == null || appName.trim().isEmpty()) ? "app" : appName.trim();
        switch (baseCodeForLabels(lang)) {
            case "vi":
                return "Kh\u00f4i ph\u1ee5c h\u00e0nh vi m\u1eb7c \u0111\u1ecbnh nguy\u00ean b\u1ea3n c\u1ee7a " + app
                    + ". T\u00ednh n\u0103ng n\u00e0y t\u1ea1m ng\u1eebng ho\u1ea1t \u0111\u1ed9ng v\u00e0 kh\u00f4ng can thi\u1ec7p v\u00e0o \u1ee9ng d\u1ee5ng.";
            case "tr":
                return "Varsay\u0131lan " + app
                    + " davran\u0131\u015f\u0131 geri y\u00fcklenir. Bu \u00f6zellik devre d\u0131\u015f\u0131 kal\u0131r ve herhangi bir de\u011fi\u015fiklik uygulamaz.";
            case "de":
                return "Stellt das originale Standardverhalten von " + app
                    + " wieder her. Diese Funktion bleibt vollst\u00e4ndig inaktiv.";
            case "fr":
                return "Restaure le comportement d\u2019origine de " + app
                    + ". Cette option reste enti\u00e8rement inactive sans effet secondaire.";
            case "es":
                return "Restaura el comportamiento original de " + app
                    + ". Esta funci\u00f3n permanece inactiva sin modificar la aplicaci\u00f3n.";
            case "ja":
                return app + " \u306e\u6a19\u6e96\u52d5\u4f5c\u306b\u623b\u3057\u307e\u3059\u3002\u3053\u306e\u6a5f\u80fd\u306f\u5b8c\u5168\u306b\u505c\u6b62\u3057\u3001\u30a2\u30d7\u30ea\u306b\u5e72\u6e09\u3057\u307e\u305b\u3093\u3002";
            case "ko":
                return app + "\uc758 \uae30\ubcf8 \ub3d9\uc791\uc73c\ub85c \ubcf5\uc6d0\ub429\ub2c8\ub2e4. \uc774 \uae30\ub2a5\uc740 \uc644\uc804\ud788 \ube44\ud65c\uc131\ud654\ub429\ub2c8\ub2e4.";
            case "zh-cn":
                return "\u6062\u590d " + app + " \u539f\u7248\u9ed8\u8ba4\u884c\u4e3a\uff0c\u6b64\u529f\u80fd\u5b8c\u5168\u505c\u7528\u4e14\u4e0d\u4f1a\u4ea7\u751f\u526f\u4f5c\u7528\u3002";
            case "zh-tw":
                return "\u6062\u5fa9 " + app + " \u539f\u7248\u9810\u8a2d\u884c\u70ba\uff0c\u6b64\u529f\u80fd\u5b8c\u5168\u505c\u7528\u4e14\u4e0d\u6703\u5e72\u64fe\u61c9\u7528\u3002";
            case "ar":
                return "\u064a\u0633\u062a\u0639\u064a\u062f \u0627\u0644\u0633\u0644\u0648\u0643 \u0627\u0644\u0623\u0635\u0644\u064a \u0627\u0644\u0627\u0641\u062a\u0631\u0627\u0636\u064a \u0644\u062a\u0637\u0628\u064a\u0642 " + app
                    + " \u062f\u0648\u0646 \u0623\u064a \u062a\u062f\u062e\u0644 \u0623\u0648 \u0622\u062b\u0627\u0631 \u062c\u0627\u0646\u0628\u064a\u0629.";
            case "ru":
                return "\u0412\u043e\u0441\u0441\u0442\u0430\u043d\u0430\u0432\u043b\u0438\u0432\u0430\u0435\u0442 \u0441\u0442\u0430\u043d\u0434\u0430\u0440\u0442\u043d\u043e\u0435 \u043f\u043e\u0432\u0435\u0434\u0435\u043d\u0438\u0435 " + app
                    + ". \u0424\u0443\u043d\u043a\u0446\u0438\u044f \u043f\u043e\u043b\u043d\u043e\u0441\u0442\u044c\u044e \u043e\u0442\u043a\u043b\u044e\u0447\u0435\u043d\u0430.";
            default:
                return "Restores stock " + app
                    + " default behavior. This hook stays completely inactive with zero side effects.";
        }
    }

    /**
     * Folds Vietnamese ({@code đ/Đ}), Turkish ({@code ı/İ/ş/ğ/ç/ö/ü}), Polish ({@code ł/Ł}),
     * German ({@code ß}), Nordic ({@code ø/æ}), Arabic diacritics/Alef variants, and combining marks
     * for instant diacritic-free live search across all 200+ languages and all patched apps.
     */
    public static String foldForSearch(String input) {
        if (input == null || input.isEmpty()) return "";
        StringBuilder pre = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '\u0111': // đ
                case '\u0110': // Đ
                    pre.append('d');
                    break;
                case '\u0131': // ı (Turkish dotless i)
                case '\u0130': // İ (Turkish dotted capital I)
                    pre.append('i');
                    break;
                case '\u0142': // ł
                case '\u0141': // Ł
                    pre.append('l');
                    break;
                case '\u00df': // ß
                    pre.append("ss");
                    break;
                case '\u00f8': // ø
                case '\u00d8': // Ø
                    pre.append('o');
                    break;
                case '\u00e6': // æ
                case '\u00c6': // Æ
                    pre.append("ae");
                    break;
                case '\u0622': // آ
                case '\u0623': // أ
                case '\u0625': // إ
                case '\u0671': // ٱ
                    pre.append('\u0627'); // ا
                    break;
                case '\u0649': // ى
                case '\u06cc': // ی (Persian/Kurdish/Urdu/Pashto Yeh)
                case '\u06d2': // ے (Urdu Barree Yeh)
                case '\u06cd': // ۍ (Pashto Yeh)
                    pre.append('\u064a'); // ي
                    break;
                case '\u06a9': // ک (Persian/Kurdish/Urdu/Pashto Kaf)
                case '\u06aa': // ڪ (Sindhi Swash Kaf)
                    pre.append('\u0643'); // ك
                    break;
                case '\u0629': // ة
                    pre.append('\u0647'); // ه
                    break;
                case '\u0640': // tatweel
                case '\u200c': // ZWNJ
                    break;
                default:
                    pre.append(c);
                    break;
            }
        }
        String nfd = Normalizer.normalize(pre.toString(), Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(nfd.length());
        for (int i = 0; i < nfd.length(); i++) {
            char c = nfd.charAt(i);
            int type = Character.getType(c);
            if (type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) {
                continue;
            }
            if (c >= 'A' && c <= 'Z') {
                out.append((char) (c + ('a' - 'A')));
            } else {
                out.append(Character.toLowerCase(c));
            }
        }
        return out.toString().trim();
    }

    /** Resets volatile active language state for pure-JVM unit tests. */
    public static void clearForTests() {
        activeLanguageMode = LANG_AUTO;
        dualLanguageSubtitleEnabled = false;
    }
}
