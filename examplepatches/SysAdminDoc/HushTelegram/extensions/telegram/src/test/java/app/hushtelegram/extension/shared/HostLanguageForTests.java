/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.shared;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import org.robolectric.RuntimeEnvironment;

import java.util.Locale;

/**
 * Switches the app's language the way Telegram's LocaleController.applyLanguage does on a phone:
 * the JVM default, and config.locale handed to updateConfiguration on the application's resources.
 * An activity's own configuration is left as it was, so in Arabic it still reads left to right,
 * which is what the dialogs met on the emulator (2026-12-30). close() puts the language back.
 *
 * <p>Build the activity from {@link Host}: Robolectric hands a plain activity the application's
 * resources, so the update would reach it too, where on a phone the window's own configuration
 * gives every activity resources of its own.
 */
public final class HostLanguageForTests implements AutoCloseable {
    private final Locale was = Locale.getDefault();
    private final Locale applicationWas;

    private HostLanguageForTests(Locale locale) {
        applicationWas = RuntimeEnvironment.getApplication().getResources().getConfiguration().getLocales().get(0);
        apply(locale);
    }

    /** Telegram's language set to [locale] until close(). */
    public static HostLanguageForTests set(Locale locale) {
        return new HostLanguageForTests(locale);
    }

    @SuppressWarnings("deprecation") // Telegram sets the field, not setLocale().
    private static void apply(Locale locale) {
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        Resources resources = RuntimeEnvironment.getApplication().getResources();
        resources.updateConfiguration(config, resources.getDisplayMetrics());
    }

    @Override
    public void close() {
        apply(applicationWas);
        Locale.setDefault(was);
    }

    /** An activity with resources of its own, as every activity has on a phone. */
    public static class Host extends Activity {
        @Override
        protected void attachBaseContext(Context base) {
            super.attachBaseContext(base);
            applyOverrideConfiguration(new Configuration(base.getResources().getConfiguration()));
        }
    }
}
