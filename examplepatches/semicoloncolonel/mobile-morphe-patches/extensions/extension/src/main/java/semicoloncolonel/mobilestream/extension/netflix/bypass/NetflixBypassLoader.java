package semicoloncolonel.mobilestream.extension.netflix.bypass;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

/**
 * Netflix — anti-tamper native hook loader.
 *
 * The whole bypass lives in the bundled native library: it inline-hooks libc's
 * kill primitives (kill, killpg, raise, pthread_kill, abort, syscall) and
 * swallows the fatal signal Netflix's native integrity guard raises against its
 * own process on a re-signed install. This is the only Java surface: it loads
 * that library at the very start of the Application's attachBaseContext so
 * JNI_OnLoad installs the hooks before the guard first fires.
 *
 * The library is required: without it the guard kills the app a few seconds
 * after launch. If the load fails (a partial install missing the arm64 native
 * library), the catch shows the user one neutral Toast pointing them back to a
 * full re-patch, rather than letting the app die with no explanation. The tag
 * and messages are generic on purpose: nothing here names the app, the library,
 * or what it does. Small, self-contained, catches everything, idempotent.
 */
@SuppressWarnings("unused")
public final class NetflixBypassLoader {
    private static final String TAG = "AppInit";
    private static boolean loaded = false;
    private static boolean noticeShown = false;

    private NetflixBypassLoader() {
    }

    /** Idempotent: safe if the injected call site somehow runs more than once. */
    public static synchronized void load(Context context) {
        if (loaded) return;
        try {
            System.loadLibrary("platform_util_jni");
            loaded = true;
        } catch (Throwable t) {
            Log.e(TAG, "startup component unavailable", t);
            notifyMissingComponent(context);
        }
    }

    /**
     * One-time, main-thread Toast telling the user how to recover. Never throws:
     * a failure to show the notice must not add a second crash to the first.
     */
    private static void notifyMissingComponent(Context context) {
        if (noticeShown || context == null) return;
        noticeShown = true;
        try {
            final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    Toast.makeText(
                        app,
                        "This app is missing a required component. "
                            + "Patch and reinstall the full arm64 package.",
                        Toast.LENGTH_LONG
                    ).show();
                } catch (Throwable ignored) {
                    // A Toast this early can fail on some devices; stay silent.
                }
            });
        } catch (Throwable ignored) {
            // Never let the recovery notice itself crash the app.
        }
    }
}
