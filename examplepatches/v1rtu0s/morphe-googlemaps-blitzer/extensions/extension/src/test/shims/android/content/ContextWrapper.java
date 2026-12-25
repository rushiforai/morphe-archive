package android.content;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import java.io.File;

/**
 * Concrete ContextWrapper shim delegating cleanly to its wrapped base Context.
 */
public class ContextWrapper extends Context {
    private Context mBase;

    public ContextWrapper(Context base) {
        this.mBase = base;
    }

    protected void attachBaseContext(Context base) {
        if (this.mBase != null) {
            throw new IllegalStateException("Base context already set");
        }
        this.mBase = base;
    }

    public Context getBaseContext() {
        return mBase;
    }

    @Override public Context getApplicationContext() {
        return mBase != null ? mBase.getApplicationContext() : this;
    }

    @Override public String getPackageName() {
        return mBase != null ? mBase.getPackageName() : "com.google.android.apps.maps";
    }

    @Override public SharedPreferences getSharedPreferences(String name, int mode) {
        return mBase != null ? mBase.getSharedPreferences(name, mode) : null;
    }

    @Override public File getFilesDir() {
        return mBase != null ? mBase.getFilesDir() : null;
    }

    @Override public File getCacheDir() {
        return mBase != null ? mBase.getCacheDir() : null;
    }

    @Override public File[] getExternalFilesDirs(String type) {
        return mBase != null ? mBase.getExternalFilesDirs(type) : new File[0];
    }

    @Override public Object getSystemService(String name) {
        return mBase != null ? mBase.getSystemService(name) : null;
    }

    @Override public PackageManager getPackageManager() {
        return mBase != null ? mBase.getPackageManager() : null;
    }

    @Override public ApplicationInfo getApplicationInfo() {
        return mBase != null ? mBase.getApplicationInfo() : null;
    }

    @Override public Resources getResources() {
        return mBase != null ? mBase.getResources() : null;
    }

    @Override public ContentResolver getContentResolver() {
        return mBase != null ? mBase.getContentResolver() : null;
    }

    @Override public int checkSelfPermission(String permission) {
        return mBase != null ? mBase.checkSelfPermission(permission) : PackageManager.PERMISSION_DENIED;
    }

    @Override public Context createConfigurationContext(Configuration overrideConfiguration) {
        return mBase != null ? mBase.createConfigurationContext(overrideConfiguration) : this;
    }

    @Override public void startActivity(Intent intent) {
        if (mBase != null) mBase.startActivity(intent);
    }

    @Override public ComponentName startService(Intent service) {
        return mBase != null ? mBase.startService(service) : null;
    }

    @Override public ComponentName startForegroundService(Intent service) {
        return mBase != null ? mBase.startForegroundService(service) : null;
    }

    @Override public boolean stopService(Intent name) {
        return mBase != null && mBase.stopService(name);
    }

    @Override public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        return mBase != null ? mBase.registerReceiver(receiver, filter) : null;
    }

    @Override public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter, int flags) {
        return mBase != null ? mBase.registerReceiver(receiver, filter, flags) : null;
    }

    @Override public void unregisterReceiver(BroadcastReceiver receiver) {
        if (mBase != null) mBase.unregisterReceiver(receiver);
    }

    @Override public void sendBroadcast(Intent intent) {
        if (mBase != null) mBase.sendBroadcast(intent);
    }
}
