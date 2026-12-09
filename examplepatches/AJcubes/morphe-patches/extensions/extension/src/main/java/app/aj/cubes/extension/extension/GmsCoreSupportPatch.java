package app.aj.cubes.extension.extension;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Toast;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/**
 * Runtime GmsCore / MicroG RE support hooks, injected into the patched app.
 */
@SuppressWarnings("unused")
public class GmsCoreSupportPatch {

    private static final String DONT_KILL_MY_APP_URL = "https://dontkillmyapp.com/";
    private static final String DONT_KILL_MY_APP_NAME_PARAMETER = "?app=MicroG";
    private static final String BUILD_MANUFACTURER =
            Build.MANUFACTURER.toLowerCase(Locale.ROOT).replace(" ", "-");
    private static final long MIN_REQUIRED_VERSION_CODE = 255070104L;

    private static volatile Boolean dontKillMyAppManufacturerSupported;

    private static String getOriginalPackageName() {
        return null; // Patched at build time to return the original package name.
    }

    private static String getGmsCoreVendorGroupId() {
        return "app.revanced"; // Patched at build time to return the user-selected vendor group.
    }

    private static String getGmsCorePackageName() {
        String vendor = getGmsCoreVendorGroupId();
        if (vendor == null || vendor.isEmpty()) {
            return "app.revanced.android.gms";
        }
        return vendor.endsWith(".android.gms") ? vendor : vendor + ".android.gms";
    }

    private static Uri getGmsCoreProviderUri() {
        String vendor = getGmsCoreVendorGroupId();
        String group = (vendor != null && vendor.endsWith(".android.gms"))
                ? vendor.substring(0, vendor.length() - ".android.gms".length())
                : (vendor == null || vendor.isEmpty() ? "app.revanced" : vendor);
        return Uri.parse("content://" + group + ".android.gsf.gservices/prefix");
    }

    private static void showToastLong(Context context, String message) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        Handler mainHandler = new Handler(Looper.getMainLooper());
        mainHandler.post(() -> Toast.makeText(
                appContext != null ? appContext : context,
                message,
                Toast.LENGTH_LONG
        ).show());
    }

    private static void openUrlAndExit(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Context target = context.getApplicationContext() != null
                    ? context.getApplicationContext()
                    : context;
            target.startActivity(intent);
        } catch (Exception ignored) {
        }
        System.exit(0);
    }

    private static void showActionDialog(
            Activity activity,
            String title,
            String message,
            String positiveText,
            Runnable onPositive
    ) {
        if (activity == null || activity.isFinishing()) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(positiveText, (d, which) -> {
                        if (onPositive != null) onPositive.run();
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .setCancelable(true)
                    .create();
            dialog.show();
        }, 100L);
    }

    public static void checkGmsCore(Context context) {
        if (context == null) return;
        try {
            String originalPackageName = getOriginalPackageName();
            if (originalPackageName != null &&
                    originalPackageName.equals(context.getPackageName())) {
                return;
            }

            String gmsCorePackageName = getGmsCorePackageName();
            PackageManager manager = context.getPackageManager();

            try {
                PackageInfo info = manager.getPackageInfo(
                        gmsCorePackageName,
                        PackageManager.GET_ACTIVITIES
                );

                long version = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
                        ? info.getLongVersionCode()
                        : info.versionCode;
                if (version < MIN_REQUIRED_VERSION_CODE) {
                    showToastLong(
                            context,
                            "Installed " + gmsCorePackageName +
                                    " is outdated. Please update to a newer MicroG RE release."
                    );
                    Intent launchIntent = manager.getLaunchIntentForPackage(gmsCorePackageName);
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(launchIntent);
                    }
                    return;
                }
            } catch (PackageManager.NameNotFoundException e) {
                showToastLong(
                        context,
                        "MicroG / GmsCore (" + gmsCorePackageName + ") is not installed. " +
                                "Google sign-in will not work."
                );
                openUrlAndExit(context, getGmsCoreDownloadUrl());
                return;
            }

            Activity activity = (context instanceof Activity) ? (Activity) context : null;

            if (!isAndroidAutomotive(context) && batteryOptimizationsEnabled(context, gmsCorePackageName)) {
                if (activity != null) {
                    showActionDialog(
                            activity,
                            "MicroG Battery Optimization",
                            gmsCorePackageName + " is restricted by battery optimizations, " +
                                    "which can break notifications and background sync.",
                            "Continue",
                            () -> openDisableBatteryOptimizations(activity, gmsCorePackageName)
                    );
                } else {
                    showToastLong(
                            context,
                            "Disable battery optimizations for " + gmsCorePackageName +
                                    " in system settings for reliable background operation."
                    );
                }
                return;
            }

            var client = context.getContentResolver().acquireContentProviderClient(getGmsCoreProviderUri());
            try {
                if (client == null) {
                    checkDontKillMyAppManufacturerAsync();
                    if (activity != null) {
                        showActionDialog(
                                activity,
                                "MicroG Background Service",
                                gmsCorePackageName + " is not currently running in the background.",
                                "Open Guide",
                                () -> openUrlAndExit(context, buildDontKillMyAppUrl())
                        );
                    } else {
                        showToastLong(
                                context,
                                gmsCorePackageName + " is not running in the background."
                        );
                    }
                }
            } finally {
                if (client != null) {
                    client.close();
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static void checkGmsCore(Activity activity) {
        checkGmsCore((Context) activity);
    }

    @SuppressLint("BatteryLife")
    private static void openDisableBatteryOptimizations(Activity activity, String gmsCorePackageName) {
        try {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.fromParts("package", gmsCorePackageName, null));
            activity.startActivityForResult(intent, 0);
        } catch (Exception ignored) {
        }
    }

    private static void checkDontKillMyAppManufacturerAsync() {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(DONT_KILL_MY_APP_URL + "api/v2/" + BUILD_MANUFACTURER + ".json");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                dontKillMyAppManufacturerSupported = connection.getResponseCode() == 200;
            } catch (Exception ignored) {
                dontKillMyAppManufacturerSupported = null;
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }, "gms-dkma-check").start();
    }

    private static String buildDontKillMyAppUrl() {
        Boolean supported = dontKillMyAppManufacturerSupported;
        String suffix;
        if (supported == null) {
            suffix = "";
        } else if (supported) {
            suffix = BUILD_MANUFACTURER;
        } else {
            suffix = "general";
        }
        return DONT_KILL_MY_APP_URL + suffix + DONT_KILL_MY_APP_NAME_PARAMETER;
    }

    private static boolean batteryOptimizationsEnabled(Context context, String gmsCorePackageName) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return false;
        }
        PowerManager powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return powerManager != null && !powerManager.isIgnoringBatteryOptimizations(gmsCorePackageName);
    }

    private static boolean isAndroidAutomotive(Context context) {
        return context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE);
    }

    private static String getGmsCoreDownloadUrl() {
        String vendorGroup = getGmsCoreVendorGroupId();
        if ("app.revanced".equals(vendorGroup)) {
            return "https://morphe.software/microg";
        }
        return "https://github.com/MicroG/GmsCore/releases";
    }
}
