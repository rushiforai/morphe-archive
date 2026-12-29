package app.template.extension.extension;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

/**
 * Runtime half of the {@code GmsCore support} patch.
 *
 * Google Sign-In on a **re-signed** build fails because Google Play Services (GMS)
 * validates the calling app's signing certificate. The patched app is signed with a
 * different key, so GMS answers "signature mismatch" and login never completes.
 *
 * The community fix — the one ReVanced/Morphe use for YouTube, YT Music and Google
 * Photos — is to route the app's Google Play Services dependency to **MicroG (GmsCore)**
 * and let MicroG *spoof* the app's package name and signature back to what Google's
 * servers expect. The patch half does the redirection and declares:
 *
 *   - {@code org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE} permission,
 *   - {@code <vendor>.SPOOFED_PACKAGE_NAME} → the app's original package name,
 *   - {@code <vendor>.SPOOFED_PACKAGE_SIGNATURE} → SHA-256 of the app's Google release cert
 *     (extracted from the APK by the "Provide Original app certificate" patch),
 *   - {@code <vendor>.MICROG_PACKAGE_NAME}.
 *
 * This class supplies the three values the patch rewrites/injects:
 *
 *   - {@link #getGmsCoreVendorGroupId()} — the MicroG vendor group id (rewritten at patch
 *     time to the vendor the user configured, default {@code app.morphe}),
 *   - {@link #getOriginalPackageName()} — the app's pre-patch package name (rewritten),
 *   - {@link #checkGmsCore(Context)} — invoked once from the main activity's onCreate to
 *     tell the user if the MicroG/GmsCore app is missing (without it, sign-in silently
 *     does nothing).
 *
 * Deliberately dependency-free (android.* only) so it can live in this repository's small
 * extension module. It is only compiled into the app when the GmsCore patch is applied.
 */
@SuppressWarnings("unused")
public final class GmsCoreSupportPatch {

    private static final String TAG = "GmsCoreSupport";

    /** Rewritten by the patch to the configured vendor group id (default "app.morphe"). */
    public static String getGmsCoreVendorGroupId() {
        return "app.morphe";
    }

    /** Resolves the MicroG/GmsCore package name for the configured vendor group or package. */
    public static String resolveGmsCorePackageName(String vendorGroup) {
        if (vendorGroup == null || vendorGroup.isEmpty()) {
            return "app.morphe.android.gms";
        }
        if (vendorGroup.endsWith(".android.gms")
                || vendorGroup.endsWith(".manager")
                || vendorGroup.endsWith(".gms")) {
            return vendorGroup;
        }
        return vendorGroup + ".android.gms";
    }

    /** Returns the active MicroG/GmsCore package name for the patched vendor. */
    public static String getGmsCorePackageName() {
        return resolveGmsCorePackageName(getGmsCoreVendorGroupId());
    }

    /** Resolves the MicroG EXTENDED_ACCESS permission name for the configured vendor. */
    public static String resolveExtendedAccessPermission(String vendorGroup) {
        String pkg = resolveGmsCorePackageName(vendorGroup);
        if (pkg.startsWith("org.microg.gms")) {
            return pkg + ".EXTENDED_ACCESS";
        }
        String group = vendorGroup == null || vendorGroup.isEmpty() ? "app.morphe" : vendorGroup;
        if (group.endsWith(".android.gms")) {
            group = group.substring(0, group.length() - ".android.gms".length());
        } else if (group.endsWith(".manager")) {
            group = group.substring(0, group.length() - ".manager".length());
        }
        return group + ".gms.EXTENDED_ACCESS";
    }

    /** Returns the active MicroG EXTENDED_ACCESS permission name for the patched vendor. */
    public static String getExtendedAccessPermission() {
        return resolveExtendedAccessPermission(getGmsCoreVendorGroupId());
    }

    /** Rewritten by the patch to the app's original (Google-signed) package name. */
    public static String getOriginalPackageName() {
        return "";
    }

    private static boolean gmsCoreChecked = false;
    private static boolean gmsCoreMissingReported = false;
    private static boolean locationLifecycleRegistered = false;
    private static boolean locationPermissionNoticeShown = false;
    private static Activity resumedActivity = null;

    /**
     * Stock Google Play Services package name, built at runtime.
     *
     * Do NOT replace this with a string literal: the GmsCore bytecode patch rewrites every
     * {@code "com.google.android.gms"} / {@code "com.google"} string constant in the merged
     * extension to the selected MicroG vendor. A literal here turns the stock-GMS guard below
     * into vendor == vendor, silently disabling the location permission notice.
     */
    public static String getStockGmsPackageName() {
        return new String(new char[]{
                'c', 'o', 'm', '.', 'g', 'o', 'o', 'g', 'l', 'e',
                '.', 'a', 'n', 'd', 'r', 'o', 'i', 'd', '.', 'g', 'm', 's',
        });
    }

    /** True for genuine stock Google Play Services (not a MicroG/GmsCore fork). */
    public static boolean isStockGmsPackage(String packageName) {
        return packageName != null && packageName.equals(getStockGmsPackageName());
    }

