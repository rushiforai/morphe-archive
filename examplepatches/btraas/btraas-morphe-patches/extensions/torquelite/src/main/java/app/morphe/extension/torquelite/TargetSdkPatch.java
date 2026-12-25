package app.morphe.extension.torquelite;

import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;

/**
 * Keeps the app working when it targets the latest Android version: notification channels,
 * PendingIntent and receiver flags, and Bluetooth.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class TargetSdkPatch {
    private static final String TAG = "morphe: torquelite";

    private static final String ALERTS_CHANNEL = "alerts";

    private static boolean alertsChannelCreated;
    private static boolean callbacksRegistered;

    private static volatile int startedActivities;

    private TargetSdkPatch() {
    }

    /** Replaced by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    // region Startup

    static void onMainCreated(Activity activity) {
        registerCallbacks(activity.getApplication());
    }

    private static synchronized void registerCallbacks(Application application) {
        if (callbacksRegistered) return;
        callbacksRegistered = true;

        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
                startedActivities++;
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
                startedActivities--;
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    // endregion

    // region Services

    /**
     * Injection point. Replaces Context.startService(), which the app's ad and messaging libraries use.
     * Services can no longer be started while the app is in the background, which they did not expect.
     */
    public static ComponentName startService(Context caller, Intent intent) {
        try {
            return caller.startService(intent);
        } catch (IllegalStateException | SecurityException ex) {
            Log.w(TAG, "Could not start service " + intent.getComponent(), ex);
            return null;
        }
    }

    // endregion

    // region Notifications

    /** Injection point. Replaces NotificationManager.notify(int, Notification). */
    public static void notify(NotificationManager manager, int id, Notification notification) {
        Context c = CompatibilityPatch.context();
        if (c != null) notification = withChannel(c, notification);
        manager.notify(id, notification);
    }

    /** Notifications without a channel are no longer shown. The app's status notification has one. */
    private static Notification withChannel(Context c, Notification notification) {
        if (Build.VERSION.SDK_INT < 26 || notification.getChannelId() != null) return notification;
        try {
            createAlertsChannel(c);
            return Notification.Builder.recoverBuilder(c, notification).setChannelId(ALERTS_CHANNEL).build();
        } catch (Exception ex) {
            Log.e(TAG, "Could not set the notification channel", ex);
            return notification;
        }
    }

    private static synchronized void createAlertsChannel(Context c) {
        if (alertsChannelCreated) return;
        c.getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(ALERTS_CHANNEL, "Alerts", NotificationManager.IMPORTANCE_DEFAULT));
        alertsChannelCreated = true;
    }

    // endregion

    // region Intents and receivers

    /** Injection point. Replaces PendingIntent.getActivity(). */
    public static PendingIntent getActivity(Context c, int requestCode, Intent intent, int flags) {
        return PendingIntent.getActivity(c, requestCode, intent, immutable(flags));
    }

    /** Injection point. Replaces PendingIntent.getService(). */
    public static PendingIntent getService(Context c, int requestCode, Intent intent, int flags) {
        return PendingIntent.getService(c, requestCode, intent, immutable(flags));
    }

    /** Injection point. Replaces PendingIntent.getBroadcast(). */
    public static PendingIntent getBroadcast(Context c, int requestCode, Intent intent, int flags) {
        return PendingIntent.getBroadcast(c, requestCode, intent, immutable(flags));
    }

    private static int immutable(int flags) {
        if ((flags & (PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_MUTABLE)) == 0) flags |= PendingIntent.FLAG_IMMUTABLE;
        return flags;
    }

    /**
     * Injection point. Replaces Context.registerReceiver(), which must now say whether other apps
     * can send to the receiver. They could before, so they still can.
     */
    public static Intent registerReceiver(Context c, BroadcastReceiver receiver, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= 26) return c.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
        return c.registerReceiver(receiver, filter);
    }

    // endregion

    // region Device

    /**
     * Injection point. Replaces TelephonyManager.getDeviceId(), which apps can no longer read.
     * The app shows it in the settings to tell phones apart, so this returns another fixed id.
     */
    public static String getDeviceId(TelephonyManager telephony) {
        try {
            return telephony.getDeviceId();
        } catch (SecurityException ex) {
            Context c = CompatibilityPatch.context();
            return c == null ? null : Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ANDROID_ID);
        }
    }

    /**
     * Injection point. Replaces BluetoothAdapter.enable(), which no longer works.
     * Asks the user instead, while the app is on screen.
     */
    public static boolean enableBluetooth(BluetoothAdapter adapter) {
        if (Build.VERSION.SDK_INT < 33) {
            try {
                return adapter.enable();
            } catch (SecurityException ex) {
                Log.w(TAG, "Could not turn on Bluetooth", ex);
                return false;
            }
        }

        Context c = CompatibilityPatch.context();
        if (c == null || startedActivities <= 0) return false;
        try {
            c.startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (Exception ex) {
            Log.w(TAG, "Could not ask to turn on Bluetooth", ex);
            return false;
        }
    }

    /** Injection point. Replaces BluetoothAdapter.disable(), which no longer works. */
    public static boolean disableBluetooth(BluetoothAdapter adapter) {
        if (Build.VERSION.SDK_INT >= 33) return false;
        try {
            return adapter.disable();
        } catch (SecurityException ex) {
            return false;
        }
    }

    // Bluetooth calls that need the Bluetooth permissions, which the user may not have granted yet.
    // They threw nothing before, so the app does not always catch the SecurityException and would close.

    /** Injection point. */
    public static Set<BluetoothDevice> getBondedDevices(BluetoothAdapter adapter) {
        try {
            return adapter.getBondedDevices();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return Collections.emptySet();
        }
    }

    /** Injection point. */
    public static String getAdapterAddress(BluetoothAdapter adapter) {
        try {
            return adapter.getAddress();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return null;
        }
    }

    /** Injection point. */
    public static String getName(BluetoothDevice device) {
        try {
            return device.getName();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return device.getAddress();
        }
    }

    /** Injection point. */
    public static boolean isDiscovering(BluetoothAdapter adapter) {
        try {
            return adapter.isDiscovering();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return false;
        }
    }

    /** Injection point. */
    public static boolean cancelDiscovery(BluetoothAdapter adapter) {
        try {
            return adapter.cancelDiscovery();
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return false;
        }
    }

    /** Injection point. */
    public static boolean startLeScan(BluetoothAdapter adapter, BluetoothAdapter.LeScanCallback callback) {
        try {
            return adapter.startLeScan(callback);
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return false;
        }
    }

    /** Injection point. */
    public static void stopLeScan(BluetoothAdapter adapter, BluetoothAdapter.LeScanCallback callback) {
        try {
            adapter.stopLeScan(callback);
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
        }
    }

    /** Injection point. */
    public static void startScan(BluetoothLeScanner scanner, ScanCallback callback) {
        try {
            scanner.startScan(callback);
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
        }
    }

    /** Injection point. */
    public static void stopScan(BluetoothLeScanner scanner, ScanCallback callback) {
        try {
            scanner.stopScan(callback);
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
        }
    }

    /** Injection point. A failed connection, which the app retries. */
    public static BluetoothSocket createRfcommSocketToServiceRecord(BluetoothDevice device, UUID uuid) throws IOException {
        try {
            return device.createRfcommSocketToServiceRecord(uuid);
        } catch (SecurityException ex) {
            throw missingBluetoothPermission(ex);
        }
    }

    /** Injection point. */
    public static BluetoothSocket createInsecureRfcommSocketToServiceRecord(BluetoothDevice device, UUID uuid)
            throws IOException {
        try {
            return device.createInsecureRfcommSocketToServiceRecord(uuid);
        } catch (SecurityException ex) {
            throw missingBluetoothPermission(ex);
        }
    }

    /** Injection point. */
    public static void connect(BluetoothSocket socket) throws IOException {
        try {
            socket.connect();
        } catch (SecurityException ex) {
            throw missingBluetoothPermission(ex);
        }
    }

    /** Injection point. Returns null, as Android does when it cannot connect. */
    public static BluetoothGatt connectGatt(BluetoothDevice device, Context c, boolean autoConnect,
                                            BluetoothGattCallback callback) {
        try {
            return device.connectGatt(c, autoConnect, callback);
        } catch (SecurityException ex) {
            logMissingBluetoothPermission(ex);
            return null;
        }
    }

    private static IOException missingBluetoothPermission(SecurityException ex) {
        logMissingBluetoothPermission(ex);
        return new IOException("Bluetooth permission not granted", ex);
    }

    private static void logMissingBluetoothPermission(SecurityException ex) {
        Log.w(TAG, "Bluetooth permission not granted: " + ex.getMessage());
    }

    // endregion
}
