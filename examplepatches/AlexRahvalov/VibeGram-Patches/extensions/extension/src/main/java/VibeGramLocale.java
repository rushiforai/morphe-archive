import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramStrings;

/**
 * Unnamed-package bridge exposing Telegram's active in-app language (Ln76.I0())
 * to VibeGramStrings without leaking compile-only stubs into named packages.
 */
public final class VibeGramLocale implements VibeGramStrings.LanguageProvider {
    private static final VibeGramLocale INSTANCE = new VibeGramLocale();
    private static volatile boolean installed;

    private VibeGramLocale() {
    }

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        VibeGramStrings.setLanguageProvider(INSTANCE);
    }

    @Override
    public String getTelegramLangCode() {
        try {
            return n76.I0();
        } catch (Throwable t) {
            VibeGramLog.warn("locale.getLang", t);
            return null;
        }
    }
}
