/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.azota;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Application bootstrap, weak lifecycle/dialog tracking, build-time patch flag inspection,
 * and deep-link dispatch for Azota Student patches.
 */
public final class AzotaRuntime {

    public static final int BUILD_FLAG_PAIRIP = 1;
    public static final int BUILD_FLAG_FIREBASE_CERT_SPOOF = 1 << 1;

    private static final String DEEP_LINK_SCHEME = "azotastudent";
    private static final String DEEP_LINK_HOST = "open";
    private static final String DEEP_LINK_PARAM = "patches_settings";
    private static final String MICROG_META_SUFFIX = ".MICROG_PACKAGE_NAME";

    private static final AtomicBoolean initialized = new AtomicBoolean(false);
    private static volatile Context appContext;
    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static volatile Consumer<Activity> settingsOpener = AzotaSettingsDialog::show;

    private static final Set<Intent> consumedIntents =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final List<TrackedDialog> trackedDialogs =
            Collections.synchronizedList(new ArrayList<>());

    private AzotaRuntime() {
    }

    public static void init(Application app) {
        if (app == null) {
            return;
        }
        // In Application.attachBaseContext(), getApplicationContext() can return null on real Android.
        Context resolved = app.getApplicationContext();
        appContext = resolved != null ? resolved : app;
        AzotaSettings.init(app);
        if (!initialized.compareAndSet(false, true)) {
            return;
        }
        app.registerActivityLifecycleCallbacks(new LifecycleCallbacks());
    }

    public static int getBuildPatchFlags() {
        return BUILD_FLAG_PAIRIP;
    }

    public static boolean isFirebaseCertSpoofApplied() {
        return (getBuildPatchFlags() & BUILD_FLAG_FIREBASE_CERT_SPOOF) != 0;
    }

    public static String detectMicroGVendorPackage(Context context) {
        Context ctx = context != null ? context : appContext;
        if (ctx == null) {
            return null;
        }
        try {
            PackageManager pm = ctx.getPackageManager();
            ApplicationInfo info = pm.getApplicationInfo(ctx.getPackageName(), PackageManager.GET_META_DATA);
            if (info == null || info.metaData == null) {
                return null;
            }
            Map<String, String> meta = new HashMap<>();
            for (String key : info.metaData.keySet()) {
                Object value = info.metaData.get(key);
                if (value instanceof String) {
                    meta.put(key, (String) value);
                }
            }
            return detectMicroGVendorPackage(meta);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String detectMicroGVendorPackage(Map<String, String> metaData) {
        if (metaData == null) {
            return null;
        }
        for (Map.Entry<String, String> entry : metaData.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key != null && key.endsWith(MICROG_META_SUFFIX) && value != null && !value.trim().isEmpty()) {
                return value;
            }
        }
        return null;
    }

    public static String getHostAppVersion(Context context) {
        Context ctx = context != null ? context : appContext;
        if (ctx == null) {
            return "";
        }
        try {
            PackageInfo info = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return info != null && info.versionName != null ? info.versionName : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    static boolean isPatchesSettingsUri(String scheme, String host, String flag) {
        return DEEP_LINK_SCHEME.equalsIgnoreCase(scheme)
                && DEEP_LINK_HOST.equalsIgnoreCase(host)
                && ("1".equals(flag) || "true".equalsIgnoreCase(flag));
    }

    public static boolean handleIntent(Activity activity, Intent intent) {
        if (intent == null) {
            return false;
        }
        Uri data = intent.getData();
        if (data == null
                || !data.isHierarchical()
                || !DEEP_LINK_SCHEME.equalsIgnoreCase(data.getScheme())
                || !DEEP_LINK_HOST.equalsIgnoreCase(data.getHost())
                || !isPatchesSettingsUri(
                data.getScheme(),
                data.getHost(),
                data.getQueryParameter(DEEP_LINK_PARAM))) {
            return false;
        }
        synchronized (consumedIntents) {
            if (!consumedIntents.add(intent)) {
                return false;
            }
        }
        if (activity != null) {
            currentActivityRef = new WeakReference<>(activity);
        }
        openSettings();
        return true;
    }

    public static void openSettings() {
        runOnMainThread(() -> {
            Activity activity = currentActivityRef.get();
            Consumer<Activity> opener = settingsOpener;
            if (activity != null && opener != null) {
                opener.accept(activity);
            }
        });
    }

    static void setSettingsOpener(Consumer<Activity> opener) {
        settingsOpener = opener;
    }

    public static void registerActiveDialog(Activity owner, Dialog dialog) {
        if (owner == null || dialog == null) {
            return;
        }
        synchronized (trackedDialogs) {
            Iterator<TrackedDialog> it = trackedDialogs.iterator();
            while (it.hasNext()) {
                TrackedDialog entry = it.next();
                if (entry.ownerRef.get() == null || entry.dialogRef.get() == null) {
                    it.remove();
                }
            }
            trackedDialogs.add(new TrackedDialog(owner, dialog));
        }
    }

    public static void dismissTrackedDialogs(Activity owner) {
        if (owner == null) {
            return;
        }
        List<Dialog> toDismiss = new ArrayList<>();
        synchronized (trackedDialogs) {
            Iterator<TrackedDialog> it = trackedDialogs.iterator();
            while (it.hasNext()) {
                TrackedDialog entry = it.next();
                Activity entryOwner = entry.ownerRef.get();
                Dialog dialog = entry.dialogRef.get();
                if (entryOwner == null || dialog == null) {
                    it.remove();
                } else if (entryOwner == owner) {
                    toDismiss.add(dialog);
                    it.remove();
                }
            }
        }
        for (Dialog dialog : toDismiss) {
            try {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (RuntimeException ignored) {
                // Guard WindowManager/token races during teardown.
            }
        }
    }

    private static void runOnMainThread(Runnable action) {
        try {
            Looper main = Looper.getMainLooper();
            if (main != null && Looper.myLooper() != main) {
                new Handler(main).post(action);
                return;
            }
        } catch (RuntimeException ignored) {
            // Pure-JVM unit tests do not initialize Android Looper.
        }
        action.run();
    }

    static void resetForTest() {
        initialized.set(false);
        appContext = null;
        currentActivityRef = new WeakReference<>(null);
        settingsOpener = AzotaSettingsDialog::show;
        consumedIntents.clear();
        trackedDialogs.clear();
    }

    private static final class TrackedDialog {
        final WeakReference<Activity> ownerRef;
        final WeakReference<Dialog> dialogRef;

        TrackedDialog(Activity owner, Dialog dialog) {
            this.ownerRef = new WeakReference<>(owner);
            this.dialogRef = new WeakReference<>(dialog);
        }
    }

    private static final class LifecycleCallbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            currentActivityRef = new WeakReference<>(activity);
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
            currentActivityRef = new WeakReference<>(activity);
            handleIntent(activity, activity.getIntent());
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            dismissTrackedDialogs(activity);
            if (currentActivityRef.get() == activity) {
                currentActivityRef = new WeakReference<>(null);
            }
        }
    }
}
