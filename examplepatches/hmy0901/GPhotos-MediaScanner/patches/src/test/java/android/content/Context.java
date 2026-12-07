package android.content;

import java.io.File;

public abstract class Context {
    public static final int MODE_PRIVATE = 0;
    public static final int RECEIVER_EXPORTED = 2;
    public static final String STORAGE_SERVICE = "storage";

    public abstract Context getApplicationContext();
    public abstract ContentResolver getContentResolver();
    public abstract File getDatabasePath(String name);
    public abstract File getFilesDir();
    public abstract File getCacheDir();
    public abstract File[] getExternalMediaDirs();
    public abstract SharedPreferences getSharedPreferences(String name, int mode);
    public abstract int checkPermission(String permission, int pid, int uid);

    public Object getSystemService(String name) {
        return null;
    }

    public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        return null;
    }

    public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter, int flags) {
        return null;
    }
}
