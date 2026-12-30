package app.southstar21.extension.shared.menu;

import android.content.Context;

import app.southstar21.extension.shared.settings.Tr;

/** The menu's language: the phone's (the default), the app's, or one picked in the menu. A reset leaves it. */
final class MenuLanguage {
    private static final String KEY = "menu_language";

    private MenuLanguage() {
    }

    /** {@link Tr#SYSTEM}, {@link Tr#APP} or a language's code. */
    static String choice(MenuApp app, Context context) {
        String value = app.state(context).getString(KEY, Tr.SYSTEM);
        return value == null || value.isEmpty() ? Tr.SYSTEM : value;
    }

    static void pick(MenuApp app, Context context, String choice) {
        app.state(context).edit().putString(KEY, choice).apply();
        apply(app, context);
    }

    static void apply(MenuApp app, Context context) {
        try {
            Tr.use(context, choice(app, context));
        } catch (Throwable ignored) {
            // English then.
        }
    }
}
