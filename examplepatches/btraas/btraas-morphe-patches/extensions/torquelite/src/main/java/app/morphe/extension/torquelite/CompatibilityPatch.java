package app.morphe.extension.torquelite;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.GpsStatus;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Replaces behavior that Torque relied on and that current Android versions removed. */
@SuppressWarnings({"unused", "deprecation"})
public final class CompatibilityPatch {
    private static final String TAG = "morphe: torquelite";

    /**
     * Permissions that were granted on install when the app was written, and the Android version that added them.
     * The phone permission is not asked for: the app only read the IMEI with it, which apps can no longer read.
     */
    private static final Object[][] RUNTIME_PERMISSIONS = {
            {Manifest.permission.ACCESS_FINE_LOCATION, 23},
            {Manifest.permission.ACCESS_COARSE_LOCATION, 23},
            {Manifest.permission.WRITE_EXTERNAL_STORAGE, 23},
            // Only asked for when the target SDK patch declares them.
            {"android.permission.BLUETOOTH_CONNECT", 31},
            {"android.permission.BLUETOOTH_SCAN", 31},
            {"android.permission.POST_NOTIFICATIONS", 33},
            {"android.permission.ACCESS_LOCAL_NETWORK", 37},
    };

    private static final String STORAGE_PERMISSION = Manifest.permission.WRITE_EXTERNAL_STORAGE;

    private CompatibilityPatch() {
    }

    /** Replaced by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /** The channel of the app's status notification. */
    private static final String STATUS_CHANNEL = "status";

    private static final String PREFERENCES = "morphe";
    private static final String PERMISSIONS_ASKED = "permissionsAsked";

    private static volatile Context context;

    /** The main screen that was closed to ask for permissions first. */
    private static volatile Activity deferredMainScreen;

    /** The user chose to start the app without all the permissions. */
    private static volatile boolean startWithoutPermissions;

