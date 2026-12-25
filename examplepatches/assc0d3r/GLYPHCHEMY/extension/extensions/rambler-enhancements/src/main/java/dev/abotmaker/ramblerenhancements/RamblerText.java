package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.icu.text.PluralRules;
import android.os.Build;

import java.util.Locale;

/**
 * Runtime localization resolver for Rambler Enhancements.
 *
 * <p>Morphe extensions carry compiled dex classes rather than merged Android resource tables inside
 * the host Gboard APK. Strings are maintained as standard Android XML under
 * {@code extensions/extension/src/main/settings-text/} and compiled into {@link RamblerTextCatalog}
 * at build time with automatic English fallback for partial translations.</p>
 */
public final class RamblerText {
    public static final String LANGUAGE_ENGLISH = "en";
    public static final String LANGUAGE_SYSTEM = RamblerEnhancementsSettings.UI_LANGUAGE_SYSTEM;

    private RamblerText() {
    }

    public static String get(Context context, int resId) {
        String resolved = resolveText(resId, resolveLanguageTag(context));
        if (resolved != null) {
            return resolved;
        }
        if (context != null) {
            try {
                return context.getString(resId);
            } catch (Throwable ignored) {
                // Extension R.string IDs do not exist in the host Gboard APK's resources.arsc.
            }
        }
        return "";
    }

    public static String format(Context context, int resId, Object... args) {
        String languageTag = resolveLanguageTag(context);
        String resolved = formatTemplate(languageTag, resolveText(resId, languageTag), args);
        if (resolved != null) {
            return resolved;
        }
        if (context != null) {
            try {
                return context.getString(resId, args);
            } catch (Throwable ignored) {
                // Fallback below.
            }
        }
        return "";
    }

    public static String quantity(Context context, int resId, int count) {
        return quantity(context, resId, count, Integer.valueOf(count));
    }

    public static String quantity(Context context, int resId, int count, Object... args) {
        String languageTag = resolveLanguageTag(context);
        String resolved = quantityInLanguage(resId, languageTag, count, args);
        if (resolved != null) {
            return resolved;
        }
        if (context != null) {
            try {
                return context.getResources().getQuantityString(resId, count, args);
            } catch (Throwable ignored) {
                // Fallback below.
            }
        }
        return "";
    }

    public static String getInLanguage(int resId, String languageTag) {
        return resolveText(resId, normalizeLanguageTag(languageTag));
    }

    public static String formatInLanguage(int resId, String languageTag, Object... args) {
        String normalized = normalizeLanguageTag(languageTag);
        return formatTemplate(normalized, resolveText(resId, normalized), args);
    }

    public static String quantityInLanguage(
            int resId, String languageTag, int count, Object... args) {
        String normalized = normalizeLanguageTag(languageTag);
        String category = pluralCategory(normalized, count);
        String template = RamblerTextCatalog.quantityTemplate(resId, normalized, category);
        return formatTemplate(normalized, template, args);
    }

    public static String[] supportedLanguageTags() {
        return RamblerTextCatalog.supportedLanguageTags();
    }

    public static String resolveLanguageTag(Context context) {
        if (context != null) {
            try {
                String pref = RamblerEnhancementsSettings.readUiLanguage(context);
                if (pref != null && !LANGUAGE_SYSTEM.equalsIgnoreCase(pref)) {
                    return normalizeLanguageTag(pref);
                }
            } catch (Throwable ignored) {
                // Safe fallback to system locale when preferences are unavailable.
            }
        }
        return resolveSystemLanguageTag(context);
    }

    public static String resolveSystemLanguageTag(Context context) {
        Locale locale = extractLocale(context);
        return matchSupportedLocale(locale);
    }

    public static String displayNameForLanguageTag(Context context, String languageTag) {
        if (languageTag == null || LANGUAGE_SYSTEM.equalsIgnoreCase(languageTag)) {
            String effective = resolveSystemLanguageTag(context);
            return format(
                    context,
                    R.string.rambler_ui_language_system_value,
                    nativeDisplayName(effective));
        }
        return nativeDisplayName(normalizeLanguageTag(languageTag));
    }

    static String nativeDisplayName(String languageTag) {
        if (LANGUAGE_ENGLISH.equals(languageTag)) {
            return "English";
        }
        if ("zh-Hant".equals(languageTag)) {
            return "\u7e41\u9ad4\u4e2d\u6587";
        }
        if ("zh-Hans".equals(languageTag)) {
            return "\u7b80\u4f53\u4e2d\u6587";
        }
        Locale locale = Locale.forLanguageTag(languageTag);
        String display = locale.getDisplayName(locale);
        if (display == null || display.trim().isEmpty()) {
            return languageTag;
        }
        return display.substring(0, 1).toUpperCase(locale) + display.substring(1);
    }

    static String normalizeLanguageTag(String languageTag) {
        if (languageTag == null) {
            return LANGUAGE_ENGLISH;
        }
        String trimmed = languageTag.trim();
        if (trimmed.isEmpty() || LANGUAGE_SYSTEM.equalsIgnoreCase(trimmed)) {
            return LANGUAGE_ENGLISH;
        }
        if (RamblerTextCatalog.isSupportedLanguageTag(trimmed)) {
            return trimmed;
        }
        return matchSupportedLocale(Locale.forLanguageTag(trimmed.replace('_', '-')));
    }

