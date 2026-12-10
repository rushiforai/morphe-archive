package app.morphe.extension.cpuz;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

/**
 * Makes the resource based texts (settings, about, units) follow the language forced by the patch option.
 * Does nothing when the option is "auto": in that case Android already picks values-xx by the phone language.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class LocaleSupport {
    private LocaleSupport() {}

    /** Called at the very start of every CPU-Z activity's onCreate (before the layout is inflated). */
    public static void apply(Activity activity) {
        try {
            String forced = Translator.forcedLanguage();
            if (forced == null) return;

            Locale locale = Locale.forLanguageTag(forced);
            Locale.setDefault(locale);
            update(activity.getResources(), locale);
            Context app = activity.getApplicationContext();
            if (app != null) update(app.getResources(), locale);
        } catch (Throwable ignored) {
            // Never break the app because of a language preference.
        }
    }

    private static void update(Resources resources, Locale locale) {
        Configuration configuration = new Configuration(resources.getConfiguration());
        configuration.setLocale(locale);
        configuration.setLayoutDirection(locale);
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
    }
}
