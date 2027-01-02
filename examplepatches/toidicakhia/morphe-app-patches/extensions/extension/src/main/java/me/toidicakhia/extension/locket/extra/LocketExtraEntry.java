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
// Handles extra entry and activity-lifecycle dialog cleanup for Locket.

package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.jvm.functions.Function1;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.debug.LocketStorageCleaner;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

@SuppressWarnings("unused")
public final class LocketExtraEntry {

    private static final String LEGACY_SHORTCUT_ID = "locket_extra_menu";

    private static final Function1<Object, Object> MENU_ACTION = new MenuAction();

    private static final WeakReference<Activity> NO_ACTIVITY = new WeakReference<>(null);
    private static final WeakReference<LocketExtraDialog> NO_DIALOG = new WeakReference<>(null);

    private static final AtomicBoolean lifecycleRegistered = new AtomicBoolean(false);
    private static volatile boolean legacyShortcutRemovalAttempted;

    private static volatile WeakReference<Activity> activityRef = NO_ACTIVITY;
    private static volatile boolean activityResumed;
    private static volatile WeakReference<LocketExtraDialog> dialogRef = NO_DIALOG;
    private static volatile WeakReference<Activity> dialogOwnerRef = NO_ACTIVITY;

    private LocketExtraEntry() {}

    public static void install(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        activityRef = new WeakReference<>(activity);
        activityResumed = true;
        registerLifecycleCleanup(activity);
        LocketPreferences.init(activity);
        LocketStrings.setLanguage(LocketSettings.resolveEffectiveLanguage());
        removeLegacyShortcut(activity);
        me.toidicakhia.extension.locket.camera.LocketStreakReminder.schedule(activity);
        me.toidicakhia.extension.locket.camera.LocketZoomPill.install(activity);
        try {
            LocketStorageCleaner.maybeRunScheduledCleanupAsync(activity);
        } catch (Throwable ignored) {
        }

        try {
            me.toidicakhia.extension.locket.friends.LocketUsernameLookup.warmUp();
        } catch (Throwable ignored) {

        }
        handleIntent(activity, activity.getIntent());
    }

    public static Activity getResumedActivity() {
        if (!activityResumed) {
            return null;
        }
        Activity activity = activityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        return activity;
    }

    public static Function1<Object, Object> menuAction() {
        return MENU_ACTION;
    }

    private static void showCurrentActivity() {
        Activity activity = activityRef.get();
        if (LocketUiKit.isActivityAlive(activity)) {
            show(activity);
        }
    }

    public static void handleIntent(Activity activity, Intent intent) {
        if (!LocketUiKit.isActivityAlive(activity) || intent == null) {
            return;
        }

        Uri data = intent.getData();
        boolean requested = data != null
                && "com.locket.locket".equals(data.getScheme())
                && "x".equals(data.getHost())
                && "/extras".equals(data.getPath());
        // 🐉 extra-entry-4a6dfd
        if (!requested) {
            return;
        }

        intent.setData(null);
        intent.setAction(null);
        show(activity);
    }

    public static void show(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null && Looper.myLooper() != mainLooper) {
                WeakReference<Activity> targetRef = new WeakReference<>(activity);
                new Handler(mainLooper).post(() -> {
                    Activity a = targetRef.get();
                    if (LocketUiKit.isActivityAlive(a)) {
                        show(a);
                    }
                });
                return;
            }
        } catch (Throwable ignored) {
        }
        activityRef = new WeakReference<>(activity);
        registerLifecycleCleanup(activity);
        LocketPreferences.init(activity);

        LocketExtraDialog current = dialogRef.get();
        Activity currentOwner = dialogOwnerRef.get();
        if (current != null && current.isShowing()) {
            if (currentOwner == activity || current.isForActivity(activity)) {
                return;
            }
            dismissSafely(current);
            dialogRef = NO_DIALOG;
            dialogOwnerRef = NO_ACTIVITY;
        }
        LocketLogger.d("LocketExtra", "Opened the Extra menu");

        LocketExtraDialog dialog = new LocketExtraDialog(activity);
        dialog.setOnDismissListener(ignored -> {
            if (dialogRef.get() == dialog) {
                dialogRef = NO_DIALOG;
                dialogOwnerRef = NO_ACTIVITY;
            }
        });
        dialogRef = new WeakReference<>(dialog);
        dialogOwnerRef = new WeakReference<>(activity);
        try {
            if (!LocketUiKit.showIfAlive(activity, dialog) || !dialog.isShowing()) {
                dialogRef = NO_DIALOG;
                dialogOwnerRef = NO_ACTIVITY;
            }
        } catch (RuntimeException error) {
            LocketLogger.w("LocketExtra", "Failed to show Extra menu", error);
            dialogRef = NO_DIALOG;
            dialogOwnerRef = NO_ACTIVITY;
        }
    }

    private static void registerLifecycleCleanup(Activity activity) {
        if (activity == null || !lifecycleRegistered.compareAndSet(false, true)) {
            return;
        }
        Application application = activity.getApplication();
        if (application == null) {
            lifecycleRegistered.set(false);
            return;
        }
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
                LocketExtraDialog current = dialogRef.get();
                Activity owner = dialogOwnerRef.get();
                if (current != null && (owner == destroyed || current.isForActivity(destroyed))) {
                    dismissSafely(current);
                    dialogRef = NO_DIALOG;
                    dialogOwnerRef = NO_ACTIVITY;
                }
            }
        });
    }

    private static void dismissSafely(LocketExtraDialog dialog) {
        if (dialog == null) {
            return;
        }
        try {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (RuntimeException error) {
            LocketLogger.w("LocketExtra", "Error dismissing Extra menu on lifecycle change", error);
        }
    }

    private static void removeLegacyShortcut(Context context) {

        if (legacyShortcutRemovalAttempted) {
            return;
        }
        legacyShortcutRemovalAttempted = true;
        ShortcutManager manager = context.getSystemService(ShortcutManager.class);
        if (manager == null) {
            return;
        }
        try {
            manager.removeDynamicShortcuts(Collections.singletonList(LEGACY_SHORTCUT_ID));
        } catch (RuntimeException ignored) {

        }
    }

    private static final class MenuAction implements Function1<Object, Object> {
        @Override
        public Object invoke(Object argument) {
            showCurrentActivity();

            return null;
        }
    }
}
