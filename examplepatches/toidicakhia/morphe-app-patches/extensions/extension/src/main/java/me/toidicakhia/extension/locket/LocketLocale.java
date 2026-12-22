/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.LocaleList;
import java.util.Locale;

/**
 * Applies the selected display language to Locket's own Android resources.
 *
 * <p>The host APK does not declare an Android 13 locale config, so resource overrides plus
 * an activity recreation are used on every supported API level. Each new activity applies
 * the saved locale before its content is inflated.
 */
public final class LocketLocale {

    private LocketLocale() {}

    /** Returns the explicit host language ("vi" or "en"), or null when auto follows the system. */
    static String explicitHostLanguage() {
        return explicitHostLanguage(LocketSettings.DISPLAY_LANGUAGE.get());
    }

    static String explicitHostLanguage(String configured) {
        if (LocketStrings.LANG_VI.equals(configured) || LocketStrings.LANG_EN.equals(configured)) {
            return configured;
        }
        return null;
    }

    static String languageTagFor(String value) {
        if (LocketStrings.LANG_VI.equals(value)) {
            return LocketStrings.LANG_VI;
        }
        if (LocketStrings.LANG_EN.equals(value)) {
            return LocketStrings.LANG_EN;
        }
        return null;
    }

    static LocaleList resolveHostLocales() {
        String explicit = explicitHostLanguage();
        if (explicit != null) {
            return LocaleList.forLanguageTags(explicit);
        }
        LocaleList system = systemLocales();
        return system != null ? system : LocaleList.getDefault();
    }

    /** Applies the configured locale to the application context resources at process start. */
    public static void applyToApplication(Context context) {
        if (context == null) {
            return;
        }
        LocaleList locales = resolveHostLocales();
        applyToContext(context, locales);
        Context application = context.getApplicationContext();
        if (application != null && application != context) {
            applyToContext(application, locales);
        }
    }

    /** Applies the configured locale to an activity before its content is inflated. */
    public static void applyToActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        LocaleList locales = resolveHostLocales();
        applyToContext(activity, locales);
        Context application = activity.getApplicationContext();
        if (application != null && application != activity) {
            applyToContext(application, locales);
        }
    }

    /**
     * Applies a newly selected display language to the running host app.
     * Must be called after the setting has been saved.
     */
    public static void applyHostLanguage(Activity activity, String value) {
        if (activity == null) {
            return;
        }
        applyToActivity(activity);
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            activity.recreate();
        }
    }

    private static void applyToContext(Context context, LocaleList locales) {
        if (context == null || locales == null) {
            return;
        }
        try {
            Resources resources = context.getResources();
            if (resources == null) {
                return;
            }
            Configuration configuration = new Configuration(resources.getConfiguration());
            configuration.setLocales(locales);
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            if (!locales.isEmpty()) {
                Locale.setDefault(locales.get(0));
            }
        } catch (RuntimeException ignored) {
            // Resource overrides are best effort on heavily customized ROMs.
        }
    }

    private static LocaleList systemLocales() {
        try {
            LocaleList locales = Resources.getSystem().getConfiguration().getLocales();
            if (locales != null && !locales.isEmpty()) {
                return locales;
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }
}
