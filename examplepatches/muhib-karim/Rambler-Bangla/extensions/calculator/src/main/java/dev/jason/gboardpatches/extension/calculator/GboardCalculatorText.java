package dev.jason.gboardpatches.extension.calculator;

import java.util.Locale;

/** Locale selection for calculator labels and announcements. */
final class GboardCalculatorText {
    private GboardCalculatorText() {
    }

    static String localized(String chinese, String english) {
        return localized(chinese, english, english);
    }

    static String localized(String chinese, String bengali, String english) {
        return localizedFor(Locale.getDefault(), chinese, bengali, english);
    }

    static String localizedFor(Locale locale, String chinese, String bengali, String english) {
        String language = locale != null ? locale.getLanguage() : "";
        if ("zh".equalsIgnoreCase(language)) {
            return chinese;
        }
        if ("bn".equalsIgnoreCase(language)) {
            return bengali;
        }
        return english;
    }
}
