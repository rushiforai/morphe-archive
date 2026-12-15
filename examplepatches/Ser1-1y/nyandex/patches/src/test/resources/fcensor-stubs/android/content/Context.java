package android.content;

import android.content.res.Resources;
import android.net.ConnectivityManager;

/** Only what the F_ckCensor extension calls, for its tests on the JVM. */
public class Context {
    public static final int MODE_PRIVATE = 0;
    public static final String CONNECTIVITY_SERVICE = "connectivity";

    public final ConnectivityManager connectivity = new ConnectivityManager();
    public final SharedPreferences preferences = new SharedPreferences();
    private final java.io.File files;

    public Context(java.io.File files) {
        this.files = files;
    }

    public java.io.File getFilesDir() {
        return files;
    }

    public Context getApplicationContext() {
        return this;
    }

    public String getPackageName() {
        return "test";
    }

    public Resources getResources() {
        return new Resources();
    }

    public Object getSystemService(String name) {
        return connectivity;
    }

    public SharedPreferences getSharedPreferences(String name, int mode) {
        return preferences;
    }

    public void startActivity(Intent intent) {
    }
}
