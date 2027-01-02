package dev.electroundead.gboardvoice.tts;

import java.util.Locale;

/** Minimal RU/EN localization helper shared by built-in TTS engines and screens. */
final class TtsI18n {
    private TtsI18n() {}

    static boolean isRussian() {
        try {
            Locale loc = Locale.getDefault();
            return loc != null && "ru".equalsIgnoreCase(loc.getLanguage());
        } catch (Throwable ignored) {
            return true;
        }
    }

    static String tr(String ru, String en) {
        return isRussian() ? ru : en;
    }

    static String tr(String ru, String en, String ignoredEs) {
        return isRussian() ? ru : en;
    }
}
