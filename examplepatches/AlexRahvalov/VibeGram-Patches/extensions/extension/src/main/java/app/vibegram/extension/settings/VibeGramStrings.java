package app.vibegram.extension.settings;

import java.util.Locale;

/**
 * Dynamic EN / RU localization helper driven by Telegram's active in-app language
 * (via VibeGramLocale -> LocaleController.getLocaleStringIso639() / Ln76.I0()).
 *
 * Russian ("ru", "ru-*") renders Russian strings; English and all other languages
 * render English strings. Evaluated lazily on render so switching Telegram's language
 * updates all VibeGram screens without restarting the app.
 */
public final class VibeGramStrings {
    public interface LanguageProvider {
        String getTelegramLangCode();
    }

    public interface TextProvider {
        String getText();
    }

    private static volatile LanguageProvider languageProvider;

    private VibeGramStrings() {
    }

    public static void setLanguageProvider(LanguageProvider provider) {
        languageProvider = provider;
    }

    public static String getLanguageCode() {
        String code = null;
        LanguageProvider provider = languageProvider;
        if (provider != null) {
            try {
                code = provider.getTelegramLangCode();
            } catch (Throwable t) {
                VibeGramLog.warn("strings.tgLang", t);
                code = null;
            }
        }
        if (code == null || code.trim().length() == 0) {
            try {
                Locale def = Locale.getDefault();
                if (def != null) {
                    code = def.getLanguage();
                }
            } catch (Throwable t) {
                VibeGramLog.warn("strings.defaultLocale", t);
                code = null;
            }
        }
        if (code == null || code.trim().length() == 0) {
            return "en";
        }
        return code.trim().toLowerCase(Locale.US);
    }

    public static boolean isRussian() {
        String code = getLanguageCode();
        return "ru".equals(code) || code.startsWith("ru-") || code.startsWith("ru_");
    }

    public static String pick(String ru, String en) {
        return isRussian() ? ru : en;
    }

    public static TextProvider text(final String ru, final String en) {
        return new TextProvider() {
            @Override
            public String getText() {
                return pick(ru, en);
            }
        };
    }

    public static TextProvider literal(final String value) {
        if (value == null) {
            return null;
        }
        return new TextProvider() {
            @Override
            public String getText() {
                return value;
            }
        };
    }
}
