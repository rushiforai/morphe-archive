package com.agc.util;

import android.content.Context;

/** The app's own class, only here to compile against. A settings file that importing a config leaves alone. */
public class SpUtils {
    public static native SpUtils getInstace(Context context);
    public native String getString(String key, String fallback);
    public native void save(String key, Object value);
}
