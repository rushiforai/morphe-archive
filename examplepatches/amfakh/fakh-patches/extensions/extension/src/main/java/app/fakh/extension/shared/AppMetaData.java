/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.shared;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import java.lang.reflect.Field;

/** Changes a manifest {@code <meta-data>} value of the app at runtime, for libraries that read their setup from it. */
public final class AppMetaData {
    private AppMetaData() {
    }

    /**
     * Makes every read of the app's own meta-data see {@code value} under {@code name}. Call it from
     * Application.onCreate, before the library reads it.
     */
    public static void set(Context context, String name, String value) throws ReflectiveOperationException, PackageManager.NameNotFoundException {
        String packageName = context.getPackageName();
        Object proxy = PackageManagerProxy.install((method, result) -> {
            if (result instanceof ApplicationInfo) put((ApplicationInfo) result, packageName, name, value);
        });
        // Content providers run before Application.onCreate, so this PackageManager may already hold the real one.
        PackageManager manager = context.getPackageManager();
        Field held = manager.getClass().getDeclaredField("mPM");
        held.setAccessible(true);
        if (proxy != null) held.set(manager, proxy);
        // Android caches what it read before the proxy was there, and hands out that same object.
        put(manager.getApplicationInfo(packageName, PackageManager.GET_META_DATA), packageName, name, value);
    }

    private static void put(ApplicationInfo info, String packageName, String name, String value) {
        if (info.metaData != null && packageName.equals(info.packageName)) info.metaData.putString(name, value);
    }
}
