package android.content;

import android.app.job.JobScheduler;
import android.content.pm.ApplicationInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.os.PowerManager;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Context {
    public static final int MODE_PRIVATE = 0;
    public static final String CONNECTIVITY_SERVICE = "connectivity";
    public static final String POWER_SERVICE = "power";
    public static final String JOB_SCHEDULER_SERVICE = "jobscheduler";
    public static final String STORAGE_SERVICE = "storage";

    private final File rootDir;
    private final File filesDir;
    private final File cacheDir;
    private final AssetManager assetManager;
    private final Resources resources = new Resources();
    private final Resources.Theme theme = new Resources.Theme();
    private final ContentResolver contentResolver = new ContentResolver();
    private final Map<String, SharedPreferences> prefsMap = new ConcurrentHashMap<>();
    private final ConnectivityManager connectivityManager = new ConnectivityManager();
    private final PowerManager powerManager = new PowerManager();
    private final JobScheduler jobScheduler = new JobScheduler();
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
    public Resources getResources() { return resources; }
    public Resources.Theme getTheme() { return theme; }
    public String getPackageName() { return "com.google.android.apps.photos"; }
    public ContentResolver getContentResolver() { return contentResolver; }
    public ApplicationInfo getApplicationInfo() { return new ApplicationInfo(rootDir.getAbsolutePath()); }

    public SharedPreferences getSharedPreferences(String name, int mode) {
        return prefsMap.computeIfAbsent(name, k -> new SharedPreferences.InMemory());
    }

    public Object getSystemService(String name) {
        if (CONNECTIVITY_SERVICE.equals(name)) return connectivityManager;
        if (POWER_SERVICE.equals(name)) return powerManager;
        if (JOB_SCHEDULER_SERVICE.equals(name)) return jobScheduler;
        return null;
    }

    public JobScheduler getJobScheduler() {
        return jobScheduler;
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

    public int checkPermission(String permission, int pid, int uid) {
        return android.content.pm.PackageManager.PERMISSION_DENIED;
    }
}
