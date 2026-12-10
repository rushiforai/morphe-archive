package app.fontism.extension.brave;

import android.content.Context;

/** String resources the patches add, in the app's language. */
final class BraveStrings {
    private BraveStrings() {}

    static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String get(Context context, String name, String fallback) {
        if (context == null) return fallback;
        try {
            int id = context.getResources().getIdentifier(name, "string", context.getPackageName());
            return id == 0 ? fallback : context.getString(id);
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
