package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.content.res.Resources;

import java.util.Locale;

import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/**
 * ViolaTV's row in Twitch's settings (signed in). Every row of Twitch's account section is drawn
 * through here exactly as Twitch draws it, and right after Preferences one more row, ViolaTV's, is
 * drawn by the same function with Twitch's "extensions" icon. Preferences is recognised by its text,
 * looked up by resource name, so the row follows Twitch's language.
 */
public final class SettingsRow {
    /** The row function's $default bit that leaves its trailing content (the 5th argument) at its default. */
    private static final int DEFAULTS_NO_TRAILING = 0x10;

    private static String preferences;
    /** The language [preferences] was read in: the app's language can change while it runs (QA 1.1.0, R3-60). */
    private static String language;
    private static int icon;

    private SettingsRow() {
    }

    /** Hook (ReplaceCalls of the row function in Twitch's account settings section). */
    public static void row(String title, String subtitle, Object onClick, int rowIcon, Object trailing, Object composer,
                           int changed, int defaults) {
        boolean afterThis = false;
        try {
            // A failure happens on the first row, before ViolaTV's row was ever drawn, so stopping
            // never changes the composition's structure between passes.
            afterThis = !Guard.failed(Features.CORE_SETTINGS_ROW) && isPreferences(title, rowIcon);
        } catch (Throwable error) {
            Guard.failed(Features.CORE_SETTINGS_ROW, error);
        }
        drawRow(title, subtitle, onClick, rowIcon, trailing, composer, changed, defaults);
        // Drawn on every composition, so the composition's structure never changes between passes.
        if (afterThis) {
            boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
            drawRow("ViolaTV", japanese ? "ViolaTV の機能の設定" : "Settings of ViolaTV's features", new OpenSettings(), icon, null,
                    composer, 0, DEFAULTS_NO_TRAILING);
        }
    }

    /** Whether this is the Preferences row, and Twitch has the icon ViolaTV's row needs. */
    static boolean isPreferences(String title, int rowIcon) {
        String now = Locale.getDefault().toLanguageTag();
        if (preferences == null || !now.equals(language)) {
            language = now;
            Context context = App.context();
            Resources resources = context.getResources();
            String owner = resources.getResourcePackageName(rowIcon);
            icon = resources.getIdentifier("extensions", "drawable", owner);
            preferences = resources.getString(resources.getIdentifier("preferences", "string", owner));
        }
        return icon != 0 && preferences.equals(title);
    }

    /** A bridge: the patches fill this with a call of Twitch's own row function. */
    static void drawRow(String title, String subtitle, Object onClick, int rowIcon, Object trailing, Object composer,
                        int changed, int defaults) {
    }
}
