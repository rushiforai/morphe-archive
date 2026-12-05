package app.merak.extension.authenticator;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.ref.WeakReference;

/**
 * Checks that GmsCore (MicroG-RE) is installed, which the patched app needs
 * for Google sign-in and account sync, and keeps the accounts in sync without
 * the change notifications of Google Play services.
 */
@SuppressWarnings("unused")
public final class GmsCoreSupport {

    private static final String TAG = "MorpheGmsCore";
    private static final String GMS_CORE_VENDOR = "app.revanced";
    private static final String GMS_CORE_PACKAGE = GMS_CORE_VENDOR + ".android.gms";
    private static final String GOOGLE_PLAY_SERVICES_PACKAGE = "com.google.android.gms";
    private static final String GMS_CORE_DOWNLOAD_URL = "https://github.com/MorpheApp/MicroG-RE/releases/latest";

    /** Shortest time between two syncs started by the extension. */
    private static final long MIN_SYNC_INTERVAL_MS = 5_000;
    /**
     * The app asks the server for the accounts as they were 30 seconds ago, so a sync does not
     * see a change made less than 30 seconds before. After the app comes to the foreground, sync
     * again every 10 seconds for 40 seconds, to also get the changes made just before, such as
     * a code added with another app.
     */
    private static final long FOLLOW_UP_SYNC_INTERVAL_MS = 10_000;
    private static final int FOLLOW_UP_SYNCS = 4;

    private static boolean dialogShown;

    /** The app's account sync service, or null before the app created it. */
    private static WeakReference<Object> syncServiceRef = new WeakReference<>(null);
    private static boolean lifecycleCallbacksRegistered;
    /** Number of started activities of the app. */
    private static int startedActivities;
    private static boolean inForeground;
    private static boolean wasInForeground;
    private static long lastSyncRequest;

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static int followUpSyncsLeft;
    private static final Runnable followUpSync = new Runnable() {
        @Override
        public void run() {
            if (followUpSyncsLeft <= 0) return;
            if (--followUpSyncsLeft > 0) mainHandler.postDelayed(this, FOLLOW_UP_SYNC_INTERVAL_MS);
            requestSync("Syncing accounts again for recent changes");
        }
    };

    private GmsCoreSupport() {
    }

    // region Bridges. Method bodies are replaced by the patch with calls into the app.

    /** Starts the app's account sync, as pull to refresh does. */
    static void sync(Object syncService, boolean userTriggered) {
    }

    // endregion

    /** Injected at the end of the constructor of the app's account sync service. */
    public static void onSyncServiceCreated(Object syncService) {
        syncServiceRef = new WeakReference<>(syncService);
    }

    /** Injected at the start of {@code MainActivity.onCreate()}. */
    public static void checkGmsCore(Activity activity) {
        try {
            registerForegroundSync(activity);
        } catch (Throwable ex) {
            Log.e(TAG, "registerForegroundSync failure", ex);
        }
        try {
            if (isGmsCoreInstalled(activity) || dialogShown) return;
            dialogShown = true;

            M3Dialog.dialog(activity)
                    .icon(Icons.info(Ui.secondary(activity)))
                    .title("MicroG is not installed")
                    .message("This app uses MicroG instead of Google Play services. Without it, "
                            + "signing in with a Google Account and syncing codes do not work.\n\n"
                            + "You can still use the app without an account.")
                    .button("Not now", null)
                    .button("Download", M3Dialog.closing(() -> {
                        try {
                            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GMS_CORE_DOWNLOAD_URL)));
                        } catch (Exception ex) {
                            Log.e(TAG, "Could not open download page", ex);
                        }
                    }))
                    .show();
        } catch (Throwable ex) {
            Log.e(TAG, "checkGmsCore failure", ex);
        }
    }

    /**
     * Injected into the Google Play services connection configs.
     *
     * @return The package to bind to for a service action. Actions redirected to GmsCore by the
     * patch use the GmsCore vendor prefix, everything else is left to Google Play services.
     */
    public static String servicePackage(String action) {
        return action != null && action.startsWith(GMS_CORE_VENDOR + ".")
                ? GMS_CORE_PACKAGE
                : GOOGLE_PLAY_SERVICES_PACKAGE;
    }

    /**
     * Injected into the dynamic service lookup of the Google Play services client.
     *
     * @return The "chimera" provider URI of the package that handles the service action.
     */
    public static Uri serviceLookupUri(String action) {
        return new Uri.Builder()
                .scheme("content")
                .authority(servicePackage(action) + ".chimera")
                .build();
    }

    /**
     * Google Play services tells the app when the accounts change on another device or app,
     * GmsCore does not. The app only syncs when it starts, so also sync whenever the app comes
     * back to the foreground, and a few times after that, see {@link #FOLLOW_UP_SYNC_INTERVAL_MS}.
     * Moving between the app's own screens does not count, as the app stays started.
     */
    private static void registerForegroundSync(Activity activity) {
        if (lifecycleCallbacksRegistered) return;
        lifecycleCallbacksRegistered = true;

        // Registered from MainActivity.onCreate(), before any activity of the app is started.
        activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityStarted(Activity started) {
                if (startedActivities++ == 0 && !inForeground) {
                    inForeground = true;
                    onAppForeground();
                }
            }

            @Override
            public void onActivityStopped(Activity stopped) {
                startedActivities = Math.max(0, startedActivities - 1);
                // A configuration change, such as rotating, restarts the activity right away.
                if (startedActivities == 0 && !stopped.isChangingConfigurations()) {
                    inForeground = false;
                    // Syncing in the background is not needed, the app syncs when it returns.
                    followUpSyncsLeft = 0;
                    mainHandler.removeCallbacks(followUpSync);
                }
            }

            @Override
            public void onActivityCreated(Activity created, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityResumed(Activity resumed) {
            }

            @Override
            public void onActivityPaused(Activity paused) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity destroyed) {
            }
        });
    }

    private static void onAppForeground() {
        // The app syncs by itself when it starts.
        if (wasInForeground) requestSync("App returned to the foreground, syncing accounts");
        wasInForeground = true;

        followUpSyncsLeft = FOLLOW_UP_SYNCS;
        mainHandler.removeCallbacks(followUpSync);
        mainHandler.postDelayed(followUpSync, FOLLOW_UP_SYNC_INTERVAL_MS);
    }

    private static void requestSync(String reason) {
        try {
            Object syncService = syncServiceRef.get();
            if (syncService == null) return; // Not created yet, the app syncs when it creates it.

            long now = SystemClock.elapsedRealtime();
            if (lastSyncRequest != 0 && now - lastSyncRequest < MIN_SYNC_INTERVAL_MS) return;
            lastSyncRequest = now;

            Log.d(TAG, reason);
            // Not user triggered: a failure is only logged, as for the sync when the app starts.
            sync(syncService, false);
        } catch (Throwable ex) {
            Log.e(TAG, "requestSync failure", ex);
        }
    }

    private static boolean isGmsCoreInstalled(Activity activity) {
        try {
            activity.getPackageManager().getPackageInfo(GMS_CORE_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException ex) {
            return false;
        }
    }
}
