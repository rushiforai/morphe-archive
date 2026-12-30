package app.southstar21.extension.shared.bar;

import android.content.Context;
import android.content.SharedPreferences;

import app.southstar21.extension.shared.settings.Fluid;

/** The navigation bar kit's way in: {@link #init} first, then {@link FloatingBar} and {@link BarMenu}. */
public final class BarKit {
    static final String TAG = "southstar21/Bar";

    private static BarApp app;
    private static Context application;
    // Set last by init(), once the rest is in place.
    private static volatile SharedPreferences preferences;
    private static SharedPreferences state;

    private BarKit() {
    }

    /** Before anything else of the kit is used; again does nothing. */
    public static synchronized void init(Context context, BarApp barApp) {
        if (preferences != null) return;
        Context own = context.getApplicationContext();
        // Asked for while the application itself is starting there is none yet.
        application = own != null ? own : context;
        use(barApp, barApp.settings(application), barApp.state(application));
    }

    /** Without a phone, for tests: {@code settings} and {@code bookkeeping} may be null. */
    static synchronized void use(BarApp barApp, SharedPreferences settings, SharedPreferences bookkeeping) {
        app = barApp;
        state = bookkeeping;
        preferences = settings;
        BarStyle.startOver();
    }

    static BarApp app() {
        if (app == null) throw new IllegalStateException("BarKit.init() not called");
        return app;
    }

    /** The colors of the garages and their cards ({@link BarApp#garageDark}). */
    static Fluid.Palette palette(Context context) {
        return new Fluid.Palette(app().garageDark(context));
    }

    /** Something else about the look changed (the app's theme, what the glass yields to): bars read it all again. */
    public static void refresh() {
        BarStyle.stale();
    }

    static SharedPreferences preferences() {
        if (preferences == null) throw new IllegalStateException("BarKit.init() not called");
        return preferences;
    }

    /** The settings, or null this early: everything has its default then. */
    static SharedPreferences preferencesOrNull() {
        return preferences;
    }

    static SharedPreferences stateOrNull() {
        return state;
    }

    /** The application, or null this early. */
    public static Context application() {
        return application;
    }

    /** Where bookkeeping is kept, or null this early. */
    public static SharedPreferences bookkeeping() {
        return state;
    }

    /** The preferences hold listeners weakly: keep a reference. False if there are no preferences yet. */
    static boolean addChangeListener(SharedPreferences.OnSharedPreferenceChangeListener listener) {
        if (preferences == null) return false;
        preferences.registerOnSharedPreferenceChangeListener(listener);
        return true;
    }

    static void report(String part, Throwable error) {
        try {
            app().report(part, error);
        } catch (Throwable t) {
            android.util.Log.e(TAG, part + " stopped", error);
        }
    }

    static void crashContext(String text) {
        if (app != null) app.crashContext(text);
    }
}
