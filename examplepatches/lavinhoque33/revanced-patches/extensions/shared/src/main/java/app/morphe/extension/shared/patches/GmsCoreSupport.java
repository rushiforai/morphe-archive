/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 * https://github.com/MorpheApp/morphe-patches/pull/6189
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.patches;

import static app.morphe.extension.shared.settings.BaseSettings.GMS_SHOW_DIALOG;
import static app.morphe.extension.shared.settings.SharedYouTubeSettings.GMS_CORE_REMOTE_AUTH;
import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.shared.utils.Utils.isSDKAbove;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.SearchManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.ContentProviderClient;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.media.MediaRoute2Info;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Pair;
import android.widget.LinearLayout;

import org.apache.commons.lang3.StringUtils;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import app.morphe.extension.shared.ui.AlertDialogButtons;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

@SuppressWarnings({"deprecation", "unused"})
public class GmsCoreSupport {
    private static final String PACKAGE_NAME_YOUTUBE = "com.google.android.youtube";
    private static final String PACKAGE_NAME_YOUTUBE_MUSIC = "com.google.android.apps.youtube.music";
    // Build at runtime so the GmsCore patch does not rewrite the Play services package to GmsCore.
    private static final String PLAY_SERVICES_PACKAGE = String.join(".", "com", "google", "android", "gms");
    private static final String PLAY_SERVICES_ROUTE_ID_PREFIX = PLAY_SERVICES_PACKAGE + "/";

    private static final String GMS_CORE_PACKAGE_NAME
            = getGmsCoreVendorGroupId() + ".android.gms";
    private static final Uri GMS_CORE_PROVIDER
            = Uri.parse("content://" + getGmsCoreVendorGroupId() + ".android.gsf.gservices/prefix");
    // Build at runtime: the GmsCore patch rewrites every "com.google" string to the vendor group id,
    // which would make this equal to getGmsCoreVendorGroupId() in every patched app.
    private static final String GMS_CORE_ORIGINAL_VENDOR_GROUP_ID = String.join(".", "com", "google");
    private static final String DONT_KILL_MY_APP_LINK
            = "https://dontkillmyapp.com";

    /**
     * Activity of GmsCore that lets another app ask for a token of a different package. It is only exported by
     * MicroG-RE versions that give out tokens of other Google apps.
     */
    private static final String GMS_CORE_REMOTE_AUTH_ACTIVITY_CLASS
            = "org.microg.gms.auth.AskPackageOverrideActivity";

    /**
     * Whether the installed GmsCore can give out tokens of other Google apps.
     * Set once the context is available.
     */
    @Nullable
    private static volatile Boolean remoteAuthSupported;

    /**
     * Whether 'Sign in to Google apps' is turned on and supported by the installed GmsCore.
     * Set once the context is available. The setting needs an app restart to take effect.
     */
    @Nullable
    private static volatile Boolean remoteAuthEnabled;

    /**
     * Account capabilities of child, supervised and teen accounts, as Base32 of "303-cap", "1242-cap",
     * "1786-cap" and "322-cap". GmsCore allows the capabilities it can not look up, so every account got
     * the defaults of a supervised or teen account, such as the bedtime, break and Shorts feed limit
     * reminders turned on, which are set again for each account that is used for the first time,
     * such as after switching account or clearing the app data.
     * Google Play services denies them for other accounts.
     */
    private static final List<String> SUPERVISED_ACCOUNT_CAPABILITIES = List.of(
            "gmydglldmfya",
            "gezdimrnmnqxa",
            "ge3tqnrnmnqxa",
            "gmzdelldmfya"
    );

