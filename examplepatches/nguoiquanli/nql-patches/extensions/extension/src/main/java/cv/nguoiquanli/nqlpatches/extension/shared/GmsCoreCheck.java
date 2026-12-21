package cv.nguoiquanli.nqlpatches.extension.shared;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Toast;

import cv.nguoiquanli.nqlpatches.extension.tuya.shared.AppRuntime;

/** Warns when microG RE is missing or battery restricted. */
public final class GmsCoreCheck {
    private static final String GMS_CORE = "app.revanced.android.gms";
    private static final String PREFS = "nql_gmscore";
    private static boolean registered;
    private static boolean checked;
    private static boolean warned;

    private GmsCoreCheck() { }

    public static synchronized void register(Application application) {
        if (registered) return;
        registered = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) {
                if (!checked) activity.getWindow().getDecorView().post(() -> check(activity));
            }
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }

    private static void check(Activity activity) {
        if (checked || activity.isFinishing() || activity.isDestroyed()) return;
        SharedPreferences preferences = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            activity.getPackageManager().getPackageInfo(GMS_CORE, 0);
        } catch (PackageManager.NameNotFoundException missing) {
            if (!preferences.getBoolean("ignore_missing", false)) {
                Toast.makeText(activity, "Google sign-in and push notifications need microG RE.", Toast.LENGTH_LONG).show();
            }
            checked = true;
            return;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            PowerManager power = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
            if (power != null && !power.isIgnoringBatteryOptimizations(GMS_CORE) &&
                    !preferences.getBoolean("ignore_battery", false)) {
                Toast.makeText(activity, "Allow unrestricted battery usage for microG RE to receive notifications.", Toast.LENGTH_LONG).show();
            }
        }
        checked = true;
    }

    public static void require(String button) {
        Application application = AppRuntime.application();
        if (application == null || warned) return;
        try {
            application.getPackageManager().getPackageInfo(GMS_CORE, 0);
        } catch (PackageManager.NameNotFoundException missing) {
            warned = true;
            new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(application,
                    button + " needs microG RE. Install and sign in to a Google account.", Toast.LENGTH_LONG).show());
        }
    }
}
