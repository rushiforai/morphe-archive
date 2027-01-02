package org.classicbudget.patch;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.SystemClock;
import java.io.File;
import java.util.Locale;

/**
 * Language of our added screens. Automatic follows a Polish phone or an open Polish budget.
 * An explicit choice in Plus settings takes precedence.
 */
public final class PlusLang {
    public static final String PREFS = "cb-plus-ui", KEY = "lang", SYSTEM = "system", EN = "en", PL = "pl";
    /** Budget whose language is known in this process, and the answer. */
    private static String known;
    private static boolean knownPolish;
    private static long askAgain;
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

    /**
     * Asked for every text on the screen, so the budget is read once per process and never waited for: while a sync holds
     * the file, the answer stored last time counts.
     */
    private static synchronized boolean polishBudget() {
        try {
            Context context = com.youneedabudget.ynab.core.app.d.i();
            if (context == null) return false;
            String selected = context.getSharedPreferences(context.getPackageName() + "_preferences", 0)
                .getString("lastBudget", null);
            if (selected == null || !selected.contains("#")) return false;
            if (selected.equals(known)) return knownPolish;
            SharedPreferences own = context.getSharedPreferences(PREFS, 0);
            String stored = "budgetLang:" + selected;
            long now = SystemClock.elapsedRealtime();
            if (now >= askAgain) {
                File database = context.getDatabasePath(selected);
                String language = database.isFile() ? language(database) : null;
                if (language != null) {
                    known = selected;
                    knownPolish = PL.equalsIgnoreCase(language);
                    if (!language.equals(own.getString(stored, null))) own.edit().putString(stored, language).apply();
                    return knownPolish;
                }
                askAgain = now + 1000;
            }
            return PL.equalsIgnoreCase(own.getString(stored, null));
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    /** Null when the file is held or the budget has no language yet (it is just being loaded). */
    private static String language(File database) {
        try (SQLiteDatabase readOnly = SQLiteDatabase.openDatabase(database.getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
            try (Cursor patience = readOnly.rawQuery("PRAGMA busy_timeout=0", null)) { patience.moveToFirst(); }
            try (Cursor cursor = readOnly.rawQuery("SELECT value FROM keyValue WHERE name='dateLocaleLang'", null)) {
                return cursor.moveToFirst() ? cursor.getString(0) : null;
            }
        } catch (RuntimeException held) { return null; }
    }

    public static String tr(String en, String pl) { return polish() ? pl : en; }

    /** "1 grupa", "3 grupy", "12 grup" / "1 group", "3 groups". */
    static String count(int n, String one, String many, String jeden, String kilka, String wiele) {
        if (!polish()) return n + " " + (n == 1 ? one : many);
        int tens = n % 100, last = n % 10;
        return n + " " + (n == 1 ? jeden : last >= 2 && last <= 4 && (tens < 12 || tens > 14) ? kilka : wiele);
    }

    static Locale textLocale() { return polish() ? POLISH : Locale.ENGLISH; }

    public static void set(Context c, String lang) { c.getSharedPreferences(PREFS, 0).edit().putString(KEY, EN.equals(lang) || PL.equals(lang) ? lang : SYSTEM).commit(); }
}
