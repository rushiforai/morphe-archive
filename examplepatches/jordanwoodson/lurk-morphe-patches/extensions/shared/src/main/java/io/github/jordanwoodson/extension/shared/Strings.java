package io.github.jordanwoodson.extension.shared;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Lurk's own text in the language the app is shown in. Everything Lurk shows to a person goes through
 * {@link #t(String)} with its English text, which is also the key: a text without a translation, or a
 * language without a file, shows the English. Data stays English and never comes here: settings keys, the
 * exported settings file, the bug report text, log lines.
 *
 * <p>The translations are in the patches' resources, one file per language (lurk/strings/es.json). Each app's
 * settings patch writes what that app can show to {@code assets/lurk/strings-<language>.json}, a JSON object
 * of English text to translated text, which is read here the first time that language is needed.
 *
 * <p>The language is the one of the screen the app showed last (its configuration's first locale, which follows
 * Android's per-app language), unless the Language choice on the Lurk settings screen names one.
 */
public final class Strings {
    /** The Language choice's key and its "follow the app" value. Never renamed. */
    public static final String KEY = "language";
    public static final String SYSTEM = "system";
    private static final String ENGLISH = "en";
    private static final String CHINESE = "zh";
    /** Where Chinese without a named script is written in Traditional characters. */
    private static final List<String> TRADITIONAL_REGIONS = Arrays.asList("TW", "HK", "MO");
    private static final int MAX_BYTES = 1024 * 1024;
    private static final Table NONE = new Table(Locale.ENGLISH, Collections.emptyMap());

    /** A language's texts, English to translated; empty for English and for a language Lurk has no file for. */
    private static final class Table {
        final Locale locale;
        final Map<String, String> texts;

        Table(Locale locale, Map<String, String> texts) {
            this.locale = locale;
            this.texts = texts;
        }
    }

    /** The tables read so far, by the language tag that was asked for. */
    private static final Map<String, Table> TABLES = new ConcurrentHashMap<>();
    /** The locale of the screen the app showed last, or null before any. */
    private static volatile Locale shown;
    /** The Language choice as last read, or null to read it again. */
    private static volatile String choice;
    private static volatile Table current;
    /** Goes up whenever the language may have changed, so a table worked out before that isn't kept after it. */
    private static final AtomicInteger CHANGES = new AtomicInteger();

    private Strings() {
    }

    /** {@code english} in the shown language, or as it is when there is no translation for it. Null stays null. */
    public static String t(String english) {
        if (english == null) return null;
        String translated = table().texts.get(english);
        return translated == null ? english : translated;
    }

    /**
     * {@code english} in the shown language with its placeholders ({@code %s}, {@code %d}, {@code %1$s}) filled
     * in. A translation whose placeholders don't fit the arguments falls back to the English.
     */
    public static String format(String english, Object... args) {
        Table table = table();
        String translated = table.texts.get(english);
        if (translated != null) {
            try {
                return String.format(table.locale, translated, args);
            } catch (IllegalFormatException e) {
                Logger.w("strings: bad placeholders in the " + table.locale.getLanguage() + " text for: " + english);
            }
        }
        return String.format(Locale.ROOT, english, args);
    }

    /**
     * Marks {@code english} as a text that is translated where it is shown, by a {@link #t(String)} on a
     * variable: it returns its argument. For texts that are kept (a notice the settings screen shows later) or
     * picked from several, so the language is the one at the time of showing and tests/shared/test_strings.py
     * still finds the text.
     */
    public static String later(String english) {
        return english;
    }

    /** The locale texts are shown in, for sorting and for formatting numbers next to them. */
    public static Locale locale() {
        return table().locale;
    }

    /** Whether texts are shown in a language other than English, so English order and wording don't apply. */
    public static boolean translated() {
        return !table().texts.isEmpty();
    }

    /**
     * {@code text} for comparing with what someone typed: lower case, without accents, so "sesion" finds
     * "sesión".
     */
    public static String fold(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase(Locale.ROOT);
        boolean ascii = true;
        for (int i = 0; i < lower.length() && ascii; i++) ascii = lower.charAt(i) < 0x80;
        if (ascii) return lower;
        StringBuilder out = new StringBuilder(lower.length());
        String split = Normalizer.normalize(lower, Normalizer.Form.NFD);
        for (int i = 0; i < split.length(); i++) {
            char c = split.charAt(i);
            if (Character.getType(c) != Character.NON_SPACING_MARK) out.append(c);
        }
        return out.toString();
    }

    /**
     * What someone typed into a search as the words to look for, folded: split at spaces, and where Chinese
     * characters meet letters or digits, since "7TV表情" is typed without the space "7TV 表情" is shown with.
     */
    public static List<String> words(String typed) {
        List<String> words = new ArrayList<>();
        String text = fold(typed);
        int start = 0;
        for (int i = 0; i <= text.length(); i++) {
            boolean end = i == text.length() || Character.isWhitespace(text.charAt(i));
            if (!end && (i == start || !scriptChanges(text.charAt(i - 1), text.charAt(i)))) continue;
            if (i > start) words.add(text.substring(start, i));
            start = end ? i + 1 : i;
        }
        return words;
    }

    private static boolean scriptChanges(char before, char after) {
        return Character.isLetterOrDigit(before) && Character.isLetterOrDigit(after)
                && Character.isIdeographic(before) != Character.isIdeographic(after);
    }

    /** A screen of the app is in front: its language is the one to follow. */
    public static void follow(Context screen) {
        if (screen == null) return;
        try {
            Locale locale = locale(screen.getResources().getConfiguration());
            if (locale != null && !locale.equals(shown)) {
                shown = locale;
                CHANGES.incrementAndGet();
                current = null;
            }
        } catch (RuntimeException e) {
            Logger.d("strings: no locale from " + screen.getClass().getSimpleName() + ": " + e);
        }
    }

    /** The Language choice may have changed: read it again at the next text. */
    public static void refresh() {
        CHANGES.incrementAndGet();
        choice = null;
        current = null;
    }

    private static Table table() {
        Table table = current;
        if (table != null) return table;
        int changes = CHANGES.get();
        String chosen = choice;
        boolean keep = chosen != null;
        if (chosen == null) {
            chosen = Settings.language();
            // Not kept while the settings can't be read yet (no context, or a locked device).
            keep = Settings.ready();
            if (keep && changes == CHANGES.get()) choice = chosen;
        }
        Locale locale;
        if (SYSTEM.equals(chosen) || chosen.isEmpty()) {
            locale = shown;
            if (locale == null) locale = appLocale();
        } else {
            locale = Locale.forLanguageTag(chosen);
        }
        if (locale == null) return NONE;
        table = load(locale);
        // A table found without a context or readable settings isn't kept: the next text looks again.
        if (table != null && keep && changes == CHANGES.get()) current = table;
        return table == null ? NONE : table;
    }

    private static Locale appLocale() {
        Context context = Settings.appContext();
        if (context != null) {
            try {
                return locale(context.getResources().getConfiguration());
            } catch (RuntimeException e) {
                Logger.d("strings: no app locale: " + e);
            }
        }
        return Locale.getDefault();
    }

    /**
     * The language of a screen with this configuration: its first locale, or the one asked for (Android's list, or the
     * per-app language) when Lurk is translated into it and the app isn't. Rumble has no Chinese resources, so
     * Android puts the next language of the list, or English, first in the configuration's copy of it.
     */
    private static Locale locale(Configuration configuration) {
        if (configuration == null) return null;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return configuration.locale;
        LocaleList given = configuration.getLocales();
        if (given.isEmpty()) return null;
        LocaleList asked = LocaleList.getDefault();
        // The same list in another order. One of another length has a language the app set for itself, which stays.
        if (asked.size() == given.size() && given.indexOf(asked.get(0)) > 0) {
            Table table = load(asked.get(0));
            if (table != null && !table.texts.isEmpty()) return asked.get(0);
        }
        return given.get(0);
    }

    /**
     * The table for {@code locale}: the first of its {@link #names files} that is there, else none (English).
     * Null when there is no context to read assets with yet.
     */
    private static Table load(Locale locale) {
        String language = locale.getLanguage();
        if (language.isEmpty() || ENGLISH.equals(language)) return NONE;
        String tag = locale.toLanguageTag();
        Table known = TABLES.get(tag);
        if (known != null) return known;
        Context context = Settings.appContext();
        if (context == null) return null;
        Table table = NONE;
        for (String name : names(locale)) {
            Map<String, String> texts = read(context, name);
            if (texts != null) {
                table = new Table(locale, texts);
                break;
            }
        }
        TABLES.put(tag, table);
        return table;
    }

    /**
     * The files that can have {@code locale}'s texts, the closest first: its whole tag, its language and region, its
     * language. Chinese goes by script instead, because someone who reads Traditional is better served by English
     * than by Simplified: {@code zh-Hans} serves zh-CN, zh-SG and plain zh, and zh-TW, zh-HK and zh-MO only
     * get a {@code zh-Hant} file. A script the locale names wins over what its region writes.
     */
    private static Set<String> names(Locale locale) {
        String base = locale.getLanguage(), country = locale.getCountry();
        Set<String> names = new LinkedHashSet<>();
        names.add(locale.toLanguageTag());
        if (CHINESE.equals(base)) {
            String script = locale.getScript();
            if (script.isEmpty()) script = TRADITIONAL_REGIONS.contains(country) ? "Hant" : "Hans";
            base += "-" + script;
        }
        if (!country.isEmpty()) names.add(base + "-" + country);
        names.add(base);
        return names;
    }

    /** The texts in {@code assets/lurk/strings-<name>.json}, or null when the app has no such file. */
    private static Map<String, String> read(Context context, String name) {
        // A tag is letters, digits and hyphens; anything else names no file the patches wrote.
        if (!name.matches("[A-Za-z0-9-]{2,35}")) return null;
        byte[] bytes;
        try (InputStream input = context.getAssets().open("lurk/strings-" + name + ".json")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = input.read(buffer)) != -1; ) {
                if (out.size() + n > MAX_BYTES) throw new IllegalStateException("too large");
                out.write(buffer, 0, n);
            }
            bytes = out.toByteArray();
        } catch (java.io.IOException | RuntimeException e) {
            // No file for this name: the usual case for every language Lurk has no translation for.
            return null;
        }
        try {
            JSONObject json = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            Map<String, String> texts = new HashMap<>(json.length() * 2);
            for (Iterator<String> keys = json.keys(); keys.hasNext(); ) {
                String english = keys.next();
                String translated = json.optString(english, "");
                if (!translated.isEmpty()) texts.put(english, translated);
            }
            Logger.d("strings: " + texts.size() + " texts for " + name);
            return texts;
        } catch (org.json.JSONException | RuntimeException e) {
            Logger.w("strings: unreadable texts for " + name + ", showing English: " + e.getClass().getSimpleName());
            return Collections.emptyMap();
        }
    }
}
