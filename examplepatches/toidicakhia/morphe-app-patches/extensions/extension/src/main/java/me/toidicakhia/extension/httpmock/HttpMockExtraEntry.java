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
package me.toidicakhia.extension.httpmock;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Entry coordinator for the HTTP Sniffer Extra panel: application-wide activity
 * lifecycle tracking, menu-row callback target and single-instance dialog guard.
 */
@SuppressWarnings("unused")
public final class HttpMockExtraEntry {

    public static final String DEEP_LINK_SCHEME = "httpsniffer";
    public static final String DEEP_LINK_HOST = "extra";
    public static final String DEEP_LINK_PATH = "/open";

    private static final Runnable NO_CALLBACK = null;
    private static final WeakReference<Activity> NO_ACTIVITY = new WeakReference<>(null);
    private static final WeakReference<HttpMockExtraDialog> NO_DIALOG = new WeakReference<>(null);

    private static final AtomicBoolean LIFECYCLE_REGISTERED = new AtomicBoolean(false);

    private static volatile WeakReference<Activity> activityRef = NO_ACTIVITY;
    private static volatile boolean activityResumed;
    private static volatile WeakReference<HttpMockExtraDialog> dialogRef = NO_DIALOG;
    private static volatile WeakReference<Activity> dialogOwnerRef = NO_ACTIVITY;

    private HttpMockExtraEntry() {}

    /** Called from the startup ContentProvider before the payload Application runs. */
    public static void installApplication(Context context) {
        try {
            if (context == null) {
                return;
            }
            HttpMockExtraPreferences.init(context);
            Context applicationContext = context.getApplicationContext();
            Application application = applicationContext instanceof Application
                    ? (Application) applicationContext
                    : (context instanceof Application ? (Application) context : null);
            if (application != null) {
                registerApplication(application);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void install(Activity activity) {
        try {
            if (!isAlive(activity)) {
                return;
            }
            activityRef = new WeakReference<>(activity);
            activityResumed = true;
            installApplication(activity);
            HttpMockExtraSettings.reload(activity);
            handleIntent(activity, activity.getIntent());
        } catch (Throwable ignored) {
        }
    }

    public static void handleIntent(Activity activity, Intent intent) {
        try {
            if (!isAlive(activity) || intent == null) {
                return;
            }
            if (!isExtraDeepLink(intent.getData())) {
                return;
            }
            intent.setData(null);
            intent.setAction(null);
            show(activity);
        } catch (Throwable ignored) {
        }
    }

    public static void showCurrent() {
        try {
            Activity activity = getResumedActivity();
            if (isAlive(activity)) {
                show(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isExtraDeepLink(Uri data) {
        return data != null
                && DEEP_LINK_SCHEME.equals(data.getScheme())
                && DEEP_LINK_HOST.equals(data.getHost())
                && DEEP_LINK_PATH.equals(data.getPath());
    }

    public static Activity getResumedActivity() {
        if (!activityResumed) {
            return null;
        }
        Activity activity = activityRef.get();
        return isAlive(activity) ? activity : null;
    }

    public static void show(Activity activity) {
        show(activity, NO_CALLBACK);
    }

    public static void show(Activity activity, Runnable onDismiss) {
        if (!isAlive(activity)) {
            runCallback(onDismiss);
            return;
        }
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper != null && Looper.myLooper() != mainLooper) {
            WeakReference<Activity> targetRef = new WeakReference<>(activity);
            new Handler(mainLooper).post(() -> {
                Activity resolved = targetRef.get();
                if (isAlive(resolved)) {
                    showOnMain(resolved, onDismiss);
                } else {
                    runCallback(onDismiss);
                }
            });
            return;
        }
        showOnMain(activity, onDismiss);
    }

    private static void showOnMain(Activity activity, Runnable onDismiss) {
        if (!isAlive(activity)) {
            runCallback(onDismiss);
            return;
        }
        activityRef = new WeakReference<>(activity);
        activityResumed = true;
        installApplication(activity);
        HttpMockExtraPreferences.init(activity);
        HttpMockExtraSettings.reload(activity);

        HttpMockExtraDialog current = dialogRef.get();
        Activity owner = dialogOwnerRef.get();
        if (current != null && current.isShowing()) {
            if (owner == activity || current.isForActivity(activity)) {
                return;
            }
            dismissSafely(current);
            dialogRef = NO_DIALOG;
            dialogOwnerRef = NO_ACTIVITY;
        }

        HttpMockExtraDialog dialog = new HttpMockExtraDialog(activity);
        dialog.setOnDismissListener(ignored -> {
            if (dialogRef.get() == dialog) {
                dialogRef = NO_DIALOG;
                dialogOwnerRef = NO_ACTIVITY;
            }
            runCallback(onDismiss);
        });
        dialogRef = new WeakReference<>(dialog);
        dialogOwnerRef = new WeakReference<>(activity);
        try {
            dialog.show();
            if (!dialog.isShowing()) {
                dialogRef = NO_DIALOG;
                dialogOwnerRef = NO_ACTIVITY;
                runCallback(onDismiss);
            }
        } catch (RuntimeException error) {
            dialogRef = NO_DIALOG;
            dialogOwnerRef = NO_ACTIVITY;
            runCallback(onDismiss);
        }
    }

    private static void registerApplication(Application application) {
        if (!LIFECYCLE_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        try {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity a, Bundle savedInstanceState) {}

                @Override
                public void onActivityStarted(Activity a) {}

                @Override
                public void onActivityResumed(Activity a) {
                    if (a != null) {
                        activityRef = new WeakReference<>(a);
                        activityResumed = true;
                        HttpMockExtraPreferences.init(a);
                        HttpMockExtraSettings.reload(a);
                    }
                }

                @Override
                public void onActivityPaused(Activity a) {
                    if (a != null && activityRef.get() == a) {
                        activityResumed = false;
                    }
                }

                @Override
                public void onActivityStopped(Activity a) {}

                @Override
                public void onActivitySaveInstanceState(Activity a, Bundle outState) {}

                @Override
                public void onActivityDestroyed(Activity destroyed) {
                    if (activityRef.get() == destroyed) {
                        activityRef = NO_ACTIVITY;
                        activityResumed = false;
                    }
                    HttpMockExtraDialog current = dialogRef.get();
                    Activity owner = dialogOwnerRef.get();
                    if (current != null && (owner == destroyed || current.isForActivity(destroyed))) {
                        dismissSafely(current);
                        dialogRef = NO_DIALOG;
                        dialogOwnerRef = NO_ACTIVITY;
                    }
                }
            });
        } catch (RuntimeException error) {
            LIFECYCLE_REGISTERED.set(false);
        }
    }

    private static void runCallback(Runnable callback) {
        if (callback == null) {
            return;
        }
        try {
            callback.run();
        } catch (RuntimeException ignored) {
        }
    }

    private static void dismissSafely(HttpMockExtraDialog dialog) {
        if (dialog == null) {
            return;
        }
        try {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static boolean isAlive(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }
}
