package app.larptok.extension.i18n;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.larptok.extension.LarptokApp;

/**
 * Larptok's translations. Texts are written in German in the code and looked up here by that
 * German text; the language is TikTok's own app language, read from a TikTok activity's
 * configuration (TikTok sets its in-app language there). Unknown languages fall back to English,
 * unknown texts (names, numbers) stay as they are.
 */
public final class Tr {
    private static volatile String language;
    private static final Map<String, Map<String, String>> tables = new HashMap<>();

    private Tr() {
    }

    /** Takes over the language of a TikTok screen. Called whenever Larptok UI opens from TikTok. */
    public static void capture(Context context) {
        if (context == null) return;
        try {
            String found = languageOf(context.getResources().getConfiguration());
            if (found != null) language = supported(found);
        } catch (Throwable ignored) {
        }
    }

    /** The two-letter language Larptok shows now: "de", "en", ... */
    public static String language() {
        String current = language;
        if (current != null) return current;
        Context context = LarptokApp.context();
        String found = context == null ? null : languageOf(context.getResources().getConfiguration());
        if (found == null) found = Locale.getDefault().getLanguage();
        return supported(found);
    }

    @SuppressWarnings("deprecation")
    private static String languageOf(Configuration configuration) {
        Locale locale = Build.VERSION.SDK_INT >= 24 ? configuration.getLocales().get(0) : configuration.locale;
        return locale == null ? null : locale.getLanguage();
    }

    private static String supported(String found) {
        if (found == null) return "en";
        String lower = found.toLowerCase(Locale.ROOT);
        if ("iw".equals(lower)) lower = "he";
        if ("in".equals(lower)) lower = "id";
        for (String code : Strings.LANGUAGES) {
            if (code.equals(lower)) return code;
        }
        return "en";
    }

    /** The text in Larptok's current language. */
    public static String t(String german) {
        if (german == null || german.isEmpty()) return german;
        String current = language();
        if ("de".equals(current)) return german;
        String translated = table(current).get(german);
        if (translated == null && !"en".equals(current)) translated = table("en").get(german);
        return translated == null ? german : translated;
    }

    /** Like {@link #t(String)} with String.format arguments. */
    public static String f(String german, Object... arguments) {
        return String.format(Locale.getDefault(), t(german), arguments);
    }

    private static Map<String, String> table(String code) {
        synchronized (tables) {
            Map<String, String> table = tables.get(code);
            if (table != null) return table;
            table = new HashMap<>();
            int column = -1;
            for (int i = 0; i < Strings.LANGUAGES.length; i++) {
                if (Strings.LANGUAGES[i].equals(code)) column = i;
            }
            if (column > 0) {
                for (String row : Strings.ROWS) {
                    String[] cells = row.split("\t", -1);
                    if (cells.length > column && !cells[column].isEmpty()) table.put(cells[0], cells[column]);
                }
            }
            tables.put(code, table);
            return table;
        }
    }
}
