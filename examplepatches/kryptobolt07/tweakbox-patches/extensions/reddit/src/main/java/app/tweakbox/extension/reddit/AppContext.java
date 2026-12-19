package app.tweakbox.extension.reddit;

import android.content.Context;

/**
 * The application context before any screen has handed one over. Network work starts before the first screen
 * appears, and its switches and strings must already be readable then.
 */
final class AppContext {
    private static volatile Context app;

    private AppContext() {}

    static Context get() {
        Context known = app;
        if (known != null) return known;
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (application instanceof Context) app = (Context) application;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            // Wait for a screen to bind one.
        }
        return app;
    }
}
