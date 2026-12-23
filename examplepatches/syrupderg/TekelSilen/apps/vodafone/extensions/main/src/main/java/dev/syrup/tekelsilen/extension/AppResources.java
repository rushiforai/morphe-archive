package dev.syrup.tekelsilen.extension;

import android.content.Context;

/** Sizes, and the app's own resources by name, for views that extensions build. */
final class AppResources {
    private AppResources() {
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** The id of a resource, or 0 if the app has none with this name. */
    static int id(Context context, String type, String name) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }
}
