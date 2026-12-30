package app.flip.microg;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Runtime companion for Morphe MicroG 8 (app.morphe.android.gms):
 *  1. Initializes early (initOrder = 2147483647) so Firebase push-token cache checks can compare
 *     the installed Morphe MicroG 8 firstInstallTime before FirebaseInitProvider runs.
 *  2. Prompts once per 24h on startup if Morphe MicroG 8 is not installed (and notes if legacy
 *     MicroG 7 app.revanced.android.gms is still installed), linking to morphe.software/microg.
 */
public class MicroGSupport extends ContentProvider {
    private static final String TAG = "MorpheMicroGSupport";
    public static final String GMS_PACKAGE = "app.morphe.android.gms";
    public static final String LEGACY_GMS_PACKAGE = "app.revanced.android.gms";
    public static final String DOWNLOAD_URL = "https://morphe.software/microg";
    private static final String PUSH_TOKEN_VERSION_SEPARATOR = "|";

    private static final String PREFS = "morphe_microg_support";
    private static final String KEY_LAST_PROMPT_MS = "last_missing_microg_prompt_ms";
    private static final long PROMPT_COOLDOWN_MS = 24L * 60L * 60L * 1000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile Context appContext;

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx != null) {
            Context app = ctx.getApplicationContext();
            appContext = app != null ? app : ctx;
            Application application = ctx instanceof Application
                    ? (Application) ctx
                    : (app instanceof Application ? (Application) app : null);
            if (application != null) {
                registerMissingMicroGPrompt(application);
            }
        }
        return true;
    }

    /**
     * Injection point (Morphe PR #7036).
     * Ties Firebase's cached push-token version to Morphe MicroG's firstInstallTime so upgrading
     * from MicroG 7 or reinstalling MicroG 8 invalidates the stale cached token immediately
     * instead of waiting up to 7 days.
     */
    public static String getPushTokenVersion(String appVersion) {
        if (appVersion == null) return null;
        Context ctx = appContext;
        if (ctx == null) return appVersion;
        PackageInfo info = getPackageInfoQuietly(ctx, GMS_PACKAGE);
        if (info == null) return appVersion;
        return appVersion + PUSH_TOKEN_VERSION_SEPARATOR + info.firstInstallTime;
    }

    /**
     * Injection point (Morphe PR #7036).
     * Returns true only when the cached Firebase push token matches this app version and the
     * currently installed Morphe MicroG 8 instance.
     */
    public static boolean isPushTokenVersionCurrent(String appVersion, String cachedVersion) {
        if (cachedVersion == null || appVersion == null) return false;
        if (appContext == null) {
            return cachedVersion.equals(appVersion)
                    || cachedVersion.startsWith(appVersion + PUSH_TOKEN_VERSION_SEPARATOR);
        }
        String expected = getPushTokenVersion(appVersion);
        boolean current = cachedVersion.equals(expected);
        if (!current) {
            Log.w(TAG, "Push token is outdated (saved=" + cachedVersion + ", expected=" + expected + ")");
        }
        return current;
    }

    private static void registerMissingMicroGPrompt(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            private boolean promptedThisSession;

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null || promptedThisSession) return;
                if (isExcludedActivity(activity)) return;
                MAIN.postDelayed(() -> maybePrompt(activity), 700);
            }

            private void maybePrompt(Activity activity) {
                if (promptedThisSession || activity.isFinishing()
                        || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                    return;
                }
                if (getPackageInfoQuietly(activity, GMS_PACKAGE) != null) {
                    return;
                }
                SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                long now = System.currentTimeMillis();
                if (now - prefs.getLong(KEY_LAST_PROMPT_MS, 0L) < PROMPT_COOLDOWN_MS) {
                    return;
                }
                promptedThisSession = true;
                prefs.edit().putLong(KEY_LAST_PROMPT_MS, now).apply();

                boolean legacyInstalled = getPackageInfoQuietly(activity, LEGACY_GMS_PACKAGE) != null;
                String msg = "Patched Google Voice now requires Morphe MicroG 8 (" + GMS_PACKAGE + ").";
                if (legacyInstalled) {
                    msg += "\n\nLegacy MicroG 7 (" + LEGACY_GMS_PACKAGE + ") was detected on this device, "
                            + "which is no longer used by this build. Install Morphe MicroG 8 to sign in "
                            + "and receive notifications, and you can clean up old MicroG 7 exemptions in Patch settings.";
                } else {
                    msg += "\n\nInstall Morphe MicroG 8 to sign in and receive Google Voice calls and texts.";
                }

                try {
                    new AlertDialog.Builder(activity)
                            .setTitle("Install Morphe MicroG 8")
                            .setMessage(msg)
                            .setPositiveButton("Download", (d, w) -> {
                                try {
                                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD_URL));
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    activity.startActivity(intent);
                                } catch (Throwable t) {
                                    Log.e(TAG, "Could not open MicroG download URL", t);
                                }
                            })
                            .setNegativeButton("Later", null)
                            .show();
                } catch (Throwable t) {
                    Log.e(TAG, "Could not show missing Morphe MicroG 8 dialog", t);
                }
            }

            private boolean isExcludedActivity(Activity activity) {
                String name = activity.getClass().getName();
                return name.equals("app.flip.emergency.PatchSettingsActivity")
                        || name.equals("app.flip.emergency.EmergencyDialActivity")
                        || name.equals("app.flip.emergency.RelayIncomingCallActivity")
                        || name.equals("app.flip.emergency.RelayAnswerActivity")
                        || name.equals("app.flip.voicedialer.extension.DialActivity")
                        || name.equals("app.flip.voicedialer.extension.InCallActivity");
            }

            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }

    @SuppressWarnings("deprecation")
    private static PackageInfo getPackageInfoQuietly(Context ctx, String packageName) {
        try {
            PackageManager pm = ctx.getPackageManager();
            if (Build.VERSION.SDK_INT >= 33) {
                return pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0));
            }
            return pm.getPackageInfo(packageName, 0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
