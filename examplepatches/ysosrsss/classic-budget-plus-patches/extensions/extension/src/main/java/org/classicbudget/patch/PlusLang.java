package org.classicbudget.patch;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.util.Locale;

/**
 * Language of our added screens. Automatic follows a Polish phone or an open Polish budget.
 * An explicit choice in Plus settings takes precedence.
 */
public final class PlusLang {
    public static final String PREFS = "cb-plus-ui", KEY = "lang", SYSTEM = "system", EN = "en", PL = "pl";
    private static File lastDatabase;
    private static long lastModified;
    private static boolean lastPolish;
    private static final Locale POLISH = new Locale("pl", "PL");

    public static String choice() {
        try {
            Context c = com.youneedabudget.ynab.core.app.d.i();
            String v = c == null ? SYSTEM : c.getSharedPreferences(PREFS, 0).getString(KEY, SYSTEM);
            return EN.equals(v) || PL.equals(v) ? v : SYSTEM;
        } catch (RuntimeException error) { return SYSTEM; }
    }

    public static boolean polish() {
        String c = choice();
        return PL.equals(c) || (SYSTEM.equals(c) && (PL.equals(phoneLanguage()) || polishBudget()));
    }

    /** The system resource locale is independent of the budget's formatting. */
    static String phoneLanguage() {
        try { return android.content.res.Resources.getSystem().getConfiguration().locale.getLanguage(); } catch (RuntimeException error) { return "en"; }
    }

    private static synchronized boolean polishBudget() {
        try {
            Context context = com.youneedabudget.ynab.core.app.d.i();
            if (context == null) return false;
            String selected = context.getSharedPreferences(context.getPackageName() + "_preferences", 0)
                .getString("lastBudget", null);
            if (selected == null || !selected.contains("#")) return false;
            File database = context.getDatabasePath(selected);
            long modified = database.lastModified();
            if (modified == 0) return false;
            if (database.equals(lastDatabase) && modified == lastModified) return lastPolish;
            try (SQLiteDatabase readOnly = SQLiteDatabase.openDatabase(database.getPath(), null, SQLiteDatabase.OPEN_READONLY);
                 Cursor cursor = readOnly.rawQuery("SELECT value FROM keyValue WHERE name='dateLocaleLang'", null)) {
                lastPolish = cursor.moveToFirst() && PL.equalsIgnoreCase(cursor.getString(0));
            }
            lastDatabase = database;
            lastModified = modified;
            return lastPolish;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static String tr(String en, String pl) { return polish() ? pl : en; }

    static Locale textLocale() { return polish() ? POLISH : Locale.ENGLISH; }

    public static void set(Context c, String lang) { c.getSharedPreferences(PREFS, 0).edit().putString(KEY, EN.equals(lang) || PL.equals(lang) ? lang : SYSTEM).commit(); }
}