    /** The app's context, for calls that are not given one. */
    static Context context() {
        if (context != null) return context;
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (application instanceof Context) context = (Context) application;
        } catch (Exception ex) {
            Log.e(TAG, "Could not get the app context", ex);
        }
        return context;
    }

    /**
     * Injection point. Called by the main screen after super.onCreate(). Returns true if the main
     * screen closed itself to ask for permissions first, as the app sets itself up only when it starts.
     */
    public static boolean deferStartup(Activity mainScreen) {
        if (context == null) context = mainScreen.getApplicationContext();
        try {
            // Android 13 asks apps that target older versions for the notification permission
            // only once they have a notification channel, when they next open a screen.
            createStatusChannel(mainScreen);

            if (startWithoutPermissions || !needsPermissions(mainScreen)) return false;

            deferredMainScreen = mainScreen;
            Intent ask = new Intent(mainScreen, PermissionActivity.class);
            ask.putExtra(PermissionActivity.EXTRA_START_INTENT, new Intent(mainScreen.getIntent()));
            mainScreen.startActivity(ask);
            mainScreen.finish();
            return true;
        } catch (Exception ex) {
            Log.e(TAG, "Could not ask for permissions", ex);
            return false;
        }
    }

    /** Injection point. Called by the main screen before onDestroy(). True if it closed itself before setting up. */
    public static boolean isDeferred(Activity mainScreen) {
        return mainScreen == deferredMainScreen;
    }

    private static boolean needsPermissions(Activity activity) throws PackageManager.NameNotFoundException {
        if (!hasStorage(activity)) return true;
        boolean asked = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(PERMISSIONS_ASKED, false);
        return !asked && !missingPermissions(activity).isEmpty();
    }

    /** Called when the user has answered, or chosen to go on without the permissions. */
    static void startWithPermissionsAsked(Activity activity) {
        activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(PERMISSIONS_ASKED, true).apply();
        startWithoutPermissions = true;
    }

    /** Runtime permissions that were granted on install when the app was written, and are not granted. */
    static List<String> missingPermissions(Context context) throws PackageManager.NameNotFoundException {
        boolean allFilesAccess = usesAllFilesAccess(context);
        List<String> declared = declaredPermissions(context);

        List<String> missing = new ArrayList<>();
        for (Object[] permission : RUNTIME_PERMISSIONS) {
            String name = (String) permission[0];
            if (Build.VERSION.SDK_INT < (Integer) permission[1] || !declared.contains(name)) continue;
            // Has no effect once the app targets Android 11.
            if (allFilesAccess && name.equals(STORAGE_PERMISSION)) continue;
            if (context.checkSelfPermission(name) != PackageManager.PERMISSION_GRANTED) missing.add(name);
        }
        return missing;
    }

    /** Android 11 and later only give shared storage to apps with "All files access". */
    static boolean usesAllFilesAccess(Context context) {
        return Build.VERSION.SDK_INT >= 30 && context.getApplicationInfo().targetSdkVersion >= 30;
    }

    static boolean hasStorage(Context context) {
        if (usesAllFilesAccess(context)) return Environment.isExternalStorageManager();
        return context.checkSelfPermission(STORAGE_PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    private static List<String> declaredPermissions(Context context) throws PackageManager.NameNotFoundException {
        String[] requested = context.getPackageManager()
                .getPackageInfo(context.getPackageName(), PackageManager.GET_PERMISSIONS).requestedPermissions;
        return requested == null ? new ArrayList<>() : Arrays.asList(requested);
    }

    static void openAllFilesAccessSettings(Activity activity) {
        try {
            activity.startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + activity.getPackageName())));
        } catch (Exception ex) {
            activity.startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
        }
    }

    /**
     * Injection point. Replaces Notification.setLatestEventInfo(), removed in Android 6.
     * Returns a new notification, as a built one can no longer be given a title.
     */
    public static Notification setLatestEventInfo(Notification original, Context context,
                                                  CharSequence title, CharSequence text,
                                                  PendingIntent intent) {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            createStatusChannel(context);
            builder = new Notification.Builder(context, STATUS_CHANNEL);
        } else {
            builder = new Notification.Builder(context);
        }
        Notification notification = builder
                .setSmallIcon(original.icon)
                .setTicker(original.tickerText)
                .setWhen(original.when)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(intent)
                .build();
        notification.flags |= original.flags;
        return notification;
    }

    private static void createStatusChannel(Context context) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationChannel status = new NotificationChannel(STATUS_CHANNEL, "Connection status", NotificationManager.IMPORTANCE_LOW);
        status.setShowBadge(false);
        context.getSystemService(NotificationManager.class).createNotificationChannel(status);
    }

    /** Injection point. Replaces Intent.createChooser(), so the chosen app can read shared files. */
    public static Intent createChooser(Intent target, CharSequence title) {
        target.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return Intent.createChooser(target, title);
    }

    // region GPS

    /**
     * Injection point. The old GPS status needs the location permission, which the user may not
     * have granted, and apps that target Android 12 can no longer listen for it at all. Both throw.
     * The app starts GPS only after this call, so it must not throw. The satellite counts are then not shown.
     */
    public static boolean addGpsStatusListener(LocationManager manager, GpsStatus.Listener listener) {
        try {
            return manager.addGpsStatusListener(listener);
        } catch (RuntimeException ex) {
            Log.w(TAG, "GPS satellite status is not available: " + ex);
            return false;
        }
    }

    /** Injection point. */
    public static void removeGpsStatusListener(LocationManager manager, GpsStatus.Listener listener) {
        try {
            manager.removeGpsStatusListener(listener);
        } catch (RuntimeException ignored) {
        }
    }

    /** Injection point. */
    public static GpsStatus getGpsStatus(LocationManager manager, GpsStatus status) {
        try {
            return manager.getGpsStatus(status);
        } catch (RuntimeException ex) {
            return status;
        }
    }

    // endregion
}
