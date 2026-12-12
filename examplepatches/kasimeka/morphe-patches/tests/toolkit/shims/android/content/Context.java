package android.content;

import android.content.pm.ApplicationInfo;
import android.content.res.AssetManager;
import android.net.ConnectivityManager;
import android.os.PowerManager;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Context {
    public static final int MODE_PRIVATE = 0;
    public static final String CONNECTIVITY_SERVICE = "connectivity";
    public static final String POWER_SERVICE = "power";

    private final File rootDir;
    private final File filesDir;
    private final File cacheDir;
    private final AssetManager assetManager;
    private final ContentResolver contentResolver = new ContentResolver();
    private final Map<String, SharedPreferences> prefsMap = new ConcurrentHashMap<>();
    private final ConnectivityManager connectivityManager = new ConnectivityManager();
    private final PowerManager powerManager = new PowerManager();
    public volatile Intent mockStickyBatteryIntent = null;

    public Context(File rootDir, File assetsDir) {
        this.rootDir = rootDir;
        this.filesDir = new File(rootDir, "files");
        this.cacheDir = new File(rootDir, "cache");
        new File(rootDir, "shared_prefs").mkdirs();
        this.filesDir.mkdirs();
        this.cacheDir.mkdirs();
        this.assetManager = new AssetManager(assetsDir);
    }

    public Context getApplicationContext() { return this; }
    public File getFilesDir() { return filesDir; }
    public File getCacheDir() { return cacheDir; }
    public AssetManager getAssets() { return assetManager; }
    public ContentResolver getContentResolver() { return contentResolver; }
    public ApplicationInfo getApplicationInfo() { return new ApplicationInfo(rootDir.getAbsolutePath()); }

    public SharedPreferences getSharedPreferences(String name, int mode) {
        return prefsMap.computeIfAbsent(name, k -> new SharedPreferences.InMemory());
    }

    public Object getSystemService(String name) {
        if (CONNECTIVITY_SERVICE.equals(name)) return connectivityManager;
        if (POWER_SERVICE.equals(name)) return powerManager;
        return null;
    }

    public PowerManager getPowerManager() {
        return powerManager;
    }

    public Intent registerReceiver(BroadcastReceiver r, IntentFilter filter) {
        if (r == null) {
            return mockStickyBatteryIntent;
        }
        return null;
    }
}
