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
// Handles extra entry for Locket.

package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutManager;
import android.net.Uri;

import java.lang.ref.WeakReference;
import java.util.Collections;

import kotlin.jvm.functions.Function1;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

@SuppressWarnings("unused")
public final class LocketExtraEntry {

    private static final String LEGACY_SHORTCUT_ID = "locket_extra_menu";

    private static final Function1<Object, Object> MENU_ACTION = new MenuAction();

    private static final WeakReference<LocketExtraDialog> NO_DIALOG =
            new WeakReference<>(null);

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static WeakReference<LocketExtraDialog> dialogRef = NO_DIALOG;

    private LocketExtraEntry() {
    }

    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        activityRef = new WeakReference<>(activity);
        LocketPreferences.init(activity);
        removeLegacyShortcut(activity);

        try {
            me.toidicakhia.extension.locket.friends.LocketUsernameLookup.warmUp();
        } catch (Throwable ignored) {

        }
        handleIntent(activity, activity.getIntent());
    }

    public static Function1<Object, Object> menuAction() {
        return MENU_ACTION;
    }

    private static void showCurrentActivity() {
        Activity activity = activityRef.get();
        if (activity != null) {
            show(activity);
        }
    }

    public static void handleIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) {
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
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activityRef = new WeakReference<>(activity);
        LocketPreferences.init(activity);

        LocketExtraDialog current = dialogRef.get();
        if (current != null && current.isShowing()) {
            return;
        }
        LocketLogger.d("LocketExtra", "Opened the Extra menu");

        LocketExtraDialog dialog = new LocketExtraDialog(activity);
        dialog.setOnDismissListener(ignored -> {
            if (dialogRef.get() == dialog) {
                dialogRef = NO_DIALOG;
            }
        });
        dialogRef = new WeakReference<>(dialog);
        try {
            dialog.show();
        } catch (RuntimeException ignored) {
            dialogRef = NO_DIALOG;
        }
    }

    private static volatile boolean legacyShortcutRemovalAttempted;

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
