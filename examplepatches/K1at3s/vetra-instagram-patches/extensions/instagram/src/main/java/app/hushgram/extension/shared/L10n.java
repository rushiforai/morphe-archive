/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared;

import android.content.Context;
import android.icu.text.PluralRules;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;

/** The ported features' text: English, or HushGram's own Turkish on a phone in Turkish. */
public final class L10n {
    private static final char FIRST_STRONG_ISOLATE = 0x2068;
    private static final char POP_DIRECTIONAL_ISOLATE = 0x2069;

    private static volatile Map<String, String> turkish;

    private L10n() {
    }

    public static String t(String english) {
        return table().getOrDefault(english, english);
    }

    public static String t(Context context, String english) {
        return t(english);
    }

    public static String f(String english, Object... args) {
        try {
            return String.format(locale(), t(english), args);
        } catch (RuntimeException badTranslation) {
            return String.format(Locale.ROOT, english, args);
        }
    }

    public static String f(Context context, String english, Object... args) {
        return f(english, args);
    }

    public static String quantity(Context context, long count, String one, String other) {
        return quantity(count, one, other, count);
    }

    public static String quantity(long count, String one, String other, Object... args) {
        boolean single = "one".equals(PluralRules.forLocale(textLocale(null)).select(count)) && (count == 1 || one.indexOf('%') >= 0);
        return f(single ? one : other, args);
    }

    /** Text from outside, such as a name, kept from turning the words around it. */
    public static String isolate(CharSequence text) {
        return text == null || text.length() == 0 ? "" : FIRST_STRONG_ISOLATE + text.toString() + POP_DIRECTIONAL_ISOLATE;
    }

    public static Locale locale() {
        Context context = Utils.settingsReady() ? Utils.getContext() : null;
        return context == null ? Locale.getDefault() : context.getResources().getConfiguration().getLocales().get(0);
    }

    /** The language the text comes out in. */
    public static Locale textLocale(Context context) {
        Locale locale = locale();
        return isTurkish(locale) ? locale : Locale.ENGLISH;
    }

    private static boolean isTurkish(Locale locale) {
        return "tr".equals(locale.getLanguage());
    }

    private static Map<String, String> table() {
        if (!isTurkish(locale())) return Collections.emptyMap();
        Map<String, String> known = turkish;
        if (known == null) turkish = known = TurkishText.build();
        return known;
    }
}
