package app.laftel.extension.shared;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Shared helpers for extension code that patches inject into Laftel.
 *
 * Rules for every extension class:
 * - Methods called from injected smali are public static, marked "Injection point".
 * - Wrap injection points in try/catch. An exception thrown here crashes the app.
 * - Use only Android APIs available on API 24 (Laftel's minSdk).
 * - Do not use R.* resources. The extension AndroidManifest/resources are not merged into the app.
 */
@SuppressWarnings("unused")
public final class Utils {

    /** Logcat tag. Filter with: scripts/logcat.ps1 (or adb logcat -s LaftelPatches). */
    public static final String TAG = "LaftelPatches";

    @SuppressLint("StaticFieldLeak")
    private static volatile Context context;

    private Utils() {
    }

    /**
     * Injection point: called first in MainApplication.onCreate() by SharedExtensionPatch.
     */
    public static void setContext(Context appContext) {
        try {
            if (appContext == null) {
                Log.e(TAG, "setContext called with null");
                return;
            }
            Context app = appContext.getApplicationContext();
            context = (app != null) ? app : appContext;
            if (context instanceof Application) {
                ActivityTracker.register((Application) context);
            }
            Log.d(TAG, "Context set");
        } catch (Throwable ex) {
            Log.e(TAG, "setContext failure", ex);
        }
    }

    /**
     * @return The application context, or null if SharedExtensionPatch was not applied
     *         or MainApplication.onCreate() has not run yet.
     */
    public static Context getContext() {
        Context ctx = context;
        if (ctx == null) {
            Log.e(TAG, "Context is not set", new IllegalStateException());
        }
        return ctx;
    }

    public static boolean isMainThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    public static void runOnMainThread(Runnable runnable) {
        if (isMainThread()) {
            runnable.run();
        } else {
            new Handler(Looper.getMainLooper()).post(runnable);
        }
    }

    public static void logDebug(String message) {
        Log.d(TAG, message);
    }

    public static void logInfo(String message) {
        Log.i(TAG, message);
    }

    public static void logException(String message, Throwable ex) {
        Log.e(TAG, message, ex);
    }
}
