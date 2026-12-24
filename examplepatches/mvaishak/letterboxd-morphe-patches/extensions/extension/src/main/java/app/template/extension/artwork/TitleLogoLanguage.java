package app.template.extension.artwork;

import android.app.LocaleManager;
import android.content.Context;
import android.os.Build;
import android.os.LocaleList;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import java.util.Locale;

import app.template.extension.settings.Prefs;

/** Language preference for automatic title logos. Film overrides use the chosen image directly. */
public final class TitleLogoLanguage {
    public static final String APP = "app";
    public static final String ORIGINAL = "original";

    private TitleLogoLanguage() {}

    public static String preference() {
        return Prefs.getString(Prefs.KEY_TMDB_LOGO_LANGUAGE, APP);
    }

    public static String label(String language) {
        switch (language) {
            case ORIGINAL: return "Original film language";
            case APP: return "Use app language";
            default: return Locale.forLanguageTag(language).getDisplayLanguage();
        }
    }

    static String resolve(Context context, ArtworkStore.Film film) {
        String preference = preference();
        if (ORIGINAL.equals(preference) && film.language != null) return film.language;
        if (preference.matches("[a-z]{2}")) return preference;
        Locale appLocale = null;
        if (Build.VERSION.SDK_INT >= 33) {
            LocaleManager manager = context.getSystemService(LocaleManager.class);
            if (manager != null) appLocale = manager.getApplicationLocales().get(0);
        } else {
            LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
            appLocale = locales.get(0);
        }
        LocaleList configuration = context.getResources().getConfiguration().getLocales();
        if (appLocale == null) appLocale = configuration.get(0);
        if (appLocale == null) appLocale = Locale.getDefault();
        return appLocale.toLanguageTag().split("-", 2)[0];
    }
}
