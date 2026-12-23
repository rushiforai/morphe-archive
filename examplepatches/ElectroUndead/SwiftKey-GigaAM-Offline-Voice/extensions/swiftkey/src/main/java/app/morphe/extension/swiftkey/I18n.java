package app.morphe.extension.swiftkey;

import java.util.Locale;

/**
 * Picks a text for the device language. Extensions cannot ship Android string resources, so each
 * text is written out in every language at the call site.
 *
 * <p>Russian, Ukrainian and Belarusian devices keep the original Russian texts, Spanish devices get
 * Spanish, and every other language gets English.
 */
public final class I18n {
    private I18n() {
    }

    /** The UI language for {@code language} (an ISO 639 code): "ru", "es" or "en". */
    static String uiLanguage(String language) {
        switch (language) {
            case "ru":
            case "uk":
            case "be":
                return "ru";
            case "es":
                return "es";
            default:
                return "en";
        }
    }

    /** {@code ru}, {@code en} or {@code es}, whichever matches the device language. */
    public static String tr(String ru, String en, String es) {
        switch (uiLanguage(Locale.getDefault().getLanguage())) {
            case "ru":
                return ru;
            case "es":
                return es;
            default:
                return en;
        }
    }
}
