package org.classicbudget.patch;

import android.os.Build;
import android.os.Bundle;
import rikka.shizuku.ShizukuProvider;

/**
 * Receives the Shizuku binder. Plus also runs on Android 6, which the Shizuku library does not support: there the
 * provider stays inert. Sui (root) initialization is off; Plus only needs plain Shizuku.
 */
public final class PlusShizukuProvider extends ShizukuProvider {
    @Override
    public boolean onCreate() {
        if (Build.VERSION.SDK_INT < 24) return true;
        disableAutomaticSuiInitialization();
        return super.onCreate();
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        return Build.VERSION.SDK_INT < 24 ? null : super.call(method, arg, extras);
    }
}
