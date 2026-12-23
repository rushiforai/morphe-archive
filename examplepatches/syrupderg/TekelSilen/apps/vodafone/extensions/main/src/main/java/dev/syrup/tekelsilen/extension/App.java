package dev.syrup.tekelsilen.extension;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import app.reseam.runtime.Export;

import java.util.Locale;

/** The app itself, for extensions that run where no screen is at hand. */
@SuppressWarnings("unused")
public final class App {
    private static volatile Context context;
    private static Locale shownLocale;
    private static Resources shown;

    private App() {
    }

    /** Called when the app starts. */
    @Export
    public static void started(Application application) {
        context = application;
    }

    /**
     * A text of the app by its name, or the fallback if the app has none or has not started. The app
     * makes the language that is selected in it the default one.
     */
    static String string(String name, String fallback) {
        Resources resources = resources();
        if (resources == null) return fallback;
        int id = resources.getIdentifier(name, "string", context.getPackageName());
        return id == 0 ? fallback : resources.getString(id);
    }

    /** Like {@link #string}, for a text that depends on a number, which it also contains. */
    static String quantity(String name, int number, String fallback) {
        Resources resources = resources();
        int id = resources == null ? 0 : resources.getIdentifier(name, "plurals", context.getPackageName());
        return id == 0 ? String.format(fallback, number) : resources.getQuantityString(id, number, number);
    }

    /** The app, or null if it has not started. */
    static Context context() {
        return context;
    }

    private static synchronized Resources resources() {
        if (context == null) return null;
        Locale locale = Locale.getDefault();
        if (!locale.equals(shownLocale)) {
            Configuration configuration = new Configuration(context.getResources().getConfiguration());
            configuration.setLocale(locale);
            shown = context.createConfigurationContext(configuration).getResources();
            shownLocale = locale;
        }
        return shown;
    }
}
