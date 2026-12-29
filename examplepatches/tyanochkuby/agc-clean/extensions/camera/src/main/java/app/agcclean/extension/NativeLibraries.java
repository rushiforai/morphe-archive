package app.agcclean.extension;

import android.util.Log;

/** Loads the libraries that patches added. They wait for the camera library themselves. */
public final class NativeLibraries {
    public static void load(String name) {
        try {
            System.loadLibrary(name);
        } catch (UnsatisfiedLinkError e) {
            Log.w("agcclean", "running without " + name, e);
        }
    }
}