    static String pluralCategory(String languageTag, int count) {
        String tag = (languageTag == null || languageTag.isEmpty())
                ? LANGUAGE_ENGLISH : languageTag;
        double absCount = Math.abs((double) count);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Locale locale = Locale.forLanguageTag(tag);
                PluralRules rules = PluralRules.forLocale(locale);
                if (rules != null) {
                    String selected = rules.select(absCount);
                    if (selected != null && !selected.isEmpty()) {
                        return selected;
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall through to deterministic CLDR fallback.
        }
        return fallbackPluralCategory(tag, Math.abs(count));
    }

    static String fallbackPluralCategory(String languageTag, int absCount) {
        String lang = Locale.forLanguageTag(languageTag).getLanguage().toLowerCase(Locale.ROOT);
        if ("ru".equals(lang) || "uk".equals(lang) || "be".equals(lang)
                || "sr".equals(lang) || "hr".equals(lang) || "bs".equals(lang)) {
            int mod10 = absCount % 10;
            int mod100 = absCount % 100;
            if (mod10 == 1 && mod100 != 11) {
                return "one";
            }
            if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) {
                return "few";
            }
            return "many";
        }
        if ("pl".equals(lang)) {
            int mod10 = absCount % 10;
            int mod100 = absCount % 100;
            if (absCount == 1) {
                return "one";
            }
            if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) {
                return "few";
            }
            return "many";
        }
        if ("cs".equals(lang) || "sk".equals(lang)) {
            if (absCount == 1) {
                return "one";
            }
            if (absCount >= 2 && absCount <= 4) {
                return "few";
            }
            return "other";
        }
        if ("zh".equals(lang) || "ja".equals(lang) || "ko".equals(lang)
                || "vi".equals(lang) || "th".equals(lang) || "id".equals(lang)) {
            return "other";
        }
        if ("fr".equals(lang)) {
            return (absCount == 0 || absCount == 1) ? "one" : "other";
        }
        return absCount == 1 ? "one" : "other";
    }

    private static String resolveText(int resId, String languageTag) {
        return RamblerTextCatalog.template(resId, languageTag);
    }

    private static String formatTemplate(String languageTag, String template, Object... args) {
        if (template == null) {
            return null;
        }
        if (args == null || args.length == 0) {
            return template;
        }
        Locale formatLocale = (languageTag == null || LANGUAGE_ENGLISH.equals(languageTag))
                ? Locale.US
                : Locale.forLanguageTag(languageTag);
        try {
            return String.format(formatLocale, template, args);
        } catch (Throwable ignored) {
            return template;
        }
    }

    private static Locale extractLocale(Context context) {
        if (context == null) {
            return Locale.getDefault();
        }
        try {
            if (context.getResources() == null) {
                return Locale.getDefault();
            }
            Configuration config = context.getResources().getConfiguration();
            if (config == null) {
                return Locale.getDefault();
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                    && config.getLocales() != null
                    && !config.getLocales().isEmpty()) {
                Locale locale = config.getLocales().get(0);
                return locale != null ? locale : Locale.getDefault();
            }
            @SuppressWarnings("deprecation")
            Locale legacy = config.locale;
            return legacy != null ? legacy : Locale.getDefault();
        } catch (Throwable ignored) {
            return Locale.getDefault();
        }
    }

    private static String matchSupportedLocale(Locale locale) {
        if (locale == null) {
            return LANGUAGE_ENGLISH;
        }
        String language = canonicalizeLanguage(locale.getLanguage());
        if (language.isEmpty()) {
            return LANGUAGE_ENGLISH;
        }
        String script = locale.getScript();
        String country = locale.getCountry();

        if ("zh".equals(language)) {
            if (isTraditionalChinese(script, country)
                    && RamblerTextCatalog.isSupportedLanguageTag("zh-Hant")) {
                return "zh-Hant";
            }
            if (RamblerTextCatalog.isSupportedLanguageTag("zh-Hans")) {
                return "zh-Hans";
            }
        }

        if (script != null && !script.isEmpty()) {
            String langScript = language + "-" + script;
            if (RamblerTextCatalog.isSupportedLanguageTag(langScript)) {
                return langScript;
            }
        }
        if (country != null && !country.isEmpty()) {
            String langCountry = language + "-" + country.toUpperCase(Locale.ROOT);
            if (RamblerTextCatalog.isSupportedLanguageTag(langCountry)) {
                return langCountry;
            }
        }
        if (RamblerTextCatalog.isSupportedLanguageTag(language)) {
            return language;
        }
        return LANGUAGE_ENGLISH;
    }

    private static String canonicalizeLanguage(String language) {
        if (language == null) {
            return "";
        }
        String lower = language.toLowerCase(Locale.ROOT);
        if ("in".equals(lower)) {
            return "id";
        }
        if ("iw".equals(lower)) {
            return "he";
        }
        if ("ji".equals(lower)) {
            return "yi";
        }
        return lower;
    }

    private static boolean isTraditionalChinese(String script, String country) {
        if ("Hant".equalsIgnoreCase(script)) {
            return true;
        }
        return "TW".equalsIgnoreCase(country)
                || "HK".equalsIgnoreCase(country)
                || "MO".equalsIgnoreCase(country);
    }
}
