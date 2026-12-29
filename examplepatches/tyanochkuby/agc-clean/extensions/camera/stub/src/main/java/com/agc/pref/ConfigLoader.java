package com.agc.pref;

import android.content.Context;

/** The app's own class, only here to compile against. */
public class ConfigLoader {
    /** Replaces the app's settings with the ones in the file, then restarts the app. */
    public static native void importConfig(Context context, String path);
}
