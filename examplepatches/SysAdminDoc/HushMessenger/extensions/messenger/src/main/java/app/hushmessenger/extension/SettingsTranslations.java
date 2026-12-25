package app.hushmessenger.extension;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Translations of the settings screen, one table per language tag: "pt-BR" for one region, or "pt" for all of them.
 * A table pairs each SettingsText id, and each control key plus ".title" or ".description", with its text. It has to
 * cover every id and keep every format placeholder, or SettingsTranslationTest fails. Each table is written as text in
 * src/main/l10n (pt-BR.tsv for a SettingsTextPtBr) and the build turns it into a plain Java class, so the tables can't
 * collide with the resource IDs in Messenger's own APK.
 */
final class SettingsTranslations {
    private SettingsTranslations() { }

    static final Map<String, Map<String, String>> LOCALES = new HashMap<>();

    static {
        // Each table loads the first time something reads it, so a phone in English never loads one, and one in Spanish
        // loads only Spanish. Add a locale with src/main/l10n/pt-BR.tsv and one line here:
        // later("pt-BR", () -> SettingsTextPtBr.TEXT);
        Map<String, String> traditional = new Later("zh-TW", () -> SettingsTextZhTw.TEXT);
        LOCALES.put("zh-TW", traditional);
        // Traditional Chinese anywhere else (zh-Hant-HK, and zh-HK or zh-MO, which imply it), from the same table.
        // Simplified stays English.
        LOCALES.put("zh-Hant", traditional);
        // Vietnamese is written the same everywhere, so one table covers vi-VN and any other region.
        later("vi", () -> SettingsTextVi.TEXT);
        // Thai is written the same everywhere, so one table covers th-TH and any other region.
        later("th", () -> SettingsTextTh.TEXT);
        // Turkish is written the same everywhere, so one table covers tr-TR, tr-CY and any other region.
        later("tr", () -> SettingsTextTr.TEXT);
        // Spanish is close enough everywhere that one table covers es-ES, es-MX, es-AR and any other region.
        later("es", () -> SettingsTextEs.TEXT);
        // Bulgarian is written the same everywhere, so one table covers bg-BG and any other region.
        later("bg", () -> SettingsTextBg.TEXT);
        // Italian is written the same everywhere, so one table covers it-IT, it-CH and any other region.
        later("it", () -> SettingsTextIt.TEXT);
        // Russian is written the same everywhere, so one table covers ru-RU, ru-UA and any other region.
        later("ru", () -> SettingsTextRu.TEXT);
        // Polish is written the same everywhere, so one table covers pl-PL and any other region (#416).
        later("pl", () -> SettingsTextPl.TEXT);
    }

    /** Refuses a table that gives one id twice, since the later line would quietly replace the earlier one. */
    static void add(String tag, String[][] pairs) {
        LOCALES.put(tag, table(tag, pairs));
    }

    /** A shipped table, read from its generated class only when something asks for its text. */
    static void later(String tag, Supplier<String[][]> pairs) {
        LOCALES.put(tag, new Later(tag, pairs));
    }

    private static Map<String, String> table(String tag, String[][] pairs) {
        Map<String, String> table = new HashMap<>();
        for (String[] pair : pairs)
            if (table.put(pair[0], pair[1]) != null)
                throw new IllegalStateException(tag + " translates " + pair[0] + " twice");
        return Collections.unmodifiableMap(table);
    }

    /**
     * A table that stays a reference to its generated class until it's read. The generated classes hold about 1.3 MB of
     * text between them, and building every map up front cost each settings open that much on the main thread.
     */
    static final class Later extends AbstractMap<String, String> {
        private final String tag;
        private final Supplier<String[][]> pairs;
        private volatile Map<String, String> loaded;

        Later(String tag, Supplier<String[][]> pairs) {
            this.tag = tag;
            this.pairs = pairs;
        }

        /** Whether the text has been read in yet. */
        boolean isLoaded() { return loaded != null; }

        private Map<String, String> load() {
            Map<String, String> table = loaded;
            if (table != null) return table;
            synchronized (this) {
                if (loaded == null) loaded = table(tag, pairs.get());
                return loaded;
            }
        }

        @Override public String get(Object key) { return load().get(key); }
        @Override public boolean containsKey(Object key) { return load().containsKey(key); }
        @Override public int size() { return load().size(); }
        @Override public boolean isEmpty() { return load().isEmpty(); }
        @Override public Set<Entry<String, String>> entrySet() { return load().entrySet(); }
    }

    /**
     * The table for the locale's full tag, else for its language and script, else for its language, else an empty one
     * (English). A locale that names a script never falls back to a region's table, so zh-Hans-TW stays English. Chinese
     * without a script takes the one its region writes in.
     */
    static Map<String, String> forLocale(Locale locale) {
        String language = locale.getLanguage(), script = locale.getScript(), region = locale.getCountry();
        if (script.isEmpty() && language.equals("zh") && (region.equals("TW") || region.equals("HK") || region.equals("MO")))
            script = "Hant";
        Map<String, String> table = LOCALES.get(locale.toLanguageTag());
        if (table == null && !script.isEmpty()) table = LOCALES.get(language + "-" + script);
        if (table == null) table = LOCALES.get(language);
        return table != null ? table : Collections.emptyMap();
    }
}
