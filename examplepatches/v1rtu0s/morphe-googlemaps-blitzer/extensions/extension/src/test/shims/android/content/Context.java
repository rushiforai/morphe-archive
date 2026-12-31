package android.content;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import java.io.File;

/**
 * Abstract Context shim matching Android methods used by extension runtime modules.
 */
public abstract class Context {
    public static final int MODE_PRIVATE = 0;
    public static final int RECEIVER_NOT_EXPORTED = 4;
    public static final String AUDIO_SERVICE = "audio";
    public static final String LOCATION_SERVICE = "location";
    public static final String NOTIFICATION_SERVICE = "notification";
    public static final String POWER_SERVICE = "power";
    public static final String SENSOR_SERVICE = "sensor";
    public static final String UI_MODE_SERVICE = "uimode";

    public Context() {}

    public abstract Context getApplicationContext();
    public abstract String getPackageName();
    public abstract SharedPreferences getSharedPreferences(String name, int mode);
    public abstract File getFilesDir();
    public abstract File getCacheDir();
    public abstract File[] getExternalFilesDirs(String type);
    public abstract Object getSystemService(String name);
    public abstract PackageManager getPackageManager();
    public abstract ApplicationInfo getApplicationInfo();
    public abstract Resources getResources();
    public abstract ContentResolver getContentResolver();
    public abstract int checkSelfPermission(String permission);
    public abstract Context createConfigurationContext(Configuration overrideConfiguration);
    public abstract void startActivity(Intent intent);
    public abstract ComponentName startService(Intent service);
    public abstract ComponentName startForegroundService(Intent service);
    public abstract boolean stopService(Intent name);
    public abstract Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter);
    public abstract Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter, int flags);
    public abstract void unregisterReceiver(BroadcastReceiver receiver);
    public abstract void sendBroadcast(Intent intent);
    public Object getMainExecutor() { return null; }
    public String getString(int resId) { return ""; }
}
