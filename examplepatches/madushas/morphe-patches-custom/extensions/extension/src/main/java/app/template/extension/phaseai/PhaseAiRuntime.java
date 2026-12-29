package app.template.extension.phaseai;

import android.content.Context;

/**
 * Single early runtime entry for every Phase AI app. Initializes the settings store
 * and runs the safe-mode/crash-loop check once per process before hooks read values.
 */
public final class PhaseAiRuntime {
    private static boolean initialized;
    private static Context applicationContext;

    private PhaseAiRuntime() {}

    public static synchronized void initialize(Context context) {
        if (initialized || context == null) return;
        try {
            Context app = context.getApplicationContext();
            if (app == null) app = context;
            applicationContext = app;
            PhaseAiSettings.init(new SharedPreferencesStore(app));
            initialized = true;
            PhaseAiPause.onProcessStart(app);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.PAUSE);
        }
    }

    /** Application context captured by the startup provider; null in plain JVM tests. */
    public static Context applicationContext() {
        return applicationContext;
    }

    static void resetForTests() {
        initialized = false;
        applicationContext = null;
    }
}
