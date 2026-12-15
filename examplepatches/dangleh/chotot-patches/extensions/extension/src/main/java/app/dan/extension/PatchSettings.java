package app.dan.extension;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;

/**
 * Runtime switches for the Cho Tot patches. Patched bytecode calls the static getters,
 * so every patch can be turned on/off from {@link PatchSettingsActivity} without re-patching.
 */
@SuppressWarnings("unused")
public final class PatchSettings {
    private static final String TAG = "DanPatches";
    static final String PREFS = "dan_patch_settings";

    static final String KEY_HIDE_ADS = "hide_ads";
    static final String KEY_SKIP_ADS_INIT = "skip_ads_init";
    static final String KEY_NO_FEED_AUTOPLAY = "no_feed_autoplay";
    static final String KEY_DARK_MODE = "dark_mode";
    static final String KEY_NO_TELEMETRY = "no_telemetry";
    static final String KEY_NO_CRASH_REPORTS = "no_crash_reports";
    static final String KEY_CLEAN_SHARE_LINKS = "clean_share_links";
    static final String KEY_HIDE_FLOATING = "hide_floating_buttons";
    static final String KEY_HIDE_VIEWED = "hide_viewed";
    static final String KEY_RECORD_OPENED = "viewed_record_opened";
    static final String KEY_RECORD_SEEN = "viewed_record_seen";

    public static final int DARK_OFF = 0;
    public static final int DARK_FOLLOW_SYSTEM = 1;
    public static final int DARK_ALWAYS = 2;

    private static SharedPreferences prefs;
    private static Application application;

    private PatchSettings() {
    }

    /** Called from the first instruction of ChototApp.onCreate(). */
    public static void init(Application application) {
        PatchSettings.application = application;
        try {
            prefs = application.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            applyDarkMode();
            applyTelemetryComponents(application);
            ViewedAds.preload();
        } catch (Throwable t) {
            Log.e(TAG, "init failed", t);
        }
    }

    static SharedPreferences prefs(Context context) {
        if (prefs == null) {
            prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        }
        return prefs;
    }

    static Application application() {
        return application;
    }

    static SharedPreferences prefsOrNull() {
        return prefs;
    }

    private static boolean get(String key, boolean def) {
        return prefs == null ? def : prefs.getBoolean(key, def);
    }

    static boolean getBool(String key, boolean def) {
        return get(key, def);
    }

    public static boolean hideFloatingButtons() {
        return get(KEY_HIDE_FLOATING, true);
    }

    public static boolean hideAds() {
        return get(KEY_HIDE_ADS, true);
    }

    public static boolean skipAdsInit() {
        // Initializing the SDK is pointless while ads are hidden.
        return hideAds() && get(KEY_SKIP_ADS_INIT, true);
    }

    public static boolean disableFeedAutoplay() {
        return get(KEY_NO_FEED_AUTOPLAY, true);
    }

    // ---- Remove telemetry -------------------------------------------------------------

    /** True: drop analytics / marketing events (ECS, GA4 via the app, Tag Manager fan-out, Airbridge, Facebook). */
    public static boolean noTelemetry() {
        return get(KEY_NO_TELEMETRY, true);
    }

    /** True: do not upload Crashlytics crash reports. */
    public static boolean noCrashReports() {
        return get(KEY_NO_CRASH_REPORTS, true);
    }

    /** Wraps FirebaseAnalytics.setAnalyticsCollectionEnabled(enabled). */
    public static boolean analyticsCollection(boolean requested) {
        return requested && !noTelemetry();
    }

    /** Wraps FirebaseCrashlytics.setCrashlyticsCollectionEnabled(boolean). */
    public static boolean crashCollection(boolean requested) {
        return requested && !noCrashReports();
    }

    /** Wraps FirebaseCrashlytics.setCrashlyticsCollectionEnabled(Boolean); null = follow manifest. */
    public static Boolean crashCollection(Boolean requested) {
        if (requested == null || !noCrashReports()) return requested;
        return Boolean.FALSE;
    }

    /**
     * Called at the start of AirbridgeOptionBuilder.build(). With auto start off the SDK
     * still resolves deep links and tracking links, but sends no events until startTracking().
     */
    public static void configureAirbridge(Object builder) {
        if (!noTelemetry() || builder == null) return;
        try {
            builder.getClass().getMethod("setAutoStartTrackingEnabled", boolean.class)
                    .invoke(builder, false);
        } catch (Throwable t) {
            Log.e(TAG, "configureAirbridge failed", t);
        }
    }

    /**
     * Static parts that cannot be hooked cheaply: Facebook automatic events are off in the
     * manifest, so turn them back on here when telemetry is allowed. The Google Ads
     * conversion-tracking install receiver is enabled/disabled to match the switch.
     */
    private static void applyTelemetryComponents(Application app) {
        boolean allow = !noTelemetry();
        if (allow) {
            try {
                Class<?> sdk = Class.forName("com.facebook.FacebookSdk");
                sdk.getMethod("setAutoLogAppEventsEnabled", boolean.class).invoke(null, true);
                sdk.getMethod("setAdvertiserIDCollectionEnabled", boolean.class).invoke(null, true);
            } catch (Throwable t) {
                Log.w(TAG, "Facebook re-enable skipped: " + t);
            }
        }
        try {
            android.content.ComponentName receiver = new android.content.ComponentName(
                    app, "com.google.ads.conversiontracking.InstallReceiver");
            app.getPackageManager().setComponentEnabledSetting(receiver,
                    allow ? android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                          : android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    android.content.pm.PackageManager.DONT_KILL_APP);
        } catch (Throwable t) {
            Log.w(TAG, "InstallReceiver toggle skipped: " + t);
        }
    }

    public static int darkMode() {
        return prefs == null ? DARK_FOLLOW_SYSTEM : prefs.getInt(KEY_DARK_MODE, DARK_FOLLOW_SYSTEM);
    }

    /**
     * Uses AppCompat's night mode. The "Force dark" resource patch sets
     * android:forceDarkAllowed on the app themes, so when the activity configuration is night,
     * the system renderer darkens the light UI automatically (Android 10+).
     */
    static void applyDarkMode() {
        int mode;
        switch (darkMode()) {
            case DARK_OFF:
                mode = 1;  // AppCompatDelegate.MODE_NIGHT_NO
                break;
            case DARK_ALWAYS:
                mode = 2;  // AppCompatDelegate.MODE_NIGHT_YES
                break;
            default:
                mode = -1; // AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        try {
            // Reflection keeps the extension free of an AppCompat compile dependency.
            Class<?> delegate = Class.forName("androidx.appcompat.app.AppCompatDelegate");
            Method setMode = delegate.getMethod("setDefaultNightMode", int.class);
            setMode.invoke(null, mode);
        } catch (Throwable t) {
            Log.e(TAG, "applyDarkMode failed", t);
        }
    }
}
