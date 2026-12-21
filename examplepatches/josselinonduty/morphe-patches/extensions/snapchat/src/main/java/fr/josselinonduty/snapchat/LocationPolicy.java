package fr.josselinonduty.snapchat;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Applies the location switch to what only the OS controls: permissions and components. */
final class LocationPolicy implements Application.ActivityLifecycleCallbacks {
    private static final String META_ENABLED = "fr.josselinonduty.snapchat.feature.location";
    private static final String PACKAGE = "com.snap.location.loda.bindings.";
    // Disabled in the manifest by the Disable location patch.
    private static final String[] COMPONENTS = {
        "LodaDaemonService", "LodaMainAppMailboxService", "GeofenceBroadcastReceiver",
    };

    private boolean done;

    static void register(Application app) {
        app.registerActivityLifecycleCallbacks(new LocationPolicy());
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle state) {
        if (done) return;
        done = true;
        try {
            apply(activity.getApplicationContext());
        } catch (Exception error) {
            Log.e("PatchSettings", "location policy failed", error);
        }
    }

    /** Also called just before the app closes, so that the revocation takes effect at once. */
    static void apply(Context context) throws PackageManager.NameNotFoundException {
        PackageManager packages = context.getPackageManager();
        ApplicationInfo info = packages.getApplicationInfo(
                context.getPackageName(), PackageManager.GET_META_DATA);
        if (info.metaData == null || !info.metaData.getBoolean(META_ENABLED, false)) return;

        boolean block = Features.blockLocation();
        for (String name : COMPONENTS) {
            packages.setComponentEnabledSetting(
                    new ComponentName(context, PACKAGE + name),
                    block ? PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                            : PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        List<String> granted = toRevoke(context);
        // Takes effect once the process is gone and stays gone for a few seconds.
        if (!granted.isEmpty()) context.revokeSelfPermissionsOnKill(granted);
    }

    /** The location permissions still granted although location is blocked. */
    static List<String> toRevoke(Context context) {
        if (!Features.blockLocation() || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return new ArrayList<>();
        }
        List<String> granted = new ArrayList<>(Arrays.asList(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION));
        granted.removeIf(name ->
                context.checkSelfPermission(name) != PackageManager.PERMISSION_GRANTED);
        return granted;
    }

    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityResumed(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivityDestroyed(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
