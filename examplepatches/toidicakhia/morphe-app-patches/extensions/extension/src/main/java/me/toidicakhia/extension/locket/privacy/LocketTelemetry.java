package me.toidicakhia.extension.locket.privacy;

import android.content.ContentProvider;
import android.content.Context;

import java.lang.reflect.Method;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Runtime gate for the telemetry SDKs that Locket starts from Java or React
 * Native. The Disable all telemetry patch calls {@link #apply(Context)} from
 * MainApplication.onCreate and inserts {@link #isBlocked()} guards into the
 * SDK entry points.
 */
@SuppressWarnings("unused")
public final class LocketTelemetry {

    private LocketTelemetry() {
    }

    /** Initializes the switches from a provider that runs before Application.onCreate. */
    public static void initProvider(ContentProvider provider) {
        Context context = provider.getContext();
        if (context != null) {
            LocketSettings.init(context);
            // Apply the saved state before FirebaseApp is created, so a
            // previous "telemetry enabled" session cannot leak into this one.
            apply(context);
        }
    }

    /** Whether every guarded SDK entry point should stop before doing work. */
    public static boolean isBlocked() {
        return LocketSettings.isTelemetryBlocked();
    }

    /** Whether the SDKs should collect; the inverse of isBlocked(). */
    public static boolean isTelemetryEnabled() {
        return !isBlocked();
    }

    /**
     * Applies the current switch to the Firebase SDKs. The manifest starts
     * them disabled; this call turns them back on when telemetry is enabled
     * and is the first thing MainApplication.onCreate does.
     */
    public static void apply(Context context) {
        LocketSettings.init(context);
        boolean enabled = !LocketSettings.isTelemetryBlocked();
        setFirebaseAnalytics(context, enabled);
        setCrashlytics(enabled);
        setPerformance(enabled);
    }

    /** Resolves Sentry's init promise when the native SDK is skipped. */
    public static void blockSentry(Object promise) {
        resolve(promise, null);
    }

    /** AppsFlyer's React promise expects a result string; callbacks are fire-and-forget. */
    public static void blockAppsFlyer(Object promise) {
        resolve(promise, "Success");
    }

    public static Boolean disabledSessionEnabled() {
        return Boolean.FALSE;
    }

    public static Double disabledSessionSamplingRate() {
        return 0.0d;
    }

    /** Null result used when a blocked SDK init method must return an object. */
    public static Object nullResult() {
        return null;
    }

    private static void resolve(Object promise, Object value) {
        if (promise == null) {
            return;
        }
        try {
            Method resolve = promise.getClass().getMethod("resolve", Object.class);
            resolve.invoke(promise, value);
        } catch (Throwable ignored) {
            // The bridge is already gone or this is not a React Promise.
        }
    }

    private static void setFirebaseAnalytics(Context context, boolean enabled) {
        try {
            Class<?> clazz = Class.forName("com.google.firebase.analytics.FirebaseAnalytics");
            Object instance = clazz.getMethod("getInstance", Context.class).invoke(null, context);
            try {
                clazz.getMethod("e", boolean.class).invoke(instance, enabled);
            } catch (NoSuchMethodException ignored) {
                clazz.getMethod("setAnalyticsCollectionEnabled", boolean.class)
                        .invoke(instance, enabled);
            }
        } catch (Throwable ignored) {
            // Firebase Analytics is absent or its API was renamed upstream.
        }
    }

    private static void setCrashlytics(boolean enabled) {
        try {
            Class<?> clazz = Class.forName("com.google.firebase.crashlytics.FirebaseCrashlytics");
            Object instance = clazz.getMethod("getInstance").invoke(null);
            clazz.getMethod("setCrashlyticsCollectionEnabled", boolean.class)
                    .invoke(instance, enabled);
        } catch (Throwable ignored) {
            // Crashlytics is absent or was removed from the APK.
        }
    }

    private static void setPerformance(boolean enabled) {
        try {
            // FirebasePerformance is R8-renamed to Pd.e in Locket 1.247.3. Its
            // g(Boolean) method is the public setPerformanceCollectionEnabled.
            Class<?> clazz = Class.forName("Pd.e");
            Object instance = clazz.getMethod("c").invoke(null);
            clazz.getMethod("g", Boolean.class).invoke(instance, enabled);
        } catch (Throwable ignored) {
            // The performance SDK is absent or its obfuscated names changed.
        }
    }
}