    /** Location permissions MicroG's own fused-location service requests at runtime. */
    public static String[] requiredMicrogLocationPermissions(int sdkInt) {
        if (sdkInt >= 29) {
            return new String[]{
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION,
            };
        }
        return new String[]{
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
        };
    }

    /** True when the host manifest requests a location permission. */
    public static boolean hostDeclaresLocationPermission(String[] requestedPermissions) {
        if (requestedPermissions == null) {
            return false;
        }
        for (String permission : requestedPermissions) {
            if (Manifest.permission.ACCESS_FINE_LOCATION.equals(permission)
                    || Manifest.permission.ACCESS_COARSE_LOCATION.equals(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * True when a required MicroG location permission is not granted. MicroG 8 checks
     * these inside its location service and starts its own AskPermissionActivity; Android
     * 14+ blocks that background activity start, so the host stays on "Acquiring GPS"
     * with no prompt. The names are host-agnostic and vendor-aware via the package name.
     */
    public static boolean isMicrogLocationPermissionMissing(int[] grantResults, int sdkInt) {
        if (grantResults == null) {
            return false;
        }
        String[] required = requiredMicrogLocationPermissions(sdkInt);
        if (grantResults.length < required.length) {
            return false;
        }
        for (int i = 0; i < required.length; i++) {
            if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        }
        return false;
    }

    /** True when the host app itself has already been granted location access. */
    public static boolean hostHasLocationGrant(Context context) {
        if (context == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            return context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED
                    || context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return context.checkPermission(
                Manifest.permission.ACCESS_FINE_LOCATION,
                android.os.Process.myPid(),
                android.os.Process.myUid()) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Pure decision helper for the location permission notice. Kept separate from Android
     * framework calls so regression tests can verify the vendor/stock-GMS guard and SDK
     * grant matrix on the JVM.
     */
    public static boolean shouldShowLocationPermissionNotice(
            String gmsCorePackage,
            int sdkInt,
            boolean hostHasLocationGrant,
            boolean hostDeclaresLocation,
            int[] microgGrantResults) {
        if (gmsCorePackage == null || gmsCorePackage.isEmpty()
                || sdkInt < 23
                || isStockGmsPackage(gmsCorePackage)
                || !hostHasLocationGrant
                || !hostDeclaresLocation) {
            return false;
        }
        return isMicrogLocationPermissionMissing(microgGrantResults, sdkInt);
    }

    /**
     * Process-start entry called from the manifest-registered startup provider. Registers
     * the activity lifecycle hook before any Activity is created, so the notice does not
     * depend on the transient launcher/Splash Activity still being resumed.
     */
    public static void onProcessStart(Context context) {
        installLocationPermissionNotice(context);
    }

    /**
     * Called once from the patched app's main activity. Verifies that a MicroG/GmsCore
     * build is installed and usable, and warns the user if it is not — otherwise the
     * Google sign-in button appears to do nothing at all.
     *
     * Never throws: any failure here must not break app start-up.
     */
    public static void checkGmsCore(Context context) {
        if (gmsCoreChecked || context == null) {
            return;
        }
        gmsCoreChecked = true;

        try {
            String gmsCorePackage = getGmsCorePackageName();

            PackageManager pm = context.getPackageManager();
            boolean installed;
            try {
                pm.getPackageInfo(gmsCorePackage, 0);
                installed = true;
            } catch (PackageManager.NameNotFoundException e) {
                installed = false;
            }

            Log.i(TAG, "MicroG check: " + gmsCorePackage + " installed=" + installed);
            if (installed) {
                installLocationPermissionNotice(context);
                return;
            }

            reportMissing(context, gmsCorePackage);
        } catch (Throwable t) {
            Log.e(TAG, "checkGmsCore failed", t);
        }
    }

    /**
     * Runs on Activity resumes and warns once when a location-using host app is routed
     * to a MicroG package that lacks its own runtime location permissions.
     */
    private static void installLocationPermissionNotice(Context context) {
        if (locationLifecycleRegistered) {
            return;
        }
        try {
            Context appContext = context.getApplicationContext();
            if (!(appContext instanceof Application)) {
                return;
            }
            locationLifecycleRegistered = true;
            ((Application) appContext).registerActivityLifecycleCallbacks(
                    new Application.ActivityLifecycleCallbacks() {
                        @Override
                        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                        }

                        @Override
                        public void onActivityStarted(Activity activity) {
                        }

                        @Override
                        public void onActivityResumed(Activity activity) {
                            resumedActivity = activity;
                            if (locationPermissionNoticeShown) {
                                return;
                            }
                            // Resolve the current resumed Activity when the delay fires. If a
                            // Splash activity finishes first, the next Activity's resume posts
                            // another check and the latest resumed Activity wins.
                            new Handler(Looper.getMainLooper()).postDelayed(
                                    GmsCoreSupportPatch::maybeShowLocationPermissionNotice,
                                    1200);
                        }

                        @Override
                        public void onActivityPaused(Activity activity) {
                            if (resumedActivity == activity) {
                                resumedActivity = null;
                            }
                        }

                        @Override
                        public void onActivityStopped(Activity activity) {
                        }

                        @Override
                        public void onActivitySaveInstanceState(
                                Activity activity, Bundle outState) {
                        }

                        @Override
                        public void onActivityDestroyed(Activity activity) {
                        }
                    });
        } catch (Throwable t) {
            Log.w(TAG, "Location permission lifecycle hook failed", t);
        }
    }

    private static void maybeShowLocationPermissionNotice() {
        Activity activity = resumedActivity;
        if (locationPermissionNoticeShown || activity == null
                || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            String gmsCorePackage = getGmsCorePackageName();
            PackageManager pm = activity.getPackageManager();
            if (!needsMicrogLocationPermissionNotice(activity, pm, gmsCorePackage)) {
                return;
            }
            locationPermissionNoticeShown = true;

            String message = "MicroG (" + gmsCorePackage + ") does not have Location permission. "
                    + "Apps that use it for location stay on \"Acquiring GPS\" until MicroG is "
                    + "allowed Location. Allow Location (and \"Allow all the time\" for background "
                    + "recording) for MicroG, then return to the app.";
            Log.w(TAG, "MicroG location permission missing: " + gmsCorePackage);

            new AlertDialog.Builder(activity)
                    .setTitle("MicroG location permission needed")
                    .setMessage(message)
                    .setPositiveButton("Open MicroG settings",
                            (dialog, which) -> openGmsCoreAppSettings(activity, gmsCorePackage))
                    .setNegativeButton("Later", null)
                    .setCancelable(true)
                    .show();
        } catch (Throwable t) {
            Log.w(TAG, "Location permission dialog failed, falling back to toast", t);
            try {
                Toast.makeText(
                        activity.getApplicationContext(),
                        "Allow Location for MicroG to fix \"Acquiring GPS\"",
                        Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
                Log.w(TAG, "Could not show MicroG location notice at all", t);
            }
        }
    }

    private static boolean needsMicrogLocationPermissionNotice(
            Context context, PackageManager pm, String gmsCorePackage) {
        try {
            if (gmsCorePackage == null || gmsCorePackage.isEmpty()) {
                return false;
            }
            boolean installed;
            try {
                pm.getApplicationInfo(gmsCorePackage, 0);
                installed = true;
            } catch (PackageManager.NameNotFoundException e) {
                installed = false;
            }
            if (!installed) {
                return false;
            }
            PackageInfo hostInfo = pm.getPackageInfo(
                    context.getPackageName(), PackageManager.GET_PERMISSIONS);
            boolean declaresLocation =
                    hostDeclaresLocationPermission(hostInfo.requestedPermissions);
            boolean hostGranted = hostHasLocationGrant(context);
            String[] required = requiredMicrogLocationPermissions(Build.VERSION.SDK_INT);
            int[] grants = new int[required.length];
            for (int i = 0; i < required.length; i++) {
                grants[i] = pm.checkPermission(required[i], gmsCorePackage);
            }
            return shouldShowLocationPermissionNotice(
                    gmsCorePackage,
                    Build.VERSION.SDK_INT,
                    hostGranted,
                    declaresLocation,
                    grants);
        } catch (Throwable t) {
            Log.w(TAG, "MicroG location permission check failed", t);
            return false;
        }
    }

    private static void openGmsCoreAppSettings(Activity activity, String gmsCorePackage) {
        try {
            Intent intent = new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", gmsCorePackage, null));
            activity.startActivity(intent);
        } catch (Throwable t) {
            try {
                Intent launch = activity.getPackageManager()
                        .getLaunchIntentForPackage(gmsCorePackage);
                if (launch != null) {
                    activity.startActivity(launch);
                }
            } catch (Throwable ignored) {
                Log.w(TAG, "Could not open MicroG settings", t);
            }
        }
    }

    private static void reportMissing(Context context, String gmsCorePackage) {
        if (gmsCoreMissingReported) {
            return;
        }
        gmsCoreMissingReported = true;

        String message = "MicroG (" + gmsCorePackage + ") is not installed.\n\n"
                + "Google sign-in only works with MicroG instead of Google Play Services. "
                + "Install MicroG, then restart the app.";

        // checkGmsCore() runs from Activity.onCreate, *before* the activity's window exists.
        // Showing a dialog immediately throws WindowManager$BadTokenException, so delay it
        // until the window is attached, and fall back to a Toast if anything still fails.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                new AlertDialog.Builder(context)
                        .setTitle("MicroG required")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .setCancelable(true)
                        .show();
            } catch (Throwable t) {
                Log.w(TAG, "Dialog failed, falling back to toast", t);
                try {
                    Toast.makeText(context.getApplicationContext(),
                            "MicroG (" + gmsCorePackage + ") is not installed",
                            Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {
                    Log.w(TAG, "Could not show MicroG notice at all", t);
                }
            }
        }, 1200);
    }
}
