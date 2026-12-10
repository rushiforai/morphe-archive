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
     * Convenience selector for legacy bilingual {@code (en, vi)} call sites:
     * returns {@code vi} in Vietnamese, translates {@code en} via {@link AuroraTrDictionary} in
     * Turkish, and returns {@code en} in other locales.
     */
    public static String selectEnViOrTr(String mode, String en, String vi) {
        String eff = resolveEffective(mode);
        if (LANG_VI.equals(eff)) return vi != null ? vi : en;
        if (LANG_TR.equals(eff)) return translateEnToTr(en);
        return en;
    }

    /** Translates an English UI label, heading, or patch description into natural Turkish. */
    public static String translateEnToTr(String en) {
        return AuroraTrDictionary.translate(en);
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
    }
}