    /**
     * Injection point.
     *
     * @return If the account capability check is denied without asking GmsCore.
     */
    public static boolean denySupervisedAccountCapability(@Nullable String[] capabilities) {
        if (capabilities != null) {
            for (String capability : capabilities) {
                if (SUPERVISED_ACCOUNT_CAPABILITIES.contains(capability)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Largest retry multiplier of the Cast SDK client. With its 5 second base the retry delay stops growing
     * at about 21 minutes. The stock multiplier squares after every failed fetch and wraps to 0 on the
     * seventh failure of a session, which retries without any delay.
     */
    private static final long MAX_CAST_RETRY_MULTIPLIER = 256;

    /** Set by the first failed Cast context fetch. The stock retry timer is then the only retry source. */
    private static volatile boolean castContextFetchFailed;

    /**
     * Injection point. Called before every new Cast context request, and each one that fails queues
     * a retry of its own, so requests are only made while no earlier fetch failed.
     * Some GmsCore variants do not provide the native Cast controller service,
     * and others provide it without the Cast framework module that the context needs.
     */
    public static boolean shouldFetchCastContext(Context context) {
        return !castContextFetchFailed && hasCastControllerService(context);
    }

    /**
     * Injection point. Called after every failed Cast context fetch, in place of squaring the retry multiplier.
     *
     * @return The next retry multiplier, never below the current one and never above the maximum.
     */
    public static long backOffCastContextRetry(long multiplier) {
        castContextFetchFailed = true;
        if (multiplier <= 0 || multiplier >= MAX_CAST_RETRY_MULTIPLIER) {
            return MAX_CAST_RETRY_MULTIPLIER;
        }
        return Math.min(multiplier * multiplier, MAX_CAST_RETRY_MULTIPLIER);
    }

    /**
     * @return If this is a YouTube app that is patched to run with GmsCore under a different package name.
     */
    private static boolean isYouTubeUsingGmsCore(Context context) {
        String packageName = context.getPackageName();

        return PatchStatus.GmsCoreSupport()
                && !PACKAGE_NAME_YOUTUBE.equals(packageName)
                && packageName.equals(PatchStatus.PackageNameYouTube());
    }

    /**
     * Not available on root installations, where the app runs under its original package name
     * and the 'GmsCore support' patch is not applied, or in YouTube Music.
     *
     * @return If the installed GmsCore can give out tokens of other Google apps.
     */
    public static boolean isRemoteAuthSupported() {
        Boolean supported = remoteAuthSupported;
        if (supported == null) {
            if (!Utils.isContextSet()) {
                // Checked again once the context is available.
                return false;
            }

            Context context = Utils.getContext();
            supported = false;
            if (isYouTubeUsingGmsCore(context)) {
                try {
                    supported = context.getPackageManager().getActivityInfo(
                            new ComponentName(GMS_CORE_PACKAGE_NAME, GMS_CORE_REMOTE_AUTH_ACTIVITY_CLASS), 0
                    ).exported;
                } catch (PackageManager.NameNotFoundException ex) {
                    Logger.printDebug(() -> "GmsCore remote auth activity not found");
                }
            }
            remoteAuthSupported = supported;
        }

        return supported;
    }

    /**
     * @return If 'Sign in to Google apps' is turned on and supported by the installed GmsCore.
     */
    public static boolean isRemoteAuthEnabled() {
        Boolean enabled = remoteAuthEnabled;
        if (enabled == null) {
            if (!Utils.isContextSet()) {
                Logger.printInfo(() -> "Cannot check isRemoteAuthEnabled, context is not set");
                return false;
            }

            enabled = GMS_CORE_REMOTE_AUTH.get() && isRemoteAuthSupported();
            remoteAuthEnabled = enabled;
        }

        return enabled;
    }

    private static boolean hasCastControllerService(Context context) {
        Intent intent = new Intent(GMS_CORE_PACKAGE_NAME + ".cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE")
                .setPackage(GMS_CORE_PACKAGE_NAME);
        return context.getPackageManager().resolveService(intent, 0) != null;
    }

    /**
     * Injection point. AndroidX can discover the same Cast receiver through both packages.
     * Treat the Play services provider as absent so AndroidX does not bind to it alongside GmsCore.
     */
    @Nullable
    public static ServiceInfo getRouteProviderService(ResolveInfo provider) {
        ServiceInfo service = provider.serviceInfo;
        return service != null && PLAY_SERVICES_PACKAGE.equals(service.packageName) ? null : service;
    }

    /**
     * Injection point. Framework MediaRouter2 can publish Play services routes independently of AndroidX.
     */
    @RequiresApi(Build.VERSION_CODES.R)
    public static List<MediaRoute2Info> filterPlayServicesRoutes(List<MediaRoute2Info> routes) {
        List<MediaRoute2Info> filtered = null;
        for (int index = 0; index < routes.size(); index++) {
            MediaRoute2Info route = routes.get(index);
            if (route != null && route.getId().startsWith(PLAY_SERVICES_ROUTE_ID_PREFIX)) {
                if (filtered == null) {
                    filtered = new ArrayList<>(routes.size() - 1);
                    filtered.addAll(routes.subList(0, index));
                }
            } else if (filtered != null) {
                filtered.add(route);
            }
        }
        return filtered == null ? routes : filtered;
    }

    /**
     * Group IDs of the GmsCore builds a patched app can be made for.
     * Kept in sync with the values of the patch option.
     */
    private static final String[] GMS_CORE_VENDOR_GROUP_IDS = {
            "app.revanced",
            "app.rvx",
            "app.morphe",
            "com.mgoogle",
            "app.reseam",
    };

    static String getGmsCorePackageName(String vendorGroupId) {
        return vendorGroupId + ".android.gms";
    }

    /**
     * @return The name the vendor gives to its GmsCore. Not translated.
     */
    static String getGmsCoreName(String vendorGroupId) {
        return switch (vendorGroupId) {
            case "app.revanced" -> "ReVanced GmsCore";
            case "app.rvx" -> "RVX GmsCore";
            case "app.morphe" -> "Morphe MicroG";
            case "com.mgoogle" -> "Vanced MicroG";
            case "app.reseam" -> "Reseam GmsCore";
            default -> "GmsCore";
        };
    }

    /**
     * @return The group ID of an installed GmsCore this app was not patched for, or null if there is none.
     *         Such an installation explains why the user believes GmsCore is installed.
     */
    @Nullable
    static String findOtherGmsCoreVendorGroupId(PackageManager manager) {
        String configured = getGmsCoreVendorGroupId();
        for (String vendorGroupId : GMS_CORE_VENDOR_GROUP_IDS) {
            if (vendorGroupId.equals(configured)) continue;
            try {
                manager.getPackageInfo(getGmsCorePackageName(vendorGroupId), 0);
                return vendorGroupId;
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        return null;
    }

    /**
     * Opens the GmsCore download page and closes the app.
     */
    static void openGmsCoreDownload(Context context) {
        open(context, getGmsCoreDownload());
    }

    private static void open(Context context, String queryOrLink) {
        Intent intent;
        try {
            // Check if queryOrLink is a valid URL.
            new URL(queryOrLink);

            intent = new Intent(Intent.ACTION_VIEW, Uri.parse(queryOrLink));
        } catch (MalformedURLException e) {
            intent = new Intent(Intent.ACTION_WEB_SEARCH);
            intent.putExtra(SearchManager.QUERY, queryOrLink);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            // Not started from the activity. YouTube overrides startActivity() of its main activity with
            // code that only works after onCreate() is done, and that logs the failure instead of throwing it.
            context.getApplicationContext().startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Logger.printInfo(() -> "No app can open: " + queryOrLink, ex);
            Utils.showToastLong(queryOrLink);
        }

        // Gracefully exit, otherwise the broken app will continue to run.
        System.exit(0);
    }

    private static void showBatteryOptimizationDialog(Activity context,
                                                      String dialogMessageRef,
                                                      String positiveButtonTextRef,
                                                      DialogInterface.OnClickListener onPositiveClickListener,
                                                      boolean showNegativeButton) {
        // Use a delay to allow the activity to finish initializing.
        // Otherwise, if device is in dark mode the dialog is shown with wrong color scheme.
        Utils.runOnMainThreadDelayed(() -> {
            if (BaseThemeUtils.isSupportModernDialog) {
                // Create the custom dialog.
                Pair<Dialog, LinearLayout> dialogPair = CustomDialog.create(
                        context,
                        // Title.
                        str("gms_core_dialog_title"),
                        // Message.
                        str(dialogMessageRef),
                        // No EditText.
                        null,
                        // OK button text.
                        str(positiveButtonTextRef),
                        // OK button action
                        () -> onPositiveClickListener.onClick(null, 0),
                        // onCancelClick: We don't want a "Cancel" button.
                        null,
                        // neutralButtonText
                        showNegativeButton ? str("gms_core_dialog_dismiss_text") : null,
                        // onNeutralClick
                        showNegativeButton ? () -> GMS_SHOW_DIALOG.save(false) : null,

                        // Dismiss dialog when onNeutralClick.
                        true
                );

                Dialog dialog = dialogPair.first;

                // Do not set cancelable to false, to allow using back button to skip the action,
                // just in case the battery change can never be satisfied.
                dialog.setCancelable(true);

                // Show the dialog
                Utils.showDialog(context, dialog);
            } else {
                AlertDialog.Builder dialogBuilder = new AlertDialogButtons.Builder(context)
                        .setIconAttribute(android.R.attr.alertDialogIcon)
                        .setTitle(str("gms_core_dialog_title"))
                        .setMessage(str(dialogMessageRef))
                        .setPositiveButton(str(positiveButtonTextRef), onPositiveClickListener);

                if (showNegativeButton) {
                    dialogBuilder.setNegativeButton(str("gms_core_dialog_dismiss_text"), (dialog, which) -> GMS_SHOW_DIALOG.save(false));
                }

                dialogBuilder.setCancelable(true);
                dialogBuilder.show();
            }
        }, 100);
    }

    /**
     * Injection point.
     */
    public static void checkGmsCore(Activity mActivity) {
        try {
            // The user is using LineageOS for microG and the original GmsCore.
            // GmsCore is a system app, so no check is required.
            if (GMS_CORE_ORIGINAL_VENDOR_GROUP_ID.equals(getGmsCoreVendorGroupId())) {
                return;
            }
            // Verify the user has not included GmsCore for a root installation.
            // GmsCore Support changes the package name, but with a mounted installation
            // all manifest changes are ignored and the original package name is used.
            if (StringUtils.equalsAny(mActivity.getPackageName(), PACKAGE_NAME_YOUTUBE, PACKAGE_NAME_YOUTUBE_MUSIC)) {
                Logger.printInfo(() -> "App is mounted with root, but GmsCore patch was included");
                // Cannot use localize text here, since the app will load
                // resources from the unpatched app and all patch strings are missing.
                Utils.showToastLong("The 'GmsCore support' patch breaks mount installations");

                // Do not exit. If the app exits before launch completes (and without
                // opening another activity), then on some devices such as Pixel phone Android 10
                // no toast will be shown and the app will continually be relaunched
                // with the appearance of a hung app.
                return;
            }

            // Verify GmsCore is installed.
            try {
                PackageManager manager = mActivity.getPackageManager();
                manager.getPackageInfo(GMS_CORE_PACKAGE_NAME, PackageManager.GET_ACTIVITIES);
            } catch (PackageManager.NameNotFoundException exception) {
                Logger.printInfo(() -> "GmsCore was not found");
                try {
                    // Not a dialog of this activity, because on some installations
                    // the app crashes before a dialog can be displayed.
                    GmsCoreMissingActivity.replaceApp(mActivity);
                } catch (RuntimeException ex) {
                    Logger.printException(() -> "Could not show that GmsCore is missing", ex);
                    Utils.showToastLong(str("gms_core_toast_not_installed_message"));
                    openGmsCoreDownload(mActivity);
                }
                return;
            }

            if (contentProviderClientUnAvailable(mActivity)) {
                Logger.printInfo(() -> "GmsCore is not running in the background");

                showBatteryOptimizationDialog(mActivity,
                        "gms_core_dialog_not_whitelisted_not_allowed_in_background_message",
                        "gms_core_dialog_open_website_text",
                        (dialog, id) -> open(mActivity, DONT_KILL_MY_APP_LINK),
                        false);
                return;
            }

            // Check if GmsCore is whitelisted from battery optimizations.
            if (isAndroidAutomotive(mActivity)) {
                // Ignore Android Automotive devices (Google built-in),
                // as there is no way to disable battery optimizations.
                Logger.printDebug(() -> "Device is Android Automotive");
            } else if (batteryOptimizationsEnabled(mActivity)) {
                Logger.printInfo(() -> "GmsCore is not whitelisted from battery optimizations");
                if (GMS_SHOW_DIALOG.get()) {
                    showBatteryOptimizationDialog(mActivity,
                            "gms_core_dialog_not_whitelisted_using_battery_optimizations_message",
                            "gms_core_dialog_continue_text",
                            (dialog, id) -> openGmsCoreDisableBatteryOptimizationsIntent(mActivity),
                            true);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "checkGmsCore failure", ex);
        }
    }

    /**
     * @return If GmsCore is not running in the background.
     */
    @SuppressWarnings("deprecation")
    private static boolean contentProviderClientUnAvailable(Context context) {
        // Check if GmsCore is running in the background.
        // Do this check before the battery optimization check.
        if (isSDKAbove(24)) {
            try (ContentProviderClient client = context.getContentResolver().acquireContentProviderClient(GMS_CORE_PROVIDER)) {
                return client == null;
            }
        } else {
            ContentProviderClient client = null;
            try {
                //noinspection resource
                client = context.getContentResolver()
                        .acquireContentProviderClient(GMS_CORE_PROVIDER);
                return client == null;
            } finally {
                if (client != null) client.release();
            }
        }
    }

    @SuppressLint("BatteryLife") // Permission is part of GmsCore
    private static void openGmsCoreDisableBatteryOptimizationsIntent(Activity mActivity) {
        if (!isSDKAbove(23)) return;
        Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
        intent.setData(Uri.fromParts("package", GMS_CORE_PACKAGE_NAME, null));
        mActivity.startActivityForResult(intent, 0);
    }

    /**
     * @return If GmsCore is not whitelisted from battery optimizations.
     */
    private static boolean batteryOptimizationsEnabled(Context context) {
        if (isSDKAbove(23) && context.getSystemService(Context.POWER_SERVICE) instanceof PowerManager powerManager) {
            return !powerManager.isIgnoringBatteryOptimizations(GMS_CORE_PACKAGE_NAME);
        }
        return false;
    }

    private static boolean isAndroidAutomotive(Context context) {
        return context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE);
    }

    private static String getGmsCoreDownload() {
        final String vendorGroupId = getGmsCoreVendorGroupId();
        return switch (vendorGroupId) {
            case "app.revanced" -> "https://github.com/revanced/gmscore/releases/latest";
            case "app.rvx" -> "https://github.com/lavinhoque33/rvx-gmscore/releases";
            case "app.morphe" -> "https://github.com/MorpheApp/MicroG-RE/releases";
            case "com.mgoogle" -> "https://github.com/inotia00/VancedMicroG/releases/latest";
            case "app.reseam" -> "https://reseam.app/download/#gmscore";
            default -> vendorGroupId + ".android.gms";
        };
    }

    // Modified by a patch. Do not touch.
    public static String getGmsCoreVendorGroupId() {
        return "app.revanced";
    }
}
