package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.os.LocaleList;

import java.util.HashMap;
import java.util.Locale;

import io.github.forsigh.waze.extension.audioapps.settings.ForsighSettings;

/**
 * The driving assistant's visible text in the 34 languages Waze ships. The English sentence is the key,
 * so a missing entry reads English. The language is Waze's own (its resource configuration, so a
 * per-app language counts), re-read every two seconds. Digits stay Latin, as on Waze's map.
 */
public final class T {
    private static final HashMap<String, HashMap<String, String>> TABLE = new HashMap<>(512);
    private static volatile String lang;
    private static volatile long readAt;
    private static volatile Locale locale = Locale.ROOT;

    static {
        TStrings.fill();
    }

    private T() {
    }

    /** One entry: the English text, then language/text pairs. */
    static void put(String english, String... pairs) {
        HashMap<String, String> entry = new HashMap<>(32);
        for (int i = 0; i + 1 < pairs.length; i += 2) entry.put(pairs[i], pairs[i + 1]);
        TABLE.put(english, entry);
    }

    /** One translation of one key (the generated table fills the languages one by one). */
    static void add(String english, String language, String text) {
        if (text == null || text.isEmpty()) return;
        HashMap<String, String> entry = TABLE.get(english);
        if (entry == null) {
            entry = new HashMap<>(32);
            TABLE.put(english, entry);
        }
        entry.put(language, text);
    }

    static String lang() {
        long now = System.currentTimeMillis();
        String l = lang;
        if (l == null || now - readAt > 2000) {
            l = read();
            lang = l;
            readAt = now;
        }
        return l;
    }

    static Locale locale() {
        lang();
        return locale;
    }

    private static String read() {
        Locale loc = null;
        try {
            Context context = Drive.app();
            if (context != null) {
                LocaleList list = context.getResources().getConfiguration().getLocales();
                if (!list.isEmpty()) loc = list.get(0);
            }
        } catch (Throwable ignored) {
        }
        if (loc == null) loc = Locale.getDefault();
        locale = loc;
        try {
            Context app = Drive.app();
            String chosen = app == null ? "" : ForsighSettings.text(app, ForsighSettings.KEY_PANEL_LANG, "");
            if (chosen != null && !chosen.isEmpty()) {
                locale = Locale.forLanguageTag(chosen.replace('_', '-'));
                return chosen;
            }
        } catch (Throwable ignored) {
        }
        String language = loc.getLanguage();
        if ("in".equals(language)) return "id";
        if ("iw".equals(language)) return "he";
        if ("no".equals(language)) return "nb";
        if ("zh".equals(language)) {
            String script = loc.getScript(), country = loc.getCountry();
            boolean traditional = "Hant".equals(script)
                    || (script.isEmpty() && ("TW".equals(country) || "HK".equals(country) || "MO".equals(country)));
            return traditional ? "zh_TW" : "zh";
        }
        return language;
    }

    /** The text for {@code english} in Waze's language, else English. */
    public static String t(String english) {
        String l = lang();
        if ("en".equals(l)) return english;
        HashMap<String, String> entry = TABLE.get(english);
        if (entry == null) return english;
        String text = entry.get(l);
        if (text == null && "zh_TW".equals(l)) text = entry.get("zh");
        return text != null ? text : english;
    }

    /**
     * A number formatted with Latin digits ({@code "1.899"}) given the decimal comma when Waze's language
     * writes one ("1,899 €" in French), as Waze's own prices do. Only the separator changes. Pure.
     */
    static String decimal(String latin) {
        return decimal(latin, locale());
    }

    static String decimal(String latin, Locale loc) {
        if (latin == null || loc == null) return latin;
        try {
            char sep = java.text.DecimalFormatSymbols.getInstance(loc).getDecimalSeparator();
            return sep == ',' ? latin.replace('.', ',') : latin;
        } catch (Throwable ignored) {
            return latin;
        }
    }

    /** {@link #t} with {@link String#format} applied; Latin digits; English if a translation is broken. */
    public static String f(String english, Object... args) {
        try {
            return String.format(Locale.ROOT, t(english), args);
        } catch (Throwable broken) {
            try {
                return String.format(Locale.ROOT, english, args);
            } catch (Throwable ignored) {
                return english;
            }
        }
    }

    /**
     * A count with its noun: {@code one} (an English key such as "1 check") when the count is 1 and
     * the language has that line, else {@code many} formatted with the count.
     */
    public static String n(int count, String one, String many) {
        if (count == 1) {
            String l = lang();
            HashMap<String, String> entry = TABLE.get(one);
            if ("en".equals(l) || (entry != null && entry.get(l) != null)) return t(one);
        }
        return f(many, count);
    }

    /** Upper case in Waze's language (Turkish i). */
    static String upper(String text) {
        return text.toUpperCase(locale());
    }

    /** Number of English keys with a table entry (diagnostics, tests). */
    static int size() {
        return TABLE.size();
    }

    /** The table entry of a key (tests). */
    static HashMap<String, String> entry(String english) {
        return TABLE.get(english);
    }
}
