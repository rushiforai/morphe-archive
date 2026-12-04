package com.nmnvan.extension.moonsift;

import android.content.Context;
import android.util.Log;

@SuppressWarnings("unused")
public final class Utils {

    public static final String TAG = "NeilMorphe";

    private static volatile Context context;

    private Utils() {
    }

    public static void setContext(Context anyContext) {
        if (anyContext == null) return;
        Context app = anyContext.getApplicationContext();
        context = app != null ? app : anyContext;
    }

    /** @return the application context, or null before the first WebView has been created. */
    public static Context getContext() {
        return context;
    }

    public static void log(String message) {
        Log.i(TAG, message);
    }

    public static void logException(String message, Throwable ex) {
        Log.e(TAG, message, ex);
    }
}
