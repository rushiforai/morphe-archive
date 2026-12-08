package app.onlynazril.extension.tiktok.internal;

import android.content.Context;

import app.onlynazril.extension.tiktok.settings.HomeHold;

public final class AppContext {
    private static volatile Context ctx;
    private static boolean announced;

    private AppContext() {}

    public static void set(Context c) {
        if (c == null) return;
        ctx = c;
        // The application object is the one place early enough to watch activities for the
        // Home-tab shortcut. Every other caller passes an application context, which does not
        // register callbacks. A failure here must not cost the rest of the extension: the watch is
        // one shortcut, and a null or unexpected context is the app's, not ours to throw over.
        try {
            HomeHold.install(c);
        } catch (Throwable ignored) {
        }
        // The one line that proves the installed APK carries this extension and hooks early enough.
        // It carries the build marker too, so a stale APK is visible in the log rather than guessed at.
        if (announced) return;
        announced = true;
        Debug.print("extension attached (" + Debug.BUILD + ")");
        Debug.mark("attached");
        // The font and the diagnostics switch are read from prefs; a throw here would leave the
        // process with no context at all, so each is guarded on its own.
        try {
            app.onlynazril.extension.tiktok.settings.CustomFontSettings.warm(ctx);
        } catch (Throwable ignored) {
        }
        try {
            Debug.setVerbose(app.onlynazril.extension.tiktok.settings.DebugSettings.isVerbose(ctx));
        } catch (Throwable ignored) {
        }
    }

    public static Context get() { return ctx; }
}
