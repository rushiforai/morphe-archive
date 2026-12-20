package dev.jason.gboardpatches.extension.calculator;

import java.util.Locale;

/** Locale selection for calculator labels and announcements. */
final class GboardCalculatorText {
    private GboardCalculatorText() {}
    static String localized(String zh, String en) { return localized(zh, en, en); }
    static String localized(String zh, String bn, String en) { return localizedFor(Locale.getDefault(), zh, bn, en); }
    static String localizedFor(Locale locale, String zh, String bn, String en) {
        String lang = locale != null ? locale.getLanguage() : "";
        return "zh".equalsIgnoreCase(lang) ? zh : "bn".equalsIgnoreCase(lang) ? bn : en;
    }
}
