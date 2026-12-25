package org.ungoogled.ui;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;

import java.util.Locale;

/**
 * Zero-allocation UI localization helper (English & German).
 * Defaults to following the device / Maps app locale automatically, with an
 * optional manual override in Customization -> Language / Sprache.
 *
 * Strictly D8-safe: zero lambdas, zero anonymous inner classes.
 */
public final class I18n {
    private I18n() {}

    public static final String KEY_UI_LANGUAGE = "ui_language";
    public static final int LANG_AUTO = 0;
    public static final int LANG_DE = 1;
    public static final int LANG_EN = 2;

    private static volatile int languageMode = LANG_AUTO;
    private static volatile boolean appLocaleKnown = false;
    private static volatile boolean appLocaleGerman = false;

    public static void refresh(Context c) {
        if (c == null) return;
        try {
            languageMode = clampMode(c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE)
                    .getInt(KEY_UI_LANGUAGE, LANG_AUTO));
        } catch (Throwable ignored) {}
        try {
            Configuration cfg = c.getResources().getConfiguration();
            Locale primary = null;
            if (Build.VERSION.SDK_INT >= 24) {
                LocaleList list = cfg.getLocales();
                if (list != null && !list.isEmpty()) {
                    primary = list.get(0);
                }
            } else {
                @SuppressWarnings("deprecation")
                Locale leg = cfg.locale;
                primary = leg;
            }
            if (primary != null) {
                appLocaleGerman = "de".equalsIgnoreCase(primary.getLanguage());
                appLocaleKnown = true;
            } else {
                appLocaleKnown = false;
            }
        } catch (Throwable ignored) {
            appLocaleKnown = false;
        }
    }

    public static int mode(Context c) {
        if (c != null) {
            try {
                int m = clampMode(c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE)
                        .getInt(KEY_UI_LANGUAGE, LANG_AUTO));
                languageMode = m;
                return m;
            } catch (Throwable ignored) {}
        }
        return languageMode;
    }

    public static void setMode(Context c, int mode) {
        int m = clampMode(mode);
        languageMode = m;
        if (c != null) {
            try {
                c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putInt(KEY_UI_LANGUAGE, m)
                        .commit();
            } catch (Throwable ignored) {}
        }
    }

    private static int clampMode(int m) {
        return (m >= LANG_AUTO && m <= LANG_EN) ? m : LANG_AUTO;
    }

    private static boolean isSystemGerman() {
        Locale def = Locale.getDefault();
        return def != null && "de".equalsIgnoreCase(def.getLanguage());
    }

    private static boolean isAutoGerman() {
        return appLocaleKnown ? appLocaleGerman : isSystemGerman();
    }

    public static boolean isGerman() {
        int m = languageMode;
        if (m == LANG_DE) return true;
        if (m == LANG_EN) return false;
        return isAutoGerman();
    }

    public static String tr(String en, String de) {
        return isGerman() ? de : en;
    }

    public static Locale displayLocale() {
        int m = languageMode;
        if (m == LANG_DE) return Locale.GERMANY;
        if (m == LANG_EN) return Locale.US;
        return isGerman() ? Locale.GERMANY : Locale.getDefault();
    }

    public static String[] languageLabels() {
        return new String[] {
                tr("Automatic (system language)", "Automatisch (Systemsprache)"),
                "Deutsch",
                "English",
        };
    }

    public static String languageSummary(Context c) {
        int m = mode(c);
        if (m == LANG_DE) return "Deutsch";
        if (m == LANG_EN) return "English";
        return isAutoGerman() ? "Automatisch (Deutsch)" : "Automatic (English)";
    }

    static String ok() { return "OK"; }
    static String cancel() { return isGerman() ? "Abbrechen" : "Cancel"; }
    static String save() { return isGerman() ? "Speichern" : "Save"; }
    static String close() { return isGerman() ? "Schlie\u00DFen" : "Close"; }
    static String off() { return isGerman() ? "Aus" : "Off"; }
    static String on() { return isGerman() ? "An" : "On"; }
    static String none() { return isGerman() ? "Keine" : "None"; }
    static String restarting() { return isGerman() ? "Maps wird neu gestartet..." : "Restarting Maps to apply"; }

    static void resetForTest() {
        languageMode = LANG_AUTO;
        appLocaleKnown = false;
        appLocaleGerman = false;
    }
}
